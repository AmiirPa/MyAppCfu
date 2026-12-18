package com.example.data.curriculum

import com.example.data.catalog.OptionalLibrary1406
import org.junit.Test
import java.io.File

/**
 * گزارش فقط‌خواندنی: درس‌های پایهٔ هفتم تا نهم (متوسطهٔ اول) که در «کتابخانهٔ اختیاری» هستند،
 * برای ممیزی و ساخت لایهٔ «خیلی ساده». هیچ داده‌ای را تغییر نمی‌دهد؛ فقط در app/build/reports/lesson-gaps/ می‌نویسد.
 */
class MiddleLessonsDumpTest {

    private fun esc(s: String): String {
        val sb = StringBuilder(s.length + 8)
        for (c in s) {
            when (c) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> if (c < ' ') sb.append(String.format("\\u%04x", c.code)) else sb.append(c)
            }
        }
        return sb.toString()
    }

    private fun q(s: String) = "\"" + esc(s) + "\""
    private fun arr(xs: List<String>) = xs.joinToString(",", "[", "]") { q(it) }

    @Test
    fun dumpMiddleSchoolLessons() {
        val dir = File("build/reports/lesson-gaps")
        dir.mkdirs()
        var n = 0
        File(dir, "middle-lessons.jsonl").bufferedWriter().use { w ->
            OptionalLibrary1406.sections.forEach { sec ->
                sec.lessons.forEach { l ->
                    if (l.grade.number !in 7..9) return@forEach
                    n++
                    w.write("{")
                    w.write("\"id\":${q(l.id)},\"sourceId\":${q(OptionalLibrary1406.sourceIdOf(l.id) ?: l.id)},\"section\":${q(sec.id)},")
                    w.write("\"subject\":${q(l.subjectId)},\"grade\":${q(l.grade.name)},\"gradeNumber\":${l.grade.number},")
                    w.write("\"chapterNumber\":${l.chapterNumber},\"chapterTitle\":${q(l.chapterTitle)},\"bookTitle\":${q(l.bookTitle)},")
                    w.write("\"sectionNumber\":${l.sectionNumber},\"sectionType\":${q(l.sectionType.name)},\"orderIndex\":${l.orderIndex},")
                    w.write("\"levelBadge\":${q(l.levelBadge)},\"title\":${q(l.title)},\"subtitle\":${q(l.subtitle)},")
                    w.write("\"why\":${q(l.whyStudentsStruggle)},\"minutes\":${l.estimatedMinutes},")
                    w.write("\"steps\":[")
                    w.write(l.steps.joinToString(",") { st ->
                        "{\"n\":${st.stepNumber},\"t\":${q(st.title)},\"x\":${q(st.simpleExplanation)},\"d\":${q(st.visualDiagramText)},\"m\":${q(st.memoryTrick)}}"
                    })
                    w.write("],\"formulas\":${arr(l.goldenFormulas)},")
                    w.write("\"examples\":[")
                    w.write(l.workedExamples.joinToString(",") { e -> "{\"q\":${q(e.question)},\"s\":${q(e.stepByStepSolution)},\"t\":${q(e.commonTrapAlert)}}" })
                    w.write("],\"mini\":{\"q\":${q(l.miniCheck.question)},\"o\":${arr(l.miniCheck.options)},\"c\":${l.miniCheck.correctIndex},\"e\":${q(l.miniCheck.explanation)}},")
                    w.write("\"keyPoints\":${arr(l.keyPoints)},\"traps\":${arr(l.examTraps)},")
                    w.write("\"glossary\":${l.glossary.joinToString(",", "[", "]") { g -> "[${q(g.term)},${q(g.meaning)}]" }}")
                    w.write("}\n")
                }
            }
        }
        File(dir, "optional-sections.tsv").bufferedWriter().use { w ->
            OptionalLibrary1406.sections.forEach { s -> w.write("${s.id}\t${s.title}\t${s.lessons.size}\t${s.lessons.count { it.grade.number in 7..9 }}\n") }
        }
        println("MIDDLE_LESSONS_DUMP: $n lessons -> ${dir.absolutePath}")
    }
}
