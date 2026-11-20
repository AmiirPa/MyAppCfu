package com.example.ui.calm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel

/**
 * صفحهٔ کاملاً ساده و بدون ابهام «امروز»:
 * ۱) دقیقاً یک درس برای الان
 * ۲) سه درس بعدیِ صف به ترتیب تا کاربر بداند بعدش چیست
 * ۳) فقط دو ردیف غیرتکراری (کل مسیر و مرور امروز)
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

        // ── تنها کارت صفحه: دقیقاً چه درسی را الان بخوانم ──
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
                val stepNum = path.nextStep?.step?.stepNumber
                val eyebrowLabel = buildString {
                    if (stepNum != null) {
                        append("قدم ${faDigits(stepNum)}")
                        append(" — ")
                    }
                    append(subject.shortTitle)
                    append(" — ")
                    append("${faDigits(next.estimatedMinutes.coerceAtLeast(5))} دقیقه")
                }

                CalmCard(
                    modifier = Modifier
                        .padding(horizontal = ScreenPadding)
                        .testTag("today_next_lesson_card"),
                    tonal = true,
                    onClick = { nav.openLesson(next.id) },
                    contentPadding = PaddingValues(24.dp)
                ) {
                    Text(
                        text = eyebrowLabel,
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

        // ── صف ۳ درس بعدی به ترتیب (بدون نیاز به جستجو در منوها) ──
        if (upcomingLessons.isNotEmpty()) {
            item(key = "today_upcoming_header") {
                Spacer(Modifier.height(10.dp))
                SectionLabel("بعد از این درس")
            }
            itemsIndexed(upcomingLessons, key = { _, lesson -> "upcoming_${lesson.id}" }) { idx, lesson ->
                val subjectTitle = remember(lesson.id) {
                    SubjectCatalog.getSubjectById(lesson.normalizedSubjectId()).shortTitle
                }
                MinimalListRow(
                    title = lesson.title,
                    subtitle = "$subjectTitle — ${faDigits(lesson.estimatedMinutes.coerceAtLeast(5))} دقیقه",
                    trailingText = faDigits(idx + 2),
                    onClick = { nav.openLesson(lesson.id) },
                    modifier = Modifier.testTag("today_upcoming_lesson_${idx + 2}")
                )
                MinimalDivider()
            }
        }

        // ── فقط دو مقصد غیرتکراری (تب «دروس» در نوار پایین و «برنامه‌ریز» در «من» هست) ──
        item(key = "today_minimal_links") {
            Spacer(Modifier.height(16.dp))
            MinimalDivider()
            MinimalListRow(
                title = "کل مسیر ۱ تا ۱۰۰",
                trailingText = "${faDigits(path.doneLessons)} از ${faDigits(path.totalLessons)}",
                onClick = { nav.push(Route.Tool(ToolId.PATH_100)) },
                modifier = Modifier.testTag("today_open_path_100_btn")
            )
            MinimalDivider()
            MinimalListRow(
                title = "مرور امروز",
                trailingText = if (reviewQueue.isEmpty()) "خالی" else "${faDigits(reviewQueue.size)} مورد",
                onClick = { nav.push(Route.Review) },
                modifier = Modifier.testTag("today_review_row")
            )
            MinimalDivider()
        }
    }
}
