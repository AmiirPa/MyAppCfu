package com.example.ui.calm

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
import com.example.data.memorization.MemorizationCatalog
import com.example.data.memorization.MemorizedStore
import com.example.ui.KonkoorUiState
import com.example.ui.components.BidiFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/*
 * «قسمت‌های حفظی» نسخهٔ ۶ — کامل، برای همهٔ دروس و همهٔ درس‌ها:
 *   فهرست دروس (با جستجو در همهٔ موارد) ← هر درس: پایه‌ای‌ها، رمزهای طلایی، فلش‌کارت‌ها و حفظی‌های هر درس
 *   ← هر درس: همهٔ فرمول‌ها، واژه‌ها/تعریف‌ها، نکته‌های کلیدی و رمزهای حفظ.
 * هر مورد با یک لمس «حفظ شد» علامت می‌خورد و روی دستگاه ذخیره می‌شود.
 */

private const val SCOPE_ESS = "ess:"
private const val SCOPE_FLASH = "flash:"

@Composable
private fun rememberMemorizedStore(): MemorizedStore {
    val ctx = LocalContext.current
    return remember { MemorizedStore.get(ctx) }
}

/** شمارش سبک (یکتا) برای فهرست‌ها؛ نتیجه کش می‌شود. */
fun ZeroLesson.memoItemCount(): Int = LessonMemo.countFor(this)

private data class SearchHit(val subjectId: String, val scope: String, val source: String, val item: MemoItem)

private data class SubjectMemoRow(val subjectId: String, val total: Int, val lessonsWithMemo: Int)

/** نمایهٔ جستجوی همهٔ موارد حفظی (یک بار در پس‌زمینه ساخته می‌شود). */
private object MemoSearchIndex {
    @Volatile private var cached: List<SearchHit>? = null
    fun get(lessons: List<ZeroLesson>): List<SearchHit> = cached ?: synchronized(this) {
        cached ?: buildList {
            SubjectCatalog.subjects.forEach { meta ->
                MemorizationCatalog.subjectEssentials(meta.id).forEach { g ->
                    g.items.forEach { add(SearchHit(meta.id, SCOPE_ESS + meta.id, "${meta.shortTitle} • ${g.title}", it)) }
                }
                LessonMemo.goldenCodes(meta.id)?.items?.forEach { add(SearchHit(meta.id, SCOPE_ESS + meta.id, "${meta.shortTitle} • رمزهای طلایی", it)) }
                LessonMemo.flashcardItems(meta.id).forEach { add(SearchHit(meta.id, SCOPE_FLASH + meta.id, "${meta.shortTitle} • فلش‌کارت", it)) }
            }
            lessons.forEach { l ->
                val sid = l.normalizedSubjectId()
                LessonMemo.groupsFor(l, enrich = false).forEach { g -> g.items.forEach { add(SearchHit(sid, l.id, l.title, it)) } }
            }
        }.also { cached = it }
    }
}

/* ───────────── فهرست همهٔ دروس + جستجو ───────────── */

