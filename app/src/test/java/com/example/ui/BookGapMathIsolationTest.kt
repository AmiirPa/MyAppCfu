package com.example.ui

import com.example.data.curriculum.BookGapLessons1406
import com.example.ui.components.MathRunIsolator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** فرمول‌های درس‌های جامانده با MathRunIsolator در جزیرهٔ LRI…PDI قرار می‌گیرند و هیچ نویسه‌ای گم نمی‌شود. */
class BookGapMathIsolationTest {
    private val controls = Regex("[\u2066-\u2069\u2060]")

    private fun lines(): List<String> = BookGapLessons1406.lessons.filter { it.subjectId == "math" }.flatMap { l ->
        l.steps.flatMap { (it.simpleExplanation + "\n" + it.visualDiagramText).split('\n') } +
            l.goldenFormulas + l.workedExamples.flatMap { (it.question + "\n" + it.stepByStepSolution).split('\n') }
    }.filter { it.isNotBlank() }

    @Test
    fun formulasAreIsolated_andNothingIsLost() {
        var isolatedLines = 0
        lines().forEach { line ->
            val out = MathRunIsolator.isolate(line)
            assertEquals("text changed: $line", line, out.replace(controls, ""))
            assertEquals("unbalanced isolate in: $out", out.count { it == MathRunIsolator.LRI }, out.count { it == MathRunIsolator.PDI })
            if (out.contains(MathRunIsolator.LRI)) isolatedLines++
        }
        assertTrue("too few isolated formula lines ($isolatedLines)", isolatedLines >= 30)
    }
}
