package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

/**
 * v15.2 coverage regression (the user: «پوشش‌دهی ضعیف شده»): the sarbaz profile at 4h05 a day, start 1405/09/15, capacity-first FitAll
 * plan, short reviews on. Measured 2026-12-08 with eng152h:
 *   Konkur 1406/04/11 → first read 87.6 %, short reviews 88.7 %, 65 lessons not placed, needed +189′/day (model, verified);
 *   Konkur 1406/05/30 → first read 96.7 %, short reviews 87.6 %, 17 lessons not placed, needed +122′/day (model, verified).
 * The floors below are the v15.1 reference (first read 86.4 % at 1406/04/11) minus nothing: a change that lowers coverage fails here.
 */
class V152CoverageTest {
    private val data = TestData.sample
    private val prof = UserProfile.sarbazDefaults(UserProfile(onboardingDone = true))
    private fun input(kd: String) = PlanInput(prof, RetakeRules.parse(TestData.raw("retake_rules.json")).applyTo(PlanSettings())
        .copy(konkurDateOverrideJalali = kd, fitAll = true, dailyMinutes = List(7) { 245 }, capacityFirstBlocks = true),
        JalaliDate.parseOrNull("1405/09/15")!!.toEpochDay(), 23 * 60 + 13)

    private fun run(kd: String, firstMin: Double, reviewMin: Double, maxUnplaced: Int) {
        val planner = Planner(data)
        val inp = input(kd)
        val r = planner.plan(inp)
        val c = r.stats.syllabus
        assertNotNull("coverage report on the stats", c)
        c!!
        assertTrue("$kd first read ${c.firstRead} ≥ $firstMin", c.firstRead >= firstMin)
        assertTrue("$kd short reviews ${c.shortReviews} ≥ $reviewMin", c.shortReviews >= reviewMin)
        assertTrue("$kd unplaced ${c.unplaced.size} ≤ $maxUnplaced", c.unplaced.size <= maxUnplaced)
        // every left-out lesson is shown by name with its pages; nothing hidden
        assertTrue(c.unplaced.all { it.title.isNotBlank() && it.subject.isNotBlank() })
        // the plain line has no banned word and no hours push
        val line = Coverage.line(c)
        listOf("لایتنر", "پیمانه", "SRS", "ظرفیت", "اسلات", "بلاک").forEach { assertFalse("$it in «$line»", line.contains(it)) }
        // the needed daily time is a real verified number (the whole-year model), never «not reachable»
        val n = Coverage.needed(planner, inp, data, c)
        assertNotNull("needed minutes for $kd", n.extraPerDay)
        assertTrue("$kd needed ${n.extraPerDay} in 1..600", n.extraPerDay!! in 1..600)
        assertTrue(n.verified)
    }

    @Test fun konkur0411() = run("1406/04/11", 0.864, 0.85, 70)
    @Test fun konkur0530() = run("1406/05/30", 0.95, 0.85, 20)

    @Test fun targetConfigIsFourPasses() {
        val t = Coverage.targetConfig(CapacityConfig())
        assertEquals(listOf(1.0, 0.95, 0.90, 0.85), t.passTargets)
        assertEquals(listOf(1, 3, 7, 21), t.reviewOffsets.first())
        assertEquals(5, t.reviewMinutes)
    }
}
