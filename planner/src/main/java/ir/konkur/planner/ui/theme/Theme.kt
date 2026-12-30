package ir.konkur.planner.ui.theme

import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.konkur.planner.R
import java.io.File

val Vazirmatn = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.kp_vazirmatn_medium, FontWeight.Medium),
    Font(R.font.kp_vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_black, FontWeight.Black)
)

val Shabnam = FontFamily(Font(R.font.shabnam_regular, FontWeight.Normal), Font(R.font.shabnam_regular, FontWeight.Medium),
    Font(R.font.shabnam_bold, FontWeight.Bold), Font(R.font.shabnam_bold, FontWeight.Black))
val Sahel = FontFamily(Font(R.font.sahel_regular, FontWeight.Normal), Font(R.font.sahel_regular, FontWeight.Medium),
    Font(R.font.sahel_bold, FontWeight.Bold), Font(R.font.sahel_black, FontWeight.Black))
val Estedad = FontFamily(Font(R.font.estedad_regular, FontWeight.Normal), Font(R.font.estedad_regular, FontWeight.Medium),
    Font(R.font.estedad_bold, FontWeight.Bold), Font(R.font.estedad_bold, FontWeight.Black))
val Samim = FontFamily(Font(R.font.samim_regular, FontWeight.Normal), Font(R.font.samim_regular, FontWeight.Medium),
    Font(R.font.samim_bold, FontWeight.Bold), Font(R.font.samim_bold, FontWeight.Black))
/* v9: «اعداد انگلیسی» — the same fonts with Persian/Arabic digit code points drawn as Latin digits (tools: fontTools cmap
 * remap, res/font/…_ld_….ttf), so a Persian digit that slipped past [ir.konkur.engine.Fa.digits] still shows Latin */
val VazirmatnLD = FontFamily(Font(R.font.vazirmatn_ld_regular, FontWeight.Normal), Font(R.font.vazirmatn_ld_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_ld_bold, FontWeight.Bold), Font(R.font.vazirmatn_ld_black, FontWeight.Black))
val ShabnamLD = FontFamily(Font(R.font.shabnam_ld_regular, FontWeight.Normal), Font(R.font.shabnam_ld_regular, FontWeight.Medium),
    Font(R.font.shabnam_ld_bold, FontWeight.Bold), Font(R.font.shabnam_ld_bold, FontWeight.Black))
val SahelLD = FontFamily(Font(R.font.sahel_ld_regular, FontWeight.Normal), Font(R.font.sahel_ld_regular, FontWeight.Medium),
    Font(R.font.sahel_ld_bold, FontWeight.Bold), Font(R.font.sahel_ld_black, FontWeight.Black))
val SamimLD = FontFamily(Font(R.font.samim_ld_regular, FontWeight.Normal), Font(R.font.samim_ld_regular, FontWeight.Medium),
    Font(R.font.samim_ld_bold, FontWeight.Bold), Font(R.font.samim_ld_bold, FontWeight.Black))

fun bundledFamily(id: String?, englishDigits: Boolean = false): FontFamily = if (id == "system") FontFamily.Default  // v58.3: the phone font
    else if (englishDigits)
    when (id) { "shabnam" -> ShabnamLD; "sahel" -> SahelLD; "samim" -> SamimLD; else -> VazirmatnLD }
    else when (id) { "shabnam" -> Shabnam; "sahel" -> Sahel; "samim" -> Samim; "estedad" -> Estedad; else -> Vazirmatn }

/**
 * integration: the host app's Persian font as a Compose family for the planner's own windows outside the host's theme
 * (the widget settings screen): a font file («file:/…»: «نون», an imported font) or one of the planner's bundled twins
 */
fun hostFamily(fontId: String?): FontFamily? {
    if (fontId.isNullOrBlank()) return null
    ir.konkur.planner.art.FontIds.pathOf(fontId)?.let { return customFamily(it) }
    return bundledFamily(fontId)
}

