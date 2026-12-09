package ir.konkur.engine

import java.time.LocalDate
import kotlin.math.*

/**
 * v7: prayer times computed on the phone (offline), PrayTimes.org algorithm with the Tehran (Institute of Geophysics)
 * method: Fajr 17.7°, Isha 14°, Maghrib 4.5° below the horizon, Iran Standard Time +3:30 (no daylight saving since 1401).
 * v58.1: the place is the home city the student chose in «پروفایل من» ([UserProfile.homeCity], [placeOf]); until one is
 * chosen a neutral default (Tehran) is used. Nothing personal is built in.
 * Times are minutes after local midnight, rounded to the minute.
 */
object PrayerTimes {
    data class Place(val name: String, val lat: Double, val lng: Double, val tzHours: Double)
    /** Iran Standard Time (no daylight saving) */
    const val IRAN_TZ = 3.5
    /** neutral default until the student chooses a city */
    val DEFAULT = Place("تهران", 35.6892, 51.3890, IRAN_TZ)

    /** the student's home city as a place (Iran time), or [DEFAULT] */
    fun placeOf(city: HomeCity?): Place =
        city?.takeIf { it.lat in -90.0..90.0 && it.lng in -180.0..180.0 }?.let { Place(it.name, it.lat, it.lng, IRAN_TZ) } ?: DEFAULT

    data class Day(val fajr: Int, val sunrise: Int, val dhuhr: Int, val asr: Int, val sunset: Int, val maghrib: Int, val isha: Int)

    private fun dsin(d: Double) = sin(Math.toRadians(d))
    private fun dcos(d: Double) = cos(Math.toRadians(d))
    private fun dtan(d: Double) = tan(Math.toRadians(d))
    private fun darcsin(x: Double) = Math.toDegrees(asin(x))
    private fun darccos(x: Double) = Math.toDegrees(acos(x.coerceIn(-1.0, 1.0)))
    private fun darctan2(y: Double, x: Double) = Math.toDegrees(atan2(y, x))
    private fun darccot(x: Double) = Math.toDegrees(atan(1 / x))
    private fun fix(a: Double, b: Double): Double { val r = a - b * floor(a / b); return if (r < 0) r + b else r }

    private fun julian(d: LocalDate): Double {
        var y = d.year; var m = d.monthValue; val day = d.dayOfMonth
        if (m <= 2) { y -= 1; m += 12 }
        val a = floor(y / 100.0); val b = 2 - a + floor(a / 4)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    /** returns (declination, equation of time in hours) */
    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fix(357.529 + 0.98560028 * d, 360.0)
        val q = fix(280.459 + 0.98564736 * d, 360.0)
        val l = fix(q + 1.915 * dsin(g) + 0.020 * dsin(2 * g), 360.0)
        val e = 23.439 - 0.00000036 * d
        val ra = fix(darctan2(dcos(e) * dsin(l), dcos(l)) / 15, 24.0)
        val eqt = q / 15 - ra
        val decl = darcsin(dsin(e) * dsin(l))
        return decl to eqt
    }

    fun forDate(date: LocalDate, place: Place = DEFAULT): Day {
        val jd = julian(date) - place.lng / (15 * 24)
        fun midDay(t: Double): Double { val eqt = sunPosition(jd + t).second; return fix(12 - eqt, 24.0) }
        fun sunAngleTime(angle: Double, t: Double, ccw: Boolean): Double {
            val decl = sunPosition(jd + t).first
            val noon = midDay(t)
            val tt = darccos((-dsin(angle) - dsin(decl) * dsin(place.lat)) / (dcos(decl) * dcos(place.lat))) / 15
            return noon + if (ccw) -tt else tt
        }
        fun asrTime(factor: Double, t: Double): Double {
            val decl = sunPosition(jd + t).first
            val angle = -darccot(factor + dtan(abs(place.lat - decl)))
            return sunAngleTime(angle, t, false)
        }
        // two refinement passes, starting from the usual default hours
        var f = 5.0; var sr = 6.0; var dh = 12.0; var asr = 13.0; var ss = 18.0; var mg = 18.0; var ish = 18.0
        repeat(2) {
            f = sunAngleTime(17.7, f / 24, true); sr = sunAngleTime(0.833, sr / 24, true); dh = midDay(dh / 24)
            asr = asrTime(1.0, asr / 24); ss = sunAngleTime(0.833, ss / 24, false); mg = sunAngleTime(4.5, mg / 24, false)
            ish = sunAngleTime(14.0, ish / 24, false)
        }
        val adj = place.tzHours - place.lng / 15
        fun m(h: Double) = ((h + adj) * 60).roundToInt().coerceIn(0, 24 * 60 - 1)
        return Day(m(f), m(sr), m(dh), m(asr), m(ss), m(mg), m(ish))
    }

    fun forEpochDay(day: Long, place: Place = DEFAULT): Day = forDate(LocalDate.ofEpochDay(day), place)

    /**
     * Prayer slots for the day timeline (when the setting is on): ظهر و عصر at Dhuhr, مغرب و عشا at Maghrib, صبح at
     * Fajr only when the student is awake by then. Each slot [minutes] long.
     */
    fun slots(day: Long, wakeMinute: Int, minutes: Int = 15, place: Place = DEFAULT): List<RoutineItem> {
        val p = forEpochDay(day, place)
        val out = mutableListOf<RoutineItem>()
        if (p.fajr >= wakeMinute) out += RoutineItem(p.fajr, p.fajr + minutes, "prayer", "نماز صبح")
        out += RoutineItem(p.dhuhr, p.dhuhr + minutes, "prayer", "نماز ظهر و عصر")
        out += RoutineItem(p.maghrib, p.maghrib + minutes, "prayer", "نماز مغرب و عشا")
        return out
    }
}
