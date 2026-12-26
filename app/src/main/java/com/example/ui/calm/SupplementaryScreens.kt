package com.example.ui.calm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.OptionalLibrary1406
import com.example.ui.KonkoorUiState
import com.example.ui.calm.art.IllustratedHero
import com.example.ui.calm.ds.Minimal
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.reading.ArabicAwareText as Text
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun OptionalLibraryHubScreen(nav: CalmNavigator) {
    val sectionsOrNull by produceState(
        if (OptionalLibrary1406.isBuilt) OptionalLibrary1406.sections else null
    ) {
        if (value == null) value = withContext(Dispatchers.Default) {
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
    val (openSchool, setOpenSchool) = androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    val (openExtra, setOpenExtra) = androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    val (openLegacy, setOpenLegacy) = androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    val schoolIds = setOf("elementary", "middle", "foundations")
    val legacyIds = setOf("legacy")
    val schoolSections = remember(sections) { sections.filter { it.id in schoolIds } }
    val legacySections = remember(sections) { sections.filter { it.id in legacyIds } }
    val extraSections = remember(sections) { sections.filter { it.id !in schoolIds && it.id !in legacyIds } }

    LazyColumn(Modifier.fillMaxSize().testTag("optional_library_hub"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item(key = "hdr") {
            BackHeader(
                title = "آرشیو اختیاری",
                subtitle = "خارج از مسیر اصلی کنکور و نهایی · ${faDigits(sections.sumOf { it.lessons.size })} درس",
                onBack = { nav.pop() }
            )
        }
        if (schoolSections.isNotEmpty()) {
            item(key = "opt_folder_school") {
                ExpandableFolderCard(
                    title = "آرشیو پایه‌ها و درس‌های پایه",
                    subtitle = "نسخه‌های آرشیوی دبستان، متوسطهٔ اول و درس‌های پایه",
                    icon = Icons.Filled.School,
                    tint = Color(0xFF2F6FDB),
                    badge = "${faDigits(schoolSections.sumOf { it.lessons.size })} درس",
                    expanded = openSchool,
                    onToggle = { setOpenSchool(!openSchool) },
                    tag = "opt_folder_school"
                ) {
                    schoolSections.forEachIndexed { idx, s ->
                        val (icon, color) = sectionLook(s.id)
                        GroupRow(
                            title = s.title,
                            subtitle = s.subtitle,
                            icon = icon,
                            tint = readableAccent(color),
                            trailingText = "${faDigits(s.lessons.size)} درس",
                            onClick = { nav.push(Route.OptionalLibrary(s.id)) }
                        )
                        if (idx < schoolSections.lastIndex) GroupDivider()
                    }
                }
            }
        }
        if (extraSections.isNotEmpty()) {
            item(key = "opt_folder_extra") {
                ExpandableFolderCard(
                    title = "دروس خارج از کنکور انسانی",
                    subtitle = "نگارش، دفاعی، رسانه، هنر و مطالعهٔ آزاد",
                    icon = Icons.AutoMirrored.Filled.LibraryBooks,
                    tint = LibraryViolet,
                    badge = "${faDigits(extraSections.sumOf { it.lessons.size })} درس",
                    expanded = openExtra,
                    onToggle = { setOpenExtra(!openExtra) },
                    tag = "opt_folder_extra"
                ) {
                    extraSections.forEachIndexed { idx, s ->
                        val (icon, color) = sectionLook(s.id)
                        GroupRow(
                            title = s.title,
                            subtitle = s.subtitle,
                            icon = icon,
                            tint = readableAccent(color),
                            trailingText = "${faDigits(s.lessons.size)} درس",
                            onClick = { nav.push(Route.OptionalLibrary(s.id)) }
                        )
                        if (idx < extraSections.lastIndex) GroupDivider()
                    }
                }
            }
        }
        if (legacySections.isNotEmpty()) {
            item(key = "opt_folder_legacy") {
                ExpandableFolderCard(
                    title = "نسخه‌های قبلی و آرشیو",
                    subtitle = "ویرایش‌های پیشین درس‌های رسمی",
                    icon = Icons.Filled.History,
                    tint = Color(0xFF7A6F9B),
                    badge = "${faDigits(legacySections.sumOf { it.lessons.size })} درس",
                    expanded = openLegacy,
                    onToggle = { setOpenLegacy(!openLegacy) },
                    tag = "opt_folder_legacy"
                ) {
                    legacySections.forEachIndexed { idx, s ->
                        val (icon, color) = sectionLook(s.id)
                        GroupRow(
                            title = s.title,
                            subtitle = s.subtitle,
                            icon = icon,
                            tint = readableAccent(color),
                            trailingText = "${faDigits(s.lessons.size)} درس",
                            onClick = { nav.push(Route.OptionalLibrary(s.id)) }
                        )
                        if (idx < legacySections.lastIndex) GroupDivider()
                    }
                }
            }
        }
    }
}

@Composable
fun OptionalLibrarySectionScreen(sectionId: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    val loaded by produceState(OptionalLibrary1406.isBuilt, sectionId) {
        if (!value) {
            withContext(Dispatchers.Default) { runCatching { OptionalLibrary1406.sections } }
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

@Composable
fun OptionalBadge(modifier: Modifier = Modifier) {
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

private val LibraryViolet = Color(0xFF6D5BD0)

@Composable
fun OptionalLibraryEntryRow(onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val isDark = c.background.red < 0.5f
    val accent = readableAccent(LibraryViolet)
    Spacer(Modifier.height(12.dp))
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(Minimal.card),
        color = if (isDark) c.surfaceContainerLow else c.surfaceContainerLowest,
        border = BorderStroke(hairline(), c.outlineVariant.copy(alpha = if (isDark) 0.7f else 0.8f)),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 6.dp).testTag("optional_library_entry")
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            SvgIconBox(icon = Icons.AutoMirrored.Filled.LibraryBooks, tint = accent, size = 44.dp, iconSize = 22.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(OptionalLibrary1406.TITLE, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.onSurface, modifier = Modifier.weight(1f, fill = false))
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
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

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
