package com.example.ui.calm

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
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.luminance
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.QuestionAnswer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.ui.calm.reading.ArabicAwareText as Text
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
import androidx.compose.ui.layout.onSizeChanged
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
internal sealed interface LessonSection {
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

internal fun buildSections(lesson: ZeroLesson): List<LessonSection> = buildList {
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

/** شمارندهٔ سرِ صفحه: «گام ۶ از ۲۰» برای گام‌ها، نام بخش برای بقیه. */
private fun sectionCounterLabel(section: LessonSection): String = when (section) {
    is LessonSection.Step -> "گام ${faDigits(section.index + 1)} از ${faDigits(section.total)}"
    else -> sectionShortLabel(section)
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
    // lesson-perf: بدنهٔ غنی‌شده، بخش‌ها، پیش‌نیازها، واژه‌نامه، سهم خواندن و تک‌نمونه‌های سنگین (سؤال‌های کنکور،
    // شکل‌ها، انبارهای SharedPreferences) و متن بخش اول همه یک‌جا روی Dispatchers.Default (LessonReaderPrep)؛
    // تا آن لحظه اسکلت سبک. بار دوم از کش، بی‌درنگ.
    val appContext = androidx.compose.ui.platform.LocalContext.current.applicationContext
    val warmParams = rememberReadingWarmParams(MaterialTheme.colorScheme.primary)
    // v78.1: a lesson whose preparation throws is logged and shown as an error page (not an endless skeleton / crash).
    var prepError by remember(raw.id) { mutableStateOf(false) }
    val prepState by androidx.compose.runtime.produceState(
        LessonReaderPrepCache.ifReady(raw.id, uiState.allLessons), raw.id, uiState.allLessons
    ) {
        val ready = LessonReaderPrepCache.ifReady(raw.id, uiState.allLessons)
        value = ready ?: runCatching {
            LessonReaderPrepCache.load(raw, uiState.allLessons, uiState.lessonProgressMap, appContext, warmParams)
        }.getOrElse { e ->
            if (e is kotlinx.coroutines.CancellationException) throw e
            logOpenError("lesson ${raw.id}", e)
            prepError = true
            null
        } ?: value
    }
    // v78.2 smoothness: a prep ready in the first frame (pressed-row prefetch / cache) opens at once; one that lands while
    // the open cross-fade runs waits for it to settle, so the reader body never replaces the skeleton mid-animation.
    val prep = rememberHeldUntilSettled(prepState?.takeIf { it.lessonId == raw.id })
    if (prep == null && prepError) {
        OpenErrorPage(raw.title, nav)
        return
    }
    if (prep == null) {
        Column(Modifier.fillMaxSize()) {
            // m28: while the lesson is prepared, the same coloured «معلم ۲۸» header as the ready reader (default look only)
            if (LocalLookSkin.current == null) {
                val sid = remember(raw.id) { raw.normalizedSubjectId() }
                com.example.ui.m28.M28LessonHeader(
                    subjectId = sid,
                    title = raw.title,
                    subtitle = remember(raw.id) { lessonBreadcrumb(raw, sid) },
                    progress = 0f,
                    progressLine = "",
                    onBack = { nav.pop() },
                )
            } else BackHeader(raw.title, onBack = { nav.pop() })
            CatalogLoadingSkeleton()
        }
        return
    }
    val lesson: ZeroLesson = prep.lesson
    val sections = prep.sections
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
        prep.prerequisiteLinks, lesson.id, uiState.allLessons
    ) {
        if (prep.source === uiState.allLessons) return@produceState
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
    // v78.2 smoothness: sibling order (subject sort + topological order) off the UI thread unless already cached
    val siblings by androidx.compose.runtime.produceState(
        remember(lesson.id, siblingSource) { if (isOptional) null else subjectLessonsInOrderIfCached(raw.normalizedSubjectId(), siblingSource) } ?: emptyList(),
        lesson.id, siblingSource
    ) {
        if (value.isNotEmpty()) return@produceState
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            runCatching {
                if (isOptional) com.example.data.catalog.OptionalLibrary1406.siblingsOf(raw.id) else orderedSiblings(raw, siblingSource)
            }.getOrDefault(emptyList())
        }
    }
    val siblingNext = remember(siblings, lesson.id) {
        val i = siblings.indexOfFirst { it.id == lesson.id }
        if (i >= 0) siblings.getOrNull(i + 1) else null
    }
    val nextLesson = if (inPath) pathInfo?.second?.takeIf { it.id != lesson.id } ?: siblingNext else siblingNext
    // پیش‌ساخت فقط درس بعدی با مکث کوتاه تا فریم اول باز شدن درس روان بماند.
    androidx.compose.runtime.LaunchedEffect(lesson.id, nextLesson?.id) {
        val target = nextLesson ?: siblings.getOrNull(siblings.indexOfFirst { it.id == lesson.id } + 1) ?: return@LaunchedEffect
        kotlinx.coroutines.delay(500)
        LessonReaderPrepCache.prefetch(
            listOf(target),
            uiState.allLessons, uiState.lessonProgressMap, appContext, warmParams
        )
    }
    val marksStore = remember(appContext) { lessonMarksStoreFor(appContext) }
    val markScope = remember(lesson.id, marksStore) { LessonMarkScope(lesson.id, marksStore) }

    // ── واژه‌نامهٔ سراسری: اصطلاح‌های فنی این درس لمس‌پذیر می‌شوند (با مکث کوتاه پس از باز شدن درس) ──
    var glossaryEntry by remember(lesson.id) { mutableStateOf<GlossaryEntry?>(null) }
    val glossaryData by androidx.compose.runtime.produceState(prep.glossary, lesson.id, uiState.allLessons) {
        if (value != null && prep.source === uiState.allLessons) return@produceState
        kotlinx.coroutines.delay(350)
        value = runCatching { LessonReaderPrepCache.glossaryJob(lesson, uiState.allLessons).await() }.getOrNull()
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

    // «سبک خواندن» (برای همین درس اگر سبک ویژه دارد) + «حالت خواندن» (جدا و ترکیب‌پذیر با هر سبک).
    val pickedMode = rememberReadingStyle(lesson.id)
    val wideScreen = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 600
    val keypadOn = com.example.ui.keypad.keypadModeActive()
    // «دو ستونه / کتابی» فقط روی صفحهٔ پهن (۶۰۰dp به بالا) و بیرون از «حالت هانوفر»؛ وگرنه همان عمودی.
    val readingMode = if (pickedMode == ReadingStyle.BOOK && (!wideScreen || keypadOn)) ReadingStyle.VERTICAL else pickedMode
    val modes = rememberReadingModes()
    // تمرکز (جمله‌به‌جمله) حالت است نه سبک: با هر سبک و در همهٔ بخش‌ها؛ «تمرکز تیره» همیشه با تمرکز.
    // looks-10: ظاهر «تمرکز» تمرکز را همیشه روشن دارد
    val focusOn = modes.focus || readingMode == ReadingStyle.PAGE_DARK_FOCUS || LocalLookSkin.current?.focus == true
    val readerFocus = remember(lesson.id) { ReaderFocus() }
    androidx.compose.runtime.SideEffect { readerFocus.enabled = focusOn }
    // v71: «معلم ۲۸» reader — the default reading (vertical scroll, no special look / focus / paged / ruler) shows the
    // whole lesson as ONE lazy list of small blocks (M28LessonFlow.kt), built on Dispatchers.Default; the other reading
    // styles keep their section-by-section views.
    var flowFailed by remember(lesson.id) { mutableStateOf(false) }
    val m28Flow = LocalLookSkin.current == null && readingMode == ReadingStyle.VERTICAL && !focusOn &&
        modes.flow != ReadingFlow.PAGED && !modes.ruler && !flowFailed
    val flowDigits = LocalAppThemeController.current.usePersianDigits
    val flowTitles = LocalLessonLinker.current?.titles
    val flowMnemonics = LocalAppThemeController.current.showMnemonicsAndMemoryTricks
    val flowDoc by androidx.compose.runtime.produceState<M28LessonDoc?>(
        m28LessonDocCached(m28DocKey(lesson.id, flowDigits, flowTitles, flowMnemonics)), m28Flow, lesson.id, sections, flowDigits, flowTitles, flowMnemonics) {
        if (!m28Flow || value != null) return@produceState
        // Built on the IO pool (never queued behind the Default warm-ups that start with a lesson); if it is not ready
        // within 4 s (normally well under 100 ms) the lesson opens in the section-by-section reader instead.
        val job = M28FlowScope.async {
            runCatching { buildM28LessonDoc(lesson, sections, flowDigits, flowTitles, flowMnemonics) }
                .onFailure { e -> android.util.Log.w("M28LessonFlow", "block list failed for ${lesson.id}", e) }
                .getOrNull()
        }
        value = kotlinx.coroutines.withTimeoutOrNull(4_000) { job.await() }
        // a lesson whose blocks cannot be built opens in the section-by-section reader instead of a skeleton forever
        if (value == null) flowFailed = true
    }
    val flowList = rememberSaveable(lesson.id, saver = androidx.compose.foundation.lazy.LazyListState.Saver) { androidx.compose.foundation.lazy.LazyListState() }
    var flowJump by remember(lesson.id) { mutableIntStateOf(-1) }
    // the section-by-section views pre-style every section in the background; the m28 list builds its own blocks
    // (v71: skipped there, so the two background jobs do not fight over the 2 big cores while the lesson opens)
    androidx.compose.runtime.LaunchedEffect(prep.lessonId, glossaryData != null, warmParams, m28Flow) {
        if (!m28Flow) LessonReaderPrepCache.prewarmRest(prep, warmParams, glossaryData, appContext)
    }
    if (m28Flow) {
        val doc = flowDoc
        androidx.compose.runtime.LaunchedEffect(doc, flowList) {
            if (doc == null) return@LaunchedEffect
            androidx.compose.runtime.snapshotFlow { flowList.firstVisibleItemIndex }
                .collect { fi -> val sec = doc.blocks.getOrNull(fi)?.sec ?: 0; if (sec != index) index = sec }
        }
        androidx.compose.runtime.LaunchedEffect(flowJump, doc) {
            val j = flowJump
            if (doc == null || j < 0) return@LaunchedEffect
            flowList.scrollToItem(doc.sectionStart.getOrElse(j) { 0 })
            flowJump = -1
        }
    }

    androidx.compose.runtime.CompositionLocalProvider(LocalLessonMarks provides markScope, LocalGlossary provides glossaryLookup) {
    ReaderPaperTheme(modes.paper) {
    com.example.ui.calm.pagestyles.PageStyleTheme(readingMode) {
    Column(modifier = Modifier.fillMaxSize().testTag("lesson_reader_root")) {
        // ── m28 (restyle «عین معلم ۲۸»): سربرگ رنگی درس با نشان درس، نوار پیشرفت، زبانه‌ها و تراشه‌ها ──
        // ظاهرهای ویژه (LookSkin) و سبک‌های صفحه همان سربرگ آرام قبلی را دارند.
        val parts = remember(sections) { sections.map { sectionPart(it) } }
        var showOutline by remember { mutableStateOf(false) }
        var showStuck by remember(lesson.id) { mutableStateOf(false) }
        val m28Header = LocalLookSkin.current == null && !readingMode.isPageStyle
        if (m28Header) {
            val bookmarked = progress?.isBookmarked == true
            // v72: literal Moalem28 LessonScreen header — subtitle «درس • فصل x از n», emblem ring = read share of the book,
            // bar = position, «خوانده‌شده: …», one «Tт» button, tabs and equal-width study chips (bookmark moved to the end row).
            val tones72 = com.example.ui.m28.subjectTones(subject.id)
            val pos72 = remember(siblings, lesson.id) { siblings.indexOfFirst { it.id == lesson.id } }
            val count72 = siblings.size.coerceAtLeast(1)
            val readCount72 = remember(siblings, uiState.lessonProgressMap) { siblings.count { uiState.lessonProgressMap[it.id]?.isCompleted == true } }
            val curRead72 = progress?.isCompleted == true
            com.example.ui.m28.M28LessonHeader(
                subjectId = subject.id,
                title = lesson.title,
                subtitle = if (pos72 >= 0) "${subject.shortTitle} • درس ${faDigits(pos72 + 1)} از ${faDigits(siblings.size)}"
                    else remember(lesson.id) { lessonBreadcrumb(lesson, subject.id) },
                progress = if (pos72 >= 0) (pos72 + 1f) / count72 else if (finished || sections.isEmpty()) 1f else (index + 1f) / sections.size,
                emblemProgress = readCount72.toFloat() / count72,
                progressLine = "خوانده‌شده: ${faDigits(readCount72)} از ${faDigits(siblings.size)} درس" + if (curRead72) " • این درس ✓" else "",
                onBack = { nav.pop() },
                trailing = {
                    // v77: literal Moalem28 LessonScreen «Tт» — IconButton «تنظیم متن» opens the settings page («نوشتار درسنامه»);
                    // the per-lesson reading-style chooser stays reachable from settings › «نوشتار درسنامه»
                    androidx.compose.material3.IconButton(onClick = { nav.push(Route.Tool(ToolId.ADVANCED_SETTINGS)) }, modifier = Modifier.testTag("reading_style_switch")) {
                        androidx.compose.material3.Icon(Icons.Rounded.TextFields, "تنظیم متن", tint = tones72.text)
                    }
                },
                tabs = listOf("درسنامه" to com.example.ui.m28.AppIcons.TabText, "حفظی‌ها" to com.example.ui.m28.AppIcons.TabCodes),
                selectedTab = 0,
                onTab = { i -> if (i == 1) nav.push(Route.LessonMemorize(lesson.id)) },
                chips = buildList {
                    if (!finished && sections.size > 1) add(com.example.ui.m28.M28Chip("بخش‌ها", com.example.ui.m28.AppIcons.TabMap, sections.size, "m28_chip_outline") { showOutline = true })
                    if (prep.hasPrerequisites) add(com.example.ui.m28.M28Chip("پیش‌نیاز", com.example.ui.m28.AppIcons.TabTips, prerequisiteLinks.size.takeIf { it > 0 }, "m28_chip_prereq") { showStuck = true })
                    add(com.example.ui.m28.M28Chip("حفظی", com.example.ui.m28.AppIcons.TabFreq, null, "m28_chip_memo") { nav.push(Route.LessonMemorize(lesson.id)) })
                }
            )
        } else {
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
        }
        // ── v7 درس مصوّر: نشانگر گام‌ها (هر بخش به رنگ نوع خودش) ──
        if (readingMode.isPageStyle) {
            // سبک‌های صفحه: نوار نازک پیشرفت به‌جای نشانگر قطعه‌قطعه (همان کار: لمس = فهرست بخش‌ها)
            com.example.ui.calm.pagestyles.PageProgressBar(
                current = index,
                count = sections.size,
                finished = finished,
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 2.dp),
                onClick = if (!finished && sections.size > 1) ({ showOutline = true }) else null
            )
        } else if (LocalLookSkin.current != null) {
            // visual-redesign: نوار پیشرفت هر ظاهر تازه (همان کار: لمس = فهرست بخش‌ها)
            SkinProgress(
                count = sections.size,
                current = index,
                finished = finished,
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 2.dp),
                onClick = if (!finished && sections.size > 1) ({ showOutline = true }) else null
            )
        } else if (!m28Header) {
        LessonStepTrack(
            parts = parts,
            current = index,
            finished = finished,
            modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 2.dp),
            onClick = if (!finished && sections.size > 1) ({ showOutline = true }) else null
        )
        }
        if (isOptional) {
            OptionalBadge(Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp))
        }
        // merge (Konkur planner): how much of this lesson's textbook reading the planner logged, while not finished yet
        // lesson-perf: سهم خواندن از SharedPreferences در آماده‌سازی پس‌زمینه خوانده شد (نه روی ترد UI)
        val plannerReadShare = if (progress?.isCompleted == true) 0 else prep.readShare
        if (plannerReadShare in 1..97) {
            PlannerReadShareLine(plannerReadShare, Modifier.padding(horizontal = ScreenPadding, vertical = 4.dp))
        }

        // ── عنوان بخش فعلی + «مشکل دارم / پیش‌نیازها» + فهرست بخش‌ها، در یک ردیف ──
        // lesson-perf: PrerequisiteGraphResolver.resolve در آماده‌سازی پس‌زمینه
        val hasPrerequisites = prep.hasPrerequisites
        val previousLessonId = nav.stack.getOrNull(nav.stack.lastIndex - 1)?.let { it as? Route.Lesson }?.lessonId
        val previousTitle = remember(previousLessonId) { previousLessonId?.let { lessonById[it]?.title } }
        // «ظاهر و چیدمان»: در مدل‌های غیر «آرام» روی صفحهٔ باریک (هانوفر ۳۲۰dp) عنوان بخش در ردیف خودش می‌آید تا دکمه‌ها
        // آن را تا «..» یا صفر فشرده نکنند. «آرام» (پیش‌فرض) دقیقاً همان ردیف قبلی است.
        // visual-redesign: ظاهرهای تازه مقیاس «آرام» را دارند، پس همان ردیف «آرام» (جا برای متن درس در صفحهٔ اول)
        val sectionLabelOwnRow = LocalAppLook.current != AppLook.CALM && LocalAppLook.current.skin == null &&
            androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 360
        if (sectionLabelOwnRow && !finished && sections.isNotEmpty()) {
            val part = parts[index]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = ScreenPadding, end = ScreenPadding, top = 4.dp)
                    .testTag("lesson_section_label_row"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                com.example.ui.calm.art.GlyphBadge(part.glyph, lessonPartAccent(part), size = 24.dp)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${sectionShortLabel(sections[index])} — ${faDigits(index + 1)} از ${faDigits(sections.size)}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = lessonPartAccent(part),
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (!m28Flow) Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = ScreenPadding, end = 4.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // v70: with the «معلم ۲۸» header the section name is already under its bar, so this row has no label
            // (on 360dp at font ×1.3 the squeezed label showed only «.»)
            if (!finished && sections.isNotEmpty() && !sectionLabelOwnRow && !m28Header) {
                val part = parts[index]
                com.example.ui.calm.art.GlyphBadge(part.glyph, lessonPartAccent(part), size = 24.dp)
                Spacer(Modifier.width(8.dp))
                Text(
                    // «گام ۶ از ۲۰»: شمارهٔ گام از کل گام‌ها؛ بخش‌های دیگر فقط نامشان (نقطهٔ «·» در وزیرمتن شبیه «۰» دیده می‌شد)
                    text = sectionCounterLabel(sections[index]),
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
            // «سبک خواندن»: تغییر سریع از داخل درس (همان تنظیم ذخیره‌شده)
            if (!finished) {
                // v70 smoothness: the style-preview model of the current step is built on Dispatchers.Default
                val previewSrc by androidx.compose.runtime.produceState<com.example.ui.calm.pagestyles.StylePreviewSource?>(null, lesson.id, index, sections) {
                    value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { runCatching {
                        val st = (sections.getOrNull(index) as? LessonSection.Step)
                            ?: (sections.firstOrNull { it is LessonSection.Step } as? LessonSection.Step)
                        st?.let {
                            val main = splitDetailedPart(it.step.simpleExplanation).first
                            com.example.ui.calm.pagestyles.StylePreviewSource(
                                com.example.ui.calm.pagestyles.StepModelCache.get(it.step.title, main), it.index, it.total
                            )
                        }
                    }.getOrNull() }
                }
                ReadingStyleQuickSwitch(lessonId = lesson.id, preview = previewSrc)
            }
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
            com.example.ui.keypad.BlockKeypadShortcuts() // «حالت هانوفر»: میان‌برهای سراسری تا پنجره / برگه باز است کار نمی‌کنند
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
                                .clickable { if (m28Flow) flowJump = secIdx else index = secIdx; showOutline = false }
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

        // «متوجه شدم» (دکمهٔ پایین و کلید ۵ در «حالت هانوفر»): همان کار قبلی دکمه، بی‌هیچ تغییر.
        val onUnderstood: () -> Unit = {
            val isLast = index == sections.lastIndex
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
        // «سبک خواندن»: سبک‌های افزوده (تمرکز، پرسش و پاسخ، فقط نکته‌ها، کشویی عمودی، کتابی) فقط نمایش‌اند.
        val focusPos = remember(lesson.id) { androidx.compose.runtime.mutableStateMapOf<Int, Int>() }
        val qaOpen = remember(lesson.id) { androidx.compose.runtime.mutableStateMapOf<Int, Boolean>() }
        val focusCount: (Int) -> Int = { si -> (sections.getOrNull(si) as? LessonSection.Step)?.let { focusChunks(splitDetailedPart(it.step.simpleExplanation).first).size } ?: 0 }
        // «حالت هانوفر»: ۴/۶، * / # و ← → (راست‌به‌چپ) بخش قبلی/بعدی، ۲/۸ پیمایش، ۵ «متوجه شدم».
        // در «تمرکز» ۴/۶ اول تکهٔ قبلی/بعدی همان گام؛ در «پرسش و پاسخ» ۵ اول توضیح را باز می‌کند.
        val keyScroll = remember(lesson.id) { arrayOfNulls<androidx.compose.foundation.gestures.ScrollableState>(1) }
        val keyScope = rememberCoroutineScope()
        com.example.ui.keypad.RegisterReaderKeys { k ->
            val isStep = !finished && sections.getOrNull(index) is LessonSection.Step
            when (k) {
                com.example.ui.keypad.ReaderKey.PREV -> {
                    val pos = focusPos[index] ?: 0
                    if (focusOn && !finished && readerFocus.section(index)?.prev() == true) Unit
                    else if (readingMode == ReadingStyle.FOCUS && isStep && pos > 0) focusPos[index] = pos - 1
                    else if (!finished && index > 0) index--
                    true
                }
                com.example.ui.keypad.ReaderKey.NEXT -> {
                    val pos = focusPos[index] ?: 0
                    if (focusOn && !finished && readerFocus.section(index)?.next() == true) Unit
                    else if (readingMode == ReadingStyle.FOCUS && isStep && pos < focusCount(index) - 1) focusPos[index] = pos + 1
                    else if (!finished && index < sections.lastIndex) index++
                    true
                }
                com.example.ui.keypad.ReaderKey.CONFIRM -> {
                    if (readingMode == ReadingStyle.QA && isStep && qaOpen[index] != true) qaOpen[index] = true
                    else if (!finished) onUnderstood()
                    true
                }
                com.example.ui.keypad.ReaderKey.SCROLL_UP, com.example.ui.keypad.ReaderKey.SCROLL_DOWN -> {
                    val sc = keyScroll[0]
                    if (sc != null) {
                        val dy = if (k == com.example.ui.keypad.ReaderKey.SCROLL_UP) -260f else 260f
                        keyScope.launch { sc.animateScrollBy(dy) }
                    }
                    true
                }
            }
        }

        // ── متن بخش ──
        // «سبک خواندن» (reading_style_prefs_v1): عمودی = همان رفتار قبلی؛ بقیه فقط شیوهٔ نمایش همین بخش‌ها.
        val sectionBody: @Composable (Int) -> Unit = { i -> androidx.compose.runtime.CompositionLocalProvider(LocalNotInBookLessonId provides lesson.id) {
            // «در کتاب نیست»: درس افزودهٔ AI Studio (cb0d7c67) بالای هر بخش برچسب می‌گیرد؛ متن درس دست نمی‌خورد
            if (i != -1 && com.example.data.curriculum.NotInBook1406.isLesson(lesson.id)) {
                NotInBookTag(Modifier.padding(bottom = 10.dp), wholeLesson = true)
            }
            if (i == -1) {
                FinishedSection(nextLesson, onNext = { n -> nav.openLesson(n.id) }, onBack = { nav.pop() })
                // «حفظ کن» (تاشو): اشتباه فقط از همان ثبت نتیجهٔ مینی‌چک موجود ثبت می‌شود.
                Spacer(Modifier.height(16.dp))
                com.example.ui.learn.LessonRecallCard(lesson, onRecallMiss = { viewModel.recordMiniCheckAttempt(lesson, false) })
            } else FocusSectionHost(readerFocus, i) {
                when (val s = sections[i]) {
                    LessonSection.Intro -> {
                        IntroSection(
                            lesson,
                            sections.size,
                            prerequisiteLinks = prerequisiteLinks,
                            onOpenLesson = { id -> if (id != lesson.id) nav.push(Route.Lesson(id)) },
                            allLessons = uiState.allLessons,
                            progress = uiState.lessonProgressMap,
                            glossary = glossaryLookup,
                            initialPrereqs = prep.prereqs,
                            initialChain = prep.chain
                        )
                        // «با شکل ببین · قدم ۱ از N» (تاشو، یک قدم در هر لحظه؛ داده‌های افزوده، متن درس دست‌نخورده)
                        Spacer(Modifier.height(12.dp))
                        com.example.ui.learn.LessonDiagramCard(lesson)
                    }
                    is LessonSection.Step -> if (readingMode.isPageStyle) StepSection(lesson, s, accent, pageStyle = readingMode) else when (readingMode) {
                        ReadingStyle.FOCUS -> FocusStepSection(lesson, s, accent, focusPos[i] ?: 0) { focusPos[i] = it }
                        ReadingStyle.QA -> QaStepSection(lesson, s, accent, qaOpen[i] == true) { qaOpen[i] = it }
                        ReadingStyle.KEYPOINTS -> KeyPointsStepSection(lesson, s, accent)
                        else -> StepSection(lesson, s, accent)
                    }
                    is LessonSection.Example -> if (readingMode == ReadingStyle.KEYPOINTS) KeyPointsExampleSection(s, accent) else ExampleSection(s, accent)
                    is LessonSection.Summary -> SummarySection(s, lesson.id)
                    LessonSection.Check -> CheckSection(lesson, chosenOption) { opt ->
                        if (chosenOption == -1) {
                            chosenOption = opt
                            viewModel.recordMiniCheckAttempt(lesson, opt == lesson.miniCheck.correctIndex)
                        }
                    }
                }
            }
        } }
        val useSwipe = readingMode == ReadingStyle.SWIPE && !finished && sections.size > 1
        val useCompact = readingMode == ReadingStyle.COMPACT && !finished && sections.isNotEmpty()
        val useVPager = readingMode == ReadingStyle.VPAGER && !finished && sections.size > 1
        val useBook = readingMode == ReadingStyle.BOOK && !finished && sections.size > 1
        // «صفحه‌به‌صفحه» (حالت): پیمایش با انگشت خاموش؛ ورق با نوار پایین (فهرست جمع‌وجور: همان پیمایشی)
        val pagedFlow = modes.flow == ReadingFlow.PAGED && !useCompact && !finished
        var flowScroll by remember(lesson.id) { mutableStateOf<androidx.compose.foundation.ScrollState?>(null) }
        var viewportPx by remember { mutableIntStateOf(0) }
        val padPx = with(androidx.compose.ui.platform.LocalDensity.current) { 40.dp.roundToPx() }
        val rulerBand = with(androidx.compose.ui.platform.LocalDensity.current) { readingStyle().lineHeight.toDp() } * 2.1f
        val rulerDark = readerIsDark()
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .onSizeChanged { viewportPx = (it.height - padPx).coerceAtLeast(1) },
            contentAlignment = Alignment.TopCenter
        ) {
            if (m28Flow) {
                val doc = flowDoc
                androidx.compose.runtime.SideEffect { keyScroll[0] = flowList }
                if (doc == null) CatalogLoadingSkeleton()
                else {
                    val bookmarkedNow = progress?.isBookmarked == true
                    val flowActions = remember(lesson.id, nextLesson?.id, progress?.isCompleted, bookmarkedNow, chosenOption) {
                        M28FlowActions(
                            lesson = lesson,
                            nextLesson = nextLesson,
                            completed = progress?.isCompleted == true,
                            chosenOption = chosenOption,
                            onChoose = { opt ->
                                if (chosenOption == -1) {
                                    chosenOption = opt
                                    viewModel.recordMiniCheckAttempt(lesson, opt == lesson.miniCheck.correctIndex)
                                }
                            },
                            onComplete = { done ->
                                viewModel.saveLessonState(lesson, done, bookmarkedNow, progress?.userNote ?: "", progress?.masteryPercent ?: 0)
                            },
                            onNext = { n -> nav.openLesson(n.id) },
                            onBack = { nav.pop() },
                            bookmarked = bookmarkedNow,
                            onBookmark = { viewModel.toggleBookmark(lesson) },
                        )
                    }
                    androidx.compose.runtime.CompositionLocalProvider(LocalNotInBookLessonId provides lesson.id) {
                        M28LessonList(doc, accent = com.example.ui.m28.subjectTones(subject.id).text, state = flowList, actions = flowActions)
                    }
                }
            } else if (useVPager) {
                // «کشویی عمودی»: هر بخش یک صفحهٔ کامل؛ کشیدن به بالا = بخش بعدی (یک حرکت کوتاه، بی‌حلقه).
                Column(Modifier.fillMaxSize()) {
                    SyncedVerticalPager(
                        count = sections.size,
                        index = index,
                        onIndexChange = { index = it },
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        key = { "vsec_$it" }
                    ) { p ->
                        val pageScroll = rememberScrollState()
                        androidx.compose.runtime.SideEffect { if (p == index) { keyScroll[0] = pageScroll; if (flowScroll !== pageScroll) flowScroll = pageScroll } }
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(pageScroll, enabled = !pagedFlow)
                                .widthIn(max = 680.dp)
                                .padding(horizontal = 22.dp, vertical = 20.dp)
                        ) { sectionBody(p) }
                    }
                    PageDotsAndCounter(sections.size, index, lessonPartAccent(parts[index]), Modifier.padding(horizontal = ScreenPadding))
                }
            } else if (useBook) {
                // «دو ستونه / کتابی» (فقط صفحهٔ پهن): بخش فعلی سمت راست و بخش بعدی سمت چپ، مثل دو صفحهٔ باز کتاب.
                val rightScroll = rememberScrollState()
                val leftScroll = rememberScrollState()
                androidx.compose.runtime.SideEffect { keyScroll[0] = rightScroll; if (flowScroll !== rightScroll) flowScroll = rightScroll }
                Row(Modifier.fillMaxSize().testTag("reading_book_spread"), horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                    Column(Modifier.weight(1f).fillMaxSize().verticalScroll(rightScroll, enabled = !pagedFlow).padding(horizontal = 22.dp, vertical = 20.dp)) {
                        sectionBody(index)
                    }
                    androidx.compose.material3.VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Column(Modifier.weight(1f).fillMaxSize().verticalScroll(leftScroll).padding(horizontal = 22.dp, vertical = 20.dp)) {
                        if (index + 1 <= sections.lastIndex) sectionBody(index + 1)
                    }
                }
            } else if (useSwipe) {
                // «کارت‌های کشویی»: هر بخش یک کارت؛ راست‌به‌چپ (بعدی از چپ)، نقطه‌ها و شمارنده زیر کارت.
                Column(Modifier.fillMaxSize()) {
                    SyncedSwipePager(
                        count = sections.size,
                        index = index,
                        onIndexChange = { index = it },
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        key = { "sec_$it" }
                    ) { p ->
                        val pageScroll = rememberScrollState()
                        androidx.compose.runtime.SideEffect { if (p == index) { keyScroll[0] = pageScroll; if (flowScroll !== pageScroll) flowScroll = pageScroll } }
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(pageScroll, enabled = !pagedFlow)
                                .widthIn(max = 680.dp)
                                .padding(horizontal = 22.dp, vertical = 20.dp)
                        ) { sectionBody(p) }
                    }
                    PageDotsAndCounter(sections.size, index, lessonPartAccent(parts[index]), Modifier.padding(horizontal = ScreenPadding))
                }
            } else if (useCompact) {
                // «فهرست جمع‌وجور»: عنوان همهٔ بخش‌ها؛ هر بار یک بخش باز (همان بخش فعلی).
                var collapsed by rememberSaveable(lesson.id) { mutableStateOf(false) }
                val listState = androidx.compose.foundation.lazy.rememberLazyListState(initialFirstVisibleItemIndex = index)
                androidx.compose.runtime.SideEffect { keyScroll[0] = listState }
                val compactReduce = com.example.ui.calm.art.reduceMotion()
                androidx.compose.runtime.LaunchedEffect(index) {
                    collapsed = false
                    val visible = listState.layoutInfo.visibleItemsInfo.any { it.index == index && it.offset >= 0 }
                    if (!visible) { if (compactReduce) listState.scrollToItem(index) else listState.animateScrollToItem(index) }
                }
                androidx.compose.foundation.lazy.LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().widthIn(max = 720.dp).testTag("reading_compact_list"),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(sections.size, key = { "compact_$it" }) { secIdx ->
                        val sec = sections[secIdx]
                        val part = parts[secIdx]
                        val pAccent = lessonPartAccent(part)
                        val open = secIdx == index && !collapsed
                        CompactRowFrame(open, pAccent) {
                            CompactRowHeader(
                                title = "${sectionShortLabel(sec)} — ${faDigits(secIdx + 1)} از ${faDigits(sections.size)}",
                                subtitle = (sec as? LessonSection.Step)?.step?.title?.takeIf { it.isNotBlank() },
                                expanded = open,
                                accent = pAccent,
                                leading = {
                                    Box(contentAlignment = Alignment.Center) {
                                        com.example.ui.calm.art.GlyphBadge(part.glyph, pAccent, size = 32.dp)
                                        if (secIdx < index) {
                                            Box(
                                                Modifier.align(Alignment.BottomEnd).size(15.dp).background(CalmSuccess, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) { Icon(Icons.Filled.Check, contentDescription = "خوانده شد", tint = Color.White, modifier = Modifier.size(11.dp)) }
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("compact_header_$secIdx")
                            ) {
                                if (secIdx == index) collapsed = !collapsed else { index = secIdx; collapsed = false }
                            }
                            if (open) {
                                Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 18.dp, top = 4.dp)) {
                                    sectionBody(secIdx)
                                }
                            }
                        }
                    }
                }
            } else {
            val reduceMotion = com.example.ui.calm.art.reduceMotion()
            AnimatedContent(
                targetState = if (finished) -1 else index,
                transitionSpec = {
                    if (reduceMotion) {
                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    } else {
                        // v70 smoothness: section change is a short cross-fade only (no slide)
                        fadeIn(tween(140)) togetherWith fadeOut(tween(90))
                    }
                },
                label = "lessonSection"
            ) { i ->
                val sectionScroll = rememberScrollState()
                val shownIndex = if (finished) -1 else index
                androidx.compose.runtime.SideEffect { if (i == shownIndex) { keyScroll[0] = sectionScroll; if (flowScroll !== sectionScroll) flowScroll = sectionScroll } }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(sectionScroll, enabled = !pagedFlow)
                        .widthIn(max = 680.dp)
                        .padding(horizontal = 22.dp, vertical = 20.dp)
                ) {
                    sectionBody(i)
                }
            }
            }
            // «خط‌کش خواندن» (حالت): روی هر سبک؛ لمس متن را نمی‌گیرد
            if (modes.ruler && !finished) {
                ReadingRuler(Modifier.matchParentSize(), rulerBand, rulerDark, MaterialTheme.colorScheme.primary)
            }
        }

        // ── قبلی / متوجه شدم ── (v71: the «معلم ۲۸» list ends with its own «این درس را خواندم» row)
        if (!finished && !m28Flow) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            val barAccent = MaterialTheme.colorScheme.primary
            val curFocus = if (focusOn) readerFocus.section(index) else null
            if (pagedFlow) {
                PageFlowBar(
                    state = flowScroll,
                    viewport = viewportPx,
                    accent = barAccent,
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp),
                    onPastEnd = { if (index < sections.lastIndex) index++ },
                    onBeforeStart = { if (index > 0) index-- }
                )
            }
            if (focusOn && readingMode != ReadingStyle.PAGE_DARK_FOCUS) {
                FocusBar(
                    curFocus,
                    barAccent,
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp),
                    onPastEnd = { if (index < sections.lastIndex) index++ },
                    onBeforeStart = { if (index > 0) index-- }
                )
            }
            if (readingMode == ReadingStyle.PAGED && sections.size > 1) {
                // «صفحه‌به‌صفحه»: دکمه‌های بزرگ «قبلی / بعدی» + همان «متوجه شدم» (بی‌تغییر).
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = ScreenPadding, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BigPrevNextBar(
                        count = sections.size,
                        current = index,
                        accent = lessonPartAccent(parts[index]),
                        onPrev = { if (index > 0) index-- },
                        onNext = { if (index < sections.lastIndex) index++ }
                    )
                    val isLast = index == sections.lastIndex
                    PrimaryAction(
                        if (isLast) "متوجه شدم، تمام" else "متوجه شدم",
                        modifier = Modifier.fillMaxWidth()
                    ) { onUnderstood() }
                }
            } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = ScreenPadding, vertical = if (com.example.ui.m28.Compact.on) 3.dp else 12.dp),
                horizontalArrangement = Arrangement.spacedBy(if (com.example.ui.m28.Compact.on) 6.dp else 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isLast = index == sections.lastIndex
                if (readingMode == ReadingStyle.PAGE_DARK_FOCUS && curFocus != null && curFocus.count > 0) {
                    // «تمرکز تیره»: «ادامه» = تکهٔ بعد؛ در تکهٔ آخر همان «متوجه شدم» (بی‌تغییر)
                    SecondaryAction("قبلی", modifier = Modifier.weight(1f).testTag("dark_focus_prev"), enabled = index > 0 || !curFocus.atStart) {
                        if (!curFocus.prev()) index--
                    }
                    if (!curFocus.atEnd) {
                        PrimaryAction("ادامه", modifier = Modifier.weight(2f).testTag("dark_focus_continue")) { curFocus.next() }
                    } else {
                        PrimaryAction(if (isLast) "متوجه شدم، تمام" else "متوجه شدم", modifier = Modifier.weight(2f)) { onUnderstood() }
                    }
                } else {
                SecondaryAction("قبلی", modifier = Modifier.weight(1f), enabled = index > 0) { index-- }
                PrimaryAction(
                    if (isLast) "متوجه شدم، تمام" else "متوجه شدم",
                    modifier = Modifier.weight(2f)
                ) { onUnderstood() }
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
private fun readingStyle(): androidx.compose.ui.text.TextStyle {
    val scale = LocalCalmPrefs.current.readingScale
    val controller = LocalAppThemeController.current
    val spacing = rememberReadingModes().lineSpacing
    val base = MaterialTheme.typography.bodyLarge
    // visual-redesign: ظاهرهای تازه متن درس درشت‌تر و سطرهای بازتر دارند (هرگز زیر ۱۴sp)
    val skin = LocalLookSkin.current
    val bodySize = skin?.bodySize ?: 18f
    val bodyLine = skin?.bodyLine ?: 34f
    val size = (bodySize * controller.fontScale * scale).coerceAtLeast(14f)
    return base.copy(
        fontSize = size.sp,
        lineHeight = (bodyLine * controller.fontScale * scale * controller.lineSpacingScale * spacing).coerceAtLeast(size * 1.3f).sp
    )
}

/** «در برنامه، ۴۰٪ متن کتاب این درس را خوانده‌ای» — a partial reading logged in the Konkur planner (PlannerProgressHub.readShare) */
@Composable
internal fun PlannerReadShareLine(percent: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.testTag("planner_read_share"),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
    ) {
        Text(
            "در برنامه، ${faDigits(percent)}٪ متن کتاب این درس را خوانده‌ای",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

private const val BoxChars = "│┌┐└┘├┤┬┴┼═║╔╗╚╝─|"
private val PARAGRAPH_SPLIT_REGEX = Regex("\\n\\s*\\n")

internal sealed interface ReadingBlock {
    data class DiagramOrTable(val rawText: String) : ReadingBlock
    data class LtrFormulaLine(val line: String) : ReadingBlock
    data class RtlTextLine(val line: String) : ReadingBlock
    data class LessonLinks(val ids: List<String>) : ReadingBlock
    /** فرمول نمایشی LaTeX که با موتور مرکزی ریاضی به‌صورت بومی (کسر واقعی، رادیکال، ماتریس…) رسم می‌شود. */
    data class MathDisplay(val source: String) : ReadingBlock
}

/** شناسهٔ درس‌ها داخل متن، مثل (arozero-03-rokn-rhythm) — به‌جای نمایش انگلیسی، به دکمهٔ رفتن به همان درس تبدیل می‌شود. */
internal val LESSON_ID_REF_REGEX = Regex("\\s*[(（]\\s*([a-z0-9]+(?:[-_][a-z0-9]+)+)\\s*[)）]")

/** پیوند درس‌ها برای متن درس: عنوان هر درس و تابع باز کردن آن. */
class LessonLinker(val titles: Map<String, String>, val open: (String) -> Unit)
val LocalLessonLinker = androidx.compose.runtime.staticCompositionLocalOf<LessonLinker?> { null }

/** متن درس: پاراگراف‌ها، گلوله‌ها و گام‌های جدا با فاصله‌گذاری استاندارد؛ فرمول‌های ریاضی و گرامر انگلیسی در کادر چپ‌به‌راست مجزا. */
@Composable
fun ReadingText(raw: String, accent: Color = MaterialTheme.colorScheme.primary, cardBullets: Boolean = false) {
    // looks-10: «کتاب چاپی» / «مرور سریع» کلمه‌های کلیدی را به رنگ سوم خود ظاهر می‌کشند (نه رنگ درس)
    val keyAccent = if (LocalLookSkin.current?.keyTerms == true) MaterialTheme.colorScheme.tertiary else accent
    ReadingTextBody(raw, keyAccent, cardBullets)
}

@Composable
private fun ReadingTextBody(raw: String, accent: Color, cardBullets: Boolean) {
    val textSkin = LocalLookSkin.current
    val controller = LocalAppThemeController.current
    val persianDigitsMode = controller.usePersianDigits
    val linker = LocalLessonLinker.current
    // lesson-perf: بلوک‌بندی متن (Regex، Bidi، ریاضی) با کش سراسری؛ بخش‌های درس در پس‌زمینه از پیش ساخته می‌شوند.
    val blocks = remember(raw, persianDigitsMode, linker?.titles) { readingBlocksCached(raw, persianDigitsMode, linker?.titles) }
    val style = readingStyle()
    // looks-10 «مرور سریع»: متن عادی رنگ فرعی (AA) تا عنوان‌ها، کلمه‌های کلیدی و راه حل جلو بیایند
    val onSurface = if (textSkin?.mutedBody == true) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
    // looks-10 «ستون باریک»: بیشینهٔ طول سطر به حرف (پهنای تقریبی هر حرف فارسی ≈ ۰٫۴۵ اندازهٔ قلم)، ستون در وسط
    val columnMax = textSkin?.columnChars?.takeIf { it > 0 }?.let { (it * style.fontSize.value * 0.45f).dp }
    val paragraphSpacing = controller.textVerticalSpacingDp.coerceAtLeast(10f).dp
    val textAlign = when (controller.textAlignmentPreset) {
        com.example.ui.theme.TextAlignmentPreset.RIGHT -> TextAlign.Right
        com.example.ui.theme.TextAlignmentPreset.CENTER -> TextAlign.Center
        com.example.ui.theme.TextAlignmentPreset.LEFT -> TextAlign.Left
        else -> TextAlign.Start
    }
    val isDark = LocalReaderDark.current ?: controller.resolveIsDarkTheme(androidx.compose.foundation.isSystemInDarkTheme())
    val highlightBg = readingHighlightBg(controller, isDark)
    val arabicFont = com.example.ui.calm.reading.currentArabicFont()
    val decor = readingDecorFor(controller, isDark, arabicFont)
    val markScope = LocalLessonMarks.current
    val markPalette = com.example.ui.calm.reading.rememberMarkPalette(accent)
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current

    val inFocusHost = LocalFocusSection.current != null
    Column(
        modifier = if (columnMax != null) Modifier.fillMaxWidth().wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = columnMax).fillMaxWidth().testTag("skin_narrow_column") else Modifier,
        verticalArrangement = Arrangement.spacedBy(paragraphSpacing)
    ) {
        blocks.forEach { block ->
            // «تمرکز»: هر بلوک (سطر، فرمول، جدول) یک تکه؛ بیرون از خوانندهٔ درس بی‌اثر
            FocusBlockBox(inFocusHost) {
            when (block) {
                is ReadingBlock.DiagramOrTable -> {
                    // جدول خالص (همهٔ سطرها خانه‌بندی‌شده) ← جدول شبکه‌ای تمیز، بدون قاب «نمودار» دورش
                    val table = remember(block.rawText) { pureLessonTable(block.rawText) }
                    if (table != null) com.example.ui.calm.reading.LessonTable(table, accent)
                    else SmartDiagramAndFormulaBlock(rawText = block.rawText, accentColor = accent)
                }
                is ReadingBlock.LtrFormulaLine -> {
                    val styledFormula = remember(block.line, accent, highlightBg, decor, markPalette) {
                        ltrLineStyledCached(block.line, accent, highlightBg, decor, markPalette)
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
                        rtlLineStyledCached(block.line, accent, highlightBg, decor, marked, markPalette, glossary?.terms)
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
                    // v69: «معلم ۲۸» lesson body (NotesScreens.RenderBlock): «#»/«📖 …:» lines are section headers on a tinted
                    // band with the accent bar, «•»/«-»/«۱.» lines are list rows with an accent bullet, «>»/«⚠️»/«💡» lines are
                    // a tip box, plain lines are paragraphs at bodyLarge rhythm (line height ×1.25). The line itself (and the
                    // user's long-press marks keyed on it) is unchanged; only its leading marker is dropped from the display.
                    val m28Kind = if (m28Look() && LocalLookSkin.current == null) m28LineKind(block.line) else M28LineKind.NONE
                    val shown = remember(styled, m28Kind) { if (m28Kind == M28LineKind.NONE) styled else m28StripMarker(styled, m28Kind) }
                    val m28HeadColor = com.example.ui.m28.fixContrast(accent, MaterialTheme.colorScheme.background, 4.5f)
                    val m28Lh = (style.fontSize.value * (30f / 16f) * when (m28Kind) { M28LineKind.LIST -> 1.12f; M28LineKind.PARAGRAPH -> 1.25f; else -> 1.0f }).let { androidx.compose.ui.unit.TextUnit(it, androidx.compose.ui.unit.TextUnitType.Sp) }
                    val m28LineStyle = when (m28Kind) {
                        M28LineKind.HEADING -> MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, textDirection = TextDirection.Rtl, fontFamily = style.fontFamily)
                        M28LineKind.TIP -> MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, textDirection = TextDirection.Rtl, fontFamily = style.fontFamily, fontSize = style.fontSize * 0.94f)
                        else -> style.copy(textDirection = TextDirection.Rtl, lineHeight = if (style.lineHeight.isSp && style.lineHeight.value > m28Lh.value) style.lineHeight else m28Lh)
                    }
                    M28LineFrame(m28Kind, accent, lineBox) {
                    Text(
                        text = shown,
                        modifier = Modifier
                            .fillMaxWidth()
                            .markerTints(shown, { layoutHolder[0] }, markPalette)
                            .importantUnderlines(shown, { layoutHolder[0] }, markPalette.underlineOn)
                            .then(
                                Modifier.pointerInput(block.line, markScope?.lessonId, shown) {
                                    detectTapGestures(
                                        onTap = { pos ->
                                            // لمس روی اصطلاح فنی ← تعریف ساده در برگهٔ پایینی
                                            val layout = layoutHolder[0] ?: return@detectTapGestures
                                            val o = layout.getOffsetForPosition(pos)
                                            val term = shown.getStringAnnotations(GLOSSARY_TAG, o, o).firstOrNull()?.item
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
                        style = if (m28Kind != M28LineKind.NONE) m28LineStyle else if (isHeading) {
                            style.copy(
                                textDirection = TextDirection.Rtl,
                                fontSize = style.fontSize * 0.86f,
                                lineHeight = style.lineHeight * 0.8f,
                                fontWeight = FontWeight.Bold
                            )
                        } else style.copy(textDirection = TextDirection.Rtl),
                        color = if (m28Kind == M28LineKind.HEADING) m28HeadColor else if (m28Kind != M28LineKind.NONE) onSurface else if (isHeading) accent else onSurface,
                        textAlign = textAlign,
                        onTextLayout = { layoutHolder[0] = it }
                    )
                    }
                }
            }
            }
        }
    }
}

/** بلوک ReadingText داخل خوانندهٔ درس = یک تکهٔ تمرکز؛ بیرون از آن بی‌قاب. */
@Composable
private fun FocusBlockBox(inHost: Boolean, content: @Composable () -> Unit) {
    if (inHost) Box(Modifier.fillMaxWidth().focusUnit()) { content() } else content()
}

// ───────────── lesson-perf: کش متن درس (بلوک‌ها و خط‌های سبک‌دهی‌شده) ─────────────

/** کلید با برابری «همان نمونه» (برای نقشه/فهرست‌های بزرگ که مقایسهٔ عمیقشان خودش سنگین است). */
private class IdentityRef(val ref: Any?) {
    override fun equals(other: Any?): Boolean = other is IdentityRef && other.ref === ref
    override fun hashCode(): Int = System.identityHashCode(ref)
}

private class LruCache<K : Any, V : Any>(private val max: Int) {
    private val map = object : LinkedHashMap<K, V>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<K, V>?): Boolean = size > max
    }
    @Synchronized fun get(key: K): V? = map[key]
    @Synchronized fun put(key: K, value: V) { map[key] = value }
    @Synchronized fun clear() { map.clear() }
}

private data class BlocksKey(val raw: String, val persianDigits: Boolean, val titles: IdentityRef)

private data class StyledKey(
    val line: String,
    val accent: Color,
    val highlightBg: Color?,
    val decor: ReadingDecor,
    val marked: Boolean,
    val palette: com.example.ui.calm.reading.MarkPalette?,
    val glossaryTerms: IdentityRef,
    val ltr: Boolean
)

private val blocksCache = LruCache<BlocksKey, List<ReadingBlock>>(384)
private val styledCache = LruCache<StyledKey, AnnotatedString>(2048)

/** حافظهٔ کم (onTrimMemory، گوشی ۲ گیگ / حالت هانوفر): کش‌های متن خواننده دوباره از متن ساخته می‌شوند. */
internal fun trimLessonReaderCaches() {
    blocksCache.clear()
    styledCache.clear()
}

internal fun readingBlocksCached(raw: String, persianDigitsMode: Boolean, titles: Map<String, String>?): List<ReadingBlock> {
    val key = BlocksKey(raw, persianDigitsMode, IdentityRef(titles))
    blocksCache.get(key)?.let { return it }
    return computeReadingBlocks(raw, persianDigitsMode, titles).also { blocksCache.put(key, it) }
}

private fun ltrLineStyledCached(
    line: String, accent: Color, highlightBg: Color?, decor: ReadingDecor, palette: com.example.ui.calm.reading.MarkPalette?
): AnnotatedString {
    val key = StyledKey(line, accent, highlightBg, decor, false, palette, IdentityRef(null), ltr = true)
    styledCache.get(key)?.let { return it }
    return buildEmphasizedAnnotatedString(line, accent, highlightBg, decor, marked = false, palette = palette).also { styledCache.put(key, it) }
}

private fun rtlLineStyledCached(
    line: String, accent: Color, highlightBg: Color?, decor: ReadingDecor, marked: Boolean,
    palette: com.example.ui.calm.reading.MarkPalette?, glossaryTerms: List<String>?
): AnnotatedString {
    val key = StyledKey(line, accent, highlightBg, decor, marked, palette, IdentityRef(glossaryTerms?.takeIf { it.isNotEmpty() }), ltr = false)
    styledCache.get(key)?.let { return it }
    val lookup = glossaryTerms?.let { GlossaryLookup(emptyMap(), it) { } }
    return buildEmphasizedAnnotatedString(line, accent, highlightBg, decor, marked, palette)
        .withGlossaryTerms(lookup, accent, palette)
        .also { styledCache.put(key, it) }
}

/** همان مقدارهای سبکی که [ReadingText] می‌سازد (برای پیش‌ساخت در پس‌زمینه با نتیجهٔ یکسان). */
@Composable
internal fun rememberReadingWarmParams(accent: Color): ReadingWarmParams {
    val controller = LocalAppThemeController.current
    val persianDigitsMode = controller.usePersianDigits
    val titles = LocalLessonLinker.current?.titles
    val isDark = controller.resolveIsDarkTheme(androidx.compose.foundation.isSystemInDarkTheme())
    val highlightBg = readingHighlightBg(controller, isDark)
    val decor = readingDecorFor(controller, isDark, com.example.ui.calm.reading.currentArabicFont())
    val palette = com.example.ui.calm.reading.rememberMarkPalette(accent)
    return remember(persianDigitsMode, titles, accent, highlightBg, decor, palette, controller.showMnemonicsAndMemoryTricks) {
        ReadingWarmParams(persianDigitsMode, titles, accent, highlightBg, decor, palette, controller.showMnemonicsAndMemoryTricks)
    }
}

private fun readingHighlightBg(controller: com.example.ui.theme.AppThemeController, isDark: Boolean): Color? =
    if (controller.isHighlighterEnabled) {
        controller.selectedHighlighterPalette.resolveBackground(isDark, controller.highlightIntensity)
    } else null

private fun readingDecorFor(
    controller: com.example.ui.theme.AppThemeController,
    isDark: Boolean,
    arabicFont: com.example.ui.calm.reading.ArabicFontSpec
): ReadingDecor {
    val underline = controller.isUnderlineKeyPointsEnabled
    return ReadingDecor(
        coloredHarakat = controller.isColoredDiacriticsEnabled,
        palette = controller.selectedDiacriticsPalette,
        isDark = isDark,
        arabicScale = controller.arabicDiacriticsScale,
        underlineColor = if (underline) controller.selectedUnderlinePalette.let { if (isDark) it.darkColor else it.lightColor } else null,
        markBackground = controller.selectedHighlighterPalette.resolveBackground(isDark, controller.highlightIntensity.coerceAtLeast(1)),
        arabicFamily = arabicFont.family,
        verseFamily = arabicFont.verseFamily,
        arabicTextScale = arabicFont.scale,
        marksColorSafe = arabicFont.marksColorSafe
    )
}

/** پیش‌ساخت بلوک‌ها و خط‌های سبک‌دهی‌شدهٔ یک متن درس در پس‌زمینه (همان کلیدهای کش [ReadingText]). */
internal fun prewarmReadingText(raw: String, warm: ReadingWarmParams, glossaryTerms: List<String>?, isMarked: (String) -> Boolean) {
    if (raw.isBlank()) return
    for (block in readingBlocksCached(raw, warm.persianDigits, warm.titles)) {
        when (block) {
            is ReadingBlock.LtrFormulaLine -> ltrLineStyledCached(block.line, warm.accent, warm.highlightBg, warm.decor, warm.palette)
            is ReadingBlock.RtlTextLine -> rtlLineStyledCached(
                block.line, warm.accent, warm.highlightBg, warm.decor, isMarked(block.line), warm.palette, glossaryTerms
            )
            else -> Unit
        }
    }
}

private fun computeReadingBlocks(raw: String, persianDigitsMode: Boolean, titles: Map<String, String>?): List<ReadingBlock> {
    val rawParagraphs = raw.trim().split(PARAGRAPH_SPLIT_REGEX).mapNotNull { part ->
        part.trim().takeIf { it.isNotEmpty() }
    }
    return buildList {
        for (p0 in rawParagraphs) {
            val linkIds = LESSON_ID_REF_REGEX.findAll(p0).map { it.groupValues[1] }
                .filter { titles?.containsKey(it) == true }.distinct().toList()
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
    if (LocalLookSkin.current != null) { SkinKicker(text); return }
    // v7 فوق‌گرافیکی: برچسب بخش به شکل کپسول گرادیانی با نشانهٔ متحرک مخصوص همان نوع بخش
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(c.primary.copy(alpha = if (dark) 0.18f else 0.10f))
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
    val skin = LocalLookSkin.current
    Text(
        formatted,
        style = if (skin != null) MaterialTheme.typography.headlineSmall.copy(fontSize = skin.titleSize.sp, lineHeight = (skin.titleSize * 1.45f).sp) else MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth().focusUnit()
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
    glossary: GlossaryLookup? = null,
    initialPrereqs: List<PrereqItem> = emptyList(),
    initialChain: List<ZeroLesson>? = null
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
        tag = "lesson_hero",
        footer = {
            val bookName = remember(lesson.id) { bookTitleFor(subjectId, lesson.grade) }
            val metaColor = MaterialTheme.colorScheme.onSurfaceVariant
            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = bookName,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("lesson_hero_book")
                )
                Text(
                    text = "· ${faDigits(sectionCount)} بخش · حدود ${faDigits(lesson.estimatedMinutes.coerceAtLeast(5))} دقیقه · ${gradeCaption(lesson.grade)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = metaColor
                )
            }
        }
    )
    Spacer(Modifier.height(12.dp))
    // «خیلی ساده» (افزوده، فقط درس‌های «پایه از صفر»): بالای درس؛ متن کامل درس زیرش دست‌نخورده.
    // «شگرد حفظ فعل مضارع» و «همهٔ صیغه‌ها» (افزوده، تاشو، فقط درس‌های صیغه؛ برای بقیه هیچ)
    com.example.ui.learn.MozareTrickCard(lesson.id)
    com.example.ui.learn.SighaOverviewCard(lesson.id)
    com.example.ui.learn.SimpleLayerCard(lesson)
    val declutterOn = com.example.data.curriculum.LessonDeclutter1406.enabled
    // «راهنمای رنگ‌ها» برداشته شد: متن درس دیگر رنگ‌های معنایی ندارد (فقط خط صاف زیر مطلب خیلی مهم).
    // ── «اول این‌ها رو بلد باش»: بالای درس، پیش از هر توضیحی ──
    // lesson-perf: پیش‌تر روی ترد UI (و با هر تغییر پیشرفت دوباره) PrerequisiteGraphResolver.resolve را صدا می‌زد.
    val prereqs by androidx.compose.runtime.produceState(initialPrereqs, lesson.id, allLessons, progress, prerequisiteLinks) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            runCatching { prerequisitesFor(lesson, allLessons, progress, prerequisiteLinks) }.getOrDefault(value)
        }
    }
    val keyTerms = remember(lesson.id, glossary) {
        val own = lesson.glossary.mapNotNull { g -> glossary?.entries?.get(GlossaryIndex.normalizeTerm(g.term)) }
        dedupeKeyTerms(own + glossary?.terms.orEmpty().mapNotNull { glossary?.entries?.get(it) }).take(10)
    }
    if (prereqs.isNotEmpty() || keyTerms.isNotEmpty()) {
        Spacer(Modifier.height(14.dp))
        PrerequisiteBox(
            ownerLessonId = lesson.id,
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
        LessonPartCard(LessonPart.INTRO, "این درس دربارهٔ چیست؟") { ReadingText(lesson.subtitle, cardBullets = true); NotInBookFor(lesson.subtitle) }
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
    val chain = remember(lesson.id, initialChain) { initialChain ?: runCatching { prerequisiteChain(lesson) }.getOrDefault(emptyList()) }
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
    val hasWhy = lesson.whyStudentsStruggle.isNotBlank() && lesson.whyStudentsStruggle != lesson.subtitle
    if (!declutterOn) {
    if (hasWhy) {
        Spacer(Modifier.height(22.dp))
        CollapsiblePartCard(
            part = LessonPart.TRAP,
            title = "چرا این درس برای خیلی‌ها سخت است؟",
            key = "why_${lesson.id}"
        ) { ReadingText(lesson.whyStudentsStruggle); NotInBookFor(lesson.whyStudentsStruggle) }
    }
    LessonKonkoorQuestionsEntry(lesson.id)
    Spacer(Modifier.height(22.dp))
    Text(
        "هر بخش را که فهمیدی، «متوجه شدم» را بزن.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    } else {
        // writing-declutter: متن خاص درس ← پیدا با عنوان کوتاه؛ متن عمومی/انگیزشی، راهنمای رنگ‌ها و راهنمای خواندن ← یک «بیشتر»
        val genericWhy = hasWhy && com.example.data.curriculum.LessonDeclutter1406.whyIsGeneric(lesson.whyStudentsStruggle)
        if (hasWhy && !genericWhy) {
            Spacer(Modifier.height(14.dp))
            LessonPartCard(LessonPart.TRAP, "نکتهٔ این درس", tag = "lesson_why_specific") {
                ReadingText(lesson.whyStudentsStruggle); NotInBookFor(lesson.whyStudentsStruggle)
            }
        }
        LessonKonkoorQuestionsEntry(lesson.id)
        Spacer(Modifier.height(16.dp))
        CollapsiblePartCard(
            part = LessonPart.NOTE,
            title = "بیشتر",
            key = "intro_more_${lesson.id}",
            tag = "lesson_intro_more"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (genericWhy) {
                    IntroPartLabel("چرا این درس برای خیلی‌ها سخت است؟")
                    Box(Modifier.testTag("lesson_why_generic")) {
                        Column { ReadingText(lesson.whyStudentsStruggle); NotInBookFor(lesson.whyStudentsStruggle) }
                    }
                }
                IntroPartLabel("راهنمای رنگ‌ها و خط زیر")
                Box(Modifier.testTag("lesson_legend_card")) {
                    com.example.ui.calm.reading.HighlightLegend(com.example.ui.calm.reading.rememberMarkPalette(MaterialTheme.colorScheme.primary))
                }
                Text(
                    "هر بخش را که فهمیدی، «متوجه شدم» را بزن.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                CollapsiblePartCard(
                    part = LessonPart.NOTE,
                    title = "راهنمای خواندن درس",
                    key = "reading_guide_${lesson.id}",
                    tag = "lesson_reading_guide"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        com.example.data.curriculum.LessonDeclutter1406.StockDropped.forEach { ReadingText(it, cardBullets = true) }
                    }
                }
            }
        }
    }
}

@Composable
private fun IntroPartLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, textDirection = TextDirection.Rtl),
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.fillMaxWidth()
    )
}

