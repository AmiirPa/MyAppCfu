package ir.konkur.planner.bridge

/**
 * Pure rules of the host ↔ planner bridge (no Android, unit-tested in PlannerLinkRulesTest).
 */
object PlannerLinkRules {
    /** planner book-id prefix → host subject id (MyAppCfu SubjectCatalog ids) */
    private val BOOK_PREFIX_TO_HOST = linkedMapOf(
        "farsi" to "farsi", "negaresh" to "farsi", "fonoon" to "fonoon", "dini" to "dini", "arabi" to "arabic",
        "riazi" to "math", "joghrafi" to "geography", "tarikh" to "history", "jameeh" to "sociology",
        "eqtesad" to "economics", "mantegh" to "philosophy", "falsafe" to "philosophy", "english" to "english",
        "ravan" to "psychology"
    )

    /** planner subject id → host subject id */
    private val SUBJECT_TO_HOST = mapOf(
        "math" to "math", "arabic" to "arabic", "english" to "english", "farsi" to "farsi", "literature" to "fonoon",
        "aruz" to "fonoon", "philosophy_logic" to "philosophy", "sociology" to "sociology", "history" to "history",
        "geography" to "geography", "dini" to "dini", "economy" to "economics", "psychology" to "psychology"
    )

    fun hostSubjectOfPlannerSubject(plannerSubjectId: String?): String? = plannerSubjectId?.let { SUBJECT_TO_HOST[it] }

    /** host subject id → planner subject id (for hand-added sessions moved from the host's to-do list) */
    fun plannerSubjectOfHost(hostSubjectId: String?): String? =
        hostSubjectId?.let { h -> SUBJECT_TO_HOST.entries.firstOrNull { it.value == h }?.key }

    /**
     * One review system (Android 8+): a host lesson that is a numbered textbook lesson (grades 10–12) of a subject the planner
     * has books for is reviewed on the planner's chain (+1 / +3 / +7 / +21); the host keeps reviewing only everything else.
     */
    fun ownsHostLesson(hostSubjectId: String?, grade: Int?, bookLessonNo: Int?): Boolean =
        hostSubjectId != null && grade != null && grade in 10..12 && bookLessonNo != null && bookLessonNo > 0 &&
            hostSubjectId in BOOK_PREFIX_TO_HOST.values

    /**
     * review ids of the planner's chain to mark done for a host lesson with [goodReviews] successful reviews: the first
     * [goodReviews] steps of +1 / +3 / +7 / +21 of the FIRST pass («rv:rd:arabi11:3:1:7»). Empty when none.
     */
    fun chainIdsFor(bookId: String, lessonNo: Int, goodReviews: Int): List<String> =
        REVIEW_CHAIN.take(goodReviews.coerceIn(0, REVIEW_CHAIN.size)).map { "rv:rd:$bookId:$lessonNo:1:$it" }

    val REVIEW_CHAIN = listOf(1, 3, 7, 21)

    /** «arabi11» → («arabic», 11); books with no host subject (سلامت) → null */
    fun bookInfo(bookId: String): Pair<String, Int>? {
        val m = Regex("^([a-z_]+?)(10|11|12)$").find(bookId) ?: return null
        val host = BOOK_PREFIX_TO_HOST[m.groupValues[1]] ?: return null
        return host to m.groupValues[2].toInt()
    }

    /** «bookId:lessonNo» of a portion item id: reading «rd:arabi11:3:1», review «rv:rd:arabi11:3:1:2», lesson test «lt:arabi11:3…» */
    fun textbookKey(itemId: String): Pair<String, Int>? {
        val m = Regex("(?:^|:)([a-z_]+(?:10|11|12)):(\\d+)(?::|$)").find(itemId) ?: return null
        val n = m.groupValues[2].toIntOrNull() ?: return null
        return m.groupValues[1] to n
    }

    /** host completions → the set of planner «bookId:n» keys they finish (only completions that name grade + book lesson) */
    fun completedKeys(done: List<HostCompletedLesson>, bookIdsBySubjectGrade: Map<Pair<String, Int>, List<String>>): Set<String> {
        val out = LinkedHashSet<String>()
        for (d in done) {
            val g = d.grade ?: continue
            val n = d.bookLessonNo ?: continue
            if (n <= 0) continue
            for (book in bookIdsBySubjectGrade[d.hostSubjectId to g].orEmpty()) out += "$book:$n"
        }
        return out
    }

    /**
     * merge: the host's weak lessons → planner «bookId:n» keys (only ones that name grade + book lesson), weakest first, at
     * most [max] — they raise their subject's share of the plan (engine [ir.konkur.engine.UserProfile.hostWeakLessons]).
     */
    fun weakKeys(weak: List<HostWeakLesson>, bookIdsBySubjectGrade: Map<Pair<String, Int>, List<String>>, max: Int = 12): Set<String> {
        val out = LinkedHashSet<String>()
        for (w in weak) {
            val g = w.grade ?: continue
            val n = w.bookLessonNo ?: continue
            if (n <= 0) continue
            for (book in bookIdsBySubjectGrade[w.hostSubjectId to g].orEmpty()) { if (out.size >= max) return out; out += "$book:$n" }
        }
        return out
    }

    /** a planner portion as the sync sees it */
    data class PortionView(val itemId: String, val isReading: Boolean, val isTest: Boolean)

    /** «bookId:n» of a FIRST reading of a textbook lesson («rd:arabi11:3:1»); later passes / tests / reviews → null */
    fun firstReadingKey(itemId: String): String? =
        Regex("^rd:([a-z_]+(?:10|11|12)):(\\d+):1$").find(itemId)?.let { "${it.groupValues[1]}:${it.groupValues[2]}" }

    /**
     * A pending block is completed by the host only when EVERY portion of it is the first reading of a lesson the host says
     * is complete (a block that also holds tests, reviews, a second pass or another lesson stays for the student to log).
     */
    fun blockCompletedByHost(portions: List<PortionView>, completedKeys: Set<String>): Boolean {
        if (portions.isEmpty()) return false
        return portions.all { p -> p.isReading && !p.isTest && firstReadingKey(p.itemId)?.let { it in completedKeys } == true }
    }

    /**
     * The host's due reviews to show in the planner's day: one row per host item (no duplicates when the host lists an item
     * twice or a sync runs again), and none for a lesson the planner itself already reviews that day.
     */
    fun reviewsForDay(host: List<HostReview>, plannerReviewLessonIds: Set<String>): List<HostReview> {
        val seen = HashSet<String>()
        return host.sortedBy { it.dueEpochDay }.filter { r ->
            val key = r.lessonId ?: r.itemId
            (r.lessonId == null || r.lessonId !in plannerReviewLessonIds) && seen.add(key)
        }
    }
}
