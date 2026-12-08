package ir.konkur.engine

import kotlinx.serialization.Serializable
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/* =====================================================================================================
 * v3 day tools: day start modes (از اول روز / از الان / any minute), layout modes (خودکار / دستی / منعطف),
 * «نجات روز», check-in questions, day summaries for morning/evening reminders.
 * ===================================================================================================== */

/** where the day's plan starts */
@Serializable
enum class DayStart(val fa: String) {
    /** «از اول روز»: plan the whole day from its first window (ignores the clock) */
    FROM_DAY_START("از اول روز"),
    /** «از الان»: start exactly at [DayRequest.nowMinute] */
    FROM_NOW("از الان"),
    /** start at a chosen minute of the day or night ([DayRequest.startAt], e.g. 16:27 = 987) */
    AT_TIME("از ساعت دلخواه")
}

@Serializable
enum class LayoutMode(val fa: String) {
    /** the engine picks start, order, lengths (full re-plan of the rest of the day; the rest flows into the next days) */
    AUTO("خودکار"),
    /** the student sets start, order and durations; the engine only fills the clock times */
    MANUAL("دستی"),
    /** keeps today's tasks and priorities, stretches/compresses blocks and breaks to the window, pushes only what cannot fit */
    FLEXIBLE("منعطف")
}

/** one row of a manual day: an existing block (by id) or a free subject block, with the student's own minutes */
@Serializable
data class ManualItem(
    val blockId: String? = null,
    val subjectId: String? = null,
    val minutes: Int? = null,
    /** break after this item (null = standard: 10 after short tasks, 15 otherwise, 0 between a test and its analysis) */
    val breakAfter: Int? = null,
    val title: String? = null
)

data class DayRequest(
    val day: Long,
    val start: DayStart = DayStart.FROM_NOW,
    /** current minute of the day (from the phone clock) */
    val nowMinute: Int = 0,
    /** for [DayStart.AT_TIME]: any minute 0..1439 */
    val startAt: Int? = null,
    /** last minute of study today (null = the day's own end) */
    val endAt: Int? = null,
    val mode: LayoutMode = LayoutMode.AUTO,
    /** for [LayoutMode.MANUAL] */
    val manual: List<ManualItem> = emptyList(),
    /** block ids of today already done (kept unchanged at their times) */
    val done: Set<String> = emptySet()
)

data class DayLayout(
    val day: Long,
    val mode: LayoutMode,
    val start: DayStart,
    /** exact first minute and last minute of today's (remaining) plan */
    val startMinute: Int,
    val endMinute: Int,
    /** today's blocks: done ones kept + the new layout, sorted */
    val blocks: List<PlannedBlock>,
    /** blocks that moved to later days (never deleted) */
    val pushed: List<PlannedBlock>,
    /** positive one-line Persian messages, no parentheses */
    val messages: List<String>,
    /** AUTO / rescue: the full new plan (store it); FLEXIBLE / MANUAL: null */
    val result: PlanResult?,
    /** input to re-plan the following days (pushed work becomes «جبرانی» there) */
    val nextInput: PlanInput,
    /** the override used for today (store it in the app's overrides so later re-plans keep it) */
    val todayOverride: DayOverride?
) {
    val plannedMinutes: Int get() = blocks.filter { !it.optional }.sumOf { it.minutes }
}

class DayPlanner(private val planner: Planner, private val data: StudyData) {

    private fun startOf(req: DayRequest): Int = when (req.start) {
        DayStart.FROM_DAY_START -> 0
        DayStart.FROM_NOW -> req.nowMinute
        DayStart.AT_TIME -> req.startAt ?: req.nowMinute
    }.coerceIn(0, 24 * 60 - 1)

