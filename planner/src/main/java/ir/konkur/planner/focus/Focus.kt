package ir.konkur.planner.focus

import android.app.NotificationManager
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.telecom.Call
import android.telecom.CallScreeningService
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import ir.konkur.engine.Fa
import ir.konkur.planner.KonkurApp
import ir.konkur.planner.R
import ir.konkur.planner.data.BlockedCallEntity
import ir.konkur.planner.data.BlockedNotificationEntity
import ir.konkur.planner.data.FocusState
import ir.konkur.planner.notify.Notifications
import kotlinx.coroutines.*
import java.time.Instant
import java.time.ZoneId

private val focusScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

object FocusController {
    fun hasDndAccess(ctx: Context) = ctx.getSystemService(NotificationManager::class.java).isNotificationPolicyAccessGranted
    fun hasUsageAccess(ctx: Context): Boolean {
        val aom = ctx.getSystemService(android.app.AppOpsManager::class.java)
        @Suppress("DEPRECATION")
        val mode = aom.checkOpNoThrow(android.app.AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), ctx.packageName)
        return mode == android.app.AppOpsManager.MODE_ALLOWED
    }
    fun hasOverlay(ctx: Context) = Settings.canDrawOverlays(ctx)
    fun hasListener(ctx: Context): Boolean =
        Settings.Secure.getString(ctx.contentResolver, "enabled_notification_listeners")?.contains(ctx.packageName) == true

    /** Called at block start (alarm) or manually from the focus screen. */
    fun start(ctx: Context, blockId: Long, until: Long) {
        if (until <= System.currentTimeMillis()) return
        val wasActive = FocusState.isActive(ctx)
        FocusState.setActive(ctx, until, blockId)
        if (FocusState.bool(ctx, "dnd", true) && hasDndAccess(ctx)) {
            val nm = ctx.getSystemService(NotificationManager::class.java)
            if (!wasActive) {
                FocusState.savePrevFilter(ctx, nm.currentInterruptionFilter)
                val p = nm.notificationPolicy
                FocusState.setIntValue(ctx, "pCat", p.priorityCategories)
                FocusState.setIntValue(ctx, "pCall", p.priorityCallSenders)
                FocusState.setIntValue(ctx, "pMsg", p.priorityMessageSenders)
            }
            runCatching {
                // alarms + calls from starred contacts (emergency) + repeat callers still come through
                nm.notificationPolicy = NotificationManager.Policy(
                    NotificationManager.Policy.PRIORITY_CATEGORY_ALARMS or NotificationManager.Policy.PRIORITY_CATEGORY_CALLS or
                            NotificationManager.Policy.PRIORITY_CATEGORY_REPEAT_CALLERS,
                    NotificationManager.Policy.PRIORITY_SENDERS_STARRED, NotificationManager.Policy.PRIORITY_SENDERS_STARRED)
                nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
            }
        }
        val i = Intent(ctx, FocusService::class.java).putExtra("until", until).putExtra("block", blockId)
        runCatching { if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(i) else ctx.startService(i) }
    }

    /** v9 (audit «DnD not restored after reboot when focus ended»): a focus whose end passed while the phone was off
     *  (FocusState still holds its until) is stopped now, which puts the saved interruption filter / policy back */
    fun restoreDndIfEnded(ctx: Context): Boolean {
        if (!DndRestore.needed(FocusState.focusUntil(ctx), System.currentTimeMillis())) return false
        stop(ctx); return true
    }

    fun stop(ctx: Context) {
        val wasActive = FocusState.focusUntil(ctx) > 0
        FocusState.clear(ctx)
        if (wasActive && hasDndAccess(ctx)) {
            val nm = ctx.getSystemService(NotificationManager::class.java)
            runCatching {
                nm.notificationPolicy = NotificationManager.Policy(FocusState.intValue(ctx, "pCat", 0), FocusState.intValue(ctx, "pCall", 0), FocusState.intValue(ctx, "pMsg", 0))
                nm.setInterruptionFilter(FocusState.prevFilter(ctx).takeIf { it > 0 } ?: NotificationManager.INTERRUPTION_FILTER_ALL)
            }
        }
        ctx.stopService(Intent(ctx, FocusService::class.java))
        // summary of what came in
        focusScope.launch {
            val since = System.currentTimeMillis() - 4 * 3600_000L
            val n = KonkurApp.repo.db.logs().allNotifications().count { it.time > since }
            // MyAppCfu 2026-12-22: no «n اعلان در زمان تمرکز رسید · برای دیدن بزن» card — the notification listener that filled
            // that list was removed (Play compliance), so the count was stale; the list stays in the app
            @Suppress("UNUSED_VARIABLE") val unused = n
        }
    }
}

