package com.example.ui.calm

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import com.example.ui.svgtext.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.adaptive.MasterSmartPlan
import com.example.data.adaptive.PlannerProfile
import com.example.data.adaptive.SmartBlockKind
import com.example.data.adaptive.SmartRoadmapPlannerEngine
import com.example.data.adaptive.StudentStartLevel
import com.example.data.adaptive.StudyGoalTrack
import com.example.data.adaptive.TimeBlockedSlot
import com.example.data.curriculum.SubjectCatalog
import com.example.data.local.PlannerProfileStore
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import kotlin.math.roundToInt

/**
 * مرکز یکپارچهٔ «برنامه‌ریز هوشمند مو به مو + نقشهٔ راه ۱۴۰۶»:
 * تب ۰: برنامهٔ دقیق ساعتی-دقیقه‌ای امروز با دستورالعمل ۳ گامی، تیک انجام و تنظیم اضطراری
 * تب ۱: نقشهٔ راه تعاملی ۵ فازی متصل به تمام ۱۰۰ ایستگاه مسیر و درصد پیشرفت واقعی
 * تب ۲: جدول ۷ روز هفته (شنبه تا جمعه) + توزیع هوشمند زمان بر اساس ضرایب رسمی ۱۴۰۶
 */
@Composable
fun SmartPlannerAndRoadmapScreen(
    viewModel: KonkoorViewModel,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    initialSection: Int = 0
) {
    if (com.example.ui.theme.isMinimalUi()) SmartPlannerAndRoadmapScreenMinimal(viewModel = viewModel, uiState = uiState, nav = nav, initialSection = initialSection) else SmartPlannerAndRoadmapScreenClassic(viewModel = viewModel, uiState = uiState, nav = nav, initialSection = initialSection)
}

