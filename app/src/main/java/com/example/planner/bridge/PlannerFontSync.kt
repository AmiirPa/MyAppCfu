package com.example.planner.bridge

import android.content.Context
import com.example.ui.theme.AppThemeController
import com.example.ui.theme.BuiltInFontPreset

/**
 * v58.3 «یک قلم برای همه‌جا»: قلم برنامه (تنظیمات › قلم فارسی برنامه) به ویجت‌ها و اعلان‌های برنامه‌ریز هم می‌رسد.
 * صفحه‌های برنامه‌ریز داخل برنامه از قبل با تم میزبان (همان قلم) کشیده می‌شوند؛ ویجت‌ها و اعلان‌هایش اما از
 * «appFont» خود برنامه‌ریز می‌خوانند — این‌جا همان را با انتخاب میزبان یکی می‌کنیم.
 * فقط وقتی برنامه‌ریز فعال شده باشد (وگرنه پیش‌فرض خودش «فونت گوشی» است و چیزی ذخیره نمی‌شود).
 */
object PlannerFontSync {

    /** شناسهٔ قلم برنامه‌ریز برای انتخاب میزبان؛ null = برنامه‌ریز این قلم را ندارد (دست نمی‌خورد). */
    fun plannerFontId(preset: BuiltInFontPreset, customPath: String?): String? = when {
        customPath != null -> ir.konkur.planner.art.FontIds.ofPath(customPath)
        else -> when (preset) {
            BuiltInFontPreset.SYSTEM -> "system"
            BuiltInFontPreset.VAZIRMATN -> "vazirmatn"
            BuiltInFontPreset.ESTEDAD -> "estedad"
            BuiltInFontPreset.SHABNAM -> "shabnam"
            BuiltInFontPreset.NOON -> null
        }
    }

    /**
     * @param userChange true = کاربر همین حالا قلم برنامه را عوض کرد: فونت واردشدهٔ خود برنامه‌ریز (اگر بود) دیگر جلوی
     *   انتخاب تازه را نمی‌گیرد (فایلش پاک نمی‌شود و در فهرستش می‌ماند). false (تغییر یک‌باره) = فونت واردشده می‌ماند.
     * @param resetVerse فقط در تغییر یک‌بارهٔ ۵۸٫۳: قلم آیه‌های برنامه‌ریز ← فونت گوشی.
     */
    fun sync(context: Context, userChange: Boolean, resetVerse: Boolean = false) {
        val app = context.applicationContext
        // M3: the activation flag and the font selection (SharedPreferences reads) are read on the worker thread too
        Thread {
            runCatching {
                if (!ir.konkur.planner.PlannerNs.isActivated(app)) return@runCatching
                val (preset, customPath) = AppThemeController.readFontSelection(app)
                val id = plannerFontId(preset, customPath)
                kotlinx.coroutines.runBlocking {
                    ir.konkur.planner.data.Prefs(app).updateApp { a ->
                        var n = a
                        if (id != null) n = n.copy(appFont = id)
                        if (id != null && userChange) n = n.copy(customFontPath = null, customFontName = null)
                        if (resetVerse) n = n.copy(v7 = n.v7.copy(verseArabicFont = "system"))
                        n
                    }
                }
                ir.konkur.planner.art.Fonts.clear()
                ir.konkur.planner.widget.W4.updateAll(app)
            }
        }.apply { name = "kp-font-sync"; isDaemon = true }.start()
    }
}
