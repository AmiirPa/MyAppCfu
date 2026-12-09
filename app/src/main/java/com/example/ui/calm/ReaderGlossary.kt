package com.example.ui.calm

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.Grade
import com.example.data.curriculum.LessonPrerequisites
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import com.example.data.firebase.CloudLessonProgress
import com.example.ui.calm.ds.Radius
import com.example.ui.calm.ds.Space
import java.util.concurrent.ConcurrentHashMap

/*
 * واژه‌نامهٔ سراسری درس‌ها (v7-ui)
 * ---------------------------------
 * هر اصطلاح فنی (مثلاً «مسند») که در واژه‌نامهٔ هر درسی (ZeroLesson.glossary) تعریف شده باشد، داخل متن
 * همهٔ درس‌ها لمس‌پذیر می‌شود و تعریف ساده‌اش در برگهٔ پایینی می‌آید. اولویت تعریف: درس‌های «پایه از صفر»،
 * بعد دهم، یازدهم، دوازدهم (ساده‌ترین توضیح اول). ساخت نمایه یک بار و در پس‌زمینه انجام می‌شود.
 */

@Immutable
data class GlossaryEntry(val term: String, val meaning: String, val lessonId: String, val lessonTitle: String)

object GlossaryIndex {
    private val cache = ConcurrentHashMap<Int, Map<String, GlossaryEntry>>()

    private fun rank(l: ZeroLesson): Int = when {
        l.isFromZeroFoundation() -> 0
        l.grade == Grade.G10 -> 1
        l.grade == Grade.G11 -> 2
        l.grade == Grade.G12 -> 3
        else -> 4
    }

    /** نمایهٔ «اصطلاح ← تعریف» از واژه‌نامهٔ همهٔ درس‌ها (کش‌شده). */
    fun build(all: List<ZeroLesson>): Map<String, GlossaryEntry> {
        val key = System.identityHashCode(all) * 31 + all.size
        cache[key]?.let { return it }
        val out = HashMap<String, GlossaryEntry>()
        val ranks = HashMap<String, Int>()
        for (l in all) {
            if (l.glossary.isEmpty()) continue
            val r = rank(l)
            for (g in l.glossary) {
                val term = normalizeTerm(g.term)
                if (term.length < 2 || term.length > 40 || g.meaning.isBlank()) continue
                val prev = ranks[term]
                if (prev == null || r < prev) {
                    out[term] = GlossaryEntry(term, g.meaning.trim(), l.id, cleanLessonTitle(l.title))
                    ranks[term] = r
                }
            }
        }
        if (cache.size > 2) cache.clear()
        cache[key] = out
        return out
    }

    /** اصطلاح‌هایی از نمایه که در متن کامل این درس آمده‌اند (بلندترها اول، برای جلوگیری از هم‌پوشانی). */
    fun termsInLesson(lesson: ZeroLesson, index: Map<String, GlossaryEntry>): List<String> {
        if (index.isEmpty()) return emptyList()
        val text = buildString {
            append(lesson.title).append('\n').append(lesson.subtitle).append('\n').append(lesson.whyStudentsStruggle)
            lesson.steps.forEach { append('\n').append(it.simpleExplanation).append('\n').append(it.memoryTrick) }
            lesson.workedExamples.forEach { append('\n').append(it.question).append('\n').append(it.stepByStepSolution) }
            lesson.keyPoints.forEach { append('\n').append(it) }
        }
        return index.keys.filter { text.contains(it) }.sortedByDescending { it.length }
    }

    /** اصطلاح لمس‌شده را پیدا می‌کند (نمایش «ی/ک» عربی و فارسی یکسان). */
    fun normalizeTerm(raw: String): String = raw.trim()
        .replace('ي', 'ی').replace('ك', 'ک').replace('ى', 'ی')
        .trim('«', '»', '"', ':', '،', '.', ' ')
}

/** پیوند اصطلاح‌ها برای متن درس فعلی. */
class GlossaryLookup(
    val entries: Map<String, GlossaryEntry>,
    /** اصطلاح‌های همین درس، بلندترها اول. */
    val terms: List<String>,
    val onTap: (GlossaryEntry) -> Unit
)

val LocalGlossary = staticCompositionLocalOf<GlossaryLookup?> { null }

