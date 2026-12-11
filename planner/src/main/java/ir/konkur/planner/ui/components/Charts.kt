package ir.konkur.planner.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import ir.konkur.planner.ui.components.PlannerText as Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.konkur.engine.Fa
import ir.konkur.planner.ui.theme.LocalK
import androidx.compose.ui.graphics.lerp
import ir.konkur.planner.ui.theme.ink
import ir.konkur.planner.ui.theme.inkOnTint
import ir.konkur.planner.ui.theme.fill

data class Series(val name: String, val color: Color, val values: List<Float>)

@Composable
fun Legend(items: List<Pair<String, Color>>) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        items.forEach { (n, c) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(c)); Spacer(Modifier.width(6.dp))
                Text(n, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/**
 * Grouped (or stacked) bar chart drawn with Canvas. Item 0 is drawn on the RIGHT (RTL reading order).
 * [format] formats axis values (Persian digits).
 */
@Composable
fun BarChart(
    labels: List<String>, series: List<Series>, modifier: Modifier = Modifier, height: Dp = 190.dp, stacked: Boolean = false,
    highlight: Int = -1, format: (Float) -> String = { Fa.digits(it.toInt()) }
) {
    val tm = rememberTextMeasurer()
    val anim = remember(labels, series) { Animatable(0f) }
    LaunchedEffect(labels, series) { anim.animateTo(1f, tween(800, easing = FastOutSlowInEasing)) }
    val axis = MaterialTheme.colorScheme.onSurfaceVariant
    val grid = MaterialTheme.colorScheme.outlineVariant
    val hl = MaterialTheme.colorScheme.primary
    val style = MaterialTheme.typography.labelSmall.copy(color = axis)
    Column(modifier) {
        Canvas(Modifier.fillMaxWidth().height(height)) {
            // v8b (audit crash 3): an empty search / no data → labels[0] threw IndexOutOfBounds; draw nothing instead
            if (labels.isEmpty() || size.width < 60f || size.height < 30f) return@Canvas
            val n = labels.size
            val maxV = (if (stacked) (0 until n).maxOfOrNull { i -> series.sumOf { (it.values.getOrNull(i) ?: 0f).toDouble() }.toFloat() }
            else series.flatMap { it.values }.maxOrNull())?.coerceAtLeast(1f) ?: 1f
            val nice = niceMax(maxV)
            val left = 0f; val axisW = 40.dp.toPx(); val bottomH = 22.dp.toPx()
            val chartW = size.width - axisW; val chartH = size.height - bottomH
            // gridlines + axis labels (axis on the right side for RTL)
            for (g in 0..4) {
                val y = chartH - chartH * g / 4f
                drawLine(grid, Offset(left, y), Offset(chartW, y), 1f)
                val t = tm.measure(format(nice * g / 4f), style)
                drawText(t, topLeft = Offset(chartW + 6.dp.toPx(), y - t.size.height / 2f))
            }
            val slot = chartW / n
            for (i in 0 until n) {
                val xSlot = chartW - (i + 1) * slot   // RTL
                if (i == highlight) drawRoundRect(hl.copy(alpha = 0.08f), Offset(xSlot, 0f), Size(slot, chartH), CornerRadius(12f))
                if (stacked) {
                    var acc = 0f
                    val bw = slot * 0.5f
                    series.forEach { s ->
                        val v = (s.values.getOrNull(i) ?: 0f) * anim.value
                        val h = chartH * v / nice
                        drawRoundRect(s.color, Offset(xSlot + (slot - bw) / 2, chartH - acc - h), Size(bw, h), CornerRadius(6f))
                        acc += h
                    }
                } else {
                    val groupW = slot * 0.72f
                    val bw = groupW / series.size.coerceAtLeast(1)
                    series.forEachIndexed { si, s ->
                        val v = (s.values.getOrNull(i) ?: 0f) * anim.value
                        val h = (chartH * v / nice).coerceAtLeast(if (v > 0) 3f else 0f)
                        // first series at the right inside the group
                        val x = xSlot + (slot - groupW) / 2 + (series.size - 1 - si) * bw
                        drawRoundRect(Brush.verticalGradient(listOf(s.color, s.color.copy(alpha = 0.65f)), startY = chartH - h, endY = chartH),
                            Offset(x + bw * 0.1f, chartH - h), Size(bw * 0.8f, h), CornerRadius(bw * 0.3f))
                    }
                }
                val t = tm.measure(labels[i], style.copy(color = if (i == highlight) hl else axis))
                if (n <= 14 || i % 2 == 0) drawText(t, topLeft = Offset(xSlot + slot / 2 - t.size.width / 2f, chartH + 4.dp.toPx()))
            }
        }
        Spacer(Modifier.height(6.dp))
        Legend(series.map { it.name to it.color })
    }
}

private fun niceMax(v: Float): Float {
    val steps = listOf(1f, 2f, 2.5f, 5f, 10f)
    var mag = 1f
    while (mag * 10 < v) mag *= 10
    for (s in steps) if (s * mag >= v) return s * mag
    return 10 * mag
}

/** Smooth line chart with filled area; item 0 at the right. */
@Composable
fun LineChart(labels: List<String>, values: List<Float>, color: Color, modifier: Modifier = Modifier, height: Dp = 160.dp,
              format: (Float) -> String = { Fa.digits(it.toInt()) }) {
    val tm = rememberTextMeasurer()
    val anim = remember(values) { Animatable(0f) }
    LaunchedEffect(values) { anim.animateTo(1f, tween(900)) }
    val axis = MaterialTheme.colorScheme.onSurfaceVariant
    val grid = MaterialTheme.colorScheme.outlineVariant
    val style = MaterialTheme.typography.labelSmall.copy(color = axis)
    Canvas(modifier.fillMaxWidth().height(height)) {
        if (values.isEmpty()) return@Canvas
        val axisW = 40.dp.toPx(); val bottomH = 22.dp.toPx()
        val w = size.width - axisW; val h = size.height - bottomH
        val nice = niceMax(values.maxOrNull()?.coerceAtLeast(1f) ?: 1f)
        for (g in 0..4) {
            val y = h - h * g / 4f
            drawLine(grid, Offset(0f, y), Offset(w, y), 1f)
            val t = tm.measure(format(nice * g / 4f), style); drawText(t, topLeft = Offset(w + 6.dp.toPx(), y - t.size.height / 2f))
        }
        val n = values.size
        val step = if (n > 1) w / (n - 1) else w
        val pts = values.mapIndexed { i, v -> Offset(w - i * step, h - h * (v * anim.value) / nice) }
        val path = Path().apply {
            moveTo(pts[0].x, pts[0].y)
            for (i in 1 until pts.size) {
                val a = pts[i - 1]; val b = pts[i]
                cubicTo((a.x + b.x) / 2, a.y, (a.x + b.x) / 2, b.y, b.x, b.y)
            }
        }
        val fill = Path().apply { addPath(path); lineTo(pts.last().x, h); lineTo(pts[0].x, h); close() }
        drawPath(fill, Brush.verticalGradient(listOf(color.copy(alpha = 0.35f), Color.Transparent), 0f, h))
        drawPath(path, color, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
        pts.forEachIndexed { i, p ->
            drawCircle(color, 3.5.dp.toPx(), p)
            if (n <= 14 || i % 3 == 0) {
                val t = tm.measure(labels.getOrElse(i) { "" }, style)
                drawText(t, topLeft = Offset(p.x - t.size.width / 2f, h + 4.dp.toPx()))
            }
        }
    }
}

/** Horizontal percentage bar (for per-subject accuracy / progress). */
@Composable
fun HBar(label: String, fraction: Float, valueText: String, color: Color, modifier: Modifier = Modifier) {
    val anim by animateFloatAsState(fraction.coerceIn(0f, 1f), tween(800), label = "hb")
    Column(modifier.fillMaxWidth().padding(vertical = 5.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(color)); Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), maxLines = 1)
            Text(valueText, style = MaterialTheme.typography.labelLarge, color = color.ink())
        }
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(5.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest)) {
            Box(Modifier.fillMaxWidth(anim).fillMaxHeight().clip(RoundedCornerShape(5.dp))
                .background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.7f), color))))
        }
    }
}

