package com.example.ui.wash

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/**
 * «حالت خواندن» درس (redesign-wash). در تنظیمات و از داخل خود درس قابل انتخاب است و ذخیره می‌شود.
 * در همهٔ حالت‌ها هیچ بخشی از درس (گام‌ها، مثال‌ها، جمع‌بندی، واژه‌نامه، کادرهای نکته/دام/رمز، سؤال پایانی) حذف نمی‌شود.
 */
enum class ReadingMode(val label: String, val subtitle: String) {
    HORIZONTAL_RTL("افقی راست‌به‌چپ", "ورق زدن کارت‌ها به چپ، مثل کتاب"),
    VERTICAL_SCROLL("عمودی پیوسته", "همهٔ بخش‌ها پشت سر هم، با پیمایش بالا به پایین"),
    VERTICAL_PAGER("عمودی صفحه‌ای", "هر بخش یک صفحه؛ با کشیدن بالا/پایین قفل می‌شود"),
    STEP_CARDS("کارتی گام‌به‌گام", "یک کارت در هر لحظه، با دکمه‌های قبلی/بعدی و کلیدهای گوشی"),
    FOCUS_TEXT("متن کامل / تمرکز", "کل درس به‌صورت متن ساده با حروف درشت"),
    AUTO("خودکار", "گوشی کوچک (زیر ۳۶۰dp): کارتی؛ بقیه: افقی");

    /** حالت مؤثر وقتی «خودکار» انتخاب شده است. */
    fun resolve(smallScreen: Boolean): ReadingMode = if (this != AUTO) this else if (smallScreen) STEP_CARDS else HORIZONTAL_RTL
}

object ReadingModeState {
    private const val PREFS = "wash_reading_prefs"
    private const val KEY = "reading_mode"
    @Volatile private var loaded = false

    var mode by mutableStateOf(ReadingMode.AUTO)
        private set

    fun init(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            val raw = runCatching {
                context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
            }.getOrNull()
            mode = ReadingMode.entries.firstOrNull { it.name == raw } ?: ReadingMode.AUTO
            loaded = true
        }
    }

    fun update(context: Context, value: ReadingMode) {
        mode = value
        loaded = true
        runCatching {
            context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, value.name).apply()
        }
    }
}

@Composable
fun rememberReadingMode(): ReadingMode {
    if (!ReadingModeStateLoaded.value) {
        ReadingModeState.init(LocalContext.current)
        ReadingModeStateLoaded.value = true
    }
    return ReadingModeState.mode
}

private object ReadingModeStateLoaded { @Volatile var value = false }
