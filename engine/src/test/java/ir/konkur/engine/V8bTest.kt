package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.max
import kotlin.math.roundToInt

/** v8b: regression tests for the medium audit items fixed in the continuation run */
class V8bTest {
    private val v = V5

    /** audit: «تکلیف شب» ran to 22:45, past the 22:30 limit before sleep */
    @Test fun homeworkNeverPast2230UnlessTheWindowIsLater() {
        val hw = v.plan.blocks.filter { it.kind == TaskKind.HOMEWORK || it.portions.any { p -> p.kind == TaskKind.HOMEWORK } }
        assertTrue("homework blocks exist", hw.isNotEmpty())
        var late = 0
        for (b in hw) {
            val lastWin = v.planner.dayInfo(b.epochDay, v.input).windows.maxOfOrNull { it.end } ?: 0
            if (b.end > max(22 * 60 + 30, lastWin)) { late++; println("late homework ${Fa.date(b.epochDay)} ends ${Fa.clock(b.end)} (window ${Fa.clock(lastWin)})") }
        }
        println("homework blocks ${hw.size}, past 22:30: $late")
        assertEquals(0, late)
    }

    /** audit: TIRED took today's done minutes off twice (once in the override total, once again in the planner) */
    @Test fun tiredSubtractsTodaysMinutesOnce() {
        val inp = v.input.copy(startMinute = 15 * 60, usedToday = 120)
        val full = v.planner.dayInfo(v.start, inp.copy(usedToday = 0)).budget
        val res = CheckIns.apply(v.planner, inp, v.start, CheckInKind.TIRED)
        val total = res.override.totalMinutes!!
        println("TIRED: whole-day budget $full → override total $total (used today 120)")
        assertEquals(max(20, (full * 0.55).roundToInt() / 5 * 5), total)
        val buggy = max(20, (v.planner.dayInfo(v.start, inp).budget * 0.55).roundToInt() / 5 * 5)
        assertTrue("not computed from the already-reduced budget ($buggy)", total >= buggy)
    }
}
