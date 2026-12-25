package ir.konkur.engine

import kotlinx.serialization.Serializable
import java.time.LocalDate
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * v13.2 «همه چیز در بودجه‌ی وقت» (the user 2026-12-07): the whole year as ONE capacity problem — five passes with a coverage target
 * per pass, the lesson tests after every pass, spaced review (+1/+3/+7/+21) and a weekly review block, a weekly full mock
 * (آزمون جامع), and the نهایی work (تشریحی practice per lesson, past نهایی papers in a prep phase before each exam, the exam
 * eve). Every number is in [CapacityConfig] so the app can show and change it.
 *
 * Model: minutes per study day (the planner's own day budgets, + [extra] minutes on every study day). Fixed items (mock, mock
 * analysis the next day, exam eve, due reviews, weekly review) are placed first on their day; the flexible work (pass reading,
 * pass test, تشریحی, past papers) gets latest-finish deadlines from a backward schedule over the capacity left, then is placed
 * earliest-deadline-first day by day (release: pass k ≥ gap days after pass k−1, the test ≥ [CapacityConfig.testDelayDays]
 * after its reading, prerequisites first — a prerequisite is relaxed only when the lesson's deadline has come, and logged).
 * Later passes take the highest-value lessons: coefficient × lesson weight (its share of the subject's questions) × weakness
 * (+ a boost for lessons of نهایی books), so the lessons skipped in passes 2–5 are the lowest-value ones.
 *
 * Feasible = every selected lesson pass (reading + test) done by its end, every نهایی item before its exam, every mock, eve,
 * review (within [CapacityConfig.reviewSlackDays]) and weekly review placed. [solve] reports (a) at the user's minutes: the largest
 * uniform share f of the pass-2..5 targets that is feasible (pass 1 stays the full floor) and the passes achieved, (b) the exact
 * minimum extra minutes per study day for all targets (binary search on this scheduler, 1′ resolution, verified: X is feasible
 * and X − 1 is not), (c) the time split study / test / review / نهایی.
 * HEURISTIC defaults are planning choices, not research; they are all editable.
 */
@Serializable
data class CapacityConfig(
    /** share of the lessons in each pass (pass 1 = every lesson) — the user: 100/95/90/85; pass 5 = 80 % is an assumption */
    val passTargets: List<Double> = listOf(1.0, 0.95, 0.90, 0.85, 0.80),
    /** reading time of pass k as a share of the pass-1 reading at the floors (catalog multipliers 0.40/0.20/0.10; pass 5 assumed 0.08) */
    val passReadShare: List<Double> = listOf(1.0, 0.40, 0.20, 0.10, 0.08),
    /** HEURISTIC: lesson-test questions after each pass (more in the later passes; ≈ 46 per lesson in the year) */
    val testsPerLesson: List<Int> = listOf(6, 8, 10, 10, 12),
    /** HEURISTIC: minutes per question (practice pace; 0 = the subject's learning pace from the catalog) and analysis time as a
     *  share of the test time (< 0 = the catalog's ratio) */
    val minutesPerTest: Double = 1.5,
    val analysisShare: Double = 0.5,
    /** HEURISTIC: a نهایی-only lesson (فارسی، دینی، زبان، سلامت …) has no Konkur test: تشریحی practice minutes after each pass */
    val finalOnlyPracticeMinutes: List<Int> = listOf(15, 10, 10, 8, 8),
    /** days between a lesson's pass k−1 and pass k (k = 2..5): preferred, and the minimum when the deadline has come */
    val passGapPreferred: List<Int> = listOf(7, 14, 21, 21),
    val passGapMin: List<Int> = listOf(2, 4, 7, 7),
    /** the test of a pass comes this many days after its reading */
    val testDelayDays: Int = 1,
    /** spaced review offsets (days) after the reading of pass k (the user: +1/+3/+7/+21 of each studied lesson); the next pass and
     *  its test are the later reviews (add offsets here for passes 2..5 if wanted) */
    val reviewOffsets: List<List<Int>> = listOf(listOf(1, 3, 7, 21), emptyList(), emptyList(), emptyList(), emptyList()),
    /** HEURISTIC: one short active review (recall + a few questions) */
    val reviewMinutes: Int = 8,
    /** a review may be placed up to this many days after it is due */
    val reviewSlackDays: Int = 2,
    val weeklyReviewMinutes: Int = 60,
    /** 1 = Saturday … 7 = Friday; 0 = the profile's weekly review day (the day before when that is the mock day) */
    val weeklyReviewWeekday: Int = 0,
    /** weekly full mock (آزمون جامع): exam minutes on [mockWeekday], analysis the next day; from [mockFromJalali] or [mockFromWeeks] weeks after the start */
    val mockMinutes: Int = 210,
    val mockAnalysisMinutes: Int = 90,
    val mockWeekday: Int = 7,
    val mockFromJalali: String? = null,
    val mockFromWeeks: Int = 4,
    /** no mock from the day before the first نهایی exam to the day after the last one */
    val mockPauseDuringNahaei: Boolean = true,
    /** نهایی: تشریحی practice per lesson of a نهایی book (after its pass-1 test), past papers in the prep phase, the exam eve */
    val nahaeiDescriptivePerLesson: Int = 15,
    val nahaeiPrepDays: Int = 14,
    val nahaeiPastPapers: Int = 3,
    val nahaeiPaperMinutes: Int = 120,
    val nahaeiEveMinutes: Int = 90,
    /** share of an exam day's budget left for study */
    val examDayShare: Double = 0.5,
    /** bookId → "1406/03/05"; empty = PlanSettings.finalExamDates, else spread over the نهایی window (not official) */
    val nahaeiExamDates: Map<String, String> = emptyMap(),
    /** the passes end this many days before the Konkur (the last days are تورق) */
    val passesEndDaysBeforeKonkur: Int = 14,
    /** Konkur coefficients 1405 انسانی (the user): ادبیات 8، ریاضی 6، عربی 5، تاریخ و جغرافیا 5، جامعه‌شناسی 5، فلسفه و منطق 5، اقتصاد 2، روان‌شناسی 2 */
    val coefficients: Map<String, Double> = mapOf("literature" to 8.0, "math" to 6.0, "arabic" to 5.0, "history" to 5.0, "geography" to 5.0,
        "sociology" to 5.0, "philosophy_logic" to 5.0, "economy" to 2.0, "psychology" to 2.0),
    /** HEURISTIC: value weight of a نهایی-only subject (فارسی، دینی، زبان …) and of a Farhangian-only subject in the later passes */
    val finalOnlyCoefficient: Double = 3.0,
    val farhangianCoefficient: Double = 2.0,
    /** HEURISTIC: value boost of a lesson of a نهایی book (the نهایی is 60 % of the score) */
    val nahaeiBookBoost: Double = 0.25,
    /** HEURISTIC: weakness multiplier by level */
    val weakness: Map<String, Double> = mapOf("ZERO" to 1.5, "VERY_WEAK" to 1.35, "WEAK" to 1.2, "MEDIUM" to 1.0, "GOOD" to 0.85, "EXCELLENT" to 0.7),
    val readFloorMinutes: Double = 5.0,
    /** smallest piece of flexible work placed on a day (a job's last piece may be shorter) */
    val minChunk: Int = 15,
    val maxExtra: Int = 600
)

/** one lesson as the capacity plan sees it (pass-1 minutes at the floors, from the planner's catalog) */
data class CapLesson(
    val key: String, val subjectId: String, val bookId: String, val grade: Int, val n: Int, val title: String,
    val readMinutes: Double, val perTest: Double, val analysis: Double, val weight: Double, val level: Level,
    val finalOnly: Boolean, val nahaeiBook: Boolean, val farhangian: Boolean, val order: Int, val prereqs: List<String>
)

@Serializable
data class CapacityReport(
    val lessons: Int,
    val passTargets: List<Double>,
    /** at the user's minutes: share f of the pass-2..5 targets that fits, lessons planned and achieved per pass, achieved % */
    val coverageShare: Double,
    /** share of the lessons each pass covers at the student's minutes (≤ its target) */
    val passShares: List<Double> = emptyList(),
    val passPlanned: List<Int>,
    val passDone: List<Int>,
    val passPct: List<Double>,
    val feasible: Boolean,
    /** exact minimum extra minutes per study day for ALL targets (0 = fits); verified feasible, and one minute less is not */
    val minExtraPerDay: Int,
    val extraVerified: Boolean,
    val extraMinusOneFails: Boolean,
    val studyDays: Int,
    val budgetMinutes: Int,
    /** minutes by category at the user's minutes and with the extra applied: study, test, review, nahaei, idle */
    val split: Map<String, Int>,
    val splitWithExtra: Map<String, Int>,
    /** the work the full targets need, by category */
    val need: Map<String, Int>,
    val examDates: Map<String, String>,
    val examDatesOfficial: Boolean,
    /** per pass 2..5: the lowest-value lessons left out (first few) */
    val skipped: List<List<String>>,
    val prereqRelaxed: Int,
    val missed: List<String>,
    val notes: List<String>
)

object CapacityPlan {
    const val STUDY = "study"; const val TEST = "test"; const val REVIEW = "review"; const val NAHAEI = "nahaei"; const val IDLE = "idle"

    /** a day of the plan: date, budget, items (kind, label, minutes) */
    data class Item(val kind: String, val cat: String, val ref: String, val pass: Int, val minutes: Int)
    data class Day(val day: Long, val budget: Int, val items: List<Item>)

    class Input(
        val start: Long, val konkur: Long, val budgets: LongArray /*per day from start*/, val lessons: List<CapLesson>,
        val examDates: Map<String, Long>, val examOfficial: Boolean, val weeklyReviewDay: Int, val cfg: CapacityConfig
    )

    private class Job(val id: String, val kind: Int, val cat: String, val lesson: CapLesson?, val pass: Int, val minutes: Double, val end: Long, val release: Long, val order: Int) {
        val preds = ArrayList<Triple<Job, Int, Int>>()
        val succs = ArrayList<Triple<Job, Int, Int>>()
        var dl = Long.MAX_VALUE
        var rem = 0.0
        var doneDay = Long.MIN_VALUE
        var relaxed = false
        val done get() = doneDay != Long.MIN_VALUE
    }

    /** [passOk]: every selected lesson pass (reading + test) on time; [feasible]: that AND every نهایی item, mock, eve, review */
    class Sim(val feasible: Boolean, val passOk: Boolean, val passDone: List<Int>, val passPlanned: List<Int>, val split: Map<String, Int>, val missed: List<String>,
              val relaxed: Int, val days: List<Day>?, val skipped: List<List<String>>, val need: Map<String, Int>)

    fun value(l: CapLesson, meanW: Map<String, Double>, cfg: CapacityConfig): Double {
        val coef = cfg.coefficients[l.subjectId] ?: if (l.farhangian) cfg.farhangianCoefficient else if (l.finalOnly) cfg.finalOnlyCoefficient else 1.0
        val w = (l.weight / (meanW[l.subjectId] ?: 1.0).coerceAtLeast(1e-6)).coerceIn(0.2, 5.0)
        val weak = cfg.weakness[l.level.name] ?: 1.0
        return coef * w * weak * (if (l.nahaeiBook) 1 + cfg.nahaeiBookBoost else 1.0)
    }

    private fun weekday(day: Long): Int = Fa.WEEK.indexOf(LocalDate.ofEpochDay(day).dayOfWeek) + 1

    /** the lessons of pass k (k ≥ 2): the top ⌈share × N⌉ by value; pass 1 = all */
    fun selection(lessons: List<CapLesson>, cfg: CapacityConfig, f: Double): List<Set<String>> =
        selectionShares(lessons, cfg, cfg.passTargets.mapIndexed { k, t -> if (k == 0) 1.0 else t * f })

    /** the lessons of each pass for explicit shares (pass 1 always every lesson; nested by value) */
    fun selectionShares(lessons: List<CapLesson>, cfg: CapacityConfig, shares: List<Double>): List<Set<String>> {
        val meanW = lessons.groupBy { it.subjectId }.mapValues { e -> e.value.map { it.weight }.average().takeIf { !it.isNaN() && it > 0 } ?: 1.0 }
        val ranked = lessons.sortedWith(compareByDescending<CapLesson> { value(it, meanW, cfg) }.thenBy { it.order })
        return cfg.passTargets.indices.map { k ->
            val share = if (k == 0) 1.0 else shares.getOrElse(k) { 0.0 }.coerceIn(0.0, 1.0)
            ranked.take(ceil(share * lessons.size - 1e-9).toInt().coerceIn(0, lessons.size)).map { it.key }.toSet()
        }
    }

    fun simulate(inp: Input, extra: Int, f: Double, keepDays: Boolean = false): Sim =
        simulateShares(inp, extra, inp.cfg.passTargets.mapIndexed { k, t -> if (k == 0) 1.0 else t * f }, keepDays)

    fun simulateShares(inp: Input, extra: Int, shares: List<Double>, keepDays: Boolean = false): Sim {
        val cfg = inp.cfg
        val P = cfg.passTargets.size
        val n = inp.budgets.size
        val passEnd = inp.konkur - cfg.passesEndDaysBeforeKonkur
        val lastWork = inp.konkur - 3
        val sel = selectionShares(inp.lessons, cfg, shares)
        val jobs = ArrayList<Job>()
        val readJob = HashMap<String, Job>()
        fun testMin(l: CapLesson, k: Int): Double {
            if (l.finalOnly) return cfg.finalOnlyPracticeMinutes.getOrElse(k - 1) { cfg.finalOnlyPracticeMinutes.lastOrNull() ?: 0 }.toDouble()
            val per = if (cfg.minutesPerTest > 0) cfg.minutesPerTest else l.perTest
            val an = if (cfg.analysisShare >= 0) cfg.analysisShare else l.analysis
            return cfg.testsPerLesson.getOrElse(k - 1) { cfg.testsPerLesson.last() } * per * (1 + an)
        }
        val byKey = inp.lessons.associateBy { it.key }
        for (l in inp.lessons) {
            val exam = if (l.nahaeiBook) inp.examDates[l.bookId] else null
            val end = if (l.finalOnly && exam != null) exam - 1 else passEnd
            var prevR: Job? = null
            for (k in 1..P) {
                if (l.key !in sel[k - 1]) break
                val r = Job("R:${l.key}:$k", 0, STUDY, l, k, max(cfg.readFloorMinutes, l.readMinutes * cfg.passReadShare.getOrElse(k - 1) { 0.05 }), end, inp.start, l.order)
                val t = Job("T:${l.key}:$k", 1, if (l.finalOnly) NAHAEI else TEST, l, k, testMin(l, k), end, inp.start, l.order)
                link(r, t, cfg.testDelayDays, cfg.testDelayDays)
                if (prevR != null) link(prevR, r, cfg.passGapPreferred.getOrElse(k - 2) { 21 }, cfg.passGapMin.getOrElse(k - 2) { 7 })
                jobs += r; jobs += t; readJob["${l.key}:$k"] = r; prevR = r
                if (k == 1 && exam != null && cfg.nahaeiDescriptivePerLesson > 0)
                    jobs += Job("D:${l.key}", 2, NAHAEI, l, 1, cfg.nahaeiDescriptivePerLesson.toDouble(), exam - 1, inp.start, l.order).also { link(t, it, 0, 0) }
            }
        }
        // pass-1 order: prerequisites and the book's own lesson order (no edge that would close a cycle)
        val r1 = inp.lessons.mapNotNull { l -> readJob["${l.key}:1"]?.let { l to it } }
        r1.groupBy { it.first.bookId }.values.forEach { g -> g.sortedBy { it.first.order }.zipWithNext { a, b -> link(a.second, b.second, 0, 0) } }
        for ((l, j) in r1) for (p in l.prereqs) { val pj = readJob["$p:1"] ?: continue; if (byKey.containsKey(p) && !reaches(j, pj)) link(pj, j, 0, 0) }
        // past نهایی papers in the prep phase of each book
        for ((b, ex) in inp.examDates) for (i in 1..cfg.nahaeiPastPapers)
            jobs += Job("P:$b:$i", 3, NAHAEI, null, 0, cfg.nahaeiPaperMinutes.toDouble(), ex - 1, max(inp.start, ex - cfg.nahaeiPrepDays), 0)
        // fixed items per day
        val fixed = DoubleArray(n)
        val examDays = inp.examDates.values.toSet()
        val mockFrom = JalaliDate.parseOrNull(cfg.mockFromJalali)?.toEpochDay() ?: (inp.start + 7L * cfg.mockFromWeeks)
        val wrDay = if (cfg.weeklyReviewWeekday in 1..7) cfg.weeklyReviewWeekday
            else inp.weeklyReviewDay.let { if (it == cfg.mockWeekday) (if (it == 1) 7 else it - 1) else it }
        fun budget(i: Int): Double { val d = inp.start + i; val b = inp.budgets[i]; if (b <= 0 || d >= inp.konkur - 2) return 0.0
            return (b + extra) * (if (d in examDays) cfg.examDayShare else 1.0) }
        val pause = if (cfg.mockPauseDuringNahaei && examDays.isNotEmpty()) (examDays.min() - 1)..(examDays.max() + 1) else LongRange.EMPTY
        fun mockDay(d: Long) = d >= mockFrom && d < inp.konkur - 3 && weekday(d) == cfg.mockWeekday && d !in examDays && d !in pause
        for (i in 0 until n) { val d = inp.start + i
            if (mockDay(d)) fixed[i] += cfg.mockMinutes.toDouble()
            if (i > 0 && mockDay(d - 1)) fixed[i] += cfg.mockAnalysisMinutes.toDouble()
            if (weekday(d) == wrDay && d >= inp.start + 7 && d < inp.konkur - 3 && d !in examDays) fixed[i] += cfg.weeklyReviewMinutes.toDouble()
            if (d + 1 in examDays) fixed[i] += cfg.nahaeiEveMinutes.toDouble()
        }
        // reviews: estimated spread for the deadlines, placed exactly in the day loop
        val reviewEst = sel.indices.sumOf { k -> sel[k].size * cfg.reviewOffsets.getOrElse(k) { emptyList() }.size } * cfg.reviewMinutes.toDouble()
        val spreadDays = (0 until n).count { budget(it) > 0 && inp.start + it >= inp.start + 2 }.coerceAtLeast(1)
        val cap = DoubleArray(n) { i -> max(0.0, budget(i) - fixed[i] - (if (budget(i) > 0) reviewEst / spreadDays else 0.0)) }
        alap(inp.start, cap, jobs)
        // ---- forward: earliest deadline first ----
        for (j in jobs) j.rem = j.minutes
        val split = HashMap<String, Double>()
        fun add(cat: String, m: Double) { split[cat] = (split[cat] ?: 0.0) + m }
        val missed = ArrayList<String>()
        data class Rv(val due: Long, val ref: String)
        val reviews = ArrayList<Rv>()
        val open = ArrayList(jobs)
        val dayOut = if (keepDays) ArrayList<Day>() else null
        var relaxed = 0
        fun eligible(j: Job, d: Long): Boolean {
            if (d < j.release) return false
            for ((p, gp, gm) in j.preds) {
                if (!p.done) {
                    // a prerequisite / earlier lesson of pass 1 is relaxed only when this lesson's deadline has come
                    if (j.kind == 0 && j.pass == 1 && p.kind == 0 && p.pass == 1 && d >= j.dl) { if (!j.relaxed) { j.relaxed = true; relaxed++ }; continue }
                    return false
                }
                val g = if (j.dl - d <= 3) gm else gp
                if (d - p.doneDay < g) return false
            }
            return true
        }
        for (i in 0 until n) {
            val d = inp.start + i
            var room = budget(i)
            val items = if (keepDays) ArrayList<Item>() else null
            if (room <= 0) { dayOut?.add(Day(d, 0, emptyList())); continue }
            fun fix(cat: String, label: String, m: Int) {
                if (room + 1e-6 >= m) { room -= m; add(cat, m.toDouble()); items?.add(Item(label, cat, label, 0, m)) } else missed += "${JalaliDate.ofEpochDay(d).toIso()} $label"
            }
            if (mockDay(d)) fix(TEST, "mock", cfg.mockMinutes)
            if (mockDay(d - 1)) fix(TEST, "mockAnalysis", cfg.mockAnalysisMinutes)
            // the eve of an exam that is itself an exam day keeps what its half day holds (≥ 30′)
            if (d + 1 in examDays) { if (d in examDays && room < cfg.nahaeiEveMinutes && room >= 30) fix(NAHAEI, "eve", room.toInt()) else fix(NAHAEI, "eve", cfg.nahaeiEveMinutes) }
            if (weekday(d) == wrDay && d >= inp.start + 7 && d < inp.konkur - 3 && d !in examDays) fix(REVIEW, "weeklyReview", cfg.weeklyReviewMinutes)
            // due reviews, oldest first; one past its slack is missed
            reviews.sortBy { it.due }
            val it2 = reviews.iterator()
            while (it2.hasNext()) { val r = it2.next(); if (r.due > d) break
                if (room + 1e-6 >= cfg.reviewMinutes) { room -= cfg.reviewMinutes; add(REVIEW, cfg.reviewMinutes.toDouble()); items?.add(Item("review", REVIEW, r.ref, 0, cfg.reviewMinutes)); it2.remove() }
                else if (r.due + cfg.reviewSlackDays <= d) { missed += "${JalaliDate.ofEpochDay(d).toIso()} review ${r.ref}"; it2.remove() }
            }
            // flexible work
            var guard = 0
            while (room >= 1.0 && guard++ < 400) {
                var best: Job? = null
                for (j in open) { if (j.done || d > lastWork) continue
                    if (best != null && (j.dl > best.dl || (j.dl == best.dl && (j.pass > best.pass || (j.pass == best.pass && j.order >= best.order))))) continue
                    if (eligible(j, d)) best = j }
                val j = best ?: break
                if (room < cfg.minChunk && j.rem > room) break
                val m = min(room, j.rem)
                room -= m; j.rem -= m; add(j.cat, m)
                items?.add(Item(when (j.kind) { 0 -> "read"; 1 -> "test"; 2 -> "descriptive"; else -> "paper" }, j.cat, j.lesson?.key ?: j.id, j.pass, m.roundToInt()))
                if (j.rem <= 1e-6) {
                    j.doneDay = d; open.remove(j)
                    if (j.kind == 0 && j.lesson != null) for (o in cfg.reviewOffsets.getOrElse(j.pass - 1) { emptyList() })
                        if (d + o < inp.konkur - 2) reviews += Rv(d + o, "${j.lesson.key}:${j.pass}")
                }
            }
            add(IDLE, room)
            dayOut?.add(Day(d, budget(i).roundToInt(), items!!))
        }
        for (r in reviews) if (r.due < inp.konkur - 2) missed += "review ${r.ref} (no room)"
        val late = jobs.filter { !it.done || it.doneDay > it.end }
        val byId = jobs.associateBy { it.id }
        val passDone = (1..P).map { k -> inp.lessons.count { l -> listOf("R", "T").all { t -> byId["$t:${l.key}:$k"]?.let { it.done && it.doneDay <= it.end } == true } } }
        val skipped = (2..P).map { k -> val s = sel[k - 1]; val meanW = inp.lessons.groupBy { it.subjectId }.mapValues { e -> e.value.map { it.weight }.average() }
            inp.lessons.filter { it.key !in s }.sortedBy { value(it, meanW, cfg) }.take(8).map { it.key } }
        val need = jobs.groupBy { it.cat }.mapValues { e -> e.value.sumOf { it.minutes }.roundToInt() }.toMutableMap()
        need[REVIEW] = (reviewEst + (0 until n).count { val d = inp.start + it; weekday(d) == wrDay && d >= inp.start + 7 && d < inp.konkur - 3 && d !in examDays } * cfg.weeklyReviewMinutes).roundToInt()
        val mocks = (0 until n).count { mockDay(inp.start + it) }
        need[TEST] = (need[TEST] ?: 0) + mocks * (cfg.mockMinutes + cfg.mockAnalysisMinutes)
        need[NAHAEI] = (need[NAHAEI] ?: 0) + examDays.size * cfg.nahaeiEveMinutes
        return Sim(late.isEmpty() && missed.isEmpty(), late.none { it.kind <= 1 }, passDone, sel.map { it.size }, split.mapValues { it.value.roundToInt() }, missed.take(50) + late.take(20).map { "late ${it.id}" },
            relaxed, dayOut, skipped, need)
    }

    private fun link(a: Job, b: Job, pref: Int, mn: Int) { b.preds += Triple(a, pref, mn); a.succs += Triple(b, pref, mn) }
    /** does [from] reach [to] along successor edges (an edge to→from would close a cycle) */
    private fun reaches(from: Job, to: Job): Boolean {
        val seen = HashSet<Job>(); val st = ArrayDeque<Job>(); st.add(from)
        while (st.isNotEmpty()) { val x = st.removeLast(); if (x === to) return true; if (seen.add(x)) x.succs.forEach { st.add(it.first) } }
        return false
    }

    /** backward list schedule: each job's latest finish day under [cap] (the deadlines of the forward EDF) */
    private fun alap(day0: Long, cap: DoubleArray, jobs: List<Job>) {
        val left = cap.copyOf()
        val bound = HashMap<Job, Long>(); val pending = HashMap<Job, Int>(); val rem = HashMap<Job, Double>(); val started = HashSet<Job>()
        for (j in jobs) { j.dl = Long.MAX_VALUE; bound[j] = j.end; pending[j] = j.succs.size; rem[j] = j.minutes }
        val waiting = java.util.PriorityQueue<Job>(compareByDescending<Job> { bound.getValue(it) })
        val eligible = java.util.PriorityQueue<Job>(compareBy<Job> { if (it in started) 0 else 1 }.thenByDescending { it.pass }.thenByDescending { it.order })
        jobs.filter { pending.getValue(it) == 0 }.forEach { waiting += it }
        val finished = HashSet<Job>()
        fun finish(j: Job, d: Long) {
            finished += j; if (j.dl == Long.MAX_VALUE) j.dl = d
            for ((p, gp, _) in j.preds) { bound[p] = min(bound.getValue(p), d - gp); pending[p] = pending.getValue(p) - 1; if (pending.getValue(p) == 0) waiting += p }
        }
        for (di in cap.size - 1 downTo 0) {
            val d = day0 + di
            while (true) {
                // M4: PriorityQueue.peek()/poll() are @Nullable to Kotlin; null-safe instead of platform-type warnings
                while (true) { val w = waiting.peek() ?: break; if (bound.getValue(w) < d) break; waiting.remove(); eligible += w }
                if (left[di] <= 1e-6 || eligible.isEmpty()) break
                val j = eligible.poll() ?: break
                if (j.release > d) continue   // cannot run this early: left for the forward pass to report
                if (j.dl == Long.MAX_VALUE) j.dl = d
                started += j
                val take = min(left[di], rem.getValue(j))
                left[di] -= take; rem[j] = rem.getValue(j) - take
                if (rem.getValue(j) <= 1e-6) finish(j, d) else eligible += j
            }
        }
        // what did not fit on paper is due at once (its own end bound when that is earlier)
        for (j in jobs) if (j !in finished) j.dl = min(j.dl, day0).coerceAtMost(bound.getValue(j))
    }

    /** the full answer: coverage at the user's minutes, the exact extra minutes for all targets, the time split */
    fun solve(inp: Input): CapacityReport {
        val cfg = inp.cfg
        val full = simulate(inp, 0, 1.0)
        var f = 1.0; var at = full
        val shares = cfg.passTargets.toMutableList()
        if (!full.passOk) {
            // coverage at the student's minutes, pass by pass: pass 2 as far as it goes on time (highest value first), then pass 3
            // on top of it, … (a pass never covers more lessons than the one before)
            for (k in 1 until shares.size) shares[k] = 0.0
            at = simulateShares(inp, 0, shares)
            if (at.passOk) for (k in 1 until shares.size) {
                var lo = 0.0; var hi = min(cfg.passTargets[k], shares[k - 1])
                val top = simulateShares(inp, 0, shares.also { it[k] = hi })
                if (top.passOk) { at = top; continue }
                var best = simulateShares(inp, 0, shares.also { it[k] = 0.0 })
                repeat(12) { val mid = (lo + hi) / 2; val s = simulateShares(inp, 0, shares.also { it[k] = mid }); if (s.passOk) { lo = mid; best = s } else hi = mid }
                shares[k] = lo; at = best
                if (lo <= 0.0) break
            }
            f = (1 until shares.size).map { shares[it] / cfg.passTargets[it].coerceAtLeast(1e-9) }.average().takeIf { !it.isNaN() } ?: 0.0
        }
        // exact minimum extra minutes for every target (1′ resolution), verified
        var x = 0; var verified = full.feasible; var minusOneFails = true
        var withExtra = full
        if (!full.feasible) {
            var lo = 0; var hi = 30
            var s = simulate(inp, hi, 1.0)
            while (!s.feasible && hi < cfg.maxExtra) { lo = hi; hi = min(cfg.maxExtra, hi * 2); s = simulate(inp, hi, 1.0) }
            if (s.feasible) {
                withExtra = s
                while (hi - lo > 1) { val mid = (lo + hi) / 2; val t = simulate(inp, mid, 1.0); if (t.feasible) { hi = mid; withExtra = t } else lo = mid }
                x = hi; verified = true
                minusOneFails = !simulate(inp, hi - 1, 1.0).feasible
            } else { x = cfg.maxExtra; verified = false }
        }
        val N = inp.lessons.size.coerceAtLeast(1)
        val days = inp.budgets.indices.count { inp.budgets[it] > 0 && inp.start + it < inp.konkur - 2 }
        val notes = ArrayList<String>()
        if (!inp.examOfficial) notes += "تاریخ امتحان‌های نهایی ۱۴۰۶ هنوز رسمی اعلام نشده؛ تاریخ‌ها تخمینی و قابل تغییرند."
        if (!full.passOk) notes += "با ساعت‌های فعلی دورها به ترتیب جا می‌شوند (اول دور ۲ تا جایی که به‌موقع جا شود، بعد دور ۳ …)؛ درس‌های کم‌ارزش‌تر در دورهای بعدی کنار می‌روند."
        return CapacityReport(
            lessons = inp.lessons.size, passTargets = cfg.passTargets, coverageShare = f, passShares = shares.toList(),
            passPlanned = at.passPlanned, passDone = at.passDone, passPct = at.passDone.map { it * 100.0 / N },
            feasible = full.feasible, minExtraPerDay = x, extraVerified = verified, extraMinusOneFails = minusOneFails,
            studyDays = days, budgetMinutes = inp.budgets.indices.sumOf { i -> if (inp.start + i < inp.konkur - 2) inp.budgets[i].toInt() else 0 },
            split = at.split, splitWithExtra = withExtra.split, need = full.need,
            examDates = inp.examDates.mapValues { JalaliDate.ofEpochDay(it.value).toIso() }, examDatesOfficial = inp.examOfficial,
            skipped = at.skipped, prereqRelaxed = at.relaxed, missed = at.missed.take(30), notes = notes
        )
    }

    /**
     * v14 Settings (read-only line): the extra minutes per study day needed for ALL targets when the extra goes ONLY into the
     * days [from]..[to] (e.g. خرداد / the crunch weeks), found like [solve]'s uniform extra (doubling, then binary search on the
     * real simulation, 1′ resolution, verified). Returns (minutes per crunch day, crunch study days, verified). Nothing is applied.
     */
    data class Crunch(val perDay: Int, val days: Int, val verified: Boolean) { val total: Int get() = perDay * days }
    fun crunchExtra(inp: Input, from: Long, to: Long, maxPerDay: Int = 600): Crunch {
        val idx = inp.budgets.indices.filter { i -> val d = inp.start + i; d in from..to && inp.budgets[i] > 0 && d < inp.konkur - 2 }
        if (idx.isEmpty()) return Crunch(0, 0, false)
        fun with(x: Int): Input { val b = inp.budgets.copyOf(); idx.forEach { b[it] = b[it] + x }; return Input(inp.start, inp.konkur, b, inp.lessons, inp.examDates, inp.examOfficial, inp.weeklyReviewDay, inp.cfg) }
        if (simulate(inp, 0, 1.0).feasible) return Crunch(0, idx.size, true)
        var lo = 0; var hi = 60
        while (!simulate(with(hi), 0, 1.0).feasible) { lo = hi; if (hi >= maxPerDay) return Crunch(maxPerDay, idx.size, false); hi = min(maxPerDay, hi * 2) }
        while (hi - lo > 1) { val mid = (lo + hi) / 2; if (simulate(with(mid), 0, 1.0).feasible) hi = mid else lo = mid }
        return Crunch(hi, idx.size, true)
    }

    /** v14 live preview: pass % at the student's minutes for another config (tests per pass, targets); same as [solve]'s coverage */
    fun passPctOnly(inp: Input): List<Double> = solve(inp).passPct

}
