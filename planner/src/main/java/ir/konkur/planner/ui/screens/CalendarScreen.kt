package ir.konkur.planner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.Fa
import ir.konkur.engine.Jalali
import ir.konkur.engine.JalaliDate
import ir.konkur.planner.data.BlockEntity
import ir.konkur.planner.data.DayAgg
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import ir.konkur.planner.ui.theme.LocalK
import ir.konkur.planner.ui.theme.subjectColor
import java.time.LocalDate

@Composable
fun CalendarScreen(vm: MainViewModel, go: (String) -> Unit) {
    val today = vm.today()
    val app by vm.appPrefs.collectAsStateWithLifecycle()
    var ym by remember { mutableStateOf(JalaliDate.ofEpochDay(today).let { it.year to it.month }) }
    var weekMode by remember { mutableStateOf(false) }
    var selected by remember { mutableLongStateOf(today) }
    var detail by remember { mutableStateOf<Long?>(null) }
    val first = JalaliDate(ym.first, ym.second, 1).toEpochDay()
    val len = Jalali.monthLength(ym.first, ym.second)
    var aggs by remember { mutableStateOf<Map<Long, DayAgg>>(emptyMap()) }
    LaunchedEffect(ym, vm.planVersion) { aggs = vm.days(first - 7, first + len + 7).associateBy { it.day } }
    val holidays = remember { vm.holidays() }
    // v3: قلم‌چی exam dates removed (the user: only use their design as a model)
    val mockDays = emptyMap<Long, ir.konkur.planner.data.MockExam>()
    val heat = aggs.filter { it.key < today || (it.key == today && it.value.logged > 0) }.mapValues { it.value.ratio }
    val dots = aggs.mapValues { it.value.logged }
    val wide = LocalConfiguration.current.screenWidthDp >= 720
    val k = LocalK.current

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("تقویم", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
            Segmented(listOf(false, true), weekMode, { if (it) "هفته" else "ماه" }, modifier = Modifier.width(170.dp)) { weekMode = it }
        }
        val grid: @Composable ColumnScope.() -> Unit = {
            // v12: month / week steps are a real pager (snapping fling, next = the page to the left, same direction as the
            // tab pager it sits in) instead of the old detectHorizontalDragGestures detector that swallowed the drag
            val natural = app?.swipeNatural != false
            KCard(Modifier.fillMaxWidth()) {
                if (!weekMode) {
                    ir.konkur.planner.ui.components.StepPager(ym.first * 12 + ym.second - 1, { i -> ym = i / 12 to i % 12 + 1 }, natural, Modifier.fillMaxWidth()) { i ->
                        Column(Modifier.fillMaxWidth()) {
                            JalaliMonthGrid(i / 12, i % 12 + 1, selected, null, null, holidays, heat, dots,
                                cellHeight = if (wide) 64.dp else 50.dp, onMonth = { y, m -> ym = y to m }) { selected = it; detail = it }
                        }
                    }
                } else {
                    // week number of the first day (the host's «شروع هفته», شنبه by default) of the selected day's week
                    val anchor = ir.konkur.planner.data.WeekStart.anchor()
                    val sat = ir.konkur.planner.data.WeekStart.startOf(selected)
                    val week = Math.floorDiv(sat - anchor, 7L).toInt()
                    ir.konkur.planner.ui.components.StepPager(week, { w ->
                        selected += 7L * (w - week)
                        JalaliDate.ofEpochDay(selected).let { ym = it.year to it.month }
                    }, natural, Modifier.fillMaxWidth()) { w ->
                        val ws = anchor + 7L * w
                        Column(Modifier.fillMaxWidth()) { WeekStrip(vm, ws, selected, aggs, holidays, mockDays.keys, onStep = { st ->
                            selected += 7L * st; JalaliDate.ofEpochDay(selected).let { ym = it.year to it.month }
                        }) { selected = it; detail = it } }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Legend(listOf("بالای ۸۰٪" to k.success, "۴۰ تا ۸۰٪" to k.warning, "زیر ۴۰٪" to k.danger, "تعطیل/جمعه" to k.danger.copy(alpha = 0.5f)))
            }
        }
        val side: @Composable ColumnScope.() -> Unit = {
            MonthSummary(aggs.filterKeys { it in first until first + len }.values.toList(), today)
            val upcoming = holidays.filterKeys { it in today..today + 45 }.toSortedMap()
            if (upcoming.isNotEmpty()) {
                SectionTitle("تعطیلات پیش رو")
                KCard(Modifier.fillMaxWidth()) {
                    upcoming.entries.take(6).forEach { (d, t) ->
                        Row(Modifier.padding(vertical = 3.dp)) {
                            Text(Fa.date(d, false), color = k.danger, modifier = Modifier.width(90.dp), style = MaterialTheme.typography.labelLarge)
                            Text(Fa.text(t), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            Spacer(Modifier.height(90.dp))
        }
        if (wide) Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) { Column(Modifier.weight(1.2f), content = grid); Column(Modifier.weight(1f), content = side) }
        else { grid(); side() }
    }
    detail?.let { d -> DayDetailSheet(vm, d, holidays[d], mockDays[d]) { detail = null } }
}

@Composable
private fun WeekStrip(vm: MainViewModel, ws: Long, selected: Long, aggs: Map<Long, DayAgg>, holidays: Map<Long, String>, mocks: Set<Long>, onStep: (Int) -> Unit, onPick: (Long) -> Unit) {
    val k = LocalK.current
    // v12: the week shown is the pager's page; ‹ › step the selection by a week, which animates the pager
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton({ onStep(-1) }) { Icon(Icons.Filled.ChevronRight, "قبل") }
        IconBadge(Icons.Filled.CalendarMonth, size = 30.dp)  // v9 row 57
        Text("${Fa.date(ws, false)} تا ${Fa.date(ws + 6)}", Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleSmall)
        IconButton({ onStep(1) }) { Icon(Icons.Filled.ChevronLeft, "بعد") }
    }
    for (i in 0..6) {
        val d = ws + i
        val a = aggs[d]
        val r = a?.ratio ?: -1.0
        val c = when { d > vm.today() || r < 0 -> MaterialTheme.colorScheme.outline; r >= 0.8 -> k.success; r >= 0.4 -> k.warning; else -> k.danger }
        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(16.dp))
            .background(if (d == selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable { onPick(d) }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.width(80.dp)) {
                val wd = LocalDate.ofEpochDay(d).dayOfWeek
                Text(Fa.weekday(wd), style = MaterialTheme.typography.labelLarge, color = if (holidays.containsKey(d) || wd == java.time.DayOfWeek.FRIDAY) k.danger else MaterialTheme.colorScheme.onSurface)
                Text(Fa.date(d, false), style = MaterialTheme.typography.labelSmall)
            }
            Column(Modifier.weight(1f)) {
                LinearProgressIndicator({ if (a == null || a.planned == 0) 0f else (a.done.toFloat() / a.planned).coerceIn(0f, 1f) }, Modifier.fillMaxWidth().height(8.dp).clip(CircleShape), color = c)
                Text(if (a == null || a.planned == 0) "بدون برنامه" else "${Fa.durationShort(a.done)} از ${Fa.durationShort(a.planned)}، ${Fa.digits(a.tests)} تست" +
                        (holidays[d]?.let { " · ${Fa.text(it)}" } ?: ""),
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun MonthSummary(days: List<DayAgg>, today: Long) {
    val past = days.filter { it.day <= today }
    val k = LocalK.current
    SectionTitle("گزارش این ماه")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatTile("مطالعه", Fa.durationShort(past.sumOf { it.done }), "از ${Fa.durationShort(past.sumOf { it.planned })}", k.grad1, Modifier.weight(1f))
        StatTile("تست", Fa.digits(past.sumOf { it.tests }), "${Fa.digits(past.sumOf { it.correct })} درست", k.warning, Modifier.weight(1f))
        StatTile("روز موفق", Fa.digits(past.count { it.planned > 0 && it.ratio >= 0.6 }), "از ${Fa.digits(past.count { it.planned > 0 })}", k.success, Modifier.weight(1f))
    }
}

@Composable
private fun DayDetailSheet(vm: MainViewModel, day: Long, holiday: String?, mock: ir.konkur.planner.data.MockExam?, onDismiss: () -> Unit) {
    val blocks by vm.blocksOf(day).collectAsStateWithLifecycle(emptyList())
    var agg by remember { mutableStateOf<DayAgg?>(null) }
    LaunchedEffect(day, blocks) { agg = vm.days(day, day).firstOrNull() }
    val k = LocalK.current
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.padding(horizontal = 18.dp).padding(bottom = 30.dp).verticalScroll(rememberScrollState())) {
            Text(Fa.dateWithWeekday(day), style = MaterialTheme.typography.headlineSmall)
            Text(Fa.text(vm.phaseTitle(day)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            holiday?.let { Text("🎉 ${Fa.text(it)}", color = k.danger, style = MaterialTheme.typography.titleSmall) }
            mock?.let { m ->
                KCard(Modifier.fillMaxWidth().padding(vertical = 6.dp), accent = k.grad2) {
                    Text("📝 ${Fa.text(m.title)} (${Fa.text(m.institute)})", style = MaterialTheme.typography.titleSmall)
                    if (m.type.isNotBlank()) Text("نوع: ${Fa.text(m.type)}", style = MaterialTheme.typography.bodySmall)
                    m.topics.take(10).forEach { Text("· ${Fa.text(it)}", style = MaterialTheme.typography.bodySmall) }
                }
            }
            agg?.let { a ->
                if (a.planned > 0 || a.screen != null) {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile("عملکرد", if (a.planned == 0) "—" else ir.konkur.planner.ui.components.Pct.of(a.done.toDouble() / a.planned), "${Fa.durationShort(a.done)} از ${Fa.durationShort(a.planned)}", k.grad1, Modifier.weight(1f))
                        StatTile("تست", Fa.digits(a.tests), "${Fa.digits(a.correct)}✓ ${Fa.digits(a.wrong)}✗ ${Fa.digits(a.blank)}○", k.warning, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile("صفحه", Fa.digits(a.pages), "${Fa.digits(a.reviews)} مرور", k.success, Modifier.weight(1f))
                        StatTile("گوشی", a.screen?.let { Fa.durationShort(it) } ?: "—", a.studyScreen?.let { "وسط مطالعه: ${Fa.durationShort(it)}" } ?: "دسترسی آمار نیست", k.danger, Modifier.weight(1f))
                    }
                }
            }
            SectionTitle("جلسه‌ها")
            if (blocks.isEmpty()) Text("جلسه‌ای ثبت نشده.", style = MaterialTheme.typography.bodySmall)
            blocks.forEach { b ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(subjectColor(b.subjectId)))
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(blockName(vm, b), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text(Fa.range(b.start, b.end), style = MaterialTheme.typography.labelSmall)
                        if (b.logged) Text(statusText(b), style = MaterialTheme.typography.labelSmall, color = statusColor(b))
                        b.note?.let { Text("📝 $it", style = MaterialTheme.typography.labelSmall) }
                    }
                }
            }
        }
    }
}
