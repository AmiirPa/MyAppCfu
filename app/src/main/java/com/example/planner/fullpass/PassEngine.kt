package com.example.planner.fullpass

import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * v78.5 full-pass scheduler. A pure, deterministic function of its input (same input → same plan).
 *
 * Goal: every included lesson studied once (study parts + a test right after it) before its deadline:
 *  • konkur lessons: the pass target = the day before the konkur minus a small last-days reserve;
 *  • lessons of a subject whose final exam (امتحان نهایی) the student sits: before that exam's فرجه starts;
 * then spaced reviews (1/3/7 days), فرجه review blocks before each final, and second-pass reviews / mocks.
 *
 * Feasibility is exact for this model: lessons can be split (parts ≥ [MIN_PART] minutes), so earliest-deadline-first
 * («strict» run) is optimal; the pass is feasible iff the strict run meets every deadline. The plan the student sees is
 * the «balanced» run (subjects interleaved by weight, finals pulled forward when their deadline gets tight, a share of each
 * day for reviews); when it would miss a deadline the strict run meets, the review share is lowered and finally the
 * strict run itself is used — so when the pass fits, the plan always fits it.
 */
object PassEngine {
    const val MIN_PART = 20
    const val MIN_TAIL = 15
    val REVIEW_GAPS = intArrayOf(1, 3, 7)
    /** Reviews more than this many days overdue are dropped (they would only pile up). */
    const val REVIEW_STALE = 7
    const val FARJE_SHARE = 0.5
    const val SECOND_BLOCK = 45
    const val MOCK_MINUTES = 120
    const val PROJECTION_DAYS = 400

    class Input(
        val lessons: List<PassLesson>,
        val subjects: List<PassSubject>,
        val data: PassData,
        /** Lessons finished in the app itself (lesson screen «این درس را خواندم») → day. */
        val externalDone: Map<String, Long>,
        val today: Long,
    )

    // ------------------------------------------------------------------ pure minute / weight rules

    fun round5(m: Double): Int = max(5, ((m / 5.0).roundToInt()) * 5)
    fun round5(m: Int): Int = round5(m.toDouble())

    fun levelMinutesFactor(level: Int): Double = when { level < 0 -> 1.25; level > 0 -> 0.8; else -> 1.0 }
    fun levelWeightFactor(level: Int): Double = when { level < 0 -> 1.3; level > 0 -> 0.8; else -> 1.0 }

    /** Full study minutes of a lesson for this student (before compression). */
    fun studyMinutes(l: PassLesson, cfg: PassConfig, override: Int?): Int {
        if (override != null) return override.coerceIn(10, 300)
        val base = l.baseMinutes.coerceIn(15, 150).toDouble()
        val pace = cfg.pacePercent.coerceIn(50, 250) / 100.0
        return max(15, round5(base * pace * levelMinutesFactor(cfg.levels[l.subjectId] ?: 0)))
    }

    fun summaryMinutes(study: Int): Int = max(15, round5(study * 0.5))

    /** Test right after a lesson: its own konkur questions (≤ 10) or 8 questions of the subject bank. */
    fun testQuestions(l: PassLesson): Int = if (l.questions > 0) min(l.questions, 10) else 8
    fun testMinutes(l: PassLesson, compressed: Boolean): Int =
        if (compressed) 10 else (round5(testQuestions(l) * 1.5 + 5)).coerceIn(10, 25)

    fun reviewMinutes(study: Int, k: Int): Int = if (k == 1) round5(study * 0.25).coerceIn(10, 20) else 10

    /** Low-weight lesson that «فشرده» turns into a summary session. */
    fun isLowWeight(s: PassSubject?, cfg: PassConfig): Boolean {
        if (s == null) return false
        if (hasFinal(cfg, s.id)) return false
        return s.coefficient <= 2 || (cfg.levels[s.id] ?: 0) > 0
    }

    /** Scheduling weight of a subject: konkur coefficient (≥ 1), strength, and records coefficient when its final is sat. */
    fun weight(s: PassSubject, cfg: PassConfig): Double {
        var w = max(1, s.coefficient).toDouble()
        cfg.finals.forEach { (key, f) -> if (finalSubject(key) == s.id) w += 0.5 * (if (f.grade == 11) s.records11 else if (f.grade == 12) s.records12 else s.records11 + s.records12) + 1.0 }
        return w * levelWeightFactor(cfg.levels[s.id] ?: 0)
    }

    fun isIncluded(l: PassLesson, s: PassSubject?, cfg: PassConfig): Boolean {
        if (s == null) return false
        if (l.id in cfg.excludedLessons) return false
        if (s.id in cfg.excludedSubjects) return false
        if (s.optional && s.id !in cfg.includedSubjects && !hasFinal(cfg, s.id)) return false
        if (l.zero && !cfg.includeZero) return false
        return true
    }

    /** Final-exam keys are «subjectId» or «subjectId@grade» (a subject with both a grade-11 and a grade-12 exam). */
    fun finalSubject(key: String): String = key.substringBefore('@')
    fun hasFinal(cfg: PassConfig, sid: String): Boolean = cfg.finals.keys.any { finalSubject(it) == sid }

    /** Reserve of last days kept for wrap-up (not used by the pass unless it has to). */
    fun reserveDays(today: Long, examDay: Long): Int {
        val left = examDay - today
        if (left < 21) return 0
        return (left * 0.08).roundToInt().coerceIn(0, 14)
    }

