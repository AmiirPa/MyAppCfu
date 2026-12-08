package ir.konkur.engine

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/* =====================================================================================================================
 * v5 day-level APIs: importance, overrun / unfinished / pause reflow, time progress, test detail, personal pace.
 * All pure functions on today's blocks (fast: no full re-plan; see PlanSession for the cached session).
 * ===================================================================================================================*/

/** v5: lesson importance 1–3 from Konkur yield (est. questions, konkur weight) or نهایی weight */
object Importance {
    fun ofLesson(b: Book, l: Lesson): Int {
        val q = l.estKonkurQuestions
        val w = l.konkurWeight
        return when {
            !b.inKonkur -> if (b.isFinalExam) 2 else 1
            (q != null && q >= 1.0) || w >= 5 -> 3
            (q != null && q >= 0.6) || w >= 3 -> 2
            else -> 1
        }
    }

    fun of(p: Portion, data: StudyData?): Int {
        val b = p.bookId?.let { data?.bookById?.get(it) } ?: return 0
        val ns = p.lessons.ifEmpty { listOfNotNull(p.lessonN) }
        return ns.mapNotNull { n -> b.lessons.firstOrNull { it.n == n }?.let { ofLesson(b, it) } }.maxOrNull() ?: 0
    }
}

/** a piece of work moved by a reflow */
data class MovedItem(
    val blockId: String,
    val title: String,
    val minutes: Int,
    /** epoch day it goes to (today = later today) */
    val toDay: Long,
    /** new start minute when it stays today, null when it goes to another day (the next re-plan places it) */
    val toStart: Int? = null,
    /** the portions moved (remainder of a lesson when unfinished) */
    val portions: List<Portion> = emptyList()
)

data class DayReflow(
    /** today's blocks after the change (done and current blocks kept) */
    val blocks: List<PlannedBlock>,
    /** blocks/portions moved to later today or to later days */
    val moved: List<MovedItem>,
    /** optional/MICRO blocks dropped to make room (never counted as missed) */
    val dropped: List<PlannedBlock>,
    /** short positive Persian lines (never «روز خراب شد») */
    val messages: List<String>,
    /** progress to store for markUnfinished (null otherwise) */
    val progress: Map<String, ItemProgress>? = null,
    /** pause state to keep (pausePlan) */
    val pause: PauseState? = null
) {
    /** one-line summary for a snackbar / notification */
    val summary: String get() = messages.firstOrNull() ?: "برنامهٔ امروز مرتب شد"
}

/** a running pause (store it in the app; resumePlan needs it) */
data class PauseState(val day: Long, val from: Int, val plannedMinutes: Int, val count: Int = 1)

/** pause record for BacklogMonitor */
data class PauseLog(val day: Long, val minutes: Int)

object DayFlow {
    const val MIN_BREAK = 5
    const val STD_BREAK = 10

    private fun keepsPlace(b: PlannedBlock) = b.kind == TaskKind.HOMEWORK

    /** value of a block for «what moves first» (lower moves first) */
    private fun value(b: PlannedBlock): Double = when {
        b.optional || b.kind == TaskKind.MICRO -> 0.0
        b.kind == TaskKind.DRILL -> 1.0
        b.kind == TaskKind.ERROR_NOTEBOOK -> 1.5
        b.kind == TaskKind.TASHRIHI -> 2.0
        b.kind.isReview -> 4.0
        b.kind == TaskKind.ANALYSIS -> 4.5
        b.kind == TaskKind.HOMEWORK -> 5.0
        else -> 3.0 + b.importance * 0.3
    }

