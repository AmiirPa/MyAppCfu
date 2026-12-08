package ir.konkur.planner.data

import ir.konkur.engine.JalaliDate
import ir.konkur.engine.Level
import kotlinx.serialization.json.*

/**
 * Mastery questionnaire from strategy.json → "assessment" (self-report items + diagnostic questions + scoring),
 * plus the mock-exam calendar of institutes (قلم‌چی …). Tolerant parser: missing parts just disappear.
 */
data class SelfItem(val id: String, val text: String, val type: String, val choices: List<String>, val scores: List<Int>,
                    val min: Double, val max: Double, val optional: Boolean, val map: List<Triple<Double, Double, Int>>) {
    /** 0..4 score for a raw answer (choice index or number) */
    fun score(raw: Double): Int? = if (type == "choice") scores.getOrNull(raw.toInt()) ?: raw.toInt().coerceIn(0, 4)
    else map.firstOrNull { raw >= it.first && raw < it.second }?.third
}

data class DiagQuestion(val id: String, val stem: String, val options: List<String>, val answer: Int, val skill: String?,
                        val bookId: String?, val lessonN: Int?, val prerequisite: Boolean, val difficulty: Int, val explanation: String?)

data class AssessSubject(val key: String, val title: String, val subjectId: String, val questions: List<DiagQuestion>)

data class MockExam(val epochDay: Long, val jalali: String, val type: String, val title: String, val topics: List<String>, val institute: String)

