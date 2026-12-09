package ir.konkur.planner.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import ir.konkur.planner.ui.components.subjectStripe
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.Fa
import ir.konkur.engine.Jalali
import ir.konkur.engine.JalaliDate
import ir.konkur.planner.data.BlockEntity
import ir.konkur.planner.data.BlockStatus
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import ir.konkur.planner.ui.theme.LocalK
import ir.konkur.planner.ui.theme.fill
import ir.konkur.planner.ui.theme.inkOn
import androidx.compose.ui.graphics.toArgb
import ir.konkur.planner.ui.theme.subjectColor
import java.time.LocalDate

/**
 * v10 display modes of the plan (the user 2026-12-04 «حالت‌های نمایش مختلف بزار», «شلوغ نباشه»): ONE mode at a time,
 * chosen with one switcher and remembered in [ir.konkur.planner.data.AppPrefs.planView].
 *  - «فهرست» list (the existing view, with its older styles فشرده / کارتی / تک‌درس / جدولی / عمودی / افقی in a menu)
 *  - «روز» hour track, blocks sized by their minutes, the current-time line
 *  - «هفته» 7 columns, blocks coloured by subject
 *  - «ماه» Jalali month heatmap of study minutes per day
 * Every number shown comes from the stored engine blocks through [PlanTotals] (one sum, used by every mode).
 */
object PlanModes {
    data class Mode(val id: String, val title: String, val icon: ImageVector)
    val MAIN = listOf(
        Mode("list", "فهرست", Icons.Filled.FormatListBulleted),
        Mode("day", "روز", Icons.Filled.ViewDay),
        Mode("week", "هفته", Icons.Filled.CalendarViewWeek),
        Mode("month", "ماه", Icons.Filled.CalendarViewMonth))
    /** the list's styles kept from v6–v9 (nothing removed), reachable from the list's style menu */
    val LIST_STYLES = listOf(
        Mode("list", "معمولی", Icons.Filled.ViewAgenda), Mode("compact", "فشرده", Icons.Filled.ViewHeadline),
        Mode("cards", "کارتی", Icons.Filled.GridView), Mode("pager", "تک‌درس", Icons.Filled.Fullscreen),
        Mode("table", "جدولی", Icons.Filled.TableChart), Mode("vtimeline", "عمودی", Icons.Filled.Timeline),
        Mode("htimeline", "افقی", Icons.Filled.ViewTimeline))
    /** stored [planView] → the switcher's main mode */
    fun main(planView: String?): String = when (planView) { "day", "week", "month" -> planView; else -> "list" }
}

/** the ONE place the plan's minute sums are made; each mode shows these, so every mode agrees with the engine blocks */
object PlanTotals {
    fun dayMinutes(blocks: List<BlockEntity>): Int = blocks.sumOf { it.minutes }
    fun byDay(blocks: List<BlockEntity>): Map<Long, Int> = blocks.groupBy { it.epochDay }.mapValues { (_, v) -> dayMinutes(v) }
    fun rangeMinutes(blocks: List<BlockEntity>, from: Long, to: Long): Int = dayMinutes(blocks.filter { it.epochDay in from..to })
    fun saturdayOf(day: Long): Long = day - Fa.WEEK.indexOf(LocalDate.ofEpochDay(day).dayOfWeek)
    /** the sentences each mode prints (tests compare them with the engine's sums) */
    fun dayLine(blocks: List<BlockEntity>): String =
        "${Fa.digits(blocks.size)} جلسه، ${Fa.duration(dayMinutes(blocks))}"
    fun weekLine(weekBlocks: List<BlockEntity>): String = "این هفته ${Fa.duration(dayMinutes(weekBlocks))}"
    fun monthLine(monthBlocks: List<BlockEntity>): String = "این ماه ${Fa.duration(dayMinutes(monthBlocks))}"
    /** compact per-day sum for a narrow cell: «۵۷ د», «۲٫۵ س» (the engine minutes, rounded to a tenth of an hour) */
    fun cellMinutes(m: Int): String = when {
        m <= 0 -> ""
        m < 60 -> "${Fa.digits(m)} د"
        else -> { val t = Math.round(m / 6.0) / 10.0; Fa.digits(if (t == Math.floor(t)) "${t.toInt()}" else "%.1f".format(java.util.Locale.US, t)).replace('.', '٫') + " س" }
    }
}

/* ----------------------------------------------------------------------------------------------------- day */

