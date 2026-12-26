package com.example.ui.calm.reading

/*
 * ─────────────────────────────────────────────────────────────────────────────
 *  سبک‌های معنایی نشانه‌های متن درس (منطق خالص، قابل آزمون روی JVM)
 * ─────────────────────────────────────────────────────────────────────────────
 *  درخواست کاربر ۱۴۰۵/۰۹/۱۶ (اصلاح‌شده): مطالب «خیلی مهم» (نکتهٔ کلیدی، رابطه و قاعدهٔ طلایی، دام،
 *  پرتکرار کنکور، تأکید نویسنده) یک خط صاف و یکدست زیرشان می‌گیرند (ImportantUnderline) و هیچ
 *  زمینه‌ای پشتشان نیست: کادر یا خط، نه هر دو؛ هیچ خط موج‌دار/خط‌چین/نقطه‌چینی در کار نیست.
 *  دسته‌های کم‌اهمیت‌تر یک زمینهٔ ملایم گرد (کپسولی یا گوشه‌نرم) با رنگ خودشان دارند، یا فقط
 *  پررنگ + رنگی (اصطلاح کلیدی). اگر زیرخط در تنظیمات خاموش باشد، دسته‌های خیلی مهم هم همان
 *  زمینهٔ ملایم را می‌گیرند. اگر چند نشانهٔ هم‌معنا پشت‌سرهم بیایند، دومی «گونهٔ دوم» همان معنا
 *  (همان رنگ، زمینهٔ کمی پررنگ‌تر و شکل گوشهٔ دیگر) می‌گیرد.
 *  رنگ متن روی زمینه همیشه کنتراست ≥ ۴٫۵ دارد (WCAG AA) — در روشن و تیره.
 */

/** شکل زمینهٔ ملایم: بدون زمینه (فقط پررنگ و رنگی)، کپسول کاملاً گرد، یا ماژیک گوشه‌نرم. */
enum class HighlightShape(val label: String) {
    NONE("پررنگ و رنگی"),
    PILL("زمینهٔ کپسولی"),
    SOFT("زمینهٔ ماژیکی نرم")
}

/** دسته‌های معنایی نشانه‌ها؛ ترتیب همین ترتیب راهنمای رنگ‌هاست. */
enum class AnnotationCategory(val label: String, val meaning: String, val veryImportant: Boolean = false) {
    KEY_POINT("خیلی مهم", "نکتهٔ کلیدی یا رابطهٔ طلایی؛ یک خط صاف زیرش", true),
    KEY_TERM("اصطلاح کلیدی", "واژهٔ فنی درس؛ اگر خط زیرش است لمس کن تا معنی ساده‌اش بیاید"),
    DEFINITION("تعریف", "عنوانِ پیش از «:» که بعدش تعریف می‌آید"),
    RULE("قاعده و فرمول", "حکم یا فرمولی که باید دقیق حفظ شود", true),
    TRAP("استثنا و دام", "جایی که طراح تست گولت می‌زند", true),
    EXAMPLE("مثال", "نمونه برای فهمیدن قاعده"),
    DATE_NAME("تاریخ، عدد و نام", "سال، عدد مهم یا نام خاص"),
    KONKOOR("پرتکرار کنکور", "نکته‌ای که زیاد در کنکور آمده", true),
    ARABIC_WORD("واژهٔ عربی", "کلمهٔ عربی حرکت‌دار داخل متن فارسی"),
    VERSE("آیه و شعر", "آیه، حدیث یا بیت شعر"),
    EMPHASIS("تأکید نویسنده", "بخشی که خود درس پررنگ کرده", true)
}

/** یک سبک کامل: رنگ پایه (ARGB) برای روشن و تیره و زمینهٔ ملایم. */
data class AnnotationStyle(
    val category: AnnotationCategory,
    val highlight: HighlightShape,
    val lightArgb: Int,
    val darkArgb: Int,
    /** شدت زمینه (۰ = بدون زمینه) در روشن و تیره. */
    val lightBgAlpha: Float,
    val darkBgAlpha: Float
) {
    fun baseArgb(dark: Boolean): Int = if (dark) darkArgb else lightArgb
    fun bgAlpha(dark: Boolean): Float = if (highlight == HighlightShape.NONE) 0f else if (dark) darkBgAlpha else lightBgAlpha
}

