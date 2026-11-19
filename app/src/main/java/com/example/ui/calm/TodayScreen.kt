package com.example.ui.calm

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel

/**
 * صفحهٔ کاملاً مینیمال «امروز»:
 * یک کارت اصلی برای درس بعدی، نوار سادهٔ ۵ مرحله بدون کادر اضافه،
 * و سه ردیف تخت با خط جداکنندهٔ ظریف.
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
    val phaseLabels = remember { listOf("پایه", "دهم", "یازدهم", "دوازدهم", "آزمون") }
    val percentText = "${faDigits((path.fraction * 100).toInt())}٪"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("calm_today_screen"),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        // ── سربرگ مینیمال ──
        item(key = "today_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = ScreenPadding, end = ScreenPadding, top = 28.dp, bottom = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "امروز",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = percentText,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ── تنها کارت صفحه: درس بعدی ──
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
                        text = "مسیر تمام شد",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.height(16.dp))
                    PrimaryAction("تمرین", modifier = Modifier.fillMaxWidth()) {
                        nav.push(Route.PickSubject(forQuiz = true))
                    }
                }
            } else {
                val subjectId = next.normalizedSubjectId()
                val subject = SubjectCatalog.getSubjectById(subjectId)
                val started = path.doneLessons > 0
                val stepTitle = path.nextStep?.step?.title ?: subject.shortTitle

                CalmCard(
                    modifier = Modifier
                        .padding(horizontal = ScreenPadding)
                        .testTag("today_next_lesson_card"),
                    tonal = true,
                    onClick = { nav.openLesson(next.id) },
                    contentPadding = PaddingValues(24.dp)
                ) {
                    Text(
                        text = "$stepTitle · ${faDigits(next.estimatedMinutes.coerceAtLeast(5))} دقیقه",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = next.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(22.dp))
                    PrimaryAction(
                        text = if (started) "ادامه" else "شروع",
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("today_start_lesson_btn")
                    ) { nav.openLesson(next.id) }
                }
            }
        }

        // ── نوار تایپوگرافی ۵ مرحله (بدون کادر و شلوغی) ──
        item(key = "today_phase_line") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding, vertical = 22.dp)
                    .testTag("today_study_order_guide_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    phaseLabels.forEachIndexed { idx, label ->
                        val isCurrent = idx == activePhaseIndex
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { nav.push(Route.Tool(ToolId.PATH_100)) }
                                .padding(horizontal = 6.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                color = if (isCurrent) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                        alpha = if (idx < activePhaseIndex) 0.85f else 0.55f
                                    )
                                },
                                maxLines = 1,
                                softWrap = false
                            )
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(16.dp)
                                    .height(2.dp)
                                    .background(
                                        if (isCurrent) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surface.copy(alpha = 0f),
                                        RoundedCornerShape(1.dp)
                                    )
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                ThinProgress(path.fraction, height = 3.dp)
            }
        }

        // ── ردیف‌های تخت و مینیمال ──
        item(key = "today_minimal_links") {
            MinimalDivider()
            MinimalListRow(
                title = "مرور امروز",
                trailingText = if (reviewQueue.isEmpty()) "خالی" else "${faDigits(reviewQueue.size)} مورد",
                onClick = { nav.push(Route.Review) },
                modifier = Modifier.testTag("today_review_row")
            )
            MinimalDivider()
            MinimalListRow(
                title = "مسیر ۱ تا ۱۰۰",
                trailingText = "${faDigits(path.doneLessons)} از ${faDigits(path.totalLessons)}",
                onClick = { nav.push(Route.Tool(ToolId.PATH_100)) },
                modifier = Modifier.testTag("today_open_path_100_btn")
            )
            MinimalDivider()
            MinimalListRow(
                title = "کتاب‌ها و دروس",
                onClick = { nav.selectTab(CalmTab.SUBJECTS) },
                modifier = Modifier.testTag("today_open_all_subjects_btn")
            )
            MinimalDivider()
            MinimalListRow(
                title = "برنامهٔ روزانه",
                onClick = { nav.push(Route.Tool(ToolId.PLANNER)) },
                modifier = Modifier.testTag("today_open_planner_btn")
            )
        }
    }
}
