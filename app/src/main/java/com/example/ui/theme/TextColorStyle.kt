package com.example.ui.theme

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/*
 * «رنگ‌بندی متن‌ها» (تنظیمات › ظاهر): رنگ‌های معنایی متن درس (قاعده/فرمول، حفظی، دام، مثال، هایلایت‌ها،
 * سرتیترها و پیوندها) یا «هماهنگ با مینیمال» (پالت نرم برگرفته از توکن‌های مینیمال گرم) یا «کلاسیک»
 * (دقیقاً رنگ‌های main). محتوا هرگز ویرایش نمی‌شود؛ فقط رنگ نمایش.
 * انتخاب برای هر سبک رابط کاربری جدا ذخیره می‌شود: پیش‌فرض مینیمال = هماهنگ، پیش‌فرض کلاسیک = کلاسیک،
 * پس سبک کلاسیک تا کاربر خودش عوض نکند دقیقاً مثل main است.
 */
enum class TextColorStyle(val label: String) {
    WARM("هماهنگ با مینیمال"),
    CLASSIC("کلاسیک")
}

object TextColorState {
    private const val PREFS = "ui_style_prefs"
    private fun key(style: UiStyle) = "text_colors_${(if (style == UiStyle.WASH) UiStyle.MINIMAL else style).name}"

    @Volatile private var loaded = false

    private var forMinimal by mutableStateOf(TextColorStyle.WARM)
    private var forClassic by mutableStateOf(TextColorStyle.CLASSIC)

    /** مقدار مؤثر برای سبک فعلی (خواندنی در کدهای غیرکامپوزبل؛ State است و بازترکیب می‌کند). */
    val current: TextColorStyle get() = if (UiStyleState.minimal) forMinimal else forClassic

    /** آیا رنگ‌بندی «هماهنگ با مینیمال» فعال است؟ */
    val warm: Boolean get() = current == TextColorStyle.WARM

    fun init(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            runCatching {
                val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                forMinimal = TextColorStyle.entries.firstOrNull { it.name == p.getString(key(UiStyle.MINIMAL), null) } ?: TextColorStyle.WARM
                forClassic = TextColorStyle.entries.firstOrNull { it.name == p.getString(key(UiStyle.CLASSIC), null) } ?: TextColorStyle.CLASSIC
            }
            loaded = true
        }
    }

    /** انتخاب کاربر برای سبک فعلی رابط کاربری (بی‌درنگ اعمال می‌شود). */
    fun update(context: Context, value: TextColorStyle) {
        val style = UiStyleState.style
        if (style != UiStyle.CLASSIC) forMinimal = value else forClassic = value
        loaded = true
        runCatching {
            context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(key(style), value.name).apply()
        }
    }

    /** فقط برای تست‌ها. */
    fun overrideForTest(minimal: TextColorStyle = TextColorStyle.WARM, classic: TextColorStyle = TextColorStyle.CLASSIC) {
        forMinimal = minimal
        forClassic = classic
        loaded = true
    }
}

/** رنگ‌بندی متن فعلی (در اولین فراخوانی از تنظیمات خوانده می‌شود). */
@Composable
fun rememberTextColorStyle(): TextColorStyle {
    val context = LocalContext.current
    remember(context) { UiStyleState.init(context); TextColorState.init(context); true }
    return TextColorState.current
}

/** آیا رنگ‌بندی «هماهنگ با مینیمال» برای متن‌ها فعال است؟ */
@Composable
fun isWarmTextColors(): Boolean = rememberTextColorStyle() == TextColorStyle.WARM
