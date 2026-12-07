package ir.konkur.engine

import kotlin.math.min

import kotlinx.serialization.json.*

/** Focus block / break rule for one level. */
data class BlockRule(
    /** target length of a reading / test block (minutes, already clamped to [40, 90]) */
    val block: Int,
    /** short break after a block (10–15) */
    val brk: Int,
    /** long break after this many blocks */
    val longEvery: Int,
    /** long break minutes (20–30) */
    val longBreak: Int
)

/**
 * Study standards read from data/standards.json ("standards v2"). Every value has a sourced/derived default,
 * so a missing or partial file still yields a valid planner.
 *
 * Hard product rules (from the student's feedback) are applied on top of the file:
 *  - reading/test blocks are never shorter than 40 and never longer than 90 minutes
 *  - breaks are 10–15 minutes, long breaks 20–30 minutes (never 3 minutes)
 *  - reviews are 15–30 minutes
 */
data class Standards(
    val blocks: Map<Level, BlockRule> = DEFAULT_BLOCKS,
    /** minutes per printed page on the first pass: subject key -> level -> minutes */
    val minutesPerPage: Map<String, Map<Level, Double>> = DEFAULT_MPP,
    /** pass time multipliers relative to pass 1 (index 0 = pass 2) */
    val passMultipliers: List<Double> = listOf(0.4, 0.2, 0.1, 0.1),
    val skimMultiplier: Double = 0.1,
    /** Konkur pacing: seconds per question, by subject id */
    val pacingSec: Map<String, Double> = DEFAULT_PACING,
    /** learning (تألیفی/آموزشی) solve time = pacing × this (by level) */
    val learningSolveFactor: Map<Level, Double> = DEFAULT_LEARN_FACTOR,
    /** timed practice starts at pacing × this and ramps to 1.0 */
    val timedRampStart: Double = 1.5,
    /** analysis minutes = solve minutes × ratio */
    val analysisLearning: Map<Level, Double> = DEFAULT_AN_LEARN,
    val analysisTimed: Map<Level, Double> = DEFAULT_AN_TIMED,
    /** cap of solve + analysis per test (minutes) */
    val maxSolvePlusAnalysis: Double = 6.0,
    /** after the student logged a result: analysis minutes per wrong/blank test (× subject pacing factor) and per correct test */
    val analysisPerWrong: Double = 3.0,
    val analysisPerCorrect: Double = 0.4,
    /** spaced review offsets in days after first learning (0 = same night) */
    val reviewIntervals: List<Int> = listOf(0, 1, 3, 7, 14, 30, 60),
    val reviewMin: Int = 15,
    val reviewMax: Int = 30,
    val weeklyReviewPerSubject: Int = 25,
    /** video length per lesson (hours of footage) by level */
    val videoHoursPerLesson: Map<Level, Double> = DEFAULT_VIDEO_H,
    /** watching with pauses and notes: block minutes = footage minutes × factor */
    val videoWatchFactor: Double = 1.5,
    val arozNightlyMinutes: Int = 15,
    /** realistic number of passes for the remaining time by level */
    val passesByLevel: Map<Level, Int> = mapOf(Level.ZERO to 3, Level.VERY_WEAK to 3, Level.WEAK to 3, Level.MEDIUM to 3, Level.GOOD to 4, Level.EXCELLENT to 4),
    /** subjects per normal day (min, max) by level */
    val subjectsPerDay: Map<Level, Pair<Int, Int>> = DEFAULT_SPD,
    /** learning-phase talifi tests per subject per study day, by subject & level (standards table "learning") */
    val dailyTests: Map<String, Map<String, Map<Level, Int>>> = emptyMap(),
    /** per-subject sitting (min,max) minutes per day */
    val sittingMinutes: Map<String, Pair<Int, Int>> = emptyMap(),
    val sources: List<String> = emptyList(),
    /** v9 engine4: researched pass-1 textbook minutes per page at level «از صفر» (standards.json «reading_rates_v9»), by mpp key */
    val readingRatesZero: Map<String, Double> = emptyMap(),
    /** v9 engine4: learning-test minutes per question at «از صفر», (solve, analysis), by subject id; "default" for the rest */
    val testMinutesZero: Map<String, Pair<Double, Double>> = emptyMap()
) {
    fun block(level: Level): BlockRule = blocks[level] ?: DEFAULT_BLOCKS.getValue(level)

    /** subject id + book id -> minutes per page (first pass) */
    fun mpp(subjectId: String, bookId: String?, level: Level): Double {
        val key = when {
            subjectId == "philosophy_logic" && bookId?.startsWith("mantegh") == true -> "logic"
            subjectId == "philosophy_logic" -> "philosophy"
            subjectId == "literature" -> "literature_fonoon"
            subjectId == "farsi" -> "farsi_general"
            else -> subjectId
        }
        val row = minutesPerPage[key] ?: minutesPerPage["sociology"] ?: DEFAULT_MPP.getValue("sociology")
        val old = row[level] ?: (row[Level.VERY_WEAK]?.let { if (level == Level.ZERO) it * 1.15 else it } ?: 8.0)
        // the researched rate is the «از صفر» pace (notes/v9_benchmarks.md priced only that profile); another level keeps the old
        // table value, never slower than «از صفر» (engine4: the proportional scaling made a medium math page 6.6′ instead of 13′)
        val rate = readingRatesZero[key] ?: return old
        return if (level == Level.ZERO) rate else min(old, rate)
    }

    /** learning-test (solve, analysis) minutes per question at «از صفر» from the researched table, or null (old pacing rule) */
    fun testMinutesZero(subjectId: String): Pair<Double, Double>? = testMinutesZero[subjectId] ?: testMinutesZero["default"]

    fun pacingMinutes(subjectId: String): Double = (pacingSec[subjectId] ?: 60.0) / 60.0

    companion object {
        val DEFAULT_BLOCKS = mapOf(
            Level.ZERO to BlockRule(45, 10, 2, 30), Level.VERY_WEAK to BlockRule(45, 10, 2, 30),
            Level.WEAK to BlockRule(50, 10, 2, 30), Level.MEDIUM to BlockRule(60, 15, 3, 25),
            Level.GOOD to BlockRule(75, 15, 3, 25), Level.EXCELLENT to BlockRule(90, 15, 2, 30)
        )
        private fun row(vararg v: Double): Map<Level, Double> = mapOf(
            Level.ZERO to v[0] * 1.15, Level.VERY_WEAK to v[0], Level.WEAK to v[1], Level.MEDIUM to v[2], Level.GOOD to v[3], Level.EXCELLENT to v[4])
        val DEFAULT_MPP: Map<String, Map<Level, Double>> = mapOf(
            "math" to row(24.0, 18.0, 13.0, 10.0, 8.0), "arabic" to row(20.0, 15.0, 11.0, 9.0, 7.0),
            "literature_fonoon" to row(17.0, 13.0, 9.0, 7.0, 6.0), "philosophy" to row(18.0, 14.0, 10.0, 8.0, 6.0),
            "logic" to row(21.0, 16.0, 11.0, 9.0, 7.0), "economy" to row(14.0, 11.0, 8.0, 6.0, 5.0),
            "sociology" to row(11.0, 8.0, 6.0, 5.0, 4.0), "psychology" to row(11.0, 8.0, 6.0, 5.0, 4.0),
            "history" to row(11.0, 8.0, 6.0, 5.0, 4.0), "geography" to row(8.0, 6.0, 4.0, 3.5, 3.0),
            "farsi_general" to row(9.0, 7.0, 5.0, 4.0, 3.5), "dini" to row(7.0, 5.0, 4.0, 3.0, 2.5),
            "english" to row(13.0, 10.0, 7.0, 6.0, 5.0), "negaresh" to row(6.0, 4.5, 3.3, 2.5, 2.0)
        )
        val DEFAULT_PACING = mapOf(
            "math" to 90.0, "literature" to 60.0, "sociology" to 50.0, "psychology" to 50.0, "arabic" to 60.0,
            "history" to 48.0, "geography" to 48.0, "philosophy_logic" to 60.0, "economy" to 60.0
        )
        /** derived from "3–4× Konkur time for solve+analysis, max 5–6 min" (harfeakhar) minus the analysis share */
        val DEFAULT_LEARN_FACTOR = mapOf(
            Level.ZERO to 2.5, Level.VERY_WEAK to 2.2, Level.WEAK to 2.0, Level.MEDIUM to 1.7, Level.GOOD to 1.4, Level.EXCELLENT to 1.2)
        val DEFAULT_AN_LEARN = mapOf(Level.ZERO to 1.0, Level.VERY_WEAK to 1.0, Level.WEAK to 1.0, Level.MEDIUM to 0.75, Level.GOOD to 0.6, Level.EXCELLENT to 0.5)
        val DEFAULT_AN_TIMED = mapOf(Level.ZERO to 1.2, Level.VERY_WEAK to 1.2, Level.WEAK to 1.0, Level.MEDIUM to 1.0, Level.GOOD to 0.8, Level.EXCELLENT to 0.7)
        val DEFAULT_VIDEO_H = mapOf(Level.ZERO to 3.0, Level.VERY_WEAK to 2.5, Level.WEAK to 2.0, Level.MEDIUM to 1.25, Level.GOOD to 0.75, Level.EXCELLENT to 0.0)
        val DEFAULT_SPD = mapOf(Level.ZERO to (3 to 3), Level.VERY_WEAK to (3 to 3), Level.WEAK to (3 to 4), Level.MEDIUM to (3 to 4), Level.GOOD to (3 to 4), Level.EXCELLENT to (3 to 4))

        private fun lv(k: String) = Level.of(k)
        private fun JsonElement?.num(): Double? = (this as? JsonPrimitive)?.doubleOrNullLenient()
        private fun JsonElement?.pairMid(): Double? = when (this) {
            is JsonArray -> mapNotNull { it.num() }.takeIf { it.isNotEmpty() }?.average()
            is JsonPrimitive -> num()
            else -> null
        }
        private fun JsonElement?.pairOf(): Pair<Int, Int>? = (this as? JsonArray)?.mapNotNull { it.num()?.toInt() }?.takeIf { it.size >= 2 }?.let { it[0] to it[1] }

        fun parse(text: String?): Standards {
            if (text.isNullOrBlank()) return Standards()
            val o = runCatching { Json.parseToJsonElement(text) as? JsonObject }.getOrNull() ?: return Standards()
            val d = Standards()
            fun path(vararg k: String): JsonElement? {
                var e: JsonElement? = o
                for (x in k) e = (e as? JsonObject)?.get(x) ?: return null
                return e
            }
            // blocks
            val blocks = HashMap(d.blocks)
            (path("blocks", "app_default_by_level") as? JsonObject)?.forEach { (k, v) ->
                val l = lv(k) ?: return@forEach
                val vo = v as? JsonObject ?: return@forEach
                val firstReadHigh = (path("blocks", "by_activity_min", "first_reading", k) as? JsonArray)?.lastOrNull().num()
                val raw = vo.int("block") ?: return@forEach
                // the file suggests 35' for very weak students; the product rule is ≥40, so we use the upper bound of first_reading
                val b = if (raw < 40) (firstReadHigh?.toInt() ?: 45) else raw
                blocks[l] = BlockRule(b.coerceIn(40, 90), (vo.int("break") ?: 10).coerceIn(10, 15),
                    (vo.int("long_break_after_blocks") ?: 3).coerceIn(2, 3), (vo.int("long_break") ?: 25).coerceIn(20, 30))
            }
            blocks[Level.ZERO] = blocks[Level.VERY_WEAK] ?: d.blocks.getValue(Level.ZERO)
            // minutes per page
            val mpp = HashMap(d.minutesPerPage)
            (path("reading_time_per_page", "app_min_per_page_first_pass") as? JsonObject)?.let { t ->
                val cols = (t["columns"] as? JsonArray)?.mapNotNull { lv((it as? JsonPrimitive)?.contentOrNull ?: "") } ?: emptyList()
                t.forEach { (k, v) ->
                    val arr = v as? JsonArray ?: return@forEach
                    if (k == "columns" || cols.isEmpty()) return@forEach
                    val m = HashMap<Level, Double>()
                    cols.forEachIndexed { i, l -> arr.getOrNull(i).num()?.let { m[l] = it } }
                    m[Level.VERY_WEAK]?.let { m[Level.ZERO] = it * 1.15 }
                    if (m.isNotEmpty()) mpp[k] = m
                }
            }
            val rpm = path("reading_time_per_page", "app_min_per_page_first_pass", "review_pass_multiplier") as? JsonObject
            val passMult0 = listOfNotNull(rpm?.get("pass2").num(), rpm?.get("pass3").num()).let {
                d.passMultipliers // v10 (fix 3): no derived ×0.75 pass 4; reading_rates_v9.pass_multipliers is the source
            }
            // v9 engine4: the researched table «reading_rates_v9» (one place for the rates; notes/v9_constants.md)
            // diagnostics only: -Dkonkur.noRates ignores the researched table (A/B against the old rates)
            val noRates = System.getProperty("konkur.noRates") != null
            val rates = HashMap<String, Double>()
            if (!noRates) (path("reading_rates_v9", "min_per_page_first_pass") as? JsonObject)?.forEach { (k, v) -> ((v as? JsonObject)?.get("v") ?: v).num()?.let { rates[k] = it } }
            val tmin = HashMap<String, Pair<Double, Double>>()
            if (!noRates) (path("reading_rates_v9", "learning_test_min_per_question") as? JsonObject)?.forEach { (k, v) -> val vo = v as? JsonObject ?: return@forEach
                val a = vo["solve"].num(); val b = vo["analysis"].num(); if (a != null && b != null) tmin[k] = a to b }
            val passMult = (if (noRates) null else path("reading_rates_v9", "pass_multipliers", "v") as? JsonArray)?.mapNotNull { it.num() }?.takeIf { it.isNotEmpty() } ?: passMult0
            // pacing
            val pacing = HashMap(d.pacingSec)
            (path("pacing_sec_per_test") as? JsonObject)?.forEach { (k, v) ->
                val x = v.num() ?: return@forEach
                when (k) {
                    "sociology_psychology" -> { pacing["sociology"] = x; pacing["psychology"] = x }
                    "history_geography" -> { pacing["history"] = x; pacing["geography"] = x }
                    else -> if (!k.contains("avg")) pacing[k] = x
                }
            }
            fun levelMap(e: JsonElement?, def: Map<Level, Double>): Map<Level, Double> {
                val m = HashMap(def)
                (e as? JsonObject)?.forEach { (k, v) -> lv(k)?.let { l -> v.num()?.let { m[l] = it } } }
                m[Level.VERY_WEAK]?.let { if ((e as? JsonObject)?.containsKey("zero") != true) m[Level.ZERO] = it }
                return m
            }
            val anL = levelMap(path("analysis_ratio_of_solve_time", "learning"), d.analysisLearning)
            val anT = levelMap(path("analysis_ratio_of_solve_time", "timed"), d.analysisTimed)
            val maxSA = path("training_time_multiplier", "solve_plus_analysis_max_min").pairMid() ?: d.maxSolvePlusAnalysis
            // reviews: product rule = 0 (same night), 1, 3, 7, 14, 30 from the file + 60 (monthly spacing)
            val iv = (path("review_schedule", "app_intervals_days") as? JsonArray)?.mapNotNull { it.num()?.toInt() }?.filter { it > 0 }
            val intervals = if (iv.isNullOrEmpty()) d.reviewIntervals else (listOf(0) + iv + listOf(60)).distinct().sorted()
            val weekly = path("blocks", "by_activity_min", "review", "weekly_per_subject").pairMid()?.toInt() ?: d.weeklyReviewPerSubject
            // video
            val vid = HashMap(d.videoHoursPerLesson)
            (path("weak_students", "video_course_lengths", "app_default_h_per_lesson") as? JsonObject)?.forEach { (k, v) ->
                lv(k)?.let { l -> v.pairMid()?.let { vid[l] = it } }
            }
            vid[Level.ZERO] = maxOf(vid[Level.VERY_WEAK] ?: 2.5, 3.0)
            val aroz = path("weak_students", "aruz", "nightly_min").pairMid()?.toInt() ?: d.arozNightlyMinutes
            // passes
            val passes = HashMap(d.passesByLevel)
            (path("passes", "realistic_for_266_days") as? JsonObject)?.forEach { (k, v) -> lv(k)?.let { l -> v.num()?.toInt()?.let { passes[l] = it } } }
            passes[Level.ZERO] = passes[Level.VERY_WEAK] ?: 2
            // subjects per day
            val spd = HashMap(d.subjectsPerDay)
            ((path("subjects_per_day") as? JsonArray)?.firstNotNullOfOrNull { (it as? JsonObject)?.get("app_default") as? JsonObject })?.forEach { (k, v) ->
                lv(k)?.let { l -> v.pairOf()?.let { spd[l] = it } }
            }
            spd[Level.ZERO] = spd[Level.VERY_WEAK] ?: (2 to 3)
            // daily tests table
            val dt = HashMap<String, Map<String, Map<Level, Int>>>()
            (path("tests", "per_subject_daily_derived", "table") as? JsonObject)?.forEach { (phase, bySub) ->
                val m = HashMap<String, Map<Level, Int>>()
                (bySub as? JsonObject)?.forEach { (sid, byLv) ->
                    val lm = HashMap<Level, Int>()
                    (byLv as? JsonObject)?.forEach { (k, v) -> lv(k)?.let { l -> v.num()?.toInt()?.let { lm[l] = it } } }
                    lm[Level.VERY_WEAK]?.let { lm[Level.ZERO] = it }
                    m[sid] = lm
                }
                dt[phase] = m
            }
            val sit = HashMap<String, Pair<Int, Int>>()
            (path("blocks", "by_subject") as? JsonObject)?.forEach { (k, v) -> ((v as? JsonObject)?.get("sitting_min")).pairOf()?.let { sit[k] = it } }
            val sources = mutableListOf<String>()
            (o["sources"] as? JsonObject)?.values?.forEach { (it as? JsonObject)?.str("url")?.let { u -> if (u.startsWith("http")) sources += u } }
            return Standards(
                blocks = blocks, minutesPerPage = mpp, passMultipliers = passMult,
                skimMultiplier = rpm?.get("tavarogh_fast").num() ?: d.skimMultiplier,
                pacingSec = pacing,
                timedRampStart = path("timed_ramp", "start_multiplier").num() ?: d.timedRampStart,
                analysisLearning = anL, analysisTimed = anT, maxSolvePlusAnalysis = maxSA,
                reviewIntervals = intervals, weeklyReviewPerSubject = weekly.coerceIn(15, 30),
                videoHoursPerLesson = vid, arozNightlyMinutes = aroz.coerceIn(15, 20),
                passesByLevel = passes, subjectsPerDay = spd, dailyTests = dt, sittingMinutes = sit,
                sources = sources, readingRatesZero = rates, testMinutesZero = tmin
            )
        }
    }
}