/** Foreground timer + distracting-app watcher. */
class FocusService : Service() {
    private var job: Job? = null
    private var foreground = false
    private var overlay: View? = null
    private val lastWarn = HashMap<String, Long>()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val until = intent?.getLongExtra("until", FocusState.focusUntil(this)) ?: FocusState.focusUntil(this)
        // v7: the focus service shows the study chain's own notification (same id) — never a second app notification
        val blockId = FocusState.activeBlock(this)
        // v7 tap-safety: the service never adds a post of its own while the chain notification is up. startForeground runs
        // once per service life (a second FocusController.start — e.g. the «شروع» tap — does not re-post) and it reuses
        // the notification already on screen. v7 build 1 posted a «در حال مطالعه» card here and the running card a few ms
        // later — two inflations of the custom view right after a tap, so the next tap often landed on a replaced view.
        if (!foreground) {
            val chain = ir.konkur.planner.notify.BlockNotifs.CHAIN_ID
            // I3 (audit 2026-12-26): startForeground must be reached within 5 s of startForegroundService on API 26/27, and a
            // throw before it crashes the process («did not then call startForeground»). So the service goes foreground
            // FIRST — with the chain notification already on screen, or a minimal prebuilt one — and only then builds the
            // rich running card off the main thread and swaps it in under the same id.
            val shown = runCatching { getSystemService(NotificationManager::class.java).activeNotifications.firstOrNull { it.id == chain }?.notification }.getOrNull()
            val first = shown ?: try { minimalNotification(until) } catch (t: Throwable) { null }
            val type = if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0
            try {
                if (first == null) throw IllegalStateException("no foreground notification")
                ServiceCompat.startForeground(this, chain, first, type); foreground = true
            } catch (e: Throwable) {
                android.util.Log.w("FocusService", "startForeground failed", e)
                stopSelf(); return START_NOT_STICKY
            }
            if (shown == null) focusScope.launch {
                // the rich card (custom view + minute countdown); any failure keeps the minimal card, never the crash
                runCatching {
                    val card = withTimeoutOrNull(1500) { ir.konkur.planner.notify.BlockNotifs.runningCard(blockId) }
                        ?: ir.konkur.planner.notify.NotifCard(ir.konkur.planner.notify.NotifCard.Kind.FOCUS, "در حال مطالعه", "تا ساعت ${clock(until)}", countdownTo = until)
                    val resolver = ir.konkur.planner.notify.BlockNotifs.resolver(this@FocusService, blockId)
                    val rich = Notifications.build(this@FocusService, card, Notifications.CH_ONGOING, "focus/$blockId", resolver,
                        ongoing = true, fullScreen = null, deleteIntent = null, timeoutAfterMs = null, custom = true)
                    if (!foreground) return@runCatching
                    Notifications.gate.markPosted(chain, card.signature())
                    getSystemService(NotificationManager::class.java).notify(chain, rich)
                    // v9.2: the Persian-digit minute countdown of this card is re-posted once a minute (CountdownTick)
                    Notifications.track(this@FocusService, card, Notifications.CH_ONGOING, "focus/$blockId", resolver, true, null, null)
                }.onFailure { android.util.Log.w("FocusService", "rich focus card failed; minimal card stays", it) }
            }
            // v9.2: a restarted process (START_STICKY) lost the minute tick of the card on screen → re-attach it to the
            // running card when that is what the chain shows (the tick checks the signature and stops otherwise)
            else if (!ir.konkur.planner.notify.ChronoPick.live() && !Notifications.tracking()) focusScope.launch {
                runCatching {
                    val card = withTimeoutOrNull(1500) { ir.konkur.planner.notify.BlockNotifs.runningCard(blockId) } ?: return@runCatching
                    Notifications.track(this@FocusService, card, Notifications.CH_ONGOING, "focus/$blockId", ir.konkur.planner.notify.BlockNotifs.resolver(this@FocusService, blockId), true, null, null)
                }
            }
        }
        job?.cancel()
        job = focusScope.launch {
            while (isActive && System.currentTimeMillis() < until) {
                // battery: look at the foreground app only while the screen is on; sleep long while it is off
                val on = getSystemService(android.os.PowerManager::class.java)?.isInteractive ?: true
                if (on && FocusState.bool(this@FocusService, "nudge") && FocusController.hasUsageAccess(this@FocusService)) checkForeground()
                delay(if (on) 5000 else 60_000)
            }
            withContext(Dispatchers.Main) { if (System.currentTimeMillis() >= until) FocusController.stop(this@FocusService) else stopSelf() }
        }
        return START_STICKY
    }

    /** I3: a plain, prebuilt notification for the immediate startForeground (no custom view, no database read). */
    private fun minimalNotification(until: Long): android.app.Notification {
        runCatching { Notifications.createChannels(this) }   // idempotent; a missing channel would make startForeground fail
        val open = packageManager.getLaunchIntentForPackage(packageName)?.let {
            android.app.PendingIntent.getActivity(this, 31_001, it, android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT)
        }
        return NotificationCompat.Builder(this, Notifications.CH_ONGOING)
            .setSmallIcon(R.drawable.ic_stat_app)
            .setContentTitle("در حال مطالعه")
            .setContentText(if (until > 0) "تا ساعت ${clock(until)}" else "تمرکز")
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .apply { if (open != null) setContentIntent(open) }
            .build()
    }

    private fun clock(ms: Long): String {
        val t = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalTime()
        return Fa.clock(t.hour * 60 + t.minute)
    }

    private suspend fun checkForeground() {
        val usm = getSystemService(UsageStatsManager::class.java) ?: return
        val now = System.currentTimeMillis()
        val events = usm.queryEvents(now - 10_000, now)
        var last: String? = null
        val e = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(e)
            @Suppress("DEPRECATION")
            if (e.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND || (Build.VERSION.SDK_INT >= 29 && e.eventType == UsageEvents.Event.ACTIVITY_RESUMED)) last = e.packageName
        }
        val pkg = last ?: return
        if (pkg == packageName || pkg !in FocusState.set(this, "distracting")) return
        if (now - (lastWarn[pkg] ?: 0) < 60_000) return
        lastWarn[pkg] = now
        val label = runCatching { packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString() }.getOrDefault(pkg)
        withContext(Dispatchers.Main) {
            if (FocusController.hasOverlay(this@FocusService)) showOverlay(label)
            else Notifications.show(this@FocusService, 31, "الان وقت مطالعه است!", "«$label» را ببند و برگرد سر درس", Notifications.CH_NUDGE, "focus/${FocusState.activeBlock(this@FocusService)}")
        }
    }

    private fun showOverlay(app: String) {
        removeOverlay()
        val wm = getSystemService(WindowManager::class.java)
        val dp = resources.displayMetrics.density
        val font = ir.konkur.planner.bridge.PlannerSync.appTypeface(this, 2)  // the app's font (v58.3: the phone font by default)
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding((24 * dp).toInt(), (24 * dp).toInt(), (24 * dp).toInt(), (20 * dp).toInt())
            background = GradientDrawable().apply { cornerRadius = 28 * dp; setColor(0xF2232C6E.toInt()) }
            addView(TextView(context).apply { text = "⏳ الان وقت مطالعه است"; textSize = 20f; setTextColor(-1); typeface = font })
            addView(TextView(context).apply {
                text = "«$app» در زمان جلسه باز شد. چند دقیقه‌ی دیگر صبر کن؛ بعد از جلسه وقت داری."
                textSize = 15f; setTextColor(0xFFDDE1FF.toInt()); typeface = font; setPadding(0, (10 * dp).toInt(), 0, (16 * dp).toInt())
            })
            val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.END }
            row.addView(Button(context).apply {
                text = "برگرد به مطالعه"; typeface = font
                setOnClickListener {
                    removeOverlay()
                    startActivity(ir.konkur.planner.PlannerEntry.intent(this@FocusService).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK; putExtra("route", "focus/${FocusState.activeBlock(this@FocusService)}") })
                }
            })
            row.addView(Button(context).apply { text = "بستن"; typeface = font; setOnClickListener { removeOverlay() } })
            addView(row)
        }
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT).apply { gravity = Gravity.CENTER; horizontalMargin = 0.04f }
        runCatching { wm.addView(card, lp); overlay = card }
        card.postDelayed({ removeOverlay() }, 15_000)
    }

    private fun removeOverlay() {
        overlay?.let { v -> runCatching { getSystemService(WindowManager::class.java).removeView(v) } }
        overlay = null
    }

    override fun onDestroy() {
        job?.cancel(); removeOverlay()
        // v7: keep the chain notification (it now shows the break / day end) — detach instead of removing it
        runCatching { ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_DETACH) }
        super.onDestroy()
    }
}

