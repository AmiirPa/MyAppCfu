package com.aistudio.konkoorensani.fhkzqp.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

/**
 * افکت اسکرول ژله‌ای و روان (Jelly Bouncy Overscroll & Fluid Scroll Effect)
 * شبیه‌سازی فیزیک فنری و ژله‌ای مشابه سیستم‌عامل iOS، اسپاتیفای و هایپراواس (MIUI).
 * در انتهای کشش لیست، محتوا با تغییر مقیاس (Squash & Stretch) نرم کش می‌آید و به شکل فنری جهش می‌کند.
 */
fun Modifier.jellyBounce(
    enabled: Boolean = true,
    maxPullPixels: Float = 360f,
    bounciness: Float = Spring.DampingRatioMediumBouncy,
    stiffness: Float = Spring.StiffnessLow
): Modifier = composed {
    if (!enabled) return@composed this

    val scope = rememberCoroutineScope()
    val overscrollAnim = remember { Animatable(0f) }

    val nestedScrollConnection = remember(scope, maxPullPixels, bounciness, stiffness) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                // اگر قبلاً در حالت ژله‌ای کشیده شده و کاربر جهت معکوس اسکرول می‌کند، ابتدا ژله را جمع کن
                val current = overscrollAnim.value
                if (current != 0f && (available.y * current < 0f)) {
                    val consumed = available.y.coerceIn(
                        if (current > 0f) -current else 0f,
                        if (current < 0f) -current else 0f
                    )
                    scope.launch {
                        overscrollAnim.snapTo(current + consumed)
                    }
                    return Offset(0f, consumed)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (source == NestedScrollSource.UserInput && available.y != 0f) {
                    val current = overscrollAnim.value
                    val resistance = (1f - (abs(current) / maxPullPixels).coerceIn(0f, 0.88f)) * 0.42f
                    val delta = available.y * resistance
                    scope.launch {
                        overscrollAnim.snapTo((current + delta).coerceIn(-maxPullPixels, maxPullPixels))
                    }
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (overscrollAnim.value != 0f) {
                    overscrollAnim.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = bounciness,
                            stiffness = stiffness
                        )
                    )
                    return available
                }
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (overscrollAnim.value != 0f || abs(available.y) > 200f) {
                    if (abs(available.y) > 200f && overscrollAnim.value == 0f) {
                        // ضربه فیزیکی ژله‌ای در برخورد سرعت فلینگ با انتهای لیست
                        val impactDelta = (available.y * 0.045f).coerceIn(-maxPullPixels * 0.5f, maxPullPixels * 0.5f)
                        overscrollAnim.snapTo(impactDelta)
                    }
                    overscrollAnim.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = bounciness,
                            stiffness = stiffness
                        )
                    )
                }
                return Velocity.Zero
            }
        }
    }

    this
        .nestedScroll(nestedScrollConnection)
        .graphicsLayer {
            val y = overscrollAnim.value
            translationY = y
            // تغییر شکل ژله‌ای پویا (کشیدگی عمودی و جمع‌شدگی افقی متناسب با کشش)
            val stretchFactor = (abs(y) / maxPullPixels).coerceIn(0f, 1f)
            scaleY = 1f + (stretchFactor * 0.055f)
            scaleX = 1f - (stretchFactor * 0.025f)
        }
}

/**
 * افکت ژله‌ای برای لیست‌های افقی (مانند نوار تب‌ها و پوشه‌ها)
 */
fun Modifier.jellyHorizontalBounce(
    enabled: Boolean = true,
    maxPullPixels: Float = 260f
): Modifier = composed {
    if (!enabled) return@composed this

    val scope = rememberCoroutineScope()
    val overscrollAnim = remember { Animatable(0f) }

    val nestedScrollConnection = remember(scope, maxPullPixels) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val current = overscrollAnim.value
                if (current != 0f && (available.x * current < 0f)) {
                    val consumed = available.x.coerceIn(
                        if (current > 0f) -current else 0f,
                        if (current < 0f) -current else 0f
                    )
                    scope.launch { overscrollAnim.snapTo(current + consumed) }
                    return Offset(consumed, 0f)
                }
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput && available.x != 0f) {
                    val current = overscrollAnim.value
                    val resistance = (1f - (abs(current) / maxPullPixels).coerceIn(0f, 0.88f)) * 0.38f
                    val delta = available.x * resistance
                    scope.launch {
                        overscrollAnim.snapTo((current + delta).coerceIn(-maxPullPixels, maxPullPixels))
                    }
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (overscrollAnim.value != 0f) {
                    overscrollAnim.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                    return available
                }
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (overscrollAnim.value != 0f || abs(available.x) > 150f) {
                    if (abs(available.x) > 150f && overscrollAnim.value == 0f) {
                        val impact = (available.x * 0.035f).coerceIn(-maxPullPixels * 0.4f, maxPullPixels * 0.4f)
                        overscrollAnim.snapTo(impact)
                    }
                    overscrollAnim.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                }
                return Velocity.Zero
            }
        }
    }

    this
        .nestedScroll(nestedScrollConnection)
        .graphicsLayer {
            val x = overscrollAnim.value
            translationX = x
            val stretch = (abs(x) / maxPullPixels).coerceIn(0f, 1f)
            scaleX = 1f + (stretch * 0.045f)
            scaleY = 1f - (stretch * 0.02f)
        }
}
