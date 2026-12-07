package com.example.ui.math

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * آزمون‌های موتور مرکزی ریاضی: تجزیه، تشخیص، جهت‌دهی دوطرفه، منفی، ارقام و خطا.
 * Unit tests for the central math engine (pure JVM; groups A–J of the spec + parser/detector/BiDi/minus/numerals).
 */
class MathEngineTest {

    @Before
    fun reset() {
        MathEngine.clearCacheForTests()
        MathErrorLog.clear()
    }

    private fun lin(src: String, persian: Boolean = false) = MathEngine.linearize(src, persian)
    private fun ok(src: String): MathNode {
        val r = MathEngine.parse(src)
        assertTrue("must parse: $src → $r", r is MathEngine.ParseResult.Success)
        return (r as MathEngine.ParseResult.Success).node
    }

    /** Tiny evaluator over the linear form: proves operand/operator order and signs survive. */
    private fun eval(expr: String): Double {
        val s = MathNumerals.localize(expr, persian = false).replace(" ", "").replace('−', '-')
        var i = 0
        fun peek() = if (i < s.length) s[i] else '\u0000'
        lateinit var parseExpr: () -> Double
        fun parseFactor(): Double {
            if (peek() == '-') { i++; return -parseFactor() }
            if (peek() == '+') { i++; return parseFactor() }
            if (peek() == '(') { i++; val v = parseExpr(); check(peek() == ')') { "missing ) in $s" }; i++; return v }
            val st = i
            while (i < s.length && (s[i].isDigit() || s[i] == '.')) i++
            return s.substring(st, i).toDouble()
        }
        fun parseTerm(): Double {
            var v = parseFactor()
            while (peek() == '×' || peek() == '÷' || peek() == '*' || peek() == '/') {
                val op = s[i++]; val r = parseFactor()
                v = if (op == '×' || op == '*') v * r else v / r
            }
            return v
        }
        parseExpr = {
            var v = parseTerm()
            while (peek() == '+' || peek() == '-') { val op = s[i++]; val r = parseTerm(); v = if (op == '+') v + r else v - r }
            v
        }
        val v = parseExpr()
        check(i == s.length) { "trailing input in $s at $i" }
        return v
    }

    private fun checkEquation(src: String) {
        val l = lin(src)
        val parts = l.split("=")
        assertEquals("one '=' in $l", 2, parts.size)
        assertEquals("value of $l", eval(parts[1]), eval(parts[0]), 1e-9)
    }

    // ───── Group A: basic arithmetic with signs (spec Part 6 list) ─────
    @Test fun groupA_minus_cases_keep_order_and_value() {
        listOf(
            "12-5+3=10", "-8+5=-3", "7-(-4)=11", "-3\\times(-2)=6", "15\\div(-3)=-5",
            "4+(-7)-2=-5", "(-12)+8=-4", "-(-5)=5"
        ).forEach { checkEquation(it) }
        assertEquals("12 − 5 + 3 = 10", lin("12-5+3=10"))
        assertEquals("−8 + 5 = −3", lin("-8+5=-3"))
        assertEquals("7 − (−4) = 11", lin("7-(-4)=11"))
        assertEquals("−3 × (−2) = 6", lin("-3\\times(-2)=6"))
        assertEquals("−(−5) = 5", lin("-(-5)=5"))
    }

    // ───── Group B: ordering of operands, decimals ─────
    @Test fun groupB_order_and_decimals() {
        checkEquation("123456+789=124245")
        checkEquation("12.35-4.75=7.60")
        checkEquation("-125.75+45.25=-80.5")
        assertEquals("۱۲٫۳۵ − ۴٫۷۵ = ۷٫۶۰", lin("12.35-4.75=7.60", persian = true))
        assertEquals("۱۲۳۴۵۶ + ۷۸۹ = ۱۲۴۲۴۵", lin("123456+789=124245", persian = true))
    }

    // ───── Group C: fractions and powers ─────
    @Test fun groupC_fractions_powers() {
        assertEquals("(a + b)/2", lin("\\frac{a+b}{2}"))
        assertEquals("x² + y²", lin("x^{2}+y^{2}"))
        assertEquals("x₁ + x₂", lin("x_{1}+x_{2}"))
        assertEquals("aᵐ⁺ⁿ", lin("a^{m+n}"))
        val f = ok("\\frac{\\frac{1}{2}}{3}")
        assertTrue(f is MathNode.Fraction && f.numerator is MathNode.Fraction)
        assertEquals("3.5 × 10⁶", lin("3.5\\times10^{6}"))
        // a fraction glued to the next factor keeps its meaning in linear text
        assertEquals("1 + (1/18)π", lin("1+\\frac{1}{18}\\pi"))
    }

