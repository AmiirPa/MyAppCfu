package com.example.ui.wash

import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.normalizedSubjectId
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * redesign-wash: پوشش نمودارهای توضیحی. هر درس دست‌کم یک کارت دارد (دستی یا خودکار).
 * اعداد در app/build/reports/wash-diagram-coverage.txt نوشته و در خروجی آزمون چاپ می‌شوند.
 */
class WashDiagramCoverageTest {
    @Test
    fun everyLessonHasAtLeastOneDiagramCard_andCoverageIsReported() {
        val lessons = FlashcardAndQuizBank.allLessons
        val missing = lessons.filter { WashDiagramPlanner.plan(it).steps.isEmpty() }
        val all = WashDiagramPlanner.coverage(lessons)
        val arabic = WashDiagramPlanner.coverage(lessons) { it == "arabic" || it == "quran" }
        val english = WashDiagramPlanner.coverage(lessons) { it == "english" }
        val math = WashDiagramPlanner.coverage(lessons) { it == "math" }
        val report = buildString {
            appendLine("ALL $all")
            appendLine("ARABIC $arabic")
            appendLine("ENGLISH $english")
            appendLine("MATH $math")
            appendLine("missing=${missing.size}")
            val flags = lessons.flatMap { l -> WashDiagramPlanner.plan(l).flags.map { l.normalizedSubjectId() + "|" + l.id + "|" + it } }
            appendLine("flags=${flags.size}")
            flags.take(400).forEach { appendLine(it) }
        }
        println(report)
        runCatching {
            val dir = File("build/reports").apply { mkdirs() }
            File(dir, "wash-diagram-coverage.txt").writeText(report)
            // math-shots/ is uploaded as a CI artifact, so the numbers can be read from the run.
            val sdir = File("build/math-shots").apply { mkdirs() }
            File(sdir, "wash-diagram-coverage.txt").writeText(report)
        }
        assertTrue("lessons without any diagram card: ${missing.take(5).map { it.id }}", missing.isEmpty())
    }
}
