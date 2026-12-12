package com.example.ui.calm

import com.example.ui.calm.art.sharedArt
import com.example.ui.calm.art.lessonArtKey

import com.example.ui.calm.reading.applyMarks
import com.example.ui.calm.reading.markerTints
import com.example.ui.calm.reading.importantUnderlines

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.ui.svgtext.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.WorkedExample
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.ZeroStep
import com.example.data.curriculum.getPrerequisiteLinks
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.components.BidiFormatter
import com.example.ui.components.LessonInteractiveVisualCard
import com.example.ui.components.SmartDiagramAndFormulaBlock
import com.example.ui.theme.LocalAppThemeController

/** هر بخش درس فقط یک ایده است. */
private sealed interface LessonSection {
    data object Intro : LessonSection
    data class Step(val index: Int, val total: Int, val step: ZeroStep, val withDiagram: Boolean) : LessonSection
    data class Example(val index: Int, val example: WorkedExample) : LessonSection
    data class Summary(
        val points: List<String>,
        val formulas: List<String>,
        val memoryHooks: List<String>,
        val traps: List<String>,
        val glossary: List<com.example.data.curriculum.GlossaryItem>
    ) : LessonSection
    data object Check : LessonSection
}

private fun buildSections(lesson: ZeroLesson): List<LessonSection> = buildList {
    add(LessonSection.Intro)
    val steps = lesson.steps.filter { it.title.isNotBlank() || it.simpleExplanation.isNotBlank() }
    val showDiagram = com.example.ui.components.hasMatchingInteractiveDiagram(lesson)
    steps.forEachIndexed { i, s -> add(LessonSection.Step(i, steps.size, s, withDiagram = showDiagram && i == 0)) }
    lesson.workedExamples.filter { it.question.isNotBlank() }.forEachIndexed { i, e -> add(LessonSection.Example(i, e)) }
    // v7 درس مصوّر: «فرمول‌های طلایی» جدا از نکته‌ها و با کارت طلایی؛ کلید «حفظ شد» همان قبلی می‌ماند.
    val formulas = lesson.goldenFormulas.map { it.trim() }.filter { it.isNotBlank() }.distinct()
    val points = lesson.keyPoints.map { it.trim() }.filter { it.isNotBlank() && it !in formulas }.distinct()
    val memoryHooks = lesson.steps.map { com.example.data.curriculum.MnemonicPurge1406.display(it.memoryTrick) }.filter { it.isNotBlank() }.distinct()
    val traps = (lesson.examTraps + lesson.workedExamples.map { it.commonTrapAlert })
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinct()
    val glossary = lesson.glossary.filter { it.term.isNotBlank() && it.meaning.isNotBlank() }
    if (points.isNotEmpty() || formulas.isNotEmpty() || memoryHooks.isNotEmpty() || traps.isNotEmpty() || glossary.isNotEmpty()) {
        add(LessonSection.Summary(points, formulas, memoryHooks, traps, glossary))
    }
    if (lesson.miniCheck.question.isNotBlank() && lesson.miniCheck.options.size >= 2) add(LessonSection.Check)
}

private fun sectionShortLabel(section: LessonSection): String = when (section) {
    LessonSection.Intro -> "مقدمه"
    is LessonSection.Step -> "گام ${faDigits(section.index + 1)}"
    is LessonSection.Example -> "مثال ${faDigits(section.index + 1)}"
    is LessonSection.Summary -> "جمع‌بندی"
    LessonSection.Check -> "سؤال پایانی"
}

