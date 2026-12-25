package ir.konkur.planner.notify

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import ir.konkur.engine.Fa
import ir.konkur.engine.JalaliDate
import ir.konkur.planner.KonkurApp
import ir.konkur.planner.art.Col
import ir.konkur.planner.data.*
import ir.konkur.planner.focus.FocusController
import ir.konkur.planner.widget.Widgets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.time.LocalTime

object AlarmScheduler {
    const val T_START = 0
    const val T_END = 1
    const val T_REVIEW = 2
    const val T_SNOOZE = 3
    const val T_BEFORE = 4
    const val T_REPEAT = 5
    const val T_MORNING = 10
    const val T_NIGHT = 11
    const val T_QUOTE = 12
    const val T_ONGOING = 13
    /** v7: every block boundary (start, end, break end) of today/tomorrow — widgets + ongoing re-render, independent of notification switches */
    const val T_BOUNDARY = 14
    /** v7: local midnight — the new day is re-planned headless (stale night plans discarded) and everything re-armed */
    const val T_MIDNIGHT = 15
    /** v9 checklist 12: the day-end summary of every unreported block of today */
    const val T_DAYEND = 6
    const val BOUNDARY_COUNT = 20
    private const val SP = "alarms"

    fun canExact(ctx: Context): Boolean {
        val am = ctx.getSystemService(AlarmManager::class.java)
        return Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()
    }

    private fun minuteNow() = LocalTime.now().let { it.hour * 60 + it.minute }

    /** v13.1: the last arming (for tests and the «وضعیت اعلان‌ها» line): codes armed and the first error, if any */
    @Volatile var lastArmed: Int = 0; private set
    @Volatile var lastError: String? = null; private set

    /**
     * Re-creates all alarms for today and tomorrow. Safe to call often.
     * v13.1 hotfix (the user 2026-12-07 «هیچ اعلانی نمی‌آید»): the session alarms are armed FIRST and every side job
     * (wake / bed, widgets, ongoing card, blocker windows) is guarded, so no exception in one of them can leave the day
     * without alarms; the previous alarms are cancelled only AFTER the new set is armed (and only those not re-armed).
     */
    // perf: the arming does ~20 AlarmManager binder calls + DB/prefs reads; callers launch it from viewModelScope / UI
    // scopes (Main), so it used to block the UI thread (~30 ms on planner open). It now always runs on IO, one at a
    // time (two overlapping runs would race on the saved «codes» set).
    private val rescheduleLock = kotlinx.coroutines.sync.Mutex()

    suspend fun rescheduleAll(ctx: Context) = kotlinx.coroutines.withContext(Dispatchers.IO) {
        rescheduleLock.withLock { rescheduleAllNow(ctx) }
    }

    private suspend fun rescheduleAllNow(ctx: Context) {
        val repo = KonkurApp.repo
        val prefs = repo.prefs.appNow()
        val am = ctx.getSystemService(AlarmManager::class.java)
        val sp = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp(SP), Context.MODE_PRIVATE)
        val oldCodes = sp.getStringSet("codes", emptySet()).orEmpty().toSet()
        val codes = mutableSetOf<String>()
        var err: String? = null
        fun arm(code: Int, at: Long, i: Intent, alarmClock: Boolean, inexact: Boolean = false) {
            try { set(ctx, am, code, at, i, alarmClock, inexact); codes += "$code:${i.getIntExtra("type", 0)}" }
            catch (e: Throwable) { if (err == null) err = "arm:" + e.javaClass.simpleName }
        }
        val today = repo.today()
        val now = System.currentTimeMillis()
        val all = repo.db.blocks().range(today, today + 1)
        val blocks = all.filter { it.status == BlockStatus.PENDING }
        val onboarded = repo.prefs.profileNow().onboardingDone
        // 1) session alarms (start / before / end) — the notifications the user relies on
        if (onboarded && (prefs.notificationsEnabled || prefs.focusEnabled)) for (b in blocks) {
            val startAt = b.actualStart ?: repo.millis(b.epochDay, b.start)
            val endAt = startAt + b.minutes * 60_000L
            if (b.notify && b.actualStart == null && startAt > now) {
                arm(code(b.id, T_START), startAt, intent(ctx, T_START, b.id), true /* setAlarmClock: never deferred by Doze / Samsung battery */)
                if (prefs.notifyBefore > 0 && startAt - prefs.notifyBefore * 60_000L > now)
                    arm(code(b.id, T_BEFORE), startAt - prefs.notifyBefore * 60_000L, intent(ctx, T_BEFORE, b.id), false)
            }
            // v12 timing fix: END is an alarm clock like START (Doze / One UI rate-limit setExactAndAllowWhileIdle)
            if (b.notify && endAt > now) arm(code(b.id, T_END), endAt, intent(ctx, T_END, b.id), true)
        }
        if (onboarded) {
            // 2) the midnight re-plan (new day built headless) — always armed
            arm(399_000_003, repo.millis(today + 1, 0) + 30_000L, intent(ctx, T_MIDNIGHT, 0), false)
            // 3) every boundary of today/tomorrow: widgets + ongoing re-render, chain re-arm
            val bounds = all.flatMap { b ->
                val s0 = b.actualStart ?: repo.millis(b.epochDay, b.start)
                listOf(s0 - 5 * 60_000L, s0, s0 + (b.minutes - 5).coerceAtLeast(1) * 60_000L /* v9 row 42: «۵ دقیقه تا پایان» */, s0 + b.minutes * 60_000L, s0 + (b.minutes + b.breakAfter) * 60_000L)
            }.filter { it > now + 1000 }.distinct().sorted().take(BOUNDARY_COUNT)
            bounds.forEachIndexed { i, at -> arm(430_000_000 + i, at + 1500, intent(ctx, T_BOUNDARY, i.toLong()), false) }
            // 4) day-level reminders (morning / night / day end / quote), independent of the per-block switches
            if (prefs.morningEnabled) for (day in listOf(today, today + 1)) {
                val at = runCatching { repo.millis(day, morningMinute(prefs, day)) }.getOrDefault(0L)
                if (at > now) arm(dayCode(day, T_MORNING), at, intent(ctx, T_MORNING, day), false)
            }
            if (prefs.nightEnabled) for (day in listOf(today, today + 1)) {
                val at = repo.millis(day, prefs.nightMinute)
                if (at > now) arm(dayCode(day, T_NIGHT), at, intent(ctx, T_NIGHT, day), false)
            }
            run {
                val at = repo.millis(today, prefs.nightMinute.coerceAtLeast(20 * 60)) - 15 * 60_000L
                if (at > now) arm(dayCode(today, T_DAYEND), at, intent(ctx, T_DAYEND, today), false)
            }
            // MyAppCfu 2026-12-22 (the user: «اعلان‌های گنگ و بی‌هدف»): the «جمله‌ی روز» notification asked nothing and led nowhere —
            // no longer armed (the quote widget and the quotes screen stay)
        }
        // 5) cancel only the alarms of the last arming that were not re-armed now (moved / deleted sessions)
        oldCodes.filter { it !in codes }.forEach { c ->
            runCatching {
                val code = c.substringBefore(':').toIntOrNull() ?: return@runCatching
                val type = c.substringAfter(':', "0").toIntOrNull() ?: 0
                val match = Intent(ctx, AlarmReceiver::class.java).apply { action = "ir.konkur.planner.ALARM_$type" }
                pending(ctx, code, match, PendingIntent.FLAG_NO_CREATE)?.let { am.cancel(it); it.cancel() }
            }
        }
        sp.edit().putStringSet("codes", codes).putLong("armedAt", now).apply()
        lastArmed = codes.size
        // 6) side jobs, each guarded
        runCatching { WakeBed.schedule(ctx) }.onFailure { if (err == null) err = "wakebed:" + it.javaClass.simpleName }
        runCatching {
            FocusState.setStudyWindows(ctx, blocks.map { b -> val s = b.actualStart ?: repo.millis(b.epochDay, b.start); s to (s + b.minutes * 60_000L) })
        }
        runCatching {
            ir.konkur.planner.focus.GuardStore.setWindows(ctx, blocks.map { b ->
                val s = b.actualStart ?: repo.millis(b.epochDay, b.start)
                ir.konkur.engine.GuardRules.Window(s, s + b.minutes * 60_000L, b.id, Titles.block(repo, b))
            })
        }
        runCatching { Widgets.updateAll(ctx) }
        runCatching { Notifications.reconcileShown(ctx) }
        runCatching { Ongoing.update(ctx) }.onFailure { if (err == null) err = "ongoing:" + it.javaClass.simpleName }
        lastError = err
        err?.let { e -> runCatching { repo.event("error", null, -7, extra = "reschedule:$e") } }
    }

    /** morning reminder minute: user value, or 15 min after waking (سرباز معلم travel days are earlier). */
    fun morningMinute(a: AppPrefs, day: Long): Int {
        if (a.morningMinute >= 0) return a.morningMinute
        val idx = Fa.WEEK.indexOf(LocalDate.ofEpochDay(day).dayOfWeek) + 1
        return if (a.soldier.enabled) Soldier.morningMinute(a.soldier, idx) else 6 * 60 + 15
    }

    private fun nextQuoteTime(a: AppPrefs, now: Long): Long {
        val t = LocalTime.now(); val m = t.hour * 60 + t.minute
        val every = a.quoteEveryMinutes.coerceAtLeast(30)
        val repo = KonkurApp.repo
        val today = repo.today()
        var cand = m + every
        return when {
            m < a.quoteFrom -> repo.millis(today, a.quoteFrom)
            cand <= a.quoteTo -> now + every * 60_000L
            else -> repo.millis(today + 1, a.quoteFrom)
        }
    }

    fun snooze(ctx: Context, blockId: Long, minutes: Int = 5) {
        val am = ctx.getSystemService(AlarmManager::class.java)
        set(ctx, am, code(blockId, T_SNOOZE), System.currentTimeMillis() + minutes * 60_000L, intent(ctx, T_START, blockId), false)
    }

    /** insistent mode: alert again in [seconds] unless acknowledged */
    fun scheduleRepeat(ctx: Context, blockId: Long, kind: Int, count: Int, seconds: Int) {
        val am = ctx.getSystemService(AlarmManager::class.java)
        val i = intent(ctx, T_REPEAT, blockId).putExtra("kind", kind).putExtra("count", count)
        set(ctx, am, code(blockId, T_REPEAT), System.currentTimeMillis() + seconds * 1000L, i, false)
    }
    /** v9 (audit): a snooze of a block that was logged meanwhile is cancelled */
    fun cancelSnooze(ctx: Context, blockId: Long) {
        val am = ctx.getSystemService(AlarmManager::class.java)
        pending(ctx, code(blockId, T_SNOOZE), intent(ctx, T_START, blockId), PendingIntent.FLAG_NO_CREATE)?.let { am.cancel(it); it.cancel() }
    }
    fun cancelRepeat(ctx: Context, blockId: Long) {
        val am = ctx.getSystemService(AlarmManager::class.java)
        pending(ctx, code(blockId, T_REPEAT), intent(ctx, T_REPEAT, blockId), PendingIntent.FLAG_NO_CREATE)?.let { am.cancel(it); it.cancel() }
    }

    private fun code(blockId: Long, type: Int) = ReqCode.of(blockId, 40_000_000, 8, type)
    private fun dayCode(day: Long, type: Int) = 410_000_000 + (day % 100_000).toInt() * 16 + type

    private fun intent(ctx: Context, type: Int, blockId: Long) =
        Intent(ctx, AlarmReceiver::class.java).apply {
            action = "ir.konkur.planner.ALARM_$type"
            putExtra("type", type); putExtra("block", blockId)
        }

    private fun pending(ctx: Context, code: Int, i: Intent?, flags: Int): PendingIntent? =
        PendingIntent.getBroadcast(ctx, code, i ?: Intent(ctx, AlarmReceiver::class.java), flags or PendingIntent.FLAG_IMMUTABLE)

    private fun set(ctx: Context, am: AlarmManager, code: Int, at: Long, i: Intent, alarmClock: Boolean, inexact: Boolean = false) {
        val pi = pending(ctx, code, i, PendingIntent.FLAG_UPDATE_CURRENT)!!
        // MyAppCfu 2026-12-11 («اعلان‌ها سر وقت نمی‌آیند»): without the exact-alarm grant the fallback was setWindow, which
        // Doze and One UI defer for many minutes. Now: USE_EXACT_ALARM (Android 13+) grants exact alarms to this study-alarm
        // app; without it the fallback is setAndAllowWhileIdle (fires in Doze; at most a few minutes late), and the planner
        // asks once in the app for the exact-alarm / battery exemption ([DeliveryCheck]).
        try {
            if (!inexact && canExact(ctx)) {
                if (alarmClock) am.setAlarmClock(AlarmManager.AlarmClockInfo(at, Notifications.openAppIntent(ctx)), pi)
                else am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            } else if (inexact) am.setWindow(AlarmManager.RTC_WAKEUP, at, 10 * 60_000L, pi)
            // planner repair: without exact alarms a plain window is held back by deep sleep (Doze / Samsung) for hours, so
            // the start alert never came; «while idle» still fires in deep sleep (a few minutes late at worst)
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        } catch (e: Exception) {
            // v13.1: any failure of the exact path (SecurityException, One UI limits) falls back to a while-idle alarm
            runCatching { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi) }
                .onFailure { am.setWindow(AlarmManager.RTC_WAKEUP, at, 60_000L, pi) }
        }
    }
}

