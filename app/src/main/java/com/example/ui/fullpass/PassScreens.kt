package com.example.ui.fullpass

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.planner.fullpass.Compress
import com.example.planner.fullpass.FinalCfg
import com.example.planner.fullpass.KonkurTable
import com.example.planner.fullpass.Level
import com.example.planner.fullpass.PassConfig
import com.example.planner.fullpass.PassData
import com.example.planner.fullpass.PassEngine
import com.example.planner.fullpass.PassPlan
import com.example.planner.fullpass.SKind
import com.example.planner.fullpass.Session
import com.example.planner.fullpass.Severity
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.calm.CalmNavigator
import com.example.ui.calm.Route
import com.example.ui.calm.ToolId
import com.example.ui.calm.reading.ArabicAwareText as Text
import com.example.ui.m28.AppChip
import com.example.ui.m28.Compact
import com.example.ui.m28.FancyCard
import com.example.ui.m28.Pill
import com.example.ui.m28.ProgressRing
import com.example.ui.m28.ScreenList
import com.example.ui.m28.SectionTitle
import com.example.ui.m28.SmoothBar
import com.example.ui.m28.WrapRow
import com.example.ui.m28.success
import ir.konkur.planner.m28.Jalali
import java.time.LocalDate

/*
 * v78.5 «برنامه‌ریز دور کامل» — screens (Moalem28 look: ScreenList header, FancyCard, AppChip, SmoothBar).
 * امروز / هفته / پیشرفت / درس‌ها / تنظیمات, a 3-step setup and a dates & weights page. Numbers in Persian digits.
 */

private fun fa(s: String) = PassEngine.fa(s)
private fun fa(n: Int) = PassEngine.fa(n.toString())
private fun hm(m: Int) = PassEngine.hm(m)

fun dayLabel(day: Long, withWeekday: Boolean = true): String {
    val d = LocalDate.ofEpochDay(day)
    val j = Jalali.of(d)
    val w = Jalali.dayNames[PassEngine.weekday(day)]
    return fa((if (withWeekday) "$w " else "") + "${j[2]} ${Jalali.monthNames[j[1] - 1]} ${j[0]}")
}

private fun dayShort(day: Long): String {
    val j = Jalali.of(LocalDate.ofEpochDay(day))
    return fa("${Jalali.dayNames[PassEngine.weekday(day)]} ${j[2]} ${Jalali.monthNames[j[1] - 1]}")
}

private val PASS_TABS = listOf("امروز", "هفته", "پیشرفت", "درس‌ها", "تنظیمات")

@Composable
fun PassPlannerTab(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator, initialTab: Int = 0) {
    val ctx = LocalContext.current
    val key = uiState.allLessons.size to uiState.allQuizQuestions.size
    var content by remember(key) { mutableStateOf(PassContentCache.peek(key)) }
    var showOld by rememberSaveable { mutableStateOf(false) }
    // content: built once per lesson set on a plain background thread (no suspending effect), cached for re-entry
    DisposableEffect(key) {
        if (content == null && uiState.allLessons.isNotEmpty()) {
            val snapshot = uiState
            Thread({
                val c = runCatching { PassContent.build(snapshot, PassTable.get(ctx)) }.onFailure { android.util.Log.e("MyAppCfuPlan", "content", it) }.getOrNull()
                if (c != null) { PassContentCache.put(key, c); content = c }
            }, "fullpass-content").apply { isDaemon = true }.start()
        }
        onDispose { }
    }
    val ctrl = remember(ctx) { PassController.get(ctx) }
    val external = remember(uiState.lessonProgressMap) {
        val zone = java.time.ZoneId.systemDefault()
        uiState.lessonProgressMap.values.filter { it.isCompleted }.associate { p ->
            p.lessonId to runCatching { java.time.Instant.ofEpochMilli((p.updatedAt?.seconds ?: 0L) * 1000L).atZone(zone).toLocalDate().toEpochDay() }.getOrDefault(todayEpoch())
        }
    }
    val c = content
    DisposableEffect(c, external) { if (c != null) ctrl.bind(c, external); onDispose { } }

    if (showOld) {
        // the previous hourly planner (school hours / soldier-teacher days) stays available, untouched
        Column(Modifier.testTag("old_planner")) {
            TextButton(onClick = { showOld = false }, modifier = Modifier.padding(4.dp)) { Text("← برگشت به برنامه‌ریز دور کامل") }
            com.example.ui.m28.planner.M28PlannerTab(viewModel, uiState, nav)
        }
        return
    }
    val data = ctrl.data
    val plan = ctrl.plan
    if (c == null || data == null || (data.config.setupDone && plan == null)) {
        ScreenList(title = "برنامه‌ریز دور کامل", subtitle = ctrl.error ?: "در حال آماده‌سازی…") {
            ctrl.error?.let { e -> item(key = "err") { FancyCard(accent = MaterialTheme.colorScheme.error) { Text(e, fontWeight = FontWeight.Bold) } } }
        }
        return
    }
    if (!data.config.setupDone) {
        PassSetup(ctrl, c, data, onOldPlanner = { showOld = true })
        return
    }
    PassMain(ctrl, c, data, plan!!, nav, initialTab, onOldPlanner = { showOld = true })
}

// ====================================================================== main

private sealed class Dlg {
    data class Move(val s: Session) : Dlg()
    data class Duration(val lessonId: String, val current: Int) : Dlg()
    data class DayMinutes(val day: Long, val current: Int) : Dlg()
    object Info : Dlg()
}

