package ir.konkur.planner.notify

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * MyAppCfu: the wall-clock ↔ epoch math every alarm and notification uses (a session «day + minute of day» → the instant
 * its alarm fires, and back), in one place with the zone passed in so it is unit-tested for Asia/Tehran (UTC+03:30, no
 * DST since 2022), midnight roll-over and minutes past 24:00. The app passes the phone's zone (ZoneId.systemDefault()).
 */
object SessionClock {
    /** the instant of [minute] (may be ≥ 1440 = the next day) on epoch day [day] in [zone] */
    fun millis(day: Long, minute: Int, zone: ZoneId): Long {
        val d = day + Math.floorDiv(minute, 1440)
        val m = Math.floorMod(minute, 1440)
        return LocalDate.ofEpochDay(d).atStartOfDay(zone).plusMinutes(m.toLong()).toInstant().toEpochMilli()
    }
    /** minute of day of [ms] in [zone] */
    fun minuteOf(ms: Long, zone: ZoneId): Int = Instant.ofEpochMilli(ms).atZone(zone).toLocalTime().let { it.hour * 60 + it.minute }
    /** epoch day of [ms] in [zone] */
    fun dayOf(ms: Long, zone: ZoneId): Long = Instant.ofEpochMilli(ms).atZone(zone).toLocalDate().toEpochDay()
}
