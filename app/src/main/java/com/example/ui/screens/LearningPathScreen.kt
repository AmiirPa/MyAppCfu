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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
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

    // قدم فعلی از اول باز است تا کاربر درس‌هایش را ببیند؛ با عوض شدن
    // مسیر، قدم فعلی مسیر تازه باز می‌شود.
    var expandedStep by remember(selectedSection) {
        mutableStateOf<Int?>(currentStep.stepNumber)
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
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("learning_path_root")
    ) {
        // انتخاب‌گر خلوت سه‌تایی مقطع
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    Triple(LearningPathSection.ELEMENTARY, "دبستان", "learning_path_section_elementary"),
                    Triple(LearningPathSection.MIDDLE, "متوسطه اول", "learning_path_section_middle"),
                    Triple(LearningPathSection.HIGH, "متوسطه دوم", "learning_path_section_high")
                ).forEach { (section, label, tag) ->
                    val isSelected = selectedSection == section
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                selectedSection = section
                                LearningPathPreference.saveSectionName(context, section.name)
                            }
                            .testTag(tag),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // فیلتر ۵ فازی خلوت برای مسیر کنکور
        if (selectedSection == LearningPathSection.HIGH) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HighSchoolPhase.entries.forEach { phase ->
                    val isSelected = selectedPhase == phase
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedPhase = phase },
                        label = {
                            Text(
                                text = phase.shortLabel,
                                fontSize = 12.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("learning_path_phase_chip_${phase.id}")
                    )
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // کارت آرام «درس بعدی» داخل لیست تا هنگام اسکرول صفحه خلوت و باز بماند
            item(key = "learning_path_hero") {
                if (nextLesson != null) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenLesson(nextLesson.id) }
                            .testTag("learning_path_next_lesson_btn"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "قدم ${BidiFormatter.toPersianDigits(currentStep.stepNumber.toString())} · درس بعدی",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${BidiFormatter.toPersianDigits(completedSteps.toString())} از ${BidiFormatter.toPersianDigits(steps.size.toString())}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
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
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "$pathTitle · ${BidiFormatter.toPersianDigits(completedSteps.toString())} از ${BidiFormatter.toPersianDigits(steps.size.toString())} کامل شد",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            LinearProgressIndicator(
                                progress = { completedSteps.toFloat() / steps.size },
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (allReadyDone) {
                                Text(
                                    text = if (selectedSection == LearningPathSection.HIGH) {
                                        "همهٔ قدم‌های آماده کامل شد."
                                    } else {
                                        "همهٔ قدم‌های این مسیر کامل شد."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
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
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp, bottom = 2.dp, start = 4.dp, end = 4.dp)
                    )
                }
                val isCurrent = step.stepNumber == currentStep.stepNumber
                val isDone = step.status == LearningPathStatus.READY &&
                    step.lessonIds.isNotEmpty() &&
                    step.lessonIds.all { progress[it]?.isCompleted == true }
                val isGap = step.status == LearningPathStatus.GAP
                val isExpanded = expandedStep == step.stepNumber
                val resolvedLessons = step.lessonIds.mapNotNull { lessonById[it] }
                val missingCount = step.lessonIds.size - resolvedLessons.size

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            expandedStep = if (isExpanded) null else step.stepNumber
                        }
                        .testTag(stepTagPrefix + step.stepNumber),
                    shape = RoundedCornerShape(16.dp),
                    color = if (isCurrent) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        1.dp,
                        if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isDone) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "کامل شد",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(34.dp)
                                    )
                                } else {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Box(
                                            modifier = Modifier.size(34.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = BidiFormatter.toPersianDigits(step.stepNumber.toString()),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isGap) {
                                        "به‌زودی"
                                    } else {
                                        BidiFormatter.toPersianDigits(step.lessonIds.size.toString()) + " درس · " + when {
                                            isDone -> "کامل شد"
                                            isCurrent -> "قدم فعلی"
                                            else -> "خوانده نشده"
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Icon(
                                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (isExpanded) "بستن" else "باز کردن",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        if (isExpanded) {
                            if (step.subtitle.isNotBlank()) {
                                Text(
                                    text = step.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isGap) {
                                Text(
                                    text = step.gapNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                resolvedLessons.forEach { lesson ->
                                    val done = progress[lesson.id]?.isCompleted == true
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .clickable { onOpenLesson(lesson.id) }
                                            .testTag("learning_path_lesson_${lesson.id}"),
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                                contentDescription = null,
                                                tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = lesson.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "${BidiFormatter.toPersianDigits(lesson.estimatedMinutes.toString())} د",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                if (step.opensExamArchive) {
                                    Button(
                                        onClick = onOpenExamArchive,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("learning_path_exam_archive_btn_${step.stepNumber}"),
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
                                if (uiState.allLessons.isEmpty()) {
                                    Text(
                                        text = "در حال بارگذاری درس‌ها…",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else if (missingCount > 0) {
                                    Text(
                                        text = "${BidiFormatter.toPersianDigits(missingCount.toString())} درس در دست تکمیل است.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
