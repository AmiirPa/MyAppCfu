package com.example.ui.calm

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FilterAltOff
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.example.data.curriculum.SubjectCatalog
import com.example.data.memorization.MemoBank
import com.example.data.memorization.MemoBook
import com.example.data.memorization.MemoEntry
import com.example.data.memorization.MemoKind
import com.example.data.memorization.MemorizedStore
import com.example.ui.components.MemoFigureView

/*
 * «دفترچهٔ حفظی کتاب‌محور» — همهٔ قاعده‌ها، فرمول‌ها، جدول‌ها، تاریخ‌ها، آیه‌ها و واژه‌های کتاب‌های رسمی
 * (پایهٔ اول تا دوازدهم انسانی و منابع فرهنگیان) با شکل‌های برداری.
 *  • جستجو (بی‌حساس به ی/ي، ک/ك، نیم‌فاصله و حرکات) • فیلتر پایه، کتاب، درس، نوع، «فقط شکل‌دار»، «فقط حفظ‌نشده‌ها»
 *  • دو حالت: فهرست (با خودآزمایی = پنهان‌کردن جواب) و کارت‌های چرخان (لمس = پشت کارت؛ «بلد بودم» = حفظ شد)
 *  • «حفظ شد» با کلید پایدار memo:<id> در همان انبار MemorizedStore ذخیره می‌شود.
 */

@Composable
private fun arabicAware(raw: String): AnnotatedString {
    val spec = com.example.ui.calm.reading.currentArabicFont()
    return remember(raw, spec) {
        buildAnnotatedString {
            val text = com.example.ui.math.MathEngine.isolateInline(raw)
            append(text)
            for (r in com.example.ui.calm.reading.ArabicScript.fontRuns(text)) {
                addStyle(SpanStyle(fontFamily = if (r.isVerse) spec.verseFamily else spec.family, fontSize = spec.scale.em), r.start, r.end)
            }
        }
    }
}

@Stable
internal class MemoBookFilterState(
    val scoped: List<MemoEntry>,
    val books: List<MemoBook>,
    val grades: List<Int>,
    val kinds: List<MemoKind>,
    val queryState: androidx.compose.runtime.MutableState<String>,
    val gradeState: androidx.compose.runtime.MutableState<Int?>,
    val bookCodeState: androidx.compose.runtime.MutableState<String?>,
    val lessonState: androidx.compose.runtime.MutableState<Int?>,
    val kindNameState: androidx.compose.runtime.MutableState<String?>,
    val cardModeState: androidx.compose.runtime.MutableState<Boolean>,
    val recallState: androidx.compose.runtime.MutableState<Boolean>,
    val onlyUnlearnedState: androidx.compose.runtime.MutableState<Boolean>,
    val onlyFiguresState: androidx.compose.runtime.MutableState<Boolean>,
    val shuffleSeedState: androidx.compose.runtime.MutableIntState
) {
    var query by queryState
    var grade by gradeState
    var bookCode by bookCodeState
    var lesson by lessonState
    var kindName by kindNameState
    var cardMode by cardModeState
    var recall by recallState
    var onlyUnlearned by onlyUnlearnedState
    var onlyFigures by onlyFiguresState
    var shuffleSeed by shuffleSeedState

    val kind: MemoKind?
        get() = kindName?.let { runCatching { MemoKind.valueOf(it) }.getOrNull() }

    val hasActiveFilters: Boolean
        get() = query.isNotBlank() || grade != null || bookCode != null || lesson != null || kindName != null || onlyUnlearned || onlyFigures

    fun clearFilters() {
        query = ""
        grade = null
        bookCode = null
        lesson = null
        kindName = null
        onlyUnlearned = false
        onlyFigures = false
    }
}

