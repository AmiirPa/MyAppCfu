package com.example.ui.components

/**
 * نمایش ریاضی در شکل‌ها و متن‌های کوتاه (فقط نمایش؛ دادهٔ ذخیره‌شده دست نمی‌خورد):
 *  - رقم‌های لاتین داخل عبارت ریاضی ← رقم فارسی (۰۱۲۳۴۵۶۷۸۹)، ممیز بین دو رقم ← «٫»؛
 *  - منفیِ واقعی (یک‌تایی/دوتایی) ← «−» (U+2212)، سمت چپ رقم مثل کتاب: «−۲»؛
 *  - عبارت ریاضی در جزیرهٔ چپ‌به‌راست (LRI…PDI) به ترتیب کتاب: «x > −۲»؛ متن فارسی اطرافش راست‌به‌چپ می‌ماند.
 * متن انگلیسی (کلمهٔ لاتین دوحرفی یا بیشتر، جز نام تابع‌ها) و متن عربی/فارسی بیرون از جزیره‌ها همان‌طور می‌ماند.
 */
object MathDisplay {
    const val LRI = '\u2066'
    const val PDI = '\u2069'
    private val FN = setOf("sin", "cos", "tan", "cot", "log", "ln", "max", "min", "lim", "mod")
    private val FA = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    private fun isPersianLetter(c: Char): Boolean {
        if (c in '\u06F0'..'\u06F9' || c in '\u0660'..'\u0669') return false
        return c in '\u0600'..'\u06FF' || c in '\u0750'..'\u077F' || c in '\uFB50'..'\uFDFF' || c in '\uFE70'..'\uFEFF'
    }

    private fun isLatin(c: Char) = c in 'a'..'z' || c in 'A'..'Z'

    /** همهٔ تکه‌های لاتین یک‌حرفی (متغیر) یا نام تابع‌اند؟ (پس انگلیسی نیست) */
    fun latinIsMathOnly(s: String): Boolean {
        var i = 0
        while (i < s.length) {
            if (isLatin(s[i])) {
                var j = i
                while (j < s.length && isLatin(s[j])) j++
                val w = s.substring(i, j)
                if (w.length > 1 && w.lowercase() !in FN) return false
                i = j
            } else i++
        }
        return true
    }

    fun hasMathSignal(s: String): Boolean =
        s.any { it in '0'..'9' || it in '۰'..'۹' || it in "=+−×÷<>≤≥√²³" }

    /** رقم لاتین ← فارسی؛ «.» بین دو رقم ← «٫». */
    fun persianDigits(s: String): String {
        val sb = StringBuilder(s.length)
        for ((i, c) in s.withIndex()) {
            when {
                c in '0'..'9' -> sb.append(FA[c - '0'])
                c == '.' && i > 0 && i + 1 < s.length && s[i - 1].isDigitAny() && s[i + 1].isDigitAny() -> sb.append('٫')
                else -> sb.append(c)
            }
        }
        return sb.toString()
    }

    private fun Char.isDigitAny() = this in '0'..'9' || this in '۰'..'۹'

    /** آیا این متن یک عبارت ریاضیِ بی‌حرف فارسی است (برای جهت چپ‌به‌راست)؟ */
    fun isPureMath(s: String): Boolean =
        s.isNotBlank() && s.none { isPersianLetter(it) } && hasMathSignal(s) && latinIsMathOnly(s)

    /** متن یک برچسب شکل یا جملهٔ کوتاه برای نمایش. */
    fun forDisplay(s: String): String {
        if (s.isBlank() || !hasMathSignal(s) && s.none { it == '-' }) return s
        if (s.any { it == LRI || it == PDI || it == '\u202D' || it == '\u202E' }) return s
        if (s.none { isPersianLetter(it) }) {
            if (!latinIsMathOnly(s)) return s // انگلیسی
            return LRI + persianDigits(com.example.ui.math.ProseMathTokenizer.normalizeMinus(s)) + PDI
        }
        val iso = MathRunIsolator.isolate(s, normalizeMinus = true)
        if (iso.none { it == LRI }) return iso
        // رقم‌ها فقط داخل جزیره‌های ریاضی فارسی می‌شوند
        val sb = StringBuilder(iso.length)
        var i = 0
        while (i < iso.length) {
            val c = iso[i]
            if (c == LRI) {
                val e = iso.indexOf(PDI, i + 1).let { if (it < 0) iso.length else it }
                val inner = iso.substring(i + 1, e)
                sb.append(LRI).append(if (latinIsMathOnly(inner)) persianDigits(inner) else inner)
                if (e < iso.length) sb.append(PDI)
                i = e + 1
            } else { sb.append(c); i++ }
        }
        return sb.toString()
    }

    /** برای آزمون: متن نمایشی را به شکل مقایسه‌پذیر برمی‌گرداند (کنترل‌های دوجهتی، رقم فارسی، «−» و «٫»). */
    fun comparable(s: String): String = buildString {
        for (c in s) when (c) {
            '\u2066', '\u2067', '\u2068', '\u2069', '\u202A', '\u202B', '\u202C', '\u202D', '\u202E', '\u200E', '\u200F', '\u2060' -> Unit
            in '۰'..'۹' -> append('0' + (c - '۰'))
            '−', '–' -> append('-')
            '٫' -> append('.')
            else -> append(c)
        }
    }

    /** فقط عدد (رقم، فاصله، ممیز، ویرگول)؛ این‌ها جهت ندارند و باید مثل متن فارسی راست‌چین باشند. */
    fun isDigitsOnly(s: String): Boolean {
        val t = s.trim()
        return t.isNotEmpty() && t.any { it.isDigitAny() } &&
            t.all { it.isDigitAny() || it == ' ' || it == '٫' || it == '.' || it == ',' || it == '،' || it in '\u2066'..'\u2069' || it == '\u2060' }
    }

    /** پاراگراف چپ‌به‌راست؟ (انگلیسی یا فرمول لاتین؛ عددِ تنها راست‌به‌چپ است) */
    fun isLtrParagraph(s: String): Boolean =
        BidiFormatter.isPredominantlyLtrFormulaOrEnglish(s) && !isDigitsOnly(s)
}
