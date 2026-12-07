package com.example.ui.math

import com.example.ui.math.MathNode.AtomKind

/**
 * تجزیه‌گر LaTeX (توکن‌ساز + تجزیهٔ بازگشتی نزولی) — بدون Regex شکننده.
 *
 * Tokenizer + recursive-descent parser for the LaTeX subset used by the curriculum.
 * Unknown commands, unbalanced braces, `\left` without `\right`, mismatched `\begin`/`\end`,
 * missing arguments and over-deep nesting are reported as [LatexParseException] (validation),
 * so the caller can fall back instead of showing raw LaTeX.
 */
object LatexParser {

    const val MAX_SOURCE_LENGTH = 4000
    const val MAX_DEPTH = 48

    private sealed class Tok(val pos: Int) {
        class Command(val name: String, pos: Int) : Tok(pos)
        class Ch(val c: Char, pos: Int) : Tok(pos)
        class Open(pos: Int) : Tok(pos)
        class Close(pos: Int) : Tok(pos)
        class Sup(pos: Int) : Tok(pos)
        class Sub(pos: Int) : Tok(pos)
        class Amp(pos: Int) : Tok(pos)
        class NewRow(pos: Int) : Tok(pos)
        class Space(pos: Int) : Tok(pos)
    }

    // ───────────── symbol tables ─────────────

    internal val GREEK = mapOf(
        "alpha" to "α", "beta" to "β", "gamma" to "γ", "delta" to "δ", "epsilon" to "ε", "varepsilon" to "ε",
        "zeta" to "ζ", "eta" to "η", "theta" to "θ", "vartheta" to "ϑ", "iota" to "ι", "kappa" to "κ",
        "lambda" to "λ", "mu" to "μ", "nu" to "ν", "xi" to "ξ", "pi" to "π", "rho" to "ρ", "sigma" to "σ",
        "tau" to "τ", "upsilon" to "υ", "phi" to "φ", "varphi" to "φ", "chi" to "χ", "psi" to "ψ", "omega" to "ω",
        "Gamma" to "Γ", "Delta" to "Δ", "Theta" to "Θ", "Lambda" to "Λ", "Xi" to "Ξ", "Pi" to "Π",
        "Sigma" to "Σ", "Phi" to "Φ", "Psi" to "Ψ", "Omega" to "Ω"
    )

    internal val OPERATORS = mapOf(
        "times" to "×", "cdot" to "·", "div" to "÷", "pm" to "±", "mp" to "∓", "ast" to "∗",
        "cup" to "∪", "cap" to "∩", "setminus" to "∖", "land" to "∧", "lor" to "∨", "wedge" to "∧", "vee" to "∨",
        "circ" to "∘", "oplus" to "⊕", "bullet" to "•"
    )

    internal val RELATIONS = mapOf(
        "approx" to "≈", "leq" to "≤", "le" to "≤", "geq" to "≥", "ge" to "≥", "neq" to "≠", "ne" to "≠",
        "equiv" to "≡", "sim" to "∼", "simeq" to "≃", "cong" to "≅", "propto" to "∝",
        "in" to "∈", "notin" to "∉", "ni" to "∋", "subset" to "⊂", "subseteq" to "⊆", "supset" to "⊃",
        "supseteq" to "⊇", "not\\subset" to "⊄",
        "to" to "→", "rightarrow" to "→", "leftarrow" to "←", "Rightarrow" to "⇒", "Leftarrow" to "⇐",
        "Leftrightarrow" to "⇔", "iff" to "⇔", "implies" to "⇒", "leftrightarrow" to "↔", "mapsto" to "↦",
        "longrightarrow" to "⟶", "Longrightarrow" to "⟹", "Longleftrightarrow" to "⟺",
        "perp" to "⊥", "parallel" to "∥", "mid" to "∣", "ll" to "≪", "gg" to "≫"
    )

