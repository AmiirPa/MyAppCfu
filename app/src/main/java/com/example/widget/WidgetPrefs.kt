package com.example.widget

import android.content.Context
import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.annotation.FontRes
import com.example.R
import com.example.ui.theme.AppThemeController
import com.example.ui.theme.UiPersonalization

data class ResolvedWidgetTheme(
    val style: WidgetThemeStyle,
    val bgStartColor: Int,
    val bgEndColor: Int,
    val cardBorderColor: Int,
    val innerSurfaceColor: Int,
    val primaryTextColor: Int,
    val secondaryTextColor: Int,
    val accentColor: Int,
    val accentTextColor: Int,
    val secondaryBtnBgColor: Int,
    val secondaryBtnTextColor: Int,
    val progressTrackColor: Int,
    val isLightSurface: Boolean,
    @param:DrawableRes val cardBgRes: Int,
    @param:DrawableRes val innerBgRes: Int,
    @param:DrawableRes val primaryBtnBgRes: Int,
    @param:DrawableRes val secondaryBtnBgRes: Int,
    @param:DrawableRes val refreshIconRes: Int,
    @param:DrawableRes val settingsIconRes: Int
)

enum class WidgetThemeStyle(
    val persianTitle: String,
    val bgStartColor: Int,
    val bgEndColor: Int,
    val cardBorderColor: Int,
    val innerSurfaceColor: Int,
    val primaryTextColor: Int,
    val secondaryTextColor: Int,
    val accentColor: Int,
    val accentTextColor: Int,
    val secondaryBtnBgColor: Int,
    val secondaryBtnTextColor: Int,
    val progressTrackColor: Int
) {
    AUTO_SYSTEM(
        persianTitle = "پیکسل (رنگ گوشی، روز و شب)",
        bgStartColor = 0xFF0E5E50.toInt(),
        bgEndColor = 0xFF083A32.toInt(),
        cardBorderColor = 0xFF2D8C7A.toInt(),
        innerSurfaceColor = 0xFF07312A.toInt(),
        primaryTextColor = 0xFFFFFFFF.toInt(),
        secondaryTextColor = 0xFFD1FAE5.toInt(),
        accentColor = 0xFFF4C44E.toInt(),
        accentTextColor = 0xFF14221D.toInt(),
        secondaryBtnBgColor = 0xFF176658.toInt(),
        secondaryBtnTextColor = 0xFFF8FAFC.toInt(),
        progressTrackColor = 0x40FFFFFF
    ),
    AMOLED_BLACK(
        persianTitle = "مشکی خالص (OLED)",
        bgStartColor = 0xFF0B0D12.toInt(),
        bgEndColor = 0xFF000000.toInt(),
        cardBorderColor = 0xFF3A4150.toInt(),
        innerSurfaceColor = 0xFF151821.toInt(),
        primaryTextColor = 0xFFFFFFFF.toInt(),
        secondaryTextColor = 0xFFD4DCE8.toInt(),
        accentColor = 0xFF2DD4BF.toInt(),
        accentTextColor = 0xFF042F2E.toInt(),
        secondaryBtnBgColor = 0xFF1C202B.toInt(),
        secondaryBtnTextColor = 0xFFF8FAFC.toInt(),
        progressTrackColor = 0xFF2D3342.toInt()
    ),
    MIDNIGHT_SLATE(
        // رنگ‌های تیرهٔ «معلم ۲۸»: سطوح خنثی با ته‌رنگ فیروزه‌ای، رنگ اصلی #6FDCCB
        persianTitle = "شب تیره",
        bgStartColor = 0xFF192422.toInt(),
        bgEndColor = 0xFF121413.toInt(),
        cardBorderColor = 0xFF26403B.toInt(),
        innerSurfaceColor = 0xFF18201E.toInt(),
        primaryTextColor = 0xFFE4E6E4.toInt(),
        secondaryTextColor = 0xFFA4AAA7.toInt(),
        accentColor = 0xFF6FDCCB.toInt(),
        accentTextColor = 0xFF06302A.toInt(),
        secondaryBtnBgColor = 0xFF2A4843.toInt(),
        secondaryBtnTextColor = 0xFFCDEAE5.toInt(),
        progressTrackColor = 0xFF2A4843.toInt()
    ),
    EMERALD_CALM(
        persianTitle = "زمردی آرام",
        bgStartColor = 0xFF0E5E50.toInt(),
        bgEndColor = 0xFF083A32.toInt(),
        cardBorderColor = 0xFF2D8C7A.toInt(),
        innerSurfaceColor = 0xFF07312A.toInt(),
        primaryTextColor = 0xFFFFFFFF.toInt(),
        secondaryTextColor = 0xFFD1FAE5.toInt(),
        accentColor = 0xFFF4C44E.toInt(),
        accentTextColor = 0xFF14221D.toInt(),
        secondaryBtnBgColor = 0xFF176658.toInt(),
        secondaryBtnTextColor = 0xFFF8FAFC.toInt(),
        progressTrackColor = 0x45FFFFFF
    ),
    MINIMAL_LIGHT(
        // رنگ‌های روشن «معلم ۲۸»: سطوح خنثی با ته‌رنگ فیروزه‌ای، رنگ اصلی #00796B
        persianTitle = "مینیمال روشن",
        bgStartColor = 0xFFF6F8F5.toInt(),
        bgEndColor = 0xFFECF3F0.toInt(),
        cardBorderColor = 0xFFC3DED9.toInt(),
        innerSurfaceColor = 0xFFF7F7F5.toInt(),
        primaryTextColor = 0xFF1B1C1B.toInt(),
        secondaryTextColor = 0xFF63676A.toInt(),
        accentColor = 0xFF00796B.toInt(),
        accentTextColor = 0xFFFFFFFF.toInt(),
        secondaryBtnBgColor = 0xFFD2E5E1.toInt(),
        secondaryBtnTextColor = 0xFF0B3A33.toInt(),
        progressTrackColor = 0xFFD2E5E1.toInt()
    ),
    FARHANGIAN_INDIGO(
        persianTitle = "نیلی فرهنگیان",
        bgStartColor = 0xFF312875.toInt(),
        bgEndColor = 0xFF1D174B.toInt(),
        cardBorderColor = 0xFF594EA8.toInt(),
        innerSurfaceColor = 0xFF221C54.toInt(),
        primaryTextColor = 0xFFFFFFFF.toInt(),
        secondaryTextColor = 0xFFE0E7FF.toInt(),
        accentColor = 0xFFFBBF24.toInt(),
        accentTextColor = 0xFF1E1B4B.toInt(),
        secondaryBtnBgColor = 0xFF3B3185.toInt(),
        secondaryBtnTextColor = 0xFFF8FAFC.toInt(),
        progressTrackColor = 0x45FFFFFF
    );

    fun resolve(isDarkMode: Boolean, preferAmoled: Boolean = true): ResolvedWidgetTheme {
        val concrete = when (this) {
            AUTO_SYSTEM -> when {
                isDarkMode && preferAmoled -> AMOLED_BLACK
                isDarkMode -> MIDNIGHT_SLATE
                else -> MINIMAL_LIGHT
            }
            else -> this
        }
        return when (concrete) {
            AMOLED_BLACK, AUTO_SYSTEM -> ResolvedWidgetTheme(
                style = concrete,
                bgStartColor = AMOLED_BLACK.bgStartColor,
                bgEndColor = AMOLED_BLACK.bgEndColor,
                cardBorderColor = AMOLED_BLACK.cardBorderColor,
                innerSurfaceColor = AMOLED_BLACK.innerSurfaceColor,
                primaryTextColor = AMOLED_BLACK.primaryTextColor,
                secondaryTextColor = AMOLED_BLACK.secondaryTextColor,
                accentColor = AMOLED_BLACK.accentColor,
                accentTextColor = AMOLED_BLACK.accentTextColor,
                secondaryBtnBgColor = AMOLED_BLACK.secondaryBtnBgColor,
                secondaryBtnTextColor = AMOLED_BLACK.secondaryBtnTextColor,
                progressTrackColor = AMOLED_BLACK.progressTrackColor,
                isLightSurface = false,
                cardBgRes = R.drawable.widget_card_amoled,
                innerBgRes = R.drawable.widget_inner_amoled,
                primaryBtnBgRes = R.drawable.widget_btn_pri_amoled,
                secondaryBtnBgRes = R.drawable.widget_btn_sec_amoled,
                refreshIconRes = R.drawable.ic_widget_refresh,
                settingsIconRes = R.drawable.ic_widget_settings
            )
            MIDNIGHT_SLATE -> ResolvedWidgetTheme(
                style = concrete,
                bgStartColor = MIDNIGHT_SLATE.bgStartColor,
                bgEndColor = MIDNIGHT_SLATE.bgEndColor,
                cardBorderColor = MIDNIGHT_SLATE.cardBorderColor,
                innerSurfaceColor = MIDNIGHT_SLATE.innerSurfaceColor,
                primaryTextColor = MIDNIGHT_SLATE.primaryTextColor,
                secondaryTextColor = MIDNIGHT_SLATE.secondaryTextColor,
                accentColor = MIDNIGHT_SLATE.accentColor,
                accentTextColor = MIDNIGHT_SLATE.accentTextColor,
                secondaryBtnBgColor = MIDNIGHT_SLATE.secondaryBtnBgColor,
                secondaryBtnTextColor = MIDNIGHT_SLATE.secondaryBtnTextColor,
                progressTrackColor = MIDNIGHT_SLATE.progressTrackColor,
                isLightSurface = false,
                cardBgRes = R.drawable.widget_card_midnight,
                innerBgRes = R.drawable.widget_inner_midnight,
                primaryBtnBgRes = R.drawable.widget_btn_pri_midnight,
                secondaryBtnBgRes = R.drawable.widget_btn_sec_midnight,
                refreshIconRes = R.drawable.ic_widget_refresh,
                settingsIconRes = R.drawable.ic_widget_settings
            )
            EMERALD_CALM -> ResolvedWidgetTheme(
                style = concrete,
                bgStartColor = EMERALD_CALM.bgStartColor,
                bgEndColor = EMERALD_CALM.bgEndColor,
                cardBorderColor = EMERALD_CALM.cardBorderColor,
                innerSurfaceColor = EMERALD_CALM.innerSurfaceColor,
                primaryTextColor = EMERALD_CALM.primaryTextColor,
                secondaryTextColor = EMERALD_CALM.secondaryTextColor,
                accentColor = EMERALD_CALM.accentColor,
                accentTextColor = EMERALD_CALM.accentTextColor,
                secondaryBtnBgColor = EMERALD_CALM.secondaryBtnBgColor,
                secondaryBtnTextColor = EMERALD_CALM.secondaryBtnTextColor,
                progressTrackColor = EMERALD_CALM.progressTrackColor,
                isLightSurface = false,
                cardBgRes = R.drawable.widget_card_emerald,
                innerBgRes = R.drawable.widget_inner_emerald,
                primaryBtnBgRes = R.drawable.widget_btn_pri_emerald,
                secondaryBtnBgRes = R.drawable.widget_btn_sec_emerald,
                refreshIconRes = R.drawable.ic_widget_refresh,
                settingsIconRes = R.drawable.ic_widget_settings
            )
            MINIMAL_LIGHT -> ResolvedWidgetTheme(
                style = concrete,
                bgStartColor = MINIMAL_LIGHT.bgStartColor,
                bgEndColor = MINIMAL_LIGHT.bgEndColor,
                cardBorderColor = MINIMAL_LIGHT.cardBorderColor,
                innerSurfaceColor = MINIMAL_LIGHT.innerSurfaceColor,
                primaryTextColor = MINIMAL_LIGHT.primaryTextColor,
                secondaryTextColor = MINIMAL_LIGHT.secondaryTextColor,
                accentColor = MINIMAL_LIGHT.accentColor,
                accentTextColor = MINIMAL_LIGHT.accentTextColor,
                secondaryBtnBgColor = MINIMAL_LIGHT.secondaryBtnBgColor,
                secondaryBtnTextColor = MINIMAL_LIGHT.secondaryBtnTextColor,
                progressTrackColor = MINIMAL_LIGHT.progressTrackColor,
                isLightSurface = true,
                cardBgRes = R.drawable.widget_card_light,
                innerBgRes = R.drawable.widget_inner_light,
                primaryBtnBgRes = R.drawable.widget_btn_pri_light,
                secondaryBtnBgRes = R.drawable.widget_btn_sec_light,
                refreshIconRes = R.drawable.ic_widget_refresh_dark,
                settingsIconRes = R.drawable.ic_widget_settings_dark
            )
            FARHANGIAN_INDIGO -> ResolvedWidgetTheme(
                style = concrete,
                bgStartColor = FARHANGIAN_INDIGO.bgStartColor,
                bgEndColor = FARHANGIAN_INDIGO.bgEndColor,
                cardBorderColor = FARHANGIAN_INDIGO.cardBorderColor,
                innerSurfaceColor = FARHANGIAN_INDIGO.innerSurfaceColor,
                primaryTextColor = FARHANGIAN_INDIGO.primaryTextColor,
                secondaryTextColor = FARHANGIAN_INDIGO.secondaryTextColor,
                accentColor = FARHANGIAN_INDIGO.accentColor,
                accentTextColor = FARHANGIAN_INDIGO.accentTextColor,
                secondaryBtnBgColor = FARHANGIAN_INDIGO.secondaryBtnBgColor,
                secondaryBtnTextColor = FARHANGIAN_INDIGO.secondaryBtnTextColor,
                progressTrackColor = FARHANGIAN_INDIGO.progressTrackColor,
                isLightSurface = false,
                cardBgRes = R.drawable.widget_card_indigo,
                innerBgRes = R.drawable.widget_inner_indigo,
                primaryBtnBgRes = R.drawable.widget_btn_pri_indigo,
                secondaryBtnBgRes = R.drawable.widget_btn_sec_indigo,
                refreshIconRes = R.drawable.ic_widget_refresh,
                settingsIconRes = R.drawable.ic_widget_settings
            )
        }
    }

    fun resolve(context: Context): ResolvedWidgetTheme {
        val systemDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        // «هوشمند» = ظاهر پیکسل: سطح تُنال تخت با گوشهٔ ۲۴ و رنگ پویای سیستم (اندروید ۱۲+)،
        // روز/شب همراه سیستم (منابع values-night/values-v31). پوسته‌های دیگر دست‌نخورده‌اند.
        if (this == AUTO_SYSTEM) return pixelTheme(context, systemDark)
        val appDark = runCatching {
            AppThemeController(context).resolveIsDarkTheme(systemDark)
        }.getOrDefault(systemDark)
        val preferAmoled = runCatching {
            UiPersonalization.get(context).amoledBlack
        }.getOrDefault(false)
        return resolve(isDarkMode = systemDark || appDark, preferAmoled = preferAmoled || systemDark)
    }
}

