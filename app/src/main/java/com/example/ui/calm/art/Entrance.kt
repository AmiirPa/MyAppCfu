package com.example.ui.calm.art

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private object EntranceRegistry {
    private const val MAX = 600
    private val seen = LinkedHashSet<Any>()

    @Synchronized
    fun firstTime(key: Any): Boolean {
        if (key in seen) return false
        seen.add(key)
        if (seen.size > MAX) seen.remove(seen.first())
        return true
    }
}

fun Modifier.staggeredEntrance(index: Int, key: Any? = null, distance: Dp = 10.dp): Modifier = composed {
    // سبک و کوتاه: در «حالت هانوفر» هم می‌ماند (فقط alpha؛ بدون جابه‌جایی)، با زمان کوتاه‌تر
    val reduce = reduceMotionUser()
    val play = remember(key) { !reduce && (key == null || EntranceRegistry.firstTime(key)) }
    val p = remember(key) { Animatable(if (play) 0.85f else 1f) }
    LaunchedEffect(key, play) {
        if (play) {
            delay(com.example.ui.calm.ds.CompactUi.ms(18).toLong() * index.coerceIn(0, 4))
            p.animateTo(1f, tween(com.example.ui.calm.ds.CompactUi.ms(160), easing = FastOutSlowInEasing))
        }
    }
    this.graphicsLayer { alpha = p.value }
}

fun Modifier.pressBounce(interaction: MutableInteractionSource, amount: Float = 0.97f): Modifier = composed {
    if (reduceMotionUser()) return@composed this
    val pressed by interaction.collectIsPressedAsState()
    val s by animateFloatAsState(
        targetValue = if (pressed) amount else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "pressBounce"
    )
    this.graphicsLayer { scaleX = s; scaleY = s }
}

@Composable
fun GradientProgressRing(
    fraction: Float,
    colors: List<Color>,
    track: Color,
    modifier: Modifier = Modifier,
    stroke: Dp = 5.dp,
    content: @Composable () -> Unit = {}
) {
    val reduce = reduceMotion()
    val target = fraction.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = target,
        animationSpec = if (reduce) tween(0) else tween(360, easing = FastOutSlowInEasing),
        label = "progressRing"
    )
    val barColor = colors.firstOrNull() ?: track
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = stroke.toPx()
            val d = size.minDimension - w
            val tl = Offset((size.width - d) / 2f, (size.height - d) / 2f)
            drawArc(track, 0f, 360f, false, tl, Size(d, d), style = Stroke(w))
            if (animated > 0.005f) {
                rotate(-90f) {
                    drawArc(
                        barColor,
                        0f,
                        360f * animated,
                        false,
                        tl,
                        Size(d, d),
                        style = Stroke(w, cap = StrokeCap.Round)
                    )
                }
            }
        }
        content()
    }
}
