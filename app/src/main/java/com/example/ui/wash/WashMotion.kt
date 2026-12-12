package com.example.ui.wash

import android.app.ActivityManager
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext

/**
 * سطح حرکت «موج رنگ»:
 *  • FULL  — گذار رنگ، شناوری آرام تصویرها، کاغذرنگی کامل، شمارش پیوستگی.
 *  • SIMPLE — گوشی کوچک (< ۳۶۰dp) یا کم‌حافظه (isLowRamDevice یا memoryClass ≤ ۱۲۸MB، مثل هانوفر ۵۳۰۰):
 *    فقط محوشدن کوتاه و تیک تکمیل، بدون حلقه‌های بی‌پایان.
 *  • OFF   — «کاهش حرکت» در تنظیمات برنامه یا انیمیشن‌های خاموش سیستم: هیچ حرکتی.
 */
enum class WashMotionLevel { FULL, SIMPLE, OFF }

private object LowRam {
    @Volatile private var cached: Boolean? = null
    fun isLow(context: Context): Boolean {
        cached?.let { return it }
        val v = runCatching {
            val am = context.applicationContext.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            am.isLowRamDevice || am.memoryClass <= 128
        }.getOrDefault(false)
        cached = v
        return v
    }
}

@Composable
fun washMotionLevel(): WashMotionLevel {
    val reduce = com.example.ui.calm.art.reduceMotion() || !com.example.ui.theme.rememberUiPrefs().transitionMotion
    if (reduce) return WashMotionLevel.OFF
    val width = LocalConfiguration.current.screenWidthDp
    val context = LocalContext.current
    val low = remember { LowRam.isLow(context) }
    val keypad = keypadModeActive()
    return if (width < 360 || low || keypad) WashMotionLevel.SIMPLE else WashMotionLevel.FULL
}

/**
 * آیا چیدمان صفحهٔ کوچک/گوشی دکمه‌ای باید استفاده شود؟ همان «حالت هانوفر» (خودکار: عرض < ۳۶۰dp یا
 * صفحه‌کلید/D-pad سخت‌افزاری؛ یا روشن/خاموش دستی در تنظیمات).
 */
@Composable
fun isSmallScreen(): Boolean = keypadModeActive()
