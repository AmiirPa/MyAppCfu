package com.example.ui.calm.art.backgrounds

import ir.konkur.planner.ui.theme.pxHue
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.cos
import kotlin.math.sin

/* صحنه‌های طرح و بافت: کاشی گره، نورهای بوکه، کاغذ و جوهر، گرادیان مش. */

// ───────────── کاشی گره (ستارهٔ هشت‌پر خاتم) با درخشش لعاب ─────────────
@Composable
internal fun GirihScene(dark: Boolean) {
    val t = rememberBgTime(15)
    StaticLayer { drawGirihTiles(dark) }
    AnimLayer { drawGlazeShimmer(t.value, dark) }
}

private fun starPath(cx: Float, cy: Float, r: Float, inner: Float): Path = Path().apply {
    for (k in 0 until 16) {
        val rr = if (k % 2 == 0) r else r * inner
        val a = k * TWO_PI / 16f
        val x = cx + rr * cos(a)
        val y = cy + rr * sin(a)
        if (k == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private fun DrawScope.drawGirihTiles(dark: Boolean) {
    val base = if (dark) pxHue(0xFF0B1A3A) else pxHue(0xFFF1E9DA)
    val star = if (dark) pxHue(0xFF1C6C78) else pxHue(0xFF2B8C9A)
    val cross = if (dark) pxHue(0xFF16306A) else pxHue(0xFF2A4C9A)
    val line = if (dark) pxHue(0xFFC9A24A) else pxHue(0xFFB08A3A)
    drawRect(base)
    val cell = 64f * density
    val cols = (size.width / cell).toInt() + 2
    val rows = (size.height / cell).toInt() + 2
    for (r in 0 until rows) for (c in 0 until cols) {
        val cx = c * cell
        val cy = r * cell
        val glaze = 0.82f + 0.18f * h1(r * 131 + c, 7)
        drawPath(starPath(cx, cy, cell * 0.42f, 0.70f), star.copy(alpha = glaze))
        drawPath(starPath(cx, cy, cell * 0.42f, 0.70f), line, style = Stroke(1.2f * density))
        drawCircle(base.copy(alpha = 0.9f), cell * 0.12f, Offset(cx, cy))
        drawPath(starPath(cx + cell / 2f, cy + cell / 2f, cell * 0.20f, 0.55f), cross.copy(alpha = glaze))
    }
    // نور نرم بالای کاشی‌ها و سایهٔ پایین (برجستگی لعاب)
    drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = if (dark) 0.05f else 0.18f), Color.Black.copy(alpha = if (dark) 0.35f else 0.12f))))
}

private fun DrawScope.drawGlazeShimmer(t: Float, dark: Boolean) {
    val w = size.width
    val p = fract(t * 0.045f)
    val x0 = -w + p * w * 3f
    drawRect(
        Brush.linearGradient(
            0f to Color.Transparent,
            0.5f to Color.White.copy(alpha = if (dark) 0.16f else 0.28f),
            1f to Color.Transparent,
            start = Offset(x0, 0f),
            end = Offset(x0 + w * 0.6f, size.height * 0.5f)
        )
    )
    val cell = 64f * density
    for (i in 0 until 10) {
        val c = Offset(((h1(i, 3) * w / cell).toInt()) * cell, ((h1(i, 4) * size.height / cell).toInt()) * cell)
        val a = (sin(t * 1.3f + i * 2.1f)).coerceAtLeast(0f) * (if (dark) 0.45f else 0.6f)
        glow(pxHue(0xFFFFF3C4).copy(alpha = a), c, cell * 0.35f)
    }
}

// ───────────── نورهای بوکه ─────────────
@Composable
internal fun BokehScene(dark: Boolean) {
    val t = rememberBgTime(20)
    StaticLayer {
        if (dark) skyGradient(0f to pxHue(0xFF0A0A16), 1f to pxHue(0xFF1A1226))
        else skyGradient(0f to pxHue(0xFFF6EFE6), 1f to pxHue(0xFFE6EEF6))
    }
    AnimLayer { drawBokeh(t.value, dark) }
}

private fun DrawScope.drawBokeh(t: Float, dark: Boolean) {
    val cols = if (dark) longArrayOf(0xFFFFB45A, 0xFFFF6FA0, 0xFF5CD6FF, 0xFFFFE08A, 0xFFB08CFF)
    else longArrayOf(0xFFFFD39A, 0xFFFFB7CF, 0xFFAEE3FF, 0xFFFFF1B8, 0xFFD6C6FF)
    for (i in 0 until 30) {
        val depth = h1(i, 1)
        val r = size.minDimension * (0.02f + 0.10f * depth * depth)
        val c = Offset(
            size.width * h1(i, 2) + r * 0.6f * sin(t * 0.12f + i),
            size.height * h1(i, 3) + r * 0.5f * cos(t * 0.1f + i * 1.3f)
        )
        val col = Color(cols[i % cols.size])
        val a = (0.18f + 0.30f * (1f - depth)) * (0.75f + 0.25f * sin(t * 0.7f + i)) * (if (dark) 1f else 0.8f)
        drawCircle(Brush.radialGradient(0f to col.copy(alpha = a * 0.7f), 0.85f to col.copy(alpha = a), 1f to col.copy(alpha = 0f), center = c, radius = r), r, c)
        drawCircle(col.copy(alpha = a * 0.5f), r * 0.97f, c, style = Stroke(1f * density))
    }
}

