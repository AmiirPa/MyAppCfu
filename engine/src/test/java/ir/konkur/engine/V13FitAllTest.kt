package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

/**
 * v13.1 (the user 2026-12-06): «۱۰۰٪ — همه‌ی درس‌ها در هر چهار دور» and «هیچ روز استراحتی ندارم».
 * The FitAll plan either schedules every lesson in every pass 1..4 (scaled durations), or reports the minutes still
 * unscheduled at the floors and the extra minutes per study day — the same number in the stats and in the one line.
 */
class V13FitAllTest {
    private val data = TestData.sample
    private val start = JalaliDate.parseOrNull("1405/09/15")!!.toEpochDay()
    private fun settings() = RetakeRules.parse(TestData.raw("retake_rules.json")).applyTo(PlanSettings()).copy(konkurDateOverrideJalali = "1406/05/30")
    private val prof = UserProfile.sarbazDefaults(UserProfile(onboardingDone = true))

    @Test fun everyLessonInEveryPassOrTheExtraMinutesAreReported() {
        val inp = PlanInput(prof, settings().copy(fitAll = true), start, 23 * 60 + 6)
        val r = Planner(data).plan(inp)
        val st = r.stats
        assertTrue(st.fitAll)
        assertEquals("four passes are checked", 4, st.passLessonsFull.size)
        val c = FitAll.check(r, inp.copy(settings = FitAll.base(inp.settings).copy(fitScale = st.fitScale)))
        assertEquals("the stats are the check of the final blocks", c.full, st.passLessonsFull)
        // v13.2 capacity-first: «fitted» = every lesson of every pass in full (Check.complete); the extra minutes are the binary
        // search's verified minimum, not the estimate formula (that is used only without capacity-first)
        val fitted = if (st.fitCapacityFirst) c.complete else c.ok
        if (fitted) {
            assertEquals(0, st.fitExtraPerDay)
            assertEquals(c.lessons, st.passLessonsFull.first())
            assertTrue(r.warnings.first().startsWith("همه‌ی"))
        } else {
            assertTrue("nothing is silently dropped: the unscheduled minutes are reported", st.fitUnplacedMinutes > 0)
            if (st.fitCapacityFirst) assertTrue("the extra minutes per day were verified by a plan run", st.fitExtraVerified && st.fitExtraPerDay > 0)
            else assertEquals("the extra minutes per day are exactly the reported formula", FitAll.extraPerDay(st.fitUnplacedMinutes, st.fitStudyDays), st.fitExtraPerDay)
            assertEquals("ONE line, first", FitAll.line(st), r.warnings.first())
            assertTrue(r.warnings.first().contains(Fa.duration(st.fitExtraPerDay)))
        }
        assertTrue("scale within the floors", st.fitScale in FitAll.S_MIN..1.0)
        assertTrue("at most MAX_RUNS plan runs", st.fitRuns in 1..FitAll.MAX_RUNS)
    }

    @Test fun scaledDurationsKeepTheirFloors() {
        val s1 = FitAll.base(settings()).copy(fitAll = true, fitScale = 1.0)
        val s6 = s1.copy(fitScale = 0.6)
        assertEquals(2.0, FitAll.readMpp(s1, 2.0), 1e-9)
        assertEquals(1.2, FitAll.readMpp(s6, 2.0), 1e-9)
        assertEquals("page floor", ReadingConstants.PAGE_FLOOR_MIN, FitAll.readMpp(s6, 0.5), 1e-9)
        assertEquals("test floor", FitAll.TEST_MIN, FitAll.tests(s6, 5))
        assertEquals(10, FitAll.tests(s6, 15))
        assertEquals("below the floor scale is clamped", 0.6, FitAll.scale(s1.copy(fitScale = 0.2)), 1e-9)
        assertEquals("off → standard", 15, FitAll.tests(PlanSettings(), 15))
    }

    @Test fun noDateIsEverARestDay() {
        val p = Planner(data)
        for (pr in listOf(prof, TestData.sampleUser())) {
            val inp = PlanInput(pr, settings(), start)
            val kd = p.konkurDay(inp.settings)
            val zero = (start until kd - 2).filter { d -> p.dayInfo(d, inp).budget <= 0 }
            assertTrue("days with no study time: ${zero.take(5).map { JalaliDate.ofEpochDay(it).toIso() }}", zero.isEmpty())
        }
    }

    @Test fun windowsChosenByHandPastBedtimeAreKept() {
        val p = Planner(data)
        val late = TimeRange(23 * 60 + 10, 23 * 60 + 55)
        val inp = PlanInput(prof, settings(), start, 23 * 60 + 10, overrides = mapOf(start to DayOverride(windows = listOf(late), totalMinutes = 40)))
        val w = p.dayInfo(start, inp).windows
        assertTrue("«نه، همین الان بچین»: $w", w.any { it.start <= late.start + 1 && it.end >= late.end - 1 })
    }
}
