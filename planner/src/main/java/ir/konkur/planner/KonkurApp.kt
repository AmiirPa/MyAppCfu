package ir.konkur.planner

import android.app.Application
import android.content.ComponentCallbacks
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import androidx.work.*
import ir.konkur.planner.data.AppDatabase
import ir.konkur.planner.data.Prefs
import ir.konkur.planner.data.Repository
import ir.konkur.planner.notify.DailyWorker
import ir.konkur.planner.notify.Notifications
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Process-wide planner state.
 *
 * integration (MyAppCfu): in the stand-alone app this was the `Application` subclass. Inside the host app the planner is a
 * library and must not replace the host's Application, so it is a plain object: [attach] runs at process start from
 * [PlannerInitProvider] (before any receiver / widget / activity of the planner), and the heavy start-up work ([start]:
 * plan warm-up, WorkManager jobs, alarms, channels) runs only once the student has opened the planner at least once
 * ([PlannerNs.isActivated]), so a host-app user who never uses the planner pays nothing.
 */
object KonkurApp {
    @Volatile private var app: Application? = null
    private val started = AtomicBoolean(false)
    fun isStarted(): Boolean = started.get()

    /** the application context (was the Application instance) */
    val instance: Application get() = app ?: error("Konkur planner used before PlannerInitProvider attached it")

    private val repoHolder: Repository by lazy { Repository(instance, AppDatabase.build(instance), Prefs(instance)) }
    val repo: Repository get() = repoHolder

    fun isAttached(): Boolean = app != null

    /** cheap: stores the application context. Safe to call many times. */
    fun attach(ctx: Context) {
        if (app != null) return
        val a = ctx.applicationContext as? Application ?: return
        app = a
        // merge: the host app's weak lessons reach every plan input (read lazily from the planner's prefs)
        // v58.1: plus the weak lessons of the planner's own per-topic test results (TopicWeak)
        ir.konkur.planner.data.EngineBridge.hostWeakLessons = {
            ir.konkur.planner.bridge.PlannerSync.weakKeys(a) + ir.konkur.planner.data.TopicWeak.keys(a)
        }
        // v14 Phase B: the extra-minutes binary search over full plan runs is skipped on the phone (it took 15–25 s); the capacity
        // plan (0.4–2.6 s) still reports the minutes, shown only as a read-only line in Settings
        System.setProperty("konkur.fitNoSearch", "1")
        // v15.2 (speed, the user: «کند شده»): the capacity plan is no longer run inside EVERY re-plan (0.4–2.6 s each time); the
        // «وقت کم و دورها» screen still runs it on demand, and the read-only coverage line comes from the plan itself
        System.setProperty("konkur.noCapacity", "1")
    }

    /** the former Application.onCreate body; runs once per process, only on API 26+ and only when the planner is in use */
    fun start(ctx: Context) {
        attach(ctx)
        if (Build.VERSION.SDK_INT < 26) return
        if (!started.compareAndSet(false, true)) return
        val app = instance
        // v9: digit mode before anything formats a number (widgets / receivers start the process too)
        // integration: Persian digits everywhere, like the host app (the digit choice is the host's)
        ir.konkur.engine.Fa.englishDigits = false
        // integration: then the host app's own «اعداد فارسی», «شروع هفته» and subject colours (one app, one set of settings)
        runCatching { ir.konkur.planner.bridge.PlannerSync.applyHostLook(app) }
        runCatching { Notifications.createChannels(app) }
        // perf-jank: everything below used to run on the main thread inside the process-start content provider, i.e.
        // before the first Activity frame of every cold start (WorkManager's database open + two unique enqueues, the
        // launcher-shortcut binder call, the widget clock alarm). It now runs on a background thread right away; the
        // digit mode and the notification channels above stay synchronous, so a receiver that started the process
        // still formats and notifies exactly as before.
        Thread { startInBackground(app) }.apply { name = "kp-start"; priority = Thread.NORM_PRIORITY - 1 }.start()
    }

