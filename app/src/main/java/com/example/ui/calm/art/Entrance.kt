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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/*
 * حرکت‌های ورود و لمس مشترک (نسخهٔ گرافیکی):
 *  • staggeredEntrance: ورود پلکانی آیتم‌های فهرست (محو + بالا آمدن + بزرگ شدن جزئی)
 *  • pressBounce: فرورفتن فنری هنگام لمس
 *  • GradientProgressRing: حلقهٔ پیشرفت گرادیانی که با فنر پر می‌شود و سر درخشان دارد
 * همه فقط در مرحلهٔ graphicsLayer/رسم خوانده می‌شوند (بدون recomposition در هر فریم)
 * و با «کاهش حرکت» یا «حذف پویانمایی‌ها»ی سیستم بی‌درنگ در حالت نهایی‌اند.
 */

/** کلیدهایی که یک بار ورودشان پخش شده (تا با پیمایش برگشتی دوباره پخش نشود). */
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

/**
 * ورود پلکانی. [index] ترتیب در فهرست است (تأخیر تا ۸ آیتم سقف دارد).
 * اگر [key] داده شود، ورود فقط بار اول دیده شدن آن کلید پخش می‌شود.
 */
fun Modifier.staggeredEntrance(index: Int, key: Any? = null, distance: Dp = 18.dp): Modifier = composed {
    val reduce = reduceMotion()
    val play = remember(key) { !reduce && (key == null || EntranceRegistry.firstTime(key)) }
    val p = remember(key) { Animatable(if (play) 0f else 1f) }
    LaunchedEffect(key, play) {
        if (play) {
            delay(55L * index.coerceIn(0, 8))
            p.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        }
    }
    this.graphicsLayer {
        val v = p.value
        alpha = v
        translationY = (1f - v) * distance.toPx()
        val s = 0.96f + 0.04f * v
        scaleX = s
        scaleY = s
    }
}

/** فرورفتن فنری هنگام فشار؛ همان [interaction] را به clickable بدهید. */
fun Modifier.pressBounce(interaction: MutableInteractionSource, amount: Float = 0.95f): Modifier = composed {
    if (reduceMotion()) return@composed this
    val pressed by interaction.collectIsPressedAsState()
    val s by animateFloatAsState(
        targetValue = if (pressed) amount else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "pressBounce"
    )
    this.graphicsLayer { scaleX = s; scaleY = s }
}

/**
 * حلقهٔ پیشرفت گرادیانی: شیار کم‌رنگ، کمان گرادیانی که از صفر تا [fraction] با فنر پر می‌شود،
 * و نقطهٔ درخشان روی سر کمان. محتوای وسط اختیاری است.
 */
@Composable
fun GradientProgressRing(
    fraction: Float,
    colors: List<Color>,
    track: Color,
    modifier: Modifier = Modifier,
    stroke: Dp = 5.dp,
    content: @Composable () -> Unit = {}
) {
    if (com.example.ui.theme.isMinimalUi()) GradientProgressRingMinimal(fraction = fraction, colors = colors, track = track, modifier = modifier, stroke = stroke, content = content) else GradientProgressRingClassic(fraction = fraction, colors = colors, track = track, modifier = modifier, stroke = stroke, content = content)
}

@Composable
private fun GradientProgressRingClassic(
    fraction: Float,
    colors: List<Color>,
    track: Color,
    modifier: Modifier = Modifier,
    stroke: Dp = 5.dp,
    content: @Composable () -> Unit = {}
) {
    val reduce = reduceMotion()
    val target = fraction.coerceIn(0f, 1f)
    val anim = remember { Animatable(if (reduce) target else 0f) }
    LaunchedEffect(target, reduce) {
        if (reduce) anim.snapTo(target)
        else anim.animateTo(target, spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessVeryLow))
    }
    val ringColors = if (colors.size >= 2) colors else listOf(colors.firstOrNull() ?: track, colors.firstOrNull() ?: track)
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = stroke.toPx()
            val d = size.minDimension - w
            val tl = Offset((size.width - d) / 2f, (size.height - d) / 2f)
            drawArc(track, 0f, 360f, false, tl, Size(d, d), style = Stroke(w))
            val f = anim.value
            if (f > 0.001f) {
                rotate(-90f) {
                    drawArc(
                        Brush.sweepGradient(ringColors + ringColors.first(), center),
                        0f, 360f * f, false, tl, Size(d, d),
                        style = Stroke(w, cap = StrokeCap.Round)
                    )
                }
                val a = Math.toRadians((360f * f - 90f).toDouble())
                val r = d / 2f
                val head = Offset(center.x + r * kotlin.math.cos(a).toFloat(), center.y + r * kotlin.math.sin(a).toFloat())
                val headColor = ringColors.last()
                drawCircle(Brush.radialGradient(listOf(headColor.copy(alpha = 0.55f), Color.Transparent), head, w * 1.9f), w * 1.9f, head)
                drawCircle(Color.White.copy(alpha = 0.92f), w * 0.32f, head)
            }
        }
        content()
    }
}

@Composable
private fun GradientProgressRingMinimal(
    fraction: Float,
    colors: List<Color>,
    track: Color,
    modifier: Modifier = Modifier,
    stroke: Dp = 5.dp,
    content: @Composable () -> Unit = {}
) {
    val reduce = reduceMotion()
    val target = fraction.coerceIn(0f, 1f)
    val anim = remember { Animatable(if (reduce) target else 0f) }
    LaunchedEffect(target, reduce) {
        if (reduce) anim.snapTo(target)
        else anim.animateTo(target, spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessVeryLow))
    }
    val ringColors = if (colors.size >= 2) colors else listOf(colors.firstOrNull() ?: track, colors.firstOrNull() ?: track)
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = stroke.toPx()
            val d = size.minDimension - w
            val tl = Offset((size.width - d) / 2f, (size.height - d) / 2f)
            drawArc(track, 0f, 360f, false, tl, Size(d, d), style = Stroke(w))
            val f = anim.value
            if (f > 0.001f) {
                // minimal-ui: کمان تک‌رنگ، بدون گرادیان و سر درخشان.
                drawArc(ringColors.first(), -90f, 360f * f, false, tl, Size(d, d), style = Stroke(w, cap = StrokeCap.Round))
            }
        }
        content()
    }
}
