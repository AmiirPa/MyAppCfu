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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Autorenew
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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("calm_today_screen"),
        contentPadding = PaddingValues(bottom = 48.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(14.dp)
    ) {
        sections.forEachIndexed { index, section ->
            when (section) {
                HomeSection.HERO -> staggerItem(key = "today_header", index = index) {
                    TodayHero(path = path, streak = streak, nav = nav)
                }
                HomeSection.NEXT_LESSON -> staggerItem(key = "today_next_lesson", index = index) {
                    NextLessonSection(path = path, uiState = uiState, nav = nav)
                }
                HomeSection.DAILY_GOAL -> staggerItem(key = "today_daily_goal", index = index) {
                    DailyGoalCard(
                        minutes = focusMinutes,
                        goal = controller.dailyStudyGoalMinutes,
                        onClick = { nav.push(Route.Tool(ToolId.DAILY_PLAN)) }
                    )
                }
                HomeSection.WEEK -> staggerItem(key = "today_week", index = index) {
                    WeekStreakCard(uiState.completedStudyDays, streak)
                }
                HomeSection.QUICK -> staggerItem(key = "today_quick_pair", index = index) {
                    QuickPair(path = path, reviewCount = reviewQueue.size, nav = nav)
                }
                HomeSection.UPCOMING -> if (upcomingLessons.isNotEmpty()) {
                    staggerItem(key = "today_upcoming_card", index = index) {
                        UpcomingSection(upcomingLessons, nav)
                    }
                }
            }
        }
        item(key = "today_customize") {
            Box(Modifier.fillMaxWidth().padding(top = 18.dp), contentAlignment = Alignment.Center) {
                TextButton(onClick = { nav.push(Route.Tool(ToolId.ADVANCED_SETTINGS)) }) {
                    Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("شخصی‌سازی این صفحه", style = MaterialTheme.typography.labelLarge)
                }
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

/** ── سلام و پیشرفت کلی: صحنهٔ متحرک روز/شب، شعلهٔ پیوستگی و حلقهٔ پیشرفت ── */
@Composable
private fun TodayHero(path: PathState, streak: Int, nav: CalmNavigator) {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.red < 0.5f
    val ui = rememberUiPrefs()
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val night = hour >= 19 || hour < 5
    val percentText = "${faDigits((path.fraction * 100).toInt())}٪"
    // آسمان شاد: روز = بنفش ← صورتی ← نارنجی؛ شب = نیلی ← بنفش با ستاره‌های چشمک‌زن
    val skyBrush = remember(colors.primary, colors.secondary, colors.tertiary, night) {
        if (night) Brush.linearGradient(listOf(Color(0xFF2B1C6B), Color(0xFF5B2A9E), Color(0xFFB0397F)))
        else Brush.linearGradient(listOf(Color(0xFF6D4AFF), Color(0xFFC13FD0), Color(0xFFF2545B)))
    }
    val onSky = Color.White
    val onSkyMuted = Color.White.copy(alpha = 0.85f)

    Column(Modifier.fillMaxWidth().padding(start = ScreenPadding, end = ScreenPadding, top = 18.dp, bottom = 10.dp)) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = Color.Transparent,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(Modifier.fillMaxWidth().background(skyBrush)) {
                if (ui.showIllustrations) {
                    TwinkleStars(Modifier.matchParentSize(), Color.White, count = if (night) 14 else 8)
                }
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = greetingFor(hour),
                                style = MaterialTheme.typography.labelLarge,
                                color = onSkyMuted
                            )
                            Text(
                                text = "امروز",
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = onSky
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "مسیر فرهنگیان ۱۴۰۶",
                                style = MaterialTheme.typography.bodySmall,
                                color = onSkyMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            onClick = { nav.push(Route.Tool(ToolId.PATH_100)) },
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier
                                .size(64.dp)
                                .semantics { contentDescription = "پیشرفت کلی $percentText، مشاهده مسیر ۱ تا ۱۰۰" }
                                .testTag("today_header_progress_ring")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                ProgressRing(fraction = path.fraction, size = 52.dp, stroke = 5.dp, label = percentText)
                            }
                        }
                    }
                    if (ui.showIllustrations) {
                        StudyDeskScene(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            night = night
                        )
                    } else {
                        Spacer(Modifier.height(14.dp))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StreakFlame(Modifier.size(26.dp), lit = streak > 0)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (streak > 0) "${faDigits(streak)} روز پیوسته" else "امروز پیوستگی را شروع کن",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = onSky
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = "${faDigits(path.doneLessons)} از ${faDigits(path.totalLessons)} درس",
                            style = MaterialTheme.typography.labelMedium,
                            color = onSkyMuted
                        )
                    }
                }
            }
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
    SectionLabel(if (started) "ادامهٔ مسیر امروز" else "پیشنهاد مطالعهٔ امروز")
    CalmCard(
        modifier = Modifier
            .padding(horizontal = ScreenPadding)
            .testTag("today_next_lesson_card"),
        onClick = { nav.openLesson(next.id) },
        contentPadding = PaddingValues(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = subject.shortTitle,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = subject.color,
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
                    fontWeight = FontWeight.ExtraBold,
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
            if (ui.showIllustrations) {
                Spacer(Modifier.width(12.dp))
                SubjectIllustration(subjectId, Modifier.size(96.dp))
            } else {
                Spacer(Modifier.width(12.dp))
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
            ThinProgress(fraction = stepDone.toFloat() / stepTotal.toFloat(), height = 5.dp)
        }
        Spacer(Modifier.height(18.dp))
        PrimaryAction(
            text = if (started) "ادامهٔ مطالعه" else "شروع مطالعه",
            icon = Icons.AutoMirrored.Filled.ArrowForward,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("today_start_lesson_btn")
        ) { nav.openLesson(next.id) }
    }
}

