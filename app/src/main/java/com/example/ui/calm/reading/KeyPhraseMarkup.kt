package com.example.ui.calm.reading

/*
 * ─────────────────────────────────────────────────────────────────────────────
 *  نشانه‌گذاری عبارت‌های کلیدی متن درس (منطق خالص، قابل آزمون روی JVM)
 * ─────────────────────────────────────────────────────────────────────────────
 *  درخواست کاربر ۱۴۰۵/۰۹/۱۳: هایلایت کم‌تر ولی دقیق‌تر، با معنای رنگی ثابت.
 *   • نشانه‌های محتوا (**…**، ==…==، __…__) یکسان خوانده و از متن نمایشی برداشته می‌شوند؛ خود محتوا دست نمی‌خورد.
 *   • انواع: تعریف (عنوان پیش از «:»)، اصطلاح («…»)، عدد/تاریخ، دام، قاعده، تأکید نویسنده.
 *   • هیچ دو نشانه‌ای روی هم نمی‌افتند (بدون هایلایت داخل هایلایت).
 *   • هیچ نشانه‌ای بیش از ۴۵٪ سطر را نمی‌پوشاند (بدون هایلایت کل جمله؛ بلندترها فقط پررنگ می‌شوند).
 *   • تعداد نشانه‌ها در هر بند محدود است (۱ + طول/۷۰، حداکثر ۴)؛ اولویت: تأکید > تعریف/دام > قاعده > اصطلاح > عدد.
 */

enum class MarkKind(val priority: Int, val underline: Boolean, val label: String) {
    EMPHASIS(6, true, "تأکید"),
    DEFINITION(5, true, "تعریف"),
    TRAP(5, true, "دام"),
    RULE(4, true, "قاعده"),
    TERM(3, false, "اصطلاح"),
    NUMBER_DATE(2, false, "عدد و تاریخ"),
    /** فقط پررنگ (برای تأکیدهای خیلی بلند نویسنده)؛ نه زمینه، نه زیرخط. */
    BOLD_ONLY(1, false, "پررنگ")
}

data class MarkSpan(val start: Int, val end: Int, val kind: MarkKind) {
    val length: Int get() = end - start
    fun overlaps(o: MarkSpan): Boolean = start < o.end && o.start < end
}

data class MarkedLine(val text: String, val spans: List<MarkSpan>)

object KeyPhraseMarkup {
    const val MAX_SPAN_FRACTION = 0.45f
    private const val MIN_LONG_SPAN = 14
    private val MARKERS = listOf("**", "==", "__")

    private val TRAP_WORDS = listOf("دام", "تله", "حواست", "هشدار", "اشتباه رایج", "مراقب")
    private val RULE_WORDS = listOf("قاعده", "فرمول", "حکم", "قانون")
    private val DATE_WORDS = listOf("هجری", "شمسی", "قمری", "میلادی", "ق.م", "ه.ش", "ه.ق", "ق‌م")
    private val NUMBER = Regex("[0-9۰-۹]+(?:[/\\-.٫٬][0-9۰-۹]+)*")
    // نشانه‌های آغاز سطر؛ ایموجی‌ها (📌 🔑 💡) دو واحد UTF-16 هستند و در Char جا نمی‌شوند، پس با code point مقایسه می‌شود.
    private val LEAD_TRIM: Set<Int> = buildSet {
        val chars = " •-–*▪◂\u200F\u200E\u200C⚠❗📌⭐🔑💡\uFE0F"
        var i = 0
        while (i < chars.length) {
            val cp = Character.codePointAt(chars, i)
            add(cp)
            i += Character.charCount(cp)
        }
    }

    /** طول (به واحد UTF-16) نشانهٔ آغازین در [i]، یا ۰ اگر نشانه نیست. */
    private fun leadTrimLen(t: String, i: Int): Int {
        val cp = Character.codePointAt(t, i)
        return if (cp in LEAD_TRIM) Character.charCount(cp) else 0
    }

    /**
     * برچسب‌های فراداده (نه اصطلاح): «پایه»، «تألیفی»، «تمرینی»… — نه نشانه می‌گیرند نه تراشهٔ اصطلاح می‌شوند.
     * مثلاً «پایه – تألیفی» در آغاز معرفی درس فقط برچسب منبع است.
     */
    val NON_TERM_TAGS: Set<String> = setOf(
        "پایه", "تألیفی", "تالیفی", "تمرینی", "پایه از صفر", "تکمیلی", "نمونه", "کتاب درسی", "کتاب", "پاسخ نمونه", "مرور", "خلاصه"
    )

