package com.example.ui.calm

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.AdvancedMnemonicEngine
import com.example.data.curriculum.BismillahAndMnemonicsCurriculum
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import com.example.data.memorization.MemoGroup
import com.example.data.memorization.MemoItem
import com.example.data.memorization.MemoKind
import com.example.data.memorization.MemorizationCatalog
import com.example.ui.KonkoorUiState
import com.example.ui.components.BidiFormatter

/*
 * بخش تازهٔ «قسمت‌های حفظی» (نسخهٔ ۶)
 * ----------------------------------
 * - فهرست همهٔ دروس ← هر درس: پیش‌نیازهای حفظی پایه + رمزهای طلایی + حفظی‌های هر درس (فصل‌به‌فصل)
 * - صفحهٔ هر درس: فرمول‌های طلایی، واژه‌ها و تعریف‌ها، نکته‌های کلیدی و رمزهای حفظ همان درس
 * دسترسی: دروس ← قسمت‌های حفظی، صفحهٔ هر درس، صفحهٔ «امروز» (پیش از درس بعدی) و سربرگ درس.
 */

private const val MAX_KEY_POINTS = 8

private val memoCountCache = java.util.concurrent.ConcurrentHashMap<String, Int>()

/** تعداد موارد حفظیِ یکتای یک درس (همان چیزی که صفحهٔ درس نشان می‌دهد، بدون رمز سرعتی). */
fun ZeroLesson.memoItemCount(): Int = memoCountCache.getOrPut(id) {
    buildLessonMemoGroups(this, enrich = false).sumOf { it.items.size }
}

private fun splitHeadline(text: String): MemoItem {
    val t = text.trim()
    val separators = listOf(":", "：", " = ", " ← ", " — ")
    for (sep in separators) {
        val i = t.indexOf(sep)
        if (i in 2..46 && i < t.length - sep.length - 1) {
            return MemoItem(t.substring(0, i).trim(), t.substring(i + sep.length).trim())
        }
    }
    return MemoItem(t, "")
}

/** گروه‌های حفظیِ یک درس، ساخته‌شده از دادهٔ خودِ درس (هیچ محتوایی تغییر نمی‌کند). */
fun buildLessonMemoGroups(raw: ZeroLesson, enrich: Boolean = true): List<MemoGroup> {
    val lesson = if (enrich) runCatching { FlashcardAndQuizBank.getEnrichedLesson(raw) }.getOrDefault(raw) else raw
    val groups = ArrayList<MemoGroup>(5)
    val formulas = lesson.goldenFormulas.filter { it.isNotBlank() }
    if (formulas.isNotEmpty()) {
        groups += MemoGroup("فرمول‌ها و قاعده‌های طلایی", MemoKind.FORMULA, formulas.map(::splitHeadline))
    }
    if (lesson.glossary.isNotEmpty()) {
        groups += MemoGroup("واژه‌ها و تعریف‌ها", MemoKind.WORDS, lesson.glossary.map { MemoItem(it.term, it.meaning) })
    }
    val keys = lesson.keyPoints.filter { it.isNotBlank() }.take(MAX_KEY_POINTS)
    if (keys.isNotEmpty()) {
        groups += MemoGroup("نکته‌های کلیدی برای حفظ", MemoKind.RULE, keys.map(::splitHeadline))
    }
    val tricks = lesson.steps.filter { it.memoryTrick.isNotBlank() }
    if (tricks.isNotEmpty()) {
        groups += MemoGroup("رمزهای حفظ", MemoKind.LIST, tricks.map { MemoItem(it.title, it.memoryTrick) })
    }
    if (enrich) {
        runCatching { AdvancedMnemonicEngine.getMethodForLesson(lesson) }.getOrNull()?.let { m ->
            if (m.mnemonicCode.isNotBlank()) {
                groups += MemoGroup("رمز سرعتی تست", MemoKind.RULE, listOf(MemoItem(m.methodTitle, m.mnemonicCode)))
            }
        }
    }
    // یک مورد فقط یک بار نشان داده می‌شود (برخی درس‌ها فرمول طلایی و نکتهٔ کلیدی یکسان دارند).
    val seen = HashSet<String>()
    return groups.mapNotNull { g ->
        val unique = g.items.filter { seen.add(normalizeMemoKey(it)) }
        if (unique.isEmpty()) null else g.copy(items = unique)
    }
}

