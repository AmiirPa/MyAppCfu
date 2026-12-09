package com.example.ui.calm.art

import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/*
 * ─────────────────────────────────────────────────────────────────────────────
 *  نشانه‌های مصوّر کوچک (v7 «فوق‌گرافیکی» — هنر هر بخش)
 * ─────────────────────────────────────────────────────────────────────────────
 *  برای برچسب بخش‌های خوانندهٔ درس (مقدمه، گام، مثال، جمع‌بندی، دام، رمز حافظه، واژه‌نامه،
 *  سؤال پایانی) و کاشی‌های «تمرین و آزمون». هر نشانه حرکت کوچک خودش را دارد و با
 *  «کاهش حرکت» در یک حالت ایستای کامل می‌ماند. رسم با تابع‌های DrawScope کوچک.
 */
enum class GlyphKind { INTRO, STEP, EXAMPLE, SUMMARY, CHECK, TRAP, MEMORY, GLOSSARY, QUIZ, FLASHCARD, ARCHIVE, DIAGNOSTIC, LAB }

/** نشانهٔ متحرک ساده (بدون قاب). */
@Composable
fun AnimatedGlyph(kind: GlyphKind, color: Color, modifier: Modifier = Modifier, color2: Color = MaterialTheme.colorScheme.tertiary) {
    val t = rememberLoop(2800, reverse = true, still = 1f)
    Canvas(modifier.graphicsLayer()) { drawGlyph(kind, t.value, color, color2) }
}

/** نشانه داخل یک دایرهٔ گرادیانی نرم (برای برچسب‌ها). */
@Composable
fun GlyphBadge(kind: GlyphKind, color: Color, size: Dp = 26.dp, modifier: Modifier = Modifier) {
    if (com.example.ui.theme.isMinimalUi()) GlyphBadgeMinimal(kind = kind, color = color, size = size, modifier = modifier) else GlyphBadgeClassic(kind = kind, color = color, size = size, modifier = modifier)
}

@Composable
private fun GlyphBadgeClassic(kind: GlyphKind, color: Color, size: Dp = 26.dp, modifier: Modifier = Modifier) {
    val dark = MaterialTheme.colorScheme.background.red < 0.5f
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(color.copy(alpha = if (dark) 0.38f else 0.22f), color.copy(alpha = 0.06f)))),
        contentAlignment = Alignment.Center
    ) {
        AnimatedGlyph(kind, color, Modifier.size(size * 0.72f))
    }
}

@Composable
private fun GlyphBadgeMinimal(kind: GlyphKind, color: Color, size: Dp = 26.dp, modifier: Modifier = Modifier) {
    // مینیمال گرم: دایرهٔ تخت با زمینهٔ کم‌رنگ همان رنگ و نشانهٔ رنگی (بدون گرادیان).
    val tint = com.example.ui.calm.warmAccent(color)
    Box(
        modifier.size(size).clip(CircleShape).background(com.example.ui.calm.warmTint(tint)),
        contentAlignment = Alignment.Center
    ) {
        AnimatedGlyph(kind, tint, Modifier.size(size * 0.72f))
    }
}

/** کاشی مربعی گرد با نشانه (برای کارت‌های تمرین). */
@Composable
fun GlyphTile(kind: GlyphKind, color: Color, size: Dp = 54.dp, modifier: Modifier = Modifier) {
    if (com.example.ui.theme.isMinimalUi()) GlyphTileMinimal(kind = kind, color = color, size = size, modifier = modifier) else GlyphTileClassic(kind = kind, color = color, size = size, modifier = modifier)
}

@Composable
private fun GlyphTileClassic(kind: GlyphKind, color: Color, size: Dp = 54.dp, modifier: Modifier = Modifier) {
    val dark = MaterialTheme.colorScheme.background.red < 0.5f
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.32f))
            .background(Brush.linearGradient(listOf(color.copy(alpha = if (dark) 0.42f else 0.24f), color.copy(alpha = if (dark) 0.14f else 0.06f)))),
        contentAlignment = Alignment.Center
    ) {
        AnimatedGlyph(kind, color, Modifier.size(size * 0.70f))
    }
}

