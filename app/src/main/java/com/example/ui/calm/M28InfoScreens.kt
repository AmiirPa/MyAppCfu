package com.example.ui.calm

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.KonkoorUiState
import com.example.ui.components.OfficialTextbookPdf
import com.example.ui.components.TextbookPdfCatalog
import com.example.ui.m28.AppChip
import com.example.ui.m28.Collapsible
import com.example.ui.m28.Compact
import com.example.ui.m28.FancyCard
import com.example.ui.m28.IconBadge
import com.example.ui.m28.Pill
import com.example.ui.m28.ScreenList
import com.example.ui.m28.SmoothBar
import com.example.ui.m28.StaggerIndex
import com.example.ui.m28.SubjectEmblem
import com.example.ui.m28.WrapRow
import com.example.ui.m28.cardGrid
import com.example.ui.m28.cheapContentSize
import com.example.ui.m28.dpadExitField
import com.example.ui.m28.fa
import com.example.ui.m28.fs.FactSheet
import com.example.ui.m28.gridColumns
import com.example.ui.m28.pressable
import com.example.ui.m28.staggerIn
import com.example.ui.m28.subjectColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/*
 * v75 literal ports of Moalem28 ui/screens/InfoScreens.BooksScreen («منابع و کتاب‌ها») and
 * StudyScreens.DomainsScreen + SubjectRow («حیطه‌ها و دروس»). Same ScreenList / header OutlinedTextField / AppChip
 * WrapRow / tertiary disclaimer FancyCard / cardGrid of FancyCards / BookFacts FactSheet / Collapsible / PDF buttons;
 * same domain cards (IconBadge, title + share line, «جزئیات/بستن» summary, SmoothBar, «x از n سرفصل», SubjectRows).
 * Only the data is MyAppCfu's:
 *   Moalem28 books (دفترچه)            → the official textbooks (TextbookPdfCatalog): پایه، کد، چاپ، فصل‌ها
 *   «نحوه خواندن این کتاب»             → «فهرست فصل‌های کتاب» (the book's official chapters)
 *   «پیوست PDF خودم» / «باز کردن»     → «باز کردن PDF رسمی» (chap.sch.ir) + «کتابخانه» (in-app reader)
 *   filter «مسیر من» + domains        → «دروس کنکور» + subject groups (تخصصی، عمومی، نهایی، …)
 *   domains / subjects / topics       → subject groups / subjects / lessons (done = completed lessons)
 *   «دروس مشترک همه رشته‌ها»          → the four subjects common to every Konkur group (فارسی، عربی، دین و زندگی، انگلیسی)
 * Data is grouped off the main thread; every list is keyed; open/close is fade-only.
 */

private val orange: Color @Composable get() = MaterialTheme.colorScheme.tertiary

/** Subjects examined in every Konkur group (Moalem28 «دروس مشترک همه رشته‌ها»). */
internal val M28_COMMON_SUBJECTS = listOf("farsi", "arabic", "dini", "english")

private const val BOOKS_DISCLAIMER =
    "> کتاب‌ها همان کتاب‌های درسی رسمی آموزش‌وپرورش‌اند (سایت چاپ و توزیع کتاب‌های درسی، chap.sch.ir).\n" +
        "- منبع کنکور سراسری: کتاب‌های پایه دهم، یازدهم و دوازدهم\n" +
        "- منبع امتحان نهایی: فقط کتاب‌های پایه یازدهم و دوازدهم\n" +
        "- قبل از خرید نسخه چاپی، سال چاپ را با سایت چاپ و نشر چک کن"

