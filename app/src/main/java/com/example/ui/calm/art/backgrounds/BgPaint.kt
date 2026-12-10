package com.example.ui.calm.art.backgrounds

import ir.konkur.planner.ui.theme.pxHue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.PI
import kotlin.math.sin

/* ابزارهای رسم مشترک صحنه‌ها (توابع DrawScope معمولی، نه Composable). */

internal const val TWO_PI = (PI * 2).toFloat()

internal fun DrawScope.skyGradient(vararg stops: Pair<Float, Color>) {
    drawRect(Brush.verticalGradient(*stops, startY = 0f, endY = size.height))
}

/** هالهٔ نور نرم (گرادیان شعاعی تا شفاف). */
internal fun DrawScope.glow(color: Color, center: Offset, radius: Float) {
    if (radius <= 1f) return
    drawCircle(Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), center, radius), radius, center)
}

/** تاریکی لبه‌ها برای عمق سینمایی. */
internal fun DrawScope.vignette(strength: Float) {
    val c = Offset(size.width / 2f, size.height * 0.45f)
    drawRect(
        Brush.radialGradient(
            0.55f to Color.Transparent,
            1f to Color.Black.copy(alpha = strength),
            center = c,
            radius = size.maxDimension * 0.75f
        )
    )
}

/** دانهٔ فیلم ایستا؛ بافت کوچک کاشی‌شده. */
internal fun DrawScope.grain(alpha: Float) {
    drawRect(Grain.brush, alpha = alpha, blendMode = BlendMode.SrcOver)
}

/** پردهٔ رنگ تم روی صحنه تا متن و کارت‌ها همیشه خوانا بمانند. */
internal fun DrawScope.veil(color: Color, alpha: Float) {
    if (alpha > 0f) drawRect(color.copy(alpha = alpha))
}

/** ستاره‌های ثابت/چشمک‌زن با هش پایدار. */
internal fun DrawScope.stars(count: Int, t: Float, salt: Int, maxY: Float, alpha: Float, drift: Float = 0f) {
    for (i in 0 until count) {
        val x = fract(h1(i, salt) + drift * (0.3f + h1(i, salt + 5))) * size.width
        val y = h1(i, salt + 1) * size.height * maxY
        val tw = 0.55f + 0.45f * sin(t * (0.8f + 2f * h1(i, salt + 2)) + i)
        val r = 0.6f + 1.6f * h1(i, salt + 3) * h1(i, salt + 3)
        val a = (alpha * tw * (0.4f + 0.6f * h1(i, salt + 4))).coerceIn(0f, 1f)
        drawCircle(Color.White.copy(alpha = a), r * density, Offset(x, y))
        if (r > 1.7f) glow(pxHue(0xFFCFE0FF).copy(alpha = a * 0.35f), Offset(x, y), r * density * 5f)
    }
}

/**
 * خط‌الرأس (کوه/تپه/ساختمان نرم) با جمع چند سینوس؛ [shift] برای اختلاف منظر.
 * ناحیهٔ زیر خط تا پایین صفحه را می‌بندد.
 */
internal fun ridgePath(sz: Size, baseY: Float, amp: Float, seed: Int, shift: Float, sharp: Float = 1f): Path {
    val p = Path()
    val steps = 48
    val w = sz.width
    p.moveTo(0f, sz.height)
    for (k in 0..steps) {
        val x = w * k / steps
        val u = x / w + shift
        var y = 0f
        var f = 1.3f
        var a = 1f
        for (o in 0 until 4) {
            y += a * sin(u * f * TWO_PI + h1(seed, o) * 6.28f)
            f *= 2.1f
            a *= 0.45f * sharp
        }
        p.lineTo(x, baseY - amp * y)
    }
    p.lineTo(w, sz.height)
    p.close()
    return p
}

internal fun mix(a: Color, b: Color, t: Float): Color = androidx.compose.ui.graphics.lerp(a, b, t.coerceIn(0f, 1f))
