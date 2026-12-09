package ir.konkur.engine

/**
 * v58.1: test results per topic of a session instead of one number for the whole session.
 *
 * A session's test portions are grouped into topics ([topicsOf]): a textbook lesson («bookId:n», the same key the weak-lesson
 * share uses) when the portion names one, otherwise the portion itself. The student enters درست / غلط / نزده per topic; the
 * results of the last [RECENT] times a lesson was tested decide whether it is weak ([weakKeys]). Weak lessons join the
 * existing weak-lesson share (UserProfile.hostWeakLessons → CapacityFirst.weakShareFactor): more of the plan's share and
 * more tests inside the lesson, never more daily minutes. Pure; unit-tested (TopicScoresTest).
 */
object TopicScores {
    /** one topic of a session: [key] is stable inside the session; [weakKey] is «bookId:n» or null (no single lesson) */
    data class Topic(val key: String, val title: String, val weakKey: String?, val tests: Int)

    /** one logged topic result */
    data class Row(val weakKey: String?, val epochDay: Long, val correct: Int, val wrong: Int, val blank: Int) {
        val total: Int get() = correct + wrong + blank
    }

    /** answers (درست + غلط + نزده) a lesson needs over its recent results before it can be called weak */
    const val MIN_ANSWERED = 5
    /** share of right answers under which a lesson is weak */
    const val WEAK_BELOW = 0.6
    /** how many of a lesson's latest results count */
    const val RECENT = 3
    /** at most this many weak lessons from the planner's own tests */
    const val MAX_WEAK = 12

    fun topicsOf(portions: List<Portion>): List<Topic> {
        val out = LinkedHashMap<String, Topic>()
        for (p in portions) {
            if (!p.kind.isTest) continue
            val n = p.lessonN ?: p.lessons.singleOrNull()
            val wk = if (p.bookId != null && n != null) "${p.bookId}:$n" else null
            val key = wk ?: "item:${p.itemId}"
            val title = p.shortTitle.ifBlank { p.title }
            val cur = out[key]
            out[key] = if (cur == null) Topic(key, title, wk, p.tests ?: 0) else cur.copy(tests = cur.tests + (p.tests ?: 0))
        }
        return out.values.toList()
    }

    /**
     * weak lessons from the logged rows: per lesson the latest [RECENT] results are summed; with at least [MIN_ANSWERED]
     * answers and under [WEAK_BELOW] right it is weak. Weakest first, at most [max]. A lesson that has improved in its
     * latest results leaves the set by itself.
     */
    fun weakKeys(rows: List<Row>, max: Int = MAX_WEAK): Set<String> {
        val byKey = rows.filter { it.weakKey != null && it.total > 0 }.groupBy { it.weakKey!! }
        val scored = byKey.mapNotNull { (k, rs) ->
            val recent = rs.sortedByDescending { it.epochDay }.take(RECENT)
            val total = recent.sumOf { it.total }
            if (total < MIN_ANSWERED) return@mapNotNull null
            val acc = recent.sumOf { it.correct }.toDouble() / total
            if (acc >= WEAK_BELOW) null else k to acc
        }
        return scored.sortedBy { it.second }.take(max).map { it.first }.toCollection(LinkedHashSet())
    }

    /** the session's totals from its topics (the session keeps one درست / غلط / نزده line too) */
    fun totals(answers: List<Triple<Int, Int, Int>>): Triple<Int, Int, Int> =
        Triple(answers.sumOf { it.first }, answers.sumOf { it.second }, answers.sumOf { it.third })
}
