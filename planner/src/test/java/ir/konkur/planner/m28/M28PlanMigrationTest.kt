package ir.konkur.planner.m28

import ir.konkur.engine.DaySchedule
import ir.konkur.engine.Level
import ir.konkur.engine.PlanSettings
import ir.konkur.engine.Target
import ir.konkur.engine.TimeRange as ETime
import ir.konkur.engine.UserProfile
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class M28PlanMigrationTest {
    private val today = LocalDate.of(2026, 12, 31)

    @Test fun noOldPlanGivesDefaultsAndOfficialDate() {
        val c = M28PlanMigration.seed(null, null, today, "1406/04/12")
        assertFalse(c.setupDone)
        assertEquals("", c.examDate)
        assertEquals("1406/04/12", c.placeholderDate)
        assertEquals(PlannerConfig().days, c.days)
    }

    @Test fun invalidDatesAreIgnored() {
        val c = M28PlanMigration.seed(null, PlanSettings(konkurDateOverrideJalali = "1406/13/40"), today, "nonsense")
        assertEquals("", c.examDate)
        assertEquals("", c.placeholderDate)
    }

    @Test fun oldPlanIsCarriedOver() {
        val week = List(7) { i ->
            when (i) {
                6 -> DaySchedule(weekdayIndex = 7, isOff = true)
                else -> DaySchedule(
                    weekdayIndex = i + 1,
                    busy = listOf(ETime(7 * 60 + 15, 13 * 60)),
                    windows = listOf(ETime(16 * 60, 18 * 60), ETime(21 * 60, 22 * 60 + 30)),
                )
            }
        }
        val p = UserProfile(
            onboardingDone = true, target = Target.KONKUR, wakeMinute = 6 * 60, sleepMinute = 23 * 60 + 30,
            week = week, levels = mapOf("some_unknown_subject" to Level.WEAK, "other" to Level.EXCELLENT, "mid" to Level.MEDIUM),
            weeklyReviewDay = 6,
        )
        val s = PlanSettings(konkurDateOverrideJalali = "1406/04/20", reviewIntervals = listOf(0, 1, 3, 7, 14, 30, 60))
        val c = M28PlanMigration.seed(p, s, today, "1406/04/12")
        assertTrue(c.setupDone)
        assertEquals("1406/04/20", c.examDate)
        assertEquals(100, c.splitA28)
        assertEquals(6 * 60, c.wakeTime)
        assertEquals(23 * 60 + 30, c.sleepStart)
        assertEquals(-1, c.levels["some_unknown_subject"])
        assertEquals(1, c.levels["other"])
        assertEquals(0, c.levels["mid"])
        assertEquals(listOf(1, 3, 7, 14, 30, 60), c.reviewIntervals)
        assertEquals(5, c.testDay)
        assertTrue(c.days[6].rest)
        val sat = c.days[0]
        assertTrue(sat.school)
        assertEquals(7 * 60 + 15, sat.schoolStart)
        assertEquals(13 * 60, sat.schoolEnd)
        assertEquals(listOf(WindowKind.AFTERNOON, WindowKind.NIGHT), sat.windows.map { it.kind })
        assertEquals(today.toEpochDay(), c.createdDay)
    }

    @Test fun targetMapsToSplit() {
        assertEquals(0, M28PlanMigration.seed(UserProfile(target = Target.FARHANGIAN), null, today).splitA28)
        assertEquals(70, M28PlanMigration.seed(UserProfile(target = Target.BOTH), null, today).splitA28)
    }

    @Test fun seededConfigRoundTripsAndOldFilesStillDecode() {
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; coerceInputValues = true }
        val c = M28PlanMigration.seed(UserProfile(onboardingDone = true), PlanSettings(), today, "1406/04/12")
        val data = PlannerData(config = c)
        val back = json.decodeFromString(PlannerData.serializer(), json.encodeToString(PlannerData.serializer(), data))
        assertEquals(data, back)
        // a partial / older file decodes with defaults
        val partial = json.decodeFromString(PlannerData.serializer(), """{"config":{"examDate":"1406/04/12","unknown":1}}""")
        assertEquals("1406/04/12", partial.config.examDate)
        assertNotNull(Jalali.parse(partial.config.examDate))
    }

    @Test fun engineRunsOnSeededConfig() {
        val c = M28PlanMigration.seed(UserProfile(onboardingDone = true), PlanSettings(), today, "1406/04/12")
        val units = (1..6).map { UnitInfo("l$it", "s${it % 2}", "درس ${it % 2}", it, "درس $it", 40, true, false) }
        val subs = listOf(A28Subject("s0", "درس ۰", "d", 2.0), A28Subject("s1", "درس ۱", "d", 3.0))
        val sched = PlanEngine.generate(
            EngineInput(PlannerData(config = c), units, subs, emptyMap(), emptySet(), today, Jalali.parse(c.placeholderDate)!!, false, "konkur")
        )
        assertTrue(sched.days.isNotEmpty())
        assertTrue(sched.days.any { it.blocks.isNotEmpty() })
    }
}