    /** Weekday Saturday = 0 … Friday = 6 of an epoch day (1970-01-01 was a Thursday = 5). */
    fun weekday(day: Long): Int = (((day + 5) % 7 + 7) % 7).toInt()

    /** The final exams of the student with a date, chronological, with their effective فرجه. */
    data class FinalWin(val subjectId: String, val grade: Int, val day: Long, val farje: Int) {
        val farjeStart: Long get() = day - farje
    }

    fun finalWindows(cfg: PassConfig): List<FinalWin> {
        val dated = cfg.finals.mapNotNull { (key, f) -> f.day?.let { Triple(finalSubject(key), f, it) } }.sortedWith(compareBy({ it.third }, { it.first }))
        var prev: Long? = null
        return dated.map { (sid, f, d) ->
            val auto = if (prev == null) 3 else (d - prev!! - 1).toInt().coerceIn(1, 4)
            prev = d
            FinalWin(sid, f.grade, d, (f.farje ?: auto).coerceIn(0, 10))
        }
    }

    // ------------------------------------------------------------------ plan context

    private class Job(
        val lesson: PassLesson,
        val subject: PassSubject,
        /** study minutes of the whole lesson (after compression) */
        val studyTotal: Int,
        var remStudy: Int,
        var testPending: Boolean,
        val testMin: Int,
        val compressed: Boolean,
        val deadline: Long,
        val notBefore: Long,
        val pinDay: Long?,
        val locked: Boolean,
        val parts: Int,
        var partsDone: Int,
        var started: Boolean,
        /** running index of the study sessions of this lesson (unique session keys even when a part is split) */
        var seq: Int = 0,
        var finishDay: Long? = null,
        var studyEndDay: Long? = null,
    ) {
        val remaining: Int get() = remStudy + if (testPending) testMin else 0
        val done: Boolean get() = remStudy <= 0 && !testPending
    }

    private data class Rev(val key: String, val lessonId: String, val subjectId: String, val due: Long, val minutes: Int, val k: Int)

    private class Ctx(
        val inp: Input,
        val cfg: PassConfig,
        val st: PassState,
        val examDay: Long,
        val today: Long,
        val subjects: Map<String, PassSubject>,
        val included: List<PassLesson>,
        val studied: Map<String, Long>,
        val progress: Map<String, Int>,
        val finals: List<FinalWin>,
        val finalDays: Map<Long, List<String>>,
        val farjeByDay: Map<Long, List<String>>,
        val finishedHere: Map<String, Long>,
    )

    enum class Mode { STRICT, BALANCED }

    private class Sim(
        val days: List<DayPlan>,
        val finish: Map<String, Long>,
        val studyEnd: Map<String, Long>,
        /** lessons not finished within the simulated range */
        val unfinished: Int,
        val missed: List<String>,
        val lastFinish: Long?,
        val placedLessonMinutes: Int,
    )

    fun capacityOf(cfg: PassConfig, st: PassState, day: Long): Int =
        (st.dayMinutes[day] ?: cfg.weekdayMinutes.getOrElse(weekday(day)) { 0 }).coerceIn(0, 20 * 60)

    // ------------------------------------------------------------------ generate