    /** آیا [raw] فقط از برچسب‌های فراداده و خط تیره/ویرگول ساخته شده است؟ */
    fun isMetaLabel(raw: String): Boolean {
        val t = raw.trim().trim('«', '»', '"', '(', ')', '[', ']', ' ')
        if (t.isEmpty()) return false
        val parts = t.split('–', '-', '—', '،', ',', '|', '·', '/').map { it.trim().trim('«', '»') }.filter { it.isNotEmpty() }
        return parts.isNotEmpty() && parts.all { it in NON_TERM_TAGS }
    }

    fun maxSpansFor(length: Int): Int = (1 + length / 70).coerceIn(1, 4)

    /** خط خام (با نشانه‌های احتمالی) ← متن نمایشی + بازه‌های نشانه‌گذاری بی‌هم‌پوشانی. */
    fun parse(raw: String): MarkedLine {
        val explicit = ArrayList<MarkSpan>()
        val clean = strip(raw, explicit)
        val candidates = ArrayList<MarkSpan>(explicit)
        leadIn(clean)?.let { candidates.add(it) }
        candidates.addAll(guillemetTerms(clean))
        candidates.addAll(numbersAndDates(clean))
        return MarkedLine(clean, resolve(clean, candidates))
    }

    /** برداشتن نشانه‌های جفتی؛ بازه‌های تأکید در متن تمیز ثبت می‌شوند (تودرتوها هم، که بعداً حذف می‌شوند). */
    private fun strip(text: String, out: MutableList<MarkSpan>): String {
        val sb = StringBuilder(text.length)
        var i = 0
        while (i < text.length) {
            val m = MARKERS.firstOrNull { text.startsWith(it, i) }
            if (m != null) {
                val close = text.indexOf(m, i + m.length)
                if (close > i + m.length) {
                    val inner = ArrayList<MarkSpan>()
                    val innerClean = strip(text.substring(i + m.length, close), inner)
                    val s = sb.length
                    sb.append(innerClean)
                    out.add(MarkSpan(s, sb.length, MarkKind.EMPHASIS))
                    inner.forEach { out.add(it.copy(start = it.start + s, end = it.end + s)) }
                    i = close + m.length
                    continue
                }
            }
            sb.append(text[i])
            i++
        }
        return sb.toString()
    }

    /** عنوان پیش از «:» در آغاز سطر: تعریف / دام / قاعده (فقط خود عنوان، نه کل سطر). */
    private fun leadIn(t: String): MarkSpan? {
        val colon = t.indexOfFirst { it == ':' || it == '：' }
        if (colon in 2..44) {
            var s = 0
            while (s < colon) { val n = leadTrimLen(t, s); if (n == 0) break; s += n }
            var e = colon
            while (e > s && t[e - 1] == ' ') e--
            val head = t.substring(s, e)
            val words = head.split(' ').count { it.isNotBlank() }
            if (e - s >= 2 && words in 1..6 && head.any { it in '\u0600'..'\u06FF' } && !head.contains("http") && !isMetaLabel(head)) {
                val kind = when {
                    TRAP_WORDS.any { head.contains(it) } -> MarkKind.TRAP
                    RULE_WORDS.any { head.contains(it) } -> MarkKind.RULE
                    else -> MarkKind.DEFINITION
                }
                return MarkSpan(s, e, kind)
            }
        }
        // «دام …» / «⚠ هشدار …» بدون دونقطه: فقط همان واژهٔ آغازین
        var s = 0
        while (s < t.length) { val n = leadTrimLen(t, s); if (n == 0) break; s += n }
        val w = TRAP_WORDS.firstOrNull { t.startsWith(it, s) } ?: return null
        return MarkSpan(s, s + w.length, MarkKind.TRAP)
    }

    /** اصطلاح داخل «…» (فقط درونِ گیومه، ۲ تا ۴۰ نویسه). */
    private fun guillemetTerms(t: String): List<MarkSpan> {
        val out = ArrayList<MarkSpan>()
        var i = 0
        while (i < t.length) {
            val o = t.indexOf('«', i)
            if (o < 0) break
            val c = t.indexOf('»', o + 1)
            if (c < 0) break
            if (c - o - 1 in 2..40 && !isMetaLabel(t.substring(o + 1, c))) out.add(MarkSpan(o + 1, c, MarkKind.TERM))
            i = c + 1
        }
        return out
    }