@Composable
private fun PassMain(ctrl: PassController, c: PassContent, data: PassData, plan: PassPlan, nav: CalmNavigator, initialTab: Int, onOldPlanner: () -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(initialTab.coerceIn(0, 4)) }
    var dlg by remember { mutableStateOf<Dlg?>(null) }
    var weekOffset by rememberSaveable { mutableIntStateOf(0) }
    val cfg = data.config
    if (dlg == Dlg.Info) { PassInfoPage(c.table) { dlg = null }; return }
    val daysLeft = (cfg.examDay - plan.today).toInt()
    val subtitle = fa("$daysLeft روز تا کنکور • ${plan.percent}٪ دور کامل")
    ScreenList(title = "برنامه‌ریز دور کامل", subtitle = subtitle) {
        item(key = "tabs") {
            WrapRow(Modifier.padding(horizontal = if (Compact.on) 6.dp else 16.dp, vertical = 4.dp).testTag("pass_tabs")) {
                PASS_TABS.forEachIndexed { i, l -> AppChip(selected = tab == i, onClick = { tab = i }, label = { Text(l) }) }
            }
        }
        when (tab) {
            0 -> todayTab(ctrl, c, data, plan, nav) { dlg = it }
            1 -> weekTab(ctrl, c, data, plan, nav, weekOffset, { weekOffset = it }) { dlg = it }
            2 -> progressTab(ctrl, c, data, plan) { dlg = it }
            3 -> lessonsTab(ctrl, c, data, plan)
            else -> settingsTab(ctrl, c, data, plan, onOldPlanner) { dlg = it }
        }
    }
    when (val d = dlg) {
        is Dlg.Move -> MoveDialog(d.s, plan, onPick = { day -> ctrl.move(d.s.lessonId, day, d.s.takeIf { it.day == plan.today }); dlg = null }, onDismiss = { dlg = null })
        is Dlg.Duration -> DurationDialog(d.current, onPick = { m -> ctrl.setDuration(d.lessonId, m); dlg = null }, onDismiss = { dlg = null })
        is Dlg.DayMinutes -> DayMinutesDialog(d.day, d.current, onPick = { m -> ctrl.setDayMinutes(d.day, m); dlg = null }, onDismiss = { dlg = null })
        Dlg.Info -> {}
        null -> {}
    }
}

// ---------------------------------------------------------------------- امروز

private fun LazyListScope.todayTab(ctrl: PassController, c: PassContent, data: PassData, plan: PassPlan, nav: CalmNavigator, open: (Dlg) -> Unit) {
    item(key = "summary") { SummaryCard(plan, data) }
    if (data.state.missedLast > 0) item(key = "missed") {
        FancyCard(accent = MaterialTheme.colorScheme.tertiary) {
            Text(fa("${data.state.missedLast} جلسهٔ روز قبل انجام نشد؛ برنامه خودکار دوباره چیده شد تا دور کامل سر وقت تمام شود."), style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = { ctrl.dismissMissed() }) { Text("باشه") }
        }
    }
    warningItems(ctrl, plan, data, max = 3)
    val t = plan.todayPlan
    item(key = "today_head") {
        val cap = t?.capacity ?: 0
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            SectionTitle("امروز · " + dayShort(plan.today), Modifier.weight(1f))
            Pill(fa("${hm(t?.planned ?: 0)} از ${hm(cap)}"))
        }
    }
    val sessions = t?.sessions.orEmpty()
    if (sessions.isEmpty()) item(key = "today_empty") {
        FancyCard {
            val msg = when {
                t?.finalsToday?.isNotEmpty() == true -> "امروز امتحان نهایی داری؛ برنامه‌ای برای امروز چیده نشد. موفق باشی!"
                (t?.capacity ?: 0) == 0 -> "برای امروز وقت مطالعه تعریف نشده (روز استراحت)."
                plan.lessonsDone >= plan.lessonsTotal -> "دور کامل تمام شده؛ مرورها در روزهای بعد می‌آیند."
                else -> "کار امروز تمام شد."
            }
            Text(msg, style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = { open(Dlg.DayMinutes(plan.today, t?.capacity ?: 0)) }) { Text("امروز وقت دیگری دارم") }
        }
    } else {
        sessions.forEach { s ->
            item(key = "s_" + s.key) { SessionRow(s, c, ctrl, data, nav, isToday = true, open = open) }
        }
    }
    item(key = "today_actions") {
        WrapRow(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            OutlinedButton(onClick = { ctrl.rebalance() }, modifier = Modifier.testTag("pass_rebalance")) { Text("چیدن دوباره") }
            OutlinedButton(onClick = { open(Dlg.DayMinutes(plan.today, t?.capacity ?: 0)) }) { Text("وقت امروز") }
        }
    }
}