/** v9: every Material text style carries the app font family (TypographyTest checks all 15) */
fun appTypography(family: FontFamily): Typography {
    val base = Typography()
    // v13: Persian locale on every style (OpenType locl → Persian ک / ی / digits in fonts that also carry Arabic forms)
    fun TextStyle.f() = copy(fontFamily = family, localeList = androidx.compose.ui.text.intl.LocaleList("fa-IR"))
    return Typography(
        displayLarge = base.displayLarge.f().copy(fontWeight = FontWeight.Black), displayMedium = base.displayMedium.f().copy(fontWeight = FontWeight.Black),
        displaySmall = base.displaySmall.f().copy(fontWeight = FontWeight.Bold),
        headlineLarge = base.headlineLarge.f().copy(fontWeight = FontWeight.Black), headlineMedium = base.headlineMedium.f().copy(fontWeight = FontWeight.Bold),
        headlineSmall = base.headlineSmall.f().copy(fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.f().copy(fontWeight = FontWeight.Bold), titleMedium = base.titleMedium.f().copy(fontWeight = FontWeight.Bold),
        titleSmall = base.titleSmall.f().copy(fontWeight = FontWeight.Medium),
        bodyLarge = base.bodyLarge.f().copy(lineHeight = 27.sp), bodyMedium = base.bodyMedium.f().copy(lineHeight = 23.sp), bodySmall = base.bodySmall.f().copy(lineHeight = 19.sp),
        labelLarge = base.labelLarge.f().copy(fontWeight = FontWeight.Bold), labelMedium = base.labelMedium.f().copy(fontWeight = FontWeight.Medium), labelSmall = base.labelSmall.f()
    )
}

fun customFamily(path: String?): FontFamily? {
    if (path.isNullOrBlank()) return null
    val f = File(path)
    if (!f.exists()) return null
    return runCatching { FontFamily(Font(f)) }.getOrNull()
}

/** Accent palettes: primary + secondary gradient colours. */
data class Accent(val id: String, val title: String, val c1: Color, val c2: Color)

val Accents = listOf(
    Accent("indigo", "نیلی", Color(0xFF5B6CF0), Color(0xFF8E5CF0)),
    Accent("ocean", "اقیانوسی", Color(0xFF1E6FD9), Color(0xFF27B5E0)),
    Accent("teal", "فیروزه‌ای", Color(0xFF0FA3A3), Color(0xFF2BC48A)),
    Accent("emerald", "زمردی", Color(0xFF1E9E5A), Color(0xFF7CC94B)),
    Accent("amber", "کهربایی", Color(0xFFE08A1E), Color(0xFFF2C14E)),
    Accent("rose", "گلبهی", Color(0xFFE0457B), Color(0xFFF2855B)),
    Accent("violet", "بنفش", Color(0xFF7C4DFF), Color(0xFFB16CF0)),
    Accent("cobalt", "لاجوردی", Color(0xFF2350D8), Color(0xFF4F8BFF)),
    Accent("sky", "آسمانی", Color(0xFF0288D1), Color(0xFF4FC3F7)),
    Accent("mint", "نعنایی", Color(0xFF00A88E), Color(0xFF5ED6B4)),
    Accent("forest", "جنگلی", Color(0xFF2E7D32), Color(0xFF66BB6A)),
    Accent("lime", "لیمویی", Color(0xFF7CB342), Color(0xFFC0CA33)),
    Accent("saffron", "زعفرانی", Color(0xFFF57C00), Color(0xFFFFB300)),
    Accent("sunset", "غروب", Color(0xFFEF5350), Color(0xFFFF9E40)),
    Accent("coral", "مرجانی", Color(0xFFFF6F61), Color(0xFFFFA07A)),
    Accent("crimson", "یاقوتی", Color(0xFFC62828), Color(0xFFE5484D)),
    Accent("magenta", "سرخابی", Color(0xFFD81B60), Color(0xFFF06292)),
    Accent("plum", "آلویی", Color(0xFF8E24AA), Color(0xFFCE93D8)),
    Accent("turquoise", "فیروزه‌ی نیشابور", Color(0xFF00897B), Color(0xFF26C6DA)),
    Accent("graphite", "گرافیتی", Color(0xFF455A64), Color(0xFF78909C))
)
fun accentOf(id: String) = Accents.firstOrNull { it.id == id } ?: Accents[0]

/** Extra colours not in Material's scheme. */
data class KColors(
    val grad1: Color, val grad2: Color, val success: Color, val warning: Color, val danger: Color,
    val card: Color, val cardBorder: Color, val dark: Boolean, val amoled: Boolean,
    val running: Color = grad1, val tested: Color = Color(0xFF1E88E5), val untested: Color = Color(0xFF8E8E9A),
    /** v10 «رنگارنگ» / «شفق»: cards carry a soft accent wash, headers a stronger gradient */
    val vivid: Boolean = false
) {
    val gradient: Brush get() = Brush.linearGradient(listOf(grad1, grad2))
    val softGradient: Brush get() = Brush.linearGradient(listOf(grad1.copy(alpha = 0.18f), grad2.copy(alpha = 0.10f)))
}

val LocalK = staticCompositionLocalOf {
    KColors(Color(0xFF5B6CF0), Color(0xFF8E5CF0), Color(0xFF2BB673), Color(0xFFF2994A), Color(0xFFE0457B), Color.White, Color.LightGray, false, false)
}

private fun scheme(a: Accent, dark: Boolean, amoled: Boolean, vivid: Boolean = false): ColorScheme {
    if (vivid) return vividScheme(a, dark)
    // «معلم ۲۸»: the planner's own windows use the Moalem28 scheme (warm neutrals tinted by the accent, M28PlannerLook.kt)
    return m28PlannerScheme(a.c1, dark, amoled)
}

/** The planner's pre-m28 scheme (kept for reference / a future «classic» option). */
@Suppress("unused")
private fun classicScheme(a: Accent, dark: Boolean, amoled: Boolean): ColorScheme {
    return if (!dark) lightColorScheme(
        primary = Color(ir.konkur.planner.art.Col.fillForWhite(a.c1.toArgb())), onPrimary = Color.White,
        primaryContainer = lerp(a.c1, Color.White, 0.82f), onPrimaryContainer = lerp(a.c1, Color.Black, 0.6f),
        secondary = Color(ir.konkur.planner.art.Col.fillForWhite(a.c2.toArgb())), onSecondary = Color.White,
        secondaryContainer = lerp(a.c2, Color.White, 0.85f), onSecondaryContainer = lerp(a.c2, Color.Black, 0.6f),
        tertiary = Color(0xFF2E9C7E), tertiaryContainer = Color(0xFFC8F1E2), onTertiaryContainer = Color(0xFF00382A),
        background = lerp(a.c1, Color(0xFFF8F9FD), 0.96f), onBackground = Color(0xFF1A1C24),
        surface = Color(0xFFFFFFFF), onSurface = Color(0xFF1A1C24),
        surfaceVariant = lerp(a.c1, Color(0xFFF0F1F7), 0.92f), onSurfaceVariant = Color(0xFF585D70),
        surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF8F9FC),
        surfaceContainer = lerp(a.c1, Color(0xFFF3F4F9), 0.95f), surfaceContainerHigh = lerp(a.c1, Color(0xFFEDEEF6), 0.93f),
        surfaceContainerHighest = lerp(a.c1, Color(0xFFE7E9F2), 0.9f),
        outline = Color(0xFFC5C8D6), outlineVariant = Color(0xFFE3E5EE),
        error = Color(0xFFC6384A), errorContainer = Color(0xFFFFDADC)
    ) else {
        val bg = if (amoled) Color.Black else lerp(a.c1, Color(0xFF0E1018), 0.93f)
        val surf = if (amoled) Color(0xFF0A0A0C) else lerp(a.c1, Color(0xFF161925), 0.92f)
        darkColorScheme(
            primary = lerp(a.c1, Color.White, 0.35f), onPrimary = lerp(a.c1, Color.Black, 0.7f),
            primaryContainer = lerp(a.c1, Color.Black, 0.45f), onPrimaryContainer = lerp(a.c1, Color.White, 0.8f),
            secondary = lerp(a.c2, Color.White, 0.35f), onSecondary = lerp(a.c2, Color.Black, 0.7f),
            secondaryContainer = lerp(a.c2, Color.Black, 0.5f), onSecondaryContainer = lerp(a.c2, Color.White, 0.8f),
            tertiary = Color(0xFF7FD8B8), tertiaryContainer = Color(0xFF005140), onTertiaryContainer = Color(0xFFA2F4D4),
            background = bg, onBackground = Color(0xFFE6E7F0),
            surface = surf, onSurface = Color(0xFFE6E7F0),
            surfaceVariant = if (amoled) Color(0xFF141418) else lerp(a.c1, Color(0xFF222636), 0.9f), onSurfaceVariant = Color(0xFFB6BACD),
            surfaceContainerLowest = bg, surfaceContainerLow = surf,
            surfaceContainer = if (amoled) Color(0xFF101013) else lerp(a.c1, Color(0xFF1B1E2C), 0.9f),
            surfaceContainerHigh = if (amoled) Color(0xFF16161A) else lerp(a.c1, Color(0xFF232737), 0.9f),
            surfaceContainerHighest = if (amoled) Color(0xFF1C1C21) else lerp(a.c1, Color(0xFF2A2E40), 0.9f),
            outline = Color(0xFF4A4F63), outlineVariant = if (amoled) Color(0xFF222228) else Color(0xFF2E3244),
            error = Color(0xFFFFB3B8), errorContainer = Color(0xFF7A1F2B)
        )
    }
}

