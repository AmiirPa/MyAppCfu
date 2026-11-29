package com.example.ui.calm

import androidx.compose.foundation.layout.PaddingValues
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
    val sections = remember { OptionalLibrary1406.sections }
    LazyColumn(Modifier.fillMaxSize().testTag("optional_library_hub"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item(key = "hdr") {
            BackHeader(
                OptionalLibrary1406.TITLE,
                subtitle = "${faDigits(OptionalLibrary1406.totalCount)} درس اختیاری در ${faDigits(sections.size)} بخش",
                onBack = { nav.pop() }
            )
        }
        item(key = "badge") { OptionalBadge(Modifier.padding(horizontal = ScreenPadding, vertical = 4.dp)) }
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

/** یک بخش: پایه ← درس‌ها (همان کارت‌های درس صفحهٔ فصل). */
@Composable
fun OptionalLibrarySectionScreen(sectionId: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    val section = remember(sectionId) { OptionalLibrary1406.sections.firstOrNull { it.id == sectionId } }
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

/** ورودی یگانهٔ کتابخانهٔ اختیاری در پایین تب «دروس». */
@Composable
fun OptionalLibraryEntryRow(onClick: () -> Unit) {
    Spacer(Modifier.height(8.dp))
    CalmRow(
        title = OptionalLibrary1406.TITLE,
        subtitle = "درس‌های غیرضروری برای کنکور/نهایی: دبستان، متوسطهٔ اول، پایه‌ها، نگارش، دفاعی، رسانه و نسخه‌های قبلی",
        leading = { SvgIconBox(icon = Icons.AutoMirrored.Filled.LibraryBooks, tint = readableAccent(Color(0xFF6D5BD0)), size = 44.dp, iconSize = 22.dp) },
        trailingText = "اختیاری",
        onClick = onClick
    )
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
