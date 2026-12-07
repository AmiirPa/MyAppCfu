package com.example.data.exam

/**
 * پاسخ‌نامهٔ تمیز (فقط برای نمایش؛ دادهٔ سؤال دست نمی‌خورد).
 *
 * متن «پاسخ تشریحی» بانک‌ها معمولاً این شکل را دارد:
 *   پاسخ: گزینهٔ ۴ (کلید اولیهٔ رسمی سنجش — https://…/3.pdf).
 *   …توضیح…
 *   منبع: کنکور سراسری انسانی دی ۱۴۰۱، دفترچهٔ ۱ — https://…/1.pdf، سؤال ۱
 * و «نکتهٔ سریع» گاهی فقط «کلید رسمی: گزینهٔ ۴» است که همان پاسخ را تکرار می‌کند.
 * [AnswerSheetParser.parse] این متن را به «پاسخ درست» + گام‌های کوتاه «راه حل» + یک «نکته» + یک خط منبع
 * تبدیل می‌کند؛ پیوندهای خام از متن نمایشی برداشته می‌شوند و در [AnswerSheetContent.sourceUrls] نگه داشته می‌شوند.
 */
data class AnswerSheetContent(
    /** شمارهٔ گزینهٔ درست از ۱ (همیشه از correctOptionIndex خود سؤال). */
    val correctNumber: Int,
    /** گام‌های راه حل، هر کدام یک جملهٔ کوتاه، بدون پیوند. */
    val steps: List<String>,
    /** یادداشت کم‌رنگ مثل «پاسخ تشریحی رسمی منتشر نشده است…» (یا null). */
    val note: String? = null,
    /** یک نکتهٔ کوتاه (یا null)، بدون تکرار کلید. */
    val tip: String?,
    /** خط منبع کوتاه، مثل «منبع: کنکور سراسری انسانی دی ۱۴۰۱، دفترچهٔ ۱، سؤال ۱» (یا null). */
    val source: String?,
    /** پیوندهای اصلی منبع (برای دکمهٔ اختیاری «دفترچه»؛ هرگز به‌صورت متن نشان داده نمی‌شوند). */
    val sourceUrls: List<String>
)

object SourceText {
    private val URL = Regex("""(?:https?://|www\.)[^\s«»"'،؛()\[\]<>{}]+""", RegexOption.IGNORE_CASE)
    private val BARE_DOMAIN = Regex(
        """(?<![\p{L}\p{N}@/.])(?:[a-z0-9-]+\.)+(?:com|ir|org|net|edu|info)(?:/[^\s«»"'،؛()\[\]<>{}]*)?(?![\p{L}\p{N}])""",
        RegexOption.IGNORE_CASE
    )
    private val DANGLING_DASH = Regex("""[ \t\u00A0]*[—–][ \t\u00A0]*(?=[)\]،؛.:]|$)""", RegexOption.MULTILINE)
    private val LEADING_DASH = Regex("""^[ \t\u00A0]*[—–][ \t\u00A0]*""", RegexOption.MULTILINE)
    private val DASH_BEFORE_COMMA = Regex("""[ \t]*[—–][ \t]*،""")
    private val EMPTY_PARENS = Regex("""\([ \t\u00A0]*[—–:،]?[ \t\u00A0]*\)""")
    private val LABEL_ONLY_PARENS = Regex("""\([^()\n]{1,40}:[ \t\u00A0]*\)""")
    private val DANGLING_AND = Regex("""(?:^|(?<=[\s:]))و[ \t]*(?=[)\]،؛.]|$)""", RegexOption.MULTILINE)
    private val SPACE_BEFORE_PUNCT = Regex("""[ \t\u00A0]+([)\]،؛.:])""")
    private val SPACE_AFTER_OPEN = Regex("""([(\[])[ \t\u00A0]+""")
    private val DOUBLE_COMMA = Regex("""،[ \t]*،""")
    private val COLON_THEN_COMMA = Regex(""":[ \t]*،""")
    private val MULTI_SPACE = Regex("""[ \t\u00A0]{2,}""")
    private val COMMA_BEFORE_CLOSE = Regex("""،[ \t]*(?=[)\].])""")

