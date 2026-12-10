package com.example.ui.calm

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.calm.ds.Space
import ir.konkur.planner.bridge.PlannerToday

/**
 * Merge «یک امروز»: the Konkur planner's sessions of today on the app's Today screen (replaces the older adaptive daily
 * card once the planner is set up). Tapping a session with a linked lesson opens that lesson; «همه‌ی برنامه» opens the
 * «برنامه‌ی امروز» tab, where sessions are started and logged.
 */
@Composable
fun KonkurTodayCard(sessions: List<PlannerToday.Session>?, onOpenLesson: (String) -> Unit, onOpenPlan: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Surface(
        // Pixel / Material 3 Expressive: tonal surfaceContainer card, 24dp corners, no outline
        shape = RoundedCornerShape(24.dp),
        color = c.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Space.screen, vertical = Space.s)
            .testTag("konkur_today_card")
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("برنامه‌ی امروز", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                val list = sessions.orEmpty()
                if (list.isNotEmpty()) {
                    val done = list.count { it.status == "done" }
                    Surface(shape = CircleShape, color = c.secondaryContainer) {
                        Text("${kpFa(done)} از ${kpFa(list.size)}", style = MaterialTheme.typography.labelLarge, color = c.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                    }
                }
            }
            Spacer(Modifier.padding(top = 6.dp))
            when {
                sessions == null -> Text("در حال خواندن برنامه…", color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                sessions.isEmpty() -> Text("امروز جلسه‌ای در برنامه نیست.", color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                else -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    sessions.take(6).forEach { s -> SessionRow(s, onOpenLesson) }
                    if (sessions.size > 6) Text("و ${kpFa(sessions.size - 6)} جلسه‌ی دیگر", color = c.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
            }
            androidx.compose.material3.FilledTonalButton(onClick = onOpenPlan, modifier = Modifier.align(Alignment.End).padding(top = 8.dp).testTag("konkur_today_open")) { Text("همه‌ی برنامه") }
        }
    }
}

@Composable
private fun SessionRow(s: PlannerToday.Session, onOpenLesson: (String) -> Unit) {
    val c = MaterialTheme.colorScheme
    val dot = when (s.status) {
        // tonal roles instead of fixed green / amber (they follow the seed colour, light and dark)
        "done" -> c.primary; "partial" -> c.tertiary; "missed" -> c.error; else -> c.outline
    }
    val state = when (s.status) {
        "done" -> "انجام شد"; "partial" -> "${kpFa(s.donePct)}٪"; "missed" -> "مانده"; else -> ""
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (s.hostLessonId != null) Modifier.clickable { s.hostLessonId?.let(onOpenLesson) } else Modifier)
            .padding(vertical = 2.dp)
    ) {
        Surface(shape = CircleShape, color = dot, modifier = Modifier.size(10.dp)) {}
        Spacer(Modifier.width(8.dp))
        Text(kpClock(s.start), style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
        Spacer(Modifier.width(8.dp))
        Text(s.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        if (state.isNotEmpty()) Text(state, style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant)
    }
}

private fun kpFa(n: Int): String = n.toString().map { if (it in '0'..'9') '۰' + (it - '0') else it }.joinToString("")
private fun kpClock(min: Int): String = kpFa(min / 60) + ":" + kpFa(min % 60).padStart(2, '۰')
