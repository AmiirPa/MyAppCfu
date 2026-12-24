package ir.konkur.engine

import java.time.DayOfWeek

/**
 * Central Persian formatter. Every number/date/time shown anywhere (app, notifications, widgets) goes through here.
 *  - digits are always Persian, except inside Latin-script runs (English lesson titles such as "Lesson 1: ...")
 *  - clocks are wrapped in LTR isolates so "۲۱:۲۷ تا ۲۱:۴۷" reads correctly inside RTL text
 */
object Fa {
    private const val FA_DIGITS = "۰۱۲۳۴۵۶۷۸۹"
    private const val AR_DIGITS = "٠١٢٣٤٥٦٧٨٩"

    /** Unicode bidi isolates */
    const val LRI = '\u2066'
    const val RLI = '\u2067'
    const val FSI = '\u2068'
    const val PDI = '\u2069'
    const val RLM = '\u200F'

    val MONTHS = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    /**
     * v9: «اعداد فارسی / اعداد انگلیسی» (AppPrefs.englishDigits, default Persian). Every number the app writes goes
     * through [digits] / [text] / [out]; the app sets this once at start and on every change of the setting.
     */
    @Volatile @JvmStatic var englishDigits: Boolean = false

    /** a finished string as the user sees it: in English-digit mode every Persian/Arabic digit becomes Latin */
    fun out(s: String?): String = if (s == null) "" else if (englishDigits) latinDigits(s) else s

    /** Converts every Latin/Arabic digit to Persian (use for numbers we generate); Latin in English-digit mode. */
    fun digits(s: String): String = if (englishDigits) latinDigits(s) else persianDigits(s)
    fun persianDigits(s: String): String = buildString(s.length) {
        for (c in s) append(
            when (c) {
                in '0'..'9' -> FA_DIGITS[c - '0']
                in AR_DIGITS -> FA_DIGITS[AR_DIGITS.indexOf(c)]
                else -> c
            }
        )
    }

    fun digits(n: Number): String = digits(n.toString())
    /** Persian/Arabic-Indic digits → Latin */
    fun latinDigits(s: String): String = buildString(s.length) { for (c in s) append(when (c) { in '۰'..'۹' -> '0' + (c - '۰'); in '٠'..'٩' -> '0' + (c - '٠'); else -> c }) }

    private fun isLatinLetter(c: Char) = (c in 'a'..'z') || (c in 'A'..'Z')
    private fun isPersianLetter(c: Char) = c in '\u0600'..'\u06FF' && c !in FA_DIGITS && c !in AR_DIGITS || c in '\uFB50'..'\uFEFF'

    /**
     * Localizes digits in free text coming from data files: digits become Persian unless they belong to a
     * Latin-script run ("Lesson 1: Understanding People" stays as is, "انگلیسی (2)" becomes "انگلیسی (۲)").
     */
    fun text(s0: String?): String {
        if (s0.isNullOrEmpty()) return s0 ?: ""
        // v15.1 (F): no «لایتنر» jargon on any surface, also in text stored before ([PlainWords])
        val s = PlainWords.plain(s0)
        if (englishDigits) return latinDigits(s)
        val out = StringBuilder(s.length)
        for (i in s.indices) {
            val c = s[i]
            if (c in '0'..'9') {
                // nearest letter before (same "phrase": we stop at strong punctuation that separates scripts)
                var j = i - 1
                var before: Char? = null
                while (j >= 0) { val d = s[j]; if (d.isLetter()) { before = d; break }; if (d == '—' || d == '–' || d == '(' || d == '«' || d == '،') break; j-- }
                var k = i + 1
                var after: Char? = null
                while (k < s.length) { val d = s[k]; if (d.isLetter()) { after = d; break }; if (d == '—' || d == '–' || d == ')' || d == '»' || d == '،') break; k++ }
                val latin = (before != null && isLatinLetter(before)) || (before == null && after != null && isLatinLetter(after))
                out.append(if (latin) c else FA_DIGITS[c - '0'])
            } else if (c in AR_DIGITS) out.append(FA_DIGITS[AR_DIGITS.indexOf(c)]) else out.append(c)
        }
        return out.toString()
    }

    fun toLatinDigits(s: String): String = buildString(s.length) {
        for (c in s) {
            val i = FA_DIGITS.indexOf(c)
            val j = AR_DIGITS.indexOf(c)
            append(
                when {
                    i >= 0 -> '0' + i
                    j >= 0 -> '0' + j
                    else -> c
                }
            )
        }
    }