@Composable
internal fun rememberMemoBookFilterState(subjectId: String?): MemoBookFilterState {
    val scoped = remember(subjectId) { if (subjectId == null) MemoBank.all else MemoBank.forSubject(subjectId) }
    val books = remember(scoped) { scoped.map { it.book }.distinctBy { it.code }.sortedWith(compareBy({ it.grade }, { it.code })) }
    val grades = remember(books) { books.map { it.grade }.distinct().sorted() }
    val kinds = remember(scoped) { MemoKind.entries.filter { k -> scoped.any { it.kind == k } } }
    val queryState = rememberSaveable(subjectId) { mutableStateOf("") }
    val gradeState = rememberSaveable(subjectId) { mutableStateOf<Int?>(null) }
    val bookCodeState = rememberSaveable(subjectId) { mutableStateOf<String?>(null) }
    val lessonState = rememberSaveable(subjectId) { mutableStateOf<Int?>(null) }
    val kindNameState = rememberSaveable(subjectId) { mutableStateOf<String?>(null) }
    val cardModeState = rememberSaveable(subjectId) { mutableStateOf(false) }
    val recallState = rememberSaveable(subjectId) { mutableStateOf(false) }
    val onlyUnlearnedState = rememberSaveable(subjectId) { mutableStateOf(false) }
    val onlyFiguresState = rememberSaveable(subjectId) { mutableStateOf(false) }
    val shuffleSeedState = rememberSaveable(subjectId) { mutableIntStateOf(0) }
    return remember(subjectId) {
        MemoBookFilterState(
            scoped = scoped,
            books = books,
            grades = grades,
            kinds = kinds,
            queryState = queryState,
            gradeState = gradeState,
            bookCodeState = bookCodeState,
            lessonState = lessonState,
            kindNameState = kindNameState,
            cardModeState = cardModeState,
            recallState = recallState,
            onlyUnlearnedState = onlyUnlearnedState,
            onlyFiguresState = onlyFiguresState,
            shuffleSeedState = shuffleSeedState
        )
    }
}

@Composable
fun MemoBookScreen(subjectId: String?, nav: CalmNavigator) {
    val store = rememberMemorizedStore()
    val accent = readableAccent(subjectId?.let { SubjectCatalog.getSubjectById(it).color } ?: MaterialTheme.colorScheme.tertiary)
    val state = rememberMemoBookFilterState(subjectId)

    val scopeKeys = remember(state.scoped, state.grade, state.bookCode, state.lesson) {
        state.scoped.filter { e ->
            (state.grade == null || e.grade == state.grade) &&
                (state.bookCode == null || e.book.code == state.bookCode) &&
                (state.lesson == null || e.lesson == state.lesson)
        }.map { it.storeKey }
    }
    val done = remember(scopeKeys, store.keys) { scopeKeys.count { it in store.keys } }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("memo_book_screen"),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        item(key = "hero") {
            com.example.ui.calm.art.IllustratedHero(
                title = "دفترچهٔ حفظی کتاب‌ها",
                subtitle = subjectId?.let { SubjectCatalog.getSubjectById(it).shortTitle + " • مطابق کتاب‌های چاپ ۱۴۰۵" }
                    ?: "قاعده، فرمول، جدول، تاریخ، آیه و واژه؛ مطابق کتاب‌های چاپ ۱۴۰۵ با شکل",
                accent = accent,
                onBack = { nav.pop() },
                tag = "memo_book_hero",
                modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 12.dp, bottom = 4.dp),
                footer = {
                    if (scopeKeys.isNotEmpty()) {
                        Text(
                            "${faDigits(done)} از ${faDigits(scopeKeys.size)} مورد حفظ شده",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        com.example.ui.calm.art.HeroBar(done.toFloat() / scopeKeys.size)
                    }
                }
            )
        }
        memoBookBrowserItems(state = state, store = store, accent = accent)
    }
}

