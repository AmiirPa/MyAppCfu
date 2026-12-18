package ir.konkur.planner.island

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager

/**
 * v13 «جزیره‌ی پویا»: the overlay window ([IslandView]) and its controller. Session events come from the study chain
 * ([ir.konkur.planner.notify.BlockNotifs] running / end / break, [ir.konkur.planner.notify.PauseNotif]); the model is the pure
 * [Island] state machine. The window is added first (allowed with «نمایش روی برنامه‌های دیگر»), then [IslandService] is
 * started in the foreground so the process keeps it; both go when the island is idle.
 * NOT device-verified on Samsung (written and unit-tested offline; One UI may treat overlays differently).
 */
object IslandController {
    private const val PREFS = "island"
    private val main = Handler(Looper.getMainLooper())
    @Volatile var model: Island.Model = Island.Model(); private set
    @Volatile var appInFront = false
    @Volatile private var fullscreen = false
    private var view: IslandView? = null
    private var params: WindowManager.LayoutParams? = null
    private var app: Context? = null
    private var serviceOn = false

    /* ------------------------------------------------------------------ settings (SharedPreferences, codec in Island.Settings) */
    fun settings(ctx: Context): Island.Settings = Island.Settings.decode(ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp(PREFS), Context.MODE_PRIVATE).getString("s", null))
    fun save(ctx: Context, s: Island.Settings) {
        ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp(PREFS), Context.MODE_PRIVATE).edit().putString("s", s.encode()).apply()
        if (!s.live) ir.konkur.planner.notify.LiveNotif.cancel(ctx)
        main.post { refresh(ctx.applicationContext) }
    }
    fun permitted(ctx: Context) = Settings.canDrawOverlays(ctx)

    /* ------------------------------------------------------------------ events */
    fun on(ctx: Context, e: Island.Ev) {
        val c = ctx.applicationContext; app = c
        main.post {
            model = Island.reduce(model, e)
            refresh(c)
        }
    }
    fun setAppInFront(ctx: Context, front: Boolean) { appInFront = front; main.post { refresh(ctx.applicationContext) } }

    private val ticker = object : Runnable {
        override fun run() {
            val c = app ?: return
            model = Island.reduce(model, Island.Ev.Tick(System.currentTimeMillis()))
            refresh(c)
        }
    }

    private fun screenOn(ctx: Context) = runCatching { ctx.getSystemService(PowerManager::class.java).isInteractive }.getOrDefault(true)

    /** applies the model: window shown / hidden / removed, service started / stopped, next tick scheduled */
    fun refresh(ctx: Context) {
        app = ctx
        val s = settings(ctx)
        val ok = permitted(ctx)
        val vis = Island.visible(model, s, ok, appInFront, fullscreen)
        if (Island.serviceNeeded(model, s, ok)) {
            ensureWindow(ctx, s)
            view?.visibility = if (vis) android.view.View.VISIBLE else android.view.View.GONE
            view?.update(model, System.currentTimeMillis())
            if (!serviceOn) runCatching {
                // v13.1: a plain start — the service never needs a notification of its own ([IslandService])
                ctx.startService(Intent(ctx, IslandService::class.java))
                serviceOn = true
            }
        } else {
            removeWindow(ctx)
            if (serviceOn) { runCatching { ctx.stopService(Intent(ctx, IslandService::class.java)) }; serviceOn = false }
        }
        main.removeCallbacks(ticker)
        Island.tickMs(model, vis, screenOn(ctx))?.let { main.postDelayed(ticker, it) }
    }

    /* ------------------------------------------------------------------ window */
    private fun ensureWindow(ctx: Context, s: Island.Settings) {
        val existing = view
        if (existing != null) {
            existing.minimal = fullscreen && s.style == "apple"
            if (existing.settings != s) {
                val restyle = existing.settings.style != s.style || existing.settings.size != s.size
                existing.settings = s
                if (restyle) { removeWindow(ctx) } else return
            } else return
        }
        val wm = ctx.getSystemService(WindowManager::class.java)
        val fam = runCatching { ir.konkur.planner.notify.FontPick.family(ir.konkur.planner.data.FocusState.app(ctx)) }.getOrNull()
            ?: ir.konkur.planner.bridge.PlannerSync.hostFontId(ctx) ?: "system"   // the app's own font (v58.3: phone font by default)
        val tf = runCatching { ir.konkur.planner.art.Fonts.get(ctx, fam, 0) }.getOrDefault(android.graphics.Typeface.DEFAULT)
        val tfb = runCatching { ir.konkur.planner.art.Fonts.get(ctx, fam, 2) }.getOrDefault(android.graphics.Typeface.DEFAULT_BOLD)
        val dark = (ctx.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val accent = runCatching { ir.konkur.planner.ui.theme.accentArgb(ctx, ir.konkur.planner.data.FocusState.app(ctx)).first }.getOrDefault(0xFF5B6CF0.toInt())
        val lp = WindowManager.LayoutParams(1, 1,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                (if (s.style == "minimal") WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE else 0),
            PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.START
            if (Build.VERSION.SDK_INT >= 28) layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            title = "KonkurIsland"
        }
        val v = IslandView(ctx, tf, tfb, s, dark, accent, { screen(ctx) },
            onShape = { x, y, w, h -> main.post { place(ctx, x, y, w, h) } },
            onAction = { what -> action(ctx, what) },
            onHide = { on(ctx, Island.Ev.Hide) },
            onDrag = { dx, done -> drag(ctx, dx, done) })
        v.minimal = fullscreen && s.style == "apple"
        // fullscreen apps: the status bar is hidden → «اپل» shrinks to its minimal circle, the other styles hide
        v.setOnApplyWindowInsetsListener { _, insets ->
            val fs = if (Build.VERSION.SDK_INT >= 30) !insets.isVisible(android.view.WindowInsets.Type.statusBars()) else false
            if (fs != fullscreen) { fullscreen = fs; main.post { refresh(ctx) } }
            insets
        }
        runCatching { wm.addView(v, lp); view = v; params = lp }
    }

    private fun removeWindow(ctx: Context) {
        val v = view ?: return
        runCatching { ctx.getSystemService(WindowManager::class.java).removeView(v) }
        view = null; params = null
    }

    /** this device's geometry: screen, status bar / navigation insets and the punch-hole (DisplayCutout) bounds */
    fun screen(ctx: Context): Island.Screen {
        val dm = ctx.resources.displayMetrics
        var st = (24 * dm.density).toInt(); var nb = (48 * dm.density).toInt()
        var cut: android.graphics.Rect? = null
        var w = dm.widthPixels; var h = dm.heightPixels
        if (Build.VERSION.SDK_INT >= 30) runCatching {
            val m = ctx.getSystemService(WindowManager::class.java).currentWindowMetrics
            w = m.bounds.width(); h = m.bounds.height()
            val ins = m.windowInsets
            st = ins.getInsets(android.view.WindowInsets.Type.statusBars()).top.takeIf { it > 0 } ?: st
            nb = ins.getInsets(android.view.WindowInsets.Type.navigationBars()).bottom
            // the punch-hole: a top cutout narrower than half the screen (a notch / wide cutout is not a punch-hole)
            cut = ins.displayCutout?.boundingRects?.firstOrNull { it.top <= st && it.width() < w / 2 }
        }
        val c = cut
        return if (c != null) Island.Screen(w, h, dm.density, st, nb, c.left, c.top, c.right, c.bottom) else Island.Screen(w, h, dm.density, st, nb)
    }

    private fun place(ctx: Context, x: Int, y: Int, w: Int, h: Int) {
        val v = view ?: return; val lp = params ?: return
        if (lp.x == x && lp.y == y && lp.width == w && lp.height == h) return
        lp.x = x; lp.y = y; lp.width = w; lp.height = h
        runCatching { ctx.getSystemService(WindowManager::class.java).updateViewLayout(v, lp) }
    }

    /** long-press drag (horizontal), then snap to the nearest of left / camera centre / right; the choice is kept */
    private fun drag(ctx: Context, dx: Float, done: Boolean) {
        val v = view ?: return
        v.dragDx = dx; v.update(model, System.currentTimeMillis())
        if (!done) return
        val scr = screen(ctx); val lp = params ?: return
        val cx = lp.x + lp.width / 2f
        val third = scr.w / 3f
        val cur = settings(ctx)
        val pos = when { cx < third -> "left"; cx > 2 * third -> "right"; else -> "cutout" }
        val newPos = if (cur.pos == "bottom" && pos == "cutout") "bottom" else pos
        save(ctx, cur.copy(pos = newPos))
        val ns = settings(ctx); v.settings = ns
        // the island now belongs to the new anchor; the remaining offset (where the finger left it) springs back to 0
        val m = v.marginPx
        val cw = lp.width - 2 * m; val chh = lp.height - 2 * m
        val newX = Island.origin(ns.style, ns.pos, scr, cw, chh).first
        val offset = (lp.x + m) - newX
        android.animation.ValueAnimator.ofFloat(1f, 0f).apply {
            duration = 320; interpolator = android.view.animation.OvershootInterpolator(1.2f)
            addUpdateListener { a -> v.dragDx = offset * (a.animatedValue as Float); v.update(model, System.currentTimeMillis()) }
            start()
        }
    }

    private fun action(ctx: Context, what: String) {
        val id = model.session?.blockId ?: return
        runCatching { ir.konkur.planner.notify.BlockNotifs.actionPi(ctx, what, id).send() }
        when (what) {
            "pause15" -> on(ctx, Island.Ev.Pause(System.currentTimeMillis()))
            "resume" -> on(ctx, Island.Ev.Resume(System.currentTimeMillis()))
            "stop" -> on(ctx, Island.Ev.End(System.currentTimeMillis()))
        }
        view?.setExpanded(false)
    }

    /** the explanation + system screen for «نمایش روی برنامه‌های دیگر» */
    fun permissionIntent(ctx: Context): Intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, android.net.Uri.parse("package:${ctx.packageName}"))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}

