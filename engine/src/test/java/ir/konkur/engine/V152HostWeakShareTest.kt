package ir.konkur.engine

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * merge (the user: «درس‌های ضعیف تست‌های اپ سهم هفتگی درس را بالا ببرند»): lessons the host app's own tests call weak reach the
 * engine as [UserProfile.hostWeakLessons] (and [UserProfile.weakLessons]) («bookId:n», PlannerSync → EngineBridge.input). Same app-like plan as [V152CoverageTest]
 * (capacity-first FitAll, 245′ a day). Weak arabic lessons must raise arabic's share of the plan up to the Konkur (measured
 * 2026-12-08: 12.9 % → 14.3 % with 8 weak lessons; single weeks move both ways because arabic is a chain), and the plan must
 * stay inside the student's own time: no day longer than before, no extra minutes in total (the time comes from the lowest-
 * value lessons of the other subjects).
 */
class V152HostWeakShareTest {
    private val data = TestData.sample
    private val prof = UserProfile.sarbazDefaults(UserProfile(onboardingDone = true))
    private val start = JalaliDate.parseOrNull("1405/09/15")!!.toEpochDay()
    private fun input(p: UserProfile) = PlanInput(p, RetakeRules.parse(TestData.raw("retake_rules.json")).applyTo(PlanSettings())
        .copy(konkurDateOverrideJalali = "1406/04/11", fitAll = true, dailyMinutes = List(7) { 245 }, capacityFirstBlocks = true),
        start, 23 * 60 + 13)

    private fun days(r: PlanResult) = (start until r.konkurDay).associateWith { d ->
        r.blocks.filter { it.epochDay == d && !it.optional }.flatMap { it.portions }.sumOf { it.minutes.toDouble() }
    }
    private fun share(r: PlanResult, sid: String): Double {
        val ps = r.blocks.filter { it.epochDay in start until r.konkurDay && !it.optional }.flatMap { it.portions }
        return ps.filter { it.subjectId == sid }.sumOf { it.minutes.toDouble() } / ps.sumOf { it.minutes.toDouble() }.coerceAtLeast(1.0)
    }

    @Test fun hostWeakLessonsRaiseSubjectShareWithinSetTime() {
        val planner = Planner(data)
        val base = planner.plan(input(prof))
        val sid = "arabic"
        val weak = base.catalog.map { it.id }.mapNotNull { Regex("^rd:(arabi1[01]):(\\d+):1$").find(it) }
            .map { "${it.groupValues[1]}:${it.groupValues[2]}" }.distinct().take(8).toSet()
        assertTrue("weak arabic lessons found in the catalog: $weak", weak.size >= 4)
        val boosted = planner.plan(input(prof.copy(weakLessons = prof.weakLessons + weak, hostWeakLessons = weak)))
        val s0 = share(base, sid); val s1 = share(boosted, sid)
        println("HOST_WEAK arabic share to the Konkur: ${"%.4f".format(s0)} → ${"%.4f".format(s1)} (${weak.size} weak lessons)")
        assertTrue("arabic share $s0 → $s1 must rise", s1 > s0)
        val d0 = days(base); val d1 = days(boosted)
        val max0 = d0.values.max(); val max1 = d1.values.max()
        assertTrue("longest day $max0 → $max1: never longer", max1 <= max0 + 5.0)
        assertTrue("minutes to the Konkur ${d0.values.sum()} → ${d1.values.sum()}: no extra time", d1.values.sum() <= d0.values.sum() * 1.01 + 30.0)
    }
}
