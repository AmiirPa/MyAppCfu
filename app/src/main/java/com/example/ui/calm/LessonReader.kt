package com.example.ui.calm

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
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
import androidx.compose.material3.Text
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
    val points = (lesson.keyPoints + lesson.goldenFormulas).map { it.trim() }.filter { it.isNotBlank() }.distinct()
    val memoryHooks = lesson.steps.map { it.memoryTrick.trim() }.filter { it.isNotBlank() }.distinct()
    val traps = (lesson.examTraps + lesson.workedExamples.map { it.commonTrapAlert })
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinct()
    val glossary = lesson.glossary.filter { it.term.isNotBlank() && it.meaning.isNotBlank() }
    if (points.isNotEmpty() || memoryHooks.isNotEmpty() || traps.isNotEmpty() || glossary.isNotEmpty()) {
        add(LessonSection.Summary(points, memoryHooks, traps, glossary))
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

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun LessonReaderScreen(lessonId: String, viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val lessonById = remember(uiState.allLessons) {
        if (uiState.allLessons === FlashcardAndQuizBank.allLessons) FlashcardAndQuizBank.lessonsById
        else uiState.allLessons.associateBy { it.id }
    }
    val raw = remember(lessonId, lessonById) {
        lessonById[com.example.data.LessonIdAliases.resolve(lessonId)] ?: com.example.data.catalog.OptionalLibrary1406.byId[lessonId]
    }
    val isOptional = remember(raw?.id) { raw != null && com.example.data.catalog.OptionalLibrary1406.isOptional(raw.id) }
    if (raw == null) {
        Column(Modifier.fillMaxSize()) {
            BackHeader("درس", onBack = { nav.pop() })
            QuietNote("این درس پیدا نشد.")
        }
        return
    }
    val lesson = remember(raw.id) { runCatching { FlashcardAndQuizBank.getEnrichedLesson(raw) }.getOrDefault(raw) }
    val sections = remember(lesson.id) { buildSections(lesson) }
    val subject = remember(lesson.id) { SubjectCatalog.getSubjectById(lesson.normalizedSubjectId()) }
    val progress = uiState.lessonProgressMap[lesson.id]
    val accent = MaterialTheme.colorScheme.primary

    var index by rememberSaveable(lesson.id) { mutableIntStateOf(0) }
    var finished by rememberSaveable(lesson.id) { mutableStateOf(false) }
    var chosenOption by rememberSaveable(lesson.id) { mutableIntStateOf(-1) }

    val prefs = LocalCalmPrefs.current
    val prerequisiteLinks = remember(lesson.id, uiState.allLessons) {
        runCatching { lesson.getPrerequisiteLinks(uiState.allLessons) }.getOrDefault(emptyList())
    }
    val path = remember(prefs.startStage, uiState.allLessons, uiState.lessonProgressMap) {
        buildPathState(prefs.startStage, uiState.allLessons, lessonById, uiState.lessonProgressMap)
    }
    val inPath = remember(path.steps, lesson.id) { path.steps.any { s -> s.lessons.any { it.id == lesson.id } } }
    val siblings = remember(lesson.id, uiState.allLessons) {
        if (isOptional) com.example.data.catalog.OptionalLibrary1406.siblingsOf(raw.id) else orderedSiblings(raw, uiState.allLessons)
    }
    val siblingNext = remember(siblings, lesson.id) {
        val i = siblings.indexOfFirst { it.id == lesson.id }
        if (i >= 0) siblings.getOrNull(i + 1) else null
    }
    val nextLesson = if (inPath) path.nextLesson?.takeIf { it.id != lesson.id } ?: siblingNext else siblingNext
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
            // قسمت‌های حفظی همین درس (پیش از مطالعه)
            IconButton(
                onClick = { nav.push(Route.LessonMemorize(lesson.id)) },
                modifier = Modifier.testTag("lesson_memorize_btn")
            ) {
                Icon(
                    androidx.compose.material.icons.Icons.Outlined.Lightbulb,
                    contentDescription = "قسمت‌های حفظی این درس",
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
        ThinProgress(
            fraction = if (finished) 1f else (index + 1f) / sections.size,
            modifier = Modifier.padding(horizontal = ScreenPadding),
            height = 4.dp
        )
        if (isOptional) {
            OptionalBadge(Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp))
        }

        // ── «مشکل دارم / پیش‌نیازها» و بازگشت به درسی که از آن آمده‌ای ──
        var showStuck by remember(lesson.id) { mutableStateOf(false) }
        val previousLessonId = nav.stack.getOrNull(nav.stack.lastIndex - 1)?.let { it as? Route.Lesson }?.lessonId
        val previousTitle = remember(previousLessonId) { previousLessonId?.let { lessonById[it]?.title } }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ScreenPadding - 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (previousTitle != null) {
                TextButton(onClick = { nav.pop() }, modifier = Modifier.weight(1f).testTag("back_to_previous_lesson")) {
                    Text(
                        "بازگشت به «$previousTitle»",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
            }
            StuckButton { showStuck = true }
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

        // ── پیمایش بخش‌ها: عنوان بخش فعلی + فهرست کامل بخش‌ها در برگهٔ پایینی ──
        if (!finished && sections.size > 1) {
            var showOutline by remember { mutableStateOf(false) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = ScreenPadding, end = 8.dp, top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "بخش ${faDigits(index + 1)} از ${faDigits(sections.size)}، ${sectionShortLabel(sections[index])}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { showOutline = true }) {
                    Text("فهرست بخش‌ها", style = MaterialTheme.typography.labelLarge)
                }
            }
            if (showOutline) {
                androidx.compose.material3.ModalBottomSheet(onDismissRequest = { showOutline = false }) {
                    Text(
                        "بخش‌های این درس",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                    )
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = 24.dp)
                    ) {
                        sections.forEachIndexed { secIdx, sec ->
                            val isSelected = secIdx == index
                            val isPassed = secIdx < index
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { index = secIdx; showOutline = false }
                                    .padding(horizontal = 24.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    Modifier
                                        .size(28.dp)
                                        .background(
                                            when {
                                                isSelected -> MaterialTheme.colorScheme.primary
                                                isPassed -> MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                                else -> MaterialTheme.colorScheme.surfaceVariant
                                            },
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isPassed) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                    } else {
                                        Text(
                                            faDigits(secIdx + 1),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(Modifier.width(14.dp))
                                Text(
                                    sectionShortLabel(sec),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // ── متن بخش ──
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            val reduceMotion = LocalAppThemeController.current.reduceMotionEnabled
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
}

/** شناسهٔ درس‌ها داخل متن، مثل (arozero-03-rokn-rhythm) — به‌جای نمایش انگلیسی، به دکمهٔ رفتن به همان درس تبدیل می‌شود. */
private val LESSON_ID_REF_REGEX = Regex("\\s*[(（]\\s*([a-z0-9]+(?:[-_][a-z0-9]+)+)\\s*[)）]")

/** پیوند درس‌ها برای متن درس: عنوان هر درس و تابع باز کردن آن. */
class LessonLinker(val titles: Map<String, String>, val open: (String) -> Unit)
val LocalLessonLinker = androidx.compose.runtime.staticCompositionLocalOf<LessonLinker?> { null }

/** متن درس: پاراگراف‌ها، گلوله‌ها و گام‌های جدا با فاصله‌گذاری استاندارد؛ فرمول‌های ریاضی و گرامر انگلیسی در کادر چپ‌به‌راست مجزا. */
@Composable
fun ReadingText(raw: String, accent: Color = MaterialTheme.colorScheme.primary) {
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
                val p = if (linkIds.isEmpty()) p0 else LESSON_ID_REF_REGEX.replace(p0) { m -> if (m.groupValues[1] in linkIds) "" else m.value }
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
    val decor = ReadingDecor(
        coloredHarakat = controller.isColoredDiacriticsEnabled,
        palette = controller.selectedDiacriticsPalette,
        isDark = isDark,
        arabicScale = controller.arabicDiacriticsScale,
        underlineColor = if (underline) controller.selectedUnderlinePalette.let { if (isDark) it.darkColor else it.lightColor } else null,
        markBackground = controller.selectedHighlighterPalette.resolveBackground(isDark, controller.highlightIntensity.coerceAtLeast(1))
    )
    val markScope = LocalLessonMarks.current
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current

    Column(verticalArrangement = Arrangement.spacedBy(paragraphSpacing)) {
        blocks.forEach { block ->
            when (block) {
                is ReadingBlock.DiagramOrTable -> {
                    SmartDiagramAndFormulaBlock(rawText = block.rawText, accentColor = accent)
                }
                is ReadingBlock.LtrFormulaLine -> {
                    val styledFormula = remember(block.line, accent, highlightBg, decor) {
                        buildEmphasizedAnnotatedString(block.line, accent, highlightBg, decor, marked = false)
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
                    val styled = remember(block.line, accent, highlightBg, decor, marked, glossary) {
                        buildEmphasizedAnnotatedString(block.line, accent, highlightBg, decor, marked)
                            .withGlossaryTerms(glossary, accent)
                    }
                    val layoutHolder = remember { arrayOfNulls<androidx.compose.ui.text.TextLayoutResult>(1) }
                    Text(
                        text = styled,
                        modifier = Modifier
                            .fillMaxWidth()
                            .keyPointUnderlines(styled, { layoutHolder[0] }, decor.underlineColor)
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
                        style = style.copy(textDirection = TextDirection.Rtl),
                        color = onSurface,
                        textAlign = textAlign,
                        onTextLayout = { layoutHolder[0] = it }
                    )
                }
            }
        }
    }
}

/** خطی که با این نشانه‌ها شروع شود «نکتهٔ مهم» است و هایلایت/زیرخط می‌گیرد. */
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
    marked: Boolean
): AnnotatedString = buildAnnotatedString {
    // 1. Strip **bold** markers while recording their clean ranges
    val boldRanges = mutableListOf<IntRange>()
    val cleanSb = StringBuilder(text.length)
    var idx = 0
    while (idx < text.length) {
        if (text.startsWith("**", idx)) {
            val closeIdx = text.indexOf("**", idx + 2)
            if (closeIdx > idx + 2) {
                val startInClean = cleanSb.length
                cleanSb.append(text, idx + 2, closeIdx)
                val endInClean = cleanSb.length
                boldRanges.add(startInClean until endInClean)
                idx = closeIdx + 2
                continue
            }
        }
        cleanSb.append(text[idx])
        idx++
    }
    val cleanText = cleanSb.toString()
    append(cleanText)

    fun safeAddSpan(style: SpanStyle, rawStart: Int, rawEnd: Int) {
        var s = rawStart.coerceIn(0, cleanText.length)
        var e = rawEnd.coerceIn(0, cleanText.length)
        while (s > 0 && com.example.ui.components.ArabicTextProcessor.isArabicDiacritic(cleanText[s])) s--
        while (e < cleanText.length && com.example.ui.components.ArabicTextProcessor.isArabicDiacritic(cleanText[e])) e++
        if (s < e) {
            addStyle(style, s, e)
        }
    }

    // «نکتهٔ من» (لمس طولانی) یا خط نکتهٔ مهم: کل خط هایلایت و زیرخط می‌شود.
    val wholeLineBg = when {
        marked -> decor.markBackground
        highlightBg != null && isImportantLine(cleanText) -> highlightBg
        else -> null
    }
    if (wholeLineBg != null && cleanText.isNotEmpty()) {
        addStyle(SpanStyle(background = wholeLineBg), 0, cleanText.length)
        if (decor.underlineColor != null || marked) addStringAnnotation(KEY_POINT_UNDERLINE_TAG, "", 0, cleanText.length)
    }

    // Apply explicit **...** bold spans (نکته‌های مهم نویسنده)
    for (r in boldRanges) {
        safeAddSpan(
            SpanStyle(
                fontWeight = FontWeight.Bold,
                color = accent,
                background = highlightBg ?: Color.Transparent
            ),
            r.first,
            r.last + 1
        )
        if (decor.underlineColor != null && wholeLineBg == null) {
            addStringAnnotation(KEY_POINT_UNDERLINE_TAG, "", r.first.coerceIn(0, cleanText.length), (r.last + 1).coerceIn(0, cleanText.length))
        }
    }

    // Highlight lead-in Persian titles before ':' at the start of the line (e.g. "• تعریف مسند:", "گام ۱ (تشخیص):")
    val colonIdx = cleanText.indexOf(':')
    if (colonIdx in 2..58) {
        val prefix = cleanText.substring(0, colonIdx)
        if (prefix.any { BidiFormatter.isPersianOrArabicLetterOrPunct(it) } && !prefix.contains("http")) {
            safeAddSpan(
                SpanStyle(
                    fontWeight = FontWeight.Bold,
                    color = accent
                ),
                0,
                colonIdx + 1
            )
        }
    }

    // Highlight key terms inside Persian guillemets «...»
    var searchIdx = 0
    while (searchIdx < cleanText.length) {
        val openG = cleanText.indexOf('«', searchIdx)
        if (openG == -1) break
        val closeG = cleanText.indexOf('»', openG + 1)
        if (closeG == -1) break
        if (closeG - openG in 2..64) {
            safeAddSpan(
                SpanStyle(
                    color = accent,
                    fontWeight = FontWeight.SemiBold
                ),
                openG,
                closeG + 1
            )
        }
        searchIdx = closeG + 1
    }

    // عربیِ حرکت‌دار: قلم نسخ + رنگ حرکات (یا حرکات معمولی هم‌رنگ متن)
    applyArabicDecor(cleanText, decor)
}

@Composable
private fun SectionKicker(text: String, kind: com.example.ui.calm.art.GlyphKind = com.example.ui.calm.art.GlyphKind.INTRO) {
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
        artModifier = com.example.ui.calm.art.run { Modifier.sharedArt(lessonArtKey(lesson.id)) },
        art = { m -> com.example.ui.calm.art.SubjectIllustration(subjectId, m) },
        footer = {
            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                com.example.ui.calm.art.GlassChip("${faDigits(sectionCount)} بخش", strong = true)
                com.example.ui.calm.art.GlassChip("حدود ${faDigits(lesson.estimatedMinutes.coerceAtLeast(5))} دقیقه")
                com.example.ui.calm.art.GlassChip(gradeCaption(lesson.grade))
            }
        }
    )
    Spacer(Modifier.height(14.dp))
    // ── «اول این‌ها رو بلد باش»: بالای درس، پیش از هر توضیحی ──
    val prereqs = remember(lesson.id, allLessons, progress) { prerequisitesFor(lesson, allLessons, progress, prerequisiteLinks) }
    val keyTerms = remember(lesson.id, glossary) {
        val own = lesson.glossary.mapNotNull { g -> glossary?.entries?.get(GlossaryIndex.normalizeTerm(g.term)) }
        (own + glossary?.terms.orEmpty().mapNotNull { glossary?.entries?.get(it) }).distinctBy { it.term }.take(10)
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
    if (lesson.subtitle.isNotBlank()) ReadingText(lesson.subtitle)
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
        QuietBox(title = "چرا این درس برای خیلی‌ها سخت است؟") { ReadingText(lesson.whyStudentsStruggle) }
    }
    LessonKonkoorQuestionsEntry(lesson.id)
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
    val controller = LocalAppThemeController.current
    SectionKicker("بخش ${faDigits(s.index + 1)} از ${faDigits(s.total)}", com.example.ui.calm.art.GlyphKind.STEP)
    if (s.step.title.isNotBlank()) SectionHeading(s.step.title)
    ReadingText(s.step.simpleExplanation, accent)
    if (s.step.visualDiagramText.isNotBlank()) {
        Spacer(Modifier.height(18.dp))
        SmartDiagramAndFormulaBlock(rawText = s.step.visualDiagramText, accentColor = accent)
    }
    LessonFiguresAt(lesson.id, s.index + 1)
    if (controller.showMnemonicsAndMemoryTricks && s.step.memoryTrick.isNotBlank()) {
        Spacer(Modifier.height(18.dp))
        QuietBox(title = "برای اینکه یادت بماند") { ReadingText(s.step.memoryTrick, accent) }
    }
    if (s.withDiagram) LessonVisualLabEntry(lesson, accent)
    StepOrnament(lesson)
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
    val reduceMotion = LocalAppThemeController.current.reduceMotionEnabled
    SectionKicker("مثال ${faDigits(s.index + 1)}", com.example.ui.calm.art.GlyphKind.EXAMPLE)
    ReadingText(s.example.question, accent)
    Spacer(Modifier.height(20.dp))
    if (!show) {
        SecondaryAction("دیدن راه‌حل قدم‌به‌قدم", modifier = Modifier.fillMaxWidth()) { show = true }
    }
    AnimatedVisibility(
        visible = show,
        enter = if (reduceMotion) fadeIn(tween(0)) else fadeIn(tween(250)) + expandVertically(tween(250))
    ) {
        Column {
            QuietBox(title = "راه‌حل") {
                if (s.example.stepByStepSolution.any { it in BoxChars }) {
                    SmartDiagramAndFormulaBlock(rawText = s.example.stepByStepSolution, accentColor = accent)
                } else {
                    ReadingText(s.example.stepByStepSolution, accent)
                }
            }
            if (s.example.commonTrapAlert.isNotBlank()) {
                Spacer(Modifier.height(14.dp))
                QuietBox(title = "حواست باشد") { ReadingText(s.example.commonTrapAlert, accent) }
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
    if (s.points.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            s.points.forEach { p ->
                val key = "sum:$lessonId#${p.hashCode().toString(36)}"
                val memorized = memoStore.isMemorized(key)
                QuietBox {
                    ReadingText(p)
                    Spacer(Modifier.height(8.dp))
                    // «حفظ شد»: یک لمس؛ روی دستگاه ذخیره می‌شود (همان انبار قسمت‌های حفظی)
                    Surface(
                        onClick = { memoStore.toggle(key) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (memorized) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        modifier = Modifier.testTag("memorized_toggle")
                    ) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (memorized) {
                                Icon(Icons.Filled.Check, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                            }
                            Text(
                                if (memorized) "حفظ شد" else "حفظ شد؟",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = if (memorized) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
    if (controller.showMnemonicsAndMemoryTricks && s.memoryHooks.isNotEmpty()) {
        Spacer(Modifier.height(22.dp))
        SubSectionTitle("رمزها و قلاب‌های حافظهٔ این درس", com.example.ui.calm.art.GlyphKind.MEMORY)
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            s.memoryHooks.forEach { hook -> QuietBox { ReadingText(hook) } }
        }
    }
    if (s.traps.isNotEmpty()) {
        Spacer(Modifier.height(22.dp))
        SubSectionTitle("دام‌های پرتکرار تستی و امتحانی", com.example.ui.calm.art.GlyphKind.TRAP)
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            s.traps.forEach { p -> QuietBox { ReadingText(p) } }
        }
    }
    if (s.glossary.isNotEmpty()) {
        Spacer(Modifier.height(22.dp))
        SubSectionTitle("واژه‌نامه و اصطلاحات کلیدی درس", com.example.ui.calm.art.GlyphKind.GLOSSARY)
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            s.glossary.forEach { item ->
                QuietBox(title = item.term) { ReadingText(item.meaning) }
            }
        }
    }
}

@Composable
private fun CheckSection(lesson: ZeroLesson, chosen: Int, onChoose: (Int) -> Unit) {
    val q = lesson.miniCheck
    SectionKicker("یک سؤال کوتاه", com.example.ui.calm.art.GlyphKind.CHECK)
    ReadingText(q.question)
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
    val reduceMotionCheck = LocalAppThemeController.current.reduceMotionEnabled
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
                QuietBox(title = "توضیح") { ReadingText(q.explanation) }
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
    val formatted = remember(text) { runCatching { BidiFormatter.formatMixedPersianText(text) }.getOrDefault(text) }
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
