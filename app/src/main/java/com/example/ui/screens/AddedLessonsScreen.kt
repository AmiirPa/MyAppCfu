package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import com.example.ui.svgtext.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.KonkoorUiState
import com.example.ui.calm.CalmSvgIcons
import com.example.ui.calm.SubjectGroup
import com.example.ui.calm.SubjectSvgBadge
import com.example.ui.calm.gradeCaption
import com.example.ui.calm.isFinalExamSubject
import com.example.ui.calm.subjectGroupOf
import com.example.ui.components.BidiFormatter
import com.example.ui.theme.resolveDynamicAccent

/**
 * فهرست همه درس‌های برنامه — دسته‌بندی‌شده بر اساس گروه درسی و موضوع،
 * با بارگذاری فوری از اندیس آماده و قابلیت باز و بسته کردن هر درس.
 */
@Composable
fun AddedLessonsScreen(
    uiState: KonkoorUiState,
    onOpenLesson: (String) -> Unit
) {
    if (com.example.ui.theme.isMinimalUi()) AddedLessonsScreenMinimal(uiState = uiState, onOpenLesson = onOpenLesson) else AddedLessonsScreenClassic(uiState = uiState, onOpenLesson = onOpenLesson)
}

@Composable
private fun AddedLessonsScreenClassic(
    uiState: KonkoorUiState,
    onOpenLesson: (String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("ALL") }
    var collapsedSubjectIds by rememberSaveable { mutableStateOf(setOf<String>()) }

    val subjectTitleById = remember(uiState.subjects) {
        uiState.subjects.associate { it.id to it.title }
    }
    val subjectOrderById = remember(uiState.subjects) {
        uiState.subjects.mapIndexed { idx, s -> s.id to idx }.toMap()
    }

    // استفاده از اندیس ازپیش‌مرتب‌شده برای سرعت فوری
    val baseGrouped: List<Pair<String, List<ZeroLesson>>> = remember(uiState.allLessons) {
        if (FlashcardAndQuizBank.isGlobalCatalog(uiState.allLessons)) {
            FlashcardAndQuizBank.lessonsBySubjectSorted.entries
                .map { it.key to it.value }
                .sortedWith(
                    compareBy<Pair<String, List<ZeroLesson>>> { subjectGroupOf(it.first).ordinal }
                        .thenBy { subjectOrderById[it.first] ?: 999 }
                )
        } else {
            uiState.allLessons.groupBy { it.normalizedSubjectId() }
                .toList()
                .sortedWith(
                    compareBy<Pair<String, List<ZeroLesson>>> { subjectGroupOf(it.first).ordinal }
                        .thenBy { subjectOrderById[it.first] ?: 999 }
                )
        }
    }

    val grouped: List<Pair<String, List<ZeroLesson>>> = remember(baseGrouped, query, selectedCategory) {
        val q = query.trim()
        baseGrouped.mapNotNull { (subjectId, lessons) ->
            val matchesCategory = when (selectedCategory) {
                "ALL" -> true
                SubjectGroup.FINAL_EXAM.name -> isFinalExamSubject(subjectId)
                else -> subjectGroupOf(subjectId).name == selectedCategory
            }
            if (!matchesCategory) {
                return@mapNotNull null
            }
            if (q.isEmpty()) {
                subjectId to lessons
            } else {
                val subjectMatches = subjectTitleById[subjectId]?.contains(q, ignoreCase = true) == true
                val filteredLessons = if (subjectMatches) {
                    lessons
                } else {
                    lessons.filter { it.title.contains(q, ignoreCase = true) }
                }
                if (filteredLessons.isEmpty()) null else subjectId to filteredLessons
            }
        }
    }

    val totalCount = uiState.allLessons.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag("added_lessons_root")
    ) {
        // سربرگ جمع‌وجور: تیتر + شمارش کل در یک ردیف.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "فهرست همه درس‌ها",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        brush = Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                            )
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = BidiFormatter.toPersianDigits(totalCount.toString()),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "درس",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // چیپ‌های فیلتر دسته‌بندی دروس
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedCategory == "ALL",
                onClick = { selectedCategory = "ALL" },
                leadingIcon = {
                    Icon(
                        imageVector = CalmSvgIcons.CategoryAllGrid,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text(text = "همهٔ دسته‌ها", maxLines = 1, softWrap = false) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
            SubjectGroup.entries.forEach { group ->
                FilterChip(
                    selected = selectedCategory == group.name,
                    onClick = { selectedCategory = group.name },
                    leadingIcon = {
                        Icon(
                            imageVector = CalmSvgIcons.forCategory(group),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(text = group.shortLabel, maxLines = 1, softWrap = false) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = {
                Text(
                    text = "جستجو در عنوان درس یا موضوع…",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("added_lessons_search")
        )

        if (grouped.isEmpty()) {
            Text(
                text = if (totalCount == 0) "هنوز درسی بارگذاری نشده است." else "درسی با این جستجو پیدا نشد.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 16.dp)
            )
        } else {
            val subjectDotColors = mutableMapOf<String, Color>()
            for ((subjectId) in grouped) {
                subjectDotColors[subjectId] = resolveDynamicAccent(
                    SubjectCatalog.getSubjectById(subjectId).color
                )
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                grouped.forEach { (subjectId, lessons) ->
                    val subjectTitle = subjectTitleById[subjectId] ?: subjectId
                    val subjectDotColor = subjectDotColors[subjectId]
                        ?: SubjectCatalog.getSubjectById(subjectId).color
                    val isCollapsed = subjectId in collapsedSubjectIds && query.isBlank()

                    item(key = "header-$subjectId") {
                        val headerBrush = remember(subjectDotColor) {
                            Brush.horizontalGradient(
                                listOf(
                                    subjectDotColor.copy(alpha = 0.20f),
                                    subjectDotColor.copy(alpha = 0.05f),
                                    subjectDotColor.copy(alpha = 0.12f)
                                )
                            )
                        }
                        val formattedHeaderTitle = remember(subjectTitle, lessons.size) {
                            BidiFormatter.formatMixedPersianText("$subjectTitle (${lessons.size} درس)")
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp, bottom = 4.dp)
                                .padding(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = formattedHeaderTitle,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (true) {
                        items(lessons, key = { it.id }) { lesson ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("added_lesson_${lesson.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onOpenLesson(lesson.id) }
                                        .padding(vertical = 12.dp, horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(subjectDotColor)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = lesson.title,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = gradeCaption(lesson.grade),
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    thickness = 0.5.dp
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
private fun AddedLessonsScreenMinimal(
    uiState: KonkoorUiState,
    onOpenLesson: (String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("ALL") }
    var collapsedSubjectIds by rememberSaveable { mutableStateOf(setOf<String>()) }

    val subjectTitleById = remember(uiState.subjects) {
        uiState.subjects.associate { it.id to it.title }
    }
    val subjectOrderById = remember(uiState.subjects) {
        uiState.subjects.mapIndexed { idx, s -> s.id to idx }.toMap()
    }

    // استفاده از اندیس ازپیش‌مرتب‌شده برای سرعت فوری
    val baseGrouped: List<Pair<String, List<ZeroLesson>>> = remember(uiState.allLessons) {
        if (FlashcardAndQuizBank.isGlobalCatalog(uiState.allLessons)) {
            FlashcardAndQuizBank.lessonsBySubjectSorted.entries
                .map { it.key to it.value }
                .sortedWith(
                    compareBy<Pair<String, List<ZeroLesson>>> { subjectGroupOf(it.first).ordinal }
                        .thenBy { subjectOrderById[it.first] ?: 999 }
                )
        } else {
            uiState.allLessons.groupBy { it.normalizedSubjectId() }
                .toList()
                .sortedWith(
                    compareBy<Pair<String, List<ZeroLesson>>> { subjectGroupOf(it.first).ordinal }
                        .thenBy { subjectOrderById[it.first] ?: 999 }
                )
        }
    }

    val grouped: List<Pair<String, List<ZeroLesson>>> = remember(baseGrouped, query, selectedCategory) {
        val q = query.trim()
        baseGrouped.mapNotNull { (subjectId, lessons) ->
            val matchesCategory = when (selectedCategory) {
                "ALL" -> true
                SubjectGroup.FINAL_EXAM.name -> isFinalExamSubject(subjectId)
                else -> subjectGroupOf(subjectId).name == selectedCategory
            }
            if (!matchesCategory) {
                return@mapNotNull null
            }
            if (q.isEmpty()) {
                subjectId to lessons
            } else {
                val subjectMatches = subjectTitleById[subjectId]?.contains(q, ignoreCase = true) == true
                val filteredLessons = if (subjectMatches) {
                    lessons
                } else {
                    lessons.filter { it.title.contains(q, ignoreCase = true) }
                }
                if (filteredLessons.isEmpty()) null else subjectId to filteredLessons
            }
        }
    }

    val totalCount = uiState.allLessons.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag("added_lessons_root")
    ) {
        // سربرگ جمع‌وجور: تیتر + شمارش کل در یک ردیف.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (com.example.ui.calm.LocalMinimalHostTitle.current != null) Spacer(Modifier.weight(1f)) else Text(
                text = "فهرست همه درس‌ها",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = BidiFormatter.toPersianDigits(totalCount.toString()) + " درس",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // چیپ‌های فیلتر دسته‌بندی دروس
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedCategory == "ALL",
                onClick = { selectedCategory = "ALL" },
                leadingIcon = {
                    Icon(
                        imageVector = CalmSvgIcons.CategoryAllGrid,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text(text = "همهٔ دسته‌ها", maxLines = 1, softWrap = false) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
            SubjectGroup.entries.forEach { group ->
                FilterChip(
                    selected = selectedCategory == group.name,
                    onClick = { selectedCategory = group.name },
                    leadingIcon = {
                        Icon(
                            imageVector = CalmSvgIcons.forCategory(group),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(text = group.shortLabel, maxLines = 1, softWrap = false) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = {
                Text(
                    text = "جستجو در عنوان درس یا موضوع…",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("added_lessons_search")
        )

        if (grouped.isEmpty()) {
            Text(
                text = if (totalCount == 0) "هنوز درسی بارگذاری نشده است." else "درسی با این جستجو پیدا نشد.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 16.dp)
            )
        } else {
            val subjectDotColors = mutableMapOf<String, Color>()
            val minimalDot = MaterialTheme.colorScheme.primary
            for ((subjectId) in grouped) {
                subjectDotColors[subjectId] = minimalDot
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                grouped.forEach { (subjectId, lessons) ->
                    val subjectTitle = subjectTitleById[subjectId] ?: subjectId
                    val subjectDotColor = subjectDotColors[subjectId]
                        ?: SubjectCatalog.getSubjectById(subjectId).color
                    val isCollapsed = subjectId in collapsedSubjectIds && query.isBlank()

                    item(key = "header-$subjectId") {
                        val formattedHeaderTitle = remember(subjectTitle, lessons.size) {
                            BidiFormatter.formatMixedPersianText("$subjectTitle (${lessons.size} درس)")
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 24.dp, bottom = 4.dp)
                                .padding(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = formattedHeaderTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (true) {
                        items(lessons, key = { it.id }) { lesson ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("added_lesson_${lesson.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onOpenLesson(lesson.id) }
                                        .padding(vertical = 12.dp, horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(subjectDotColor)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = lesson.title,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = gradeCaption(lesson.grade),
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    thickness = 1.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
