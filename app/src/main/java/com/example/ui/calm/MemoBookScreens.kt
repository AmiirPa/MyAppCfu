package com.example.ui.calm

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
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
import com.example.ui.svgtext.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
    // فونت عبارات عربی از تنظیمات کاربر (LocalArabicFont)؛ قلم فارسی دست نمی‌خورد.
    val spec = com.example.ui.calm.reading.currentArabicFont()
    return androidx.compose.runtime.remember(raw, spec) {
        buildAnnotatedString {
            // موتور مرکزی ریاضی: فرمول‌های داخل متن حفظی جزیرهٔ چپ‌به‌راست می‌شوند؛ بقیهٔ نویسه‌ها (عربی با حرکات) دست‌نخورده.
            val text = com.example.ui.math.MathEngine.isolateInline(raw)
            append(text)
            for (r in com.example.ui.calm.reading.ArabicScript.fontRuns(text)) {
                addStyle(SpanStyle(fontFamily = if (r.isVerse) spec.verseFamily else spec.family, fontSize = spec.scale.em), r.start, r.end)
            }
        }
    }
}

@Composable
fun MemoBookScreen(subjectId: String?, nav: CalmNavigator) {
    if (com.example.ui.theme.isMinimalUi()) MemoBookScreenMinimal(subjectId = subjectId, nav = nav) else MemoBookScreenClassic(subjectId = subjectId, nav = nav)
}

