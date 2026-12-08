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
 *   [PlannerHost.onPlannerTestResult] ([onPlannerLogged]). Neither side ever lowers the other's progress.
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
    private val NONE = Any()

    /** tests / hosts that prefer code over manifest meta-data */
    fun install(host: PlannerHost?) { override = host; linkCache.clear() }

    fun host(ctx: Context): PlannerHost? {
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
        scope.launch { runCatching { syncSuspend(app) } }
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
            val books = repo.data.books.mapNotNull { b -> PlannerLinkRules.bookInfo(b.id)?.let { it to b.id } }
                .groupBy({ it.first }, { it.second })
            // (f) the host's weak lessons raise their subject's share: re-plan in the background when the set changed
            val weakChanged = runCatching { refreshWeak(ctx, host, books) }.getOrDefault(false)
            // (g) lessons reviewed in the host today close the planner's review-only blocks of today (no second review)
            val reviewedClosed = runCatching { closeReviewsDoneInHost(ctx, host) }.getOrDefault(0)
            val done = runCatching { host.completedLessons(ctx) }.getOrDefault(emptyList())
            if (done.isEmpty()) {
                if (weakChanged) repo.replanInBackground(false)
                if (reviewedClosed > 0) refreshViews(ctx)
                return@withLock reviewedClosed
            }
            val keys = PlannerLinkRules.completedKeys(done, books)
            if (keys.isEmpty()) return@withLock 0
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
            for (b in repo.db.blocks().range(today - 14, today)) {
                if (b.status != BlockStatus.PENDING || b.actualStart != null) continue
                val views = repo.portions(b).map { PlannerLinkRules.PortionView(it.itemId, it.kind == TaskKind.READ_TEXTBOOK, it.kind.isTest) }
                if (!PlannerLinkRules.blockCompletedByHost(views, keys)) continue
                repo.log(b.id, LogInput(ReadStatus.FULL, mode = LOG_MODE))
                runCatching { repo.event("host_sync_done", b.id, source = "host") }
                closed++
            }
            if (raise.isNotEmpty() || weakChanged) repo.replanInBackground(false)
            if (closed > 0 || reviewedClosed > 0) refreshViews(ctx)
            closed + reviewedClosed
        }
    }

    private suspend fun refreshViews(ctx: Context) {
        runCatching { ir.konkur.planner.widget.Widgets.updateAll(ctx) }
        runCatching { ir.konkur.planner.notify.AlarmScheduler.rescheduleAll(ctx) }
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
        if (cached != null) return cached as? HostLesson
        val host = host(ctx) ?: return null
        val found = runCatching { host.findLesson(ctx, ref) }.getOrNull()
        linkCache[key] = found ?: NONE
        return found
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
    fun onPlannerLogged(ctx: Context, blockId: Long, inp: LogInput) {
        if (inp.mode == LOG_MODE || Build.VERSION.SDK_INT < 26) return
        val app = ctx.applicationContext
        scope.launch {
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
        }
    }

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
