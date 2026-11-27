package com.example.ui.calm

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.catalog.SupplementaryLibrary
import com.example.ui.KonkoorUiState

/** قفسه‌های کتابخانهٔ تکمیلی (دروس خارج از فهرست کنکور/نهایی + نسخه‌های قبلی). */
@Composable
fun SupplementaryHubScreen(nav: CalmNavigator) {
    val shelves = remember { SupplementaryLibrary.shelves }
    LazyColumn(Modifier.fillMaxSize().testTag("supplementary_hub"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item(key = "hdr") {
            BackHeader(
                "کتابخانهٔ تکمیلی",
                subtitle = "${faDigits(shelves.sumOf { it.lessons.size })} درس خارج از فهرست کنکور و نهایی",
                onBack = { nav.pop() }
            )
        }
        item(key = "note") {
            QuietNote("این درس‌ها در کنکور انسانی سهم ندارند یا نسخهٔ قبلیِ درس‌های رسمی‌اند؛ برای مطالعهٔ آزاد و مرور اینجا نگه داشته شده‌اند.")
        }
        items(shelves.size, key = { "shelf_" + shelves[it].id }) { i ->
            val s = shelves[i]
            val (shelfIcon, shelfColor) = shelfLook(s.id)
            CalmRow(
                title = s.title,
                subtitle = s.subtitle,
                leading = { SvgIconBox(icon = shelfIcon, tint = readableAccent(shelfColor), size = 44.dp, iconSize = 22.dp) },
                trailingText = "${faDigits(s.lessons.size)} درس",
                onClick = { nav.push(Route.Shelf(s.id)) }
            )
        }
    }
}

/** یک قفسه: کتاب/پایه ← درس‌ها (همان کارت‌های درس صفحهٔ فصل). */
@Composable
fun SupplementaryShelfScreen(shelfId: String, uiState: KonkoorUiState, nav: CalmNavigator) {
    val shelf = remember(shelfId) { SupplementaryLibrary.shelves.firstOrNull { it.id == shelfId } }
    if (shelf == null) {
        LazyColumn(Modifier.fillMaxSize()) {
            item { BackHeader("کتابخانهٔ تکمیلی", onBack = { nav.pop() }) }
            item { QuietNote("این قفسه پیدا نشد.") }
        }
        return
    }
    val groups = remember(shelfId) { shelf.lessons.groupBy { it.grade }.toSortedMap(compareBy { it.number }) }
    val accent = readableAccent(shelfLook(shelfId).second)
    LazyColumn(Modifier.fillMaxSize().testTag("supplementary_shelf"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item(key = "hdr") {
            BackHeader(shelf.title, subtitle = "کتابخانهٔ تکمیلی › ${faDigits(shelf.lessons.size)} درس", onBack = { nav.pop() })
        }
        groups.forEach { (grade, lessons) ->
            item(key = "g_" + grade.name) { SectionLabel(gradeCaption(grade)) }
            lessonItems(lessons, uiState, nav, accent)
        }
    }
}

/** هر قفسه رنگ و آیکون گرم و جدای خودش را دارد (نه یک آیکون خاکستری تکراری). */
private fun shelfLook(id: String): Pair<androidx.compose.ui.graphics.vector.ImageVector, androidx.compose.ui.graphics.Color> = when (id) {
    "negaresh" -> Icons.Filled.EditNote to androidx.compose.ui.graphics.Color(0xFFD9485F)
    "media_environment" -> Icons.Filled.Public to androidx.compose.ui.graphics.Color(0xFF0B9A8C)
    "honar" -> Icons.Filled.Palette to androidx.compose.ui.graphics.Color(0xFFB0529E)
    "karfan" -> Icons.Filled.Build to androidx.compose.ui.graphics.Color(0xFFD97706)
    "defa" -> Icons.Filled.Shield to androidx.compose.ui.graphics.Color(0xFF16A06A)
    "study_methods" -> Icons.Filled.School to androidx.compose.ui.graphics.Color(0xFF2F6FDB)
    else -> Icons.AutoMirrored.Filled.LibraryBooks to androidx.compose.ui.graphics.Color(0xFF6D5BD0)
}
