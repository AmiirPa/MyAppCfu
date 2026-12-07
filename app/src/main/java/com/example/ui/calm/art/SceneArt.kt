package com.example.ui.calm.art

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.cos
import kotlin.math.sin

/*
 * صحنه‌ها و نشان‌های برداری: صحنهٔ قهرمانی میز مطالعه (روز/شب)، شعلهٔ پیوستگی،
 * نشان افتخار، جام، حالت‌های خالی، هدف تمرین، کتاب ورق‌خور، تقویم برنامه،
 * چرخ‌دنده‌های ابزار، نشانک ذخیره، کاغذ رنگی جشن و آواتار مداری.
 */

/** صحنهٔ قهرمانی میز مطالعه؛ در شب ماه و ستاره، در روز خورشید و ابر. */
@Composable
fun StudyDeskScene(modifier: Modifier = Modifier, night: Boolean = false) {
    if (minimalArtOn()) {
        MinimalGlyphArt(MinimalGlyph.BOOK, MaterialTheme.colorScheme.primary, modifier)
        return
    }
    val p = rememberArtPalette()
    val drift = rememberLoop(12000, still = 0.3f)
    val steam = rememberLoop(2600)
    val sway = rememberBreath(3400)
    Canvas(modifier) {
        val u = size.minDimension
        val w = size.width
        val h = size.height
        // آسمان: خورشید یا ماه
        val sky = Offset(w * 0.78f, h * 0.24f)
        if (night) {
            drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF3C4).copy(alpha = 0.55f), Color.Transparent), sky, u * 0.30f), u * 0.30f, sky)
            drawCircle(Color(0xFFFFF3C4), u * 0.10f, sky)
            val bite = Offset(sky.x + u * 0.045f, sky.y - u * 0.03f)
            drawCircle(Color(0xFF1E2A4A).copy(alpha = 0.85f), u * 0.085f, bite)
        } else {
            drawCircle(Brush.radialGradient(listOf(Color(0xFFFFC857).copy(alpha = 0.6f), Color.Transparent), sky, u * 0.34f), u * 0.34f, sky)
            drawCircle(Color(0xFFFFB627), u * 0.10f, sky)
        }
        // ابرهای لغزان
        val cloudX = (drift.value * 1.4f % 1.4f - 0.2f) * w
        listOf(0f to 0.16f, 0.55f to 0.34f).forEach { (dx, y) ->
            val x = ((cloudX + dx * w) % (w * 1.4f)) - w * 0.1f
            val cy = h * y
            val cc = Color.White.copy(alpha = if (night) 0.10f else 0.55f)
            drawCircle(cc, u * 0.06f, Offset(x, cy))
            drawCircle(cc, u * 0.08f, Offset(x + u * 0.08f, cy - u * 0.03f))
            drawCircle(cc, u * 0.055f, Offset(x + u * 0.17f, cy))
            drawRoundRect(cc, Offset(x - u * 0.02f, cy), Size(u * 0.22f, u * 0.05f), CornerRadius(u * 0.03f))
        }
        // میز
        val deskY = h * 0.80f
        drawRoundRect(p.accent.mix(p.ink, 0.35f), Offset(w * 0.04f, deskY), Size(w * 0.92f, u * 0.05f), CornerRadius(u * 0.02f))
        // دسته کتاب
        val bookColors = listOf(p.accent, p.accent2, p.accent.mix(p.accent2, 0.5f))
        bookColors.forEachIndexed { i, bc ->
            val bw = u * (0.42f - i * 0.05f)
            val bh = u * 0.075f
            val bx = w * 0.10f + i * u * 0.02f
            val by = deskY - bh * (i + 1)
            drawRoundRect(bc, Offset(bx, by), Size(bw, bh - u * 0.008f), CornerRadius(u * 0.012f))
            drawLine(p.paper.copy(alpha = 0.7f), Offset(bx + bw * 0.08f, by + bh * 0.45f), Offset(bx + bw * 0.6f, by + bh * 0.45f), u * 0.008f, StrokeCap.Round)
        }
        // لیوان چای با بخار
        val cupX = w * 0.62f
        val cupTop = deskY - u * 0.16f
        drawRoundRect(p.paper, Offset(cupX, cupTop), Size(u * 0.13f, u * 0.16f), CornerRadius(u * 0.03f))
        drawRoundRect(p.accent2, Offset(cupX, cupTop), Size(u * 0.13f, u * 0.16f), CornerRadius(u * 0.03f), style = Stroke(u * 0.012f))
        drawRect(Color(0xFFB45309).copy(alpha = 0.8f), Offset(cupX + u * 0.012f, cupTop + u * 0.03f), Size(u * 0.106f, u * 0.05f))
        drawArc(p.accent2, -90f, 180f, false, Offset(cupX + u * 0.10f, cupTop + u * 0.04f), Size(u * 0.07f, u * 0.07f), style = Stroke(u * 0.012f))
        for (k in 0 until 3) {
            val ph = (steam.value + k / 3f) % 1f
            val sx = cupX + u * (0.03f + k * 0.035f)
            val sp = Path().apply {
                moveTo(sx, cupTop - u * 0.02f)
                cubicTo(sx - u * 0.025f, cupTop - u * 0.06f, sx + u * 0.025f, cupTop - u * 0.09f, sx, cupTop - u * 0.13f)
            }
            translate(top = -u * 0.04f * ph) {
                drawPath(sp, p.ink.copy(alpha = 0.25f * (1f - ph)), style = Stroke(u * 0.01f, cap = StrokeCap.Round))
            }
        }
        // گلدان گیاه با برگ‌های تاب‌خور
        val potX = w * 0.84f
        val potTop = deskY - u * 0.10f
        val pot = Path().apply {
            moveTo(potX - u * 0.06f, potTop); lineTo(potX + u * 0.06f, potTop); lineTo(potX + u * 0.045f, deskY); lineTo(potX - u * 0.045f, deskY); close()
        }
        drawPath(pot, Color(0xFFC2410C).copy(alpha = 0.85f))
        rotate(-8f + 16f * sway.value, Offset(potX, potTop)) {
            for (k in -1..1) {
                val leaf = Path().apply {
                    moveTo(potX, potTop)
                    quadraticTo(potX + k * u * 0.10f, potTop - u * 0.10f, potX + k * u * 0.06f, potTop - u * (0.20f - abs1(k) * 0.05f))
                    quadraticTo(potX + k * u * 0.01f, potTop - u * 0.08f, potX, potTop)
                    close()
                }
                drawPath(leaf, Color(0xFF16A34A).copy(alpha = 0.9f))
            }
        }
    }
}

