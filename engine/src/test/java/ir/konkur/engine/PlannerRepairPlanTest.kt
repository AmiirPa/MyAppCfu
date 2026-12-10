package ir.konkur.engine

import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * Planner repair (the user 2026-12-10, Samsung: «برنامه نمی‌سازد»): plan generation exactly as the app sends it (FitAll,
 * capacity-first placement, the default Konkur date 1406/04/11 — EngineBridge.input) on the REAL current date, for
 * (a) a fresh student right after onboarding with every target the host can hand over, and
 * (b) migrated data: levels from the host's old weak subjects, the host's weak lessons, and first readings the host's
 *     «دروس» already completed (the two-way sync's progress).
 * Each must give sessions today or tomorrow and on most days of the coming week, and never plan a reading again that the
 * host already completed.
 */
class PlannerRepairPlanTest {
    private val data = TestData.sample
    private val today = LocalDate.now().toEpochDay()
    private val settings = PlanSettings().copy(fitAll = true, capacityFirstBlocks = true, konkurDateOverrideJalali = "1406/04/11")

    init {
        // what the app sets at start (KonkurApp.attach): no extra-minutes search, no capacity plan inside each re-plan
        System.setProperty("konkur.fitNoSearch", "1")
        System.setProperty("konkur.noCapacity", "1")
    }

    private fun check(name: String, p: UserProfile, minute: Int, progress: Map<String, ItemProgress> = emptyMap()): PlanResult {
        val r = runCatching { Planner(data).plan(PlanInput(p, settings, today, minute, progress)) }
        r.exceptionOrNull()?.let { throw AssertionError("$name throws ${it.javaClass.simpleName}: ${it.message}", it) }
        val res = r.getOrThrow()
        val near = res.blocks.filter { !it.optional && (it.epochDay == today || it.epochDay == today + 1) }
        assertTrue("$name @${minute / 60}:${minute % 60}: no session today or tomorrow (total ${res.blocks.size})", near.isNotEmpty())
        val daysWithWork = (0L..6L).count { d -> res.blocks.any { !it.optional && it.epochDay == today + d } }
        assertTrue("$name: only $daysWithWork of the next 7 days have sessions", daysWithWork >= 5)
        return res
    }

    @Test fun freshStudent_everyTarget_buildsAPlan() {
        // onboarding writes the profile with onboardingDone; the host hands over KONKUR / FARHANGIAN / BOTH
        for (t in listOf(Target.KONKUR, Target.FARHANGIAN, Target.BOTH)) {
            val p = UserProfile.applyPreset(UserProfile(onboardingDone = true), Preset.STUDENT).copy(target = t)
            check("fresh-$t", p, 9 * 60)
        }
        // a bare profile (onboarding skipped every question) too
        check("bare", UserProfile(onboardingDone = true), 20 * 60 + 30)
    }

    @Test fun migratedData_buildsAPlan_andSkipsReadingsDoneInTheHost() {
        val base = TestData.sampleUser(Preset.SOLDIER_TEACHER)
        // 1) a first plan to learn real item ids
        val first = check("migrated-probe", base, 10 * 60)
        val readings = first.catalog.filter { it.kind == TaskKind.READ_TEXTBOOK && it.pass == 1 }.map { it.id }.take(6)
        assertTrue("catalog has first readings", readings.isNotEmpty())
        // 2) what the app migrates: host-completed first readings (done, dated yesterday), host weak lessons, old weak subjects
        val progress = readings.associateWith { ItemProgress(1.0, today - 1) }
        val weakKeys = readings.mapNotNull { id -> id.removePrefix("rd:").split(':').takeIf { it.size >= 2 }?.let { "${it[0]}:${it[1]}" } }.toSet()
        val levels = base.levels + mapOf("literature" to Level.WEAK, "philosophy_logic" to Level.WEAK)
        val migrated = base.copy(levels = levels, weakLessons = base.weakLessons + weakKeys, hostWeakLessons = weakKeys)
        val res = check("migrated", migrated, 10 * 60, progress)
        val replanned = res.blocks.flatMap { it.portions }.filter { it.itemId in readings.toSet() }
        assertTrue("readings done in «دروس» planned again: ${replanned.map { it.itemId }.distinct()}", replanned.isEmpty())
    }
}