    fun generate(inp: Input): PassPlan {
        val cfg = inp.data.config
        val st = inp.data.state
        val today = inp.today
        val examDay = cfg.examDay
        val subjects = inp.subjects.associateBy { it.id }
        val included = inp.lessons.filter { isIncluded(it, subjects[it.subjectId], cfg) }
            .sortedWith(compareBy({ it.subjectId }, { it.order }, { it.id }))

        // progress: minutes ticked per lesson, studied lessons and the day they were finished
        val progress = HashMap<String, Int>()
        val lastStudyDay = HashMap<String, Long>()
        st.done.values.forEach { r ->
            if (!r.skipped && (r.kind == SKind.STUDY || r.kind == SKind.SUMMARY) && r.lessonId.isNotEmpty()) {
                progress[r.lessonId] = (progress[r.lessonId] ?: 0) + r.minutes
                lastStudyDay[r.lessonId] = max(lastStudyDay[r.lessonId] ?: Long.MIN_VALUE, r.day)
            }
        }
        val studied = HashMap<String, Long>()
        /** lessons finished by ticking their last part in the planner (they still owe their test) */
        val finishedHere = HashMap<String, Long>()
        st.done.values.forEach { r -> if (!r.skipped && r.finishes && r.lessonId.isNotEmpty()) finishedHere[r.lessonId] = min(finishedHere[r.lessonId] ?: Long.MAX_VALUE, r.day) }
        finishedHere.forEach { (k, v) -> studied[k] = v }
        inp.externalDone.forEach { (k, v) -> studied[k] = min(studied[k] ?: Long.MAX_VALUE, v) }
        st.known.forEach { (k, v) -> studied[k] = min(studied[k] ?: Long.MAX_VALUE, v) }

        val finals = finalWindows(cfg)
        val finalDays = finals.groupBy({ it.day }, { it.subjectId })
        val farjeByDay = HashMap<Long, MutableList<String>>()
        finals.forEach { w -> for (d in w.farjeStart until w.day) farjeByDay.getOrPut(d) { mutableListOf() }.add(w.subjectId) }

        val ctx = Ctx(inp, cfg, st, examDay, today, subjects, included, studied, progress, finals, finalDays, farjeByDay, finishedHere)

        // lessons whose minutes were ticked in full count as studied too
        included.forEach { l ->
            if (l.id !in studied) {
                val need = jobStudyMinutes(ctx, l, cfg.compress == Compress.ON)
                val p = progress[l.id] ?: 0
                if (p >= need && p > 0) studied[l.id] = lastStudyDay[l.id] ?: today
            }
        }

        val warnings = ArrayList<Warning>()
        val lessonsTotal = included.size
        val lessonsDone = included.count { it.id in studied }

        if (examDay <= today) {
            warnings += Warning(Severity.ERROR, "تاریخ کنکور امروز یا گذشته است؛ در «تنظیمات برنامه» تاریخ درست را بزن.")
            return emptyPlan(ctx, warnings, lessonsTotal, lessonsDone)
        }

        val reserve = reserveDays(today, examDay)
        val target = examDay - 1 - reserve
        val compressOn = cfg.compress == Compress.ON

        // 1) exact feasibility: strict EDF with the reserve, then without it
        val strictR = simulate(ctx, Mode.STRICT, 0.0, target, compressOn, cfg.weekdayMinutes, fill = false)
        val feasibleR = strictR.missed.isEmpty() && strictR.unfinished == 0
        val strictE = if (feasibleR) strictR else simulate(ctx, Mode.STRICT, 0.0, examDay - 1, compressOn, cfg.weekdayMinutes, fill = false)
        val feasibleE = strictE.missed.isEmpty() && strictE.unfinished == 0
        val feasible = feasibleR || feasibleE
        val passTarget = if (feasibleR || !feasibleE) target else examDay - 1

        // 2) the plan the student sees
        val reviewOn = cfg.reviews
        var chosen: Sim? = null
        var share = 0.0
        var strictFallback = false
        // no review share when the pass does not fit at all: every minute goes to the pass
        val shares = if (reviewOn && feasible) doubleArrayOf(0.25, 0.12, 0.0) else doubleArrayOf(0.0)
        for (sh in shares) {
            val s = simulate(ctx, Mode.BALANCED, sh, passTarget, compressOn, cfg.weekdayMinutes, fill = true)
            if (!feasible || (s.missed.isEmpty() && s.unfinished == 0)) { chosen = s; share = sh; break }
        }
        if (chosen == null) {
            chosen = simulate(ctx, Mode.STRICT, 0.0, passTarget, compressOn, cfg.weekdayMinutes, fill = true)
            share = 0.0; strictFallback = true
        }
        val plan = chosen!!

        // 3) numbers
        val jobsMinutes = included.filter { it.id !in studied }.sumOf { remainingJobMinutes(ctx, it, compressOn) }
        val totalMinutes = included.sumOf { fullJobMinutes(ctx, it, compressOn) }
        val doneMinutes = (totalMinutes - jobsMinutes).coerceAtLeast(0)
        val availR = lessonMinutesAvailable(ctx, today, target, cfg.weekdayMinutes)
        val availE = lessonMinutesAvailable(ctx, today, examDay - 1, cfg.weekdayMinutes)
        val activeDays = (today until examDay).count { d -> capacityToday(ctx, d, cfg.weekdayMinutes) > 0 }
        val weekly = cfg.weekdayMinutes.sumOf { it.coerceAtLeast(0) }
        val neededWeekly = if (feasibleR) weekly else neededWeekly(ctx, target, compressOn)
        val compressedRequired = if (compressOn) jobsMinutes else included.filter { it.id !in studied }.sumOf { remainingJobMinutes(ctx, it, true) }
        val compressedFeasible = if (compressOn) feasible else {
            val s = simulate(ctx, Mode.STRICT, 0.0, examDay - 1, true, cfg.weekdayMinutes, fill = false)
            s.missed.isEmpty() && s.unfinished == 0
        }
        val feas = Feasibility(
            requiredMinutes = jobsMinutes, availableMinutes = availR, availableToExam = availE,
            feasible = feasible, usesReserve = !feasibleR && feasibleE,
            neededWeeklyMinutes = neededWeekly, currentWeeklyMinutes = weekly,
            compressedRequired = compressedRequired, compressedFeasible = compressedFeasible,
            daysLeft = (examDay - today).toInt(), activeDays = activeDays,
        )

        // projection beyond the konkur (same weekly hours) when the pass does not fit
        val projected: Long? = when {
            lessonsDone == lessonsTotal -> today
            plan.unfinished == 0 -> plan.lastFinish
            else -> simulate(ctx, Mode.STRICT, 0.0, passTarget, compressOn, cfg.weekdayMinutes, fill = false, horizon = examDay - 1 + PROJECTION_DAYS, projection = true).let { if (it.unfinished == 0) it.lastFinish else null }
        }

        // warnings
        if (included.isEmpty()) warnings += Warning(Severity.WARN, "هیچ درسی در دور کامل نیست؛ درس‌ها را در «درس‌ها» برگردان.")
        if (weekly <= 0 && st.dayMinutes.values.none { it > 0 }) warnings += Warning(Severity.ERROR, "برای هیچ روزی وقت مطالعه تعریف نشده؛ در تنظیمات ساعت‌های هر روز را بزن.")
        if (!feasible && included.isNotEmpty()) {
            val h = hm(neededWeekly)
            warnings += if (availE >= jobsMinutes && finals.isNotEmpty())
                Warning(Severity.ERROR, "با وقت فعلی، دور کامل با مهلت امتحان‌های نهایی جور نمی‌شود: ${hm(jobsMinutes)} کار مانده و تا کنکور ${hm(availE)} وقت داری، ولی درس‌های نهایی باید زودتر تمام شوند. برای جا شدن، حدود $h در هفته لازم است (الان ${hm(weekly)}).")
            else Warning(Severity.ERROR, "با وقت فعلی دور کامل تا کنکور تمام نمی‌شود: ${hm(jobsMinutes)} کار مانده و تا کنکور ${hm(availE)} وقت داری. برای جا شدن، حدود $h در هفته لازم است (الان ${hm(weekly)}).")
            if (!compressOn && compressedFeasible) warnings += Warning(Severity.WARN, "با «حالت فشرده» (مطالعهٔ خلاصه و کدینگ برای درس‌های کم‌ضریب) دور کامل جا می‌شود.")
        } else if (feasible && !feasibleR) {
            warnings += Warning(Severity.WARN, "دور کامل فقط با استفاده از روزهای آخر (جمع‌بندی) جا می‌شود؛ اگر می‌توانی کمی به ساعت‌ها اضافه کن.")
        }
        if (share < 0.25 && reviewOn && feasible) warnings += Warning(Severity.INFO, "وقت تنگ است: سهم مرورهای فاصله‌دار کم شد تا دور کامل جا شود.")
        if (strictFallback) warnings += Warning(Severity.INFO, "برای رسیدن به همهٔ مهلت‌ها، درس‌ها به ترتیب نزدیک‌ترین مهلت چیده شدند.")
        plan.days.filter { it.overload > 0 && it.day >= today }.take(3).forEach { d ->
            warnings += Warning(Severity.WARN, "روز ${dayLabelShort(d.day)} بیش از وقتت برنامه دارد (${hm(d.overload)} اضافه)؛ درس جابه‌جاشده را به روز دیگری ببر.")
        }
        finals.forEach { w ->
            val deadline = finalDeadline(w, today)
            if (deadline != null) {
                val late = included.filter { it.subjectId == w.subjectId && lessonInFinal(it, w.grade) && it.id !in studied }
                    .count { l -> (plan.finish[l.id] ?: Long.MAX_VALUE) > deadline }
                if (late > 0) warnings += Warning(Severity.ERROR, fa("${subjects[w.subjectId]?.title ?: w.subjectId}: $late درس تا پیش از امتحان نهایی (${dayLabelShort(w.day)}) جا نمی‌شود."))
            }
        }
        cfg.finals.forEach { (key, f) -> if (f.day != null && f.day >= examDay) warnings += Warning(Severity.INFO, "امتحان نهایی ${subjects[finalSubject(key)]?.title ?: key} بعد از کنکور است؛ مهلتش همان کنکور حساب شد.") }

        // subject bars
        val subjProg = inp.subjects.map { s ->
            val ls = inp.lessons.filter { it.subjectId == s.id && isIncluded(it, s, cfg) }
            val excluded = ls.isEmpty()
            val left = ls.filter { it.id !in studied }
            val fd = finals.filter { it.subjectId == s.id }.mapNotNull { finalDeadline(it, today) }.minOrNull()
            val finish = if (left.isEmpty()) null else left.mapNotNull { plan.finish[it.id] }.takeIf { it.size == left.size }?.maxOrNull()
            val meets = left.isEmpty() || (finish != null && finish <= (fd ?: passTarget))
            SubjectProgress(
                s.id, s.title, ls.size, ls.count { it.id in studied }, left.sumOf { remainingJobMinutes(ctx, it, compressOn) },
                excluded, finals.filter { it.subjectId == s.id && it.day > today }.minOfOrNull { it.day }, fd, finish, meets,
            )
        }

        val behind = st.ref.count { (lid, d) -> d < today && lid !in studied && included.any { it.id == lid } }
        val onTrack = feasible && plan.missed.isEmpty() && plan.unfinished == 0 && behind == 0

        return PassPlan(
            today = today, examDay = examDay, targetDay = passTarget, reserveDays = (examDay - 1 - passTarget).toInt(),
            days = plan.days.filter { it.day < examDay }, lessonsTotal = lessonsTotal, lessonsDone = lessonsDone,
            minutesTotal = totalMinutes, minutesDone = doneMinutes.coerceAtMost(totalMinutes), subjects = subjProg,
            projectedFinish = projected, onTrack = onTrack, behindBy = behind, feasibility = feas, warnings = warnings,
            unplaced = plan.unfinished, finishOf = plan.finish, reviewShare = share, strictFallback = strictFallback,
        )
    }

