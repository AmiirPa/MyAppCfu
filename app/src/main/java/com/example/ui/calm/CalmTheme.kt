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
import androidx.compose.ui.text.style.LineHeightStyle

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
    background = Color(0xFFFBF7FF),
    onBackground = Color(0xFF1B1530),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1B1530),
    surfaceVariant = Color(0xFFEFE8FF),
    onSurfaceVariant = Color(0xFF574F74),
    surfaceTint = Color.Transparent,
    outline = Color(0xFF9C93BD),
    outlineVariant = Color(0xFFE6DEFA),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
    inverseSurface = Color(0xFF1E293B),
    inverseOnSurface = Color(0xFFF8FAFC),
    inversePrimary = AccentDark,
    scrim = Color(0xFF000000),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFCF9FF),
    surfaceContainer = Color(0xFFF6F1FF),
    surfaceContainerHigh = Color(0xFFF0E9FF),
    surfaceContainerHighest = Color(0xFFE9E0FF)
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
    background = Color(0xFF130F26),
    onBackground = Color(0xFFF7F3FF),
    surface = Color(0xFF221B42),
    onSurface = Color(0xFFF7F3FF),
    surfaceVariant = Color(0xFF3A3166),
    onSurfaceVariant = Color(0xFFCFC6F2),
    surfaceTint = Color.Transparent,
    outline = Color(0xFF8E84BE),
    outlineVariant = Color(0xFF4A4080),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
    inverseSurface = Color(0xFFF1F5F9),
    inverseOnSurface = Color(0xFF0F172A),
    inversePrimary = Accent,
    scrim = Color(0xFF000000),
    surfaceContainerLowest = Color(0xFF0D0A1C),
    surfaceContainerLow = Color(0xFF1A1535),
    surfaceContainer = Color(0xFF221B42),
    surfaceContainerHigh = Color(0xFF2B2352),
    surfaceContainerHighest = Color(0xFF362D63)
)

/** رنگ «درست» واضح برای بازخورد سؤال‌ها و تکمیل درس‌ها. */
val CalmSuccess: Color @Composable get() =
    if (MaterialTheme.colorScheme.background.red < 0.5f) Color(0xFF4ADE80) else Color(0xFF00A651)

val CalmShapes = calmShapes(1f)

/** شکل‌های گوشه‌گرد با ضریب سبک گوشه (تیز/نرم/گرد) از تنظیمات شخصی‌سازی. */
fun calmShapes(factor: Float): Shapes = Shapes(
    extraSmall = RoundedCornerShape((10 * factor).dp),
    small = RoundedCornerShape((14 * factor).dp),
    medium = RoundedCornerShape((18 * factor).dp),
    large = RoundedCornerShape((24 * factor).dp),
    extraLarge = RoundedCornerShape((30 * factor).dp)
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

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private val PersianLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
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
            textDirection = textDirection,
            // فارسی: اعراب و نقطه‌های بالا/پایین در خط اول و آخر بریده نشوند و متن در ارتفاع خط وسط بنشیند.
            lineHeightStyle = PersianLineHeightStyle
        )
    }
    return Typography(
        displayLarge = s(40, 52, FontWeight.Bold, isUiChrome = true),
        displayMedium = s(34, 44, FontWeight.Bold, isUiChrome = true),
        displaySmall = s(28, 38, FontWeight.Bold, isUiChrome = true),
        headlineLarge = s(26, 36, FontWeight.Bold, isUiChrome = true),
        headlineMedium = s(22, 32, FontWeight.Bold, isUiChrome = true),
        headlineSmall = s(19, 28, FontWeight.Bold, isUiChrome = true),
        titleLarge = s(18, 26, FontWeight.Bold, isUiChrome = true),
        titleMedium = s(15, 23, FontWeight.Medium, isUiChrome = true),
        titleSmall = s(13, 20, FontWeight.Medium, isUiChrome = true),
        bodyLarge = s(16, 28),
        bodyMedium = s(14, 23),
        bodySmall = s(12, 19, isUiChrome = true),
        labelLarge = s(13, 19, FontWeight.Medium, isUiChrome = true),
        labelMedium = s(12, 17, FontWeight.Medium, isUiChrome = true),
        labelSmall = s(11, 15, FontWeight.Medium, isUiChrome = true)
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
    }
}

