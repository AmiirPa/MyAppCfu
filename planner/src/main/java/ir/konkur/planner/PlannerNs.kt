package ir.konkur.planner

import android.content.Context
import android.os.Build
import java.io.File

/**
 * integration (MyAppCfu): every name the planner owns inside the host app's process and data directory, prefixed so it
 * can never collide with the host app (SharedPreferences, private files, DataStore, Room file, WorkManager names,
 * FileProvider authority, notification channels in [ir.konkur.planner.notify.Notifications]).
 */
object PlannerNs {
    const val PREFIX = "kp_"
    const val WORK_DAILY = "kp_daily"
    const val WORK_SAFETY = "kp_safety15"
    private const val STATE = "kp_planner_state"
    private const val KEY_ACTIVATED = "activated"

    /** the planner screens, alarms and widgets need API 26 (java.time, notification channels, adaptive widgets) */
    val supported: Boolean get() = Build.VERSION.SDK_INT >= 26

    /** SharedPreferences file name of the planner */
    fun sp(name: String): String = if (name.startsWith(PREFIX)) name else PREFIX + name

    /** the planner's private files directory: filesDir/konkur_planner */
    fun files(ctx: Context): File = File(ctx.filesDir, "konkur_planner").apply { mkdirs() }

    /** the planner's cache directory: cacheDir/konkur_planner */
    fun cache(ctx: Context): File = File(ctx.cacheDir, "konkur_planner").apply { mkdirs() }

    /** authority of [PlannerFileProvider] (declared in the library manifest as ${applicationId}.konkurplanner.files) */
    fun fileAuthority(ctx: Context): String = ctx.packageName + ".konkurplanner.files"

    fun versionName(ctx: Context): String = runCatching {
        @Suppress("DEPRECATION") ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName
    }.getOrNull() ?: "?"

    /** true once the student opened the planner; until then no alarm, worker or channel of the planner exists */
    fun isActivated(ctx: Context): Boolean =
        supported && ctx.getSharedPreferences(STATE, Context.MODE_PRIVATE).getBoolean(KEY_ACTIVATED, false)

    /**
     * I2 (audit 2026-12-26): true when the planner already holds data of its own (its Room file or its DataStore file),
     * e.g. after an app update from a version where it was opened, or a restore. Cheap: two File.exists() calls.
     */
    fun hasPlannerData(ctx: Context): Boolean = runCatching {
        ctx.getDatabasePath(ir.konkur.planner.data.AppDatabase.DB_NAME).exists() ||
            File(ctx.filesDir, "datastore/kp_konkur_prefs.preferences_pb").exists()
    }.getOrDefault(false)

    /** I2: what a boot / update / time broadcast does about activation (pure, unit-tested). */
    enum class BootAction { SKIP, ACTIVATE_THEN_REARM, REARM }

    fun bootAction(supported: Boolean, activated: Boolean, hasData: Boolean): BootAction = when {
        !supported -> BootAction.SKIP
        activated -> BootAction.REARM
        hasData -> BootAction.ACTIVATE_THEN_REARM
        else -> BootAction.SKIP
    }

    /**
     * I2: the host app's own first-run onboarding is finished (the student chose where to start). The planner is
     * activated right then, so its alarms, workers and the boot receiver work without the planner tab ever being
     * opened. Idempotent; call off the main thread (it reads SharedPreferences and starts the planner).
     */
    fun activateForHostOnboarding(ctx: Context) {
        if (!supported) return
        activate(ctx.applicationContext)
    }

    fun activate(ctx: Context) {
        if (!supported) return
        val sp = ctx.getSharedPreferences(STATE, Context.MODE_PRIVATE)
        if (!sp.getBoolean(KEY_ACTIVATED, false)) sp.edit().putBoolean(KEY_ACTIVATED, true).apply()
        KonkurApp.start(ctx)
    }
}

/** a FileProvider subclass, so the merged manifest never holds two providers with the same class name */
class PlannerFileProvider : androidx.core.content.FileProvider()

/**
 * Attaches [KonkurApp] at process start (content providers are created before any receiver, service or activity runs),
 * replacing the stand-alone app's Application.onCreate. Does the heavy start only when the planner is in use.
 */
class PlannerInitProvider : android.content.ContentProvider() {
    override fun onCreate(): Boolean {
        val ctx = context ?: return true
        runCatching {
            KonkurApp.attach(ctx)
            if (PlannerNs.isActivated(ctx)) KonkurApp.start(ctx)
        }
        return true
    }
    override fun query(uri: android.net.Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): android.database.Cursor? = null
    override fun getType(uri: android.net.Uri): String? = null
    override fun insert(uri: android.net.Uri, values: android.content.ContentValues?): android.net.Uri? = null
    override fun delete(uri: android.net.Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: android.net.Uri, values: android.content.ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0
}
