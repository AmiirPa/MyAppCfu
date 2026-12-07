package com.example.ui.calm.art

import android.util.LruCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import java.util.concurrent.ConcurrentHashMap

/*
 * crash-jank-fix: هنر کتاب/درس یک بار «تصویر» (ImageBitmap) می‌شود.
 *  • پیش‌تر هر قاب صدها زیرمسیرِ نقش‌مایه را روی ترد UI می‌ساخت (اولین فریم گذار صفحه) و قاب‌های متحرک
 *    در هر فریم همهٔ مسیرهای خط‌دار را دوباره رسم می‌کردند.
 *  • اکنون ساخت مسیرها و رسم ایستا روی Dispatchers.Default انجام می‌شود (BookArt تا آن لحظه گرادیان سادهٔ
 *    همان رنگ‌ها را نشان می‌دهد) و هر فریم فقط یک drawImage + لایهٔ ظریف حرکت است.
 *  • کش بر اساس «حجم بایت» محدود است (حداکثر ۲۴ مگابایت یا یک‌هشتم heap) تا تصویرک‌های یک فهرست بلند
 *    هرگز به OutOfMemory نرسند؛ بیت‌مپ‌ها recycle نمی‌شوند (ممکن است هنوز رسم شوند) و GC آزادشان می‌کند.
 */

internal class ArtRaster(val image: ImageBitmap, val art: BuiltArt)

internal object ArtRasters {
    /** بزرگ‌ترین ضلع تصویر؛ قاب‌های بزرگ‌تر کشیده رسم می‌شوند (هنر نرم است و تفاوت دیده نمی‌شود). */
    private const val MAX_SIDE = 1600

    private val maxBytes: Int = run {
        val heapEighth = Runtime.getRuntime().maxMemory() / 8
        minOf(24L * 1024 * 1024, heapEighth).coerceAtLeast(4L * 1024 * 1024).toInt()
    }

    private val cache = object : LruCache<String, ArtRaster>(maxBytes) {
        override fun sizeOf(key: String, value: ArtRaster): Int = value.image.width * value.image.height * 4
    }

    /** آخرین اندازهٔ دیده‌شدهٔ هر هنر تا بازگشت به صفحه بی‌درنگ از کش رسم شود (بدون قاب جایگزین). */
    private val lastSize = ConcurrentHashMap<String, IntSize>()

    private fun baseKey(spec: BookArtSpec, mode: ArtMode, rtl: Boolean, dark: Boolean): String =
        "${spec.hashCode()}|${spec.motif.ordinal}|${spec.seed}|${mode.ordinal}|$rtl|$dark"

    private fun clamp(px: IntSize): IntSize {
        val w = px.width.coerceAtLeast(1)
        val h = px.height.coerceAtLeast(1)
        val big = maxOf(w, h)
        if (big <= MAX_SIDE) return IntSize(w, h)
        val k = MAX_SIDE.toFloat() / big
        return IntSize((w * k).toInt().coerceAtLeast(1), (h * k).toInt().coerceAtLeast(1))
    }

    fun lastKnownSize(spec: BookArtSpec, mode: ArtMode, rtl: Boolean, dark: Boolean): IntSize =
        lastSize[baseKey(spec, mode, rtl, dark)] ?: IntSize.Zero

    /** تصویر آماده از کش (هرگز نمی‌سازد؛ امن روی ترد UI). */
    fun peek(spec: BookArtSpec, mode: ArtMode, px: IntSize, rtl: Boolean, dark: Boolean): ArtRaster? {
        if (px.width <= 0 || px.height <= 0) return null
        val s = clamp(px)
        return cache.get(baseKey(spec, mode, rtl, dark) + "|${s.width}x${s.height}")
    }

    /** ساخت (یا برداشتن از کش). روی ترد پس‌زمینه صدا بزنید. */
    fun getOrBuild(spec: BookArtSpec, mode: ArtMode, px: IntSize, rtl: Boolean, dark: Boolean, density: Float): ArtRaster? {
        if (px.width <= 0 || px.height <= 0) return null
        val base = baseKey(spec, mode, rtl, dark)
        lastSize[base] = px
        val s = clamp(px)
        val key = "$base|${s.width}x${s.height}"
        cache.get(key)?.let { return it }
        // چگالی به همان نسبت کوچک‌سازی تا ضخامت خطوط در تصویر کوچک‌شده درست بماند.
        val k = s.width.toFloat() / px.width.coerceAtLeast(1)
        val d = (density * k).coerceAtLeast(0.5f)
        val size = Size(s.width.toFloat(), s.height.toFloat())
        val art = builtArt(spec, mode, size, rtl, dark, d)
        val image = ImageBitmap(s.width, s.height, ImageBitmapConfig.Argb8888)
        CanvasDrawScope().draw(
            Density(d),
            if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
            Canvas(image),
            size
        ) { drawBookArt(art) }
        val made = ArtRaster(image, art)
        cache.put(key, made)
        return made
    }
}
