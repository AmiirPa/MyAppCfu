package ir.konkur.planner.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/*
 * کیت کوچک Material 3 Expressive برنامه‌ریز (هم‌شکل کیت برنامهٔ اصلی): فنرها، تغییر شکل با لمس،
 * شکل کوکی، نوار و حلقهٔ پیشرفت موجی. «حذف انیمیشن‌ها»ی گوشی ([reduceMotion]) همه را ایستا می‌کند.
 */
object Xp {
    val pill = RoundedCornerShape(percent = 50)
    fun <T> fast() = spring<T>(dampingRatio = 0.6f, stiffness = 800f)
    fun <T> soft() = spring<T>(dampingRatio = 0.8f, stiffness = 380f)
}

/** گوشهٔ متحرک با لمس (shape morph). */
@Composable
fun morphShape(src: MutableInteractionSource, rest: Dp, pressed: Dp): Shape {
    val p by src.collectIsPressedAsState()
    val still = reduceMotion()
    val r by animateDpAsState(if (p && !still) pressed else rest, if (still) tween(0) else Xp.fast(), label = "xpMorph")
    return RoundedCornerShape(r)
}

/** کوچک‌شدن فنری کشسان هنگام لمس. */
@Composable
fun Modifier.xpPress(src: MutableInteractionSource, amount: Float = 0.97f): Modifier {
    val p by src.collectIsPressedAsState()
    val still = reduceMotion()
    val s by animateFloatAsState(if (p && !still) amount else 1f, Xp.fast(), label = "xpPress")
    return graphicsLayer { scaleX = s; scaleY = s }
}