private fun abs1(k: Int): Float = if (k == 0) 0f else 1f

/** شعلهٔ پیوستگی با لرزش و تغییر شکل (morph) لایه‌ای. */
@Composable
fun StreakFlame(modifier: Modifier = Modifier, lit: Boolean = true) {
    if (minimalArtOn()) {
        MinimalGlyphArt(MinimalGlyph.STREAK, if (lit) Color(0xFFEA580C) else Color(0xFF94A3B8).copy(alpha = 0.6f), modifier)
        return
    }
    val f = rememberLoop(900, reverse = true, easing = FastOutSlowInEasing, still = 0.5f)
    val g = rememberLoop(1300, reverse = true, still = 0.5f)
    Canvas(modifier) {
        val u = size.minDimension
        val cx = center.x
        val base = size.height * 0.92f
        fun flame(scaleW: Float, scaleH: Float, lean: Float): Path = Path().apply {
            val hgt = u * 0.80f * scaleH
            val wid = u * 0.34f * scaleW
            moveTo(cx, base)
            cubicTo(cx - wid * 1.2f, base - hgt * 0.15f, cx - wid * 0.9f, base - hgt * 0.65f, cx + lean, base - hgt)
            cubicTo(cx + wid * 0.6f, base - hgt * 0.6f, cx + wid * 1.25f, base - hgt * 0.2f, cx, base)
            close()
        }
        if (!lit) {
            drawPath(flame(1f, 1f, 0f), Color(0xFF94A3B8).copy(alpha = 0.5f))
            return@Canvas
        }
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFF8A00).copy(alpha = 0.35f), Color.Transparent), Offset(cx, base - u * 0.35f), u * 0.5f), u * 0.5f, Offset(cx, base - u * 0.35f))
        drawPath(
            flame(1f + 0.05f * f.value, 0.95f + 0.08f * g.value, u * (0.04f * f.value - 0.02f)),
            Brush.verticalGradient(listOf(Color(0xFFFFD166), Color(0xFFFF7A00), Color(0xFFE63946)), base - u * 0.8f, base)
        )
        drawPath(
            flame(0.55f, 0.55f + 0.08f * f.value, -u * 0.02f * g.value),
            Brush.verticalGradient(listOf(Color(0xFFFFF4C2), Color(0xFFFFC14D)), base - u * 0.5f, base)
        )
    }
}

