package com.example.ui.math

import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.ui.components.BidiFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * آزمون یکپارچگی موتور ریاضی با خط لولهٔ واقعی متن برنامه (BidiFormatter) و با کل دادهٔ درسی.
 * Integration of the engine with the real prose pipeline and a validation scan over the whole curriculum.
 */
class MathEngineIntegrationTest {

    private val controls = Regex("[\u2066-\u2069\u202A-\u202E\u200E\u200F\u2063\u2060]")

    @Test
    fun bidi_formatter_renders_latex_as_isolated_islands_and_is_idempotent() {
        val raw = "درآمد کل از رابطهٔ \\(TR=P\\times Q\\) به دست می‌آید و سود \\(\\text{Profit}=TR-TC\\) است."
        val once = BidiFormatter.formatMixedPersianText(raw, true)
        assertFalse("raw LaTeX must never reach the screen: $once", once.contains('\\'))
        assertTrue(MathEngine.unglue(once).contains("\u2066\u2063TR = P × Q\u2063\u2069"))
        assertTrue(MathEngine.unglue(once).contains("\u2066\u2063Profit = TR − TC\u2063\u2069"))
        assertEquals(once, BidiFormatter.formatMixedPersianText(once, true))
        // display formula becomes its own line
        val disp = BidiFormatter.formatMixedPersianText("تراکم:\n\\[D=\\frac{P}{A}\\]", true)
        assertTrue(disp.lines().any { it.replace(controls, "") == "D = P/A" })
    }

    @Test
    fun caret_conversion_and_paren_balancing_never_touch_latex() {
        val raw = "\\(x^{2}+\\left(a_{1}\\right)\\) و a^2"
        val c = BidiFormatter.convertCaretsToSuperscripts(raw)
        assertTrue(c.startsWith("\\(x^{2}+\\left(a_{1}\\right)\\)"))
        assertTrue(c.endsWith("a²"))
        val f = BidiFormatter.formatMixedPersianText(raw, false).replace(controls, "")
        assertTrue(f, f.contains("x² + (a₁)"))
    }

    @Test
    fun year_and_page_ranges_are_not_turned_into_minus() {
        val f = BidiFormatter.formatMixedPersianText("کتاب سال ۱۳۹۴–۱۳۹۵ و صفحات 12-15", true)
        assertFalse("year range became a minus: $f", f.contains("۱۳۹۴−۱۳۹۵"))
        assertFalse("page range became a minus: $f", f.contains("۱۲−۱۵"))
        // real subtraction still gets the math minus
        val m = BidiFormatter.formatMixedPersianText("حاصل 12-5+3=10 است", true).replace(controls, "")
        assertTrue(m, m.contains("۱۲−۵+۳=۱۰") || m.contains("۱۲ − ۵ + ۳ = ۱۰"))
    }

    @Test
    fun every_latex_formula_in_the_curriculum_is_valid() {
        val texts = ArrayList<Pair<String, String>>()
        FlashcardAndQuizBank.allLessons.forEach { l ->
            fun add(s: String) { if (s.isNotEmpty()) texts.add(l.id to s) }
            add(l.title); add(l.subtitle); add(l.whyStudentsStruggle)
            l.steps.forEach { add(it.title); add(it.simpleExplanation); add(it.visualDiagramText); add(it.memoryTrick) }
            l.goldenFormulas.forEach(::add)
            l.workedExamples.forEach { add(it.question); add(it.stepByStepSolution); add(it.commonTrapAlert) }
            add(l.miniCheck.question); l.miniCheck.options.forEach(::add); add(l.miniCheck.explanation)
            l.keyPoints.forEach(::add); l.examTraps.forEach(::add)
        }
        FlashcardAndQuizBank.quizQuestions.forEach { q ->
            listOf(q.questionText, q.zeroLevelSolution, q.shortcutTechnique).plus(q.options).forEach { texts.add(q.id to it) }
        }
        FlashcardAndQuizBank.flashcards.forEach { c -> listOf(c.frontQuestion, c.backAnswer, c.memoryHook).forEach { texts.add(c.id to it) } }

        val bad = ArrayList<String>()
        var formulas = 0
        for ((id, t) in texts) {
            // a Kotlin escape such as "\f" or "\t" written instead of "\\frac"/"\\times" silently corrupts LaTeX
            if (t.any { it == '\u000C' || it == '\u0008' }) bad.add("$id: control character (lost backslash?) in «${t.take(60)}»")
            if (!MathSegmenter.mayContainMath(t)) continue
            for (seg in MathSegmenter.split(t)) {
                if (seg !is MathSegmenter.Segment.Math || seg.delimiter == MathSegmenter.Delimiter.RENDERED) continue
                formulas++
                if (!seg.closed) bad.add("$id: unclosed delimiter in «${seg.source.take(60)}»")
                val r = MathEngine.parse(seg.source)
                if (r is MathEngine.ParseResult.Failure) bad.add("$id: ${r.error} in «${seg.source.take(80)}»")
            }
        }
        println("MathEngine curriculum scan: ${texts.size} strings, $formulas LaTeX formulas")
        assertTrue("invalid formulas:\n" + bad.take(40).joinToString("\n"), bad.isEmpty())
    }

    /**
     * Source-level guarantee: every explicit LaTeX formula (\( \) or \[ \]) written in any curriculum data file is
     * valid, whether or not the lesson that holds it is reachable through FlashcardAndQuizBank (some banks are
     * merged or overridden at runtime, so the runtime scan above cannot see every string).
     */
    @Test
    fun every_latex_formula_in_curriculum_source_files_is_valid() {
        val dir = listOf("src/main/java/com/example/data/curriculum", "app/src/main/java/com/example/data/curriculum")
            .map { java.io.File(it) }.firstOrNull { it.isDirectory } ?: error("curriculum source dir not found from ${java.io.File(".").absolutePath}")
        val literal = Regex("\"((?:[^\"\\\\\n]|\\\\.)*)\"")
        val bad = ArrayList<String>()
        val perFile = sortedMapOf<String, Int>()
        dir.listFiles { f -> f.extension == "kt" }!!.forEach { f ->
            val src = f.readText()
            for (m in literal.findAll(src)) {
                // regex patterns in code (Regex("\\(…")) are not content
                if (src.substring(maxOf(0, m.range.first - 6), m.range.first).endsWith("Regex(")) continue
                val raw = m.groupValues[1]
                if (!raw.contains("\\\\(") && !raw.contains("\\\\[")) continue
                val t = raw.replace("\\\\", "\u0000").replace("\\n", "\n").replace("\\\"", "\"").replace("\\$", "$").replace("\u0000", "\\")
                for (seg in MathSegmenter.split(t)) {
                    if (seg !is MathSegmenter.Segment.Math) continue
                    if (seg.delimiter != MathSegmenter.Delimiter.PAREN && seg.delimiter != MathSegmenter.Delimiter.BRACKET) continue
                    perFile[f.name] = (perFile[f.name] ?: 0) + 1
                    if (!seg.closed) bad.add("${f.name}: unclosed delimiter in «${seg.source.take(60)}»")
                    val r = MathEngine.parse(seg.source)
                    if (r is MathEngine.ParseResult.Failure) bad.add("${f.name}: ${r.error} in «${seg.source.take(80)}»")
                }
            }
        }
        println("MathEngine source scan: ${perFile.values.sum()} LaTeX formulas in ${perFile.size} files: $perFile")
        assertTrue("no LaTeX formulas found in curriculum sources", perFile.isNotEmpty())
        assertTrue("invalid formulas:\n" + bad.take(40).joinToString("\n"), bad.isEmpty())
    }
}