/** v10 colourful themes: saturated tinted background (light «رنگارنگ») or deep-hued night («شفق»); text pairs kept ≥ 4.5:1 */
internal fun vividScheme(a: Accent, dark: Boolean): ColorScheme = if (!dark) lightColorScheme(
    // primary is also text on the tinted cards here: darkened to 7:1 on white so it keeps ≥ 4.5:1 on the accent wash
    primary = Color(ir.konkur.planner.art.Col.fillForWhite(a.c1.toArgb(), 7.0)), onPrimary = Color.White,
    primaryContainer = lerp(a.c1, Color.White, 0.72f), onPrimaryContainer = lerp(a.c1, Color.Black, 0.65f),
    secondary = Color(ir.konkur.planner.art.Col.fillForWhite(a.c2.toArgb())), onSecondary = Color.White,
    secondaryContainer = lerp(a.c2, Color.White, 0.75f), onSecondaryContainer = lerp(a.c2, Color.Black, 0.65f),
    tertiary = Color(0xFF00897B), tertiaryContainer = Color(0xFFB2F0E4), onTertiaryContainer = Color(0xFF00382A),
    background = lerp(a.c2, Color.White, 0.68f), onBackground = Color(0xFF15131F),
    surface = lerp(a.c1, Color.White, 0.95f), onSurface = Color(0xFF15131F),
    surfaceVariant = lerp(a.c1, Color.White, 0.84f), onSurfaceVariant = Color(0xFF45405A),
    surfaceContainerLowest = Color.White, surfaceContainerLow = lerp(a.c1, Color.White, 0.93f),
    surfaceContainer = lerp(a.c1, Color.White, 0.88f), surfaceContainerHigh = lerp(a.c1, Color.White, 0.84f),
    surfaceContainerHighest = lerp(a.c1, Color.White, 0.78f),
    outline = lerp(a.c1, Color(0xFF8A86A0), 0.6f), outlineVariant = lerp(a.c1, Color.White, 0.75f),
    error = Color(0xFFB3261E), errorContainer = Color(0xFFFFDAD6)
) else darkColorScheme(
    primary = lerp(a.c2, Color.White, 0.45f), onPrimary = lerp(a.c1, Color.Black, 0.75f),
    primaryContainer = lerp(a.c1, Color.Black, 0.35f), onPrimaryContainer = lerp(a.c1, Color.White, 0.85f),
    secondary = lerp(a.c2, Color.White, 0.4f), onSecondary = lerp(a.c2, Color.Black, 0.75f),
    secondaryContainer = lerp(a.c2, Color.Black, 0.45f), onSecondaryContainer = lerp(a.c2, Color.White, 0.85f),
    tertiary = Color(0xFF7FE3C8), tertiaryContainer = Color(0xFF00513F), onTertiaryContainer = Color(0xFFA2F4D4),
    background = lerp(a.c1, Color(0xFF0B0820), 0.80f), onBackground = Color(0xFFEDEAF8),
    surface = lerp(a.c1, Color(0xFF14102C), 0.78f), onSurface = Color(0xFFEDEAF8),
    surfaceVariant = lerp(a.c1, Color(0xFF241E44), 0.75f), onSurfaceVariant = Color(0xFFC9C3E0),
    surfaceContainerLowest = lerp(a.c1, Color(0xFF0B0820), 0.80f), surfaceContainerLow = lerp(a.c1, Color(0xFF14102C), 0.78f),
    surfaceContainer = lerp(a.c1, Color(0xFF1B1638), 0.76f), surfaceContainerHigh = lerp(a.c1, Color(0xFF231D44), 0.74f),
    surfaceContainerHighest = lerp(a.c1, Color(0xFF2C2552), 0.72f),
    outline = Color(0xFF6E6690), outlineVariant = lerp(a.c1, Color(0xFF332B5A), 0.7f),
    error = Color(0xFFFFB4AB), errorContainer = Color(0xFF8C1D18)
)