private val receiverScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

/** Builds every block / day notification (short, clean text; styled custom views). */
object BlockNotifs {
    /** v7: one notification for the whole study chain (before → start → running → end → break), updated in place,
     *  so the previous block's notification never stays beside the next one */
    const val CHAIN_ID = NotifIds.CHAIN
    
    fun actionPi(ctx: Context, what: String, blockId: Long): PendingIntent {
        // v7: request code unique per (chain, action, block); actions that open a screen go straight to the activity
        // (Android 12+ blocks receiver→activity trampolines from notifications)
        val rc = ActionCodes.code(CHAIN_ID, what, blockId)
        if (what == "partial" || what == "focus" || what == "pause_custom" || what == "suspect") {
            val route = when (what) { "partial", "suspect" -> "log/$blockId"; "focus" -> "focus/$blockId"; else -> "pause" }
            return PendingIntent.getActivity(ctx, rc, ir.konkur.planner.PlannerEntry.intent(ctx).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP; putExtra("route", route); action = "ir.konkur.planner.OPEN_$what.$blockId"
            }, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }
        val i = Intent(ctx, ActionReceiver::class.java).apply {
            action = "ir.konkur.planner.ACT_$what.$blockId"; putExtra("what", what); putExtra("block", blockId)
        }
        return PendingIntent.getBroadcast(ctx, rc, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }
    fun resolver(ctx: Context, blockId: Long): (NotifCard.Act) -> PendingIntent? = { actionPi(ctx, it.what, blockId) }

    fun logButtons(ctx: Context, a: AppPrefs, id: Long) = listOf(
        Notifications.Btn("خواندم", a.status("done"), actionPi(ctx, "done", id)),
        Notifications.Btn("ناقص", a.status("partial"), actionPi(ctx, "partial_quick", id)),
        Notifications.Btn("نخواندم", a.status("missed"), actionPi(ctx, "missed", id)))

    private suspend fun info(id: Long): Triple<BlockEntity, String, String>? {
        val repo = KonkurApp.repo
        val b = repo.db.blocks().byId(id) ?: return null
        return Triple(b, Titles.block(repo, b), ShortText.block(repo.portions(b)))
    }

    /** «+۱۰ دقیقه»: the plus and the number stay together in one isolate, the unit follows */
    fun plus(n: Int) = "\u2066+${Fa.digits(n)}\u2069 دقیقه"

    /** v7 icon per block kind: test / analysis → answer sheet, mock exam → stopwatch, review → arrow over book */
    fun iconFor(b: BlockEntity): String? = iconForKinds(KonkurApp.repo.portions(b).map { it.kind })
    fun iconForKinds(kinds: List<ir.konkur.engine.TaskKind>): String? {
        val k = kinds.firstOrNull() ?: return null
        return when (k) {
            ir.konkur.engine.TaskKind.MOCK_EXAM, ir.konkur.engine.TaskKind.INSTITUTE_EXAM -> "exam"
            ir.konkur.engine.TaskKind.TEST_TALIFI, ir.konkur.engine.TaskKind.TEST_KONKUR, ir.konkur.engine.TaskKind.ANALYSIS, ir.konkur.engine.TaskKind.MINI_TEST -> "test"
            ir.konkur.engine.TaskKind.REVIEW, ir.konkur.engine.TaskKind.WEEKLY_REVIEW, ir.konkur.engine.TaskKind.MONTHLY_REVIEW -> "review"
            else -> null
        }
    }

    /** v13.1 (the user 23:15: «بعدی … از ۱۶:۰۰» although the next session was tomorrow 06:20): the first PENDING session whose
     *  ABSOLUTE start (day + minute) is after now and after this session's end — today or any of the next 7 days */
    private suspend fun nextOf(b: BlockEntity): BlockEntity? {
        val repo = KonkurApp.repo
        val today = repo.today(); val now = repo.nowMinute()
        val list = repo.db.blocks().range(minOf(today, b.epochDay), maxOf(today, b.epochDay) + 7).filter { it.status == BlockStatus.PENDING && !it.optional && it.id != b.id }
        val after = if (b.epochDay == today) b.end else null
        val pick = SessionLines.pickNext(list.map { SessionLines.Slot(it.id, it.epochDay, it.start, it.end) }, today, now, b.id, after) ?: return null
        return list.firstOrNull { it.id == pick.id }
    }
    /** v13.1: «بعدی · فردا ساعت ۰۶:۲۰ — ریاضی و آمار دهم · درس ۱ · ص ۱۰–۱۳» ([SessionLines]) */
    @Suppress("UNUSED_PARAMETER")
    private suspend fun nextLine(b: BlockEntity?, shownMin: Int? = null): String? = b?.let { n -> info(n.id)?.second?.let {
        SessionLines.next(KonkurApp.repo.today(), SessionLines.Slot(n.id, n.epochDay, n.start, n.end), phraseOf(n, it)) } }
    /** v10: the block in the user's plain form «فیلم پیش‌نیاز ریاضی هفتم از دقیقه‌ی ۰ تا ۱۵» from its portions */
    fun phraseOf(b: BlockEntity, title: String): String = runCatching { NotifWork.phrase(KonkurApp.repo.portions(b), title) }.getOrDefault(NotifWork.phraseOfTitle(title))

    /* ---- the cards (pure content; posting is one call each) ---- */

    /**
     * MyAppCfu 2026-12-11: the ONE card of session [id] at [nowMs] ([SessionCard]): what (subject + the lesson's real title +
     * amount) / when (the real range: the confirmed start + minutes once started) / status (only «در حال مطالعه» after
     * «شروع کردم») + the exact countdown, and actions that run the session without opening the app. [force] = the state the
     * caller knows (the START alarm → DUE / LATE, the END alarm → ENDED), else from the clock.
     */
    suspend fun sessionCard(id: Long, nowMs: Long = System.currentTimeMillis(), force: SessionCard.State? = null): NotifCard? {
        val (b, title, _) = info(id) ?: return null
        val repo = KonkurApp.repo
        val planned = repo.millis(b.epochDay, b.start)
        val startAt = b.actualStart ?: planned
        val endAt = startAt + b.minutes * 60_000L
        val st = force ?: SessionCard.state(nowMs, planned, endAt, b.actualStart)
        val startMin = repo.minuteOf(startAt); val endMin = repo.minuteOf(endAt)
        @Suppress("UNUSED_VARIABLE") val unusedTitle = title
        val what = whatOf(b)
        // WHAT NEXT on every state (start, running, end): the break and the session after this one
        val nb = nextOf(b)
        return SessionCard.card(st, what, startMin, endMin, startAt, endAt, b.subjectId, b.id,
            next = SessionCard.nextLine(endMin, nb?.let { whatOf(it) }, nb?.start, nb?.let { (it.epochDay - repo.today()).toInt() } ?: 0), lastOfDay = st == SessionCard.State.ENDED && nb == null,
            icon = iconFor(b), nextSubject = nb?.subjectId)
    }

    suspend fun startCard(id: Long): NotifCard? {
        val now = System.currentTimeMillis()
        val b = KonkurApp.repo.db.blocks().byId(id) ?: return null
        val planned = KonkurApp.repo.millis(b.epochDay, b.start)
        val st = if (now - planned > SessionCard.LATE_MIN * 60_000L) SessionCard.State.LATE else SessionCard.State.DUE
        return sessionCard(id, now, if (b.actualStart != null) SessionCard.State.RUNNING else st)
    }

    suspend fun runningCard(id: Long, nowMs: Long = System.currentTimeMillis()): NotifCard? {
        val b = KonkurApp.repo.db.blocks().byId(id) ?: return null
        val repo = KonkurApp.repo
        val c = sessionCard(id, nowMs) ?: return null
        if (b.actualStart == null) return c
        val endAt = b.actualStart + b.minutes * 60_000L
        val endMin = repo.minuteOf(endAt)
        // v13 Live Update: the session, the break after it and the next session as coloured segments (points = the break)
        val nb = nextOf(b)
        val startAt = endAt - b.minutes * 60_000L
        val live = LiveSpec.plan(b.minutes, ir.konkur.planner.ui.theme.subjectArgb(b.subjectId), ((nowMs - startAt) / 60_000L).toInt(), endAt, nowMs,
            breakMin = if (nb != null) (nb.start - endMin).coerceAtLeast(0).coerceAtMost(60) else 0, nextMin = nb?.minutes,
            nextColor = nb?.let { ir.konkur.planner.ui.theme.subjectArgb(it.subjectId) })
        return c.copy(progress = ClockProgress.block(repo, b, nowMs).frac, live = live.copy(shortText = ""), nextSubject = nb?.subjectId)  // chip = the live countdown
    }

    /** v13 «جزیره‌ی پویا»: the island's view of block [id] — the same line as the notification body */
    suspend fun islandSession(id: Long, nowMs: Long = System.currentTimeMillis()): ir.konkur.planner.island.Island.Session? {
        val (b, title, _) = info(id) ?: return null
        val repo = KonkurApp.repo
        val startAt = b.actualStart ?: repo.millis(b.epochDay, b.start)
        val endAt = startAt + b.minutes * 60_000L
        val phrase = NotifStd.shortName(phraseOf(b, title))   // v15.1 (H widened): no «کار سبک» kind words on the island either
        val body = SessionText.body(phrase, "${Fa.clockIso(repo.minuteOf(startAt))} تا ${Fa.clockIso(repo.minuteOf(endAt))}")
        val (head, rest) = SessionText.split(phrase)
        return ir.konkur.planner.island.Island.Session(id, ir.konkur.planner.island.Island.shortSubject(head), body, rest,
            ir.konkur.planner.ui.theme.subjectArgb(b.subjectId), startAt, endAt)
    }

    /** v7: neutral — no praise; MyAppCfu: the session's outcome buttons and the next session with its start time */
    suspend fun endCard(id: Long): NotifCard? = sessionCard(id, System.currentTimeMillis(), SessionCard.State.ENDED)

    /** the pre-reminder: the countdown runs to its start */
    suspend fun beforeCard(id: Long): NotifCard? = sessionCard(id, System.currentTimeMillis(), SessionCard.State.BEFORE)

    /** v9 row 43: «خواندم» came much sooner than the block's time allows → not counted; ask for the real minutes */
    suspend fun suspect(ctx: Context, id: Long, v: ir.konkur.planner.data.ReportGate.Verdict) {
        val b = KonkurApp.repo.db.blocks().byId(id) ?: return
        val m = ir.konkur.planner.data.SuspectStore.get(ctx, id)
        // MyAppCfu 2026-12-22: which session (its name), why it was not counted, and the two ways out
        val why = m?.let { ir.konkur.planner.data.SuspectStore.why(it) } ?: "هنوز ${Fa.duration(v.elapsedMin.coerceAtLeast(0))} از شروع گذشته"
        val w = whatOf(b)
        val card = NotifCard(NotifCard.Kind.BREAK, w, why, subject = b.subjectId,
            actions = listOf(NotifCard.Act("ثبت دقیقه‌ی واقعی", "suspect", true), NotifCard.Act("نخوندم", "missed")),
            what = w, status = "${ir.konkur.planner.data.ReportGate.LABEL}؛ چند دقیقه خوندی؟", next = why, blockId = b.id,
            cells = NotifCard.Cells("شروع ${SessionCard.clock(KonkurApp.repo.minuteOf(b.actualStart ?: KonkurApp.repo.millis(b.epochDay, b.start)))}",
                SessionCard.minutes(b.minutes), null, null, null, "ثبت نشد"))
        Notifications.postCard(ctx, CHAIN_ID, card, Notifications.CH_INFO, "log/$id", resolver(ctx, id), force = true)
    }

    /**
     * the update after a log tap (same notification slot): v15.1 (G) — ALWAYS what comes next ([NextUp]): the break until the
     * next lesson, the next lesson and how long until it starts, or that today is over with tomorrow's first lesson; «شروع»
     * when the next session is due within a few minutes. Praise (after «خواندم») is one short line under it.
     * Was: a «review»-type INFO card (dropped when «یادآوری مرورها» notifications were switched off) that timed out after
     * 3 minutes with nothing in its place — «اعلان غیب می‌شود».
     */
    suspend fun afterLog(ctx: Context, id: Long, what: String, toneLine: String? = null) {
        val repo = KonkurApp.repo
        val b = repo.db.blocks().byId(id) ?: return
        val nextB = nextOf(b)
        // MyAppCfu 2026-12-11: what was recorded in two words, then the break as its OWN card («استراحت تا ۱۷:۰۵», the next
        // session under it with the countdown to its start, «شروع کردم» to start early) — never a cup on a study card,
        // never praise lines instead of what comes next
        val logged = when (what) {
            "done" -> "ثبت شد: کامل خوندی"
            "partial_quick" -> "ثبت شد: نصفه؛ بقیه‌اش در برنامه می‌آید"
            else -> "ثبت شد: نخوندی؛ دوباره در برنامه می‌آید"
        }
        @Suppress("UNUSED_VARIABLE") val unusedTone = toneLine
        val now = System.currentTimeMillis()
        val nextStartMs = nextB?.let { repo.millis(it.epochDay, it.start) }?.takeIf { it > now }
        val card = SessionCard.breakCard(logged, nextB?.let { whatOf(it) }, nextB?.start, nextB?.end, nextStartMs,
            nextB?.let { (it.epochDay - repo.today()).toInt() } ?: 0, nextB?.subjectId, nextB?.id, repo.nowMinute())
        val startAt = card.countdownTo
        // v13 island: a break after «خواندم» counts down; any other log ends the session's island (short ✓)
        LiveNotif.cancel(ctx)
        runCatching { ir.konkur.planner.island.IslandController.on(ctx, if (what == "done" && startAt != null) ir.konkur.planner.island.Island.Ev.Break(startAt) else ir.konkur.planner.island.Island.Ev.End(System.currentTimeMillis())) }
        // a break card stays until the next session's start alert replaces it; «today is over» goes away by itself after 2 minutes
        val resolve: (NotifCard.Act) -> android.app.PendingIntent? = if (nextB != null) resolver(ctx, nextB.id) else { _ -> null }
        Notifications.postCard(ctx, CHAIN_ID, card, Notifications.CH_ONGOING, nextB?.let { "focus/${it.id}" } ?: "home", resolve, ongoing = false,
            timeoutAfterMs = startAt?.let { it - now + 60_000L } ?: 2 * 60_000L, force = true)
    }

    /** what a session is: subject + the exact task with the lesson's real title («اقتصاد · تحلیل ۵ تست غلط درس ۱: …») */
    fun whatOf(b: BlockEntity): String {
        val repo = KonkurApp.repo
        val phrase = NotifStd.shortName(ShortText.clean(phraseOf(b, Titles.block(repo, b))))
        // MyAppCfu 2026-12-22: «اقتصاد دهم — تحلیل ۵ تست غلط درس ۱: …» — the book (with its grade) once, then the task
        val book = runCatching { NotifWork.mainPortion(repo.portions(b))?.let { NotifWork.book(it) } }.getOrNull()
            ?.takeIf { it.isNotBlank() && phrase.contains(it) }
        return SessionCard.what(book ?: b.subjectId?.let { runCatching { repo.subjectTitle(it) }.getOrNull() }, phrase)
    }

    suspend fun start(ctx: Context, id: Long, alert: Boolean = true, fullScreen: PendingIntent? = null) {
        val c = startCard(id) ?: return
        ir.konkur.planner.data.BlockClock.notePosted(ctx, id)   // v9 row 43: the block's real start candidate
        val b = KonkurApp.repo.db.blocks().byId(id) ?: return
        val a = FocusState.app(ctx)
        Notifications.postCard(ctx, CHAIN_ID, c, if (fullScreen != null) Notifications.CH_ALARM else Notifications.CH_STUDY, "focus/$id", resolver(ctx, id),
            deleteIntent = actionPi(ctx, "ack", id), fullScreen = fullScreen,
            // MyAppCfu: gone at the session's END (was: «minutes» counted from the post, so a late alert outlived its session)
            timeoutAfterMs = c.countdownTo?.let { it - System.currentTimeMillis() + 5_000L }?.takeIf { it > 0 }, force = alert)
        if (alert) Sounds.alert(ctx, "study", a)
    }

    /** ongoing: the Chronometer counts down by itself — posted only on a real change (start, extend, sub-step) */
    suspend fun running(ctx: Context, id: Long) {
        val c = runningCard(id) ?: return
        // v13.1 (the user: «یک اعلان، نه دو تا»): ONE session notification — on Android 16+ with «اعلان زنده‌ی جلسه» the same
        // notification id (the chain) is posted as the promoted Live Update; everywhere else the standard card. The island
        // never posts a notification of its own.
        val ls = ir.konkur.planner.island.IslandController.settings(ctx)
        val posts = LiveSpec.posts(true, ls.live, ls.island, ir.konkur.planner.island.IslandController.permitted(ctx), android.os.Build.VERSION.SDK_INT)
        val lp = c.live
        if (LiveSpec.Post.LIVE_UPDATE in posts && lp != null) {
            val acts = ActionOrder.addOrder(c.actions.take(3), android.content.res.Resources.getSystem().configuration.layoutDirection == android.view.View.LAYOUT_DIRECTION_RTL)
                .map { a -> ActionOrder.label(a) to resolver(ctx, id)(a) }
            val hide = if (ls.island && ir.konkur.planner.island.IslandController.permitted(ctx)) listOf("پنهان کردن جزیره" to actionPi(ctx, "island_hide", id)) else emptyList()
            // v13.1 hotfix: a Live Update that could not be posted falls back to the standard card (never no notification)
            val ok = LiveNotif.post(ctx, c, lp, (acts + hide).take(3), actionPi(ctx, "focus", id), CHAIN_ID, ir.konkur.planner.ui.theme.subjectArgb(c.subject))
            if (!ok) Notifications.postCard(ctx, CHAIN_ID, c, Notifications.CH_ONGOING, "focus/$id", resolver(ctx, id), ongoing = true)
        } else {
            Notifications.postCard(ctx, CHAIN_ID, c, Notifications.CH_ONGOING, "focus/$id", resolver(ctx, id), ongoing = true)
            LiveNotif.cancel(ctx)
        }
        runCatching { islandSession(id)?.let { ir.konkur.planner.island.IslandController.on(ctx, ir.konkur.planner.island.Island.Ev.Start(it)) } }
    }

    suspend fun end(ctx: Context, id: Long, alert: Boolean = true) {
        val c = endCard(id) ?: return
        runCatching { ir.konkur.planner.island.IslandController.on(ctx, ir.konkur.planner.island.Island.Ev.End(System.currentTimeMillis())) }
        LiveNotif.cancel(ctx)
        val a = FocusState.app(ctx)
        // the break notice disappears by itself when the break is over (the next start replaces it anyway)
        val timeout: Long? = null
        Notifications.postCard(ctx, CHAIN_ID, c, if (c.kind == NotifCard.Kind.DAY_END) Notifications.CH_END else Notifications.CH_BREAK, "log/$id",
            resolver(ctx, id), deleteIntent = actionPi(ctx, "ack", id), timeoutAfterMs = timeout, force = alert)
        if (alert) Sounds.alert(ctx, if (c.kind == NotifCard.Kind.DAY_END) "end" else "break", a)
    }

    suspend fun before(ctx: Context, id: Long) {
        val c = beforeCard(id) ?: return
        val a = FocusState.app(ctx)
        Notifications.postCard(ctx, CHAIN_ID, c, Notifications.CH_INFO, "home", resolver(ctx, id), timeoutAfterMs = c.countdownTo?.let { it - System.currentTimeMillis() + 5_000L })
        Sounds.alert(ctx, "other", a)
    }

    /** morning (today) or night (tomorrow) summary; also positive holiday heads-up. */
    suspend fun daySummary(ctx: Context, day: Long, night: Boolean) {
        val repo = KonkurApp.repo
        val a = FocusState.app(ctx)
        val bs = repo.db.blocks().range(day, day)
        val subjects = bs.mapNotNull { it.subjectId }.distinct().map { repo.subjectTitle(it) }
        val minutes = bs.sumOf { it.minutes }
        val type = DayType.of(a, day)
        val hours = Fa.digits(Math.round(minutes / 60.0).toInt().coerceAtLeast(1))
        // v15.1 (H widened): a short title and ONE line — the first lesson and its time (no counts, no hours, no subject list)
        @Suppress("UNUSED_VARIABLE") val unused = Triple(subjects, hours, minutes)
        // MyAppCfu: what / when / what to do — «امروز ۶ جلسه؛ اولی ساعت ۰۷:۰۰» + the first session in full
        val real = bs.filter { !it.optional }
        val first = real.minByOrNull { it.start }
        // MyAppCfu 2026-12-22: title = which day and how many sessions; body = the first session (what + its time) — no fact twice
        val title = when {
            bs.isEmpty() -> if (night) "برنامه‌ی فردا خالی است" else "برنامه‌ی امروز خالی است"
            night && type.free && first == null -> "فردا ${type.fa}"
            first == null -> if (night) "برنامه‌ی فردا" else "برنامه‌ی امروز"
            else -> "${if (night) "برنامه‌ی فردا" else "برنامه‌ی امروز"}: ${Fa.digits(real.size)} جلسه"
        }
        val body = first?.let { f -> "اولی ${SessionCard.range(f.start, f.end)}: ${BlockNotifs.whatOf(f)}" } ?: if (bs.isEmpty()) "برای چیدن برنامه بزن" else ""
        val buttons = mutableListOf<Notifications.Btn>()
        if (night && a.checkins) CheckIn.question(a, day)?.let { q ->
            q.options.forEach { (label, value) -> buttons += Notifications.Btn(label, if (buttons.isEmpty()) a.status("running") else 0xFF6B7280.toInt(), actionPi(ctx, "checkin:${q.key}:$value", day)) }
        }
        Notifications.post(ctx, if (night) NotifIds.NIGHT else NotifIds.MORNING, "review", Notifications.CH_INFO, title, body, "plan", buttons, icon = if (night) "tomorrow" else "plan")
        Sounds.alert(ctx, "other", a)
    }

    /** v9 checklist 12: one notification listing every block of today that ended without a report, with buttons */
    suspend fun dayEnd(ctx: Context, day: Long) {
        val repo = KonkurApp.repo
        val now = repo.minuteOf(System.currentTimeMillis())
        val rows = repo.db.blocks().range(day, day).map { b -> Unreported.Row(b.id, b.epochDay, b.start, b.end, b.status, b.actualStart != null, b.loggedAt != null, b.optional, Titles.block(repo, b)) }
        val list = Unreported.today(rows, day, now)
        // v9 row 43: the pattern of suspicious «خواندم» marks of today is listed too
        val sus = ir.konkur.planner.data.SuspectStore.summaryLine(ir.konkur.planner.data.SuspectStore.ofDay(ctx, day))
        val base = Unreported.summary(list) ?: sus?.let { it to emptyList<String>() } ?: run { Notifications.cancel(ctx, NotifIds.DAY_END); return }
        val title = base.first
        val lines = if (sus != null && sus != title) base.second + sus else base.second
        val a = FocusState.app(ctx)
        val buttons = listOf(
            Notifications.Btn("همه کامل", a.status("done"), actionPi(ctx, "dayend_done", day), icon = "done"),
            Notifications.Btn("همه نخوندم", a.status("missed"), actionPi(ctx, "dayend_missed", day), icon = "missed"),
            Notifications.Btn("تک‌تک ثبت کن", a.status("running"), Notifications.openAppIntent(ctx, "plan"), icon = "partial"))
        // v9 row 56: status glyphs on the buttons and the «گزارش ندادی» mark as the colored large icon (icon "dayend")
        Notifications.post(ctx, NotifIds.DAY_END, "review", Notifications.CH_INFO, title, lines.joinToString("\n"), "plan", buttons, icon = "dayend")
        Sounds.alert(ctx, "other", a)
    }

    suspend fun quote(ctx: Context) {
        val a = FocusState.app(ctx)
        val q = Quotes.next(ctx, a.quoteFilter, shortOnly = true, slot = "n") ?: return
        val st = Notifications.style(a, "quote")
        val hidden = st.hidden ?: emptySet()
        val showAr = a.quoteArabic && "arabic" !in hidden && !q.ar.isNullOrBlank()
        val title = if ("type" in hidden) (if (showAr) q.ar!! else q.fa) else q.typeFa
        val body = listOfNotNull(if (showAr && "type" !in hidden) q.ar else null, if (showAr && "type" in hidden) null else q.display,
            Quotes.sourceLine(q).takeIf { it.isNotBlank() && "source" !in hidden }?.let { "— $it" }).joinToString("\n")
        Notifications.post(ctx, NotifIds.QUOTE, "quote", Notifications.CH_INFO, title, body.ifBlank { q.fa }, "quotes")
    }
}

/** Day classification for smart auto-planning (holiday, Thursday/Friday, Nowruz, school day …). */
object DayType {
    class T(val fa: String, val free: Boolean, val school: Boolean)
    fun of(a: AppPrefs, day: Long): T {
        val repo = KonkurApp.repo
        val hol = repo.engine.holiday(day)
        val j = JalaliDate.ofEpochDay(day)
        val idx = Fa.WEEK.indexOf(LocalDate.ofEpochDay(day).dayOfWeek) + 1
        val schoolDay = a.soldier.enabled && idx in a.soldier.schoolDays
        val answered = a.checkinAnswers["school:$day"]
        return when {
            j.month == 1 && j.day <= 13 -> T("تعطیلات نوروز است", true, false)
            hol != null -> T("تعطیل رسمی است", true, false)
            answered == "no" -> T("مدرسه نداری", true, false)
            !schoolDay && (idx == 6 || idx == 7) -> T(if (idx == 7) "جمعه است" else "پنج‌شنبه است", true, false)
            else -> T("روز مدرسه است", false, schoolDay)
        }
    }
}

/** One-tap questions, asked only when the answer changes the plan; unanswered → defaults. */
object CheckIn {
    class Q(val key: String, val text: String, val options: List<Pair<String, String>>)
    fun question(a: AppPrefs, day: Long): Q? {
        if (!a.checkins) return null
        val type = DayType.of(a, day)
        val repo = KonkurApp.repo
        // a school day squeezed between closures (bridge day) or in the نهایی exam season: classes are often off
        val j = JalaliDate.ofEpochDay(day)
        val bridge = type.school && (repo.engine.holiday(day - 1) != null || repo.engine.holiday(day + 1) != null)
        val examSeason = type.school && j.month == 3
        if ((bridge || examSeason) && a.checkinAnswers["school:$day"] == null)
            return Q("school", if (day == repo.today() + 1) "فردا مدرسه می‌روی؟" else "امروز مدرسه می‌روی؟", listOf("بله" to "yes", "نه، خانه‌ام" to "no"))
        return null
    }
    fun hoursQuestion(a: AppPrefs, day: Long): Q? {
        if (!a.checkins || a.checkinAnswers["hours:$day"] != null) return null
        val type = DayType.of(a, day)
        if (!type.free) return null
        return Q("hours", "امروز چند ساعت وقت داری؟", listOf("۳ ساعت" to "180", "۶ ساعت" to "360", "۹ ساعت" to "540", "مثل برنامه" to "0"))
    }
}

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val type = intent.getIntExtra("type", -1)
        val blockId = intent.getLongExtra("block", -1)
        val pr = goAsync()
        // v9 (audit 4): exception handler + the chain is re-armed in finally, whatever the body did
        ReceiverSafety.launch({
                val a = FocusState.app(ctx)
                val notify = a.notificationsEnabled
                when (type) {
                    AlarmScheduler.T_START -> {
                        val b = KonkurApp.repo.db.blocks().byId(blockId)
                        // v12 timing fix: a STALE alarm of a block that was moved LATER (re-plan without a re-arm) fired at the
                        // old time with the new clock range; it is dropped now — the re-arm in `after` sets the real one
                        val early = b != null && b.actualStart == null && System.currentTimeMillis() < KonkurApp.repo.millis(b.epochDay, b.start) - 60_000L
                        // MyAppCfu: a start alert that comes when the session is (almost) over is not shown — its end card follows
                        val over = b != null && b.actualStart == null && !SessionCard.startAlertUseful(System.currentTimeMillis(),
                            KonkurApp.repo.millis(b.epochDay, b.start) + b.minutes * 60_000L)
                        if (b != null) SnoozeStore.clear(ctx, blockId)
                        // v9: a snoozed / late START of a block already logged or deleted never fires
                        if (!early && !over && notify && b != null && AlertGuard.shouldAlert(b.status, b.loggedAt != null) && b.actualStart == null) {
                            if (a.alarmMode == "strong") {
                                val full = AlarmActivity.pendingIntent(ctx, blockId, "الان شروع درس", "", System.currentTimeMillis() + (b?.minutes ?: 60) * 60_000L)
                                BlockNotifs.start(ctx, blockId, fullScreen = if (Notifications.canUseFullScreen(ctx)) full else null)
                            } else BlockNotifs.start(ctx, blockId)
                            if (a.insistent) AlarmScheduler.scheduleRepeat(ctx, blockId, AlarmScheduler.T_START, 1, a.insistSeconds)
                        }
                        // v7: focus after the start alert — its foreground service reuses the alert, no second post
                        if (!early && b != null && FocusState.bool(ctx, "enabled")) FocusController.start(ctx, blockId, System.currentTimeMillis() + b.minutes * 60_000L)
                    }
                    AlarmScheduler.T_BEFORE -> if (notify) BlockNotifs.before(ctx, blockId)
                    AlarmScheduler.T_END -> {
                        val b = KonkurApp.repo.db.blocks().byId(blockId)
                        // v12 timing fix: the END fires at the REAL end (actual start + minutes, extensions included); a stale
                        // alarm from before a late start / «۵ دقیقه بیشتر» / re-plan is dropped and re-armed in `after`
                        val realEnd = b?.let { (it.actualStart ?: KonkurApp.repo.millis(it.epochDay, it.start)) + it.minutes * 60_000L }
                        val early = realEnd != null && System.currentTimeMillis() < realEnd - 60_000L
                        if (!early && FocusState.activeBlock(ctx) == blockId) FocusController.stop(ctx)
                        if (!early && notify && a.notifyBreaks && b != null && AlertGuard.shouldAlert(b.status, b.loggedAt != null)) {
                            BlockNotifs.end(ctx, blockId)
                            // v9 checklist 12: the «خوندی؟» report reminder of every lesson block is reminded once more
                            // after 10 minutes (insistent mode keeps its own repeats)
                            // MyAppCfu: no second alert of the same end card unless «اصرار» is on (the card stays until a tap anyway)
                            if (a.insistent) AlarmScheduler.scheduleRepeat(ctx, blockId, AlarmScheduler.T_END, 1, a.insistSeconds)
                        }
                    }
                    AlarmScheduler.T_REPEAT -> {
                        val kind = intent.getIntExtra("kind", AlarmScheduler.T_START)
                        val count = intent.getIntExtra("count", 1)
                        val b = KonkurApp.repo.db.blocks().byId(blockId)
                        val stillOpen = b != null && AlertGuard.shouldAlert(b.status, b.loggedAt != null) && (kind == AlarmScheduler.T_END || b.actualStart == null)
                        if (stillOpen && !Ack.isAcked(ctx, blockId, kind) && (!a.insistent || count <= a.insistMax)) {
                            if (kind == AlarmScheduler.T_START) BlockNotifs.start(ctx, blockId) else BlockNotifs.end(ctx, blockId)
                            AlertGuard.nextRepeat(a.insistent, count, a.insistMax)?.takeIf { a.insistent }?.let { AlarmScheduler.scheduleRepeat(ctx, blockId, kind, it, a.insistSeconds) }
                        }
                    }
                    AlarmScheduler.T_DAYEND -> BlockNotifs.dayEnd(ctx, blockId)
                    AlarmScheduler.T_MORNING -> BlockNotifs.daySummary(ctx, blockId, night = false)
                    // v14: ONE evening notification (today's summary + tomorrow's first real lesson + «دیدن برنامه فردا»), posted only when new
                    AlarmScheduler.T_NIGHT -> { Evening.post(ctx, blockId); Reports.night(ctx, blockId, daily = false) }
                    AlarmScheduler.T_QUOTE -> BlockNotifs.quote(ctx)
                    AlarmScheduler.T_ONGOING, AlarmScheduler.T_BOUNDARY -> {}
                    AlarmScheduler.T_MIDNIGHT -> runCatching { KonkurApp.repo.replan() }
                }
        }, { AlarmScheduler.rescheduleAll(ctx) }, { pr.finish() })
    }
}