/** keeps the process (and the overlay) alive while a session is shown; a silent, minimum-importance notification */
class IslandService : Service() {
    private val screen = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) { IslandController.refresh(c.applicationContext) }
    }
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onCreate() {
        super.onCreate()
        runCatching { registerReceiver(screen, IntentFilter().apply { addAction(Intent.ACTION_SCREEN_ON); addAction(Intent.ACTION_SCREEN_OFF) }) }
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // v13.1 (the user: «جزیره‌ی پویا روشن است» — an extra notification he hates): the island never posts a notification. When the
        // session notification is up it is REUSED (same id → nothing new in the shade); otherwise the service runs without one
        // (the session's own foreground service keeps the process alive) — started with startService, so nothing is required.
        val nm = getSystemService(NotificationManager::class.java)
        val chain = runCatching { nm.activeNotifications.firstOrNull { it.id == ir.konkur.planner.notify.NotifIds.CHAIN && (it.notification.flags and Notification.FLAG_ONGOING_EVENT) != 0 } }.getOrNull()
        if (chain != null) runCatching {
            if (Build.VERSION.SDK_INT >= 34) startForeground(chain.id, chain.notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE) else startForeground(chain.id, chain.notification)
        }
        runCatching { nm.cancel(ID) }   // an «island is on» card left by v13
        return START_NOT_STICKY
    }
    override fun onDestroy() {
        // the reused session notification must STAY when the island goes (detach, never remove)
        runCatching { if (Build.VERSION.SDK_INT >= 24) stopForeground(STOP_FOREGROUND_DETACH) }
        runCatching { unregisterReceiver(screen) }; super.onDestroy()
    }
    companion object { const val CH = "kp_island"; const val ID = 7741 }
}
