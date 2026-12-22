package com.example.ui.calm.art

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/*
 * توابع کمکی رنگ و کاشی‌های گرافیکی تمیز با گرادیان‌های چندلایه، درخشش ملایم و مرزبندی دقیق.
 */

object Vivid {
    val gradients: List<List<Color>> = listOf(
        listOf(Color(0xFF2563EB), Color(0xFF06B6D4)),
        listOf(Color(0xFF0F766E), Color(0xFF10B981)),
        listOf(Color(0xFF6D28D9), Color(0xFFEC4899)),
        listOf(Color(0xFFD97706), Color(0xFFF59E0B)),
        listOf(Color(0xFF15803D), Color(0xFF22C55E)),
        listOf(Color(0xFFBE123C), Color(0xFFF43F5E))
    )

    fun pick(key: String): List<Color> = gradients[abs(key.hashCode()) % gradients.size]

    fun subject(subjectId: String, base: Color): List<Color> = gradientFrom(base)

    fun gradientFrom(base: Color): List<Color> {
        val shifted = hueShift(saturate(base, 0.58f, 0.78f), 26f)
        val bright = lerp(base, Color.White, 0.14f)
        return listOf(bright, shifted)
    }

    fun saturate(c: Color, minSat: Float = 0.72f, minVal: Float = 0.86f): Color {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(c.toArgb(), hsv)
        hsv[1] = hsv[1].coerceAtLeast(minSat)
        hsv[2] = hsv[2].coerceAtLeast(minVal)
        return Color(android.graphics.Color.HSVToColor(hsv))
    }

    fun hueShift(c: Color, degrees: Float): Color {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(c.toArgb(), hsv)
        hsv[0] = (hsv[0] + degrees + 360f) % 360f
        return Color(android.graphics.Color.HSVToColor(hsv))
    }

    fun forGlyph(g: NavGlyph): List<Color> = gradients[abs(g.ordinal) % gradients.size]
}

enum class IconMotion { BOUNCE, ROTATE, PULSE, WIGGLE, SHIMMER, NONE }

fun Modifier.iconLoop(motion: IconMotion, seed: Int = 0): Modifier = this

fun Modifier.shimmerSweep(seed: Int = 0): Modifier = this

@Composable
fun AnimatedIconTile(
    icon: ImageVector,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    motion: IconMotion = IconMotion.NONE,
    shape: Shape = RoundedCornerShape(size * 0.30f),
    seed: Int = 0,
    contentDescription: String? = null
) {
    val start = colors.firstOrNull() ?: Color(0xFF2563EB)
    val end = colors.getOrNull(1) ?: Vivid.hueShift(start, 24f)
    val bgBrush = remember(start, end) {
        Brush.linearGradient(
            listOf(start.copy(alpha = 0.22f), end.copy(alpha = 0.10f))
        )
    }
    val borderBrush = remember(start, end) {
        Brush.linearGradient(
            listOf(start.copy(alpha = 0.45f), end.copy(alpha = 0.20f))
        )
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(bgBrush)
            .drawWithCache {
                val glowBrush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(this.size.width * 0.28f, this.size.height * 0.15f),
                    radius = this.size.maxDimension * 0.72f
                )
                onDrawBehind {
                    drawRect(glowBrush)
                }
            }
            .border(1.dp, borderBrush, shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = start,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun ConfettiBurst(modifier: Modifier = Modifier, key: Any = Unit, pieces: Int = 46) = Unit

@Composable
fun GradientRingCanvas(fraction: Float, modifier: Modifier, strokePx: Float, track: Color, colors: List<Color>) {
    val c0 = colors.firstOrNull() ?: track
    val c1 = colors.getOrNull(1) ?: Vivid.hueShift(c0, 28f)
    val brush = remember(c0, c1) { Brush.linearGradient(listOf(c0, c1)) }
    val clamped = fraction.coerceIn(0f, 1f)
    Canvas(modifier) {
        val d = size.minDimension - strokePx
        val r = d / 2f
        val tl = Offset(strokePx / 2, strokePx / 2)
        drawArc(track, 0f, 360f, false, tl, Size(d, d), style = Stroke(strokePx, cap = StrokeCap.Round))
        if (clamped > 0.005f) {
            drawArc(c0.copy(alpha = 0.18f), -90f, 360f * clamped, false, tl, Size(d, d), style = Stroke(strokePx * 1.9f, cap = StrokeCap.Round))
            drawArc(brush, -90f, 360f * clamped, false, tl, Size(d, d), style = Stroke(strokePx, cap = StrokeCap.Round))
            // نقطهٔ درخشان روی نوک کمان پیشرفت
            val angleRad = ((-90f + 360f * clamped) * PI / 180.0)
            val cx = size.width / 2f + (r * cos(angleRad)).toFloat()
            val cy = size.height / 2f + (r * sin(angleRad)).toFloat()
            drawCircle(Color.White.copy(alpha = 0.9f), strokePx * 0.34f, Offset(cx, cy))
        }
    }
}
