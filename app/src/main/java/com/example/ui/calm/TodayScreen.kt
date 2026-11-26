package com.example.ui.calm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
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
import com.example.util.StreakCalculator

/**
 * داشبورد مدرن و یکپارچهٔ «امروز»:
 * ۱) سربرگ با حلقهٔ پیشرفت واقعی و نشان پیوستگی مطالعه
 * ۲) کارت قهرمان گرادیانی برای دقیقاً درسِ همین الان
 * ۳) دو کارت فشردهٔ دسترسی سریع (مسیر ۱ تا ۱۰۰ و مرور امروز)
 * ۴) صف ۳ درس بعدی با نشان رنگی و آیکون اختصاصی هر درس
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
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        // ── سربرگ مدرن با حلقهٔ پیشرفت و پیوستگی ──
        item(key = "today_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = ScreenPadding, end = ScreenPadding, top = 22.dp, bottom = 16.dp),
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
                    Spacer(Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "مسیر قبولی فرهنگیان ۱۴۰۶",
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
                ProgressRing(
                    fraction = path.fraction,
                    size = 54.dp,
                    stroke = 5.5.dp,
                    label = percentText,
                    barColor = colors.primary
                )
            }
        }

        // ── کارت قهرمان: درسِ همین الان با گرادیان غنی و بافت هندسی نرم ──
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
                val subjectId = next.normalizedSubjectId()
                val subject = SubjectCatalog.getSubjectById(subjectId)
                val started = path.doneLessons > 0
                val stepNum = path.nextStep?.step?.stepNumber
                val heroStart = remember(subject.color, colors.primary, isDark) {
                    val blended = lerp(colors.primary, subject.color, 0.35f)
                    if (isDark) lerp(blended, Color(0xFF0A2A2D), 0.35f) else lerp(blended, Color(0xFF0B3B49), 0.25f)
                }
                val heroEnd = remember(heroStart) {
                    lerp(heroStart, Color(0xFF0F172A), 0.38f)
                }

                Surface(
                    onClick = { nav.openLesson(next.id) },
                    shape = RoundedCornerShape(26.dp),
                    color = Color.Transparent,
                    shadowElevation = if (isDark) 0.dp else 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ScreenPadding)
                        .testTag("today_next_lesson_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(heroStart, heroEnd)))
                            .drawBehind {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.08f),
                                    radius = size.maxDimension * 0.42f,
                                    center = Offset(size.width * 0.08f, size.height * 0.12f)
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.05f),
                                    radius = size.maxDimension * 0.32f,
                                    center = Offset(size.width * 0.92f, size.height * 0.95f)
                                )
                            }
                            .padding(20.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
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
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White.copy(alpha = 0.16f),
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = CalmSvgIcons.forSubject(subjectId),
                                                contentDescription = subject.shortTitle,
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color.White.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = buildString {
                                                if (stepNum != null) {
                                                    append("قدم ${faDigits(stepNum)} • ")
                                                }
                                                append(subject.shortTitle)
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.Black.copy(alpha = 0.22f)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Schedule,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.9f),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "${faDigits(next.estimatedMinutes.coerceAtLeast(5))} دقیقه",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = next.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (next.chapterTitle.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = next.chapterTitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.82f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(Modifier.height(20.dp))
                            Button(
                                onClick = { nav.openLesson(next.id) },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = heroEnd
                                ),
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("today_start_lesson_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (started) "ادامهٔ مطالعه" else "شروع مطالعه",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // ── کارت دسترسی مستقیم به برنامه‌ریز مو به مو و نقشه راه ۵ فازی ۱۴۰۶ ──
        item(key = "today_smart_planner_shortcut") {
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val plannerAccent = Color(0xFF0D9488)
                val roadmapAccent = Color(0xFF2563EB)

                CalmCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("today_open_smart_planner_btn"),
                    onClick = { nav.selectTab(CalmTab.PLAN) },
                    accentBorder = plannerAccent,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SvgIconBox(icon = Icons.Filled.EventNote, tint = plannerAccent, size = 38.dp, iconSize = 20.dp)
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "برنامهٔ مو به مو",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "ساعت‌به‌ساعت و هوشمند",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                CalmCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("today_open_roadmap_btn"),
                    onClick = { nav.push(Route.Tool(ToolId.PLANNER, "roadmap")) },
                    accentBorder = roadmapAccent,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SvgIconBox(icon = Icons.Filled.Explore, tint = roadmapAccent, size = 38.dp, iconSize = 20.dp)
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "نقشهٔ راه ۱۴۰۶",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "۵ فاز تا قبولی قطعی",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // ── دو کارت دسترسی سریع کنار هم (بنتو مینیمال، بدون تکرار) ──
        item(key = "today_bento_shortcuts") {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val pathAccent = Color(0xFF4F46E5)
                val reviewAccent = if (reviewQueue.isEmpty()) CalmSuccess else Color(0xFFD97706)

                CalmCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("today_open_path_100_btn"),
                    onClick = { nav.push(Route.Tool(ToolId.PATH_100)) },
                    accentBorder = pathAccent,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SvgIconBox(icon = Icons.Filled.Route, tint = pathAccent, size = 38.dp, iconSize = 20.dp)
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "مسیر ۱ تا ۱۰۰",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${faDigits(path.doneLessons)} از ${faDigits(path.totalLessons)} درس",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(10.dp))
                    ThinProgress(path.fraction, height = 5.dp, barColor = pathAccent)
                }

                CalmCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("today_review_row"),
                    onClick = { nav.push(Route.Review) },
                    accentBorder = reviewAccent,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SvgIconBox(icon = Icons.Filled.Autorenew, tint = reviewAccent, size = 38.dp, iconSize = 20.dp)
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "مرور امروز",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    StatusPill(
                        text = if (reviewQueue.isEmpty()) "همه مرور شد ✓" else "${faDigits(reviewQueue.size)} مورد آماده",
                        color = reviewAccent
                    )
                }
            }
        }

        // ── صف ۳ درس بعدی با کارت‌های تمیز و نشان رنگی هر درس ──
        if (upcomingLessons.isNotEmpty()) {
            item(key = "today_upcoming_header") {
                SectionLabel("در ادامهٔ مسیر")
            }
            itemsIndexed(upcomingLessons, key = { _, lesson -> "upcoming_${lesson.id}" }) { idx, lesson ->
                val subId = remember(lesson.id) { lesson.normalizedSubjectId() }
                val subjectTitle = remember(subId) { SubjectCatalog.getSubjectById(subId).shortTitle }
                CalmCard(
                    modifier = Modifier
                        .padding(horizontal = ScreenPadding, vertical = 5.dp)
                        .testTag("today_upcoming_lesson_${idx + 2}"),
                    onClick = { nav.openLesson(lesson.id) },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SubjectSvgBadge(subjectId = subId, size = 42.dp, iconSize = 21.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lesson.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "$subjectTitle • ${faDigits(lesson.estimatedMinutes.coerceAtLeast(5))} دقیقه",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = colors.surfaceVariant,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = faDigits(idx + 2),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