/** ── هدف مطالعهٔ امروز (دقیقه‌های تمرکز در برابر هدف تنظیم‌شده) ── */
@Composable
private fun DailyGoalCard(minutes: Int, goal: Int, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val safeGoal = goal.coerceAtLeast(1)
    val fraction = (minutes.toFloat() / safeGoal).coerceIn(0f, 1f)
    val done = minutes >= safeGoal
    SectionLabel("هدف امروز")
    CalmCard(
        modifier = Modifier
            .padding(horizontal = ScreenPadding)
            .testTag("today_daily_goal_card"),
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProgressRing(fraction = fraction, size = 64.dp, stroke = 7.dp, label = "${faDigits((fraction * 100).toInt())}٪")
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = if (done) "هدف امروز کامل شد" else "${faDigits(minutes)} از ${faDigits(safeGoal)} دقیقه",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (done) "عالی بود؛ با یک مرور کوتاه تثبیتش کن." else "${faDigits(safeGoal - minutes)} دقیقهٔ دیگر مطالعهٔ متمرکز تا هدف",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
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
    SectionLabel("هفتهٔ من")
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
                    val studiedBrush = remember { Brush.linearGradient(listOf(Color(0xFFFF9100), Color(0xFFFF4F8B))) }
                    Canvas(Modifier.size(32.dp)) {
                        if (studied) {
                            drawCircle(studiedBrush)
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

/** ── دسترسی سریع: «برنامه و نقشهٔ راه» + «مرور امروز» ── */
@Composable
private fun QuickPair(path: PathState, reviewCount: Int, nav: CalmNavigator) {
    val colors = MaterialTheme.colorScheme
    Spacer(Modifier.height(14.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(horizontal = ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CalmCard(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .testTag("today_open_smart_planner_btn"),
            onClick = { nav.push(Route.Tool(ToolId.PLANNER)) }
        ) {
            SvgIconBox(
                icon = Icons.AutoMirrored.Filled.EventNote, size = 44.dp, iconSize = 22.dp,
                colors = com.example.ui.calm.art.Vivid.gradients[0], motion = com.example.ui.calm.art.IconMotion.BOUNCE
            )
            Spacer(Modifier.height(14.dp))
            Text("برنامه و نقشهٔ راه", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(3.dp))
            Text("${faDigits(path.doneLessons)} از ${faDigits(path.totalLessons)} درس", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 1)
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.height(12.dp))
            ThinProgress(path.fraction, height = 5.dp)
        }
        CalmCard(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .testTag("today_review_row"),
            onClick = { nav.push(Route.Review) }
        ) {
            SvgIconBox(
                icon = Icons.Filled.Autorenew, size = 44.dp, iconSize = 22.dp,
                colors = com.example.ui.calm.art.Vivid.gradients[1], motion = com.example.ui.calm.art.IconMotion.ROTATE
            )
            Spacer(Modifier.height(14.dp))
            Text("مرور امروز", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.onSurface, maxLines = 1)
            Spacer(Modifier.height(3.dp))
            Text(
                if (reviewCount == 0) "مرور هوشمند به‌روز است" else "${faDigits(reviewCount)} مورد آمادهٔ مرور",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 2
            )
        }
    }
}

/** ── سه درس بعدی مسیر + دسترسی مستقیم به کل مسیر ۱ تا ۱۰۰ ── */
@Composable
private fun UpcomingSection(upcomingLessons: List<ZeroLesson>, nav: CalmNavigator) {
    val colors = MaterialTheme.colorScheme
    Spacer(Modifier.height(10.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "در ادامهٔ مسیر",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .clickable(role = Role.Button) { nav.push(Route.Tool(ToolId.PATH_100)) }
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .testTag("today_open_path_100_btn")
        ) {
            Text("مسیر ۱ تا ۱۰۰", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = colors.primary)
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
        }
    }
    Spacer(Modifier.height(4.dp))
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
                SubjectSvgBadge(subjectId = subId, size = 42.dp, iconSize = 21.dp)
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
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = colors.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(18.dp))
            }
            if (idx < upcomingLessons.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 68.dp, end = 14.dp),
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

