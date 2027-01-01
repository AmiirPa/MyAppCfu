package com.example.ui.calm

import kotlinx.coroutines.launch
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Foundation
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.ui.calm.reading.ArabicAwareText as Text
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
import com.example.ui.m28.bandBackground
import com.example.ui.calm.ds.contrastOn
import androidx.activity.compose.BackHandler
import com.example.data.farhangian.FarhangianPowerTab
import com.example.ui.farhangian.FarhangianPowerGroupRow
import com.example.ui.farhangian.FarhangianPowerScreen
import com.example.ui.mindmap.MindMapGroupRow
import com.example.ui.mindmap.MindMapStudioScreen

/**
 * فهرست دسته‌بندی‌شده و مدرن دروس با آیکون و رنگ اختصاصی هر درس — بدون پنجرهٔ بازشو.
 */
@Composable
fun SubjectsScreen(uiState: KonkoorUiState, nav: CalmNavigator) {
    val allSummaries = rememberComputedOffMain("subjects_summaries", uiState.subjects, uiState.allLessons, uiState.lessonProgressMap) {
        buildSubjectSummaries(uiState.subjects, uiState.allLessons, uiState.lessonProgressMap)
    } ?: emptyList()
    // فرهنگیان فقط یک جا دارد: کارت برجستهٔ بالای همین صفحه (نه در فهرست گروه‌ها).
    val farhangianSummary = remember(allSummaries) { allSummaries.firstOrNull { it.meta.id == "farhangian" } }
    val summaries = remember(allSummaries) { allSummaries.filter { it.meta.id != "farhangian" } }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedGroupFilter by rememberSaveable { mutableStateOf("ALL") }
    var activeFarhangianTab by remember { mutableStateOf<FarhangianPowerTab?>(null) }

    if (activeFarhangianTab != null) {
        BackHandler { activeFarhangianTab = null }
        FarhangianPowerScreen(
            initialTab = activeFarhangianTab ?: FarhangianPowerTab.COMMAND,
            onBack = { activeFarhangianTab = null }
        )
        return
    }

    val cleanQuery = searchQuery.trim()
    val subjectSort = currentSubjectSort()
    val filteredSummaries = remember(summaries, selectedGroupFilter, cleanQuery, subjectSort) {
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
        }.sortedForList(subjectSort)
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
    // v76: keypad 240×320 → Moalem28 Hanofer HNotesHome
    if (hanoferOn()) {
        HNotesHome(allSummaries, searchQuery, { searchQuery = it }, matchingLessons, nav)
        return
    }
    // پیش‌فرض کاملاً خلوت: همهٔ پوشه‌ها بسته تا کاربر با یک نگاه کل ساختار برنامه را ببیند و گیج نشود.
    var openGroupKeys by rememberSaveable { mutableStateOf("") }
    val openGroups = remember(openGroupKeys) {
        openGroupKeys.split(',').filter { it.isNotBlank() }.toSet()
    }
    fun toggleGroup(key: String) {
        openGroupKeys = if (key in openGroups) {
            openGroups.filter { it != key }.joinToString(",")
        } else {
            (openGroups + key).joinToString(",")
        }
    }

    val availWidthDp = LocalScreenWidthDp.current ?: androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp
    val m28Root = m28Look()
    // v69: «معلم ۲۸» tile grid rule (≥250dp cells, at most 3 columns); the calm look keeps 1–2 columns
    val columns = if (m28Root) ((availWidthDp - 32 + 10) / 260).coerceIn(1, 3) else if (availWidthDp >= 680) 2 else 1
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("calm_subjects_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        if (m28Root) {
            // m28: «درسنامه‌ها» header of «معلم ۲۸» — title, counts and the search box inside the gradient header
            item(key = "m28_subjects_header") {
                // v76: Moalem28 NotesHomeScreen texts — «درسنامه‌ها», «n درس • m فصل», «جست‌وجو در درسنامه‌ها»
                val counts = if (allSummaries.isEmpty()) "دسته‌بندی کتاب‌ها و مسیر مطالعه"
                else "${faDigits(allSummaries.size)} درس • ${faDigits(allSummaries.sumOf { it.chapterCount })} فصل"
                com.example.ui.m28.HeroHeader(title = "درسنامه‌ها", subtitle = counts) {
                    Spacer(Modifier.height(10.dp))
                    ModernSearchField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = "جست‌وجو در درسنامه‌ها",
                        modifier = Modifier.testTag("subjects_search_input")
                    )
                    Spacer(Modifier.height(6.dp))
                }
            }
        } else {
            item {
                ScreenTitle(
                    title = "درس‌ها",
                    subtitle = "دسته‌بندی کتاب‌ها و مسیر مطالعه"
                )
            }

            item {
                ModernSearchField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "جستجو در همهٔ درس‌ها و مباحث…",
                    modifier = Modifier
                        .padding(horizontal = ScreenPadding, vertical = 6.dp)
                        .testTag("subjects_search_input")
                )
            }
        }

        // مرتب‌سازی فقط وقتی فهرستی باز است نمایش داده شود تا نمای اول خلوت بماند
        if (openGroups.isNotEmpty() || cleanQuery.isNotEmpty()) {
            item(key = "subject_sort") { SubjectSortBar() }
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
            // درس‌های بدون کنکور و بدون نهایی رسمی (نگارش، رسانه، دفاعی، روش مطالعه…) زیر پوشهٔ جدای «اختیاری» در انتها
            val optionalOnly = filteredSummaries.filter { it.group != SubjectGroup.FARHANGIAN && subjectStudyBadge(it.meta.id) == StudyBadge.OPTIONAL && it.group == SubjectGroup.FINAL_EXAM }
            val optionalIds = optionalOnly.mapTo(HashSet()) { it.meta.id }
            val autoExpandAll = cleanQuery.isNotEmpty()
            SubjectGroup.entries.forEach { group ->
                if (group == SubjectGroup.FARHANGIAN) {
                    val showFarhangianSection = farhangianSummary != null && (
                        cleanQuery.isEmpty() ||
                            farhangianSummary.meta.shortTitle.contains(cleanQuery, ignoreCase = true) ||
                            farhangianSummary.meta.title.contains(cleanQuery, ignoreCase = true) ||
                            farhangianSummary.meta.subtitle.contains(cleanQuery, ignoreCase = true) ||
                            farhangianSummary.lessons.any { it.title.contains(cleanQuery, ignoreCase = true) }
                        )
                    if (showFarhangianSection && farhangianSummary != null) {
                        val isOpen = autoExpandAll || group.name in openGroups
                        item(key = "g_FARHANGIAN") {
                            ExpandableFolderHeader(
                                title = group.title,
                                subtitle = "منابع اختصاصی، آزمون‌ها و ابزارهای فرهنگیان",
                                icon = CalmSvgIcons.forCategory(group),
                                tint = CalmSvgIcons.colorForCategory(group),
                                badge = "${faDigits(farhangianSummary.done)}/${faDigits(farhangianSummary.total)}",
                                fraction = farhangianSummary.fraction,
                                expanded = isOpen,
                                onToggle = { toggleGroup(group.name) },
                                tag = "folder_group_${group.name.lowercase()}"
                            )
                        }
                        if (isOpen) {
                            item(key = "farhangian_group_card") {
                                GroupCard {
                                    FarhangianGroupRow(
                                        summary = farhangianSummary,
                                        onClick = { nav.push(Route.Subject(farhangianSummary.meta.id)) }
                                    )
                                    GroupDivider()
                                    FarhangianPowerGroupRow(onOpenTab = { tab -> activeFarhangianTab = tab })
                                }
                            }
                        }
                    }
                } else {
                    val inGroup = byGroup[group].orEmpty().filter { it.meta.id !in optionalIds }
                    if (inGroup.isNotEmpty()) {
                        val isOpen = autoExpandAll || group.name in openGroups
                        val totalLessons = inGroup.sumOf { it.total }
                        val doneLessons = inGroup.sumOf { it.done }
                        val groupFraction = if (totalLessons == 0) 0f else doneLessons.toFloat() / totalLessons
                        val groupSub = when (group) {
                            SubjectGroup.SPECIALIZED -> "کنکور انسانی"
                            SubjectGroup.GENERAL -> "مشترک کنکور و نهایی"
                            SubjectGroup.FINAL_EXAM -> "سوابق تحصیلی"
                            SubjectGroup.FOUNDATION -> "اول تا نهم مدرسه"
                            else -> if (doneLessons > 0) "${faDigits(doneLessons)} از ${faDigits(totalLessons)} خوانده‌شده" else "مجموعاً ${faDigits(totalLessons)} درس‌نامه"
                        }
                        // v69: «معلم ۲۸» notes home — the main groups are a section title over their open subject tiles
                        // (no folder to tap); «پایه» and «اختیاری» stay folded folders (MyAppCfu extras).
                        val m28Open = m28Root && group != SubjectGroup.FOUNDATION
                        if (m28Open) {
                            item(key = "g_${group.name}") {
                                com.example.ui.m28.SectionTitle("${group.title} ($groupSub)", Modifier.testTag("folder_group_${group.name.lowercase()}"))
                            }
                            subjectRows(inGroup, columns, "") { s -> nav.push(Route.Subject(s.meta.id)) }
                        } else item(key = "g_${group.name}") {
                            ExpandableFolderHeader(
                                title = group.title,
                                subtitle = groupSub,
                                icon = CalmSvgIcons.forCategory(group),
                                tint = CalmSvgIcons.colorForCategory(group),
                                badge = "${faDigits(inGroup.size)} درس",
                                fraction = groupFraction,
                                expanded = isOpen,
                                onToggle = { toggleGroup(group.name) },
                                tag = "folder_group_${group.name.lowercase()}"
                            )
                        }
                        if (isOpen && !m28Open) {
                            subjectRows(inGroup, columns, "") { s -> nav.push(Route.Subject(s.meta.id)) }
                        }
                    }
                }
            }
            if (optionalOnly.isNotEmpty()) {
                val optKey = "OPTIONAL_ONLY"
                val isOpen = autoExpandAll || optKey in openGroups
                val optTotal = optionalOnly.sumOf { it.total }
                val optDone = optionalOnly.sumOf { it.done }
                val optFraction = if (optTotal == 0) 0f else optDone.toFloat() / optTotal
                item(key = "g_optional_only") {
                    ExpandableFolderHeader(
                        title = "دروس اختیاری",
                        subtitle = "مطالعهٔ آزاد خارج از کنکور",
                        icon = CalmSvgIcons.forCategory(SubjectGroup.FOUNDATION),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        badge = "${faDigits(optionalOnly.size)} درس",
                        fraction = optFraction,
                        expanded = isOpen,
                        onToggle = { toggleGroup(optKey) },
                        tag = "folder_group_optional"
                    )
                }
                if (isOpen) {
                    subjectRows(optionalOnly, columns, "opt_") { s -> nav.push(Route.Subject(s.meta.id)) }
                }
            }
        }

        if (allSummaries.isEmpty()) {
            item { QuietNote("در حال آماده کردن درس‌ها…") }
        } else if (filteredSummaries.isEmpty() && matchingLessons.isEmpty() && (cleanQuery.isEmpty() || farhangianSummary == null || !farhangianSummary.meta.title.contains(cleanQuery, ignoreCase = true))) {
            item { EmptyStateView("درسی یا مبحثی با این عبارت پیدا نشد.", art = { m -> com.example.ui.calm.art.EmptySearchArt(m) }) }
        }

        // ── جداسازی کامل: مسیر شروع از صفر جدا از کتابخانه و آرشیو ──
        if (cleanQuery.isEmpty()) {
            item(key = "start_from_zero_section") {
                SectionHeader("شروع از صفر")
                GroupCard {
                    FoundationsGroupRow(uiState, onClick = { nav.push(Route.Foundations) })
                }
            }
            item(key = "shared_tools_and_libraries") {
                SectionHeader("کتابخانه و منابع")
                GroupCard {
                    GroupRow(
                        title = "کتابخانه و کارگاه‌ها",
                        subtitle = "کتاب‌های PDF، واژه‌نامه، شعر، تاریخ و کارگاه‌ها",
                        icon = Icons.AutoMirrored.Filled.LibraryBooks,
                        tint = Tone.secondary,
                        onClick = { nav.push(Route.Resources) },
                        modifier = Modifier.testTag("subjects_link_library")
                    )
                    GroupDivider()
                    GroupRow(
                        title = "آرشیو اختیاری",
                        subtitle = "درس‌های تکمیلی و نسخه‌های قبلی",
                        icon = Icons.AutoMirrored.Filled.LibraryBooks,
                        tint = readableAccent(Color(0xFF6D5BD0)),
                        onClick = { nav.push(Route.OptionalLibrary(null)) },
                        modifier = Modifier.testTag("optional_library_entry")
                    )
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
    if (m28Look()) {
        M28SectionHeader(if (subtitle.isNullOrBlank()) title else "$title — $subtitle", modifier, null, null)
        return
    }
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
private fun SubjectDirectoryRow(
    summary: SubjectSummary,
    onOpenSubject: () -> Unit,
    modifier: Modifier = Modifier,
    hPad: androidx.compose.ui.unit.Dp = ScreenPadding
) {
    val c = MaterialTheme.colorScheme
    val accent = readableAccent(summary.meta.color)
    val badge = studyBadgesText(subjectStudyBadges(summary.meta.id))
    val caption = if (summary.done > 0) {
        "${faDigits(summary.done)} از ${faDigits(summary.total)} خوانده‌شده"
    } else {
        "${faDigits(summary.total)} درس‌نامه"
    }
    if (m28Look()) {
        // m28: «معلم ۲۸» subject tile — gradient band (emblem, title, %), info line, badge chip, progress bar
        com.example.ui.m28.M28SubjectTile(
            id = summary.meta.id,
            title = summary.meta.shortTitle,
            line = "${faDigits(summary.chapterCount)} فصل • ${faDigits(summary.total)} درس‌نامه",
            progress = summary.fraction,
            badge = badge.takeIf { it.isNotBlank() },
            modifier = modifier
                .prefetchSubjectOnPress(summary.meta.id)
                .padding(horizontal = hPad, vertical = 6.dp)
                .testTag("subject_card_${summary.meta.id}"),
            onClick = onOpenSubject
        )
        return
    }
    CalmCard(
        modifier = modifier
            .prefetchSubjectOnPress(summary.meta.id)
            .padding(horizontal = hPad, vertical = 4.dp)
            .testTag("subject_card_${summary.meta.id}"),
        onClick = onOpenSubject,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SubjectSvgBadge(subjectId = summary.meta.id, size = 40.dp, iconSize = 20.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = summary.meta.shortTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = c.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = listOfNotNull(caption, badge.takeIf { it.isNotBlank() }).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (summary.done > 0) {
                    Spacer(Modifier.height(6.dp))
                    ThinProgress(summary.fraction, height = 3.dp, barColor = accent)
                }
            }
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = c.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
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
            Row(Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min).padding(horizontal = ScreenPadding / 2)) {
                r.forEach { s ->
                    PrefetchSubjectWhenVisible(s.meta.id)
                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        SubjectDirectoryRow(s, onOpenSubject = { onOpen(s) }, hPad = ScreenPadding / 2)
                    }
                }
                repeat(columns - r.size) { Spacer(Modifier.weight(1f)) }
            }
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
    // fast-startup: تا فهرست کامل آماده نیست، فقط همین درس روی Dispatchers.Default ساخته می‌شود (کش‌شده).
    val source = rememberSubjectLessonsSource(subjectId, uiState.allLessons)
    // v70 smoothness: ordering, books/chapters, the «from zero» book and its tracks are built on Dispatchers.Default
    // (and cached per subject + catalog instance), not in the first frame of the page on the UI thread; until then the
    // page shows its header and the same loading card as while the catalog loads.
    // v78.1: a data error while building the page is logged and shown as an error state, never rethrown on the UI thread.
    var detailError by remember(subjectId) { mutableStateOf(false) }
    val detailDataRaw by androidx.compose.runtime.produceState(
        SubjectDetailCache.ifReady(subjectId, source), subjectId, source
    ) {
        if (value != null) return@produceState
        if (source.isEmpty()) return@produceState
        // Dispatchers.IO, not Default: on 2–4 core phones the catalog/glossary warm-ups can hold every Default thread
        // for seconds, and this page must not wait behind them (the build itself is ~40 ms of CPU).
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching { SubjectDetailCache.build(subjectId, source, meta.shortTitle) }
                .onFailure { e -> if (e is kotlinx.coroutines.CancellationException) throw e; logOpenError("subject $subjectId", e) }
                .getOrNull()
        }
        if (value == null) detailError = true
    }
    if (detailError && detailDataRaw == null) {
        OpenErrorPage(meta.shortTitle, nav)
        return
    }
    // v78.2 smoothness: data ready in the first frame (warmed / prefetched) shows at once; data that arrives while the
    // open cross-fade is running waits until it has settled, so the full page never replaces the skeleton mid-animation.
    val detailData = rememberHeldUntilSettled(detailDataRaw)
    val loadingLessons = isSubjectLoading(subjectId, source) || detailData == null
    val lessons = detailData?.lessons ?: emptyList()
    val zeroLessons = detailData?.zeroLessons ?: emptyList()
    val zeroBook = detailData?.zeroBook
    val nonZeroBooks = detailData?.nonZeroBooks ?: emptyList()
    val zeroTracks = detailData?.zeroTracks ?: emptyList()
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
    var showSubjectMindMap by remember(subjectId) { mutableStateOf(false) }
    var subjectMindMapId by remember(subjectId) { mutableStateOf<String?>(null) }
    val hasHighSchoolBooks = remember(nonZeroBooks) { nonZeroBooks.any { it.stage == SchoolStage.HIGH } }
    val hasMiddleSchoolBooks = remember(nonZeroBooks) { nonZeroBooks.any { it.stage == SchoolStage.MIDDLE } }
    var openZero by rememberSaveable(subjectId, hasHighSchoolBooks) { mutableStateOf(!hasHighSchoolBooks) }
    var openMiddle by rememberSaveable(subjectId, hasHighSchoolBooks) { mutableStateOf(!hasHighSchoolBooks) }
    var openElementary by rememberSaveable(subjectId, hasHighSchoolBooks, hasMiddleSchoolBooks) {
        mutableStateOf(!hasHighSchoolBooks && !hasMiddleSchoolBooks)
    }

    if (showSubjectMindMap) {
        BackHandler { showSubjectMindMap = false }
        MindMapStudioScreen(
            initialMapId = subjectMindMapId,
            onBack = { showSubjectMindMap = false }
        )
        return
    }

    val m28Detail = m28Look()
    if (m28SubjectPort()) {
        // v72: literal port of Moalem28's SubjectScreen (M28SubjectScreens.kt); MyAppCfu-only extras (search, breadcrumbs,
        // «شروع از صفر» folder, stage folders, review group) are not on this page any more — the books are its «منابع».
        M28SubjectScreen(subjectId, meta.shortTitle, meta.title, detailData, loadingLessons, progress, done, lessons.size, nav)
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("subject_detail_screen_$subjectId"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        if (m28Detail) item(key = "hdr", contentType = "hdr") {
            // m28: «معلم ۲۸» subject header — subject gradient + watermark, emblem ring, badge chip, bar and actions
            val tones = com.example.ui.m28.subjectTones(subjectId)
            val badgeText = studyBadgesText(subjectStudyBadges(subjectId))
            Column(Modifier.testTag("subject_hero_$subjectId")) {
                com.example.ui.m28.HeroHeader(
                    title = meta.shortTitle,
                    subtitle = meta.title.takeIf { it != meta.shortTitle }.orEmpty(),
                    onBack = { nav.pop() },
                    tint = tones.text,
                    tint2 = tones.band2,
                    icon = com.example.ui.m28.AppIcons.subject(subjectId),
                    trailing = { com.example.ui.m28.SubjectEmblem(subjectId, 54.dp, progress = fraction) }
                ) {
                    if (badgeText.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        com.example.ui.m28.M28BadgeChip(badgeText, tones.text)
                    }
                    Spacer(Modifier.height(10.dp))
                    com.example.ui.m28.SmoothBar(fraction, color = tones.text, height = 9.dp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (detailData == null) "" else "${faDigits(done)} از ${faDigits(lessons.size)} درس خوانده شده",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(10.dp))
                    com.example.ui.m28.WrapRow {
                        M28HeaderButton("تست درس", com.example.ui.m28.AppIcons.Test, tones.text, filled = true, modifier = Modifier.testTag("subject_m28_quiz")) { nav.push(Route.Quiz(subjectId)) }
                        M28HeaderButton("حفظی‌ها", com.example.ui.m28.AppIcons.Memo, tones.text, filled = true, modifier = Modifier.testTag("subject_m28_memo")) { nav.push(Route.Memorize(subjectId)) }
                        M28HeaderButton("فلش‌کارت", com.example.ui.m28.AppIcons.Flash, tones.text, filled = false, modifier = Modifier.testTag("subject_m28_flash")) { nav.push(Route.Flashcards(subjectId)) }
                        M28HeaderButton("ابزارهای درس", com.example.ui.m28.AppIcons.Settings, tones.text, filled = false, modifier = Modifier.testTag("subject_m28_tools")) { nav.push(Route.SubjectTools(subjectId)) }
                    }
                    Spacer(Modifier.height(6.dp))
                }
                Breadcrumbs(listOf(Crumb("درس‌ها") { nav.goToSubjectsRoot() }, Crumb(meta.shortTitle, null)))
            }
        } else item(key = "hdr", contentType = "hdr") {
            com.example.ui.calm.art.IllustratedHero(
                title = meta.shortTitle,
                subtitle = meta.title.takeIf { it != meta.shortTitle },
                eyebrow = studyBadgesText(subjectStudyBadges(subjectId)),
                accent = meta.color,
                onBack = { nav.pop() },
                tag = "subject_hero_$subjectId",
                modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 12.dp, bottom = 4.dp),
                footer = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (detailData == null) "" else "${faDigits(done)} از ${faDigits(lessons.size)} درس خوانده شده",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            com.example.ui.calm.art.HeroBar(fraction)
                        }
                        Spacer(Modifier.width(14.dp))
                        com.example.ui.calm.art.HeroRing(fraction, size = 56.dp, stroke = 5.dp, label = "${faDigits((fraction * 100).toInt())}٪")
                    }
                }
            )
            Breadcrumbs(listOf(Crumb("درس‌ها") { nav.goToSubjectsRoot() }, Crumb(meta.shortTitle, null)))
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
        // ── ۱) بخش اول: شروع از صفرِ همین درس (تا وقتی کتاب دبیرستان هست، جمع‌شده و مرتب) ──
        if (zeroBook != null || zeroTracks.isNotEmpty()) {
            item(key = "subject_zero_section", contentType = "section") {
                val zDone = remember(zeroLessons, progress) { zeroLessons.count { progress[it.id]?.isCompleted == true } }
                val zFrac = if (zeroLessons.isEmpty()) 0f else zDone.toFloat() / zeroLessons.size
                ExpandableFolderHeader(
                    title = "شروع از صفر ${meta.shortTitle}",
                    subtitle = if (zeroBook != null) "${faDigits(zeroLessons.size)} درس پایه و پیش‌نیاز" else "آموزش ساده از ابتدا",
                    icon = Icons.Outlined.Foundation,
                    tint = MaterialTheme.colorScheme.tertiary,
                    badge = if (zeroBook != null) "${faDigits(zDone)}/${faDigits(zeroLessons.size)}" else null,
                    fraction = zFrac,
                    expanded = openZero,
                    onToggle = { openZero = !openZero },
                    tag = "subject_zero_folder_$subjectId"
                )
            }
            if (openZero) {
                item(key = "subject_zero_unified_card", contentType = "books") {
                    val zDone = remember(zeroLessons, progress) { zeroLessons.count { progress[it.id]?.isCompleted == true } }
                    GroupCard {
                        var hasRow = false
                        zeroTracks.forEach { track ->
                            if (hasRow) GroupDivider()
                            GroupRow(
                                title = track.title,
                                subtitle = "آموزش پله‌پله و خیلی سادهٔ فقط همین درس",
                                icon = Icons.Outlined.Foundation,
                                tint = MaterialTheme.colorScheme.tertiary,
                                onClick = { nav.push(Route.ZeroAcademy(track.id)) },
                                modifier = Modifier.testTag("subject_zero_track_${track.id}")
                            )
                            hasRow = true
                        }
                        if (zeroBook != null) {
                            if (hasRow) GroupDivider()
                            GroupRow(
                                title = "کتاب پایه از صفر ${meta.shortTitle}",
                                subtitle = "${faDigits(zeroLessons.size)} درس پایه و پیش‌نیاز همین درس",
                                icon = Icons.AutoMirrored.Outlined.MenuBook,
                                tint = accent,
                                trailingText = "${faDigits(zDone)}/${faDigits(zeroLessons.size)}",
                                onClick = { nav.push(Route.Book(subjectId, com.example.data.curriculum.Grade.SUB_ZERO.name)) },
                                modifier = Modifier.testTag("book_${subjectId}_SUB_ZERO")
                            )
                        }
                    }
                }
            }
        }

        // ── ۲) کتاب‌های رسمی این درس: دبیرستان باز، متوسطهٔ اول و دبستان داخل پوشه‌های مرتب ──
        if (nonZeroBooks.isNotEmpty()) {
            val groupedByStage = nonZeroBooks.groupBy { it.stage }
            val stageOrder = listOf(SchoolStage.HIGH, SchoolStage.MIDDLE, SchoolStage.ELEMENTARY)
            val orderedStages = stageOrder.filter { !groupedByStage[it].isNullOrEmpty() }
            orderedStages.forEach { stage ->
                val stageBooks = groupedByStage[stage].orEmpty()
                val headerTitle = when (stage) {
                    SchoolStage.HIGH -> "کتاب‌های دبیرستان"
                    SchoolStage.MIDDLE -> "متوسطهٔ اول (هفتم تا نهم)"
                    SchoolStage.ELEMENTARY -> "دبستان (اول تا ششم)"
                    SchoolStage.ZERO -> "پایه از صفر"
                }
                if (stage == SchoolStage.HIGH) {
                    item(key = "books_stage_${stage.name}", contentType = "section") {
                        SectionHeader(headerTitle)
                    }
                    items(stageBooks, key = { "book_row_${subjectId}_${it.key}" }, contentType = { "books" }) { b ->
                        val bLessons = remember(b.key, b.lessons) { b.lessons.filterNot { it.isFromZeroFoundation() } }
                        val bDone = remember(bLessons, progress) { bLessons.count { progress[it.id]?.isCompleted == true } }
                        BookFeatureCard(
                            subjectId = subjectId,
                            book = b,
                            done = bDone,
                            total = bLessons.size,
                            onClick = { nav.push(Route.Book(subjectId, b.key)) },
                            modifier = Modifier
                                .padding(horizontal = bookRowPad(), vertical = 5.dp)
                                .testTag("book_${subjectId}_${b.key}")
                        )
                    }
                } else {
                    val isOpen = if (stage == SchoolStage.MIDDLE) openMiddle else openElementary
                    item(key = "books_stage_${stage.name}", contentType = "section") {
                        val stageLessonsCount = remember(stageBooks) {
                            stageBooks.sumOf { b -> b.lessons.count { !it.isFromZeroFoundation() } }
                        }
                        val stageDoneCount = remember(stageBooks, progress) {
                            stageBooks.sumOf { b -> b.lessons.count { !it.isFromZeroFoundation() && progress[it.id]?.isCompleted == true } }
                        }
                        val stageFrac = if (stageLessonsCount == 0) 0f else stageDoneCount.toFloat() / stageLessonsCount
                        ExpandableFolderHeader(
                            title = headerTitle,
                            subtitle = if (stageDoneCount > 0) "${faDigits(stageDoneCount)} از ${faDigits(stageLessonsCount)} درس خوانده‌شده"
                                else "${faDigits(stageLessonsCount)} درس",
                            icon = CalmSvgIcons.ChapterFolder,
                            tint = accent,
                            badge = "${faDigits(stageBooks.size)} کتاب",
                            fraction = stageFrac,
                            expanded = isOpen,
                            onToggle = {
                                if (stage == SchoolStage.MIDDLE) openMiddle = !openMiddle
                                else openElementary = !openElementary
                            },
                            tag = "stage_folder_${subjectId}_${stage.name.lowercase()}"
                        )
                    }
                    if (isOpen) {
                        items(stageBooks, key = { "book_row_${subjectId}_${it.key}" }, contentType = { "books" }) { b ->
                            val bLessons = remember(b.key, b.lessons) { b.lessons.filterNot { it.isFromZeroFoundation() } }
                            val bDone = remember(bLessons, progress) { bLessons.count { progress[it.id]?.isCompleted == true } }
                            BookFeatureCard(
                                subjectId = subjectId,
                                book = b,
                                done = bDone,
                                total = bLessons.size,
                                onClick = { nav.push(Route.Book(subjectId, b.key)) },
                                modifier = Modifier
                                    .padding(horizontal = bookRowPad(), vertical = 4.dp)
                                    .testTag("book_${subjectId}_${b.key}")
                            )
                        }
                    }
                }
            }
        }

        // ── ۳) ابزارهای کمکی همین درس (آرام و مرتب پایینِ کتاب‌ها) ──
        item(key = "subject_tools_group", contentType = "subject_tools") {
            val memoSummary = rememberSubjectMemoSummary(subjectId, lessons)
            val mindMaps = remember(subjectId) { com.example.ui.mindmap.subjectMindMapsFor(subjectId) }
            if (memoSummary != null || mindMaps.isNotEmpty()) {
                SectionHeader("مرور و نقشهٔ ذهنی ${meta.shortTitle}")
                GroupCard {
                    var hasAbove = false
                    if (memoSummary != null) {
                        SubjectMemorizablesGroupRow(summary = memoSummary, nav = nav)
                        hasAbove = true
                    }
                    if (mindMaps.isNotEmpty()) {
                        com.example.ui.mindmap.SubjectMindMapGroupRows(
                            subjectId = subjectId,
                            maps = mindMaps,
                            onOpenMap = { mapId ->
                                subjectMindMapId = mapId
                                showSubjectMindMap = true
                            },
                            showLeadingDivider = hasAbove
                        )
                    }
                }
            }
        }
    }
}

