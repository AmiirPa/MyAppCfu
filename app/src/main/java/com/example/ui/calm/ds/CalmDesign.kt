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
    /** کارت‌های روز: سایهٔ دولایهٔ نرم (فقط حالت روشن). */
    val card = 6.dp
    /** دکمهٔ اصلی: هالهٔ رنگی ملایم زیر دکمه. */
    val button = 8.dp
    val nav = 6.dp
}

/** Graphics Pro: شفافیت‌های مشترک نمودارها (فقط تزئینی؛ از رنگ‌های تم ساخته می‌شوند). */
object Tint {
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
    /** فنر کمی کشسان برای نشانگرها و بازخورد لمس (بدون لرزش اضافه). */
    fun <T> snappySpring() = spring<T>(dampingRatio = 0.78f, stiffness = 420f)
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
    onSurfaceVariant = Color(0xFF5A605D),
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
    onSurfaceVariant = Color(0xFFB1B7B4),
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
    // ui-beauty: پله‌های تُنال کمی بازتر تا کارت‌ها در شب لایه‌لایه و خوانا از زمینه جدا شوند.
    surfaceContainerLow = mix(bg, tint, 0.04f),
    surfaceContainer = mix(bg, tint, 0.07f),
    surfaceContainerHigh = mix(bg, tint, 0.105f),
    surfaceContainerHighest = mix(bg, tint, 0.15f)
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

/**
 * پالت «مینیمال گرم» (ui-warm): هنوز ساده و تمیز، اما زنده و دوستانه.
 *  • زمینهٔ روشن کاغذی گرم (#F7F5F0)، سطح‌ها سفید با خط مویی گرم و نرم، متن خاکستری‌سبز تیرهٔ نرم (نه مشکی).
 *  • حالت تیره مشکی نیست: زغالی‌سبز عمیق (#151C19) با سطح‌های #1D2622 و متن #E6ECE8.
 *  • رنگ تأکیدی از پالت انتخابی کاربر (مریمی/آبی آرام/اسطوخودوس/شنی/گلبهی) — همان خانوادهٔ رنگ برند کلاسیک؛
 *    ظرف‌ها (primaryContainer و …) همان رنگ با شفافیت کم روی زمینه‌اند.
 */
object MinimalScheme {
    /** پیش‌فرض‌ها (پالت مریمی) برای سازگاری با کدهای قدیمی. */
    val light: ColorScheme get() = light(CalmPalette.SAGE)
    val dark: ColorScheme get() = dark(CalmPalette.SAGE)

    private val PaperBg = Color(0xFFF7F5F0)
    private val InkLight = Color(0xFF1F2B26)
    private val InkLightSoft = Color(0xFF5B6862)
    private val NightBg = Color(0xFF151C19)
    private val NightSurface = Color(0xFF1D2622)
    private val InkDark = Color(0xFFE6ECE8)
    private val InkDarkSoft = Color(0xFFA9B6B0)

    private fun m(a: Color, b: Color, t: Float): Color = androidx.compose.ui.graphics.lerp(a, b, t)

    /** رنگ‌های پایهٔ هر پالت (روشن/تیره) — همان خانوادهٔ پالت‌های کلاسیک. */
    private data class Accents(val primary: Color, val secondary: Color, val tertiary: Color)

    private fun accentsLight(p: CalmPalette): Accents = when (p) {
        CalmPalette.SAGE -> Accents(Color(0xFF3F6E5B), Color(0xFF5C6F86), Color(0xFFA0703A))
        CalmPalette.OCEAN -> Accents(Color(0xFF33628A), Color(0xFF4E7A70), Color(0xFF9A6A3E))
        CalmPalette.LAVENDER -> Accents(Color(0xFF5D559B), Color(0xFF6E6380), Color(0xFF9C5D6E))
        CalmPalette.SAND -> Accents(Color(0xFF85592F), Color(0xFF5F6F5A), Color(0xFF4D6F86))
        CalmPalette.ROSE -> Accents(Color(0xFF934B5A), Color(0xFF6F6276), Color(0xFF52745F))
    }

    private fun accentsDark(p: CalmPalette): Accents = when (p) {
        CalmPalette.SAGE -> Accents(Color(0xFF9DD3BC), Color(0xFFB3C6DD), Color(0xFFE7C08E))
        CalmPalette.OCEAN -> Accents(Color(0xFFA3C9EC), Color(0xFFA9D1C5), Color(0xFFE5C19B))
        CalmPalette.LAVENDER -> Accents(Color(0xFFC6C0F2), Color(0xFFD1C3DE), Color(0xFFEFB5C3))
        CalmPalette.SAND -> Accents(Color(0xFFEBC199), Color(0xFFC2D2B9), Color(0xFFAFCBE0))
        CalmPalette.ROSE -> Accents(Color(0xFFF0B3BF), Color(0xFFD5C5DA), Color(0xFFAFD3BB))
    }