private fun sectionPart(section: LessonSection): LessonPart = when (section) {
    LessonSection.Intro -> LessonPart.INTRO
    is LessonSection.Step -> LessonPart.STEP
    is LessonSection.Example -> LessonPart.EXAMPLE
    is LessonSection.Summary -> LessonPart.SUMMARY
    LessonSection.Check -> LessonPart.CHECK
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun LessonReaderScreen(lessonId: String, viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val lessonById = remember(uiState.allLessons) {
        if (FlashcardAndQuizBank.isGlobalCatalog(uiState.allLessons)) FlashcardAndQuizBank.lessonsById
        else uiState.allLessons.associateBy { it.id }
    }
    // fast-startup: درس از فهرست آماده یا درسِ بارگذاری‌شده؛ در غیر این صورت روی Dispatchers.Default پیدا/ساخته می‌شود.
    val lookup = rememberLessonLookup(lessonId, lessonById)
    val raw = lookup.lesson
    val isOptional = remember(raw?.id) { raw != null && com.example.data.catalog.OptionalLibrary1406.isOptional(raw.id) }
    if (raw == null) {
        Column(Modifier.fillMaxSize()) {
            BackHeader("درس", onBack = { nav.pop() })
            if (lookup.loading) CatalogLoadingSkeleton() else QuietNote("این درس پیدا نشد.")
        }
        return
    }
    // بدنهٔ غنی‌شدهٔ درس (پردازش عربی و پر کردن گام‌ها) روی Dispatchers.Default؛ بار دوم از کش، بی‌درنگ.
    val enriched by androidx.compose.runtime.produceState(FlashcardAndQuizBank.enrichedLessonIfReady(raw.id), raw.id) {
        if (value == null) {
            value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                runCatching { FlashcardAndQuizBank.getEnrichedLesson(raw) }.getOrDefault(raw)
            }
        }
    }
    val enrichedNow = enriched
    if (enrichedNow == null) {
        Column(Modifier.fillMaxSize()) {
            BackHeader(raw.title, onBack = { nav.pop() })
            CatalogLoadingSkeleton()
        }
        return
    }
    val lesson: ZeroLesson = enrichedNow
    val sections = remember(lesson.id) { buildSections(lesson) }
    val subject = remember(lesson.id) { SubjectCatalog.getSubjectById(lesson.normalizedSubjectId()) }
    val progress = uiState.lessonProgressMap[lesson.id]
    val accent = MaterialTheme.colorScheme.primary

    var index by rememberSaveable(lesson.id) { mutableIntStateOf(0) }
    var finished by rememberSaveable(lesson.id) { mutableStateOf(false) }
    var chosenOption by rememberSaveable(lesson.id) { mutableIntStateOf(-1) }

    val prefs = LocalCalmPrefs.current
    // crash-jank-fix: پیش‌نیازها و «مسیر» (پیمایش کل فهرست درس‌ها) دیگر در اولین فریمِ گذار روی ترد UI ساخته
    // نمی‌شوند؛ روی Dispatchers.Default محاسبه و پس از آماده شدن نشان داده می‌شوند (تا آن لحظه: درس بعدیِ همان کتاب).
    val prerequisiteLinks by androidx.compose.runtime.produceState(
        emptyList<com.example.data.curriculum.LessonPrerequisiteLink>(), lesson.id, uiState.allLessons
    ) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            runCatching { lesson.getPrerequisiteLinks(uiState.allLessons) }.getOrDefault(emptyList())
        }
    }
    val pathInfo by androidx.compose.runtime.produceState<Pair<Boolean, ZeroLesson?>?>(
        null, lesson.id, prefs.startStage, uiState.allLessons, uiState.lessonProgressMap
    ) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            runCatching {
                val path = buildPathState(prefs.startStage, uiState.allLessons, lessonById, uiState.lessonProgressMap)
                path.steps.any { s -> s.lessons.any { it.id == lesson.id } } to path.nextLesson
            }.getOrNull()
        }
    }
    val inPath = pathInfo?.first == true
    val siblingSource = rememberSubjectLessonsSource(raw.normalizedSubjectId(), uiState.allLessons)
    val siblings = remember(lesson.id, siblingSource) {
        if (isOptional) com.example.data.catalog.OptionalLibrary1406.siblingsOf(raw.id) else orderedSiblings(raw, siblingSource)
    }
    val siblingNext = remember(siblings, lesson.id) {
        val i = siblings.indexOfFirst { it.id == lesson.id }
        if (i >= 0) siblings.getOrNull(i + 1) else null
    }
    val nextLesson = if (inPath) pathInfo?.second?.takeIf { it.id != lesson.id } ?: siblingNext else siblingNext
    // پیش‌ساخت درس‌های همسایه تا «بعدی/قبلی» بی‌درنگ باز شوند.
    androidx.compose.runtime.LaunchedEffect(lesson.id, siblings, nextLesson?.id) {
        val i = siblings.indexOfFirst { it.id == lesson.id }
        FlashcardAndQuizBank.prefetchEnriched(
            listOfNotNull(nextLesson, siblings.getOrNull(i + 1), if (i > 0) siblings.getOrNull(i - 1) else null).distinctBy { it.id }
        )
    }
    val appContext = androidx.compose.ui.platform.LocalContext.current.applicationContext
    val marksStore = remember(appContext) { lessonMarksStoreFor(appContext) }
    val markScope = remember(lesson.id, marksStore) { LessonMarkScope(lesson.id, marksStore) }

    // ── واژه‌نامهٔ سراسری: اصطلاح‌های فنی این درس لمس‌پذیر می‌شوند (ساخت در پس‌زمینه) ──
    var glossaryEntry by remember(lesson.id) { mutableStateOf<GlossaryEntry?>(null) }
    val glossaryData by androidx.compose.runtime.produceState<Pair<Map<String, GlossaryEntry>, List<String>>?>(null, lesson.id, uiState.allLessons) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            runCatching {
                val idx = GlossaryIndex.build(uiState.allLessons)
                idx to GlossaryIndex.termsInLesson(lesson, idx)
            }.getOrNull()
        }
    }
    val glossaryLookup = remember(glossaryData) {
        glossaryData?.let { (idx, terms) -> GlossaryLookup(idx, terms) { e -> glossaryEntry = e } }
    }
    glossaryEntry?.let { e ->
        GlossarySheet(
            entry = e,
            currentLessonId = lesson.id,
            onOpenLesson = { id -> glossaryEntry = null; if (id != lesson.id) nav.push(Route.Lesson(id)) },
            onDismiss = { glossaryEntry = null }
        )
    }

    androidx.compose.runtime.CompositionLocalProvider(LocalLessonMarks provides markScope, LocalGlossary provides glossaryLookup) {
    if (com.example.ui.theme.isWashUi()) {
        // redesign-wash: همان بخش‌ها و همان وضعیت، داخل خوانندهٔ «موج رنگ» با شش حالت خواندن.
        WashLessonReaderBody(
            lesson = lesson,
            sections = sections,
            subjectId = subject.id,
            index = index,
            onIndexChange = { index = it.coerceIn(0, (sections.size - 1).coerceAtLeast(0)) },
            finished = finished,
            onFinish = {
                viewModel.saveLessonState(
                    lesson,
                    true,
                    progress?.isBookmarked ?: false,
                    progress?.userNote ?: "",
                    progress?.masteryPercent ?: 0
                )
                finished = true
            },
            chosenOption = chosenOption,
            onChoose = { opt ->
                if (chosenOption == -1) {
                    chosenOption = opt
                    viewModel.recordMiniCheckAttempt(lesson, opt == lesson.miniCheck.correctIndex)
                }
            },
            isOptional = isOptional,
            bookmarked = progress?.isBookmarked == true,
            onToggleBookmark = { viewModel.toggleBookmark(lesson) },
            nextLesson = nextLesson,
            prerequisiteLinks = prerequisiteLinks,
            glossary = glossaryLookup,
            viewModel = viewModel,
            uiState = uiState,
            nav = nav,
            lessonById = lessonById
        )
    } else {
    Column(modifier = Modifier.fillMaxSize()) {
        // ── سربرگ آرام با آیکون SVG درس ──
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { nav.pop() }) {
                Icon(Icons.Outlined.Close, contentDescription = "بستن درس", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            SubjectSvgBadge(
                subjectId = subject.id,
                size = 28.dp,
                iconSize = 16.dp
            )
            Spacer(Modifier.size(10.dp))
            // مسیر راهنما (breadcrumb): درس ‹ فصل
            Column(Modifier.weight(1f)) {
                Text(
                    remember(lesson.id) { lessonBreadcrumb(lesson, subject.id) },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                // سطر دوم (فصل/کتاب) حذف شد: همین اطلاعات زیر عنوان درس آمده و سربرگ شلوغ می‌شد.
            }
            // حفظ‌کردنی‌های همین درس (پیش از مطالعه)
            IconButton(
                onClick = { nav.push(Route.LessonMemorize(lesson.id)) },
                modifier = Modifier.testTag("lesson_memorize_btn")
            ) {
                Icon(
                    androidx.compose.material.icons.Icons.Outlined.Lightbulb,
                    contentDescription = "حفظ‌کردنی‌های این درس",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            val bookmarked = progress?.isBookmarked == true
            IconButton(onClick = { viewModel.toggleBookmark(lesson) }) {
                Icon(
                    if (bookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "نشان کردن",
                    tint = if (bookmarked) accent else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        // ── v7 درس مصوّر: نشانگر گام‌ها (هر بخش به رنگ نوع خودش) ──
        val parts = remember(sections) { sections.map { sectionPart(it) } }
        var showOutline by remember { mutableStateOf(false) }
        LessonStepTrack(
            parts = parts,
            current = index,
            finished = finished,
            modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 2.dp),
            onClick = if (!finished && sections.size > 1) ({ showOutline = true }) else null
        )
        if (isOptional) {
            OptionalBadge(Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp))
        }

        // ── عنوان بخش فعلی + «مشکل دارم / پیش‌نیازها» + فهرست بخش‌ها، در یک ردیف ──
        var showStuck by remember(lesson.id) { mutableStateOf(false) }
        val hasPrerequisites = remember(lesson.id, uiState.allLessons) {
            runCatching { StuckResolver.hasAnyLink(lesson, uiState.allLessons) }.getOrDefault(false)
        }
        val previousLessonId = nav.stack.getOrNull(nav.stack.lastIndex - 1)?.let { it as? Route.Lesson }?.lessonId
        val previousTitle = remember(previousLessonId) { previousLessonId?.let { lessonById[it]?.title } }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = ScreenPadding, end = 4.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!finished && sections.isNotEmpty()) {
                val part = parts[index]
                com.example.ui.calm.art.GlyphBadge(part.glyph, lessonPartAccent(part), size = 24.dp)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${sectionShortLabel(sections[index])} · ${faDigits(index + 1)} از ${faDigits(sections.size)}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = lessonPartAccent(part),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            } else {
                Spacer(Modifier.weight(1f))
            }
            // main 80655eb: «مشکل دارم / پیش‌نیازها» فقط وقتی پیش‌نیاز صریح دارد
            if (hasPrerequisites) StuckButton { showStuck = true }
            if (!finished && sections.size > 1) {
                IconButton(onClick = { showOutline = true }, modifier = Modifier.testTag("lesson_outline_btn")) {
                    Icon(
                        androidx.compose.material.icons.Icons.AutoMirrored.Filled.List,
                        contentDescription = "فهرست بخش‌ها",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (previousTitle != null) {
            TextButton(
                onClick = { nav.pop() },
                modifier = Modifier.padding(horizontal = ScreenPadding - 8.dp).testTag("back_to_previous_lesson")
            ) {
                Text(
                    "بازگشت به «$previousTitle»",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
        }
        if (showStuck) {
            StuckOnTopicSheet(
                lesson = lesson,
                uiState = uiState,
                onOpenLesson = { id ->
                    showStuck = false
                    if (id != lesson.id) nav.push(Route.Lesson(id))
                },
                onDismiss = { showStuck = false }
            )
        }

        // ── فهرست کامل بخش‌ها در برگهٔ پایینی (هر بخش با نشانه و رنگ نوع خودش) ──
        if (!finished && showOutline && sections.size > 1) {
            androidx.compose.material3.ModalBottomSheet(onDismissRequest = { showOutline = false }) {
                Text(
                    "بخش‌های این درس",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )
                // perf: فهرست بخش‌ها (گاهی ده‌ها بخش) تنبل (Lazy) ساخته می‌شود و از بخش فعلی باز می‌شود.
                val outlineState = androidx.compose.foundation.lazy.rememberLazyListState(
                    initialFirstVisibleItemIndex = (index - 2).coerceAtLeast(0)
                )
                androidx.compose.foundation.lazy.LazyColumn(
                    state = outlineState,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(sections.size, key = { "outline_$it" }, contentType = { "outline_row" }) { secIdx ->
                        val sec = sections[secIdx]
                        val isSelected = secIdx == index
                        val isPassed = secIdx < index
                        val part = parts[secIdx]
                        val pAccent = lessonPartAccent(part)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { index = secIdx; showOutline = false }
                                .background(if (isSelected) pAccent.copy(alpha = 0.10f) else Color.Transparent)
                                .padding(horizontal = 24.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                com.example.ui.calm.art.GlyphBadge(part.glyph, pAccent, size = 34.dp)
                                if (isPassed) {
                                    Box(
                                        Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(15.dp)
                                            .background(CalmSuccess, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.Check, contentDescription = "خوانده شد", tint = Color.White, modifier = Modifier.size(11.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Text(
                                sectionShortLabel(sec),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) pAccent else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                faDigits(secIdx + 1),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // ── متن بخش ──
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            val reduceMotion = com.example.ui.calm.art.reduceMotion()
            AnimatedContent(
                targetState = if (finished) -1 else index,
                transitionSpec = {
                    if (reduceMotion) {
                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    } else {
                        val forward = targetState == -1 || targetState > initialState
                        if (forward) {
                            (slideInHorizontally(tween(240)) { -it / 8 } + fadeIn(tween(240))) togetherWith fadeOut(tween(150))
                        } else {
                            (slideInHorizontally(tween(240)) { it / 8 } + fadeIn(tween(240))) togetherWith fadeOut(tween(150))
                        }
                    }
                },
                label = "lessonSection"
            ) { i ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .widthIn(max = 680.dp)
                        .padding(horizontal = 22.dp, vertical = 20.dp)
                ) {
                    if (i == -1) {
                        FinishedSection(nextLesson, onNext = { n -> nav.openLesson(n.id) }, onBack = { nav.pop() })
                    } else {
                        when (val s = sections[i]) {
                            LessonSection.Intro -> IntroSection(
                                lesson,
                                sections.size,
                                prerequisiteLinks = prerequisiteLinks,
                                onOpenLesson = { id -> if (id != lesson.id) nav.push(Route.Lesson(id)) },
                                allLessons = uiState.allLessons,
                                progress = uiState.lessonProgressMap,
                                glossary = glossaryLookup
                            )
                            is LessonSection.Step -> StepSection(lesson, s, accent)
                            is LessonSection.Example -> ExampleSection(s, accent)
                            is LessonSection.Summary -> SummarySection(s, lesson.id)
                            LessonSection.Check -> CheckSection(lesson, chosenOption) { opt ->
                                if (chosenOption == -1) {
                                    chosenOption = opt
                                    viewModel.recordMiniCheckAttempt(lesson, opt == lesson.miniCheck.correctIndex)
                                }
                            }
                        }
                    }
                }
            }
        }

        // ── قبلی / متوجه شدم ──
        if (!finished) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SecondaryAction("قبلی", modifier = Modifier.weight(1f), enabled = index > 0) { index-- }
                val isLast = index == sections.lastIndex
                PrimaryAction(
                    if (isLast) "متوجه شدم، تمام" else "متوجه شدم",
                    modifier = Modifier.weight(2f)
                ) {
                    if (isLast) {
                        viewModel.saveLessonState(
                            lesson,
                            true,
                            progress?.isBookmarked ?: false,
                            progress?.userNote ?: "",
                            progress?.masteryPercent ?: 0
                        )
                        finished = true
                    } else {
                        index++
                    }
                }
            }
        }
    }
    }
}
}

@Composable
private fun readingStyle(): androidx.compose.ui.text.TextStyle {
    val scale = LocalCalmPrefs.current.readingScale
    val controller = LocalAppThemeController.current
    val base = MaterialTheme.typography.bodyLarge
    return base.copy(
        fontSize = (18f * controller.fontScale * scale).sp,
        lineHeight = (34f * controller.fontScale * scale * controller.lineSpacingScale).sp
    )
}

private const val BoxChars = "│┌┐└┘├┤┬┴┼═║╔╗╚╝─|"
private val PARAGRAPH_SPLIT_REGEX = Regex("\\n\\s*\\n")

private sealed interface ReadingBlock {
    data class DiagramOrTable(val rawText: String) : ReadingBlock
    data class LtrFormulaLine(val line: String) : ReadingBlock
    data class RtlTextLine(val line: String) : ReadingBlock
    data class LessonLinks(val ids: List<String>) : ReadingBlock
    /** فرمول نمایشی LaTeX که با موتور مرکزی ریاضی به‌صورت بومی (کسر واقعی، رادیکال، ماتریس…) رسم می‌شود. */
    data class MathDisplay(val source: String) : ReadingBlock
}

/** شناسهٔ درس‌ها داخل متن، مثل (arozero-03-rokn-rhythm) — به‌جای نمایش انگلیسی، به دکمهٔ رفتن به همان درس تبدیل می‌شود. */
private val LESSON_ID_REF_REGEX = Regex("\\s*[(（]\\s*([a-z0-9]+(?:[-_][a-z0-9]+)+)\\s*[)）]")

/** پیوند درس‌ها برای متن درس: عنوان هر درس و تابع باز کردن آن. */
class LessonLinker(val titles: Map<String, String>, val open: (String) -> Unit)
val LocalLessonLinker = androidx.compose.runtime.staticCompositionLocalOf<LessonLinker?> { null }

/** متن درس: پاراگراف‌ها، گلوله‌ها و گام‌های جدا با فاصله‌گذاری استاندارد؛ فرمول‌های ریاضی و گرامر انگلیسی در کادر چپ‌به‌راست مجزا. */
@Composable
fun ReadingText(raw: String, accent: Color = MaterialTheme.colorScheme.primary, cardBullets: Boolean = false) {
    val controller = LocalAppThemeController.current
    val persianDigitsMode = controller.usePersianDigits
    val linker = LocalLessonLinker.current
    val blocks = remember(raw, persianDigitsMode, linker) {
        val rawParagraphs = raw.trim().split(PARAGRAPH_SPLIT_REGEX).mapNotNull { part ->
            part.trim().takeIf { it.isNotEmpty() }
        }
        buildList {
            for (p0 in rawParagraphs) {
                val linkIds = LESSON_ID_REF_REGEX.findAll(p0).map { it.groupValues[1] }
                    .filter { linker?.titles?.containsKey(it) == true }.distinct().toList()
                val pAll = if (linkIds.isEmpty()) p0 else LESSON_ID_REF_REGEX.replace(p0) { m -> if (m.groupValues[1] in linkIds) "" else m.value }
                // موتور مرکزی ریاضی: فرمول‌های نمایشی جدا می‌شوند؛ بقیهٔ متن (با فرمول‌های درون‌خطی) مثل قبل پردازش می‌شود.
                for (mathBlock in com.example.ui.math.MathEngine.blocks(pAll)) {
                if (mathBlock is com.example.ui.math.MathEngine.MathBlock.Display) {
                    add(ReadingBlock.MathDisplay(mathBlock.source))
                    continue
                }
                val p = (mathBlock as com.example.ui.math.MathEngine.MathBlock.Prose).text
                val isTableOrDiagram = p.any { it in "│┌┐└┘├┤┬┴┼═║╔╗╚╝─" } ||
                    (p.contains("|") && p.lines().count { it.contains("|") } >= 2 && !BidiFormatter.isProsodyScansionOrLine(p))
                if (isTableOrDiagram) {
                    add(ReadingBlock.DiagramOrTable(p))
                } else {
                    val formattedPara = runCatching {
                        BidiFormatter.formatMixedPersianText(
                            BidiFormatter.convertCaretsToSuperscripts(p),
                            persianDigitsMode
                        )
                    }.getOrDefault(p)
                    for (rawLine in formattedPara.lines()) {
                        val line = rawLine.trim()
                        if (line.isEmpty()) continue
                        if (BidiFormatter.isPredominantlyLtrFormulaOrEnglish(line)) {
                            add(ReadingBlock.LtrFormulaLine(line))
                        } else {
                            add(ReadingBlock.RtlTextLine(line))
                        }
                    }
                }
                }
                if (linkIds.isNotEmpty()) add(ReadingBlock.LessonLinks(linkIds))
            }
        }
    }
    val style = readingStyle()
    val onSurface = MaterialTheme.colorScheme.onSurface
    val paragraphSpacing = controller.textVerticalSpacingDp.coerceAtLeast(10f).dp
    val textAlign = when (controller.textAlignmentPreset) {
        com.example.ui.theme.TextAlignmentPreset.RIGHT -> TextAlign.Right
        com.example.ui.theme.TextAlignmentPreset.CENTER -> TextAlign.Center
        com.example.ui.theme.TextAlignmentPreset.LEFT -> TextAlign.Left
        else -> TextAlign.Start
    }
    val isDark = controller.resolveIsDarkTheme(androidx.compose.foundation.isSystemInDarkTheme())
    val highlightBg = if (controller.isHighlighterEnabled) {
        controller.selectedHighlighterPalette.resolveBackground(isDark, controller.highlightIntensity)
    } else null
    val underline = controller.isUnderlineKeyPointsEnabled
    val arabicFont = com.example.ui.calm.reading.currentArabicFont()
    val decor = ReadingDecor(
        coloredHarakat = controller.isColoredDiacriticsEnabled,
        palette = controller.selectedDiacriticsPalette,
        isDark = isDark,
        arabicScale = controller.arabicDiacriticsScale,
        underlineColor = if (underline) controller.selectedUnderlinePalette.let { if (isDark) it.darkColor else it.lightColor } else null,
        markBackground = controller.selectedHighlighterPalette.resolveBackground(isDark, controller.highlightIntensity.coerceAtLeast(1)),
        arabicFamily = arabicFont.family,
        verseFamily = arabicFont.verseFamily,
        arabicTextScale = arabicFont.scale
    )
    val markScope = LocalLessonMarks.current
    val markPalette = com.example.ui.calm.reading.rememberMarkPalette(accent)
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current

    Column(verticalArrangement = Arrangement.spacedBy(paragraphSpacing)) {
        blocks.forEach { block ->
            when (block) {
                is ReadingBlock.DiagramOrTable -> {
                    // جدول خالص (همهٔ سطرها خانه‌بندی‌شده) ← جدول شبکه‌ای تمیز، بدون قاب «نمودار» دورش
                    val table = remember(block.rawText) { pureLessonTable(block.rawText) }
                    if (table != null) com.example.ui.calm.reading.LessonTable(table, accent)
                    else SmartDiagramAndFormulaBlock(rawText = block.rawText, accentColor = accent)
                }
                is ReadingBlock.LtrFormulaLine -> {
                    val styledFormula = remember(block.line, accent, highlightBg, decor, markPalette) {
                        buildEmphasizedAnnotatedString(block.line, accent, highlightBg, decor, marked = false, palette = markPalette)
                    }
                    androidx.compose.runtime.CompositionLocalProvider(
                        androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = accent.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
                        ) {
                            Text(
                                text = styledFormula,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                style = style.copy(
                                    textDirection = TextDirection.Ltr,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = onSurface,
                                textAlign = TextAlign.Left
                            )
                        }
                    }
                }
                is ReadingBlock.MathDisplay -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = accent.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
                    ) {
                        com.example.ui.math.MathFormula(
                            source = block.source,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            fontSize = style.fontSize,
                            color = onSurface,
                            persianDigits = persianDigitsMode,
                            fontFamily = style.fontFamily
                        )
                    }
                }
                is ReadingBlock.LessonLinks -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        block.ids.forEach { id ->
                            val title = linker?.titles?.get(id).orEmpty()
                            Surface(
                                modifier = Modifier.fillMaxWidth().clickable { linker?.open?.invoke(id) },
                                shape = RoundedCornerShape(14.dp),
                                color = accent.copy(alpha = 0.10f)
                            ) {
                                Text(
                                    text = "پیش‌نیاز: رفتن به درس «$title»  ←",
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                    style = MaterialTheme.typography.labelLarge.copy(textDirection = TextDirection.Rtl),
                                    color = accent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
                is ReadingBlock.RtlTextLine -> {
                    val marked = markScope?.store?.let { st -> st.marks.let { st.isMarked(markScope.lessonId, block.line) } } == true
                    val glossary = LocalGlossary.current
                    val styled = remember(block.line, accent, highlightBg, decor, marked, glossary, markPalette) {
                        buildEmphasizedAnnotatedString(block.line, accent, highlightBg, decor, marked, markPalette)
                            .withGlossaryTerms(glossary, accent, markPalette)
                    }
                    val layoutHolder = remember { arrayOfNulls<androidx.compose.ui.text.TextLayoutResult>(1) }
                    // v7 درس مصوّر: هر گلوله (•) یک کارت کوچک نرم، و خط عنوان‌مانند (📖 …:) برچسب رنگی.
                    // متن خط دست نمی‌خورد تا نشان‌گذاری‌های کاربر (لمس طولانی) همان بماند.
                    val isBullet = cardBullets && block.line.trimStart().startsWith("•")
                    val isHeading = cardBullets && !isBullet && isInlineHeadingLine(block.line)
                    val lineBox = when {
                        // گلوله‌ها تخت‌اند: بدون کارت جدا برای هر خط، فقط کمی تورفتگی
                        isBullet -> Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp)
                        isHeading -> Modifier.fillMaxWidth().padding(top = 6.dp)
                        else -> Modifier.fillMaxWidth()
                    }
                    Box(lineBox) {
                    Text(
                        text = styled,
                        modifier = Modifier
                            .fillMaxWidth()
                            .markerTints(styled, { layoutHolder[0] }, markPalette)
                            .importantUnderlines(styled, { layoutHolder[0] }, markPalette.underlineOn)
                            .then(
                                Modifier.pointerInput(block.line, markScope?.lessonId, styled) {
                                    detectTapGestures(
                                        onTap = { pos ->
                                            // لمس روی اصطلاح فنی ← تعریف ساده در برگهٔ پایینی
                                            val layout = layoutHolder[0] ?: return@detectTapGestures
                                            val o = layout.getOffsetForPosition(pos)
                                            val term = styled.getStringAnnotations(GLOSSARY_TAG, o, o).firstOrNull()?.item
                                                ?: return@detectTapGestures
                                            glossary?.let { g -> g.entries[term]?.let { e -> g.onTap(e) } }
                                        },
                                        onLongPress = {
                                            if (markScope != null) {
                                                haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                                markScope.store.toggle(markScope.lessonId, block.line)
                                            }
                                        }
                                    )
                                }
                            ),
                        style = if (isHeading) {
                            style.copy(
                                textDirection = TextDirection.Rtl,
                                fontSize = style.fontSize * 0.86f,
                                lineHeight = style.lineHeight * 0.8f,
                                fontWeight = FontWeight.Bold
                            )
                        } else style.copy(textDirection = TextDirection.Rtl),
                        color = if (isHeading) accent else onSurface,
                        textAlign = textAlign,
                        onTextLayout = { layoutHolder[0] = it }
                    )
                    }
                }
            }
        }
    }
}

/** متنی که همهٔ سطرهایش خانه‌بندی‌شده‌اند (| یا │) و نمودار جعبه‌ای نیست ← مدل جدول؛ وگرنه null. */
private fun pureLessonTable(raw: String): com.example.ui.calm.reading.LessonTableModel? {
    val lines = raw.lines().map { it.trim() }.filter { it.isNotEmpty() }
    if (lines.size < 2) return null
    if (raw.any { it in "┌┐└┘├┤┬┴┼═║╔╗╚╝" }) return null
    if (!lines.all { it.contains('|') || it.contains('│') }) return null
    return com.example.ui.calm.reading.LessonTableModel.parse(raw)
}

/** خطی که با این نشانه‌ها شروع شود «نکتهٔ مهم» است. */
private val IMPORTANT_LINE_PREFIXES = listOf("نکته", "📌", "⭐", "⚠", "❗", "مهم", "دام", "🔑", "💡")

private fun isImportantLine(clean: String): Boolean {
    val t = clean.trimStart(' ', '•', '-', '–', '*', '▪', '◂', '‏')
    return IMPORTANT_LINE_PREFIXES.any { t.startsWith(it) }
}

private fun buildEmphasizedAnnotatedString(
    text: String,
    accent: Color,
    highlightBg: Color?,
    decor: ReadingDecor,
    marked: Boolean,
    palette: com.example.ui.calm.reading.MarkPalette? = null
): AnnotatedString = buildAnnotatedString {
    // v7: نشانه‌گذاری یکسان (**…** / ==…== / __…__ / «…» / عنوان پیش از «:» / عدد و تاریخ / دام / قاعده)
    // با سقف تراکم، بدون هم‌پوشانی و بدون هایلایت کل جمله — KeyPhraseMarkup.
    val parsed = com.example.ui.calm.reading.KeyPhraseMarkup.parse(text)
    val cleanText = parsed.text
    append(cleanText)

    fun safeRange(rawStart: Int, rawEnd: Int): Pair<Int, Int> {
        var s = rawStart.coerceIn(0, cleanText.length)
        var e = rawEnd.coerceIn(0, cleanText.length)
        while (s > 0 && com.example.ui.components.ArabicTextProcessor.isArabicDiacritic(cleanText[s])) s--
        while (e < cleanText.length && com.example.ui.components.ArabicTextProcessor.isArabicDiacritic(cleanText[e])) e++
        return s to e
    }

    // «نکتهٔ من» (لمس طولانی): انتخاب خود کاربر است و «مهم» است. با «خط زیر نکته‌های مهم» روشن:
    // یک خط صاف زیر کل بند و بدون زمینه؛ خاموش: زمینهٔ ملایم گرد. (کادر یا خط، نه هر دو.)
    if (marked && cleanText.isNotEmpty()) {
        if (palette == null) addStyle(SpanStyle(background = decor.markBackground), 0, cleanText.length)
        addStringAnnotation(KEY_POINT_UNDERLINE_TAG, com.example.ui.calm.reading.MarkKind.EMPHASIS.name, 0, cleanText.length)
        if (palette != null && palette.underlineOn) {
            addStringAnnotation(
                com.example.ui.calm.reading.IMPORTANT_LINE_TAG,
                com.example.ui.calm.reading.ImportantUnderline.encode(palette.lineFor(com.example.ui.calm.reading.AnnotationCategory.EMPHASIS)),
                0, cleanText.length
            )
        }
    }
    if (palette != null && !marked) {
        applyMarks(parsed.spans, palette, cleanText) { s0, e0 -> safeRange(s0, e0) }
    } else if (palette == null) {
        for (sp in parsed.spans) {
            val (s0, e0) = safeRange(sp.start, sp.end)
            if (s0 < e0) addStyle(SpanStyle(fontWeight = FontWeight.Bold, color = accent), s0, e0)
        }
    }

    // عربیِ حرکت‌دار: قلم نسخ + رنگ حرکات (یا حرکات معمولی هم‌رنگ متن)
    applyArabicDecor(cleanText, decor)
}

@Composable
private fun SectionKicker(text: String, kind: com.example.ui.calm.art.GlyphKind = com.example.ui.calm.art.GlyphKind.INTRO) {
    if (com.example.ui.theme.isMinimalUi()) SectionKickerMinimal(text = text, kind = kind) else SectionKickerClassic(text = text, kind = kind)
}

@Composable
private fun SectionKickerClassic(text: String, kind: com.example.ui.calm.art.GlyphKind = com.example.ui.calm.art.GlyphKind.INTRO) {
    // v7 فوق‌گرافیکی: برچسب بخش به شکل کپسول گرادیانی با نشانهٔ متحرک مخصوص همان نوع بخش
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                androidx.compose.ui.graphics.Brush.horizontalGradient(
                    listOf(c.primary.copy(alpha = if (dark) 0.24f else 0.12f), c.tertiary.copy(alpha = if (dark) 0.18f else 0.08f))
                )
            )
            .padding(start = 5.dp, end = 12.dp, top = 4.dp, bottom = 4.dp)
    ) {
        com.example.ui.calm.art.GlyphBadge(kind, c.primary, size = 24.dp)
        Spacer(Modifier.width(6.dp))
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = c.primary
        )
    }
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun SectionKickerMinimal(text: String, kind: com.example.ui.calm.art.GlyphKind = com.example.ui.calm.art.GlyphKind.INTRO) {
    // مینیمال گرم: برچسب بخش = کپسول رنگی ملایم با نشانهٔ رنگی (بدون گرادیان).
    val c = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(warmTint(c.primary, 0.7f))
            .padding(start = 4.dp, end = 12.dp, top = 3.dp, bottom = 3.dp)
    ) {
        com.example.ui.calm.art.GlyphBadge(kind, c.primary, size = 24.dp)
        Spacer(Modifier.width(6.dp))
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = c.primary
        )
    }
    Spacer(Modifier.height(10.dp))
}

/** سرتیتر زیربخش جمع‌بندی با نشانهٔ مصوّر (دام، رمز حافظه، واژه‌نامه). */
@Composable
private fun SubSectionTitle(text: String, kind: com.example.ui.calm.art.GlyphKind) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        com.example.ui.calm.art.GlyphBadge(kind, MaterialTheme.colorScheme.primary, size = 30.dp)
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun SectionHeading(text: String) {
    val formatted = remember(text) { runCatching { BidiFormatter.formatMixedPersianText(text) }.getOrDefault(text) }
    Text(
        formatted,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
    )
    Spacer(Modifier.height(14.dp))
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun IntroSection(
    lesson: ZeroLesson,
    sectionCount: Int,
    prerequisiteLinks: List<com.example.data.curriculum.LessonPrerequisiteLink> = emptyList(),
    onOpenLesson: (String) -> Unit = {},
    allLessons: List<ZeroLesson> = emptyList(),
    progress: Map<String, com.example.data.firebase.CloudLessonProgress> = emptyMap(),
    glossary: GlossaryLookup? = null
) {
    if (com.example.ui.theme.isMinimalUi()) IntroSectionMinimal(lesson = lesson, sectionCount = sectionCount, prerequisiteLinks = prerequisiteLinks, onOpenLesson = onOpenLesson, allLessons = allLessons, progress = progress, glossary = glossary) else IntroSectionClassic(lesson = lesson, sectionCount = sectionCount, prerequisiteLinks = prerequisiteLinks, onOpenLesson = onOpenLesson, allLessons = allLessons, progress = progress, glossary = glossary)
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun IntroSectionClassic(
    lesson: ZeroLesson,
    sectionCount: Int,
    prerequisiteLinks: List<com.example.data.curriculum.LessonPrerequisiteLink> = emptyList(),
    onOpenLesson: (String) -> Unit = {},
    allLessons: List<ZeroLesson> = emptyList(),
    progress: Map<String, com.example.data.firebase.CloudLessonProgress> = emptyMap(),
    glossary: GlossaryLookup? = null
) {
    val controller = LocalAppThemeController.current
    // v7 فوق‌گرافیکی ۲: سرصفحهٔ مصوّر درس (تصویر متحرک همان درس، گرادیان عمیق، تراشه‌های شیشه‌ای).
    val refLine = remember(lesson.id) {
        listOf(lesson.bookTitle, lesson.chapterTitle).map { it.trim() }.filter { it.isNotEmpty() }.distinct().joinToString(" — ")
    }
    val heroTitle = remember(lesson.id) {
        val t = cleanLessonTitle(lesson.title)
        runCatching { BidiFormatter.formatMixedPersianText(t) }.getOrDefault(t)
    }
    val subjectId = remember(lesson.id) { lesson.normalizedSubjectId() }
    val subjectColor = remember(subjectId) { com.example.data.curriculum.SubjectCatalog.getSubjectById(subjectId).color }
    com.example.ui.calm.art.IllustratedHero(
        title = heroTitle,
        eyebrow = lesson.levelBadge.ifBlank { "درس تازه" },
        subtitle = refLine.ifBlank { null },
        accent = subjectColor,
        titleLarge = false,
        titleMaxLines = 4,
        artSize = 92.dp,
        minHeight = 150.dp,
        tag = "lesson_hero",
        motifSubjectId = subjectId,
        artModifier = Modifier.sharedArt(lessonArtKey(lesson.id)),
        art = { m -> com.example.ui.calm.art.SubjectIllustration(subjectId, m) },
        // v8: پس‌زمینهٔ یکتای همین درس (نقش‌مایهٔ کتاب + هش درس) با حرکت ظریف حلقهٔ مشترک
        backdrop = { m -> com.example.ui.calm.art.LessonHeroArt(lesson, m) },
        footer = {
            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // جلد کوچک کتابِ همین درس، تا هویت کتاب بالای خواننده هم دیده شود
                val bookName = remember(lesson.id) { bookTitleFor(subjectId, lesson.grade) }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.testTag("lesson_hero_book")
                ) {
                    // «نمایش تصاویر» خاموش ← بدون جلد مصوّر (همان قاعدهٔ پس‌زمینهٔ درس)
                    if (com.example.ui.calm.art.illustrationsOn()) {
                        com.example.ui.calm.art.BookCoverObject(subjectId, lesson.grade, width = 20.dp, corner = 4.dp)
                        Spacer(Modifier.width(6.dp))
                    }
                    com.example.ui.calm.art.GlassChip(bookName)
                }
                com.example.ui.calm.art.GlassChip("${faDigits(sectionCount)} بخش", strong = true)
                com.example.ui.calm.art.GlassChip("حدود ${faDigits(lesson.estimatedMinutes.coerceAtLeast(5))} دقیقه")
                com.example.ui.calm.art.GlassChip(gradeCaption(lesson.grade))
            }
        }
    )
    Spacer(Modifier.height(12.dp))
    // راهنمای معنای رنگ‌ها: تاشو تا بالای درس خلوت بماند
    CollapsiblePartCard(
        part = LessonPart.NOTE,
        title = "راهنمای رنگ‌ها و خط زیر",
        subtitle = "هر رنگ یک معنا دارد؛ خط صاف یعنی خیلی مهم",
        key = "legend_${lesson.id}",
        tag = "lesson_legend_card"
    ) {
        com.example.ui.calm.reading.HighlightLegend(com.example.ui.calm.reading.rememberMarkPalette(MaterialTheme.colorScheme.primary))
    }
    Spacer(Modifier.height(6.dp))
    // ── «اول این‌ها رو بلد باش»: بالای درس، پیش از هر توضیحی ──
    val prereqs = remember(lesson.id, allLessons, progress) { prerequisitesFor(lesson, allLessons, progress, prerequisiteLinks) }
    val keyTerms = remember(lesson.id, glossary) {
        val own = lesson.glossary.mapNotNull { g -> glossary?.entries?.get(GlossaryIndex.normalizeTerm(g.term)) }
        dedupeKeyTerms(own + glossary?.terms.orEmpty().mapNotNull { glossary?.entries?.get(it) }).take(10)
    }
    if (prereqs.isNotEmpty() || keyTerms.isNotEmpty()) {
        Spacer(Modifier.height(14.dp))
        PrerequisiteBox(
            items = prereqs,
            progress = progress,
            keyTerms = keyTerms,
            onOpenLesson = onOpenLesson,
            onTerm = { glossary?.onTap?.invoke(it) }
        )
        Spacer(Modifier.height(18.dp))
    }
    if (lesson.subtitle.isNotBlank()) {
        Spacer(Modifier.height(14.dp))
        LessonPartCard(LessonPart.INTRO, "این درس دربارهٔ چیست؟") { ReadingText(lesson.subtitle, cardBullets = true) }
    }
    LessonFiguresAt(lesson.id, 0)
    if (false && controller.showPrerequisitesBeforeLesson && prerequisiteLinks.isNotEmpty()) { // v7-ui: جای خود را به «اول این‌ها رو بلد باش» داد
        Spacer(Modifier.height(22.dp))
        QuietBox(title = "پیش‌نیاز این درس") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                prerequisiteLinks.take(4).forEach { link ->
                    val linkTitle = remember(link.prerequisiteTitle) {
                        runCatching { BidiFormatter.formatMixedPersianText(link.prerequisiteTitle) }
                            .getOrDefault(link.prerequisiteTitle)
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenLesson(link.prerequisiteLessonId) }
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "• $linkTitle",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            if (link.prerequisiteBadge.isNotBlank()) {
                                StatusPill(
                                    text = link.prerequisiteBadge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        if (link.note.isNotBlank()) {
                            Text(
                                text = link.note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
    val chain = remember(lesson.id) { runCatching { prerequisiteChain(lesson) }.getOrDefault(emptyList()) }
    if (controller.showPrerequisitesBeforeLesson && chain.size > 1) {
        Spacer(Modifier.height(18.dp))
        ExpandableSection(
            title = "مسیر پیش‌نیاز تا این درس",
            subtitle = "${faDigits(chain.size - 1)} درس پیش از این، به ترتیب",
            horizontalPadding = 0.dp
        ) {
            chain.forEachIndexed { i, step ->
                val isSelf = step.id == lesson.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isSelf) { onOpenLesson(step.id) }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        faDigits(i + 1),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(24.dp)
                    )
                    Text(
                        step.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isSelf) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelf) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
    if (lesson.whyStudentsStruggle.isNotBlank() && lesson.whyStudentsStruggle != lesson.subtitle) {
        Spacer(Modifier.height(22.dp))
        CollapsiblePartCard(
            part = LessonPart.TRAP,
            title = "چرا این درس برای خیلی‌ها سخت است؟",
            key = "why_${lesson.id}"
        ) { ReadingText(lesson.whyStudentsStruggle) }
    }
    LessonKonkoorQuestionsEntry(lesson.id)
    Spacer(Modifier.height(22.dp))
    Text(
        "هر بخش را که فهمیدی، «متوجه شدم» را بزن.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun IntroSectionMinimal(
    lesson: ZeroLesson,
    sectionCount: Int,
    prerequisiteLinks: List<com.example.data.curriculum.LessonPrerequisiteLink> = emptyList(),
    onOpenLesson: (String) -> Unit = {},
    allLessons: List<ZeroLesson> = emptyList(),
    progress: Map<String, com.example.data.firebase.CloudLessonProgress> = emptyMap(),
    glossary: GlossaryLookup? = null
) {
    val controller = LocalAppThemeController.current
    // v7 فوق‌گرافیکی ۲: سرصفحهٔ مصوّر درس (تصویر متحرک همان درس، گرادیان عمیق، تراشه‌های شیشه‌ای).
    val refLine = remember(lesson.id) {
        listOf(lesson.bookTitle, lesson.chapterTitle).map { it.trim() }.filter { it.isNotEmpty() }.distinct().joinToString(" — ")
    }
    val heroTitle = remember(lesson.id) {
        val t = cleanLessonTitle(lesson.title)
        runCatching { BidiFormatter.formatMixedPersianText(t) }.getOrDefault(t)
    }
    val subjectId = remember(lesson.id) { lesson.normalizedSubjectId() }
    val subjectColor = remember(subjectId) { com.example.data.curriculum.SubjectCatalog.getSubjectById(subjectId).color }
    com.example.ui.calm.art.IllustratedHero(
        title = heroTitle,
        eyebrow = lesson.levelBadge.ifBlank { "درس تازه" },
        subtitle = refLine.ifBlank { null },
        accent = subjectColor,
        titleLarge = false,
        titleMaxLines = 4,
        tag = "lesson_hero",
        // مینیمال گرم: جلد کوچک کتابِ همین درس داخل کاشی رنگی ملایم (به‌جای هنر پهن متحرک)
        artSize = 104.dp,
        art = { m ->
            Box(m, contentAlignment = Alignment.Center) {
                WarmBookThumb(subjectId, lesson.grade, width = 40.dp)
            }
        },
        footer = {
            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // ui-declutter: چهار تراشه → یک تراشه. نام کتاب و پایه همان چیزی است که نوار بالای درس نشان می‌دهد؛
                // برای همین از اینجا به بخش تاشوی «بیشتر دربارهٔ این درس» (پایین‌تر) رفتند.
                com.example.ui.calm.art.GlassChip(
                    "${faDigits(sectionCount)} بخش · حدود ${faDigits(lesson.estimatedMinutes.coerceAtLeast(5))} دقیقه",
                    strong = true
                )
            }
        }
    )
    Spacer(Modifier.height(12.dp))
    // ui-declutter: «راهنمای رنگ‌ها و خط زیر» به بخش تاشوی «بیشتر دربارهٔ این درس» (پایین‌تر) رفت.
    // ── «اول این‌ها رو بلد باش»: بالای درس، پیش از هر توضیحی ──
    val prereqs = remember(lesson.id, allLessons, progress) { prerequisitesFor(lesson, allLessons, progress, prerequisiteLinks) }
    val keyTerms = remember(lesson.id, glossary) {
        val own = lesson.glossary.mapNotNull { g -> glossary?.entries?.get(GlossaryIndex.normalizeTerm(g.term)) }
        dedupeKeyTerms(own + glossary?.terms.orEmpty().mapNotNull { glossary?.entries?.get(it) }).take(10)
    }
    if (prereqs.isNotEmpty() || keyTerms.isNotEmpty()) {
        Spacer(Modifier.height(14.dp))
        PrerequisiteBox(
            items = prereqs,
            progress = progress,
            keyTerms = keyTerms,
            onOpenLesson = onOpenLesson,
            onTerm = { glossary?.onTap?.invoke(it) }
        )
        Spacer(Modifier.height(18.dp))
    }
    if (lesson.subtitle.isNotBlank()) {
        Spacer(Modifier.height(14.dp))
        LessonPartCard(LessonPart.INTRO, "این درس دربارهٔ چیست؟") { ReadingText(lesson.subtitle, cardBullets = true) }
    }
    LessonFiguresAt(lesson.id, 0)
    if (false && controller.showPrerequisitesBeforeLesson && prerequisiteLinks.isNotEmpty()) { // v7-ui: جای خود را به «اول این‌ها رو بلد باش» داد
        Spacer(Modifier.height(22.dp))
        QuietBox(title = "پیش‌نیاز این درس") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                prerequisiteLinks.take(4).forEach { link ->
                    val linkTitle = remember(link.prerequisiteTitle) {
                        runCatching { BidiFormatter.formatMixedPersianText(link.prerequisiteTitle) }
                            .getOrDefault(link.prerequisiteTitle)
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenLesson(link.prerequisiteLessonId) }
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "• $linkTitle",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            if (link.prerequisiteBadge.isNotBlank()) {
                                StatusPill(
                                    text = link.prerequisiteBadge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        if (link.note.isNotBlank()) {
                            Text(
                                text = link.note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
    LessonKonkoorQuestionsEntry(lesson.id)
    // ui-declutter: سه کارت فرعی (راهنمای رنگ‌ها، مسیر پیش‌نیاز، «چرا سخت است؟») + کتاب و پایه
    // در یک کارت تاشو جمع شدند؛ همه با یک لمس همین‌جا باز می‌شوند.
    val chain = remember(lesson.id) { runCatching { prerequisiteChain(lesson) }.getOrDefault(emptyList()) }
    val showChain = controller.showPrerequisitesBeforeLesson && chain.size > 1
    val showWhy = lesson.whyStudentsStruggle.isNotBlank() && lesson.whyStudentsStruggle != lesson.subtitle
    val bookName = remember(lesson.id) { bookTitleFor(subjectId, lesson.grade) }
    Spacer(Modifier.height(22.dp))
    CollapsiblePartCard(
        part = LessonPart.NOTE,
        title = "بیشتر دربارهٔ این درس",
        subtitle = listOfNotNull(
            "کتاب و پایه",
            "راهنمای رنگ‌ها و خط زیر",
            if (showChain) "مسیر پیش‌نیاز تا این درس" else null,
            if (showWhy) "چرا این درس برای خیلی‌ها سخت است؟" else null
        ).joinToString("، "),
        key = "more_${lesson.id}",
        tag = "lesson_more_card"
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.testTag("lesson_hero_book")
        ) {
            WarmBookThumb(subjectId, lesson.grade, width = 22.dp)
            Spacer(Modifier.width(10.dp))
            Text(
                "$bookName · ${gradeCaption(lesson.grade)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.height(18.dp))
        Box(Modifier.testTag("lesson_legend_card")) {
            Column {
                Text("راهنمای رنگ‌ها و خط زیر", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Text("هر رنگ یک معنا دارد؛ خط صاف یعنی خیلی مهم", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                com.example.ui.calm.reading.HighlightLegend(com.example.ui.calm.reading.rememberMarkPalette(MaterialTheme.colorScheme.primary))
            }
        }
        if (showChain) {
            Spacer(Modifier.height(18.dp))
            Text("مسیر پیش‌نیاز تا این درس", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text("${faDigits(chain.size - 1)} درس پیش از این، به ترتیب", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            chain.forEachIndexed { i, step ->
                val isSelf = step.id == lesson.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isSelf) { onOpenLesson(step.id) }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        faDigits(i + 1),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(24.dp)
                    )
                    Text(
                        step.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isSelf) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelf) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        if (showWhy) {
            Spacer(Modifier.height(18.dp))
            Text("چرا این درس برای خیلی‌ها سخت است؟", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(6.dp))
            ReadingText(lesson.whyStudentsStruggle)
        }
    }
    Spacer(Modifier.height(22.dp))
    Text(
        "هر بخش را که فهمیدی، «متوجه شدم» را بزن.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

/** شکل‌های SVG/متحرک ثبت‌شده برای این درس در این جایگاه (docs/v7-figures.md). */
@Composable
private fun LessonFiguresAt(lessonId: String, afterStep: Int) {
    val figs = remember(lessonId, afterStep) { com.example.data.figures.LessonFigureRegistry.forStep(lessonId, afterStep) }
    figs.forEach { f ->
        Spacer(Modifier.height(18.dp))
        com.example.ui.components.LessonFigureCard(f)
    }
}

@Composable
private fun StepSection(lesson: ZeroLesson, s: LessonSection.Step, accent: Color) {
    if (com.example.ui.theme.isMinimalUi()) StepSectionMinimal(lesson = lesson, s = s, accent = accent) else StepSectionClassic(lesson = lesson, s = s, accent = accent)
}

@Composable
private fun StepSectionClassic(lesson: ZeroLesson, s: LessonSection.Step, accent: Color) {
    val controller = LocalAppThemeController.current
    SectionKicker("گام ${faDigits(s.index + 1)} از ${faDigits(s.total)}", com.example.ui.calm.art.GlyphKind.STEP)
    if (s.step.title.isNotBlank()) SectionHeading(s.step.title)
    // توضیح خودمانی همیشه پیداست؛ «آموزش کامل خط‌به‌خط» در کارت تاشو
    val (mainText, detailText) = remember(s.step.simpleExplanation) { splitDetailedPart(s.step.simpleExplanation) }
    ReadingText(mainText, accent, cardBullets = true)
    if (s.step.visualDiagramText.isNotBlank()) {
        Spacer(Modifier.height(20.dp))
        LessonDiagramCard(s.step.visualDiagramText)
    }
    LessonFiguresAt(lesson.id, s.index + 1)
    if (controller.showMnemonicsAndMemoryTricks && com.example.data.curriculum.MnemonicPurge1406.display(s.step.memoryTrick).isNotBlank()) {
        Spacer(Modifier.height(18.dp))
        LessonPartCard(LessonPart.MEMORY, "برای اینکه یادت بماند", tag = "lesson_memory_card") {
            ReadingText(com.example.data.curriculum.MnemonicPurge1406.display(s.step.memoryTrick), lessonPartAccent(LessonPart.MEMORY))
        }
    }
    if (detailText.isNotBlank()) {
        Spacer(Modifier.height(14.dp))
        CollapsiblePartCard(
            part = LessonPart.NOTE,
            title = "آموزش کامل و خط‌به‌خط این گام",
            subtitle = "همهٔ نکته‌های جزئی، برای مرور دقیق",
            key = "detail_${lesson.id}_${s.index}",
            tag = "lesson_step_detail"
        ) { ReadingText(detailText, accent, cardBullets = true) }
    }
    if (s.withDiagram) LessonVisualLabEntry(lesson, accent)
    StepOrnament(lesson)
}

@Composable
private fun StepSectionMinimal(lesson: ZeroLesson, s: LessonSection.Step, accent: Color) {
    val controller = LocalAppThemeController.current
    SectionKicker("گام ${faDigits(s.index + 1)} از ${faDigits(s.total)}", com.example.ui.calm.art.GlyphKind.STEP)
    if (s.step.title.isNotBlank()) SectionHeading(s.step.title)
    // توضیح خودمانی همیشه پیداست؛ «آموزش کامل خط‌به‌خط» در کارت تاشو
    val (mainText, detailText) = remember(s.step.simpleExplanation) { splitDetailedPart(s.step.simpleExplanation) }
    ReadingText(mainText, accent, cardBullets = true)
    if (s.step.visualDiagramText.isNotBlank()) {
        Spacer(Modifier.height(20.dp))
        LessonDiagramCard(s.step.visualDiagramText)
    }
    LessonFiguresAt(lesson.id, s.index + 1)
    if (controller.showMnemonicsAndMemoryTricks && com.example.data.curriculum.MnemonicPurge1406.display(s.step.memoryTrick).isNotBlank()) {
        Spacer(Modifier.height(18.dp))
        LessonPartCard(LessonPart.MEMORY, "برای اینکه یادت بماند", tag = "lesson_memory_card") {
            ReadingText(com.example.data.curriculum.MnemonicPurge1406.display(s.step.memoryTrick), lessonPartAccent(LessonPart.MEMORY))
        }
    }
    if (detailText.isNotBlank()) {
        Spacer(Modifier.height(14.dp))
        CollapsiblePartCard(
            part = LessonPart.NOTE,
            title = "آموزش کامل و خط‌به‌خط این گام",
            subtitle = "همهٔ نکته‌های جزئی، برای مرور دقیق",
            key = "detail_${lesson.id}_${s.index}",
            tag = "lesson_step_detail"
        ) { ReadingText(detailText, accent, cardBullets = true) }
    }
    if (s.withDiagram) LessonVisualLabEntry(lesson, accent)
}

/**
 * تنها ورودی «نقشهٔ ذهنی، کدینگ و نمودار متحرک» در خواننده (فقط در گام اول):
 * قاب تاشوی مصوّر به رنگ همان درس؛ محتوای سنگین فقط بعد از لمس ساخته می‌شود.
 */
@Composable
private fun LessonVisualLabEntry(lesson: ZeroLesson, accent: Color) {
    val subjectId = remember(lesson.id) { lesson.normalizedSubjectId() }
    val subjectColor = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId).color }
    Spacer(Modifier.height(22.dp))
    com.example.ui.calm.art.ExpandableArtEntry(
        title = "نقشهٔ ذهنی، کدینگ و نمودار متحرک",
        subtitle = "کل درس در یک نگاه؛ برای باز کردن لمس کن",
        accent = subjectColor,
        glyph = com.example.ui.calm.art.GlyphKind.LAB,
        key = "lesson_visual_lab_${lesson.id}",
        tag = "lesson_visual_lab_entry"
    ) {
        LessonInteractiveVisualCard(lesson = lesson, subjectColor = accent)
    }
}

/** نوار تزئینی پایان هر گام با نقش‌مایهٔ همان درس. */
@Composable
private fun StepOrnament(lesson: ZeroLesson) {
    val subjectId = remember(lesson.id) { lesson.normalizedSubjectId() }
    Spacer(Modifier.height(22.dp))
    com.example.ui.calm.art.SectionOrnament(
        subjectId,
        MaterialTheme.colorScheme.primary,
        Modifier.fillMaxWidth().height(34.dp)
    )
}

@Composable
private fun ExampleSection(s: LessonSection.Example, accent: Color) {
    var show by remember(s.index, s.example.question) { mutableStateOf(false) }
    val reduceMotion = com.example.ui.calm.art.reduceMotion()
    val exAccent = lessonPartAccent(LessonPart.EXAMPLE)
    SectionKicker("مثال ${faDigits(s.index + 1)}", com.example.ui.calm.art.GlyphKind.EXAMPLE)
    LessonPartCard(LessonPart.EXAMPLE, "صورت مسئله", tag = "lesson_example_question") {
        ReadingText(s.example.question, exAccent)
    }
    Spacer(Modifier.height(16.dp))
    if (!show) {
        SecondaryAction("دیدن راه‌حل قدم‌به‌قدم", modifier = Modifier.fillMaxWidth()) { show = true }
    }
    AnimatedVisibility(
        visible = show,
        enter = if (reduceMotion) fadeIn(tween(0)) else fadeIn(tween(250)) + expandVertically(tween(250))
    ) {
        Column {
            LessonPartCard(LessonPart.SOLUTION, "راه‌حل قدم‌به‌قدم", tag = "lesson_example_solution") {
                SolutionTimeline(s.example.stepByStepSolution, lessonPartAccent(LessonPart.SOLUTION))
            }
            if (s.example.commonTrapAlert.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                CollapsiblePartCard(
                    part = LessonPart.TRAP,
                    title = "حواست باشد: دام این مثال",
                    key = "extrap_${s.index}_${s.example.question.hashCode()}"
                ) { ReadingText(s.example.commonTrapAlert, lessonPartAccent(LessonPart.TRAP)) }
            }
        }
    }
}

@Composable
private fun SummarySection(s: LessonSection.Summary, lessonId: String = "") {
    val controller = LocalAppThemeController.current
    val memoCtx = androidx.compose.ui.platform.LocalContext.current
    val memoStore = remember(memoCtx) { com.example.data.memorization.MemorizedStore.get(memoCtx) }
    SectionKicker("جمع‌بندی", com.example.ui.calm.art.GlyphKind.SUMMARY)
    SectionHeading("نکته‌های اصلی و طلایی این درس")
    // کلید «حفظ شد» همان کلید قبلی است تا وضعیت ذخیره‌شده از دست نرود.
    fun memoKey(p: String) = "sum:$lessonId#${p.hashCode().toString(36)}"
    if (s.formulas.isNotEmpty()) {
        LessonPartCard(LessonPart.FORMULA, "فرمول‌ها و قاعده‌های طلایی", subtitle = "${faDigits(s.formulas.size)} مورد", tag = "lesson_golden_formulas") {
            val gold = lessonPartAccent(LessonPart.FORMULA)
            Column {
                s.formulas.forEachIndexed { fi, f ->
                    val key = memoKey(f)
                    if (fi > 0) FlatDivider()
                    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                        ReadingText(f, gold)
                        Spacer(Modifier.height(6.dp))
                        MemorizedChip(memoStore.isMemorized(key)) { memoStore.toggle(key) }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
    if (s.points.isNotEmpty()) {
        val pAccent = lessonPartAccent(LessonPart.SUMMARY)
        // همهٔ نکته‌ها در یک فهرست تخت و شماره‌دار (نه یک کارت جدا برای هر نکته)
        LessonPartCard(LessonPart.SUMMARY, title = null, tag = "lesson_notes_list") {
            Column {
                s.points.forEachIndexed { i, p ->
                    val key = memoKey(p)
                    if (i > 0) FlatDivider()
                    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.Top) {
                        NumberDot(i + 1, pAccent, size = 24.dp, filled = false)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            ReadingText(p, pAccent)
                            Spacer(Modifier.height(6.dp))
                            MemorizedChip(memoStore.isMemorized(key)) { memoStore.toggle(key) }
                        }
                    }
                }
            }
        }
    }
    if (controller.showMnemonicsAndMemoryTricks && s.memoryHooks.isNotEmpty()) {
        Spacer(Modifier.height(16.dp))
        LessonPartCard(LessonPart.MEMORY, "رمزها و قلاب‌های حافظهٔ این درس", subtitle = "${faDigits(s.memoryHooks.size)} قلاب") {
            val m = lessonPartAccent(LessonPart.MEMORY)
            Column {
                s.memoryHooks.forEachIndexed { hi, hook ->
                    if (hi > 0) FlatDivider()
                    Box(Modifier.fillMaxWidth().padding(vertical = 8.dp)) { ReadingText(hook, m) }
                }
            }
        }
    }
    if (s.traps.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        CollapsiblePartCard(
            part = LessonPart.TRAP,
            title = "دام‌های پرتکرار تستی و امتحانی",
            subtitle = "${faDigits(s.traps.size)} دام؛ برای دیدن لمس کن",
            key = "traps_$lessonId",
            tag = "lesson_traps_card"
        ) {
            val t = lessonPartAccent(LessonPart.TRAP)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                s.traps.forEachIndexed { i, p ->
                    Row(verticalAlignment = Alignment.Top) {
                        NumberDot(i + 1, t, size = 22.dp, filled = false)
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.weight(1f)) { ReadingText(p, t) }
                    }
                }
            }
        }
    }
    if (s.glossary.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        CollapsiblePartCard(
            part = LessonPart.GLOSSARY,
            title = "واژه‌نامه و اصطلاحات کلیدی درس",
            subtitle = "${faDigits(s.glossary.size)} اصطلاح",
            key = "glossary_$lessonId",
            tag = "lesson_glossary_card"
        ) {
            val g = lessonPartAccent(LessonPart.GLOSSARY)
            Column {
                s.glossary.forEachIndexed { gi, item ->
                    if (gi > 0) FlatDivider()
                    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        Text(item.term, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = g)
                        Spacer(Modifier.height(2.dp))
                        ReadingText(item.meaning)
                    }
                }
            }
        }
    }
}

/** جداکنندهٔ نازک بین ردیف‌های یک فهرست تخت. */
@Composable
private fun FlatDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    )
}

@Composable
private fun CheckSection(lesson: ZeroLesson, chosen: Int, onChoose: (Int) -> Unit) {
    val q = lesson.miniCheck
    SectionKicker("یک سؤال کوتاه", com.example.ui.calm.art.GlyphKind.CHECK)
    LessonPartCard(LessonPart.CHECK, "خودت را بسنج", tag = "lesson_check_question") { ReadingText(q.question) }
    Spacer(Modifier.height(18.dp))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        q.options.forEachIndexed { i, opt ->
            OptionCard(
                text = opt,
                optionNumber = i + 1,
                state = when {
                    chosen == -1 -> OptionState.IDLE
                    i == q.correctIndex -> OptionState.CORRECT
                    i == chosen -> OptionState.WRONG
                    else -> OptionState.DIM
                },
                onClick = { onChoose(i) }
            )
        }
    }
    val reduceMotionCheck = com.example.ui.calm.art.reduceMotion()
    AnimatedVisibility(
        visible = chosen != -1,
        enter = if (reduceMotionCheck) fadeIn(tween(0)) else fadeIn(tween(250)) + expandVertically(tween(250))
    ) {
        Column {
            Spacer(Modifier.height(18.dp))
            Text(
                if (chosen == q.correctIndex) "درست است." else "اشکالی ندارد؛ جواب درست مشخص شد.",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (chosen == q.correctIndex) CalmSuccess else MaterialTheme.colorScheme.error
            )
            if (q.explanation.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                LessonPartCard(LessonPart.NOTE, "توضیح") { ReadingText(q.explanation) }
            }
        }
    }
}

enum class OptionState { IDLE, CORRECT, WRONG, DIM }

@Composable
fun OptionCard(
    text: String,
    state: OptionState,
    optionNumber: Int? = null,
    onClick: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    val border = when (state) {
        OptionState.CORRECT -> BorderStroke(2.dp, CalmSuccess)
        OptionState.WRONG -> BorderStroke(2.dp, c.error)
        else -> BorderStroke(1.dp, c.outlineVariant)
    }
    val containerColor = when (state) {
        OptionState.CORRECT -> CalmSuccess.copy(alpha = 0.11f)
        OptionState.WRONG -> c.error.copy(alpha = 0.10f)
        else -> c.surface
    }
    val arabicFont = com.example.ui.calm.reading.currentArabicFont()
    val formatted = remember(text, arabicFont) {
        com.example.ui.calm.reading.arabicStyled(runCatching { BidiFormatter.formatMixedPersianText(text) }.getOrDefault(text), arabicFont)
    }
    val isLtrOption = remember(text) { BidiFormatter.isPredominantlyLtrFormulaOrEnglish(text) }
    Surface(
        onClick = onClick,
        enabled = state == OptionState.IDLE,
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        border = border,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (optionNumber != null || state == OptionState.CORRECT || state == OptionState.WRONG) {
                Surface(
                    shape = CircleShape,
                    color = when (state) {
                        OptionState.CORRECT -> CalmSuccess
                        OptionState.WRONG -> c.error
                        else -> c.surfaceVariant
                    },
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        when (state) {
                            OptionState.CORRECT -> Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "درست",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            OptionState.WRONG -> Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "نادرست",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            else -> Text(
                                text = faDigits(optionNumber ?: 1),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = c.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            val formulaOnly = remember(text) {
                com.example.ui.math.MathEngine.blocks(text).singleOrNull() as? com.example.ui.math.MathEngine.MathBlock.Display
            }
            if (formulaOnly != null) {
                com.example.ui.math.MathFormula(
                    source = formulaOnly.source,
                    modifier = Modifier.weight(1f),
                    display = false,
                    fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                    color = if (state == OptionState.DIM) c.onSurfaceVariant else c.onSurface
                )
            } else
            Text(
                formatted,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge.copy(
                    textDirection = if (isLtrOption) TextDirection.Ltr else TextDirection.Rtl
                ),
                textAlign = if (isLtrOption) TextAlign.Left else TextAlign.Right,
                color = if (state == OptionState.DIM) c.onSurfaceVariant else c.onSurface
            )
        }
    }
}

@Composable
fun QuietBox(title: String? = null, content: @Composable () -> Unit) {
    val c = MaterialTheme.colorScheme
    // v7-ui: کادرهای نرم تُنال بدون نوار کناری تند. «دام/حواست» گرم و ملایم (نه قرمز هشدار)،
    // «یادت بماند/رمز» بنفش‌گون، بقیه سبز آرام. «سخت است؟» دیگر قرمز نیست.
    val (bg, fg) = when {
        title == null -> c.surfaceContainerHigh to c.onSurfaceVariant
        title.contains("حواست") || title.contains("دام") -> c.errorContainer.copy(alpha = 0.45f) to c.error
        title.contains("یادت") || title.contains("رمز") || title.contains("قلاب") -> c.secondaryContainer.copy(alpha = 0.7f) to c.onSecondaryContainer
        title.contains("سخت") -> c.tertiaryContainer.copy(alpha = 0.55f) to c.onTertiaryContainer
        else -> c.primaryContainer.copy(alpha = 0.45f) to c.onPrimaryContainer
    }
    Surface(
        shape = RoundedCornerShape(com.example.ui.calm.ds.Radius.m),
        color = bg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            if (title != null) {
                Text(
                    title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = fg
                )
                Spacer(Modifier.height(6.dp))
            }
            content()
        }
    }
}

@Composable
private fun FinishedSection(next: ZeroLesson?, onNext: (ZeroLesson) -> Unit, onBack: () -> Unit) {
    if (com.example.ui.theme.isMinimalUi()) FinishedSectionMinimal(next = next, onNext = onNext, onBack = onBack) else FinishedSectionClassic(next = next, onNext = onNext, onBack = onBack)
}

@Composable
private fun FinishedSectionClassic(next: ZeroLesson?, onNext: (ZeroLesson) -> Unit, onBack: () -> Unit) {
    if (com.example.ui.theme.rememberUiPrefs().showIllustrations) {
        // v7 فوق‌گرافیکی ۲: پرتوهای نور + انفجار کاغذ رنگی + جام شناور
        Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
            com.example.ui.calm.art.ConfettiBurst(Modifier.fillMaxSize(), count = 56)
            com.example.ui.calm.art.ArtStage(Modifier.size(180.dp), accent = Color(0xFFF59E0B)) { m ->
                com.example.ui.calm.art.TrophyArt(m)
            }
        }
    } else {
        Spacer(Modifier.height(32.dp))
    }
    Text("آفرین!", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
    Spacer(Modifier.height(8.dp))
    Text(
        "این درس تمام شد و ذخیره شد. مرورش به‌موقع در «امروز» می‌آید.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(28.dp))
    if (next != null) {
        CalmCard(tonal = true, onClick = { onNext(next) }, contentPadding = PaddingValues(20.dp)) {
            Text("درس بعدی", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            val nextTitle = remember(next.title) {
                runCatching { BidiFormatter.formatMixedPersianText(next.title) }.getOrDefault(next.title)
            }
            Text(nextTitle, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Spacer(Modifier.height(16.dp))
            PrimaryAction("برو به درس بعدی") { onNext(next) }
        }
        Spacer(Modifier.height(12.dp))
    }
    TextButton(onClick = onBack) { Text("فعلاً کافی است، برگرد") }
}

@Composable
private fun FinishedSectionMinimal(next: ZeroLesson?, onNext: (ZeroLesson) -> Unit, onBack: () -> Unit) {
    Spacer(Modifier.height(24.dp))
    // مینیمال گرم: همان جام، کوچک و ایستا داخل کاشی رنگی ملایم (بدون کاغذرنگی و صحنهٔ متحرک)
    if (warmArtOn()) {
        WarmArtTile(size = 96.dp, accent = MaterialTheme.colorScheme.tertiary, corner = 28.dp) { m -> com.example.ui.calm.art.TrophyArt(m) }
        Spacer(Modifier.height(14.dp))
    }
    Text("آفرین!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    Spacer(Modifier.height(2.dp))
    Text("درس تمام شد", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
    Spacer(Modifier.height(8.dp))
    Text(
        "این درس تمام شد و ذخیره شد. مرورش به‌موقع در «امروز» می‌آید.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(28.dp))
    if (next != null) {
        CalmCard(tonal = true, onClick = { onNext(next) }, contentPadding = PaddingValues(20.dp)) {
            Text("درس بعدی", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            val nextTitle = remember(next.title) {
                runCatching { BidiFormatter.formatMixedPersianText(next.title) }.getOrDefault(next.title)
            }
            Text(nextTitle, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(16.dp))
            PrimaryAction("برو به درس بعدی") { onNext(next) }
        }
        Spacer(Modifier.height(12.dp))
    }
    TextButton(onClick = onBack) { Text("فعلاً کافی است، برگرد") }
}

/* ───────────── redesign-wash: خوانندهٔ «موج رنگ» ───────────── */

/**
 * بدنهٔ خوانندهٔ درس در سبک «موج رنگ». همان بخش‌ها (IntroSection، StepSection، ExampleSection، SummarySection
 * با واژه‌نامه و کادرها، CheckSection) و همان کارها (حفظی‌ها، نشان، پیش‌نیازها، فهرست بخش‌ها، بازگشت به درس قبلی،
 * ذخیرهٔ تکمیل) — فقط ظرف و حالت خواندن عوض می‌شود (com.example.ui.wash.WashReaderFrame).
 */
@Composable
private fun WashLessonReaderBody(
    lesson: ZeroLesson,
    sections: List<LessonSection>,
    subjectId: String,
    index: Int,
    onIndexChange: (Int) -> Unit,
    finished: Boolean,
    onFinish: () -> Unit,
    chosenOption: Int,
    onChoose: (Int) -> Unit,
    isOptional: Boolean,
    bookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    nextLesson: ZeroLesson?,
    prerequisiteLinks: List<com.example.data.curriculum.LessonPrerequisiteLink>,
    glossary: GlossaryLookup?,
    viewModel: KonkoorViewModel,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    lessonById: Map<String, ZeroLesson>
) {
    val accent = MaterialTheme.colorScheme.primary
    val parts = remember(sections) { sections.map { sectionPart(it) } }
    val labels = remember(sections) { sections.map { sectionShortLabel(it) } }
    var showOutline by remember { mutableStateOf(false) }
    var showStuck by remember(lesson.id) { mutableStateOf(false) }
    val hasPrerequisites = remember(lesson.id, uiState.allLessons) {
        runCatching { StuckResolver.hasAnyLink(lesson, uiState.allLessons) }.getOrDefault(false)
    }
    val previousLessonId = nav.stack.getOrNull(nav.stack.lastIndex - 1)?.let { it as? Route.Lesson }?.lessonId
    val previousTitle = remember(previousLessonId) { previousLessonId?.let { lessonById[it]?.title } }
    val dark = com.example.ui.wash.LocalWashColors.current?.dark ?: (MaterialTheme.colorScheme.background.red < 0.5f)
    val wc = remember(subjectId, dark) { com.example.ui.wash.WashPalette.colors(subjectId, dark) }

    com.example.ui.wash.WashReaderFrame(
        subjectId = subjectId,
        breadcrumb = remember(lesson.id) { lessonBreadcrumb(lesson, subjectId) },
        sectionLabels = labels,
        index = index,
        onIndexChange = onIndexChange,
        finished = finished,
        onFinish = onFinish,
        onClose = { nav.pop() },
        headerActions = {
            if (!finished && sections.size > 1) {
                com.example.ui.wash.WashIconButton(
                    androidx.compose.material.icons.Icons.AutoMirrored.Filled.List,
                    "فهرست بخش‌ها",
                    onClick = { showOutline = true },
                    modifier = Modifier.testTag("lesson_outline_btn")
                )
            }
        },
        chips = {
            com.example.ui.wash.WashChip(
                "حفظی‌های این درس",
                selected = false,
                icon = Icons.Outlined.Lightbulb,
                onClick = { nav.push(Route.LessonMemorize(lesson.id)) },
                modifier = Modifier.testTag("lesson_memorize_btn")
            )
            com.example.ui.wash.WashChip(
                if (bookmarked) "نشان‌شده" else "نشان کردن",
                selected = bookmarked,
                icon = if (bookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                onClick = onToggleBookmark
            )
            if (hasPrerequisites) {
                com.example.ui.wash.WashChip(
                    "مشکل دارم؟ پیش‌نیازها",
                    selected = false,
                    onClick = { showStuck = true },
                    modifier = Modifier.testTag("stuck_on_topic_btn")
                )
            }
            if (previousTitle != null) {
                com.example.ui.wash.WashChip(
                    "بازگشت به «$previousTitle»",
                    selected = false,
                    onClick = { nav.pop() },
                    modifier = Modifier.widthIn(max = 260.dp).testTag("back_to_previous_lesson")
                )
            }
            if (isOptional) OptionalBadge()
        },
        track = {
            LessonStepTrack(
                parts = parts,
                current = index,
                finished = finished,
                onClick = if (!finished && sections.size > 1) ({ showOutline = true }) else null
            )
        },
        section = { i ->
            // redesign-wash: لایهٔ مبتدی + نمودار توضیحی + «حفظ کن» بالای مقدمه (داده‌های افزوده؛ متن درس دست‌نخورده).
            // اشتباه در «حفظ کن» از همان مسیر موجود (ثبت نتیجهٔ مینی‌چک ← موتور تطبیقی و صف مرور) ثبت می‌شود.
            if (i == 0) com.example.ui.wash.WashLessonDiagram(lesson, onRecallMiss = { viewModel.recordMiniCheckAttempt(lesson, false) })
            when (val s = sections.getOrNull(i)) {
                null -> Unit
                LessonSection.Intro -> IntroSection(
                    lesson,
                    sections.size,
                    prerequisiteLinks = prerequisiteLinks,
                    onOpenLesson = { id -> if (id != lesson.id) nav.push(Route.Lesson(id)) },
                    allLessons = uiState.allLessons,
                    progress = uiState.lessonProgressMap,
                    glossary = glossary
                )
                is LessonSection.Step -> StepSection(lesson, s, accent)
                is LessonSection.Example -> ExampleSection(s, accent)
                is LessonSection.Summary -> SummarySection(s, lesson.id)
                LessonSection.Check -> CheckSection(lesson, chosenOption, onChoose)
            }
        },
        focusText = {
            com.example.ui.wash.WashLessonDiagram(lesson, onRecallMiss = { viewModel.recordMiniCheckAttempt(lesson, false) })
            WashFocusLessonText(lesson)
            if (sections.any { it == LessonSection.Check }) {
                Spacer(Modifier.height(16.dp))
                CheckSection(lesson, chosenOption, onChoose)
            }
        },
        finishedContent = {
            val nextTitle = remember(nextLesson?.id) {
                nextLesson?.let { n -> runCatching { BidiFormatter.formatMixedPersianText(n.title) }.getOrDefault(n.title) }
            }
            com.example.ui.wash.WashCompletion(
                colors = wc,
                nextTitle = nextTitle,
                onNext = { nextLesson?.let { nav.openLesson(it.id) } },
                onBack = { nav.pop() }
            )
        }
    )

    if (showStuck) {
        StuckOnTopicSheet(
            lesson = lesson,
            uiState = uiState,
            onOpenLesson = { id ->
                showStuck = false
                if (id != lesson.id) nav.push(Route.Lesson(id))
            },
            onDismiss = { showStuck = false }
        )
    }
    if (!finished && showOutline && sections.size > 1) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showOutline = false }) {
            val c = MaterialTheme.colorScheme
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(com.example.ui.wash.WashShapes.l)
                    .background(c.surface)
                    .padding(12.dp)
            ) {
                Text("بخش‌های این درس", style = MaterialTheme.typography.headlineSmall, color = c.onSurface, modifier = Modifier.padding(bottom = 8.dp))
                androidx.compose.foundation.lazy.LazyColumn(
                    state = androidx.compose.foundation.lazy.rememberLazyListState(initialFirstVisibleItemIndex = (index - 2).coerceAtLeast(0)),
                    modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp)
                ) {
                    items(sections.size, key = { "wo_$it" }) { i ->
                        val sel = i == index
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(com.example.ui.wash.WashShapes.m)
                                .background(if (sel) c.primary else Color.Transparent)
                                .clickable { onIndexChange(i); showOutline = false }
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            com.example.ui.calm.art.GlyphBadge(parts[i].glyph, lessonPartAccent(parts[i]), size = 30.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                labels[i],
                                style = MaterialTheme.typography.titleSmall,
                                color = if (sel) c.onPrimary else c.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (i < index) Icon(Icons.Filled.Check, contentDescription = "خوانده شد", tint = if (sel) c.onPrimary else c.primary)
                        }
                    }
                }
            }
        }
    }
}

/**
 * «متن کامل / تمرکز»: کل درس به‌صورت متن ساده با حروف درشت (مقیاس درشت‌تر در WashReaderFrame).
 * همهٔ محتوا: عنوان، چرا سخت است، همهٔ گام‌ها با نمودار متنی و رمز حفظ، مثال‌ها با پاسخ و دام، فرمول‌ها،
 * نکته‌ها، دام‌های کنکور و واژه‌نامه (کادر). سؤال پایانی تعاملی پس از آن می‌آید.
 */
@Composable
private fun WashFocusLessonText(lesson: ZeroLesson) {
    val c = MaterialTheme.colorScheme
    val accent = c.primary
    Text(displayLessonTitle(lesson), style = MaterialTheme.typography.headlineMedium, color = c.onSurface)
    if (lesson.subtitle.isNotBlank()) {
        Text(lesson.subtitle, style = MaterialTheme.typography.titleSmall, color = c.onSurfaceVariant)
    }
    if (lesson.whyStudentsStruggle.isNotBlank()) {
        Spacer(Modifier.height(10.dp))
        QuietBox("سخت است؟") { ReadingText(lesson.whyStudentsStruggle, accent) }
    }
    lesson.steps.filter { it.title.isNotBlank() || it.simpleExplanation.isNotBlank() }.forEachIndexed { i, st ->
        Spacer(Modifier.height(18.dp))
        Text("${faDigits(i + 1)}. ${st.title}", style = MaterialTheme.typography.titleLarge, color = c.onSurface)
        Spacer(Modifier.height(6.dp))
        if (st.simpleExplanation.isNotBlank()) ReadingText(st.simpleExplanation, accent)
        if (st.visualDiagramText.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            ReadingText(st.visualDiagramText, accent)
        }
        val hook = com.example.data.curriculum.MnemonicPurge1406.display(st.memoryTrick)
        if (hook.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            QuietBox("یادت بماند") { ReadingText(hook, accent) }
        }
    }
    lesson.workedExamples.filter { it.question.isNotBlank() }.forEachIndexed { i, ex ->
        Spacer(Modifier.height(18.dp))
        Text("مثال ${faDigits(i + 1)}", style = MaterialTheme.typography.titleLarge, color = c.onSurface)
        ReadingText(ex.question, accent)
        if (ex.stepByStepSolution.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            QuietBox("پاسخ گام‌به‌گام") { ReadingText(ex.stepByStepSolution, accent) }
        }
        if (ex.commonTrapAlert.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            QuietBox("حواست باشد") { ReadingText(ex.commonTrapAlert, accent) }
        }
    }
    val formulas = lesson.goldenFormulas.map { it.trim() }.filter { it.isNotBlank() }.distinct()
    if (formulas.isNotEmpty()) {
        Spacer(Modifier.height(18.dp))
        QuietBox("فرمول‌های طلایی") { formulas.forEach { ReadingText("• $it", accent) } }
    }
    val points = lesson.keyPoints.map { it.trim() }.filter { it.isNotBlank() && it !in formulas }.distinct()
    if (points.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        QuietBox("نکته‌های مهم") { points.forEach { ReadingText("• $it", accent) } }
    }
    val traps = lesson.examTraps.map { it.trim() }.filter { it.isNotBlank() }.distinct()
    if (traps.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        QuietBox("دام‌های کنکور") { traps.forEach { ReadingText("• $it", accent) } }
    }
    val glossary = lesson.glossary.filter { it.term.isNotBlank() && it.meaning.isNotBlank() }
    if (glossary.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        QuietBox("واژه‌نامه") {
            glossary.forEach { g -> ReadingText("${g.term}: ${g.meaning}", accent) }
        }
    }
}
