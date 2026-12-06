package com.example.ui.calm.ds

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/*
 * ─────────────────────────────────────────────────────────────────────────────
 *  سیستم طراحی v7 («آرام») — از صفر
 * ─────────────────────────────────────────────────────────────────────────────
 *  • قلم: وزیرمتن برای همهٔ رابط کاربری؛ Scheherazade New فقط برای متن عربی.
 *  • رنگ: پنج پالت آرام و کم‌اشباع (روشن + تیره) و Material You (رنگ پویا).
 *    پس‌زمینه‌ها کمی گرم و کاغذی‌اند (نه سفید/مشکی خشک)، سطح‌ها با «پله‌های تُنال»
 *    از هم جدا می‌شوند نه با سایه و کادر تیره؛ رنگ تأکیدی فقط برای کار اصلی هر صفحه.
 *  • فاصله: شبکهٔ ۴dp. شکل: گوشه‌های نرم ۱۲/۱۶/۲۰/۲۸. ارتفاع: تقریباً تخت.
 *  • حرکت: گذارهای کوتاه با منحنی «تأکیدی» Material 3؛ همه با «کاهش حرکت» خاموش می‌شوند.
 */

/** فاصله‌ها (شبکهٔ ۴dp). */
object Space {
    val xxs = 2.dp
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 20.dp
    val xxl = 28.dp
    val xxxl = 40.dp
    /** حاشیهٔ افقی همهٔ صفحه‌ها. */
    val screen = 20.dp
    /** فاصلهٔ عمودی بین دو بخش. */
    val section = 28.dp
    /** فاصلهٔ بین کارت‌های پشت‌سرهم. */
    val stack = 10.dp
}

/** شعاع گوشه‌ها. */
object Radius {
    val xs = 8.dp
    val s = 12.dp
    val m = 16.dp
    val l = 20.dp
    val xl = 28.dp
}

/** ارتفاع (سایه) — طراحی تقریباً تخت است. */
object Elevation {
    val none = 0.dp
    val low = 1.dp
    val mid = 3.dp
    val nav = 6.dp
    /** کارت برجسته (سایهٔ دولایهٔ نرم در روز). */
    val card = 6.dp
    /** قاب قهرمانی صفحه. */
    val hero = 16.dp
}

/*
 * مقیاس حروف فارسی (Graphics Pro): اندازه / ارتفاع خط به sp.
 * خط فارسی (وزیرمتن) نقطه‌ها و کشیده‌های بلند دارد؛ پس ارتفاع خط متن بدنه حدود ۱٫۷۵–۱٫۸ برابر
 * اندازه است و سرتیترها ۱٫۳۵–۱٫۴. مقیاس با پلهٔ تقریباً ۱٫۱۵ (Minor Third) بالا می‌رود.
 * calmTypography (CalmTheme.kt) همهٔ سبک‌ها را از همین جدول می‌سازد.
 */
object TypeScale {
    data class Step(val size: Int, val line: Int)
    val displayLarge = Step(40, 54)
    val displayMedium = Step(34, 46)
    val displaySmall = Step(28, 39)
    val headlineLarge = Step(26, 37)
    val headlineMedium = Step(22, 32)
    val headlineSmall = Step(19, 28)
    val titleLarge = Step(18, 27)
    val titleMedium = Step(15, 23)
    val titleSmall = Step(13, 20)
    val bodyLarge = Step(16, 29)
    val bodyMedium = Step(14, 24)
    val bodySmall = Step(12, 20)
    val labelLarge = Step(13, 19)
    val labelMedium = Step(12, 17)
    val labelSmall = Step(11, 15)
}

/** گرادیان‌ها و شفافیت‌های مشترک (فقط تزئینی؛ همه از رنگ‌های تم ساخته می‌شوند). */
object Tint {
    /** شفافیت نوار برجستهٔ بالای کارت در حالت تیره (نور لبه). */
    const val edgeLightDark = 0.10f
    const val edgeLightDarkEnd = 0.015f
    /** شفافیت هالهٔ رنگی پشت نمودارها. */
    const val chartGlow = 0.18f
    /** شفافیت خط شبکهٔ نمودار. */
    const val chartGrid = 0.35f
}

/** حرکت: مدت‌ها و منحنی‌های استاندارد. */
object Motion {
    const val SHORT = 160
    const val MEDIUM = 260
    const val LONG = 380

    /** منحنی تأکیدی کاهنده (ورود). */
    val Emphasized = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    /** منحنی استاندارد (حرکت داخل صفحه). */
    val Standard = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    /** منحنی خروج. */
    val Exit = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

    fun <T> enter() = tween<T>(MEDIUM, easing = Emphasized)
    fun <T> exit() = tween<T>(SHORT, easing = Exit)
    fun <T> gentleSpring() = spring<T>(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow)
}

/**
 * پالت‌های آرام. هر پالت یک نسخهٔ روشن و یک نسخهٔ تیره دارد؛ رنگ‌ها کم‌اشباع و نرم‌اند
 * تا مطالعهٔ طولانی چشم را خسته نکند.
 */