    /**
     * Re-lays the blocks that start at/after [from] inside [windows] (sorted, gaps = breaks ≥ [MIN_BREAK]).
     * Blocks that do not fit move out (lowest value first); MICRO/optional blocks are dropped before any study block moves.
     */
    private fun relay(fixed: List<PlannedBlock>, rest: List<PlannedBlock>, from: Int, windows: List<TimeRange>, day: Long,
                      nextDayOf: (PlannedBlock) -> Long): DayReflow {
        val ws = windows.filter { it.end > from }.map { TimeRange(max(it.start, from), it.end) }.filter { it.minutes >= 5 }
        val queue = rest.filter { !it.optional && it.kind != TaskKind.MICRO }.toMutableList()
        val dropped = rest.filter { it.optional || it.kind == TaskKind.MICRO }.toMutableList()
        val moved = mutableListOf<MovedItem>()
        fun fits(list: List<PlannedBlock>): List<PlannedBlock>? {
            val out = mutableListOf<PlannedBlock>()
            var wi = 0
            var t = ws.firstOrNull()?.start ?: return if (list.isEmpty()) emptyList() else null
            for ((i, b) in list.withIndex()) {
                val brk = if (i == 0) 0 else max(MIN_BREAK, min(list[i - 1].breakAfter.takeIf { it > 0 } ?: STD_BREAK, 15))
                // v6: a block keeps its own start when there is room (later blocks shift, they are not packed together)
                var s = max(t + brk, if (b.start >= from) b.start else t + brk)
                while (wi < ws.size && s + b.minutes > ws[wi].end) { wi++; if (wi < ws.size) s = max(ws[wi].start, t) }
                if (wi >= ws.size) return null
                s = max(s, ws[wi].start)
                out += b.copy(start = s, end = s + b.minutes)
                t = s + b.minutes
            }
            return out
        }
        var placed = fits(queue)
        while (placed == null && queue.isNotEmpty()) {
            // move the lowest-value block that is not the evening homework; homework moves last
            val victim = queue.filter { !keepsPlace(it) }.minByOrNull { value(it) } ?: queue.minBy { value(it) }
            queue.remove(victim)
            moved += MovedItem(victim.id, victim.shortTitle.ifBlank { victim.title }, victim.minutes, nextDayOf(victim), null, victim.portions)
            placed = fits(queue)
        }
        val all = (fixed + (placed ?: emptyList())).sortedBy { it.start }
        val fin = all.mapIndexed { i, b ->
            val n = all.getOrNull(i + 1)
            val gap = if (n != null) n.start - b.end else 0
            b.copy(breakAfter = if (gap in 1..30) gap else 0, longBreak = gap in 20..30)
        }
        // blocks that stayed today but moved in time
        val shifted = (placed ?: emptyList()).mapNotNull { nb -> rest.firstOrNull { it.id == nb.id }?.takeIf { it.start != nb.start }?.let {
            MovedItem(nb.id, nb.shortTitle.ifBlank { nb.title }, nb.minutes, day, nb.start) } }
        return DayReflow(fin, shifted + moved, dropped, emptyList())
    }

    /** the next day with room in the week (Friday catch-up first if it is within 6 days), else tomorrow */
    fun catchUpDay(planner: Planner, input: PlanInput, today: Long, current: PlanResult?): Long {
        val fri = (1..6).map { today + it }.firstOrNull { planner.dayTypeFor(it, input) == DayType.HOME_REVIEW }
        fun room(d: Long): Int {
            val bud = planner.dayInfo(d, input).budget
            val used = current?.day(d)?.filter { !it.optional }?.sumOf { it.minutes } ?: 0
            return bud - used
        }
        return listOfNotNull(fri).firstOrNull { room(it) >= 0 } ?: (1..6).map { today + it }.firstOrNull { room(it) >= 20 } ?: (today + 1)
    }

    private fun dayName(today: Long, d: Long): String = when (d - today) { 0L -> "امروز"; 1L -> "فردا"; else -> Fa.weekday(java.time.LocalDate.ofEpochDay(d).dayOfWeek) }

    private fun messages(r: DayReflow, today: Long, lead: String): List<String> {
        val out = mutableListOf(lead)
        val later = r.moved.filter { it.toDay != today }
        val laterToday = r.moved.filter { it.toDay == today }
        if (laterToday.isNotEmpty()) out += "بقیهٔ امروز ${Fa.digits(laterToday.first().let { it.toStart?.let { s -> Fa.clock(s) } ?: "" })} ادامه دارد".replace("  ", " ")
        if (later.isNotEmpty()) {
            val byDay = later.groupBy { it.toDay }
            out += byDay.entries.joinToString("؛ ") { (d, items) -> "${items.joinToString("، ") { it.title }} رفت ${dayName(today, d)}" }
        }
        if (r.dropped.isNotEmpty() && later.isEmpty()) out += "کارهای اختیاری امروز کنار رفت؛ درس‌های اصلی سر جایش است"
        return out.map { Tone.shorten(Fa.digits(it), 60) }.filter { Tone.isEncouraging(it) }.distinct().take(3)
    }

