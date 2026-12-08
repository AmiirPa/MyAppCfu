package ir.konkur.engine

import kotlinx.serialization.json.*

/* ------------------------------------------------------------------
 * strategy.json (research v3): weekly syllabus aligned to قلم‌چی, phases, top-rank practices,
 * weak-student plans, institute exam calendars and the placement questionnaire.
 * Everything optional; a missing file gives Strategy.EMPTY.
 * ------------------------------------------------------------------ */

data class SyllabusItem(val bookId: String, val lessons: List<Int>, val kind: String, val track: String, val source: String?)

data class SyllabusWeek(
    val n: Int, val startDay: Long, val endDay: Long, val phaseId: String?,
    val examTitle: String?, val examType: String?, val examDay: Long?,
    val afterConservativeKonkur: Boolean, val items: List<SyllabusItem>
)

data class InstituteExam(val instituteId: String, val instituteTitle: String, val day: Long, val type: String?, val title: String,
                         /** "riazi12" -> lessons covered (for the exam's own review) */
                         val scope: Map<String, List<Int>> = emptyMap())

data class StrategyPhase(val id: String, val fromDay: Long, val toDay: Long, val focus: String)

data class VideoCourse(val subjectKey: String, val title: String, val totalMinutes: Int?, val perLessonMinutes: Int?, val sessions: Int?, val url: String?)

/** weak-student chain step (lessons to study in this order for very weak students) */
data class ChainStep(val bookId: String?, val lessons: List<Int>, val topic: String, val weeks: Double?)

data class Practice(val id: String, val title: String, val rule: String, val nSources: Int)

/* ---------------- assessment ---------------- */
data class AssessmentOption(val text: String, val score: Int)

data class SelfReportItem(
    val id: String, val text: String, val type: String, val min: Double? = null, val max: Double? = null,
    val choices: List<String> = emptyList(), val scores: List<Int> = emptyList(), val optional: Boolean = false,
    /** numeric value ranges -> score 0..4 ([from, to) -> score) */
    val map: List<Triple<Double, Double, Int>> = emptyList()
)

data class DiagnosticQuestion(
    val id: String, val stem: String, val options: List<String>, val answerIndex: Int, val skill: String?,
    val bookId: String?, val lessonN: Int?, val isPrerequisite: Boolean, val difficulty: Int, val explanation: String?, val seconds: Int
)

data class AssessmentSubject(val key: String, val title: String, val konkurSubject: String?, val books: List<String>, val questions: List<DiagnosticQuestion>)

data class AssessmentSpec(
    val globalItems: List<SelfReportItem>,
    val perSubjectItems: List<SelfReportItem>,
    val subjects: List<AssessmentSubject>,
    val diagWeight: Double = 0.7,
    val selfWeight: Double = 0.3,
    /** [min, max) combined% -> level */
    val levels: List<Triple<Double, Double, Level>> = listOf(
        Triple(0.0, 25.0, Level.VERY_WEAK), Triple(25.0, 45.0, Level.WEAK), Triple(45.0, 65.0, Level.MEDIUM),
        Triple(65.0, 85.0, Level.GOOD), Triple(85.0, 100.01, Level.EXCELLENT)),
    val aruzWeight: Double = 0.4,
    val minutesTotal: Int? = null,
    val fromStrategy: Boolean = true
)

