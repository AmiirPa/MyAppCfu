package ir.konkur.planner.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import ir.konkur.planner.ui.components.PlannerText as Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import ir.konkur.engine.Portion
import ir.konkur.planner.data.NoteGuide
import ir.konkur.planner.ui.components.AutoText
import ir.konkur.planner.ui.components.IconBadge

/** v9 row 54: «چطور بنویسم» for this block (folded by default; one tap opens it) + the «دفتر روزانه» row */
@Composable
fun NoteGuideCard(ps: List<Portion>, modifier: Modifier = Modifier, startOpen: Boolean = false) {
    val card = remember(ps) { NoteGuide.forKinds(ps.map { it.kind }) } ?: return
    var open by remember { mutableStateOf(startOpen) }
    Surface(modifier.fillMaxWidth().animateContentSize(), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Column(Modifier.clip(RoundedCornerShape(16.dp)).clickable { open = !open }.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(Icons.Filled.EditNote, size = 30.dp)  // v9 row 57
                Spacer(Modifier.width(8.dp))
                AutoText(card.title, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                Icon(if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, if (open) "بستن" else "باز کردن")
            }
            if (open) {
                card.lines.forEach { l ->
                    Row(Modifier.padding(top = 6.dp)) {
                        Text("•", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(6.dp))
                        Text(l, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(Modifier.height(10.dp))
                AutoText(NoteGuide.DAILY.title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(NoteGuide.DAILY.lines.joinToString("  |  "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}