    /** natural study windows of the day (no clock clipping) */
    private fun naturalWindows(day: Long, base: PlanInput): List<TimeRange> {
        val ov = base.overrides[day]
        val inp = base.copy(startDay = day, startMinute = 0, usedToday = 0, overrides = base.overrides + (day to (ov ?: DayOverride()).copy(endAt = null, windows = null)))
        // the day's own windows plus any custom windows the student set for this day
        return merge(planner.dayInfo(day, inp).windows + ov?.windows.orEmpty())
    }

    /**
     * Windows starting exactly at [s]: the natural windows clipped from [s]; when [s] falls in a gap or after the last
     * window (late night), a window opens at [s] (to the next window, or [endAt] / 2 hours later).
     */
    fun windowsFrom(day: Long, base: PlanInput, s: Int, endAt: Int?): List<TimeRange> {
        val nat = naturalWindows(day, base)
        val out = mutableListOf<TimeRange>()
        val inside = nat.firstOrNull { s >= it.start && s < it.end }
        if (inside == null && s > 0) {
            val next = nat.firstOrNull { it.start > s }
            val e = next?.start ?: (endAt ?: min(24 * 60 - 1, s + 120))
            if (e - s >= 10) out += TimeRange(s, e)
        }
        for (w in nat) if (w.end > s) out += TimeRange(max(w.start, s), w.end)
        val e = endAt
        val clipped = if (e != null) out.mapNotNull { if (it.start >= e) null else TimeRange(it.start, min(it.end, e)) } +
            (if (e > (out.maxOfOrNull { it.end } ?: s) && (out.maxOfOrNull { it.end } ?: s) < e) listOf(TimeRange(out.maxOfOrNull { it.end } ?: s, e)) else emptyList())
        else out
        return merge(clipped.filter { it.minutes >= 10 })
    }

    private fun merge(ws: List<TimeRange>): List<TimeRange> {
        val s = ws.sortedBy { it.start }
        val out = mutableListOf<TimeRange>()
        for (w in s) { val l = out.lastOrNull(); if (l != null && w.start <= l.end) out[out.lastIndex] = TimeRange(l.start, max(l.end, w.end)) else out += w }
        return out
    }

    /** lay out today: AUTO re-plans from the start minute, FLEXIBLE fits today's blocks, MANUAL fills the student's order */
    fun layout(base: PlanInput, current: PlanResult?, logs: List<StudyLog>, req: DayRequest): DayLayout = when (req.mode) {
        LayoutMode.AUTO -> auto(base, current, logs, req)
        LayoutMode.FLEXIBLE -> flexible(base, current, req)
        LayoutMode.MANUAL -> manual(base, current, req)
    }