@Composable
internal fun M28BooksScreen(nav: CalmNavigator, focusSubject: String? = null) {
    val cols = gridColumns()
    val ctx = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(focusSubject ?: "all") }
    val books = TextbookPdfCatalog.allBooks
    val groups = remember(books) { books.map { subjectGroupOf(it.subjectId) }.distinct().sortedBy { it.ordinal } }
    val nq = query.replace('ي', 'ی').replace('ك', 'ک').replace("\u200c", " ").lowercase()
    val list = remember(nq, filter, books) {
        books.filter { b ->
            (nq.isBlank() || listOf(b.title, b.gradeBadge, b.ministryCode, b.editionYear).any {
                it.replace('ي', 'ی').replace('ك', 'ک').replace("\u200c", " ").lowercase().contains(nq)
            }) && when (filter) {
                "all" -> true
                "konkoor" -> b.gradeLevel in 2..4 && subjectGroupOf(b.subjectId).let { it == SubjectGroup.SPECIALIZED || it == SubjectGroup.GENERAL }
                else -> filter == subjectGroupOf(b.subjectId).name || filter == b.subjectId
            }
        }
    }
    Box(Modifier.testTag("study_resources_screen")) {
        ScreenList(
            title = "منابع و کتاب‌ها", subtitle = "${books.size.fa()} کتاب درسی رسمی ${"۱۴۰۳".fa()} — آموزش‌وپرورش", onBack = { nav.pop() },
            header = {
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, singleLine = true,
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.primary) },
                    placeholder = { Text("جست‌وجوی کتاب، پایه یا کد کتاب", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    modifier = Modifier.fillMaxWidth().dpadExitField(),
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onBackground, unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                        focusedBorderColor = MaterialTheme.colorScheme.onBackground, unfocusedBorderColor = MaterialTheme.colorScheme.outline, cursorColor = MaterialTheme.colorScheme.onBackground,
                    ),
                )
            },
        ) {
            item(key = "filters") {
                val filters = listOf("all" to "همه", "konkoor" to "منابع کنکور") + groups.map { it.name to it.shortLabel }
                WrapRow(Modifier.padding(horizontal = 16.dp), spacing = 6.dp) {
                    filters.forEach { (id, label) -> AppChip(selected = filter == id, onClick = { filter = id }, label = { Text(label.fa()) }) }
                }
            }
            item(key = "disclaimer") {
                FancyCard(accent = orange) {
                    FactSheet(BOOKS_DISCLAIMER, orange, style = MaterialTheme.typography.bodySmall)
                }
            }
            if (list.isEmpty()) item(key = "empty") {
                Text(
                    "کتابی با این جست‌وجو پیدا نشد.", Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            cardGrid(list, cols, key = { it.bookId }) { b ->
                FancyCard {
                    Text(b.title.fa(), fontWeight = FontWeight.Black)
                    Spacer(Modifier.height(4.dp))
                    Spacer(Modifier.height(4.dp))
                    M28BookFacts(b, MaterialTheme.colorScheme.primary)
                    if (b.officialChapters.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Collapsible("فهرست فصل‌های کتاب") {
                            FactSheet(b.officialChapters.joinToString("\n") { "- $it" }, MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (b.gradeLevel == 2) Pill("فقط کنکور (نهایی ندارد)", orange, Modifier.padding(top = 6.dp))
                    Spacer(Modifier.height(8.dp))
                    WrapRow {
                        Button(onClick = {
                            runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(b.officialChapPdfUrl))) }
                                .onFailure { Toast.makeText(ctx, "برنامه‌ای برای باز کردن PDF پیدا نشد", Toast.LENGTH_SHORT).show() }
                        }) { Icon(Icons.Rounded.PictureAsPdf, null); Spacer(Modifier.width(6.dp)); Text("باز کردن PDF") }
                        OutlinedButton(onClick = { nav.push(Route.Tool(ToolId.LIBRARY, b.title.substringBefore(" —"))) }) {
                            Icon(Icons.AutoMirrored.Rounded.MenuBook, null); Spacer(Modifier.width(6.dp)); Text("کتابخانه")
                        }
                    }
                }
            }
        }
    }
}

/** Moalem28 BookFacts: the book's facts as one tidy FactSheet. */
@Composable
private fun M28BookFacts(b: OfficialTextbookPdf, color: Color) {
    val facts = buildList {
        add("پایه: ${b.gradeBadge}")
        add("درس: ${subjectGroupOf(b.subjectId).shortLabel}")
        if (b.ministryCode.isNotBlank()) add("کد کتاب: ${b.ministryCode}")
        if (b.editionYear.isNotBlank()) add("چاپ: ${b.editionYear}")
        if (b.officialChapters.isNotEmpty()) add("تعداد درس‌ها: ${b.officialChapters.size}")
    }
    FactSheet(facts.joinToString("\n"), color, style = MaterialTheme.typography.bodySmall)
}

/** One subject of [M28DomainsScreen]: Moalem28 Subject (topics = lessons). */
@androidx.compose.runtime.Immutable
internal class M28DomSubject(val id: String, val title: String, val lessonIds: List<String>, val questions: Int)

@androidx.compose.runtime.Immutable
internal class M28Domain(val group: SubjectGroup, val subjects: List<M28DomSubject>)

private fun domainLine(g: SubjectGroup): String = when (g) {
    SubjectGroup.SPECIALIZED -> "دروس اختصاصی کنکور انسانی — بیشترین ضریب"
    SubjectGroup.GENERAL -> "دروس عمومی مشترک همه گروه‌ها"
    SubjectGroup.FINAL_EXAM -> "فقط امتحان نهایی پایه دوازدهم"
    SubjectGroup.FARHANGIAN -> "مصاحبه و منابع دانشگاه فرهنگیان"
    SubjectGroup.FOUNDATION -> "پیش‌نیازهای دبستان تا نهم"
}