@Composable
private fun MemoBookScreenClassic(subjectId: String?, nav: CalmNavigator) {
    val store = rememberMemorizedStore()
    val accent = readableAccent(subjectId?.let { SubjectCatalog.getSubjectById(it).color } ?: MaterialTheme.colorScheme.tertiary)

    var query by rememberSaveable { mutableStateOf("") }
    var grade by rememberSaveable { mutableStateOf<Int?>(null) }
    var bookCode by rememberSaveable { mutableStateOf<String?>(null) }
    var lesson by rememberSaveable { mutableStateOf<Int?>(null) }
    var kindName by rememberSaveable { mutableStateOf<String?>(null) }
    var cardMode by rememberSaveable { mutableStateOf(false) }
    var recall by rememberSaveable { mutableStateOf(false) }
    var onlyUnlearned by rememberSaveable { mutableStateOf(false) }
    var onlyFigures by rememberSaveable { mutableStateOf(false) }
    var shuffleSeed by rememberSaveable { mutableIntStateOf(0) }
    val kind = remember(kindName) { kindName?.let { runCatching { MemoKind.valueOf(it) }.getOrNull() } }

    val scoped = remember(subjectId) { if (subjectId == null) MemoBank.all else MemoBank.forSubject(subjectId) }
    val books = remember(scoped) { scoped.map { it.book }.distinctBy { it.code }.sortedWith(compareBy({ it.grade }, { it.code })) }
    val grades = remember(books) { books.map { it.grade }.distinct().sorted() }
    val booksInGrade = remember(books, grade) { books.filter { grade == null || it.grade == grade } }
    val lessons = remember(scoped, bookCode) {
        if (bookCode == null) emptyList()
        else scoped.filter { it.book.code == bookCode }.map { it.lesson to it.lessonTitle }.distinctBy { it.first }.sortedBy { it.first }
    }
    val kinds = remember(scoped) { MemoKind.entries.filter { k -> scoped.any { it.kind == k } } }

    val filtered = remember(scoped, query, grade, bookCode, lesson, kind, onlyFigures, onlyUnlearned, store.keys, shuffleSeed) {
        val base = scoped.filter { e ->
            (grade == null || e.grade == grade) &&
                (bookCode == null || e.book.code == bookCode) &&
                (lesson == null || e.lesson == lesson) &&
                (kind == null || e.kind == kind) &&
                (!onlyFigures || e.figure != null) &&
                (!onlyUnlearned || !store.isMemorized(e.storeKey)) &&
                MemoBank.matches(e, query)
        }
        if (shuffleSeed == 0) base else base.shuffled(kotlin.random.Random(shuffleSeed))
    }
    val scopeKeys = remember(scoped, grade, bookCode, lesson) {
        scoped.filter { e -> (grade == null || e.grade == grade) && (bookCode == null || e.book.code == bookCode) && (lesson == null || e.lesson == lesson) }
            .map { it.storeKey }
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
                art = { m -> com.example.ui.calm.art.PageFlipBookArt(m, accent = accent) },
                footer = {
                    if (scopeKeys.isNotEmpty()) {
                        Text(
                            "${faDigits(done)} از ${faDigits(scopeKeys.size)} مورد حفظ شده",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(Modifier.height(8.dp))
                        com.example.ui.calm.art.HeroBar(done.toFloat() / scopeKeys.size)
                    }
                }
            )
        }
        item(key = "search") {
            ModernSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "جستجو: «حال»، «کشش»، «فاعلاتن»، «صفویه»…",
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp).testTag("memo_book_search")
            )
        }
        if (grades.size > 1) item(key = "grades") {
            ChipRow("memo_grade_row") {
                Chip("همهٔ پایه‌ها", grade == null, accent, "memo_grade_all") { grade = null; bookCode = null; lesson = null }
                grades.forEach { g ->
                    Chip(MemoBank.gradeLabel(g), grade == g, accent, "memo_grade_$g") {
                        grade = if (grade == g) null else g; bookCode = null; lesson = null
                    }
                }
            }
        }
        if (booksInGrade.size > 1) item(key = "books") {
            ChipRow("memo_book_row") {
                Chip("همهٔ کتاب‌ها", bookCode == null, accent, "memo_book_all") { bookCode = null; lesson = null }
                booksInGrade.forEach { b ->
                    Chip(b.shortTitle, bookCode == b.code, accent, "memo_book_${b.code}") {
                        bookCode = if (bookCode == b.code) null else b.code; lesson = null
                    }
                }
            }
        }
        if (lessons.size > 1) item(key = "lessons") {
            ChipRow("memo_lesson_row") {
                Chip("همهٔ درس‌ها", lesson == null, accent, "memo_lesson_all") { lesson = null }
                lessons.forEach { (no, title) ->
                    val label = if (no == 0) "کل کتاب" else "درس ${faDigits(no)}" + if (title.isNotBlank()) " · ${title.take(18)}" else ""
                    Chip(label, lesson == no, accent, "memo_lesson_$no") { lesson = if (lesson == no) null else no }
                }
            }
        }
        if (kinds.size > 1) item(key = "kinds") {
            MemoKindFilterRow(availableKinds = kinds, selectedKind = kind, onSelectKind = { kindName = it?.name }, accent = accent)
        }
        item(key = "modes") {
            ChipRow("memo_mode_row") {
                IconChip(if (cardMode) "کارت‌های خودآزمایی" else "فهرست", cardMode, accent, if (cardMode) Icons.Filled.Style else Icons.Filled.ViewAgenda, "memo_mode_toggle") { cardMode = !cardMode }
                if (!cardMode) IconChip("جواب پنهان", recall, accent, Icons.Filled.Style, "memo_book_recall") { recall = !recall }
                IconChip("فقط حفظ‌نشده‌ها", onlyUnlearned, accent, Icons.Filled.Check, "memo_book_unlearned") { onlyUnlearned = !onlyUnlearned }
                IconChip("فقط شکل‌دار", onlyFigures, accent, Icons.Filled.Image, "memo_book_figures") { onlyFigures = !onlyFigures }
                IconChip("درهم", shuffleSeed != 0, accent, Icons.Filled.Shuffle, "memo_book_shuffle") {
                    shuffleSeed = if (shuffleSeed == 0) (1..Int.MAX_VALUE).random() else 0
                }
            }
        }
        item(key = "count") {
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
                    val b = bookCode?.let { c -> books.firstOrNull { it.code == c } }
                    Text(
                        b?.let { "${it.title} • پایهٔ ${MemoBank.gradeLabel(it.grade)} • کد ${faDigits(it.code)}" }
                            ?: "${faDigits(books.size)} کتاب • ${faDigits(scoped.count { it.figure != null })} شکل و جدول",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (cardMode) {
            item(key = "cards") {
                MemoFlipDeck(filtered, store, accent)
            }
        } else {
            items(filtered, key = { it.id }) { e ->
                MemoEntryCard(
                    e, store, recall, accent,
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun MemoBookScreenMinimal(subjectId: String?, nav: CalmNavigator) {
    val store = rememberMemorizedStore()
    val accent = readableAccent(subjectId?.let { SubjectCatalog.getSubjectById(it).color } ?: MaterialTheme.colorScheme.tertiary)

    var query by rememberSaveable { mutableStateOf("") }
    var grade by rememberSaveable { mutableStateOf<Int?>(null) }
    var bookCode by rememberSaveable { mutableStateOf<String?>(null) }
    var lesson by rememberSaveable { mutableStateOf<Int?>(null) }
    var kindName by rememberSaveable { mutableStateOf<String?>(null) }
    var cardMode by rememberSaveable { mutableStateOf(false) }
    var recall by rememberSaveable { mutableStateOf(false) }
    var onlyUnlearned by rememberSaveable { mutableStateOf(false) }
    var onlyFigures by rememberSaveable { mutableStateOf(false) }
    var shuffleSeed by rememberSaveable { mutableIntStateOf(0) }
    val kind = remember(kindName) { kindName?.let { runCatching { MemoKind.valueOf(it) }.getOrNull() } }

    val scoped = remember(subjectId) { if (subjectId == null) MemoBank.all else MemoBank.forSubject(subjectId) }
    val books = remember(scoped) { scoped.map { it.book }.distinctBy { it.code }.sortedWith(compareBy({ it.grade }, { it.code })) }
    val grades = remember(books) { books.map { it.grade }.distinct().sorted() }
    val booksInGrade = remember(books, grade) { books.filter { grade == null || it.grade == grade } }
    val lessons = remember(scoped, bookCode) {
        if (bookCode == null) emptyList()
        else scoped.filter { it.book.code == bookCode }.map { it.lesson to it.lessonTitle }.distinctBy { it.first }.sortedBy { it.first }
    }
    val kinds = remember(scoped) { MemoKind.entries.filter { k -> scoped.any { it.kind == k } } }

    val filtered = remember(scoped, query, grade, bookCode, lesson, kind, onlyFigures, onlyUnlearned, store.keys, shuffleSeed) {
        val base = scoped.filter { e ->
            (grade == null || e.grade == grade) &&
                (bookCode == null || e.book.code == bookCode) &&
                (lesson == null || e.lesson == lesson) &&
                (kind == null || e.kind == kind) &&
                (!onlyFigures || e.figure != null) &&
                (!onlyUnlearned || !store.isMemorized(e.storeKey)) &&
                MemoBank.matches(e, query)
        }
        if (shuffleSeed == 0) base else base.shuffled(kotlin.random.Random(shuffleSeed))
    }
    val scopeKeys = remember(scoped, grade, bookCode, lesson) {
        scoped.filter { e -> (grade == null || e.grade == grade) && (bookCode == null || e.book.code == bookCode) && (lesson == null || e.lesson == lesson) }
            .map { it.storeKey }
    }
    val done = remember(scopeKeys, store.keys) { scopeKeys.count { it in store.keys } }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("memo_book_screen"),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        item(key = "hero") {
            com.example.ui.calm.art.IllustratedHero(
                title = MinimalNames.MEMO_BOOK_VIEW, // ui-clarity: قبلاً «دفترچهٔ حفظی کتاب‌ها»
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
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(8.dp))
                        com.example.ui.calm.art.HeroBar(done.toFloat() / scopeKeys.size)
                    }
                }
            )
        }
        item(key = "search") {
            ModernSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "جستجو: «حال»، «کشش»، «فاعلاتن»، «صفویه»…",
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp).testTag("memo_book_search")
            )
        }
        if (grades.size > 1) item(key = "grades") {
            ChipRow("memo_grade_row") {
                Chip("همهٔ پایه‌ها", grade == null, accent, "memo_grade_all") { grade = null; bookCode = null; lesson = null }
                grades.forEach { g ->
                    Chip(MemoBank.gradeLabel(g), grade == g, accent, "memo_grade_$g") {
                        grade = if (grade == g) null else g; bookCode = null; lesson = null
                    }
                }
            }
        }
        if (booksInGrade.size > 1) item(key = "books") {
            ChipRow("memo_book_row") {
                Chip("همهٔ کتاب‌ها", bookCode == null, accent, "memo_book_all") { bookCode = null; lesson = null }
                booksInGrade.forEach { b ->
                    Chip(b.shortTitle, bookCode == b.code, accent, "memo_book_${b.code}") {
                        bookCode = if (bookCode == b.code) null else b.code; lesson = null
                    }
                }
            }
        }
        if (lessons.size > 1) item(key = "lessons") {
            ChipRow("memo_lesson_row") {
                Chip("همهٔ درس‌ها", lesson == null, accent, "memo_lesson_all") { lesson = null }
                lessons.forEach { (no, title) ->
                    val label = if (no == 0) "کل کتاب" else "درس ${faDigits(no)}" + if (title.isNotBlank()) " · ${title.take(18)}" else ""
                    Chip(label, lesson == no, accent, "memo_lesson_$no") { lesson = if (lesson == no) null else no }
                }
            }
        }
        if (kinds.size > 1) item(key = "kinds") {
            MemoKindFilterRow(availableKinds = kinds, selectedKind = kind, onSelectKind = { kindName = it?.name }, accent = accent)
        }
        item(key = "modes") {
            ChipRow("memo_mode_row") {
                IconChip(if (cardMode) "کارت‌های خودآزمایی" else "فهرست", cardMode, accent, if (cardMode) Icons.Filled.Style else Icons.Filled.ViewAgenda, "memo_mode_toggle") { cardMode = !cardMode }
                if (!cardMode) IconChip("جواب پنهان", recall, accent, Icons.Filled.Style, "memo_book_recall") { recall = !recall }
                IconChip("فقط حفظ‌نشده‌ها", onlyUnlearned, accent, Icons.Filled.Check, "memo_book_unlearned") { onlyUnlearned = !onlyUnlearned }
                IconChip("فقط شکل‌دار", onlyFigures, accent, Icons.Filled.Image, "memo_book_figures") { onlyFigures = !onlyFigures }
                IconChip("درهم", shuffleSeed != 0, accent, Icons.Filled.Shuffle, "memo_book_shuffle") {
                    shuffleSeed = if (shuffleSeed == 0) (1..Int.MAX_VALUE).random() else 0
                }
            }
        }
        item(key = "count") {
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
                    val b = bookCode?.let { c -> books.firstOrNull { it.code == c } }
                    Text(
                        b?.let { "${it.title} • پایهٔ ${MemoBank.gradeLabel(it.grade)} • کد ${faDigits(it.code)}" }
                            ?: "${faDigits(books.size)} کتاب • ${faDigits(scoped.count { it.figure != null })} شکل و جدول",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (cardMode) {
            item(key = "cards") {
                MemoFlipDeck(filtered, store, accent)
            }
        } else {
            items(filtered, key = { it.id }) { e ->
                MemoEntryCard(
                    e, store, recall, accent,
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
                )
            }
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

@Composable
private fun Chip(label: String, selected: Boolean, accent: Color, tag: String, onClick: () -> Unit) {
    if (com.example.ui.theme.isMinimalUi()) ChipMinimal(label = label, selected = selected, accent = accent, tag = tag, onClick = onClick) else ChipClassic(label = label, selected = selected, accent = accent, tag = tag, onClick = onClick)
}

@Composable
private fun ChipClassic(label: String, selected: Boolean, accent: Color, tag: String, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, maxLines = 1, softWrap = false) },
        shape = RoundedCornerShape(14.dp),
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accent, selectedLabelColor = Color.White),
        modifier = Modifier.minimumInteractiveComponentSize().testTag(tag)
    )
}

