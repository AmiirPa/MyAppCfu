package com.example.ui.calm.art

import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import com.example.ui.theme.BackgroundStyle
import kotlin.math.cos
import kotlin.math.sin

/*
 * پس‌زمینه‌های تزئینی برداری: شفق رنگی، گره‌چینی ایرانی، ذرات شناور، موج‌ها و ستاره‌های چشمک‌زن.
 * همه با شفافیت کم رسم می‌شوند تا خوانایی متن آسیب نبیند.
 */

@Composable
fun AppBackdrop(style: BackgroundStyle, modifier: Modifier = Modifier.fillMaxSize()) {
    when (style) {
        BackgroundStyle.NONE -> Unit
        BackgroundStyle.AURORA -> AuroraBlobs(modifier)
        BackgroundStyle.GIRIH -> GirihPattern(modifier)
        BackgroundStyle.PARTICLES -> FloatingParticles(modifier)
        BackgroundStyle.WAVES -> WaveLines(modifier)
        BackgroundStyle.DAWN -> DawnGlow(modifier)
        BackgroundStyle.BOKEH -> SoftBokeh(modifier)
    }
}

/**
 * «سپیده‌دم»: یک هالهٔ رنگی بسیار ملایم از بالای صفحه که آرام نفس می‌کشد.
 * ارزان‌ترین پس‌زمینه: هر فریم فقط یک مستطیل با گرادیان شعاعی (مقدار حلقه فقط در مرحلهٔ رسم خوانده می‌شود،
 * پس هیچ بازترکیبی رخ نمی‌دهد). با «کاهش حرکت» ثابت می‌ماند.
 */
@Composable
fun DawnGlow(modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val t = rememberLoop(16000, reverse = true, still = 0.5f)
    val top = c.primaryContainer.copy(alpha = if (dark) 0.35f else 0.55f)
    val side = c.tertiaryContainer.copy(alpha = if (dark) 0.22f else 0.35f)
    Canvas(modifier.graphicsLayer()) {
        val p = t.value
        val r1 = size.maxDimension * (0.55f + 0.06f * p)
        drawRect(Brush.radialGradient(listOf(top, Color.Transparent), Offset(size.width * (0.75f - 0.1f * p), -size.height * 0.05f), r1))
        val r2 = size.maxDimension * (0.40f + 0.05f * (1f - p))
        drawRect(Brush.radialGradient(listOf(side, Color.Transparent), Offset(size.width * (0.1f + 0.08f * p), size.height * 0.95f), r2))
    }
}

/** «نورهای نرم»: چند دایرهٔ محو بزرگ که بسیار کند جابه‌جا می‌شوند (۶ دایره در هر فریم). */
@Composable
fun SoftBokeh(modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val t = rememberLoop(30000)
    val a = if (dark) 0.10f else 0.12f
    val spots = remember(c.primary, c.secondary, c.tertiary, a) {
        listOf(
            Triple(c.primary.copy(alpha = a), floatArrayOf(0.15f, 0.12f, 0.22f), 0f),
            Triple(c.tertiary.copy(alpha = a), floatArrayOf(0.85f, 0.30f, 0.18f), 1.3f),
            Triple(c.secondary.copy(alpha = a), floatArrayOf(0.30f, 0.62f, 0.20f), 2.2f),
            Triple(c.primary.copy(alpha = a * 0.8f), floatArrayOf(0.78f, 0.80f, 0.24f), 3.1f),
            Triple(c.tertiary.copy(alpha = a * 0.7f), floatArrayOf(0.55f, 0.45f, 0.12f), 4.0f),
            Triple(c.secondary.copy(alpha = a * 0.8f), floatArrayOf(0.08f, 0.92f, 0.16f), 5.2f)
        )
    }
    Canvas(modifier.graphicsLayer()) {
        val time = t.value * TAU
        spots.forEach { (color, p, ph) ->
            val center = Offset(
                size.width * (p[0] + 0.04f * cos(time + ph)),
                size.height * (p[1] + 0.03f * sin(time * 0.7f + ph))
            )
            val radius = size.minDimension * p[2]
            drawCircle(Brush.radialGradient(listOf(color, Color.Transparent), center, radius), radius, center)
        }
    }
}

