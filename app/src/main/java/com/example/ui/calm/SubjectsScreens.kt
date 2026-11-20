package com.example.ui.calm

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
 * فهرست دسته‌بندی‌شدهٔ دروس — کاملاً تخت و بدون پنجرهٔ بازشو.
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
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        item {
            ScreenTitle(title = "دروس")
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "جستجو در نام درس، فصل یا مبحث…",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "پاک کردن جستجو")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding, vertical = 6.dp)
                    .testTag("subjects_search_input")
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
                    selected = selectedGroupFilter == "ALL",
                    onClick = { selectedGroupFilter = "ALL" },
                    label = {
                        Text(
                            text = "همه (${faDigits(summaries.size)})",
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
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
                        FilterChip(
                            selected = selectedGroupFilter == group.name,
                            onClick = { selectedGroupFilter = group.name },
                            label = {
                                Text(
                                    text = "${group.shortLabel} (${faDigits(count)})",
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("subject_group_chip_${group.name.lowercase()}")
                        )
                    }
                }
            }
        }

        if (matchingLessons.isNotEmpty()) {
            item {
                SectionLabel("نتایج جستجو")
            }
            items(matchingLessons, key = { "search_lesson_${it.second.id}" }) { (subjectTitle, lesson) ->
                val done = uiState.lessonProgressMap[lesson.id]?.isCompleted == true
                MinimalListRow(
                    title = lesson.title,
                    subtitle = "$subjectTitle — ${gradeCaption(lesson.grade)} — ${faDigits(lesson.estimatedMinutes.coerceAtLeast(5))} دقیقه",
                    trailingText = if (done) "✓" else null,
                    onClick = { nav.openLesson(lesson.id) }
                )
                MinimalDivider()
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
            item { QuietNote("درسی یا مبحثی با این عبارت پیدا نشد.") }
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
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = ScreenPadding, top = 18.dp, bottom = 6.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SubjectDirectoryRow(
    summary: SubjectSummary,
    onOpenSubject: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        MinimalListRow(
            title = summary.meta.shortTitle,
            subtitle = "${faDigits(summary.chapterCount)} فصل",
            trailingText = "${faDigits(summary.done)} از ${faDigits(summary.total)}",
            progress = if (summary.done > 0) summary.fraction else null,
            onClick = onOpenSubject,
            modifier = Modifier.testTag("subject_card_${summary.meta.id}")
        )
        MinimalDivider()
    }
}

/**
 * صفحهٔ یک درس: فهرست تخت فصل‌ها یا درس‌ها.
 * با لمس هر فصل مستقیماً صفحهٔ اختصاصی آن فصل باز می‌شود (بدون پنجرهٔ بازشو).
 */
@Composable
fun SubjectDetailScreen(subjectId: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val lessons = remember(subjectId, uiState.allLessons) {
        if (uiState.allLessons === FlashcardAndQuizBank.allLessons) {
            FlashcardAndQuizBank.lessonsBySubjectSorted[subjectId].orEmpty()
        } else {
            uiState.allLessons.filter { it.normalizedSubjectId() == subjectId }.sortedWith(lessonTeachingOrder)
        }
    }
    val done = remember(lessons, uiState.lessonProgressMap) {
        lessons.count { uiState.lessonProgressMap[it.id]?.isCompleted == true }
    }
    val fraction = if (lessons.isEmpty()) 0f else done.toFloat() / lessons.size
    val allChapters = remember(lessons) { buildChapters(lessons, alreadySorted = true) }

    val availableGrades = remember(lessons) {
        lessons.map { it.grade }.distinct().sortedBy { it.number }
    }
    var selectedGradeName by rememberSaveable(subjectId) { mutableStateOf("ALL") }
    var searchQuery by rememberSaveable(subjectId) { mutableStateOf("") }
    var showFlatLessonList by rememberSaveable(subjectId) { mutableStateOf(allChapters.size <= 1) }

    val cleanQuery = searchQuery.trim()
    val filteredLessons = remember(lessons, selectedGradeName, cleanQuery) {
        lessons.filter { l ->
            val gradeMatch = selectedGradeName == "ALL" || l.grade.name == selectedGradeName
            val queryMatch = cleanQuery.isEmpty() ||
                l.title.contains(cleanQuery, ignoreCase = true) ||
                l.subtitle.contains(cleanQuery, ignoreCase = true) ||
                l.chapterTitle.contains(cleanQuery, ignoreCase = true)
            gradeMatch && queryMatch
        }
    }
    val filteredChapters = remember(allChapters, selectedGradeName, cleanQuery) {
        if (selectedGradeName == "ALL" && cleanQuery.isEmpty()) {
            allChapters
        } else {
            buildChapters(filteredLessons, alreadySorted = true)
        }
    }
    val chapterDoneByKey = remember(filteredChapters, uiState.lessonProgressMap) {
        filteredChapters.associate { ch ->
            ch.key to ch.lessons.count { uiState.lessonProgressMap[it.id]?.isCompleted == true }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("subject_detail_screen_$subjectId"),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        item {
            BackHeader(
                title = meta.shortTitle,
                subtitle = if (lessons.isEmpty()) null else "${faDigits(done)} از ${faDigits(lessons.size)} درس",
                onBack = { nav.pop() }
            )
        }
        item {
            ThinProgress(
                fraction,
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp),
                height = 2.dp
            )
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "جستجو در درس‌ها و فصل‌ها…",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "پاک کردن")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding, vertical = 6.dp)
                    .testTag("subject_detail_search")
            )
        }

        if (availableGrades.size > 1) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = ScreenPadding, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedGradeName == "ALL",
                        onClick = { selectedGradeName = "ALL" },
                        label = {
                            Text(
                                text = "همه (${faDigits(lessons.size)})",
                                maxLines = 1,
                                softWrap = false
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                    val gradeCounts = remember(lessons) {
                        lessons.groupingBy { it.grade }.eachCount()
                    }
                    availableGrades.forEach { grade ->
                        val count = gradeCounts[grade] ?: 0
                        FilterChip(
                            selected = selectedGradeName == grade.name,
                            onClick = { selectedGradeName = grade.name },
                            label = {
                                Text(
                                    text = "${gradeCaption(grade)} (${faDigits(count)})",
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }
        }

        if (allChapters.size > 1) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ScreenPadding, vertical = 8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    SubjectViewModePill(
                        label = "فصل‌به‌فصل (${faDigits(filteredChapters.size)})",
                        selected = !showFlatLessonList,
                        onClick = { showFlatLessonList = false },
                        modifier = Modifier.weight(1f)
                    )
                    SubjectViewModePill(
                        label = "همهٔ درس‌ها (${faDigits(filteredLessons.size)})",
                        selected = showFlatLessonList,
                        onClick = { showFlatLessonList = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (filteredLessons.isEmpty()) {
            item { QuietNote("درسی با این فیلتر پیدا نشد.") }
        } else if (showFlatLessonList || filteredChapters.size <= 1 || cleanQuery.isNotEmpty()) {
            item {
                SectionLabel("درس‌ها (${faDigits(filteredLessons.size)})")
            }
            lessonItems(filteredLessons, uiState, nav)
        } else {
            item {
                SectionLabel("فصل‌ها (${faDigits(filteredChapters.size)})")
            }
            items(filteredChapters, key = { it.key }) { ch ->
                val chapterDone = chapterDoneByKey[ch.key] ?: 0
                val chapterFraction = chapterDone.toFloat() / ch.lessons.size.coerceAtLeast(1)
                MinimalListRow(
                    title = ch.title,
                    subtitle = "${faDigits(chapterDone)} از ${faDigits(ch.lessons.size)} درس",
                    progress = if (chapterDone > 0) chapterFraction else null,
                    onClick = { nav.push(Route.Chapter(subjectId, ch.key)) },
                    modifier = Modifier.testTag("chapter_card_${subjectId}_${ch.key.hashCode()}")
                )
                MinimalDivider()
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
        item {
            MinimalListRow(
                title = "واژه‌نامهٔ ساده",
                subtitle = "معنی اصطلاح‌های این درس به زبان ساده",
                onClick = { nav.push(Route.Tool(ToolId.JARGON, subjectId)) }
            )
            MinimalDivider()
        }
    }
}

@Composable
private fun SubjectViewModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .heightIn(min = 42.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) colors.surface else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) colors.onSurface else colors.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ChapterScreen(subjectId: String, chapterKey: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val chapter = remember(subjectId, chapterKey, uiState.allLessons) {
        val lessons = if (uiState.allLessons === FlashcardAndQuizBank.allLessons) {
            FlashcardAndQuizBank.lessonsBySubjectSorted[subjectId].orEmpty()
        } else {
            uiState.allLessons.filter { it.normalizedSubjectId() == subjectId }.sortedWith(lessonTeachingOrder)
        }
        buildChapters(lessons, alreadySorted = true).firstOrNull { it.key == chapterKey }
    }
    var searchQuery by rememberSaveable(subjectId, chapterKey) { mutableStateOf("") }
    val allChapterLessons = chapter?.lessons.orEmpty()
    val filteredLessons = remember(allChapterLessons, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) allChapterLessons
        else allChapterLessons.filter { it.title.contains(q, ignoreCase = true) || it.subtitle.contains(q, ignoreCase = true) }
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            BackHeader(
                title = chapter?.title ?: meta.shortTitle,
                subtitle = "${meta.shortTitle} — ${chapter?.caption.orEmpty()}",
                onBack = { nav.pop() }
            )
        }
        if (allChapterLessons.size > 5) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "جستجو در درس‌های این فصل…",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "پاک کردن")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ScreenPadding, vertical = 6.dp)
                )
            }
        }
        lessonItems(filteredLessons, uiState, nav)
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.lessonItems(
    lessons: List<ZeroLesson>,
    uiState: KonkoorUiState,
    nav: CalmNavigator
) {
    val nextId = lessons.firstOrNull { uiState.lessonProgressMap[it.id]?.isCompleted != true }?.id
    items(lessons.size, key = { lessons[it].id }) { i ->
        val l = lessons[i]
        val done = uiState.lessonProgressMap[l.id]?.isCompleted == true
        MinimalListRow(
            title = l.title,
            subtitle = "${gradeCaption(l.grade)} — ${faDigits(l.estimatedMinutes.coerceAtLeast(5))} دقیقه",
            trailingText = when {
                done -> "✓"
                l.id == nextId -> "بعدی"
                else -> faDigits(i + 1)
            },
            onClick = { nav.openLesson(l.id) }
        )
        MinimalDivider()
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

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            BackHeader(
                title = if (forQuiz) "آزمون کوتاه" else "فلش‌کارت",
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
                    label = { Text("همه", maxLines = 1, softWrap = false) }
                )
                SubjectGroup.entries.forEach { group ->
                    FilterChip(
                        selected = selectedCategory == group.name,
                        onClick = { selectedCategory = group.name },
                        label = { Text(group.shortLabel, maxLines = 1, softWrap = false) }
                    )
                }
            }
        }
        item {
            MinimalDivider()
            MinimalListRow(
                title = "همهٔ دروس با هم",
                subtitle = "ترکیبی",
                onClick = { nav.push(if (forQuiz) Route.Quiz(null) else Route.Flashcards(null)) }
            )
            MinimalDivider()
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
                    MinimalListRow(
                        title = s.meta.shortTitle,
                        onClick = { nav.push(if (forQuiz) Route.Quiz(s.meta.id) else Route.Flashcards(s.meta.id)) }
                    )
                    MinimalDivider()
                }
            }
        }
    }
}
