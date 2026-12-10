package com.example.ui.calm.art.backgrounds

import ir.konkur.planner.ui.theme.pxHue
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.cos
import kotlin.math.sin

/* صحنه‌های آسمان: شفق قطبی، آسمان پرستاره، سحابی، ابرهای غروب. */

// ───────────── شفق قطبی ─────────────
@Composable
internal fun AuroraScene(dark: Boolean) {
    val t = rememberBgTime(15)
    val shader = rememberAgsl(AGSL_AURORA)
    AnimLayer {
        if (shader == null || !drawAgsl(shader, t, dark)) drawAuroraCanvas(t.value, dark)
    }
}

private fun DrawScope.drawAuroraCanvas(t: Float, dark: Boolean) {
    if (dark) skyGradient(0f to pxHue(0xFF02050E), 0.6f to pxHue(0xFF071A2A), 1f to pxHue(0xFF0B2530))
    else skyGradient(0f to pxHue(0xFFC7E0EA), 0.6f to pxHue(0xFFE6F1EF), 1f to pxHue(0xFFF7F2E6))
    if (dark) stars(70, t, 11, 0.7f, 0.8f)
    for (k in 0 until 3) auroraRibbon(t, k, dark)
    val hill = ridgePath(size, size.height * 0.88f, size.height * 0.03f, 4, 0f, 0.6f)
    drawPath(hill, if (dark) pxHue(0xFF03090D) else pxHue(0xFFDCE6EC))
}

private fun auroraY(x: Float, w: Float, t: Float, k: Int, h: Float): Float {
    val u = x / w
    return h * (0.30f + 0.09f * k) + h * 0.05f * sin(u * 5f + t * 0.22f * (1f + k * 0.3f) + k * 2f) +
        h * 0.018f * sin(u * 13f - t * 0.37f)
}

