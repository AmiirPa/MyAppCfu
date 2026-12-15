package com.example.ui.calm

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.NotInBook1406

/** شناسهٔ درسی که الان در خواننده باز است؛ برچسب‌های «در کتاب نیست» از روی همین پیدا می‌شوند. */
val LocalNotInBookLessonId = compositionLocalOf { "" }

/**
 * برچسب کوچک و خاکستری «در کتاب نیست» (۱۴sp، آیکون برداری، بی‌ایموجی).
 * فقط یک برچسب کنار متن می‌گذارد؛ هیچ متنی پنهان یا حذف نمی‌شود.
 */
@Composable
fun NotInBookTag(modifier: Modifier = Modifier, wholeLesson: Boolean = false) {
    val c = MaterialTheme.colorScheme
    val label = if (wholeLesson) "این درس: ${NotInBook1406.LABEL}" else NotInBook1406.LABEL
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = c.surfaceVariant,
        contentColor = c.onSurfaceVariant,
        modifier = modifier
            .padding(top = 6.dp)
            .testTag(if (wholeLesson) "not_in_book_lesson" else "not_in_book_tag")
            .semantics { contentDescription = label }
    ) {
        Row(Modifier.padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium.atLeast14().copy(fontSize = 14.sp, lineHeight = 20.sp))
        }
    }
}

/** برچسب را فقط وقتی نشان می‌دهد که [shown] (متن همان‌طور که دیده می‌شود) در فهرست «در کتاب نیست» درس باز باشد. */
@Composable
fun NotInBookFor(shown: String, modifier: Modifier = Modifier) {
    val lessonId = LocalNotInBookLessonId.current
    if (lessonId.isEmpty()) return
    val tagged = remember(lessonId, shown) { NotInBook1406.isTagged(lessonId, shown) }
    if (tagged) NotInBookTag(modifier)
}
