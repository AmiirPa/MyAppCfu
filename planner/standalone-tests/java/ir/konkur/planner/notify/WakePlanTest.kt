package ir.konkur.planner.notify

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class WakePlanTest {
    private val wake = { _: LocalDate -> 6 * 60 }
    private val sleep = { _: LocalDate -> 22 * 60 + 30 }

    @Test fun calmEvening() {
        val now = LocalDateTime.of(2026, 12, 1, 21, 0)
        val f = WakePlan.next(now, WakePlan.Settings(), wake, sleep)
        assertEquals(listOf(WakePlan.Kind.BED_PREP, WakePlan.Kind.WAKE), f.map { it.kind })
        assertEquals(LocalDateTime.of(2026, 12, 1, 22, 0), f[0].at)
        assertEquals(LocalDateTime.of(2026, 12, 2, 6, 0), f[1].at)
    }

    @Test fun strongBedAddsLightsOut() {
        val now = LocalDateTime.of(2026, 12, 1, 22, 10)
        val f = WakePlan.next(now, WakePlan.Settings(bedMode = WakePlan.STRONG), wake, sleep)
        assertTrue(f.any { it.kind == WakePlan.Kind.LIGHTS_OUT && it.at == LocalDateTime.of(2026, 12, 1, 22, 30) })
        // prep for tonight already passed → tomorrow's prep
        assertEquals(LocalDateTime.of(2026, 12, 2, 22, 0), f.first { it.kind == WakePlan.Kind.BED_PREP }.at)
    }

    @Test fun sleepAfterMidnightBelongsToTheSameNight() {
        val now = LocalDateTime.of(2026, 12, 1, 23, 0)
        val f = WakePlan.next(now, WakePlan.Settings(wakeOn = false), wake) { 30 }
        assertEquals(LocalDateTime.of(2026, 12, 2, 0, 0), f.single().at)
    }

    @Test fun wakeAfterTodaysTimeGoesToTomorrow() {
        val f = WakePlan.next(LocalDateTime.of(2026, 12, 1, 6, 0), WakePlan.Settings(bedOn = false), wake, sleep)
        assertEquals(LocalDateTime.of(2026, 12, 2, 6, 0), f.single().at)
    }

    @Test fun modes() {
        val calm = WakePlan.Settings(); val strong = WakePlan.Settings(wakeMode = WakePlan.STRONG)
        assertTrue(WakePlan.canSnooze(calm, 1)); assertFalse(WakePlan.canSnooze(calm, 2))
        assertTrue(WakePlan.canSnooze(strong, 0)); assertFalse(WakePlan.canSnooze(strong, 1))
        assertTrue(strong.repeatsUntilDismissed); assertFalse(calm.repeatsUntilDismissed)
        assertEquals(3, strong.holdSeconds); assertEquals(0, calm.holdSeconds)
        assertTrue(calm.startVolume < 0.5f && calm.rampSeconds > 0); assertEquals(1f, strong.startVolume)
    }

    @Test fun linesNeverRepeatUntilPoolUsed() {
        for (pool in listOf(WakePlan.wakeLines, WakePlan.bedPrepLines, WakePlan.lightsOutLines)) {
            var used = emptySet<Int>(); val seen = mutableListOf<Int>()
            repeat(pool.size) { val (i, u) = WakePlan.pick(pool.size, used) { n -> n - 1 }; used = u; seen += i }
            assertEquals(pool.size, seen.toSet().size)
            pool.forEach { assertFalse(it, it.contains('(') || it.contains('（')) }
        }
    }
}
