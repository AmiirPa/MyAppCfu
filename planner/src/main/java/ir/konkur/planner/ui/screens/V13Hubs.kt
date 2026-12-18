package ir.konkur.planner.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.Fa
import ir.konkur.engine.TaskKind
import ir.konkur.planner.data.BlockEntity
import ir.konkur.planner.data.BlockStatus
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import ir.konkur.planner.ui.theme.LocalK
import ir.konkur.planner.ui.theme.subjectColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * v13 (the user 2026-12-06 «برنامه خیلی پیچیده و شلوغ شده»): four tabs — امروز / درس‌ها / آزمون / تنظیمات. Every v12 screen is
 * still reachable, from exactly one hub entry ([V13Menu]); V13ReachabilityTest checks it. Each hub entry is ONE card with
 * one action (open), a title that wraps, and at most a short line under it.
 */
data class HubEntry(val route: String, val title: String, val sub: String, val icon: ImageVector)
data class HubSection(val id: String, val title: String, val entries: List<HubEntry>, val advanced: Boolean = false)

object V13Menu {
    /** v15.1: id of the «وقت تا کنکور» section (its read-only needed-minutes line is attached by id) */
    const val TIME_SECTION = "time"
    /** درس‌ها: books, lessons, progress, reviews, نهایی / ترمیم */
    val LESSONS = listOf(
        HubSection("progress", "پیشرفت", listOf(
            HubEntry("all_lessons", "همه‌ی درس‌ها", "چی خوندم، مرور بعدی کِیه", Icons.Filled.ListAlt),
            HubEntry("stats", "آمار و نمودار", "پیشرفت هر درس", Icons.Filled.Insights),
            HubEntry("books", "کتاب‌ها و صفحه‌ها", "کدوم کتاب‌ها رو بخونم", Icons.AutoMirrored.Filled.MenuBook))),
        HubSection("plan", "برنامه", listOf(
            HubEntry("plan", "برنامه‌ی روزها", "امروز، فردا و هفته", Icons.Filled.ViewAgenda),
            HubEntry("calendar", "تقویم", "ماه به ماه", Icons.Filled.CalendarMonth))),
        HubSection("how", "روش خوندن", listOf(
            HubEntry("method_guide", "روش خوندن", "هر فصل قدم به قدم", Icons.Filled.School),
            HubEntry("exclusions", "بخش‌های حذفی", "چی تو کنکور نمیاد", Icons.Filled.ContentCut))),
        HubSection("notes", "یادداشت‌های خودم", listOf(
            // v15.1 (E, the user): «خلاصه‌های صوتی» removed from the menus (code and recorded notes kept)
            HubEntry("doubts", "اشکال‌ها", "ثبت با عکس، بعداً حل کن", Icons.Filled.HelpOutline))),
        HubSection("final", "نهایی و ترمیم", listOf(
            HubEntry("nahaei", "امتحان نهایی", "روزشمار و وزن درس‌ها", Icons.Filled.EditCalendar),
            HubEntry("exam_dates", "تاریخ امتحان‌ها", "روز و ساعت هر درس", Icons.Filled.Event))),
        HubSection("reports", "گزارش", listOf(
            HubEntry("report_day", "گزارش امروز", "امروز چقدر خوندم", Icons.Filled.Assessment),
            // v15.1 (E, the user): «خروجی پی‌دی‌اف» removed from the menus (code kept)
            HubEntry("report_week", "گزارش هفته", "روز به روز", Icons.Filled.CalendarViewWeek)))
    )
    /** آزمون: tests, mocks, Leitner, quiz */
    val TESTS = listOf(
        HubSection("v14", "تست و مرور", listOf(
            HubEntry("report_cards", "کارنامه‌ی آزمون‌ها", "درصد با نمره‌ی منفی و روند هر درس", Icons.Filled.Assessment),
            HubEntry("answer_sheet", "تست زمان‌دار", "تست با زمان‌سنج و پاسخ‌برگ", Icons.Filled.Timer),
            HubEntry("wrongs", "دفتر غلط‌ها", "دوباره‌حل‌کردن در ۱، ۳، ۷ و ۲۱ روز", Icons.Filled.ErrorOutline),
            HubEntry("flash", "کارت‌های حفظی", "مرور هوشمند حفظیات", Icons.Filled.Style))),
        HubSection("quiz", "خودسنجی", listOf(
            HubEntry("mastery", "چقدر بلدم", "چند سؤال کوتاه برای هر درس", Icons.Filled.Psychology)))
    )
    /** [SETTINGS] inside the host app: no planner theme / font screens; widget and notification shape without fonts */
    fun hostedSettings(): List<HubSection> = SETTINGS.map { sec ->
        if (sec.id != "look") sec else sec.copy(entries = sec.entries.filter { it.route != "appearance" && it.route != "typo" }.map { e ->
            when (e.route) {
                "style_w" -> e.copy(sub = "اندازه، رنگ، چینش")
                "style_n" -> e.copy(sub = "اندازه و چینش")
                else -> e
            }
        })
    }

