package com.example.ui.calm.art

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * جعبه‌ابزار سبک و مینیمال تعامل و چیدمان (بدون نویز رستری، بدون سایه‌های سنگین، بدون شیشه‌مات).
 */

fun Modifier.grain(alpha: Float = 0.55f): Modifier = this

fun Modifier.specular(corner: Dp, strength: Float = 1f): Modifier = this

fun Modifier.layeredShadow(shape: Shape, tint: Color, elevation: Dp = 12.dp, enabled: Boolean = true): Modifier = this

fun Modifier.frosted(corner: Dp, alpha: Float = 0.16f): Modifier = this

fun Modifier.pressDepth(interaction: MutableInteractionSource, amount: Float = 0.985f): Modifier = composed {
    val reduce = reduceMotion()
    val pressed by interaction.collectIsPressedAsState()
    val s by animateFloatAsState(
        targetValue = if (pressed && !reduce) amount else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "pressDepth"
    )
    this.graphicsLayer {
        scaleX = s
        scaleY = s
    }
}

fun Modifier.parallax(factor: Float, offsetPx: () -> Float): Modifier = this

fun Modifier.floatBob(amplitude: Dp = 4.dp, periodMs: Int = 3600): Modifier = this
