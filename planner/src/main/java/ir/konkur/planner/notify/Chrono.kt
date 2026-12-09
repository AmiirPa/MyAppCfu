package ir.konkur.planner.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.Looper
import ir.konkur.engine.Fa

/** v9: which Chronometer of a layout to use — Persian-digit font (default) or its Latin-digit twin «…_lat» */
object ChronoPick {
    fun pick(persian: Int, latin: Int): Int = if (Fa.englishDigits) latin else persian
    /**
     * v9.2 (the user's testPhone shot: «4:21:56» in Latin next to Persian lines): the shade ignores the app's fonts, so a
     * Chronometer — in the header (setUsesChronometer) or in the custom view — always shows Latin digits there.
     * Only «اعداد انگلیسی» keeps the live per-second Chronometer; «اعداد فارسی» shows [CountdownText] (whole minutes),
     * re-posted once a minute by [CountdownTick].
     */
    fun live(): Boolean = Fa.englishDigits
}

/** v9.2: the countdown of the Persian-digit mode — «۴:۲۱» (hours:minutes), or minutes only («۲۱») under an hour. */
object CountdownText {
    /** whole minutes left, rounded down like the Chronometer («4:21:56» → «۴:۲۱»); «۱» in the last minute, never «۰» */
    fun format(remainingMs: Long): String {
        val m = (remainingMs / 60_000L).coerceAtLeast(if (remainingMs > 0) 1L else 0L)
        val h = m / 60; val mm = m % 60
        return Fa.digits(if (h > 0) "$h:${mm.toString().padStart(2, '0')}" else "$mm")
    }
    /** slack after a minute boundary, so the re-post reads the new value */
    const val SLACK_MS = 150L
    /** ms until [format] changes (the next whole minute of the time left); -1 when the countdown is over */
    fun nextChangeMs(remainingMs: Long): Long {
        if (remainingMs <= 0) return -1
        val r = remainingMs % 60_000L
        return (if (r == 0L) 60_000L else r) + SLACK_MS
    }
}

/**
 * v9.2: the once-a-minute re-post of the chain notification while its card counts down in Persian-digit mode.
 * Battery: one main-thread Handler message per minute (never per second), no wake-ups (uptime-based — it simply does
 * not run while the phone sleeps), nothing is posted while the screen is off; a SCREEN_ON receiver (registered only
 * while a countdown runs) brings the shown value up to date the moment the screen turns on. It stops by itself when
 * the countdown ends, when the card on screen is no longer the one it counts for, or when «اعداد انگلیسی» is chosen
 * (the Chronometer then counts by itself).
 */
object CountdownTick {
    private val main by lazy { Handler(Looper.getMainLooper()) }
    @Volatile private var targetMs = 0L
    @Volatile private var app: Context? = null
    private var screenRx: BroadcastReceiver? = null
    private val tick = Runnable { fire() }

    /** test hook: the countdown target currently ticking (0 = stopped) */
    val target: Long get() = targetMs

    fun arm(ctx: Context, target: Long) {
        if (ChronoPick.live() || target <= System.currentTimeMillis()) { stop(); return }
        app = ctx.applicationContext ?: ctx
        targetMs = target
        main.post { schedule(); registerScreen() }
    }

    fun stop() {
        targetMs = 0L
        main.removeCallbacks(tick)
        main.post { unregisterScreen() }
    }

    private fun schedule() {
        main.removeCallbacks(tick)
        if (targetMs == 0L) return
        val d = CountdownText.nextChangeMs(targetMs - System.currentTimeMillis())
        if (d < 0) stop() else main.postDelayed(tick, d)
    }

    private fun fire() {
        val ctx = app ?: return stop()
        if (targetMs == 0L) return
        if (ChronoPick.live() || System.currentTimeMillis() >= targetMs) { stop(); return }
        val on = runCatching { ctx.getSystemService(android.os.PowerManager::class.java)?.isInteractive }.getOrNull() ?: true
        // the card on screen changed or went away → that post armed (or stopped) its own tick
        if (on && !Notifications.repostShown(ctx)) { stop(); return }
        schedule()
    }

    private fun registerScreen() {
        val ctx = app ?: return
        if (screenRx != null || targetMs == 0L) return
        val rx = object : BroadcastReceiver() { override fun onReceive(c: Context, i: Intent) { main.removeCallbacks(tick); fire() } }
        screenRx = runCatching {
            androidx.core.content.ContextCompat.registerReceiver(ctx, rx, IntentFilter(Intent.ACTION_SCREEN_ON), androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED); rx
        }.getOrNull()
    }

    private fun unregisterScreen() {
        val rx = screenRx ?: return
        screenRx = null
        runCatching { app?.unregisterReceiver(rx) }
    }
}
