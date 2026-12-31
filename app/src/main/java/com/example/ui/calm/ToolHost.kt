package com.example.ui.calm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.AppTab
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.components.ComprehensiveLexiconAndPoetryHubCard
import com.example.ui.components.HistoryDynastyMemoryVault
import com.example.ui.components.LibraryAndResourcesCatalogView
import com.example.ui.components.SimpleJargonDictionaryCard
import com.example.ui.screens.AddedLessonsScreen
import com.example.ui.screens.CounselingAndMentorshipScreen
import com.example.ui.screens.DiagnosticFlowScreen
import com.example.ui.screens.InteractiveLabsScreen
import com.example.ui.screens.LearningPathScreen
import com.example.ui.screens.MasterKonkoorRoadmapScreen
import com.example.ui.screens.PracticeLeitnerAndQuizScreen
import com.example.ui.screens.ProgressDashboardScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudyPlannerAndFarhangianScreen

/**
 * میزبان ابزارهای قدیمی: هر ابزار زیر یک سربرگ ساده با دکمهٔ بازگشت نشان داده می‌شود.
 * صفحه‌های قدیمی دست‌نخورده‌اند؛ فقط به ناوبری تازه وصل شده‌اند.
 */
@Composable
fun ToolHost(
    route: Route.Tool,
    viewModel: KonkoorViewModel,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    currentUserId: String?,
    userDisplayName: String?,
    onSelectTab: (CalmTab) -> Unit,
    onMessage: (String) -> Unit
) {
    val openLesson: (String) -> Unit = { id -> nav.openLesson(id) }
    val navigateOldTab: (AppTab) -> Unit = { t ->
        when (t) {
            AppTab.HOME -> onSelectTab(CalmTab.TODAY)
            AppTab.LESSONS -> onSelectTab(CalmTab.SUBJECTS)
            AppTab.PRACTICE -> onSelectTab(CalmTab.PRACTICE)
            AppTab.PLANNER -> nav.openPlan()
            AppTab.SETTINGS -> nav.push(Route.Tool(ToolId.ADVANCED_SETTINGS))
            AppTab.ROADMAP -> nav.push(Route.Tool(ToolId.ROADMAP))
            AppTab.LAB -> nav.push(Route.Tool(ToolId.LABS))
            AppTab.COUNSELING -> nav.push(Route.Tool(ToolId.COUNSELING))
        }
    }

    // یک برنامه‌ریز: صفحه‌ی ابزار «برنامه‌ریز هوشمند» و «کارهای روزانه» تکرار امروز › «برنامه» بودند. هر جای قدیمی که هنوز
    // آن‌ها را باز کند، به همان بخش می‌رود (زیر اندروید ۸ که برنامه‌ریز کنکور نیست، فهرست کارهای روزانه می‌ماند).
    if (route.tool == ToolId.PLANNER || (route.tool == ToolId.DAILY_PLAN && com.example.planner.bridge.PlannerLaunch.available)) {
        androidx.compose.runtime.LaunchedEffect(route) {
            nav.pop()
            nav.openPlan()
        }
        return
    }
    // یک گزارش (اندروید ۸ به بالا): «گزارش پیشرفت» همان گزارش برنامه‌ریز است که بخش درس‌ها و تمرین‌های اپ را هم دارد
    if (route.tool == ToolId.PROGRESS_REPORT && com.example.planner.bridge.PlannerLaunch.available) {
        androidx.compose.runtime.LaunchedEffect(route) {
            nav.pop()
            com.example.planner.bridge.PlannerLaunch.openRoute("report_week")
            nav.openPlan()
        }
        return
    }
    if (route.tool == ToolId.ADVANCED_SETTINGS && route.arg?.startsWith("legacy:") != true) {
        // v7-ui: تنظیمات تازهٔ گروه‌بندی‌شده (یک صفحه، هر تنظیم یک بار).
        CalmSettingsScreen(nav)
        return
    }
    if (route.tool == ToolId.ADVANCED_SETTINGS) {
        SettingsScreen(
            currentUserId = currentUserId,
            userDisplayName = userDisplayName,
            onBack = { nav.pop() },
            onShowMessage = onMessage,
            initialPage = route.arg?.removePrefix("legacy:")
        )
        return
    }
    // سالن آزمون (کنکور/فرهنگیان/نهایی) — آرشیو قدیمی با arg = "legacy" همچنان در دسترس است.
    if (route.tool == ToolId.EXAM_ARCHIVE && route.arg != "legacy") {
        com.example.ui.exam.ExamHubScreen(
            onBack = { nav.pop() },
            onOpenLesson = openLesson,
            onOpenLegacyArchive = { nav.push(Route.Tool(ToolId.EXAM_ARCHIVE, "legacy")) },
            onRecordSubject = { sid, title, c, n -> viewModel.submitExamResult(sid, title, c, n) },
            onRunQuiz = { src, n -> nav.push(Route.Quiz(null, n, ordered = src != M28PastQuiz.ALL, source = src)) },
        )
        return
    }
    if (route.tool == ToolId.COUNSELING && route.arg == "m28psych") {
        M28PsychScreen(nav)
        return
    }
    if (route.tool == ToolId.COUNSELING && route.arg == "m28advice") {
        M28AdviceScreen(nav)
        return
    }
    if (route.tool == ToolId.FOCUS_TIMER) {
        M28FocusTimerScreen(viewModel, nav, uiState)
        return
    }
    // v76: Moalem28 DomainsScreen draws its own HeroHeader (no second «همهٔ درس‌ها» header above it)
    if (route.tool == ToolId.ALL_LESSONS && m28Look()) {
        M28DomainsScreen(uiState, nav)
        return
    }
    if (route.tool == ToolId.PATH_100) {
        LearningPathScreen(
            uiState = uiState,
            onOpenLesson = openLesson,
            onOpenExamArchive = { nav.push(Route.Tool(ToolId.EXAM_ARCHIVE)) },
            onBack = { nav.pop() }
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        BackHeader(title = toolTitle(route.tool), subtitle = toolSubtitle(route), onBack = { nav.pop() })
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (route.tool) {
                ToolId.PLANNER -> SmartPlannerAndRoadmapScreen(
                    viewModel = viewModel,
                    uiState = uiState,
                    nav = nav,
                    initialSection = when (route.arg) {
                        "roadmap" -> 1
                        "weekly" -> 2
                        else -> 0
                    }
                )
                ToolId.DAILY_PLAN -> StudyPlannerAndFarhangianScreen(
                    uiState = uiState,
                    onAddTask = { title, subjectId, tag, duration ->
                        viewModel.addStudyTask(title, subjectId, tag, duration)
                    },
                    onToggleTask = { viewModel.toggleStudyTask(it) },
                    onDeleteTask = { viewModel.deleteStudyTask(it) },
                    onOpenLesson = openLesson,
                    onSaveLessonState = { lesson, isCompleted, isBookmarked, note, mastery ->
                        viewModel.saveLessonState(lesson, isCompleted, isBookmarked, note, mastery)
                    },
                    viewModel = viewModel,
                    initialTab = 1,
                    onLoadMoreTasks = { viewModel.loadMoreStudyTasks() },
                    onClearCompletedTasks = { viewModel.clearCompletedStudyTasks() }
                )
                ToolId.ROADMAP -> MasterKonkoorRoadmapScreen(
                    uiState = uiState,
                    onOpenLesson = openLesson,
                    onSelectSubject = { subjectId -> nav.push(Route.Subject(subjectId)) },
                    onNavigateTab = navigateOldTab,
                    onToggleStep = { stepId -> viewModel.toggleRoadmapStep(stepId) }
                )
                ToolId.PATH_100 -> Unit
                ToolId.LIBRARY -> LibraryAndResourcesCatalogView(
                    allLessons = uiState.allLessons,
                    onOpenLesson = openLesson,
                    initialQuery = route.arg.orEmpty()
                )
                ToolId.LABS -> InteractiveLabsScreen(
                    initialLab = route.arg?.toIntOrNull() ?: -1,
                    initialMode = if (route.arg == "lexicon") 3 else 0
                )
                ToolId.COUNSELING -> CounselingAndMentorshipScreen(uiState = uiState, onNavigateTab = navigateOldTab)
                ToolId.ALL_LESSONS -> if (m28Look()) M28DomainsScreen(uiState, nav) else AddedLessonsScreen(uiState = uiState, onOpenLesson = openLesson)
                ToolId.PROGRESS_REPORT -> ProgressDashboardScreen(viewModel = viewModel)
                ToolId.DIAGNOSTIC -> DiagnosticFlowScreen(viewModel = viewModel, uiState = uiState, onOpenLesson = openLesson)
                ToolId.EXAM_ARCHIVE -> PracticeLeitnerAndQuizScreen(
                    uiState = uiState,
                    onAnswerFlashcard = { card, knew -> viewModel.answerFlashcard(card, knew) },
                    onSubmitExamResult = { id, title, correct, total ->
                        viewModel.submitExamResult(id, title, correct, total)
                    },
                    onSubmitExamAttempt = { attempt -> viewModel.submitExamAttempt(attempt) },
                    onLoadMoreExams = { viewModel.loadMoreExamResults() }
                )
                ToolId.ADVANCED_SETTINGS, ToolId.FOCUS_TIMER -> Unit
                ToolId.STAGED_PATH -> StagedLearningPathScreen(onOpenLesson = openLesson)
                ToolId.LEXICON, ToolId.HISTORY_VAULT, ToolId.JARGON -> ScrollingToolColumn {
                    when (route.tool) {
                        ToolId.LEXICON -> ComprehensiveLexiconAndPoetryHubCard()
                        ToolId.HISTORY_VAULT -> HistoryDynastyMemoryVault(accentColor = MaterialTheme.colorScheme.primary)
                        else -> SimpleJargonDictionaryCard(
                            subjectId = route.arg ?: "all",
                            accentColor = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScrollingToolColumn(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        content()
    }
}

/** زیرعنوان سربرگ ابزار وقتی از داخل یک درس باز شده باشد. */
private fun toolSubtitle(route: Route.Tool): String? = when (route.tool) {
    ToolId.JARGON -> route.arg?.takeIf { it != "all" }?.let { com.example.data.curriculum.SubjectCatalog.getSubjectById(it).shortTitle }
    ToolId.LIBRARY -> route.arg?.takeIf { it.isNotBlank() }?.let { "کتاب‌های $it" }
    else -> null
}
