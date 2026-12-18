package com.example.ui.learn

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.figures.MathModel
import com.example.data.figures.MathModelFigure
import com.example.data.figures.MathModelKind
import com.example.data.figures.MathModelRegistry
import com.example.data.figures.MmFrac
import com.example.data.figures.mmFa
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * «مدل‌های شکل آموزشی» ریاضی زیر نمودار یک گام (داده: [MathModelRegistry]).
 * ایستا (بدون هیچ حرکت)، رنگ از تم (روشن/تیره)، متن‌ها ≥ ۱۴sp، دکمه‌های انتخاب مدل با D-pad هم انتخاب می‌شوند.
 */
@Composable
fun MathModelsAt(lessonId: String, afterStep: Int) {
    val figs = remember(lessonId, afterStep) { MathModelRegistry.forStep(lessonId, afterStep) }
    figs.forEach { f ->
        Spacer(Modifier.height(16.dp))
        MathModelCard(f)
    }
}

/** متن دارای حرف (فارسی یا لاتین) راست‌به‌چپ/محتوایی؛ عدد و عبارت عددی (۳/۴، −۵، ۲٫۵) چپ‌به‌راست. */
private fun hasLetters(s: String): Boolean = s.any { it.isLetter() }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MathModelCard(figure: MathModelFigure, initialIndex: Int = 0, modifier: Modifier = Modifier) {
    com.example.ui.calm.reading.ProvideFigureFont { MathModelCardBody(figure, initialIndex, modifier) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MathModelCardBody(figure: MathModelFigure, initialIndex: Int, modifier: Modifier) {
    val cs = MaterialTheme.colorScheme
    var selected by rememberSaveable(figure.id) { mutableIntStateOf(initialIndex.coerceIn(0, figure.models.lastIndex)) }
    val model = figure.models[selected.coerceIn(0, figure.models.lastIndex)]
    Surface(
        modifier = modifier.fillMaxWidth().testTag("mm_card_${figure.id}"),
        shape = RoundedCornerShape(20.dp),
        color = cs.surfaceContainerLow,
        border = BorderStroke(1.dp, cs.outlineVariant)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                "شکل این مثال",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                color = cs.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                remember(figure.title) { com.example.ui.components.BidiFormatter.formatMixedPersianText(figure.title) },
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                color = cs.onSurface,
                fontWeight = FontWeight.Bold
            )
            if (figure.models.size > 1) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    figure.models.forEachIndexed { i, m ->
                        val on = i == selected
                        val shape = RoundedCornerShape(50)
                        Text(
                            com.example.ui.components.BidiFormatter.formatMixedPersianText(m.label),
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                            color = if (on) cs.onPrimary else cs.onSurface,
                            fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .clip(shape)
                                .background(if (on) cs.primary else cs.surface)
                                .border(if (on) 2.dp else 1.5.dp, if (on) cs.primary else cs.outline, shape)
                                .selectable(selected = on, role = Role.Tab) { selected = i }
                                .padding(horizontal = 14.dp, vertical = 11.dp)
                                .testTag("mm_chip_${figure.id}_$i")
                        )
                    }
                }
            }
            MathModelCanvas(model, Modifier.testTag("mm_canvas_${figure.id}"))
        }
    }
}

/** رنگ‌های شکل از تم. */
private class MmColors(val ink: Color, val muted: Color, val a: Color, val b: Color, val c: Color, val paper: Color, val faint: Color)

@Composable
fun MathModelCanvas(model: MathModel, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val colors = MmColors(
        ink = cs.onSurface, muted = cs.onSurfaceVariant, a = cs.primary, b = cs.tertiary, c = cs.secondary,
        paper = cs.surface, faint = cs.outlineVariant
    )
    val tm = rememberTextMeasurer()
    val base = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, color = cs.onSurface)
    val bold = base.copy(fontWeight = FontWeight.Bold)
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val w = maxWidth
        val h = heightFor(model, w)
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(h)
                .semantics { contentDescription = "شکل: " + model.label + ". " + model.describe() }
        ) {
            val d = MmDraw(this, tm, base, bold, colors)
            when (model) {
                is MathModel.Beads -> d.beads(model)
                is MathModel.NumberLine -> d.numberLine(model)
                is MathModel.ArrayGrid -> d.array(model)
                is MathModel.AreaGrid -> d.area(model)
                is MathModel.EqualGroups -> d.groups(model)
                is MathModel.Fractions -> d.fractions(model)
                is MathModel.FractionArea -> d.fractionArea(model)
                is MathModel.BaseTen -> d.baseTen(model)
                is MathModel.PlaceChart -> d.placeChart(model)
                is MathModel.Grid100 -> d.grid100(model)
                is MathModel.Tape -> d.tape(model)
            }
        }
    }
}

