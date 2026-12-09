package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

/**
 * v13.1 hotfix (the user 2026-12-07: «برنامه‌ی جدید نمی‌سازد، اعلان نمی‌دهد»): a plan built at any minute of today must
 * have sessions on today (when there is wall time left before the sleep guard) or at least tomorrow, for every preset
 * and with FitAll on (what the app sends since v13.1). No sessions = no alarms = no notifications.
 */
class V131NoPlanTest {
    private val data = TestData.sample
    private val today = JalaliDate.parseOrNull("1405/09/16")!!.toEpochDay()
    private fun settings(fitAll: Boolean) = RetakeRules.parse(TestData.raw("retake_rules.json")).applyTo(PlanSettings())
        .copy(konkurDateOverrideJalali = "1406/05/30", fitAll = fitAll)

    private val profiles = listOf(
        "sarbaz" to UserProfile.sarbazDefaults(UserProfile(onboardingDone = true)),
        "sampleUser-student" to TestData.sampleUser(),
        "sampleUser-soldier" to TestData.sampleUser(Preset.SOLDIER_TEACHER))

    @Test fun everyStartMinuteGivesSessionsTodayOrTomorrow() {
        val bad = mutableListOf<String>()
        for ((name, p) in profiles) for (fit in listOf(false, true)) for (m in listOf(8 * 60, 14 * 60, 20 * 60 + 1, 23 * 60 + 6)) {
            val r = runCatching { Planner(data).plan(PlanInput(p, settings(fit), today, m)) }
            r.exceptionOrNull()?.let { bad += "$name fit=$fit ${m / 60}:${m % 60} THROWS ${it.javaClass.simpleName}: ${it.message}"; null }
            val res = r.getOrNull() ?: continue
            val near = res.blocks.filter { it.epochDay == today || it.epochDay == today + 1 }
            if (near.isEmpty()) bad += "$name fit=$fit ${m / 60}:${m % 60} EMPTY (total ${res.blocks.size})"
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** the mechanism behind the user's empty day: an uncapped «studied today» (a 06:20 start logged hours later) wipes today */
    @Test fun hugeUsedTodayEmptiesToday_appCapsIt() {
        val p = TestData.sampleUser(Preset.SOLDIER_TEACHER)
        val day = (today until today + 7).first { d -> Planner(data).dayInfo(d, PlanInput(p, settings(false), d, 14 * 60)).budget > 120 }
        val ok = Planner(data).plan(PlanInput(p, settings(false), day, 14 * 60, usedToday = 20))
        val bad = Planner(data).plan(PlanInput(p, settings(false), day, 14 * 60, usedToday = 580))
        assertTrue("a normal afternoon has sessions", ok.blocks.any { it.epochDay == day && !it.optional })
        assertTrue("580 «studied» minutes leave today with no session (the v13 bug)", bad.blocks.none { it.epochDay == day && !it.optional && it.kind != TaskKind.MICRO })
    }
}