    private fun auto(base: PlanInput, current: PlanResult?, logs: List<StudyLog>, req: DayRequest, extraBudgetCut: Int = 0, rescue: Boolean = false): DayLayout {
        val day = req.day
        val s = startOf(req)
        val doneBlocks = current?.day(day)?.filter { it.id in req.done }.orEmpty()
        val v4 = data.v4
        if (req.start == DayStart.FROM_DAY_START) {
            val r = planner.plan(base.copy(startDay = day, startMinute = 0, usedToday = 0, previous = current?.blocks ?: base.previous))
            val bs = r.day(day)
            return DayLayout(day, LayoutMode.AUTO, req.start, bs.minOfOrNull { it.start } ?: 0, bs.maxOfOrNull { it.end } ?: 0, bs, emptyList(),
                listOf(Tone.template(v4.templates, 1)), r, base.copy(startDay = day + 1, startMinute = 0, usedToday = 0, previous = r.blocks), base.overrides[day])
        }
        val ws = windowsFrom(day, base, s, req.endAt)
        val old = base.overrides[day] ?: DayOverride()
        val used = Replanner.minutesToday(logs, day)
        val info0 = planner.dayInfo(day, base.copy(startDay = day, startMinute = 0, usedToday = 0))
        // the budget left for today; a late-night start keeps the remaining budget but the window decides
        val left = max(0, (old.totalMinutes ?: info0.budget) - used - extraBudgetCut)
        val floor = if (rescue) min(left, v4.minimumViableDay) else 0
        val ov = old.copy(windows = ws, totalMinutes = max(floor, left) + used, endAt = req.endAt ?: old.endAt)
        val input = Replanner.replanInput(base.copy(overrides = base.overrides + (day to ov)), day, s, logs, current?.blocks ?: base.previous)
        val r = planner.plan(input)
        val newToday = r.day(day)
        val oldToday = current?.day(day)?.filter { it.id !in req.done && it.end > s }.orEmpty()
        val newIds = newToday.flatMap { b -> b.portions.map { it.itemId } }.toSet()
        val pushed = oldToday.filter { b -> b.portions.none { it.itemId in newIds } && !b.optional }
        val bs = (doneBlocks + newToday.filter { nb -> doneBlocks.none { it.start < nb.end && nb.start < it.end } }).sortedBy { it.start }
        val msgs = mutableListOf<String>()
        msgs += if (rescue) "یک ساعت فقط یک ساعت است؛ روز هنوز مال توست." else Tone.template(v4.templates, 1)
        if (pushed.isNotEmpty()) msgs += "${Fa.digits(pushed.size)} کار سبک‌تر به روزهای بعد رفت؛ هیچ کاری گم نمی‌شود."
        bs.lastOrNull()?.let { msgs += "پایان امروز ساعت ${Fa.clock(it.end)}" }
        return DayLayout(day, LayoutMode.AUTO, req.start, bs.firstOrNull { it.end > s }?.start ?: s, bs.maxOfOrNull { it.end } ?: s, bs, pushed,
            msgs.map { Tone.clean(it) }, r, input.copy(startDay = day + 1, startMinute = 0, usedToday = 0, previous = r.blocks), ov)
    }

    /**
     * «نجات روز»: [lostMinutes] from now are gone (or the student starts late). The rest of the day is re-packed from
     * now + lost, keeping the most valuable work (due reviews, تکلیف شب, تشریحی, priority lessons, tests) and pushing the rest
     * to the next days. The day's floor (45 minutes) counts as a successful day.
     */
    fun rescue(base: PlanInput, current: PlanResult?, logs: List<StudyLog>, day: Long, nowMinute: Int, lostMinutes: Int = 60, endAt: Int? = null): DayLayout {
        val s = (nowMinute + lostMinutes).coerceAtMost(24 * 60 - 1)
        val l = auto(base, current, logs, DayRequest(day, DayStart.AT_TIME, nowMinute, startAt = s, endAt = endAt), extraBudgetCut = lostMinutes, rescue = true)
        val kept = l.blocks.filter { !it.optional && it.end > s }
        val msgs = mutableListOf("یک ساعت فقط یک ساعت است؛ روز هنوز مال توست.")
        if (kept.isNotEmpty()) msgs += "${Fa.digits(kept.size)} کار مهم امروز سر جایش ماند."
        if (l.pushed.isNotEmpty()) msgs += "${Fa.digits(l.pushed.size)} کار رفت به روزهای بعد."
        msgs += "کف امروز ${Fa.digits(data.v4.minimumViableDay)} دقیقه است؛ همین کافی است."
        return l.copy(messages = msgs.map { Tone.clean(it) })
    }

    /* ---------------- منعطف ---------------- */

    private fun value(b: PlannedBlock, data: StudyData): Double {
        val k = b.kind
        val base = when {
            k == TaskKind.REVIEW || b.portions.any { it.reviewInterval != null } -> 100.0
            k == TaskKind.HOMEWORK -> 95.0
            k == TaskKind.ANALYSIS -> 92.0
            k == TaskKind.TASHRIHI -> 90.0
            k == TaskKind.MOCK_EXAM -> 89.0
            b.portions.any { it.session == "tests_prev" } -> 85.0
            k == TaskKind.READ_TEXTBOOK || k == TaskKind.VIDEO || k == TaskKind.PREREQ -> 80.0
            k.isTest -> 75.0
            else -> 50.0
        }
        val y = data.v4.yieldOrder.indexOf(b.subjectId ?: "").let { if (it < 0) 0.0 else (10 - it).coerceAtLeast(0) * 0.5 }
        return base + y
    }

