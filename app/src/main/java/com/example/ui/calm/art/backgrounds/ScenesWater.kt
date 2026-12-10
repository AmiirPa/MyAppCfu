package com.example.ui.calm.art.backgrounds

import ir.konkur.planner.ui.theme.pxHue
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.sin

/* صحنه‌های آب: موج دریا و باران روی شیشه. */

// ───────────── موج دریا ─────────────
@Composable
internal fun OceanScene(dark: Boolean) {
    val t = rememberBgTime(20)
    StaticLayer { drawOceanSky(dark) }
    AnimLayer { drawOceanWaves(t.value, dark) }
}

private const val HORIZON = 0.46f

private fun DrawScope.drawOceanSky(dark: Boolean) {
    if (dark) skyGradient(0f to pxHue(0xFF050B1C), 0.46f to pxHue(0xFF1B2A4A), 1f to pxHue(0xFF02060F))
    else skyGradient(0f to pxHue(0xFF7FB4E6), 0.46f to pxHue(0xFFE9F1F4), 1f to pxHue(0xFF0E4B6E))
    val light = Offset(size.width * 0.7f, size.height * (HORIZON - 0.12f))
    glow(Color(if (dark) 0xFFDDE7FF else 0xFFFFF4D6).copy(alpha = if (dark) 0.35f else 0.7f), light, size.minDimension * 0.5f)
    drawCircle(Color(if (dark) 0xFFF2F4FF else 0xFFFFFBEA).copy(alpha = 0.9f), size.minDimension * 0.045f, light)
    if (dark) stars(50, STILL_T, 81, HORIZON * 0.9f, 0.7f)
}

private fun DrawScope.drawOceanWaves(t: Float, dark: Boolean) {
    val far = if (dark) pxHue(0xFF1C2E52) else pxHue(0xFF6FA6C4)
    val near = if (dark) pxHue(0xFF040A16) else pxHue(0xFF0B3F5E)
    val n = 7
    for (k in 0 until n) {
        val d = k / (n - 1f)
        val baseY = size.height * (HORIZON + 0.02f + 0.54f * d * d + 0.03f * d)
        val amp = size.height * (0.004f + 0.022f * d)
        val p = wavePath(baseY, amp, t * (0.25f + 0.9f * d), 1.5f + 6f * (1f - d), k)
        val c = mix(far, near, d)
        drawPath(p, Brush.verticalGradient(listOf(mix(c, Color.White, 0.10f), c), baseY - amp * 2f, baseY + size.height * 0.12f))
    }
    glints(t, dark)
}

private fun DrawScope.wavePath(baseY: Float, amp: Float, phase: Float, freq: Float, seed: Int): Path {
    val p = Path()
    val steps = 40
    for (i in 0..steps) {
        val u = i / steps.toFloat()
        val y = baseY + amp * (sin(u * freq * TWO_PI + phase + seed) + 0.45f * sin(u * freq * 2.3f * TWO_PI - phase * 1.3f))
        if (i == 0) p.moveTo(0f, y) else p.lineTo(size.width * u, y)
    }
    p.lineTo(size.width, size.height)
    p.lineTo(0f, size.height)
    p.close()
    return p
}

/** درخشش‌های بازتاب ماه/خورشید روی آب. */
private fun DrawScope.glints(t: Float, dark: Boolean) {
    val cx = size.width * 0.7f
    for (i in 0 until 26) {
        val d = h1(i, 2)
        val y = size.height * (HORIZON + 0.02f + 0.5f * d * d)
        val spread = size.width * (0.03f + 0.18f * d)
        val x = cx + spread * (h1(i, 3) * 2f - 1f)
        val a = (0.5f + 0.5f * sin(t * (1.5f + 2f * h1(i, 4)) + i)) * (1f - d) * (if (dark) 0.6f else 0.8f)
        val len = (6f + 20f * d) * density
        drawLine(Color.White.copy(alpha = a), Offset(x - len, y), Offset(x + len, y), 1.4f * density, StrokeCap.Round)
    }
}

// ───────────── باران روی شیشه ─────────────
@Composable
internal fun RainGlassScene(dark: Boolean) {
    val t = rememberBgTime(24)
    StaticLayer { drawRainBehind(dark) }
    AnimLayer { drawRainDrops(t.value, dark) }
}

private fun DrawScope.drawRainBehind(dark: Boolean) {
    if (dark) skyGradient(0f to pxHue(0xFF0B1220), 1f to pxHue(0xFF1A1F2E))
    else skyGradient(0f to pxHue(0xFF9AAABB), 1f to pxHue(0xFFC9D2DA))
    // شهر محوِ پشت شیشه: هاله‌های نور گرم/سرد
    for (i in 0 until 22) {
        val c = Offset(size.width * h1(i, 1), size.height * (0.35f + 0.6f * h1(i, 2)))
        val warm = h1(i, 3) > 0.4f
        val col = if (warm) pxHue(0xFFFFB86B) else pxHue(0xFF7CC4FF)
        glow(col.copy(alpha = if (dark) 0.35f else 0.18f), c, size.minDimension * (0.05f + 0.10f * h1(i, 4)))
    }
    // قطره‌های ساکن (بزرگ‌نمایی عدسی‌وار: لبهٔ تیره + برق بالا)
    for (i in 0 until 90) {
        val c = Offset(size.width * h1(i, 11), size.height * h1(i, 12))
        val r = (1.2f + 4.5f * h1(i, 13) * h1(i, 13)) * density
        drop(c, r, dark)
    }
}

private fun DrawScope.drop(c: Offset, r: Float, dark: Boolean) {
    drawCircle(Color.Black.copy(alpha = if (dark) 0.35f else 0.12f), r, c.copy(y = c.y + r * 0.25f))
    drawCircle(
        Brush.radialGradient(
            listOf(Color.White.copy(alpha = if (dark) 0.10f else 0.25f), Color.White.copy(alpha = if (dark) 0.28f else 0.45f)),
            c, r
        ),
        r, c
    )
    drawCircle(Color.White.copy(alpha = 0.75f), r * 0.28f, Offset(c.x - r * 0.3f, c.y - r * 0.35f))
}

private fun DrawScope.drawRainDrops(t: Float, dark: Boolean) {
    for (i in 0 until 12) {
        val speed = 0.03f + 0.06f * h1(i, 21)
        val ph = fract(h1(i, 22) + t * speed)
        val x = size.width * h1(i, 23) + 6f * density * sin(ph * 9f + i)
        val y = ph * (size.height * 1.1f) - size.height * 0.05f
        val r = (3f + 3f * h1(i, 24)) * density
        val trail = size.height * (0.05f + 0.10f * h1(i, 25))
        drawLine(
            Brush.verticalGradient(listOf(Color.Transparent, Color.White.copy(alpha = if (dark) 0.22f else 0.35f)), y - trail, y),
            Offset(x, y - trail), Offset(x, y), r * 0.55f, StrokeCap.Round
        )
        drop(Offset(x, y), r, dark)
    }
}
