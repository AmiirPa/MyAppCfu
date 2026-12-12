package com.example.ui.wash

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/*
 * تصویرسازی برداری «موج رنگ»: ImageVector ساخته‌شده از مسیرهای SVG دست‌نویس (WashArtData).
 * سبک: حباب کم‌رنگ پشت، اشیای کاغذی با خط جوهری ۳ واحدی، پرکردن با رنگ درس، چند شکل تزئینی.
 * سبک و ارزان: بدون بیت‌مپ؛ هر تصویر برای هر رنگ یک بار ساخته و در حافظهٔ کوچکی نگه داشته می‌شود.
 */
internal object WashArtCache {
    private const val MAX = 48
    private val map = object : LinkedHashMap<String, ImageVector>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ImageVector>?): Boolean = size > MAX
    }

    fun get(artKey: String, c: WashColors): ImageVector {
        val k = artKey + "|" + c.key + "|" + c.dark
        synchronized(map) { map[k]?.let { return it } }
        val v = build(artKey, c)
        synchronized(map) { map[k] = v }
        return v
    }

    private fun brush(role: Char, c: WashColors): Brush? = when (role) {
        'I' -> SolidColor(c.artInk)
        'W' -> SolidColor(c.artPaper)
        'M' -> SolidColor(c.mid)
        'P' -> SolidColor(androidx.compose.ui.graphics.lerp(Color.White, c.mid, 0.30f))
        'D' -> SolidColor(androidx.compose.ui.graphics.lerp(c.mid, Color.Black, 0.38f))
        'A' -> SolidColor(c.accent)
        else -> null
    }

    private fun build(artKey: String, c: WashColors): ImageVector {
        val b = ImageVector.Builder(
            name = "wash_$artKey",
            defaultWidth = 120.dp,
            defaultHeight = 120.dp,
            viewportWidth = 120f,
            viewportHeight = 120f
        )
        for (layer in WashArtData.layers(artKey)) {
            val nodes = runCatching { addPathNodes(layer.d) }.getOrNull() ?: continue
            b.addPath(
                pathData = nodes,
                fill = brush(layer.fill, c),
                stroke = brush(layer.stroke, c),
                strokeLineWidth = layer.width,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            )
        }
        return b.build()
    }
}

/**
 * تصویر برداری یک درس/بخش. [idle] = شناوری بسیار آرام (فقط در سطح حرکت FULL؛ در گوشی کوچک/کم‌حافظه ایستا).
 * حرکت فقط در graphicsLayer خوانده می‌شود، پس هیچ بازترکیبی در هر فریم رخ نمی‌دهد.
 */
@Composable
fun WashIllustration(
    artKey: String,
    colors: WashColors,
    modifier: Modifier = Modifier,
    idle: Boolean = true,
    contentDescription: String? = null
) {
    val vector = remember(artKey, colors.key, colors.dark) { WashArtCache.get(WashPalette.artKey(artKey), colors) }
    val painter = rememberVectorPainter(vector)
    val level = washMotionLevel()
    val semantic = if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier
    if (idle && level == WashMotionLevel.FULL) {
        val t = rememberInfiniteTransition(label = "washIdle")
        val phase = t.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(3600, easing = LinearEasing), RepeatMode.Reverse),
            label = "washIdlePhase"
        )
        val lift = with(LocalDensity.current) { 4.dp.toPx() }
        Image(
            painter = painter,
            contentDescription = null,
            modifier = modifier.then(semantic).graphicsLayer {
                val p = phase.value
                val e = p * p * (3f - 2f * p) // نرم
                translationY = -lift * e
                rotationZ = (e - 0.5f) * 2.2f
            }
        )
    } else {
        Image(painter = painter, contentDescription = null, modifier = modifier.then(semantic))
    }
}
