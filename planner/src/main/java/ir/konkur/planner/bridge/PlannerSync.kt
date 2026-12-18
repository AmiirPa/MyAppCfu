package ir.konkur.planner.bridge

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import ir.konkur.engine.Portion
import ir.konkur.engine.TaskKind
import ir.konkur.planner.KonkurApp
import ir.konkur.planner.PlannerNs
import ir.konkur.planner.data.BlockStatus
import ir.konkur.planner.data.LogInput
import ir.konkur.planner.data.ReadStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/**
 * integration (MyAppCfu): the planner side of the host ↔ planner bridge.
 *
 * - (a) [linkFor] / [openLesson]: a planner task whose portion is a textbook lesson links to the host lesson that teaches it.
 * - (b) [syncNow]: host lessons the student completed close the matching pending planner reading blocks (today and the
 *   past two weeks), then widgets and alarms are refreshed. The host calls [onHostProgressChanged]; the planner also
 *   pulls on its own start, on opening the planner and from its 15-minute / 12-hour workers.
 * - (c) [hostReviewsFor]: the host's ReviewScheduler queue for a day, de-duplicated (see [PlannerLinkRules.reviewsForDay]).
 *
 * - (d) two-way progress (merge «چفت و سینک»): a lesson the host marks complete also becomes the planner's progress
 *   (first reading «rd:book:n:1» done, so re-plans stop scheduling it and the planner's review chain starts from it), and a
 *   planner log of a reading / test is written back to the host through [PlannerHost.onPlannerLessonStudied] /
 *   [PlannerHost.onPlannerTestResult] ([onPlannerLogged]). Neither side ever lowers the other's progress, with one
 *   exception the student asks for: unticking «تمام شد» on a lesson in the host takes back exactly what this sync added for
 *   it (the raised first reading, the sessions it closed) and nothing the student logged here ([HostUndo]).
 * - (e) [hostReviewsFor] also lists the host's weak lessons (its quizzes / diagnostic) as «تقویت» rows in the planner's Today.
 * - (f) the host's weak lessons also reach the engine ([weakKeys] → EngineBridge.input → UserProfile.hostWeakLessons): their
 *   subject gets a bigger share of the plan, inside the student's own daily time.
 * - (g) reviews count once: a planner review logged here moves the host's review box of that lesson
 *   ([PlannerHost.onPlannerReviewDone], once a day, only when due), and a lesson reviewed in the host today closes today's
 *   review-only planner blocks of it ([PlannerHost.reviewedToday], which leaves out the boxes the planner itself moved).
 *
 * Without a host (tests, another app) every call is a no-op.
 */
object PlannerSync {
    const val META_HOST = "ir.konkur.planner.HOST"
    const val LOG_MODE = "host_sync"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val mutex = Mutex()
    @Volatile private var override: PlannerHost? = null
    @Volatile private var resolved: PlannerHost? = null
    @Volatile private var resolvedOnce = false
    private val linkCache = ConcurrentHashMap<String, Any>()
    /**
     * a lesson that was not found, and when: a miss is retried after [MISS_TTL_MS] (and right away after the host's catalog
     * or progress changed), never kept for the whole process — a lookup made before the host's catalog or optional library
     * had loaded used to stay unlinked until the app was killed.
     */
    private class Miss(val atMs: Long)
    private const val MISS_TTL_MS = 60_000L

    /**
     * bumps whenever a sync changed planner data (a lesson finished in the host's «دروس», an untick, a review done there):
     * the planner screens re-read progress at once instead of only on the next app start / resume
     */
    private val _changes = kotlinx.coroutines.flow.MutableStateFlow(0L)
    val changes: kotlinx.coroutines.flow.StateFlow<Long> = _changes
    private fun changed() { _changes.value = _changes.value + 1 }

    private val nameCache = ConcurrentHashMap<String, String>()

    /**
     * the host's name of planner subject [plannerSubjectId] («literature» → «علوم و فنون ادبی», «arabic» → «عربی») so both
     * tabs read the same names; null without a host. عروض keeps its own name (the host folds it into علوم و فنون ادبی).
     */
    fun hostSubjectName(ctx: Context, plannerSubjectId: String?): String? {
        val id = plannerSubjectId ?: return null
        if (id == "aruz") return null
        nameCache[id]?.let { return it.ifEmpty { null } }
        val hostId = PlannerLinkRules.hostSubjectOfPlannerSubject(id)
        if (hostId == null) { nameCache[id] = ""; return null }   // no host subject for it: that never changes
        val n = runCatching { host(ctx)?.subjectName(ctx.applicationContext, hostId) }.getOrNull()?.trim()?.takeIf { it.isNotEmpty() }
        // a failed lookup (host not ready yet) is not remembered; it is asked again next time
        if (n != null) nameCache[id] = n
        return n
    }