/** Stable colour per subject id. */
/** v9: raw hues; [SubjectPalette] is these darkened until white text on them reads ≥ 4.6:1 (raw: 1.6–3.9:1) */
val SubjectHues = listOf(
    Color(0xFF5C6BC0), Color(0xFFE57373), Color(0xFF26A69A), Color(0xFFFFB74D), Color(0xFF8D6E63),
    Color(0xFF42A5F5), Color(0xFFAB47BC), Color(0xFF66BB6A), Color(0xFFEC407A), Color(0xFF7E57C2),
    Color(0xFF29B6F6), Color(0xFFFF7043), Color(0xFF9CCC65), Color(0xFF78909C), Color(0xFFD4E157), Color(0xFF26C6DA)
)
val SubjectPalette: List<Color> = SubjectHues.map { Color(ir.konkur.planner.art.Col.fillForWhite(it.toArgb())) }
private val known = listOf("literature", "arabic", "math", "economy", "history", "geography", "sociology", "philosophy_logic",
    "psychology", "farsi", "negaresh", "dini", "english", "hoosh_moallemi", "talim_tarbiat", "salamat")
/**
 * v13 (the user «هر درس رنگ خودش رو داشته باشه، رنگ‌ها اشباع و خوش‌رنگ»): one fixed, saturated colour per subject — 16
 * distinct hues of varied lightness, each ≥ 3:1 against BOTH the light (#FFFFFF) and dark (#16171D) backgrounds (dots, bars,
 * rings, chart fills); as TEXT use [ink] / [inkOn] (tone-adjusted to ≥ 4.5:1). Swatches: review/v13_shots/colors.png.
 * The student can override any subject ([SubjectColors.overrides], «رنگ درس‌ها» in ظاهر).
 */
