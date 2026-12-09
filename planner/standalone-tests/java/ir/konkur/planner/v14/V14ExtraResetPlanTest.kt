package ir.konkur.planner.v14

import ir.konkur.engine.PlanSettings
import ir.konkur.planner.data.QuoteCycle
import ir.konkur.planner.data.V14Migration
import org.junit.Assert.*
import org.junit.Test

/** v14: after the reset the re-plan gives exactly the plan of his own hours (the button's minutes are gone from every day) */
class V14ExtraResetPlanTest {
    private val D = "/workspace/work/kp4/data/"
    private fun rd(n: String) = java.io.File(D + n).takeIf { it.exists() }?.readText()
    private val data by lazy { ir.konkur.engine.StudyDataLoader.load(rd("books.json"), rd("exam.json"), rd("holidays.json"), rd("methodology.json"), rd("exclusions.json"),
        rd("standards.json"), rd("strategy.json"), rd("strategy_v4.json"), rd("strategy_v5.json"), rd("levels.json"), rd("prereqs.json"), rd("rampup.json"), rd("prereqs_audit.json")) }

    @Test fun replanAfterResetEqualsOwnHours() {
        val start = ir.konkur.engine.JalaliDate.parseOrNull("1405/09/15")!!.toEpochDay()
        val prof = ir.konkur.engine.UserProfile.sarbazDefaults(ir.konkur.engine.UserProfile(onboardingDone = true))
        val own = List(7) { 245 }
        val base = ir.konkur.engine.RetakeRules.parse(rd("retake_rules.json")).applyTo(PlanSettings()).copy(dailyMinutes = own)
        val p = ir.konkur.engine.Planner(data)
        fun week(s: PlanSettings) = p.plan(ir.konkur.engine.PlanInput(prof, s, start, 8 * 60)).blocks.filter { it.epochDay < start + 14 && !it.optional }
            .groupBy { it.epochDay }.mapValues { (_, b) -> b.sumOf { it.minutes } }
        val withExtra = week(base.copy(extraDailyMinutes = 60))
        val reset = week(V14Migration.resetExtra(base.copy(extraDailyMinutes = 60)))
        val ownOnly = week(base)
        println("EXTRA RESET 14 days: with +60 ${withExtra.values.sum()}′, after reset ${reset.values.sum()}′, own hours ${ownOnly.values.sum()}′")
        assertEquals(ownOnly, reset)
        assertTrue("the +60 really added time", withExtra.values.sum() > reset.values.sum())
    }
}
