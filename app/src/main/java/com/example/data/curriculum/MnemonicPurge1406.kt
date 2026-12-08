package com.example.data.curriculum

/**
 * پاک‌سازی نمایشیِ «کدهای حفظی» (درخواست کاربر ۱۴۰۵/۰۹/۱۶: «کدها خیلی خیلی بی‌معنی و الکی‌اند؛ این‌ها را خودم می‌دانستم»).
 *
 * قاعده: هیچ کدی حذف نمی‌شود؛ فقط از «نمایش» کنار می‌رود و متنش در فیلد قدیمی می‌ماند
 * ([ZeroStep.legacyMemoryTrick] برای گام‌ها و [ZeroLesson.legacyHiddenCodes] برای نکته‌ها و فرمول‌های طلایی).
 *
 * فقط کدی دیده می‌شود که مطلبِ واقعاً سخت را فشرده کند و جملهٔ فارسیِ معنادار باشد:
 *  • تاریخ/عدد (دست‌کم دو عدد که یکی سه‌رقمی یا بیشتر است)،
 *  • جفت‌های اشتباه‌شدنی و ترازوی تفکیک («الف = … | ب = …» یا دو اصطلاحِ هم‌شکل)،
 *  • استثناها («جز»، «مگر»، «استثنا»).
 * پنهان می‌شود: هر کد بدیهی یا تکرارِ خودِ قاعده، رشتهٔ حروف و سرواژه («کذاالل»، «صامب»، «پچژگ»، «ر-ا-ب»)،
 * تشبیه‌های بچگانه («فتحه مثل کلاه کج»، «تنوین = نون نامرئی»)، جفت‌های پرکنندهٔ «نشانه ← واقعیت»،
 * دستورهای کلیِ روش مطالعه («بخوان، پیدا کن، بنویس») و کدهای قالبیِ موتور.
 * اگر شک هست: پنهان.
 */
object MnemonicPurge1406 {

    enum class Reason { KEEP, BLANK, SHORT, LONG, TEMPLATE, LETTERS, SIMILE, IMPERATIVE, TEST, CHILDISH, NO_SIGNAL }

    private const val FA_DIGITS = "۰۱۲۳۴۵۶۷۸۹"
    private fun latinDigits(s: String): String =
        buildString(s.length) { for (c in s) { val i = FA_DIGITS.indexOf(c); append(if (i >= 0) ('0' + i) else c) } }

    private fun isLetter(c: Char): Boolean = c in '\u0621'..'\u064A' || c in '\u0671'..'\u06D3'
    private fun letters(s: String): String = s.filter { isLetter(it) }

    private val templateMarkers = listOf(
        "شکار کلیدواژه", "هر اصطلاح بار اول", "یک واژهٔ نامفهوم", "به خاطر بسپار", "فرمول ۲۰", "روش ۲۰",
        MnemonicQuality1406.CUE_PREFIX.trim(), "نشانه ← واقعیت", MnemonicQuality1406.ORDER_PREFIX, "خلاصه ۱ خطی",
        "یادت بیاید", "یادت بماند",
        // زنجیره‌ها و «قفل»های قالبیِ موتور (۱۴۰۵/۰۹/۱۷): فقط واژه‌های خود گام را پشت هم می‌چینند، چیزی رمز نمی‌کنند
        "زنجیرهٔ قفلی", "قفل معلمی", "قفل پیام"
    )

    private val imperative = Regex(
        "(?:^|[\\s،؛:])(?:ب?خوان|بنویس|پیدا کن|بشمار|بپرس|بکش|بگو|حفظ کن|مرور کن|دقت کن|یادت باشد|دعا کن|بسنج|انتخاب کن|" +
            "تقسیم کن|ضرب کن|اضافه کن|شروع کن|نگاه کن|چک کن|بپوشان|تمرین کن|تکرار کن|ببین|بزن|بشناس|بنشان|بردار|بگیر)(?=$|[\\s،؛.!:])"
    )

    /** تشبیه‌های بچگانه برای «کد». */
    private val simile = Regex("(?:^|\\s)(?:مثل|مثلِ|مانند|مانندِ|شبیه|شبیهِ|انگار|همچون|همانند|نامرئی|عینِ|به‌سانِ)(?=\\s|$|[،؛])")

    /** برای نکته‌ها/فرمول‌ها «مانند» معمولاً یعنی «برای نمونه»؛ پس فقط تشبیهِ آشکار. */
    private val simileStrict = Regex("(?:^|\\s)(?:مثل|مثلِ|انگار|نامرئی|شبیهِ)(?=\\s|$|[،؛])")

    private val testWords = listOf("تست", "گزینه", "کلیدواژه", "نمرهٔ کامل", "نمره کامل", "امتحان", "کنکور", "برگهٔ")

