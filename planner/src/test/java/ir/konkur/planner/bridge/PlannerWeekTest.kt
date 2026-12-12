package ir.konkur.planner.bridge

import ir.konkur.engine.Level
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** roadmap merge: «هفتگی و ضرایب» is a view of the ONE planner (PlannerWeek) + the old planner's weak subjects move once */
class PlannerWeekTest {
    private val sat = LocalDate.of(2026, 11, 28).toEpochDay()   // شنبه
    private val wed = sat + 4                                     // چهارشنبه

    private fun s(id: Long, day: Long, start: Int, end: Int, subject: String?, status: String = "PENDING",
                  donePct: Int = if (status == "DONE") 100 else 0, optional: Boolean = false) =
        PlannerWeek.Session(id, day, start, end, subject, "جلسه $id", status, donePct, optional = optional)

    private val names = mapOf("literature" to "علوم و فنون ادبی", "arabic" to "عربی", "dini" to "دین و زندگی")
    private fun build(sessions: List<PlannerWeek.Session>, today: Long = wed, now: Int = 12 * 60, konkur: Long? = null) =
        PlannerWeek.build(today, now, sessions, { names[it] ?: it }, { mapOf("literature" to 8, "arabic" to 5)[it] }, konkur)

    @Test
    fun week_runsSaturdayToFriday_andTodayIsMarked() {
        assertEquals(sat, PlannerWeek.weekStart(wed))
        assertEquals(sat, PlannerWeek.weekStart(sat))
        assertEquals(sat, PlannerWeek.weekStart(sat + 6))           // جمعه
        assertEquals(sat + 7, PlannerWeek.weekStart(sat + 7))
        val w = build(emptyList())
        assertEquals(7, w.days.size)
        assertEquals(listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه"), w.days.map { it.name })
        assertEquals(4, w.todayIndex)
        assertEquals(listOf(4), w.days.filter { it.isToday }.map { it.index })
    }

    @Test
    fun onlyThisWeeksSessions_sortedByStart() {
        val w = build(listOf(
            s(1, wed, 600, 660, "arabic"), s(2, wed, 480, 540, "literature"),
            s(3, sat - 1, 480, 540, "arabic"),        // last week
            s(4, sat + 7, 480, 540, "arabic")         // next week
        ))
        assertEquals(listOf(2L, 1L), w.days[4].sessions.map { it.id })
        assertEquals(2, w.days.sumOf { it.sessions.size })
    }

    /** today's progress is the planner's own count: done ÷ planned sessions, light extras left out */
    @Test
    fun todayProgress_matchesPlannerDaySummary() {
        val w = build(listOf(
            s(1, wed, 480, 540, "literature", "DONE"),
            s(2, wed, 560, 620, "arabic", "PARTIAL", donePct = 50),
            s(3, wed, 800, 860, "arabic"),
            s(4, wed, 900, 915, "arabic", optional = true)   // light extra: not counted
        ))
        assertEquals(3, w.todayPlanned)
        assertEquals(1, w.todayDone)
        assertEquals(1f / 3f, w.todayFraction, 1e-6f)
        val day = w.days[4]
        assertEquals(60 + 60 + 60, day.plannedMinutes)
        assertEquals(60 + 30, day.doneMinutes)
    }

    @Test
    fun noSessionToday_progressIsZero_notNaN() {
        val w = build(listOf(s(1, sat, 480, 540, "arabic", "DONE")))
        assertEquals(0, w.todayPlanned)
        assertEquals(0f, w.todayFraction, 0f)
        assertEquals(1, w.days[0].done)
    }

    /** subject shares come from this week's planned minutes, with «دروس» names and «ضریب درس‌ها» coefficients */
    @Test
    fun shares_fromPlannedMinutes_addUpTo100_withNamesAndCoefficients() {
        val w = build(listOf(
            s(1, sat, 480, 570, "literature"),      // 90
            s(2, wed, 480, 540, "arabic"),          // 60
            s(3, wed, 600, 660, "arabic", "DONE"),  // 60
            s(4, sat + 6, 480, 510, "dini"),        // 30
            s(5, wed, 900, 960, "dini", optional = true),   // light extra: not in the shares
            s(6, wed, 700, 720, null)               // no subject: not in the shares
        ))
        assertEquals(listOf("arabic", "literature", "dini"), w.shares.map { it.subjectId })
        assertEquals(listOf(120, 90, 30), w.shares.map { it.minutes })
        assertEquals(100, w.shares.sumOf { it.sharePercent })
        assertEquals(listOf(50, 38, 12), w.shares.map { it.sharePercent })
        assertEquals("عربی", w.shares[0].name)
        assertEquals(5, w.shares[0].coefficient)
        assertEquals(8, w.shares[1].coefficient)
        assertNull("no Konkur coefficient for a general subject", w.shares[2].coefficient)
    }

    @Test
    fun sharePercents_largestRemainder_alwaysSum100() {
        val p = PlannerWeek.sharePercents(mapOf("a" to 1, "b" to 1, "c" to 1), 3).toMap()
        assertEquals(100, p.values.sum())
        assertTrue(p.values.all { it in 33..34 })
        assertEquals(listOf(0), PlannerWeek.sharePercents(mapOf("a" to 0), 0).map { it.second })
    }

    @Test
    fun daysToKonkur_fromPlannerDate_nullWhenUnknownOrPast() {
        assertEquals(10, build(emptyList(), konkur = wed + 10).daysToKonkur)
        assertNull(build(emptyList(), konkur = null).daysToKonkur)
        assertNull(build(emptyList(), konkur = wed - 1).daysToKonkur)
    }

    @Test
    fun oldWeakSubjects_mapToPlannerSubjects() {
        assertEquals(setOf("literature", "philosophy_logic", "economy", "math", "farsi"),
            LegacyMove.plannerSubjectsOfOldWeak(setOf("fonoon", "philosophy", "economics", "math", "farsi", "farhangian")))
        assertTrue(LegacyMove.plannerSubjectsOfOldWeak(emptySet()).isEmpty())
    }

    /** a level the student chose in the planner is never changed; only subjects with no level become «ضعیف» */
    @Test
    fun oldWeakSubjects_neverOverrideAChosenLevel() {
        val levels = mapOf("math" to Level.GOOD, "arabic" to Level.MEDIUM)
        val next = LegacyMove.levelsWithOldWeak(levels, setOf("math", "arabic", "literature"))
        assertEquals(Level.GOOD, next["math"])
        assertEquals(Level.MEDIUM, next["arabic"])
        assertEquals(Level.WEAK, next["literature"])
        assertEquals(3, next.size)
        assertSame(levels, LegacyMove.levelsWithOldWeak(levels, setOf("math")))
        assertFalse(LegacyMove.levelsWithOldWeak(emptyMap(), emptySet()).containsKey("math"))
    }
}
