package com.example.ui.calm

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.adaptive.PlanItemKind
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.LessonPrerequisites
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.calm.art.HeroRing
import com.example.ui.calm.art.MinimalEyebrow
import com.example.ui.calm.art.MinimalHeroSurface
import com.example.ui.calm.art.StreakFlame
import com.example.ui.calm.ds.Radius
import com.example.ui.calm.ds.Space
import com.example.ui.calm.reading.ArabicAwareText as Text
import com.example.ui.theme.LocalAppThemeController
import com.example.util.StreakCalculator
import java.util.Calendar

private val EMPTY_TODAY_PATH = PathState(emptyList(), null, null, 0, 0)

@Composable
fun TodayScreen(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val prefs = LocalCalmPrefs.current
    val controller = LocalAppThemeController.current
    val focusMinutes by viewModel.focusMinutesToday.collectAsStateWithLifecycle()
    val plan by viewModel.adaptiveDailyPlan.collectAsStateWithLifecycle()
    val all = uiState.allLessons
    val progress = uiState.lessonProgressMap

    val lessonById = remember(all) {
        if (FlashcardAndQuizBank.isGlobalCatalog(all)) FlashcardAndQuizBank.lessonsById else all.associateBy { it.id }
    }
    val startStage = prefs.startStage
    val fromZero = prefs.fromZero
    val planNow = plan
    val today = rememberComputedOffMain("today", startStage, all, progress, fromZero, planNow) {
        val path = buildPathState(startStage, all, lessonById, progress)
        val planLearn = planNow?.items.orEmpty().filter { it.kind == PlanItemKind.LEARN }.map { it.lessonId to it.reason }
        val weakSubjects = planNow?.items.orEmpty().map { it.subjectId }.distinct()
        val pick = pickTodayLesson(all, progress, fromZero, weakSubjects, planLearn, path.nextLesson)
        val foundationHint = if (fromZero || all.isEmpty()) null
        else runCatching {
            LessonPrerequisites.nextFoundation(LessonPrerequisites.build(all), progress, weakSubjects)
        }.getOrNull()?.takeIf { it.isKey && it.lesson.id != pick?.lesson?.id }
        Triple(path, pick, foundationHint)
    }
    val path = today?.first ?: EMPTY_TODAY_PATH
    val pick = today?.second
    val foundationHint = today?.third
    val streak = remember(uiState.completedStudyDays) { StreakCalculator.currentStreak(uiState.completedStudyDays) }
    val daysLeft = remember { daysUntilKonkoor1406() }

    val header: @Composable () -> Unit = {
        TodayHeader(daysLeft = daysLeft, fraction = path.fraction, onRing = { nav.push(Route.Tool(ToolId.PATH_100)) })
    }
    val levelChip: @Composable () -> Unit = {
        Column(Modifier.padding(top = Space.l)) {
            Text(
                "سطح شروع",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = Space.screen)
            )
            StartLevelChip(level = prefs.startLevel, onChange = { prefs.updateStartLevel(it) })
        }
    }
    val next: @Composable () -> Unit = {
        when {
            all.isEmpty() || today == null -> Column(Modifier.padding(horizontal = Space.screen, vertical = Space.m)) {
                SkeletonBlock(height = 150.dp)
            }
            pick == null -> FinishedCard(onPractice = { nav.push(Route.Practice) })
            else -> NextLessonCard(
                pick = pick,
                done = path.doneLessons,
                total = path.totalLessons,
                onOpen = { nav.openLesson(pick.lesson.id) }
            )
        }
    }
    val foundation: @Composable () -> Unit = {
        val f = foundationHint
        if (f != null) {
            FoundationHintRow(
                lesson = f.lesson,
                title = displayLessonTitle(f.lesson),
                neededBy = f.neededBy.size,
                onOpen = { nav.openLesson(f.lesson.id) },
                onAll = { nav.push(Route.Foundations) }
            )
        }
    }
    val subjectSummaries = remember(uiState.subjects, all, progress) { buildSubjectSummaries(uiState.subjects, all, progress) }
    val memoQuick: @Composable () -> Unit = {
        MemorizablesQuickCard(nextLesson = pick?.lesson, nav = nav)
    }
    val planItems = remember(plan) { plan?.items.orEmpty() }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val konkurOpened = remember { com.example.planner.bridge.PlannerLaunch.available && ir.konkur.planner.bridge.PlannerToday.isActive(ctx) }
    // only a planner that was SET UP (onboarding done) replaces the older daily card; one that was merely opened would show
    // «امروز جلسه‌ای در برنامه نیست» forever
    val konkurActive = androidx.compose.runtime.produceState(konkurOpened, konkurOpened) {
        value = konkurOpened && ir.konkur.planner.bridge.PlannerToday.isSetUp(ctx)
    }.value
    // live: re-read whenever the planner's sessions of today change (a log in the planner / notification / widget, a
    // re-plan, a sync after a lesson finished here); was read once per app-progress change and went stale
    val konkurSessionsFlow: kotlinx.coroutines.flow.Flow<List<ir.konkur.planner.bridge.PlannerToday.Session>?> = remember(konkurActive) {
        if (konkurActive) ir.konkur.planner.bridge.PlannerToday.sessionsFlow(ctx)
        else kotlinx.coroutines.flow.flowOf(emptyList())
    }
    val konkurSessions: List<ir.konkur.planner.bridge.PlannerToday.Session>? =
        konkurSessionsFlow.collectAsStateWithLifecycle(initialValue = null).value
    val todayPlan: @Composable () -> Unit = {
        if (konkurActive) KonkurTodayCard(konkurSessions, onOpenLesson = { id -> nav.openLesson(id) }, onOpenPlan = { nav.selectTab(CalmTab.PLAN) })
        else TodayPlanCard(planItems, lessonById, onOpenLesson = { id -> nav.openLesson(id) })
    }
    val subjectProgress: @Composable () -> Unit = {
        KonkoorSubjectsProgress(
            subjectSummaries,
            onOpenSubject = { id -> nav.push(Route.Subject(id)) },
            onAllSubjects = { nav.goToSubjectsRoot() }
        )
    }
    val insights: @Composable () -> Unit = {
        StudyInsightsCard(
            summaries = subjectSummaries,
            studyDays = uiState.completedStudyDays,
            today = remember { StreakCalculator.todayEpochDay() }
        )
    }
    val week: @Composable () -> Unit = {
        WeekCard(
            days = uiState.completedStudyDays,
            streak = streak,
            minutes = focusMinutes,
            goal = controller.dailyStudyGoalMinutes
        )
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val twoColumns = maxWidth >= 680.dp
        val listState = androidx.compose.foundation.lazy.rememberLazyListState()
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().testTag("calm_today_screen"),
            contentPadding = PaddingValues(bottom = Space.xxxl)
        ) {
            item(key = "hdr", contentType = "hdr") { header() }
            if (twoColumns) {
                item(key = "cols", contentType = "cols") {
                    Row(Modifier.fillMaxWidth().testTag("today_two_columns"), verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1.1f).staggerIn(0)) {
                            todayPlan()
                            next()
                            foundation()
                        }
                        Column(Modifier.weight(1f).staggerIn(2)) {
                            week()
                            subjectProgress()
                            memoQuick()
                            insights()
                            levelChip()
                        }
                    }
                }
            } else {
                if (konkurActive || planItems.isNotEmpty()) item(key = "plan", contentType = "plan") { Column(Modifier.staggerIn(0)) { todayPlan() } }
                item(key = "next", contentType = "next") { Box(Modifier.staggerIn(1)) { next() } }
                if (foundationHint != null) item(key = "foundation", contentType = "foundation") { Column(Modifier.staggerIn(1)) { foundation() } }
                item(key = "week", contentType = "week") { Column(Modifier.staggerIn(2)) { week() } }
                item(key = "subjects", contentType = "subjects") { Column(Modifier.staggerIn(2)) { subjectProgress() } }
                item(key = "memo_quick", contentType = "memo_quick") { Box(Modifier.staggerIn(3)) { memoQuick() } }
                item(key = "insights", contentType = "insights") { Column(Modifier.staggerIn(3)) { insights() } }
                item(key = "level", contentType = "level") { Box(Modifier.staggerIn(3)) { levelChip() } }
            }
        }
    }
}