    private val letterWords = Regex("سرواژه|سرحرف|حروف اول|سه سین|سه «ر»|حرف اول")
    private val singleLetterChain = Regex(
        "(?:^|[\\s«(])[\\u0621-\\u06D3][\\u064B-\\u0652]?\\s*[-/]\\s*[\\u0621-\\u06D3][\\u064B-\\u0652]?(?:\\s*[-/]\\s*[\\u0621-\\u06D3])"
    )
    private val letterThenNumber = Regex("(?:^|[«\\s،(])[\\u0621-\\u06D3]\\s+[\\d۰-۹]")
    private val quoted = Regex("«([^»]{1,30})»")
    private val codeHeadAfter = Regex("^\\s*[—:=(\\-]")

    /** رشتهٔ حروف / سرواژه: «کذاالل»، «صامب» — …، «پـ تـ ضـ ج»، «ر-ا-ب»، «د ۴۳۱، ب ۴۴۷». */
    fun isLetterString(t: String): Boolean {
        if ('ـ' in t) return true
        if (letterThenNumber.containsMatchIn(t)) return true
        if (letterWords.containsMatchIn(t)) return true
        if (singleLetterChain.containsMatchIn(t)) return true
        for (m in quoted.findAll(t)) {
            val inner = m.groupValues[1]
            if (inner.trim().contains(' ') || inner.contains('\u200C')) continue
            val l = letters(inner)
            if (l.length in 2..7) {
                val rest = t.substring(m.range.last + 1, minOf(t.length, m.range.last + 5))
                if (codeHeadAfter.containsMatchIn(rest)) return true
            }
        }
        return false
    }

    private val number = Regex("\\d+")
    private fun hasDates(t: String): Boolean {
        val ns = number.findAll(latinDigits(t)).map { it.value }.toList()
        return ns.size >= 2 && ns.any { it.length >= 3 }
    }

