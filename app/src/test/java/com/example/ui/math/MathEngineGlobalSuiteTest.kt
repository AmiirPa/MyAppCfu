package com.example.ui.math

import com.example.ui.components.BidiFormatter
import com.example.ui.components.MathRunIsolator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * مجموعهٔ تست اجباری موتور ریاضی (بخش‌های A تا J دستورالعمل) + صفحهٔ واقعی «مرور پاسخ‌ها».
 *
 * A–H: every formula of the spec parses, never shows raw LaTeX, keeps operand/digit order and gets a real minus.
 * I: Persian prose mixed with math (and undelimited math such as `A − (A − C) = A ∩ C`) is isolated as LTR runs.
 * J: the visual half lives in [ExamReviewMathShotsTest] (PNG shots of the real screen); here the strings it draws.
 */
class MathEngineGlobalSuiteTest {

    private val controls = Regex("[\u2066-\u2069\u2060\u2063\u200E\u200F\u202A-\u202E]")
    private fun lin(s: String) = MathEngine.linearize(s, persianDigits = false)
    private fun linFa(s: String) = MathEngine.linearize(s, persianDigits = true)
    private fun islands(s: String): List<String> {
        val out = ArrayList<String>()
        var i = s.indexOf(MathEngine.LRI)
        while (i >= 0) {
            var depth = 0
            var j = i
            while (j < s.length) {
                if (s[j] == MathEngine.LRI) depth++ else if (s[j] == MathEngine.PDI) { depth--; if (depth == 0) break }
                j++
            }
            out.add(s.substring(i + 1, minOf(j, s.length)).replace(controls, ""))
            i = s.indexOf(MathEngine.LRI, j + 1)
        }
        return out
    }
    private fun assertRendered(src: String) {
        val r = MathEngine.parse(src)
        assertTrue("does not parse: $src ($r)", r is MathEngine.ParseResult.Success)
        val l = lin(src)
        // no backslash and no LaTeX group braces ({ … } of a case system is drawn with spaces: «{ 2x + y = 5 ; … }»)
        assertFalse("raw LaTeX in «$l» for $src", l.contains('\\') || Regex("\\{\\S|\\S\\}").containsMatchIn(l))
    }
    private fun digits(s: String) = s.filter { it in '0'..'9' }

    // ---------- A. Basic arithmetic / Part 7 ----------
    @Test fun a_basic_arithmetic_and_signs() {
        mapOf(
            "12 + 5 = 17" to "12 + 5 = 17",
            "12 - 5 = 7" to "12 − 5 = 7",
            "-8 + 3 = -5" to "−8 + 3 = −5",
            "7 - (-4) = 11" to "7 − (−4) = 11",
            "-3 \\times (-2) = 6" to "−3 × (−2) = 6",
            "15 \\div (-3) = -5" to "15 ÷ (−3) = −5",
            "4 + (-7) - 2 = -5" to "4 + (−7) − 2 = −5",
            "(-12) + 8 = -4" to "(−12) + 8 = −4",
            "-(-5) = 5" to "−(−5) = 5"
        ).forEach { (src, expected) ->
            assertRendered(src)
            assertEquals(src, expected, lin(src))
            assertEquals("operand order: $src", digits(src), digits(lin(src)))
        }
        assertEquals("−۸ + ۳ = −۵", linFa("-8 + 3 = -5"))
    }

    // ---------- B. Number ordering / Part 8 ----------
    @Test fun b_number_ordering_and_numerals() {
        assertEquals("123456 + 789 = 124245", lin("123456 + 789 = 124245"))
        assertEquals("12.35 − 4.75 = 7.60", lin("12.35 - 4.75 = 7.60"))
        assertEquals("−125.75 + 45.25 = −80.5", lin("-125.75 + 45.25 = -80.5"))
        assertEquals("۱۲۳۴۵۶", linFa("123456"))
        assertEquals("۱۲۳۴۵۶", linFa("۱۲۳۴۵۶"))
        assertEquals("123456", lin("۱۲۳۴۵۶"))
        // thousands and decimal separators survive in both scripts
        assertEquals("1,234.56", lin("1,234.56"))
        assertEquals("۱٬۲۳۴٫۵۶", linFa("1,234.56"))
        assertEquals("۱٬۲۳۴٫۵۶", linFa("۱٬۲۳۴٫۵۶"))
        assertEquals("−۱۵٫۷۵%", linFa("-۱۵٫۷۵\\%"))
        assertEquals("3.5 × 10⁶", lin("3.5 \\times 10^6"))
        // f(1, 2) keeps its argument comma
        assertTrue(lin("f(1,2)").contains("1, 2"))
    }