    internal val SYMBOLS = mapOf(
        "infty" to "∞", "emptyset" to "∅", "varnothing" to "∅", "forall" to "∀", "exists" to "∃",
        "neg" to "¬", "lnot" to "¬", "partial" to "∂", "nabla" to "∇", "angle" to "∠", "triangle" to "△",
        "degree" to "°", "prime" to "′", "cdots" to "⋯", "ldots" to "…", "dots" to "…", "vdots" to "⋮",
        "ddots" to "⋱", "therefore" to "∴", "because" to "∵", "%" to "%", "$" to "$", "#" to "#",
        "&" to "&", "_" to "_", "{" to "{", "}" to "}", "backslash" to "\\",
        "mathbb{N}" to "ℕ", "mathbb{Z}" to "ℤ", "mathbb{Q}" to "ℚ", "mathbb{R}" to "ℝ", "mathbb{C}" to "ℂ",
        "lbrace" to "{", "rbrace" to "}", "langle" to "⟨", "rangle" to "⟩", "lfloor" to "⌊", "rfloor" to "⌋",
        "lceil" to "⌈", "rceil" to "⌉", "vert" to "|", "Vert" to "‖", "star" to "⋆"
    )

    /** Upright function names (`\sin x`, `\log_2 8`). */
    internal val FUNCTIONS = setOf(
        "sin", "cos", "tan", "cot", "sec", "csc", "log", "ln", "exp", "arcsin", "arccos", "arctan",
        "sinh", "cosh", "tanh", "det", "gcd", "deg", "dim", "arg", "Pr"
    )

    /** Big operators; value = (glyph, limits under/over). */
    internal val BIG_OPERATORS = mapOf(
        "sum" to ("∑" to true), "prod" to ("∏" to true), "coprod" to ("∐" to true),
        "int" to ("∫" to false), "iint" to ("∬" to false), "iiint" to ("∭" to false), "oint" to ("∮" to false),
        "bigcup" to ("⋃" to true), "bigcap" to ("⋂" to true),
        "lim" to ("lim" to true), "max" to ("max" to true), "min" to ("min" to true),
        "sup" to ("sup" to true), "inf" to ("inf" to true), "limsup" to ("lim sup" to true), "liminf" to ("lim inf" to true)
    )

    private val SPACES = mapOf(
        "," to 0.17f, ":" to 0.22f, ">" to 0.22f, ";" to 0.28f, "!" to 0f, " " to 0.25f,
        "quad" to 1f, "qquad" to 2f, "enspace" to 0.5f, "thinspace" to 0.17f
    )

    private val ACCENTS = mapOf(
        "overline" to ("‾" to false), "bar" to ("‾" to false), "vec" to ("→" to false), "hat" to ("^" to false),
        "widehat" to ("^" to false), "tilde" to ("~" to false), "dot" to ("˙" to false), "ddot" to ("¨" to false),
        "underline" to ("_" to true), "overrightarrow" to ("→" to false)
    )

    private val DELIMITER_COMMANDS = mapOf(
        "{" to "{", "}" to "}", "lbrace" to "{", "rbrace" to "}", "langle" to "⟨", "rangle" to "⟩",
        "lvert" to "|", "rvert" to "|", "vert" to "|", "lVert" to "‖", "rVert" to "‖", "Vert" to "‖", "|" to "‖",
        "lfloor" to "⌊", "rfloor" to "⌋", "lceil" to "⌈", "rceil" to "⌉", "lbrack" to "[", "rbrack" to "]"
    )

    private val IGNORED_SIZE_COMMANDS = setOf(
        "displaystyle", "textstyle", "scriptstyle", "big", "Big", "bigg", "Bigg",
        "bigl", "bigr", "Bigl", "Bigr", "biggl", "biggr", "limits", "nolimits", "middle"
    )

    // ───────────── tokenizer ─────────────

