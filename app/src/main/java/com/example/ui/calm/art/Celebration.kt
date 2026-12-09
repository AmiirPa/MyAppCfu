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
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import com.example.ui.svgtext.Text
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer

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
fun ConfettiBurst(modifier: Modifier = Modifier, count: Int = 46, seed: Int = 7, originY: Float = 0.42f) {
    if (com.example.ui.theme.isMinimalUi()) ConfettiBurstMinimal(modifier = modifier, count = count, seed = seed, originY = originY) else ConfettiBurstClassic(modifier = modifier, count = count, seed = seed, originY = originY)
}

@Composable
private fun ConfettiBurstClassic(modifier: Modifier = Modifier, count: Int = 46, seed: Int = 7, originY: Float = 0.42f) {
    val reduce = com.example.ui.calm.art.reduceMotion()
    val t = remember { Animatable(if (reduce) 0.55f else 0f) }
    LaunchedEffect(reduce) {
        if (!reduce) t.animateTo(1f, tween(2600, easing = LinearEasing)) else t.snapTo(0.55f)
    }
    val parts = remember(count, seed) {
        val rnd = java.util.Random(seed.toLong())
        List(count) {
            // زاویه، سرعت، اندازه، چرخش، شکل، رنگ
            floatArrayOf(
                (-150f + rnd.nextFloat() * 120f), // زاویه به درجه (رو به بالا)
                0.55f + rnd.nextFloat() * 0.65f,
                0.7f + rnd.nextFloat() * 0.8f,
                (rnd.nextFloat() - 0.5f) * 1440f,
                rnd.nextInt(3).toFloat(),
                rnd.nextInt(confettiColors.size).toFloat()
            )
        }
    }
    Canvas(modifier) {
        val p = t.value
        if (p >= 0.999f) return@Canvas
        val ox = size.width / 2f
        val oy = size.height * originY
        val reach = size.minDimension * 0.62f
        val g = size.height * 1.15f
        parts.forEach { s ->
            val a = Math.toRadians(s[0].toDouble())
            val v = reach * s[1] * 2.1f
            val x = ox + (cos(a) * v * p).toFloat()
            val y = oy + (sin(a) * v * p).toFloat() + g * p * p
            val fade = if (p < 0.7f) 1f else (1f - (p - 0.7f) / 0.3f).coerceIn(0f, 1f)
            val col = confettiColors[s[5].toInt()].copy(alpha = 0.92f * fade)
            val k = s[2] * 1.dp.toPx()
            rotate(s[3] * p, Offset(x, y)) {
                when (s[4].toInt()) {
                    0 -> drawRect(col, Offset(x - 5f * k, y - 2.6f * k), Size(10f * k, 5.2f * k))
                    1 -> drawCircle(col, 3.2f * k, Offset(x, y))
                    else -> drawPath(starPath(x, y, 4.6f * k), col)
                }
            }
        }
    }
}

@Composable
@Suppress("UNUSED_PARAMETER")
private fun ConfettiBurstMinimal(modifier: Modifier = Modifier, count: Int = 46, seed: Int = 7, originY: Float = 0.42f) = Unit // minimal-ui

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
    if (com.example.ui.theme.isMinimalUi()) ResultCelebrationMinimal(fraction = fraction, label = label, accent = accent, modifier = modifier, caption = caption, ringSize = ringSize, height = height) else ResultCelebrationClassic(fraction = fraction, label = label, accent = accent, modifier = modifier, caption = caption, ringSize = ringSize, height = height)
}

