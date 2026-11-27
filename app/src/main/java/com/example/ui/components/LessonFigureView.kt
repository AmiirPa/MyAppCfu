package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.data.figures.LessonFigure
import com.example.data.figures.MiniSvg
import com.example.ui.theme.LocalAppThemeController

/** رنگ‌های نشانه‌ای شکل‌ها (accent/ink/muted/...) تا شکل در حالت روشن و تیره درست دیده شود. */
data class FigurePalette(
    val accent: Color,
    val ink: Color,
    val muted: Color,
    val soft: Color,
    val surface: Color,
    val onAccent: Color,
    val good: Color,
    val bad: Color,
    val warn: Color,
    val info: Color
)

@Composable
fun rememberFigurePalette(): FigurePalette {
    val cs = MaterialTheme.colorScheme
    return remember(cs) {
        val dark = cs.surface.luminanceApprox() < 0.5f
        FigurePalette(
            accent = cs.primary,
            ink = cs.onSurface,
            muted = cs.onSurfaceVariant,
            soft = cs.primary.copy(alpha = 0.14f),
            surface = cs.surfaceVariant,
            onAccent = cs.onPrimary,
            good = if (dark) Color(0xFF6EE7B7) else Color(0xFF047857),
            bad = if (dark) Color(0xFFFCA5A5) else Color(0xFFB91C1C),
            warn = if (dark) Color(0xFFFCD34D) else Color(0xFFB45309),
            info = if (dark) Color(0xFF93C5FD) else Color(0xFF1D4ED8)
        )
    }
}

