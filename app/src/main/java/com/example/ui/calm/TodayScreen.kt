package com.example.ui.calm

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel

/**
 * صفحهٔ آرام «امروز»:
 * بدون شلوغی و لیست‌های تکراری؛ فقط یک کار اصلی (درس بعدی)، موقعیت فعلی در ۵ مرحله،
 * مرور امروز و دو میان‌بر تمیز به فهرست کتاب‌ها و برنامه‌ریز.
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

    val activePhaseIndex = remember(path.nextStep) {
        val nextStep = path.nextStep
        when {
            nextStep == null -> 4
            nextStep.stageLabel != "متوسطه دوم و کنکور" -> 0
            nextStep.step.stepNumber <= 15 -> 0
            nextStep.step.stepNumber <= 35 -> 1
            nextStep.step.stepNumber <= 55 -> 2
            nextStep.step.stepNumber <= 75 -> 3
            else -> 4
        }
    }
    val phaseLabels = remember {
        listOf("پایه", "دهم", "یازدهم", "دوازدهم", "آزمون")
    }
    val currentPhaseCaption = "مرحلهٔ ${faDigits(activePhaseIndex + 1)} از ۵ · ${phaseLabels[activePhaseIndex]}"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("calm_today_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // ── ۱. سربرگ خلوت و واضح ──
        item(key = "today_header") {
            ScreenTitle(
                title = "امروز",
                subtitle = currentPhaseCaption,
                trailing = {
                    ProgressRing(
                        fraction = path.fraction,
                        size = 50.dp,
                        stroke = 5.dp,
                        label = faDigits((path.fraction * 100).toInt()) + "٪"
                    )
                }
            )
            Spacer(Modifier.height(12.dp))
        }

        // ── ۲. تنها کار مهم الان: کارت درس بعدی ──
        item(key = "today_next_lesson") {
            val next = path.nextLesson
            if (uiState.allLessons.isEmpty()) {
                CalmCard(modifier = Modifier.padding(horizontal = ScreenPadding)) {
                    Text("در حال آماده کردن درس‌ها…", style = MaterialTheme.typography.titleMedium)
                }
            } else if (next == null) {
                CalmCard(
                    modifier = Modifier.padding(horizontal = ScreenPadding),
                    tonal = true,
                    contentPadding = PaddingValues(22.dp)
                ) {
                    Text(
                        "همهٔ درس‌های این مسیر تمام شد",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "وقت مرور و آزمون‌زدن است.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Spacer(Modifier.height(18.dp))
                    PrimaryAction("شروع تمرین") { nav.push(Route.PickSubject(forQuiz = true)) }
                }
            } else {
                val subjectId = next.normalizedSubjectId()
                val subject = SubjectCatalog.getSubjectById(subjectId)
                val started = path.doneLessons > 0
                val stepLine = path.nextStep?.step?.title ?: subject.shortTitle

                CalmCard(
                    modifier = Modifier
                        .padding(horizontal = ScreenPadding)
                        .testTag("today_next_lesson_card"),
                    tonal = true,
                    onClick = { nav.openLesson(next.id) },
                    contentPadding = PaddingValues(22.dp)
                ) {
                    Text(
                        text = if (started) "الان این درس را بخوان" else "از همین‌جا شروع کن",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = next.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "$stepLine · ${faDigits(next.estimatedMinutes.coerceAtLeast(5))} دقیقه",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(20.dp))
                    PrimaryAction(
                        text = if (started) "ادامه مطالعه" else "شروع مطالعه",
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("today_start_lesson_btn")
                    ) { nav.openLesson(next.id) }
                }
            }
        }

        // ── ۳. نوار ساده و خلوت ترتیب ۵ مرحله‌ای مطالعه ──
        item(key = "today_phase_stepper") {
            Spacer(Modifier.height(16.dp))
            CompactPhaseStepperCard(
                phases = phaseLabels,
                activePhaseIndex = activePhaseIndex,
                doneLessons = path.doneLessons,
                totalLessons = path.totalLessons,
                onOpenPath100 = { nav.push(Route.Tool(ToolId.PATH_100)) }
            )
        }

        // ── ۴. مرور امروز (یک ردیف آرام) ──
        item(key = "today_review_row") {
            Spacer(Modifier.height(16.dp))
            if (reviewQueue.isEmpty()) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ScreenPadding)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "مرور امروز",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "امروز مروری نمانده؛ بعد از هر درس خودکار اینجا می‌آید.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else {
                CalmRow(
                    title = "مرور امروز",
                    subtitle = "${faDigits(reviewQueue.size)} مورد آمادهٔ یادآوری",
                    icon = CalmSvgIcons.StreakFlame,
                    trailingText = "شروع",
                    onClick = { nav.push(Route.Review) }
                )
            }
        }

        // ── ۵. دو میان‌بر خلوت و مرتب (به جای لیست طولانی دروس) ──
        item(key = "today_shortcuts") {
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuietShortcutCard(
                    title = "کتاب‌ها و دروس",
                    subtitle = "انتخاب دلخواه",
                    icon = Icons.AutoMirrored.Outlined.MenuBook,
                    onClick = { nav.selectTab(CalmTab.SUBJECTS) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("today_open_all_subjects_btn")
                )
                QuietShortcutCard(
                    title = "برنامهٔ روزانه",
                    subtitle = "تقویم و تمرکز",
                    icon = Icons.Outlined.CalendarMonth,
                    onClick = { nav.push(Route.Tool(ToolId.PLANNER)) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("today_open_planner_btn")
                )
            }
        }
    }
}

@Composable
private fun CompactPhaseStepperCard(
    phases: List<String>,
    activePhaseIndex: Int,
    doneLessons: Int,
    totalLessons: Int,
    onOpenPath100: () -> Unit
) {
    CalmCard(
        modifier = Modifier
            .padding(horizontal = ScreenPadding)
            .testTag("today_study_order_guide_card"),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Route,
                    contentDescription = "ترتیب ۵ مرحله‌ای مطالعه",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "ترتیب مسیر",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            TextButton(
                onClick = onOpenPath100,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("today_open_path_100_btn")
            ) {
                Text(
                    text = "مسیر ۱ تا ۱۰۰",
                    style = MaterialTheme.typography.labelLarge
                )
                Icon(
                    imageVector = Icons.Outlined.ChevronLeft,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            phases.forEachIndexed { idx, label ->
                val isCurrent = idx == activePhaseIndex
                val isPast = idx < activePhaseIndex
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isCurrent -> MaterialTheme.colorScheme.primary
                                    isPast -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isPast) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(14.dp)
                            )
                        } else {
                            Text(
                                text = faDigits(idx + 1),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isCurrent) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                        color = if (isCurrent) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = "${faDigits(doneLessons)} از ${faDigits(totalLessons)} درس مسیر کامل شده",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun QuietShortcutCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.heightIn(min = 76.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBubble(icon = icon, size = 36.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