/** شکل‌های SVG/متحرک ثبت‌شده برای این درس در این جایگاه (docs/v7-figures.md). */
@Composable
internal fun LessonFiguresAt(lessonId: String, afterStep: Int) {
    val figs by androidx.compose.runtime.produceState(emptyList<com.example.data.figures.LessonFigure>(), lessonId, afterStep) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            runCatching { com.example.data.figures.LessonFigureRegistry.forStep(lessonId, afterStep) }.getOrDefault(emptyList())
        }
    }
    figs.forEach { f ->
        Spacer(Modifier.height(18.dp))
        com.example.ui.components.LessonFigureCard(f)
    }
}

private val declutterRawStepsCache = object : LinkedHashMap<String, List<String>>(16, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<String>>?): Boolean = size > 12
}

internal fun declutterRawStepsFor(lesson: ZeroLesson): List<String> {
    synchronized(declutterRawStepsCache) { declutterRawStepsCache[lesson.id]?.let { return it } }
    val built = lesson.steps
        .filter { it.title.isNotBlank() || it.simpleExplanation.isNotBlank() }
        .map { splitDetailedPart(it.simpleExplanation).first }
    synchronized(declutterRawStepsCache) { declutterRawStepsCache[lesson.id] = built }
    return built
}

@Composable
private fun StepSection(lesson: ZeroLesson, s: LessonSection.Step, accent: Color, pageStyle: ReadingStyle? = null) {
    val controller = LocalAppThemeController.current
    // توضیح خودمانی همیشه پیداست؛ «آموزش کامل خط‌به‌خط» در کارت تاشو
    val (mainTextRaw, detailText) = remember(s.step.simpleExplanation) { splitDetailedPart(s.step.simpleExplanation) }
    // writing-declutter: متن کتاب اول، بعد «راه حل»، بعد «تمرینی»؛ داربست تکراری پشت یک «بیشتر» (همان کلمه‌ها)
    val declutterOn = com.example.data.curriculum.LessonDeclutter1406.enabled
    val view = remember(lesson.id, s.index, declutterOn) {
        val raws = declutterRawStepsFor(lesson)
        com.example.data.curriculum.LessonDeclutter1406.cachedForLesson(lesson.id, raws).getOrNull(s.index)
            ?: com.example.data.curriculum.LessonDeclutter1406.step(mainTextRaw)
    }
    val mainText = view.core
    val shownTitle = remember(s.step.title, declutterOn) { com.example.data.curriculum.LessonDeclutter1406.stepTitle(s.step.title) }
    if (pageStyle != null && pageStyle.isPageStyle) {
        // سبک‌های صفحهٔ تازه: فقط چیدمان متن اصلی گام عوض می‌شود؛ «خیلی ساده»، شکل‌ها، رمز حفظ و آموزش کامل همان‌اند.
        val parsed = remember(shownTitle, mainText) { com.example.ui.calm.pagestyles.StepModelCache.get(shownTitle, mainText) }
        com.example.ui.calm.pagestyles.PageStepBody(
            style = pageStyle,
            step = parsed,
            stepIndex = s.index,
            stepTotal = s.total,
            lessonTraps = lesson.examTraps,
            afterHeading = { if (!declutterOn) com.example.ui.learn.SimpleStepNote(lesson, s.index) }
        )
        if (declutterOn) com.example.ui.learn.SimpleStepNote(lesson, s.index)
    } else if (LocalLookSkin.current != null) {
        // visual-redesign: سرتیتر گام هر ظاهر + متن کتاب روی «صفحهٔ تمیز» (همان متن، همان ترتیب)
        SkinStepHeader(s.index, s.total, shownTitle)
        if (shownTitle.isNotBlank()) NotInBookFor(s.step.title)
        if (declutterOn) {
            SkinPage { ReadingText(mainText, accent, cardBullets = true) }
            Spacer(Modifier.height(16.dp))
            com.example.ui.learn.SimpleStepNote(lesson, s.index)
        } else {
            com.example.ui.learn.SimpleStepNote(lesson, s.index)
            SkinPage { ReadingText(mainText, accent, cardBullets = true) }
        }
    } else {
    SectionKicker("گام ${faDigits(s.index + 1)} از ${faDigits(s.total)}", com.example.ui.calm.art.GlyphKind.STEP)
    if (shownTitle.isNotBlank()) { SectionHeading(shownTitle); NotInBookFor(s.step.title) }
    if (declutterOn) {
        ReadingText(mainText, accent, cardBullets = true)
        // «خیلی ساده» همین گام (افزوده) بعد از متن خود گام
        com.example.ui.learn.SimpleStepNote(lesson, s.index)
    } else {
        // «خیلی ساده» همین گام (افزوده؛ متن گام زیرش دست‌نخورده)
        com.example.ui.learn.SimpleStepNote(lesson, s.index)
        ReadingText(mainText, accent, cardBullets = true)
    }
    }
    // «در کتاب نیست» (aistudio-fix) for both the page styles (styles branch) and the classic step layout
    if (pageStyle != null && pageStyle.isPageStyle) NotInBookFor(s.step.title)
    NotInBookFor(s.step.simpleExplanation)
    if (s.step.visualDiagramText.isNotBlank()) {
        Spacer(Modifier.height(20.dp))
        LessonDiagramCard(s.step.visualDiagramText)
        NotInBookFor(s.step.visualDiagramText)
    }
    LessonFiguresAt(lesson.id, s.index + 1)
    // «مدل‌های شکل آموزشی» ریاضی (figure-models): شکل‌های قابل‌تعویض با عددهای همین گام
    com.example.ui.learn.MathModelsAt(lesson.id, s.index + 1)
    val stepSkin = LocalLookSkin.current
    if (view.example.isNotBlank()) {
        Spacer(Modifier.height(18.dp))
        if (stepSkin != null) {
            // visual-redesign: «راه حل» = کارت رنگی با آیکون برداری (همان متن)
            val exCol = skinBlockColor(SkinBlock.BOOK_EXAMPLE)
            SkinBlockCard(SkinBlock.BOOK_EXAMPLE, com.example.data.curriculum.LessonDeclutter1406.ExampleHead, tag = "skin_example") {
                ReadingText(view.example, exCol, cardBullets = true)
            }
        } else {
        StepPartLabel(com.example.data.curriculum.LessonDeclutter1406.ExampleHead, lessonPartAccent(LessonPart.EXAMPLE))
        ReadingText(view.example, lessonPartAccent(LessonPart.EXAMPLE), cardBullets = true)
        }
    }
    if (view.practice.isNotBlank()) {
        Spacer(Modifier.height(18.dp))
        if (stepSkin != null) {
            // visual-redesign: «تمرینی» = کارت جدا؛ صورت تمرین پیدا، «پاسخ…» پشت «دیدن پاسخ» (همان کلمه‌ها)
            val prCol = skinBlockColor(SkinBlock.PRACTICE)
            SkinPracticeBlock(view.practice, com.example.data.curriculum.LessonDeclutter1406.PracticeHead, key = "practice_${lesson.id}_${s.index}") { part ->
                ReadingText(part, prCol, cardBullets = true)
            }
        } else {
        StepPartLabel(com.example.data.curriculum.LessonDeclutter1406.PracticeHead, lessonPartAccent(LessonPart.SOLUTION))
        ReadingText(view.practice, lessonPartAccent(LessonPart.SOLUTION), cardBullets = true)
        }
    }
    val memoryTrick = remember(s.step.memoryTrick) { com.example.data.curriculum.MnemonicPurge1406.display(s.step.memoryTrick) }
    val showTrick = controller.showMnemonicsAndMemoryTricks && memoryTrick.isNotBlank()
    if (!declutterOn) {
        if (showTrick) {
            Spacer(Modifier.height(18.dp))
            LessonPartCard(LessonPart.MEMORY, "برای اینکه یادت بماند", tag = "lesson_memory_card") {
                ReadingText(memoryTrick, lessonPartAccent(LessonPart.MEMORY))
                NotInBookFor(memoryTrick)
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
    } else if (view.more.isNotEmpty() || showTrick || detailText.isNotBlank()) {
        // یک «بیشتر» برای همهٔ داربست این گام: یک لمس، همه همان‌جا
        Spacer(Modifier.height(16.dp))
        CollapsiblePartCard(
            part = LessonPart.NOTE,
            title = "بیشتر",
            key = "more_${lesson.id}_${s.index}",
            tag = "lesson_step_more"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                view.more.forEach { part ->
                    if (part.heading.isNotBlank()) StepPartLabel(part.heading, accent)
                    ReadingText(part.body, accent, cardBullets = true)
                }
                if (showTrick) {
                    StepPartLabel("برای اینکه یادت بماند", lessonPartAccent(LessonPart.MEMORY))
                    Box(Modifier.testTag("lesson_memory_card")) {
                        Column { ReadingText(memoryTrick, lessonPartAccent(LessonPart.MEMORY)); NotInBookFor(memoryTrick) }
                    }
                }
                if (detailText.isNotBlank()) {
                    StepPartLabel("آموزش کامل و خط‌به‌خط این گام", accent)
                    Box(Modifier.testTag("lesson_step_detail")) { ReadingText(detailText, accent, cardBullets = true) }
                }
            }
        }
    }
    if (s.withDiagram) LessonVisualLabEntry(lesson, accent)
}

/** برچسب کوچک بخش داخل گام («راه حل»، «تمرینی»، سرتیترهای داخل «بیشتر»)؛ ۱۵sp. */
@Composable
private fun StepPartLabel(text: String, accent: Color) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, textDirection = TextDirection.Rtl),
        fontWeight = FontWeight.Bold,
        color = accent,
        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
    )
}

