package com.example.ui.calm.art

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.calm.pressScale

/*
 * جعبه‌ابزار سبک و مینیمال تعامل و چیدمان (بدون نویز رستری، بدون سایه‌های سنگین، بدون شیشه‌مات).
 */

fun Modifier.grain(alpha: Float = 0.55f): Modifier = this

fun Modifier.specular(corner: Dp, strength: Float = 1f): Modifier = this

fun Modifier.layeredShadow(shape: Shape, tint: Color, elevation: Dp = 12.dp, enabled: Boolean = true): Modifier = this

fun Modifier.frosted(corner: Dp, alpha: Float = 0.16f): Modifier = this

fun Modifier.pressDepth(interaction: MutableInteractionSource, amount: Float = 0.985f): Modifier =
    pressScale(interaction, amount)

fun Modifier.parallax(factor: Float, offsetPx: () -> Float): Modifier = this

fun Modifier.floatBob(amplitude: Dp = 4.dp, periodMs: Int = 3600): Modifier = this
