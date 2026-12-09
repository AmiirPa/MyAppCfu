package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.time.LocalDate

class JalaliTest {
    private fun check(j: String, g: String) {
        val jd = JalaliDate.parseOrNull(j)!!
        assertEquals("$j -> greg", LocalDate.parse(g), jd.toLocalDate())
        assertEquals("$g -> jalali", jd, Jalali.fromGregorian(LocalDate.parse(g)))
    }

    @Test fun knownDates() {
        check("1357/11/22", "1979-02-11")
        check("1399/12/30", "2021-03-20")   // 1399 leap
        check("1400/01/01", "2021-03-21")
        check("1403/01/01", "2024-03-20")
        check("1403/12/30", "2025-03-20")   // 1403 leap
        check("1404/01/01", "2025-03-21")
        check("1404/09/03", "2025-11-24")
        check("1405/01/01", "2026-03-21")
        check("1405/09/07", "2026-11-28")
        check("1406/01/01", "2027-03-21")
        check("1406/04/12", "2027-07-03")
        check("1410/12/29", "2032-03-19")
    }

    @Test fun leapYears() {
        assertTrue(Jalali.isLeap(1399)); assertTrue(Jalali.isLeap(1403)); assertTrue(Jalali.isLeap(1408))
        assertFalse(Jalali.isLeap(1400)); assertFalse(Jalali.isLeap(1404)); assertFalse(Jalali.isLeap(1405)); assertFalse(Jalali.isLeap(1406))
        assertEquals(30, Jalali.monthLength(1403, 12)); assertEquals(29, Jalali.monthLength(1405, 12))
        assertEquals(31, Jalali.monthLength(1405, 6)); assertEquals(30, Jalali.monthLength(1405, 7))
    }

    @Test fun roundTripEveryDayFor60Years() {
        var d = LocalDate.of(1990, 1, 1)
        var prev: JalaliDate? = null
        while (d.year < 2050) {
            val j = Jalali.fromGregorian(d)
            assertEquals(d, j.toLocalDate())
            if (prev != null) assertEquals(prev.plusDays(1), j) // consecutive & valid
            prev = j
            d = d.plusDays(1)
        }
    }

    @Test fun jdnMatchesJavaTime() {
        for (y in listOf(1600, 1900, 2000, 2024, 2100)) for (m in 1..12) {
            val ld = LocalDate.of(y, m, 15)
            assertEquals(ld.toEpochDay() + 2440588, Jalali.g2d(y, m, 15).toLong())
            assertEquals(Triple(y, m, 15), Jalali.d2g(Jalali.g2d(y, m, 15)))
        }
    }

    @Test fun parsing() {
        assertEquals(JalaliDate(1405, 1, 1), JalaliDate.parseOrNull("۱۴۰۵/۰۱/۰۱"))
        assertEquals(JalaliDate(1405, 1, 1), JalaliDate.parseOrNull("1405-1-1"))
        assertNull(JalaliDate.parseOrNull("1405/13/01"))
        assertNull(JalaliDate.parseOrNull("1405/12/30")) // 1405 not leap
        assertNull(JalaliDate.parseOrNull(null))
        assertEquals("۱۲:۰۵", Fa.clock(12 * 60 + 5))
    }

    /** Cross-check against the research holidays file (Jalali + Gregorian pairs) when it is present. */
    @Test fun researchHolidaysAgree() {
        val f = listOf(File("../planner/src/main/assets/data/holidays.json"), File("src/main/assets/data/holidays.json"), File("planner/src/main/assets/data/holidays.json")).firstOrNull { it.exists() } ?: return
        val txt = f.readText()
        val el = kotlinx.serialization.json.Json.parseToJsonElement(txt)
        val arr = (el as? kotlinx.serialization.json.JsonObject)?.get("holidays") as? kotlinx.serialization.json.JsonArray
            ?: el as? kotlinx.serialization.json.JsonArray ?: return
        var n = 0
        for (h in arr) {
            val o = h as kotlinx.serialization.json.JsonObject
            val j = JalaliDate.parseOrNull(o.str("jalali")) ?: continue
            val g = o.str("gregorian") ?: continue
            assertEquals("holiday ${o.str("title_fa")}", LocalDate.parse(g), j.toLocalDate()); n++
        }
        assertTrue(n > 0)
    }
}
