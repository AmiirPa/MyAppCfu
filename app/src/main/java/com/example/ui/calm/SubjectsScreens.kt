package com.example.ui.calm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.KonkoorUiState

/**
 * فهرست دسته‌بندی‌شده و مدرن دروس با آیکون و رنگ اختصاصی هر درس — بدون پنجرهٔ بازشو.
 */
@Composable
fun SubjectsScreen(uiState: KonkoorUiState, nav: CalmNavigator) {
    val summaries = remember(uiState.subjects, uiState.allLessons, uiState.lessonProgressMap) {
        buildSubjectSummaries(uiState.subjects, uiState.allLessons, uiState.lessonProgressMap)
    }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedGroupFilter by rememberSaveable { mutableStateOf("ALL") }

    val cleanQuery = searchQuery.trim()
    val filteredSummaries = remember(summaries, selectedGroupFilter, cleanQuery) {
        summaries.filter { s ->
            val groupMatch = when (selectedGroupFilter) {
                "ALL" -> true
                SubjectGroup.FINAL_EXAM.name -> s.group == SubjectGroup.FINAL_EXAM || isFinalExamSubject(s.meta.id)
                else -> s.group.name == selectedGroupFilter
            }
            if (!groupMatch) return@filter false
            if (cleanQuery.isEmpty()) return@filter true
            s.meta.shortTitle.contains(cleanQuery, ignoreCase = true) ||
                s.meta.title.contains(cleanQuery, ignoreCase = true) ||
                s.meta.subtitle.contains(cleanQuery, ignoreCase = true) ||
                s.chapters.any { ch -> ch.title.contains(cleanQuery, ignoreCase = true) } ||
                s.lessons.any { l -> l.title.contains(cleanQuery, ignoreCase = true) }
        }
    }

    val matchingLessons = remember(summaries, cleanQuery, selectedGroupFilter) {
        if (cleanQuery.length < 2) emptyList()
        else {
            summaries
                .asSequence()
                .filter { s ->
                    when (selectedGroupFilter) {
                        "ALL" -> true
                        SubjectGroup.FINAL_EXAM.name -> s.group == SubjectGroup.FINAL_EXAM || isFinalExamSubject(s.meta.id)
                        else -> s.group.name == selectedGroupFilter
                    }
                }
                .flatMap { s -> s.lessons.asSequence().map { l -> s.meta.shortTitle to l } }
                .filter { (_, l) -> l.title.contains(cleanQuery, ignoreCase = true) }
                .take(25)
                .toList()
        }
    }

    val byGroup = remember(filteredSummaries) { filteredSummaries.groupBy { it.group } }
    val finalExamTotalCount = remember(summaries) {
        summaries.count { it.group == SubjectGroup.FINAL_EXAM || isFinalExamSubject(it.meta.id) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("calm_subjects_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            ScreenTitle(
                title = "دروس",
                subtitle = "${faDigits(summaries.size)} درس، از پایه تا کنکور و نهایی"
            )
        }

        item {
            ModernSearchField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = "جستجو در نام درس، فصل یا مبحث…",
                modifier = Modifier
                    .padding(horizontal = ScreenPadding, vertical = 6.dp)
                    .testTag("subjects_search_input")
            )
        }

        // ── میان‌برهای «حفظی» و «منابع» (ابزارهای درسی حالا زیر دروس‌اند) ──
        if (cleanQuery.isEmpty()) {
            item(key = "subjects_shortcuts") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ScreenPadding, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(Gap.m)
                ) {
                    ShortcutTile(
                        title = "قسمت‌های حفظی",
                        subtitle = "پیش از مطالعه حفظ کن",
                        icon = Icons.Filled.Lightbulb,
                        tint = Tone.tertiary,
                        modifier = Modifier.weight(1f).testTag("subjects_memorize_tile"),
                        onClick = { nav.push(Route.Memorize(null)) }
                    )
                    ShortcutTile(
                        title = "منابع درسی",
                        subtitle = "کتاب، آزمایشگاه، واژگان",
                        icon = Icons.AutoMirrored.Filled.LibraryBooks,
                        tint = Tone.tertiary,
                        modifier = Modifier.weight(1f).testTag("subjects_resources_tile"),
                        onClick = { nav.push(Route.Resources) }
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = ScreenPadding, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedGroupFilter == "ALL",
                    onClick = { selectedGroupFilter = "ALL" },
                    shape = RoundedCornerShape(14.dp),
                    label = {
                        Text(
                            text = "همه (${faDigits(summaries.size)})",
                            fontWeight = if (selectedGroupFilter == "ALL") FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("subject_group_chip_all")
                )
                SubjectGroup.entries.forEach { group ->
                    val count = if (group == SubjectGroup.FINAL_EXAM) {
                        finalExamTotalCount
                    } else {
                        summaries.count { it.group == group }
                    }
                    if (count > 0) {
                        val chipColor = CalmSvgIcons.colorForCategory(group)
                        val isSelected = selectedGroupFilter == group.name
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedGroupFilter = group.name },
                            shape = RoundedCornerShape(14.dp),
                            label = {
                                Text(
                                    text = "${group.shortLabel} (${faDigits(count)})",
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = chipColor,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("subject_group_chip_${group.name.lowercase()}")
                        )
                    }
                }
            }
        }

        if (matchingLessons.isNotEmpty()) {
            item {
                SectionLabel("نتایج جستجو (${faDigits(matchingLessons.size)})")
            }
            items(matchingLessons, key = { "search_lesson_${it.second.id}" }) { (subjectTitle, lesson) ->
                val done = uiState.lessonProgressMap[lesson.id]?.isCompleted == true
                val subId = remember(lesson.id) { lesson.normalizedSubjectId() }
                CalmCard(
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp),
                    onClick = { nav.openLesson(lesson.id) },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SubjectSvgBadge(subjectId = subId, size = 40.dp, iconSize = 20.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lesson.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "$subjectTitle • ${gradeCaption(lesson.grade)} • ${faDigits(lesson.estimatedMinutes.coerceAtLeast(5))} دقیقه",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (done) {
                            Spacer(Modifier.width(8.dp))
                            StatusPill(text = "خوانده شد ✓", color = CalmSuccess)
                        }
                    }
                }
            }
        }

        if (selectedGroupFilter == SubjectGroup.FINAL_EXAM.name) {
            val dedicatedFinal = filteredSummaries.filter { it.group == SubjectGroup.FINAL_EXAM }
            val sharedFinal = filteredSummaries.filter { it.group != SubjectGroup.FINAL_EXAM }

            if (dedicatedFinal.isNotEmpty()) {
                item(key = "g_final_dedicated") {
                    CategorySectionHeader(
                        title = "دروس نهایی ویژهٔ سوابق تحصیلی (${faDigits(dedicatedFinal.size)})",
                        icon = CalmSvgIcons.CategoryFinalExam,
                        accent = CalmSvgIcons.colorForCategory(SubjectGroup.FINAL_EXAM)
                    )
                }
                items(dedicatedFinal, key = { "final_ded_${it.meta.id}" }) { s ->
                    SubjectDirectoryRow(
                        summary = s,
                        onOpenSubject = { nav.push(Route.Subject(s.meta.id)) }
                    )
                }
            }

            if (sharedFinal.isNotEmpty()) {
                item(key = "g_final_shared") {
                    CategorySectionHeader(
                        title = "دروس دارای امتحان نهایی (${faDigits(sharedFinal.size)})",
                        icon = CalmSvgIcons.CategoryGeneral,
                        accent = CalmSvgIcons.colorForCategory(SubjectGroup.GENERAL)
                    )
                }
                items(sharedFinal, key = { "final_sh_${it.meta.id}" }) { s ->
                    SubjectDirectoryRow(
                        summary = s,
                        onOpenSubject = { nav.push(Route.Subject(s.meta.id)) }
                    )
                }
            }
        } else {
            SubjectGroup.entries.forEach { group ->
                val inGroup = byGroup[group].orEmpty()
                if (inGroup.isNotEmpty()) {
                    item(key = "g_${group.name}") {
                        CategorySectionHeader(
                            title = "${group.title} (${faDigits(inGroup.size)})",
                            icon = CalmSvgIcons.forCategory(group),
                            accent = CalmSvgIcons.colorForCategory(group)
                        )
                    }
                    items(inGroup, key = { it.meta.id }) { s ->
                        SubjectDirectoryRow(
                            summary = s,
                            onOpenSubject = { nav.push(Route.Subject(s.meta.id)) }
                        )
                    }
                }
            }
        }

        if (summaries.isEmpty()) {
            item { QuietNote("در حال آماده کردن درس‌ها…") }
        } else if (filteredSummaries.isEmpty() && matchingLessons.isEmpty()) {
            item { EmptyStateView("درسی یا مبحثی با این عبارت پیدا نشد.", art = { m -> com.example.ui.calm.art.EmptySearchArt(m) }) }
        }
    }
}