    /**
     * «هنوز تموم نکردم، ادامه»: the block [blockId] runs [minutes] longer. Later blocks shift (breaks ≥ 5′),
     * optional/MICRO go first, then the least valuable blocks move to the catch-up day.
     */
    fun extendBlock(planner: Planner, input: PlanInput, today: Long, blocks: List<PlannedBlock>, blockId: String, minutes: Int,
                    current: PlanResult? = null, windowsOverride: List<TimeRange>? = null): DayReflow {
        val day = blocks.filter { it.epochDay == today }.sortedBy { it.start }
        val i = day.indexOfFirst { it.id == blockId }
        if (i < 0 || minutes <= 0) return DayReflow(day, emptyList(), emptyList(), listOf("برنامهٔ امروز سر جایش است"))
        val b = day[i]
        val ext = b.copy(end = b.end + minutes)
        val fixed = day.take(i) + ext
        val rest = day.drop(i + 1)
        val windows = windowsOverride ?: windowsFor(planner, input, today, day)
        val catch = catchUpDay(planner, input, today, current)
        val r = relay(fixed, rest, ext.end, windows, today) { catch }
        return r.copy(messages = messages(r, today, "${Fa.digits(minutes)} دقیقه بیشتر برای ${b.shortTitle.ifBlank { b.title }}؛ بقیه مرتب شد"))
    }

    /** study windows of the day (the planner's windows, widened to hold the already planned blocks) */
    fun windowsFor(planner: Planner, input: PlanInput, today: Long, day: List<PlannedBlock>): List<TimeRange> {
        val w = planner.dayInfo(today, input.copy(startDay = today, startMinute = 0, usedToday = 0)).windows.ifEmpty { planner.routine(today, input).studyWindows }
        val lo = day.minOfOrNull { it.start } ?: 0
        val hi = day.maxOfOrNull { it.end } ?: 0
        return (w + listOfNotNull(if (day.isNotEmpty()) TimeRange(lo, hi) else null)).sortedBy { it.start }.fold(mutableListOf<TimeRange>()) { acc, r ->
            val l = acc.lastOrNull(); if (l != null && r.start <= l.end) acc[acc.lastIndex] = TimeRange(l.start, max(l.end, r.end)) else acc += r; acc }
    }

    /**
     * The block [blockId] ended with [doneFraction] (0..1) of its work done. The rest of that lesson becomes a
     * remainder that goes to the next suitable slot: later today if a same-subject or free slot exists after
     * shrinking optional work, else the catch-up day. Progress is updated with the done share.
     */
    fun markUnfinished(planner: Planner, input: PlanInput, today: Long, nowMinute: Int, blocks: List<PlannedBlock>, blockId: String,
                       doneFraction: Double, progress: Map<String, ItemProgress>, testResults: Map<String, TestResult> = emptyMap(),
                       current: PlanResult? = null): DayReflow {
        val day = blocks.filter { it.epochDay == today }.sortedBy { it.start }
        val b = day.firstOrNull { it.id == blockId } ?: return DayReflow(day, emptyList(), emptyList(), listOf("برنامهٔ امروز سر جایش است"))
        val f = doneFraction.coerceIn(0.0, 1.0)
        var prog = progress
        for (p in b.portions) prog = Replanner.apply(prog, testResults, p, if (f >= 0.999) TaskStatus.DONE else TaskStatus.PARTIAL, today, percent = (f * 100).roundToInt()).progress
        val remMin = ((1 - f) * b.minutes).roundToInt()
        val endAt = max(nowMinute, b.start + (f * b.minutes).roundToInt())
        val cut = b.copy(end = min(b.end, max(b.start + 5, endAt)))
        val rest = day.filter { it.start >= b.end || (it.start > b.start && it.id != b.id) }
        val fixed = day.filter { it.end <= b.start && it.id != b.id } + cut
        val windows = windowsFor(planner, input, today, day)
        val catch = catchUpDay(planner, input, today, current)
        // the remainder joins today's queue only when there is clear room (≥ remainder + break after the other blocks)
        // v8 (audit critical 2): the remainder carries only the part not done (fraction, pages, tests, video minutes);
        // before, it kept the whole portion, so progress was counted twice and the pages after the stop were never planned
        val remainder = if (remMin >= 10) b.copy(id = "${b.id}-r", start = 0, end = remMin, split = emptyList(),
            portions = b.portions.map { PortionSplit.split(it, f).second }) else null
        val restQ = rest + listOfNotNull(remainder)
        val r = relay(fixed, restQ, max(cut.end, nowMinute), windows, today) { catch }
        val lead = if (remainder == null) "آفرین؛ این جلسه تقریباً کامل شد" else if (r.moved.any { it.blockId == remainder.id && it.toDay != today })
            "${Fa.digits((f * 100).roundToInt())}٪ انجام شد؛ ادامه‌اش رفت ${dayName(today, catch)}" else "${Fa.digits((f * 100).roundToInt())}٪ انجام شد؛ ادامه‌اش امروز جا شد"
        return r.copy(messages = messages(r, today, lead), progress = prog)
    }