    // ---------- C–F. Structures ----------
    @Test fun c_to_f_structures_render_without_raw_latex() {
        listOf(
            "\\frac{2}{3} + \\frac{1}{4} = \\frac{11}{12}", "\\frac{a+b}{c+d}", "x^{2}+2x+1=(x+1)^2",
            "\\sqrt{25}=5", "\\sqrt{x^2+y^2}", "\\sqrt[3]{27}=3",
            "2x+3=7", "x=\\frac{-b\\pm\\sqrt{b^2-4ac}}{2a}", "\\begin{cases}2x+y=5\\\\x-y=1\\end{cases}",
            "\\lim_{x\\to 0}\\frac{\\sin x}{x}=1", "\\int_0^1 x^2\\,dx=\\frac{1}{3}", "\\sum_{i=1}^{n}i=\\frac{n(n+1)}{2}",
            "\\begin{bmatrix}1&2\\\\3&4\\end{bmatrix}"
        ).forEach(::assertRendered)
        assertEquals("2/3 + 1/4 = 11/12", lin("\\frac{2}{3} + \\frac{1}{4} = \\frac{11}{12}"))
        assertEquals("x² + 2x + 1 = (x + 1)²", lin("x^{2}+2x+1=(x+1)^2"))
        assertEquals("∛27 = 3", lin("\\sqrt[3]{27}=3"))
        assertEquals("x = (−b ± √(b² − 4ac))/(2a)", lin("x=\\frac{-b\\pm\\sqrt{b^2-4ac}}{2a}"))
        assertEquals("{ 2x + y = 5 ; x − y = 1 }", lin("\\begin{cases}2x+y=5\\\\x-y=1\\end{cases}"))
    }

    // ---------- G–H. Economics and geography (no subject whitelist: detection is by structure) ----------
    @Test fun g_h_economics_and_geography() {
        mapOf(
            "TR=P\\times Q" to "TR = P × Q",
            "Profit=TR-TC" to "Profit = TR − TC",
            "Growth\\ Rate=\\frac{New-Old}{Old}\\times100" to "Growth Rate = (New − Old)/(Old) × 100",
            "Population\\ Density=\\frac{Population}{Area}" to "Population Density = (Population)/(Area)",
            "Scale=\\frac{Map\\ Distance}{Ground\\ Distance}" to "Scale = (Map Distance)/(Ground Distance)",
            "Temperature\\ Difference=T_2-T_1" to "Temperature Difference = T₂ − T₁"
        ).forEach { (src, expected) -> assertRendered(src); assertEquals(src, expected, lin(src)) }
        // undelimited forms in prose are found by the tokenizer
        val prose = "در اقتصاد TR = P × Q و Profit = TR - TC و در جغرافیا تراکم ۱۲۰۰۰ / ۴۰ = ۳۰۰ نفر است."
        assertEquals(listOf("TR = P × Q", "Profit = TR − TC", "۱۲۰۰۰ / ۴۰ = ۳۰۰"), islands(MathEngine.isolateInline(prose)))
    }

