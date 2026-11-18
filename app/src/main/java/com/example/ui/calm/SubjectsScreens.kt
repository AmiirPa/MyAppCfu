package com.example.ui.calm

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.FormatListNumbered
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.Grade
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.KonkoorUiState

/**
 * فهرست دسته‌بندی‌شدهٔ دروس:
 * - تفکیک شفاف به «دروس تخصصی»، «دروس عمومی»، «دروس نهایی»، «فرهنگیان» و «پایه»
 * - کارت‌های تصویری دسته‌بندی با آیکون‌های برداری (SVG) اختصاصی برای هر دسته و هر درس
 * - نوار جستجوی فوری در نام درس، سرفصل و تک‌تک درس‌ها
 * - امکان باز کردن فهرست فصل‌های هر درس درجا و انتخاب مستقیم فصل یا درس دلخواه برای مطالعه
 */
@Composable
fun SubjectsScreen(uiState: KonkoorUiState, nav: CalmNavigator) {
    val summaries = remember(uiState.subjects, uiState.allLessons, uiState.lessonProgressMap) {
        buildSubjectSummaries(uiState.subjects, uiState.allLessons, uiState.lessonProgressMap)
    }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedGroupFilter by rememberSaveable { mutableStateOf("ALL") }
    var expandedSubjectIds by rememberSaveable { mutableStateOf(setOf<String>()) }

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

    val specializedCount = remember(summaries) { summaries.count { it.group == SubjectGroup.SPECIALIZED } }
    val generalCount = remember(summaries) { summaries.count { it.group == SubjectGroup.GENERAL } }
    val finalExamTotalCount = remember(summaries) { summaries.count { it.group == SubjectGroup.FINAL_EXAM || isFinalExamSubject(it.meta.id) } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("calm_subjects_screen"),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        item {
            ScreenTitle(
                title = "فهرست دسته‌بندی‌شدهٔ دروس",
                subtitle = "دروس تخصصی، دروس عمومی و دروس امتحان نهایی با دسترسی سریع",
                trailing = {
                    SvgIconBox(
                        icon = CalmSvgIcons.CategorySpecialized,
                        tint = MaterialTheme.colorScheme.primary,
                        size = 44.dp,
                        iconSize = 24.dp
                    )
                }
            )
        }

        // ── جستجوی سریع در کل دروس، فصل‌ها و مباحث ──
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
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding, vertical = 6.dp)
                    .testTag("subjects_search_input")
            )
        }

        // ── ۳ کارت اصلی دسته‌بندی: دروس تخصصی | دروس عمومی | دروس نهایی (با آیکون SVG) ──
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PrimaryCategoryHeroTile(
                    title = "دروس تخصصی",
                    countLabel = "${faDigits(specializedCount)} درس",
                    icon = CalmSvgIcons.CategorySpecialized,
                    accent = CalmSvgIcons.colorForCategory(SubjectGroup.SPECIALIZED),
                    selected = selectedGroupFilter == SubjectGroup.SPECIALIZED.name,
                    onClick = {
                        selectedGroupFilter = if (selectedGroupFilter == SubjectGroup.SPECIALIZED.name) "ALL"
                        else SubjectGroup.SPECIALIZED.name
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_category_specialized")
                )
                PrimaryCategoryHeroTile(
                    title = "دروس عمومی",
                    countLabel = "${faDigits(generalCount)} درس",
                    icon = CalmSvgIcons.CategoryGeneral,
                    accent = CalmSvgIcons.colorForCategory(SubjectGroup.GENERAL),
                    selected = selectedGroupFilter == SubjectGroup.GENERAL.name,
                    onClick = {
                        selectedGroupFilter = if (selectedGroupFilter == SubjectGroup.GENERAL.name) "ALL"
                        else SubjectGroup.GENERAL.name
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_category_general")
                )
                PrimaryCategoryHeroTile(
                    title = "دروس نهایی",
                    countLabel = "${faDigits(finalExamTotalCount)} درس",
                    icon = CalmSvgIcons.CategoryFinalExam,
                    accent = CalmSvgIcons.colorForCategory(SubjectGroup.FINAL_EXAM),
                    selected = selectedGroupFilter == SubjectGroup.FINAL_EXAM.name,
                    onClick = {
                        selectedGroupFilter = if (selectedGroupFilter == SubjectGroup.FINAL_EXAM.name) "ALL"
                        else SubjectGroup.FINAL_EXAM.name
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_category_final_exam")
                )
            }
        }

        // ── چیپ‌های فیلتر همهٔ دسته‌بندی‌ها با آیکون SVG ──
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = ScreenPadding, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedGroupFilter == "ALL",
                    onClick = { selectedGroupFilter = "ALL" },
                    leadingIcon = {
                        Icon(
                            imageVector = CalmSvgIcons.CategoryAllGrid,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "همهٔ دروس (${faDigits(summaries.size)})",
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
                            leadingIcon = {
                                Icon(
                                    imageVector = CalmSvgIcons.forCategory(group),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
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

        // ── نمایش نتایج مستقیم درس‌ها در صورت جستجو ──
        if (matchingLessons.isNotEmpty()) {
            item {
                SectionLabel("درس‌های منطبق با جستجوی «$cleanQuery»")
            }
            items(matchingLessons, key = { "search_lesson_${it.second.id}" }) { (subjectTitle, lesson) ->
                val done = uiState.lessonProgressMap[lesson.id]?.isCompleted == true
                CalmRow(
                    title = lesson.title,
                    subtitle = "$subjectTitle · ${gradeCaption(lesson.grade)} · ${faDigits(lesson.estimatedMinutes.coerceAtLeast(5))} دقیقه",
                    leading = {
                        SubjectSvgBadge(
                            subjectId = lesson.normalizedSubjectId(),
                            size = 38.dp,
                            iconSize = 20.dp
                        )
                    },
                    trailingText = if (done) "خوانده‌شده ✓" else "مطالعه",
                    onClick = { nav.openLesson(lesson.id) }
                )
            }
        }

        // ── فهرست دروس تفکیک‌شده در هر دسته‌بندی ──
        if (selectedGroupFilter == SubjectGroup.FINAL_EXAM.name) {
            val dedicatedFinal = filteredSummaries.filter { it.group == SubjectGroup.FINAL_EXAM }
            val sharedFinal = filteredSummaries.filter { it.group != SubjectGroup.FINAL_EXAM }

            if (dedicatedFinal.isNotEmpty()) {
                item(key = "g_final_dedicated") {
                    CategorySectionHeader(
                        title = "دروس نهایی ویژهٔ سوابق تحصیلی (${faDigits(dedicatedFinal.size)} درس)",
                        subtitle = "تأثیر مستقیم در ۶۰٪ تراز سوابق تحصیلی پایه دوازدهم",
                        icon = CalmSvgIcons.CategoryFinalExam,
                        accent = CalmSvgIcons.colorForCategory(SubjectGroup.FINAL_EXAM)
                    )
                }
                items(dedicatedFinal, key = { "final_ded_${it.meta.id}" }) { s ->
                    val isExpanded = s.meta.id in expandedSubjectIds
                    SubjectDirectoryCard(
                        summary = s,
                        isExpanded = isExpanded,
                        progressMap = uiState.lessonProgressMap,
                        badgeOverride = "دروس نهایی",
                        onToggleExpand = {
                            expandedSubjectIds = if (isExpanded) expandedSubjectIds - s.meta.id else expandedSubjectIds + s.meta.id
                        },
                        onOpenSubject = { nav.push(Route.Subject(s.meta.id)) },
                        onOpenChapter = { chapterKey -> nav.push(Route.Chapter(s.meta.id, chapterKey)) },
                        onOpenLesson = { lessonId -> nav.openLesson(lessonId) }
                    )
                }
            }

            if (sharedFinal.isNotEmpty()) {
                item(key = "g_final_shared") {
                    CategorySectionHeader(
                        title = "دروس عمومی و تخصصی دارای امتحان نهایی (${faDigits(sharedFinal.size)} درس)",
                        subtitle = "مشترک بین کنکور سراسری و امتحانات نهایی پایه دوازدهم",
                        icon = CalmSvgIcons.CategoryGeneral,
                        accent = CalmSvgIcons.colorForCategory(SubjectGroup.GENERAL)
                    )
                }
                items(sharedFinal, key = { "final_sh_${it.meta.id}" }) { s ->
                    val isExpanded = s.meta.id in expandedSubjectIds
                    SubjectDirectoryCard(
                        summary = s,
                        isExpanded = isExpanded,
                        progressMap = uiState.lessonProgressMap,
                        badgeOverride = "${s.group.shortLabel} + نهایی",
                        onToggleExpand = {
                            expandedSubjectIds = if (isExpanded) expandedSubjectIds - s.meta.id else expandedSubjectIds + s.meta.id
                        },
                        onOpenSubject = { nav.push(Route.Subject(s.meta.id)) },
                        onOpenChapter = { chapterKey -> nav.push(Route.Chapter(s.meta.id, chapterKey)) },
                        onOpenLesson = { lessonId -> nav.openLesson(lessonId) }
                    )
                }
            }
        } else {
            SubjectGroup.entries.forEach { group ->
                val inGroup = byGroup[group].orEmpty()
                if (inGroup.isNotEmpty()) {
                    item(key = "g_${group.name}") {
                        val subtitle = when (group) {
                            SubjectGroup.SPECIALIZED -> "دروس اختصاصی کنکور سراسری علوم انسانی"
                            SubjectGroup.GENERAL -> "دروس عمومی پایه دهم، یازدهم و دوازدهم"
                            SubjectGroup.FINAL_EXAM -> "دروس امتحانات نهایی با تأثیر مستقیم در سوابق تحصیلی"
                            SubjectGroup.FARHANGIAN -> "منابع دفترچه اختصاصی دانشگاه فرهنگیان و مهارت مطالعه"
                            SubjectGroup.FOUNDATION -> "درس‌های پایه برای تقویت از صفر"
                        }
                        CategorySectionHeader(
                            title = "${group.title} (${faDigits(inGroup.size)} درس)",
                            subtitle = subtitle,
                            icon = CalmSvgIcons.forCategory(group),
                            accent = CalmSvgIcons.colorForCategory(group)
                        )
                    }
                    items(inGroup, key = { it.meta.id }) { s ->
                        val isExpanded = s.meta.id in expandedSubjectIds
                        SubjectDirectoryCard(
                            summary = s,
                            isExpanded = isExpanded,
                            progressMap = uiState.lessonProgressMap,
                            onToggleExpand = {
                                expandedSubjectIds = if (isExpanded) {
                                    expandedSubjectIds - s.meta.id
                                } else {
                                    expandedSubjectIds + s.meta.id
                                }
                            },
                            onOpenSubject = { nav.push(Route.Subject(s.meta.id)) },
                            onOpenChapter = { chapterKey -> nav.push(Route.Chapter(s.meta.id, chapterKey)) },
                            onOpenLesson = { lessonId -> nav.openLesson(lessonId) }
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
private fun PrimaryCategoryHeroTile(
    title: String,
    countLabel: String,
    icon: ImageVector,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.6.dp else 1.dp,
            color = if (selected) accent else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SvgIconBox(
                icon = icon,
                tint = accent,
                size = 38.dp,
                iconSize = 20.dp,
                circular = true
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = countLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false
            )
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
            .padding(start = ScreenPadding, end = ScreenPadding, top = 18.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SvgIconBox(
            icon = icon,
            tint = accent,
            size = 36.dp,
            iconSize = 19.dp
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SubjectDirectoryCard(
    summary: SubjectSummary,
    isExpanded: Boolean,
    progressMap: Map<String, com.example.data.firebase.CloudLessonProgress>,
    badgeOverride: String? = null,
    onToggleExpand: () -> Unit,
    onOpenSubject: () -> Unit,
    onOpenChapter: (String) -> Unit,
    onOpenLesson: (String) -> Unit
) {
    val badgeText = badgeOverride ?: when {
        summary.group == SubjectGroup.SPECIALIZED && isFinalExamSubject(summary.meta.id) -> "تخصصی · نهایی"
        summary.group == SubjectGroup.GENERAL && isFinalExamSubject(summary.meta.id) -> "عمومی · نهایی"
        else -> summary.group.shortLabel
    }
    val groupAccent = CalmSvgIcons.colorForCategory(summary.group)

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 5.dp)
            .testTag("subject_card_${summary.meta.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenSubject)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SubjectSvgBadge(
                    subjectId = summary.meta.id,
                    size = 46.dp,
                    iconSize = 24.dp
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = summary.meta.shortTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = groupAccent.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = groupAccent,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "${faDigits(summary.chapterCount)} فصل · ${faDigits(summary.done)} از ${faDigits(summary.total)} درس",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(6.dp))
                    ThinProgress(summary.fraction)
                }
                Spacer(Modifier.width(6.dp))
                IconButton(
                    onClick = onToggleExpand,
                    modifier = Modifier.testTag("expand_subject_${summary.meta.id}")
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (isExpanded) "بستن فهرست فصل‌ها" else "نمایش فهرست فصل‌ها",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = CalmSvgIcons.ChapterFolder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "فصل‌های ${summary.meta.shortTitle}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        TextButton(
                            onClick = onOpenSubject,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "صفحهٔ کامل درس",
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    summary.chapters.forEachIndexed { idx, ch ->
                        val chDone = ch.lessons.count { progressMap[it.id]?.isCompleted == true }
                        Surface(
                            onClick = {
                                if (summary.chapters.size <= 1) onOpenSubject()
                                else onOpenChapter(ch.key)
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = faDigits(idx + 1),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ch.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${ch.caption} (${faDigits(chDone)} خوانده‌شده)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Outlined.ChevronLeft,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    val nextUnread = summary.lessons.firstOrNull { progressMap[it.id]?.isCompleted != true }
                    if (nextUnread != null) {
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            onClick = { onOpenLesson(nextUnread.id) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = CalmSvgIcons.forSubject(summary.meta.id),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "شروع سریع: ${nextUnread.title}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Outlined.ChevronLeft,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * صفحهٔ فهرست‌بندی کامل یک درس:
 * - دارای فیلتر پایه (همه پایه‌ها، پیش‌نیاز، دهم، یازدهم، دوازدهم و ...)
 * - دارای جستجوی داخلی در مباحث همان درس
 * - دارای دو حالت نمایش متوازن و یک‌خطی: «فصل‌به‌فصل» و «همهٔ درس‌ها»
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
    var expandedChapterKeys by rememberSaveable(subjectId) {
        mutableStateOf(
            if (allChapters.size <= 3) allChapters.map { it.key }.toSet()
            else setOfNotNull(allChapters.firstOrNull()?.key)
        )
    }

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
                subtitle = if (lessons.isEmpty()) null else "${faDigits(done)} از ${faDigits(lessons.size)} درس تمام شده · ${faDigits(allChapters.size)} سرفصل",
                onBack = { nav.pop() },
                trailing = {
                    SubjectSvgBadge(
                        subjectId = subjectId,
                        size = 40.dp,
                        iconSize = 22.dp
                    )
                }
            )
        }
        item {
            ThinProgress(fraction, modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp))
        }
        if (meta.zeroReassurance.isNotBlank()) {
            item { QuietNote(meta.zeroReassurance, Modifier.padding(top = 4.dp)) }
        }

        // ── جستجوی سریع داخل مباحث این درس (تک‌خطی و متوازن) ──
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
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding, vertical = 6.dp)
                    .testTag("subject_detail_search")
            )
        }

        // ── فیلتر پایه‌های تحصیلی موجود در این درس ──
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
                        leadingIcon = {
                            Icon(
                                imageVector = CalmSvgIcons.CategoryAllGrid,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        label = {
                            Text(
                                text = "همهٔ پایه‌ها (${faDigits(lessons.size)})",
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
                            leadingIcon = {
                                Icon(
                                    imageVector = CalmSvgIcons.SectionStepLayers,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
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

        // ── انتخاب حالت نمایش: سوییچ دوقسمتی متوازن و همیشه تک‌خطی با آیکون SVG ──
        if (allChapters.size > 1) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ScreenPadding, vertical = 6.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val byChapterSelected = !showFlatLessonList
                    Surface(
                        onClick = { showFlatLessonList = false },
                        shape = RoundedCornerShape(10.dp),
                        color = if (byChapterSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = CalmSvgIcons.ChapterFolder,
                                contentDescription = null,
                                tint = if (byChapterSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "فصل‌به‌فصل (${faDigits(filteredChapters.size)})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (byChapterSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (byChapterSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    val flatSelected = showFlatLessonList
                    Surface(
                        onClick = { showFlatLessonList = true },
                        shape = RoundedCornerShape(10.dp),
                        color = if (flatSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FormatListNumbered,
                                contentDescription = null,
                                tint = if (flatSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "همهٔ درس‌ها (${faDigits(filteredLessons.size)})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (flatSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (flatSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        if (filteredLessons.isEmpty()) {
            item { QuietNote("درسی با این فیلتر پیدا نشد.") }
        } else if (showFlatLessonList || filteredChapters.size <= 1) {
            item {
                SectionLabel("فهرست درس‌ها به ترتیب (${faDigits(filteredLessons.size)} درس)")
            }
            lessonItems(filteredLessons, uiState, nav)
        } else {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ScreenPadding, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "فهرست فصل‌ها (${faDigits(filteredChapters.size)} فصل)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    val allExpanded = expandedChapterKeys.size >= filteredChapters.size
                    TextButton(
                        onClick = {
                            expandedChapterKeys = if (allExpanded) emptySet()
                            else filteredChapters.map { it.key }.toSet()
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (allExpanded) "بستن همه" else "باز کردن همه",
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            items(filteredChapters, key = { it.key }) { ch ->
                val chapterDone = chapterDoneByKey[ch.key] ?: 0
                val isExpanded = ch.key in expandedChapterKeys || cleanQuery.isNotEmpty()
                ExpandableChapterCard(
                    subjectId = subjectId,
                    chapter = ch,
                    chapterDone = chapterDone,
                    isExpanded = isExpanded,
                    uiState = uiState,
                    onToggleExpand = {
                        expandedChapterKeys = if (ch.key in expandedChapterKeys) {
                            expandedChapterKeys - ch.key
                        } else {
                            expandedChapterKeys + ch.key
                        }
                    },
                    onOpenChapterScreen = { nav.push(Route.Chapter(subjectId, ch.key)) },
                    onOpenLesson = { lessonId -> nav.openLesson(lessonId) }
                )
            }
        }

        item { SectionLabel("ابزار این درس") }
        item {
            CalmRow(
                title = "واژه‌نامهٔ ساده",
                subtitle = "معنی اصطلاح‌های سخت این درس به زبان ساده",
                icon = Icons.Outlined.Translate,
                onClick = { nav.push(Route.Tool(ToolId.JARGON, subjectId)) }
            )
        }
    }
}

@Composable
private fun ExpandableChapterCard(
    subjectId: String,
    chapter: ChapterGroup,
    chapterDone: Int,
    isExpanded: Boolean,
    uiState: KonkoorUiState,
    onToggleExpand: () -> Unit,
    onOpenChapterScreen: () -> Unit,
    onOpenLesson: (String) -> Unit
) {
    val fraction = chapterDone.toFloat() / chapter.lessons.size.coerceAtLeast(1)
    val nextId = remember(chapter.lessons, uiState.lessonProgressMap, isExpanded) {
        if (isExpanded) {
            chapter.lessons.firstOrNull { uiState.lessonProgressMap[it.id]?.isCompleted != true }?.id
        } else {
            null
        }
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 5.dp)
            .testTag("chapter_card_${subjectId}_${chapter.key.hashCode()}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SvgIconBox(
                    icon = if (chapterDone == chapter.lessons.size && chapter.lessons.isNotEmpty()) {
                        CalmSvgIcons.CompletedCheckBadge
                    } else {
                        CalmSvgIcons.ChapterFolder
                    },
                    tint = MaterialTheme.colorScheme.primary,
                    size = 38.dp,
                    iconSize = 20.dp
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "${chapter.caption} · ${faDigits(chapterDone)} از ${faDigits(chapter.lessons.size)} تمام شده",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(6.dp))
                    ThinProgress(fraction)
                }
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = onToggleExpand) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (isExpanded) "بستن فصل" else "باز کردن درس‌های فصل",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f))
                        .padding(bottom = 8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    chapter.lessons.forEachIndexed { idx, l ->
                        val isDone = uiState.lessonProgressMap[l.id]?.isCompleted == true
                        val isNext = l.id == nextId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenLesson(l.id) }
                                .padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LessonNumber(idx + 1, isDone, isNext)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = l.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isNext) FontWeight.SemiBold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = CalmSvgIcons.ClockTimer,
                                        contentDescription = null,
                                        tint = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (isNext) "پیشنهاد بعدی در این فصل · ${faDigits(l.estimatedMinutes.coerceAtLeast(5))} دقیقه"
                                        else "${faDigits(l.estimatedMinutes.coerceAtLeast(5))} دقیقه مطالعه",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Outlined.ChevronLeft,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (idx < chapter.lessons.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onOpenChapterScreen) {
                            Text(
                                text = "نمایش این فصل در صفحهٔ جداگانه",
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
                subtitle = "${meta.shortTitle} · ${chapter?.caption.orEmpty()}",
                onBack = { nav.pop() },
                trailing = {
                    SubjectSvgBadge(
                        subjectId = subjectId,
                        size = 40.dp,
                        iconSize = 22.dp
                    )
                }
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
                    shape = RoundedCornerShape(16.dp),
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
        CalmRow(
            title = l.title,
            subtitle = buildString {
                append(gradeCaption(l.grade))
                append(" · ")
                if (l.id == nextId) append("پیشنهاد بعدی · ")
                append("${faDigits(l.estimatedMinutes.coerceAtLeast(5))} دقیقه")
            },
            leading = { LessonNumber(i + 1, done, l.id == nextId) },
            onClick = { nav.openLesson(l.id) }
        )
    }
}

@Composable
private fun LessonNumber(n: Int, done: Boolean, isNext: Boolean) {
    val c = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(
                when {
                    done -> c.primary
                    isNext -> c.primaryContainer
                    else -> c.surfaceVariant
                }
            )
            .then(if (isNext) Modifier.border(1.5.dp, c.primary, CircleShape) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (done) {
            Icon(Icons.Filled.Check, contentDescription = "تمام شده", tint = c.onPrimary, modifier = Modifier.size(18.dp))
        } else {
            Text(faDigits(n), style = MaterialTheme.typography.labelLarge, color = if (isNext) c.primary else c.onSurfaceVariant)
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

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            BackHeader(
                title = if (forQuiz) "آزمون کوتاه" else "فلش‌کارت",
                subtitle = "انتخاب درس از دسته‌بندی تخصصی، عمومی یا نهایی",
                onBack = { nav.pop() }
            )
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = ScreenPadding, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == "ALL",
                    onClick = { selectedCategory = "ALL" },
                    leadingIcon = {
                        Icon(CalmSvgIcons.CategoryAllGrid, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("همهٔ دروس", maxLines = 1, softWrap = false) }
                )
                SubjectGroup.entries.forEach { group ->
                    FilterChip(
                        selected = selectedCategory == group.name,
                        onClick = { selectedCategory = group.name },
                        leadingIcon = {
                            Icon(CalmSvgIcons.forCategory(group), contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(group.shortLabel, maxLines = 1, softWrap = false) }
                    )
                }
            }
        }
        item {
            CalmRow(
                title = "همهٔ دروس با هم",
                subtitle = "ترکیبی از تمام مباحث",
                leading = {
                    SvgIconBox(
                        icon = CalmSvgIcons.CategoryAllGrid,
                        tint = MaterialTheme.colorScheme.primary,
                        size = 42.dp,
                        iconSize = 22.dp
                    )
                },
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
                        subtitle = s.group.shortLabel,
                        leading = {
                            SubjectSvgBadge(
                                subjectId = s.meta.id,
                                size = 42.dp,
                                iconSize = 22.dp
                            )
                        },
                        onClick = { nav.push(if (forQuiz) Route.Quiz(s.meta.id) else Route.Flashcards(s.meta.id)) }
                    )
                }
            }
        }
    }
}