enum class PathStage(val label: String) {
    ELEMENTARY("از دبستان (از صفرِ صفر)"),
    MIDDLE("از متوسطه اول"),
    HIGH("از متوسطه دوم و کنکور")
}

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

    // رنگ: پایه از پالت انتخابی یا رنگ پویای سیستم می‌آید؛ سطح‌های خنثی آرام ثابت‌اند.
    val dynamicEnabled = controller.useDynamicColor && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
    val palette = controller.selectedColorPalette
    val ui = com.example.ui.theme.rememberUiPrefs()
    val amoled = dark && ui.amoledBlack
    val colorScheme = remember(dark, dynamicEnabled, palette, context, amoled) {
        val baseScheme = if (dynamicEnabled) {
            if (dark) androidx.compose.material3.dynamicDarkColorScheme(context)
            else androidx.compose.material3.dynamicLightColorScheme(context)
        } else {
            if (dark) palette.toDarkColorScheme() else palette.toLightColorScheme()
        }
        val preserveWarmPaper = !dynamicEnabled && palette == com.example.ui.theme.AppColorPalette.KETABRAH_FIDIBO_PAPER
        val resolved = if (preserveWarmPaper) {
            baseScheme.copy(surfaceTint = Color.Transparent)
        } else {
            val calmNeutrals = if (dark) CalmDark else CalmLight
            // پالت پیش‌فرض ← رنگ‌های شاد و اشباع‌شده (بنفش، صورتی، نارنجی) به‌جای سبزآبی کم‌رنگ
            val vividBase = if (!dynamicEnabled && palette == com.example.ui.theme.AppColorPalette.EMERALD_PERSIAN_ROYAL) {
                if (dark) baseScheme.copy(
                    primary = Color(0xFFB69CFF), onPrimary = Color(0xFF22105C),
                    primaryContainer = Color(0xFF4A35A8), onPrimaryContainer = Color(0xFFEDE6FF),
                    secondary = Color(0xFFFF8FB8), onSecondary = Color(0xFF4A0A24),
                    secondaryContainer = Color(0xFF6B1E45), onSecondaryContainer = Color(0xFFFFE0EC),
                    tertiary = Color(0xFFFFC35A), onTertiary = Color(0xFF3D2600),
                    tertiaryContainer = Color(0xFF5C3D00), onTertiaryContainer = Color(0xFFFFE8BF)
                ) else baseScheme.copy(
                    primary = Color(0xFF6D4AFF), onPrimary = Color.White,
                    primaryContainer = Color(0xFFE9E2FF), onPrimaryContainer = Color(0xFF22105C),
                    secondary = Color(0xFFE91E73), onSecondary = Color.White,
                    secondaryContainer = Color(0xFFFFE0EC), onSecondaryContainer = Color(0xFF4A0A24),
                    tertiary = Color(0xFFFF8F00), onTertiary = Color.White,
                    tertiaryContainer = Color(0xFFFFE8BF), onTertiaryContainer = Color(0xFF3D2600)
                )
            } else baseScheme
            vividBase.copy(
                background = calmNeutrals.background,
                onBackground = calmNeutrals.onBackground,
                surface = calmNeutrals.surface,
                onSurface = calmNeutrals.onSurface,
                surfaceVariant = calmNeutrals.surfaceVariant,
                onSurfaceVariant = calmNeutrals.onSurfaceVariant,
                surfaceTint = Color.Transparent,
                outline = calmNeutrals.outline,
                outlineVariant = calmNeutrals.outlineVariant,
                inverseSurface = calmNeutrals.inverseSurface,
                inverseOnSurface = calmNeutrals.inverseOnSurface,
                scrim = calmNeutrals.scrim,
                surfaceContainerLowest = calmNeutrals.surfaceContainerLowest,
                surfaceContainerLow = calmNeutrals.surfaceContainerLow,
                surfaceContainer = calmNeutrals.surfaceContainer,
                surfaceContainerHigh = calmNeutrals.surfaceContainerHigh,
                surfaceContainerHighest = calmNeutrals.surfaceContainerHighest
            )
        }
        if (amoled) resolved.amoled() else resolved
    }

    // تایپوگرافی: فونت، اندازه، فاصلهٔ خطوط و پررنگی از تنظیمات می‌آیند.
    val layoutDirection = if (controller.appLanguage == "en") LayoutDirection.Ltr else LayoutDirection.Rtl
    val textDirection = if (layoutDirection == LayoutDirection.Ltr) TextDirection.Ltr else TextDirection.Rtl
    val fontFamily = controller.customFontFamily
        ?: controller.selectedFontPreset.toFontFamily()
    val typography = remember(
        fontFamily, controller.fontScale, controller.lineSpacingScale,
        controller.fontWeightLevel, controller.fontRevision, textDirection
    ) {
        calmTypography(
            fontFamily = fontFamily,
            fontScale = controller.fontScale,
            lineSpacingScale = controller.lineSpacingScale,
            fontWeightLevel = controller.fontWeightLevel,
            textDirection = textDirection
        )
    }
    val baseDensity = androidx.compose.ui.platform.LocalDensity.current
    val responsiveDensity = remember(baseDensity) {
        androidx.compose.ui.unit.Density(
            density = baseDensity.density,
            // احترام به مقیاس فونت دسترس‌پذیری اندروید ۱۶ و ۱۷ تا ۱۳۵٪ بدون شکستن کنترل‌ها
            fontScale = baseDensity.fontScale.coerceIn(0.85f, 1.35f)
        )
    }
    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalCalmPrefs provides prefs,
        androidx.compose.ui.platform.LocalDensity provides responsiveDensity
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = remember(ui.cornerStyle) { calmShapes(ui.cornerStyle.factor) }
        ) {
            ProvideTextStyle(typography.bodyMedium) { content() }
        }
    }
}
