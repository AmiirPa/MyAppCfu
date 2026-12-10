package ir.konkur.planner.bridge

import ir.konkur.planner.data.DaySummary
import java.time.DayOfWeek
import java.time.LocalDate

/**
 * Merge «یک برنامه‌ریز» (roadmap merge): the host's «هفتگی و ضرایب» section is a VIEW of this planner, not a second
 * planner. It shows this week's planner sessions (Saturday → Friday), today's progress counted exactly like the planner's
 * Today card ([DaySummary.counts]), each subject's share of this week's planned minutes with its name from the host's
 * «دروس» and its coefficient from «ضریب درس‌ها». It never sets or suggests a number of study hours: the minutes are the
 * ones the planner already placed inside the student's own time.
 *
 * Pure (no Android, no Room): [build] is unit-tested on the JVM (PlannerWeekTest); [PlannerWeekLoader] reads the database.
 */
object PlannerWeek {
    /** one planner session, as stored ([ir.konkur.planner.data.BlockEntity]) */
    data class Session(
        val id: Long,
        val day: Long,
        val start: Int,
        val end: Int,
        val subjectId: String?,
        val title: String,
        val status: String,
        val donePct: Int = 0,
        val started: Boolean = false,
        val optional: Boolean = false,
        val hostLessonId: String? = null
    ) {
        val minutes: Int get() = (end - start).coerceAtLeast(0)
    }

    /** one day of the week; [index] 0 = شنبه … 6 = جمعه */
    data class Day(
        val epochDay: Long,
        val index: Int,
        val name: String,
        val isToday: Boolean,
        val sessions: List<Session>,
        val planned: Int,
        val done: Int,
        val plannedMinutes: Int,
        val doneMinutes: Int
    )

    /** a subject's share of this week's planned minutes; [coefficient] null = no Konkur coefficient (general / نهایی-only) */
    data class SubjectShare(
        val subjectId: String,
        val name: String,
        val minutes: Int,
        val sharePercent: Int,
        val coefficient: Int?
    )

    data class Snapshot(
        val today: Long,
        val todayIndex: Int,
        val days: List<Day>,
        val shares: List<SubjectShare>,
        /** today's planned / done sessions, the planner's own count (light extras excluded) */
        val todayPlanned: Int,
        val todayDone: Int,
        /** days left to the Konkur date the planner uses; null when unknown */
        val daysToKonkur: Int?
    ) {
        val todayFraction: Float get() = if (todayPlanned <= 0) 0f else (todayDone.toFloat() / todayPlanned).coerceIn(0f, 1f)
        val weekPlannedMinutes: Int get() = days.sumOf { it.plannedMinutes }
    }

    val DAY_NAMES = listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه")

    /** 0 = شنبه … 6 = جمعه */
    fun dayIndex(epochDay: Long): Int = when (LocalDate.ofEpochDay(epochDay).dayOfWeek) {
        DayOfWeek.SATURDAY -> 0
        DayOfWeek.SUNDAY -> 1
        DayOfWeek.MONDAY -> 2
        DayOfWeek.TUESDAY -> 3
        DayOfWeek.WEDNESDAY -> 4
        DayOfWeek.THURSDAY -> 5
        else -> 6
    }

    /** the Saturday that starts the (Iranian) week of [epochDay] */
    fun weekStart(epochDay: Long): Long = epochDay - dayIndex(epochDay)

    /**
     * Builds the week view of [today] from the planner's [sessions] (any days; only this week's are used).
     * [nameOf] = the subject's name (host «دروس» first), [coefficientOf] = its «ضریب درس‌ها» value or null.
     * Shares count planned sessions only (light extras left out, as in the planner's own counts) and add up to 100.
     */
    fun build(
        today: Long,
        nowMinute: Int,
        sessions: List<Session>,
        nameOf: (String) -> String,
        coefficientOf: (String) -> Int?,
        konkurDay: Long? = null
    ): Snapshot {
        val ws = weekStart(today)
        val week = sessions.filter { it.day in ws..(ws + 6) }
        val days = (0..6).map { i ->
            val d = ws + i
            val list = week.filter { it.day == d }.sortedWith(compareBy({ it.start }, { it.id }))
            // past days: their whole time has passed (nothing is «ahead»); today: the real minute; future: nothing passed
            val now = when {
                d < today -> 24 * 60
                d == today -> nowMinute
                else -> -1
            }
            val c = DaySummary.counts(list.map { s ->
                DaySummary.Session(s.start, s.end, s.status, s.started, s.minutes, s.donePct, s.optional)
            }, now)
            Day(d, i, DAY_NAMES[i], d == today, list, c.planned, c.done, c.plannedMin, c.doneMin)
        }
        val bySubject = LinkedHashMap<String, Int>()
        for (s in week) {
            if (s.optional) continue
            val id = s.subjectId?.takeIf { it.isNotBlank() } ?: continue
            bySubject[id] = (bySubject[id] ?: 0) + s.minutes
        }
        val total = bySubject.values.sum()
        val shares = sharePercents(bySubject, total).map { (id, pct) ->
            SubjectShare(id, nameOf(id), bySubject.getValue(id), pct, coefficientOf(id))
        }.sortedWith(compareByDescending<SubjectShare> { it.minutes }.thenBy { it.name })
        val t = days.first { it.isToday }
        val left = konkurDay?.let { (it - today).toInt() }?.takeIf { it >= 0 }
        return Snapshot(today, dayIndex(today), days, shares, t.planned, t.done, left)
    }

    /** whole percents that add up to exactly 100 (largest remainder); empty / zero total → all 0 */
    internal fun sharePercents(minutes: Map<String, Int>, total: Int): List<Pair<String, Int>> {
        if (total <= 0) return minutes.keys.map { it to 0 }
        val raw = minutes.map { (k, v) -> k to v * 100.0 / total }
        val floor = raw.map { (k, v) -> k to v.toInt() }.toMutableList()
        var left = 100 - floor.sumOf { it.second }
        val order = raw.indices.sortedByDescending { raw[it].second - raw[it].second.toInt() }
        for (i in order) {
            if (left <= 0) break
            floor[i] = floor[i].first to floor[i].second + 1
            left--
        }
        return floor
    }
}
