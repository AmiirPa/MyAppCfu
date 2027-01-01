package com.example.ui.calm

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.Grade
import com.example.data.curriculum.ZeroLesson
import com.example.data.firebase.CloudLessonProgress
import com.example.ui.m28.AppIcons
import com.example.ui.m28.Bullet
import com.example.ui.m28.FancyCard
import com.example.ui.m28.M28BadgeChip
import com.example.ui.m28.Motion
import com.example.ui.m28.ScreenList
import com.example.ui.m28.SectionTitle
import com.example.ui.m28.SmoothBar
import com.example.ui.m28.SubjectEmblem
import com.example.ui.m28.WrapRow
import com.example.ui.m28.bandBackground
import com.example.ui.m28.fa
import com.example.ui.m28.readableOn
import com.example.ui.m28.subjectIcon
import com.example.ui.m28.subjectTones

/*
 * v72 «عین معلم ۲۸»: the subject page and the book (درسنامه) page are literal ports of Moalem28's
 * StudyScreens.SubjectScreen and NotesScreens.NotesSubjectScreen (same ScreenList / HeroHeader / FancyCard / SectionTitle /
 * Bullet composables, same paddings, buttons and rows). Only the data is MyAppCfu's:
 *   Moalem28 «منابع این درس» (books)              → this subject's textbooks (open the book's lesson list)
 *   Moalem28 «سرفصل‌ها و نکات کلیدی» (topics+points) → the books' chapters (سرفصل), each opening to its lessons
 *   Moalem28 NotesSubjectScreen lesson rows        → the book's lessons, grouped by chapter (سرفصل) with SectionTitle
 * Data is built off the main thread (SubjectDetailCache) and every list is a keyed lazy list; expand/collapse is fade-only.
 */

/** A سرفصل of the subject page: one chapter of one of its books. */
@androidx.compose.runtime.Immutable
internal class M28Topic(val key: String, val title: String, val lessons: List<ZeroLesson>)

/** v72: the subject / book pages are the Moalem28 port in the default look on every screen size, keypad included
 *  (Moalem28's own components switch to their compact rows via Compact.on), unlike [m28Look] which is off on keypads. */
@Composable
@androidx.compose.runtime.ReadOnlyComposable
internal fun m28SubjectPort(): Boolean = LocalLookSkin.current == null && LocalAppLook.current != AppLook.TEXT_ONLY

private fun syntheticChapter(t: String): Boolean = t.contains("کامل (درس") || t.isBlank()

internal fun m28SubjectBooks(d: SubjectDetailData?): List<BookGroup> {
    if (d == null) return emptyList()
    val byStage = d.nonZeroBooks.groupBy { it.stage }
    return buildList {
        addAll(byStage[SchoolStage.HIGH].orEmpty())
        d.zeroBook?.let { add(it) }
        // A subject without high-school books lists its other books here (otherwise they sit in the folded card).
        if (byStage[SchoolStage.HIGH].isNullOrEmpty()) { addAll(byStage[SchoolStage.MIDDLE].orEmpty()); addAll(byStage[SchoolStage.ELEMENTARY].orEmpty()) }
    }.distinctByKeyLogged("books") { it.key } // v78.1: lazy keys "src_<key>" must be unique (duplicate = crash)
}

/** v78.1: drops (and logs) items whose lazy-list key repeats; a repeated key in a LazyColumn closes the app. */
internal inline fun <T> List<T>.distinctByKeyLogged(what: String, key: (T) -> String): List<T> {
    val seen = HashSet<String>()
    val out = filter { seen.add(key(it)) }
    if (out.size != size) runCatching { android.util.Log.e("MyAppCfuOpen", "duplicate $what keys dropped: ${size - out.size}") }
    return out
}

/** Middle-school and elementary books of a subject that has high-school books: one folded «سایر پایه‌ها» card. */
internal fun m28OtherBooks(d: SubjectDetailData?): List<BookGroup> {
    if (d == null) return emptyList()
    val byStage = d.nonZeroBooks.groupBy { it.stage }
    if (byStage[SchoolStage.HIGH].isNullOrEmpty()) return emptyList()
    return byStage[SchoolStage.MIDDLE].orEmpty() + byStage[SchoolStage.ELEMENTARY].orEmpty()
}