/**
 * MyAppCfu: «۱۰ دقیقه بعد» on a session that is due — its card goes away and comes back [SessionCard.SNOOZE_MIN] minutes later
 * (an exact alarm). The ongoing card does not bring it back meanwhile (it did: the re-arm after the tap re-posted it at once).
 */
object SnoozeStore {
    private fun sp(ctx: Context) = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp("snooze"), Context.MODE_PRIVATE)
    fun set(ctx: Context, blockId: Long, untilMs: Long) { sp(ctx).edit().putLong("b$blockId", untilMs).apply() }
    fun clear(ctx: Context, blockId: Long) { sp(ctx).edit().remove("b$blockId").apply() }
    fun snoozed(ctx: Context, blockId: Long, nowMs: Long = System.currentTimeMillis()): Boolean = sp(ctx).getLong("b$blockId", 0L) > nowMs
}

/** Remembers acknowledged alerts (insistent mode stops). */
object Ack {
    private fun sp(ctx: Context) = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp("acks"), Context.MODE_PRIVATE)
    /** v9 (audit «isAcked ignores kind»): acknowledged per kind; [kind] ALL = every alert of the block (a log tap) */
    fun ack(ctx: Context, blockId: Long, kind: Int = AckKeys.ALL) {
        sp(ctx).edit().putLong(AckKeys.key(blockId, kind), System.currentTimeMillis()).apply()
        if (kind == AckKeys.ALL || kind == AlarmScheduler.T_START) AlarmScheduler.cancelSnooze(ctx, blockId)
        AlarmScheduler.cancelRepeat(ctx, blockId)
    }
    fun isAcked(ctx: Context, blockId: Long, kind: Int): Boolean = AckKeys.isAcked({ sp(ctx).getLong(it, 0L) }, blockId, kind, System.currentTimeMillis())
}

