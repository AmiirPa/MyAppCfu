package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.firebase.KonkoorCloudRepository
import com.example.data.firebase.authStateFlow
import com.example.data.local.LocalKonkoorStore
import com.example.data.curriculum.SubjectCatalog
import com.example.ui.AppTab
import com.example.ui.KonkoorViewModel
import com.example.ui.ai.configureAppCheck
import com.example.ui.components.BidiFormatter
import com.example.ui.components.SavedItemsModalSheet
import com.example.ui.screens.CounselingAndMentorshipScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.InteractiveLabsScreen
import com.example.ui.screens.MasterKonkoorRoadmapScreen
import com.example.ui.screens.OrganizedMoreSectionScreen
import com.example.ui.screens.PracticeLeitnerAndQuizScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudyPlannerAndFarhangianScreen
import com.example.ui.screens.ZeroLessonsScreen
import com.example.ui.theme.AppThemeController
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.LocalAppThemeController
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.StudyBackground
import com.example.ui.theme.StudyBorder
import com.example.ui.theme.StudyMuted
import com.example.ui.theme.StudyPrimary
import com.example.ui.theme.StudySurface
import com.example.ui.theme.StudyText
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val themeController = remember { AppThemeController(context) }
            val authFlow = remember {
                try { Firebase.auth.authStateFlow() } catch (_: Exception) { null }
            }
            val currentUser = if (authFlow != null) {
                val s by authFlow.collectAsStateWithLifecycle(
                    initialValue = try { Firebase.auth.currentUser } catch (_: Exception) { null }
                )
                s
            } else null

            val viewModel = remember(currentUser?.uid) {
                val store = LocalKonkoorStore(context.applicationContext)
                val user = currentUser ?: try { Firebase.auth.currentUser } catch (_: Exception) { null }
                val repo = if (user != null) {
                    try { KonkoorCloudRepository(context.applicationContext) } catch (_: Exception) { null }
                } else null
                KonkoorViewModel(repo, user?.uid, store)
            }

            val systemDark = isSystemInDarkTheme()
            val isDark = themeController.resolveIsDarkTheme(systemDark)
            androidx.compose.runtime.SideEffect {
                val window = (context as? android.app.Activity)?.window
                if (window != null) {
                    androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)?.let { controller ->
                        controller.isAppearanceLightStatusBars = !isDark
                        controller.isAppearanceLightNavigationBars = !isDark
                    }
                }
            }

            MyApplicationTheme(themeController = themeController) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppScaffold(
                        viewModel = viewModel,
                        currentUserId = currentUser?.uid,
                        userDisplayName = currentUser?.displayName ?: currentUser?.email
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppScaffold(
    viewModel: KonkoorViewModel,
    currentUserId: String?,
    userDisplayName: String?
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val themeController = LocalAppThemeController.current
    val systemDark = isSystemInDarkTheme()
    val isDark = themeController.resolveIsDarkTheme(systemDark)

    val isSubLevelOpen = uiState.activeLessonId != null ||
        ((uiState.activeTab == AppTab.HOME || uiState.activeTab == AppTab.LESSONS) && uiState.selectedSubjectId != "all") ||
        uiState.activeTab == AppTab.SETTINGS

    var lastNonSettingsTab by remember { mutableStateOf(AppTab.HOME) }
    LaunchedEffect(uiState.activeTab) {
        if (uiState.activeTab != AppTab.SETTINGS) {
            lastNonSettingsTab = uiState.activeTab
        }
    }

    BackHandler(enabled = isSubLevelOpen || uiState.activeTab != AppTab.HOME) {
        when {
            uiState.activeLessonId != null -> viewModel.openLesson(null)
            uiState.activeTab == AppTab.SETTINGS -> {
                viewModel.selectTab(lastNonSettingsTab)
            }
            (uiState.activeTab == AppTab.HOME || uiState.activeTab == AppTab.LESSONS) && uiState.selectedSubjectId != "all" -> {
                viewModel.selectSubject("all", navigateToLessons = false)
            }
            else -> {
                viewModel.selectSubject("all", navigateToLessons = false)
                viewModel.selectTab(AppTab.HOME)
            }
        }
    }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    // 4 Primary Bottom Bar Destinations (Home & Lessons completely merged into a single Folder Hub)
    val navTabs = remember(themeController.appLanguage) {
        listOf(
            Triple(AppTab.HOME, Icons.Default.Home, themeController.tr("خانه و درس‌ها", "Home & Lessons")),
            Triple(AppTab.PLANNER, Icons.Default.CalendarMonth, themeController.tr("برنامه", "Planner")),
            Triple(AppTab.PRACTICE, Icons.Default.Quiz, themeController.tr("آزمون‌ها", "Exams")),
            Triple(AppTab.COUNSELING, Icons.Default.Explore, themeController.tr("بیشتر", "More"))
        )
    }

    val barSurfaceColor = MaterialTheme.colorScheme.surface
    val barBorderColor = MaterialTheme.colorScheme.outlineVariant
    val primaryColor = MaterialTheme.colorScheme.primary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val textColor = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant

    val currentSectionTitle = when (uiState.activeTab) {
        AppTab.HOME, AppTab.LESSONS -> if (uiState.selectedSubjectId == "all") {
            themeController.tr("کنکور و فرهنگیان ۱۴۰۶", "Konkoor 1406")
        } else {
            val subName = SubjectCatalog.getSubjectById(uiState.selectedSubjectId).shortTitle.ifBlank {
                SubjectCatalog.getSubjectById(uiState.selectedSubjectId).title
            }
            themeController.tr("پوشه درس $subName", subName)
        }
        AppTab.PLANNER -> themeController.tr("دفتر برنامه‌ریزی", "Study Planner")
        AppTab.PRACTICE -> themeController.tr("آزمون‌ها و کنکورها", "Exams & Tests")
        AppTab.SETTINGS -> themeController.tr("تنظیمات", "Settings")
        AppTab.COUNSELING, AppTab.LAB, AppTab.ROADMAP -> themeController.tr("امکانات و ابزارها", "Tools & Library")
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (uiState.activeLessonId == null) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        TopAppBar(
                            title = {
                                Text(
                                    text = BidiFormatter.applyPreferredDigits(currentSectionTitle),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            navigationIcon = {
                                if (isSubLevelOpen) {
                                    IconButton(
                                        onClick = {
                                            when {
                                                uiState.activeLessonId != null -> viewModel.openLesson(null)
                                                uiState.activeTab == AppTab.SETTINGS -> viewModel.selectTab(lastNonSettingsTab)
                                                else -> viewModel.selectSubject("all", navigateToLessons = false)
                                            }
                                        },
                                        modifier = Modifier.testTag("top_bar_back_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = themeController.tr("بازگشت", "Back"),
                                            tint = textColor
                                        )
                                    }
                                }
                            },
                            actions = {
                                val themeIcon = when (themeController.themeMode) {
                                    AppThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
                                    AppThemeMode.LIGHT -> Icons.Default.LightMode
                                    AppThemeMode.DARK -> Icons.Default.DarkMode
                                }

                                IconButton(
                                    onClick = {
                                        themeController.cycleThemeMode()
                                    },
                                    modifier = Modifier.testTag("action_toggle_theme")
                                ) {
                                    Icon(
                                        imageVector = themeIcon,
                                        contentDescription = themeController.tr("تغییر تم", "Toggle Theme"),
                                        tint = mutedColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        viewModel.openLesson(null)
                                        if (uiState.activeTab == AppTab.SETTINGS) {
                                            viewModel.selectTab(lastNonSettingsTab)
                                        } else {
                                            viewModel.selectTab(AppTab.SETTINGS)
                                        }
                                    },
                                    modifier = Modifier.testTag("nav_tab_settings")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = themeController.tr("تنظیمات", "Settings"),
                                        tint = if (uiState.activeTab == AppTab.SETTINGS) primaryColor else mutedColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = barSurfaceColor,
                                titleContentColor = textColor
                            )
                        )
                        HorizontalDivider(thickness = 0.8.dp, color = barBorderColor.copy(alpha = 0.45f))
                    }
                }
            },
            bottomBar = {
                if (!isWideScreen && uiState.activeLessonId == null) {
                    NavigationBar(
                        containerColor = barSurfaceColor,
                        contentColor = textColor,
                        tonalElevation = 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("app_bottom_nav_bar")
                    ) {
                        navTabs.forEach { (tab, icon, label) ->
                            val isMoreGroup = tab == AppTab.COUNSELING &&
                                uiState.activeTab in setOf(AppTab.COUNSELING, AppTab.LAB, AppTab.ROADMAP)
                            val isHomeGroup = tab == AppTab.HOME &&
                                (uiState.activeTab == AppTab.HOME || uiState.activeTab == AppTab.LESSONS)
                            val isSelected = uiState.activeTab == tab || isMoreGroup || isHomeGroup

                            NavigationBarItem(
                                selected = isSelected,
                                onClick = {
                                    viewModel.openLesson(null)
                                    if (tab == AppTab.HOME) {
                                        viewModel.selectSubject("all", navigateToLessons = false)
                                    }
                                    viewModel.selectTab(tab)
                                },
                                icon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                alwaysShowLabel = true,
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = mutedColor,
                                    unselectedTextColor = mutedColor
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                if (isWideScreen && uiState.activeLessonId == null) {
                    NavigationRail(
                        containerColor = barSurfaceColor,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        navTabs.forEach { (tab, icon, label) ->
                            val isMoreGroup = tab == AppTab.COUNSELING &&
                                uiState.activeTab in setOf(AppTab.COUNSELING, AppTab.LAB, AppTab.ROADMAP)
                            val isHomeGroup = tab == AppTab.HOME &&
                                (uiState.activeTab == AppTab.HOME || uiState.activeTab == AppTab.LESSONS)
                            val isSelected = uiState.activeTab == tab || isMoreGroup || isHomeGroup

                            NavigationRailItem(
                                selected = isSelected,
                                onClick = {
                                    viewModel.openLesson(null)
                                    if (tab == AppTab.HOME) {
                                        viewModel.selectSubject("all", navigateToLessons = false)
                                    }
                                    viewModel.selectTab(tab)
                                },
                                icon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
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
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .then(
                                if (isWideScreen) Modifier.widthIn(max = 920.dp).fillMaxWidth()
                                else Modifier.fillMaxWidth()
                            )
                    ) {
                        AnimatedContent(
                            targetState = uiState.activeTab,
                            transitionSpec = {
                                fadeIn(animationSpec = tween(180)) togetherWith
                                    fadeOut(animationSpec = tween(140))
                            },
                            label = "TabTransition"
                        ) { targetTab ->
                            when (targetTab) {
                                AppTab.HOME, AppTab.LESSONS -> HomeDashboardScreen(
                                    uiState = uiState,
                                    studentDisplayName = userDisplayName,
                                    onSelectSubjectForLessons = { subjectId ->
                                        viewModel.selectSubject(subjectId, navigateToLessons = false)
                                    },
                                    onOpenLesson = { viewModel.openLesson(it) },
                                    onNavigateTab = { viewModel.selectTab(it) },
                                    onSelectGradeFilter = { viewModel.selectGradeFilter(it) },
                                    onSelectSubjectAndGrade = { sub, grade -> viewModel.selectSubjectAndGrade(sub, grade) },
                                    onSaveLessonState = { lesson, isCompleted, isBookmarked, note, mastery ->
                                        viewModel.saveLessonState(lesson, isCompleted, isBookmarked, note, mastery)
                                    }
                                )

                                AppTab.PLANNER -> StudyPlannerAndFarhangianScreen(
                                    uiState = uiState,
                                    onAddTask = { title, subjectId, tag, duration ->
                                        viewModel.addStudyTask(title, subjectId, tag, duration)
                                    },
                                    onToggleTask = { viewModel.toggleStudyTask(it) },
                                    onDeleteTask = { viewModel.deleteStudyTask(it) },
                                    onOpenLesson = { lessonId ->
                                        viewModel.openLesson(lessonId)
                                    },
                                    onSaveLessonState = { lesson, isCompleted, isBookmarked, note, mastery ->
                                        viewModel.saveLessonState(lesson, isCompleted, isBookmarked, note, mastery)
                                    }
                                )

                                AppTab.PRACTICE -> PracticeLeitnerAndQuizScreen(
                                    uiState = uiState,
                                    onAnswerFlashcard = { card, knew -> viewModel.answerFlashcard(card, knew) },
                                    onSubmitExamResult = { id, title, correct, total ->
                                        viewModel.submitExamResult(id, title, correct, total)
                                    }
                                )

                                // SETTINGS is an independent top-level destination, NEVER merged into MoreSectionScreen
                                AppTab.SETTINGS -> SettingsScreen(
                                    currentUserId = currentUserId,
                                    userDisplayName = userDisplayName,
                                    onShowMessage = { msg ->
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    }
                                )

                                AppTab.COUNSELING, AppTab.LAB, AppTab.ROADMAP -> {
                                    val initialSection = when (targetTab) {
                                        AppTab.COUNSELING -> 0 // Hub
                                        AppTab.LAB -> 1       // Labs
                                        AppTab.ROADMAP -> 2   // Roadmap
                                        else -> 0
                                    }
                                    OrganizedMoreSectionScreen(
                                        initialSubSection = initialSection,
                                        uiState = uiState,
                                        viewModel = viewModel,
                                        currentUserId = currentUserId,
                                        userDisplayName = userDisplayName,
                                        onShowMessage = { msg ->
                                            scope.launch { snackbarHostState.showSnackbar(msg) }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

