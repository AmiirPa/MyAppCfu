package com.example.justplanner.data

import android.content.Context
import android.content.SharedPreferences
import com.example.justplanner.util.AppFontChoice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode(val key: String, val label: String) {
    SYSTEM("system", "خودکار سیستم"),
    LIGHT("light", "روشن"),
    DARK("dark", "تیره")
}

enum class ColorPalettePreset(
    val key: String,
    val label: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val tertiaryHex: Long,
    val surfaceTintHex: Long
) {
    PERSIAN_TEAL("teal", "فیروزه‌ای اصیل", 0xFF0B8A78, 0xFFF59E0B, 0xFF10B981, 0xFFF2FAF8),
    ROYAL_INDIGO("indigo", "لاجوردی دانش", 0xFF3B5BDB, 0xFFEC4899, 0xFF06B6D4, 0xFFF4F6FF),
    EMERALD_GARDEN("emerald", "زمرد بهاری", 0xFF059669, 0xFFEA580C, 0xFF0284C7, 0xFFF1FBF6),
    SUNSET_CORAL("coral", "مرجانی شاداب", 0xFFE11D48, 0xFFF59E0B, 0xFF7C3AED, 0xFFFFF5F7),
    AMBER_SAFFRON("saffron", "زعفرانی گرم", 0xFFD97706, 0xFF0D9488, 0xFF2563EB, 0xFFFFFBF2),
    VIOLET_DREAM("violet", "بنفش الهام‌بخش", 0xFF7C3AED, 0xFF10B981, 0xFFF43F5E, 0xFFF8F5FF),
    OCEAN_AZURE("ocean", "آبی اقیانوس", 0xFF0284C7, 0xFFF97316, 0xFF14B8A6, 0xFFF0F9FF),
    FOREST_SAGE("forest", "جنگل آرامش", 0xFF15803D, 0xFFD97706, 0xFF0EA5E9, 0xFFF2FBF5),
    CRIMSON_RUBY("ruby", "یاقوتی پرانرژی", 0xFFBE123C, 0xFF0891B2, 0xFF16A34A, 0xFFFFF3F5),
    COPPER_ROSE("rose", "رزگلد شیک", 0xFFDB2777, 0xFF6366F1, 0xFF059669, 0xFFFFF4FA),
    TURQUOISE_SKY("sky", "آسمانی روشن", 0xFF0891B2, 0xFFEAB308, 0xFF8B5CF6, 0xFFF0FCFF),
    SLATE_GOLD("slate_gold", "سرمه‌ای طلایی", 0xFF1E3A8A, 0xFFD97706, 0xFF0D9488, 0xFFF3F6FC)
}

enum class TextAlignPref(val key: String, val label: String) {
    RIGHT("right", "راست‌چین"),
    CENTER("center", "وسط‌چین"),
    LEFT("left", "چپ‌چین")
}

enum class MotivationFilterMode(val key: String, val label: String) {
    ALL("all", "نمایش همه"),
    RANDOM("random", "تصادفی"),
    QURAN("quran", "فقط آیه"),
    HADITH("hadith", "فقط حدیث"),
    POETRY("poetry", "فقط شعر"),
    QURAN_HADITH("quran_hadith", "آیه و حدیث"),
    QUOTES("quotes", "جمله انگیزشی")
}