/** Notification / widget actions: start, stop, snooze, quick logs, check-ins. */
/** night: daily report, Friday weekly report, and the top «عقب‌افتادگی» alert — each switchable */
object Reports {
    suspend fun night(ctx: Context, day: Long, daily: Boolean = true) {
        val a = FocusState.app(ctx)
        val repo = KonkurApp.repo
        val d = repo.days(day, day).firstOrNull()
        if (daily && a.dailyReport && d != null && d.planned > 0)
        {
            // v13: the body says how the day went (completed vs planned), with no praise unless every session is done
            val bs = repo.db.blocks().range(day, day)
            val c = ir.konkur.planner.data.DaySummary.counts(bs.map { x -> ir.konkur.planner.data.DaySummary.Session(x.start, x.end, x.status, x.actualStart != null, x.minutes, x.donePct, x.optional) }, 24 * 60)
            val st = ir.konkur.planner.data.DaySummary.state(c)
            val t1 = FirstReal.day(day + 1)
            val tx = ir.konkur.planner.data.DaySummary.text(st, c, t1?.let { Fa.clock(it.start) }, t1?.let { Titles.block(repo, it) })
            // v15.1 (H widened): no stats in the notification — the report itself is one tap away; the one line = tomorrow's start
            @Suppress("UNUSED_VARIABLE") val unusedTx = tx
            // MyAppCfu 2026-12-11 (the user: «اعلان‌های مبهم و بی‌فایده»): «گزارش امروز آماده است · برای دیدن بزن» asked nothing and
            // said nothing — not posted any more; the evening card ([Evening]) already carries today's result and tomorrow's start
            @Suppress("UNUSED_VARIABLE") val unusedT1 = t1
        }
        // the weekly «گزارش هفته آماده است · برای دیدن بزن» likewise (the report is in the app; no notification without a purpose)
        if (a.backlogNotify) runCatching { Backlog.check(repo) }.getOrNull()?.maxByOrNull { it.level }?.takeIf { it.level >= 2 }?.let { al ->
            Notifications.post(ctx, NotifIds.BACKLOG, "backlog", Notifications.CH_INFO, al.title, al.text, al.action ?: "report_week", icon = "backlog")
        }
    }
}

