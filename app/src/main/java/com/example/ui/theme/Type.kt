package com.example.ui.theme

import androidx.annotation.FontRes
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import com.example.R

internal fun createCompleteFontFamily(
    @FontRes regularRes: Int,
    @FontRes boldRes: Int = regularRes,
    @FontRes mediumRes: Int = regularRes,
    @FontRes lightRes: Int = regularRes,
    @FontRes blackRes: Int = boldRes,
    forceBold: Boolean = false
): FontFamily {
    val lightFont = if (forceBold) boldRes else lightRes
    val normalFont = if (forceBold) boldRes else regularRes
    val mediumFont = if (forceBold) boldRes else mediumRes
    val semiBoldFont = if (forceBold) boldRes else if (mediumRes != regularRes) mediumRes else boldRes
    val heavyOrBold = boldRes
    return FontFamily(
        Font(lightFont, FontWeight.Thin),
        Font(lightFont, FontWeight.ExtraLight),
        Font(lightFont, FontWeight.Light),
        Font(normalFont, FontWeight.Normal),
        Font(mediumFont, FontWeight.Medium),
        Font(semiBoldFont, FontWeight.SemiBold),
        Font(heavyOrBold, FontWeight.Bold),
        Font(heavyOrBold, FontWeight.ExtraBold),
        Font(blackRes, FontWeight.Black)
    )
}

private fun createDualFontFamily(
    @FontRes regularRes: Int,
    @FontRes boldRes: Int = regularRes,
    @FontRes mediumRes: Int = regularRes,
    @FontRes lightRes: Int = regularRes,
    @FontRes blackRes: Int = boldRes,
    forceBold: Boolean = false
): FontFamily = createCompleteFontFamily(
    regularRes = regularRes,
    boldRes = boldRes,
    mediumRes = mediumRes,
    lightRes = lightRes,
    blackRes = blackRes,
    forceBold = forceBold
)

/*
 * v7-ui: قلم رابط کاربری فقط «وزیرمتن» (Regular / Medium / Bold). همهٔ قلم‌های دیگر حذف شدند
 * (حدود ۴٫۸ مگابایت کم‌تر در APK). متن عربی با Scheherazade New (ReadingDecorations.ArabicNaskh) نمایش داده می‌شود.
 */
val VazirmatnFontFamily: FontFamily = FontFamily(
    Font(R.font.vazirmatn, FontWeight.Light),
    Font(R.font.vazirmatn, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_medium, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_bold, FontWeight.ExtraBold),
    Font(R.font.vazirmatn_bold, FontWeight.Black)
)
val VazirmatnBoldFontFamily: FontFamily = FontFamily(
    Font(R.font.vazirmatn_medium, FontWeight.Normal),
    Font(R.font.vazirmatn_bold, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_bold, FontWeight.ExtraBold),
    Font(R.font.vazirmatn_bold, FontWeight.Black)
)

/** فقط یک قلم: وزیرمتن. مقدارهای ذخیره‌شدهٔ قدیمی (IRANSANSX و …) هنگام خواندن به VAZIRMATN برمی‌گردند. */
enum class BuiltInFontPreset(
    val persianTitle: String,
    val persianSubtitle: String
) {
    VAZIRMATN(
        persianTitle = "وزیرمتن (Vazirmatn)",
        persianSubtitle = "قلم رابط کاربری؛ خوانا، مدرن و کامل"
    );

    fun toFontFamily(forceBold: Boolean = false): FontFamily =
        if (forceBold) VazirmatnBoldFontFamily else VazirmatnFontFamily
}

private val fontFamilyCache = java.util.concurrent.ConcurrentHashMap<String, FontFamily>()

/**
 * Smart, uniform, standard typography scale where titles, subtitles, body texts, and labels
 * have balanced, harmonious proportions (no oversized or tiny texts).
 * Font weight (Normal / Medium / Bold) is 100% independent of font size and line height.
 */