    private fun emptyPlan(ctx: Ctx, warnings: List<Warning>, total: Int, done: Int) = PassPlan(
        ctx.today, ctx.examDay, ctx.examDay - 1, 0, emptyList(), total, done, 0, 0, emptyList(), null, false, 0,
        Feasibility(0, 0, 0, false, false, 0, ctx.cfg.weekdayMinutes.sum(), 0, false, (ctx.examDay - ctx.today).toInt(), 0),
        warnings, 0, emptyMap(), 0.0, false,
    )

    fun lessonInFinal(l: PassLesson, grade: Int): Boolean = grade == 0 || l.grade == grade

    /** Last day a final subject's lessons must be finished: before its فرجه (or the day before the exam when the فرجه has begun). */
    fun finalDeadline(w: FinalWin, today: Long): Long? {
        if (w.day <= today) return null
        val beforeFarje = w.farjeStart - 1
        return if (beforeFarje >= today) beforeFarje else w.day - 1
    }

    private fun testDone(st: PassState, lid: String): Boolean = st.done["T:$lid"]?.let { !it.skipped } == true

    private fun jobCompressed(ctx: Ctx, l: PassLesson, compressOn: Boolean) = compressOn && isLowWeight(ctx.subjects[l.subjectId], ctx.cfg)