    private fun tokenize(src: String): List<Tok> {
        val out = ArrayList<Tok>(src.length)
        var i = 0
        while (i < src.length) {
            val c = src[i]
            when {
                c == '\\' -> {
                    if (i + 1 >= src.length) throw LatexParseException(i, "trailing backslash")
                    val n = src[i + 1]
                    if (n.isLetter() && n.code < 128) {
                        var j = i + 1
                        while (j < src.length && src[j].isLetter() && src[j].code < 128) j++
                        out.add(Tok.Command(src.substring(i + 1, j), i))
                        i = j
                    } else if (n == '\\') {
                        out.add(Tok.NewRow(i)); i += 2
                    } else {
                        out.add(Tok.Command(n.toString(), i)); i += 2
                    }
                }
                c == '{' -> { out.add(Tok.Open(i)); i++ }
                c == '}' -> { out.add(Tok.Close(i)); i++ }
                c == '^' -> { out.add(Tok.Sup(i)); i++ }
                c == '_' -> { out.add(Tok.Sub(i)); i++ }
                c == '&' -> { out.add(Tok.Amp(i)); i++ }
                c == ' ' || c == '\t' || c == '\n' || c == '\r' || c == '\u00A0' -> {
                    while (i < src.length && (src[i] == ' ' || src[i] == '\t' || src[i] == '\n' || src[i] == '\r' || src[i] == '\u00A0')) i++
                    out.add(Tok.Space(i - 1))
                }
                // «1,234.56»: an ASCII comma between a digit and exactly three digits is a thousands separator
                // (kept inside the number, never spaced like the comma of f(1, 2)); written as U+066C internally,
                // which MathNumerals shows as «,» with Western digits and «٬» with Persian digits.
                c == ',' && i > 0 && ProseMathTokenizer.isDigit(src[i - 1]) && i + 3 < src.length + 0 &&
                    (1..3).all { i + it < src.length && ProseMathTokenizer.isDigit(src[i + it]) } &&
                    (i + 4 >= src.length || !ProseMathTokenizer.isDigit(src[i + 4])) -> { out.add(Tok.Ch('٬', i)); i++ }
                else -> { out.add(Tok.Ch(c, i)); i++ }
            }
        }
        return out
    }

    // ───────────── parser ─────────────

    fun parse(source: String): MathNode {
        if (source.isBlank()) throw LatexParseException(0, "empty formula")
        if (source.length > MAX_SOURCE_LENGTH) throw LatexParseException(0, "formula too long (${source.length})")
        val p = P(source, tokenize(source))
        val row = p.parseRow(stopAtClose = false, stopAtAmp = false, stopAtNewRow = false, stopAtRight = false, stopAtEnd = false, depth = 0)
        if (p.i < p.toks.size) {
            val t = p.toks[p.i]
            throw LatexParseException(t.pos, if (t is Tok.Close) "unbalanced '}'" else "unexpected token")
        }
        return if (row.children.size == 1) row.children[0] else row
    }

    /** true when [source] parses without error. */
    fun isValid(source: String): Boolean = runCatching { parse(source) }.isSuccess

    private class P(val src: String, val toks: List<Tok>) {
        var i = 0

        fun peek(): Tok? = toks.getOrNull(i)
        fun skipSpaces() { while (peek() is Tok.Space) i++ }