    // ───── Group D: roots ─────
    @Test fun groupD_roots() {
        assertEquals("√16 = 4", lin("\\sqrt{16}=4"))
        assertEquals("∛8 = 2", lin("\\sqrt[3]{8}=2"))
        assertEquals("√(x² + 1)", lin("\\sqrt{x^{2}+1}"))
        val r = ok("\\sqrt[n]{a}")
        assertTrue(r is MathNode.Root && r.index != null)
    }

    // ───── Group E: equations, quadratic formula, cases ─────
    @Test fun groupE_equations() {
        val q = lin("x=\\frac{-b\\pm\\sqrt{b^{2}-4ac}}{2a}")
        assertEquals("x = (−b ± √(b² − 4ac))/(2a)", q)
        val cases = ok("f(x)=\\begin{cases} x, & x\\geq 0 \\\\ -x, & x<0 \\end{cases}")
        val c = (cases as MathNode.Row).children.last()
        assertTrue(c is MathNode.Cases && c.rows.size == 2)
        assertTrue(lin("|x|=\\begin{cases} x & x\\geq 0 \\\\ -x & x<0 \\end{cases}").contains("x ≥ 0"))
        assertEquals("|x − 3| ≤ 2", lin("\\left|x-3\\right|\\leq 2"))
    }

    // ───── Group F: advanced (lim, int, sum, matrices) ─────
    @Test fun groupF_advanced() {
        assertEquals("∑ᵢ₌₁ⁿ xᵢ", lin("\\sum_{i=1}^{n} x_{i}"))
        assertTrue(lin("\\lim_{x\\to 0}\\frac{\\sin x}{x}=1").startsWith("lim_(x→0)"))
        assertTrue(lin("\\int_{0}^{1} x^{2}\\,dx=\\frac{1}{3}").startsWith("∫₀¹"))
        val m = ok("\\begin{bmatrix} 1 & 2 \\\\ 3 & 4 \\end{bmatrix}")
        assertTrue(m is MathNode.Matrix && m.rows.size == 2 && m.rows[0].size == 2 && m.open == "[")
        assertEquals("[1 2 ; 3 4]", lin("\\begin{bmatrix} 1 & 2 \\\\ 3 & 4 \\end{bmatrix}"))
        ok("\\left(\\frac{a}{b}\\right)^{2}")
    }

    // ───── Group G: economics formulas (no subject whitelist) ─────
    @Test fun groupG_economics() {
        assertEquals("TR = P × Q", lin("TR=P\\times Q"))
        assertEquals("Profit = TR − TC", lin("\\text{Profit}=TR-TC"))
        assertEquals("r = (Y₂ − Y₁)/Y₁ × 100", lin("r=\\frac{Y_{2}-Y_{1}}{Y_{1}}\\times 100"))
        ok("E_{d}=\\frac{\\%\\Delta Q}{\\%\\Delta P}")
        ok("\\text{نرخ تورم}=\\frac{CPI_{2}-CPI_{1}}{CPI_{1}}\\times 100")
        assertTrue(lin("\\text{نرخ تورم}=1").contains("\u2067نرخ تورم\u2069"))
    }

    // ───── Group H: geography formulas ─────
    @Test fun groupH_geography() {
        assertEquals("D = P/A", lin("D=\\frac{P}{A}"))
        assertEquals("۱۲۰۰۰/۴۰ = ۳۰۰", lin("\\frac{12000}{40}=300", persian = true))
        ok("\\text{مقیاس}=\\frac{\\text{فاصله روی نقشه}}{\\text{فاصله واقعی}}")
        assertEquals("Δt = 15° × 4", lin("\\Delta t=15^{\\circ}\\times 4"))
        ok("-5^{\\circ}C-(-12^{\\circ}C)=7^{\\circ}C")
    }