/**
 * پوستهٔ ابزارک به سبک پیکسل؛ رنگ‌ها از منابع widget_pixel_* (رنگ پویا در اندروید ۱۲+،
 * رنگ‌های آرام جایگزین در نسخه‌های قدیمی‌تر). بدون گرادیان، کادر و تصویر.
 */
fun pixelTheme(context: Context, dark: Boolean): ResolvedWidgetTheme {
    fun col(id: Int) = androidx.core.content.ContextCompat.getColor(context, id)
    val bg = col(R.color.widget_pixel_bg)
    val inner = col(R.color.widget_pixel_inner)
    val primary = col(R.color.widget_pixel_primary)
    val secBtn = col(R.color.widget_pixel_secondary_btn)
    return ResolvedWidgetTheme(
        style = WidgetThemeStyle.AUTO_SYSTEM,
        bgStartColor = bg,
        bgEndColor = bg,
        cardBorderColor = bg,
        innerSurfaceColor = inner,
        primaryTextColor = col(R.color.widget_pixel_text),
        secondaryTextColor = col(R.color.widget_pixel_text_2),
        accentColor = primary,
        accentTextColor = col(R.color.widget_pixel_on_primary),
        secondaryBtnBgColor = secBtn,
        secondaryBtnTextColor = col(R.color.widget_pixel_on_secondary_btn),
        progressTrackColor = col(R.color.widget_pixel_track),
        isLightSurface = !dark,
        cardBgRes = R.drawable.widget_card_pixel,
        innerBgRes = R.drawable.widget_inner_pixel,
        primaryBtnBgRes = R.drawable.widget_btn_pri_pixel,
        secondaryBtnBgRes = R.drawable.widget_btn_sec_pixel,
        refreshIconRes = if (dark) R.drawable.ic_widget_refresh else R.drawable.ic_widget_refresh_dark,
        settingsIconRes = if (dark) R.drawable.ic_widget_settings else R.drawable.ic_widget_settings_dark
    )
}