    /** تنظیمات: everything else, grouped; «پیشرفته» starts closed */
    val SETTINGS = listOf(
        HubSection("study", "برنامه‌ی درس", listOf(
            HubEntry("my_profile", "پروفایل من", "اسم، هدف، کلاس‌های شاد، شهر", Icons.Filled.Person),
            HubEntry("schedule", "ساعت‌های درس", "هر روز از کِی تا کِی", Icons.Filled.Schedule),
            HubEntry("study_style", "طول جلسه و استراحت", "چند دقیقه بخونم", Icons.Filled.Tune),
            HubEntry("plan_settings", "تاریخ کنکور و جابه‌جایی", "اگه عقب افتادم", Icons.Filled.EventNote),
            HubEntry("coefficients", "ضریب درس‌ها", "ضرایب ۱۴۰۵، قابل تغییر", Icons.Filled.Functions),
            HubEntry("pause", "یه مدت دست نگه دار", "برنامه رو نگه دار", Icons.Filled.PauseCircle),
            HubEntry("school", "خواندن داخل مدرسه", "زنگ‌های خالی، مدرسه‌ی غیرحضوری (شاد)", Icons.Filled.School),
            HubEntry("soldier", "سرباز معلم", "رفت‌وآمد، کلاس، خواب", Icons.Filled.MilitaryTech))),
        // v15.1 (E, the user): everything about time in ONE place, each once; read-only views — no button or line asks for more hours
        HubSection(TIME_SECTION, "وقت تا کنکور", listOf(
            HubEntry("feasibility", "وقتم کافیه؟", "وقت تا کنکور در برابر درس‌ها", Icons.Filled.HourglassBottom),
            HubEntry("calc", "محاسبات", "چند دور جا می‌شه", Icons.Filled.Calculate),
            HubEntry("minutes", "چند دقیقه وقت دارم", "یک کار کوتاه برای ۵ تا ۲۰ دقیقه", Icons.Filled.Bolt),
            HubEntry("capacity", "وقت کم و دورها", "دورها، تست‌ها، تاریخ کنکور و نهایی", Icons.Filled.Layers))),
        HubSection("alerts", "اعلان و خواب", listOf(
            HubEntry("notifications", "اعلان‌ها", "صدا، لرزش", Icons.Filled.NotificationsActive),
            HubEntry("wake_bed", "خواب و بیداری", "زنگ صبح، یادآوری خواب", Icons.Filled.Alarm),
            HubEntry("focus_settings", "تمرکز", "بی‌صدا کردن اعلان‌ها", Icons.Filled.CenterFocusStrong),
            HubEntry("blocked", "اعلان‌های نگه‌داشته", "وسط درس رسیدند", Icons.Filled.NotificationsPaused))),
        HubSection("look", "ظاهر", listOf(
            HubEntry("appearance", "شکل برنامه", "تم، رنگ، فونت", Icons.Filled.Palette),
            HubEntry("typo", "فونت و رنگ متن", "فارسی و عربی، ویجت و اعلان، افزودن فونت", Icons.Filled.FontDownload),
            HubEntry("style_w", "شکل ویجت‌ها", "فونت، رنگ، اندازه", Icons.Filled.Widgets),
            HubEntry("style_n", "شکل اعلان‌ها", "فونت و رنگ", Icons.Filled.TextFields))),
        HubSection("data", "پشتیبان و درباره", listOf(
            HubEntry("backup", "پشتیبان", "نگه‌داشتن اطلاعات", Icons.Filled.Backup),
            HubEntry("about", "درباره", "نسخه و منابع", Icons.Filled.Info))),
        HubSection("advanced", "پیشرفته", listOf(
            HubEntry("v7settings", "اعلان، مرور و قفل گوشی", "جزئیات بیشتر", Icons.Filled.Tune),
            HubEntry("v6tools", "خواب و کیف کتاب", "کجا هستی، کیف کتاب", Icons.Filled.Luggage),
            HubEntry("permissions", "اجازه‌ها", "اعلان، زنگ دقیق، باتری", Icons.Filled.VerifiedUser),
            HubEntry("widgets", "راهنمای ویجت‌ها", "ویجت‌های صفحه‌ی اصلی", Icons.Filled.Dashboard),
            HubEntry("usage", "استفاده از گوشی", "وسط درس چقدر با گوشی بودم", Icons.Filled.PhoneAndroid),
            HubEntry("quotes", "آیه، حدیث و انگیزه", "جست‌وجو و علاقه‌مندی", Icons.Filled.FormatQuote),
            HubEntry("advisor_hub", "مشاور", "پیشنهاد و نکته", Icons.Filled.Lightbulb),
            HubEntry("llm", "هوش مصنوعی", "اختیاری", Icons.Filled.AutoAwesome)), advanced = true)
    )
    val ALL: List<HubSection> get() = LESSONS + TESTS + SETTINGS
    /** tab of a route (for the inventory / tests) */
    fun tabOf(route: String): String? = when {
        LESSONS.any { s -> s.entries.any { it.route == route } } -> "lessons"
        TESTS.any { s -> s.entries.any { it.route == route } } -> "tests"
        SETTINGS.any { s -> s.entries.any { it.route == route } } -> "settings"
        else -> null
    }
}

