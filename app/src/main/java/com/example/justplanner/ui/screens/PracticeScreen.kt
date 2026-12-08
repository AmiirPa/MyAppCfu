package com.example.justplanner.ui.screens

import com.example.justplanner.ui.components.*

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.justplanner.data.CurriculumCatalog
import com.example.justplanner.data.QuizAndFlashcardBank
import com.example.justplanner.model.QuizQuestion
import com.example.justplanner.model.QuizResult
import com.example.justplanner.ui.components.ExpressiveConnectedToggleGroup
import com.example.justplanner.viewmodel.AiGenerationState

enum class PracticeTab { WALK_CARDS, QUIZ_CENTER }
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PracticeScreen(
    initialTab: PracticeTab,
    initialSubjectId: String?,
    quizResults: List<QuizResult>,
    aiQuizState: AiGenerationState<List<QuizQuestion>>,
    onClearAiQuiz: () -> Unit,
    onRequestAiQuiz: (subjectId: String, subjectTitle: String, topicTitle: String) -> Unit,
    onSaveQuizResult: (
        subjectId: String,
        subjectTitle: String,
        mode: String,
        correct: Int,
        wrong: Int,
        unanswered: Int,
        total: Int,
        percentage: Double
    ) -> Unit
) {
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var selectedSubjectId by remember(initialSubjectId) {
        mutableStateOf(initialSubjectId ?: "arabic_zero")
    }
    var activeQuizQuestions by remember { mutableStateOf<List<QuizQuestion>?>(null) }
    var activeQuizMode by remember { mutableStateOf("konkoor") }
    var useNegativeScoring by remember { mutableStateOf(true) }

    LaunchedEffect(aiQuizState) {
        if (aiQuizState is AiGenerationState.Success) {
            activeQuizQuestions = aiQuizState.data
            activeQuizMode = "ai_generated"
            onClearAiQuiz()
        }
    }

    val questionsInSession = activeQuizQuestions
    if (questionsInSession != null) {
        val subject = CurriculumCatalog.findSubject(selectedSubjectId)
        BackHandler { activeQuizQuestions = null }
        QuizRunnerView(
            subjectId = selectedSubjectId,
            subjectTitle = subject?.shortTitle ?: "آزمون جامع",
            mode = activeQuizMode,
            questions = questionsInSession,
            withNegativeScoring = useNegativeScoring,
            onExit = { activeQuizQuestions = null },
            onFinished = { correct, wrong, skipped, pct ->
                onSaveQuizResult(
                    selectedSubjectId,
                    subject?.shortTitle ?: "آزمون جامع",
                    activeQuizMode,
                    correct,
                    wrong,
                    skipped,
                    questionsInSession.size,
                    pct
                )
            }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("practice_screen")
    ) {
        // Top Expressive Connected Mode Switch
        ExpressiveConnectedToggleGroup(
            items = PracticeTab.entries,
            selectedIndex = PracticeTab.entries.indexOf(activeTab).coerceAtLeast(0),
            onSelect = { _, tab -> activeTab = tab },
            labelProvider = { tab ->
                when (tab) {
                    PracticeTab.WALK_CARDS -> "پیاده‌روی ۶ کیلومتری"
                    PracticeTab.QUIZ_CENTER -> "آزمون کنکور و نهایی"
                }
            },
            minItemWidth = 140.dp,
            testTagProvider = { tab ->
                when (tab) {
                    PracticeTab.WALK_CARDS -> "tab_walk_cards"
                    PracticeTab.QUIZ_CENTER -> "tab_quiz_center"
                }
            },
            leadingIcon = { _, tab, _ ->
                Icon(
                    imageVector = when (tab) {
                        PracticeTab.WALK_CARDS -> Icons.AutoMirrored.Filled.DirectionsWalk
                        PracticeTab.QUIZ_CENTER -> Icons.Filled.Quiz
                    },
                    contentDescription = null,
                    modifier = Modifier
                        .size(18.dp)
                        .padding(end = 2.dp)
                )
                Spacer(Modifier.width(4.dp))
            },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )

        if (activeTab == PracticeTab.WALK_CARDS) {
            WalkFlashcardModeView()
        } else {
            QuizCenterHub(
                selectedSubjectId = selectedSubjectId,
                onSelectSubject = { selectedSubjectId = it },
                useNegativeScoring = useNegativeScoring,
                onToggleNegativeScoring = { useNegativeScoring = it },
                aiQuizState = aiQuizState,
                quizResults = quizResults,
                onStartBundledQuiz = {
                    activeQuizMode = "konkoor"
                    activeQuizQuestions = QuizAndFlashcardBank.questionsForSubject(selectedSubjectId)
                },
                onStartAiQuiz = {
                    val subject = CurriculumCatalog.findSubject(selectedSubjectId)
                    val topicTitle = subject?.topics?.firstOrNull()?.title ?: "مفاهیم پایه از صفر"
                    onRequestAiQuiz(
                        selectedSubjectId,
                        subject?.shortTitle ?: "دروس انسانی",
                        topicTitle
                    )
                }
            )
        }
    }
}
@Composable
private fun WalkFlashcardModeView() {
    var selectedPack by remember { mutableStateOf<String?>(null) }
    val cards = remember(selectedPack) {
        if (selectedPack == null) {
            QuizAndFlashcardBank.walkFlashcards
        } else {
            QuizAndFlashcardBank.walkFlashcards.filter { it.packId == selectedPack }
        }
    }
    var currentIndex by remember(selectedPack) { mutableIntStateOf(0) }
    var showBack by remember(currentIndex, selectedPack) { mutableStateOf(false) }
    val masteredIds = remember { mutableStateMapOf<String, Boolean>() }

    val safeCard = cards.getOrNull(currentIndex.coerceIn(0, (cards.size - 1).coerceAtLeast(0)))

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "طراحی‌شده با فونت درشت برای مسیر پیاده‌روی ۶ کیلومتری مدرسه! روزی ۱۰ کارت در راه رفت و برگشت = ۳۰۰ نکته طلایی در ماه!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        item {
            val packs = listOf(
                null to "همه کارت‌ها",
                "arabic_sigha" to "۱۴ صیغه عربی",
                "math_basics" to "ریاضی از صفر",
                "fonoon_tricks" to "عروض و آرایه",
                "english_farhangian" to "زبان و فرهنگیان"
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(packs) { (id, label) ->
                    FilterChip(
                        selected = selectedPack == id,
                        onClick = { selectedPack = id },
                        label = { Text(label) }
                    )
                }
            }
        }

        if (safeCard != null) {
            item {
                val masteredCount = cards.count { masteredIds[it.id] == true }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "کارت ${currentIndex + 1} از ${cards.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "بلد شده‌ام: $masteredCount از ${cards.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(
                        containerColor = if (showBack) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 240.dp)
                        .clickable { showBack = !showBack }
                        .testTag("walk_flashcard_surface")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 240.dp)
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Flip,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (showBack) "پاسخ و رمز یادگیری" else "${safeCard.packTitle} • بزن روی کارت",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = if (showBack) safeCard.back else safeCard.front,
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (showBack) "رمز طلایی: ${safeCard.memoryHook}" else "برای دیدن جواب و رمز یادآوری روی کارت ضربه بزن",
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(10.dp)
                            )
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
                            currentIndex = if (currentIndex > 0) currentIndex - 1 else cards.lastIndex
                        },
                        shape = JpTokens.ButtonShape,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                    ) {
                        Text("کارت قبلی")
                    }
                    Button(
                        onClick = {
                            masteredIds[safeCard.id] = true
                            currentIndex = (currentIndex + 1) % cards.size
                        },
                        shape = JpTokens.ButtonShape,
                        modifier = Modifier
                            .weight(1.3f)
                            .heightIn(min = 50.dp)
                            .testTag("walk_card_mastered_next")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("بلد شدم / بعدی")
                    }
                }
            }
            item { Spacer(Modifier.height(84.dp)) }
        }
    }
}
@Composable
private fun QuizCenterHub(
    selectedSubjectId: String,
    onSelectSubject: (String) -> Unit,
    useNegativeScoring: Boolean,
    onToggleNegativeScoring: (Boolean) -> Unit,
    aiQuizState: AiGenerationState<List<QuizQuestion>>,
    quizResults: List<QuizResult>,
    onStartBundledQuiz: () -> Unit,
    onStartAiQuiz: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "انتخاب درس برای آزمون",
                        style = MaterialTheme.typography.titleMedium
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CurriculumCatalog.subjects, key = { it.id }) { subject ->
                            FilterChip(
                                selected = selectedSubjectId == subject.id,
                                onClick = { onSelectSubject(subject.id) },
                                label = { Text(subject.shortTitle) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "محاسبه نمره منفی واقعی کنکور",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "تمرین کن سؤالی که بلد نیستی را «نزده» بگذاری تا دیگر درصدت منفی نشود!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = useNegativeScoring,
                            onCheckedChange = onToggleNegativeScoring
                        )
                    }

                    Button(
                        onClick = onStartBundledQuiz,
                        shape = JpTokens.ButtonShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("start_bundled_quiz_button")
                    ) {
                        Icon(imageVector = Icons.Filled.Quiz, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("شروع آزمون استاندارد + پاسخ تشریحی", textAlign = TextAlign.Center)
                    }

                    OutlinedButton(
                        onClick = onStartAiQuiz,
                        enabled = aiQuizState !is AiGenerationState.Loading,
                        shape = JpTokens.ButtonShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("generate_ai_quiz_button")
                    ) {
                        if (aiQuizState is AiGenerationState.Loading) {
                            JpSpinner(modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("در حال طراحی ۴ تست تازه با هوش مصنوعی...", textAlign = TextAlign.Center)
                        } else {
                            Icon(imageVector = Icons.Filled.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("تولید ۴ تست جدید متناسب با سطح من (هوش مصنوعی)", textAlign = TextAlign.Center)
                        }
                    }

                    if (aiQuizState is AiGenerationState.Error) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = aiQuizState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "کارنامه آزمون‌های اخیر شما",
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (quizResults.isEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Text(
                        text = "هنوز آزمونی ثبت نکرده‌ای! همین الان از روان‌شناسی یا عربی از صفر یک آزمون کوتاه بزن تا اولین درصد مثبتت ثبت شود.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(quizResults, key = { it.id }) { res ->
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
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
                                text = res.subjectTitle,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "صحیح: ${res.correctCount}  •  غلط: ${res.wrongCount}  •  نزده: ${res.unansweredCount}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = if (res.percentage >= 50.0) {
                                MaterialTheme.colorScheme.tertiaryContainer
                            } else if (res.percentage >= 0.0) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.errorContainer
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "${"%.1f".format(res.percentage)}٪",
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(84.dp)) }
    }
}
@Composable
private fun QuizRunnerView(
    subjectId: String,
    subjectTitle: String,
    mode: String,
    questions: List<QuizQuestion>,
    withNegativeScoring: Boolean,
    onExit: () -> Unit,
    onFinished: (correct: Int, wrong: Int, skipped: Int, percentage: Double) -> Unit
) {
    var index by remember { mutableIntStateOf(0) }
    var selectedOption by remember(index) { mutableStateOf<Int?>(null) }
    var revealed by remember(index) { mutableStateOf(false) }
    var correctCount by remember { mutableIntStateOf(0) }
    var wrongCount by remember { mutableIntStateOf(0) }
    var skippedCount by remember { mutableIntStateOf(0) }
    var completed by remember { mutableStateOf(false) }

    if (completed) {
        val pct = QuizAndFlashcardBank.calculateKonkoorPercentage(
            correctCount,
            wrongCount,
            questions.size,
            withNegativeScoring
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "کارنامه آزمون $subjectTitle",
                        style = MaterialTheme.typography.headlineMediumEmphasized,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${"%.1f".format(pct)}٪",
                        style = MaterialTheme.typography.displayLargeEmphasized,
                        color = if (pct >= 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = "صحیح: $correctCount   |   غلط: $wrongCount   |   نزده: $skippedCount",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = when {
                            pct >= 70.0 -> "عالی بود! دقیقاً در سطح قبولی دانشگاه فرهنگیان هستی!"
                            pct >= 30.0 -> "آفرین! از صفر به درصد مثبت رسیدی؛ یک دور مرور کنی بالای ۷۰٪ می‌زنی."
                            else -> "هیچ اشکالی ندارد! این تست آموزشی بود؛ پاسخ تشریحی‌ها را یاد گرفتی و دور بعدی خیلی بهتر می‌زنی."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onExit,
                        shape = JpTokens.ButtonShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                    ) {
                        Text("بازگشت به مرکز آزمون")
                    }
                }
            }
        }
        return
    }

    val current = questions[index]

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quiz_runner_$subjectId"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "خروج از آزمون"
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$subjectTitle • سؤال ${index + 1} از ${questions.size}",
                        style = MaterialTheme.typography.titleMediumEmphasized
                    )
                    Text(
                        text = current.topicTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            JpProgressBar(
                progress = { ((index + 1).toFloat() / questions.size.toFloat()).coerceIn(0.02f, 1f) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = current.prompt,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(18.dp)
                )
            }
        }

        items(current.options.indices.toList()) { optIdx ->
            val isCorrect = optIdx == current.correctIndex
            val isSelected = selectedOption == optIdx
            val borderColor = when {
                revealed && isCorrect -> MaterialTheme.colorScheme.tertiary
                revealed && isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                isSelected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            }
            val bgColor = when {
                revealed && isCorrect -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
                revealed && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
                else -> MaterialTheme.colorScheme.surface
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = bgColor),
                border = BorderStroke(if (revealed && (isCorrect || isSelected)) 2.dp else 1.dp, borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .clickable(enabled = !revealed) {
                        selectedOption = optIdx
                        revealed = true
                        if (isCorrect) correctCount++ else wrongCount++
                    }
                    .testTag("quiz_option_$optIdx")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${optIdx + 1}",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = current.options[optIdx],
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isSelected || (revealed && isCorrect)) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (!revealed) {
            item {
                OutlinedButton(
                    onClick = {
                        skippedCount++
                        revealed = true
                    },
                    shape = JpTokens.ButtonShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(imageVector = Icons.Filled.SkipNext, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("مطمئن نیستم — نزده بگذار (جلوگیری از نمره منفی)", textAlign = TextAlign.Center)
                }
            }
        } else {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "پاسخ تشریحی ساده:",
                            style = MaterialTheme.typography.titleSmallEmphasized,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = current.explanation,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (!current.nahayiDescriptiveAnswer.isNullOrBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "پاسخ تشریحی امتحان نهایی: ${current.nahayiDescriptiveAnswer}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        if (index < questions.lastIndex) {
                            index++
                        } else {
                            val pct = QuizAndFlashcardBank.calculateKonkoorPercentage(
                                correctCount,
                                wrongCount,
                                questions.size,
                                withNegativeScoring
                            )
                            onFinished(correctCount, wrongCount, skippedCount, pct)
                            completed = true
                        }
                    },
                    shape = JpTokens.ButtonShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("quiz_next_button")
                ) {
                    Text(if (index < questions.lastIndex) "سؤال بعدی" else "مشاهده و ثبت کارنامه")
                }
            }
        }
        item { Spacer(Modifier.height(84.dp)) }
    }
}
