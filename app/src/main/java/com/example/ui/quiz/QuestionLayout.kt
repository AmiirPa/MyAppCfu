package com.example.ui.quiz

/**
 * v78.2 — «چیدمان دفترچهٔ کنکور» برای همهٔ سؤال‌های برنامه (فقط هنگام نمایش؛ دادهٔ سؤال‌ها دست نمی‌خورد).
 *
 * صورت سؤال را به بلوک‌های نمایشی می‌شکند، مثل دفترچهٔ سنجش:
 *   متن صورت سؤال → هر مورد برچسب‌دار («الف)»، «ب)»… یا «۱)»، «۲)»… یا I، II…) در سطر خودش →
 *   هر بیت (مصراع‌ها با « / » یا « // ») به شکل دو مصراع کنار هم.
 * الگوهای شناخته‌شده: «؛ الف: … ؛ ب: …»، «الف) … ب) …»، «الف ـ …»، «(۱) … (۲) …»، «1) …»، سطرهای «1. …»،
 * بیتِ داخل «…» در آخر یا وسط جمله، بیت خام (کل بخش فقط مصراع است)، و فهرست «… ؟ الف / ب / ج».
 * محافظه‌کار: اگر مطمئن نباشد (ترتیب برچسب‌ها به‌هم‌ریخته، «/» در کسر و تاریخ و فرمول، «الف» داخل واژه، LaTeX)
 * همان پاراگراف قبلی برمی‌گردد (structured = false). Pure Kotlin، بدون Compose، تست‌پذیر روی JVM.
 */
object QuestionLayout {

    sealed interface Block

    /** متن عادی (ممکن است فرمول LaTeX یا عربی حرکت‌دار داشته باشد؛ دست‌نخورده به موتور متن داده می‌شود). */
    data class Text(val text: String) : Block

    /** بیت/ابیات: مصراع‌ها به ترتیب (زوج‌ها = بیت‌ها؛ تعداد فرد = سطرهای شعر نو، زیر هم). */
    data class Verse(val hemistichs: List<String>) : Block

    /** پرانتز کوتاه پس از بیت، مثل «(مجاز، ایهام)». */
    data class Note(val text: String) : Block

    /** یک مورد برچسب‌دار؛ [label] همیشه به شکل دفترچه: «الف)»، «۱)»، «II)» یا «•» برای فهرست بی‌برچسب. */
    data class Item(val label: String, val body: List<Block>) : Block

    data class Parsed(val blocks: List<Block>, val structured: Boolean) {
        val hasVerse: Boolean get() = blocks.any { it is Verse || (it is Item && it.body.any { b -> b is Verse }) }
        val itemCount: Int get() = blocks.count { it is Item }
    }

    // ───────────────────────── cache ─────────────────────────

