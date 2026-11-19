package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import com.example.ui.calm.BackHeader
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.LearningPath1406
import com.example.data.curriculum.LearningPathElementary1406
import com.example.data.curriculum.LearningPathMiddle1406
import com.example.data.curriculum.LearningPathStatus
import com.example.data.curriculum.LearningPathStep
import com.example.data.curriculum.ZeroLesson
import com.example.data.firebase.CloudLessonProgress
import com.example.data.local.LearningPathPreference
import com.example.ui.KonkoorUiState
import com.example.ui.components.BidiFormatter
import com.example.ui.theme.resolveDynamicAccent

/**
 * قدم فعلی مسیر: اولین قدمی که همه درس‌هایش کامل نشده‌اند.
 * درسی که در [KonkoorUiState.lessonProgressMap] نیست، کامل‌نشده حساب می‌شود.
 * قدم‌های GAP درس ندارند، پس قدم فعلی نیستند و رد می‌شوند؛ اگر همه قدم‌های
 * آماده کامل شده باشند، آخرین قدم برگردانده می‌شود.
 */
fun currentLearningPathStep(
    uiState: KonkoorUiState,
    steps: List<LearningPathStep>
): LearningPathStep {
    val progress = uiState.lessonProgressMap
    return steps.firstOrNull { step ->
        step.status == LearningPathStatus.READY &&
            step.lessonIds.isNotEmpty() &&
            step.lessonIds.any { progress[it]?.isCompleted != true }
    } ?: steps.last()
}

/** نسخه تک‌آرگومانی: مسیر ۱ تا ۱۰۰ (کارت hero خانه همین را صدا می‌زند). */
fun currentLearningPathStep(uiState: KonkoorUiState): LearningPathStep {
    return currentLearningPathStep(uiState, LearningPath1406.steps)
}

/**
 * اولین درس حل‌نشده قدم که واقعا در فهرست درس‌ها هست؛ اگر نباشد null.
 * [lessonById] باید کش‌شده (remember روی allLessons) داده شود — ساختن
 * associateBy روی ۲٬۴۲۷ درس در هر فراخوانی گران است، پس نقشه اینجا
 * ساخته نمی‌شود.
 */
fun nextUnfinishedPathLessonId(
    step: LearningPathStep,
    progress: Map<String, CloudLessonProgress>,
    lessonById: Map<String, ZeroLesson>
): String? {
    return step.lessonIds.firstOrNull { id ->
        lessonById.containsKey(id) && progress[id]?.isCompleted != true
    }
}

/** چند قدم آماده کامل شده‌اند (قدم‌های GAP شمرده نمی‌شوند). */
fun countCompletedPathSteps(
    uiState: KonkoorUiState,
    steps: List<LearningPathStep>
): Int {
    val progress = uiState.lessonProgressMap
    return steps.count { step ->
        step.status == LearningPathStatus.READY &&
            step.lessonIds.isNotEmpty() &&
            step.lessonIds.all { progress[it]?.isCompleted == true }
    }
}

/** نسخه تک‌آرگومانی: مسیر ۱ تا ۱۰۰ (کارت hero خانه همین را صدا می‌زند). */
fun countCompletedPathSteps(uiState: KonkoorUiState): Int {
    return countCompletedPathSteps(uiState, LearningPath1406.steps)
}

/** سه بخش مسیر یادگیری: دبستان، متوسطه اول، متوسطه دوم و فرهنگیان. */
enum class LearningPathSection {
    ELEMENTARY,
    MIDDLE,
    HIGH
}

/**
 * جاده عمودی سه مسیر یادگیری (دبستان، متوسطه اول، متوسطه دوم و فرهنگیان):
 * هر قدم یک ردیف با شماره در دایره، تیتر، زیرتیتر،
 * تعداد درس‌ها و وضعیت. زدن روی قدم، درس‌هایش را باز می‌کند (درس‌هایی که
 * در فهرست درس‌ها نیستند، «هنوز ساخته نشده» نشان داده می‌شوند).
 * باز کردن درس دقیقا با همان الگوی AddedLessonsScreen است: شناسه درس به
 * onOpenLesson داده می‌شود و MainActivity تب درس‌ها را باز می‌کند.
 */
private enum class HighSchoolPhase(
    val id: String,
    val shortLabel: String,
    val headerTitle: String,
    val range: IntRange
) {
    ALL("all", "همه (۱–۱۰۰)", "کل مسیر ۱ تا ۱۰۰", 1..100),
    PHASE_1("p1", "فاز ۱: زیرِ صفر", "فاز ۱: پایه و زیرِ صفر (قدم ۱ تا ۱۵)", 1..15),
    PHASE_2("p2", "فاز ۲: دهم", "فاز ۲: کتاب‌های پایه دهم (قدم ۱۶ تا ۳۵)", 16..35),
    PHASE_3("p3", "فاز ۳: یازدهم", "فاز ۳: کتاب‌های پایه یازدهم (قدم ۳۶ تا ۵۵)", 36..55),
    PHASE_4("p4", "فاز ۴: دوازدهم", "فاز ۴: کتاب‌های پایه دوازدهم (قدم ۵۶ تا ۷۵)", 56..75),
    PHASE_5("p5", "فاز ۵: فرهنگیان و آزمون", "فاز ۵: فرهنگیان، جمع‌بندی و آزمون واقعی (قدم ۷۶ تا ۱۰۰)", 76..100)
}

