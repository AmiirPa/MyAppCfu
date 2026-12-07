package com.example.ui.math

import java.util.Collections

/**
 * موتور مرکزی و واحد رندر محتوای ریاضی کل برنامه (Global Mathematical Content Rendering Engine).
 *
 * Single entry point for every math concern in the app:
 *  - detection / segmentation ([MathSegmenter]) — independent of subject name,
 *  - parsing + validation ([LatexParser]) with an LRU cache,
 *  - inline vs display classification ([MathBlock]),
 *  - text fallback ([MathLinearizer]) and accessibility text ([MathSpeech]),
 *  - minus ([MinusClassifier]) and numeral ([MathNumerals]) correctness,
 *  - BiDi isolation (every formula is an LTR isolate `LRI … PDI`, never put in an RTL container),
 *  - error handling: a formula that fails to parse is logged ([MathErrorLog]) and shown through a
 *    humanized fallback — never as raw LaTeX and never silently dropped.
 * The Compose renderer (MathFormulaView) and the prose pipeline (BidiFormatter / ReadingText / BiDiText)
 * both call this object; there is no second math engine.
 * Plain (non-LaTeX) inline math runs are still isolated by the existing [com.example.ui.components.MathRunIsolator],
 * which is this engine's plain-text detection stage.
 */
object MathEngine {
    const val LRI = '\u2066'
    const val PDI = '\u2069'
    private const val PLACEHOLDER_BASE = '\uE000'
    private const val MAX_PLACEHOLDERS = 0x0F00

    sealed class ParseResult {
        abstract val source: String
        data class Success(override val source: String, val node: MathNode) : ParseResult()
        data class Failure(override val source: String, val error: String, val position: Int) : ParseResult()
    }

    /** A rendering block for composables: prose (may still contain inline formulas) or a display formula. */
    sealed class MathBlock {
        data class Prose(val text: String) : MathBlock()
        data class Display(val source: String) : MathBlock()
    }

