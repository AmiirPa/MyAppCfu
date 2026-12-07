package ir.konkur.engine

import org.junit.Assert.assertTrue
import org.junit.Test

/** v9 (the user): the time shortfall is never hidden — the shown text carries the per-day hours and the deferred-lesson count */
class V9HonestTest {
    @Test fun lowCapacityShowsTheNumbers() {
        val (r, _) = V9Hours.plan(60)
        val st = r.stats
        println("HONEST 60′: one pass ${st.onePassPerDay}′/day, three ${st.threePassPerDay}′/day, planned ${st.plannedPerDay}′/day, deferred ${st.deferredLessons} (${st.deferredSavedMinutes}′)")
        r.warnings.take(3).forEach { println("  W: $it") }
        assertTrue(st.threePassPerDay > st.plannedPerDay && st.onePassPerDay > 0)
        val text = (r.warnings + r.messages).joinToString("\n")
        assertTrue("per-day hours shown", text.contains(Fa.duration(st.threePassPerDay)) && text.contains(Fa.duration(st.onePassPerDay)))
        // user rule main 2026-12-03 21:08 «pass 1 must fit the whole syllabus»: with own hours no lesson is cut to a «خواندن سریع»
        // reading any more (deferredLessons = 0), so the low-capacity honesty is the lessons that do NOT get a full first reading
        if (st.deferredLessons > 0) assertTrue("deferred count shown", text.contains("${Fa.digits(st.deferredLessons)} درس"))
        else assertTrue("lessons not fully read shown", st.lessonsFull < st.lessonsTotal && text.contains("${Fa.digits(st.lessonsTotal - st.lessonsFull)} درس کامل جا نمی‌شود"))
    }
}
