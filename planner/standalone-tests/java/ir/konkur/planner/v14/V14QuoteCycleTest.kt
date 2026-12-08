package ir.konkur.planner.v14

import ir.konkur.engine.PlanSettings
import ir.konkur.planner.data.QuoteCycle
import ir.konkur.planner.data.V14Migration
import org.junit.Assert.*
import org.junit.Test

/** v14: the verse widget's «بعدی» per appWidgetId ([QuoteCycle]) — every tap a different entry, no repeat in a round */
class V14QuoteCycleTest {
    private class Store { val st = HashMap<Int, QuoteCycle.State?>(); val shown = HashMap<Int, Int?>() }
    private fun tap(s: Store, wid: Int, size: Int, seeds: Iterator<Long>): Int {
        val (i, ns) = QuoteCycle.next(size, s.st[wid], s.shown[wid]) { seeds.next() }
        s.st[wid] = ns; s.shown[wid] = i; return i
    }

    @Test fun everyTapDiffersAndNoRepeatUntilExhausted() {
        val seeds = generateSequence(11L) { it * 31 + 7 }.iterator()
        for (size in listOf(2, 3, 7, 50)) {
            val s = Store(); s.shown[5] = 0      // the shared verse is on screen before the first tap
            var prev = 0
            val round = ArrayList<Int>()
            repeat(size * 4) {
                val i = tap(s, 5, size, seeds)
                assertNotEquals("size $size: tap ${it + 1} shows the same entry", prev, i)
                prev = i
                round += i
            }
            // inside each walk of [size] taps no entry comes twice (the skipped on-screen one counts as seen)
            val first = round.take(size - 1)
            assertEquals("size $size: no repeat in the first round $first", first.size, first.toSet().size)
        }
    }

    @Test fun widgetsAreIndependent() {
        val seeds = generateSequence(3L) { it * 17 + 1 }.iterator()
        val s = Store()
        val a1 = tap(s, 11, 100, seeds); val b1 = tap(s, 22, 100, seeds)
        val a2 = tap(s, 11, 100, seeds)
        assertNotEquals(a1, a2)
        // widget 22 did not move while 11 was tapped
        assertEquals(b1, s.shown[22])
        assertEquals(1, s.st[22]!!.pos)
        assertEquals(2, s.st[11]!!.pos)
    }

    @Test fun poolChangeStartsANewRound() {
        val seeds = generateSequence(5L) { it + 1 }.iterator()
        val s = Store()
        repeat(3) { tap(s, 1, 10, seeds) }
        val i = tap(s, 1, 4, seeds)        // filter changed → smaller pool
        assertTrue(i in 0 until 4); assertEquals(1, s.st[1]!!.pos)
    }

    @Test fun singleEntryPool() {
        val (i, ns) = QuoteCycle.next(1, null, 0) { 9L }
        assertEquals(0, i); assertEquals(1, ns.pos)
    }
}