/**
 * تنها ورودی «نقشهٔ ذهنی، کدینگ و نمودار متحرک» در خواننده (فقط در گام اول):
 * قاب تاشوی تمیز به رنگ همان درس؛ محتوای سنگین فقط بعد از لمس ساخته می‌شود.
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

@Composable
private fun ExampleSection(s: LessonSection.Example, accent: Color) {
    var show by remember(s.index, s.example.question) { mutableStateOf(false) }
    val reduceMotion = com.example.ui.calm.art.reduceMotion()
    val exAccent = lessonPartAccent(LessonPart.EXAMPLE)
    SectionKicker("مثال ${faDigits(s.index + 1)}", com.example.ui.calm.art.GlyphKind.EXAMPLE)
    LessonPartCard(LessonPart.EXAMPLE, "صورت مسئله", tag = "lesson_example_question") {
        ReadingText(s.example.question, exAccent)
        NotInBookFor(s.example.question)
    }
    Spacer(Modifier.height(16.dp))
    if (!show) {
        SecondaryAction("دیدن راه‌حل قدم‌به‌قدم", modifier = Modifier.fillMaxWidth()) { show = true }
    }
    AnimatedVisibility(
        visible = show,
        enter = if (reduceMotion) fadeIn(tween(0)) else com.example.ui.m28.Motion.expandEnter()
    ) {
        Column {
            LessonPartCard(LessonPart.SOLUTION, "راه‌حل قدم‌به‌قدم", tag = "lesson_example_solution") {
                SolutionTimeline(s.example.stepByStepSolution, lessonPartAccent(LessonPart.SOLUTION))
                NotInBookFor(s.example.stepByStepSolution)
            }
            if (s.example.commonTrapAlert.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                CollapsiblePartCard(
                    part = LessonPart.TRAP,
                    title = "حواست باشد: دام این مثال",
                    key = "extrap_${s.index}_${s.example.question.hashCode()}"
                ) {
                    ReadingText(s.example.commonTrapAlert, lessonPartAccent(LessonPart.TRAP))
                    NotInBookFor(s.example.commonTrapAlert)
                }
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
                        NotInBookFor(f)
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
                            NotInBookFor(p)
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
                    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) { ReadingText(hook, m); NotInBookFor(hook) }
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
                        Column(Modifier.weight(1f)) { ReadingText(p, t); NotInBookFor(p) }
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
                        NotInBookFor(item.meaning)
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
internal fun CheckSection(lesson: ZeroLesson, chosen: Int, onChoose: (Int) -> Unit) {
    val q = lesson.miniCheck
    SectionKicker("یک سؤال کوتاه", com.example.ui.calm.art.GlyphKind.CHECK)
    LessonPartCard(LessonPart.CHECK, "خودت را بسنج", tag = "lesson_check_question") {
        // v78.2: چیدمان دفترچهٔ کنکور برای سؤال کوتاه درس هم
        com.example.ui.quiz.BookletQuestionText(q.question, MaterialTheme.typography.bodyLarge, MaterialTheme.colorScheme.onSurface) { s, _ -> ReadingText(s) }
        NotInBookFor(q.question)
    }
    Spacer(Modifier.height(18.dp))
    com.example.ui.quiz.BookletOptions(q.options, gap = 8.dp, rowGap = 10.dp, overhead = 84.dp, compactOverhead = 56.dp) { i, cell, compact ->
            val opt = q.options[i]
            Box(cell.focusUnit()) {
            OptionCard(
                text = opt,
                compact = compact,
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
        enter = if (reduceMotionCheck) fadeIn(tween(0)) else com.example.ui.m28.Motion.expandEnter()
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
                LessonPartCard(LessonPart.NOTE, "توضیح") { ReadingText(q.explanation); NotInBookFor(q.explanation) }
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
    modifier: Modifier = Modifier.fillMaxWidth(),
    compact: Boolean = false,
    onClick: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    val border = when (state) {
        OptionState.CORRECT -> BorderStroke(2.dp, CalmSuccess)
        OptionState.WRONG -> BorderStroke(2.dp, c.error)
        else -> BorderStroke(1.dp, if (m28Look()) c.outline.copy(alpha = 0.45f) else c.outlineVariant)
    }
    val containerColor = when (state) {
        OptionState.CORRECT -> CalmSuccess.copy(alpha = 0.11f)
        OptionState.WRONG -> c.error.copy(alpha = 0.10f)
        else -> if (m28Look()) c.surfaceContainerLow else c.surface
    }
    val arabicFont = com.example.ui.calm.reading.currentArabicFont()
    val formatted = remember(text, arabicFont) {
        com.example.ui.calm.reading.arabicStyled(runCatching { BidiFormatter.formatMixedPersianText(text) }.getOrDefault(text), arabicFont)
    }
    // گزینهٔ فقط‌عددی (۵، ۱۱) راست‌به‌چپ؛ همهٔ گزینه‌ها (حتی انگلیسی/فرمول) راست‌چین تا زیر هم یک‌خط باشند
    val isLtrOption = remember(text) { com.example.ui.components.MathDisplay.isLtrParagraph(text) }
    Surface(
        onClick = onClick,
        enabled = state == OptionState.IDLE,
        // v69: «معلم ۲۸» OptionRow — 14dp corners, surfaceContainerLow, outline 45%, number on a tinted disc
        shape = if (m28Look()) RoundedCornerShape(14.dp) else MaterialTheme.shapes.medium,
        color = containerColor,
        border = border,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compact) 6.dp else 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 12.dp)
        ) {
            if (optionNumber != null || state == OptionState.CORRECT || state == OptionState.WRONG) {
                Surface(
                    shape = CircleShape,
                    color = when (state) {
                        OptionState.CORRECT -> CalmSuccess
                        OptionState.WRONG -> c.error
                        else -> if (m28Look()) c.primary.copy(alpha = 0.14f) else c.surfaceVariant
                    },
                    modifier = Modifier.size(if (compact) 24.dp else 30.dp)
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
                                color = if (m28Look()) c.primary else c.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            val optionVerse = remember(text) { com.example.ui.quiz.QuestionLayout.verseOf(text) }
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
            } else if (optionVerse != null) {
                // v78.2: گزینهٔ بیت → دو مصراع (کنار هم یا پلکانی)
                com.example.ui.quiz.VerseLines(optionVerse, MaterialTheme.typography.bodyLarge, if (state == OptionState.DIM) c.onSurfaceVariant else c.onSurface, Modifier.weight(1f), compact = true)
            } else
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    formatted,
                    modifier = if (isLtrOption) Modifier else Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textDirection = if (isLtrOption) TextDirection.Ltr else TextDirection.Rtl
                    ),
                    textAlign = if (isLtrOption) TextAlign.Left else TextAlign.Right,
                    color = if (state == OptionState.DIM) c.onSurfaceVariant else c.onSurface
                )
            }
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
    val m28 = m28Look()
    Surface(
        shape = if (m28) RoundedCornerShape(18.dp) else RoundedCornerShape(com.example.ui.calm.ds.Radius.m),
        color = bg,
        // m28: «معلم ۲۸» callout edge — a thin border in the box's own colour
        border = if (m28) androidx.compose.foundation.BorderStroke(1.dp, fg.copy(alpha = 0.30f)) else null,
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
    Spacer(Modifier.height(24.dp))
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(68.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        }
    }
    Spacer(Modifier.height(16.dp))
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


/* ───────────── سبک‌های افزودهٔ «سبک خواندن» (فقط نمایش؛ متن همان متن درس) ───────────── */