/** شکل کوکی Expressive. */
fun xpCookie(lobes: Int = 9, depth: Float = 0.08f): Shape = GenericShape { size, _ ->
    val cx = size.width / 2f; val cy = size.height / 2f; val r = min(cx, cy)
    for (i in 0..180) {
        val t = i / 180f * 2f * PI.toFloat()
        val rr = r * (1f - depth + depth * cos(lobes * t))
        val x = cx + rr * cos(t - PI.toFloat() / 2); val y = cy + rr * sin(t - PI.toFloat() / 2)
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/** نوار پیشرفت Expressive (موجی برای نوارهای اصلی، ساده برای نوارهای باریک) با فاصله و نقطهٔ پایان. RTL از راست. */
@Composable
fun XpBar(
    fraction: Float, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary,
    track: Color = MaterialTheme.colorScheme.secondaryContainer, thickness: Dp = 4.dp, wavy: Boolean = false
) {
    val still = reduceMotion()
    val f by animateFloatAsState(fraction.coerceIn(0f, 1f), if (still) tween(0) else Xp.soft(), label = "xpBar")
    val phase = if (wavy && !still) rememberInfiniteTransition(label = "xpWave")
        .animateFloat(0f, 1f, infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart), label = "ph") else null
    Canvas(modifier.fillMaxWidth().height(if (wavy) 10.dp else thickness)) {
        val sw = thickness.toPx(); val w = size.width; val cy = size.height / 2f
        val rtl = layoutDirection == LayoutDirection.Rtl
        fun x(p: Float) = if (rtl) w - p else p
        val filled = w * f; val gap = sw * 1.2f
        if (filled + gap < w - sw / 2) {
            drawLine(track, Offset(x(filled + gap + sw / 2), cy), Offset(x(w - sw / 2), cy), sw, StrokeCap.Round)
            drawCircle(color, sw / 2, Offset(x(w - sw / 2), cy))
        }
        if (filled > 0f) {
            val amp = if (wavy && filled > sw * 3) (size.height / 2f - sw / 2f) * 0.9f else 0f
            if (amp <= 0.5f) drawLine(color, Offset(x(sw / 2), cy), Offset(x((filled - sw / 2).coerceAtLeast(sw / 2)), cy), sw, StrokeCap.Round)
            else {
                val wl = 26.dp.toPx(); val ph = (phase?.value ?: 0f) * wl
                val path = Path(); var p = sw / 2; val end = filled - sw / 2
                path.moveTo(x(p), cy + amp * sin((p + ph) / wl * 2f * PI.toFloat()))
                while (p < end) { p = (p + 2f).coerceAtMost(end); path.lineTo(x(p), cy + amp * sin((p + ph) / wl * 2f * PI.toFloat())) }
                drawPath(path, color, style = Stroke(sw, cap = StrokeCap.Round))
            }
        }
    }
}

/** حلقهٔ پیشرفت Expressive: قوس موجی با فاصله از ریل. */
@Composable
fun XpRing(
    fraction: Float, size: Dp, stroke: Dp = 8.dp, modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary, track: Color = MaterialTheme.colorScheme.secondaryContainer,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val still = reduceMotion()
    val f by animateFloatAsState(fraction.coerceIn(0f, 1f), if (still) tween(0) else Xp.soft(), label = "xpRing")
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val sw = stroke.toPx()
            val amp = if (this.size.minDimension > 48.dp.toPx()) sw * 0.4f else 0f
            val r = this.size.minDimension / 2f - sw / 2f - amp
            val c = center
            val gapDeg = if (f in 0.001f..0.999f) (sw * 1.6f / r) * 180f / PI.toFloat() else 0f
            val sweep = 360f * f
            if (f < 1f) drawArc(track, -90f + sweep + gapDeg, (360f - sweep - 2 * gapDeg).coerceAtLeast(0f), false,
                Offset(c.x - r, c.y - r), androidx.compose.ui.geometry.Size(2 * r, 2 * r), style = Stroke(sw, cap = StrokeCap.Round))
            if (f > 0f) {
                if (amp == 0f) drawArc(color, -90f, sweep, false, Offset(c.x - r, c.y - r), androidx.compose.ui.geometry.Size(2 * r, 2 * r), style = Stroke(sw, cap = StrokeCap.Round))
                else {
                    val path = Path(); val n = (sweep * 2).toInt().coerceAtLeast(2)
                    for (i in 0..n) {
                        val a = (-90f + sweep * i / n) * PI.toFloat() / 180f
                        val rr = r + amp * sin(a * 12f)
                        val px = c.x + rr * cos(a); val py = c.y + rr * sin(a)
                        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    drawPath(path, color, style = Stroke(sw, cap = StrokeCap.Round))
                }
            }
        }
        content()
    }
}

/** رنگ یک درس برای نقطه/آیکون/نوار باریک، هماهنگ‌شده با طرح فعلی (هیچ‌وقت زمینهٔ کارت). */
@Composable
fun subjectInk(subjectId: String?): Color {
    val cs = MaterialTheme.colorScheme
    val dark = cs.surface.red + cs.surface.green + cs.surface.blue < 1.5f
    return with(ir.konkur.planner.ui.theme.HarmonyHelper) { ir.konkur.planner.ui.theme.subjectColor(subjectId).harmonizedFor(cs.primary, dark) }
}

/** نوار باریک رنگ درس در لبهٔ شروع (راست در RTL) یک کاشی. */
fun Modifier.subjectStripe(color: Color, width: Dp = 4.dp): Modifier = this.then(Modifier.drawWithContentCompat(color, width))

private fun Modifier.drawWithContentCompat(color: Color, width: Dp): Modifier = drawWithContent {
    drawContent()
    val w = width.toPx(); val inset = (size.height * 0.18f).coerceAtMost(10.dp.toPx())
    val x = if (layoutDirection == LayoutDirection.Rtl) size.width - w - 3.dp.toPx() else 3.dp.toPx()
    drawRoundRect(color, Offset(x, inset), androidx.compose.ui.geometry.Size(w, (size.height - 2 * inset).coerceAtLeast(w)),
        androidx.compose.ui.geometry.CornerRadius(w / 2, w / 2))
}
