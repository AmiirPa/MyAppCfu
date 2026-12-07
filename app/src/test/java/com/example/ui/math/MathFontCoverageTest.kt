package com.example.ui.math

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer

/**
 * Every character the math engine can put on screen must exist in the app font itself (all three Vazirmatn
 * weights). A missing glyph is drawn by the phone's system fallback font (on Samsung: the user's system font),
 * so the formula no longer looks like the text around it and its super/subscripts get another size and height.
 */
class MathFontCoverageTest {

    private fun fontFile(name: String): File {
        val dir = System.getProperty("user.dir") ?: "."
        return listOf(File(dir, "src/main/res/font/$name"), File(dir, "app/src/main/res/font/$name")).first { it.exists() }
    }

    /** Code points mapped to a real glyph by the font's Unicode cmap (format 4 and 12 subtables). */
    private fun cmap(file: File): Set<Int> {
        val b = ByteBuffer.wrap(file.readBytes())
        val numTables = b.getShort(4).toInt() and 0xFFFF
        var cmapOff = -1
        for (i in 0 until numTables) {
            val r = 12 + 16 * i
            val tag = String(ByteArray(4) { b.get(r + it) }, Charsets.US_ASCII)
            if (tag == "cmap") cmapOff = b.getInt(r + 8)
        }
        check(cmapOff >= 0) { "no cmap in $file" }
        val out = HashSet<Int>()
        val n = b.getShort(cmapOff + 2).toInt() and 0xFFFF
        for (i in 0 until n) {
            val rec = cmapOff + 4 + 8 * i
            val platform = b.getShort(rec).toInt() and 0xFFFF
            val encoding = b.getShort(rec + 2).toInt() and 0xFFFF
            if (!(platform == 0 || (platform == 3 && (encoding == 1 || encoding == 10)))) continue
            val t = cmapOff + b.getInt(rec + 4)
            when (b.getShort(t).toInt() and 0xFFFF) {
                4 -> {
                    val segX2 = b.getShort(t + 6).toInt() and 0xFFFF
                    val seg = segX2 / 2
                    val ends = t + 14
                    val starts = ends + segX2 + 2
                    val deltas = starts + segX2
                    val ranges = deltas + segX2
                    for (s in 0 until seg) {
                        val end = b.getShort(ends + 2 * s).toInt() and 0xFFFF
                        val start = b.getShort(starts + 2 * s).toInt() and 0xFFFF
                        val delta = b.getShort(deltas + 2 * s).toInt()
                        val ro = b.getShort(ranges + 2 * s).toInt() and 0xFFFF
                        if (start == 0xFFFF) continue
                        for (c in start..end) {
                            val g = if (ro == 0) (c + delta) and 0xFFFF else {
                                val at = ranges + 2 * s + ro + 2 * (c - start)
                                val raw = b.getShort(at).toInt() and 0xFFFF
                                if (raw == 0) 0 else (raw + delta) and 0xFFFF
                            }
                            if (g != 0) out.add(c)
                        }
                    }
                }
                12 -> {
                    val groups = b.getInt(t + 12)
                    for (k in 0 until groups) {
                        val g = t + 16 + 12 * k
                        val start = b.getInt(g)
                        val end = b.getInt(g + 4)
                        for (c in start..end) out.add(c)
                    }
                }
            }
        }
        return out
    }

    private fun engineCharacters(): Set<Char> {
        val texts = ArrayList<String>()
        texts += LatexParser.GREEK.values
        texts += LatexParser.OPERATORS.values
        texts += LatexParser.RELATIONS.values
        texts += LatexParser.SYMBOLS.values
        texts += LatexParser.BIG_OPERATORS.values.map { it.first }
        texts += MathLinearizer.SUP.values.map { it.toString() }
        texts += MathLinearizer.SUB.values.map { it.toString() }
        texts += listOf("√∛∜−+=<>()[]{}|/.,:;!'%٪٫٬", "0123456789۰۱۲۳۴۵۶۷۸۹", "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ")
        // superscripts / subscripts the prose pipeline (MathRunIsolator, caret conversion) can produce
        texts += "⁰¹²³⁴⁵⁶⁷⁸⁹⁺⁻⁼⁽⁾ⁿⁱᵃᵇᶜᵈᵉᶠᵍʰʲᵏˡᵐᵒᵖʳˢᵗᵘᵛʷˣʸᶻ₀₁₂₃₄₅₆₇₈₉₊₋₌₍₎ₐₑₒₓₕₖₗₘₙₚₛₜ"
        texts += "⟹⟺⇔⇒→↔⟵←∂∆∇∈∉⊂⊆∪∩∅∞°′″·∘…≤≥≠≈≅≡±∓"
        return texts.flatMap { it.toList() }.filter { it.code > 0x20 && !Character.isWhitespace(it) }.toSet()
    }