    // ---------- I. Persian RTL mixed with mathematics ----------
    @Test fun i_persian_prose_with_math() {
        val plain = listOf(
            "اگر قیمت یک کالا ۱۲ واحد باشد و ۵ واحد افزایش یابد، قیمت جدید چقدر است؟",
            "جمعیت یک منطقه ۱۲۰۰۰ نفر و مساحت آن ۴۰ کیلومتر مربع است. تراکم جمعیت را محاسبه کنید.",
            "در اقتصاد، اگر درآمد کل ۵۰۰ و هزینه کل ۳۵۰ باشد، سود برابر است با:"
        )
        // numbers alone (prices, populations, years) are never turned into formulas and no character is lost
        plain.forEach { s ->
            val out = MathEngine.formatProse(s, persianDigits = true)
            assertTrue("plain sentence got an island: $out", islands(out).isEmpty())
            assertEquals(s, out.replace(controls, ""))
        }
        val withFormula = "در اقتصاد، اگر درآمد کل ۵۰۰ و هزینه کل ۳۵۰ باشد، سود برابر است با: \\(500-350=150\\) واحد."
        val out = MathEngine.formatProse(withFormula, persianDigits = true)
        assertEquals(listOf("۵۰۰ − ۳۵۰ = ۱۵۰"), islands(out))
        assertFalse(out.contains("\\("))
        // a formula inside prose keeps its own LTR order: the island is a contiguous LTR unit
        assertTrue(out.indexOf("سود برابر است با") < out.indexOf(MathEngine.LRI))
    }

    // ---------- The real screen: past-exam review, دی ۱۴۰۱ ریاضی سؤال ۱ ----------
    @Test fun real_screen_options_and_explanation_are_isolated_in_order() {
        listOf("A ∩ (B ∪ C)", "(A ∩ B) ∪ (A ∩ C)", "(A − (A − B)) ∪ (A − (A − C))", "(A − (A ∩ B)) ∩ (A ∩ C)").forEach { opt ->
            val out = MathEngine.formatProse(opt, persianDigits = true)
            assertEquals("option must be ONE LTR island in written order: $out", listOf(opt), islands(out))
            assertTrue(MathEngine.isStandaloneFormulaLine(out))
        }
        val expl = "ناحیهٔ هاشورخورده «هر جای A که در B یا C هم هست» است، یعنی A ∩ (B ∪ C)، که با قانون پخش همان " +
            "(A ∩ B) ∪ (A ∩ C) است (گزینه‌های ۱ و ۲ درست). چون A − (A − C) = A ∩ C و A − (A − B) = A ∩ B، گزینهٔ ۳ هم همان است."
        val isl = islands(MathEngine.formatProse(expl, persianDigits = true))
        assertTrue(isl.toString(), isl.containsAll(listOf("A ∩ (B ∪ C)", "(A ∩ B) ∪ (A ∩ C)", "A − (A − C) = A ∩ C", "A − (A − B) = A ∩ B")))
        // ASCII hyphen written as set difference becomes U+2212 only inside the formula
        assertEquals(listOf("A − (A − C) = A ∩ C"), islands(MathEngine.isolateInline("چون A - (A - C) = A ∩ C است")))
    }

    // ---------- Answer sheets (cfu-answers report): options, primes, step chains ----------
    @Test fun answer_sheet_options_primes_and_steps_keep_order() {
        listOf("(A∪B)′", "(A′∩B′)′", "(A∪B′)∩(A′∪B)", "[(B−A)−C]∪[(C−B)−A]", "[B−(A∩C)]∪[C−(A∩B)]").forEach { opt ->
            val out = MathEngine.formatProse(opt, persianDigits = true)
            assertEquals("option must be ONE LTR island in written order (prime on the right): $out", listOf(opt), islands(out))
        }
        val step = "هاشور دو تکه است: تکه‌ای از B که نه در A است و نه در C، یعنی (B−A)−C، و تکه‌ای از C که نه در A است و نه در B، یعنی (C−B)−A."
        assertTrue(islands(MathEngine.formatProse(step, true)).containsAll(listOf("(B−A)−C", "(C−B)−A")))
        val chain = "۲. چون A − (A − B) = A ∩ B، گزینهٔ ۳ هم همان است."
        assertTrue(islands(MathEngine.formatProse(chain, true)).contains("A − (A − B) = A ∩ B"))
        assertEquals(listOf("A − (A − B) = A ∩ B"), islands(MathEngine.formatProse("A − (A − B) = A ∩ B", true)))
    }

