package com.example.ui.calm

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalAppThemeController
import com.example.ui.calm.ds.amoledBlack

/*
 * طراحی مدرن و خوانا (Modern Editorial Academic UI)
 * ------------------------------------------------
 * پس‌زمینهٔ روشنِ تمیز و سطح‌های سفید برجسته در حالت روز، و سرمه‌ایِ زغالیِ چشم‌نواز
 * با کارت‌های لایه‌دار در حالت شب؛ همراه با کنتراست خوانا و گوشه‌های گرد هماهنگ.
 */

private val Accent = Color(0xFF0F766E)
private val AccentDark = Color(0xFF2DD4BF)

private val CalmLight: ColorScheme = lightColorScheme(
    primary = Accent,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCCFBF1),
    onPrimaryContainer = Color(0xFF042F2E),
    secondary = Color(0xFF4F46E5),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE0E7FF),
    onSecondaryContainer = Color(0xFF1E1B4B),
    tertiary = Color(0xFFD97706),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF451A03),
    background = Color(0xFFF6F7FB),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE3E8F2),
    onSurfaceVariant = Color(0xFF5B6478),
    surfaceTint = Color.Transparent,
    outline = Color(0xFF94A3B8),
    outlineVariant = Color(0xFFD8DEEA),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
    inverseSurface = Color(0xFF1E293B),
    inverseOnSurface = Color(0xFFF8FAFC),
    inversePrimary = AccentDark,
    scrim = Color(0xFF000000),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF9FAFD),
    surfaceContainer = Color(0xFFF2F4F9),
    surfaceContainerHigh = Color(0xFFEBEEF5),
    surfaceContainerHighest = Color(0xFFE3E7F0)
)

private val CalmDark: ColorScheme = darkColorScheme(
    primary = AccentDark,
    onPrimary = Color(0xFF042F2E),
    primaryContainer = Color(0xFF115E59),
    onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = Color(0xFFA5B4FC),
    onSecondary = Color(0xFF1E1B4B),
    secondaryContainer = Color(0xFF273058),
    onSecondaryContainer = Color(0xFFE0E7FF),
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = Color(0xFF4B3210),
    onTertiaryContainer = Color(0xFFFEF3C7),
    background = Color(0xFF0A0E1A),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF1A2135),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF2E3854),
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceTint = Color.Transparent,
    outline = Color(0xFF64748B),
    outlineVariant = Color(0xFF3A4566),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
    inverseSurface = Color(0xFFF1F5F9),
    inverseOnSurface = Color(0xFF0F172A),
    inversePrimary = Accent,
    scrim = Color(0xFF000000),
    surfaceContainerLowest = Color(0xFF070C17),
    surfaceContainerLow = Color(0xFF141A2B),
    surfaceContainer = Color(0xFF1A2135),
    surfaceContainerHigh = Color(0xFF222B42),
    surfaceContainerHighest = Color(0xFF2E3854)
)

/** رنگ «درست» واضح برای بازخورد سؤال‌ها و تکمیل درس‌ها. */
val CalmSuccess: Color @Composable get() =
    if (MaterialTheme.colorScheme.background.red < 0.5f) Color(0xFF34D399) else Color(0xFF059669)

val CalmShapes = calmShapes(1f)

/** شکل‌های گوشه‌گرد با ضریب سبک گوشه (تیز/نرم/گرد) از تنظیمات شخصی‌سازی. */
fun calmShapes(factor: Float): Shapes = Shapes(
    // ui-beauty: گوشه‌های کمی نرم‌تر و پله‌های منظم‌تر (۱۲/۱۶/۲۰/۲۶/۳۲) برای حس «کارت‌های لایه‌دار».
    extraSmall = RoundedCornerShape((12 * factor).dp),
    small = RoundedCornerShape((16 * factor).dp),
    medium = RoundedCornerShape((20 * factor).dp),
    large = RoundedCornerShape((26 * factor).dp),
    extraLarge = RoundedCornerShape((32 * factor).dp)
)

/** نسخهٔ مشکی خالص (AMOLED) سطح‌های تیره برای صفحه‌های OLED. */
private fun ColorScheme.amoled(): ColorScheme = copy(
    background = Color(0xFF000000),
    surface = Color(0xFF0B0B0F),
    surfaceVariant = Color(0xFF262631),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF07070A),
    surfaceContainer = Color(0xFF0D0D12),
    surfaceContainerHigh = Color(0xFF1A1A22),
    surfaceContainerHighest = Color(0xFF26262F),
    outlineVariant = Color(0xFF34343F)
)

/** ارتفاع خط متقارن و بدون بریدن (مثل پیش‌فرض Material 3) برای همهٔ سبک‌های متن. */
private val PersianLineHeightStyle = androidx.compose.ui.text.style.LineHeightStyle(
    alignment = androidx.compose.ui.text.style.LineHeightStyle.Alignment.Center,
    trim = androidx.compose.ui.text.style.LineHeightStyle.Trim.None
)

