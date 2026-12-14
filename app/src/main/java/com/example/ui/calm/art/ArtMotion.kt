package com.example.ui.calm.art

import android.provider.Settings
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import com.example.ui.theme.LocalAppThemeController
import kotlin.math.sin

/*
 * موتور حرکت سبک: در طراحی مینیمال هیچ حلقهٔ انیمیشنی بی‌پایان در پس‌زمینه اجرا نمی‌شود
 * تا رابط کاربری کاملاً روان، بدون مصرف باتری و بدون افت فریم باشد.
 */

@Composable
fun artMotionEnabled(): Boolean = false

@Composable
fun systemAnimationsOff(): Boolean {
    val ctx = LocalContext.current
    return remember(ctx) {
        runCatching {
            Settings.Global.getFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
    }
}

/** فقط خواست کاربر/سیستم برای «کاهش حرکت» (نه حالت هانوفر): برای حرکت‌های کوتاه و ارزان (محو شدن، فشار، گذار گام). */
@Composable
fun reduceMotionUser(): Boolean = LocalAppThemeController.current.reduceMotionEnabled || systemAnimationsOff()

/**
 * حرکت‌های سنگین (هنر متحرک، نمودار و نقشهٔ ذهنی متحرک، بنرها): خاموش وقتی کاربر/سیستم خواسته یا
 * «حالت گوشی دکمه‌ای (هانوفر)» روشن است (۲ گیگ رم / Mali-T720). حرکت‌های سبک با [reduceMotionUser] می‌مانند.
 */
@Composable
fun reduceMotion(): Boolean = reduceMotionUser() || com.example.ui.keypad.keypadModeActive()

@Composable
fun rememberLoop(
    durationMillis: Int,
    reverse: Boolean = false,
    easing: Easing = LinearEasing,
    still: Float = 0.35f,
    delayMillis: Int = 0
): State<Float> = remember(still) { mutableFloatStateOf(still) }

val LocalArtMotionActive = compositionLocalOf { true }

@Composable
fun rememberBreath(durationMillis: Int = 2600, still: Float = 0.5f): State<Float> =
    remember(still) { mutableFloatStateOf(still) }

internal fun Color.mix(other: Color, t: Float): Color = lerp(this, other, t.coerceIn(0f, 1f))

internal const val TAU = (Math.PI * 2).toFloat()

internal fun wave(t: Float, phase: Float = 0f): Float = sin((t + phase) * TAU)
