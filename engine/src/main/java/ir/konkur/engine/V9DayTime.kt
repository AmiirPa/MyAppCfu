package ir.konkur.engine

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * v9 row 43 «ثبت مشکوک»: was a «خواندم» believable? Elapsed time is taken from the focus timer when it ran, otherwise
 * the wall clock from the earliest known start (block start / start-notification post time) to the mark.
 *  - credible elapsed ≥ [FULL_SHARE] of the planned minutes → [Verdict.Full]
 *  - < [SUSPICIOUS_SHARE] → [Verdict.Suspicious]: NOT counted as read, rescheduled like an unreported block, the app asks
 *    for the real minutes
 *  - between → [Verdict.Partial] with the credible minutes (proportional credit)
 * The 70 % line is the user's own rule (checklist row 43); 25 % is the user's «marked within <25 % of planned».
 */
object ReportCheck {
    const val FULL_SHARE = 0.70
    const val SUSPICIOUS_SHARE = 0.25
    const val LABEL = "ثبت مشکوک"

    sealed class Verdict {
        abstract val plannedMinutes: Int
        abstract val elapsedMinutes: Int
        /** share of the block that counts as done (0..1) */
        abstract val credit: Double
        data class Full(override val plannedMinutes: Int, override val elapsedMinutes: Int) : Verdict() { override val credit = 1.0 }
        data class Partial(override val plannedMinutes: Int, override val elapsedMinutes: Int, val minutes: Int) : Verdict() {
            override val credit = if (plannedMinutes <= 0) 1.0 else (minutes.toDouble() / plannedMinutes).coerceIn(0.0, 1.0) }
        data class Suspicious(override val plannedMinutes: Int, override val elapsedMinutes: Int) : Verdict() { override val credit = 0.0
            /** the in-app question */
            val question: String get() = "از شروع این جلسه فقط ${Fa.duration(elapsedMinutes)} گذشته و برنامه‌اش ${Fa.duration(plannedMinutes)} است؛ واقعاً چند دقیقه خواندی؟" }
    }

    /** credible elapsed minutes at [markMs]: the focus timer if it ran, else wall time from the earliest known start */
    fun credibleElapsed(blockStartMs: Long, markMs: Long, focusElapsedMinutes: Int? = null, notifPostMs: Long? = null): Int {
        if (focusElapsedMinutes != null) return focusElapsedMinutes.coerceAtLeast(0)
        val start = listOfNotNull(blockStartMs, notifPostMs).min()
        return ((markMs - start) / 60_000L).toInt().coerceAtLeast(0)
    }

    fun evaluate(plannedMinutes: Int, blockStartMs: Long, markMs: Long, focusElapsedMinutes: Int? = null, notifPostMs: Long? = null): Verdict {
        val e = credibleElapsed(blockStartMs, markMs, focusElapsedMinutes, notifPostMs)
        if (plannedMinutes <= 0) return Verdict.Full(plannedMinutes, e)
        val share = e.toDouble() / plannedMinutes
        return when {
            share >= FULL_SHARE -> Verdict.Full(plannedMinutes, e)
            share < SUSPICIOUS_SHARE -> Verdict.Suspicious(plannedMinutes, e)
            else -> Verdict.Partial(plannedMinutes, e, e)
        }
    }

    /** the answer of the «ثبت مشکوک» sheet: real minutes (never more than elapsed) → the same rule without the suspicion */
    fun answer(plannedMinutes: Int, elapsedMinutes: Int, realMinutes: Int): Verdict {
        val m = realMinutes.coerceIn(0, max(0, elapsedMinutes))
        return if (plannedMinutes <= 0 || m >= FULL_SHARE * plannedMinutes) Verdict.Full(plannedMinutes, elapsedMinutes) else Verdict.Partial(plannedMinutes, elapsedMinutes, m)
    }

    data class DayPattern(val total: Int, val full: Int, val partial: Int, val suspicious: Int, val line: String?)

