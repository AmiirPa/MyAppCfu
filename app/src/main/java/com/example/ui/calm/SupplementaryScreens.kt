package com.example.ui.calm

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.OptionalLibrary1406
import com.example.ui.KonkoorUiState

/**
 * «کتابخانهٔ اختیاری» (v7): همهٔ درس‌های بازگردانده‌شده که برای کنکور ۱۴۰۶ انسانی و امتحان نهایی لازم نیستند.
 * تنها ورودی: پایین تب «دروس». این درس‌ها در مسیر کتاب، پیشنهادهای امروز و درصد پیشرفت شمرده نمی‌شوند.
 */
@Composable
fun OptionalLibraryHubScreen(nav: CalmNavigator) {
    if (com.example.ui.theme.isMinimalUi()) OptionalLibraryHubScreenMinimal(nav = nav) else OptionalLibraryHubScreenClassic(nav = nav)
}

@Composable
private fun OptionalLibraryHubScreenClassic(nav: CalmNavigator) {
    // fast-startup: کتابخانهٔ اختیاری همهٔ منبع‌ها را می‌خواهد؛ روی Dispatchers.Default ساخته می‌شود، نه ترد UI.
    val sectionsOrNull by androidx.compose.runtime.produceState(
        if (OptionalLibrary1406.isBuilt) OptionalLibrary1406.sections else null
    ) {
        if (value == null) value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            runCatching { OptionalLibrary1406.sections }.getOrDefault(emptyList())
        }
    }
    val sections = sectionsOrNull
    if (sections == null) {
        Column(Modifier.fillMaxSize()) {
            BackHeader(OptionalLibrary1406.TITLE, onBack = { nav.pop() })
            CatalogLoadingSkeleton()
        }
        return
    }
    LazyColumn(Modifier.fillMaxSize().testTag("optional_library_hub"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item(key = "hdr") {
            com.example.ui.calm.art.IllustratedHero(
                title = OptionalLibrary1406.TITLE,
                subtitle = "${faDigits(sections.sumOf { it.lessons.size })} درس اختیاری در ${faDigits(sections.size)} بخش",
                eyebrow = "اختیاری · خارج از مسیر کنکور و نهایی",
                accent = LibraryViolet,
                onBack = { nav.pop() },
                tag = "optional_library_hero",
                modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 12.dp, bottom = 4.dp),
                art = { m -> com.example.ui.calm.art.PageFlipBookArt(m, accent = LibraryViolet) }
            )
        }
        item(key = "note") {
            QuietNote("این‌جا درس‌های دبستان و متوسطهٔ اول، پایه‌ها و مسیر صفر، درس‌های خارج از کنکور انسانی و نسخه‌های قبلی درس‌های رسمی نگه داشته شده‌اند. در مسیر کتاب، «امروز» و درصد پیشرفت حساب نمی‌شوند.")
        }
        items(sections.size, key = { "optsec_" + sections[it].id }) { i ->
            val s = sections[i]
            val (icon, color) = sectionLook(s.id)
            CalmRow(
                title = s.title,
                subtitle = s.subtitle,
                leading = { SvgIconBox(icon = icon, tint = readableAccent(color), size = 44.dp, iconSize = 22.dp) },
                trailingText = "${faDigits(s.lessons.size)} درس",
                onClick = { nav.push(Route.OptionalLibrary(s.id)) }
            )
        }
    }
}

@Composable
private fun OptionalLibraryHubScreenMinimal(nav: CalmNavigator) {
    // fast-startup: کتابخانهٔ اختیاری همهٔ منبع‌ها را می‌خواهد؛ روی Dispatchers.Default ساخته می‌شود، نه ترد UI.
    val sectionsOrNull by androidx.compose.runtime.produceState(
        if (OptionalLibrary1406.isBuilt) OptionalLibrary1406.sections else null
    ) {
        if (value == null) value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            runCatching { OptionalLibrary1406.sections }.getOrDefault(emptyList())
        }
    }
    val sections = sectionsOrNull
    if (sections == null) {
        Column(Modifier.fillMaxSize()) {
            BackHeader(OptionalLibrary1406.TITLE, onBack = { nav.pop() })
            CatalogLoadingSkeleton()
        }
        return
    }
    LazyColumn(Modifier.fillMaxSize().testTag("optional_library_hub"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item(key = "hdr") {
            com.example.ui.calm.art.IllustratedHero(
                title = OptionalLibrary1406.TITLE,
                subtitle = "${faDigits(sections.sumOf { it.lessons.size })} درس اختیاری در ${faDigits(sections.size)} بخش",
                eyebrow = "اختیاری · خارج از مسیر کنکور و نهایی",
                accent = LibraryViolet,
                onBack = { nav.pop() },
                tag = "optional_library_hero",
                modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 12.dp, bottom = 4.dp),
            )
        }
        item(key = "note") {
            QuietNote("این‌جا درس‌های دبستان و متوسطهٔ اول، پایه‌ها و مسیر صفر، درس‌های خارج از کنکور انسانی و نسخه‌های قبلی درس‌های رسمی نگه داشته شده‌اند. در مسیر کتاب، «امروز» و درصد پیشرفت حساب نمی‌شوند.")
        }
        items(sections.size, key = { "optsec_" + sections[it].id }) { i ->
            val s = sections[i]
            val (icon, color) = sectionLook(s.id)
            CalmRow(
                title = s.title,
                subtitle = s.subtitle,
                leading = { SvgIconBox(icon = icon, tint = readableAccent(color), size = 24.dp, iconSize = 22.dp) },
                trailingText = "${faDigits(s.lessons.size)} درس",
                onClick = { nav.push(Route.OptionalLibrary(s.id)) }
            )
        }
    }
}

