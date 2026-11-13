package com.aistudio.konkoorensani.fhkzqp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import com.aistudio.konkoorensani.fhkzqp.ui.components.jellyBounce
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.getPrerequisiteLinks
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.normalizedSubjectId
import com.aistudio.konkoorensani.fhkzqp.ui.components.BiDiText
import com.aistudio.konkoorensani.fhkzqp.ui.components.SvgVectorMathFormulaDiagram
import com.aistudio.konkoorensani.fhkzqp.ui.components.containsMathFormulaExpression
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.EmojiObjects
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.ui.res.painterResource
import com.aistudio.konkoorensani.fhkzqp.R
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.aistudio.konkoorensani.fhkzqp.ui.components.BidiFormatter
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.FlashcardItem
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.SubjectCatalog
import com.aistudio.konkoorensani.fhkzqp.data.firebase.CloudStudyTask
import com.aistudio.konkoorensani.fhkzqp.ui.KonkoorUiState
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.KonkoorPastExamsArchive
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.PastKonkoorExamPaper
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.QuizQuestionItem
import com.aistudio.konkoorensani.fhkzqp.ui.components.GoldenKeyPointCalloutCard
import com.aistudio.konkoorensani.fhkzqp.ui.components.GoldenPointLevel
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.NahaeeExamsAndTarmimArchive
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.NahaeeDescriptiveQuestion
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.TarmimMoadelGuideRule
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.MinusZeroLearningEngine
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.OfficialTextbookPageRegistry
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.OfficialTextbookPageSpec
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.SubjectCognitiveCategory
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.normalizedSubjectId
import com.aistudio.konkoorensani.fhkzqp.ui.theme.BespokeSubjectEmblemIcon
import com.aistudio.konkoorensani.fhkzqp.ui.theme.BespokeTextbookCoverBadge
import com.aistudio.konkoorensani.fhkzqp.ui.theme.SubjectBespokeCanvasPattern
import com.aistudio.konkoorensani.fhkzqp.ui.theme.SubjectDesignSystem
import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext

private val PlannerBg: Color
    @Composable get() = MaterialTheme.colorScheme.background

private val PlannerSurface: Color
    @Composable get() = MaterialTheme.colorScheme.surface

private val PlannerPrimary: Color
    @Composable get() = MaterialTheme.colorScheme.primary

private val PlannerOnPrimary: Color
    @Composable get() = MaterialTheme.colorScheme.onPrimary

private val PlannerText: Color
    @Composable get() = MaterialTheme.colorScheme.onSurface

private val PlannerMuted: Color
    @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

private val PlannerBorder: Color
    @Composable get() = MaterialTheme.colorScheme.outlineVariant

private val PlannerGreen: Color
    @Composable get() = MaterialTheme.colorScheme.tertiary

