package ir.konkur.planner.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.*
import ir.konkur.planner.KonkurApp
import ir.konkur.planner.advisor.LlmClient
import ir.konkur.planner.advisor.Providers
import ir.konkur.planner.advisor.SecureStore
import ir.konkur.planner.data.*
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import ir.konkur.planner.ui.theme.subjectColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import java.time.LocalDate

/* ============================ توقف برنامه ============================ */

@Composable
fun PauseScreen(vm: MainViewModel, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var st by remember { mutableStateOf(PlanPause.state(ctx)) }
    var lines by remember { mutableStateOf<List<String>>(emptyList()) }
    var custom by remember { mutableStateOf(45) }
    var busy by remember { mutableStateOf(false) }
    fun run(block: suspend () -> List<String>) = scope.launch {
        busy = true
        lines = runCatching { withContext(Dispatchers.Default) { block() } }.getOrElse { listOf("دوباره امتحان کن: ${it.message ?: ""}") }
        ir.konkur.planner.notify.AlarmScheduler.rescheduleAll(ctx); ir.konkur.planner.widget.W4.updateAll(ctx)
        st = PlanPause.state(ctx); st?.let { ir.konkur.planner.notify.PauseNotif.show(ctx, lines) }; vm.refreshDashboard(); busy = false
    }
    SettingsPage("توقف برنامه", onBack, "بقیه‌ی امروز بعد از توقف چیده می‌شود؛ چیزی گم نمی‌شود") {
        val s = st
        if (s != null) {
            SectionCard(title = "برنامه متوقف است", icon = Icons.Filled.PauseCircle) {
                Text("${Fa.durationShort(s.leftMin)} تا ادامه", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(8.dp))
                GradientButton("ادامه از همین حالا", Modifier.fillMaxWidth(), Icons.Filled.PlayArrow, enabled = !busy) { run { PlanPause.resume(ctx) } }
            }
        } else {
            SectionCard(title = "چه مدت؟", icon = Icons.Filled.Timer) {
                PlanPause.CHOICES.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                        row.forEach { (m, label) -> FilledTonalButton({ run { PlanPause.pause(ctx, m) } }, Modifier.weight(1f).height(52.dp), enabled = !busy) { AutoText(label) } }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Stepper("دلخواه", custom, 5..600, 5, { Fa.duration(it) }) { custom = it }
                Button({ run { PlanPause.pause(ctx, custom) } }, Modifier.fillMaxWidth(), enabled = !busy) { AutoText("توقف ${Fa.duration(custom)}") }
            }
        }
        if (lines.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            SectionCard(title = "چه تغییری کرد", icon = Icons.Filled.SwapVert) { lines.forEach { Text("· $it", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 3.dp)) } }
        }
    }
}