/**
 * قلم ویجت. «همان فونت برنامه» (پیش‌فرض) قلم انتخابی برنامه را دنبال می‌کند (پیش‌فرض آن «فونت گوشی»)؛
 * «فونت گوشی» قلم خود اندروید است. برای این دو، شناسهٔ منابع ۰ است (قلم داخلی ندارند).
 */
enum class WidgetFontChoice(
    val persianTitle: String,
    @param:FontRes val regularRes: Int,
    @param:FontRes val mediumRes: Int,
    @param:FontRes val boldRes: Int
) {
    FOLLOW_APP(
        persianTitle = "همان فونت برنامه",
        regularRes = 0,
        mediumRes = 0,
        boldRes = 0
    ),
    SYSTEM(
        persianTitle = "فونت گوشی",
        regularRes = 0,
        mediumRes = 0,
        boldRes = 0
    ),
    IRANSANSX(
        persianTitle = "ایران‌سنس ایکس",
        regularRes = R.font.iransansx,
        mediumRes = R.font.iransansx_medium,
        boldRes = R.font.iransansx_bold
    ),
    VAZIRMATN(
        persianTitle = "وزیرمتن استاندارد",
        regularRes = R.font.vazirmatn,
        mediumRes = R.font.vazirmatn_medium,
        boldRes = R.font.vazirmatn_bold
    ),
    IRANYEKANX(
        persianTitle = "ایران‌یکان ایکس",
        regularRes = R.font.iranyekanx,
        mediumRes = R.font.iranyekanx_medium,
        boldRes = R.font.iranyekanx_bold
    ),
    ESTEDAD(
        persianTitle = "استعداد مدرن",
        regularRes = R.font.estedad,
        mediumRes = R.font.estedad,
        boldRes = R.font.estedad_bold
    ),
    SHABNAM(
        persianTitle = "شبنم نرم",
        regularRes = R.font.shabnam,
        mediumRes = R.font.shabnam,
        boldRes = R.font.shabnam_bold
    );

    /** true = قلم داخلی برنامه (فایل فونت در res/font). */
    val isBundled: Boolean get() = regularRes != 0

    companion object {
        val DEFAULT = FOLLOW_APP
    }
}

