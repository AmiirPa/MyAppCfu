package com.example.ui.calm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.calm.ds.Minimal
import com.example.ui.calm.ds.Space
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.reading.ArabicAwareText as Text
import ir.konkur.planner.bridge.PlannerToday

/**
 * برنامه‌ی امروز (متصل به ماژول برنامه‌ریز کنکور).
 */
@Composable
fun KonkurTodayCard(sessions: List<PlannerToday.Session>?, onOpenLesson: (String) -> Unit, onOpenPlan: () -> Unit, maxRows: Int = 6) {
    val c = MaterialTheme.colorScheme
    val isDark = c.background.red < 0.5f
    val m28 = m28Look()
    val planHue = com.example.ui.m28.IdentityBands[0]
    val inner: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (m28) {
                    com.example.ui.m28.ColorEmblem(com.example.ui.m28.AppIcons.Plan, planHue, 38.dp)
                    Spacer(Modifier.width(10.dp))
                }
                Text("برنامه‌ی امروز", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                val list = sessions.orEmpty()
                if (list.isNotEmpty()) {
                    val done = list.count { it.status == "done" }
                    Text("${kpFa(done)} از ${kpFa(list.size)}", style = MaterialTheme.typography.labelLarge, color = c.onSurfaceVariant)
                }
            }
            Spacer(Modifier.padding(top = 6.dp))
            when {
                sessions == null -> Text("در حال خواندن برنامه…", color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                sessions.isEmpty() -> Text("امروز جلسه‌ای در برنامه نیست.", color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                else -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    sessions.take(maxRows).forEach { s -> SessionRow(s, onOpenLesson) }
                    if (sessions.size > maxRows) Text("و ${kpFa(sessions.size - maxRows)} جلسه‌ی دیگر", color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                }
            }
            TextButton(onClick = onOpenPlan, modifier = Modifier.align(Alignment.End).testTag("konkur_today_open")) { Text("همه‌ی برنامه") }
    }
    if (m28) {
        // m28: «معلم ۲۸» card (plan hue wash + side bar) with the plan emblem
        M28CalmCard(
            Modifier.padding(horizontal = Space.screen, vertical = Space.s).testTag("konkur_today_card"),
            null, false, planHue, PaddingValues(Space.l), inner
        )
        return
    }
    Surface(
        shape = RoundedCornerShape(Minimal.card),
        color = if (isDark) c.surfaceContainerLow else c.surfaceContainerLowest,
        border = BorderStroke(hairline(), c.outlineVariant.copy(alpha = if (isDark) 0.7f else 0.8f)),
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Space.screen, vertical = Space.s)
            .testTag("konkur_today_card")
    ) {
        Column(Modifier.padding(Space.l), content = inner)
    }
}

@Composable
private fun SessionRow(s: PlannerToday.Session, onOpenLesson: (String) -> Unit) {
    val c = MaterialTheme.colorScheme
    val dot = when (s.status) {
        "done" -> Color(0xFF2E7D32); "partial" -> Color(0xFFF9A825); "missed" -> c.error; else -> c.outline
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
        Surface(shape = CircleShape, color = dot, modifier = Modifier.size(8.dp)) {}
        Spacer(Modifier.width(8.dp))
        Text(kpClock(s.start), style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
        Spacer(Modifier.width(8.dp))
        Text(s.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        if (state.isNotEmpty()) Text(state, style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant)
    }
}

private fun kpFa(n: Int): String = n.toString().map { if (it in '0'..'9') '۰' + (it - '0') else it }.joinToString("")
private fun kpClock(min: Int): String = kpFa(min / 60) + ":" + kpFa(min % 60).padStart(2, '۰')
