package com.example.ui.calm.art

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/*
 * توابع کمکی رنگ و کاشی‌های ساده (بدون گرادیان سنگین، بدون درخشش متحرک و بدون کاغذرنگی).
 */

object Vivid {
    val gradients: List<List<Color>> = listOf(
        listOf(Color(0xFF2563EB), Color(0xFF2563EB)),
        listOf(Color(0xFF0F766E), Color(0xFF0F766E)),
        listOf(Color(0xFF6D28D9), Color(0xFF6D28D9)),
        listOf(Color(0xFFD97706), Color(0xFFD97706)),
        listOf(Color(0xFF15803D), Color(0xFF15803D)),
        listOf(Color(0xFFBE123C), Color(0xFFBE123C))
    )

    fun pick(key: String): List<Color> = gradients[abs(key.hashCode()) % gradients.size]

    fun subject(subjectId: String, base: Color): List<Color> = listOf(base, base)

    fun gradientFrom(base: Color): List<Color> = listOf(base, base)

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

    fun forGlyph(g: NavGlyph): List<Color> = gradients[0]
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
    val tint = colors.firstOrNull() ?: Color(0xFF2563EB)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(tint.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun ConfettiBurst(modifier: Modifier = Modifier, key: Any = Unit, pieces: Int = 46) = Unit

@Composable
fun GradientRingCanvas(fraction: Float, modifier: Modifier, strokePx: Float, track: Color, colors: List<Color>) {
    val color = colors.firstOrNull() ?: track
    Canvas(modifier) {
        val d = size.minDimension - strokePx
        val tl = Offset(strokePx / 2, strokePx / 2)
        drawArc(track, 0f, 360f, false, tl, Size(d, d), style = Stroke(strokePx, cap = StrokeCap.Round))
        if (fraction > 0f) {
            drawArc(color, -90f, 360f * fraction, false, tl, Size(d, d), style = Stroke(strokePx, cap = StrokeCap.Round))
        }
    }
}
