package com.example.ui.calm

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/*
 * perf-jank: بنرهای تصویری بزرگ (1376x768) پیش‌تر با painterResource در ترد UI رمزگشایی می‌شدند
 * و به‌خاطر بودن در res/drawable/ روی صفحه‌های xxhdpi/xxxhdpi تا ۴ برابر بزرگ (۵۵۰۴×۳۰۷۲) و ~۶۸ مگابایت
 * می‌شدند. این‌جا:
 * 1) رمزگشایی فقط روی Dispatchers.IO و با inSampleSize متناسب با عرض واقعی کارت + RGB_565 انجام می‌شود؛
 * 2) نتیجه در LruCache نگه داشته می‌شود تا پیمایش و بازگشت بی‌درنگ باشد؛
 * 3) تا آماده شدن تصویر، اسکریم و متن زیر/روی آن فوراً بدون مکث کشیده می‌شوند.
 */
private object BannerBitmapCache {
    private val cache = LruCache<Long, ImageBitmap>(12)

    private fun key(@DrawableRes resId: Int, targetWidthPx: Int): Long =
        (resId.toLong() shl 32) or (targetWidthPx.toLong() and 0xFFFFFFFFL)

    fun get(@DrawableRes resId: Int, targetWidthPx: Int): ImageBitmap? =
        cache.get(key(resId, targetWidthPx))

    fun put(@DrawableRes resId: Int, targetWidthPx: Int, bmp: ImageBitmap) {
        cache.put(key(resId, targetWidthPx), bmp)
    }
}

private fun calculateInSampleSize(rawWidth: Int, reqWidth: Int): Int {
    var sample = 1
    if (rawWidth > reqWidth) {
        var halfWidth = rawWidth / 2
        while (halfWidth / sample >= reqWidth) {
            sample *= 2
        }
        // برای 1376px و هدف ~700-800px دست‌کم sample=2 بگیریم تا حافظه ۴× کمتر شود.
        if (sample == 1 && rawWidth >= (reqWidth * 3) / 2) {
            sample = 2
        }
    }
    return sample.coerceAtLeast(1)
}

internal fun decodeSampledBannerBitmap(
    context: Context,
    @DrawableRes resId: Int,
    targetWidthPx: Int = 720
): ImageBitmap? {
    BannerBitmapCache.get(resId, targetWidthPx)?.let { return it }
    return runCatching {
        val res = context.applicationContext.resources
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(res, resId, bounds)
        val sample = calculateInSampleSize(bounds.outWidth, targetWidthPx)
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.RGB_565
            inScaled = false
            inDither = true
        }
        val bitmap = BitmapFactory.decodeResource(res, resId, opts) ?: return null
        val image = bitmap.asImageBitmap()
        BannerBitmapCache.put(resId, targetWidthPx, image)
        image
    }.getOrNull()
}

fun prewarmBannerBitmaps(context: Context) {
    val app = context.applicationContext
    val heroes = intArrayOf(
        R.drawable.img_ensani_bridge_hero,
        R.drawable.img_root_school_hero,
        R.drawable.img_farhangian_hero,
        R.drawable.img_zero_academy_hero,
        R.drawable.img_mastery_labs_hero,
        R.drawable.img_mindmap_hero,
        R.drawable.img_zero_guide_hero
    )
    for (id in heroes) {
        runCatching { decodeSampledBannerBitmap(app, id, 720) }
    }
}

@Composable
fun rememberAsyncBannerPainter(
    @DrawableRes resId: Int,
    targetWidthPx: Int = 720
): Painter? {
    val context = LocalContext.current.applicationContext
    val immediate = BannerBitmapCache.get(resId, targetWidthPx)
    val imageBitmap by produceState(initialValue = immediate, resId, targetWidthPx) {
        if (value == null) {
            value = withContext(Dispatchers.IO) {
                decodeSampledBannerBitmap(context, resId, targetWidthPx)
            }
        }
    }
    return remember(imageBitmap) { imageBitmap?.let { BitmapPainter(it) } }
}

@Composable
fun AsyncBannerImage(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center,
    targetWidthPx: Int = 720
) {
    val painter = rememberAsyncBannerPainter(resId = resId, targetWidthPx = targetWidthPx)
    if (painter != null) {
        Image(
            painter = painter,
            contentDescription = contentDescription,
            contentScale = contentScale,
            alignment = alignment,
            modifier = modifier
        )
    }
}