        fun parseRow(
            stopAtClose: Boolean, stopAtAmp: Boolean, stopAtNewRow: Boolean,
            stopAtRight: Boolean, stopAtEnd: Boolean, depth: Int,
            stopAtBracket: Boolean = false
        ): MathNode.Row {
            if (depth > MAX_DEPTH) throw LatexParseException(peek()?.pos ?: 0, "nesting too deep")
            val items = ArrayList<MathNode>()
            while (true) {
                val t = peek() ?: break
                if (t is Tok.Close) { if (stopAtClose) break else throw LatexParseException(t.pos, "unbalanced '}'") }
                if (t is Tok.Amp) { if (stopAtAmp) break else throw LatexParseException(t.pos, "'&' outside an environment") }
                if (t is Tok.NewRow) {
                    if (stopAtNewRow) break
                    // a line break in a plain formula: keep as a visible separator
                    i++; items.add(MathNode.Space(1f)); continue
                }
                if (t is Tok.Command && t.name == "right") { if (stopAtRight) break else throw LatexParseException(t.pos, "\\right without \\left") }
                if (t is Tok.Command && t.name == "end") { if (stopAtEnd) break else throw LatexParseException(t.pos, "\\end without \\begin") }
                if (stopAtBracket && t is Tok.Ch && t.c == ']') break
                if (t is Tok.Space) { i++; continue }
                if (t is Tok.Sup || t is Tok.Sub) {
                    // script with an empty base, e.g. "{}^{14}C"
                    val base = if (items.isNotEmpty()) items.removeAt(items.lastIndex) else MathNode.Row(emptyList())
                    items.add(parseScripts(base, depth))
                    continue
                }
                val atom = parseAtom(depth) ?: continue
                skipSpaces()
                val next = peek()
                if (next is Tok.Sup || next is Tok.Sub) {
                    items.add(if (atom is MathNode.BigOperator) parseLimits(atom, depth) else parseScripts(atom, depth))
                } else {
                    items.add(atom)
                }
            }
            return MathNode.Row(mergeNumbers(items))
        }

        /** Joins consecutive digit/decimal atoms so "12.35" stays one number (operand order is never touched). */
        private fun mergeNumbers(items: List<MathNode>): List<MathNode> {
            val out = ArrayList<MathNode>(items.size)
            for (n in items) {
                val last = out.lastOrNull()
                if (n is MathNode.Atom && n.kind == AtomKind.NUMBER && last is MathNode.Atom && last.kind == AtomKind.NUMBER) {
                    out[out.lastIndex] = MathNode.Atom(last.text + n.text, AtomKind.NUMBER)
                } else out.add(n)
            }
            return out
        }

        private fun parseScripts(base: MathNode, depth: Int): MathNode {
            var sup: MathNode? = null
            var sub: MathNode? = null
            while (true) {
                skipSpaces()
                val t = peek()
                if (t is Tok.Sup) {
                    if (sup != null) throw LatexParseException(t.pos, "double superscript")
                    i++; sup = parseArgument(depth + 1, "superscript")
                } else if (t is Tok.Sub) {
                    if (sub != null) throw LatexParseException(t.pos, "double subscript")
                    i++; sub = parseArgument(depth + 1, "subscript")
                } else break
            }
            return MathNode.Scripts(base, sup, sub)
        }

        private fun parseLimits(op: MathNode.BigOperator, depth: Int): MathNode {
            val s = parseScripts(MathNode.Row(emptyList()), depth) as MathNode.Scripts
            return op.copy(lower = s.sub, upper = s.sup)
        }

        /** One argument: a `{group}`, a single command, or a single character. */
        fun parseArgument(depth: Int, what: String): MathNode {
            skipSpaces()
            val t = peek() ?: throw LatexParseException(src.length, "missing $what")
            return when (t) {
                is Tok.Open -> parseGroup(depth)
                is Tok.Ch -> { i++; atomFor(t.c) }
                is Tok.Command -> parseAtom(depth) ?: throw LatexParseException(t.pos, "missing $what")
                else -> throw LatexParseException(t.pos, "missing $what")
            }
        }

        fun parseGroup(depth: Int): MathNode {
            val open = peek()
            if (open !is Tok.Open) throw LatexParseException(open?.pos ?: src.length, "expected '{'")
            i++
            val row = parseRow(stopAtClose = true, stopAtAmp = false, stopAtNewRow = false, stopAtRight = false, stopAtEnd = false, depth = depth + 1)
            val close = peek()
            if (close !is Tok.Close) throw LatexParseException(open.pos, "unbalanced '{'")
            i++
            return if (row.children.size == 1) row.children[0] else row
        }