@Composable
private fun SummaryCard(plan: PassPlan, data: PassData) {
    val cs = MaterialTheme.colorScheme
    val good = cs.success
    FancyCard(accent = if (plan.onTrack) good else cs.error, modifier = Modifier.testTag("pass_summary")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProgressRing(plan.percent / 100f, Modifier.size(if (Compact.on) 64.dp else 92.dp), stroke = if (Compact.on) 7.dp else 10.dp) {
                Text(fa("${plan.percent}٪"), fontWeight = FontWeight.Black, style = if (Compact.on) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("دور کامل همهٔ درس‌ها", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
                Text(fa("${plan.lessonsDone} از ${plan.lessonsTotal} درس خوانده شد"), style = MaterialTheme.typography.bodyMedium)
                val status = when {
                    !plan.feasibility.feasible -> "با این ساعت‌ها جا نمی‌شود"
                    plan.behindBy > 0 -> "عقب: ${plan.behindBy} درس"
                    plan.onTrack -> "طبق برنامه ✓"
                    else -> "نزدیک به مهلت"
                }
                Spacer(Modifier.height(4.dp))
                Pill(fa(status), color = if (plan.onTrack) good else cs.error)
            }
        }
        Spacer(Modifier.height(8.dp))
        val finish = plan.projectedFinish
        Text(
            fa("پایان دور کامل: " + (finish?.let { dayLabel(it) } ?: "بعد از کنکور") + "  •  هدف: " + dayLabel(plan.targetDay, false)),
            style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("کنکور: " + dayLabel(data.config.examDay, false), style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            if (data.config.examFromTable) { Spacer(Modifier.width(6.dp)); UnconfirmedBadge() }
        }
    }
}

@Composable
private fun UnconfirmedBadge(text: String = "تأیید نشده") {
    Text(
        text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onTertiaryContainer,
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.tertiaryContainer).padding(horizontal = 6.dp, vertical = 1.dp),
    )
}

private fun LazyListScope.warningItems(ctrl: PassController, plan: PassPlan, data: PassData, max: Int) {
    val ws = plan.warnings.sortedBy { it.severity.ordinal * -1 }.take(max)
    ws.forEachIndexed { i, w ->
        item(key = "warn_$i") {
            val cs = MaterialTheme.colorScheme
            FancyCard(accent = when (w.severity) { Severity.ERROR -> cs.error; Severity.WARN -> cs.tertiary; Severity.INFO -> cs.primary }) {
                Text(w.text, style = MaterialTheme.typography.bodyMedium)
                if (w.severity == Severity.ERROR && !plan.feasibility.feasible) WrapRow(Modifier.padding(top = 6.dp)) {
                    val need = plan.feasibility.neededWeeklyMinutes
                    val cur = plan.feasibility.currentWeeklyMinutes
                    if (need > 0 && cur > 0) Button(onClick = {
                        ctrl.config { cfg -> cfg.copy(weekdayMinutes = cfg.weekdayMinutes.map { m -> ((m * need.toDouble() / cur) / 15.0).let { kotlin.math.ceil(it).toInt() * 15 }.coerceAtMost(16 * 60) }) }
                    }) { Text(fa("ساعت‌ها را ${hm(need)} در هفته کن")) }
                    if (data.config.compress == Compress.OFF) OutlinedButton(onClick = { ctrl.config { it.copy(compress = Compress.ON) } }) { Text("حالت فشرده") }
                }
            }
        }
    }
}

private fun kindColor(k: SKind, cs: androidx.compose.material3.ColorScheme): Color = when (k) {
    SKind.STUDY -> cs.primary
    SKind.SUMMARY -> cs.tertiary
    SKind.TEST -> cs.secondary
    SKind.REVIEW -> cs.success
    SKind.FARJE -> cs.error
    SKind.SECOND -> cs.tertiary
    SKind.MOCK -> cs.error
}

fun sessionTitle(s: Session, c: PassContent): String {
    val lt = c.lessonById[s.lessonId]?.title.orEmpty()
    val st = c.subjectById[s.subjectId]?.title.orEmpty()
    return when (s.kind) {
        SKind.STUDY -> lt
        SKind.SUMMARY -> "خلاصه و کدینگ: $lt"
        SKind.TEST -> "تست: $lt"
        SKind.REVIEW -> fa("مرور ${s.part}: $lt")
        SKind.FARJE -> "مرور پیش از امتحان نهایی: $st"
        SKind.SECOND -> "مرور دور دوم: $st"
        SKind.MOCK -> "آزمون جامع (دفترچهٔ کامل)"
    }
}

fun sessionDetail(s: Session, c: PassContent): String {
    val st = c.subjectById[s.subjectId]?.title.orEmpty()
    val bits = ArrayList<String>()
    if (st.isNotEmpty() && s.kind != SKind.FARJE && s.kind != SKind.SECOND) bits += st
    when (s.kind) {
        SKind.STUDY, SKind.SUMMARY -> if (s.parts > 1) bits += "بخش ${s.part} از ${s.parts}"
        SKind.TEST -> bits += "${s.questions} سؤال"
        SKind.REVIEW -> bits += "جمع‌بندی + کدینگ + نکات تستی"
        else -> {}
    }
    bits += hm(s.minutes)
    return fa(bits.joinToString(" • "))
}

fun openSession(s: Session, c: PassContent, nav: CalmNavigator) {
    when (s.kind) {
        SKind.STUDY, SKind.SUMMARY, SKind.REVIEW -> if (s.lessonId.isNotEmpty()) nav.push(Route.Lesson(s.lessonId))
        SKind.TEST -> {
            val q = c.lessonById[s.lessonId]?.questions ?: 0
            if (q > 0) nav.push(Route.Quiz(s.subjectId, s.questions.coerceAtLeast(1), ordered = true, source = com.example.ui.calm.M28PastQuiz.LESSON + s.lessonId))
            else nav.push(Route.Quiz(s.subjectId, s.questions.coerceAtLeast(5)))
        }
        SKind.FARJE, SKind.SECOND -> if (s.subjectId.isNotEmpty()) nav.push(Route.Subject(s.subjectId))
        SKind.MOCK -> nav.push(Route.Tool(ToolId.EXAM_ARCHIVE))
    }
}

@Composable
private fun SessionRow(s: Session, c: PassContent, ctrl: PassController, data: PassData, nav: CalmNavigator, isToday: Boolean, open: (Dlg) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val done = ctrl.isDone(s, data)
    val skipped = ctrl.isSkipped(s, data)
    val col = kindColor(s.kind, cs)
    FancyCard(accent = col, onClick = { openSession(s, c, nav) }, modifier = Modifier.testTag("pass_session")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isToday) Checkbox(checked = done, onCheckedChange = { ctrl.tick(s, it) }, enabled = !skipped)
            else Box(Modifier.size(10.dp).background(col, CircleShape))
            Spacer(Modifier.width(6.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    sessionTitle(s, c), fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleSmall, color = if (done || skipped) cs.onSurfaceVariant else cs.onSurface,
                )
                Text(
                    (if (skipped) "امروز نه · " else "") + SKindLabel(s.kind) + " · " + sessionDetail(s, c),
                    style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 2,
                )
            }
            if (s.locked) Icon(Icons.Rounded.Lock, "قفل", tint = cs.onSurfaceVariant, modifier = Modifier.size(16.dp))
            SessionMenu(s, c, ctrl, data, isToday, skipped, open, onOpen = { openSession(s, c, nav) })
        }
    }
}

@Suppress("FunctionName")
private fun SKindLabel(k: SKind) = k.title

@Composable
private fun SessionMenu(s: Session, c: PassContent, ctrl: PassController, data: PassData, isToday: Boolean, skipped: Boolean, open: (Dlg) -> Unit, onOpen: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    val lessonWork = s.lessonId.isNotEmpty() && (s.kind == SKind.STUDY || s.kind == SKind.SUMMARY || s.kind == SKind.TEST)
    Box {
        IconButton(onClick = { menu = true }, modifier = Modifier.size(40.dp)) { Icon(Icons.Rounded.MoreVert, "گزینه‌ها") }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            DropdownMenuItem(text = { Text("باز کردن") }, onClick = { menu = false; onOpen() })
            if (isToday && !skipped && !ctrl.isDone(s, data)) DropdownMenuItem(text = { Text(if (lessonWork) "امروز نه (از فردا)" else "امروز نه") }, onClick = { menu = false; ctrl.skip(s) })
            if (isToday && skipped) DropdownMenuItem(text = { Text("برگرداندن به امروز") }, onClick = { menu = false; ctrl.unskip(s) })
            if (lessonWork) {
                DropdownMenuItem(text = { Text("انتقال به روز دیگر…") }, onClick = { menu = false; open(Dlg.Move(s)) })
                val locked = s.lessonId in data.state.locks
                DropdownMenuItem(text = { Text(if (locked) "برداشتن قفل" else "قفل روی همین روز") }, onClick = { menu = false; ctrl.toggleLock(s.lessonId, s.day) })
                val cur = data.state.durations[s.lessonId] ?: c.lessonById[s.lessonId]?.let { PassEngine.studyMinutes(it, data.config, null) } ?: 45
                DropdownMenuItem(text = { Text("مدت مطالعهٔ این درس…") }, onClick = { menu = false; open(Dlg.Duration(s.lessonId, cur)) })
                DropdownMenuItem(text = { Text("این درس را قبلاً خوانده‌ام") }, onClick = { menu = false; ctrl.setKnown(s.lessonId, true) })
                DropdownMenuItem(text = { Text("کنار گذاشتن این درس") }, onClick = { menu = false; ctrl.config { it.copy(excludedLessons = it.excludedLessons + s.lessonId) } })
            }
        }
    }
}