    fun containsUrl(s: String): Boolean =
        s.contains("http", ignoreCase = true) || URL.containsMatchIn(s) || BARE_DOMAIN.containsMatchIn(s)

    /** پیوندهای کامل داخل متن (برای نگه‌داشتن در داده/دکمه). */
    fun urls(s: String): List<String> = URL.findAll(s).map { it.value.trimEnd('.', ',', '،') }.toList()

    /** تعداد پیوندهایی که [strip] برمی‌دارد (برای گزارش و آزمون). */
    fun countUrls(s: String): Int = URL.findAll(s).count() + BARE_DOMAIN.findAll(URL.replace(s, " ")).count()

    /**
     * پیوند خام و تکه‌های آویزانش («— (url).»، «— url، سؤال ۱»، پرانتز خالی) را از متن نمایشی برمی‌دارد.
     * متن بدون پیوند دست‌نخورده برمی‌گردد.
     */
    fun strip(s: String): String {
        if (s.isEmpty() || !containsUrl(s)) return s
        var out = URL.replace(s, "")
        out = BARE_DOMAIN.replace(out, "")
        out = out.replace(Regex("(?i)https?:/*"), "")
        repeat(2) {
            out = DASH_BEFORE_COMMA.replace(out, "،")
            out = DANGLING_DASH.replace(out, "")
            out = LEADING_DASH.replace(out, "")
            out = LABEL_ONLY_PARENS.replace(out, "")
            out = EMPTY_PARENS.replace(out, "")
            out = DANGLING_AND.replace(out, "")
            out = Regex("""(?<=[(:،])[ \t]*[—–][ \t]*""").replace(out, " ")
            out = SPACE_BEFORE_PUNCT.replace(out, "$1")
            out = SPACE_AFTER_OPEN.replace(out, "$1")
            out = DOUBLE_COMMA.replace(out, "،")
            out = COLON_THEN_COMMA.replace(out, ":")
            out = COMMA_BEFORE_CLOSE.replace(out, "")
            out = MULTI_SPACE.replace(out, " ")
        }
        return out.lines().joinToString("\n") { it.trimEnd() }.replace(Regex("\\.{2,}$"), ".").trim()
    }
}

object AnswerSheetParser {
    private const val DIGITS = "۰۱۲۳۴۵۶۷۸۹"
    private val ANSWER_PREFIX = Regex("""^\s*(?:پاسخ|جواب)(?:\s*درست)?\s*:\s*گزینه(?:ٔ|ی|‌ی)?\s*([0-9۰-۹])\s*""")

    /** «پاسخ: گزینهٔ N (یادداشت کلید).» در ابتدای خط → (یادداشت، باقی خط) یا null. */
    private fun splitAnswerPrefix(line: String): Pair<String, String>? {
        val m = ANSWER_PREFIX.find(line) ?: return null
        var k = m.range.last + 1
        var note = ""
        if (k < line.length && line[k] == '(') {
            var depth = 0
            var end = -1
            for (j in k until line.length) {
                if (line[j] == '(') depth++ else if (line[j] == ')') { depth--; if (depth == 0) { end = j; break } }
            }
            if (end < 0) return null
            note = line.substring(k + 1, end)
            k = end + 1
        }
        while (k < line.length && (line[k] == '.' || line[k] == ' ' || line[k] == '،')) k++
        return note to line.substring(k)
    }
    private val SOURCE_LINE = Regex("""^\s*(?:منبع|مأخذ|ماخذ)\s*:\s*(.*)$""")
    private val TIP_LINE = Regex("""^\s*(?:نکته|نکتهٔ\s*\S+|نکته‌ی\s*\S+)\s*:\s*(.*)$""")
    private val REDUNDANT_KEY = Regex("""^\s*(?:کلید(?:\s*\S+){0,3}|پاسخ(?:\s*درست)?)\s*:\s*گزینه(?:ٔ|ی|‌ی)?\s*([0-9۰-۹])\s*[.]?\s*$""")
    private val ENUMERATED = Regex("""^\s*(?:[0-9۰-۹]{1,2}\s*[.)\-ـ]|[الفبجده]{1,2}\s*[)ـ]|گام\s|•|-\s)""")

