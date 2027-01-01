package com.example.ui.calm

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.screens.buildQuizExamAttempt
import android.os.SystemClock
import com.example.ui.theme.LocalAppThemeController
import kotlin.random.Random

@Composable
fun PracticeScreen(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator, asPage: Boolean = false) {
    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.ensurePracticeBankLoaded() }
    val queue by viewModel.adaptiveReviewQueue.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme
    // declutter: «حفظ‌کردنی‌ها» (قبلاً کاشی تب ابزارها و کارت پایین «امروز») حالا در تب «تمرین» است.
    // درس بعدیِ مسیر همان محاسبهٔ صفحهٔ «حفظ‌کردنی‌ها» است (همان کلید حافظه، بیرون از ترد UI).
    val memoPrefs = LocalCalmPrefs.current
    val memoLessons = uiState.allLessons
    val memoLessonById = androidx.compose.runtime.remember(memoLessons) {
        if (FlashcardAndQuizBank.isGlobalCatalog(memoLessons)) FlashcardAndQuizBank.lessonsById else memoLessons.associateBy { it.id }
    }
    val memoNext = rememberComputedOffMain("memo_hub_next", memoPrefs.startStage, memoLessons, memoLessonById, uiState.lessonProgressMap) {
        buildPathState(memoPrefs.startStage, memoLessons, memoLessonById, uiState.lessonProgressMap).nextLesson
    }

    // v73: the «آزمون» tab is a literal port of Moalem28 QuizHomeScreen (M28HomeScreens.kt), keypad included;
    // flashcards, حفظ‌کردنی‌ها, smart review and سنجش سطح moved to «بیشتر» (and the review queue button stays here)
    if (m28SubjectPort()) {
        M28QuizHomeScreen(viewModel, uiState, nav, asPage)
        return
    }
    if (m28Look()) {
        M28PracticeScreen(queueSize = queue.size, uiState = uiState, nav = nav, asPage = asPage, memoNext = memoNext)
        return
    }
    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        item(key = "practice_content") {
            Column(Modifier.fillMaxWidth()) {
        if (asPage) {
            BackHeader(
                title = "تمرین و آزمون",
                subtitle = "مرور هوشمند، تست و فلش‌کارت",
                onBack = { nav.pop() }
            )
        } else {
            ScreenTitle(
                title = "تمرین و آزمون",
                subtitle = "مرور هوشمند، تست و فلش‌کارت"
            )
        }
        CalmCard(
            modifier = Modifier
                .padding(horizontal = ScreenPadding, vertical = 4.dp)
                .testTag("practice_hero"),
            contentPadding = PaddingValues(16.dp)
        ) {
            val reviewInteraction = remember { MutableInteractionSource() }
            val reviewTexts: @Composable (Modifier) -> Unit = { m ->
                Column(m) {
                    Text(
                        "مرور هوشمند امروز",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurface
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        if (queue.isEmpty()) "امروز مروری نمانده"
                        else "${faDigits(queue.size)} مورد برای مرور",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
            val reviewButton: @Composable (Modifier) -> Unit = { m ->
                Button(
                    onClick = { nav.push(Route.Review) },
                    interactionSource = reviewInteraction,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                    modifier = m
                        .heightIn(min = 48.dp)
                        .pressScale(reviewInteraction, 0.965f)
                        .testTag("practice_review_button")
                ) {
                    Text(
                        text = if (queue.isEmpty()) "وضعیت مرور" else "شروع مرور",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
            androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
                // keypad / narrow screens: button under the title (it squeezed the title to one word per line)
                if (maxWidth.value < 300f * androidx.compose.ui.platform.LocalDensity.current.fontScale) {
                    Column {
                        reviewTexts(Modifier.fillMaxWidth())
                        Spacer(Modifier.height(10.dp))
                        reviewButton(Modifier.fillMaxWidth())
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        reviewTexts(Modifier.weight(1f))
                        Spacer(Modifier.width(12.dp))
                        reviewButton(Modifier)
                    }
                }
            }
        }

        // clean-ui: سرتیتر تکراری «انواع تمرین» برداشته شد (فقط عنوان؛ همهٔ درها سر جایشان).
        // پیدا: آزمون کوتاه، فلش‌کارت، حفظ‌کردنی‌ها، کنکور و نهایی. پشت «بیشتر»: سنجش سطح و کارت کامل حفظ‌کردنی‌ها.
        GroupCard(Modifier.padding(top = 8.dp)) {
            LinkRow("آزمون کوتاه", Icons.Filled.Quiz, Tone.primary, "practice_quiz", subtitle = "۱۰ سؤال تستی با پاسخ تشریحی", glyph = com.example.ui.calm.art.GlyphKind.QUIZ) {
                nav.push(Route.PickSubject(forQuiz = true))
            }
            GroupDivider()
            LinkRow("فلش‌کارت", Icons.Filled.Style, Tone.secondary, "practice_flash", subtitle = "مرور سریع نکات و رمزها", glyph = com.example.ui.calm.art.GlyphKind.FLASHCARD) {
                nav.push(Route.PickSubject(forQuiz = false))
            }
            GroupDivider()
            LinkRow("حفظ‌کردنی‌ها", Icons.Filled.Lightbulb, Tone.tertiary, "practice_memo_row", subtitle = "نکات قطعی کتاب‌ها به تفکیک هر درس") {
                nav.push(Route.Memorize(null))
            }
            GroupDivider()
            LinkRow("کنکور و نهایی", Icons.AutoMirrored.Filled.Assignment, Tone.tertiary, "practice_exam", subtitle = "آرشیو دفترچه سال‌های قبل", glyph = com.example.ui.calm.art.GlyphKind.ARCHIVE) {
                nav.push(Route.Tool(ToolId.EXAM_ARCHIVE))
            }
        }

        MoreFold("practice_more_fold", Modifier.padding(top = 6.dp)) {
            GroupCard {
                LinkRow("سنجش سطح", Icons.Filled.TrackChanges, Tone.secondary, "practice_diag", subtitle = "تشخیص نقطهٔ شروع دقیق", glyph = com.example.ui.calm.art.GlyphKind.DIAGNOSTIC) {
                    nav.push(Route.Tool(ToolId.DIAGNOSTIC))
                }
            }
            Spacer(Modifier.height(12.dp))
            MemorizablesQuickCard(nextLesson = memoNext, nav = nav)
        }
    }
        }
    }
}

@Composable
private fun PracticeGridCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    glyph: com.example.ui.calm.art.GlyphKind? = null,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    CalmCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(16.dp)
    ) {
      Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (glyph != null) com.example.ui.calm.art.GlyphTile(glyph, accent, size = 54.dp)
            else SvgIconBox(icon = icon, tint = accent, size = 50.dp, iconSize = 26.dp)
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = colors.onSurfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = colors.onSurface,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )
      }
    }
}

