package com.example.ui.theme

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
    MINIMAL("مینیمال", "ساده، گرم و آرام"),
    CLASSIC("کلاسیک", "گرافیک‌های کامل، رنگ‌ها و انیمیشن‌ها"),
    /**
     * «موج رنگ» (پیش‌فرض تازه، redesign-wash): هر درس رنگ پررنگ خودش را دارد که کل صفحه را پر می‌کند،
     * برنامه مستقیم با «درس بعدی» باز می‌شود و فقط دو جای اصلی دارد (امروز / درس‌ها)؛ بقیه در منوی کوچک.
     * روی همان مسیرهای ساده‌شدهٔ مینیمال ساخته شده (isMinimalUi() برایش true است) و هر جا لازم بود
     * شاخهٔ isWashUi() جدا دارد. ترتیب ورودی‌ها عمداً عوض نشده تا انتخابگر دوگزینه‌ای کلاسیک دست‌نخورده بماند.
     */
    WASH("موج رنگ", "هر درس رنگ و تصویر خودش؛ کارت‌ها و حالت‌های خواندن")
}

object UiStyleState {
    private const val PREFS = "ui_style_prefs"
    private const val KEY = "ui_style"

    @Volatile private var loaded = false

    /** آیا مقدار از تنظیمات خوانده شده است؟ (MainActivity.onCreate پیش از اولین قاب init را صدا می‌زند.) */
    val isLoaded: Boolean get() = loaded

    var style by mutableStateOf(UiStyle.WASH)
        private set

    /** برای کدهای غیرکامپوزبل (Modifierها، رنگ‌های کمکی). «موج رنگ» هم خانوادهٔ مسیرهای ساده (غیرکلاسیک) است. */
    val minimal: Boolean get() = style != UiStyle.CLASSIC

    /** آیا سبک «موج رنگ» فعال است؟ (برای کدهای غیرکامپوزبل) */
    val wash: Boolean get() = style == UiStyle.WASH

    fun init(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            val raw = runCatching {
                context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
            }.getOrNull()
            style = UiStyle.entries.firstOrNull { it.name == raw } ?: UiStyle.WASH
            loaded = true
        }
    }

    fun update(context: Context, value: UiStyle) {
        style = value
        loaded = true
        runCatching {
            context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, value.name).apply()
        }
        // classic-perf: به‌روزرسانی ابزارک (Binder + رسم متن روی بیت‌مپ) پیش‌تر روی ترد UI و دقیقاً در همان
        // لحظه‌ای اجرا می‌شد که کل درخت برای سبک تازه بازترکیب می‌شد ← مکث محسوس هنگام رفتن به کلاسیک.
        val app = context.applicationContext
        runCatching {
            Thread({ runCatching { com.example.widget.StudyWidgetProvider.updateAllWidgets(app) } }, "ui-style-widgets")
                .apply { isDaemon = true; priority = Thread.MIN_PRIORITY }
                .start()
        }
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
    // classic-perf: این تابع در هر جزء دوشاخه (هزاران بار در یک صفحه) صدا زده می‌شود؛ دیگر هر فراخوانی
    // یک خانهٔ remember و خواندن LocalContext نمی‌سازد — فقط یک خواندن State پایدار (پس از اولین مقداردهی).
    if (!UiStyleState.isLoaded) UiStyleState.init(LocalContext.current)
    return UiStyleState.style
}

/** آیا یکی از سبک‌های ساده (مینیمال یا «موج رنگ») فعال است؟ کلاسیک همیشه false می‌گیرد. */
@Composable
fun isMinimalUi(): Boolean = rememberUiStyle() != UiStyle.CLASSIC

/** آیا سبک «موج رنگ» (redesign-wash) فعال است؟ */
@Composable
fun isWashUi(): Boolean = rememberUiStyle() == UiStyle.WASH