@Composable
private fun ChipMinimal(label: String, selected: Boolean, accent: Color, tag: String, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, maxLines = 1, softWrap = false) },
        shape = RoundedCornerShape(8.dp),
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accent, selectedLabelColor = MaterialTheme.colorScheme.onPrimary),
        modifier = Modifier.minimumInteractiveComponentSize().testTag(tag)
    )
}

@Composable
private fun IconChip(label: String, selected: Boolean, accent: Color, icon: androidx.compose.ui.graphics.vector.ImageVector, tag: String, onClick: () -> Unit) {
    if (com.example.ui.theme.isMinimalUi()) IconChipMinimal(label = label, selected = selected, accent = accent, icon = icon, tag = tag, onClick = onClick) else IconChipClassic(label = label, selected = selected, accent = accent, icon = icon, tag = tag, onClick = onClick)
}

@Composable
private fun IconChipClassic(label: String, selected: Boolean, accent: Color, icon: androidx.compose.ui.graphics.vector.ImageVector, tag: String, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        leadingIcon = { Icon(icon, null, modifier = Modifier.size(18.dp)) },
        label = { Text(label, maxLines = 1, softWrap = false) },
        shape = RoundedCornerShape(14.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = accent,
            selectedLabelColor = Color.White,
            selectedLeadingIconColor = Color.White
        ),
        modifier = Modifier.minimumInteractiveComponentSize().testTag(tag)
    )
}