@Composable
fun ReviewScreen(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val queue by viewModel.adaptiveReviewQueue.collectAsStateWithLifecycle()
    val lessonById = remember(uiState.allLessons) {
        if (FlashcardAndQuizBank.isGlobalCatalog(uiState.allLessons)) FlashcardAndQuizBank.lessonsById
        else uiState.allLessons.associateBy { it.id }
    }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp)) {
        item { BackHeader("مرور امروز", subtitle = if (queue.isEmpty()) null else "${faDigits(queue.size)} مورد", onBack = { nav.pop() }) }
        if (queue.isEmpty()) {
            item { EmptyStateView("برای امروز مروری نمانده. فردا دوباره سر بزن.") }
        }
        items(queue, key = { it.itemId }) { card ->
            val lesson = lessonById[card.topicId]
            val subject = SubjectCatalog.getSubjectById(card.subjectId)
            val title = lesson?.title ?: subject.shortTitle
            CalmCard(
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp),
                accentBorder = subject.color,
                contentPadding = PaddingValues(16.dp)
            ) {
              Column(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SubjectSvgBadge(subjectId = subject.id, size = 40.dp, iconSize = 20.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 4, overflow = TextOverflow.Ellipsis)
                        Text(
                            "یادت هست این درس دربارهٔ چه بود؟",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryAction("یادم بود", modifier = Modifier.weight(1f)) { viewModel.recordReviewAttempt(card, true) }
                    SecondaryAction("یادم نبود", modifier = Modifier.weight(1f)) { viewModel.recordReviewAttempt(card, false) }
                }
                if (lesson != null) {
                    androidx.compose.material3.TextButton(onClick = { nav.openLesson(lesson.id) }) {
                        Text("دوباره خواندن درس")
                    }
                }
              }
            }
        }
    }
}

private fun matchesSubject(raw: String, target: String?): Boolean =
    target == null || SubjectCatalog.getSubjectById(raw).id == target

