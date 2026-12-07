package com.example.ui.math

/**
 * تشخیص ریاضیِ بدون جداکننده داخل متن فارسی/انگلیسی با «توکن‌ساز»، نه مجموعه‌ای از عبارت منظم.
 *
 * Plain-text math stage of the central engine (MathEngine). Text such as «یعنی A ∩ (B ∪ C)، که …»,
 * «A − (A − C) = A ∩ C», «۵۰۰ − ۳۵۰ = ۱۵۰», «TR = P × Q» or «۱۲۰۰۰ / ۴۰» carries no LaTeX delimiters, but inside a
 * right-to-left paragraph it must still be one left-to-right unit, otherwise the Unicode bracket-pair rule
 * (UBA N0) turns «) ∪ (» right-to-left and the two operands trade places on screen.
 *
 * Pipeline: [tokenize] turns a candidate run into typed tokens (number in any digit script, Latin/Greek symbol,
 * operator, dash, bracket, bar, separator…); [analyze] reads the token sequence and decides what the run is
 * ([Kind.FORMULA], [Kind.LATIN] words, [Kind.COORDINATES], or [Kind.PLAIN] — a lone number, a year, a page or
 * question range, a date, an identifier). [dashRole] decides for every dash whether it is a unary minus, a binary
 * minus or ordinary punctuation, from its neighbouring tokens. Nothing is ever reordered or rewritten here; callers
 * only add isolates around runs and swap a mathematical dash for U+2212.
 */
object ProseMathTokenizer {

    enum class T { NUMBER, SYMBOL, OPERATOR, DASH, SLASH, OPEN, CLOSE, BAR, COMMA, DOT, SPACE, POSTFIX, OTHER }

    data class Token(val type: T, val start: Int, val end: Int, val text: String)

    enum class Kind { FORMULA, LATIN, COORDINATES, PLAIN }

    enum class DashRole { UNARY, BINARY, TEXT }

    /** Relations and binary operators that make a run mathematical (dash and slash are judged separately). */
    private const val OPERATORS = "=+×÷*^√∛≤≥<>≠≈≅≡±∓∈∉∋⊂⊆⊃⊇⊄∪∩∖∞⟹⟺⇔⇒∑∏∫∂∆∇·⋅∘≃∝"
    private const val DASHES = "-–−"
    private const val OPEN = "([{"
    private const val CLOSE = ")]}"
    private const val POSTFIX = "%٪‰′″'°!²³¹⁰⁴⁵⁶⁷⁸⁹ⁿ⁺⁻"
    private const val SUPER_SUB = "⁰¹²³⁴⁵⁶⁷⁸⁹⁺⁻⁼⁽⁾ⁿⁱᵃᵇᶜᵈᵉᶠᵍʰʲᵏˡᵐᵒᵖʳˢᵗᵘᵛʷˣʸᶻ₀₁₂₃₄₅₆₇₈₉₊₋₌₍₎ₐₑₒₓₕₖₗₘₙₚₛₜ"

    fun isDigit(c: Char) = c in '0'..'9' || c in '۰'..'۹' || c in '٠'..'٩'
    fun isLatinOrGreek(c: Char) = c in 'a'..'z' || c in 'A'..'Z' || c in '\u0370'..'\u03FF' || c in "ℕℤℚℝℂℙ∅"