/**
 * Notification control.
 *  filter mode «always»: every non-allowed notification is hidden and stored in the in-app log (unseen);
 *  filter mode «blocks»: the same, but only while a study block / focus session is running;
 *  «off»: v1 behaviour (log, optionally hide, only during focus sessions).
 * Allowed: the user's allow-list, the default SMS app and dialer (if enabled), alarms/calls categories,
 * ongoing notifications (music, navigation, downloads) and this app.
 */
class NotifListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val pkg = sbn.packageName
        if (pkg == packageName || sbn.isOngoing || pkg == "android" || pkg == "com.android.systemui") return
        val n = sbn.notification
        val cat = n.category
        if (cat == android.app.Notification.CATEGORY_ALARM || cat == android.app.Notification.CATEGORY_CALL ||
            cat == android.app.Notification.CATEGORY_SYSTEM) return
        val mode = FocusState.str(this, "filterMode", "off")
        val focus = FocusState.isActive(this)
        val active = when (mode) {
            "always" -> true
            "blocks" -> focus || FocusState.inStudyWindow(this)
            else -> focus
        }
        if (!active) return
        val filtering = mode != "off" || FocusState.bool(this, "hide")
        if (filtering && isAllowed(pkg)) return
        if (mode == "off" && !FocusState.bool(this, "log", true)) return
        val ex = n.extras
        val title = ex.getCharSequence(android.app.Notification.EXTRA_TITLE)?.toString()
        val text = ex.getCharSequence(android.app.Notification.EXTRA_TEXT)?.toString()
        if (title == null && text == null) return
        if ((n.flags and android.app.Notification.FLAG_GROUP_SUMMARY) != 0) { if (filtering) runCatching { cancelNotification(sbn.key) }; return }
        val app = runCatching { packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString() }.getOrDefault(pkg)
        focusScope.launch { KonkurApp.repo.db.logs().insertNotification(BlockedNotificationEntity(0, sbn.postTime, pkg, app, null, null, seen = false)  /* v8b privacy: only which app and when, never its title/text (codes, messages) */) }
        if (filtering) runCatching { cancelNotification(sbn.key) }
    }

    private fun isAllowed(pkg: String): Boolean {
        if (pkg in FocusState.set(this, "allowedApps")) return true
        if (FocusState.bool(this, "allowSms", true) && pkg == runCatching { android.provider.Telephony.Sms.getDefaultSmsPackage(this) }.getOrNull()) return true
        if (FocusState.bool(this, "allowDialer", true)) {
            val dialer = runCatching { getSystemService(android.telecom.TelecomManager::class.java).defaultDialerPackage }.getOrNull()
            if (pkg == dialer || pkg == "com.android.server.telecom") return true
        }
        return false
    }
}

