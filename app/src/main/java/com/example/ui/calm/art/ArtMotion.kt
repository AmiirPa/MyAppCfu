package com.example.ui.calm.art

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.example.ui.theme.LocalAppThemeController
import android.provider.Settings
import androidx.compose.ui.platform.LocalContext
import com.example.ui.theme.rememberUiPrefs

/*
 * موتور حرکت تصاویر برداری.
 * مقدار انیمیشن به‌صورت State برگردانده می‌شود و فقط داخل لامبدای رسم خوانده می‌شود؛
 * بنابراین هر فریم فقط مرحلهٔ «رسم» دوباره اجرا می‌شود، نه ترکیب (recomposition).
 */

/** آیا انیمیشن‌های تزئینی بی‌پایان مجازند؟ (سطح انیمیشن «کامل» و کاهش حرکت خاموش) */
@Composable
fun artMotionEnabled(): Boolean = if (com.example.ui.theme.isMinimalUi()) artMotionEnabledMinimal() else artMotionEnabledClassic()

@Composable
private fun artMotionEnabledClassic(): Boolean {
    val controller = LocalAppThemeController.current
    val prefs = rememberUiPrefs()
    return prefs.decorativeMotion && !controller.reduceMotionEnabled && !systemAnimationsOff()
}

@Composable
private fun artMotionEnabledMinimal(): Boolean = false // minimal-ui: هیچ انیمیشن تزئینی بی‌پایانی پخش نمی‌شود.

/**
 * گزینهٔ دسترس‌پذیری سیستم «حذف پویانمایی‌ها» (Animator duration scale = 0).
 * یک بار برای هر Context خوانده می‌شود؛ خواندنش ارزان است و هیچ‌وقت در هر فریم اجرا نمی‌شود.
 */
@Composable
fun systemAnimationsOff(): Boolean {
    val ctx = LocalContext.current
    return remember(ctx) {
        runCatching {
            Settings.Global.getFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
    }
}

/** «کاهش حرکت» مؤثر: کلید داخل برنامه یا گزینهٔ «حذف پویانمایی‌ها»ی سیستم. */
@Composable
fun reduceMotion(): Boolean = LocalAppThemeController.current.reduceMotionEnabled || systemAnimationsOff()

/**
 * یک حلقهٔ زمانی ۰ تا ۱. اگر حرکت خاموش باشد، مقدار ثابت [still] برمی‌گردد
 * تا تصویر در یک حالت زیبای ایستا بماند.
 */
@Composable
fun rememberLoop(
    durationMillis: Int,
    reverse: Boolean = false,
    easing: Easing = LinearEasing,
    still: Float = 0.35f,
    delayMillis: Int = 0
): State<Float> {
    // perf: به‌جای InfiniteTransition یک حلقهٔ سبک روی ساعت فریم:
    //  • وقتی صفحه دیده نمی‌شود (تب کناری صفحه‌گردان، برنامه در پس‌زمینه) کاملاً می‌ایستد و
    //    هنگام بازگشت از همان فاز ادامه می‌دهد؛
    //  • مقدار فقط در State نوشته می‌شود و مصرف‌کننده‌ها آن را در مرحلهٔ رسم می‌خوانند.
    val motion = artMotionEnabled()
    val active = motion && LocalArtMotionActive.current
    val value = remember { mutableFloatStateOf(still) }
    val elapsedHolder = remember { longArrayOf(0L) }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    LaunchedEffect(active, motion, durationMillis, reverse, easing, delayMillis, lifecycleOwner) {
        if (!active) {
            // حرکت خاموش: قاب ایستای زیبا؛ صفحهٔ دیده‌نشده: همان فاز فعلی نگه داشته می‌شود.
            if (!motion) value.floatValue = still
            return@LaunchedEffect
        }
        lifecycleOwner.lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
            val total = durationMillis.coerceAtLeast(1).toLong() * 1_000_000L
            val delayN = delayMillis.coerceAtLeast(0).toLong() * 1_000_000L
            var origin = -1L
            // classic-perf: سقف نرخ بازرسم تزئینی. حلقه‌ها پیش‌تر در هر vsync (۶۰/۹۰/۱۲۰Hz) State را می‌نوشتند و
            // ده‌ها بوم هم‌زمان در هر فریم دوباره رسم می‌شدند. اکنون مقدار حداکثر ۳۰ بار در ثانیه (حلقه‌های کند
            // ≥ ۱۰ ثانیه: ۲۰ بار) نوشته می‌شود؛ در فریم‌های میانی هیچ بازرسمی رخ نمی‌دهد. حرکت این حلقه‌ها
            // آهسته است، پس تصویر و ریتم همان می‌ماند. (بدون delay تا آزمون‌ها و idle رفتار قبلی را داشته باشند.)
            val minStep = minFrameIntervalNanos(durationMillis)
            var lastWrite = Long.MIN_VALUE
            while (true) {
                androidx.compose.animation.core.withInfiniteAnimationFrameNanos { now ->
                    if (origin < 0L) origin = now - elapsedHolder[0]
                    val elapsed = now - origin
                    elapsedHolder[0] = elapsed
                    if (lastWrite != Long.MIN_VALUE && now - lastWrite < minStep) return@withInfiniteAnimationFrameNanos
                    lastWrite = now
                    val e = elapsed - delayN
                    value.floatValue = if (e <= 0L) {
                        easing.transform(0f)
                    } else {
                        val cycle = e / total
                        val frac = (e % total).toFloat() / total.toFloat()
                        val raw = if (reverse && cycle % 2L == 1L) 1f - frac else frac
                        easing.transform(raw)
                    }
                }
            }
        }
    }
    return value
}

/** فاصلهٔ کمینهٔ دو بازرسم حلقهٔ تزئینی (نانوثانیه): ۳۰fps، و برای حلقه‌های بسیار کند (≥ ۱۰ ثانیه) ۲۰fps. */
internal fun minFrameIntervalNanos(durationMillis: Int): Long =
    if (durationMillis >= 10_000) 50_000_000L else 33_000_000L

/**
 * آیا تصاویر متحرکِ این بخش از درخت دیده می‌شوند؟ صفحه‌گردان تب‌ها برای صفحه‌های کناری
 * (که از پیش ساخته شده‌اند ولی دیده نمی‌شوند) false می‌دهد تا حلقه‌های تزئینی‌شان بایستند.
 */
val LocalArtMotionActive = androidx.compose.runtime.compositionLocalOf { true }

/** حلقهٔ رفت‌وبرگشتی نرم (برای شناوری و تپش). */
@Composable
fun rememberBreath(durationMillis: Int = 2600, still: Float = 0.5f): State<Float> =
    rememberLoop(durationMillis, reverse = true, easing = FastOutSlowInEasing, still = still)

internal fun Color.mix(other: Color, t: Float): Color = lerp(this, other, t.coerceIn(0f, 1f))

internal const val TAU = (Math.PI * 2).toFloat()

internal fun wave(t: Float, phase: Float = 0f): Float =
    kotlin.math.sin((t + phase) * TAU)