/** ongoing «برنامه متوقف است» notification with a «ادامه» button and a countdown */
object PauseNotif {
    /** v7: the pause notice is part of the study chain (same id) — it replaces the block notification */
    const val ID = BlockNotifs.CHAIN_ID
    fun show(ctx: Context, lines: List<String>) {
        val st = PlanPause.state(ctx) ?: return
        runCatching { ir.konkur.planner.island.IslandController.on(ctx, ir.konkur.planner.island.Island.Ev.Pause(System.currentTimeMillis())) }
        LiveNotif.cancel(ctx)
        Notifications.post(ctx, ID, "pause", Notifications.CH_ONGOING, lines.firstOrNull() ?: "برنامه متوقف است",
            lines.drop(1).joinToString(" · "), "home",
            listOf(Notifications.Btn("ادامه", 0xFF2BB673.toInt(), BlockNotifs.actionPi(ctx, "resume", 0))),
            chrono = Notifications.Chrono(st.untilMs, true), ongoing = true)
    }
}

class ActionReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val what = intent.getStringExtra("what") ?: return
        val blockId = intent.getLongExtra("block", -1)
        if (what == "pause_custom") {
            ctx.startActivity(ir.konkur.planner.PlannerEntry.intent(ctx).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK; putExtra("route", "pause") })
            return
        }
        if (what == "partial" || what == "focus") {
            Notifications.cancel(ctx, BlockNotifs.CHAIN_ID)
            ctx.startActivity(ir.konkur.planner.PlannerEntry.intent(ctx).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK; putExtra("route", if (what == "partial") "log/$blockId" else "focus/$blockId")
            })
            return
        }
        val pr = goAsync()
        ReceiverSafety.launch({ handle(ctx, what, blockId) }, { if (what != "ack") AlarmScheduler.rescheduleAll(ctx) }, { pr.finish() })
    }

    companion object {
        suspend fun handle(ctx: Context, what: String, blockId: Long) {
            val repo = KonkurApp.repo
            if (what == "dayend_done" || what == "dayend_missed") {
                Notifications.cancel(ctx, NotifIds.DAY_END)
                val now = repo.minuteOf(System.currentTimeMillis())
                val rows = repo.db.blocks().range(blockId, blockId)
                val open = Unreported.today(rows.map { b -> Unreported.Row(b.id, b.epochDay, b.start, b.end, b.status, b.actualStart != null, b.loggedAt != null, b.optional, b.title) }, blockId, now)
                for (r in open) {
                    Ack.ack(ctx, r.id)
                    if (what == "dayend_done") repo.logChecked(r.id, LogInput(ReadStatus.FULL, test = TestStatus.DONE, mode = "quick"), "dayend")
                    else repo.log(r.id, LogInput(ReadStatus.NONE, test = TestStatus.NOT, mode = "quick"))
                }
                if (repo.prefs.appNow().autoRebalance) repo.replanInBackground(false)
                return
            }
            if (what.startsWith("checkin:")) {
                val (_, key, value) = what.split(':').let { Triple(it[0], it.getOrElse(1) { "" }, it.getOrElse(2) { "" }) }
                CheckInActions.answer(ctx, key, blockId, value)
                Notifications.cancel(ctx, NotifIds.NIGHT); Notifications.cancel(ctx, NotifIds.MORNING)
                return
            }
            // v7 tap-safety: the visible result first (optimistic), the slow work (re-plan, events) afterwards in the background
            // v9: «start» / «snooze» silence only the START alert; a log tap (done / partial / missed) every alert
            val kindAck = when (what) { "start", "snooze", "ext5", "ext10", "ext15", "ext30", "notyet" -> AlarmScheduler.T_START; "ack" -> AckKeys.ALL; else -> AckKeys.ALL }
            if (what != "start" && what != "snooze") Ack.ack(ctx, blockId, kindAck)
            var bgReplan = false
            when (what) {
                "ack" -> return
                // v13.1: «پنهان کردن جزیره» in the session notification — hidden until this session ends (it comes back next session)
                "island_hide" -> { ir.konkur.planner.island.IslandController.on(ctx, ir.konkur.planner.island.Island.Ev.Hide); return }
                "start" -> {
                    SnoozeStore.clear(ctx, blockId)
                    Ack.ack(ctx, blockId, AlarmScheduler.T_START)
                    repo.startBlock(blockId)
                    BlockNotifs.running(ctx, blockId)
                    val b = repo.db.blocks().byId(blockId)
                    if (b != null && FocusState.bool(ctx, "enabled")) FocusController.start(ctx, blockId, System.currentTimeMillis() + b.minutes * 60_000L)
                    bgReplan = true
                }
                "stop" -> {
                    repo.stopBlock(blockId)
                    if (FocusState.activeBlock(ctx) == blockId) FocusController.stop(ctx)
                    BlockNotifs.end(ctx, blockId, alert = false)
                }
                "snooze" -> {
                    // MyAppCfu: «۱۰ دقیقه بعد» — the card goes and comes back exactly 10 minutes later (never at once via the ongoing card)
                    val until = System.currentTimeMillis() + SessionCard.SNOOZE_MIN * 60_000L
                    SnoozeStore.set(ctx, blockId, until)
                    Notifications.cancel(ctx, BlockNotifs.CHAIN_ID); AlarmScheduler.snooze(ctx, blockId, SessionCard.SNOOZE_MIN); return
                }
                "pause15", "pause30", "pause60", "pause120" -> {
                    val lines = PlanPause.pause(ctx, what.removePrefix("pause").toInt())
                    PauseNotif.show(ctx, lines)
                }
                "resume" -> {
                    val lines = PlanPause.resume(ctx)
                    Notifications.cancel(ctx, PauseNotif.ID)
                    // MyAppCfu 2026-12-22: no «برنامه ادامه دارد» confirmation card (the tap was the user's own) — the session card
                    // of now / next comes back in its place
                    @Suppress("UNUSED_VARIABLE") val unusedLines = lines
                    runCatching { Ongoing.update(ctx, force = true) }
                }
                "notyet" -> {
                    // «هنوز تموم نکردم» without a number: default +15
                    repo.extendBlock(blockId, 15)
                    BlockNotifs.running(ctx, blockId)
                }
                "ext5", "ext10", "ext15", "ext30" -> {
                    repo.extendBlock(blockId, what.removePrefix("ext").toInt())
                    if (repo.db.blocks().byId(blockId)?.actualStart == null) repo.startBlock(blockId)
                    BlockNotifs.running(ctx, blockId)
                }
                // v9 row 43: through the anti-cheat gate; a too-early «خواندم» is not counted and asks for the real minutes
                "done" -> {
                    val v = repo.logChecked(blockId, LogInput(ReadStatus.FULL, test = TestStatus.DONE, mode = "quick"), "notif")
                    if (v != null) BlockNotifs.suspect(ctx, blockId, v) else { BlockNotifs.afterLog(ctx, blockId, "done"); ToneCenter.onDone(ctx) }
                }
                "partial_quick" -> {
                    val v = repo.logChecked(blockId, LogInput(ReadStatus.PARTIAL, readPct = 50, test = null, mode = "quick"), "notif")
                    if (v != null) BlockNotifs.suspect(ctx, blockId, v) else BlockNotifs.afterLog(ctx, blockId, "partial_quick")
                    bgReplan = v == null
                }
                // v9 row 45: «از الان شروع کردم» — today from this minute until bedtime, first block starts now
                "fromnow" -> {
                    repo.replanFrom()
                    AlarmScheduler.rescheduleAll(ctx); ir.konkur.planner.widget.W4.updateAll(ctx)
                    Ongoing.update(ctx, force = true)
                }
                "missed" -> {
                    BlockNotifs.afterLog(ctx, blockId, "missed", ToneCenter.onMissed(ctx, blockId))
                    repo.log(blockId, LogInput(ReadStatus.NONE, test = TestStatus.NOT, mode = "quick"))
                    bgReplan = true
                }
            }
            repo.event(Ev.NOTIF_ACTION, blockId.takeIf { it >= 0 }, extra = what)
            if (bgReplan && repo.prefs.appNow().autoRebalance) repo.replanInBackground(false)
            else { AlarmScheduler.rescheduleAll(ctx); ir.konkur.planner.widget.W4.updateAll(ctx) }
        }
    }
}

