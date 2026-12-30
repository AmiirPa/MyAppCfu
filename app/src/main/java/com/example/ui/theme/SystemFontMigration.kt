package com.example.ui.theme

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.example.ui.calm.reading.ArabicFontChoice
import com.example.ui.calm.reading.ArabicFontConfig
import com.example.ui.calm.reading.ArabicFontStore
import com.example.ui.calm.reading.SharedPrefsKeyValueStore
import com.example.widget.WidgetFontChoice
import java.io.File

/**
 * نسخهٔ ۵۸٫۳ (درخواست کاربر): قلم پیش‌فرض کل برنامه «فونت گوشی» است.
 * یک بار برای برنامهٔ نصب‌شده (پرچم در تنظیمات جدا):
 *  - قلم فارسی برنامه ← فونت گوشی (فونت واردشدهٔ کاربر، اگر انتخاب شده، می‌ماند و برنده است)؛
 *  - قلم عربی قدیمی تنظیمات ظاهر ← فونت گوشی؛
 *  - «فونت عبارات عربی» ← همان فونت برنامه (فونت دلخواه انتخاب‌شده می‌ماند)؛ «قلم قرآنی برای آیه‌ها» ← خاموش؛
 *  - قلم ویجت‌ها ← همان فونت برنامه؛
 *  - ویجت‌ها/اعلان‌های برنامه‌ریز ← همان قلم برنامه.
 * هیچ فایل فونتی پاک نمی‌شود و به هیچ تنظیم دیگری دست نمی‌خورد.
 *
 * بازطراحی «معلم ۲۸» (تصمیم کاربر، ۱۴۰۵/۱۰/۰۹): قلم پیش‌فرض وزیرمتن است ([BuiltInFontPreset.DEFAULT]).
 * گام دوم، یک بار (پرچم [KEY_VAZIR_DONE]): قلم فارسی ذخیره‌شدهٔ «فونت گوشی» (یا خالی/ناشناخته) ← وزیرمتن.
 * قلم دیگری که کاربر انتخاب کرده (استعداد، شبنم، نون) و فونت واردشده دست نمی‌خورند؛ «فونت گوشی» همچنان قابل انتخاب است.
 * قلم عربی، ویجت‌ها و برنامه‌ریز «همان قلم برنامه» را دنبال می‌کنند، پس با همین گام وزیرمتن می‌گیرند.
 */
object SystemFontMigration {
    const val PREFS = "font_defaults_migration"
    const val KEY_DONE = "system_font_default_v583"
    const val KEY_VAZIR_DONE = "vazirmatn_default_m28"
    private const val WIDGET_PREFS = "study_widget_prefs"
    private const val WIDGET_KEY_FONT = "font_"

    @Volatile private var checked = false

    /** @return true اگر همین حالا انجام شد. */
    fun runOnce(context: Context): Boolean {
        if (checked) return false
        val app = context.applicationContext
        synchronized(this) {
            if (checked) return false
            val flag = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val legacyDone = flag.getBoolean(KEY_DONE, false)
            val vazirDone = flag.getBoolean(KEY_VAZIR_DONE, false)
            if (legacyDone && vazirDone) { checked = true; return false }
            // پرچم‌ها اول: اگر چیزی در میانه دوباره صدا بزند (ساخت کنترلر/ویجت)، تکرار نمی‌شود
            flag.edit().putBoolean(KEY_DONE, true).putBoolean(KEY_VAZIR_DONE, true).apply()
            checked = true
            if (!legacyDone) {
                runCatching { migrateTheme(app) }
                runCatching { migrateArabic(app) }
                runCatching { migrateWidgets(app) }
            }
            if (!vazirDone) runCatching { migrateToVazirmatn(app) }
            runCatching { com.example.planner.bridge.PlannerFontSync.sync(app, userChange = false, resetVerse = !legacyDone) }
            runCatching {
                Handler(Looper.getMainLooper()).post {
                    runCatching { com.example.widget.StudyWidgetProvider.updateAllWidgets(app) }
                }
            }
            return true
        }
    }

    private fun migrateTheme(app: Context) {
        app.getSharedPreferences(AppThemeController.PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(AppThemeController.KEY_FONT_PRESET, BuiltInFontPreset.DEFAULT.name)
            .putString(AppThemeController.KEY_ARABIC_DEDICATED_FONT, ArabicFontPreset.DEFAULT.name)
            .apply()
    }

    private fun migrateToVazirmatn(app: Context) {
        val sp = app.getSharedPreferences(AppThemeController.PREFS_NAME, Context.MODE_PRIVATE)
        val saved = sp.getString(AppThemeController.KEY_FONT_PRESET, null)
        val next = migratedFontPreset(saved)
        if (next.name != saved) sp.edit().putString(AppThemeController.KEY_FONT_PRESET, next.name).apply()
    }

    /** منطق خالص (قابل آزمون): «فونت گوشی»، خالی یا ناشناخته ← وزیرمتن؛ قلم داخلی دیگرِ انتخاب‌شده می‌ماند. */
    fun migratedFontPreset(saved: String?): BuiltInFontPreset {
        val cur = BuiltInFontPreset.entries.firstOrNull { it.name == saved }
        return if (cur == null || cur == BuiltInFontPreset.SYSTEM) BuiltInFontPreset.VAZIRMATN else cur
    }

    private fun migrateArabic(app: Context) {
        val kv = SharedPrefsKeyValueStore(app.getSharedPreferences(ArabicFontStore.PREFS, Context.MODE_PRIVATE))
        val cfg = ArabicFontConfig.load(kv)
        ArabicFontConfig.save(kv, migratedArabic(cfg) { path -> File(path).let { it.isFile && it.length() > 0 } })
    }

    /** منطق خالص (قابل آزمون): فونت دلخواهِ انتخاب‌شده با فایل موجود می‌ماند؛ وگرنه «همان فونت برنامه». آیه‌ها بدون قلم قرآنی. */
    fun migratedArabic(cfg: ArabicFontConfig, fileExists: (String) -> Boolean): ArabicFontConfig {
        val keepCustom = cfg.choice == ArabicFontChoice.CUSTOM && cfg.selectedCustom?.path?.let(fileExists) == true
        val base = if (keepCustom) cfg else cfg.selectBuiltIn(ArabicFontChoice.DEFAULT)
        return base.copy(quranFontForVerses = false)
    }

    private fun migrateWidgets(app: Context) {
        val sp = app.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
        val keys = sp.all.keys.filter { it.startsWith(WIDGET_KEY_FONT) }
        if (keys.isEmpty()) return
        val e = sp.edit()
        keys.forEach { e.putString(it, WidgetFontChoice.DEFAULT.name) }
        e.apply()
    }
}