    /** day-end summary: the pattern of suspicious marks (null line = none today) */
    fun dayPattern(verdicts: List<Verdict>): DayPattern {
        val s = verdicts.count { it is Verdict.Suspicious }; val p = verdicts.count { it is Verdict.Partial }; val f = verdicts.count { it is Verdict.Full }
        val line = when {
            s == 0 -> null
            s >= 3 -> "$LABEL امروز: ${Fa.digits(s)} جلسه خیلی زودتر از وقتش «خواندم» خورد؛ حساب نشد و دوباره در برنامه آمد. دقیقه‌ی واقعی را بنویس تا برنامه درست بماند."
            else -> "$LABEL امروز: ${Fa.digits(s)} جلسه؛ حساب نشد و دوباره در برنامه آمد تا دقیقه‌ی واقعی‌اش را بنویسی."
        }
        return DayPattern(verdicts.size, f, p, s, line)
    }
}

/** v9 rows 42, 44, 45: time left today, time warnings, «از الان شروع کردم» */
object DayTime {
    /** routine kinds that are NOT a fixed commitment (study time, free time, dead-time micro tasks) */
    private val NOT_FIXED = setOf("study", "free", "micro", "buffer", "sleep")

    data class Remaining(val nowMinute: Int, val bedMinute: Int, val untilBed: Int, val fixedMinutes: Int, val freeMinutes: Int) {
        /** «امروز ۳ ساعت و ۱۰ دقیقه وقت داری تا خواب» */
        val line: String get() = if (untilBed <= 0) "وقت خوابه؛ بقیه‌اش برای فردا." else
            "امروز ${Fa.duration(freeMinutes)} وقت داری تا خواب" + (if (fixedMinutes > 0) "؛ ${Fa.duration(fixedMinutes)} کارهای ثابت کم شد." else ".")
    }

    /** bed after midnight (before 04:00) is the same night */
    private fun bedAbs(bed: Int) = if (bed < 4 * 60) bed + 24 * 60 else bed

    /** row 44: minutes from [nowMinute] to [bedMinute] minus the fixed commitments of [routine] in between */
    fun remainingToday(nowMinute: Int, bedMinute: Int, routine: DayRoutine? = null): Remaining {
        val bed = bedAbs(bedMinute)
        val until = (bed - nowMinute).coerceAtLeast(0)
        var fixed = 0
        if (routine != null && until > 0) {
            val items = routine.items.filter { it.kind !in NOT_FIXED && !it.deadTime }.map { if (it.end >= it.start) it.start to it.end else it.start to it.end + 24 * 60 }
            val merged = items.sortedBy { it.first }.fold(mutableListOf<Pair<Int, Int>>()) { acc, r ->
                val l = acc.lastOrNull(); if (l != null && r.first <= l.second) acc[acc.lastIndex] = l.first to max(l.second, r.second) else acc += r; acc }
            for ((a, b) in merged) fixed += (min(b, bed) - max(a, nowMinute)).coerceAtLeast(0)
        }
        return Remaining(nowMinute, bedMinute, until, fixed, (until - fixed).coerceAtLeast(0))
    }

    /** row 44 with the planner: the day's routine and the user's own bedtime (profile.sleepMinute unless given) */
    fun remainingToday(planner: Planner, input: PlanInput, day: Long, nowMinute: Int, bedMinute: Int = input.profile.sleepMinute): Remaining =
        remainingToday(nowMinute, bedMinute, runCatching { planner.routine(day, input) }.getOrNull())

    enum class WarnKind { ENDING, OVERRUN, DAY }
    data class TimeWarning(val kind: WarnKind, val blockId: String?, val text: String)

    /** planned minutes still ahead today: the rest of a running block + every later block not done */
    fun plannedLeft(blocks: List<PlannedBlock>, done: Set<String>, nowMinute: Int): Int =
        blocks.filter { !it.optional && it.id !in done && it.end > nowMinute }.sumOf { it.end - max(it.start, nowMinute) }