    /** Splits [s] (from [start] until [end]) into tokens. A number keeps its decimal/thousands separators. */
    fun tokenize(s: String, start: Int = 0, end: Int = s.length): List<Token> {
        val out = ArrayList<Token>()
        var i = start
        while (i < end) {
            val c = s[i]
            val j: Int
            val type: T
            when {
                isDigit(c) -> {
                    var k = i + 1
                    while (k < end) {
                        val d = s[k]
                        if (isDigit(d)) { k++; continue }
                        // 1,234.56 · ۱٬۲۳۴٫۵۶ · 3.5 : a separator counts only between two digits; a plain comma only as a
                        // thousands separator (exactly three digits follow), so (۱,۱) stays a coordinate pair
                        if ((d == '.' || d == '٫' || d == '٬') && k + 1 < end && isDigit(s[k + 1])) { k += 2; continue }
                        if (d == ',' && k + 3 < end + 1 && (1..3).all { k + it < end && isDigit(s[k + it]) } &&
                            (k + 4 >= end || !isDigit(s[k + 4]))) { k += 4; continue }
                        break
                    }
                    j = k; type = T.NUMBER
                }
                isLatinOrGreek(c) || c in SUPER_SUB -> {
                    var k = i + 1
                    while (k < end && (isLatinOrGreek(s[k]) || s[k] in SUPER_SUB)) k++
                    j = k; type = T.SYMBOL
                }
                c in DASHES -> { j = i + 1; type = T.DASH }
                c == '/' -> { j = i + 1; type = T.SLASH }
                c in OPERATORS -> { j = i + 1; type = T.OPERATOR }
                c in OPEN -> { j = i + 1; type = T.OPEN }
                c in CLOSE -> { j = i + 1; type = T.CLOSE }
                c == '|' -> { j = i + 1; type = T.BAR }
                c == ',' || c == '،' || c == ';' -> { j = i + 1; type = T.COMMA }
                c == '.' || c == '٫' || c == '…' -> { j = i + 1; type = T.DOT }
                c == ' ' || c == '\u00A0' || c == '\u2060' || c == '\u202F' -> {
                    var k = i + 1
                    while (k < end && (s[k] == ' ' || s[k] == '\u00A0' || s[k] == '\u2060' || s[k] == '\u202F')) k++
                    j = k; type = T.SPACE
                }
                c in POSTFIX -> { j = i + 1; type = T.POSTFIX }
                else -> { j = i + 1; type = T.OTHER }
            }
            out.add(Token(type, i, j, s.substring(i, j)))
            i = j
        }
        return out
    }

    private fun isOperandEnd(t: Token) = t.type == T.NUMBER || t.type == T.SYMBOL || t.type == T.CLOSE || t.type == T.POSTFIX || t.type == T.BAR
    private fun isOperandStart(t: Token) = t.type == T.NUMBER || t.type == T.SYMBOL || t.type == T.OPEN || t.type == T.BAR ||
        (t.type == T.OPERATOR && (t.text == "√" || t.text == "∛" || t.text == "∑" || t.text == "∫"))

    private fun prevSolid(tokens: List<Token>, i: Int): Token? { var k = i - 1; while (k >= 0 && tokens[k].type == T.SPACE) k--; return tokens.getOrNull(k) }
    private fun nextSolid(tokens: List<Token>, i: Int): Token? { var k = i + 1; while (k < tokens.size && tokens[k].type == T.SPACE) k++; return tokens.getOrNull(k) }

    /**
     * Role of the dash token at [i] from its neighbours: binary between two operands, unary before an operand at the
     * start / after an operator or an open bracket, otherwise text (a hyphen, a range, a prose dash).
     * `۱۳۹۴–۱۳۹۵`, `صفحهٔ ۱۲-۱۵` and `978-964-…` stay text ([MinusClassifier.isNonMathNumberDash]).
     */
    fun dashRole(line: String, tokens: List<Token>, i: Int): DashRole {
        val t = tokens[i]
        if (t.type != T.DASH) return DashRole.TEXT
        val prev = prevSolid(tokens, i)
        val next = nextSolid(tokens, i) ?: return DashRole.TEXT
        if (!isOperandStart(next) && next.type != T.DASH) return DashRole.TEXT
        // English compound word (well-known, Wh-question): tight hyphen between two Latin words
        if (t.text == "-" && prev != null && prev.type == T.SYMBOL && next.type == T.SYMBOL && prev.end == t.start && next.start == t.end &&
            (prev.text.length >= 2 || next.text.length >= 2)) return DashRole.TEXT
        if (prev != null && isOperandEnd(prev)) {
            if (prev.type == T.NUMBER && next.type == T.NUMBER && t.text != "−" &&
                MinusClassifier.isNonMathNumberDash(line, t.start, prev.end - 1, next.start)) return DashRole.TEXT
            return DashRole.BINARY
        }
        if (prev == null || prev.type == T.OPERATOR || prev.type == T.OPEN || prev.type == T.DASH || prev.type == T.SLASH || prev.type == T.COMMA) {
            return if (next.type == T.DASH) DashRole.TEXT else DashRole.UNARY
        }
        return DashRole.TEXT
    }

