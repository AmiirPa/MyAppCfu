package ir.konkur.planner.notify

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/** the alarm time of a session in Asia/Tehran (UTC+03:30, no DST since 2022), midnight roll-over, minutes ≥ 24:00 */
class SessionClockTest {
    private val tehran = ZoneId.of("Asia/Tehran")
    private val day = LocalDate.of(2026, 12, 11).toEpochDay()

    @Test fun tehranWallClock() {
        val ms = SessionClock.millis(day, 16 * 60 + 15, tehran)
        assertEquals(ZonedDateTime.of(2026, 12, 11, 12, 45, 0, 0, ZoneId.of("UTC")).toInstant().toEpochMilli(), ms)
        assertEquals(16 * 60 + 15, SessionClock.minuteOf(ms, tehran))
        assertEquals(day, SessionClock.dayOf(ms, tehran))
    }

    @Test fun noDstInSummer() {
        val summer = LocalDate.of(2026, 6, 21).toEpochDay()
        val ms = SessionClock.millis(summer, 8 * 60, tehran)
        assertEquals(ZonedDateTime.of(2026, 6, 21, 4, 30, 0, 0, ZoneId.of("UTC")).toInstant().toEpochMilli(), ms)
    }

    @Test fun midnightRollOver() {
        assertEquals(SessionClock.millis(day + 1, 10, tehran), SessionClock.millis(day, 24 * 60 + 10, tehran))
        assertEquals(SessionClock.millis(day + 1, 0, tehran) - 60_000L, SessionClock.millis(day, 24 * 60 - 1, tehran))
        assertEquals(10, SessionClock.minuteOf(SessionClock.millis(day, 24 * 60 + 10, tehran), tehran))
    }
}