private fun greetingFor(hour: Int): String = when (hour) {
    in 5..11 -> "صبح بخیر"
    in 12..16 -> "ظهر بخیر"
    in 17..19 -> "عصر بخیر"
    else -> "شب بخیر"
}

@Composable
private fun TodayHeader(daysLeft: Int, fraction: Float, onRing: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val pct = "${faDigits((fraction * 100).toInt())}٪"
    MinimalHeroSurface(
        tag = "today_hero",
        modifier = Modifier.padding(start = Space.screen, end = Space.screen, top = Space.l, bottom = Space.s)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                MinimalEyebrow(greetingFor(hour), c.primary)
                Spacer(Modifier.height(Space.s))
                Row(
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier
                        .semantics(mergeDescendants = true) { contentDescription = "${faDigits(daysLeft)} روز تا کنکور ۱۴۰۶، تاریخ تخمینی" }
                        .testTag("today_countdown")
                ) {
                    Text(
                        faDigits(daysLeft),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = c.onSurface,
                        maxLines = 1
                    )
                    Spacer(Modifier.width(Space.s))
                    Text(
                        "روز تا کنکور ۱۴۰۶",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.onSurfaceVariant,
                        maxLines = 2,
                        modifier = Modifier.padding(bottom = Space.xs)
                    )
                }
                if (KONKOOR_1406_IS_ESTIMATE) {
                    Text(
                        "تاریخ تخمینی · $KONKOOR_1406_LABEL",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.width(Space.m))
            Surface(
                onClick = onRing,
                shape = CircleShape,
                color = Color.Transparent,
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .semantics { contentDescription = "پیشرفت کلی $pct؛ مسیر ۱ تا ۱۰۰" }
                    .testTag("today_header_progress_ring")
            ) {
                HeroRing(fraction = fraction, size = 56.dp, stroke = 4.dp, label = pct)
            }
        }
    }
}