    /** the host app's appearance (dark mode, font) or null without a host / when it cannot be read; cheap (prefs read) */
    fun hostAppearance(ctx: Context): HostAppearance? =
        runCatching { host(ctx)?.appearance(ctx.applicationContext) }.getOrNull()

    /**
     * one look and one set of conventions (integration, «یکی باشند»): applies the host's week start, digit style and subject
     * colours to the planner's process-wide state, so the in-app screens, widgets and notification cards follow the host's
     * settings. Cheap (prefs reads + a static catalog), safe to call often; never throws. Returns the appearance read.
     */
    fun applyHostLook(ctx: Context): HostAppearance? = runCatching {
        val h = host(ctx) ?: return@runCatching null
        val app = ctx.applicationContext
        val look = runCatching { h.appearance(app) }.getOrNull()
        HostLook.apply(look)
        if (ir.konkur.planner.ui.theme.SubjectColors.host.isEmpty()) {
            val colors = HostLook.subjectColors(ir.konkur.planner.ui.theme.SubjectColorMap.keys + "aruz") { hid -> h.subjectColor(app, hid) }
            if (colors.isNotEmpty()) ir.konkur.planner.ui.theme.SubjectColors.host = colors
        }
        look
    }.getOrNull()

    /**
     * the host app's Persian font as a planner font id («system», «vazirmatn», «estedad», «shabnam», or «file:/…» for «نون» / an
     * imported font); null without a host or when it cannot be read
     */
    fun hostFontId(ctx: Context): String? = hostAppearance(ctx)?.font?.takeIf { it.isNotBlank() }

    /** true inside the host app (a [PlannerHost] is installed) */
    fun hosted(ctx: Context): Boolean = runCatching { host(ctx) != null }.getOrDefault(false)

    /**
     * the Typeface every non-Compose planner surface (focus overlays, island preview, widgets) draws text with: the host
     * app's Persian font (v58.3: the phone font when the app uses it), else the planner's own app font
     */
    fun appTypeface(ctx: Context, weight: Int): android.graphics.Typeface =
        hostFontId(ctx)?.let { id -> runCatching { ir.konkur.planner.art.Fonts.get(ctx, id, weight) }.getOrNull() }
            ?: ir.konkur.planner.art.Fonts.app(ctx, weight)

    /** tests / hosts that prefer code over manifest meta-data */
    fun install(host: PlannerHost?) { override = host; linkCache.clear(); nameCache.clear() }

    fun host(ctx: Context): PlannerHost? {
        installLessonNames(ctx)
        override?.let { return it }
        if (!resolvedOnce) synchronized(this) {
            if (!resolvedOnce) {
                resolved = runCatching {
                    val ai = ctx.packageManager.getApplicationInfo(ctx.packageName, PackageManager.GET_META_DATA)
                    val cls = ai.metaData?.getString(META_HOST) ?: return@runCatching null
                    Class.forName(cls).getDeclaredConstructor().newInstance() as? PlannerHost
                }.getOrNull()
                resolvedOnce = true
            }
        }
        return resolved
    }

    /** the host calls this when lesson progress may have changed (e.g. its MainActivity.onStop); cheap, asynchronous */
    fun onHostProgressChanged(ctx: Context) {
        if (!PlannerNs.isActivated(ctx)) return
        val app = ctx.applicationContext
        KonkurApp.attach(app)
        // the host's catalog / progress may have changed: lessons that were not found are looked up again
        linkCache.values.removeAll { it is Miss }
        requestSync(app)
    }

    // speed: calls that come together (tab shown + resume + the host's onStop) run ONE sync; a call made while a sync runs
    // makes exactly one more run afterwards, so no change is missed
    private val syncLock = Any()
    private var syncPending = false
    private var syncRunning = false

    private fun requestSync(app: Context) {
        synchronized(syncLock) {
            syncPending = true
            if (syncRunning) return
            syncRunning = true
        }
        scope.launch {
            kotlinx.coroutines.delay(SYNC_COALESCE_MS)
            while (true) {
                synchronized(syncLock) {
                    if (!syncPending) { syncRunning = false; return@launch }
                    syncPending = false
                }
                runCatching { syncSuspend(app) }
            }
        }
    }

    private const val SYNC_COALESCE_MS = 300L

    @Volatile private var lastHeal = 0L

