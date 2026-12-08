package ir.konkur.planner.art

/**
 * v13 «رنگ اعراب»: Arabic combining marks (harakat, tanween, shadda, sukun, superscript alef, Quranic annotation marks).
 * Colouring them uses a TWO-PASS draw (all text in the mark colour, then the text with the marks stripped in the base
 * colour on top): marks have zero advance, so the base glyphs land on the same places; a ForegroundColorSpan on a mark is
 * ignored by many shapers because the mark is in its base letter's cluster.
 */
object Harakat {
    fun isMark(c: Char): Boolean { val u = c.code; return u in 0x064B..0x065F || u == 0x0670 || u in 0x06D6..0x06ED }
    /** tanween (ً ٌ ٍ) and shadda (ّ) — may get their own colour */
    fun isTanweenOrShadda(c: Char): Boolean { val u = c.code; return u in 0x064B..0x064D || u == 0x0651 }
    fun hasMarks(s: CharSequence): Boolean = s.any { isMark(it) }
    fun strip(s: String): String = s.filterNot { isMark(it) }
    /** keep only base letters + tanween/shadda marks (third pass when tanween/shadda have their own colour) */
    fun onlyTanweenShadda(s: String): String = s.filterNot { isMark(it) && !isTanweenOrShadda(it) }

    /** the 8 colours of the picker (light enough on dark, dark enough on light — contrast is re-checked against the bg) */
    val SWATCHES: List<Int> = listOf(0xFFE53935.toInt(), 0xFFFB8C00.toInt(), 0xFFFDD835.toInt(), 0xFF43A047.toInt(),
        0xFF00ACC1.toInt(), 0xFF1E88E5.toInt(), 0xFF8E24AA.toInt(), 0xFFD81B60.toInt())

    /** [c] adjusted until it reads ≥ 3:1 on [bg] */
    fun readableMark(c: Int, bg: Int): Int = Col.readable(c, bg or (0xFF shl 24), 3.0)
}