enum class WidgetDisplayMode(val persianTitle: String, val subtitle: String) {
    NEXT_TASK_AND_PROGRESS(
        persianTitle = "گام بعدی + پیشرفت امروز",
        subtitle = "نمایش برنامهٔ فعال، زمان تمرکز و وضعیت روزانه"
    ),
    FOCUS_ONLY(
        persianTitle = "تمرکز و هدف روزانه",
        subtitle = "نمای خلاصه و آرام فقط با هدف و دقایق امروز"
    ),
    CUSTOM_MOTIVATION(
        persianTitle = "یادداشت دلخواه + پیشرفت",
        subtitle = "نمایش متن دلخواه شما همراه با نوار پیشرفت"
    )
}

enum class WidgetTextScale(val persianTitle: String, val multiplier: Float) {
    COMPACT("جمع‌وجور", 0.90f),
    STANDARD("استاندارد", 1.0f),
    LARGE("خوانا و درشت", 1.12f)
}

data class StudyWidgetConfig(
    val theme: WidgetThemeStyle = WidgetThemeStyle.AUTO_SYSTEM,
    val font: WidgetFontChoice = WidgetFontChoice.DEFAULT,
    val textScale: WidgetTextScale = WidgetTextScale.STANDARD,
    val displayMode: WidgetDisplayMode = WidgetDisplayMode.NEXT_TASK_AND_PROGRESS,
    val dailyGoalMinutes: Int = 120,
    val syncGoalFromPlanner: Boolean = true,
    val showActionButtons: Boolean = true,
    val backgroundOpacityPercent: Int = 98,
    val customNote: String = ""
)