/* ------------------------------------------------------------------ shared hub UI */

@Composable
fun HubHeader(title: String, icon: ImageVector) {
    Row(Modifier.fillMaxWidth().statusBarsPadding().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon, size = 44.dp); Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.headlineMedium)
    }
}

/** one hub card: icon, a title that wraps, one short line, one action (the whole card opens the screen) */
@Composable
fun HubCard(e: HubEntry, accent: Color, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.surfaceContainerLow)
        .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        // one look: inside the app the hub icon is the app's own icon tile
        val kit = ir.konkur.planner.bridge.LocalPlannerUi.current
        if (kit != null) kit.IconTile(e.icon, accent, 40.dp)
        else Box(Modifier.size(40.dp).clip(CircleShape).background(Brush.linearGradient(listOf(accent, accent.copy(alpha = 0.7f)))), contentAlignment = Alignment.Center) {
            Icon(e.icon, null, Modifier.size(22.dp), tint = Color.White)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(e.title, style = MaterialTheme.typography.titleMedium)
            Text(e.sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Filled.ChevronLeft, null, tint = MaterialTheme.colorScheme.outline)
    }
}

@Composable
fun HubSections(sections: List<HubSection>, go: (String) -> Unit, notes: Map<String, String> = emptyMap(), blocks: Map<String, @Composable () -> Unit> = emptyMap()) {
    val k = LocalK.current
    sections.forEachIndexed { i, sec ->
        var open by rememberSaveable(sec.id) { mutableStateOf(!sec.advanced) }
        Row(Modifier.fillMaxWidth().tap(RoundedCornerShape(12.dp), enabled = sec.advanced) { open = !open }
            .padding(top = 18.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(sec.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
            if (sec.advanced) Icon(if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, if (open) "بستن" else "باز کردن", tint = MaterialTheme.colorScheme.primary)
        }
        // v13: two columns of cards on medium / expanded windows ([ir.konkur.planner.ui.WindowSizes])
        val cfg = androidx.compose.ui.platform.LocalConfiguration.current
        val cols = remember(cfg.screenWidthDp, cfg.fontScale) { ir.konkur.planner.ui.WindowSizes.of(cfg.screenWidthDp, cfg.fontScale).columns }
        Column(Modifier.animateContentSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (open) sec.entries.chunked(cols).forEach { rowE ->
                if (cols == 1) HubCard(rowE[0], if (i % 2 == 0) k.grad1 else k.grad2) { go(rowE[0].route) }
                else Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowE.forEach { e -> Box(Modifier.weight(1f).fillMaxHeight()) { HubCard(e, if (i % 2 == 0) k.grad1 else k.grad2) { go(e.route) } } }
                    if (rowE.size < cols) Spacer(Modifier.weight(1f))
                }
            }
            // v15.1: a quiet read-only line under a section (the needed minutes under «زمان و ظرفیت»; text only, no action)
            if (open) notes[sec.id]?.let { Text(Fa.text(it), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)) }
            if (open) blocks[sec.id]?.invoke()
        }
    }
}

