package com.example.ui.calm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.MaterialTheme
import com.example.ui.svgtext.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import com.example.data.memorization.LessonMemo
import com.example.data.memorization.MemoGroup
import com.example.data.memorization.MemoItem
import com.example.data.memorization.MemoKind
import com.example.data.memorization.MemorizationCatalog
import com.example.ui.KonkoorUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/*
 * «حفظ‌کردنی‌ها» — کامل و تفکیک‌شده برای همهٔ دروس و تک‌تک درس‌ها:
 *   ۱) فهرست جامع دروس (تخصصی، عمومی، نهایی، فرهنگیان، پایه و دروس مدرسه) + جستجو و فیلتر نوع (فرمول، آیه، تاریخ، واژه...)
 *   ۲) صفحهٔ اختصاصی «حفظ‌کردنی‌های هر درس»: مباحث قطعی، رمزهای طلایی، فلش‌کارت‌ها و حفظی‌های هر فصل/درس
 *   ۳) حالت خودآزمایی (پنهان کردن جواب)، فیلتر «فقط حفظ‌نشده‌ها» و تیک زدن موردی/گروهی
 */

/** شمارش سبک (یکتا) برای فهرست‌ها؛ نتیجه کش می‌شود. */
fun ZeroLesson.memoItemCount(): Int = LessonMemo.countFor(this)

private data class SearchHit(
    val subjectId: String,
    val scope: String,
    val source: String,
    val kind: MemoKind,
    val item: MemoItem
)

private data class SubjectMemoRow(
    val subjectId: String,
    val group: SubjectGroup,
    val essentialsCount: Int,
    val flashcardCount: Int,
    val lessonsWithMemo: Int,
    val allKeys: List<String>
) {
    val total: Int get() = allKeys.size
}

/** نمایهٔ جستجو و دسته‌بندی همهٔ حفظ‌کردنی‌ها (یک بار در پس‌زمینه ساخته می‌شود). */
private object MemoSearchIndex {
    @Volatile private var cached: List<SearchHit>? = null
    fun get(lessons: List<ZeroLesson>): List<SearchHit> = cached ?: synchronized(this) {
        cached ?: buildList {
            SubjectCatalog.subjects.forEach { meta ->
                MemorizationCatalog.subjectEssentials(meta.id).forEach { g ->
                    g.items.forEach { add(SearchHit(meta.id, SCOPE_ESS + meta.id, "${meta.shortTitle} • ${g.title}", g.kind, it)) }
                }
                LessonMemo.goldenCodes(meta.id)?.let { g ->
                    g.items.forEach { add(SearchHit(meta.id, SCOPE_ESS + meta.id, "${meta.shortTitle} • رمزهای طلایی", g.kind, it)) }
                }
                LessonMemo.flashcardItems(meta.id).forEach {
                    add(SearchHit(meta.id, SCOPE_FLASH + meta.id, "${meta.shortTitle} • فلش‌کارت", MemoKind.WORDS, it))
                }
            }
            lessons.forEach { l ->
                val sid = l.normalizedSubjectId()
                LessonMemo.groupsFor(l, enrich = false).forEach { g ->
                    g.items.forEach { add(SearchHit(sid, l.id, l.title, g.kind, it)) }
                }
            }
        }.also { cached = it }
    }
}

/* ───────────── ۱) مرکز جامع «حفظ‌کردنی‌ها» به تفکیک هر درس ───────────── */

@Composable
fun MemorizeHubScreen(uiState: KonkoorUiState, nav: CalmNavigator) {
    if (com.example.ui.theme.isMinimalUi()) MemorizeHubScreenMinimal(uiState = uiState, nav = nav) else MemorizeHubScreenClassic(uiState = uiState, nav = nav)
}