enum class CalmPalette(val title: String, val swatch: Color) {
    SAGE("مریمی", Color(0xFF4F7A68)),
    OCEAN("آبی آرام", Color(0xFF3F6E95)),
    LAVENDER("اسطوخودوس", Color(0xFF6B62A8)),
    SAND("شنی گرم", Color(0xFF9A6B3F)),
    ROSE("گلبهی", Color(0xFFA35866));

    fun scheme(dark: Boolean): ColorScheme = if (dark) darkScheme() else lightScheme()

    private fun lightScheme(): ColorScheme = when (this) {
        SAGE -> light(
            primary = 0xFF3F6E5B, primaryContainer = 0xFFD3EADF, onPrimaryContainer = 0xFF0F2A1F,
            secondary = 0xFF5C6F86, secondaryContainer = 0xFFDDE6F1,
            tertiary = 0xFFA0703A, tertiaryContainer = 0xFFF6E3CB,
            bg = 0xFFF6F5F1, tint = 0xFF3F6E5B
        )
        OCEAN -> light(
            primary = 0xFF33628A, primaryContainer = 0xFFD5E5F4, onPrimaryContainer = 0xFF0B2236,
            secondary = 0xFF4E7A70, secondaryContainer = 0xFFD7EBE5,
            tertiary = 0xFF9A6A3E, tertiaryContainer = 0xFFF4E2CF,
            bg = 0xFFF4F6F8, tint = 0xFF33628A
        )
        LAVENDER -> light(
            primary = 0xFF5D559B, primaryContainer = 0xFFE3E0F6, onPrimaryContainer = 0xFF1C1745,
            secondary = 0xFF6E6380, secondaryContainer = 0xFFEBE3F2,
            tertiary = 0xFF9C5D6E, tertiaryContainer = 0xFFF6DEE4,
            bg = 0xFFF7F5F9, tint = 0xFF5D559B
        )
        SAND -> light(
            primary = 0xFF85592F, primaryContainer = 0xFFF4E0CB, onPrimaryContainer = 0xFF2D1A07,
            secondary = 0xFF5F6F5A, secondaryContainer = 0xFFE2EBDC,
            tertiary = 0xFF4D6F86, tertiaryContainer = 0xFFDAE7F0,
            bg = 0xFFF8F4EE, tint = 0xFF85592F
        )
        ROSE -> light(
            primary = 0xFF934B5A, primaryContainer = 0xFFF6DCE1, onPrimaryContainer = 0xFF33121A,
            secondary = 0xFF6F6276, secondaryContainer = 0xFFEDE3F0,
            tertiary = 0xFF52745F, tertiaryContainer = 0xFFDCEDE2,
            bg = 0xFFF9F5F5, tint = 0xFF934B5A
        )
    }

    private fun darkScheme(): ColorScheme = when (this) {
        SAGE -> dark(
            primary = 0xFF9DD3BC, onPrimary = 0xFF0C2B20, primaryContainer = 0xFF2A4A3D,
            secondary = 0xFFB3C6DD, secondaryContainer = 0xFF34445A,
            tertiary = 0xFFE7C08E, tertiaryContainer = 0xFF4E3A22,
            bg = 0xFF111614, tint = 0xFF9DD3BC
        )
        OCEAN -> dark(
            primary = 0xFFA3C9EC, onPrimary = 0xFF0A2840, primaryContainer = 0xFF22425E,
            secondary = 0xFFA9D1C5, secondaryContainer = 0xFF2C4A43,
            tertiary = 0xFFE5C19B, tertiaryContainer = 0xFF4C3824,
            bg = 0xFF0F1418, tint = 0xFFA3C9EC
        )
        LAVENDER -> dark(
            primary = 0xFFC6C0F2, onPrimary = 0xFF262058, primaryContainer = 0xFF3D3670,
            secondary = 0xFFD1C3DE, secondaryContainer = 0xFF463C54,
            tertiary = 0xFFEFB5C3, tertiaryContainer = 0xFF5A3440,
            bg = 0xFF131219, tint = 0xFFC6C0F2
        )
        SAND -> dark(
            primary = 0xFFEBC199, onPrimary = 0xFF3A2410, primaryContainer = 0xFF55391E,
            secondary = 0xFFC2D2B9, secondaryContainer = 0xFF3A4636,
            tertiary = 0xFFAFCBE0, tertiaryContainer = 0xFF2F4656,
            bg = 0xFF16130F, tint = 0xFFEBC199
        )
        ROSE -> dark(
            primary = 0xFFF0B3BF, onPrimary = 0xFF46161F, primaryContainer = 0xFF63303B,
            secondary = 0xFFD5C5DA, secondaryContainer = 0xFF483D4E,
            tertiary = 0xFFAFD3BB, tertiaryContainer = 0xFF2F4A39,
            bg = 0xFF171213, tint = 0xFFF0B3BF
        )
    }

    companion object {
        fun fromName(name: String?): CalmPalette = entries.firstOrNull { it.name == name } ?: SAGE
    }
}

private fun c(v: Long) = Color(v)