// ───────────── اندازه‌ها ─────────────

private const val LABEL_H = 28f // dp، جای یک سطر برچسب ۱۵sp

private fun beadSize(w: Float): Float = min(26f, (w - 12f) / 11.5f)

/** چیدمان ظرف‌ها: (ستون مهرهٔ هر ظرف، ردیف مهره، ظرف در هر ردیف، قطر مهره). */
private fun groupLayout(m: MathModel.EqualGroups, w: Float): IntArray {
    val c = ceil(sqrt(m.each.toDouble())).toInt().coerceAtLeast(1)
    val r = ceil(m.each / c.toDouble()).toInt()
    var bead = 18
    while (bead > 9) {
        val plateW = c * bead * 1.35f + 14f
        val per = ((w + 8f) / (plateW + 8f)).toInt()
        if (per >= min(m.groups, 3)) {
            val fit = per.coerceAtMost(m.groups).coerceAtLeast(1)
            val rows = ceil(m.groups / fit.toDouble()).toInt()
            // ردیف‌های هم‌اندازه (۴ ظرف: ۲ + ۲، نه ۳ + ۱)
            return intArrayOf(c, r, ceil(m.groups / rows.toDouble()).toInt(), bead)
        }
        bead--
    }
    return intArrayOf(c, r, max(1, min(m.groups, 2)), 9)
}

private fun baseTenUnit(m: MathModel.BaseTen, w: Float): Float {
    val need = m.numbers.maxOf { n ->
        n.hundreds * 11f + n.tens * 1.6f + ceil(n.ones / 5.0).toFloat() * 1.6f + 3f
    }
    return min(9f, (w - 8f) / need).coerceAtLeast(3f)
}

private fun fracWholes(f: MmFrac): Int = max(1, ceil(f.num / f.den.toDouble()).toInt())

private fun heightFor(m: MathModel, wDp: Dp): Dp {
    val w = wDp.value
    val h: Float = when (m) {
        is MathModel.Beads -> {
            val s = beadSize(w)
            val rows = ceil(m.total / 10.0).toInt()
            rows * s * 1.3f + 8f + LABEL_H + 8f
        }
        is MathModel.NumberLine -> 128f
        is MathModel.ArrayGrid -> {
            val s = min(30f, (w - 60f) / m.cols)
            LABEL_H + m.rows * s + (if (m.extra > 0) s + 12f + LABEL_H else 0f) + 12f
        }
        is MathModel.AreaGrid -> {
            val s = min(30f, (w - 60f) / m.cols)
            LABEL_H + m.rows * s + 16f
        }
        is MathModel.EqualGroups -> {
            val (c, r, per, bead) = groupLayout(m, w).let { listOf(it[0], it[1], it[2], it[3]) }
            val rowsOfPlates = ceil(m.groups / per.toDouble()).toInt()
            val plateH = r * bead * 1.35f + 14f
            rowsOfPlates * (plateH + LABEL_H + 8f) + (if (m.extra > 0) bead * 1.35f + 20f + LABEL_H else 0f) + 4f
        }
        is MathModel.Fractions -> when (m.style) {
            MathModelKind.CIRCLE -> {
                val totalCircles = m.items.sumOf { fracWholes(it) }
                val perRow = if (totalCircles <= 3 || w >= 380f) totalCircles.coerceAtMost(4) else 2
                val dia = min(96f, (w - 16f * perRow) / perRow)
                val rows = circleRows(m.items, perRow)
                rows * (dia + 10f + LABEL_H) + 4f
            }
            MathModelKind.BAR -> m.items.size * (36f + 12f) + 4f
            else -> m.items.size * (64f + LABEL_H) + 4f
        }
        is MathModel.FractionArea -> {
            val side = min(w - 80f, 220f)
            LABEL_H + side * 0.75f + LABEL_H + 16f
        }
        is MathModel.BaseTen -> {
            val u = baseTenUnit(m, w)
            m.numbers.size * (10f * u + LABEL_H + 14f) + 4f
        }
        is MathModel.PlaceChart -> LABEL_H + 6f + (3 * 22f + 12f) + 44f + 8f + LABEL_H + 10f
        is MathModel.Grid100 -> min(w - 16f, 240f) + LABEL_H + 16f
        is MathModel.Tape -> LABEL_H + 44f + LABEL_H + 16f
    }
    return h.dp
}

