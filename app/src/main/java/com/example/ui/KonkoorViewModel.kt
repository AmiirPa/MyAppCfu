package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.achievements.AchievementEvaluation
import com.example.data.achievements.AchievementEvaluator
import com.example.data.achievements.AchievementEvidence
import com.example.data.adaptive.AdaptiveEngine
import com.example.data.adaptive.DiagnosticEngine
import com.example.data.adaptive.AdaptivePlanner
import com.example.data.adaptive.DiagnosticSession
import com.example.data.adaptive.EvidenceLevel
import com.example.data.adaptive.ExamAttempt
import com.example.data.adaptive.LessonEvidence
import com.example.data.adaptive.ProgressReport
import com.example.data.adaptive.QuestionAttempt
import com.example.data.adaptive.QuestionLevel
import com.example.data.adaptive.ReviewCardState
import com.example.data.adaptive.TopicStatus
import com.example.data.adaptive.TopicStatusResult
import com.example.data.adaptive.DailyPlan
import com.example.data.adaptive.DailyPlanItem
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.FlashcardItem
import com.example.data.curriculum.QuizQuestionItem
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.SubjectMeta
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import com.example.data.firebase.CloudExamResult
import com.example.data.firebase.CloudFlashcardProgress
import com.example.data.firebase.CloudLessonProgress
import com.example.data.firebase.CloudStudyTask
import com.example.data.firebase.CloudOutboxQueue
import com.example.data.firebase.CloudWriteKind
import com.example.data.firebase.CloudWriteOutbox
import com.example.data.firebase.PendingCloudWrite
import com.example.data.firebase.CloudSyncTransition
import com.example.data.firebase.CloudUserCounts
import com.example.data.firebase.FlashcardProgressWrite
import com.example.data.firebase.KonkoorCloudRepository
import com.example.data.firebase.LessonProgressWrite
import com.example.data.firebase.resolveCloudSyncTransition
import com.example.data.focus.FocusSessionLogic
import com.example.data.focus.FocusSessionStore
import com.example.data.local.LocalKonkoorStore
import com.example.ui.components.BidiFormatter
import com.example.util.StreakCalculator
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    HOME,
    ROADMAP,
    LESSONS,
    LAB,
    COUNSELING,
    PRACTICE,
    PLANNER,
    SETTINGS
}

data class KonkoorUiState(
    val subjects: List<SubjectMeta> = SubjectCatalog.subjects,
    val lessonProgressMap: Map<String, CloudLessonProgress> = emptyMap(),
    /**
     * Epoch days (see [StreakCalculator]) on which at least one lesson was
     * completed. Union of the locally recorded study days and the days derived
     * from completed lessons' real `updatedAt` timestamps (cloud-synced data).
     * The planner's streak is computed from this set — never from a count.
     */
    val completedStudyDays: Set<Long> = emptySet(),
    val flashcardProgressMap: Map<String, CloudFlashcardProgress> = emptyMap(),
    val studyTasks: List<CloudStudyTask> = emptyList(),
    val examResults: List<CloudExamResult> = emptyList(),
    val hasMoreLessonProgress: Boolean = false,
    val hasMoreFlashcards: Boolean = false,
    val hasMoreStudyTasks: Boolean = false,
    val hasMoreExamResults: Boolean = false,
    val cloudCounts: CloudUserCounts = CloudUserCounts(),
    val selectedSubjectId: String = "all",
    val activeLessonId: String? = null,
    val activeTab: AppTab = AppTab.HOME,
    val statusMessage: String? = null,
    val completedRoadmapSteps: Set<String> = emptySet(),
    val allLessons: List<ZeroLesson> = emptyList(),
    val allFlashcards: List<FlashcardItem> = emptyList(),
    val allQuizQuestions: List<QuizQuestionItem> = emptyList(),
    /**
     * fast-startup: کتابخانهٔ اختیاری (که همهٔ منبع‌ها را می‌خواهد) در پس‌زمینه پس از فهرست اصلی ساخته می‌شود؛
     * این پرچم وضعیت را تازه می‌کند تا [completedLessonsCount] (بدون ساخت روی ترد اصلی) دقیق شود.
     */
    val optionalLibraryReady: Boolean = false
) {
    /** فقط درس‌های مسیر اصلی؛ درس‌های «کتابخانهٔ اختیاری» در پیشرفت شمرده نمی‌شوند (یک بار برای هر وضعیت محاسبه می‌شود). */
    val completedLessonsCount: Int by lazy(LazyThreadSafetyMode.PUBLICATION) {
        lessonProgressMap.values.count { it.isCompleted && !com.example.data.catalog.OptionalLibrary1406.isOptional(it.lessonId) }
    }

    val totalLessonsCount: Int
        get() = allLessons.size

    val overallProgressFraction: Float
        get() = if (totalLessonsCount > 0) completedLessonsCount.toFloat() / totalLessonsCount else 0f

    val masteredFlashcardsCount: Int by lazy(LazyThreadSafetyMode.PUBLICATION) {
        maxOf(
            flashcardProgressMap.values.count { it.leitnerBox >= 4 },
            cloudCounts.masteredFlashcards?.toInt() ?: 0
        )
    }

    val bookmarkedLessons: List<ZeroLesson> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        allLessons.filter { lessonProgressMap[it.id]?.isBookmarked == true }
    }

    val bookmarkedLessonsCount: Int by lazy(LazyThreadSafetyMode.PUBLICATION) {
        maxOf(
            lessonProgressMap.values.count { it.isBookmarked },
            cloudCounts.bookmarkedLessons?.toInt() ?: 0
        )
    }

    val examResultsTotalCount: Int by lazy(LazyThreadSafetyMode.PUBLICATION) {
        maxOf(examResults.size, cloudCounts.examResults?.toInt() ?: 0)
    }

    fun subjectProgressFraction(subjectId: String): Float {
        val lessonsForSub = allLessons.filter {
            it.normalizedSubjectId() == subjectId
        }
        if (lessonsForSub.isEmpty()) return 0f
        val done = lessonsForSub.count { lessonProgressMap[it.id]?.isCompleted == true }
        return done.toFloat() / lessonsForSub.size
    }
}

/**
 * The constructor arguments are only the *initial* snapshot (whatever auth state existed
 * at launch). They are NOT the live session: [onAuthChanged] must be called on every
 * auth change (MainActivity wires the Firebase AuthStateListener flow to it), and the
 * live session below is what the sync flows and the cloud writes actually read.
 * Freezing `currentUserId` / `repository` here used to mean a user who signed in after
 * launch never got cloud sync.
 */