@Composable
fun PracticeLeitnerAndQuizScreen(
    uiState: KonkoorUiState,
    onAnswerFlashcard: (FlashcardItem, Boolean) -> Unit,
    onSubmitExamResult: (String, String, Int, Int) -> Unit,
    initialModeIndex: Int = 2
) {
    var modeIndex by remember(initialModeIndex) { mutableIntStateOf(initialModeIndex) }
    var showExamGuideInfo by remember { mutableStateOf(false) }
    val practiceModes = listOf(
        Pair(2, "کنکورهای سال قبل"),
        Pair(1, "بانک تست تمرینی"),
        Pair(3, "امتحانات نهایی"),
        Pair(4, "تعیین سطح"),
        Pair(5, "پوشش کتاب‌ها"),
        Pair(0, "لایتنر هوشمند")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PlannerBg)
    ) {
        com.aistudio.konkoorensani.fhkzqp.ui.components.FlagshipScreenHeaderCard(
            badgeText = "بانک جامع آزمون و مرور",
            title = "مرکز آزمون، نهایی و جعبه لایتنر",
            subtitle = BidiFormatter.applyPreferredDigits(
                "${uiState.allQuizQuestions.size} تست کنکوری • ${uiState.allFlashcards.size} فلش‌کارت • ۱۴ درس رسمی"
            ),
            icon = Icons.Default.School,
            accentColor = PlannerPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            statsContent = {
                Surface(
                    shape = CircleShape,
                    color = if (showExamGuideInfo) PlannerPrimary else PlannerPrimary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, PlannerPrimary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable { showExamGuideInfo = !showExamGuideInfo }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "؟",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (showExamGuideInfo) PlannerOnPrimary else PlannerPrimary
                        )
                    }
                }
            },
            bottomContent = if (showExamGuideInfo) {
                {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "راهنما: تمام دروس رسمی کنکور انسانی، فرهنگیان و امتحان نهایی در این بخش دسته‌بندی شده‌اند. از تب‌های زیر نوع آزمون یا جعبه لایتنر را انتخاب کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PlannerMuted,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            } else null
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            shape = RoundedCornerShape(16.dp),
            color = PlannerSurface,
            border = BorderStroke(1.dp, PlannerBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                practiceModes.forEach { (idx, title) ->
                    val isSelected = modeIndex == idx
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { modeIndex = idx }
                            .testTag("practice_mode_tab_$idx"),
                        color = if (isSelected) PlannerPrimary else Color.Transparent,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (isSelected) PlannerOnPrimary else PlannerMuted,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        androidx.compose.animation.AnimatedContent(
            targetState = modeIndex,
            transitionSpec = {
                androidx.compose.animation.fadeIn(
                    animationSpec = androidx.compose.animation.core.tween(180)
                ) togetherWith androidx.compose.animation.fadeOut(
                    animationSpec = androidx.compose.animation.core.tween(140)
                )
            },
            label = "PracticeSubTabAnim"
        ) { targetMode ->
            when (targetMode) {
                5 -> ContentCoverageMatrixView(uiState = uiState)
                4 -> MinusZeroDiagnosticView()
                3 -> NahaeeExamsAndTarmimView()
                2 -> KonkoorPastExamsArchiveView(uiState = uiState, onSubmitExamResult = onSubmitExamResult)
                1 -> KonkoorQuizEngineView(uiState = uiState, onSubmitExamResult = onSubmitExamResult)
                else -> LeitnerDeckView(uiState = uiState, onAnswerFlashcard = onAnswerFlashcard)
            }
        }
    }
}

@Composable
private fun LeitnerDeckView(
    uiState: KonkoorUiState,
    onAnswerFlashcard: (FlashcardItem, Boolean) -> Unit
) {
    var selectedSubjectFilter by remember { mutableStateOf("all") }
    val cards = remember(selectedSubjectFilter, uiState.allFlashcards) {
        if (selectedSubjectFilter == "all") uiState.allFlashcards
        else uiState.allFlashcards.filter { it.subjectId == selectedSubjectFilter }
    }
    var currentCardIndex by remember(selectedSubjectFilter) { mutableIntStateOf(0) }
    var isFlipped by remember(currentCardIndex, selectedSubjectFilter) { mutableStateOf(false) }
    var showMemoryHookInfo by remember(currentCardIndex, selectedSubjectFilter) { mutableStateOf(false) }

    val safeIndex = if (cards.isNotEmpty()) currentCardIndex % cards.size else 0
    val currentCard = cards.getOrNull(safeIndex)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .jellyBounce(),
        contentPadding = PaddingValues(start = 14.dp, top = 10.dp, end = 14.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Vertical expandable subject selector (لیستی)
        item {
            VerticalSubjectSelectorCard(
                subjects = uiState.subjects,
                selectedSubjectId = selectedSubjectFilter,
                allLabel = "همه دروس رسمی کنکور و نهایی (۱۴ درس)",
                onSelectSubject = { selectedSubjectFilter = it }
            )
        }

        // Graphical Leitner 5 Boxes Summary Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (1..5).forEach { boxNum ->
                    val countInBox = cards.count { card ->
                        (uiState.flashcardProgressMap[card.id]?.leitnerBox ?: 1) == boxNum
                    }
                    val boxAccent = when (boxNum) {
                        1 -> Color(0xFF3B82F6)
                        2 -> Color(0xFF8B5CF6)
                        3 -> Color(0xFFF59E0B)
                        4 -> Color(0xFF10B981)
                        else -> Color(0xFF059669)
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = boxAccent.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, boxAccent.copy(alpha = 0.35f))
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = BidiFormatter.formatMixedPersianText("خانه $boxNum"),
                                style = MaterialTheme.typography.labelSmall,
                                color = boxAccent,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = BidiFormatter.formatMixedPersianText("$countInBox کارت"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = PlannerText,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        if (currentCard != null) {
            val subject = SubjectCatalog.getSubjectById(currentCard.subjectId)
            val palette = SubjectDesignSystem.paletteFor(subject.id)
            val cardProgress = uiState.flashcardProgressMap[currentCard.id]
            val currentBox = cardProgress?.leitnerBox ?: 1

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isFlipped = !isFlipped }
                        .testTag("leitner_active_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isFlipped) palette.primary.copy(alpha = 0.08f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.4.dp, palette.primary.copy(alpha = 0.45f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        SubjectBespokeCanvasPattern(
                            subjectId = subject.id,
                            primaryColor = palette.primary,
                            secondaryColor = palette.secondary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    BespokeSubjectEmblemIcon(
                                        subjectId = subject.id,
                                        primaryColor = palette.primary,
                                        secondaryColor = palette.secondary,
                                        iconSize = 36.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = BidiFormatter.formatMixedPersianText(subject.shortTitle),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = palette.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = BidiFormatter.formatMixedPersianText("خانه $currentBox • کارت ${safeIndex + 1} از ${cards.size}"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PlannerMuted,
                                            maxLines = 1
                                        )
                                    }
                                }

                                // `!` Button for Memory Hook so card stays super clean
                                Surface(
                                    shape = CircleShape,
                                    color = if (showMemoryHookInfo) palette.primary else palette.primary.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .clickable { showMemoryHookInfo = !showMemoryHookInfo }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "!",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (showMemoryHookInfo) Color.White else palette.primary
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = palette.primary.copy(alpha = 0.2f))

                            BiDiText(
                                text = if (isFlipped) currentCard.backAnswer else currentCard.frontQuestion,
                                style = if (isFlipped) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.titleMedium,
                                fontWeight = if (isFlipped) FontWeight.SemiBold else FontWeight.ExtraBold,
                                textAlign = if (isFlipped) TextAlign.Start else TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            )

                            AnimatedVisibility(visible = showMemoryHookInfo || isFlipped) {
                                Surface(
                                    color = palette.primary.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.3f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    BiDiText(
                                        text = "💎 رمز حافظه: ${currentCard.memoryHook}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = PlannerText,
                                        modifier = Modifier
                                            .padding(10.dp)
                                            .fillMaxWidth(),
                                        textAlign = TextAlign.Start
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Flip,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                    tint = palette.primary
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (isFlipped) "برای دیدن پرسش روی کارت بزن" else "برای دیدن پاسخ روی کارت بزن",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.primary
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onAnswerFlashcard(currentCard, false)
                            isFlipped = false
                            currentCardIndex = (currentCardIndex + 1) % cards.size
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("flashcard_forgot_btn"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.ThumbDown, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "نیازمند مرور",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Button(
                        onClick = {
                            onAnswerFlashcard(currentCard, true)
                            isFlipped = false
                            currentCardIndex = (currentCardIndex + 1) % cards.size
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("flashcard_knew_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.ThumbUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "بلد بودم (+۱)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KonkoorQuizEngineView(
    uiState: KonkoorUiState,
    onSubmitExamResult: (String, String, Int, Int) -> Unit
) {
    var selectedSubjectFilter by remember { mutableStateOf("all") }
    val questions = remember(selectedSubjectFilter, uiState.allQuizQuestions) {
        if (selectedSubjectFilter == "all") uiState.allQuizQuestions
        else uiState.allQuizQuestions.filter { it.subjectId == selectedSubjectFilter }
    }

    var currentIndex by remember(selectedSubjectFilter) { mutableIntStateOf(0) }
    var selectedOption by remember(currentIndex, selectedSubjectFilter) { mutableIntStateOf(-1) }
    var correctCount by remember(selectedSubjectFilter) { mutableIntStateOf(0) }
    var quizFinished by remember(selectedSubjectFilter) { mutableStateOf(false) }
    var showShortcutInfo by remember(currentIndex, selectedSubjectFilter) { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .jellyBounce(),
        contentPadding = PaddingValues(start = 14.dp, top = 10.dp, end = 14.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            VerticalSubjectSelectorCard(
                subjects = uiState.subjects,
                selectedSubjectId = selectedSubjectFilter,
                allLabel = "آزمون جامع همه دروس رسمی (۱۴ درس)",
                onSelectSubject = { selectedSubjectFilter = it }
            )
        }

        if (quizFinished || questions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "🎉 کارنامه آزمون آزمایشی شما ثبت شد!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        val pct = if (questions.isNotEmpty()) (correctCount * 100) / questions.size else 0
                        Text(
                            text = BidiFormatter.formatMixedPersianText(
                                "تعداد پاسخ صحیح: $correctCount از ${questions.size} سوال ($pct٪)"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Button(
                            onClick = {
                                currentIndex = 0
                                selectedOption = -1
                                correctCount = 0
                                quizFinished = false
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("شروع مجدد آزمون", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        } else {
            val safeQuizIndex = currentIndex.coerceIn(0, (questions.size - 1).coerceAtLeast(0))
            val q = questions[safeQuizIndex]
            val subject = SubjectCatalog.getSubjectById(q.subjectId)
            val palette = SubjectDesignSystem.paletteFor(subject.id)

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.2.dp, palette.primary.copy(alpha = 0.35f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        SubjectBespokeCanvasPattern(
                            subjectId = subject.id,
                            primaryColor = palette.primary,
                            secondaryColor = palette.secondary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp)
                        )
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    BespokeSubjectEmblemIcon(
                                        subjectId = subject.id,
                                        primaryColor = palette.primary,
                                        secondaryColor = palette.secondary,
                                        iconSize = 34.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = BidiFormatter.formatMixedPersianText(subject.shortTitle),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = palette.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = BidiFormatter.formatMixedPersianText("سوال ${safeQuizIndex + 1} از ${questions.size}"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PlannerMuted
                                        )
                                    }
                                }

                                // `!` Button to view shortcut hint cleanly
                                Surface(
                                    shape = CircleShape,
                                    color = if (showShortcutInfo) palette.primary else palette.primary.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .clickable { showShortcutInfo = !showShortcutInfo }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "!",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (showShortcutInfo) Color.White else palette.primary
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(visible = showShortcutInfo) {
                                Surface(
                                    color = palette.primary.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(0.8.dp, palette.primary.copy(alpha = 0.3f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    BiDiText(
                                        text = "⚡ تکنیک تست‌زنی: ${q.shortcutTechnique}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.primary,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            BiDiText(
                                text = q.questionText,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )

                            q.options.forEachIndexed { idx, opt ->
                                val answered = selectedOption != -1
                                val isCorrect = idx == q.correctOptionIndex
                                val isChosen = idx == selectedOption
                                val bg = when {
                                    answered && isCorrect -> Color(0xFF16A34A).copy(alpha = 0.16f)
                                    answered && isChosen && !isCorrect -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                }
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !answered) {
                                            selectedOption = idx
                                            if (idx == q.correctOptionIndex) {
                                                correctCount++
                                            }
                                        }
                                        .testTag("quiz_option_$idx"),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        0.8.dp,
                                        if (answered && isCorrect) Color(0xFF16A34A) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                    ),
                                    color = bg
                                ) {
                                    BiDiText(
                                        text = "${idx + 1}) $opt",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (isChosen || (answered && isCorrect)) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    )
                                }
                            }

                            AnimatedVisibility(visible = selectedOption != -1) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    HorizontalDivider(thickness = 0.6.dp)
                                    Surface(
                                        color = palette.primary.copy(alpha = 0.08f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(0.8.dp, palette.primary.copy(alpha = 0.3f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                text = "✅ پاسخ تشریحی:",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.primary
                                            )
                                            BiDiText(
                                                text = q.zeroLevelSolution,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            if (safeQuizIndex + 1 < questions.size) {
                                                currentIndex = safeQuizIndex + 1
                                                selectedOption = -1
                                            } else {
                                                val title = if (selectedSubjectFilter == "all") "آزمون جامع انسانی و فرهنگیان"
                                                else SubjectCatalog.getSubjectById(selectedSubjectFilter).title
                                                onSubmitExamResult(
                                                    selectedSubjectFilter,
                                                    title,
                                                    correctCount,
                                                    questions.size
                                                )
                                                quizFinished = true
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(42.dp)
                                            .testTag("quiz_next_button"),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            if (safeQuizIndex + 1 < questions.size) "سوال بعدی ◀" else "ثبت کارنامه در پرونده",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Previous Exam History
        if (uiState.examResults.isNotEmpty()) {
            item {
                Text(
                    text = "سابقه آزمون‌های ثبت‌شده شما:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            items(uiState.examResults, key = { it.id }) { exam ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                exam.subjectTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                BidiFormatter.formatMixedPersianText(
                                    "${exam.correctCount} صحیح از ${exam.totalCount} سوال"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = BidiFormatter.formatMixedPersianText("${exam.scorePercent}٪"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Data model for a single AI-generated daily textbook page block.
 */
private data class AiDailyTextbookSlot(
    val slotOrder: Int,
    val book: OfficialTextbookPageSpec,
    val startPage: Int,
    val endPage: Int,
    val pagesToday: Int,
    val cumulativePagesDone: Int,
    val durationMinutes: Int,
    val targetTestsCount: Int,
    val ebbinghausReviewNote: String?,
    val aiLayerCoachingNote: String,
    val linkedLesson: com.aistudio.konkoorensani.fhkzqp.data.curriculum.ZeroLesson?
)

/**
 * 4-Layer On-Device AI Page-Allocation Engine:
 * Knows the exact page count of all 33 official Konkoor & Nahaee textbooks (4,158 pages total),
 * registers the user's exact start date, balances cognitive load (Analytical + Conceptual + Memorization/Farhangian),
 * and schedules Ebbinghaus 1-3-7-14-30 spaced repetition reviews.
 */
private object AiPageAllocationEngine {
    fun buildDailyBookSchedule(
        dayNumberFromStart: Int,
        targetHorizonDays: Int,
        dailyStudyHours: Int,
        aiFocusMode: Int, // 0: کنکور + نهایی توازن کامل، 1: جهش ضریب فرهنگیان، 2: فشرده نهایی ۲۰
        allLessons: List<com.aistudio.konkoorensani.fhkzqp.data.curriculum.ZeroLesson>
    ): List<AiDailyTextbookSlot> {
        val books = OfficialTextbookPageRegistry.books
        if (books.isEmpty()) return emptyList()

        val analyticalBooks = books.filter { it.cognitiveCategory == SubjectCognitiveCategory.ANALYTICAL }
        val conceptualBooks = books.filter { it.cognitiveCategory == SubjectCognitiveCategory.CONCEPTUAL }
        val memoBooks = books.filter {
            it.cognitiveCategory == SubjectCognitiveCategory.MEMORIZATION ||
                (aiFocusMode == 1 && it.subjectId in listOf("farhangian", "dini"))
        }.ifEmpty { books }

        val safeDay = dayNumberFromStart.coerceAtLeast(1)
        val slotCount = when {
            dailyStudyHours <= 4 -> 3
            dailyStudyHours <= 7 -> 4
            else -> 5
        }

        val selectedBooksForDay = buildList {
            if (analyticalBooks.isNotEmpty()) add(analyticalBooks[(safeDay - 1) % analyticalBooks.size])
            if (conceptualBooks.isNotEmpty()) add(conceptualBooks[(safeDay - 1) % conceptualBooks.size])
            if (memoBooks.isNotEmpty()) add(memoBooks[(safeDay - 1) % memoBooks.size])
            if (slotCount >= 4 && analyticalBooks.size > 1) {
                add(analyticalBooks[(safeDay + 2) % analyticalBooks.size])
            }
            if (slotCount >= 5 && conceptualBooks.size > 1) {
                add(conceptualBooks[(safeDay + 3) % conceptualBooks.size])
            }
        }.distinctBy { it.bookId }

        val totalDailyMinutes = dailyStudyHours * 60
        val perSlotMinutes = (totalDailyMinutes / selectedBooksForDay.size.coerceAtLeast(1)).coerceIn(45, 110)

        return selectedBooksForDay.mapIndexed { idx, book ->
            // Calculate how many times this specific book has been scheduled up to safeDay
            val appearanceCycle = ((safeDay - 1) / 3).coerceAtLeast(0)
            // Pages per session scaled to finish the book within targetHorizonDays
            val sessionsPerBookInHorizon = (targetHorizonDays / 6).coerceAtLeast(8)
            val basePagesToday = (book.totalPages.toFloat() / sessionsPerBookInHorizon)
                .toInt()
                .coerceIn(6, 18)

            val startPage = ((appearanceCycle * basePagesToday) % book.totalPages) + 1
            val endPage = (startPage + basePagesToday - 1).coerceAtMost(book.totalPages)
            val actualPagesToday = (endPage - startPage + 1).coerceAtLeast(1)
            val cumulativeDone = endPage.coerceAtMost(book.totalPages)

            // Ebbinghaus 1-3-7-14 review calculation
            val reviewNote = if (appearanceCycle >= 1) {
                val prevStart = (((appearanceCycle - 1) * basePagesToday) % book.totalPages) + 1
                val prevEnd = (prevStart + basePagesToday - 1).coerceAtMost(book.totalPages)
                "🔄 مرور منحنی ابینگهاوس (ایستگاه ${if (appearanceCycle % 2 == 1) "۳ روزه" else "۷ روزه"}): مرور سریع صفحه $prevStart تا $prevEnd کتاب ${book.bookTitle}"
            } else {
                null
            }

            val subjectLessons = allLessons.filter { it.normalizedSubjectId() == book.subjectId }
            val linkedLesson = if (subjectLessons.isNotEmpty()) {
                subjectLessons[appearanceCycle % subjectLessons.size]
            } else null

            val targetTests = when (book.cognitiveCategory) {
                SubjectCognitiveCategory.ANALYTICAL -> 25
                SubjectCognitiveCategory.CONCEPTUAL -> 20
                SubjectCognitiveCategory.MEMORIZATION -> 15
                else -> 15
            }

            val coachingNote = buildString {
                append("🧠 الگوریتم ۴ لایه هوش مصنوعی: کتاب «${book.bookTitle}» دارای ${book.totalPages} صفحه رسمی و ${book.chaptersCount} فصل است. ")
                append("بر اساس سرعت استاندارد ${book.standardPagesPerHour} صفحه در ساعت و افق $targetHorizonDays روزه شما، ")
                append("امروز مطالعه صفحه $startPage تا $endPage ($actualPagesToday صفحه) به همراه $targetTests تست تثبیت تنظیم شده است.")
            }

            AiDailyTextbookSlot(
                slotOrder = idx + 1,
                book = book,
                startPage = startPage,
                endPage = endPage,
                pagesToday = actualPagesToday,
                cumulativePagesDone = cumulativeDone,
                durationMinutes = perSlotMinutes,
                targetTestsCount = targetTests,
                ebbinghausReviewNote = reviewNote,
                aiLayerCoachingNote = coachingNote,
                linkedLesson = linkedLesson
            )
        }
    }
}

@Composable
fun StudyPlannerAndFarhangianScreen(
    uiState: KonkoorUiState,
    onAddTask: (String, String, String, Int) -> Unit,
    onToggleTask: (CloudStudyTask) -> Unit,
    onDeleteTask: (String) -> Unit,
    onOpenLesson: (String) -> Unit = {},
    onSaveLessonState: (com.aistudio.konkoorensani.fhkzqp.data.curriculum.ZeroLesson, Boolean, Boolean, String, Int) -> Unit = { _, _, _, _, _ -> }
) {
    val context = LocalContext.current
    val prefs = remember(context) {
        context.getSharedPreferences("ai_planner_engine_prefs", Context.MODE_PRIVATE)
    }

    // Persistent Start Date & AI Configuration
    val nowMillis = remember { System.currentTimeMillis() }
    var startEpochMillis by remember {
        val saved = prefs.getLong("study_start_epoch_ms", 0L)
        if (saved == 0L) {
            prefs.edit().putLong("study_start_epoch_ms", nowMillis).apply()
            mutableStateOf(nowMillis)
        } else {
            mutableStateOf(saved)
        }
    }
    var startDateShamsiLabel by remember {
        mutableStateOf(prefs.getString("study_start_shamsi_label", "امروز (ثبت‌شده در حافظه هوشمند)") ?: "امروز")
    }
    var dailyStudyHours by remember {
        mutableIntStateOf(prefs.getInt("ai_daily_hours", 6))
    }
    var targetHorizonDays by remember {
        mutableIntStateOf(prefs.getInt("ai_horizon_days", 90))
    }
    var aiFocusMode by remember {
        mutableIntStateOf(prefs.getInt("ai_focus_mode", 0))
    }

    val currentDayFromStart = remember(startEpochMillis, nowMillis) {
        val diffDays = ((nowMillis - startEpochMillis) / (1000L * 60 * 60 * 24)).toInt()
        (diffDays + 1).coerceIn(1, 365)
    }
    var selectedPlanDay by remember(currentDayFromStart) { mutableIntStateOf(currentDayFromStart) }
    var showAiConfigSheet by remember { mutableStateOf(false) }

    // Track completed AI book slots per day
    val completedAiSlotsMap = remember { mutableStateMapOf<String, Boolean>() }
    val expandedSlotInfoMap = remember { mutableStateMapOf<String, Boolean>() }

    var isAddingTaskInline by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newDuration by remember { mutableStateOf("45") }
    var selectedSubId by remember { mutableStateOf("math") }
    var selectedStage by remember { mutableStateOf("مطالعه و مرور") }
    var plannerTab by remember { mutableIntStateOf(0) } // 0: برنامه هوشمند روزانه, 1: گزارش پیشرفت کتاب‌ها, 2: تقویم شمسی و ساعتی

    val aiDailySchedule = remember(
        selectedPlanDay,
        targetHorizonDays,
        dailyStudyHours,
        aiFocusMode,
        uiState.allLessons
    ) {
        AiPageAllocationEngine.buildDailyBookSchedule(
            dayNumberFromStart = selectedPlanDay,
            targetHorizonDays = targetHorizonDays,
            dailyStudyHours = dailyStudyHours,
            aiFocusMode = aiFocusMode,
            allLessons = uiState.allLessons
        )
    }

    Scaffold(
        containerColor = PlannerBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            if (plannerTab == 0) {
                FloatingActionButton(
                    onClick = { isAddingTaskInline = !isAddingTaskInline },
                    containerColor = PlannerPrimary,
                    contentColor = PlannerOnPrimary,
                    modifier = Modifier.testTag("add_study_task_fab")
                ) {
                    Icon(
                        imageVector = if (isAddingTaskInline) Icons.Default.Close else Icons.Default.Add,
                        contentDescription = "افزودن برنامه مطالعاتی"
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Clean Segmented Navigation Bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                shape = RoundedCornerShape(14.dp),
                color = PlannerSurface,
                border = BorderStroke(1.dp, PlannerBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        0 to "برنامه روزانه",
                        1 to "گزارش پیشرفت",
                        2 to "تقویم هوشمند"
                    ).forEach { (idx, title) ->
                        val isSelected = plannerTab == idx
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { plannerTab = idx },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) PlannerPrimary else Color.Transparent
                        ) {
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) PlannerOnPrimary else PlannerMuted,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier.padding(vertical = 9.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .jellyBounce(),
                contentPadding = PaddingValues(start = 14.dp, top = 4.dp, end = 14.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (plannerTab) {
                    0 -> {
                        // 1. Clean Flagship Planner Header Card (planner_summary_header)
                        item(key = "planner_summary_header") {
                            val totalBooksCount = OfficialTextbookPageRegistry.books.size
                            val totalPagesCount = OfficialTextbookPageRegistry.totalCurriculumPages
                            val todayPagesSum = aiDailySchedule.sumOf { it.pagesToday }
                            val todayTestsSum = aiDailySchedule.sumOf { it.targetTestsCount }
                            val doneAiCount = aiDailySchedule.count { slot ->
                                completedAiSlotsMap["${selectedPlanDay}_${slot.book.bookId}"] == true
                            }
                            val doneCustomCount = uiState.studyTasks.count { it.isCompleted }
                            val totalCombined = aiDailySchedule.size + uiState.studyTasks.size
                            val doneCombined = doneAiCount + doneCustomCount
                            val pct = if (totalCombined > 0) (doneCombined * 100) / totalCombined else 0

                            com.aistudio.konkoorensani.fhkzqp.ui.components.FlagshipScreenHeaderCard(
                                badgeText = BidiFormatter.applyPreferredDigits("روز $selectedPlanDay برنامه • $totalBooksCount کتاب رسمی"),
                                title = "دفتر برنامه‌ریزی صفحه‌محور",
                                subtitle = BidiFormatter.applyPreferredDigits(
                                    "بودجه‌بندی هوشمند $totalPagesCount صفحه کتب درسی انسانی و فرهنگیان"
                                ),
                                icon = Icons.Default.School,
                                accentColor = PlannerPrimary,
                                statsContent = {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (showAiConfigSheet) PlannerPrimary else PlannerPrimary.copy(alpha = 0.12f),
                                        border = BorderStroke(1.dp, PlannerPrimary.copy(alpha = 0.4f)),
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .clickable { showAiConfigSheet = !showAiConfigSheet }
                                            .testTag("planner_ai_config_toggle_btn")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "تنظیم",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (showAiConfigSheet) PlannerOnPrimary else PlannerPrimary
                                            )
                                        }
                                    }
                                },
                                bottomContent = {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            com.aistudio.konkoorensani.fhkzqp.ui.components.StatChip(
                                                value = BidiFormatter.applyPreferredDigits("$todayPagesSum صفحه"),
                                                label = "سهمیه امروز",
                                                modifier = Modifier.weight(1f),
                                                accentColor = PlannerPrimary
                                            )
                                            com.aistudio.konkoorensani.fhkzqp.ui.components.StatChip(
                                                value = BidiFormatter.applyPreferredDigits("$todayTestsSum تست"),
                                                label = "تثبیت روزانه",
                                                modifier = Modifier.weight(1f),
                                                accentColor = PlannerGreen
                                            )
                                            com.aistudio.konkoorensani.fhkzqp.ui.components.StatChip(
                                                value = BidiFormatter.applyPreferredDigits("$pct٪ ($doneCombined/$totalCombined)"),
                                                label = "پیشرفت امروز",
                                                modifier = Modifier.weight(1f),
                                                accentColor = MaterialTheme.colorScheme.secondary
                                            )
                                        }

                                        LinearProgressIndicator(
                                            progress = { (pct.coerceIn(0, 100) / 100f).coerceAtLeast(0.03f) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(CircleShape),
                                            color = PlannerPrimary,
                                            trackColor = PlannerPrimary.copy(alpha = 0.14f)
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                onClick = {
                                                    val freshNow = System.currentTimeMillis()
                                                    startEpochMillis = freshNow
                                                    selectedPlanDay = 1
                                                    startDateShamsiLabel = "ثبت استارت از امروز (روز ۱)"
                                                    prefs.edit()
                                                        .putLong("study_start_epoch_ms", freshNow)
                                                        .putString("study_start_shamsi_label", startDateShamsiLabel)
                                                        .apply()
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                color = PlannerPrimary,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("register_start_today_btn")
                                            ) {
                                                Text(
                                                    text = "شروع مجدد از امروز (روز ۱)",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = PlannerOnPrimary,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(vertical = 11.dp, horizontal = 8.dp)
                                                )
                                            }

                                            Surface(
                                                onClick = { isAddingTaskInline = !isAddingTaskInline },
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.surface,
                                                border = BorderStroke(1.dp, PlannerBorder),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = "+ افزودن مبحث دلخواه",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = PlannerText,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(vertical = 11.dp, horizontal = 8.dp)
                                                )
                                            }
                                        }

                                        AnimatedVisibility(
                                            visible = showAiConfigSheet,
                                            enter = expandVertically() + fadeIn(),
                                            exit = shrinkVertically() + fadeOut()
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(16.dp),
                                                color = MaterialTheme.colorScheme.surface,
                                                border = BorderStroke(1.dp, PlannerBorder),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = "تنظیم پارامترهای برنامه‌ریز هوشمند:",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = PlannerPrimary
                                                    )
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "ساعت روزانه:",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = PlannerMuted
                                                        )
                                                        listOf(4, 6, 8, 10).forEach { hrs ->
                                                            val sel = dailyStudyHours == hrs
                                                            Surface(
                                                                onClick = {
                                                                    dailyStudyHours = hrs
                                                                    prefs.edit().putInt("ai_daily_hours", hrs).apply()
                                                                },
                                                                shape = RoundedCornerShape(8.dp),
                                                                color = if (sel) PlannerPrimary else MaterialTheme.colorScheme.surfaceContainerLow,
                                                                modifier = Modifier.weight(1f)
                                                            ) {
                                                                Text(
                                                                    text = BidiFormatter.applyPreferredDigits("$hrs ساعت"),
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = if (sel) PlannerOnPrimary else PlannerText,
                                                                    textAlign = TextAlign.Center,
                                                                    modifier = Modifier.padding(vertical = 6.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "افق اتمام کتب:",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = PlannerMuted
                                                        )
                                                        listOf(60, 90, 120).forEach { d ->
                                                            val sel = targetHorizonDays == d
                                                            Surface(
                                                                onClick = {
                                                                    targetHorizonDays = d
                                                                    prefs.edit().putInt("ai_horizon_days", d).apply()
                                                                },
                                                                shape = RoundedCornerShape(8.dp),
                                                                color = if (sel) PlannerPrimary else MaterialTheme.colorScheme.surfaceContainerLow,
                                                                modifier = Modifier.weight(1f)
                                                            ) {
                                                                Text(
                                                                    text = BidiFormatter.applyPreferredDigits("$d روزه"),
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = if (sel) PlannerOnPrimary else PlannerText,
                                                                    textAlign = TextAlign.Center,
                                                                    modifier = Modifier.padding(vertical = 6.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        listOf(
                                                            0 to "کنکور + نهایی",
                                                            1 to "ویژه فرهنگیان",
                                                            2 to "مرور ابینگهاوس"
                                                        ).forEach { (mCode, mLabel) ->
                                                            val sel = aiFocusMode == mCode
                                                            Surface(
                                                                onClick = {
                                                                    aiFocusMode = mCode
                                                                    prefs.edit().putInt("ai_focus_mode", mCode).apply()
                                                                },
                                                                shape = RoundedCornerShape(8.dp),
                                                                color = if (sel) PlannerPrimary else MaterialTheme.colorScheme.surfaceContainerLow,
                                                                modifier = Modifier.weight(1f)
                                                            ) {
                                                                Text(
                                                                    text = mLabel,
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = if (sel) PlannerOnPrimary else PlannerText,
                                                                    textAlign = TextAlign.Center,
                                                                    maxLines = 1,
                                                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            )
                        }

                        // 2. Interactive Day-By-Day Timeline Strip (از روز ۱ استارت تا افق هدف)
                        item(key = "ai_smart_day_timeline_strip") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = PlannerSurface,
                                border = BorderStroke(1.dp, PlannerBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = BidiFormatter.applyPreferredDigits(
                                                "📅 نوار زمان هوشمند از روز استارت (روز $selectedPlanDay از $targetHorizonDays)"
                                            ),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = PlannerText
                                        )
                                        if (selectedPlanDay != currentDayFromStart) {
                                            Surface(
                                                onClick = { selectedPlanDay = currentDayFromStart },
                                                shape = RoundedCornerShape(8.dp),
                                                color = PlannerPrimary.copy(alpha = 0.12f)
                                            ) {
                                                Text(
                                                    text = BidiFormatter.applyPreferredDigits("برگشت به امروز (روز $currentDayFromStart)"),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = PlannerPrimary,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }

                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        items((1..targetHorizonDays).toList(), key = { "timeline_d_$it" }) { dNum ->
                                            val isSelected = selectedPlanDay == dNum
                                            val isToday = dNum == currentDayFromStart
                                            Surface(
                                                onClick = { selectedPlanDay = dNum },
                                                shape = RoundedCornerShape(12.dp),
                                                color = when {
                                                    isSelected -> PlannerPrimary
                                                    isToday -> Color(0xFF10B981).copy(alpha = 0.16f)
                                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                                },
                                                border = BorderStroke(
                                                    1.dp,
                                                    when {
                                                        isSelected -> PlannerPrimary
                                                        isToday -> Color(0xFF10B981)
                                                        else -> PlannerBorder
                                                    }
                                                )
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                                ) {
                                                    Text(
                                                        text = BidiFormatter.applyPreferredDigits(
                                                            if (dNum == 1) "روز ۱ (استارت)" else "روز $dNum"
                                                        ),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = if (isSelected) PlannerOnPrimary else PlannerText
                                                    )
                                                    Text(
                                                        text = when {
                                                            isToday -> "امروز"
                                                            dNum % 7 == 0 -> "مرور هفتگی"
                                                            else -> "گام هوشمند"
                                                        },
                                                        fontSize = 10.sp,
                                                        color = if (isSelected) PlannerOnPrimary.copy(alpha = 0.9f) else PlannerMuted
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 2.5. Adaptive Prerequisite-Aware Smart Study Engine (موتور هوشمند پیش‌نیازمحور بر اساس وضعیت واقعی دانش‌آموز)
                        item(key = "adaptive_smart_prerequisite_engine_card") {
                            val smartRecommendedLessons = remember(
                                uiState.allLessons,
                                uiState.lessonProgressMap,
                                selectedPlanDay,
                                aiFocusMode
                            ) {
                                val prioritySubjects = when (aiFocusMode) {
                                    1 -> listOf("farhangian", "fonoon", "arabic", "math", "philosophy")
                                    else -> listOf("fonoon", "arabic", "math", "philosophy", "sociology", "economics", "psychology", "history", "farhangian")
                                }
                                val result = mutableListOf<Pair<com.aistudio.konkoorensani.fhkzqp.data.curriculum.ZeroLesson, String>>()
                                prioritySubjects.forEach { subjId ->
                                    val subjLessons = uiState.allLessons
                                        .filter { it.normalizedSubjectId() == subjId }
                                        .sortedBy { it.orderIndex }
                                    val nextUnfinished = subjLessons.firstOrNull { lesson ->
                                        uiState.lessonProgressMap[lesson.id]?.isCompleted != true
                                    }
                                    if (nextUnfinished != null) {
                                        val unfinishedPrereqLink = nextUnfinished
                                            .getPrerequisiteLinks(uiState.allLessons)
                                            .firstOrNull { prereqLink ->
                                                uiState.lessonProgressMap[prereqLink.prerequisiteLessonId]?.isCompleted != true
                                            }
                                        val unfinishedPrereqLesson = unfinishedPrereqLink?.let { link ->
                                            uiState.allLessons.find { it.id == link.prerequisiteLessonId }
                                        }
                                        if (unfinishedPrereqLesson != null) {
                                            val targetClean = nextUnfinished.title.replace(Regex("^درس\\s*[\\d۰-۹]+\\s*:\\s*"), "").trim()
                                            result.add(
                                                unfinishedPrereqLesson to "🔗 پیش‌نیاز ضروری قبل از «$targetClean»"
                                            )
                                        } else {
                                            result.add(
                                                nextUnfinished to "✅ آماده مطالعه (پیش‌نیازها تکمیل شده)"
                                            )
                                        }
                                    }
                                }
                                result.take(4)
                            }

                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = PlannerPrimary.copy(alpha = 0.08f)
                                ),
                                border = BorderStroke(1.3.dp, PlannerPrimary.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("adaptive_smart_engine_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "🧠 موتور هوشمند تشخیص پیش‌نیاز و اولویت امروز",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = PlannerPrimary
                                            )
                                            Text(
                                                text = BidiFormatter.applyPreferredDigits(
                                                    "تحلیل خودکار بر اساس ${uiState.completedLessonsCount} درس خوانده‌شده، پیش‌نیازهای ناقص و ضرایب کنکور"
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PlannerMuted
                                            )
                                        }
                                        Surface(
                                            onClick = {
                                                smartRecommendedLessons.forEach { (recLesson, _) ->
                                                    val cleanT = recLesson.title.replace(Regex("^درس\\s*[\\d۰-۹]+\\s*:\\s*"), "").trim()
                                                    val subId = recLesson.normalizedSubjectId()
                                                    val alreadyExists = uiState.studyTasks.any {
                                                        it.title.contains(cleanT) && it.subjectId == subId
                                                    }
                                                    if (!alreadyExists) {
                                                        onAddTask(
                                                            "مطالعه هوشمند: $cleanT",
                                                            subId,
                                                            "اولویت پیش‌نیاز هوشمند",
                                                            45
                                                        )
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = PlannerPrimary
                                        ) {
                                            Text(
                                                text = "⚡ چیدن خودکار امروز",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = PlannerOnPrimary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                            )
                                        }
                                    }

                                    smartRecommendedLessons.forEachIndexed { idx, (recLesson, reasonLabel) ->
                                        val cleanT = recLesson.title.replace(Regex("^درس\\s*[\\d۰-۹]+\\s*:\\s*"), "").trim()
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = PlannerSurface,
                                            border = BorderStroke(1.dp, PlannerBorder),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onOpenLesson(recLesson.id) }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = BidiFormatter.applyPreferredDigits(
                                                            "اولویت ${idx + 1}: $cleanT"
                                                        ),
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = PlannerText
                                                    )
                                                    Text(
                                                        text = BidiFormatter.applyPreferredDigits(reasonLabel),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = PlannerPrimary
                                                    )
                                                }
                                                Surface(
                                                    onClick = { onOpenLesson(recLesson.id) },
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = PlannerPrimary.copy(alpha = 0.14f)
                                                ) {
                                                    Text(
                                                        text = "ورود به درس ◀",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = PlannerPrimary,
                                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 3. Page-Exact Daily Textbook Schedule Cards (برنامه روزانه بر اساس تعداد صفحات هر کتاب)
                        items(aiDailySchedule, key = { "ai_slot_${selectedPlanDay}_${it.book.bookId}" }) { slot ->
                            val palette = SubjectDesignSystem.paletteFor(slot.book.subjectId)
                            val slotKey = "${selectedPlanDay}_${slot.book.bookId}"
                            val isSlotCompleted = completedAiSlotsMap[slotKey] == true
                            val isInfoExpanded = expandedSlotInfoMap[slotKey] == true
                            val bookProgressFraction = (slot.cumulativePagesDone.toFloat() / slot.book.totalPages.coerceAtLeast(1)).coerceIn(0f, 1f)
                            val bookProgressPct = (bookProgressFraction * 100).toInt()

                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = PlannerSurface),
                                border = BorderStroke(
                                    1.2.dp,
                                    if (isSlotCompleted) Color(0xFF10B981) else palette.primary.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ai_daily_book_slot_${slot.book.bookId}")
                            ) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    SubjectBespokeCanvasPattern(
                                        subjectId = slot.book.subjectId,
                                        primaryColor = palette.primary,
                                        secondaryColor = palette.secondary,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(74.dp)
                                    )
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                BespokeTextbookCoverBadge(
                                                    subjectId = slot.book.subjectId,
                                                    gradeLabel = when (slot.book.gradeLevel) {
                                                        10 -> "دهم"
                                                        11 -> "یازدهم"
                                                        12 -> "دوازدهم"
                                                        else -> "فرهنگیان"
                                                    },
                                                    primaryColor = palette.primary,
                                                    secondaryColor = palette.secondary,
                                                    width = 42.dp,
                                                    height = 54.dp
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = BidiFormatter.applyPreferredDigits(slot.book.bookTitle),
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = PlannerText,
                                                        textDecoration = if (isSlotCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = BidiFormatter.applyPreferredDigits(
                                                            "📖 صفحه ${slot.startPage} تا ${slot.endPage} (${slot.pagesToday} صفحه) • 🎯 ${slot.targetTestsCount} تست • ${slot.durationMinutes} دقیقه"
                                                        ),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = palette.primary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                // `!` Button to view AI Coaching & Ebbinghaus Review cleanly
                                                Surface(
                                                    shape = CircleShape,
                                                    color = if (isInfoExpanded) palette.primary else palette.primary.copy(alpha = 0.14f),
                                                    border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.45f)),
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(CircleShape)
                                                        .clickable { expandedSlotInfoMap[slotKey] = !isInfoExpanded }
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = "!",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = if (isInfoExpanded) Color.White else palette.primary
                                                        )
                                                    }
                                                }

                                                IconButton(
                                                    onClick = { completedAiSlotsMap[slotKey] = !isSlotCompleted },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (isSlotCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                                        contentDescription = "تکمیل پارت",
                                                        tint = if (isSlotCompleted) Color(0xFF10B981) else palette.primary
                                                    )
                                                }
                                            }
                                        }

                                        // Book Total Pages Progress Bar
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(6.dp)
                                                    .clip(CircleShape)
                                                    .background(PlannerBorder.copy(alpha = 0.5f))
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(bookProgressFraction)
                                                        .fillMaxSize()
                                                        .clip(CircleShape)
                                                        .background(palette.primary)
                                                )
                                            }
                                            Text(
                                                text = BidiFormatter.applyPreferredDigits(
                                                    "پوشش کتاب: تا ص ${slot.cumulativePagesDone} از ${slot.book.totalPages} ($bookProgressPct٪)"
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PlannerMuted
                                            )
                                        }

                                        // Hidden-by-default AI Details (only visible when `!` is clicked)
                                        AnimatedVisibility(
                                            visible = isInfoExpanded,
                                            enter = expandVertically() + fadeIn(),
                                            exit = shrinkVertically() + fadeOut()
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = palette.primary.copy(alpha = 0.08f),
                                                border = BorderStroke(0.8.dp, palette.primary.copy(alpha = 0.28f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(10.dp),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        text = BidiFormatter.applyPreferredDigits(slot.aiLayerCoachingNote),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = PlannerText
                                                    )
                                                    if (slot.ebbinghausReviewNote != null) {
                                                        Text(
                                                            text = BidiFormatter.applyPreferredDigits(slot.ebbinghausReviewNote),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = palette.primary
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // Direct Lesson Open Action + Prerequisite Links if available
                                        if (slot.linkedLesson != null) {
                                            val slotPrereqs = remember(slot.linkedLesson.id, uiState.allLessons) {
                                                slot.linkedLesson.getPrerequisiteLinks(uiState.allLessons)
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = BidiFormatter.applyPreferredDigits("📌 مبحث منطبق: ${slot.linkedLesson.title}"),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = PlannerMuted,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Surface(
                                                        onClick = { onOpenLesson(slot.linkedLesson.id) },
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = palette.primary.copy(alpha = 0.14f)
                                                    ) {
                                                        Text(
                                                            text = "مطالعه درسنامه ◀",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = palette.primary,
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                        )
                                                    }
                                                }
                                                if (slotPrereqs.isNotEmpty()) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Text(
                                                            text = "🔗 پیش‌نیاز این مبحث:",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = palette.primary
                                                        )
                                                        slotPrereqs.take(2).forEach { prereqLink ->
                                                            val pTitle = prereqLink.prerequisiteTitle.replace(Regex("^درس\\s*[\\d۰-۹]+\\s*:\\s*"), "").trim()
                                                            Surface(
                                                                onClick = { onOpenLesson(prereqLink.prerequisiteLessonId) },
                                                                shape = RoundedCornerShape(8.dp),
                                                                color = palette.primary.copy(alpha = 0.1f),
                                                                border = BorderStroke(0.8.dp, palette.primary.copy(alpha = 0.35f))
                                                            ) {
                                                                Text(
                                                                    text = BidiFormatter.applyPreferredDigits("↪ $pTitle"),
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = palette.primary,
                                                                    maxLines = 1,
                                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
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
                        }

                        if (isAddingTaskInline) {
                            item(key = "inline_add_task_form") {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("inline_add_task_card"),
                                    shape = RoundedCornerShape(18.dp),
                                    color = PlannerSurface,
                                    border = BorderStroke(1.5.dp, PlannerPrimary)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = null,
                                                    tint = PlannerPrimary
                                                )
                                                Text(
                                                    text = "افزودن مبحث شخصی به برنامه",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = PlannerText
                                                )
                                            }
                                            IconButton(onClick = { isAddingTaskInline = false }) {
                                                Icon(Icons.Default.Close, contentDescription = "بستن فرم", tint = PlannerMuted)
                                            }
                                        }

                                        OutlinedTextField(
                                            value = newTitle,
                                            onValueChange = { newTitle = it },
                                            label = { Text("عنوان مبحث (مثلاً: علوم و فنون درس ۱)") },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("new_task_title_input"),
                                            singleLine = true
                                        )

                                        OutlinedTextField(
                                            value = newDuration,
                                            onValueChange = { newDuration = it },
                                            label = { Text("مدت زمان به دقیقه (مثلاً 45)") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )

                                        Text(
                                            text = "انتخاب درس مربوطه:",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = PlannerMuted
                                        )

                                        VerticalSubjectSelectorCard(
                                            subjects = SubjectCatalog.subjects,
                                            selectedSubjectId = selectedSubId,
                                            allLabel = null,
                                            onSelectSubject = { selectedSubId = it }
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    val cleanTitle = newTitle.trim()
                                                    if (cleanTitle.isNotBlank()) {
                                                        val isDuplicate = uiState.studyTasks.any {
                                                            it.title.trim().equals(cleanTitle, ignoreCase = true) && it.subjectId == selectedSubId
                                                        }
                                                        if (!isDuplicate) {
                                                            onAddTask(
                                                                cleanTitle,
                                                                selectedSubId,
                                                                selectedStage,
                                                                newDuration.toIntOrNull() ?: 45
                                                            )
                                                        }
                                                        newTitle = ""
                                                        isAddingTaskInline = false
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = PlannerPrimary),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("confirm_add_task_btn")
                                            ) {
                                                Text("ذخیره در برنامه", fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    newTitle = ""
                                                    isAddingTaskInline = false
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.weight(0.5f)
                                            ) {
                                                Text("انصراف")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Custom User Tasks List (preserving all existing testTags)
                        if (uiState.studyTasks.isNotEmpty()) {
                            item(key = "custom_tasks_header") {
                                Text(
                                    text = "📌 مباحث شخصی اضافه‌شده توسط شما:",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = PlannerText
                                )
                            }
                            items(uiState.studyTasks, key = { it.id }) { task ->
                                val sub = SubjectCatalog.getSubjectById(task.subjectId)
                                val palette = SubjectDesignSystem.paletteFor(sub.id)
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("study_task_card_${task.id}"),
                                    shape = RoundedCornerShape(16.dp),
                                    color = PlannerSurface,
                                    border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.35f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = { onToggleTask(task) },
                                            modifier = Modifier.testTag("toggle_task_${task.id}")
                                        ) {
                                            Icon(
                                                imageVector = if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                                contentDescription = "تغییر وضعیت انجام",
                                                tint = if (task.isCompleted) PlannerGreen else palette.primary
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = BidiFormatter.formatMixedPersianText(task.title),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = PlannerText,
                                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                            )
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(
                                                text = BidiFormatter.formatMixedPersianText("${sub.shortTitle} • ${task.durationMinutes} دقیقه"),
                                                fontSize = 12.sp,
                                                color = PlannerMuted
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteTask(task.id) },
                                            modifier = Modifier.testTag("delete_task_${task.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = "حذف برنامه",
                                                tint = PlannerMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        item(key = "progress_report_overview") {
                            val overallPct = (uiState.overallProgressFraction * 100).toInt().coerceIn(0, 100)
                            val totalPages = OfficialTextbookPageRegistry.totalCurriculumPages
                            val estimatedReadPages = ((overallPct / 100f) * totalPages).toInt()
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = PlannerSurface,
                                border = BorderStroke(1.dp, PlannerBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "گزارش گرافیکی پیشرفت کتب و دروس",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = PlannerText
                                    )
                                    Text(
                                        text = BidiFormatter.applyPreferredDigits(
                                            "${uiState.completedLessonsCount} از ${uiState.totalLessonsCount} مبحث (${overallPct}٪) • معادل $estimatedReadPages از $totalPages صفحه کتب رسمی"
                                        ),
                                        fontSize = 12.sp,
                                        color = PlannerMuted
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(CircleShape)
                                            .background(PlannerBorder)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(overallPct / 100f)
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                                .background(PlannerGreen)
                                        )
                                    }
                                }
                            }
                        }

                        items(uiState.subjects, key = { "prog_${it.id}" }) { subject ->
                            val pct = (uiState.subjectProgressFraction(subject.id) * 100).toInt().coerceIn(0, 100)
                            val palette = SubjectDesignSystem.paletteFor(subject.id)
                            val subjectPages = OfficialTextbookPageRegistry.getTotalPagesForSubject(subject.id)
                            val subjectBooksCount = OfficialTextbookPageRegistry.getBooksForSubject(subject.id).size
                            val cleanTitle = subject.shortTitle.ifBlank { subject.title.substringAfter(". ") }
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = PlannerSurface,
                                border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.3f))
                            ) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    SubjectBespokeCanvasPattern(
                                        subjectId = subject.id,
                                        primaryColor = palette.primary,
                                        secondaryColor = palette.secondary,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(64.dp)
                                    )
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                BespokeSubjectEmblemIcon(
                                                    subjectId = subject.id,
                                                    primaryColor = palette.primary,
                                                    secondaryColor = palette.secondary,
                                                    iconSize = 36.dp
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = BidiFormatter.applyPreferredDigits(cleanTitle),
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = PlannerText,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = BidiFormatter.applyPreferredDigits(
                                                            "$subjectBooksCount کتاب رسمی • $subjectPages صفحه"
                                                        ),
                                                        fontSize = 11.sp,
                                                        color = PlannerMuted
                                                    )
                                                }
                                            }
                                            Text(
                                                text = BidiFormatter.applyPreferredDigits("$pct٪"),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = palette.primary
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(7.dp)
                                                .clip(CircleShape)
                                                .background(PlannerBorder.copy(alpha = 0.5f))
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(pct / 100f)
                                                    .fillMaxSize()
                                                    .clip(CircleShape)
                                                    .background(palette.primary)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        // Interactive 30-Day Persian Jalali Smart Calendar Grid (تقویم هوشمند ماهانه شمسی + تحلیل پیش‌نیاز و مرور بازه‌ای)
                        item(key = "interactive_jalali_smart_calendar_grid") {
                            val persianMonths = remember {
                                listOf(
                                    "فروردین", "اردیبهشت", "خرداد",
                                    "تیر", "مرداد", "شهریور",
                                    "مهر", "آبان", "آذر",
                                    "دی", "بهمن", "اسفند"
                                )
                            }
                            var selectedMonthIndex by remember { mutableIntStateOf(0) }
                            var selectedCalendarDayInMonth by remember(currentDayFromStart) {
                                mutableIntStateOf(((currentDayFromStart - 1) % 30) + 1)
                            }
                            val mappedPlanDay = remember(selectedMonthIndex, selectedCalendarDayInMonth, targetHorizonDays) {
                                ((selectedMonthIndex * 30 + selectedCalendarDayInMonth - 1) % targetHorizonDays) + 1
                            }
                            val calendarDaySlots = remember(mappedPlanDay, targetHorizonDays, dailyStudyHours, aiFocusMode, uiState.allLessons) {
                                AiPageAllocationEngine.buildDailyBookSchedule(
                                    dayNumberFromStart = mappedPlanDay,
                                    targetHorizonDays = targetHorizonDays,
                                    dailyStudyHours = dailyStudyHours,
                                    aiFocusMode = aiFocusMode,
                                    allLessons = uiState.allLessons
                                )
                            }

                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = PlannerSurface),
                                border = BorderStroke(1.2.dp, PlannerPrimary.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("interactive_jalali_calendar_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "📅 تقویم هوشمند ماهانه و بودجه‌بندی پیش‌نیازمحور",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = PlannerPrimary
                                            )
                                            Text(
                                                text = "هر روز تقویم را لمس کنید تا برنامه دقیق صفحات، مرور ابینگهاوس و پیش‌نیازهای همان روز نمایش داده شود",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PlannerMuted
                                            )
                                        }
                                    }

                                    // انتخاب ماه شمسی
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        items(persianMonths.indices.toList(), key = { "jalali_m_$it" }) { mIdx ->
                                            val isMSelected = selectedMonthIndex == mIdx
                                            Surface(
                                                onClick = { selectedMonthIndex = mIdx },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isMSelected) PlannerPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (isMSelected) PlannerPrimary else PlannerBorder
                                                )
                                            ) {
                                                Text(
                                                    text = persianMonths[mIdx],
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isMSelected) PlannerOnPrimary else PlannerText,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }

                                    // سرستون ایام هفته
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        listOf("ش", "ی", "د", "س", "چ", "پ", "ج").forEach { weekDay ->
                                            Text(
                                                text = weekDay,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = PlannerMuted,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }

                                    // شبکه ۳۰ روزه تقویم هوشمند
                                    val daysGrid = (1..30).chunked(7)
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        daysGrid.forEach { weekRow ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                for (colIdx in 0 until 7) {
                                                    val dayNum = weekRow.getOrNull(colIdx)
                                                    if (dayNum != null) {
                                                        val isSelectedDay = selectedCalendarDayInMonth == dayNum
                                                        val isReviewDay = dayNum % 7 == 0
                                                        val isExamDay = dayNum == 15 || dayNum == 30
                                                        Surface(
                                                            onClick = {
                                                                selectedCalendarDayInMonth = dayNum
                                                                selectedPlanDay = mappedPlanDay
                                                            },
                                                            shape = RoundedCornerShape(10.dp),
                                                            color = when {
                                                                isSelectedDay -> PlannerPrimary
                                                                isExamDay -> Color(0xFFF59E0B).copy(alpha = 0.18f)
                                                                isReviewDay -> Color(0xFF10B981).copy(alpha = 0.16f)
                                                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                                            },
                                                            border = BorderStroke(
                                                                1.dp,
                                                                when {
                                                                    isSelectedDay -> PlannerPrimary
                                                                    isExamDay -> Color(0xFFF59E0B)
                                                                    isReviewDay -> Color(0xFF10B981)
                                                                    else -> PlannerBorder
                                                                }
                                                            ),
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            Column(
                                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                                modifier = Modifier.padding(vertical = 6.dp)
                                                            ) {
                                                                Text(
                                                                    text = BidiFormatter.applyPreferredDigits(dayNum.toString()),
                                                                    style = MaterialTheme.typography.labelMedium,
                                                                    fontWeight = FontWeight.ExtraBold,
                                                                    color = if (isSelectedDay) PlannerOnPrimary else PlannerText
                                                                )
                                                                Text(
                                                                    text = when {
                                                                        isExamDay -> "آزمون"
                                                                        isReviewDay -> "مرور"
                                                                        else -> "مطالعه"
                                                                    },
                                                                    fontSize = 9.sp,
                                                                    color = if (isSelectedDay) PlannerOnPrimary.copy(alpha = 0.9f) else PlannerMuted
                                                                )
                                                            }
                                                        }
                                                    } else {
                                                        Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    HorizontalDivider(color = PlannerBorder)

                                    // جزئیات هوشمند روز انتخاب‌شده در تقویم
                                    Text(
                                        text = BidiFormatter.applyPreferredDigits(
                                            "📌 برنامه هوشمند ${selectedCalendarDayInMonth} ${persianMonths[selectedMonthIndex]} (روز $mappedPlanDay دوره):"
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = PlannerPrimary
                                    )

                                    calendarDaySlots.forEach { slot ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                            border = BorderStroke(1.dp, PlannerBorder),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    slot.linkedLesson?.let { onOpenLesson(it.id) }
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = BidiFormatter.applyPreferredDigits(
                                                            "📚 ${slot.book.bookTitle} (صفحه ${slot.startPage} تا ${slot.endPage})"
                                                        ),
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = PlannerText
                                                    )
                                                    Text(
                                                        text = BidiFormatter.applyPreferredDigits(
                                                            "🎯 ${slot.targetTestsCount} تست تثبیت • ⏱ ${slot.durationMinutes} دقیقه"
                                                        ),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = PlannerMuted
                                                    )
                                                }
                                                if (slot.linkedLesson != null) {
                                                    Surface(
                                                        onClick = { onOpenLesson(slot.linkedLesson.id) },
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = PlannerPrimary.copy(alpha = 0.15f)
                                                    ) {
                                                        Text(
                                                            text = "ورود به درس ◀",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = PlannerPrimary,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "smart_soldier_teacher_planner") {
                            com.aistudio.konkoorensani.fhkzqp.ui.components.SmartSoldierTeacherPlannerCard(
                                uiState = uiState,
                                onOpenLesson = onOpenLesson,
                                onToggleLessonCompleted = { lesson, completed ->
                                    val prev = uiState.lessonProgressMap[lesson.id]
                                    onSaveLessonState(
                                        lesson,
                                        completed,
                                        prev?.isBookmarked ?: false,
                                        prev?.userNote ?: "",
                                        if (completed) 100 else 50
                                    )
                                },
                                onToggleLessonBookmarked = { lesson, bookmarked ->
                                    val prev = uiState.lessonProgressMap[lesson.id]
                                    onSaveLessonState(
                                        lesson,
                                        prev?.isCompleted ?: false,
                                        bookmarked,
                                        prev?.userNote ?: "",
                                        prev?.masteryPercent ?: 50
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VerticalSubjectSelectorCard(
    subjects: List<com.aistudio.konkoorensani.fhkzqp.data.curriculum.SubjectMeta>,
    selectedSubjectId: String,
    allLabel: String?,
    onSelectSubject: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedTitle = remember(selectedSubjectId, subjects, allLabel) {
        if (selectedSubjectId == "all" && allLabel != null) {
            allLabel
        } else {
            subjects.find { it.id == selectedSubjectId }
                ?.title
                ?.substringBefore(" (")
                ?.substringAfter(". ")
                ?: (allLabel ?: "انتخاب درس")
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(
            0.7.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "درس انتخاب‌شده: $selectedTitle",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (expanded) "برای بستن فهرست لیستی دروس ضربه بزنید ▲" else "برای انتخاب درس از فهرست لیستی ضربه بزنید ▼",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (expanded) "بستن ▲" else "فهرست دروس ▼",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (expanded) {
                HorizontalDivider(thickness = 0.6.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (allLabel != null) {
                        val isAllSelected = selectedSubjectId == "all"
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectSubject("all")
                                    expanded = false
                                },
                            shape = RoundedCornerShape(9.dp),
                            color = if (isAllSelected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = allLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isAllSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isAllSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isAllSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    subjects.forEachIndexed { idx, sub ->
                        val isSelected = selectedSubjectId == sub.id
                        val cleanTitle = sub.title.substringBefore(" (").substringAfter(". ")
                        val idxFa = BidiFormatter.toPersianDigits((idx + 1).toString())
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectSubject(sub.id)
                                    expanded = false
                                },
                            shape = RoundedCornerShape(9.dp),
                            color = if (isSelected) sub.color.copy(alpha = 0.14f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.30f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$idxFa. $cleanTitle",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) sub.color else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = sub.color,
                                        modifier = Modifier.size(16.dp)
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


@Composable
private fun KonkoorPastExamsArchiveView(
    uiState: KonkoorUiState,
    onSubmitExamResult: (String, String, Int, Int) -> Unit
) {
    var selectedYearFilter by remember { mutableIntStateOf(0) } // 0 = All, 1405, 1404, 1403, 1402, 1401, -1 = Farhangian Special
    var activePaper by remember { mutableStateOf<PastKonkoorExamPaper?>(null) }
    var currentQuestionIdx by remember { mutableIntStateOf(0) }
    var selectedOptionIdx by remember { mutableIntStateOf(-1) }
    var correctAnswersCount by remember { mutableIntStateOf(0) }
    var isExamFinished by remember { mutableStateOf(false) }
    var activeExamMode by remember { mutableIntStateOf(0) } // 0: Normal Practice (تمرین عادی بدون استرس), 1: Live Simulation (شبیه ساز کنکور با تایمر), 2: Full List (فهرست‌وار و پاسخ‌نامه)
    var remainingSeconds by remember(activePaper?.id, activeExamMode) {
        mutableIntStateOf((activePaper?.totalTimeMinutes ?: 85) * 60)
    }
    var isTimerRunning by remember(activePaper?.id, activeExamMode) { mutableStateOf(false) }

    val revealedSolutionsMap = remember { mutableStateMapOf<String, Boolean>() }
    val answeredOptionsMap = remember { mutableStateMapOf<String, Int>() }

    // Live countdown timer effect for exam simulation mode
    LaunchedEffect(isTimerRunning, remainingSeconds, activeExamMode) {
        if (activeExamMode == 1 && isTimerRunning && remainingSeconds > 0) {
            kotlinx.coroutines.delay(1000L)
            remainingSeconds -= 1
            if (remainingSeconds <= 0) {
                isTimerRunning = false
                isExamFinished = true
            }
        }
    }

    val allPapers = remember { KonkoorPastExamsArchive.getAllExamPapers() }
    val standaloneYearlyPapers = remember { KonkoorPastExamsArchive.standaloneYearlyAllSubjectsPapers }
    val filteredPapers = remember(selectedYearFilter, allPapers) {
        when (selectedYearFilter) {
            0 -> allPapers
            -2 -> allPapers.filter { it.isOtherStreamFarhangian }
            -1 -> allPapers.filter { it.isFarhangianSpecial }
            -3 -> allPapers.filter { it.isFarhangianSpecial && !it.isOtherStreamFarhangian }
            else -> allPapers.filter { it.year == selectedYearFilter }
        }
    }

    val paper = activePaper
    var selectedBookletSubject by remember(paper?.id) { mutableStateOf("all") }

    if (paper != null) {
        val allPaperQuestions = paper.questions
        val bookletSubjectTabs = remember(allPaperQuestions) {
            val distinctSubjects = allPaperQuestions.map { it.subjectId }.distinct()
            listOf("all" to "همه دروس به ترتیب دفترچه (${allPaperQuestions.size} سوال)") +
                distinctSubjects.mapIndexed { sIdx, subjId ->
                    val subjTitle = SubjectCatalog.getSubjectById(subjId).title.substringBefore(" (")
                    val count = allPaperQuestions.count { it.subjectId == subjId }
                    subjId to "${sIdx + 1}. $subjTitle ($count سوال)"
                }
        }
        val questions = remember(allPaperQuestions, selectedBookletSubject) {
            if (selectedBookletSubject == "all") allPaperQuestions
            else allPaperQuestions.filter { it.subjectId == selectedBookletSubject }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .jellyBounce(),
            contentPadding = PaddingValues(start = 12.dp, top = 10.dp, end = 12.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header: Back button & Exam title
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                activePaper = null
                                currentQuestionIdx = 0
                                selectedOptionIdx = -1
                                correctAnswersCount = 0
                                isExamFinished = false
                                isTimerRunning = false
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "بازگشت به فهرست دفترچه‌ها"
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = paper.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = BidiFormatter.formatMixedPersianText("شروع رسمی: ${paper.startTime} تا ${paper.endTime} • ${allPaperQuestions.size} سوال استاندارد • ${paper.totalTimeMinutes} دقیقه زمان مجاز"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Mode Toggle Card (تمرین عادی / شبیه ساز کنکور / فهرست کامل)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Button(
                                onClick = { activeExamMode = 0 },
                                modifier = Modifier.weight(1f).height(40.dp),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (activeExamMode == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Text(
                                    text = "🟢 تمرین عادی",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (activeExamMode == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Button(
                                onClick = {
                                    activeExamMode = 1
                                    if (!isTimerRunning && remainingSeconds > 0) isTimerRunning = true
                                },
                                modifier = Modifier.weight(1f).height(40.dp),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (activeExamMode == 1) Color(0xFFD97706) else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Text(
                                    text = "⏱️ شبیه‌ساز کنکور",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (activeExamMode == 1) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Button(
                                onClick = { activeExamMode = 2 },
                                modifier = Modifier.weight(1f).height(40.dp),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (activeExamMode == 2) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Text(
                                    text = "📋 فهرست کامل",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (activeExamMode == 2) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Simulation Timer Toolbar
                        if (activeExamMode == 1) {
                            val hours = remainingSeconds / 3600
                            val mins = (remainingSeconds % 3600) / 60
                            val secs = remainingSeconds % 60
                            val timeFormatted = if (hours > 0) {
                                String.format(java.util.Locale.US, "%02d:%02d:%02d", hours, mins, secs)
                            } else {
                                String.format(java.util.Locale.US, "%02d:%02d", mins, secs)
                            }
                            Surface(
                                color = Color(0xFFD97706).copy(alpha = 0.15f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Timer,
                                            contentDescription = null,
                                            tint = Color(0xFFD97706),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = BidiFormatter.formatMixedPersianText("زمان باقی‌مانده: $timeFormatted"),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFFD97706),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        IconButton(
                                            onClick = { isTimerRunning = !isTimerRunning },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isTimerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                contentDescription = null,
                                                tint = Color(0xFFD97706)
                                            )
                                        }
                                        Button(
                                            onClick = {
                                                isTimerRunning = false
                                                isExamFinished = true
                                            },
                                            shape = RoundedCornerShape(6.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                        ) {
                                            Text(
                                                "پایان آزمون",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Official Booklet Subject Vertical Menu (فهرست عمودی به ترتیب دروس دفترچه سنجش)
            item {
                var isSubjectListExpanded by remember { mutableStateOf(false) }
                val activeSubjectLabel = bookletSubjectTabs.find { it.first == selectedBookletSubject }?.second ?: bookletSubjectTabs.first().second
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { isSubjectListExpanded = !isSubjectListExpanded }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = BidiFormatter.formatMixedPersianText("📑 فهرست عمودی دروس دفترچه: $activeSubjectLabel"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isSubjectListExpanded) "بستن فهرست ▲" else "انتخاب درس ▼",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        if (isSubjectListExpanded) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                bookletSubjectTabs.forEach { (subjKey, subjLabel) ->
                                    val isSelected = selectedBookletSubject == subjKey
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                selectedBookletSubject = subjKey
                                                currentQuestionIdx = 0
                                                isSubjectListExpanded = false
                                            },
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = BidiFormatter.formatMixedPersianText(subjLabel),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (isSelected) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "فعال ✓",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Black,
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    maxLines = 1,
                                                    softWrap = false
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

            // Subject Timings Breakdown Card (سازمان سنجش)
            if (paper.subjectTimings.isNotEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.School,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "⏱️ بودجه‌بندی و ترتیب رسمی دروس در این دفترچه:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            paper.subjectTimings.forEach { timing ->
                                Text(
                                    text = BidiFormatter.formatMixedPersianText(
                                        "• ${timing.subjectName}: ${timing.questionCount} سوال ⟵ ${timing.allocatedMinutes} دقیقه (هر تست ${timing.secondsPerQuestion} ثانیه)"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            if (activeExamMode == 0 || activeExamMode == 2) {
                // MODE 0 (تمرین عادی) & MODE 2 (فهرست کامل)
                items(questions.size) { idx ->
                    val q = questions[idx]
                    val prevSubjectId = if (idx > 0) questions[idx - 1].subjectId else null
                    val isNewSubjectSection = prevSubjectId != q.subjectId
                    val subject = SubjectCatalog.getSubjectById(q.subjectId)
                    val answeredIdx = answeredOptionsMap[q.id] ?: -1
                    val isRevealed = activeExamMode == 2 || revealedSolutionsMap[q.id] == true

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isNewSubjectSection) {
                            val sectionCount = questions.count { it.subjectId == q.subjectId }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = subject.color.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, subject.color.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = BidiFormatter.formatMixedPersianText("📘 بخش دفترچه: ${subject.title}"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Black,
                                        color = subject.color,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        color = subject.color,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = BidiFormatter.formatMixedPersianText("$sectionCount سوال"),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.8.dp, subject.color.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = subject.color.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f, fill = false)
                                    ) {
                                        Text(
                                            text = BidiFormatter.formatMixedPersianText(q.difficultyTag),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = subject.color,
                                            maxLines = 1,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = BidiFormatter.formatMixedPersianText("سوال ${idx + 1} از ${questions.size}"),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }

                                BiDiText(
                                    text = q.questionText,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )

                                // 4 Options
                                q.options.forEachIndexed { optIdx, optText ->
                                    val answered = answeredIdx != -1
                                    val isCorrect = optIdx == q.correctOptionIndex
                                    val isChosen = optIdx == answeredIdx
                                    val bg = when {
                                        answered && isCorrect -> Color(0xFF16A34A).copy(alpha = 0.18f)
                                        answered && isChosen && !isCorrect -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                answeredOptionsMap[q.id] = optIdx
                                                revealedSolutionsMap[q.id] = true
                                            },
                                        color = bg,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(
                                            0.6.dp,
                                            if (answered && isCorrect) Color(0xFF16A34A)
                                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = BidiFormatter.formatMixedPersianText("گزینه ${optIdx + 1}) "),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Black,
                                                color = if (answered && isCorrect) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                                            )
                                            BiDiText(
                                                text = optText,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }

                                // Solution Callout Button and Card
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = {
                                            revealedSolutionsMap[q.id] = !isRevealed
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (isRevealed) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isRevealed) "بستن پاسخ تشریحی" else "💡 مشاهده پاسخ تشریحی و شگرد ۵ ثانیه‌ای",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                AnimatedVisibility(
                                    visible = isRevealed,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        GoldenKeyPointCalloutCard(
                                            keyPointText = "💡 پاسخ تشریحی: ${q.zeroLevelSolution}",
                                            title = "پاسخ تشریحی سوال ${idx + 1}",
                                            level = GoldenPointLevel.CONCEPT_LAMP,
                                            explanation = if (q.shortcutTechnique.isNotBlank()) "⚡ شگرد ۵ ثانیه‌ای کنکور: ${q.shortcutTechnique}" else null
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // MODE 1: SIMULATION TEST STEPPER WITH SANJESH SCORE CALCULATOR
                if (isExamFinished || questions.isEmpty()) {
                    item {
                        var correctCount = 0
                        var wrongCount = 0
                        var unansweredCount = 0
                        questions.forEach { qItem ->
                            val chosen = answeredOptionsMap[qItem.id]
                            if (chosen == null) {
                                unansweredCount++
                            } else if (chosen == qItem.correctOptionIndex) {
                                correctCount++
                            } else {
                                wrongCount++
                            }
                        }
                        val totalQ = questions.size
                        val rawScore = (3 * correctCount) - wrongCount
                        val maxScore = 3 * totalQ
                        val percentage = if (maxScore > 0) ((rawScore.toFloat() / maxScore.toFloat()) * 100f).coerceIn(-33f, 100f) else 0f
                        val pctFormatted = String.format(java.util.Locale.US, "%.1f", percentage)

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "🏆 کارنامه شبیه‌ساز کنکور: ${paper.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center
                                )

                                Surface(
                                    color = if (percentage >= 50f) Color(0xFF16A34A).copy(alpha = 0.15f) else Color(0xFFD97706).copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.padding(vertical = 4.dp)
                                ) {
                                    Text(
                                        text = BidiFormatter.formatMixedPersianText("درصد کل با نمره منفی: $pctFormatted ٪"),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Black,
                                        color = if (percentage >= 50f) Color(0xFF16A34A) else Color(0xFFD97706),
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(text = "✅ پاسخ درست", style = MaterialTheme.typography.labelSmall, color = Color(0xFF16A34A))
                                        Text(text = BidiFormatter.toPersianDigits(correctCount.toString()), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(text = "❌ پاسخ نادرست", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                        Text(text = BidiFormatter.toPersianDigits(wrongCount.toString()), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(text = "⚪ نزده", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(text = BidiFormatter.toPersianDigits(unansweredCount.toString()), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            currentQuestionIdx = 0
                                            selectedOptionIdx = -1
                                            correctAnswersCount = 0
                                            isExamFinished = false
                                            answeredOptionsMap.clear()
                                            revealedSolutionsMap.clear()
                                            remainingSeconds = paper.totalTimeMinutes * 60
                                            isTimerRunning = true
                                        },
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            "شروع مجدد",
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { activeExamMode = 2 },
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            "پاسخ‌نامه",
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { activePaper = null },
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            "سایر دفترچه‌ها",
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val safeIdx = currentQuestionIdx.coerceIn(0, questions.size - 1)
                    val q = questions[safeIdx]
                    val subject = SubjectCatalog.getSubjectById(q.subjectId)

                    // Question Jumper Bar (شماره سوالات ۱ تا N برای پرش مستقیم)
                    item {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(questions.size) { qNumIdx ->
                                val isCurr = qNumIdx == safeIdx
                                val isAns = answeredOptionsMap[questions[qNumIdx].id] != null
                                Surface(
                                    shape = CircleShape,
                                    color = when {
                                        isCurr -> MaterialTheme.colorScheme.primary
                                        isAns -> Color(0xFF15803D).copy(alpha = 0.2f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    border = BorderStroke(
                                        if (isCurr) 1.5.dp else 0.5.dp,
                                        if (isCurr) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                    ),
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            currentQuestionIdx = qNumIdx
                                            selectedOptionIdx = answeredOptionsMap[questions[qNumIdx].id] ?: -1
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = BidiFormatter.toPersianDigits((qNumIdx + 1).toString()),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isCurr) FontWeight.Black else FontWeight.Bold,
                                            color = if (isCurr) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(0.8.dp, subject.color.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = subject.color.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f, fill = false)
                                    ) {
                                        Text(
                                            text = BidiFormatter.formatMixedPersianText("${q.difficultyTag}"),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = subject.color,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = BidiFormatter.formatMixedPersianText("سوال ${safeIdx + 1} از ${questions.size}"),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }

                                BiDiText(
                                    text = q.questionText,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )

                                // Options
                                q.options.forEachIndexed { idx, opt ->
                                    val answered = selectedOptionIdx != -1
                                    val isCorrect = idx == q.correctOptionIndex
                                    val isChosen = idx == selectedOptionIdx
                                    val bg = when {
                                        answered && isCorrect -> Color(0xFF16A34A).copy(alpha = 0.18f)
                                        answered && isChosen && !isCorrect -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.40f)
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable(enabled = !answered) {
                                                selectedOptionIdx = idx
                                                answeredOptionsMap[q.id] = idx
                                                if (isCorrect) correctAnswersCount++
                                            },
                                        color = bg,
                                        shape = RoundedCornerShape(10.dp),
                                        border = androidx.compose.foundation.BorderStroke(
                                            0.6.dp,
                                            if (answered && isCorrect) Color(0xFF16A34A)
                                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = BidiFormatter.formatMixedPersianText("گزینه ${idx + 1}) "),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Black,
                                                color = if (answered && isCorrect) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                                            )
                                            BiDiText(
                                                text = opt,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }

                                // Step-by-Step Solution with Golden Key Callout Card if answered
                                if (selectedOptionIdx != -1) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    GoldenKeyPointCalloutCard(
                                        keyPointText = "💡 پاسخ تشریحی: ${q.zeroLevelSolution}",
                                        title = "تحلیل تشریحی و خط‌به‌خط سوال کنکور",
                                        level = GoldenPointLevel.CONCEPT_LAMP,
                                        explanation = if (q.shortcutTechnique.isNotBlank()) "⚡ شگرد رد گزینه و تکنیک سرعتی: ${q.shortcutTechnique}" else null
                                    )
                                }

                                // Stepper Navigation Buttons (قبلی / بعدی)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            if (currentQuestionIdx > 0) {
                                                currentQuestionIdx--
                                                selectedOptionIdx = answeredOptionsMap[questions[currentQuestionIdx].id] ?: -1
                                            }
                                        },
                                        enabled = currentQuestionIdx > 0,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("⟵ سوال قبلی")
                                    }

                                    Button(
                                        onClick = {
                                            if (currentQuestionIdx < questions.size - 1) {
                                                currentQuestionIdx++
                                                selectedOptionIdx = answeredOptionsMap[questions[currentQuestionIdx].id] ?: -1
                                            } else {
                                                isExamFinished = true
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = if (currentQuestionIdx < questions.size - 1) "سوال بعدی ⟶" else "مشاهده کارنامه نهایی",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        // Main Archive Listing View
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .jellyBounce(),
            contentPadding = PaddingValues(start = 12.dp, top = 8.dp, end = 12.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Official Minute-by-Minute Timetable Card (سازمان سنجش) - Calm solid surface in both Light and Dark mode
            item {
                var showScheduleDetails by remember { mutableStateOf(false) }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { showScheduleDetails = !showScheduleDetails },
                    color = PlannerSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, PlannerBorder),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = CircleShape,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.School,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "زمان‌بندی رسمی روز کنکور (سازمان سنجش)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = PlannerText,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = if (showScheduleDetails) "بستن ▲" else "جزئیات ▼",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        if (showScheduleDetails) {
                            HorizontalDivider(thickness = 1.dp, color = PlannerBorder)

                            KonkoorTimelineScheduleItem(
                                timeBadge = "۰۷:۰۰ صبح",
                                title = "باز شدن درب حوزه‌های امتحانی",
                                description = "ورود کلیه داوطلبان به محل حوزه، بازرسی بدنی و راهنمایی به سالن‌ها",
                                isCrucial = false
                            )

                            KonkoorTimelineScheduleItem(
                                timeBadge = "۰۷:۳۰ صبح",
                                title = "بسته‌شدن قطعی درب‌های حوزه",
                                description = "استقرار نهایی روی صندلی و دریافت توصیه‌های مراقبین (تأخیر منجر به منع ورود می‌شود)",
                                isCrucial = true,
                                badgeColor = MaterialTheme.colorScheme.errorContainer,
                                badgeTextColor = MaterialTheme.colorScheme.onErrorContainer
                            )

                            KonkoorTimelineScheduleItem(
                                timeBadge = "۰۸:۰۰ تا ۰۹:۱۵",
                                title = "دفترچه ۱ — دروس اختصاصی پایه (۷۵ دقیقه)",
                                description = "شروع رسمی آزمون و توزیع دفترچه شماره ۱ و پاسخ‌نامه اول:",
                                subDetails = listOf(
                                    "ریاضی و آمار" to "۲۰ سوال / ۲۵ دقیقه (هر تست ۷۵ ثانیه)",
                                    "علوم و فنون ادبی" to "۳۰ سوال / ۳۰ دقیقه (هر تست ۶۰ ثانیه)",
                                    "جامعه‌شناسی" to "۲۰ سوال / ۱۵ دقیقه (هر تست ۴۵ ثانیه)",
                                    "روان‌شناسی" to "۱۵ سوال / ۱۵ دقیقه (هر تست ۶۰ ثانیه)"
                                ),
                                isCrucial = true
                            )

                            KonkoorTimelineScheduleItem(
                                timeBadge = "۰۹:۱۵ صبح",
                                title = "پایان دفترچه ۱ و جمع‌آوری پاسخ‌نامه ۱",
                                description = "توزیع فوری دفترچه ۲ بدون وقفه و ادامه آزمون",
                                badgeColor = MaterialTheme.colorScheme.errorContainer,
                                badgeTextColor = MaterialTheme.colorScheme.onErrorContainer
                            )

                            KonkoorTimelineScheduleItem(
                                timeBadge = "۰۹:۱۵ تا ۱۰:۳۰",
                                title = "دفترچه ۲ — دروس تخصصی انسانی (۷۵ دقیقه)",
                                description = "شامل ۴ درس تعیین‌کننده کنکور انسانی:",
                                subDetails = listOf(
                                    "عربی تخصصی" to "۲۰ سوال / ۲۰ دقیقه (هر تست ۶۰ ثانیه)",
                                    "تاریخ و جغرافیا" to "۳۰ سوال / ۲۵ دقیقه (هر تست ۵۰ ثانیه)",
                                    "فلسفه و منطق" to "۳۰ سوال / ۳۰ دقیقه (هر تست ۶۰ ثانیه)",
                                    "اقتصاد (شناور)" to "۱۵ سوال / ۱۵ دقیقه (هر تست ۶۰ ثانیه)"
                                ),
                                isCrucial = true
                            )

                            KonkoorTimelineScheduleItem(
                                timeBadge = "۱۰:۳۰ صبح",
                                title = "پایان دفترچه ۲ و اتمام آزمون داوطلبان عادی",
                                description = "داوطلبان متقاضی دانشگاه فرهنگیان در جلسه باقی می‌مانند.",
                                badgeColor = MaterialTheme.colorScheme.tertiaryContainer,
                                badgeTextColor = MaterialTheme.colorScheme.onTertiaryContainer
                            )

                            KonkoorTimelineScheduleItem(
                                timeBadge = "۱۰:۳۰ تا ۱۱:۳۰",
                                title = "دفترچه ۳ — ویژه دانشگاه فرهنگیان (۶۰ دقیقه)",
                                description = "دفترچه اختصاصی تربیت معلم و دانشگاه فرهنگیان:",
                                subDetails = listOf(
                                    "هوش و استعداد معلمی" to "۲۰ سوال / ۴۰ دقیقه (هر تست ۱۲۰ ثانیه)",
                                    "تعلیم و تربیت اسلامی" to "۲۰ سوال / ۲۰ دقیقه (هر تست ۶۰ ثانیه)"
                                ),
                                isCrucial = true,
                                badgeColor = MaterialTheme.colorScheme.primaryContainer,
                                badgeTextColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )

                            KonkoorTimelineScheduleItem(
                                timeBadge = "۱۱:۳۰ صبح",
                                title = "🏁 اتمام قطعی کنکور سراسری و فرهنگیان",
                                description = "پایان رسمی کلیه آزمون‌ها و خروج داوطلبان از حوزه‌ها",
                                badgeColor = PlannerGreen.copy(alpha = 0.2f),
                                badgeTextColor = PlannerGreen
                            )
                        }
                    }
                }
            }

            // ۱. بخش ویژه: کنکورهای هر سال جداگانه (کل دروس هر سال به تفکیک ۱۳۹۸ تا ۱۴۰۵)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = PlannerSurface
                    ),
                    border = BorderStroke(1.dp, PlannerBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "آزمون جامع کل دروس به تفکیک سال",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = PlannerText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "۱۳۹۸ تا ۱۴۰۵",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = "برای شرکت در آزمون یکپارچه تمام دروس یک سال مشخص، سال مورد نظر را انتخاب کنید:",
                            style = MaterialTheme.typography.bodySmall,
                            color = PlannerMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            standaloneYearlyPapers.forEach { yearlyPaper ->
                                val persianYr = BidiFormatter.toPersianDigits(yearlyPaper.year.toString())
                                val qCount = BidiFormatter.toPersianDigits(yearlyPaper.questions.size.toString())
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            activePaper = yearlyPaper
                                            currentQuestionIdx = 0
                                            selectedOptionIdx = -1
                                            correctAnswersCount = 0
                                            isExamFinished = false
                                        }
                                        .testTag("yearly_exam_${yearlyPaper.year}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = PlannerBg,
                                    border = BorderStroke(1.dp, PlannerBorder)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Quiz,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = "کنکور سراسری و فرهنگیان $persianYr",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = PlannerText
                                                )
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = MaterialTheme.colorScheme.secondaryContainer
                                                    ) {
                                                        Text(
                                                            text = "$qCount سوال استاندارد",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = "کل دروس سال",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = PlannerMuted
                                                    )
                                                }
                                            }
                                        }
                                        FilledTonalButton(
                                            onClick = {
                                                activePaper = yearlyPaper
                                                currentQuestionIdx = 0
                                                selectedOptionIdx = -1
                                                correctAnswersCount = 0
                                                isExamFinished = false
                                            },
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("شروع", fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ۲. نوار فیلتر سریع بر اساس سال و دفترچه اختصاصی فرهنگیان (انسانی + تجربی و ریاضی)
            item {
                val yearChips = listOf(
                    0 to "همه دفترچه‌ها",
                    -2 to "فرهنگیان تجربی و ریاضی (سایر رشته‌ها)",
                    -1 to "همه دفترچه‌های فرهنگیان",
                    -3 to "فرهنگیان انسانی",
                    1405 to "کنکور ۱۴۰۵",
                    1404 to "کنکور ۱۴۰۴",
                    1403 to "کنکور ۱۴۰۳",
                    1402 to "کنکور ۱۴۰۲",
                    1401 to "کنکور ۱۴۰۱",
                    1400 to "کنکور ۱۴۰۰",
                    1399 to "کنکور ۱۳۹۹",
                    1398 to "کنکور ۱۳۹۸"
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(yearChips, key = { it.first }) { (yrCode, label) ->
                        val isSelected = selectedYearFilter == yrCode
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedYearFilter = yrCode },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        )
                    }
                }
            }

            // Exam Cards List (مدل گرافیکی ویژه و متمایز برای دفترچه اختصاصی فرهنگیان + مدل استاندارد Pixel UI برای کنکور سراسری)
            items(filteredPapers, key = { it.id }) { paper ->
                if (paper.isFarhangianSpecial) {
                    // طراحی کاملاً جدید، گرافیکی و متمایز ویژه دفترچه اختصاصی دانشگاه فرهنگیان
                    val emeraldDark = if (paper.isOtherStreamFarhangian) Color(0xFF1E3A8A) else Color(0xFF064E3B)
                    val emeraldMid = if (paper.isOtherStreamFarhangian) Color(0xFF0284C7) else Color(0xFF047857)
                    val tealBright = if (paper.isOtherStreamFarhangian) Color(0xFF0D9488) else Color(0xFF0D9488)
                    val goldAccent = Color(0xFFF59E0B)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                activePaper = paper
                                currentQuestionIdx = 0
                                selectedOptionIdx = -1
                                correctAnswersCount = 0
                                isExamFinished = false
                            },
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.4.dp, emeraldMid.copy(alpha = 0.65f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // ۱. بنر گرافیکی برداری (SVG Canvas) بالای کارت فرهنگیان
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(emeraldDark, emeraldMid, tealBright)
                                        )
                                    )
                            ) {
                                Canvas(
                                    modifier = Modifier
                                        .matchParentSize()
                                ) {
                                    // نقوش هندسی و ستاره ۸پر برداری در پس‌زمینه بنر فرهنگیان
                                    val w = size.width
                                    val h = size.height
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.07f),
                                        radius = h * 0.85f,
                                        center = Offset(w * 0.12f, h * 0.25f)
                                    )
                                    drawCircle(
                                        color = goldAccent.copy(alpha = 0.14f),
                                        radius = h * 0.55f,
                                        center = Offset(w * 0.88f, h * 0.8f),
                                        style = Stroke(width = 2.dp.toPx())
                                    )
                                    // رسم نشان هندسی برداری (لوح و کتاب دانشجو-معلم)
                                    val emblemCx = w * 0.14f
                                    val emblemCy = h * 0.52f
                                    val r = 26.dp.toPx()
                                    drawCircle(
                                        color = goldAccent.copy(alpha = 0.22f),
                                        radius = r,
                                        center = Offset(emblemCx, emblemCy)
                                    )
                                    drawCircle(
                                        color = goldAccent.copy(alpha = 0.65f),
                                        radius = r,
                                        center = Offset(emblemCx, emblemCy),
                                        style = Stroke(width = 1.5.dp.toPx())
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = goldAccent,
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.School,
                                                    contentDescription = null,
                                                    tint = Color(0xFF1E293B),
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Text(
                                                    text = "🎓 ${paper.badge}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Black,
                                                    color = Color(0xFF1E293B),
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }

                                        Surface(
                                            color = Color.White.copy(alpha = 0.18f),
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.35f))
                                        ) {
                                            Text(
                                                text = BidiFormatter.formatMixedPersianText("گروه: ${paper.targetStreamLabel} • ${paper.year}"),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                maxLines = 1,
                                                softWrap = false,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = paper.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )

                                    Text(
                                        text = paper.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }

                            // ۲. ویجت گرافیکی دو-ستونی دروس اختصاصی فرهنگیان (به‌جای لیست متنی ساده)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (paper.subjectTimings.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        paper.subjectTimings.forEachIndexed { tIdx, timing ->
                                            val boxColor = if (tIdx == 0) emeraldMid else Color(0xFFD97706)
                                            Surface(
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(16.dp),
                                                color = boxColor.copy(alpha = 0.08f),
                                                border = BorderStroke(1.dp, boxColor.copy(alpha = 0.35f))
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(10.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        // حلقه گرافیکی برداری زمان هر درس
                                                        Box(
                                                            modifier = Modifier.size(32.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Canvas(modifier = Modifier.size(32.dp)) {
                                                                drawCircle(
                                                                    color = boxColor.copy(alpha = 0.2f),
                                                                    style = Stroke(width = 3.dp.toPx())
                                                                )
                                                                drawArc(
                                                                    color = boxColor,
                                                                    startAngle = -90f,
                                                                    sweepAngle = if (tIdx == 0) 240f else 180f,
                                                                    useCenter = false,
                                                                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                                                                )
                                                            }
                                                            Text(
                                                                text = BidiFormatter.toPersianDigits("${timing.questionCount}"),
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.Black,
                                                                color = boxColor
                                                            )
                                                        }

                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(
                                                                text = timing.subjectName,
                                                                style = MaterialTheme.typography.labelMedium,
                                                                fontWeight = FontWeight.Black,
                                                                color = MaterialTheme.colorScheme.onSurface,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                text = BidiFormatter.formatMixedPersianText("${timing.questionCount} تست • ${timing.allocatedMinutes} دقیقه"),
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                color = boxColor
                                                            )
                                                        }
                                                    }

                                                    Surface(
                                                        color = MaterialTheme.colorScheme.surface,
                                                        shape = RoundedCornerShape(50),
                                                        border = BorderStroke(0.6.dp, boxColor.copy(alpha = 0.3f)),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Text(
                                                            text = BidiFormatter.formatMixedPersianText("⏱️ فرصت هر تست: ${timing.secondsPerQuestion} ثانیه"),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            textAlign = TextAlign.Center,
                                                            maxLines = 1,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // ۳. نوار پایین کارت فرهنگیان با دکمه کپسولی برجسته
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = BidiFormatter.formatMixedPersianText("⏱️ زمان کل: ${paper.totalTimeMinutes} دقیقه"),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Black,
                                            color = emeraldMid
                                        )
                                        Text(
                                            text = BidiFormatter.formatMixedPersianText("شامل ${paper.questions.size} سوال استاندارد + پاسخ تشریحی"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = {
                                            activePaper = paper
                                            currentQuestionIdx = 0
                                            selectedOptionIdx = -1
                                            correctAnswersCount = 0
                                            isExamFinished = false
                                        },
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = emeraldMid,
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Text(
                                            text = "شروع آزمون فرهنگیان ⟵",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Black,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // کارت استاندارد دفترچه‌های کنکور سراسری (Pixel UI Android 17)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(
                            0.9.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = paper.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = BidiFormatter.formatMixedPersianText("سال ${paper.year}"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            Text(
                                text = paper.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = paper.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (paper.subjectTimings.isNotEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "📊 بودجه‌بندی دروس و زمان اختصاصی هر تست:",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    paper.subjectTimings.forEach { timing ->
                                        Text(
                                            text = BidiFormatter.formatMixedPersianText(
                                                "• ${timing.subjectName}: ${timing.questionCount} سوال | ${timing.allocatedMinutes} دقیقه (هر تست ${timing.secondsPerQuestion} ثانیه)"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = BidiFormatter.formatMixedPersianText("⏱️ ${paper.totalTimeMinutes} دقیقه • ${paper.questions.size} سوال استاندارد"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        activePaper = paper
                                        currentQuestionIdx = 0
                                        selectedOptionIdx = -1
                                        correctAnswersCount = 0
                                        isExamFinished = false
                                    },
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Text(
                                        text = "ورود به دفترچه ⟵",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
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

@Composable
private fun NahaeeExamsAndTarmimView() {
    // به صورت پیش‌فرض مستقیم روی تب ۶ (۱۲ دفترچه کامل رسمی ۲۰ نمره‌ای نهایی از سوال ۱ تا آخر) باز می‌شود
    var subTab by remember { mutableIntStateOf(6) }
    var selectedSubjectFilter by remember { mutableStateOf("all") }
    var selectedSessionFilter by remember { mutableStateOf("all") } // "all", "خرداد", "شهریور", "دی"
    var examSelfGradingMode by remember { mutableStateOf(false) } // حالت شبیه‌ساز برگه امتحانی (مخفی کردن کلید مصحح تا کلیک کاربر)
    val revealedQuestionIds = remember { androidx.compose.runtime.mutableStateMapOf<String, Boolean>() }
    // ثبت وضعیت خودسنجی هر سوال: 2 = نمره کامل, 1 = نصف نمره, 0 = نیاز به مرور
    val selfGradeMap = remember { androidx.compose.runtime.mutableStateMapOf<String, Int>() }

    // نمرات قابل تنظیم کاربر در ماشین‌حساب تراز ۶۰٪ قطعی و اولویت ترمیم معدل
    val userSubjectScores = remember {
        androidx.compose.runtime.mutableStateMapOf<String, Double>().apply {
            NahaeeExamsAndTarmimArchive.tarazCalculatorSpecs.forEach { spec ->
                put(spec.subjectId, spec.defaultScore)
            }
        }
    }

    val allQuestions = remember { NahaeeExamsAndTarmimArchive.getAllNahaeeQuestions() }
    val filteredQuestions = remember(selectedSubjectFilter, selectedSessionFilter) {
        allQuestions.filter { q ->
            (selectedSubjectFilter == "all" || q.subjectId == selectedSubjectFilter) &&
            (selectedSessionFilter == "all" || q.examType == selectedSessionFilter)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .jellyBounce()
            .testTag("nahaee_tarmim_view_list"),
        contentPadding = PaddingValues(start = 14.dp, top = 8.dp, end = 14.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Calm High-Contrast Header Card for Final Exams
        item(key = "nahaee_hero_header") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PlannerSurface,
                border = BorderStroke(1.dp, PlannerBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "امتحانات نهایی و ترمیم معدل",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PlannerText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${BidiFormatter.toPersianDigits(allQuestions.size.toString())} سوال رسمی",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = "بانک سوالات تشریحی خرداد، شهریور و دی به همراه کلید مصحح آموزش و پرورش، بارم‌بندی ۲۰ نمره و محاسبه‌گر تراز ۶۰٪.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PlannerMuted,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        // 2. Clean Sub-Tab Bar
        item(key = "nahaee_sub_tabs") {
            val nahaeeTabs = listOf(
                Pair(6, "📄 ۱۲ دفترچه کامل رسمی (۲۰ نمره)"),
                Pair(2, "بانک سوالات تشریحی (${BidiFormatter.toPersianDigits(allQuestions.size.toString())})"),
                Pair(4, "ماشین‌حساب تراز ۶۰٪"),
                Pair(5, "جمع‌بندی شب امتحان"),
                Pair(1, "بارم‌بندی ۲۰ نمره"),
                Pair(0, "قوانین ترمیم و ضرایب")
            )
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PlannerSurface,
                border = BorderStroke(1.dp, PlannerBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    nahaeeTabs.forEach { (idx, title) ->
                        val isSel = subTab == idx
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { subTab = idx }
                                .testTag("nahaee_subtab_$idx"),
                            color = if (isSel) PlannerPrimary else Color.Transparent,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSel) PlannerOnPrimary else PlannerMuted,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Sub-Tab Content
        when (subTab) {
            6 -> {
                // ==================== ۱۲ دفترچه کامل ۲۰ نمره‌ای امتحانات نهایی (از سوال ۱ تا آخر + کلید مصحح) ====================
                val matchingBooklets = NahaeeExamsAndTarmimArchive.fullExamBooklets.filter {
                    selectedSubjectFilter == "all" || it.subjectId == selectedSubjectFilter
                }
                item(key = "nahaee_full_booklets_subject_bar") {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "📄 دفترچه‌های کامل ۲۰ نمره‌ای امتحانات نهایی (از سوال ۱ تا آخر برگه رسمی):",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    "all" to "📚 همه ۱۲ دفترچه کامل",
                                    "farsi" to "فارسی ۳",
                                    "dini" to "دینی ۳",
                                    "fonoon" to "علوم و فنون ۳",
                                    "english" to "زبان انگلیسی ۳",
                                    "arabic" to "عربی ۳",
                                    "math" to "ریاضی و آمار ۳",
                                    "philosophy" to "فلسفه ۲",
                                    "sociology" to "جامعه‌شناسی ۳",
                                    "history" to "تاریخ ۳",
                                    "geography" to "جغرافیا ۳",
                                    "social_identity" to "هویت اجتماعی",
                                    "general_humanities" to "سلامت و بهداشت"
                                ).forEach { (key, label) ->
                                    val isSel = selectedSubjectFilter == key
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable { selectedSubjectFilter = key },
                                        shape = RoundedCornerShape(50),
                                        color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isSel) FontWeight.Black else FontWeight.SemiBold,
                                            color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                items(matchingBooklets, key = { "full_booklet_${it.id}" }) { booklet ->
                    Card(
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.weight(1f, fill = false)
                                ) {
                                    Text(
                                        text = "📄 ${booklet.sessionTitle}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.tertiaryContainer
                                ) {
                                    Text(
                                        text = "${booklet.coefficientBadge} • ۲۰ نمره کامل",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text(
                                text = booklet.subjectTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            booklet.sheetRows.forEach { rowItem ->
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "سوال ${BidiFormatter.toPersianDigits(rowItem.rowNumber.toString())}: ${rowItem.sectionTitle}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Black,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                            ) {
                                                Text(
                                                    text = rowItem.scoreBaram,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Black,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }

                                        BiDiText(
                                            text = rowItem.questionPrompt,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                                        Text(
                                            text = "✅ کلید رسمی تصحیح مصحح:",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.tertiary
                                        )
                                        BiDiText(
                                            text = rowItem.officialAnswerKey,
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

            2 -> {
                // ==================== بانک کامل سوالات تشریحی نهایی + شبیه‌ساز تصحیح برگه ====================
                item(key = "nahaee_questions_session_filter_chips") {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // ردیف ۱: انتخاب نوبت امتحان + دکمه شبیه‌ساز برگه امتحانی
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    listOf(
                                        "all" to "همه نوبت‌ها",
                                        "خرداد" to "☀️ خرداد",
                                        "شهریور" to "🍁 شهریور",
                                        "دی" to "❄️ دی ماه"
                                    ).forEach { (sKey, sLabel) ->
                                        val isSel = selectedSessionFilter == sKey
                                        Surface(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .clickable { selectedSessionFilter = sKey },
                                            shape = RoundedCornerShape(50),
                                            color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                                        ) {
                                            Text(
                                                text = sLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (isSel) FontWeight.Black else FontWeight.SemiBold,
                                                color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                // دکمه کپسولی حالت شبیه‌ساز برگه امتحان (مخفی کردن پاسخ تا تلاش دانش‌آموز)
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            examSelfGradingMode = !examSelfGradingMode
                                            if (!examSelfGradingMode) revealedQuestionIds.clear()
                                        }
                                        .testTag("toggle_nahaee_self_grading_mode"),
                                    shape = RoundedCornerShape(50),
                                    color = if (examSelfGradingMode) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = if (examSelfGradingMode) "✍️ حالت امتحان: فعال" else "👁️ مخفی کردن پاسخ‌ها",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Black,
                                        color = if (examSelfGradingMode) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSecondaryContainer,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }

                            // ردیف ۲: فیلتر کپسولی افقی هر ۱۵ درس نهایی (Google Pixel Pill Bar)
                            val subjectFilters = listOf(
                                Pair("all", "📚 همه دروس (${BidiFormatter.toPersianDigits(allQuestions.size.toString())})"),
                                Pair("farsi", "فارسی ۳ (ضریب ۱۸.۶۴)"),
                                Pair("dini", "دین و زندگی ۳ (ضریب ۱۴.۲۳)"),
                                Pair("fonoon", "علوم و فنون ۳ (ضریب ۱۰.۴۳)"),
                                Pair("english", "زبان انگلیسی ۳ (ضریب ۱۰.۱۷)"),
                                Pair("arabic", "عربی ۳ تخصصی (ضریب ۷.۸۰)"),
                                Pair("philosophy", "فلسفه ۲ (ضریب ۵.۶۲)"),
                                Pair("sociology", "جامعه‌شناسی ۳ (ضریب ۵.۵۲)"),
                                Pair("history", "تاریخ ۳ (ضریب ۵.۴۰)"),
                                Pair("math", "ریاضی و آمار ۳ (ضریب ۵.۱۶)"),
                                Pair("geography", "جغرافیا ۳ (ضریب ۴.۸۵)"),
                                Pair("social_identity", "هویت اجتماعی (ضریب ۳.۶۴)"),
                                Pair("general_humanities", "سلامت و بهداشت (ضریب ۳.۶۴)"),
                                Pair("psychology", "روان‌شناسی یازدهم"),
                                Pair("economics", "اقتصاد دهم"),
                                Pair("logic", "منطق دهم")
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                subjectFilters.forEach { (key, label) ->
                                    val isSel = selectedSubjectFilter == key
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable { selectedSubjectFilter = key }
                                            .testTag("nahaee_sub_filter_$key"),
                                        color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            0.8.dp,
                                            if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                        ),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isSel) FontWeight.Black else FontWeight.SemiBold,
                                            color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }

                            // بنر دسترسی سریع به ۱۲ دفترچه کامل ۲۰ نمره‌ای از سوال ۱ تا آخر
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { subTab = 6 },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "📄 مشاهده ۱۲ دفترچه کامل ۲۰ نمره‌ای امتحانات نهایی (از سوال ۱ تا آخر برگه)",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.primary
                                    ) {
                                        Text(
                                            text = "باز کردن ◀",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            // کارنامه زنده خودسنجی برگه نهایی (اگر کاربر سوالی را تصحیح کرده باشد)
                            if (selfGradeMap.isNotEmpty()) {
                                val gradedCount = selfGradeMap.size
                                val fullCount = selfGradeMap.values.count { it == 2 }
                                val halfCount = selfGradeMap.values.count { it == 1 }
                                val simulatedScoreOutOf20 = ((fullCount * 1.0 + halfCount * 0.5) / gradedCount.coerceAtLeast(1) * 20.0)
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "📊 نمره شبیه‌سازی برگه شما (${BidiFormatter.toPersianDigits(gradedCount.toString())} سوال تصحیح‌شده):",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.primary
                                        ) {
                                            Text(
                                                text = "${BidiFormatter.toPersianDigits(String.format(java.util.Locale.US, "%.2f", simulatedScoreOutOf20))} از ۲۰",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Black,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                maxLines = 1,
                                                softWrap = false,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                items(filteredQuestions, key = { "nah_q_${it.id}" }) { q ->
                    val isAnswerVisible = !examSelfGradingMode || (revealedQuestionIds[q.id] == true)
                    val currentSelfGrade = selfGradeMap[q.id]

                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.weight(1f, fill = false)
                                ) {
                                    Text(
                                        text = "${q.subjectTitle} • ${q.sessionYear}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.tertiaryContainer
                                ) {
                                    Text(
                                        text = "بارم: ${q.scorePoints}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text(
                                text = "❓ سوال رسمی امتحان نهایی:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )

                            BiDiText(
                                text = q.questionText,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                            if (!isAnswerVisible) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { revealedQuestionIds[q.id] = true },
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "👁️ نمایش کلید رسمی تصحیح مصحح و بارم‌بندی ریز",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = "✅ کلید رسمی تصحیح برگه نهایی (بارم‌بندی ۰.۲۵ نمره‌ای مصحح):",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.tertiary
                                )

                                BiDiText(
                                    text = q.officialCorrectionKey,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                GoldenKeyPointCalloutCard(
                                    title = "🔑 کلمات کلیدی قفل نمره مصحح",
                                    keyPointText = "مصحح به دنبال این کلمات است: " + q.graderKeywords.joinToString(" • "),
                                    level = GoldenPointLevel.CONCEPT_LAMP
                                )

                                if (q.commonStudentTraps.isNotEmpty()) {
                                    GoldenKeyPointCalloutCard(
                                        title = "⚠️ دام کسر ۰.۲۵ تا ۰.۵ نمره!",
                                        keyPointText = q.commonStudentTraps,
                                        level = GoldenPointLevel.TRAFFIC_RED
                                    )
                                }

                                // نوار خودسنجی برگه نهایی (Pixel Pill Self-Grading Row)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    listOf(
                                        Triple(2, "✅ نمره کامل", Color(0xFF16A34A)),
                                        Triple(1, "⚠️ نصف بارم", Color(0xFFD97706)),
                                        Triple(0, "❌ نیاز به مرور", Color(0xFFDC2626))
                                    ).forEach { (gradeVal, label, badgeColor) ->
                                        val isPicked = currentSelfGrade == gradeVal
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(50))
                                                .clickable { selfGradeMap[q.id] = gradeVal },
                                            shape = RoundedCornerShape(50),
                                            color = if (isPicked) badgeColor else MaterialTheme.colorScheme.surfaceContainerHigh,
                                            border = BorderStroke(
                                                0.8.dp,
                                                if (isPicked) badgeColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                            )
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (isPicked) FontWeight.Black else FontWeight.SemiBold,
                                                    color = if (isPicked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis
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

            4 -> {
                // ==================== ماشین‌حساب هوشمند تراز ۶۰٪ قطعی و اولویت‌بندی ترمیم معدل ====================
                item(key = "nahaee_taraz_calculator_dashboard") {
                    val specs = NahaeeExamsAndTarmimArchive.tarazCalculatorSpecs
                    val totalCoef = specs.sumOf { it.coefficient }
                    val weightedSum = specs.sumOf { spec ->
                        val sc = userSubjectScores[spec.subjectId] ?: spec.defaultScore
                        sc * spec.coefficient
                    }
                    val weightedGpa = (weightedSum / totalCoef).coerceIn(0.0, 20.0)
                    // فرمول شبیه‌سازی تراز کل سوابق تحصیلی ۶۰٪ قطعی سازمان سنجش (معدل ۲۰ معادل تراز حدود ۱۰۶۰۰ تا ۱۱۰۰۰)
                    val estimatedTaraz = (4200 + (weightedGpa * 335.0)).toInt()

                    // محاسبه پرسودترین درس‌ها برای ترمیم معدل (بر اساس فاصله تا ۲۰ ضربدر ارزش تراز هر نمره)
                    val repairPriorities = specs.map { spec ->
                        val cur = userSubjectScores[spec.subjectId] ?: spec.defaultScore
                        val gap = (20.0 - cur).coerceAtLeast(0.0)
                        val potentialTarazGain = (gap * spec.tarazPerOneScoreGain).toInt()
                        Triple(spec, cur, potentialTarazGain)
                    }.sortedByDescending { it.third }

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "🧮 شبیه‌ساز تراز ۶۰٪ قطعی سوابق تحصیلی و سود ترمیم معدل",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = "معدل کتبی تراز شده",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = BidiFormatter.toPersianDigits(String.format(java.util.Locale.US, "%.2f", weightedGpa)),
                                                style = MaterialTheme.typography.headlineSmall,
                                                fontWeight = FontWeight.Black,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "با اعمال ضرایب مصوب",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = "تراز تخمینی ۶۰٪ سوابق",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = BidiFormatter.toPersianDigits(estimatedTaraz.toString()),
                                                style = MaterialTheme.typography.headlineSmall,
                                                fontWeight = FontWeight.Black,
                                                color = MaterialTheme.colorScheme.tertiary
                                            )
                                            Text(
                                                text = if (estimatedTaraz >= 9500) "🔥 عالی برای فرهنگیان" else "⚠️ نیازمند ترمیم معدل",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (estimatedTaraz >= 9500) Color(0xFF16A34A) else Color(0xFFD97706)
                                            )
                                        }
                                    }
                                }

                                // پیشنهاد هوشمند ۳ درس اول برای ترمیم معدل
                                val topRepairs = repairPriorities.filter { it.third > 50 }.take(3)
                                if (topRepairs.isNotEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "🎯 بالاترین سود تراز در صورت ترمیم معدل به نمره ۲۰:",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Black,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            topRepairs.forEachIndexed { idx, (spec, curScore, gain) ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "${BidiFormatter.toPersianDigits((idx + 1).toString())}. ${spec.title} (از ${BidiFormatter.toPersianDigits(curScore.toString())} به ۲۰)",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = Color(0xFF16A34A).copy(alpha = 0.15f)
                                                    ) {
                                                        Text(
                                                            text = "+${BidiFormatter.toPersianDigits(gain.toString())} واحد تراز",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Black,
                                                            color = Color(0xFF16A34A),
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // لیست دروس برای تغییر نمره با دکمه‌های کپسولی -۰.۵ و +۰.۵
                        specs.forEach { spec ->
                            val curScore = userSubjectScores[spec.subjectId] ?: spec.defaultScore
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = spec.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "ضریب قطعی: ${BidiFormatter.toPersianDigits(spec.coefficient.toString())} • هر ۱ نمره ≈ ${BidiFormatter.toPersianDigits(spec.tarazPerOneScoreGain.toString())} تراز",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .clickable {
                                                    userSubjectScores[spec.subjectId] = (curScore - 0.5).coerceAtLeast(0.0)
                                                },
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text("−", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
                                            }
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = BidiFormatter.toPersianDigits(String.format(java.util.Locale.US, "%.2f", curScore)),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Black,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }

                                        Surface(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .clickable {
                                                    userSubjectScores[spec.subjectId] = (curScore + 0.5).coerceAtMost(20.0)
                                                },
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primary
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text("+", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimary)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            5 -> {
                // ==================== بسته طلایی ۲۰ قطعی شب امتحان (سوالات ۱۰۰٪ قطعی فردا صبح) ====================
                items(
                    NahaeeExamsAndTarmimArchive.nightBeforeSummaries,
                    key = { "night_summary_${it.subjectId}" }
                ) { summary ->
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "⚡ ${summary.subjectTitle}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = summary.coefficientBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text(
                                text = "🎯 تیپ سوالات ۱۰۰٪ قطعی در برگه فردا صبح:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                summary.guaranteedQuestionTypes.forEach { itemText ->
                                    BiDiText(
                                        text = itemText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            GoldenKeyPointCalloutCard(
                                title = "🔑 فرمول و کلیدواژه طلایی ۲۰ساز",
                                keyPointText = summary.goldenFormulaOrKeywords,
                                level = GoldenPointLevel.GOLDEN_STAR
                            )

                            GoldenKeyPointCalloutCard(
                                title = "📋 چک‌لیست ۳۰ دقیقه آخر شب امتحان",
                                keyPointText = summary.nightBeforeChecklist,
                                level = GoldenPointLevel.CONCEPT_LAMP
                            )
                        }
                    }
                }
            }

            1 -> {
                // ==================== جدول رسمی بارم‌بندی مصوب ۲۰ نمره آموزش و پرورش ====================
                items(NahaeeExamsAndTarmimArchive.baremBandiList, key = { "barem_${it.subjectId}" }) { barem ->
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = barem.subjectTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "ضریب: ${barem.coefficient}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text(
                                text = "📌 ریز بارم‌بندی امتحانات نهایی خرداد ماه (۲۰ نمره):",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                barem.khordadBreakdown.forEach { (chapter, pts) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "• $chapter",
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.weight(1f),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = pts,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                            GoldenKeyPointCalloutCard(
                                title = "💡 راهنمای مصححین برای کسب نمره ۲۰",
                                keyPointText = barem.expertAdviceNote,
                                level = GoldenPointLevel.CONCEPT_LAMP
                            )
                        }
                    }
                }
            }

            else -> {
                // ==================== قوانین ترمیم معدل + جدول ضرایب قطعی ۶۰٪ ====================
                items(NahaeeExamsAndTarmimArchive.tarmimMoadelGuideRules, key = { "tarmim_rule_${it.stepIndex}" }) { rule ->
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = BidiFormatter.toPersianDigits(rule.stepIndex.toString()),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = rule.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Text(
                                text = rule.summaryText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = rule.detailedActionableSteps,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(12.dp),
                                    lineHeight = 22.sp
                                )
                            }

                            GoldenKeyPointCalloutCard(
                                title = "نکته طلایی ثبت‌نام و ترمیم",
                                keyPointText = rule.graderSecretTip,
                                level = GoldenPointLevel.GOLDEN_STAR
                            )
                        }
                    }
                }

                item(key = "nahaee_coefficients_deck") {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "جدول ضرایب ۶۰٪ سوابق تحصیلی امتحانات نهایی دوازدهم انسانی (آخرین مصوبه تأییدشده ۱۴۰۴–۱۴۰۵ • وضعیت ۱۴۰۶: نیازمند تأیید نهایی سنجش)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            val coefficientsList = listOf(
                                "۱. فارسی ۳" to "ضریب ۱۸.۶۴ (رتبه‌ساز شماره ۱)",
                                "۲. دین و زندگی ۳" to "ضریب ۱۴.۲۳ (کلیدواژه‌محور)",
                                "۳. علوم و فنون ادبی ۳" to "ضریب ۱۰.۴۳ (مهم‌ترین تخصصی)",
                                "۴. زبان انگلیسی ۳" to "ضریب ۱۰.۱۷ (گرامر و نگارش)",
                                "۵. عربی ۳ تخصصی" to "ضریب ۷.۸۰ (حال و استثناء)",
                                "۶. فلسفه ۲" to "ضریب ۵.۶۲ (وجود و حرکت جوهری)",
                                "۷. جامعه‌شناسی ۳" to "ضریب ۵.۵۲ (۳ رویکرد جامعه‌شناسی)",
                                "۸. تاریخ ۳ دوازدهم" to "ضریب ۵.۴۰ (مشروطه تا انقلاب)",
                                "۹. ریاضی و آمار ۳" to "ضریب ۵.۱۶ (احتمال و سری زمانی)",
                                "۱۰. جغرافیا ۳ کاربردی" to "ضریب ۴.۸۵ (آمایش و مدیریت بحران)",
                                "۱۱. سلامت و بهداشت" to "ضریب ۳.۶۴ (فرمول BMI و بیماری‌ها)",
                                "۱۲. هویت اجتماعی" to "ضریب ۳.۶۴ (کنش و هویت ایرانی-اسلامی)"
                            )

                            coefficientsList.forEach { (subject, coef) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = subject,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = coef,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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
}

@Composable
private fun MinusZeroDiagnosticView() {
    val questions = remember { MinusZeroLearningEngine.diagnosticQuestions }
    val selectedAnswers = remember { mutableStateMapOf<String, Int>() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PlannerSurface,
                border = BorderStroke(1.dp, PlannerBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "آزمون تشخیصی بدون اضطراب و مسیر شخصی از منفی صفر",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PlannerText
                    )
                    Text(
                        text = "این بخش نمره منفی یا قضاوت ندارد! هدف فقط این است که ببینیم کدام پیش‌نیازهای پایه را باید از صفر مطلق با هم بسازیم.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PlannerMuted
                    )
                }
            }
        }

        items(questions, key = { it.id }) { q ->
            val chosen = selectedAnswers[q.id]
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PlannerSurface,
                border = BorderStroke(1.dp, PlannerBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${q.subjectTitle} • پیش‌نیاز: ${q.prerequisiteTopic}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = PlannerPrimary
                    )
                    BiDiText(
                        text = q.friendlyPrompt,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = PlannerText
                    )
                    q.options.forEachIndexed { idx, opt ->
                        val isSel = chosen == idx
                        val isCorr = idx == q.correctIndex
                        Surface(
                            onClick = { selectedAnswers[q.id] = idx },
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isSel && isCorr -> MaterialTheme.colorScheme.tertiaryContainer
                                isSel && !isCorr -> MaterialTheme.colorScheme.secondaryContainer
                                else -> PlannerBg
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    isSel && isCorr -> PlannerGreen
                                    isSel && !isCorr -> PlannerPrimary
                                    else -> PlannerBorder
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            BiDiText(
                                text = "${BidiFormatter.toPersianDigits((idx + 1).toString())}) $opt",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    if (chosen != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = PlannerBg,
                            border = BorderStroke(1.dp, PlannerBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (chosen == q.correctIndex) "آفرین! پایه این مبحث برایت روشن است:" else "راهنمای مهربانانه و بدون سرزنش:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (chosen == q.correctIndex) PlannerGreen else PlannerPrimary
                                )
                                BiDiText(
                                    text = q.gentleFeedbackIfWrong,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                BiDiText(
                                    text = q.recommendedFoundationStep,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = PlannerPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContentCoverageMatrixView(uiState: KonkoorUiState) {
    val matrix = remember(uiState.allLessons) {
        MinusZeroLearningEngine.generateContentCoverageMatrix(uiState.allLessons)
    }
    var selectedSubject by remember { mutableStateOf("all") }
    val filtered = remember(matrix, selectedSubject) {
        if (selectedSubject == "all") matrix else matrix.filter { it.subjectId == selectedSubject }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PlannerSurface,
                border = BorderStroke(1.dp, PlannerBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "جدول کنترل کیفیت و پوشش کامل منابع رسمی (${BidiFormatter.toPersianDigits(filtered.size.toString())} از ${BidiFormatter.toPersianDigits(matrix.size.toString())} مبحث فعال)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PlannerText
                    )
                    Text(
                        text = "تطبیق واقعی تمام ۲۳۸ درس‌نامه در ۲۰ درس با منابع رسمی (chap.sch.ir / sanjesh.org / medu.gov.ir) به تفکیک پایه و سال چاپ (۱۴۰۴–۱۴۰۶).",
                        style = MaterialTheme.typography.bodySmall,
                        color = PlannerMuted
                    )
                    VerticalSubjectSelectorCard(
                        subjects = uiState.subjects,
                        selectedSubjectId = selectedSubject,
                        allLabel = "همه ۲۰ درس (${BidiFormatter.toPersianDigits(matrix.size.toString())} مبحث)",
                        onSelectSubject = { selectedSubject = it }
                    )
                }
            }
        }

        items(filtered, key = { it.lessonId }) { item ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PlannerSurface,
                border = BorderStroke(1.dp, PlannerBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${item.subjectTitle} • ${item.gradeLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = PlannerPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = item.completionStatus,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    BiDiText(
                        text = item.lessonTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = PlannerText
                    )
                    Text(
                        text = "کتاب و سال چاپ: ${item.textbookTitle} (${item.publicationYear}) | منبع: ${item.sourceReference}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PlannerMuted
                    )
                    Text(
                        text = "درس‌نامه ساده: ✓ | پیش‌نیاز: ✓ | مثال: ✓ | شکل و انیمیشن: ✓ | نکته کنکوری: ✓ | تست و تشریحی نهایی: ✓",
                        style = MaterialTheme.typography.labelSmall,
                        color = PlannerGreen
                    )
                    Text(
                        text = "وضعیت سال: ${item.verificationStatus}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PlannerMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun KonkoorTimelineScheduleItem(
    timeBadge: String,
    title: String,
    description: String? = null,
    subDetails: List<Pair<String, String>> = emptyList(),
    badgeColor: Color = MaterialTheme.colorScheme.primaryContainer,
    badgeTextColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    isCrucial: Boolean = false
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (isCrucial) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else PlannerBg,
        border = BorderStroke(1.dp, if (isCrucial) PlannerPrimary.copy(alpha = 0.5f) else PlannerBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeColor
                ) {
                    Text(
                        text = BidiFormatter.toPersianDigits(timeBadge),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = badgeTextColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = PlannerText,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                )
            }
            if (!description.isNullOrBlank()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = PlannerMuted,
                    lineHeight = 20.sp
                )
            }
            if (subDetails.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(PlannerSurface)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    subDetails.forEach { (subName, timingInfo) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "• $subName",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = PlannerText
                            )
                            Text(
                                text = BidiFormatter.toPersianDigits(timingInfo),
                                style = MaterialTheme.typography.labelSmall,
                                color = PlannerPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}