/* ------------------------------------------------------------------ درس‌ها */

@Composable
fun LessonsHub(vm: MainViewModel, go: (String) -> Unit) {
    val d = vm.dashboard
    // the progress card was simply missing until Home had loaded the numbers once; this tab loads them itself
    // re-read after every plan / host change (MainViewModel bumps planVersion), like Home
    LaunchedEffect(vm.planVersion) { vm.refreshDashboard() }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        HubHeader("درس‌ها", Icons.AutoMirrored.Filled.MenuBook)
        if (d != null) DepthCard(Modifier.fillMaxWidth().clickable { go("stats") }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BigRing(d.overallPercent.toFloat(), size = 84.dp, stroke = 10.dp) {
                    Text(Pct.of(d.overallPercent), style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text("دور ${Fa.digits(d.currentPass)} از ${Fa.digits(d.totalPasses)}", style = MaterialTheme.typography.titleMedium)
                    Text("کل خوانده‌شده از همه‌ی کتاب‌ها", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(10.dp))
            d.subjects.sortedByDescending { it.percent }.take(4).forEach { sp ->
                SubjectBar(sp.subjectId, vm.subjectTitle(sp.subjectId), sp.percent.toFloat(), Pct.of(sp.percent))
            }
        }
        HubSections(V13Menu.LESSONS, go)
        Spacer(Modifier.height(90.dp))
    }
}

/* ------------------------------------------------------------------ آزمون */

private data class TestRow(val b: BlockEntity, val kind: TaskKind, val name: String)

@Composable
fun TestsHub(vm: MainViewModel, go: (String) -> Unit) {
    val today = vm.today()
    val blocks by vm.blocksRange(today - 7, today + 30).collectAsStateWithLifecycle(emptyList())
    val rows by produceState(emptyList<TestRow>(), blocks) {
        value = withContext(Dispatchers.Default) {
            blocks.mapNotNull { b -> vm.portions(b).firstOrNull()?.let { p -> TestRow(b, p.kind, blockName(vm, b)) } }
        }
    }
    val tests = rows.filter { it.kind.isTest && it.kind != TaskKind.MOCK_EXAM && it.kind != TaskKind.INSTITUTE_EXAM || it.kind == TaskKind.ANALYSIS || it.kind == TaskKind.DRILL }
    val mocks = rows.filter { it.kind == TaskKind.MOCK_EXAM || it.kind == TaskKind.INSTITUTE_EXAM }
    val leitner = rows.filter { it.kind.isReview && it.b.epochDay == today }
    val inst = remember { vm.repo.assessment.mockExams.filter { it.epochDay >= today }.take(3) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        HubHeader("آزمون", Icons.Filled.Quiz)
        // the next test (one action: start)
        val nextTest = tests.firstOrNull { it.b.epochDay >= today && it.b.status == BlockStatus.PENDING }
        TestCard("تست بعدی", nextTest?.let { "${it.name}\n${Fa.dateWithWeekday(it.b.epochDay)}، ${Fa.range(it.b.start, it.b.end)}" } ?: "تست تازه‌ای در برنامه نیست",
            Icons.Filled.Quiz, if (nextTest != null) "شروع" else null) { nextTest?.let { go("focus/${it.b.id}") } }
        val done = tests.filter { it.b.epochDay < today || it.b.status != BlockStatus.PENDING }
        val correct = done.sumOf { it.b.testsCorrect ?: 0 }; val total = done.sumOf { it.b.testsTotal ?: 0 }
        if (total > 0) {
            Spacer(Modifier.height(10.dp))
            TestCard("درصد هفته‌ی اخیر", "${Fa.digits(correct)} درست از ${Fa.digits(total)} تست، ${Pct.of(correct.toDouble() / total)}", Icons.Filled.Insights, "آمار") { go("stats") }
        }
        Spacer(Modifier.height(10.dp))
        val nextMock = mocks.firstOrNull { it.b.epochDay >= today && it.b.status == BlockStatus.PENDING }
        TestCard("آزمون جامع بعدی", nextMock?.let { "${Fa.dateWithWeekday(it.b.epochDay)}، ${Fa.range(it.b.start, it.b.end)}" }
            ?: inst.firstOrNull()?.let { "${Fa.text(it.title)}، ${Fa.date(it.epochDay)}" } ?: "آزمون جامعی در این ماه نیست",
            Icons.Filled.Timer, if (nextMock != null) "باز کن" else null) { nextMock?.let { go("focus/${it.b.id}") } }
        Spacer(Modifier.height(10.dp))
        TestCard("مرور کارت‌های حفظی امروز", if (leitner.isEmpty()) "امروز مروری نداری" else "${Fa.digits(leitner.size)} مرور: " + leitner.take(3).joinToString("، ") { it.name },
            Icons.Filled.Autorenew, if (leitner.isNotEmpty()) "شروع" else null) { leitner.firstOrNull { it.b.status == BlockStatus.PENDING }?.let { go("focus/${it.b.id}") } ?: go("all_lessons") }
        HubSections(V13Menu.TESTS, go)
        Spacer(Modifier.height(90.dp))
    }
}

@Composable
private fun TestCard(title: String, text: String, icon: ImageVector, action: String?, onAction: () -> Unit) {
    DepthCard(Modifier.fillMaxWidth(), padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon, size = 40.dp); Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (action != null) { Spacer(Modifier.width(8.dp)); FilledTonalButton(onAction) { AutoText(action, singleLine = true) } }
        }
    }
}