/** نشان افتخار شش‌ضلعی با درخشش لغزان و روبان. */
@Composable
fun AchievementBadge(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.tertiary, earned: Boolean = true) {
    if (minimalArtOn()) {
        MinimalGlyphArt(MinimalGlyph.COMPLETE, if (earned) color else color.copy(alpha = 0.35f), modifier)
        return
    }
    val shine = rememberLoop(2800, still = 0.5f, delayMillis = 400)
    Canvas(modifier) {
        val u = size.minDimension
        val c = Offset(center.x, center.y - u * 0.06f)
        val hex = Path().apply {
            for (k in 0 until 6) {
                val a = (k * 60f - 90f) * (Math.PI / 180f).toFloat()
                val r = u * 0.34f
                if (k == 0) moveTo(c.x + r * cos(a), c.y + r * sin(a)) else lineTo(c.x + r * cos(a), c.y + r * sin(a))
            }
            close()
        }
        val base = if (earned) color else Color(0xFF94A3B8)
        // روبان‌ها
        val rib = Path().apply {
            moveTo(c.x - u * 0.16f, c.y + u * 0.18f); lineTo(c.x - u * 0.22f, c.y + u * 0.48f); lineTo(c.x - u * 0.12f, c.y + u * 0.42f)
            lineTo(c.x - u * 0.04f, c.y + u * 0.50f); lineTo(c.x, c.y + u * 0.24f); close()
            moveTo(c.x + u * 0.16f, c.y + u * 0.18f); lineTo(c.x + u * 0.22f, c.y + u * 0.48f); lineTo(c.x + u * 0.12f, c.y + u * 0.42f)
            lineTo(c.x + u * 0.04f, c.y + u * 0.50f); lineTo(c.x, c.y + u * 0.24f); close()
        }
        drawPath(rib, base.mix(Color.Black, 0.25f))
        drawPath(hex, Brush.linearGradient(listOf(base.mix(Color.White, 0.35f), base, base.mix(Color.Black, 0.2f)), Offset(c.x - u * 0.3f, c.y - u * 0.3f), Offset(c.x + u * 0.3f, c.y + u * 0.3f)))
        drawPath(hex, Color.White.copy(alpha = 0.5f), style = Stroke(u * 0.02f, join = StrokeJoin.Round))
        // ستاره داخل نشان
        val star = Path().apply {
            for (k in 0 until 10) {
                val r = if (k % 2 == 0) u * 0.15f else u * 0.065f
                val a = (k * 36f - 90f) * (Math.PI / 180f).toFloat()
                if (k == 0) moveTo(c.x + r * cos(a), c.y + r * sin(a)) else lineTo(c.x + r * cos(a), c.y + r * sin(a))
            }
            close()
        }
        drawPath(star, Color.White.copy(alpha = 0.92f))
        // درخشش لغزان مورب
        if (earned) {
            clipRect(c.x - u * 0.34f, c.y - u * 0.34f, c.x + u * 0.34f, c.y + u * 0.34f) {
                val x = c.x - u * 0.6f + shine.value * u * 1.2f
                rotate(25f, c) {
                    drawRect(Color.White.copy(alpha = 0.28f), Offset(x, c.y - u * 0.6f), Size(u * 0.08f, u * 1.2f))
                }
            }
        }
    }
}