    /**
     * Planner repair (the user 2026-12-10: «برنامه نمی‌سازد، اعلان نمی‌دهد»): every time the app or the planner tab comes to the
     * front, the plan is rebuilt when missing / stale / empty and every alarm of today and tomorrow is armed again (before,
     * this ran only once per process start, so a process kept alive for days or One UI's dropped alarms were never repaired).
     * At most once a minute; cheap when the plan is fresh (ensurePlan returns at once).
     */
    fun onAppOpened(ctx: Context) {
        if (Build.VERSION.SDK_INT < 26 || !PlannerNs.isActivated(ctx)) return
        val now = System.currentTimeMillis()
        if (now - lastHeal < 60_000L) return
        lastHeal = now
        val app = ctx.applicationContext
        val coldStart = !KonkurApp.isStarted()
        KonkurApp.start(app)
        scope.launch {
            // perf: on a cold start the warm-up thread already runs ensurePlan + rescheduleAll; the repair waits until the
            // first screens are drawn instead of competing with them for the CPU (it then usually finds nothing to do).
            if (coldStart) kotlinx.coroutines.delay(4_000)
            runCatching { KonkurApp.repo.ensurePlan() }
            runCatching { ir.konkur.planner.notify.Notifications.createChannels(app) }
            runCatching { ir.konkur.planner.notify.AlarmScheduler.rescheduleAll(app) }
        }
    }

    /** blocking variant for worker threads */
    fun syncNow(ctx: Context): Int = runBlocking { runCatching { syncSuspend(ctx.applicationContext) }.getOrDefault(0) }

    /** closes the pending planner reading blocks the host already finished; returns how many were closed */
    suspend fun syncSuspend(ctx: Context): Int = withContext(Dispatchers.Default) {
        if (Build.VERSION.SDK_INT < 26 || !PlannerNs.isActivated(ctx)) return@withContext 0
        val host = host(ctx) ?: return@withContext 0
        mutex.withLock {
            val repo = KonkurApp.repo
            if (!repo.prefs.profileNow().onboardingDone) return@withLock 0
            bridgePrefs(ctx).edit().putBoolean(KEY_OWNS_REVIEWS, true).apply()
            val books = repo.data.books.mapNotNull { b -> PlannerLinkRules.bookInfo(b.id)?.let { it to b.id } }
                .groupBy({ it.first }, { it.second })
            // one system of each: the host's to-do tasks and old-widget lines move here once (originals kept in the host)
            val tasksMoved = runCatching { moveTasksOnce(ctx, host) }.getOrDefault(0)
            runCatching { moveWidgetNotesOnce(ctx, host) }
            // (f) the host's weak lessons raise their subject's share: re-plan in the background when the set changed
            val weakChanged = runCatching { refreshWeak(ctx, host, books) }.getOrDefault(false)
            // (g) lessons reviewed in the host today close the planner's review-only blocks of today (no second review)
            val reviewedClosed = runCatching { closeReviewsDoneInHost(ctx, host) }.getOrDefault(0)
            // v58.1: a failed read of the host's lessons is NOT «nothing is complete» — undo runs only on a real answer
            val doneRes = runCatching { host.completedLessons(ctx) }
            val done = doneRes.getOrDefault(emptyList())
            val keys = PlannerLinkRules.completedKeys(done, books)
            val account = runCatching { host.accountKey(ctx) }.getOrDefault("")
            // v58.1 (untick «تمام شد»): lessons the host no longer calls complete take back what this sync added, nothing else
            val undone = if (doneRes.isSuccess) runCatching { undoUnticked(ctx, account, keys) }.getOrDefault(0) else 0
            if (keys.isEmpty()) {
                if (weakChanged || tasksMoved > 0 || undone > 0) repo.replanInBackground(false)
                if (reviewedClosed > 0 || undone > 0) refreshViews(ctx)
                if (weakChanged || tasksMoved > 0 || undone > 0 || reviewedClosed > 0) changed()
                return@withLock reviewedClosed
            }
            val today = repo.today()
            // (d) the host's completions are the planner's progress too (only items the current plan's catalog knows; never lowers)
            val known = runCatching { repo.meta().catalog.map { it.id }.toHashSet() }.getOrDefault(HashSet())
            val prog = repo.db.progress().all().associateBy { it.itemId }
            val raise = keys.map { "rd:$it:1" }
                .filter { id -> id in known && (prog[id]?.done ?: 0.0) < 0.999 }
                .map { id -> ir.konkur.planner.data.ProgressEntity(id, 1.0, prog[id]?.completedDay ?: today) }
            if (raise.isNotEmpty()) {
                repo.db.progress().upsertAll(raise)
                runCatching { repo.event("host_sync_progress", null, raise.size, source = "host") }
            }
            var closed = 0
            val touched = LinkedHashSet<String>(raise.map { it.itemId })
            val closedMarks = LinkedHashMap<String, MutableList<HostUndo.BlockMark>>()
            for (b in repo.db.blocks().range(today - 14, today)) {
                if (b.status != BlockStatus.PENDING || b.actualStart != null) continue
                val ps = repo.portions(b)
                val views = ps.map { PlannerLinkRules.PortionView(it.itemId, it.kind == TaskKind.READ_TEXTBOOK, it.kind.isTest) }
                if (!PlannerLinkRules.blockCompletedByHost(views, keys)) continue
                repo.log(b.id, LogInput(ReadStatus.FULL, mode = LOG_MODE))
                runCatching { repo.event("host_sync_done", b.id, source = "host") }
                val mark = HostUndo.BlockMark(b.id, repo.db.blocks().byId(b.id)?.loggedAt)
                for (p in ps) {
                    touched += p.itemId
                    val k = PlannerLinkRules.firstReadingKey(p.itemId) ?: continue
                    val l = closedMarks.getOrPut(k) { mutableListOf() }
                    if (l.none { it.id == mark.id }) l += mark
                }
                closed++
            }
            // v58.1: remember what this run added per lesson, so an untick can take exactly that back
            runCatching { rememberAdded(ctx, account, keys, prog, touched, closedMarks) }
            // one review system: the host's review boxes of textbook lessons move once into the planner's chain (after the
            // readings above, so a chain only continues where the reading is done)
            val reviewsMoved = runCatching { moveReviewsOnce(ctx, host, books) }.getOrDefault(0)
            if (raise.isNotEmpty() || weakChanged || tasksMoved > 0 || reviewsMoved > 0 || undone > 0) repo.replanInBackground(false)
            if (closed > 0 || reviewedClosed > 0 || undone > 0) refreshViews(ctx)
            if (raise.isNotEmpty() || weakChanged || tasksMoved > 0 || reviewsMoved > 0 || undone > 0 || closed > 0 || reviewedClosed > 0) changed()
            closed + reviewedClosed
        }
    }