    fun light(palette: CalmPalette): ColorScheme {
        val a = accentsLight(palette)
        val bg = if (palette == CalmPalette.SAGE) PaperBg else m(PaperBg, a.primary, 0.025f)
        return lightColorScheme(
            primary = a.primary,
            onPrimary = Color.White,
            primaryContainer = m(Color.White, a.primary, 0.13f),
            onPrimaryContainer = m(a.primary, Color.Black, 0.45f),
            secondary = a.secondary,
            onSecondary = Color.White,
            secondaryContainer = m(Color.White, a.secondary, 0.13f),
            onSecondaryContainer = m(a.secondary, Color.Black, 0.5f),
            tertiary = a.tertiary,
            onTertiary = Color.White,
            tertiaryContainer = m(Color.White, a.tertiary, 0.14f),
            onTertiaryContainer = m(a.tertiary, Color.Black, 0.5f),
            background = bg,
            onBackground = InkLight,
            surface = Color.White,
            onSurface = InkLight,
            surfaceVariant = m(bg, a.primary, 0.07f),
            onSurfaceVariant = InkLightSoft,
            surfaceTint = Color.Transparent,
            outline = Color(0xFF98A09A),
            outlineVariant = m(Color(0xFFE9E5DC), a.primary, 0.05f),
            error = Color(0xFFB3423A),
            onError = Color.White,
            errorContainer = Color(0xFFF8E4E0),
            onErrorContainer = Color(0xFF4A120D),
            inverseSurface = Color(0xFF2B3430),
            inverseOnSurface = Color(0xFFEFF2EF),
            inversePrimary = m(a.primary, Color.White, 0.55f),
            scrim = Color.Black,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = m(Color.White, bg, 0.5f),
            surfaceContainer = m(bg, a.primary, 0.035f),
            surfaceContainerHigh = m(bg, a.primary, 0.06f),
            surfaceContainerHighest = m(bg, a.primary, 0.09f)
        )
    }

    fun dark(palette: CalmPalette): ColorScheme {
        val a = accentsDark(palette)
        val bg = if (palette == CalmPalette.SAGE) NightBg else m(m(NightBg, Color(0xFF17191C), 0.6f), a.primary, 0.035f)
        val surface = if (palette == CalmPalette.SAGE) NightSurface else m(bg, a.primary, 0.06f).let { m(it, Color.White, 0.025f) }
        return darkColorScheme(
            primary = a.primary,
            onPrimary = m(a.primary, Color.Black, 0.78f),
            primaryContainer = m(surface, a.primary, 0.2f),
            onPrimaryContainer = m(a.primary, Color.White, 0.55f),
            secondary = a.secondary,
            onSecondary = m(a.secondary, Color.Black, 0.78f),
            secondaryContainer = m(surface, a.secondary, 0.18f),
            onSecondaryContainer = m(a.secondary, Color.White, 0.55f),
            tertiary = a.tertiary,
            onTertiary = m(a.tertiary, Color.Black, 0.78f),
            tertiaryContainer = m(surface, a.tertiary, 0.18f),
            onTertiaryContainer = m(a.tertiary, Color.White, 0.55f),
            background = bg,
            onBackground = InkDark,
            surface = surface,
            onSurface = InkDark,
            surfaceVariant = m(surface, a.primary, 0.08f),
            onSurfaceVariant = InkDarkSoft,
            surfaceTint = Color.Transparent,
            outline = Color(0xFF6F7C76),
            outlineVariant = m(surface, Color.White, 0.07f),
            error = Color(0xFFF2A79F),
            onError = Color(0xFF5A1712),
            errorContainer = Color(0xFF5A2621),
            onErrorContainer = Color(0xFFF8DEDA),
            inverseSurface = InkDark,
            inverseOnSurface = Color(0xFF26302B),
            inversePrimary = m(a.primary, Color.Black, 0.45f),
            scrim = Color.Black,
            surfaceContainerLowest = m(bg, Color.Black, 0.25f),
            surfaceContainerLow = m(bg, surface, 0.6f),
            surfaceContainer = surface,
            surfaceContainerHigh = m(surface, a.primary, 0.05f).let { m(it, Color.White, 0.03f) },
            surfaceContainerHighest = m(surface, a.primary, 0.08f).let { m(it, Color.White, 0.05f) }
        )
    }
}

/**
 * توکن‌های مشترک سبک «مینیمال گرم» (docs/ui-dual-style-plan.md §۲). همهٔ مسیرهای «*Minimal» از این‌ها استفاده کنند.
 */
object MinimalTokens {
    /** گوشه‌ها: ۸/۱۲/۱۶/۱۸/۲۰ — نرم و دوستانه. */
    val radiusXs = 8.dp
    val radiusS = 12.dp
    val radiusM = 16.dp
    val radiusL = 18.dp
    val radiusXl = 20.dp
    /** ضخامت خط مویی کارت‌ها و جداکننده‌ها. */
    val hairline = 1.dp
    /** سایهٔ بسیار نرم کارت‌ها (فقط روشن). */
    val cardElevation = 1.dp
    /** حاشیهٔ افقی صفحه. */
    val screenPadding = 20.dp
    /** فاصلهٔ بالای سرتیتر هر بخش. */
    val sectionTop = 32.dp
    /** فاصلهٔ زیر سرتیتر بخش. */
    val sectionBottom = 10.dp
    /** پدینگ داخلی کارت. */
    val cardPadding = 16.dp
    /** حداقل ارتفاع ردیف‌های لمسی. */
    val rowMinHeight = 56.dp
    /** اندازهٔ آیکون خطی ردیف‌ها. */
    val iconSize = 22.dp
    /** ارتفاع دکمه‌ها. */
    val buttonHeight = 48.dp
    /** ضخامت نوار پیشرفت. */
    val progressHeight = 5.dp
    /** شفافیت زمینهٔ کاشی‌ها/تراشه‌های رنگی ملایم. */
    const val tintAlpha = 0.13f
    const val tintAlphaDark = 0.20f

    fun shapes(): androidx.compose.material3.Shapes = androidx.compose.material3.Shapes(
        extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(radiusXs),
        small = androidx.compose.foundation.shape.RoundedCornerShape(radiusS),
        medium = androidx.compose.foundation.shape.RoundedCornerShape(radiusM),
        large = androidx.compose.foundation.shape.RoundedCornerShape(radiusL),
        extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(radiusXl)
    )
}
