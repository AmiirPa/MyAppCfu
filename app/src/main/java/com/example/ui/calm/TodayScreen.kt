package com.example.ui.calm

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.Foundation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.ui.svgtext.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.calm.art.GlassChip
import com.example.ui.calm.art.HeroRing
import com.example.ui.calm.art.IllustratedHero
import com.example.ui.calm.art.PageFlipBookArt
import com.example.ui.calm.art.StreakFlame
import com.example.ui.calm.art.StudyDeskScene
import com.example.ui.calm.art.parallax
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.ui.calm.ds.Radius
import com.example.ui.calm.ds.Space
import com.example.ui.theme.LocalAppThemeController
import com.example.util.StreakCalculator
import java.util.Calendar

/*
 * «امروز» v7 — کمینه و هوشمند
 * ---------------------------
 * فقط چهار چیز، هر کدام یک بار:
 *   ۱) سلام + شمارش معکوس کنکور ۱۴۰۶ (تخمینی تا اعلام رسمی سنجش)
 *   ۲) «درس بعدی» با دلیلش: برای مبتدی‌ها اول «پایه از صفر» و پایه‌های لازم، بعد ضعف‌ها، بعد مسیر کتاب
 *   ۳) پایهٔ لازمِ بعدی (فقط وقتی کاربر از صفر شروع نکرده و یک پایهٔ کلیدی جا مانده)
 *   ۴) هفتهٔ من (هدف دقیقه‌ای امروز + پیوستگی)
 * حفظی‌ها، مرور، تمرین و ابزارها فقط در تب «ابزارها» و داخل درس‌اند (بدون تکرار اینجا).
 */
private val EMPTY_TODAY_PATH = PathState(emptyList(), null, null, 0, 0)

@Composable
fun TodayScreen(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    if (com.example.ui.theme.isMinimalUi()) TodayScreenMinimal(viewModel = viewModel, uiState = uiState, nav = nav) else TodayScreenClassic(viewModel = viewModel, uiState = uiState, nav = nav)
}

@Composable
private fun TodayScreenClassic(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val prefs = LocalCalmPrefs.current
    val controller = LocalAppThemeController.current
    val focusMinutes by viewModel.focusMinutesToday.collectAsStateWithLifecycle()
    val plan by viewModel.adaptiveDailyPlan.collectAsStateWithLifecycle()
    val all = uiState.allLessons
    val progress = uiState.lessonProgressMap

    val lessonById = remember(all) {
        if (FlashcardAndQuizBank.isGlobalCatalog(all)) FlashcardAndQuizBank.lessonsById else all.associateBy { it.id }
    }
    // crash-jank-fix: مسیر، «درس امروز» و پیشنهاد پایه (هر سه پیمایش کل فهرست درس‌ها، به‌علاوهٔ ساخت گراف
    // پیش‌نیازها) پیش‌تر در هر بار ساخته شدن «امروز» — یعنی پس از هر بازگشت از یک صفحه — روی ترد UI اجرا
    // می‌شدند. اکنون در پس‌زمینه حساب می‌شوند و نتیجهٔ قبلی تا آن لحظه بی‌درنگ نشان داده می‌شود.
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

    val dark = MaterialTheme.colorScheme.background.red < 0.5f
    val header: @Composable () -> Unit = {
        TodayHeader(daysLeft = daysLeft, fraction = path.fraction, night = dark, onRing = { nav.push(Route.Tool(ToolId.PATH_100)) })
    }
    val levelChip: @Composable () -> Unit = {
        StartLevelChip(level = prefs.startLevel, onChange = { prefs.updateStartLevel(it) })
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
    // v7 خانهٔ روشن: «برنامهٔ امروز» + «پیشرفت دروس کنکور ۱۴۰۶» زیر «درس بعدی»
    val subjectSummaries = remember(uiState.subjects, all, progress) { buildSubjectSummaries(uiState.subjects, all, progress) }
    val memoQuick: @Composable () -> Unit = {
        MemorizablesQuickCard(nextLesson = pick?.lesson, nav = nav)
    }
    val planItems = remember(plan) { plan?.items.orEmpty() }
    val todayPlan: @Composable () -> Unit = {
        TodayPlanCard(planItems, lessonById, onOpenLesson = { id -> nav.openLesson(id) })
    }
    val subjectProgress: @Composable () -> Unit = {
        KonkoorSubjectsProgress(
            subjectSummaries,
            onOpenSubject = { id -> nav.push(Route.Subject(id)) },
            onAllSubjects = { nav.goToSubjectsRoot() }
        )
    }
    val insights: @Composable () -> Unit = {
        // Graphics Pro: کارت «نمای پیشرفت» (نمودار Canvas درس‌ها + ۲۸ روز فعالیت)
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
        // تبلت/افقی: دو ستون (درس بعدی | پایه + هفته) زیر سرصفحهٔ تمام‌عرض.
        val twoColumns = maxWidth >= 680.dp
        val listState = androidx.compose.foundation.lazy.rememberLazyListState()
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().testTag("calm_today_screen"),
            contentPadding = PaddingValues(bottom = Space.xxxl)
        ) {
            item(key = "hdr", contentType = "hdr") {
                // اختلاف منظر: سرصفحه آهسته‌تر از فهرست بالا می‌رود
                Box(Modifier.todayParallax(listState)) { header() }
            }
            if (twoColumns) {
                item(key = "cols", contentType = "cols") {
                    Row(Modifier.fillMaxWidth().testTag("today_two_columns"), verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1.1f).staggerIn(0)) {
                            levelChip()
                            next()
                            memoQuick()
                        }
                        Column(Modifier.weight(1f).staggerIn(2)) {
                            todayPlan()
                            foundation()
                            insights()
                            subjectProgress()
                            week()
                        }
                    }
                }
            } else {
                item(key = "level", contentType = "level") { Box(Modifier.staggerIn(0)) { levelChip() } }
                item(key = "next", contentType = "next") { Box(Modifier.staggerIn(1)) { next() } }
                item(key = "memo_quick", contentType = "memo_quick") { Box(Modifier.staggerIn(2)) { memoQuick() } }
                if (planItems.isNotEmpty()) item(key = "plan", contentType = "plan") { Column(Modifier.staggerIn(2)) { todayPlan() } }
                if (foundationHint != null) item(key = "foundation", contentType = "foundation") { Column(Modifier.staggerIn(2)) { foundation() } }
                item(key = "insights", contentType = "insights") { Column(Modifier.staggerIn(3)) { insights() } }
                item(key = "subjects", contentType = "subjects") { Column(Modifier.staggerIn(3)) { subjectProgress() } }
                item(key = "week", contentType = "week") { Column(Modifier.staggerIn(3)) { week() } }
            }
        }
    }
}

