package com.example.ui.calm.art

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalAppThemeController
import kotlin.math.cos
import kotlin.math.sin

/*
 * ─────────────────────────────────────────────────────────────────────────────
 *  جشن نتیجه (v7 «فوق‌گرافیکی» ۲)
 * ─────────────────────────────────────────────────────────────────────────────
 *  • ConfettiBurst: انفجار یک‌بارهٔ کاغذ رنگی با فیزیک ساده (پرتاب + گرانش + چرخش)
 *  • ResultCelebration: پرتوهای چرخان + هالهٔ رنگی + حلقهٔ امتیاز که پر می‌شود + ۳ ستاره
 *  با «کاهش حرکت»: کاغذها در یک حالت پخش ایستا و حلقه بدون انیمیشن نشان داده می‌شود.
 *  همهٔ مقدارهای متحرک فقط در مرحلهٔ رسم خوانده می‌شوند.
 */

private val confettiColors = listOf(
    Color(0xFFF59E0B), Color(0xFF10B981), Color(0xFF3B82F6), Color(0xFFF43F5E),
    Color(0xFF8B5CF6), Color(0xFF14B8A6), Color(0xFFFFD27A)
)

/** انفجار یک‌بارهٔ کاغذ رنگی از مرکز (بالای) کادر. */
@Composable
@Suppress("UNUSED_PARAMETER")
fun ConfettiBurst(modifier: Modifier = Modifier, count: Int = 46, seed: Int = 7, originY: Float = 0.42f) = Unit // minimal-ui

private fun starPath(cx: Float, cy: Float, r: Float): Path = Path().apply {
    for (k in 0 until 10) {
        val rr = if (k % 2 == 0) r else r * 0.45f
        val ang = -Math.PI / 2 + k * Math.PI / 5
        val x = cx + (rr * cos(ang)).toFloat()
        val y = cy + (rr * sin(ang)).toFloat()
        if (k == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private fun DrawScope.sunburst(color: Color, turn: Float, rays: Int = 14) {
    val r = size.maxDimension * 0.75f
    rotate(turn * 360f / rays * 2f, center) {
        for (i in 0 until rays) {
            val a0 = i * TAU / rays
            val a1 = a0 + TAU / rays * 0.45f
            val path = Path().apply {
                moveTo(center.x, center.y)
                lineTo(center.x + r * cos(a0), center.y + r * sin(a0))
                lineTo(center.x + r * cos(a1), center.y + r * sin(a1))
                close()
            }
            drawPath(path, Brush.radialGradient(listOf(color.copy(alpha = 0.20f), Color.Transparent), center, r))
        }
    }
}

/**
 * صحنهٔ نتیجه: پرتوهای نور، هالهٔ رنگی، حلقهٔ امتیاز متحرک، ستاره‌ها و کاغذ رنگی.
 * @param fraction نسبت پاسخ درست (۰ تا ۱)
 * @param label متن وسط حلقه (مثلاً «۸ از ۱۰»)
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun ResultCelebration(
    fraction: Float,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    caption: String? = null,
    ringSize: Dp = 148.dp,
    height: Dp = 260.dp
) {
    // minimal-ui: نتیجه به‌صورت یک حلقهٔ نازک تک‌رنگ و عدد درصد؛ بدون پرتو، هاله، ستاره و کاغذ رنگی.
    val f = fraction.coerceIn(0f, 1f)
    val c = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxWidth().padding(vertical = 24.dp).testTag("result_celebration"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(ringSize * 0.8f), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val w = 6.dp.toPx()
                val d = this.size.minDimension - w
                val tl = Offset(w / 2f, w / 2f)
                drawArc(c.outlineVariant, 0f, 360f, false, tl, Size(d, d), style = Stroke(w))
                if (f > 0f) drawArc(c.primary, -90f, 360f * f, false, tl, Size(d, d), style = Stroke(w, cap = StrokeCap.Round))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "${com.example.ui.calm.faDigits((f * 100).toInt())}٪",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface
                )
                Text(label, style = MaterialTheme.typography.labelLarge, color = c.onSurfaceVariant)
            }
        }
        if (caption != null) {
            Spacer(Modifier.height(12.dp))
            Text(caption, style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
        }
    }
}

/** ستارهٔ طلایی (روشن) یا خاکستری (خاموش) با برق ملایم. */
@Composable
fun StarGlyph(lit: Boolean, modifier: Modifier = Modifier) {
    val off = MaterialTheme.colorScheme.outlineVariant
    val shine = rememberBreath(1800)
    Canvas(modifier.graphicsLayer { if (lit) { val s = 0.96f + 0.06f * shine.value; scaleX = s; scaleY = s } }) {
        val r = size.minDimension / 2f
        if (lit) drawCircle(Brush.radialGradient(listOf(Color(0xFFFFD27A).copy(alpha = 0.45f), Color.Transparent), center, r), r, center)
        val path = starPath(center.x, center.y, r * 0.86f)
        if (lit) {
            drawPath(path, Brush.linearGradient(listOf(Color(0xFFFFE08A), Color(0xFFF59E0B)), Offset(0f, 0f), Offset(size.width, size.height)))
            drawPath(path, Color(0xFFB45309).copy(alpha = 0.55f), style = Stroke(1.2.dp.toPx()))
        } else {
            drawPath(path, off.copy(alpha = 0.7f))
        }
    }
}

/**
 * صحنهٔ تصویر خالی/آغاز: هالهٔ نرم، مدار نقطه‌چین چرخان و شناوری آرام تصویر.
 * برای حالت‌های خالی و صفحه‌های آغازین (تصویر برداری متحرک بدون Lottie).
 */
/** minimal-ui: صحنهٔ تزئینی تصاویر حذف شد؛ چیزی رسم نمی‌شود. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun ArtStage(modifier: Modifier = Modifier, accent: Color = MaterialTheme.colorScheme.primary, art: @Composable (Modifier) -> Unit) = Unit
