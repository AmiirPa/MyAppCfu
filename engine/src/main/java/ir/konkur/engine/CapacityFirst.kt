package ir.konkur.engine

import java.util.PriorityQueue
import kotlin.math.max
import kotlin.math.min

/**
 * v13.2 capacity-first scheduling for [PlanSettings.fitAll] (the user 2026-12-06: «۱۰۰٪ — همه‌ی ۳۴۰ درس در هر چهار دور»).
 *
 * The v13.1 FitAll plan still placed the work with the v10/v11 sequencing rules (prerequisite chains, 1–3 new lessons per
 * subject per day, 7/14/21-day pass gaps, pass 1 before any later pass of the subject, a review chain on every pass) and
 * stopped at ~55–80 % of pass 1 even when the study minutes were larger than the need. Capacity-first turns it around:
 *  1. every lesson × pass (reading + video + tests + their analysis) is one [CfJob]; the time left for the passes per study
 *     day is the budget minus a slack share [sigma] for reviews, mocks, homework and drills;
 *  2. a backward (as-late-as-possible) list schedule over that capacity gives every job its latest finish day: pass 4 of every
 *     lesson is placed back from the end of the main passes, pass 3 before it with its gap, then pass 2, then pass 1 — the
 *     passes interleave by construction; jobs that do not fit even then are the shortfall (minutes) and get «today» as deadline;
 *  3. the day simulation then takes, in every subject, the unit with the EARLIEST deadline that may start now (EDF); a
 *     prerequisite, the 1-day lesson-test delay, the preferred pass gap and the new-lessons-per-day cap are kept while the job
 *     has slack and relaxed only when its deadline is ≤ [URGENT_DAYS] away (each relaxation is logged, [Relax]);
 *  4. nothing is dropped: whatever is still open is reported; [FitAll] then finds the exact extra minutes per study day by
 *     binary search on this scheduler and verifies them.
 * HEURISTIC constants are marked; each one is a planning choice, not research.
 */
internal object CapacityFirst {
    /** opt-in ([PlanSettings.capacityFirstBlocks] or -Dkonkur.cfOn): the block placement of a FitAll plan by these deadlines.
     *  Off by default: measured, it places pass 1 of every lesson but the clock-time blocks still lag the capacity model
     *  ([CapacityPlan] is the source of truth for coverage and the extra minutes) */
    fun on(s: PlanSettings): Boolean = s.fitAll && (s.capacityFirstBlocks || System.getProperty("konkur.cfOn") != null) && System.getProperty("konkur.cfOff") == null