object WidgetPrefs {
    private const val PREFS_NAME = "study_widget_prefs"
    private const val KEY_THEME = "theme_"
    private const val KEY_FONT = "font_"
    private const val KEY_SCALE = "scale_"
    private const val KEY_MODE = "mode_"
    private const val KEY_GOAL = "goal_"
    private const val KEY_SYNC_GOAL = "sync_goal_"
    private const val KEY_ACTIONS = "actions_"
    private const val KEY_OPACITY = "opacity_"
    private const val KEY_CUSTOM_NOTE = "note_"

    fun load(context: Context, appWidgetId: Int): StudyWidgetConfig {
        // نسخهٔ ۵۸٫۳: ویجت ممکن است پیش از باز شدن برنامه به‌روز شود؛ تغییر یک‌بارهٔ قلم پیش‌فرض همین‌جا هم اجرا می‌شود
        runCatching { com.example.ui.theme.SystemFontMigration.runOnce(context) }
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val suffix = appWidgetId.toString()
        val theme = runCatching {
            WidgetThemeStyle.valueOf(
                prefs.getString("$KEY_THEME$suffix", WidgetThemeStyle.AUTO_SYSTEM.name)!!
            )
        }.getOrDefault(WidgetThemeStyle.AUTO_SYSTEM)
        val font = runCatching {
            WidgetFontChoice.valueOf(
                prefs.getString("$KEY_FONT$suffix", WidgetFontChoice.DEFAULT.name)!!
            )
        }.getOrDefault(WidgetFontChoice.DEFAULT)
        val scale = runCatching {
            WidgetTextScale.valueOf(
                prefs.getString("$KEY_SCALE$suffix", WidgetTextScale.STANDARD.name)!!
            )
        }.getOrDefault(WidgetTextScale.STANDARD)
        val mode = runCatching {
            WidgetDisplayMode.valueOf(
                prefs.getString("$KEY_MODE$suffix", WidgetDisplayMode.NEXT_TASK_AND_PROGRESS.name)!!
            )
        }.getOrDefault(WidgetDisplayMode.NEXT_TASK_AND_PROGRESS)

        return StudyWidgetConfig(
            theme = theme,
            font = font,
            textScale = scale,
            displayMode = mode,
            dailyGoalMinutes = prefs.getInt("$KEY_GOAL$suffix", 120).coerceIn(30, 600),
            syncGoalFromPlanner = prefs.getBoolean("$KEY_SYNC_GOAL$suffix", true),
            showActionButtons = prefs.getBoolean("$KEY_ACTIONS$suffix", true),
            backgroundOpacityPercent = prefs.getInt("$KEY_OPACITY$suffix", 98).coerceIn(60, 100),
            customNote = prefs.getString("$KEY_CUSTOM_NOTE$suffix", "").orEmpty()
        )
    }