    /* ---- v58.1: untick «تمام شد» in the host → take back what the sync added ---- */

    private const val KEY_UNDO = "host_undo_v1"

    private suspend fun rememberAdded(
        ctx: Context, account: String, keys: Set<String>, before: Map<String, ir.konkur.planner.data.ProgressEntity>,
        touched: Set<String>, closedMarks: Map<String, List<HostUndo.BlockMark>>
    ) {
        if (touched.isEmpty() && closedMarks.isEmpty()) return
        val after = KonkurApp.repo.db.progress().all().associateBy { it.itemId }
        val byKey = LinkedHashMap<String, MutableMap<String, HostUndo.Snap>>()
        for (id in touched) {
            val k = PlannerLinkRules.firstReadingKey(id) ?: continue
            if (k !in keys) continue
            val b = before[id]; val a = after[id]
            val snap = HostUndo.Snap(b?.done ?: 0.0, b?.completedDay, a?.done ?: 0.0, a?.completedDay)
            if (snap.beforeDone == snap.afterDone && snap.beforeDay == snap.afterDay) continue
            byKey.getOrPut(k) { LinkedHashMap() }[id] = snap
        }
        val sp = bridgePrefs(ctx)
        var ledger = HostUndo.decode(sp.getString(KEY_UNDO, null))
        for (k in (byKey.keys + closedMarks.keys)) {
            ledger = HostUndo.record(ledger, account, k, byKey[k].orEmpty(), closedMarks[k].orEmpty())
        }
        sp.edit().putString(KEY_UNDO, HostUndo.encode(ledger)).commit()
    }

    /** returns how many sessions / progress rows went back */
    private suspend fun undoUnticked(ctx: Context, account: String, keys: Set<String>): Int {
        val sp = bridgePrefs(ctx)
        val ledger = HostUndo.decode(sp.getString(KEY_UNDO, null))
        val gone = HostUndo.toUndo(ledger, account, keys)
        if (gone.isEmpty()) return 0
        val repo = KonkurApp.repo
        var n = 0
        for (k in gone) {
            val e = ledger.entries[k] ?: continue
            for (m in e.blocks) if (repo.reopenHostClosed(m.id, m.loggedAt, LOG_MODE)) n++
            val cur = repo.db.progress().all().associateBy { it.itemId }
            val back = e.items.mapNotNull { (id, s) ->
                HostUndo.restoreTo(s, cur[id]?.done, cur[id]?.completedDay)?.let { ir.konkur.planner.data.ProgressEntity(id, it.first, it.second) }
            }
            if (back.isNotEmpty()) { repo.db.progress().upsertAll(back); n += back.size }
        }
        sp.edit().putString(KEY_UNDO, HostUndo.encode(HostUndo.drop(ledger, gone))).commit()
        runCatching { repo.event("host_sync_undo", null, n, source = "host", extra = gone.joinToString(",")) }
        return n
    }

