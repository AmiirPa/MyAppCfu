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

    private fun isArabicWord(w: String): Boolean {
        if (w.any { it in PERSIAN_ONLY }) return false
        val letters = w.count { isArabicScriptLetter(it) }
        if (letters == 0) return false
        // یک حرکتِ تنها (مثل «دَر»، «سَ» برای تلفظ فارسی) کافی نیست؛ عربیِ حرکت‌دار معمولاً دست‌کم دو حرکت دارد
        return w.count { isHarakat(it) } >= 2 || w.any { it in ARABIC_ONLY }
    }

    /** تکه‌های عربی [text]، مرتب و بی‌هم‌پوشانی. */
    fun runs(text: String): List<ArabicRun> {
        data class W(val s: Int, val e: Int, val arabic: Boolean)
        val words = ArrayList<W>()
        var i = 0
        val n = text.length
        while (i < n) {
            if (isWordChar(text[i]) && text[i] != '\u200C') {
                val s = i
                while (i < n && isWordChar(text[i])) i++
                words.add(W(s, i, isArabicWord(text.substring(s, i))))
            } else i++
        }
        if (words.isEmpty()) return emptyList()
        // پل: کلمهٔ کوتاه بی‌نشانه (≤ ۳ حرف، بدون حرف فارسی) بین دو کلمهٔ عربی
        val arabic = BooleanArray(words.size) { words[it].arabic }
        // یک‌دستی عبارت: تا وقتی چیزی عوض می‌شود، همسایه‌های عبارت عربی را به آن بچسبان تا یک عبارت
        // (مثل «ذاکَ هُوَ اللّهُ» یا «تُ، نا، تَ، تِ، تُما») نیمی با قلم فارسی و نیمی با قلم عربی نوشته نشود.
        // «نرم»: کلمهٔ دارای حرکت (حتی یک حرکت)، جز کسرهٔ اضافهٔ فارسی در آخر کلمه («فاعلِ»)
        val soft = BooleanArray(words.size) { k ->
            val w = text.substring(words[k].s, words[k].e)
            val h = w.count { isHarakat(it) }
            w.none { it in PERSIAN_ONLY } && h >= 1 && !(h == 1 && w.last() == '\u0650')
        }
        fun near(a: Int, b: Int) = gapOk(text, words[a].e, words[b].s)
        // اصطلاح عربیِ تک‌حرکتی که تنها آمده (گزینهٔ تست، چیپ واژه‌نامه: «فاعِل»، «غائِب») یا تنها داخل «»:
        // عربی است، مگر تکهٔ تلفظ فارسی با خط تیره باشد («سَ-لام»، «ما-دَر»)
        for (k in words.indices) {
            if (arabic[k] || !soft[k]) continue
            val s = words[k].s
            val e = words[k].e
            val hyphen = (s > 0 && text[s - 1] == '-') || (e < text.length && text[e] == '-')
            if (hyphen) continue
            val alone = text.substring(0, s).isBlank() && text.substring(e).isBlank()
            val quoted = text.substring(0, s).trimEnd().endsWith('«') && text.substring(e).trimStart().startsWith('»')
            if (alone || quoted) arabic[k] = true
        }
        var changed = true
        while (changed) {
            changed = false
            for (k in words.indices) {
                if (arabic[k]) continue
                val w = text.substring(words[k].s, words[k].e)
                if (w.any { it in PERSIAN_ONLY }) continue
                val leftA = k > 0 && arabic[k - 1] && near(k - 1, k)
                val rightA = k < words.size - 1 && arabic[k + 1] && near(k, k + 1)
                val leftS = k > 0 && (arabic[k - 1] || soft[k - 1]) && near(k - 1, k)
                val rightS = k < words.size - 1 && (arabic[k + 1] || soft[k + 1]) && near(k, k + 1)
                // ۱) کلمهٔ حرکت‌دار کنار عبارت عربی
                val marked = soft[k] && (leftA || rightA)
                // ۲) کلمهٔ کوتاه بی‌نشانه (≤ ۳ حرف) بین دو کلمهٔ عربی/حرکت‌دار که دست‌کم یکی عربی است
                val bridge = w.length <= 3 && leftS && rightS && (leftA || rightA)
                if (marked || bridge) { arabic[k] = true; changed = true }
            }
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
            r.isVerse || !persianText || ((r.start until r.end).count { i -> isHarakat(text[i]) } >= 2 || (r.start until r.end).any { i -> text[i] in STRONG_ARABIC }) ||
                isQuotedOrAloneTerm(text, r)
        }
    }

    /** اصطلاح عربیِ حرکت‌دار که تنها آمده یا تنها داخل «» است (نه کلمهٔ فارسی با «ي/ك» بی‌حرکت). */
    private fun isQuotedOrAloneTerm(text: String, r: ArabicRun): Boolean {
        if ((r.start until r.end).none { i -> isHarakat(text[i]) }) return false
        val before = text.substring(0, r.start)
        val after = text.substring(r.end)
        return (before.isBlank() && after.isBlank()) || (before.trimEnd().endsWith('«') && after.trimStart().startsWith('»'))
    }

    /** آیا متن دست‌کم یک تکهٔ عربی دارد؟ */
    fun hasArabic(text: String): Boolean = runs(text).isNotEmpty()
}