    @Test
    fun app_font_has_every_math_glyph_in_every_weight() {
        val chars = engineCharacters()
        assertTrue(chars.size > 150)
        for (name in listOf("vazirmatn.ttf", "vazirmatn_medium.ttf", "vazirmatn_bold.ttf")) {
            val covered = cmap(fontFile(name))
            val missing = chars.filter { it.code !in covered }
            assertTrue("$name lacks ${missing.size} math glyphs (drawn by a system fallback font): " +
                missing.joinToString(" ") { "$it(U+%04X)".format(it.code) }, missing.isEmpty())
            // the font itself is untouched for text: Persian letters, digits and Latin are still there
            assertTrue(listOf('ب', 'ی', '۵', 'x', 'A').all { it.code in covered })
        }
    }

    @Test
    fun formula_islands_are_unbreakable_but_unchanged() {
        val raw = "رشد برابر \\(r=\\frac{Y_{2}-Y_{1}}{Y_{1}}\\times 100\\) است و معادلهٔ x² + 2x − 3 = 0 دو ریشه دارد."
        val out = com.example.ui.components.BidiFormatter.formatMixedPersianText(raw, true)
        var i = out.indexOf(MathEngine.LRI)
        var islands = 0
        while (i >= 0) {
            val end = out.indexOf(MathEngine.PDI, i)
            val island = out.substring(i + 1, end)
            // no line-break opportunity is left inside: every space / operator is followed by a word joiner
            island.forEachIndexed { k, c ->
                if (k < island.lastIndex && (c == ' ' || c == '/' || c == '=' || c == '+' || c == '−' || c == '×'))
                    assertTrue("break opportunity after '$c' in «$island»", island[k + 1] == MathEngine.WJ)
            }
            islands++
            i = out.indexOf(MathEngine.LRI, end)
        }
        assertTrue("both formulas must be islands: $out", islands >= 2)
        // nothing visible changed, and formatting stays idempotent
        assertTrue(MathEngine.unglue(out).contains("x² + ۲x − ۳ = ۰") || MathEngine.unglue(out).contains("x² + 2x − 3 = 0"))
        assertEquals(out, com.example.ui.components.BidiFormatter.formatMixedPersianText(out, true))
        // English phrases keep their normal word wrapping
        val en = com.example.ui.components.BidiFormatter.formatMixedPersianText("جمله Present Perfect Continuous است", true)
        assertTrue(en.indexOf(MathEngine.WJ) < 0)
    }

    @Test
    fun numbers_inside_formulas_are_not_highlighted_as_key_numbers() {
        val line = com.example.ui.components.BidiFormatter.formatMixedPersianText(
            "تولید از ۲۴۰ به ۲۶۴ رسید و رشد \\(\\frac{264-240}{240}\\times 100=10\\) درصد است.", true
        )
        val parsed = com.example.ui.calm.reading.KeyPhraseMarkup.parse(line)
        val t = parsed.text
        val lri = t.indexOf(MathEngine.LRI)
        val pdi = t.indexOf(MathEngine.PDI)
        assertTrue(lri in 0 until pdi)
        val nums = parsed.spans.filter { it.kind == com.example.ui.calm.reading.MarkKind.NUMBER_DATE }
        assertTrue("prose numbers are still highlighted: $nums", nums.isNotEmpty() && nums.all { it.end <= lri || it.start > pdi })
    }
}