    private suspend fun refreshViews(ctx: Context) {
        runCatching { ir.konkur.planner.widget.Widgets.updateAll(ctx) }
        runCatching { ir.konkur.planner.notify.AlarmScheduler.rescheduleAll(ctx) }
    }

    /* ---- one system of each (de-duplication, Android 8+) ---- */

    private const val KEY_OWNS_REVIEWS = "owns_reviews"
    private const val KEY_TASKS_MOVED = "moved_task_ids"
    private const val KEY_REVIEWS_MOVED = "reviews_moved_v1"
    private const val KEY_NOTES_MOVED = "widget_notes_moved_v1"
    private const val KEY_NOTICE = "notice"

    private fun bridgePrefs(ctx: Context) = ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /**
     * true when the planner's review chain is the ONE scheduler of textbook-lesson reviews (Android 8+, planner set up):
     * the host then leaves those lessons out of its own review list ([PlannerLinkRules.ownsHostLesson]).
     */
    fun plannerOwnsReviews(ctx: Context): Boolean =
        Build.VERSION.SDK_INT >= 26 && PlannerNs.isActivated(ctx) && bridgePrefs(ctx).getBoolean(KEY_OWNS_REVIEWS, false)

    /** a one-time line for the planner's Home (what moved here); read once */
    fun takeNotice(ctx: Context): String? {
        val sp = bridgePrefs(ctx)
        val n = sp.getString(KEY_NOTICE, null)?.takeIf { it.isNotBlank() } ?: return null
        sp.edit().remove(KEY_NOTICE).apply()
        return n
    }

    private fun addNotice(ctx: Context, line: String) {
        val sp = bridgePrefs(ctx)
        val cur = sp.getString(KEY_NOTICE, null).orEmpty()
        sp.edit().putString(KEY_NOTICE, if (cur.isBlank()) line else "$cur\n$line").apply()
    }

    /**
     * The host's unfinished to-do tasks («کارهای روزانه») become hand-added planner sessions («جلسه‌ی دستی»): each task once
     * (its id is remembered, so a re-run or a second sync never copies it again), placed after the day's sessions from today
     * on. The host's own list is left as it was. Returns how many moved.
     */
    private suspend fun moveTasksOnce(ctx: Context, host: PlannerHost): Int {
        val sp = bridgePrefs(ctx)
        val moved = sp.getStringSet(KEY_TASKS_MOVED, emptySet()).orEmpty()
        val fresh = host.manualTasks(ctx).filter { it.id.isNotBlank() && it.id !in moved && it.title.isNotBlank() }
        if (fresh.isEmpty()) return 0
        val repo = KonkurApp.repo
        val today = repo.today()
        repo.insertCustomSessions(fresh.map { t ->
            ir.konkur.planner.data.Repository.CustomSpec(t.title, t.minutes.coerceIn(10, 240), PlannerLinkRules.plannerSubjectOfHost(t.hostSubjectId), today, note = t.note)
        })
        // commit (not apply): the ids must be on disk before anything else runs, so a task is never copied twice
        sp.edit().putStringSet(KEY_TASKS_MOVED, HashSet(moved + fresh.map { it.id })).commit()
        runCatching { repo.event("host_tasks_moved", null, fresh.size, source = "host") }
        addNotice(ctx, "${ir.konkur.engine.Fa.digits(fresh.size)} کار نیمه‌تمام از «کارهای روزانه» به برنامه آمد (جلسه‌ی دستی).")
        return fresh.size
    }

    /** the note lines of the host's old home-screen widget join the planner's quotes («جمله‌ی خودت»), once */
    private fun moveWidgetNotesOnce(ctx: Context, host: PlannerHost) {
        val sp = bridgePrefs(ctx)
        if (sp.getBoolean(KEY_NOTES_MOVED, false)) return
        val notes = host.oldWidgetNotes(ctx)
        val added = if (notes.isNotEmpty()) ir.konkur.planner.data.Quotes.addOwn(ctx, notes) else 0
        if (host.hadOldWidget(ctx)) addNotice(ctx, "ویجت قبلی اپ کنار گذاشته شد؛ ویجت‌های برنامه را از «تنظیمات ← ویجت‌ها» به صفحه‌ی اصلی اضافه کن." +
            (if (added > 0) " جمله‌ی خودت در ویجت «جمله‌ی امید» می‌آید." else ""))
        sp.edit().putBoolean(KEY_NOTES_MOVED, true).commit()
    }