    fun save(context: Context, appWidgetId: Int, config: StudyWidgetConfig) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val suffix = appWidgetId.toString()
        prefs.edit()
            .putString("$KEY_THEME$suffix", config.theme.name)
            .putString("$KEY_FONT$suffix", config.font.name)
            .putString("$KEY_SCALE$suffix", config.textScale.name)
            .putString("$KEY_MODE$suffix", config.displayMode.name)
            .putInt("$KEY_GOAL$suffix", config.dailyGoalMinutes.coerceIn(30, 600))
            .putBoolean("$KEY_SYNC_GOAL$suffix", config.syncGoalFromPlanner)
            .putBoolean("$KEY_ACTIONS$suffix", config.showActionButtons)
            .putInt("$KEY_OPACITY$suffix", config.backgroundOpacityPercent.coerceIn(60, 100))
            .putString("$KEY_CUSTOM_NOTE$suffix", config.customNote.trim())
            .apply()
    }

    fun delete(context: Context, appWidgetId: Int) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val suffix = appWidgetId.toString()
        prefs.edit()
            .remove("$KEY_THEME$suffix")
            .remove("$KEY_FONT$suffix")
            .remove("$KEY_SCALE$suffix")
            .remove("$KEY_MODE$suffix")
            .remove("$KEY_GOAL$suffix")
            .remove("$KEY_SYNC_GOAL$suffix")
            .remove("$KEY_ACTIONS$suffix")
            .remove("$KEY_OPACITY$suffix")
            .remove("$KEY_CUSTOM_NOTE$suffix")
            .apply()
    }
}
