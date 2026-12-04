package com.example.widget

import android.content.Context
import androidx.annotation.FontRes
import com.example.R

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
    EMERALD_CALM(
        persianTitle = "زمردی آرام",
        bgStartColor = 0xFF0D5C4E.toInt(),
        bgEndColor = 0xFF0A3F37.toInt(),
        cardBorderColor = 0xFF2A8A78.toInt(),
        innerSurfaceColor = 0x1D000000,
        primaryTextColor = 0xFFF8FAFC.toInt(),
        secondaryTextColor = 0xFFBFE3DA.toInt(),
        accentColor = 0xFFF4C44E.toInt(),
        accentTextColor = 0xFF1A202C.toInt(),
        secondaryBtnBgColor = 0x26FFFFFF,
        secondaryBtnTextColor = 0xFFF8FAFC.toInt(),
        progressTrackColor = 0x33FFFFFF
    ),
    MIDNIGHT_SLATE(
        persianTitle = "شب تیره",
        bgStartColor = 0xFF131823.toInt(),
        bgEndColor = 0xFF0B0E14.toInt(),
        cardBorderColor = 0xFF283244.toInt(),
        innerSurfaceColor = 0xFF1D2433.toInt(),
        primaryTextColor = 0xFFF8FAFC.toInt(),
        secondaryTextColor = 0xFF94A3B8.toInt(),
        accentColor = 0xFF34D399.toInt(),
        accentTextColor = 0xFF06281E.toInt(),
        secondaryBtnBgColor = 0xFF242D3F.toInt(),
        secondaryBtnTextColor = 0xFFE2E8F0.toInt(),
        progressTrackColor = 0xFF2A3446.toInt()
    ),
    MINIMAL_LIGHT(
        persianTitle = "مینیمال روشن",
        bgStartColor = 0xFFFAF9F6.toInt(),
        bgEndColor = 0xFFF2EFE9.toInt(),
        cardBorderColor = 0xFFE2DDD3.toInt(),
        innerSurfaceColor = 0xFFFFFFFF.toInt(),
        primaryTextColor = 0xFF18181B.toInt(),
        secondaryTextColor = 0xFF52525B.toInt(),
        accentColor = 0xFF0F766E.toInt(),
        accentTextColor = 0xFFFFFFFF.toInt(),
        secondaryBtnBgColor = 0xFFEAE6DD.toInt(),
        secondaryBtnTextColor = 0xFF18181B.toInt(),
        progressTrackColor = 0xFFE0DBD1.toInt()
    ),
    FARHANGIAN_INDIGO(
        persianTitle = "نیلی فرهنگیان",
        bgStartColor = 0xFF2E266D.toInt(),
        bgEndColor = 0xFF1D1847.toInt(),
        cardBorderColor = 0xFF4C4399.toInt(),
        innerSurfaceColor = 0x24000000,
        primaryTextColor = 0xFFF8FAFC.toInt(),
        secondaryTextColor = 0xFFC7D2FE.toInt(),
        accentColor = 0xFFFBBF24.toInt(),
        accentTextColor = 0xFF1E1B4B.toInt(),
        secondaryBtnBgColor = 0x28FFFFFF,
        secondaryBtnTextColor = 0xFFF8FAFC.toInt(),
        progressTrackColor = 0x33FFFFFF
    )
}

enum class WidgetFontChoice(
    val persianTitle: String,
    @param:FontRes val regularRes: Int,
    @param:FontRes val mediumRes: Int,
    @param:FontRes val boldRes: Int
) {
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
    )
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
    LARGE("خوانا و درشت", 1.14f)
}

data class StudyWidgetConfig(
    val theme: WidgetThemeStyle = WidgetThemeStyle.EMERALD_CALM,
    val font: WidgetFontChoice = WidgetFontChoice.IRANSANSX,
    val textScale: WidgetTextScale = WidgetTextScale.STANDARD,
    val displayMode: WidgetDisplayMode = WidgetDisplayMode.NEXT_TASK_AND_PROGRESS,
    val dailyGoalMinutes: Int = 120,
    val syncGoalFromPlanner: Boolean = true,
    val showActionButtons: Boolean = true,
    val backgroundOpacityPercent: Int = 96,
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
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val suffix = appWidgetId.toString()
        val theme = runCatching {
            WidgetThemeStyle.valueOf(
                prefs.getString("$KEY_THEME$suffix", WidgetThemeStyle.EMERALD_CALM.name)!!
            )
        }.getOrDefault(WidgetThemeStyle.EMERALD_CALM)
        val font = runCatching {
            WidgetFontChoice.valueOf(
                prefs.getString("$KEY_FONT$suffix", WidgetFontChoice.IRANSANSX.name)!!
            )
        }.getOrDefault(WidgetFontChoice.IRANSANSX)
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
            backgroundOpacityPercent = prefs.getInt("$KEY_OPACITY$suffix", 96).coerceIn(55, 100),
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
            .putInt("$KEY_OPACITY$suffix", config.backgroundOpacityPercent.coerceIn(55, 100))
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