    private fun jobStudyMinutes(ctx: Ctx, l: PassLesson, compressOn: Boolean): Int {
        val full = studyMinutes(l, ctx.cfg, ctx.st.durations[l.id])
        return if (jobCompressed(ctx, l, compressOn) && ctx.st.durations[l.id] == null) summaryMinutes(full) else full
    }

    private fun fullJobMinutes(ctx: Ctx, l: PassLesson, compressOn: Boolean): Int =
        jobStudyMinutes(ctx, l, compressOn) + testMinutes(l, jobCompressed(ctx, l, compressOn))

    /** A studied lesson still owes its test: finished in the planner (not marked known / finished in the app), test not done, within 2 days. */
    private fun owesTest(ctx: Ctx, l: PassLesson): Boolean {
        val d = ctx.finishedHere[l.id] ?: return false
        if (l.id in ctx.st.known || l.id in ctx.inp.externalDone) return false
        return !testDone(ctx.st, l.id) && d >= ctx.today - 2
    }

    private fun remainingJobMinutes(ctx: Ctx, l: PassLesson, compressOn: Boolean): Int {
        val comp = jobCompressed(ctx, l, compressOn)
        if (l.id in ctx.studied) return if (owesTest(ctx, l)) testMinutes(l, comp) else 0
        val study = (jobStudyMinutes(ctx, l, compressOn) - (ctx.progress[l.id] ?: 0)).coerceAtLeast(0)
        val test = if (testDone(ctx.st, l.id)) 0 else testMinutes(l, comp)
        return study + test
    }

    /** Lesson minutes available between [from] and [to] (inclusive): day capacity minus فرجه blocks, final-exam days are 0. */
    private fun lessonMinutesAvailable(ctx: Ctx, from: Long, to: Long, weekdays: List<Int>): Int {
        var sum = 0
        var d = from
        while (d <= to) {
            val cap = capacityToday(ctx, d, weekdays)
            val farje = if (ctx.farjeByDay[d].isNullOrEmpty()) 0 else min(cap, max(30, round5(cap * FARJE_SHARE)))
            sum += (cap - farje).coerceAtLeast(0)
            d++
        }
        return sum
    }

    /** Day capacity for planning: 0 on/after the konkur and on a final exam day; today's ticked minutes are taken off. */
    private fun capacityToday(ctx: Ctx, d: Long, weekdays: List<Int>, projection: Boolean = false): Int {
        if (!projection && d >= ctx.examDay) return 0
        if (ctx.finalDays.containsKey(d)) return 0
        val base = (ctx.st.dayMinutes[d] ?: weekdays.getOrElse(weekday(d)) { 0 }).coerceIn(0, 20 * 60)
        if (d == ctx.today) {
            val ticked = ctx.st.done.values.filter { it.day == d && !it.skipped }.sumOf { it.minutes }
            return (base - ticked).coerceAtLeast(0)
        }
        return base
    }

    private fun neededWeekly(ctx: Ctx, target: Long, compressOn: Boolean): Int {
        val base = ctx.cfg.weekdayMinutes
        val sum = base.sum()
        fun ok(k: Double): Boolean {
            val wd = if (sum <= 0) List(7) { (k * 60).roundToInt() } else base.map { (it * k).roundToInt() }
            val s = simulate(ctx, Mode.STRICT, 0.0, target, compressOn, wd, fill = false)
            return s.missed.isEmpty() && s.unfinished == 0
        }
        // upper bound: 20 hours a day
        var lo = 1.0; var hi = if (sum <= 0) 20.0 else (7 * 20 * 60.0 / sum)
        if (!ok(hi)) return -1
        repeat(18) { val mid = (lo + hi) / 2; if (ok(mid)) hi = mid else lo = mid }
        val weekly = if (sum <= 0) (hi * 60 * 7) else sum * hi
        return (ceil(weekly / 15.0) * 15).toInt()
    }

    // ------------------------------------------------------------------ simulation

