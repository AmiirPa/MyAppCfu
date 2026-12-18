package ir.konkur.planner.notify

import android.content.Context
import ir.konkur.engine.Fa
import ir.konkur.planner.KonkurApp
import ir.konkur.planner.data.BlockStatus
import ir.konkur.planner.data.FocusState
import ir.konkur.planner.data.ShortText
import java.time.LocalTime

/** Optional persistent notification: current block with a live countdown, or the next block. Toggle in settings. */
object Ongoing {
    /** v9 row 45: the «از الان شروع کردم» action on every ongoing card (re-plans today from this minute) */
    val FROM_NOW = NotifCard.Act("از الان شروع کردم", "fromnow", true)

    suspend fun update(ctx: Context, force: Boolean = false) {
        val a = FocusState.app(ctx)
        if (!a.ongoingNotification) {
            val t = runCatching { ctx.getSystemService(android.app.NotificationManager::class.java).activeNotifications
                .firstOrNull { it.id == Notifications.ID_ONGOING }?.notification?.extras?.getString(Notifications.EXTRA_TYPE) }.getOrNull()
            if (t == "ongoing") Notifications.cancel(ctx, Notifications.ID_ONGOING)
            return
        }
        val repo = KonkurApp.repo
        if (!repo.prefs.profileNow().onboardingDone) return
        // v7: same id as the block chain — never cover a start / end alert that is waiting for a tap
        val active = runCatching { ctx.getSystemService(android.app.NotificationManager::class.java).activeNotifications
            .firstOrNull { it.id == Notifications.ID_ONGOING }?.notification?.extras?.getString(Notifications.EXTRA_TYPE) }.getOrNull()
        if (active != null && active !in setOf("ongoing", "pause")) return
        val today = repo.today()
        val now = LocalTime.now().let { it.hour * 60 + it.minute }
        val bs = repo.db.blocks().range(today, today).filter { it.status == BlockStatus.PENDING }
        val running = bs.firstOrNull { it.actualStart != null } ?: bs.firstOrNull { it.start <= now && it.end > now }
        val next = bs.firstOrNull { it.start > now && it.id != running?.id }
        fun name(id: String?, t: String) = if (id != null) repo.subjectTitle(id) else ShortText.clean(t)
        val bed = repo.bedMinute()
        val chain = BlockNotifs.CHAIN_ID
        val wake = repo.prefs.profileNow().wakeMinute
        // v15.1 (H, the user 01:22: «خیلی چیزای چرت میزاری تو اعلان»): title = the lesson in full, ONE line «ساعت ۰۶:۲۰ تا ۰۶:۴۰», and
        // «۱۵ دقیقه مانده» only under an hour. No remaining-plan / time-to-bed line. No persistent «next» card in sleep hours or
        // when the next session is more than ~2 h away. «از الان شروع کردم» only within 15 minutes of the session.
        fun clearOngoing() {
            val t = runCatching { ctx.getSystemService(android.app.NotificationManager::class.java).activeNotifications
                .firstOrNull { it.id == Notifications.ID_ONGOING }?.notification?.extras?.getString(Notifications.EXTRA_TYPE) }.getOrNull()
            if (t == "ongoing") Notifications.cancel(ctx, Notifications.ID_ONGOING)
        }
        if (running != null && !(running.actualStart == null && SnoozeStore.snoozed(ctx, running.id))) {
            // MyAppCfu: the session's ONE card ([SessionCard]): «وقت شروع است / از ۱۶:۱۵ شروع شده؛ هنوز تأیید نکردی» with
            // «شروع کردم / ۱۰ دقیقه بعد / نخواندم» until he confirms, «در حال مطالعه» with «تمام کردم / ۱۰ دقیقه بیشتر / توقف»
            // only after «شروع کردم» (it said «در حال مطالعه» over «از الان شروع کردم» before); the countdown is the system's own
            BlockNotifs.runningCard(running.id)?.let { card ->
                Notifications.postCard(ctx, chain, card, Notifications.CH_ONGOING, "focus/${running.id}", BlockNotifs.resolver(ctx, running.id),
                    ongoing = true, force = force)
            }
        } else if (next != null && NextUp.persistNext(now, next.start, true, bed, wake)) {
            BlockNotifs.sessionCard(next.id, System.currentTimeMillis(), SessionCard.State.BEFORE)?.let { card ->
                Notifications.postCard(ctx, chain, card.copy(kind = NotifCard.Kind.IDLE), Notifications.CH_ONGOING, "home", BlockNotifs.resolver(ctx, next.id),
                    ongoing = true, force = force)
            }
        } else if (next == null && bs.isNotEmpty() && !NextUp.inSleep(now, bed, wake)) {
            // sessions of today still unlogged (awake hours only): one quiet line
            val card = NotifCard(NotifCard.Kind.IDLE, "${Fa.digits(bs.size)} جلسه‌ی امروز ثبت نشده", "با یک ضربه ثبتش کن")
            Notifications.postCard(ctx, chain, card, Notifications.CH_ONGOING, "home", { null }, ongoing = true, force = force)
        } else clearOngoing()
    }
}
