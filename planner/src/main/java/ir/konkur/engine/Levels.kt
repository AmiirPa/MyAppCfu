package ir.konkur.engine

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

/**
 * v5: the student's overall study level (how much daily load he can carry now), separate from per-subject [Level].
 * Drives the load curve (start minutes per day type, growth, step-down), block/break lengths of the first weeks,
 * the learn : review : test ratio, when tests start and how many grade streams run in parallel.
 */
@Serializable
enum class StudyLevel(val key: String, val fa: String) {
    BELOW_ZERO("below_zero", "زیر صفر"),
    VERY_WEAK("very_weak", "شدیداً ضعیف"),
    WEAK("weak", "ضعیف"),
    MEDIUM("medium", "متوسط"),
    GOOD("good", "خوب"),
    EXCELLENT("excellent", "عالی");

    fun next(): StudyLevel? = entries.getOrNull(ordinal + 1)
    fun prev(): StudyLevel? = entries.getOrNull(ordinal - 1)

    companion object {
        fun of(s: String?): StudyLevel? {
            if (s == null) return null
            val t = s.trim().lowercase().replace('-', '_').replace(' ', '_')
            entries.firstOrNull { it.key == t || it.name.lowercase() == t || it.fa == s.trim() }?.let { return it }
            return when {
                s.contains("زیر") -> BELOW_ZERO
                s.contains("شدید") || s.contains("خیلی ضعیف") || t == "zero" -> VERY_WEAK
                s.contains("ضعیف") -> WEAK
                s.contains("متوسط") -> MEDIUM
                s.contains("عالی") -> EXCELLENT
                s.contains("خوب") -> GOOD
                else -> null
            }
        }
        /** a rough overall level from the per-subject levels (used when the profile has no [UserProfile.studyLevel]) */
        fun fromSubjects(levels: Collection<Level>): StudyLevel {
            if (levels.isEmpty()) return MEDIUM
            val a = levels.map { it.ordinal }.average()
            return when {
                a < 0.5 -> BELOW_ZERO
                a < 1.4 -> VERY_WEAK
                a < 2.4 -> WEAK
                a < 3.4 -> MEDIUM
                a < 4.4 -> GOOD
                else -> EXCELLENT
            }
        }
    }
}

/** one row of levels.json (every number has a default) */
@Serializable
data class LevelRule(
    val level: StudyLevel,
    /** week-1 study minutes per day kind: school / home / holiday */
    val startSchool: Int,
    val startHome: Int,
    val startHoliday: Int,
    /** weekly growth when last week's adherence ≥ [upAdherence] (0.12 = +12 %) */
    val growth: Double,
    val upAdherence: Double = 0.8,
    /** a week below this adherence counts as low; [downAfterWeeks] low weeks in a row → one step down */
    val lowAdherence: Double = 0.6,
    val downAfterWeeks: Int = 2,
    /** weeks (from the plan start) with short blocks */
    val shortWeeks: Int,
    val shortBlockMin: Int,
    val shortBlockMax: Int,
    /** break after a short block */
    val shortBreak: Int = 10,
    /** normal block length after the short weeks (still clamped by the standards table) */
    val blockMin: Int = 40,
    val blockMax: Int = 60,
    /** learn : review : test shares (sum 1) */
    val learnShare: Double = 0.6,
    val reviewShare: Double = 0.2,
    val testShare: Double = 0.2,
    /** first week (1-based) in which lesson tests are planned at full size; before that 5 easy tests per lesson */
    val testsFromWeek: Int = 1,
    /** grade streams (10, 11, 12) studied in parallel per subject */
    val gradeStreams: Int = 3,
    /** consecutive strong weeks (≥ [promoteAdherence]) at the top of this level → the level moves up */
    val promoteAfterWeeks: Int = 2,
    val promoteAdherence: Double = 0.85,
    val noteFa: String = ""
) {
    fun start(kind: DayKind): Int = when (kind) { DayKind.SCHOOL -> startSchool; DayKind.HOME -> startHome; DayKind.HOLIDAY -> startHoliday }
}

