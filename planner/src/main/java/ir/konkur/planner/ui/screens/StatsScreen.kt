package ir.konkur.planner.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import ir.konkur.planner.ui.components.PlannerText as Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.Fa
import ir.konkur.engine.Jalali
import ir.konkur.engine.JalaliDate
import ir.konkur.planner.data.DayAgg
import ir.konkur.planner.data.SubjectAgg
import ir.konkur.planner.data.Usage
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import ir.konkur.planner.ui.theme.LocalK
import ir.konkur.planner.ui.theme.subjectColor
import java.time.LocalDate

private data class Bucket(val label: String, val from: Long, val to: Long)

private fun buckets(period: String, today: Long): List<Bucket> = when (period) {
    "week" -> (0 until 10).map { i ->
        val sat = today - Fa.WEEK.indexOf(LocalDate.ofEpochDay(today).dayOfWeek) - 7L * i
        Bucket(Fa.date(sat, false), sat, sat + 6)
    }
    "month" -> (0 until 6).map { i ->
        val j = JalaliDate.ofEpochDay(today)
        val (y, m) = shiftMonth(j.year, j.month, -i)
        val f = JalaliDate(y, m, 1).toEpochDay()
        Bucket(Fa.MONTHS[m - 1], f, f + Jalali.monthLength(y, m) - 1)
    }
    else -> (0 until 14).map { i -> val d = today - i; Bucket(Fa.weekdayShort(LocalDate.ofEpochDay(d).dayOfWeek) + Fa.digits(JalaliDate.ofEpochDay(d).day), d, d) }
}

/**
 * v10 stats (the user 2026-12-04 «گرافیکی‌تر» + «شلوغ نباشه»): two rings on top (pass 1 by the Konkur — the engine's
 * PlanStats.pass1Share — and today's done ÷ planned minutes), then ONE tab at a time: پیشرفت / زمان / تست‌ها / گوشی.
 * Every chart of v9 is still here, in one of the tabs.
 */