/** جام قهرمانی با پرش آرام و جرقه. */
@Composable
fun TrophyArt(modifier: Modifier = Modifier) {
    if (minimalArtOn()) {
        MinimalGlyphArt(MinimalGlyph.COMPLETE, Color(0xFFD97706), modifier)
        return
    }
    val bounce = rememberBreath(1500)
    val tw = rememberLoop(2000)
    val gold = Color(0xFFF5B301)
    Canvas(modifier) {
        val u = size.minDimension
        translate(top = -u * 0.04f * bounce.value) {
            val cup = Path().apply {
                moveTo(center.x - u * 0.22f, center.y - u * 0.28f)
                lineTo(center.x + u * 0.22f, center.y - u * 0.28f)
                cubicTo(center.x + u * 0.22f, center.y + u * 0.02f, center.x + u * 0.08f, center.y + u * 0.08f, center.x, center.y + u * 0.08f)
                cubicTo(center.x - u * 0.08f, center.y + u * 0.08f, center.x - u * 0.22f, center.y + u * 0.02f, center.x - u * 0.22f, center.y - u * 0.28f)
                close()
            }
            drawArc(gold, 90f, 180f, false, Offset(center.x - u * 0.34f, center.y - u * 0.24f), Size(u * 0.18f, u * 0.18f), style = Stroke(u * 0.03f))
            drawArc(gold, -90f, 180f, false, Offset(center.x + u * 0.16f, center.y - u * 0.24f), Size(u * 0.18f, u * 0.18f), style = Stroke(u * 0.03f))
            drawPath(cup, Brush.horizontalGradient(listOf(Color(0xFFFFE08A), gold, Color(0xFFC98A00))))
            drawRect(gold.mix(Color.Black, 0.15f), Offset(center.x - u * 0.04f, center.y + u * 0.08f), Size(u * 0.08f, u * 0.12f))
            drawRoundRect(gold.mix(Color.Black, 0.25f), Offset(center.x - u * 0.16f, center.y + u * 0.20f), Size(u * 0.32f, u * 0.08f), CornerRadius(u * 0.02f))
        }
        listOf(Offset(-0.34f, -0.36f), Offset(0.36f, -0.30f), Offset(0.30f, 0.12f)).forEachIndexed { i, o ->
            val k = 0.5f + 0.5f * sin((tw.value + i * 0.3f) * TAU)
            val pc = Offset(center.x + u * o.x, center.y + u * o.y)
            val r = u * 0.04f * k
            drawLine(gold, Offset(pc.x - r, pc.y), Offset(pc.x + r, pc.y), u * 0.012f, StrokeCap.Round)
            drawLine(gold, Offset(pc.x, pc.y - r), Offset(pc.x, pc.y + r), u * 0.012f, StrokeCap.Round)
        }
    }
}

/** حالت خالی: ذره‌بین که روی برگه‌ها می‌گردد. */
@Composable
fun EmptySearchArt(modifier: Modifier = Modifier) {
    if (minimalArtOn()) {
        MinimalGlyphArt(MinimalGlyph.EMPTY, MaterialTheme.colorScheme.onSurfaceVariant, modifier)
        return
    }
    val p = rememberArtPalette()
    val t = rememberLoop(4000, still = 0.25f)
    Canvas(modifier) {
        val u = size.minDimension
        glowDisc(p)
        // برگه‌ها
        for (i in 0 until 3) {
            rotate(-8f + i * 8f, center) {
                drawRoundRect(p.paper, Offset(center.x - u * 0.2f, center.y - u * 0.26f), Size(u * 0.4f, u * 0.5f), CornerRadius(u * 0.04f))
                drawRoundRect(p.accent.copy(alpha = 0.3f), Offset(center.x - u * 0.2f, center.y - u * 0.26f), Size(u * 0.4f, u * 0.5f), CornerRadius(u * 0.04f), style = Stroke(u * 0.01f))
            }
        }
        for (l in 0 until 4) drawLine(p.ink.copy(alpha = 0.18f), Offset(center.x - u * 0.13f, center.y - u * 0.14f + l * u * 0.08f), Offset(center.x + u * 0.13f, center.y - u * 0.14f + l * u * 0.08f), u * 0.014f, StrokeCap.Round)
        // ذره‌بین در مسیر بیضوی
        val a = t.value * TAU
        val mc = Offset(center.x + u * 0.12f * cos(a), center.y + u * 0.08f * sin(a))
        drawCircle(p.paper.copy(alpha = 0.6f), u * 0.11f, mc)
        drawCircle(p.accent, u * 0.11f, mc, style = Stroke(u * 0.025f))
        drawLine(p.accent, Offset(mc.x + u * 0.08f, mc.y + u * 0.08f), Offset(mc.x + u * 0.18f, mc.y + u * 0.18f), u * 0.04f, StrokeCap.Round)
    }
}