enum class StudentLevel(
    val key: String,
    val label: String,
    val workDayTargetMinutes: Int,
    val holidayTargetMinutes: Int,
    val blockMinutes: Int,
    val rampNote: String
) {
    BELOW_ZERO(
        "below_zero",
        "شروع خیلی سبک از صفر (۱.۵ تا ۲.۵ ساعت)",
        105,
        180,
        30,
        "پله صفر (ضد اضطراب): پارت‌های کوتاه ۳۰ دقیقه‌ای + پیش‌نیازهای ساده هفتم تا نهم تا بدون ترس و قاطی کردن دوباره طعم «توانستن» را بچشی!"
    ),
    VERY_WEAK(
        "very_weak",
        "شروع آرام و پلکانی (۲.۵ تا ۴ ساعت)",
        165,
        255,
        40,
        "پله دوم: روزی ۳ تا ۴ پارت کوتاه و متعادل (یک کتاب واحد برای هم کنکور و هم نهایی) + استراحت کامل."
    ),
    WEAK(
        "weak",
        "ضعیف رو به بالا (۴.۵ تا ۶ ساعت)",
        270,
        390,
        55,
        "پله سوم: پیشروی همزمان پایه و دوازدهم + تحلیل تست؛ مدرسه ۴.۵ ساعت و تعطیلات ۶.۵ ساعت."
    ),
    MEDIUM(
        "medium",
        "متوسط (۶ تا ۸ ساعت)",
        360,
        510,
        65,
        "پله چهارم: تست زمان‌دار + مرورهای دور ۳ و ۴؛ مدرسه ۶ ساعت و تعطیلات ۸.۵ ساعت."
    ),
    STRONG(
        "strong",
        "قوی / جمع‌بندی (۸ تا ۱۰+ ساعت)",
        450,
        630,
        75,
        "پله پنجم: آزمون جامع، تورق سریع و جمع‌بندی نهایی؛ تا ۱۰.۵ ساعت در روزهای آزاد."
    );

    companion object {
        fun fromKey(k: String?): StudentLevel = entries.firstOrNull { it.key == k } ?: BELOW_ZERO
    }
}

enum class SoldierLocation(val key: String, val label: String, val shortLabel: String) {
    SCHOOL("school", "در مدرسه", "مدرسه"),
    HOME("home", "در خانه", "خانه"),
    TRANSIT("transit", "در راه / منتظر ماشین", "در راه");

    companion object {
        fun fromKey(k: String?): SoldierLocation = entries.firstOrNull { it.key == k } ?: SCHOOL
    }
}

enum class BookLocation(val key: String, val label: String) {
    SCHOOL("school", "کمد مدرسه"),
    HOME("home", "خانه"),
    BACKPACK("backpack", "کوله / PDF گوشی");

    companion object {
        fun fromKey(k: String?): BookLocation = entries.firstOrNull { it.key == k } ?: BACKPACK
    }
}

enum class ScheduleViewStyle(val key: String, val label: String) {
    FULLSCREEN("fullscreen", "تک‌درس تمام‌صفحه"),
    QUICK_LOG("quick", "ثبت سریع"),
    LIST("list", "لیست مرتب"),
    TABLE("table", "جدول زمانی"),
    TIMELINE("timeline", "خط زمانی")
}

enum class MotivationDisplayStyle(val key: String, val label: String) {
    TICKER("ticker", "زیرنویس خبر"),
    LINEAR("linear", "خطی مینیمال"),
    GRAPHIC("graphic", "کارت گرافیکی")
}

enum class HomeLayoutMode(val key: String, val label: String) {
    CALM_SINGLE("calm", "آرام (تک‌درس)"),
    BALANCED("balanced", "متعادل"),
    FULL_MANAGER("full", "مدیریتی کامل")
}

data class WidgetPresetStyle(
    val id: Int,
    val name: String,
    val bgStartHex: Long,
    val bgEndHex: Long,
    val textColorHex: Long,
    val accentHex: Long,
    val cornerDp: Float,
    val isGlass: Boolean = false
)

