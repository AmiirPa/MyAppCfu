package com.example.ui.calm.art.backgrounds

import android.content.Context
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.example.ui.calm.art.artMotionEnabled
import kotlinx.coroutines.delay

/*
 * موتور زمان و لایه‌های پس‌زمینه.
 *  - زمان با نرخ محدود (مثلاً ۱۵ تا ۲۴ فریم در ثانیه) جلو می‌رود، نه ۶۰/۱۲۰؛ پس مصرف CPU/GPU کم است.
 *  - با «کاهش حرکت»، سطح انیمیشن غیرکامل، مقیاس انیمیشن سیستم صفر، حالت صرفه‌جویی باتری
 *    یا وقتی برنامه در پیش‌زمینه نیست، زمان ثابت می‌ماند و صحنه یک قاب ایستای زیباست.
 *  - هر لایه graphicsLayer خودش را دارد تا بازرسم لایهٔ متحرک، بقیهٔ برنامه را دوباره ضبط نکند.
 */

/** وقتی true باشد (پیش‌نمایش‌های انتخابگر) زمان هرگز جلو نمی‌رود. */
internal val LocalBgFrozen = staticCompositionLocalOf { false }

/** زمان ایستای خوش‌منظره برای حالت بدون حرکت. */
internal const val STILL_T = 7.3f

@Composable
internal fun bgMotionAllowed(): Boolean {
    val ctx = LocalContext.current
    val sysScale = remember(ctx) {
        runCatching {
            Settings.Global.getFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }.getOrDefault(1f)
    }
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    return artMotionEnabled() && sysScale > 0f && !LocalBgFrozen.current &&
        lifecycle.isAtLeast(Lifecycle.State.STARTED)
}

/** زمان صحنه به ثانیه، با نرخ [fps] محدود. فقط داخل لامبدای رسم خوانده شود. */
@Composable
internal fun rememberBgTime(fps: Int = 20): State<Float> {
    val time = remember { mutableFloatStateOf(STILL_T) }
    val moving = bgMotionAllowed()
    val ctx = LocalContext.current
    LaunchedEffect(moving, fps) {
        if (!moving) return@LaunchedEffect
        val pm = ctx.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val step = (1000L / fps.coerceIn(5, 30))
        var origin = -1L
        var base = time.floatValue
        var lastCheck = 0L
        var saver = false
        while (true) {
            val now = withFrameNanos { it }
            if (now - lastCheck > 3_000_000_000L) {
                saver = pm?.isPowerSaveMode == true
                lastCheck = now
            }
            if (saver) {
                origin = -1L
                base = time.floatValue
                delay(3000)
                continue
            }
            if (origin < 0) origin = now
            time.floatValue = (base + (now - origin) / 1e9f) % 3600f
            delay(step)
        }
    }
    return time
}

@Composable
internal fun isDarkBg(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.4f

/** لایهٔ ایستا: یک بار رسم و در RenderNode جداگانه نگه داشته می‌شود. */
@Composable
internal fun StaticLayer(draw: DrawScope.() -> Unit) {
    Spacer(Modifier.fillMaxSize().graphicsLayer().drawBehind(draw))
}

/** لایهٔ متحرک: [draw] باید State زمان را بخواند تا فقط مرحلهٔ رسم دوباره اجرا شود. */
@Composable
internal fun AnimLayer(draw: DrawScope.() -> Unit) {
    Spacer(Modifier.fillMaxSize().graphicsLayer().drawBehind(draw))
}

/** هش قطعی ۰ تا ۱ برای جای‌گذاری پایدار ذره‌ها بدون نگه‌داشتن آرایه. */
internal fun h1(i: Int, salt: Int = 0): Float {
    var x = i * 374761393 + salt * 668265263
    x = (x xor (x ushr 13)) * 1274126177
    x = x xor (x ushr 16)
    return (x and 0xFFFFFF) / 16777215f
}

internal fun fract(x: Float): Float = x - kotlin.math.floor(x)

/** بافت دانهٔ فیلم ۱۲۸×۱۲۸ (۶۴KB) که کاشی‌وار تکرار می‌شود؛ یک بار ساخته می‌شود. */
internal object Grain {
    private const val N = 128
    val bitmap: ImageBitmap by lazy {
        val px = IntArray(N * N) { i ->
            val v = h1(i, 91)
            val a = (v * v * 70).toInt().coerceIn(0, 255)
            val g = if (h1(i, 17) > 0.5f) 255 else 0
            (a shl 24) or (g shl 16) or (g shl 8) or g
        }
        android.graphics.Bitmap.createBitmap(px, N, N, android.graphics.Bitmap.Config.ARGB_8888).asImageBitmap()
    }
    val brush: ShaderBrush by lazy { ShaderBrush(ImageShader(bitmap, TileMode.Repeated, TileMode.Repeated)) }
}
