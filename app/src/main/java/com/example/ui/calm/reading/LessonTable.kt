package com.example.ui.calm.reading

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.components.BiDiText

/*
 * جدول درس با خط‌های شبکهٔ واقعی: همهٔ ستون‌ها هم‌عرض، همهٔ خانه‌های یک ردیف هم‌قد، هر متن دقیقاً
 * روبه‌روی جفتش. اگر ستون‌ها برای صفحهٔ باریک زیاد باشند، جدول افقی می‌لغزد (متن هرگز بریده نمی‌شود).
 * در جدول صرف، کنار «مفرد/مثنی/جمع» نشانهٔ یک/دو/چند نفر کشیده می‌شود.
 */

private val MIN_CELL: Dp = 92.dp

@Composable
fun LessonTable(model: LessonTableModel, accent: Color, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val grid = c.outlineVariant
    val shape = RoundedCornerShape(12.dp)
    BoxWithConstraints(modifier.fillMaxWidth().testTag("lesson_table")) {
        val natural = maxWidth / model.columns
        val cell = if (natural < MIN_CELL) MIN_CELL else natural
        val scroll = rememberScrollState()
        Column(
            Modifier
                .let { if (cell * model.columns > maxWidth) it.horizontalScroll(scroll) else it }
                .width(cell * model.columns)
                .clip(shape)
                .border(1.dp, grid, shape)
        ) {
            model.header?.let { h ->
                GridRow(h, cell, grid, header = true, accent = accent, conj = model.isConjugation,
                    bg = accent.copy(alpha = 0.12f))
            }
            model.rows.forEachIndexed { i, r ->
                if (i > 0 || model.header != null) Box(Modifier.width(cell * model.columns).height(1.dp).background(grid))
                GridRow(r, cell, grid, header = false, accent = accent, conj = model.isConjugation,
                    bg = if (i % 2 == 1) c.surfaceContainerLow else c.surface)
            }
        }
    }
}

@Composable
private fun GridRow(cells: List<String>, cell: Dp, grid: Color, header: Boolean, accent: Color, conj: Boolean, bg: Color) {
    Row(Modifier.height(IntrinsicSize.Min).background(bg)) {
        cells.forEachIndexed { j, text ->
            if (j > 0) Box(Modifier.width(1.dp).fillMaxHeight().background(grid))
            val num = if (conj) LessonTableModel.numberOf(text) else null
            Row(
                Modifier
                    .width(if (j > 0) cell - 1.dp else cell)
                    .fillMaxHeight()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .semantics { if (num != null) contentDescription = text + " (" + num.label + ")" },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (num != null) {
                    NumberPeopleIcon(num, accent)
                    Box(Modifier.width(6.dp))
                }
                BiDiText(
                    text = text,
                    style = if (header) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodyMedium,
                    fontWeight = if (header || num != null) FontWeight.Bold else null,
                    color = if (header) accent else MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f, fill = false),
                    isUnderlineEnabled = false,
                    isHighlighterEnabled = false
                )
            }
        }
    }
}

/** نشانهٔ شمار: مفرد = یک نفر، مثنی = دو نفر، جمع = سه نفر (سرِ دایره‌ای و شانهٔ گرد). */
@Composable
fun NumberPeopleIcon(n: GrammaticalNumber, color: Color, modifier: Modifier = Modifier) {
    val count = n.people
    Canvas(modifier.size(width = (10 + 8 * count).dp, height = 18.dp)) {
        val unit = size.height
        val step = 8.dp.toPx()
        val startX = size.width - 5.dp.toPx()
        for (k in 0 until count) {
            // RTL: نفر اول در راست
            val cx = startX - k * step
            val a = if (k == 0) 1f else 0.75f
            drawCircle(color.copy(alpha = a), radius = unit * 0.17f, center = Offset(cx, unit * 0.27f))
            drawRoundRect(
                color.copy(alpha = a),
                topLeft = Offset(cx - unit * 0.26f, unit * 0.52f),
                size = Size(unit * 0.52f, unit * 0.46f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(unit * 0.24f, unit * 0.24f)
            )
        }
    }
}
