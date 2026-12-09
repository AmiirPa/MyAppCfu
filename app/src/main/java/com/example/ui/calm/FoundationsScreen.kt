package com.example.ui.calm

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.LessonPrerequisites
import com.example.data.curriculum.SubjectCatalog
import com.example.ui.KonkoorUiState
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft

/**
 * «پایه‌های لازم»: درس‌های کتاب‌های دهم که درس‌های یازدهم و دوازدهم بر آن‌ها بنا شده‌اند، با پیشرفت.
 * تنها جای این بخش: زیر تب «دروس» (کارت بالای صفحه).
 */
@Composable
fun FoundationsScreen(uiState: KonkoorUiState, nav: CalmNavigator) {
    if (com.example.ui.theme.isMinimalUi()) FoundationsScreenMinimal(uiState = uiState, nav = nav) else FoundationsScreenClassic(uiState = uiState, nav = nav)
}

@Composable
private fun FoundationsScreenClassic(uiState: KonkoorUiState, nav: CalmNavigator) {
    val subjects = remember(uiState.allLessons) { LessonPrerequisites.build(uiState.allLessons) }
    val progress = remember(subjects, uiState.lessonProgressMap) { LessonPrerequisites.progress(subjects, uiState.lessonProgressMap) }
    val colors = MaterialTheme.colorScheme

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("foundations_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item(key = "hdr") {
            com.example.ui.calm.art.IllustratedHero(
                title = "پایه‌های لازم",
                subtitle = "درس‌های دهم که یازدهم و دوازدهم روی آن‌ها ساخته شده",
                accent = colors.tertiary,
                onBack = { nav.pop() },
                tag = "foundations_hero",
                modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 12.dp, bottom = 4.dp),
                art = { m -> com.example.ui.calm.art.PageFlipBookArt(m, accent = colors.tertiary) },
                footer = {
                    com.example.ui.calm.art.SteppingPathArt(
                        done = progress.done, total = progress.total, accent = colors.tertiary, onDark = true,
                        modifier = Modifier.fillMaxWidth().height(64.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    com.example.ui.calm.art.HeroStats(
                        listOf(
                            "${faDigits(progress.done)}/${faDigits(progress.total)}" to "درس پایه خوانده شده",
                            "${faDigits(progress.keyDone)}/${faDigits(progress.keyTotal)}" to "پایه‌های کلیدی"
                        )
                    )
                }
            )
            Breadcrumbs(listOf(Crumb("دروس") { nav.goToSubjectsRoot() }, Crumb("پایه‌های لازم", null)))
        }
        if (subjects.isEmpty()) {
            item { QuietNote("هنوز درس پایهٔ دهمی در برنامه نیست.") }
        }
        subjects.forEach { s ->
            val meta = SubjectCatalog.getSubjectById(s.subjectId)
            val done = s.doneCount(uiState.lessonProgressMap)
            item(key = "h_${s.subjectId}") {
                Row(
                    Modifier.fillMaxWidth().padding(start = ScreenPadding, end = ScreenPadding, top = 22.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SubjectSvgBadge(subjectId = s.subjectId, size = 36.dp, iconSize = 18.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("${meta.shortTitle} دهم", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                    ProgressRing(
                        fraction = if (s.items.isEmpty()) 0f else done.toFloat() / s.items.size,
                        size = 36.dp, stroke = 4.dp,
                        label = null,
                        barColor = readableAccent(meta.color)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("${faDigits(done)}/${faDigits(s.items.size)}", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                }
            }
            item(key = "g_${s.subjectId}") {
                GroupCard {
                    s.items.forEachIndexed { i, item ->
                        val read = uiState.lessonProgressMap[item.lesson.id]?.isCompleted == true
                        FoundationRow(
                            title = item.lesson.title,
                            subtitle = if (item.isKey) "کلیدی • لازم برای ${faDigits(item.neededBy.size)} درس یازدهم/دوازدهم" else null,
                            read = read,
                            accent = readableAccent(meta.color),
                            onClick = { nav.openLesson(item.lesson.id) }
                        )
                        if (i < s.items.lastIndex) GroupDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun FoundationsScreenMinimal(uiState: KonkoorUiState, nav: CalmNavigator) {
    val subjects = remember(uiState.allLessons) { LessonPrerequisites.build(uiState.allLessons) }
    val progress = remember(subjects, uiState.lessonProgressMap) { LessonPrerequisites.progress(subjects, uiState.lessonProgressMap) }
    val colors = MaterialTheme.colorScheme

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("foundations_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item(key = "hdr") {
            com.example.ui.calm.art.IllustratedHero(
                title = "پایه‌های لازم",
                subtitle = "درس‌های دهم که یازدهم و دوازدهم روی آن‌ها ساخته شده",
                accent = colors.tertiary,
                onBack = { nav.pop() },
                tag = "foundations_hero",
                modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 12.dp, bottom = 4.dp),
                footer = {
                    com.example.ui.calm.art.HeroBar(if (progress.total == 0) 0f else progress.done.toFloat() / progress.total)
                    Spacer(Modifier.height(12.dp))
                    com.example.ui.calm.art.HeroStats(
                        listOf(
                            "${faDigits(progress.done)}/${faDigits(progress.total)}" to "درس پایه خوانده شده",
                            "${faDigits(progress.keyDone)}/${faDigits(progress.keyTotal)}" to "پایه‌های کلیدی"
                        )
                    )
                }
            )
            Breadcrumbs(listOf(Crumb("دروس") { nav.goToSubjectsRoot() }, Crumb("پایه‌های لازم", null)))
        }
        if (subjects.isEmpty()) {
            item { QuietNote("هنوز درس پایهٔ دهمی در برنامه نیست.") }
        }
        subjects.forEach { s ->
            val meta = SubjectCatalog.getSubjectById(s.subjectId)
            val done = s.doneCount(uiState.lessonProgressMap)
            item(key = "h_${s.subjectId}") {
                Row(
                    Modifier.fillMaxWidth().padding(start = ScreenPadding, end = ScreenPadding, top = 22.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${meta.shortTitle} دهم", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = colors.onSurfaceVariant, modifier = Modifier.weight(1f))
                    Text("${faDigits(done)}/${faDigits(s.items.size)}", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                }
            }
            item(key = "g_${s.subjectId}") {
                GroupCard {
                    s.items.forEachIndexed { i, item ->
                        val read = uiState.lessonProgressMap[item.lesson.id]?.isCompleted == true
                        FoundationRow(
                            title = item.lesson.title,
                            subtitle = if (item.isKey) "کلیدی • لازم برای ${faDigits(item.neededBy.size)} درس یازدهم/دوازدهم" else null,
                            read = read,
                            accent = readableAccent(meta.color),
                            onClick = { nav.openLesson(item.lesson.id) }
                        )
                        if (i < s.items.lastIndex) GroupDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun FoundationRow(title: String, subtitle: String?, read: Boolean, accent: Color, onClick: () -> Unit) {
    if (com.example.ui.theme.isMinimalUi()) FoundationRowMinimal(title = title, subtitle = subtitle, read = read, accent = accent, onClick = onClick) else FoundationRowClassic(title = title, subtitle = subtitle, read = read, accent = accent, onClick = onClick)
}

@Composable
private fun FoundationRowClassic(title: String, subtitle: String?, read: Boolean, accent: Color, onClick: () -> Unit) {
    GroupRow(
        title = title,
        subtitle = subtitle,
        leading = {
            Icon(
                if (read) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                contentDescription = if (read) "خوانده شد" else "نخوانده",
                tint = if (read) CalmSuccess else accent.copy(alpha = 0.55f)
            )
        },
        onClick = onClick
    )
}

@Composable
private fun FoundationRowMinimal(title: String, subtitle: String?, read: Boolean, accent: Color, onClick: () -> Unit) {
    GroupRow(
        title = title,
        subtitle = subtitle,
        leading = {
            Icon(
                if (read) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                contentDescription = if (read) "خوانده شد" else "نخوانده",
                tint = if (read) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
            )
        },
        onClick = onClick
    )
}

/** کارت ورودی «پایه‌های لازم» بالای تب دروس (مصوّر، با مسیر گام‌ها). */
@Composable
fun FoundationsEntryCard(uiState: KonkoorUiState, onClick: () -> Unit) {
    if (com.example.ui.theme.isMinimalUi()) FoundationsEntryCardMinimal(uiState = uiState, onClick = onClick) else FoundationsEntryCardClassic(uiState = uiState, onClick = onClick)
}

@Composable
private fun FoundationsEntryCardClassic(uiState: KonkoorUiState, onClick: () -> Unit) {
    val subjects = remember(uiState.allLessons) { LessonPrerequisites.build(uiState.allLessons) }
    val p = remember(subjects, uiState.lessonProgressMap) { LessonPrerequisites.progress(subjects, uiState.lessonProgressMap) }
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    androidx.compose.material3.Surface(
        onClick = onClick,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
        color = c.tertiaryContainer.copy(alpha = if (dark) 0.35f else 0.55f),
        modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 6.dp).testTag("foundations_entry")
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("پایه‌های لازم", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = c.onSurface)
                Spacer(Modifier.height(2.dp))
                Text(
                    "درس‌های دهم که پیش‌نیاز یازدهم و دوازدهم‌اند",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Text("${faDigits(p.done)} از ${faDigits(p.total)}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = c.tertiary)
            }
            Spacer(Modifier.width(8.dp))
            com.example.ui.calm.art.SteppingPathArt(done = p.done, total = p.total, accent = c.tertiary, modifier = Modifier.size(width = 112.dp, height = 72.dp))
        }
    }
}

@Composable
private fun FoundationsEntryCardMinimal(uiState: KonkoorUiState, onClick: () -> Unit) {
    val subjects = remember(uiState.allLessons) { LessonPrerequisites.build(uiState.allLessons) }
    val p = remember(subjects, uiState.lessonProgressMap) { LessonPrerequisites.progress(subjects, uiState.lessonProgressMap) }
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    androidx.compose.material3.Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        // مینیمال گرم: کارت تُنال با زمینهٔ کم‌رنگ رنگ سوم (کهربایی ملایم)، بدون گرادیان.
        color = c.surface,
        modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 6.dp).testTag("foundations_entry")
    ) {
        Row(Modifier.background(warmTint(c.tertiary, 0.9f)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("پایه‌های لازم", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = c.onSurface)
                Spacer(Modifier.height(2.dp))
                Text(
                    "درس‌های دهم که پیش‌نیاز یازدهم و دوازدهم‌اند",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${faDigits(p.done)} از ${faDigits(p.total)}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = c.tertiary)
                    Spacer(Modifier.width(10.dp))
                    ThinProgress(if (p.total <= 0) 0f else p.done.toFloat() / p.total, height = 5.dp, barColor = c.tertiary, modifier = Modifier.weight(1f))
                }
            }
            Spacer(Modifier.width(12.dp))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = c.tertiary, modifier = Modifier.size(20.dp))
        }
    }
}

/** جایگاه اصلی و برجستهٔ «فرهنگیان» (بالای تب دروس؛ در فهرست گروه‌ها تکرار نمی‌شود). */
@Composable
fun FarhangianHeroCard(summary: SubjectSummary, onClick: () -> Unit) {
    if (com.example.ui.theme.isMinimalUi()) FarhangianHeroCardMinimal(summary = summary, onClick = onClick) else FarhangianHeroCardClassic(summary = summary, onClick = onClick)
}

@Composable
private fun FarhangianHeroCardClassic(summary: SubjectSummary, onClick: () -> Unit) {
    com.example.ui.calm.art.IllustratedHero(
        title = "دانشگاه فرهنگیان ۱۴۰۶",
        eyebrow = "مسیر ویژه",
        subtitle = "قرائتی، هوش و استعداد معلمی، مصاحبه و دینی فرهنگیان",
        accent = summary.meta.color,
        onClick = onClick,
        titleLarge = false,
        artSize = 104.dp,
        minHeight = 150.dp,
        tag = "farhangian_hero",
        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp),
        motifSubjectId = summary.meta.id,
        art = { m -> com.example.ui.calm.art.SubjectIllustration(summary.meta.id, m) },
        footer = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${faDigits(summary.done)} از ${faDigits(summary.total)} درس",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(Modifier.width(12.dp))
                com.example.ui.calm.art.HeroBar(summary.fraction, Modifier.weight(1f))
            }
        }
    )
}

@Composable
private fun FarhangianHeroCardMinimal(summary: SubjectSummary, onClick: () -> Unit) {
    com.example.ui.calm.art.IllustratedHero(
        title = "دانشگاه فرهنگیان ۱۴۰۶",
        eyebrow = "مسیر ویژه",
        subtitle = "قرائتی، هوش و استعداد معلمی، مصاحبه و دینی فرهنگیان",
        accent = summary.meta.color,
        onClick = onClick,
        titleLarge = false,
        artSize = 104.dp,
        tag = "farhangian_hero",
        // مینیمال گرم: همان تصویر کلاه فارغ‌التحصیلی، کوچک داخل کاشی گرد نرم
        art = { m -> com.example.ui.calm.art.SubjectIllustration(summary.meta.id, m) },
        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp),
        footer = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${faDigits(summary.done)} از ${faDigits(summary.total)} درس",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(12.dp))
                com.example.ui.calm.art.HeroBar(summary.fraction, Modifier.weight(1f))
            }
        }
    )
}
