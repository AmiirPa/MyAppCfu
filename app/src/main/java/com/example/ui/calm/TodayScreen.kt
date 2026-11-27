package com.example.ui.calm

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.calm.art.StreakFlame
import com.example.ui.calm.art.StudyDeskScene
import com.example.ui.calm.art.SubjectIllustration
import com.example.ui.calm.art.TrophyArt
import com.example.ui.calm.art.TwinkleStars
import com.example.ui.theme.HomeSection
import com.example.ui.theme.LocalAppThemeController
import com.example.ui.theme.rememberUiPrefs
import com.example.util.StreakCalculator
import java.util.Calendar

/*
 * صفحهٔ «امروز» نسخهٔ ۵
 * --------------------
 * بخش‌ها (سلام و پیشرفت، درس بعدی، هدف روزانه، هفتهٔ من، دسترسی سریع، درس‌های پیش رو)
 * به ترتیب و نمایشی که کاربر در تنظیمات شخصی‌سازی انتخاب کرده چیده می‌شوند و با
 * ورود پلکانی ظاهر می‌شوند. هیچ مسیر یا ابزاری حذف نشده است.
 */

@Composable
fun TodayScreen(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val prefs = LocalCalmPrefs.current
    val ui = rememberUiPrefs()
    val controller = LocalAppThemeController.current
    val reviewQueue by viewModel.adaptiveReviewQueue.collectAsStateWithLifecycle()
    val focusMinutes by viewModel.focusMinutesToday.collectAsStateWithLifecycle()
    val lessonById = remember(uiState.allLessons) {
        if (uiState.allLessons === FlashcardAndQuizBank.allLessons) FlashcardAndQuizBank.lessonsById
        else uiState.allLessons.associateBy { it.id }
    }
    val path = remember(prefs.startStage, uiState.allLessons, uiState.lessonProgressMap) {
        buildPathState(prefs.startStage, uiState.allLessons, lessonById, uiState.lessonProgressMap)
    }
    val streak = remember(uiState.completedStudyDays) {
        StreakCalculator.currentStreak(uiState.completedStudyDays)
    }
    val upcomingLessons: List<ZeroLesson> = remember(path, uiState.lessonProgressMap) {
        val nextId = path.nextLesson?.id ?: return@remember emptyList()
        val result = ArrayList<ZeroLesson>(3)
        var passedNext = false
        outer@ for (stepView in path.steps) {
            for (lesson in stepView.lessons) {
                if (lesson.id == nextId) {
                    passedNext = true
                    continue
                }
                if (passedNext && uiState.lessonProgressMap[lesson.id]?.isCompleted != true) {
                    result.add(lesson)
                    if (result.size >= 3) break@outer
                }
            }
        }
        result
    }
    val sections = ui.homeOrder.filter { it !in ui.hiddenSections }

    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
    // صفحهٔ پهن (گوشی افقی، تبلت افقی): دو ستون تا کارت اصلی کل ارتفاع را نگیرد و فضای خالی بزرگ نماند.
    if (maxWidth >= 760.dp) {
        val primary = setOf(HomeSection.NEXT_LESSON, HomeSection.MEMORIZE, HomeSection.UPCOMING)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .testTag("calm_today_screen")
                .padding(bottom = 36.dp)
        ) {
            if (HomeSection.HERO in sections) TodayHero(path = path, streak = streak, nav = nav)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1.15f)) {
                    sections.filter { it in primary }.forEach { section ->
                        TodaySectionContent(section, path, uiState, nav, focusMinutes, controller.dailyStudyGoalMinutes, reviewQueue.size, streak, upcomingLessons)
                    }
                }
                Column(Modifier.weight(1f)) {
                    sections.filter { it !in primary && it != HomeSection.HERO }.forEach { section ->
                        TodaySectionContent(section, path, uiState, nav, focusMinutes, controller.dailyStudyGoalMinutes, reviewQueue.size, streak, upcomingLessons)
                    }
                }
            }
            TodayCustomizeButton(nav)
        }
        return@BoxWithConstraints
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("calm_today_screen"),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        sections.forEachIndexed { index, section ->
            when (section) {
                HomeSection.HERO -> staggerItem(key = "today_header", index = index) {
                    TodayHero(path = path, streak = streak, nav = nav)
                }
                HomeSection.NEXT_LESSON -> staggerItem(key = "today_next_lesson", index = index) {
                    NextLessonSection(path = path, uiState = uiState, nav = nav)
                }
                HomeSection.MEMORIZE -> {
                    val next = path.nextLesson
                    if (next != null) {
                        staggerItem(key = "today_memorize", index = index) {
                            Column {
                                SectionHeader("پیش از شروع", action = "همهٔ حفظی‌ها", onAction = { nav.push(Route.Memorize(null)) })
                                MemorizeBeforeCard(next = next, nav = nav, modifier = Modifier.padding(horizontal = ScreenPadding))
                            }
                        }
                    }
                }
                HomeSection.DAILY_GOAL -> staggerItem(key = "today_daily_goal", index = index) {
                    TodayStatsRow(
                        minutes = focusMinutes,
                        goal = controller.dailyStudyGoalMinutes,
                        reviewCount = reviewQueue.size,
                        nav = nav
                    )
                }
                HomeSection.WEEK -> staggerItem(key = "today_week", index = index) {
                    WeekStreakCard(uiState.completedStudyDays, streak)
                }
                HomeSection.QUICK -> staggerItem(key = "today_quick_pair", index = index) {
                    QuickPair(path = path, nav = nav)
                }
                HomeSection.UPCOMING -> if (upcomingLessons.isNotEmpty()) {
                    staggerItem(key = "today_upcoming_card", index = index) {
                        UpcomingSection(upcomingLessons, nav)
                    }
                }
            }
        }
        item(key = "today_customize") { TodayCustomizeButton(nav) }
    }
    }
}