/** بازهٔ نشانه با دستهٔ معنایی و شمارهٔ گونه (۰ = اصلی، ۱ = گونهٔ دوم برای پشت‌سرهم‌ها). */
data class StyledSpan(val start: Int, val end: Int, val category: AnnotationCategory, val variant: Int = 0) {
    /** برچسب رشته‌ای که در AnnotatedString ذخیره می‌شود. */
    fun tag(): String = "${category.name}#$variant"

    companion object {
        fun parseTag(tag: String): Pair<AnnotationCategory, Int>? {
            val name = tag.substringBefore('#')
            val cat = AnnotationCategory.entries.firstOrNull { it.name == name } ?: return null
            return cat to (tag.substringAfter('#', "0").toIntOrNull() ?: 0)
        }
    }
}

object AnnotationStyles {

    private fun argb(hex: Long): Int = hex.toInt()

    /**
     * جدول ثابت سبک‌ها (هیچ دو دسته‌ای هم شکل و هم رنگ یکسان ندارند). شکل زمینه برای دسته‌های
     * [AnnotationCategory.veryImportant] فقط وقتی به کار می‌رود که زیرخط در تنظیمات خاموش باشد.
     */
    val all: Map<AnnotationCategory, AnnotationStyle> = linkedMapOf(
        AnnotationCategory.KEY_POINT to AnnotationStyle(AnnotationCategory.KEY_POINT, HighlightShape.SOFT, argb(0xFF4527A0L), argb(0xFFB39DDBL), 0.12f, 0.22f),
        AnnotationCategory.KEY_TERM to AnnotationStyle(AnnotationCategory.KEY_TERM, HighlightShape.NONE, argb(0xFF00796BL), argb(0xFF4DD0C0L), 0f, 0f),
        AnnotationCategory.DEFINITION to AnnotationStyle(AnnotationCategory.DEFINITION, HighlightShape.PILL, argb(0xFF1E5BB8L), argb(0xFF8AB4F8L), 0.12f, 0.22f),
        AnnotationCategory.RULE to AnnotationStyle(AnnotationCategory.RULE, HighlightShape.SOFT, argb(0xFF2E7D32L), argb(0xFF81C995L), 0.14f, 0.22f),
        AnnotationCategory.TRAP to AnnotationStyle(AnnotationCategory.TRAP, HighlightShape.PILL, argb(0xFFC62828L), argb(0xFFFF8A80L), 0.12f, 0.22f),
        AnnotationCategory.EXAMPLE to AnnotationStyle(AnnotationCategory.EXAMPLE, HighlightShape.SOFT, argb(0xFF6A1B9AL), argb(0xFFCE93D8L), 0.10f, 0.20f),
        AnnotationCategory.DATE_NAME to AnnotationStyle(AnnotationCategory.DATE_NAME, HighlightShape.SOFT, argb(0xFFB26A00L), argb(0xFFFFC266L), 0.24f, 0.28f),
        AnnotationCategory.KONKOOR to AnnotationStyle(AnnotationCategory.KONKOOR, HighlightShape.PILL, argb(0xFFAD1457L), argb(0xFFF48FB1L), 0.14f, 0.24f),
        AnnotationCategory.ARABIC_WORD to AnnotationStyle(AnnotationCategory.ARABIC_WORD, HighlightShape.SOFT, argb(0xFF00695CL), argb(0xFF64D8CBL), 0.10f, 0.18f),
        AnnotationCategory.VERSE to AnnotationStyle(AnnotationCategory.VERSE, HighlightShape.PILL, argb(0xFF8D6E00L), argb(0xFFE6C35CL), 0.14f, 0.20f),
        AnnotationCategory.EMPHASIS to AnnotationStyle(AnnotationCategory.EMPHASIS, HighlightShape.SOFT, argb(0xFF3949ABL), argb(0xFF9FA8DAL), 0.12f, 0.22f)
    )

