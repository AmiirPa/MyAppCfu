package com.example.ui.calm.art.backgrounds

import ir.konkur.planner.ui.theme.pxHue
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.sin

/* صحنه‌های ساخته‌شده: قفسهٔ کتابخانه و شهر در شب شمالی. */

// ───────────── قفسهٔ کتابخانه با عمق ─────────────
@Composable
internal fun LibraryScene(dark: Boolean) {
    val t = rememberBgTime(20)
    StaticLayer { drawShelves(dark) }
    AnimLayer { drawLibraryLight(t.value, dark) }
}

private fun DrawScope.drawShelves(dark: Boolean) {
    drawRect(Brush.verticalGradient(listOf(if (dark) pxHue(0xFF1E140E) else pxHue(0xFFCDB08C), if (dark) pxHue(0xFF0E0906) else pxHue(0xFFA88660))))
    val shelfH = 118f * density
    val rows = (size.height / shelfH).toInt() + 1
    for (r in 0 until rows) shelfRow(r, r * shelfH, shelfH, dark)
    vignette(if (dark) 0.65f else 0.35f)
}

private fun DrawScope.shelfRow(r: Int, top: Float, shelfH: Float, dark: Boolean) {
    val plank = 10f * density
    val bottom = top + shelfH - plank
    var x = 4f * density
    var i = 0
    val leather = longArrayOf(0xFF7A2E22, 0xFF2F4A3A, 0xFF283A5C, 0xFF8A6A2E, 0xFF5A2A3E, 0xFF6B4A32, 0xFF3C3C46)
    while (x < size.width) {
        val seed = r * 97 + i
        val bw = (12f + 16f * h1(seed, 1)) * density
        val bh = (shelfH - plank) * (0.62f + 0.33f * h1(seed, 2))
        val base = Color(leather[(h1(seed, 3) * leather.size).toInt().coerceAtMost(leather.size - 1)])
        val c = if (dark) mix(base, Color.Black, 0.35f) else mix(base, Color.White, 0.12f)
        drawRect(
            Brush.horizontalGradient(listOf(mix(c, Color.White, 0.18f), c, mix(c, Color.Black, 0.35f)), x, x + bw),
            topLeft = Offset(x, bottom - bh),
            size = Size(bw - 1.5f * density, bh)
        )
        val band = pxHue(0xFFD9B25A).copy(alpha = if (dark) 0.35f else 0.6f)
        drawRect(band, Offset(x + 2f, bottom - bh * 0.85f), Size(bw - 5f * density, 1.6f * density))
        drawRect(band, Offset(x + 2f, bottom - bh * 0.2f), Size(bw - 5f * density, 1.6f * density))
        x += bw + (if (h1(seed, 4) > 0.9f) 10f * density else 0f)
        i++
    }
    drawRect(Color.Black.copy(alpha = 0.35f), Offset(0f, top), Size(size.width, 6f * density))
    drawRect(
        Brush.verticalGradient(listOf(if (dark) pxHue(0xFF4A3220) else pxHue(0xFF8A6440), if (dark) pxHue(0xFF2A1C12) else pxHue(0xFF5E4228)), bottom, bottom + plank),
        Offset(0f, bottom), Size(size.width, plank)
    )
}

private fun DrawScope.drawLibraryLight(t: Float, dark: Boolean) {
    val lamp = Offset(size.width * 0.72f, size.height * 0.18f)
    val breathe = 0.9f + 0.1f * sin(t * 0.8f) + 0.03f * sin(t * 5.3f)
    glow(pxHue(0xFFFFC879).copy(alpha = (if (dark) 0.42f else 0.30f) * breathe), lamp, size.maxDimension * 0.55f)
    // پرتوی نور مورب با ذرات غبار معلق
    val beam = Path().apply {
        moveTo(size.width * 0.55f, 0f)
        lineTo(size.width * 0.85f, 0f)
        lineTo(size.width * 0.45f, size.height)
        lineTo(size.width * 0.05f, size.height)
        close()
    }
    drawPath(beam, Brush.verticalGradient(listOf(pxHue(0xFFFFE6B0).copy(alpha = if (dark) 0.10f else 0.18f), Color.Transparent)))
    for (i in 0 until 26) {
        val v = fract(h1(i, 301) + t * 0.006f * (1f + h1(i, 302)))
        val y = size.height * (1f - v)
        val x = size.width * (0.75f - 0.55f * (y / size.height)) + size.width * 0.18f * (h1(i, 303) - 0.5f) + 8f * density * sin(t * 0.4f + i)
        val a = 0.25f + 0.35f * sin(t * 1.1f + i).coerceAtLeast(0f)
        drawCircle(pxHue(0xFFFFF1D0).copy(alpha = a), (0.8f + 1.4f * h1(i, 304)) * density, Offset(x, y))
    }
}

