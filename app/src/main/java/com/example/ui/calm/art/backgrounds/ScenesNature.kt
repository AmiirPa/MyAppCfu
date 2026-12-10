package com.example.ui.calm.art.backgrounds

import ir.konkur.planner.ui.theme.pxHue
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.sin

/* صحنه‌های طبیعت: شکوفه/برگ پاییزی، برف، تپه‌های کویر، رشته‌کوه. */

// ───────────── شکوفه‌های بهاری / برگ‌های پاییزی ─────────────
@Composable
internal fun PetalsScene(dark: Boolean, autumn: Boolean) {
    val t = rememberBgTime(24)
    StaticLayer { drawPetalBackdrop(dark, autumn) }
    AnimLayer { drawPetals(t.value, dark, autumn) }
}

private fun DrawScope.drawPetalBackdrop(dark: Boolean, autumn: Boolean) {
    when {
        autumn && dark -> skyGradient(0f to pxHue(0xFF1A1220), 0.6f to pxHue(0xFF3A2424), 1f to pxHue(0xFF241812))
        autumn -> skyGradient(0f to pxHue(0xFFF3D9B8), 0.6f to pxHue(0xFFF6E7D2), 1f to pxHue(0xFFE2C29A))
        dark -> skyGradient(0f to pxHue(0xFF14122A), 0.6f to pxHue(0xFF2A1E3A), 1f to pxHue(0xFF1C1424))
        else -> skyGradient(0f to pxHue(0xFFDDEBF7), 0.6f to pxHue(0xFFF8E9EF), 1f to pxHue(0xFFF2DCE4))
    }
    // تاج درختان محو در دوردست (عمق میدان)
    val canopy = if (autumn) pxHue(0xFFD9822B) else pxHue(0xFFF3A6C0)
    for (i in 0 until 14) {
        val c = Offset(size.width * h1(i, 31), size.height * (0.05f + 0.25f * h1(i, 32)))
        glow(canopy.copy(alpha = if (dark) 0.22f else 0.35f), c, size.minDimension * (0.15f + 0.15f * h1(i, 33)))
    }
    val ground = ridgePath(size, size.height * 0.93f, size.height * 0.015f, 12, 0f, 0.4f)
    drawPath(ground, if (dark) pxHue(0xFF120E16) else (if (autumn) pxHue(0xFFC9A27A) else pxHue(0xFFE7CBD6)))
}

private fun DrawScope.drawPetals(t: Float, dark: Boolean, autumn: Boolean) {
    val palette = if (autumn) longArrayOf(0xFFE2662C, 0xFFC8401F, 0xFFF0A635, 0xFF9C4A1E)
    else longArrayOf(0xFFFFC1D6, 0xFFFFA9C6, 0xFFFFE0EA, 0xFFF58DB1)
    for (i in 0 until 34) {
        val depth = 0.35f + 0.65f * h1(i, 41)
        val fall = fract(h1(i, 42) + t * (0.015f + 0.035f * depth))
        val y = fall * (size.height + 80f) - 40f
        val x = fract(h1(i, 43) + 0.04f * sin(t * 0.6f + i)) * size.width + 18f * density * sin(t * 0.9f + i * 1.7f)
        val s = (4f + 7f * depth) * density * (if (autumn) 1.4f else 1f)
        val col = Color(palette[i % palette.size]).copy(alpha = (0.45f + 0.5f * depth) * (if (dark) 0.8f else 1f))
        rotate(t * 40f * (h1(i, 44) - 0.5f) + i * 37f, Offset(x, y)) {
            if (autumn) leaf(x, y, s, col) else petal(x, y, s, col)
        }
    }
}

private fun DrawScope.petal(x: Float, y: Float, s: Float, col: Color) {
    drawOval(
        Brush.linearGradient(listOf(col, mix(col, Color.White, 0.45f)), Offset(x - s, y), Offset(x + s, y)),
        topLeft = Offset(x - s, y - s * 0.6f),
        size = Size(s * 2f, s * 1.2f)
    )
}