    /** گونهٔ دوم هر دسته (برای نشانهٔ هم‌دستهٔ پشت‌سرهم): همان رنگ، زمینه با شکل دیگر و کمی پررنگ‌تر. */
    fun styleFor(category: AnnotationCategory, variant: Int = 0): AnnotationStyle {
        val base = all.getValue(category)
        if (variant % 2 == 0) return base
        return when (base.highlight) {
            HighlightShape.NONE -> base.copy(highlight = HighlightShape.PILL, lightBgAlpha = 0.10f, darkBgAlpha = 0.18f)
            HighlightShape.PILL -> base.copy(highlight = HighlightShape.SOFT, lightBgAlpha = base.lightBgAlpha + 0.06f, darkBgAlpha = base.darkBgAlpha + 0.06f)
            HighlightShape.SOFT -> base.copy(highlight = HighlightShape.PILL, lightBgAlpha = base.lightBgAlpha + 0.06f, darkBgAlpha = base.darkBgAlpha + 0.06f)
        }
    }

    /** آیا این دسته (با زیرخط روشن) خط صاف می‌گیرد و هیچ زمینه‌ای پشتش نیست؟ */
    fun underlined(category: AnnotationCategory, underlineOn: Boolean): Boolean = underlineOn && category.veryImportant

    // ── تشخیص دسته از نشانه‌های موجود (بدون دست زدن به محتوا) ──

    private val EXAMPLE_WORDS = listOf("مثال", "مثلاً", "مثلاً", "نمونه")
    private val KONKOOR_WORDS = listOf("پرتکرار", "کنکوری", "کنکور", "تست‌خیز", "تستی")
    private val VERSE_OPEN = charArrayOf('﴿', '{')

    private fun isHarakat(c: Char) = c in '\u064B'..'\u0652' || c == '\u0670'

    /** متن عربیِ حرکت‌دار (دست‌کم یک حرکت و بدون حروف ویژهٔ فارسی پ چ ژ گ). */
    fun looksArabic(s: String): Boolean {
        if (s.none { isHarakat(it) }) return ArabicScript.isArabicOnlyWord(s)
        return s.none { it == 'پ' || it == 'چ' || it == 'ژ' || it == 'گ' }
    }

    /** نوع نشانهٔ KeyPhraseMarkup ← دستهٔ معنایی، با توجه به متن خود نشانه و سطر. */
    fun categorize(kind: MarkKind, spanText: String, line: String): AnnotationCategory? = when (kind) {
        MarkKind.BOLD_ONLY -> null
        MarkKind.TRAP -> AnnotationCategory.TRAP
        MarkKind.RULE -> AnnotationCategory.RULE
        MarkKind.NUMBER_DATE -> AnnotationCategory.DATE_NAME
        MarkKind.EMPHASIS -> when {
            KONKOOR_WORDS.any { spanText.contains(it) } -> AnnotationCategory.KONKOOR
            else -> AnnotationCategory.EMPHASIS
        }
        MarkKind.DEFINITION -> when {
            EXAMPLE_WORDS.any { spanText.trimStart().startsWith(it) } -> AnnotationCategory.EXAMPLE
            KONKOOR_WORDS.any { spanText.contains(it) } -> AnnotationCategory.KONKOOR
            // «رابطهٔ کلیدی: …»، «نکتهٔ مهم: …»، «رمز …: …»، «قاعدهٔ طلایی: …» ← خیلی مهم (خط صاف)
            ImportantUnderline.isVeryImportantHead(spanText) -> AnnotationCategory.KEY_POINT
            else -> AnnotationCategory.DEFINITION
        }
        MarkKind.TERM -> when {
            isVerse(spanText, line) -> AnnotationCategory.VERSE
            looksArabic(spanText) -> AnnotationCategory.ARABIC_WORD
            else -> AnnotationCategory.KEY_TERM
        }
    }

    /** آیه/حدیث/بیت: داخل ﴿﴾ یا عربیِ حرکت‌دار چندکلمه‌ای، یا مصراع با «/» میانی. */
    fun isVerse(spanText: String, line: String): Boolean {
        val t = spanText.trim()
        if (VERSE_OPEN.any { line.contains(it) } && looksArabic(t)) return true
        val words = t.split(' ', '\u00A0').count { it.isNotBlank() }
        if (words >= 4 && looksArabic(t) && t.count { isHarakat(it) } >= 4) return true
        return words >= 5 && (t.contains(" / ") || t.contains(" * "))
    }

