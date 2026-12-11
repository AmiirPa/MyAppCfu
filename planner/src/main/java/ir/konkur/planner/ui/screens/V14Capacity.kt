package ir.konkur.planner.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.MaterialTheme
import ir.konkur.planner.ui.components.PlannerText as Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.*
import ir.konkur.planner.data.CapacitySummary
import ir.konkur.planner.data.EngineBridge
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * v14 Phase B «وقت کم و دورها» (Settings only). the user 2026-12-07: his daily hours are NEVER suggested or changed anywhere else;
 * here there is no button that adds time — only:
 *  1) «ساعت‌های خودم را نگه دار» (default): passes fill in order, highest-value lessons first; one quiet read-only line with the
 *     achieved % per pass and the minutes that would be needed;
 *  2) «فقط ببینم چقدر وقت لازم است»: the same line, plus the needed minutes if the extra went only into خرداد (computed, compared);
 *  3) «تست کمتر برای هر درس»: tests per pass (default 6/8/10/10/12) with a live preview of the capacity plan's pass %.
 * Plus the pass targets [100,95,90,85,80], the Konkur date (default 1406/04/11, unofficial) and the نهایی dates (unofficial).
 * All planning runs on Dispatchers.Default (0.4–2.6 s per run).
 */
@Composable
fun CapacityScreen(vm: MainViewModel, go: (String) -> Unit, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val sp = remember { ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp("v14"), android.content.Context.MODE_PRIVATE) }
    var mode by remember { mutableIntStateOf(sp.getInt("capMode", 1)) }
    val st by vm.settings.collectAsStateWithLifecycle()
    val cfg = st.capacityConfig
    var tests by remember(cfg) { mutableStateOf(cfg.testsPerLesson) }
    var targets by remember(cfg) { mutableStateOf(cfg.passTargets.map { Math.round(it * 100).toInt() }) }
    val meta by vm.meta.collectAsStateWithLifecycle()
    val quiet = remember(meta) { CapacitySummary.settingsLine(meta?.stats) }
    var preview by remember { mutableStateOf<List<Double>?>(null) }
    var busy by remember { mutableStateOf(false) }
    var crunch by remember { mutableStateOf<String?>(null) }
    // live preview: the capacity plan with the edited tests / targets (debounced, off the main thread)
    LaunchedEffect(tests, targets) {
        delay(600); busy = true
        preview = withContext(Dispatchers.Default) { runCatching {
            val inp = vm.repo.todayInput()
            val c = cfg.copy(testsPerLesson = tests, passTargets = targets.map { it / 100.0 })
            CapacityPlan.solve(vm.repo.engine.planner.capacityInput(inp, c)).passPct
        }.getOrNull() }
        busy = false
    }
    Column(Modifier.fillMaxSize()) {
        V14Header("وقت کم و دورها", "برنامه با همان ساعت‌های خودت", onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            // v15.1 (E): the needed-minutes line moved to Settings › «زمان و ظرفیت» (shown once, there)
            V14Section("وقتی وقت برای همه‌ی دورها کم است")
            listOf(1 to "ساعت‌های خودم را نگه دار" to "دورها به ترتیب پر می‌شوند و درس‌های پرارزش‌تر اول می‌آیند.",
                2 to "فقط ببینم چقدر وقت لازم است" to "یک خط فقط برای دیدن؛ ساعت‌هایت عوض نمی‌شود.",
                3 to "تست کمتر برای هر درس" to "تعداد تست هر دور را خودت کم یا زیاد کن.").forEach { (p, sub) ->
                val (id, title) = p
                V14Card(Modifier.fillMaxWidth().padding(bottom = 8.dp), onClick = { mode = id; sp.edit().putInt("capMode", id).apply() }) {
                    V14Row(title, sub, if (mode == id) Icons.Outlined.RadioButtonChecked else Icons.Outlined.RadioButtonUnchecked)
                }
            }
            if (mode == 2) {
                LaunchedEffect(Unit) {
                    crunch = withContext(Dispatchers.Default) { runCatching {
                        val inp = vm.repo.todayInput()
                        val ci = vm.repo.engine.planner.capacityInput(inp)
                        val rep = CapacityPlan.solve(ci)
                        val kd = vm.repo.engine.konkurDay(st)
                        val y = JalaliDate.ofEpochDay(kd).year
                        val from = JalaliDate(y, 3, 1).toEpochDay(); val to = JalaliDate(y, 3, 31).toEpochDay()
                        val c = CapacityPlan.crunchExtra(ci, from, to)
                        val uniTotal = rep.minExtraPerDay * rep.studyDays
                        "اگر هر روز: روزی ${Fa.digits(rep.minExtraPerDay)} دقیقه (${Fa.digits(uniTotal / 60)} ساعت در کل). " +
                            (if (c.verified) "اگر فقط در خرداد: روزی ${Fa.digits(c.perDay)} دقیقه در ${Fa.digits(c.days)} روز (${Fa.digits(c.total / 60)} ساعت در کل)" +
                                (if (c.total < uniTotal) "؛ کل وقت کمتری لازم دارد." else "؛ کل وقت بیشتری لازم دارد.")
                             else "در خرداد به‌تنهایی جا نمی‌شود.")
                    }.getOrDefault("حساب نشد.") }
                }
                Text(crunch ?: "در حال حساب…", style = MaterialTheme.typography.bodySmall, color = v14Text2())
            }
            if (mode == 3) {
                V14Section("تعداد تست هر درس در هر دور")
                V14Card(Modifier.fillMaxWidth(), padding = 12.dp) {
                    tests.forEachIndexed { i, n ->
                        V14Stepper("دور ${Fa.digits(i + 1)}", n, 0..30) { v -> tests = tests.toMutableList().also { it[i] = v } }
                        if (i < tests.lastIndex) V14Hairline()
                    }
                }
            }
            V14Section("درصد هدف هر دور")
            V14Card(Modifier.fillMaxWidth(), padding = 12.dp) {
                targets.forEachIndexed { i, n ->
                    V14Stepper("دور ${Fa.digits(i + 1)} (٪)", n, if (i == 0) 100..100 else 0..100) { v -> targets = targets.toMutableList().also { it[i] = (v / 5) * 5 } }
                    if (i < targets.lastIndex) V14Hairline()
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(if (busy) "پیش‌نمایش: در حال حساب…" else preview?.let { p -> "پیش‌نمایش با همین ساعت‌ها: " + p.mapIndexed { i, v -> "دور ${Fa.digits(i + 1)}: ${Fa.digits(Math.round(v).toInt())}٪" }.joinToString("، ") } ?: "",
                style = MaterialTheme.typography.bodySmall, color = v14Text2())
            Spacer(Modifier.height(12.dp))
            V14Button("ذخیره‌ی دورها و تست‌ها", Modifier.fillMaxWidth(), Icons.Outlined.Check, enabled = tests != cfg.testsPerLesson || targets != cfg.passTargets.map { Math.round(it * 100).toInt() }) {
                vm.saveSettings(st.copy(capacityConfig = cfg.copy(testsPerLesson = tests, passTargets = targets.map { it / 100.0 })))
            }
            V14Section("تاریخ‌ها")
            V14Card(Modifier.fillMaxWidth()) {
                val k = st.konkurDateOverrideJalali ?: EngineBridge.DEFAULT_KONKUR
                V14Row("کنکور: ${Fa.digits(k)}", if (k == EngineBridge.DEFAULT_KONKUR) "غیررسمی؛ تاریخ کنکور ۱۴۰۶ هنوز اعلام نشده" else "تاریخ انتخابی خودت",
                    Icons.Outlined.Event, onClick = { go("plan_settings") })
                V14Hairline()
                V14Row("امتحان‌های نهایی: ۱۴۰۶/۰۳/۰۲ تا ۱۴۰۶/۰۳/۳۱", "غیررسمی؛ برنامه‌ی رسمی ۱۴۰۶ هنوز اعلام نشده. برای هر امتحان تاریخ بگذار.",
                    Icons.Outlined.EditCalendar, onClick = { go("exam_dates") })
            }
            Spacer(Modifier.height(48.dp))
        }
    }
}