@Composable
fun StatsScreen(vm: MainViewModel, go: (String) -> Unit) {
    val today = vm.today()
    var period by rememberSaveable { mutableStateOf("day") }
    var tab by rememberSaveable { mutableStateOf("progress") }
    val bs = remember(period) { buckets(period, today) }
    val weeks = remember { buckets("week", today) }
    var data by remember { mutableStateOf<List<DayAgg>>(emptyList()) }
    var weekData by remember { mutableStateOf<List<DayAgg>>(emptyList()) }
    var subj by remember { mutableStateOf<List<SubjectAgg>>(emptyList()) }
    LaunchedEffect(period, vm.planVersion) {
        val from = bs.minOf { it.from }; val to = bs.maxOf { it.to }
        data = vm.days(from, to.coerceAtMost(today))
        weekData = vm.days(weeks.minOf { it.from }, today)
        subj = vm.subjectsAgg(from, today)
        vm.refreshDashboard()
    }
    val k = LocalK.current
    val d = vm.dashboard
    // v12: plan files decoded off the main thread, once per plan version (ViewModel StateFlows)
    LaunchedEffect(vm.planVersion) { vm.loadMeta() }
    val metaS by vm.meta.collectAsStateWithLifecycle()
    val v5S by vm.v5.collectAsStateWithLifecycle()
    val stats = metaS?.stats
    val passes = v5S?.passes.orEmpty()
    fun agg(b: Bucket) = data.filter { it.day in b.from..b.to }
    fun wagg(b: Bucket) = weekData.filter { it.day in b.from..b.to }
    val labels = bs.map { it.label }
    val ctx = LocalContext.current
    val hasUsage = remember { Usage.hasAccess(ctx) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().padding(horizontal = 16.dp)) {
        AutoText("آمار و پیشرفت", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(vertical = 10.dp), singleLine = true)
        // ---- the two rings
        DepthCard(Modifier.fillMaxWidth(), padding = 16.dp) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                val p1 = stats?.pass1Share ?: 0.0
                StatRing(p1.toFloat(), Pct.of(p1), "دور اول تا کنکور", null)
                val tp = d?.todayPlanned ?: 0; val td = d?.todayDone ?: 0
                val tf = if (tp == 0) 0.0 else td.toDouble() / tp
                StatRing(tf.toFloat(), Pct.of(tf), "برنامه‌ی امروز", k.success)
            }
            d?.let { dash ->
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniStat(Icons.Filled.LocalFireDepartment, "${Fa.digits(dash.streak)} روز", "زنجیره، بهترین ${Fa.digits(dash.bestStreak)}", k.danger, Modifier.weight(1f))
                    MiniStat(Icons.Filled.Timer, Fa.durationShort(dash.totalDoneMinutes), "${Fa.digits((dash.konkurDay - today).toInt())} روز تا کنکور", k.grad1, Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                MiniStat(Icons.Filled.AutoStories, "پیشرفت کل ${Pct.of(dash.overallPercent)}", "دور ${Fa.digits(dash.currentPass)} از ${Fa.digits(dash.totalPasses)}", k.success, Modifier.fillMaxWidth())
            }
        }
        Spacer(Modifier.height(14.dp))
        Segmented(listOf("progress", "time", "tests", "phone"), tab, { when (it) { "progress" -> "پیشرفت"; "time" -> "زمان"; "tests" -> "تست‌ها"; else -> "گوشی" } },
            icon = { when (it) { "progress" -> Icons.Filled.DonutLarge; "time" -> Icons.Filled.BarChart; "tests" -> Icons.Filled.ShowChart; else -> Icons.Filled.PhoneAndroid } }) { tab = it }
        Spacer(Modifier.height(12.dp))
        androidx.compose.animation.AnimatedContent(tab, transitionSpec = {
            androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(220)) togetherWith androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(120))
        }, label = "statsTab") { t ->
            Column {
                when (t) {
                    "progress" -> {
                        SectionTitle("دور اول هر درس تا خرداد")
                        DepthCard(Modifier.fillMaxWidth(), padding = 14.dp) {
                            if (passes.isEmpty()) Text("هنوز برنامه‌ای ساخته نشده.", style = MaterialTheme.typography.bodySmall)
                            passes.forEach { pr -> SubjectBar(pr.subjectId, pr.title, pr.pass1ByFinals.toFloat(), Pct.of(pr.pass1ByFinals)) }
                        }
                        d?.subjects?.takeIf { it.isNotEmpty() }?.let { list ->
                            SectionTitle("خوانده‌شده‌ی هر درس تا امروز")
                            DepthCard(Modifier.fillMaxWidth(), padding = 14.dp) {
                                list.forEach { sp -> SubjectBar(sp.subjectId, vm.subjectTitle(sp.subjectId), sp.percent.toFloat(),
                                    "${Pct.of(sp.percent)}، دور ${Fa.digits(sp.currentPass)} از ${Fa.digits(sp.totalPasses)}") }
                            }
                        }
                        SectionTitle("انجام برنامه‌ی هر درس")
                        DepthCard(Modifier.fillMaxWidth(), padding = 14.dp) {
                            subj.filter { it.planned > 0 }.forEach { sa ->
                                SubjectBar(sa.subjectId, vm.subjectTitle(sa.subjectId), sa.done.toFloat() / sa.planned, "${Fa.durationShort(sa.done)} از ${Fa.durationShort(sa.planned)}")
                            }
                            if (subj.none { it.planned > 0 }) Text("داده‌ای نیست.", style = MaterialTheme.typography.bodySmall)
                        }
                        d?.warnings?.takeIf { it.isNotEmpty() }?.let { ws ->
                            Spacer(Modifier.height(12.dp))
                            KCard(Modifier.fillMaxWidth(), accent = k.danger) {
                                Row(verticalAlignment = Alignment.CenterVertically) { IconBadge(Icons.Filled.WarningAmber, k.danger); Spacer(Modifier.width(8.dp)); AutoText("هشدار عملکرد ضعیف", style = MaterialTheme.typography.titleMedium) }
                                ws.forEach { Text(Fa.text(it), Modifier.padding(top = 6.dp), style = MaterialTheme.typography.bodyMedium) }
                            }
                        }
                    }
                    "time" -> {
                        SectionTitle("دقیقه‌های مطالعه در هفته")
                        DepthCard(Modifier.fillMaxWidth(), padding = 14.dp) {
                            BarChart(weeks.map { it.label }, listOf(
                                Series("برنامه", MaterialTheme.colorScheme.outline, weeks.map { wagg(it).sumOf { a -> a.planned } / 60f }),
                                Series("انجام‌شده", k.grad1, weeks.map { wagg(it).sumOf { a -> a.done } / 60f })),
                                highlight = 0, format = { Fa.digits(String.format("%.0f", it)) + " س" })
                        }
                        Spacer(Modifier.height(12.dp))
                        Segmented(listOf("day", "week", "month"), period, { when (it) { "day" -> "روزانه"; "week" -> "هفتگی"; else -> "ماهانه" } }) { period = it }
                        SectionTitle("ساعت مطالعه: برنامه در برابر انجام‌شده")
                        DepthCard(Modifier.fillMaxWidth(), padding = 14.dp) {
                            BarChart(labels, listOf(Series("برنامه", MaterialTheme.colorScheme.outline, bs.map { agg(it).sumOf { a -> a.planned } / 60f }),
                                Series("انجام‌شده", k.grad1, bs.map { agg(it).sumOf { a -> a.done } / 60f }),
                                Series("زمان واقعی", k.grad2, bs.map { agg(it).sumOf { a -> a.actual } / 60f })), highlight = 0, format = { Fa.digits(String.format("%.0f", it)) })
                        }
                        SectionTitle("صفحه‌های خوانده‌شده")
                        DepthCard(Modifier.fillMaxWidth(), padding = 14.dp) { LineChart(labels, bs.map { agg(it).sumOf { a -> a.pages }.toFloat() }, k.success) }
                    }
                    "tests" -> {
                        SectionTitle("روند درصد تست‌های درس، هفته به هفته")
                        DepthCard(Modifier.fillMaxWidth(), padding = 14.dp) {
                            val acc = weeks.map { w -> val c = wagg(w).sumOf { it.correct }; val all = c + wagg(w).sumOf { it.wrong + it.blank }
                                if (all == 0) 0f else 100f * c / all }
                            if (weekData.sumOf { it.correct + it.wrong + it.blank } == 0)
                                Text("هنوز نتیجه‌ی تستی ثبت نشده. بعد از هر تست، درست و غلط را ثبت کن تا روندش اینجا دیده شود.", style = MaterialTheme.typography.bodySmall)
                            LineChart(weeks.map { it.label }, acc, k.grad1, format = { Pct.ofInt(it.toInt()) })
                        }
                        Spacer(Modifier.height(12.dp))
                        Segmented(listOf("day", "week", "month"), period, { when (it) { "day" -> "روزانه"; "week" -> "هفتگی"; else -> "ماهانه" } }) { period = it }
                        SectionTitle("تست‌ها")
                        DepthCard(Modifier.fillMaxWidth(), padding = 14.dp) {
                            BarChart(labels, listOf(Series("درست", k.success, bs.map { agg(it).sumOf { a -> a.correct }.toFloat() }),
                                Series("غلط", k.danger, bs.map { agg(it).sumOf { a -> a.wrong }.toFloat() }),
                                Series("نزده", MaterialTheme.colorScheme.outline, bs.map { agg(it).sumOf { a -> a.blank }.toFloat() })), stacked = true)
                        }
                        SectionTitle("درصد تست هر درس (با نمره‌ی منفی)")
                        DepthCard(Modifier.fillMaxWidth(), padding = 14.dp) {
                            val withTests = subj.filter { it.tests > 0 }
                            if (withTests.isEmpty()) Text("هنوز تعداد تستی ثبت نشده. در ثبت «با جزئیات» تعداد درست، غلط و نزده را وارد کن.", style = MaterialTheme.typography.bodySmall)
                            withTests.forEach { sa ->
                                val acc = (sa.accuracy ?: 0.0)
                                SubjectBar(sa.subjectId, vm.subjectTitle(sa.subjectId), acc.toFloat(), "${Pct.of(acc)}، ${Fa.digits(sa.tests)} تست")
                            }
                        }
                    }
                    else -> {
                        SectionTitle("استفاده از گوشی", action = { TextButton({ go("usage") }, Modifier.heightIn(min = 48.dp)) { AutoText("جزئیات") } })
                        DepthCard(Modifier.fillMaxWidth(), padding = 14.dp) {
                            if (!hasUsage) {
                                Text("برای دیدن اینکه گوشی چقدر وقتت را گرفته، دسترسی «آمار استفاده» را بده.", style = MaterialTheme.typography.bodySmall)
                                TextButton({ go("usage") }, Modifier.heightIn(min = 48.dp)) { AutoText("دادن دسترسی") }
                            } else {
                                Segmented(listOf("day", "week", "month"), period, { when (it) { "day" -> "روزانه"; "week" -> "هفتگی"; else -> "ماهانه" } }) { period = it }
                                BarChart(labels, listOf(Series("کل استفاده، ساعت", k.warning, bs.map { agg(it).sumOf { a -> a.screen ?: 0 } / 60f }),
                                    Series("وسط مطالعه", k.danger, bs.map { agg(it).sumOf { a -> a.studyScreen ?: 0 } / 60f })), format = { Fa.digits(String.format("%.1f", it)) })
                                val pk = bs.map { agg(it).sumOf { a -> a.pickups ?: 0 } }
                                Text("دفعات برداشتن گوشی در این بازه: ${Fa.digits(pk.firstOrNull() ?: 0)}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(90.dp))
            }
        }
    }
}

@Composable
private fun StatRing(frac: Float, value: String, label: String, color: Color?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        BigRing(frac, size = 112.dp, stroke = 12.dp, color = color) {
            AutoText(value, style = MaterialTheme.typography.titleLarge, singleLine = true, minScale = 0.6f, modifier = Modifier.padding(horizontal = 16.dp))
        }
        Spacer(Modifier.height(6.dp))
        AutoText(label, style = MaterialTheme.typography.labelLarge, singleLine = true)
    }
}

@Composable
private fun MiniStat(icon: androidx.compose.ui.graphics.vector.ImageVector, value: String, label: String, color: Color, modifier: Modifier) {
    Row(modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp)).background(color.copy(alpha = 0.10f)).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon, color, 32.dp)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            AutoText(value, style = MaterialTheme.typography.titleSmall, singleLine = true)
            AutoText(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, singleLine = true)
        }
    }
}

