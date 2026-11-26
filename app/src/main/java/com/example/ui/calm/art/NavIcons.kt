package com.example.ui.calm.art

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.cos
import kotlin.math.sin

/*
 * آیکون‌های برداری اختصاصی نوار ناوبری. [progress] از ۰ (غیرفعال، خطی) تا ۱ (فعال، توپر)
 * متحرک می‌شود؛ هر آیکون هنگام فعال شدن حرکت مخصوص خودش را دارد
 * (چرخش پرتوهای خورشید، تیک تقویم، باز شدن کتاب، چرخش مداد، بزرگ شدن سر).
 */
enum class NavGlyph { TODAY, PLAN, SUBJECTS, PRACTICE, TOOLS, ME }

@Composable
fun NavGlyphIcon(glyph: NavGlyph, progress: Float, color: Color, accent: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val s = size.minDimension
        val w = s * 0.085f
        val stroke = Stroke(w, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (glyph) {
            NavGlyph.TODAY -> drawSun(s, progress, color, accent, stroke)
            NavGlyph.PLAN -> drawPlan(s, progress, color, accent, stroke)
            NavGlyph.SUBJECTS -> drawBook(s, progress, color, accent, stroke)
            NavGlyph.PRACTICE -> drawPencil(s, progress, color, accent, stroke)
            NavGlyph.TOOLS -> drawGrid(s, progress, color, accent, stroke)
            NavGlyph.ME -> drawPerson(s, progress, color, accent, stroke)
        }
    }
}

private fun DrawScope.drawSun(s: Float, p: Float, c: Color, a: Color, st: Stroke) {
    val r = s * (0.17f + 0.03f * p)
    if (p > 0f) drawCircle(a.copy(alpha = p), r, center)
    drawCircle(c, r, center, style = st)
    rotate(p * 45f, center) {
        for (k in 0 until 8) {
            val ang = k * TAU / 8
            val r1 = s * 0.31f
            val r2 = s * (0.40f + 0.04f * p)
            drawLine(c, Offset(center.x + r1 * cos(ang), center.y + r1 * sin(ang)), Offset(center.x + r2 * cos(ang), center.y + r2 * sin(ang)), st.width, StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawPlan(s: Float, p: Float, c: Color, a: Color, st: Stroke) {
    val tl = Offset(s * 0.14f, s * 0.20f)
    val sz = Size(s * 0.72f, s * 0.66f)
    if (p > 0f) drawRoundRect(a.copy(alpha = p), tl, sz, CornerRadius(s * 0.14f))
    drawRoundRect(c, tl, sz, CornerRadius(s * 0.14f), style = st)
    drawLine(c, Offset(s * 0.34f, s * 0.12f), Offset(s * 0.34f, s * 0.28f), st.width, StrokeCap.Round)
    drawLine(c, Offset(s * 0.66f, s * 0.12f), Offset(s * 0.66f, s * 0.28f), st.width, StrokeCap.Round)
    val check = Path().apply {
        moveTo(s * 0.34f, s * 0.54f); lineTo(s * 0.46f, s * 0.66f); lineTo(s * 0.68f, s * 0.44f)
    }
    if (p > 0.05f) drawTrimmed(check, p, c, st.width) else drawLine(c, Offset(s * 0.30f, s * 0.48f), Offset(s * 0.70f, s * 0.48f), st.width, StrokeCap.Round)
}

private fun DrawScope.drawBook(s: Float, p: Float, c: Color, a: Color, st: Stroke) {
    val open = 0.04f * p
    val left = Path().apply {
        moveTo(s * 0.5f, s * 0.28f)
        quadraticTo(s * 0.32f, s * (0.18f - open), s * 0.12f, s * 0.24f)
        lineTo(s * 0.12f, s * 0.78f)
        quadraticTo(s * 0.32f, s * 0.72f, s * 0.5f, s * 0.82f)
        close()
    }
    val right = Path().apply {
        moveTo(s * 0.5f, s * 0.28f)
        quadraticTo(s * 0.68f, s * (0.18f - open), s * 0.88f, s * 0.24f)
        lineTo(s * 0.88f, s * 0.78f)
        quadraticTo(s * 0.68f, s * 0.72f, s * 0.5f, s * 0.82f)
        close()
    }
    if (p > 0f) {
        drawPath(left, a.copy(alpha = p))
        drawPath(right, a.copy(alpha = p * 0.7f))
    }
    drawPath(left, c, style = st)
    drawPath(right, c, style = st)
}

private fun DrawScope.drawPencil(s: Float, p: Float, c: Color, a: Color, st: Stroke) {
    rotate(-45f + p * -10f, center) {
        val body = Path().apply {
            moveTo(s * 0.38f, s * 0.12f)
            lineTo(s * 0.62f, s * 0.12f)
            lineTo(s * 0.62f, s * 0.68f)
            lineTo(s * 0.50f, s * 0.90f)
            lineTo(s * 0.38f, s * 0.68f)
            close()
        }
        if (p > 0f) drawPath(body, a.copy(alpha = p))
        drawPath(body, c, style = st)
        drawLine(c, Offset(s * 0.38f, s * 0.26f), Offset(s * 0.62f, s * 0.26f), st.width, StrokeCap.Round)
    }
}

private fun DrawScope.drawPerson(s: Float, p: Float, c: Color, a: Color, st: Stroke) {
    val head = Offset(s * 0.5f, s * 0.34f)
    val hr = s * (0.15f + 0.02f * p)
    if (p > 0f) drawCircle(a.copy(alpha = p), hr, head)
    drawCircle(c, hr, head, style = st)
    val body = Path().apply {
        moveTo(s * 0.18f, s * 0.86f)
        cubicTo(s * 0.20f, s * 0.60f, s * 0.80f, s * 0.60f, s * 0.82f, s * 0.86f)
    }
    if (p > 0f) {
        val fill = Path().apply { addPath(body); close() }
        drawPath(fill, a.copy(alpha = p))
    }
    drawPath(body, c, style = st)
}

/** شبکهٔ چهارخانه (ابزارها)؛ هنگام انتخاب، خانه‌ها کمی می‌چرخند و پر می‌شوند. */
private fun DrawScope.drawGrid(s: Float, p: Float, c: Color, a: Color, st: Stroke) {
    val cell = s * 0.30f
    val gap = s * 0.10f
    val start = (s - cell * 2 - gap) / 2f
    for (r in 0 until 2) for (col in 0 until 2) {
        val tl = Offset(start + col * (cell + gap), start + r * (cell + gap))
        val center = Offset(tl.x + cell / 2, tl.y + cell / 2)
        val angle = if (r == col) 45f * p else 0f
        rotate(angle, center) {
            if (p > 0f) drawRoundRect(a.copy(alpha = p), tl, Size(cell, cell), CornerRadius(cell * 0.3f))
            drawRoundRect(c, tl, Size(cell, cell), CornerRadius(cell * 0.3f), style = st)
        }
    }
}