    private const val CACHE_MAX = 600
    private val cache = object : LinkedHashMap<String, Parsed>(256, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Parsed>?): Boolean = size > CACHE_MAX
    }

    /** [parse] با کش (فهرست‌های Lazy هر ردیف را بارها می‌سازند). */
    fun parseCached(text: String): Parsed {
        synchronized(cache) { cache[text]?.let { return it } }
        val p = parse(text)
        synchronized(cache) { cache[text] = p }
        return p
    }

    fun parse(text: String): Parsed {
        val s = text.replace("\r\n", "\n").trim()
        if (s.isEmpty()) return Parsed(listOf(Text(text)), false)
        return runCatching { parseInner(s) }.getOrElse { Parsed(listOf(Text(s)), false) }
    }

    private fun parseInner(s: String): Parsed {
        val run = findItems(s)
        if (run != null) {
            val blocks = mutableListOf<Block>()
            blocks += bodyBlocks(s.substring(0, run.first().start))
            run.forEachIndexed { k, m ->
                val end = if (k + 1 < run.size) run[k + 1].start else s.length
                val body = s.substring(m.end, end).trim().trimEnd('؛', ';').trim()
                blocks += Item(m.display, bodyBlocks(body))
            }
            return Parsed(blocks, true)
        }
        val blocks = bodyBlocks(s)
        val structured = blocks.any { it is Verse || it is Item }
        return if (structured) Parsed(blocks, true) else Parsed(listOf(Text(s)), false)
    }

    // ───────────────────────── labelled items ─────────────────────────

    private class LabelMatch(val start: Int, val end: Int, val index: Int, val marker: String, val display: String)

    private const val FA_DIGITS = "۰۱۲۳۴۵۶۷۸۹"
    private val ABJAD = listOf("الف", "ب", "ج", "د", "هـ", "و")
    private val ALPHA = listOf("الف", "ب", "پ", "ت", "ث", "ج")
    private val ROMAN = listOf("I", "II", "III", "IV", "V", "VI")

    /** قبل از برچسب: ابتدای متن یا فاصله/نشانه (نه حرف، پس «الف» داخل واژه برچسب نیست). */
    private const val BEFORE = "(?<![^\\s؛;.،:؟?)»])"
    private val FA_LABEL = Regex("$BEFORE([(\\[]?)(الف|ب|پ|ت|ث|ج|د|هـ|ه|و)\\s?([:)\\-–ـ.])(?=\\s)")
    private val NUM_LABEL = Regex("$BEFORE(\\(?)([۱-۹1-9])(\\))(?=\\s)")
    private val ROMAN_LABEL = Regex("$BEFORE(\\(?)(VI|IV|V|I{1,3})\\s?([:).\\-])(?=\\s)")
    private val NUM_DOT_LINE = Regex("(?m)^\\s*([۱-۹1-9])(\\.)(?=\\s)")

    private fun digit(c: String): Int = FA_DIGITS.indexOf(c[0]).takeIf { it >= 0 } ?: (c[0] - '0')

    private fun findItems(s: String): List<LabelMatch>? {
        val math = mathSpans(s)
        fun ok(r: MatchResult) = math.none { r.range.first in it }
        // «الف:» فقط پس از ابتدای سطر یا نشانهٔ پایان (؛ . ؟ :)؛ «… نیاید الف: …» (متن به‌هم‌ریختهٔ دوستونی) برچسب نیست
        fun colonOk(r: MatchResult) = when {
            r.groupValues[1].isNotEmpty() -> precededByBreak(s, r.range.first, strong = true) // «(الف)» فقط پس از ؛ . ؟ : یا سطر نو
            r.groupValues[3] == ":" -> precededByBreak(s, r.range.first, comma = true) // «الف: دماوند، ب: سهند»
            else -> true
        }
        val fa = FA_LABEL.findAll(s).filter(::ok).filter(::colonOk).toList()
        // ابجدی (الف ب ج د) یا الفبایی (الف ب پ ت): رشتهٔ بلندتر برنده است
        listOf(ABJAD, ALPHA).mapNotNull { alphabet ->
            val ms = fa.map { r ->
                val raw = r.groupValues[2]
                val lbl = if (raw == "ه") "هـ" else raw
                LabelMatch(r.range.first, r.range.last + 1, alphabet.indexOf(lbl), r.groupValues[3], "$lbl)")
            }
            pickSequence(ms, s)
        }.maxByOrNull { it.size }?.let { return it }
        // «۱)» بی‌پرانتز فقط پس از ابتدای سطر / نشانهٔ پایان / «و» ( «(2x − 1) بر (x + 2)» برچسب نیست)؛ «(۱)» همه‌جا
        fun numOk(r: MatchResult) = r.groupValues[1].isNotEmpty() || precededByBreak(s, r.range.first) || precededByWord(s, r.range.first, "و")
        val nums = NUM_LABEL.findAll(s).filter(::ok).filter(::numOk).map { r ->
            val d = digit(r.groupValues[2])
            LabelMatch(r.range.first, r.range.last + 1, d - 1, r.groupValues[1] + r.groupValues[3], "${FA_DIGITS[d]})")
        }.toList()
        pickSequence(nums, s, minBody = 2)?.let { return it }
        val romans = ROMAN_LABEL.findAll(s).filter(::ok).map { r ->
            LabelMatch(r.range.first, r.range.last + 1, ROMAN.indexOf(r.groupValues[2]), r.groupValues[3], "${r.groupValues[2]})")
        }.toList()
        pickSequence(romans, s)?.let { return it }
        val dots = NUM_DOT_LINE.findAll(s).filter(::ok).map { r ->
            val g = r.groups[1]!!
            val d = digit(r.groupValues[1])
            LabelMatch(g.range.first, r.range.last + 1, d - 1, ".", "${FA_DIGITS[d]})")
        }.toList()
        return pickSequence(dots, s, minBody = 2)
    }

    private fun precededByBreak(s: String, start: Int, strong: Boolean = false, comma: Boolean = false): Boolean {
        var i = start - 1
        while (i >= 0 && (s[i] == ' ' || s[i] == '\t' || s[i] == '(' || s[i] == '[')) i--
        return i < 0 || s[i] == '\n' || s[i] in (if (strong) "؛;.؟?:!" else if (comma) "؛;.؟?:!»)،," else "؛;.؟?:!»)")
    }

    private fun precededByWord(s: String, start: Int, word: String): Boolean {
        val before = s.substring(0, start).trimEnd()
        return before.endsWith(" $word") || before == word
    }

    /** یک رشتهٔ برچسب پشت‌سرهم از اولی (۰، ۱، ۲ …) با نشانهٔ یکسان، حداقل دو مورد، هر مورد با متن. */
    private fun pickSequence(ms: List<LabelMatch>, s: String, minBody: Int = 2): List<LabelMatch>? {
        for ((i, m) in ms.withIndex()) {
            if (m.index != 0) continue
            val run = mutableListOf(m)
            var want = 1
            for (m2 in ms.subList(i + 1, ms.size)) {
                if (m2.index == want && m2.marker == m.marker && m2.start >= run.last().end) { run += m2; want++ }
            }
            if (run.size < 2) continue
            val bodiesOk = run.zipWithNext().all { (a, b) -> s.substring(a.end, b.start).trim(' ', '؛', ';', '.', '،', '\n').length >= minBody } &&
                s.substring(run.last().end).trim().length >= minBody
            if (bodiesOk) return run
        }
        return null
    }

    private val MATH_SPAN = Regex("""\\\(.*?\\\)|\\\[.*?\\]|\$\$.*?\$\$|\$[^$\n]+\$""", RegexOption.DOT_MATCHES_ALL)

    private fun mathSpans(s: String): List<IntRange> = if ('\\' !in s && '$' !in s) emptyList() else MATH_SPAN.findAll(s).map { it.range }.toList()

    // ───────────────────────── verses ─────────────────────────

    private val HEMI_SEP = Regex("\\s+/{1,2}\\s+")
    /** نشانهٔ «این بیت نیست»: عدد، عملگر ریاضی، LaTeX، واژهٔ لاتین. */
    private val NOT_VERSE = Regex("[=+×÷^\\\\<>{}0-9۰-۹%٪]|[A-Za-z]{2,}")

    private fun isArabicLetter(c: Char) = c in '\u0600'..'\u06FF' || c in '\u0750'..'\u077F' || c in '\uFB50'..'\uFDFF' || c in '\uFE70'..'\uFEFF'

    /** [strict] برای بیت بی‌گیومه: پرسش، دونقطه و نقطهٔ جمله یعنی نثر است. */
    fun isHemistich(h: String, strict: Boolean = false): Boolean {
        val t = h.trim()
        if (t.isEmpty() || NOT_VERSE.containsMatchIn(t)) return false
        if (t.any { it in "()[]" } || ".." in t || "…" in t) return false
        if (strict && t.any { it in "؟?:." }) return false
        val words = t.split(Regex("\\s+"))
        if (words.size !in 2..16) return false
        val chars = t.filter { !it.isWhitespace() && it != '\u200c' }
        if (chars.isEmpty()) return false
        return chars.count(::isArabicLetter) >= chars.length * 0.7
    }

    /** مصراع‌های یک متن تمام‌شعر (سطرها و « / »)؛ null اگر حتی یک تکه مصراع نباشد. */
    fun hemistichs(v: String, strict: Boolean = false): List<String>? {
        val out = mutableListOf<String>()
        val lines = v.split('\n').map { it.trim() }.filter { it.isNotEmpty() }
        for (ln in lines) {
            val parts = ln.split(HEMI_SEP).map { it.trim() }
            // هر سطر شعر دو مصراع با « / » دارد (سطر بی‌جداکننده = نثر شکسته یا جای خالی، نه بیت)
            if (parts.size < 2) return null
            out += parts
        }
        if (out.size < 2 || !out.all { isHemistich(it, strict) }) return null
        // بیت بی‌گیومه فقط زوج مصراع (شعر نوِ فرد فقط داخل «…»)
        if (strict && out.size % 2 != 0) return null
        return out
    }

    /** متن کاملاً بیت (بدون گیومه در وسط)؛ برای صورت سؤال و گزینه‌ها. */
    fun verseOf(body: String): List<String>? {
        var b = body.trim().trim(' ', '؛', ';', '،', '.')
        var quoted = false
        if (b.startsWith('«') && b.endsWith('»') && b.count { it == '«' } == 1) { b = b.substring(1, b.length - 1); quoted = true }
        if ('«' in b || '»' in b) return null
        return hemistichs(b, strict = !quoted)
    }

    private val TRAILING_NOTE = Regex("^(.*?)\\s*(\\([^()]{1,60}\\))$", RegexOption.DOT_MATCHES_ALL)
    private val QUOTE = Regex("«([^«»]+)»")

    private fun parseSegment(text: String): List<Block> {
        val t = text.trim()
        val core = t.trim(' ', '؛', ';', '،', '.')
        if (core.isEmpty()) return emptyList()
        // کل بخش بیت است (شاید با پرانتز کوتاه در آخر)
        verseOf(core)?.let { return listOf(Verse(it)) }
        TRAILING_NOTE.find(core)?.let { m ->
            verseOf(m.groupValues[1])?.let { return listOf(Verse(it), Note(m.groupValues[2])) }
        }
        // بیت(های) داخل گیومه در این بخش: متن قبل، هر بیت در سطر خود، متن بین/بعد (پیوند «و»/ویرگول تنها حذف نمی‌شود،
        // کنار متن بعدی می‌ماند)
        val quoted = QUOTE.findAll(t).filter { hemistichs(it.groupValues[1]) != null }.toList()
        if (quoted.isNotEmpty()) {
            val out = mutableListOf<Block>()
            var cursor = 0
            quoted.forEachIndexed { qi, m ->
                var between = t.substring(cursor, m.range.first).trim()
                if (qi > 0) between = between.trimStart('،', ',', ' ')
                if (between.startsWith(':') && out.lastOrNull() is Text) {
                    out[out.lastIndex] = Text((out.last() as Text).text + ":"); between = between.substring(1).trim()
                }
                // «و» / متن بین دو بیت حذف نمی‌شود (هیچ واژه‌ای از صورت سؤال گم نشود)
                if (between.isNotEmpty() && between != ":") out += Text(between)
                out += Verse(hemistichs(m.groupValues[1])!!)
                cursor = m.range.last + 1
            }
            var post = t.substring(cursor).trim()
            if (post.startsWith(':')) {
                // «در بیت «…»:» → «در بیت:» بالای بیت
                if (quoted.size == 1 && out.firstOrNull() is Text) out[0] = Text((out[0] as Text).text + ":")
                post = post.substring(1).trim()
            }
            post = post.trimStart('،', ',', ' ')
            if (post.trim(' ', '.', '؛', '،').isNotEmpty()) out += Text(post)
            return out
        }
        slashList(t)?.let { (head, parts) -> return listOf(Text(head)) + parts.map { Item("•", listOf(Text(it))) } }
        return listOf(Text(t))
    }

    /** «… ؟ مورد یک / مورد دو / مورد سه» → فهرست (حداقل سه مورد نثر کوتاه، بدون فرمول). */
    private fun slashList(t: String): Pair<String, List<String>>? {
        if ('«' in t || '\\' in t || '\n' in t) return null
        val raw = t.split(HEMI_SEP).map { it.trim() }
        if (raw.size < 3) return null
        // صورت سؤال تا اولین «؟» / «:» / پایان جمله در تکهٔ اول؛ باقی آن تکه، مورد اول است
        val first = raw[0]
        val cut = Regex("[؟?:]|\\.(?=\\s)").find(first)?.range?.first ?: return null
        val head = first.substring(0, cut + 1).trim()
        val parts = listOf(first.substring(cut + 1).trim()) + raw.drop(1)
        if (head.length < 4 || parts.any { it.length < 2 }) return null
        if (parts.any { p -> p.split(Regex("\\s+")).none { w -> w.length >= 2 && w.all(::isArabicLetter) } }) return null
        if (parts.any { p -> Regex("[=+×÷^<>]|[A-Za-z]{2,}").containsMatchIn(p) || p.none(::isArabicLetter) }) return null
        if (parts.sumOf { it.split(Regex("\\s+")).size }.toFloat() / parts.size < 2f) return null
        return head to parts
    }

    /** بخش‌های یک متن (ممکن است چندسطری باشد): سطرهای داخل یک گیومهٔ باز کنار هم می‌مانند. */
    private fun bodyBlocks(body: String): List<Block> {
        if (body.isBlank()) return emptyList()
        val segs = mutableListOf<String>()
        val cur = StringBuilder()
        for (ln in body.split('\n')) {
            if (cur.isNotEmpty()) cur.append('\n')
            cur.append(ln)
            val c = cur.toString()
            if (c.count { it == '«' } <= c.count { it == '»' }) { segs += c; cur.setLength(0) }
        }
        if (cur.isNotEmpty()) segs += cur.toString()
        val out = mutableListOf<Block>()
        // سطرهای نثر پشت‌سرهم دوباره یک Text می‌شوند تا شکست سطر داده و قلم خواندن حفظ شود
        val prose = StringBuilder()
        fun flush() { if (prose.isNotBlank()) out += Text(prose.toString().trim()); prose.setLength(0) }
        for (sg in segs) {
            if (sg.isBlank()) continue
            val b = parseSegment(sg)
            if (b.size == 1 && b[0] is Text) { if (prose.isNotEmpty()) prose.append('\n'); prose.append((b[0] as Text).text) }
            else { flush(); out += b }
        }
        flush()
        return out
    }

    // ───────────────────────── options ─────────────────────────

    enum class OptionArrangement { ROW, GRID2, STACKED }

    /**
     * چیدمان گزینه‌ها مثل دفترچه: همه کوتاه → یک سطر، متوسط → دو‌در‌دو، بلند → زیر هم.
     * [textWidths] پهنای تک‌سطری متن هر گزینه؛ [overhead] جای شماره، فاصله و حاشیهٔ هر خانه. null = حتماً زیر هم
     * (بیت، چندسطری، فرمول نمایشی).
     */
    fun arrange(textWidths: List<Float?>, available: Float, gap: Float, overhead: Float, compactOverhead: Float = overhead): OptionArrangement {
        val n = textWidths.size
        if (n < 2 || n > 5 || textWidths.any { it == null }) return OptionArrangement.STACKED
        val w = textWidths.maxOf { it!! }
        val cellRow = (available - gap * (n - 1)) / n
        if (n >= 2 && w + compactOverhead <= cellRow) return OptionArrangement.ROW
        val cell2 = (available - gap) / 2
        if (n >= 3 && w + overhead <= cell2) return OptionArrangement.GRID2
        return OptionArrangement.STACKED
    }

    /** متنی که برای اندازه‌گیری گزینه استفاده می‌شود؛ null یعنی «گزینهٔ بلند/ویژه، زیر هم بچین». */
    fun measurableOption(text: String): String? {
        val t = text.trim()
        if ('\n' in t || verseOf(t) != null) return null
        if ('\\' in t || '$' in t) {
            // فرمول: تقریب طول نمایش (فرمان‌های LaTeX حذف)؛ کسر/رادیکال عمودی → زیر هم امن‌تر نیست، ولی کوتاه است
            val approx = t.replace(Regex("\\\\[()\\[\\]]"), "").replace(Regex("\\\\[a-zA-Z]+"), "").replace(Regex("[{}$]"), "")
            return approx.trim().ifEmpty { null }
        }
        return t
    }
}