private fun Color.luminanceApprox(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue

/** کارت کامل یک شکل درس: عنوان، شکل، توضیح و منبع. */
@Composable
fun LessonFigureCard(figure: LessonFigure, modifier: Modifier = Modifier) {
    val doc = remember(figure.svg) { runCatching { MiniSvg.parse(figure.svg) }.getOrNull() }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (figure.title.isNotBlank()) {
                Text(
                    figure.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (doc != null) {
                MiniSvgImage(doc, Modifier.fillMaxWidth())
            } else {
                Text("این شکل قابل نمایش نیست.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            if (figure.caption.isNotBlank()) {
                Text(figure.caption, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (figure.source.isNotBlank()) {
                Text("منبع: ${figure.source}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
            }
        }
    }
}

/** رسم یک سند MiniSvg با Compose Canvas؛ انیمیشن‌های SMIL ساده با ساعت قاب اجرا می‌شوند (در «کاهش حرکت» ثابت). */
@Composable
fun MiniSvgImage(doc: MiniSvg.Doc, modifier: Modifier = Modifier) {
    val palette = rememberFigurePalette()
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val reduceMotion = LocalAppThemeController.current.reduceMotionEnabled
    var timeSec by remember(doc) { mutableFloatStateOf(0f) }
    if (doc.hasAnimation && !reduceMotion) {
        LaunchedEffect(doc) {
            val start = withFrameNanos { it }
            while (true) {
                withFrameNanos { now -> timeSec = (now - start) / 1_000_000_000f }
            }
        }
    }
    val pathCache = remember(doc) { HashMap<String, Path>() }
    Canvas(modifier.aspectRatio(doc.width / doc.height)) {
        val t = if (doc.hasAnimation && reduceMotion) Float.POSITIVE_INFINITY else timeSec
        val s = size.width / doc.width
        withTransform({
            scale(s, s, pivot = Offset.Zero)
            translate(-doc.minX, -doc.minY)
        }) {
            val ctx = RenderCtx(palette, measurer, density, t, pathCache)
            drawChildren(doc.root, ctx, Inherited())
        }
    }
}

private class RenderCtx(
    val palette: FigurePalette,
    val measurer: TextMeasurer,
    val density: Density,
    val t: Float,
    val pathCache: HashMap<String, Path>
)

private data class Inherited(
    val fill: String = "ink",
    val stroke: String = "none",
    val strokeWidth: Float = 1f,
    val opacity: Float = 1f,
    val fillOpacity: Float = 1f,
    val strokeOpacity: Float = 1f,
    val fontSize: Float = 16f,
    val fontWeight: String = "normal",
    val textAnchor: String = "start",
    val dash: String? = null,
    val linecap: String = "butt",
    val linejoin: String = "miter"
)

private fun DrawScope.drawChildren(n: MiniSvg.Node, ctx: RenderCtx, inh: Inherited) {
    for (c in n.children) drawNode(c, ctx, inh)
}

/** مقدار لحظه‌ای یک ویژگی با درنظرگرفتن <animate>های فرزند. */
private fun animatedValue(n: MiniSvg.Node, name: String, base: Float, t: Float): Float {
    var v = base
    for (a in n.children) {
        if (a.tag != "animate" || a.attr("attributeName") != name) continue
        val values = a.attr("values")?.split(';')?.mapNotNull { MiniSvg.parseLength(it) }
            ?: listOfNotNull(a.attr("from")?.let { MiniSvg.parseLength(it) }, a.attr("to")?.let { MiniSvg.parseLength(it) })
        if (values.isEmpty()) continue
        v = sample(values, a, t, base)
    }
    return v
}

/** زمان‌بندی SMIL: begin، dur، repeatCount (indefinite یا عدد)، fill=freeze. */
private fun progress(a: MiniSvg.Node, t: Float): Float? {
    val begin = MiniSvg.parseDurationSec(a.attr("begin") ?: "0")
    val dur = MiniSvg.parseDurationSec(a.attr("dur")).coerceAtLeast(0.01f)
    val rc = a.attr("repeatCount")
    val repeats = if (rc == "indefinite") Float.POSITIVE_INFINITY else (rc?.toFloatOrNull() ?: 1f)
    val freeze = a.attr("fill") == "freeze"
    if (t.isInfinite()) return if (freeze || repeats.isInfinite()) 1f else null
    val local = t - begin
    if (local < 0f) return null
    val cycles = local / dur
    if (cycles >= repeats) return if (freeze) 1f else null
    return cycles - kotlin.math.floor(cycles)
}

private fun sample(values: List<Float>, a: MiniSvg.Node, t: Float, base: Float): Float {
    val p = progress(a, t) ?: return base
    if (values.size == 1) return values[0]
    val pos = p * (values.size - 1)
    val i = pos.toInt().coerceIn(0, values.size - 2)
    val f = pos - i
    return values[i] + (values[i + 1] - values[i]) * f
}

private fun parseColor(raw: String?, ctx: RenderCtx): Color? {
    val v = raw?.trim()?.lowercase() ?: return null
    val p = ctx.palette
    return when (v) {
        "none", "transparent" -> null
        "accent" -> p.accent
        "ink", "currentcolor", "black" -> p.ink
        "muted", "gray", "grey" -> p.muted
        "soft" -> p.soft
        "on-accent", "onaccent" -> p.onAccent
        "surface", "white" -> p.surface
        "good", "green" -> p.good
        "bad", "red" -> p.bad
        "warn", "orange", "yellow" -> p.warn
        "info", "blue" -> p.info
        else -> when {
            v.startsWith("#") -> hexColor(v.substring(1))
            v.startsWith("rgb") -> {
                val nums = v.substringAfter('(').substringBefore(')').split(',').mapNotNull { it.trim().toFloatOrNull() }
                if (nums.size >= 3) Color(nums[0] / 255f, nums[1] / 255f, nums[2] / 255f, nums.getOrElse(3) { 1f }) else p.ink
            }
            else -> p.ink
        }
    }
}

private fun hexColor(h: String): Color? = runCatching {
    when (h.length) {
        3 -> Color(h[0].digitToInt(16) * 17, h[1].digitToInt(16) * 17, h[2].digitToInt(16) * 17)
        6 -> Color(0xFF000000 or h.toLong(16))
        8 -> { // #rrggbbaa
            val rgb = h.substring(0, 6).toLong(16)
            val a = h.substring(6, 8).toLong(16)
            Color((a shl 24) or rgb)
        }
        else -> null
    }
}.getOrNull()

private fun inherit(n: MiniSvg.Node, inh: Inherited, t: Float): Inherited = inh.copy(
    fill = n.attr("fill") ?: inh.fill,
    stroke = n.attr("stroke") ?: inh.stroke,
    strokeWidth = animatedValue(n, "stroke-width", n.attr("stroke-width")?.let { MiniSvg.parseLength(it) } ?: inh.strokeWidth, t),
    opacity = inh.opacity * animatedValue(n, "opacity", n.attr("opacity")?.toFloatOrNull() ?: 1f, t).coerceIn(0f, 1f),
    fillOpacity = animatedValue(n, "fill-opacity", n.attr("fill-opacity")?.toFloatOrNull() ?: inh.fillOpacity, t),
    strokeOpacity = animatedValue(n, "stroke-opacity", n.attr("stroke-opacity")?.toFloatOrNull() ?: inh.strokeOpacity, t),
    fontSize = n.attr("font-size")?.let { MiniSvg.parseLength(it) } ?: inh.fontSize,
    fontWeight = n.attr("font-weight") ?: inh.fontWeight,
    textAnchor = n.attr("text-anchor") ?: inh.textAnchor,
    dash = n.attr("stroke-dasharray") ?: inh.dash,
    linecap = n.attr("stroke-linecap") ?: inh.linecap,
    linejoin = n.attr("stroke-linejoin") ?: inh.linejoin
)

/** transform="translate(..) rotate(..) scale(..)" به‌علاوهٔ animateTransform. */
private fun DrawScope.withNodeTransform(n: MiniSvg.Node, t: Float, block: DrawScope.() -> Unit) {
    val ops = ArrayList<Pair<String, List<Float>>>()
    n.attr("transform")?.let { tr ->
        Regex("(translate|rotate|scale)\\s*\\(([^)]*)\\)").findAll(tr).forEach { m ->
            ops.add(m.groupValues[1] to MiniSvg.parseNumberList(m.groupValues[2]))
        }
    }
    for (a in n.children) {
        if (a.tag != "animateTransform") continue
        val type = a.attr("type") ?: "translate"
        val frames = a.attr("values")?.split(';')?.map { MiniSvg.parseNumberList(it) }
            ?: listOf(MiniSvg.parseNumberList(a.attr("from")), MiniSvg.parseNumberList(a.attr("to")))
        val p = progress(a, t) ?: continue
        if (frames.isEmpty() || frames.any { it.isEmpty() }) continue
        val vals = if (frames.size == 1) frames[0] else {
            val pos = p * (frames.size - 1)
            val i = pos.toInt().coerceIn(0, frames.size - 2)
            val f = pos - i
            val a0 = frames[i]; val a1 = frames[i + 1]
            List(maxOf(a0.size, a1.size)) { k ->
                val x0 = a0.getOrElse(k) { a0.last() }; val x1 = a1.getOrElse(k) { a1.last() }
                x0 + (x1 - x0) * f
            }
        }
        ops.add(type to vals)
    }
    if (ops.isEmpty()) { block(); return }
    applyOps(ops, 0, block)
}

private fun DrawScope.applyOps(ops: List<Pair<String, List<Float>>>, k: Int, block: DrawScope.() -> Unit) {
    if (k >= ops.size) { block(); return }
    val (type, v) = ops[k]
    when (type) {
        "translate" -> translate(v.getOrElse(0) { 0f }, v.getOrElse(1) { 0f }) { applyOps(ops, k + 1, block) }
        "rotate" -> rotate(v.getOrElse(0) { 0f }, pivot = Offset(v.getOrElse(1) { 0f }, v.getOrElse(2) { 0f })) { applyOps(ops, k + 1, block) }
        "scale" -> {
            val sx = v.getOrElse(0) { 1f }; val sy = v.getOrElse(1) { sx }
            scale(sx, sy, pivot = Offset.Zero) { applyOps(ops, k + 1, block) }
        }
        else -> applyOps(ops, k + 1, block)
    }
}

private fun DrawScope.drawNode(n: MiniSvg.Node, ctx: RenderCtx, parent: Inherited) {
    when (n.tag) {
        "animate", "animateTransform", "title", "desc" -> return
    }
    if (n.attr("display") == "none" || n.attr("visibility") == "hidden") return
    val inh = inherit(n, parent, ctx.t)
    if (inh.opacity <= 0.001f) return
    withNodeTransform(n, ctx.t) {
        when (n.tag) {
            "g", "svg" -> drawChildren(n, ctx, inh)
            "rect" -> {
                val x = animatedValue(n, "x", n.num("x"), ctx.t)
                val y = animatedValue(n, "y", n.num("y"), ctx.t)
                val w = animatedValue(n, "width", n.num("width"), ctx.t)
                val h = animatedValue(n, "height", n.num("height"), ctx.t)
                val rx = animatedValue(n, "rx", n.attr("rx")?.let { MiniSvg.parseLength(it) } ?: n.num("ry"), ctx.t)
                if (w > 0f && h > 0f) {
                    val path = Path().apply {
                        if (rx > 0f) addRoundRect(androidx.compose.ui.geometry.RoundRect(x, y, x + w, y + h, rx, rx))
                        else addRect(androidx.compose.ui.geometry.Rect(x, y, x + w, y + h))
                    }
                    paint(path, inh, ctx)
                }
            }
            "circle" -> {
                val r = animatedValue(n, "r", n.num("r"), ctx.t)
                val cx = animatedValue(n, "cx", n.num("cx"), ctx.t)
                val cy = animatedValue(n, "cy", n.num("cy"), ctx.t)
                if (r > 0f) paint(Path().apply { addOval(androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r)) }, inh, ctx)
            }
            "ellipse" -> {
                val rx = animatedValue(n, "rx", n.num("rx"), ctx.t)
                val ry = animatedValue(n, "ry", n.num("ry"), ctx.t)
                val cx = animatedValue(n, "cx", n.num("cx"), ctx.t)
                val cy = animatedValue(n, "cy", n.num("cy"), ctx.t)
                if (rx > 0f && ry > 0f) paint(Path().apply { addOval(androidx.compose.ui.geometry.Rect(cx - rx, cy - ry, cx + rx, cy + ry)) }, inh, ctx)
            }
            "line" -> {
                val p = Path().apply {
                    moveTo(animatedValue(n, "x1", n.num("x1"), ctx.t), animatedValue(n, "y1", n.num("y1"), ctx.t))
                    lineTo(animatedValue(n, "x2", n.num("x2"), ctx.t), animatedValue(n, "y2", n.num("y2"), ctx.t))
                }
                paint(p, inh.copy(fill = "none"), ctx, n)
            }
            "polyline", "polygon" -> {
                val pts = MiniSvg.parseNumberList(n.attr("points"))
                if (pts.size >= 4) {
                    val p = Path().apply {
                        moveTo(pts[0], pts[1])
                        var k = 2
                        while (k + 1 < pts.size) { lineTo(pts[k], pts[k + 1]); k += 2 }
                        if (n.tag == "polygon") close()
                    }
                    paint(p, if (n.tag == "polyline" && n.attr("fill") == null) inh.copy(fill = "none") else inh, ctx, n)
                }
            }
            "path" -> {
                val d = n.attr("d").orEmpty()
                val p = ctx.pathCache.getOrPut(d) {
                    runCatching { PathParser().parsePathString(d).toPath() }.getOrElse { Path() }
                }
                paint(p, inh, ctx, n)
            }
            "text" -> drawSvgText(n, inh, ctx)
        }
    }
}

private fun DrawScope.paint(path: Path, inh: Inherited, ctx: RenderCtx, node: MiniSvg.Node? = null) {
    parseColor(inh.fill, ctx)?.let { c ->
        drawPath(path, c.copy(alpha = (c.alpha * inh.fillOpacity * inh.opacity).coerceIn(0f, 1f)), style = Fill)
    }
    parseColor(inh.stroke, ctx)?.let { c ->
        val dashes = inh.dash?.let { MiniSvg.parseNumberList(it) }?.takeIf { it.isNotEmpty() && it.all { d -> d >= 0f } && it.sum() > 0f }
        val phase = node?.let { animatedValue(it, "stroke-dashoffset", it.attr("stroke-dashoffset")?.toFloatOrNull() ?: 0f, ctx.t) } ?: 0f
        val effect = dashes?.let {
            val arr = if (it.size % 2 == 1) (it + it) else it
            PathEffect.dashPathEffect(arr.toFloatArray(), phase)
        }
        drawPath(
            path,
            c.copy(alpha = (c.alpha * inh.strokeOpacity * inh.opacity).coerceIn(0f, 1f)),
            style = Stroke(
                width = inh.strokeWidth,
                cap = when (inh.linecap) { "round" -> StrokeCap.Round; "square" -> StrokeCap.Square; else -> StrokeCap.Butt },
                join = when (inh.linejoin) { "round" -> StrokeJoin.Round; "bevel" -> StrokeJoin.Bevel; else -> StrokeJoin.Miter },
                pathEffect = effect
            )
        )
    }
}

private fun DrawScope.drawSvgText(n: MiniSvg.Node, inh: Inherited, ctx: RenderCtx) {
    val text = n.text
    if (text.isBlank()) return
    val color = parseColor(if (inh.fill == "none") "ink" else inh.fill, ctx) ?: return
    val x = animatedValue(n, "x", n.num("x"), ctx.t)
    val y = animatedValue(n, "y", n.num("y"), ctx.t)
    val fontSizeSp = with(ctx.density) { inh.fontSize.toSp() }
    val bold = inh.fontWeight == "bold" || (inh.fontWeight.toIntOrNull() ?: 400) >= 600
    val style = TextStyle(
        color = color.copy(alpha = (color.alpha * inh.fillOpacity * inh.opacity).coerceIn(0f, 1f)),
        fontSize = fontSizeSp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        textAlign = TextAlign.Start
    )
    val layout = ctx.measurer.measure(text, style)
    val w = layout.size.width.toFloat()
    val left = when (inh.textAnchor) {
        "middle" -> x - w / 2f
        "end" -> x - w
        else -> x
    }
    drawText(layout, topLeft = Offset(left, y - layout.firstBaseline))
}
