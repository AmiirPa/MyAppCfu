package ir.konkur.planner.v14

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import ir.konkur.planner.notify.ActionReceiver
import ir.konkur.planner.notify.AlarmScheduler
import ir.konkur.planner.notify.ReceiverSafety
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * v14 Quick Settings tile «جلسه‌ی بعدی»: a session is running → tap stops it; else the next session of today → tap starts it
 * (the same path as the notification's «شروع»: start, ongoing card, focus, re-arm alarms); nothing left today → tap opens
 * «چند دقیقه وقت دارم». The label shows what a tap will do.
 */
class QuickTile : TileService() {
    // M3 (audit 2026-12-26): tile callbacks run on the main thread; the sessions (a database read) are now read on IO and
    // the tile is updated back on Main, instead of runBlocking in onStartListening / onClick.
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onStartListening() { super.onStartListening(); refresh() }

    override fun onDestroy() { scope.cancel(); super.onDestroy() }

    private suspend fun sessions() = withContext(Dispatchers.IO) { runCatching { V14Repo.sessions() }.getOrNull() }

    private fun refresh() {
        scope.launch {
            val s = sessions()
            val t = qsTile ?: return@launch
            runCatching {
                when {
                    s?.running != null -> { t.state = Tile.STATE_ACTIVE; t.label = "پایان جلسه"; sub(t, ir.konkur.planner.data.SubjectFa.clean(s.running.shortTitle ?: s.running.title)) }
                    s?.next != null -> { t.state = Tile.STATE_INACTIVE; t.label = "شروع جلسه"; sub(t, ir.konkur.planner.data.SubjectFa.clean(s.next.shortTitle ?: s.next.title)) }
                    else -> { t.state = Tile.STATE_INACTIVE; t.label = "چند دقیقه وقت دارم"; sub(t, null) }
                }
                t.updateTile()
            }
        }
    }
    private fun sub(t: Tile, s: String?) { if (Build.VERSION.SDK_INT >= 29) t.subtitle = s?.take(30) }

    override fun onClick() {
        super.onClick()
        val ctx = applicationContext
        scope.launch {
            val s = sessions()
            val running = s?.running; val next = s?.next
            if (running != null || next != null) {
                val what = if (running != null) "stop" else "start"; val id = (running ?: next)!!.id
                ReceiverSafety.launch({ ActionReceiver.handle(ctx, what, id) }, { AlarmScheduler.rescheduleAll(ctx) }, { refresh() })
                qsTile?.let { runCatching { it.state = if (running != null) Tile.STATE_INACTIVE else Tile.STATE_ACTIVE; it.updateTile() } }
            } else runCatching { open("minutes") }
        }
    }

    private fun open(route: String) {
        val i = ir.konkur.planner.PlannerEntry.intent(this).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP; putExtra("route", route) }
        if (Build.VERSION.SDK_INT >= 34) startActivityAndCollapse(PendingIntent.getActivity(this, 41, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
        else @Suppress("DEPRECATION") startActivityAndCollapse(i)
    }
}