// ---------------------------------------------------------------------- هفته

private fun LazyListScope.weekTab(ctrl: PassController, c: PassContent, data: PassData, plan: PassPlan, nav: CalmNavigator, offset: Int, setOffset: (Int) -> Unit, open: (Dlg) -> Unit) {
    val from = offset * 7
    val days = plan.days.drop(from).take(7)
    item(key = "week_nav") {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { setOffset((offset - 1).coerceAtLeast(0)) }, enabled = offset > 0) { Text("هفتهٔ قبل") }
            Text(
                days.firstOrNull()?.let { dayShort(it.day) + " تا " + dayShort(days.last().day) } ?: "—",
                Modifier.weight(1f), style = MaterialTheme.typography.labelLarge,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            TextButton(onClick = { setOffset(offset + 1) }, enabled = plan.days.size > from + 7) { Text("هفتهٔ بعد") }
        }
    }
    if (days.isEmpty()) item(key = "week_empty") { FancyCard { Text("تا کنکور روزی باقی نمانده.") } }
    days.forEach { d ->
        item(key = "wd_${d.day}") {
            val cs = MaterialTheme.colorScheme
            FancyCard(accent = if (d.overload > 0) cs.error else cs.primary) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(dayShort(d.day) + if (d.day == plan.today) " (امروز)" else "", Modifier.weight(1f), fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleSmall)
                    Text(fa("${hm(d.planned)} / ${hm(d.capacity)}"), style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                }
                if (d.capacity > 0) SmoothBar((d.planned.toFloat() / d.capacity).coerceIn(0f, 1f), color = if (d.overload > 0) cs.error else cs.primary, modifier = Modifier.padding(vertical = 4.dp), height = 6.dp)
                if (d.finalsToday.isNotEmpty()) Text("امتحان نهایی: " + d.finalsToday.joinToString("، ") { c.subjectById[it]?.title ?: it }, color = cs.error, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                if (d.sessions.isEmpty()) Text(if (d.capacity == 0) "استراحت" else "—", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                d.sessions.forEach { s ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { openSession(s, c, nav) }) {
                        Box(Modifier.size(8.dp).background(kindColor(s.kind, cs), CircleShape))
                        Spacer(Modifier.width(6.dp))
                        Text(sessionTitle(s, c), Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            color = if (ctrl.isDone(s, data)) cs.onSurfaceVariant else cs.onSurface)
                        Text(fa("${s.minutes}′"), style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                        if (s.locked) Icon(Icons.Rounded.Lock, null, Modifier.size(12.dp), tint = cs.onSurfaceVariant)
                        SessionMenu(s, c, ctrl, data, isToday = d.day == plan.today, skipped = ctrl.isSkipped(s, data), open = open, onOpen = { openSession(s, c, nav) })
                    }
                }
                TextButton(onClick = { open(Dlg.DayMinutes(d.day, d.capacity)) }) { Text("وقت این روز") }
            }
        }
    }
}

// ---------------------------------------------------------------------- پیشرفت

private fun LazyListScope.progressTab(ctrl: PassController, c: PassContent, data: PassData, plan: PassPlan, open: (Dlg) -> Unit) {
    item(key = "p_summary") { SummaryCard(plan, data) }
    item(key = "p_numbers") {
        val f = plan.feasibility
        val cs = MaterialTheme.colorScheme
        FancyCard(accent = if (f.feasible) cs.success else cs.error, modifier = Modifier.testTag("pass_numbers")) {
            Text("حساب دقیق وقت", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
            NumberRow("کار مانده برای دور کامل (مطالعه + تست)", hm(f.requiredMinutes))
            NumberRow("وقت مطالعه تا هدف (" + dayShort(plan.targetDay) + ")", hm(f.availableMinutes))
            NumberRow("وقت مطالعه تا روز قبل از کنکور", hm(f.availableToExam))
            NumberRow("ساعت هفتگی تو", hm(f.currentWeeklyMinutes))
            if (!f.feasible || f.usesReserve) NumberRow("ساعت هفتگی لازم برای جا شدن", if (f.neededWeeklyMinutes > 0) hm(f.neededWeeklyMinutes) else "بیش از ۲۰ ساعت در روز")
            NumberRow("روزهای مانده تا کنکور / روزهای مطالعه", fa("${f.daysLeft} / ${f.activeDays}"))
            NumberRow("روزهای آخر برای جمع‌بندی", fa("${plan.reserveDays} روز"))
            val finish = plan.projectedFinish
            NumberRow("پایان پیش‌بینی‌شدهٔ دور کامل", finish?.let { dayLabel(it, false) } ?: "بیش از یک سال")
            if (finish != null) {
                val diff = (plan.targetDay - finish).toInt()
                Text(
                    fa(if (diff >= 0) "$diff روز زودتر از هدف تمام می‌شود." else "${-diff} روز دیرتر از هدف تمام می‌شود."),
                    color = if (diff >= 0) cs.success else cs.error, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium,
                )
            }
            if (data.config.compress == Compress.OFF && !f.feasible) NumberRow("با حالت فشرده: کار مانده", hm(f.compressedRequired) + if (f.compressedFeasible) " (جا می‌شود)" else " (باز هم جا نمی‌شود)")
            if (plan.reviewShare > 0) NumberRow("سهم مرورهای ۱/۳/۷ روزه از هر روز", fa("${(plan.reviewShare * 100).toInt()}٪"))
        }
    }
    warningItems(ctrl, plan, data, max = 6)
    item(key = "p_subj_title") { SectionTitle("پیشرفت هر درس", Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) }
    plan.subjects.filter { !it.excluded }.forEach { sp ->
        item(key = "ps_${sp.id}") {
            val cs = MaterialTheme.colorScheme
            FancyCard(accent = if (sp.meetsDeadline) cs.primary else cs.error) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(sp.title, Modifier.weight(1f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Text(fa("${sp.done}/${sp.total}"), style = MaterialTheme.typography.labelLarge)
                }
                SmoothBar(if (sp.total == 0) 0f else sp.done.toFloat() / sp.total, modifier = Modifier.padding(vertical = 4.dp), height = 7.dp, color = if (sp.meetsDeadline) cs.primary else cs.error)
                val bits = ArrayList<String>()
                if (sp.minutesLeft > 0) bits += "مانده: " + hm(sp.minutesLeft)
                sp.finishDay?.let { bits += "پایان: " + dayShort(it) }
                sp.finalDay?.let { bits += "نهایی: " + dayShort(it) }
                if (!sp.meetsDeadline) bits += "به مهلت نمی‌رسد"
                if (bits.isNotEmpty()) Text(fa(bits.joinToString(" • ")), style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            }
        }
    }
    item(key = "p_info") { TextButton(onClick = { open(Dlg.Info) }, modifier = Modifier.padding(horizontal = 12.dp)) { Text("تاریخ‌ها و ضرایب کنکور ۱۴۰۶ ←") } }
}

@Composable
private fun NumberRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.Top) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(8.dp))
        Text(fa(value), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
    }
}

