package com.example.ui.calm

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.util.StreakCalculator

/**
 * صفحهٔ اصلی خلوت و بدون تکرار «امروز»:
 * ۱) سربرگ مینیمال با نشان پیوستگی و حلقهٔ پیشرفت تعاملی (لمس حلقه ← مسیر کامل ۱ تا ۱۰۰)
 * ۲) کارت متمرکز و آرام درسِ پیشنهادی همین الان
 * ۳) ردیف دوکارتهٔ هم‌تراز: «برنامه و نقشهٔ راه» + «مرور امروز»
 * ۴) یک کارت یکپارچه برای ۳ درس بعدی در مسیر (با لینک مستقیم «مسیر ۱ تا ۱۰۰»)
 */
@Composable
fun TodayScreen(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val prefs = LocalCalmPrefs.current
    val reviewQueue by viewModel.adaptiveReviewQueue.collectAsStateWithLifecycle()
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

    val percentInt = (path.fraction * 100).toInt()
    val percentText = "${faDigits(percentInt)}٪"
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.red < 0.5f

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("calm_today_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // ── ۱) سربرگ خلوت با پیوستگی و حلقهٔ پیشرفت تعاملی ──
        item(key = "today_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = ScreenPadding, end = ScreenPadding, top = 22.dp, bottom = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "امروز",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.onBackground
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "مسیر فرهنگیان ۱۴۰۶",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (streak > 0) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xFFD97706).copy(alpha = 0.14f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = Color(0xFFD97706),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(3.dp))
                                    Text(
                                        text = "${faDigits(streak)} روز",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFD97706)
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Surface(
                    onClick = { nav.push(Route.Tool(ToolId.PATH_100)) },
                    shape = CircleShape,
                    color = colors.surface,
                    shadowElevation = if (isDark) 0.dp else 2.dp,
                    border = BorderStroke(
                        1.dp,
                        colors.outlineVariant.copy(alpha = if (isDark) 0.9f else 0.75f)
                    ),
                    modifier = Modifier
                        .size(56.dp)
                        .semantics { contentDescription = "پیشرفت کلی $percentText، مشاهده مسیر ۱ تا ۱۰۰" }
                        .testTag("today_header_progress_ring")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        ProgressRing(
                            fraction = path.fraction,
                            size = 44.dp,
                            stroke = 4.dp,
                            label = percentText,
                            barColor = colors.primary
                        )
                    }
                }
            }
        }

        // ── ۲) کارت متمرکز درسِ همین الان (طراحی آرام، شفاف و هماهنگ با تم) ──
        item(key = "today_next_lesson") {
            val next = path.nextLesson
            if (uiState.allLessons.isEmpty()) {
                QuietNote("در حال آماده کردن درس‌ها…")
            } else if (next == null) {
                CalmCard(
                    modifier = Modifier.padding(horizontal = ScreenPadding),
                    tonal = true,
                    contentPadding = PaddingValues(24.dp)
                ) {
                    Text(
                        text = "تبریک! کل مسیر تمام شد",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimaryContainer
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "حالا وقت تثبیت با آزمون‌های کوتاه و مرورهای هوشمند است.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Spacer(Modifier.height(18.dp))
                    PrimaryAction("شروع آزمون تمرینی", modifier = Modifier.fillMaxWidth()) {
                        nav.push(Route.PickSubject(forQuiz = true))
                    }
                }
            } else {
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
                    val gradeText = if (next.grade.label == "زیر صفر") {
                        "آموزش از پایه"
                    } else {
                        "پایه ${next.grade.label}"
                    }
                    buildString {
                        if (stepNum != null) {
                            append("قدم ${faDigits(stepNum)}")
                            append(" • ")
                        }
                        append(cleanChapter ?: gradeText)
                    }
                }
                val cardBorderBrush = remember(colors.primary, colors.outlineVariant, isDark) {
                    Brush.linearGradient(
                        listOf(
                            colors.primary.copy(alpha = if (isDark) 0.50f else 0.30f),
                            colors.outlineVariant.copy(alpha = if (isDark) 0.65f else 0.75f)
                        )
                    )
                }

                Surface(
                    onClick = { nav.openLesson(next.id) },
                    shape = RoundedCornerShape(24.dp),
                    color = colors.surface,
                    shadowElevation = if (isDark) 0.dp else 4.dp,
                    border = BorderStroke(1.2.dp, cardBorderBrush),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ScreenPadding)
                        .testTag("today_next_lesson_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .drawBehind {
                                drawRect(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            colors.primary.copy(alpha = if (isDark) 0.16f else 0.08f),
                                            Color.Transparent
                                        ),
                                        center = Offset(size.width * 0.88f, size.height * 0.02f),
                                        radius = size.maxDimension * 0.85f
                                    )
                                )
                                drawRect(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            colors.tertiary.copy(alpha = if (isDark) 0.06f else 0.03f),
                                            Color.Transparent
                                        ),
                                        center = Offset(size.width * 0.10f, size.height * 0.98f),
                                        radius = size.maxDimension * 0.65f
                                    )
                                )
                            }
                            .padding(20.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // ردیف بالایی: نشان وضعیت آرام + مدت‌زمان مطالعه
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(colors.primary)
                                    )
                                    Text(
                                        text = if (started) "ادامهٔ مسیر امروز" else "پیشنهاد مطالعهٔ امروز",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (isDark) {
                                        colors.surfaceContainerHigh
                                    } else {
                                        colors.surfaceVariant.copy(alpha = 0.75f)
                                    }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Schedule,
                                            contentDescription = null,
                                            tint = colors.onSurfaceVariant,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "${faDigits(next.estimatedMinutes.coerceAtLeast(5))} دقیقه",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.onSurfaceVariant,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            // هویت درس هماهنگ با لیست پایین
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                SubjectSvgBadge(
                                    subjectId = subjectId,
                                    size = 42.dp,
                                    iconSize = 21.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = subject.shortTitle,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.onSurface,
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
                                }
                            }

                            Spacer(Modifier.height(14.dp))

                            // عنوان اصلی درس با کنتراست بالا و خوانایی آرام
                            Text(
                                text = next.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.onSurface,
                                lineHeight = 30.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            if (stepNum != null && stepTotal > 0) {
                                Spacer(Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "پیشرفت قدم ${faDigits(stepNum)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${faDigits(stepDone)} از ${faDigits(stepTotal)} درس",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.primary
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                ThinProgress(
                                    fraction = stepDone.toFloat() / stepTotal.toFloat(),
                                    height = 4.dp,
                                    barColor = colors.primary
                                )
                            }

                            Spacer(Modifier.height(18.dp))

                            // دکمهٔ اصلی هماهنگ با رنگ برند (بدون سفیدی زننده در حالت تاریک)
                            Button(
                                onClick = { nav.openLesson(next.id) },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primary,
                                    contentColor = colors.onPrimary
                                ),
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = 0.dp,
                                    pressedElevation = 0.dp
                                ),
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("today_start_lesson_btn")
                            ) {
                                Text(
                                    text = if (started) "ادامهٔ مطالعه" else "شروع مطالعه",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = null,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // ── ۳) یک ردیف خلوت و هم‌تراز: «برنامه و نقشهٔ راه» + «مرور امروز» ──
        item(key = "today_quick_pair") {
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(horizontal = ScreenPadding),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val planAccent = colors.primary
                val reviewAccent = if (reviewQueue.isEmpty()) CalmSuccess else Color(0xFFD97706)

                CalmCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("today_open_smart_planner_btn"),
                    onClick = { nav.selectTab(CalmTab.PLAN) },
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SvgIconBox(
                            icon = Icons.AutoMirrored.Filled.EventNote,
                            tint = planAccent,
                            size = 38.dp,
                            iconSize = 20.dp
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "برنامه و نقشهٔ راه",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "${faDigits(path.doneLessons)} از ${faDigits(path.totalLessons)} درس",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.weight(1f))
                    Spacer(Modifier.height(12.dp))
                    ThinProgress(path.fraction, height = 5.dp, barColor = planAccent)
                }

                CalmCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("today_review_row"),
                    onClick = { nav.push(Route.Review) },
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SvgIconBox(
                            icon = Icons.Filled.Autorenew,
                            tint = reviewAccent,
                            size = 38.dp,
                            iconSize = 20.dp
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "مرور امروز",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = if (reviewQueue.isEmpty()) "مرور هوشمند به‌روز است" else "یادآوری با لایتنر",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.weight(1f))
                    Spacer(Modifier.height(10.dp))
                    StatusPill(
                        text = if (reviewQueue.isEmpty()) "همه مرور شد ✓" else "${faDigits(reviewQueue.size)} مورد آماده",
                        color = reviewAccent
                    )
                }
            }
        }

        // ── ۴) صف یکپارچهٔ ۳ درس بعدی در یک کارت خلوت + دسترسی مستقیم به کل مسیر ──
        if (upcomingLessons.isNotEmpty()) {
            item(key = "today_upcoming_card") {
                Spacer(Modifier.height(22.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ScreenPadding),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "در ادامهٔ مسیر",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurfaceVariant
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
                        Text(
                            text = "مسیر ۱ تا ۱۰۰",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary
                        )
                        Spacer(Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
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
                            SubjectSvgBadge(subjectId = subId, size = 38.dp, iconSize = 19.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = lesson.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "$subjectTitle • ${faDigits(lesson.estimatedMinutes.coerceAtLeast(5))} دقیقه",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = colors.onSurfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (idx < upcomingLessons.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 64.dp, end = 14.dp),
                                thickness = 0.6.dp,
                                color = colors.outlineVariant.copy(alpha = 0.65f)
                            )
                        }
                    }
                }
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