/**
 * Hour track: the hour labels on the right (RTL start), each block a coloured tile whose height is its minutes, the
 * break between blocks left empty, the red «الان» line on today. A tap anywhere within 24dp of a block opens it, so
 * every block has a ≥ 48dp touch target even when it is short.
 */
@Composable
fun DayTimeline(vm: MainViewModel, blocks: List<BlockEntity>, minute: Int, isToday: Boolean, onLog: (BlockEntity) -> Unit) {
    DayTimelineContent(blocks, { blockName(vm, it) }, minute, isToday, onLog)
}

/** stateless (screenshots/tests) */
@Composable
fun DayTimelineContent(blocks: List<BlockEntity>, nameOf: (BlockEntity) -> String, minute: Int, isToday: Boolean, onLog: (BlockEntity) -> Unit) {
    val k = LocalK.current
    val sorted = remember(blocks) { blocks.sortedBy { it.start } }
    if (sorted.isEmpty()) return
    val startH = (sorted.first().start / 60).coerceIn(0, 23)
    val endH = ((sorted.maxOf { it.end } + 59) / 60).coerceIn(startH + 1, 24)
    // scale: the shortest block is ≥ 40dp tall when that keeps the day readable (1.6–3dp per minute)
    val minM = sorted.minOf { it.minutes }.coerceAtLeast(1)
    val perMin = (44f / minM).coerceIn(1.6f, 3f)
    val hourH = (60 * perMin).dp
    val totalH = hourH * (endH - startH)
    val density = LocalDensity.current
    val line = MaterialTheme.colorScheme.outlineVariant
    val scroll = rememberScrollState()
    Column(Modifier.fillMaxSize()) {
        DayHeader(sorted)
        Row(Modifier.fillMaxSize().verticalScroll(scroll).padding(start = 8.dp, end = 16.dp, top = 6.dp, bottom = 100.dp)) {
            // hour axis
            Box(Modifier.width(44.dp).height(totalH)) {
                for (h in startH..endH) Text(Fa.digits("%02d".format(h)) + ":" + Fa.digits("00"),
                    Modifier.offset(y = hourH * (h - startH) - 9.dp).fillMaxWidth(), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            }
            Box(Modifier.weight(1f).height(totalH)
                .pointerInput(sorted, perMin) {
                    detectTapGestures { p ->
                        val m = startH * 60 + p.y / with(density) { perMin.dp.toPx() }
                        val slack = 24f / perMin
                        sorted.filter { m >= it.start - slack && m <= it.end + slack }
                            .minByOrNull { kotlin.math.abs((it.start + it.end) / 2f - m) }?.let(onLog)
                    }
                }) {
                Canvas(Modifier.fillMaxSize()) {
                    for (h in startH..endH) {
                        val y = (h - startH) * 60 * perMin * density.density
                        drawLine(line, Offset(0f, y), Offset(size.width, y), 1.5f)
                        if (h < endH) drawLine(line.copy(alpha = 0.5f), Offset(0f, y + 30 * perMin * density.density), Offset(size.width, y + 30 * perMin * density.density), 1f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)))
                    }
                }
                sorted.forEach { b ->
                    val top = ((b.start - startH * 60) * perMin).dp
                    val h = (b.minutes * perMin).dp
                    TimelineTile(b, nameOf(b), Modifier.offset(y = top).fillMaxWidth().height(h).padding(vertical = 1.5.dp))
                }
                if (isToday && minute in startH * 60..endH * 60) {
                    val y = ((minute - startH * 60) * perMin).dp
                    Box(Modifier.offset(y = y - 1.dp).fillMaxWidth().height(2.5.dp).background(k.danger))
                    Box(Modifier.offset(y = y - 6.dp).size(12.dp).clip(CircleShape).background(k.danger))
                    Text("الان ${Fa.clockIso(minute)}", Modifier.offset(y = y + 3.dp).clip(RoundedCornerShape(8.dp)).background(k.danger.fill())
                        .padding(horizontal = 8.dp, vertical = 1.dp), color = Color.White, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
    LaunchedEffect(isToday) {
        if (isToday && minute > startH * 60) scroll.scrollTo(with(density) { (((minute - startH * 60 - 45).coerceAtLeast(0)) * perMin).dp.roundToPx() })
    }
}

@Composable
private fun DayHeader(blocks: List<BlockEntity>) {
    val planned = PlanTotals.dayMinutes(blocks)
    val done = blocks.sumOf { it.minutes * it.donePct / 100 }
    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        BigRing(if (planned == 0) 0f else done.toFloat() / planned, size = 40.dp, stroke = 5.dp)
        Spacer(Modifier.width(10.dp))
        AutoText(PlanTotals.dayLine(blocks), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, singleLine = true)
    }
}

@Composable
private fun TimelineTile(b: BlockEntity, name: String, modifier: Modifier) {
    // Expressive: کاشی تُنال با نوار و آیکون رنگ درس (هماهنگ‌شده)؛ رنگ درس دیگر زمینهٔ کاشی نیست.
    val c = ir.konkur.planner.ui.components.subjectInk(b.subjectId)
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(14.dp)
    BoxWithConstraints(modifier.semantics { contentDescription = "$name، ${Fa.range(b.start, b.end)}" }) {
        val tall = maxHeight >= 54.dp
        Row(Modifier.fillMaxSize().clip(shape)
            .background(cs.surfaceContainerHighest)
            .subjectStripe(c)
            .padding(start = 14.dp, end = 10.dp, top = if (tall) 8.dp else 2.dp, bottom = if (tall) 8.dp else 2.dp),
            verticalAlignment = if (tall) Alignment.Top else Alignment.CenterVertically) {
            Icon(ir.konkur.planner.ui.components.SubjectIcons.of(b.subjectId), null, Modifier.size(if (tall) 22.dp else 16.dp), tint = c)
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                AutoText(name, style = if (tall) MaterialTheme.typography.titleSmall else MaterialTheme.typography.labelMedium, color = cs.onSurface, singleLine = true)
                if (tall) AutoText("${Fa.range(b.start, b.end)}، ${Fa.duration(b.minutes)}", style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant, singleLine = true)
            }
            if (b.logged) { Spacer(Modifier.width(6.dp)); Box(Modifier.clip(CircleShape).background(cs.surface).padding(2.dp)) { StatusGlyph(b.status, if (tall) 20.dp else 14.dp) } }
        }
    }
}

/* ---------------------------------------------------------------------------------------------------- week */

/** 7 columns (Saturday on the right), blocks coloured by subject, each column's minutes on top; tap a day → its day */
@Composable
fun WeekModeView(vm: MainViewModel, anyDay: Long, onDay: (Long) -> Unit, onLog: (BlockEntity) -> Unit) {
    val sat0 = PlanTotals.saturdayOf(anyDay)
    var weekStart by remember(sat0) { mutableLongStateOf(sat0) }
    val blocks by vm.blocksRange(weekStart, weekStart + 6).collectAsStateWithLifecycle(emptyList())
    WeekModeContent(weekStart, blocks, vm.today(), vm.holidays().keys, onPrev = { weekStart -= 7 }, onNext = { weekStart += 7 }, onDay = onDay, onLog = onLog)
}

@Composable
fun WeekModeContent(weekStart: Long, blocks: List<BlockEntity>, today: Long, holidays: Set<Long>, onPrev: () -> Unit, onNext: () -> Unit,
                    onDay: (Long) -> Unit, onLog: (BlockEntity) -> Unit) {
    val k = LocalK.current
    val byDay = remember(blocks) { blocks.groupBy { it.epochDay } }
    val mins = remember(blocks) { PlanTotals.byDay(blocks) }
    val startH = (blocks.minOfOrNull { it.start } ?: 8 * 60) / 60
    val endH = (((blocks.maxOfOrNull { it.end } ?: 22 * 60) + 59) / 60).coerceIn(startH + 1, 24)
    val hourH = 44.dp
    Column(Modifier.fillMaxSize()) {
        PeriodBar("${Fa.date(weekStart, false)} تا ${Fa.date(weekStart + 6, false)}", PlanTotals.weekLine(blocks), onPrev, onNext)
        Row(Modifier.fillMaxWidth().padding(start = 36.dp, end = 10.dp)) {
            for (i in 0..6) {
                val d = weekStart + i
                val isT = d == today
                val red = d in holidays || Fa.WEEK[i] == java.time.DayOfWeek.FRIDAY
                Column(Modifier.weight(1f).heightIn(min = 56.dp).clip(RoundedCornerShape(12.dp))
                    .background(if (isT) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .clickable { onDay(d) }.padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    val fg = if (isT) MaterialTheme.colorScheme.onPrimary else if (red) k.danger else MaterialTheme.colorScheme.onSurface
                    Text(Fa.weekdayShort(Fa.WEEK[i]), style = MaterialTheme.typography.labelMedium, color = fg)
                    Text(Fa.digits(JalaliDate.ofEpochDay(d).day), style = MaterialTheme.typography.titleSmall, color = fg)
                    AutoText(PlanTotals.cellMinutes(mins[d] ?: 0), style = MaterialTheme.typography.labelSmall, singleLine = true, minScale = 0.7f,
                        color = if (isT) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Row(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 6.dp, bottom = 100.dp)) {
            Column(Modifier.width(36.dp)) {
                for (h in startH until endH) Box(Modifier.height(hourH)) {
                    Text(Fa.digits("%02d".format(h)), Modifier.fillMaxWidth(), style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
            }
            Row(Modifier.weight(1f).padding(end = 10.dp)) {
                for (i in 0..6) {
                    val d = weekStart + i
                    Box(Modifier.weight(1f).height(hourH * (endH - startH)).padding(horizontal = 1.5.dp).clip(RoundedCornerShape(10.dp))
                        .background(if (d == today) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer)) {
                        byDay[d].orEmpty().forEach { b ->
                            val c = ir.konkur.planner.ui.components.subjectInk(b.subjectId)
                            Box(Modifier.offset(y = hourH * ((b.start - startH * 60) / 60f)).fillMaxWidth().height(hourH * (b.minutes / 60f))
                                .padding(1.dp).clip(RoundedCornerShape(8.dp))
                                .background(c)
                                .clickable { onLog(b) }, contentAlignment = Alignment.Center) {
                                if (b.minutes >= 25) Icon(ir.konkur.planner.ui.components.SubjectIcons.of(b.subjectId), null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.surface)
                            }
                        }
                    }
                }
            }
        }
    }
}

/* --------------------------------------------------------------------------------------------------- month */

/** Jalali month: each day a cell tinted by its planned study minutes (darker = more), today ringed, tap → that day */
@Composable
fun MonthModeView(vm: MainViewModel, anyDay: Long, onDay: (Long) -> Unit) {
    val j0 = JalaliDate.ofEpochDay(anyDay)
    var ym by remember(j0.year, j0.month) { mutableStateOf(j0.year to j0.month) }
    val first = JalaliDate(ym.first, ym.second, 1).toEpochDay()
    val len = Jalali.monthLength(ym.first, ym.second)
    val blocks by vm.blocksRange(first, first + len - 1).collectAsStateWithLifecycle(emptyList())
    MonthModeContent(ym.first, ym.second, blocks, vm.today(), vm.holidays().keys,
        onPrev = { ym = shiftMonth(ym.first, ym.second, -1) }, onNext = { ym = shiftMonth(ym.first, ym.second, 1) }, onDay = onDay)
}

@Composable
fun MonthModeContent(y: Int, m: Int, blocks: List<BlockEntity>, today: Long, holidays: Set<Long>, onPrev: () -> Unit, onNext: () -> Unit, onDay: (Long) -> Unit) {
    val k = LocalK.current
    val first = JalaliDate(y, m, 1).toEpochDay()
    val len = Jalali.monthLength(y, m)
    val mins = remember(blocks) { PlanTotals.byDay(blocks) }
    val max = (mins.values.maxOrNull() ?: 1).coerceAtLeast(1)
    val offset = Fa.WEEK.indexOf(LocalDate.ofEpochDay(first).dayOfWeek)
    val empty = MaterialTheme.colorScheme.surfaceContainerHigh
    val hot = MaterialTheme.colorScheme.primary
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 100.dp)) {
        PeriodBar("${Fa.MONTHS[m - 1]} ${Fa.digits(y)}", PlanTotals.monthLine(blocks), onPrev, onNext)
        DepthCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp), padding = 12.dp) {
            Row(Modifier.fillMaxWidth()) {
                Fa.WEEK.forEach { Text(Fa.weekdayShort(it), Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium,
                    color = if (it == java.time.DayOfWeek.FRIDAY) k.danger else MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            Spacer(Modifier.height(6.dp))
            val cells = List(offset) { null } + (0 until len).map { first + it }
            cells.chunked(7).forEach { week ->
                Row(Modifier.fillMaxWidth()) {
                    for (i in 0 until 7) {
                        val d = week.getOrNull(i)
                        if (d == null) Spacer(Modifier.weight(1f).height(56.dp)) else {
                        val mm = mins[d] ?: 0
                        val t = if (mm <= 0) 0f else mm.toFloat() / max
                        val bg = if (mm <= 0) empty else HeatInk.cell(hot, t)
                        val fg = if (mm <= 0) (if (d in holidays) k.danger.inkOn(bg) else MaterialTheme.colorScheme.onSurface) else HeatInk.on(bg)
                        Column(Modifier.weight(1f).height(56.dp).padding(2.dp).clip(RoundedCornerShape(12.dp)).background(bg)
                            .let { if (d == today) it.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)) else it }
                            .clickable { onDay(d) }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text(Fa.digits(JalaliDate.ofEpochDay(d).day), style = MaterialTheme.typography.titleSmall, color = fg)
                            AutoText(PlanTotals.cellMinutes(mm), style = MaterialTheme.typography.labelSmall, color = fg, singleLine = true, minScale = 0.6f)
                            if (d in holidays) Box(Modifier.padding(top = 1.dp).size(6.dp).clip(CircleShape).background(k.danger.fill()))
                            if (d == today) Box(Modifier.padding(top = 1.dp).size(width = 14.dp, height = 3.dp).clip(RoundedCornerShape(2.dp)).background(fg))
                        }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            // legend: less → more
            Row(verticalAlignment = Alignment.CenterVertically) {
                AutoText("کمتر", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, singleLine = true)
                Spacer(Modifier.width(6.dp))
                listOf(0f, 0.2f, 0.4f, 0.6f, 0.8f, 1f).forEach { t ->
                    Box(Modifier.padding(horizontal = 2.dp).size(18.dp).clip(RoundedCornerShape(5.dp))
                        .background(if (t == 0f) empty else HeatInk.cell(hot, t)))
                }
                Spacer(Modifier.width(6.dp))
                AutoText("بیشتر", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, singleLine = true)
            }
        }
    }
}

@Composable
private fun PeriodBar(title: String, total: String, onPrev: () -> Unit, onNext: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onPrev, Modifier.size(48.dp)) { Icon(Icons.Filled.ChevronRight, "قبلی") }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            AutoText(total, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, singleLine = true)
        }
        IconButton(onNext, Modifier.size(48.dp)) { Icon(Icons.Filled.ChevronLeft, "بعدی") }
    }
}

/** v10: the text colour on a heat cell — white or near-black, whichever reads better (≥ 4.5:1, V10ContrastTest) */
object HeatInk {
    val DARK = Color(0xFF15131F)
    fun on(bg: Color): Color {
        val b = bg.toArgb() or (0xFF shl 24)
        return if (ir.konkur.planner.art.Col.contrast(0xFFFFFFFF.toInt(), b) >= ir.konkur.planner.art.Col.contrast(DARK.toArgb(), b)) Color.White else DARK
    }
    /** five heat steps; the mid-dark band where neither white nor ink reaches 4.5:1 is skipped (V10ContrastTest) */
    val LEVELS = floatArrayOf(0.15f, 0.35f, 0.5f, 0.85f, 1f)
    /** the heat colour of a share 0..1 of the month's busiest day (0 = no study), on accent [hot] */
    fun cell(hot: Color, share: Float): Color {
        val deep = Color(ir.konkur.planner.art.Col.fillForWhite(hot.toArgb(), 7.5))
        val t = LEVELS[(kotlin.math.ceil(share.coerceIn(0.0001f, 1f) * 5f).toInt() - 1).coerceIn(0, 4)]
        return lerp(lerp(hot, Color.White, 0.75f), deep, t)
    }
}

/** the mode switcher: four equal segments, ≥ 48dp tall, the selected one on the accent gradient */
@Composable
fun ModeSwitcher(selected: String, modifier: Modifier = Modifier, onSelect: (String) -> Unit) {
    val k = LocalK.current
    // Expressive: گروه دکمه‌های به‌هم‌چسبیده (فاصلهٔ ۲dp، انتخاب‌شده رنگ اصلی پر و کاملاً گرد)
    val cs = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        PlanModes.MAIN.forEachIndexed { idx, m ->
            val sel = m.id == selected
            val first = idx == 0; val last = idx == PlanModes.MAIN.lastIndex
            val inner = if (sel) 24.dp else 8.dp
            Row(Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(
                    topStart = if (first) 24.dp else inner, bottomStart = if (first) 24.dp else inner,
                    topEnd = if (last) 24.dp else inner, bottomEnd = if (last) 24.dp else inner))
                .background(if (sel) cs.primary else cs.surfaceContainerHighest)
                .clickable { onSelect(m.id) }.semantics { contentDescription = "نمای ${m.title}" },
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(m.icon, null, Modifier.size(18.dp), tint = if (sel) cs.onPrimary else cs.onSurfaceVariant)
                Spacer(Modifier.width(4.dp))
                AutoText(m.title, style = MaterialTheme.typography.labelLarge, singleLine = true, minScale = 0.7f,
                    color = if (sel) cs.onPrimary else cs.onSurface)
            }
        }
    }
}