@Composable
fun UsageScreen(vm: MainViewModel, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var has by remember { mutableStateOf(Usage.hasAccess(ctx)) }
    var detail by remember { mutableStateOf<Usage.DayUsage?>(null) }
    val today = vm.today()
    val blocks by vm.blocksOf(today).collectAsStateWithLifecycle(emptyList())
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycle) {
        val obs = androidx.lifecycle.LifecycleEventObserver { _, e -> if (e == androidx.lifecycle.Lifecycle.Event.ON_RESUME) has = Usage.hasAccess(ctx) }
        lifecycle.lifecycle.addObserver(obs); onDispose { lifecycle.lifecycle.removeObserver(obs) }
    }
    LaunchedEffect(has, blocks) { if (has) { detail = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { vm.repo.usageDetail(today, blocks) }; vm.repo.syncUsage() } }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("استفاده از گوشی", "گوشی چقدر وقت مطالعه را گرفته؟", onBack)
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            if (!has) {
                SectionCard(title = "دسترسی «آمار استفاده»", icon = Icons.Filled.QueryStats) {
                    Text("اندروید فقط با این دسترسی اجازه می‌دهد بفهمیم در طول روز و وسط جلسه‌های مطالعه چه مدت با گوشی کار کرده‌ای و چند بار قفل گوشی را باز کرده‌ای. " +
                            "این اطلاعات فقط روی همین گوشی می‌ماند و جایی فرستاده نمی‌شود.\n\nبعد از زدن دکمه، در فهرست «برنامه‌ریز کنکور» را پیدا کن و «اجازه دادن» را روشن کن.",
                        style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(10.dp))
                    GradientButton("باز کردن تنظیمات", Modifier.fillMaxWidth(), Icons.Filled.Settings) { Usage.openSettings(ctx) }
                }
            } else {
                val k = LocalK.current
                detail?.let { u ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile("امروز", Fa.duration(u.screenMinutes), "کل استفاده", k.warning, Modifier.weight(1f))
                        StatTile("وسط مطالعه", Fa.duration(u.studyScreenMinutes), null, k.danger, Modifier.weight(1f))
                        StatTile("باز کردن قفل", Fa.digits(u.pickups), null, k.grad1, Modifier.weight(1f))
                    }
                    SectionTitle("برنامه‌هایی که وسط مطالعه باز شدند")
                    KCard(Modifier.fillMaxWidth()) {
                        if (u.studyApps.isEmpty()) Text("آفرین! وسط جلسه‌های امروز سراغ گوشی نرفتی.", style = MaterialTheme.typography.bodyMedium)
                        val max = (u.studyApps.values.maxOrNull() ?: 1).toFloat()
                        u.studyApps.entries.sortedByDescending { it.value }.take(8).forEach { (p, m) ->
                            HBar(Usage.appLabel(ctx, p), m / max, Fa.duration(m), k.danger)
                        }
                    }
                } ?: CircularProgressIndicator(Modifier.padding(30.dp))
                Text("اعداد تقریبی‌اند و از رویدادهای سیستم محاسبه می‌شوند؛ اندروید فقط چند روز اخیر را نگه می‌دارد و برنامه هر روز آن را ذخیره می‌کند.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 12.dp))
            }
        }
    }
}