    /**
     * The host's review boxes of textbook lessons → the planner's review chain, once: a lesson whose first reading is done
     * here and that the host reviewed well N times gets its first N chain steps (+1 / +3 / +7 / +21) marked done, dated on the
     * host's last review, so the planner does not ask for those reviews again and continues the chain from there. Only raises.
     */
    private suspend fun moveReviewsOnce(ctx: Context, host: PlannerHost, books: Map<Pair<String, Int>, List<String>>): Int {
        val sp = bridgePrefs(ctx)
        if (sp.getBoolean(KEY_REVIEWS_MOVED, false)) return 0
        val repo = KonkurApp.repo
        val prog = repo.db.progress().all().associateBy { it.itemId }
        val raise = LinkedHashMap<String, ir.konkur.planner.data.ProgressEntity>()
        for (h in host.reviewHistory(ctx)) {
            if (h.goodReviews <= 0 || !PlannerLinkRules.ownsHostLesson(h.hostSubjectId, h.grade, h.bookLessonNo)) continue
            val n = h.bookLessonNo ?: continue
            for (book in books[h.hostSubjectId to (h.grade ?: continue)].orEmpty()) {
                if ((prog["rd:$book:$n:1"]?.done ?: 0.0) < 0.999) continue
                for (id in PlannerLinkRules.chainIdsFor(book, n, h.goodReviews)) {
                    if ((prog[id]?.done ?: 0.0) >= 0.999) continue
                    raise[id] = ir.konkur.planner.data.ProgressEntity(id, 1.0, h.lastReviewEpochDay)
                }
            }
        }
        if (raise.isNotEmpty()) {
            repo.db.progress().upsertAll(raise.values.toList())
            runCatching { repo.event("host_reviews_moved", null, raise.size, source = "host") }
        }
        sp.edit().putBoolean(KEY_REVIEWS_MOVED, true).commit()
        return raise.size
    }

    /** minutes studied today in the planner (started / logged sessions, as the planner's report counts them); 0 when not set up */
    suspend fun studiedMinutesToday(ctx: Context): Int = withContext(Dispatchers.Default) {
        if (Build.VERSION.SDK_INT < 26 || !PlannerNs.isActivated(ctx)) return@withContext 0
        KonkurApp.attach(ctx.applicationContext)
        val repo = KonkurApp.repo
        val t = repo.today()
        repo.db.blocks().range(t, t).filter { it.status != BlockStatus.PENDING && it.status != BlockStatus.MISSED }
            .sumOf { ir.konkur.planner.data.UsedMinutes.of(it.actualMinutes, it.minutes, it.donePct) }
    }

    /** lines of the host's part of the ONE report (questions inside lessons, achievements); empty without a host */
    suspend fun hostReportLines(ctx: Context): List<HostReportLine> = withContext(Dispatchers.Default) {
        runCatching { host(ctx)?.reportLines(ctx.applicationContext) }.getOrNull().orEmpty()
    }

    /* ---- (f) weak lessons → subject share ---- */

    private const val PREFS = "kp_host_bridge"
    private const val KEY_WEAK = "weak_keys"
    @Volatile private var weakCache: Set<String>? = null

    /** the host's weak lessons as planner «bookId:n» keys, as last synced (empty without a host) */
    fun weakKeys(ctx: Context): Set<String> {
        weakCache?.let { return it }
        val s = runCatching {
            ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getStringSet(KEY_WEAK, emptySet())?.toSet()
        }.getOrNull() ?: emptySet()
        weakCache = s
        return s
    }

    /** reads the host's weak lessons, stores their keys; true when the set changed */
    private suspend fun refreshWeak(ctx: Context, host: PlannerHost, books: Map<Pair<String, Int>, List<String>>): Boolean {
        val weak = host.weakLessons(ctx)
        val keys = PlannerLinkRules.weakKeys(weak, books)
        if (keys == weakKeys(ctx)) return false
        ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putStringSet(KEY_WEAK, HashSet(keys)).apply()
        weakCache = keys
        runCatching { KonkurApp.repo.event("host_weak_lessons", null, keys.size, source = "host") }
        return true
    }

