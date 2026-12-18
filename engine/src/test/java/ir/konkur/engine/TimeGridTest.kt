package ir.konkur.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * MyAppCfu 2026-12-11 (the user's session «۱۶:۱۱ تا ۱۶:۴۵»; a plan whose day read 08:29, 09:26, 10:27 …): sessions start on
 * whole 5 minutes, inside the study windows, never before «now» on a re-plan of today, never overlapping, lengths kept.
 */
class TimeGridTest {
    private fun b(s: Int, e: Int, brk: Int = 0, kind: TaskKind = TaskKind.READ_TEXTBOOK, opt: Boolean = false) =
        PlannedBlock(100, s, e, "math", "t", emptyList(), brk, "p", 1, kind = kind, optional = opt)

    @Test fun snapsToTheGridKeepingLengthsAndBreaks() {
        val w = listOf(TimeRange(16 * 60 + 11, 21 * 60))
        val day = listOf(b(971, 1005, 10), b(1015, 1050, 5), b(1055, 1065, 0, TaskKind.TEST_TALIFI), b(1065, 1075, 0, TaskKind.ANALYSIS))
        val out = TimeGrid.snapDay(day, w)
        assertEquals(listOf(975, 1015, 1055, 1065), out.map { it.start })
        assertEquals(day.map { it.minutes }, out.map { it.minutes })
        for (i in 1 until out.size) assertTrue(out[i].start >= out[i - 1].end)
        // a break never shrinks below 5 or by more than 4
        assertTrue(out[1].start - out[0].end >= 6)
        assertEquals(out[1].start - out[0].end, out[0].breakAfter)
    }

    @Test fun neverPastTheWindowAndFixedBlocksStay() {
        // a full window cannot take the extra minutes → the day stays as laid out
        val w = listOf(TimeRange(8 * 60 + 1, 8 * 60 + 31))
        val full = listOf(b(481, 511))
        assertEquals(full, TimeGrid.snapDay(full, w))
        // a micro dead-time block outside the windows is not moved
        val micro = b(5 * 60 + 21, 6 * 60 + 1, kind = TaskKind.MICRO, opt = true)
        val day = listOf(micro, b(7 * 60 + 3, 7 * 60 + 33))
        val out = TimeGrid.snapDay(day, listOf(TimeRange(7 * 60, 13 * 60)))
        assertEquals(micro, out[0]); assertEquals(7 * 60, out[1].start)   // up to 4 minutes earlier when the window allows
    }

    @Test fun replanFromAnOddMinuteStartsOnTheGrid() {
        val planner = Planner(TestData.sample)
        val start = JalaliDate(1405, 9, 20).toEpochDay()
        val sm = 16 * 60 + 11
        val inp = PlanInput(TestData.profile(), PlanSettings(), start, startMinute = sm)
        val r = planner.plan(inp)
        val days = r.blocks.filter { it.epochDay < start + 14 && it.kind != TaskKind.MICRO }.groupBy { it.epochDay }
        var total = 0; var onGrid = 0
        for ((d, l0) in days) {
            val l = l0.sortedBy { it.start }
            val win = planner.dayInfo(d, inp).windows + planner.inClassWindows(d, inp)
            for ((i, x) in l.withIndex()) {
                total++; if (x.start % 5 == 0) onGrid++
                if (d == start) assertTrue("before now: ${Fa.clock(x.start)}", x.start >= sm)
                assertTrue("outside the study time: ${Fa.clock(x.start)}-${Fa.clock(x.end)}", win.any { x.start >= it.start && x.end <= it.end } || x.optional)
                if (i > 0 && !x.optional && !l[i - 1].optional) assertTrue("overlap at ${Fa.clock(x.start)}", x.start >= l[i - 1].end)
            }
        }
        val first = days[start]!!.minByOrNull { it.start }!!
        assertEquals(16 * 60 + 15, first.start)
        assertTrue("on the grid $onGrid / $total", onGrid >= total * 95 / 100)
    }
}
