package com.example.ui.calm

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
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
fun PracticeScreen(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val queue by viewModel.adaptiveReviewQueue.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.red < 0.5f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 36.dp)
    ) {
        ScreenTitle(
            title = "تمرین و آزمون",
            subtitle = "تثبیت درس‌ها با مرور هوشمند، تست و فلش‌کارت",
            art = { m -> com.example.ui.calm.art.PracticeTargetArt(m) }
        )
        Spacer(Modifier.height(6.dp))

        // ── کارت ویژهٔ مرور امروز ──
        val reviewStart = if (isDark) Color(0xFF1E3A5F) else Color(0xFF0F766E)
        val reviewEnd = if (isDark) Color(0xFF111D35) else Color(0xFF134E4A)
        Surface(
            onClick = { nav.push(Route.Review) },
            shape = RoundedCornerShape(24.dp),
            color = Color.Transparent,
            shadowElevation = if (isDark) 0.dp else 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ScreenPadding)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(reviewStart, reviewEnd)))
                    .drawBehind {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = size.maxDimension * 0.35f,
                            center = Offset(size.width * 0.1f, size.height * 0.15f)
                        )
                    }
                    .padding(20.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Autorenew,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "مرور هوشمند امروز",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "یادآوری فاصله‌دار (جعبه لایتنر)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.82f)
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = if (queue.isEmpty()) "خالی" else "${faDigits(queue.size)} مورد",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { nav.push(Route.Review) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = reviewEnd
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text(
                            text = if (queue.isEmpty()) "مشاهدهٔ وضعیت مرور" else "شروع مرور امروز",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        SectionLabel("انواع تمرین")

        // ── شبکهٔ ۲×۲ حالت‌های تمرین ──
        Column(
            modifier = Modifier.padding(horizontal = ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PracticeGridCard(
                    title = "آزمون کوتاه",
                    subtitle = "۱۰ سؤال تستی با پاسخ تشریحی",
                    icon = Icons.Filled.Quiz,
                    accent = Color(0xFF2563EB),
                    modifier = Modifier.weight(1f),
                    onClick = { nav.push(Route.PickSubject(forQuiz = true)) }
                )
                PracticeGridCard(
                    title = "فلش‌کارت",
                    subtitle = "مرور سریع نکات و رمزها",
                    icon = Icons.Filled.Style,
                    accent = Color(0xFF7C3AED),
                    modifier = Modifier.weight(1f),
                    onClick = { nav.push(Route.PickSubject(forQuiz = false)) }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PracticeGridCard(
                    title = "کنکور و فرهنگیان",
                    subtitle = "آرشیو دفترچه ۹۸ تا ۱۴۰۶",
                    icon = Icons.AutoMirrored.Filled.Assignment,
                    accent = Color(0xFFD97706),
                    modifier = Modifier.weight(1f),
                    onClick = { nav.push(Route.Tool(ToolId.EXAM_ARCHIVE, "konkoor")) }
                )
                PracticeGridCard(
                    title = "امتحانات نهایی",
                    subtitle = "دفترچه ۲۰ نمره و تراز ۶۰٪",
                    icon = Icons.Filled.School,
                    accent = Color(0xFF0891B2),
                    modifier = Modifier.weight(1f),
                    onClick = { nav.push(Route.Tool(ToolId.EXAM_ARCHIVE, "nahaee")) }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PracticeGridCard(
                    title = "سنجش سطح",
                    subtitle = "تشخیص نقطهٔ شروع دقیق",
                    icon = Icons.Filled.TrackChanges,
                    accent = Color(0xFF059669),
                    modifier = Modifier.weight(1f),
                    onClick = { nav.push(Route.Tool(ToolId.DIAGNOSTIC)) }
                )
                PracticeGridCard(
                    title = "آزمایشگاه یادگیری",
                    subtitle = "تمرین تعاملی عروض و عربی",
                    icon = Icons.Filled.Science,
                    accent = Color(0xFFDB2777),
                    modifier = Modifier.weight(1f),
                    onClick = { nav.push(Route.Tool(ToolId.LABS)) }
                )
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
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    CalmCard(
        modifier = modifier,
        onClick = onClick,
        accentBorder = accent,
        contentPadding = PaddingValues(15.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SvgIconBox(icon = icon, tint = accent, size = 44.dp, iconSize = 23.dp)
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.onSurfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ReviewScreen(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val queue by viewModel.adaptiveReviewQueue.collectAsStateWithLifecycle()
    val lessonById = remember(uiState.allLessons) {
        if (uiState.allLessons === FlashcardAndQuizBank.allLessons) FlashcardAndQuizBank.lessonsById
        else uiState.allLessons.associateBy { it.id }
    }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp)) {
        item { BackHeader("مرور امروز", subtitle = if (queue.isEmpty()) null else "${faDigits(queue.size)} مورد", onBack = { nav.pop() }) }
        if (queue.isEmpty()) {
            item { EmptyStateView("برای امروز مروری نمانده. فردا دوباره سر بزن.", art = { m -> com.example.ui.calm.art.TrophyArt(m) }) }
        }
        items(queue, key = { it.itemId }) { card ->
            val lesson = lessonById[card.topicId]
            val subject = SubjectCatalog.getSubjectById(card.subjectId)
            val title = lesson?.title ?: subject.shortTitle
            CalmCard(
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp),
                accentBorder = subject.color
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SubjectSvgBadge(subjectId = subject.id, size = 40.dp, iconSize = 20.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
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

private fun matchesSubject(raw: String, target: String?): Boolean =
    target == null || SubjectCatalog.getSubjectById(raw).id == target

@Composable
fun FlashcardScreen(subjectId: String?, viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val deck = remember(subjectId, uiState.allFlashcards) {
        val pool = if (subjectId != null && uiState.allFlashcards === FlashcardAndQuizBank.flashcards) {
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
                Spacer(Modifier.height(28.dp))
                ProgressRing(1f, size = 104.dp, stroke = 9.dp, label = "۱۰۰٪", barColor = CalmSuccess)
                Spacer(Modifier.height(18.dp))
                Text("این دسته تمام شد!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(18.dp))
                PrimaryAction("بازگشت", modifier = Modifier.fillMaxWidth()) { nav.pop() }
            }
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
                modifier = Modifier.heightIn(min = 240.dp)
            ) {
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
                        if (f && themeController.showMnemonicsAndMemoryTricks && card.memoryHook.isNotBlank()) {
                            Spacer(Modifier.height(16.dp))
                            QuietBox(title = "قلاب حافظه") { ReadingText(card.memoryHook, accent = accent) }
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
fun QuizScreen(subjectId: String?, viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val quizSeed = rememberSaveable(subjectId) { Random.nextInt() }
    val questions = remember(subjectId, quizSeed, uiState.allQuizQuestions) {
        val pool = if (subjectId != null && uiState.allQuizQuestions === FlashcardAndQuizBank.quizQuestions) {
            FlashcardAndQuizBank.quizQuestionsBySubject[subjectId].orEmpty()
        } else if (subjectId == null) {
            uiState.allQuizQuestions
        } else {
            uiState.allQuizQuestions.filter { matchesSubject(it.subjectId, subjectId) }
        }
        val valid = pool.filter { it.options.size >= 2 && it.correctOptionIndex in it.options.indices }
        val rng = Random(quizSeed)
        if (valid.size <= 10) {
            valid.shuffled(rng)
        } else {
            val mutable = valid.toMutableList()
            for (i in 0 until 10) {
                val j = rng.nextInt(i, mutable.size)
                val tmp = mutable[i]
                mutable[i] = mutable[j]
                mutable[j] = tmp
            }
            mutable.subList(0, 10).toList()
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
                        ProgressRing(
                            fraction = correct.toFloat() / questions.size,
                            size = 124.dp,
                            stroke = 10.dp,
                            label = "${faDigits(correct)} از ${faDigits(questions.size)}",
                            barColor = if (correct * 2 >= questions.size) CalmSuccess else accent
                        )
                        Spacer(Modifier.height(20.dp))
                        Text(
                            if (correct * 2 >= questions.size) "عالی بود! همین‌طور ادامه بده." else "اشکالی ندارد؛ با مرور درس‌ها بهتر می‌شود.",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        if (avgSeconds > 0) {
                            Spacer(Modifier.height(8.dp))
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
        ThinProgress((index + 1f) / questions.size, modifier = Modifier.padding(horizontal = ScreenPadding), height = 5.dp, barColor = accent)
        val q = questions[index]
        val chosen = answers[q.id] ?: -1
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
            ReadingText(q.questionText, accent = accent)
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
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                q.options.forEachIndexed { i, opt ->
                    OptionCard(
                        text = opt,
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
            }
            if (chosen != -1 && q.zeroLevelSolution.isNotBlank()) {
                Spacer(Modifier.height(18.dp))
                QuietBox(title = "توضیح ساده") { ReadingText(q.zeroLevelSolution, accent = accent) }
                if (q.shortcutTechnique.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    QuietBox(title = "راه میان‌بر") { ReadingText(q.shortcutTechnique, accent = accent) }
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 12.dp)) {
            PrimaryAction(
                if (chosen == -1) "رد شو" else if (index == questions.lastIndex) "دیدن نتیجه" else "سؤال بعدی",
                modifier = Modifier.fillMaxWidth()
            ) { index++ }
        }
    }
}
