package com.example.data.curriculum

import org.junit.Test
import java.io.File

/**
 * گزارش فقط‌خواندنی برای ممیزی درس‌های ناقص (LESSON_GAPS.md).
 * هیچ دادهٔ درسی را تغییر نمی‌دهد؛ فقط درس‌های زندهٔ مسیر اصلی را (غنی‌شده، همان چیزی که کاربر می‌بیند)
 * در app/build/reports/lesson-gaps/ می‌نویسد تا در CI به‌عنوان artifact بارگذاری شود.
 */
class LessonGapsDumpTest {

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
    fun dumpLiveLessonsForGapAudit() {
        val dir = File("build/reports/lesson-gaps")
        dir.mkdirs()
        val lessons = FlashcardAndQuizBank.allLessons
        File(dir, "lessons.jsonl").bufferedWriter().use { w ->
            lessons.forEach { raw ->
                val l = runCatching { FlashcardAndQuizBank.getEnrichedLesson(raw) }.getOrDefault(raw)
                val practice = LessonPracticeBank1406.forLesson(l.id)
                val slot = BookIndex1406.slot(l.id)
                val pm = PhiloMathBookIndex1406.entry(l.id)
                w.write("{")
                w.write("\"id\":${q(l.id)},\"subject\":${q(l.normalizedSubjectId())},\"rawSubject\":${q(l.subjectId)},")
                w.write("\"grade\":${q(l.grade.name)},\"chapterNumber\":${l.chapterNumber},\"chapterTitle\":${q(l.chapterTitle)},")
                w.write("\"bookTitle\":${q(l.bookTitle)},\"sectionNumber\":${l.sectionNumber},\"sectionType\":${q(l.sectionType.name)},")
                w.write("\"levelBadge\":${q(l.levelBadge)},\"title\":${q(l.title)},\"subtitle\":${q(l.subtitle)},")
                w.write("\"why\":${q(l.whyStudentsStruggle)},\"minutes\":${l.estimatedMinutes},")
                w.write("\"bookSlot\":${if (slot == null) "null" else "{\"folder\":${slot.folderNum},\"lesson\":${slot.lesson},\"sub\":${slot.sub}}"},")
                w.write("\"v7PhiloMath\":${if (pm == null) "null" else pm.bookLessonNum.toString()},")
                w.write("\"v7Arabic\":${ArabicBookIndex1406.bookLessonNum(l.id)?.toString() ?: "null"},")
                w.write("\"steps\":[")
                w.write(l.steps.joinToString(",") { st ->
                    "{\"n\":${st.stepNumber},\"t\":${q(st.title)},\"x\":${q(st.simpleExplanation)},\"d\":${q(st.visualDiagramText)},\"m\":${q(st.memoryTrick)}}"
                })
                w.write("],\"formulas\":${arr(l.goldenFormulas)},")
                w.write("\"examples\":[")
                w.write(l.workedExamples.joinToString(",") { e -> "{\"q\":${q(e.question)},\"s\":${q(e.stepByStepSolution)},\"t\":${q(e.commonTrapAlert)}}" })
                w.write("],\"mini\":{\"q\":${q(l.miniCheck.question)},\"o\":${arr(l.miniCheck.options)},\"c\":${l.miniCheck.correctIndex},\"e\":${q(l.miniCheck.explanation)}},")
                w.write("\"keyPoints\":${arr(l.keyPoints)},\"traps\":${arr(l.examTraps)},")
                w.write("\"glossary\":${l.glossary.joinToString(",", "[", "]") { g -> "[${q(g.term)},${q(g.meaning)}]" }},")
                w.write("\"practice\":${practice.size}")
                w.write("}\n")
            }
        }
        File(dir, "paths.tsv").bufferedWriter().use { w ->
            listOf(
                "elementary" to LearningPathElementary1406.steps,
                "middle" to LearningPathMiddle1406.steps,
                "high" to LearningPath1406.steps
            ).forEach { (name, steps) ->
                steps.forEach { s -> w.write("$name\t${s.stepNumber}\t${s.status}\t${s.title}\t${s.lessonIds.joinToString(",")}\t${s.gapNote}\n") }
            }
        }
        File(dir, "bookindex.tsv").bufferedWriter().use { w ->
            BookIndex1406.slots.forEach { (id, s) -> w.write("$id\t${s.folderNum}\t${s.lesson}\t${s.sub}\t${s.folderTitle}\t${s.title ?: ""}\n") }
        }
        println("LESSON_GAPS_DUMP: ${lessons.size} lessons -> ${dir.absolutePath}")
    }
}
