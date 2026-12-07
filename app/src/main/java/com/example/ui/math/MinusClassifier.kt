package com.example.ui.math

/**
 * تشخیص نقش هر خط تیره: منفی یکانی، تفریق دوتایی، خط پیوند، بازهٔ سال/صفحه/شناسه یا خط تیرهٔ نگارشی.
 *
 * Classifies every dash character (`-` U+002D, `–` U+2013, `—` U+2014, `−` U+2212) in plain text.
 * Only [Role.UNARY] and [Role.BINARY] are mathematical and become U+2212; hyphens in words, ranges of years /
 * pages / questions, dates, identifiers and prose dashes keep their original character.
 * Nothing is ever reordered; the classifier only decides which glyph a dash should use.
 */
object MinusClassifier {

    enum class Role { UNARY, BINARY, HYPHEN, RANGE, DASH }

    const val MATH_MINUS = '−'

    fun isDash(c: Char) = c == '-' || c == '–' || c == '—' || c == '−'

    private val RANGE_KEYWORDS = listOf(
        "صفحه", "صفحات", "صص", "ص.", "سؤال", "سوال", "سؤالات", "سوالات", "تست", "تست‌های", "درس", "درس‌های", "فصل",
        "بیت", "ابیات", "آیه", "آیات", "بند", "سال", "سال‌های", "دهه", "قرن", "شماره", "کد", "page", "pages", "p.", "pp.", "No.", "ISBN"
    )

    private fun isOperandEnd(c: Char) = MathNumerals.isAnyDigit(c) || c in ")]}|!%٪²³¹⁰⁴⁵⁶⁷⁸⁹ⁿ′" || isLatinOrGreek(c)
    private fun isOperandStart(c: Char) = MathNumerals.isAnyDigit(c) || c in "([{|√∛" || isLatinOrGreek(c) || c == '.' || c == '٫'
    private fun isLatinOrGreek(c: Char) = c in 'a'..'z' || c in 'A'..'Z' || c in '\u0370'..'\u03FF'
    private fun isOperatorLike(c: Char) = c in "+−-–×÷*/^=<>≤≥≠≈±∓(,[{:;⟹⇒→←⟵|∈"
    private fun isRtl(c: Char) = LatexParser.isRtlLetter(c)

    fun classify(text: String, index: Int): Role {
        val c = text[index]
        require(isDash(c)) { "not a dash at $index" }
        if (c == '—') return Role.DASH
        var p = index - 1
        while (p >= 0 && (text[p] == ' ' || text[p] == '\u00A0')) p--
        var n = index + 1
        while (n < text.length && (text[n] == ' ' || text[n] == '\u00A0')) n++
        val prev = if (p >= 0) text[p] else null
        val next = if (n < text.length) text[n] else null
        val tightPrev = p == index - 1
        val tightNext = n == index + 1

        // English compound word: well-known, Verb-ing, twenty-one
        if (c == '-' && tightPrev && tightNext && prev != null && next != null &&
            prev.isLetter() && !isRtl(prev) && next.isLetter() && !isRtl(next) &&
            (wordLen(text, p, -1) >= 2 || wordLen(text, n, +1) >= 2)
        ) return Role.HYPHEN

        if (next == null || !isOperandStart(next)) return Role.DASH

        if (prev != null && isOperandEnd(prev)) {
            if (isNonMathNumberDash(text, index, p, n)) return Role.RANGE
            return Role.BINARY
        }
        // start of text, after an operator / open bracket, or after a word: sign of the next operand
        if (prev == null || isOperatorLike(prev) || isRtl(prev) || prev in "«:،؛\n") return Role.UNARY
        return Role.DASH
    }

    /** Normalizes math dashes to U+2212 and keeps every other dash as written. */
    fun normalize(text: String): String {
        if (text.none(::isDash)) return text
        val sb = StringBuilder(text)
        for (i in text.indices) {
            if (!isDash(text[i])) continue
            when (classify(text, i)) {
                Role.UNARY, Role.BINARY -> sb.setCharAt(i, MATH_MINUS)
                else -> {}
            }
        }
        return sb.toString()
    }

    private fun wordLen(s: String, from: Int, step: Int): Int {
        var k = from; var len = 0
        while (k in s.indices && s[k].isLetter() && !isRtl(s[k])) { len++; k += step }
        return len
    }

    private fun numberBefore(s: String, p: Int): String {
        var k = p
        while (k >= 0 && MathNumerals.isAnyDigit(s[k])) k--
        return s.substring(k + 1, p + 1)
    }

    private fun numberAfter(s: String, n: Int): String {
        var k = n
        while (k < s.length && MathNumerals.isAnyDigit(s[k])) k++
        return s.substring(n, k)
    }

    private fun isYearLike(num: String): Boolean {
        if (num.length != 4) return false
        val v = num.fold(0) { acc, ch -> acc * 10 + MathNumerals.digitValue(ch) }
        return v in 1200..1499 || v in 1800..2099
    }

    /**
     * Years (`۱۳۹۴–۱۳۹۵`), page/question/lesson ranges (`صفحهٔ ۱۲-۱۵`), dates (`2024-05-01`) and identifiers
     * (`978-964-05-1234-5`) are not subtraction, unless the surrounding expression is clearly an equation.
     */
    fun isNonMathNumberDash(s: String, index: Int, p: Int, n: Int): Boolean {
        val left = if (p >= 0) numberBefore(s, p) else ""
        val right = numberAfter(s, n)
        if (left.isEmpty() || right.isEmpty()) return false
        val line = lineAround(s, index)
        val equation = line.any { it == '=' || it == '≈' || it == '×' || it == '÷' || it == '+' }
        // identifiers / dates: three or more digit groups chained by dashes without spaces
        if (p == index - 1 && n == index + 1 && dashChainGroups(s, index) >= 3 && !equation) return true
        if (s[index] == '–' && !equation) return true
        if (isYearLike(left) && (isYearLike(right) || right.length == 2) && !equation) return true
        val before = s.substring(maxOf(0, p - left.length - 16), maxOf(0, p - left.length + 1))
        if (!equation && RANGE_KEYWORDS.any { before.contains(it) }) return true
        return false
    }

    private fun lineAround(s: String, i: Int): String {
        val a = s.lastIndexOf('\n', i).let { if (it < 0) 0 else it + 1 }
        val b = s.indexOf('\n', i).let { if (it < 0) s.length else it }
        return s.substring(a, b)
    }

    private fun dashChainGroups(s: String, i: Int): Int {
        var a = i
        while (a > 0 && (MathNumerals.isAnyDigit(s[a - 1]) || s[a - 1] == '-')) a--
        var b = i
        while (b < s.length - 1 && (MathNumerals.isAnyDigit(s[b + 1]) || s[b + 1] == '-')) b++
        return s.substring(a, b + 1).split('-').count { it.isNotEmpty() }
    }
}
