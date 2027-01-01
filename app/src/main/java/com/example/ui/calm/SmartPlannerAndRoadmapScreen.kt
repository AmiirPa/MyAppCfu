package com.example.ui.calm

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.MoreHoriz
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
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.adaptive.MasterSmartPlan
import com.example.ui.calm.ds.contrastOn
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
    initialSection: Int = 0,
    /** false while the tab pager keeps this page composed beside the one on screen (planner dialogs wait until shown) */
    active: Boolean = true
) {
    // v76: the planner tab is the literal Moalem28 PlannerScreen (امروز / هفته / پیشرفت / تنظیمات / راهنما, 6-step wizard,
    // its dialogs and PlanEngine) on MyAppCfu's lessons; the Konkur planner below stays for the other skins and its saved
    // plan is only read (once) to seed the new one
    if (m28SubjectPort()) {
        androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().testTag("smart_planner_roadmap_screen")) {
            // v78.5: the full-pass exam planner; the previous hourly planner opens from its settings
            com.example.ui.fullpass.PassPlannerTab(viewModel, uiState, nav)
        }
        return
    }
    val context = LocalContext.current
    val store = remember(context) { PlannerProfileStore(context) }
    var profile by remember { mutableStateOf(store.loadProfile()) }
    var completedSlotIds by remember { mutableStateOf(store.loadTodayCompletedSlots()) }
    var selectedSection by rememberSaveable(initialSection) { mutableIntStateOf(initialSection.coerceIn(0, 2)) }
    var showConfigurator by remember { mutableStateOf(false) }
    var showAddTaskDialog by remember { mutableStateOf(false) }

    val reviewQueue by viewModel.adaptiveReviewQueue.collectAsStateWithLifecycle()

    // ── roadmap merge: on Android 8+ the Konkur planner (:planner) is the ONE planner. «نقشهٔ راه» and «هفتگی و ضرایب»
    // are views of it (its sessions, today's progress, subject names, coefficients); the old engine below (its own daily
    // hours, today ring, time-blocks) runs only where the planner is not available (below Android 8). ──
    val onePlanner = com.example.planner.bridge.PlannerLaunch.available
    val plannerChanges by com.example.planner.bridge.PlannerLaunch.plannerChanges().collectAsState()
    var plannerWeek by remember { mutableStateOf<ir.konkur.planner.bridge.PlannerWeek.Snapshot?>(null) }
    var plannerWeekLoaded by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(onePlanner, selectedSection, plannerChanges, uiState.lessonProgressMap) {
        if (onePlanner && selectedSection == 2) {
            plannerWeek = com.example.planner.bridge.PlannerLaunch.weekSnapshot(context)
            plannerWeekLoaded = true
        }
    }
    // the old planner's weak subjects move into the planner once (only subjects the student set no level for there)
    androidx.compose.runtime.LaunchedEffect(onePlanner, plannerChanges, plannerWeek != null) {
        if (onePlanner && profile.weakSubjectIds.isNotEmpty()) {
            com.example.planner.bridge.PlannerLaunch.moveOldWeakSubjects(context, profile.weakSubjectIds)
        }
    }
    val legacyProfile = remember(onePlanner, profile) { if (onePlanner && store.hasSaved()) profile else null }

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

    // ── برنامه‌ریز کنکور (ماژول :planner) یکپارچه با همین صفحه: «امروز»، «درس‌ها»، «آزمون و ابزار» و «تنظیمات» بخش‌های
    // برنامهٔ کتاب‌محور (کتاب‌ها و صفحه‌های رسمی، تاریخ‌های exam.json، مرور فاصله‌دار، زنگ‌ها، ویجت‌ها و همهٔ تنظیمات)
    // هستند؛ «نقشهٔ راه» و «هفتگی و ضرایب» همان بخش‌های قبلی‌اند. هدف آزمون (کنکور/فرهنگیان/هر دو) فقط این‌جا در
    // پروفایل برنامه‌ریز تنظیم می‌شود و به برنامهٔ کتاب‌محور می‌رسد. زیر اندروید ۸ فقط سه بخش قبلی هست. ──
    val plannerRoute by com.example.planner.bridge.PlannerLaunch.pendingRoute.collectAsState()
    val konkurAvailable = com.example.planner.bridge.PlannerLaunch.available
    androidx.compose.runtime.LaunchedEffect(plannerRoute) { if (plannerRoute != null && konkurAvailable) selectedSection = 0 }
    // planner repair: the host goal reaches the planner only when the student changed it here (it used to overwrite the
    // planner's own target with the host's default «فرهنگیان» on every open and re-plan each time)
    // one exam goal: a target changed inside the planner («پروفایل من») becomes this screen's goal too, read when the
    // planner page is actually on screen (a tiny prefs read off the main thread)
    androidx.compose.runtime.LaunchedEffect(active, konkurAvailable) {
        if (konkurAvailable && active) {
            val plannerTarget = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching { ir.konkur.planner.bridge.PlannerTargetMirror.target(context)?.name }.getOrNull()
            }
            val adopt = com.example.planner.bridge.GoalPushRule.adopt(plannerTarget, profile.goal.name, store.lastPushedGoal())
            val goal = adopt?.let { runCatching { com.example.data.adaptive.StudyGoalTrack.valueOf(it) }.getOrNull() }
            if (goal != null) {
                store.setLastPushedGoal(goal.name)
                store.saveGoal(goal)
                profile = profile.copy(goal = goal)
            }
        }
    }
    androidx.compose.runtime.LaunchedEffect(profile.goal, konkurAvailable) {
        if (konkurAvailable) {
            val d = com.example.planner.bridge.GoalPushRule.decide(store.savedGoalName(), store.lastPushedGoal())
            if (d.push) com.example.planner.bridge.PlannerLaunch.applyGoal(context, profile.goal)
            if (d.marker != store.lastPushedGoal()) store.setLastPushedGoal(d.marker)
        }
    }
    val konkurTab: String? = when (selectedSection) {
        0 -> "today"; KONKUR_LESSONS -> "lessons"; KONKUR_TESTS -> "tests"; KONKUR_SETTINGS -> "settings"; else -> null
    }
    // a pushed planner screen (a settings page, a tool, the focus timer) hides the section switcher: like every other
    // inner screen of the app, its own header with the back button is the only bar
    var plannerAtRoot by remember { mutableStateOf(true) }
    var plannerOnboarding by remember { mutableStateOf(false) }
    if (konkurAvailable && konkurTab != null) {
        val appFont = MaterialTheme.typography.bodyLarge.fontFamily ?: androidx.compose.ui.text.font.FontFamily.Default
        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("smart_planner_roadmap_screen")
        ) {
            // v68: no expand / shrink animation (it moved the whole planner up and down: «پرش»), and the planner tab now
            // opens with the same gradient header as «امروز» / «تمرین» / «من», the section switcher inside it
            // v73: while the planner's own setup wizard is open it is the only header (Moalem28 «تنظیم برنامه‌ریز»)
            if (plannerAtRoot && (!plannerOnboarding || !m28SubjectPort())) {
                androidx.compose.foundation.layout.Column {
                    if (m28SubjectPort()) {
                        // v73: literal Moalem28 PlannerScreen header: «برنامه‌ریز مطالعه», «… روز تا آزمون», then every
                        // section as a wrapping row of AppChips (Moalem28: امروز / هفته / پیشرفت / تنظیمات / راهنما)
                        val pctx = androidx.compose.ui.platform.LocalContext.current
                        val days = remember(pctx) { daysUntilKonkoor1406(pctx) }
                        com.example.ui.m28.HeroHeader(
                            title = "برنامه‌ریز مطالعه",
                            subtitle = "کنکور انسانی و فرهنگیان • ${days.coerceAtLeast(0)} روز تا آزمون",
                            modifier = Modifier.testTag("planner_tab_header"),
                            onBack = { nav.selectTab(CalmTab.TODAY) },
                            compactTitleLines = 1
                        ) {
                            Spacer(Modifier.height(if (com.example.ui.m28.Compact.on) 3.dp else 10.dp))
                            M28PlannerChips(selected = selectedSection, onSelect = { selectedSection = it })
                        }
                        Spacer(Modifier.height(4.dp))
                    } else {
                        Spacer(Modifier.height(8.dp))
                        PlannerSectionSwitcher(selected = selectedSection, onSelect = { selectedSection = it }, konkur = true)
                        Spacer(Modifier.height(8.dp))
                    }
                    // declutter: فهرست درس‌ها و پیشرفت هر درس در تب «درس‌ها» است؛ این بخش فقط نمای وضعیت برنامه‌ریز را دارد
                    if (selectedSection == KONKUR_LESSONS) {
                        GroupCard(Modifier.padding(bottom = 8.dp)) {
                            LinkRow(
                                title = "همهٔ درس‌ها و پیشرفت در «درس‌ها»",
                                icon = Icons.AutoMirrored.Filled.MenuBook,
                                tint = colors.primary,
                                tag = "planner_lessons_to_subjects",
                                onClick = { nav.goToSubjectsRoot() }
                            )
                        }
                    }
                }
            }
            ir.konkur.planner.ui.KonkurPlannerSection(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("konkur_planner_section"),
                tab = konkurTab,
                onTab = { t ->
                    selectedSection = when (t) {
                        "lessons" -> KONKUR_LESSONS; "tests" -> KONKUR_TESTS; "settings" -> KONKUR_SETTINGS; else -> 0
                    }
                },
                route = plannerRoute?.route,
                trusted = plannerRoute?.trusted == true,
                onRouteConsumed = { com.example.planner.bridge.PlannerLaunch.consumeRoute() },
                active = active,
                // one Arabic font across the app: verses in the planner use the app's «فونت عبارات عربی» (or, when that
                // setting says «same as the app font», the app's Persian font)
                hostVerseFont = plannerVerseFont(com.example.ui.calm.reading.currentArabicFont().verseFamily, appFont),
                // the app's own cards, headers, buttons, pills, progress bars, empty states and subject badges
                ui = com.example.planner.bridge.CalmPlannerUiKit,
                onRootChanged = { plannerAtRoot = it },
                onOnboarding = { plannerOnboarding = it }
            )
        }
        return
    }

    // perf-jank: the master plan (a pass over every lesson) is built only where it is shown: the «نقشهٔ راه» / «هفتگی»
    // sections, or below Android 8 without the Konkur planner. Before, this tab (pre-built next to «امروز») built it on
    // the UI thread at every start and on every progress change, and the Konkur planner section threw it away.
    val examCtx = androidx.compose.ui.platform.LocalContext.current
    val masterPlan: MasterSmartPlan? = if (onePlanner) null else remember(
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
            completedTodaySlotIds = completedSlotIds,
            // the one Konkur / نهایی date (planner settings; planner defaults when it was never opened)
            konkoorDate = runCatching { java.time.LocalDate.ofEpochDay(ir.konkur.planner.bridge.HostExamDates.konkurEpochDay(examCtx)) }
                .getOrDefault(SmartRoadmapPlannerEngine.DEFAULT_KONKOOR_1406_DATE),
            nahaeeDate = runCatching { java.time.LocalDate.ofEpochDay(ir.konkur.planner.bridge.HostExamDates.nahaeiEpochDay(examCtx)) }
                .getOrDefault(SmartRoadmapPlannerEngine.DEFAULT_NAHAEE_1406_DATE)
        )
    }
    // perf: the roadmap (a pass over every lesson) is built only while «نقشهٔ راه» is the open section
    // speed: built off the main thread (a pass over every lesson); the previous phases stay shown while it rebuilds
    val m28HeaderPort = m28SubjectPort()
    val roadmapWanted = onePlanner && selectedSection == 1
    val roadmapPhases by androidx.compose.runtime.produceState(
        initialValue = emptyList<com.example.data.adaptive.RoadmapPhaseView>(), roadmapWanted, uiState.allLessons, uiState.lessonProgressMap
    ) {
        if (roadmapWanted) value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            SmartRoadmapPlannerEngine.buildRoadmapOnly(uiState.allLessons, uiState.lessonProgressMap)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("smart_planner_roadmap_screen"),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        // ── سربرگ و کارت فرماندهی هوشمند (فقط برنامه‌ریز کلاسیک زیر اندروید ۸) ──
        if (masterPlan != null) item(key = "planner_hero") {
            SmartPlannerHeroHeader(
                plan = masterPlan,
                isDark = isDark,
                configExpanded = showConfigurator,
                onToggleConfig = { showConfigurator = !showConfigurator }
            )
        }

        // ── پنل شخصی‌سازی هوشمند (هدف، سطح، ساعت روزانه، ساعت شروع، نقاط ضعف) — فقط برنامه‌ریز کلاسیک ──
        if (masterPlan != null) item(key = "planner_configurator") {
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
        if (konkurAvailable && m28HeaderPort) item(key = "planner_section_tabs") {
            val pctx = androidx.compose.ui.platform.LocalContext.current
            val days = remember(pctx) { daysUntilKonkoor1406(pctx) }
            com.example.ui.m28.HeroHeader(
                title = "برنامه‌ریز مطالعه",
                subtitle = "کنکور انسانی و فرهنگیان • ${days.coerceAtLeast(0)} روز تا آزمون",
                modifier = Modifier.testTag("planner_tab_header"),
                onBack = { nav.selectTab(CalmTab.TODAY) },
                compactTitleLines = 1
            ) {
                Spacer(Modifier.height(if (com.example.ui.m28.Compact.on) 3.dp else 10.dp))
                M28PlannerChips(selected = selectedSection, onSelect = { selectedSection = it })
            }
            Spacer(Modifier.height(4.dp))
        } else item(key = "planner_section_tabs") {
            Spacer(Modifier.height(14.dp))
            PlannerSectionSwitcher(
                selected = selectedSection,
                onSelect = { selectedSection = it },
                konkur = konkurAvailable
            )
            Spacer(Modifier.height(14.dp))
        }

        when {
            onePlanner && selectedSection == 1 -> {
                // ── هدف آزمون: فقط این‌جا تنظیم می‌شود و به برنامه‌ریز می‌رسد (بدون ساعت روزانه) ──
                item(key = "planner_goal_only") {
                    SmartProfileConfiguratorCard(
                        profile = profile,
                        onUpdate = updateProfile,
                        onClose = {},
                        goalOnly = true
                    )
                    Spacer(Modifier.height(12.dp))
                }
                // ── نقشهٔ راه ۵ فازی: نمای پیشرفت درس‌ها (همان پیشرفت «دروس» و برنامه‌ریز) ──
                smartRoadmapSectionItems(
                    phases = roadmapPhases,
                    paceLine = null,
                    onOpenLesson = { nav.openLesson(it) },
                    onOpenLegacyTree = { nav.push(Route.Tool(ToolId.ROADMAP)) },
                    onOpenFullPath100 = { nav.push(Route.Tool(ToolId.PATH_100)) }
                )
            }

            onePlanner -> {
                // ── هفتگی و ضرایب: نمای همان برنامه‌ریز (جلسه‌ها، پیشرفت امروز، نام درس‌ها و ضریب‌ها) ──
                plannerWeekSectionItems(
                    week = plannerWeek,
                    loaded = plannerWeekLoaded,
                    examResults = uiState.examResults,
                    legacy = legacyProfile,
                    onOpenToday = { selectedSection = 0 },
                    onOpenSession = { s ->
                        val lid = s.hostLessonId
                        if (lid != null) nav.openLesson(lid)
                        else com.example.planner.bridge.PlannerLaunch.openRoute("plan")
                    },
                    onOpenPlanDays = { com.example.planner.bridge.PlannerLaunch.openRoute("plan") },
                    onOpenCoefficients = { com.example.planner.bridge.PlannerLaunch.openRoute("coefficients") }
                )
            }

            // ── برنامه‌ریز کلاسیک (زیر اندروید ۸) ──
            masterPlan != null -> when (selectedSection) {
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
                        onOpenCalendar = { nav.push(Route.Tool(ToolId.DAILY_PLAN)) },
                        onLoadMoreTasks = { viewModel.loadMoreStudyTasks() },
                        onClearCompletedTasks = { viewModel.clearCompletedStudyTasks() }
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
    val colors = MaterialTheme.colorScheme
    val studySlots = remember(plan.todaySchedule.slots) {
        plan.todaySchedule.slots.filter { it.kind != SmartBlockKind.SHORT_BREAK }
    }
    val doneSlots = studySlots.count { it.isCompleted }
    val todayFraction = if (studySlots.isEmpty()) 0f else doneSlots.toFloat() / studySlots.size

    if (m28Look()) {
        // m28: «معلم ۲۸» planner header — gradient hero, ring of today, three stat chips and the personalise pill
        com.example.ui.m28.HeroHeader(
            title = "برنامه‌ریز هوشمند و نقشهٔ راه",
            subtitle = "${plan.profile.goal.shortTitle} • ${plan.profile.level.title} • روزی ${faDigits(plan.profile.dailyHours)} ساعت",
            modifier = Modifier.testTag("planner_hero"),
            trailing = {
                com.example.ui.m28.ProgressRing(todayFraction, modifier = Modifier.size(62.dp), stroke = 6.dp) {
                    Text("${faDigits((todayFraction * 100).toInt())}٪", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                }
            }
        ) {
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val h = com.example.ui.m28.IdentityBands
                com.example.ui.m28.StatChip(com.example.ui.m28.AppIcons.Timer, "${faDigits(plan.daysToNahaee1406)} روز", "تا نهایی ۱۴۰۶", h[2], Modifier.weight(1f))
                com.example.ui.m28.StatChip(com.example.ui.m28.AppIcons.Plan, "${faDigits(plan.daysToKonkoor1406)} روز", "تا کنکور ۱۴۰۶", h[0], Modifier.weight(1f))
                com.example.ui.m28.StatChip(com.example.ui.m28.AppIcons.Roadmap, "${faDigits((plan.overallRoadmapFraction * 100).toInt())}٪", "تکمیل نقشه راه", h[1], Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            val fg = if (configExpanded) colors.onPrimary else colors.primary
            Surface(
                onClick = onToggleConfig,
                shape = RoundedCornerShape(50),
                color = if (configExpanded) colors.primary else colors.primary.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth().testTag("planner_toggle_config_btn")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Tune, contentDescription = "تنظیم هوشمند برنامه", tint = fg, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (configExpanded) "بستن تنظیمات شخصی‌سازی" else "شخصی‌سازی هدف، ساعت مطالعه و نقاط ضعف",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = fg,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(if (configExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.height(6.dp))
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = ScreenPadding, top = 16.dp)
    ) {
        com.example.ui.calm.art.MinimalHeroSurface(tag = "planner_hero") {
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
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "${plan.profile.goal.shortTitle} • ${plan.profile.level.title} • روزی ${faDigits(plan.profile.dailyHours)} ساعت",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    com.example.ui.calm.art.HeroRing(
                        fraction = todayFraction,
                        size = 54.dp,
                        stroke = 5.dp,
                        label = "${faDigits((todayFraction * 100).toInt())}٪"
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
                    color = if (configExpanded) colors.primaryContainer else colors.surfaceContainerHigh,
                    border = BorderStroke(com.example.ui.calm.ds.hairline(), colors.outlineVariant.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("planner_toggle_config_btn")
                ) {
                    val fg = if (configExpanded) colors.onPrimaryContainer else colors.onSurface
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
                                tint = fg,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (configExpanded) "بستن تنظیمات شخصی‌سازی" else "شخصی‌سازی هدف، ساعت مطالعه و نقاط ضعف",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = fg
                            )
                        }
                        Icon(
                            imageVector = if (configExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            tint = fg,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMetricPill(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    if (m28Look()) { com.example.ui.m28.StatChip(com.example.ui.m28.AppIcons.Timer, value, label, colors.primary, modifier); return }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceContainer,
        border = BorderStroke(com.example.ui.calm.ds.hairline(), colors.outlineVariant.copy(alpha = 0.55f)),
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
                color = colors.onSurface,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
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
    onClose: () -> Unit,
    /** roadmap merge (Android 8+): only the exam goal; time, level and weak subjects belong to the ONE planner */
    goalOnly: Boolean = false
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
            text = if (goalOnly) "هدف اصلی تو در ۱۴۰۶ چیست؟" else "۱. هدف اصلی تو در ۱۴۰۶ چیست؟",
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
        if (!goalOnly) {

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
                        selectedContainerColor = Color(0xFFDC2626).copy(alpha = 0.16f),
                        selectedLabelColor = Color(0xFFDC2626)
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
}

/** بخش‌های برنامه‌ریز کنکور در همین صفحه (۰ = امروز؛ ۱ و ۲ نقشهٔ راه و هفتگیِ قبلی) */
private const val KONKUR_LESSONS = 10
private const val KONKUR_TESTS = 11
private const val KONKUR_SETTINGS = 12

/** v73: Moalem28 planner tabs as AppChips in a WrapRow (all sections visible; «اعلان‌ها» opens the notification settings). */
@Composable
private fun M28PlannerChips(selected: Int, onSelect: (Int) -> Unit) {
    val items = listOf(0 to "امروز", KONKUR_LESSONS to "درس‌ها", KONKUR_TESTS to "آزمون و ابزار", 1 to "نقشهٔ راه", 2 to "هفتگی", KONKUR_SETTINGS to "تنظیمات")
    // v74: keypad (240×320) keeps the chips on one horizontally scrolling row (three wrapped rows took ~40% of the screen)
    val compact = com.example.ui.m28.Compact.on || com.example.ui.calm.ds.CompactUi.on
    val row: @Composable (@Composable () -> Unit) -> Unit = if (compact) { c ->
        androidx.compose.foundation.layout.Row(
            Modifier.fillMaxWidth().horizontalScroll(androidx.compose.foundation.rememberScrollState()).testTag("planner_chip_row"),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) { c() }
    } else { c -> com.example.ui.m28.WrapRow { c() } }
    row {
        items.forEach { (idx, label) ->
            com.example.ui.m28.AppChip(selected = selected == idx, onClick = { if (selected != idx) onSelect(idx) }, label = { Text(label) }, modifier = Modifier.testTag("planner_tab_$idx"))
        }
        if (com.example.planner.bridge.PlannerLaunch.available) com.example.ui.m28.AppChip(
            selected = false, onClick = { com.example.planner.bridge.PlannerLaunch.openRoute("notif_layout") },
            label = { Text("اعلان‌ها") }, modifier = Modifier.testTag("planner_menu_notif")
        )
    }
}

/**
 * calm (the user «دلگیر، شلوغ، در هم برهم»): one compact segmented control instead of six scrolling filled pills with icons.
 * The everyday sections (امروز / درس‌ها / آزمون و ابزار) are the segments; the rarely used ones (نقشهٔ راه، هفتگی و
 * ضرایب، تنظیمات برنامه) sit in the «⋯» menu at its end, and the one chosen from there shows as a fourth, selected
 * segment while it is open. Same sections, same indices, same test tags; nothing removed.
 */
@Composable
private fun PlannerSectionSwitcher(
    selected: Int,
    onSelect: (Int) -> Unit,
    konkur: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val main: List<Triple<Int, String, Float>> = if (konkur) listOf(
        Triple(0, "امروز", 1f),
        Triple(KONKUR_LESSONS, "درس‌ها", 1f),
        Triple(KONKUR_TESTS, "آزمون و ابزار", 1.35f)
    ) else listOf(
        Triple(0, "برنامهٔ امروز", 1.2f),
        Triple(1, "نقشهٔ راه", 1f),
        Triple(2, "هفتگی و ضرایب", 1.2f)
    )
    val overflow: List<Pair<Int, String>> = if (konkur) listOf(
        1 to "نقشهٔ راه ۱۴۰۶",
        2 to "هفتگی و ضرایب",
        KONKUR_SETTINGS to "تنظیمات برنامه"
    ) else emptyList()
    val shortName = mapOf(1 to "نقشهٔ راه", 2 to "هفتگی", KONKUR_SETTINGS to "تنظیمات")
    val m28 = m28Look()
    val segments = main + overflow.filter { it.first == selected }.map { Triple(it.first, shortName[it.first] ?: it.second, 1f) }
    var menu by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // a light track and a white (surface) chip for the chosen section: no filled accent block, no icons
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(if (m28) RoundedCornerShape(50) else RoundedCornerShape(12.dp))
                .background(if (m28) colors.primary.copy(alpha = 0.08f) else colors.onSurface.copy(alpha = if (colors.background.red < 0.5f) 0.08f else 0.05f))
                .then(if (m28) Modifier.border(1.dp, colors.primary.copy(alpha = 0.30f), RoundedCornerShape(50)) else Modifier)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            segments.forEach { (idx, label, w) ->
                val isSelected = selected == idx
                Surface(
                    onClick = { if (!isSelected) onSelect(idx) },
                    shape = if (m28) RoundedCornerShape(50) else RoundedCornerShape(8.dp),
                    color = if (isSelected) (if (m28) colors.primary else colors.surface) else Color.Transparent,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .weight(w)
                        .heightIn(min = 40.dp)
                        .testTag("planner_tab_$idx")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) (if (m28) FontWeight.Bold else FontWeight.SemiBold) else FontWeight.Medium,
                            color = if (isSelected) (if (m28) colors.onPrimary else colors.primary) else colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        if (overflow.isNotEmpty()) {
            Box {
                IconButton(onClick = { menu = true }, modifier = Modifier.size(48.dp).testTag("planner_tab_more")) {
                    Icon(
                        imageVector = Icons.Filled.MoreHoriz,
                        contentDescription = "بخش‌های دیگر برنامه",
                        tint = if (overflow.any { it.first == selected }) colors.primary else colors.onSurfaceVariant
                    )
                }
                androidx.compose.material3.DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    overflow.forEach { (idx, label) ->
                        val mark: (@Composable () -> Unit)? = if (idx == selected) {
                            { Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp)) }
                        } else null
                        androidx.compose.material3.DropdownMenuItem(
                            text = { Text(text = label, style = MaterialTheme.typography.bodyLarge) },
                            onClick = { menu = false; onSelect(idx) },
                            trailingIcon = mark,
                            modifier = Modifier.heightIn(min = 48.dp).testTag("planner_menu_$idx")
                        )
                    }
                    // «تنظیمات اعلان»: layout, font, icon, sound and type of every planner notification
                    if (konkur && com.example.planner.bridge.PlannerLaunch.available) androidx.compose.material3.DropdownMenuItem(
                        text = { Text(text = "تنظیمات اعلان", style = MaterialTheme.typography.bodyLarge) },
                        onClick = { menu = false; com.example.planner.bridge.PlannerLaunch.openRoute("notif_layout") },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("planner_menu_notif")
                    )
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
                    .heightIn(min = 48.dp)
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
                    .heightIn(min = 48.dp)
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
                text = "\u2068${slot.startClock}\u2069 تا \u2068${slot.endClock}\u2069",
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
                modifier = Modifier.testTag("toggle_slot_${slot.id}")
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
                    contentColor = contrastOn(kindAccent)
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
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
                modifier = Modifier.heightIn(min = 48.dp)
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
    onOpenCalendar: () -> Unit,
    onLoadMoreTasks: () -> Unit = {},
    onClearCompletedTasks: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    val hasCompletedTasks = uiState.studyTasks.any { it.isCompleted }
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
            TextButton(
                onClick = onOpenCalendar,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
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
            if (hasCompletedTasks || uiState.hasMoreStudyTasks) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (uiState.hasMoreStudyTasks) {
                        OutlinedButton(
                            onClick = onLoadMoreTasks,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("planner_load_more_tasks_button")
                        ) {
                            Text("نمایش کارهای بیشتر", fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (hasCompletedTasks) {
                        TextButton(
                            onClick = onClearCompletedTasks,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("planner_clear_completed_tasks_button")
                        ) {
                            Text("پاک‌سازی انجام‌شده‌ها", fontWeight = FontWeight.SemiBold)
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

    com.example.ui.keypad.BlockKeypadShortcuts() // «حالت هانوفر»: میان‌برهای سراسری تا پنجره / برگه باز است کار نمی‌کنند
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

/**
 * the verse font handed to the planner: the app's Arabic verse font, or — when it has none of its own (null: «same as the
 * app font») — the app's Persian font, never the planner's own verse font
 */
private fun plannerVerseFont(
    verse: androidx.compose.ui.text.font.FontFamily?,
    app: androidx.compose.ui.text.font.FontFamily
): androidx.compose.ui.text.font.FontFamily = verse ?: app