    /**
     * Pause the plan from [from] for [minutes] (15 / 30 / 60 / 120 / custom). Everything after [from] shifts by the pause;
     * what no longer fits today moves to later today first, then to the catch-up day (Friday) — respecting the day caps.
     */
    fun pausePlan(planner: Planner, input: PlanInput, today: Long, blocks: List<PlannedBlock>, from: Int, minutes: Int,
                  current: PlanResult? = null, previous: PauseState? = null): DayReflow {
        val day = blocks.filter { it.epochDay == today }.sortedBy { it.start }
        val running = day.firstOrNull { it.start < from && it.end > from }
        // v8 (audit): the running block is split into the part before the pause and the rest; each half carries its own share
        val sh = running?.let { ((from - it.start).toDouble() / max(1, it.minutes)).coerceIn(0.0, 1.0) } ?: 0.0
        val fixed = day.filter { it.end <= from } + listOfNotNull(running?.let { r -> r.copy(end = from, split = r.split.filter { st -> st.start < from },
            portions = r.portions.map { PortionSplit.split(it, sh).first }) })
        val rest = day.filter { it.start >= from } + listOfNotNull(running?.let { r -> r.copy(id = "${r.id}-p", start = 0, end = r.end - from, split = emptyList(),
            portions = r.portions.map { PortionSplit.split(it, sh).second }) })
        val windows = windowsFor(planner, input, today, day)
        val catch = catchUpDay(planner, input, today, current)
        val r = relay(fixed, rest, from + minutes, windows, today) { catch }
        val lead = "مکث ${Fa.durationShort(minutes)}؛ از ${Fa.clock(from + minutes)} ادامه می‌دهیم"
        return r.copy(messages = messages(r, today, lead), pause = PauseState(today, from, minutes, (previous?.count ?: 0) + 1))
    }

    /** resume now: if the pause ended early the day is re-laid from [nowMinute] (earlier starts come back) */
    fun resumePlan(planner: Planner, input: PlanInput, today: Long, blocks: List<PlannedBlock>, nowMinute: Int, pause: PauseState,
                   current: PlanResult? = null): DayReflow {
        val day = blocks.filter { it.epochDay == today }.sortedBy { it.start }
        val fixed = day.filter { it.end <= pause.from }
        val rest = day.filter { it.end > pause.from }
        val windows = windowsFor(planner, input, today, day)
        val catch = catchUpDay(planner, input, today, current)
        val r = relay(fixed, rest, max(nowMinute, pause.from), windows, today) { catch }
        return r.copy(messages = messages(r, today, "ادامه از ${Fa.clock(max(nowMinute, pause.from))}؛ خوش برگشتی"), pause = null)
    }
}

/* ------------------------------------------------- time progress ------------------------------------------------- */