@Composable
private fun TodayScreenMinimal(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val prefs = LocalCalmPrefs.current
    val controller = LocalAppThemeController.current
    val focusMinutes by viewModel.focusMinutesToday.collectAsStateWithLifecycle()
    val plan by viewModel.adaptiveDailyPlan.collectAsStateWithLifecycle()
    val all = uiState.allLessons
    val progress = uiState.lessonProgressMap

    val lessonById = remember(all) {
        if (FlashcardAndQuizBank.isGlobalCatalog(all)) FlashcardAndQuizBank.lessonsById else all.associateBy { it.id }
    }
    // crash-jank-fix: مسیر، «درس امروز» و پیشنهاد پایه (هر سه پیمایش کل فهرست درس‌ها، به‌علاوهٔ ساخت گراف
    // پیش‌نیازها) پیش‌تر در هر بار ساخته شدن «امروز» — یعنی پس از هر بازگشت از یک صفحه — روی ترد UI اجرا
    // می‌شدند. اکنون در پس‌زمینه حساب می‌شوند و نتیجهٔ قبلی تا آن لحظه بی‌درنگ نشان داده می‌شود.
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

    val dark = MaterialTheme.colorScheme.background.red < 0.5f
    val header: @Composable () -> Unit = {
        TodayHeader(daysLeft = daysLeft, fraction = path.fraction, night = dark, onRing = { nav.push(Route.Tool(ToolId.PATH_100)) })
    }
    val levelChip: @Composable () -> Unit = {
        StartLevelChip(level = prefs.startLevel, onChange = { prefs.updateStartLevel(it) })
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
    // v7 خانهٔ روشن: «برنامهٔ امروز» + «پیشرفت دروس کنکور ۱۴۰۶» زیر «درس بعدی»
    val subjectSummaries = remember(uiState.subjects, all, progress) { buildSubjectSummaries(uiState.subjects, all, progress) }
    val memoQuick: @Composable () -> Unit = {
        MemorizablesQuickCard(nextLesson = pick?.lesson, nav = nav)
    }
    val planItems = remember(plan) { plan?.items.orEmpty() }
    val todayPlan: @Composable () -> Unit = {
        TodayPlanCard(planItems, lessonById, onOpenLesson = { id -> nav.openLesson(id) })
    }
    val subjectProgress: @Composable () -> Unit = {
        KonkoorSubjectsProgress(
            subjectSummaries,
            onOpenSubject = { id -> nav.push(Route.Subject(id)) },
            onAllSubjects = { nav.goToSubjectsRoot() }
        )
    }
    val insights: @Composable () -> Unit = {
        // Graphics Pro: کارت «نمای پیشرفت» (نمودار Canvas درس‌ها + ۲۸ روز فعالیت)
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

    // ui-declutter: وضعیت بخش تاشوی «بیشتر» (بسته به‌طور پیش‌فرض) و خلاصهٔ محتوای آن
    var moreOpen by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    val moreSummary = listOfNotNull(
        if (foundationHint != null) "پایهٔ لازم" else null,
        "نمای پیشرفت",
        "پیشرفت دروس کنکور ۱۴۰۶"
    ).joinToString("، ")

    BoxWithConstraints(Modifier.fillMaxSize()) {
        // تبلت/افقی: دو ستون (درس بعدی | پایه + هفته) زیر سرصفحهٔ تمام‌عرض.
        val twoColumns = maxWidth >= 680.dp
        val listState = androidx.compose.foundation.lazy.rememberLazyListState()
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().testTag("calm_today_screen"),
            contentPadding = PaddingValues(bottom = Space.xxxl)
        ) {
            item(key = "hdr", contentType = "hdr") {
                header()
            }
            if (twoColumns) {
                item(key = "cols", contentType = "cols") {
                    Row(Modifier.fillMaxWidth().testTag("today_two_columns"), verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1.1f).staggerIn(0)) {
                            levelChip()
                            next()
                            memoQuick()
                        }
                        Column(Modifier.weight(1f).staggerIn(2)) {
                            todayPlan()
                            week()
                            // ui-declutter: کارت‌های فرعی زیر «بیشتر» (همه با یک لمس باز می‌شوند)
                            MinimalMoreToggle(expanded = moreOpen, onToggle = { moreOpen = !moreOpen }, summary = moreSummary, tag = "today_more_toggle")
                            if (moreOpen) {
                                foundation()
                                insights()
                                subjectProgress()
                            }
                        }
                    }
                }
            } else {
                // ui-declutter: بالای صفحه فقط اقدام اصلی («درس بعدی») و حداکثر سه کارت اصلی؛
                // «پایهٔ لازم»، «نمای پیشرفت» و «پیشرفت دروس کنکور ۱۴۰۶» زیر یک بخش تاشوی «بیشتر» رفتند.
                item(key = "level", contentType = "level") { Box(Modifier.staggerIn(0)) { levelChip() } }
                item(key = "next", contentType = "next") { Box(Modifier.staggerIn(1)) { next() } }
                if (planItems.isNotEmpty()) item(key = "plan", contentType = "plan") { Column(Modifier.padding(top = Space.s).staggerIn(2)) { todayPlan() } }
                item(key = "memo_quick", contentType = "memo_quick") { Box(Modifier.padding(top = Space.s).staggerIn(2)) { memoQuick() } }
                item(key = "week", contentType = "week") { Column(Modifier.padding(top = Space.s).staggerIn(3)) { week() } }
                item(key = "more_toggle", contentType = "more_toggle") {
                    MinimalMoreToggle(expanded = moreOpen, onToggle = { moreOpen = !moreOpen }, summary = moreSummary, tag = "today_more_toggle")
                }
                if (moreOpen) {
                    if (foundationHint != null) item(key = "foundation", contentType = "foundation") { Column { foundation() } }
                    item(key = "insights", contentType = "insights") { Column { insights() } }
                    item(key = "subjects", contentType = "subjects") { Column { subjectProgress() } }
                }
            }
        }
    }
}