/** v71: FancyCard (m28 book row) adds its own 16dp (6dp compact) side inset; the row lines up with the cards above. */
@Composable
private fun bookRowPad(): androidx.compose.ui.unit.Dp =
    if (m28Look()) (ScreenPadding - (if (com.example.ui.m28.Compact.on) 6.dp else 16.dp)).coerceAtLeast(0.dp) else ScreenPadding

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
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val accent = readableAccent(SubjectCatalog.getSubjectById(subjectId).color)
    val shape = RoundedCornerShape(com.example.ui.calm.ds.Minimal.card)
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = skinCardShape(shape),
        color = skinCardColor(if (dark) c.surfaceContainerLow else c.surfaceContainerLowest),
        border = skinCardBorder(BorderStroke(com.example.ui.calm.ds.hairline(), c.outlineVariant.copy(alpha = if (dark) 0.65f else 0.78f))),
        shadowElevation = skinCardShadow(),
        modifier = modifier
            .width(156.dp)
            .pressScale(interaction, 0.972f)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = gradeNumeral(book.grade),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                SubjectSvgBadge(subjectId = subjectId, size = 30.dp, iconSize = 15.dp)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                book.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = c.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                listOfNotNull(bookEditionLabel(book.grade), "${faDigits(total)} درس").joinToString(" · "),
                style = MaterialTheme.typography.labelSmall,
                color = c.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!badge.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(badge, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(10.dp))
            ThinProgress(if (total == 0) 0f else done.toFloat() / total, height = 4.dp, barColor = accent)
        }
    }
}

