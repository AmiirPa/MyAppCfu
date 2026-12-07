package com.example.ui.math

/**
 * جداسازی متن و فرمول با یک پویشگر نویسه‌به‌نویسه (نه Regex): `\( … \)` درون‌خطی، `\[ … \]` و `$$ … $$` نمایشی،
 * محیط‌های بدون جداکننده (`\begin{cases} … \end{cases}`)، `$ … $` محتاط، و جزیره‌های ازپیش‌رندرشده.
 *
 * Character scanner that splits content into text and math segments. It never touches the text segments, so
 * page numbers, dates, years, question numbers and IDs in prose are never turned into math by this stage.
 */
object MathSegmenter {

    /** Invisible marker (U+2063 INVISIBLE SEPARATOR) around an already linearized formula, so re-formatting is idempotent. */
    const val RENDERED_MARK = '\u2063'

    enum class Delimiter { PAREN, BRACKET, DOUBLE_DOLLAR, DOLLAR, ENVIRONMENT, RENDERED }

    sealed class Segment {
        data class Text(val text: String) : Segment()
        data class Math(val source: String, val display: Boolean, val delimiter: Delimiter, val closed: Boolean = true) : Segment()
    }

    /** Cheap test used on hot paths before the full scan. */
    fun mayContainMath(s: String): Boolean =
        s.indexOf('\\') >= 0 || s.indexOf('$') >= 0 || s.indexOf(RENDERED_MARK) >= 0

    fun containsMath(s: String): Boolean = mayContainMath(s) && split(s).any { it is Segment.Math }

    fun split(s: String): List<Segment> {
        if (!mayContainMath(s)) return listOf(Segment.Text(s))
        val out = ArrayList<Segment>()
        val text = StringBuilder()
        fun flush() { if (text.isNotEmpty()) { out.add(Segment.Text(text.toString())); text.clear() } }
        var i = 0
        val n = s.length
        while (i < n) {
            val c = s[i]
            if (c == RENDERED_MARK) {
                val end = s.indexOf(RENDERED_MARK, i + 1)
                if (end > i) {
                    flush(); out.add(Segment.Math(s.substring(i + 1, end), false, Delimiter.RENDERED)); i = end + 1; continue
                }
            }
            if (c == '\\' && i + 1 < n) {
                val d = s[i + 1]
                if (d == '(' || d == '[') {
                    val closeTok = if (d == '(') "\\)" else "\\]"
                    val end = findClose(s, i + 2, closeTok)
                    flush()
                    if (end >= 0) {
                        out.add(Segment.Math(s.substring(i + 2, end), d == '[', if (d == '(') Delimiter.PAREN else Delimiter.BRACKET))
                        i = end + 2
                    } else {
                        // unclosed: the rest of the line is treated as the formula (never shown raw; validated later)
                        val lineEnd = s.indexOf('\n', i).let { if (it < 0) n else it }
                        out.add(Segment.Math(s.substring(i + 2, lineEnd), d == '[', if (d == '(') Delimiter.PAREN else Delimiter.BRACKET, closed = false))
                        i = lineEnd
                    }
                    continue
                }
                if (s.startsWith("\\begin{", i)) {
                    val nameEnd = s.indexOf('}', i + 7)
                    if (nameEnd > 0) {
                        val env = s.substring(i + 7, nameEnd)
                        val endTok = "\\end{$env}"
                        val end = s.indexOf(endTok, nameEnd)
                        if (end > 0) {
                            flush()
                            out.add(Segment.Math(s.substring(i, end + endTok.length), true, Delimiter.ENVIRONMENT))
                            i = end + endTok.length
                            continue
                        }
                    }
                }
                if (d == '$') { text.append("$"); i += 2; continue } // escaped dollar in prose
            }
            if (c == '$' && i + 1 < n && s[i + 1] == '$') {
                val end = s.indexOf("$$", i + 2)
                if (end > i + 2) {
                    flush(); out.add(Segment.Math(s.substring(i + 2, end), true, Delimiter.DOUBLE_DOLLAR)); i = end + 2; continue
                }
            }
            if (c == '$') {
                val end = singleDollarClose(s, i)
                if (end > 0) {
                    flush(); out.add(Segment.Math(s.substring(i + 1, end), false, Delimiter.DOLLAR)); i = end + 1; continue
                }
            }
            text.append(c)
            i++
        }
        flush()
        return out
    }

    private fun findClose(s: String, from: Int, tok: String): Int {
        var k = from
        while (k < s.length - 1) {
            if (s[k] == '\\') {
                if (s.startsWith(tok, k)) return k
                k += 2; continue
            }
            k++
        }
        return -1
    }

    /**
     * `$…$` only when it is unmistakably LaTeX: same line, no space just inside the delimiters, not a price
     * like `$5 … $10`, and the content uses a LaTeX construct (`\`, `^`, `_`, `{`).
     */
    private fun singleDollarClose(s: String, i: Int): Int {
        if (i + 1 >= s.length || s[i + 1] == ' ' || MathNumerals.isAnyDigit(s[i + 1])) return -1
        if (i > 0 && s[i - 1] == '\\') return -1
        var k = i + 1
        while (k < s.length && s[k] != '\n') {
            if (s[k] == '\\') { k += 2; continue }
            if (s[k] == '$') {
                if (s[k - 1] == ' ') return -1
                val inner = s.substring(i + 1, k)
                return if (inner.any { it == '\\' || it == '^' || it == '_' || it == '{' }) k else -1
            }
            k++
        }
        return -1
    }
}
