package com.example.ui.calm.reading

/*
 * تشخیص «تکه‌های عربی» داخل متن (منطق خالص، قابل آزمون روی JVM).
 * فارسی و عربی یک خط مشترک دارند؛ برای اینکه فونت عربی فقط روی عربی بنشیند و قلم فارسی
 * برنامه هرگز عوض نشود، یک کلمه «عربی» است اگر:
 *   • حرکت (فتحه، کسره، ضمه، تنوین، سکون، تشدید، الف خنجری) داشته باشد، یا
 *   • حرف مخصوص عربی داشته باشد (ة ي ك ى إ ٱ؛ همزه‌های أ ؤ ئ چون در فارسی هم هستند، به‌تنهایی کافی نیستند) — و در هر دو حالت حرف ویژهٔ فارسی (پ چ ژ گ) نداشته باشد.
 * کلمه‌های عربیِ پشت‌سرهم (با فاصله یا نشانهٔ کوتاه) یک تکه می‌شوند؛ یک کلمهٔ کوتاه بی‌نشانه
 * (مثل «في»، «و»، «من») که بین دو کلمهٔ عربی افتاده هم جزو همان عبارت حساب می‌شود.
 * تکهٔ داخل ﴿ … ﴾ «آیه» است تا بتوان قلم قرآنی را رویش گذاشت.
 */

data class ArabicRun(val start: Int, val end: Int, val isVerse: Boolean) {
    val range: IntRange get() = start until end
}

object ArabicScript {

    fun isHarakat(c: Char): Boolean = c in '\u064B'..'\u0652' || c == '\u0670'

    /** حرف خط عربی/فارسی (بدون حرکات). */
    fun isArabicScriptLetter(c: Char): Boolean =
        c in '\u0621'..'\u064A' || c in '\u0671'..'\u06D3' || c == '\u0640' || c in '\u06FA'..'\u06FF'

    // «أ ؤ ئ» عمداً نیستند: در فارسی هم زیادند (قرائت، مسئله، رئیس، مؤثر، تأثیر)
    private const val ARABIC_ONLY = "ةيكىإٱ"
    private const val PERSIAN_ONLY = "پچژگ"
    private const val GAP = " \u00A0،؛؟.!:«»()[]-–\u200F\u200E"

    private fun isWordChar(c: Char) = isArabicScriptLetter(c) || isHarakat(c) || c == '\u200C'

    /** کلمه حرف مخصوص عربی دارد و حرف ویژهٔ فارسی ندارد. */
    fun isArabicOnlyWord(w: String): Boolean =
        w.any { it in ARABIC_ONLY } && w.none { it in PERSIAN_ONLY }

    /** نوع یک کلمه برای تشخیص: قطعاً عربی، عربیِ احتمالی (یک حرکت)، پلِ کوتاه بی‌نشانه، یا فارسی/نامربوط. */
    internal enum class Kind { NONE, BRIDGE, WEAK, STRONG }

    internal fun kindOf(w: String): Kind {
        if (w.any { it in PERSIAN_ONLY }) return Kind.NONE
        val letters = w.count { isArabicScriptLetter(it) }
        if (letters == 0) return Kind.NONE
        val marks = w.count { isHarakat(it) }
        // یک حرکتِ تنها (مثل «دَر»، «سَ» برای تلفظ فارسی) به‌تنهایی کافی نیست؛ عربیِ حرکت‌دار معمولاً دست‌کم دو حرکت دارد
        if (marks >= 2 || w.any { it in ARABIC_ONLY }) return Kind.STRONG
        if (marks == 1) return Kind.WEAK
        return if (w.length <= 3) Kind.BRIDGE else Kind.NONE
    }

