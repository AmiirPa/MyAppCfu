package com.example.justplanner.viewmodel

import android.app.Application
import android.os.SystemClock
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.justplanner.data.AiTutorRepository
import com.example.justplanner.data.AppPreferencesState
import com.example.justplanner.data.AppPreferencesStore
import com.example.justplanner.data.BookLocation
import com.example.justplanner.data.CurriculumCatalog
import com.example.justplanner.data.PlannerEngine
import com.example.justplanner.data.PlanningMode
import com.example.justplanner.data.SoldierLocation
import com.example.justplanner.data.StudentLevel
import com.example.justplanner.data.StudyRepository
import com.example.justplanner.model.DailyStudyTask
import com.example.justplanner.model.QuizQuestion
import com.example.justplanner.model.QuizResult
import com.example.justplanner.model.StudySession
import com.example.justplanner.model.TopicProgress
import com.example.justplanner.model.UiState
import com.example.justplanner.model.UserProfile
import com.example.justplanner.notifications.StudyAudioEngine
import com.example.justplanner.notifications.StudyNotificationManager
import com.example.justplanner.util.JalaliCalendar
import com.example.justplanner.util.PersianUtils
import com.example.justplanner.widget.WidgetProviders
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "StudyViewModel"

sealed interface AiGenerationState<out T> {
    data object Idle : AiGenerationState<Nothing>
    data object Loading : AiGenerationState<Nothing>
    data class Success<T>(val data: T) : AiGenerationState<T>
    data class Error(val message: String) : AiGenerationState<Nothing>
}

data class TimerUiState(
    val running: Boolean = false,
    val isBreakPhase: Boolean = false,
    val selectedMinutes: Int = 40,
    val secondsRemaining: Int = 40 * 60,
    val subjectId: String = "math_zero",
    val subjectTitle: String = "ریاضی و آمار دهم",
    val focusShieldActive: Boolean = false
)