/** حالت خالی آرام: جعبهٔ باز با ستاره‌ای که از آن بالا می‌آید. */
@Composable
fun EmptyBoxArt(modifier: Modifier = Modifier) {
    if (minimalArtOn()) {
        MinimalGlyphArt(MinimalGlyph.EMPTY, MaterialTheme.colorScheme.onSurfaceVariant, modifier)
        return
    }
    val p = rememberArtPalette()
    val rise = rememberLoop(3000, easing = LinearOutSlowInEasing, still = 0.6f)
    Canvas(modifier) {
        val u = size.minDimension
        glowDisc(p)
        val by = center.y + u * 0.05f
        val sy = by - u * 0.05f - u * 0.30f * rise.value
        drawCircle(p.accent2.copy(alpha = 1f - rise.value * 0.6f), u * 0.04f, Offset(center.x, sy))
        drawRoundRect(p.accent.copy(alpha = 0.85f), Offset(center.x - u * 0.24f, by), Size(u * 0.48f, u * 0.26f), CornerRadius(u * 0.03f))
        val flapL = Path().apply { moveTo(center.x - u * 0.24f, by); lineTo(center.x - u * 0.34f, by - u * 0.10f); lineTo(center.x - u * 0.08f, by - u * 0.10f); lineTo(center.x, by); close() }
        val flapR = Path().apply { moveTo(center.x + u * 0.24f, by); lineTo(center.x + u * 0.34f, by - u * 0.10f); lineTo(center.x + u * 0.08f, by - u * 0.10f); lineTo(center.x, by); close() }
        drawPath(flapL, p.accent.mix(p.ink, 0.2f))
        drawPath(flapR, p.accent.mix(p.ink, 0.2f))
        drawLine(p.paper.copy(alpha = 0.6f), Offset(center.x - u * 0.12f, by + u * 0.13f), Offset(center.x + u * 0.12f, by + u * 0.13f), u * 0.02f, StrokeCap.Round)
    }
}

