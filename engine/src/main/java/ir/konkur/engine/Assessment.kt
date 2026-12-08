package ir.konkur.engine

import kotlin.math.roundToInt

/** Answers of the placement questionnaire, as the app collects them. */
data class AssessmentAnswers(
    /** global item id -> raw answer (number as text, or choice index as text) */
    val global: Map<String, String> = emptyMap(),
    /** subject key (see [AssessmentSpec.selfReportSubjects]) -> item id -> raw answer */
    val selfReport: Map<String, Map<String, String>> = emptyMap(),
    /** diagnostic question id -> chosen option index; null or -1 = «نمی‌دانم» */
    val diagnostic: Map<String, Int?> = emptyMap()
)

data class WeakSpot(val subjectKey: String, val skill: String?, val bookId: String?, val lessonN: Int?, val questionId: String)

data class SubjectScore(
    val key: String, val title: String, val konkurSubject: String?,
    /** 0..100 or null when not answered */
    val diagPercent: Double?, val selfPercent: Double?, val combined: Double,
    val level: Level, val prerequisiteWrong: Int, val prerequisitePlan: Boolean
)

data class AssessmentResult(
    /** planner subject id -> level (math, arabic, literature, philosophy_logic, history, …, english) */
    val levels: Map<String, Level>,
    /** e.g. "aroz" when عروض و قافیه must start from zero */
    val zeroTopics: Set<String>,
    val scores: List<SubjectScore>,
    val weakSpots: List<WeakSpot>,
    /** "bookId:lessonN" of the weak spots (goes to [UserProfile.weakLessons]) */
    val weakLessons: Set<String>,
    val schoolDayMinutes: Int?,
    val freeDayMinutes: Int?,
    /** index of the g_target choice (0 فقط نهایی, 1 فرهنگیان, 2 دولتی روزانه, 3 زیر ۱۰۰۰) */
    val targetChoice: Int?,
    /** index of the g_mock choice; 1 = قلم‌چی … (see the spec) */
    val mockChoice: Int?,
    val summary: List<String>
)

/**
 * Placement questionnaire. Uses strategy.json "assessment" (5 global + 5 self-report items per subject + 10 diagnostic
 * questions for math, arabic, logic, aruz, literature, english) and falls back to a built-in self-report-only version.
 */
object Assessment {
    /** v8: fewest answered diagnostic questions before the test alone may set a subject to «از صفر» */
    const val MIN_ANSWERS_FOR_ZERO = 5

    /** subjects that get the per-subject self-report items: diagnostic subjects + Konkur/نهایی subjects without a test */
    data class SelfReportSubject(val key: String, val title: String, val plannerSubject: String?)

    fun spec(data: StudyData): AssessmentSpec = data.strategy.assessment ?: builtin()

    fun selfReportSubjects(data: StudyData, spec: AssessmentSpec = spec(data)): List<SelfReportSubject> {
        val out = spec.subjects.map { SelfReportSubject(it.key, it.title, plannerId(it)) }.toMutableList()
        val covered = out.mapNotNull { it.plannerSubject }.toSet()
        for (sid in listOf("history", "geography", "sociology", "psychology", "economy", "philosophy_logic", "farsi", "dini", "english")) {
            if (sid in covered) continue
            val s = data.subjectById[sid] ?: continue
            out += SelfReportSubject(sid, s.title, sid)
        }
        return out
    }

    private fun plannerId(s: AssessmentSubject): String? = when (s.key) {
        "logic" -> "philosophy_logic"; "aruz" -> "literature"; "english" -> "english"
        else -> s.konkurSubject ?: s.key
    }

    private fun selfScore(items: List<SelfReportItem>, ans: Map<String, String>?): Double? {
        if (ans.isNullOrEmpty()) return null
        val scores = items.mapNotNull { it ->
            val raw = ans[it.id]?.trim()?.let { r -> Fa.toLatinDigits(r) }?.takeIf { r -> r.isNotEmpty() } ?: return@mapNotNull null
            if (it.type == "number") {
                val v = raw.toDoubleOrNull() ?: return@mapNotNull null
                it.map.firstOrNull { (a, b, _) -> v >= a && v < b }?.third ?: run {
                    val mx = it.max ?: 20.0; val mn = it.min ?: 0.0
                    ((v - mn) / (mx - mn) * 4).roundToInt().coerceIn(0, 4)
                }
            } else {
                val i = raw.toIntOrNull() ?: return@mapNotNull null
                it.scores.getOrNull(i) ?: i.coerceIn(0, 4)
            }
        }
        if (scores.isEmpty()) return null
        return scores.average() / 4.0 * 100
    }

