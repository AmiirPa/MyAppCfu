package com.example.ui.wash

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.KonkoorUiState
import com.example.ui.calm.CalmNavigator
import com.example.ui.calm.EmptyStateView
import com.example.ui.calm.FarhangianHeroCard
import com.example.ui.calm.FoundationsEntryCard
import com.example.ui.calm.ModernSearchField
import com.example.ui.calm.OptionalLibraryEntryRow
import com.example.ui.calm.QuietNote
import com.example.ui.calm.Route
import com.example.ui.calm.StudyBadge
import com.example.ui.calm.SubjectGroup
import com.example.ui.calm.SubjectSummary
import com.example.ui.calm.buildSubjectSummaries
import com.example.ui.calm.cleanLessonTitle
import com.example.ui.calm.faDigits
import com.example.ui.calm.gradeCaption
import com.example.ui.calm.subjectStudyBadge
import com.example.ui.svgtext.Text

/*
 * «درس‌ها» در «موج رنگ»: هر درس یک بلوک رنگی بزرگ به رنگ خودش با تصویر برداری، نام درشت و نوار پیشرفت.
 * همان داده‌ها و همان ورودی‌های تب «دروس» مینیمال: جستجو (نام درس/فصل/مبحث + نتایج درس‌ها)، کارت فرهنگیان،
 * «پایه‌های لازم»، گروه‌های تخصصی/عمومی/نهایی/پایه، «دروس اختیاری» و «کتابخانهٔ اختیاری» زیر «بیشتر».
 */
@Composable
internal fun WashLessonsScreen(uiState: KonkoorUiState, nav: CalmNavigator) {
    val allSummaries = remember(uiState.subjects, uiState.allLessons, uiState.lessonProgressMap) {
        buildSubjectSummaries(uiState.subjects, uiState.allLessons, uiState.lessonProgressMap)
    }
    val farhangian = remember(allSummaries) { allSummaries.firstOrNull { it.meta.id == "farhangian" } }
    val summaries = remember(allSummaries) { allSummaries.filter { it.meta.id != "farhangian" } }
    var query by rememberSaveable { mutableStateOf("") }
    var moreOpen by rememberSaveable { mutableStateOf(false) }
    val q = query.trim()
    val filtered = remember(summaries, q) {
        if (q.isEmpty()) summaries else summaries.filter { s ->
            s.meta.shortTitle.contains(q, true) || s.meta.title.contains(q, true) || s.meta.subtitle.contains(q, true) ||
                s.chapters.any { it.title.contains(q, true) } || s.lessons.any { it.title.contains(q, true) }
        }
    }
    val matching = remember(summaries, q) {
        if (q.length < 2) emptyList()
        else summaries.asSequence()
            .flatMap { s -> s.lessons.asSequence().map { l -> s.meta.shortTitle to l } }
            .filter { (_, l) -> l.title.contains(q, true) }
            .take(25).toList()
    }
    val byGroup = remember(filtered) { filtered.groupBy { it.group } }
    val optionalOnly = remember(filtered) {
        filtered.filter { it.group != SubjectGroup.FARHANGIAN && subjectStudyBadge(it.meta.id) == StudyBadge.OPTIONAL && it.group == SubjectGroup.FINAL_EXAM }
    }
    val optionalIds = remember(optionalOnly) { optionalOnly.mapTo(HashSet()) { it.meta.id } }
    val dark = LocalWashDark.current

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val cols = when {
            maxWidth >= 680.dp -> 3
            maxWidth >= 360.dp -> 2
            else -> 1
        }
        LazyColumn(
            Modifier.fillMaxSize().testTag("calm_subjects_screen"),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item(key = "title") {
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("درس‌ها", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground)
                        Text("دهم تا دوازدهم انسانی · کنکور ۱۴۰۶ و نهایی", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    WashIllustration("library", LocalWashColors.current ?: WashPalette.colors("lessons", dark), Modifier.size(72.dp))
                }
            }
            item(key = "search") {
                ModernSearchField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = "جستجو در نام درس، فصل یا مبحث…",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp).testTag("subjects_search_input")
                )
            }
            if (q.isEmpty()) {
                farhangian?.let { fs -> item(key = "farhangian") { FarhangianHeroCard(fs, onClick = { nav.push(Route.Subject(fs.meta.id)) }) } }
                item(key = "foundations") { FoundationsEntryCard(uiState, onClick = { nav.push(Route.Foundations) }) }
            }
            if (matching.isNotEmpty()) {
                item(key = "results_h") { WashSectionTitle("نتایج جستجو (${faDigits(matching.size)})") }
                items(matching, key = { "res_${it.second.id}" }) { (subjectTitle, lesson) ->
                    val sid = remember(lesson.id) { lesson.normalizedSubjectId() }
                    val wc = remember(sid, dark) { WashPalette.colors(sid, dark) }
                    val done = uiState.lessonProgressMap[lesson.id]?.isCompleted == true
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 5.dp)
                            .clip(WashShapes.m)
                            .background(wc.bgDeep)
                            .clickable { nav.openLesson(lesson.id) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WashIllustration(sid, wc, Modifier.size(48.dp), idle = false)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(cleanLessonTitle(lesson.title), style = MaterialTheme.typography.titleSmall, color = wc.ink, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            Text(
                                "$subjectTitle • ${gradeCaption(lesson.grade)}" + if (done) " • خوانده شد" else "",
                                style = MaterialTheme.typography.labelMedium, color = wc.inkSoft, maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            SubjectGroup.entries.forEach { group ->
                val inGroup = byGroup[group].orEmpty().filter { it.meta.id !in optionalIds }
                if (inGroup.isNotEmpty()) {
                    item(key = "g_${group.name}") { WashSectionTitle("${group.title} (${faDigits(inGroup.size)})") }
                    subjectBlocks(inGroup, cols, "b_${group.name}_", dark) { s -> nav.push(Route.Subject(s.meta.id)) }
                }
            }
            if (q.isEmpty()) {
                item(key = "more") {
                    WashGhostButton(
                        text = if (moreOpen) "بستن «بیشتر»" else "بیشتر: دروس اختیاری و ${com.example.data.catalog.OptionalLibrary1406.TITLE}",
                        onClick = { moreOpen = !moreOpen },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp).testTag("subjects_more_toggle")
                    )
                }
            }
            if (optionalOnly.isNotEmpty() && (q.isNotEmpty() || moreOpen)) {
                item(key = "g_opt") { WashSectionTitle("دروس اختیاری (${faDigits(optionalOnly.size)})") }
                subjectBlocks(optionalOnly, cols, "opt_", dark) { s -> nav.push(Route.Subject(s.meta.id)) }
            }
            if (summaries.isEmpty()) {
                item { QuietNote("در حال آماده کردن درس‌ها…") }
            } else if (filtered.isEmpty() && matching.isEmpty()) {
                item { EmptyStateView("درسی یا مبحثی با این عبارت پیدا نشد.") }
            }
            if (q.isEmpty() && moreOpen) {
                item(key = "optlib") { OptionalLibraryEntryRow(onClick = { nav.push(Route.OptionalLibrary(null)) }) }
            }
        }
    }
}

