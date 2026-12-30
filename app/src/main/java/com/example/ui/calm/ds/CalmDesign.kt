package com.example.ui.calm.ds

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * سیستم طراحی مینیمال و تمیز Material 3:
 *  • پس‌زمینهٔ روشن کاغذی و آرام (#FAF9F6)، کارت‌های سفید با خط مویی ظریف (#E5E2DC) و بدون سایه.
 *  • در حالت شب: سرمه‌ای/خاکستریِ تیرهٔ چشم‌نواز و نسخهٔ مشکی خالص AMOLED.
 *  • بدون گرافیک سنگین، شیدرها، هاله‌های نئونی یا انیمیشن‌های تزئینی مداوم.
 */

/**
 * «حالت هانوفر / گوشی دکمه‌ای»: فاصله‌های جمع‌وجور برای صفحهٔ ۲۴۰dp. [com.example.ui.keypad.KeypadModeScope] این پرچم را
 * پیش از ساختن فرزندانش تنظیم می‌کند. یک State است: با خاموش/روشن کردن حالت، هر جا [Space]/[Gap]/ScreenPadding خوانده
 * شده دوباره ساخته می‌شود — بی‌نیاز به راه‌اندازی دوباره و بی‌آنکه ناوبری یا وضعیت صفحه‌ها از دست برود.
 * رنگ‌ها و شکل‌ها دست نمی‌خورند.
 */
object CompactUi {
    private val state = androidx.compose.runtime.mutableStateOf(false)
    var on: Boolean
        get() = state.value
        set(v) { if (state.value != v) state.value = v }
    fun pick(normal: Dp, compact: Dp): Dp = if (on) compact else normal
}

object Space {
    val xxs: Dp get() = 2.dp
    val xs: Dp get() = CompactUi.pick(4.dp, 3.dp)
    val s: Dp get() = CompactUi.pick(8.dp, 6.dp)
    val m: Dp get() = CompactUi.pick(12.dp, 8.dp)
    val l: Dp get() = CompactUi.pick(16.dp, 10.dp)
    val xl: Dp get() = CompactUi.pick(20.dp, 12.dp)
    val xxl: Dp get() = CompactUi.pick(28.dp, 16.dp)
    val xxxl: Dp get() = CompactUi.pick(40.dp, 24.dp)
    val screen: Dp get() = CompactUi.pick(22.dp, 10.dp)
    val section: Dp get() = CompactUi.pick(28.dp, 14.dp)
    val stack: Dp get() = CompactUi.pick(12.dp, 6.dp)
}

object Radius {
    val xs = 8.dp
    val s = 12.dp
    val m = 16.dp
    val l = 20.dp
    val xl = 24.dp
}

object Elevation {
    val none = 0.dp
    val low = 0.dp
    val mid = 0.dp
    val card = 0.dp
    val button = 0.dp
    val nav = 0.dp
}

object Tint {
    const val chartGrid = 0.25f
}

object Motion {
    const val SHORT = 95
    const val MEDIUM = 140
    const val LONG = 180

    val Emphasized = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val Standard = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val Exit = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

    fun <T> enter() = tween<T>(MEDIUM, easing = Emphasized)
    fun <T> exit() = tween<T>(SHORT, easing = Exit)
    fun <T> gentleSpring() = spring<T>(dampingRatio = 0.88f, stiffness = 2200f)
    fun <T> softSpring() = spring<T>(dampingRatio = 0.88f, stiffness = 620f)
    fun <T> tactileSpring() = spring<T>(dampingRatio = 0.72f, stiffness = 780f)
    fun <T> snappySpring() = spring<T>(dampingRatio = 0.85f, stiffness = 750f)
}

enum class CalmPalette(val title: String, val swatch: Color) {
    SAGE("مریمی", Color(0xFF2E6F5E)),
    OCEAN("آبی آرام", Color(0xFF285F8A)),
    LAVENDER("نیلی ملایم", Color(0xFF56519E)),
    SAND("شنی گرم", Color(0xFF8C5A32)),
    ROSE("گلبهی", Color(0xFF964A5B)),
    // ── «ظاهر و چیدمان» (۱۴۰۵/۰۹/۲۵): رنگ‌های افزوده؛ پنج رنگ بالا و پیش‌فرض (مریمی) دست‌نخورده ──
    CREAM("کاغذی کرم", Color(0xFF7A5A2E)),
    WHITE("سفید", Color(0xFF3A5A78)),
    MINT("سبز ملایم", Color(0xFF2F6B4F)),
    SKY("آبی ملایم", Color(0xFF2F5F8F));

    /** زمینهٔ رنگی خودش را نگه می‌دارد (روشن‌سازی «مینیمال مدرن» رویش اعمال نمی‌شود). */
    val keepsBackground: Boolean get() = this == CREAM || this == MINT || this == SKY

    fun scheme(dark: Boolean): ColorScheme = if (dark) darkScheme() else lightScheme()

    private fun lightScheme(): ColorScheme = when (this) {
        SAGE -> light(
            primary = 0xFF2E6F5E, primaryContainer = 0xFFDDF0E8, onPrimaryContainer = 0xFF0E2C23,
            secondary = 0xFF4F667A, secondaryContainer = 0xFFE3EBF2,
            tertiary = 0xFF996736, tertiaryContainer = 0xFFF5E6D5,
            bg = 0xFFFAF9F6, tint = 0xFF2E6F5E
        )
        OCEAN -> light(
            primary = 0xFF285F8A, primaryContainer = 0xFFDCEBF7, onPrimaryContainer = 0xFF0C2438,
            secondary = 0xFF4B736C, secondaryContainer = 0xFFDCECE8,
            tertiary = 0xFF96633B, tertiaryContainer = 0xFFF5E4D3,
            bg = 0xFFF8FAFC, tint = 0xFF285F8A
        )
        LAVENDER -> light(
            primary = 0xFF56519E, primaryContainer = 0xFFE6E4F8, onPrimaryContainer = 0xFF1B1746,
            secondary = 0xFF645D78, secondaryContainer = 0xFFECE6F4,
            tertiary = 0xFF985869, tertiaryContainer = 0xFFF6E0E6,
            bg = 0xFFFAF9FC, tint = 0xFF56519E
        )
        SAND -> light(
            primary = 0xFF85562E, primaryContainer = 0xFFF4E4D2, onPrimaryContainer = 0xFF2E1A08,
            secondary = 0xFF5A6B56, secondaryContainer = 0xFFE4EDE0,
            tertiary = 0xFF476982, tertiaryContainer = 0xFFDEE9F2,
            bg = 0xFFFAF8F4, tint = 0xFF85562E
        )
        ROSE -> light(
            primary = 0xFF914758, primaryContainer = 0xFFF7E0E5, onPrimaryContainer = 0xFF331119,
            secondary = 0xFF6A5F72, secondaryContainer = 0xFFEEE5F1,
            tertiary = 0xFF4D6F5B, tertiaryContainer = 0xFFDFEEE4,
            bg = 0xFFFAF8F8, tint = 0xFF914758
        )
        CREAM -> light(
            primary = 0xFF6F5126, primaryContainer = 0xFFF0E1C6, onPrimaryContainer = 0xFF2B1C07,
            secondary = 0xFF56664F, secondaryContainer = 0xFFE5E9D8,
            tertiary = 0xFF43647C, tertiaryContainer = 0xFFDCE6EE,
            bg = 0xFFF6EFDF, tint = 0xFF7A5A2E
        )
        WHITE -> light(
            primary = 0xFF34536F, primaryContainer = 0xFFE1E9F1, onPrimaryContainer = 0xFF0F2233,
            secondary = 0xFF56626C, secondaryContainer = 0xFFE7EAEE,
            tertiary = 0xFF85563A, tertiaryContainer = 0xFFF3E4D8,
            bg = 0xFFFFFFFF, tint = 0xFF3A5A78
        )
        MINT -> light(
            primary = 0xFF2A6449, primaryContainer = 0xFFD5ECDD, onPrimaryContainer = 0xFF0C2A1B,
            secondary = 0xFF4A655D, secondaryContainer = 0xFFDBE9E3,
            tertiary = 0xFF865D36, tertiaryContainer = 0xFFF1E3D2,
            bg = 0xFFF0F6F1, tint = 0xFF2F6B4F
        )
        SKY -> light(
            primary = 0xFF2B5885, primaryContainer = 0xFFD9E7F5, onPrimaryContainer = 0xFF0D2338,
            secondary = 0xFF4B6473, secondaryContainer = 0xFFDEE8F0,
            tertiary = 0xFF875B3D, tertiaryContainer = 0xFFF2E2D5,
            bg = 0xFFEEF4FA, tint = 0xFF2F5F8F
        )
    }

    private fun darkScheme(): ColorScheme = when (this) {
        SAGE -> dark(
            primary = 0xFF8FD0B9, onPrimary = 0xFF0A291E, primaryContainer = 0xFF1F4035,
            secondary = 0xFFAAC0D4, secondaryContainer = 0xFF2D3E50,
            tertiary = 0xFFE0B887, tertiaryContainer = 0xFF473520,
            bg = 0xFF101312, tint = 0xFF8FD0B9
        )
        OCEAN -> dark(
            primary = 0xFF95C2E8, onPrimary = 0xFF09253C, primaryContainer = 0xFF1E3C56,
            secondary = 0xFF9FC9BE, secondaryContainer = 0xFF28433D,
            tertiary = 0xFFE0BA92, tertiaryContainer = 0xFF473421,
            bg = 0xFF0F1317, tint = 0xFF95C2E8
        )
        LAVENDER -> dark(
            primary = 0xFFBDB7EE, onPrimary = 0xFF231D54, primaryContainer = 0xFF352F66,
            secondary = 0xFFC9BCD6, secondaryContainer = 0xFF3E354B,
            tertiary = 0xFFE8AEBC, tertiaryContainer = 0xFF522F3A,
            bg = 0xFF121117, tint = 0xFFBDB7EE
        )
        SAND -> dark(
            primary = 0xFFE4B990, onPrimary = 0xFF36210E, primaryContainer = 0xFF4D331B,
            secondary = 0xFFBACBB2, secondaryContainer = 0xFF344030,
            tertiary = 0xFFA6C3D8, tertiaryContainer = 0xFF2A3F4E,
            bg = 0xFF14120F, tint = 0xFFE4B990
        )
        ROSE -> dark(
            primary = 0xFFEBAAB8, onPrimary = 0xFF42141E, primaryContainer = 0xFF5B2B36,
            secondary = 0xFFCEBED3, secondaryContainer = 0xFF413747,
            tertiary = 0xFFA7CCB3, tertiaryContainer = 0xFF2B4333,
            bg = 0xFF151112, tint = 0xFFEBAAB8
        )
        CREAM -> dark(
            primary = 0xFFE2C08F, onPrimary = 0xFF33230C, primaryContainer = 0xFF4A3719,
            secondary = 0xFFBACBB2, secondaryContainer = 0xFF344030,
            tertiary = 0xFFA6C3D8, tertiaryContainer = 0xFF2A3F4E,
            bg = 0xFF16130E, tint = 0xFFE2C08F
        )
        WHITE -> dark(
            primary = 0xFFA9C4DE, onPrimary = 0xFF0E2236, primaryContainer = 0xFF263D53,
            secondary = 0xFFBCC6CF, secondaryContainer = 0xFF333C45,
            tertiary = 0xFFE2BC9C, tertiaryContainer = 0xFF473424,
            bg = 0xFF121416, tint = 0xFFA9C4DE
        )
        MINT -> dark(
            primary = 0xFF92D2AE, onPrimary = 0xFF0A2A1A, primaryContainer = 0xFF1E4433,
            secondary = 0xFFA9C9BE, secondaryContainer = 0xFF2A403A,
            tertiary = 0xFFDFB98C, tertiaryContainer = 0xFF46341F,
            bg = 0xFF0F1411, tint = 0xFF92D2AE
        )
        SKY -> dark(
            primary = 0xFF9BC3EA, onPrimary = 0xFF0A243D, primaryContainer = 0xFF1F3D5B,
            secondary = 0xFFAFC4D4, secondaryContainer = 0xFF2C3D4B,
            tertiary = 0xFFE0BB94, tertiaryContainer = 0xFF473422,
            bg = 0xFF0F1318, tint = 0xFF9BC3EA
        )
    }

    companion object {
        fun fromName(name: String?): CalmPalette = entries.firstOrNull { it.name == name } ?: SAGE
    }
}

private fun c(v: Long) = Color(v)
private fun mix(a: Long, b: Long, t: Float): Color = lerp(c(a), c(b), t)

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
    onSecondaryContainer = mix(secondary, 0xFF000000, 0.65f),
    tertiary = c(tertiary),
    onTertiary = Color.White,
    tertiaryContainer = c(tertiaryContainer),
    onTertiaryContainer = mix(tertiary, 0xFF000000, 0.65f),
    background = c(bg),
    onBackground = Color(0xFF161918),
    surface = c(bg),
    onSurface = Color(0xFF161918),
    surfaceVariant = mix(bg, tint, 0.06f),
    onSurfaceVariant = Color(0xFF5C6260),
    surfaceTint = Color.Transparent,
    outline = Color(0xFF8C928F),
    outlineVariant = mix(bg, 0xFF000000, 0.10f),
    error = Color(0xFFB33E36),
    onError = Color.White,
    errorContainer = Color(0xFFF9E0DD),
    onErrorContainer = Color(0xFF410E0B),
    inverseSurface = Color(0xFF2B2F2D),
    inverseOnSurface = Color(0xFFF3F3F1),
    inversePrimary = mix(primary, 0xFFFFFFFF, 0.55f),
    scrim = Color.Black,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = mix(bg, 0xFF000000, 0.025f),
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
    onPrimaryContainer = mix(primary, 0xFFFFFFFF, 0.65f),
    secondary = c(secondary),
    onSecondary = mix(secondary, 0xFF000000, 0.78f),
    secondaryContainer = c(secondaryContainer),
    onSecondaryContainer = mix(secondary, 0xFFFFFFFF, 0.65f),
    tertiary = c(tertiary),
    onTertiary = mix(tertiary, 0xFF000000, 0.78f),
    tertiaryContainer = c(tertiaryContainer),
    onTertiaryContainer = mix(tertiary, 0xFFFFFFFF, 0.65f),
    background = c(bg),
    onBackground = Color(0xFFE7EAE8),
    surface = mix(bg, 0xFFFFFFFF, 0.03f),
    onSurface = Color(0xFFE7EAE8),
    surfaceVariant = mix(bg, 0xFFFFFFFF, 0.08f),
    onSurfaceVariant = Color(0xFFA7AEAB),
    surfaceTint = Color.Transparent,
    outline = Color(0xFF727875),
    outlineVariant = mix(bg, 0xFFFFFFFF, 0.11f),
    error = Color(0xFFF2A39B),
    onError = Color(0xFF5A1712),
    errorContainer = Color(0xFF6E2A23),
    onErrorContainer = Color(0xFFF9E0DD),
    inverseSurface = Color(0xFFE7EAE8),
    inverseOnSurface = Color(0xFF2B2F2D),
    inversePrimary = mix(primary, 0xFF000000, 0.45f),
    scrim = Color.Black,
    surfaceContainerLowest = mix(bg, 0xFF000000, 0.30f),
    surfaceContainerLow = mix(bg, 0xFFFFFFFF, 0.035f),
    surfaceContainer = mix(bg, tint, 0.055f),
    surfaceContainerHigh = mix(bg, tint, 0.085f),
    surfaceContainerHighest = mix(bg, tint, 0.12f)
)

