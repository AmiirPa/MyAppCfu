package ir.konkur.planner.v131

import ir.konkur.engine.*
import ir.konkur.planner.data.CapacitySummary
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/**
 * v13.1: the capacity sheet shows the ENGINE's numbers — a real plan (the app's settings: FitAll on, sarbaz profile, start
 * today 23:06) is built and every number of the sheet is compared with the plan's stats. Also an older (non-FitAll) plan:
 * the rows, «x از N», and no bare «۰٪» without its reason.
 */
class V131CapacityEngineTest {
    private val D = "/workspace/work/kp4/data/"
    private fun rd(n: String) = File(D + n).takeIf { it.exists() }?.readText()
    private val data by lazy { StudyDataLoader.load(rd("books.json"), rd("exam.json"), rd("holidays.json"), rd("methodology.json"), rd("exclusions.json"),
        rd("standards.json"), rd("strategy.json"), rd("strategy_v4.json"), rd("strategy_v5.json"), rd("levels.json"), rd("prereqs.json"), rd("rampup.json"), rd("prereqs_audit.json")) }
    private val start = JalaliDate.parseOrNull("1405/09/15")!!.toEpochDay()
    private fun settings() = RetakeRules.parse(rd("retake_rules.json")).applyTo(PlanSettings())
    private val prof = UserProfile.sarbazDefaults(UserProfile(onboardingDone = true))

    @Test fun fitAllSheetEqualsTheEngine() {
        val r = Planner(data).plan(PlanInput(prof, settings().copy(fitAll = true), start, 23 * 60 + 6))
        val st = r.stats
        val s = CapacitySummary.of(st, r.warnings)
        val total = st.lessonsTotal
        assertEquals(4, s.passRows.size)
        st.passLessonsFull.forEachIndexed { i, full ->
            assertEquals("pass ${i + 1} lessons", "${Fa.digits(full)} از ${Fa.digits(total)} درس", s.passRows[i].lessons)
            assertEquals("pass ${i + 1} share", Fa.digits(Math.round(st.passShares[i].coerceIn(0.0, 1.0) * 100).toInt()) + "٪", s.passRows[i].pct)
            if (full < total) assertNotNull("pass ${i + 1}: a reason for the missing lessons", s.passRows[i].why)
        }
        // v14 (the user 2026-12-07): progress only — never the extra hours, never an «اعمال» button
        assertEquals(0, s.applyMinutes); assertNull(s.applyLabel)
        CapacitySummary.paragraphs(s).forEach { assertFalse("hours push: $it", ir.konkur.planner.data.NoHoursPush.isPush(it)) }
        if (st.fitExtraPerDay > 0) assertTrue(s.headline, s.headline.startsWith("برنامه با همان ساعت‌های خودت چیده شد"))
        else assertEquals("همه‌ی ${Fa.digits(total)} درس در ۴ دور جا شد.", s.headline)
        assertEquals(CapacitySummary.hours(st.plannedPerDay), s.rows.first().value)
        val ps = CapacitySummary.paragraphs(s)
        assertEquals("no paragraph twice", ps.size, ps.toSet().size)
        println("FITALL sheet: " + ps.joinToString(" | "))
    }

    @Test fun olderPlanSheetEqualsTheEngineAndExplainsEveryZero() {
        val r = Planner(data).plan(PlanInput(prof, settings(), start, 23 * 60 + 6))
        val st = r.stats
        val s = CapacitySummary.of(st, r.warnings)
        assertEquals("${Fa.digits(st.lessonsTotal - st.lessonsFull)} از ${Fa.digits(st.lessonsTotal)}", s.rows.last().value)
        s.passRows.forEach { pr -> if (pr.pct == "۰٪") assertNotNull("bare 0% for ${pr.label}", pr.why) }
        if (st.deferredLessons > 0) assertTrue(s.fastLine!!.startsWith(Fa.digits(st.deferredLessons)))
        // v14 (the user 2026-12-07): no hours options anywhere outside Settings
        assertTrue("no hours options", s.options.isEmpty()); CapacitySummary.paragraphs(s).forEach { assertFalse(it, ir.konkur.planner.data.NoHoursPush.isPush(it)) }
    }
}