data class TimeSpan(val totalMinutes: Int, val elapsedMinutes: Int) {
    val remainingMinutes: Int get() = (totalMinutes - elapsedMinutes).coerceAtLeast(0)
    val percent: Double get() = if (totalMinutes <= 0) 0.0 else (elapsedMinutes.toDouble() / totalMinutes).coerceIn(0.0, 1.0)
    /** «۲۰ دقیقه مانده · ۶۰٪» */
    val line: String get() = "${Fa.durationShort(remainingMinutes)} مانده · ${Fa.percent(percent)}"
}

data class TimeProgress(val block: TimeSpan?, val day: TimeSpan, val week: TimeSpan, val currentBlockId: String?, val nextBlockId: String?)

object TimeProgressApi {
    private fun span(bs: List<PlannedBlock>, today: Long, now: Int): TimeSpan {
        val st = bs.filter { !it.optional && it.kind != TaskKind.MICRO }
        val total = st.sumOf { it.minutes }
        val el = st.sumOf { b -> when { b.epochDay < today -> b.minutes; b.epochDay > today -> 0; now >= b.end -> b.minutes; now <= b.start -> 0; else -> now - b.start } }
        return TimeSpan(total, el)
    }

    /** by clock: elapsed/remaining minutes of the current block, today and this plan week (7-day chunk from [planStart]) */
    fun at(blocks: List<PlannedBlock>, today: Long, nowMinute: Int, planStart: Long = today): TimeProgress {
        val day = blocks.filter { it.epochDay == today }.sortedBy { it.start }
        val cur = day.firstOrNull { nowMinute >= it.start && nowMinute < it.end }
        val next = day.firstOrNull { it.start >= nowMinute && it !== cur && !it.optional }
        val ws = planStart + ((today - planStart).coerceAtLeast(0) / 7) * 7
        return TimeProgress(cur?.let { TimeSpan(it.minutes, nowMinute - it.start) }, span(day, today, nowMinute),
            span(blocks.filter { it.epochDay in ws until ws + 7 }, today, nowMinute), cur?.id, next?.id)
    }
}

/* ------------------------------------------------- test detail per block ------------------------------------------------- */

data class TestDetail(
    val tests: Int,
    val perTestMinutes: Double,
    /** analysis minutes from the logged wrong + blank (or the planned analysis) */
    val analysisMinutes: Int,
    val correct: Int?, val wrong: Int?, val blank: Int?,
    /** next test count for this lesson/subject (adaptive: accuracy < 40 % → −20 %, > 70 % → +20 %, 5..40) */
    val suggestedNext: Int,
    /** one line for a notification: «۱۰ تست · ۱۵ دقیقه تحلیل · بعدی ۱۲ تست» */
    val line: String
)

object BlockTests {
    fun analysisMinutes(r: TestResult, perTest: Double): Int = ((r.wrong + r.blank) * 3.0 * (perTest / 1.5).coerceIn(0.7, 1.5) + r.correct * 0.4).roundToInt().coerceAtLeast(5)

    fun suggestNext(tests: Int, r: TestResult?): Int {
        if (r == null || r.total == 0) return tests.coerceIn(5, 40)
        val a = r.accuracy
        val n = when { a < 0.4 -> tests * 0.8; a > 0.7 -> tests * 1.2; else -> tests.toDouble() }
        return ((n / 5).roundToInt() * 5).coerceIn(5, 40)
    }

    fun of(b: PlannedBlock, results: Map<String, TestResult> = emptyMap()): TestDetail? {
        val tp = b.portions.filter { it.kind.isTest }
        val an = b.portions.filter { it.kind == TaskKind.ANALYSIS }
        if (tp.isEmpty() && an.isEmpty()) return null
        val n = tp.sumOf { it.tests ?: 0 }.takeIf { it > 0 } ?: an.sumOf { it.tests ?: 0 }
        val per = tp.mapNotNull { it.perTest }.average().takeIf { !it.isNaN() } ?: 1.5
        val ids = tp.map { it.itemId } + an.mapNotNull { it.analysisOf }
        val r = ids.firstNotNullOfOrNull { results[it] }
        val am = r?.let { analysisMinutes(it, per) } ?: an.sumOf { it.minutes }.takeIf { it > 0 } ?: (n * 1.5).roundToInt()
        val next = suggestNext(n, r)
        val line = buildString {
            append("${Fa.digits(n)} تست")
            append(" · ${Fa.digits(am)} دقیقه تحلیل")
            if (r != null) append(" · بعدی ${Fa.digits(next)} تست")
        }
        return TestDetail(n, per, am, r?.correct, r?.wrong, r?.blank, next, Tone.shorten(line, Presenter.DETAIL_MAX))
    }
}