class Assessment(
    val global: List<SelfItem>, val perSubject: List<SelfItem>, val subjects: List<AssessSubject>,
    val diagWeight: Double, val selfWeight: Double, val levels: List<Pair<Level, ClosedFloatingPointRange<Double>>>,
    val mockExams: List<MockExam>
) {
    fun subjectFor(subjectId: String): List<AssessSubject> = subjects.filter { it.subjectId == subjectId }

    data class Result(val level: Level, val combined: Double, val diag: Double?, val self: Double?, val weakSkills: List<String>, val prereqWeak: Boolean)

    /** Scores one assessment block (a subject key like "math" or "aruz"). */
    fun score(key: String?, a: MasteryAnswers): Result? {
        val selfScores = perSubject.mapNotNull { it2 -> a.selfRaw[it2.id]?.let { raw -> it2.score(raw) } }
        val self = if (selfScores.isEmpty()) null else selfScores.average() / 4.0 * 100
        val qs = subjects.firstOrNull { it.key == key }?.questions.orEmpty()
        val answered = qs.filter { a.diag.containsKey(it.id) }
        val diag = if (answered.isEmpty()) null else {
            val w = answered.sumOf { it.difficulty.coerceAtLeast(1) }.toDouble()
            answered.filter { a.diag[it.id] == it.answer }.sumOf { it.difficulty.coerceAtLeast(1) } / w * 100
        }
        val combined = when {
            diag != null && self != null -> diagWeight * diag + selfWeight * self
            diag != null -> diag
            self != null -> self
            else -> return null
        }
        var lv = levels.firstOrNull { combined in it.second }?.first ?: Level.MEDIUM
        val prereqWrong = answered.count { it.prerequisite && a.diag[it.id] != it.answer }
        val prereqWeak = prereqWrong >= 2
        if (prereqWeak && lv.ordinal > Level.WEAK.ordinal) lv = Level.WEAK
        return Result(lv, combined, diag, self, answered.filter { a.diag[it.id] != it.answer }.mapNotNull { it.skill }.distinct(), prereqWeak)
    }

    companion object {
        val EMPTY = Assessment(emptyList(), emptyList(), emptyList(), 0.7, 0.3, defaultLevels(), emptyList())
        private fun defaultLevels() = listOf(Level.VERY_WEAK to 0.0..25.0, Level.WEAK to 25.0..45.0, Level.MEDIUM to 45.0..65.0,
            Level.GOOD to 65.0..85.0, Level.EXCELLENT to 85.0..100.01)

        private fun JsonObject.s(k: String) = (this[k] as? JsonPrimitive)?.contentOrNull
        private fun JsonObject.d(k: String) = (this[k] as? JsonPrimitive)?.doubleOrNull
        private fun JsonObject.i(k: String) = (this[k] as? JsonPrimitive)?.intOrNull
        private fun JsonObject.b(k: String) = (this[k] as? JsonPrimitive)?.booleanOrNull
        private fun JsonObject.a(k: String) = this[k] as? JsonArray

        private fun item(o: JsonObject) = SelfItem(
            o.s("id") ?: "", o.s("text_fa") ?: "", o.s("type") ?: "choice",
            o.a("choices_fa")?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }.orEmpty(),
            o.a("scores")?.mapNotNull { (it as? JsonPrimitive)?.intOrNull }.orEmpty(),
            o.d("min") ?: 0.0, o.d("max") ?: 20.0, o.b("optional") ?: false,
            o.a("map")?.mapNotNull { e -> (e as? JsonArray)?.takeIf { it.size >= 3 }?.let {
                Triple((it[0] as JsonPrimitive).double, (it[1] as JsonPrimitive).double, (it[2] as JsonPrimitive).int) } }.orEmpty()
        )

        /** subject ids used by the engine for assessment keys */
        fun subjectIdOf(key: String, konkurSubject: String?): String = when (key) {
            "aruz" -> "literature"
            "logic" -> konkurSubject?.takeIf { it != "logic" } ?: "philosophy_logic"
            else -> konkurSubject ?: key
        }

        fun parse(text: String?): Assessment {
            if (text.isNullOrBlank()) return EMPTY
            val root = runCatching { Json.parseToJsonElement(text).jsonObject }.getOrNull() ?: return EMPTY
            val a = root["assessment"] as? JsonObject
            val global = a?.a("global_self_report")?.mapNotNull { (it as? JsonObject)?.let(::item) }.orEmpty()
            val per = a?.a("per_subject_self_report")?.mapNotNull { (it as? JsonObject)?.let(::item) }.orEmpty()
            val subs = (a?.get("subjects") as? JsonObject)?.mapNotNull { (key, v) ->
                val o = v as? JsonObject ?: return@mapNotNull null
                val qs = o.a("questions")?.mapNotNull { q -> (q as? JsonObject)?.let { qo ->
                    DiagQuestion(qo.s("id") ?: return@let null, qo.s("stem_fa") ?: "", qo.a("options")?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }.orEmpty(),
                        qo.i("answer_index") ?: 0, qo.s("skill"), qo.s("book_id"), qo.i("lesson_n"), qo.b("is_prerequisite") ?: false,
                        qo.i("difficulty_1to5") ?: 2, qo.s("explanation_fa"))
                } }.orEmpty().filter { it.options.size >= 2 && it.answer in it.options.indices }
                AssessSubject(key, SubjectFa.name(key, o.s("title_fa")), subjectIdOf(key, o.s("konkur_subject")), qs)
            }.orEmpty()
            val sc = a?.get("scoring") as? JsonObject
            val lv = sc?.a("levels")?.mapNotNull { e -> (e as? JsonObject)?.let { o ->
                val l = Level.of(o.s("level")) ?: return@let null
                l to ((o.d("min") ?: 0.0)..(o.d("max") ?: 100.0))
            } }?.takeIf { it.isNotEmpty() } ?: defaultLevels()
            val mocks = mutableListOf<MockExam>()
            (root["institutes"] as? JsonObject)?.forEach { (inst, v) ->
                val o = v as? JsonObject ?: return@forEach
                val title = o.s("title_fa") ?: inst
                val exams = o.a("exams")?.mapNotNull { it as? JsonObject }.orEmpty()
                val seen = HashSet<String>()
                exams.forEach { e ->
                    val j = e.s("date_jalali") ?: return@forEach
                    val day = JalaliDate.parseOrNull(j)?.toEpochDay() ?: return@forEach
                    seen += j
                    mocks += MockExam(day, j, e.s("type_fa") ?: "", e.s("title_fa") ?: "آزمون $title",
                        e.a("items")?.mapNotNull { (it as? JsonObject)?.let { i -> listOfNotNull(i.s("book_name_fa"), i.s("topic_fa")).joinToString(": ") } }.orEmpty(), title)
                }
                o.a("all_exam_dates_1405_1406")?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }?.forEach { j ->
                    if (j in seen) return@forEach
                    val day = JalaliDate.parseOrNull(j)?.toEpochDay() ?: return@forEach
                    mocks += MockExam(day, j, "", "آزمون $title", emptyList(), title)
                }
            }
            return Assessment(global, per, subs, sc?.d("diag_weight") ?: 0.7, sc?.d("self_weight") ?: 0.3, lv, mocks.sortedBy { it.epochDay })
        }
    }
}