/* ------------------------------------------------------------------ تنظیمات */

@Composable
fun SettingsHub(vm: MainViewModel, go: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        HubHeader("تنظیمات", Icons.Filled.Settings)
        // v15.1 (E): the one read-only needed-minutes line lives under «زمان و ظرفیت» (was inside «وقت کم و دورها»)
        val meta by vm.meta.collectAsStateWithLifecycle()
        LaunchedEffect(Unit) { vm.loadMeta() }
        // v15.2: the read-only coverage block (target vs what fits now, the daily time the target needs, the lessons that do not fit)
        val cov = meta?.stats?.syllabus
        val quiet = remember(meta) { if (cov != null) null else ir.konkur.planner.data.CapacitySummary.settingsLine(meta?.stats) }
        // one look: inside the app its own «ظاهر» owns theme, colours and fonts, so the planner's own «شکل برنامه» and
        // «فونت و رنگ متن» are not offered there (widget / notification layout stays)
        val ctxH = androidx.compose.ui.platform.LocalContext.current
        val sections = remember { if (ir.konkur.planner.bridge.PlannerSync.hosted(ctxH)) V13Menu.hostedSettings() else V13Menu.SETTINGS }
        HubSections(sections, go, quiet?.let { mapOf(V13Menu.TIME_SECTION to it) } ?: emptyMap(),
            if (cov != null) mapOf(V13Menu.TIME_SECTION to @Composable { CoverageBlock(vm, cov, meta?.generatedAt ?: 0L) }) else emptyMap())
        Spacer(Modifier.height(90.dp))
    }
}