const val GLOSSARY_TAG = "glossary_term"

/**
 * اصطلاح‌ها را در یک خط متن علامت می‌زند (فقط اولین وقوع هر اصطلاح در هر خط، بدون هم‌پوشانی):
 * رنگ تأکیدی + پررنگ و یک برچسب رشته‌ای برای تشخیص لمس. با «خط زیر نکته‌های مهم» روشن، اصطلاح کلیدی
 * فارسی (واژهٔ فنی کنکوری) یک خط صاف زیرش می‌گیرد؛ هیچ زمینه‌ای پشتش نیست (کادر یا خط، نه هر دو).
 */
fun AnnotatedString.withGlossaryTerms(
    lookup: GlossaryLookup?,
    color: Color,
    palette: com.example.ui.calm.reading.MarkPalette? = null
): AnnotatedString {
    if (lookup == null || lookup.terms.isEmpty()) return this
    val src = text
    // بازه‌هایی که از قبل سبک معنایی دارند (تعریف، دام، …) دوباره سبک اصطلاح نمی‌گیرند
    val styledTaken = getStringAnnotations(com.example.ui.calm.reading.ANNOTATION_STYLE_TAG, 0, length).map { it.start until it.end }
    val taken = ArrayList<IntRange>()
    val hits = ArrayList<Pair<IntRange, String>>()
    for (term in lookup.terms) {
        if (com.example.ui.calm.reading.KeyPhraseMarkup.isMetaLabel(term)) continue
        var from = 0
        while (true) {
            val i = src.indexOf(term, from)
            if (i < 0) break
            val r = i until (i + term.length)
            // مرز واژه: پیش و پس از اصطلاح حرف فارسی/عربی نچسبیده باشد (تا «مسند» داخل «مسندالیه» علامت نخورد)
            val beforeOk = i == 0 || !src[i - 1].isLetter()
            val afterIdx = i + term.length
            val afterOk = afterIdx >= src.length || !src[afterIdx].isLetter() || src[afterIdx] == '\u200C'
            if (beforeOk && afterOk && taken.none { it.first <= r.last && r.first <= it.last } &&
                styledTaken.none { it.first <= r.last && r.first <= it.last }) {
                taken += r
                hits += r to term
                break
            }
            from = i + 1
        }
        if (hits.size >= 6) break
    }
    if (hits.isEmpty()) return this
    val base = this
    // بندی که خودش خط دارد («نکتهٔ من») خط دوم روی اصطلاح نمی‌گیرد
    val lined = com.example.ui.calm.reading.importantLineRanges(this)
    return buildAnnotatedString {
        append(base)
        hits.forEach { (r, term) ->
            if (palette == null) {
                addStyle(SpanStyle(color = color, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold), r.first, r.last + 1)
            } else {
                // سبک معنایی: اصطلاح فارسی = «اصطلاح کلیدی»، کلمهٔ عربی حرکت‌دار = «واژهٔ عربی»
                val cat = if (com.example.ui.calm.reading.AnnotationStyles.looksArabic(term))
                    com.example.ui.calm.reading.AnnotationCategory.ARABIC_WORD else com.example.ui.calm.reading.AnnotationCategory.KEY_TERM
                addStyle(SpanStyle(color = palette.text[cat] ?: color), r.first, r.last + 1)
                addStringAnnotation(com.example.ui.calm.reading.ANNOTATION_STYLE_TAG, cat.name, r.first, r.last + 1)
                if (cat == com.example.ui.calm.reading.AnnotationCategory.KEY_TERM && palette.underlineOn &&
                    lined.none { it.first <= r.last && r.first <= it.last }) {
                    addStringAnnotation(
                        com.example.ui.calm.reading.IMPORTANT_LINE_TAG,
                        com.example.ui.calm.reading.ImportantUnderline.encode(palette.lineFor(cat)),
                        r.first, r.last + 1
                    )
                }
            }
            addStringAnnotation(GLOSSARY_TAG, term, r.first, r.last + 1)
        }
    }
}

/** اصطلاح بدون حرکات و کشیده، برای یکی دانستن «تَنْوین» و «تنوین» در نمایش. */
fun termDisplayKey(term: String): String = GlossaryIndex.normalizeTerm(term)
    .filterNot { com.example.ui.calm.reading.ArabicScript.isHarakat(it) || it == '\u0640' }
    .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا').replace('ة', 'ه')
    .replace(Regex("\\s+"), " ").trim()

