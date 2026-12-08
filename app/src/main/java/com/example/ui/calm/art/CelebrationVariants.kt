package com.example.ui.calm.art

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.LocalAppThemeController
import kotlin.math.cos
import kotlin.math.sin

/*
 * گونه‌های جشن (v7 — «celebration variants»): هر بار یکی از این‌ها به‌جای کاغذ رنگیِ همیشگی.
 *  • FIREWORKS: سه موشک بالا می‌روند و به حلقه‌های جرقه با دنباله و گرانش باز می‌شوند
 *  • STAR_SHOWER: باران ستاره‌های طلایی با دنبالهٔ نور و چشمک
 *  • RIBBONS: نوارهای پیچان رنگی که از پایین بالا می‌روند و موج می‌خورند
 *  • CONFETTI: همان ConfettiBurst
 * یک‌باره (نه بی‌پایان)؛ با «کاهش حرکت» یک فریم ایستای زیبا نشان داده می‌شود.
 */
enum class CelebrationVariant { CONFETTI, FIREWORKS, STAR_SHOWER, RIBBONS }

private val festive = listOf(
    Color(0xFFFFC53D), Color(0xFF34D399), Color(0xFF60A5FA), Color(0xFFFB7185), Color(0xFFA78BFA), Color(0xFF2DD4BF)
)

/** گونهٔ جشن بعدی (چرخشی بین اجراها تا تکراری نشود). */
object CelebrationRotation {
    private var next = 0
    fun pick(): CelebrationVariant {
        val v = CelebrationVariant.entries[next % CelebrationVariant.entries.size]
        next++
        return v
    }
}

@Composable
fun CelebrationBurst(variant: CelebrationVariant, modifier: Modifier = Modifier, intensity: Int = 1) {
    if (com.example.ui.theme.isMinimalUi()) CelebrationBurstMinimal(variant = variant, modifier = modifier, intensity = intensity) else CelebrationBurstClassic(variant = variant, modifier = modifier, intensity = intensity)
}

@Composable
private fun CelebrationBurstClassic(variant: CelebrationVariant, modifier: Modifier = Modifier, intensity: Int = 1) {
    when (variant) {
        CelebrationVariant.CONFETTI -> ConfettiBurst(modifier, count = 38 + intensity * 20)
        else -> OneShotCanvas(modifier, if (variant == CelebrationVariant.RIBBONS) 3000 else 2800) { p ->
            when (variant) {
                CelebrationVariant.FIREWORKS -> fireworks(p, intensity)
                CelebrationVariant.STAR_SHOWER -> starShower(p, intensity)
                else -> ribbons(p)
            }
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
private fun CelebrationBurstMinimal(variant: CelebrationVariant, modifier: Modifier = Modifier, intensity: Int = 1) = Unit

/** بوم یک‌باره: پیشرفت ۰→۱؛ با کاهش حرکت روی ۰٫۴۵ ثابت. */
@Composable
private fun OneShotCanvas(modifier: Modifier, durationMs: Int, draw: DrawScope.(Float) -> Unit) {
    val reduce = com.example.ui.calm.art.reduceMotion()
    val t = remember { Animatable(if (reduce) 0.45f else 0f) }
    LaunchedEffect(reduce) {
        if (!reduce) t.animateTo(1f, tween(durationMs, easing = LinearEasing)) else t.snapTo(0.45f)
    }
    Canvas(modifier) {
        val p = t.value
        if (p < 0.999f) draw(p)
    }
}

private fun DrawScope.fireworks(p: Float, intensity: Int) {
    val shells = 2 + intensity
    for (s in 0 until shells) {
        val start = s * 0.16f
        val local = ((p - start) / 0.8f).coerceIn(0f, 1f)
        if (local <= 0f) continue
        val cx = size.width * (0.22f + 0.56f * ((s * 37) % 10) / 9f)
        val cy = size.height * (0.22f + 0.12f * (s % 2))
        val col = festive[s % festive.size]
        if (local < 0.28f) {
            // موشک در حال بالا رفتن با دنباله
            val k = local / 0.28f
            val y = size.height - (size.height - cy) * k
            drawLine(Brush.verticalGradient(listOf(col, Color.Transparent), y, y + 60f * density), Offset(cx, y), Offset(cx, y + 60f * density), 2.5f * density, StrokeCap.Round)
            drawCircle(Color.White, 2.6f * density, Offset(cx, y))
        } else {
            val k = (local - 0.28f) / 0.72f
            val fade = (1f - k).coerceIn(0f, 1f)
            val reach = size.minDimension * 0.26f * (1f - (1f - k) * (1f - k))
            val drop = size.height * 0.10f * k * k
            if (k < 0.18f) drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.7f * (1f - k / 0.18f)), Color.Transparent), Offset(cx, cy), reach + 30f), reach + 30f, Offset(cx, cy))
            val n = 18
            for (i in 0 until n) {
                val a = i * TAU / n + s
                val tip = Offset(cx + reach * cos(a), cy + reach * sin(a) + drop)
                val tail = Offset(cx + reach * 0.72f * cos(a), cy + reach * 0.72f * sin(a) + drop * 0.8f)
                drawLine(col.copy(alpha = 0.55f * fade), tail, tip, 2f * density, StrokeCap.Round)
                drawCircle(col.copy(alpha = fade), 2.4f * density, tip)
                if (i % 3 == 0) drawCircle(Color.White.copy(alpha = fade), 1.2f * density, tip)
            }
        }
    }
}