/** هدف تمرین: پیکان که در حلقه به سیبل می‌نشیند و موج ضربه می‌دهد. */
@Composable
fun PracticeTargetArt(modifier: Modifier = Modifier) {
    if (minimalArtOn()) {
        MinimalGlyphArt(MinimalGlyph.QUIZ, MaterialTheme.colorScheme.primary, modifier)
        return
    }
    val p = rememberArtPalette()
    val t = rememberLoop(2600, still = 1f)
    Canvas(modifier) {
        val u = size.minDimension
        val c = Offset(center.x - u * 0.05f, center.y)
        val rings = listOf(0.36f, 0.27f, 0.18f, 0.09f)
        rings.forEachIndexed { i, r ->
            drawCircle(if (i % 2 == 0) p.accent else p.paper, u * r, c)
        }
        drawCircle(p.accent2, u * 0.05f, c)
        val fly = (t.value / 0.45f).coerceIn(0f, 1f)
        val hit = ((t.value - 0.45f) / 0.55f).coerceIn(0f, 1f)
        if (hit > 0f) drawCircle(p.accent2.copy(alpha = 0.5f * (1f - hit)), u * (0.05f + 0.35f * hit), c, style = Stroke(u * 0.015f))
        val start = Offset(size.width + u * 0.2f, c.y - u * 0.35f)
        val tip = Offset(start.x + (c.x - start.x) * fly, start.y + (c.y - start.y) * fly)
        val dir = Offset(c.x - start.x, c.y - start.y)
        val len = kotlin.math.sqrt(dir.x * dir.x + dir.y * dir.y)
        val nx = dir.x / len
        val ny = dir.y / len
        val tail = Offset(tip.x - nx * u * 0.36f, tip.y - ny * u * 0.36f)
        drawLine(p.ink.copy(alpha = 0.8f), tail, tip, u * 0.02f, StrokeCap.Round)
        drawLine(p.accent2, tail, Offset(tail.x - ny * u * 0.05f + nx * u * 0.06f, tail.y + nx * u * 0.05f + ny * u * 0.06f), u * 0.02f, StrokeCap.Round)
        drawLine(p.accent2, tail, Offset(tail.x + ny * u * 0.05f + nx * u * 0.06f, tail.y - nx * u * 0.05f + ny * u * 0.06f), u * 0.02f, StrokeCap.Round)
    }
}

/** کتاب باز با صفحه‌ای که ورق می‌خورد. */
@Composable
fun PageFlipBookArt(modifier: Modifier = Modifier, accent: Color = MaterialTheme.colorScheme.primary) {
    if (minimalArtOn()) {
        MinimalGlyphArt(MinimalGlyph.BOOK, accent, modifier)
        return
    }
    val p = rememberArtPalette(accent)
    val flip = rememberLoop(3200, easing = FastOutSlowInEasing, still = 0.0f)
    Canvas(modifier) {
        val u = size.minDimension
        glowDisc(p)
        val cx = center.x
        val top = center.y - u * 0.20f
        val bot = center.y + u * 0.22f
        drawRoundRect(p.accent, Offset(cx - u * 0.40f, top - u * 0.02f), Size(u * 0.80f, bot - top + u * 0.06f), CornerRadius(u * 0.04f))
        drawRect(p.paper, Offset(cx - u * 0.37f, top), Size(u * 0.36f, bot - top))
        drawRect(p.paper, Offset(cx + u * 0.01f, top), Size(u * 0.36f, bot - top))
        for (l in 0 until 4) {
            val y = top + u * 0.08f + l * u * 0.08f
            drawLine(p.ink.copy(alpha = 0.15f), Offset(cx - u * 0.32f, y), Offset(cx - u * 0.06f, y), u * 0.012f, StrokeCap.Round)
            drawLine(p.ink.copy(alpha = 0.15f), Offset(cx + u * 0.06f, y), Offset(cx + u * 0.32f, y), u * 0.012f, StrokeCap.Round)
        }
        // صفحهٔ در حال ورق خوردن (عرض کوسینوسی)
        val k = cos(flip.value * Math.PI.toFloat())
        val pw = u * 0.36f * k
        val left = if (pw >= 0) cx else cx + pw
        drawRect(p.paper.mix(p.accent, 0.08f), Offset(left, top), Size(kotlin.math.abs(pw), bot - top))
        drawRect(p.accent.copy(alpha = 0.25f), Offset(left, top), Size(kotlin.math.abs(pw), bot - top), style = Stroke(u * 0.006f))
        drawLine(p.accent.mix(p.ink, 0.3f), Offset(cx, top), Offset(cx, bot), u * 0.012f)
    }
}

