package com.aistudio.konkoorensani.fhkzqp.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Quiz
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aistudio.konkoorensani.fhkzqp.R
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.SubjectCatalog
import com.aistudio.konkoorensani.fhkzqp.ui.AppTab
import com.aistudio.konkoorensani.fhkzqp.ui.KonkoorViewModel
import com.aistudio.konkoorensani.fhkzqp.ui.components.BidiFormatter
import com.aistudio.konkoorensani.fhkzqp.ui.theme.AppThemeMode
import com.aistudio.konkoorensani.fhkzqp.ui.theme.LocalAppThemeController
import kotlinx.coroutines.launch

private data class NavDestinationItem(
    val tab: AppTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val label: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KonkoorAppScaffold(
    viewModel: KonkoorViewModel,
    currentUserId: String?,
    userDisplayName: String?
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val themeController = LocalAppThemeController.current
    val systemDark = isSystemInDarkTheme()
    themeController.resolveIsDarkTheme(systemDark)

    var isCalmSimpleMode by rememberSaveable { mutableStateOf(false) }

    val isSubLevelOpen = uiState.activeLessonId != null ||
        ((uiState.activeTab == AppTab.HOME || uiState.activeTab == AppTab.LESSONS) && uiState.selectedSubjectId != "all") ||
        uiState.activeTab == AppTab.SETTINGS

    var lastNonSettingsTab by remember { mutableStateOf(AppTab.HOME) }
    LaunchedEffect(uiState.activeTab) {
        if (uiState.activeTab != AppTab.SETTINGS) {
            lastNonSettingsTab = uiState.activeTab
        }
    }

    BackHandler(enabled = isCalmSimpleMode || isSubLevelOpen || uiState.activeTab != AppTab.HOME) {
        when {
            isCalmSimpleMode -> isCalmSimpleMode = false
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

    val navTabs = remember(themeController.appLanguage) {
        listOf(
            NavDestinationItem(
                tab = AppTab.HOME,
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                label = themeController.tr("خانه و درس‌ها", "Home & Lessons")
            ),
            NavDestinationItem(
                tab = AppTab.PLANNER,
                selectedIcon = Icons.Filled.CalendarMonth,
                unselectedIcon = Icons.Outlined.CalendarMonth,
                label = themeController.tr("برنامه‌ریزی", "Planner")
            ),
            NavDestinationItem(
                tab = AppTab.PRACTICE,
                selectedIcon = Icons.Filled.Quiz,
                unselectedIcon = Icons.Outlined.Quiz,
                label = themeController.tr("آزمون و لایتنر", "Exams")
            ),
            NavDestinationItem(
                tab = AppTab.COUNSELING,
                selectedIcon = Icons.Filled.Explore,
                unselectedIcon = Icons.Outlined.Explore,
                label = themeController.tr("ابزارها و بیشتر", "More")
            )
        )
    }

    val barSurfaceColor = MaterialTheme.colorScheme.surface
    val barBorderColor = MaterialTheme.colorScheme.outlineVariant
    val primaryColor = MaterialTheme.colorScheme.primary
    val textColor = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant

    val currentSectionTitle = when (uiState.activeTab) {
        AppTab.HOME, AppTab.LESSONS -> if (uiState.selectedSubjectId == "all") {
            themeController.tr("صفر تا فرهنگیان و کنکور ۱۴۰۶", "Zero to Farhangian 1406")
        } else {
            val subName = SubjectCatalog.getSubjectById(uiState.selectedSubjectId).shortTitle.ifBlank {
                SubjectCatalog.getSubjectById(uiState.selectedSubjectId).title
            }
            themeController.tr("درس $subName", subName)
        }
        AppTab.PLANNER -> themeController.tr("دفتر برنامه‌ریزی و هدف‌گذاری", "Study Planner")
        AppTab.PRACTICE -> themeController.tr("آزمون‌ها و جعبه لایتنر", "Exams & Leitner")
        AppTab.SETTINGS -> themeController.tr("تنظیمات و شخصی‌سازی", "Settings")
        AppTab.COUNSELING, AppTab.LAB, AppTab.ROADMAP -> themeController.tr("کارگاه‌ها، مشاوره و نقشه راه", "Labs & Roadmap")
    }

    val currentSectionSubtitle = when (uiState.activeTab) {
        AppTab.HOME, AppTab.LESSONS -> if (uiState.selectedSubjectId == "all") {
            themeController.tr("جامع‌ترین مرجع دروس انسانی و فرهنگیان", "Complete Humanities & Farhangian Suite")
        } else {
            themeController.tr("مرور درسنامه، نکات کنکوری و تست‌های طبقه‌بندی‌شده", "Lessons, Key Points & Categorized Tests")
        }
        AppTab.PLANNER -> themeController.tr("مدیریت زمان، بودجه‌بندی و برنامه روزانه", "Daily Schedule & Smart Study Blocks")
        AppTab.PRACTICE -> themeController.tr("تست‌زنی زمان‌دار و مرور هوشمند فلش‌کارت‌ها", "Timed Quizzes & Spaced Repetition")
        AppTab.SETTINGS -> themeController.tr("ظاهر برنامه، فونت، پالت رنگی و حساب کاربری", "Appearance, Fonts & Account")
        AppTab.COUNSELING, AppTab.LAB, AppTab.ROADMAP -> themeController.tr("ابزارهای تحلیلی، عروض، قرابت و مصاحبه", "Interactive Labs & Counseling")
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (!isSubLevelOpen) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0xFF0D1A2D)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Image(
                                                painter = painterResource(id = R.drawable.ic_app_logo_minimal),
                                                contentDescription = "لوگوی مینیمال کنکور و فرهنگیان",
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                            )
                                        }
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                        Text(
                                            text = BidiFormatter.applyPreferredDigits(currentSectionTitle),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = textColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = BidiFormatter.applyPreferredDigits(currentSectionSubtitle),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = mutedColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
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
                                        modifier = Modifier
                                            .padding(start = 4.dp)
                                            .testTag("top_bar_back_button")
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                                            border = BorderStroke(1.dp, barBorderColor.copy(alpha = 0.6f))
                                        ) {
                                            Box(
                                                modifier = Modifier.size(36.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                    contentDescription = themeController.tr("بازگشت", "Back"),
                                                    tint = textColor,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { isCalmSimpleMode = !isCalmSimpleMode },
                                    modifier = Modifier.testTag("action_toggle_calm_mode")
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isCalmSimpleMode) primaryColor else primaryColor.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.45f))
                                    ) {
                                        Box(
                                            modifier = Modifier.size(36.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Spa,
                                                contentDescription = if (isCalmSimpleMode) "بازگشت به داشبورد کامل" else "آموزش ساده و از پایه",
                                                tint = if (isCalmSimpleMode) MaterialTheme.colorScheme.onPrimary else primaryColor,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    }
                                }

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
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        border = BorderStroke(1.dp, barBorderColor.copy(alpha = 0.55f))
                                    ) {
                                        Box(
                                            modifier = Modifier.size(36.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = themeIcon,
                                                contentDescription = themeController.tr("تغییر تم", "Toggle Theme"),
                                                tint = mutedColor,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    }
                                }

                                val isSettingsSelected = uiState.activeTab == AppTab.SETTINGS
                                IconButton(
                                    onClick = {
                                        viewModel.openLesson(null)
                                        if (isSettingsSelected) {
                                            viewModel.selectTab(lastNonSettingsTab)
                                        } else {
                                            viewModel.selectTab(AppTab.SETTINGS)
                                        }
                                    },
                                    modifier = Modifier.testTag("nav_tab_settings")
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSettingsSelected) {
                                            primaryColor.copy(alpha = 0.16f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerLow
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSettingsSelected) primaryColor.copy(alpha = 0.45f)
                                            else barBorderColor.copy(alpha = 0.55f)
                                        )
                                    ) {
                                        Box(
                                            modifier = Modifier.size(36.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Settings,
                                                contentDescription = themeController.tr("تنظیمات", "Settings"),
                                                tint = if (isSettingsSelected) primaryColor else mutedColor,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = barSurfaceColor,
                                titleContentColor = textColor
                            )
                        )
                        HorizontalDivider(thickness = 1.dp, color = barBorderColor.copy(alpha = 0.5f))
                    }
                }
            },
            bottomBar = {
                if (!isWideScreen && uiState.activeLessonId == null) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        )
                        NavigationBar(
                            containerColor = barSurfaceColor,
                            tonalElevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("app_bottom_nav_bar")
                        ) {
                            navTabs.forEach { item ->
                                val isMoreGroup = item.tab == AppTab.COUNSELING &&
                                    uiState.activeTab in setOf(AppTab.COUNSELING, AppTab.LAB, AppTab.ROADMAP)
                                val isHomeGroup = item.tab == AppTab.HOME &&
                                    (uiState.activeTab == AppTab.HOME || uiState.activeTab == AppTab.LESSONS)
                                val isSelected = uiState.activeTab == item.tab || isMoreGroup || isHomeGroup

                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = {
                                        viewModel.openLesson(null)
                                        if (item.tab == AppTab.HOME) {
                                            viewModel.selectSubject("all", navigateToLessons = false)
                                        }
                                        viewModel.selectTab(item.tab)
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label,
                                            modifier = Modifier.size(23.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    alwaysShowLabel = true,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${item.tab.name.lowercase()}")
                                )
                            }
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
                        navTabs.forEach { item ->
                            val isMoreGroup = item.tab == AppTab.COUNSELING &&
                                uiState.activeTab in setOf(AppTab.COUNSELING, AppTab.LAB, AppTab.ROADMAP)
                            val isHomeGroup = item.tab == AppTab.HOME &&
                                (uiState.activeTab == AppTab.HOME || uiState.activeTab == AppTab.LESSONS)
                            val isSelected = uiState.activeTab == item.tab || isMoreGroup || isHomeGroup

                            NavigationRailItem(
                                selected = isSelected,
                                onClick = {
                                    viewModel.openLesson(null)
                                    if (item.tab == AppTab.HOME) {
                                        viewModel.selectSubject("all", navigateToLessons = false)
                                    }
                                    viewModel.selectTab(item.tab)
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_tab_${item.tab.name.lowercase()}")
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
                                AppTab.HOME, AppTab.LESSONS -> {
                                    if (isCalmSimpleMode) {
                                        CalmMinimalistStudyPortal(
                                            allLessons = uiState.allLessons,
                                            onExitPortal = { isCalmSimpleMode = false }
                                        )
                                    } else {
                                        HomeDashboardScreen(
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
                                    }
                                }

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

                                AppTab.SETTINGS -> SettingsScreen(
                                    currentUserId = currentUserId,
                                    userDisplayName = userDisplayName,
                                    onShowMessage = { msg ->
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    }
                                )

                                AppTab.COUNSELING, AppTab.LAB, AppTab.ROADMAP -> {
                                    val initialSection = when (targetTab) {
                                        AppTab.COUNSELING -> 0
                                        AppTab.LAB -> 1
                                        AppTab.ROADMAP -> 2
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