@Composable
private fun StartLevelChip(level: StartLevel?, onChange: (StartLevel) -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().padding(horizontal = Space.screen, vertical = Space.xs),
        horizontalArrangement = Arrangement.spacedBy(Space.s),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StartLevel.entries.forEach { l ->
            val selected = l == (level ?: StartLevel.FROM_ZERO)
            Surface(
                onClick = { onChange(l) },
                shape = RoundedCornerShape(Radius.s),
                color = if (selected) c.primaryContainer else c.surfaceContainerHigh,
                modifier = Modifier.heightIn(min = 36.dp).testTag("start_level_${l.name.lowercase()}")
            ) {
                Text(
                    text = if (l == StartLevel.FROM_ZERO) "شروع از صفر" else "پایه‌ها را بلدم",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) c.onPrimaryContainer else c.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = Space.m, vertical = Space.s)
                )
            }
        }
    }
}

@Composable
private fun NextLessonCard(pick: TodayPick, done: Int, total: Int, onOpen: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val lesson = pick.lesson
    val subjectId = remember(lesson.id) { lesson.normalizedSubjectId() }
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val accent = readableAccent(meta.color)
    val caption = remember(lesson.id) {
        if (lesson.isFromZeroFoundation()) "پایه از صفر"
        else listOfNotNull(bookTitleFor(subjectId, lesson.grade), bookEditionLabel(lesson.grade)).joinToString(" · ")
    }
    val kindLabel = when (pick.kind) {
        TodayPick.Kind.FROM_ZERO -> "از صفر"
        TodayPick.Kind.FOUNDATION -> "پایهٔ لازم"
        TodayPick.Kind.WEAKNESS -> "برای نقطه‌ضعفت"
        TodayPick.Kind.PATH -> if (done > 0) "ادامهٔ مسیر" else "پیشنهاد امروز"
    }
    Column(Modifier.padding(horizontal = Space.screen, vertical = Space.m)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "درس بعدی",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = c.onBackground,
                modifier = Modifier.weight(1f)
            )
            StatusPill(kindLabel, color = c.onSurfaceVariant, containerColor = c.surfaceContainer)
        }
        Spacer(Modifier.height(Space.s))
        CalmCard(
            modifier = Modifier.testTag("today_next_lesson_card"),
            onClick = onOpen,
            contentPadding = PaddingValues(Space.xl)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.testTag("today_next_lesson_hero")
            ) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(accent))
                Spacer(Modifier.width(Space.s))
                Text(
                    meta.shortTitle,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = c.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (caption.isNotBlank()) {
                    Text(
                        " · $caption",
                        style = MaterialTheme.typography.labelLarge,
                        color = c.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false).testTag("today_next_lesson_book")
                    )
                }
            }
            Spacer(Modifier.height(Space.m))
            Text(
                displayLessonTitle(lesson),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = c.onSurface
            )
            Spacer(Modifier.height(Space.s))
            Text(
                pick.reason,
                style = MaterialTheme.typography.bodyMedium,
                color = c.onSurfaceVariant
            )
            Spacer(Modifier.height(Space.xl))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "حدود ${faDigits(lesson.estimatedMinutes.coerceAtLeast(5))} دقیقه",
                        style = MaterialTheme.typography.labelMedium,
                        color = c.onSurfaceVariant
                    )
                    if (total > 0) {
                        Spacer(Modifier.height(Space.xs))
                        ThinProgress(done.toFloat() / total, height = 4.dp, barColor = c.primary, modifier = Modifier.widthIn(max = 160.dp))
                    }
                }
                Spacer(Modifier.width(Space.m))
                PrimaryAction(
                    text = if (done > 0) "ادامه" else "شروع",
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    onClick = onOpen,
                    modifier = Modifier.testTag("today_start_button")
                )
            }
        }
    }
}

