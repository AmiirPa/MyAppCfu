package com.example.justplanner.ui

import com.example.justplanner.ui.components.*

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.MenuOpen
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.justplanner.data.AiTutorRepository
import com.example.justplanner.data.AppPreferencesStore
import com.example.justplanner.data.PlanningMode
import com.example.justplanner.data.StudyRepository
import com.example.justplanner.firebase.authStateFlow
import com.example.justplanner.firebase.signOutUser
import com.example.justplanner.model.UiState
import com.example.justplanner.notifications.InAppNotificationBanner
import com.example.justplanner.notifications.StudyNotificationManager
import com.example.justplanner.ui.screens.AiTutorScreen
import com.example.justplanner.ui.screens.AuthScreen
import com.example.justplanner.ui.screens.CounselingScreen
import com.example.justplanner.ui.screens.DashboardScreen
import com.example.justplanner.ui.screens.PracticeScreen
import com.example.justplanner.ui.screens.PracticeTab
import com.example.justplanner.ui.screens.ScheduleScreen
import com.example.justplanner.ui.screens.SettingsAndStudioScreen
import com.example.justplanner.ui.screens.SubjectsScreen
import com.example.justplanner.util.AppFontChoice
import com.example.justplanner.viewmodel.AiTutorViewModel
import com.example.justplanner.viewmodel.StudyViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class MainDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "خانه", Icons.Filled.Home, Icons.Outlined.Home),
    SCHEDULE("schedule", "برنامه", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    SUBJECTS("subjects", "دروس", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    COUNSELING("counseling", "مشاوره", Icons.Filled.Psychology, Icons.Outlined.Psychology),
    PRACTICE("practice", "آزمون", Icons.Filled.Quiz, Icons.Outlined.Quiz)
}

private enum class OverlayPage {
    NONE, STUDIO_SETTINGS, AI_TUTOR
}

@Composable
fun AppNavigation(
    prefsStore: AppPreferencesStore,
    auth: FirebaseAuth = Firebase.auth
) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = { /* authStateFlow updates automatically */ })
    } else {
        key(user.uid) {
            AuthenticatedAppShell(user = user, prefsStore = prefsStore)
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedAppShell(
    user: FirebaseUser,
    prefsStore: AppPreferencesStore
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val studyViewModel: StudyViewModel = viewModel(
        key = "study_${user.uid}",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                StudyViewModel(
                    app = app,
                    studyRepository = StudyRepository(db),
                    aiTutorRepository = AiTutorRepository(),
                    prefsStore = prefsStore,
                    currentUserId = user.uid,
                    initialDisplayName = user.displayName
                )
            }
        }
    )

    val aiTutorViewModel: AiTutorViewModel = viewModel(
        key = "tutor_${user.uid}",
        factory = viewModelFactory {
            initializer { AiTutorViewModel(AiTutorRepository()) }
        }
    )

    val prefs by prefsStore.state.collectAsStateWithLifecycle()
    val profileState by studyViewModel.profileState.collectAsStateWithLifecycle()
    val topicProgressState by studyViewModel.topicProgressState.collectAsStateWithLifecycle()
    val dailyTasksState by studyViewModel.dailyTasksState.collectAsStateWithLifecycle()
    val quizResultsState by studyViewModel.quizResultsState.collectAsStateWithLifecycle()
    val statusMessage by studyViewModel.statusMessage.collectAsStateWithLifecycle()
    val aiQuizState by studyViewModel.aiQuizState.collectAsStateWithLifecycle()
    val aiScheduleLoading by studyViewModel.aiScheduleLoading.collectAsStateWithLifecycle()
    val timerState by studyViewModel.timerState.collectAsStateWithLifecycle()
    val selectedDateKey by studyViewModel.selectedDateKey.collectAsStateWithLifecycle()
    val metaVersion by studyViewModel.metaVersion.collectAsStateWithLifecycle()
    val balanceWarning by studyViewModel.balanceWarning.collectAsStateWithLifecycle()

    val tutorMessages by aiTutorViewModel.messages.collectAsStateWithLifecycle()
    val tutorStreamState by aiTutorViewModel.streamState.collectAsStateWithLifecycle()

    var currentDestination by rememberSaveable { mutableStateOf(MainDestination.HOME) }
    var overlayPage by rememberSaveable { mutableStateOf(OverlayPage.NONE) }
    var subjectsSubTab by rememberSaveable { mutableIntStateOf(0) }
    var practiceInitialTab by remember { mutableStateOf(PracticeTab.WALK_CARDS) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var liveInAppBanner by remember { mutableStateOf<InAppNotificationBanner?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    // Back button closes Studio / AI Tutor overlay cleanly
    BackHandler(enabled = overlayPage != OverlayPage.NONE) {
        overlayPage = OverlayPage.NONE
    }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            studyViewModel.clearStatusMessage()
        }
    }

    // Show live heads-up banner INSIDE the app whenever any notification fires!
    LaunchedEffect(Unit) {
        StudyNotificationManager.inAppBanner.collect { banner ->
            liveInAppBanner = banner
            delay(6000L)
            if (liveInAppBanner == banner) liveInAppBanner = null
        }
    }

    val profile = (profileState as? UiState.Success)?.data
    val topicProgressMap = (topicProgressState as? UiState.Success)?.data.orEmpty()
    val allTasks = (dailyTasksState as? UiState.Success)?.data.orEmpty()
    val todayTasks = remember(allTasks, studyViewModel.todayKey) {
        allTasks.filter { it.dateKey == studyViewModel.todayKey }
    }
    val selectedDayTasks = remember(allTasks, selectedDateKey) {
        allTasks.filter { it.dateKey == selectedDateKey }
    }
    val quizResults = (quizResultsState as? UiState.Success)?.data.orEmpty()

    var railExpanded by rememberSaveable { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val contentMaxWidth = if (maxWidth >= 840.dp) 1040.dp else 720.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                if (overlayPage == OverlayPage.NONE) {
                    JpActionTile(
                        onClick = { overlayPage = OverlayPage.AI_TUTOR },
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier
                            .padding(bottom = if (useRail) 0.dp else 4.dp)
                            .testTag("fab_ai_tutor")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "معلم و مشاور هوشمند",
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            },
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = when (overlayPage) {
                                OverlayPage.STUDIO_SETTINGS -> "استودیو ویجت، اعلان و تنظیمات"
                                OverlayPage.AI_TUTOR -> "معلم و مشاور هوشمند"
                                OverlayPage.NONE -> when (currentDestination) {
                                    MainDestination.HOME -> "یار فرهنگیان ۱۴۰۶"
                                    MainDestination.SCHEDULE -> "برنامه هوشمند ۵ مدل"
                                    MainDestination.SUBJECTS -> "دروس، حذفیات و نهایی"
                                    MainDestination.COUNSELING -> "مشاوره و روش مطالعه"
                                    MainDestination.PRACTICE -> "پیاده‌روی و آزمون"
                                }
                            },
                            style = MaterialTheme.typography.titleMediumEmphasized,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    navigationIcon = {
                        if (overlayPage != OverlayPage.NONE) {
                            FilledTonalIconButton(
                                onClick = { overlayPage = OverlayPage.NONE },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "بستن صفحه")
                            }
                        } else {
                            FilledTonalIconButton(
                                onClick = { overlayPage = OverlayPage.STUDIO_SETTINGS },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("open_studio_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = "تنظیمات و استودیو ویجت"
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showProfileDialog = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("profile_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccountCircle,
                                contentDescription = "حساب کاربری",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    )
                )
            },
            bottomBar = {
                if (!useRail && overlayPage == OverlayPage.NONE) {
                    JpPillNavBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        MainDestination.entries.forEach { dest ->
                            val selected = currentDestination == dest
                            JpPillNavItem(
                                selected = selected,
                                onClick = { currentDestination = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmallEmphasized,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && overlayPage == OverlayPage.NONE) {
                    JpRail(
                        expanded = railExpanded,
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        header = {
                            IconButton(
                                onClick = { railExpanded = !railExpanded },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = if (railExpanded) Icons.AutoMirrored.Filled.MenuOpen else Icons.Filled.Menu,
                                    contentDescription = "تغییر وضعیت منوی کناری"
                                )
                            }
                        }
                    ) {
                        MainDestination.entries.forEach { dest ->
                            val selected = currentDestination == dest
                            JpRailItem(
                                expanded = railExpanded,
                                selected = selected,
                                onClick = { currentDestination = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelMediumEmphasized,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = contentMaxWidth)
                    ) {
                        // In-App Live Notification Heads-Up Banner (guarantees alerts appear inside the app too!)
                        AnimatedVisibility(visible = liveInAppBanner != null) {
                            liveInAppBanner?.let { banner ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    shadowElevation = 6.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(banner.title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                                            Text(banner.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f))
                                        }
                                        IconButton(
                                            onClick = { liveInAppBanner = null },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Filled.Close, contentDescription = "بستن اعلان", tint = MaterialTheme.colorScheme.onPrimary)
                                        }
                                    }
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            when (overlayPage) {
                                OverlayPage.STUDIO_SETTINGS -> SettingsAndStudioScreen(
                                    prefs = prefs,
                                    prefsStore = prefsStore,
                                    allTasks = allTasks,
                                    onUpdatePrefs = studyViewModel::updatePreferences,
                                    onSelectStudentLevel = { studyViewModel.setStudentLevel(it, rebuildToday = true) },
                                    onShowMessage = studyViewModel::showMessage
                                )

                                OverlayPage.AI_TUTOR -> AiTutorScreen(
                                    messages = tutorMessages,
                                    streamState = tutorStreamState,
                                    onSendMessage = aiTutorViewModel::sendMessage,
                                    onDismissError = aiTutorViewModel::dismissError
                                )

                                OverlayPage.NONE -> when (currentDestination) {
                                    MainDestination.HOME -> DashboardScreen(
                                        profile = profile,
                                        todayTasks = todayTasks,
                                        allTasks = allTasks,
                                        prefs = prefs,
                                        prefsStore = prefsStore,
                                        metaVersion = metaVersion,
                                        onChangeLocation = { studyViewModel.setSoldierLocation(it, rebuildToday = true) },
                                        onStartFromNow = {
                                            studyViewModel.rebuildSchedule(PlanningMode.START_NOW, dateKey = studyViewModel.todayKey)
                                        },
                                        onAntiPanicRescue = {
                                            studyViewModel.rebuildSchedule(PlanningMode.ANTI_PANIC_MICRO, dateKey = studyViewModel.todayKey)
                                            studyViewModel.showMessage("نفس عمیق بکش رفیق! عذاب وجدان صفر شد؛ فقط ۲ پارت خیلی سبک ۲۵ دقیقه‌ای برای پیروزی امروز چیده شد.")
                                        },
                                        onPauseMinutes = { studyViewModel.pauseSchedule(it) },
                                        onExtendTask = { id, mins -> studyViewModel.extendCurrentLesson(id, mins) },
                                        onSetTaskStatus = { id, status -> studyViewModel.updateTaskStatus(id, status) },
                                        onNextMotivation = {
                                            studyViewModel.updatePreferences { it.copy(motivationIndex = it.motivationIndex + 1) }
                                        },
                                        onChangeMotivationFilter = { f ->
                                            studyViewModel.updatePreferences { it.copy(motivationFilter = f, motivationIndex = 0) }
                                        },
                                        onChangeMotivationStyle = { style ->
                                            studyViewModel.updatePreferences { it.copy(motivationDisplayStyle = style) }
                                        },
                                        onChangeHomeLayout = { mode ->
                                            studyViewModel.updatePreferences { it.copy(homeLayoutMode = mode) }
                                        },
                                        onToggleNastaliq = {
                                            studyViewModel.updatePreferences { cur ->
                                                val nextFont = when (cur.motivationFont) {
                                                    AppFontChoice.NASTALIQ -> AppFontChoice.AMIRI
                                                    AppFontChoice.AMIRI -> AppFontChoice.LALEZAR
                                                    AppFontChoice.LALEZAR -> AppFontChoice.VAZIRMATN
                                                    else -> AppFontChoice.NASTALIQ
                                                }
                                                cur.copy(motivationFont = nextFont)
                                            }
                                        },
                                        onOpenSchedule = { currentDestination = MainDestination.SCHEDULE },
                                        onOpenSubjects = { subIdx ->
                                            subjectsSubTab = subIdx
                                            currentDestination = MainDestination.SUBJECTS
                                        },
                                        onOpenCounseling = { currentDestination = MainDestination.COUNSELING },
                                        onOpenStudio = { overlayPage = OverlayPage.STUDIO_SETTINGS },
                                        onOpenPractice = { currentDestination = MainDestination.PRACTICE }
                                    )

                                    MainDestination.SCHEDULE -> ScheduleScreen(
                                        selectedDateKey = selectedDateKey,
                                        dayTasks = selectedDayTasks,
                                        prefs = prefs,
                                        prefsStore = prefsStore,
                                        timerState = timerState,
                                        aiScheduleLoading = aiScheduleLoading,
                                        balanceWarning = balanceWarning,
                                        onSelectDateKey = studyViewModel::selectDateKey,
                                        onRebuildSchedule = { mode, h, m ->
                                            studyViewModel.rebuildSchedule(mode, h, m, selectedDateKey)
                                        },
                                        onPauseSchedule = studyViewModel::pauseSchedule,
                                        onExtendLesson = studyViewModel::extendCurrentLesson,
                                        onSwapTasks = studyViewModel::swapTasks,
                                        onAutoBalance = studyViewModel::autoBalanceSelectedDay,
                                        onUpdateTaskStatus = studyViewModel::updateTaskStatus,
                                        onUpdateTaskTests = studyViewModel::updateTaskTestsDone,
                                        onToggleTaskNotify = studyViewModel::toggleTaskNotify,
                                        onDeleteTask = studyViewModel::deleteDailyTask,
                                        onAddTask = studyViewModel::addDailyTask,
                                        onChangeViewStyle = { style ->
                                            studyViewModel.updatePreferences { it.copy(scheduleViewStyle = style) }
                                        },
                                        onGenerateAiSchedule = studyViewModel::generateAdaptiveAiSchedule,
                                        onSelectTimerPreset = studyViewModel::selectTimerPreset,
                                        onToggleTimer = studyViewModel::toggleTimer,
                                        onResetTimer = studyViewModel::resetTimer,
                                        onSetFocusShield = studyViewModel::setFocusShieldActive,
                                        onOpenStrategyRoadmap = {
                                            subjectsSubTab = 4
                                            currentDestination = MainDestination.SUBJECTS
                                        },
                                        onShowMessage = studyViewModel::showMessage
                                    )

                                    MainDestination.SUBJECTS -> SubjectsScreen(
                                        initialSubTab = subjectsSubTab,
                                        topicProgressMap = topicProgressMap,
                                        prefsStore = prefsStore,
                                        metaVersion = metaVersion,
                                        onToggleTopicRound = studyViewModel::toggleTopicRound,
                                        onSetBookLocation = studyViewModel::setBookLocation,
                                        onSetNahayiDate = studyViewModel::setNahayiDate,
                                        onSetNahayiRounds = studyViewModel::setNahayiRounds,
                                        onUpdatePagesRead = studyViewModel::updateSubjectPagesRead,
                                        onAskTutorAboutSubject = { prompt ->
                                            overlayPage = OverlayPage.AI_TUTOR
                                            aiTutorViewModel.sendMessage(prompt)
                                        }
                                    )

                                    MainDestination.COUNSELING -> CounselingScreen(
                                        onOpenBuiltInTutor = { prompt ->
                                            overlayPage = OverlayPage.AI_TUTOR
                                            if (!prompt.isNullOrBlank()) aiTutorViewModel.sendMessage(prompt)
                                        }
                                    )

                                    MainDestination.PRACTICE -> PracticeScreen(
                                        initialTab = practiceInitialTab,
                                        initialSubjectId = null,
                                        quizResults = quizResults,
                                        aiQuizState = aiQuizState,
                                        onClearAiQuiz = studyViewModel::clearAiQuizState,
                                        onRequestAiQuiz = studyViewModel::generateAiQuiz,
                                        onSaveQuizResult = studyViewModel::saveQuizResult
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProfileDialog) {
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = { Text("حساب کاربری و همگام‌سازی ابری") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("نام: ${profile?.displayName ?: user.displayName ?: "معلم آینده ۱۴۰۶"}", style = MaterialTheme.typography.bodyMedium)
                    Text("ایمیل گوگل: ${user.email ?: "متصل"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("هدف: دانشگاه فرهنگیان ۱۴۰۶ — کنکور انسانی و ترمیم معدل خرداد", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "همه پیشرفت‌ها، ۵ دور مرور و برنامه روزانه به صورت امن در فضای ابری همگام‌سازی می‌شوند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showProfileDialog = false
                        signOutUser(credentialManager, scope)
                    },
                    shape = JpTokens.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("خروج از حساب")
                }
            },
            dismissButton = {
                TextButton(onClick = { showProfileDialog = false }) { Text("بستن") }
            }
        )
    }
}