    private fun scale(b: PlannedBlock, f: Double): PlannedBlock {
        if (f == 1.0) return b
        // v9 engine5 (minute-exact, V3Test.flexibleAndManual: a 50′ order became 51′): the scaled block has exactly
        // round(total × f) minutes — each portion gets its floor share and the leftover minutes go to the largest remainders
        val total = b.portions.sumOf { it.minutes }
        val want = max(b.portions.size, (total * f).roundToInt())
        val raw = b.portions.map { it.minutes * f }
        val base = raw.map { max(1, kotlin.math.floor(it).toInt()) }.toMutableList()
        var left = want - base.sum()
        val order = raw.indices.sortedByDescending { raw[it] - kotlin.math.floor(raw[it]) }
        var i = 0
        while (left > 0 && order.isNotEmpty()) { base[order[i % order.size]]++; left--; i++ }
        i = 0
        while (left < 0 && base.any { it > 1 }) { val j = order[order.size - 1 - (i % order.size)]; if (base[j] > 1) { base[j]--; left++ }; i++ }
        val ps = b.portions.mapIndexed { k, it -> it.copy(minutes = base[k]) }
        return b.copy(portions = ps, end = b.start + ps.sumOf { it.minutes })
    }

    private fun minLen(b: PlannedBlock) = if (b.kind.isShortKind || b.kind == TaskKind.ANALYSIS) max(10, (b.minutes * 0.8).roundToInt()) else max(40, (b.minutes * 0.85).roundToInt())