/**
 * تراشه‌های «اصطلاح‌های این درس»: بدون برچسب‌های فراداده (مثل «تألیفی») و بدون تکرار
 * (نسخهٔ حرکت‌دار اولویت دارد؛ داده دست نمی‌خورد، فقط نمایش).
 */
fun dedupeKeyTerms(terms: List<GlossaryEntry>): List<GlossaryEntry> {
    val out = LinkedHashMap<String, GlossaryEntry>()
    for (t in terms) {
        if (com.example.ui.calm.reading.KeyPhraseMarkup.isMetaLabel(t.term)) continue
        val k = termDisplayKey(t.term)
        if (k.isEmpty()) continue
        val prev = out[k]
        val hasMarks = t.term.any { com.example.ui.calm.reading.ArabicScript.isHarakat(it) }
        if (prev == null) out[k] = t
        else if (hasMarks && prev.term.none { com.example.ui.calm.reading.ArabicScript.isHarakat(it) }) out[k] = t
    }
    return out.values.toList()
}

/** برگهٔ پایینی تعریف ساده یک اصطلاح. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlossarySheet(entry: GlossaryEntry, currentLessonId: String?, onOpenLesson: (String) -> Unit, onDismiss: () -> Unit) {
    if (com.example.ui.theme.isMinimalUi()) GlossarySheetMinimal(entry = entry, currentLessonId = currentLessonId, onOpenLesson = onOpenLesson, onDismiss = onDismiss) else GlossarySheetClassic(entry = entry, currentLessonId = currentLessonId, onOpenLesson = onOpenLesson, onDismiss = onDismiss)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GlossarySheetClassic(entry: GlossaryEntry, currentLessonId: String?, onOpenLesson: (String) -> Unit, onDismiss: () -> Unit) {
    val c = MaterialTheme.colorScheme
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = c.surfaceContainerLow) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = Space.xl)
                .padding(bottom = Space.xl)
                .navigationBarsPadding()
                .testTag("glossary_sheet")
        ) {
            Text("یعنی چه؟", style = MaterialTheme.typography.labelLarge, color = c.onSurfaceVariant)
            Spacer(Modifier.height(Space.xs))
            Text(entry.term, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = c.onSurface)
            Spacer(Modifier.height(Space.m))
            com.example.ui.math.MathAwareText(
                entry.meaning,
                style = MaterialTheme.typography.bodyLarge,
                color = c.onSurface
            )
            if (entry.lessonId != currentLessonId) {
                Spacer(Modifier.height(Space.l))
                Surface(
                    onClick = { onOpenLesson(entry.lessonId) },
                    shape = RoundedCornerShape(Radius.m),
                    color = c.primaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(horizontal = Space.l, vertical = Space.m), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("توضیح کامل در درس", style = MaterialTheme.typography.labelMedium, color = c.onPrimaryContainer.copy(alpha = 0.8f))
                            Text(entry.lessonTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.onPrimaryContainer, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = c.onPrimaryContainer)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GlossarySheetMinimal(entry: GlossaryEntry, currentLessonId: String?, onOpenLesson: (String) -> Unit, onDismiss: () -> Unit) {
    val c = MaterialTheme.colorScheme
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = c.surfaceContainerLow) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = Space.xl)
                .padding(bottom = Space.xl)
                .navigationBarsPadding()
                .testTag("glossary_sheet")
        ) {
            Text("یعنی چه؟", style = MaterialTheme.typography.labelLarge, color = c.onSurfaceVariant)
            Spacer(Modifier.height(Space.xs))
            Text(entry.term, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = c.onSurface)
            Spacer(Modifier.height(Space.m))
            com.example.ui.math.MathAwareText(
                entry.meaning,
                style = MaterialTheme.typography.bodyLarge,
                color = c.onSurface
            )
            if (entry.lessonId != currentLessonId) {
                Spacer(Modifier.height(Space.l))
                Surface(
                    onClick = { onOpenLesson(entry.lessonId) },
                    shape = RoundedCornerShape(Radius.m),
                    color = c.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, c.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(horizontal = Space.l, vertical = Space.m), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("توضیح کامل در درس", style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
                            Text(entry.lessonTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = c.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = c.primary)
                    }
                }
            }
        }
    }
}

/** یک درس پیش‌نیاز در کادر «اول این‌ها رو بلد باش». */
@Immutable
data class PrereqItem(val lesson: ZeroLesson, val why: String)

