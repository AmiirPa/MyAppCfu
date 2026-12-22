package com.example.ui.calm.art

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.calm.pressScale
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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

fun Modifier.staggeredEntrance(index: Int, key: Any? = null, distance: Dp = 10.dp): Modifier =
    this.then(StaggeredEntranceElement(index, key, distance))

private data class StaggeredEntranceElement(
    val index: Int,
    val key: Any?,
    val distance: Dp
) : ModifierNodeElement<StaggeredEntranceNode>() {
    override fun create(): StaggeredEntranceNode = StaggeredEntranceNode(index, key, distance)
    override fun update(node: StaggeredEntranceNode) {
        node.index = index
        node.key = key
        node.distance = distance
    }
    override fun InspectorInfo.inspectableProperties() {
        name = "staggeredEntrance"
        properties["index"] = index
    }
}

private class StaggeredEntranceNode(
    var index: Int,
    var key: Any?,
    var distance: Dp
) : Modifier.Node(), LayoutModifierNode, CompositionLocalConsumerModifierNode {
    private val progress = Animatable(1f)
    private var job: Job? = null

    override val shouldAutoInvalidate: Boolean = false

    override fun onAttach() {
        val reduce = currentValueOf(LocalReduceMotionOverride) == true
        val play = !reduce && (key == null || EntranceRegistry.firstTime(key!!))
        if (!play) return
        job?.cancel()
        job = coroutineScope.launch {
            progress.snapTo(0f)
            val wait = 20L * index.coerceIn(0, 4)
            if (wait > 0L) delay(wait)
            progress.animateTo(1f, spring(dampingRatio = 0.86f, stiffness = 420f))
        }
    }

    override fun onDetach() {
        job?.cancel()
        job = null
    }

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            val p = progress.value
            if (p >= 0.999f) {
                placeable.place(0, 0)
            } else {
                placeable.placeWithLayer(0, 0) {
                    alpha = 0.2f + 0.8f * p
                    translationY = (1f - p) * distance.toPx()
                }
            }
        }
    }
}

fun Modifier.pressBounce(interaction: MutableInteractionSource, amount: Float = 0.97f): Modifier =
    pressScale(interaction, amount)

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
        animationSpec = if (reduce) tween(0) else tween(460, easing = FastOutSlowInEasing),
        label = "progressRing"
    )
    val c0 = colors.firstOrNull() ?: track
    val c1 = colors.lastOrNull() ?: c0
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = stroke.toPx()
            val d = size.minDimension - w
            val tl = Offset((size.width - d) / 2f, (size.height - d) / 2f)
            drawArc(track, 0f, 360f, false, tl, Size(d, d), style = Stroke(w))
            if (animated > 0.005f) {
                rotate(-90f) {
                    if (c0 == c1) {
                        drawArc(
                            c0,
                            0f,
                            360f * animated,
                            false,
                            tl,
                            Size(d, d),
                            style = Stroke(w, cap = StrokeCap.Round)
                        )
                    } else {
                        drawArc(
                            Brush.sweepGradient(listOf(c0, c1, c0)),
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
        }
        content()
    }
}