/** اختلاف منظر سرصفحه؛ مقدار پیمایش فقط در مرحلهٔ لایه خوانده می‌شود. */
private fun Modifier.todayParallax(state: androidx.compose.foundation.lazy.LazyListState): Modifier =
    this.parallax(0.35f) { if (state.firstVisibleItemIndex == 0) state.firstVisibleItemScrollOffset.toFloat() else 0f }

private fun greetingFor(hour: Int): String = when (hour) {
    in 5..11 -> "صبح بخیر"
    in 12..16 -> "ظهر بخیر"
    in 17..19 -> "عصر بخیر"
    else -> "شب بخیر"
}

@Composable
private fun TodayHeader(daysLeft: Int, fraction: Float, night: Boolean, onRing: () -> Unit) {
    if (com.example.ui.theme.isMinimalUi()) TodayHeaderMinimal(daysLeft = daysLeft, fraction = fraction, night = night, onRing = onRing) else TodayHeaderClassic(daysLeft = daysLeft, fraction = fraction, night = night, onRing = onRing)
}

@Composable
private fun TodayHeaderClassic(daysLeft: Int, fraction: Float, night: Boolean, onRing: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val pct = "${faDigits((fraction * 100).toInt())}٪"
    val isNight = night || hour >= 19 || hour < 5
    IllustratedHero(
        title = "امروز",
        eyebrow = greetingFor(hour),
        subtitle = "یک قدم کوچک، هر روز.",
        accent = c.primary,
        art = { m -> StudyDeskScene(m, night = isNight) },
        artSize = 124.dp,
        tag = "today_hero",
        modifier = Modifier.padding(start = Space.screen, end = Space.screen, top = Space.l, bottom = Space.s),
        footer = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    GlassChip(
                        "${faDigits(daysLeft)} روز تا کنکور ۱۴۰۶",
                        strong = true,
                        modifier = Modifier
                            .semantics { contentDescription = "${faDigits(daysLeft)} روز تا کنکور ۱۴۰۶، تاریخ تخمینی" }
                            .testTag("today_countdown")
                    )
                    if (KONKOOR_1406_IS_ESTIMATE) {
                        Spacer(Modifier.height(Space.xs))
                        Text(
                            "تاریخ تخمینی · $KONKOOR_1406_LABEL",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                    }
                }
                Spacer(Modifier.width(Space.m))
                Surface(
                    onClick = onRing,
                    shape = CircleShape,
                    color = Color.Transparent,
                    modifier = Modifier
                        .semantics { contentDescription = "پیشرفت کلی $pct؛ مسیر ۱ تا ۱۰۰" }
                        .testTag("today_header_progress_ring")
                ) {
                    HeroRing(fraction = fraction, size = 62.dp, stroke = 6.dp, label = pct)
                }
            }
        }
    )
}