@Composable
private fun SmartPlannerAndRoadmapScreenClassic(
    viewModel: KonkoorViewModel,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    initialSection: Int = 0
) {
    val context = LocalContext.current
    val store = remember(context) { PlannerProfileStore(context) }
    var profile by remember { mutableStateOf(store.loadProfile()) }
    var completedSlotIds by remember { mutableStateOf(store.loadTodayCompletedSlots()) }
    var selectedSection by rememberSaveable(initialSection) { mutableIntStateOf(initialSection.coerceIn(0, 2)) }
    var showConfigurator by remember { mutableStateOf(false) }
    var showAddTaskDialog by remember { mutableStateOf(false) }

    val reviewQueue by viewModel.adaptiveReviewQueue.collectAsStateWithLifecycle()

    val masterPlan = remember(
        profile,
        uiState.allLessons,
        uiState.lessonProgressMap,
        reviewQueue,
        uiState.examResults,
        completedSlotIds
    ) {
        SmartRoadmapPlannerEngine.buildMasterPlan(
            profile = profile,
            allLessons = uiState.allLessons,
            lessonProgressMap = uiState.lessonProgressMap,
            dueReviews = reviewQueue,
            examResults = uiState.examResults,
            completedTodaySlotIds = completedSlotIds
        )
    }

    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.red < 0.5f

    val updateProfile: (PlannerProfile) -> Unit = { updated ->
        profile = updated
        store.saveProfile(updated)
    }

    val toggleSlotDone: (TimeBlockedSlot) -> Unit = { slot ->
        completedSlotIds = store.toggleTodaySlot(slot.id)
        // اگر بلوک به یک درس واقعی وصل است، وضعیت تکمیل آن را با کل برنامه همگام کن
        val lid = slot.lessonId
        if (lid != null) {
            val lesson = uiState.allLessons.firstOrNull { it.id == lid }
            if (lesson != null) {
                val prev = uiState.lessonProgressMap[lid]
                val nowDone = !slot.isCompleted
                viewModel.saveLessonState(
                    lesson = lesson,
                    isCompleted = nowDone,
                    isBookmarked = prev?.isBookmarked ?: false,
                    userNote = prev?.userNote ?: "",
                    masteryPercent = if (nowDone) maxOf(prev?.masteryPercent ?: 0, 80) else (prev?.masteryPercent ?: 0)
                )
            }
        }
    }

    val openSlotTarget: (TimeBlockedSlot) -> Unit = { slot ->
        when {
            slot.lessonId != null -> nav.openLesson(slot.lessonId)
            slot.kind == SmartBlockKind.SPACED_REVIEW -> nav.push(Route.Review)
            slot.kind == SmartBlockKind.MOCK_AND_ANALYSIS || slot.kind == SmartBlockKind.TIMED_TEST ->
                nav.push(Route.Tool(ToolId.EXAM_ARCHIVE))
            else -> nav.push(Route.PickSubject(forQuiz = true))
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("smart_planner_roadmap_screen"),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        // ── سربرگ و کارت فرماندهی هوشمند ──
        item(key = "planner_hero") {
            SmartPlannerHeroHeader(
                plan = masterPlan,
                isDark = isDark,
                configExpanded = showConfigurator,
                onToggleConfig = { showConfigurator = !showConfigurator }
            )
        }

        // ── پنل شخصی‌سازی هوشمند (هدف، سطح، ساعت روزانه، ساعت شروع، نقاط ضعف) ──
        item(key = "planner_configurator") {
            AnimatedVisibility(
                visible = showConfigurator,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                SmartProfileConfiguratorCard(
                    profile = profile,
                    onUpdate = updateProfile,
                    onClose = { showConfigurator = false }
                )
            }
        }

        // ── سوئیچر ۳ بخشی مدرن (برنامه امروز / نقشه راه / هفتگی و ضرایب) ──
        item(key = "planner_section_tabs") {
            Spacer(Modifier.height(14.dp))
            PlannerSectionSwitcher(
                selected = selectedSection,
                onSelect = { selectedSection = it }
            )
            Spacer(Modifier.height(14.dp))
        }

        when (selectedSection) {
            0 -> {
                // ── تایمر زندهٔ تمرکز (پومودورو) متصل به گزارش تمرکز امروز ──
                item(key = "today_live_focus_timer") {
                    LiveFocusTimerStripCard(viewModel = viewModel)
                    Spacer(Modifier.height(10.dp))
                }

                // ── توصیه مشاوره‌ای هوشمند امروز ──
                item(key = "today_coaching_banner") {
                    SmartCoachingAdviceBanner(
                        advice = masterPlan.smartCoachingAdvice,
                        emergencyHalfMode = profile.emergencyHalfMode,
                        onToggleEmergency = {
                            updateProfile(profile.copy(emergencyHalfMode = !profile.emergencyHalfMode))
                        },
                        onAddPersonalTask = { showAddTaskDialog = true }
                    )
                    Spacer(Modifier.height(12.dp))
                }

                // ── تایم‌لاین مو به موی ساعت‌به‌ساعت امروز ──
                item(key = "today_timeline_title") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = ScreenPadding, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "برنامهٔ مو به موی ${masterPlan.todaySchedule.dayName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.onBackground
                        )
                        StatusPill(
                            text = "${faDigits(masterPlan.todaySchedule.totalStudyMinutes / 60)} ساعت و ${faDigits(masterPlan.todaySchedule.totalStudyMinutes % 60)} دقیقه • ${faDigits(masterPlan.todaySchedule.totalRecommendedTests)} تست",
                            color = colors.primary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                }

                items(masterPlan.todaySchedule.slots, key = { it.id }) { slot ->
                    TimeBlockedSlotCard(
                        slot = slot,
                        onToggleDone = { toggleSlotDone(slot) },
                        onStartSlot = { openSlotTarget(slot) }
                    )
                }

                // ── کارهای شخصی اضافه‌شده توسط کاربر ──
                item(key = "personal_tasks_section") {
                    Spacer(Modifier.height(10.dp))
                    PersonalTasksCompactSection(
                        uiState = uiState,
                        onAddClick = { showAddTaskDialog = true },
                        onToggleTask = { viewModel.toggleStudyTask(it) },
                        onDeleteTask = { viewModel.deleteStudyTask(it) },
                        onOpenCalendar = { nav.push(Route.Tool(ToolId.DAILY_PLAN)) }
                    )
                }
            }

            1 -> {
                // ── نقشهٔ راه ۵ فازی تعاملی ۱۴۰۶ ──
                smartRoadmapSectionItems(
                    plan = masterPlan,
                    onOpenLesson = { nav.openLesson(it) },
                    onOpenLegacyTree = { nav.push(Route.Tool(ToolId.ROADMAP)) },
                    onOpenFullPath100 = { nav.push(Route.Tool(ToolId.PATH_100)) }
                )
            }

            else -> {
                // ── برنامه ۷ روزهٔ هفته + تخمین تراز ۱۴۰۶ + توزیع ضرایب واقعی ──
                weeklyAndCoefficientsSectionItems(
                    plan = masterPlan,
                    examResults = uiState.examResults,
                    onOpenLesson = { nav.openLesson(it) },
                    onOpenExamArchive = { nav.push(Route.Tool(ToolId.EXAM_ARCHIVE)) },
                    onOpenShamsiCalendar = { nav.push(Route.Tool(ToolId.DAILY_PLAN)) }
                )
            }
        }
    }

    if (showAddTaskDialog) {
        AddPersonalStudyTaskDialog(
            onDismiss = { showAddTaskDialog = false },
            onSave = { title, subjectId, minutes ->
                viewModel.addStudyTask(title, subjectId, "برنامه شخصی", minutes)
                showAddTaskDialog = false
            }
        )
    }
}