        /** Reads a `{…}` group as raw text (for `\text`, `\begin{env}`). */
        fun readRawGroup(): String {
            skipSpaces()
            val open = peek()
            if (open !is Tok.Open) throw LatexParseException(open?.pos ?: src.length, "expected '{'")
            var depthB = 0
            val start = open.pos + 1
            var k = open.pos
            while (k < src.length) {
                val c = src[k]
                if (c == '\\' && k + 1 < src.length) { k += 2; continue }
                if (c == '{') depthB++
                if (c == '}') { depthB--; if (depthB == 0) break }
                k++
            }
            if (k >= src.length) throw LatexParseException(open.pos, "unbalanced '{'")
            // advance tokens past position k
            while (i < toks.size && toks[i].pos <= k) i++
            return src.substring(start, k)
        }

        private fun atomFor(c: Char): MathNode.Atom = when {
            c.isDigit() || c in "۰۱۲۳۴۵۶۷۸۹٠١٢٣٤٥٦٧٨٩" -> MathNode.Atom(c.toString(), AtomKind.NUMBER)
            c == '.' || c == '٫' -> MathNode.Atom(c.toString(), AtomKind.NUMBER)
            // Persian/Arabic thousands separator (U+066C) is unambiguous, so «۲۴۰٬۰۰۰» stays one number and
            // MathNumerals maps it to «240,000» in Western-digit mode. (ASCII ',' stays punctuation: f(1,2).)
            c == '٬' -> MathNode.Atom(c.toString(), AtomKind.NUMBER)
            c == '-' || c == '−' || c == '–' -> MathNode.Atom("−", AtomKind.OPERATOR)
            c in "+*/" -> MathNode.Atom(if (c == '*') "∗" else c.toString(), AtomKind.OPERATOR)
            c in "×÷±·" -> MathNode.Atom(c.toString(), AtomKind.OPERATOR)
            c in "=<>≤≥≠≈" -> MathNode.Atom(c.toString(), AtomKind.RELATION)
            c in "([" -> MathNode.Atom(c.toString(), AtomKind.OPEN)
            c in ")]" -> MathNode.Atom(c.toString(), AtomKind.CLOSE)
            c in ",;:!?'|٪%" -> MathNode.Atom(if (c == '\'') "′" else c.toString(), AtomKind.PUNCT)
            c.isLetter() && c.code < 0x0600 -> MathNode.Atom(c.toString(), AtomKind.VARIABLE)
            else -> MathNode.Atom(c.toString(), AtomKind.SYMBOL)
        }

        fun parseAtom(depth: Int): MathNode? {
            val t = peek() ?: return null
            when (t) {
                is Tok.Open -> return parseGroup(depth)
                is Tok.Ch -> {
                    i++
                    // a Persian/Arabic word typed directly inside the formula is kept as text
                    if (isRtlLetter(t.c)) {
                        val sb = StringBuilder().append(t.c)
                        while (true) {
                            val n = peek()
                            if (n is Tok.Ch && (isRtlLetter(n.c) || n.c == '\u200C')) { sb.append(n.c); i++ }
                            else if (n is Tok.Space && (toks.getOrNull(i + 1) as? Tok.Ch)?.c?.let(::isRtlLetter) == true) { sb.append(' '); i++ }
                            else break
                        }
                        return MathNode.Text(sb.toString())
                    }
                    return atomFor(t.c)
                }
                is Tok.Command -> { i++; return parseCommand(t, depth) }
                else -> { i++; return null }
            }
        }