/** تعداد ردیف‌های دایره‌ها وقتی هر کسر بلوک جدا و بلوک‌ها در ردیف‌ها شکسته می‌شوند. */
private fun circleRows(items: List<MmFrac>, perRow: Int): Int {
    var rows = 1
    var used = 0
    items.forEach { f ->
        val n = fracWholes(f)
        if (used > 0 && used + n > perRow) { rows++; used = 0 }
        used += n
        while (used > perRow) { rows++; used -= perRow }
    }
    return rows
}

// ───────────── رسم ─────────────

private class MmDraw(
    val s: DrawScope,
    val tm: TextMeasurer,
    val base: TextStyle,
    val bold: TextStyle,
    val k: MmColors
) {
    val W = s.size.width
    val H = s.size.height
    fun dp(v: Float): Float = with(s) { v.dp.toPx() }

    fun text(t: String, center: Offset, strong: Boolean = false, color: Color = k.ink) {
        val st = (if (strong) bold else base).copy(
            color = color,
            textDirection = if (hasLetters(t)) TextDirection.Rtl else TextDirection.Ltr
        )
        val r = tm.measure(com.example.ui.calm.faDigits(t), st)
        s.drawText(r, topLeft = Offset(center.x - r.size.width / 2f, center.y - r.size.height / 2f))
    }

    fun textWidth(t: String): Float = tm.measure(com.example.ui.calm.faDigits(t), base.copy(textDirection = TextDirection.Ltr)).size.width.toFloat()

    fun cross(c: Offset, r: Float, color: Color) {
        s.drawLine(color, Offset(c.x - r, c.y - r), Offset(c.x + r, c.y + r), dp(2.5f), StrokeCap.Round)
        s.drawLine(color, Offset(c.x - r, c.y + r), Offset(c.x + r, c.y - r), dp(2.5f), StrokeCap.Round)
    }

    private fun palette(i: Int): Color = when (i % 3) { 0 -> k.a; 1 -> k.b; else -> k.c }

    // مهره‌ها: ردیف‌های ۱۰تایی (۵ + ۵)، از راست به چپ
    fun beads(m: MathModel.Beads) {
        val size = dp(beadSize(s.size.width / s.density))
        val step = size * 1.15f
        val gap = size * 0.6f
        val rowW = step * 10 + gap
        val x0 = W - (W - rowW) / 2f
        var idx = 0
        val removedFrom = m.total - m.removed
        m.groups.forEachIndexed { gi, g ->
            repeat(g) {
                val row = idx / 10
                val col = idx % 10
                val cx = x0 - col * step - (if (col >= 5) gap else 0f) - step / 2f
                val cy = dp(6f) + row * size * 1.3f + size / 2f
                val c = Offset(cx, cy)
                if (idx >= removedFrom) {
                    s.drawCircle(k.muted, size * 0.42f, c, style = Stroke(dp(2f)))
                    cross(c, size * 0.32f, k.ink)
                } else {
                    s.drawCircle(palette(gi), size * 0.42f, c)
                }
                idx++
            }
        }
        // راهنما: شمار هر گروه زیر مهره‌ها
        val rows = ceil(m.total / 10.0).toInt()
        val y = dp(6f) + rows * size * 1.3f + dp(8f) + dp(LABEL_H) / 2f
        val legend = buildList {
            // در تفریق، شمار مهره‌های رنگی مانده و شمار خط‌خورده‌ها جدا نوشته می‌شود
            m.groups.forEachIndexed { gi, g ->
                val shown = if (gi == m.groups.lastIndex) g - m.removed else g
                if (shown > 0) add(Triple(mmFa(shown), palette(gi), false))
            }
            if (m.removed > 0) add(Triple(mmFa(m.removed), k.ink, true))
        }
        val slot = min(W / legend.size, dp(90f))
        val startX = W / 2f + slot * legend.size / 2f
        legend.forEachIndexed { i, (label, color, crossed) ->
            val cx = startX - slot * i - slot / 2f
            val dot = Offset(cx + dp(16f), y)
            if (crossed) {
                s.drawCircle(k.muted, dp(8f), dot, style = Stroke(dp(2f)))
                cross(dot, dp(6f), k.ink)
            } else s.drawCircle(color, dp(8f), dot)
            text(label, Offset(cx - dp(8f), y), strong = true)
        }
    }

    fun numberLine(m: MathModel.NumberLine) {
        val margin = dp(18f)
        val n = m.to - m.from
        val unit = (W - 2 * margin) / n
        val y = H - dp(46f)
        fun x(v: Int): Float = margin + (v - m.from) * unit
        s.drawLine(k.ink, Offset(margin - dp(8f), y), Offset(W - margin + dp(8f), y), dp(2f), StrokeCap.Round)
        val maxLabelW = (m.from..m.to).maxOf { textWidth(mmFa(it)) }
        val labelAll = unit >= maxLabelW + dp(3f)
        val important = (m.stops + listOf(m.from, m.to, 0)).toSet()
        for (v in m.from..m.to) {
            val strong = v in important
            s.drawLine(k.ink, Offset(x(v), y - dp(if (strong) 8f else 5f)), Offset(x(v), y + dp(if (strong) 8f else 5f)), dp(1.6f))
            if (labelAll || v in important) {
                val isStop = v == m.start || v == m.end
                text(mmFa(v), Offset(x(v), y + dp(22f)), strong = isStop, color = if (isStop) k.ink else k.muted)
            }
        }
        // پرش‌ها
        val stops = m.stops
        val arcTop = dp(30f)
        m.jumps.forEachIndexed { i, j ->
            val x1 = x(stops[i]); val x2 = x(stops[i + 1])
            val color = if (j > 0) k.a else k.b
            val lift = min(y - arcTop, max(dp(26f), kotlin.math.abs(x2 - x1) * 0.45f))
            val p = Path().apply {
                moveTo(x1, y - dp(4f))
                quadraticTo((x1 + x2) / 2f, y - lift * 2f + dp(4f), x2, y - dp(4f))
            }
            s.drawPath(p, color, style = Stroke(dp(2.6f), cap = StrokeCap.Round))
            // سر پیکان
            val dir = if (x2 > x1) -1f else 1f
            s.drawLine(color, Offset(x2, y - dp(4f)), Offset(x2 + dir * dp(9f), y - dp(12f)), dp(2.6f), StrokeCap.Round)
            s.drawLine(color, Offset(x2, y - dp(4f)), Offset(x2 + dir * dp(2f), y - dp(15f)), dp(2.6f), StrokeCap.Round)
            val lbl = (if (j > 0) "+" else "−") + mmFa(kotlin.math.abs(j))
            text(lbl, Offset((x1 + x2) / 2f, y - lift - dp(14f)), strong = true, color = color)
        }
        s.drawCircle(k.b, dp(7f), Offset(x(m.start), y))
        s.drawCircle(k.paper, dp(3.5f), Offset(x(m.start), y))
        s.drawCircle(k.a, dp(7f), Offset(x(m.end), y))
    }

    fun array(m: MathModel.ArrayGrid) {
        val cell = dp(min(30f, (s.size.width / s.density - 60f) / m.cols))
        val gridW = cell * m.cols
        val left = (W - gridW) / 2f - dp(14f)
        val top = dp(LABEL_H)
        text(mmFa(m.cols), Offset(left + gridW / 2f, dp(LABEL_H) / 2f), strong = true, color = k.a)
        text(mmFa(m.rows), Offset(left + gridW + dp(22f), top + cell * m.rows / 2f), strong = true, color = k.a)
        s.drawLine(k.muted, Offset(left, dp(LABEL_H) - dp(3f)), Offset(left + gridW, dp(LABEL_H) - dp(3f)), dp(1.4f))
        s.drawLine(k.muted, Offset(left + gridW + dp(4f), top), Offset(left + gridW + dp(4f), top + cell * m.rows), dp(1.4f))
        for (r in 0 until m.rows) for (c in 0 until m.cols) {
            s.drawCircle(k.a, cell * 0.32f, Offset(left + gridW - c * cell - cell / 2f, top + r * cell + cell / 2f))
        }
        if (m.extra > 0) {
            val y = top + m.rows * cell + dp(12f) + cell / 2f
            for (i in 0 until m.extra) s.drawCircle(k.b, cell * 0.32f, Offset(left + gridW - i * cell - cell / 2f, y))
            text(mmFa(m.extra), Offset(left + gridW - m.extra * cell - dp(18f), y), strong = true, color = k.b)
        }
    }

    fun area(m: MathModel.AreaGrid) {
        val cell = dp(min(30f, (s.size.width / s.density - 60f) / m.cols))
        val gridW = cell * m.cols
        val left = (W - gridW) / 2f - dp(14f)
        val top = dp(LABEL_H)
        text(mmFa(m.cols), Offset(left + gridW / 2f, dp(LABEL_H) / 2f), strong = true, color = k.a)
        text(mmFa(m.rows), Offset(left + gridW + dp(22f), top + cell * m.rows / 2f), strong = true, color = k.a)
        s.drawRect(k.a.copy(alpha = 0.28f), Offset(left, top), Size(gridW, cell * m.rows))
        for (r in 0..m.rows) s.drawLine(k.ink, Offset(left, top + r * cell), Offset(left + gridW, top + r * cell), dp(1.3f))
        for (c in 0..m.cols) s.drawLine(k.ink, Offset(left + c * cell, top), Offset(left + c * cell, top + m.rows * cell), dp(1.3f))
    }

    fun groups(m: MathModel.EqualGroups) {
        val lay = groupLayout(m, s.size.width / s.density)
        val c = lay[0]; val r = lay[1]; val per = lay[2]
        val bead = dp(lay[3].toFloat())
        val plateW = c * bead * 1.35f + dp(14f)
        val plateH = r * bead * 1.35f + dp(14f)
        val gap = dp(8f)
        val rowW = per * plateW + (per - 1) * gap
        val right = W - (W - rowW) / 2f
        for (g in 0 until m.groups) {
            val row = g / per; val col = g % per
            val px = right - col * (plateW + gap) - plateW
            val py = row * (plateH + dp(LABEL_H) + dp(8f))
            s.drawRoundRect(k.faint.copy(alpha = 0.35f), Offset(px, py), Size(plateW, plateH), androidx.compose.ui.geometry.CornerRadius(dp(14f)))
            s.drawRoundRect(k.muted, Offset(px, py), Size(plateW, plateH), androidx.compose.ui.geometry.CornerRadius(dp(14f)), style = Stroke(dp(1.6f)))
            for (i in 0 until m.each) {
                val bc = i % c; val br = i / c
                s.drawCircle(k.a, bead * 0.4f, Offset(px + plateW - dp(7f) - bc * bead * 1.35f - bead * 0.675f, py + dp(7f) + br * bead * 1.35f + bead * 0.675f))
            }
            text(mmFa(m.each), Offset(px + plateW / 2f, py + plateH + dp(LABEL_H) / 2f + dp(2f)), strong = true)
        }
        if (m.extra > 0) {
            val rowsOfPlates = ceil(m.groups / per.toDouble()).toInt()
            val y0 = rowsOfPlates * (plateH + dp(LABEL_H) + dp(8f)) + dp(6f)
            val boxW = m.extra * bead * 1.35f + dp(14f)
            val bx = right - boxW
            s.drawRoundRect(k.b, Offset(bx, y0), Size(boxW, bead * 1.35f + dp(10f)), androidx.compose.ui.geometry.CornerRadius(dp(10f)), style = Stroke(dp(1.6f)))
            for (i in 0 until m.extra) s.drawCircle(k.b, bead * 0.4f, Offset(right - dp(7f) - i * bead * 1.35f - bead * 0.675f, y0 + dp(5f) + bead * 0.675f))
            text(mmFa(m.extra), Offset(bx + boxW / 2f, y0 + bead * 1.35f + dp(10f) + dp(LABEL_H) / 2f), strong = true, color = k.b)
        }
    }

    fun fractions(m: MathModel.Fractions) {
        when (m.style) {
            MathModelKind.CIRCLE -> fracCircles(m.items)
            MathModelKind.BAR -> fracBars(m.items)
            else -> fracLines(m.items)
        }
    }

    private fun pie(center: Offset, radius: Float, den: Int, filled: Int, color: Color) {
        val sweep = 360f / den
        for (i in 0 until den) {
            if (i < filled) s.drawArc(color, -90f + i * sweep, sweep, true, Offset(center.x - radius, center.y - radius), Size(radius * 2, radius * 2))
        }
        s.drawCircle(k.ink, radius, center, style = Stroke(dp(2f)))
        if (den > 1) for (i in 0 until den) {
            val a = Math.toRadians((-90f + i * sweep).toDouble())
            s.drawLine(k.ink, center, Offset(center.x + radius * kotlin.math.cos(a).toFloat(), center.y + radius * kotlin.math.sin(a).toFloat()), dp(1.6f))
        }
    }

    private fun fracCircles(items: List<MmFrac>) {
        val wDp = s.size.width / s.density
        val totalCircles = items.sumOf { fracWholes(it) }
        val perRow = if (totalCircles <= 3 || wDp >= 380f) totalCircles.coerceAtMost(4) else 2
        val dia = dp(min(96f, (wDp - 16f * perRow) / perRow))
        val slot = dia + dp(16f)
        var row = 0
        var used = 0
        // ردیف‌ها از راست به چپ؛ هر کسر بلوک جدا با برچسب زیرش
        items.forEachIndexed { idx, f ->
            val n = fracWholes(f)
            if (used > 0 && used + n > perRow) { row++; used = 0 }
            val color = palette(idx)
            var remaining = f.num
            var firstX = 0f; var lastX = 0f; var labelRow = row
            for (w in 0 until n) {
                if (used >= perRow) { row++; used = 0 }
                val rowCount = perRow
                val rowW = rowCount * slot
                val cx = W - (W - rowW) / 2f - used * slot - slot / 2f
                val cy = row * (dia + dp(10f) + dp(LABEL_H)) + dp(4f) + dia / 2f
                val fill = min(remaining, f.den)
                pie(Offset(cx, cy), dia / 2f, f.den, fill, color)
                remaining -= fill
                if (w == 0) firstX = cx
                lastX = cx
                labelRow = row
                used++
            }
            val ly = labelRow * (dia + dp(10f) + dp(LABEL_H)) + dp(4f) + dia + dp(6f) + dp(LABEL_H) / 2f
            text(f.text, Offset((firstX + lastX) / 2f, ly), strong = true, color = k.ink)
        }
    }

    private fun fracBars(items: List<MmFrac>) {
        val labelW = items.maxOf { textWidth(it.text) } + dp(16f)
        val maxW = items.maxOf { fracWholes(it) }
        val area = W - labelW - dp(8f)
        val wholeGap = dp(6f)
        val wholeW = (area - (maxW - 1) * wholeGap) / maxW
        items.forEachIndexed { i, f ->
            val top = i * dp(48f) + dp(4f)
            val color = palette(i)
            text(f.text, Offset(W - labelW / 2f, top + dp(18f)), strong = true)
            var remaining = f.num
            for (wI in 0 until fracWholes(f)) {
                val right = W - labelW - dp(4f) - wI * (wholeW + wholeGap)
                val partW = wholeW / f.den
                for (p in 0 until f.den) {
                    val x = right - (p + 1) * partW
                    if (p < remaining) s.drawRect(color, Offset(x, top), Size(partW, dp(36f)))
                }
                s.drawRect(k.ink, Offset(right - wholeW, top), Size(wholeW, dp(36f)), style = Stroke(dp(2f)))
                for (p in 1 until f.den) {
                    val x = right - p * partW
                    s.drawLine(k.ink, Offset(x, top), Offset(x, top + dp(36f)), dp(1.5f))
                }
                remaining -= min(remaining, f.den)
            }
        }
    }

    private fun fracLines(items: List<MmFrac>) {
        val wholes = items.maxOf { fracWholes(it) }
        val margin = dp(22f)
        val unit = (W - 2 * margin) / wholes
        items.forEachIndexed { i, f ->
            val top = i * (dp(64f) + dp(LABEL_H))
            val y = top + dp(40f)
            val color = palette(i)
            s.drawLine(k.ink, Offset(margin - dp(6f), y), Offset(W - margin + dp(6f), y), dp(2f), StrokeCap.Round)
            for (t in 0..wholes * f.den) {
                val x = margin + unit * t / f.den
                val whole = t % f.den == 0
                s.drawLine(k.ink, Offset(x, y - dp(if (whole) 9f else 5f)), Offset(x, y + dp(if (whole) 9f else 5f)), dp(if (whole) 2f else 1.4f))
                if (whole) text(mmFa(t / f.den), Offset(x, y + dp(22f)), color = k.muted)
            }
            val px = margin + unit * f.num / f.den
            s.drawLine(color, Offset(margin, y), Offset(px, y), dp(5f), StrokeCap.Round)
            s.drawCircle(color, dp(7f), Offset(px, y))
            val tw = textWidth(f.text)
            val lx = px.coerceIn(tw / 2f + dp(2f), W - tw / 2f - dp(2f))
            text(f.text, Offset(lx, y - dp(22f)), strong = true, color = k.ink)
        }
    }

    fun fractionArea(m: MathModel.FractionArea) {
        val side = dp(min(s.size.width / s.density - 80f, 220f))
        val rectW = side
        val rectH = side * 0.75f
        val left = (W - rectW) / 2f
        val top = dp(LABEL_H)
        val cw = rectW / m.b.den
        val rh = rectH / m.a.den
        // ستون‌های کسر دوم (از راست)، ردیف‌های کسر اول (از بالا)
        for (c in 0 until m.b.num) s.drawRect(k.b.copy(alpha = 0.35f), Offset(left + rectW - (c + 1) * cw, top), Size(cw, rectH))
        for (r in 0 until m.a.num) s.drawRect(k.a.copy(alpha = 0.30f), Offset(left, top + r * rh), Size(rectW, rh))
        for (r in 0 until m.a.num) for (c in 0 until m.b.num)
            s.drawRect(k.a.copy(alpha = 0.85f), Offset(left + rectW - (c + 1) * cw, top + r * rh), Size(cw, rh))
        for (c in 0..m.b.den) s.drawLine(k.ink, Offset(left + c * cw, top), Offset(left + c * cw, top + rectH), dp(1.5f))
        for (r in 0..m.a.den) s.drawLine(k.ink, Offset(left, top + r * rh), Offset(left + rectW, top + r * rh), dp(1.5f))
        text(m.b.text, Offset(left + rectW - m.b.num * cw / 2f, dp(LABEL_H) / 2f), strong = true, color = k.b)
        val tw = textWidth(m.a.text)
        text(m.a.text, Offset(left + rectW + tw / 2f + dp(10f), top + m.a.num * rh / 2f), strong = true, color = k.a)
        text(m.result.text, Offset(W / 2f, top + rectH + dp(LABEL_H) / 2f + dp(6f)), strong = true)
    }

    /** بلوک‌ها مثل نوشتن عدد: از چپ صدتایی، بعد ده‌تایی، سمت راست یکی (همان ترتیب درس). */
    fun baseTen(m: MathModel.BaseTen) {
        val u = dp(baseTenUnit(m, s.size.width / s.density))
        val rowH = 10f * u + dp(LABEL_H) + dp(14f)
        m.numbers.forEachIndexed { i, n ->
            val top = i * rowH + dp(4f)
            val total = n.hundreds * 11 * u + n.tens * 1.6f * u + 0.6f * u + ceil(n.ones / 5.0).toFloat() * 1.6f * u
            val x0 = ((W - total) / 2f).coerceAtLeast(dp(4f))
            var x = x0
            repeat(n.hundreds) {
                s.drawRect(k.a.copy(alpha = 0.85f), Offset(x, top), Size(10 * u, 10 * u))
                for (g in 0..10) {
                    s.drawLine(k.paper, Offset(x + g * u, top), Offset(x + g * u, top + 10 * u), dp(0.8f))
                    s.drawLine(k.paper, Offset(x, top + g * u), Offset(x + 10 * u, top + g * u), dp(0.8f))
                }
                s.drawRect(k.ink, Offset(x, top), Size(10 * u, 10 * u), style = Stroke(dp(1.4f)))
                x += 11 * u
            }
            repeat(n.tens) {
                s.drawRect(k.b.copy(alpha = 0.9f), Offset(x, top), Size(u, 10 * u))
                for (g in 1 until 10) s.drawLine(k.paper, Offset(x, top + g * u), Offset(x + u, top + g * u), dp(0.8f))
                s.drawRect(k.ink, Offset(x, top), Size(u, 10 * u), style = Stroke(dp(1.2f)))
                x += u * 1.6f
            }
            x += u * 0.6f
            for (o in 0 until n.ones) {
                val col = o / 5; val r = o % 5
                val l = x + col * u * 1.6f
                val t = top + 10 * u - (r + 1) * u * 1.6f + u * 0.6f
                s.drawRect(k.c, Offset(l, t), Size(u, u))
                s.drawRect(k.ink, Offset(l, t), Size(u, u), style = Stroke(dp(1f)))
            }
            val right = x + ceil(n.ones / 5.0).toFloat() * u * 1.6f
            val tw = textWidth(n.caption)
            val cx = ((x0 + right) / 2f).coerceIn(tw / 2f + dp(2f), W - tw / 2f - dp(2f))
            text(n.caption, Offset(cx, top + 10 * u + dp(8f) + dp(LABEL_H) / 2f), strong = true)
        }
    }

    fun placeChart(m: MathModel.PlaceChart) {
        val heads = listOf("صدتایی", "ده‌تایی", "یکی")
        val digits = listOf(m.number.hundreds, m.number.tens, m.number.ones)
        val colors = listOf(k.a, k.b, k.c)
        val colW = (W - dp(8f)) / 3f
        val bodyTop = dp(LABEL_H) + dp(6f)
        val bodyH = 3 * dp(22f) + dp(12f)
        for (i in 0 until 3) {
            // ترتیب درس: از چپ صدتایی، وسط ده‌تایی، راست یکی
            val l = dp(4f) + i * colW
            text(heads[i], Offset(l + colW / 2f, dp(LABEL_H) / 2f), strong = true, color = colors[i])
            s.drawRect(k.ink, Offset(l, bodyTop), Size(colW, bodyH + dp(44f)), style = Stroke(dp(1.5f)))
            val n = digits[i]
            for (d in 0 until n) {
                val cx = l + colW / 2f + (d % 3 - 1) * dp(22f)
                val cy = bodyTop + dp(6f) + (d / 3) * dp(22f) + dp(11f)
                s.drawCircle(colors[i], dp(8f), Offset(cx, cy))
            }
            s.drawLine(k.faint, Offset(l, bodyTop + bodyH), Offset(l + colW, bodyTop + bodyH), dp(1.2f))
            text(mmFa(n), Offset(l + colW / 2f, bodyTop + bodyH + dp(22f)), strong = true)
        }
        text(mmFa(m.number.value), Offset(W / 2f, bodyTop + bodyH + dp(44f) + dp(8f) + dp(LABEL_H) / 2f), strong = true)
    }

    fun grid100(m: MathModel.Grid100) {
        val side = dp(min(s.size.width / s.density - 16f, 240f))
        val cell = side / 10f
        val left = (W - side) / 2f
        val top = dp(4f)
        for (i in 0 until 100) {
            val r = i / 10; val c = i % 10
            val x = left + side - (c + 1) * cell
            val y = top + r * cell
            if (i < m.filled) s.drawRect(k.a, Offset(x, y), Size(cell, cell))
        }
        for (g in 0..10) {
            val wdt = if (g % 5 == 0) dp(1.8f) else dp(1f)
            s.drawLine(k.ink, Offset(left + g * cell, top), Offset(left + g * cell, top + side), wdt)
            s.drawLine(k.ink, Offset(left, top + g * cell), Offset(left + side, top + g * cell), wdt)
        }
        text(m.caption, Offset(W / 2f, top + side + dp(10f) + dp(LABEL_H) / 2f), strong = true)
    }

    fun tape(m: MathModel.Tape) {
        val parts = m.shares.sum()
        val margin = dp(6f)
        val boxW = (W - 2 * margin) / parts
        val top = dp(LABEL_H) + dp(4f)
        val h = dp(44f)
        // کل بالای نوار
        s.drawLine(k.muted, Offset(margin, top - dp(4f)), Offset(W - margin, top - dp(4f)), dp(1.4f))
        text(mmFa(m.total), Offset(W / 2f, dp(LABEL_H) / 2f), strong = true)
        var idx = 0
        val showUnit = boxW >= textWidth(mmFa(m.unit)) + dp(6f)
        m.shares.forEachIndexed { si, sh ->
            val color = if (m.highlight.isEmpty()) palette(si) else if (si in m.highlight) k.a else k.faint
            val startIdx = idx
            repeat(sh) {
                val x = W - margin - (idx + 1) * boxW
                s.drawRect(color.copy(alpha = if (m.highlight.isEmpty() || si in m.highlight) 0.55f else 0.35f), Offset(x, top), Size(boxW, h))
                s.drawRect(k.ink, Offset(x, top), Size(boxW, h), style = Stroke(dp(1.5f)))
                if (showUnit) text(mmFa(m.unit), Offset(x + boxW / 2f, top + h / 2f), strong = true)
                idx++
            }
            val xr = W - margin - startIdx * boxW
            val xl = W - margin - idx * boxW
            s.drawLine(k.ink, Offset(xl + dp(3f), top + h + dp(6f)), Offset(xr - dp(3f), top + h + dp(6f)), dp(2.4f), StrokeCap.Round)
            if (sh > 1) text(mmFa(sh * m.unit), Offset((xl + xr) / 2f, top + h + dp(8f) + dp(LABEL_H) / 2f), strong = true, color = k.ink)
        }
    }
}