    private fun digitValue(c: Char): Int = if (c in '0'..'9') c - '0' else DIGITS.indexOf(c)

    fun fa(n: Int): String = n.toString().map { c -> if (c in '0'..'9') DIGITS[c - '0'] else c }.joinToString("")

    fun parse(solution: String, shortcut: String, correctOptionIndex: Int): AnswerSheetContent {
        val urls = (SourceText.urls(solution) + SourceText.urls(shortcut)).distinct()
        var keyNote: String? = null
        var source: String? = null
        val tips = ArrayList<String>()
        val body = ArrayList<String>()
        var note: String? = null
        for (raw in solution.replace("\r", "").split('\n')) {
            val line = raw.trim()
            if (line.isEmpty()) continue
            val a = splitAnswerPrefix(line)
            if (a != null) {
                val kn = SourceText.strip(a.first).trim().trim('،', '.', ' ')
                if (kn.isNotEmpty()) keyNote = kn
                val rest = SourceText.strip(a.second).trim()
                if (rest.isNotEmpty()) body.add(rest)
                continue
            }
            val s = SOURCE_LINE.find(line)
            if (s != null) {
                val cleaned = SourceText.strip(s.groupValues[1]).trim().trimEnd('.', '،')
                if (cleaned.isNotEmpty()) source = if (source == null) cleaned else "$source؛ $cleaned"
                continue
            }
            val tp = TIP_LINE.find(line)
            if (tp != null && body.isNotEmpty()) {
                SourceText.strip(tp.groupValues[1]).takeIf { it.isNotBlank() }?.let { tips.add(it) }
                continue
            }
            val cleaned = SourceText.strip(line)
            if (cleaned.contains("پاسخ تشریحی رسمی منتشر نشده")) { note = cleaned; continue }
            if (cleaned.isNotBlank()) body.add(cleaned)
        }
        val steps = toSteps(body)
        val sc = SourceText.strip(shortcut.trim())
        val redundant = sc.isBlank() || REDUNDANT_KEY.find(sc)?.let { true } == true ||
            steps.any { it.trim() == sc.trim() }
        if (!redundant) tips.add(0, sc)
        val tip = tips.distinct().joinToString("\n").ifBlank { null }
        val keyLabel = keyNote?.takeIf { it.contains("کلید") }
        val src = when {
            source != null && keyLabel != null && !source.contains("کلید") -> "منبع: $source · $keyLabel"
            source != null -> "منبع: $source"
            keyLabel != null -> "منبع: $keyLabel"
            else -> null
        }
        return AnswerSheetContent(
            correctNumber = correctOptionIndex + 1,
            steps = steps,
            note = note,
            tip = tip,
            source = src,
            sourceUrls = urls
        )
    }

    /** خطوط متن توضیح → گام‌های کوتاه. خطوط شماره‌دار همان‌طور می‌مانند؛ پاراگراف بلند جمله‌به‌جمله شکسته می‌شود. */
    fun toSteps(lines: List<String>): List<String> {
        val out = ArrayList<String>()
        for (line in lines) {
            if (ENUMERATED.containsMatchIn(line)) {
                out.add(stripEnumeration(line)); continue
            }
            for (sentence in splitSentences(line)) {
                if (sentence.length > 150) out.addAll(splitAt(sentence, '؛')) else out.add(sentence)
            }
        }
        // تکه‌های خیلی کوتاه به گام قبلی می‌چسبند
        val merged = ArrayList<String>()
        for (s in out.map { it.trim() }.filter { it.isNotEmpty() }) {
            if (merged.isNotEmpty() && (s.length < 18 || s.first() in "←⟵→")) {
                merged[merged.lastIndex] = merged.last().trimEnd() + " " + s
            } else merged.add(s)
        }
        return merged
    }