private fun calmTypography(
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    fontScale: Float,
    lineSpacingScale: Float,
    fontWeightLevel: Int,
    textDirection: TextDirection = TextDirection.Rtl
): Typography {
    // مقیاس کنترل‌های رابط کاربری (دکمه‌ها، چیپ‌ها، تب‌ها و سربرگ‌ها) در بازهٔ استاندارد نگه داشته می‌شود
    // تا در گوشی‌های کوچک یا فونت‌های بزرگ سیستم، دکمه‌ها و برچسب‌ها هرگز نشکنند یا بیرون نزنند.
    val uiScale = fontScale.coerceIn(0.90f, 1.06f)
    val bodyScale = fontScale.coerceIn(0.88f, 1.18f)
    val lineScale = lineSpacingScale.coerceIn(0.92f, 1.15f)
    fun s(size: Int, line: Int, w: FontWeight = FontWeight.Normal, isUiChrome: Boolean = false): TextStyle {
        val scale = if (isUiChrome) uiScale else bodyScale
        val weight = when (fontWeightLevel) {
            1 -> when (w) {
                FontWeight.Normal -> FontWeight.Medium
                else -> w
            }
            2 -> when (w) {
                FontWeight.Normal -> FontWeight.Medium
                FontWeight.Medium -> FontWeight.Bold
                else -> FontWeight.Bold
            }
            else -> w
        }
        return TextStyle(
            fontFamily = fontFamily,
            fontSize = (size * scale).sp,
            lineHeight = (line * scale * lineScale).sp,
            fontWeight = weight,
            // خط فارسی پیوسته است: فاصلهٔ حروف همیشه صفر (فاصلهٔ لاتینِ پیش‌فرض Material اتصال حروف را می‌شکند).
            letterSpacing = 0.sp,
            // ارتفاع خط به‌طور متقارن پخش می‌شود تا نقطه‌ها و سرکش‌های فارسی در دکمه‌ها و چیپ‌ها وسط بنشینند.
            lineHeightStyle = PersianLineHeightStyle,
            textDirection = textDirection
        )
    }
    // ui-beauty: مقیاس تایپوگرافی فارسی — عنوان‌ها با پله‌های واضح‌تر، متن بدنه با فاصلهٔ خط
    // سخاوتمندانه (~۱٫۷۵ برابر) چون حروف فارسی نقطه و دندانه‌های زیاد بالا/پایین خط دارند.
    return Typography(
        displayLarge = s(40, 54, FontWeight.Bold, isUiChrome = true),
        displayMedium = s(34, 46, FontWeight.Bold, isUiChrome = true),
        displaySmall = s(28, 40, FontWeight.Bold, isUiChrome = true),
        headlineLarge = s(26, 38, FontWeight.Bold, isUiChrome = true),
        headlineMedium = s(22, 33, FontWeight.Bold, isUiChrome = true),
        headlineSmall = s(19, 29, FontWeight.Bold, isUiChrome = true),
        titleLarge = s(18, 27, FontWeight.Bold, isUiChrome = true),
        titleMedium = s(15, 24, FontWeight.SemiBold, isUiChrome = true),
        titleSmall = s(13, 21, FontWeight.Medium, isUiChrome = true),
        bodyLarge = s(16, 28),
        bodyMedium = s(14, 24),
        bodySmall = s(12, 20, isUiChrome = true),
        labelLarge = s(13, 20, FontWeight.Medium, isUiChrome = true),
        labelMedium = s(12, 18, FontWeight.Medium, isUiChrome = true),
        labelSmall = s(11, 16, FontWeight.Medium, isUiChrome = true)
    )
}