private fun phaseForHighStep(stepNumber: Int): HighSchoolPhase = when (stepNumber) {
    in 1..15 -> HighSchoolPhase.PHASE_1
    in 16..35 -> HighSchoolPhase.PHASE_2
    in 36..55 -> HighSchoolPhase.PHASE_3
    in 56..75 -> HighSchoolPhase.PHASE_4
    else -> HighSchoolPhase.PHASE_5
}

@Composable
fun LearningPathScreen(
    uiState: KonkoorUiState,
    onOpenLesson: (String) -> Unit,
    onOpenExamArchive: () -> Unit = {}
) {
    // بخش ذخیره‌شدهٔ قبلی (پیش‌فرض: مسیر فعلی، متوسطه دوم و فرهنگیان).
    val context = LocalContext.current
    var selectedSection by remember {
        mutableStateOf(
            runCatching {
                LearningPathSection.valueOf(
                    LearningPathPreference.loadSectionName(context)
                )
            }.getOrDefault(LearningPathSection.HIGH)
        )
    }
    val steps = when (selectedSection) {
        LearningPathSection.ELEMENTARY -> LearningPathElementary1406.steps
        LearningPathSection.MIDDLE -> LearningPathMiddle1406.steps
        LearningPathSection.HIGH -> LearningPath1406.steps
    }
    val pathTitle = when (selectedSection) {
        LearningPathSection.ELEMENTARY -> "مسیر دبستان"
        LearningPathSection.MIDDLE -> "مسیر متوسطه اول"
        LearningPathSection.HIGH -> "مسیر یادگیری ۱ تا ۱۰۰"
    }
    // پیشوند یکتای testTag قدم‌ها برای هر مسیر.
    val stepTagPrefix = when (selectedSection) {
        LearningPathSection.ELEMENTARY -> "learning_path_step_elem_"
        LearningPathSection.MIDDLE -> "learning_path_step_mid_"
        LearningPathSection.HIGH -> "learning_path_step_"
    }
    val progress = uiState.lessonProgressMap
    val lessonById = remember(uiState.allLessons) {
        if (uiState.allLessons === FlashcardAndQuizBank.allLessons) FlashcardAndQuizBank.lessonsById
        else uiState.allLessons.associateBy { it.id }
    }
    val currentStep = remember(progress, selectedSection, steps) {
        currentLearningPathStep(uiState, steps)
    }
    val completedSteps = remember(progress, selectedSection, steps) {
        countCompletedPathSteps(uiState, steps)
    }
    val nextLessonId = remember(progress, lessonById, currentStep) {
        nextUnfinishedPathLessonId(currentStep, progress, lessonById)
    }
    val nextLesson = nextLessonId?.let { lessonById[it] }
    val allReadyDone = completedSteps == steps.count {
        it.status == LearningPathStatus.READY && it.lessonIds.isNotEmpty()
    }

    var selectedPhase by remember(selectedSection) {
        mutableStateOf(HighSchoolPhase.ALL)
    }
    val visibleSteps = remember(steps, selectedSection, selectedPhase) {
        if (selectedSection == LearningPathSection.HIGH && selectedPhase != HighSchoolPhase.ALL) {
            steps.filter { it.stepNumber in selectedPhase.range }
        } else {
            steps
        }
    }

    var selectedStepNumber by remember(selectedSection) {
        mutableStateOf<Int?>(null)
    }
    val selectedStep = remember(selectedStepNumber, steps) {
        selectedStepNumber?.let { num -> steps.firstOrNull { it.stepNumber == num } }
    }
    BackHandler(enabled = selectedStep != null) {
        selectedStepNumber = null
    }
    if (selectedStep != null) {
        val stepLessons = selectedStep.lessonIds.mapNotNull { lessonById[it] }
        val missingCount = selectedStep.lessonIds.size - stepLessons.size
        Column(modifier = Modifier.fillMaxSize()) {
            BackHeader(
                title = selectedStep.title,
                subtitle = "قدم ${BidiFormatter.toPersianDigits(selectedStep.stepNumber.toString())}",
                onBack = { selectedStepNumber = null }
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (selectedStep.status == LearningPathStatus.GAP) {
                    item {
                        Text(
                            text = selectedStep.gapNote,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    }
                } else {
                    items(stepLessons, key = { it.id }) { lesson ->
                        val done = progress[lesson.id]?.isCompleted == true
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .clickable { onOpenLesson(lesson.id) }
                                .padding(vertical = 14.dp)
                                .testTag("learning_path_lesson_${lesson.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = lesson.title,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${BidiFormatter.toPersianDigits(lesson.estimatedMinutes.toString())} د",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        androidx.compose.material3.HorizontalDivider(
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        )
                    }
                    if (selectedStep.opensExamArchive) {
                        item {
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = onOpenExamArchive,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("learning_path_exam_archive_btn_${selectedStep.stepNumber}"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Assignment,
                                    contentDescription = "ورود به بانک آزمون‌های واقعی",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "بانک آزمون‌های واقعی",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    if (missingCount > 0) {
                        item {
                            Text(
                                text = "${BidiFormatter.toPersianDigits(missingCount.toString())} درس در دست تکمیل است.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                    }
                }
            }
        }
        return
    }

    // وضعیت اسکرول به‌ازای هر مسیر و فاز جداست تا با عوض شدن فیلتر از بالا دیده شود.
    val listState = remember(selectedSection, selectedPhase) {
        val initialIdx = if (selectedSection == LearningPathSection.HIGH && selectedPhase != HighSchoolPhase.ALL) {
            0
        } else {
            (currentStep.stepNumber - 1).coerceAtLeast(0)
        }
        LazyListState(firstVisibleItemIndex = initialIdx)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("learning_path_root")
    ) {
        // انتخاب‌گر مینیمال سه‌تایی مقطع
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                Triple(LearningPathSection.ELEMENTARY, "دبستان", "learning_path_section_elementary"),
                Triple(LearningPathSection.MIDDLE, "متوسطه اول", "learning_path_section_middle"),
                Triple(LearningPathSection.HIGH, "متوسطه دوم", "learning_path_section_high")
            ).forEach { (section, label, tag) ->
                val isSelected = selectedSection == section
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent)
                        .clickable {
                            selectedSection = section
                            LearningPathPreference.saveSectionName(context, section.name)
                        }
                        .padding(horizontal = 4.dp, vertical = 10.dp)
                        .testTag(tag),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // فیلتر ۵ فازی مینیمال بدون حاشیه
        if (selectedSection == LearningPathSection.HIGH) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                HighSchoolPhase.entries.forEach { phase ->
                    val isSelected = selectedPhase == phase
                    Box(
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else Color.Transparent
                            )
                            .clickable { selectedPhase = phase }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("learning_path_phase_chip_${phase.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = phase.shortLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize()
        ) {
            // کارت آرام «درس بعدی» داخل لیست
            item(key = "learning_path_hero") {
                if (nextLesson != null) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenLesson(nextLesson.id) }
                            .testTag("learning_path_next_lesson_btn"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "قدم ${BidiFormatter.toPersianDigits(currentStep.stepNumber.toString())}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${BidiFormatter.toPersianDigits(completedSteps.toString())} از ${BidiFormatter.toPersianDigits(steps.size.toString())}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                )
                            }
                            Text(
                                text = nextLesson.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { completedSteps.toFloat() / steps.size },
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "$pathTitle · ${BidiFormatter.toPersianDigits(completedSteps.toString())} از ${BidiFormatter.toPersianDigits(steps.size.toString())}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        LinearProgressIndicator(
                            progress = { completedSteps.toFloat() / steps.size },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            items(visibleSteps, key = { it.stepNumber }) { step ->
                if (selectedSection == LearningPathSection.HIGH &&
                    selectedPhase == HighSchoolPhase.ALL &&
                    step.stepNumber in listOf(1, 16, 36, 56, 76)
                ) {
                    val phaseHeader = phaseForHighStep(step.stepNumber).headerTitle
                    Text(
                        text = phaseHeader,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 18.dp, bottom = 6.dp)
                    )
                }
                val isCurrent = step.stepNumber == currentStep.stepNumber
                val isDone = step.status == LearningPathStatus.READY &&
                    step.lessonIds.isNotEmpty() &&
                    step.lessonIds.all { progress[it]?.isCompleted == true }
                val isGap = step.status == LearningPathStatus.GAP
                val resolvedLessons = step.lessonIds.mapNotNull { lessonById[it] }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            else Color.Transparent
                        )
                        .clickable {
                            if (!isGap && resolvedLessons.size == 1 && !step.opensExamArchive) {
                                onOpenLesson(resolvedLessons.first().id)
                            } else {
                                selectedStepNumber = step.stepNumber
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 14.dp)
                        .testTag(stepTagPrefix + step.stepNumber),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isDone) "✓" else BidiFormatter.toPersianDigits(step.stepNumber.toString()),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isCurrent || isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(28.dp)
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = step.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isGap) {
                                "به‌زودی"
                            } else {
                                BidiFormatter.toPersianDigits(step.lessonIds.size.toString()) + " درس" + when {
                                    isDone -> " · کامل"
                                    isCurrent -> " · فعلی"
                                    else -> ""
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                androidx.compose.material3.HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                )
            }
        }
    }
}
