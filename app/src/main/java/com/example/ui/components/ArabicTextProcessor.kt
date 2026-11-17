package com.example.ui.components

import java.util.Collections
import com.example.data.curriculum.FlashcardItem
import com.example.data.curriculum.LessonDiagramOverlays
import com.example.data.curriculum.MiniCheckQuestion
import com.example.data.curriculum.QuizQuestionItem
import com.example.data.curriculum.WorkedExample
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.ZeroStep

/**
 * پردازشگر تخصصی متن عربی و فارسی (ArabicTextProcessor)
 *
 * وظایف اصلی:
 * ۱. جایگزینی تمامی کاراکترهای عربی «ي» (U+064A)، «ى» الف مقصوره (U+0649) و اشکال نمایشی آن‌ها با «ی» فارسی (U+06CC)
 *    و جایگزینی تمامی کاراکترهای عربی «ك» (U+0643) و اشکال نمایشی آن با «ک» فارسی (U+06A9) جهت جلوگیری از
 *    پرش فونت (Font Fallback) و گسستگی حروف در موتور HarfBuzz اندروید.
 * ۲. مدیریت هوشمند فاصله مجازی (ZWNJ - U+200C) در ساختار کلمات عربی و ترکیبات عربی-فارسی:
 *    - حذف فاصله مجازی مخرب بین حرف پایه عربی و اعراب (فتحه، کسره، ضمه، تنوین، تشدید، سکون) که باعث جدا شدن حروف می‌شود.
 *    - حذف فاصله مجازی مخرب بعد از «ال» تعریف (مانند «ال‌کتاب» ⬅ «الکتاب») و درون ریشه‌های متصل عربی.
 *    - درج و استانداردسازی فاصله مجازی (ZWNJ) در ترکیبات عربی و اصطلاحات قواعدی (مانند «مضاف‌الیه»، «مع‌الغیر»،
 *      «مشبه‌به»، «مسندالیه»، «بین‌الملل»، «فوق‌العاده»، «اولی‌الامر»، «شبه‌جمله») و افعال مضارع/استمراری فارسی («می‌رود»، «نمی‌شود»).
 * ۳. استانداردسازی ترتیب «تشدید + حرکت» (Shadda + Haraka) و اصلاح جایگاه کشیده (Tatweel «ـ») در پیشوندهای آموزشی
 *    (مانند تبدیل «بـِ / لـِ / کـَ» به «بِـ / لِـ / کَـ») برای اتصال بی‌نقص حروف.
 */
object ArabicTextProcessor {

    const val ZWNJ: Char = '\u200C'
    private const val ZWJ: Char = '\u200D'
    private const val TATWEEL: Char = '\u0640'
    private const val PERSIAN_YEH: Char = '\u06CC'
    private const val PERSIAN_KEHEH: Char = '\u06A9'
    private const val SHADDA: Char = '\u0651'
    private const val SUPERSCRIPT_ALEF: Char = '\u0670'

