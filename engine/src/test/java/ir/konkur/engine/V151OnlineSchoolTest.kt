package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

/** v15.1 «مدرسه غیرحضوری (شاد)» routine swap + plain words (no «لایتنر» on screen) */
class V151OnlineSchoolTest {
    private val day = listOf(
        RoutineItem(6 * 60, 6 * 60 + 20, "wake", "بیداری"), RoutineItem(6 * 60 + 20, 6 * 60 + 45, "micro", "مرور", deadTime = true),
        RoutineItem(6 * 60 + 45, 7 * 60, "prep", "آماده‌شدن کلاس"), RoutineItem(7 * 60, 14 * 60, "teaching", "تدریس"),
        RoutineItem(14 * 60, 15 * 60, "cook_lunch", "ناهار"), RoutineItem(15 * 60 + 30, 18 * 60 + 30, "study", "مطالعه"),
        RoutineItem(22 * 60, 6 * 60, "sleep", "خواب"))

    @Test fun classesReplaceSchool() {
        val out = OnlineSchool.apply(day, listOf(OnlineClass(8 * 60, 9 * 60 + 30, "کلاس دهم"), OnlineClass(10 * 60 + 30, 11 * 60 + 15)))
        assertTrue(out.none { it.kind == "teaching" || it.kind == "prep" || it.kind == "commute" })
        val cls = out.filter { it.kind == OnlineSchool.KIND }
        assertEquals(listOf("کلاس شاد · کلاس دهم", "کلاس شاد"), cls.map { it.label })
        val study = out.filter { it.kind == "study" }.map { it.start to it.end }
        // freed: 06:45–08:00, 09:40–10:30, 11:25–14:00 (10′ after each class), plus the original 15:30–18:30
        assertEquals(listOf(405 to 480, 580 to 630, 685 to 840, 930 to 1110), study)
        assertTrue("lunch kept", out.any { it.kind == "cook_lunch" })
    }

    @Test fun activeWindowAndWeekday() {
        val sat = 20428L // a Saturday (epoch day); weekday index 1 = شنبه
        assertEquals(java.time.DayOfWeek.SATURDAY, java.time.LocalDate.ofEpochDay(sat).dayOfWeek)
        val o = OnlineSchool(true, mapOf(1 to listOf(OnlineClass(600, 540), OnlineClass(480, 570), OnlineClass(560, 600))), untilDay = sat)
        assertEquals(listOf(OnlineClass(480, 600)), o.classesOn(sat).map { it.copy(label = "") })
        assertTrue(o.activeOn(sat)); assertFalse(o.activeOn(sat + 1)); assertFalse(o.copy(enabled = false).activeOn(sat))
        assertTrue(o.copy(untilDay = null).activeOn(sat + 400))
    }

    @Test fun plainWords() {
        assertEquals("مرور سریع حفظیات (صبح)", PlainWords.plain("لایتنر صبح"))
        listOf("مرور لایتنر ادبیات", "کارت‌های لایتنر آماده‌اند", "لایتنر لغت عربی", "جعبهٔ لایتنر را ساده بساز", "پیمانه‌ی زمان‌دار")
            .forEach { assertFalse(it, PlainWords.plain(it).contains("لایتنر") || PlainWords.plain(it).contains("پیمانه")) }
        assertFalse(Fa.text("فردا ۰۶:۲۰ • لایتنر صبح").contains("لایتنر"))
    }
}