    /**
     * row 42: a running block with ≤ [soonMinutes] left («۵ دقیقه تا پایان …»), a block whose time passed and is not
     * reported («وقت … گذشت»), and the day line «برنامه‌ی باقی‌مانده X، تا خواب Y».
     */
    fun timeWarnings(blocks: List<PlannedBlock>, done: Set<String>, nowMinute: Int, bedMinute: Int, routine: DayRoutine? = null, soonMinutes: Int = 5): List<TimeWarning> {
        val out = mutableListOf<TimeWarning>()
        val open = blocks.filter { !it.optional && it.id !in done }
        fun name(b: PlannedBlock) = b.shortTitle.ifBlank { b.title }
        for (b in open) {
            if (nowMinute >= b.start && b.end - nowMinute in 1..soonMinutes)
                out += TimeWarning(WarnKind.ENDING, b.id, "${Fa.digits(b.end - nowMinute)} دقیقه تا پایان «${name(b)}»")
            if (nowMinute >= b.end && nowMinute - b.end <= 180)
                out += TimeWarning(WarnKind.OVERRUN, b.id, "وقت «${name(b)}» ${Fa.duration(nowMinute - b.end)} پیش تمام شد؛ خواندی؟")
        }
        val left = plannedLeft(blocks, done, nowMinute)
        val rem = remainingToday(nowMinute, bedMinute, routine)
        if (left > 0) out += TimeWarning(WarnKind.DAY, null,
            if (left > rem.freeMinutes) "برنامه‌ی باقی‌مانده ${Fa.duration(left)}، ولی تا خواب ${Fa.duration(rem.freeMinutes)} وقت داری؛ «از الان شروع کردم» بقیه‌ی روز را جا می‌دهد."
            else "برنامه‌ی باقی‌مانده ${Fa.duration(left)} از ${Fa.duration(rem.freeMinutes)} وقت تا خواب.")
        return out
    }

    data class Replan(
        /** today's blocks: done ones kept, the rest re-laid from [startMinute] until bedtime */
        val blocks: List<PlannedBlock>,
        /** blocks moved to later days (never deleted) */
        val pushed: List<PlannedBlock>,
        val startMinute: Int, val bedMinute: Int,
        /** planned minutes left before / after, and minutes that went to later days */
        val plannedBefore: Int, val plannedAfter: Int, val shortfallMinutes: Int,
        /** Persian lines; the shortfall line is never softened */
        val lines: List<String>,
        /** the full new plan to store, and the input for the following days */
        val result: PlanResult?, val nextInput: PlanInput, val todayOverride: DayOverride?
    )

    /**
     * row 45 «از الان شروع کردم»: re-plan the rest of [day] starting exactly at [nowMinute] until [bedMinute]: done
     * blocks stay, the remaining work is re-packed by priority (the planner's own order: due reviews, homework,
     * analysis, tests, reading of the priority subjects), what does not fit goes to the next days (never deleted) and
     * an honest line says how much moved.
     */
    fun replanFrom(planner: Planner, input: PlanInput, current: PlanResult?, logs: List<StudyLog>, day: Long, nowMinute: Int,
                   done: Set<String> = emptySet(), bedMinute: Int = input.profile.sleepMinute): Replan {
        val bed = bedAbs(bedMinute).coerceAtMost(24 * 60 - 1)
        val before = current?.day(day)?.let { plannedLeft(it, done, nowMinute) } ?: 0
        val l = DayPlanner(planner, planner.studyData).layout(input, current, logs,
            DayRequest(day, DayStart.AT_TIME, nowMinute, startAt = nowMinute, endAt = bed, mode = LayoutMode.AUTO, done = done))
        val after = plannedLeft(l.blocks, done, nowMinute)
        val pushedMin = l.pushed.filter { !it.optional }.sumOf { it.minutes }
        val short = max(pushedMin, before - after).coerceAtLeast(0)
        val rem = remainingToday(nowMinute, bedMinute, runCatching { planner.routine(day, input) }.getOrNull())
        val lines = mutableListOf<String>()
        val first = l.blocks.firstOrNull { it.id !in done && it.end > nowMinute }
        lines += if (first != null) "از ساعت ${Fa.clock(max(nowMinute, first.start))} تا خواب ${Fa.duration(rem.freeMinutes)} وقت داری؛ ${Fa.duration(after)} برنامه چیده شد."
            else "تا خواب ${Fa.duration(rem.freeMinutes)} وقت داری؛ برای امروز کاری نمانده."
        if (short > 0) lines += "${Fa.duration(short)} از برنامه‌ی امروز جا نشد و به روزهای بعد رفت" + (if (l.pushed.isNotEmpty()) "، ${Fa.digits(l.pushed.size)} کار." else ".")
        return Replan(l.blocks, l.pushed, nowMinute, bedMinute, before, after, short, lines, l.result, l.nextInput, l.todayOverride)
    }
}
