package ir.konkur.planner.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/*
 * Material 3 Expressive «LoadingIndicator» (ساخت محلی؛ material3 این نسخه آن را ندارد و ارتقا ممنوع است):
 * یک شکل پرِ رنگ اصلی که میان چند شکل گرد (کوکی ۹پر، گل ۴پر، شش‌ضلعی نرم، دایره، ستارهٔ ۵پر نرم) نرم تغییر شکل
 * می‌دهد و هم‌زمان می‌چرخد. نسخهٔ [contained] روی دایرهٔ ظرف رنگ اصلی است (مثل کشیدن‌برای‌تازه‌سازی پیکسل).
 * شکل‌ها با تابع شعاع قطبی r(θ) = R·(1 + a·cos(nθ)) ساخته و خطی بین هم درون‌یابی می‌شوند، پس تغییر شکل همیشه پیوسته است.
 */
private val Lobes = intArrayOf(9, 4, 6, 0, 5)
private val Depth = floatArrayOf(0.09f, 0.16f, 0.10f, 0f, 0.15f)

@Composable
fun LoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    contained: Boolean = false,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer
) {
    val t = rememberInfiniteTransition(label = "loading")
    val phase by t.animateFloat(0f, Lobes.size.toFloat(), infiniteRepeatable(tween(650 * Lobes.size, easing = LinearEasing), RepeatMode.Restart), label = "morph")
    val spin by t.animateFloat(0f, 360f, infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart), label = "spin")
    val ink = if (contained) MaterialTheme.colorScheme.onPrimaryContainer.takeIf { color == MaterialTheme.colorScheme.primary } ?: color else color
    val path = remember { Path() }
    Box(
        modifier
            .size(size)
            .semantics { contentDescription = "در حال بارگذاری" }
            .then(if (contained) Modifier.clip(CircleShape).background(containerColor) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(size).padding(size * 0.105f)) {
            val i = phase.toInt() % Lobes.size
            val j = (i + 1) % Lobes.size
            // ease-in-out on each morph step, with a short hold on every shape (spring-like settle)
            val f = (phase - phase.toInt()).let { x -> val y = ((x - 0.15f) / 0.7f).coerceIn(0f, 1f); y * y * (3 - 2 * y) }
            val r0 = this.size.minDimension / 2f
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val rot = (spin + f * 40f) * (PI / 180.0).toFloat()
            path.reset()
            val steps = 120
            for (k in 0..steps) {
                val th = (k.toFloat() / steps) * 2f * PI.toFloat()
                val ra = 1f + Depth[i] * cos(Lobes[i] * th)
                val rb = 1f + Depth[j] * cos(Lobes[j] * th)
                val maxA = 1f + Depth[i]
                val maxB = 1f + Depth[j]
                val r = r0 * ((ra / maxA) * (1 - f) + (rb / maxB) * f)
                val x = cx + r * cos(th + rot)
                val y = cy + r * sin(th + rot)
                if (k == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, ink)
        }
    }
}
