package com.example.data.curriculum

/**
 * رمزهای حفظیِ «معنادار» تازه برای گام‌های درس (درخواست کاربر ۱۴۰۵/۰۹/۱۷: «کدینگ‌های کل دروس رو معنی‌دار کن»).
 *
 * قاعده‌ها:
 *  • فقط جایی رمز هست که گام واقعاً چیزی برای حفظ دارد: فهرست، ترتیب، تاریخ/عدد، جفتِ اشتباه‌شدنی یا استثنا.
 *    گامی که چنین چیزی ندارد رمز نمی‌گیرد (پرکننده، رشتهٔ حروف، تشبیهِ زورکی ساخته نمی‌شود).
 *  • هر رمز «رمزگشایی» دارد: هر واژه/تکهٔ رمز به یک قلمِ کتاب نگاشت می‌شود و این نگاشت کنار رمز نمایش داده می‌شود.
 *  • فقط افزودنی: رمزِ قبلیِ گام در [ZeroStep.legacyMemoryTrick] می‌ماند؛ متن، عنوان و شناسهٔ گام دست نمی‌خورد.
 *  • داده در [MeaningfulMnemonicsData1406] (تولیدشده از پرونده‌های گروهِ tools/mnemo2) است؛ کلید: شناسهٔ درس → عنوان دقیق گام.
 */
enum class MeaningfulCodeKind { LIST, SEQUENCE, DATE, CONTRAST }

data class MeaningfulCode(
    /** خودِ رمز: یک جمله یا عبارتِ واقعیِ فارسی که در ذهن می‌ماند */
    val code: String,
    /** رمزگشایی: تکهٔ رمز ← قلمِ کتاب (دست‌کم یک جفت) */
    val decode: List<Pair<String, String>>,
    val kind: MeaningfulCodeKind,
    /** کتاب و درس رسمی ۱۴۰۶ (چاپ ۱۴۰۵) */
    val source: String
) {
    /** متن نمایشی: «رمز: …» و زیرش رمزگشایی سطر به سطر. */
    val text: String
        get() = buildString {
            append(MeaningfulMnemonics1406.PREFIX).append(code)
            val numbered = kind == MeaningfulCodeKind.LIST || kind == MeaningfulCodeKind.SEQUENCE
            decode.forEachIndexed { i, (cue, fact) ->
                append('\n')
                if (numbered) append(MeaningfulMnemonics1406.faDigits(i + 1)).append(". ")
                append(cue).append(MeaningfulMnemonics1406.ARROW).append(fact)
            }
        }
}

object MeaningfulMnemonics1406 {
    const val PREFIX = "رمز: "
    const val ARROW = " ← "

    fun faDigits(n: Int): String = n.toString().map { if (it in '0'..'9') "۰۱۲۳۴۵۶۷۸۹"[it - '0'] else it }.joinToString("")

    /**
     * کلید مقایسهٔ عنوان: فقط حروف و رقم‌ها، بی‌اعراب و بی‌فاصله و نشانه، با ی/ک/ا/ه یکسان‌شده؛
     * چون کاتالوگ و پردازشگر متن عربی (ArabicTextProcessor) اعراب، نیم‌فاصله، فاصله و پرانتزِ عنوان را مرتب می‌کنند.
     */
    fun titleKey(title: String): String = buildString(title.length) {
        for (c in title) {
            val m = when (c) {
                'ي', 'ى', 'ئ' -> 'ی'
                'ك' -> 'ک'
                'أ', 'إ', 'آ', 'ٱ' -> 'ا'
                'ة' -> 'ه'
                'ؤ' -> 'و'
                in '۰'..'۹' -> '0' + (c - '۰')
                in '٠'..'٩' -> '0' + (c - '٠')
                else -> c
            }
            if (m.isLetterOrDigit() && m !in '\u064B'..'\u065F' && m != '\u0670' && m != 'ـ') append(m)
        }
    }

    private val byKey: Map<String, Map<String, MeaningfulCode>> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        MeaningfulMnemonicsData1406.codes.mapValues { (_, m) -> m.mapKeys { titleKey(it.key) } }
    }

    /** همهٔ متن‌های نمایشیِ رمزهای تازه (برای شناختنِ آن‌ها در نمایش). */
    private val texts: Set<String> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        MeaningfulMnemonicsData1406.codes.values.flatMap { it.values }.map { it.text.trim() }.toSet()
    }

    fun codeFor(lessonId: String, stepTitle: String): MeaningfulCode? = byKey[lessonId]?.get(titleKey(stepTitle))

    /** این متن یکی از رمزهای تازهٔ رمزگشایی‌دار است؟ */
    fun isNewCode(text: String?): Boolean {
        val t = text?.trim().orEmpty()
        return t.startsWith(PREFIX) && t in texts
    }

    /** رمزِ نمایشی باید نشان دهد چه چیزی را رمز می‌کند: «←»، «=»، «⟸»، «≠»، «↔»، جفت‌های «الف: … ؛ ب: …» یا فهرست «عدد رویداد». */
    private val decodeMark = Regex("←|⟸|⟵|=|≠|↔")
    private val pairedColon = Regex("[^:|؛]{2,}:[^:|؛]{2,}(?:\\s\\|\\s|؛)[^:|؛]{2,}:[^:|؛]{2,}")
    fun hasDecode(text: String?): Boolean {
        val t = text?.trim().orEmpty()
        if (t.isEmpty()) return false
        if (isNewCode(t)) return true
        return decodeMark.containsMatchIn(t) || pairedColon.containsMatchIn(t) || isNumberList(t)
    }

    /** فهرستِ «عدد ← رویداد» مثل «۲۲۴ آغاز، ۲۶۰ والرین، ۶۵۱ پایان»: هر عدد خودش به رویدادِ کنارش نگاشت می‌شود. */
    private val numberThenWord = Regex("(?<![\\d۰-۹/٬,.])[\\d۰-۹]{2,4}\\s+[\\u0622-\\u06CC]")
    private val longNumber = Regex("[\\d۰-۹]{3,4}")
    private fun isNumberList(t: String): Boolean = numberThenWord.findAll(t).count() >= 2 && longNumber.containsMatchIn(t)

    /** رمز تازه را روی گام می‌نشاند؛ رمز قبلی در legacyMemoryTrick می‌ماند (هیچ متنی حذف نمی‌شود). */
    fun apply(lesson: ZeroLesson): ZeroLesson {
        val byTitle = byKey[lesson.id] ?: return lesson
        var changed = false
        val steps = lesson.steps.map { s ->
            val c = byTitle[titleKey(s.title)] ?: return@map s
            val txt = c.text
            if (s.memoryTrick.trim() == txt) return@map s
            changed = true
            val old = s.memoryTrick.trim()
            val legacy = when {
                old.isEmpty() || old.startsWith(PREFIX) -> s.legacyMemoryTrick
                s.legacyMemoryTrick.isBlank() -> old
                s.legacyMemoryTrick.contains(old) -> s.legacyMemoryTrick
                else -> s.legacyMemoryTrick.trimEnd() + "\n" + old
            }
            s.copy(memoryTrick = txt, legacyMemoryTrick = legacy)
        }
        return if (changed) lesson.copy(steps = steps) else lesson
    }
}
