package com.example.ui.theme

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/*
 * دو سبک کامل رابط کاربری (docs/ui-dual-style-plan.md):
 *  • MINIMAL (پیش‌فرض): پالت خنثی + یک رنگ تأکیدی، سطح‌های تخت، بدون تزئین.
 *  • CLASSIC: رابط کاربری اصلی دقیقاً مثل main با همهٔ گرافیک‌ها، رنگ‌ها، کارت‌ها، انیمیشن‌ها و پس‌زمینه‌ها.
 * هیچ گرافیکی حذف نشده است؛ هر صفحه در CLASSIC همان مسیر کد main را اجرا می‌کند.
 * مقدار در SharedPreferences جدا ذخیره می‌شود و چون State است، تغییرش بی‌درنگ کل درخت را بازترکیب می‌کند.
 */
enum class UiStyle(val label: String, val subtitle: String) {
    MINIMAL("مینیمال", "ساده، تخت و بی‌تزئین"),
    CLASSIC("کلاسیک", "گرافیک‌های کامل، رنگ‌ها و انیمیشن‌ها")
}

object UiStyleState {
    private const val PREFS = "ui_style_prefs"
    private const val KEY = "ui_style"

    @Volatile private var loaded = false

    var style by mutableStateOf(UiStyle.MINIMAL)
        private set

    /** برای کدهای غیرکامپوزبل (Modifierها، رنگ‌های کمکی). */
    val minimal: Boolean get() = style == UiStyle.MINIMAL

    fun init(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            val raw = runCatching {
                context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
            }.getOrNull()
            style = UiStyle.entries.firstOrNull { it.name == raw } ?: UiStyle.MINIMAL
            loaded = true
        }
    }

    fun update(context: Context, value: UiStyle) {
        style = value
        loaded = true
        runCatching {
            context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, value.name).apply()
        }
        runCatching { com.example.widget.StudyWidgetProvider.updateAllWidgets(context.applicationContext) }
    }

    /** فقط برای تست‌ها (تصاویر هر دو سبک). */
    fun overrideForTest(value: UiStyle) {
        style = value
        loaded = true
    }
}

/** سبک فعلی رابط کاربری (در اولین فراخوانی از تنظیمات خوانده می‌شود). */
@Composable
fun rememberUiStyle(): UiStyle {
    val context = LocalContext.current
    remember(context) { UiStyleState.init(context); true }
    return UiStyleState.style
}

/** آیا سبک مینیمال فعال است؟ */
@Composable
fun isMinimalUi(): Boolean = rememberUiStyle() == UiStyle.MINIMAL