// ---------------------------------------------------------------------- درس‌ها

private fun LazyListScope.lessonsTab(ctrl: PassController, c: PassContent, data: PassData, plan: PassPlan) {
    val cfg = data.config
    item(key = "l_head") {
        FancyCard {
            Text("هر درس یا هر کتاب را می‌توانی کنار بگذاری یا برگردانی؛ برنامه همان لحظه دوباره حساب می‌شود و دور کامل فقط درس‌های روشن را می‌پوشاند.", style = MaterialTheme.typography.bodyMedium)
            val zeroCount = c.lessons.count { it.zero }
            if (zeroCount > 0) SwitchRow(fa("درس‌های «پایه از صفر» هم در دور کامل باشند ($zeroCount درس)"), cfg.includeZero) { on -> ctrl.config { it.copy(includeZero = on) } }
        }
    }
    c.subjects.forEach { s ->
        item(key = "ls_${s.id}") { SubjectLessonsCard(ctrl, c, data, plan, s.id) }
    }
}

@Composable
private fun SubjectLessonsCard(ctrl: PassController, c: PassContent, data: PassData, plan: PassPlan, sid: String) {
    val cfg = data.config
    val s = c.subjectById[sid] ?: return
    val on = sid !in cfg.excludedSubjects && (!s.optional || sid in cfg.includedSubjects || PassEngine.hasFinal(cfg, sid))
    var expanded by rememberSaveable(sid) { mutableStateOf(false) }
    val lessons = c.lessons.filter { it.subjectId == sid && (cfg.includeZero || !it.zero) }
    val cs = MaterialTheme.colorScheme
    FancyCard(accent = if (on) cs.primary else cs.outline) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(s.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                val coef = if (s.coefficient > 0) "ضریب کنکور ${s.coefficient}" else "فقط سوابق (نهایی)"
                val inCount = lessons.count { it.id !in cfg.excludedLessons }
                Text(fa("$coef • ${inCount} از ${lessons.size} درس در برنامه"), style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            }
            Switch(checked = on, onCheckedChange = { v ->
                ctrl.config { x ->
                    if (v) x.copy(excludedSubjects = x.excludedSubjects - sid, includedSubjects = if (s.optional) x.includedSubjects + sid else x.includedSubjects)
                    else x.copy(excludedSubjects = x.excludedSubjects + sid, includedSubjects = x.includedSubjects - sid)
                }
            })
        }
        if (on) {
            LevelChips(cfg.levels[sid] ?: 0) { lv -> ctrl.config { x -> x.copy(levels = x.levels + (sid to lv)) } }
            TextButton(onClick = { expanded = !expanded }) { Text(if (expanded) "بستن فهرست درس‌ها" else fa("فهرست ${lessons.size} درس")) }
            if (expanded) lessons.forEach { l ->
                val inPlan = l.id !in cfg.excludedLessons
                val known = l.id in data.state.known
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Checkbox(checked = inPlan, onCheckedChange = { v -> ctrl.config { x -> x.copy(excludedLessons = if (v) x.excludedLessons - l.id else x.excludedLessons + l.id) } })
                    Column(Modifier.weight(1f)) {
                        Text(l.title, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis, color = if (inPlan) cs.onSurface else cs.onSurfaceVariant)
                        val fin = plan.finishOf[l.id]
                        Text(
                            fa(hm(PassEngine.studyMinutes(l, cfg, data.state.durations[l.id])) + (if (l.questions > 0) " • ${l.questions} تست کنکور" else "") + (fin?.let { " • " + dayShort(it) } ?: "")),
                            style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant,
                        )
                    }
                    if (inPlan) AppChip(selected = known, onClick = { ctrl.setKnown(l.id, !known) }, label = { Text(if (known) "خوانده‌ام ✓" else "خوانده‌ام") })
                }
            }
        }
    }
}