    private fun flexible(base: PlanInput, current: PlanResult?, req: DayRequest): DayLayout {
        val day = req.day
        val s = startOf(req)
        val today = current?.day(day).orEmpty()
        val done = today.filter { it.id in req.done }
        val todo = today.filter { it.id !in req.done && !it.optional }.sortedBy { it.start }
        val ws = windowsFrom(day, base, s, req.endAt).map { w -> done.fold(listOf(w)) { acc, d -> planner.subtract(acc, TimeRange(d.start, d.end)) } }.flatten().filter { it.minutes >= 10 }
        val wall = ws.sumOf { it.minutes }
        fun brk(a: PlannedBlock, b: PlannedBlock?, tight: Boolean): Int = when {
            b == null -> 0
            b.kind == TaskKind.ANALYSIS && a.portions.any { it.kind.isTest } -> 0
            tight -> 10
            a.longBreak -> 20
            a.kind.isShortKind -> 10
            else -> max(10, a.breakAfter.takeIf { it in 10..30 } ?: 15)
        }
        fun need(list: List<PlannedBlock>, tight: Boolean) = list.sumOf { it.minutes } + list.zipWithNext().sumOf { (a, b) -> brk(a, b, tight) } + 0
        var keep = todo.toMutableList()
        val pushed = mutableListOf<PlannedBlock>()
        var tight = need(keep, false) > wall
        var f = 1.0
        if (tight && need(keep, true) > wall) {
            // compress up to 15% (main ≥ 40, short ≥ 10), then push the least valuable
            val minTotal = keep.sumOf { minLen(it) } + keep.zipWithNext().sumOf { (a, b) -> brk(a, b, true) }
            if (minTotal <= wall) f = ((wall - keep.zipWithNext().sumOf { (a, b) -> brk(a, b, true) }).toDouble() / keep.sumOf { it.minutes }).coerceIn(0.85, 1.0)
            else {
                f = 0.85
                while (keep.isNotEmpty() && keep.sumOf { minLen(it) } + keep.zipWithNext().sumOf { (a, b) -> brk(a, b, true) } > wall) {
                    val worst = keep.minByOrNull { value(it, data) }!!
                    keep.remove(worst); pushed += worst
                    // an analysis without its test block goes with it
                    val testIds = worst.portions.filter { it.kind.isTest }.map { it.itemId }.toSet()
                    keep.filter { it.kind == TaskKind.ANALYSIS && it.portions.any { p -> p.analysisOf in testIds } }
                        .forEach { keep.remove(it); pushed += it }
                }
            }
        } else if (!tight && wall > need(keep, false) + 30 && keep.isNotEmpty()) {
            // extra room: stretch up to 15% (main ≤ 90, short ≤ 30)
            f = ((wall - 30 - keep.zipWithNext().sumOf { (a, b) -> brk(a, b, false) }).toDouble() / keep.sumOf { it.minutes }).coerceIn(1.0, 1.15)
        }
        // lay sequentially into the windows
        val out = mutableListOf<PlannedBlock>()
        var wi = 0; var t = ws.firstOrNull()?.start ?: s
        for ((i, b0) in keep.withIndex()) {
            val cap = if (b0.kind.isShortKind || b0.kind == TaskKind.ANALYSIS) 30 else 90
            val target = (b0.minutes * f).roundToInt().let { if (f > 1) min(it, max(cap, b0.minutes)) else max(it, minLen(b0).coerceAtMost(b0.minutes)) }
            val b = scale(b0, target.toDouble() / b0.minutes)
            var placed = false
            while (wi < ws.size) {
                val w = ws[wi]
                val st = max(t, w.start)
                if (st + b.minutes <= w.end) {
                    val nb = b.copy(start = st, end = st + b.minutes, id = "$day-$st", note = b.note ?: if (f < 0.95) "نسخهٔ فشرده" else null)
                    out += nb
                    t = st + b.minutes + brk(b0, keep.getOrNull(i + 1), tight)
                    placed = true; break
                }
                wi++; t = ws.getOrNull(wi)?.start ?: t
            }
            if (!placed) pushed += b0
        }
        val fixed = out.mapIndexed { i, b ->
            val n = out.getOrNull(i + 1)
            val gap = if (n != null && ws.any { b.end >= it.start && n.start <= it.end }) n.start - b.end else 0
            Presenter.decorate(b.copy(breakAfter = if (gap in 1..30) gap else 0, longBreak = gap in 20..30), data)
        }
        val bs = (done + fixed).sortedBy { it.start }
        val msgs = mutableListOf<String>()
        msgs += when {
            f < 0.99 -> "نسخهٔ کوتاه کارها آماده است؛ اولویت‌ها سر جایشان ماند."
            f > 1.01 -> "وقت بیشتری داری؛ جلسه‌ها کمی بلندتر شد."
            else -> "از همین الان شروع کنیم؛ برنامه تازه شد."
        }
        if (pushed.isNotEmpty()) msgs += "${Fa.digits(pushed.size)} کار رفت به روزهای بعد؛ هیچ کاری گم نمی‌شود."
        bs.lastOrNull()?.let { msgs += "پایان امروز ساعت ${Fa.clock(it.end)}" }
        val prev = (current?.blocks.orEmpty().filter { it.epochDay != day } + bs)
        return DayLayout(day, LayoutMode.FLEXIBLE, req.start, fixed.firstOrNull()?.start ?: s, bs.maxOfOrNull { it.end } ?: s, bs, pushed,
            msgs.map { Tone.clean(it) }, null, base.copy(startDay = day + 1, startMinute = 0, usedToday = 0, previous = prev), base.overrides[day])
    }

    /* ---------------- دستی ---------------- */