val SubjectColorMap: Map<String, Color> = mapOf(
    "literature" to Color(0xFFE0245E),
    "arabic" to Color(0xFF0FA052),
    "math" to Color(0xFF2F6BFF),
    "economy" to Color(0xFFD07C00),
    "history" to Color(0xFFC4512F),
    "geography" to Color(0xFF0E9A9A),
    "sociology" to Color(0xFF8E44EC),
    "philosophy_logic" to Color(0xFF5257E8),
    "psychology" to Color(0xFFCF33A8),
    "farsi" to Color(0xFFF0452A),
    "negaresh" to Color(0xFFB8641A),
    "dini" to Color(0xFF4E9A12),
    "english" to Color(0xFF0A87CC),
    "hoosh_moallemi" to Color(0xFFB58E00),
    "talim_tarbiat" to Color(0xFF7A5AF0),
    "salamat" to Color(0xFF00A07A)
)
object SubjectColors {
    /** subject id → ARGB chosen by the student (AppPrefs.subjectColors), set by the app and the widget renderer */
    @Volatile var overrides: Map<String, Int> = emptyMap()
    /**
     * integration: planner subject id → the HOST app's colour of the same subject (its lesson lists), so one subject has
     * one colour across the app; filled by [ir.konkur.planner.bridge.PlannerSync.applyHostLook]. It wins over the planner's
     * own colour ([overrides]).
     */
    @Volatile var host: Map<String, Int> = emptyMap()
}
fun subjectColor(id: String?): Color {
    if (id == null || id == "all") return Color(0xFF5E6B7E)
    // one look: inside the app a subject has the app's colour (its «دروس» lists); the planner's own colour choice applies
    // only to the planner on its own (its colour screen is not offered inside the app)
    SubjectColors.host[id]?.let { return Color(it) }
    SubjectColors.overrides[id]?.let { return Color(it) }
    SubjectColorMap[id]?.let { return it }
    val i = known.indexOf(id).takeIf { it >= 0 } ?: (id.hashCode() and 0x7fffffff)
    return SubjectPalette[i % SubjectPalette.size]
}

