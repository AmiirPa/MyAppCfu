package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

/**
 * v14 «تست کمتر برای هر درس» (Settings → وقت کم و دورها): the tests per lesson the student sets ([CapacityConfig.testsPerLesson])
 * now also size the lesson-test units of the REAL blocks (passes 1–2; passes 3+ have Konkur slices, not lesson tests).
 * Untouched setting = the catalog's own counts (no change for anyone who never opened the screen).
 */
class V14UserTestsTest {
    private val data = TestData.sample
    private val start = JalaliDate.parseOrNull("1405/09/15")!!.toEpochDay()
    private val prof = UserProfile.sarbazDefaults(UserProfile(onboardingDone = true))
    private fun s(tests: List<Int>? = null) = RetakeRules.parse(TestData.raw("retake_rules.json")).applyTo(PlanSettings())
        .copy(konkurDateOverrideJalali = "1406/04/11", fitAll = true, dailyMinutes = List(7) { 300 }, capacityFirstBlocks = true)
        .let { if (tests == null) it else it.copy(capacityConfig = it.capacityConfig.copy(testsPerLesson = tests)) }

    @Test fun ruleOnlyWhenChanged() {
        assertNull(FitAll.userTests(s(), 1))
        assertEquals(4, FitAll.userTests(s(listOf(4, 5, 6, 6, 6)), 1))
        assertEquals(5, FitAll.userTests(s(listOf(4, 5, 6, 6, 6)), 2))
        assertNull("not a FitAll plan", FitAll.userTests(s(listOf(4, 5)).copy(fitAll = false), 1))
    }

    @Test fun realBlocksUseTheChosenCount() {
        val p = Planner(data)
        fun lessonTests(st: PlanSettings): List<Portion> = p.plan(PlanInput(prof, st, start, 8 * 60)).blocks.flatMap { it.portions }
            .filter { it.itemId.startsWith("tt:") && it.itemId.endsWith(":1") }
        val def = lessonTests(s()); val mine = lessonTests(s(listOf(4, 5, 6, 6, 6)))
        // a lesson test may be split over two blocks: every portion holds at most the chosen 4 questions
        val maxMine = mine.maxOfOrNull { it.tests ?: 0 } ?: 0
        val maxDef = def.maxOfOrNull { it.tests ?: 0 } ?: 0
        println("V14 USER TESTS: default max ${maxDef} per lesson-test portion (${def.size} portions), chosen 4 → max $maxMine (${mine.size} portions)")
        assertTrue("default counts are larger than 4 somewhere", maxDef > 4)
        assertTrue("chosen 4 → no lesson-test portion above 4 (+ rounding of a resize)", maxMine in 1..5)
    }
}
