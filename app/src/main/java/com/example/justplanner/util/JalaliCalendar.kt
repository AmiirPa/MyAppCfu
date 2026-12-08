package com.example.justplanner.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

data class JalaliDate(
    val year: Int,
    val month: Int,
    val day: Int,
    val dayOfWeekPersian: String,
    val dateKey: String,
    val isHoliday: Boolean,
    val holidayName: String? = null,
    val isSchoolDay: Boolean,
    val isWednesdayHalfDay: Boolean
) {
    val monthName: String get() = JalaliCalendar.MONTH_NAMES.getOrElse(month - 1) { "فروردین" }
    val formattedFull: String
        get() = "$dayOfWeekPersian ${PersianUtils.toPersianDigits(day)} $monthName ${PersianUtils.toPersianDigits(year)}"
    val formattedShort: String
        get() = "${PersianUtils.toPersianDigits(day)} $monthName"
    val formattedNumeric: String
        get() = PersianUtils.toPersianDigits("$year/${month.toString().padStart(2, '0')}/${day.toString().padStart(2, '0')}")
}

object JalaliCalendar {
    val MONTH_NAMES = listOf(
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند"
    )

    // Official Iranian 1405-1406 fixed & key solar holidays (month to day -> title)
    private val fixedHolidays = mapOf(
        (1 to 1) to "عید نوروز (روز اول)",
        (1 to 2) to "تعطیلات نوروز (دوران طلایی جمع‌بندی)",
        (1 to 3) to "تعطیلات نوروز (دوران طلایی جمع‌بندی)",
        (1 to 4) to "تعطیلات نوروز (دوران طلایی جمع‌بندی)",
        (1 to 12) to "روز جمهوری اسلامی",
        (1 to 13) to "روز طبیعت (سیزده‌به‌در)",
        (3 to 14) to "رحلت امام خمینی (ره)",
        (3 to 15) to "قیام ۱۵ خرداد",
        (11 to 22) to "پیروزی انقلاب اسلامی",
        (12 to 29) to "ملی شدن صنعت نفت"
    )

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) +
            ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return Triple(jy, jm, jd)
    }

    fun jalaliToGregorian(jyInput: Int, jm: Int, jd: Int): Triple<Int, Int, Int> {
        val jy = jyInput + 1595
        var days = -355668 + (365 * jy) + ((jy / 33) * 8) + (((jy % 33) + 3) / 4) + jd +
            (if (jm < 7) (jm - 1) * 31 else ((jm - 7) * 30) + 186)
        var gy = 400 * (days / 146097)
        days %= 146097
        if (days > 36524) {
            gy += 100 * (--days / 36524)
            days %= 36524
            if (days >= 365) days++
        }
        gy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            gy += (days - 1) / 365
            days = (days - 1) % 365
        }
        var gd = days + 1
        val isLeap = (gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0)
        val salA = intArrayOf(0, 31, if (isLeap) 29 else 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        var gm = 1
        while (gm <= 12 && gd > salA[gm]) {
            gd -= salA[gm]
            gm++
        }
        return Triple(gy, gm, gd)
    }

    fun fromCalendar(cal: Calendar): JalaliDate {
        val gy = cal.get(Calendar.YEAR)
        val gm = cal.get(Calendar.MONTH) + 1
        val gd = cal.get(Calendar.DAY_OF_MONTH)
        val (jy, jm, jd) = gregorianToJalali(gy, gm, gd)
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val dowName = when (dow) {
            Calendar.SATURDAY -> "شنبه"
            Calendar.SUNDAY -> "یکشنبه"
            Calendar.MONDAY -> "دوشنبه"
            Calendar.TUESDAY -> "سه‌شنبه"
            Calendar.WEDNESDAY -> "چهارشنبه"
            Calendar.THURSDAY -> "پنجشنبه"
            else -> "جمعه"
        }
        val fixedHoliday = fixedHolidays[jm to jd]
        val isFriday = dow == Calendar.FRIDAY
        val isThursday = dow == Calendar.THURSDAY
        val isHoliday = isFriday || fixedHoliday != null
        val isSchoolDay = !isHoliday && !isThursday
        val isWedHalf = dow == Calendar.WEDNESDAY && !isHoliday
        val key = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        return JalaliDate(
            year = jy,
            month = jm,
            day = jd,
            dayOfWeekPersian = dowName,
            dateKey = key,
            isHoliday = isHoliday,
            holidayName = fixedHoliday ?: if (isFriday) "جمعه (روز مرور و جمع‌بندی)" else null,
            isSchoolDay = isSchoolDay,
            isWednesdayHalfDay = isWedHalf
        )
    }

    fun fromDateKey(dateKey: String): JalaliDate {
        val cal = Calendar.getInstance()
        val parsed = runCatching {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateKey)
        }.getOrNull()
        if (parsed != null) cal.time = parsed
        return fromCalendar(cal)
    }

    fun today(): JalaliDate = fromCalendar(Calendar.getInstance())

    fun addDays(dateKey: String, offsetDays: Int): JalaliDate {
        val cal = Calendar.getInstance()
        val parsed = runCatching {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateKey)
        }.getOrNull()
        if (parsed != null) cal.time = parsed
        cal.add(Calendar.DAY_OF_YEAR, offsetDays)
        return fromCalendar(cal)
    }

    fun fromJalaliInput(jy: Int, jm: Int, jd: Int): JalaliDate {
        val safeM = jm.coerceIn(1, 12)
        val maxD = if (safeM <= 6) 31 else if (safeM <= 11) 30 else 29
        val safeD = jd.coerceIn(1, maxD)
        val (gy, gm, gd) = jalaliToGregorian(jy, safeM, safeD)
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, gy)
            set(Calendar.MONTH, gm - 1)
            set(Calendar.DAY_OF_MONTH, gd)
        }
        return fromCalendar(cal)
    }

    fun daysUntilJalali(targetJy: Int, targetJm: Int, targetJd: Int): Long {
        val (gy, gm, gd) = jalaliToGregorian(targetJy, targetJm, targetJd)
        val target = Calendar.getInstance().apply {
            set(gy, gm - 1, gd, 8, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val now = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 8)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diff = target.timeInMillis - now.timeInMillis
        return TimeUnit.MILLISECONDS.toDays(diff).coerceAtLeast(0L)
    }

    /** Konkoor 1406 estimated ~ 10 Tir 1406 */
    fun daysToKonkoor1406(): Long = daysUntilJalali(1406, 4, 10)

    /** Khordad 1406 Nahayi Exams start ~ 1 Khordad 1406 */
    fun daysToNahayiKhordad1406(): Long = daysUntilJalali(1406, 3, 1)

    /** Farhangian Special Booklet (often Ordibehesht/Tir 1406) */
    fun daysToFarhangianExam1406(): Long = daysUntilJalali(1406, 2, 15)

    fun weekAround(centerDateKey: String): List<JalaliDate> {
        return (-2..6).map { offset -> addDays(centerDateKey, offset) }
    }
}