@Composable
fun CategorySectionHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = ScreenPadding, top = 20.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SvgIconBox(
            icon = icon,
            tint = accent,
            size = 32.dp,
            iconSize = 17.dp
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SubjectDirectoryRow(
    summary: SubjectSummary,
    onOpenSubject: () -> Unit
) {
    val accent = summary.meta.color
    val colors = MaterialTheme.colorScheme
    CalmCard(
        modifier = Modifier
            .padding(horizontal = ScreenPadding, vertical = 6.dp)
            .testTag("subject_card_${summary.meta.id}"),
        onClick = onOpenSubject,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SubjectSvgBadge(subjectId = summary.meta.id, size = 46.dp, iconSize = 23.dp)
            Spacer(Modifier.width(13.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary.meta.shortTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${faDigits(summary.chapterCount)} فصل • ${faDigits(summary.total)} درس",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (summary.done > 0) {
                    Spacer(Modifier.height(8.dp))
                    ThinProgress(summary.fraction, height = 5.dp, barColor = accent)
                }
            }
            Spacer(Modifier.width(10.dp))
            StatusPill(
                text = if (summary.done > 0) "${faDigits((summary.fraction * 100).toInt())}٪" else "${faDigits(summary.total)} درس",
                color = if (summary.done > 0) accent else colors.onSurfaceVariant,
                containerColor = if (summary.done > 0) accent.copy(alpha = 0.13f) else colors.surfaceVariant
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = colors.onSurfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * صفحهٔ یک درس (سطح ۱ سلسله‌مراتب): خلاصهٔ پیشرفت، حفظی‌ها و ابزارهای درس،
 * سپس «کتاب‌ها» به تفکیک دوره (پیش‌نیاز / ابتدایی / متوسطهٔ اول / متوسطهٔ دوم).
 * درس ← کتاب/پایه ← فصل ← درس
 */
@Composable
fun SubjectDetailScreen(subjectId: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val lessons = remember(subjectId, uiState.allLessons) { subjectLessonsInOrder(subjectId, uiState.allLessons) }
    val books = remember(subjectId, lessons) { buildBooks(subjectId, lessons, cacheable = uiState.allLessons === FlashcardAndQuizBank.allLessons) }
    val done = remember(lessons, uiState.lessonProgressMap) { lessons.count { uiState.lessonProgressMap[it.id]?.isCompleted == true } }
    val fraction = if (lessons.isEmpty()) 0f else done.toFloat() / lessons.size
    var searchQuery by rememberSaveable(subjectId) { mutableStateOf("") }
    val cleanQuery = searchQuery.trim()
    val matches = remember(lessons, cleanQuery) {
        if (cleanQuery.isEmpty()) emptyList()
        else lessons.filter { l ->
            l.title.contains(cleanQuery, ignoreCase = true) ||
                l.subtitle.contains(cleanQuery, ignoreCase = true) ||
                l.chapterTitle.contains(cleanQuery, ignoreCase = true)
        }
    }
    val accent = readableAccent(meta.color)
    val colors = MaterialTheme.colorScheme

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("subject_detail_screen_$subjectId"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item(key = "hdr") {
            BackHeader(
                title = meta.shortTitle,
                subtitle = if (lessons.isEmpty()) null else "${faDigits(books.size)} کتاب • ${faDigits(lessons.size)} درس",
                onBack = { nav.pop() }
            )
        }
        item(key = "summary") {
            SubjectHeroCard(meta.id, meta.title, done, lessons.size, fraction, meta.color)
        }
        item(key = "subject_tools_group") {
            Spacer(Modifier.height(Gap.m))
            GroupCard {
                GroupRow(
                    title = "قسمت‌های حفظی این درس",
                    subtitle = "فرمول، تعریف، فهرست و رمزهای پیش از مطالعه",
                    icon = Icons.Filled.Lightbulb,
                    tint = Tone.tertiary,
                    onClick = { nav.push(Route.Memorize(subjectId)) },
                    modifier = Modifier.testTag("subject_memorize_row")
                )
                GroupDivider()
                GroupRow(
                    title = "ابزارها و منابع این درس",
                    subtitle = "کتاب درسی، کارگاه، واژه‌نامه، فلش‌کارت و آزمون",
                    icon = Icons.Filled.Build,
                    tint = accent,
                    onClick = { nav.push(Route.SubjectTools(subjectId)) },
                    modifier = Modifier.testTag("subject_tools_row")
                )
            }
        }
        item(key = "search") {
            ModernSearchField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = "جستجو در همهٔ درس‌های ${meta.shortTitle}…",
                modifier = Modifier
                    .padding(start = ScreenPadding, end = ScreenPadding, top = Gap.l)
                    .testTag("subject_detail_search")
            )
        }
        if (cleanQuery.isNotEmpty()) {
            item(key = "res_h") { SectionHeader("نتیجه‌ها (${faDigits(matches.size)})") }
            if (matches.isEmpty()) {
                item(key = "res_empty") { EmptyStateView("درسی با این عبارت پیدا نشد.", art = { m -> com.example.ui.calm.art.EmptySearchArt(m) }) }
            } else {
                lessonItems(matches, uiState, nav, meta.color)
            }
        } else if (books.size == 1) {
            val only = books.first()
            item(key = "single_h") { SectionHeader("${only.title} • فصل‌ها") }
            chapterItems(subjectId, only.chapters, uiState, nav, meta.color)
        } else {
            SchoolStage.entries.forEach { stage ->
                val inStage = books.filter { it.stage == stage }
                if (inStage.isNotEmpty()) {
                    item(key = "stage_${stage.name}") { SectionHeader(stage.title) }
                    item(key = "stage_g_${stage.name}") {
                        GroupCard {
                            inStage.forEachIndexed { i, b ->
                                val bDone = remember(b.key, uiState.lessonProgressMap) {
                                    b.lessons.count { uiState.lessonProgressMap[it.id]?.isCompleted == true }
                                }
                                GroupRow(
                                    title = b.title,
                                    subtitle = if (bDone > 0) "${b.caption} • ${faDigits(bDone)} خوانده‌شده" else b.caption,
                                    leading = { BookBadge(b.grade, meta.color) },
                                    onClick = { nav.push(Route.Book(subjectId, b.key)) },
                                    modifier = Modifier.testTag("book_${subjectId}_${b.key}")
                                )
                                if (i < inStage.lastIndex) GroupDivider()
                            }
                        }
                    }
                }
            }
        }
    }
}

/** کارت بالای صفحهٔ درس با گرادیان بسیار ملایم رنگ همان درس (حس زنده ولی آرام). */
@Composable
private fun SubjectHeroCard(subjectId: String, title: String, done: Int, total: Int, fraction: Float, rawColor: Color) {
    val colors = MaterialTheme.colorScheme
    val accent = readableAccent(rawColor)
    val brush = remember(rawColor, colors.surface) {
        androidx.compose.ui.graphics.Brush.linearGradient(listOf(rawColor.copy(alpha = 0.20f), rawColor.copy(alpha = 0.05f)))
    }
    CalmCard(modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp), contentPadding = PaddingValues(0.dp)) {
        Box(Modifier.fillMaxWidth().background(brush).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SubjectSvgBadge(subjectId = subjectId, size = 50.dp, iconSize = 26.dp)
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(3.dp))
                    Text("${faDigits(done)} از ${faDigits(total)} درس تکمیل شده", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    ThinProgress(fraction, height = 6.dp, barColor = accent)
                }
                Spacer(Modifier.width(12.dp))
                ProgressRing(fraction = fraction, size = 48.dp, stroke = 5.dp, label = "${faDigits((fraction * 100).toInt())}٪", barColor = accent)
            }
        }
    }
}