fun subjectArgb(id: String?): Int = subjectColor(id).toArgb()

/** Accent pair as ARGB for widgets / notifications: Material You accents when dynamic colour is on (Android 12+). */
fun accentArgb(ctx: android.content.Context, a: ir.konkur.planner.data.AppPrefs): Pair<Int, Int> {
    // integration: inside the host the colour theme is the host's («ظاهر»: its palette or the wallpaper colours), so the
    // widgets and notification cards carry the same colours as the app instead of the planner's old accent setting
    val host = runCatching { ir.konkur.planner.bridge.PlannerSync.hostAppearance(ctx) }.getOrNull()
    if (host != null) {
        if (host.dynamicColor && android.os.Build.VERSION.SDK_INT >= 31) {
            val r = ctx.resources
            return r.getColor(android.R.color.system_accent1_500, null) to r.getColor(android.R.color.system_accent3_400, null)
        }
        // dark mode / an always-dark look of the app: its dark-scheme accents, so night widgets match the app at night
        val night = host.dark ?: ((ctx.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES)
        val d1 = host.accentDark
        if (night && d1 != null) return d1 to (host.accent2Dark ?: d1)
        val h1 = host.accent
        if (h1 != null) return h1 to (host.accent2 ?: h1)
    }
    if (a.dynamicColor && android.os.Build.VERSION.SDK_INT >= 31) {
        val r = ctx.resources
        return r.getColor(android.R.color.system_accent1_500, null) to r.getColor(android.R.color.system_accent3_400, null)
    }
    val ac = accentOf(a.accent); return ac.c1.toArgb() to ac.c2.toArgb()
}

@Composable
fun isDarkTheme(theme: String): Boolean = when (theme) { "dark", "amoled", "aurora" -> true; "light", "vivid" -> false; else -> isSystemInDarkTheme() }

/** v10 themes (the user 2026-12-04 «گرافیکی‌تر»): system / light / dark / amoled + two colourful ones */
data class ThemeOption(val id: String, val title: String, val dark: Boolean?)
val ThemeOptions = listOf(ThemeOption("system", "مثل گوشی", null), ThemeOption("light", "روشن", false), ThemeOption("dark", "تیره", true),
    ThemeOption("amoled", "مشکی", true), ThemeOption("vivid", "رنگارنگ", false), ThemeOption("aurora", "شفق", true))

@Composable
fun KonkurTheme(
    theme: String = "system", fontPath: String? = null, accent: String = "indigo", fontScale: Float = 1f,
    dynamic: Boolean = false, status: Map<String, Int> = ir.konkur.planner.data.AppPrefs.DEFAULT_STATUS, fontId: String = "system",
    englishDigits: Boolean = ir.konkur.engine.Fa.englishDigits,
    content: @Composable () -> Unit
) {
    val dark = isDarkTheme(theme)
    val amoled = theme == "amoled"
    val vivid = theme == "vivid" || theme == "aurora"
    val a = accentOf(accent)
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val family = remember(fontPath, fontId, englishDigits) { customFamily(fontPath) ?: bundledFamily(fontId, englishDigits) }
    val typography = appTypography(family)
    val shapes = M28PlannerShapes // «معلم ۲۸» corners (8/12/16/20)
    val useDynamic = dynamic && android.os.Build.VERSION.SDK_INT >= 31
    val cs = if (useDynamic) {
        val d = if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        if (amoled) d.copy(background = Color.Black, surface = Color(0xFF050506), surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color(0xFF0A0A0C), surfaceContainer = Color(0xFF101013), surfaceContainerHigh = Color(0xFF16161A),
            surfaceContainerHighest = Color(0xFF1C1C21)) else d
    } else scheme(a, dark, amoled, vivid)
    // v9: the gradient carries white text (buttons, header cards, selected segments) in light AND dark mode, so both
    // ends are darkened until white reads ≥ 4.6:1 (amber/saffron/lime ends were 1.6–2.6:1; dynamic dark primary ~1.5:1)
    val g1 = Color(ir.konkur.planner.art.Col.fillForWhite((if (useDynamic) cs.primary else a.c1).toArgb()))
    val g2 = Color(ir.konkur.planner.art.Col.fillForWhite((if (useDynamic) cs.tertiary else a.c2).toArgb()))
    fun st(k: String) = Color(status[k] ?: ir.konkur.planner.data.AppPrefs.DEFAULT_STATUS[k] ?: 0xFF888888.toInt())
    val k = KColors(
        g1, g2, st("done"), st("partial"), st("missed"),
        cs.surfaceContainerLow, Color.Transparent, dark, amoled, st("running"), st("tested"), st("untested"), vivid
    )
    val d = LocalDensity.current
    MaterialTheme(colorScheme = cs, typography = typography, shapes = shapes) {
        CompositionLocalProvider(
            LocalLayoutDirection provides LayoutDirection.Rtl,
            LocalK provides k,
            LocalDensity provides Density(d.density, (d.fontScale * fontScale).coerceIn(0.7f, 2f))
        ) {
            Surface(color = MaterialTheme.colorScheme.background) {
                // v10 colourful themes: a soft accent gradient behind every screen
                if (vivid) androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.background(Brush.verticalGradient(listOf(
                    g1.copy(alpha = if (dark) 0.30f else 0.22f), g2.copy(alpha = if (dark) 0.16f else 0.10f), Color.Transparent)))) { content() }
                else content()
            }
        }
    }
}


