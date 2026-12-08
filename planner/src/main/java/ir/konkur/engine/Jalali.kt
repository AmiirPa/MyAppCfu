package ir.konkur.engine

import java.time.LocalDate

/**
 * Jalali (Solar Hijri) calendar implemented from scratch using the 33-year-cycle
 * "breaks" algorithm (same arithmetic as the well known jalaali-js / Borkowski method).
 * Valid for Jalali years -61 .. 3177.
 */
data class JalaliDate(val year: Int, val month: Int, val day: Int) : Comparable<JalaliDate> {
    init {
        require(month in 1..12) { "month out of range: $month" }
        require(day in 1..Jalali.monthLength(year, month)) { "day out of range: $year/$month/$day" }
    }

    fun toLocalDate(): LocalDate = Jalali.toGregorian(this)
    fun toEpochDay(): Long = toLocalDate().toEpochDay()
    fun plusDays(n: Long): JalaliDate = Jalali.fromGregorian(toLocalDate().plusDays(n))

    /** "1405/01/01" (Latin digits, used in data files) */
    fun toIso(): String = "%04d/%02d/%02d".format(year, month, day)

    override fun compareTo(other: JalaliDate): Int =
        compareValuesBy(this, other, { it.year }, { it.month }, { it.day })

    override fun toString(): String = toIso()

    companion object {
        /** Parses "1405/01/01", "1405-1-1", Persian/Arabic digits are accepted. Returns null on failure. */
        fun parseOrNull(s: String?): JalaliDate? {
            if (s.isNullOrBlank()) return null
            val parts = Fa.toLatinDigits(s.trim()).split('/', '-', '.', ' ').filter { it.isNotBlank() }
            if (parts.size < 3) return null
            return try {
                val y = parts[0].toInt(); val m = parts[1].toInt(); val d = parts[2].toInt()
                if (m !in 1..12 || d < 1 || d > Jalali.monthLength(y, m)) null else JalaliDate(y, m, d)
            } catch (e: Exception) { null }
        }
        fun ofEpochDay(epochDay: Long): JalaliDate = Jalali.fromGregorian(LocalDate.ofEpochDay(epochDay))
    }
}

object Jalali {
    private val BREAKS = intArrayOf(
        -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181, 1210,
        1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
    )

    private class Cal(val leap: Int, val gy: Int, val march: Int)

    private fun div(a: Int, b: Int) = a / b      // truncation, as in the reference algorithm
    private fun mod(a: Int, b: Int) = a - (a / b) * b

    private fun jalCal(jy: Int): Cal {
        val bl = BREAKS.size
        val gy = jy + 621
        var leapJ = -14
        var jp = BREAKS[0]
        require(jy >= jp && jy < BREAKS[bl - 1]) { "Invalid Jalali year $jy" }
        var jump = 0
        for (i in 1 until bl) {
            val jm = BREAKS[i]
            jump = jm - jp
            if (jy < jm) break
            leapJ += div(jump, 33) * 8 + div(mod(jump, 33), 4)
            jp = jm
        }
        var n = jy - jp
        leapJ += div(n, 33) * 8 + div(mod(n, 33) + 3, 4)
        if (mod(jump, 33) == 4 && jump - n == 4) leapJ += 1
        val leapG = div(gy, 4) - div((div(gy, 100) + 1) * 3, 4) - 150
        val march = 20 + leapJ - leapG
        if (jump - n < 6) n = n - jump + div(jump + 4, 33) * 33
        var leap = mod(mod(n + 1, 33) - 1, 4)
        if (leap == -1) leap = 4
        return Cal(leap, gy, march)
    }

    /** Gregorian -> Julian Day Number */
    fun g2d(gy: Int, gm: Int, gd: Int): Int {
        var d = div((gy + div(gm - 8, 6) + 100100) * 1461, 4) +
                div(153 * mod(gm + 9, 12) + 2, 5) + gd - 34840408
        d = d - div(div(gy + 100100 + div(gm - 8, 6), 100) * 3, 4) + 752
        return d
    }

    /** Julian Day Number -> Gregorian (y, m, d) */
    fun d2g(jdn: Int): Triple<Int, Int, Int> {
        var j = 4 * jdn + 139361631
        j += div(div(4 * jdn + 183187720, 146097) * 3, 4) * 4 - 3908
        val i = div(mod(j, 1461), 4) * 5 + 308
        val gd = div(mod(i, 153), 5) + 1
        val gm = mod(div(i, 153), 12) + 1
        val gy = div(j, 1461) - 100100 + div(8 - gm, 6)
        return Triple(gy, gm, gd)
    }

    fun j2d(jy: Int, jm: Int, jd: Int): Int {
        val r = jalCal(jy)
        return g2d(r.gy, 3, r.march) + (jm - 1) * 31 - div(jm, 7) * (jm - 7) + jd - 1
    }

    fun d2j(jdn: Int): JalaliDate {
        val gy = d2g(jdn).first
        var jy = gy - 621
        val r = jalCal(jy)
        val jdn1f = g2d(gy, 3, r.march)
        var k = jdn - jdn1f
        if (k >= 0) {
            if (k <= 185) return JalaliDate(jy, 1 + div(k, 31), mod(k, 31) + 1)
            k -= 186
        } else {
            jy -= 1
            k += 179
            if (r.leap == 1) k += 1
        }
        return JalaliDate(jy, 7 + div(k, 30), mod(k, 30) + 1)
    }

    fun isLeap(jy: Int): Boolean = jalCal(jy).leap == 0

    fun monthLength(jy: Int, jm: Int): Int = when {
        jm <= 6 -> 31
        jm <= 11 -> 30
        else -> if (isLeap(jy)) 30 else 29
    }

    fun toGregorian(j: JalaliDate): LocalDate {
        val (y, m, d) = d2g(j2d(j.year, j.month, j.day))
        return LocalDate.of(y, m, d)
    }

    fun fromGregorian(date: LocalDate): JalaliDate =
        d2j(g2d(date.year, date.monthValue, date.dayOfMonth))
}