@Composable
private fun MemorizeHubScreenClassic(uiState: KonkoorUiState, nav: CalmNavigator) {
    val prefs = LocalCalmPrefs.current
    val store = rememberMemorizedStore()
    val allLessons = uiState.allLessons
    val lessonById = remember(allLessons) {
        if (FlashcardAndQuizBank.isGlobalCatalog(allLessons)) FlashcardAndQuizBank.lessonsById else allLessons.associateBy { it.id }
    }
    val next = remember(prefs.startStage, allLessons, uiState.lessonProgressMap) {
        buildPathState(prefs.startStage, allLessons, lessonById, uiState.lessonProgressMap).nextLesson
    }

    val rows by produceState<List<SubjectMemoRow>?>(null, allLessons) {
        value = withContext(Dispatchers.Default) {
            val bySubject = if (FlashcardAndQuizBank.isGlobalCatalog(allLessons)) {
                FlashcardAndQuizBank.lessonsBySubjectSorted
            } else {
                allLessons.groupBy { it.normalizedSubjectId() }
            }
            SubjectCatalog.subjects.mapNotNull { meta ->
                val lessons = bySubject[meta.id].orEmpty()
                val essCount = MemorizationCatalog.subjectEssentialCount(meta.id) +
                    (LessonMemo.goldenCodes(meta.id)?.items?.size ?: 0)
                val flashCount = LessonMemo.flashcards(meta.id).size
                val lessonsWithMemo = lessons.count { LessonMemo.countFor(it) > 0 }
                val keys = LessonMemo.subjectAllKeys(meta.id, lessons)
                if (keys.isEmpty()) null
                else SubjectMemoRow(
                    subjectId = meta.id,
                    group = subjectGroupOf(meta.id),
                    essentialsCount = essCount,
                    flashcardCount = flashCount,
                    lessonsWithMemo = lessonsWithMemo,
                    allKeys = keys
                )
            }
        }
    }

    var query by rememberSaveable { mutableStateOf("") }
    var selectedKindName by rememberSaveable { mutableStateOf<String?>(null) }
    var recallMode by rememberSaveable { mutableStateOf(false) }
    var onlyUnlearned by rememberSaveable { mutableStateOf(false) }
    val selectedKind = remember(selectedKindName) { selectedKindName?.let { runCatching { MemoKind.valueOf(it) }.getOrNull() } }
    val q = query.trim()
    val isFiltering = q.length >= 2 || selectedKind != null

    val hits by produceState<List<SearchHit>>(emptyList(), q, selectedKind, onlyUnlearned, allLessons, store.keys) {
        value = if (!isFiltering) emptyList() else withContext(Dispatchers.Default) {
            MemoSearchIndex.get(allLessons).asSequence()
                .filter { h ->
                    val kindOk = selectedKind == null || h.kind == selectedKind
                    if (!kindOk) return@filter false
                    val unlearnedOk = !onlyUnlearned || !store.isMemorized(LessonMemo.itemKey(h.scope, h.item))
                    if (!unlearnedOk) return@filter false
                    q.length < 2 || com.example.ui.math.MathEngine.matches(h.item.title, q) ||
                        com.example.ui.math.MathEngine.matches(h.item.detail, q) ||
                        h.source.contains(q, ignoreCase = true)
                }
                .take(80)
                .toList()
        }
    }

    val totalAll = remember(rows) { rows?.sumOf { it.total } ?: 0 }
    val doneAll = remember(rows, store.keys) {
        val list = rows ?: return@remember 0
        list.sumOf { LessonMemo.countMemorizedKeys(it.allKeys, store.keys) }
    }
    val heroAccent = MaterialTheme.colorScheme.tertiary

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("memorize_hub_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item(key = "hdr") {
            com.example.ui.calm.art.IllustratedHero(
                title = "حفظ‌کردنی‌ها",
                subtitle = "هرچیزی که قطعا باید حفظ کنی؛ در بخش هر درس",
                accent = heroAccent,
                onBack = { nav.pop() },
                tag = "memorize_hero",
                modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 12.dp, bottom = 4.dp),
                art = { m -> com.example.ui.calm.art.PageFlipBookArt(m, accent = heroAccent) },
                footer = {
                    if (totalAll > 0) {
                        Text(
                            text = "${faDigits(doneAll)} از ${faDigits(totalAll)} مورد حفظ شده",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = androidx.compose.ui.graphics.Color.White
                        )
                        Spacer(Modifier.height(8.dp))
                        com.example.ui.calm.art.HeroBar(doneAll.toFloat() / totalAll)
                    } else {
                        com.example.ui.calm.art.HeroStats(
                            listOf(
                                "۱" to "قطعی و امتحانی",
                                "۲" to "خودآزمایی فعال",
                                "۳" to "حفظ شد؟ تیک بزن"
                            )
                        )
                    }
                }
            )
        }
        item(key = "search") {
            ModernSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "جستجو در همهٔ حفظ‌کردنی‌ها (فرمول، آیه، واژه، تاریخ…)",
                modifier = Modifier
                    .padding(horizontal = ScreenPadding, vertical = 6.dp)
                    .testTag("memo_search")
            )
        }
        item(key = "kind_filter") {
            MemoKindFilterRow(
                availableKinds = MemoKind.entries,
                selectedKind = selectedKind,
                onSelectKind = { selectedKindName = it?.name },
                accent = readableAccent(heroAccent)
            )
        }
        if (isFiltering) {
            item(key = "controls") {
                MemoStudyControlsRow(
                    recallMode = recallMode,
                    onToggleRecall = { recallMode = !recallMode },
                    onlyUnlearned = onlyUnlearned,
                    onToggleUnlearned = { onlyUnlearned = !onlyUnlearned },
                    accent = readableAccent(heroAccent)
                )
            }
            item(key = "hits_h") {
                SectionHeader(if (hits.isEmpty()) "موردی پیدا نشد" else "نتیجه‌ها (${faDigits(hits.size)})")
            }
            items(hits, key = { "hit_${it.scope}_${it.item.title.hashCode()}_${it.item.detail.hashCode()}" }) { h ->
                val color = SubjectCatalog.getSubjectById(h.subjectId).color
                MemoStandaloneCard(
                    source = "${h.source} • ${h.kind.label}",
                    item = h.item,
                    scope = h.scope,
                    rawColor = color,
                    store = store,
                    recallMode = recallMode,
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 5.dp),
                    onOpen = {
                        when {
                            h.scope.startsWith(SCOPE_ESS) -> nav.push(Route.Memorize(h.subjectId))
                            else -> nav.push(Route.LessonMemorize(h.scope))
                        }
                    }
                )
            }
            return@LazyColumn
        }
        item(key = "memo_book") {
            SectionHeader("دفترچهٔ کتاب‌محور")
            MemoBookEntryCard(subjectId = null, nav = nav)
        }
        if (next != null) {
            item(key = "next") {
                SectionHeader("پیش از درس بعدی‌ات")
                val subj = remember(next.id) { SubjectCatalog.getSubjectById(next.normalizedSubjectId()) }
                GroupCard {
                    GroupRow(
                        title = next.title,
                        subtitle = "${subj.shortTitle} • ${faDigits(next.memoItemCount())} مورد حفظ‌کردنی",
                        leading = { SubjectSvgBadge(subjectId = subj.id, size = 36.dp, iconSize = 19.dp) },
                        onClick = { nav.push(Route.LessonMemorize(next.id)) }
                    )
                }
            }
        }
        val list = rows
        if (list == null) {
            item(key = "loading") {
                Column(Modifier.padding(ScreenPadding), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SkeletonBlock(height = 60.dp)
                    SkeletonBlock(height = 60.dp)
                    SkeletonBlock(height = 60.dp)
                }
            }
        } else {
            val byGroup = list.groupBy { it.group }
            SubjectGroup.entries.forEach { group ->
                val inGroup = byGroup[group].orEmpty()
                if (inGroup.isNotEmpty()) {
                    item(key = "memo_g_${group.name}") {
                        SectionHeader("${group.title} (${faDigits(inGroup.size)})")
                        GroupCard {
                            inGroup.forEachIndexed { i, r ->
                                val meta = SubjectCatalog.getSubjectById(r.subjectId)
                                val doneInSubj = LessonMemo.countMemorizedKeys(r.allKeys, store.keys)
                                val subtitle = buildString {
                                    append("${faDigits(r.essentialsCount)} قطعی")
                                    if (r.flashcardCount > 0) append(" • ${faDigits(r.flashcardCount)} کارت")
                                    if (r.lessonsWithMemo > 0) append(" • ${faDigits(r.lessonsWithMemo)} درس")
                                }
                                GroupRow(
                                    title = meta.shortTitle,
                                    subtitle = subtitle,
                                    leading = { SubjectSvgBadge(subjectId = meta.id, size = 36.dp, iconSize = 19.dp) },
                                    trailingText = if (doneInSubj > 0) "${faDigits(doneInSubj)}/${faDigits(r.total)}" else "${faDigits(r.total)} مورد",
                                    onClick = { nav.push(Route.Memorize(meta.id)) },
                                    modifier = Modifier.testTag("memo_subject_${meta.id}")
                                )
                                if (i < inGroup.lastIndex) GroupDivider()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemorizeHubScreenMinimal(uiState: KonkoorUiState, nav: CalmNavigator) {
    val prefs = LocalCalmPrefs.current
    val store = rememberMemorizedStore()
    val allLessons = uiState.allLessons
    val lessonById = remember(allLessons) {
        if (FlashcardAndQuizBank.isGlobalCatalog(allLessons)) FlashcardAndQuizBank.lessonsById else allLessons.associateBy { it.id }
    }
    val next = remember(prefs.startStage, allLessons, uiState.lessonProgressMap) {
        buildPathState(prefs.startStage, allLessons, lessonById, uiState.lessonProgressMap).nextLesson
    }

    val rows by produceState<List<SubjectMemoRow>?>(null, allLessons) {
        value = withContext(Dispatchers.Default) {
            val bySubject = if (FlashcardAndQuizBank.isGlobalCatalog(allLessons)) {
                FlashcardAndQuizBank.lessonsBySubjectSorted
            } else {
                allLessons.groupBy { it.normalizedSubjectId() }
            }
            SubjectCatalog.subjects.mapNotNull { meta ->
                val lessons = bySubject[meta.id].orEmpty()
                val essCount = MemorizationCatalog.subjectEssentialCount(meta.id) +
                    (LessonMemo.goldenCodes(meta.id)?.items?.size ?: 0)
                val flashCount = LessonMemo.flashcards(meta.id).size
                val lessonsWithMemo = lessons.count { LessonMemo.countFor(it) > 0 }
                val keys = LessonMemo.subjectAllKeys(meta.id, lessons)
                if (keys.isEmpty()) null
                else SubjectMemoRow(
                    subjectId = meta.id,
                    group = subjectGroupOf(meta.id),
                    essentialsCount = essCount,
                    flashcardCount = flashCount,
                    lessonsWithMemo = lessonsWithMemo,
                    allKeys = keys
                )
            }
        }
    }

    var query by rememberSaveable { mutableStateOf("") }
    var selectedKindName by rememberSaveable { mutableStateOf<String?>(null) }
    var recallMode by rememberSaveable { mutableStateOf(false) }
    var onlyUnlearned by rememberSaveable { mutableStateOf(false) }
    val selectedKind = remember(selectedKindName) { selectedKindName?.let { runCatching { MemoKind.valueOf(it) }.getOrNull() } }
    val q = query.trim()
    val isFiltering = q.length >= 2 || selectedKind != null

    val hits by produceState<List<SearchHit>>(emptyList(), q, selectedKind, onlyUnlearned, allLessons, store.keys) {
        value = if (!isFiltering) emptyList() else withContext(Dispatchers.Default) {
            MemoSearchIndex.get(allLessons).asSequence()
                .filter { h ->
                    val kindOk = selectedKind == null || h.kind == selectedKind
                    if (!kindOk) return@filter false
                    val unlearnedOk = !onlyUnlearned || !store.isMemorized(LessonMemo.itemKey(h.scope, h.item))
                    if (!unlearnedOk) return@filter false
                    q.length < 2 || com.example.ui.math.MathEngine.matches(h.item.title, q) ||
                        com.example.ui.math.MathEngine.matches(h.item.detail, q) ||
                        h.source.contains(q, ignoreCase = true)
                }
                .take(80)
                .toList()
        }
    }

    val totalAll = remember(rows) { rows?.sumOf { it.total } ?: 0 }
    val doneAll = remember(rows, store.keys) {
        val list = rows ?: return@remember 0
        list.sumOf { LessonMemo.countMemorizedKeys(it.allKeys, store.keys) }
    }
    val heroAccent = MaterialTheme.colorScheme.tertiary

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("memorize_hub_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item(key = "hdr") {
            com.example.ui.calm.art.IllustratedHero(
                title = "حفظ‌کردنی‌ها",
                subtitle = "هرچیزی که قطعا باید حفظ کنی؛ در بخش هر درس",
                accent = heroAccent,
                onBack = { nav.pop() },
                tag = "memorize_hero",
                modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 12.dp, bottom = 4.dp),
                footer = {
                    if (totalAll > 0) {
                        Text(
                            text = "${faDigits(doneAll)} از ${faDigits(totalAll)} مورد حفظ شده",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(8.dp))
                        com.example.ui.calm.art.HeroBar(doneAll.toFloat() / totalAll)
                    } else {
                        com.example.ui.calm.art.HeroStats(
                            listOf(
                                "۱" to "قطعی و امتحانی",
                                "۲" to "خودآزمایی فعال",
                                "۳" to "حفظ شد؟ تیک بزن"
                            )
                        )
                    }
                }
            )
        }
        item(key = "search") {
            ModernSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "جستجو در همهٔ حفظ‌کردنی‌ها (فرمول، آیه، واژه، تاریخ…)",
                modifier = Modifier
                    .padding(horizontal = ScreenPadding, vertical = 6.dp)
                    .testTag("memo_search")
            )
        }
        item(key = "kind_filter") {
            MemoKindFilterRow(
                availableKinds = MemoKind.entries,
                selectedKind = selectedKind,
                onSelectKind = { selectedKindName = it?.name },
                accent = readableAccent(heroAccent)
            )
        }
        if (isFiltering) {
            item(key = "controls") {
                MemoStudyControlsRow(
                    recallMode = recallMode,
                    onToggleRecall = { recallMode = !recallMode },
                    onlyUnlearned = onlyUnlearned,
                    onToggleUnlearned = { onlyUnlearned = !onlyUnlearned },
                    accent = readableAccent(heroAccent)
                )
            }
            item(key = "hits_h") {
                SectionHeader(if (hits.isEmpty()) "موردی پیدا نشد" else "نتیجه‌ها (${faDigits(hits.size)})")
            }
            items(hits, key = { "hit_${it.scope}_${it.item.title.hashCode()}_${it.item.detail.hashCode()}" }) { h ->
                val color = SubjectCatalog.getSubjectById(h.subjectId).color
                MemoStandaloneCard(
                    source = "${h.source} • ${h.kind.label}",
                    item = h.item,
                    scope = h.scope,
                    rawColor = color,
                    store = store,
                    recallMode = recallMode,
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 5.dp),
                    onOpen = {
                        when {
                            h.scope.startsWith(SCOPE_ESS) -> nav.push(Route.Memorize(h.subjectId))
                            else -> nav.push(Route.LessonMemorize(h.scope))
                        }
                    }
                )
            }
            return@LazyColumn
        }
        item(key = "memo_book") {
            SectionHeader(MinimalNames.MEMO_BOOK_VIEW)
            MemoBookEntryCard(subjectId = null, nav = nav)
        }
        if (next != null) {
            item(key = "next") {
                SectionHeader("پیش از درس بعدی‌ات")
                val subj = remember(next.id) { SubjectCatalog.getSubjectById(next.normalizedSubjectId()) }
                GroupCard {
                    GroupRow(
                        title = next.title,
                        subtitle = "${subj.shortTitle} • ${faDigits(next.memoItemCount())} مورد حفظ‌کردنی",
                        leading = { SubjectSvgBadge(subjectId = subj.id, size = 36.dp, iconSize = 19.dp) },
                        onClick = { nav.push(Route.LessonMemorize(next.id)) }
                    )
                }
            }
        }
        val list = rows
        if (list == null) {
            item(key = "loading") {
                Column(Modifier.padding(ScreenPadding), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SkeletonBlock(height = 60.dp)
                    SkeletonBlock(height = 60.dp)
                    SkeletonBlock(height = 60.dp)
                }
            }
        } else {
            val byGroup = list.groupBy { it.group }
            SubjectGroup.entries.forEach { group ->
                val inGroup = byGroup[group].orEmpty()
                if (inGroup.isNotEmpty()) {
                    item(key = "memo_g_${group.name}") {
                        SectionHeader("${group.title} (${faDigits(inGroup.size)})")
                        GroupCard {
                            inGroup.forEachIndexed { i, r ->
                                val meta = SubjectCatalog.getSubjectById(r.subjectId)
                                val doneInSubj = LessonMemo.countMemorizedKeys(r.allKeys, store.keys)
                                val subtitle = buildString {
                                    append("${faDigits(r.essentialsCount)} قطعی")
                                    if (r.flashcardCount > 0) append(" • ${faDigits(r.flashcardCount)} کارت")
                                    if (r.lessonsWithMemo > 0) append(" • ${faDigits(r.lessonsWithMemo)} درس")
                                }
                                GroupRow(
                                    title = meta.shortTitle,
                                    subtitle = subtitle,
                                    leading = { SubjectSvgBadge(subjectId = meta.id, size = 36.dp, iconSize = 19.dp) },
                                    trailingText = if (doneInSubj > 0) "${faDigits(doneInSubj)}/${faDigits(r.total)}" else "${faDigits(r.total)} مورد",
                                    onClick = { nav.push(Route.Memorize(meta.id)) },
                                    modifier = Modifier.testTag("memo_subject_${meta.id}")
                                )
                                if (i < inGroup.lastIndex) GroupDivider()
                            }
                        }
                    }
                }
            }
        }
    }
}

/* ───────────── ۲) بخش اختصاصی «حفظ‌کردنی‌های هر درس» ───────────── */

@Composable
fun SubjectMemorizeScreen(subjectId: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    if (com.example.ui.theme.isMinimalUi()) SubjectMemorizeScreenMinimal(subjectId = subjectId, uiState = uiState, nav = nav) else SubjectMemorizeScreenClassic(subjectId = subjectId, uiState = uiState, nav = nav)
}

@Composable
private fun SubjectMemorizeScreenClassic(subjectId: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val store = rememberMemorizedStore()
    val essentials = remember(subjectId) { MemorizationCatalog.subjectEssentials(subjectId) }
    val golden = remember(subjectId) { LessonMemo.goldenCodes(subjectId) }
    val flashCount = rememberFlashCount(subjectId)
    val subjectLessons = remember(subjectId, uiState.allLessons) { subjectLessonsInOrder(subjectId, uiState.allLessons) }

    val books by produceState<List<Pair<BookGroup, List<Pair<ChapterGroup, List<Pair<ZeroLesson, Int>>>>>>?>(null, subjectId, subjectLessons) {
        value = withContext(Dispatchers.Default) {
            buildBooks(subjectId, subjectLessons, cacheable = FlashcardAndQuizBank.isGlobalCatalog(uiState.allLessons)).map { b ->
                b to b.chapters.map { ch -> ch to ch.lessons.map { it to LessonMemo.countFor(it) }.filter { it.second > 0 } }.filter { it.second.isNotEmpty() }
            }.filter { it.second.isNotEmpty() }
        }
    }
    val allSubjectKeys by produceState<List<String>?>(null, subjectId, subjectLessons) {
        value = withContext(Dispatchers.Default) { LessonMemo.subjectAllKeys(subjectId, subjectLessons) }
    }

    val essScope = SCOPE_ESS + subjectId
    val allCoreGroups = remember(essentials, golden) {
        if (golden != null) essentials + golden else essentials
    }
    val availableKinds = remember(allCoreGroups) {
        allCoreGroups.map { it.kind }.distinct()
    }

    var searchQuery by rememberSaveable(subjectId) { mutableStateOf("") }
    var selectedKindName by rememberSaveable(subjectId) { mutableStateOf<String?>(null) }
    var recallMode by rememberSaveable(subjectId) { mutableStateOf(false) }
    var onlyUnlearned by rememberSaveable(subjectId) { mutableStateOf(false) }
    val selectedKind = remember(selectedKindName) { selectedKindName?.let { runCatching { MemoKind.valueOf(it) }.getOrNull() } }
    val q = searchQuery.trim()
    val accent = readableAccent(meta.color)

    val filteredGroups = remember(allCoreGroups, selectedKind, q) {
        allCoreGroups.mapNotNull { g ->
            if (selectedKind != null && g.kind != selectedKind) return@mapNotNull null
            if (q.isEmpty()) g
            else {
                val matchedItems = g.items.filter {
                    com.example.ui.math.MathEngine.matches(it.title, q) ||
                        com.example.ui.math.MathEngine.matches(it.detail, q) ||
                        g.title.contains(q, ignoreCase = true)
                }
                if (matchedItems.isEmpty()) null else g.copy(items = matchedItems)
            }
        }
    }

    val essTotal = allCoreGroups.sumOf { it.items.size }
    val totalAll = allSubjectKeys?.size ?: (essTotal + flashCount)
    val doneAll = remember(allSubjectKeys, store.keys) {
        val keys = allSubjectKeys ?: return@remember 0
        LessonMemo.countMemorizedKeys(keys, store.keys)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("memorize_subject_$subjectId"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item(key = "hdr") {
            com.example.ui.calm.art.IllustratedHero(
                title = "حفظ‌کردنی‌های ${meta.shortTitle}",
                subtitle = "همهٔ فرمول‌ها، تعاریف، واژه‌ها، آیه‌ها و نکات قطعی",
                accent = meta.color,
                onBack = { nav.pop() },
                titleLarge = false,
                tag = "memorize_subject_hero",
                modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 12.dp, bottom = 4.dp),
                motifSubjectId = subjectId,
                art = { m -> com.example.ui.calm.art.SubjectIllustration(subjectId, m) },
                footer = {
                    if (totalAll > 0) {
                        Text(
                            text = "${faDigits(doneAll)} از ${faDigits(totalAll)} مورد حفظ شده",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = androidx.compose.ui.graphics.Color.White
                        )
                        Spacer(Modifier.height(8.dp))
                        com.example.ui.calm.art.HeroBar(doneAll.toFloat() / totalAll)
                    }
                }
            )
        }
        item(key = "memo_book") {
            MemoBookEntryCard(subjectId = subjectId, nav = nav, modifier = Modifier.padding(top = 8.dp))
        }
        item(key = "controls") {
            MemoStudyControlsRow(
                recallMode = recallMode,
                onToggleRecall = { recallMode = !recallMode },
                onlyUnlearned = onlyUnlearned,
                onToggleUnlearned = { onlyUnlearned = !onlyUnlearned },
                accent = accent
            )
        }
        if (allCoreGroups.isNotEmpty()) {
            item(key = "search") {
                ModernSearchField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "جستجو در حفظ‌کردنی‌های ${meta.shortTitle}…",
                    modifier = Modifier
                        .padding(horizontal = ScreenPadding, vertical = 4.dp)
                        .testTag("memo_subject_search")
                )
            }
            item(key = "kinds") {
                MemoKindFilterRow(
                    availableKinds = availableKinds,
                    selectedKind = selectedKind,
                    onSelectKind = { selectedKindName = it?.name },
                    accent = accent
                )
            }
        }
        if (filteredGroups.isNotEmpty()) {
            item(key = "ess_h") { SectionHeader("بانک قطعی و ضروری ${meta.shortTitle}") }
            items(filteredGroups, key = { "ess_${it.title}" }) { g ->
                MemoGroupCard(
                    group = g,
                    accentRaw = meta.color,
                    scope = essScope,
                    store = store,
                    recallMode = recallMode,
                    onlyUnlearned = onlyUnlearned,
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
                )
            }
        } else if (allCoreGroups.isNotEmpty() && (q.isNotEmpty() || selectedKind != null)) {
            item(key = "ess_empty") {
                QuietNote("در این فیلتر موردی برای «${meta.shortTitle}» پیدا نشد.")
            }
        }
        if (flashCount > 0 && q.isEmpty() && selectedKind == null) {
            item(key = "flash") {
                val flashItems = remember(subjectId) { LessonMemo.flashcardItems(subjectId) }
                val flashDone = remember(subjectId, store.keys) {
                    LessonMemo.countMemorized(SCOPE_FLASH + subjectId, flashItems, store.keys)
                }
                SectionHeader("فلش‌کارت‌های حفظی")
                GroupCard {
                    GroupRow(
                        title = "همهٔ فلش‌کارت‌های ${meta.shortTitle}",
                        subtitle = "${faDigits(flashCount)} کارت • ${faDigits(flashDone)} حفظ شد",
                        icon = Icons.Filled.Style,
                        tint = accent,
                        onClick = { nav.push(Route.LessonMemorize(SCOPE_FLASH + subjectId)) },
                        modifier = Modifier.testTag("memo_flash_list")
                    )
                }
            }
        }
        if (selectedKind == null) {
            val list = books
            if (list == null) {
                item(key = "loading") { Column(Modifier.padding(ScreenPadding)) { SkeletonBlock(height = 120.dp) } }
            } else {
                val filteredBooks = if (q.isEmpty()) list else {
                    list.mapNotNull { (book, chapters) ->
                        val chs = chapters.mapNotNull { (ch, lessons) ->
                            val ls = lessons.filter { (l, _) ->
                                l.title.contains(q, ignoreCase = true) || ch.title.contains(q, ignoreCase = true)
                            }
                            if (ls.isEmpty()) null else ch to ls
                        }
                        if (chs.isEmpty()) null else book to chs
                    }
                }
                filteredBooks.forEach { (book, chapters) ->
                    item(key = "bk_${book.key}") { SectionHeader("حفظ‌کردنی‌های ${book.title}") }
                    chapters.forEach { (ch, lessons) ->
                        item(key = "mch_${ch.key}") {
                            Column(Modifier.padding(bottom = 10.dp)) {
                                Text(
                                    text = ch.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(start = ScreenPadding + 4.dp, end = ScreenPadding, bottom = 6.dp)
                                )
                                GroupCard {
                                    lessons.forEachIndexed { i, (l, n) ->
                                        val doneN = LessonMemo.countMemorizedKeys(LessonMemo.lessonItemKeys(l), store.keys)
                                        GroupRow(
                                            title = l.title,
                                            trailingText = if (doneN > 0) "${faDigits(doneN)}/${faDigits(n)}" else "${faDigits(n)} مورد",
                                            onClick = { nav.push(Route.LessonMemorize(l.id)) }
                                        )
                                        if (i < lessons.lastIndex) GroupDivider(inset = 14.dp)
                                    }
                                }
                            }
                        }
                    }
                }
                if (essTotal == 0 && flashCount == 0 && list.isEmpty()) {
                    item { EmptyStateView("برای این درس هنوز مورد حفظی ثبت نشده است.") }
                }
            }
        }
    }
}

@Composable
private fun SubjectMemorizeScreenMinimal(subjectId: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val store = rememberMemorizedStore()
    val essentials = remember(subjectId) { MemorizationCatalog.subjectEssentials(subjectId) }
    val golden = remember(subjectId) { LessonMemo.goldenCodes(subjectId) }
    val flashCount = rememberFlashCount(subjectId)
    val subjectLessons = remember(subjectId, uiState.allLessons) { subjectLessonsInOrder(subjectId, uiState.allLessons) }

    val books by produceState<List<Pair<BookGroup, List<Pair<ChapterGroup, List<Pair<ZeroLesson, Int>>>>>>?>(null, subjectId, subjectLessons) {
        value = withContext(Dispatchers.Default) {
            buildBooks(subjectId, subjectLessons, cacheable = FlashcardAndQuizBank.isGlobalCatalog(uiState.allLessons)).map { b ->
                b to b.chapters.map { ch -> ch to ch.lessons.map { it to LessonMemo.countFor(it) }.filter { it.second > 0 } }.filter { it.second.isNotEmpty() }
            }.filter { it.second.isNotEmpty() }
        }
    }
    val allSubjectKeys by produceState<List<String>?>(null, subjectId, subjectLessons) {
        value = withContext(Dispatchers.Default) { LessonMemo.subjectAllKeys(subjectId, subjectLessons) }
    }

    val essScope = SCOPE_ESS + subjectId
    val allCoreGroups = remember(essentials, golden) {
        if (golden != null) essentials + golden else essentials
    }
    val availableKinds = remember(allCoreGroups) {
        allCoreGroups.map { it.kind }.distinct()
    }

    var searchQuery by rememberSaveable(subjectId) { mutableStateOf("") }
    var selectedKindName by rememberSaveable(subjectId) { mutableStateOf<String?>(null) }
    var recallMode by rememberSaveable(subjectId) { mutableStateOf(false) }
    var onlyUnlearned by rememberSaveable(subjectId) { mutableStateOf(false) }
    val selectedKind = remember(selectedKindName) { selectedKindName?.let { runCatching { MemoKind.valueOf(it) }.getOrNull() } }
    val q = searchQuery.trim()
    val accent = readableAccent(meta.color)

    val filteredGroups = remember(allCoreGroups, selectedKind, q) {
        allCoreGroups.mapNotNull { g ->
            if (selectedKind != null && g.kind != selectedKind) return@mapNotNull null
            if (q.isEmpty()) g
            else {
                val matchedItems = g.items.filter {
                    com.example.ui.math.MathEngine.matches(it.title, q) ||
                        com.example.ui.math.MathEngine.matches(it.detail, q) ||
                        g.title.contains(q, ignoreCase = true)
                }
                if (matchedItems.isEmpty()) null else g.copy(items = matchedItems)
            }
        }
    }

    val essTotal = allCoreGroups.sumOf { it.items.size }
    val totalAll = allSubjectKeys?.size ?: (essTotal + flashCount)
    val doneAll = remember(allSubjectKeys, store.keys) {
        val keys = allSubjectKeys ?: return@remember 0
        LessonMemo.countMemorizedKeys(keys, store.keys)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("memorize_subject_$subjectId"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item(key = "hdr") {
            com.example.ui.calm.art.IllustratedHero(
                title = "حفظ‌کردنی‌های ${meta.shortTitle}",
                subtitle = "همهٔ فرمول‌ها، تعاریف، واژه‌ها، آیه‌ها و نکات قطعی",
                accent = meta.color,
                onBack = { nav.pop() },
                titleLarge = false,
                tag = "memorize_subject_hero",
                modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 12.dp, bottom = 4.dp),
                footer = {
                    if (totalAll > 0) {
                        Text(
                            text = "${faDigits(doneAll)} از ${faDigits(totalAll)} مورد حفظ شده",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(8.dp))
                        com.example.ui.calm.art.HeroBar(doneAll.toFloat() / totalAll)
                    }
                }
            )
        }
        item(key = "memo_book") {
            MemoBookEntryCard(subjectId = subjectId, nav = nav, modifier = Modifier.padding(top = 8.dp))
        }
        item(key = "controls") {
            MemoStudyControlsRow(
                recallMode = recallMode,
                onToggleRecall = { recallMode = !recallMode },
                onlyUnlearned = onlyUnlearned,
                onToggleUnlearned = { onlyUnlearned = !onlyUnlearned },
                accent = accent
            )
        }
        if (allCoreGroups.isNotEmpty()) {
            item(key = "search") {
                ModernSearchField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "جستجو در حفظ‌کردنی‌های ${meta.shortTitle}…",
                    modifier = Modifier
                        .padding(horizontal = ScreenPadding, vertical = 4.dp)
                        .testTag("memo_subject_search")
                )
            }
            item(key = "kinds") {
                MemoKindFilterRow(
                    availableKinds = availableKinds,
                    selectedKind = selectedKind,
                    onSelectKind = { selectedKindName = it?.name },
                    accent = accent
                )
            }
        }
        if (filteredGroups.isNotEmpty()) {
            item(key = "ess_h") { SectionHeader("بانک قطعی و ضروری ${meta.shortTitle}") }
            items(filteredGroups, key = { "ess_${it.title}" }) { g ->
                MemoGroupCard(
                    group = g,
                    accentRaw = meta.color,
                    scope = essScope,
                    store = store,
                    recallMode = recallMode,
                    onlyUnlearned = onlyUnlearned,
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
                )
            }
        } else if (allCoreGroups.isNotEmpty() && (q.isNotEmpty() || selectedKind != null)) {
            item(key = "ess_empty") {
                QuietNote("در این فیلتر موردی برای «${meta.shortTitle}» پیدا نشد.")
            }
        }
        if (flashCount > 0 && q.isEmpty() && selectedKind == null) {
            item(key = "flash") {
                val flashItems = remember(subjectId) { LessonMemo.flashcardItems(subjectId) }
                val flashDone = remember(subjectId, store.keys) {
                    LessonMemo.countMemorized(SCOPE_FLASH + subjectId, flashItems, store.keys)
                }
                SectionHeader(MinimalNames.FLASHCARDS)
                GroupCard {
                    GroupRow(
                        title = "همهٔ فلش‌کارت‌های ${meta.shortTitle}",
                        subtitle = "${faDigits(flashCount)} کارت • ${faDigits(flashDone)} حفظ شد",
                        icon = Icons.Filled.Style,
                        tint = accent,
                        onClick = { nav.push(Route.LessonMemorize(SCOPE_FLASH + subjectId)) },
                        modifier = Modifier.testTag("memo_flash_list")
                    )
                }
            }
        }
        if (selectedKind == null) {
            val list = books
            if (list == null) {
                item(key = "loading") { Column(Modifier.padding(ScreenPadding)) { SkeletonBlock(height = 120.dp) } }
            } else {
                val filteredBooks = if (q.isEmpty()) list else {
                    list.mapNotNull { (book, chapters) ->
                        val chs = chapters.mapNotNull { (ch, lessons) ->
                            val ls = lessons.filter { (l, _) ->
                                l.title.contains(q, ignoreCase = true) || ch.title.contains(q, ignoreCase = true)
                            }
                            if (ls.isEmpty()) null else ch to ls
                        }
                        if (chs.isEmpty()) null else book to chs
                    }
                }
                filteredBooks.forEach { (book, chapters) ->
                    item(key = "bk_${book.key}") { SectionHeader("حفظ‌کردنی‌های ${book.title}") }
                    chapters.forEach { (ch, lessons) ->
                        item(key = "mch_${ch.key}") {
                            Column(Modifier.padding(bottom = 10.dp)) {
                                Text(
                                    text = ch.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(start = ScreenPadding + 4.dp, end = ScreenPadding, bottom = 6.dp)
                                )
                                GroupCard {
                                    lessons.forEachIndexed { i, (l, n) ->
                                        val doneN = LessonMemo.countMemorizedKeys(LessonMemo.lessonItemKeys(l), store.keys)
                                        GroupRow(
                                            title = l.title,
                                            trailingText = if (doneN > 0) "${faDigits(doneN)}/${faDigits(n)}" else "${faDigits(n)} مورد",
                                            onClick = { nav.push(Route.LessonMemorize(l.id)) }
                                        )
                                        if (i < lessons.lastIndex) GroupDivider(inset = 14.dp)
                                    }
                                }
                            }
                        }
                    }
                }
                if (essTotal == 0 && flashCount == 0 && list.isEmpty()) {
                    item { EmptyStateView("برای این درس هنوز مورد حفظی ثبت نشده است.") }
                }
            }
        }
    }
}