private fun LazyListScope.subjectBlocks(
    list: List<SubjectSummary>,
    cols: Int,
    prefix: String,
    dark: Boolean,
    onOpen: (SubjectSummary) -> Unit
) {
    val rows = list.chunked(cols)
    rows.forEachIndexed { i, row ->
        item(key = prefix + i + "_" + row.first().meta.id) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { s -> WashSubjectBlock(s, dark, Modifier.weight(1f)) { onOpen(s) } }
                repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** بلوک رنگی یک درس: زمینهٔ موجی همان درس، تصویر برداری، نام درشت و پیشرفت. */
@Composable
private fun WashSubjectBlock(s: SubjectSummary, dark: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val wc = remember(s.meta.id, dark) { WashPalette.colors(s.meta.id, dark) }
    Column(
        modifier
            .clip(WashShapes.l)
            .washBackground(wc)
            .border(2.dp, wc.line.copy(alpha = 0.55f), WashShapes.l)
            .clickable(role = Role.Button) { onClick() }
            .heightIn(min = 150.dp)
            .padding(12.dp)
            .testTag("subject_${s.meta.id}")
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Text(
                s.meta.shortTitle,
                style = MaterialTheme.typography.titleLarge,
                color = wc.ink,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            WashIllustration(s.meta.id, wc, Modifier.size(64.dp), idle = false)
        }
        Spacer(Modifier.weight(1f, fill = false))
        Spacer(Modifier.height(6.dp))
        Text(
            "${faDigits(s.done)} از ${faDigits(s.total)} درس · ${faDigits(s.chapterCount)} فصل",
            style = MaterialTheme.typography.labelMedium,
            color = wc.inkSoft,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(6.dp))
        WashProgressBar(s.fraction, color = wc.primary)
    }
}

