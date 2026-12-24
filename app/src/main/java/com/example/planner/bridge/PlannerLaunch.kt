package com.example.planner.bridge

import android.content.Context
import android.content.Intent
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Glue between the app's MainActivity / planner screen and the Konkur planner module (:planner).
 * - The planner has no screen of its own: its UI is the «برنامهٔ امروز» section of SmartPlannerAndRoadmapScreen.
 * - Its notifications / widgets / tile open MainActivity with a planner route; [handleIntent] keeps it in [pendingRoute]
 *   and asks the caller to open the planner screen, which hands the route to the section.
 * - «درس‌نامه‌ی این جلسه» in the planner opens a lesson here ([EXTRA_OPEN_LESSON]).
 */
object PlannerLaunch {
    /** extra on com.example.MainActivity: open this lesson (sent by the planner) */
    const val EXTRA_OPEN_LESSON = "com.example.planner.OPEN_LESSON"

    /** the Konkur planner needs Android 8.0 (API 26); below it the planner screen keeps its classic sections only */
    val available: Boolean get() = Build.VERSION.SDK_INT >= 26

    data class PendingRoute(val route: String, val trusted: Boolean)

    private val _pendingRoute = MutableStateFlow<PendingRoute?>(null)
    val pendingRoute: StateFlow<PendingRoute?> = _pendingRoute.asStateFlow()

    fun consumeRoute() { _pendingRoute.value = null }

    /** the lesson id a launch intent asks to open, consumed once */
    fun takeLessonId(intent: Intent?): String? {
        val id = intent?.getStringExtra(EXTRA_OPEN_LESSON)?.takeIf { it.isNotBlank() } ?: return null
        intent.removeExtra(EXTRA_OPEN_LESSON)
        return id
    }

    /** a planner deep link in [intent]: stores the route and returns true when the planner screen should open */
    fun takePlannerRoute(context: Context, intent: Intent?): Boolean {
        if (!available || intent == null) return false
        // the gear / «تنظیمات اعلان» of a planner notification (long-press in the shade, Android 8+): its settings screen
        if (intent.hasCategory(android.app.Notification.INTENT_CATEGORY_NOTIFICATION_PREFERENCES)) {
            intent.removeCategory(android.app.Notification.INTENT_CATEGORY_NOTIFICATION_PREFERENCES)
            _pendingRoute.value = PendingRoute("notif_layout", false)
            return true
        }
        val route = ir.konkur.planner.PlannerEntry.routeOf(intent)?.takeIf { it.isNotBlank() }
        val trusted = ir.konkur.planner.PlannerEntry.isTrusted(context, intent)
        intent.removeExtra(ir.konkur.planner.PlannerEntry.EXTRA_ROUTE)
        intent.removeExtra(ir.konkur.planner.PlannerEntry.EXTRA_TOKEN)
        // a bare planner intent (e.g. the alarm-clock icon of the status bar) still opens the planner: it was only
        // returning true, and nothing opened the planner tab (CalmApp opens it only for a pending route)
        if (route == null) {
            if (trusted) _pendingRoute.value = PendingRoute("today", true)
            return trusted
        }
        _pendingRoute.value = PendingRoute(route, trusted)
        return true
    }

    /**
     * The exam target is set once, in this app's planner profile, and handed to the Konkur planner:
     * فرهنگیان → FARHANGIAN, رتبهٔ کنکور → KONKUR, نهایی ۲۰ / از صفر تا قبولی → BOTH (both need نهایی and کنکور).
     */
    fun applyGoal(context: Context, goal: com.example.data.adaptive.StudyGoalTrack) {
        if (!available) return
        val t = when (goal) {
            com.example.data.adaptive.StudyGoalTrack.FARHANGIAN_TOP -> ir.konkur.engine.Target.FARHANGIAN
            com.example.data.adaptive.StudyGoalTrack.HUMANITIES_TOP_RANK -> ir.konkur.engine.Target.KONKUR
            else -> ir.konkur.engine.Target.BOTH
        }
        runCatching { ir.konkur.planner.bridge.PlannerSync.applyHostTarget(context.applicationContext, t) }
    }

    @Volatile private var appContext: Context? = null

    /** MainActivity hands the application context once, so the ViewModel can trigger a sync without a Context */
    fun init(context: Context) { appContext = context.applicationContext }

    /** the app's lesson progress may have changed (MainActivity.onStop, and right after a lesson is completed) */
    fun onProgressMaybeChanged(context: Context) {
        if (!available) return
        runCatching { ir.konkur.planner.bridge.PlannerSync.onHostProgressChanged(context.applicationContext) }
    }

    fun onProgressMaybeChanged() { appContext?.let { onProgressMaybeChanged(it) } }

    /** the app's light / dark mode or font changed: the planner's widgets and session card are drawn again in it */
    fun onAppearanceChanged(context: Context) {
        if (!available) return
        val app = context.applicationContext
        if (!ir.konkur.planner.PlannerNs.isActivated(app)) return
        runCatching { ir.konkur.planner.notify.UiMode.check(app, force = true) }
    }

    /** planner repair: the app came to the front — rebuild a missing / stale plan and re-arm every planner alarm */
    fun onAppOpened(context: Context) {
        if (!available) return
        runCatching { ir.konkur.planner.bridge.PlannerSync.onAppOpened(context.applicationContext) }
    }

    /** the application context MainActivity handed over ([init]); null before that (tests) */
    fun context(): Context? = appContext

    /** opens a planner screen by its route (e.g. «report_week») inside the planner tab */
    fun openRoute(route: String) {
        if (!available) return
        _pendingRoute.value = PendingRoute(route, true)
    }

    /**
     * Minutes studied today in the planner (logged sessions): the one focus timer is the planner's, so the app's «today»
     * minutes read it on Android 8+ (the larger of the two counts is shown, never their sum).
     */
    suspend fun plannerMinutesToday(context: Context): Int =
        if (!available) 0 else runCatching { ir.konkur.planner.bridge.PlannerSync.studiedMinutesToday(context.applicationContext) }.getOrDefault(0)

    /**
     * Roadmap merge: the «هفتگی و ضرایب» section reads this week of the ONE planner (its sessions, today's progress, subject
     * names and coefficients); null below Android 8 or before the planner is set up.
     */
    suspend fun weekSnapshot(context: Context): ir.konkur.planner.bridge.PlannerWeek.Snapshot? =
        if (!available) null else runCatching { ir.konkur.planner.bridge.PlannerWeekLoader.load(context.applicationContext) }.getOrNull()

    private val noChanges = MutableStateFlow(0L)

    /** bumps when a sync changed planner data, so host views of the planner re-read it at once */
    fun plannerChanges(): StateFlow<Long> = if (available) ir.konkur.planner.bridge.PlannerSync.changes else noChanges

    /** the old planner's weak subjects move once into the planner (only subjects the student set no level for there) */
    suspend fun moveOldWeakSubjects(context: Context, oldWeakSubjectIds: Set<String>): Int =
        if (!available || oldWeakSubjectIds.isEmpty()) 0
        else runCatching { ir.konkur.planner.bridge.PlannerWeekLoader.moveOldWeakSubjects(context.applicationContext, oldWeakSubjectIds) }.getOrDefault(0)
}