// ───────────── شهر در شب شمالی ─────────────
@Composable
internal fun NightCityScene(dark: Boolean) {
    val t = rememberBgTime(15)
    StaticLayer { drawCity(dark) }
    AnimLayer { drawCityLife(t.value, dark) }
}

private fun DrawScope.drawCity(dark: Boolean) {
    if (dark) skyGradient(0f to pxHue(0xFF030614), 0.55f to pxHue(0xFF0D1838), 1f to pxHue(0xFF26294A))
    else skyGradient(0f to pxHue(0xFF3E5C9A), 0.55f to pxHue(0xFF9DA9D8), 1f to pxHue(0xFFF2C4A8))
    stars(60, STILL_T, 401, 0.45f, if (dark) 0.8f else 0.35f)
    glow(pxHue(0xFF3CFFA8).copy(alpha = if (dark) 0.10f else 0.06f), Offset(size.width * 0.4f, size.height * 0.12f), size.maxDimension * 0.4f)
    skyline(0, size.height * 0.70f, 0.55f, dark)
    skyline(1, size.height * 0.82f, 0.85f, dark)
    skyline(2, size.height * 0.95f, 1f, dark)
}

private fun DrawScope.skyline(layer: Int, baseY: Float, near: Float, dark: Boolean) {
    val bodyFar = if (dark) pxHue(0xFF1A2348) else pxHue(0xFF6E7AAE)
    val bodyNear = if (dark) pxHue(0xFF05070F) else pxHue(0xFF2A2F4E)
    val body = mix(bodyFar, bodyNear, near)
    val win = pxHue(0xFFFFD58A)
    var x = 0f
    var i = 0
    while (x < size.width) {
        val s = layer * 1000 + i
        val bw = (24f + 40f * h1(s, 1)) * density * (0.6f + 0.5f * near)
        val bh = size.height * (0.06f + 0.22f * h1(s, 2)) * (0.7f + 0.4f * near)
        val top = baseY - bh
        drawRect(body, Offset(x, top), Size(bw, size.height - top))
        val cell = 7f * density * (0.6f + 0.5f * near)
        var wy = top + cell
        var row = 0
        while (wy < baseY - cell && row < 40) {
            var wx = x + cell * 0.6f
            var col = 0
            while (wx < x + bw - cell) {
                val lit = h1(s * 131 + row * 17 + col, 9)
                if (lit > (if (dark) 0.55f else 0.8f)) {
                    drawRect(win.copy(alpha = (0.35f + 0.5f * lit) * (0.5f + 0.5f * near)), Offset(wx, wy), Size(cell * 0.5f, cell * 0.6f))
                }
                wx += cell
                col++
            }
            wy += cell * 1.2f
            row++
        }
        x += bw + 2f * density
        i++
    }
}

private fun DrawScope.drawCityLife(t: Float, dark: Boolean) {
    // شفق کم‌رنگ شمالی که آرام نفس می‌کشد
    val a = (0.06f + 0.05f * sin(t * 0.2f)) * (if (dark) 1.4f else 0.8f)
    glow(pxHue(0xFF7C6BFF).copy(alpha = a), Offset(size.width * (0.6f + 0.1f * sin(t * 0.05f)), size.height * 0.2f), size.maxDimension * 0.35f)
    // چراغ چشمک‌زن هواپیما
    val ph = fract(t * 0.012f)
    val p = Offset(size.width * (1.1f - 1.2f * ph), size.height * (0.18f + 0.05f * ph))
    val blink = if ((t * 1.4f % 1f) < 0.15f) 1f else 0.25f
    drawCircle(pxHue(0xFFFF5A5A).copy(alpha = blink), 2.2f * density, p)
    glow(pxHue(0xFFFF5A5A).copy(alpha = blink * 0.4f), p, 9f * density)
    // مهِ نور شهر روی افق
    drawRect(Brush.verticalGradient(listOf(Color.Transparent, pxHue(0xFFFFB070).copy(alpha = if (dark) 0.12f else 0.08f)), size.height * 0.6f, size.height))
}