/** تکه‌های «تمرکز»: هر خط/گلوله یک تکه؛ خط بلند سر پایان جمله‌ها بریده می‌شود؛ خط‌های شکل جعبه‌ای با هم یک تکه‌اند. */
internal fun focusChunks(raw: String): List<String> {
    val out = ArrayList<String>()
    val box = StringBuilder()
    fun flushBox() { if (box.isNotEmpty()) { out += box.toString().trimEnd(); box.clear() } }
    for (line in raw.lines()) {
        val t = line.trim()
        if (t.isEmpty()) { flushBox(); continue }
        if (t.any { it in BoxChars }) { box.append(line).append('\n'); continue }
        flushBox()
        if (t.length <= 170) { out += t; continue }
        var start = 0
        for (i in t.indices) {
            val c = t[i]
            if ((c == '.' || c == '؟' || c == '!' || c == '؛') && (i + 1 == t.length || t[i + 1] == ' ') && i - start >= 50) {
                out += t.substring(start, i + 1).trim(); start = i + 1
            }
        }
        if (start < t.length) t.substring(start).trim().takeIf { it.isNotEmpty() }?.let { out += it }
    }
    flushBox()
    return out
}

/** «تمرکز»: عنوان گام، سپس هر بار یک تکه با حروف درشت؛ لمس کارت یا «تکهٔ بعدی» تکهٔ بعد را نشان می‌دهد. */
@Composable
private fun FocusStepSection(lesson: ZeroLesson, s: LessonSection.Step, accent: Color, pos: Int, onPos: (Int) -> Unit) {
    var full by rememberSaveable(lesson.id, s.index) { mutableStateOf(false) }
    if (full) {
        StepSection(lesson, s, accent)
        Spacer(Modifier.height(12.dp))
        SecondaryAction("برگشت به حالت تمرکز", modifier = Modifier.fillMaxWidth().testTag("focus_back")) { full = false }
        return
    }
    val chunks = remember(s.step.simpleExplanation) { focusChunks(splitDetailedPart(s.step.simpleExplanation).first) }
    SectionKicker("گام ${faDigits(s.index + 1)} از ${faDigits(s.total)}", com.example.ui.calm.art.GlyphKind.STEP)
    if (s.step.title.isNotBlank()) { SectionHeading(s.step.title); NotInBookFor(s.step.title) }
    NotInBookFor(s.step.simpleExplanation)
    if (chunks.isEmpty()) { StepSection(lesson, s, accent); return }
    val p = pos.coerceIn(0, chunks.lastIndex)
    val chunk = chunks[p]
    val c = MaterialTheme.colorScheme
    Surface(
        onClick = { if (p < chunks.lastIndex) onPos(p + 1) },
        shape = RoundedCornerShape(20.dp),
        color = accent.copy(alpha = 0.07f),
        border = androidx.compose.foundation.BorderStroke(2.dp, accent.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp).testTag("reading_focus_card")
    ) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 20.dp)) {
            ReadingPill("تکهٔ ${faDigits(p + 1)} از ${faDigits(chunks.size)}", accent)
            Spacer(Modifier.height(14.dp))
            if (chunk.any { it in BoxChars }) {
                ReadingText(chunk, accent)
            } else {
                val shown = remember(chunk) { runCatching { BidiFormatter.formatMixedPersianText(chunk.removePrefix("• ").removePrefix("•")) }.getOrDefault(chunk) }
                Text(
                    shown,
                    style = MaterialTheme.typography.headlineSmall.copy(lineHeight = 40.sp),
                    fontWeight = FontWeight.Medium,
                    color = c.onSurface
                )
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        SecondaryAction("تکهٔ قبلی", modifier = Modifier.weight(1f).testTag("focus_prev"), enabled = p > 0) { onPos(p - 1) }
        PrimaryAction("تکهٔ بعدی", modifier = Modifier.weight(1f).testTag("focus_next"), enabled = p < chunks.lastIndex) { onPos(p + 1) }
    }
    Spacer(Modifier.height(8.dp))
    androidx.compose.material3.TextButton(onClick = { full = true }, modifier = Modifier.heightIn(min = 48.dp).testTag("focus_full")) {
        Text("نمایش کامل این گام (شکل‌ها و نکته‌ها)", style = MaterialTheme.typography.titleSmall.atLeast14(), color = accent)
    }
}