/** اقلام کامل مرور، جستجو، فیلتر و کارت‌های چرخان دفترچهٔ کتاب‌محور؛ قابل استفاده هم در صفحهٔ مستقل و هم در صفحهٔ هر درس. */
internal fun LazyListScope.memoBookBrowserItems(
    state: MemoBookFilterState,
    store: MemorizedStore,
    accent: Color,
    searchPlaceholder: String = "جستجو: «حال»، «کشش»، «فاعلاتن»، «صفویه»…"
) {
    val booksInGrade = state.books.filter { state.grade == null || it.grade == state.grade }
    val lessons = if (state.bookCode == null) {
        if (booksInGrade.size == 1) {
            val singleCode = booksInGrade.first().code
            state.scoped.filter { it.book.code == singleCode }.map { it.lesson to it.lessonTitle }.distinctBy { it.first }.sortedBy { it.first }
        } else emptyList()
    } else {
        state.scoped.filter { it.book.code == state.bookCode }.map { it.lesson to it.lessonTitle }.distinctBy { it.first }.sortedBy { it.first }
    }
    val kind = state.kind
    val filtered = state.scoped.filter { e ->
        (state.grade == null || e.grade == state.grade) &&
            (state.bookCode == null || e.book.code == state.bookCode) &&
            (state.lesson == null || e.lesson == state.lesson) &&
            (kind == null || e.kind == kind) &&
            (!state.onlyFigures || e.figure != null) &&
            (!state.onlyUnlearned || !store.isMemorized(e.storeKey)) &&
            MemoBank.matches(e, state.query)
    }.let { if (state.shuffleSeed == 0) it else it.shuffled(kotlin.random.Random(state.shuffleSeed)) }

    val scopeKeys = state.scoped.filter { e ->
        (state.grade == null || e.grade == state.grade) &&
            (state.bookCode == null || e.book.code == state.bookCode) &&
            (state.lesson == null || e.lesson == state.lesson)
    }.map { it.storeKey }
    val done = scopeKeys.count { it in store.keys }

    item(key = "mb_search") {
        ModernSearchField(
            value = state.query,
            onValueChange = { state.query = it },
            placeholder = searchPlaceholder,
            modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp).testTag("memo_book_search")
        )
    }
    if (state.grades.size > 1) item(key = "mb_grades") {
        ChipRow("memo_grade_row") {
            Chip("همهٔ پایه‌ها", state.grade == null, accent, "memo_grade_all") {
                state.grade = null; state.bookCode = null; state.lesson = null
            }
            state.grades.forEach { g ->
                Chip(MemoBank.gradeLabel(g), state.grade == g, accent, "memo_grade_$g") {
                    state.grade = if (state.grade == g) null else g
                    state.bookCode = null
                    state.lesson = null
                }
            }
        }
    }
    if (booksInGrade.size > 1) item(key = "mb_books") {
        ChipRow("memo_book_row") {
            Chip("همهٔ کتاب‌ها", state.bookCode == null, accent, "memo_book_all") {
                state.bookCode = null; state.lesson = null
            }
            booksInGrade.forEach { b ->
                Chip(b.shortTitle, state.bookCode == b.code, accent, "memo_book_${b.code}") {
                    state.bookCode = if (state.bookCode == b.code) null else b.code
                    state.lesson = null
                }
            }
        }
    }
    if (lessons.size > 1) item(key = "mb_lessons") {
        ChipRow("memo_lesson_row") {
            Chip("همهٔ درس‌ها", state.lesson == null, accent, "memo_lesson_all") { state.lesson = null }
            lessons.forEach { (no, title) ->
                val label = if (no == 0) "کل کتاب" else "درس ${faDigits(no)}" + if (title.isNotBlank()) " · ${title.take(18)}" else ""
                Chip(label, state.lesson == no, accent, "memo_lesson_$no") {
                    state.lesson = if (state.lesson == no) null else no
                }
            }
        }
    }
    if (state.kinds.size > 1) item(key = "mb_kinds") {
        MemoKindFilterRow(
            availableKinds = state.kinds,
            selectedKind = kind,
            onSelectKind = { state.kindName = it?.name },
            accent = accent
        )
    }
    item(key = "mb_modes") {
        ChipRow("memo_mode_row") {
            IconChip(
                label = if (state.cardMode) "کارت‌های خودآزمایی" else "فهرست",
                selected = state.cardMode,
                accent = accent,
                icon = if (state.cardMode) Icons.Filled.Style else Icons.Filled.ViewAgenda,
                tag = "memo_mode_toggle"
            ) { state.cardMode = !state.cardMode }
            if (!state.cardMode) {
                IconChip("جواب پنهان", state.recall, accent, Icons.Filled.Style, "memo_book_recall") {
                    state.recall = !state.recall
                }
            }
            IconChip("فقط حفظ‌نشده‌ها", state.onlyUnlearned, accent, Icons.Filled.Check, "memo_book_unlearned") {
                state.onlyUnlearned = !state.onlyUnlearned
            }
            IconChip("فقط شکل‌دار", state.onlyFigures, accent, Icons.Filled.Image, "memo_book_figures") {
                state.onlyFigures = !state.onlyFigures
            }
            IconChip("درهم", state.shuffleSeed != 0, accent, Icons.Filled.Shuffle, "memo_book_shuffle") {
                state.shuffleSeed = if (state.shuffleSeed == 0) (1..Int.MAX_VALUE).random() else 0
            }
        }
    }
    item(key = "mb_count") {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProgressRing(
                fraction = if (scopeKeys.isEmpty()) 0f else done.toFloat() / scopeKeys.size,
                size = 44.dp,
                stroke = 5.dp,
                label = if (scopeKeys.isEmpty()) "۰٪" else faDigits((done * 100 / scopeKeys.size)) + "٪",
                barColor = accent
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (filtered.isEmpty()) "موردی پیدا نشد" else "${faDigits(filtered.size)} مورد",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                val b = state.bookCode?.let { c -> state.books.firstOrNull { it.code == c } }
                Text(
                    b?.let { "${it.title} • پایهٔ ${MemoBank.gradeLabel(it.grade)} • کد ${faDigits(it.code)}" }
                        ?: "${faDigits(state.books.size)} کتاب • ${faDigits(state.scoped.count { it.figure != null })} شکل و جدول",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (state.hasActiveFilters) {
                TextButton(
                    onClick = { state.clearFilters() },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Filled.FilterAltOff, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("پاک", color = accent, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
    if (filtered.isEmpty()) {
        item(key = "mb_empty") {
            CalmCard(
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp),
                contentPadding = PaddingValues(18.dp)
            ) {
                Text(
                    "با فیلتر فعلی موردی پیدا نشد.",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "فیلترها یا متن جستجو را تغییر بده تا همهٔ جدول‌ها و نکته‌های کتاب دوباره دیده شوند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (state.hasActiveFilters) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = { state.clearFilters() }) {
                        Icon(Icons.Filled.FilterAltOff, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("پاک کردن همهٔ فیلترها")
                    }
                }
            }
        }
    } else if (state.cardMode) {
        item(key = "mb_cards") {
            MemoFlipDeck(filtered, store, accent)
        }
    } else {
        items(filtered, key = { "mb_${it.id}" }) { e ->
            MemoEntryCard(
                e, store, state.recall, accent,
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun ChipRow(tag: String, content: @Composable () -> Unit) {
    androidx.compose.foundation.lazy.LazyRow(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp).testTag(tag),
        contentPadding = PaddingValues(horizontal = ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { content() } }
    }
}

private fun contrastOn(bg: Color): Color =
    if (bg.red * 0.299f + bg.green * 0.587f + bg.blue * 0.114f > 0.6f) Color(0xFF111413) else Color.White

@Composable
private fun Chip(label: String, selected: Boolean, accent: Color, tag: String, onClick: () -> Unit) {
    val fg = contrastOn(accent)
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, maxLines = 1, softWrap = false) },
        shape = RoundedCornerShape(14.dp),
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accent, selectedLabelColor = fg),
        modifier = Modifier.minimumInteractiveComponentSize().testTag(tag)
    )
}

@Composable
private fun IconChip(label: String, selected: Boolean, accent: Color, icon: androidx.compose.ui.graphics.vector.ImageVector, tag: String, onClick: () -> Unit) {
    val fg = contrastOn(accent)
    FilterChip(
        selected = selected,
        onClick = onClick,
        leadingIcon = { Icon(icon, null, modifier = Modifier.size(18.dp)) },
        label = { Text(label, maxLines = 1, softWrap = false) },
        shape = RoundedCornerShape(14.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = accent,
            selectedLabelColor = fg,
            selectedLeadingIconColor = fg
        ),
        modifier = Modifier.minimumInteractiveComponentSize().testTag(tag)
    )
}

@Composable
private fun MetaLine(e: MemoEntry, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = RoundedCornerShape(8.dp), color = accent.copy(alpha = 0.14f)) {
            Text(
                e.kind.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = accent,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            buildString {
                append(e.book.shortTitle)
                if (e.lesson > 0) append(" • درس ").append(faDigits(e.lesson))
                if (e.lessonTitle.isNotBlank()) append(" · ").append(e.lessonTitle)
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AnswerBlock(e: MemoEntry, accent: Color) {
    val cs = MaterialTheme.colorScheme
    val bodyFormatted = remember(e.body) { formatMemoDetail(e.body) }
    val exampleFormatted = remember(e.example) { formatMemoDetail(e.example) }
    val mnemonicFormatted = remember(e.mnemonic) { formatMemoDetail(e.mnemonic) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            arabicAware(bodyFormatted),
            style = MaterialTheme.typography.bodyMedium,
            color = cs.onSurface,
            lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.18f
        )
        if (exampleFormatted.isNotBlank()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.08f))
                    .padding(10.dp)
            ) {
                Text(arabicAware("مثال: " + exampleFormatted), style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
            }
        }
        if (mnemonicFormatted.isNotBlank()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text("رمز یادسپاری: ", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = accent)
                Text(arabicAware(mnemonicFormatted), style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
            }
        }
        e.figure?.let { MemoFigureView(it) }
        if (e.ref.isNotBlank()) {
            Text("منبع: " + e.ref, style = MaterialTheme.typography.bodyMedium.atLeast14(), color = cs.onSurfaceVariant.copy(alpha = 0.8f))
        }
    }
}

@Composable
fun MemoEntryCard(e: MemoEntry, store: MemorizedStore, recall: Boolean, accent: Color, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val memorized = store.isMemorized(e.storeKey)
    var revealed by remember(e.id, recall) { mutableStateOf(!recall) }
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(cs.surfaceContainerLow)
            .border(1.dp, if (memorized) accent.copy(alpha = 0.55f) else cs.outlineVariant.copy(alpha = 0.7f), shape)
            .clickable(enabled = recall) { revealed = !revealed }
            .padding(14.dp)
            .testTag("memo_entry_${e.id}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MetaLine(e, accent)
        Text(arabicAware(e.title), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = cs.onSurface)
        AnimatedVisibility(revealed) { AnswerBlock(e, accent) }
        if (!revealed) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.10f)
            ) {
                Text(
                    "لمس کن تا پاسخ، مثال و شکل را ببینی",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.weight(1f))
            MemorizedChip(memorized) { store.toggle(e.storeKey) }
        }
    }
}

@Composable
fun MemoFlipDeck(entries: List<MemoEntry>, store: MemorizedStore, accent: Color) {
    val cs = MaterialTheme.colorScheme
    if (entries.isEmpty()) {
        Text("کارتی برای این فیلتر نیست.", modifier = Modifier.padding(ScreenPadding), color = cs.onSurfaceVariant)
        return
    }
    val entriesKey = remember(entries) { entries.joinToString(",") { it.id }.hashCode() }
    var index by rememberSaveable(entriesKey) { mutableIntStateOf(0) }
    val i = index.coerceIn(0, entries.lastIndex)
    val e = entries[i]
    var flipped by remember(e.id, i) { mutableStateOf(false) }
    val reduce = com.example.ui.calm.art.reduceMotion()
    val rot by animateFloatAsState(if (flipped) 180f else 0f, animationSpec = tween(if (reduce) 0 else 420), label = "memoFlip")
    val memorized = store.isMemorized(e.storeKey)
    Column(Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "کارت ${faDigits(i + 1)} از ${faDigits(entries.size)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = cs.onSurfaceVariant
                )
                Spacer(Modifier.weight(1f))
                if (memorized) StatusPill("حفظ شده ✓", CalmSuccess)
            }
            ThinProgress((i + 1).toFloat() / entries.size, height = 4.dp, barColor = accent)
        }
        val shape = RoundedCornerShape(24.dp)
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 260.dp)
                .graphicsLayer { rotationY = rot; cameraDistance = 14f * density }
                .clip(shape)
                .background(if (rot <= 90f) accent.copy(alpha = 0.09f) else cs.surfaceContainerHigh)
                .border(1.5.dp, accent.copy(alpha = 0.5f), shape)
                .clickable { flipped = !flipped }
                .padding(18.dp)
                .testTag("memo_flip_card"),
            contentAlignment = if (rot <= 90f) Alignment.Center else Alignment.TopStart
        ) {
            if (rot <= 90f) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    MetaLine(e, accent)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
                    ) {
                        Text(
                            "به یاد بیاور:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        arabicAware(e.title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text("لمس کارت ← دیدن پاسخ", style = MaterialTheme.typography.labelMedium, color = accent)
                }
            } else {
                Column(Modifier.graphicsLayer { rotationY = 180f }, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(arabicAware(e.title), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accent, modifier = Modifier.weight(1f))
                        Text("لمس کارت ← برگشت", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                    }
                    AnswerBlock(e, accent)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(
                onClick = { index = (i - 1).coerceAtLeast(0) },
                enabled = i > 0,
                modifier = Modifier.minimumInteractiveComponentSize().testTag("memo_flip_prev")
            ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "قبلی") }
            OutlinedButton(
                onClick = { flipped = false; index = if (i < entries.lastIndex) i + 1 else 0 },
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("memo_flip_again")
            ) {
                Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("دوباره بپرس")
            }
            Button(
                onClick = {
                    if (!memorized) store.toggle(e.storeKey)
                    if (i < entries.lastIndex) index = i + 1
                },
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = contrastOn(accent)),
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("memo_flip_known")
            ) {
                Icon(Icons.Filled.Check, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (memorized) "حفظم ✓" else "بلد بودم")
            }
            OutlinedButton(
                onClick = { index = (i + 1).coerceAtMost(entries.lastIndex) },
                enabled = i < entries.lastIndex,
                modifier = Modifier.minimumInteractiveComponentSize().testTag("memo_flip_next")
            ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "بعدی") }
        }
    }
}

/** کارت ورود به دفترچه (در مرکز حفظ‌کردنی‌ها و صفحهٔ هر درس). */
@Composable
fun MemoBookEntryCard(subjectId: String?, nav: CalmNavigator, modifier: Modifier = Modifier) {
    val entries = remember(subjectId) { if (subjectId == null) MemoBank.all else MemoBank.forSubject(subjectId) }
    val count = entries.size
    if (count == 0) return
    val figs = remember(entries) { entries.count { it.figure != null } }
    val books = remember(entries) { entries.map { it.book.code }.distinct().size }
    GroupCard(modifier) {
        GroupRow(
            title = "دفترچهٔ حفظی کتاب‌ها (جدول و شکل)",
            subtitle = "${faDigits(count)} مورد • ${faDigits(books)} کتاب • ${faDigits(figs)} شکل و جدول • کارت خودآزمایی",
            leading = { IconBubble(Icons.Filled.Style, size = 36.dp) },
            onClick = { nav.push(Route.MemoBook(subjectId)) },
            modifier = Modifier.testTag("memo_book_entry")
        )
    }
}