private fun DrawScope.leaf(x: Float, y: Float, s: Float, col: Color) {
    val p = Path().apply {
        moveTo(x - s, y)
        quadraticTo(x, y - s * 0.75f, x + s, y)
        quadraticTo(x, y + s * 0.75f, x - s, y)
        close()
    }
    drawPath(p, Brush.linearGradient(listOf(col, mix(col, Color.Black, 0.25f)), Offset(x, y - s), Offset(x, y + s)))
    drawLine(mix(col, Color.Black, 0.35f), Offset(x - s, y), Offset(x + s, y), 0.8f * density)
}

// ───────────── برف ─────────────
@Composable
internal fun SnowScene(dark: Boolean) {
    val t = rememberBgTime(24)
    StaticLayer { drawWinter(dark) }
    AnimLayer { drawSnowfall(t.value, dark) }
}

private fun DrawScope.drawWinter(dark: Boolean) {
    if (dark) skyGradient(0f to pxHue(0xFF0A1424), 0.7f to pxHue(0xFF22324A), 1f to pxHue(0xFF3A4A60))
    else skyGradient(0f to pxHue(0xFFB9C9D9), 0.7f to pxHue(0xFFE6ECF1), 1f to pxHue(0xFFF7F9FB))
    val far = ridgePath(size, size.height * 0.70f, size.height * 0.05f, 21, 0f, 1f)
    drawPath(far, if (dark) pxHue(0xFF2E3D55) else pxHue(0xFFD3DDE6))
    pines(size.height * 0.80f, 0.6f, if (dark) pxHue(0xFF16222F) else pxHue(0xFF7D8F9C), 23)
    val ground = ridgePath(size, size.height * 0.88f, size.height * 0.02f, 25, 0f, 0.5f)
    drawPath(ground, Brush.verticalGradient(
        listOf(if (dark) pxHue(0xFFB5C3D6) else Color.White, if (dark) pxHue(0xFF6E7F96) else pxHue(0xFFDCE6EF)),
        size.height * 0.85f, size.height
    ))
}

private fun DrawScope.pines(baseY: Float, scale: Float, col: Color, seed: Int) {
    val n = 16
    for (i in 0 until n) {
        val x = size.width * (i + h1(i, seed)) / n
        val h = size.height * 0.10f * scale * (0.6f + 0.8f * h1(i, seed + 1))
        val w = h * 0.38f
        val p = Path().apply {
            moveTo(x, baseY - h)
            lineTo(x + w, baseY)
            lineTo(x - w, baseY)
            close()
        }
        drawPath(p, col)
    }
}

private fun DrawScope.drawSnowfall(t: Float, dark: Boolean) {
    for (i in 0 until 70) {
        val depth = h1(i, 51)
        val fall = fract(h1(i, 52) + t * (0.01f + 0.04f * depth))
        val y = fall * (size.height + 40f) - 20f
        val x = fract(h1(i, 53) + 0.02f * sin(t * 0.5f + i)) * size.width + 12f * density * sin(t * 0.8f + i)
        val r = (0.8f + 3.2f * depth * depth) * density
        val a = (0.35f + 0.6f * depth) * (if (dark) 0.95f else 0.9f)
        if (depth > 0.8f) glow(Color.White.copy(alpha = a * 0.7f), Offset(x, y), r * 2.4f)
        else drawCircle(Color.White.copy(alpha = a), r, Offset(x, y))
    }
}

// ───────────── تپه‌های کویر ─────────────
@Composable
internal fun DunesScene(dark: Boolean) {
    val t = rememberBgTime(15)
    StaticLayer { drawDuneSky(dark) }
    AnimLayer { drawDunes(t.value, dark) }
}

private fun DrawScope.drawDuneSky(dark: Boolean) {
    if (dark) skyGradient(0f to pxHue(0xFF070A1E), 0.55f to pxHue(0xFF1E2244), 1f to pxHue(0xFF3A2E3E))
    else skyGradient(0f to pxHue(0xFF8FB8DD), 0.55f to pxHue(0xFFF3E2C4), 1f to pxHue(0xFFF6D3A0))
    if (dark) {
        stars(80, STILL_T, 91, 0.55f, 0.8f)
        val moon = Offset(size.width * 0.25f, size.height * 0.16f)
        glow(pxHue(0xFFF2EAD0).copy(alpha = 0.3f), moon, size.minDimension * 0.25f)
        drawCircle(pxHue(0xFFF7F1DD), size.minDimension * 0.04f, moon)
    } else {
        glow(pxHue(0xFFFFF2C8).copy(alpha = 0.8f), Offset(size.width * 0.8f, size.height * 0.12f), size.minDimension * 0.45f)
    }
}