private fun domainDescription(g: SubjectGroup): String = when (g) {
    SubjectGroup.SPECIALIZED -> "## دروس اختصاصی\n- ریاضی، اقتصاد، علوم و فنون ادبی، عربی، تاریخ، جغرافیا، جامعه‌شناسی، فلسفه و منطق، روان‌شناسی\n> ضریب این دروس در کنکور انسانی از دروس عمومی بیشتر است."
    SubjectGroup.GENERAL -> "## دروس عمومی\n- فارسی، دین و زندگی، زبان انگلیسی (و عربی عمومی)\n> در کنکور همه گروه‌های آزمایشی می‌آیند."
    SubjectGroup.FINAL_EXAM -> "## دروس نهایی\n- هویت اجتماعی و درس‌های فقط-نهایی پایه دوازدهم\n> در سوابق تحصیلی اثر دارند، در کنکور سؤال ندارند."
    SubjectGroup.FARHANGIAN -> "## فرهنگیان\n- منابع مصاحبه و آمادگی دانشگاه فرهنگیان"
    SubjectGroup.FOUNDATION -> "## دروس پایه\n- درس‌های دبستان تا نهم که پیش‌نیاز دروس دبیرستان‌اند"
}

private fun domainIcon(g: SubjectGroup): String = when (g) {
    SubjectGroup.SPECIALIZED -> "special"
    SubjectGroup.GENERAL -> "shared"
    SubjectGroup.FINAL_EXAM -> "general"
    SubjectGroup.FARHANGIAN -> "psych"
    SubjectGroup.FOUNDATION -> "heart"
}

internal object M28DomainsCache {
    @Volatile private var entry: Pair<Any, List<M28Domain>>? = null
    fun peek(key: Any): List<M28Domain>? = entry?.let { (k, v) -> if (k == key) v else null }
    fun put(key: Any, v: List<M28Domain>) { entry = key to v }
}

