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
 * قلم وزیرمتن (Regular / Medium / Bold / Black)؛ از بازطراحی «معلم ۲۸» قلم پیش‌فرض برنامه است
 * (BuiltInFontPreset.DEFAULT) و متن عربی هم به‌طور پیش‌فرض همان قلم برنامه را می‌گیرد.
 */
val VazirmatnFontFamily: FontFamily = FontFamily(
    Font(R.font.vazirmatn, FontWeight.Light),
    Font(R.font.vazirmatn, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_medium, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_bold, FontWeight.ExtraBold),
    Font(R.font.vazirmatn_black, FontWeight.Black)   // m28: real Black weight, as in «معلم ۲۸» (big numbers)
)
val VazirmatnBoldFontFamily: FontFamily = FontFamily(
    Font(R.font.vazirmatn_medium, FontWeight.Normal),
    Font(R.font.vazirmatn_bold, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_bold, FontWeight.ExtraBold),
    Font(R.font.vazirmatn_bold, FontWeight.Black)
)

/**
 * قلم‌های فارسی برنامه. وزیرمتن پیش‌فرض است (مثل «معلم ۲۸»)؛ «فونت گوشی» (SYSTEM) قلم خود اندروید است؛ بقیه قلم‌های داخلی برنامه‌اند
 * (همه با مجوز آزاد OFL). مقدار ذخیره‌شدهٔ ناشناخته به پیش‌فرض (وزیرمتن) برمی‌گردد.
 * شناسهٔ منابع (res) برای جاهایی است که Typeface اندرویدی می‌خواهند (ویجت، PDF)؛ ۰ یعنی قلم گوشی.
 */
enum class BuiltInFontPreset(
    val persianTitle: String,
    val persianSubtitle: String,
    @param:FontRes val regularRes: Int = 0,
    @param:FontRes val mediumRes: Int = regularRes,
    @param:FontRes val boldRes: Int = regularRes
) {
    SYSTEM(persianTitle = "فونت گوشی", persianSubtitle = "قلم خود اندروید"),
    VAZIRMATN(persianTitle = "وزیرمتن", persianSubtitle = "پیش‌فرض؛ خوانا و مدرن (قلم «معلم ۲۸»)", regularRes = R.font.vazirmatn, mediumRes = R.font.vazirmatn_medium, boldRes = R.font.vazirmatn_bold),
    ESTEDAD(persianTitle = "استعداد", persianSubtitle = "گرد و نرم، برای متن بلند", regularRes = R.font.estedad, boldRes = R.font.estedad_bold),
    SHABNAM(persianTitle = "شبنم", persianSubtitle = "ساده و سبک", regularRes = R.font.shabnam, boldRes = R.font.shabnam_bold),
    NOON(persianTitle = "نون", persianSubtitle = "کتابی و رسمی", regularRes = R.font.noon);

    /** true = قلم خود گوشی (FontFamily.Default / Typeface.DEFAULT). */
    val isSystem: Boolean get() = regularRes == 0

    fun toFontFamily(forceBold: Boolean = false): FontFamily = when (this) {
        SYSTEM -> FontFamily.Default
        VAZIRMATN -> if (forceBold) VazirmatnBoldFontFamily else VazirmatnFontFamily
        ESTEDAD -> if (forceBold) EstedadBold else Estedad
        SHABNAM -> if (forceBold) ShabnamBold else Shabnam
        NOON -> Noon
    }

    companion object {
        /** m28 restyle (user decision 1405/10/09): the default is Vazirmatn, exactly like «معلم ۲۸». */
        val DEFAULT = VAZIRMATN
    }
}

private val Estedad = FontFamily(
    Font(R.font.estedad, FontWeight.Light), Font(R.font.estedad, FontWeight.Normal),
    Font(R.font.estedad, FontWeight.Medium), Font(R.font.estedad_bold, FontWeight.SemiBold),
    Font(R.font.estedad_bold, FontWeight.Bold), Font(R.font.estedad_bold, FontWeight.ExtraBold),
    Font(R.font.estedad_bold, FontWeight.Black)
)
private val EstedadBold = FontFamily(Font(R.font.estedad_bold, FontWeight.Normal), Font(R.font.estedad_bold, FontWeight.Bold))
private val Shabnam = FontFamily(
    Font(R.font.shabnam, FontWeight.Light), Font(R.font.shabnam, FontWeight.Normal),
    Font(R.font.shabnam, FontWeight.Medium), Font(R.font.shabnam_bold, FontWeight.SemiBold),
    Font(R.font.shabnam_bold, FontWeight.Bold), Font(R.font.shabnam_bold, FontWeight.ExtraBold),
    Font(R.font.shabnam_bold, FontWeight.Black)
)
private val ShabnamBold = FontFamily(Font(R.font.shabnam_bold, FontWeight.Normal), Font(R.font.shabnam_bold, FontWeight.Bold))
private val Noon = FontFamily(Font(R.font.noon, FontWeight.Normal))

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
