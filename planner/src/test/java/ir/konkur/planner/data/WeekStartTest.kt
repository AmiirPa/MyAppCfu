package ir.konkur.planner.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class WeekStartTest {
    private val fri = LocalDate.of(2026, 12, 11).toEpochDay()   // Friday, 20 Azar 1405

    @Test fun defaultIsSaturday() {
        assertEquals(DayOfWeek.SATURDAY, WeekStart.first(0))
        assertEquals(listOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY), WeekStart.order(0))
        assertEquals(ir.konkur.engine.Fa.WEEK, WeekStart.order(0))
    }

    @Test fun sundayAndMondayStarts() {
        assertEquals(DayOfWeek.SUNDAY, WeekStart.order(1).first())
        assertEquals(DayOfWeek.SATURDAY, WeekStart.order(1).last())
        assertEquals(DayOfWeek.MONDAY, WeekStart.order(2).first())
        assertEquals(DayOfWeek.SUNDAY, WeekStart.order(2).last())
        // unknown values fall back to Saturday
        assertEquals(DayOfWeek.SATURDAY, WeekStart.first(7))
    }

    @Test fun startOfWeek() {
        assertEquals(LocalDate.of(2026, 12, 5).toEpochDay(), WeekStart.startOf(fri, 0))   // Saturday
        assertEquals(LocalDate.of(2026, 12, 6).toEpochDay(), WeekStart.startOf(fri, 1))   // Sunday
        assertEquals(LocalDate.of(2026, 12, 7).toEpochDay(), WeekStart.startOf(fri, 2))   // Monday
        // the first day itself starts its week
        val sat = LocalDate.of(2026, 12, 12).toEpochDay()
        assertEquals(sat, WeekStart.startOf(sat, 0))
        assertEquals(sat - 6, WeekStart.startOf(sat, 1))
    }

    @Test fun indexMatchesOrder() {
        for (s in 0..2) for (d in DayOfWeek.values()) assertEquals(d, WeekStart.order(s)[WeekStart.indexOf(d, s)])
        assertEquals(6, WeekStart.indexOf(DayOfWeek.FRIDAY, 0))
        assertEquals(0, WeekStart.indexOf(DayOfWeek.MONDAY, 2))
    }

    @Test fun anchors() {
        assertEquals(2L, WeekStart.anchor(0))
        assertEquals(3L, WeekStart.anchor(1))
        assertEquals(4L, WeekStart.anchor(2))
        for (s in 0..2) assertEquals(WeekStart.first(s), LocalDate.ofEpochDay(WeekStart.anchor(s)).dayOfWeek)
    }

    @Test fun monthOffset() {
        // 1 Dey 1405 = 22 Dec 2026, a Tuesday
        val first = LocalDate.of(2026, 12, 22).toEpochDay()
        assertEquals(3, WeekStart.monthOffset(first, 0))
        assertEquals(2, WeekStart.monthOffset(first, 1))
        assertEquals(1, WeekStart.monthOffset(first, 2))
    }
}