/** تقویم برنامه با تیکی که خودش کشیده می‌شود. */
@Composable
fun PlannerCalendarArt(modifier: Modifier = Modifier) {
    if (minimalArtOn()) {
        MinimalGlyphArt(MinimalGlyph.STREAK, MaterialTheme.colorScheme.primary, modifier)
        return
    }
    val p = rememberArtPalette()
    val t = rememberLoop(2800, easing = FastOutSlowInEasing, still = 1f)
    Canvas(modifier) {
        val u = size.minDimension
        glowDisc(p)
        val tl = Offset(center.x - u * 0.30f, center.y - u * 0.26f)
        val sz = Size(u * 0.60f, u * 0.56f)
        drawRoundRect(p.paper, tl, sz, CornerRadius(u * 0.06f))
        drawRoundRect(p.accent, tl, Size(sz.width, u * 0.14f), CornerRadius(u * 0.06f))
        drawRect(p.accent, Offset(tl.x, tl.y + u * 0.08f), Size(sz.width, u * 0.06f))
        drawRoundRect(p.accent.copy(alpha = 0.4f), tl, sz, CornerRadius(u * 0.06f), style = Stroke(u * 0.012f))
        for (r in 0 until 3) for (c in 0 until 4) {
            drawCircle(p.ink.copy(alpha = 0.15f), u * 0.025f, Offset(tl.x + u * (0.09f + c * 0.14f), tl.y + u * (0.22f + r * 0.11f)))
        }
        for (k in 0 until 2) drawRoundRect(p.accent.mix(p.ink, 0.3f), Offset(tl.x + u * (0.14f + k * 0.28f), tl.y - u * 0.05f), Size(u * 0.04f, u * 0.10f), CornerRadius(u * 0.02f))
        val check = Path().apply {
            moveTo(center.x - u * 0.10f, center.y + u * 0.12f)
            lineTo(center.x - u * 0.02f, center.y + u * 0.20f)
            lineTo(center.x + u * 0.14f, center.y + u * 0.02f)
        }
        drawTrimmed(check, t.value, p.accent2, u * 0.045f)
    }
}