    fun weekday(d: DayOfWeek): String = when (d) {
        DayOfWeek.SATURDAY -> "شنبه"
        DayOfWeek.SUNDAY -> "یکشنبه"
        DayOfWeek.MONDAY -> "دوشنبه"
        DayOfWeek.TUESDAY -> "سه‌شنبه"
        DayOfWeek.WEDNESDAY -> "چهارشنبه"
        DayOfWeek.THURSDAY -> "پنجشنبه"
        DayOfWeek.FRIDAY -> "جمعه"
    }

    fun weekdayShort(d: DayOfWeek): String = when (d) {
        DayOfWeek.SATURDAY -> "ش"; DayOfWeek.SUNDAY -> "ی"; DayOfWeek.MONDAY -> "د"; DayOfWeek.TUESDAY -> "س"
        DayOfWeek.WEDNESDAY -> "چ"; DayOfWeek.THURSDAY -> "پ"; DayOfWeek.FRIDAY -> "ج"
    }

    /** Iranian week order starting from Saturday. */
    val WEEK: List<DayOfWeek> = listOf(
        DayOfWeek.SATURDAY, DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY
    )

    /** "۰۷:۳۰" (no isolate; use [clockIso] inside running text) */
    fun clock(minuteOfDay: Int): String {
        val m = ((minuteOfDay % 1440) + 1440) % 1440
        return digits("%02d:%02d".format(m / 60, m % 60))
    }

    /** Clock wrapped in a first-strong isolate (U+2068 … U+2069; digits only → left-to-right): safe inside RTL sentences,
     *  never swaps with the word next to it (MyAppCfu 2026-12-22: every time in a range is isolated this way). */
    fun clockIso(minuteOfDay: Int): String = "$FSI${clock(minuteOfDay)}$PDI"

    /** "۲۱:۲۷ تا ۲۱:۴۷" — start on the right in RTL text; never a dash between two times. */
    fun range(start: Int, end: Int): String = "${clockIso(start)} تا ${clockIso(end)}"

    fun clockSeconds(totalSeconds: Long): String {
        val s = totalSeconds.coerceAtLeast(0)
        val h = s / 3600; val m = (s % 3600) / 60; val sec = s % 60
        return "$FSI" + (if (h > 0) digits("%d:%02d:%02d".format(h, m, sec)) else digits("%02d:%02d".format(m, sec))) + "$PDI"
    }

    fun duration(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h == 0 -> "${digits(m)} دقیقه"
            m == 0 -> "${digits(h)} ساعت"
            else -> "${digits(h)} ساعت و ${digits(m)} دقیقه"
        }
    }

    /** compact: "۱ س ۲۰ د" */
    fun durationShort(minutes: Int): String {
        val h = minutes / 60; val m = minutes % 60
        return when { h == 0 -> "${digits(m)} د"; m == 0 -> "${digits(h)} س"; else -> "${digits(h)} س ${digits(m)} د" }
    }

    fun hours(minutes: Int): String = if (minutes % 60 == 0) "${digits(minutes / 60)} ساعت" else duration(minutes)

    fun date(j: JalaliDate, withYear: Boolean = true): String =
        if (withYear) "${digits(j.day)} ${MONTHS[j.month - 1]} ${digits(j.year)}"
        else "${digits(j.day)} ${MONTHS[j.month - 1]}"

    fun date(epochDay: Long, withYear: Boolean = true): String = date(JalaliDate.ofEpochDay(epochDay), withYear)

    fun monthYear(year: Int, month: Int) = "${MONTHS[month - 1]} ${digits(year)}"

    fun dateWithWeekday(epochDay: Long, withYear: Boolean = true): String {
        val ld = java.time.LocalDate.ofEpochDay(epochDay)
        return "${weekday(ld.dayOfWeek)} ${date(Jalali.fromGregorian(ld), withYear)}"
    }

    /** "۱۴۰۵/۰۹/۰۷" */
    fun numericDate(j: JalaliDate): String = "$LRI" + digits("%04d/%02d/%02d".format(j.year, j.month, j.day)) + "$PDI"

    /** v9: rounded, not truncated (0.28 → ۲۸٪, 0.15 → ۱۵٪; was toInt: ۲۷٪ / ۱۴٪). [cap] keeps a share inside 0..100 —
     *  pass cap=false for ratios that may honestly exceed 100 (e.g. needed ÷ available). */
    fun percent(x: Double, cap: Boolean = true): String {
        val r = Math.round(x * 100).toInt()
        return digits("${if (cap) r.coerceIn(0, 100) else r.coerceAtLeast(0)}") + "٪"
    }

    /** "(۲)" and similar for counts in parentheses */
    fun paren(n: Int) = "(${digits(n)})"
}
