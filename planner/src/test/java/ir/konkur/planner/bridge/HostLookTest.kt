package ir.konkur.planner.bridge

import ir.konkur.engine.Fa
import ir.konkur.planner.data.WeekStart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HostLookTest {
    @After fun reset() { WeekStart.setting = 0; Fa.englishDigits = false }

    @Test fun hostWeekStartAndDigits() {
        HostLook.apply(HostAppearance(dark = null, font = null, weekStart = 2, persianDigits = false))
        assertEquals(2, WeekStart.setting)
        assertTrue(Fa.englishDigits)
        assertEquals("12", Fa.digits(12))
        HostLook.apply(HostAppearance(dark = true, font = "vazirmatn", weekStart = 1, persianDigits = true))
        assertEquals(1, WeekStart.setting)
        assertFalse(Fa.englishDigits)
        assertEquals("۱۲", Fa.digits(12))
    }

    @Test fun defaultsAreSaturdayAndPersianDigits() {
        HostLook.apply(HostAppearance(dark = null, font = null))
        assertEquals(0, WeekStart.setting)
        assertFalse(Fa.englishDigits)
    }

    @Test fun outOfRangeWeekStartIsClamped() {
        HostLook.apply(HostAppearance(dark = null, font = null, weekStart = 9))
        assertEquals(2, WeekStart.setting)
    }

    @Test fun noAppearanceChangesNothing() {
        WeekStart.setting = 1; Fa.englishDigits = true
        HostLook.apply(null)
        assertEquals(1, WeekStart.setting)
        assertTrue(Fa.englishDigits)
    }

    @Test fun subjectColorsFollowTheHostSubjects() {
        val host = mapOf("fonoon" to 0x11, "arabic" to 0x22, "economics" to 0x33)
        val m = HostLook.subjectColors(listOf("literature", "aruz", "arabic", "economy", "salamat", "math")) { host[it] }
        assertEquals(0x11, m["literature"])
        assertEquals(0x11, m["aruz"])
        assertEquals(0x22, m["arabic"])
        assertEquals(0x33, m["economy"])
        assertNull(m["salamat"])   // no host subject
        assertNull(m["math"])      // the host has no colour for it
        assertEquals(4, m.size)
    }
}
