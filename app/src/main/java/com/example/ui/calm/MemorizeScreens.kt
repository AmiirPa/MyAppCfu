package com.example.ui.calm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.ui.m28.adaptiveGridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FilterAltOff
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import com.example.data.memorization.LessonMemo
import com.example.data.memorization.MemoBank
import com.example.data.memorization.MemoEntry
import com.example.data.memorization.MemoGroup
import com.example.data.memorization.MemoItem
import com.example.data.memorization.MemoKind
import com.example.data.memorization.MemorizationCatalog
import com.example.ui.KonkoorUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/*
 * «حفظ‌کردنی‌ها» — کامل و تفکیک‌شده برای همهٔ دروس و تک‌تک درس‌ها:
 *   ۱) فهرست جامع دروس (تخصصی، عمومی، نهایی، فرهنگیان، پایه و دروس مدرسه) + جستجو و فیلتر یکپارچه در دفترچهٔ کتاب‌ها و درس‌ها
 *   ۲) صفحهٔ اختصاصی «حفظ‌کردنی‌های هر درس»: دو بخش منظم «نکات و جدول‌های کتاب (با شکل و کارت چرخان)» + «بانک قطعی، فلش‌کارت و درس‌به‌درس»
 *   ۳) حالت خودآزمایی (پنهان کردن جواب)، فیلتر «فقط حفظ‌نشده‌ها» و دکمهٔ صریح «حفظ شد»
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
    val bookCount: Int,
    val bookFigureCount: Int,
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
    val prefs = LocalCalmPrefs.current
    val m28 = m28Look()
    val store = rememberMemorizedStore()
    val allLessons = uiState.allLessons
    val lessonById = remember(allLessons) {
        if (FlashcardAndQuizBank.isGlobalCatalog(allLessons)) FlashcardAndQuizBank.lessonsById else allLessons.associateBy { it.id }
    }
    // perf: پیمایش کل مسیر روی Dispatchers.Default (پیش‌تر در اولین ورود و با هر تغییر پیشرفت روی ترد UI)
    val next = rememberComputedOffMain("memo_hub_next", prefs.startStage, allLessons, lessonById, uiState.lessonProgressMap) {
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
                val bookEntries = MemoBank.forSubject(meta.id)
                val essCount = MemorizationCatalog.subjectEssentialCount(meta.id) +
                    (LessonMemo.goldenCodes(meta.id)?.items?.size ?: 0)
                val flashCount = LessonMemo.flashcards(meta.id).size
                val lessonsWithMemo = lessons.count { LessonMemo.countFor(it) > 0 }
                val keys = LessonMemo.subjectUnifiedKeys(meta.id, lessons)
                if (keys.isEmpty()) null
                else SubjectMemoRow(
                    subjectId = meta.id,
                    group = subjectGroupOf(meta.id),
                    bookCount = bookEntries.size,
                    bookFigureCount = bookEntries.count { it.figure != null },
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

    val bookHits by produceState<List<MemoEntry>>(emptyList(), q, selectedKind, onlyUnlearned, store.keys) {
        value = if (!isFiltering) emptyList() else withContext(Dispatchers.Default) {
            MemoBank.all.asSequence()
                .filter { e ->
                    (selectedKind == null || e.kind == selectedKind) &&
                        (!onlyUnlearned || !store.isMemorized(e.storeKey)) &&
                        (q.length < 2 || MemoBank.matches(e, q))
                }
                .take(40)
                .toList()
        }
    }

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
                .take(60)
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
        if (m28) item(key = "hdr") {
            // v74: Moalem28 HeroHeader (girih backdrop) with the progress line and the header search field (NotesHome)
            com.example.ui.m28.HeroHeader(
                title = "حفظ‌کردنی‌ها",
                subtitle = if (totalAll > 0) "${faDigits(doneAll)} از ${faDigits(totalAll)} مورد حفظ شده" else "هرچیزی که قطعاً باید حفظ کنی؛ با شکل و جدول",
                onBack = { nav.pop() },
                modifier = Modifier.testTag("memorize_hero"),
            ) {
                if (totalAll > 0) { Spacer(Modifier.height(10.dp)); com.example.ui.m28.SmoothBar(doneAll.toFloat() / totalAll) }
                Spacer(Modifier.height(10.dp))
                ModernSearchField(value = query, onValueChange = { query = it }, placeholder = "جستجو در همهٔ حفظ‌کردنی‌ها (صیغه، فاعلاتن، آیه، فرمول، تاریخ…)", modifier = Modifier.testTag("memo_search"))
            }
        } else item(key = "hdr") {
            CalmIllustratedHero(
                title = "حفظ‌کردنی‌ها",
                subtitle = "هرچیزی که قطعاً باید حفظ کنی؛ در بخش هر درس با شکل و جدول",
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
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        com.example.ui.calm.art.HeroBar(doneAll.toFloat() / totalAll)
                    } else {
                        com.example.ui.calm.art.HeroStats(
                            listOf(
                                "۱" to "قطعی و امتحانی",
                                "۲" to "شکل و جدول کتاب",
                                "۳" to "خودآزمایی و کارت"
                            )
                        )
                    }
                }
            )
        }
        if (!m28) item(key = "search") {
            ModernSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "جستجو در همهٔ حفظ‌کردنی‌ها (صیغه، فاعلاتن، آیه، فرمول، تاریخ…)",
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
            val totalMatches = bookHits.size + hits.size
            if (totalMatches == 0) {
                item(key = "hits_empty") {
                    CalmCard(
                        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 10.dp),
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Text("موردی پیدا نشد", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "واژهٔ دیگری بنویس یا فیلترهای فعال را پاک کن.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(onClick = { query = ""; selectedKindName = null; onlyUnlearned = false }) {
                            Icon(Icons.Filled.FilterAltOff, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("پاک کردن فیلترها")
                        }
                    }
                }
            } else {
                if (bookHits.isNotEmpty()) {
                    item(key = "book_hits_h") {
                        SectionHeader("از دفترچهٔ کتاب‌ها با شکل و جدول (${faDigits(bookHits.size)})")
                    }
                    items(bookHits, key = { "bhit_${it.id}" }) { e ->
                        val color = SubjectCatalog.getSubjectById(e.book.subjectId).color
                        MemoEntryCard(
                            e = e,
                            store = store,
                            recall = recallMode,
                            accent = readableAccent(color),
                            modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 5.dp)
                        )
                    }
                }
                if (hits.isNotEmpty()) {
                    item(key = "hits_h") {
                        SectionHeader("از نکات، فلش‌کارت‌ها و درس‌ها (${faDigits(hits.size)})")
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
                                    h.scope.startsWith(SCOPE_ESS) || h.scope.startsWith(SCOPE_FLASH) -> nav.push(Route.Memorize(h.subjectId))
                                    else -> nav.push(Route.LessonMemorize(h.scope))
                                }
                            }
                        )
                    }
                }
            }
            return@LazyColumn
        }
        item(key = "memo_book") {
            SectionHeader("دفترچهٔ کتاب‌محور (همهٔ پایه‌ها)")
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
            if (m28) SubjectGroup.entries.forEach { group ->
                val inGroup = byGroup[group].orEmpty()
                if (inGroup.isNotEmpty()) {
                    item(key = "memo_g_${group.name}") { com.example.ui.m28.SectionTitle("${group.title} (${faDigits(inGroup.size)})") }
                    adaptiveGridItems(inGroup.size, minCell = 250.dp, keyPrefix = "memo_t_${group.name}", hPad = if (com.example.ui.m28.Compact.on) 6.dp else 16.dp, vPad = if (com.example.ui.m28.Compact.on) 2.dp else 4.dp, spacing = if (com.example.ui.m28.Compact.on) 4.dp else 10.dp, maxColumns = 3) { i ->
                        val r = inGroup[i]
                        val meta = SubjectCatalog.getSubjectById(r.subjectId)
                        val doneInSubj = LessonMemo.countMemorizedKeys(r.allKeys, store.keys)
                        com.example.ui.m28.M28SubjectTile(
                            id = meta.id, title = meta.shortTitle,
                            line = "${faDigits(r.total)} مورد" + (if (r.bookFigureCount > 0) " • ${faDigits(r.bookFigureCount)} شکل/جدول" else ""),
                            progress = if (r.total > 0) doneInSubj.toFloat() / r.total else null,
                            modifier = Modifier.testTag("memo_subject_${meta.id}"),
                        ) { nav.push(Route.Memorize(meta.id)) }
                    }
                }
            } else SubjectGroup.entries.forEach { group ->
                val inGroup = byGroup[group].orEmpty()
                if (inGroup.isNotEmpty()) {
                    item(key = "memo_g_${group.name}") {
                        SectionHeader("${group.title} (${faDigits(inGroup.size)})")
                        GroupCard {
                            inGroup.forEachIndexed { i, r ->
                                val meta = SubjectCatalog.getSubjectById(r.subjectId)
                                val doneInSubj = LessonMemo.countMemorizedKeys(r.allKeys, store.keys)
                                val subtitle = buildString {
                                    if (r.bookCount > 0) append("${faDigits(r.bookCount)} کتاب")
                                    if (r.bookFigureCount > 0) {
                                        if (isNotEmpty()) append(" • ")
                                        append("${faDigits(r.bookFigureCount)} شکل/جدول")
                                    }
                                    if (r.essentialsCount > 0) {
                                        if (isNotEmpty()) append(" • ")
                                        append("${faDigits(r.essentialsCount)} قطعی")
                                    }
                                    if (r.flashcardCount > 0) {
                                        if (isNotEmpty()) append(" • ")
                                        append("${faDigits(r.flashcardCount)} کارت")
                                    }
                                    if (r.lessonsWithMemo > 0 && r.bookCount == 0) {
                                        if (isNotEmpty()) append(" • ")
                                        append("${faDigits(r.lessonsWithMemo)} درس")
                                    }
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
private fun SubjectTabSwitch(
    selectedTab: Int,
    onSelect: (Int) -> Unit,
    bookCount: Int,
    lessonTotalCount: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(c.surfaceContainerHigh)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val tabs = listOf(
            Triple(0, "نکات و جدول‌های کتاب (${faDigits(bookCount)})", Icons.Filled.MenuBook),
            Triple(1, "درس‌به‌درس و فلش‌کارت (${faDigits(lessonTotalCount)})", Icons.Filled.Style)
        )
        val selectedFg = if (accent.red * 0.299f + accent.green * 0.587f + accent.blue * 0.114f > 0.6f) {
            Color(0xFF111413)
        } else {
            Color.White
        }
        tabs.forEach { (idx, label, icon) ->
            val selected = selectedTab == idx
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selected) accent else Color.Transparent,
                border = if (selected) null else BorderStroke(1.dp, Color.Transparent),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelect(idx) }
                    .testTag("memo_subject_tab_$idx")
            ) {
                Row(
                    Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selected) selectedFg else c.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) selectedFg else c.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SubjectMemorizeScreen(subjectId: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val store = rememberMemorizedStore()
    val essentials = remember(subjectId) { MemorizationCatalog.subjectEssentials(subjectId) }
    val golden = remember(subjectId) { LessonMemo.goldenCodes(subjectId) }
    val flashCount = rememberFlashCount(subjectId)
    val subjectLessons = remember(subjectId, uiState.allLessons) { subjectLessonsInOrder(subjectId, uiState.allLessons) }
    val bookState = rememberMemoBookFilterState(subjectId)
    val hasBookEntries = bookState.scoped.isNotEmpty()

    val books by produceState<List<Pair<BookGroup, List<Pair<ChapterGroup, List<Pair<ZeroLesson, Int>>>>>>?>(null, subjectId, subjectLessons) {
        value = withContext(Dispatchers.Default) {
            buildBooks(subjectId, subjectLessons, cacheable = FlashcardAndQuizBank.isGlobalCatalog(uiState.allLessons)).map { b ->
                b to b.chapters.map { ch -> ch to ch.lessons.map { it to LessonMemo.countFor(it) }.filter { it.second > 0 } }.filter { it.second.isNotEmpty() }
            }.filter { it.second.isNotEmpty() }
        }
    }
    val allSubjectKeys by produceState<List<String>?>(null, subjectId, subjectLessons) {
        value = withContext(Dispatchers.Default) { LessonMemo.subjectUnifiedKeys(subjectId, subjectLessons) }
    }

    val essScope = SCOPE_ESS + subjectId
    val allCoreGroups = remember(essentials, golden) {
        if (golden != null) essentials + golden else essentials
    }
    val availableKinds = remember(allCoreGroups) {
        allCoreGroups.map { it.kind }.distinct()
    }

    var activeTab by rememberSaveable(subjectId) { mutableIntStateOf(if (hasBookEntries) 0 else 1) }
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
    val totalAll = allSubjectKeys?.size ?: (bookState.scoped.size + essTotal + flashCount)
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
            CalmIllustratedHero(
                title = "حفظ‌کردنی‌های ${meta.shortTitle}",
                subtitle = "نکات کتاب، جدول‌ها، شکل‌ها، فلش‌کارت‌ها و خلاصهٔ هر فصل",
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
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        com.example.ui.calm.art.HeroBar(doneAll.toFloat() / totalAll)
                    }
                }
            )
        }
        if (hasBookEntries) {
            item(key = "tab_switch") {
                SubjectTabSwitch(
                    selectedTab = activeTab,
                    onSelect = { activeTab = it },
                    bookCount = bookState.scoped.size,
                    lessonTotalCount = (totalAll - bookState.scoped.size).coerceAtLeast(essTotal + flashCount),
                    accent = accent
                )
            }
        }
        if (hasBookEntries && activeTab == 0) {
            memoBookBrowserItems(
                state = bookState,
                store = store,
                accent = accent,
                searchPlaceholder = "جستجو در جدول‌ها و نکته‌های ${meta.shortTitle}…"
            )
            return@LazyColumn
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
                CalmCard(
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        "در این فیلتر موردی برای «${meta.shortTitle}» پیدا نشد.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = { searchQuery = ""; selectedKindName = null; onlyUnlearned = false }) {
                        Icon(Icons.Filled.FilterAltOff, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("پاک کردن فیلترها")
                    }
                }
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
            if (essTotal == 0 && flashCount == 0 && list.isEmpty() && !hasBookEntries) {
                item { EmptyStateView("برای این درس هنوز مورد حفظی ثبت نشده است.") }
            }
        }
    }
}

/* ───────────── ۳) حفظ‌کردنی‌های یک درس مشخص ───────────── */