object WidgetPresetsCatalog {
    val presets: List<WidgetPresetStyle> = listOf(
        WidgetPresetStyle(0, "فیروزه‌ای سلطنتی", 0xFF0A6C5E, 0xFF0E9F8B, 0xFFFFFFFF, 0xFFFDE047, 24f),
        WidgetPresetStyle(1, "تیره One UI 9", 0xFF111827, 0xFF1F2937, 0xFFF9FAFB, 0xFF34D399, 26f),
        WidgetPresetStyle(2, "روشن شیشه‌ای", 0xFFFFFFFF, 0xFFF1F5F9, 0xFF0F172A, 0xFF0B8A78, 24f, true),
        WidgetPresetStyle(3, "شب لاجوردی", 0xFF1E1B4B, 0xFF3730A3, 0xFFFFFFFF, 0xFFFBBF24, 24f),
        WidgetPresetStyle(4, "زمرد آرامش", 0xFF064E3B, 0xFF059669, 0xFFFFFFFF, 0xFFA7F3D0, 24f),
        WidgetPresetStyle(5, "غروب مرجانی", 0xFF9F1239, 0xFFE11D48, 0xFFFFFFFF, 0xFFFDE68A, 24f),
        WidgetPresetStyle(6, "زعفران و طلا", 0xFF78350F, 0xFFD97706, 0xFFFFFFFF, 0xFFFEF08A, 22f),
        WidgetPresetStyle(7, "بنفش کیهانی", 0xFF4C1D95, 0xFF7C3AED, 0xFFFFFFFF, 0xFF67E8F9, 26f),
        WidgetPresetStyle(8, "آبی اقیانوس", 0xFF0C4A6E, 0xFF0284C7, 0xFFFFFFFF, 0xFFFDE047, 24f),
        WidgetPresetStyle(9, "کرم کاغذی مطالعه", 0xFFFFFBF0, 0xFFFEF3C7, 0xFF1C1917, 0xFFD97706, 20f),
        WidgetPresetStyle(10, "مشکی OLED خالص", 0xFF000000, 0xFF0B0F19, 0xFFFFFFFF, 0xFF22D3EE, 26f),
        WidgetPresetStyle(11, "جنگل سبز", 0xFF14532D, 0xFF16A34A, 0xFFFFFFFF, 0xFFFEF08A, 24f),
        WidgetPresetStyle(12, "رزگلد مدرن", 0xFF831843, 0xFFDB2777, 0xFFFFFFFF, 0xFFFDE68A, 26f),
        WidgetPresetStyle(13, "سفید مینیمال", 0xFFF8FAFC, 0xFFE2E8F0, 0xFF0F172A, 0xFF2563EB, 22f),
        WidgetPresetStyle(14, "فیروزه و نفتی", 0xFF0F172A, 0xFF0E7490, 0xFFFFFFFF, 0xFF5EEAD4, 24f),
        WidgetPresetStyle(15, "یاقوت گرم", 0xFF7F1D1D, 0xFFDC2626, 0xFFFFFFFF, 0xFFFED7AA, 24f),
        WidgetPresetStyle(16, "نعنایی ملایم", 0xFFECFDF5, 0xFFD1FAE5, 0xFF064E3B, 0xFF059669, 24f),
        WidgetPresetStyle(17, "یاسی ملایم", 0xFFF5F3FF, 0xFFEDE9FE, 0xFF3B0764, 0xFF7C3AED, 24f),
        WidgetPresetStyle(18, "آسمانی روشن", 0xFFF0F9FF, 0xFFE0F2FE, 0xFF0C4A6E, 0xFF0284C7, 24f),
        WidgetPresetStyle(19, "هلویی پرانرژی", 0xFFFFF7ED, 0xFFFFEDD5, 0xFF7C2D12, 0xFFEA580C, 24f),
        WidgetPresetStyle(20, "سرمه‌ای فرهنگیان", 0xFF0F2942, 0xFF1E40AF, 0xFFFFFFFF, 0xFFF59E0B, 24f),
        WidgetPresetStyle(21, "زغالی و نارنجی", 0xFF18181B, 0xFF27272A, 0xFFFAFAFA, 0xFFFB923C, 22f),
        WidgetPresetStyle(22, "کاکائویی گرم", 0xFF451A03, 0xFF92400E, 0xFFFFFBEB, 0xFFFCD34D, 24f),
        WidgetPresetStyle(23, "شیشه دودی سامسونگ", 0xDD1E293B, 0xEE0F172A, 0xFFFFFFFF, 0xFF38BDF8, 28f, true),
        WidgetPresetStyle(24, "زمرد و طلا", 0xFF022C22, 0xFF047857, 0xFFECFDF5, 0xFFFBBF24, 26f),
        WidgetPresetStyle(25, "آبی کاربنی", 0xFF172554, 0xFF1D4ED8, 0xFFFFFFFF, 0xFF93C5FD, 24f),
        WidgetPresetStyle(26, "ارغوانی شاهانه", 0xFF581C87, 0xFF9333EA, 0xFFFFFFFF, 0xFFF9A8D4, 24f),
        WidgetPresetStyle(27, "خاکستری نقره‌ای", 0xFF334155, 0xFF475569, 0xFFFFFFFF, 0xFFFDE047, 22f),
        WidgetPresetStyle(28, "نوروز سبز", 0xFF166534, 0xFF22C55E, 0xFFFFFFFF, 0xFFFEF9C3, 26f),
        WidgetPresetStyle(29, "طلایی لوکس", 0xFF292524, 0xFF44403C, 0xFFFEF3C7, 0xFFF59E0B, 26f),
        WidgetPresetStyle(30, "کهکشانی بنفش نئون", 0xFF2E1065, 0xFF581C87, 0xFFFFFFFF, 0xFFC084FC, 26f),
        WidgetPresetStyle(31, "آبی متالیک مدرن", 0xFF0F172A, 0xFF1E40AF, 0xFFFFFFFF, 0xFF38BDF8, 24f),
        WidgetPresetStyle(32, "سرخابی فانتزی", 0xFF500724, 0xFF831843, 0xFFFFFFFF, 0xFFF472B6, 26f),
        WidgetPresetStyle(33, "پاستیلی بهاری", 0xFFF0FDF4, 0xFFDCFCE7, 0xFF14532D, 0xFF16A34A, 22f),
        WidgetPresetStyle(34, "کهربایی گرم", 0xFF451A03, 0xFF78350F, 0xFFFFFFFF, 0xFFFCD34D, 24f),
        WidgetPresetStyle(35, "شیشه مات یخی", 0xCC0F172A, 0xCC1E293B, 0xFFFFFFFF, 0xFF38BDF8, 28f, true),
        WidgetPresetStyle(36, "زمردین اکسپرسیو", 0xFF022C22, 0xFF065F46, 0xFFFFFFFF, 0xFF34D399, 26f),
        WidgetPresetStyle(37, "یاسی مایل سفید", 0xFFFAF5FF, 0xFFF3E8FF, 0xFF3B0764, 0xFF9333EA, 22f),
        WidgetPresetStyle(38, "آفتابی پرانرژی", 0xFF7C2D12, 0xFF9A3412, 0xFFFFFFFF, 0xFFFED7AA, 24f),
        WidgetPresetStyle(39, "ماتریس سایبرپانک", 0xFF030712, 0xFF111827, 0xFFFFFFFF, 0xFF4ADE80, 26f)
    )