/* ------------------------------------------------------------------ v13 plan-capacity sheet */

/**
 * v13 (the user «گیجم می‌کنه، متن‌ها بد نوشته شدن»): verdict in one line, ≤ 3 stat rows and «باشه» (v14: no hours button); the priority line, the lessons read fast grouped by subject (each subject opens its list) and the pass table under
 * «جزئیات». Everything comes from [ir.konkur.planner.data.CapacitySummary].
 */
@Composable
fun CapacitySheet(s: ir.konkur.planner.data.CapacitySummary.Summary, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
            Text(s.headline, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            s.rows.forEach { r ->
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(when (r.icon) { "clock" -> Icons.Filled.Schedule; "target" -> Icons.Filled.Flag; else -> Icons.Filled.MenuBook }, size = 36.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(r.label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Text(r.value, style = MaterialTheme.typography.titleMedium)
                }
            }
            Spacer(Modifier.height(12.dp))
            // v14 (the user 2026-12-07): NO «اعمال: روزی X بیشتر» and no «افزایش ساعت روزانه» — progress only; hours change only in Settings
            TextButton(onDismiss, Modifier.fillMaxWidth()) { AutoText("باشه", singleLine = true) }
            var open by remember { mutableStateOf(false) }
            TextButton({ open = !open }, Modifier.fillMaxWidth()) {
                Icon(if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null); Spacer(Modifier.width(6.dp)); AutoText("جزئیات", singleLine = true)
            }
            if (open) {
                s.priority?.let { Text(it, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 4.dp)) }
                if (s.groups.isNotEmpty() || s.otherFast > 0) {
                    Text("درس‌هایی که فعلاً سریع خوانده می‌شوند", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 10.dp, bottom = 4.dp))
                    s.groups.forEach { g ->
                        var gOpen by remember(g.subject) { mutableStateOf(false) }
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { gOpen = !gOpen }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("${g.subject}: ${Fa.digits(g.count)} درس سریع", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Icon(if (gOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null)
                        }
                        if (gOpen) g.lessons.forEach { Text("· $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 12.dp)) }
                    }
                    if (s.otherFast > 0) Text("و ${Fa.digits(s.otherFast)} درس دیگر. با بیشتر شدن ساعت‌ها کامل خوانده می‌شوند.", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                }
                // v13.1: every pass as a row — lessons scheduled, share, minutes per lesson and WHY the rest is missing (never a bare «۰٪»)
                if (s.passRows.isNotEmpty()) {
                    Text("دورها: چقدر در برنامه است", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
                    s.passRows.forEach { pr ->
                        Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(pr.label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                if (pr.lessons.isNotBlank()) Text(pr.lessons, style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.width(10.dp))
                                Text(pr.pct, style = MaterialTheme.typography.titleMedium)
                            }
                            pr.perLesson?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                            pr.why?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        }
                    }
                }
                s.fastLine?.let { Text(it, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp)) }
                if (s.options.isNotEmpty()) {
                    Text("راه‌ها و اثرشان", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
                    s.options.forEach { o ->
                        Column(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                            Text(o.title, style = MaterialTheme.typography.bodyMedium)
                            Text(o.effect, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                s.notes.forEach { Text(it, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp)) }
            }
        }
    }
}