/** تنظیمات خود طراحی تازه (جدا از تنظیمات قدیمی؛ هیچ دادهٔ دیگری را تغییر نمی‌دهد). */
@Stable
class CalmPrefs(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("calm_ui_prefs", Context.MODE_PRIVATE)

    /** ضریب اندازهٔ متن درس: ۰٫۹ کوچک، ۱ معمولی، ۱٫۱۵ بزرگ. */
    var readingScale by mutableFloatStateOf(prefs.getFloat(KEY_READING_SCALE, 1f))
        private set

    /** نقطهٔ شروع مسیر: پیش‌فرض متوسطه دوم و کنکور (مسیر ۱ تا ۱۰۰ که خودش از پایه و صفر شروع می‌شود). */
    var startStage by mutableStateOf(
        PathStage.entries.firstOrNull {
            it.name == (prefs.getString(KEY_START_STAGE, null)
                ?: com.example.data.local.LearningPathPreference.loadSectionName(appContext))
        } ?: PathStage.HIGH
    )
        private set

    /** پالت آرام انتخابی (سیستم طراحی v7). */
    var palette by mutableStateOf(com.example.ui.calm.ds.CalmPalette.fromName(prefs.getString(KEY_PALETTE, null)))
        private set

    /** نقطهٔ شروع: از صفر (پایه‌ها اول) یا بلدم (مستقیم کتاب). null = هنوز انتخاب نشده (نمایش انتخاب در اولین اجرا). */
    var startLevel by mutableStateOf(StartLevel.entries.firstOrNull { it.name == prefs.getString(KEY_START_LEVEL, null) })
        private set

    /** پیش‌فرض برای کاربر تازه «از صفر» است (درخواست کاربر، ۱۰ آذر ۱۴۰۵): فقط انتخاب صریح «بلدم» آن را خاموش می‌کند. */
    val fromZero: Boolean get() = startLevel != StartLevel.KNOWS_BASICS

    fun updatePalette(value: com.example.ui.calm.ds.CalmPalette) {
        palette = value
        prefs.edit().putString(KEY_PALETTE, value.name).apply()
    }

    fun updateStartLevel(value: StartLevel) {
        startLevel = value
        prefs.edit().putString(KEY_START_LEVEL, value.name).apply()
    }

    fun updateReadingScale(value: Float) {
        readingScale = value.coerceIn(0.85f, 1.3f)
        prefs.edit().putFloat(KEY_READING_SCALE, readingScale).apply()
    }

    fun updateStartStage(stage: PathStage) {
        startStage = stage
        prefs.edit().putString(KEY_START_STAGE, stage.name).apply()
        com.example.data.local.LearningPathPreference.saveSectionName(appContext, stage.name)
    }

    private companion object {
        const val KEY_READING_SCALE = "reading_scale"
        const val KEY_START_STAGE = "start_stage"
        const val KEY_PALETTE = "calm_palette_v7"
        const val KEY_START_LEVEL = "start_level_v7"
    }
}

/**
 * v7: فقط یک مسیر — متوسطه دوم (دهم تا دوازدهم انسانی)، کنکور ۱۴۰۶ و فرهنگیان.
 * مقدارهای قدیمی ذخیره‌شده (ELEMENTARY/MIDDLE) هنگام خواندن به HIGH برمی‌گردند.
 */
/** سطح شروع کاربر (v7): «از صفر» یعنی اول پایه‌ها، بعد کتاب‌ها. */
enum class StartLevel(val title: String, val subtitle: String) {
    FROM_ZERO("از صفر شروع می‌کنم", "اول پایه‌های لازم هر درس، بعد درس‌های کتاب"),
    KNOWS_BASICS("پایه‌ها را بلدم", "مستقیم از درس‌های کتاب؛ پایه‌ها هر وقت لازم شد")
}

enum class PathStage(val label: String) {
    HIGH("از دهم تا دوازدهم و کنکور")
}

/** سبک فعلی در درخت ترکیب (همان مقدار isMinimalUi()؛ برای خواندن ارزان در اجزای عمیق). */
val LocalMinimalUi = androidx.compose.runtime.compositionLocalOf { true }

val LocalCalmPrefs = staticCompositionLocalOf<CalmPrefs> { error("CalmPrefs not provided") }

/**
 * تم آرام. باید داخل MyApplicationTheme قرار بگیرد تا LocalAppThemeController
 * (حالت روشن/تیره و تنظیمات قدیمی) در دسترس بماند.
 */