@Composable
private fun GlyphTileMinimal(kind: GlyphKind, color: Color, size: Dp = 54.dp, modifier: Modifier = Modifier) {
    // مینیمال گرم: کاشی گرد تخت با زمینهٔ کم‌رنگ و نشانهٔ رنگی.
    val tint = com.example.ui.calm.warmAccent(color)
    Box(
        modifier.size(size).clip(RoundedCornerShape(size * 0.3f)).background(com.example.ui.calm.warmTint(tint)),
        contentAlignment = Alignment.Center
    ) {
        AnimatedGlyph(kind, tint, Modifier.size(size * 0.66f))
    }
}

fun DrawScope.drawGlyph(kind: GlyphKind, t: Float, c: Color, c2: Color) {
    when (kind) {
        GlyphKind.INTRO -> glyphIntro(t, c, c2)
        GlyphKind.STEP -> glyphStairs(t, c, c2)
        GlyphKind.EXAMPLE -> glyphBulb(t, c, c2)
        GlyphKind.SUMMARY -> glyphScroll(t, c, c2)
        GlyphKind.CHECK -> glyphTarget(t, c, c2)
        GlyphKind.TRAP -> glyphWarn(t, c, c2)
        GlyphKind.MEMORY -> glyphKnot(t, c, c2)
        GlyphKind.GLOSSARY -> glyphBook(t, c, c2)
        GlyphKind.QUIZ -> glyphChecklist(t, c, c2)
        GlyphKind.FLASHCARD -> glyphCards(t, c, c2)
        GlyphKind.ARCHIVE -> glyphBooklets(t, c, c2)
        GlyphKind.DIAGNOSTIC -> glyphRadar(t, c, c2)
        GlyphKind.LAB -> glyphFlask(t, c, c2)
    }
}

private fun DrawScope.sw(k: Float = 0.085f) = size.minDimension * k

private fun DrawScope.glyphIntro(t: Float, c: Color, c2: Color) {
    // قطب‌نما: عقربه آرام می‌چرخد
    val r = size.minDimension * 0.42f
    drawCircle(c, r, center, style = Stroke(sw()))
    rotate(-20f + 40f * t, center) {
        val p = Path().apply {
            moveTo(center.x, center.y - r * 0.75f); lineTo(center.x + r * 0.22f, center.y); lineTo(center.x, center.y + r * 0.75f); lineTo(center.x - r * 0.22f, center.y); close()
        }
        drawPath(p, c2)
        drawLine(c, Offset(center.x, center.y - r * 0.75f), center, sw(0.07f), StrokeCap.Round)
    }
    drawCircle(c, sw(0.06f), center)
}