    /** What the run `line[start, end)` is. Only [Kind.PLAIN] runs are left in the surrounding paragraph's flow. */
    fun analyze(line: String, start: Int, end: Int): Kind {
        val tokens = tokenize(line, start, end)
        var latin = false
        var operator = false
        var number = false
        var comma = false
        var bracket = false
        var brace = false
        var superSub = false
        tokens.forEachIndexed { i, t ->
            when (t.type) {
                T.SYMBOL -> { latin = latin || t.text.any { isLatinOrGreek(it) }; superSub = superSub || t.text.any { it in SUPER_SUB } }
                T.NUMBER -> number = true
                T.OPERATOR -> operator = true
                T.BAR -> operator = operator || tokens.count { it.type == T.BAR } >= 2
                T.DASH -> if (t.text == "−" || (dashRole(line, tokens, i) != DashRole.TEXT && isSpacedOrSigned(tokens, i))) operator = true // U+2212 is always math
                T.SLASH -> if (isMathSlash(tokens, i)) operator = true
                T.COMMA -> comma = true
                T.OPEN -> { bracket = true; brace = brace || t.text == "{" }
                T.POSTFIX -> superSub = superSub || t.text.any { it in SUPER_SUB }
                else -> {}
            }
        }
        if (latin) return if (operator || superSub || bracket || tokens.any { it.type == T.NUMBER }) Kind.FORMULA else Kind.LATIN
        if (superSub) return Kind.FORMULA // x², ⁿ, ₁ written as Unicode scripts
        if (operator) return if (number || bracket) Kind.FORMULA else Kind.PLAIN
        if (bracket && comma && number) return Kind.COORDINATES // (۲, ۱) · {۱, ۲}
        if (brace && number) return Kind.FORMULA // {۳}
        return Kind.PLAIN
    }

    /**
     * A dash between two bare numbers counts as subtraction only when it is written like an operator (spaces on both
     * sides, or a sign directly before a number at the start / after an operator). `۱۲-۱۵` with no spaces is a
     * range or an identifier until another operator in the run says otherwise.
     */
    private fun isSpacedOrSigned(tokens: List<Token>, i: Int): Boolean {
        val before = tokens.getOrNull(i - 1)
        val after = tokens.getOrNull(i + 1)
        val prev = prevSolid(tokens, i)
        val next = nextSolid(tokens, i)
        if (prev == null || prev.type != T.NUMBER || next == null || next.type != T.NUMBER) return true
        return before?.type == T.SPACE && after?.type == T.SPACE
    }

    /**
     * `۱۲۰۰۰ / ۴۰`, `(a+b)/c`, `x/y` are division; a tight single `۳/۴` (a fraction the digits already keep in order)
     * and dates such as `۱۴۰۱/۰۲/۰۳` are not.
     */
    private fun isMathSlash(tokens: List<Token>, i: Int): Boolean {
        val prev = prevSolid(tokens, i) ?: return false
        val next = nextSolid(tokens, i) ?: return false
        if (!isOperandEnd(prev) || !isOperandStart(next)) return false
        if (prev.type == T.NUMBER && next.type == T.NUMBER) {
            val slashes = tokens.count { it.type == T.SLASH }
            val tight = tokens.getOrNull(i - 1)?.type == T.NUMBER && tokens.getOrNull(i + 1)?.type == T.NUMBER
            if (slashes >= 2 && tight) return false // a date
            return !tight
        }
        return true
    }

    /**
     * The run `line[start, end)` with each unary/binary minus written as `-` or `–` replaced by U+2212, from the token
     * roles (the whole line is the context, so «صفحهٔ ۱۲ - ۱۵» stays a range). Hyphens in words, ranges, dates and prose
     * dashes are left exactly as written.
     */
    fun normalizeMinus(line: String, start: Int = 0, end: Int = line.length): String {
        val run = line.substring(start, end)
        if (run.none { it == '-' || it == '–' }) return run
        val tokens = tokenize(line, start, end)
        val sb = StringBuilder(run)
        tokens.forEachIndexed { i, t ->
            if (t.type == T.DASH && t.text != "−" && dashRole(line, tokens, i) != DashRole.TEXT && isSpacedOrSigned(tokens, i)) {
                sb.setCharAt(t.start - start, MinusClassifier.MATH_MINUS)
            }
        }
        return sb.toString()
    }
}