/* ───────────── ۳) حفظ‌کردنی‌های یک درس مشخص ───────────── */

@Composable
fun LessonMemorizeScreen(lessonId: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    if (com.example.ui.theme.isMinimalUi()) LessonMemorizeScreenMinimal(lessonId = lessonId, uiState = uiState, nav = nav) else LessonMemorizeScreenClassic(lessonId = lessonId, uiState = uiState, nav = nav)
}

@Composable
private fun LessonMemorizeScreenClassic(lessonId: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    if (lessonId.startsWith(SCOPE_FLASH)) {
        FlashcardMemoList(lessonId.removePrefix(SCOPE_FLASH), nav)
        return
    }
    val store = rememberMemorizedStore()
    val lessonById = remember(uiState.allLessons) {
        if (FlashcardAndQuizBank.isGlobalCatalog(uiState.allLessons)) FlashcardAndQuizBank.lessonsById else uiState.allLessons.associateBy { it.id }
    }
    // fast-startup: جست‌وجوی درس (و در صورت نیاز ساختش) روی Dispatchers.Default، نه ترد UI.
    val lookup = rememberLessonLookup(lessonId, lessonById)
    val raw = lookup.lesson
    if (raw == null) {
        Column(Modifier.fillMaxSize()) {
            BackHeader("حفظ‌کردنی‌ها", onBack = { nav.pop() })
            if (lookup.loading) CatalogLoadingSkeleton() else QuietNote("این درس پیدا نشد.")
        }
        return
    }
    val subjectId = remember(raw.id) { raw.normalizedSubjectId() }
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val groups by produceState<List<MemoGroup>?>(null, raw.id) { value = withContext(Dispatchers.Default) { LessonMemo.groupsFor(raw) } }
    val essentials = remember(subjectId) { MemorizationCatalog.subjectEssentials(subjectId) }
    val cameFromLesson = nav.stack.getOrNull(nav.stack.lastIndex - 1).let { it is Route.Lesson && it.lessonId == lessonId }
    val c = MaterialTheme.colorScheme
    val accent = readableAccent(meta.color)
    val allItems = remember(groups) { groups?.flatMap { it.items }.orEmpty() }
    val total = allItems.size
    val doneN = remember(raw.id, allItems, store.keys) { LessonMemo.countMemorized(raw.id, allItems, store.keys) }
    var recallMode by rememberSaveable(raw.id) { mutableStateOf(false) }
    var onlyUnlearned by rememberSaveable(raw.id) { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("memorize_lesson_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item(key = "hdr") { BackHeader("حفظ‌کردنی‌های این درس", subtitle = lessonBreadcrumb(raw, subjectId), onBack = { nav.pop() }) }
        item(key = "top") {
            CalmCard(modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp), contentPadding = PaddingValues(18.dp)) {
                Text("پیش از مطالعه", style = MaterialTheme.typography.labelLarge, color = accent, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(raw.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = c.onSurface)
                Spacer(Modifier.height(6.dp))
                Text(
                    when {
                        groups == null -> "در حال آماده‌سازی…"
                        total == 0 -> "این درس بخش جداگانه ندارد؛ حفظ‌کردنی‌های ${meta.shortTitle} را مرور کن."
                        else -> "${faDigits(doneN)} از ${faDigits(total)} مورد حفظ شده • هر مورد را که حفظ شدی تیک بزن."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
                if (total > 0) {
                    Spacer(Modifier.height(10.dp))
                    ThinProgress(doneN.toFloat() / total, height = 5.dp, barColor = accent)
                }
                Spacer(Modifier.height(14.dp))
                PrimaryAction(
                    text = if (cameFromLesson) "بازگشت به درس" else "شروع مطالعهٔ درس",
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("memo_start_lesson")
                ) { if (cameFromLesson) nav.pop() else nav.openLesson(raw.id) }
            }
        }
        item(key = "controls") {
            MemoStudyControlsRow(
                recallMode = recallMode,
                onToggleRecall = { recallMode = !recallMode },
                onlyUnlearned = onlyUnlearned,
                onToggleUnlearned = { onlyUnlearned = !onlyUnlearned },
                accent = accent
            )
        }
        val shown = groups
        if (shown != null) {
            if (shown.isEmpty()) {
                items(essentials.take(3), key = { "lm_e_${it.title}" }) { g ->
                    MemoGroupCard(
                        group = g,
                        accentRaw = meta.color,
                        scope = SCOPE_ESS + subjectId,
                        store = store,
                        recallMode = recallMode,
                        onlyUnlearned = onlyUnlearned,
                        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
                    )
                }
            } else {
                items(shown, key = { "lm_${it.title}" }) { g ->
                    MemoGroupCard(
                        group = g,
                        accentRaw = meta.color,
                        scope = raw.id,
                        store = store,
                        recallMode = recallMode,
                        onlyUnlearned = onlyUnlearned,
                        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonMemorizeScreenMinimal(lessonId: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    if (lessonId.startsWith(SCOPE_FLASH)) {
        FlashcardMemoList(lessonId.removePrefix(SCOPE_FLASH), nav)
        return
    }
    val store = rememberMemorizedStore()
    val lessonById = remember(uiState.allLessons) {
        if (FlashcardAndQuizBank.isGlobalCatalog(uiState.allLessons)) FlashcardAndQuizBank.lessonsById else uiState.allLessons.associateBy { it.id }
    }
    // fast-startup: جست‌وجوی درس (و در صورت نیاز ساختش) روی Dispatchers.Default، نه ترد UI.
    val lookup = rememberLessonLookup(lessonId, lessonById)
    val raw = lookup.lesson
    if (raw == null) {
        Column(Modifier.fillMaxSize()) {
            BackHeader("حفظ‌کردنی‌ها", onBack = { nav.pop() })
            if (lookup.loading) CatalogLoadingSkeleton() else QuietNote("این درس پیدا نشد.")
        }
        return
    }
    val subjectId = remember(raw.id) { raw.normalizedSubjectId() }
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val groups by produceState<List<MemoGroup>?>(null, raw.id) { value = withContext(Dispatchers.Default) { LessonMemo.groupsFor(raw) } }
    val essentials = remember(subjectId) { MemorizationCatalog.subjectEssentials(subjectId) }
    val cameFromLesson = nav.stack.getOrNull(nav.stack.lastIndex - 1).let { it is Route.Lesson && it.lessonId == lessonId }
    val c = MaterialTheme.colorScheme
    val accent = readableAccent(meta.color)
    val allItems = remember(groups) { groups?.flatMap { it.items }.orEmpty() }
    val total = allItems.size
    val doneN = remember(raw.id, allItems, store.keys) { LessonMemo.countMemorized(raw.id, allItems, store.keys) }
    var recallMode by rememberSaveable(raw.id) { mutableStateOf(false) }
    var onlyUnlearned by rememberSaveable(raw.id) { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("memorize_lesson_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item(key = "hdr") { BackHeader("حفظ‌کردنی‌های این درس", subtitle = lessonBreadcrumb(raw, subjectId), onBack = { nav.pop() }) }
        item(key = "top") {
            CalmCard(modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp), contentPadding = PaddingValues(18.dp)) {
                Text("پیش از مطالعه", style = MaterialTheme.typography.titleSmall, color = c.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(raw.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = c.onSurface)
                Spacer(Modifier.height(6.dp))
                Text(
                    when {
                        groups == null -> "در حال آماده‌سازی…"
                        total == 0 -> "این درس بخش جداگانه ندارد؛ حفظ‌کردنی‌های ${meta.shortTitle} را مرور کن."
                        else -> "${faDigits(doneN)} از ${faDigits(total)} مورد حفظ شده • هر مورد را که حفظ شدی تیک بزن."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
                if (total > 0) {
                    Spacer(Modifier.height(10.dp))
                    ThinProgress(doneN.toFloat() / total, height = 4.dp, barColor = accent)
                }
                Spacer(Modifier.height(14.dp))
                PrimaryAction(
                    text = if (cameFromLesson) "بازگشت به درس" else "شروع مطالعهٔ درس",
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("memo_start_lesson")
                ) { if (cameFromLesson) nav.pop() else nav.openLesson(raw.id) }
            }
        }
        item(key = "controls") {
            MemoStudyControlsRow(
                recallMode = recallMode,
                onToggleRecall = { recallMode = !recallMode },
                onlyUnlearned = onlyUnlearned,
                onToggleUnlearned = { onlyUnlearned = !onlyUnlearned },
                accent = accent
            )
        }
        val shown = groups
        if (shown != null) {
            if (shown.isEmpty()) {
                items(essentials.take(3), key = { "lm_e_${it.title}" }) { g ->
                    MemoGroupCard(
                        group = g,
                        accentRaw = meta.color,
                        scope = SCOPE_ESS + subjectId,
                        store = store,
                        recallMode = recallMode,
                        onlyUnlearned = onlyUnlearned,
                        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
                    )
                }
            } else {
                items(shown, key = { "lm_${it.title}" }) { g ->
                    MemoGroupCard(
                        group = g,
                        accentRaw = meta.color,
                        scope = raw.id,
                        store = store,
                        recallMode = recallMode,
                        onlyUnlearned = onlyUnlearned,
                        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

/* ───────────── ۴) فلش‌کارت‌های حفظی یک درس ───────────── */

@Composable
private fun FlashcardMemoList(subjectId: String, nav: CalmNavigator) {
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val store = rememberMemorizedStore()
    val items = remember(subjectId) { LessonMemo.flashcardItems(subjectId) }
    var query by rememberSaveable(subjectId) { mutableStateOf("") }
    var recallMode by rememberSaveable(subjectId) { mutableStateOf(false) }
    var onlyUnlearned by rememberSaveable(subjectId) { mutableStateOf(false) }
    val scope = SCOPE_FLASH + subjectId
    val accent = readableAccent(meta.color)
    val done = remember(scope, items, store.keys) { LessonMemo.countMemorized(scope, items, store.keys) }
    val filtered = remember(items, query, onlyUnlearned, store.keys) {
        val q = query.trim()
        items.filter { item ->
            val qOk = q.isEmpty() || com.example.ui.math.MathEngine.matches(item.title, q) || com.example.ui.math.MathEngine.matches(item.detail, q)
            val uOk = !onlyUnlearned || !store.isMemorized(LessonMemo.itemKey(scope, item))
            qOk && uOk
        }
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("memo_flash_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item(key = "hdr") {
            BackHeader(
                title = "فلش‌کارت‌های ${meta.shortTitle}",
                subtitle = "${faDigits(done)} از ${faDigits(items.size)} حفظ شد",
                onBack = { nav.pop() }
            )
        }
        item(key = "search") {
            ModernSearchField(query, { query = it }, "جستجو در کارت‌ها…", Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp))
        }
        item(key = "controls") {
            MemoStudyControlsRow(
                recallMode = recallMode,
                onToggleRecall = { recallMode = !recallMode },
                onlyUnlearned = onlyUnlearned,
                onToggleUnlearned = { onlyUnlearned = !onlyUnlearned },
                accent = accent
            )
        }
        items(filtered, key = { "fc_${it.title.hashCode()}_${it.detail.hashCode()}" }) { item ->
            MemoStandaloneCard(
                source = null,
                item = item,
                scope = scope,
                rawColor = meta.color,
                store = store,
                recallMode = recallMode,
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 5.dp),
                onOpen = null
            )
        }
    }
}