    // ---------- Links are not math ----------
    @Test fun urls_are_kept_exactly() {
        val url = "https://dl.aligebra.com/PACKAGES/31/558/3.pdf"
        val out = MathEngine.formatProse("پاسخ: گزینهٔ ۴ (کلید اولیهٔ رسمی — $url).", persianDigits = true)
        assertTrue(out, out.contains("\u2066$url\u2069"))
        assertTrue(out.endsWith(")."))
    }

    // ---------- Part 7: unary vs binary minus, hyphens in prose ----------
    @Test fun minus_roles_from_tokens() {
        fun roles(s: String): List<ProseMathTokenizer.DashRole> {
            val t = ProseMathTokenizer.tokenize(s)
            return t.indices.filter { t[it].type == ProseMathTokenizer.T.DASH }.map { ProseMathTokenizer.dashRole(s, t, it) }
        }
        val U = ProseMathTokenizer.DashRole.UNARY; val B = ProseMathTokenizer.DashRole.BINARY; val X = ProseMathTokenizer.DashRole.TEXT
        assertEquals(listOf(B, U), roles("7 - (-4)"))
        assertEquals(listOf(U, U), roles("-(-5)"))
        assertEquals(listOf(U, B, U), roles("-8 - -3"))
        assertEquals(listOf(X), roles("well-known"))
        assertEquals(listOf(X), roles("صفحهٔ ۱۲-۱۵"))
        assertEquals(listOf(X), roles("سال‌های ۱۳۹۴–۱۳۹۵"))
        // prose dashes and hyphens are never rewritten
        val prose = "- نکته: well-known و صفحهٔ ۱۲-۱۵ و سال‌های ۱۳۹۴–۱۳۹۵ — پایان"
        assertEquals(prose, MathEngine.isolateInline(prose).replace(controls, ""))
        assertFalse(MathEngine.isolateInline(prose).contains('−'))
        // a negative number in prose is isolated so its sign stays on its left
        assertEquals(listOf("−۵", "۷ − (−۴) = ۱۱"), islands(MathEngine.isolateInline("دما -۵ درجه و ۷ - (-۴) = ۱۱ است")))
    }

    // ---------- Part 11: no false positives ----------
    @Test fun dates_years_ranges_ids_are_not_math() {
        listOf(
            "سال ۱۳۵۷ انقلاب (۲۲ بهمن) شد.", "تاریخ ۱۴۰۱/۰۲/۰۳ ثبت شد.", "کسر ۳/۴ را ساده کن.",
            "صفحهٔ ۱۲ - ۱۵ را بخوان.", "شابک 978-964-05-1234-5 است.", "سؤال ۱۲ از دفترچهٔ ۲", "۲۰٪ تخفیف"
        ).forEach { s -> assertTrue("false positive: $s", islands(MathRunIsolator.isolate(s)).isEmpty()) }
    }

    // ---------- Part 14: fallback ----------
    @Test fun broken_latex_never_shows_raw_source() {
        MathErrorLog.clear()
        listOf("\\frac{a}{", "\\sqrt{x", "x^{2", "\\unknowncmd{3}+1").forEach { bad ->
            val l = lin(bad)
            assertFalse("raw LaTeX in fallback «$l»", l.contains('\\') || l.contains('{') || l.contains('}'))
        }
        assertTrue("errors are logged, not silently dropped", MathErrorLog.recent().isNotEmpty())
        val shown = MathEngine.formatProse("مقدار \\(\\frac{a}{\\) را بیابید", persianDigits = true)
        assertFalse(shown.contains('\\'))
    }

    // ---------- Engine is idempotent (stored text can be re-formatted safely) ----------
    @Test fun formatting_is_idempotent_and_lossless() {
        val s = "یعنی A ∩ (B ∪ C)، و \\(x^{2}-4=0\\) و ۵۰۰ − ۳۵۰ = ۱۵۰"
        val once = MathEngine.isolateInline(s, true)
        assertEquals(once, MathEngine.isolateInline(once, true))
        val f1 = BidiFormatter.formatMixedPersianText(s, true)
        assertEquals(f1, BidiFormatter.formatMixedPersianText(f1, true))
    }
}