/* ------------------------------------------------- personal pace ------------------------------------------------- */

data class SubjectPace(
    val subjectId: String,
    /** EMA of actual minutes per page (α = 0.3) */
    val minutesPerPage: Double?,
    /** actual ÷ planned minutes per page (planner factor, 0.6–2.0) */
    val factor: Double,
    val samples: Int,
    /** accuracy of logged tests (null when none) */
    val accuracy: Double?,
    /** multiplier for lesson test counts (accuracy < 40 % → 0.8, > 75 % → 1.2) */
    val testAdjust: Double
)

object PaceTracker {
    const val ALPHA = 0.3

    /**
     * From the logs: personal minutes/page per subject (EMA, after ≥ 3 reading logs) and test accuracy.
     * Pass [paceFactors] to PlanInput and [testAdjust] to PlanSettings.testAdjust so every later plan adapts.
     */
    fun compute(logs: List<StudyLog>, plannedMinutesPerPage: (String) -> Double? = { null }): List<SubjectPace> =
        logs.groupBy { it.subjectId }.mapNotNull { (sid, ls) ->
            if (sid == "all") return@mapNotNull null
            val reads = ls.filter { (it.kind == TaskKind.READ_TEXTBOOK || it.kind == TaskKind.READ_HELPER) && it.pagesDone > 0 && it.actualMinutes > 0 }.sortedBy { it.epochDay }
            var ema: Double? = null
            var fEma: Double? = null
            var n = 0
            for (l in reads) {
                val mpp = l.actualMinutes.toDouble() / l.pagesDone
                ema = ema?.let { it + ALPHA * (mpp - it) } ?: mpp
                // v8 (audit): a logged plan was already scaled by the factor in force when it was planned, so the ratio is
                // taken against the UNSCALED plan (planned ÷ applied factor). Before, actual ÷ scaled-planned replaced the
                // factor and it settled at √(real pace): 1.5 → 1.22. The applied factor is rebuilt from the earlier logs the
                // same way the app applies it (from the 3rd reading log on).
                val applied = if (n >= 3) (fEma ?: 1.0).coerceIn(0.6, 2.0) else 1.0
                val fromLog = if (l.pagesPlanned > 0) l.plannedMinutes.toDouble() / l.pagesPlanned / applied else null
                val plannedMpp = plannedMinutesPerPage(sid) ?: fromLog
                if (plannedMpp != null && plannedMpp > 0) { val r = mpp / plannedMpp; fEma = fEma?.let { it + ALPHA * (r - it) } ?: r }
                n++
            }
            val tests = ls.filter { it.correct + it.wrong + it.blank > 0 }
            val tot = tests.sumOf { it.correct + it.wrong + it.blank }
            val acc = if (tot > 0) tests.sumOf { it.correct }.toDouble() / tot else null
            val ta = when { acc == null || tot < 20 -> 1.0; acc < 0.4 -> 0.8; acc > 0.75 -> 1.2; else -> 1.0 }
            SubjectPace(sid, ema, if (reads.size >= 3) (fEma ?: 1.0).coerceIn(0.6, 2.0) else 1.0, reads.size, acc, ta)
        }

    fun paceFactors(paces: List<SubjectPace>): Map<String, Double> = paces.filter { it.samples >= 3 && it.factor != 1.0 }.associate { it.subjectId to it.factor }
    fun testAdjust(paces: List<SubjectPace>): Map<String, Double> = paces.filter { it.testAdjust != 1.0 }.associate { it.subjectId to it.testAdjust }