private fun DrawScope.glyphStairs(t: Float, c: Color, c2: Color) {
    val u = size.minDimension
    val p = Path().apply {
        moveTo(u * 0.08f, u * 0.88f)
        for (i in 0 until 3) { lineTo(u * (0.08f + i * 0.28f), u * (0.62f - i * 0.25f)); lineTo(u * (0.36f + i * 0.28f), u * (0.62f - i * 0.25f)) }
    }
    drawPath(p, c, style = Stroke(sw(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    // گلولهٔ بالارونده (RTL مهم نیست؛ حرکت عمودی است)
    val step = (t * 2.99f).toInt().coerceIn(0, 2)
    drawCircle(c2, sw(0.11f), Offset(u * (0.22f + step * 0.28f), u * (0.50f - step * 0.25f)))
}

private fun DrawScope.glyphBulb(t: Float, c: Color, c2: Color) {
    val u = size.minDimension
    val bc = Offset(u * 0.5f, u * 0.42f)
    drawCircle(c2.copy(alpha = 0.18f + 0.30f * t), u * 0.40f, bc)
    drawCircle(c, u * 0.26f, bc, style = Stroke(sw()))
    drawLine(c, Offset(u * 0.40f, u * 0.78f), Offset(u * 0.60f, u * 0.78f), sw(), StrokeCap.Round)
    drawLine(c, Offset(u * 0.43f, u * 0.90f), Offset(u * 0.57f, u * 0.90f), sw(), StrokeCap.Round)
    drawLine(c, Offset(u * 0.44f, u * 0.66f), Offset(u * 0.44f, u * 0.74f), sw(0.06f))
    drawLine(c, Offset(u * 0.56f, u * 0.66f), Offset(u * 0.56f, u * 0.74f), sw(0.06f))
}

private fun DrawScope.glyphScroll(t: Float, c: Color, c2: Color) {
    val u = size.minDimension
    drawRoundRect(c, Offset(u * 0.18f, u * 0.14f), Size(u * 0.64f, u * 0.72f), CornerRadius(u * 0.1f), style = Stroke(sw()))
    for (i in 0 until 3) {
        val w = u * (0.40f - i * 0.08f) * (if (i == 2) (0.4f + 0.6f * t) else 1f)
        drawLine(c, Offset(u * 0.30f, u * (0.34f + i * 0.16f)), Offset(u * 0.30f + w, u * (0.34f + i * 0.16f)), sw(0.07f), StrokeCap.Round)
    }
    drawStar(Offset(u * 0.78f, u * 0.20f), u * 0.16f * (0.85f + 0.15f * t), c2)
}

private fun DrawScope.glyphTarget(t: Float, c: Color, c2: Color) {
    val u = size.minDimension
    drawCircle(c, u * 0.42f, center, style = Stroke(sw()))
    drawCircle(c, u * 0.26f, center, style = Stroke(sw()))
    drawCircle(c2, u * 0.10f + u * 0.03f * t, center)
}

private fun DrawScope.glyphWarn(t: Float, c: Color, c2: Color) {
    val u = size.minDimension
    val p = Path().apply { moveTo(u * 0.5f, u * 0.10f); lineTo(u * 0.92f, u * 0.86f); lineTo(u * 0.08f, u * 0.86f); close() }
    drawPath(p, c2.copy(alpha = 0.15f + 0.2f * t))
    drawPath(p, c, style = Stroke(sw(), join = StrokeJoin.Round))
    drawLine(c, Offset(u * 0.5f, u * 0.38f), Offset(u * 0.5f, u * 0.60f), sw(), StrokeCap.Round)
    drawCircle(c, sw(0.06f), Offset(u * 0.5f, u * 0.73f))
}

private fun DrawScope.glyphKnot(t: Float, c: Color, c2: Color) {
    val u = size.minDimension
    rotate(30f * t, center) {
        for (k in 0 until 3) {
            val a = k * TAU / 3f
            val o = Offset(center.x + u * 0.14f * cos(a), center.y + u * 0.14f * sin(a))
            drawCircle(if (k == 0) c2 else c, u * 0.22f, o, style = Stroke(sw(0.075f)))
        }
    }
}

private fun DrawScope.glyphBook(t: Float, c: Color, c2: Color) {
    val u = size.minDimension
    val lift = u * 0.06f * t
    val left = Path().apply { moveTo(u * 0.5f, u * 0.30f); quadraticTo(u * 0.30f, u * 0.18f - lift, u * 0.08f, u * 0.24f - lift); lineTo(u * 0.08f, u * 0.80f); quadraticTo(u * 0.30f, u * 0.74f, u * 0.5f, u * 0.86f); close() }
    val right = Path().apply { moveTo(u * 0.5f, u * 0.30f); quadraticTo(u * 0.70f, u * 0.18f, u * 0.92f, u * 0.24f); lineTo(u * 0.92f, u * 0.80f); quadraticTo(u * 0.70f, u * 0.74f, u * 0.5f, u * 0.86f); close() }
    drawPath(left, c2.copy(alpha = 0.22f)); drawPath(left, c, style = Stroke(sw(0.07f), join = StrokeJoin.Round))
    drawPath(right, c, style = Stroke(sw(0.07f), join = StrokeJoin.Round))
}

private fun DrawScope.glyphChecklist(t: Float, c: Color, c2: Color) {
    val u = size.minDimension
    for (i in 0 until 3) {
        val y = u * (0.22f + i * 0.28f)
        drawRoundRect(c, Offset(u * 0.10f, y - u * 0.09f), Size(u * 0.18f, u * 0.18f), CornerRadius(u * 0.04f), style = Stroke(sw(0.07f)))
        drawLine(c, Offset(u * 0.40f, y), Offset(u * 0.90f, y), sw(0.07f), StrokeCap.Round)
        val shown = t * 3f > i
        if (shown) {
            val tick = Path().apply { moveTo(u * 0.13f, y); lineTo(u * 0.18f, y + u * 0.05f); lineTo(u * 0.27f, y - u * 0.07f) }
            drawPath(tick, c2, style = Stroke(sw(0.08f), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

private fun DrawScope.glyphCards(t: Float, c: Color, c2: Color) {
    val u = size.minDimension
    rotate(-12f, center) { drawRoundRect(c.copy(alpha = 0.35f), Offset(u * 0.20f, u * 0.16f), Size(u * 0.56f, u * 0.70f), CornerRadius(u * 0.08f)) }
    // کارت جلویی با «ورق خوردن» (مقیاس افقی)
    val sx = 0.35f + 0.65f * kotlin.math.abs(cos(t * Math.PI.toFloat()))
    val w = u * 0.56f * sx
    drawRoundRect(c2.copy(alpha = 0.25f), Offset(center.x - w / 2, u * 0.16f), Size(w, u * 0.70f), CornerRadius(u * 0.08f))
    drawRoundRect(c, Offset(center.x - w / 2, u * 0.16f), Size(w, u * 0.70f), CornerRadius(u * 0.08f), style = Stroke(sw(0.075f)))
}

private fun DrawScope.glyphBooklets(t: Float, c: Color, c2: Color) {
    val u = size.minDimension
    for (i in 0 until 3) {
        val y = u * (0.62f - i * 0.2f) - if (i == 2) u * 0.05f * t else 0f
        drawRoundRect(if (i == 2) c2.copy(alpha = 0.3f) else c.copy(alpha = 0.18f), Offset(u * 0.14f, y), Size(u * 0.72f, u * 0.22f), CornerRadius(u * 0.05f))
        drawRoundRect(c, Offset(u * 0.14f, y), Size(u * 0.72f, u * 0.22f), CornerRadius(u * 0.05f), style = Stroke(sw(0.065f)))
    }
}

private fun DrawScope.glyphRadar(t: Float, c: Color, c2: Color) {
    val u = size.minDimension
    drawCircle(c, u * 0.42f, center, style = Stroke(sw(0.06f)))
    drawCircle(c.copy(alpha = 0.5f), u * 0.24f, center, style = Stroke(sw(0.05f)))
    val a = t * TAU
    drawArc(Brush.sweepGradient(listOf(Color.Transparent, c2.copy(alpha = 0.6f)), center), Math.toDegrees(a.toDouble()).toFloat() - 60f, 60f, true, Offset(center.x - u * 0.42f, center.y - u * 0.42f), Size(u * 0.84f, u * 0.84f))
    drawCircle(c2, u * 0.05f, Offset(center.x + u * 0.2f, center.y - u * 0.16f))
}

private fun DrawScope.glyphFlask(t: Float, c: Color, c2: Color) {
    val u = size.minDimension
    val p = Path().apply { moveTo(u * 0.40f, u * 0.10f); lineTo(u * 0.40f, u * 0.40f); lineTo(u * 0.14f, u * 0.86f); lineTo(u * 0.86f, u * 0.86f); lineTo(u * 0.60f, u * 0.40f); lineTo(u * 0.60f, u * 0.10f) }
    val liquid = Path().apply { moveTo(u * 0.27f, u * 0.64f); lineTo(u * 0.73f, u * 0.64f); lineTo(u * 0.86f, u * 0.86f); lineTo(u * 0.14f, u * 0.86f); close() }
    drawPath(liquid, c2.copy(alpha = 0.55f))
    drawPath(p, c, style = Stroke(sw(0.075f), join = StrokeJoin.Round, cap = StrokeCap.Round))
    drawCircle(c2, u * 0.04f, Offset(u * 0.45f, u * (0.60f - 0.25f * t)))
    drawCircle(c2.copy(alpha = 0.7f), u * 0.03f, Offset(u * 0.56f, u * (0.66f - 0.32f * t)))
}

internal fun DrawScope.drawStar(c: Offset, r: Float, color: Color) {
    val p = Path()
    for (k in 0 until 10) {
        val rr = if (k % 2 == 0) r else r * 0.45f
        val a = -TAU / 4f + k * TAU / 10f
        if (k == 0) p.moveTo(c.x + rr * cos(a), c.y + rr * sin(a)) else p.lineTo(c.x + rr * cos(a), c.y + rr * sin(a))
    }
    p.close()
    drawPath(p, color)
}