/** day kinds of the load curve */
enum class DayKind(val fa: String) { SCHOOL("روز مدرسه"), HOME("روز خانه"), HOLIDAY("روز تعطیل") }

class LevelRules(val rules: Map<StudyLevel, LevelRule>, val loaded: Boolean = false, val source: String = "defaults",
                 /** levels.json global spacing (days after first learning; 0 = same night is added by the planner) */
                 val reviewOffsets: List<Int> = listOf(1, 3, 7, 21, 60),
                 /** memory subjects: lesson tests 24–72 h after reading (skill subjects the same day) */
                 val memorySubjects: Set<String> = setOf("history", "geography", "sociology", "psychology"),
                 val farhangianStartWeek: Map<StudyLevel, Int> = emptyMap()) {
    fun of(l: StudyLevel): LevelRule = rules[l] ?: DEFAULTS.getValue(l)

    companion object {
        val DEFAULTS: Map<StudyLevel, LevelRule> = listOf(
            LevelRule(StudyLevel.BELOW_ZERO, 45, 75, 90, 0.10, shortWeeks = 3, shortBlockMin = 20, shortBlockMax = 25, blockMin = 30, blockMax = 40,
                learnShare = 0.75, reviewShare = 0.2, testShare = 0.05, testsFromWeek = 4, gradeStreams = 2),
            LevelRule(StudyLevel.VERY_WEAK, 60, 105, 120, 0.12, shortWeeks = 2, shortBlockMin = 25, shortBlockMax = 35, blockMin = 35, blockMax = 45,
                learnShare = 0.65, reviewShare = 0.2, testShare = 0.15, testsFromWeek = 3, gradeStreams = 3),
            LevelRule(StudyLevel.WEAK, 90, 150, 180, 0.12, shortWeeks = 2, shortBlockMin = 30, shortBlockMax = 40, blockMin = 40, blockMax = 50,
                learnShare = 0.55, reviewShare = 0.2, testShare = 0.25, testsFromWeek = 2, gradeStreams = 3),
            LevelRule(StudyLevel.MEDIUM, 150, 240, 300, 0.10, shortWeeks = 1, shortBlockMin = 40, shortBlockMax = 50, blockMin = 45, blockMax = 60,
                learnShare = 0.45, reviewShare = 0.2, testShare = 0.35, testsFromWeek = 1, gradeStreams = 3),
            LevelRule(StudyLevel.GOOD, 240, 360, 420, 0.08, shortWeeks = 0, shortBlockMin = 50, shortBlockMax = 60, blockMin = 50, blockMax = 75,
                learnShare = 0.35, reviewShare = 0.2, testShare = 0.45, testsFromWeek = 1, gradeStreams = 3),
            LevelRule(StudyLevel.EXCELLENT, 300, 420, 480, 0.05, shortWeeks = 0, shortBlockMin = 60, shortBlockMax = 75, blockMin = 60, blockMax = 90,
                learnShare = 0.3, reviewShare = 0.2, testShare = 0.5, testsFromWeek = 1, gradeStreams = 3)
        ).associateBy { it.level }

        private fun JsonElement?.num(): Double? = (this as? JsonPrimitive)?.let { p -> p.doubleOrNull ?: p.contentOrNull?.let { Fa.latinDigits(it).toDoubleOrNull() } }
        private fun JsonObject.n(vararg ks: String): Double? = ks.firstNotNullOfOrNull { k -> this[k].num() }
        private fun JsonObject.o(vararg ks: String): JsonObject? = ks.firstNotNullOfOrNull { k -> this[k] as? JsonObject }
        private fun JsonObject.s(vararg ks: String): String? = ks.firstNotNullOfOrNull { k -> (this[k] as? JsonPrimitive)?.contentOrNull }
        /** "25-35" / [25,35] / {"min":25,"max":35} */
        private fun range(e: JsonElement?): Pair<Int, Int>? = when (e) {
            is JsonArray -> e.mapNotNull { it.num() }.takeIf { it.size >= 2 }?.let { it[0].toInt() to it[1].toInt() }
            is JsonObject -> { val a = e.n("min", "from"); val b = e.n("max", "to"); if (a != null && b != null) a.toInt() to b.toInt() else null }
            is JsonPrimitive -> e.contentOrNull?.let { Fa.latinDigits(it) }?.split('-', '–', '_', '/')?.mapNotNull { it.trim().toDoubleOrNull() }
                ?.let { if (it.size >= 2) it[0].toInt() to it[1].toInt() else if (it.size == 1) it[0].toInt() to it[0].toInt() else null }
            else -> null
        }
        private fun mid(e: JsonElement?): Int? = range(e)?.let { (it.first + it.second) / 2 }
        private fun frac(x: Double?): Double? = x?.let { if (it > 1.0) it / 100.0 else it }

        /** tolerant parser: accepts {"levels":[…]} / {"levels":{key:{…}}} / top-level map; unknown keys ignored; defaults fill gaps */
        fun parse(text: String?, baseRules: LevelRules? = null): LevelRules {
            val base = baseRules?.rules ?: DEFAULTS
            if (text.isNullOrBlank()) return baseRules ?: LevelRules(DEFAULTS)
            val root = runCatching { Json.parseToJsonElement(text) }.getOrNull() ?: return baseRules ?: LevelRules(DEFAULTS)
            val entries: List<Pair<String?, JsonObject>> = when (root) {
                is JsonArray -> root.mapNotNull { (it as? JsonObject)?.let { o -> null to o } }
                is JsonObject -> when (val lv = root["levels"]) {
                    is JsonArray -> lv.mapNotNull { (it as? JsonObject)?.let { o -> null to o } }
                    is JsonObject -> lv.entries.mapNotNull { (k, v) -> (v as? JsonObject)?.let { k to it } }
                    else -> root.entries.mapNotNull { (k, v) -> (v as? JsonObject)?.let { k to it } }
                }
                else -> emptyList()
            }
            val out = base.toMutableMap()
            var any = false
            // levels.json has «صفر مطلق» (capacity 45–75′) between زیر صفر and خیلی ضعیف: it is the engine's شدیداً ضعیف
            val hasAbs = entries.any { it.first?.uppercase() == "ABSOLUTE_ZERO" }
            for ((k, o) in entries) {
                if (hasAbs && k?.uppercase() == "VERY_WEAK") continue
                val l = (if (k?.uppercase() == "ABSOLUTE_ZERO") StudyLevel.VERY_WEAK else null)
                    ?: StudyLevel.of(o.s("id", "key", "level", "level_id")) ?: StudyLevel.of(k) ?: StudyLevel.of(o.s("fa", "title_fa", "name_fa")) ?: continue
                val d = base[l] ?: DEFAULTS.getValue(l)
                val sm = o.o("start_minutes", "start", "start_minutes_by_day_type", "start_by_day_type", "week1_minutes")
                fun st(vararg ks: String): Int? = sm?.let { m -> ks.firstNotNullOfOrNull { kk -> mid(m[kk]) ?: mid(m[kk.uppercase()]) } }
                    ?: ks.firstNotNullOfOrNull { kk -> mid(o["start_$kk"]) ?: mid(o["${kk}_start"]) }
                val inc = o.o("increase", "ramp", "growth")
                val down = o.o("step_down", "stepdown", "decrease")
                val blk = o.o("block", "blocks", "block_break")
                val ratio = o.o("ratio_learn_review_test_pct", "ratio", "learn_review_test", "ratios")
                val growth = frac(inc?.n("percent_per_week", "weekly_percent", "pct", "percent", "rate", "max_percent") ?: o.n("growth", "weekly_increase", "increase_percent"))
                    ?: d.growth
                val shortR = range(blk?.get("first_weeks") ?: blk?.get("short") ?: blk?.get("start") ?: o["short_block"] ?: o["first_weeks_block"])
                val normR = range(blk?.get("normal") ?: blk?.get("after") ?: blk?.get("later") ?: o["block_minutes"])
                val r = LevelRule(
                    level = l,
                    startSchool = st("school", "school_day", "school_days") ?: d.startSchool,
                    startHome = st("home", "home_day", "home_days", "weekend") ?: d.startHome,
                    startHoliday = st("holiday", "off", "holiday_full", "free_day") ?: st("home", "home_day")?.let { (it * 1.15).toInt() } ?: d.startHoliday,
                    growth = growth.coerceIn(0.0, 0.3),
                    upAdherence = frac(inc?.n("min_adherence", "adherence", "when_adherence", "threshold")) ?: d.upAdherence,
                    lowAdherence = frac(down?.n("adherence_below", "below", "threshold", "low")) ?: d.lowAdherence,
                    downAfterWeeks = down?.n("weeks", "after_weeks", "low_weeks")?.toInt() ?: d.downAfterWeeks,
                    shortWeeks = (blk?.n("short_weeks", "first_weeks_count", "weeks") ?: o.n("short_weeks"))?.toInt() ?: d.shortWeeks,
                    shortBlockMin = shortR?.first ?: d.shortBlockMin,
                    shortBlockMax = shortR?.second ?: d.shortBlockMax,
                    shortBreak = (blk?.n("break", "short_break", "break_minutes"))?.toInt()?.coerceIn(5, 15) ?: d.shortBreak,
                    blockMin = normR?.first ?: d.blockMin,
                    blockMax = normR?.second ?: d.blockMax,
                    learnShare = frac(ratio?.n("learn", "study", "new")) ?: d.learnShare,
                    reviewShare = frac(ratio?.n("review")) ?: d.reviewShare,
                    testShare = frac(ratio?.n("test", "tests")) ?: d.testShare,
                    testsFromWeek = (o.n("tests_from_week", "tests_start_week", "test_start_week") ?: (o["tests_start"] as? JsonObject)?.n("week")
                        ?: o.o("timed_tests_start")?.n("mixed_quiz_from_week"))?.toInt() ?: d.testsFromWeek,
                    gradeStreams = (o.n("grade_streams", "streams", "parallel_grades") ?: (o["grade_streams"] as? JsonObject)?.n("count", "n"))?.toInt()?.coerceIn(1, 3) ?: d.gradeStreams,
                    promoteAfterWeeks = (o.o("promote", "level_up")?.n("weeks", "after_weeks"))?.toInt() ?: d.promoteAfterWeeks,
                    promoteAdherence = frac(o.o("promote", "level_up")?.n("adherence", "min_adherence")) ?: d.promoteAdherence,
                    noteFa = o.s("note_fa", "notes_fa", "summary_fa") ?: ""
                )
                // normalise the ratio
                val sum = r.learnShare + r.reviewShare + r.testShare
                out[l] = if (sum > 0.01) r.copy(learnShare = r.learnShare / sum, reviewShare = r.reviewShare / sum, testShare = r.testShare / sum) else r
                any = true
            }
            val g = (root as? JsonObject)?.get("global_rules") as? JsonObject
            val offs = ((g?.get("spacing_review") as? JsonObject)?.get("offsets_days") as? JsonArray)?.mapNotNull { it.num()?.toInt() }?.takeIf { it.isNotEmpty() }
            val subjMap = mapOf("tarikh" to "history", "joghrafia" to "geography", "jameeh" to "sociology", "ravan" to "psychology", "eghtesad_mafahim" to "economy")
            val mem = ((g?.get("test_delay_hours") as? JsonObject)?.get("memory_subjects_list") as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull?.let { k -> subjMap[k] } }?.toSet()
            val fw = (g?.get("farhangian_booklet_start_week_by_level") as? JsonObject)?.entries?.mapNotNull { (k, v) ->
                val l = if (k.uppercase() == "ABSOLUTE_ZERO") StudyLevel.VERY_WEAK else if (k.uppercase() == "VERY_WEAK" && hasAbs) null else StudyLevel.of(k)
                l?.let { lv -> v.num()?.toInt()?.let { lv to it } } }?.toMap().orEmpty()
            if (any) return LevelRules(out, true, "levels.json", offs ?: listOf(1, 3, 7, 21, 60), mem ?: setOf("history", "geography", "sociology", "psychology"), fw)
            return if (any) LevelRules(out, loaded = true, source = (baseRules?.source?.takeIf { baseRules.loaded }?.let { "$it+" } ?: "") + "json") else baseRules ?: LevelRules(DEFAULTS)
        }
    }
}