    private val ENUM_PREFIX = Regex("""^\s*(?:[0-9۰-۹]{1,2}\s*[.)\-ـ]\s*|•\s*|-\s+)""")
    private fun stripEnumeration(line: String): String = ENUM_PREFIX.replace(line, "").trim()

    private const val OPENERS = "(«[{"
    private const val CLOSERS = ")»]}"

    fun splitSentences(s: String): List<String> {
        val out = ArrayList<String>()
        val sb = StringBuilder()
        var depth = 0
        var i = 0
        while (i < s.length) {
            val c = s[i]
            sb.append(c)
            if (c in OPENERS) depth++
            else if (c in CLOSERS && depth > 0) depth--
            else if (depth == 0 && (c == '.' || c == '؟' || c == '?' || c == '!')) {
                val next = if (i + 1 < s.length) s[i + 1] else ' '
                val isEnd = next == ' ' || next == '\n' || i + 1 == s.length
                // «هـ.ق.»، «ق.م.» و عددهای اعشاری نمی‌شکنند
                val abbrev = c == '.' && i >= 2 && (s[i - 2] == '.' || (i >= 3 && s[i - 3] == '.'))
                val decimal = c == '.' && i > 0 && digitValue(s[i - 1]) >= 0 && digitValue(next) >= 0
                if (isEnd && !abbrev && !decimal) {
                    out.add(sb.toString().trim()); sb.clear()
                }
            }
            i++
        }
        if (sb.isNotBlank()) out.add(sb.toString().trim())
        return out.filter { it.isNotEmpty() }
    }

    private fun splitAt(s: String, sep: Char): List<String> {
        val out = ArrayList<String>()
        val sb = StringBuilder()
        var depth = 0
        for (c in s) {
            if (c in OPENERS) depth++ else if (c in CLOSERS && depth > 0) depth--
            if (c == sep && depth == 0) {
                out.add(sb.toString().trim()); sb.clear()
            } else sb.append(c)
        }
        if (sb.isNotBlank()) out.add(sb.toString().trim())
        return out.filter { it.isNotEmpty() }
    }
}

/**
 * متن نمایشی صورت سؤال: پیوند خام حذف، و برای سؤالی که شکل واقعی دارد پرانتز «(توصیف شکل …)» برداشته می‌شود
 * (همان توصیف، contentDescription شکل می‌شود؛ متن اصلی در داده می‌ماند).
 */
object QuestionDisplayText {
    private val FIGURE_PAREN_START = listOf("(توصیف شکل", "(شکل:", "(شکل :", "(در نمودار ون", "(نمودار ون")

    data class Split(val text: String, val figureDescription: String?)

    /** پرانتز توصیف شکل را (اگر هست) جدا می‌کند. */
    fun splitFigureDescription(text: String): Split {
        val start = FIGURE_PAREN_START.map { text.indexOf(it) }.filter { it >= 0 }.minOrNull() ?: return Split(text, null)
        var depth = 0
        var end = -1
        for (k in start until text.length) {
            if (text[k] == '(') depth++ else if (text[k] == ')') { depth--; if (depth == 0) { end = k; break } }
        }
        if (end < 0) return Split(text, null)
        val desc = text.substring(start + 1, end).substringAfter(':', text.substring(start + 1, end)).trim()
        val rest = (text.substring(0, start).trimEnd() + text.substring(end + 1)).trim()
        return Split(rest, desc)
    }

    fun forQuestion(questionId: String, text: String): Split {
        val clean = SourceText.strip(text)
        return if (VennFigures1406.forQuestion(questionId) != null) splitFigureDescription(clean) else Split(clean, null)
    }
}
