package com.example.ui.calm.art

import ir.konkur.planner.ui.theme.pxHue
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/*
 * «زنده و رنگی»: رنگ‌های اشباع‌شده، گرادیان هر درس/ابزار، کاشی‌های آیکون رنگی متحرک،
 * حلقهٔ جشن و کاغذرنگی. همهٔ حرکت‌ها از تنظیم «سطح انیمیشن» و «کاهش حرکت» پیروی می‌کنند
 * (از طریق rememberLoop) و فقط در مرحلهٔ رسم خوانده می‌شوند (بدون recomposition در هر فریم).
 */
object Vivid {
    /** جفت‌رنگ‌های گرادیان شاد (شروع، پایان). */
    val gradients: List<List<Color>> get() = listOf(
        listOf(pxHue(0xFF7C4DFF), pxHue(0xFFB388FF)), // بنفش
        listOf(pxHue(0xFFFF4F8B), pxHue(0xFFFF8A65)), // صورتی ← مرجانی
        listOf(pxHue(0xFF00B8D4), pxHue(0xFF2979FF)), // فیروزه‌ای ← آبی
        listOf(pxHue(0xFF00C853), pxHue(0xFF00BFA5)), // سبز ← سبزآبی
        listOf(pxHue(0xFFFF9100), pxHue(0xFFFFC400)), // نارنجی ← زرد
        listOf(pxHue(0xFFD500F9), pxHue(0xFF651FFF)), // ارغوانی
        listOf(pxHue(0xFFFF1744), pxHue(0xFFFF6E40)), // قرمز ← نارنجی
        listOf(pxHue(0xFF2962FF), pxHue(0xFF00B0FF)), // آبی پررنگ
        listOf(pxHue(0xFF00BFA5), pxHue(0xFF64DD17)), // سبزآبی ← لیمویی
        listOf(pxHue(0xFFF50057), pxHue(0xFFAA00FF))  // سرخابی ← بنفش
    )

    /** گرادیان پایدار برای یک کلید (شناسهٔ ابزار، عنوان و …). */
    fun pick(key: String): List<Color> = gradients[abs(key.hashCode()) % gradients.size]

    /** گرادیان اختصاصی هر درس: رنگ خود درس، اشباع‌شده، به‌اضافهٔ یک رنگ هم‌خانوادهٔ چرخیده. */
    fun subject(subjectId: String, base: Color): List<Color> {
        val fixed = when (subjectId) {
            "math" -> listOf(pxHue(0xFF2979FF), pxHue(0xFF00B8D4))
            "farsi" -> listOf(pxHue(0xFFFF4F8B), pxHue(0xFFFF8A65))
            "fonoon", "arooz" -> listOf(pxHue(0xFFD500F9), pxHue(0xFFFF4081))
            "arabic" -> listOf(pxHue(0xFF00C853), pxHue(0xFF00BFA5))
            "history", "history_geo" -> listOf(pxHue(0xFFFF9100), pxHue(0xFFFF5252))
            "geography", "social_studies" -> listOf(pxHue(0xFF00BFA5), pxHue(0xFF2979FF))
            "sociology", "social_psych_econ" -> listOf(pxHue(0xFF7C4DFF), pxHue(0xFF448AFF))
            "philosophy", "logic" -> listOf(pxHue(0xFF651FFF), pxHue(0xFFD500F9))
            "psychology", "tafakkor" -> listOf(pxHue(0xFFFF4081), pxHue(0xFFAA00FF))
            "economics" -> listOf(pxHue(0xFF00C853), pxHue(0xFFFFC400))
            "english" -> listOf(pxHue(0xFF2962FF), pxHue(0xFFFF4081))
            "dini", "quran", "payam", "hedyeh" -> listOf(pxHue(0xFF00BFA5), pxHue(0xFF00C853))
            "farhangian", "study_methods" -> listOf(pxHue(0xFFFF6D00), pxHue(0xFFFFC400))
            "science" -> listOf(pxHue(0xFF00B0FF), pxHue(0xFF64DD17))
            else -> null
        }
        return fixed ?: gradientFrom(base)
    }

    fun gradientFrom(base: Color): List<Color> {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(base.toArgb(), hsv)
        // رنگ خاکستری/خنثی ← گرادیان بنفش شاد (به‌جای قرمز تصادفی)
        if (hsv[1] < 0.15f) return gradients[0]
        return listOf(saturate(base), hueShift(saturate(base), 34f))
    }

    fun saturate(c: Color, minSat: Float = 0.72f, minVal: Float = 0.86f): Color {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(c.toArgb(), hsv)
        hsv[1] = hsv[1].coerceAtLeast(minSat)
        hsv[2] = hsv[2].coerceAtLeast(minVal)
        return Color(android.graphics.Color.HSVToColor(hsv))
    }

    fun hueShift(c: Color, degrees: Float): Color {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(c.toArgb(), hsv)
        hsv[0] = (hsv[0] + degrees + 360f) % 360f
        return Color(android.graphics.Color.HSVToColor(hsv))
    }

