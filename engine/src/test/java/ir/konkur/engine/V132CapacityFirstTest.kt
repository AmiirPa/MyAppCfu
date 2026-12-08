package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

/**
 * v13.2 capacity-first FitAll (the user 2026-12-06: «۱۰۰٪ — همه‌ی ۳۴۰ درس در هر چهار دور»): when the time holds the passes at
 * their floors, every lesson is placed in full in every pass 1..4; when it does not, the extra minutes per study day are the
 * smallest (5′ steps) that a real plan run verified, and the value 5′ below them is not enough.
 */
class V132CapacityFirstTest {
    private val data = TestData.sample
    private val start = JalaliDate.parseOrNull("1405/09/15")!!.toEpochDay()
    private val prof = UserProfile.sarbazDefaults(UserProfile(onboardingDone = true))
    /** the app's profile: سرباز معلم, Konkur انسانی 1406 on the conservative date 1406/04/11, own hours every day */
    private fun fit(dm: Int, extra: Int = 0) = PlanInput(prof, RetakeRules.parse(TestData.raw("retake_rules.json")).applyTo(PlanSettings())
        .copy(konkurDateOverrideJalali = "1406/04/11", fitAll = true, dailyMinutes = List(7) { dm }, extraDailyMinutes = extra), start, 23 * 60 + 13)

    @Test fun latestFinishScheduleKeepsGapsAndMeasuresTheShortfall() {
        fun chain(cap: Double): Pair<List<CapacityFirst.Job>, CapacityFirst.Alap> {
            val u = { id: String, m: Double -> WorkUnit(id, TaskKind.READ_TEXTBOOK, "x", 1, id, timeMinutes = m) }
            val j1 = CapacityFirst.Job("a|1", 1, 0, 100L).also { it.units += u("r1", 120.0) }
            val j2 = CapacityFirst.Job("a|2", 2, 0, 100L).also { it.units += u("r2", 60.0) }
            val j3 = CapacityFirst.Job("b|1", 1, 1, 100L).also { it.units += u("r3", 120.0) }
            CapacityFirst.link(j1, j2, 7, 2)
            CapacityFirst.link(j1, j3, 0, 0)
            val jobs = listOf(j1, j2, j3)
            return jobs to CapacityFirst.alap(90L, DoubleArray(11) { cap }, jobs, true)
        }
        val (jobs, a) = chain(60.0)
        assertEquals("300′ of work in 660′ of capacity fits", 0.0, a.shortMinutes, 1e-9)
        val (j1, j2, j3) = jobs
        assertTrue("every job finishes by its end", jobs.all { it.deadline <= 100L && it.latestStart <= it.deadline })
        assertTrue("pass 2 starts ≥ 7 days after pass 1 ends: ${j1.deadline} → ${j2.latestStart}", j2.latestStart - j1.deadline >= 7)
        assertTrue("the prerequisite ends by the start of the lesson that needs it", j1.deadline <= j3.latestStart)
        val (_, b) = chain(20.0)
        assertEquals("220′ of capacity leaves exactly 80′ over", 80.0, b.shortMinutes, 1e-6)
    }

    // ---- the capacity plan: five passes with coverage targets + tests + reviews + mocks + نهایی in one time budget ----
    private val capIn by lazy { Planner(data).capacityInput(fit(245)) }

    @Test fun everyLessonIsInPassOneAndLaterPassesSkipOnlyTheLowestValue() {
        val ls = capIn.lessons
        assertEquals("the 340 lessons of the app's profile", 340, ls.size)
        val cfg = capIn.cfg
        val sel = CapacityPlan.selection(ls, cfg, 1.0)
        assertEquals("pass 1 = every lesson (never dropped)", ls.size, sel[0].size)
        val meanW = ls.groupBy { it.subjectId }.mapValues { e -> e.value.map { it.weight }.average() }
        for (k in 1 until sel.size) {
            assertEquals("pass ${k + 1} target", Math.ceil(cfg.passTargets[k] * ls.size - 1e-9).toInt(), sel[k].size)
            assertTrue("nested: pass ${k + 1} ⊆ pass $k", sel[k - 1].containsAll(sel[k]))
            val inV = ls.filter { it.key in sel[k] }.minOf { CapacityPlan.value(it, meanW, cfg) }
            val outV = ls.filter { it.key !in sel[k] }.maxOfOrNull { CapacityPlan.value(it, meanW, cfg) } ?: 0.0
            assertTrue("pass ${k + 1}: every skipped lesson is worth ≤ every kept one ($outV ≤ $inV)", outV <= inV + 1e-9)
        }
        // a higher-coefficient subject beats a lower one at equal weight and level
        val lit = ls.first { it.subjectId == "literature" }
        assertTrue(CapacityPlan.value(lit, meanW, cfg) > CapacityPlan.value(lit.copy(subjectId = "economy"), meanW + ("economy" to meanW.getValue("literature")), cfg))
    }

    @Test fun targetsAreConfig() {
        val c2 = capIn.cfg.copy(passTargets = listOf(1.0, 0.5))
        val sel = CapacityPlan.selection(capIn.lessons, c2, 1.0)
        assertEquals(listOf(340, 170), sel.map { it.size })
    }

    @Test fun theExtraMinutesAreExactAndVerified() {
        val r = CapacityPlan.solve(capIn)
        assertFalse("4h05 a day does not hold 5 passes + tests + reviews + mocks + نهایی by 1406/04/11", r.feasible)
        assertTrue(r.extraVerified && r.minExtraPerDay > 0)
        val x = r.minExtraPerDay
        val at = CapacityPlan.simulate(capIn, x, 1.0)
        assertTrue("+$x′ a day: everything fits", at.feasible)
        for (k in capIn.cfg.passTargets.indices)
            assertTrue("pass ${k + 1} reaches its target", at.passDone[k] >= Math.ceil(capIn.cfg.passTargets[k] * capIn.lessons.size - 1e-9).toInt())
        assertFalse("+${x - 1}′ a day is not enough (the minimum, 1′ resolution)", CapacityPlan.simulate(capIn, x - 1, 1.0).feasible)
        assertTrue(r.extraMinusOneFails)
    }

    @Test fun timeSplitAndHonestDates() {
        val s = CapacityPlan.simulate(capIn, 0, 0.0)
        val budget = capIn.budgets.indices.sumOf { i -> if (capIn.budgets[i] > 0 && capIn.start + i < capIn.konkur - 2) capIn.budgets[i] else 0L }
        val exam = capIn.examDates.values.toSet()
        // exam days keep only a share of their budget for study
        val examCut = capIn.budgets.indices.sumOf { i -> if (capIn.start + i in exam && capIn.budgets[i] > 0) capIn.budgets[i] * (1 - capIn.cfg.examDayShare) else 0.0 }
        assertEquals("study + test + review + نهایی + idle = the budget", budget - examCut, s.split.values.sum().toDouble(), 5.0 + s.split.size)
        val r = CapacityPlan.solve(capIn)
        assertFalse("the 1406 نهایی schedule is not published: estimated dates, said so", r.examDatesOfficial)
        assertTrue(r.notes.any { it.contains("نهایی") })
        assertTrue(r.examDates.isNotEmpty())
    }
}
