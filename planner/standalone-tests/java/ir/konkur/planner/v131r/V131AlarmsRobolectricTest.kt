package ir.konkur.planner.v131r

import android.app.AlarmManager
import androidx.test.core.app.ApplicationProvider
import ir.konkur.engine.*
import ir.konkur.planner.KonkurApp
import ir.konkur.planner.data.BlockStatus
import ir.konkur.planner.notify.AlarmScheduler
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * NOTE: Robolectric is not in the offline Gradle cache here — this test is written for a networked `gradlew testDebugUnitTest` and was NOT run.
 * v13.1 hotfix (the user 2026-12-07: «هیچ اعلانی نمی‌آید، برنامه‌ی جدید نمی‌سازد»).
 *  1. root cause: a block started at 06:20 and logged hours later counted the whole gap as studied → today's budget ≤ 0 →
 *     no session today → no alarms. [UsedMinutes] caps it.
 *  2. on a fresh install the plan is built by itself ([ensurePlan]) with sessions, and every future session has its
 *     START alarm, plus the midnight re-plan alarm.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = KonkurApp::class, qualifiers = "fa-w360dp-h780dp-xxhdpi", shadows = [ir.konkur.planner.shots.FixVirtualDeviceManager::class])
class V131AlarmsRobolectricTest {
    private val app: KonkurApp get() = ApplicationProvider.getApplicationContext()

    @Test fun freshInstallBuildsAPlanAndArmsEverySessionAlarm() = runBlocking {
        val base = UserProfile.applyPreset(UserProfile(target = Target.BOTH, onboardingDone = true), Preset.SOLDIER_TEACHER)
        app.repo.prefs.setProfile(base)
        val why = app.repo.ensurePlan()
        // (the app's own start-up thread may have built it a moment earlier — then it is already there)
        assertTrue("no plan yet → built by itself ($why)", why == "no_plan" || why == null)
        assertNull("no error", app.repo.lastPlanError)
        val today = app.repo.today()
        val bs = app.repo.db.blocks().range(today, today + 1).filter { it.status == BlockStatus.PENDING && !it.optional }
        assertTrue("tomorrow has sessions: ${bs.size}", bs.any { it.epochDay == today + 1 })
        assertNull("a fresh plan is not rebuilt again", app.repo.ensurePlan())

        AlarmScheduler.rescheduleAll(app)
        assertNull("arming had no error: ${AlarmScheduler.lastError}", AlarmScheduler.lastError)
        val am = app.getSystemService(AlarmManager::class.java)
        val alarms = Shadows.shadowOf(am).scheduledAlarms
        val now = System.currentTimeMillis()
        val future = bs.filter { it.notify && app.repo.millis(it.epochDay, it.start) > now }
        assertTrue("there is a future session to ring for", future.isNotEmpty())
        for (b in future) {
            val at = app.repo.millis(b.epochDay, b.start)
            assertTrue("START alarm of ${b.title} at $at", alarms.any { it.triggerAtTime == at })
        }
        // every v12 alarm type of a normal day is armed (tomorrow is always ahead): start, end, boundary, midnight, before
        val types = alarms.mapNotNull { a -> runCatching { Shadows.shadowOf(a.operation).savedIntent.action }.getOrNull() }.toSet()
        for (t in listOf(AlarmScheduler.T_START, AlarmScheduler.T_END, AlarmScheduler.T_BOUNDARY, AlarmScheduler.T_MIDNIGHT))
            assertTrue("alarm type $t armed: $types", "ir.konkur.planner.ALARM_$t" in types)
        val ap = app.repo.prefs.appNow()
        if (ap.notifyBefore > 0) assertTrue("«before» reminder armed", "ir.konkur.planner.ALARM_${AlarmScheduler.T_BEFORE}" in types)
        if (ap.morningEnabled) assertTrue("morning reminder armed (tomorrow)", "ir.konkur.planner.ALARM_${AlarmScheduler.T_MORNING}" in types)
        if (ap.nightEnabled) assertTrue("night reminder armed (tomorrow)", "ir.konkur.planner.ALARM_${AlarmScheduler.T_NIGHT}" in types)
        val midnight = app.repo.millis(today + 1, 0) + 30_000L
        assertTrue("midnight re-plan armed", alarms.any { it.triggerAtTime == midnight })
        // re-arming twice keeps the same set (no loss when called again)
        val n = AlarmScheduler.lastArmed
        AlarmScheduler.rescheduleAll(app)
        assertEquals(n, AlarmScheduler.lastArmed)
    }
}