        private fun parseCommand(t: Tok.Command, depth: Int): MathNode? {
            val name = t.name
            GREEK[name]?.let { return MathNode.Atom(it, AtomKind.VARIABLE) }
            OPERATORS[name]?.let { return MathNode.Atom(it, AtomKind.OPERATOR) }
            RELATIONS[name]?.let { return MathNode.Atom(it, AtomKind.RELATION) }
            SPACES[name]?.let { return MathNode.Space(it) }
            if (name in FUNCTIONS) return MathNode.Atom(name, AtomKind.FUNCTION)
            BIG_OPERATORS[name]?.let { (glyph, under) -> return MathNode.BigOperator(glyph, null, null, under) }
            ACCENTS[name]?.let { (glyph, under) -> return MathNode.Accent(parseArgument(depth + 1, "\\$name argument"), glyph, under) }
            if (name in IGNORED_SIZE_COMMANDS) return null
            when (name) {
                "frac", "dfrac", "tfrac", "cfrac" -> {
                    val num = parseArgument(depth + 1, "numerator")
                    val den = parseArgument(depth + 1, "denominator")
                    return MathNode.Fraction(num, den)
                }
                "binom" -> {
                    val n = parseArgument(depth + 1, "binom n")
                    val k = parseArgument(depth + 1, "binom k")
                    return MathNode.Fenced("(", ")", MathNode.Matrix(listOf(listOf(n), listOf(k)), "", ""))
                }
                "sqrt" -> {
                    skipSpaces()
                    var index: MathNode? = null
                    val nt = peek()
                    if (nt is Tok.Ch && nt.c == '[') {
                        i++
                        index = parseRow(stopAtClose = false, stopAtAmp = false, stopAtNewRow = false, stopAtRight = false, stopAtEnd = false, depth = depth + 1, stopAtBracket = true)
                        val close = peek()
                        if (close !is Tok.Ch || close.c != ']') throw LatexParseException(nt.pos, "unclosed root index '['")
                        i++
                    }
                    return MathNode.Root(parseArgument(depth + 1, "radicand"), index)
                }
                "left" -> {
                    val open = readDelimiter(t)
                    val body = parseRow(stopAtClose = false, stopAtAmp = false, stopAtNewRow = false, stopAtRight = true, stopAtEnd = false, depth = depth + 1)
                    val r = peek()
                    if (r !is Tok.Command || r.name != "right") throw LatexParseException(t.pos, "\\left without \\right")
                    i++
                    val close = readDelimiter(r)
                    return MathNode.Fenced(open, close, body)
                }
                "text", "textrm", "mathrm", "textbf", "mathbf", "textit", "mathit", "operatorname", "mbox", "textup", "textsf", "mathsf" -> {
                    val raw = readRawGroup()
                    return if (name == "operatorname" || name == "mathrm" || name == "mathbf" || name == "mathit" || name == "mathsf") {
                        // math-mode font commands still contain math: parse, but keep a simple word as one atom
                        if (raw.all { it.isLetter() && it.code < 128 }) MathNode.Atom(raw, if (name == "operatorname") AtomKind.FUNCTION else AtomKind.VARIABLE)
                        else LatexParser.parse(raw)
                    } else MathNode.Text(unescapeText(raw))
                }
                "mathbb" -> {
                    val raw = readRawGroup().trim()
                    val g = SYMBOLS["mathbb{$raw}"] ?: throw LatexParseException(t.pos, "unknown \\mathbb{$raw}")
                    return MathNode.Atom(g, AtomKind.SYMBOL)
                }
                "not" -> {
                    val next = parseArgument(depth + 1, "\\not argument")
                    if (next is MathNode.Atom) {
                        val negated = when (next.text) { "=" -> "≠"; "∈" -> "∉"; "⊂" -> "⊄"; "⊆" -> "⊈"; "<" -> "≮"; ">" -> "≯"; else -> next.text + "\u0338" }
                        return MathNode.Atom(negated, AtomKind.RELATION)
                    }
                    return next
                }
                "begin" -> return parseEnvironment(t, depth)
                "pmod" -> {
                    val arg = parseArgument(depth + 1, "\\pmod argument")
                    return MathNode.Row(listOf(MathNode.Space(0.5f), MathNode.Fenced("(", ")", MathNode.Row(listOf(MathNode.Atom("mod", AtomKind.FUNCTION), MathNode.Space(0.25f), arg)))))
                }
            }
            SYMBOLS[name]?.let { return MathNode.Atom(it, if (name == "%") AtomKind.PUNCT else AtomKind.SYMBOL) }
            DELIMITER_COMMANDS[name]?.let { return MathNode.Atom(it, AtomKind.SYMBOL) }
            throw LatexParseException(t.pos, "unknown command \\$name")
        }

