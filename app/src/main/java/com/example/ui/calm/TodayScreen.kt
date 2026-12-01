package com.example.ui.calm

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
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
@Composable
fun TodayScreen(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val prefs = LocalCalmPrefs.current
    val controller = LocalAppThemeController.current
    val focusMinutes by viewModel.focusMinutesToday.collectAsStateWithLifecycle()
    val plan by viewModel.adaptiveDailyPlan.collectAsStateWithLifecycle()
    val all = uiState.allLessons
    val progress = uiState.lessonProgressMap

    val lessonById = remember(all) {
        if (all === FlashcardAndQuizBank.allLessons) FlashcardAndQuizBank.lessonsById else all.associateBy { it.id }
    }
    val path = remember(prefs.startStage, all, progress) { buildPathState(prefs.startStage, all, lessonById, progress) }
    val planLearn = remember(plan) {
        plan?.items.orEmpty().filter { it.kind == PlanItemKind.LEARN }.map { it.lessonId to it.reason }
    }
    val weakSubjects = remember(plan) { plan?.items.orEmpty().map { it.subjectId }.distinct() }
    val pick = remember(all, progress, prefs.fromZero, planLearn, weakSubjects, path.nextLesson) {
        pickTodayLesson(all, progress, prefs.fromZero, weakSubjects, planLearn, path.nextLesson)
    }
    val foundationHint = remember(all, progress, prefs.fromZero, pick) {
        if (prefs.fromZero || all.isEmpty()) null
        else runCatching {
            LessonPrerequisites.nextFoundation(LessonPrerequisites.build(all), progress, weakSubjects)
        }.getOrNull()?.takeIf { it.isKey && it.lesson.id != pick?.lesson?.id }
    }
    val streak = remember(uiState.completedStudyDays) { StreakCalculator.currentStreak(uiState.completedStudyDays) }
    val daysLeft = remember { daysUntilKonkoor1406() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("calm_today_screen"),
        contentPadding = PaddingValues(bottom = Space.xxxl)
    ) {
        item(key = "hdr", contentType = "hdr") {
            TodayHeader(daysLeft = daysLeft, fraction = path.fraction, onRing = { nav.push(Route.Tool(ToolId.PATH_100)) })
        }
        item(key = "level", contentType = "level") {
            StartLevelChip(level = prefs.startLevel, onChange = { prefs.updateStartLevel(it) })
        }
        item(key = "next", contentType = "next") {
            when {
                all.isEmpty() -> Column(Modifier.padding(horizontal = Space.screen, vertical = Space.m)) {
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
        foundationHint?.let { f ->
            item(key = "foundation", contentType = "foundation") {
                FoundationHintRow(
                    title = displayLessonTitle(f.lesson),
                    neededBy = f.neededBy.size,
                    onOpen = { nav.openLesson(f.lesson.id) },
                    onAll = { nav.push(Route.Foundations) }
                )
            }
        }
        item(key = "week", contentType = "week") {
            WeekCard(
                days = uiState.completedStudyDays,
                streak = streak,
                minutes = focusMinutes,
                goal = controller.dailyStudyGoalMinutes
            )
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
    Row(
        Modifier.fillMaxWidth().padding(start = Space.screen, end = Space.screen, top = Space.xl, bottom = Space.s),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(greetingFor(hour), style = MaterialTheme.typography.labelLarge, color = c.onSurfaceVariant)
            Text("امروز", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = c.onBackground)
            Spacer(Modifier.height(Space.s))
            // شمارش معکوس: یک خط آرام، نه بنر هشدار.
            Row(
                Modifier
                    .clip(RoundedCornerShape(Radius.s))
                    .background(c.secondaryContainer.copy(alpha = 0.7f))
                    .padding(horizontal = Space.m, vertical = Space.xs + 2.dp)
                    .semantics { contentDescription = "${faDigits(daysLeft)} روز تا کنکور ۱۴۰۶، تاریخ تخمینی" }
                    .testTag("today_countdown"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${faDigits(daysLeft)} روز تا کنکور ۱۴۰۶",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = c.onSecondaryContainer
                )
                if (KONKOOR_1406_IS_ESTIMATE) {
                    Spacer(Modifier.width(Space.s))
                    Text(
                        "تخمینی · $KONKOOR_1406_LABEL",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.onSecondaryContainer.copy(alpha = 0.75f)
                    )
                }
            }
        }
        Surface(
            onClick = onRing,
            shape = CircleShape,
            color = androidx.compose.ui.graphics.Color.Transparent,
            modifier = Modifier
                .size(60.dp)
                .semantics { contentDescription = "پیشرفت کلی $pct؛ مسیر ۱ تا ۱۰۰" }
                .testTag("today_header_progress_ring")
        ) {
            Box(contentAlignment = Alignment.Center) {
                ProgressRing(fraction = fraction, size = 56.dp, stroke = 5.dp, label = pct)
            }
        }
    }
}

/** سطح شروع (از صفر / بلدم) — یک تراشهٔ کوچک برای تغییر سریع؛ انتخاب اولیه در صفحهٔ خوش‌آمد اولین اجراست. */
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
        Surface(
            onClick = onOpen,
            shape = RoundedCornerShape(Radius.xl),
            color = c.primaryContainer.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth().testTag("today_next_lesson_card")
        ) {
            Column(Modifier.padding(Space.xl)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SubjectSvgBadge(subjectId = subjectId, size = 40.dp, iconSize = 20.dp)
                    Spacer(Modifier.width(Space.m))
                    Column(Modifier.weight(1f)) {
                        Text(meta.shortTitle, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(caption, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text(
                        kindLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = c.onPrimaryContainer,
                        modifier = Modifier
                            .clip(RoundedCornerShape(Radius.xs))
                            .background(c.surface.copy(alpha = 0.7f))
                            .padding(horizontal = Space.s, vertical = Space.xxs + 1.dp)
                    )
                }
                Spacer(Modifier.height(Space.l))
                Text(
                    displayLessonTitle(lesson),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(Space.s))
                Text(
                    pick.reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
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
                            ThinProgress(done.toFloat() / total, height = 4.dp, modifier = Modifier.widthIn(max = 160.dp))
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
private fun FoundationHintRow(title: String, neededBy: Int, onOpen: () -> Unit, onAll: () -> Unit) {
    val c = MaterialTheme.colorScheme
    SectionHeader("پایهٔ لازم", action = "همهٔ پایه‌ها", onAction = onAll)
    CalmCard(
        modifier = Modifier.padding(horizontal = Space.screen).testTag("today_foundation_card"),
        onClick = onOpen,
        contentPadding = PaddingValues(horizontal = Space.l, vertical = Space.m)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(Radius.s)).background(c.tertiaryContainer),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Outlined.Foundation, null, tint = c.onTertiaryContainer, modifier = Modifier.size(20.dp)) }
            Spacer(Modifier.width(Space.m))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    "${faDigits(neededBy)} درس یازدهم/دوازدهم به این درس دهم تکیه دارند",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = c.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
        }
    }
}

private val persianWeekInitials = listOf("ی", "د", "س", "چ", "پ", "ج", "ش") // یکشنبه … شنبه

@Composable
private fun WeekCard(days: Set<Long>, streak: Int, minutes: Int, goal: Int) {
    val c = MaterialTheme.colorScheme
    val today = remember { StreakCalculator.todayEpochDay() }
    val week = remember(today) { (6 downTo 0).map { today - it } }
    val goalFraction = if (goal <= 0) 0f else (minutes.toFloat() / goal).coerceIn(0f, 1f)
    SectionHeader("هفتهٔ من")
    CalmCard(modifier = Modifier.padding(horizontal = Space.screen).testTag("today_week_card")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProgressRing(fraction = goalFraction, size = 48.dp, stroke = 5.dp, label = null)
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
            }
        }
        Spacer(Modifier.height(Space.l))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            week.forEach { d ->
                val studied = d in days
                val isToday = d == today
                val idx = (((d + 4) % 7 + 7) % 7).toInt() // epochDay 0 = پنج‌شنبه
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        persianWeekInitials[idx],
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isToday) c.primary else c.onSurfaceVariant,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                    )
                    Spacer(Modifier.height(Space.xs))
                    val fill = c.primary
                    val track = c.outlineVariant
                    Canvas(Modifier.size(26.dp)) {
                        when {
                            studied -> drawCircle(fill)
                            isToday -> drawCircle(fill, style = Stroke(size.minDimension * 0.1f, cap = StrokeCap.Round))
                            else -> drawCircle(track, style = Stroke(size.minDimension * 0.08f))
                        }
                    }
                }
            }
        }
    }
}
