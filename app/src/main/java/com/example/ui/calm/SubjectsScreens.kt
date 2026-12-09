package com.example.ui.calm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import com.example.ui.calm.art.sharedArt
import com.example.ui.calm.art.subjectArtKey
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.draw.shadow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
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
import androidx.compose.foundation.border

/**
 * فهرست دسته‌بندی‌شده و مدرن دروس با آیکون و رنگ اختصاصی هر درس — بدون پنجرهٔ بازشو.
 */
@Composable
fun SubjectsScreen(uiState: KonkoorUiState, nav: CalmNavigator) {
    if (com.example.ui.theme.isMinimalUi()) SubjectsScreenMinimal(uiState = uiState, nav = nav) else SubjectsScreenClassic(uiState = uiState, nav = nav)
}

@Composable
private fun SubjectsScreenClassic(uiState: KonkoorUiState, nav: CalmNavigator) {
    val allSummaries = remember(uiState.subjects, uiState.allLessons, uiState.lessonProgressMap) {
        buildSubjectSummaries(uiState.subjects, uiState.allLessons, uiState.lessonProgressMap)
    }
    // فرهنگیان فقط یک جا دارد: کارت برجستهٔ بالای همین صفحه (نه در فهرست گروه‌ها).
    val farhangianSummary = remember(allSummaries) { allSummaries.firstOrNull { it.meta.id == "farhangian" } }
    val summaries = remember(allSummaries) { allSummaries.filter { it.meta.id != "farhangian" } }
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

    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
    val columns = if (maxWidth >= 680.dp) 2 else 1
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("calm_subjects_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            ScreenTitle(
                title = "دروس",
                subtitle = "دهم تا دوازدهم انسانی · کنکور ۱۴۰۶ و نهایی"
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

        // ── فرهنگیان (جایگاه اصلی و برجسته) + «پایه‌های لازم» ──
        if (cleanQuery.isEmpty()) {
            farhangianSummary?.let { fs ->
                item(key = "farhangian_hero") {
                    FarhangianHeroCard(fs, onClick = { nav.push(Route.Subject(fs.meta.id)) })
                }
            }
            item(key = "foundations_entry") {
                FoundationsEntryCard(uiState, onClick = { nav.push(Route.Foundations) })
            }
        }

        // v7-ui: ردیف تراشه‌های گروه حذف شد (تکرار همان سرگروه‌های پایین فهرست و بریده‌شدن لبهٔ صفحه).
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
                                text = cleanLessonTitle(lesson.title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "$subjectTitle • ${gradeCaption(lesson.grade)} • ${faDigits(lesson.estimatedMinutes.coerceAtLeast(5))} دقیقه",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3,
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
                subjectRows(dedicatedFinal, columns, "final_ded_") { s -> nav.push(Route.Subject(s.meta.id)) }
            }

            if (sharedFinal.isNotEmpty()) {
                item(key = "g_final_shared") {
                    CategorySectionHeader(
                        title = "دروس دارای امتحان نهایی (${faDigits(sharedFinal.size)})",
                        icon = CalmSvgIcons.CategoryGeneral,
                        accent = CalmSvgIcons.colorForCategory(SubjectGroup.GENERAL)
                    )
                }
                subjectRows(sharedFinal, columns, "final_sh_") { s -> nav.push(Route.Subject(s.meta.id)) }
            }
        } else {
            // درس‌های بدون کنکور و بدون نهایی رسمی (نگارش، رسانه، دفاعی، روش مطالعه…) زیر سرگروه جدای «اختیاری» در انتها
            val optionalOnly = filteredSummaries.filter { it.group != SubjectGroup.FARHANGIAN && subjectStudyBadge(it.meta.id) == StudyBadge.OPTIONAL && it.group == SubjectGroup.FINAL_EXAM }
            val optionalIds = optionalOnly.mapTo(HashSet()) { it.meta.id }
            SubjectGroup.entries.forEach { group ->
                val inGroup = byGroup[group].orEmpty().filter { it.meta.id !in optionalIds }
                if (inGroup.isNotEmpty()) {
                    item(key = "g_${group.name}") {
                        CategorySectionHeader(
                            title = "${group.title} (${faDigits(inGroup.size)})",
                            icon = CalmSvgIcons.forCategory(group),
                            accent = CalmSvgIcons.colorForCategory(group)
                        )
                    }
                    subjectRows(inGroup, columns, "") { s -> nav.push(Route.Subject(s.meta.id)) }
                }
            }
            if (optionalOnly.isNotEmpty()) {
                item(key = "g_optional_only") {
                    CategorySectionHeader(
                        title = "دروس اختیاری (${faDigits(optionalOnly.size)})",
                        subtitle = "نه در کنکور ۱۴۰۶ و نه در امتحان نهایی رشتهٔ انسانی؛ برای مطالعهٔ آزاد",
                        icon = CalmSvgIcons.forCategory(SubjectGroup.FOUNDATION),
                        accent = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                subjectRows(optionalOnly, columns, "opt_") { s -> nav.push(Route.Subject(s.meta.id)) }
            }
        }

        if (summaries.isEmpty()) {
            item { QuietNote("در حال آماده کردن درس‌ها…") }
        } else if (filteredSummaries.isEmpty() && matchingLessons.isEmpty()) {
            item { EmptyStateView("درسی یا مبحثی با این عبارت پیدا نشد.", art = { m -> com.example.ui.calm.art.EmptySearchArt(m) }) }
        }

        // ── کتابخانهٔ اختیاری (تنها ورودی؛ پایین تب دروس) ──
        if (cleanQuery.isEmpty()) {
            item(key = "optional_library_entry") {
                OptionalLibraryEntryRow(onClick = { nav.push(Route.OptionalLibrary(null)) })
            }
        }
    }
    }
}