    private val cache: MutableMap<String, ParseResult> = Collections.synchronizedMap(
        object : LinkedHashMap<String, ParseResult>(256, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ParseResult>?) = size > 1024
        }
    )

    fun containsMath(text: String): Boolean = MathSegmenter.containsMath(text)

    fun parse(source: String): ParseResult {
        val key = source.trim()
        cache[key]?.let { return it }
        val result = try {
            ParseResult.Success(key, LatexParser.parse(key))
        } catch (e: LatexParseException) {
            MathErrorLog.record(key, e.message ?: "parse error", e.position)
            ParseResult.Failure(key, e.message ?: "parse error", e.position)
        } catch (e: RuntimeException) {
            MathErrorLog.record(key, e.toString(), 0)
            ParseResult.Failure(key, e.toString(), 0)
        } catch (e: StackOverflowError) {
            MathErrorLog.record(key, "stack overflow", 0)
            ParseResult.Failure(key, "stack overflow", 0)
        }
        cache[key] = result
        return result
    }

    /** Linear Unicode text of one formula (fallback when parsing fails — never raw LaTeX). */
    fun linearize(source: String, persianDigits: Boolean): String = when (val r = parse(source)) {
        is ParseResult.Success -> MathLinearizer.toLinear(r.node, persianDigits)
        is ParseResult.Failure -> MathNumerals.localize(humanizeFallback(source), persianDigits)
    }

    /** Spoken Persian description for TalkBack. */
    fun speak(source: String, persianDigits: Boolean = true): String = when (val r = parse(source)) {
        is ParseResult.Success -> MathSpeech.describe(r.node)
        is ParseResult.Failure -> linearize(source, persianDigits)
    }

    /** One formula as an isolated LTR island inside RTL prose: `LRI ⁣linear⁣ PDI` (the ⁣ marks keep re-formatting idempotent). */
    fun island(linear: String, unbreakable: Boolean = true): String =
        "$LRI${MathSegmenter.RENDERED_MARK}${if (unbreakable) glue(linear) else linear}${MathSegmenter.RENDERED_MARK}$PDI"

    /** A display formula on its own line longer than this may still wrap at its spaces (never mid-token). */
    private const val DISPLAY_GLUE_MAX = 40

    /** U+2060 WORD JOINER: forbids a line break at its position (UAX #14 class WJ), invisible, zero width. */
    const val WJ = '\u2060'

    /**
     * Makes one formula a single unbreakable unit for the line breaker, without changing what is drawn.
     *
     * Inside a wrapping RTL paragraph an LTR formula that breaks at one of its spaces is split over two lines: its
     * first half is drawn at the LEFT end of one line and its second half at the RIGHT start of the next, which is
     * what users saw as "half the formula on top, half below". A WORD JOINER after every non-letter/non-digit (space,
     * operator, slash, bracket, bar…) removes every break opportunity inside the formula (letters/digits next to
     * each other never break). Marks and format controls (LRI/PDI, ZWNJ, harakat) get nothing, so Persian \text
     * keeps its joining. Idempotent: an existing joiner is never doubled.
     */
    fun glue(s: String): String {
        if (s.length < 2) return s
        val sb = StringBuilder(s.length + 8)
        for (i in s.indices) {
            val c = s[i]
            sb.append(c)
            if (i == s.lastIndex || c == WJ || s[i + 1] == WJ) continue
            if (c.isLetterOrDigit()) continue
            when (Character.getType(c)) {
                Character.NON_SPACING_MARK.toInt(), Character.ENCLOSING_MARK.toInt(), Character.COMBINING_SPACING_MARK.toInt(),
                Character.FORMAT.toInt() -> continue
            }
            sb.append(WJ)
        }
        return sb.toString()
    }

    /** Removes the line-break joiners [glue] added (for search, share and string comparisons). */
    fun unglue(s: String): String = if (s.indexOf(WJ) < 0) s else s.replace(WJ.toString(), "")

    /**
     * For every plain-string pipeline: replaces each formula by a placeholder, runs [transformText] on the
     * remaining prose (digits, honorifics, minus normalization, BiDi islands for plain math…) and then puts
     * each formula back as an isolated linear island. Backslashes and braces of the LaTeX source never reach
     * [transformText], so nothing in that pipeline can damage them.
     */
    fun formatPlain(raw: String, persianDigits: Boolean, transformText: (String) -> String): String {
        if (!MathSegmenter.mayContainMath(raw)) return transformText(raw)
        // an island from an earlier pass: drop its own LRI/PDI, it is rebuilt below (idempotent formatting)
        val input = if (raw.indexOf(MathSegmenter.RENDERED_MARK) >= 0) {
            raw.replace("$LRI${MathSegmenter.RENDERED_MARK}", MathSegmenter.RENDERED_MARK.toString())
                .replace("${MathSegmenter.RENDERED_MARK}$PDI", MathSegmenter.RENDERED_MARK.toString())
        } else raw
        val segments = MathSegmenter.split(input)
        if (segments.none { it is MathSegmenter.Segment.Math }) return transformText(input)
        val islands = ArrayList<String>()
        val sb = StringBuilder(input.length)
        for (seg in segments) {
            when (seg) {
                is MathSegmenter.Segment.Text -> sb.append(seg.text)
                is MathSegmenter.Segment.Math -> {
                    if (islands.size >= MAX_PLACEHOLDERS) { sb.append(' '); continue }
                    val linear = if (seg.delimiter == MathSegmenter.Delimiter.RENDERED) MathNumerals.localize(seg.source, persianDigits)
                    else linearize(seg.source, persianDigits)
                    val ph = PLACEHOLDER_BASE + islands.size
                    islands.add(island(linear, unbreakable = !seg.display || unglue(linear).length <= DISPLAY_GLUE_MAX))
                    // a display formula is its own line in plain text
                    if (seg.display) {
                        if (sb.isNotEmpty() && sb.last() != '\n') sb.append('\n')
                        sb.append(ph).append('\n')
                    } else sb.append(ph)
                }
            }
        }
        val transformed = transformText(sb.toString().trimEnd('\n'))
        val out = StringBuilder(transformed.length + islands.sumOf { it.length })
        for (ch in transformed) {
            val idx = ch - PLACEHOLDER_BASE
            if (idx in islands.indices) out.append(islands[idx]) else out.append(ch)
        }
        // a placeholder that the transform dropped would silently lose a formula: append it rather than lose it
        islands.forEachIndexed { k, isl -> if (transformed.indexOf(PLACEHOLDER_BASE + k) < 0) out.append(' ').append(isl) }
        return out.toString()
    }

    /**
     * The ONE prose entry point for every screen (question, option, answer sheet, card, memo, table cell, search
     * result…): LaTeX formulas become isolated LTR islands, undelimited math inside Persian prose (`A ∩ (B ∪ C)`,
     * `۵۰۰ − ۳۵۰ = ۱۵۰`, `TR = P × Q`, `۱۲۰۰۰ / ۴۰`) is found by [ProseMathTokenizer] and isolated, minus signs get
     * their mathematical glyph, digits follow the app's digit setting — the same pipeline the lesson reader uses.
     */
    fun formatProse(raw: String, persianDigits: Boolean = com.example.ui.components.BidiFormatter.usePersianDigits): String {
        if (raw.isEmpty()) return raw
        // links and e-mail addresses are never math: kept byte-for-byte (no Persian digits, no minus) as LTR isolates
        val urls = ArrayList<String>()
        val protectedRaw = if (raw.contains("://") || raw.contains("www.")) protectUrls(raw, urls) else raw
        val formatted = runCatching { com.example.ui.components.BidiFormatter.formatMixedPersianText(protectedRaw, persianDigits) }
            .getOrElse { isolateInline(protectedRaw, persianDigits) }
        val lines = formatted.split('\n').joinToString("\n") { isolateLtrLine(it) }
        if (urls.isEmpty()) return lines
        val out = StringBuilder(lines.length + urls.sumOf { it.length + 2 })
        for (ch in lines) {
            val k = ch - URL_PLACEHOLDER_BASE
            if (k in urls.indices) out.append(LRI).append(urls[k]).append(PDI) else out.append(ch)
        }
        return out.toString()
    }

    private const val URL_PLACEHOLDER_BASE = '\uEF00'

    /** Replaces each `scheme://…` or `www.…` run (up to a space, a Persian letter or a closing bracket/quote) by a placeholder. */
    private fun protectUrls(raw: String, urls: MutableList<String>): String {
        val sb = StringBuilder(raw.length)
        var i = 0
        while (i < raw.length) {
            val atUrl = raw.startsWith("http://", i) || raw.startsWith("https://", i) || raw.startsWith("www.", i)
            if (!atUrl || urls.size >= 0xF0) { sb.append(raw[i]); i++; continue }
            var j = i
            while (j < raw.length && !raw[j].isWhitespace() && !LatexParser.isRtlLetter(raw[j]) && raw[j] !in "()[]«»\"'،؛") j++
            while (j > i && raw[j - 1] in ".,;:!?") j-- // sentence punctuation after a link stays prose
            urls.add(raw.substring(i, j))
            sb.append(URL_PLACEHOLDER_BASE + (urls.size - 1))
            i = j
        }
        return sb.toString()
    }

    /**
     * A line with no right-to-left letter at all (an option `(A ∩ B) ∪ (A ∩ C)`, `TR = P × Q`, an English sentence) is
     * drawn inside right-to-left screens, whose paragraph direction is RTL: unisolated, the bracket-pair rule of the
     * BiDi algorithm makes `) ∪ (` right-to-left and the two halves trade places. Such a line becomes one LTR isolate.
     */
    fun isolateLtrLine(line: String): String {
        if (line.isBlank() || line.indexOf(LRI) >= 0 || line.indexOf('\u202D') >= 0) return line
        if (line.any { LatexParser.isRtlLetter(it) }) return line
        if (line.none { it.isLetterOrDigit() }) return line
        val lead = line.length - line.trimStart().length
        val trail = line.trimEnd().length
        return line.substring(0, lead) + LRI + line.substring(lead, trail) + PDI + line.substring(trail)
    }

    /**
     * Light variant of [formatProse] for text that must keep every other character as written (Arabic with harakat,
     * memo cards, glossary): only formulas are isolated (LaTeX → linear island, plain math → `LRI … PDI`) and minus
     * signs inside detected formulas become U+2212. No digit, honorific or Arabic processing.
     */
    fun isolateInline(raw: String, persianDigits: Boolean = com.example.ui.components.BidiFormatter.usePersianDigits): String =
        if (raw.isEmpty()) raw else formatPlain(raw, persianDigits) { prose ->
            prose.split('\n').joinToString("\n") { com.example.ui.components.MathRunIsolator.isolate(it, normalizeMinus = true) }
        }

    /**
     * A line that is nothing but one formula (an option such as `(A − (A ∩ B)) ∩ (A ∩ C)`): drawn as one LTR unit
     * that scrolls horizontally inside its own box when it is wider than the screen, instead of wrapping mid-formula.
     */
    fun isStandaloneFormulaLine(formatted: String): Boolean {
        if (formatted.indexOf(LRI) < 0 || formatted.indexOf('\n') >= 0) return false
        val first = formatted.indexOf(LRI)
        if (formatted.lastIndexOf(LRI) != first) return false
        val last = formatted.lastIndexOf(PDI)
        if (last < first) return false
        val outside = formatted.substring(0, first) + formatted.substring(last + 1)
        if (!outside.all { it.isWhitespace() || it == '.' || it == '،' || it == '\u200E' || it == '\u200F' }) return false
        // only a formula, never an English sentence (that one must keep wrapping)
        val inner = formatted.substring(first + 1, last).filter { it != WJ && it != MathSegmenter.RENDERED_MARK && it !in '\u2066'..'\u2069' && it !in '\u202A'..'\u202E' }
        if (formatted.indexOf(MathSegmenter.RENDERED_MARK) >= 0) return true
        val kind = ProseMathTokenizer.analyze(inner, 0, inner.length)
        return kind == ProseMathTokenizer.Kind.FORMULA || kind == ProseMathTokenizer.Kind.COORDINATES
    }

    /** Applies [transform] to prose segments only, leaving every formula segment byte-for-byte intact. */
    fun mapProse(raw: String, transform: (String) -> String): String {
        if (!MathSegmenter.mayContainMath(raw)) return transform(raw)
        val segments = MathSegmenter.split(raw)
        if (segments.none { it is MathSegmenter.Segment.Math }) return transform(raw)
        return buildString {
            for (seg in segments) when (seg) {
                is MathSegmenter.Segment.Text -> append(transform(seg.text))
                is MathSegmenter.Segment.Math -> append(reassemble(seg))
            }
        }
    }

    private fun reassemble(seg: MathSegmenter.Segment.Math): String = when (seg.delimiter) {
        MathSegmenter.Delimiter.PAREN -> "\\(${seg.source}" + if (seg.closed) "\\)" else ""
        MathSegmenter.Delimiter.BRACKET -> "\\[${seg.source}" + if (seg.closed) "\\]" else ""
        MathSegmenter.Delimiter.DOUBLE_DOLLAR -> "$$${seg.source}$$"
        MathSegmenter.Delimiter.DOLLAR -> "$${seg.source}$"
        MathSegmenter.Delimiter.ENVIRONMENT -> seg.source
        MathSegmenter.Delimiter.RENDERED -> "${MathSegmenter.RENDERED_MARK}${seg.source}${MathSegmenter.RENDERED_MARK}"
    }

    /**
     * Splits a paragraph into prose and display-formula blocks for the native renderer. Display formulas are
     * `\[…\]`, `$$…$$`, bare environments, and an inline `\(…\)` that stands alone on its own line.
     */
    fun blocks(raw: String): List<MathBlock> {
        if (!MathSegmenter.mayContainMath(raw)) return listOf(MathBlock.Prose(raw))
        val out = ArrayList<MathBlock>()
        val prose = StringBuilder()
        fun flush() {
            val t = prose.toString().trim('\n', ' ')
            if (t.isNotEmpty()) out.add(MathBlock.Prose(t))
            prose.clear()
        }
        for (line in raw.split('\n')) {
            val segs = MathSegmenter.split(line)
            val maths = segs.filterIsInstance<MathSegmenter.Segment.Math>()
            val onlyOneFormula = maths.size == 1 && segs.all { it is MathSegmenter.Segment.Math || (it as MathSegmenter.Segment.Text).text.isBlank() } &&
                maths[0].delimiter != MathSegmenter.Delimiter.RENDERED
            if (onlyOneFormula) {
                flush(); out.add(MathBlock.Display(maths[0].source)); continue
            }
            if (maths.none { it.display }) {
                if (prose.isNotEmpty()) prose.append('\n')
                prose.append(line); continue
            }
            for (seg in segs) when (seg) {
                is MathSegmenter.Segment.Math -> if (seg.display) { flush(); out.add(MathBlock.Display(seg.source)) } else prose.append(reassemble(seg))
                is MathSegmenter.Segment.Text -> prose.append(seg.text)
            }
            prose.append('\n')
        }
        flush()
        return out
    }

    /** Text used by search and share: formulas become their linear form so a query like "x²" or "√" matches. */
    fun searchableText(raw: String): String = formatPlain(raw, persianDigits = false) { it }
        .replace(LRI.toString(), "").replace(PDI.toString(), "").replace(MathSegmenter.RENDERED_MARK.toString(), "").replace(WJ.toString(), "")

    /** Search match that also finds formulas by their visible form (`x²`, `√`, `π`), not only by LaTeX source. */
    fun matches(text: String, query: String, ignoreCase: Boolean = true): Boolean {
        if (text.contains(query, ignoreCase)) return true
        if (!MathSegmenter.mayContainMath(text) || !containsMath(text)) return false
        val q = MathNumerals.localize(query, persian = false)
        return searchableText(text).contains(q, ignoreCase) ||
            MathNumerals.localize(searchableText(text), persian = true).contains(query, ignoreCase)
    }

    /**
     * Best-effort readable text for a formula that failed validation: known commands become symbols,
     * `\frac{a}{b}` becomes `(a)/(b)`, remaining braces and backslashes are removed. Never returns raw LaTeX.
     */
    fun humanizeFallback(source: String): String {
        var s = source
        // \frac{a}{b} → (a)/(b), innermost first
        repeat(16) {
            val idx = s.indexOf("\\frac")
            if (idx < 0) return@repeat
            val a = readBraced(s, idx + 5) ?: run { s = s.replaceFirst("\\frac", "/"); return@repeat }
            val b = readBraced(s, a.second) ?: run { s = s.replaceFirst("\\frac", "/"); return@repeat }
            s = s.substring(0, idx) + "(" + a.first + ")/(" + b.first + ")" + s.substring(b.second)
        }
        val sb = StringBuilder()
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c == '\\' && i + 1 < s.length) {
                var j = i + 1
                if (s[j].isLetter()) { while (j < s.length && s[j].isLetter()) j++ } else j++
                val name = s.substring(i + 1, j)
                val sym = LatexParser.GREEK[name] ?: LatexParser.OPERATORS[name] ?: LatexParser.RELATIONS[name]
                    ?: LatexParser.SYMBOLS[name] ?: LatexParser.BIG_OPERATORS[name]?.first
                    ?: when (name) { "sqrt" -> "√"; "left", "right", "displaystyle", "text", "mathrm", "begin", "end", "," , ";", "!", "quad" -> " "; "\\" -> " ; "; else -> if (name in LatexParser.FUNCTIONS) name else "" }
                sb.append(sym)
                i = j
                continue
            }
            when (c) {
                '{', '}' -> {}
                '-' -> sb.append('−')
                '&' -> sb.append(' ')
                else -> sb.append(c)
            }
            i++
        }
        return sb.toString().replace(Regex("\\s{2,}"), " ").trim()
    }

    private fun readBraced(s: String, from: Int): Pair<String, Int>? {
        var k = from
        while (k < s.length && s[k] == ' ') k++
        if (k >= s.length) return null
        if (s[k] != '{') return s[k].toString() to (k + 1)
        var depth = 0
        val start = k
        while (k < s.length) {
            if (s[k] == '{') depth++ else if (s[k] == '}') { depth--; if (depth == 0) return s.substring(start + 1, k) to (k + 1) }
            k++
        }
        return null
    }

    internal fun clearCacheForTests() = cache.clear()
}

/**
 * ثبت خطاهای فرمول: هیچ فرمولی بی‌صدا حذف نمی‌شود؛ خطا ثبت و نسخهٔ جایگزین خوانا نمایش داده می‌شود.
 * Keeps the last errors in memory (for tests and diagnostics) and forwards them to Logcat when available.
 */
object MathErrorLog {
    data class Entry(val source: String, val message: String, val position: Int)

    private val entries = ArrayDeque<Entry>()
    private const val MAX = 64

    @Synchronized
    fun record(source: String, message: String, position: Int) {
        if (entries.size >= MAX) entries.removeFirst()
        entries.addLast(Entry(source.take(200), message, position))
        try {
            android.util.Log.w("MathEngine", "LaTeX error at $position: $message in «${source.take(120)}»")
        } catch (_: Throwable) {
            // plain JVM unit tests: android.util.Log is not available
        }
    }

    @Synchronized
    fun recent(): List<Entry> = entries.toList()

    @Synchronized
    fun clear() = entries.clear()
}