@Composable
private fun FinishedCard(onPractice: () -> Unit) {
    HeroBanner(
        title = "همهٔ درس‌های مسیر خوانده شد",
        subtitle = "حالا وقت تثبیت با آزمون و مرور است.",
        modifier = Modifier.padding(horizontal = Space.screen, vertical = Space.m)
    ) {
        PrimaryAction("تمرین و آزمون", modifier = Modifier.fillMaxWidth(), onClick = onPractice)
    }
}

@Composable
private fun FoundationHintRow(lesson: com.example.data.curriculum.ZeroLesson, title: String, neededBy: Int, onOpen: () -> Unit, onAll: () -> Unit) {
    val c = MaterialTheme.colorScheme
    SectionHeader("پایهٔ لازم", action = "همهٔ پایه‌ها", onAction = onAll)
    CalmCard(
        modifier = Modifier.padding(horizontal = Space.screen).testTag("today_foundation_card"),
        onClick = onOpen,
        contentPadding = PaddingValues(horizontal = Space.l, vertical = Space.m)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SubjectSvgBadge(subjectId = lesson.normalizedSubjectId(), size = 44.dp, iconSize = 22.dp)
            Spacer(Modifier.width(Space.m))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 4, overflow = TextOverflow.Ellipsis)
                Text(
                    "${faDigits(neededBy)} درس یازدهم/دوازدهم به این درس دهم تکیه دارند",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = c.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
        }
    }
}

private val persianWeekInitials = listOf("ی", "د", "س", "چ", "پ", "ج", "ش")
private val persianWeekNames = listOf("یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه", "شنبه")

@Composable
private fun WeekCard(days: Set<Long>, streak: Int, minutes: Int, goal: Int) {
    val today = remember { StreakCalculator.todayEpochDay() }
    val week = remember(today) { (6 downTo 0).map { today - it } }
    val goalFraction = if (goal <= 0) 0f else (minutes.toFloat() / goal).coerceIn(0f, 1f)
    val milestone = streak in streakMilestones
    SectionHeader("هفتهٔ من")
    WeekCardBody(days, streak, minutes, goal, today, week, goalFraction, milestone)
}

private val streakMilestones = setOf(3, 7, 14, 21, 30, 50, 75, 100, 150, 200, 365)

@Composable
private fun WeekCardBody(
    days: Set<Long>, streak: Int, minutes: Int, goal: Int,
    today: Long, week: List<Long>, goalFraction: Float, milestone: Boolean
) {
    val c = MaterialTheme.colorScheme
    CalmCard(modifier = Modifier.padding(horizontal = Space.screen).testTag("today_week_card")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center) {
                ProgressRing(fraction = goalFraction, size = 60.dp, stroke = 6.dp, label = null)
                StreakFlame(Modifier.size(26.dp), lit = streak > 0 || minutes > 0)
            }
            Spacer(Modifier.width(Space.m))
            Column(Modifier.weight(1f)) {
                Text(
                    "${faDigits(minutes)} از ${faDigits(goal)} دقیقهٔ امروز",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    if (streak > 0) "${faDigits(streak)} روز پیوسته" else "با کامل کردن یک درس، پیوستگی شروع می‌شود",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
                if (milestone) {
                    Text(
                        "نقطهٔ عطف: ${faDigits(streak)} روز پشت سر هم!",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = c.primary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(Space.l))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            week.forEach { d ->
                val studied = d in days
                val isToday = d == today
                val idx = (((d + 4) % 7 + 7) % 7).toInt()
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.semantics {
                        contentDescription = persianWeekNames[idx] + (if (studied) "، خوانده شد" else if (isToday) "، امروز" else "")
                    }
                ) {
                    Text(
                        persianWeekInitials[idx],
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isToday) c.primary else c.onSurfaceVariant,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                    )
                    Spacer(Modifier.height(Space.xs))
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (studied) c.primary else Color.Transparent)
                            .then(
                                when {
                                    studied -> Modifier
                                    isToday -> Modifier.border(2.dp, c.primary, CircleShape)
                                    else -> Modifier.border(1.5.dp, c.outlineVariant, CircleShape)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (studied) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = c.onPrimary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