/** «پرسش و پاسخ»: عنوان همین گام مثل پرسش؛ توضیح کامل گام تا لمس پنهان است (متنی ساخته نمی‌شود). */
@Composable
private fun QaStepSection(lesson: ZeroLesson, s: LessonSection.Step, accent: Color, open: Boolean, onOpen: (Boolean) -> Unit) {
    val c = MaterialTheme.colorScheme
    val heading = s.step.title.ifBlank { "گام ${faDigits(s.index + 1)}" }
    val shownHeading = remember(heading) { runCatching { BidiFormatter.formatMixedPersianText(heading) }.getOrDefault(heading) }
    SectionKicker("پرسش ${faDigits(s.index + 1)} از ${faDigits(s.total)}", com.example.ui.calm.art.GlyphKind.STEP)
    Surface(
        onClick = { onOpen(!open) },
        shape = RoundedCornerShape(20.dp),
        color = if (open) c.surface else accent.copy(alpha = 0.08f),
        border = androidx.compose.foundation.BorderStroke(2.dp, accent.copy(alpha = if (open) 0.35f else 0.6f)),
        modifier = Modifier.fillMaxWidth().testTag("reading_qa_card")
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(androidx.compose.material.icons.Icons.Outlined.QuestionAnswer, contentDescription = null, tint = accent, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(shownHeading, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = c.onSurface)
                Text(
                    if (open) "برای بستن توضیح لمس کن" else "اول در ذهنت جواب بده؛ بعد برای دیدن توضیح لمس کن",
                    style = MaterialTheme.typography.bodyMedium.atLeast14(),
                    color = c.onSurfaceVariant
                )
            }
            Icon(
                if (open) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = null, tint = accent, modifier = Modifier.size(28.dp)
            )
        }
    }
    if (open) {
        Spacer(Modifier.height(16.dp))
        Column(Modifier.testTag("reading_qa_answer")) { StepSection(lesson, s, accent) }
    }
}