    /* ---- (g) reviews: one review counts once, on either side ---- */

    /**
     * Host → planner: a lesson the student reviewed in the host app today (its review card moved today, not by the planner)
     * closes today's pending planner blocks made only of reviews of that lesson, logged as done ([LOG_MODE], not echoed).
     */
    private suspend fun closeReviewsDoneInHost(ctx: Context, host: PlannerHost): Int {
        val repo = KonkurApp.repo
        val today = repo.today()
        val reviewed = host.reviewedToday(ctx).toSet()
        if (reviewed.isEmpty()) return 0
        var closed = 0
        for (b in repo.db.blocks().range(today, today)) {
            if (b.status != BlockStatus.PENDING || b.actualStart != null) continue
            val ps = repo.portions(b)
            if (ps.isEmpty() || ps.any { it.kind != TaskKind.REVIEW }) continue
            val lessons = ps.map { linkFor(ctx, it)?.id }
            if (lessons.any { it == null || it !in reviewed }) continue
            repo.log(b.id, LogInput(ReadStatus.FULL, mode = LOG_MODE))
            runCatching { repo.event("host_sync_review", b.id, source = "host") }
            closed++
        }
        return closed
    }

    /**
     * The host app's exam target (its planner profile: کنکور / فرهنگیان / هر دو) is the planner's target — the student
     * sets it once, in the host. Re-plans in the background when it changed and the plan exists.
     */
    fun applyHostTarget(ctx: Context, target: ir.konkur.engine.Target) {
        if (Build.VERSION.SDK_INT < 26) return
        val app = ctx.applicationContext
        KonkurApp.attach(app)
        scope.launch {
            runCatching {
                val repo = KonkurApp.repo
                val p = repo.prefs.profileNow()
                if (p.target == target) return@runCatching
                repo.prefs.setProfile(p.copy(target = target))
                if (p.onboardingDone) repo.replanInBackground(false)
            }
        }
    }

    /** the textbook lesson a planner portion is about, in the host's terms */
    fun refOf(p: Portion): TextbookLessonRef? {
        val (bookId, n) = PlannerLinkRules.textbookKey(p.itemId) ?: return null
        val (hostSubject, grade) = PlannerLinkRules.bookInfo(bookId) ?: return null
        val title = runCatching { KonkurApp.repo.data.books.firstOrNull { it.id == bookId }?.lessons?.firstOrNull { it.n == n }?.title }.getOrNull()
        return TextbookLessonRef(bookId, n, grade, hostSubject, title ?: p.title)
    }

    /** (a) the host lesson for a planner portion; cached per textbook lesson. Call off the main thread. */
    fun linkFor(ctx: Context, p: Portion): HostLesson? {
        val ref = refOf(p) ?: return null
        val key = "${ref.bookId}:${ref.lessonNo}"
        val cached = linkCache[key]
        if (cached is HostLesson) return cached
        if (cached is Miss && System.currentTimeMillis() - cached.atMs < MISS_TTL_MS) return null
        val host = host(ctx) ?: return null
        val found = runCatching { host.findLesson(ctx, ref) }.getOrNull()
        linkCache[key] = found ?: Miss(System.currentTimeMillis())
        return found
    }

    /**
     * MyAppCfu: lesson names everywhere the planner names a session («درس ۱: کسب و کار و کارآفرینی») come from the host's
     * «دروس» when the lesson is linked ([ir.konkur.planner.data.LessonName]). Never blocks a notification: only a link already
     * looked up is used; a missing one is looked up in the background for the next time (the textbook title shows meanwhile).
     */
    @Volatile private var namesInstalled = false
    fun installLessonNames(ctx: Context) {
        if (namesInstalled) return
        namesInstalled = true
        val app = ctx.applicationContext ?: ctx
        ir.konkur.planner.data.LessonName.hostTitle = { p ->
            val ref = refOf(p)
            if (ref == null) null else {
                val c = linkCache["${ref.bookId}:${ref.lessonNo}"]
                when {
                    c is HostLesson -> c.title
                    c is Miss && System.currentTimeMillis() - c.atMs < MISS_TTL_MS -> null
                    else -> { scope.launch { runCatching { linkFor(app, p) } }; null }
                }
            }
        }
    }

    /** the first linked host lesson among a block's portions */
    fun linkForBlock(ctx: Context, portions: List<Portion>): HostLesson? =
        portions.asSequence().filter { it.kind == TaskKind.READ_TEXTBOOK || it.kind == TaskKind.REVIEW || it.kind == TaskKind.VIDEO }
            .mapNotNull { linkFor(ctx, it) }.firstOrNull()

