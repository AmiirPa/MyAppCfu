package com.example.planner.bridge

import ir.konkur.planner.bridge.PlannerLinkRules
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Lesson map between the Konkur planner's textbook lessons (planner/src/main/assets/data/books.json, copied into
 * src/test/resources/planner_textbook_lessons.tsv) and this app's lessons, using the same matching the planner uses at
 * run time (MainAppPlannerHost.findLesson → PlannerLessonNumbers.match).
 *
 * Writes build/reports/planner-lesson-map/planner-lesson-map.md (+ .tsv), and a copy into build/math-shots/ so the CI
 * job's existing always-uploaded «math-shots» artifact carries it. Only a floor is asserted: the report is for reading.
 */
class PlannerLessonMapReportTest {

    @Test
    fun writes_planner_lesson_map_report() {
        val tsv = javaClass.classLoader!!.getResourceAsStream("planner_textbook_lessons.tsv")!!.bufferedReader(Charsets.UTF_8).readLines()
        data class Row(val book: String, val n: Int, val title: String, val host: String?, val grade: Int?, val lessonId: String?, val lessonTitle: String?, val how: String?)
        val rows = tsv.drop(1).filter { it.isNotBlank() }.map { line ->
            val p = line.split('\t')
            val book = p[0]; val n = p[1].toInt(); val title = p.getOrElse(2) { "" }
            val info = PlannerLinkRules.bookInfo(book)
            if (info == null) Row(book, n, title, null, null, null, null, null)
            else {
                val (host, grade) = info
                val l = runCatching { PlannerLessonNumbers.match(grade, host, n, title) }.getOrNull()
                val how = if (l == null) null else runCatching { PlannerLessonNumbers.matchKind(grade, host, n, title) }.getOrNull()
                Row(book, n, title, host, grade, l?.id, l?.title, how)
            }
        }
        val total = rows.size
        val linkable = rows.count { it.host != null }
        val mapped = rows.count { it.lessonId != null }
        val byNumber = rows.count { it.how == "number" }
        val byTitle = rows.count { it.how == "title" }
        fun pct(a: Int, b: Int) = if (b == 0) "0" else String.format(java.util.Locale.US, "%.1f", 100.0 * a / b)

        val out = File("build/reports/planner-lesson-map").apply { mkdirs() }
        val sb = StringBuilder()
        sb.append("# Planner ↔ app lesson map\n\n")
        sb.append("- textbook lessons in the planner: $total\n")
        sb.append("- in a book that has a subject in this app: $linkable (سلامت has none)\n")
        sb.append("- linked to an app lesson: $mapped = ${pct(mapped, total)}% of all, ${pct(mapped, linkable)}% of linkable ")
        sb.append("(by lesson number $byNumber, by title $byTitle)\n\n")
        sb.append("## Per book\n\n| book | lessons | linked | % |\n|---|---|---|---|\n")
        rows.groupBy { it.book }.forEach { (b, rs) ->
            val m = rs.count { it.lessonId != null }
            sb.append("| $b | ${rs.size} | $m | ${pct(m, rs.size)} |\n")
        }
        sb.append("\n## Every lesson\n\n| book | n | planner title | app lesson id | app title | how |\n|---|---|---|---|---|---|\n")
        rows.forEach { r ->
            sb.append("| ${r.book} | ${r.n} | ${r.title.replace("|", "/")} | ${r.lessonId ?: "—"} | ${(r.lessonTitle ?: "").replace("|", "/")} | ${r.how ?: (if (r.host == null) "no subject" else "not found")} |\n")
        }
        File(out, "planner-lesson-map.md").writeText(sb.toString())
        File(out, "planner-lesson-map.tsv").writeText(
            "bookId\tlessonNo\tplannerTitle\thostSubject\tgrade\tappLessonId\tappTitle\thow\n" +
                rows.joinToString("\n") { "${it.book}\t${it.n}\t${it.title}\t${it.host ?: ""}\t${it.grade ?: ""}\t${it.lessonId ?: ""}\t${it.lessonTitle ?: ""}\t${it.how ?: ""}" } + "\n"
        )
        File("build/math-shots").apply { mkdirs() }.let { d ->
            File(out, "planner-lesson-map.md").copyTo(File(d, "planner-lesson-map.md"), overwrite = true)
            File(out, "planner-lesson-map.tsv").copyTo(File(d, "planner-lesson-map.tsv"), overwrite = true)
        }
        println("PLANNER_LESSON_MAP total=$total linkable=$linkable mapped=$mapped byNumber=$byNumber byTitle=$byTitle")
        assertTrue("the books list must load", total > 300)
    }
}