        private fun readDelimiter(cmd: Tok.Command): String {
            skipSpaces()
            val d = peek() ?: throw LatexParseException(cmd.pos, "missing delimiter after \\${cmd.name}")
            i++
            return when (d) {
                is Tok.Ch -> when (d.c) { '.' -> ""; '(', ')', '[', ']', '|', '/' -> d.c.toString(); '<' -> "⟨"; '>' -> "⟩"
                    else -> throw LatexParseException(d.pos, "bad delimiter '${d.c}'") }
                is Tok.Command -> DELIMITER_COMMANDS[d.name] ?: throw LatexParseException(d.pos, "bad delimiter \\${d.name}")
                else -> throw LatexParseException(d.pos, "bad delimiter")
            }
        }

        private fun parseEnvironment(begin: Tok.Command, depth: Int): MathNode {
            val env = readRawGroup().trim()
            if (env == "array") readRawGroup() // column spec, e.g. {cc|c}
            val rows = ArrayList<List<MathNode>>()
            var current = ArrayList<MathNode>()
            while (true) {
                val cell = parseRow(stopAtClose = false, stopAtAmp = true, stopAtNewRow = true, stopAtRight = false, stopAtEnd = true, depth = depth + 1)
                current.add(if (cell.children.size == 1) cell.children[0] else cell)
                val t = peek() ?: throw LatexParseException(begin.pos, "\\begin{$env} without \\end{$env}")
                when {
                    t is Tok.Amp -> { i++ }
                    t is Tok.NewRow -> { i++; rows.add(current); current = ArrayList() }
                    t is Tok.Command && t.name == "end" -> {
                        i++
                        val endName = readRawGroup().trim()
                        if (endName != env) throw LatexParseException(t.pos, "\\begin{$env} closed by \\end{$endName}")
                        if (current.any { !(it is MathNode.Row && it.children.isEmpty()) } || rows.isEmpty()) rows.add(current)
                        break
                    }
                    else -> throw LatexParseException(t.pos, "unexpected token in $env")
                }
            }
            return when (env) {
                "cases", "dcases" -> MathNode.Cases(rows.map { r -> r[0] to r.getOrNull(1) })
                "matrix", "smallmatrix", "aligned", "align", "align*", "gathered", "array", "split" -> MathNode.Matrix(rows, "", "")
                "pmatrix" -> MathNode.Matrix(rows, "(", ")")
                "bmatrix" -> MathNode.Matrix(rows, "[", "]")
                "Bmatrix" -> MathNode.Matrix(rows, "{", "}")
                "vmatrix" -> MathNode.Matrix(rows, "|", "|")
                "Vmatrix" -> MathNode.Matrix(rows, "‖", "‖")
                else -> throw LatexParseException(begin.pos, "unknown environment $env")
            }
        }

        private fun unescapeText(s: String): String =
            s.replace("\\%", "%").replace("\\&", "&").replace("\\_", "_").replace("\\#", "#").replace("\\{", "{").replace("\\}", "}").replace("\\$", "$")
    }

    internal fun isRtlLetter(c: Char): Boolean {
        // digits and the Arabic-script number signs (٪ U+066A, decimal ٫ U+066B, thousands ٬ U+066C) are not letters
        if (c in '\u06F0'..'\u06F9' || c in '\u0660'..'\u066C') return false
        return c in '\u0600'..'\u06FF' || c in '\u0750'..'\u077F' || c in '\uFB50'..'\uFDFF' || c in '\uFE70'..'\uFEFF'
    }
}