private fun DrawScope.drawDunes(t: Float, dark: Boolean) {
    val far = if (dark) pxHue(0xFF4A3B4A) else pxHue(0xFFF0C995)
    val near = if (dark) pxHue(0xFF231A22) else pxHue(0xFFC98446)
    for (k in 0 until 5) {
        val d = k / 4f
        val baseY = size.height * (0.55f + 0.1f * k)
        val p = ridgePath(size, baseY, size.height * (0.03f + 0.02f * d), 60 + k, t * 0.002f * (1f + 2f * d), 0.35f)
        val c = mix(far, near, d)
        drawPath(p, Brush.horizontalGradient(listOf(mix(c, Color.White, 0.18f), c, mix(c, Color.Black, 0.22f))))
    }
    // گرد و غبار شناور با باد
    for (i in 0 until 28) {
        val x = fract(h1(i, 71) + t * (0.01f + 0.02f * h1(i, 72))) * size.width
        val y = size.height * (0.6f + 0.35f * h1(i, 73)) + 4f * density * sin(t + i)
        drawCircle((if (dark) pxHue(0xFFE6D2B8) else pxHue(0xFFFFF3DC)).copy(alpha = 0.35f), (0.8f + 1.2f * h1(i, 74)) * density, Offset(x, y))
    }
}

// ───────────── رشته‌کوه با اختلاف منظر و مه ─────────────
@Composable
internal fun MountainsScene(dark: Boolean) {
    val t = rememberBgTime(15)
    StaticLayer { drawMountainSky(dark) }
    AnimLayer { drawMountainLayers(t.value, dark) }
}

private fun DrawScope.drawMountainSky(dark: Boolean) {
    if (dark) skyGradient(0f to pxHue(0xFF060B18), 0.6f to pxHue(0xFF1A2A40), 1f to pxHue(0xFF2A3A4E))
    else skyGradient(0f to pxHue(0xFF9EC3E6), 0.6f to pxHue(0xFFE5EEF3), 1f to pxHue(0xFFF5F1E8))
    val light = Offset(size.width * 0.3f, size.height * 0.22f)
    glow(Color(if (dark) 0xFFCFDcFF else 0xFFFFF1D0).copy(alpha = if (dark) 0.25f else 0.7f), light, size.minDimension * 0.5f)
    if (dark) stars(60, STILL_T, 101, 0.5f, 0.7f)
}

private fun DrawScope.drawMountainLayers(t: Float, dark: Boolean) {
    val far = if (dark) pxHue(0xFF34465E) else pxHue(0xFFB9CCDD)
    val near = if (dark) pxHue(0xFF070C14) else pxHue(0xFF2E4A5C)
    for (k in 0 until 6) {
        val d = k / 5f
        val baseY = size.height * (0.42f + 0.11f * k)
        val p = ridgePath(size, baseY, size.height * (0.10f - 0.012f * k), 110 + k, t * 0.0015f * (0.3f + 2f * d), 1.1f)
        drawPath(p, mix(far, near, d))
        // لایهٔ مه بین کوه‌ها
        val mistY = baseY + size.height * 0.03f
        val drift = sin(t * 0.07f + k) * size.width * 0.05f
        drawRect(
            Brush.verticalGradient(
                listOf(Color.Transparent, (if (dark) pxHue(0xFF8DA2BD) else Color.White).copy(alpha = 0.22f - 0.025f * k), Color.Transparent),
                mistY - size.height * 0.05f, mistY + size.height * 0.05f
            ),
            topLeft = Offset(drift - size.width * 0.1f, mistY - size.height * 0.05f),
            size = Size(size.width * 1.2f, size.height * 0.1f)
        )
    }
}
