package ir.konkur.planner.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import android.widget.RemoteViews
import ir.konkur.engine.Fa
import ir.konkur.engine.Jalali
import ir.konkur.engine.JalaliDate
import ir.konkur.engine.TaskKind
import ir.konkur.planner.KonkurApp
import ir.konkur.planner.R
import ir.konkur.planner.art.*
import ir.konkur.planner.data.*
import ir.konkur.planner.notify.ActionReceiver
import ir.konkur.planner.ui.theme.subjectArgb
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.min
import kotlin.math.sqrt

/*
 * Home-screen widgets.
 * Why v2 showed «Couldn't add widget»: its layout contained a plain <View>, which RemoteViews may not inflate
 * (only @RemoteView classes: FrameLayout, LinearLayout, ImageView, TextView, …). The launcher's inflation failed
 * for the preview and for the widget itself. v3 layouts use only FrameLayout / LinearLayout / ImageView, every
 * provider has a real previewImage + previewLayout, and text is drawn into a bitmap with the app font.
 */

/** Button presses on widgets. */
class WidgetActionReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val what = intent.getStringExtra("what") ?: return
        val id = intent.getLongExtra("block", -1)
        val pr = goAsync()
        Widgets.scope.launch {
            try {
                val repo = KonkurApp.repo
                when (what) {
                    "refresh" -> {
                        val k = W4Kind.entries.firstOrNull { it.name == intent.getStringExtra("kind") }
                        val wid = intent.getIntExtra("id", -1)
                        if (k != null && wid >= 0) W4.update(ctx, k, intArrayOf(wid)) else W4.updateAll(ctx)
                    }
                    "quote_next" -> {
                        val a = FocusState.app(ctx)
                        val wid = intent.getIntExtra("id", -1)
                        if (wid >= 0) {
                            // v14: THIS widget's next entry, then only this widget is re-rendered (its provider's variant)
                            Quotes.nextFor(ctx, a.quoteFilter, shortOnly = true, widgetId = wid)
                            val k = W4Kind.entries.firstOrNull { it.name == intent.getStringExtra("kind") } ?: W4Kind.QUOTE
                            W4.update(ctx, k, intArrayOf(wid))
                        } else { Quotes.next(ctx, a.quoteFilter, shortOnly = true, slot = "w"); W4.updateKind(ctx, W4Kind.QUOTE) }
                    }
                    "tip_next" -> { Tips.next(ctx); W4.updateKind(ctx, W4Kind.TIP) }
                    "sarbaz_heavy", "sarbaz_tired", "sarbaz_late" -> {
                        val r = repo.sarbazAction(what.removePrefix("sarbaz_"))
                        ir.konkur.planner.notify.Notifications.show(ctx, ir.konkur.planner.notify.NotifIds.REPLAN_READY, r, "برنامه‌ی بقیه‌ی امروز آماده است", route = "home")
                        ir.konkur.planner.notify.AlarmScheduler.rescheduleAll(ctx)
                        W4.updateAll(ctx)
                    }
                    "pause_custom" -> ctx.startActivity(ir.konkur.planner.PlannerEntry.intent(ctx).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK; putExtra("route", "pause") })
                    "log_open" -> ctx.startActivity(ir.konkur.planner.PlannerEntry.intent(ctx).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK; putExtra("route", "log/$id") })
                    else -> { repo.event(Ev.WIDGET_ACTION, id.takeIf { it >= 0 }, source = "widget", extra = what); ActionReceiver.handle(ctx, what, id); W4.updateAll(ctx) }
                }
            } finally { pr.finish() }
        }
    }
}

/** Light tick for progress widgets: inexact, non-waking, every ~5 minutes while such a widget exists. */
class ClockTickReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val pr = goAsync()
        Widgets.scope.launch {
            try {
                // v15.2: the day rolled over (DATE_CHANGED is not delivered to a manifest receiver since Android 8) → the plan of
                // the new day is made sure of and EVERY widget is re-drawn; then the next midnight is armed
                if (intent.getBooleanExtra("midnight", false)) {
                    // (the plan itself is re-built by the T_MIDNIGHT alarm at 00:00:30; this is the widgets' own safety net)
                    W4.updateAllNow(ctx)
                    Widgets.scheduleMidnight(ctx)
                    return@launch
                }
                for (k in W4.TICKING) W4.updateKind(ctx, k)
                runCatching { ir.konkur.planner.notify.UiMode.check(ctx) }
                if (Widgets.bitmapClock(ctx)) { W4.updateKind(ctx, W4Kind.CLOCK); W4.updateKind(ctx, W4Kind.TIMER) }
                Widgets.scheduleClockTick(ctx)
            } finally { pr.finish() }
        }
    }
}