    private fun manual(base: PlanInput, current: PlanResult?, req: DayRequest): DayLayout {
        val day = req.day
        val s = startOf(req)
        val today = current?.day(day).orEmpty()
        val done = today.filter { it.id in req.done }
        val byId = today.associateBy { it.id }
        val out = mutableListOf<PlannedBlock>()
        val pushed = mutableListOf<PlannedBlock>()
        var t = s
        val end = req.endAt ?: (24 * 60 - 1)
        val used = HashSet<String>()
        for ((i, it) in req.manual.withIndex()) {
            val src = it.blockId?.let { id -> byId[id] }
            val b0 = src ?: run {
                val sid = it.subjectId ?: return@run null
                val m = it.minutes ?: 45
                val title = it.title ?: "مطالعهٔ ${Presenter.subjectShort(sid, data)}"
                PlannedBlock(day, 0, m, sid, title, listOf(Portion("man:$sid:$day:$i", TaskKind.READ_HELPER, sid, title, "مطالعهٔ آزاد به انتخاب خودت", m, 0.0)),
                    0, current?.day(day)?.firstOrNull()?.phaseId ?: "", 1)
            } ?: continue
            src?.let { s2 -> used += s2.id }
            val m = (it.minutes ?: b0.minutes).coerceIn(5, 240)
            val b = scale(b0.copy(start = 0, end = b0.minutes), m.toDouble() / b0.minutes.coerceAtLeast(1))
            val st = t
            if (st + b.minutes > end) { pushed += b0; continue }
            out += b.copy(start = st, end = st + b.minutes, id = "$day-$st")
            val nextIsAnalysis = req.manual.getOrNull(i + 1)?.blockId?.let { byId[it]?.kind } == TaskKind.ANALYSIS && b.portions.any { p -> p.kind.isTest }
            t = st + b.minutes + (it.breakAfter ?: if (nextIsAnalysis) 0 else if (b.kind.isShortKind) 10 else 15)
        }
        // blocks of today the student left out go to the next days
        pushed += today.filter { it.id !in used && it.id !in req.done && !it.optional }
        val fixed = out.mapIndexed { i, b ->
            val n = out.getOrNull(i + 1)
            Presenter.decorate(b.copy(breakAfter = n?.let { (it.start - b.end).coerceIn(0, 30) } ?: 0), data)
        }
        val bs = (done + fixed).sortedBy { it.start }
        val msgs = mutableListOf("برنامه با تو تنظیم شد، نه تو با برنامه.")
        if (pushed.isNotEmpty()) msgs += "${Fa.digits(pushed.size)} کار رفت به روزهای بعد."
        bs.lastOrNull()?.let { msgs += "پایان امروز ساعت ${Fa.clock(it.end)}" }
        val prev = (current?.blocks.orEmpty().filter { it.epochDay != day } + bs)
        return DayLayout(day, LayoutMode.MANUAL, req.start, fixed.firstOrNull()?.start ?: s, bs.maxOfOrNull { it.end } ?: s, bs, pushed,
            msgs.map { Tone.clean(it) }, null, base.copy(startDay = day + 1, startMinute = 0, usedToday = 0, previous = prev), base.overrides[day])
    }
}

/* ---------------- check-in ---------------- */

data class CheckInQuestion(val id: String, val text: String, val choices: List<String>, val defaultIndex: Int)

/**
 * Optional one-tap questions for a day (evening before / morning). Unanswered = defaults (no change).
 * Answers become a [DayOverride] for that day.
 */
object CheckIn {
    fun questionsFor(planner: Planner, day: Long, input: PlanInput, label: String = "فردا"): List<CheckInQuestion> {
        val out = mutableListOf<CheckInQuestion>()
        val type = planner.dayTypeFor(day, input)
        val p = input.profile
        val schoolExpected = type == DayType.SCHOOL || type == DayType.TRAVEL_TO_SCHOOL || type == DayType.SCHOOL_THEN_HOME || type == DayType.BUSY
        if (p.sarbazActive || p.role == Role.STUDENT) out += CheckInQuestion("school", "$label مدرسه داری؟", listOf("بله", "نه"), if (schoolExpected) 0 else 1)
        out += CheckInQuestion("hours", "$label چقدر وقت داری؟", listOf(BudgetLevel.FLOOR.fa, BudgetLevel.TARGET.fa, BudgetLevel.CEILING.fa), 1)
        return out
    }

