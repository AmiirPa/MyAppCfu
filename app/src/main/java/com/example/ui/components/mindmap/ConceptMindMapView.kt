package com.example.ui.components.mindmap

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.ConceptMap

/*
 * نمای «نقشهٔ مفهومی» جمع‌وجور (ConceptMindMap1406): ≤۶ شاخه با برچسب کوتاه.
 *  • گوشی (عرض < ۶۰۰dp): شاخه‌ها بسته شروع می‌شوند؛ لمس شاخه بازش می‌کند.
 *  • لمس برگ: متن کامل همان برگ در کارت زیر نقشه.
 */

/** تبدیل نقشهٔ مفهومی به گره‌های درخت: روی گره فقط برچسب کوتاه رسم می‌شود، متن کامل در note. */
fun ConceptMap.toMindNode(rootColor: Long): MindNode = MindNode(
    title = rootLabel,
    colorArgb = rootColor,
    icon = MindNodeIcon.TARGET,
    note = rootDetail,
    children = branches.map { b ->
        MindNode(
            title = b.label,
            colorArgb = b.colorHex,
            icon = if (b.isMnemonic) MindNodeIcon.CODE else MindNodeIcon.STEP,
            note = b.detail,
            children = b.leaves.map { l -> MindNode(title = l.label, colorArgb = b.colorHex, icon = MindNodeIcon.LEAF, note = l.detail) }
        )
    }
)

/** کمینهٔ قلم گره‌های نقشهٔ مفهومی در مقیاس قلم ۱٫۰ (خوانا روی گوشی). */
const val READABLE_SP = 15f

@Composable
fun ConceptMindMapView(map: ConceptMap, rootColor: Long, accent: Color, modifier: Modifier = Modifier) {
    val tree = remember(map) { map.toMindNode(rootColor) }
    var selectedTitle by rememberSaveable(map.lessonId) { mutableStateOf("") }
    var selectedNote by rememberSaveable(map.lessonId) { mutableStateOf("") }
    BoxWithConstraints(modifier.fillMaxWidth().testTag("concept_mind_map")) {
        val phone = maxWidth < 600.dp
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (phone) "برای دیدن زیرشاخه‌ها روی هر شاخه بزن؛ برای متن کامل، روی برگ بزن." else "برای متن کامل هر برگ، رویش بزن.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            GraphicalMindMapTree(
                root = tree,
                accent = accent,
                tag = "concept_mind_map_tree",
                startExpanded = !phone,
                showControls = false,
                fontFloorSp = READABLE_SP,
                onTapLeaf = { leaf ->
                    selectedTitle = leaf.title
                    selectedNote = leaf.note.ifBlank { leaf.title }
                }
            )
            AnimatedVisibility(visible = selectedNote.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = accent.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth().testTag("concept_leaf_detail")
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(selectedTitle, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = accent)
                        Text(selectedNote, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        TextButton(onClick = { selectedTitle = ""; selectedNote = "" }) { Text("بستن") }
                    }
                }
            }
        }
    }
}

/** کلید «نقشهٔ خلاصه / جزئیات کامل». پیش‌فرض: خلاصه. */
@Composable
fun ConceptDetailToggle(fullDetail: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().testTag("concept_detail_toggle"), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = !fullDetail,
            onClick = { onChange(false) },
            label = { Text("نقشهٔ خلاصه") },
            modifier = Modifier.testTag("concept_mode_summary")
        )
        FilterChip(
            selected = fullDetail,
            onClick = { onChange(true) },
            label = { Text("جزئیات کامل") },
            modifier = Modifier.testTag("concept_mode_full")
        )
    }
}
