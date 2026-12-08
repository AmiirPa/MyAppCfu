package ir.konkur.engine

import kotlin.math.roundToInt

/**
 * v4: progress percentages for the app — overall, per subject, per book, per chapter (فصل), per lesson —
 * read vs remaining by pages (first reading of the exact pages to read) and by tasks (every catalog item of all passes:
 * reading, videos, tests, reviews…). Pure function of the plan catalog + logged progress; cheap (no planning).
 */
data class ProgressNode(
    /** "all" | subjectId | bookId | "bookId#chapter" | "bookId:lesson" */
    val id: String,
    val level: String,
    val title: String,
    val pagesTotal: Int,
    val pagesRead: Int,
    val tasksTotal: Int,
    val tasksDone: Double,
    val minutesTotal: Int,
    val minutesDone: Int,
    val children: List<ProgressNode> = emptyList()
) {
    val pagesLeft: Int get() = (pagesTotal - pagesRead).coerceAtLeast(0)
    val pagesPercent: Double get() = if (pagesTotal == 0) 0.0 else pagesRead.toDouble() / pagesTotal
    val tasksPercent: Double get() = if (tasksTotal == 0) 0.0 else tasksDone / tasksTotal
    /** time-weighted share of all work done (best single number for a progress ring) */
    val percent: Double get() = if (minutesTotal == 0) pagesPercent else minutesDone.toDouble() / minutesTotal
    /** «۴۲٪ · ۱۲۰ از ۲۸۰ صفحه» */
    val line: String get() = "${Fa.percent(percent)} · ${Fa.digits(pagesRead)} از ${Fa.digits(pagesTotal)} صفحه"
}

object ProgressTree {
    /** bookId and lesson of a catalog item id like rd:arabi12:3:1, tt:arabi12:3:2, rv:rd:x:3:1:7 */
    fun lessonKey(itemId: String): Pair<String, Int>? {
        val parts = itemId.split(':')
        for (i in 0 until parts.size - 1) {
            val n = parts[i + 1].toIntOrNull() ?: continue
            if (parts[i].matches(Regex("[a-z_]+\\d{2}[a-z_]*"))) return parts[i] to n
        }
        return null
    }

    fun build(data: StudyData, planner: Planner, profile: UserProfile, result: PlanResult, progress: Map<String, ItemProgress>,
              settings: PlanSettings = PlanSettings()): ProgressNode {
        val pages = Guide.progress(data, planner, profile, progress, 1, settings)
        // tasks by lesson / subject from the catalog
        val byLesson = HashMap<Pair<String, Int>, MutableList<ItemInfo>>()
        val bySubject = HashMap<String, MutableList<ItemInfo>>()
        for (it in result.catalog) {
            bySubject.getOrPut(it.subjectId) { mutableListOf() } += it
            lessonKey(it.id)?.let { k -> byLesson.getOrPut(k) { mutableListOf() } += it }
        }
        fun done(i: ItemInfo) = (progress[i.id]?.done ?: 0.0).coerceIn(0.0, 1.0)
        fun tasksOf(list: List<ItemInfo>?) = list.orEmpty().let { l -> Triple(l.size, l.sumOf { done(it) }, l.sumOf { it.minutes }.roundToInt() to l.sumOf { it.minutes * done(it) }.roundToInt()) }

        val subjects = pages.map { sp ->
            val books = sp.books.map { bp ->
                val book = data.bookById[bp.bookId]
                val lessons = bp.lessons.map { lp ->
                    val (tn, td, mm) = tasksOf(byLesson[bp.bookId to lp.n])
                    ProgressNode("${bp.bookId}:${lp.n}", "lesson", "درس ${Fa.digits(lp.n)}: ${lp.title}", lp.pages, lp.read, tn, td, mm.first, mm.second)
                }
                val chapterOf = { n: Int -> book?.lessons?.firstOrNull { it.n == n }?.chapter }
                val groups = lessons.groupBy { chapterOf(it.id.substringAfterLast(':').toInt()) }
                val children = if (groups.keys.filterNotNull().size >= 2) groups.map { (ch, ls) ->
                    if (ch == null) ls else listOf(sum("${bp.bookId}#${ch}", "chapter", Tone.clean(Fa.text(ch)), ls))
                }.flatten() else lessons
                sum(bp.bookId, "book", bp.title, children, lessons)
            }
            val node = sum(sp.subjectId, "subject", Presenter.subjectShort(sp.subjectId, data).ifBlank { sp.title }, books)
            // subject-level tasks also include items that are not tied to one lesson (mocks, weekly reviews, Farhangian…)
            val (tn, td, mm) = tasksOf(bySubject[sp.subjectId])
            node.copy(tasksTotal = maxOf(node.tasksTotal, tn), tasksDone = maxOf(node.tasksDone, td), minutesTotal = maxOf(node.minutesTotal, mm.first), minutesDone = maxOf(node.minutesDone, mm.second))
        }
        return sum("all", "overall", "کل برنامه", subjects)
    }

    private fun sum(id: String, level: String, title: String, children: List<ProgressNode>, leaves: List<ProgressNode> = children) = ProgressNode(id, level, title,
        leaves.sumOf { it.pagesTotal }, leaves.sumOf { it.pagesRead }, leaves.sumOf { it.tasksTotal }, leaves.sumOf { it.tasksDone },
        leaves.sumOf { it.minutesTotal }, leaves.sumOf { it.minutesDone }, children)

    /** find a node by id anywhere in the tree */
    fun find(root: ProgressNode, id: String): ProgressNode? = if (root.id == id) root else root.children.firstNotNullOfOrNull { find(it, id) }

    /** flat list subject → percent (for charts) */
    fun subjects(root: ProgressNode): List<Pair<String, Double>> = root.children.map { it.id to it.percent }
}
