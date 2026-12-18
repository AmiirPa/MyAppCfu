package com.example.ui.learn

import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.normalizedSubjectId
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * پوشش نمودارهای توضیحی («با شکل ببین») و کارت‌های «حفظ کن». هر درس دست‌کم یک کارت دارد (دستی یا خودکار).
 * اعداد در app/build/reports/lesson-diagram-coverage.txt نوشته و در خروجی آزمون چاپ می‌شوند.
 */
class LessonDiagramCoverageTest {
    @Test
    fun everyLessonHasAtLeastOneDiagramCard_andCoverageIsReported() {
        val lessons = FlashcardAndQuizBank.allLessons
        val missing = lessons.filter { LessonDiagramPlanner.plan(it).steps.isEmpty() }
        val all = LessonDiagramPlanner.coverage(lessons)
        val arabic = LessonDiagramPlanner.coverage(lessons) { it == "arabic" || it == "quran" }
        val english = LessonDiagramPlanner.coverage(lessons) { it == "english" }
        val math = LessonDiagramPlanner.coverage(lessons) { it == "math" }
        val report = buildString {
            appendLine("ALL $all")
            appendLine("ARABIC $arabic")
            appendLine("ENGLISH $english")
            appendLine("MATH $math")
            appendLine("missing=${missing.size}")
            val flags = lessons.flatMap { l -> LessonDiagramPlanner.plan(l).flags.map { l.normalizedSubjectId() + "|" + l.id + "|" + it } }
            appendLine("flags=${flags.size}")
            flags.take(400).forEach { appendLine(it) }
        }
        println(report)
        runCatching {
            val dir = File("build/reports").apply { mkdirs() }
            File(dir, "lesson-diagram-coverage.txt").writeText(report)
            // math-shots/ is uploaded as a CI artifact, so the numbers can be read from the run.
            val sdir = File("build/math-shots").apply { mkdirs() }
            File(sdir, "lesson-diagram-coverage.txt").writeText(report)
        }
        // حرکت عربی هرگز از حرفش جدا نمی‌شود: هر کاشی حرف با یک حرف (نه نشانه) شروع می‌شود.
        for (l in lessons) for (st in LessonDiagramPlanner.plan(l).steps) for (b in st.blocks) if (b is DLetters && !b.ltr) {
            for (t in b.tiles) assertTrue("tile starts with a mark in ${l.id}: ${t.letter}", t.letter.isNotEmpty() && !com.example.ui.calm.reading.ArabicScript.isCombiningMark(t.letter[0]))
        }
        assertTrue("lessons without any diagram card: ${missing.take(5).map { it.id }}", missing.isEmpty())
    }
}