@Composable
private fun SmartPlannerAndRoadmapScreenMinimal(
    viewModel: KonkoorViewModel,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    initialSection: Int = 0
) {
    val context = LocalContext.current
    val store = remember(context) { PlannerProfileStore(context) }
    var profile by remember { mutableStateOf(store.loadProfile()) }
    var completedSlotIds by remember { mutableStateOf(store.loadTodayCompletedSlots()) }
    var selectedSection by rememberSaveable(initialSection) { mutableIntStateOf(initialSection.coerceIn(0, 2)) }
    var showConfigurator by remember { mutableStateOf(false) }
    var showAddTaskDialog by remember { mutableStateOf(false) }

    val reviewQueue by viewModel.adaptiveReviewQueue.collectAsStateWithLifecycle()

    val masterPlan = remember(
        profile,
        uiState.allLessons,
        uiState.lessonProgressMap,
        reviewQueue,
        uiState.examResults,
        completedSlotIds
    ) {
        SmartRoadmapPlannerEngine.buildMasterPlan(
            profile = profile,
            allLessons = uiState.allLessons,
            lessonProgressMap = uiState.lessonProgressMap,
            dueReviews = reviewQueue,
            examResults = uiState.examResults,
            completedTodaySlotIds = completedSlotIds
        )
    }

    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.red < 0.5f

    val updateProfile: (PlannerProfile) -> Unit = { updated ->
        profile = updated
        store.saveProfile(updated)
    }

    val toggleSlotDone: (TimeBlockedSlot) -> Unit = { slot ->
        completedSlotIds = store.toggleTodaySlot(slot.id)
        // اگر بلوک به یک درس واقعی وصل است، وضعیت تکمیل آن را با کل برنامه همگام کن
        val lid = slot.lessonId
        if (lid != null) {
            val lesson = uiState.allLessons.firstOrNull { it.id == lid }
            if (lesson != null) {
                val prev = uiState.lessonProgressMap[lid]
                val nowDone = !slot.isCompleted
                viewModel.saveLessonState(
                    lesson = lesson,
                    isCompleted = nowDone,
                    isBookmarked = prev?.isBookmarked ?: false,
                    userNote = prev?.userNote ?: "",
                    masteryPercent = if (nowDone) maxOf(prev?.masteryPercent ?: 0, 80) else (prev?.masteryPercent ?: 0)
                )
            }
        }
    }

    val openSlotTarget: (TimeBlockedSlot) -> Unit = { slot ->
        when {
            slot.lessonId != null -> nav.openLesson(slot.lessonId)
            slot.kind == SmartBlockKind.SPACED_REVIEW -> nav.push(Route.Review)
            slot.kind == SmartBlockKind.MOCK_AND_ANALYSIS || slot.kind == SmartBlockKind.TIMED_TEST ->
                nav.push(Route.Tool(ToolId.EXAM_ARCHIVE))
            else -> nav.push(Route.PickSubject(forQuiz = true))
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("smart_planner_roadmap_screen"),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        // ── سربرگ و کارت فرماندهی هوشمند ──
        item(key = "planner_hero") {
            SmartPlannerHeroHeader(
                plan = masterPlan,
                isDark = isDark,
                configExpanded = showConfigurator,
                onToggleConfig = { showConfigurator = !showConfigurator }
            )
        }

        // ── پنل شخصی‌سازی هوشمند (هدف، سطح، ساعت روزانه، ساعت شروع، نقاط ضعف) ──
        item(key = "planner_configurator") {
            AnimatedVisibility(
                visible = showConfigurator,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                SmartProfileConfiguratorCard(
                    profile = profile,
                    onUpdate = updateProfile,
                    onClose = { showConfigurator = false }
                )
            }
        }

        // ── سوئیچر ۳ بخشی مدرن (برنامه امروز / نقشه راه / هفتگی و ضرایب) ──
        item(key = "planner_section_tabs") {
            Spacer(Modifier.height(14.dp))
            PlannerSectionSwitcher(
                selected = selectedSection,
                onSelect = { selectedSection = it }
            )
            Spacer(Modifier.height(14.dp))
        }

        when (selectedSection) {
            0 -> {
                // ── تایمر زندهٔ تمرکز (پومودورو) متصل به گزارش تمرکز امروز ──
                item(key = "today_live_focus_timer") {
                    LiveFocusTimerStripCard(viewModel = viewModel)
                    Spacer(Modifier.height(10.dp))
                }

                // ── توصیه مشاوره‌ای هوشمند امروز ──
                item(key = "today_coaching_banner") {
                    SmartCoachingAdviceBanner(
                        advice = masterPlan.smartCoachingAdvice,
                        emergencyHalfMode = profile.emergencyHalfMode,
                        onToggleEmergency = {
                            updateProfile(profile.copy(emergencyHalfMode = !profile.emergencyHalfMode))
                        },
                        onAddPersonalTask = { showAddTaskDialog = true }
                    )
                    Spacer(Modifier.height(12.dp))
                }

                // ── تایم‌لاین مو به موی ساعت‌به‌ساعت امروز ──
                item(key = "today_timeline_title") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = ScreenPadding, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "برنامهٔ مو به موی ${masterPlan.todaySchedule.dayName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onBackground
                        )
                        StatusPill(
                            text = "${faDigits(masterPlan.todaySchedule.totalStudyMinutes / 60)} ساعت و ${faDigits(masterPlan.todaySchedule.totalStudyMinutes % 60)} دقیقه • ${faDigits(masterPlan.todaySchedule.totalRecommendedTests)} تست",
                            color = colors.primary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                }

                val currentSlotId = masterPlan.todaySchedule.slots.firstOrNull { !it.isCompleted && it.kind != SmartBlockKind.SHORT_BREAK }?.id
                items(masterPlan.todaySchedule.slots, key = { it.id }) { slot ->
                    androidx.compose.runtime.CompositionLocalProvider(LocalMinimalEmphasis provides (slot.id == currentSlotId)) {
                        TimeBlockedSlotCard(
                            slot = slot,
                            onToggleDone = { toggleSlotDone(slot) },
                            onStartSlot = { openSlotTarget(slot) }
                        )
                    }
                }

                // ── کارهای شخصی اضافه‌شده توسط کاربر ──
                item(key = "personal_tasks_section") {
                    Spacer(Modifier.height(10.dp))
                    PersonalTasksCompactSection(
                        uiState = uiState,
                        onAddClick = { showAddTaskDialog = true },
                        onToggleTask = { viewModel.toggleStudyTask(it) },
                        onDeleteTask = { viewModel.deleteStudyTask(it) },
                        onOpenCalendar = { nav.push(Route.Tool(ToolId.DAILY_PLAN)) }
                    )
                }
            }

            1 -> {
                // ── نقشهٔ راه ۵ فازی تعاملی ۱۴۰۶ ──
                smartRoadmapSectionItems(
                    plan = masterPlan,
                    onOpenLesson = { nav.openLesson(it) },
                    onOpenLegacyTree = { nav.push(Route.Tool(ToolId.ROADMAP)) },
                    onOpenFullPath100 = { nav.push(Route.Tool(ToolId.PATH_100)) }
                )
            }

            else -> {
                // ── برنامه ۷ روزهٔ هفته + تخمین تراز ۱۴۰۶ + توزیع ضرایب واقعی ──
                weeklyAndCoefficientsSectionItems(
                    plan = masterPlan,
                    examResults = uiState.examResults,
                    onOpenLesson = { nav.openLesson(it) },
                    onOpenExamArchive = { nav.push(Route.Tool(ToolId.EXAM_ARCHIVE)) },
                    onOpenShamsiCalendar = { nav.push(Route.Tool(ToolId.DAILY_PLAN)) }
                )
            }
        }
    }

    if (showAddTaskDialog) {
        AddPersonalStudyTaskDialog(
            onDismiss = { showAddTaskDialog = false },
            onSave = { title, subjectId, minutes ->
                viewModel.addStudyTask(title, subjectId, "برنامه شخصی", minutes)
                showAddTaskDialog = false
            }
        )
    }
}