private fun DrawScope.auroraRibbon(t: Float, k: Int, dark: Boolean) {
    val w = size.width
    val h = size.height
    val thick = h * (0.18f - 0.035f * k)
    val p = Path()
    val n = 36
    for (i in 0..n) {
        val x = w * i / n
        val y = auroraY(x, w, t, k, h)
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    for (i in n downTo 0) {
        val x = w * i / n
        p.lineTo(x, auroraY(x, w, t, k, h) - thick * (0.75f + 0.35f * sin(x / w * 9f + t * 0.3f + k)))
    }
    p.close()
    val base = h * (0.30f + 0.09f * k)
    val a = if (dark) 0.55f - 0.12f * k else 0.32f - 0.07f * k
    val brush = Brush.verticalGradient(
        0f to pxHue(0xFF9A5CFF).copy(alpha = 0f),
        0.55f to pxHue(0xFF7C6BFF).copy(alpha = a * 0.35f),
        0.9f to pxHue(0xFF3CFFA8).copy(alpha = a),
        1f to pxHue(0xFF3CFFA8).copy(alpha = 0f),
        startY = base - thick - h * 0.06f,
        endY = base + h * 0.07f
    )
    drawPath(p, brush)
}

// ───────────── آسمان پرستاره با اختلاف منظر ─────────────
@Composable
internal fun StarfieldScene(dark: Boolean) {
    val t = rememberBgTime(20)
    StaticLayer { drawStarSky(dark) }
    AnimLayer { drawStarLayers(t.value, dark) }
}

private fun DrawScope.drawStarSky(dark: Boolean) {
    if (dark) skyGradient(0f to pxHue(0xFF01030B), 0.55f to pxHue(0xFF0A1030), 1f to pxHue(0xFF1B1840))
    else skyGradient(0f to pxHue(0xFF8E9CC8), 0.5f to pxHue(0xFFC9C6E2), 1f to pxHue(0xFFF4DCD2))
    // کهکشان راه شیری: نوار مورب نرم با چند هالهٔ رنگی
    rotate(-28f) {
        val bandA = if (dark) 0.22f else 0.12f
        drawRect(
            Brush.verticalGradient(
                0f to Color.Transparent,
                0.5f to pxHue(0xFFE8DDFF).copy(alpha = bandA),
                1f to Color.Transparent,
                startY = size.height * 0.30f,
                endY = size.height * 0.62f
            ),
            topLeft = Offset(-size.width, 0f),
            size = Size(size.width * 3f, size.height)
        )
    }
    for (i in 0 until 6) {
        val c = Offset(size.width * (0.1f + 0.16f * i), size.height * (0.62f - 0.07f * i))
        glow(Color(if (i % 2 == 0) 0xFF8F7BFF else 0xFFFF9FC6).copy(alpha = if (dark) 0.10f else 0.07f), c, size.minDimension * 0.22f)
    }
}

private fun DrawScope.drawStarLayers(t: Float, dark: Boolean) {
    val a = if (dark) 1f else 0.55f
    stars(90, t, 21, 1f, a * 0.55f, drift = t * 0.0015f)
    stars(45, t, 33, 1f, a * 0.8f, drift = t * 0.004f)
    stars(18, t, 47, 1f, a, drift = t * 0.009f)
    shootingStar(t, dark)
}

private fun DrawScope.shootingStar(t: Float, dark: Boolean) {
    val cycle = 11f
    val k = (t / cycle).toInt()
    val ph = (t % cycle) / 1.1f
    if (ph > 1f) return
    val sx = size.width * (0.2f + 0.6f * h1(k, 5))
    val sy = size.height * (0.05f + 0.3f * h1(k, 6))
    val len = size.minDimension * 0.28f
    val head = Offset(sx - len * ph, sy + len * 0.45f * ph)
    val tail = Offset(head.x + len * 0.35f, head.y - len * 0.16f)
    val alpha = (1f - ph) * (if (dark) 0.9f else 0.5f)
    drawLine(
        Brush.linearGradient(listOf(Color.White.copy(alpha = alpha), Color.Transparent), head, tail),
        head, tail, strokeWidth = 2f * density, cap = StrokeCap.Round
    )
}

// ───────────── سحابی ─────────────
@Composable
internal fun NebulaScene(dark: Boolean) {
    val t = rememberBgTime(15)
    val shader = rememberAgsl(AGSL_NEBULA)
    AnimLayer {
        if (shader == null || !drawAgsl(shader, t, dark)) drawNebulaCanvas(t.value, dark)
    }
}

private fun DrawScope.drawNebulaCanvas(t: Float, dark: Boolean) {
    if (dark) skyGradient(0f to pxHue(0xFF040312), 1f to pxHue(0xFF0C0622))
    else skyGradient(0f to pxHue(0xFFE6E2F4), 1f to pxHue(0xFFF6E7EE))
    val cols = longArrayOf(0xFF9B2C9E, 0xFF2D5FB8, 0xFFE0567A, 0xFF1F8C9C, 0xFF6A3FD0)
    for (i in 0 until 5) {
        val ph = t * 0.05f + i * 1.3f
        val c = Offset(
            size.width * (0.25f + 0.5f * h1(i, 3) + 0.05f * cos(ph)),
            size.height * (0.2f + 0.6f * h1(i, 4) + 0.04f * sin(ph))
        )
        glow(Color(cols[i]).copy(alpha = if (dark) 0.42f else 0.22f), c, size.minDimension * (0.35f + 0.2f * h1(i, 8)))
    }
    stars(110, t, 61, 1f, if (dark) 0.9f else 0.35f)
}

// ───────────── ابرهای غروب ─────────────
@Composable
internal fun SunsetScene(dark: Boolean) {
    val t = rememberBgTime(15)
    StaticLayer { drawSunsetSky(dark) }
    AnimLayer { drawSunsetClouds(t.value, dark) }
}

private fun DrawScope.drawSunsetSky(dark: Boolean) {
    if (dark) skyGradient(0f to pxHue(0xFF141238), 0.5f to pxHue(0xFF3B2557), 0.78f to pxHue(0xFF9A4A5E), 1f to pxHue(0xFFE08A5A))
    else skyGradient(0f to pxHue(0xFF6C8FD6), 0.45f to pxHue(0xFFF2B6A0), 0.75f to pxHue(0xFFFFC97A), 1f to pxHue(0xFFFFE3B0))
    val sun = Offset(size.width * 0.68f, size.height * (if (dark) 0.93f else 0.80f))
    glow(pxHue(0xFFFFD58A).copy(alpha = if (dark) 0.45f else 0.85f), sun, size.minDimension * 0.75f)
    drawCircle(pxHue(0xFFFFF1C9).copy(alpha = if (dark) 0.5f else 0.95f), size.minDimension * 0.07f, sun)
    if (dark) stars(40, STILL_T, 71, 0.45f, 0.6f)
    val sea = ridgePath(size, size.height * 0.95f, size.height * 0.012f, 9, 0f, 0.3f)
    drawPath(sea, if (dark) pxHue(0xFF1C1430) else pxHue(0xFF7D6A8C))
}

private fun DrawScope.drawSunsetClouds(t: Float, dark: Boolean) {
    for (i in 0 until 8) cloud(i, t, dark)
}

private fun DrawScope.cloud(i: Int, t: Float, dark: Boolean) {
    val depth = 0.4f + 0.6f * h1(i, 2)
    val w = size.width * (0.35f + 0.3f * depth)
    val x = fract(h1(i, 1) + t * 0.003f * depth) * (size.width + w) - w * 0.5f
    val y = size.height * (0.12f + 0.55f * h1(i, 3))
    val lit = if (dark) pxHue(0xFFE39A8A) else pxHue(0xFFFFE2CC)
    val shade = if (dark) pxHue(0xFF3A2A55) else pxHue(0xFFB98AA8)
    val brush = Brush.verticalGradient(
        listOf(lit.copy(alpha = 0.85f * depth), shade.copy(alpha = 0.75f * depth)),
        startY = y - w * 0.18f,
        endY = y + w * 0.12f
    )
    for (k in 0 until 6) {
        val px = x + w * (k / 5f - 0.5f) * 0.9f
        val py = y - w * 0.09f * sin(k / 5f * 3.14f) + w * 0.02f * h1(i * 7 + k, 4)
        drawCircle(brush, w * (0.11f + 0.06f * h1(i * 7 + k, 5)), Offset(px, py))
    }
}