/**
 * integration (MyAppCfu): the planner drawn in the HOST app's look — its MaterialTheme colours, typography, shapes, dark
 * mode and fonts are taken as they are (one app, one theme); only the planner's own extras ([LocalK]: the accent
 * gradient from the host's primary/tertiary, the student's status colours) are added on top. RTL is forced.
 */
@Composable
fun KonkurThemeHosted(status: Map<String, Int> = ir.konkur.planner.data.AppPrefs.DEFAULT_STATUS, content: @Composable () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val dark = cs.background.luminance() < 0.5f
    val g1 = Color(ir.konkur.planner.art.Col.fillForWhite(cs.primary.toArgb()))
    // the host's accent is one colour with only a hint of its tertiary (like its own progress bars / buttons), not a
    // two-hue planner gradient; both ends stay dark enough for white text
    val g2 = lerp(g1, Color(ir.konkur.planner.art.Col.fillForWhite(cs.tertiary.toArgb())), 0.22f)
    fun st(k: String) = Color(status[k] ?: ir.konkur.planner.data.AppPrefs.DEFAULT_STATUS[k] ?: 0xFF888888.toInt())
    val k = KColors(g1, g2, st("done"), st("partial"), st("missed"), cs.surfaceContainerLow, Color.Transparent, dark, false,
        st("running"), st("tested"), st("untested"), false)
    // every Text without a style of its own (and every BasicText / dialog that reads LocalTextStyle) gets the host app's
    // Persian font — never the phone's default font
    val appFamily = MaterialTheme.typography.bodyMedium.fontFamily
    val base = LocalTextStyle.current
    val textStyle = if (appFamily != null && base.fontFamily == null) base.copy(fontFamily = appFamily) else base
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl, LocalK provides k, LocalTextStyle provides textStyle) { content() }
}

/* v9 contrast helpers — every text/background pair ≥ 4.5:1 in light and dark (ContrastTest) */
/** this colour as an opaque fill that carries white text (darkened until white reads ≥ 4.6:1) */
fun Color.fill(): Color = Color(ir.konkur.planner.art.Col.fillForWhite(toArgb()))
/** this colour as TEXT on [bg] (kept when it reads ≥ 4.6:1, else darkened / lightened until it does) */
fun Color.inkOn(bg: Color): Color = Color(ir.konkur.planner.art.Col.readable(toArgb() or (0xFF shl 24), bg.toArgb() or (0xFF shl 24), 4.6))
/** this colour as text on the current surface */
@Composable fun Color.ink(): Color = inkOn(MaterialTheme.colorScheme.surface)
/** this colour as text on a pill/chip tinted with this colour at [alpha] over the surface */
@Composable fun Color.inkOnTint(alpha: Float): Color {
    val surf = MaterialTheme.colorScheme.surface.toArgb()
    return inkOn(Color(ir.konkur.planner.art.Col.over(toArgb(), alpha, surf)))
}