@Composable
internal fun M28DomainsScreen(uiState: KonkoorUiState, nav: CalmNavigator) {
    val cols = gridColumns()
    var filter by rememberSaveable { mutableIntStateOf(0) } // 0 all, 1 common to all groups, 2 final-exam subjects
    val domKey = Triple(uiState.allLessons.size, uiState.subjects.size, uiState.allQuizQuestions.size)
    // v76: last grouping cached (re-entry draws at once, no empty page while it is rebuilt)
    val domains by produceState(M28DomainsCache.peek(domKey) ?: emptyList(), uiState.allLessons, uiState.subjects, uiState.allQuizQuestions) {
        if (M28DomainsCache.peek(domKey) != null) return@produceState
        value = withContext(Dispatchers.Default) {
            val bySubject = uiState.allLessons
                .filterNot { com.example.data.catalog.OptionalLibrary1406.isOptional(it.id) }
                .groupBy { it.normalizedSubjectId() }
            val qs = uiState.allQuizQuestions.groupingBy { com.example.data.curriculum.SubjectCatalog.getSubjectById(it.subjectId).id }.eachCount()
            uiState.subjects.filter { it.id != "all" && bySubject[it.id].orEmpty().isNotEmpty() }
                .map { M28DomSubject(it.id, it.title, bySubject[it.id].orEmpty().map { l -> l.id }, qs[it.id] ?: 0) }
                .groupBy { subjectGroupOf(it.id) }
                .toSortedMap(compareBy { it.ordinal })
                .map { (g, l) -> M28Domain(g, l) }
        }.also { M28DomainsCache.put(domKey, it) }
    }
    val done = remember(uiState.lessonProgressMap) { uiState.lessonProgressMap.values.filter { it.isCompleted }.map { it.lessonId }.toHashSet() }
    val all = remember(domains) { domains.flatMap { it.subjects } }
    val commonAll = remember(all) { M28_COMMON_SUBJECTS.mapNotNull { id -> all.firstOrNull { it.id == id } } }
    val several = remember(all) { all.filter { isFinalExamSubject(it.id) } }
    Box(Modifier.testTag("m28_domains_screen")) {
        ScreenList(
            title = "حیطه‌ها و دروس", subtitle = "همه گروه‌ها، دروس و درس‌نامه‌ها — هدف: کنکور انسانی", onBack = { nav.pop() },
            header = {
                Spacer(Modifier.height(10.dp))
                WrapRow {
                    AppChip(selected = filter == 0, onClick = { filter = 0 }, label = { Text("همه حیطه‌ها") })
                    if (commonAll.isNotEmpty()) AppChip(selected = filter == 1, onClick = { filter = 1 }, color = MaterialTheme.colorScheme.primary, label = { Text("دروس مشترک همه رشته‌ها (${commonAll.size.fa()})") })
                    if (several.isNotEmpty()) AppChip(selected = filter == 2, onClick = { filter = 2 }, color = MaterialTheme.colorScheme.secondary, label = { Text("دروس امتحان نهایی (${several.size.fa()})") })
                }
            },
        ) {
            if (filter != 0) {
                val list = if (filter == 1) commonAll else several
                item(key = "f_note_$filter") {
                    Text(
                        if (filter == 1) "این دروس در کنکور همه گروه‌ها (ریاضی، تجربی، انسانی، هنر و زبان) می‌آیند."
                        else "این دروس امتحان نهایی دارند و در سوابق تحصیلی اثر می‌گذارند.",
                        Modifier.padding(horizontal = 20.dp, vertical = 4.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                items(list, key = { "f_${filter}_${it.id}" }) { s ->
                    FancyCard(accent = subjectColor(s.id)) { M28SubjectRow(s, done, nav, domain = subjectGroupOf(s.id).title) }
                }
                return@ScreenList
            }
            cardGrid(domains, if (cols >= 3) 2 else 1, key = { it.group.name }) { d ->
                val total = d.subjects.sumOf { it.lessonIds.size }
                val dn = d.subjects.sumOf { s -> s.lessonIds.count { it in done } }
                val mine = d.group == SubjectGroup.SPECIALIZED || d.group == SubjectGroup.GENERAL
                val dcol = if (mine) d.subjects.firstOrNull()?.let { subjectColor(it.id) } ?: MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                FancyCard(accent = dcol) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(com.example.ui.m28.iconFor(domainIcon(d.group)), dcol)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(d.group.title.fa(), fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
                            Text(domainLine(d.group).fa(), style = MaterialTheme.typography.labelMedium, color = dcol)
                        }
                        if (!mine) Pill("غیر کنکوری", MaterialTheme.colorScheme.outline)
                    }
                    var open by rememberSaveable("desc_${d.group.name}") { mutableStateOf(false) }
                    val desc = domainDescription(d.group)
                    val line = remember(desc) { com.example.ui.m28.fs.summaryLine(desc) }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { open = !open }.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            line.fa(), Modifier.weight(1f), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (open) "بستن" else "جزئیات", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = dcol)
                    }
                    AnimatedVisibility(open, enter = com.example.ui.m28.Motion.expandEnter(), exit = com.example.ui.m28.Motion.collapseExit()) {
                        Box(Modifier.padding(top = 6.dp)) { FactSheet(desc, dcol, style = MaterialTheme.typography.bodySmall) }
                    }
                    Spacer(Modifier.height(10.dp))
                    SmoothBar(if (total == 0) 0f else dn.toFloat() / total, color = dcol)
                    Text("${dn.fa()} از ${total.fa()} درس‌نامه", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 4.dp))
                    Spacer(Modifier.height(6.dp))
                    d.subjects.forEachIndexed { i, s ->
                        StaggerIndex(i + 1) { Box(Modifier.staggerIn(80)) { M28SubjectRow(s, done, nav) } }
                    }
                }
            }
        }
    }
}

/** Moalem28 SubjectRow: emblem in a progress ring, title, progress bar, question-count pill (or ✓ when complete). */
@Composable
private fun M28SubjectRow(s: M28DomSubject, done: Set<String>, nav: CalmNavigator, domain: String? = null) {
    val sd = s.lessonIds.count { it in done }
    val sc = subjectColor(s.id)
    val full = sd == s.lessonIds.size && sd > 0
    Column(
        Modifier.padding(vertical = 3.dp).fillMaxWidth().cheapContentSize().clip(RoundedCornerShape(14.dp))
            .background(sc.copy(alpha = if (MaterialTheme.colorScheme.background.luminanceDark()) 0.14f else 0.07f))
            .pressable(onClick = { nav.push(Route.Subject(s.id)) })
            .padding(vertical = 8.dp, horizontal = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SubjectEmblem(s.id, if (Compact.on) 32.dp else 40.dp, progress = if (s.lessonIds.isEmpty()) null else sd.toFloat() / s.lessonIds.size)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(s.title.fa(), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                if (domain != null) Text(domain.fa(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (s.lessonIds.isNotEmpty()) SmoothBar(sd.toFloat() / s.lessonIds.size, color = sc, height = 4.dp, modifier = Modifier.padding(top = 4.dp))
            }
            Spacer(Modifier.width(6.dp))
            if (full) Icon(Icons.Rounded.CheckCircle, "کامل", tint = sc)
            else if (s.questions > 0) Pill("${s.questions.fa()} سؤال", sc)
        }
    }
}

private fun Color.luminanceDark(): Boolean = (0.299f * red + 0.587f * green + 0.114f * blue) < 0.5f