    fun byId(id: Int): WidgetPresetStyle = presets.getOrElse(id) { presets.first() }
}

data class AppPreferencesState(
    val dynamicColorEnabled: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val palette: ColorPalettePreset = ColorPalettePreset.PERSIAN_TEAL,
    val appFont: AppFontChoice = AppFontChoice.VAZIRMATN,
    val customFontPath: String? = null,
    // Status colors
    val notReadColorHex: Long = 0xFFDC2626,
    val partialColorHex: Long = 0xFFD97706,
    val doneColorHex: Long = 0xFF059669,
    // Notification settings
    val notifAlignment: TextAlignPref = TextAlignPref.RIGHT,
    val notifVolumeLevel: Int = 7,
    val notifPersistentNag: Boolean = false,
    val notifOngoingPinned: Boolean = false,
    val notifShowDetails: Boolean = true,
    val notifShowTestsAndAnalysis: Boolean = true,
    val notifMotivationEnabled: Boolean = true,
    val notifWarningEnabled: Boolean = true,
    // Motivation & Sacred text customization
    val motivationFilter: MotivationFilterMode = MotivationFilterMode.ALL,
    val motivationFont: AppFontChoice = AppFontChoice.VAZIRMATN,
    val arabicFont: AppFontChoice = AppFontChoice.AMIRI,
    val motivationTextColorHex: Long = 0xFF0F172A,
    val motivationCardBgHex: Long = 0xFFFFFBEB,
    val motivationFontScale: Float = 1.05f,
    val motivationAlignment: TextAlignPref = TextAlignPref.CENTER,
    val motivationIndex: Int = 0,
    val motivationDisplayStyle: MotivationDisplayStyle = MotivationDisplayStyle.GRAPHIC,
    val homeLayoutMode: HomeLayoutMode = HomeLayoutMode.BALANCED,
    // Soldier-Teacher & Progressive Ramp-Up
    val studentLevel: StudentLevel = StudentLevel.BELOW_ZERO,
    val currentLocation: SoldierLocation = SoldierLocation.SCHOOL,
    val scheduleViewStyle: ScheduleViewStyle = ScheduleViewStyle.FULLSCREEN,
    val wakeHour: Int = 5,
    val sleepHour: Int = 22,
    val needsCookingAtSchool: Boolean = true,
    val holidayMaxHours: Int = 8,
    val totalPausedMinutesToday: Int = 0,
    val pausedUntilEpochMs: Long = 0L,
    // Widget settings (30 styles + font + size + alignment + options)
    val widgetPresetId: Int = 0,
    val widgetFont: AppFontChoice = AppFontChoice.VAZIRMATN,
    val widgetFontScale: Float = 1.0f,
    val widgetAlignment: TextAlignPref = TextAlignPref.RIGHT,
    val widgetShowProgressBar: Boolean = true,
    val widgetShowTests: Boolean = true,
    val widgetShowActionButtons: Boolean = true,
    // Dynamic live widget snapshot counters (synced instantly!)
    val widgetTodayLoggedMinutes: Int = 0,
    val widgetTodayGoalMinutes: Int = 150,
    val widgetTodayTestsDone: Int = 0,
    val widgetTodayCompletedTasks: Int = 0,
    val widgetTodayTotalTasks: Int = 4,
    val widgetCurrentTaskTitle: String = "ریاضی و آمار دهم — فصل ۱: معادله",
    val widgetCurrentTaskSlot: String = "۱۷:۰۰ تا ۱۷:۴۵",
    val widgetCurrentTaskMeta: String = "۱۵ تست آموزشی + ۲۰ دقیقه تحلیل",
    val widgetNextTaskTitle: String = "عربی دهم — ۱۴ صیغه + ترجمه",
    val widgetOverallPercent: Int = 12,
    val widgetCurrentRound: Int = 1
)

class AppPreferencesStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val state: StateFlow<AppPreferencesState> = getOrCreateFlow(prefs)

    fun reloadFromDisk(): AppPreferencesState {
        val loaded = loadStateFromPrefs(prefs)
        sharedFlow?.value = loaded
        return loaded
    }

    private fun loadState(): AppPreferencesState = loadStateFromPrefs(prefs)

    fun update(transform: (AppPreferencesState) -> AppPreferencesState) {
        val current = sharedFlow?.value ?: loadState()
        val next = transform(current)
        sharedFlow?.value = next
        prefs.edit()
            .putBoolean("dynamic_color_v3", next.dynamicColorEnabled)
            .putString("theme_mode_v3", next.themeMode.key)
            .putString("palette", next.palette.key)
            .putString("app_font", next.appFont.key)
            .putString("custom_font_path", next.customFontPath)
            .putLong("color_not_read", next.notReadColorHex)
            .putLong("color_partial", next.partialColorHex)
            .putLong("color_done", next.doneColorHex)
            .putString("notif_align", next.notifAlignment.key)
            .putInt("notif_volume", next.notifVolumeLevel)
            .putBoolean("notif_nag", next.notifPersistentNag)
            .putBoolean("notif_ongoing", next.notifOngoingPinned)
            .putBoolean("notif_details", next.notifShowDetails)
            .putBoolean("notif_tests", next.notifShowTestsAndAnalysis)
            .putBoolean("notif_motivation", next.notifMotivationEnabled)
            .putBoolean("notif_warning", next.notifWarningEnabled)
            .putString("motiv_filter", next.motivationFilter.key)
            .putString("motiv_font", next.motivationFont.key)
            .putString("arabic_font", next.arabicFont.key)
            .putLong("motiv_text_color", next.motivationTextColorHex)
            .putLong("motiv_bg_color", next.motivationCardBgHex)
            .putFloat("motiv_font_scale", next.motivationFontScale)
            .putString("motiv_align", next.motivationAlignment.key)
            .putInt("motiv_index", next.motivationIndex)
            .putString("motiv_style", next.motivationDisplayStyle.key)
            .putString("home_layout", next.homeLayoutMode.key)
            .putString("student_level", next.studentLevel.key)
            .putString("soldier_location", next.currentLocation.key)
            .putString("schedule_view", next.scheduleViewStyle.key)
            .putInt("wake_hour", next.wakeHour)
            .putInt("sleep_hour", next.sleepHour)
            .putBoolean("needs_cooking", next.needsCookingAtSchool)
            .putInt("holiday_max_hours", next.holidayMaxHours)
            .putInt("paused_min_today", next.totalPausedMinutesToday)
            .putLong("paused_until_ms", next.pausedUntilEpochMs)
            .putInt("widget_preset_id", next.widgetPresetId)
            .putString("widget_font", next.widgetFont.key)
            .putFloat("widget_font_scale", next.widgetFontScale)
            .putString("widget_align", next.widgetAlignment.key)
            .putBoolean("widget_show_bar", next.widgetShowProgressBar)
            .putBoolean("widget_show_tests", next.widgetShowTests)
            .putBoolean("widget_show_buttons", next.widgetShowActionButtons)
            .putInt("w_logged_min", next.widgetTodayLoggedMinutes)
            .putInt("w_goal_min", next.widgetTodayGoalMinutes)
            .putInt("w_tests_done", next.widgetTodayTestsDone)
            .putInt("w_done_tasks", next.widgetTodayCompletedTasks)
            .putInt("w_total_tasks", next.widgetTodayTotalTasks)
            .putString("w_cur_title", next.widgetCurrentTaskTitle)
            .putString("w_cur_slot", next.widgetCurrentTaskSlot)
            .putString("w_cur_meta", next.widgetCurrentTaskMeta)
            .putString("w_next_title", next.widgetNextTaskTitle)
            .putInt("w_overall_pct", next.widgetOverallPercent)
            .putInt("w_round", next.widgetCurrentRound)
            .apply()
    }

    // Book bag locations per subjectId
    fun getBookLocation(subjectId: String, defaultLocation: BookLocation): BookLocation {
        val saved = prefs.getString("book_loc_$subjectId", null)
        return if (saved != null) BookLocation.fromKey(saved) else defaultLocation
    }

    fun setBookLocation(subjectId: String, loc: BookLocation) {
        prefs.edit().putString("book_loc_$subjectId", loc.key).apply()
    }

    // Editable Khordad 1406 Nahayi exact exam dates
    fun getNahayiExamDate(examId: String, defaultDate: String): String {
        return prefs.getString("nahayi_date_$examId", null)?.takeIf { it.isNotBlank() } ?: defaultDate
    }

    fun setNahayiExamDate(examId: String, jalaliDateText: String) {
        prefs.edit().putString("nahayi_date_$examId", jalaliDateText.trim()).apply()
    }

    // Descriptive 5-round tracking per Nahayi exam subject
    fun getNahayiRoundsDone(examId: String): Int {
        return prefs.getInt("nahayi_rounds_$examId", 0).coerceIn(0, 5)
    }

    fun setNahayiRoundsDone(examId: String, rounds: Int) {
        prefs.edit().putInt("nahayi_rounds_$examId", rounds.coerceIn(0, 5)).apply()
    }

    // Pages read per subject
    fun getPagesRead(subjectId: String): Int = prefs.getInt("pages_read_$subjectId", 0).coerceAtLeast(0)
    fun setPagesRead(subjectId: String, pages: Int) {
        prefs.edit().putInt("pages_read_$subjectId", pages.coerceAtLeast(0)).apply()
    }

    // Per-subject educational video toggle ("فیلم آموزشی برای این درس می‌بینی؟")
    fun usesVideoForSubject(subjectId: String): Boolean {
        val defaultVal = subjectId in setOf("math_zero", "arabic_zero")
        return prefs.getBoolean("uses_video_$subjectId", defaultVal)
    }

    fun setUsesVideoForSubject(subjectId: String, enabled: Boolean) {
        prefs.edit().putBoolean("uses_video_$subjectId", enabled).apply()
    }

    // Per-subject procrastination / postpone / skipped counter for narrative accountability reports
    fun getPostponeCount(subjectId: String): Int = prefs.getInt("postpone_$subjectId", 0).coerceAtLeast(0)
    fun incrementPostponeCount(subjectId: String) {
        val cur = getPostponeCount(subjectId)
        prefs.edit()
            .putInt("postpone_$subjectId", cur + 1)
            .putInt("postpone_total", getTotalPostponeCount() + 1)
            .apply()
    }

    fun getTotalPostponeCount(): Int = prefs.getInt("postpone_total", 0).coerceAtLeast(0)

    // Local task status overrides so notification/widget taps and offline taps persist & reflect immediately!
    fun getLocalTaskStatusOverride(taskId: String): String? =
        if (taskId.isBlank()) null else prefs.getString("local_task_status_$taskId", null)

    fun setLocalTaskStatusOverride(taskId: String, status: String) {
        if (taskId.isBlank()) return
        prefs.edit().putString("local_task_status_$taskId", status).apply()
    }

    // Queue external notification status actions when app is in background or closed
    fun enqueuePendingNotificationStatus(taskId: String, status: String) {
        prefs.edit()
            .putString("pending_notif_task_id", taskId)
            .putString("pending_notif_status", status)
            .putLong("pending_notif_ts", System.currentTimeMillis())
            .apply()
    }

    fun consumePendingNotificationStatus(): Pair<String, String>? {
        val status = prefs.getString("pending_notif_status", null) ?: return null
        val taskId = prefs.getString("pending_notif_task_id", "").orEmpty()
        prefs.edit()
            .remove("pending_notif_task_id")
            .remove("pending_notif_status")
            .remove("pending_notif_ts")
            .apply()
        return taskId to status
    }

    companion object {
        const val PREFS_NAME = "yar_farhangian_prefs_v2"

        @Volatile
        private var sharedFlow: MutableStateFlow<AppPreferencesState>? = null

        private fun getOrCreateFlow(prefs: SharedPreferences): StateFlow<AppPreferencesState> {
            val existing = sharedFlow
            if (existing != null) return existing.asStateFlow()
            return synchronized(this) {
                val again = sharedFlow
                if (again != null) {
                    again.asStateFlow()
                } else {
                    val created = MutableStateFlow(loadStateFromPrefs(prefs))
                    sharedFlow = created
                    created.asStateFlow()
                }
            }
        }

        private fun loadStateFromPrefs(prefs: SharedPreferences): AppPreferencesState = AppPreferencesState(
            dynamicColorEnabled = prefs.getBoolean("dynamic_color_v3", false),
            themeMode = ThemeMode.entries.firstOrNull { it.key == prefs.getString("theme_mode_v3", "light") } ?: ThemeMode.LIGHT,
            palette = ColorPalettePreset.entries.firstOrNull { it.key == prefs.getString("palette", "teal") } ?: ColorPalettePreset.PERSIAN_TEAL,
            appFont = AppFontChoice.entries.firstOrNull { it.key == prefs.getString("app_font", "vazirmatn") } ?: AppFontChoice.VAZIRMATN,
            customFontPath = prefs.getString("custom_font_path", null),
            notReadColorHex = prefs.getLong("color_not_read", 0xFFDC2626),
            partialColorHex = prefs.getLong("color_partial", 0xFFD97706),
            doneColorHex = prefs.getLong("color_done", 0xFF059669),
            notifAlignment = TextAlignPref.entries.firstOrNull { it.key == prefs.getString("notif_align", "right") } ?: TextAlignPref.RIGHT,
            notifVolumeLevel = prefs.getInt("notif_volume", 7).coerceIn(1, 10),
            notifPersistentNag = prefs.getBoolean("notif_nag", false),
            notifOngoingPinned = prefs.getBoolean("notif_ongoing", false),
            notifShowDetails = prefs.getBoolean("notif_details", true),
            notifShowTestsAndAnalysis = prefs.getBoolean("notif_tests", true),
            notifMotivationEnabled = prefs.getBoolean("notif_motivation", true),
            notifWarningEnabled = prefs.getBoolean("notif_warning", true),
            motivationFilter = MotivationFilterMode.entries.firstOrNull { it.key == prefs.getString("motiv_filter", "all") } ?: MotivationFilterMode.ALL,
            motivationFont = AppFontChoice.entries.firstOrNull { it.key == prefs.getString("motiv_font", "vazirmatn") } ?: AppFontChoice.VAZIRMATN,
            arabicFont = AppFontChoice.entries.firstOrNull { it.key == prefs.getString("arabic_font", "amiri") } ?: AppFontChoice.AMIRI,
            motivationTextColorHex = prefs.getLong("motiv_text_color", 0xFF0F172A),
            motivationCardBgHex = prefs.getLong("motiv_bg_color", 0xFFFFFBEB),
            motivationFontScale = prefs.getFloat("motiv_font_scale", 1.05f).coerceIn(0.8f, 1.5f),
            motivationAlignment = TextAlignPref.entries.firstOrNull { it.key == prefs.getString("motiv_align", "center") } ?: TextAlignPref.CENTER,
            motivationIndex = prefs.getInt("motiv_index", 0),
            motivationDisplayStyle = MotivationDisplayStyle.entries.firstOrNull { it.key == prefs.getString("motiv_style", "graphic") } ?: MotivationDisplayStyle.GRAPHIC,
            homeLayoutMode = HomeLayoutMode.entries.firstOrNull { it.key == prefs.getString("home_layout", "balanced") } ?: HomeLayoutMode.BALANCED,
            studentLevel = StudentLevel.fromKey(prefs.getString("student_level", "below_zero")),
            currentLocation = SoldierLocation.fromKey(prefs.getString("soldier_location", "school")),
            scheduleViewStyle = ScheduleViewStyle.entries.firstOrNull { it.key == prefs.getString("schedule_view", "fullscreen") } ?: ScheduleViewStyle.FULLSCREEN,
            wakeHour = prefs.getInt("wake_hour", 5).coerceIn(4, 9),
            sleepHour = prefs.getInt("sleep_hour", 22).coerceIn(20, 24),
            needsCookingAtSchool = prefs.getBoolean("needs_cooking", true),
            holidayMaxHours = prefs.getInt("holiday_max_hours", 8).coerceIn(3, 12),
            totalPausedMinutesToday = prefs.getInt("paused_min_today", 0),
            pausedUntilEpochMs = prefs.getLong("paused_until_ms", 0L),
            widgetPresetId = prefs.getInt("widget_preset_id", 0).coerceIn(0, WidgetPresetsCatalog.presets.lastIndex),
            widgetFont = AppFontChoice.entries.firstOrNull { it.key == prefs.getString("widget_font", "vazirmatn") } ?: AppFontChoice.VAZIRMATN,
            widgetFontScale = prefs.getFloat("widget_font_scale", 1.0f).coerceIn(0.75f, 1.45f),
            widgetAlignment = TextAlignPref.entries.firstOrNull { it.key == prefs.getString("widget_align", "right") } ?: TextAlignPref.RIGHT,
            widgetShowProgressBar = prefs.getBoolean("widget_show_bar", true),
            widgetShowTests = prefs.getBoolean("widget_show_tests", true),
            widgetShowActionButtons = prefs.getBoolean("widget_show_buttons", true),
            widgetTodayLoggedMinutes = prefs.getInt("w_logged_min", 0),
            widgetTodayGoalMinutes = prefs.getInt("w_goal_min", 150),
            widgetTodayTestsDone = prefs.getInt("w_tests_done", 0),
            widgetTodayCompletedTasks = prefs.getInt("w_done_tasks", 0),
            widgetTodayTotalTasks = prefs.getInt("w_total_tasks", 4),
            widgetCurrentTaskTitle = prefs.getString("w_cur_title", "ریاضی و آمار دهم — فصل ۱: معادله") ?: "",
            widgetCurrentTaskSlot = prefs.getString("w_cur_slot", "۱۷:۰۰ تا ۱۷:۴۵") ?: "",
            widgetCurrentTaskMeta = prefs.getString("w_cur_meta", "۱۵ تست آموزشی + ۲۰ دقیقه تحلیل") ?: "",
            widgetNextTaskTitle = prefs.getString("w_next_title", "عربی دهم — ۱۴ صیغه + ترجمه") ?: "",
            widgetOverallPercent = prefs.getInt("w_overall_pct", 0),
            widgetCurrentRound = prefs.getInt("w_round", 1)
        )
    }
}