@Composable
private fun TodayHeaderMinimal(daysLeft: Int, fraction: Float, night: Boolean, onRing: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val pct = "${faDigits((fraction * 100).toInt())}٪"
    val isNight = night || hour >= 19 || hour < 5
    IllustratedHero(
        title = "امروز",
        eyebrow = greetingFor(hour),
        subtitle = "یک قدم کوچک، هر روز.",
        accent = c.primary,
        // مینیمال گرم: همان صحنهٔ میز مطالعه، کوچک و ایستا داخل کاشی گرد نرم
        art = { m -> StudyDeskScene(m, night = isNight) },
        artSize = 116.dp,
        tag = "today_hero",
        modifier = Modifier.padding(start = Space.screen, end = Space.screen, top = Space.l, bottom = Space.s),
        footer = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    GlassChip(
                        "${faDigits(daysLeft)} روز تا کنکور ۱۴۰۶",
                        strong = true,
                        modifier = Modifier
                            .semantics { contentDescription = "${faDigits(daysLeft)} روز تا کنکور ۱۴۰۶، تاریخ تخمینی" }
                            .testTag("today_countdown")
                    )
                    if (KONKOOR_1406_IS_ESTIMATE) {
                        Spacer(Modifier.height(Space.xs))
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
                        .semantics { contentDescription = "پیشرفت کلی $pct؛ مسیر ۱ تا ۱۰۰" }
                        .testTag("today_header_progress_ring")
                ) {
                    HeroRing(fraction = fraction, size = 62.dp, stroke = 6.dp, label = pct)
                }
            }
        }
    )
}

/** سطح شروع (از صفر / بلدم) — یک تراشهٔ کوچک برای تغییر سریع؛ انتخاب اولیه در صفحهٔ خوش‌آمد اولین اجراست. */
@Composable
private fun StartLevelChip(level: StartLevel?, onChange: (StartLevel) -> Unit) {
    if (com.example.ui.theme.isMinimalUi()) StartLevelChipMinimal(level = level, onChange = onChange) else StartLevelChipClassic(level = level, onChange = onChange)
}

@Composable
private fun StartLevelChipClassic(level: StartLevel?, onChange: (StartLevel) -> Unit) {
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
private fun StartLevelChipMinimal(level: StartLevel?, onChange: (StartLevel) -> Unit) {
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
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (selected) c.onPrimaryContainer else c.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = Space.m, vertical = Space.s)
                )
            }
        }
    }
}

