package ir.konkur.planner.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.konkur.engine.Fa
import ir.konkur.engine.Portion
import ir.konkur.planner.bridge.HostLesson
import ir.konkur.planner.bridge.HostReview
import ir.konkur.planner.bridge.PlannerSync
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * integration (MyAppCfu): the planner's two views of the host app.
 * [HostLessonButton] — «درس این جلسه در برنامه»: opens the host lesson linked to a session (bridge (a)).
 * [HostReviewsCard] — today's spaced reviews of the host app (its ReviewScheduler), de-duplicated (bridge (c)).
 * Both draw nothing when there is no host or nothing to show.
 */
@Composable
fun HostLessonButton(portions: List<Portion>, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val link by produceState<HostLesson?>(null, portions) {
        value = withContext(Dispatchers.Default) { runCatching { PlannerSync.linkForBlock(ctx.applicationContext, portions) }.getOrNull() }
    }
    val l = link ?: return
    OutlinedButton(onClick = { PlannerSync.openLesson(ctx, l.id) }, modifier = modifier.fillMaxWidth()) {
        Icon(Icons.AutoMirrored.Outlined.MenuBook, null, Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("درس‌نامه‌ی این جلسه: ${Fa.text(l.title)}", maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun HostReviewsCard(day: Long, version: Any?, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val reviews by produceState(emptyList<HostReview>(), day, version) {
        value = runCatching { PlannerSync.hostReviewsFor(ctx.applicationContext, day) }.getOrDefault(emptyList())
    }
    if (reviews.isEmpty()) return
    // calm: the app's own flat card (no elevation shadow, no icon, no bullets), one quiet title and plain rows
    ir.konkur.planner.ui.components.V14Card(modifier.fillMaxWidth()) {
        Text("مرورهای امروزِ درس‌نامه‌ها · ${Fa.digits(reviews.size)}", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        reviews.take(8).forEach { r ->
            Text(Fa.text(r.title), style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp).clickable(enabled = r.lessonId != null) { r.lessonId?.let { PlannerSync.openLesson(ctx, it) } }
                    .padding(vertical = 8.dp))
        }
        if (reviews.size > 8) Text("و ${Fa.digits(reviews.size - 8)} مرور دیگر", style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
