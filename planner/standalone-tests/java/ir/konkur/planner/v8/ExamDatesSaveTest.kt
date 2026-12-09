package ir.konkur.planner.v8

import ir.konkur.engine.JalaliDate
import ir.konkur.engine.PlanSettings
import ir.konkur.planner.ui.screens.ExamDates
import org.junit.Assert.*
import org.junit.Test

/** v8b regression (audit crash 4, V5Screens.kt:252/266): editing one exam date must not shrink the نهایی range to that day */
class ExamDatesSaveTest {
    private val defaults = mapOf("a" to "1406/03/01 07:30", "b" to "1406/03/10 07:30", "c" to "1406/03/20 07:30")

    @Test fun oneEditKeepsTheFullRange() {
        val (changed, ns) = ExamDates.saveRange(defaults, mapOf("b" to "1406/03/12 07:30"), PlanSettings())
        assertEquals(mapOf("b" to "1406/03/12 07:30"), changed)
        assertNotNull(ns)
        assertEquals(JalaliDate(1406, 3, 1).toString(), ns!!.nahaeiStartJalali)
        assertEquals(JalaliDate(1406, 3, 20).toString(), ns.nahaeiEndJalali)
    }

    @Test fun noReplanWhenRangeUnchanged() {
        val st = PlanSettings(nahaeiStartJalali = JalaliDate(1406, 3, 1).toString(), nahaeiEndJalali = JalaliDate(1406, 3, 20).toString())
        assertNull(ExamDates.saveRange(defaults, mapOf("b" to "1406/03/12 07:30"), st).second)
    }

    @Test fun defaultsNotLoadedYetChangesNothing() {
        val (changed, ns) = ExamDates.saveRange(emptyMap(), mapOf("b" to "1406/03/12 07:30"), PlanSettings())
        assertNull(ns)
        assertEquals(1, changed.size)
    }

    @Test fun editEqualToDefaultIsNotStored() {
        assertTrue(ExamDates.saveRange(defaults, mapOf("a" to "1406/03/01 07:30"), PlanSettings()).first.isEmpty())
    }
}
