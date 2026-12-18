package com.example.planner.bridge

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.data.local.ActiveAccount
import com.example.data.local.LocalKonkoorStore
import com.example.data.firebase.CloudOutboxFlushWorker
import com.example.data.firebase.CloudWriteKind
import com.example.data.firebase.CloudWriteOutbox
import com.example.data.firebase.PendingCloudWrite
import com.example.ui.KonkoorViewModel
import java.lang.ref.WeakReference

/**
 * Merge «چفت و سینک»: the ONE place where the Konkur planner writes into this app's lesson progress and test results.
 *
 * Source of truth for «is this lesson done» is the app's lesson progress (LocalKonkoorStore + its cloud copy). The planner's
 * Room progress mirrors it (PlannerSync (d)), and planner logs come back here:
 *  - when the app's screen is alive the write goes through [KonkoorViewModel] (same in-memory state, cloud write, adaptive
 *    refresh) so nothing the ViewModel holds can overwrite it later;
 *  - otherwise (alarm / widget / notification while the app is closed) it goes straight to a LocalKonkoorStore, and for a
 *    signed-in student also into the shared [CloudWriteOutbox], sent by [CloudOutboxFlushWorker] once the phone is online.
 * Rules: never un-complete a lesson, never lower a value, keep the student's bookmark / note / mastery as they are.
 * A partial reading is kept as a «planner read share» (0..100) per lesson, readable by the app's screens.
 */
object PlannerProgressHub {
    private val main = Handler(Looper.getMainLooper())
    @Volatile private var vmRef: WeakReference<KonkoorViewModel>? = null
    private const val SHARE_PREFS = "kp_host_read_share"

    fun attach(vm: KonkoorViewModel) { vmRef = WeakReference(vm) }
    fun detach(vm: KonkoorViewModel) { if (vmRef?.get() === vm) vmRef = null }

    /**
     * lesson ids the app's live screen shows as complete (its ViewModel map: aliases remapped, cloud progress included);
     * empty while no screen is attached. Thread-safe read of a StateFlow value.
     */
    fun appCompletedLessonIds(): Set<String> = runCatching {
        vmRef?.get()?.uiState?.value?.lessonProgressMap?.values?.filter { it.isCompleted }?.map { it.lessonId }?.toSet()
    }.getOrNull() ?: emptySet()

    /** how much of the lesson's textbook reading the planner has logged (0..100); 100 also completes the lesson */
    fun readShare(context: Context, lessonId: String): Int =
        context.applicationContext.getSharedPreferences(SHARE_PREFS, Context.MODE_PRIVATE).getInt(lessonId, 0)

    fun lessonStudied(context: Context, lessonId: String, fraction: Double) {
        val app = context.applicationContext
        val pct = (fraction.coerceIn(0.0, 1.0) * 100).toInt()
        val sp = app.getSharedPreferences(SHARE_PREFS, Context.MODE_PRIVATE)
        if (pct > sp.getInt(lessonId, 0)) sp.edit().putInt(lessonId, pct).apply()
        if (pct < 98) return
        val lesson = runCatching { FlashcardAndQuizBank.lessonsById[lessonId] }.getOrNull()
            ?: runCatching { FlashcardAndQuizBank.allLessons.firstOrNull { it.id == lessonId } }.getOrNull() ?: return
        val vm = vmRef?.get()
        if (vm != null) {
            main.post { runCatching { vm.applyPlannerLessonDone(lesson) } }
            return
        }
        dropCold()
        runCatching {
            val uid = currentAccount()
            val store = LocalKonkoorStore(app, uid)
            val cur = store.lessonProgress.value.firstOrNull { it.lessonId == lessonId }
            if (cur?.isCompleted == true) return
            store.saveLessonProgress(lessonId, lesson.subjectId, true, cur?.isBookmarked ?: false, cur?.userNote ?: "", cur?.masteryPercent ?: 0)
            // signed in: «دروس» shows the cloud copy, so the same write goes to the shared outbox and is sent in the background
            if (!uid.isNullOrBlank()) queueCloud(app, PendingCloudWrite(
                kind = CloudWriteKind.SAVE_LESSON, uid = uid, lessonId = lessonId, subjectId = lesson.subjectId,
                isCompleted = true, isBookmarked = cur?.isBookmarked ?: false, userNote = cur?.userNote ?: "",
                masteryPercent = cur?.masteryPercent ?: 0
            ))
        }
    }

    /** stores [op] in the process-wide outbox and asks WorkManager to send it once online (works with the app closed) */
    private fun queueCloud(app: Context, op: PendingCloudWrite) {
        runCatching {
            CloudWriteOutbox.get(app).enqueue(op)
            CloudOutboxFlushWorker.schedule(app)
        }
    }

