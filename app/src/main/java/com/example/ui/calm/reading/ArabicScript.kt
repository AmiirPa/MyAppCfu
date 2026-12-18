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

    /**
     * نشانه‌های ترکیبی که باید به حرف پیش از خود بچسبند (حرکات، تنوین، تشدید، سکون، مدّ و همزهٔ بالا/پایین،
     * الف خنجری و نشانه‌های قرآنی). هیچ مرز سبکی نباید بین حرف و این نشانه‌ها بیفتد.
     */
    fun isCombiningMark(c: Char): Boolean = c in '\u064B'..'\u065F' || c == '\u0670' || c in '\u06D6'..'\u06ED' || c in '\u0610'..'\u061A'

    /** حرکت‌های «عربی‌ساز» (فتحه تا سکون، تنوین، تشدید، الف خنجری) — همزهٔ بالای «ـهٔ» فارسی جزوشان نیست. */
    fun isHarakat(c: Char): Boolean = c in '\u064B'..'\u0652' || c == '\u0670'

    /**
     * هر نشانهٔ ترکیبی خط عربی (حرکات، همزهٔ بالا/پایین «ٔ ٕ»، مد «ٓ»، نشانه‌های قرآنی).
     * این‌ها همیشه جزو کلمهٔ حرف پیش از خودشان‌اند تا مرز قلم/اندازه هرگز بین حرف و نشانه‌اش نیفتد
     * (وگرنه نشانه با قلم دیگری جدا از حرف کشیده می‌شود و پیوستگی حروف می‌شکند).
     */
    fun isCombiningMark(c: Char): Boolean =
        c in '\u0610'..'\u061A' || c in '\u064B'..'\u065F' || c == '\u0670' ||
            c in '\u06D6'..'\u06DC' || c in '\u06DF'..'\u06E4' || c in '\u06E7'..'\u06E8' || c in '\u06EA'..'\u06ED'

    /** حرف خط عربی/فارسی (بدون حرکات). */
    fun isArabicScriptLetter(c: Char): Boolean =
        c in '\u0621'..'\u064A' || c in '\u0671'..'\u06D3' || c == '\u0640' || c in '\u06FA'..'\u06FF'

    // «أ ؤ ئ» عمداً نیستند: در فارسی هم زیادند (قرائت، مسئله، رئیس، مؤثر، تأثیر)
    private const val ARABIC_ONLY = "ةيكىإٱ"
    private const val PERSIAN_ONLY = "پچژگ"
    /** فاصله‌ها و نشانه‌های کوتاهی که دو کلمهٔ عربی را در یک «عبارت» نگه می‌دارند (یک قلم برای کل عبارت). */
    private const val GAP = " \u00A0،؛؟.!:«»()[]-–\u200F\u200E=+↔⟷/×,⟵←→…"

    private fun isWordChar(c: Char) = isArabicScriptLetter(c) || isCombiningMark(c) || c == '\u200C'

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
            // تنوین نصبِ قیدهای فارسی («مثلاً»، «کاملاً») هم حساب نیست، مگر نمونهٔ نشانه با «ـ» باشد («ـً»)
            w.none { it in PERSIAN_ONLY } && h >= 1 && !(h == 1 && w.last() == '\u0650') &&
                !(h == 1 && '\u064B' in w && '\u0640' !in w)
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
            val before = text.substring(0, s).trimEnd()
            val after = text.substring(e).trimStart()
            val alone = before.isEmpty() && after.isEmpty()
            val quoted = (before.endsWith('«') && after.startsWith('»')) || (before.endsWith('(') && after.startsWith(')'))
            if (alone || quoted || isStrongSingle(text.substring(s, e))) arabic[k] = true
        }
        var changed = true
        while (changed) {
            changed = false
            for (k in words.indices) {
                if (arabic[k]) continue
                val w = text.substring(words[k].s, words[k].e)
                if (w.any { it in PERSIAN_ONLY } || w in PERSIAN_STOP) continue
                val leftA = k > 0 && arabic[k - 1] && near(k - 1, k)
                val rightA = k < words.size - 1 && arabic[k + 1] && near(k, k + 1)
                val leftS = k > 0 && (arabic[k - 1] || soft[k - 1]) && near(k - 1, k)
                val rightS = k < words.size - 1 && (arabic[k + 1] || soft[k + 1]) && near(k, k + 1)
                // ۱) کلمهٔ حرکت‌دار کنار عبارت عربی
                val marked = soft[k] && (leftA || rightA)
                // ۲) ذرّهٔ کوتاه بی‌نشانه (≤ ۲ حرف: «في»، «من»، «لا») بین دو کلمهٔ عربی، یا بین عربی و حرکت‌دار؛
                //    کلمهٔ فارسیِ سه‌حرفی مثل «خبر»، «فعل»، «مثل» میان دو کلمهٔ عربی فارسی می‌ماند
                val bridge = w.length <= 2 && leftS && rightS && (leftA || rightA)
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

    /** واژه‌های دستوری فارسی که هرگز به عبارت عربیِ کنارشان نمی‌چسبند. */
    private val PERSIAN_STOP = setOf("در", "را", "با", "از", "که", "است", "تا", "بر", "به", "هم", "نه", "این", "آن", "اگر", "یک", "دو", "سه")

    // ذرّه‌ها و اصطلاح‌های پرکاربرد عربی که در متن فارسی با یک حرکت می‌آیند
    private val ARABIC_SINGLE_TERMS = setOf(
        "لَن", "لَم", "قَد", "ربّ", "لعلّ", "اللّه", "حتّی", "هُما", "هُم", "أَنا", "مِن", "مَع", "فِی", "قُل", "هٰذا",
        "فاعِل", "مَفعول", "کاتِب", "عالِم", "ناصِر", "ناقِص", "واحِد", "مَکتوب", "مِفتاح", "یُساوی", "نَعلم", "تَرانی"
    )

    /**
     * کلمهٔ تک‌حرکتی که بی‌شک عربی است: آخرش فتحه/ضمه/تنوین رفع و جر دارد (فارسی هرگز ندارد: «کانَ»، «قالَ»)،
     * سکون دارد، همزهٔ حرکت‌دار دارد («أَنا»)، نمونهٔ پسوند/پیشوند با «ـ» است («لِـ»، «ـً»)،
     * «الـ» با حرکت دارد («النّاس»)، یا از اصطلاح‌های شناخته‌شده است.
     */
    private fun isStrongSingle(w: String): Boolean {
        val core = w.trim('\u0640')
        if (core.isEmpty()) return false
        if (core != w) return true
        if ('\u0652' in w) return true
        for (j in 0 until w.length - 1) if (w[j] in "أإؤ" && isHarakat(w[j + 1])) return true
        if (w.startsWith("ال") && w.length > 3) return true
        if (w in ARABIC_SINGLE_TERMS) return true
        return core.last() in "\u064E\u064F\u064C\u064D"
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
            r.isVerse || !persianText || (r.start until r.end).any { i -> isHarakat(text[i]) } || (r.start until r.end).any { i -> text[i] in STRONG_ARABIC }
        }
    }

    /**
     * بازهٔ [start, end) را طوری گسترش می‌دهد که هیچ مرز سبکی (رنگ، وزن، قلم) بین حرف و نشانه‌های ترکیبی‌اش
     * نیفتد: نشانه‌های پس از end جزو بازه می‌شوند و اگر start روی نشانه باشد، حرف پیش از آن هم می‌آید.
     */
    fun expandOverMarks(text: CharSequence, start: Int, end: Int): Pair<Int, Int> {
        var s = start.coerceIn(0, text.length)
        var e = end.coerceIn(s, text.length)
        while (s > 0 && s < text.length && isCombiningMark(text[s])) s--
        while (e < text.length && isCombiningMark(text[e])) e++
        return s to e
    }

    /**
     * کلمه‌هایی (حروف خط عربی/فارسی + نشانه‌ها) که دست‌کم یک نشانهٔ ترکیبی دارند، مثل «بَ» یا «بِ» در برچسب شکل‌ها.
     * هر بازه کل کلمه است، پس مرزش هرگز بین حرف و نشانه نمی‌افتد.
     */
    fun markedWordRanges(text: String): List<IntRange> {
        val out = ArrayList<IntRange>()
        var i = 0
        val n = text.length
        while (i < n) {
            if (isWordChar(text[i]) && text[i] != '\u200C') {
                val s = i
                var marks = false
                while (i < n && isWordChar(text[i])) { if (isCombiningMark(text[i])) marks = true; i++ }
                if (marks) out.add(s until i)
            } else i++
        }
        return out
    }
     * بازهٔ [start, end) را طوری گسترش می‌دهد که هرگز وسط یک کلمه یا بین حرف و حرکتش نیفتد:
     * شروع به ابتدای حرف پایه برمی‌گردد و پایان تا آخرین نشانهٔ ترکیبی (و کشیدهٔ «ـ») جلو می‌رود.
     */
    fun safeRange(text: String, start: Int, end: Int): Pair<Int, Int> {
        var s = start.coerceIn(0, text.length)
        var e = end.coerceIn(s, text.length)
        while (s > 0 && s < text.length && isCombiningMark(text[s])) s--
        while (e < text.length && (isCombiningMark(text[e]) || text[e] == '\u0640')) e++
        return s to e
    }

    /** حروف فارسی که «امیری قرآن» ندارد؛ آیه‌ای که یکی از این‌ها را دارد با قلم عادی عربی نوشته می‌شود تا کلمه نشکند. */
    private const val NOT_IN_QURAN_FONT = "\u06A9\u06AF\u067E\u0686\u0698"

    fun verseNeedsRegularFont(text: String, r: ArabicRun): Boolean =
        (r.start until r.end.coerceAtMost(text.length)).any { text[it] in NOT_IN_QURAN_FONT }

    /** آیا متن دست‌کم یک تکهٔ عربی دارد؟ */
    fun hasArabic(text: String): Boolean = runs(text).isNotEmpty()
}