@Composable
private fun ResultCelebrationClassic(
    fraction: Float,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    caption: String? = null,
    ringSize: Dp = 148.dp,
    height: Dp = 260.dp
) {
    val reduce = com.example.ui.calm.art.reduceMotion()
    val f = fraction.coerceIn(0f, 1f)
    val good = f >= 0.5f
    val animated by animateFloatAsState(
        targetValue = f,
        animationSpec = if (reduce) tween(0) else tween(1400, delayMillis = 250, easing = FastOutSlowInEasing),
        label = "resultRing"
    )
    val turn = rememberLoop(26000, still = 0.2f)
    val pulse = rememberBreath(2400)
    val dark = MaterialTheme.colorScheme.background.red < 0.5f
    val stars = when {
        f >= 0.85f -> 3
        f >= 0.5f -> 2
        f > 0f -> 1
        else -> 0
    }
    val ringColor = if (good) Color(0xFF10B981) else accent
    val track = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    Box(modifier.fillMaxWidth().height(height).testTag("result_celebration"), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            sunburst(if (good) Color(0xFFFFC53D) else accent, turn.value)
            val r = size.minDimension * (0.42f + 0.03f * pulse.value)
            drawCircle(
                Brush.radialGradient(listOf(ringColor.copy(alpha = if (dark) 0.34f else 0.22f), Color.Transparent), center, r),
                r, center
            )
        }
        if (good) {
            // v7: گونهٔ جشن هر بار عوض می‌شود (کاغذ رنگی، آتش‌بازی، باران ستاره، نوارهای پیچان)
            val variant = remember { CelebrationRotation.pick() }
            CelebrationBurst(variant, Modifier.fillMaxSize(), intensity = if (f >= 0.85f) 2 else 1)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(ringSize).springIn(60), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val w = 12.dp.toPx()
                    val d = this.size.minDimension - w * 1.6f
                    val tl = Offset((this.size.width - d) / 2f, (this.size.height - d) / 2f)
                    drawArc(track, 0f, 360f, false, tl, Size(d, d), style = Stroke(w))
                    if (animated > 0f) {
                        drawArc(ringColor.copy(alpha = 0.22f), -90f, 360f * animated, false, tl, Size(d, d), style = Stroke(w * 2.0f, cap = StrokeCap.Round))
                        drawArc(
                            Brush.sweepGradient(listOf(ringColor, Color(0xFFFFD27A), ringColor), center),
                            -90f, 360f * animated, false, tl, Size(d, d), style = Stroke(w, cap = StrokeCap.Round)
                        )
                        val ang = Math.toRadians((-90f + 360f * animated).toDouble())
                        val rr = d / 2f
                        drawCircle(Color.White, w * 0.42f, Offset(center.x + rr * cos(ang).toFloat(), center.y + rr * sin(ang).toFloat()))
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${com.example.ui.calm.faDigits((f * 100).toInt())}٪",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (stars > 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(3) { i ->
                        StarGlyph(lit = i < stars, modifier = Modifier.size(if (i == 1) 34.dp else 28.dp).springIn(500 + i * 180))
                    }
                }
            }
            if (caption != null) {
                Text(caption, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
private fun ResultCelebrationMinimal(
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
@Composable
fun ArtStage(modifier: Modifier = Modifier, accent: Color = MaterialTheme.colorScheme.primary, art: @Composable (Modifier) -> Unit) {
    if (com.example.ui.theme.isMinimalUi()) ArtStageMinimal(modifier = modifier, accent = accent, art = art) else ArtStageClassic(modifier = modifier, accent = accent, art = art)
}

@Composable
private fun ArtStageClassic(modifier: Modifier = Modifier, accent: Color = MaterialTheme.colorScheme.primary, art: @Composable (Modifier) -> Unit) {
    val float = rememberBreath(3200)
    val orbit = rememberLoop(14000, still = 0.15f)
    val dark = MaterialTheme.colorScheme.background.red < 0.5f
    Box(modifier.springIn(40), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().graphicsLayer()) {
            val r = size.minDimension / 2f
            drawCircle(Brush.radialGradient(listOf(accent.copy(alpha = if (dark) 0.30f else 0.16f), Color.Transparent), center, r), r, center)
            val ringR = r * 0.86f
            val dots = 18
            for (i in 0 until dots) {
                val a = orbit.value * TAU + i * TAU / dots
                val alpha = 0.15f + 0.55f * ((i.toFloat() / dots))
                drawCircle(accent.copy(alpha = alpha * if (dark) 0.9f else 0.6f), (1.2f + 1.6f * i / dots) * 1.dp.toPx(), Offset(center.x + ringR * cos(a), center.y + ringR * sin(a)))
            }
            // سایهٔ بیضی زیر تصویر شناور
            val sw = r * (0.9f - 0.12f * float.value)
            drawOval(accent.copy(alpha = if (dark) 0.22f else 0.12f), Offset(center.x - sw / 2f, center.y + r * 0.62f), Size(sw, r * 0.12f))
        }
        art(
            Modifier
                .fillMaxSize(0.72f)
                .graphicsLayer { translationY = (float.value - 0.5f) * -10.dp.toPx() }
        )
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
private fun ArtStageMinimal(modifier: Modifier = Modifier, accent: Color = MaterialTheme.colorScheme.primary, art: @Composable (Modifier) -> Unit) = Unit