@Composable
fun MemorizeHubScreen(uiState: KonkoorUiState, nav: CalmNavigator) {
    val prefs = LocalCalmPrefs.current
    val store = rememberMemorizedStore()
    val summaries = remember(uiState.subjects, uiState.allLessons) { buildSubjectSummaries(uiState.subjects, uiState.allLessons, emptyMap()) }
    val lessonById = remember(uiState.allLessons) {
        if (uiState.allLessons === FlashcardAndQuizBank.allLessons) FlashcardAndQuizBank.lessonsById else uiState.allLessons.associateBy { it.id }
    }
    val next = remember(prefs.startStage, uiState.allLessons, uiState.lessonProgressMap) {
        buildPathState(prefs.startStage, uiState.allLessons, lessonById, uiState.lessonProgressMap).nextLesson
    }
    // شمارش‌ها و نمایهٔ جستجو در پس‌زمینه (بدون قفل شدن صفحه)
    val rows by produceState<List<SubjectMemoRow>?>(null, summaries) {
        value = withContext(Dispatchers.Default) {
            summaries.map { s ->
                val lessonCounts = s.lessons.map { LessonMemo.countFor(it) }
                SubjectMemoRow(
                    s.meta.id,
                    MemorizationCatalog.subjectEssentialCount(s.meta.id) + (LessonMemo.goldenCodes(s.meta.id)?.items?.size ?: 0) +
                        LessonMemo.flashcards(s.meta.id).size + lessonCounts.sum(),
                    lessonCounts.count { it > 0 }
                )
            }.filter { it.total > 0 }
        }
    }
    var query by rememberSaveable { mutableStateOf("") }
    val q = query.trim()
    val hits by produceState<List<SearchHit>>(emptyList(), q, uiState.allLessons) {
        value = if (q.length < 2) emptyList() else withContext(Dispatchers.Default) {
            MemoSearchIndex.get(uiState.allLessons).asSequence()
                .filter { it.item.title.contains(q, ignoreCase = true) || it.item.detail.contains(q, ignoreCase = true) }
                .take(60).toList()
        }
    }
    val summaryById = remember(summaries) { summaries.associateBy { it.meta.id } }

    LazyColumn(modifier = Modifier.fillMaxSize().testTag("memorize_hub_screen"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item(key = "hdr") {
            com.example.ui.calm.art.IllustratedHero(
                title = "قسمت‌های حفظی",
                subtitle = "اول این‌ها را حفظ کن، بعد درس را بخوان",
                accent = MaterialTheme.colorScheme.tertiary,
                onBack = { nav.pop() },
                tag = "memorize_hero",
                modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 12.dp, bottom = 4.dp),
                art = { m -> com.example.ui.calm.art.PageFlipBookArt(m, accent = MaterialTheme.colorScheme.tertiary) },
                footer = {
                    com.example.ui.calm.art.HeroStats(
                        listOf(
                            "۱" to "یک بار با دقت بخوان",
                            "۲" to "پیش از درس مرور کن",
                            "۳" to "حفظ شد؟ تیک بزن"
                        )
                    )
                }
            )
        }
        item(key = "search") {
            ModernSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "جستجو در همهٔ حفظی‌ها (فرمول، واژه، تاریخ…)",
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp).testTag("memo_search")
            )
        }
        if (q.length >= 2) {
            item(key = "hits_h") { SectionHeader(if (hits.isEmpty()) "نتیجه‌ای پیدا نشد" else "نتیجه‌ها (${faDigits(hits.size)})") }
            items(hits, key = { "hit_${it.scope}_${it.item.title.hashCode()}_${it.item.detail.hashCode()}" }) { h ->
                val color = SubjectCatalog.getSubjectById(h.subjectId).color
                MemoStandaloneCard(h.source, h.item, h.scope, color, store, Modifier.padding(horizontal = ScreenPadding, vertical = 5.dp)) {
                    when {
                        h.scope.startsWith(SCOPE_ESS) -> nav.push(Route.Memorize(h.subjectId))
                        h.scope.startsWith(SCOPE_FLASH) -> nav.push(Route.LessonMemorize(h.scope))
                        else -> nav.push(Route.LessonMemorize(h.scope))
                    }
                }
            }
            return@LazyColumn
        }
        if (next != null) {
            item(key = "next") {
                SectionHeader("پیش از درس بعدی‌ات")
                val subj = remember(next.id) { SubjectCatalog.getSubjectById(next.normalizedSubjectId()) }
                GroupCard {
                    GroupRow(
                        title = next.title,
                        subtitle = "${subj.shortTitle} • ${faDigits(next.memoItemCount())} مورد حفظی",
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
                    SkeletonBlock(height = 60.dp); SkeletonBlock(height = 60.dp); SkeletonBlock(height = 60.dp)
                }
            }
        } else {
            val byGroup = list.groupBy { summaryById[it.subjectId]?.group }
            SubjectGroup.entries.forEach { group ->
                val inGroup = byGroup[group].orEmpty()
                if (inGroup.isNotEmpty()) {
                    item(key = "memo_g_${group.name}") {
                        SectionHeader(group.title)
                        GroupCard {
                            inGroup.forEachIndexed { i, r ->
                                val meta = SubjectCatalog.getSubjectById(r.subjectId)
                                GroupRow(
                                    title = meta.shortTitle,
                                    subtitle = "${faDigits(r.total)} مورد حفظی • ${faDigits(r.lessonsWithMemo)} درس",
                                    leading = { SubjectSvgBadge(subjectId = meta.id, size = 36.dp, iconSize = 19.dp) },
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

/* ───────────── یک درس ───────────── */

@Composable
fun SubjectMemorizeScreen(subjectId: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val store = rememberMemorizedStore()
    val essentials = remember(subjectId) { MemorizationCatalog.subjectEssentials(subjectId) }
    val golden = remember(subjectId) { LessonMemo.goldenCodes(subjectId) }
    val flashCount = remember(subjectId) { LessonMemo.flashcards(subjectId).size }
    val books by produceState<List<Pair<BookGroup, List<Pair<ChapterGroup, List<Pair<ZeroLesson, Int>>>>>>?>(null, subjectId, uiState.allLessons) {
        value = withContext(Dispatchers.Default) {
            val lessons = subjectLessonsInOrder(subjectId, uiState.allLessons)
            buildBooks(subjectId, lessons, cacheable = uiState.allLessons === FlashcardAndQuizBank.allLessons).map { b ->
                b to b.chapters.map { ch -> ch to ch.lessons.map { it to LessonMemo.countFor(it) }.filter { it.second > 0 } }.filter { it.second.isNotEmpty() }
            }.filter { it.second.isNotEmpty() }
        }
    }
    val essScope = SCOPE_ESS + subjectId
    val essTotal = essentials.sumOf { it.items.size } + (golden?.items?.size ?: 0)
    val essDone = store.countIn(essScope)

    LazyColumn(modifier = Modifier.fillMaxSize().testTag("memorize_subject_$subjectId"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item(key = "hdr") {
            com.example.ui.calm.art.IllustratedHero(
                title = "حفظی‌های ${meta.shortTitle}",
                subtitle = "پیش از مطالعهٔ مفهومی",
                accent = meta.color,
                onBack = { nav.pop() },
                titleLarge = false,
                tag = "memorize_subject_hero",
                modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 12.dp, bottom = 4.dp),
                motifSubjectId = subjectId,
        art = { m -> com.example.ui.calm.art.SubjectIllustration(subjectId, m) },
                footer = {
                    if (essTotal > 0) {
                        Text(
                            "پایه‌ای‌ها: ${faDigits(essDone)} از ${faDigits(essTotal)} حفظ شد",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = androidx.compose.ui.graphics.Color.White
                        )
                        Spacer(Modifier.height(8.dp))
                        com.example.ui.calm.art.HeroBar(essDone.toFloat() / essTotal)
                    }
                }
            )
        }
        if (essTotal > 0) {
            item(key = "ess_h") { SectionHeader("پایه‌ای‌ها: اول این‌ها") }
            items(essentials, key = { "ess_${it.title}" }) { g ->
                MemoGroupCard(g, meta.color, essScope, store, Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp))
            }
            if (golden != null) {
                item(key = "golden") { MemoGroupCard(golden, meta.color, essScope, store, Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)) }
            }
        }
        if (flashCount > 0) {
            item(key = "flash") {
                SectionHeader("کارت‌های حفظی")
                GroupCard {
                    GroupRow(
                        title = "همهٔ فلش‌کارت‌های ${meta.shortTitle}",
                        subtitle = "${faDigits(flashCount)} کارت • ${faDigits(store.countIn(SCOPE_FLASH + subjectId))} حفظ شد",
                        icon = Icons.Filled.Style,
                        tint = readableAccent(meta.color),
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
            list.forEach { (book, chapters) ->
                item(key = "bk_${book.key}") { SectionHeader("حفظی‌های ${book.title}") }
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
                                    val doneN = store.countIn(l.id)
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
                item { EmptyStateView("برای این درس هنوز فهرست حفظی ثبت نشده است.") }
            }
        }
    }
}

/* ───────────── یک درسِ مشخص (یا همهٔ فلش‌کارت‌های یک درس) ───────────── */

@Composable
fun LessonMemorizeScreen(lessonId: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    if (lessonId.startsWith(SCOPE_FLASH)) {
        FlashcardMemoList(lessonId.removePrefix(SCOPE_FLASH), nav)
        return
    }
    val store = rememberMemorizedStore()
    val lessonById = remember(uiState.allLessons) {
        if (uiState.allLessons === FlashcardAndQuizBank.allLessons) FlashcardAndQuizBank.lessonsById else uiState.allLessons.associateBy { it.id }
    }
    // درس‌های کتابخانهٔ تکمیلی هم دکمهٔ «حفظی‌های این درس» دارند؛ آن‌ها را هم پیدا کن.
    val raw = lessonById[com.example.data.LessonIdAliases.resolve(lessonId)] ?: com.example.data.catalog.OptionalLibrary1406.byId[lessonId]
    if (raw == null) {
        Column(Modifier.fillMaxSize()) {
            BackHeader("قسمت‌های حفظی", onBack = { nav.pop() })
            QuietNote("این درس پیدا نشد.")
        }
        return
    }
    val subjectId = remember(raw.id) { raw.normalizedSubjectId() }
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val groups by produceState<List<MemoGroup>?>(null, raw.id) { value = withContext(Dispatchers.Default) { LessonMemo.groupsFor(raw) } }
    val essentials = remember(subjectId) { MemorizationCatalog.subjectEssentials(subjectId) }
    val cameFromLesson = nav.stack.getOrNull(nav.stack.lastIndex - 1).let { it is Route.Lesson && it.lessonId == lessonId }
    val c = MaterialTheme.colorScheme
    val total = groups?.sumOf { it.items.size } ?: 0
    val doneN = store.countIn(lessonId)

    LazyColumn(modifier = Modifier.fillMaxSize().testTag("memorize_lesson_screen"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item(key = "hdr") { BackHeader("حفظی‌های این درس", subtitle = lessonBreadcrumb(raw, subjectId), onBack = { nav.pop() }) }
        item(key = "top") {
            CalmCard(modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp), contentPadding = PaddingValues(18.dp)) {
                Text("پیش از مطالعه", style = MaterialTheme.typography.labelLarge, color = readableAccent(meta.color), fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(raw.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = c.onSurface)
                Spacer(Modifier.height(6.dp))
                Text(
                    when {
                        groups == null -> "در حال آماده‌سازی…"
                        total == 0 -> "این درس بخش حفظی جداگانه ندارد؛ پایه‌ای‌های ${meta.shortTitle} را مرور کن."
                        else -> "${faDigits(doneN)} از ${faDigits(total)} مورد حفظ شده • هر مورد را که حفظ شدی لمس کن."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
                if (total > 0) {
                    Spacer(Modifier.height(10.dp))
                    ThinProgress(doneN.toFloat() / total, height = 5.dp, barColor = readableAccent(meta.color))
                }
                Spacer(Modifier.height(14.dp))
                PrimaryAction(
                    text = if (cameFromLesson) "بازگشت به درس" else "شروع مطالعهٔ درس",
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    modifier = Modifier.fillMaxWidth().testTag("memo_start_lesson")
                ) { if (cameFromLesson) nav.pop() else nav.openLesson(lessonId) }
            }
        }
        val shown = groups
        if (shown != null) {
            if (shown.isEmpty()) {
                items(essentials.take(2), key = { "lm_e_${it.title}" }) { g ->
                    MemoGroupCard(g, meta.color, SCOPE_ESS + subjectId, store, Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp))
                }
            } else {
                items(shown, key = { "lm_${it.title}" }) { g ->
                    MemoGroupCard(g, meta.color, lessonId, store, Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp))
                }
            }
        }
    }
}

@Composable
private fun FlashcardMemoList(subjectId: String, nav: CalmNavigator) {
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val store = rememberMemorizedStore()
    val items = remember(subjectId) { LessonMemo.flashcardItems(subjectId) }
    var query by rememberSaveable(subjectId) { mutableStateOf("") }
    val filtered = remember(items, query) {
        val q = query.trim()
        if (q.isEmpty()) items else items.filter { it.title.contains(q, true) || it.detail.contains(q, true) }
    }
    val scope = SCOPE_FLASH + subjectId
    LazyColumn(modifier = Modifier.fillMaxSize().testTag("memo_flash_screen"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item(key = "hdr") {
            BackHeader("فلش‌کارت‌های ${meta.shortTitle}", subtitle = "${faDigits(store.countIn(scope))} از ${faDigits(items.size)} حفظ شد", onBack = { nav.pop() })
        }
        item(key = "search") {
            ModernSearchField(query, { query = it }, "جستجو در کارت‌ها…", Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp))
        }
        items(filtered, key = { "fc_${it.title.hashCode()}_${it.detail.hashCode()}" }) { item ->
            MemoStandaloneCard(null, item, scope, meta.color, store, Modifier.padding(horizontal = ScreenPadding, vertical = 5.dp), onOpen = null)
        }
    }
}

/* ───────────── کارت‌ها ───────────── */

/** کارت یک گروه حفظی؛ هر ردیف با لمس «حفظ شد» علامت می‌خورد. */
@Composable
fun MemoGroupCard(
    group: MemoGroup,
    accentRaw: Color,
    scope: String,
    store: MemorizedStore,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    val accent = readableAccent(accentRaw)
    CalmCard(modifier = modifier, contentPadding = PaddingValues(start = 6.dp, end = 6.dp, top = 14.dp, bottom = 6.dp)) {
        Row(Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(group.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.onSurface, modifier = Modifier.weight(1f))
            StatusPill(text = group.kind.label, color = accent)
        }
        Spacer(Modifier.height(4.dp))
        group.items.forEachIndexed { i, item ->
            MemoItemRow(item, i, scope, accent, store)
        }
    }
}

@Composable
private fun MemoItemRow(item: MemoItem, index: Int, scope: String, accent: Color, store: MemorizedStore, compact: Boolean = false) {
    val c = MaterialTheme.colorScheme
    val key = remember(scope, item) { LessonMemo.itemKey(scope, item) }
    val done = store.isMemorized(key)
    val badgeBg by animateColorAsState(if (done) accent else accent.copy(alpha = 0.13f), spring(), label = "memoBadge")
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { store.toggle(key) }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier.padding(top = 2.dp).size(24.dp).clip(CircleShape).background(badgeBg),
            contentAlignment = Alignment.Center
        ) {
            if (done) Icon(Icons.Filled.Check, contentDescription = "حفظ شد", tint = c.surface, modifier = Modifier.size(15.dp))
            else Text(faDigits(index + 1), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = accent)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                BidiFormatter.formatMixedPersianText(item.title),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (done) c.onSurfaceVariant else c.onSurface,
                maxLines = if (compact) 3 else Int.MAX_VALUE,
                overflow = TextOverflow.Ellipsis
            )
            val codeParse = remember(item.detail) { com.example.ui.calm.art.CodeLetterParser.parse(item.detail) }
            if (!compact && codeParse.isCode) {
                // v7 گرافیکی: رمزهای «حرف = معنا» به شکل کاشی‌های رنگی متصل به معنا
                Spacer(Modifier.height(6.dp))
                com.example.ui.calm.art.MnemonicCodeTiles(letters = codeParse.letters, base = accent)
                if (codeParse.rest.isNotEmpty()) {
                    Text(
                        BidiFormatter.formatMixedPersianText(codeParse.rest.joinToString("\n")),
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.onSurfaceVariant
                    )
                }
            } else if (item.detail.isNotBlank()) {
                // در نتیجه‌های جستجو فقط چکیده (۳ خط) دیده می‌شود؛ متن کامل با لمس کارت در صفحهٔ همان درس باز است.
                Text(
                    BidiFormatter.formatMixedPersianText(item.detail),
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.onSurfaceVariant,
                    maxLines = if (compact) 3 else Int.MAX_VALUE,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** کارت تکی (نتیجهٔ جستجو یا فلش‌کارت) با تیک «حفظ شد». */
@Composable
private fun MemoStandaloneCard(
    source: String?,
    item: MemoItem,
    scope: String,
    rawColor: Color,
    store: MemorizedStore,
    modifier: Modifier = Modifier,
    onOpen: (() -> Unit)?
) {
    val accent = readableAccent(rawColor)
    CalmCard(modifier = modifier, onClick = onOpen, contentPadding = PaddingValues(start = 6.dp, end = 6.dp, top = 8.dp, bottom = 4.dp)) {
        if (source != null) {
            Text(
                source,
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
        }
        MemoItemRow(item, 0, scope, accent, store, compact = onOpen != null)
    }
}

/** کارت «پیش از درس بعدی، این‌ها را حفظ کن» برای صفحهٔ امروز. */
@Composable
fun MemorizeBeforeCard(next: ZeroLesson, nav: CalmNavigator, modifier: Modifier = Modifier) {
    val subjectId = remember(next.id) { next.normalizedSubjectId() }
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val preview: MemoGroup? = remember(next.id) {
        LessonMemo.groupsFor(next, enrich = false).firstOrNull() ?: MemorizationCatalog.subjectEssentials(subjectId).firstOrNull()
    }
    val c = MaterialTheme.colorScheme
    val warm = Tone.tertiary
    CalmCard(
        modifier = modifier.testTag("today_memorize_card"),
        onClick = { nav.push(Route.LessonMemorize(next.id)) },
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(warm.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = warm, modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("اول این‌ها را حفظ کن", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.onSurface)
                Text(preview?.title ?: "حفظی‌های ${meta.shortTitle}", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        val items = preview?.items.orEmpty().take(3)
        if (items.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            items.forEach { item ->
                Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                    Box(Modifier.padding(top = 8.dp).size(5.dp).clip(CircleShape).background(readableAccent(meta.color)))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        BidiFormatter.formatMixedPersianText(if (item.detail.isBlank()) item.title else "${item.title}: ${item.detail}"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