/**
 * پیش‌نیازهای یک درس، از ساده به سخت:
 *  ۱) درس‌های «پایه از صفر» همان درس که هنوز خوانده نشده‌اند (فقط برای درس‌های کتاب)
 *  ۲) پایه‌های دهمِ لازم برای درس یازدهم/دوازدهم
 *  ۳) پیوندهای پیش‌نیاز صریح خود درس
 */
fun prerequisitesFor(
    lesson: ZeroLesson,
    all: List<ZeroLesson>,
    progress: Map<String, CloudLessonProgress>,
    explicit: List<com.example.data.curriculum.LessonPrerequisiteLink>
): List<PrereqItem> {
    val byId = if (FlashcardAndQuizBank.isGlobalCatalog(all)) FlashcardAndQuizBank.lessonsById else all.associateBy { it.id }
    val out = LinkedHashMap<String, PrereqItem>()
    if (!lesson.isFromZeroFoundation()) {
        fromZeroLessonsOf(lesson.normalizedSubjectId(), all)
            .filter { progress[it.id]?.isCompleted != true }
            .take(2)
            .forEach { out.putIfAbsent(it.id, PrereqItem(it, "پایه از صفر")) }
    }
    runCatching { LessonPrerequisites.tenthGradeFoundationsFor(lesson, all) }.getOrDefault(emptyList())
        .forEach { out.putIfAbsent(it.id, PrereqItem(it, "پایهٔ دهم")) }
    explicit.forEach { link ->
        val l = byId[link.prerequisiteLessonId] ?: return@forEach
        out.putIfAbsent(l.id, PrereqItem(l, link.note.ifBlank { "پیش‌نیاز" }))
    }
    out.remove(lesson.id)
    return out.values.take(5)
}