@Composable
private fun NextLessonCard(pick: TodayPick, done: Int, total: Int, onOpen: () -> Unit) {
    if (com.example.ui.theme.isMinimalUi()) NextLessonCardMinimal(pick = pick, done = done, total = total, onOpen = onOpen) else NextLessonCardClassic(pick = pick, done = done, total = total, onOpen = onOpen)
}

@Composable
private fun NextLessonCardClassic(pick: TodayPick, done: Int, total: Int, onOpen: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val lesson = pick.lesson
    val subjectId = remember(lesson.id) { lesson.normalizedSubjectId() }
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val accent = readableAccent(meta.color)
    val dark = c.background.red < 0.5f
    val showArt = com.example.ui.calm.art.illustrationsOn()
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
        SectionLabelRow("درس بعدی", kindLabel, accent)
        Spacer(Modifier.height(Space.s))
        Surface(
            onClick = onOpen,
            shape = RoundedCornerShape(Radius.xl),
            color = if (dark) c.surfaceContainerHigh else c.surfaceContainerLowest,
            shadowElevation = if (dark) 0.dp else 6.dp,
            modifier = Modifier.fillMaxWidth().testTag("today_next_lesson_card")
        ) {
            Column {
                // v8: قاب قهرمانی با هنر یکتا و قطعی همین درس (نقش‌مایهٔ کتاب + هش درس) و درخشش ظریف
                // روی حلقهٔ مشترک (بیرون از صفحه/پس‌زمینه می‌ایستد، «کاهش حرکت» ← ایستا).
                // «نمایش تصاویر» خاموش ← سطح سادهٔ هم‌رنگ درس بدون هیچ هنری.
                Box(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 140.dp)
                        .then(
                            if (showArt) Modifier
                            else Modifier.background(
                                Brush.linearGradient(
                                    listOf(meta.color.copy(alpha = if (dark) 0.34f else 0.22f), meta.color.copy(alpha = 0.04f))
                                )
                            )
                        )
                        .testTag("today_next_lesson_hero")
                ) {
                    if (showArt) com.example.ui.calm.art.LessonHeroArt(lesson, Modifier.matchParentSize())
                    // خوانایی: متن هرگز وارد نوار هنر سمت پایان نمی‌شود (نشان فقط در HeroArtZone رسم می‌شود
                    // و پردهٔ تیرهٔ سمت متن کنتراست متن سفید را تضمین می‌کند).
                    Column(
                        Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxWidth()
                            .padding(
                                start = Space.xl,
                                end = if (showArt) com.example.ui.calm.art.HeroArtZone + Space.s else Space.xl,
                                top = Space.l,
                                bottom = Space.l
                            )
                    ) {
                        Text(
                            meta.shortTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (showArt) Color.White else accent,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(Space.s))
                        // تراشهٔ جلد کتابِ همین درس
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.testTag("today_next_lesson_book")) {
                            if (showArt) {
                                com.example.ui.calm.art.BookCoverObject(subjectId, lesson.grade, width = 22.dp, corner = 4.dp)
                                Spacer(Modifier.width(Space.s))
                                GlassChip(caption)
                            } else {
                                // «نمایش تصاویر» خاموش: بدون جلد مصوّر، فقط متن
                                Text(caption, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
                Column(Modifier.padding(Space.xl)) {
                    Text(
                        displayLessonTitle(lesson),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = c.onSurface
                    )
                    Spacer(Modifier.height(Space.s))
                    Text(
                        pick.reason,
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.onSurfaceVariant
                    )
                    Spacer(Modifier.height(Space.l))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "حدود ${faDigits(lesson.estimatedMinutes.coerceAtLeast(5))} دقیقه",
                                style = MaterialTheme.typography.labelMedium,
                                color = c.onSurfaceVariant
                            )
                            if (total > 0) {
                                Spacer(Modifier.height(Space.xs))
                                ThinProgress(done.toFloat() / total, height = 6.dp, barColor = accent, modifier = Modifier.widthIn(max = 160.dp))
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
    }
}

@Composable
private fun NextLessonCardMinimal(pick: TodayPick, done: Int, total: Int, onOpen: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val lesson = pick.lesson
    val subjectId = remember(lesson.id) { lesson.normalizedSubjectId() }
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val accent = readableAccent(meta.color) // مینیمال گرم: رنگ ملایم همان درس
    val dark = c.background.red < 0.5f
    val showArt = warmArtOn()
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
        // ui-declutter: برچسب «از صفر» با زیرنویس «پایه از صفر» کارت تکراری است؛ فقط یک‌بار (داخل کارت) دیده می‌شود.
        val shownKind = if (pick.kind == TodayPick.Kind.FROM_ZERO && caption.contains(kindLabel)) "" else kindLabel
        SectionLabelRow("درس بعدی", shownKind, accent)
        Spacer(Modifier.height(Space.s))
        // minimal-ui: کارت تخت با خط مویی؛ بدون قاب مصوّر، گرادیان و سایه.
        CalmCard(
            onClick = onOpen,
            contentPadding = PaddingValues(Space.xl),
            modifier = Modifier.testTag("today_next_lesson_card")
        ) {
            // سرِ کارت: جلد کوچک کتاب همین درس داخل کاشی رنگی ملایم + نام درس به رنگ خودش
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.testTag("today_next_lesson_book")) {
                if (showArt) {
                    Box(
                        Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(warmTint(accent)),
                        contentAlignment = Alignment.Center
                    ) {
                        WarmBookThumb(subjectId, lesson.grade, width = 32.dp)
                    }
                } else {
                    SubjectSvgBadge(subjectId = subjectId, size = 44.dp, iconSize = 22.dp)
                }
                Spacer(Modifier.width(Space.m))
                Column(Modifier.weight(1f)) {
                    Text(
                        meta.shortTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (caption.isNotBlank()) {
                        Text(
                            caption,
                            style = MaterialTheme.typography.labelMedium,
                            color = c.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(Modifier.height(Space.l))
            Text(
                displayLessonTitle(lesson),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = c.onSurface
            )
            Spacer(Modifier.height(Space.s))
            Text(
                pick.reason,
                style = MaterialTheme.typography.bodyMedium,
                color = c.onSurfaceVariant
            )
            Spacer(Modifier.height(Space.l))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "حدود ${faDigits(lesson.estimatedMinutes.coerceAtLeast(5))} دقیقه",
                        style = MaterialTheme.typography.labelMedium,
                        color = c.onSurfaceVariant
                    )
                    if (total > 0) {
                        Spacer(Modifier.height(Space.xs))
                        ThinProgress(done.toFloat() / total, height = 5.dp, barColor = accent, modifier = Modifier.widthIn(max = 160.dp))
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

/** سرتیتر کوچک بخش با یک برچسب رنگی در انتها. */
@Composable
private fun SectionLabelRow(title: String, badge: String, accent: Color) {
    if (com.example.ui.theme.isMinimalUi()) SectionLabelRowMinimal(title = title, badge = badge, accent = accent) else SectionLabelRowClassic(title = title, badge = badge, accent = accent)
}

@Composable
private fun SectionLabelRowClassic(title: String, badge: String, accent: Color) {
    val c = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.onBackground, modifier = Modifier.weight(1f))
        Text(
            badge,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = accent,
            modifier = Modifier
                .clip(RoundedCornerShape(Radius.xs))
                .background(accent.copy(alpha = 0.12f))
                .padding(horizontal = Space.s, vertical = Space.xxs + 1.dp)
        )
    }
}

@Composable
private fun SectionLabelRowMinimal(title: String, badge: String, accent: Color) {
    val c = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = c.onSurfaceVariant, modifier = Modifier.weight(1f))
        // ui-declutter: برچسب خالی یعنی همان معنا در کارت زیرش آمده است.
        if (badge.isNotBlank()) Text(
            badge,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = accent,
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(warmTint(accent))
                .padding(horizontal = Space.m, vertical = Space.xxs + 1.dp)
        )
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
    if (com.example.ui.theme.isMinimalUi()) FoundationHintRowMinimal(lesson = lesson, title = title, neededBy = neededBy, onOpen = onOpen, onAll = onAll) else FoundationHintRowClassic(lesson = lesson, title = title, neededBy = neededBy, onOpen = onOpen, onAll = onAll)
}

@Composable
private fun FoundationHintRowClassic(lesson: com.example.data.curriculum.ZeroLesson, title: String, neededBy: Int, onOpen: () -> Unit, onAll: () -> Unit) {
    val c = MaterialTheme.colorScheme
    SectionHeader("پایهٔ لازم", action = "همهٔ پایه‌ها", onAction = onAll)
    CalmCard(
        modifier = Modifier.padding(horizontal = Space.screen).testTag("today_foundation_card"),
        onClick = onOpen,
        contentPadding = PaddingValues(horizontal = Space.l, vertical = Space.m)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (com.example.ui.calm.art.illustrationsOn()) {
                // v8: تصویرک ایستا و یکتای همان درس پایه (کش‌شده، بدون حرکت)
                com.example.ui.calm.art.LessonThumb(lesson, Modifier.size(52.dp).clip(RoundedCornerShape(Radius.m)))
            } else {
                Box(
                    Modifier.size(52.dp).clip(RoundedCornerShape(Radius.m)).background(c.tertiaryContainer.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) { PageFlipBookArt(Modifier.size(46.dp), accent = c.tertiary) }
            }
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

@Composable
private fun FoundationHintRowMinimal(lesson: com.example.data.curriculum.ZeroLesson, title: String, neededBy: Int, onOpen: () -> Unit, onAll: () -> Unit) {
    val c = MaterialTheme.colorScheme
    SectionHeader("پایهٔ لازم", action = "همهٔ پایه‌ها", onAction = onAll)
    CalmCard(
        modifier = Modifier.padding(horizontal = Space.screen).testTag("today_foundation_card"),
        onClick = onOpen,
        contentPadding = PaddingValues(horizontal = Space.l, vertical = Space.m)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (warmArtOn()) {
                WarmArtTile(size = 48.dp, accent = c.tertiary, corner = 14.dp, artScale = 0.8f) { m -> com.example.ui.calm.art.LessonThumb(lesson, m.clip(RoundedCornerShape(8.dp))) }
                Spacer(Modifier.width(Space.m))
            }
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

private val persianWeekInitials = listOf("ی", "د", "س", "چ", "پ", "ج", "ش") // یکشنبه … شنبه
private val persianWeekNames = listOf("یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه", "شنبه")

@Composable
private fun WeekCard(days: Set<Long>, streak: Int, minutes: Int, goal: Int) {
    if (com.example.ui.theme.isMinimalUi()) WeekCardMinimal(days = days, streak = streak, minutes = minutes, goal = goal) else WeekCardClassic(days = days, streak = streak, minutes = minutes, goal = goal)
}

@Composable
private fun WeekCardClassic(days: Set<Long>, streak: Int, minutes: Int, goal: Int) {
    val c = MaterialTheme.colorScheme
    val today = remember { StreakCalculator.todayEpochDay() }
    val week = remember(today) { (6 downTo 0).map { today - it } }
    val goalFraction = if (goal <= 0) 0f else (minutes.toFloat() / goal).coerceIn(0f, 1f)
    SectionHeader("هفتهٔ من")
    // v7 گرافیکی: جشن یک‌باره (در هر اجرای برنامه) وقتی پیوستگی به یک نقطهٔ عطف می‌رسد
    val milestone = streak in streakMilestones
    val still = com.example.ui.calm.art.reduceMotion()
    val celebrate = remember(streak, still) { milestone && !still && StreakCelebrationOnce.first(streak) }
    Box(Modifier.fillMaxWidth()) {
    WeekCardBody(days, streak, minutes, goal, today, week, goalFraction, milestone)
    if (celebrate) {
        com.example.ui.calm.art.CelebrationBurst(
            com.example.ui.calm.art.CelebrationVariant.STAR_SHOWER,
            Modifier.matchParentSize(),
            intensity = if (streak >= 14) 2 else 1
        )
    }
    }
}

@Composable
private fun WeekCardMinimal(days: Set<Long>, streak: Int, minutes: Int, goal: Int) {
    val c = MaterialTheme.colorScheme
    val today = remember { StreakCalculator.todayEpochDay() }
    val week = remember(today) { (6 downTo 0).map { today - it } }
    val goalFraction = if (goal <= 0) 0f else (minutes.toFloat() / goal).coerceIn(0f, 1f)
    SectionHeader("هفتهٔ من")
    val milestone = streak in streakMilestones
    WeekCardBody(days, streak, minutes, goal, today, week, goalFraction, milestone)
}

private val streakMilestones = setOf(3, 7, 14, 21, 30, 50, 75, 100, 150, 200, 365)

private object StreakCelebrationOnce {
    private val shown = HashSet<Int>()
    @Synchronized fun first(streak: Int): Boolean = shown.add(streak)
}

@Composable
private fun WeekCardBody(
    days: Set<Long>, streak: Int, minutes: Int, goal: Int,
    today: Long, week: List<Long>, goalFraction: Float, milestone: Boolean
) {
    if (com.example.ui.theme.isMinimalUi()) WeekCardBodyMinimal(days = days, streak = streak, minutes = minutes, goal = goal, today = today, week = week, goalFraction = goalFraction, milestone = milestone) else WeekCardBodyClassic(days = days, streak = streak, minutes = minutes, goal = goal, today = today, week = week, goalFraction = goalFraction, milestone = milestone)
}

@Composable
private fun WeekCardBodyClassic(
    days: Set<Long>, streak: Int, minutes: Int, goal: Int,
    today: Long, week: List<Long>, goalFraction: Float, milestone: Boolean
) {
    val c = MaterialTheme.colorScheme
    CalmCard(modifier = Modifier.padding(horizontal = Space.screen).testTag("today_week_card")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center) {
                ProgressRing(fraction = goalFraction, size = 64.dp, stroke = 7.dp, label = null)
                StreakFlame(Modifier.size(30.dp), lit = streak > 0 || minutes > 0)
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
                        "🏆 نقطهٔ عطف: ${faDigits(streak)} روز پشت سر هم!",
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
                val idx = (((d + 4) % 7 + 7) % 7).toInt() // epochDay 0 = پنج‌شنبه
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
                    val fill = c.primary
                    val track = c.outlineVariant
                    val glowC = c.tertiary
                    val onFill = c.onPrimary
                    Canvas(Modifier.size(30.dp)) {
                        when {
                            studied -> {
                                drawCircle(Brush.radialGradient(listOf(fill.copy(alpha = 0.35f), Color.Transparent)), radius = size.minDimension / 2f)
                                drawCircle(Brush.linearGradient(listOf(fill, glowC)), radius = size.minDimension * 0.36f)
                                val u = size.minDimension
                                val tick = androidx.compose.ui.graphics.Path().apply {
                                    moveTo(u * 0.34f, u * 0.52f); lineTo(u * 0.45f, u * 0.63f); lineTo(u * 0.67f, u * 0.40f)
                                }
                                drawPath(tick, onFill, style = Stroke(u * 0.08f, cap = StrokeCap.Round))
                            }
                            isToday -> drawCircle(fill, style = Stroke(size.minDimension * 0.1f, cap = StrokeCap.Round))
                            else -> drawCircle(track, style = Stroke(size.minDimension * 0.08f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekCardBodyMinimal(
    days: Set<Long>, streak: Int, minutes: Int, goal: Int,
    today: Long, week: List<Long>, goalFraction: Float, milestone: Boolean
) {
    val c = MaterialTheme.colorScheme
    CalmCard(modifier = Modifier.padding(horizontal = Space.screen).testTag("today_week_card")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProgressRing(fraction = goalFraction, size = 56.dp, stroke = 4.dp, label = "${faDigits((goalFraction * 100).toInt())}٪")
            Spacer(Modifier.width(Space.m))
            Column(Modifier.weight(1f)) {
                Text(
                    "${faDigits(minutes)} از ${faDigits(goal)} دقیقهٔ امروز",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    if (streak > 0) "${faDigits(streak)} روز پیوسته" else "با کامل کردن یک درس، پیوستگی شروع می‌شود",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
                if (milestone) {
                    Text(
                        "🏆 نقطهٔ عطف: ${faDigits(streak)} روز پشت سر هم!",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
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
                val idx = (((d + 4) % 7 + 7) % 7).toInt() // epochDay 0 = پنج‌شنبه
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
                    val fill = c.primary
                    val track = c.primary.copy(alpha = 0.18f)
                    val glowC = c.tertiary
                    val onFill = c.onPrimary
                    Canvas(Modifier.size(30.dp)) {
                        when {
                            studied -> {
                                drawCircle(fill, radius = size.minDimension * 0.4f)
                                val u = size.minDimension
                                val tick = androidx.compose.ui.graphics.Path().apply {
                                    moveTo(u * 0.34f, u * 0.52f); lineTo(u * 0.45f, u * 0.63f); lineTo(u * 0.67f, u * 0.40f)
                                }
                                drawPath(tick, onFill, style = Stroke(u * 0.08f, cap = StrokeCap.Round))
                            }
                            isToday -> drawCircle(fill, style = Stroke(size.minDimension * 0.1f, cap = StrokeCap.Round))
                            else -> drawCircle(track, style = Stroke(size.minDimension * 0.08f))
                        }
                    }
                }
            }
        }
    }
}