@Composable
private fun IconChipMinimal(label: String, selected: Boolean, accent: Color, icon: androidx.compose.ui.graphics.vector.ImageVector, tag: String, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        leadingIcon = { Icon(icon, null, modifier = Modifier.size(18.dp)) },
        label = { Text(label, maxLines = 1, softWrap = false) },
        shape = RoundedCornerShape(8.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = accent,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
        ),
        modifier = Modifier.minimumInteractiveComponentSize().testTag(tag)
    )
}

@Composable
private fun MetaLine(e: MemoEntry, accent: Color) {
    if (com.example.ui.theme.isMinimalUi()) MetaLineMinimal(e = e, accent = accent) else MetaLineClassic(e = e, accent = accent)
}

@Composable
private fun MetaLineClassic(e: MemoEntry, accent: Color) {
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
private fun MetaLineMinimal(e: MemoEntry, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = RoundedCornerShape(6.dp), color = Color.Transparent, border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
            Text(
                e.kind.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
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
    if (com.example.ui.theme.isMinimalUi()) AnswerBlockMinimal(e = e, accent = accent) else AnswerBlockClassic(e = e, accent = accent)
}

@Composable
private fun AnswerBlockClassic(e: MemoEntry, accent: Color) {
    val cs = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(arabicAware(e.body), style = MaterialTheme.typography.bodyMedium, color = cs.onSurface, lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.15f)
        if (e.example.isNotBlank()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.08f))
                    .padding(10.dp)
            ) {
                Text(arabicAware("مثال: " + e.example), style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
            }
        }
        if (e.mnemonic.isNotBlank()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text("رمز یادسپاری: ", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = accent)
                Text(arabicAware(e.mnemonic), style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
            }
        }
        e.figure?.let { MemoFigureView(it) }
        if (e.ref.isNotBlank()) {
            Text("منبع: " + e.ref, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant.copy(alpha = 0.85f))
        }
    }
}