    private val cache: MutableMap<String, String> = Collections.synchronizedMap(
        object : LinkedHashMap<String, String>(4096, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String>?): Boolean = size > 4096
        }
    )

    fun clearCacheIfNeeded() {
        cache.clear()
    }

    // حروفی که در خط عربی/فارسی تنها از سمت راست می‌چسبند و از سمت چپ به حرف بعدی متصل نمی‌شوند
    // (بنابراین قرار گرفتن ZWNJ بلافاصله بعد از این حروف قبل از پسوندهایی مثل «ها» غیرضروری است)
    private val rightOnlyJoiningLetters = charArrayOf(
        'ا', 'آ', 'أ', 'إ', 'د', 'ذ', 'ر', 'ز', 'ژ', 'و', 'ؤ', 'ة', 'ء'
    )

    // حروفی که از هر دو طرف (راست و چپ) قابلیت اتصال دارند
    private val dualJoiningLetters = charArrayOf(
        'ب', 'پ', 'ت', 'ث', 'ج', 'چ', 'ح', 'خ',
        'س', 'ش', 'ص', 'ض', 'ط', 'ظ', 'ع', 'غ',
        'ف', 'ق', 'ک', 'گ', 'ل', 'م', 'ن', 'ه', 'ی', 'ئ'
    )

    // پسوندهای مشروع فارسی که بعد از حرف دوطرفه نیازمند حفظ فاصله مجازی (ZWNJ) هستند
    private val validPersianZwnjSuffixes = listOf(
        "ها", "های", "هایی", "هایم", "هایت", "هایش", "هایمان", "هایتان", "هایشان",
        "تر", "ترین", "ای", "ام", "ات", "اش", "ایم", "اید", "اند",
        "انه", "گان", "گاه", "گر", "گری", "دار", "دان", "ساز", "سازی", "شناس", "شناسی",
        "بندی", "گذاری", "گیر", "گیری", "گیرانه", "پذیر", "پذیری", "گرا", "گرایی", "محور", "محوری", "آمیز", "بخش",
        "نامه", "پرداز", "پردازی", "ورز", "ورزی", "کننده", "کنندگان", "طلب", "طلبی", "تراش", "تراشی",
        "پرس", "پرسی", "انگیز", "آور", "نشین", "شکن", "نما", "گو", "سنج", "سنجی", "یاب", "یابی",
        "ستیز", "ستیزی", "مدار", "مداری", "گستر", "گستری", "پرور", "پروری", "پژوه", "پژوهی", "دهنده", "زدنی", "کاری", "زاده", "دل"
    )

    private data class GuardedRegexRule(
        val trigger: String,
        val regex: Regex,
        val replacement: String,
        val requiresTrailingSpace: Boolean = false,
        val requiresUnjoinedTrigger: Boolean = false
    )

    // ترکیبات عربی و اصطلاحات قواعدی که باید با فاصله مجازی (ZWNJ) استاندارد شوند تا نه به هم بچسبند و نه بشکنند
    private val compoundZwnjRules: List<GuardedRegexRule> = listOf(
        GuardedRegexRule("الیه", Regex("""مضاف(?:\s+|)الیه"""), "مضاف\u200Cالیه", requiresUnjoinedTrigger = true),
        GuardedRegexRule("الیه", Regex("""مسند(?:\s+|)الیه"""), "مسند\u200Cالیه", requiresUnjoinedTrigger = true),
        GuardedRegexRule("الیه", Regex("""منتهی(?:\s+|)الیه"""), "منتهی\u200Cالیه", requiresUnjoinedTrigger = true),
        GuardedRegexRule("مشبه", Regex("""مشبه(?:\s+|)به"""), "مشبه\u200Cبه"),
        GuardedRegexRule("الغیر", Regex("""مع(?:\s+|)الغیر"""), "مع\u200Cالغیر", requiresUnjoinedTrigger = true),
        GuardedRegexRule("الملل", Regex("""بین(?:\s+|)الملل"""), "بین\u200Cالملل", requiresUnjoinedTrigger = true),
        GuardedRegexRule("العاده", Regex("""فوق(?:\s+|)العاده"""), "فوق\u200Cالعاده", requiresUnjoinedTrigger = true),
        GuardedRegexRule("المال", Regex("""بیت(?:\s+|)المال"""), "بیت\u200Cالمال", requiresUnjoinedTrigger = true),
        GuardedRegexRule("النهار", Regex("""نصف(?:\s+|)النهار"""), "نصف\u200Cالنهار", requiresUnjoinedTrigger = true),
        GuardedRegexRule("التفاوت", Regex("""مابه(?:\s+|)التفاوت"""), "مابه\u200Cالتفاوت", requiresUnjoinedTrigger = true),
        GuardedRegexRule("الاشتراک", Regex("""ما\s*به\s*الاشتراک"""), "مابه\u200Cالاشتراک", requiresUnjoinedTrigger = true),
        GuardedRegexRule("الامتیاز", Regex("""ما\s*به\s*الامتیاز"""), "مابه\u200Cالامتیاز", requiresUnjoinedTrigger = true),
        GuardedRegexRule("الشعاع", Regex("""تحت(?:\s+|)الشعاع"""), "تحت\u200Cالشعاع", requiresUnjoinedTrigger = true),
        GuardedRegexRule("التحصیل", Regex("""فارغ(?:\s+|)التحصیل"""), "فارغ\u200Cالتحصیل", requiresUnjoinedTrigger = true),
        GuardedRegexRule("الامر", Regex("""اولی(?:\s+|)الامر"""), "اولی\u200Cالامر", requiresUnjoinedTrigger = true),
        GuardedRegexRule("النصب", Regex("""واجب(?:\s+|)النصب"""), "واجب\u200Cالنصب", requiresUnjoinedTrigger = true),
        GuardedRegexRule("الوجود", Regex("""واجب(?:\s+|)الوجود"""), "واجب\u200Cالوجود", requiresUnjoinedTrigger = true),
        GuardedRegexRule("الوجود", Regex("""ممکن(?:\s+|)الوجود"""), "ممکن\u200Cالوجود", requiresUnjoinedTrigger = true),
        GuardedRegexRule("الوجود", Regex("""ممتنع(?:\s+|)الوجود"""), "ممتنع\u200Cالوجود", requiresUnjoinedTrigger = true),
        GuardedRegexRule("شبه", Regex("""شبه(?:\s+)جمله"""), "شبه\u200Cجمله", requiresTrailingSpace = true),
        GuardedRegexRule("پیش", Regex("""پیش(?:\s+)نیاز"""), "پیش\u200Cنیاز", requiresTrailingSpace = true),
        GuardedRegexRule("دانش", Regex("""دانش(?:\s+)آموز"""), "دانش\u200Cآموز", requiresTrailingSpace = true),
        GuardedRegexRule("جمع", Regex("""جمع(?:\s+)بندی"""), "جمع\u200Cبندی", requiresTrailingSpace = true),
        GuardedRegexRule("علامت", Regex("""علامت(?:\s+)گذاری"""), "علامت\u200Cگذاری", requiresTrailingSpace = true),
        GuardedRegexRule("شماره", Regex("""شماره(?:\s+)گذاری"""), "شماره\u200Cگذاری", requiresTrailingSpace = true),
        GuardedRegexRule("نام", Regex("""نام(?:\s+)گذاری"""), "نام\u200Cگذاری", requiresTrailingSpace = true),
        GuardedRegexRule("نشان", Regex("""نشان(?:\s+|)دهنده"""), "نشان\u200Cدهنده"),
        GuardedRegexRule("شگفت", Regex("""شگفت(?:\s+|)انگیز"""), "شگفت\u200Cانگیز"),
        GuardedRegexRule("امکان", Regex("""امکان(?:\s+|)پذیر"""), "امکان\u200Cپذیر"),
        GuardedRegexRule("معنی", Regex("""معنی(?:\s+)دار"""), "معنی\u200Cدار", requiresTrailingSpace = true),
        GuardedRegexRule("واژه", Regex("""واژه(?:\s+)نامه"""), "واژه\u200Cنامه", requiresTrailingSpace = true),
        GuardedRegexRule("هم", Regex("""هم(?:\s+)آوا"""), "هم\u200Cآوا", requiresTrailingSpace = true),
        GuardedRegexRule("هم", Regex("""هم(?:\s+)خانواده"""), "هم\u200Cخانواده", requiresTrailingSpace = true),
        GuardedRegexRule("هم", Regex("""هم(?:\s+)معنی"""), "هم\u200Cمعنی", requiresTrailingSpace = true),
        GuardedRegexRule("واج", Regex("""واج(?:\s+)آرایی"""), "واج\u200Cآرایی", requiresTrailingSpace = true),
        GuardedRegexRule("واژه", Regex("""واژه(?:\s+)آرایی"""), "واژه\u200Cآرایی", requiresTrailingSpace = true),
        GuardedRegexRule("حس", Regex("""حس(?:\s+)آمیزی"""), "حس\u200Cآمیزی", requiresTrailingSpace = true),
        // اصلاح کلماتی که در اثر حذف قبلی ZWNJ به هم چسبیده‌اند
        GuardedRegexRule("سوالمحور", Regex("""سوالمحور"""), "سوال\u200Cمحور"),
        GuardedRegexRule("دنبالکننده", Regex("""دنبالکننده"""), "دنبال\u200Cکننده"),
        GuardedRegexRule("استدلالورزی", Regex("""استدلالورزی"""), "استدلال\u200Cورزی"),
        GuardedRegexRule("استقلالطلب", Regex("""استقلالطلب"""), "استقلال\u200Cطلب"),
        GuardedRegexRule("اشکالتراشی", Regex("""اشکالتراشی"""), "اشکال\u200Cتراشی"),
        GuardedRegexRule("احوالپرسی", Regex("""احوالپرسی"""), "احوال\u200Cپرسی"),
        GuardedRegexRule("فعالسازی", Regex("""فعالسازی"""), "فعال\u200Cسازی"),
        GuardedRegexRule("کمالگرا", Regex("""کمالگرا"""), "کمال\u200Cگرا"),
        GuardedRegexRule("خیالپردازی", Regex("""خیالپردازی"""), "خیال\u200Cپردازی"),
        // پیشوندهای فعلی «می» و «نمی» در توضیحات قواعد عربی که با فاصله عادی نوشته شده‌اند
        GuardedRegexRule(
            "می",
            Regex("""\b(ن?می)\s+(رود|روند|روم|روی|رویم|روید|شود|شوند|شوم|شوی|شویم|شوید|کند|کنند|کنم|کنی|کنیم|کنید|آید|آیند|آیم|آیی|آییم|آیید|گوید|گویند|گویم|گویی|گوییم|گویید|دهد|دهند|دهم|دهی|دهیم|دهید|گیرد|گیرند|گیرم|گیری|گیریم|گیرید|باشد|باشند|باشم|باشی|باشیم|باشید|توان|تواند|توانند|توانم|توانی|توانیم|توانید|خواند|خوانند|خوانم|خوانی|خوانیم|خوانید|نویسد|نویسند|نویسم|نویسی|نویسیم|نویسید|پرسد|پرسند|پرسم|پرسی|پرسیم|پرسید|داند|دانند|دانم|دانی|دانیم|دانید|برند|برد|برم|بری|بریم|برید)\b"""),
            "$1\u200C$2",
            requiresTrailingSpace = true
        )
    )

    private val SENTENCE_SPLIT_REGEX = Regex("[\\n.!؟؛]+")

    /**
     * بررسی می‌کند آیا کاراکتر ورودی جزو علائم اعراب و حرکات عربی است یا خیر.
     */
    fun isArabicDiacritic(ch: Char): Boolean {
        return ch in '\u0610'..'\u061A' ||
            ch in '\u064B'..'\u065F' ||
            ch == SUPERSCRIPT_ALEF ||
            ch in '\u06D6'..'\u06ED'
    }

    /**
     * بررسی می‌کند آیا کاراکتر ورودی یک حرکت کوتاه یا تنوین است (که باید بعد از تشدید قرار بگیرد).
     */
    private fun isVowelOrTanween(ch: Char): Boolean {
        return ch in '\u064B'..'\u0650' || ch == SUPERSCRIPT_ALEF
    }

    /**
     * تبدیل هرگونه کاراکتر «ي / ى» و «ك» عربی (و اشکال نمایشی Unicode Presentation Forms) به معادل استاندارد فارسی «ی» و «ک».
     */
    fun normalizeArabicYehAndKafChar(ch: Char): Char = when (ch) {
        // تمامی اشکال یاء عربی و الف مقصوره به «ی» فارسی (U+06CC)
        '\u064A', // ي Arabic Letter Yeh
        '\u0649', // ى Arabic Letter Alef Maksura
        '\u0620', // ؠ Kashmiri Yeh
        '\u06D0', // ې E
        '\u06D2', // ے Yeh Barree
        '\uFEEF', '\uFEF0', // ى، ﻰ Alef Maksura presentation forms
        '\uFEF1', '\uFEF2', '\uFEF3', '\uFEF4', // ي، ﻲ، ﻳ، ﻴ Arabic Yeh presentation forms
        '\uFBFD', '\uFBFE', '\uFBFF', // Farsi Yeh presentation forms
        '\uFBAE', '\uFBAF' -> PERSIAN_YEH

        // تمامی اشکال کاف عربی به «ک» فارسی (U+06A9)
        '\u0643', // ك Arabic Letter Kaf
        '\u06AA', // ڪ Swash Kaf
        '\u06AB', // ګ Kaf with ring
        '\u06AC', '\u06AD', '\u06AE',
        '\uFED9', '\uFEDA', '\uFEDB', '\uFEDC', // ك، ﻚ، ﻛ، ﻜ Arabic Kaf presentation forms
        '\uFB8E', '\uFB8F', '\uFB90', '\uFB91' -> PERSIAN_KEHEH

        else -> ch
    }

    /**
     * پردازش کامل متن عربی و فارسی:
     * ۱. جایگزینی «ي / ى» و «ك» عربی با «ی» و «ک» فارسی
     * ۲. اصلاح ترتیب تشدید و حرکت (Shadda + Haraka) و حذف الف خنجری (U+0670) روی «ی» مقصوره
     * ۳. اصلاح جایگاه کشیده (Tatweel «ـ») در پیشوندهای آموزشی (بـِ ⬅ بِـ)
     * ۴. مدیریت دقیق فاصله مجازی (ZWNJ) و فاصله‌گذاری استاندارد اطراف پرانتز، گیومه و علائم نگارشی
     */
    fun processArabicText(raw: String): String {
        if (raw.isEmpty()) return raw
        cache[raw]?.let { return it }

        val cleanedRaw = if (raw.indexOf('<') >= 0) {
            raw
                .replace("<u>", "")
                .replace("</u>", "")
                .replace("<U>", "")
                .replace("</U>", "")
        } else {
            raw
        }
        val step1 = normalizeCharactersAndDiacritics(cleanedRaw)
        var result = sanitizeZwnjInArabicAndPersianStructure(step1)
        for (rule in compoundZwnjRules) {
            if (rule.requiresTrailingSpace) {
                if (!hasWordFollowedByWhitespace(result, rule.trigger)) continue
            } else if (rule.requiresUnjoinedTrigger) {
                if (!hasTriggerNotPrecededByZwnj(result, rule.trigger)) continue
            } else if (!result.contains(rule.trigger)) {
                continue
            }
            result = rule.regex.replace(result, rule.replacement)
        }
        result = normalizePersianSpacingAndParentheses(result)

        cache[raw] = result
        return result
    }

    /**
     * استانداردسازی فاصله‌گذاری بین کلمات فارسی، پرانتزها، گیومه‌ها، ویرگول و کلمات انگلیسی
     * تا هیچ کلمه‌ای به پرانتز یا کلمهٔ بعدی نچسبد و پرانتزهای خالی `()` حذف شوند.
     */
    private fun normalizePersianSpacingAndParentheses(input: String): String {
        if (input.isEmpty()) return input
        var s = input
        if (s.contains("()")) {
            s = s.replace(" ()", "").replace("()", "")
        }
        if (s.contains("( )")) {
            s = s.replace(" ( )", "").replace("( )", "")
        }

        val n = s.length
        val sb = StringBuilder(n + 16)
        var i = 0
        while (i < n) {
            val c = s[i]
            val prev = if (sb.isNotEmpty()) sb[sb.length - 1] else '\u0000'

            // ۱. اگر پرانتز باز '(' یا گیومه باز '«' بلافاصله بعد از حرف فارسی/عربی (بدون فاصله) آمده باشد، یک فاصله قبلش بگذار
            if ((c == '(' || c == '«') && isArabicOrPersianBaseLetter(prev)) {
                sb.append(' ')
            }

            // ۲. اگر حرف فارسی/عربی بلافاصله بعد از پرانتز بسته ')' یا گیومه بسته '»' (بدون فاصله و بدون ZWNJ) آمده باشد
            if (isArabicOrPersianBaseLetter(c) && (prev == ')' || prev == '»')) {
                sb.append(' ')
            }

            // ۳. اگر حرف فارسی/عربی بلافاصله بعد از ویرگول فارسی '،' یا نقطه‌ویرگول '؛' بدون فاصله آمده باشد
            if ((isArabicOrPersianBaseLetter(c) || c in '0'..'9' || c in '۰'..'۹') && (prev == '،' || prev == '؛')) {
                sb.append(' ')
            }

            // ۴. اگر حرف فارسی و حرف انگلیسی بدون فاصله به هم چسبیده باشند (مثلاً فعلVerb یا Subjectفاعل)
            if ((isArabicOrPersianBaseLetter(c) && (prev in 'a'..'z' || prev in 'A'..'Z')) ||
                ((c in 'a'..'z' || c in 'A'..'Z') && isArabicOrPersianBaseLetter(prev))
            ) {
                sb.append(' ')
            }

            sb.append(c)
            i++
        }
        return sb.toString()
    }

    private fun hasWordFollowedByWhitespace(s: String, word: String): Boolean {
        val len = word.length
        var idx = s.indexOf(word)
        while (idx >= 0) {
            val afterIdx = idx + len
            if (afterIdx < s.length && s[afterIdx].isWhitespace()) return true
            idx = s.indexOf(word, afterIdx)
        }
        return false
    }

    private fun hasTriggerNotPrecededByZwnj(s: String, trigger: String): Boolean {
        val len = trigger.length
        var idx = s.indexOf(trigger)
        while (idx >= 0) {
            if (idx == 0 || s[idx - 1] != ZWNJ) return true
            idx = s.indexOf(trigger, idx + len)
        }
        return false
    }

    private fun needsCharOrDiacriticPass(input: String): Boolean {
        val n = input.length
        for (i in 0 until n) {
            val ch = input[i]
            if (normalizeArabicYehAndKafChar(ch) != ch) return true
            if (ch == '\uFE0F' || ch == '\uFE0E') return true
            if (ch == SUPERSCRIPT_ALEF) return true
            if ((ch == ZWNJ || ch == ZWJ) && i + 1 < n && isArabicDiacritic(input[i + 1])) return true
            if (ch == TATWEEL && i + 1 < n && isArabicDiacritic(input[i + 1])) return true
            if (ch == SHADDA && i > 0 && isVowelOrTanween(input[i - 1])) return true
        }
        return false
    }

    /**
     * گام ۱: جایگزینی کاراکترهای عربی «ی» و «ک»، استانداردسازی ترتیب تشدید و حرکت،
     * و اصلاح پیشوندهای دارای کشیده (بـِ ⬅ بِـ، لـِ ⬅ لِـ، کـَ ⬅ کَـ).
     */
    private fun normalizeCharactersAndDiacritics(input: String): String {
        if (!needsCharOrDiacriticPass(input)) return input
        val n = input.length
        val sb = StringBuilder(n)
        var i = 0
        while (i < n) {
            val ch = normalizeArabicYehAndKafChar(input[i])

            if (ch == '\uFE0F' || ch == '\uFE0E') {
                i++
                continue
            }

            if (ch == SUPERSCRIPT_ALEF && sb.isNotEmpty()) {
                val lastBase = findLastNonDiacriticChar(sb)
                if (lastBase == PERSIAN_YEH) {
                    i++
                    continue
                }
            }

            if ((ch == ZWNJ || ch == ZWJ) && i + 1 < n && isArabicDiacritic(input[i + 1])) {
                i++
                continue
            }

            if (ch == TATWEEL &&
                sb.isNotEmpty() &&
                isDualJoiningLetter(sb[sb.length - 1]) &&
                i + 1 < n &&
                isArabicDiacritic(input[i + 1]) &&
                (i + 2 >= n || !isArabicOrPersianBaseLetter(normalizeArabicYehAndKafChar(input[i + 2])))
            ) {
                var j = i + 1
                while (j < n && isArabicDiacritic(input[j])) {
                    sb.append(input[j])
                    j++
                }
                sb.append(TATWEEL)
                i = j
                continue
            }

            sb.append(ch)
            i++
        }

        val chars = sb.toString().toCharArray()
        for (idx in 0 until chars.size - 1) {
            if (isVowelOrTanween(chars[idx]) && chars[idx + 1] == SHADDA) {
                val tmp = chars[idx]
                chars[idx] = SHADDA
                chars[idx + 1] = tmp
            }
        }
        return String(chars)
    }

    /**
     * گام ۳: مدیریت هوشمند فاصله مجازی (ZWNJ) در ساختار کلمات عربی و فارسی:
     * - جلوگیری از تکرار ZWNJ (تبدیل \u200C\u200C+ به یک \u200C)
     * - حذف ZWNJ در ابتدا/انتهای خط یا در مجاورت فاصله و علائم نگارشی
     * - حذف ZWNJ مخرب قبل از اعراب (جلوگیری از دایره نقطه‌چین ◌)
     * - حذف ZWNJ مخرب بعد از «ال» تعریف عربی در ابتدای کلمه (مانند «ال‌کتاب» ⬅ «الکتاب») بدون آسیب به کلمات فارسی مثل «سوال‌محور» یا «دنبال‌کننده»
     */
    private fun sanitizeZwnjInArabicAndPersianStructure(input: String): String {
        if (!input.contains(ZWNJ)) return input

        val n = input.length
        val sb = StringBuilder(n)
        var i = 0

        while (i < n) {
            val ch = input[i]
            if (ch != ZWNJ) {
                sb.append(ch)
                i++
                continue
            }

            // ۱. رد کردن فاصله‌های مجازی تکراری متوالی
            while (i + 1 < n && input[i + 1] == ZWNJ) {
                i++
            }

            // ۲. اگر در ابتدای متن یا انتهای متن است، یا قبل/بعد از آن فاصله یا علامت نگارشی است، ZWNJ را حذف کن
            val prevBase = findLastNonDiacriticChar(sb)
            val nextIdx = i + 1
            if (prevBase == null || nextIdx >= n) {
                i++
                continue
            }
            val nextCh = input[nextIdx]
            if (prevBase.isWhitespace() || nextCh.isWhitespace() || isPunctuationOrBracket(prevBase) || isPunctuationOrBracket(nextCh)) {
                i++
                continue
            }

            // ۳. اگر بعد از ZWNJ علامت اعراب عربی آمده باشد، ZWNJ را حذف کن تا اعراب از حرف جدا نشود
            if (isArabicDiacritic(nextCh)) {
                i++
                continue
            }

            // ۴. جلوگیری از شکستگی «ال» تعریف عربی (فقط وقتی «ال» در ابتدای کلمه است و بخش بعد پسوند فارسی نیست)
            if (prevBase == 'ل' && isPrecededByWordInitialArabicAl(sb)) {
                val cleanAfter = stripDiacritics(extractWordPrefixNonSpace(input, nextIdx))
                val isPersianSuffixAfterAl = validPersianZwnjSuffixes.any { cleanAfter == it || cleanAfter.startsWith(it) }
                if (!isPersianSuffixAfterAl) {
                    i++
                    continue
                }
            }

            sb.append(ZWNJ)
            i++
        }

        return sb.toString()
    }

    private fun findLastNonDiacriticChar(sb: CharSequence): Char? {
        for (k in sb.length - 1 downTo 0) {
            val c = sb[k]
            if (!isArabicDiacritic(c)) return c
        }
        return null
    }

    /**
     * تنها زمانی true برمی‌گرداند که «ال» دقیقاً در ابتدای کلمه باشد (یا بعد از پیشوند تک‌حرفی عربیِ دارای اعراب در ابتدای کلمه)،
     * تا هرگز نیم‌فاصلهٔ کلمات فارسی مانند «سوال‌محور»، «دنبال‌کننده»، «استدلال‌ورزی»، «استقلال‌طلب»، «اشکال‌تراشی»، «فال‌گیر» یا «بال‌دار» حذف نشود.
     */
    private fun isPrecededByWordInitialArabicAl(sb: CharSequence): Boolean {
        var idx = sb.length - 1
        var hasDiacriticOnAl = false
        while (idx >= 0 && isArabicDiacritic(sb[idx])) {
            hasDiacriticOnAl = true
            idx--
        }
        if (idx <= 0 || sb[idx] != 'ل') return false
        idx--
        while (idx >= 0 && isArabicDiacritic(sb[idx])) {
            hasDiacriticOnAl = true
            idx--
        }
        if (idx < 0) return false
        val beforeLam = sb[idx]
        if (beforeLam != 'ا' && beforeLam != 'أ' && beforeLam != 'إ' && beforeLam != 'آ') return false

        val prevIdx = idx - 1
        if (prevIdx < 0) return true
        var p = prevIdx
        while (p >= 0 && isArabicDiacritic(sb[p])) {
            hasDiacriticOnAl = true
            p--
        }
        if (p < 0) return true
        val chBeforeAlef = sb[p]
        if (chBeforeAlef.isWhitespace() || isPunctuationOrBracket(chBeforeAlef) || chBeforeAlef == ZWNJ) {
            return true
        }
        // اگر قبل از «ال» یکی از حروف پیشوند عربی (و، ف، ب، ک) باشد، فقط زمانی «ال» عربی محسوب می‌شود
        // که آن حرف خودش در ابتدای کلمه باشد و دارای اعراب عربی نیز باشد (مانند وَالْـ، بِالْـ، فَالْـ).
        if (hasDiacriticOnAl && chBeforeAlef in charArrayOf('و', 'ف', 'ب', 'ک')) {
            var beforePrefix = p - 1
            while (beforePrefix >= 0 && isArabicDiacritic(sb[beforePrefix])) beforePrefix--
            return beforePrefix < 0 || sb[beforePrefix].isWhitespace() || isPunctuationOrBracket(sb[beforePrefix])
        }
        return false
    }

    private fun extractWordPrefixNonSpace(s: CharSequence, from: Int): String {
        var end = from
        while (end < s.length && !s[end].isWhitespace() && !isPunctuationOrBracket(s[end]) && s[end] != ZWNJ) {
            end++
        }
        return s.substring(from, end)
    }

    private fun stripDiacritics(s: String): String {
        val sb = StringBuilder(s.length)
        for (c in s) {
            if (!isArabicDiacritic(c)) sb.append(c)
        }
        return sb.toString()
    }

    private fun isRightOnlyJoiningLetter(ch: Char): Boolean {
        return ch in rightOnlyJoiningLetters
    }

    private fun isDualJoiningLetter(ch: Char): Boolean {
        return ch in dualJoiningLetters
    }

    private fun isArabicOrPersianBaseLetter(ch: Char): Boolean {
        return isDualJoiningLetter(ch) || isRightOnlyJoiningLetter(ch)
    }

    private fun isPunctuationOrBracket(ch: Char): Boolean {
        return ch in ".,:;!?،؛؟«»()[]{}\"'|-—–/\\*+=<>~"
    }

    /**
     * پردازش یک درس کامل (ZeroLesson) با اعمال استانداردهای متون عربی بر روی تمامی فیلدها
     */
    fun processLesson(lesson: ZeroLesson): ZeroLesson = lesson.copy(
        levelBadge = processArabicText(lesson.levelBadge),
        title = processArabicText(lesson.title),
        subtitle = processArabicText(lesson.subtitle),
        whyStudentsStruggle = processArabicText(lesson.whyStudentsStruggle),
        steps = lesson.steps.map { step ->
            ZeroStep(
                stepNumber = step.stepNumber,
                title = processArabicText(step.title),
                simpleExplanation = processArabicText(step.simpleExplanation),
                visualDiagramText = processArabicText(step.visualDiagramText),
                memoryTrick = processArabicText(step.memoryTrick)
            )
        },
        goldenFormulas = lesson.goldenFormulas.map { processArabicText(it) },
        workedExamples = lesson.workedExamples.map { ex ->
            WorkedExample(
                question = processArabicText(ex.question),
                stepByStepSolution = processArabicText(ex.stepByStepSolution),
                commonTrapAlert = processArabicText(ex.commonTrapAlert)
            )
        },
        miniCheck = MiniCheckQuestion(
            question = processArabicText(lesson.miniCheck.question),
            options = lesson.miniCheck.options.map { processArabicText(it) },
            correctIndex = lesson.miniCheck.correctIndex,
            explanation = processArabicText(lesson.miniCheck.explanation)
        )
    )

    /**
     * بررسی می‌کند آیا یک متن ساختگی دارای برش ناقص کلمه در انتهای گیومه یا پرانتز است یا خیر.
     */
    private fun hasTruncatedSyntheticText(s: String): Boolean {
        return s.contains("وقتی توی مبحث «") ||
            s.contains("اول مفهومِ پایه رو تصویرسازی کنی") ||
            s.contains("اول مفهوم پایه رو تصویرسازی کنی") ||
            s.contains("چطور مفاهیم گام ۱ و ۲ رو قاطی نکنیم") ||
            s.contains("چطور سر جلسه دست‌به‌قلم بشیم") ||
            s.contains("قطب اول (") ||
            s.contains("در این گام ابتدا کلیدواژهٔ اصلی مبحث") ||
            (s.contains("ویژگی‌های «") && s.contains("رو به «")) ||
            s.contains("نشانه و حکم کلیدی عبارت است از:")
    }

    private fun cleanStepExplanationText(raw: String): String {
        var text = raw
            .replace("<u>", "")
            .replace("</u>", "")
            .replace("<U>", "")
            .replace("</U>", "")
            .replace(" ()", "")
            .replace("()", "")

        val marker = "📖 آموزش کامل و پله‌به‌پله مفاهیم این گام:"
        if (text.contains(marker)) {
            val beforeMarker = text.substringBefore(marker)
            val afterMarker = text.substringAfter(marker).trimStart('\n', '\r', ' ')
            // هرگونه مقدمهٔ ماشینی که جملات را در کاراکتر ۸۰ وسط کلمه یا وسط پرانتز بریده است حذف می‌کنیم
            val isSyntheticIntro = hasTruncatedSyntheticText(beforeMarker)
            text = if (isSyntheticIntro) {
                afterMarker
            } else {
                val cleanedBefore = beforeMarker
                    .replace("👨‍🏫 توضیح و یاد دادن به زبان خودمانی (بفهمیم یعنی چی، نه اینکه فقط حفظ کنیم!):", "")
                    .replace("👨‍🏫 توضیح و یاد دادن به زبان خودمانی (چطور مفاهیم گام ۱ و ۲ رو قاطی نکنیم؟):", "")
                    .replace("👨‍🏫 آموزش عملی حل سوال (چطور سر جلسه دست‌به‌قلم بشیم و نمره کامل بگیریم؟):", "")
                    .trim()
                if (cleanedBefore.isNotEmpty() && afterMarker.isNotEmpty()) {
                    "$cleanedBefore\n\n**مرور و نکات کلیدی این گام:**\n$afterMarker"
                } else {
                    cleanedBefore.ifEmpty { afterMarker }
                }
            }
        } else {
            text = text
                .replace("👨‍🏫 توضیح و یاد دادن به زبان خودمانی (بفهمیم یعنی چی، نه اینکه فقط حفظ کنیم!):", "")
                .replace("👨‍🏫 توضیح و یاد دادن به زبان خودمانی (چطور مفاهیم گام ۱ و ۲ رو قاطی نکنیم؟):", "")
                .replace("👨‍🏫 آموزش عملی حل سوال (چطور سر جلسه دست‌به‌قلم بشیم و نمره کامل بگیریم؟):", "")
        }

        val tailMarker = "• تشریح خط‌به‌خط مطابق کتاب درسی وزارت آموزش و پرورش"
        if (text.contains(tailMarker)) {
            val beforeTail = text.substringBefore(tailMarker).trimEnd()
            val tailPart = text.substringAfter(tailMarker)
            // استخراج قاعدهٔ محوری از بخش ۲ در صورتی که کامل باشد و در متن اصلی تکرار نشده باشد
            val ruleMarker = "۲) قاعدهٔ محوری این بخش:"
            val extraRule = if (tailPart.contains(ruleMarker)) {
                val afterRule = tailPart.substringAfter(ruleMarker)
                    .substringBefore("۳)")
                    .trim()
                    .removeSurrounding("«", "»")
                    .trim()
                if (afterRule.length in 15..220 &&
                    !hasTruncatedSyntheticText(afterRule) &&
                    !beforeTail.contains(afterRule.take(25))
                ) {
                    afterRule
                } else null
            } else null

            text = if (extraRule != null && beforeTail.isNotEmpty()) {
                "$beforeTail\n• **قاعدهٔ محوری این بخش:** $extraRule"
            } else {
                beforeTail
            }
        }
        return processArabicText(text.trim())
    }

    private fun extractCleanSentences(text: String, maxCount: Int = 4): List<String> {
        val rawParts = text
            .lines()
            .flatMap { line ->
                val trimmed = line.trim().trimStart('•', '-', '*', ' ')
                if (trimmed.length <= 160) listOf(trimmed) else trimmed.split(SENTENCE_SPLIT_REGEX)
            }
            .map { it.trim().trimStart('•', '-', '*', ' ') }
            .filter {
                it.length >= 14 &&
                    !it.startsWith("**مرور و نکات") &&
                    !hasTruncatedSyntheticText(it)
            }
            .distinct()
        return if (rawParts.isNotEmpty()) {
            rawParts.take(maxCount)
        } else {
            listOf(text.trim()).filter { it.isNotEmpty() }
        }
    }

    private fun cleanVisualDiagram(rawDiagram: String, stepTitle: String, cleanExplanation: String): String {
        val cleaned = rawDiagram
            .replace("<u>", "")
            .replace("</u>", "")
            .replace(" ()", "")
            .replace("()", "")
            .trim()
        if (cleaned.contains("سبک‌های چهارگانه فرزندپروری")) {
            return cleaned
        }
        val isTruncatedSynthetic = cleaned.contains("┌── نقشه مفهومی و درخت یادگیری:") ||
            cleaned.contains("┌── نقشه مفهومی و ساختاری:") ||
            cleaned.contains("قطب اول (") ||
            cleaned.contains("├── شاخه ۱:")
        if (!isTruncatedSynthetic) {
            return cleaned
        }
        val sentences = extractCleanSentences(cleanExplanation, 3)
        if (sentences.isEmpty()) return ""
        return buildString {
            appendLine("بخش مفهومی | نکته کلیدی و کاربرد در درس")
            sentences.forEachIndexed { index, sentence ->
                val numFa = BidiFormatter.toPersianDigits((index + 1).toString())
                appendLine("محور $numFa ($stepTitle) | $sentence")
            }
        }.trim()
    }

    private fun cleanMemoryTrickText(rawTrick: String, stepTitle: String, cleanExplanation: String): String {
        val cleaned = rawTrick
            .replace("<u>", "")
            .replace("</u>", "")
            .replace(" ()", "")
            .replace("()", "")
            .trim()
        val isTruncatedSynthetic = cleaned.startsWith("رمز طلایی «") ||
            cleaned.startsWith("رمز تفکیک سریع:") ||
            cleaned.contains("قطب اول") ||
            hasTruncatedSyntheticText(cleaned)
        if (!isTruncatedSynthetic) {
            return cleaned
        }
        val firstSentence = extractCleanSentences(cleanExplanation, 1).firstOrNull() ?: cleanExplanation
        return "نکته کلیدی ($stepTitle): $firstSentence"
    }

    /**
     * بازسازی کامل، دقیق و بدون هیچ‌گونه بریدگیِ گام ۳ (جمع‌بندی و مقایسهٔ مفهومی) و گام ۴ (کارگاه حل سوال تشریحی و تستی)
     * از روی محتوای سالم و کامل گام‌های اصلی درس، فرمول‌های طلایی و مثال‌های حل‌شده.
     */
    private fun buildReconstructedComparisonStep(
        stepNumber: Int,
        lessonTitle: String,
        coreSteps: List<ZeroStep>,
        cleanFormulas: List<String>
    ): ZeroStep {
        val s1 = coreSteps.getOrNull(0)
        val s2 = coreSteps.getOrNull(1)
        val s1Title = s1?.title ?: lessonTitle
        val s2Title = s2?.title ?: "کاربرد و نکات تکمیلی $lessonTitle"
        val s1Bullets = s1?.let { extractCleanSentences(it.simpleExplanation, 2) }.orEmpty()
        val s2Bullets = s2?.let { extractCleanSentences(it.simpleExplanation, 2) }.orEmpty()

        val explanation = buildString {
            appendLine("• **هدف این گام:** دسته‌بندی منظم مفاهیم «$lessonTitle» و جلوگیری از جابه‌جا کردن قواعد در جلسهٔ امتحان نهایی و کنکور.")
            if (s1Bullets.isNotEmpty()) {
                appendLine("• **مرور محور اول ($s1Title):** ${s1Bullets.joinToString(" — ")}")
            }
            if (s2 != null && s2Bullets.isNotEmpty()) {
                appendLine("• **مرور محور دوم ($s2Title):** ${s2Bullets.joinToString(" — ")}")
            }
            cleanFormulas.take(3).forEachIndexed { idx, f ->
                val faIdx = BidiFormatter.toPersianDigits((idx + 1).toString())
                appendLine("• **قاعده و رابطهٔ کلیدی $faIdx:** $f")
            }
            appendLine("• **نکتهٔ تفکیک سریع:** در برخورد با سوالات «$lessonTitle»، ابتدا نشانه و ساختار مربوط به «$s1Title» را مشخص کنید و سپس حکم یا فرمول «$s2Title» را مرحله‌به‌مرحله بنویسید.")
        }.trim()

        val diagram = buildString {
            appendLine("محور مقایسه‌ای | نشانه، قاعده و کاربرد در حل سوال")
            if (s1Bullets.isNotEmpty()) {
                appendLine("$s1Title | ${s1Bullets.first()}")
            }
            if (s2 != null && s2Bullets.isNotEmpty()) {
                appendLine("$s2Title | ${s2Bullets.first()}")
            }
            cleanFormulas.firstOrNull()?.let { f ->
                appendLine("فرمول و قاعدهٔ محوری | $f")
            }
        }.trim()

        val trick = cleanFormulas.firstOrNull()?.let { "رمز جمع‌بندی ($lessonTitle): $it" }
            ?: "رمز جمع‌بندی: ابتدا تشخیص «$s1Title»، سپس اعمال قاعدهٔ «$s2Title»."

        return ZeroStep(
            stepNumber = stepNumber,
            title = "جمع‌بندی مفهومی و مقایسهٔ قواعد درس",
            simpleExplanation = processArabicText(explanation),
            visualDiagramText = processArabicText(diagram),
            memoryTrick = processArabicText(trick)
        )
    }

    private fun buildReconstructedExamWorkshopStep(
        stepNumber: Int,
        lesson: ZeroLesson,
        coreSteps: List<ZeroStep>,
        cleanFormulas: List<String>,
        cleanExamples: List<WorkedExample>
    ): ZeroStep {
        val s1Title = coreSteps.getOrNull(0)?.title ?: lesson.title
        val s2Title = coreSteps.getOrNull(1)?.title ?: lesson.title
        val primaryFormula = cleanFormulas.firstOrNull()
            ?: extractCleanSentences(coreSteps.firstOrNull()?.simpleExplanation.orEmpty(), 1).firstOrNull()
            ?: lesson.subtitle
        val firstEx = cleanExamples.firstOrNull()
        val trapText = firstEx?.commonTrapAlert?.takeIf { it.isNotBlank() && !hasTruncatedSyntheticText(it) }
            ?: lesson.examTraps.firstOrNull { it.isNotBlank() && !hasTruncatedSyntheticText(it) }
            ?: "به قیدهای صورت سوال (همواره، هیچ‌گاه، به جز، کدام نادرست است) و تفاوت «$s1Title» با «$s2Title» دقت ویژه داشته باشید."

        val explanation = buildString {
            appendLine("• **گام ۱ (کالبدشکافی صورت سوال):** زیر کلیدواژه‌های اصلی صورت سوال خط بکشید و مشخص کنید سوال مربوط به «$s1Title» است یا «$s2Title».")
            appendLine("• **گام ۲ (نوشتن قاعده برای نمرهٔ کامل امتحان نهایی):** در امتحان نهایی، نوشتن فرمول یا قاعدهٔ اصلی پیش از جواب نهایی الزامی است: $primaryFormula")
            if (firstEx != null) {
                appendLine("• **گام ۳ (الگوی استاندارد پاسخ‌گویی):** در سوالاتی مشابه «${firstEx.question}»، مراحل حل را خط‌به‌خط و بدون پرش ذهنی بنویسید.")
            } else {
                appendLine("• **گام ۳ (جایگذاری و نتیجه‌گیری مرحله‌به‌مرحله):** داده‌های مسئله را در رابطهٔ اصلی قرار داده و پس از ساده‌سازی، نتیجه را با واحد یا نقش دقیق بنویسید.")
            }
            appendLine("• **گام ۴ (تکنیک رد گزینه و پرهیز از دام طراح):** $trapText")
        }.trim()

        val diagram = buildString {
            appendLine("مرحلهٔ حل سوال | اقدام استاندارد در امتحان نهایی و کنکور")
            appendLine("۱. تشخیص کلیدواژه | شناسایی نشانهٔ «$s1Title» یا «$s2Title» در صورت سوال")
            appendLine("۲. قاعده‌نویسی | $primaryFormula")
            appendLine("۳. هوشیاری در برابر دام | $trapText")
        }.trim()

        return ZeroStep(
            stepNumber = stepNumber,
            title = "کارگاه حل سوال تشریحی امتحان نهایی و تکنیک تستی",
            simpleExplanation = processArabicText(explanation),
            visualDiagramText = processArabicText(diagram),
            memoryTrick = processArabicText("قانون نمرهٔ کامل در امتحان نهایی: تشخیص نشانه ⟵ نوشتن قاعده ⟵ جایگذاری و نتیجه‌گیری.")
        )
    }

    fun enrichLessonContent(lesson: ZeroLesson): ZeroLesson {
        val processed = processLesson(lesson)

        val enrichedFormulas = processed.goldenFormulas
            .map { it.replace("<u>", "").replace("</u>", "").replace(" ()", "").replace("()", "").trim() }
            .filterNot { it.startsWith("قاعده تفکیک دو بخش اصلی درس:") || hasTruncatedSyntheticText(it) }
            .ifEmpty {
                val s1 = processed.steps.firstOrNull()?.title ?: processed.title
                listOf("نکته کلیدی ${processed.title}: تمرکز بر مفهوم «$s1» و تشخیص کلیدواژه‌های اصلی درس در صورت سوال.")
            }

        // تفکیک گام‌های اصلی درس از گام‌های ساختگیِ بریده‌شده (گام ۳ و ۴ قدیمی)
        val rawCoreSteps = processed.steps.filterNot { step ->
            val exp = step.simpleExplanation
            step.title.startsWith("کالبدشکافی مفهومی") ||
                step.title.startsWith("کارگاه دست‌به‌قلم") ||
                exp.contains("قطب اول (") ||
                exp.contains("در این گام ابتدا کلیدواژهٔ اصلی مبحث") ||
                exp.contains("چطور مفاهیم گام ۱ و ۲ رو قاطی نکنیم") ||
                exp.contains("چطور سر جلسه دست‌به‌قلم بشیم") ||
                (exp.contains("ویژگی‌های «") && exp.contains("رو به «"))
        }.ifEmpty { processed.steps.take(2) }

        val cleanedCoreSteps = rawCoreSteps.mapIndexed { idx, step ->
            val cleanedTitle = step.title
                .replace("<u>", "")
                .replace("</u>", "")
                .replace(" ()", "")
                .replace("()", "")
                .trim()
            val cleanedExp = cleanStepExplanationText(step.simpleExplanation)
            val cleanedDiagram = cleanVisualDiagram(step.visualDiagramText, cleanedTitle, cleanedExp)
            val overlayDiagram = LessonDiagramOverlays.byLessonId[processed.id]?.get(idx + 1)
            val finalDiagram = if (overlayDiagram != null && cleanedDiagram.trim().length < 80) {
                processArabicText(overlayDiagram)
            } else {
                cleanedDiagram
            }
            val cleanedTrick = cleanMemoryTrickText(step.memoryTrick, cleanedTitle, cleanedExp)
            step.copy(
                stepNumber = idx + 1,
                title = cleanedTitle,
                simpleExplanation = cleanedExp,
                visualDiagramText = finalDiagram,
                memoryTrick = cleanedTrick
            )
        }

        // پاک‌سازی مثال‌های حل‌شده از مثال‌های ساختگیِ ناقص و بازسازی کامل آن‌ها
        val cleanGenuineExamples = processed.workedExamples.filterNot { ex ->
            ex.question.contains("تفاوت و رابطهٔ اصلی میان") ||
                ex.stepByStepSolution.contains("نشانه و حکم کلیدی عبارت است از:") ||
                hasTruncatedSyntheticText(ex.question) ||
                hasTruncatedSyntheticText(ex.stepByStepSolution)
        }.map { ex ->
            WorkedExample(
                question = ex.question.replace(" ()", "").replace("()", "").trim(),
                stepByStepSolution = ex.stepByStepSolution.replace(" ()", "").replace("()", "").trim(),
                commonTrapAlert = ex.commonTrapAlert.replace(" ()", "").replace("()", "").trim()
            )
        }

        val s1Title = cleanedCoreSteps.getOrNull(0)?.title ?: processed.title
        val s2Title = cleanedCoreSteps.getOrNull(1)?.title ?: s1Title
        val s1Summary = extractCleanSentences(cleanedCoreSteps.getOrNull(0)?.simpleExplanation.orEmpty(), 2)
            .joinToString(" ")
            .ifBlank { processed.subtitle }
        val s2Summary = extractCleanSentences(cleanedCoreSteps.getOrNull(1)?.simpleExplanation.orEmpty(), 2)
            .joinToString(" ")
            .ifBlank { enrichedFormulas.firstOrNull().orEmpty() }

        val reconstructedSecondExample = WorkedExample(
            question = processArabicText(
                if (cleanedCoreSteps.size >= 2 && s1Title != s2Title) {
                    "سوال تشریحی امتحان نهایی و تستی: در مبحث «${processed.title}»، تفاوت و نحوهٔ تشخیص «$s1Title» و «$s2Title» را با ذکر قاعدهٔ اصلی توضیح دهید."
                } else {
                    "سوال تشریحی امتحان نهایی و تستی: مهم‌ترین قاعده و روش تشخیص در مبحث «${processed.title}» چیست؟"
                }
            ),
            stepByStepSolution = processArabicText(
                buildString {
                    appendLine("• گام اول (بررسی $s1Title): $s1Summary")
                    if (cleanedCoreSteps.size >= 2 && s2Summary.isNotBlank() && s2Summary != s1Summary) {
                        appendLine("• گام دوم (بررسی $s2Title): $s2Summary")
                    }
                    enrichedFormulas.firstOrNull()?.let { f ->
                        appendLine("• گام سوم (قاعده و فرمول کلیدی): $f")
                    }
                }.trim()
            ),
            commonTrapAlert = processArabicText(
                "دام پرتکرار طراح: خلط کردن نشانه‌های «$s1Title» با «$s2Title» یا بی‌توجهی به قیدهای منفی و استثناها در صورت سوال."
            )
        )

        val finalExamples = buildList {
            addAll(cleanGenuineExamples)
            if (size < 2) {
                add(reconstructedSecondExample)
            }
            if (size < 2 && processed.miniCheck.question.isNotBlank() && processed.miniCheck.options.isNotEmpty()) {
                val correctOpt = processed.miniCheck.options.getOrElse(processed.miniCheck.correctIndex) {
                    processed.miniCheck.options.first()
                }
                add(
                    WorkedExample(
                        question = processArabicText("نمونه تست کاربردی: ${processed.miniCheck.question}"),
                        stepByStepSolution = processArabicText(
                            "• گزینهٔ صحیح: «$correctOpt»\n• تحلیل و استدلال: ${processed.miniCheck.explanation}"
                        ),
                        commonTrapAlert = processArabicText("همیشه پیش از انتخاب گزینه، تمام شروط قاعدهٔ اصلی درس را در صورت سوال بررسی کنید.")
                    )
                )
            }
        }

        // اگر درس کمتر از ۴ گام دارد (یا گام‌های ۳ و ۴ ساختگیِ قبلی حذف شده‌اند)، گام‌های ۳ و ۴ کامل و استاندارد را اضافه کن
        val finalSteps = buildList {
            addAll(cleanedCoreSteps)
            if (size < 3) {
                add(
                    buildReconstructedComparisonStep(
                        stepNumber = size + 1,
                        lessonTitle = processed.title,
                        coreSteps = cleanedCoreSteps,
                        cleanFormulas = enrichedFormulas
                    )
                )
            }
            if (size < 4) {
                add(
                    buildReconstructedExamWorkshopStep(
                        stepNumber = size + 1,
                        lesson = processed,
                        coreSteps = cleanedCoreSteps,
                        cleanFormulas = enrichedFormulas,
                        cleanExamples = finalExamples
                    )
                )
            }
        }

        val enrichedTraps = (processed.examTraps.map { processArabicText(it.trim()) } +
            finalExamples.map { it.commonTrapAlert.trim() })
            .filter { it.isNotBlank() && !hasTruncatedSyntheticText(it) }
            .distinct()

        val enrichedKeyPoints = (processed.keyPoints.map { processArabicText(it.trim()) } + enrichedFormulas)
            .filter { it.isNotBlank() && !hasTruncatedSyntheticText(it) }
            .distinct()

        val enrichedGlossary = processed.glossary
            .filter { it.term.isNotBlank() && it.meaning.isNotBlank() && !hasTruncatedSyntheticText(it.meaning) }
            .ifEmpty {
                cleanedCoreSteps.mapNotNull { st ->
                    val firstSent = extractCleanSentences(st.simpleExplanation, 1).firstOrNull()
                    if (st.title.isNotBlank() && firstSent != null) {
                        com.example.data.curriculum.GlossaryItem(
                            term = st.title,
                            meaning = firstSent
                        )
                    } else null
                }
            }

        return processed.copy(
            steps = finalSteps,
            goldenFormulas = enrichedFormulas,
            workedExamples = finalExamples,
            keyPoints = enrichedKeyPoints,
            examTraps = enrichedTraps,
            glossary = enrichedGlossary
        )
    }

    fun processFlashcard(card: FlashcardItem): FlashcardItem = card.copy(
        categoryTag = processArabicText(card.categoryTag),
        frontQuestion = processArabicText(card.frontQuestion),
        backAnswer = processArabicText(card.backAnswer),
        memoryHook = processArabicText(card.memoryHook)
    )

    fun processQuizQuestion(q: QuizQuestionItem): QuizQuestionItem = q.copy(
        difficultyTag = processArabicText(q.difficultyTag),
        questionText = processArabicText(q.questionText),
        options = q.options.map { processArabicText(it) },
        zeroLevelSolution = processArabicText(q.zeroLevelSolution),
        shortcutTechnique = processArabicText(q.shortcutTechnique)
    )
}
