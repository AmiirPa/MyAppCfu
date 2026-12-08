package ir.konkur.engine

import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * v13.1 FitAll (the user 2026-12-06, firm: «۱۰۰٪ — همه‌ی ۳۴۰ درس در هر چهار دور، در همین وقتی که دارم»).
 *
 * The planner places work until the time runs out; with [PlanSettings.fitAll] the plan is solved instead:
 *  1. the pending savings are applied (smaller pass-1 lesson tests, a lighter ترمیم ladder for نهایی-only subjects and the
 *     نهایی ladder of Konkur subjects, no درسنامه time for memorization subjects; pass sizes 0.40 / 0.20 / 0.10 of pass 1 are
 *     the catalog's own multipliers), pass 1 of every lesson is the floor (PassFirst, no «خواندن سریع» deferral);
 *  2. every lesson's reading and test durations of every pass are scaled by one factor s (≤ 1) with floors per activity:
 *     reading never below [READ_FLOOR] of the standard pace nor [ReadingConstants.PAGE_FLOOR_MIN] min/page, lesson tests never
 *     below [TEST_MIN] questions;
 *  3. passes 2..4 are spaced review: a lesson's pass k becomes due [spacing] days after its pass k−1 and then goes before new
 *     pass-1 lessons (Track.ripe), so they run through the whole year, not only after pass 1;
 *  4. s is solved by plan runs (at most [MAX_RUNS]); the plan is checked on the FINAL blocks: every lesson's reading of every
 *     pass 1..4 scheduled in full before the Konkur;
 *  5. when even the floors do not fit, nothing is dropped silently: the minutes still unscheduled and the extra minutes per
 *     study day that hold them ([PlanStats.fitExtraPerDay], one line, one «اعمال» in the app) are reported.
 * HEURISTIC constants are marked; every one is a planning choice, not research.
 */
object FitAll {
    /** HEURISTIC: reading never faster than 60 % of the standard pace of the level */
    @JvmField var READ_FLOOR = 0.6
    /** the smallest scale (= the floors of every activity) */
    val S_MIN: Double get() = READ_FLOOR
    /** HEURISTIC: a lesson test has at least 5 questions */
    const val TEST_MIN = 5
    /** pending decision a: the pass-1 lesson-test floor (nBase) × 0.6 (≈ −60 h in the v11 measurement) */
    const val PASS1_TEST_FLOOR_CUT = 0.6
    /** pending decision c: نهایی ladder 1 + 0.6 + 0.4 + 0.25 + 0.15 = 2.4× → 2.0× (later passes × 1.0 / 1.4) */
    const val LADDER_LIGHT = 1.0 / 1.4
    const val MAX_RUNS = 5
    /** diagnostics: -Dkonkur.fitNoInterleave turns the spaced passes 2..4 off */
    val INTERLEAVE: Boolean get() = System.getProperty("konkur.fitNoInterleave") == null
    /** diagnostics: -Dkonkur.fitNoSearch skips the extra-minutes binary search (the estimate formula is reported, unverified) */
    val SEARCH: Boolean get() = System.getProperty("konkur.fitNoSearch") == null
    /** a pass counts as scheduled when this share of its reading is placed (rounding of 5′ blocks) */
    const val FULL = 0.995

    fun scale(s: PlanSettings): Double = if (s.fitAll) s.fitScale.coerceIn(S_MIN, 1.0) else 1.0
    fun ladder(s: PlanSettings): Double = if (s.fitAll) LADDER_LIGHT else 1.0
    fun readMpp(s: PlanSettings, std: Double): Double =
        if (!s.fitAll) max(ReadingConstants.PAGE_FLOOR_MIN, std) else max(ReadingConstants.PAGE_FLOOR_MIN, std * scale(s))
    fun readMin(s: PlanSettings, std: Double): Double = if (!s.fitAll) std else max(10.0, std * scale(s))
    fun tests(s: PlanSettings, n: Int): Int = if (!s.fitAll) n else max(TEST_MIN, (n * scale(s) / 5.0).roundToInt() * 5)
    /** v14: tests per lesson the student set in «وقت کم و دورها → تست کمتر برای هر درس» ([CapacityConfig.testsPerLesson] changed
     *  from its default) — they replace the lesson-test count of the real blocks of pass [pass] (the catalog has lesson tests in
     *  passes 1–2; passes 3+ use Konkur slices). null = not changed, the catalog's own count stays */
    fun userTests(s: PlanSettings, pass: Int): Int? {
        val t = s.capacityConfig.testsPerLesson
        if (!s.fitAll || t.isEmpty() || t == CapacityConfig().testsPerLesson) return null
        return t.getOrElse(pass - 1) { t.last() }.coerceIn(0, 60)
    }
    /** days between a lesson's pass k−1 and its pass k (spaced review: +7, +14, +21) */
    fun spacing(pass: Int): Int = when (pass) { 2 -> 7; 3 -> 14; else -> 21 }

    /** the effective settings of a FitAll plan (pass-1-first engine, no fast-read deferral, main passes to Konkur − 15) */
    fun base(s: PlanSettings): PlanSettings = s.copy(passFirst = true, engineV11 = true, mainPassesEndJalali = null,
        passesTarget = max(4, s.passesTarget), laterPassGapDays = min(s.laterPassGapDays, 7),
        maxNewLessonsSchool = max(s.maxNewLessonsSchool, (System.getProperty("konkur.fitNewS") ?: "1").toInt()),
        maxNewLessonsHome = max(s.maxNewLessonsHome, (System.getProperty("konkur.fitNewH") ?: "3").toInt()))

    /** [complete] (v13.2): every lesson that has a pass k has ALL its reading of pass k placed, for every k, and at most
     *  [COMPLETE_SLACK] of the passes' minutes (reading + tests + analysis) are unplaced (5′ rounding) */
    data class Check(val shares: List<Double>, val full: List<Int>, val lessons: Int, val perLesson: List<Int>, val unplaced: Int, val ok: Boolean,
                     val lessonsPerPass: List<Int> = emptyList(), val complete: Boolean = false)
    const val COMPLETE_SLACK = 0.005

    private val READ = setOf(TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER, TaskKind.VIDEO, TaskKind.PREREQ)
    private fun lessonOf(id: String): String? = id.split(':').let { p -> if (p.size >= 3 && p[2].toIntOrNull() != null) p[1] + ":" + p[2] else null }

    /** every lesson's pass k (1..[passes]) on the final blocks: reading share, lessons in full, minutes per lesson, minutes unscheduled */
    fun check(r: PlanResult, input: PlanInput, passes: Int = 4): Check {
        val got = HashMap<String, Double>()
        // v13.2: a portion's minutes are its share of the unit rounded to the minute (≤ 0.5′ each), so an item counts by its placed
        // minutes plus that rounding (a 26.4′ reading shown as 13′ + 13′ is placed in full)
        for (b in r.blocks) if (b.epochDay < r.konkurDay && !b.optional) for (p in b.portions) got[p.itemId] = (got[p.itemId] ?: 0.0) + p.minutes + 0.5
        input.progress.forEach { (id, pr) -> if (pr.done > 0) r.catalog.firstOrNull { it.id == id }?.let { got[id] = (got[id] ?: 0.0) + it.minutes * pr.done } }
        val items = r.catalog.filter { !it.id.startsWith("dp:") && lessonOf(it.id) != null }
        val lessons = items.filter { it.pass <= 1 && it.kind in READ }.mapNotNull { lessonOf(it.id) }.toSet()
        val shares = ArrayList<Double>(); val full = ArrayList<Int>(); val per = ArrayList<Int>(); var unplaced = 0.0
        val sizes = ArrayList<Int>(); var needAll = 0.0
        for (k in 1..passes) {
            val ck = items.filter { if (k == 1) it.pass <= 1 else it.pass == k }
            val rd = ck.filter { it.kind in READ }
            if (rd.isEmpty()) { shares += 0.0; full += 0; per += 0; sizes += 0; continue }
            val need = rd.sumOf { it.minutes }.coerceAtLeast(1.0)
            shares += (rd.sumOf { min(it.minutes, got[it.id] ?: 0.0) } / need).coerceIn(0.0, 1.0)
            val byL = rd.groupBy { lessonOf(it.id)!! }
            full += byL.count { (_, l) -> l.all { (got[it.id] ?: 0.0) >= it.minutes - 1.0 } }
            per += (ck.sumOf { it.minutes } / byL.size.coerceAtLeast(1)).roundToInt()
            unplaced += ck.sumOf { (it.minutes - (got[it.id] ?: 0.0)).coerceAtLeast(0.0) }
            sizes += byL.size; needAll += ck.sumOf { it.minutes }
        }
        // a pass of a lesson that has no pass k in the catalog (e.g. a نهایی-only lesson's own ladder) is not required here
        val ok = shares.all { it >= FULL } && full.firstOrNull() == lessons.size
        val complete = ok && full.indices.all { full[it] >= sizes[it] } && unplaced <= COMPLETE_SLACK * needAll
        return Check(shares, full, lessons.size, per, unplaced.roundToInt(), ok, sizes, complete)
    }

    /** study days from the start to the end of the main passes (Konkur − 15) with a budget */
    fun studyDays(planner: Planner, input: PlanInput, r: PlanResult): Int {
        val end = r.konkurDay - 15
        return (input.startDay until end).count { d -> runCatching { planner.dayInfo(d, input).budget }.getOrDefault(0) > 0 }.coerceAtLeast(1)
    }

    /** the extra minutes per study day (5′ steps) that hold [unplaced] minutes: the planner uses ≈ 88 % of a day's budget */
    fun extraPerDay(unplaced: Int, days: Int): Int = if (unplaced <= 0) 0 else (ceil(unplaced / 0.88 / days.coerceAtLeast(1) / 5.0) * 5).toInt()

    fun line(st: PlanStats): String = if (st.fitExtraPerDay <= 0 && st.fitUnplacedMinutes <= 0)
        "همه‌ی ${Fa.digits(st.passLessonsFull.firstOrNull() ?: st.lessonsTotal)} درس در ${Fa.digits(st.passLessonsFull.size)} دور جا شد."
    else "برای جا شدن همه‌ی درس‌ها در ${Fa.digits(st.passLessonsFull.size.coerceAtLeast(4))} دور، روزی ${Fa.duration(st.fitExtraPerDay)} بیشتر لازم است."

    /** v13.2: capacity-first plans count as fitted only when every lesson of every pass is placed in full */
    /** v15.2: a capacity-first plan is good when pass 1 is complete and passes 2..4 reach their targets (95 / 90 / 85 %, not 100) */
    private fun good(c: Check, s: PlanSettings): Boolean = if (CapacityFirst.on(s)) {
        val t = s.capacityConfig.passTargets
        c.ok && (1 until minOf(4, c.shares.size)).all { k -> c.shares[k] >= (t.getOrElse(k) { 1.0 }) - 0.005 }
    } else c.ok

    /** v13.2: the plan runs of the extra-minutes binary search stop here (10 h a day more is beyond any real day) */
    const val EXTRA_MAX = 600
    const val EXTRA_STEP = 5
    data class Extra(val minutes: Int, val verified: Boolean, val runs: Int)

    /**
     * v13.2: the EXACT extra minutes per study day (in [EXTRA_STEP] steps) that make the capacity-first plan place every lesson of
     * every pass, found by binary search on the real scheduler at the floors (scale [S_MIN]); the returned value is one the search
     * ran and saw complete ([Extra.verified]); the value [EXTRA_STEP] below it was run and was not complete (when > 0).
     */
    fun searchExtra(planner: Planner, input: PlanInput, estimate: Int): Extra {
        val b = base(input.settings).copy(fitScale = S_MIN)
        var runs = 0
        fun okAt(x: Int): Boolean {
            val inp = input.copy(settings = b.copy(extraDailyMinutes = (input.settings.extraDailyMinutes + x).coerceAtMost(EXTRA_MAX)))
            runs++
            return good(check(planner.planOnce(inp), inp), inp.settings)
        }
        fun r5(x: Int) = ((x + EXTRA_STEP - 1) / EXTRA_STEP) * EXTRA_STEP
        var lo = 0
        var hi = r5(estimate.coerceIn(EXTRA_STEP, EXTRA_MAX))
        while (!okAt(hi)) {
            lo = hi
            if (hi >= EXTRA_MAX) return Extra(EXTRA_MAX, false, runs)
            hi = r5(min(EXTRA_MAX, max(hi + EXTRA_STEP, (hi * 1.6).toInt())))
        }
        // a cheaper bracket below a good first guess
        if (lo == 0 && hi > 4 * EXTRA_STEP) { val g = r5((hi * 0.6).toInt()); if (g in (EXTRA_STEP)..(hi - EXTRA_STEP)) { if (okAt(g)) hi = g else lo = g } }
        while (hi - lo > EXTRA_STEP) {
            val mid = r5((lo + hi) / 2).let { if (it >= hi) hi - EXTRA_STEP else if (it <= lo) lo + EXTRA_STEP else it }
            if (okAt(mid)) hi = mid else lo = mid
        }
        return Extra(hi, true, runs)
    }

    fun plan(planner: Planner, input: PlanInput): PlanResult {
        val b = base(input.settings)
        var s = input.settings.fitScale.takeIf { it < 1.0 }?.coerceIn(S_MIN, 1.0) ?: 1.0
        var best: Pair<PlanResult, Check>? = null; var bestS = s
        var runs = 0
        var lastOkS: Double? = null; var lastBadS: Double? = null
        while (runs < MAX_RUNS) {
            val inp = input.copy(settings = b.copy(fitScale = s))
            val r = planner.planOnce(inp); runs++
            val c = check(r, inp)
            if (good(c, inp.settings)) {
                // the largest scale that fits: one step up when the start point came from a hint and was not checked above
                if (best == null || !good(best.second, inp.settings) || s > bestS) { best = r to c; bestS = s }
                lastOkS = s
                val up = lastBadS?.let { (s + it) / 2 } ?: if (s < 1.0) min(1.0, s / 0.9) else null
                if (up == null || up - s < 0.03 || runs >= MAX_RUNS - 1) break
                s = up; continue
            }
            if (best == null || (!good(best.second, inp.settings) && c.unplaced < best.second.unplaced)) { best = r to c; bestS = s }
            lastBadS = s
            if (s <= S_MIN + 1e-9) break
            // next scale: shrink by the share of the passes' minutes that did not fit (+ 3 % margin), never below the floors
            val need = c.perLesson.sumOf { it.toDouble() } * c.lessons
            val ratio = if (need > 0) ((need - c.unplaced) / need).coerceIn(0.5, 0.99) else 0.9
            val next = lastOkS?.let { (s + it) / 2 } ?: max(S_MIN, s * ratio * 0.97)
            if (s - next < 0.02 && lastOkS != null) break
            s = next
        }
        var (r, c) = best!!
        // v15.2 (the user + advisors): when not every Konkur lesson's first reading fits, ONE more run leaves out exactly that much work,
        // taken from the LOWEST-value lessons ([CapacityFirst.lessonValue]) instead of the last lessons of each book
        if (CapacityFirst.on(b) && CapacityFirst.valueOrder(b) && b.cfDeferMinutes < 0) {
            val u = unplacedPass1(r) { sid -> planner.konkurSubjectId(sid, input.profile) }
            if (u > 1.0) runCatching {
                val inp2 = input.copy(settings = b.copy(fitScale = bestS, cfDeferMinutes = u.roundToInt()))
                val r2 = planner.planOnce(inp2); runs++
                val c2 = check(r2, inp2)
                if (System.getProperty("konkur.dbgVO") != null) System.err.println("VO u=${u.roundToInt()} s=$bestS p1 base=${c.shares.firstOrNull()} vo=${c2.shares.firstOrNull()} p2 ${c.shares.getOrNull(1)}/${c2.shares.getOrNull(1)}")
                if (c2.shares.firstOrNull() ?: 0.0 >= (c.shares.firstOrNull() ?: 0.0) - VALUE_ORDER_TOLERANCE) { r = r2; c = c2 }
            }
        }
        val inp = input.copy(settings = b.copy(fitScale = bestS))
        val days = studyDays(planner, inp, r)
        val fitted = good(c, inp.settings)
        val cfOn = CapacityFirst.on(inp.settings)
        val ex = if (fitted) Extra(0, true, 0) else if (cfOn && SEARCH) searchExtra(planner, input, extraPerDay(c.unplaced, days)) else Extra(extraPerDay(c.unplaced, days), false, 0)
        val extra = ex.minutes
        val st = r.stats.copy(fitAll = true, fitScale = bestS, passLessonsFull = c.full, passMinutesPerLesson = c.perLesson,
            fitUnplacedMinutes = if (fitted) 0 else max(1, c.unplaced), fitExtraPerDay = extra, fitStudyDays = days, fitRuns = runs,
            fitExtraVerified = ex.verified, fitSearchRuns = ex.runs, fitComplete = c.complete)
        // v13.2: the whole year (5 passes with targets, tests, reviews, mocks, نهایی) against the time budget, one line
        val cap = if (CAPACITY) runCatching { planner.capacityPlan(input) }.getOrNull() else null
        val st2 = if (cap == null) st else st.copy(capacityPassPct = cap.passPct, capacityExtraPerDay = cap.minExtraPerDay,
            capacityExtraVerified = cap.extraVerified, capacitySplit = cap.split)
        val capLine = cap?.let { capacityLine(it) }
        val l = line(st2)
        return r.copy(stats = st2, warnings = listOf(l) + listOfNotNull(capLine) + r.warnings, messages = listOf(l) + listOfNotNull(capLine) + r.messages)
    }

    /** v15.2: the value-ordered run is kept when its first reading is at most this much lower (the same minutes, other lessons) */
    const val VALUE_ORDER_TOLERANCE = 0.02
    /** v15.2: pass-1 work minutes (reading, tests, analysis) of the Konkur lessons NOT placed before the Konkur */
    fun unplacedPass1(r: PlanResult, konkur: (String) -> Boolean = { true }): Double {
        val got = HashMap<String, Double>()
        for (bl in r.blocks) if (bl.epochDay < r.konkurDay && !bl.optional) for (p in bl.portions) got[p.itemId] = (got[p.itemId] ?: 0.0) + p.minutes + 0.5
        val items = r.catalog.filter { it.pass <= 1 && !it.id.startsWith("dp:") && lessonOf(it.id) != null && konkur(it.subjectId) }
        val byL = items.groupBy { lessonOf(it.id)!! }
        val readKinds = READ
        return byL.values.filter { l -> l.filter { it.kind in readKinds }.any { (got[it.id] ?: 0.0) < it.minutes - 1.0 } }
            .sumOf { l -> l.sumOf { it.minutes } }
    }

    /** diagnostics: -Dkonkur.noCapacity skips the capacity plan in FitAll */
    val CAPACITY: Boolean get() = System.getProperty("konkur.noCapacity") == null

    fun capacityLine(c: CapacityReport): String = if (c.feasible)
        "همه‌ی ${Fa.digits(c.passTargets.size)} دور با هدف‌هایش، تست‌ها، مرورها، آزمون‌های جامع و نهایی در همین وقت جا می‌شود."
    else "برای ${Fa.digits(c.passTargets.size)} دور با هدف‌هایش (${c.passTargets.joinToString("/") { Fa.digits((it * 100).roundToInt()) }}٪) همراه تست، مرور، آزمون جامع و نهایی، روزی ${Fa.duration(c.minExtraPerDay)} بیشتر لازم است."
}