@Composable
fun FlashcardScreen(subjectId: String?, viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.ensurePracticeBankLoaded() }
    val deck = remember(subjectId, uiState.allFlashcards) {
        val pool = if (subjectId != null && FlashcardAndQuizBank.isGlobalFlashcards(uiState.allFlashcards)) {
            FlashcardAndQuizBank.flashcardsBySubject[subjectId].orEmpty()
        } else if (subjectId == null) {
            uiState.allFlashcards
        } else {
            uiState.allFlashcards.filter { matchesSubject(it.subjectId, subjectId) }
        }
        pool
            .filter { (uiState.flashcardProgressMap[it.id]?.leitnerBox ?: 1) < 5 }
            .sortedBy { uiState.flashcardProgressMap[it.id]?.leitnerBox ?: 1 }
            .take(20)
    }
    var index by rememberSaveable(subjectId) { mutableIntStateOf(0) }
    var flipped by rememberSaveable(subjectId) { mutableStateOf(false) }
    val title = subjectId?.let { SubjectCatalog.getSubjectById(it).shortTitle } ?: "همهٔ دروس"
    val accent = subjectId?.let { SubjectCatalog.getSubjectById(it).color } ?: MaterialTheme.colorScheme.primary

    Column(modifier = Modifier.fillMaxSize()) {
        BackHeader("فلش‌کارت", subtitle = title, onBack = { nav.pop() })
        if (uiState.allFlashcards.isEmpty()) {
            QuietNote("در حال آماده کردن فلش‌کارت‌ها…")
            androidx.compose.material3.LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenPadding)
            )
            return@Column
        }
        if (deck.isEmpty()) {
            QuietNote("برای این درس کارتی نمانده.")
            return@Column
        }
        if (index >= deck.size) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(ScreenPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(12.dp))
                com.example.ui.calm.art.ResultCelebration(
                    fraction = 1f,
                    label = "${faDigits(deck.size)} کارت",
                    accent = accent,
                    height = 240.dp
                )
                Spacer(Modifier.height(12.dp))
                Text("این دسته تمام شد!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(18.dp))
                PrimaryAction("بازگشت", modifier = Modifier.fillMaxWidth()) { nav.pop() }
            }
            return@Column
        }
        // «سبک خواندن»: کشویی / صفحه‌به‌صفحه / فهرست جمع‌وجور. عمودی = همان نمای قبلی پایین.
        val cardStyle = rememberReadingStyle().forCards()
        if (cardStyle != ReadingStyle.VERTICAL && deck.size > 1) {
            StyledFlashcards(
                style = cardStyle,
                deck = deck,
                index = index,
                flipped = flipped,
                accent = accent,
                onIndex = { i -> if (i != index) { index = i.coerceIn(0, deck.lastIndex); flipped = false } },
                onFlip = { flipped = !flipped },
                onAnswer = { c, knew -> viewModel.answerFlashcard(c, knew); flipped = false; index++ }
            )
            return@Column
        }
        ThinProgress((index + 1f) / deck.size, modifier = Modifier.padding(horizontal = ScreenPadding), height = 5.dp, barColor = accent)
        val card = deck[index]
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(ScreenPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = "کارت ${faDigits(index + 1)} از ${faDigits(deck.size)}",
                    color = accent
                )
                StatusPill(
                    text = if (flipped) "پاسخ" else "سؤال",
                    color = if (flipped) CalmSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(14.dp))
            val themeController = LocalAppThemeController.current
            CalmCard(
                onClick = { flipped = !flipped },
                accentBorder = if (flipped) CalmSuccess else accent,
                contentPadding = PaddingValues(24.dp),
                modifier = Modifier.heightIn(min = if (m28Look()) 300.dp else 240.dp)
            ) {
              Box(Modifier.fillMaxWidth().heightIn(min = if (m28Look()) 252.dp else 192.dp)) {
                AnimatedContent(
                    targetState = flipped,
                    transitionSpec = {
                        if (themeController.reduceMotionEnabled) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            fadeIn(tween(220)) togetherWith fadeOut(tween(150))
                        }
                    },
                    label = "flip"
                ) { f ->
                    Column {
                        ReadingText(if (f) card.backAnswer else card.frontQuestion, accent = if (f) CalmSuccess else accent)
                        if (f && themeController.showMnemonicsAndMemoryTricks && com.example.data.curriculum.MnemonicPurge1406.display(card.memoryHook).isNotBlank()) {
                            Spacer(Modifier.height(16.dp))
                            QuietBox(title = "قلاب حافظه") { ReadingText(com.example.data.curriculum.MnemonicPurge1406.display(card.memoryHook), accent = accent) }
                        }
                        if (!f) {
                            Spacer(Modifier.height(20.dp))
                            Text(
                                "اول در ذهنت جواب بده، بعد روی کارت بزن.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
              }
            }
            if (m28Look()) {
                // m28: the deck at a glance under the card (the page was empty below it)
                Spacer(Modifier.height(16.dp))
                com.example.ui.calm.art.HeroStats(
                    listOf(
                        faDigits(deck.size) to "کارت در این دسته",
                        faDigits(index) to "مرور شده",
                        faDigits((deck.size - index).coerceAtLeast(0)) to "مانده"
                    ),
                    modifier = Modifier.testTag("flashcard_deck_stats")
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!flipped) {
                PrimaryAction("نمایش پاسخ", modifier = Modifier.fillMaxWidth()) { flipped = true }
            } else {
                SecondaryAction("بلد نبودم", modifier = Modifier.weight(1f)) {
                    viewModel.answerFlashcard(card, false); flipped = false; index++
                }
                PrimaryAction("بلد بودم", modifier = Modifier.weight(1f)) {
                    viewModel.answerFlashcard(card, true); flipped = false; index++
                }
            }
        }
    }
}

@Composable
fun QuizScreen(subjectId: String?, viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator, count: Int = 10) {
    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.ensurePracticeBankLoaded() }
    val quizSeed = rememberSaveable(subjectId) { Random.nextInt() }
    val n = count.coerceIn(1, 60)
    val questions = remember(subjectId, quizSeed, uiState.allQuizQuestions, n) {
        val pool = if (subjectId != null && FlashcardAndQuizBank.isGlobalQuizzes(uiState.allQuizQuestions)) {
            FlashcardAndQuizBank.quizQuestionsBySubject[subjectId].orEmpty()
        } else if (subjectId == null) {
            uiState.allQuizQuestions
        } else {
            uiState.allQuizQuestions.filter { matchesSubject(it.subjectId, subjectId) }
        }
        val valid = pool.filter { it.options.size >= 2 && it.correctOptionIndex in it.options.indices }
        val rng = Random(quizSeed)
        if (valid.size <= n) {
            valid.shuffled(rng)
        } else {
            val mutable = valid.toMutableList()
            for (i in 0 until n) {
                val j = rng.nextInt(i, mutable.size)
                val tmp = mutable[i]
                mutable[i] = mutable[j]
                mutable[j] = tmp
            }
            mutable.subList(0, n).toList()
        }
    }
    var index by rememberSaveable(subjectId, quizSeed) { mutableIntStateOf(0) }
    val answers = rememberSaveable(
        subjectId,
        quizSeed,
        saver = listSaver(
            save = { map -> map.entries.map { "${it.key}\u001F${it.value}" } },
            restore = { entries ->
                mutableStateMapOf<String, Int>().apply {
                    entries.forEach { raw ->
                        val sep = raw.lastIndexOf('\u001F')
                        if (sep > 0) {
                            val k = raw.substring(0, sep)
                            val v = raw.substring(sep + 1).toIntOrNull()
                            if (v != null) put(k, v)
                        }
                    }
                }
            }
        )
    ) { mutableStateMapOf<String, Int>() }
    val questionTimes = remember(subjectId, quizSeed) { mutableStateMapOf<String, Int>() }
    var questionStartMillis by remember(index, subjectId, quizSeed) {
        mutableStateOf(SystemClock.elapsedRealtime())
    }
    var submitted by rememberSaveable(subjectId, quizSeed) { mutableStateOf(false) }
    val title = subjectId?.let { SubjectCatalog.getSubjectById(it).shortTitle } ?: "همهٔ دروس"
    val accent = subjectId?.let { SubjectCatalog.getSubjectById(it).color } ?: MaterialTheme.colorScheme.primary

    Column(modifier = Modifier.fillMaxSize()) {
        BackHeader("آزمون کوتاه", subtitle = title, onBack = { nav.pop() })
        if (uiState.allQuizQuestions.isEmpty()) {
            QuietNote("در حال آماده کردن سؤال‌ها…")
            androidx.compose.material3.LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenPadding)
            )
            return@Column
        }
        if (questions.isEmpty()) {
            QuietNote("برای این درس سؤالی پیدا نشد.")
            return@Column
        }
        if (index >= questions.size) {
            androidx.compose.runtime.LaunchedEffect(questions) {
                if (!submitted) {
                    submitted = true
                    val attempt = buildQuizExamAttempt(
                        questions = questions,
                        answeredOptions = answers.toMap(),
                        subjectId = subjectId ?: "mixed",
                        title = "آزمون کوتاه $title",
                        questionTimesSeconds = questionTimes.toMap()
                    )
                    viewModel.submitExamAttempt(attempt)
                }
            }
            val correct = questions.count { answers[it.id] == it.correctOptionIndex }
            val avgSeconds = if (questionTimes.isNotEmpty()) questionTimes.values.average().toInt().coerceAtLeast(1) else 0
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(ScreenPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(24.dp))
                CalmCard(contentPadding = PaddingValues(24.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // v7 فوق‌گرافیکی ۲: صحنهٔ نتیجه (پرتو، هاله، حلقهٔ متحرک، ستاره، کاغذ رنگی)
                        com.example.ui.calm.art.ResultCelebration(
                            fraction = correct.toFloat() / questions.size,
                            label = "${faDigits(correct)} از ${faDigits(questions.size)}",
                            accent = accent
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            if (correct * 2 >= questions.size) "عالی بود! همین‌طور ادامه بده." else "اشکالی ندارد؛ با مرور درس‌ها بهتر می‌شود.",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(16.dp))
                        ResultStatRow(
                            correct = correct,
                            wrong = questions.count { answers[it.id] != null && answers[it.id] != it.correctOptionIndex },
                            skipped = questions.count { answers[it.id] == null }
                        )
                        if (avgSeconds > 0) {
                            Spacer(Modifier.height(12.dp))
                            StatusPill(
                                text = "میانگین سرعت پاسخ: ${faDigits(avgSeconds)} ثانیه به ازای هر سؤال",
                                color = accent
                            )
                        }
                        Spacer(Modifier.height(22.dp))
                        PrimaryAction("بازگشت", modifier = Modifier.fillMaxWidth()) { nav.pop() }
                    }
                }
            }
            return@Column
        }
        // Graphics Pro (2): نوار قطعه‌ای — هر سؤال یک قطعه با رنگ نتیجه‌اش (۱۶ سؤال یا کمتر)
        if (questions.size <= 16) {
            SegmentedProgress(
                states = questions.mapIndexed { qi, qq ->
                    val a = answers[qq.id]
                    when {
                        a != null && a == qq.correctOptionIndex -> SegmentState.CORRECT
                        a != null -> SegmentState.WRONG
                        qi == index -> SegmentState.CURRENT
                        qi < index -> SegmentState.SKIPPED
                        else -> SegmentState.PENDING
                    }
                },
                accent = accent,
                modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 10.dp)
            )
        } else {
            ThinProgress((index + 1f) / questions.size, modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 10.dp), height = 5.dp, barColor = accent)
        }
        // «سبک خواندن»: یک سؤال در هر کارت/صفحه یا فهرست جمع‌وجور. ثبت پاسخ و زمان دقیقاً همان کد پایین.
        val quizStyle = rememberReadingStyle().forCards()
        if (quizStyle != ReadingStyle.VERTICAL && questions.size > 1) {
            StyledQuiz(
                style = quizStyle,
                questions = questions,
                index = index,
                answers = answers,
                accent = accent,
                uiState = uiState,
                viewModel = viewModel,
                nav = nav,
                onIndex = { i -> index = i.coerceIn(0, questions.lastIndex) },
                onChoose = { qq, i ->
                    if ((answers[qq.id] ?: -1) == -1) {
                        val elapsedSec = ((SystemClock.elapsedRealtime() - questionStartMillis) / 1000L)
                            .toInt().coerceIn(1, 600)
                        questionTimes[qq.id] = elapsedSec
                        answers[qq.id] = i
                    }
                },
                onPrimary = { index++ }
            )
            return@Column
        }
        val q = questions[index]
        val chosen = answers[q.id] ?: -1
        val m28Quiz = m28Look()
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(ScreenPadding)
        ) {
            StatusPill(
                text = "سؤال ${faDigits(index + 1)} از ${faDigits(questions.size)}",
                color = accent
            )
            Spacer(Modifier.height(14.dp))
            LessonPartCard(LessonPart.CHECK, title = null, tag = "quiz_question_card") {
                val stem = remember(q.id, q.questionText) { com.example.data.exam.QuestionDisplayText.forQuestion(q.id, q.questionText) }
                // v78.2: چیدمان دفترچهٔ کنکور (موردها در سطر خود، بیت‌ها دو مصراع کنار هم)
                com.example.ui.quiz.BookletQuestionText(stem.text, MaterialTheme.typography.bodyLarge, MaterialTheme.colorScheme.onSurface, labelColor = accent) { s, _ -> ReadingText(s, accent = accent) }
                com.example.ui.answers.QuestionFigure(q.id, stem.figureDescription)
            }
            Spacer(Modifier.height(10.dp))
            var stuckLesson by remember(q.id) { mutableStateOf<com.example.data.curriculum.ZeroLesson?>(null) }
            StuckButton(modifier = Modifier.fillMaxWidth()) {
                stuckLesson = StuckResolver.lessonForQuestion(q, uiState.allLessons)
                if (stuckLesson == null) viewModel.showMessage("برای این سؤال درس مرتبطی پیدا نشد.")
            }
            stuckLesson?.let { related ->
                StuckOnTopicSheet(
                    lesson = related,
                    uiState = uiState,
                    onOpenLesson = { id -> stuckLesson = null; nav.push(Route.Lesson(id)) },
                    onDismiss = { stuckLesson = null }
                )
            }
            Spacer(Modifier.height(18.dp))
            com.example.ui.quiz.BookletOptions(q.options, gap = 8.dp, rowGap = 10.dp, overhead = 84.dp, compactOverhead = 56.dp) { i, cell, compact ->
                    val opt = q.options[i]
                    OptionCard(
                        text = opt,
                        modifier = cell,
                        compact = compact,
                        optionNumber = i + 1,
                        state = when {
                            chosen == -1 -> OptionState.IDLE
                            i == q.correctOptionIndex -> OptionState.CORRECT
                            i == chosen -> OptionState.WRONG
                            else -> OptionState.DIM
                        },
                        onClick = {
                            if (chosen == -1) {
                                val elapsedSec = ((SystemClock.elapsedRealtime() - questionStartMillis) / 1000L)
                                    .toInt().coerceIn(1, 600)
                                questionTimes[q.id] = elapsedSec
                                answers[q.id] = i
                            }
                        }
                    )
            }
            if (chosen != -1 && (q.zeroLevelSolution.isNotBlank() || q.shortcutTechnique.isNotBlank())) {
                Spacer(Modifier.height(18.dp))
                // پاسخ‌نامهٔ تمیز: تراشهٔ پاسخ درست، گام‌های راه حل، یک نکته، منبع کوچک (بدون پیوند خام و بدون زیرخط)
                LessonPartCard(LessonPart.SOLUTION, title = null) {
                    com.example.ui.answers.AnswerSheetBlock(q.zeroLevelSolution, q.shortcutTechnique, q.correctOptionIndex)
                }
            }
            if (m28Quiz) {
                // v69: «معلم ۲۸» QuizRun — the action sits right under the options (no empty gap above a pinned bar)
                Spacer(Modifier.height(16.dp))
                PrimaryAction(
                    if (chosen == -1) "رد شو" else if (index == questions.lastIndex) "دیدن نتیجه" else "سؤال بعدی",
                    modifier = Modifier.fillMaxWidth()
                ) { index++ }
            }
        }
        if (!m28Quiz) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 12.dp)) {
                PrimaryAction(
                    if (chosen == -1) "رد شو" else if (index == questions.lastIndex) "دیدن نتیجه" else "سؤال بعدی",
                    modifier = Modifier.fillMaxWidth()
                ) { index++ }
            }
        }
    }
}