@Composable
private fun TodayCustomizeButton(nav: CalmNavigator) {
    Box(Modifier.fillMaxWidth().padding(top = 20.dp), contentAlignment = Alignment.Center) {
        TextButton(onClick = { nav.push(Route.Tool(ToolId.ADVANCED_SETTINGS, "home")) }) {
            Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("چیدمان این صفحه", style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** یک بخش صفحهٔ امروز (برای چیدمان دوستونهٔ صفحه‌های پهن). */
@Composable
private fun TodaySectionContent(
    section: HomeSection,
    path: PathState,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    focusMinutes: Int,
    goal: Int,
    reviewCount: Int,
    streak: Int,
    upcomingLessons: List<ZeroLesson>
) {
    when (section) {
        HomeSection.HERO -> TodayHero(path = path, streak = streak, nav = nav)
        HomeSection.NEXT_LESSON -> NextLessonSection(path = path, uiState = uiState, nav = nav)
        HomeSection.MEMORIZE -> path.nextLesson?.let { next ->
            Column {
                SectionHeader("پیش از شروع", action = "همهٔ حفظی‌ها", onAction = { nav.push(Route.Memorize(null)) })
                MemorizeBeforeCard(next = next, nav = nav, modifier = Modifier.padding(horizontal = ScreenPadding))
            }
        }
        HomeSection.DAILY_GOAL -> TodayStatsRow(minutes = focusMinutes, goal = goal, reviewCount = reviewCount, nav = nav)
        HomeSection.WEEK -> WeekStreakCard(uiState.completedStudyDays, streak)
        HomeSection.QUICK -> QuickPair(path = path, nav = nav)
        HomeSection.UPCOMING -> if (upcomingLessons.isNotEmpty()) UpcomingSection(upcomingLessons, nav)
    }
}

private fun greetingFor(hour: Int): String = when (hour) {
    in 5..11 -> "صبح بخیر"
    in 12..16 -> "ظهر بخیر"
    in 17..19 -> "عصر بخیر"
    else -> "شب بخیر"
}

/** ── سربرگ امروز: سلام، عنوان، پیشرفت کلی و پیوستگی (تخت و مینیمال) ── */
@Composable
private fun TodayHero(path: PathState, streak: Int, nav: CalmNavigator) {
    val colors = MaterialTheme.colorScheme
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val percentText = "${faDigits((path.fraction * 100).toInt())}٪"
    Column(Modifier.fillMaxWidth().padding(start = ScreenPadding, end = ScreenPadding, top = 20.dp, bottom = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = greetingFor(hour),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant
                )
                Text(
                    text = "امروز",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.onBackground
                )
            }
            Surface(
                onClick = { nav.push(Route.Tool(ToolId.PATH_100)) },
                shape = CircleShape,
                color = Color.Transparent,
                modifier = Modifier
                    .size(56.dp)
                    .semantics { contentDescription = "پیشرفت کلی $percentText، مشاهده مسیر ۱ تا ۱۰۰" }
                    .testTag("today_header_progress_ring")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    ProgressRing(fraction = path.fraction, size = 52.dp, stroke = 5.dp, label = percentText)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusPill(
                text = if (streak > 0) "${faDigits(streak)} روز پیوسته" else "پیوستگی را امروز شروع کن",
                color = if (streak > 0) Tone.tertiary else colors.onSurfaceVariant,
                containerColor = if (streak > 0) Tone.tertiary.copy(alpha = 0.12f) else colors.surfaceVariant.copy(alpha = 0.6f)
            )
            StatusPill(
                text = "${faDigits(path.doneLessons)} از ${faDigits(path.totalLessons)} درس",
                color = colors.onSurfaceVariant,
                containerColor = colors.surfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}

/** ── درس بعدی مسیر: کارت قهرمانی با تصویر متحرک همان درس ── */
@Composable
private fun NextLessonSection(path: PathState, uiState: KonkoorUiState, nav: CalmNavigator) {
    val colors = MaterialTheme.colorScheme
    val ui = rememberUiPrefs()
    val next = path.nextLesson
    if (uiState.allLessons.isEmpty()) {
        Column(Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SkeletonBlock(height = 22.dp)
            SkeletonBlock(height = 90.dp)
            QuietNote("در حال آماده کردن درس‌ها…", modifier = Modifier.padding(0.dp))
        }
        return
    }
    if (next == null) {
        HeroBanner(
            title = "تبریک! کل مسیر تمام شد",
            subtitle = "حالا وقت تثبیت با آزمون‌های کوتاه و مرورهای هوشمند است.",
            modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp),
            art = { m -> TrophyArt(m) }
        ) {
            PrimaryAction("شروع آزمون تمرینی", modifier = Modifier.fillMaxWidth()) {
                nav.push(Route.PickSubject(forQuiz = true))
            }
        }
        return
    }
    val subjectId = remember(next.id) { next.normalizedSubjectId() }
    val subject = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val started = path.doneLessons > 0
    val nextStep = path.nextStep
    val stepNum = nextStep?.step?.stepNumber
    val stepTotal = nextStep?.lessons?.size ?: 0
    val stepDone = remember(nextStep, uiState.lessonProgressMap) {
        nextStep?.lessons?.count { uiState.lessonProgressMap[it.id]?.isCompleted == true } ?: 0
    }
    val cleanChapter = remember(next.chapterTitle, next.title) {
        extractDistinctChapterLabel(next.chapterTitle, next.title)
    }
    val contextMeta = remember(stepNum, cleanChapter, next.grade) {
        val gradeText = if (next.grade.label == "زیر صفر") "آموزش از پایه" else "پایه ${next.grade.label}"
        buildString {
            if (stepNum != null) {
                append("قدم ${faDigits(stepNum)}")
                append(" • ")
            }
            append(cleanChapter ?: gradeText)
        }
    }
    SectionHeader(if (started) "ادامهٔ مسیر" else "پیشنهاد امروز")
    CalmCard(
        modifier = Modifier
            .padding(horizontal = ScreenPadding)
            .testTag("today_next_lesson_card"),
        onClick = { nav.openLesson(next.id) },
        accentBorder = subject.color,
        contentPadding = PaddingValues(0.dp)
    ) {
        // هالهٔ بسیار ملایم رنگ همان درس: کارت اصلی امروز گرم و زنده، ولی آرام.
        val heroBrush = remember(subject.color) {
            Brush.linearGradient(listOf(subject.color.copy(alpha = 0.13f), subject.color.copy(alpha = 0.02f)))
        }
        Column(Modifier.fillMaxWidth().background(heroBrush).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = subject.shortTitle,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = readableAccent(subject.color),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = contextMeta,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = next.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "حدود ${faDigits(next.estimatedMinutes.coerceAtLeast(5))} دقیقه",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(12.dp))
            if (ui.showIllustrations) {
                SubjectIllustration(subjectId, Modifier.size(72.dp))
            } else {
                SubjectSvgBadge(subjectId = subjectId, size = 48.dp, iconSize = 24.dp)
            }
        }
        if (stepNum != null && stepTotal > 0) {
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "پیشرفت قدم ${faDigits(stepNum)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${faDigits(stepDone)} از ${faDigits(stepTotal)} درس",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(6.dp))
            ThinProgress(fraction = stepDone.toFloat() / stepTotal.toFloat(), height = 5.dp, barColor = readableAccent(subject.color))
        }
        Spacer(Modifier.height(18.dp))
        PrimaryAction(
            text = if (started) "ادامهٔ مطالعه" else "شروع مطالعه",
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("today_start_lesson_btn")
        ) { nav.openLesson(next.id) }
        }
    }
}

/** ── هدف امروز + مرور امروز در دو کاشی هم‌اندازه ── */
@Composable
private fun TodayStatsRow(minutes: Int, goal: Int, reviewCount: Int, nav: CalmNavigator) {
    val colors = MaterialTheme.colorScheme
    val safeGoal = goal.coerceAtLeast(1)
    val fraction = (minutes.toFloat() / safeGoal).coerceIn(0f, 1f)
    SectionHeader("امروز در یک نگاه")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(horizontal = ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(Gap.m)
    ) {
        CalmCard(
            modifier = Modifier.weight(1f).fillMaxHeight().testTag("today_daily_goal_card"),
            onClick = { nav.push(Route.Tool(ToolId.DAILY_PLAN)) },
            contentPadding = PaddingValues(14.dp)
        ) {
            ProgressRing(fraction = fraction, size = 44.dp, stroke = 5.dp, label = "${faDigits((fraction * 100).toInt())}٪")
            Spacer(Modifier.height(Gap.m))
            Text("هدف امروز", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.onSurface)
            Spacer(Modifier.height(2.dp))
            Text(
                if (minutes >= safeGoal) "کامل شد" else "${faDigits(minutes)} از ${faDigits(safeGoal)} دقیقه",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 1
            )
        }
        CalmCard(
            modifier = Modifier.weight(1f).fillMaxHeight().testTag("today_review_row"),
            onClick = { nav.push(Route.Review) },
            contentPadding = PaddingValues(14.dp)
        ) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(colors.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Autorenew, contentDescription = null, tint = colors.primary, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(Gap.m))
            Text("مرور امروز", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.onSurface)
            Spacer(Modifier.height(2.dp))
            Text(
                if (reviewCount == 0) "به‌روز هستی" else "${faDigits(reviewCount)} مورد آماده",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

private val persianWeekInitials = listOf("ی", "د", "س", "چ", "پ", "ج", "ش") // یکشنبه … شنبه

/** ── هفتهٔ من: هفت روز اخیر با نقطه‌های پرشده برای روزهای مطالعه ── */
@Composable
private fun WeekStreakCard(days: Set<Long>, streak: Int) {
    val colors = MaterialTheme.colorScheme
    val today = remember { StreakCalculator.todayEpochDay() }
    val week = remember(days, today) { (6 downTo 0).map { today - it } }
    SectionHeader("هفتهٔ من")
    CalmCard(modifier = Modifier.padding(horizontal = ScreenPadding).testTag("today_week_card")) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            week.forEach { d ->
                val studied = d in days
                val isToday = d == today
                // epochDay 0 = پنج‌شنبه؛ (d + 4) % 7 → ۰ = یکشنبه
                val idx = (((d + 4) % 7 + 7) % 7).toInt()
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        persianWeekInitials[idx],
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isToday) colors.primary else colors.onSurfaceVariant,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                    )
                    Spacer(Modifier.height(6.dp))
                    val fill = colors.primary
                    val track = colors.surfaceVariant
                    Canvas(Modifier.size(30.dp)) {
                        if (studied) {
                            drawCircle(fill)
                            val s = size.minDimension
                            val p = androidx.compose.ui.graphics.Path().apply {
                                moveTo(s * 0.30f, s * 0.52f); lineTo(s * 0.44f, s * 0.66f); lineTo(s * 0.70f, s * 0.38f)
                            }
                            drawPath(p, Color.White, style = Stroke(s * 0.09f, cap = StrokeCap.Round))
                        } else {
                            if (isToday) {
                                drawCircle(fill.copy(alpha = 0.22f))
                                drawCircle(fill, style = Stroke(size.minDimension * 0.08f))
                            } else {
                                drawCircle(track, style = Stroke(size.minDimension * 0.08f))
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = if (streak > 0) "پیوستگی فعلی: ${faDigits(streak)} روز" else "با کامل کردن یک درس، پیوستگی‌ات شروع می‌شود.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant
        )
    }
}

/** ── دسترسی سریع: برنامه‌ریز و تمرین ── */
@Composable
private fun QuickPair(path: PathState, nav: CalmNavigator) {
    SectionHeader("دسترسی سریع")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(horizontal = ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(Gap.m)
    ) {
        ShortcutTile(
            title = "برنامه و نقشهٔ راه",
            subtitle = "${faDigits(path.doneLessons)} از ${faDigits(path.totalLessons)} درس مسیر",
            icon = Icons.AutoMirrored.Filled.EventNote,
            modifier = Modifier.weight(1f).fillMaxHeight().testTag("today_open_smart_planner_btn"),
            onClick = { nav.push(Route.Tool(ToolId.PLANNER)) }
        )
        ShortcutTile(
            title = "تمرین و آزمون",
            subtitle = "تست، فلش‌کارت و آزمون واقعی",
            icon = Icons.Filled.EditNote,
            tint = Tone.secondary,
            modifier = Modifier.weight(1f).fillMaxHeight().testTag("today_open_practice_btn"),
            onClick = { nav.push(Route.Practice) }
        )
    }
}

/** ── سه درس بعدی مسیر + دسترسی مستقیم به کل مسیر ۱ تا ۱۰۰ ── */
@Composable
private fun UpcomingSection(upcomingLessons: List<ZeroLesson>, nav: CalmNavigator) {
    val colors = MaterialTheme.colorScheme
    SectionHeader(
        "در ادامهٔ مسیر",
        action = "مسیر ۱ تا ۱۰۰",
        onAction = { nav.push(Route.Tool(ToolId.PATH_100)) },
        modifier = Modifier.testTag("today_open_path_100_btn")
    )
    CalmCard(
        modifier = Modifier.padding(horizontal = ScreenPadding),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        upcomingLessons.forEachIndexed { idx, lesson ->
            val subId = remember(lesson.id) { lesson.normalizedSubjectId() }
            val subjectTitle = remember(subId) { SubjectCatalog.getSubjectById(subId).shortTitle }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
                    .clickable { nav.openLesson(lesson.id) }
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("today_upcoming_lesson_${idx + 2}")
            ) {
                SubjectSvgBadge(subjectId = subId, size = 40.dp, iconSize = 20.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(lesson.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = colors.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "$subjectTitle • ${faDigits(lesson.estimatedMinutes.coerceAtLeast(5))} دقیقه",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = colors.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(18.dp))
            }
            if (idx < upcomingLessons.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 66.dp, end = 14.dp),
                    thickness = 0.5.dp,
                    color = colors.outlineVariant.copy(alpha = 0.5f)
                )
            }
        }
    }
}

/**
 * عنوان فصل را از ایموجی‌های ابتدایی پاک می‌کند و تنها در صورتی نمایش می‌دهد
 * که با عنوان خود درس هم‌پوشانی تکراری نداشته باشد.
 */
private fun extractDistinctChapterLabel(chapterTitle: String, lessonTitle: String): String? {
    val cleaned = chapterTitle
        .trim()
        .dropWhile { ch -> !ch.isLetterOrDigit() }
        .trim()
    if (cleaned.isBlank()) return null
    val normChapter = cleaned.replace(Regex("[\\s:،؛—–\\-]+"), "")
    val normLesson = lessonTitle.replace(Regex("[\\s:،؛—–\\-]+"), "")
    if (normChapter.isEmpty()) return null
    val prefixLen = minOf(14, normChapter.length, normLesson.length)
    val looksDuplicate =
        normLesson.contains(normChapter.take(prefixLen), ignoreCase = true) ||
            normChapter.contains(normLesson.take(prefixLen), ignoreCase = true)
    return if (looksDuplicate) null else cleaned
}