class StudyViewModel(
    private val app: Application,
    private val studyRepository: StudyRepository,
    private val aiTutorRepository: AiTutorRepository,
    val prefsStore: AppPreferencesStore,
    private val currentUserId: String,
    private val initialDisplayName: String?
) : ViewModel() {

    val todayKey: String = studyRepository.todayDateKey()

    private val _selectedDateKey = MutableStateFlow(todayKey)
    val selectedDateKey: StateFlow<String> = _selectedDateKey.asStateFlow()

    private val _metaVersion = MutableStateFlow(0)
    val metaVersion: StateFlow<Int> = _metaVersion.asStateFlow()

    val profileState: StateFlow<UiState<UserProfile?>> = studyRepository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { emitFirestoreError("خطا در بارگذاری پروفایل", it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val topicProgressState: StateFlow<UiState<Map<String, TopicProgress>>> =
        studyRepository.observeTopicProgress(currentUserId)
            .map<List<TopicProgress>, UiState<Map<String, TopicProgress>>> { list ->
                UiState.Success(list.associateBy { it.topicId })
            }
            .catch { emitFirestoreError("خطا در بارگذاری پیشرفت مرورها", it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _localStatusOverrides = MutableStateFlow<Map<String, String>>(emptyMap())

    val dailyTasksState: StateFlow<UiState<List<DailyStudyTask>>> =
        kotlinx.coroutines.flow.combine(
            studyRepository.observeDailyTasks(currentUserId),
            _localStatusOverrides
        ) { list, overrides ->
            val merged = list.map { task ->
                val localStatus = overrides[task.id] ?: prefsStore.getLocalTaskStatusOverride(task.id)
                if (localStatus != null && localStatus in setOf("not_read", "partial", "done")) {
                    task.copy(
                        studyStatus = localStatus,
                        completed = (localStatus == "done")
                    )
                } else {
                    task
                }
            }
            val sorted = merged.sortedWith(
                compareBy<DailyStudyTask> { it.dateKey }
                    .thenBy { PersianUtils.parseTimeSlotRangeMinutes(it.timeSlot)?.first ?: Int.MAX_VALUE }
                    .thenBy { it.id }
            )
            UiState.Success(sorted) as UiState<List<DailyStudyTask>>
        }
            .catch { emitFirestoreError("خطا در بارگذاری برنامه روزانه", it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val quizResultsState: StateFlow<UiState<List<QuizResult>>> =
        studyRepository.observeQuizResults(currentUserId)
            .map<List<QuizResult>, UiState<List<QuizResult>>> { UiState.Success(it) }
            .catch { emitFirestoreError("خطا در بارگذاری کارنامه آزمون‌ها", it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val studySessionsState: StateFlow<UiState<List<StudySession>>> =
        studyRepository.observeStudySessions(currentUserId)
            .map<List<StudySession>, UiState<List<StudySession>>> { UiState.Success(it) }
            .catch { emitFirestoreError("خطا در بارگذاری سابقه مطالعه", it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _aiQuizState = MutableStateFlow<AiGenerationState<List<QuizQuestion>>>(AiGenerationState.Idle)
    val aiQuizState: StateFlow<AiGenerationState<List<QuizQuestion>>> = _aiQuizState.asStateFlow()

    private val _aiScheduleLoading = MutableStateFlow(false)
    val aiScheduleLoading: StateFlow<Boolean> = _aiScheduleLoading.asStateFlow()

    private val _balanceWarning = MutableStateFlow<String?>(null)
    val balanceWarning: StateFlow<String?> = _balanceWarning.asStateFlow()

    private val _timerState = MutableStateFlow(TimerUiState())
    val timerState: StateFlow<TimerUiState> = _timerState.asStateFlow()

    private var timerJob: Job? = null
    private var timerEndElapsedMs: Long = 0L

    init {
        viewModelScope.launch {
            studyRepository.ensureUserProfile(currentUserId, initialDisplayName)
                .onFailure { Log.w(TAG, "Profile ensure failed", it) }

            val todayJalali = JalaliCalendar.fromDateKey(todayKey)
            val defaultSpecs = PlannerEngine.buildSchedule(
                jalaliDate = todayJalali,
                prefs = prefsStore.state.value,
                prefsStore = prefsStore,
                mode = PlanningMode.AUTO_SOLDIER
            )
            studyRepository.seedScheduleIfEmpty(todayKey, defaultSpecs)
                .onFailure { Log.w(TAG, "Schedule seed failed", it) }
        }

        // Sync live widgets & exact alarms whenever today's tasks change
        viewModelScope.launch {
            dailyTasksState.collect { ui ->
                if (ui is UiState.Success) {
                    val todayList = ui.data.filter { it.dateKey == todayKey }
                    if (todayList.isNotEmpty()) {
                        // Consume any notification action that was tapped while app was in background
                        prefsStore.consumePendingNotificationStatus()?.let { (pendingId, pendingStatus) ->
                            val resolvedId = pendingId.ifBlank {
                                todayList.firstOrNull { !it.completed && it.category != "rest" }?.id.orEmpty()
                            }
                            if (resolvedId.isNotBlank()) {
                                updateTaskStatus(resolvedId, pendingStatus)
                            }
                        }
                        syncWidgetAndAlarms(todayList)
                    }
                }
            }
        }

        // Handle actions tapped directly from Notifications or Home Screen Widgets
        viewModelScope.launch {
            StudyNotificationManager.externalActionEvents.collect { (action, payload) ->
                val allTasks = (dailyTasksState.value as? UiState.Success)?.data.orEmpty()
                val todayList = allTasks.filter { it.dateKey == todayKey }
                val fallbackOpenId = todayList.firstOrNull { !it.completed && it.category != "rest" }?.id
                    ?: todayList.firstOrNull { it.category != "rest" }?.id.orEmpty()
                when (action) {
                    StudyNotificationManager.ACTION_MARK_DONE -> {
                        val targetId = payload.ifBlank { fallbackOpenId }
                        if (targetId.isNotBlank()) updateTaskStatus(targetId, "done")
                    }
                    StudyNotificationManager.ACTION_MARK_PARTIAL -> {
                        val targetId = payload.ifBlank { fallbackOpenId }
                        if (targetId.isNotBlank()) updateTaskStatus(targetId, "partial")
                    }
                    StudyNotificationManager.ACTION_MARK_NOT_READ -> {
                        val targetId = payload.ifBlank { fallbackOpenId }
                        if (targetId.isNotBlank()) updateTaskStatus(targetId, "not_read")
                    }
                    StudyNotificationManager.ACTION_EXTEND_LESSON -> {
                        val targetId = payload.ifBlank { fallbackOpenId }
                        if (targetId.isNotBlank()) extendCurrentLesson(targetId, 15)
                    }
                    StudyNotificationManager.ACTION_PAUSE_SCHEDULE -> pauseSchedule(30)
                    WidgetProviders.ACTION_WIDGET_ADD_MIN -> {
                        val mins = payload.toIntOrNull() ?: 30
                        logQuickStudySession("math_zero", "ثبت سریع از ویجت", mins)
                    }
                    WidgetProviders.ACTION_WIDGET_MARK_DONE -> {
                        if (fallbackOpenId.isNotBlank()) updateTaskStatus(fallbackOpenId, "done")
                    }
                    WidgetProviders.ACTION_WIDGET_PAUSE_15 -> pauseSchedule(15)
                }
            }
        }
    }

    private fun syncWidgetAndAlarms(todayTasks: List<DailyStudyTask>) {
        val studyOnly = todayTasks.filter { it.category != "rest" }
        val completedCount = studyOnly.count { it.completed || it.studyStatus == "done" }
        val testsDone = studyOnly.sumOf { it.testsDone.toInt() }
        val current = studyOnly.firstOrNull { !it.completed && it.studyStatus != "done" } ?: studyOnly.lastOrNull()
        val next = studyOnly.filter { !it.completed && it.id != current?.id }.firstOrNull()
        val coverage = PlannerEngine.computeCoverageReport(prefsStore)
        val goal = prefsStore.state.value.studentLevel.workDayTargetMinutes
        val loggedFromTasks = studyOnly.sumOf {
            when (it.studyStatus) {
                "done" -> it.durationMinutes.toInt()
                "partial" -> (it.durationMinutes / 2).toInt()
                else -> if (it.completed) it.durationMinutes.toInt() else 0
            }
        }

        prefsStore.update { cur ->
            cur.copy(
                widgetTodayGoalMinutes = goal,
                widgetTodayLoggedMinutes = maxOf(cur.widgetTodayLoggedMinutes, loggedFromTasks),
                widgetTodayTestsDone = maxOf(cur.widgetTodayTestsDone, testsDone),
                widgetTodayCompletedTasks = completedCount,
                widgetTodayTotalTasks = studyOnly.size.coerceAtLeast(1),
                widgetCurrentTaskTitle = current?.title ?: "همه پارت‌های امروز ثبت شد — آفرین!",
                widgetCurrentTaskSlot = current?.timeSlot ?: "تکمیل‌شده",
                widgetCurrentTaskMeta = if (current != null) {
                    if (current.testsTarget > 0) {
                        "${PersianUtils.toPersianDigits(current.testsTarget)} تست + ${PersianUtils.toPersianDigits(current.analysisMinutes)}د تحلیل"
                    } else {
                        "تشریحی و تثبیت • ${PersianUtils.toPersianDigits(current.durationMinutes)} دقیقه"
                    }
                } else "آماده فردا",
                widgetNextTaskTitle = next?.title ?: "استراحت و خواب شبانه",
                widgetOverallPercent = coverage.overallPercent
            )
        }
        StudyNotificationManager.scheduleAlarmsForTodayTasks(app, todayTasks)
        StudyNotificationManager.updateOngoingPinnedNotification(app, prefsStore.state.value)
        WidgetProviders.refreshAllWidgets(app)
    }

    fun showMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun clearAiQuizState() {
        _aiQuizState.value = AiGenerationState.Idle
    }

    fun selectDateKey(dateKey: String) {
        _selectedDateKey.value = dateKey
        // Auto-seed selected future/past date if user navigates to an empty day
        viewModelScope.launch {
            val all = (dailyTasksState.value as? UiState.Success)?.data.orEmpty()
            if (all.none { it.dateKey == dateKey }) {
                val jalali = JalaliCalendar.fromDateKey(dateKey)
                val specs = PlannerEngine.buildSchedule(jalali, prefsStore.state.value, prefsStore, PlanningMode.AUTO_SOLDIER)
                studyRepository.seedScheduleIfEmpty(dateKey, specs)
            }
        }
    }

    fun rebuildSchedule(
        mode: PlanningMode,
        customHour: Int? = null,
        customMinute: Int? = null,
        dateKey: String = _selectedDateKey.value
    ) {
        viewModelScope.launch {
            val jalali = JalaliCalendar.fromDateKey(dateKey)
            val specs = PlannerEngine.buildSchedule(
                jalaliDate = jalali,
                prefs = prefsStore.state.value,
                prefsStore = prefsStore,
                mode = mode,
                customStartHour = customHour,
                customStartMinute = customMinute
            )
            studyRepository.replaceDaySchedule(dateKey, specs)
                .onSuccess {
                    prefsStore.update { it.copy(totalPausedMinutesToday = 0) }
                    _statusMessage.value = "برنامه «${mode.label}» متناسب با سطح و مکان شما با دقت چیده شد!"
                    WidgetProviders.refreshAllWidgets(app)
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "خطا در بازچینی برنامه"
                }
        }
    }

    fun pauseSchedule(minutes: Int) {
        viewModelScope.launch {
            val dateKey = _selectedDateKey.value
            val dayTasks = ((dailyTasksState.value as? UiState.Success)?.data.orEmpty()).filter { it.dateKey == dateKey }
            if (dayTasks.isEmpty()) return@launch
            val (shifted, sleepRisk) = PlannerEngine.shiftRemainingTasks(
                tasks = dayTasks,
                shiftMinutes = minutes,
                sleepHour = prefsStore.state.value.sleepHour
            )
            studyRepository.batchUpdateTaskTimings(shifted).onSuccess {
                prefsStore.update {
                    it.copy(
                        totalPausedMinutesToday = it.totalPausedMinutesToday + minutes,
                        pausedUntilEpochMs = System.currentTimeMillis() + minutes * 60_000L
                    )
                }
                _statusMessage.value = if (sleepRisk) {
                    "برنامه ${PersianUtils.toPersianDigits(minutes)} دقیقه متوقف شد. ⚠️ هشدار: آخرین پارت از ساعت خواب گذشت — بهتر است پارت آخر را به فردا منتقل کنی!"
                } else {
                    "برنامه ${PersianUtils.toPersianDigits(minutes)} دقیقه متوقف و بقیه پارت‌ها هوشمندانه جابجا شدند."
                }
                val firstOpen = dayTasks.firstOrNull { !it.completed && it.category != "rest" }
                if (firstOpen != null) {
                    prefsStore.incrementPostponeCount(firstOpen.subjectId)
                    _metaVersion.value++
                }
                WidgetProviders.refreshAllWidgets(app)
            }
        }
    }

    fun swapTasks(taskIdA: String, taskIdB: String) {
        viewModelScope.launch {
            val dateKey = _selectedDateKey.value
            val dayTasks = ((dailyTasksState.value as? UiState.Success)?.data.orEmpty()).filter { it.dateKey == dateKey }
            if (dayTasks.size < 2) return@launch
            val result = PlannerEngine.swapTasksAndRebalance(
                dayTasks = dayTasks,
                taskIdA = taskIdA,
                taskIdB = taskIdB,
                sleepHour = prefsStore.state.value.sleepHour,
                prefsStore = prefsStore
            )
            studyRepository.batchUpdateTaskTimings(result.updatedTasks).onSuccess {
                _balanceWarning.value = result.balanceWarning
                _statusMessage.value = when {
                    result.balanceWarning != null -> "جای درس عوض شد — ⚠️ دو درس سنگین پشت سر هم افتاد! دکمه «تعادل خودکار» را بزن."
                    result.sleepRiskDetected -> "جای درس عوض شد و ساعت‌ها بازچینی شدند (⚠️ مراقب ساعت خواب باش)."
                    else -> "جای درس عوض شد و ساعت و استراحت کل برنامه خودکار تنظیم شد."
                }
                WidgetProviders.refreshAllWidgets(app)
            }.onFailure {
                _statusMessage.value = "خطا در جابجایی درس؛ دوباره تلاش کن."
            }
        }
    }

    fun autoBalanceSelectedDay() {
        viewModelScope.launch {
            val dateKey = _selectedDateKey.value
            val dayTasks = ((dailyTasksState.value as? UiState.Success)?.data.orEmpty()).filter { it.dateKey == dateKey }
            if (dayTasks.size < 2) return@launch
            val result = PlannerEngine.autoBalanceDayTasks(
                dayTasks = dayTasks,
                sleepHour = prefsStore.state.value.sleepHour,
                prefsStore = prefsStore
            )
            studyRepository.batchUpdateTaskTimings(result.updatedTasks).onSuccess {
                _balanceWarning.value = null
                _statusMessage.value = "تعادل دروس سنگین و سبک برقرار و ساعت‌ها تنظیم شد!"
                WidgetProviders.refreshAllWidgets(app)
            }
        }
    }

    fun setSubjectUsesVideo(subjectId: String, enabled: Boolean) {
        prefsStore.setUsesVideoForSubject(subjectId, enabled)
        _metaVersion.value++
        _statusMessage.value = if (enabled) {
            "زمان فیلم آموزشی + استراحت چشم برای این درس فعال شد."
        } else {
            "این درس بدون فیلم آموزشی (کتاب درسی و درسنامه) برنامه‌ریزی می‌شود."
        }
    }

    fun extendCurrentLesson(taskId: String, extraMinutes: Int) {
        viewModelScope.launch {
            val dateKey = _selectedDateKey.value
            val dayTasks = ((dailyTasksState.value as? UiState.Success)?.data.orEmpty()).filter { it.dateKey == dateKey }
            if (dayTasks.isEmpty()) return@launch
            val (shifted, sleepRisk) = PlannerEngine.shiftRemainingTasks(
                tasks = dayTasks,
                shiftMinutes = extraMinutes,
                sleepHour = prefsStore.state.value.sleepHour,
                targetTaskIdToExtend = taskId
            )
            studyRepository.batchUpdateTaskTimings(shifted).onSuccess {
                _statusMessage.value = if (sleepRisk) {
                    "${PersianUtils.toPersianDigits(extraMinutes)} دقیقه به درس فعلی اضافه شد (⚠️ مراقب ساعت خواب شب باش!)."
                } else {
                    "${PersianUtils.toPersianDigits(extraMinutes)} دقیقه به درس فعلی اضافه شد و استراحت و درس‌های بعدی حفظ شدند."
                }
                WidgetProviders.refreshAllWidgets(app)
            }
        }
    }

    fun updateTaskStatus(taskId: String, status: String) {
        if (taskId.isBlank() || status !in setOf("not_read", "partial", "done")) return
        // 1. Instant optimistic local update so UI pills change color in 0ms!
        prefsStore.setLocalTaskStatusOverride(taskId, status)
        _localStatusOverrides.value = _localStatusOverrides.value + (taskId to status)

        val statusLabelPersian = when (status) {
            "done" -> "کامل خواندم ✓"
            "partial" -> "ناقص خواندم"
            else -> "نخواندم"
        }

        viewModelScope.launch {
            val allBefore = (dailyTasksState.value as? UiState.Success)?.data.orEmpty()
            val targetTask = allBefore.firstOrNull { it.id == taskId }
            val wasAlreadyDone = targetTask?.studyStatus == "done" && status != "done"

            if (status == "done") {
                StudyAudioEngine.playChime(isBreakSound = true, volumeLevel = prefsStore.state.value.notifVolumeLevel, context = app)
                if (targetTask != null && targetTask.category != "rest" && targetTask.category != "review") {
                    val subj = CurriculumCatalog.findSubject(targetTask.subjectId)
                    if (subj != null) {
                        val oldPages = prefsStore.getPagesRead(subj.id)
                        val delta = if (prefsStore.state.value.studentLevel == StudentLevel.BELOW_ZERO) 4 else 6
                        val newPages = (oldPages + delta).coerceAtMost(subj.totalPages)
                        val oldStage = com.example.justplanner.data.CurriculumSequenceEngine.resolveActiveStage(subj.id, oldPages)
                        val newStage = com.example.justplanner.data.CurriculumSequenceEngine.resolveActiveStage(subj.id, newPages)
                        prefsStore.setPagesRead(subj.id, newPages)
                        _metaVersion.value++
                        if (oldStage != null && newStage != null && newStage.stage.stageNumber > oldStage.stage.stageNumber) {
                            _statusMessage.value = "آفرین! ${oldStage.stage.shortGradeLabel} تمام شد و پله بعدی «${newStage.stage.bookTitle}» خودکار باز شد!"
                        } else {
                            _statusMessage.value = "وضعیت «$statusLabelPersian» ثبت شد و صفحات درس جلو رفت!"
                        }
                    } else {
                        _statusMessage.value = "وضعیت «$statusLabelPersian» ثبت شد!"
                    }
                } else {
                    _statusMessage.value = "وضعیت «$statusLabelPersian» ثبت شد!"
                }
            } else {
                targetTask?.let { task ->
                    prefsStore.incrementPostponeCount(task.subjectId)
                    _metaVersion.value++
                }
                _statusMessage.value = if (status == "partial") {
                    "وضعیت «ناقص خواندم» ثبت شد — باقی‌مانده در مرور جبران می‌شود."
                } else {
                    "وضعیت «نخواندم» ثبت شد — بدون عذاب وجدان در ایستگاه جبران جمعه مرور می‌شود."
                }
            }

            WidgetProviders.refreshAllWidgets(app)
            studyRepository.updateTaskStatusAndMeta(taskId = taskId, studyStatus = status)
        }
    }

    fun updateTaskTestsDone(taskId: String, testsDone: Long) {
        viewModelScope.launch {
            studyRepository.updateTaskStatusAndMeta(taskId = taskId, testsDone = testsDone)
                .onSuccess { WidgetProviders.refreshAllWidgets(app) }
        }
    }

    fun toggleTaskNotify(taskId: String, enabled: Boolean) {
        viewModelScope.launch {
            studyRepository.updateTaskStatusAndMeta(taskId = taskId, notifyEnabled = enabled)
        }
    }

    fun setSoldierLocation(location: SoldierLocation, rebuildToday: Boolean = true) {
        prefsStore.update { it.copy(currentLocation = location) }
        _metaVersion.value++
        if (rebuildToday) {
            rebuildSchedule(PlanningMode.AUTO_SOLDIER, dateKey = todayKey)
        } else {
            _statusMessage.value = "موقعیت امروز به «${location.label}» تغییر کرد."
            WidgetProviders.refreshAllWidgets(app)
        }
    }

    fun setStudentLevel(level: StudentLevel, rebuildToday: Boolean = true) {
        prefsStore.update { it.copy(studentLevel = level) }
        viewModelScope.launch {
            studyRepository.updatePreferences(17L, level.workDayTargetMinutes.toLong())
        }
        if (rebuildToday) {
            rebuildSchedule(PlanningMode.AUTO_SOLDIER, dateKey = todayKey)
        } else {
            _statusMessage.value = "سطح شما روی «${level.label}» تنظیم شد."
        }
    }

    fun setBookLocation(subjectId: String, location: BookLocation) {
        prefsStore.setBookLocation(subjectId, location)
        _metaVersion.value++
        _statusMessage.value = "مکان کتاب به «${location.label}» ذخیره شد."
    }

    fun setNahayiDate(examId: String, jalaliDate: String) {
        prefsStore.setNahayiExamDate(examId, jalaliDate)
        _metaVersion.value++
        _statusMessage.value = "تاریخ امتحان نهایی ذخیره شد."
    }

    fun setNahayiRounds(examId: String, rounds: Int) {
        prefsStore.setNahayiRoundsDone(examId, rounds)
        _metaVersion.value++
    }

    fun updateSubjectPagesRead(subjectId: String, pages: Int) {
        prefsStore.setPagesRead(subjectId, pages)
        _metaVersion.value++
        val cov = PlannerEngine.computeCoverageReport(prefsStore)
        prefsStore.update { it.copy(widgetOverallPercent = cov.overallPercent) }
        WidgetProviders.refreshAllWidgets(app)
    }

    fun updatePreferences(transform: (AppPreferencesState) -> AppPreferencesState) {
        prefsStore.update(transform)
        StudyNotificationManager.updateOngoingPinnedNotification(app, prefsStore.state.value)
        WidgetProviders.refreshAllWidgets(app)
    }

    fun toggleTopicRound(topicId: String, subjectId: String, roundNumber: Int) {
        viewModelScope.launch {
            val currentMap = (topicProgressState.value as? UiState.Success)?.data.orEmpty()
            val existing = currentMap[topicId]
            studyRepository.updateTopicMasteryRound(topicId, subjectId, roundNumber, existing)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "خطا در ذخیره مرور" }
        }
    }

    fun addDailyTask(
        title: String,
        timeSlot: String,
        subjectId: String,
        category: String,
        durationMinutes: Long,
        testsTarget: Long = 10L,
        analysisMinutes: Long = 15L
    ) {
        viewModelScope.launch {
            studyRepository.addDailyTask(
                title = title,
                timeSlot = timeSlot,
                subjectId = subjectId,
                category = category,
                durationMinutes = durationMinutes,
                dateKey = _selectedDateKey.value,
                testsTarget = testsTarget,
                analysisMinutes = analysisMinutes
            ).onSuccess {
                _statusMessage.value = "پارت جدید به برنامه اضافه شد."
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "خطا در افزودن پارت"
            }
        }
    }

    fun deleteDailyTask(taskId: String) {
        viewModelScope.launch {
            studyRepository.deleteDailyTask(taskId)
        }
    }

    fun saveQuizResult(
        subjectId: String,
        subjectTitle: String,
        mode: String,
        correctCount: Int,
        wrongCount: Int,
        unansweredCount: Int,
        totalQuestions: Int,
        percentage: Double
    ) {
        viewModelScope.launch {
            studyRepository.saveQuizResult(
                subjectId, subjectTitle, mode, correctCount, wrongCount, unansweredCount, totalQuestions, percentage
            ).onSuccess {
                _statusMessage.value = "کارنامه آزمون در فضای ابری ثبت شد."
            }
        }
    }

    fun generateAiQuiz(subjectId: String, subjectTitle: String, topicTitle: String) {
        viewModelScope.launch {
            _aiQuizState.value = AiGenerationState.Loading
            aiTutorRepository.generateCustomQuiz(subjectId, subjectTitle, topicTitle)
                .onSuccess { _aiQuizState.value = AiGenerationState.Success(it) }
                .onFailure { _aiQuizState.value = AiGenerationState.Error(it.localizedMessage ?: "خطا در تولید تست هوشمند") }
        }
    }

    fun generateAdaptiveAiSchedule() {
        viewModelScope.launch {
            _aiScheduleLoading.value = true
            try {
                val prefs = prefsStore.state.value
                val cov = PlannerEngine.computeCoverageReport(prefsStore)
                val summary = "پوشش کل ${cov.overallPercent}٪، نیاز به ترمیم معدل در امتحان نهایی خرداد و شروع پله‌پله بدون فشار."
                val generated = aiTutorRepository.generateAdaptiveDailyTasks(
                    startHour = 17,
                    levelLabel = prefs.studentLevel.label,
                    locationLabel = prefs.currentLocation.label,
                    summary = summary
                )
                generated.onSuccess { suggestions ->
                    suggestions.forEach { task ->
                        studyRepository.addDailyTask(
                            title = task.title,
                            timeSlot = task.timeSlot,
                            subjectId = task.subjectId,
                            category = task.category,
                            durationMinutes = task.durationMinutes,
                            dateKey = _selectedDateKey.value,
                            testsTarget = 10L,
                            analysisMinutes = 15L
                        )
                    }
                    _statusMessage.value = "پارت‌های هوشمند جدید با رعایت پایه و سطح شما اضافه شدند!"
                }.onFailure {
                    _statusMessage.value = it.localizedMessage ?: "تولید برنامه هوشمند ناموفق بود."
                }
            } finally {
                _aiScheduleLoading.value = false
            }
        }
    }

    // Battery-Efficient Pomodoro & Focus Shield Timer (uses SystemClock.elapsedRealtime)
    fun selectTimerPreset(minutes: Int, isBreak: Boolean = false) {
        if (_timerState.value.running) return
        _timerState.value = _timerState.value.copy(
            selectedMinutes = minutes,
            secondsRemaining = minutes * 60,
            isBreakPhase = isBreak
        )
    }

    fun selectTimerSubject(subjectId: String, subjectTitle: String) {
        _timerState.value = _timerState.value.copy(subjectId = subjectId, subjectTitle = subjectTitle)
    }

    fun setFocusShieldActive(active: Boolean) {
        _timerState.value = _timerState.value.copy(focusShieldActive = active)
    }

    fun toggleTimer() {
        val current = _timerState.value
        if (current.running) {
            timerJob?.cancel()
            _timerState.value = current.copy(running = false)
        } else {
            StudyAudioEngine.playChime(isBreakSound = current.isBreakPhase, volumeLevel = prefsStore.state.value.notifVolumeLevel, context = app)
            timerEndElapsedMs = SystemClock.elapsedRealtime() + current.secondsRemaining * 1000L
            _timerState.value = current.copy(running = true)
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (_timerState.value.running) {
                    val leftSec = ((timerEndElapsedMs - SystemClock.elapsedRealtime()) / 1000L).toInt().coerceAtLeast(0)
                    _timerState.value = _timerState.value.copy(secondsRemaining = leftSec)
                    if (leftSec <= 0) {
                        val finished = _timerState.value
                        val nextIsBreak = !finished.isBreakPhase
                        val nextMins = if (nextIsBreak) 15 else finished.selectedMinutes
                        StudyAudioEngine.playChime(isBreakSound = nextIsBreak, volumeLevel = prefsStore.state.value.notifVolumeLevel, context = app)
                        StudyNotificationManager.showStudyAlertNotification(
                            context = app,
                            title = if (nextIsBreak) "آفرین! وقت استراحت ۱۵ دقیقه‌ای رسید" else "استراحت تمام شد — شروع پارت بعدی",
                            subtitle = if (nextIsBreak) "چشم‌ها را استراحت بده و آب بخور (گوشی ممنوع!)" else "آماده تمرکز برای ${finished.subjectTitle}",
                            isBreak = nextIsBreak,
                            statusLabel = if (nextIsBreak) "استراحت استاندارد" else "شروع مطالعه"
                        )
                        _timerState.value = finished.copy(
                            running = false,
                            isBreakPhase = nextIsBreak,
                            secondsRemaining = nextMins * 60,
                            focusShieldActive = false
                        )
                        if (!finished.isBreakPhase) {
                            logCompletedStudyMinutes(finished.subjectId, finished.subjectTitle, finished.selectedMinutes)
                        }
                        break
                    }
                    delay(1000L)
                }
            }
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        val cur = _timerState.value
        _timerState.value = cur.copy(running = false, secondsRemaining = cur.selectedMinutes * 60)
    }

    fun logQuickStudySession(subjectId: String, subjectTitle: String, minutes: Int) {
        viewModelScope.launch {
            logCompletedStudyMinutes(subjectId, subjectTitle, minutes)
        }
    }

    private suspend fun logCompletedStudyMinutes(subjectId: String, subjectTitle: String, minutes: Int) {
        val profile = (profileState.value as? UiState.Success)?.data
        studyRepository.logStudySession(subjectId, subjectTitle, minutes, profile)
            .onSuccess {
                prefsStore.update { it.copy(widgetTodayLoggedMinutes = it.widgetTodayLoggedMinutes + minutes) }
                WidgetProviders.refreshAllWidgets(app)
                _statusMessage.value = "آفرین! ${PersianUtils.toPersianDigits(minutes)} دقیقه مطالعه «$subjectTitle» ثبت شد."
            }
    }

    private suspend fun <T> kotlinx.coroutines.flow.FlowCollector<UiState<T>>.emitFirestoreError(
        fallbackMessage: String,
        error: Throwable
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, fallbackMessage, rootError)
        emit(UiState.Error(rootError.localizedMessage ?: fallbackMessage))
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