fun buildAppTypography(
    bodyFontFamily: FontFamily = FontFamily.Default,
    headlineFontFamily: FontFamily = FontFamily.Default,
    scale: Float = 1.0f,
    isBoldText: Boolean = false,
    fontWeightLevel: Int = if (isBoldText) 2 else 0,
    lineSpacingScale: Float = 1.0f,
    textDirection: TextDirection = TextDirection.Rtl
): Typography {
    // CRITICAL: Font weight must NEVER alter fontSize or lineHeight!
    val effectiveScale = scale
    val lhScale = effectiveScale * lineSpacingScale.coerceIn(0.85f, 1.50f)
    val resolvedLevel = if (isBoldText && fontWeightLevel == 0) 2 else fontWeightLevel.coerceIn(0, 2)

    val displayWeight = when (resolvedLevel) {
        2 -> FontWeight.Bold
        1 -> FontWeight.SemiBold
        else -> FontWeight.Medium
    }
    val headlineWeight = when (resolvedLevel) {
        2 -> FontWeight.Bold
        1 -> FontWeight.SemiBold
        else -> FontWeight.Medium
    }
    val titleWeight = when (resolvedLevel) {
        2 -> FontWeight.Bold
        1 -> FontWeight.Medium
        else -> FontWeight.Normal
    }
    val bodyWeight = when (resolvedLevel) {
        2 -> FontWeight.Bold
        1 -> FontWeight.Medium
        else -> FontWeight.Normal
    }
    val labelWeight = when (resolvedLevel) {
        2 -> FontWeight.Bold
        1 -> FontWeight.Medium
        else -> FontWeight.Normal
    }

    val defaultFeatureSettings = "liga 1, rlig 1"
    val defaultLetterSpacing = androidx.compose.ui.unit.TextUnit.Unspecified
    val activeSynthesis = if (resolvedLevel == 2) FontSynthesis.Weight else FontSynthesis.None

    return Typography(
        displayLarge = TextStyle(
            fontFamily = headlineFontFamily,
            fontWeight = displayWeight,
            fontSynthesis = activeSynthesis,
            fontSize = (17.5f * effectiveScale).sp,
            lineHeight = (26f * lhScale).sp,
            letterSpacing = defaultLetterSpacing,
            fontFeatureSettings = defaultFeatureSettings,
            textDirection = textDirection
        ),
        displayMedium = TextStyle(
            fontFamily = headlineFontFamily,
            fontWeight = displayWeight,
            fontSynthesis = activeSynthesis,
            fontSize = (16.5f * effectiveScale).sp,
            lineHeight = (24.5f * lhScale).sp,
            letterSpacing = defaultLetterSpacing,
            fontFeatureSettings = defaultFeatureSettings,
            textDirection = textDirection
        ),
        displaySmall = TextStyle(
            fontFamily = headlineFontFamily,
            fontWeight = displayWeight,
            fontSynthesis = activeSynthesis,
            fontSize = (15.5f * effectiveScale).sp,
            lineHeight = (23.5f * lhScale).sp,
            letterSpacing = defaultLetterSpacing,
            fontFeatureSettings = defaultFeatureSettings,
            textDirection = textDirection
        ),
        headlineLarge = TextStyle(
            fontFamily = headlineFontFamily,
            fontWeight = headlineWeight,
            fontSynthesis = activeSynthesis,
            fontSize = (15.0f * effectiveScale).sp,
            lineHeight = (23f * lhScale).sp,
            letterSpacing = defaultLetterSpacing,
            fontFeatureSettings = defaultFeatureSettings,
            textDirection = textDirection
        ),
        headlineMedium = TextStyle(
            fontFamily = headlineFontFamily,
            fontWeight = headlineWeight,
            fontSynthesis = activeSynthesis,
            fontSize = (14.4f * effectiveScale).sp,
            lineHeight = (22f * lhScale).sp,
            letterSpacing = defaultLetterSpacing,
            fontFeatureSettings = defaultFeatureSettings,
            textDirection = textDirection
        ),
        headlineSmall = TextStyle(
            fontFamily = headlineFontFamily,
            fontWeight = headlineWeight,
            fontSynthesis = activeSynthesis,
            fontSize = (13.8f * effectiveScale).sp,
            lineHeight = (21.5f * lhScale).sp,
            letterSpacing = defaultLetterSpacing,
            fontFeatureSettings = defaultFeatureSettings,
            textDirection = textDirection
        ),
        titleLarge = TextStyle(
            fontFamily = headlineFontFamily,
            fontWeight = headlineWeight,
            fontSynthesis = activeSynthesis,
            fontSize = (15.2f * effectiveScale).sp,
            lineHeight = (25f * lhScale).sp,
            letterSpacing = defaultLetterSpacing,
            fontFeatureSettings = defaultFeatureSettings,
            textDirection = textDirection
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = titleWeight,
            fontSynthesis = activeSynthesis,
            fontSize = (14.2f * effectiveScale).sp,
            lineHeight = (23.5f * lhScale).sp,
            letterSpacing = defaultLetterSpacing,
            fontFeatureSettings = defaultFeatureSettings,
            textDirection = textDirection
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = titleWeight,
            fontSynthesis = activeSynthesis,
            fontSize = (13.4f * effectiveScale).sp,
            lineHeight = (22f * lhScale).sp,
            letterSpacing = defaultLetterSpacing,
            fontFeatureSettings = defaultFeatureSettings,
            textDirection = textDirection
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = bodyWeight,
            fontSynthesis = activeSynthesis,
            fontSize = (14.2f * effectiveScale).sp,
            lineHeight = (26f * lhScale).sp,
            letterSpacing = defaultLetterSpacing,
            fontFeatureSettings = defaultFeatureSettings,
            textDirection = textDirection
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = bodyWeight,
            fontSynthesis = activeSynthesis,
            fontSize = (13.2f * effectiveScale).sp,
            lineHeight = (24f * lhScale).sp,
            letterSpacing = defaultLetterSpacing,
            fontFeatureSettings = defaultFeatureSettings,
            textDirection = textDirection
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = bodyWeight,
            fontSynthesis = activeSynthesis,
            fontSize = (12.2f * effectiveScale).sp,
            lineHeight = (21.5f * lhScale).sp,
            letterSpacing = defaultLetterSpacing,
            fontFeatureSettings = defaultFeatureSettings,
            textDirection = textDirection
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = labelWeight,
            fontSynthesis = activeSynthesis,
            fontSize = (12.0f * effectiveScale).sp,
            lineHeight = (18.5f * lhScale).sp,
            letterSpacing = defaultLetterSpacing,
            fontFeatureSettings = defaultFeatureSettings,
            textDirection = textDirection
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = labelWeight,
            fontSynthesis = activeSynthesis,
            fontSize = (11.4f * effectiveScale).sp,
            lineHeight = (17.5f * lhScale).sp,
            letterSpacing = defaultLetterSpacing,
            fontFeatureSettings = defaultFeatureSettings,
            textDirection = textDirection
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = labelWeight,
            fontSynthesis = activeSynthesis,
            fontSize = (10.8f * effectiveScale).sp,
            lineHeight = (16.5f * lhScale).sp,
            letterSpacing = defaultLetterSpacing,
            fontFeatureSettings = defaultFeatureSettings,
            textDirection = textDirection
        )
    )
}

val Typography = buildAppTypography()