    private fun similarTerms(a0: String, b0: String): Boolean {
        val a = letters(a0); val b = letters(b0)
        if (a.isEmpty() || b.isEmpty()) return false
        for (p in listOf("نا", "غیر", "بی")) if (a == p + b || b == p + a) return false
        if (a.contains(b) || b.contains(a)) return true
        if (minOf(a.length, b.length) < 3) return false
        var prev = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val cur = IntArray(b.length + 1); cur[0] = i
            for (j in 1..b.length) cur[j] = minOf(prev[j] + 1, cur[j - 1] + 1, prev[j - 1] + if (a[i - 1] == b[j - 1]) 0 else 1)
            prev = cur
        }
        return prev[b.length] <= 2
    }

    private val barSplit = Regex("\\s[|/]\\s")
    private val sideSplit = Regex("\\s\\|\\s|\\s/\\s|؛")
    private val pairMark = Regex("=|:|←")
    private val pairMarkOrMeaning = Regex("=|:|←|یعنی")
    private val contrastWords = Regex("برخلافِ?|نه .{2,40} بلکه|≠|↔")

    /** ترازوی تفکیک یا جفتِ اشتباه‌شدنی. */
    fun isContrast(t: String): Boolean {
        if (barSplit.split(t).count { pairMark.containsMatchIn(it) } >= 2) return true
        if (contrastWords.containsMatchIn(t)) return true
        val sides = sideSplit.split(t).filter { pairMarkOrMeaning.containsMatchIn(it) }
        if (sides.size >= 2) {
            val heads = sides.map { pairMarkOrMeaning.split(it).first().trim(' ', '«', '»', '"') }.filter { it.isNotBlank() }
            for (i in heads.indices) for (j in i + 1 until heads.size) if (similarTerms(heads[i], heads[j])) return true
        }
        return false
    }

    private val exceptionWords = Regex("استثنا|به‌جزِ?|مگر |جز ")

    private val label = Regex(
        "^(?:🔑|💡|🎯)?\\s*(?:قلاب حافظه\\s*«[^»]{0,80}»\\s*[:؛]|(?:قلاب حافظه|رمز|کد|کلید تفکیک|کلید|فرمول|قانون طلایی)[^:«]{0,60}:)\\s*"
    )

    /** متن نمایشی: برچسب‌های تکراری («قلاب حافظه «…»:»، «رمز …:») برداشته می‌شود. */
    fun stripLabel(code: String): String = label.replace(code.trim(), "").trim()

    fun reason(code: String): Reason {
        val t = code.trim()
        if (t.isEmpty()) return Reason.BLANK
        // رمز تازهٔ رمزگشایی‌دار (MeaningfulMnemonics1406) همیشه معنادار است
        if (MeaningfulMnemonics1406.isNewCode(t)) return Reason.KEEP
        curatedFor(t)?.let { cm ->
            return when {
                isCuratedVisible(cm) -> Reason.KEEP
                cm.kind == MnemonicKind.ACROSTIC -> Reason.LETTERS
                else -> Reason.NO_SIGNAL
            }
        }
        val d = stripLabel(t)
        if (d.length < 12) return Reason.SHORT
        if (d.length > 260) return Reason.LONG
        if (templateMarkers.any { t.contains(it) }) return Reason.TEMPLATE
        if (isLetterString(t)) return Reason.LETTERS
        if (simile.containsMatchIn(d)) return Reason.SIMILE
        if (imperative.containsMatchIn(d)) return Reason.IMPERATIVE
        if (testWords.any { d.contains(it) }) return Reason.TEST
        if (d.count { it == '!' } >= 2) return Reason.CHILDISH
        if (hasDates(d) || isContrast(d) || exceptionWords.containsMatchIn(d)) return Reason.KEEP
        return Reason.NO_SIGNAL
    }

    fun isMeaningful(code: String): Boolean = reason(code) == Reason.KEEP

    /**
     * آنچه روی صفحه می‌آید (۱۴۰۵/۰۹/۱۷): رمز تازهٔ [MeaningfulMnemonics1406] با رمزگشایی‌اش؛
     * یا کد قدیمیِ معناداری که خودش نشان می‌دهد چه چیزی را رمز می‌کند ([MeaningfulMnemonics1406.hasDecode])؛
     * وگرنه رشتهٔ خالی (یعنی «نشان نده»؛ متن در داده می‌ماند).
     */
    fun display(code: String?): String {
        val c = code?.trim().orEmpty()
        if (c.isEmpty()) return ""
        if (MeaningfulMnemonics1406.isNewCode(c)) return c
        if (!isMeaningful(c)) return ""
        val shown = stripLabel(c).ifBlank { c }
        return if (MeaningfulMnemonics1406.hasDecode(shown)) shown else ""
    }

    // ───────────── رمزهای گزیدهٔ CuratedMnemonics1406 ─────────────

    /** فقط ترازوی تفکیک، یا داستانِ جمله‌ایِ یک فهرست ترتیب‌دارِ بلند (۵ قلم یا بیشتر). سرواژه هرگز. */
    fun isCuratedVisible(cm: CuratedMnemonic): Boolean = when (cm.kind) {
        MnemonicKind.CONTRAST -> true
        MnemonicKind.STORY -> cm.items.size >= 5
        else -> false
    }

    private fun curatedFor(text: String): CuratedMnemonic? {
        if (!text.startsWith(MnemonicQuality1406.CURATED_PREFIX)) return null
        return runCatching { CuratedMnemonics1406.all }.getOrDefault(emptyList()).firstOrNull { cm ->
            val core = cm.code.trim().trim('«', '»')
            core.length >= 4 && text.contains(core)
        }
    }

    fun visibleCurated(lesson: ZeroLesson): List<CuratedMnemonic> =
        runCatching { CuratedMnemonics1406.forLesson(lesson) }.getOrDefault(emptyList()).filter(::isCuratedVisible)

    /** ردیف بانک «رمزهای طلایی» (BismillahAndMnemonicsCurriculum): رمز گزیده طبق قاعدهٔ گزیده، بقیه طبق [isMeaningful]. */
    fun isBankCodeVisible(item: MnemonicCodeItem): Boolean {
        val code = item.acronymCode.trim()
        val cm = runCatching { CuratedMnemonics1406.all }.getOrDefault(emptyList()).firstOrNull { it.code.trim() == code }
        if (cm != null) return isCuratedVisible(cm)
        return isMeaningful(code)
    }

    // ───────────── نکته‌های کلیدی و فرمول‌های طلایی ─────────────

    private val codeLabel = Regex("^(?:🔑|💡)?\\s*(?:قلاب حافظه|رمز|کد حفظی|کد رمزی|کد |سرواژه)")

    /** این سطرِ نکته/فرمول خودش را «کد» معرفی می‌کند یا رشتهٔ حروف/تشبیه است؟ (قاعده‌های عادی دست نمی‌خورند.) */
    fun isCodeLine(line: String): Boolean {
        val t = line.trim()
        if (t.isEmpty()) return false
        return codeLabel.containsMatchIn(t) || isLetterString(t) || (t.length <= 90 && simileStrict.containsMatchIn(t))
    }

    // ───────────── اعمال روی درس ─────────────

    fun apply(lesson0: ZeroLesson): ZeroLesson {
        // رمزهای تازهٔ معنادار (MeaningfulMnemonics1406) اول می‌نشینند؛ رمز قبلی در legacyMemoryTrick می‌ماند
        val withNew = MeaningfulMnemonics1406.apply(lesson0)
        val lesson = withNew
        var changed = withNew !== lesson0
        val hidden = ArrayList<String>()
        val steps = lesson.steps.map { s ->
            val t = s.memoryTrick.trim()
            if (t.isEmpty() || isMeaningful(t)) return@map s
            changed = true
            s.copy(memoryTrick = "", legacyMemoryTrick = s.legacyMemoryTrick.ifBlank { s.memoryTrick })
        }
        fun filterLines(lines: List<String>): List<String> = lines.filter { l ->
            val hide = isCodeLine(l) && !isMeaningful(l)
            if (hide) { hidden += l; changed = true }
            !hide
        }
        val keyPoints = filterLines(lesson.keyPoints)
        val golden = filterLines(lesson.goldenFormulas)
        if (!changed) return lesson
        return lesson.copy(
            steps = steps,
            keyPoints = keyPoints,
            goldenFormulas = golden,
            legacyHiddenCodes = lesson.legacyHiddenCodes + hidden
        )
    }
}