/** یک بخش: پایه ← درس‌ها (همان کارت‌های درس صفحهٔ فصل). */
@Composable
fun OptionalLibrarySectionScreen(sectionId: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    val loaded by androidx.compose.runtime.produceState(OptionalLibrary1406.isBuilt, sectionId) {
        if (!value) {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { runCatching { OptionalLibrary1406.sections } }
            value = true
        }
    }
    if (!loaded) {
        Column(Modifier.fillMaxSize()) {
            BackHeader(OptionalLibrary1406.TITLE, onBack = { nav.pop() })
            CatalogLoadingSkeleton()
        }
        return
    }
    val section = remember(sectionId) { runCatching { OptionalLibrary1406.sections.firstOrNull { it.id == sectionId } }.getOrNull() }
    if (section == null) {
        LazyColumn(Modifier.fillMaxSize()) {
            item { BackHeader(OptionalLibrary1406.TITLE, onBack = { nav.pop() }) }
            item { QuietNote("این بخش پیدا نشد.") }
        }
        return
    }
    val groups = remember(sectionId) { section.lessons.groupBy { it.grade }.toSortedMap(compareBy { it.number }) }
    val accent = readableAccent(sectionLook(sectionId).second)
    LazyColumn(Modifier.fillMaxSize().testTag("optional_library_section"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item(key = "hdr") {
            BackHeader(section.title, subtitle = "${OptionalLibrary1406.TITLE} › ${faDigits(section.lessons.size)} درس", onBack = { nav.pop() })
        }
        item(key = "badge") { OptionalBadge(Modifier.padding(horizontal = ScreenPadding, vertical = 4.dp)) }
        groups.forEach { (grade, lessons) ->
            item(key = "g_" + grade.name) { SectionLabel(gradeCaption(grade)) }
            lessonItems(lessons, uiState, nav, accent)
        }
    }
}

/** نشان دیدنی «اختیاری» (در فهرست‌ها و بالای هر درس اختیاری). */
@Composable
fun OptionalBadge(modifier: Modifier = Modifier) {
    if (com.example.ui.theme.isMinimalUi()) OptionalBadgeMinimal(modifier = modifier) else OptionalBadgeClassic(modifier = modifier)
}

@Composable
private fun OptionalBadgeClassic(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.testTag("optional_badge"),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
    ) {
        Text(
            OptionalLibrary1406.BADGE,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun OptionalBadgeMinimal(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.testTag("optional_badge"),
        shape = RoundedCornerShape(999.dp),
        color = Color.Transparent,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Text(
            OptionalLibrary1406.BADGE,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

private val LibraryViolet = Color(0xFF6D5BD0)

/** ورودی یگانهٔ کتابخانهٔ اختیاری در پایین تب «دروس» (کارت مصوّر قفسهٔ کتاب). */
@Composable
fun OptionalLibraryEntryRow(onClick: () -> Unit) {
    if (com.example.ui.theme.isMinimalUi()) OptionalLibraryEntryRowMinimal(onClick = onClick) else OptionalLibraryEntryRowClassic(onClick = onClick)
}

@Composable
private fun OptionalLibraryEntryRowClassic(onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val accent = readableAccent(LibraryViolet)
    Spacer(Modifier.height(12.dp))
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = LibraryViolet.copy(alpha = if (dark) 0.20f else 0.09f).compositeOver(c.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 6.dp).testTag("optional_library_entry")
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)).background(c.surface.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) { com.example.ui.calm.art.PageFlipBookArt(Modifier.size(56.dp), accent = accent) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(OptionalLibrary1406.TITLE, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = c.onSurface, modifier = Modifier.weight(1f, fill = false))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "اختیاری",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(accent.copy(alpha = 0.12f)).padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    "دبستان، متوسطهٔ اول، نگارش، دفاعی، رسانه و نسخه‌های قبلی؛ خارج از مسیر کنکور و نهایی",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun OptionalLibraryEntryRowMinimal(onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val accent = readableAccent(LibraryViolet)
    Spacer(Modifier.height(12.dp))
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = c.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, c.outlineVariant),
        modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 6.dp).testTag("optional_library_entry")
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(OptionalLibrary1406.TITLE, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = c.onSurface, modifier = Modifier.weight(1f, fill = false))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "اختیاری",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    "دبستان، متوسطهٔ اول، نگارش، دفاعی، رسانه و نسخه‌های قبلی؛ خارج از مسیر کنکور و نهایی",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** هر بخش رنگ و آیکون جدای خودش را دارد. */
private fun sectionLook(id: String): Pair<ImageVector, Color> = when (id) {
    "elementary" -> Icons.Filled.ChildCare to Color(0xFFE08A1E)
    "middle" -> Icons.Filled.School to Color(0xFF2F6FDB)
    "foundations" -> Icons.Filled.AutoStories to Color(0xFF0E8F6F)
    "negaresh" -> Icons.Filled.EditNote to Color(0xFFD9485F)
    "media_environment", "social_studies", "social_identity" -> Icons.Filled.Public to Color(0xFF0B9A8C)
    "honar" -> Icons.Filled.Palette to Color(0xFFB0529E)
    "karfan" -> Icons.Filled.Build to Color(0xFFD97706)
    "defa" -> Icons.Filled.Shield to Color(0xFF16A06A)
    "science" -> Icons.Filled.Science to Color(0xFF1C8FB5)
    "study_methods" -> Icons.Filled.School to Color(0xFF2F6FDB)
    "legacy" -> Icons.Filled.History to Color(0xFF7A6F9B)
    else -> Icons.AutoMirrored.Filled.LibraryBooks to Color(0xFF6D5BD0)
}
