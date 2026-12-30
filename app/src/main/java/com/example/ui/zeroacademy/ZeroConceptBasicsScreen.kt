package com.example.ui.zeroacademy

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.zeroacademy.ConceptLesson
import com.example.data.zeroacademy.ConceptSubject
import com.example.data.zeroacademy.VisualBoardItem
import com.example.data.zeroacademy.ZeroConceptBasicsData
import com.example.data.zeroacademy.ZeroConceptBasicsSnapshot
import com.example.data.zeroacademy.zeroConceptBasicsStoreFor
import com.example.ui.calm.BackHeader
import com.example.ui.calm.CalmCard
import com.example.ui.calm.CalmSuccess
import com.example.ui.calm.GroupRow
import com.example.ui.calm.PrimaryAction
import com.example.ui.calm.ScreenPadding
import com.example.ui.calm.StatusPill
import com.example.ui.calm.ThinProgress
import com.example.ui.calm.ds.contrastOn
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.faDigits
import com.example.ui.calm.readableAccent
import com.example.ui.calm.reading.ArabicAwareText as Text

@Composable
fun ZeroConceptBasicsGroupRow(
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val store = remember(context) { zeroConceptBasicsStoreFor(context) }
    val snap by store.snapshot.collectAsStateWithLifecycle()
    val accent = MaterialTheme.colorScheme.tertiary
    GroupRow(
        title = "درسنامه‌های مفهومی و ساده (۳ درس)",
        subtitle = "آموزش تصویری ریاضی، عروض و قافیه و عربی برای شروع از صفر",
        icon = Icons.Outlined.Lightbulb,
        tint = accent,
        trailingText = "${faDigits(snap.totalDoneCount)}/${faDigits(snap.totalLessonsCount)}",
        onClick = onOpen,
        modifier = modifier.testTag("zero_concept_basics_row")
    )
}