class KonkoorViewModel(
    repository: KonkoorCloudRepository?,
    currentUserId: String?,
    private val localStore: LocalKonkoorStore? = null,
    /** موتور تطبیقی؛ `null` یعنی اتصال انجام نشده و صفحه‌های تطبیقی «داده کافی نیست» نشان می‌دهند. */
    private val adaptiveEngine: AdaptiveEngine? = null,
    /** فروشگاه جلسه‌های تمرکز (§۸)؛ `null` یعنی تایمر وصل نیست و دقیقه‌های تمرکز «داده کافی نیست» می‌مانند. */
    private val focusStore: FocusSessionStore? = null,
    /** صف محلی نوشتن‌های ابری (ارسال دوباره پس از قطعی)؛ `null` = نوشتن مستقیم بدون صف. */
    private val cloudOutbox: CloudWriteOutbox? = null
) : ViewModel() {

    private data class CloudSession(val repository: KonkoorCloudRepository, val userId: String)

    private val _cloudSession = MutableStateFlow<CloudSession?>(
        if (!currentUserId.isNullOrBlank() && repository != null) {
            CloudSession(repository, currentUserId)
        } else {
            null
        }
    )
    private val cloudSession: StateFlow<CloudSession?> = _cloudSession.asStateFlow()

    /** Last user id the cloud roadmap was seeded for; cleared on sign-out so a fresh
     * sign-in retries the (server-side idempotent) seed instead of assuming it ran. */
    private var lastSeededUserId: String? = null

    // Pagination state for large collections & bounded live listeners
    private val _extraLessonProgress = MutableStateFlow<List<CloudLessonProgress>>(emptyList())
    private val _extraFlashcardProgress = MutableStateFlow<List<CloudFlashcardProgress>>(emptyList())
    private val _extraStudyTasks = MutableStateFlow<List<CloudStudyTask>>(emptyList())
    private val _extraExamResults = MutableStateFlow<List<CloudExamResult>>(emptyList())
    private val _hasMoreLessonProgress = MutableStateFlow(false)
    private val _hasMoreFlashcards = MutableStateFlow(false)
    private val _hasMoreStudyTasks = MutableStateFlow(false)
    private val _hasMoreExamResults = MutableStateFlow(false)
    private val _cloudCounts = MutableStateFlow(CloudUserCounts())
    private var lessonsCursor: DocumentSnapshot? = null
    private var flashcardsCursor: DocumentSnapshot? = null
    private var studyTasksCursor: DocumentSnapshot? = null
    private var examResultsCursor: DocumentSnapshot? = null
    private var lessonsPagedUser: String? = null
    private var flashcardsPagedUser: String? = null
    private var studyTasksPagedUser: String? = null
    private var examResultsPagedUser: String? = null
    private var countsFetchedKey: String? = null

    private fun resetPaginationState() {
        _extraLessonProgress.value = emptyList()
        _extraFlashcardProgress.value = emptyList()
        _extraStudyTasks.value = emptyList()
        _extraExamResults.value = emptyList()
        _hasMoreLessonProgress.value = false
        _hasMoreFlashcards.value = false
        _hasMoreStudyTasks.value = false
        _hasMoreExamResults.value = false
        _cloudCounts.value = CloudUserCounts()
        lessonsCursor = null
        flashcardsCursor = null
        studyTasksCursor = null
        examResultsCursor = null
        lessonsPagedUser = null
        flashcardsPagedUser = null
        studyTasksPagedUser = null
        examResultsPagedUser = null
        countsFetchedKey = null
    }

    /**
     * Called by MainActivity on every Firebase auth-state emission (including the first
     * one, which is a no-op when it matches the constructor snapshot). START/SWITCH
     * (re)starts cloud sync, STOP cancels the Firestore listeners (via flatMapLatest
     * below) and falls back to the local store; NONE leaves everything untouched.
     */
    fun onAuthChanged(userId: String?, repository: KonkoorCloudRepository?) {
        // داده‌های محلی هر حساب جداست (نه یک انبار مشترک local_offline_user برای همه).
        // همین کار برای تاریخچهٔ تطبیقی، جلسه‌های تمرکز، «حفظ شد»ها و نکته‌های درس (بدون ازدست‌رفتن داده).
        val targetUid = userId?.takeIf { it.isNotBlank() }
        if (com.example.data.local.ActiveAccount.uid != targetUid ||
            (localStore != null && localStore.accountId != targetUid)
        ) {
            viewModelScope.launch(Dispatchers.IO) {
                adaptiveEngine?.switchAccount(targetUid)
                focusStore?.switchAccount(targetUid)
                com.example.data.local.ActiveAccount.set(targetUid)
                localStore?.let { store ->
                    val before = store.accountId
                    store.switchAccount(targetUid)
                    if (store.accountId != before) {
                        _completedRoadmapSteps.value = store.getCompletedRoadmapSteps()
                    }
                }
            }
        }
        val previous = _cloudSession.value
        when (
            resolveCloudSyncTransition(
                previousUserId = previous?.userId,
                newUserId = userId,
                previouslyHadCloud = previous != null,
                nowHasCloud = repository != null && !userId.isNullOrBlank()
            )
        ) {
            CloudSyncTransition.NONE -> return
            CloudSyncTransition.STOP -> {
                _cloudSession.value = null
                lastSeededUserId = null
                resetPaginationState()
            }
            CloudSyncTransition.START, CloudSyncTransition.SWITCH -> {
                val uid = userId?.takeIf { it.isNotBlank() } ?: return
                val repo = repository ?: return
                resetPaginationState()
                val session = CloudSession(repo, uid)
                _cloudSession.value = session
                seedCloudRoadmapIfNeeded(session)
                flushCloudOutbox()
            }
        }
    }

    private fun seedCloudRoadmapIfNeeded(session: CloudSession) {
        if (lastSeededUserId == session.userId) return
        lastSeededUserId = session.userId
        viewModelScope.launch {
            session.repository.seedInitialCloudRoadmapIfNeeded()
                .onFailure { Log.w(TAG, "Seeding cloud roadmap failed", it) }
        }
    }

    /**
     * Sends one cloud write for the *current* session (read at call time, never the frozen
     * constructor values). The repository's [Result] is checked: with an outbox the write is
     * stored first and only leaves the outbox when Firestore reports success; failures stay
     * queued and are retried with backoff and on the next sign-in. Without an outbox a failed
     * Result is logged (it used to be silently ignored).
     */
    private fun launchCloudWrite(op: PendingCloudWrite) {
        val session = _cloudSession.value ?: return
        val bound = op.copy(uid = session.userId)
        val outbox = cloudOutbox
        if (outbox == null) {
            viewModelScope.launch {
                executeCloudWrite(session.repository, bound)
                    .onFailure { Log.w(TAG, "Cloud write ${bound.kind} failed (no outbox)", it) }
            }
            return
        }
        outbox.enqueue(bound)
        flushCloudOutbox()
    }

    private val cloudFlushMutex = Mutex()
    private var cloudRetryJob: Job? = null

    /** Number of cloud writes still waiting in the outbox (0 when there is no outbox). */
    val pendingCloudWrites: StateFlow<Int> = cloudOutbox?.size ?: MutableStateFlow(0).asStateFlow()

    /**
     * Replays the current account's queued writes in order, batching consecutive
     * `SAVE_LESSON`, `UPDATE_FLASHCARD`, and `DELETE_TASK` operations.
     */
    private fun flushCloudOutbox() {
        val session = _cloudSession.value ?: return
        val outbox = cloudOutbox ?: return
        viewModelScope.launch {
            cloudFlushMutex.withLock {
                // Never replay one account's writes while Firebase is signed in as another.
                if (session.repository.currentUserIdOrNull() != session.userId) return@withLock
                val pending = outbox.pending(session.userId)
                var index = 0
                while (index < pending.size) {
                    if (_cloudSession.value?.userId != session.userId) return@withLock
                    val op = pending[index]
                    if (op.kind == CloudWriteKind.SAVE_LESSON) {
                        val lessonBatch = pending.subList(index, pending.size)
                            .takeWhile { it.kind == CloudWriteKind.SAVE_LESSON }
                        if (lessonBatch.size > 1) {
                            val entries = lessonBatch.map { item ->
                                LessonProgressWrite(
                                    lessonId = item.lessonId,
                                    subjectId = item.subjectId,
                                    isCompleted = item.isCompleted,
                                    isBookmarked = item.isBookmarked,
                                    userNote = item.userNote,
                                    masteryPercent = item.masteryPercent,
                                    knownExists = if (uiState.value.lessonProgressMap[item.lessonId]?.createdAt != null) true else null
                                )
                            }
                            val batchRes = session.repository.batchSaveLessonProgress(entries)
                            if (batchRes.isSuccess) {
                                lessonBatch.forEach { outbox.markSucceeded(it.id) }
                                index += lessonBatch.size
                                continue
                            }
                        }
                    } else if (op.kind == CloudWriteKind.UPDATE_FLASHCARD) {
                        val cardBatch = pending.subList(index, pending.size)
                            .takeWhile { it.kind == CloudWriteKind.UPDATE_FLASHCARD }
                        if (cardBatch.size > 1) {
                            val entries = cardBatch.map { item ->
                                FlashcardProgressWrite(
                                    cardId = item.cardId,
                                    subjectId = item.subjectId,
                                    newBox = item.newBox,
                                    currentReviews = item.currentReviews,
                                    knownExists = if (uiState.value.flashcardProgressMap[item.cardId]?.createdAt != null) true else null
                                )
                            }
                            val batchRes = session.repository.batchUpdateFlashcards(entries)
                            if (batchRes.isSuccess) {
                                cardBatch.forEach { outbox.markSucceeded(it.id) }
                                index += cardBatch.size
                                continue
                            }
                        }
                    } else if (op.kind == CloudWriteKind.DELETE_TASK) {
                        val deleteBatch = pending.subList(index, pending.size)
                            .takeWhile { it.kind == CloudWriteKind.DELETE_TASK }
                        if (deleteBatch.size > 1) {
                            val ids = deleteBatch.map { it.docId }.filter { it.isNotBlank() }
                            val batchRes = session.repository.batchDeleteStudyTasks(ids)
                            if (batchRes.isSuccess) {
                                deleteBatch.forEach { outbox.markSucceeded(it.id) }
                                index += deleteBatch.size
                                continue
                            }
                        }
                    }
                    val result = executeCloudWrite(session.repository, op)
                    if (result.isSuccess) {
                        outbox.markSucceeded(op.id)
                    } else {
                        val attempts = outbox.attemptsOf(op.id)
                        val dropped = outbox.markFailed(op.id)
                        Log.w(TAG, "Cloud write ${op.kind} failed (try ${attempts + 1}, dropped=$dropped)", result.exceptionOrNull())
                        if (!dropped) {
                            scheduleCloudRetry(attempts + 1)
                            return@withLock
                        }
                    }
                    index++
                }
            }
        }
    }

    private fun scheduleCloudRetry(attempts: Int) {
        if (cloudRetryJob?.isActive == true) return
        cloudRetryJob = viewModelScope.launch {
            delay(CloudOutboxQueue.backoffMillis(attempts))
            flushCloudOutbox()
        }
    }

    private suspend fun executeCloudWrite(repo: KonkoorCloudRepository, op: PendingCloudWrite): Result<Any> =
        try {
            when (op.kind) {
                CloudWriteKind.SAVE_LESSON -> {
                    val knownExists = uiState.value.lessonProgressMap[op.lessonId]?.createdAt != null
                    repo.saveLessonProgress(
                        lessonId = op.lessonId, subjectId = op.subjectId, isCompleted = op.isCompleted,
                        isBookmarked = op.isBookmarked, userNote = op.userNote, masteryPercent = op.masteryPercent,
                        knownExists = if (knownExists) true else null
                    )
                }
                CloudWriteKind.UPDATE_FLASHCARD -> {
                    val knownExists = uiState.value.flashcardProgressMap[op.cardId]?.createdAt != null
                    repo.updateFlashcardBox(
                        cardId = op.cardId, subjectId = op.subjectId, newBox = op.newBox, currentReviews = op.currentReviews,
                        knownExists = if (knownExists) true else null
                    )
                }
                CloudWriteKind.CREATE_TASK -> repo.createStudyTask(
                    title = op.title, subjectId = op.subjectId, stageTag = op.stageTag,
                    durationMinutes = op.durationMinutes, taskId = op.docId
                )
                CloudWriteKind.TOGGLE_TASK -> repo.toggleStudyTask(op.docId, op.isCompleted)
                CloudWriteKind.DELETE_TASK -> repo.deleteStudyTask(op.docId)
                CloudWriteKind.RECORD_EXAM -> repo.recordExamResult(
                    subjectId = op.subjectId, subjectTitle = op.subjectTitle, correctCount = op.correctCount,
                    totalCount = op.totalCount, resultId = op.docId
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }

    private val _selectedSubjectId = MutableStateFlow("all")
    private val _activeLessonId = MutableStateFlow<String?>(null)
    private val _activeTab = MutableStateFlow(AppTab.HOME)
    private val _statusMessage = MutableStateFlow<String?>(null)
    private val _completedRoadmapSteps = MutableStateFlow(localStore?.getCompletedRoadmapSteps() ?: emptySet())
    private val _optionalLibraryReady = MutableStateFlow(com.example.data.catalog.OptionalLibrary1406.isBuilt)
    private val _curriculumDataFlow = MutableStateFlow(
        if (FlashcardAndQuizBank.isLessonsLoaded) {
            Triple(FlashcardAndQuizBank.allLessons, emptyList<FlashcardItem>(), emptyList<QuizQuestionItem>())
        } else {
            Triple(emptyList<ZeroLesson>(), emptyList<FlashcardItem>(), emptyList<QuizQuestionItem>())
        }
    )
    private val refreshSignals = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private fun scheduleAdaptiveRefresh() {
        refreshSignals.tryEmit(Unit)
    }

    // ---------- موتور تطبیقی (AdaptiveEngine) ----------
    // وضعیت تطبیقی جدا از KonkoorUiState نگه داشته می‌شود تا ترکیب سنگین
    // uiState دست نخورده بماند؛ صفحه‌های تطبیقی همین فلوها را جمع می‌کنند.
    // همه مقادیر از شواهد واقعی ساخته می‌شوند؛ نبود داده یعنی «داده کافی نیست»،
    // نه عدد ساختگی. زمان هر سؤال فعلاً در هیچ‌جای اپ اندازه‌گیری نمی‌شود، پس
    // همه تلاش‌های ثبت‌شده timeSpentSeconds = 0 دارند (یعنی «اندازه‌گیری نشده»؛
    // موتور اولین جواب درست هر مبحث را محتاطانه «شانسی» می‌شمارد — تسلط با
    // تکرار درستِ بیشتر همچنان به دست می‌آید).

    private val _adaptiveReviewQueue = MutableStateFlow<List<ReviewCardState>>(emptyList())
    /** صف مرور امروز (درهم‌آمیخته، اشتباه‌های پرتکرار اول). */
    val adaptiveReviewQueue: StateFlow<List<ReviewCardState>> = _adaptiveReviewQueue.asStateFlow()

    private val _adaptiveReviewCards = MutableStateFlow<List<ReviewCardState>>(emptyList())
    /** همه کارت‌های مرور (برای تشخیص «انجام‌شده امروز» در برنامه روز). */
    val adaptiveReviewCards: StateFlow<List<ReviewCardState>> = _adaptiveReviewCards.asStateFlow()

    private val _adaptiveDailyPlan = MutableStateFlow<DailyPlan?>(null)
    /** برنامه ذخیره‌شده امروز؛ `null` یعنی هنوز برای امروز برنامه‌ای ساخته نشده است. */
    val adaptiveDailyPlan: StateFlow<DailyPlan?> = _adaptiveDailyPlan.asStateFlow()

    private val _adaptiveReport = MutableStateFlow<ProgressReport.Report?>(null)
    /** گزارش پیشرفت؛ `null` یعنی هنوز محاسبه نشده است. */
    val adaptiveReport: StateFlow<ProgressReport.Report?> = _adaptiveReport.asStateFlow()

    private val _adaptiveExamAttempts = MutableStateFlow<List<ExamAttempt>>(emptyList())
    /** آزمون‌های ثبت‌شده (جدیدترین اول) — برای تشخیص «داده کافی» در گزارش. */
    val adaptiveExamAttempts: StateFlow<List<ExamAttempt>> = _adaptiveExamAttempts.asStateFlow()

    // ---------- تمرکز امروز (§۸) ----------

    private val _focusMinutesToday = MutableStateFlow(0)
    /** دقیقه‌های خالص تمرکز ثبت‌شده امروز (فقط ثانیه‌های واقعی). */
    val focusMinutesToday: StateFlow<Int> = _focusMinutesToday.asStateFlow()

    private val _focusSessionsToday = MutableStateFlow(0)
    /** تعداد جلسه‌های تمرکز ثبت‌شده امروز؛ صفر یعنی «داده کافی نیست». */
    val focusSessionsToday: StateFlow<Int> = _focusSessionsToday.asStateFlow()

    private val _focusInterruptionsToday = MutableStateFlow(0)
    /** تعداد وقفه‌های (مکث‌های) ثبت‌شده در جلسه‌های امروز. */
    val focusInterruptionsToday: StateFlow<Int> = _focusInterruptionsToday.asStateFlow()

    /** بازخوانی دقیقه‌ها/جلسه‌ها/وقفه‌های تمرکز امروز از فروشگاه جلسه‌ها. */
    private fun refreshFocusState() {
        val sessions = focusStore?.sessions?.value ?: emptyList()
        val today = StreakCalculator.todayEpochDay()
        val own = FocusSessionLogic.netFocusMinutes(sessions, today)
        _focusMinutesToday.value = own
        // one focus timer (Android 8+): the planner's focus sessions are today's study minutes; the larger count wins
        com.example.planner.bridge.PlannerLaunch.context()?.takeIf { com.example.planner.bridge.PlannerLaunch.available }?.let { c ->
            viewModelScope.launch {
                val p = com.example.planner.bridge.PlannerLaunch.plannerMinutesToday(c)
                if (p > _focusMinutesToday.value) _focusMinutesToday.value = maxOf(own, p)
            }
        }
        _focusSessionsToday.value = FocusSessionLogic.sessionsForDay(sessions, today).size
        _focusInterruptionsToday.value = FocusSessionLogic.interruptionsForDay(sessions, today)
    }

    // ---------- دستاوردها (§۱۰) ----------

    private val _achievements =
        MutableStateFlow(AchievementEvaluator.evaluate(AchievementEvidence()))

    /**
     * دستاوردها — همیشه از شواهد واقعی مشتق می‌شوند (درس کامل‌شده، روز
     * مطالعه، آزمون، جلسه تشخیص، جلسه تمرکز، کارت مرور، برنامه روز) و
     * جداگانه ذخیره نمی‌شوند؛ اگر شواهد پاک شوند، دستاورد هم می‌رود.
     * بدون موتور تطبیقی هم کار می‌کند (شواهد درس و تمرکز همیشه موجود‌اند).
     */
    val achievements: StateFlow<AchievementEvaluation> = _achievements.asStateFlow()

    /** بازخوانی دستاوردها از شواهد فعلی. */
    private fun refreshAchievements() {
        val state = uiState.value
        val engine = adaptiveEngine
        _achievements.value = AchievementEvaluator.evaluate(
            AchievementEvidence(
                completedLessonIds = state.lessonProgressMap.values
                    .filter { it.isCompleted }
                    .map { it.lessonId }
                    .toSet(),
                completedStudyDays = state.completedStudyDays,
                examAttempts = engine?.examAttempts?.value ?: emptyList(),
                diagnosticSessions = engine?.diagnosticSessions?.value ?: emptyList(),
                focusSessions = focusStore?.sessions?.value ?: emptyList(),
                reviewCards = engine?.reviewCards?.value ?: emptyList(),
                dailyPlans = engine?.dailyPlans?.value ?: emptyList(),
                todayEpochDay = StreakCalculator.todayEpochDay()
            )
        )
    }

    /** شواهد درس از وضعیت فعلی (فقط خواندنی؛ موتور هرگز درصد تسلط نمی‌سازد). */
    private fun lessonEvidenceOf(progress: CloudLessonProgress): LessonEvidence =
        LessonEvidence(
            lessonId = progress.lessonId,
            subjectId = progress.subjectId,
            isCompleted = progress.isCompleted,
            masteryPercent = progress.masteryPercent,
            updatedAtEpochDay = progress.updatedAt
                ?.let { StreakCalculator.epochDayFromMillis(it.seconds * 1000L) } ?: 0L
        )

    /**
     * وضعیت یک درس از همه شواهد موجود.
     * مینی‌چک: فقط تلاش‌های واقعی مینی‌چک همان درس (questionId با پیشوند
     * `minicheck:`) شمرده می‌شوند؛ اگر هیچ تلاشی نباشد، attempted=false است.
     * پیش‌نیاز مستقیم مدل نشده است (null) — زنجیره پیش‌نیاز درس‌ها هنوز در
     * موتور وارد نشده و حدس زده نمی‌شود.
     */
    fun adaptiveTopicStatus(lesson: ZeroLesson): TopicStatusResult {
        val engine = adaptiveEngine ?: return TopicStatusResult(
            TopicStatus.NOT_STARTED,
            EvidenceLevel.INSUFFICIENT,
            "موتور تطبیقی وصل نیست."
        )
        val progress = uiState.value.lessonProgressMap[lesson.id]
        val miniAttempts = engine.examAttempts.value
            .flatMap { it.questions }
            .filter { it.topicId == lesson.id && it.questionId == "minicheck:${lesson.id}" }
        return engine.topicStatus(
            topicId = lesson.id,
            lesson = progress?.let { lessonEvidenceOf(it) },
            prerequisiteStatus = null,
            miniCheckCorrect = miniAttempts.lastOrNull()?.isCorrect ?: false,
            miniCheckAttempted = miniAttempts.isNotEmpty()
        )
    }

    /** وضعیت مباحثی که شواهدی دارند (برای برنامه روز و گزارش). */
    private fun adaptiveTopicStatuses(): Map<String, TopicStatusResult> {
        val engine = adaptiveEngine ?: return emptyMap()
        val state = uiState.value
        val lessonsById = if (FlashcardAndQuizBank.isGlobalCatalog(state.allLessons)) {
            FlashcardAndQuizBank.lessonsById
        } else {
            state.allLessons.associateBy { it.id }
        }
        val topicsWithEvidence = HashSet<String>(state.lessonProgressMap.size + 16)
        state.lessonProgressMap.keys.forEach { topicsWithEvidence.add(it) }

        val attemptsByTopic = HashMap<String, MutableList<QuestionAttempt>>()
        val miniCheckLastByTopic = HashMap<String, Boolean>()
        for (exam in engine.examAttempts.value) {
            for (q in exam.questions) {
                topicsWithEvidence.add(q.topicId)
                attemptsByTopic.getOrPut(q.topicId) { ArrayList() }.add(q)
                if (q.questionId == "minicheck:${q.topicId}") {
                    miniCheckLastByTopic[q.topicId] = q.isCorrect
                }
            }
        }
        engine.diagnosticSessions.value.forEach { topicsWithEvidence.add(it.topicId) }
        val reviewByTopic = engine.reviewCards.value.associateBy { it.topicId }

        val result = HashMap<String, TopicStatusResult>(topicsWithEvidence.size)
        for (topicId in topicsWithEvidence) {
            if (lessonsById[topicId] == null) continue
            val progress = state.lessonProgressMap[topicId]
            val miniCorrect = miniCheckLastByTopic[topicId]
            result[topicId] = engine.topicStatusIndexed(
                topicId = topicId,
                lesson = progress?.let { lessonEvidenceOf(it) },
                attemptsForTopic = attemptsByTopic[topicId].orEmpty(),
                reviewState = reviewByTopic[topicId],
                prerequisiteStatus = null,
                miniCheckCorrect = miniCorrect ?: false,
                miniCheckAttempted = miniCorrect != null
            )
        }
        return result
    }

    private fun buildReportInput(today: Long): ProgressReport.ReportInput {
        val state = uiState.value
        // درس‌های «کتابخانهٔ اختیاری» در گزارش پیشرفت و درصدها شمرده نمی‌شوند.
        val coreProgress = state.lessonProgressMap.values.filter { !com.example.data.catalog.OptionalLibrary1406.isOptional(it.lessonId) }
        val evidenceList = coreProgress.map { lessonEvidenceOf(it) }
        val completedToday = coreProgress
            .filter { it.isCompleted }
            .filter { it.updatedAt?.let { ts -> StreakCalculator.epochDayFromMillis(ts.seconds * 1000L) } == today }
            .map { it.lessonId }
            .toSet()
        return ProgressReport.ReportInput(
            completedDays = state.completedStudyDays,
            lessonEvidence = evidenceList,
            topicStatuses = adaptiveTopicStatuses(),
            examAttempts = (adaptiveEngine?.examAttempts?.value ?: emptyList()).reversed(),
            reviewCards = adaptiveEngine?.reviewCards?.value ?: emptyList(),
            todayEpochDay = today,
            todaysPlan = adaptiveEngine?.todaysPlan(today),
            completedLessonIdsToday = completedToday,
            // دقیقه‌های خالص تمرکز امروز از فروشگاه جلسه‌ها (§۸)؛
            // `null` یعنی تایمر وصل نیست، صفر یعنی امروز هنوز جلسه‌ای ثبت نشده است.
            recordedFocusMinutesToday = focusStore?.netFocusMinutes(today),
            previousTopicStatuses = emptyMap()
        )
    }

    /** بازخوانی صف مرور، برنامه و گزارش از شواهد فعلی. */
    fun refreshAdaptiveState() {
        // یک گزارش خراب هرگز نباید برنامه را بکشد؛ خطا فقط ثبت می‌شود.
        runCatching { refreshAdaptiveStateUnsafe() }
            .onFailure { Log.w(TAG, "refreshAdaptiveState failed", it) }
    }

    private fun refreshAdaptiveStateUnsafe() {
        // تمرکز همیشه بازخوانی می‌شود، حتی وقتی موتور تطبیقی وصل نیست.
        refreshFocusState()
        // دستاوردها هم از شواهد درس و تمرکز ساخته می‌شوند و به موتور وابسته نیستند.
        refreshAchievements()
        val engine = adaptiveEngine ?: return
        val today = StreakCalculator.todayEpochDay()
        // one review system (Android 8+): textbook lessons are reviewed in the planner's «برنامه‌ی امروز», not listed here again
        _adaptiveReviewQueue.value = engine.todaysReviewQueue(MAX_ADAPTIVE_QUEUE_ITEMS, today).let { q ->
            com.example.planner.bridge.PlannerLaunch.context()?.let { c -> com.example.planner.bridge.PlannerReviewOwner.withoutPlannerLessons(c, q) } ?: q
        }
        _adaptiveReviewCards.value = engine.reviewCards.value
        _adaptiveDailyPlan.value = engine.todaysPlan(today)
        _adaptiveExamAttempts.value = engine.examAttempts.value
        _adaptiveReport.value = engine.progressReport(buildReportInput(today))
    }

    /**
     * ساخت و ذخیره برنامه امروز با دقیقه‌های در دسترس کاربر.
     * اگر برای امروز برنامه‌ای ساخته شده باشد، همان برگردانده می‌شود (برنامه
     * دوبار ساخته نمی‌شود).
     */
    fun buildAdaptiveDailyPlan(availableMinutes: Int): DailyPlan? {
        val engine = adaptiveEngine ?: return null
        val today = StreakCalculator.todayEpochDay()
        engine.todaysPlan(today)?.let { return it }
        val state = uiState.value
        val plan = engine.buildDailyPlan(
            AdaptivePlanner.PlanInput(
                lessons = state.allLessons,
                lessonEvidence = state.lessonProgressMap.values.associate { it.lessonId to lessonEvidenceOf(it) },
                topicStatuses = adaptiveTopicStatuses(),
                dueReviews = engine.reviewCards.value.filter {
                    it.nextReviewEpochDay <= today
                },
                availableMinutes = availableMinutes.coerceIn(0, 600),
                todayEpochDay = today
            )
        )
        engine.saveDailyPlan(plan)
        scheduleAdaptiveRefresh()
        return plan
    }

    /**
     * بازسازی برنامه بعد از روزهای ازدست‌رفته — بدون سرزنش.
     * آیتم‌های انجام‌نشده برنامه‌های گذشته به ابتدای صف امروز می‌آیند؛
     * آیتم‌های امروز که هنوز انجام نشده‌اند هم حفظ می‌شوند (وگرنه بازسازی،
     * برنامه امروز را با فقط آیتم‌های جاافتاده جایگزین می‌کرد)؛ آیتم‌هایی
     * که در سقف امروز جا نمی‌شوند، برگردانده می‌شوند (حذف نمی‌شوند).
     */
    fun replanAdaptiveAfterMissedDays(availableMinutes: Int): AdaptivePlanner.ReplannedDay? {
        val engine = adaptiveEngine ?: return null
        val today = StreakCalculator.todayEpochDay()
        fun isDone(item: DailyPlanItem): Boolean =
            uiState.value.lessonProgressMap[item.lessonId]?.isCompleted == true
        val missed = engine.dailyPlans.value
            .filter { it.dateEpochDay < today }
            .flatMap { it.items }
            .filterNot { isDone(it) }
        val todaysRemaining = engine.todaysPlan(today)?.items.orEmpty().filterNot { isDone(it) }
        val merged = (missed + todaysRemaining).distinctBy { it.lessonId + it.kind.name }
        val replanned = engine.replanAfterMissedDays(merged, availableMinutes.coerceIn(0, 600), today)
        engine.saveDailyPlan(replanned.plan)
        scheduleAdaptiveRefresh()
        return replanned
    }

    /** ثبت نتیجه مینی‌چک انتهای درس — فقط اولین پاسخ هر بار باز شدن درس. */
    fun recordMiniCheckAttempt(lesson: ZeroLesson, isCorrect: Boolean) {
        val engine = adaptiveEngine ?: return
        engine.recordQuestionAttempt(
            QuestionAttempt(
                questionId = "minicheck:${lesson.id}",
                topicId = lesson.id,
                subjectId = lesson.normalizedSubjectId(),
                level = QuestionLevel.CONCEPT,
                isCorrect = isCorrect,
                wasSkipped = false,
                timeSpentSeconds = 0,
                answeredAtEpochDay = StreakCalculator.todayEpochDay()
            )
        )
        scheduleAdaptiveRefresh()
    }

    /** ثبت نتیجه یک مرور (کارت صف مرور) — بلد بود / بلد نبود. */
    fun recordReviewAttempt(card: ReviewCardState, knewIt: Boolean) {
        val engine = adaptiveEngine ?: return
        engine.recordQuestionAttempt(
            QuestionAttempt(
                questionId = "review:${card.itemId}",
                topicId = card.topicId,
                subjectId = card.subjectId,
                level = QuestionLevel.CONCEPT,
                isCorrect = knewIt,
                wasSkipped = false,
                timeSpentSeconds = 0,
                answeredAtEpochDay = StreakCalculator.todayEpochDay()
            )
        )
        scheduleAdaptiveRefresh()
    }

    /** ثبت یک آزمون کامل با داده هر سؤال + مسیر تجمیعی موجود (بدون تغییر رفتار قبلی). */
    fun submitExamAttempt(attempt: ExamAttempt) {
        val correct = attempt.questions.count { it.isCorrect }
        // مسیر تجمیعی موجود دقیقاً مثل قبل حفظ می‌شود.
        localStore?.recordExamResult(
            subjectId = attempt.subjectId,
            subjectTitle = attempt.title,
            correctCount = correct,
            totalCount = attempt.questions.size
        )
        launchCloudWrite(
            PendingCloudWrite(
                kind = CloudWriteKind.RECORD_EXAM,
                subjectId = attempt.subjectId,
                subjectTitle = attempt.title,
                correctCount = correct,
                totalCount = attempt.questions.size,
                docId = PendingCloudWrite.newDocId("exam_")
            )
        )
        adaptiveEngine?.recordExamResult(attempt)
        scheduleAdaptiveRefresh()
    }

    /** ثبت نتیجه یک جلسه تشخیصی. */
    fun recordDiagnosticSession(session: DiagnosticSession) {
        adaptiveEngine?.recordDiagnosticSession(session)
        scheduleAdaptiveRefresh()
    }

    /** سؤال تشخیصی بعدی برای یک مبحث (از روی پاسخ‌های تا اینجا). */
    fun adaptiveNextDiagnosticQuestion(
        bank: List<DiagnosticEngine.DiagnosticQuestionItem>,
        answersSoFar: List<QuestionAttempt>
    ): DiagnosticEngine.DiagnosticQuestionItem? =
        adaptiveEngine?.nextDiagnosticQuestion(bank, answersSoFar)

    /** نتیجه یک جلسه تشخیصی (null یعنی موتور وصل نیست). */
    fun adaptiveConcludeDiagnostic(
        topicId: String,
        subjectId: String,
        answers: List<QuestionAttempt>,
        bank: List<DiagnosticEngine.DiagnosticQuestionItem>,
        lessonId: String
    ): DiagnosticEngine.DiagnosticResult? =
        adaptiveEngine?.concludeDiagnostic(topicId, subjectId, answers, bank, lessonId)

    /**
     * ثبت یک پاسخ تشخیصی به‌عنوان تلاش واقعی — تا شواهدش در وضعیت مبحث
     * و کارت مرور همان مبحث دیده شود (جلسه کامل جداگانه ذخیره می‌شود).
     */
    fun recordDiagnosticAnswer(attempt: QuestionAttempt) {
        adaptiveEngine?.recordQuestionAttempt(attempt)
        scheduleAdaptiveRefresh()
    }

    private val practiceBankRequested = java.util.concurrent.atomic.AtomicBoolean(false)

    /**
     * بارگذاری فلش‌کارت‌ها و بانک سؤال (۶۵۰۰+ سؤال) روی Dispatchers.Default؛
     * فقط یک بار اجرا می‌شود (اگر کاربر زودتر وارد تمرین/آزمون شود فوراً شروع می‌شود وگرنه
     * پس از بالا آمدن آرام صفحهٔ اول در پس‌زمینه آماده می‌شود).
     */
    fun ensurePracticeBankLoaded() {
        val current = _curriculumDataFlow.value
        if (current.second.isNotEmpty() || current.third.isNotEmpty()) return
        if (!practiceBankRequested.compareAndSet(false, true)) return
        viewModelScope.launch(Dispatchers.Default) {
            val loaded = runCatching {
                val lessons = FlashcardAndQuizBank.awaitCatalog()
                val cards = FlashcardAndQuizBank.flashcards.also { FlashcardAndQuizBank.flashcardsBySubject }
                val quizzes = FlashcardAndQuizBank.quizQuestions.also { FlashcardAndQuizBank.quizQuestionsBySubject }
                Triple(lessons, cards, quizzes)
            }.onFailure {
                practiceBankRequested.set(false)
                Log.w(TAG, "Flashcards/quizzes load failed", it)
            }.getOrNull()
            if (loaded != null) {
                _curriculumDataFlow.value = loaded
            }
        }
    }

    init {
        viewModelScope.launch(Dispatchers.Default) {
            refreshSignals.collect {
                refreshAdaptiveState()
            }
        }
        viewModelScope.launch(Dispatchers.Default) {
            // بارگذاری برنامه درسی هرگز نباید برنامه را بکشد؛ اگر درسی خراب
            // باشد، برنامه با فهرست خالی بالا می‌آید و خطا ثبت می‌شود.
            // fast-startup: اول به اولین قاب اجازه بده رسم شود (MainActivity پس از اولین فریم
            // warmUpAsync را صدا می‌زند)؛ این‌جا فقط پس از کمی مکث به‌عنوان پشتیبان بیدارش می‌کنیم.
            val lessons = runCatching {
                if (!FlashcardAndQuizBank.isLessonsLoaded) {
                    kotlinx.coroutines.delay(450)
                    FlashcardAndQuizBank.warmUpAsync()
                }
                FlashcardAndQuizBank.awaitCatalog()
            }.onFailure { Log.w(TAG, "Curriculum lessons load failed", it) }
                .getOrDefault(emptyList())
            if (lessons.isNotEmpty()) {
                // اول فهرست درس‌ها را به صفحهٔ «امروز» تحویل بده تا UI روان و بی‌توقف بالا بیاید.
                _curriculumDataFlow.value = Triple(lessons, emptyList(), emptyList())
            }
            refreshAdaptiveState()
            if (lessons.isNotEmpty()) {
                // فقط کش‌های بسیار سبک صفحهٔ اصلی و درس‌ها گرم می‌شوند؛
                // بانک سؤال/فلش‌کارت، واژه‌نامهٔ کل درس‌ها و حفظی‌ها دقیقاً هنگام باز شدن صفحهٔ مربوط ساخته می‌شوند
                // تا در شروع برنامه CPU و رم درگیر و باعث هنگ/لگ نشوند.
                kotlinx.coroutines.delay(600)
                runCatching { FlashcardAndQuizBank.onWarmUpThread { com.example.ui.calm.warmUiCaches(lessons) } }
                    .onFailure { Log.w(TAG, "UI cache warm-up failed", it) }
            }
            // کتابخانهٔ اختیاری همچنان در صفحهٔ درس‌ها دیده می‌شود و فقط هنگام باز شدن ساخته می‌شود (صرفه‌جویی رم در شروع).
        }
        // جلسه‌های تمرکز (§۸): هر جلسه تازه ثبت‌شده، فلوهای تمرکز و گزارش را
        // زنده به‌روز می‌کند؛ بدون فروشگاه، این اشتراک اصلاً ساخته نمی‌شود.
        focusStore?.let { store ->
            viewModelScope.launch(Dispatchers.Default) {
                store.sessions.collect { scheduleAdaptiveRefresh() }
            }
        }
        _cloudSession.value?.let { seedCloudRoadmapIfNeeded(it) }
    }

    // Each flow below observes a single bounded page via observe*Page (limit + 1 lookahead, server orderBy).
    // Older pages load ONLY on explicit demand via loadMore*(). When a collection exceeds its first page,
    // lightweight server-side count() aggregations keep summary totals accurate without reading all documents.
    private fun refreshCloudCountsIfNeeded(
        session: CloudSession,
        needLessons: Boolean = _hasMoreLessonProgress.value,
        needFlashcards: Boolean = _hasMoreFlashcards.value,
        needExams: Boolean = _hasMoreExamResults.value
    ) {
        if (!needLessons && !needFlashcards && !needExams) return
        val key = "${session.userId}:$needLessons:$needFlashcards:$needExams"
        if (countsFetchedKey == key) return
        countsFetchedKey = key
        viewModelScope.launch {
            val counts = session.repository.countUserStats(
                userId = session.userId,
                includeLessons = needLessons,
                includeFlashcards = needFlashcards,
                includeExams = needExams
            ).getOrNull() ?: return@launch
            if (_cloudSession.value?.userId != session.userId) return@launch
            val cur = _cloudCounts.value
            _cloudCounts.value = CloudUserCounts(
                completedLessons = counts.completedLessons ?: cur.completedLessons,
                bookmarkedLessons = counts.bookmarkedLessons ?: cur.bookmarkedLessons,
                masteredFlashcards = counts.masteredFlashcards ?: cur.masteredFlashcards,
                examResults = counts.examResults ?: cur.examResults
            )
        }
    }

    fun loadMoreLessonProgress() {
        val session = _cloudSession.value ?: return
        val cursor = lessonsCursor ?: return
        viewModelScope.launch {
            val page = session.repository.fetchLessonProgressPage(session.userId, cursor).getOrNull() ?: return@launch
            if (_cloudSession.value?.userId != session.userId) return@launch
            val existingIds = _extraLessonProgress.value.map { it.lessonId }.toHashSet()
            _extraLessonProgress.value = _extraLessonProgress.value + page.items.filterNot { it.lessonId in existingIds }
            lessonsCursor = page.lastCursor
            lessonsPagedUser = session.userId
            _hasMoreLessonProgress.value = page.hasMore
        }
    }

    fun loadMoreFlashcards() {
        val session = _cloudSession.value ?: return
        val cursor = flashcardsCursor ?: return
        viewModelScope.launch {
            val page = session.repository.fetchFlashcardsPage(session.userId, cursor).getOrNull() ?: return@launch
            if (_cloudSession.value?.userId != session.userId) return@launch
            val existingIds = _extraFlashcardProgress.value.map { it.cardId }.toHashSet()
            _extraFlashcardProgress.value = _extraFlashcardProgress.value + page.items.filterNot { it.cardId in existingIds }
            flashcardsCursor = page.lastCursor
            flashcardsPagedUser = session.userId
            _hasMoreFlashcards.value = page.hasMore
        }
    }

    fun loadMoreStudyTasks() {
        val session = _cloudSession.value ?: return
        val cursor = studyTasksCursor ?: return
        viewModelScope.launch {
            val page = session.repository.fetchStudyTasksPage(session.userId, cursor).getOrNull() ?: return@launch
            if (_cloudSession.value?.userId != session.userId) return@launch
            val existingIds = _extraStudyTasks.value.map { it.id }.toSet()
            _extraStudyTasks.value = _extraStudyTasks.value + page.items.filterNot { it.id in existingIds }
            studyTasksCursor = page.lastCursor
            studyTasksPagedUser = session.userId
            _hasMoreStudyTasks.value = page.hasMore
        }
    }

    fun loadMoreExamResults() {
        val session = _cloudSession.value ?: return
        val cursor = examResultsCursor ?: return
        viewModelScope.launch {
            val page = session.repository.fetchExamResultsPage(session.userId, cursor).getOrNull() ?: return@launch
            if (_cloudSession.value?.userId != session.userId) return@launch
            val existingIds = _extraExamResults.value.map { it.id }.toSet()
            _extraExamResults.value = _extraExamResults.value + page.items.filterNot { it.id in existingIds }
            examResultsCursor = page.lastCursor
            examResultsPagedUser = session.userId
            _hasMoreExamResults.value = page.hasMore
        }
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val lessonProgressFlow: Flow<List<CloudLessonProgress>> =
        cloudSession.flatMapLatest { session ->
            if (session != null) {
                combine(
                    session.repository.observeLessonProgressPage(session.userId)
                        .onEach { page ->
                            if (lessonsPagedUser != session.userId) {
                                lessonsCursor = page.lastCursor
                                _hasMoreLessonProgress.value = page.hasMore
                            }
                            if (page.hasMore) refreshCloudCountsIfNeeded(session, needLessons = true)
                        }
                        .map { it.items }
                        .onStart { emit(localStore?.lessonProgress?.value ?: emptyList()) }
                        .catch { e ->
                            if (e is CancellationException) throw e
                            Log.w(TAG, "Error observing lesson_progress", e)
                            emit(localStore?.lessonProgress?.value ?: emptyList())
                        },
                    _extraLessonProgress
                ) { live, extra ->
                    if (extra.isEmpty()) live
                    else {
                        val liveIds = live.map { it.lessonId }.toHashSet()
                        live + extra.filterNot { it.lessonId in liveIds }
                    }
                }
            } else {
                localStore?.lessonProgress ?: flowOf(emptyList())
            }
        }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val flashcardProgressFlow: Flow<List<CloudFlashcardProgress>> =
        cloudSession.flatMapLatest { session ->
            if (session != null) {
                combine(
                    session.repository.observeFlashcardProgressPage(session.userId)
                        .onEach { page ->
                            if (flashcardsPagedUser != session.userId) {
                                flashcardsCursor = page.lastCursor
                                _hasMoreFlashcards.value = page.hasMore
                            }
                            if (page.hasMore) refreshCloudCountsIfNeeded(session, needFlashcards = true)
                        }
                        .map { it.items }
                        .onStart { emit(localStore?.flashcardProgress?.value ?: emptyList()) }
                        .catch { e ->
                            if (e is CancellationException) throw e
                            Log.w(TAG, "Error observing flashcards", e)
                            emit(localStore?.flashcardProgress?.value ?: emptyList())
                        },
                    _extraFlashcardProgress
                ) { live, extra ->
                    if (extra.isEmpty()) live
                    else {
                        val liveIds = live.map { it.cardId }.toHashSet()
                        live + extra.filterNot { it.cardId in liveIds }
                    }
                }
            } else {
                localStore?.flashcardProgress ?: flowOf(emptyList())
            }
        }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val studyTasksFlow: Flow<List<CloudStudyTask>> =
        cloudSession.flatMapLatest { session ->
            if (session != null) {
                combine(
                    session.repository.observeStudyTasksPage(session.userId)
                        .onEach { page ->
                            if (studyTasksPagedUser != session.userId) {
                                studyTasksCursor = page.lastCursor
                                _hasMoreStudyTasks.value = page.hasMore
                            }
                        }
                        .map { it.items }
                        .onStart { emit(localStore?.studyTasks?.value ?: emptyList()) }
                        .catch { e ->
                            if (e is CancellationException) throw e
                            Log.w(TAG, "Error observing study_tasks", e)
                            emit(localStore?.studyTasks?.value ?: emptyList())
                        },
                    _extraStudyTasks
                ) { live, extra ->
                    if (extra.isEmpty()) live
                    else {
                        val liveIds = live.map { it.id }.toHashSet()
                        live + extra.filterNot { it.id in liveIds }
                    }
                }
            } else {
                localStore?.studyTasks ?: flowOf(emptyList())
            }
        }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val examResultsFlow: Flow<List<CloudExamResult>> =
        cloudSession.flatMapLatest { session ->
            if (session != null) {
                combine(
                    session.repository.observeExamResultsPage(session.userId)
                        .onEach { page ->
                            if (examResultsPagedUser != session.userId) {
                                examResultsCursor = page.lastCursor
                                _hasMoreExamResults.value = page.hasMore
                            }
                            if (page.hasMore) refreshCloudCountsIfNeeded(session, needExams = true)
                        }
                        .map { it.items }
                        .onStart { emit(localStore?.examResults?.value ?: emptyList()) }
                        .catch { e ->
                            if (e is CancellationException) throw e
                            Log.w(TAG, "Error observing exam_results", e)
                            emit(localStore?.examResults?.value ?: emptyList())
                        },
                    _extraExamResults
                ) { live, extra ->
                    if (extra.isEmpty()) live
                    else {
                        val liveIds = live.map { it.id }.toHashSet()
                        live + extra.filterNot { it.id in liveIds }
                    }
                }
            } else {
                localStore?.examResults ?: flowOf(emptyList())
            }
        }

    private val completedDaysFlow: Flow<Set<Long>> =
        localStore?.completedDays ?: flowOf(emptySet())

    private data class IntermediateState(
        val lessons: List<CloudLessonProgress>,
        val cards: List<CloudFlashcardProgress>,
        val tasks: List<CloudStudyTask>,
        val exams: List<CloudExamResult>,
        val completedDays: Set<Long>
    )

    private val intermediateFlow = combine(
        lessonProgressFlow,
        flashcardProgressFlow,
        studyTasksFlow,
        examResultsFlow,
        completedDaysFlow
    ) { lessons, cards, tasks, exams, completedDays ->
        IntermediateState(lessons, cards, tasks, exams, completedDays)
    }

    // NOTE (dead grade filter removed): KonkoorUiState used to carry a
    // selectedGradeFilter (Int) fed by _selectedGradeFilter, with
    // selectGradeFilter()/selectSubjectAndGrade() writers and onSelectGradeFilter /
    // onSelectSubjectAndGrade callbacks plumbed from MainActivity into
    // HomeDashboardScreen. No composable ever read uiState.selectedGradeFilter and
    // HomeDashboardScreen never invoked either callback, so the whole filter was
    // write-only state: selecting a grade changed nothing on screen. Removed
    // entirely (state, writers, callbacks) — behaviour-preserving.
    private data class ProcessedUserData(
        val lessonProgressMap: Map<String, CloudLessonProgress>,
        val completedStudyDays: Set<Long>,
        val flashcardProgressMap: Map<String, CloudFlashcardProgress>,
        val studyTasks: List<CloudStudyTask>,
        val examResults: List<CloudExamResult>
    )

    private val processedDataFlow: Flow<ProcessedUserData> = intermediateFlow
        .map { state ->
            val sortedTasks = state.tasks.sortedWith(
                compareBy<CloudStudyTask> { it.isCompleted }
                    .thenByDescending { it.createdAt?.seconds ?: 0L }
            )
            val sortedExams = state.exams.sortedByDescending { it.createdAt?.seconds ?: 0L }
            val studyDaysFromProgress = state.lessons
                .asSequence()
                .filter { it.isCompleted }
                .mapNotNull { it.updatedAt }
                .map { StreakCalculator.epochDayFromMillis(it.seconds * 1000L) }
                .toSet()
            ProcessedUserData(
                lessonProgressMap = com.example.data.LessonIdAliases.remapProgress(state.lessons),
                completedStudyDays = state.completedDays + studyDaysFromProgress,
                flashcardProgressMap = state.cards.associateBy { it.cardId },
                studyTasks = sortedTasks,
                examResults = sortedExams
            )
        }
        .flowOn(Dispatchers.Default)

    private data class BaseUiSettings(
        val sub: String,
        val lesson: String?,
        val tab: AppTab,
        val msg: String?
    )

    private val baseUiSettingsFlow = combine(
        _selectedSubjectId,
        _activeLessonId,
        _activeTab,
        _statusMessage
    ) { sub, lesson, tab, msg ->
        BaseUiSettings(sub, lesson, tab, msg)
    }

    private val paginationFlagsFlow = combine(
        _hasMoreLessonProgress,
        _hasMoreFlashcards,
        _hasMoreStudyTasks,
        _hasMoreExamResults,
        _cloudCounts
    ) { moreLessons, moreCards, moreTasks, moreExams, counts ->
        PaginationAndCounts(moreLessons, moreCards, moreTasks, moreExams, counts)
    }

    private data class PaginationAndCounts(
        val hasMoreLessons: Boolean,
        val hasMoreFlashcards: Boolean,
        val hasMoreStudyTasks: Boolean,
        val hasMoreExamResults: Boolean,
        val counts: CloudUserCounts
    )

    private val uiSettingsFlow = combine(
        baseUiSettingsFlow,
        _completedRoadmapSteps,
        paginationFlagsFlow
    ) { base, steps, paging ->
        UiSettingsAndPagination(
            selectedSubject = base.sub,
            activeLesson = base.lesson,
            tab = base.tab,
            msg = base.msg,
            roadmapSteps = steps,
            paging = paging
        )
    }

    private data class UiSettingsAndPagination(
        val selectedSubject: String,
        val activeLesson: String?,
        val tab: AppTab,
        val msg: String?,
        val roadmapSteps: Set<String>,
        val paging: PaginationAndCounts
    )

    val uiState: StateFlow<KonkoorUiState> = combine(
        processedDataFlow,
        uiSettingsFlow,
        _curriculumDataFlow,
        _optionalLibraryReady
    ) { data, settings, curriculum, optionalReady ->
        KonkoorUiState(
            lessonProgressMap = data.lessonProgressMap,
            completedStudyDays = data.completedStudyDays,
            flashcardProgressMap = data.flashcardProgressMap,
            studyTasks = data.studyTasks,
            examResults = data.examResults,
            hasMoreLessonProgress = settings.paging.hasMoreLessons,
            hasMoreFlashcards = settings.paging.hasMoreFlashcards,
            hasMoreStudyTasks = settings.paging.hasMoreStudyTasks,
            hasMoreExamResults = settings.paging.hasMoreExamResults,
            cloudCounts = settings.paging.counts,
            selectedSubjectId = settings.selectedSubject,
            activeLessonId = settings.activeLesson,
            activeTab = settings.tab,
            statusMessage = settings.msg,
            completedRoadmapSteps = settings.roadmapSteps,
            allLessons = curriculum.first,
            allFlashcards = curriculum.second,
            allQuizQuestions = curriculum.third,
            optionalLibraryReady = optionalReady
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = KonkoorUiState(
            allLessons = _curriculumDataFlow.value.first
        )
    )

    fun toggleRoadmapStep(stepId: String) {
        val current = _completedRoadmapSteps.value
        val isNowCompleted = !current.contains(stepId)
        localStore?.setRoadmapStepCompleted(stepId, isNowCompleted)
        _completedRoadmapSteps.value = localStore?.getCompletedRoadmapSteps()
            ?: (if (isNowCompleted) current + stepId else current - stepId)
    }

    fun selectTab(tab: AppTab) {
        if (tab == AppTab.SETTINGS) {
            _activeLessonId.value = null
        }
        _activeTab.value = tab
    }

    fun selectSubject(subjectId: String, navigateToLessons: Boolean = false) {
        _selectedSubjectId.value = subjectId
        if (navigateToLessons) {
            _activeTab.value = AppTab.LESSONS
        }
    }

    fun openLesson(lessonId: String?) {
        _activeLessonId.value = lessonId
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun showMessage(message: String) {
        _statusMessage.value = message
    }

    fun saveLessonState(
        lesson: ZeroLesson,
        isCompleted: Boolean,
        isBookmarked: Boolean,
        userNote: String,
        masteryPercent: Int
    ) {
        // v58.1: was it complete before? unticking «تمام شد» also reaches the planner (it takes back what it added)
        val wasCompleted = uiState.value.lessonProgressMap[lesson.id]?.isCompleted == true
        localStore?.saveLessonProgress(
            lessonId = lesson.id,
            subjectId = lesson.subjectId,
            isCompleted = isCompleted,
            isBookmarked = isBookmarked,
            userNote = userNote,
            masteryPercent = masteryPercent
        )
        launchCloudWrite(
            PendingCloudWrite(
                kind = CloudWriteKind.SAVE_LESSON,
                lessonId = lesson.id,
                subjectId = lesson.subjectId,
                isCompleted = isCompleted,
                isBookmarked = isBookmarked,
                userNote = userNote,
                masteryPercent = masteryPercent
            )
        )
        // تکمیل درس به‌تنهایی «تلاش سؤال» نیست؛ هیچ تلاشی ساخته نمی‌شود،
        // فقط وضعیت تطبیقی با شواهد تازه در پس‌زمینه بازخوانی می‌شود.
        scheduleAdaptiveRefresh()
        // merge: a lesson finished here closes / credits the matching Konkur planner sessions right away (not only on onStop)
        if (isCompleted || wasCompleted) com.example.planner.bridge.PlannerLaunch.onProgressMaybeChanged()
        _statusMessage.value = if (isCompleted) "درس با موفقیت تکمیل و ذخیره شد!" else "یادداشت و وضعیت درس ذخیره شد."
    }

    /**
     * Merge (Konkur planner → app): the student logged this lesson's textbook reading as done in the planner. Completes it
     * here exactly like the lesson screen does (local + cloud + adaptive refresh), keeping bookmark / note / mastery, and
     * never un-completes. Called on the main thread by PlannerProgressHub. No toast: the student acted in the planner.
     */
    fun applyPlannerLessonDone(lesson: ZeroLesson) {
        val current = uiState.value.lessonProgressMap[lesson.id]
        if (current?.isCompleted == true) return
        val note = current?.userNote ?: ""
        val mastery = current?.masteryPercent ?: 0
        val bookmarked = current?.isBookmarked ?: false
        localStore?.saveLessonProgress(lesson.id, lesson.subjectId, true, bookmarked, note, mastery)
        launchCloudWrite(
            PendingCloudWrite(
                kind = CloudWriteKind.SAVE_LESSON,
                lessonId = lesson.id,
                subjectId = lesson.subjectId,
                isCompleted = true,
                isBookmarked = bookmarked,
                userNote = note,
                masteryPercent = mastery
            )
        )
        scheduleAdaptiveRefresh()
    }

    /** Speed (planner bridge): the live stores this screen already holds, so the planner reads them instead of parsing the JSON files again. */
    internal fun plannerLiveStore(): LocalKonkoorStore? = localStore
    internal fun plannerLiveEngine(): AdaptiveEngine? = adaptiveEngine

    /** Merge (Konkur planner → app): a planner review of [lessonId] moves this lesson's review box once (see AdaptiveEngine.recordPlannerReview). */
    fun applyPlannerReview(lessonId: String) {
        val moved = adaptiveEngine?.recordPlannerReview(lessonId) ?: false
        if (moved) scheduleAdaptiveRefresh()
    }

    /** Merge (Konkur planner → app): a planner test block logged with answers becomes one of this app's test results. */
    fun recordPlannerTestResult(subjectId: String, title: String, correct: Int, total: Int) {
        if (total <= 0) return
        localStore?.recordExamResult(subjectId = subjectId, subjectTitle = title, correctCount = correct, totalCount = total)
        launchCloudWrite(
            PendingCloudWrite(
                kind = CloudWriteKind.RECORD_EXAM,
                subjectId = subjectId,
                subjectTitle = title,
                correctCount = correct,
                totalCount = total,
                docId = PendingCloudWrite.newDocId("exam_")
            )
        )
        scheduleAdaptiveRefresh()
    }

    fun toggleBookmark(lesson: ZeroLesson) {
        val current = uiState.value.lessonProgressMap[lesson.id]
        val newBookmarked = !(current?.isBookmarked ?: false)
        val isDone = current?.isCompleted ?: false
        val note = current?.userNote ?: ""
        val mastery = current?.masteryPercent ?: 0

        localStore?.saveLessonProgress(
            lessonId = lesson.id,
            subjectId = lesson.subjectId,
            isCompleted = isDone,
            isBookmarked = newBookmarked,
            userNote = note,
            masteryPercent = mastery
        )
        launchCloudWrite(
            PendingCloudWrite(
                kind = CloudWriteKind.SAVE_LESSON,
                lessonId = lesson.id,
                subjectId = lesson.subjectId,
                isCompleted = isDone,
                isBookmarked = newBookmarked,
                userNote = note,
                masteryPercent = mastery
            )
        )
        _statusMessage.value = if (newBookmarked) "درس به نشان‌شده‌ها و علاقه‌مندی‌ها افزوده شد ⭐" else "درس از نشان‌شده‌ها حذف شد."
    }

    fun answerFlashcard(card: FlashcardItem, knewIt: Boolean) {
        val current = uiState.value.flashcardProgressMap[card.id]
        val currentBox = current?.leitnerBox ?: 1
        val currentReviews = current?.reviewCount ?: 0
        val nextBox = if (knewIt) (currentBox + 1).coerceAtMost(5) else 1

        localStore?.updateFlashcardBox(
            cardId = card.id,
            subjectId = card.subjectId,
            newBox = nextBox,
            currentReviews = currentReviews
        )
        launchCloudWrite(
            PendingCloudWrite(
                kind = CloudWriteKind.UPDATE_FLASHCARD,
                cardId = card.id,
                subjectId = card.subjectId,
                newBox = nextBox,
                currentReviews = currentReviews
            )
        )
        // ثبت تلاش واقعی فلش‌کارت در موتور تطبیقی (مبحث = درس فلش‌کارت؛
        // زمان اندازه‌گیری نشده است، پس 0 می‌ماند).
        adaptiveEngine?.recordQuestionAttempt(
            QuestionAttempt(
                questionId = "flashcard:${card.id}",
                topicId = card.subjectId,
                subjectId = card.subjectId,
                level = QuestionLevel.CONCEPT,
                isCorrect = knewIt,
                wasSkipped = false,
                timeSpentSeconds = 0,
                answeredAtEpochDay = StreakCalculator.todayEpochDay()
            )
        )
        scheduleAdaptiveRefresh()
    }

    fun addStudyTask(title: String, subjectId: String, stageTag: String, durationMinutes: Int) {
        if (title.isBlank()) return
        localStore?.createStudyTask(
            title = title.trim(),
            subjectId = subjectId,
            stageTag = stageTag,
            durationMinutes = durationMinutes
        )
        launchCloudWrite(
            PendingCloudWrite(
                kind = CloudWriteKind.CREATE_TASK,
                title = title.trim(),
                subjectId = subjectId,
                stageTag = stageTag,
                durationMinutes = durationMinutes,
                docId = PendingCloudWrite.newDocId("task_")
            )
        )
    }

    fun toggleStudyTask(task: CloudStudyTask) {
        if (task.id.isBlank()) return
        localStore?.toggleStudyTask(task.id, task.isCompleted)
        launchCloudWrite(PendingCloudWrite(kind = CloudWriteKind.TOGGLE_TASK, docId = task.id, isCompleted = task.isCompleted))
    }

    fun deleteStudyTask(taskId: String) {
        if (taskId.isBlank()) return
        localStore?.deleteStudyTask(taskId)
        _extraStudyTasks.value = _extraStudyTasks.value.filterNot { it.id == taskId }
        launchCloudWrite(PendingCloudWrite(kind = CloudWriteKind.DELETE_TASK, docId = taskId))
    }

    fun clearCompletedStudyTasks() {
        val completedIds = uiState.value.studyTasks.filter { it.isCompleted && it.id.isNotBlank() }.map { it.id }
        if (completedIds.isEmpty()) return
        localStore?.deleteCompletedStudyTasks()
        _extraStudyTasks.value = _extraStudyTasks.value.filterNot { it.isCompleted }
        val session = _cloudSession.value ?: return
        viewModelScope.launch {
            session.repository.batchDeleteStudyTasks(completedIds)
                .onFailure { Log.w(TAG, "Batch delete completed study tasks failed", it) }
        }
    }

    fun submitExamResult(subjectId: String, subjectTitle: String, correctCount: Int, totalCount: Int) {
        localStore?.recordExamResult(
            subjectId = subjectId,
            subjectTitle = subjectTitle,
            correctCount = correctCount,
            totalCount = totalCount
        )
        launchCloudWrite(
            PendingCloudWrite(
                kind = CloudWriteKind.RECORD_EXAM,
                subjectId = subjectId,
                subjectTitle = subjectTitle,
                correctCount = correctCount,
                totalCount = totalCount,
                docId = PendingCloudWrite.newDocId("exam_")
            )
        )
        // نتیجه تجمیعی، داده هر سؤال ندارد؛ در موتور ثبت نمی‌شود (ثبت آن
        // با سؤال‌های ساختگی، تحلیل را آلوده می‌کرد). فقط گزارش بازخوانی می‌شود.
        scheduleAdaptiveRefresh()
    }

    // Last in the class body so every property above is initialised before the first replay.
    init {
        flushCloudOutbox()
    }

    private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

    private companion object {
        const val TAG = "KonkoorVM"

        /** سقف نمایش صف مرور امروز در ViewModel. */
        const val MAX_ADAPTIVE_QUEUE_ITEMS = 50

        /** اگر تا این مدت کسی گرم‌کنندهٔ فهرست را شروع نکرد، ViewModel خودش شروعش می‌کند. */
        const val WARMUP_KICK_DELAY_MS = 3500L
    }
}