    private fun simulate(
        ctx: Ctx, mode: Mode, reviewShare: Double, konkurDeadline: Long, compressOn: Boolean, weekdays: List<Int>,
        fill: Boolean, horizon: Long = ctx.examDay - 1, projection: Boolean = false,
    ): Sim {
        val cfg = ctx.cfg
        val st = ctx.st
        val today = ctx.today

        // jobs
        val jobs = ArrayList<Job>()
        val finalsBySubject = ctx.finals.groupBy { it.subjectId }
        for (l in ctx.included) {
            if (l.id in ctx.studied && !owesTest(ctx, l)) continue
            val s = ctx.subjects[l.subjectId] ?: continue
            val comp = jobCompressed(ctx, l, compressOn)
            val total = jobStudyMinutes(ctx, l, compressOn)
            val rem = if (l.id in ctx.studied) 0 else (total - (ctx.progress[l.id] ?: 0)).coerceAtLeast(0)
            val fd = finalsBySubject[l.subjectId].orEmpty().filter { lessonInFinal(l, it.grade) }.mapNotNull { finalDeadline(it, today) }.minOrNull()
            val deadline = min(fd ?: konkurDeadline, konkurDeadline)
            val pin = st.pins[l.id]?.takeIf { it >= today }
            val nb = max(today, st.notBefore[l.id] ?: today)
            val parts = max(1, ceil(total.toDouble() / cfg.sessionMax.coerceIn(20, 180)).toInt())
            val partsDone = if (total <= 0) 0 else ((ctx.progress[l.id] ?: 0) * parts / total).coerceIn(0, parts)
            jobs += Job(l, s, total, rem, !testDone(st, l.id), testMinutes(l, comp), comp, deadline, nb, pin, l.id in st.locks, parts, partsDone, (ctx.progress[l.id] ?: 0) > 0)
        }
        val byLesson = jobs.associateBy { it.lesson.id }

        // subject queues (deadline, book order); pinned jobs leave the queue and wait for their day
        val queues = LinkedHashMap<String, ArrayDeque<Job>>()
        jobs.filter { it.pinDay == null }.sortedWith(compareBy({ it.subject.id }, { it.deadline }, { it.lesson.order }, { it.lesson.id }))
            .forEach { j -> queues.getOrPut(j.subject.id) { ArrayDeque() }.add(j) }
        val subjectTotal = HashMap<String, Int>()
        val subjectServed = HashMap<String, Double>()
        ctx.included.forEach { l ->
            subjectTotal[l.subjectId] = (subjectTotal[l.subjectId] ?: 0) + fullJobMinutes(ctx, l, compressOn)
            val doneM = fullJobMinutes(ctx, l, compressOn) - remainingJobMinutes(ctx, l, compressOn)
            subjectServed[l.subjectId] = (subjectServed[l.subjectId] ?: 0.0) + doneM
        }
        val weights = ctx.subjects.mapValues { weight(it.value, cfg) }

        // remaining minutes per deadline (for the balanced mode's urgency test)
        val remByDeadline = java.util.TreeMap<Long, Int>()
        jobs.forEach { j -> remByDeadline[j.deadline] = (remByDeadline[j.deadline] ?: 0) + j.remaining }

        // reviews owed for lessons already studied (finished in the last 10 days)
        val revs = ArrayList<Rev>()
        fun addReviews(l: PassLesson, d0: Long) {
            if (!cfg.reviews) return
            val study = studyMinutes(l, cfg, st.durations[l.id])
            REVIEW_GAPS.forEachIndexed { i, g ->
                val k = i + 1
                val key = "R$k:${l.id}"
                if (st.done[key] == null) revs += Rev(key, l.id, l.subjectId, d0 + g, reviewMinutes(study, k), k)
            }
        }
        ctx.included.forEach { l -> ctx.studied[l.id]?.let { d0 -> if (d0 >= today - 10) addReviews(l, d0) } }

        // lesson capacity estimate per day (for urgency), prefix sums from today
        val span = (horizon - today + 1).coerceAtLeast(1).toInt()
        val prefix = LongArray(span + 1)
        for (i in 0 until span) {
            val d = today + i
            val cap = capacityToday(ctx, d, weekdays, projection)
            val farje = if (ctx.farjeByDay[d].isNullOrEmpty()) 0 else min(cap, max(30, round5(cap * FARJE_SHARE)))
            prefix[i + 1] = prefix[i] + ((cap - farje) * (1.0 - reviewShare)).toLong()
        }
        fun availBetween(a: Long, b: Long): Long {
            val i = (a - today).toInt().coerceIn(0, span); val k = (b - today + 1).toInt().coerceIn(0, span)
            return if (k <= i) 0 else prefix[k] - prefix[i]
        }

        val frozen = st.frozen?.takeIf { it.day == today }
        val days = ArrayList<DayPlan>()
        var carry: Job? = null
        val missed = ArrayList<String>()
        var lastFinish: Long? = null
        var placedLessonMinutes = 0
        var secondTurn = HashMap<String, Double>()

        fun finishJob(j: Job, d: Long) {
            j.finishDay = d
            lastFinish = max(lastFinish ?: d, d)
            if (d > j.deadline) missed += j.lesson.id
        }

        var day = today
        while (day <= horizon) {
            val wd = weekday(day)
            val sessions = ArrayList<Session>()
            var cap = capacityToday(ctx, day, weekdays, projection)
            var used = 0
            val isFrozen = frozen != null && day == today

            if (day == today) {
                // sessions ticked today come first (done), whatever is frozen
                st.done.entries.filter { it.value.day == today }.sortedBy { it.key }.forEach { (k, r) ->
                    if (frozen?.sessions?.any { it.key == k } == true) return@forEach
                    sessions += Session(k, r.kind, today, r.minutes, r.lessonId, ctx.inp.lessons.firstOrNull { it.id == r.lessonId }?.subjectId ?: subjectOfKey(k))
                }
            }
            if (isFrozen) {
                // today's frozen sessions: they are today's plan; their work is taken off the jobs
                frozen!!.sessions.forEach { s ->
                    val rec = st.done[s.key]
                    val isDone = rec != null && !rec.skipped
                    val skipped = rec?.skipped == true && rec.day == today
                    val j = byLesson[s.lessonId]
                    val stillIn = s.lessonId.isEmpty() || j != null || isDone || ctx.included.any { it.id == s.lessonId }
                    if (!stillIn) return@forEach
                    sessions += s
                    if (isDone || skipped) return@forEach
                    when (s.kind) {
                        SKind.STUDY, SKind.SUMMARY -> if (j != null) {
                            j.remStudy = (j.remStudy - s.minutes).coerceAtLeast(0); j.started = true; j.partsDone++
                            remByDeadline[j.deadline] = (remByDeadline[j.deadline] ?: 0) - s.minutes
                            if (j.remStudy == 0) j.studyEndDay = today
                        }
                        SKind.TEST -> if (j != null && j.testPending) { j.testPending = false; remByDeadline[j.deadline] = (remByDeadline[j.deadline] ?: 0) - j.testMin }
                        SKind.REVIEW -> revs.removeAll { it.key == s.key }
                        else -> {}
                    }
                    if (j != null && j.done && j.finishDay == null) finishJob(j, today)
                }
                jobs.filter { it.done && it.finishDay == null }.forEach { finishJob(it, today) }
                // a lesson whose study ended today gets its reviews
                jobs.filter { it.studyEndDay == today }.forEach { addReviews(it.lesson, today) }
                // keep their queues consistent
                queues.values.forEach { q -> q.removeAll { it.done } }
                if (carry?.done == true) carry = null
                days += DayPlan(day, wd, capacityOf(cfg, st, day), sessions.distinctBy { it.key }, ctx.finalDays[day].orEmpty(), frozen = true)
                day++
                continue
            }

            fun place(s: Session) { sessions += s; used += s.minutes }
            fun free() = (cap - used).coerceAtLeast(0)

            fun placeStudyPart(j: Job, minutes: Int, pinned: Boolean) {
                val m = min(minutes, j.remStudy)
                if (m <= 0) return
                j.partsDone = min(j.parts, j.partsDone + 1)
                j.seq = max(j.seq, j.partsDone - 1) + 1
                j.remStudy -= m
                j.started = true
                val finishes = j.remStudy <= 0
                val shown = min(j.seq, max(j.parts, j.seq))
                place(
                    Session(
                        "${if (j.compressed) "Z" else "S"}:${j.lesson.id}:$day:${j.seq}", if (j.compressed) SKind.SUMMARY else SKind.STUDY, day, m,
                        j.lesson.id, j.subject.id, part = shown, parts = if (finishes) max(j.parts, shown) else max(j.parts, shown + 1),
                        finishesLesson = finishes, pinned = pinned, locked = j.locked,
                    )
                )
                remByDeadline[j.deadline] = (remByDeadline[j.deadline] ?: 0) - m
                placedLessonMinutes += m
                if (finishes) { j.studyEndDay = day; addReviews(j.lesson, day) }
            }
            fun placeTest(j: Job, pinned: Boolean) {
                j.testPending = false
                place(Session("T:${j.lesson.id}", SKind.TEST, day, j.testMin, j.lesson.id, j.subject.id, pinned = pinned, locked = j.locked, questions = testQuestions(j.lesson)))
                remByDeadline[j.deadline] = (remByDeadline[j.deadline] ?: 0) - j.testMin
                placedLessonMinutes += j.testMin
            }
            fun partLen(j: Job): Int = ceil(j.studyTotal.toDouble() / j.parts).toInt().coerceAtLeast(10)

            // 1) pinned lessons of this day: all of their remaining work, even beyond capacity (overload warning)
            jobs.filter { it.pinDay == day && !it.done }.sortedBy { it.lesson.id }.forEach { j ->
                while (j.remStudy > 0) placeStudyPart(j, partLen(j), true)
                if (j.testPending) placeTest(j, true)
                finishJob(j, day)
            }

            // 2) فرجه: the days right before a final exam keep a block for that subject
            ctx.farjeByDay[day]?.forEach { sid ->
                if (free() >= 15) {
                    val m = min(free(), max(30, round5(cap * FARJE_SHARE)))
                    place(Session("F:$sid:$day", SKind.FARJE, day, m, subjectId = sid))
                }
            }

            // 3) due reviews (a share of the day)
            if (reviewShare > 0 && cap > 0) {
                var budget = (cap * reviewShare).toInt()
                revs.removeAll { r -> if (r.due < day - REVIEW_STALE) true else false }
                val due = revs.filter { it.due <= day }.sortedWith(compareBy({ it.due }, { it.key }))
                for (r in due) {
                    if (r.minutes <= budget && r.minutes <= free()) {
                        place(Session(r.key, SKind.REVIEW, day, r.minutes, r.lessonId, r.subjectId, part = r.k))
                        budget -= r.minutes
                        revs.remove(r)
                    }
                }
            }

            // 4) lesson work
            fun available(j: Job) = j.notBefore <= day && !j.done
            fun heads(): List<Job> = queues.values.mapNotNull { q -> q.firstOrNull()?.takeIf { available(it) } }
            fun balancedKey(j: Job): Double {
                val tot = (subjectTotal[j.subject.id] ?: 1).coerceAtLeast(1)
                val ratio = (subjectServed[j.subject.id] ?: 0.0) / tot
                var w = weights[j.subject.id] ?: 1.0
                if (j.deadline < konkurDeadline) {
                    val req = remByDeadline.headMap(j.deadline, true).values.sum().toDouble()
                    val av = availBetween(day, j.deadline).toDouble().coerceAtLeast(1.0)
                    w *= 1.0 + 2.0 * (req / av).coerceAtMost(1.5)
                }
                return ratio / w
            }
            fun pick(): Job? {
                val hs = heads()
                if (hs.isEmpty()) return null
                if (mode == Mode.STRICT) return hs.minWithOrNull(compareBy<Job>({ it.deadline }, { balancedKey(it) }, { it.subject.id }))
                // urgent deadlines first: remaining work up to D is ≥ 85 % of the lesson time left up to D
                for ((d, _) in remByDeadline) {
                    if (d >= konkurDeadline) break
                    val req = remByDeadline.headMap(d, true).values.sum().toLong()
                    if (req <= 0) continue
                    if (req >= 0.85 * availBetween(day, d)) {
                        val urgent = hs.filter { it.deadline <= d }
                        if (urgent.isNotEmpty()) return urgent.minWithOrNull(compareBy<Job>({ it.deadline }, { balancedKey(it) }, { it.subject.id }))
                    }
                }
                return hs.minWithOrNull(compareBy<Job>({ balancedKey(it) }, { it.deadline }, { it.subject.id }))
            }

            var guard = 0
            while (guard++ < 400) {
                val j = carry?.takeIf { available(it) } ?: pick() ?: break
                if (j.remStudy > 0) {
                    var seg = min(partLen(j), j.remStudy)
                    val f = free()
                    // never leave a crumb (< 15 minutes) of a lesson for another session
                    if (j.remStudy - seg in 1..14 && j.remStudy <= f) seg = j.remStudy
                    when {
                        seg <= f -> placeStudyPart(j, seg, false)
                        f >= MIN_PART && j.remStudy - f >= MIN_TAIL -> placeStudyPart(j, f, false)
                        else -> { if (j.started) carry = j; break }
                    }
                    subjectServed[j.subject.id] = (subjectServed[j.subject.id] ?: 0.0) + min(seg, f)
                    if (j.remStudy > 0) { carry = j; if (free() < MIN_PART) break else continue }
                }
                if (j.testPending) {
                    if (j.testMin <= free()) {
                        placeTest(j, false)
                        subjectServed[j.subject.id] = (subjectServed[j.subject.id] ?: 0.0) + j.testMin
                    } else { carry = j; break }
                }
                if (j.done) {
                    finishJob(j, day)
                    queues[j.subject.id]?.remove(j)
                    if (carry === j) carry = null
                }
            }

            // 5) the pass is over (in the plan): second-pass reviews and mocks fill the rest
            val allDone = jobs.all { it.done }
            if (fill && allDone && !projection && day < ctx.examDay && free() >= 25) {
                if (wd == 6 && ctx.examDay - day <= 45 && free() >= MOCK_MINUTES) place(Session("M:$day", SKind.MOCK, day, MOCK_MINUTES))
                var i = 0
                val cands = ctx.subjects.values.filter { s -> ctx.included.any { it.subjectId == s.id } }.sortedBy { it.id }
                while (free() >= 25 && cands.isNotEmpty() && i < 12) {
                    val s = cands.minWithOrNull(compareBy<PassSubject>({ (secondTurn[it.id] ?: 0.0) / (weights[it.id] ?: 1.0) }, { it.id }))!!
                    val m = min(SECOND_BLOCK, free())
                    place(Session("X:${s.id}:$day:${++i}", SKind.SECOND, day, m, subjectId = s.id))
                    secondTurn[s.id] = (secondTurn[s.id] ?: 0.0) + m
                }
            }

            if (!projection || day < ctx.examDay) days += DayPlan(day, wd, capacityOf(cfg, st, day).let { if (day >= ctx.examDay || ctx.finalDays.containsKey(day)) 0 else it }, sessions, ctx.finalDays[day].orEmpty())
            if (projection && jobs.all { it.done }) break
            day++
        }
        val unfinished = jobs.count { !it.done }
        jobs.filter { !it.done }.forEach { missed += it.lesson.id }
        return Sim(days, jobs.mapNotNull { j -> j.finishDay?.let { j.lesson.id to it } }.toMap(), jobs.mapNotNull { j -> j.studyEndDay?.let { j.lesson.id to it } }.toMap(), unfinished, missed.distinct(), lastFinish, placedLessonMinutes)
    }

    private fun subjectOfKey(k: String): String = when {
        k.startsWith("F:") || k.startsWith("X:") -> k.split(':').getOrElse(1) { "" }
        else -> ""
    }

    // ------------------------------------------------------------------ labels (Persian)

    fun hm(minutes: Int): String {
        if (minutes < 0) return "نامشخص"
        val h = minutes / 60; val m = minutes % 60
        val s = when { h == 0 -> "$m دقیقه"; m == 0 -> "$h ساعت"; else -> "$h ساعت و $m دقیقه" }
        return fa(s)
    }

    fun fa(s: String): String = buildString { for (c in s) append(if (c in '0'..'9') '۰' + (c - '0') else c) }

    fun dayLabelShort(day: Long): String {
        val d = java.time.LocalDate.ofEpochDay(day)
        val j = ir.konkur.planner.m28.Jalali.of(d)
        return fa("${j[2]} ${ir.konkur.planner.m28.Jalali.monthNames[j[1] - 1]}")
    }
}
