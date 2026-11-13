package com.example.ui.calm

import android.content.Context
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalAppThemeController

/*
 * طراحی آرام (Calm UI)
 * ---------------------
 * تم آرام با اتصال زنده به AppThemeController: حالت روشن/تیره، رنگ پویا و
 * پالت‌های رنگی، فونت انتخابی یا سفارشی، اندازه متن، فاصله خطوط، ضخامت نوشته و زبان.
 */

/** رنگ «درست» آرام برای بازخورد سؤال‌ها (فقط در لحظهٔ پاسخ). */
val CalmSuccess: Color @Composable get() =
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Color(0xFF8FD3A6) else Color(0xFF2E7D4F)

val CalmShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private fun buildCalmTypography(
    fontFamily: FontFamily,
    scale: Float,
    isBoldText: Boolean,
    fontWeightLevel: Int,
    lineSpacingScale: Float
): Typography {
    val effectiveScale = scale.coerceIn(0.80f, 1.35f)
    val lhScale = effectiveScale * lineSpacingScale.coerceIn(0.85f, 1.50f)
    val resolvedLevel = if (isBoldText && fontWeightLevel == 0) 2 else fontWeightLevel.coerceIn(0, 2)

    val headingWeight = when (resolvedLevel) {
        2 -> FontWeight.ExtraBold
        1 -> FontWeight.Bold
        else -> FontWeight.Bold
    }
    val titleWeight = when (resolvedLevel) {
        2 -> FontWeight.Bold
        1 -> FontWeight.SemiBold
        else -> FontWeight.Medium
    }
    val bodyWeight = when (resolvedLevel) {
        2 -> FontWeight.Bold
        1 -> FontWeight.Medium
        else -> FontWeight.Normal
    }
    val labelWeight = when (resolvedLevel) {
        2 -> FontWeight.Bold
        1 -> FontWeight.SemiBold
        else -> FontWeight.Medium
    }
    val synthesis = if (resolvedLevel == 2) FontSynthesis.Weight else FontSynthesis.None

    fun s(size: Int, line: Int, w: FontWeight) = TextStyle(
        fontFamily = fontFamily,
        fontSize = (size * effectiveScale).sp,
        lineHeight = (line * lhScale).sp,
        fontWeight = w,
        fontSynthesis = synthesis,
        fontFeatureSettings = "liga 1, rlig 1"
    )

    return Typography(
        displayLarge = s(44, 56, headingWeight),
        displayMedium = s(36, 48, headingWeight),
        displaySmall = s(30, 42, headingWeight),
        headlineLarge = s(28, 40, headingWeight),
        headlineMedium = s(24, 36, headingWeight),
        headlineSmall = s(21, 32, headingWeight),
        titleLarge = s(19, 30, headingWeight),
        titleMedium = s(16, 26, titleWeight),
        titleSmall = s(14, 22, titleWeight),
        bodyLarge = s(16, 28, bodyWeight),
        bodyMedium = s(14, 24, bodyWeight),
        bodySmall = s(12, 20, bodyWeight),
        labelLarge = s(14, 20, labelWeight),
        labelMedium = s(12, 18, labelWeight),
        labelSmall = s(11, 16, labelWeight)
    )
}

/** تنظیمات خود طراحی تازه (جدا از تنظیمات قدیمی؛ هیچ دادهٔ دیگری را تغییر نمی‌دهد). */
@Stable
class CalmPrefs(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("calm_ui_prefs", Context.MODE_PRIVATE)

    /** ضریب اندازهٔ متن درس: ۰٫۹ کوچک، ۱ معمولی، ۱٫۱۵ بزرگ. */
    var readingScale by mutableFloatStateOf(prefs.getFloat(KEY_READING_SCALE, 1f))
        private set

    /** نقطهٔ شروع مسیر: از دبستان (پیش‌فرض، برای شروع واقعاً از صفر)، متوسطه اول یا متوسطه دوم. */
    var startStage by mutableStateOf(
        PathStage.entries.firstOrNull { it.name == prefs.getString(KEY_START_STAGE, null) } ?: PathStage.ELEMENTARY
    )
        private set

    fun updateReadingScale(value: Float) {
        readingScale = value.coerceIn(0.85f, 1.3f)
        prefs.edit().putFloat(KEY_READING_SCALE, readingScale).apply()
    }

    fun updateStartStage(stage: PathStage) {
        startStage = stage
        prefs.edit().putString(KEY_START_STAGE, stage.name).apply()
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
 * در دسترس بماند و تمام تنظیمات ظاهری (پالت، داینامیک کالر، فونت، سایز، ضخامت و جهت) را اعمال کند.
 */
@Composable
fun CalmTheme(content: @Composable () -> Unit) {
    val controller = LocalAppThemeController.current
    val dark = controller.resolveIsDarkTheme(isSystemInDarkTheme())
    val context = LocalContext.current
    val prefs = remember { CalmPrefs(context) }

    val useDynamic = controller.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val selectedPalette = controller.selectedColorPalette
    val colorScheme = when {
        useDynamic -> if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> selectedPalette.toDarkColorScheme()
        else -> selectedPalette.toLightColorScheme()
    }

    val revision = controller.fontRevision
    val isBold = controller.isBoldTextEnabled
    val weightLevel = controller.fontWeightLevel
    val activeFontFamily = remember(
        controller.customFontFamily,
        controller.selectedFontPreset,
        isBold,
        weightLevel,
        revision
    ) {
        controller.customFontFamily ?: controller.selectedFontPreset.toFontFamily(forceBold = false)
    }

    val typography = remember(
        activeFontFamily,
        controller.selectedFontPreset,
        controller.customFontPath,
        controller.fontScale,
        controller.lineSpacingScale,
        isBold,
        weightLevel,
        revision
    ) {
        buildCalmTypography(
            fontFamily = activeFontFamily,
            scale = controller.fontScale,
            isBoldText = isBold,
            fontWeightLevel = weightLevel,
            lineSpacingScale = controller.lineSpacingScale
        )
    }

    val layoutDir = if (controller.appLanguage == "en") LayoutDirection.Ltr else LayoutDirection.Rtl

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDir,
        LocalCalmPrefs provides prefs
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = CalmShapes
        ) {
            ProvideTextStyle(typography.bodyMedium) { content() }
        }
    }
}