    /** رنگ هر تب نوار پایین. */
    fun forGlyph(g: NavGlyph): List<Color> = when (g) {
        NavGlyph.TODAY -> listOf(pxHue(0xFFFF9100), pxHue(0xFFFF4F8B))
        NavGlyph.PLAN -> listOf(pxHue(0xFF7C4DFF), pxHue(0xFF2979FF))
        NavGlyph.SUBJECTS -> listOf(pxHue(0xFF2979FF), pxHue(0xFF00B8D4))
        NavGlyph.PRACTICE -> listOf(pxHue(0xFF00C853), pxHue(0xFF00BFA5))
        NavGlyph.TOOLS -> listOf(pxHue(0xFF7C4DFF), pxHue(0xFFD500F9))
        NavGlyph.ME -> listOf(pxHue(0xFFFF4F8B), pxHue(0xFFAA00FF))
    }
}

/** نوع حرکت حلقه‌ای ملایم آیکون. */
enum class IconMotion { BOUNCE, ROTATE, PULSE, WIGGLE, SHIMMER, NONE }

/** حرکت حلقه‌ای آیکون؛ اگر انیمیشن خاموش یا «کاهش حرکت» روشن باشد، ایستا می‌ماند. */
fun Modifier.iconLoop(motion: IconMotion, seed: Int = 0): Modifier = composed {
    if (motion == IconMotion.NONE || motion == IconMotion.SHIMMER) return@composed this
    val period = when (motion) {
        IconMotion.ROTATE -> 9000
        IconMotion.BOUNCE -> 2400
        IconMotion.PULSE -> 2200
        else -> 3000
    } + (abs(seed) % 7) * 130
    val t: State<Float> = rememberLoop(period, still = 0f)
    val phase = (abs(seed) % 10) / 10f
    this.graphicsLayer {
        val v = t.value
        when (motion) {
            IconMotion.BOUNCE -> {
                // پرش کوتاه در ابتدای هر دوره، سپس آرام
                val local = ((v + phase) % 1f)
                val hop = if (local < 0.22f) sin(local / 0.22f * Math.PI.toFloat()) else 0f
                translationY = -hop * size.height * 0.14f
                val sq = 1f + 0.06f * hop
                scaleX = sq; scaleY = 2f - sq
            }
            IconMotion.ROTATE -> rotationZ = (v + phase) * 360f
            IconMotion.PULSE -> {
                val s = 1f + 0.08f * ((sin(((v + phase) % 1f) * TAU) + 1f) / 2f)
                scaleX = s; scaleY = s
            }
            IconMotion.WIGGLE -> rotationZ = 9f * sin(((v + phase) % 1f) * TAU)
            else -> Unit
        }
    }
}

/** درخشش مورب که از روی کاشی می‌گذرد. */
fun Modifier.shimmerSweep(seed: Int = 0): Modifier = composed {
    val t = rememberLoop(3600 + (abs(seed) % 5) * 200, still = -1f)
    drawWithContent {
        drawContent()
        val v = t.value
        if (v >= 0f) {
            val x = size.width * (-0.6f + 2.2f * v)
            drawRect(
                brush = Brush.linearGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = 0.38f), Color.Transparent),
                    start = Offset(x - size.width * 0.35f, 0f),
                    end = Offset(x + size.width * 0.35f, size.height)
                )
            )
        }
    }
}

/**
 * کاغذرنگی جشن (یک‌بار، ~۱٫۸ ثانیه). فقط وقتی انیمیشن تزئینی مجاز است رسم می‌شود.
 */
@Composable
fun ConfettiBurst(modifier: Modifier = Modifier, key: Any = Unit, pieces: Int = 46) {
    if (!artMotionEnabled()) return
    val progress = remember(key) { Animatable(0f) }
    LaunchedEffect(key) { progress.animateTo(1f, tween(1800, easing = LinearEasing)) }
    val specs = remember(key) {
        val rnd = java.util.Random(key.hashCode().toLong())
        List(pieces) {
            floatArrayOf(
                rnd.nextFloat(),                 // x شروع
                0.55f + rnd.nextFloat() * 0.9f,  // سرعت
                (rnd.nextFloat() - 0.5f) * 0.6f, // رانش افقی
                rnd.nextFloat() * 360f,          // چرخش
                rnd.nextInt(Vivid.gradients.size).toFloat()
            )
        }
    }
    Canvas(modifier) {
        val p = progress.value
        if (p >= 1f) return@Canvas
        val alpha = if (p > 0.75f) (1f - p) / 0.25f else 1f
        specs.forEach { s ->
            val x = size.width * (s[0] + s[2] * p)
            val y = -20f + size.height * p * s[1] + 0.5f * 900f * p * p
            val color = Vivid.gradients[s[4].toInt()][0].copy(alpha = alpha)
            val w = 14f; val h = 8f
            val ang = Math.toRadians((s[3] + p * 720f).toDouble())
            val dx = (cos(ang) * w / 2).toFloat()
            val dy = (sin(ang) * w / 2).toFloat()
            drawLine(color, Offset(x - dx, y - dy), Offset(x + dx, y + dy), strokeWidth = h)
        }
    }
}

