package com.example.data.figures

import com.example.data.curriculum.FlashcardAndQuizBank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class LessonFigureRegistryTest {

    @Test
    fun everyFigureSvgParses() {
        val errors = LessonFigureRegistry.all.mapNotNull { f ->
            runCatching { MiniSvg.parse(f.svg) }.exceptionOrNull()?.let { "${f.id}: ${it.message}" }
        }
        if (errors.isNotEmpty()) fail("شکل‌های نامعتبر:\n" + errors.joinToString("\n"))
    }

    @Test
    fun figureIdsAreUnique() {
        val dup = LessonFigureRegistry.all.groupBy { it.id }.filterValues { it.size > 1 }.keys
        assertTrue("شناسهٔ تکراری شکل: $dup", dup.isEmpty())
    }

    @Test
    fun everyFigurePointsToAnExistingLessonAndStep() {
        val opt = com.example.data.catalog.OptionalLibrary1406
        // درس اختیاری ممکن است شناسهٔ opt-… گرفته باشد؛ شکل با شناسهٔ منبع هم پیدا می‌شود (LessonFigureRegistry.forLesson).
        val optBySource = opt.lessons.associateBy { opt.sourceIdOf(it.id) ?: it.id }
        val byId = optBySource + opt.byId + FlashcardAndQuizBank.allLessons.associateBy { it.id }
        val problems = LessonFigureRegistry.all.mapNotNull { f ->
            val l = byId[f.lessonId] ?: return@mapNotNull "${f.id}: درس ${f.lessonId} وجود ندارد"
            if (f.afterStep < 0 || f.afterStep > l.steps.size) "${f.id}: afterStep=${f.afterStep} ولی درس ${l.steps.size} گام دارد" else null
        }
        if (problems.isNotEmpty()) fail(problems.joinToString("\n"))
    }

    @Test
    fun parserHandlesAnimationsAndStyles() {
        val d = MiniSvg.parse(
            """<svg viewBox="0 0 10 20"><g style="fill:accent;stroke:ink"><circle cx="5" cy="5" r="2"><animate attributeName="r" values="1;3" dur="1s" repeatCount="indefinite"/></circle><text x="1" y="9">سلام<tspan> دنیا</tspan></text></g></svg>"""
        )
        assertEquals(10f, d.width)
        assertEquals(20f, d.height)
        assertTrue(d.hasAnimation)
        val g = d.root.children[0]
        assertEquals("accent", g.attr("fill"))
        assertEquals("سلام دنیا", g.children[1].text)
    }

    @Test(expected = MiniSvg.SvgParseException::class)
    fun unsupportedTagIsRejected() {
        MiniSvg.parse("""<svg viewBox="0 0 1 1"><image href="x.png"/></svg>""")
    }
}
