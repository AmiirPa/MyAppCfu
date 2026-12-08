package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

/** merge (MyAppCfu): a hand-added session («جلسه‌ی دستی») is fixed time — the generated sessions go around it, never over it */
class CustomFixedTimeTest {
    private val planner = Plans.planner
    private val start = Plans.start
    private val prof = TestData.profile(Level.MEDIUM)
    private val settings = PlanSettings(rampUp = false, weeklyAllocation = false, parallelGrades = false)

    @Test fun generatedSessionsGoAroundAHandAddedSession() {
        val d = start + 2
        val fixed = TimeRange(19 * 60, 19 * 60 + 45)
        val r = planner.plan(PlanInput(prof, settings, start, horizonDays = 10, overrides = mapOf(
            d to DayOverride(windows = listOf(TimeRange(18 * 60, 21 * 60)), totalMinutes = 120, fixed = listOf(fixed)))))
        val bs = r.day(d)
        assertTrue(bs.isNotEmpty())
        bs.forEach { b -> assertFalse("${Fa.clock(b.start)}-${Fa.clock(b.end)} overlaps the hand-added session", b.start < fixed.end && fixed.start < b.end) }
        // its minutes come out of the day's study time (never on top of it)
        val main = bs.filter { !it.optional }
        assertTrue("total ${main.sumOf { it.minutes }}", main.sumOf { it.minutes } <= 120 - 45)
    }

    @Test fun noFixedTimeChangesNothing() {
        val d = start + 2
        val ov = DayOverride(windows = listOf(TimeRange(18 * 60, 21 * 60)), totalMinutes = 120)
        val a = planner.dayInfo(d, PlanInput(prof, settings, start, overrides = mapOf(d to ov)))
        val b = planner.dayInfo(d, PlanInput(prof, settings, start, overrides = mapOf(d to ov.copy(fixed = emptyList()))))
        assertEquals(a.budget, b.budget)
        assertEquals(a.windows, b.windows)
    }
}