    // ───── Group I: Persian sentences with formulas, BiDi isolation ─────
    @Test fun groupI_persian_sentences_bidi() {
        val raw = "جمعیت یک منطقه ۱۲۰۰۰ نفر و مساحت آن ۴۰ کیلومتر مربع است. تراکم جمعیت را محاسبه کنید: \\(D=\\frac{12000}{40}=300\\)"
        val out = MathEngine.formatPlain(raw, persianDigits = true) { it }
        // prose untouched; formula is an LTR isolate with its order preserved
        assertTrue(out.startsWith("جمعیت یک منطقه ۱۲۰۰۰ نفر"))
        val island = out.substring(out.indexOf(MathEngine.LRI), out.indexOf(MathEngine.PDI) + 1)
        // the island is one unbreakable unit (word joiners), otherwise exactly the linear formula
        assertEquals("\u2066\u2063D = ۱۲۰۰۰/۴۰ = ۳۰۰\u2063\u2069", MathEngine.unglue(island))
        assertEquals("\u2066\u2063D \u2060=\u2060 \u2060۱۲۰۰۰/\u2060۴۰ \u2060=\u2060 \u2060۳۰۰\u2063\u2069", island)
        assertFalse("no raw LaTeX", out.contains("\\frac"))
        // never an RTL isolate/override around the formula
        assertFalse(island.contains('\u2067') || island.contains('\u202E'))
        // idempotent
        val twice = MathEngine.formatPlain(out, persianDigits = true) { it }
        assertEquals(out, twice)
    }

    // ───── Group J: detector must not touch non-math numbers ─────
    @Test fun groupJ_non_math_numbers_untouched() {
        listOf(
            "صفحهٔ ۱۲ کتاب، سؤال ۵",
            "سال ۱۴۰۶ و بازهٔ ۱۳۹۴–۱۳۹۵",
            "تاریخ ۱۴۰۳/۰۸/۰۷",
            "شابک 978-964-05-1234-5",
            "قیمت $5 و $10 دلار",
            "سؤال ۱۲ـ گزینهٔ ۳"
        ).forEach { s ->
            assertFalse("no math in: $s", MathEngine.containsMath(s))
            assertEquals(s, MathEngine.formatPlain(s, true) { it })
        }
        // minus classifier keeps ranges, dates and ids as dashes
        assertEquals("۱۳۹۴–۱۳۹۵", MinusClassifier.normalize("۱۳۹۴–۱۳۹۵"))
        assertEquals("صفحات 12-15", MinusClassifier.normalize("صفحات 12-15"))
        assertEquals("2024-05-01", MinusClassifier.normalize("2024-05-01"))
        assertEquals("978-964-05-1234-5", MinusClassifier.normalize("978-964-05-1234-5"))
        assertEquals("well-known Verb-ing", MinusClassifier.normalize("well-known Verb-ing"))
        assertEquals("12 − 5", MinusClassifier.normalize("12 - 5"))
        assertEquals("دمای −۵ درجه", MinusClassifier.normalize("دمای -۵ درجه"))
    }

    @Test fun minus_roles() {
        val s = "4+(-7)-2"
        assertEquals(MinusClassifier.Role.UNARY, MinusClassifier.classify(s, 3))
        assertEquals(MinusClassifier.Role.BINARY, MinusClassifier.classify(s, 6))
        assertEquals(MinusClassifier.Role.HYPHEN, MinusClassifier.classify("Wh-question", 2))
        assertEquals(MinusClassifier.Role.DASH, MinusClassifier.classify("الف — ب", 4))
        assertEquals("4+(−7)−2", MinusClassifier.normalize(s))
        assertEquals(-5.0, eval(MinusClassifier.normalize(s)), 0.0)
    }

    @Test fun numerals_keep_separators() {
        assertEquals("۱٬۲۳۴٫۵۶", MathNumerals.localize("1,234.56", persian = true))
        assertEquals("1,234.56", MathNumerals.localize("۱٬۲۳۴٫۵۶", persian = false))
        assertEquals("-۱۵٫۷۵%", MathNumerals.localize("-15.75%", persian = true))
        assertEquals("۱۲۳", MathNumerals.localize("١٢٣", persian = true))
        assertEquals("(۲, ۳)", MathNumerals.localize("(2, 3)", persian = true))
        assertEquals(1234.56, MathNumerals.parseNumber("۱٬۲۳۴٫۵۶")!!, 1e-9)
        assertEquals(-8.0, MathNumerals.parseNumber("−۸")!!, 0.0)
        assertEquals("۳٫۵ × ۱۰⁶", lin("3.5\\times10^{6}", persian = true))
    }

