package com.example.ui.calm.reading

/*
 * v78.5 — display-time repair of Arabic vowel marks (اعراب). Pure and JVM-testable; the content files are not changed.
 *
 *  1) A mark with no letter under it (written alone to show its shape, e.g. «ِ» or (ْ), or after a space / line start)
 *     has no base glyph: most bundled fonts have no dotted circle (U+25CC), so the shaper drew the mark floating over the
 *     guillemet / bracket / space. A tatweel (ـ) is put under it, the way textbooks print a lone mark («ـِ»).
 *  2) The same mark typed twice on one letter («ـِِ», «ـَـَ») stacks two identical marks; one is kept.
 *  3) A zero-width (non-)joiner between a letter and its mark splits the cluster and drops the mark on a dotted circle;
 *     it is removed.
 * Nothing else is touched (letters, order of different marks, Persian text).
 */
object ArabicMarkFix {
    private const val TATWEEL = '\u0640'

    /** Vowel marks, tanwin, shadda, sukun, superscript alef. */
    fun isMark(c: Char): Boolean = c in '\u064B'..'\u0652' || c == '\u0670'

    private fun isBase(c: Char): Boolean =
        c in '\u0621'..'\u063A' || c in '\u0640'..'\u064A' || c in '\u0671'..'\u06D3' || c == '\u06D5' ||
            c in '\u06FA'..'\u06FF' || c.isLetterOrDigit()

    /** true when [text] needs [fix] (one pass, no allocation). */
    fun needsFix(text: CharSequence): Boolean {
        var base = false          // the current cluster has a base letter
        var marks = 0             // marks seen after it (bitmask of U+064B..U+0652, bit 8 = U+0670)
        var prev = '\u0000'
        for (i in text.indices) {
            val c = text[i]
            if (isMark(c)) {
                if (!base) return true
                if (prev == '\u200C' || prev == '\u200D') return true
                val bit = if (c == '\u0670') 1 shl 8 else 1 shl (c - '\u064B')
                if (marks and bit != 0) return true
                marks = marks or bit
            } else if (c == '\u200C' || c == '\u200D') {
                // keep [base] so a joiner followed by a mark is reported above
            } else {
                base = isBase(c); marks = 0
            }
            prev = c
        }
        return false
    }

    fun fix(text: String): String {
        if (text.isEmpty() || !needsFix(text)) return text
        val sb = StringBuilder(text.length + 4)
        var i = 0
        val n = text.length
        while (i < n) {
            val c = text[i]
            if ((c == '\u200C' || c == '\u200D') && i + 1 < n && isMark(text[i + 1]) && sb.isNotEmpty() && isBase(sb[sb.length - 1])) {
                i++; continue
            }
            if (isMark(c)) {
                // the cluster's marks so far (after its base)
                var k = sb.length - 1
                while (k >= 0 && isMark(sb[k])) k--
                val hasBase = k >= 0 && isBase(sb[k])
                if (!hasBase) {
                    sb.append(TATWEEL)
                } else {
                    var dup = false
                    for (m in k + 1 until sb.length) if (sb[m] == c) { dup = true; break }
                    if (dup) { i++; continue }
                }
            }
            sb.append(c)
            i++
        }
        return sb.toString()
    }
}