data class Strategy(
    val weeks: List<SyllabusWeek> = emptyList(),
    val phases: List<StrategyPhase> = emptyList(),
    val institutes: Map<String, List<InstituteExam>> = emptyMap(),
    val testShareByPhase: Map<String, Double> = emptyMap(),
    val videos: Map<String, List<VideoCourse>> = emptyMap(),
    val chains: Map<String, List<ChainStep>> = emptyMap(),
    val practices: List<Practice> = emptyList(),
    val dailyOrderRules: List<String> = emptyList(),
    val assessment: AssessmentSpec? = null,
    val conservativeKonkur: JalaliDate? = null
) {
    /** bookId:lesson -> (syllabus week, kind) from the weekly syllabus (first appearance that is not a review) */
    val lessonWeek: Map<String, Pair<Int, String>> by lazy {
        val m = LinkedHashMap<String, Pair<Int, String>>()
        for (w in weeks) for (it in w.items) {
            if (it.kind == "review_for_exam" || it.kind == "full_mock_and_error_review") continue
            for (n in it.lessons) m.putIfAbsent("${it.bookId}:$n", w.n to it.kind)
        }
        m
    }

    fun weekOf(day: Long): SyllabusWeek? = weeks.firstOrNull { day in it.startDay..it.endDay }

    companion object {
        val EMPTY = Strategy()

        private fun d(s: String?): Long? = JalaliDate.parseOrNull(s)?.toEpochDay()
        private fun JsonElement?.ints(): List<Int> = (this as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.intOrNullLenient() }.orEmpty()
        private fun JsonElement?.strs(): List<String> = (this as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }.orEmpty()

        fun parse(text: String?): Strategy {
            if (text.isNullOrBlank()) return EMPTY
            val o = runCatching { Json.parseToJsonElement(text) as? JsonObject }.getOrNull() ?: return EMPTY
            val weeks = ((o["weekly_syllabus"] as? JsonObject)?.get("weeks") as? JsonArray)?.mapNotNull { e ->
                val w = e as? JsonObject ?: return@mapNotNull null
                val s = d(w.str("start_jalali")) ?: return@mapNotNull null
                val ex = w["kanoon_exam_at_end"] as? JsonObject
                SyllabusWeek(w.int("week_n") ?: 0, s, d(w.str("end_jalali")) ?: (s + 6), w.str("phase_id"),
                    ex?.str("title_fa"), ex?.str("type_fa"), d(ex?.str("date_jalali")), w.bool("after_conservative_konkur") ?: false,
                    (w["items"] as? JsonArray)?.mapNotNull { ie ->
                        val i = ie as? JsonObject ?: return@mapNotNull null
                        SyllabusItem(i.str("book_id") ?: "", i["lesson_ns"].ints(), i.str("kind") ?: "", i.str("track") ?: "", i.str("source"))
                    }.orEmpty())
            }.orEmpty()
            val phases = (o["phases"] as? JsonArray)?.mapNotNull { e ->
                val p = e as? JsonObject ?: return@mapNotNull null
                StrategyPhase(p.str("id") ?: return@mapNotNull null, d(p.str("from_jalali")) ?: return@mapNotNull null,
                    d(p.str("to_jalali")) ?: return@mapNotNull null, p.str("focus_fa") ?: "")
            }.orEmpty()
            val inst = HashMap<String, List<InstituteExam>>()
            (o["institutes"] as? JsonObject)?.forEach { (id, v) ->
                val io = v as? JsonObject ?: return@forEach
                val title = io.str("title_fa") ?: id
                val ex = (io["exams"] as? JsonArray)?.mapNotNull { e ->
                    val x = e as? JsonObject ?: return@mapNotNull null
                    val day = d(x.str("date_jalali")) ?: return@mapNotNull null
                    val scope = (x["items"] as? JsonArray)?.mapNotNull { ie ->
                        val i = ie as? JsonObject ?: return@mapNotNull null
                        val b = i.str("book_id") ?: return@mapNotNull null
                        b to i["lesson_ns"].ints()
                    }?.toMap().orEmpty()
                    InstituteExam(id, title, day, x.str("type_fa"), (x.str("title_fa") ?: "آزمون").replace("پیشروی پیشروی", "پیشروی").replace("جمع‌بندی جمع‌بندی", "جمع‌بندی"), scope)
                }.orEmpty()
                if (ex.isNotEmpty()) inst[id] = ex
            }
            val share = HashMap<String, Double>()
            ((o["test_share_of_study_time_by_phase"] as? JsonObject)?.get("values") as? JsonObject)?.forEach { (k, v) ->
                (v as? JsonPrimitive)?.doubleOrNullLenient()?.let { share[k] = it }
            }
            val videos = HashMap<String, List<VideoCourse>>()
            val chains = HashMap<String, List<ChainStep>>()
            (o["weak_student_plans"] as? JsonObject)?.forEach { (k, v) ->
                val po = v as? JsonObject ?: return@forEach
                val vs = (po["videos"] as? JsonArray)?.mapNotNull { e ->
                    val x = e as? JsonObject ?: return@mapNotNull null
                    VideoCourse(k, x.str("name_fa") ?: return@mapNotNull null, x.int("total_min_listed") ?: x.int("total_min"),
                        x.int("per_lesson_min_approx") ?: x.int("avg_min"), x.int("sessions_listed") ?: x.int("lessons") ?: x.int("sessions"), null)
                }.orEmpty()
                if (vs.isNotEmpty()) videos[k] = vs
                val st = (po["steps"] as? JsonArray)?.mapNotNull { e ->
                    val x = e as? JsonObject ?: return@mapNotNull null
                    ChainStep(x.str("book_id"), x["lesson_ns"].ints(), x.str("topics_fa") ?: "", x.dbl("weeks"))
                }.orEmpty()
                if (st.isNotEmpty()) chains[k] = st
            }
            val practices = ((o["top_rank_practices"] as? JsonObject)?.get("practices") as? JsonArray)?.mapNotNull { e ->
                val x = e as? JsonObject ?: return@mapNotNull null
                Practice(x.str("id") ?: "", Tone.clean(x.str("title_fa") ?: ""), Tone.clean(x.str("rule_fa") ?: ""), x.int("n_sources") ?: 0)
            }.orEmpty()
            val rules = (o["daily_subject_order"] as? JsonObject)?.get("rules_fa").strs()
            return Strategy(weeks, phases, inst, share, videos, chains, practices, rules, parseAssessment(o["assessment"] as? JsonObject),
                JalaliDate.parseOrNull((o["konkur_date"] as? JsonObject)?.str("conservative_jalali")))
        }

        private fun selfItem(x: JsonObject): SelfReportItem? {
            val id = x.str("id") ?: return null
            val map = (x["map"] as? JsonArray)?.mapNotNull { r ->
                val a = (r as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.doubleOrNullLenient() } ?: return@mapNotNull null
                if (a.size < 3) null else Triple(a[0], a[1], a[2].toInt())
            }.orEmpty()
            return SelfReportItem(id, x.str("text_fa") ?: id, x.str("type") ?: "choice", x.dbl("min"), x.dbl("max"),
                x["choices_fa"].strs(), x["scores"].ints(), x.bool("optional") ?: false, map)
        }

        fun parseAssessment(a: JsonObject?): AssessmentSpec? {
            a ?: return null
            val g = (a["global_self_report"] as? JsonArray)?.mapNotNull { (it as? JsonObject)?.let(::selfItem) }.orEmpty()
            val p = (a["per_subject_self_report"] as? JsonArray)?.mapNotNull { (it as? JsonObject)?.let(::selfItem) }.orEmpty()
            val subs = (a["subjects"] as? JsonObject)?.mapNotNull { (k, v) ->
                val so = v as? JsonObject ?: return@mapNotNull null
                AssessmentSubject(k, so.str("title_fa") ?: k, so.str("konkur_subject"), so["books"].strs(),
                    (so["questions"] as? JsonArray)?.mapNotNull { q ->
                        val qo = q as? JsonObject ?: return@mapNotNull null
                        DiagnosticQuestion(qo.str("id") ?: return@mapNotNull null, qo.str("stem_fa") ?: "", qo["options"].strs(),
                            qo.int("answer_index") ?: 0, qo.str("skill"), qo.str("book_id"), qo.int("lesson_n"),
                            qo.bool("is_prerequisite") ?: false, (qo.int("difficulty_1to5") ?: 2).coerceIn(1, 5), qo.str("explanation_fa"), qo.int("seconds") ?: 60)
                    }.orEmpty())
            }.orEmpty()
            val sc = a["scoring"] as? JsonObject
            val levels = (sc?.get("levels") as? JsonArray)?.mapNotNull { e ->
                val x = e as? JsonObject ?: return@mapNotNull null
                Triple(x.dbl("min") ?: return@mapNotNull null, x.dbl("max") ?: return@mapNotNull null, Level.of(x.str("level")) ?: return@mapNotNull null)
            }?.takeIf { it.isNotEmpty() }
            val d = AssessmentSpec(g, p, subs)
            return d.copy(diagWeight = sc?.dbl("diag_weight") ?: d.diagWeight, selfWeight = sc?.dbl("self_weight") ?: d.selfWeight,
                levels = levels ?: d.levels, minutesTotal = (a["time_estimate_min"] as? JsonObject)?.int("total"))
        }
    }
}