/** Rejects calls during focus unless the number is on the allow-list. Needs ROLE_CALL_SCREENING (Android 10+). */
class CallScreener : CallScreeningService() {
    override fun onScreenCall(details: Call.Details) {
        val incoming = Build.VERSION.SDK_INT < 29 || details.callDirection == Call.Details.DIRECTION_INCOMING
        val number = details.handle?.schemeSpecificPart.orEmpty()
        val block = incoming && FocusState.isActive(this) && FocusState.bool(this, "calls") && !allowed(number)
        val resp = CallResponse.Builder()
        if (block) {
            resp.setDisallowCall(true).setRejectCall(true).setSkipCallLog(false).setSkipNotification(false)
            focusScope.launch { KonkurApp.repo.db.logs().insertCall(BlockedCallEntity(0, System.currentTimeMillis(), number.ifBlank { "ناشناس" })) }
        }
        respondToCall(details, resp.build())
    }

    private fun allowed(number: String): Boolean {
        val n = norm(number)
        if (n.isEmpty()) return false
        return FocusState.set(this, "allowed").any { a -> norm(a).let { it.isNotEmpty() && (it.endsWith(n) || n.endsWith(it)) } }
    }

    private fun norm(s: String) = Fa.toLatinDigits(s).filter { it.isDigit() }.takeLast(10)
}


/** v9: pure rule — a focus that was started (until > 0) and whose end is in the past still owns the DnD state */
object DndRestore {
    fun needed(focusUntil: Long, now: Long): Boolean = focusUntil > 0 && focusUntil <= now
}