// ───────────── کاغذ و جوهر ─────────────
@Composable
internal fun PaperInkScene(dark: Boolean) {
    val t = rememberBgTime(15)
    StaticLayer { drawPaper(dark) }
    AnimLayer { drawInk(t.value, dark) }
}

private fun DrawScope.drawPaper(dark: Boolean) {
    if (dark) skyGradient(0f to pxHue(0xFF26221E), 1f to pxHue(0xFF1C1916))
    else skyGradient(0f to pxHue(0xFFF7F0E1), 1f to pxHue(0xFFEEE3CC))
    val fiber = if (dark) pxHue(0xFFD8C8A8) else pxHue(0xFF8A7350)
    for (i in 0 until 260) {
        val x = size.width * h1(i, 201)
        val y = size.height * h1(i, 202)
        val len = (6f + 22f * h1(i, 203)) * density
        val a = h1(i, 204) * TWO_PI
        drawLine(fiber.copy(alpha = 0.05f + 0.06f * h1(i, 205)), Offset(x, y), Offset(x + len * cos(a), y + len * sin(a)), 0.7f * density)
    }
    grain(if (dark) 0.35f else 0.45f)
    vignette(if (dark) 0.45f else 0.18f)
}

private fun DrawScope.drawInk(t: Float, dark: Boolean) {
    val ink = if (dark) pxHue(0xFF9FB8E0) else pxHue(0xFF1E2A4A)
    for (k in 0 until 3) inkBloom(t + k * 5f, k, ink)
    calligraphy(t, ink.copy(alpha = if (dark) 0.35f else 0.45f))
}

private fun DrawScope.inkBloom(tt: Float, k: Int, ink: Color) {
    val cycle = 15f
    val n = (tt / cycle).toInt()
    val ph = (tt % cycle) / cycle
    val grow = 1f - (1f - ph) * (1f - ph) * (1f - ph)
    val alpha = (if (ph < 0.1f) ph * 10f else 1f) * (1f - ph) * 0.22f
    val c = Offset(size.width * (0.15f + 0.7f * h1(n * 3 + k, 1)), size.height * (0.15f + 0.7f * h1(n * 3 + k, 2)))
    val r = size.minDimension * (0.10f + 0.18f * h1(n * 3 + k, 3)) * grow
    if (r < 2f) return
    val p = Path()
    for (s in 0..40) {
        val a = s / 40f * TWO_PI
        val wob = 1f + 0.10f * sin(a * 5f + k) + 0.06f * sin(a * 11f + n)
        val x = c.x + r * wob * cos(a)
        val y = c.y + r * wob * sin(a)
        if (s == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    drawPath(p, Brush.radialGradient(listOf(ink.copy(alpha = alpha * 0.4f), ink.copy(alpha = alpha)), c, r * 1.1f))
}

private fun DrawScope.calligraphy(t: Float, ink: Color) {
    val cycle = 18f
    val ph = (t % cycle) / cycle
    val prog = (ph / 0.6f).coerceIn(0f, 1f)
    val fade = if (ph > 0.8f) 1f - (ph - 0.8f) / 0.2f else 1f
    val w = size.width
    val y = size.height * 0.72f
    val src = Path().apply {
        moveTo(w * 0.88f, y)
        cubicTo(w * 0.70f, y - w * 0.18f, w * 0.55f, y + w * 0.12f, w * 0.42f, y - w * 0.02f)
        cubicTo(w * 0.32f, y - w * 0.12f, w * 0.22f, y + w * 0.08f, w * 0.10f, y - w * 0.04f)
    }
    val pm = PathMeasure()
    pm.setPath(src, false)
    val seg = Path()
    pm.getSegment(0f, pm.length * prog, seg, true)
    drawPath(seg, ink.copy(alpha = ink.alpha * fade), style = Stroke(3.2f * density, cap = StrokeCap.Round))
}

// ───────────── گرادیان مش ─────────────
@Composable
internal fun MeshScene(dark: Boolean) {
    val t = rememberBgTime(15)
    val shader = rememberAgsl(AGSL_MESH)
    AnimLayer {
        if (shader == null || !drawAgsl(shader, t, dark)) drawMeshCanvas(t.value, dark)
    }
}

private fun DrawScope.drawMeshCanvas(t: Float, dark: Boolean) {
    drawRect(if (dark) pxHue(0xFF14102A) else pxHue(0xFFFBEFE6))
    val cols = if (dark) longArrayOf(0xFF52196F, 0xFF0D3A73, 0xFF055A5A, 0xFF73351A)
    else longArrayOf(0xFFFFC7B0, 0xFFB5D7FF, 0xFFC7F5D6, 0xFFFFEBBF)
    val tt = t * 0.07f
    val pts = arrayOf(
        Offset(0.2f + 0.15f * sin(tt * 1.3f), 0.15f + 0.1f * cos(tt)),
        Offset(0.85f + 0.1f * cos(tt * 0.9f), 0.3f + 0.15f * sin(tt * 1.1f)),
        Offset(0.25f + 0.12f * cos(tt * 0.7f), 0.8f + 0.1f * sin(tt * 1.4f)),
        Offset(0.75f + 0.15f * sin(tt * 0.8f), 0.85f + 0.08f * cos(tt * 1.2f))
    )
    for (i in 0 until 4) {
        glow(Color(cols[i]).copy(alpha = 0.95f), Offset(size.width * pts[i].x, size.height * pts[i].y), size.maxDimension * 0.7f)
    }
}