@Composable
fun ZeroConceptBasicsScreen(
    initialSubject: ConceptSubject = ConceptSubject.MATH,
    onBack: () -> Unit,
    onOpenModule: (String) -> Unit
) {
    val context = LocalContext.current
    val store = remember(context) { zeroConceptBasicsStoreFor(context) }
    val snap by store.snapshot.collectAsStateWithLifecycle()

    var selectedSubjectId by rememberSaveable { mutableStateOf(initialSubject.id) }
    val selectedSubject = remember(selectedSubjectId) {
        ConceptSubject.entries.firstOrNull { it.id == selectedSubjectId } ?: ConceptSubject.MATH
    }
    var activeLessonId by rememberSaveable { mutableStateOf<String?>(null) }
    val activeLesson = remember(activeLessonId) {
        activeLessonId?.let { ZeroConceptBasicsData.lessonById(it) }
    }
    val practicePicks = remember { mutableStateMapOf<String, Int>() }

    if (activeLesson != null) {
        BackHandler { activeLessonId = null }
        ConceptLessonReader(
            lesson = activeLesson,
            snap = snap,
            practicePicks = practicePicks,
            onBack = { activeLessonId = null },
            onToggleComplete = { store.toggleCompleted(activeLesson.id) },
            onPickPractice = { idx, opt ->
                practicePicks["${activeLesson.id}:$idx"] = opt
                if (opt == activeLesson.practice[idx].correctIndex) {
                    store.recordPracticePassed(activeLesson.id, idx)
                }
            },
            onOpenNextModule = { onOpenModule(activeLesson.nextModuleId) }
        )
        return
    }

    val colors = MaterialTheme.colorScheme
    val accent = readableAccent(selectedSubject.track.accentColor)
    val lessons = remember(selectedSubject) { ZeroConceptBasicsData.lessonsFor(selectedSubject) }
    val subjectDone = snap.subjectDoneCount(selectedSubject)
    val subjectTotal = snap.subjectTotalCount(selectedSubject)
    val subjectFraction = if (subjectTotal == 0) 0f else subjectDone.toFloat() / subjectTotal.toFloat()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("zero_concept_basics_screen"),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        item(key = "hdr") {
            BackHeader(
                title = "آموزش مفهومی و ساده‌سازی‌شده",
                subtitle = "ریاضی، عروض و قافیه و عربی · فرض: هیچ پیش‌نیاز قبلی",
                onBack = onBack
            )
        }

        item(key = "subject_chips") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = ScreenPadding, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ConceptSubject.entries.forEach { subj ->
                    val selected = subj == selectedSubject
                    val sAccent = readableAccent(subj.track.accentColor)
                    FilterChip(
                        selected = selected,
                        onClick = { selectedSubjectId = subj.id },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("concept_subject_chip_${subj.id}"),
                        label = {
                            Text(
                                text = "${subj.shortTitle} (${faDigits(snap.subjectDoneCount(subj))}/${faDigits(snap.subjectTotalCount(subj))})",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = sAccent,
                            selectedLabelColor = contrastOn(sAccent)
                        )
                    )
                }
            }
        }

        item(key = "subject_banner") {
            CalmCard(
                tonal = true,
                accentBorder = accent.copy(alpha = 0.35f),
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(text = "شروع کاملاً ساده", color = accent)
                    Text(
                        text = "${faDigits(subjectDone)} از ${faDigits(subjectTotal)} کامل شده",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = selectedSubject.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = selectedSubject.zeroPromise,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                ThinProgress(
                    fraction = subjectFraction,
                    height = 5.dp,
                    barColor = accent,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        items(lessons, key = { it.id }) { lesson ->
            val done = snap.isCompleted(lesson.id)
            val passedCount = lesson.practice.indices.count { snap.isPracticePassed(lesson.id, it) }
            CalmCard(
                onClick = { activeLessonId = lesson.id },
                tonal = done,
                accentBorder = if (done) CalmSuccess.copy(alpha = 0.5f) else accent.copy(alpha = 0.25f),
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier
                    .padding(horizontal = ScreenPadding, vertical = 5.dp)
                    .testTag("concept_lesson_card_${lesson.id}")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (done) CalmSuccess.copy(alpha = 0.16f) else accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (done) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "تکمیل‌شده",
                                tint = CalmSuccess,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Text(
                                text = faDigits(lesson.order),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusPill(text = lesson.levelTag, color = accent)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Schedule,
                                    contentDescription = null,
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${faDigits(lesson.estimatedMinutes)} دق",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = lesson.bigIdea,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "تمرین درست: ${faDigits(passedCount)} از ${faDigits(lesson.practice.size)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (passedCount == lesson.practice.size) CalmSuccess else colors.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "باز کردن درسنامه",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ConceptLessonReader(
    lesson: ConceptLesson,
    snap: ZeroConceptBasicsSnapshot,
    practicePicks: Map<String, Int>,
    onBack: () -> Unit,
    onToggleComplete: () -> Unit,
    onPickPractice: (Int, Int) -> Unit,
    onOpenNextModule: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val accent = readableAccent(lesson.subject.track.accentColor)
    val isDone = snap.isCompleted(lesson.id)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("concept_lesson_reader_${lesson.id}"),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        item(key = "hdr") {
            com.example.ui.m28look.M28SubjectHeader(
                subjectId = lesson.subject.track.mappedSubjectId,
                title = lesson.title,
                subtitle = "${lesson.subject.title} · ${lesson.levelTag} · ${faDigits(lesson.estimatedMinutes)} دقیقه",
                onBack = onBack
            )
        }

        item(key = "big_idea") {
            CalmCard(
                tonal = true,
                accentBorder = accent.copy(alpha = 0.4f),
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
            ) {
                StatusPill(text = "ایدهٔ اصلی در یک نگاه", color = accent)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = lesson.bigIdea,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
            }
        }

        item(key = "story") {
            CalmCard(
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lightbulb,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "توضیح به زبان خیلی ساده",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = lesson.plainStory,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurface
                )
            }
        }

        item(key = "visual_board") {
            Column(
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "تختهٔ تصویری",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                lesson.visualBoard.forEach { item ->
                    VisualBoardCard(item = item, accent = accent)
                }
            }
        }

        item(key = "tiny_steps") {
            CalmCard(
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
            ) {
                Text(
                    text = "گام‌های کوچک و روشن",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    lesson.tinySteps.forEachIndexed { idx, stepText ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = faDigits(idx + 1),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accent
                                )
                            }
                            Text(
                                text = stepText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        item(key = "trap") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.errorContainer.copy(alpha = 0.6f),
                border = BorderStroke(hairline(), colors.error.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = "هشدار خطای رایج",
                        tint = colors.error,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "خطای رایج مبتدی‌ها",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.onErrorContainer
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = lesson.commonTrap,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onErrorContainer
                        )
                    }
                }
            }
        }

        item(key = "practice_hdr") {
            Text(
                text = "تمرین‌های بسیار ساده و فوری",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp)
            )
        }

        items(lesson.practice.indices.toList(), key = { "p_${lesson.id}_$it" }) { idx ->
            val check = lesson.practice[idx]
            val key = "${lesson.id}:$idx"
            Box(modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 4.dp)) {
                ZeroStarterDrillCard(
                    index = idx,
                    check = check,
                    selectedOption = practicePicks[key],
                    previouslyPassed = snap.isPracticePassed(lesson.id, idx),
                    accent = accent,
                    tagPrefix = "concept_practice_${lesson.id}_$idx",
                    onPick = { opt -> onPickPractice(idx, opt) }
                )
            }
        }

        item(key = "actions") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PrimaryAction(
                    text = if (isDone) "این درسنامه را خواندم ✓" else "تکمیل این درسنامهٔ مفهومی",
                    icon = Icons.Filled.CheckCircle,
                    onClick = onToggleComplete,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("concept_complete_button_${lesson.id}")
                )
                OutlinedButton(
                    onClick = onOpenNextModule,
                    shape = androidx.compose.foundation.shape.CircleShape,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("concept_open_module_${lesson.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "ادامه با مثال‌های بیشتر در آکادمی منفی صفر",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }
            }
        }
    }
}

@Composable
private fun VisualBoardCard(item: VisualBoardItem, accent: Color) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(hairline(), accent.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StatusPill(text = item.badge, color = accent)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = item.expression,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
            Text(
                text = item.note,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}