/** compact row for Home: pause chips or the «ادامه» button */
@Composable
fun PauseRow(go: (String) -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var st by remember { mutableStateOf(PlanPause.state(ctx)) }
    // v15: design kit card (hairline, radius 12) + secondary buttons; same choices and actions as before
    ir.konkur.planner.ui.components.V14Card(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(if (st != null) Icons.Outlined.PauseCircle else Icons.Outlined.Pause, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Text(if (st != null) "برنامه متوقف است، ${Fa.durationShort(st!!.leftMin)} مانده" else "توقف برنامه", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        if (st != null) ir.konkur.planner.ui.components.V14Button("ادامه", Modifier.fillMaxWidth()) {
            scope.launch { withContext(Dispatchers.Default) { PlanPause.resume(ctx) }; ir.konkur.planner.notify.AlarmScheduler.rescheduleAll(ctx); ir.konkur.planner.widget.W4.updateAll(ctx); st = null }
        }
        // v6: two rows of three so every label is whole («۱۵ دقیقه», not «۱۵ …»)
        else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val all: List<Pair<Int?, String>> = PlanPause.CHOICES.map { it.first as Int? to it.second } + (null to "زمان دلخواه")
            all.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { (m, l) ->
                        ir.konkur.planner.ui.components.V14Button(l, Modifier.weight(1f), secondary = true, singleLine = true) {
                            if (m == null) go("pause") else scope.launch { val ls = withContext(Dispatchers.Default) { PlanPause.pause(ctx, m) }
                                ir.konkur.planner.notify.AlarmScheduler.rescheduleAll(ctx); ir.konkur.planner.widget.W4.updateAll(ctx)
                                ir.konkur.planner.notify.PauseNotif.show(ctx, ls); st = PlanPause.state(ctx) }
                        }
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

/* ============================ هشدار عقب‌افتادگی ============================ */

@Composable
fun BacklogCards(go: (String) -> Unit) {
    var alerts by remember { mutableStateOf<List<Backlog.Alert>>(emptyList()) }
    LaunchedEffect(Unit) { alerts = withContext(Dispatchers.Default) { runCatching { Backlog.check(KonkurApp.repo) }.getOrDefault(emptyList()) } }
    val k = ir.konkur.planner.ui.theme.LocalK.current
    // v15: design kit card; the level is a semantic dot + the words (never colour alone)
    alerts.take(2).forEach { a ->
        val c = when (a.level) { 3 -> k.danger; 2 -> k.warning; else -> MaterialTheme.colorScheme.primary }
        ir.konkur.planner.ui.components.V14Card(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Box(Modifier.padding(top = 8.dp).size(8.dp).clip(androidx.compose.foundation.shape.CircleShape).background(c))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(a.title, style = MaterialTheme.typography.titleSmall)
                    Text(a.text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp), color = ir.konkur.planner.ui.components.v14Text2())
                    if (a.action != null) ir.konkur.planner.ui.components.V14Ghost(a.actionLabel ?: "دیدن", onClick = { go(a.action) })
                }
            }
        }
    }
}

/* ============================ گزارش روزانه و هفتگی ============================ */

@Composable
fun ReportScreen(vm: MainViewModel, week: Boolean, onBack: () -> Unit, go: (String) -> Unit) {
    val today = remember { LocalDate.now().toEpochDay() }
    var days by remember { mutableStateOf<List<DayAgg>>(emptyList()) }
    var events by remember { mutableStateOf<List<EventEntity>>(emptyList()) }
    LaunchedEffect(week) {
        val from = if (week) today - 6 else today
        days = vm.days(from, today)
        events = withContext(Dispatchers.IO) { KonkurApp.repo.db.events().range(from, today) }
    }
    SettingsPage(if (week) "گزارش هفتگی" else "گزارش امروز", onBack, if (week) "هفت روز اخیر" else Fa.date(today, true)) {
        val planned = days.sumOf { it.planned }; val done = days.sumOf { it.done }
        val tests = days.sumOf { it.correct + it.wrong + it.blank }; val correct = days.sumOf { it.correct }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatTile("مطالعه", Fa.durationShort(done), "از ${Fa.durationShort(planned)}", modifier = Modifier.weight(1f))
            StatTile("انجام برنامه", if (planned > 0) ir.konkur.planner.ui.components.Pct.of(done.toDouble() / planned) else "—", null, ir.konkur.planner.ui.theme.LocalK.current.success, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatTile("تست", Fa.digits(tests), if (tests > 0) "${ir.konkur.planner.ui.components.Pct.of(correct.toDouble() / tests)} درست" else null, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            StatTile("صفحه", Fa.digits(days.sumOf { it.pages }), null, MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        // v7 blocker: attempts and «برگرد سر درس» minutes, never shaming
        run {
            val ctx2 = androidx.compose.ui.platform.LocalContext.current
            val gd = ir.konkur.planner.focus.GuardStore.stats(ctx2).filterKeys { if (week) it > today - 7 && it <= today else it == today }.values
            val sum = ir.konkur.engine.GuardRules.DayStat(gd.sumOf { it.attempts }, gd.sumOf { it.returns })
            SectionCard(title = "قفل تمرکز", icon = Icons.Filled.Shield) { Text(ir.konkur.engine.GuardRules.reportLine(sum), style = MaterialTheme.typography.bodyMedium) }
            Spacer(Modifier.height(10.dp))
        }
        SectionCard(title = "کارهای ثبت‌شده", icon = Icons.Filled.History) {
            val ext = events.filter { it.type == Ev.EXTEND }.sumOf { it.value ?: 0 }
            val pauses = events.filter { it.type == Ev.PAUSE }
            Text("شروع با دکمه: ${Fa.digits(events.count { it.type == Ev.START })} جلسه", style = MaterialTheme.typography.bodyMedium)
            Text("ادامه‌ی جلسه‌ها: ${Fa.duration(ext)}", style = MaterialTheme.typography.bodyMedium)
            Text("توقف برنامه: ${Fa.digits(pauses.size)} بار، ${Fa.duration(pauses.sumOf { it.value ?: 0 })}", style = MaterialTheme.typography.bodyMedium)
            days.filter { it.screen != null }.takeIf { it.isNotEmpty() }?.let { u ->
                Text("زمان گوشی: ${Fa.durationShort(u.sumOf { it.screen ?: 0 })}", style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (week) {
            Spacer(Modifier.height(10.dp))
            SectionCard(title = "روز به روز", icon = Icons.Filled.CalendarViewWeek) {
                days.forEach { d ->
                    val f = if (d.planned > 0) d.done.toFloat() / d.planned else 0f
                    HBar(Fa.weekday(LocalDate.ofEpochDay(d.day).dayOfWeek), f, "${Fa.durationShort(d.done)} از ${Fa.durationShort(d.planned)}",
                        if (f >= 0.75f) ir.konkur.planner.ui.theme.LocalK.current.success else if (f >= 0.4f) ir.konkur.planner.ui.theme.LocalK.current.warning else ir.konkur.planner.ui.theme.LocalK.current.danger)
                }
            }
        }
        // one report (merge): the app's own evidence — questions inside lessons, reviews, achievements — in the same place.
        // Tests logged in the planner are counted above only (the app leaves them out of its lines), so nothing counts twice.
        run {
            val ctx3 = LocalContext.current
            var hostLines by remember { mutableStateOf<List<ir.konkur.planner.bridge.HostReportLine>>(emptyList()) }
            LaunchedEffect(Unit) { hostLines = ir.konkur.planner.bridge.PlannerSync.hostReportLines(ctx3) }
            if (hostLines.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                SectionCard(title = "از درس‌ها و تمرین‌های داخل اپ", icon = Icons.Filled.School) {
                    hostLines.forEach { l ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(l.title, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                            Text(l.value, style = MaterialTheme.typography.titleSmall)
                        }
                        l.note?.takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        BacklogCards(go)
        Spacer(Modifier.height(30.dp))
    }
}

/* ============================ تاریخ امتحانات نهایی ============================ */

/** final-exam subjects from data/retake_rules.json (11 grade-12 + 6 grade-11), with editable dates */
object ExamDates {
    data class Subj(val id: String, val title: String, val grade: Int, val coef: Double, val type: String, val format: String,
                    val minutes: Int?, val barm: String?, val bookId: String?, val fixedDate: String?)
    private val BOOK = mapOf("farsi3" to "farsi12", "dini3" to "dini12", "zaban3" to "english12", "riazi_amar3" to "riazi12", "fonun3" to "fonoon12",
        "arabi3" to "arabi12", "tarikh3" to "tarikh12", "joghrafia3" to "joghrafi12", "jameh3" to "jameeh12", "falsafe2" to "falsafe12",
        "farsi2" to "farsi11", "dini2" to "dini11", "zaban2" to "english11", "arabi2" to "arabi11", "tarikh2" to "tarikh11", "jameh2" to "jameeh11")
    @Volatile private var cache: Pair<List<Subj>, JsonObject>? = null

    fun load(ctx: android.content.Context): Pair<List<Subj>, JsonObject> = cache ?: synchronized(this) {
        cache ?: run {
            val root = runCatching { Json.parseToJsonElement(ctx.assets.open("data/retake_rules.json").bufferedReader().use { it.readText() }).jsonObject }.getOrNull() ?: JsonObject(emptyMap())
            val subjects = root["subjects"] as? JsonObject
            val dates = root["dates"] as? JsonObject
            val per = dates?.get("per_subject_exam_dates") as? JsonObject
            val list = listOf("grade12_ensani" to 12, "grade11_ensani" to 11).flatMap { (k, g) ->
                (subjects?.get(k) as? JsonArray).orEmpty().mapNotNull { e ->
                    val o = e as? JsonObject ?: return@mapNotNull null
                    val id = o["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                    Subj(id, Titles.unparen(ir.konkur.planner.data.SubjectFa.name(id, o["title_fa"]?.jsonPrimitive?.contentOrNull)), g, o["coef_1406"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                        o["type"]?.jsonPrimitive?.contentOrNull ?: "", o["format"]?.jsonPrimitive?.contentOrNull ?: "",
                        o["exam_minutes"]?.jsonPrimitive?.intOrNull, o["barm_fa"]?.jsonPrimitive?.contentOrNull, BOOK[id],
                        (per?.get(id) as? JsonPrimitive)?.contentOrNull)
                }
            }
            (list to (dates ?: JsonObject(emptyMap()))).also { cache = it }
        }
    }

    private fun str(o: JsonObject, k: String) = ((o[k] as? JsonObject)?.get("value") as? JsonPrimitive)?.contentOrNull

    /** estimated defaults: grade 12 from the Khordad window start every two days, grade 11 on the days between; time from the file */
    /**
     * v8b (audit crash 4): what «ذخیره» writes. Edits are kept apart from the defaults (which load later), the نهایی range is
     * min..max of ALL dates (defaults + edits, never just the edited one), and settings change only when the range really changed.
     * Returns (edits to store, new settings or null = no re-plan needed); null settings too while the defaults are not loaded yet.
     */
    fun saveRange(defaults: Map<String, String>, edits: Map<String, String>, st: PlanSettings): Pair<Map<String, String>, PlanSettings?> {
        val changed = edits.filter { (k, v) -> defaults[k] != v }
        if (defaults.isEmpty()) return changed to null
        val all = (defaults + edits).values.mapNotNull { parse(it)?.first }
        if (all.isEmpty()) return changed to null
        val start = JalaliDate.ofEpochDay(all.min()).toString(); val end = JalaliDate.ofEpochDay(all.max()).toString()
        return changed to if (start == st.nahaeiStartJalali && end == st.nahaeiEndJalali) null else st.copy(nahaeiStartJalali = start, nahaeiEndJalali = end)
    }

    fun defaults(ctx: android.content.Context, st: PlanSettings, repo: Repository): Map<String, String> {
        val (list, d) = load(ctx)
        val s12 = JalaliDate.parseOrNull(st.nahaeiStartJalali)?.toEpochDay() ?: JalaliDate.parseOrNull(str(d, "khordad_1406_grade12_start"))?.toEpochDay()
            ?: repo.engine.planner.nahaeiWindow(st).first
        val s11 = JalaliDate.parseOrNull(str(d, "khordad_1406_grade11_start"))?.toEpochDay() ?: (s12 + 1)
        val time = str(d, "exam_start_time") ?: "07:30"
        var i12 = 0; var i11 = 0
        return list.associate { sj ->
            sj.id to (sj.fixedDate ?: "${JalaliDate.ofEpochDay(if (sj.grade == 12) s12 + 2L * i12++ else s11 + 2L * i11++)} $time")
        }
    }

    fun parse(v: String?): Pair<Long, Int>? {
        v ?: return null
        val d = JalaliDate.parseOrNull(v.substringBefore(' ').trim())?.toEpochDay() ?: return null
        val t = v.substringAfter(' ', "07:30").split(':').let { (it.getOrNull(0)?.toIntOrNull() ?: 7) * 60 + (it.getOrNull(1)?.toIntOrNull() ?: 30) }
        return d to t
    }
}

@Composable
fun ExamDatesScreen(vm: MainViewModel, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val appS by vm.appPrefs.collectAsStateWithLifecycle()
    val st by vm.settings.collectAsStateWithLifecycle()
    val a = appS ?: return
    val repo = KonkurApp.repo
    // v6: parsed / computed off the main thread (the screen opens at once, the rows appear when ready)
    val subjects by produceState(emptyList<ExamDates.Subj>()) { value = withContext(Dispatchers.Default) { ExamDates.load(ctx).first } }
    val defaults by produceState(emptyMap<String, String>(), st) { value = withContext(Dispatchers.Default) { st?.let { ExamDates.defaults(ctx, it, repo) } ?: emptyMap() } }
    var edit by remember { mutableStateOf<String?>(null) }
    // v8b: edits kept apart from the defaults; the list is rebuilt when the defaults finish loading
    var edits by remember(a.examDates) { mutableStateOf(a.examDates) }
    val dates = defaults + edits
    SettingsPage("تاریخ امتحانات نهایی", onBack, "تا اعلام برنامه‌ی رسمی، تاریخ‌ها تخمینی خرداد است") {
        listOf(12, 11).forEach { g ->
            SectionTitle(if (g == 12) "پایه‌ی دوازدهم" else "پایه‌ی یازدهم، ترمیم")
            subjects.filter { it.grade == g }.forEach { sj ->
                val v = dates[sj.id]
                val custom = dates[sj.id] != defaults[sj.id] || a.examDates.containsKey(sj.id)
                SettingRow(sj.title, (ExamDates.parse(v)?.let { (d, t) -> "${Fa.date(d, true)} ساعت ${Fa.clock(t)}" } ?: "") + if (custom) "" else " · تخمینی",
                    Icons.Filled.Event, onClick = { edit = sj.id })
            }
        }
        Spacer(Modifier.height(10.dp))
        if (subjects.isEmpty() || defaults.isEmpty()) Text("در حال خواندن تاریخ‌ها…", style = MaterialTheme.typography.bodySmall)
        GradientButton("ذخیره و چیدن دوباره‌ی برنامه", Modifier.fillMaxWidth(), Icons.Filled.Check) {
            val s0 = st ?: return@GradientButton
            if (defaults.isEmpty()) return@GradientButton
            val (changed, ns) = ExamDates.saveRange(defaults, edits, s0)
            vm.updateApp { it.copy(examDates = changed) }
            if (ns != null) vm.saveSettings(ns)
            onBack()
        }
        TextButton({ edits = emptyMap() }, Modifier.fillMaxWidth()) { AutoText("برگشت به تاریخ‌های تخمینی") }
        Spacer(Modifier.height(30.dp))
    }
    edit?.let { id ->
        val (d0, t0) = ExamDates.parse(dates[id]) ?: (LocalDate.now().toEpochDay() to 450)
        var day by remember(id) { mutableStateOf(d0) }
        var pickTime by remember(id) { mutableStateOf(false) }
        if (!pickTime) JalaliDatePickerDialog(initial = day, onDismiss = { edit = null }) { d -> day = d; pickTime = true }
        else TimePickerDialog("ساعت امتحان", t0, onDismiss = { edit = null }) { t ->
            edits = edits + (id to "${JalaliDate.ofEpochDay(day)} ${"%02d:%02d".format(t / 60, t % 60)}"); edit = null
        }
    }
}

/* ============================ نهایی و ترمیم ============================ */

@Composable
fun NahaeiScreen(vm: MainViewModel, onBack: () -> Unit, go: (String) -> Unit) {
    val st by vm.settings.collectAsStateWithLifecycle()
    val appS by vm.appPrefs.collectAsStateWithLifecycle()
    // v12: rows computed once per plan version on Dispatchers.Default (NahaeiCalc); the screen opens at once with a skeleton
    LaunchedEffect(vm.planVersion, st, appS?.examDates) { vm.loadNahaei() }
    val state by vm.nahaei.collectAsStateWithLifecycle()
    val today = remember { LocalDate.now().toEpochDay() }
    var open by remember { mutableStateOf<String?>(null) }
    val s = state
    LazySettingsPage("نهایی و ترمیم", onBack, "امتحان‌های نهایی پایه‌ی یازدهم و دوازدهم") {
        item(key = "dates") {
            OutlinedButton({ go("exam_dates") }, Modifier.fillMaxWidth()) { Icon(Icons.Filled.EditCalendar, null); Spacer(Modifier.width(6.dp)); AutoText("تنظیم تاریخ امتحان‌ها") }
            Spacer(Modifier.height(8.dp))
        }
        if (s == null) {
            items(6, key = { "sk$it" }) { SkeletonCard() }
            return@LazySettingsPage
        }
        listOf(12, 11).forEach { g ->
            item(key = "h$g") { SectionTitle(if (g == 12) "پایه‌ی دوازدهم" else "پایه‌ی یازدهم، ترمیم") }
            items(s.rows.filter { it.grade == g }, key = { "r" + it.id }) { r -> NahaeiCard(r, today, open == r.id) { open = if (open == r.id) null else r.id } }
        }
        item(key = "tables") { Column {
        Spacer(Modifier.height(10.dp))
        val v5 = s.v5
        val alloc = v5?.allocation.orEmpty()
        if (alloc.isNotEmpty()) SectionCard(title = "جدول وزن درس‌ها", icon = Icons.Filled.TableChart) {
            v5?.loadLine?.let { Text(it, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 4.dp)) }
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                listOf("درس" to 2f, "ضریب" to 1f, "سختی" to 1f, "سهم" to 1f, "دقیقه" to 1f).forEach { (h, w) ->
                    Text(h, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(w), textAlign = TextAlign.Center)
                }
            }
            alloc.sortedByDescending { it.share }.forEach { r ->
                val hi = r.importance >= 2.5
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(r.title, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(2f))
                    Text(if (r.coefficient > 0) Fa.text("%.1f".format(r.coefficient)) else "—", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    Text(Fa.text("%.1f".format(r.difficulty)), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    Text(ir.konkur.planner.ui.components.Pct.of(r.share), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                        color = if (hi) ir.konkur.planner.ui.theme.LocalK.current.danger else MaterialTheme.colorScheme.onSurface)
                    Text(Fa.digits(r.minutes), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                }
            }
            Text("سهم هر درس از دقیقه‌های این هفته؛ ضریب کنکور، فاصله‌ی سطح، حجم باقی‌مانده و سختی آن را تعیین می‌کنند", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 6.dp))
        }
        val fins = v5?.finals.orEmpty().filter { it.weight > 0 }
        if (fins.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            SectionCard(title = "وزن امتحان‌های نهایی در سابقه", icon = Icons.Filled.School) {
                fins.sortedByDescending { it.weight }.forEach { f ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(f.title, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(2f))
                        Text(Fa.text("%.1f".format(f.weight)), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                        Text(f.hoursLine, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(2f), textAlign = TextAlign.Center)
                    }
                }
                Text("تشریحی روزانه اول به درس پروزن‌تری می‌رسد که مدتی تمرین نشده", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 6.dp))
            }
        }
        if (alloc.isEmpty()) Text("جدول وزن بعد از چیدن دوباره‌ی برنامه نمایش داده می‌شود", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(30.dp))
        } }
    }
}

/** v12: grey placeholder while the rows are computed */
@Composable
private fun SkeletonCard() {
    Box(Modifier.fillMaxWidth().padding(vertical = 5.dp).height(72.dp).clip(RoundedCornerShape(16.dp))
        .background(MaterialTheme.colorScheme.surfaceContainerHigh))
}

@Composable
private fun NahaeiCard(r: NahaeiCalc.Row, today: Long, isOpen: Boolean, onTap: () -> Unit) {
    val left = r.day - today
    KCard(Modifier.fillMaxWidth().padding(vertical = 5.dp).tap(onClick = onTap)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).clip(RoundedCornerShape(5.dp)).background(subjectColor(r.subjectId)))
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(r.title, style = MaterialTheme.typography.titleSmall)
                Text("${Fa.date(r.day, true)} ساعت ${Fa.clock(r.minute)}" + (r.examMinutes?.let { " · ${Fa.digits(it)} دقیقه" } ?: ""), style = MaterialTheme.typography.bodySmall)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(Fa.digits(left.coerceAtLeast(0)), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Text("روز", style = MaterialTheme.typography.labelSmall)
            }
        }
        Text("تشریحی در برنامه: ${Fa.digits(r.sessions)} جلسه · ${hoursText(r.minutes)}" +
            (r.mocks.takeIf { it > 0 }?.let { " · ${Fa.digits(it)} امتحان کامل" } ?: ""), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
        r.passLine?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 2.dp)) }
        if (isOpen) {
            HorizontalDivider(Modifier.padding(vertical = 6.dp))
            r.barm?.let { Text("بارم: " + Titles.unparen(it), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 4.dp)) }
            if (r.items.isEmpty()) Text("جلسه‌های تشریحی این درس با نزدیک شدن امتحان در برنامه می‌آیند", style = MaterialTheme.typography.bodySmall)
            r.items.forEach { it2 ->
                Row(Modifier.padding(vertical = 3.dp)) {
                    Text(Fa.date(it2.day, false), style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(78.dp))
                    Text(it2.title, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Text(Fa.duration(it2.minutes), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

/* ============================ حذفیات ============================ */

@Composable
fun ExclusionsScreen(vm: ir.konkur.planner.ui.MainViewModel, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var root by remember { mutableStateOf<JsonObject?>(null) }
    var failed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        root = withContext(Dispatchers.IO) { runCatching { Json.parseToJsonElement(ctx.assets.open("data/exclusions.json").bufferedReader().use { it.readText() }).jsonObject }.getOrNull() }
        failed = root == null
    }
    // v6: books is {bookId: [entries]} (schema v3); every book gets its real title, a scope filter and open/close
    var scope by remember { mutableStateOf("all") }
    var open by remember { mutableStateOf(setOf<String>()) }
    SettingsPage("حذفیات", onBack, "بخش‌هایی که در کنکور یا نهایی نمی‌آید") {
        val r = root
        if (r == null) {
            if (failed) EmptyState(Icons.Filled.ContentCut, "فهرست حذفیات باز نشد", "برنامه را یک بار ببند و باز کن.")
            else Text("در حال بارگذاری", style = MaterialTheme.typography.bodySmall)
            return@SettingsPage
        }
        KCard(Modifier.fillMaxWidth()) {
            AutoText("مبنای این فهرست", style = MaterialTheme.typography.titleSmall)
            r["basis_fa"]?.jsonPrimitive?.contentOrNull?.let { Text(Titles.unparen(it), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp)) }
            Text("فهرست رسمی ۱۴۰۶ هنوز منتشر نشده؛ هر وقت منتشر شود همین فهرست به‌روز می‌شود.", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 4.dp))
        }
        Spacer(Modifier.height(10.dp))
        MyDroppedLessons(vm)
        Spacer(Modifier.height(10.dp))
        Segmented(listOf("all", "konkur", "nahaei"), scope, { when (it) { "all" -> "همه"; "konkur" -> "کنکور"; else -> "نهایی" } }) { scope = it }
        Spacer(Modifier.height(10.dp))
        fun str(o: JsonObject, k: String) = (o[k] as? JsonPrimitive)?.contentOrNull
        val unofficial = (r["unofficial"] as? JsonArray).orEmpty().mapNotNull { it as? JsonObject }
        val books: List<Pair<String, List<JsonObject>>> = when (val bs = r["books"]) {
            is JsonObject -> bs.entries.map { (k, v) -> k to ((v as? JsonArray)?.mapNotNull { it as? JsonObject } ?: ((v as? JsonObject)?.let { o ->
                (o["items"] ?: o["exclusions"] ?: o["entries"]) as? JsonArray }?.mapNotNull { it as? JsonObject } ?: emptyList())) }
            is JsonArray -> bs.mapNotNull { it as? JsonObject }.groupBy { str(it, "book_id") ?: "" }.toList()
            else -> emptyList()
        }.map { (k, list) -> k to (list + unofficial.filter { str(it, "book_id") == k }) }
        books.forEach { (id, all) ->
            val items = all.filter { e -> val sc = str(e, "scope") ?: "konkur"; scope == "all" || sc == scope || sc == "both" }
            val book = vm.data.books.firstOrNull { it.id == id }
            val title = book?.let { ir.konkur.engine.Grades.longLabel(it) ?: Fa.text(it.title) } ?: id
            val isOpen = id in open
            KCard(Modifier.fillMaxWidth().padding(vertical = 4.dp), onClick = { open = if (isOpen) open - id else open + id }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ContentCut, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        AutoText(Titles.unparen(title), style = MaterialTheme.typography.titleSmall)
                        AutoText(if (items.isEmpty()) "در این بخش حذفی ندارد" else "${Fa.digits(items.size)} مورد", style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(if (isOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, if (isOpen) "بستن" else "باز کردن")
                }
                if (isOpen) items.forEach { e ->
                    val sc = when (str(e, "scope")) { "nahaei" -> "نهایی"; "both" -> "کنکور و نهایی"; else -> "کنکور" }
                    val where = listOfNotNull(str(e, "lesson_n")?.toIntOrNull()?.let { "درس ${Fa.digits(it)}" }, str(e, "pages")?.let { "صفحه‌ی ${Fa.text(it)}" }).joinToString("، ")
                    val official = str(e, "source_type") == "official"
                    Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                        Text(Fa.text(Titles.unparen(listOf(where, str(e, "section_fa").orEmpty()).filter { it.isNotBlank() }.joinToString(": "))),
                            style = MaterialTheme.typography.bodyMedium)
                        Text(sc + " · " + if (official) "منبع رسمی" else "منبع غیررسمی، با احتیاط", style = MaterialTheme.typography.labelSmall,
                            color = if (official) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        Spacer(Modifier.height(30.dp))
    }
}

/* ============================ v11 مباحث حذفی من ============================ */

/** v11: lessons the student drops by choice (PlanSettings.droppedLessons). v15.2: also a single section of a lesson
 *  (PlanSettings.droppedSections, «bookId:n:sectionIndex»), both reversible (progress is never touched). A toggle saves the settings;
 *  the (debounced) re-plan gives the freed time back in the plan's order (first read → short reviews → later passes) and the line
 *  says plainly what changed: «حدود ۲ ساعت آزاد شد؛ خواندن اول از ۸۶٪ به ۸۸٪، ۲ درس دیگر جا شد». No extra plan runs. */
@Composable
fun MyDroppedLessons(vm: ir.konkur.planner.ui.MainViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val meta by vm.meta.collectAsStateWithLifecycle()
    var openBook by remember { mutableStateOf<String?>(null) }
    var openLesson by remember { mutableStateOf<String?>(null) }
    var effect by remember { mutableStateOf<String?>(null) }
    var showAll by remember { mutableStateOf(false) }
    // the coverage before the change + the minutes it frees, waiting for the re-plan that follows the save
    var pending by remember { mutableStateOf<Triple<ir.konkur.engine.CoverageReport?, Int, Boolean>?>(null) }
    val version = vm.planVersion
    LaunchedEffect(version) {
        val p = pending ?: return@LaunchedEffect
        val after = withContext(Dispatchers.Default) { runCatching { vm.repo.meta().stats?.syllabus }.getOrNull() }
        effect = ir.konkur.engine.Coverage.changeLine(p.first, after, if (p.third) -p.second else p.second, p.third)
        pending = null
    }
    val books = remember(vm.data) {
        vm.data.books.filter { b -> b.inKonkur && vm.data.subjectById[b.subjectId]?.let { s -> s.coefficient > 0 && !s.farhangianOnly } == true }
    }
    fun change(next: ir.konkur.engine.PlanSettings, freed: Int, restored: Boolean) {
        pending = Triple(meta?.stats?.syllabus ?: runCatching { vm.repo.meta().stats?.syllabus }.getOrNull(), freed, restored)
        effect = "برنامه دوباره چیده می‌شود…"
        vm.saveSettings(next)
    }
    KCard(Modifier.fillMaxWidth()) {
        AutoText("مباحث حذفی من", style = MaterialTheme.typography.titleSmall)
        Text("درس یا بخشی از درس را که خودت تصمیم گرفتی برای کنکور نخوانی خاموش کن؛ وقتش به همان ترتیب برنامه برمی‌گردد: اول خواندن اول بقیه‌ی درس‌ها، بعد مرورهای کوتاه، بعد خواندن‌های بعدی. هر وقت خواستی دوباره روشنش کن؛ چیزی از ثبت‌هایت پاک نمی‌شود. امتحان نهایی آن درس سر جایش می‌ماند.",
            style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
        val dropped = settings.droppedLessons
        val droppedS = settings.droppedSections
        if (dropped.isNotEmpty() || droppedS.isNotEmpty()) Text(listOfNotNull(dropped.size.takeIf { it > 0 }?.let { "${Fa.digits(it)} درس" },
            droppedS.size.takeIf { it > 0 }?.let { "${Fa.digits(it)} بخش" }).joinToString(" و ") + " حذف شده", style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 4.dp))
        effect?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 4.dp)) }
        if (!showAll) TextButton(onClick = { showAll = true }) { Text("انتخاب درس‌ها") }
        if (showAll) books.forEach { b ->
            val isOpen = openBook == b.id
            val n = b.lessons.count { "${b.id}:${it.n}" in dropped }
            val ns = droppedS.count { it.startsWith(b.id + ":") }
            SettingRow(Titles.unparen(Grades.longLabel(b) ?: Fa.text(b.title)), listOfNotNull(n.takeIf { it > 0 }?.let { "${Fa.digits(it)} درس حذف شده" },
                ns.takeIf { it > 0 }?.let { "${Fa.digits(it)} بخش حذف شده" }).joinToString("، ").ifBlank { null }, null,
                onClick = { openBook = if (isOpen) null else b.id }) { Icon(if (isOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null) }
            if (isOpen) b.lessons.forEach { l ->
                val key = "${b.id}:${l.n}"
                val on = key in dropped
                SwitchRow("درس ${Fa.digits(l.n)}: ${Titles.unparen(Fa.text(l.title))}", if (on) "حذف به انتخاب خودم" else null, on) { v ->
                    val freed = ir.konkur.planner.data.CoverageText.freedMinutes(meta?.catalog.orEmpty(), key)
                    change(settings.copy(droppedLessons = if (v) dropped + key else dropped - key), freed, restored = !v)
                }
                // v15.2: one section of the lesson (its Konkur pages) — shown when the lesson has two or more sections
                val secs = l.sections.withIndex().filter { (_, s) -> (s.mustReadKonkur ?: s.mustRead) && l.konkurPages.any { it in s.startPage..maxOf(s.startPage, s.endPage) } }
                if (!on && secs.size >= 2) {
                    val lk = key
                    TextButton(onClick = { openLesson = if (openLesson == lk) null else lk }) {
                        Text(if (openLesson == lk) "بستن بخش‌ها" else "بخش‌های این درس", style = MaterialTheme.typography.labelMedium)
                    }
                    if (openLesson == lk) secs.forEach { (i, s) ->
                        val sk = ir.konkur.engine.SectionDrops.key(b.id, l.n, i)
                        val sOn = sk in droppedS
                        val name = (s.note?.substringBefore(" —")?.trim()?.takeIf { it.isNotBlank() } ?: s.type.fa)
                        val pages = l.konkurPages.count { it in s.startPage..maxOf(s.startPage, s.endPage) }
                        SwitchRow("بخش: ${Fa.text(name)} (صفحه‌ی ${Fa.digits(s.startPage)} تا ${Fa.digits(maxOf(s.startPage, s.endPage))})", if (sOn) "حذف به انتخاب خودم" else null, sOn) { v ->
                            val share = if (l.konkurPages.isEmpty()) 0.0 else pages.toDouble() / l.konkurPages.size
                            val freed = ir.konkur.planner.data.CoverageText.freedMinutes(meta?.catalog.orEmpty(), key, share)
                            change(settings.copy(droppedSections = if (v) droppedS + sk else droppedS - sk), freed, restored = !v)
                        }
                    }
                }
            }
        }
    }
}

/* ============================ مرکز اجازه‌ها ============================ */

@Composable
fun PermissionsScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    var tick by remember { mutableStateOf(0) }
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycle) {
        val o = androidx.lifecycle.LifecycleEventObserver { _, e -> if (e == androidx.lifecycle.Lifecycle.Event.ON_RESUME) tick++ }
        lifecycle.lifecycle.addObserver(o); onDispose { lifecycle.lifecycle.removeObserver(o) }
    }
    val items = remember(tick) { Permissions.all(ctx) }
    SettingsPage("اجازه‌ها", onBack, "هر کدام را بزن تا صفحه‌ی همان تنظیم باز شود") {
        items.forEach { p ->
            KCard(Modifier.fillMaxWidth().padding(vertical = 5.dp).tap { runCatching { ctx.startActivity(p.intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (p.granted) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline, null,
                        tint = if (p.granted) ir.konkur.planner.ui.theme.LocalK.current.success else if (p.important) ir.konkur.planner.ui.theme.LocalK.current.danger else ir.konkur.planner.ui.theme.LocalK.current.warning)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(p.title, style = MaterialTheme.typography.titleSmall)
                        Text(p.why, style = MaterialTheme.typography.bodySmall)
                    }
                    Text(if (p.granted) "فعال" else "فعال کن", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        SectionCard(title = "قفل تمرکز روی سامسونگ", icon = Icons.Filled.Shield) {
            Text("تنظیمات ← دسترس‌پذیری ← برنامه‌های نصب‌شده ← «${ir.konkur.planner.focus.GuardStore.serviceLabel(ctx)}» ← روشن. " +
                "اگه سامسونگ نوشت «تنظیم محدودشده»: تنظیمات ← برنامه‌ها ← برنامه‌ریز کنکور ← منوی سه‌نقطه‌ی بالا ← «اجازه به تنظیمات محدودشده»، بعد دوباره روشنش کن. " +
                "برنامه فقط اسم برنامه‌ی جلوی صفحه و آدرس سایت توی مرورگر رو می‌بینه، چیزی ذخیره یا ارسال نمی‌شه.",
                style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(8.dp))
        SectionCard(title = "گوشی‌های سامسونگ", icon = Icons.Filled.BatteryChargingFull) {
            Text("تنظیمات ← مراقبت از باتری ← محدودیت‌های مصرف ← «برنامه‌های هرگز در حالت خواب» ← برنامه‌ریز کنکور را اضافه کن. " +
                "در تنظیمات اعلان‌ها هم سبک اعلان را «جزئیات» و «نمایش به‌صورت پنجره‌ی بازشو» بگذار تا اعلان‌ها حتی وقتی برنامه باز است بالای صفحه بیایند.",
                style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(30.dp))
    }
}

object Permissions {
    class P(val title: String, val why: String, val granted: Boolean, val important: Boolean, val intent: Intent)
    fun all(ctx: android.content.Context): List<P> {
        val pkg = ctx.packageName
        val nm = ctx.getSystemService(android.app.NotificationManager::class.java)
        val am = ctx.getSystemService(android.app.AlarmManager::class.java)
        val pm = ctx.getSystemService(android.os.PowerManager::class.java)
        val app = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$pkg"))
        val notifIntent = if (Build.VERSION.SDK_INT >= 26) Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, pkg) else app
        val studyCh = if (Build.VERSION.SDK_INT >= 26) nm.getNotificationChannel(ir.konkur.planner.notify.Notifications.CH_STUDY) else null
        val usageOk = runCatching {
            val ao = ctx.getSystemService(android.app.AppOpsManager::class.java)
            @Suppress("DEPRECATION") ao.checkOpNoThrow(android.app.AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), pkg) == android.app.AppOpsManager.MODE_ALLOWED
        }.getOrDefault(false)
        return listOfNotNull(
            P("اعلان‌ها", "برای زنگ شروع و پایان جلسه، ثبت سریع و زمان‌سنج", nm.areNotificationsEnabled(), true, notifIntent),
            if (Build.VERSION.SDK_INT >= 26) P("اعلان شروع جلسه به‌صورت بازشو", "اهمیت کانال «شروع جلسه» باید «زیاد» باشد تا حتی داخل برنامه هم بالای صفحه بیاید",
                (studyCh?.importance ?: 4) >= android.app.NotificationManager.IMPORTANCE_HIGH, true,
                Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, pkg).putExtra(Settings.EXTRA_CHANNEL_ID, ir.konkur.planner.notify.Notifications.CH_STUDY)) else null,
            if (Build.VERSION.SDK_INT >= 31) P("زنگ دقیق سر ساعت", "تا اعلان شروع جلسه دقیقاً سر وقت بیاید، نه چند دقیقه دیرتر",
                am.canScheduleExactAlarms(), true, Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$pkg"))) else null,
            P("بدون محدودیت باتری", "تا گوشی برنامه را در خواب نبرد و زنگ‌ها جا نمانند",
                pm.isIgnoringBatteryOptimizations(pkg), true, Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:$pkg"))),
            if (Build.VERSION.SDK_INT >= 34) P("زنگ تمام‌صفحه", "برای زنگ قوی جلسه روی صفحه‌ی قفل", nm.canUseFullScreenIntent(), false,
                Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, Uri.parse("package:$pkg"))) else null,
            P("دسترسی مزاحم نشوید", "برای ساکت کردن گوشی در جلسه‌ی تمرکز، اختیاری", nm.isNotificationPolicyAccessGranted, false, Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)),
            P("آمار استفاده از گوشی", "برای گزارش زمان گوشی و هشدار برنامه‌های سرگرمی در جلسه، اختیاری", usageOk, false, Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)),
            P("نمایش روی برنامه‌های دیگر", "برای یادآوری تمرکز روی برنامه‌ی سرگرمی، اختیاری", Settings.canDrawOverlays(ctx), false,
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$pkg"))),
            // v7 blocker: the accessibility service sees which app / site is in front during a study block
            P("قفل تمرکز (دسترس‌پذیری)", "برای بستن اینستاگرام، تلگرام، ایکس و چت‌جی‌پی‌تی فقط وسط جلسه", ir.konkur.planner.focus.GuardStore.accessibilityOn(ctx), false,
                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)),
            P("قفل سخت: جلوگیری از حذف", "فقط اگه «قفل سخت» رو روشن کردی؛ خاموش کردنش ۲۴ ساعت طول می‌کشه", ir.konkur.planner.focus.GuardStore.adminOn(ctx), false,
                ir.konkur.planner.focus.GuardStore.adminIntent(ctx))
        )
    }
}

/* ============================ مرکز مشاور ============================ */

@Composable
fun AdvisorHubScreen(vm: MainViewModel, onBack: () -> Unit, go: (String) -> Unit) {
    val ctx = LocalContext.current
    var tab by remember { mutableStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("مشاور", "پیشنهاد، نکته و روش خواندن", onBack)
        val tabs = listOf("پیشنهادها", "نکته‌ها", "روش خواندن", "آنلاین")
        TabRow(tab) { tabs.forEachIndexed { i, t -> Tab(tab == i, { tab = i }, text = { AutoText(t) }) } }
        Box(Modifier.weight(1f)) {
            when (tab) {
                0 -> AdvisorScreen(vm) { onBack() }
                1 -> TipsTab()
                2 -> MethodsTab(vm)
                else -> OnlineAdvisorTab(vm)
            }
        }
    }
}

@Composable
private fun TipsTab() {
    val ctx = LocalContext.current
    var cat by remember { mutableStateOf<String?>(null) }
    var q by remember { mutableStateOf("") }
    var cats by remember { mutableStateOf<List<String>>(emptyList()) }
    var list by remember { mutableStateOf<List<Tip>>(emptyList()) }
    LaunchedEffect(Unit) { cats = withContext(Dispatchers.Default) { Tips.categories(ctx) } }
    LaunchedEffect(cat, q) { list = withContext(Dispatchers.Default) { Tips.search(ctx, q, cat).take(200) } }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        OutlinedTextField(q, { q = it }, Modifier.fillMaxWidth().padding(top = 8.dp), label = { AutoText("جستجو در نکته‌ها") }, singleLine = true)
        androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), contentPadding = PaddingValues(vertical = 6.dp)) {
            item { FilterChip(cat == null, { cat = null }, { AutoText("همه", singleLine = true) }) }
            items(cats.size) { i -> FilterChip(cat == cats[i], { cat = cats[i] }, { AutoText(cats[i], singleLine = true) }) }
        }
        if (list.isEmpty()) Text("نکته‌ای پیدا نشد", style = MaterialTheme.typography.bodyMedium)
        androidx.compose.foundation.lazy.LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 40.dp)) {
            items(list.size) { i ->
                val t = list[i]
                KCard(Modifier.fillMaxWidth()) {
                    Text(t.subcategory.ifBlank { t.category }, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(t.text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 3.dp))
                }
            }
        }
    }
}

@Composable
private fun MethodsTab(vm: MainViewModel) {
    val ctx = LocalContext.current
    var root by remember { mutableStateOf<JsonObject?>(null) }
    val prof by vm.profile.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { root = withContext(Dispatchers.IO) { runCatching { Json.parseToJsonElement(ctx.assets.open("data/methods.json").bufferedReader().use { it.readText() }).jsonObject }.getOrNull() } }
    Column(Modifier.fillMaxSize().verticalScrollSafe().padding(horizontal = 16.dp, vertical = 8.dp)) {
        val r = root
        if (r == null) { Text("روش‌های خواندن در این نسخه بارگذاری نشد", style = MaterialTheme.typography.bodyMedium); return@Column }
        val subjects = r["subjects"]
        val entries = when (subjects) { is JsonObject -> subjects.entries.map { it.key to it.value }; is JsonArray -> subjects.mapIndexed { i, e -> (e.jsonObject["subject_id"]?.jsonPrimitive?.contentOrNull ?: "$i") to e }; else -> emptyList() }
        entries.forEach { (sid, v) ->
            val o = v as? JsonObject ?: return@forEach
            val title = o["title_fa"]?.jsonPrimitive?.contentOrNull ?: vm.subjectTitle(sid)
            val lvl = prof?.levels?.get(sid)?.name?.lowercase()
            SectionCard(title = Titles.unparen(title), icon = Icons.Filled.MenuBook) {
                val lv = when (lvl) { "zero", "very_weak" -> "very_weak"; null -> "medium"; else -> lvl }
                listOf("tasti" to "روش تستی", "tashrihi" to "روش تشریحی").forEach { (mk, mt) ->
                    val steps = ((o[mk] as? JsonObject)?.get("steps") as? JsonArray) ?: return@forEach
                    Text(mt, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 6.dp))
                    steps.forEachIndexed { i, sx ->
                        val so = sx as? JsonObject ?: return@forEachIndexed
                        val name = so["name"]?.jsonPrimitive?.contentOrNull.orEmpty()
                        val what = so["what"]?.jsonPrimitive?.contentOrNull.orEmpty()
                        val m = (so["minutes"] as? JsonObject)?.get(lv)?.jsonPrimitive?.intOrNull
                        Row(Modifier.padding(vertical = 4.dp)) {
                            Text("${Fa.digits(i + 1)}.", style = MaterialTheme.typography.labelLarge, modifier = Modifier.width(26.dp))
                            Column(Modifier.weight(1f)) {
                                Text(Titles.unparen(name), style = MaterialTheme.typography.titleSmall)
                                if (what.isNotBlank()) Text(Titles.unparen(what), style = MaterialTheme.typography.bodySmall)
                            }
                            if (m != null) Text(Fa.duration(m), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun Modifier.verticalScrollSafe(): Modifier = this.then(Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()))

@Composable
private fun OnlineAdvisorTab(vm: MainViewModel) {
    val ctx = LocalContext.current
    val appS by vm.appPrefs.collectAsStateWithLifecycle()
    val a = appS ?: return
    val scope = rememberCoroutineScope()
    var prov by remember { mutableStateOf(Providers.of(a.llmProvider)) }
    var ep by remember(prov) { mutableStateOf(if (prov.id == a.llmProvider && a.llmEndpoint.isNotBlank()) a.llmEndpoint else prov.endpoint) }
    var model by remember(prov) { mutableStateOf(if (prov.id == a.llmProvider) a.llmModel else prov.models.firstOrNull().orEmpty()) }
    var key by remember(prov) { mutableStateOf(SecureStore.keyFor(ctx, prov.id)) }
    var status by remember { mutableStateOf<String?>(null) }
    var answer by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().verticalScrollSafe().padding(16.dp)) {
        Text("کلید خودت را وارد کن؛ کلید فقط روی همین گوشی و رمزگذاری‌شده نگه داشته می‌شود. فقط خلاصه‌ی عملکرد بدون نام فرستاده می‌شود.", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(8.dp))
        ChoiceChips(Providers.ALL, prov, { it.fa }) { prov = it }
        OutlinedTextField(ep, { ep = it }, Modifier.fillMaxWidth(), label = { AutoText("آدرس") }, singleLine = true)
        if (prov.models.isNotEmpty()) ChoiceChips(prov.models, model, { it }) { model = it }
        OutlinedTextField(model, { model = it }, Modifier.fillMaxWidth(), label = { AutoText("مدل") }, singleLine = true)
        OutlinedTextField(key, { key = it }, Modifier.fillMaxWidth(), label = { AutoText("کلید ${prov.keyHint}") }, singleLine = true,
            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation())
        SwitchRow("استفاده از مشاور آنلاین", null, a.llmEnabled) { on -> vm.updateApp { it.copy(llmEnabled = on) } }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button({
                // v9: the key is saved only in SecureStore; a failed save is shown, never «ذخیره شد»
                val ok = SecureStore.setKeyFor(ctx, prov.id, key)
                vm.updateApp { it.copy(llmProvider = prov.id, llmEndpoint = ep, llmModel = model, llmKey = "") }
                status = if (ok) "ذخیره شد" else "ذخیره‌ی کلید نشد؛ دوباره امتحان کن"
            }, Modifier.weight(1f)) { AutoText("ذخیره") }
            OutlinedButton({
                status = "در حال آزمایش…"
                scope.launch { status = LlmClient.test(prov, ep, model, key).fold({ "اتصال برقرار است: $it" }, { "اتصال نشد: ${it.message}" }) }
            }, Modifier.weight(1f)) { AutoText("آزمایش اتصال") }
        }
        status?.let { Text(it, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 6.dp)) }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton({
                answer = "در حال گرفتن پیشنهاد…"
                scope.launch {
                    val c = runCatching { KonkurApp.repo.advisorContext() }.getOrNull()
                    answer = if (c == null) "اول برنامه ساخته شود" else runCatching { LlmClient.chat(prov, ep, model, key, LlmClient.advisorPrompt(c)) }.getOrElse { "اتصال نشد: ${it.message}" }
                }
            }, Modifier.weight(1f)) { AutoText("پیشنهاد آنلاین") }
            OutlinedButton({
                scope.launch {
                    val c = runCatching { KonkurApp.repo.advisorContext() }.getOrNull() ?: return@launch
                    val text = LlmClient.advisorPrompt(c)
                    ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), "ارسال به Hark").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }, Modifier.weight(1f)) { AutoText("ارسال به Hark") }
        }
        answer?.let { KCard(Modifier.fillMaxWidth().padding(top = 8.dp)) { Text(Titles.unparen(it), style = MaterialTheme.typography.bodyMedium) } }
        Spacer(Modifier.height(30.dp))
    }
}