private fun normalizeMemoKey(item: MemoItem): String =
    (item.title + "|" + item.detail).replace(Regex("[\\s:：،.؛]+"), "")

/** رمزهای طلایی موجود برای یک درس (عروض زیر علوم و فنون، منطق زیر فلسفه). */
private fun goldenCodesFor(subjectId: String) = BismillahAndMnemonicsCurriculum.allMnemonicCodes
    .filter { SubjectCatalog.getSubjectById(it.subjectId).id == subjectId }

/* ───────────── فهرست همهٔ دروس ───────────── */

@Composable
fun MemorizeHubScreen(uiState: KonkoorUiState, nav: CalmNavigator) {
    val prefs = LocalCalmPrefs.current
    val summaries = remember(uiState.subjects, uiState.allLessons) {
        buildSubjectSummaries(uiState.subjects, uiState.allLessons, emptyMap())
    }
    val lessonById = remember(uiState.allLessons) {
        if (uiState.allLessons === FlashcardAndQuizBank.allLessons) FlashcardAndQuizBank.lessonsById
        else uiState.allLessons.associateBy { it.id }
    }
    val next = remember(prefs.startStage, uiState.allLessons, uiState.lessonProgressMap) {
        buildPathState(prefs.startStage, uiState.allLessons, lessonById, uiState.lessonProgressMap).nextLesson
    }
    val rows = remember(summaries) {
        summaries.map { s ->
            val essentials = MemorizationCatalog.subjectEssentialCount(s.meta.id) + goldenCodesFor(s.meta.id).size
            val lessonsWithMemo = s.lessons.count { it.memoItemCount() > 0 }
            Triple(s, essentials, lessonsWithMemo)
        }.filter { it.second > 0 || it.third > 0 }
    }
    val byGroup = remember(rows) { rows.groupBy { it.first.group } }

    LazyColumn(modifier = Modifier.fillMaxSize().testTag("memorize_hub_screen"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { BackHeader("قسمت‌های حفظی", subtitle = "اول این‌ها را حفظ کن، بعد درس را بخوان", onBack = { nav.pop() }) }
        item { MemorizeHowTo(Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)) }
        if (next != null) {
            item {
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
        SubjectGroup.entries.forEach { group ->
            val list = byGroup[group].orEmpty()
            if (list.isNotEmpty()) {
                item(key = "memo_g_${group.name}") {
                    SectionHeader(group.title)
                    GroupCard {
                        list.forEachIndexed { i, (s, essentials, lessonsWithMemo) ->
                            GroupRow(
                                title = s.meta.shortTitle,
                                subtitle = buildString {
                                    if (essentials > 0) append("${faDigits(essentials)} مورد پایه")
                                    if (essentials > 0 && lessonsWithMemo > 0) append(" • ")
                                    if (lessonsWithMemo > 0) append("${faDigits(lessonsWithMemo)} درس با بخش حفظی")
                                },
                                leading = { SubjectSvgBadge(subjectId = s.meta.id, size = 36.dp, iconSize = 19.dp) },
                                onClick = { nav.push(Route.Memorize(s.meta.id)) },
                                modifier = Modifier.testTag("memo_subject_${s.meta.id}")
                            )
                            if (i < list.lastIndex) GroupDivider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemorizeHowTo(modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    CalmCard(modifier = modifier, tonal = true, contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = c.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("روش استفاده", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.onSurface)
        }
        Spacer(Modifier.height(10.dp))
        listOf(
            "فهرست پایهٔ درس را یک بار با دقت بخوان و بلند تکرار کن.",
            "پیش از هر درس، حفظی‌های همان درس را مرور کن.",
            "فردا با فلش‌کارت و مرور هوشمند تثبیتش کن."
        ).forEachIndexed { i, line ->
            Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.Top) {
                Text("${faDigits(i + 1)}.", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = c.primary)
                Spacer(Modifier.width(8.dp))
                Text(line, style = MaterialTheme.typography.bodyMedium, color = c.onSurface)
            }
        }
    }
}

/* ───────────── یک درس ───────────── */

@Composable
fun SubjectMemorizeScreen(subjectId: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val essentials = remember(subjectId) { MemorizationCatalog.subjectEssentials(subjectId) }
    val codes = remember(subjectId) { goldenCodesFor(subjectId) }
    val flashCount = remember(subjectId) { FlashcardAndQuizBank.flashcardsBySubject[subjectId].orEmpty().size }
    val chapters = remember(subjectId, uiState.allLessons) {
        val lessons = subjectLessonsInOrder(subjectId, uiState.allLessons)
        buildChapters(lessons, alreadySorted = true)
            .map { ch -> ch to ch.lessons.filter { it.memoItemCount() > 0 } }
            .filter { it.second.isNotEmpty() }
    }
    val accent = meta.color

    LazyColumn(modifier = Modifier.fillMaxSize().testTag("memorize_subject_$subjectId"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item {
            BackHeader(
                "حفظی‌های ${meta.shortTitle}",
                subtitle = "پیش از مطالعهٔ مفهومی",
                onBack = { nav.pop() },
                trailing = { SubjectSvgBadge(subjectId = subjectId, size = 36.dp, iconSize = 19.dp, modifier = Modifier.padding(end = 4.dp)) }
            )
        }
        if (essentials.isNotEmpty()) {
            item { SectionHeader("پایه‌ای‌ها: اول این‌ها") }
            items(essentials, key = { "ess_${it.title}" }) { g ->
                MemoGroupCard(g, accent, Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp))
            }
        }
        if (codes.isNotEmpty()) {
            item {
                MemoGroupCard(
                    MemoGroup(
                        "رمزهای طلایی",
                        MemoKind.RULE,
                        codes.map { MemoItem("${it.acronymCode} — ${it.topicTitle}", it.decodedMeaning) }
                    ),
                    accent,
                    Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
                )
            }
        }
        if (flashCount > 0) {
            item {
                Spacer(Modifier.height(6.dp))
                GroupCard {
                    GroupRow(
                        title = "مرور با فلش‌کارت",
                        subtitle = "${faDigits(flashCount)} کارت حفظی ${meta.shortTitle}",
                        icon = Icons.Filled.Style,
                        tint = accent,
                        onClick = { nav.push(Route.Flashcards(subjectId)) }
                    )
                }
            }
        }
        if (chapters.isNotEmpty()) {
            item { SectionHeader("حفظی‌های هر درس") }
            items(chapters, key = { "mch_${it.first.key}" }) { (ch, lessons) ->
                Column(Modifier.padding(bottom = 10.dp)) {
                    Text(
                        text = "${ch.title} • ${ch.caption}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = ScreenPadding + 4.dp, end = ScreenPadding, bottom = 6.dp)
                    )
                    GroupCard {
                        lessons.forEachIndexed { i, l ->
                            GroupRow(
                                title = l.title,
                                trailingText = "${faDigits(l.memoItemCount())} مورد",
                                onClick = { nav.push(Route.LessonMemorize(l.id)) }
                            )
                            if (i < lessons.lastIndex) GroupDivider(inset = 14.dp)
                        }
                    }
                }
            }
        }
        if (essentials.isEmpty() && codes.isEmpty() && chapters.isEmpty()) {
            item { EmptyStateView("برای این درس هنوز فهرست حفظی ثبت نشده است.") }
        }
    }
}

/* ───────────── یک درسِ مشخص ───────────── */

@Composable
fun LessonMemorizeScreen(lessonId: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    val lessonById = remember(uiState.allLessons) {
        if (uiState.allLessons === FlashcardAndQuizBank.allLessons) FlashcardAndQuizBank.lessonsById
        else uiState.allLessons.associateBy { it.id }
    }
    val raw = lessonById[lessonId]
    if (raw == null) {
        Column(Modifier.fillMaxSize()) {
            BackHeader("قسمت‌های حفظی", onBack = { nav.pop() })
            QuietNote("این درس پیدا نشد.")
        }
        return
    }
    val subjectId = remember(raw.id) { raw.normalizedSubjectId() }
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val groups = remember(raw.id) { buildLessonMemoGroups(raw) }
    val essentials = remember(subjectId) { MemorizationCatalog.subjectEssentials(subjectId) }
    val cameFromLesson = nav.stack.getOrNull(nav.stack.lastIndex - 1).let { it is Route.Lesson && it.lessonId == lessonId }
    val c = MaterialTheme.colorScheme

    LazyColumn(modifier = Modifier.fillMaxSize().testTag("memorize_lesson_screen"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { BackHeader("حفظی‌های این درس", subtitle = meta.shortTitle, onBack = { nav.pop() }) }
        item {
            CalmCard(modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp), contentPadding = PaddingValues(18.dp)) {
                Text("پیش از مطالعه", style = MaterialTheme.typography.labelLarge, color = readableAccent(meta.color), fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(
                    raw.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (groups.isEmpty()) "این درس بخش حفظی جداگانه ندارد؛ پایه‌ای‌های ${meta.shortTitle} را مرور کن."
                    else "${faDigits(groups.sumOf { it.items.size })} مورد را حفظ کن، بعد درس را بخوان.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                PrimaryAction(
                    text = if (cameFromLesson) "بازگشت به درس" else "شروع مطالعهٔ درس",
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (cameFromLesson) nav.pop() else nav.push(Route.Lesson(lessonId))
                }
            }
        }
        val shown = groups.ifEmpty { essentials.take(2) }
        items(shown, key = { "lm_${it.title}" }) { g ->
            MemoGroupCard(g, meta.color, Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp))
        }
        item {
            Spacer(Modifier.height(6.dp))
            GroupCard {
                GroupRow(
                    title = "همهٔ حفظی‌های ${meta.shortTitle}",
                    subtitle = "پایه‌ای‌ها، رمزهای طلایی و همهٔ درس‌ها",
                    icon = Icons.Filled.Lightbulb,
                    tint = meta.color,
                    onClick = { nav.push(Route.Memorize(subjectId)) }
                )
            }
        }
    }
}

/** کارت یک گروه حفظی: عنوان + نشان نوع + فهرست شماره‌دار موارد. */
@Composable
fun MemoGroupCard(group: MemoGroup, accentRaw: Color, modifier: Modifier = Modifier, maxItems: Int = Int.MAX_VALUE) {
    val c = MaterialTheme.colorScheme
    val accent = readableAccent(accentRaw)
    CalmCard(modifier = modifier, contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                group.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = c.onSurface,
                modifier = Modifier.weight(1f)
            )
            StatusPill(text = group.kind.label, color = accent)
        }
        Spacer(Modifier.height(6.dp))
        val items = group.items.take(maxItems)
        items.forEachIndexed { i, item ->
            Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(faDigits(i + 1), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = accent)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        BidiFormatter.formatMixedPersianText(item.title),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = c.onSurface
                    )
                    if (item.detail.isNotBlank()) {
                        Text(
                            BidiFormatter.formatMixedPersianText(item.detail),
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.onSurfaceVariant
                        )
                    }
                }
            }
            if (i < items.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 32.dp),
                    thickness = 0.5.dp,
                    color = c.outlineVariant.copy(alpha = 0.5f)
                )
            }
        }
    }
}

/** کارت «پیش از درس بعدی، این‌ها را حفظ کن» برای صفحهٔ امروز. */
@Composable
fun MemorizeBeforeCard(next: ZeroLesson, nav: CalmNavigator, modifier: Modifier = Modifier) {
    val subjectId = remember(next.id) { next.normalizedSubjectId() }
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val preview: MemoGroup? = remember(next.id) {
        buildLessonMemoGroups(next, enrich = false).firstOrNull()
            ?: MemorizationCatalog.subjectEssentials(subjectId).firstOrNull()
    }
    val c = MaterialTheme.colorScheme
    CalmCard(
        modifier = modifier.testTag("today_memorize_card"),
        onClick = { nav.push(Route.LessonMemorize(next.id)) },
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(Color(0xFFD97706).copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("اول این‌ها را حفظ کن", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.onSurface)
                Text(
                    preview?.title ?: "حفظی‌های ${meta.shortTitle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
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
                        BidiFormatter.formatMixedPersianText(
                            if (item.detail.isBlank()) item.title else "${item.title}: ${item.detail}"
                        ),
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