/** دو چرخ‌دندهٔ درگیر که در خلاف جهت هم می‌چرخند. */
@Composable
fun GearsArt(modifier: Modifier = Modifier) {
    if (minimalArtOn()) {
        MinimalGlyphArt(MinimalGlyph.BOOK, MaterialTheme.colorScheme.primary, modifier)
        return
    }
    val p = rememberArtPalette()
    val r = rememberLoop(8000, still = 0.1f)
    Canvas(modifier) {
        val u = size.minDimension
        glowDisc(p)
        fun gear(c: Offset, radius: Float, teeth: Int, color: Color, deg: Float) {
            rotate(deg, c) {
                val path = Path()
                val steps = teeth * 4
                for (k in 0 until steps) {
                    val a = k * TAU / steps
                    val rr = if ((k / 2) % 2 == 0) radius else radius * 0.80f
                    val x = c.x + rr * cos(a)
                    val y = c.y + rr * sin(a)
                    if (k == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(path, color)
                drawCircle(p.paper, radius * 0.35f, c)
            }
        }
        gear(Offset(center.x - u * 0.12f, center.y - u * 0.06f), u * 0.22f, 10, p.accent, r.value * 360f)
        gear(Offset(center.x + u * 0.20f, center.y + u * 0.18f), u * 0.14f, 7, p.accent2, -r.value * 360f * (10f / 7f) + 12f)
    }
}

/** نشانک ذخیره با قلب تپنده. */
@Composable
fun BookmarkHeartArt(modifier: Modifier = Modifier) {
    if (minimalArtOn()) {
        MinimalGlyphArt(MinimalGlyph.BOOK, MaterialTheme.colorScheme.primary, modifier)
        return
    }
    val p = rememberArtPalette()
    val beat = rememberLoop(1200, still = 0.3f)
    val bob = rememberBreath(2600)
    Canvas(modifier) {
        val u = size.minDimension
        glowDisc(p)
        translate(top = -u * 0.03f * bob.value) {
            val bm = Path().apply {
                moveTo(center.x - u * 0.20f, center.y - u * 0.32f)
                lineTo(center.x + u * 0.20f, center.y - u * 0.32f)
                lineTo(center.x + u * 0.20f, center.y + u * 0.34f)
                lineTo(center.x, center.y + u * 0.20f)
                lineTo(center.x - u * 0.20f, center.y + u * 0.34f)
                close()
            }
            drawPath(bm, Brush.verticalGradient(listOf(p.accent, p.accent.mix(p.ink, 0.25f))))
            val k = 1f + 0.18f * kotlin.math.max(0f, sin(beat.value * TAU * 2f)) * (if (beat.value < 0.5f) 1f else 0f)
            scale(k, Offset(center.x, center.y - u * 0.06f)) {
                val hc = Offset(center.x, center.y - u * 0.06f)
                val heart = Path().apply {
                    moveTo(hc.x, hc.y + u * 0.10f)
                    cubicTo(hc.x - u * 0.16f, hc.y - u * 0.02f, hc.x - u * 0.08f, hc.y - u * 0.14f, hc.x, hc.y - u * 0.05f)
                    cubicTo(hc.x + u * 0.08f, hc.y - u * 0.14f, hc.x + u * 0.16f, hc.y - u * 0.02f, hc.x, hc.y + u * 0.10f)
                    close()
                }
                drawPath(heart, Color.White.copy(alpha = 0.95f))
            }
        }
    }
}

/** کاغذ رنگی جشن که آرام فرو می‌ریزد و می‌چرخد. */
@Composable
fun ConfettiArt(modifier: Modifier = Modifier, count: Int = 22) {
    if (minimalArtOn()) return
    val p = rememberArtPalette()
    val t = rememberLoop(5000)
    val seeds = remember(count) {
        val rnd = java.util.Random(11)
        List(count) { floatArrayOf(rnd.nextFloat(), rnd.nextFloat(), rnd.nextFloat(), 0.6f + rnd.nextFloat() * 0.8f) }
    }
    val palette = remember(p) { listOf(p.accent, p.accent2, Color(0xFFF43F5E), Color(0xFF22C55E), Color(0xFF3B82F6)) }
    Canvas(modifier) {
        seeds.forEachIndexed { i, s ->
            val prog = (t.value * s[3] + s[1]) % 1f
            val x = size.width * s[0] + 14f * sin((prog * 3f + s[2]) * TAU)
            val y = size.height * (prog * 1.2f - 0.1f)
            rotate(prog * 720f * (if (i % 2 == 0) 1 else -1), Offset(x, y)) {
                drawRect(palette[i % palette.size].copy(alpha = 0.85f), Offset(x - 5f, y - 3f), Size(10f, 6f))
            }
        }
    }
}

/** آواتار با حلقه‌های مداری و هالهٔ تپنده. */
@Composable
fun AvatarOrbitArt(initial: String, modifier: Modifier = Modifier) {
    if (minimalArtOn()) {
        // مینیمال: فقط حرف اول روی سطح تخت، بدون مدار و هاله
        Box(modifier, contentAlignment = Alignment.Center) {
            androidx.compose.material3.Text(
                text = initial,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        return
    }
    val c = MaterialTheme.colorScheme
    val pulse = rememberBreath(2400)
    Box(modifier, contentAlignment = Alignment.Center) {
        OrbitRings(Modifier.fillMaxSize(), c.primary)
        Canvas(Modifier.fillMaxSize()) {
            val u = size.minDimension
            drawCircle(c.primary.copy(alpha = 0.15f + 0.1f * pulse.value), u * (0.34f + 0.02f * pulse.value), center)
            drawCircle(Brush.linearGradient(listOf(c.primary, c.tertiary)), u * 0.28f, center)
        }
        androidx.compose.material3.Text(
            text = initial,
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White
        )
    }
}


/** نقاط بارگذاری که به‌ترتیب بالا می‌پرند. */
@Composable
fun BouncingDots(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary) {
    val t = rememberLoop(1100, still = 0.2f)
    Canvas(modifier) {
        val r = size.height * 0.16f
        for (i in 0 until 3) {
            val k = kotlin.math.max(0f, sin((t.value - i * 0.15f) * TAU))
            drawCircle(color.copy(alpha = 0.5f + 0.5f * k), r, Offset(size.width * (0.25f + i * 0.25f), size.height * 0.6f - k * size.height * 0.3f))
        }
    }
}