    private const val REVIEW_PREFS = "kp_host_review_by_planner"

    /**
     * A review logged in the planner: moves the app's review box of [lessonId] once (due cards only, not twice a day) and
     * remembers that today's move came from the planner, so [reviewedToday] does not send it back.
     */
    fun reviewDone(context: Context, lessonId: String) {
        val app = context.applicationContext
        val today = com.example.util.StreakCalculator.todayEpochDay()
        app.getSharedPreferences(REVIEW_PREFS, Context.MODE_PRIVATE).edit().putLong(lessonId, today).apply()
        val vm = vmRef?.get()
        if (vm != null) {
            main.post { runCatching { vm.applyPlannerReview(lessonId) } }
            return
        }
        dropCold()
        runCatching { com.example.data.adaptive.AdaptiveEngine.create(app, currentAccount()).recordPlannerReview(lessonId, today) }
    }

    /** lesson ids whose review card the student moved in this app today (reviews the planner wrote are left out) */
    fun reviewedToday(context: Context): List<String> {
        val app = context.applicationContext
        val today = com.example.util.StreakCalculator.todayEpochDay()
        val byPlanner = app.getSharedPreferences(REVIEW_PREFS, Context.MODE_PRIVATE)
        // read from disk: the app's screen writes every review straight to its store
        val cards = readEngine(app).reviewCards.value
        return cards.filter { it.totalReviews > 0 && it.lastReviewEpochDay == today && byPlanner.getLong(it.topicId, -1L) != today }
            .map { it.topicId }.distinct()
    }

    fun testResult(context: Context, hostSubjectId: String, title: String, correct: Int, total: Int) {
        if (total <= 0) return
        val subjectTitle = runCatching { SubjectCatalog.getSubjectById(hostSubjectId).shortTitle }.getOrNull() ?: title
        val label = "برنامه: $title".take(80)
        val vm = vmRef?.get()
        if (vm != null) {
            main.post { runCatching { vm.recordPlannerTestResult(hostSubjectId, label, correct, total) } }
            return
        }
        // same «برنامه: …» label as the ViewModel path, so the one report can tell planner tests apart (no double counting)
        val app = context.applicationContext
        val uid = currentAccount()
        val shown = label.ifBlank { subjectTitle }
        dropCold()
        runCatching { LocalKonkoorStore(app, uid).recordExamResult(hostSubjectId, shown, correct, total) }
        if (!uid.isNullOrBlank()) queueCloud(app, PendingCloudWrite(
            kind = CloudWriteKind.RECORD_EXAM, uid = uid, subjectId = hostSubjectId, subjectTitle = shown,
            correctCount = correct, totalCount = total, docId = PendingCloudWrite.newDocId("exam_")
        ))
    }

    /* ---- speed: one read of the app's stores per sync, not one JSON parse per host call ---- */

    private const val COLD_TTL_MS = 3_000L
    private class Cold<T>(val account: String?, val at: Long, val value: T)
    @Volatile private var coldStore: Cold<LocalKonkoorStore>? = null
    @Volatile private var coldEngine: Cold<com.example.data.adaptive.AdaptiveEngine>? = null

    /**
     * The app's lesson / task store for reading: the live screen's own instance when it holds the current account (same
     * in-memory state as «دروس»), otherwise one fresh read shared by the calls of one sync (a few seconds), dropped as soon as
     * the planner writes through this hub.
     */
    internal fun readStore(context: Context): LocalKonkoorStore {
        val acc = currentAccount()?.takeIf { it.isNotBlank() }
        vmRef?.get()?.plannerLiveStore()?.takeIf { it.accountId == acc }?.let { return it }
        val now = System.currentTimeMillis()
        coldStore?.takeIf { it.account == acc && now - it.at < COLD_TTL_MS }?.let { return it.value }
        return LocalKonkoorStore(context.applicationContext, acc).also { coldStore = Cold(acc, now, it) }
    }

    /** the same for the app's adaptive engine (review cards, question attempts) */
    internal fun readEngine(context: Context): com.example.data.adaptive.AdaptiveEngine {
        val acc = currentAccount()?.takeIf { it.isNotBlank() }
        vmRef?.get()?.plannerLiveEngine()?.takeIf { it.currentAccountId == acc }?.let { return it }
        val now = System.currentTimeMillis()
        coldEngine?.takeIf { it.account == acc && now - it.at < COLD_TTL_MS }?.let { return it.value }
        return com.example.data.adaptive.AdaptiveEngine.create(context.applicationContext, acc).also { coldEngine = Cold(acc, now, it) }
    }

    private fun dropCold() { coldStore = null; coldEngine = null }

    internal fun currentAccount(): String? =
        ActiveAccount.uid ?: runCatching { com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid }.getOrNull()
}
