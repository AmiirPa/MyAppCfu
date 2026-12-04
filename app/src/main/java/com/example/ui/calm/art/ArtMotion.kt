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
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.example.ui.theme.LocalAppThemeController
import com.example.ui.theme.rememberUiPrefs
import androidx.compose.ui.platform.LocalContext

/*
 * موتور حرکت تصاویر برداری.
 * مقدار انیمیشن به‌صورت State برگردانده می‌شود و فقط داخل لامبدای رسم خوانده می‌شود؛
 * بنابراین هر فریم فقط مرحلهٔ «رسم» دوباره اجرا می‌شود، نه ترکیب (recomposition).
 */

/** آیا انیمیشن‌های تزئینی بی‌پایان مجازند؟ (سطح انیمیشن «کامل» و کاهش حرکت خاموش) */
@Composable
fun artMotionEnabled(): Boolean {
    val controller = LocalAppThemeController.current
    val prefs = rememberUiPrefs()
    return prefs.decorativeMotion && !controller.reduceMotionEnabled && !systemAnimationsOff()
}

/**
 * دسترس‌پذیری: اگر کاربر در تنظیمات اندروید «حذف پویانمایی‌ها» را روشن کرده باشد
 * (مقیاس مدت پویانمایی = ۰)، حلقه‌های تزئینی و گذارها خاموش می‌مانند.
 */
@Composable
fun systemAnimationsOff(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            android.provider.Settings.Global.getFloat(
                context.contentResolver,
                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }
}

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
    return if (artMotionEnabled()) {
        val t = rememberInfiniteTransition(label = "artLoop")
        t.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis, delayMillis = delayMillis, easing = easing),
                repeatMode = if (reverse) RepeatMode.Reverse else RepeatMode.Restart
            ),
            label = "artLoopValue"
        )
    } else {
        remember(still) { mutableFloatStateOf(still) }
    }
}

/** حلقهٔ رفت‌وبرگشتی نرم (برای شناوری و تپش). */
@Composable
fun rememberBreath(durationMillis: Int = 2600, still: Float = 0.5f): State<Float> =
    rememberLoop(durationMillis, reverse = true, easing = FastOutSlowInEasing, still = still)

internal fun Color.mix(other: Color, t: Float): Color = lerp(this, other, t.coerceIn(0f, 1f))

internal const val TAU = (Math.PI * 2).toFloat()

internal fun wave(t: Float, phase: Float = 0f): Float =
    kotlin.math.sin((t + phase) * TAU)