    /**
     * تکه‌های عربی [text]، مرتب و بی‌هم‌پوشانی.
     * ریشهٔ ناهماهنگی فونت (۱۴۰۵/۰۹): تشخیص کلمه‌به‌کلمه بود؛ در «ذاکَ هُوَ اللّٰهُ» (با «ک» فارسی و یک حرکت) یا
     * «الْفِعلُ الْماضی» فقط بخشی از عبارت قلم عربی می‌گرفت. حالا «زنجیره»ٔ کلمه‌های پشت‌سرهم (با فاصلهٔ کوتاه) که
     * دست‌کم یک کلمهٔ قطعاً عربی دارد، همهٔ کلمه‌های یک‌حرکتی‌اش را هم عربی می‌کند؛ پس یک عبارت عربی همیشه یک قلم دارد.
     * کلمهٔ کوتاه بی‌نشانه (مثل «في»، «و»، «نا») فقط وقتی جزو عبارت است که بین دو کلمهٔ عربی افتاده باشد.
     */
    fun runs(text: String): List<ArabicRun> {
        data class W(val s: Int, val e: Int, val kind: Kind)
        val words = ArrayList<W>()
        var i = 0
        val n = text.length
        while (i < n) {
            if (isWordChar(text[i]) && text[i] != '\u200C') {
                val s = i
                while (i < n && isWordChar(text[i])) i++
                words.add(W(s, i, kindOf(text.substring(s, i))))
            } else i++
        }
        if (words.isEmpty()) return emptyList()
        val arabic = BooleanArray(words.size) { words[it].kind == Kind.STRONG }
        // زنجیره‌ها: کلمه‌های غیر NONE که فاصلهٔ بینشان کوتاه است
        var a = 0
        while (a < words.size) {
            if (words[a].kind == Kind.NONE) { a++; continue }
            var b = a
            while (b + 1 < words.size && words[b + 1].kind != Kind.NONE && gapOk(text, words[b].e, words[b + 1].s)) b++
            if ((a..b).any { words[it].kind == Kind.STRONG }) {
                for (k in a..b) if (words[k].kind == Kind.WEAK) arabic[k] = true
                for (k in a..b) if (words[k].kind == Kind.BRIDGE &&
                    (a until k).any { arabic[it] } && (k + 1..b).any { arabic[it] }) arabic[k] = true
            }
            a = b + 1
        }
        val out = ArrayList<ArabicRun>()
        var curS = -1
        var curE = -1
        for (k in words.indices) {
            if (!arabic[k]) continue
            val w = words[k]
            if (curS >= 0 && gapOk(text, curE, w.s)) {
                curE = w.e
            } else {
                if (curS >= 0) out.add(ArabicRun(curS, curE, insideVerse(text, curS, curE)))
                curS = w.s; curE = w.e
            }
        }
        if (curS >= 0) out.add(ArabicRun(curS, curE, insideVerse(text, curS, curE)))
        return out
    }

    private fun gapOk(text: String, from: Int, to: Int): Boolean {
        if (to < from) return false
        val gap = text.substring(from, to)
        return gap.length <= 3 && gap.all { it in GAP }
    }

    private fun insideVerse(text: String, s: Int, e: Int): Boolean {
        val open = text.lastIndexOf('﴿', s)
        if (open < 0) return false
        val closeBefore = text.lastIndexOf('﴾', s)
        if (closeBefore > open) return false
        val close = text.indexOf('﴾', e)
        return close >= 0
    }

    /** نشانه‌هایی که فقط در عربی‌اند (ي و ك عمداً نیستند: در متن فارسی گاهی اشتباهی تایپ می‌شوند). */
    private const val STRONG_ARABIC = "ةىإٱ"

    /**
     * تکه‌هایی که فونت عربی می‌گیرند. strict=false همان [runs] است (متن درس).
     * strict=true برای متن‌های عمومی: تکه باید آیه باشد، یا حرکت یا حرف قطعاً عربی داشته باشد؛
     * تکهٔ فقط با «ي/ك» فقط وقتی پذیرفته است که در کل متن «ی/ک» فارسی نیامده باشد (یعنی خود متن عربی است).
     */
    fun fontRuns(text: String, strict: Boolean = true): List<ArabicRun> {
        val all = runs(text)
        if (!strict || all.isEmpty()) return all
        val persianText = text.any { it == '\u06CC' || it == '\u06A9' }
        return all.filter { r ->
            r.isVerse || !persianText || ((r.start until r.end).count { i -> isHarakat(text[i]) } >= 2 || (r.start until r.end).any { i -> text[i] in STRONG_ARABIC })
        }
    }

    /** آیا متن دست‌کم یک تکهٔ عربی دارد؟ */
    fun hasArabic(text: String): Boolean = runs(text).isNotEmpty()
}
