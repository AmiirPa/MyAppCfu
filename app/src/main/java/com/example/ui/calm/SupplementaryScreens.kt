package com.example.ui.calm

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material3.MaterialTheme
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
            CalmRow(
                title = s.title,
                subtitle = s.subtitle,
                icon = Icons.AutoMirrored.Filled.LibraryBooks,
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
    val accent = MaterialTheme.colorScheme.tertiary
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