    fun levelOf(combined: Double, spec: AssessmentSpec): Level =
        spec.levels.firstOrNull { (a, b, _) -> combined >= a && combined < b }?.third ?: if (combined >= 85) Level.EXCELLENT else Level.VERY_WEAK

    fun evaluate(data: StudyData, answers: AssessmentAnswers, spec: AssessmentSpec = spec(data)): AssessmentResult {
        val scores = mutableListOf<SubjectScore>()
        val spots = mutableListOf<WeakSpot>()
        for (s in spec.subjects) {
            val qs = s.questions
            val answered = qs.filter { answers.diagnostic.containsKey(it.id) }
            // v8 (audit High 2): the score is over the questions ANSWERED (a skipped question is not a wrong one);
            // «نمی‌دانم» is an answer and counts as not known. Before: 2 of 2 right = 10 % → «از صفر».
            val diag = if (answered.isEmpty()) null else {
                val tot = answered.sumOf { it.difficulty }.toDouble().coerceAtLeast(1.0)
                val ok = answered.filter { answers.diagnostic[it.id] == it.answerIndex }.sumOf { it.difficulty }
                ok / tot * 100
            }
            val wrong = answered.filter { answers.diagnostic[it.id] != it.answerIndex }
            wrong.forEach { spots += WeakSpot(s.key, it.skill, it.bookId, it.lessonN, it.id) }
            val preWrong = wrong.count { it.isPrerequisite }
            val self = selfScore(spec.perSubjectItems, answers.selfReport[s.key])
            // v8 (audit medium): nothing answered and no self report → no score, the self-declared level stays
            if (diag == null && self == null) continue
            val combined = when {
                diag != null && self != null -> spec.diagWeight * diag + spec.selfWeight * self
                diag != null -> diag
                else -> self!!
            }
            var lv = levelOf(combined, spec)
            // v8: a handful of answers is not evidence of a strong level — capped at «متوسط» until MIN_ANSWERS_FOR_ZERO answers
            if (self == null && answered.size < MIN_ANSWERS_FOR_ZERO && lv.ordinal > Level.MEDIUM.ordinal) lv = Level.MEDIUM
            val prePlan = preWrong >= 2
            if (prePlan && lv.ordinal > Level.WEAK.ordinal) lv = Level.WEAK
            // engine-specific: «از صفر» when almost nothing is known (most prerequisites wrong or a very low score)
            // v8: «از صفر» from the test needs at least MIN_ANSWERS_FOR_ZERO answers (or a self report saying so)
            val enough = answered.size >= MIN_ANSWERS_FOR_ZERO || (diag == null && self != null)
            if (enough && (combined < 15 || (prePlan && combined < 25 && preWrong >= qs.count { it.isPrerequisite }.coerceAtLeast(2) - 1))) lv = Level.ZERO
            scores += SubjectScore(s.key, s.title, plannerId(s), diag, self, combined, lv, preWrong, prePlan)
        }
        // self-report-only subjects
        val covered = scores.mapNotNull { it.konkurSubject }.toSet() + setOf("literature")
        for (rs in selfReportSubjects(data, spec)) {
            if (rs.plannerSubject in covered || spec.subjects.any { it.key == rs.key }) continue
            val self = selfScore(spec.perSubjectItems, answers.selfReport[rs.key]) ?: continue
            var lv = levelOf(self, spec)
            if (self < 12) lv = Level.ZERO
            scores += SubjectScore(rs.key, rs.title, rs.plannerSubject, null, self, self, lv, 0, false)
        }
        val levels = HashMap<String, Level>()
        for (sc in scores) {
            val sid = sc.konkurSubject ?: continue
            if (sc.key == "aruz" || sc.key == "literature") continue
            levels[sid] = sc.level
        }
        val aruz = scores.firstOrNull { it.key == "aruz" }
        val lit = scores.firstOrNull { it.key == "literature" }
        if (aruz != null || lit != null) {
            val c = when {
                aruz != null && lit != null -> spec.aruzWeight * aruz.combined + (1 - spec.aruzWeight) * lit.combined
                else -> (aruz ?: lit)!!.combined
            }
            var lv = levelOf(c, spec)
            if ((aruz?.prerequisitePlan == true || lit?.prerequisitePlan == true) && lv.ordinal > Level.WEAK.ordinal) lv = Level.WEAK
            levels["literature"] = lv
        }
        val zero = mutableSetOf<String>()
        if (aruz != null && (aruz.level == Level.ZERO || aruz.level == Level.VERY_WEAK || aruz.prerequisitePlan)) zero += "aroz"
        fun g(id: String) = answers.global[id]?.let { Fa.toLatinDigits(it).trim().toDoubleOrNull() }
        val summary = scores.map { "${it.title}: ${it.level.fa} (${Fa.digits(it.combined.roundToInt())} از ۱۰۰)" + if (it.prerequisitePlan) " — برنامهٔ پیش‌نیاز فعال شد" else "" }
        return AssessmentResult(
            levels, zero, scores, spots,
            spots.filter { it.bookId != null && it.lessonN != null }.map { "${it.bookId}:${it.lessonN}" }.toSet(),
            g("g_hours_school")?.let { (it * 60).roundToInt() }, g("g_hours_free")?.let { (it * 60).roundToInt() },
            g("g_target")?.toInt(), g("g_mock")?.toInt(), summary
        )
    }