/** Applies a check-in answer to the plan (one tap; unanswered days keep the defaults). */
object CheckInActions {
    suspend fun answer(ctx: Context, key: String, day: Long, value: String) {
        val repo = KonkurApp.repo
        repo.prefs.updateApp { it.copy(checkinAnswers = (it.checkinAnswers + ("$key:$day" to value)).entries
            .sortedByDescending { e -> e.key.substringAfter(':').toLongOrNull() ?: 0 }.take(60).associate { e -> e.key to e.value }) }
        val a = repo.prefs.appNow()
        when (key) {
            "school" -> if (value == "no") {
                val home = Soldier.day(a.soldier, 7)
                repo.setDayPlan(day, home.windows, a.soldier.homeDayStudy)
            } else repo.clearDayPlan(day)
            "hours" -> value.toIntOrNull()?.let { m -> if (m <= 0) repo.clearDayPlan(day) else repo.setDayPlan(day, null, m) }
        }
        AlarmScheduler.rescheduleAll(ctx)
        Widgets.updateAll(ctx)
    }
}

class BootReceiver : BroadcastReceiver() {
    companion object {
        /** v9: the only actions this (non-exported) receiver acts on */
        val ACTIONS = setOf(Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_LOCKED_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED, Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED, Intent.ACTION_DATE_CHANGED, Intent.ACTION_LOCALE_CHANGED, "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED")
    }
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action !in ACTIONS) return
        // integration (MyAppCfu): nothing to re-arm until the planner was activated (host onboarding finished or the
        // planner opened once). I2: a planner that already has data but was never marked active (an update from an older
        // version, a restore) is activated here, so a reboot re-arms its alarms without opening the planner tab.
        val ns = ir.konkur.planner.PlannerNs
        when (ns.bootAction(ns.supported, ns.isActivated(ctx), ns.hasPlannerData(ctx))) {
            ir.konkur.planner.PlannerNs.BootAction.SKIP -> return
            ir.konkur.planner.PlannerNs.BootAction.ACTIVATE_THEN_REARM -> runCatching { ns.activate(ctx.applicationContext) }
            ir.konkur.planner.PlannerNs.BootAction.REARM -> Unit
        }
        val pr = goAsync()
        ReceiverSafety.launch({
                if (FocusState.isActive(ctx)) FocusController.start(ctx, FocusState.activeBlock(ctx), FocusState.focusUntil(ctx))
                // v9 (audit «DnD not restored after reboot»): focus ended while the phone was off → the saved DnD state comes back
                else runCatching { ir.konkur.planner.focus.FocusController.restoreDndIfEnded(ctx) }
                if (intent.action == Intent.ACTION_DATE_CHANGED || intent.action == Intent.ACTION_TIME_CHANGED || intent.action == Intent.ACTION_TIMEZONE_CHANGED)
                    runCatching { KonkurApp.repo.replan() }
                // v13.1: boot / update / any time change → the plan is rebuilt when missing / stale / empty
                else runCatching { KonkurApp.repo.ensurePlan() }
        }, {
                AlarmScheduler.rescheduleAll(ctx)
                runCatching { Widgets.scheduleClockTick(ctx) }
                // v15.2: boot / app update / time, time-zone or language change → every widget is re-drawn with the new day,
                // clock and words (UiMode.check only re-draws when the day/night mode changed)
                runCatching { ir.konkur.planner.widget.W4.updateAll(ctx) }
                runCatching { UiMode.check(ctx, force = true) }
        }, { pr.finish() })
    }
}

