package ir.konkur.engine

import java.time.LocalDate
import kotlin.math.roundToInt

data class SubjectStats(
    val subjectId: String,
    val plannedMinutes: Int, val doneMinutes: Int,
    val pagesPlanned: Int, val pagesDone: Int,
    val testsPlanned: Int, val testsDone: Int,
    val correct: Int, val wrong: Int, val blank: Int
) {
    val answered: Int get() = correct + wrong + blank
    /** correct / logged tests (0..1), null without logged counts */
    val accuracy: Double? get() = if (answered == 0) null else correct.toDouble() / answered
    /** Konkur percentage with negative marking (3 wrong cancel 1 correct) */
    val konkurPercent: Double? get() = if (answered == 0) null else (3.0 * correct - wrong) / (3.0 * answered) * 100
    val completion: Double get() = if (plannedMinutes == 0) 0.0 else doneMinutes.toDouble() / plannedMinutes
}

data class DayPoint(val epochDay: Long, val plannedMinutes: Int, val doneMinutes: Int, val testsDone: Int, val accuracy: Double?, val pagesDone: Int)

data class PeriodStats(
    val fromDay: Long, val toDay: Long,
    val plannedMinutes: Int, val doneMinutes: Int,
    val pagesPlanned: Int, val pagesDone: Int,
    val testsPlanned: Int, val testsDone: Int,
    val correct: Int, val wrong: Int, val blank: Int,
    val bySubject: List<SubjectStats>,
    /** one point per day for charts */
    val daily: List<DayPoint>,
    /** blocks that started later than planned (from StudyLog.actualStart) and their average delay */
    val lateStarts: Int, val averageDelayMinutes: Int,
    val reviewsPlanned: Int, val reviewsDone: Int
) {
    val completion: Double get() = if (plannedMinutes == 0) 0.0 else doneMinutes.toDouble() / plannedMinutes
    val accuracy: Double? get() = (correct + wrong + blank).let { if (it == 0) null else correct.toDouble() / it }
}

enum class WarningLevel { INFO, WARN, ALERT }

data class PerfWarning(val level: WarningLevel, val subjectId: String?, val message: String)

/** Daily / weekly / monthly statistics and weak-performance warnings (Persian). */
object Analytics {

    fun period(from: Long, to: Long, plan: List<PlannedBlock>, logs: List<StudyLog>, today: Long = to): PeriodStats {
        // v3: optional blocks (dead-time micro tasks) are never counted as planned or missed
        val pb = plan.filter { it.epochDay in from..to && it.epochDay <= today && !it.optional }
        val lg = logs.filter { it.epochDay in from..to }
        val portions = pb.flatMap { b -> b.portions.map { b.epochDay to it } }
        val subjects = (portions.map { it.second.subjectId } + lg.map { it.subjectId }).distinct()
        val bySubject = subjects.map { sid ->
            val ps = portions.filter { it.second.subjectId == sid }.map { it.second }
            val ls = lg.filter { it.subjectId == sid }
            SubjectStats(sid, ps.sumOf { it.minutes }, ls.sumOf { it.actualMinutes }, ps.sumOf { it.pages.size }, ls.sumOf { it.pagesDone },
                ps.filter { it.kind.isTest }.sumOf { it.tests ?: 0 }, ls.sumOf { it.testsDone }, ls.sumOf { it.correct }, ls.sumOf { it.wrong }, ls.sumOf { it.blank })
        }.sortedByDescending { it.plannedMinutes }
        val daily = (from..to).map { d ->
            val ls = lg.filter { it.epochDay == d }
            val c = ls.sumOf { it.correct }; val n = ls.sumOf { it.correct + it.wrong + it.blank }
            DayPoint(d, pb.filter { it.epochDay == d }.sumOf { it.minutes }, ls.sumOf { it.actualMinutes }, ls.sumOf { it.testsDone },
                if (n == 0) null else c.toDouble() / n, ls.sumOf { it.pagesDone })
        }
        val starts = lg.filter { it.blockId != null && it.actualStart != null }.distinctBy { it.blockId }
        val delays = starts.mapNotNull { l -> pb.firstOrNull { it.id == l.blockId }?.let { l.actualStart!! - it.start } }.filter { it > 2 }
        val rp = portions.count { it.second.kind.isReview }
        val rd = lg.count { it.kind.isReview && it.donePercent >= 80 }
        return PeriodStats(from, to, pb.sumOf { it.minutes }, lg.sumOf { it.actualMinutes }, portions.sumOf { it.second.pages.size }, lg.sumOf { it.pagesDone },
            portions.filter { it.second.kind.isTest }.sumOf { it.second.tests ?: 0 }, lg.sumOf { it.testsDone },
            lg.sumOf { it.correct }, lg.sumOf { it.wrong }, lg.sumOf { it.blank }, bySubject, daily,
            delays.size, if (delays.isEmpty()) 0 else delays.average().roundToInt(), rp, rd)
    }

    fun day(day: Long, plan: List<PlannedBlock>, logs: List<StudyLog>) = period(day, day, plan, logs, day)

    /** Iranian week (Saturday..Friday) containing [day]. */
    fun week(day: Long, plan: List<PlannedBlock>, logs: List<StudyLog>, today: Long = day): PeriodStats {
        val idx = Fa.WEEK.indexOf(LocalDate.ofEpochDay(day).dayOfWeek)
        val s = day - idx
        return period(s, s + 6, plan, logs, today)
    }

