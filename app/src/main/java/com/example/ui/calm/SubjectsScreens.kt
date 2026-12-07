package com.example.ui.calm

import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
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

/**
 * فهرست دسته‌بندی‌شده و مدرن دروس با آیکون و رنگ اختصاصی هر درس — بدون پنجرهٔ بازشو.
 */
@Composable
fun SubjectsScreen(uiState: KonkoorUiState, nav: CalmNavigator) {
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
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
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
        items(list, key = { keyPrefix + it.meta.id }) { s -> SubjectDirectoryRow(s, onOpenSubject = { onOpen(s) }) }
    } else {
        val rows = list.chunked(columns)
        items(rows, key = { r -> keyPrefix + r.joinToString("+") { it.meta.id } }) { r ->
            Row(Modifier.fillMaxWidth().padding(horizontal = ScreenPadding / 2)) {
                r.forEach { s ->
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
 * صفحهٔ یک درس (سطح ۱ سلسله‌مراتب): خلاصهٔ پیشرفت، حفظی‌ها و ابزارهای درس،
 * سپس «کتاب‌ها» به تفکیک دوره (پیش‌نیاز / ابتدایی / متوسطهٔ اول / متوسطهٔ دوم).
 * درس ← کتاب/پایه ← فصل ← درس
 */
@Composable
fun SubjectDetailScreen(subjectId: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val lessons = remember(subjectId, uiState.allLessons) { subjectLessonsInOrder(subjectId, uiState.allLessons) }
    val books = remember(subjectId, lessons) { buildBooks(subjectId, lessons, cacheable = uiState.allLessons === FlashcardAndQuizBank.allLessons) }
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
                SectionHeader(only.title)
                StudyBadgePills(bookStudyBadges(subjectId, only.grade), Modifier.padding(horizontal = ScreenPadding))
                bookEditionLabel(only.grade)?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = ScreenPadding))
                }
            }
            bookLessonItems(only, uiState, nav, meta.color)
        } else if (bookList.isNotEmpty()) {
            item(key = "books_h", contentType = "section") { SectionHeader("کتاب‌ها") }
            item(key = "books_g", contentType = "books") {
                GroupCard {
                    bookList.forEachIndexed { i, b ->
                        val bLessons = remember(b.key) { b.lessons.filterNot { it.isFromZeroFoundation() } }
                        val bDone = remember(b.key, progress) { bLessons.count { progress[it.id]?.isCompleted == true } }
                        GroupRow(
                            title = b.title,
                            subtitle = listOfNotNull(
                                bookEditionLabel(b.grade),
                                if (bDone > 0) "${faDigits(bDone)} از ${faDigits(bLessons.size)} درس" else "${faDigits(bLessons.size)} درس"
                            ).joinToString(" · "),
                            leading = { BookBadge(b.grade, meta.color) },
                            trailingText = studyBadgesText(bookStudyBadges(subjectId, b.grade)),
                            onClick = { nav.push(Route.Book(subjectId, b.key)) },
                            modifier = Modifier.testTag("book_${subjectId}_${b.key}")
                        )
                        if (i < bookList.lastIndex) GroupDivider()
                    }
                }
            }
        }
    }
}

/** کارت بالای صفحهٔ درس: تخت و تُنال با رنگ ملایم همان درس. */
@Composable
private fun BookBadge(grade: com.example.data.curriculum.Grade, rawColor: Color) {
    val accent = readableAccent(rawColor)
    Box(
        // Graphics Pro (2): نشان پایهٔ کتاب با گرادیان نرم همان رنگ درس و خط مویی
        modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp))
            .background(Brush.linearGradient(listOf(rawColor.copy(alpha = 0.22f), rawColor.copy(alpha = 0.07f))))
            .border(0.8.dp, rawColor.copy(alpha = 0.28f), RoundedCornerShape(12.dp)),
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

/** سطح ۲: یک کتاب ← همهٔ درس‌ها (فصل‌ها فقط سرتیتر داخل فهرست‌اند؛ دیگر صفحهٔ جدا ندارند). */
@Composable
fun BookScreen(subjectId: String, bookKey: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val book = remember(subjectId, bookKey, uiState.allLessons) {
        val lessons = subjectLessonsInOrder(subjectId, uiState.allLessons)
        buildBooks(subjectId, lessons, cacheable = uiState.allLessons === FlashcardAndQuizBank.allLessons).firstOrNull { it.key == bookKey }
    }
    LazyColumn(modifier = Modifier.fillMaxSize().testTag("book_screen"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item(key = "hdr", contentType = "hdr") {
            BackHeader(
                title = book?.title ?: meta.shortTitle,
                subtitle = book?.let { b -> listOfNotNull(bookEditionLabel(b.grade), "${faDigits(b.lessons.size)} درس").joinToString(" · ") },
                onBack = { nav.pop() }
            )
            Breadcrumbs(subjectCrumbs(nav, subjectId, meta.shortTitle) + Crumb(book?.title ?: "کتاب", null))
            book?.let { StudyBadgePills(bookStudyBadges(subjectId, it.grade), Modifier.padding(horizontal = ScreenPadding, vertical = 4.dp)) }
        }
        if (book == null) {
            item { QuietNote("این کتاب پیدا نشد.") }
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
    val accent = readableAccent(rawColor)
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

/** سرتیتر مصوّر «پایه از صفر»: مسیر سنگ‌چین با گام‌های طی‌شده. */
@Composable
private fun FromZeroPathBanner(done: Int, total: Int, rawColor: Color, modifier: Modifier = Modifier) {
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