/** Twice a day: keeps alarms alive, auto-rebalances missed work, phone-usage cache, local backup. */
class DailyWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val repo = KonkurApp.repo
        if (!repo.prefs.profileNow().onboardingDone) return Result.success()
        val today = repo.today()
        val stale = repo.db.blocks().range(today - 3, today - 1).any { it.status == BlockStatus.PENDING }
        if (stale && repo.prefs.appNow().autoRebalance) runCatching { repo.replan() }
        runCatching { repo.syncUsage() }
        runCatching { repo.autoBackup() }
        AlarmScheduler.rescheduleAll(applicationContext)
        UiMode.check(applicationContext)
        return Result.success()
    }
}

/**
 * v7 day/night: widgets and the custom notification views drew fixed colour ints and bitmap text for the mode that was
 * active when they were last rendered, and nothing re-rendered them when the phone switched mode while the app was not
 * running — the root cause of «colours wrong until the app is opened». Now the last rendered mode is remembered and
 * compared on every Application configuration change, at every block boundary / clock tick, from the 15-minute
 * worker and at boot; any difference re-renders all widgets and re-posts the ongoing notification.
 */
object UiMode {
    private const val SP = "uimode"
    fun current(ctx: Context): Int = ctx.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK
    fun check(ctx: Context, force: Boolean = false): Boolean {
        val sp = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp(SP), Context.MODE_PRIVATE)
        val cur = current(ctx)
        val last = sp.getInt("last", -1)
        if (!force && last == cur) return false
        sp.edit().putInt("last", cur).apply()
        runCatching { Widgets.updateAll(ctx) }
        Widgets.scope.launch { runCatching { Ongoing.update(ctx) } }
        return true
    }
}

