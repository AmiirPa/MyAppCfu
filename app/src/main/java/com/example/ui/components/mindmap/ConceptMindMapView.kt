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
import com.example.ui.components.BidiFormatter

/*
 * نمای «نقشهٔ مفهومی» جمع‌وجور (ConceptMindMap1406): ≤۶ شاخه با برچسب کوتاه.
 *  • گوشی (عرض < ۶۰۰dp): شاخه‌ها بسته شروع می‌شوند؛ لمس شاخه بازش می‌کند.
 *  • لمس برگ: متن کامل همان برگ در کارت زیر نقشه.
 */

private const val CM_LRI = '\u2066'
private const val CM_PDI = '\u2069'
private const val CM_RLM = '\u200F'

private fun isRtlLetter(c: Char): Boolean {
    if (!Character.isLetter(c)) return false
    val d = Character.getDirectionality(c)
    return d == Character.DIRECTIONALITY_RIGHT_TO_LEFT || d == Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC
}

/**
 * متن نقشهٔ مفهومی برای نمایش (فقط نمایش؛ داده دست نمی‌خورد): از همان [BidiFormatter.formatMixedPersianText] متن درس
 * می‌گذرد تا عبارت انگلیسی/فرمول در جزیرهٔ LRI…PDI و تقطیع عروضی («U U – U –») در جزیرهٔ راست‌به‌چپ خودش بماند و
 * رقم‌ها از تنظیم کاربر پیروی کنند. خطی که حرف فارسی دارد با RLM شروع می‌شود تا حتی وقتی با کلمهٔ انگلیسی شروع شده
 * («apple red غلط است…»، «What day is it today? یعنی…») پاراگراف راست‌به‌چپ و راست‌چین بماند.
 * [singleLine]: برچسب گره یک سطر می‌ماند (سطر اول گره پررنگ رسم می‌شود)؛ اگر فرمت‌گر «سرخط: عبارت انگلیسی» را دو سطر
 * کرده باشد، دوباره در یک سطر و با جزیرهٔ LTR برای بخش انگلیسی کنار هم می‌آیند.
 */
fun conceptMapDisplayText(raw: String, persianDigits: Boolean = BidiFormatter.usePersianDigits, singleLine: Boolean = true): String {
    if (raw.isBlank()) return raw
    val formatted = BidiFormatter.formatMixedPersianText(raw, persianDigits)
    val lines = formatted.lines().filter { it.isNotBlank() }
    if (lines.isEmpty()) return raw
    fun anchor(line: String): String =
        if (line.any(::isRtlLetter) && line.firstOrNull() != CM_RLM) "$CM_RLM$line" else line
    if (!singleLine) return lines.joinToString("\n") { anchor(it) }
    val rtl = raw.any(::isRtlLetter)
    val joined = if (lines.size == 1) lines[0].trim() else lines.joinToString(" ") { l ->
        val t = l.trim()
        if (!rtl || t.any(::isRtlLetter) || t.firstOrNull() == CM_LRI) t else "$CM_LRI$t$CM_PDI"
    }
    return anchor(joined)
}

/** تبدیل نقشهٔ مفهومی به گره‌های درخت: روی گره فقط برچسب کوتاه رسم می‌شود، متن کامل در note. */
fun ConceptMap.toMindNode(rootColor: Long, persianDigits: Boolean = BidiFormatter.usePersianDigits): MindNode = MindNode(
    title = conceptMapDisplayText(rootLabel, persianDigits),
    colorArgb = rootColor,
    icon = MindNodeIcon.TARGET,
    note = conceptMapDisplayText(rootDetail, persianDigits, singleLine = false),
    children = branches.map { b ->
        MindNode(
            title = conceptMapDisplayText(b.label, persianDigits),
            colorArgb = b.colorHex,
            icon = if (b.isMnemonic) MindNodeIcon.CODE else MindNodeIcon.STEP,
            note = conceptMapDisplayText(b.detail, persianDigits, singleLine = false),
            children = b.leaves.map { l ->
                MindNode(
                    title = conceptMapDisplayText(l.label, persianDigits),
                    colorArgb = b.colorHex,
                    icon = MindNodeIcon.LEAF,
                    note = conceptMapDisplayText(l.detail, persianDigits, singleLine = false)
                )
            }
        )
    }
)

/** کمینهٔ قلم گره‌های نقشهٔ مفهومی در مقیاس قلم ۱٫۰ (خوانا روی گوشی). */
const val READABLE_SP = 15f

@Composable
fun ConceptMindMapView(map: ConceptMap, rootColor: Long, accent: Color, modifier: Modifier = Modifier) {
    val persianDigits = BidiFormatter.usePersianDigits
    val tree = remember(map, persianDigits) { map.toMindNode(rootColor, persianDigits) }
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
        // «معلم ۲۸» chips: the selected one filled with the accent, the other tinted
        com.example.ui.m28.AppChip(
            selected = !fullDetail,
            onClick = { onChange(false) },
            label = { Text("نقشهٔ خلاصه") },
            modifier = Modifier.testTag("concept_mode_summary")
        )
        com.example.ui.m28.AppChip(
            selected = fullDetail,
            onClick = { onChange(true) },
            label = { Text("جزئیات کامل") },
            modifier = Modifier.testTag("concept_mode_full")
        )
    }
}