/** کادر «اول این‌ها رو بلد باش»: درس‌های پیش‌نیاز با لمس + اصطلاح‌های کلیدی همین درس. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrerequisiteBox(
    items: List<PrereqItem>,
    progress: Map<String, CloudLessonProgress>,
    keyTerms: List<GlossaryEntry>,
    onOpenLesson: (String) -> Unit,
    onTerm: (GlossaryEntry) -> Unit
) {
    if (com.example.ui.theme.isMinimalUi()) PrerequisiteBoxMinimal(items = items, progress = progress, keyTerms = keyTerms, onOpenLesson = onOpenLesson, onTerm = onTerm) else PrerequisiteBoxClassic(items = items, progress = progress, keyTerms = keyTerms, onOpenLesson = onOpenLesson, onTerm = onTerm)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PrerequisiteBoxClassic(
    items: List<PrereqItem>,
    progress: Map<String, CloudLessonProgress>,
    keyTerms: List<GlossaryEntry>,
    onOpenLesson: (String) -> Unit,
    onTerm: (GlossaryEntry) -> Unit
) {
    if (items.isEmpty() && keyTerms.isEmpty()) return
    val c = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(Radius.l),
        color = c.tertiaryContainer.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth().testTag("lesson_prerequisite_box")
    ) {
        Column(Modifier.padding(Space.l)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Spa, null, tint = c.onTertiaryContainer, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(Space.s))
                Text("اول این‌ها رو بلد باش", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.onTertiaryContainer)
            }
            items.forEach { item ->
                val done = progress[item.lesson.id]?.isCompleted == true
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = Space.s)
                        .clip(RoundedCornerShape(Radius.s))
                        .clickable { onOpenLesson(item.lesson.id) }
                        .background(c.surface.copy(alpha = 0.6f))
                        .padding(horizontal = Space.m, vertical = Space.s + 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(22.dp).clip(CircleShape).background(if (done) c.primary else c.outlineVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        if (done) Icon(Icons.Filled.Check, "خوانده شده", tint = c.onPrimary, modifier = Modifier.size(14.dp))
                    }
                    Spacer(Modifier.width(Space.m))
                    Column(Modifier.weight(1f)) {
                        Text(cleanLessonTitle(item.lesson.title), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = c.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(item.why, style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = c.onSurfaceVariant.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
                }
            }
            if (keyTerms.isNotEmpty()) {
                Spacer(Modifier.height(Space.m))
                Text("اصطلاح‌های این درس (لمس کن تا معنی ساده‌اش را ببینی):", style = MaterialTheme.typography.labelMedium, color = c.onTertiaryContainer.copy(alpha = 0.85f))
                Spacer(Modifier.height(Space.xs))
                val arabicFamily = com.example.ui.calm.reading.currentArabicFont().family
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.s), verticalArrangement = Arrangement.spacedBy(Space.s)) {
                    keyTerms.take(10).forEach { t ->
                        // اصطلاح عربی (مثل «حَرَكَة») با فونت عربی انتخابی؛ فارسی با قلم برنامه
                        val isArabic = com.example.ui.calm.reading.ArabicScript.hasArabic(t.term)
                        Text(
                            t.term,
                            style = MaterialTheme.typography.labelLarge.merge(
                                TextStyle(fontWeight = FontWeight.SemiBold, fontFamily = if (isArabic) arabicFamily else null)
                            ),
                            color = c.onSurface,
                            modifier = Modifier
                                .clip(RoundedCornerShape(Radius.xs))
                                .clickable { onTerm(t) }
                                .background(c.surface.copy(alpha = 0.75f))
                                .padding(horizontal = Space.m, vertical = Space.xs + 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PrerequisiteBoxMinimal(
    items: List<PrereqItem>,
    progress: Map<String, CloudLessonProgress>,
    keyTerms: List<GlossaryEntry>,
    onOpenLesson: (String) -> Unit,
    onTerm: (GlossaryEntry) -> Unit
) {
    if (items.isEmpty() && keyTerms.isEmpty()) return
    val c = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(Radius.l),
        color = c.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, c.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("lesson_prerequisite_box")
    ) {
        Column(Modifier.padding(Space.l)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Spa, null, tint = c.primary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(Space.s))
                Text("اول این‌ها رو بلد باش", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = c.onSurface)
            }
            items.forEach { item ->
                val done = progress[item.lesson.id]?.isCompleted == true
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = Space.s)
                        .clip(RoundedCornerShape(Radius.s))
                        .clickable { onOpenLesson(item.lesson.id) }
                        .background(c.surfaceContainerLow)
                        .padding(horizontal = Space.m, vertical = Space.s + 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(22.dp).clip(CircleShape).background(if (done) c.primary else c.outlineVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        if (done) Icon(Icons.Filled.Check, "خوانده شده", tint = c.onPrimary, modifier = Modifier.size(14.dp))
                    }
                    Spacer(Modifier.width(Space.m))
                    Column(Modifier.weight(1f)) {
                        Text(cleanLessonTitle(item.lesson.title), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = c.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(item.why, style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = c.onSurfaceVariant.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
                }
            }
            if (keyTerms.isNotEmpty()) {
                Spacer(Modifier.height(Space.m))
                Text("اصطلاح‌های این درس (لمس کن تا معنی ساده‌اش را ببینی):", style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
                Spacer(Modifier.height(Space.xs))
                val arabicFamily = com.example.ui.calm.reading.currentArabicFont().family
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.s), verticalArrangement = Arrangement.spacedBy(Space.s)) {
                    keyTerms.take(10).forEach { t ->
                        // اصطلاح عربی (مثل «حَرَكَة») با فونت عربی انتخابی؛ فارسی با قلم برنامه
                        val isArabic = com.example.ui.calm.reading.ArabicScript.hasArabic(t.term)
                        Text(
                            t.term,
                            style = MaterialTheme.typography.labelLarge.merge(
                                TextStyle(fontWeight = FontWeight.SemiBold, fontFamily = if (isArabic) arabicFamily else null)
                            ),
                            color = c.onSurface,
                            modifier = Modifier
                                .clip(RoundedCornerShape(Radius.xs))
                                .clickable { onTerm(t) }
                                .border(1.dp, c.outlineVariant, RoundedCornerShape(Radius.xs))
                                .padding(horizontal = Space.m, vertical = Space.xs + 2.dp)
                        )
                    }
                }
            }
        }
    }
}