/** کارت پهن تک‌کتاب (درس‌هایی که فقط یک کتاب دارند): نشان کتاب + عنوان + پیشرفت. */
@Composable
private fun BookFeatureCard(
    subjectId: String,
    book: BookGroup,
    done: Int,
    total: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    val m28 = m28Look()
    val tones = com.example.ui.m28.subjectTones(subjectId)
    val accent = if (m28) tones.text else readableAccent(SubjectCatalog.getSubjectById(subjectId).color)
    if (m28) {
        // v70: literally Moalem28's NotesSubjectScreen lesson row — FancyCard, 34dp disc (subject tint 15% + 1.5dp ring,
        // the gradient band with a check once every lesson is read), bold title and one labelSmall tag line in the
        // subject colour. On keypad/small screens FancyCard is its compact bordered row.
        val allDone = total > 0 && done >= total
        com.example.ui.m28.FancyCard(modifier = modifier, onClick = onClick, accent = accent) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(34.dp).clip(CircleShape).then(
                        if (allDone) Modifier.bandBackground(tones, decor = false)
                        else Modifier.background(accent.copy(alpha = 0.15f)).border(1.5.dp, accent.copy(alpha = 0.55f), CircleShape)
                    ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (allDone) Icon(androidx.compose.material.icons.Icons.Filled.CheckCircle, null, tint = tones.onBand, modifier = Modifier.size(20.dp))
                    else Text(gradeNumeral(book.grade), color = accent, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(book.title, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(
                        listOfNotNull(bookEditionLabel(book.grade), "${faDigits(done)} از ${faDigits(total)} درس").joinToString("، "),
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                    )
                }
            }
        }
        return
    }
    CalmCard(modifier = modifier, onClick = onClick, contentPadding = PaddingValues(14.dp), accentBorder = if (m28) accent else null) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // m28: the grade numeral on the subject's gradient tile (white), like the «معلم ۲۸» emblems
            if (m28) Box(
                Modifier.size(50.dp).clip(RoundedCornerShape(16.dp)).bandBackground(tones),
                contentAlignment = Alignment.Center
            ) {
                Text(gradeNumeral(book.grade), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = tones.onBand)
            } else Surface(
                shape = RoundedCornerShape(14.dp),
                color = accent.copy(alpha = 0.12f),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = gradeNumeral(book.grade),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(book.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text(
                    listOfNotNull(bookEditionLabel(book.grade), "${faDigits(done)} از ${faDigits(total)} درس").joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                ThinProgress(if (total == 0) 0f else done.toFloat() / total, height = 4.dp, barColor = accent)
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
    // v78.2 smoothness: the book comes from the subject page model (built off the UI thread, warmed after the catalog
    // loads and on press); only when that is not ready yet is it sorted/built here as before.
    val book = remember(subjectId, bookKey, source) { SubjectDetailCache.ifReady(subjectId, source)?.let { d ->
        (listOfNotNull(d.zeroBook) + d.nonZeroBooks).firstOrNull { it.key == bookKey }
    } ?: runCatching {
        val lessons = subjectLessonsInOrder(subjectId, source)
        if (bookKey == com.example.data.curriculum.Grade.SUB_ZERO.name) {
            val zLessons = lessons.filter { it.isFromZeroFoundation() }
            if (zLessons.isEmpty()) null
            else BookGroup(
                key = com.example.data.curriculum.Grade.SUB_ZERO.name,
                title = "پایه از صفر ${meta.shortTitle}",
                caption = "${faDigits(zLessons.size)} درس پایه",
                grade = com.example.data.curriculum.Grade.SUB_ZERO,
                chapters = buildChapters(zLessons, alreadySorted = true),
                lessons = zLessons
            )
        } else {
            buildBooks(subjectId, lessons, cacheable = FlashcardAndQuizBank.isGlobalCatalog(source)).firstOrNull { it.key == bookKey }
        }
    }.onFailure { e -> logOpenError("book $subjectId/$bookKey", e) }.getOrNull() }
    val chapterFolderState = book?.let { rememberOpenChapterState(it, uiState.lessonProgressMap) }
    val m28Book = m28Look()
    if (m28SubjectPort() && book != null) {
        // v72: literal port of Moalem28's NotesSubjectScreen (درسنامه list), lessons grouped by سرفصل.
        M28BookNotesScreen(subjectId, meta.shortTitle, book, uiState.lessonProgressMap, nav, allSource = uiState.allLessons.ifEmpty { null })
        return
    }
    LazyColumn(modifier = Modifier.fillMaxSize().testTag("book_screen"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item(key = "hdr", contentType = "hdr") {
            if (book != null) {
                // v8: قاب اختصاصی کتاب — هنر دست‌ساز همان کتاب و پایه با حرکت ظریف حلقهٔ مشترک
                val progress = uiState.lessonProgressMap
                val bookLessons = remember(book.key, book.lessons) {
                    if (book.grade == com.example.data.curriculum.Grade.SUB_ZERO) book.lessons
                    else book.lessons.filterNot { it.isFromZeroFoundation() }
                }
                val bDone = remember(bookLessons, progress) { bookLessons.count { progress[it.id]?.isCompleted == true } }
                val frac = if (bookLessons.isEmpty()) 0f else bDone.toFloat() / bookLessons.size
                if (m28Book) {
                    // m28: book header = «معلم ۲۸» subject hero (subject gradient + watermark, emblem ring, bar)
                    val tones = com.example.ui.m28.subjectTones(subjectId)
                    com.example.ui.m28.HeroHeader(
                        title = book.title,
                        subtitle = listOfNotNull(meta.shortTitle, bookEditionLabel(book.grade), "${faDigits(bookLessons.size)} درس").joinToString(" · "),
                        onBack = { nav.pop() },
                        tint = tones.text,
                        tint2 = tones.band2,
                        icon = com.example.ui.m28.AppIcons.subject(subjectId),
                        trailing = { com.example.ui.m28.SubjectEmblem(subjectId, 52.dp, progress = frac) }
                    ) {
                        Spacer(Modifier.height(8.dp))
                        com.example.ui.m28.SmoothBar(frac, color = tones.text, height = 9.dp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${faDigits(bDone)} از ${faDigits(bookLessons.size)} درس خوانده شده • ${faDigits((frac * 100).toInt())}٪",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                } else com.example.ui.calm.art.BookHero(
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
        bookLessonItems(
            book = book,
            uiState = uiState,
            nav = nav,
            rawColor = meta.color,
            openChapters = chapterFolderState?.first.orEmpty(),
            onToggleChapter = chapterFolderState?.second
        )
    }
}

/** فصل‌های قراردادی مثل «… کامل (درس ۱ تا ۱۲)» سرتیتر جدا نمی‌خواهند. */
private fun isSyntheticChapterTitle(t: String): Boolean = t.contains("کامل (درس") || t.isBlank()

/**
 * درس‌های یک کتاب با پوشه‌بندی فصل‌ها. اگر کتاب بیش از یک فصل نام‌دار داشته باشد، هر فصل
 * یک پوشهٔ تاشو است (نخستین فصلِ تمام‌نشده به‌صورت پیش‌فرض باز است). درس‌نامه‌های تکمیلی
 * و قدیمی‌تر هم در بخش تاشوی «آرشیو / مطالب اضافه» پایین همان کتاب می‌مانند (هیچ درسی حذف نمی‌شود).
 */
@Composable
private fun rememberOpenChapterState(book: BookGroup, progress: Map<String, com.example.data.firebase.CloudLessonProgress>): Pair<Set<String>, (String) -> Unit> {
    val defaultKey = remember(book.key) {
        val chapters = book.chapters.filter { !isSyntheticChapterTitle(it.title) }
        chapters.firstOrNull { ch -> ch.lessons.any { progress[it.id]?.isCompleted != true } }?.key
            ?: chapters.firstOrNull()?.key
            ?: ""
    }
    var raw by rememberSaveable(book.key) { mutableStateOf(defaultKey) }
    val set = remember(raw) { raw.split("||").filter { it.isNotBlank() }.toSet() }
    val toggle: (String) -> Unit = { key ->
        raw = if (key in set) set.filter { it != key }.joinToString("||") else (set + key).joinToString("||")
    }
    return set to toggle
}

private fun androidx.compose.foundation.lazy.LazyListScope.bookLessonItems(
    book: BookGroup,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    rawColor: Color,
    openChapters: Set<String> = emptySet(),
    onToggleChapter: ((String) -> Unit)? = null
) {
    val nonZero = if (book.grade == com.example.data.curriculum.Grade.SUB_ZERO) book.lessons
        else book.lessons.filterNot { l -> l.isFromZeroFoundation() }
    val (main, extra) = splitMainAndExtra(nonZero)
    val mainIds = main.mapTo(HashSet()) { it.id }
    val chapters = book.chapters
        .map { it to it.lessons.filter { l -> l.id in mainIds } }
        .filter { it.second.isNotEmpty() }
    val useFolders = onToggleChapter != null && chapters.size > 1 && chapters.any { !isSyntheticChapterTitle(it.first.title) }
    chapters.forEach { (ch, chLessons) ->
        val showHeader = chapters.size > 1 && !isSyntheticChapterTitle(ch.title)
        if (useFolders && showHeader) {
            val doneInCh = chLessons.count { uiState.lessonProgressMap[it.id]?.isCompleted == true }
            val frac = if (chLessons.isEmpty()) 0f else doneInCh.toFloat() / chLessons.size
            val isOpen = ch.key in openChapters
            item(key = "bch_${book.key}_${ch.key}", contentType = "chapter") {
                ExpandableFolderHeader(
                    title = ch.title,
                    subtitle = if (doneInCh > 0) "${faDigits(doneInCh)} از ${faDigits(chLessons.size)} درس خوانده‌شده"
                        else "${faDigits(chLessons.size)} درس",
                    icon = CalmSvgIcons.ChapterFolder,
                    tint = rawColor,
                    badge = "${faDigits(doneInCh)}/${faDigits(chLessons.size)}",
                    fraction = frac,
                    expanded = isOpen,
                    onToggle = { onToggleChapter(ch.key) },
                    tag = "book_chapter_folder_${ch.key.hashCode()}"
                )
            }
            if (isOpen) {
                lessonItems(chLessons, uiState, nav, rawColor, keyPrefix = "b${book.key}_")
            }
        } else {
            if (showHeader) {
                item(key = "bch_${book.key}_${ch.key}", contentType = "chapter") {
                    ChapterHeaderChip(ch.title, rawColor)
                }
            }
            lessonItems(chLessons, uiState, nav, rawColor, keyPrefix = "b${book.key}_")
        }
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
    if (m28Look()) { com.example.ui.m28.SectionTitle(title); return }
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
        shadowElevation = 0.dp,
        modifier = modifier.heightIn(min = 48.dp)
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
    val done = uiState.lessonProgressMap[l.id]?.isCompleted == true
    val isNext = !done && l.id == nextId
    val colors = MaterialTheme.colorScheme
    val m28 = m28Look()
    val tones = com.example.ui.m28.subjectTones(remember(l.id) { l.normalizedSubjectId() })
    val accent = if (m28) tones.text else readableAccent(rawColor)
    val success = CalmSuccess
    val lineColor = colors.outlineVariant.copy(alpha = 0.7f)
    val doneLine = success.copy(alpha = 0.55f)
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
            // m28: «معلم ۲۸» chapter disc — read = subject gradient + check, next = gradient + play, else tinted number
            if (m28) Box(
                Modifier.size(if (isNext) 36.dp else 32.dp).clip(CircleShape).then(
                    if (done || isNext) Modifier.bandBackground(tones, decor = false)
                    else Modifier.background(colors.surfaceContainerLow).background(accent.copy(alpha = 0.15f)).border(1.5.dp, accent.copy(alpha = 0.55f), CircleShape)
                ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    done -> Icon(Icons.Filled.Check, contentDescription = "تکمیل شده", tint = tones.onBand, modifier = Modifier.size(18.dp))
                    isNext -> Icon(Icons.Filled.PlayArrow, contentDescription = "درس بعدی", tint = tones.onBand, modifier = Modifier.size(20.dp))
                    else -> Text(faDigits(number), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Black, color = accent)
                }
            } else Surface(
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
                        done -> Icon(Icons.Filled.Check, contentDescription = "تکمیل شده", tint = contrastOn(success), modifier = Modifier.size(17.dp))
                        isNext -> Icon(Icons.Filled.PlayArrow, contentDescription = "درس بعدی", tint = contrastOn(accent), modifier = Modifier.size(19.dp))
                        else -> Text(faDigits(number), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.onSurfaceVariant)
                    }
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        CalmCard(
            modifier = Modifier.weight(1f).padding(vertical = 5.dp),
            onClick = { nav.openLesson(l.id) },
            accentBorder = if (m28) accent else null,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
fun PickSubjectScreen(
    forQuiz: Boolean,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    viewModel: com.example.ui.KonkoorViewModel? = null
) {
    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel?.ensurePracticeBankLoaded() }
    val summaries = remember(uiState.subjects, uiState.allLessons) {
        buildSubjectSummaries(uiState.subjects, uiState.allLessons, emptyMap())
    }
    var selectedCategory by rememberSaveable { mutableStateOf("ALL") }
    val bankLoading = if (forQuiz) uiState.allQuizQuestions.isEmpty() else uiState.allFlashcards.isEmpty()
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
    val pickSort = currentSubjectSort()
    val filtered = remember(available, selectedCategory, pickSort) {
        when (selectedCategory) {
            "ALL" -> available
            SubjectGroup.FINAL_EXAM.name -> available.filter { it.group == SubjectGroup.FINAL_EXAM || isFinalExamSubject(it.meta.id) }
            else -> available.filter { it.group.name == selectedCategory }
        }.sortedForList(pickSort)
    }
    val byGroup = remember(filtered) { filtered.groupBy { it.group } }
    val accent = MaterialTheme.colorScheme.primary
    var openPickKeys by rememberSaveable { mutableStateOf("") }
    val openPickGroups = remember(openPickKeys) {
        openPickKeys.split(',').filter { it.isNotBlank() }.toSet()
    }
    fun togglePickGroup(key: String) {
        openPickKeys = if (key in openPickGroups) openPickGroups.filter { it != key }.joinToString(",")
        else (openPickGroups + key).joinToString(",")
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp)) {
        item {
            BackHeader(
                title = if (forQuiz) "انتخاب درس برای آزمون" else "انتخاب درس برای فلش‌کارت",
                onBack = { nav.pop() }
            )
        }
        if (bankLoading) {
            item(key = "bank_loading") {
                QuietNote(if (forQuiz) "در حال آماده کردن آزمون‌ها…" else "در حال آماده کردن فلش‌کارت‌ها…")
                androidx.compose.material3.LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenPadding)
                )
            }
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
                            selectedLabelColor = contrastOn(gColor)
                        )
                    )
                }
            }
        }
        item(key = "pick_sort") { SubjectSortBar() }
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
                val forceOpen = selectedCategory != "ALL"
                val isOpen = forceOpen || group.name in openPickGroups
                item(key = "pick_hdr_${group.name}") {
                    if (forceOpen) {
                        CategorySectionHeader(
                            title = group.title,
                            icon = CalmSvgIcons.forCategory(group),
                            accent = CalmSvgIcons.colorForCategory(group)
                        )
                    } else {
                        ExpandableFolderHeader(
                            title = group.title,
                            icon = CalmSvgIcons.forCategory(group),
                            tint = CalmSvgIcons.colorForCategory(group),
                            badge = "${faDigits(list.size)} درس",
                            expanded = isOpen,
                            onToggle = { togglePickGroup(group.name) },
                            tag = "pick_folder_${group.name.lowercase()}"
                        )
                    }
                }
                if (isOpen) {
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
}

/** سرتیتر آرام «پایه از صفر»: بدون کادر تکراری، با خط پیشرفت باریک. */
@Composable
private fun FromZeroPathBanner(done: Int, total: Int, rawColor: Color, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val accent = readableAccent(rawColor)
    Column(modifier = modifier.fillMaxWidth().padding(top = 6.dp).testTag("from_zero_banner")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("پایه از صفر", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = accent)
                Spacer(Modifier.height(2.dp))
                Text(
                    "برای شروع بی‌نیاز از پیش‌زمینه",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                "${faDigits(done)} از ${faDigits(total)} گام",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = accent
            )
        }
        if (total > 0) {
            Spacer(Modifier.height(8.dp))
            ThinProgress(done.toFloat() / total, height = 4.dp, barColor = accent)
        }
    }
}


/* ───────────── v70 smoothness: subject page data, built off the UI thread ───────────── */

internal class SubjectDetailData(
    val source: List<ZeroLesson>,
    val lessons: List<ZeroLesson>,
    val zeroLessons: List<ZeroLesson>,
    val zeroBook: BookGroup?,
    val nonZeroBooks: List<BookGroup>,
    val zeroTracks: List<com.example.data.zeroacademy.ZeroTrack>,
)

internal object SubjectDetailCache {
    private val cache = java.util.concurrent.ConcurrentHashMap<String, SubjectDetailData>()

    fun ifReady(subjectId: String, source: List<ZeroLesson>): SubjectDetailData? =
        cache[subjectId]?.takeIf { it.source === source }

    /** v78.2 (شبیه StrictMode): چند بار مدل صفحهٔ درس روی ترد UI ساخته شد؛ باید ۰ بماند (EntrySmoothnessTest). */
    @Volatile var mainThreadBuilds: Int = 0
        private set

    private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO)
    private val inflight = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()

    /**
     * v78.2: ساخت مدل صفحهٔ درس در پس‌زمینه پیش از ورود (لمس کارت درس در «درس‌ها»، گرم‌کردن پس از آماده شدن فهرست)،
     * تا صفحه در اولین قاب گذار روی محتوای آماده باز شود و محتوا وسط انیمیشن جای اسکلت را نگیرد.
     */
    /** The global catalog instance (set by warmUiCaches): the source the subject page uses once the catalog is loaded. */
    @Volatile var globalSource: List<ZeroLesson>? = null

    fun prefetch(subjectId: String, source: List<ZeroLesson>? = null) {
        val src = source ?: globalSource ?: com.example.data.curriculum.FlashcardAndQuizBank.lessonsForSubjectIfReady(subjectId) ?: return
        if (src.isEmpty() || ifReady(subjectId, src) != null || !inflight.add(subjectId)) return
        scope.launch {
            try { runCatching { build(subjectId, src, com.example.data.curriculum.SubjectCatalog.getSubjectById(subjectId).shortTitle) } }
            finally { inflight.remove(subjectId) }
        }
    }

    fun build(subjectId: String, source: List<ZeroLesson>, shortTitle: String): SubjectDetailData {
        ifReady(subjectId, source)?.let { return it }
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) mainThreadBuilds++
        val lessons = subjectLessonsInOrder(subjectId, source)
        val books = buildBooks(subjectId, lessons, cacheable = FlashcardAndQuizBank.isGlobalCatalog(source))
        val zeroLessons = lessons.filter { it.isFromZeroFoundation() }
        // v78.1 crash fix: the zero book is always keyed SUB_ZERO (the key BookScreen opens). Arabic's «پایه از صفر» lessons
        // (arabic0-00-paye-*) carry grade G10, so buildBooks(...).firstOrNull() made a "G10" book — the same key as
        // «عربی، زبان قرآن ۱» — and the subject page's LazyColumn threw "Key src_G10 was already used" (app closed).
        val zeroBook = if (zeroLessons.isEmpty()) null
        else buildBooks(subjectId, zeroLessons, cacheable = false).singleOrNull()
            ?.takeIf { it.grade == com.example.data.curriculum.Grade.SUB_ZERO }
            ?: BookGroup(
                key = com.example.data.curriculum.Grade.SUB_ZERO.name,
                title = "پایه از صفر $shortTitle",
                caption = "${faDigits(zeroLessons.size)} درس پایه",
                grade = com.example.data.curriculum.Grade.SUB_ZERO,
                chapters = buildChapters(zeroLessons, alreadySorted = true),
                lessons = zeroLessons
            )
        val nonZeroBooks = books.filter { b -> b.grade != com.example.data.curriculum.Grade.SUB_ZERO && b.lessons.any { !it.isFromZeroFoundation() } }
        val tracks = runCatching { com.example.ui.zeroacademy.zeroTracksForSubject(subjectId) }.getOrDefault(emptyList())
        return SubjectDetailData(source, lessons, zeroLessons, zeroBook, nonZeroBooks, tracks).also { d ->
            // v78.2: the Moalem28 page model (books / other books / topics) is built here too, off the UI thread
            runCatching { M28SubjectModelCache.put(d) }
            cache[subjectId] = d
        }
    }
}


/**
 * v78.2 smoothness: the Moalem28 subject page model (books / other books / topics), built next to [SubjectDetailCache]
 * off the UI thread; [M28SubjectScreen] reads it (falls back to building it when absent).
 */
internal object M28SubjectModelCache {
    class Model(val books: List<BookGroup>, val otherBooks: List<BookGroup>, val topics: List<M28Topic>)
    private val byDetail = java.util.Collections.synchronizedMap(java.util.WeakHashMap<SubjectDetailData, Model>())
    fun put(d: SubjectDetailData) { byDetail[d] = Model(m28SubjectBooks(d), m28OtherBooks(d), m28SubjectTopics(d)) }
    fun get(d: SubjectDetailData?): Model? = d?.let { byDetail[it] }
}

/* ───────────── v78.1: opening a subject / book / lesson never closes the app on a data error ───────────── */

/** Logs a data error of a page that could not open (logcat tag MyAppCfuOpen); the page then shows [OpenErrorPage]. */
internal fun logOpenError(what: String, e: Throwable) {
    runCatching { android.util.Log.e("MyAppCfuOpen", "could not open $what", e) }
}

/** Error state of a page whose data could not be built (instead of crashing). */
@Composable
internal fun OpenErrorPage(title: String, nav: CalmNavigator) {
    Column(Modifier.fillMaxSize().testTag("open_error_page")) {
        BackHeader(title, onBack = { nav.pop() })
        com.example.ui.m28.EmptyState(
            com.example.ui.m28.AppIcons.Notes,
            "این صفحه باز نشد",
            "اطلاعات این بخش خطا داشت. برگرد و دوباره امتحان کن؛ اگر تکرار شد، از «تنظیمات › گزارش آخرین خطا» خبر بده.",
            MaterialTheme.colorScheme.error,
        )
    }
}