@Composable
fun LessonMemorizeScreen(lessonId: String, uiState: KonkoorUiState, nav: CalmNavigator) {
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
    val hasBook = remember(subjectId) { MemoBank.forSubject(subjectId).isNotEmpty() }

    val m28Tab = m28Look()
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("memorize_lesson_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        if (m28Tab) {
            // v77: the lesson's «حفظی‌ها» tab drawn as Moalem28 LessonScreen's non-text tab: the same lesson HeroHeader
            // (emblem ring, bar, «Tт», درسنامه / حفظی‌ها SlidingTabs with حفظی‌ها selected) + the one-line hint.
            item(key = "hdr") {
                com.example.ui.m28.M28LessonHeader(
                    subjectId = subjectId,
                    title = raw.title,
                    subtitle = "${meta.shortTitle} • حفظی‌های این درس",
                    progress = if (total > 0) doneN.toFloat() / total else 0f,
                    emblemProgress = if (total > 0) doneN.toFloat() / total else 0f,
                    progressLine = when {
                        groups == null -> "در حال آماده‌سازی…"
                        total == 0 -> "این درس بخش جداگانه ندارد؛ حفظی‌های ${meta.shortTitle}"
                        else -> "حفظ‌شده: ${faDigits(doneN)} از ${faDigits(total)} مورد"
                    },
                    onBack = { nav.pop() },
                    trailing = {
                        androidx.compose.material3.IconButton(onClick = { nav.push(Route.Tool(ToolId.ADVANCED_SETTINGS)) }) {
                            androidx.compose.material3.Icon(Icons.Rounded.TextFields, "تنظیم متن", tint = com.example.ui.m28.subjectTones(subjectId).text)
                        }
                    },
                    tabs = listOf("درسنامه" to com.example.ui.m28.AppIcons.TabText, "حفظی‌ها" to com.example.ui.m28.AppIcons.TabCodes),
                    selectedTab = 1,
                    onTab = { i -> if (i == 0) { if (cameFromLesson) nav.pop() else nav.openLesson(raw.id) } },
                )
            }
            item(key = "hint") {
                Text(
                    "حفظی‌های این درس؛ اول از خودت بپرس «یادت هست؟»، بعد کارت را باز کن و هر مورد را که حفظ شدی تیک بزن.",
                    Modifier.padding(horizontal = 20.dp, vertical = 4.dp), style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant,
                )
            }
        } else item(key = "hdr") { BackHeader("حفظ‌کردنی‌های این درس", subtitle = lessonBreadcrumb(raw, subjectId), onBack = { nav.pop() }) }
        if (!m28Tab) item(key = "top") {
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
        if (hasBook) {
            item(key = "book_shortcut") {
                MemoBookEntryCard(subjectId = subjectId, nav = nav, modifier = Modifier.padding(top = 4.dp))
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
            if (onlyUnlearned && total > 0 && doneN == total) {
                item(key = "all_learned") {
                    CalmCard(
                        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Text(
                            "آفرین! همهٔ حفظ‌کردنی‌های این درس را حفظ شدی ✓",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = CalmSuccess
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(onClick = { onlyUnlearned = false }) {
                            Text("نمایش دوبارهٔ همهٔ موارد")
                        }
                    }
                }
            }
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
        if (filtered.isEmpty()) {
            item(key = "fc_empty") {
                CalmCard(
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text("کارتی با این فیلتر پیدا نشد.", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (query.isNotBlank() || onlyUnlearned) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = { query = ""; onlyUnlearned = false }) {
                            Icon(Icons.Filled.FilterAltOff, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("پاک کردن فیلترها")
                        }
                    }
                }
            }
        } else {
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
}