    /** Jalali month. */
    fun month(year: Int, month: Int, plan: List<PlannedBlock>, logs: List<StudyLog>, today: Long): PeriodStats {
        val s = JalaliDate(year, month, 1).toEpochDay()
        val e = s + Jalali.monthLength(year, month) - 1
        return period(s, e, plan, logs, today)
    }

    /** Consecutive days (ending today, or yesterday if today has nothing yet) with ≥ 60% of the planned minutes done; a day with
     *  no study at all (≥ 1 day gap) resets it. */
    fun streak(plan: List<PlannedBlock>, logs: List<StudyLog>, today: Long): Int {
        val planned = plan.groupBy { it.epochDay }.mapValues { e -> e.value.sumOf { it.minutes } }
        val done = logs.groupBy { it.epochDay }.mapValues { e -> e.value.sumOf { it.actualMinutes } }
        fun ok(d: Long) = (done[d] ?: 0) > 0 && (done[d] ?: 0) >= 0.6 * (planned[d] ?: 0)
        var n = 0
        var d = if (ok(today)) today else today - 1
        var guard = 0
        while (guard++ < 400) {
            // v11 (gz audit): a day with nothing studied is a gap and ends the streak, planned or not (was: skipped when nothing was planned)
            if (ok(d)) { n++; d-- } else break
        }
        return n
    }

    /**
     * Weak-performance warnings for the last 7 days ending [today] (+ the planner's behind-schedule status).
     * Messages are Persian, digits Persian.
     */
    fun warnings(plan: List<PlannedBlock>, logs: List<StudyLog>, today: Long, status: List<SubjectStatus> = emptyList(),
                 titles: Map<String, String> = emptyMap()): List<PerfWarning> {
        val out = mutableListOf<PerfWarning>()
        fun t(sid: String) = titles[sid] ?: status.firstOrNull { it.subjectId == sid }?.title ?: sid
        val w = period(today - 6, today, plan, logs, today)
        if (w.plannedMinutes >= 120) {
            val c = w.completion
            if (c < 0.4) out += PerfWarning(WarningLevel.ALERT, null, "این هفته ${Fa.percent(c)} برنامه انجام شد؛ بقیه خودکار در روزهای بعد چیده شد. کف روزانه را نگه داریم.")
            else if (c < 0.7) out += PerfWarning(WarningLevel.WARN, null, "این هفته ${Fa.percent(c)} برنامه انجام شد؛ بقیه در روزهای بعد چیده شد.")
        }
        for (s in w.bySubject) {
            if (s.subjectId == "all") continue
            val acc = s.accuracy
            if (acc != null && s.answered >= 15) {
                if (acc < 0.4) out += PerfWarning(WarningLevel.ALERT, s.subjectId, "دقت تست «${t(s.subjectId)}» این هفته ${Fa.percent(acc)} شد؛ با درسنامه و تحلیل غلط‌ها بالا می‌رود.")
                else if (acc < 0.55) out += PerfWarning(WarningLevel.WARN, s.subjectId, "دقت تست «${t(s.subjectId)}» ${Fa.percent(acc)} شد؛ وقت تحلیل این درس بیشتر شد.")
                if (s.answered > 0 && s.blank.toDouble() / s.answered > 0.4) out += PerfWarning(WarningLevel.WARN, s.subjectId, "در «${t(s.subjectId)}» تست‌های نزده زیاد بود؛ مرور نکته‌ها کمک می‌کند.")
            }
            if (s.plannedMinutes >= 90 && s.doneMinutes == 0) out += PerfWarning(WarningLevel.WARN, s.subjectId, "«${t(s.subjectId)}» این هفته در صف است؛ جلسهٔ بعدی‌اش آماده است.")
        }
        if (w.reviewsPlanned >= 4 && w.reviewsDone < w.reviewsPlanned / 2) out += PerfWarning(WarningLevel.WARN, null,
            "${Fa.digits(w.reviewsDone)} مرور از ${Fa.digits(w.reviewsPlanned)} مرور هفته انجام شد؛ مرورهای کوتاه خوانده‌ها را نگه می‌دارند.")
        if (w.lateStarts >= 3) out += PerfWarning(WarningLevel.INFO, null, "${Fa.digits(w.lateStarts)} جلسه دیرتر شروع شد، میانگین ${Fa.duration(w.averageDelayMinutes)}؛ حالت «از الان» برنامه را خودکار جابه‌جا می‌کند.")
        for (st in status) if (st.behindMinutes >= 180) out += PerfWarning(if (st.behindMinutes >= 600) WarningLevel.ALERT else WarningLevel.WARN, st.subjectId,
            "«${st.title}» در روزهای آینده کمی بیشتر وقت گرفت.")
        if (streak(plan, logs, today) == 0 && logs.any { it.epochDay in (today - 3) until today }.not() && plan.any { it.epochDay in (today - 3) until today })
            out += PerfWarning(WarningLevel.WARN, null, "دیروز را بخشیدیم؛ امروز یک جلسهٔ کوتاه ۴۵ دقیقه‌ای کافی است.")
        return out.distinctBy { it.message }.map { it.copy(message = Tone.unparen(it.message)) }
    }
}