/* ───────────── «سبک خواندن» برای فلش‌کارت و آزمون کوتاه (افزوده؛ حالت عمودی همان کد بالا) ───────────── */

/** روی یک فلش‌کارت: همان محتوای کارت بالا (پرسش/پاسخ، قلاب حافظه). */
@Composable
private fun FlashcardFace(
    card: com.example.data.curriculum.FlashcardItem,
    number: Int,
    total: Int,
    flipped: Boolean,
    recorded: Boolean,
    accent: Color,
    onFlip: () -> Unit
) {
    val themeController = LocalAppThemeController.current
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ReadingPill(text = "کارت ${faDigits(number)} از ${faDigits(total)}", color = accent)
            ReadingPill(
                text = if (recorded) "پاسخ ثبت شد" else if (flipped) "پاسخ" else "سؤال",
                color = if (flipped || recorded) CalmSuccess else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(14.dp))
        CalmCard(
            onClick = onFlip,
            accentBorder = if (flipped) CalmSuccess else accent,
            contentPadding = PaddingValues(24.dp),
            modifier = Modifier.heightIn(min = 240.dp).testTag("flashcard_face")
        ) {
            Box(Modifier.fillMaxWidth().heightIn(min = 192.dp)) {
                Column {
                    ReadingText(if (flipped) card.backAnswer else card.frontQuestion, accent = if (flipped) CalmSuccess else accent)
                    if (flipped && themeController.showMnemonicsAndMemoryTricks && com.example.data.curriculum.MnemonicPurge1406.display(card.memoryHook).isNotBlank()) {
                        Spacer(Modifier.height(16.dp))
                        QuietBox(title = "قلاب حافظه") { ReadingText(com.example.data.curriculum.MnemonicPurge1406.display(card.memoryHook), accent = accent) }
                    }
                    if (!flipped) {
                        Spacer(Modifier.height(20.dp))
                        Text(
                            "اول در ذهنت جواب بده، بعد روی کارت بزن.",
                            style = MaterialTheme.typography.bodyMedium.atLeast14(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/** دکمه‌های همان فلش‌کارت: «نمایش پاسخ» / «بلد نبودم»، «بلد بودم». کارتی که پاسخش ثبت شده دوباره ثبت نمی‌شود. */
@Composable
private fun FlashcardActions(flipped: Boolean, recorded: Boolean, isLast: Boolean, onFlip: () -> Unit, onAnswer: (Boolean) -> Unit, onNext: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        when {
            recorded -> PrimaryAction("کارت بعدی", modifier = Modifier.fillMaxWidth(), enabled = !isLast) { onNext() }
            !flipped -> PrimaryAction("نمایش پاسخ", modifier = Modifier.fillMaxWidth()) { onFlip() }
            else -> {
                SecondaryAction("بلد نبودم", modifier = Modifier.weight(1f)) { onAnswer(false) }
                PrimaryAction("بلد بودم", modifier = Modifier.weight(1f)) { onAnswer(true) }
            }
        }
    }
}

@Composable
private fun StyledFlashcards(
    style: ReadingStyle,
    deck: List<com.example.data.curriculum.FlashcardItem>,
    index: Int,
    flipped: Boolean,
    accent: Color,
    onIndex: (Int) -> Unit,
    onFlip: () -> Unit,
    onAnswer: (com.example.data.curriculum.FlashcardItem, Boolean) -> Unit
) {
    // کارت‌هایی که در همین دسته پاسخشان ثبت شد (فقط برای نمایش؛ از دوباره‌ثبت جلوگیری می‌کند).
    val recordedIds = rememberSaveable(deck.map { it.id }, saver = listSaver<androidx.compose.runtime.snapshots.SnapshotStateList<String>, String>(save = { it.toList() }, restore = { androidx.compose.runtime.mutableStateListOf<String>().apply { addAll(it) } })) {
        androidx.compose.runtime.mutableStateListOf<String>()
    }
    val answer: (com.example.data.curriculum.FlashcardItem, Boolean) -> Unit = { c, knew ->
        if (c.id !in recordedIds) { recordedIds.add(c.id); onAnswer(c, knew) }
    }
    val goNext: () -> Unit = { if (index < deck.lastIndex) onIndex(index + 1) }
    val keyScroll = remember { arrayOfNulls<androidx.compose.foundation.gestures.ScrollableState>(1) }
    RegisterCardKeys(
        enabled = true,
        scroll = { keyScroll[0] },
        onPrev = { if (index > 0) onIndex(index - 1) },
        onNext = { if (index < deck.lastIndex) onIndex(index + 1) },
        onConfirm = { if (!flipped) onFlip() }
    )
    val card = deck[index]
    val recorded = card.id in recordedIds
    Column(Modifier.fillMaxSize()) {
        when (style) {
            ReadingStyle.SWIPE -> {
                SyncedSwipePager(
                    count = deck.size,
                    index = index,
                    onIndexChange = onIndex,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    key = { deck[it].id }
                ) { p ->
                    val sc = rememberScrollState()
                    androidx.compose.runtime.SideEffect { if (p == index) keyScroll[0] = sc }
                    Column(Modifier.fillMaxSize().verticalScroll(sc).padding(ScreenPadding)) {
                        FlashcardFace(deck[p], p + 1, deck.size, flipped && p == index, deck[p].id in recordedIds, accent) { if (p == index) onFlip() }
                    }
                }
                PageDotsAndCounter(deck.size, index, accent, Modifier.padding(horizontal = ScreenPadding))
            }
            ReadingStyle.PAGED -> {
                val sc = rememberScrollState()
                androidx.compose.runtime.SideEffect { keyScroll[0] = sc }
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(sc).padding(ScreenPadding)) {
                    FlashcardFace(card, index + 1, deck.size, flipped, recorded, accent, onFlip)
                }
            }
            else -> {
                // فهرست جمع‌وجور: پرسش هر کارت؛ با لمس، فقط همان کارت باز می‌شود.
                val listState = androidx.compose.foundation.lazy.rememberLazyListState(initialFirstVisibleItemIndex = index)
                androidx.compose.runtime.SideEffect { keyScroll[0] = listState }
                val rm = com.example.ui.calm.art.reduceMotion()
                androidx.compose.runtime.LaunchedEffect(index) {
                    if (listState.layoutInfo.visibleItemsInfo.none { it.index == index && it.offset >= 0 }) {
                        if (rm) listState.scrollToItem(index) else listState.animateScrollToItem(index)
                    }
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth().testTag("reading_compact_list"),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(deck.size, key = { deck[it].id }) { i ->
                        val c = deck[i]
                        val open = i == index
                        val rec = c.id in recordedIds
                        CompactRowFrame(open, accent) {
                            CompactRowHeader(
                                title = c.frontQuestion.lineSequence().firstOrNull { it.isNotBlank() }?.trim() ?: "کارت ${faDigits(i + 1)}",
                                subtitle = "کارت ${faDigits(i + 1)} از ${faDigits(deck.size)}" + if (rec) " — پاسخ ثبت شد" else "",
                                expanded = open,
                                accent = accent,
                                leading = {
                                    Box(Modifier.size(32.dp).background(if (rec) CalmSuccess.copy(alpha = 0.15f) else accent.copy(alpha = 0.12f), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                                        Icon(if (rec) Icons.Filled.Check else Icons.Filled.Style, null, tint = if (rec) CalmSuccess else accent, modifier = Modifier.size(20.dp))
                                    }
                                }
                            ) { onIndex(i) }
                            if (open) {
                                Column(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 16.dp)) {
                                    FlashcardFace(c, i + 1, deck.size, flipped, rec, accent, onFlip)
                                    Spacer(Modifier.height(12.dp))
                                    FlashcardActions(flipped, rec, i == deck.lastIndex, onFlip, { knew -> answer(c, knew) }, goNext)
                                }
                            }
                        }
                    }
                }
            }
        }
        if (style != ReadingStyle.COMPACT) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(
                Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (style == ReadingStyle.PAGED) {
                    BigPrevNextBar(deck.size, index, accent, onPrev = { if (index > 0) onIndex(index - 1) }, onNext = { if (index < deck.lastIndex) onIndex(index + 1) })
                }
                FlashcardActions(flipped, recorded, index == deck.lastIndex, onFlip, { knew -> answer(card, knew) }, goNext)
            }
        }
    }
}

/** بدنهٔ یک سؤال آزمون کوتاه (همان اجزای نمای عمودی بالا). */
@Composable
private fun QuizQuestionBody(
    q: com.example.data.curriculum.QuizQuestionItem,
    number: Int,
    total: Int,
    chosen: Int,
    accent: Color,
    uiState: KonkoorUiState,
    viewModel: KonkoorViewModel,
    nav: CalmNavigator,
    onChoose: (Int) -> Unit
) {
    Column {
        ReadingPill(text = "سؤال ${faDigits(number)} از ${faDigits(total)}", color = accent)
        Spacer(Modifier.height(14.dp))
        LessonPartCard(LessonPart.CHECK, title = null, tag = "quiz_question_card") {
            val stem = remember(q.id, q.questionText) { com.example.data.exam.QuestionDisplayText.forQuestion(q.id, q.questionText) }
            com.example.ui.quiz.BookletQuestionText(stem.text, MaterialTheme.typography.bodyLarge, MaterialTheme.colorScheme.onSurface, labelColor = accent) { s, _ -> ReadingText(s, accent = accent) }
            com.example.ui.answers.QuestionFigure(q.id, stem.figureDescription)
        }
        Spacer(Modifier.height(10.dp))
        var stuckLesson by remember(q.id) { mutableStateOf<com.example.data.curriculum.ZeroLesson?>(null) }
        StuckButton(modifier = Modifier.fillMaxWidth()) {
            stuckLesson = StuckResolver.lessonForQuestion(q, uiState.allLessons)
            if (stuckLesson == null) viewModel.showMessage("برای این سؤال درس مرتبطی پیدا نشد.")
        }
        stuckLesson?.let { related ->
            StuckOnTopicSheet(
                lesson = related,
                uiState = uiState,
                onOpenLesson = { id -> stuckLesson = null; nav.push(Route.Lesson(id)) },
                onDismiss = { stuckLesson = null }
            )
        }
        Spacer(Modifier.height(18.dp))
        com.example.ui.quiz.BookletOptions(q.options, gap = 8.dp, rowGap = 10.dp, overhead = 84.dp, compactOverhead = 56.dp) { i, cell, compact ->
                OptionCard(
                    text = q.options[i],
                    modifier = cell,
                    compact = compact,
                    optionNumber = i + 1,
                    state = when {
                        chosen == -1 -> OptionState.IDLE
                        i == q.correctOptionIndex -> OptionState.CORRECT
                        i == chosen -> OptionState.WRONG
                        else -> OptionState.DIM
                    },
                    onClick = { onChoose(i) }
                )
        }
        if (chosen != -1 && (q.zeroLevelSolution.isNotBlank() || q.shortcutTechnique.isNotBlank())) {
            Spacer(Modifier.height(18.dp))
            LessonPartCard(LessonPart.SOLUTION, title = null) {
                com.example.ui.answers.AnswerSheetBlock(q.zeroLevelSolution, q.shortcutTechnique, q.correctOptionIndex)
            }
        }
    }
}

@Composable
private fun StyledQuiz(
    style: ReadingStyle,
    questions: List<com.example.data.curriculum.QuizQuestionItem>,
    index: Int,
    answers: Map<String, Int>,
    accent: Color,
    uiState: KonkoorUiState,
    viewModel: KonkoorViewModel,
    nav: CalmNavigator,
    onIndex: (Int) -> Unit,
    onChoose: (com.example.data.curriculum.QuizQuestionItem, Int) -> Unit,
    onPrimary: () -> Unit
) {
    val keyScroll = remember { arrayOfNulls<androidx.compose.foundation.gestures.ScrollableState>(1) }
    RegisterCardKeys(
        enabled = true,
        scroll = { keyScroll[0] },
        onPrev = { if (index > 0) onIndex(index - 1) },
        onNext = { if (index < questions.lastIndex) onIndex(index + 1) },
        onConfirm = onPrimary
    )
    val q = questions[index]
    val chosen = answers[q.id] ?: -1
    Column(Modifier.fillMaxSize()) {
        when (style) {
            ReadingStyle.SWIPE -> {
                SyncedSwipePager(
                    count = questions.size,
                    index = index,
                    onIndexChange = onIndex,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    key = { questions[it].id }
                ) { p ->
                    val sc = rememberScrollState()
                    androidx.compose.runtime.SideEffect { if (p == index) keyScroll[0] = sc }
                    val pq = questions[p]
                    Column(Modifier.fillMaxSize().verticalScroll(sc).padding(ScreenPadding)) {
                        QuizQuestionBody(pq, p + 1, questions.size, answers[pq.id] ?: -1, accent, uiState, viewModel, nav) { i -> if (p == index) onChoose(pq, i) }
                    }
                }
                PageDotsAndCounter(questions.size, index, accent, Modifier.padding(horizontal = ScreenPadding))
            }
            ReadingStyle.PAGED -> {
                val sc = rememberScrollState()
                androidx.compose.runtime.SideEffect { keyScroll[0] = sc }
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(sc).padding(ScreenPadding)) {
                    QuizQuestionBody(q, index + 1, questions.size, chosen, accent, uiState, viewModel, nav) { i -> onChoose(q, i) }
                }
            }
            else -> {
                val listState = androidx.compose.foundation.lazy.rememberLazyListState(initialFirstVisibleItemIndex = index)
                androidx.compose.runtime.SideEffect { keyScroll[0] = listState }
                val rm = com.example.ui.calm.art.reduceMotion()
                androidx.compose.runtime.LaunchedEffect(index) {
                    if (listState.layoutInfo.visibleItemsInfo.none { it.index == index && it.offset >= 0 }) {
                        if (rm) listState.scrollToItem(index) else listState.animateScrollToItem(index)
                    }
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth().testTag("reading_compact_list"),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(questions.size, key = { questions[it].id }) { i ->
                        val qq = questions[i]
                        val a = answers[qq.id]
                        val open = i == index
                        CompactRowFrame(open, accent) {
                            CompactRowHeader(
                                title = "سؤال ${faDigits(i + 1)} از ${faDigits(questions.size)}",
                                subtitle = remember(qq.id) { com.example.data.exam.QuestionDisplayText.forQuestion(qq.id, qq.questionText).text.lineSequence().firstOrNull { it.isNotBlank() }?.trim() },
                                expanded = open,
                                accent = accent,
                                leading = {
                                    val stateColor = when {
                                        a == null -> accent
                                        a == qq.correctOptionIndex -> CalmSuccess
                                        else -> MaterialTheme.colorScheme.error
                                    }
                                    Box(Modifier.size(32.dp).background(stateColor.copy(alpha = 0.14f), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.Quiz, null, tint = stateColor, modifier = Modifier.size(20.dp))
                                    }
                                }
                            ) { onIndex(i) }
                            if (open) {
                                Column(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 16.dp)) {
                                    QuizQuestionBody(qq, i + 1, questions.size, a ?: -1, accent, uiState, viewModel, nav) { opt -> onChoose(qq, opt) }
                                }
                            }
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Column(
            Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (style == ReadingStyle.PAGED) {
                BigPrevNextBar(questions.size, index, accent, onPrev = { if (index > 0) onIndex(index - 1) }, onNext = { if (index < questions.lastIndex) onIndex(index + 1) })
            }
            PrimaryAction(
                if (chosen == -1) "رد شو" else if (index == questions.lastIndex) "دیدن نتیجه" else "سؤال بعدی",
                modifier = Modifier.fillMaxWidth()
            ) { onPrimary() }
        }
    }
}


/**
 * m28 (restyle «عین معلم ۲۸»): the practice tab in the «آزمون» look — hero header with the smart-review card,
 * each practice door as its own «معلم ۲۸» list card (duotone icon badge), the «بیشتر» fold, then «تست هر درس»
 * with one subject tile per subject (→ that subject's short quiz). Every door and test tag of the classic tab is kept.
 */
@Composable
private fun M28PracticeScreen(
    queueSize: Int,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    asPage: Boolean,
    memoNext: com.example.data.curriculum.ZeroLesson?
) {
    val colors = MaterialTheme.colorScheme
    val subjects = remember(uiState.subjects) { uiState.subjects.filter { it.id != "farhangian" } }
    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        item(key = "practice_content") {
            Column(Modifier.fillMaxWidth()) {
                com.example.ui.m28.HeroHeader(
                    title = "تمرین و آزمون",
                    subtitle = "مرور هوشمند، تست و فلش‌کارت",
                    onBack = if (asPage) ({ nav.pop() }) else null
                ) {
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { nav.push(Route.PickSubject(forQuiz = true)) },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("practice_m28_quick_quiz")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("آزمون کوتاه از یک درس", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                }
                CalmCard(
                    modifier = Modifier
                        .padding(horizontal = ScreenPadding, vertical = 6.dp)
                        .testTag("practice_hero"),
                    accentBorder = colors.tertiary,
                    contentPadding = PaddingValues(16.dp)
                ) {
                  androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
                    // narrow screens / large text: the button goes under the title instead of squeezing it word by word
                    val stacked = maxWidth.value < 300f * androidx.compose.ui.platform.LocalDensity.current.fontScale
                    val reviewButton: @Composable (Modifier) -> Unit = { m ->
                        Button(
                            onClick = { nav.push(Route.Review) },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.tertiary, contentColor = com.example.ui.m28.readableOn(colors.tertiary)),
                            modifier = m.heightIn(min = 48.dp).testTag("practice_review_button")
                        ) {
                            Text(if (queueSize == 0) "وضعیت مرور" else "شروع مرور", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            com.example.ui.m28.ColorEmblem(com.example.ui.m28.AppIcons.Review, colors.tertiary, 46.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("مرور هوشمند امروز", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = colors.onSurface)
                                Text(
                                    if (queueSize == 0) "امروز مروری نمانده" else "${faDigits(queueSize)} مورد برای مرور",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                            if (!stacked) {
                                Spacer(Modifier.width(8.dp))
                                reviewButton(Modifier)
                            }
                        }
                        if (stacked) {
                            Spacer(Modifier.height(10.dp))
                            reviewButton(Modifier.fillMaxWidth())
                        }
                    }
                  }
                }
                Spacer(Modifier.height(4.dp))
                val h = com.example.ui.m28.IdentityBands
                com.example.ui.m28.M28ListCard(com.example.ui.m28.AppIcons.Test, "آزمون کوتاه", "۱۰ سؤال تستی با پاسخ تشریحی", h[3], Modifier.testTag("practice_quiz")) {
                    nav.push(Route.PickSubject(forQuiz = true))
                }
                com.example.ui.m28.M28ListCard(com.example.ui.m28.AppIcons.Flash, "فلش‌کارت", "مرور سریع نکات و رمزها", h[8 % h.size], Modifier.testTag("practice_flash")) {
                    nav.push(Route.PickSubject(forQuiz = false))
                }
                com.example.ui.m28.M28ListCard(com.example.ui.m28.AppIcons.Memo, "حفظ‌کردنی‌ها", "نکات قطعی کتاب‌ها به تفکیک هر درس", h[5], Modifier.testTag("practice_memo_row")) {
                    nav.push(Route.Memorize(null))
                }
                com.example.ui.m28.M28ListCard(com.example.ui.m28.AppIcons.Past, "کنکور و نهایی", "آرشیو دفترچه سال‌های قبل", h[2], Modifier.testTag("practice_exam")) {
                    nav.push(Route.Tool(ToolId.EXAM_ARCHIVE))
                }
                MoreFold("practice_more_fold", Modifier.padding(top = 6.dp)) {
                    com.example.ui.m28.M28ListCard(com.example.ui.m28.AppIcons.Roadmap, "سنجش سطح", "تشخیص نقطهٔ شروع دقیق", h[0], Modifier.testTag("practice_diag")) {
                        nav.push(Route.Tool(ToolId.DIAGNOSTIC))
                    }
                    Spacer(Modifier.height(8.dp))
                    MemorizablesQuickCard(nextLesson = memoNext, nav = nav)
                }
            }
        }
        if (subjects.isNotEmpty()) {
            item(key = "m28_subject_quiz_title") { com.example.ui.m28.SectionTitle("تست هر درس") }
            items(subjects, key = { "m28_quiz_${it.id}" }) { meta ->
                com.example.ui.m28.M28SubjectTile(
                    id = meta.id,
                    title = meta.shortTitle.ifBlank { meta.title },
                    line = "آزمون کوتاه همین درس با پاسخ تشریحی",
                    progress = null,
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp).testTag("practice_subject_quiz_${meta.id}"),
                    onClick = { nav.push(Route.Quiz(meta.id)) }
                )
            }
        }
    }
}
