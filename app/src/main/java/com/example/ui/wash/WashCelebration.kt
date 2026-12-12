package com.example.ui.wash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.svgtext.Text
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/*
 * لحظهٔ کوچک تکمیل درس («موج رنگ»): جام برداری، تیک دایره‌ای که خودش کشیده می‌شود و انفجار کاغذرنگی
 * (Canvas، بدون Lottie). FULL: ۳۶ تکه، SIMPLE (گوشی کوچک/کم‌حافظه): فقط تیک، OFF: همه‌چیز ایستا.
 */
private class Confetto(val angle: Float, val speed: Float, val size: Float, val spin: Float, val color: Int, val shape: Int)

@Composable
fun WashConfetti(colors: WashColors, modifier: Modifier = Modifier) {
    val level = washMotionLevel()
    if (level != WashMotionLevel.FULL) return
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(1600, easing = LinearEasing)) }
    val bits = remember {
        val r = java.util.Random(7)
        List(36) { Confetto(r.nextFloat() * 360f, 0.55f + r.nextFloat() * 0.6f, 5f + r.nextFloat() * 6f, r.nextFloat() * 720f - 360f, r.nextInt(4), r.nextInt(3)) }
    }
    val palette = listOf(colors.mid, colors.accent, colors.deep, colors.primary)
    Canvas(modifier) {
        val p = t.value
        if (p >= 1f) return@Canvas
        val cx = size.width / 2f
        val cy = size.height * 0.36f
        val reach = size.minDimension * 0.55f
        val alpha = (1f - p).coerceIn(0f, 1f)
        for (b in bits) {
            val a = b.angle * PI.toFloat() / 180f
            val d = reach * b.speed * (1f - (1f - p) * (1f - p))
            val x = cx + cos(a) * d
            val y = cy + sin(a) * d + p * p * size.height * 0.25f
            val col = palette[b.color].copy(alpha = alpha)
            val s = b.size.dp.toPx()
            rotate(b.spin * p, Offset(x, y)) {
                when (b.shape) {
                    0 -> drawCircle(col, s / 2f, Offset(x, y))
                    1 -> drawRect(col, Offset(x - s / 2f, y - s / 4f), androidx.compose.ui.geometry.Size(s, s / 2f))
                    else -> {
                        val tri = Path().apply { moveTo(x, y - s / 2f); lineTo(x + s / 2f, y + s / 2f); lineTo(x - s / 2f, y + s / 2f); close() }
                        drawPath(tri, col)
                    }
                }
            }
        }
    }
}

/** تیک دایره‌ای که با انیمیشن کشیده می‌شود (در OFF کامل و ایستا). */
@Composable
fun WashCheckDraw(colors: WashColors, modifier: Modifier = Modifier) {
    val level = washMotionLevel()
    val t = remember { Animatable(if (level == WashMotionLevel.OFF) 1f else 0f) }
    LaunchedEffect(Unit) { if (level != WashMotionLevel.OFF) t.animateTo(1f, tween(if (level == WashMotionLevel.FULL) 700 else 380, easing = FastOutSlowInEasing)) }
    Canvas(modifier) {
        val p = t.value
        val w = size.minDimension
        val stroke = w * 0.09f
        val ring = (p / 0.6f).coerceIn(0f, 1f)
        drawArc(
            color = colors.primary,
            startAngle = -90f,
            sweepAngle = 360f * ring,
            useCenter = false,
            topLeft = Offset(stroke / 2f, stroke / 2f),
            size = androidx.compose.ui.geometry.Size(w - stroke, w - stroke),
            style = Stroke(stroke, cap = StrokeCap.Round)
        )
        val check = ((p - 0.45f) / 0.55f).coerceIn(0f, 1f)
        if (check > 0f) {
            val path = Path().apply {
                moveTo(w * 0.28f, w * 0.52f)
                lineTo(w * 0.44f, w * 0.68f)
                lineTo(w * 0.74f, w * 0.36f)
            }
            val pm = PathMeasure()
            pm.setPath(path, false)
            val seg = Path()
            pm.getSegment(0f, pm.length * check, seg, true)
            drawPath(seg, colors.primary, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

/** صفحهٔ تکمیل درس: جام + تیک + کاغذرنگی + «بعدی: …». همهٔ متن‌ها و گزینه‌های صفحهٔ تکمیل قبلی حفظ شده‌اند. */
@Composable
fun WashCompletion(
    colors: WashColors,
    nextTitle: String?,
    onNext: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxSize().testTag("wash_lesson_complete")) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                WashIllustration("complete", colors, Modifier.size(150.dp))
                WashCheckDraw(colors, Modifier.size(52.dp))
            }
            Text("آفرین!", style = MaterialTheme.typography.headlineMedium, color = colors.primary)
            Text("درس تمام شد!", style = MaterialTheme.typography.displaySmall, color = colors.ink, textAlign = TextAlign.Center)
            Text(
                "این درس تمام شد و ذخیره شد. مرورش به‌موقع در «امروز» می‌آید.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSoft,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            if (nextTitle != null) {
                WashButton(
                    text = "بعدی: $nextTitle",
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    onClick = onNext,
                    container = colors.primary,
                    content = colors.onPrimary,
                    modifier = Modifier.fillMaxWidth().testTag("wash_next_lesson")
                )
            }
            WashGhostButton("فعلاً کافی است، برگرد", onClick = onBack, modifier = Modifier.fillMaxWidth())
        }
        WashConfetti(colors, Modifier.fillMaxSize())
    }
}