@Composable
private fun AnswerBlockMinimal(e: MemoEntry, accent: Color) {
    val cs = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(arabicAware(e.body), style = MaterialTheme.typography.bodyMedium, color = cs.onSurface, lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.15f)
        if (e.example.isNotBlank()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(cs.surfaceContainerLow)
                    .padding(10.dp)
            ) {
                Text(arabicAware("مثال: " + e.example), style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
            }
        }
        if (e.mnemonic.isNotBlank()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, cs.outlineVariant, RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text("رمز یادسپاری: ", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = accent)
                Text(arabicAware(e.mnemonic), style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
            }
        }
        e.figure?.let { MemoFigureView(it) }
        if (e.ref.isNotBlank()) {
            Text("منبع: " + e.ref, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant.copy(alpha = 0.85f))
        }
    }
}

@Composable
fun MemoEntryCard(e: MemoEntry, store: MemorizedStore, recall: Boolean, accent: Color, modifier: Modifier = Modifier) {
    if (com.example.ui.theme.isMinimalUi()) MemoEntryCardMinimal(e = e, store = store, recall = recall, accent = accent, modifier = modifier) else MemoEntryCardClassic(e = e, store = store, recall = recall, accent = accent, modifier = modifier)
}

@Composable
private fun MemoEntryCardClassic(e: MemoEntry, store: MemorizedStore, recall: Boolean, accent: Color, modifier: Modifier = Modifier) {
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
            Text("لمس کن تا جواب را ببینی", style = MaterialTheme.typography.labelMedium, color = accent)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.weight(1f))
            MemorizedChip(memorized) { store.toggle(e.storeKey) }
        }
    }
}