    /** input + settings with the personal pace and test adjustment applied (call before plan()) */
    fun adapt(input: PlanInput, logs: List<StudyLog>): PlanInput {
        val ps = compute(logs)
        return input.copy(paceFactors = input.paceFactors + paceFactors(ps),
            settings = input.settings.copy(testAdjust = input.settings.testAdjust + testAdjust(ps)))
    }
}


/**
 * v8: splits a portion at [share] (0..1) into the part done and the part left. Fractions add up to the original, pages are
 * split at the same point (the rest starts at the first unread page), tests / question numbers / video minutes too, and the
 * page numbers in the texts are rewritten so the remainder never asks to read pages already read.
 */
object PortionSplit {
    private fun rng(a: Int?, b: Int?) = if (a != null && b != null) Fa.digits("$a تا $b") else null
    private fun swap(s: String, pairs: List<Pair<String?, String?>>): String {
        var o = s
        for ((x, y) in pairs) if (x != null && y != null && x != y) o = o.replace(x, y)
        return o
    }

    fun split(p: Portion, share: Double): Pair<Portion, Portion> {
        val f = share.coerceIn(0.0, 1.0)
        val n = p.pages.size
        val k = if (n > 0) (n * f).roundToInt().coerceIn(0, n) else 0
        val donePages = p.pages.take(k); val restPages = p.pages.drop(k)
        val t = p.tests
        val tDone = t?.let { (it * f).roundToInt().coerceIn(0, it) }
        val vCut = if (p.videoFrom != null && p.videoTo != null) p.videoFrom + ((p.videoTo - p.videoFrom) * f).roundToInt() else null
        val pTo1 = donePages.lastOrNull(); val pFrom2 = restPages.firstOrNull()
        val pdfTo1 = p.pdfFrom?.let { if (k > 0) it + k - 1 else null }; val pdfFrom2 = p.pdfFrom?.let { if (k < n) it + k else null }
        val qTo1 = if (p.qFrom != null && tDone != null && tDone > 0) p.qFrom + tDone - 1 else null
        val qFrom2 = if (p.qFrom != null && tDone != null && t != null && tDone < t) p.qFrom + tDone else null
        val pg = rng(p.pageFrom, p.pageTo); val pdf = rng(p.pdfFrom, p.pdfTo); val q = rng(p.qFrom, p.qTo); val vd = rng(p.videoFrom, p.videoTo)
        val count = if (n > 0) Fa.digits("$n صفحه") else null
        val first = listOf(pg to rng(p.pageFrom, pTo1), pdf to rng(p.pdfFrom, pdfTo1), q to rng(p.qFrom, qTo1), vd to rng(p.videoFrom, vCut),
            count to (if (n > 0 && k > 0) Fa.digits("$k صفحه") else null))
        val second = listOf(pg to rng(pFrom2, p.pageTo), pdf to rng(pdfFrom2, p.pdfTo), q to rng(qFrom2, p.qTo), vd to rng(vCut, p.videoTo),
            count to (if (n > 0 && restPages.isNotEmpty()) Fa.digits("${restPages.size} صفحه") else null))
        val done = p.copy(fraction = p.fraction * f, minutes = max(1, (p.minutes * f).roundToInt()), pages = donePages,
            pageTo = pTo1 ?: p.pageTo, pdfTo = pdfTo1 ?: p.pdfTo, tests = tDone, qTo = qTo1 ?: p.qTo, videoTo = vCut ?: p.videoTo,
            detail = swap(p.detail, first), shortDetail = swap(p.shortDetail, first), fullDetail = swap(p.fullDetail, first))
        val rest = p.copy(fraction = p.fraction * (1 - f), minutes = max(1, (p.minutes * (1 - f)).roundToInt()), pages = restPages,
            pageFrom = pFrom2 ?: p.pageFrom, pdfFrom = pdfFrom2 ?: p.pdfFrom, tests = t?.let { it - (tDone ?: 0) },
            qFrom = qFrom2 ?: p.qFrom, videoFrom = vCut ?: p.videoFrom,
            detail = swap(p.detail, second), shortDetail = swap(p.shortDetail, second), fullDetail = swap(p.fullDetail, second))
        return done to rest
    }
}