    /** Applies the result to a profile (levels, zero topics, weak lessons, daily minutes). */
    fun apply(profile: UserProfile, r: AssessmentResult): UserProfile {
        var week = profile.week
        if (r.schoolDayMinutes != null || r.freeDayMinutes != null) week = week.map { d ->
            if (d.isOff) d.copy(studyMinutes = r.freeDayMinutes ?: d.studyMinutes) else d.copy(studyMinutes = r.schoolDayMinutes ?: d.studyMinutes)
        }
        val target = when (r.targetChoice) { 1 -> Target.BOTH; else -> profile.target }
        return profile.copy(levels = profile.levels + r.levels, zeroTopics = profile.zeroTopics + r.zeroTopics, weakLessons = r.weakLessons,
            week = week, holidayStudyMinutes = r.freeDayMinutes ?: profile.holidayStudyMinutes, target = target)
    }

    /** strategy.json mock choice index -> institutes id */
    fun instituteOf(choice: Int?): String? = when (choice) { 1 -> "kanoon"; 2 -> "gaj"; 3 -> "maz"; 4 -> "kheilisabz"; 5 -> "gozine2"; else -> null }

    private fun builtin(): AssessmentSpec {
        val self = listOf(
            SelfReportItem("sr_grade", "آخرین نمرهٔ این درس (از ۲۰)؟", "number", 0.0, 20.0,
                map = listOf(Triple(0.0, 10.0, 0), Triple(10.0, 14.0, 1), Triple(14.0, 17.0, 2), Triple(17.0, 19.0, 3), Triple(19.0, 20.01, 4))),
            SelfReportItem("sr_coverage", "چه مقدار از کتاب‌های این درس را یک بار کامل خوانده‌ای؟", "choice",
                choices = listOf("هیچ", "کمتر از یک‌چهارم", "حدود نصف", "بیشتر از سه‌چهارم", "همه را"), scores = listOf(0, 1, 2, 3, 4)),
            SelfReportItem("sr_confidence", "اگر الان ۱۰ تست کنکور این درس را بزنی، چندتا درست می‌شود؟", "choice",
                choices = listOf("۰ تا ۱", "۲ تا ۳", "۴ تا ۵", "۶ تا ۷", "۸ تا ۱۰"), scores = listOf(0, 1, 2, 3, 4)),
            SelfReportItem("sr_foundation", "پیش‌نیازهای دورهٔ اول متوسطه را چقدر بلدی؟", "choice",
                choices = listOf("اصلاً", "کم", "متوسط", "خوب", "کامل"), scores = listOf(0, 1, 2, 3, 4))
        )
        val global = listOf(
            SelfReportItem("g_hours_school", "در روزهای مدرسه/کار چند ساعت مفید می‌توانی بخوانی؟", "number", 0.0, 16.0),
            SelfReportItem("g_hours_free", "در روزهای تعطیل چند ساعت؟", "number", 0.0, 16.0)
        )
        val subs = listOf("math" to "ریاضی و آمار", "arabic" to "عربی", "aruz" to "عروض و قافیه", "literature" to "علوم و فنون ادبی", "english" to "زبان انگلیسی")
            .map { (k, t) -> AssessmentSubject(k, t, if (k == "aruz") "literature" else k, emptyList(), emptyList()) }
        return AssessmentSpec(global, self, subs, fromStrategy = false)
    }
}