@Composable
private fun MemoEntryCardMinimal(e: MemoEntry, store: MemorizedStore, recall: Boolean, accent: Color, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val memorized = store.isMemorized(e.storeKey)
    var revealed by remember(e.id, recall) { mutableStateOf(!recall) }
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(cs.surface)
            .border(1.dp, if (memorized) accent else cs.outlineVariant, shape)
            .clickable(enabled = recall) { revealed = !revealed }
            .padding(16.dp)
            .testTag("memo_entry_${e.id}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MetaLine(e, accent)
        Text(arabicAware(e.title), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = cs.onSurface)
        AnimatedVisibility(revealed) { AnswerBlock(e, accent) }
        if (!revealed) {
            Text("لمس کن تا جواب را ببینی", style = MaterialTheme.typography.labelMedium, color = accent)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.weight(1f))
            MemorizedChip(memorized) { store.toggle(e.storeKey) }
        }
    }
}

@Composable
private fun MemoFlipDeck(entries: List<MemoEntry>, store: MemorizedStore, accent: Color) {
    if (com.example.ui.theme.isMinimalUi()) MemoFlipDeckMinimal(entries = entries, store = store, accent = accent) else MemoFlipDeckClassic(entries = entries, store = store, accent = accent)
}

@Composable
private fun MemoFlipDeckClassic(entries: List<MemoEntry>, store: MemorizedStore, accent: Color) {
    val cs = MaterialTheme.colorScheme
    if (entries.isEmpty()) {
        Text("کارتی برای این فیلتر نیست.", modifier = Modifier.padding(ScreenPadding), color = cs.onSurfaceVariant)
        return
    }
    var index by rememberSaveable(entries.size) { mutableIntStateOf(0) }
    val i = index.coerceIn(0, entries.lastIndex)
    val e = entries[i]
    var flipped by remember(e.id) { mutableStateOf(false) }
    val reduce = com.example.ui.calm.art.reduceMotion()
    val rot by animateFloatAsState(if (flipped) 180f else 0f, animationSpec = tween(if (reduce) 0 else 420), label = "memoFlip")
    val memorized = store.isMemorized(e.storeKey)
    Column(Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "کارت ${faDigits(i + 1)} از ${faDigits(entries.size)}",
            style = MaterialTheme.typography.labelLarge,
            color = cs.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        val shape = RoundedCornerShape(24.dp)
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 260.dp)
                .graphicsLayer { rotationY = rot; cameraDistance = 14f * density }
                .clip(shape)
                .background(if (rot <= 90f) accent.copy(alpha = 0.10f) else cs.surfaceContainerHigh)
                .border(1.5.dp, accent.copy(alpha = 0.5f), shape)
                .clickable { flipped = !flipped }
                .padding(18.dp)
                .testTag("memo_flip_card"),
            contentAlignment = Alignment.Center
        ) {
            if (rot <= 90f) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    MetaLine(e, accent)
                    Text(arabicAware(e.title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text("لمس کن ← پشت کارت", style = MaterialTheme.typography.labelMedium, color = accent)
                }
            } else {
                Column(Modifier.graphicsLayer { rotationY = 180f }, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(arabicAware(e.title), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accent)
                    AnswerBlock(e, accent)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(
                onClick = { index = (i - 1).coerceAtLeast(0) },
                enabled = i > 0,
                modifier = Modifier.testTag("memo_flip_prev")
            ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "قبلی") }
            OutlinedButton(
                onClick = { if (i < entries.lastIndex) index = i + 1 else index = 0 },
                modifier = Modifier.weight(1f).testTag("memo_flip_again")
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
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                modifier = Modifier.weight(1f).testTag("memo_flip_known")
            ) {
                Icon(Icons.Filled.Check, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (memorized) "حفظم ✓" else "بلد بودم")
            }
            OutlinedButton(
                onClick = { index = (i + 1).coerceAtMost(entries.lastIndex) },
                enabled = i < entries.lastIndex,
                modifier = Modifier.testTag("memo_flip_next")
            ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "بعدی") }
        }
    }
}

