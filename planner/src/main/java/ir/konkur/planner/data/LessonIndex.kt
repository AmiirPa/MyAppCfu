package ir.konkur.planner.data

import ir.konkur.engine.Portion
import ir.konkur.engine.TaskKind

/**
 * v7 «همه‌ی درس‌ها»: every lesson of the plan with whether it was read and its NEXT review day. Pure (unit-tested):
 * the input is the plan's blocks as (epochDay, status, portions). Reviews are portions «rv:<unit>:<offset>».
 */
object LessonIndex {
    /** v12: NOT_READ «خواندن: …» / «هنوز برنامه‌ریزی نشده» · PARTIAL «ادامه: …» · READ «مرور بعدی (R n): …» */
    enum class State { NOT_READ, PARTIAL, READ }
    data class Row(val unitId: String, val subjectId: String, val title: String, val read: Boolean, val readDay: Long?,
                   val nextReview: Long?, val nextOffset: Int?, val reviewsDone: Int, val reviewsLeft: Int,
                   val state: State = if (read) State.READ else State.NOT_READ, val nextRead: Long? = null) {
        /** R stage of the next review (R1 = first review after reading) */
        val stage: Int get() = reviewsDone + 1
    }
    class B(val day: Long, val status: String, val portions: List<Portion>)

    fun unitOfReview(itemId: String): String? = if (itemId.startsWith("rv:")) itemId.removePrefix("rv:").substringBeforeLast(':') else null

    /**
     * v12 (the user 2026-12-06: every unread lesson showed «مرور بعدی»): the state comes from the SAME stored plan the
     * today screen reads (blocks + their logged status). A lesson that was not read never has a review date — its
     * planned reviews are not «next» until its reading is logged; it shows its first planned reading instead.
     */
    fun build(blocks: List<B>, today: Long): List<Row> {
        val reads = LinkedHashMap<String, Portion>()
        val doneDay = HashMap<String, Long>(); val partialDay = HashMap<String, Long>()
        val nextRead = HashMap<String, Long>()
        val next = HashMap<String, Pair<Long, Int>>()
        val done = HashMap<String, Int>(); val left = HashMap<String, Int>()
        val reviewTitle = HashMap<String, Pair<String, String>>()
        for (b in blocks.sortedBy { it.day }) for (p in b.portions) {
            if (p.kind == TaskKind.READ_TEXTBOOK) {
                reads.putIfAbsent(p.itemId, p)
                when (b.status) {
                    BlockStatus.DONE -> doneDay[p.itemId] = maxOf(doneDay[p.itemId] ?: 0, b.day)
                    BlockStatus.PARTIAL -> partialDay[p.itemId] = maxOf(partialDay[p.itemId] ?: 0, b.day)
                    BlockStatus.PENDING -> if (b.day >= today && nextRead[p.itemId] == null) nextRead[p.itemId] = b.day
                }
            }
            val u = unitOfReview(p.itemId) ?: continue
            reviewTitle.putIfAbsent(u, p.subjectId to p.title.removePrefix("مرور — ").trim())
            if (b.status == BlockStatus.DONE) done[u] = (done[u] ?: 0) + 1
            else if (b.day >= today && b.status == BlockStatus.PENDING) {
                left[u] = (left[u] ?: 0) + 1
                val iv = p.reviewInterval ?: p.itemId.substringAfterLast(':').toIntOrNull() ?: 0
                if (next[u]?.first?.let { b.day < it } != false) next[u] = b.day to iv
            }
        }
        val ids = (reads.keys + reviewTitle.keys).distinct()
        return ids.map { id ->
            val p = reads[id]; val rt = reviewTitle[id]
            // read = its reading was logged done (or, for a unit with no reading in the stored plan, a review was done)
            val state = when {
                doneDay[id] != null || (p == null && done.containsKey(id)) -> State.READ
                partialDay[id] != null -> State.PARTIAL
                else -> State.NOT_READ
            }
            val read = state == State.READ
            Row(id, p?.subjectId ?: rt?.first ?: "", (p?.title ?: rt?.second ?: id).let { ir.konkur.planner.data.Titles.unparen(it) },
                read, doneDay[id] ?: partialDay[id], if (read) next[id]?.first else null, if (read) next[id]?.second else null,
                done[id] ?: 0, left[id] ?: 0, state, nextRead[id])
        }.sortedWith(compareBy<Row> { it.subjectId }.thenBy { it.title })
    }

    /** «مرورهای امروز»: the lessons whose review is today (read lessons only) */
    fun today(rows: List<Row>, today: Long) = rows.filter { it.nextReview == today }

    /**
     * v12: «مرورهای امروز» = exactly the review portions in TODAY's plan (spaced «مرور …», «مرور لایتنر …», weekly /
     * monthly reviews), still open — the same blocks the today screen lists.
     */
    fun todayReviews(blocks: List<B>, today: Long): List<String> =
        blocks.filter { it.day == today && it.status == BlockStatus.PENDING }.flatMap { b -> b.portions.filter { it.kind.isReview }.map { it.title } }.distinct()
}
