package ir.konkur.engine

import org.junit.Assert.assertEquals
import org.junit.Test

/** v11 (gz audit): «done» is idempotent per block; the streak resets after a day with no study. */
class V11AppLogicTest {
    @Test fun doneTwiceCountsOnce() {
        val items = listOf(ProgressCredit.Item("rd:riazi10:1:1", 0.5))
        val first = ProgressCredit.apply(emptyMap(), items, oldCredit = emptyMap(), newCredit = mapOf("rd:riazi10:1:1" to 1.0))
        assertEquals(0.5, first.getValue("rd:riazi10:1:1"), 1e-9)
        // the block now remembers it credited 1.0: the same «done» again changes nothing
        val again = ProgressCredit.apply(first, items, oldCredit = mapOf("rd:riazi10:1:1" to 1.0), newCredit = mapOf("rd:riazi10:1:1" to 1.0))
        assertEquals(emptyMap<String, Double>(), again)
        // changing the log to «half» moves the progress back by the difference only
        val half = ProgressCredit.apply(first, items, oldCredit = mapOf("rd:riazi10:1:1" to 1.0), newCredit = mapOf("rd:riazi10:1:1" to 0.5))
        assertEquals(0.25, half.getValue("rd:riazi10:1:1"), 1e-9)
    }

    @Test fun streakResetsAfterGap() {
        val today = 20000L
        val planned = mapOf(today to 100, today - 1 to 100, today - 3 to 100, today - 4 to 100)
        val done = mapOf(today to 100, today - 1 to 100, today - 3 to 100, today - 4 to 100) // today−2: nothing planned, nothing done
        assertEquals(2, ProgressCalc.streak(planned, done, today))
        val plan = planned.map { (d, m) -> PlannedBlock(d, 600, 600 + m, "math", "t", emptyList(), 5, "p", 1) }
        val logs = done.map { (d, m) -> StudyLog(d, "rd:riazi10:1:1", "math", TaskKind.READ_TEXTBOOK, TaskStatus.DONE, m, m, 100) }
        assertEquals(2, Analytics.streak(plan, logs, today))
        // no gap: 5 days in a row
        val full = (0..4).associate { (today - it) to 100 }
        assertEquals(5, ProgressCalc.streak(full, full, today))
    }
}