    fun openLesson(ctx: Context, lessonId: String): Boolean = runCatching { host(ctx)?.openLesson(ctx, lessonId) ?: false }.getOrDefault(false)

    /**
     * (d) planner → host: after the student logs block [blockId] (any way: Home, notification, widget, day-end), its textbook
     * readings are written back to the host lessons they link to (done share of the reading item, highest pass counts) and a
     * test log with answers becomes a host test result. Logs the bridge itself made ([LOG_MODE]) are not echoed back.
     */
    suspend fun onPlannerLogged(ctx: Context, blockId: Long, inp: LogInput) {
        if (inp.mode == LOG_MODE || Build.VERSION.SDK_INT < 26) return
        val app = ctx.applicationContext
        // awaited by the caller (Repository.log), so a notification action's goAsync() stays open until the host has the
        // write; a fire-and-forget launch could die with a cold process the moment the receiver finished. Bounded, so a
        // slow host can never hold the receiver past its window.
        withTimeoutOrNull(WRITE_BACK_TIMEOUT_MS) { withContext(Dispatchers.Default) {
            runCatching {
                val host = host(app) ?: return@runCatching
                val repo = KonkurApp.repo
                val b = repo.db.blocks().byId(blockId) ?: return@runCatching
                val ps = repo.portions(b)
                val prog = repo.db.progress().all().associate { it.itemId to it.done }
                val best = LinkedHashMap<String, Pair<HostLesson, Double>>()
                for (p in ps) {
                    if (p.kind != TaskKind.READ_TEXTBOOK) continue
                    val lesson = linkFor(app, p) ?: continue
                    val f = (prog[p.itemId] ?: 0.0).coerceIn(0.0, 1.0)
                    if (f <= 0.0) continue
                    val cur = best[lesson.id]
                    if (cur == null || f > cur.second) best[lesson.id] = lesson to f
                }
                for ((lesson, f) in best.values) runCatching { host.onPlannerLessonStudied(app, lesson, f) }
                // (g) planner → host: a review the student did here moves the host's review box of that lesson (once a day)
                val reviewed = LinkedHashMap<String, HostLesson>()
                for (p in ps) {
                    if (p.kind != TaskKind.REVIEW) continue
                    if ((prog[p.itemId] ?: 0.0) < 0.5) continue
                    val lesson = linkFor(app, p) ?: continue
                    reviewed[lesson.id] = lesson
                }
                for (lesson in reviewed.values) runCatching { host.onPlannerReviewDone(app, lesson) }
                val answered = listOfNotNull(inp.correct, inp.wrong, inp.blank).sum()
                if (answered > 0 && ps.any { it.kind.isTest }) {
                    val hostSubject = PlannerLinkRules.hostSubjectOfPlannerSubject(b.subjectId)
                        ?: ps.firstNotNullOfOrNull { refOf(it)?.hostSubjectId }
                    if (hostSubject != null) runCatching {
                        host.onPlannerTestResult(app, hostSubject, b.title, inp.correct ?: 0, inp.wrong ?: 0, inp.blank ?: 0)
                    }
                }
            }
        } }
    }

    private const val WRITE_BACK_TIMEOUT_MS = 8_000L

    /** (c) the host's due reviews for [day], minus duplicates and lessons the planner already reviews that day */
    suspend fun hostReviewsFor(ctx: Context, day: Long): List<HostReview> = withContext(Dispatchers.Default) {
        val host = host(ctx) ?: return@withContext emptyList()
        val repo = KonkurApp.repo
        if (day != repo.today()) return@withContext emptyList()   // the host schedule is «due as of today»; future days are unknown
        val due = runCatching { host.dueReviews(ctx, day) }.getOrDefault(emptyList())
        // (e) the host's weak lessons (its own tests / diagnostic) come first, as «تقویت» rows; a weak lesson that is also due is listed once
        val weak = runCatching { host.weakLessons(ctx) }.getOrDefault(emptyList()).take(5).map { w ->
            HostReview("weak:${w.lessonId}", w.lessonId, w.hostSubjectId, "تقویت: ${w.title}", day - 1)
        }
        val raw = weak + due
        if (raw.isEmpty()) return@withContext emptyList()
        val plannerReviewLessons = repo.db.blocks().range(day, day).flatMap { repo.portions(it) }
            .filter { it.kind == TaskKind.REVIEW }.mapNotNull { linkFor(ctx, it)?.id }.toSet()
        PlannerLinkRules.reviewsForDay(raw, plannerReviewLessons)
    }
}
