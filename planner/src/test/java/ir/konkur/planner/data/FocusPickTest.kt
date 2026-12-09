package ir.konkur.planner.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FocusPickTest {
    private fun r(id: Long, start: Int, end: Int, pending: Boolean = true, started: Boolean = false, ended: Boolean = false) =
        FocusPick.Row(id, pending, started, ended, start, end)

    @Test fun runningSessionWins() {
        val rows = listOf(r(1, 600, 660), r(2, 540, 600, started = true), r(3, 700, 760))
        assertEquals(2L, FocusPick.fallback(rows, 620))
    }

    @Test fun sessionDueNowBeforeLaterOne() {
        val rows = listOf(r(3, 700, 760), r(1, 600, 660))
        assertEquals(1L, FocusPick.fallback(rows, 610))
    }

    @Test fun nextSessionTodayWhenNothingIsNow() {
        val rows = listOf(r(5, 900, 960), r(4, 780, 840), r(1, 480, 540, pending = false))
        assertEquals(4L, FocusPick.fallback(rows, 700))
    }

    @Test fun noneWhenDayIsOverOrEmpty() {
        assertNull(FocusPick.fallback(emptyList(), 600))
        val rows = listOf(r(1, 480, 540, pending = false), r(2, 540, 600), r(3, 600, 660, started = true, ended = true))
        assertNull(FocusPick.fallback(rows, 700))
    }
}
