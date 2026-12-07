package com.example.ui.math

/**
 * ارقام فارسی/عربی/لاتین با حفظ ممیز، جداکنندهٔ هزارگان، علامت منفی، درصد و نماد علمی.
 *
 * Numeral localization for formulas. Converts Western (0-9), Persian (۰-۹) and Arabic-Indic (٠-٩) digits to
 * the user's preferred script and maps separators only when they sit *between digits*:
 *  - decimal: `.` / `٫` (U+066B)  → `٫` in Persian mode, `.` in Western mode
 *  - thousands: `,` / `٬` (U+066C) followed by exactly three digits → `٬` / `,`
 * Signs, `%`/`٪`, `×10^6` and everything else are left untouched, and digits are never re-ordered.
 */
object MathNumerals {
    private const val PERSIAN_ZERO = '۰'
    private const val ARABIC_ZERO = '٠'
    const val PERSIAN_DECIMAL = '٫'
    const val PERSIAN_THOUSANDS = '٬'

    fun digitValue(c: Char): Int = when (c) {
        in '0'..'9' -> c - '0'
        in '۰'..'۹' -> c - PERSIAN_ZERO
        in '٠'..'٩' -> c - ARABIC_ZERO
        else -> -1
    }

    fun isAnyDigit(c: Char): Boolean = digitValue(c) >= 0

    fun localize(input: String, persian: Boolean): String {
        if (input.none { isAnyDigit(it) }) return input
        val sb = StringBuilder(input.length)
        val n = input.length
        var i = 0
        while (i < n) {
            val c = input[i]
            val d = digitValue(c)
            when {
                d >= 0 -> sb.append(if (persian) PERSIAN_ZERO + d else '0' + d)
                (c == '.' || c == PERSIAN_DECIMAL) && i > 0 && isAnyDigit(input[i - 1]) && i + 1 < n && isAnyDigit(input[i + 1]) ->
                    sb.append(if (persian) PERSIAN_DECIMAL else '.')
                (c == ',' || c == PERSIAN_THOUSANDS) && isThousandsSeparator(input, i) ->
                    sb.append(if (persian) PERSIAN_THOUSANDS else ',')
                else -> sb.append(c)
            }
            i++
        }
        return sb.toString()
    }

    /** `1,234` / `۱٬۲۳۴٬۵۶۷`: a separator between digits that is followed by exactly three digits. */
    internal fun isThousandsSeparator(s: String, i: Int): Boolean {
        if (i == 0 || !isAnyDigit(s[i - 1])) return false
        var k = i + 1
        var count = 0
        while (k < s.length && isAnyDigit(s[k])) { count++; k++ }
        if (count != 3) return false
        // digits before the separator (back to the previous separator or the start of the number): 1..3
        var b = i - 1
        var before = 0
        while (b >= 0 && isAnyDigit(s[b])) { before++; b-- }
        if (before !in 1..3) return false
        if (b >= 0 && (s[b] == '.' || s[b] == PERSIAN_DECIMAL)) return false
        return true
    }

    /** Parses a localized number such as `۱٬۲۳۴٫۵۶`, `-15.75`, `−۸` (for tests and validation). */
    fun parseNumber(s: String): Double? {
        val sb = StringBuilder()
        for ((idx, c) in s.trim().withIndex()) {
            val d = digitValue(c)
            when {
                d >= 0 -> sb.append('0' + d)
                c == '.' || c == PERSIAN_DECIMAL -> sb.append('.')
                c == ',' || c == PERSIAN_THOUSANDS -> {}
                (c == '-' || c == '−') && idx == 0 -> sb.append('-')
                c == '+' && idx == 0 -> {}
                else -> return null
            }
        }
        return sb.toString().toDoubleOrNull()
    }
}
