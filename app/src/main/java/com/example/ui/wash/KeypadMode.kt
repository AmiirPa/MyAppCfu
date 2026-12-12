package com.example.ui.wash

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext

/*
 * «حالت هانوفر / گوشی دکمه‌ای» (redesign-wash)
 * ------------------------------------------
 * خودکار: روشن وقتی عرض صفحه < ۳۶۰dp است یا گوشی صفحه‌کلید سخت‌افزاری ۱۲ کلیدی / D-pad دارد
 * (Configuration.keyboard == KEYBOARD_12KEY یا navigation == NAVIGATION_DPAD/TRACKBALL و پنهان نیست).
 * وقتی روشن است: چیدمان‌های صفحهٔ کوچک (منوی فهرستی، برنامه‌ریز فشرده، کارت گام‌به‌گام)، تایپ درشت‌تر،
 * پالت پرکنتراست (بدون جوهر کم‌رنگ)، حلقهٔ فوکوس روی همه‌چیز، حرکت ساده و میان‌برهای کلیدهای عددی.
 */
enum class KeypadMode(val label: String) { AUTO("خودکار"), ON("روشن"), OFF("خاموش") }

object KeypadModeState {
    private const val PREFS = "wash_keypad_prefs"
    private const val KEY = "keypad_mode"
    private const val KEY_OFFERED = "keypad_offered"
    @Volatile private var loaded = false

    var mode by mutableStateOf(KeypadMode.AUTO)
        private set
    /** آیا پیشنهاد اولین اجرا («گوشی دکمه‌ای شناسایی شد») قبلاً نشان داده شده است؟ */
    var offered by mutableStateOf(false)
        private set

    fun init(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            runCatching {
                val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                mode = KeypadMode.entries.firstOrNull { it.name == p.getString(KEY, null) } ?: KeypadMode.AUTO
                offered = p.getBoolean(KEY_OFFERED, false)
            }
            loaded = true
        }
    }

    fun update(context: Context, value: KeypadMode) {
        mode = value
        loaded = true
        runCatching {
            context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, value.name).putBoolean(KEY_OFFERED, true).apply()
        }
        offered = true
    }

    fun markOffered(context: Context) {
        offered = true
        runCatching {
            context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_OFFERED, true).apply()
        }
    }
}

/** آیا سخت‌افزار گوشی دکمه‌ای/D-pad دارد؟ */
fun hasHardwareKeypad(config: Configuration): Boolean {
    val keypad = config.keyboard == Configuration.KEYBOARD_12KEY
    val dpad = (config.navigation == Configuration.NAVIGATION_DPAD || config.navigation == Configuration.NAVIGATION_TRACKBALL) &&
        config.navigationHidden != Configuration.NAVIGATIONHIDDEN_YES
    return keypad || dpad
}

@Composable
fun rememberKeypadMode(): KeypadMode {
    KeypadModeState.init(LocalContext.current)
    return KeypadModeState.mode
}

/** آیا «حالت هانوفر» اکنون فعال است؟ */
@Composable
fun keypadModeActive(): Boolean {
    val mode = rememberKeypadMode()
    val config = LocalConfiguration.current
    return when (mode) {
        KeypadMode.ON -> true
        KeypadMode.OFF -> false
        KeypadMode.AUTO -> config.screenWidthDp < 360 || hasHardwareKeypad(config)
    }
}

/** فهرست میان‌برهای کلیدی (برای تنظیمات و گزارش). */
val keypadShortcutHelp: List<Pair<String, String>> = listOf(
    "۱" to "امروز",
    "۲" to "درس‌ها",
    "۳" to "برنامه‌ریز",
    "۴" to "فلش‌کارت",
    "۵" to "آزمون‌ها",
    "۰" to "منو (همه‌چیز اینجاست)",
    "*" to "صفحه/بخش قبلی",
    "#" to "صفحه/بخش بعدی",
    "بازگشت" to "بازگشت",
    "داخل درس: ۴ / ۶" to "بخش قبلی / بعدی",
    "داخل درس: ۲ / ۸" to "پیمایش بالا / پایین",
    "داخل درس: ۵" to "متوجه شدم (بعدی/تمام)"
)