    /** answers: question id -> choice index */
    fun apply(planner: Planner, day: Long, input: PlanInput, answers: Map<String, Int>): Map<Long, DayOverride> {
        val old = input.overrides[day] ?: DayOverride()
        var ov = old
        val qs = questionsFor(planner, day, input).associateBy { it.id }
        answers["school"]?.let { a ->
            val q = qs["school"]
            if (q != null && a != q.defaultIndex) ov = ov.copy(school = a == 0, dayOff = if (a == 1) true else null)
        }
        answers["hours"]?.let { a -> ov = ov.copy(budgetLevel = BudgetLevel.entries.getOrNull(a) ?: BudgetLevel.TARGET) }
        return if (ov == old) input.overrides else input.overrides + (day to ov)
    }
}

/* ---------------- summaries ---------------- */

data class DayTotals(
    val epochDay: Long,
    val type: DayType,
    val studyMinutes: Int,
    val tests: Int,
    val pages: Int,
    val subjects: List<String>,
    val firstStart: Int?,
    val lastEnd: Int?
)

object DaySummary {
    fun totals(planner: Planner, result: PlanResult, input: PlanInput, day: Long): DayTotals {
        val bs = result.day(day).filter { !it.optional }
        val subs = bs.mapNotNull { it.subjectId }.filter { it != "all" }.distinct()
        return DayTotals(day, planner.dayTypeFor(day, input), bs.sumOf { it.minutes }, bs.flatMap { it.portions }.filter { it.kind.isTest }.sumOf { it.tests ?: 0 },
            bs.flatMap { it.portions }.sumOf { it.pages.size }, subs, bs.minOfOrNull { it.start }, bs.maxOfOrNull { it.end })
    }

    private fun hours(m: Int): String {
        val h = m / 60; val r = m % 60
        return when { h == 0 -> "${Fa.digits(r)} دقیقه"; r == 0 -> "${Fa.digits(h)} ساعت"; else -> "${Fa.digits(h)} ساعت و ${Fa.digits(r)} دقیقه" }
    }

    /**
     * Two short lines, no parentheses, e.g.
     * «فردا روز مدرسه · ۴ ساعت و ۳۰ دقیقه»
     * «اقتصاد، عربی، تاریخ و تشریحی · ۳۵ تست»
     */
    fun text(planner: Planner, result: PlanResult, input: PlanInput, day: Long, label: String = "فردا", data: StudyData? = null): String {
        val t = totals(planner, result, input, day)
        if (t.studyMinutes == 0) return "$label ${t.type.fa} · استراحت"
        val names = t.subjects.map { Presenter.subjectShort(it, data) }.filter { it.isNotBlank() }.distinct()
        val tash = result.day(day).any { it.kind == TaskKind.TASHRIHI }
        val list = (names.take(4) + if (tash && names.size <= 4) listOf("تشریحی") else emptyList()).distinct()
        val subj = when (list.size) { 0 -> "مرور"; 1 -> list[0]; else -> list.dropLast(1).joinToString("، ") + " و " + list.last() }
        val l1 = "$label ${t.type.fa} · ${hours(t.studyMinutes)}"
        val l2 = subj + if (t.tests > 0) " · ${Fa.digits(t.tests)} تست" else ""
        return Tone.clean(Tone.shorten(l1, 45)) + "\n" + Tone.clean(Tone.shorten(l2, 45))
    }

    fun tomorrow(planner: Planner, result: PlanResult, input: PlanInput, today: Long, data: StudyData? = null) = text(planner, result, input, today + 1, "فردا", data)
    fun today(planner: Planner, result: PlanResult, input: PlanInput, today: Long, data: StudyData? = null) = text(planner, result, input, today, "امروز", data)
}