    /** عدد/تاریخ مهم: سال‌ها و عددهای ≥ ۳ رقم، تاریخ با «/»، یا عددی که پیش/پس از آن واژهٔ تاریخ است. */
    private fun numbersAndDates(t: String): List<MarkSpan> = NUMBER.findAll(t).mapNotNull { m ->
        // a number inside a formula (LTR isolate LRI…PDI) is part of the formula: highlighting it drew one digit
        // group of the formula bold on a coloured background, so the formula no longer looked like one piece
        if (insideIsolate(t, m.range.first)) return@mapNotNull null
        val digits = m.value.count { it.isDigit() }
        var end = m.range.last + 1
        val after = t.substring(end).trimStart()
        val dateWord = DATE_WORDS.firstOrNull { after.startsWith(it) }
        if (dateWord != null) end = t.indexOf(dateWord, end) + dateWord.length
        val before = t.substring(0, m.range.first).trimEnd()
        val yearCue = before.endsWith("سال") || before.endsWith("قرن") || before.endsWith("دهه")
        val listIndex = m.range.first <= 2 && (after.startsWith(")") || after.startsWith(".") || after.startsWith("-"))
        if (listIndex) return@mapNotNull null
        if (digits >= 3 || m.value.contains('/') || dateWord != null || yearCue) MarkSpan(m.range.first, end, MarkKind.NUMBER_DATE) else null
    }.toList()

    private fun insideIsolate(t: String, at: Int): Boolean {
        var depth = 0
        for (k in 0 until at) when (t[k]) {
            '\u2066', '\u2067', '\u2068' -> depth++
            '\u2069' -> if (depth > 0) depth--
        }
        return depth > 0
    }

    /** بدون هم‌پوشانی، بدون هایلایت کل جمله، با سقف تعداد. */
    fun resolve(text: String, candidates: List<MarkSpan>): List<MarkSpan> {
        val len = text.length
        if (len == 0) return emptyList()
        val maxLen = maxOf(MIN_LONG_SPAN, (len * MAX_SPAN_FRACTION).toInt())
        val normalized = candidates
            .map { MarkSpan(it.start.coerceIn(0, len), it.end.coerceIn(0, len), it.kind) }
            .filter { it.length > 0 && text.substring(it.start, it.end).isNotBlank() }
            .map { if (it.length > maxLen && it.kind != MarkKind.BOLD_ONLY) it.copy(kind = MarkKind.BOLD_ONLY) else it }
        val accepted = ArrayList<MarkSpan>()
        for (c in normalized.sortedWith(compareByDescending<MarkSpan> { it.kind.priority }.thenBy { it.start })) {
            if (accepted.none { it.overlaps(c) }) accepted.add(c)
        }
        val visual = accepted.filter { it.kind != MarkKind.BOLD_ONLY }
            .sortedWith(compareByDescending<MarkSpan> { it.kind.priority }.thenBy { it.start })
            .take(maxSpansFor(len))
        return (visual + accepted.filter { it.kind == MarkKind.BOLD_ONLY }).sortedBy { it.start }
    }
}

/** یک تکهٔ زیرخط روی یک سطر (بازهٔ نویسه‌ای). */
data class UnderlineSegment(val line: Int, val start: Int, val end: Int, val kind: MarkKind)

object UnderlineSegments {
    /**
     * شکستن بازه‌های زیرخط‌دار بین سطرهای چیده‌شده.
     * @param lineStarts آغاز هر سطر؛ عنصر آخر = طول متن (پس size = تعداد سطر + ۱)
     */
    fun split(spans: List<MarkSpan>, lineStarts: IntArray): List<UnderlineSegment> {
        val out = ArrayList<UnderlineSegment>()
        val lines = lineStarts.size - 1
        for (sp in spans) {
            if (!sp.kind.underline) continue
            for (line in 0 until lines) {
                val s = maxOf(sp.start, lineStarts[line])
                val e = minOf(sp.end, lineStarts[line + 1])
                if (s < e) out.add(UnderlineSegment(line, s, e, sp.kind))
            }
        }
        return out
    }
}