/** v7: 15-minute safety net — re-arms alarms if the chain was lost (force-stop / One UI sleeping apps) and checks the mode */
class SafetyWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        if (!KonkurApp.repo.prefs.profileNow().onboardingDone) return Result.success()
        val sp = applicationContext.getSharedPreferences(ir.konkur.planner.PlannerNs.sp("alarms"), Context.MODE_PRIVATE)
        val day = KonkurApp.repo.today()
        if (sp.getLong("plannedDay", -1) != day) { runCatching { KonkurApp.repo.replan() }; sp.edit().putLong("plannedDay", day).apply() }
        else runCatching { KonkurApp.repo.ensurePlan() }
        // integration (MyAppCfu): pull the host app's lesson completions (bridge b)
        runCatching { ir.konkur.planner.bridge.PlannerSync.syncSuspend(applicationContext) }
        AlarmScheduler.rescheduleAll(applicationContext)
        UiMode.check(applicationContext)
        return Result.success()
    }
}

/** v13.1: the first real session of a day ([FirstRealRule]) read from the database */
object FirstReal {
    fun micro(b: BlockEntity): Boolean = runCatching {
        val ps = KonkurApp.repo.portions(b)
        ps.isNotEmpty() && ps.all { it.kind == ir.konkur.engine.TaskKind.MICRO }
    }.getOrDefault(false)
    suspend fun day(day: Long): BlockEntity? = FirstRealRule.of(KonkurApp.repo.db.blocks().range(day, day), { it.start }) {
        it.status == BlockStatus.PENDING && !it.optional && !micro(it)
    }
}