@Composable
private fun SmartPlannerHeroHeader(
    plan: MasterSmartPlan,
    isDark: Boolean,
    configExpanded: Boolean,
    onToggleConfig: () -> Unit
) {
    if (com.example.ui.theme.isMinimalUi()) SmartPlannerHeroHeaderMinimal(plan = plan, isDark = isDark, configExpanded = configExpanded, onToggleConfig = onToggleConfig) else SmartPlannerHeroHeaderClassic(plan = plan, isDark = isDark, configExpanded = configExpanded, onToggleConfig = onToggleConfig)
}

@Composable
private fun SmartPlannerHeroHeaderClassic(
    plan: MasterSmartPlan,
    isDark: Boolean,
    configExpanded: Boolean,
    onToggleConfig: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val studySlots = remember(plan.todaySchedule.slots) {
        plan.todaySchedule.slots.filter { it.kind != SmartBlockKind.SHORT_BREAK }
    }
    val doneSlots = studySlots.count { it.isCompleted }
    val todayFraction = if (studySlots.isEmpty()) 0f else doneSlots.toFloat() / studySlots.size
    val heroStart = remember(colors.primary, isDark) {
        if (isDark) lerp(colors.primary, Color(0xFF0F172A), 0.45f)
        else lerp(colors.primary, Color(0xFF0B3B49), 0.25f)
    }
    val heroEnd = remember(heroStart) { lerp(heroStart, Color(0xFF090E1A), 0.45f) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = ScreenPadding, top = 16.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color.Transparent,
            shadowElevation = if (isDark) 0.dp else 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(heroStart, heroEnd)))
                    .drawBehind {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = size.maxDimension * 0.40f,
                            center = Offset(size.width * 0.12f, size.height * 0.15f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.05f),
                            radius = size.maxDimension * 0.30f,
                            center = Offset(size.width * 0.90f, size.height * 0.92f)
                        )
                    }
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "برنامه‌ریز هوشمند و نقشهٔ راه",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "${plan.profile.goal.shortTitle} • ${plan.profile.level.title} • روزی ${faDigits(plan.profile.dailyHours)} ساعت",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        ProgressRing(
                            fraction = todayFraction,
                            size = 54.dp,
                            stroke = 5.5.dp,
                            label = "${faDigits((todayFraction * 100).toInt())}٪",
                            barColor = Color(0xFF34D399)
                        )
                    }

                    // شمارش معکوس واقعی نهایی و کنکور ۱۴۰۶ + پیشرفت کل مسیر
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HeroMetricPill(
                            label = "تا نهایی ۱۴۰۶",
                            value = "${faDigits(plan.daysToNahaee1406)} روز",
                            modifier = Modifier.weight(1f)
                        )
                        HeroMetricPill(
                            label = "تا کنکور ۱۴۰۶",
                            value = "${faDigits(plan.daysToKonkoor1406)} روز",
                            modifier = Modifier.weight(1f)
                        )
                        HeroMetricPill(
                            label = "تکمیل نقشه راه",
                            value = "${faDigits((plan.overallRoadmapFraction * 100).toInt())}٪",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Surface(
                        onClick = onToggleConfig,
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = if (configExpanded) 0.26f else 0.16f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("planner_toggle_config_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = "تنظیم هوشمند برنامه",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (configExpanded) "بستن تنظیمات شخصی‌سازی" else "شخصی‌سازی هدف، ساعت مطالعه و نقاط ضعف",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Icon(
                                imageVector = if (configExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartPlannerHeroHeaderMinimal(
    plan: MasterSmartPlan,
    isDark: Boolean,
    configExpanded: Boolean,
    onToggleConfig: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val studySlots = remember(plan.todaySchedule.slots) {
        plan.todaySchedule.slots.filter { it.kind != SmartBlockKind.SHORT_BREAK }
    }
    val doneSlots = studySlots.count { it.isCompleted }
    val todayFraction = if (studySlots.isEmpty()) 0f else doneSlots.toFloat() / studySlots.size

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = ScreenPadding, top = 16.dp)
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            // ui-clarity: عنوان «برنامه‌ریز» در نوار بالا آمده؛ عنوان دوم فقط بیرون از میزبان دیده می‌شود.
                            if (LocalMinimalHostTitle.current == null) {
                                Text(
                                    text = "برنامه‌ریز هوشمند و نقشهٔ راه",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(3.dp))
                            }
                            Text(
                                text = "${plan.profile.goal.shortTitle} • ${plan.profile.level.title} • روزی ${faDigits(plan.profile.dailyHours)} ساعت",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            // ui-clarity: سومین تراشه («تکمیل نقشه راه») به یک خط متنی آرام تبدیل شد (حداکثر ۲ تراشه).
                            Text(
                                text = "${MinimalNames.PHASES_PROGRESS}: ${faDigits((plan.overallRoadmapFraction * 100).toInt())}٪",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                modifier = Modifier.testTag("planner_phases_progress")
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        ProgressRing(
                            fraction = todayFraction,
                            size = 54.dp,
                            stroke = 5.5.dp,
                            label = "${faDigits((todayFraction * 100).toInt())}٪",
                            barColor = MaterialTheme.colorScheme.primary
                        )
                    }

                    // شمارش معکوس واقعی نهایی و کنکور ۱۴۰۶ + پیشرفت کل مسیر
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HeroMetricPill(
                            label = "تا نهایی ۱۴۰۶",
                            value = "${faDigits(plan.daysToNahaee1406)} روز",
                            modifier = Modifier.weight(1f)
                        )
                        HeroMetricPill(
                            label = "تا کنکور ۱۴۰۶",
                            value = "${faDigits(plan.daysToKonkoor1406)} روز",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Surface(
                        onClick = onToggleConfig,
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("planner_toggle_config_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = "تنظیم هوشمند برنامه",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (configExpanded) "بستن تنظیمات شخصی‌سازی" else "شخصی‌سازی هدف، ساعت مطالعه و نقاط ضعف",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Icon(
                                imageVector = if (configExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMetricPill(label: String, value: String, modifier: Modifier = Modifier) {
    if (com.example.ui.theme.isMinimalUi()) HeroMetricPillMinimal(label = label, value = value, modifier = modifier) else HeroMetricPillClassic(label = label, value = value, modifier = modifier)
}

@Composable
private fun HeroMetricPillClassic(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.14f),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.80f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HeroMetricPillMinimal(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SmartProfileConfiguratorCard(
    profile: PlannerProfile,
    onUpdate: (PlannerProfile) -> Unit,
    onClose: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val weakOptions = remember {
        listOf(
            "math" to "ریاضی",
            "arabic" to "عربی",
            "fonoon" to "فنون و عروض",
            "philosophy" to "فلسفه و منطق",
            "english" to "زبان انگلیسی",
            "farsi" to "فارسی نهایی",
            "farhangian" to "فرهنگیان",
            "economics" to "اقتصاد"
        )
    }
    val startHours = listOf(6, 8, 10, 14, 17)

    Spacer(Modifier.height(12.dp))
    CalmCard(
        modifier = Modifier
            .padding(horizontal = ScreenPadding)
            .testTag("planner_config_card"),
        accentBorder = colors.primary,
        contentPadding = PaddingValues(16.dp)
    ) {
        Text(
            text = "۱. هدف اصلی تو در ۱۴۰۶ چیست؟",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface
        )
        Spacer(Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StudyGoalTrack.entries.forEach { goal ->
                FilterChip(
                    selected = profile.goal == goal,
                    onClick = { onUpdate(profile.copy(goal = goal)) },
                    label = { Text(goal.shortTitle, fontWeight = FontWeight.SemiBold) }
                )
            }
        }
        Text(
            text = profile.goal.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant
        )

        Spacer(Modifier.height(14.dp))
        Text(
            text = "۲. الان در چه سطحی هستی؟",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface
        )
        Spacer(Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StudentStartLevel.entries.forEach { lvl ->
                FilterChip(
                    selected = profile.level == lvl,
                    onClick = { onUpdate(profile.copy(level = lvl)) },
                    label = { Text(lvl.title, fontWeight = FontWeight.SemiBold) }
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "۳. توان مطالعهٔ واقعی روزانه:",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface
            )
            StatusPill(
                text = "${faDigits(profile.dailyHours)} ساعت در روز",
                color = colors.primary
            )
        }
        Slider(
            value = profile.dailyHours.toFloat(),
            onValueChange = { onUpdate(profile.copy(dailyHours = it.roundToInt().coerceIn(2, 12))) },
            valueRange = 2f..12f,
            steps = 9,
            modifier = Modifier.testTag("planner_daily_hours_slider")
        )

        Spacer(Modifier.height(8.dp))
        Text(
            text = "۴. ساعت شروع اولین بلوک مطالعه:",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            startHours.forEach { hr ->
                FilterChip(
                    selected = profile.startHour == hr,
                    onClick = { onUpdate(profile.copy(startHour = hr)) },
                    label = { Text("${faDigits(hr)}:۰۰") }
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(
            text = "۵. دروس ضعیف تو (+۴۰٪ سهم بیشتر در برنامه):",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface
        )
        Spacer(Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            weakOptions.forEach { (id, label) ->
                val active = id in profile.weakSubjectIds
                FilterChip(
                    selected = active,
                    onClick = {
                        val next = if (active) profile.weakSubjectIds - id
                        else if (profile.weakSubjectIds.size < 4) profile.weakSubjectIds + id
                        else profile.weakSubjectIds
                        onUpdate(profile.copy(weakSubjectIds = next))
                    },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (com.example.ui.theme.isMinimalUi()) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color(0xFFDC2626).copy(alpha = 0.16f),
                        selectedLabelColor = if (com.example.ui.theme.isMinimalUi()) MaterialTheme.colorScheme.primary else Color(0xFFDC2626)
                    )
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Button(
            onClick = onClose,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("ذخیره و به‌روزرسانی آنی برنامه", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PlannerSectionSwitcher(
    selected: Int,
    onSelect: (Int) -> Unit
) {
    if (com.example.ui.theme.isMinimalUi()) PlannerSectionSwitcherMinimal(selected = selected, onSelect = onSelect) else PlannerSectionSwitcherClassic(selected = selected, onSelect = onSelect)
}

@Composable
private fun PlannerSectionSwitcherClassic(
    selected: Int,
    onSelect: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val tabs = listOf(
        Triple(0, "برنامهٔ امروز", Icons.Filled.Schedule),
        Triple(1, "نقشهٔ راه ۱۴۰۶", Icons.Filled.Explore),
        Triple(2, "هفتگی و ضرایب", Icons.Filled.CalendarMonth)
    )
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEach { (idx, label, icon) ->
                val isSelected = selected == idx
                Surface(
                    onClick = { onSelect(idx) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) colors.primary else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("planner_tab_$idx")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) colors.onPrimary else colors.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (isSelected) colors.onPrimary else colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlannerSectionSwitcherMinimal(
    selected: Int,
    onSelect: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val tabs = listOf(
        // ui-clarity: نام‌های یکدست («نقشهٔ راه ۱۴۰۶» نام ابزار ۲۰ گامی است؛ اینجا ۵ فاز است)
        Triple(0, MinimalNames.PLANNER_TODAY_TAB, Icons.Filled.Schedule),
        Triple(1, MinimalNames.PLANNER_PHASES, Icons.Filled.Explore),
        Triple(2, "هفتگی و ضرایب", Icons.Filled.CalendarMonth)
    )
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEach { (idx, label, icon) ->
                val isSelected = selected == idx
                Surface(
                    onClick = { onSelect(idx) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) colors.primary else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("planner_tab_$idx")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) colors.onPrimary else colors.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (isSelected) colors.onPrimary else colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartCoachingAdviceBanner(
    advice: String,
    emergencyHalfMode: Boolean,
    onToggleEmergency: () -> Unit,
    onAddPersonalTask: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    CalmCard(
        modifier = Modifier.padding(horizontal = ScreenPadding),
        accentBorder = colors.tertiary,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SvgIconBox(
                icon = Icons.Filled.AutoAwesome,
                tint = colors.tertiary,
                size = 36.dp,
                iconSize = 19.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "تحلیل هوشمند امروز برای تو",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = advice,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onToggleEmergency,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .testTag("planner_emergency_half_btn")
            ) {
                Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (emergencyHalfMode) "بازگشت به برنامه کامل" else "وقتم کم شد (فشرده)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(
                onClick = onAddPersonalTask,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                modifier = Modifier
                    .height(42.dp)
                    .testTag("planner_add_personal_task_btn")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "کار شخصی",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
internal fun TimeBlockedSlotCard(
    slot: TimeBlockedSlot,
    onToggleDone: () -> Unit,
    onStartSlot: () -> Unit
) {
    if (com.example.ui.theme.isMinimalUi()) TimeBlockedSlotCardMinimal(slot = slot, onToggleDone = onToggleDone, onStartSlot = onStartSlot) else TimeBlockedSlotCardClassic(slot = slot, onToggleDone = onToggleDone, onStartSlot = onStartSlot)
}

@Composable
private fun TimeBlockedSlotCardClassic(
    slot: TimeBlockedSlot,
    onToggleDone: () -> Unit,
    onStartSlot: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var expanded by remember(slot.id) { mutableStateOf(false) }

    if (slot.kind == SmartBlockKind.SHORT_BREAK) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ScreenPadding, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "${slot.startClock} – ${slot.endClock}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onSurfaceVariant
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Coffee,
                        contentDescription = null,
                        tint = Color(0xFFD97706),
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${slot.title} (${faDigits(slot.durationMinutes)} دقیقه)",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        return
    }

    val kindAccent = when (slot.kind) {
        SmartBlockKind.SPACED_REVIEW -> Color(0xFFD97706)
        SmartBlockKind.PREREQUISITE_FIX -> Color(0xFFDC2626)
        SmartBlockKind.DEEP_STUDY -> SubjectCatalog.getSubjectById(slot.subjectId).color
        SmartBlockKind.TIMED_TEST -> Color(0xFF7C3AED)
        SmartBlockKind.NAHAEE_WRITING -> Color(0xFF0D9488)
        SmartBlockKind.FARHANGIAN_SPECIAL -> Color(0xFF2563EB)
        SmartBlockKind.MOCK_AND_ANALYSIS -> Color(0xFF4F46E5)
        SmartBlockKind.SHORT_BREAK -> colors.outline
    }

    CalmCard(
        modifier = Modifier
            .padding(horizontal = ScreenPadding, vertical = 5.dp)
            .testTag("smart_slot_${slot.id}"),
        accentBorder = if (slot.isCompleted) CalmSuccess else kindAccent,
        contentPadding = PaddingValues(14.dp)
    ) {
        // ردیف ساعت + نشان نوع بلوک + دکمه تیک انجام
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = kindAccent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "${slot.startClock} تا ${slot.endClock}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = kindAccent,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                StatusPill(
                    text = slot.kind.label,
                    color = kindAccent
                )
            }

            IconButton(
                onClick = onToggleDone,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("toggle_slot_${slot.id}")
            ) {
                Icon(
                    imageVector = if (slot.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = if (slot.isCompleted) "انجام شد" else "علامت‌گذاری به‌عنوان انجام‌شده",
                    tint = if (slot.isCompleted) CalmSuccess else colors.outline,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // عنوان درس و متادیتا
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SubjectSvgBadge(subjectId = slot.subjectId, size = 40.dp, iconSize = 20.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = slot.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (slot.isCompleted) colors.onSurface.copy(alpha = 0.6f) else colors.onSurface,
                    textDecoration = if (slot.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = buildString {
                        append(slot.subjectTitle)
                        append(" • ")
                        append("${faDigits(slot.durationMinutes)} دقیقه")
                        if (slot.recommendedTests > 0) {
                            append(" • ${faDigits(slot.recommendedTests)} تست")
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = "چرا الان؟ ${slot.rationale}",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant
        )

        // دستورالعمل مو به مو (قابل باز و بسته شدن)
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceVariant.copy(alpha = 0.55f))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "دستورالعمل مو به موی این بلوک:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = kindAccent
                )
                slot.microSteps.forEach { step ->
                    Text(
                        text = step,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurface
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onStartSlot,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = kindAccent,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .testTag("start_slot_${slot.id}")
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(5.dp))
                Text(
                    text = when {
                        slot.lessonId != null -> "شروع درسنامه"
                        slot.kind == SmartBlockKind.SPACED_REVIEW -> "شروع مرور لایتنر"
                        else -> "ورود به آزمون و تست"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
            OutlinedButton(
                onClick = { expanded = !expanded },
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.height(42.dp)
            ) {
                Text(
                    text = if (expanded) "بستن گام‌ها" else "گام‌های اجرا",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Spacer(Modifier.width(3.dp))
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun TimeBlockedSlotCardMinimal(
    slot: TimeBlockedSlot,
    onToggleDone: () -> Unit,
    onStartSlot: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var expanded by remember(slot.id) { mutableStateOf(false) }

    if (slot.kind == SmartBlockKind.SHORT_BREAK) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ScreenPadding, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "${slot.startClock} – ${slot.endClock}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onSurfaceVariant
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Coffee,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${slot.title} (${faDigits(slot.durationMinutes)} دقیقه)",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        return
    }

    val kindAccent = when (slot.kind) {
        // minimal-ui: یک رنگ تأکیدی؛ استراحت خنثی.
        SmartBlockKind.SHORT_BREAK -> colors.outline
        else -> colors.primary
    }

    CalmCard(
        modifier = Modifier
            .padding(horizontal = ScreenPadding, vertical = 5.dp)
            .testTag("smart_slot_${slot.id}"),
        accentBorder = if (slot.isCompleted) MaterialTheme.colorScheme.primary else kindAccent,
        contentPadding = PaddingValues(14.dp)
    ) {
        // ردیف ساعت + نشان نوع بلوک + دکمه تیک انجام
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = kindAccent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "${slot.startClock} تا ${slot.endClock}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = kindAccent,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                StatusPill(
                    text = slot.kind.label,
                    color = kindAccent
                )
            }

            IconButton(
                onClick = onToggleDone,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("toggle_slot_${slot.id}")
            ) {
                Icon(
                    imageVector = if (slot.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = if (slot.isCompleted) "انجام شد" else "علامت‌گذاری به‌عنوان انجام‌شده",
                    tint = if (slot.isCompleted) MaterialTheme.colorScheme.primary else colors.outline,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // عنوان درس و متادیتا
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SubjectSvgBadge(subjectId = slot.subjectId, size = 40.dp, iconSize = 20.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = slot.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (slot.isCompleted) colors.onSurface.copy(alpha = 0.6f) else colors.onSurface,
                    textDecoration = if (slot.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = buildString {
                        append(slot.subjectTitle)
                        append(" • ")
                        append("${faDigits(slot.durationMinutes)} دقیقه")
                        if (slot.recommendedTests > 0) {
                            append(" • ${faDigits(slot.recommendedTests)} تست")
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = "چرا الان؟ ${slot.rationale}",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant
        )

        // دستورالعمل مو به مو (قابل باز و بسته شدن)
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceVariant.copy(alpha = 0.55f))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "دستورالعمل مو به موی این بلوک:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = kindAccent
                )
                slot.microSteps.forEach { step ->
                    Text(
                        text = step,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurface
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ui-clarity: فقط بلوک جاری (اولین بلوک انجام‌نشده) دکمهٔ پررنگ دارد؛ بقیه خطی‌اند (یک اقدام اصلی در صفحه).
            val emphasize = LocalMinimalEmphasis.current
            Button(
                onClick = onStartSlot,
                shape = RoundedCornerShape(12.dp),
                colors = if (emphasize) ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                ) else ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = colors.primary
                ),
                border = if (emphasize) null else BorderStroke(1.dp, colors.outlineVariant),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .testTag("start_slot_${slot.id}")
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(5.dp))
                Text(
                    text = when {
                        slot.lessonId != null -> "شروع درسنامه"
                        slot.kind == SmartBlockKind.SPACED_REVIEW -> "شروع مرور لایتنر"
                        else -> "ورود به آزمون و تست"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
            OutlinedButton(
                onClick = { expanded = !expanded },
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.height(42.dp)
            ) {
                Text(
                    text = if (expanded) "بستن گام‌ها" else "گام‌های اجرا",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Spacer(Modifier.width(3.dp))
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun PersonalTasksCompactSection(
    uiState: KonkoorUiState,
    onAddClick: () -> Unit,
    onToggleTask: (com.example.data.firebase.CloudStudyTask) -> Unit,
    onDeleteTask: (String) -> Unit,
    onOpenCalendar: () -> Unit
) {
    if (com.example.ui.theme.isMinimalUi()) PersonalTasksCompactSectionMinimal(uiState = uiState, onAddClick = onAddClick, onToggleTask = onToggleTask, onDeleteTask = onDeleteTask, onOpenCalendar = onOpenCalendar) else PersonalTasksCompactSectionClassic(uiState = uiState, onAddClick = onAddClick, onToggleTask = onToggleTask, onDeleteTask = onDeleteTask, onOpenCalendar = onOpenCalendar)
}

@Composable
private fun PersonalTasksCompactSectionClassic(
    uiState: KonkoorUiState,
    onAddClick: () -> Unit,
    onToggleTask: (com.example.data.firebase.CloudStudyTask) -> Unit,
    onDeleteTask: (String) -> Unit,
    onOpenCalendar: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "کارهای شخصی ثبت‌شده",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = colors.onBackground
            )
            TextButton(onClick = onOpenCalendar) {
                Text("تقویم شمسی و پومودورو", fontWeight = FontWeight.Bold)
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        if (uiState.studyTasks.isEmpty()) {
            CalmCard(onClick = onAddClick, contentPadding = PaddingValues(14.dp)) {
                Text(
                    text = "کار شخصی خاصی نداری — برای افزودن تکلیف مدرسه یا کلاس اینجا بزن.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        } else {
            CalmCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                uiState.studyTasks.forEachIndexed { idx, task ->
                    if (idx > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            color = colors.outlineVariant.copy(alpha = 0.5f)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onToggleTask(task) }) {
                            Icon(
                                imageVector = if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                contentDescription = "تغییر وضعیت کار",
                                tint = if (task.isCompleted) CalmSuccess else colors.primary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onSurface,
                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${SubjectCatalog.getSubjectById(task.subjectId).shortTitle} • ${faDigits(task.durationMinutes)} دقیقه",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteTask(task.id) }) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "حذف کار",
                                tint = colors.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonalTasksCompactSectionMinimal(
    uiState: KonkoorUiState,
    onAddClick: () -> Unit,
    onToggleTask: (com.example.data.firebase.CloudStudyTask) -> Unit,
    onDeleteTask: (String) -> Unit,
    onOpenCalendar: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "کارهای شخصی ثبت‌شده",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground
            )
            TextButton(onClick = onOpenCalendar) {
                Text("تقویم شمسی و پومودورو", fontWeight = FontWeight.Bold)
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        if (uiState.studyTasks.isEmpty()) {
            CalmCard(onClick = onAddClick, contentPadding = PaddingValues(14.dp)) {
                Text(
                    text = "کار شخصی خاصی نداری — برای افزودن تکلیف مدرسه یا کلاس اینجا بزن.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        } else {
            CalmCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                uiState.studyTasks.forEachIndexed { idx, task ->
                    if (idx > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            color = colors.outlineVariant.copy(alpha = 0.5f)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onToggleTask(task) }) {
                            Icon(
                                imageVector = if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                contentDescription = "تغییر وضعیت کار",
                                tint = if (task.isCompleted) MaterialTheme.colorScheme.primary else colors.primary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onSurface,
                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${SubjectCatalog.getSubjectById(task.subjectId).shortTitle} • ${faDigits(task.durationMinutes)} دقیقه",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteTask(task.id) }) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "حذف کار",
                                tint = colors.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddPersonalStudyTaskDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("45") }
    var selectedSub by remember { mutableStateOf("fonoon") }
    val quickSubjects = remember {
        listOf(
            "fonoon" to "فنون",
            "arabic" to "عربی",
            "math" to "ریاضی",
            "philosophy" to "فلسفه",
            "farsi" to "فارسی",
            "dini" to "دینی",
            "farhangian" to "فرهنگیان"
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("افزودن کار شخصی به امروز", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان (مثلاً: تکلیف عربی درس ۲)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = { Text("مدت زمان (دقیقه)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickSubjects.forEach { (id, label) ->
                        FilterChip(
                            selected = selectedSub == id,
                            onClick = { selectedSub = id },
                            label = { Text(label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = title.trim()
                    if (clean.isNotEmpty()) {
                        onSave(clean, selectedSub, (duration.toIntOrNull() ?: 45).coerceIn(10, 240))
                    }
                }
            ) {
                Text("ذخیره")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}