    @Test fun segmenter_inline_display_and_dollars() {
        val segs = MathSegmenter.split("الف \\(x^{2}\\) ب \\[\\frac{1}{2}\\] پ \$\$a+b\$\$ ت \$x_{1}\$")
        val maths = segs.filterIsInstance<MathSegmenter.Segment.Math>()
        assertEquals(4, maths.size)
        assertEquals(listOf(false, true, true, false), maths.map { it.display })
        assertEquals("x^{2}", maths[0].source)
        val blocks = MathEngine.blocks("متن اول\n\\[x=\\frac{1}{2}\\]\nمتن دوم \\(y\\)")
        assertEquals(3, blocks.size)
        assertTrue(blocks[1] is MathEngine.MathBlock.Display)
        assertTrue((blocks[2] as MathEngine.MathBlock.Prose).text.contains("\\(y\\)"))
        // a formula alone on its line is shown as a display block
        assertTrue(MathEngine.blocks("\\(a^{2}+b^{2}=c^{2}\\)").single() is MathEngine.MathBlock.Display)
    }

    @Test fun errors_fall_back_without_raw_latex_and_are_logged() {
        listOf("\\frac{1}{", "\\unknowncmd{x}", "\\left( x", "\\begin{cases} a \\end{matrix}", "x^", "}").forEach { bad ->
            val r = MathEngine.parse(bad)
            assertTrue("must fail: $bad", r is MathEngine.ParseResult.Failure)
            val shown = MathEngine.linearize(bad, true)
            assertFalse("no backslash shown for $bad: $shown", shown.contains('\\'))
        }
        assertTrue(MathErrorLog.recent().size >= 6)
        // unclosed delimiter in prose: still not shown raw, not dropped
        val out = MathEngine.formatPlain("مقدار \\(x+1 را بیابید", true) { it }
        assertFalse(out.contains("\\("))
        assertTrue(out.contains("x"))
        assertEquals("(1)/(2)+1", MathEngine.humanizeFallback("\\frac{1}{2}+1 \\foo"))
    }

    @Test fun storage_round_trip_keeps_backslashes_and_braces() {
        val src = "اگر \\(\\frac{a}{b}\\) و \\[\\sqrt[3]{x^{2}}\\] و \\begin{bmatrix}1&2\\\\3&4\\end{bmatrix}"
        assertEquals(src, MathEngine.mapProse(src) { it })
        assertEquals(src.replace("اگر", "IF"), MathEngine.mapProse(src) { it.replace("اگر", "IF") })
        // the prose transform never sees LaTeX
        MathEngine.mapProse(src) { t -> assertFalse("transform saw LaTeX: $t", t.contains('\\')); t }
        assertTrue(MathEngine.searchableText("مساحت \\(\\pi r^{2}\\)").contains("πr²"))
    }

    @Test fun limits_are_enforced() {
        var deep = "x"
        repeat(80) { deep = "{$deep}" }
        assertTrue(MathEngine.parse(deep) is MathEngine.ParseResult.Failure)
        assertTrue(MathEngine.parse("x".repeat(LatexParser.MAX_SOURCE_LENGTH + 1)) is MathEngine.ParseResult.Failure)
    }

    @Test fun speech_is_persian() {
        assertNotNull(MathEngine.speak("\\frac{a}{b}"))
        assertEquals("کسر a بر b", MathEngine.speak("\\frac{a}{b}"))
        assertEquals("x به توان دو منها ۱", MathEngine.speak("x^{2}-1"))
    }

    @Test fun persian_thousands_separator_stays_inside_one_number() {
        val node = ok("۲۴۰٬۰۰۰\\div ۴۰٬۰۰۰=۶")
        val numbers = (node as MathNode.Row).children.filterIsInstance<MathNode.Atom>()
            .filter { it.kind == MathNode.AtomKind.NUMBER }.map { it.text }
        assertEquals(listOf("۲۴۰٬۰۰۰", "۴۰٬۰۰۰", "۶"), numbers)
        assertEquals("240,000÷40,000=6", lin("۲۴۰٬۰۰۰\\div ۴۰٬۰۰۰=۶").replace(" ", ""))
        // the Persian decimal separator also stays inside its number (was split off as an RTL text run)
        val dec = (ok("۵۲٫۵\\times ۴") as MathNode.Row).children.filterIsInstance<MathNode.Atom>()
            .filter { it.kind == MathNode.AtomKind.NUMBER }.map { it.text }
        assertEquals(listOf("۵۲٫۵", "۴"), dec)
        // real return 18% − 25% is negative: the minus stays in front of 7, never «7−%»
        assertTrue(lin("۱۸٪-۲۵٪=-۷٪").replace(" ", "").contains("=−7"))
    }
}