fun ColorScheme.amoledBlack(): ColorScheme = copy(
    background = Color.Black,
    surface = Color(0xFF090A0B),
    surfaceVariant = Color(0xFF1A1B1D),
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0D0E10),
    surfaceContainer = Color(0xFF121316),
    surfaceContainerHigh = Color(0xFF191B1E),
    surfaceContainerHighest = Color(0xFF222428),
    outlineVariant = Color(0xFF2A2C30)
)

val LocalMinimalModern = staticCompositionLocalOf { true }

@Composable
@ReadOnlyComposable
fun minimalModern(): Boolean = LocalMinimalModern.current

object Minimal {
    val card = 18.dp
    val hero = 18.dp // «معلم ۲۸» card radius (was 20)
    val groupInner = 4.dp
    val groupGap = 2.dp
    val buttonHeight: Dp get() = CompactUi.pick(50.dp, 44.dp)
    val pill = RoundedCornerShape(percent = 50)

    fun <T> pressSpring() = spring<T>(dampingRatio = 0.68f, stiffness = 680f)
    fun <T> tabSpring() = spring<T>(dampingRatio = 0.84f, stiffness = 520f)
}

fun ColorScheme.minimalHeroColor(dark: Boolean): Color =
    if (dark) lerp(primaryContainer, Color.Black, 0.15f)
    else lerp(primary, Color.Black, 0.08f)

fun minimalHeroColorOf(scheme: ColorScheme, dark: Boolean): Color = scheme.minimalHeroColor(dark)

@Composable
@ReadOnlyComposable
fun hairline(): Dp = (1f / LocalDensity.current.density).dp

fun ColorScheme.toMinimalModern(dark: Boolean, dynamic: Boolean): ColorScheme {
    if (dynamic || dark) return this
    val bg = lerp(background, Color.White, 0.45f)
    fun step(t: Float) = lerp(bg, primary, t)
    return copy(
        background = bg,
        surface = bg,
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = lerp(bg, Color.Black, 0.025f),
        surfaceContainer = step(0.035f),
        surfaceContainerHigh = step(0.06f),
        surfaceContainerHighest = step(0.09f),
        surfaceVariant = step(0.08f)
    )
}

fun contrastOn(bg: Color): Color =
    if (bg.luminance() > 0.45f) Color(0xFF161918) else Color.White