    /** HEURISTIC: preferred days between a lesson's pass k−1 and pass k (spaced review +7 / +14 / +21) */
    fun prefGap(pass: Int): Int = FitAll.spacing(pass)
    /** HEURISTIC: the smallest gap when the job is urgent (+2 / +4 / +7 days) */
    fun minGap(pass: Int): Int = when (pass) { 2 -> 2; 3 -> 4; else -> 7 }
    /** HEURISTIC: the ترمیم (نهایی) ladder passes of a lesson: 3 days apart, at least 1 */
    const val NAHAEI_PREF_GAP = 3
    const val NAHAEI_MIN_GAP = 1
    /** HEURISTIC: a job whose latest finish is this close may relax a soft rule */
    const val URGENT_DAYS = 3
    /** HEURISTIC: the share of a day's pass capacity the block layout fills (windows, 5′ rounding, block minimums) */
    const val EFFICIENCY = 0.9
    /** HEURISTIC: the share of each day kept for spaced reviews, mocks, homework, drills: at least 6 %, at most 35 %,
     *  in between whatever the passes (+ an 8 % margin) leave */
    const val SIGMA_MIN = 0.06
    const val SIGMA_MAX = 0.35
    const val MARGIN = 0.08
    /** HEURISTIC: an urgent subject may start at most this many new lessons a day above its normal cap */
    const val CAP_EXTRA = 3
    /** the daily timed-test reserve of the day cursor ([DailyPractice.reserveFor]) */
    const val DAY_RESERVE = 0
    /** HEURISTIC: the day's last pass block may be this short when that is all the room left (else 40′) */
    const val MIN_BLOCK = 20
    /** HEURISTIC (v15.2): the shortest pass block in the day's leftover windows, once no normal block fits */
    val IDLE_MIN_BLOCK: Int = System.getProperty("konkur.idleMin")?.toIntOrNull() ?: 15
    /** HEURISTIC: review chain between two passes (the next pass is itself the spaced review) and after the last pass */
    val CHAIN_MID: List<Int> = listOf(1, 3)
    val CHAIN_LAST: List<Int> = listOf(1, 7, 21, 45)
    /** v15.2 (the user: «مرور پوششی همراه با خوندن»): the short reviews every pass-1 lesson gets after its reading, until its next pass */
    val CHAIN_SHORT: List<Int> = System.getProperty("konkur.shortChain")?.split(',')?.mapNotNull { it.trim().toIntOrNull() } ?: listOf(1, 3, 7, 21)
    /** HEURISTIC: one compact short review = 5′ closed-book recall («۳ نکته بدون کتاب، بعد با کتاب چک کن»); a day's due ones share one block */
    val SHORT_REVIEW_MIN: Int = System.getProperty("konkur.shortMin")?.toIntOrNull() ?: 5
    /** the shortest review block of the capacity-first plan (two compact reviews) */
    const val MIN_REVIEW_BLOCK = 10
    /** HEURISTIC: the short reviews due on a day get at most this share of its budget (the rest waits a day, never dropped) */
    const val SHORT_REVIEW_SHARE = 0.25
    /** HEURISTIC: the share of the planned short reviews that really get a day before the Konkur (late lessons get fewer) */
    const val REVIEW_REACH = 0.85
    /** HEURISTIC: the share of the latest-finish capacity the day-by-day placement really fills (windows, 5′ rounding, nahaei
     *  deadlines); measured at 4h05 in v15.2: the v14 plan placed 98 % of a pass-1 need of 0.87 × capacity */
    val FILL: Double = System.getProperty("konkur.cfFill")?.toDoubleOrNull() ?: 0.85
    /**
     * v15.2 the value of a lesson when not every lesson fits: Konkur coefficient × how often it shows up in the Konkur (the
     * book data's «est_konkur_questions», else its weight 1–5 / 2) × ease (difficulty 1 → ×1.3 … 5 → ×0.7). Lowest = left out first.
     */
    fun lessonValue(coefficient: Double, estQuestions: Double?, weight: Int, difficulty: Int): Double =
        coefficient * (estQuestions?.takeIf { it > 0 } ?: (weight / 2.0)) * (1.0 + 0.15 * (3 - difficulty.coerceIn(1, 5)))
    /**
     * v15.2 (merge fix, the user): the general books (فارسی، نگارش، دین و زندگی، انگلیسی) and سلامت have no specialist Konkur
     * coefficient (0 in exam.json), which gave every one of their lessons the value 0 — or kept them out of the ranking —
     * so their LAST lessons went first. They still count, on the same scale as [lessonValue] (median specialist lesson ≈ 2):
     *  - the general part of the humanities Konkur: HEURISTIC coefficients فارسی ۴ (نگارش ۱ of it), دینی ۳، زبان ۲, each
     *    course's [GENERAL_QUESTIONS] questions spread over its three books and their lessons;
     *  - the نهایی grade (سوابق تحصیلی): a grade-12 final book carries 43 % and a grade-11 one 17 % of [NAHAEI_POINTS], spread
     *    over its lessons (سلامت has only this part).
     * × the same ease factor. Lowest = left out first, like every other lesson.
     */
    fun generalLessonValue(subjectId: String, grade: Int, finalExam: Boolean, lessonsInBook: Int, difficulty: Int): Double {
        val n = lessonsInBook.coerceAtLeast(1).toDouble()
        val konkur = (GENERAL_COEF[subjectId] ?: 0.0) * (GENERAL_QUESTIONS / 3.0) / n
        val nahaei = if (finalExam) NAHAEI_POINTS * (if (grade >= 12) 0.43 else 0.17) / n else 0.0
        return (konkur + nahaei) * (1.0 + 0.15 * (3 - difficulty.coerceIn(1, 5)))
    }
    /** HEURISTIC general-part coefficients (the humanities general booklet before 1403; نگارش shares فارسی's) */
    val GENERAL_COEF = mapOf("farsi" to 4.0, "negaresh" to 1.0, "dini" to 3.0, "english" to 2.0, "salamat" to 0.0)
    /** HEURISTIC questions per general course in the general booklet */
    const val GENERAL_QUESTIONS = 25.0
    /** HEURISTIC: the weight of a whole نهایی book's grade on the lesson-value scale */
    const val NAHAEI_POINTS = 40.0

    /**
     * merge (the user: «درس‌های ضعیف سهم هفتگی درس را بالا ببرند»): a subject with [weakCount] lessons the host app's tests call
     * weak gets its share of the pass work × this factor (HEURISTIC: +6 % per weak lesson, at most +30 %), then all shares
     * are scaled back to 1 — the time is moved from the other subjects, never added.
     */
    fun weakShareFactor(weakCount: Int): Double = 1.0 + (WEAK_SHARE_STEP * weakCount.coerceAtLeast(0)).coerceAtMost(WEAK_SHARE_MAX)
    const val WEAK_SHARE_STEP = 0.06
    const val WEAK_SHARE_MAX = 0.30
    /** HEURISTIC (merge): a host-weak lesson's reading takes ×1.3 the minutes and its tests ×1.5 (engine-weak: ×1.15 / ×1.25) */
    const val HOST_WEAK_READ = 1.3
    const val HOST_WEAK_TESTS = 1.5
    /** HEURISTIC (merge): a host-weak lesson's value ×2 in the «what is left out first» order */
    const val HOST_WEAK_VALUE_FACTOR = 2.0