internal fun m28SubjectTopics(d: SubjectDetailData?): List<M28Topic> {
    if (d == null) return emptyList()
    val high = d.nonZeroBooks.filter { it.stage == SchoolStage.HIGH }
    val src = high.ifEmpty { d.nonZeroBooks }.ifEmpty { listOfNotNull(d.zeroBook) }
    val several = src.size > 1
    return src.flatMap { b ->
        val ls = if (b.grade == Grade.SUB_ZERO) b.lessons else b.lessons.filterNot { it.isFromZeroFoundation() }
        val chapters = b.chapters.map { ch -> ch to (if (b.grade == Grade.SUB_ZERO) ch.lessons else ch.lessons.filterNot { it.isFromZeroFoundation() }) }
            .filter { it.second.isNotEmpty() }
        if (chapters.isEmpty() || chapters.all { syntheticChapter(it.first.title) }) {
            if (ls.isEmpty()) emptyList() else listOf(M28Topic("${b.key}:all", b.title, ls))
        } else chapters.map { (ch, cl) ->
            val t = if (syntheticChapter(ch.title)) b.title else ch.title
            M28Topic("${b.key}:${ch.key}", if (several && b.grade != Grade.SUB_ZERO) "$t (${b.grade.label})" else t, cl)
        }
    }.distinctByKeyLogged("topics") { it.key }
}