    /**
     * شمارهٔ گونه: اگر نشانهٔ قبلیِ همان بند هم‌دسته باشد، گونه یکی بالا می‌رود (۰،۱،۰،۱…)
     * تا اصطلاح‌های پشت‌سرهم یک‌شکل نباشند. ورودی باید به ترتیب آغاز مرتب باشد.
     */
    fun assignVariants(spans: List<StyledSpan>): List<StyledSpan> {
        val out = ArrayList<StyledSpan>(spans.size)
        var prev: StyledSpan? = null
        for (s in spans.sortedBy { it.start }) {
            val v = if (prev != null && prev.category == s.category) (prev.variant + 1) % 2 else 0
            val n = s.copy(variant = v)
            out.add(n)
            prev = n
        }
        return out
    }

    // ── کنتراست WCAG ──

    private fun channel(c: Int): Double {
        val v = c / 255.0
        return if (v <= 0.03928) v / 12.92 else Math.pow((v + 0.055) / 1.055, 2.4)
    }

    fun luminance(argb: Int): Double =
        0.2126 * channel((argb shr 16) and 0xFF) + 0.7152 * channel((argb shr 8) and 0xFF) + 0.0722 * channel(argb and 0xFF)

    fun contrast(a: Int, b: Int): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    /** آمیختن رنگ [top] با شفافیت [alpha] روی [bottom] (هر دو مات). */
    fun blend(bottom: Int, top: Int, alpha: Float): Int {
        fun mix(sh: Int): Int {
            val b = (bottom shr sh) and 0xFF
            val t = (top shr sh) and 0xFF
            return (b + (t - b) * alpha).toInt().coerceIn(0, 255)
        }
        return (0xFF shl 24) or (mix(16) shl 16) or (mix(8) shl 8) or mix(0)
    }

    /** رنگ [ink] را آن‌قدر به سیاه/سفید نزدیک می‌کند که روی [bg] کنتراست ≥ [min] داشته باشد. */
    fun readable(ink: Int, bg: Int, min: Double = 4.5): Int = readableOn(ink, listOf(bg), min)

    /** مثل [readable] ولی همزمان روی چند زمینه (زمینهٔ نشانه و سطح کارت). */
    fun readableOn(ink: Int, bgs: List<Int>, min: Double = 4.5): Int {
        if (bgs.all { contrast(ink, it) >= min }) return ink
        val towardWhite = luminance(bgs.first()) < 0.4
        val target = if (towardWhite) 0xFFFFFFFF.toInt() else 0xFF000000.toInt()
        var step = 1
        while (step <= 20) {
            val c = blend(ink, target, step / 20f)
            if (bgs.all { contrast(c, it) >= min }) return c
            step++
        }
        return target
    }

    /** رنگ نهایی متن نشانه روی زمینهٔ خودش (و روی سطح کارت). */
    fun textArgb(category: AnnotationCategory, surfaceArgb: Int, onSurfaceArgb: Int, dark: Boolean, highlightOn: Boolean): Int {
        val st = all.getValue(category)
        // هر دو گونه (اصلی و دوم) را در نظر می‌گیرد تا متن روی هر دو زمینه خوانا بماند
        val bgs = ArrayList<Int>(3)
        bgs.add(surfaceArgb)
        if (highlightOn) for (v in 0..1) {
            val sv = styleFor(category, v)
            if (sv.bgAlpha(dark) > 0f) bgs.add(0, blend(surfaceArgb, sv.baseArgb(dark), sv.bgAlpha(dark)))
        }
        // تاریخ/عدد روی زمینهٔ کهربایی: متن به رنگ متن عادی تا خواناتر باشد
        val ink = if (category == AnnotationCategory.DATE_NAME) onSurfaceArgb else st.baseArgb(dark)
        return readableOn(ink, bgs, 4.5)
    }
}