/** «فقط نکته‌ها»: «خیلی ساده» همین گام و رمز حفظ؛ متن کامل گام با یک لمس. */
@Composable
private fun KeyPointsStepSection(lesson: ZeroLesson, s: LessonSection.Step, accent: Color) {
    var full by rememberSaveable(lesson.id, s.index) { mutableStateOf(false) }
    if (full) {
        StepSection(lesson, s, accent)
        Spacer(Modifier.height(12.dp))
        SecondaryAction("فقط نکته‌ها", modifier = Modifier.fillMaxWidth()) { full = false }
        return
    }
    val controller = LocalAppThemeController.current
    SectionKicker("گام ${faDigits(s.index + 1)} از ${faDigits(s.total)} · نکته‌ها", com.example.ui.calm.art.GlyphKind.STEP)
    if (s.step.title.isNotBlank()) { SectionHeading(s.step.title); NotInBookFor(s.step.title) }
    Column(Modifier.testTag("reading_keypoints")) {
        val hasSimple = remember(lesson.id, s.index) { com.example.data.curriculum.SimpleLayer1406.forLesson(lesson.id)?.ideasForStep(s.index)?.isNotEmpty() == true }
        com.example.ui.learn.SimpleStepNote(lesson, s.index)
        val memoryTrick = remember(s.step.memoryTrick) { com.example.data.curriculum.MnemonicPurge1406.display(s.step.memoryTrick) }
        val showTrick = controller.showMnemonicsAndMemoryTricks && memoryTrick.isNotBlank()
        if (showTrick) {
            Spacer(Modifier.height(12.dp))
            LessonPartCard(LessonPart.MEMORY, "برای اینکه یادت بماند", tag = "lesson_memory_card") {
                ReadingText(memoryTrick, lessonPartAccent(LessonPart.MEMORY))
                NotInBookFor(memoryTrick)
            }
        }
        if (!hasSimple && !showTrick) {
            Text(
                "این گام نکتهٔ کوتاه جدا ندارد؛ متن کامل را باز کن.",
                style = MaterialTheme.typography.bodyLarge.atLeast14(),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    Spacer(Modifier.height(14.dp))
    SecondaryAction("باز کردن متن کامل این گام", modifier = Modifier.fillMaxWidth().testTag("keypoints_open_full")) { full = true }
}

/** «فقط نکته‌ها» برای مثال‌ها: مثال بسته است و با یک لمس همان بخش مثال باز می‌شود. */
@Composable
private fun KeyPointsExampleSection(s: LessonSection.Example, accent: Color) {
    var open by rememberSaveable(s.index, s.example.question) { mutableStateOf(false) }
    if (open) { ExampleSection(s, accent); return }
    SectionKicker("مثال ${faDigits(s.index + 1)}", com.example.ui.calm.art.GlyphKind.EXAMPLE)
    SecondaryAction("باز کردن این مثال", modifier = Modifier.fillMaxWidth()) { open = true }
}


/* ───────────── v69: «معلم ۲۸» lesson line kinds (NotesScreens.parseBlocks / RenderBlock) ───────────── */

internal enum class M28LineKind { NONE, PARAGRAPH, HEADING, LIST, TIP }

private val M28_NUMBERED = Regex("^[0-9۰-۹]+[.)]\\s.*")

/** Moalem28's block rules on one MyAppCfu lesson line. */
internal fun m28LineKind(line: String): M28LineKind {
    val t = line.trim()
    if (t.isEmpty()) return M28LineKind.PARAGRAPH
    return when {
        t.startsWith("#") -> M28LineKind.HEADING
        isInlineHeadingLine(t) -> M28LineKind.HEADING
        t.startsWith("•") || t.startsWith("- ") || t.startsWith("* ") -> M28LineKind.LIST
        M28_NUMBERED.matches(t) -> M28LineKind.LIST
        t.startsWith(">") || t.startsWith("⚠") || t.startsWith("💡") -> M28LineKind.TIP
        else -> M28LineKind.PARAGRAPH
    }
}

/** Drops the leading «#»/«•»/«-»/«*»/«>» marker (numbers stay, like Moalem28), keeping every span. */
internal fun m28StripMarker(s: AnnotatedString, kind: M28LineKind): AnnotatedString {
    val txt = s.text
    var i = 0
    while (i < txt.length && txt[i].isWhitespace()) i++
    val start = i
    when (kind) {
        M28LineKind.HEADING -> while (i < txt.length && txt[i] == '#') i++
        M28LineKind.LIST -> if (i < txt.length && (txt[i] == '•' || txt[i] == '-' || txt[i] == '*')) i++
        M28LineKind.TIP -> if (i < txt.length && txt[i] == '>') i++
        else -> Unit
    }
    if (i == start) return if (start == 0) s else s.subSequence(start, txt.length)
    while (i < txt.length && txt[i].isWhitespace()) i++
    return if (i >= txt.length) s else s.subSequence(i, txt.length)
}

/** The frame Moalem28 draws around one block: header band, bullet row or tip box; a paragraph is the bare line. */
@Composable
internal fun M28LineFrame(kind: M28LineKind, accent: Color, fallback: Modifier, content: @Composable () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val compact = com.example.ui.m28.Compact.on
    when (kind) {
        M28LineKind.HEADING -> Row(
            Modifier.padding(top = if (compact) 4.dp else 10.dp).fillMaxWidth().clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = if (cs.background.luminance() < 0.5f) 0.12f else 0.07f)).padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(width = 5.dp, height = 22.dp).clip(CircleShape).background(
                    com.example.ui.m28.compactBrush(
                        androidx.compose.ui.graphics.Brush.verticalGradient(listOf(accent, com.example.ui.m28.lerpColor(accent, cs.secondary, 0.5f))), accent,
                    ),
                ),
            )
            Spacer(Modifier.width(8.dp))
            Box(Modifier.weight(1f)) { content() }
        }
        M28LineKind.LIST -> Row(Modifier.fillMaxWidth()) {
            Text(if (compact) "• " else "•  ", color = accent, fontWeight = FontWeight.Black, style = MaterialTheme.typography.bodyLarge)
            Box(Modifier.weight(1f)) { content() }
        }
        M28LineKind.TIP -> {
            val shape = RoundedCornerShape(14.dp)
            Column(
                Modifier.fillMaxWidth().clip(shape).background(cs.primary.copy(alpha = 0.07f))
                    .border(if (compact) 2.dp else 1.5.dp, cs.primary.copy(alpha = 0.5f), shape).padding(if (compact) 7.dp else 12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(androidx.compose.material.icons.Icons.Rounded.Lightbulb, null, tint = cs.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("نکته", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, color = cs.primary)
                }
                Box(Modifier.padding(top = 6.dp)) { content() }
            }
        }
        else -> Box(fallback) { content() }
    }
}


/** v70 timing test hook: block-splits [raw] without the cache and returns the number of blocks. */
internal fun readingBlockCountUncachedForTest(raw: String): Int = computeReadingBlocks(raw, true, null).size