/** Big number tile. */
@Composable
fun StatTile(title: String, value: String, sub: String? = null, color: Color = MaterialTheme.colorScheme.primary, modifier: Modifier = Modifier) {
    val k = LocalK.current
    Column(modifier.clip(RoundedCornerShape(22.dp)).background(color.copy(alpha = 0.10f)).padding(14.dp)) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        // v6: no truncation («از ۱ س»): values and sub-lines shrink to fit instead of being cut
        AutoText(value, style = MaterialTheme.typography.headlineSmall, color = color.ink(), minScale = 0.5f)
        if (sub != null) AutoText(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, minScale = 0.6f)
    }
}

/** Animated donut: [parts] (value, colour) clockwise from the top, with a centre label. */
@Composable
fun DonutChart(parts: List<Pair<Float, Color>>, modifier: Modifier = Modifier, size: Dp = 150.dp, stroke: Dp = 18.dp,
               center: @Composable BoxScope.() -> Unit = {}) {
    val anim = remember(parts) { Animatable(0f) }
    LaunchedEffect(parts) { anim.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val sw = stroke.toPx()
            val tl = Offset(sw / 2, sw / 2); val sz = Size(this.size.width - sw, this.size.height - sw)
            drawArc(track, 0f, 360f, false, tl, sz, style = androidx.compose.ui.graphics.drawscope.Stroke(sw))
            val total = parts.sumOf { it.first.toDouble() }.toFloat().coerceAtLeast(0.0001f)
            var start = -90f
            parts.forEach { (v, c) ->
                val sweep = 360f * v / total * anim.value
                if (sweep > 0.5f) drawArc(c, start + 1f, (sweep - 2f).coerceAtLeast(0.5f), false, tl, sz,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(sw, cap = StrokeCap.Round))
                start += sweep
            }
        }
        center()
    }
}

/** Thin two-colour progress bar (done vs remaining) used in lists. */
@Composable
fun SplitBar(done: Float, color: Color, modifier: Modifier = Modifier, height: Dp = 8.dp) {
    val anim by androidx.compose.animation.core.animateFloatAsState(done.coerceIn(0f, 1f), tween(700), label = "sb")
    Box(modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(height)).background(MaterialTheme.colorScheme.surfaceContainerHighest)) {
        Box(Modifier.fillMaxWidth(anim).fillMaxHeight().clip(RoundedCornerShape(height)).background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.75f), color))))
    }
}