object WidgetStyles {
    fun idKey(id: Int) = "wid:$id"
    fun kindKey4(k: W4Kind) = "w:${k.name}"
    /** instance → kind → all widgets → default */
    fun style4(a: AppPrefs, k: W4Kind, id: Int?): ArtStyle {
        val base = a.styles["w:all"] ?: ArtStyle()
        val kind = (a.styles[kindKey4(k)] ?: a.styles[legacyKey(k)] ?: ArtStyle()).over(base)
        return if (id == null || id < 0) kind else (a.styles[idKey(id)] ?: ArtStyle()).over(kind)
    }
    private fun legacyKey(k: W4Kind) = when (k) { W4Kind.TODAY -> "w:SCHEDULE"; else -> "w:${k.name}" }
    /**
     * Pixel restyle: once, every saved widget style (all / kind / instance) drops its old colour, theme, opacity and corner
     * choices so every widget takes the one Pixel look (phone palette, system corner, opaque card). Font, size, density,
     * hidden fields and the chosen variant are kept. A flag in SharedPreferences makes it run only once.
     */
    suspend fun migratePixelOnce(ctx: Context) {
        val sp = ctx.applicationContext.getSharedPreferences("w4_style_migration", Context.MODE_PRIVATE)
        if (sp.getBoolean("pixel_v1", false)) return
        KonkurApp.repo.prefs.updateApp { a ->
            a.copy(styles = a.styles.mapValues { (k, v) -> if (k.startsWith("w:") || k.startsWith("wid:")) pixel(v) else v })
        }
        sp.edit().putBoolean("pixel_v1", true).apply()
        ir.konkur.planner.data.FocusState.invalidate()
    }
    fun pixel(s: ArtStyle): ArtStyle = s.copy(theme = null, bgColor = null, bgOpacity = null, corner = null, accent = null, textColor = null)

    fun forget(ctx: Context, ids: IntArray) {
        Widgets.scope.launch { KonkurApp.repo.prefs.updateApp { a -> a.copy(styles = a.styles - ids.map { idKey(it) }.toSet()) } }
    }
}

object Widgets {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun updateAll(ctx: Context) = W4.updateAll(ctx)

    fun scheduleClockTick(ctx: Context) {
        runCatching { scheduleMidnight(ctx) }
        val am = ctx.getSystemService(AlarmManager::class.java)
        val pi = PendingIntent.getBroadcast(ctx, 9901, Intent(ctx, ClockTickReceiver::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val any = W4.anyPlaced(ctx, W4.TICKING)
        am.cancel(pi)
        // v6: the clock widget drawn in the app font is re-drawn at every minute boundary (exact, non-waking RTC)
        if (bitmapClock(ctx)) {
            val now = System.currentTimeMillis()
            val nextMin = (now / 60_000L + 1) * 60_000L + 500
            val ok = runCatching { if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) am.setExact(AlarmManager.RTC, nextMin, pi) else am.setWindow(AlarmManager.RTC, nextMin, 60_000L, pi) }.isSuccess
            if (ok) return
        }
        if (!any) return
        // battery: non-waking (RTC), inexact 5-minute tick; it only runs while the phone is awake anyway.
        // Real changes (start, log, extend, pause, replan, block boundaries) update widgets immediately by event.
        val next = System.currentTimeMillis() + 5 * 60_000L
        runCatching { am.setWindow(AlarmManager.RTC, next, 60_000L, pi) }
    }

    /**
     * v15.2: a non-waking alarm 90 s after the next local midnight (after the T_MIDNIGHT re-plan) re-draws every widget (yesterday's sessions
     * stayed on the home screen until the next event or the hourly system update). Re-armed by itself, at boot, after an
     * app update and after a time / time-zone change (the receiver of those calls [scheduleClockTick]).
     */
    fun scheduleMidnight(ctx: Context) {
        val am = ctx.getSystemService(AlarmManager::class.java) ?: return
        val pi = PendingIntent.getBroadcast(ctx, 9902, Intent(ctx, ClockTickReceiver::class.java).apply { action = "ir.konkur.planner.W4_MIDNIGHT"; putExtra("midnight", true) },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        am.cancel(pi)
        if (!W4.anyPlaced(ctx, W4Kind.entries)) return
        val next = java.time.LocalDate.now().plusDays(1).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli() + 90_000L
        runCatching { am.setWindow(AlarmManager.RTC, next, 60_000L, pi) }
    }

    fun systemDark(ctx: Context) = W4.systemDark(ctx)

    /** a clock widget is placed and drawn in the app font (needs the minute re-draw) */
    fun bitmapClock(ctx: Context): Boolean {
        // v12: the bitmap timer widget needs the same minute re-draw
        val kinds = listOf(W4Kind.CLOCK, W4Kind.TIMER).filter { W4.anyPlaced(ctx, listOf(it)) }
        if (kinds.isEmpty()) return false
        val a = ir.konkur.planner.data.FocusState.app(ctx)
        return kinds.any { k -> runCatching { W4.look(ctx, a, k, null).bitmap }.getOrDefault(false) }
    }
}