@Composable
private fun BookBadge(grade: com.example.data.curriculum.Grade, rawColor: Color) {
    val accent = readableAccent(rawColor)
    Box(
        modifier = Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(rawColor.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (grade == com.example.data.curriculum.Grade.SUB_ZERO) "۰" else faDigits(grade.number),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = accent
        )
    }
}

/** سطح ۲: یک کتاب/پایه ← فهرست فصل‌ها. */
@Composable
fun BookScreen(subjectId: String, bookKey: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val book = remember(subjectId, bookKey, uiState.allLessons) {
        val lessons = subjectLessonsInOrder(subjectId, uiState.allLessons)
        buildBooks(subjectId, lessons, cacheable = uiState.allLessons === FlashcardAndQuizBank.allLessons).firstOrNull { it.key == bookKey }
    }
    var flat by rememberSaveable(subjectId, bookKey) { mutableStateOf(false) }
    LazyColumn(modifier = Modifier.fillMaxSize().testTag("book_screen"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item(key = "hdr") {
            BackHeader(
                title = book?.title ?: meta.shortTitle,
                subtitle = "${meta.shortTitle} › ${book?.caption.orEmpty()}",
                onBack = { nav.pop() }
            )
        }
        if (book == null) {
            item { QuietNote("این کتاب پیدا نشد.") }
            return@LazyColumn
        }
        if (book.chapters.size > 1) {
            item(key = "mode") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 8.dp)
                ) {
                    Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        SubjectViewModePill("فصل‌به‌فصل (${faDigits(book.chapters.size)})", !flat, readableAccent(meta.color), { flat = false }, Modifier.weight(1f))
                        SubjectViewModePill("همهٔ درس‌ها (${faDigits(book.lessons.size)})", flat, readableAccent(meta.color), { flat = true }, Modifier.weight(1f))
                    }
                }
            }
        }
        if (flat || book.chapters.size <= 1) {
            lessonItems(book.lessons, uiState, nav, meta.color)
        } else {
            chapterItems(subjectId, book.chapters, uiState, nav, meta.color)
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.chapterItems(
    subjectId: String,
    chapters: List<ChapterGroup>,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    rawColor: Color
) {
    items(chapters, key = { "ch_${it.key}" }) { ch ->
        val colors = MaterialTheme.colorScheme
        val accent = readableAccent(rawColor)
        val chapterDone = remember(ch.key, uiState.lessonProgressMap) { ch.lessons.count { uiState.lessonProgressMap[it.id]?.isCompleted == true } }
        val chapterFraction = chapterDone.toFloat() / ch.lessons.size.coerceAtLeast(1)
        CalmCard(
            modifier = Modifier
                .padding(horizontal = ScreenPadding, vertical = 6.dp)
                .testTag("chapter_card_${subjectId}_${ch.key.hashCode()}"),
            onClick = { nav.push(Route.Chapter(subjectId, ch.key)) },
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIconBox(icon = CalmSvgIcons.ChapterFolder, tint = accent, size = 40.dp, iconSize = 20.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(ch.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = colors.onSurface, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(3.dp))
                    Text("${faDigits(ch.lessons.size)} درس • ${faDigits(chapterDone)} خوانده‌شده", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    if (chapterDone > 0) {
                        Spacer(Modifier.height(8.dp))
                        ThinProgress(chapterFraction, height = 5.dp, barColor = accent)
                    }
                }
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = colors.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun SubjectViewModePill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) colors.surface else Color.Transparent,
        shadowElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier.heightIn(min = 42.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) accent else colors.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ChapterScreen(subjectId: String, chapterKey: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val chapter = remember(subjectId, chapterKey, uiState.allLessons) {
        val lessons = subjectLessonsInOrder(subjectId, uiState.allLessons)
        buildChapters(lessons, alreadySorted = true).firstOrNull { it.key == chapterKey }
    }
    var searchQuery by rememberSaveable(subjectId, chapterKey) { mutableStateOf("") }
    val allChapterLessons = chapter?.lessons.orEmpty()
    val filteredLessons = remember(allChapterLessons, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) allChapterLessons
        else allChapterLessons.filter { it.title.contains(q, ignoreCase = true) || it.subtitle.contains(q, ignoreCase = true) }
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp)) {
        item {
            BackHeader(
                title = chapter?.title ?: meta.shortTitle,
                subtitle = chapter?.let { "${meta.shortTitle} › ${bookTitleFor(subjectId, it.grade)}" } ?: meta.shortTitle,
                onBack = { nav.pop() }
            )
        }
        if (allChapterLessons.size > 5) {
            item {
                ModernSearchField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "جستجو در درس‌های این فصل…",
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
                )
            }
        }
        lessonItems(filteredLessons, uiState, nav, meta.color)
    }
}

internal fun androidx.compose.foundation.lazy.LazyListScope.lessonItems(
    lessons: List<ZeroLesson>,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    accent: Color
) {
    val nextId = lessons.firstOrNull { uiState.lessonProgressMap[it.id]?.isCompleted != true }?.id
    items(lessons.size, key = { lessons[it].id }) { i ->
        val l = lessons[i]
        val done = uiState.lessonProgressMap[l.id]?.isCompleted == true
        val isNext = !done && l.id == nextId
        val colors = MaterialTheme.colorScheme
        CalmCard(
            modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp),
            onClick = { nav.openLesson(l.id) },
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = when {
                        done -> CalmSuccess.copy(alpha = 0.16f)
                        isNext -> accent
                        else -> colors.surfaceVariant
                    },
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        when {
                            done -> Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "تکمیل شده",
                                tint = CalmSuccess,
                                modifier = Modifier.size(19.dp)
                            )
                            isNext -> Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "درس بعدی",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            else -> Text(
                                text = faDigits(i + 1),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = l.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.SemiBold,
                        color = colors.onSurface,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = gradeCaption(l.grade),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "${faDigits(l.estimatedMinutes.coerceAtLeast(5))} دقیقه",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                    if (!done) {
                        val pending = remember(l.id, uiState.lessonProgressMap) {
                            pendingPrerequisites(l) { id -> uiState.lessonProgressMap[id]?.isCompleted == true }
                        }
                        if (pending.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = null,
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "پیشنهاد: اول «${pending.first().title}» را بخوان",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun PickSubjectScreen(forQuiz: Boolean, uiState: KonkoorUiState, nav: CalmNavigator) {
    val summaries = remember(uiState.subjects, uiState.allLessons) {
        buildSubjectSummaries(uiState.subjects, uiState.allLessons, emptyMap())
    }
    var selectedCategory by rememberSaveable { mutableStateOf("ALL") }
    val available = remember(forQuiz, summaries, uiState.allQuizQuestions, uiState.allFlashcards) {
        val ids = if (forQuiz) {
            if (uiState.allQuizQuestions === FlashcardAndQuizBank.quizQuestions) {
                FlashcardAndQuizBank.quizQuestionsBySubject.keys
            } else {
                uiState.allQuizQuestions.mapTo(HashSet()) { SubjectCatalog.getSubjectById(it.subjectId).id }
            }
        } else {
            if (uiState.allFlashcards === FlashcardAndQuizBank.flashcards) {
                FlashcardAndQuizBank.flashcardsBySubject.keys
            } else {
                uiState.allFlashcards.mapTo(HashSet()) { SubjectCatalog.getSubjectById(it.subjectId).id }
            }
        }
        summaries.filter { it.meta.id in ids }
    }
    val filtered = remember(available, selectedCategory) {
        when (selectedCategory) {
            "ALL" -> available
            SubjectGroup.FINAL_EXAM.name -> available.filter { it.group == SubjectGroup.FINAL_EXAM || isFinalExamSubject(it.meta.id) }
            else -> available.filter { it.group.name == selectedCategory }
        }
    }
    val byGroup = remember(filtered) { filtered.groupBy { it.group } }
    val accent = MaterialTheme.colorScheme.primary

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp)) {
        item {
            BackHeader(
                title = if (forQuiz) "انتخاب درس برای آزمون" else "انتخاب درس برای فلش‌کارت",
                onBack = { nav.pop() }
            )
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = ScreenPadding, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == "ALL",
                    onClick = { selectedCategory = "ALL" },
                    shape = RoundedCornerShape(14.dp),
                    label = { Text("همه", maxLines = 1, softWrap = false) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
                SubjectGroup.entries.forEach { group ->
                    val gColor = CalmSvgIcons.colorForCategory(group)
                    FilterChip(
                        selected = selectedCategory == group.name,
                        onClick = { selectedCategory = group.name },
                        shape = RoundedCornerShape(14.dp),
                        label = { Text(group.shortLabel, maxLines = 1, softWrap = false) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = gColor,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }
        item {
            CalmRow(
                title = "همهٔ دروس با هم (ترکیبی)",
                subtitle = if (forQuiz) "۱۰ سؤال تصادفی از کل دروس" else "۲۰ کارت ترکیبی از کل دروس",
                leading = { SvgIconBox(icon = Icons.Filled.MenuBook, tint = accent, size = 44.dp, iconSize = 22.dp) },
                onClick = { nav.push(if (forQuiz) Route.Quiz(null) else Route.Flashcards(null)) }
            )
        }
        SubjectGroup.entries.forEach { group ->
            val list = if (selectedCategory == SubjectGroup.FINAL_EXAM.name) {
                if (group == SubjectGroup.FINAL_EXAM) filtered else emptyList()
            } else {
                byGroup[group].orEmpty()
            }
            if (list.isNotEmpty()) {
                item(key = "pick_hdr_${group.name}") {
                    CategorySectionHeader(
                        title = group.title,
                        icon = CalmSvgIcons.forCategory(group),
                        accent = CalmSvgIcons.colorForCategory(group)
                    )
                }
                items(list, key = { "pick_${group.name}_${it.meta.id}" }) { s ->
                    CalmRow(
                        title = s.meta.shortTitle,
                        subtitle = s.meta.subtitle,
                        leading = { SubjectSvgBadge(subjectId = s.meta.id, size = 42.dp, iconSize = 21.dp) },
                        onClick = { nav.push(if (forQuiz) Route.Quiz(s.meta.id) else Route.Flashcards(s.meta.id)) }
                    )
                }
            }
        }
    }
}