    fun valueOrder(s: PlanSettings): Boolean = s.valueOrder && System.getProperty("konkur.noValueOrder") == null
    /** on unless the -Dkonkur.noShortReviews switch (measurements) or the setting turns it off */
    fun shortReviews(s: PlanSettings): Boolean = s.shortReviews && System.getProperty("konkur.noShortReviews") == null

    fun sigma(need: Double, capacity: Double): Double =
        if (capacity <= 0) SIGMA_MIN else (1.0 - need * (1 + MARGIN) / capacity).coerceIn(SIGMA_MIN, SIGMA_MAX)

    /** one logged relaxation of a soft rule: kind = prereq | testgap | gap | cap */
    data class Relax(val day: Long, val unitId: String, val kind: String)

    /** a lesson × pass (or a foundation topic, a final exam, a timed past-Konkur section) */
    class Job(val id: String, val pass: Int, val order: Int, val end: Long, val units: MutableList<WorkUnit> = mutableListOf()) {
        /** edges: (job, preferred gap, minimum gap) */
        val preds = mutableListOf<Triple<Job, Int, Int>>()
        val succs = mutableListOf<Triple<Job, Int, Int>>()
        var deadline = Long.MAX_VALUE
        var latestStart = Long.MAX_VALUE
        fun minutes(): Double = units.sumOf { it.remainingMinutes + if (it.isTestUnit) it.remainingMinutes * it.analysisRatio.coerceAtMost(1.0) else 0.0 }
    }

    fun link(a: Job, b: Job, pref: Int, min: Int) {
        if (a === b || b.preds.any { it.first === a }) return
        b.preds += Triple(a, pref, min); a.succs += Triple(b, pref, min)
    }

    data class Alap(val shortMinutes: Double, val jobsShort: Int, val preferredGaps: Boolean)

    /**
     * Backward list schedule: [cap] = pass minutes per day from [day0] (index 0); each job gets its latest finish day
     * ([Job.deadline]) and latest start ([Job.latestStart]). A job may finish no later than its [Job.end] and no later than
     * every successor's start minus the gap. Among the jobs that may run on a day, a started job continues, then the later
     * pass, then the later position. Jobs left over when the days run out are the shortfall (their deadline = [day0]).
     */
    fun alap(day0: Long, cap: DoubleArray, jobs: List<Job>, preferred: Boolean): Alap {
        val n = cap.size
        val left = cap.copyOf()
        val bound = HashMap<Job, Long>(jobs.size * 2)
        val pending = HashMap<Job, Int>(jobs.size * 2)
        val rem = HashMap<Job, Double>(jobs.size * 2)
        val started = HashSet<Job>()
        for (j in jobs) { j.deadline = Long.MAX_VALUE; j.latestStart = Long.MAX_VALUE; bound[j] = j.end; pending[j] = j.succs.size; rem[j] = j.minutes() }
        val waiting = PriorityQueue<Job>(compareByDescending<Job> { bound.getValue(it) }.thenByDescending { it.pass }.thenByDescending { it.order })
        val eligible = PriorityQueue<Job>(compareBy<Job> { if (it in started) 0 else 1 }.thenByDescending { it.pass }.thenByDescending { it.order }
            .thenByDescending { bound.getValue(it) })
        jobs.filter { pending.getValue(it) == 0 }.forEach { waiting += it }
        var done = 0
        fun finish(j: Job, d: Long) {
            j.latestStart = d; done++
            if (j.deadline == Long.MAX_VALUE) j.deadline = d
            for ((p, gp, gm) in j.preds) {
                val g = if (preferred) gp else gm
                bound[p] = min(bound.getValue(p), d - g)
                pending[p] = pending.getValue(p) - 1
                if (pending.getValue(p) == 0) waiting += p
            }
        }
        for (di in n - 1 downTo 0) {
            val d = day0 + di
            while (true) {
                // M4: PriorityQueue.peek()/poll() are @Nullable to Kotlin; null-safe instead of platform-type warnings
                while (true) { val w = waiting.peek() ?: break; if (bound.getValue(w) < d) break; waiting.remove(); eligible += w }
                if (left[di] <= 1e-6 || eligible.isEmpty()) break
                val j = eligible.poll() ?: break
                val r = rem.getValue(j)
                if (r <= 1e-6) { finish(j, d); continue }
                if (j.deadline == Long.MAX_VALUE) j.deadline = d
                started += j
                val take = min(left[di], r)
                left[di] -= take; rem[j] = r - take
                if (r - take <= 1e-6) finish(j, d) else eligible += j
            }
        }
        // jobs with no time left: as urgent as can be
        var short = 0.0; var nShort = 0
        for (j in jobs) if (j.latestStart == Long.MAX_VALUE) {
            short += rem.getValue(j); nShort++
            j.latestStart = day0
            if (j.deadline == Long.MAX_VALUE) j.deadline = day0
            j.deadline = min(j.deadline, max(day0, bound.getValue(j)))
        }
        return Alap(short, nShort, preferred)
    }
}