/** لکه‌های رنگی نرم و لغزان (شفق) — حرکت مداری آهسته با فازهای متفاوت. */
@Composable
fun AuroraBlobs(modifier: Modifier = Modifier, intensity: Float = 1f) {
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val a = (if (dark) 0.16f else 0.10f) * intensity
    val t = rememberLoop(26000)
    val blobs = remember(c.primary, c.tertiary, c.secondary, a) {
        listOf(
            Triple(c.primary.copy(alpha = a), Offset(0.85f, 0.08f), 0.62f),
            Triple(c.tertiary.copy(alpha = a * 0.8f), Offset(0.10f, 0.32f), 0.55f),
            Triple(c.secondary.copy(alpha = a * 0.7f), Offset(0.70f, 0.82f), 0.60f)
        )
    }
    Canvas(modifier.graphicsLayer()) {
        val time = t.value
        blobs.forEachIndexed { i, (color, anchor, r) ->
            val ph = time * TAU + i * 2.1f
            val center = Offset(
                size.width * (anchor.x + 0.06f * cos(ph)),
                size.height * (anchor.y + 0.04f * sin(ph * (1f + i * 0.3f)))
            )
            val radius = size.minDimension * r * (1f + 0.06f * sin(ph * 2f))
            drawCircle(
                brush = Brush.radialGradient(listOf(color, Color.Transparent), center, radius),
                radius = radius,
                center = center
            )
        }
    }
}