@Composable
private fun MemoFlipDeckMinimal(entries: List<MemoEntry>, store: MemorizedStore, accent: Color) {
    val cs = MaterialTheme.colorScheme
    if (entries.isEmpty()) {
        Text("کارتی برای این فیلتر نیست.", modifier = Modifier.padding(ScreenPadding), color = cs.onSurfaceVariant)
        return
    }
    var index by rememberSaveable(entries.size) { mutableIntStateOf(0) }
    val i = index.coerceIn(0, entries.lastIndex)
    val e = entries[i]
    var flipped by remember(e.id) { mutableStateOf(false) }
    val reduce = com.example.ui.calm.art.reduceMotion()
    val rot by animateFloatAsState(if (flipped) 180f else 0f, animationSpec = tween(if (reduce) 0 else 420), label = "memoFlip")
    val memorized = store.isMemorized(e.storeKey)
    Column(Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "کارت ${faDigits(i + 1)} از ${faDigits(entries.size)}",
            style = MaterialTheme.typography.labelLarge,
            color = cs.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        val shape = RoundedCornerShape(16.dp)
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 260.dp)
                .graphicsLayer { rotationY = rot; cameraDistance = 14f * density }
                .clip(shape)
                .background(cs.surface)
                .border(1.dp, cs.outlineVariant, shape)
                .clickable { flipped = !flipped }
                .padding(18.dp)
                .testTag("memo_flip_card"),
            contentAlignment = Alignment.Center
        ) {
            if (rot <= 90f) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    MetaLine(e, accent)
                    Text(arabicAware(e.title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text("لمس کن ← پشت کارت", style = MaterialTheme.typography.labelMedium, color = accent)
                }
            } else {
                Column(Modifier.graphicsLayer { rotationY = 180f }, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(arabicAware(e.title), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accent)
                    AnswerBlock(e, accent)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(
                onClick = { index = (i - 1).coerceAtLeast(0) },
                enabled = i > 0,
                modifier = Modifier.testTag("memo_flip_prev")
            ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "قبلی") }
            OutlinedButton(
                onClick = { if (i < entries.lastIndex) index = i + 1 else index = 0 },
                modifier = Modifier.weight(1f).testTag("memo_flip_again")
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
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                modifier = Modifier.weight(1f).testTag("memo_flip_known")
            ) {
                Icon(Icons.Filled.Check, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (memorized) MinimalNames.MEMORIZED else "بلد بودم")
            }
            OutlinedButton(
                onClick = { index = (i + 1).coerceAtMost(entries.lastIndex) },
                enabled = i < entries.lastIndex,
                modifier = Modifier.testTag("memo_flip_next")
            ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "بعدی") }
        }
    }
}

/** کارت ورود به دفترچه (در مرکز حفظ‌کردنی‌ها و صفحهٔ هر درس). */
@Composable
fun MemoBookEntryCard(subjectId: String?, nav: CalmNavigator, modifier: Modifier = Modifier) {
    val count = remember(subjectId) { if (subjectId == null) MemoBank.all.size else MemoBank.forSubject(subjectId).size }
    if (count == 0) return
    val figs = remember(subjectId) { (if (subjectId == null) MemoBank.all else MemoBank.forSubject(subjectId)).count { it.figure != null } }
    val books = remember(subjectId) { (if (subjectId == null) MemoBank.all else MemoBank.forSubject(subjectId)).map { it.book.code }.distinct().size }
    GroupCard(modifier) {
        GroupRow(
            title = if (com.example.ui.theme.isMinimalUi()) "${MinimalNames.MEMO_BOOK_VIEW} (جدول و شکل)" else "دفترچهٔ حفظی کتاب‌ها (جدول و شکل)",
            subtitle = "${faDigits(count)} مورد • ${faDigits(books)} کتاب • ${faDigits(figs)} شکل و جدول • کارت خودآزمایی",
            leading = { IconBubble(Icons.Filled.Style, size = 36.dp) },
            onClick = { nav.push(Route.MemoBook(subjectId)) },
            modifier = Modifier.testTag("memo_book_entry")
        )
    }
}
