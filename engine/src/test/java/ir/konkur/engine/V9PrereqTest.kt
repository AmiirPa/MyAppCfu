package ir.konkur.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** v9 (the user, hard): no lesson's first full reading comes before all its prerequisites' first full readings */
class V9PrereqTest {
    private fun count(r: PlanResult, inp: PlanInput, label: String): Int {
        val v = PrereqOrder.violations(V5.d, r.catalog, r.blocks, inp.progress)
        val edges = PrereqOrder.edges(V5.d, PrereqOrder.finishDays(V5.d, r.catalog, r.blocks, inp.progress).keys)
        println("PREREQ $label: edges ${edges.values.sumOf { it.size }}, violations ${v.size}, bridged ${r.stats.prereqBridged} ${v.take(5)}")
        return v.size
    }

    @Test fun edgesCoverSequentialChains() {
        val keys = V5.d.books.flatMap { b -> b.lessons.map { "${b.id}:${it.n}" } }.toSet() + (1..11).map { "pre:math:$it" }
        val e = PrereqOrder.edges(V5.d, keys)
        assertTrue("riazi11:3 ← riazi10:4..6", e["riazi11:3"].orEmpty().containsAll(listOf("riazi10:4", "riazi10:5", "riazi10:6")))
        assertTrue("arabi12:1 ← arabi11:7", "arabi11:7" in e["arabi12:1"].orEmpty())
        assertTrue("fonoon12:1 ← fonoon11:10 (soft cross-grade promoted)", "fonoon11:10" in e["fonoon12:1"].orEmpty())
        assertTrue("in-book order riazi10:2 ← riazi10:1", "riazi10:1" in e["riazi10:2"].orEmpty())
        assertTrue("english12:3 ← english11:2", "english11:2" in e["english12:3"].orEmpty())
    }

    @Test fun defaultPlanHasNoViolation() {
        assertEquals(0, count(V5.plan, V5.input, "default"))
    }

    @Test fun everyHoursRowHasNoViolation() {
        val bad = listOf(120, 240, 360, 480, 600, 720).sumOf { m -> val (r, i) = V9Hours.plan(m); count(r, i, "hours $m") }
        assertEquals(0, bad)
    }

    @Test fun booksAwayAndReplanKeepOrder() {
        val (r0, inp) = V9Hours.plan(300)
        val d0 = inp.startDay + 14
        val ov = Whereabouts.booksAway(inp.copy(overrides = Whereabouts.apply(V5.planner, inp, d0, WhereChoice.WEEK_HOME)), d0, Whereabouts.weekEnd(d0), setOf("*"))
        val away = inp.copy(overrides = ov)
        assertEquals(0, count(V5.planner.plan(away), away, "books away"))
        val day10 = inp.startDay + 10
        val done = r0.blocks.filter { it.epochDay < day10 && !it.optional }.flatMap { it.portions }
            .groupBy { it.itemId }.mapValues { (_, l) -> ItemProgress(done = l.sumOf { it.fraction }.coerceAtMost(1.0)) }
        val re = inp.copy(startDay = day10, progress = done, settings = inp.settings.copy(dailyMinutes = List(7) { 480 }))
        assertEquals(0, count(V5.planner.plan(re), re, "replan day 10 at 480"))
    }
}