@Composable
private fun LevelChips(level: Int, onPick: (Int) -> Unit) {
    WrapRow(Modifier.padding(top = 4.dp)) {
        Level.entries.forEach { lv -> AppChip(selected = level == lv.code, onClick = { onPick(lv.code) }, label = { Text(lv.title) }) }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

// ---------------------------------------------------------------------- تنظیمات

private fun LazyListScope.settingsTab(ctrl: PassController, c: PassContent, data: PassData, plan: PassPlan, onOldPlanner: () -> Unit, open: (Dlg) -> Unit) {
    val cfg = data.config
    item(key = "st_exam") {
        FancyCard {
            ExamDateEditor(cfg, c.table) { day, fromTable -> ctrl.config { it.copy(examDay = day, examFromTable = fromTable) } }
        }
    }
    item(key = "st_hours") {
        FancyCard {
            Text("وقت مطالعهٔ هر روز هفته", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
            HoursEditor(cfg.weekdayMinutes) { h -> ctrl.config { it.copy(weekdayMinutes = h) } }
        }
    }
    item(key = "st_pace") {
        FancyCard {
            Text("سرعت مطالعه", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
            PaceChips(cfg.pacePercent) { p -> ctrl.config { it.copy(pacePercent = p) } }
            Text("حداکثر طول هر جلسه", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
            WrapRow {
                listOf(30, 45, 60, 90).forEach { m -> AppChip(selected = cfg.sessionMax == m, onClick = { ctrl.config { it.copy(sessionMax = m) } }, label = { Text(fa("$m دقیقه")) }) }
            }
            SwitchRow("مرورهای فاصله‌دار (۱، ۳ و ۷ روز بعد)", cfg.reviews) { v -> ctrl.config { it.copy(reviews = v) } }
            SwitchRow("حالت فشرده (درس‌های کم‌ضریب: خلاصه و کدینگ)", cfg.compress == Compress.ON) { v -> ctrl.config { it.copy(compress = if (v) Compress.ON else Compress.OFF) } }
        }
    }
    item(key = "st_finals") {
        FancyCard {
            FinalsEditor(cfg, c) { f -> ctrl.config { it.copy(finals = f) } }
        }
    }
    item(key = "st_more") {
        FancyCard {
            TextButton(onClick = { open(Dlg.Info) }) { Text("تاریخ‌ها و ضرایب کنکور ۱۴۰۶ و وضعیتشان") }
            TextButton(onClick = { ctrl.reopenSetup() }) { Text("راه‌اندازی دوباره (۳ مرحله)") }
            TextButton(onClick = onOldPlanner) { Text("برنامه‌ریز ساعتی قبلی (ساعت مدرسه / سرباز معلم)") }
            var confirm by remember { mutableStateOf(false) }
            TextButton(onClick = { confirm = true }) { Text("پاک کردن همهٔ تیک‌ها و شروع از نو", color = MaterialTheme.colorScheme.error) }
            if (confirm) AlertDialog(
                onDismissRequest = { confirm = false },
                confirmButton = { TextButton(onClick = { confirm = false; ctrl.resetAll() }) { Text("پاک کن") } },
                dismissButton = { TextButton(onClick = { confirm = false }) { Text("نه") } },
                title = { Text("شروع از نو؟") },
                text = { Text("تیک‌ها، جابه‌جایی‌ها و قفل‌های برنامه پاک می‌شوند. پیشرفت درس‌ها در خود برنامه (درس‌های خوانده‌شده) دست نمی‌خورد.") },
            )
        }
    }
}

@Composable
private fun PaceChips(pace: Int, onPick: (Int) -> Unit) {
    WrapRow {
        listOf(80 to "تند", 100 to "معمولی", 130 to "آرام", 160 to "خیلی آرام").forEach { (p, l) ->
            AppChip(selected = pace == p, onClick = { onPick(p) }, label = { Text(fa("$l (٪$p)")) })
        }
    }
}

@Composable
fun HoursEditor(minutes: List<Int>, onChange: (List<Int>) -> Unit) {
    val cs = MaterialTheme.colorScheme
    WrapRow(Modifier.padding(vertical = 4.dp)) {
        listOf(2, 3, 4, 6, 8).forEach { h ->
            AppChip(selected = minutes.all { it == h * 60 }, onClick = { onChange(List(7) { h * 60 }) }, label = { Text(fa("همه $h ساعت")) })
        }
    }
    minutes.forEachIndexed { i, m ->
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(Jalali.dayNames[i], Modifier.width(if (Compact.on) 64.dp else 86.dp), style = MaterialTheme.typography.bodyMedium)
            IconButton(onClick = { onChange(minutes.toMutableList().also { it[i] = (m - 15).coerceAtLeast(0) }) }, modifier = Modifier.size(36.dp)) { Icon(Icons.Rounded.Remove, "کم") }
            Text(if (m == 0) "استراحت" else hm(m), Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            IconButton(onClick = { onChange(minutes.toMutableList().also { it[i] = (m + 15).coerceAtMost(16 * 60) }) }, modifier = Modifier.size(36.dp)) { Icon(Icons.Rounded.Add, "زیاد") }
        }
    }
    Text(fa("جمع هفته: " + hm(minutes.sum())), style = MaterialTheme.typography.labelLarge, color = cs.primary, modifier = Modifier.padding(top = 4.dp))
}

@Composable
private fun JalaliField(label: String, day: Long?, onValid: (Long) -> Unit, modifier: Modifier = Modifier) {
    var text by remember(day) { mutableStateOf(day?.let { fa(jalaliText(it)) } ?: "") }
    val parsed = parseJalali(text)
    OutlinedTextField(
        value = text, onValueChange = { t -> text = t; parseJalali(t)?.let(onValid) },
        label = { Text(label) }, singleLine = true, isError = text.isNotBlank() && parsed == null,
        supportingText = { Text(parsed?.let { dayLabel(it) } ?: "مثل ۱۴۰۶/۰۴/۱۱") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun ExamDateEditor(cfg: PassConfig, table: KonkurTable?, onChange: (Long, Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("تاریخ کنکور", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        if (cfg.examFromTable) UnconfirmedBadge(table?.konkur?.status?.let { KonkurTable.statusLabel(it) } ?: "تأیید نشده")
        else UnconfirmedBadge("تاریخ خودت")
    }
    table?.konkur?.note?.takeIf { it.isNotBlank() && cfg.examFromTable }?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    JalaliField("روز کنکور (شمسی)", cfg.examDay.takeIf { it > 0 }, onValid = { onChange(it, false) }, modifier = Modifier.padding(top = 6.dp))
    val tableDay = table?.konkur?.jalali?.let { parseJalali(it) }
    if (tableDay != null && (!cfg.examFromTable || tableDay != cfg.examDay)) TextButton(onClick = { onChange(tableDay, true) }) { Text("برگرداندن به تاریخ جدول (" + dayLabel(tableDay, false) + ")") }
}

private enum class FinalPreset(val title: String) { NONE("نهایی ندارم"), G12("خرداد ۱۴۰۶ — دوازدهم"), G11_12("خرداد ۱۴۰۶ — یازدهم و دوازدهم"), DEY("دی ۱۴۰۵ (داوطلب آزاد / جامانده)") }

@Composable
fun FinalsEditor(cfg: PassConfig, c: PassContent, onChange: (Map<String, FinalCfg>) -> Unit) {
    val table = c.table
    val cs = MaterialTheme.colorScheme
    Text("امتحانات نهایی (هم‌زمان با کنکور)", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
    Text("درس‌های نهایی پیش از امتحانشان تمام می‌شوند و چند روز قبل از هر امتحان (فرجه) برای مرور همان درس نگه داشته می‌شود؛ هدف کنکور جدا حساب می‌شود.", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
    val subjIds = c.subjects.map { it.id }
    WrapRow(Modifier.padding(vertical = 4.dp)) {
        FinalPreset.entries.forEach { p ->
            AppChip(selected = false, onClick = {
                onChange(
                    when (p) {
                        FinalPreset.NONE -> emptyMap()
                        FinalPreset.G12 -> finalsFromTable(table, "khordad", setOf(12), subjIds)
                        FinalPreset.G11_12 -> finalsFromTable(table, "khordad", setOf(11, 12), subjIds)
                        FinalPreset.DEY -> finalsFromTable(table, "dey", setOf(12), subjIds)
                    }
                )
            }, label = { Text(p.title) })
        }
    }
    cfg.finals.entries.sortedBy { it.value.day ?: Long.MAX_VALUE }.forEach { (key, f) ->
        val sid = PassEngine.finalSubject(key)
        val title = (c.subjectById[sid]?.title ?: sid) + fa(if (f.grade > 0) " (پایهٔ ${f.grade})" else "")
        val tf = table?.finals?.firstOrNull { it.subjectId == sid && it.grade == f.grade && parseJalali(it.jalali) == f.day }
        Column(Modifier.padding(top = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, Modifier.weight(1f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                if (tf != null) { if (!KonkurTable.isConfirmed(tf.status)) UnconfirmedBadge() } else UnconfirmedBadge("تاریخ خودت")
                TextButton(onClick = { onChange(cfg.finals - key) }) { Text("حذف") }
            }
            JalaliField("روز امتحان", f.day, onValid = { d -> onChange(cfg.finals + (key to f.copy(day = d))) })
        }
    }
}

// ---------------------------------------------------------------------- dialogs

@Composable
private fun MoveDialog(s: Session, plan: PassPlan, onPick: (Long) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("بستن") } },
        title = { Text("انتقال به کدام روز؟") },
        text = {
            Column {
                WrapRow {
                    plan.days.take(14).filter { it.day != s.day }.forEach { d ->
                        AppChip(selected = false, onClick = { onPick(d.day) }, label = { Text(dayShort(d.day) + fa(" (${hm((d.capacity - d.planned).coerceAtLeast(0))} خالی)")) })
                    }
                }
            }
        },
    )
}

@Composable
private fun DurationDialog(current: Int, onPick: (Int?) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = { onPick(null) }) { Text("برگرداندن به خودکار") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("بستن") } },
        title = { Text(fa("مدت مطالعهٔ این درس (الان ${hm(current)})")) },
        text = { WrapRow { listOf(20, 30, 45, 60, 75, 90, 120, 150).forEach { m -> AppChip(selected = m == current, onClick = { onPick(m) }, label = { Text(fa("$m دقیقه")) }) } } },
    )
}

@Composable
private fun DayMinutesDialog(day: Long, current: Int, onPick: (Int?) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = { onPick(null) }) { Text("مثل بقیهٔ هفته") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("بستن") } },
        title = { Text("وقت " + dayShort(day)) },
        text = { WrapRow { listOf(0, 60, 120, 180, 240, 300, 360, 480, 600).forEach { m -> AppChip(selected = m == current, onClick = { onPick(m) }, label = { Text(if (m == 0) "تعطیل" else hm(m)) }) } } },
    )
}

/** «تاریخ‌ها و ضرایب» as a page of the planner. */
@Composable
fun PassInfoPage(table: KonkurTable?, onBack: () -> Unit) {
    androidx.activity.compose.BackHandler(onBack = onBack)
    ScreenList(title = "تاریخ‌ها و ضرایب ۱۴۰۶", subtitle = "وضعیت هر مورد؛ هر تاریخ را در «تنظیمات» می‌توانی عوض کنی", onBack = onBack) {
        passInfoItems(table)
    }
}

/** The dates & weights page (status of every item; every date can be changed in «تنظیمات»). */
internal fun androidx.compose.foundation.lazy.LazyListScope.passInfoItems(table: KonkurTable?) {
    fun row(key: String, content: @Composable () -> Unit) = item(key = key) { Column(Modifier.padding(horizontal = 18.dp, vertical = 1.dp)) { content() } }
    if (table == null) { row("none") { Text("جدول تاریخ‌ها خوانده نشد.") }; return }
    row("k") { InfoLine("کنکور ۱۴۰۶", parseJalali(table.konkur.jalali)?.let { dayLabel(it, false) } ?: "اعلام نشده", table.konkur.status) }
    row("kn") { Text(table.konkur.note, style = MaterialTheme.typography.bodySmall) }
    row("ch") { Spacer(Modifier.height(8.dp)); Text("ضرایب کنکور (دروس اختصاصی، رسمی ۱۴۰۶)", fontWeight = FontWeight.Bold) }
    table.konkurCoefficients.entries.sortedByDescending { it.value }.forEach { (k, v) -> row("c_$k") { Text(fa("${subjectName(k)}: ضریب $v"), style = MaterialTheme.typography.bodySmall) } }
    row("rs") {
        val (g11, g12, k) = table.recordsShare
        Spacer(Modifier.height(8.dp))
        Text(fa("سهم‌ها (رسمی): سوابق تحصیلی $g11٪ یازدهم + $g12٪ دوازدهم، کنکور $k٪"), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
    }
    row("kh") { Spacer(Modifier.height(8.dp)); Text("امتحانات نهایی خرداد ۱۴۰۶ (برآورد، هنوز اعلام نشده)", fontWeight = FontWeight.Bold) }
    table.finals.filter { it.session == "khordad" }.sortedBy { it.jalali }.forEachIndexed { i, f -> row("f_$i") { InfoLine(f.title + fa(" (${f.grade})"), parseJalali(f.jalali)?.let { dayShort(it) } ?: f.jalali, f.status) } }
    row("dy") { Spacer(Modifier.height(8.dp)); Text("نوبت دی ۱۴۰۵ (فقط داوطلب آزاد / جامانده)", fontWeight = FontWeight.Bold) }
    table.finals.filter { it.session == "dey" }.sortedBy { it.jalali }.forEachIndexed { i, f -> row("d_$i") { InfoLine(f.title, parseJalali(f.jalali)?.let { dayShort(it) } ?: f.jalali, f.status) } }
    table.notes.forEachIndexed { i, n -> row("n_$i") { Text("• $n", style = MaterialTheme.typography.bodySmall) } }
    row("src") { Text("منبع: " + table.source + fa(" • به‌روزشده: ") + table.generated, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
}

private fun subjectName(id: String) = when (id) {
    "fonoon" -> "ادبیات (علوم و فنون و فارسی تخصصی)"; "math" -> "ریاضی"; "arabic" -> "عربی"; "history" -> "تاریخ"; "geography" -> "جغرافیا"
    "sociology" -> "علوم اجتماعی"; "philosophy" -> "فلسفه و منطق"; "economics" -> "اقتصاد"; "psychology" -> "روان‌شناسی"; else -> id
}

@Composable
private fun InfoLine(label: String, value: String, status: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(4.dp))
        if (!KonkurTable.isConfirmed(status)) UnconfirmedBadge() else UnconfirmedBadge("رسمی")
    }
}

// ====================================================================== setup (3 steps)

@Composable
private fun PassSetup(ctrl: PassController, c: PassContent, data: PassData, onOldPlanner: () -> Unit) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var draft by remember(data.config.setupDone) { mutableStateOf(data.config) }
    val titles = listOf("تاریخ‌ها", "وقت هر روز", "درس‌ها")
    ScreenList(title = "ساختن برنامهٔ دور کامل", subtitle = fa("مرحلهٔ ${step + 1} از ۳: ${titles[step]}")) {
        item(key = "setup_bar") { SmoothBar((step + 1) / 3f, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp).fillMaxWidth(), height = 6.dp) }
        when (step) {
            0 -> item(key = "setup_dates") {
                FancyCard(modifier = Modifier.testTag("pass_setup")) {
                    ExamDateEditor(draft, c.table) { d, t -> draft = draft.copy(examDay = d, examFromTable = t) }
                }
                FancyCard {
                    FinalsEditor(draft, c) { f -> draft = draft.copy(finals = f) }
                }
            }
            1 -> item(key = "setup_hours") {
                FancyCard(modifier = Modifier.testTag("pass_setup")) {
                    Text("هر روز چقدر وقت مفید مطالعه داری؟", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
                    Text("وقت واقعی بزن (بدون استراحت‌ها). برنامه همهٔ درس‌ها را در همین وقت می‌چیند و اگر جا نشود، دقیق می‌گوید چقدر کم است.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    HoursEditor(draft.weekdayMinutes) { draft = draft.copy(weekdayMinutes = it) }
                    Text("سرعت مطالعه", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                    PaceChips(draft.pacePercent) { draft = draft.copy(pacePercent = it) }
                }
                SetupEstimate(c, draft, data)
            }
            else -> {
                item(key = "setup_subj_head") {
                    FancyCard(modifier = Modifier.testTag("pass_setup")) {
                        Text("قوت و ضعف هر درس (اختیاری)", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
                        Text("درس ضعیف وقت بیشتر و زودتر می‌گیرد؛ درس قوی سریع‌تر خوانده می‌شود. درسی را که نمی‌خواهی خاموش کن.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val zeroCount = c.lessons.count { it.zero }
                        if (zeroCount > 0) SwitchRow(fa("درس‌های «پایه از صفر» هم باشند ($zeroCount درس)"), draft.includeZero) { draft = draft.copy(includeZero = it) }
                    }
                }
                c.subjects.forEach { s ->
                    item(key = "setup_s_${s.id}") {
                        val on = s.id !in draft.excludedSubjects && (!s.optional || s.id in draft.includedSubjects || PassEngine.hasFinal(draft, s.id))
                        FancyCard(accent = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val n = c.lessons.count { it.subjectId == s.id && (draft.includeZero || !it.zero) }
                                Column(Modifier.weight(1f)) {
                                    Text(s.title, fontWeight = FontWeight.Bold)
                                    Text(fa((if (s.coefficient > 0) "ضریب ${s.coefficient}" else "فقط نهایی") + " • $n درس"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(checked = on, onCheckedChange = { v ->
                                    draft = if (v) draft.copy(excludedSubjects = draft.excludedSubjects - s.id, includedSubjects = if (s.optional) draft.includedSubjects + s.id else draft.includedSubjects)
                                    else draft.copy(excludedSubjects = draft.excludedSubjects + s.id, includedSubjects = draft.includedSubjects - s.id)
                                })
                            }
                            if (on) LevelChips(draft.levels[s.id] ?: 0) { draft = draft.copy(levels = draft.levels + (s.id to it)) }
                        }
                    }
                }
            }
        }
        item(key = "setup_nav") {
            WrapRow(Modifier.padding(16.dp)) {
                if (step > 0) OutlinedButton(onClick = { step-- }) { Text("قبلی") }
                if (step < 2) Button(onClick = { step++ }, enabled = draft.examDay > todayEpoch(), modifier = Modifier.testTag("pass_next")) { Text("بعدی") }
                else Button(onClick = { ctrl.finishSetup(draft) }, enabled = draft.examDay > todayEpoch(), modifier = Modifier.testTag("pass_build")) { Text("ساختن برنامه") }
            }
        }
        item(key = "setup_old") { TextButton(onClick = onOldPlanner, modifier = Modifier.padding(horizontal = 12.dp)) { Text("برنامه‌ریز ساعتی قبلی (ساعت مدرسه / سرباز معلم)") } }
    }
}

/** Live numbers while choosing hours: required vs available, computed with the engine on this draft (off the main thread). */
@Composable
private fun SetupEstimate(c: PassContent, draft: PassConfig, data: PassData) {
    var est by remember { mutableStateOf<PassPlan?>(null) }
    DisposableEffect(draft, c) {
        val t = Thread({
            val r = runCatching { PassEngine.generate(PassEngine.Input(c.lessons, c.subjects, data.copy(config = draft.copy(setupDone = true), state = data.state.copy(frozen = null)), emptyMap(), todayEpoch())) }.getOrNull()
            if (!Thread.currentThread().isInterrupted && r != null) est = r
        }, "fullpass-estimate").apply { isDaemon = true; start() }
        onDispose { t.interrupt() }
    }
    val e = est ?: return
    val f = e.feasibility
    val cs = MaterialTheme.colorScheme
    FancyCard(accent = if (f.feasible) cs.success else cs.error) {
        Text(if (f.feasible) "با این ساعت‌ها دور کامل جا می‌شود ✓" else "با این ساعت‌ها دور کامل جا نمی‌شود", fontWeight = FontWeight.Black)
        NumberRow("کار لازم (مطالعه + تست)", hm(f.requiredMinutes))
        NumberRow("وقت تا کنکور", hm(f.availableToExam))
        if (!f.feasible && f.neededWeeklyMinutes > 0) NumberRow("ساعت هفتگی لازم", hm(f.neededWeeklyMinutes))
        e.projectedFinish?.let { NumberRow("پایان دور کامل", dayLabel(it, false)) }
    }
}
