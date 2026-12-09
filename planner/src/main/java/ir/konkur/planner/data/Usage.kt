package ir.konkur.planner.data

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import java.time.LocalDate
import java.time.ZoneId

/**
 * Phone-usage measurement with PACKAGE_USAGE_STATS («دسترسی به آمار استفاده»).
 * Screen time = time some app (not the launcher / our app) was in the foreground.
 * Pickups = KEYGUARD_HIDDEN events (unlocks) when available, otherwise SCREEN_INTERACTIVE events.
 */
object Usage {
    fun hasAccess(ctx: Context): Boolean {
        val aom = ctx.getSystemService(AppOpsManager::class.java)
        @Suppress("DEPRECATION")
        val mode = if (Build.VERSION.SDK_INT >= 29) aom.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName)
        else aom.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName)
        return mode == AppOpsManager.MODE_ALLOWED
    }

    /** v8b (audit crash, Android 8/9): the `package:` URI is only understood from API 29; earlier it found no activity and crashed */
    fun settingsIntent(ctx: Context, sdk: Int = Build.VERSION.SDK_INT): Intent =
        Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            if (sdk >= 29) data = Uri.parse("package:${ctx.packageName}")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }

    /** opens the usage-access page; falls back to the list without the package, then to the main Settings page — never throws */
    fun openSettings(ctx: Context): Boolean {
        for (i in listOf(settingsIntent(ctx), Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))) {
            if (runCatching { ctx.startActivity(i) }.isSuccess) return true
        }
        return false
    }

    data class DayUsage(
        val screenMinutes: Int,
        /** screen time that fell inside study blocks of that day */
        val studyScreenMinutes: Int,
        val pickups: Int,
        /** package -> minutes inside study blocks (top distractions) */
        val studyApps: Map<String, Int>
    )

    private fun dayStart(day: Long) = LocalDate.ofEpochDay(day).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    /** Computes usage for [day]; [blocks] are (startMillis, endMillis) of that day's study blocks. */
    fun day(ctx: Context, day: Long, blocks: List<Pair<Long, Long>>): DayUsage? {
        if (!hasAccess(ctx)) return null
        val usm = ctx.getSystemService(UsageStatsManager::class.java) ?: return null
        val from = dayStart(day)
        val to = minOf(dayStart(day + 1), System.currentTimeMillis())
        if (to <= from) return DayUsage(0, 0, 0, emptyMap())
        val ev = runCatching { usm.queryEvents(from - 3 * 3600_000L, to) }.getOrNull() ?: return null
        val e = UsageEvents.Event()
        val launcher = launcherPackages(ctx)
        var curPkg: String? = null
        var curStart = 0L
        var screenOn = true
        val intervals = mutableListOf<Triple<String, Long, Long>>()
        var pickups = 0
        var interactive = 0
        fun close(at: Long) {
            val p = curPkg ?: return
            val s = maxOf(curStart, from); val t = minOf(at, to)
            if (t > s && p !in launcher && p != ctx.packageName) intervals += Triple(p, s, t)
            curPkg = null
        }
        while (ev.hasNextEvent()) {
            ev.getNextEvent(e)
            val ts = e.timeStamp
            @Suppress("DEPRECATION")
            when (e.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND -> { close(ts); if (screenOn) { curPkg = e.packageName; curStart = ts } }
                UsageEvents.Event.MOVE_TO_BACKGROUND -> if (e.packageName == curPkg) close(ts)
                else -> {
                    if (Build.VERSION.SDK_INT >= 28) when (e.eventType) {
                        UsageEvents.Event.SCREEN_NON_INTERACTIVE -> { close(ts); screenOn = false }
                        UsageEvents.Event.SCREEN_INTERACTIVE -> { screenOn = true; if (ts >= from) interactive++ }
                        UsageEvents.Event.KEYGUARD_HIDDEN -> if (ts >= from) pickups++
                    }
                }
            }
        }
        close(to)
        val screen = intervals.sumOf { it.third - it.second }
        var study = 0L
        val apps = HashMap<String, Long>()
        for ((p, s, t) in intervals) for ((bs, be) in blocks) {
            val a = maxOf(s, bs); val b = minOf(t, be)
            if (b > a) { study += b - a; apps[p] = (apps[p] ?: 0L) + (b - a) }
        }
        return DayUsage(
            (screen / 60_000L).toInt(), (study / 60_000L).toInt(),
            if (pickups > 0) pickups else interactive,
            apps.mapValues { (it.value / 60_000L).toInt() }.filterValues { it > 0 }
        )
    }

    private fun launcherPackages(ctx: Context): Set<String> {
        val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        return runCatching { ctx.packageManager.queryIntentActivities(i, 0).map { it.activityInfo.packageName }.toSet() }
            .getOrDefault(emptySet()) + setOf("com.android.systemui", "android")
    }

    fun appLabel(ctx: Context, pkg: String): String =
        runCatching { ctx.packageManager.getApplicationLabel(ctx.packageManager.getApplicationInfo(pkg, 0)).toString() }.getOrDefault(pkg)
}