@Composable
fun CalmTheme(content: @Composable () -> Unit) {
    val controller = LocalAppThemeController.current
    val dark = controller.resolveIsDarkTheme(isSystemInDarkTheme())
    val context = LocalContext.current
    val prefs = remember { CalmPrefs(context) }
    // دو سبک رابط کاربری (docs/ui-dual-style-plan.md): مینیمال (پیش‌فرض) یا کلاسیک (= main).
    val minimalUi = com.example.ui.theme.isMinimalUi()
    // redesign-wash: «موج رنگ» پالت، تایپ و شکل خودش را دارد (کلاسیک و مینیمال دست‌نخورده).
    val washUi = com.example.ui.theme.isWashUi()
    val keypadUi = washUi && com.example.ui.wash.keypadModeActive()
    val washFonts = if (washUi) com.example.ui.wash.rememberWashFonts() else null
    val washUiFont = washFonts?.fonts?.get(com.example.ui.wash.WashFontArea.UI)
    val washUiScale = washFonts?.scales?.get(com.example.ui.wash.WashFontArea.UI) ?: 1f

    // رنگ: پایه از پالت انتخابی یا رنگ پویای سیستم می‌آید؛ سطح‌های خنثی آرام ثابت‌اند.
    val dynamicEnabled = controller.useDynamicColor && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
    val ui = com.example.ui.theme.rememberUiPrefs()
    val amoled = dark && ui.amoledBlack
    val calmPalette = prefs.palette
    val colorScheme = remember(dark, dynamicEnabled, calmPalette, context, amoled, minimalUi, washUi, keypadUi) {
        if (washUi) com.example.ui.wash.WashPalette.highContrast = keypadUi
        val base = if (washUi) {
            com.example.ui.wash.WashPalette.scheme(com.example.ui.wash.WashPalette.colors("today", dark))
        } else if (minimalUi) {
            // مینیمال گرم: زمینهٔ کاغذی/زغالی‌سبز با رنگ تأکیدی پالت انتخابی کاربر (رنگ پویا فقط در کلاسیک).
            if (dark) com.example.ui.calm.ds.MinimalScheme.dark(calmPalette) else com.example.ui.calm.ds.MinimalScheme.light(calmPalette)
        } else if (dynamicEnabled) {
            // Material You واقعی: همهٔ نقش‌های رنگ از تصویر زمینه می‌آیند.
            (if (dark) androidx.compose.material3.dynamicDarkColorScheme(context)
            else androidx.compose.material3.dynamicLightColorScheme(context)).copy(surfaceTint = Color.Transparent)
        } else {
            calmPalette.scheme(dark)
        }
        if (amoled) base.amoledBlack() else base
    }

    // تایپوگرافی: فونت، اندازه، فاصلهٔ خطوط و پررنگی از تنظیمات می‌آیند.
    val layoutDirection = if (controller.appLanguage == "en") LayoutDirection.Ltr else LayoutDirection.Rtl
    val textDirection = if (layoutDirection == LayoutDirection.Ltr) TextDirection.Ltr else TextDirection.Rtl
    // v7-ui: قلم رابط کاربری همیشه وزیرمتن است.
    val fontFamily = com.example.ui.theme.VazirmatnFontFamily
    val typography = remember(
        controller.fontScale, controller.lineSpacingScale,
        controller.fontWeightLevel, textDirection, washUi, keypadUi, washUiFont, washUiScale
    ) {
        val t = calmTypography(
            fontFamily = fontFamily,
            fontScale = controller.fontScale,
            lineSpacingScale = controller.lineSpacingScale,
            fontWeightLevel = controller.fontWeightLevel,
            textDirection = textDirection
        )
        if (washUi) com.example.ui.wash.washTypography(t, keypadUi, washUiFont?.family(), washUiScale) else t
    }
    val baseDensity = androidx.compose.ui.platform.LocalDensity.current
    val responsiveDensity = remember(baseDensity) {
        androidx.compose.ui.unit.Density(
            density = baseDensity.density,
            // احترام به مقیاس فونت دسترس‌پذیری اندروید ۱۶ و ۱۷ تا ۱۳۵٪ بدون شکستن کنترل‌ها
            fontScale = baseDensity.fontScale.coerceIn(0.85f, 1.6f)
        )
    }
    // فونت عبارات عربی (تنظیمات › «فونت عبارات عربی»): یک جای مشترک برای همهٔ صفحه‌ها
    val arabicFontStore = com.example.ui.calm.reading.rememberArabicFontStore()
    val arabicFontConfig = arabicFontStore.config
    val arabicFontSpec = remember(arabicFontConfig) { arabicFontStore.spec(arabicFontConfig) }
    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalCalmPrefs provides prefs,
        com.example.ui.calm.reading.LocalArabicFont provides arabicFontSpec,
        androidx.compose.ui.platform.LocalDensity provides responsiveDensity,
        com.example.ui.calm.art.backgrounds.LocalAppBackground provides com.example.ui.calm.art.backgrounds.rememberBackgroundPrefs().kind,
        LocalMinimalUi provides minimalUi
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = remember(ui.cornerStyle, minimalUi, washUi) {
                if (washUi) com.example.ui.wash.WashShapes.material()
                else if (minimalUi) com.example.ui.calm.ds.MinimalTokens.shapes() else calmShapes(ui.cornerStyle.factor)
            }
        ) {
            if (washUi) {
                // redesign-wash: حلقهٔ فوکوس ضخیم دورنگ برای D-pad/صفحه‌کلید روی همهٔ clickableها.
                val ind = remember(dark) {
                    com.example.ui.wash.WashIndication(
                        ring = if (dark) Color.White else Color(0xFF111316),
                        ringInner = if (dark) Color(0xFF111316) else Color.White,
                        press = (if (dark) Color.White else Color.Black).copy(alpha = 0.10f)
                    )
                }
                CompositionLocalProvider(androidx.compose.foundation.LocalIndication provides ind) {
                    ProvideTextStyle(typography.bodyMedium) { content() }
                }
            } else {
                ProvideTextStyle(typography.bodyMedium) { content() }
            }
        }
    }
}