/** Literal port of Moalem28 `SubjectScreen` (StudyScreens.kt). */
@Composable
internal fun M28SubjectScreen(
    subjectId: String,
    shortTitle: String,
    fullTitle: String,
    detail: SubjectDetailData?,
    loading: Boolean,
    progress: Map<String, CloudLessonProgress>,
    done: Int,
    total: Int,
    nav: CalmNavigator,
) {
    val tones = subjectTones(subjectId)
    val col = tones.text
    val badgeText = remember(subjectId) { studyBadgesText(subjectStudyBadges(subjectId)) }
    // v78.2: the page model is built off the UI thread with the subject data (M28SubjectModelCache); fallback: here
    val model = remember(detail) { M28SubjectModelCache.get(detail) }
    val books = remember(detail) { model?.books ?: m28SubjectBooks(detail) }
    val otherBooks = remember(detail) { model?.otherBooks ?: m28OtherBooks(detail) }
    val topics = remember(detail) { model?.topics ?: m28SubjectTopics(detail) }
    // v78.2: pressing a lesson starts its preparation ~100 ms before the click (same job the reader then awaits)
    val prefetchCtx = androidx.compose.ui.platform.LocalContext.current.applicationContext
    val warm = rememberReadingWarmParams(MaterialTheme.colorScheme.primary)
    val fraction = if (total == 0) 0f else done.toFloat() / total
    Box(Modifier.testTag("subject_detail_screen_$subjectId")) {
        ScreenList(
            title = shortTitle,
            subtitle = fullTitle.takeIf { it != shortTitle }.orEmpty(),
            onBack = { nav.pop() },
            tint = col,
            icon = subjectIcon(subjectId), tint2 = tones.band2,
            trailing = { SubjectEmblem(subjectId, 52.dp, progress = fraction) },
            header = {
                Box(Modifier.testTag("subject_hero_$subjectId"))
                if (badgeText.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    M28BadgeChip(badgeText, col)
                }
                Spacer(Modifier.height(12.dp))
                SmoothBar(fraction, color = col)
                Spacer(Modifier.height(6.dp))
                Text(
                    if (detail == null) "" else "${done.fa()} از ${total.fa()} درس خوانده شد" + if (topics.isNotEmpty()) "، ${topics.size.fa()} سرفصل" else "",
                    style = MaterialTheme.typography.labelLarge,
                )
                Spacer(Modifier.height(10.dp))
                val filled = ButtonDefaults.buttonColors(containerColor = col, contentColor = readableOn(col))
                WrapRow(spacing = 8.dp) {
                    books.firstOrNull()?.let { b ->
                        Button(onClick = { nav.push(Route.Book(subjectId, b.key)) }, colors = filled, modifier = Modifier.testTag("subject_m28_notes")) {
                            Icon(AppIcons.Notes, null); Spacer(Modifier.width(6.dp)); Text("درسنامه")
                        }
                    }
                    Button(onClick = { nav.push(Route.Quiz(subjectId)) }, colors = filled, modifier = Modifier.testTag("subject_m28_quiz")) {
                        Icon(AppIcons.Test, null); Spacer(Modifier.width(6.dp)); Text("تست درس")
                    }
                    OutlinedButton(onClick = { nav.push(Route.Memorize(subjectId)) }, modifier = Modifier.testTag("subject_m28_memo")) {
                        Icon(AppIcons.TabCodes, null, tint = col); Spacer(Modifier.width(6.dp)); Text("حفظی‌ها")
                    }
                    OutlinedButton(onClick = { nav.push(Route.SubjectTools(subjectId)) }, modifier = Modifier.testTag("subject_m28_tools")) {
                        Icon(AppIcons.Past, null, tint = col); Spacer(Modifier.width(6.dp)); Text("ابزارها")
                    }
                    OutlinedButton(onClick = { nav.push(Route.Flashcards(subjectId)) }, modifier = Modifier.testTag("subject_m28_flash")) {
                        Icon(AppIcons.Flash, null, tint = col); Spacer(Modifier.width(6.dp)); Text("فلش‌کارت")
                    }
                }
            },
        ) {
            if (loading) {
                item(key = "subject_loading") { CatalogLoadingSkeleton() }
                return@ScreenList
            }
            if (books.isNotEmpty()) {
                item(key = "src_title") { SectionTitle("منابع این درس", color = col) }
                items(books, key = { "src_${it.key}" }, contentType = { "book" }) { b ->
                    val bl = remember(b.key, b.lessons) { if (b.grade == Grade.SUB_ZERO) b.lessons else b.lessons.filterNot { it.isFromZeroFoundation() } }
                    val bd = remember(bl, progress) { bl.count { progress[it.id]?.isCompleted == true } }
                    FancyCard(onClick = { nav.push(Route.Book(subjectId, b.key)) }, accent = col, modifier = Modifier.testTag("book_${subjectId}_${b.key}")) {
                        Text(b.title.fa(), fontWeight = FontWeight.Bold)
                        Text((bookEditionLabel(b.grade) ?: gradeCaption(b.grade)).fa(), style = MaterialTheme.typography.bodySmall)
                        Text("${bl.size.fa()} درس • ${bd.fa()} خوانده شده", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            if (otherBooks.isNotEmpty()) item(key = "src_other") {
                var open by rememberSaveable(subjectId) { mutableStateOf(false) }
                FancyCard(accent = col) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("کتاب‌های متوسطهٔ اول و دبستان (${otherBooks.size.fa()})", Modifier.weight(1f).padding(start = 8.dp).clickable { open = !open }, fontWeight = FontWeight.Bold)
                        val chev by animateFloatAsState(if (open) 180f else 0f, Motion.tw(260), label = "chev")
                        IconButton(onClick = { open = !open }, modifier = Modifier.testTag("subject_other_books")) { Icon(Icons.Rounded.ExpandMore, null, Modifier.graphicsLayer { rotationZ = chev }) }
                    }
                    AnimatedVisibility(open, enter = Motion.expandEnter(), exit = Motion.collapseExit()) {
                        Column(Modifier.padding(top = 4.dp)) {
                            otherBooks.forEach { b ->
                                Box(Modifier.fillMaxWidth().clickable { nav.push(Route.Book(subjectId, b.key)) }.testTag("book_${subjectId}_${b.key}")) {
                                    Bullet(listOfNotNull(b.title, bookEditionLabel(b.grade)).joinToString(" — "), col)
                                }
                            }
                        }
                    }
                }
            }
            item(key = "topics_title") { SectionTitle("سرفصل‌ها و درس‌ها", color = col) }
            if (topics.isEmpty()) item(key = "topics_empty") {
                com.example.ui.m28.EmptyState(AppIcons.Notes, "برای این درس سرفصلی ثبت نشده", "از دکمه‌های بالا درسنامه و تست را ببین.", col)
            }
            items(topics, key = { "topic_${it.key}" }, contentType = { "topic" }) { t ->
                var open by rememberSaveable(t.key) { mutableStateOf(false) }
                val checked = remember(t, progress) { t.lessons.all { progress[it.id]?.isCompleted == true } }
                FancyCard(accent = col) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { open = !open }) {
                            Icon(
                                if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = "خوانده شد", tint = col,
                            )
                        }
                        Text(t.title.fa(), Modifier.weight(1f).clickable { open = !open }, fontWeight = FontWeight.Bold)
                        val chev by animateFloatAsState(if (open) 180f else 0f, Motion.tw(260), label = "chev")
                        IconButton(onClick = { open = !open }) { Icon(Icons.Rounded.ExpandMore, null, Modifier.graphicsLayer { rotationZ = chev }) }
                    }
                    // Moalem28 expands with expandVertically; v78.4: so does this (emphasized curve, instant with reduced motion).
                    AnimatedVisibility(open, enter = Motion.expandEnter(), exit = Motion.collapseExit()) {
                        Column(Modifier.padding(top = 4.dp)) {
                            t.lessons.forEach { l ->
                                val ld = progress[l.id]?.isCompleted == true
                                Box(Modifier.fillMaxWidth().prefetchLessonOnPress(l, detail?.source, progress, prefetchCtx, warm).clickable { nav.push(Route.Lesson(l.id)) }) {
                                    Bullet(if (ld) "${l.title} ✓" else l.title, col)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Literal port of Moalem28 `NotesSubjectScreen` (NotesScreens.kt) for one MyAppCfu book; lessons grouped by سرفصل. */
@Composable
internal fun M28BookNotesScreen(
    subjectId: String,
    shortTitle: String,
    book: BookGroup,
    progress: Map<String, CloudLessonProgress>,
    nav: CalmNavigator,
    allSource: List<com.example.data.curriculum.ZeroLesson>? = null,
) {
    val tones = subjectTones(subjectId)
    val col = tones.text
    val lessons = remember(book.key, book.lessons) {
        if (book.grade == Grade.SUB_ZERO) book.lessons else book.lessons.filterNot { it.isFromZeroFoundation() }
    }
    // سرفصل groups (chapter → its lessons), numbered through the whole book like Moalem28's chapter discs.
    val groups = remember(book.key, lessons) {
        val ids = lessons.mapTo(HashSet()) { it.id }
        val chs = book.chapters.map { ch -> ch.key to (ch.title to ch.lessons.filter { it.id in ids }) }.filter { it.second.second.isNotEmpty() }
        val named = chs.size > 1 && !chs.all { syntheticChapter(it.second.first) }
        val flat = if (named) chs else listOf("all" to ("" to lessons))
        var n = 0
        flat.map { (k, tl) -> Triple(k, if (named && !syntheticChapter(tl.first)) tl.first else "", tl.second.map { l -> (n++) to l }) }
    }
    val readShare = remember(lessons, progress) { if (lessons.isEmpty()) 0f else lessons.count { progress[it.id]?.isCompleted == true }.toFloat() / lessons.size }
    val prefetchCtx = androidx.compose.ui.platform.LocalContext.current.applicationContext
    val warm = rememberReadingWarmParams(MaterialTheme.colorScheme.primary)
    Box(Modifier.testTag("book_screen")) {
        ScreenList(
            title = "درسنامه ${book.title}",
            subtitle = listOfNotNull(shortTitle, bookEditionLabel(book.grade), "${lessons.size.fa()} درس").joinToString(" • ").fa(),
            onBack = { nav.pop() }, tint = col,
            icon = subjectIcon(subjectId), tint2 = tones.band2,
            trailing = { SubjectEmblem(subjectId, 52.dp, progress = readShare) },
            header = {
                Spacer(Modifier.height(10.dp))
                WrapRow {
                    Button(onClick = { nav.push(Route.Quiz(subjectId)) }, colors = ButtonDefaults.buttonColors(containerColor = col, contentColor = readableOn(col))) {
                        Icon(AppIcons.Test, null); Spacer(Modifier.width(6.dp)); Text("تست درس")
                    }
                    OutlinedButton(onClick = { nav.push(Route.Memorize(subjectId)) }) {
                        Icon(AppIcons.TabCodes, null, tint = col); Spacer(Modifier.width(6.dp)); Text("همه حفظی‌ها")
                    }
                }
            },
        ) {
            if (lessons.isEmpty()) { item(key = "empty") { com.example.ui.m28.EmptyState(AppIcons.NavLessons, "برای این کتاب هنوز درسنامه نیست", "", col) }; return@ScreenList }
            groups.forEach { (gk, gt, rows) ->
                if (gt.isNotEmpty()) item(key = "g_$gk") { SectionTitle(gt, color = col) }
                items(rows, key = { "${it.first}:${it.second.id}" }, contentType = { "lesson_row" }) { (i, l) ->
                    val done = progress[l.id]?.isCompleted == true
                    FancyCard(onClick = { nav.push(Route.Lesson(l.id)) }, accent = col, modifier = Modifier.testTag("lesson_row_${l.id}").prefetchLessonOnPress(l, allSource, progress, prefetchCtx, warm)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Moalem28 v2.5: chapter number on a disc in the subject's gradient; a read lesson shows a check instead.
                            Box(
                                Modifier.size(34.dp).clip(CircleShape).then(if (done) Modifier.bandBackground(tones, decor = false) else Modifier.background(col.copy(alpha = 0.15f)).border(1.5.dp, col.copy(alpha = 0.55f), CircleShape)),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (done) Icon(Icons.Rounded.CheckCircle, null, tint = tones.onBand, modifier = Modifier.size(20.dp))
                                else Text((i + 1).fa(), color = col, fontWeight = FontWeight.Black)
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(l.title.fa(), fontWeight = FontWeight.Bold)
                                val tags = listOfNotNull(
                                    l.subtitle.takeIf { it.isNotBlank() && it != l.title },
                                    if (l.estimatedMinutes > 0) "${l.estimatedMinutes.fa()} دقیقه" else null,
                                )
                                if (tags.isNotEmpty()) Text(tags.joinToString(" • ").fa(), style = MaterialTheme.typography.labelSmall, color = col, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}