/** ترکیب دو رنگ (برای ساخت پله‌های تُنال سطح‌ها از رنگ زمینه و رنگ اصلی). */
private fun mix(a: Long, b: Long, t: Float): Color = androidx.compose.ui.graphics.lerp(c(a), c(b), t)

private fun light(
    primary: Long, primaryContainer: Long, onPrimaryContainer: Long,
    secondary: Long, secondaryContainer: Long,
    tertiary: Long, tertiaryContainer: Long,
    bg: Long, tint: Long
): ColorScheme = lightColorScheme(
    primary = c(primary),
    onPrimary = Color.White,
    primaryContainer = c(primaryContainer),
    onPrimaryContainer = c(onPrimaryContainer),
    secondary = c(secondary),
    onSecondary = Color.White,
    secondaryContainer = c(secondaryContainer),
    onSecondaryContainer = mix(secondary, 0xFF000000, 0.6f),
    tertiary = c(tertiary),
    onTertiary = Color.White,
    tertiaryContainer = c(tertiaryContainer),
    onTertiaryContainer = mix(tertiary, 0xFF000000, 0.6f),
    background = c(bg),
    onBackground = Color(0xFF1C1F1E),
    surface = mix(bg, 0xFFFFFFFF, 0.7f),
    onSurface = Color(0xFF1C1F1E),
    surfaceVariant = mix(bg, tint, 0.08f),
    onSurfaceVariant = Color(0xFF545A57), // Graphics Pro: کنتراست بهتر متن ثانویه
    surfaceTint = Color.Transparent,
    outline = Color(0xFF8D9390),
    outlineVariant = mix(bg, 0xFF000000, 0.09f),
    error = Color(0xFFB3423A),
    onError = Color.White,
    errorContainer = Color(0xFFF8DEDA),
    onErrorContainer = Color(0xFF410E0B),
    inverseSurface = Color(0xFF2E3230),
    inverseOnSurface = Color(0xFFF0F1EF),
    inversePrimary = mix(primary, 0xFFFFFFFF, 0.55f),
    scrim = Color.Black,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = mix(bg, 0xFFFFFFFF, 0.5f),
    surfaceContainer = mix(bg, tint, 0.035f),
    surfaceContainerHigh = mix(bg, tint, 0.06f),
    surfaceContainerHighest = mix(bg, tint, 0.09f)
)

private fun dark(
    primary: Long, onPrimary: Long, primaryContainer: Long,
    secondary: Long, secondaryContainer: Long,
    tertiary: Long, tertiaryContainer: Long,
    bg: Long, tint: Long
): ColorScheme = darkColorScheme(
    primary = c(primary),
    onPrimary = c(onPrimary),
    primaryContainer = c(primaryContainer),
    onPrimaryContainer = mix(primary, 0xFFFFFFFF, 0.6f),
    secondary = c(secondary),
    onSecondary = mix(secondary, 0xFF000000, 0.75f),
    secondaryContainer = c(secondaryContainer),
    onSecondaryContainer = mix(secondary, 0xFFFFFFFF, 0.6f),
    tertiary = c(tertiary),
    onTertiary = mix(tertiary, 0xFF000000, 0.75f),
    tertiaryContainer = c(tertiaryContainer),
    onTertiaryContainer = mix(tertiary, 0xFFFFFFFF, 0.6f),
    background = c(bg),
    onBackground = Color(0xFFE4E6E4),
    surface = mix(bg, tint, 0.05f),
    onSurface = Color(0xFFE4E6E4),
    surfaceVariant = mix(bg, tint, 0.12f),
    onSurfaceVariant = Color(0xFFB3B9B6), // Graphics Pro: کنتراست بهتر متن ثانویه روی سطح تیره
    surfaceTint = Color.Transparent,
    outline = Color(0xFF757B78),
    outlineVariant = mix(bg, 0xFFFFFFFF, 0.12f),
    error = Color(0xFFF2A79F),
    onError = Color(0xFF5A1712),
    errorContainer = Color(0xFF6E2A23),
    onErrorContainer = Color(0xFFF8DEDA),
    inverseSurface = Color(0xFFE4E6E4),
    inverseOnSurface = Color(0xFF2E3230),
    inversePrimary = mix(primary, 0xFF000000, 0.45f),
    scrim = Color.Black,
    surfaceContainerLowest = mix(bg, 0xFF000000, 0.35f),
    surfaceContainerLow = mix(bg, tint, 0.03f),
    surfaceContainer = mix(bg, tint, 0.06f),
    surfaceContainerHigh = mix(bg, tint, 0.09f),
    surfaceContainerHighest = mix(bg, tint, 0.13f)
)

/** نسخهٔ مشکی خالص (AMOLED). */
fun ColorScheme.amoledBlack(): ColorScheme = copy(
    background = Color.Black,
    surface = Color(0xFF0A0A0B),
    surfaceVariant = Color(0xFF1E1F21),
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF060607),
    surfaceContainer = Color(0xFF0E0F10),
    surfaceContainerHigh = Color(0xFF161719),
    surfaceContainerHighest = Color(0xFF1F2022),
    outlineVariant = Color(0xFF2A2B2E)
)