@Composable
private fun SubjectsScreenMinimal(uiState: KonkoorUiState, nav: CalmNavigator) {
    val allSummaries = remember(uiState.subjects, uiState.allLessons, uiState.lessonProgressMap) {
        buildSubjectSummaries(uiState.subjects, uiState.allLessons, uiState.lessonProgressMap)
    }
    // فرهنگیان فقط یک جا دارد: کارت برجستهٔ بالای همین صفحه (نه در فهرست گروه‌ها).
    val farhangianSummary = remember(allSummaries) { allSummaries.firstOrNull { it.meta.id == "farhangian" } }
    val summaries = remember(allSummaries) { allSummaries.filter { it.meta.id != "farhangian" } }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedGroupFilter by rememberSaveable { mutableStateOf("ALL") }
    // ui-declutter: «دروس اختیاری» و «کتابخانهٔ اختیاری» زیر یک بخش تاشوی «بیشتر» (هنگام جستجو باز)
    var moreOpen by rememberSaveable { mutableStateOf(false) }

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

    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
    val columns = if (maxWidth >= 680.dp) 2 else 1
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("calm_subjects_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            ScreenTitle(
                title = "دروس",
                subtitle = "دهم تا دوازدهم انسانی · کنکور ۱۴۰۶ و نهایی"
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

        // ── فرهنگیان (جایگاه اصلی و برجسته) + «پایه‌های لازم» ──
        if (cleanQuery.isEmpty()) {
            farhangianSummary?.let { fs ->
                item(key = "farhangian_hero") {
                    FarhangianHeroCard(fs, onClick = { nav.push(Route.Subject(fs.meta.id)) })
                }
            }
            item(key = "foundations_entry") {
                FoundationsEntryCard(uiState, onClick = { nav.push(Route.Foundations) })
            }
        }

        // v7-ui: ردیف تراشه‌های گروه حذف شد (تکرار همان سرگروه‌های پایین فهرست و بریده‌شدن لبهٔ صفحه).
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
                                text = cleanLessonTitle(lesson.title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "$subjectTitle • ${gradeCaption(lesson.grade)} • ${faDigits(lesson.estimatedMinutes.coerceAtLeast(5))} دقیقه",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3,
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
                subjectRowsMinimal(dedicatedFinal, columns, "final_ded_") { s -> nav.push(Route.Subject(s.meta.id)) }
            }

            if (sharedFinal.isNotEmpty()) {
                item(key = "g_final_shared") {
                    CategorySectionHeader(
                        title = "دروس دارای امتحان نهایی (${faDigits(sharedFinal.size)})",
                        icon = CalmSvgIcons.CategoryGeneral,
                        accent = CalmSvgIcons.colorForCategory(SubjectGroup.GENERAL)
                    )
                }
                subjectRowsMinimal(sharedFinal, columns, "final_sh_") { s -> nav.push(Route.Subject(s.meta.id)) }
            }
        } else {
            // درس‌های بدون کنکور و بدون نهایی رسمی (نگارش، رسانه، دفاعی، روش مطالعه…) زیر سرگروه جدای «اختیاری» در انتها
            val optionalOnly = filteredSummaries.filter { it.group != SubjectGroup.FARHANGIAN && subjectStudyBadge(it.meta.id) == StudyBadge.OPTIONAL && it.group == SubjectGroup.FINAL_EXAM }
            val optionalIds = optionalOnly.mapTo(HashSet()) { it.meta.id }
            SubjectGroup.entries.forEach { group ->
                val inGroup = byGroup[group].orEmpty().filter { it.meta.id !in optionalIds }
                if (inGroup.isNotEmpty()) {
                    item(key = "g_${group.name}") {
                        CategorySectionHeader(
                            title = "${group.title} (${faDigits(inGroup.size)})",
                            icon = CalmSvgIcons.forCategory(group),
                            accent = CalmSvgIcons.colorForCategory(group)
                        )
                    }
                    subjectRowsMinimal(inGroup, columns, "") { s -> nav.push(Route.Subject(s.meta.id)) }
                }
            }
            val showOptional = cleanQuery.isNotEmpty() || moreOpen
            if (cleanQuery.isEmpty()) {
                item(key = "subjects_more_toggle") {
                    MinimalMoreToggle(
                        expanded = moreOpen,
                        onToggle = { moreOpen = !moreOpen },
                        summary = listOfNotNull(
                            if (optionalOnly.isNotEmpty()) "دروس اختیاری (${faDigits(optionalOnly.size)})" else null,
                            com.example.data.catalog.OptionalLibrary1406.TITLE
                        ).joinToString("، "),
                        tag = "subjects_more_toggle"
                    )
                }
            }
            if (optionalOnly.isNotEmpty() && showOptional) {
                item(key = "g_optional_only") {
                    CategorySectionHeader(
                        title = "دروس اختیاری (${faDigits(optionalOnly.size)})",
                        subtitle = "نه در کنکور ۱۴۰۶ و نه در امتحان نهایی رشتهٔ انسانی؛ برای مطالعهٔ آزاد",
                        icon = CalmSvgIcons.forCategory(SubjectGroup.FOUNDATION),
                        accent = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                subjectRowsMinimal(optionalOnly, columns, "opt_") { s -> nav.push(Route.Subject(s.meta.id)) }
            }
        }

        if (summaries.isEmpty()) {
            item { QuietNote("در حال آماده کردن درس‌ها…") }
        } else if (filteredSummaries.isEmpty() && matchingLessons.isEmpty()) {
            item { EmptyStateView("درسی یا مبحثی با این عبارت پیدا نشد.", art = { m -> com.example.ui.calm.art.EmptySearchArt(m) }) }
        }

        // ── کتابخانهٔ اختیاری (تنها ورودی؛ پایین تب دروس) ──
        if (cleanQuery.isEmpty() && (moreOpen || selectedGroupFilter == SubjectGroup.FINAL_EXAM.name)) {
            item(key = "optional_library_entry") {
                OptionalLibraryEntryRow(onClick = { nav.push(Route.OptionalLibrary(null)) })
            }
        }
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
    if (com.example.ui.theme.isMinimalUi()) CategorySectionHeaderMinimal(title = title, subtitle = subtitle, icon = icon, accent = accent, modifier = modifier) else CategorySectionHeaderClassic(title = title, subtitle = subtitle, icon = icon, accent = accent, modifier = modifier)
}

@Composable
private fun CategorySectionHeaderClassic(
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
                maxLines = 3,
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
private fun CategorySectionHeaderMinimal(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = ScreenPadding, top = 32.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // مینیمال گرم: کاشی آیکون کوچک با زمینهٔ کم‌رنگ رنگ گروه.
        SvgIconBox(icon = icon, tint = accent, size = 30.dp, iconSize = 16.dp)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 3,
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
    onOpenSubject: () -> Unit,
    modifier: Modifier = Modifier,
    hPad: androidx.compose.ui.unit.Dp = ScreenPadding
) {
    // v7 فوق‌گرافیکی ۲: کارت مصوّر با تصویر متحرک همان درس، موج رنگی و حلقهٔ پیشرفت.
    com.example.ui.calm.art.IllustratedSubjectCard(
        subjectId = summary.meta.id,
        title = summary.meta.shortTitle,
        caption = if (summary.done > 0) "${faDigits(summary.done)} از ${faDigits(summary.total)} درس خوانده شده"
            else "${faDigits(summary.chapters.size)} فصل • ${faDigits(summary.total)} درس",
        fraction = summary.fraction,
        accent = summary.meta.color,
        onClick = onOpenSubject,
        badge = studyBadgesText(subjectStudyBadges(summary.meta.id)),
        modifier = modifier
            .prefetchSubjectOnPress(summary.meta.id)
            .padding(horizontal = hPad, vertical = 6.dp)
            .testTag("subject_card_${summary.meta.id}")
    )
}

/** در تبلت/افقی کارت‌های درس دوستونه چیده می‌شوند (هر ردیف دو کارت). */
private fun androidx.compose.foundation.lazy.LazyListScope.subjectRows(
    list: List<SubjectSummary>,
    columns: Int,
    keyPrefix: String,
    onOpen: (SubjectSummary) -> Unit
) {
    if (columns <= 1) {
        items(list, key = { keyPrefix + it.meta.id }) { s ->
            PrefetchSubjectWhenVisible(s.meta.id)
            SubjectDirectoryRow(s, onOpenSubject = { onOpen(s) })
        }
    } else {
        val rows = list.chunked(columns)
        items(rows, key = { r -> keyPrefix + r.joinToString("+") { it.meta.id } }) { r ->
            Row(Modifier.fillMaxWidth().padding(horizontal = ScreenPadding / 2)) {
                r.forEach { s ->
                    PrefetchSubjectWhenVisible(s.meta.id)
                    Box(Modifier.weight(1f)) {
                        SubjectDirectoryRow(s, onOpenSubject = { onOpen(s) }, hPad = ScreenPadding / 2)
                    }
                }
                repeat(columns - r.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/**
 * ui-declutter (فقط مینیمال): هر گروه درس یک کارت با ردیف‌های ساده (جلد کوچک + نام + یک خط توضیح + درصد).
 * همان اطلاعات کارت مصوّر: نام، فصل/درس یا تعداد خوانده‌شده، نشان کنکور/سوابق و درصد پیشرفت.
 * نوار پیشرفت جدا حذف شد چون همان درصد کنارش آمده است.
 */
private fun androidx.compose.foundation.lazy.LazyListScope.subjectRowsMinimal(
    list: List<SubjectSummary>,
    @Suppress("UNUSED_PARAMETER") columns: Int,
    keyPrefix: String,
    onOpen: (SubjectSummary) -> Unit
) {
    if (list.isEmpty()) return
    item(key = keyPrefix + "group_" + list.joinToString("+") { it.meta.id }) {
        GroupCard {
            list.forEachIndexed { i, s ->
                PrefetchSubjectWhenVisible(s.meta.id)
                SubjectListRowMinimal(s, onOpenSubject = { onOpen(s) })
                if (i < list.lastIndex) GroupDivider(inset = 68.dp)
            }
        }
    }
}

@Composable
private fun SubjectListRowMinimal(summary: SubjectSummary, onOpenSubject: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val tint = warmAccent(summary.meta.color)
    val showArt = warmArtOn()
    val caption = if (summary.done > 0) "${faDigits(summary.done)} از ${faDigits(summary.total)} درس خوانده شده"
        else "${faDigits(summary.chapters.size)} فصل • ${faDigits(summary.total)} درس"
    val badge = studyBadgesText(subjectStudyBadges(summary.meta.id))
    Row(
        Modifier
            .fillMaxWidth()
            .prefetchSubjectOnPress(summary.meta.id)
            .clickable { onOpenSubject() }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("subject_card_${summary.meta.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(warmTint(tint)),
            contentAlignment = Alignment.Center
        ) {
            if (showArt) {
                WarmSubjectThumb(summary.meta.id, width = 24.dp, modifier = Modifier.testTag("subject_cover_${summary.meta.id}"))
            } else {
                Icon(CalmSvgIcons.forSubject(summary.meta.id), contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                summary.meta.shortTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = c.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                caption,
                style = MaterialTheme.typography.bodySmall,
                color = c.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (badge.isNotBlank()) {
                Text(
                    badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = tint,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            "${faDigits((summary.fraction.coerceIn(0f, 1f) * 100).toInt())}٪",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = tint
        )
    }
}

/**
 * صفحهٔ یک درس (سطح ۱ سلسله‌مراتب): خلاصهٔ پیشرفت، حفظی‌ها و ابزارهای درس،
 * سپس «کتاب‌ها» به تفکیک دوره (پیش‌نیاز / ابتدایی / متوسطهٔ اول / متوسطهٔ دوم).
 * درس ← کتاب/پایه ← فصل ← درس
 */
@Composable
fun SubjectDetailScreen(subjectId: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    if (com.example.ui.theme.isMinimalUi()) SubjectDetailScreenMinimal(subjectId = subjectId, uiState = uiState, nav = nav) else SubjectDetailScreenClassic(subjectId = subjectId, uiState = uiState, nav = nav)
}

@Composable
private fun SubjectDetailScreenClassic(subjectId: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    // fast-startup: تا فهرست کامل آماده نیست، فقط همین درس روی Dispatchers.Default ساخته می‌شود (کش‌شده).
    val source = rememberSubjectLessonsSource(subjectId, uiState.allLessons)
    val loadingLessons = isSubjectLoading(subjectId, source)
    val lessons = remember(subjectId, source) { subjectLessonsInOrder(subjectId, source) }
    val books = remember(subjectId, lessons) { buildBooks(subjectId, lessons, cacheable = FlashcardAndQuizBank.isGlobalCatalog(source)) }
    // «پایه از صفر» همیشه اول (کتاب SUB_ZERO یا درس‌های علامت‌خورده)، بعد کتاب‌های دهم/یازدهم/دوازدهم.
    val zeroLessons = remember(lessons) { lessons.filter { it.isFromZeroFoundation() } }
    val bookList = remember(books) {
        books.filter { b -> b.grade != com.example.data.curriculum.Grade.SUB_ZERO && b.lessons.any { !it.isFromZeroFoundation() } }
    }
    val progress = uiState.lessonProgressMap
    val done = remember(lessons, progress) { lessons.count { progress[it.id]?.isCompleted == true } }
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

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("subject_detail_screen_$subjectId"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item(key = "hdr", contentType = "hdr") {
            com.example.ui.calm.art.IllustratedHero(
                title = meta.shortTitle,
                subtitle = meta.title.takeIf { it != meta.shortTitle },
                eyebrow = studyBadgesText(subjectStudyBadges(subjectId)),
                accent = meta.color,
                onBack = { nav.pop() },
                tag = "subject_hero_$subjectId",
                artSize = 128.dp,
                artModifier = Modifier.sharedArt(subjectArtKey(subjectId)),
                modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 12.dp, bottom = 4.dp),
                motifSubjectId = subjectId,
        art = { m -> com.example.ui.calm.art.SubjectIllustration(subjectId, m) },
                footer = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "${faDigits(done)} از ${faDigits(lessons.size)} درس خوانده شده",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(Modifier.height(8.dp))
                            com.example.ui.calm.art.HeroBar(fraction)
                        }
                        Spacer(Modifier.width(14.dp))
                        com.example.ui.calm.art.HeroRing(fraction, size = 56.dp, stroke = 5.dp, label = "${faDigits((fraction * 100).toInt())}٪")
                    }
                }
            )
            Breadcrumbs(listOf(Crumb("دروس") { nav.goToSubjectsRoot() }, Crumb(meta.shortTitle, null)))
        }
        if (lessons.size > 8) {
            item(key = "search", contentType = "search") {
                ModernSearchField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "جستجو در درس‌های ${meta.shortTitle}…",
                    modifier = Modifier
                        .padding(start = ScreenPadding, end = ScreenPadding, top = Gap.m)
                        .testTag("subject_detail_search")
                )
            }
        }
        if (cleanQuery.isNotEmpty()) {
            item(key = "res_h") { SectionHeader("نتیجه‌ها (${faDigits(matches.size)})") }
            if (matches.isEmpty()) {
                item(key = "res_empty") { EmptyStateView("درسی با این عبارت پیدا نشد.", art = { m -> com.example.ui.calm.art.EmptySearchArt(m) }) }
            } else {
                lessonItems(matches, uiState, nav, meta.color)
            }
            return@LazyColumn
        }
        if (loadingLessons) {
            item(key = "subject_loading", contentType = "loading") { CatalogLoadingSkeleton() }
            return@LazyColumn
        }
        item(key = "subject_memorizables", contentType = "memo_entry") {
            SubjectMemorizablesCard(
                subjectId = subjectId,
                lessons = lessons,
                nav = nav
            )
        }
        // ── ۱) پایه از صفر ──
        if (zeroLessons.isNotEmpty()) {
            val zeroDone = zeroLessons.count { progress[it.id]?.isCompleted == true }
            item(key = "zero_h", contentType = "section") {
                FromZeroPathBanner(
                    done = zeroDone,
                    total = zeroLessons.size,
                    rawColor = meta.color,
                    modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 16.dp, bottom = Gap.s)
                )
            }
            lessonItems(zeroLessons, uiState, nav, meta.color, keyPrefix = "zero_")
        }
        // ── ۲) کتاب‌ها ──
        if (bookList.size == 1) {
            val only = bookList.first()
            item(key = "single_h", contentType = "section") {
                // v8: هویت بصری کتاب — جلد اختصاصی همان کتاب کنار عنوانش
                BookFeatureCard(
                    subjectId = subjectId,
                    book = only,
                    done = remember(only.key, progress) { only.lessons.count { !it.isFromZeroFoundation() && progress[it.id]?.isCompleted == true } },
                    total = remember(only.key) { only.lessons.count { !it.isFromZeroFoundation() } },
                    onClick = { nav.push(Route.Book(subjectId, only.key)) },
                    modifier = Modifier
                        .padding(start = ScreenPadding, end = ScreenPadding, top = 16.dp)
                        .testTag("book_${subjectId}_${only.key}")
                )
                SectionHeader("درس‌های کتاب")
                StudyBadgePills(bookStudyBadges(subjectId, only.grade), Modifier.padding(horizontal = ScreenPadding))
            }
            bookLessonItems(only, uiState, nav, meta.color)
        } else if (bookList.isNotEmpty()) {
            item(key = "books_h", contentType = "section") { SectionHeader("کتاب‌ها") }
            item(key = "books_g", contentType = "books") {
                // v8: قفسهٔ کتاب — هر کتاب جلد دست‌ساز و اختصاصی خودش را دارد (ایستا، بدون انیمیشن در فهرست)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = ScreenPadding - 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    bookList.forEach { b ->
                        val bLessons = remember(b.key) { b.lessons.filterNot { it.isFromZeroFoundation() } }
                        val bDone = remember(b.key, progress) { bLessons.count { progress[it.id]?.isCompleted == true } }
                        BookShelfCard(
                            subjectId = subjectId,
                            book = b,
                            done = bDone,
                            total = bLessons.size,
                            badge = studyBadgesText(bookStudyBadges(subjectId, b.grade)),
                            onClick = { nav.push(Route.Book(subjectId, b.key)) },
                            modifier = Modifier.testTag("book_${subjectId}_${b.key}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectDetailScreenMinimal(subjectId: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    // fast-startup: تا فهرست کامل آماده نیست، فقط همین درس روی Dispatchers.Default ساخته می‌شود (کش‌شده).
    val source = rememberSubjectLessonsSource(subjectId, uiState.allLessons)
    val loadingLessons = isSubjectLoading(subjectId, source)
    val lessons = remember(subjectId, source) { subjectLessonsInOrder(subjectId, source) }
    val books = remember(subjectId, lessons) { buildBooks(subjectId, lessons, cacheable = FlashcardAndQuizBank.isGlobalCatalog(source)) }
    // «پایه از صفر» همیشه اول (کتاب SUB_ZERO یا درس‌های علامت‌خورده)، بعد کتاب‌های دهم/یازدهم/دوازدهم.
    val zeroLessons = remember(lessons) { lessons.filter { it.isFromZeroFoundation() } }
    val bookList = remember(books) {
        books.filter { b -> b.grade != com.example.data.curriculum.Grade.SUB_ZERO && b.lessons.any { !it.isFromZeroFoundation() } }
    }
    val progress = uiState.lessonProgressMap
    val done = remember(lessons, progress) { lessons.count { progress[it.id]?.isCompleted == true } }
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

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("subject_detail_screen_$subjectId"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item(key = "hdr", contentType = "hdr") {
            com.example.ui.calm.art.IllustratedHero(
                title = meta.shortTitle,
                subtitle = meta.title.takeIf { it != meta.shortTitle },
                eyebrow = studyBadgesText(subjectStudyBadges(subjectId)),
                accent = meta.color,
                onBack = { nav.pop() },
                tag = "subject_hero_$subjectId",
                // مینیمال گرم: جلد کوچک کتاب همین درس داخل کاشی رنگی ملایم
                artSize = 104.dp,
                art = { m -> Box(m, contentAlignment = Alignment.Center) { WarmSubjectThumb(subjectId, width = 40.dp) } },
                modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 12.dp, bottom = 4.dp),
                footer = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "${faDigits(done)} از ${faDigits(lessons.size)} درس خوانده شده",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            com.example.ui.calm.art.HeroBar(fraction)
                        }
                        Spacer(Modifier.width(14.dp))
                        Text("${faDigits((fraction * 100).toInt())}٪", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            )
            Breadcrumbs(listOf(Crumb("دروس") { nav.goToSubjectsRoot() }, Crumb(meta.shortTitle, null)))
        }
        if (lessons.size > 8) {
            item(key = "search", contentType = "search") {
                ModernSearchField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "جستجو در درس‌های ${meta.shortTitle}…",
                    modifier = Modifier
                        .padding(start = ScreenPadding, end = ScreenPadding, top = Gap.m)
                        .testTag("subject_detail_search")
                )
            }
        }
        if (cleanQuery.isNotEmpty()) {
            item(key = "res_h") { SectionHeader("نتیجه‌ها (${faDigits(matches.size)})") }
            if (matches.isEmpty()) {
                item(key = "res_empty") { EmptyStateView("درسی با این عبارت پیدا نشد.", art = { m -> com.example.ui.calm.art.EmptySearchArt(m) }) }
            } else {
                lessonItems(matches, uiState, nav, meta.color)
            }
            return@LazyColumn
        }
        if (loadingLessons) {
            item(key = "subject_loading", contentType = "loading") { CatalogLoadingSkeleton() }
            return@LazyColumn
        }
        item(key = "subject_memorizables", contentType = "memo_entry") {
            SubjectMemorizablesCard(
                subjectId = subjectId,
                lessons = lessons,
                nav = nav
            )
        }
        // ── ۱) پایه از صفر ──
        if (zeroLessons.isNotEmpty()) {
            val zeroDone = zeroLessons.count { progress[it.id]?.isCompleted == true }
            item(key = "zero_h", contentType = "section") {
                FromZeroPathBanner(
                    done = zeroDone,
                    total = zeroLessons.size,
                    rawColor = meta.color,
                    modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 16.dp, bottom = Gap.s)
                )
            }
            lessonItems(zeroLessons, uiState, nav, meta.color, keyPrefix = "zero_")
        }
        // ── ۲) کتاب‌ها ──
        if (bookList.size == 1) {
            val only = bookList.first()
            item(key = "single_h", contentType = "section") {
                // v8: هویت بصری کتاب — جلد اختصاصی همان کتاب کنار عنوانش
                BookFeatureCard(
                    subjectId = subjectId,
                    book = only,
                    done = remember(only.key, progress) { only.lessons.count { !it.isFromZeroFoundation() && progress[it.id]?.isCompleted == true } },
                    total = remember(only.key) { only.lessons.count { !it.isFromZeroFoundation() } },
                    onClick = { nav.push(Route.Book(subjectId, only.key)) },
                    modifier = Modifier
                        .padding(start = ScreenPadding, end = ScreenPadding, top = 16.dp)
                        .testTag("book_${subjectId}_${only.key}")
                )
                SectionHeader("درس‌های کتاب")
                StudyBadgePills(bookStudyBadges(subjectId, only.grade), Modifier.padding(horizontal = ScreenPadding))
            }
            bookLessonItems(only, uiState, nav, meta.color)
        } else if (bookList.isNotEmpty()) {
            item(key = "books_h", contentType = "section") { SectionHeader("کتاب‌ها") }
            item(key = "books_g", contentType = "books") {
                // v8: قفسهٔ کتاب — هر کتاب جلد دست‌ساز و اختصاصی خودش را دارد (ایستا، بدون انیمیشن در فهرست)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = ScreenPadding - 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    bookList.forEach { b ->
                        val bLessons = remember(b.key) { b.lessons.filterNot { it.isFromZeroFoundation() } }
                        val bDone = remember(b.key, progress) { bLessons.count { progress[it.id]?.isCompleted == true } }
                        BookShelfCard(
                            subjectId = subjectId,
                            book = b,
                            done = bDone,
                            total = bLessons.size,
                            badge = studyBadgesText(bookStudyBadges(subjectId, b.grade)),
                            onClick = { nav.push(Route.Book(subjectId, b.key)) },
                            modifier = Modifier.testTag("book_${subjectId}_${b.key}")
                        )
                    }
                }
            }
        }
    }
}

/** عدد پایه روی جلد: «۱۰»، «۱۱»، «۱۲» یا «۰» برای پایه از صفر. */
private fun gradeNumeral(grade: com.example.data.curriculum.Grade): String =
    if (grade == com.example.data.curriculum.Grade.SUB_ZERO) "۰" else faDigits(grade.number)

/** یک جلد در قفسهٔ کتاب‌های درس: جلد مصوّر + عنوان + چاپ + پیشرفت. */
@Composable
private fun BookShelfCard(
    subjectId: String,
    book: BookGroup,
    done: Int,
    total: Int,
    badge: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (com.example.ui.theme.isMinimalUi()) BookShelfCardMinimal(subjectId = subjectId, book = book, done = done, total = total, badge = badge, onClick = onClick, modifier = modifier) else BookShelfCardClassic(subjectId = subjectId, book = book, done = done, total = total, badge = badge, onClick = onClick, modifier = modifier)
}

@Composable
private fun BookShelfCardClassic(
    subjectId: String,
    book: BookGroup,
    done: Int,
    total: Int,
    badge: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    val spec = remember(subjectId, book.grade) { com.example.ui.calm.art.bookArtSpec(subjectId, book.grade) }
    val dark = c.background.red < 0.5f
    val accent = if (dark) androidx.compose.ui.graphics.lerp(spec.c2, Color.White, 0.25f) else spec.c1
    val coverShape = RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 16.dp, bottomEnd = 16.dp)
    Column(
        modifier
            .width(132.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(6.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(0.74f)
                .shadow(if (dark) 0.dp else 10.dp, coverShape, clip = false, ambientColor = spec.c0, spotColor = spec.c0)
                .clip(coverShape)
        ) {
            com.example.ui.calm.art.BookCover(subjectId, book.grade, Modifier.matchParentSize())
            Text(
                gradeNumeral(book.grade),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = Color.White,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(book.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(
            listOfNotNull(bookEditionLabel(book.grade), "${faDigits(total)} درس").joinToString(" · "),
            style = MaterialTheme.typography.labelSmall,
            color = c.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (!badge.isNullOrBlank()) {
            Text(badge, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.height(6.dp))
        ThinProgress(if (total == 0) 0f else done.toFloat() / total, height = 4.dp, barColor = accent)
    }
}

@Composable
private fun BookShelfCardMinimal(
    subjectId: String,
    book: BookGroup,
    done: Int,
    total: Int,
    badge: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    val spec = remember(subjectId, book.grade) { com.example.ui.calm.art.bookArtSpec(subjectId, book.grade) }
    val dark = c.background.red < 0.5f
    val accent = readableAccent(remember(subjectId) { com.example.data.curriculum.SubjectCatalog.getSubjectById(subjectId).color })
    val showArt = warmArtOn()
    // مینیمال گرم: جلد واقعی کتاب (ایستا، گوشهٔ نرم، سایهٔ بسیار ملایم)؛ با «نمایش تصاویر» خاموش، کادر رنگی ملایم با شمارهٔ پایه.
    val coverShape = MaterialTheme.shapes.medium
    Column(
        modifier
            .width(132.dp)
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .padding(6.dp)
    ) {
        if (showArt) {
            WarmBookThumb(subjectId, book.grade, width = 120.dp, corner = 12.dp)
        } else {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.74f)
                    .clip(coverShape)
                    .background(warmTint(accent)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    gradeNumeral(book.grade),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = accent
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(book.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = c.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(
            listOfNotNull(bookEditionLabel(book.grade), "${faDigits(total)} درس").joinToString(" · "),
            style = MaterialTheme.typography.labelSmall,
            color = c.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (!badge.isNullOrBlank()) {
            Text(badge, style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.height(6.dp))
        ThinProgress(if (total == 0) 0f else done.toFloat() / total, height = 5.dp, barColor = accent)
    }
}

/** کارت پهن تک‌کتاب (درس‌هایی که فقط یک کتاب دارند): جلد + عنوان + پیشرفت. */
@Composable
private fun BookFeatureCard(
    subjectId: String,
    book: BookGroup,
    done: Int,
    total: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (com.example.ui.theme.isMinimalUi()) BookFeatureCardMinimal(subjectId = subjectId, book = book, done = done, total = total, onClick = onClick, modifier = modifier) else BookFeatureCardClassic(subjectId = subjectId, book = book, done = done, total = total, onClick = onClick, modifier = modifier)
}

@Composable
private fun BookFeatureCardClassic(
    subjectId: String,
    book: BookGroup,
    done: Int,
    total: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    val spec = remember(subjectId, book.grade) { com.example.ui.calm.art.bookArtSpec(subjectId, book.grade) }
    val dark = c.background.red < 0.5f
    val accent = if (dark) androidx.compose.ui.graphics.lerp(spec.c2, Color.White, 0.25f) else spec.c1
    CalmCard(modifier = modifier, onClick = onClick, contentPadding = PaddingValues(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            com.example.ui.calm.art.BookCoverObject(subjectId, book.grade, width = 64.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(book.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = c.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text(
                    listOfNotNull(bookEditionLabel(book.grade), "${faDigits(done)} از ${faDigits(total)} درس").joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                ThinProgress(if (total == 0) 0f else done.toFloat() / total, height = 5.dp, barColor = accent)
            }
            Spacer(Modifier.width(6.dp))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = c.onSurfaceVariant.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun BookFeatureCardMinimal(
    subjectId: String,
    book: BookGroup,
    done: Int,
    total: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    val spec = remember(subjectId, book.grade) { com.example.ui.calm.art.bookArtSpec(subjectId, book.grade) }
    val dark = c.background.red < 0.5f
    val accent = readableAccent(remember(subjectId) { com.example.data.curriculum.SubjectCatalog.getSubjectById(subjectId).color })
    CalmCard(modifier = modifier, onClick = onClick, contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (warmArtOn()) {
                // مینیمال گرم: جلد کوچک همان کتاب داخل کاشی رنگی ملایم
                Box(
                    Modifier.size(width = 60.dp, height = 72.dp).clip(RoundedCornerShape(14.dp)).background(warmTint(accent)),
                    contentAlignment = Alignment.Center
                ) { WarmBookThumb(subjectId, book.grade, width = 40.dp) }
                Spacer(Modifier.width(14.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(book.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = c.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text(
                    listOfNotNull(bookEditionLabel(book.grade), "${faDigits(done)} از ${faDigits(total)} درس").joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                ThinProgress(if (total == 0) 0f else done.toFloat() / total, height = 5.dp, barColor = accent)
            }
            Spacer(Modifier.width(6.dp))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = c.onSurfaceVariant.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
        }
    }
}

/** سطح ۲: یک کتاب ← همهٔ درس‌ها (فصل‌ها فقط سرتیتر داخل فهرست‌اند؛ دیگر صفحهٔ جدا ندارند). */
@Composable
fun BookScreen(subjectId: String, bookKey: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val source = rememberSubjectLessonsSource(subjectId, uiState.allLessons)
    val book = remember(subjectId, bookKey, source) {
        val lessons = subjectLessonsInOrder(subjectId, source)
        buildBooks(subjectId, lessons, cacheable = FlashcardAndQuizBank.isGlobalCatalog(source)).firstOrNull { it.key == bookKey }
    }
    LazyColumn(modifier = Modifier.fillMaxSize().testTag("book_screen"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item(key = "hdr", contentType = "hdr") {
            if (book != null) {
                // v8: قاب اختصاصی کتاب — هنر دست‌ساز همان کتاب و پایه با حرکت ظریف حلقهٔ مشترک
                val progress = uiState.lessonProgressMap
                val bookLessons = remember(book.key) { book.lessons.filterNot { it.isFromZeroFoundation() } }
                val bDone = remember(book.key, progress) { bookLessons.count { progress[it.id]?.isCompleted == true } }
                val frac = if (bookLessons.isEmpty()) 0f else bDone.toFloat() / bookLessons.size
                com.example.ui.calm.art.BookHero(
                    subjectId = subjectId,
                    grade = book.grade,
                    eyebrow = meta.shortTitle,
                    title = book.title,
                    subtitle = listOfNotNull(bookEditionLabel(book.grade), "${faDigits(bookLessons.size)} درس").joinToString(" · "),
                    fraction = frac,
                    progressLabel = "${faDigits((frac * 100).toInt())}٪",
                    onBack = { nav.pop() },
                    modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 12.dp, bottom = 4.dp)
                )
            } else {
                BackHeader(title = meta.shortTitle, onBack = { nav.pop() })
            }
            Breadcrumbs(subjectCrumbs(nav, subjectId, meta.shortTitle) + Crumb(book?.title ?: "کتاب", null))
            book?.let { StudyBadgePills(bookStudyBadges(subjectId, it.grade), Modifier.padding(horizontal = ScreenPadding, vertical = 4.dp)) }
        }
        if (book == null) {
            if (isSubjectLoading(subjectId, source)) item(key = "book_loading") { CatalogLoadingSkeleton() }
            else item { QuietNote("این کتاب پیدا نشد.") }
            return@LazyColumn
        }
        bookLessonItems(book, uiState, nav, meta.color)
    }
}

/** فصل‌های قراردادی مثل «… کامل (درس ۱ تا ۱۲)» سرتیتر جدا نمی‌خواهند. */
private fun isSyntheticChapterTitle(t: String): Boolean = t.contains("کامل (درس") || t.isBlank()

/**
 * درس‌های یک کتاب با سرتیتر فصل‌ها. فقط درس‌های رسمی کتاب ۱۴۰۶ در مسیر اصلی می‌آیند؛ درس‌نامه‌های تکمیلی،
 * قدیمی‌تر و تکراری در بخش تاشوی «آرشیو / مطالب اضافه» پایین همان کتاب (هیچ درسی حذف نمی‌شود).
 */
private fun androidx.compose.foundation.lazy.LazyListScope.bookLessonItems(
    book: BookGroup,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    rawColor: Color
) {
    // درس‌های «پایه از صفر» در بخش جداگانهٔ بالای صفحهٔ درس آمده‌اند؛ اینجا تکرار نمی‌شوند.
    val nonZero = book.lessons.filterNot { l -> l.isFromZeroFoundation() }
    val (main, extra) = splitMainAndExtra(nonZero)
    val mainIds = main.mapTo(HashSet()) { it.id }
    val chapters = book.chapters
        .map { it to it.lessons.filter { l -> l.id in mainIds } }
        .filter { it.second.isNotEmpty() }
    val showHeaders = chapters.size > 1
    chapters.forEach { (ch, chLessons) ->
        if (showHeaders && !isSyntheticChapterTitle(ch.title)) {
            item(key = "bch_${book.key}_${ch.key}", contentType = "chapter") {
                ChapterHeaderChip(ch.title, rawColor)
            }
        }
        lessonItems(chLessons, uiState, nav, rawColor, keyPrefix = "b${book.key}_")
    }
    if (extra.isNotEmpty()) {
        item(key = "archive_${book.key}", contentType = "archive") {
            CollapsiblePartCard(
                part = LessonPart.NOTE,
                title = ARCHIVE_SECTION_TITLE,
                subtitle = archiveCaption(extra.size),
                key = "archive_${book.key}_${book.title}",
                tag = "book_archive_${book.key}",
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 14.dp)
            ) {
                val nextId = extra.firstOrNull { uiState.lessonProgressMap[it.id]?.isCompleted != true }?.id
                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    extra.forEachIndexed { i, l ->
                        LessonPathRow(
                            l = l,
                            number = i + 1,
                            isFirst = i == 0,
                            isLast = i == extra.lastIndex,
                            uiState = uiState,
                            nav = nav,
                            rawColor = rawColor,
                            nextId = nextId,
                            hPad = 0.dp
                        )
                    }
                }
            }
        }
    }
}

/** سرتیتر فصل: کپسول رنگی با خط راهنمای مسیر. */
@Composable
private fun ChapterHeaderChip(title: String, rawColor: Color) {
    if (com.example.ui.theme.isMinimalUi()) ChapterHeaderChipMinimal(title = title, rawColor = rawColor) else ChapterHeaderChipClassic(title = title, rawColor = rawColor)
}

@Composable
private fun ChapterHeaderChipClassic(title: String, rawColor: Color) {
    val accent = readableAccent(rawColor)
    Row(
        Modifier.fillMaxWidth().padding(start = ScreenPadding, end = ScreenPadding, top = 22.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(accent))
        Spacer(Modifier.width(10.dp))
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = accent,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ChapterHeaderChipMinimal(title: String, rawColor: Color) {
    val accent = readableAccent(rawColor)
    Row(
        Modifier.fillMaxWidth().padding(start = ScreenPadding, end = ScreenPadding, top = 22.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(width = 4.dp, height = 18.dp).clip(RoundedCornerShape(2.dp)).background(accent.copy(alpha = 0.8f)))
        Spacer(Modifier.width(8.dp))
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = accent,
            modifier = Modifier.weight(1f)
        )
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
    if (com.example.ui.theme.isMinimalUi()) SubjectViewModePillMinimal(label = label, selected = selected, accent = accent, onClick = onClick, modifier = modifier) else SubjectViewModePillClassic(label = label, selected = selected, accent = accent, onClick = onClick, modifier = modifier)
}

@Composable
private fun SubjectViewModePillClassic(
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
private fun SubjectViewModePillMinimal(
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
        shadowElevation = 0.dp,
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
    val source = rememberSubjectLessonsSource(subjectId, uiState.allLessons)
    val chapter = remember(subjectId, chapterKey, source) {
        val lessons = subjectLessonsInOrder(subjectId, source)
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
                subtitle = chapter?.let { bookEditionLabel(it.grade) },
                onBack = { nav.pop() }
            )
            Breadcrumbs(
                subjectCrumbs(nav, subjectId, meta.shortTitle) +
                    listOfNotNull(
                        chapter?.let { ch -> Crumb(bookTitleFor(subjectId, ch.grade)) { nav.goTo(Route.Book(subjectId, ch.grade.name)) } },
                        Crumb(chapter?.title ?: "فصل", null)
                    )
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
        if (chapter == null && isSubjectLoading(subjectId, source)) {
            item(key = "chapter_loading") { CatalogLoadingSkeleton() }
        }
        lessonItems(filteredLessons, uiState, nav, meta.color)
    }
}

internal fun androidx.compose.foundation.lazy.LazyListScope.lessonItems(
    lessons: List<ZeroLesson>,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    accent: Color,
    keyPrefix: String = ""
) {
    val nextId = lessons.firstOrNull { uiState.lessonProgressMap[it.id]?.isCompleted != true }?.id
    items(lessons.size, key = { keyPrefix + lessons[it].id }, contentType = { "lesson" }) { i ->
        LessonPathRow(
            l = lessons[i],
            number = i + 1,
            isFirst = i == 0,
            isLast = i == lessons.lastIndex,
            uiState = uiState,
            nav = nav,
            rawColor = accent,
            nextId = nextId
        )
    }
}

/**
 * یک درس در فهرست به شکل «مسیر»: گرهٔ شماره‌دار روی خط عمودی رسم‌شده (خوانده‌شده سبز، بعدی پررنگ)،
 * و کارت متن که با محتوا بزرگ می‌شود (بدون بریدن عنوان).
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun LessonPathRow(
    l: ZeroLesson,
    number: Int,
    isFirst: Boolean,
    isLast: Boolean,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    rawColor: Color,
    nextId: String?,
    hPad: androidx.compose.ui.unit.Dp = ScreenPadding
) {
    if (com.example.ui.theme.isMinimalUi()) LessonPathRowMinimal(l = l, number = number, isFirst = isFirst, isLast = isLast, uiState = uiState, nav = nav, rawColor = rawColor, nextId = nextId, hPad = hPad) else LessonPathRowClassic(l = l, number = number, isFirst = isFirst, isLast = isLast, uiState = uiState, nav = nav, rawColor = rawColor, nextId = nextId, hPad = hPad)
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun LessonPathRowClassic(
    l: ZeroLesson,
    number: Int,
    isFirst: Boolean,
    isLast: Boolean,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    rawColor: Color,
    nextId: String?,
    hPad: androidx.compose.ui.unit.Dp = ScreenPadding
) {
    val done = uiState.lessonProgressMap[l.id]?.isCompleted == true
    val isNext = !done && l.id == nextId
    val colors = MaterialTheme.colorScheme
    val accent = readableAccent(rawColor)
    val success = CalmSuccess
    val lineColor = colors.outlineVariant.copy(alpha = 0.7f)
    val doneLine = success.copy(alpha = 0.55f)
    val showArt = com.example.ui.theme.rememberUiPrefs().showIllustrations
    Row(
        Modifier
            .fillMaxWidth()
            .height(androidx.compose.foundation.layout.IntrinsicSize.Min)
            .padding(horizontal = hPad)
    ) {
        // ستون مسیر
        Box(
            Modifier
                .width(40.dp)
                .fillMaxHeight()
                .drawBehind {
                    val x = size.width / 2f
                    val w = 2.5.dp.toPx()
                    val mid = size.height / 2f
                    if (!isFirst) drawLine(if (done) doneLine else lineColor, Offset(x, 0f), Offset(x, mid), strokeWidth = w)
                    if (!isLast) drawLine(if (done) doneLine else lineColor, Offset(x, mid), Offset(x, size.height), strokeWidth = w)
                },
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = CircleShape,
                color = when {
                    done -> success
                    isNext -> accent
                    else -> colors.surfaceContainerHigh
                },
                border = if (!done && !isNext) BorderStroke(1.5.dp, lineColor) else null,
                modifier = Modifier.size(if (isNext) 36.dp else 30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    when {
                        done -> Icon(Icons.Filled.Check, contentDescription = "تکمیل شده", tint = Color.White, modifier = Modifier.size(17.dp))
                        isNext -> Icon(Icons.Filled.PlayArrow, contentDescription = "درس بعدی", tint = Color.White, modifier = Modifier.size(19.dp))
                        else -> Text(faDigits(number), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.onSurfaceVariant)
                    }
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        CalmCard(
            modifier = Modifier.weight(1f).padding(vertical = 5.dp),
            onClick = { nav.openLesson(l.id) },
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showArt) {
                    // v8: تصویرک یکتای هر درس (ایستا و کش‌شده؛ در فهرست انیمیشن ندارد)
                    com.example.ui.calm.art.LessonThumb(l, Modifier.size(52.dp).clip(RoundedCornerShape(15.dp)))
                    Spacer(Modifier.width(12.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    if (isNext) {
                        Text("درس بعدی تو", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = accent)
                        Spacer(Modifier.height(2.dp))
                    }
                    Text(
                        text = remember(l.id) { cleanLessonTitle(l.title) },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                        color = if (done) colors.onSurfaceVariant else colors.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (l.isFromZeroFoundation()) Text("پایه از صفر", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Schedule, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(13.dp))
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
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Outlined.Lock, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(13.dp).padding(top = 2.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "پیشنهاد: اول «${pending.first().title}» را بخوان",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant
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

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun LessonPathRowMinimal(
    l: ZeroLesson,
    number: Int,
    isFirst: Boolean,
    isLast: Boolean,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    rawColor: Color,
    nextId: String?,
    hPad: androidx.compose.ui.unit.Dp = ScreenPadding
) {
    val done = uiState.lessonProgressMap[l.id]?.isCompleted == true
    val isNext = !done && l.id == nextId
    val colors = MaterialTheme.colorScheme
    val accent = readableAccent(rawColor)
    val success = CalmSuccess
    val lineColor = colors.outlineVariant.copy(alpha = 0.7f)
    val doneLine = accent.copy(alpha = 0.5f)
    val showArt = warmArtOn()
    Row(
        Modifier
            .fillMaxWidth()
            .height(androidx.compose.foundation.layout.IntrinsicSize.Min)
            .padding(horizontal = hPad)
    ) {
        // ستون مسیر
        Box(
            Modifier
                .width(40.dp)
                .fillMaxHeight()
                .drawBehind {
                    val x = size.width / 2f
                    val w = 2.5.dp.toPx()
                    val mid = size.height / 2f
                    if (!isFirst) drawLine(if (done) doneLine else lineColor, Offset(x, 0f), Offset(x, mid), strokeWidth = w)
                    if (!isLast) drawLine(if (done) doneLine else lineColor, Offset(x, mid), Offset(x, size.height), strokeWidth = w)
                },
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = CircleShape,
                color = when {
                    done -> accent
                    isNext -> warmTint(accent).compositeOver(colors.surface)
                    else -> colors.surface
                },
                border = when {
                    done -> null
                    isNext -> BorderStroke(1.5.dp, accent)
                    else -> BorderStroke(1.dp, lineColor)
                },
                modifier = Modifier.size(if (isNext) 36.dp else 30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    when {
                        done -> Icon(Icons.Filled.Check, contentDescription = "تکمیل شده", tint = colors.surface, modifier = Modifier.size(17.dp))
                        isNext -> Icon(Icons.Filled.PlayArrow, contentDescription = "درس بعدی", tint = accent, modifier = Modifier.size(19.dp))
                        else -> Text(faDigits(number), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.onSurfaceVariant)
                    }
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        CalmCard(
            modifier = Modifier.weight(1f).padding(vertical = 5.dp),
            onClick = { nav.openLesson(l.id) },
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showArt) {
                    // v8: تصویرک یکتای هر درس (ایستا و کش‌شده؛ در فهرست انیمیشن ندارد)
                    com.example.ui.calm.art.LessonThumb(l, Modifier.size(52.dp).clip(RoundedCornerShape(15.dp)))
                    Spacer(Modifier.width(12.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    if (isNext) {
                        Text("درس بعدی تو", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = accent)
                        Spacer(Modifier.height(2.dp))
                    }
                    Text(
                        text = remember(l.id) { cleanLessonTitle(l.title) },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                        color = if (done) colors.onSurfaceVariant else colors.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (l.isFromZeroFoundation()) Text("پایه از صفر", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Schedule, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(13.dp))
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
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Outlined.Lock, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(13.dp).padding(top = 2.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "پیشنهاد: اول «${pending.first().title}» را بخوان",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant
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
    if (com.example.ui.theme.isMinimalUi()) PickSubjectScreenMinimal(forQuiz = forQuiz, uiState = uiState, nav = nav) else PickSubjectScreenClassic(forQuiz = forQuiz, uiState = uiState, nav = nav)
}

@Composable
private fun PickSubjectScreenClassic(forQuiz: Boolean, uiState: KonkoorUiState, nav: CalmNavigator) {
    val summaries = remember(uiState.subjects, uiState.allLessons) {
        buildSubjectSummaries(uiState.subjects, uiState.allLessons, emptyMap())
    }
    var selectedCategory by rememberSaveable { mutableStateOf("ALL") }
    val available = remember(forQuiz, summaries, uiState.allQuizQuestions, uiState.allFlashcards) {
        val ids = if (forQuiz) {
            if (FlashcardAndQuizBank.isGlobalQuizzes(uiState.allQuizQuestions)) {
                FlashcardAndQuizBank.quizQuestionsBySubject.keys
            } else {
                uiState.allQuizQuestions.mapTo(HashSet()) { SubjectCatalog.getSubjectById(it.subjectId).id }
            }
        } else {
            if (FlashcardAndQuizBank.isGlobalFlashcards(uiState.allFlashcards)) {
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
            HScrollRow(
                modifier = Modifier.padding(vertical = 6.dp),
                contentPadding = PaddingValues(horizontal = ScreenPadding),
                snap = false,
                tag = "pick_subject_filter_row"
            ) {
                item(key = "ALL") { FilterChip(
                    selected = selectedCategory == "ALL",
                    onClick = { selectedCategory = "ALL" },
                    shape = RoundedCornerShape(14.dp),
                    label = { Text("همه", maxLines = 1, softWrap = false) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) }
                items(SubjectGroup.entries.size, key = { SubjectGroup.entries[it].name }) { gi ->
                    val group = SubjectGroup.entries[gi]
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
                        subtitle = listOf(studyBadgesText(subjectStudyBadges(s.meta.id)), s.meta.subtitle).filter { it.isNotBlank() }.joinToString(" · "),
                        leading = { SubjectSvgBadge(subjectId = s.meta.id, size = 42.dp, iconSize = 21.dp) },
                        onClick = { nav.push(if (forQuiz) Route.Quiz(s.meta.id) else Route.Flashcards(s.meta.id)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PickSubjectScreenMinimal(forQuiz: Boolean, uiState: KonkoorUiState, nav: CalmNavigator) {
    val summaries = remember(uiState.subjects, uiState.allLessons) {
        buildSubjectSummaries(uiState.subjects, uiState.allLessons, emptyMap())
    }
    var selectedCategory by rememberSaveable { mutableStateOf("ALL") }
    val available = remember(forQuiz, summaries, uiState.allQuizQuestions, uiState.allFlashcards) {
        val ids = if (forQuiz) {
            if (FlashcardAndQuizBank.isGlobalQuizzes(uiState.allQuizQuestions)) {
                FlashcardAndQuizBank.quizQuestionsBySubject.keys
            } else {
                uiState.allQuizQuestions.mapTo(HashSet()) { SubjectCatalog.getSubjectById(it.subjectId).id }
            }
        } else {
            if (FlashcardAndQuizBank.isGlobalFlashcards(uiState.allFlashcards)) {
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
            HScrollRow(
                modifier = Modifier.padding(vertical = 6.dp),
                contentPadding = PaddingValues(horizontal = ScreenPadding),
                snap = false,
                tag = "pick_subject_filter_row"
            ) {
                item(key = "ALL") { FilterChip(
                    selected = selectedCategory == "ALL",
                    onClick = { selectedCategory = "ALL" },
                    shape = RoundedCornerShape(14.dp),
                    label = { Text("همه", maxLines = 1, softWrap = false) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) }
                items(SubjectGroup.entries.size, key = { SubjectGroup.entries[it].name }) { gi ->
                    val group = SubjectGroup.entries[gi]
                    val gColor = MaterialTheme.colorScheme.primary
                    FilterChip(
                        selected = selectedCategory == group.name,
                        onClick = { selectedCategory = group.name },
                        shape = RoundedCornerShape(14.dp),
                        label = { Text(group.shortLabel, maxLines = 1, softWrap = false) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = gColor,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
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
                        subtitle = listOf(studyBadgesText(subjectStudyBadges(s.meta.id)), s.meta.subtitle).filter { it.isNotBlank() }.joinToString(" · "),
                        leading = { SubjectSvgBadge(subjectId = s.meta.id, size = 42.dp, iconSize = 21.dp) },
                        onClick = { nav.push(if (forQuiz) Route.Quiz(s.meta.id) else Route.Flashcards(s.meta.id)) }
                    )
                }
            }
        }
    }
}

/** سرتیتر مصوّر «پایه از صفر»: مسیر سنگ‌چین با گام‌های طی‌شده. */
@Composable
private fun FromZeroPathBanner(done: Int, total: Int, rawColor: Color, modifier: Modifier = Modifier) {
    if (com.example.ui.theme.isMinimalUi()) FromZeroPathBannerMinimal(done = done, total = total, rawColor = rawColor, modifier = modifier) else FromZeroPathBannerClassic(done = done, total = total, rawColor = rawColor, modifier = modifier)
}

@Composable
private fun FromZeroPathBannerClassic(done: Int, total: Int, rawColor: Color, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val accent = readableAccent(rawColor)
    val dark = c.background.red < 0.5f
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = rawColor.copy(alpha = if (dark) 0.18f else 0.10f).compositeOver(c.surfaceContainerLow),
        modifier = modifier.fillMaxWidth().testTag("from_zero_banner")
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("پایه از صفر", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = accent)
                Spacer(Modifier.height(2.dp))
                Text(
                    "اگر این درس برایت تازه است از اینجا شروع کن؛ هیچ پیش‌زمینه‌ای لازم نیست.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "${faDigits(done)} از ${faDigits(total)} گام",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface
                )
            }
            Spacer(Modifier.width(10.dp))
            com.example.ui.calm.art.SteppingPathArt(done = done, total = total, accent = accent, modifier = Modifier.size(width = 120.dp, height = 84.dp))
        }
    }
}

@Composable
private fun FromZeroPathBannerMinimal(done: Int, total: Int, rawColor: Color, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val accent = readableAccent(rawColor)
    val dark = c.background.red < 0.5f
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = rawColor.copy(alpha = if (dark) 0.18f else 0.10f).compositeOver(c.surfaceContainerLow),
        modifier = modifier.fillMaxWidth().testTag("from_zero_banner")
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("پایه از صفر", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = accent)
                Spacer(Modifier.height(2.dp))
                Text(
                    "اگر این درس برایت تازه است از اینجا شروع کن؛ هیچ پیش‌زمینه‌ای لازم نیست.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "${faDigits(done)} از ${faDigits(total)} گام",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface
                )
            }
            Spacer(Modifier.width(10.dp))
            com.example.ui.calm.art.SteppingPathArt(done = done, total = total, accent = accent, modifier = Modifier.size(width = 120.dp, height = 84.dp))
        }
    }
}