/** الگوی گره‌چینی ستارهٔ هشت‌پر با چرخش بسیار آهسته (اختلاف منظر). */
@Composable
fun GirihPattern(modifier: Modifier = Modifier, cell: Float = 120f) {
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val line = c.primary.copy(alpha = if (dark) 0.10f else 0.07f)
    val t = rememberLoop(60000, still = 0f)
    Canvas(modifier.graphicsLayer()) {
        val shift = t.value * cell
        val star = Path().apply {
            val r1 = cell * 0.42f
            val r2 = cell * 0.24f
            for (k in 0 until 16) {
                val r = if (k % 2 == 0) r1 else r2
                val ang = k * TAU / 16f
                val x = r * cos(ang)
                val y = r * sin(ang)
                if (k == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        val cols = (size.width / cell).toInt() + 3
        val rows = (size.height / cell).toInt() + 3
        for (row in -1 until rows) for (col in -1 until cols) {
            val ox = col * cell + (if (row % 2 == 0) 0f else cell / 2f) - shift % cell
            val oy = row * cell * 0.87f
            translate(ox, oy) {
                drawPath(star, line, style = Stroke(1.2f))
                drawCircle(line, radius = cell * 0.08f, center = Offset.Zero, style = Stroke(1f))
            }
        }
    }
}

/** ذرات نوری شناور که با سرعت و فاز متفاوت بالا می‌روند و چشمک می‌زنند. */
@Composable
fun FloatingParticles(modifier: Modifier = Modifier, count: Int = 26) {
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val t = rememberLoop(18000)
    val seeds = remember(count) {
        val rnd = java.util.Random(42)
        List(count) { floatArrayOf(rnd.nextFloat(), rnd.nextFloat(), 0.4f + rnd.nextFloat(), rnd.nextFloat()) }
    }
    val colors = remember(c.primary, c.tertiary, c.secondary) { listOf(c.primary, c.tertiary, c.secondary) }
    Canvas(modifier.graphicsLayer()) {
        seeds.forEachIndexed { i, s ->
            val prog = (t.value * s[2] + s[1]) % 1f
            val x = size.width * (s[0] + 0.03f * sin((prog + s[3]) * TAU * 2))
            val y = size.height * (1.05f - prog * 1.1f)
            val tw = 0.5f + 0.5f * sin((t.value * 6f + s[3]) * TAU)
            val base = colors[i % colors.size]
            drawCircle(
                base.copy(alpha = (if (dark) 0.30f else 0.18f) * tw),
                radius = 2.5f + 4f * s[3],
                center = Offset(x, y)
            )
        }
    }
}

/** خطوط موجی لایه‌ای با سرعت متفاوت (اختلاف منظر). */
@Composable
fun WaveLines(modifier: Modifier = Modifier, lines: Int = 5) {
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val t = rememberLoop(14000)
    val path = remember { Path() }
    Canvas(modifier.graphicsLayer()) {
        for (l in 0 until lines) {
            path.reset()
            val baseY = size.height * (0.15f + l * 0.18f)
            val amp = 18f + l * 6f
            val speed = 1f + l * 0.35f
            var x = 0f
            path.moveTo(0f, baseY)
            while (x <= size.width + 20f) {
                val y = baseY + amp * sin((x / size.width * 2f + t.value * speed) * TAU)
                path.lineTo(x, y)
                x += 16f
            }
            val color = (if (l % 2 == 0) c.primary else c.tertiary).copy(alpha = if (dark) 0.10f else 0.07f)
            drawPath(path, color, style = Stroke(width = 2f + l, cap = StrokeCap.Round))
        }
    }
}

/** ستاره‌های چهارپر چشمک‌زن برای قاب‌های قهرمانی. */
@Composable
fun TwinkleStars(modifier: Modifier = Modifier, color: Color = Color.White, count: Int = 9) {
    val t = rememberLoop(3200)
    val seeds = remember(count) {
        val rnd = java.util.Random(7)
        List(count) { floatArrayOf(rnd.nextFloat(), rnd.nextFloat(), rnd.nextFloat(), 0.5f + rnd.nextFloat()) }
    }
    // classic-perf: یک Path بازاستفاده می‌شود (پیش‌تر در هر فریم برای هر ستاره یک Path تازه ساخته می‌شد).
    val p = remember { Path() }
    Canvas(modifier.graphicsLayer()) {
        seeds.forEach { s ->
            val k = 0.5f + 0.5f * sin((t.value + s[2]) * TAU)
            val r = (4f + 6f * s[3]) * (0.5f + 0.5f * k)
            val center = Offset(size.width * s[0], size.height * s[1])
            p.reset()
            p.apply {
                moveTo(center.x, center.y - r)
                quadraticTo(center.x, center.y, center.x + r, center.y)
                quadraticTo(center.x, center.y, center.x, center.y + r)
                quadraticTo(center.x, center.y, center.x - r, center.y)
                quadraticTo(center.x, center.y, center.x, center.y - r)
                close()
            }
            drawPath(p, color.copy(alpha = 0.35f + 0.55f * k))
        }
    }
}

/** حلقه‌های متحدالمرکز چرخان (برای پشت آواتار و نشان‌ها). */
@Composable
fun OrbitRings(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary) {
    val t = rememberLoop(16000, still = 0.1f)
    Canvas(modifier.graphicsLayer()) {
        val r0 = size.minDimension / 2f
        for (i in 0 until 3) {
            val r = r0 * (0.62f + i * 0.17f)
            rotate((if (i % 2 == 0) 1 else -1) * t.value * 360f * (1f - i * 0.2f)) {
                drawArc(
                    color.copy(alpha = 0.28f - i * 0.07f),
                    startAngle = 0f, sweepAngle = 250f - i * 40f, useCenter = false,
                    topLeft = Offset(center.x - r, center.y - r),
                    size = androidx.compose.ui.geometry.Size(r * 2, r * 2),
                    style = Stroke(width = 3f, cap = StrokeCap.Round)
                )
                drawCircle(color.copy(alpha = 0.7f), radius = 4.5f, center = Offset(center.x + r, center.y))
            }
        }
    }
}