    private fun startInBackground(app: Application) {
        // merge: the planner's launcher shortcuts on the app's single icon (dynamic, so they carry the install token)
        runCatching { PlannerShortcuts.publish(app) }
        // warm up content data off the main thread (v6: also tips, quotes, the v5 summary and the exam dates, parsed once
        // per process, so no screen parses them when it opens)
        Thread {
            runCatching { repo.data; repo.engine }
            runCatching { ir.konkur.planner.data.Quotes.all(app) }
            runCatching { ir.konkur.planner.data.Tips.all(app) }
            runCatching { repo.v5Summary() }
            runCatching { repo.meta() }   // speed: plan_meta.json decoded here, never on the main thread by the first screen
            runCatching { ir.konkur.planner.ui.screens.ExamDates.load(app) }
            // one Konkur / نهایی date for the app too (settings saved by an older version had no mirror yet)
            runCatching { kotlinx.coroutines.runBlocking { ir.konkur.planner.bridge.HostExamDates.mirror(app, repo.prefs.settingsNow()) } }
            runCatching { kotlinx.coroutines.runBlocking { if (repo.prefs.hasProfile()) ir.konkur.planner.bridge.PlannerTargetMirror.mirror(app, repo.prefs.profileNow()) } }
            // v8b privacy migrations: plaintext API key → SecureStore; other apps' notification texts wiped
            runCatching { kotlinx.coroutines.runBlocking { repo.prefs.migrateApiKey(); repo.db.logs().scrubNotificationText() } }
            // v14 upgrade: once, the minutes added by the removed «اعمال: روزی X بیشتر» button go back to 0, then re-plan.
            // (integration: the v13.1 «switch every notification back on» migration is dropped — it only existed for users of
            // the stand-alone app and would have overridden a new user's own notification choice.)
            runCatching {
                val sp = app.getSharedPreferences(PlannerNs.sp(ir.konkur.planner.data.V14Migration.PREFS), Context.MODE_PRIVATE)
                if (!sp.getBoolean(ir.konkur.planner.data.V14Migration.KEY_EXTRA, false)) {
                    kotlinx.coroutines.runBlocking {
                        if (ir.konkur.planner.data.V14Migration.needsExtraReset(repo.prefs.settingsNow())) {
                            repo.prefs.updateSettings { ir.konkur.planner.data.V14Migration.resetExtra(it) }
                            if (repo.db.blocks().count() > 0) repo.replanFrom()
                        }
                    }
                    sp.edit().putBoolean(ir.konkur.planner.data.V14Migration.KEY_EXTRA, true).apply()
                }
            }
            runCatching { kotlinx.coroutines.runBlocking { repo.ensurePlan(); ir.konkur.planner.notify.AlarmScheduler.rescheduleAll(app) } }
            // integration: pull the host app's lesson completions into the plan once per process start
            runCatching { ir.konkur.planner.bridge.PlannerSync.syncNow(app) }
        }.apply { name = "kp-warmup"; priority = Thread.MIN_PRIORITY + 1 }.start()
        // v9: guarded (a test process / a broken WorkManager init must never stop the app from starting)
        runCatching {
            val req = PeriodicWorkRequestBuilder<DailyWorker>(12, TimeUnit.HOURS)
                .setConstraints(Constraints.Builder().setRequiresBatteryNotLow(false).build())
                .build()
            WorkManager.getInstance(app).enqueueUniquePeriodicWork(PlannerNs.WORK_DAILY, ExistingPeriodicWorkPolicy.KEEP, req)
            // v7: 15-minute safety net (alarm chain, new day, day/night re-render)
            WorkManager.getInstance(app).enqueueUniquePeriodicWork(PlannerNs.WORK_SAFETY, ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequestBuilder<ir.konkur.planner.notify.SafetyWorker>(15, TimeUnit.MINUTES).build())
        }
        runCatching { ir.konkur.planner.widget.Widgets.scheduleClockTick(app) }
        // v7: the phone switched light/dark while the process is alive → re-render widgets + ongoing notification
        app.registerComponentCallbacks(object : ComponentCallbacks {
            override fun onConfigurationChanged(newConfig: Configuration) { runCatching { ir.konkur.planner.notify.UiMode.check(app) } }
            @Deprecated("Deprecated in Java") override fun onLowMemory() {}
        })
    }
}