private fun DrawScope.starShower(p: Float, intensity: Int) {
    val n = 16 + intensity * 8
    val rnd = java.util.Random(91)
    for (i in 0 until n) {
        val x0 = rnd.nextFloat()
        val delay = rnd.nextFloat() * 0.45f
        val speed = 0.7f + rnd.nextFloat() * 0.6f
        val r = (3f + rnd.nextFloat() * 4f) * density
        val local = ((p - delay) / (1f - delay)).coerceIn(0f, 1f)
        if (local <= 0f) continue
        val y = -20f + (size.height + 40f) * local * speed
        val x = size.width * x0 + 18f * density * sin(local * TAU + i)
        val fade = if (local > 0.8f) (1f - local) / 0.2f else 1f
        val gold = if (i % 4 == 0) Color.White else Color(0xFFFFD27A)
        drawLine(Brush.verticalGradient(listOf(Color.Transparent, gold.copy(alpha = 0.5f * fade)), y - 40f * density, y), Offset(x, y - 40f * density), Offset(x, y), r * 0.5f, StrokeCap.Round)
        drawStar(Offset(x, y), r * (1f + 0.25f * sin(local * 20f + i)), gold.copy(alpha = fade))
    }
}

private fun DrawScope.ribbons(p: Float) {
    val n = 6
    for (i in 0 until n) {
        val col = festive[i % festive.size]
        val x0 = size.width * (0.1f + 0.8f * i / (n - 1f))
        val rise = p * (size.height * 1.2f)
        val path = Path()
        var started = false
        var k = 0f
        while (k <= 1f) {
            val y = size.height + 20f - rise + k * size.height * 0.45f
            val x = x0 + 16f * density * sin((k * 2.2f + p * 2f + i * 0.4f) * TAU)
            if (!started) { path.moveTo(x, y); started = true } else path.lineTo(x, y)
            k += 0.04f
        }
        val fade = if (p > 0.75f) (1f - p) / 0.25f else 1f
        drawPath(path, col.copy(alpha = 0.85f * fade), style = Stroke(5f * density, cap = StrokeCap.Round))
        drawPath(path, Color.White.copy(alpha = 0.35f * fade), style = Stroke(1.4f * density, cap = StrokeCap.Round))
    }
}
