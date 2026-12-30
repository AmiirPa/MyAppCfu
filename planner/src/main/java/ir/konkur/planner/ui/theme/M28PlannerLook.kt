package ir.konkur.planner.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp

/*
 * «معلم ۲۸» look for the planner module's own windows (outside the host app: the widget settings screen, any
 * standalone use). Inside the app the planner is drawn with the host theme ([KonkurThemeHosted]) and the host's
 * PlannerUiKit, which already follow the m28 look. The planner cannot import the app's ui/m28, so the few tokens it
 * needs are copied here (keep in sync with app/src/main/java/com/example/ui/m28/M28Theme.kt / M28SubjectStyle.kt).
 */
object M28Tokens {
    /** Moalem28 default accent (palette «فیروزه‌ای») for light / dark. */
    val Accent = Color(0xFF00796B)
    val AccentDark = Color(0xFF6FDCCB)

    // light neutrals
    val LightBackground = Color(0xFFFAFAF8)
    val LightOn = Color(0xFF1B1C1B)
    val LightOnVariant = Color(0xFF63676A)
    val LightOutline = Color(0xFFD3D7D5)
    val LightOutlineVariant = Color(0xFFE6E8E6)

    // dark neutrals
    val DarkBackground = Color(0xFF121413)
    val DarkOn = Color(0xFFE4E6E4)
    val DarkOnVariant = Color(0xFFA4AAA7)
    val DarkOutline = Color(0xFF3B403E)
    val DarkOutlineVariant = Color(0xFF2A2E2D)

    /** Vivid «correct» / «wrong» of the light theme and their dark twins. */
    val Success = Color(0xFF1E8E3E)
    val SuccessDark = Color(0xFF7BD88F)
    val Danger = Color(0xFFD32F2F)
    val DangerDark = Color(0xFFFF8A80)

    /** The ten identity bands (blue, green, red, purple, teal, orange, magenta, indigo, brown, cyan). */
    val IdentityBands = listOf(
        Color(0xFF1565C0), Color(0xFF2E7D32), Color(0xFFC62828), Color(0xFF6A1B9A), Color(0xFF00695C),
        Color(0xFFBF360C), Color(0xFFAD1457), Color(0xFF283593), Color(0xFF8B4513), Color(0xFF00727F),
    )

    /** Card corner of the m28 FancyCard. */
    val CardRadius = 18.dp
}

/** Moalem28 shape scale (8 / 12 / 16 / 20) plus a 28dp extra-large for sheets. */
val M28PlannerShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/**
 * Moalem28 scheme for the planner's own windows: warm neutrals lightly tinted by [accentIn], the accent kept dark
 * enough for white text (light) / light enough on the dark background (dark). [amoled] = pure black surfaces.
 */
fun m28PlannerScheme(accentIn: Color, dark: Boolean, amoled: Boolean = false): ColorScheme {
    if (!dark) {
        val accent = Color(ir.konkur.planner.art.Col.fillForWhite(accentIn.toArgb()))
        val bg0 = M28Tokens.LightBackground
        fun mix(t: Float) = lerp(bg0, accent, t)
        val pc = mix(0.16f)
        return lightColorScheme(
            primary = accent, onPrimary = Color.White,
            primaryContainer = pc, onPrimaryContainer = lerp(accent, Color.Black, 0.55f),
            secondary = accent, onSecondary = Color.White,
            secondaryContainer = mix(0.14f), onSecondaryContainer = lerp(accent, Color.Black, 0.55f),
            tertiary = accent, onTertiary = Color.White,
            tertiaryContainer = mix(0.14f), onTertiaryContainer = lerp(accent, Color.Black, 0.55f),
            background = mix(0.018f), onBackground = M28Tokens.LightOn,
            surface = mix(0.018f), onSurface = M28Tokens.LightOn,
            surfaceVariant = mix(0.07f), onSurfaceVariant = M28Tokens.LightOnVariant,
            surfaceTint = Color.Transparent,
            surfaceContainerLowest = Color.White, surfaceContainerLow = mix(0.04f),
            surfaceContainer = mix(0.055f), surfaceContainerHigh = mix(0.08f), surfaceContainerHighest = mix(0.10f),
            outline = M28Tokens.LightOutline, outlineVariant = M28Tokens.LightOutlineVariant,
            error = Color(0xFFB0412F), onError = Color.White, errorContainer = Color(0xFFFFDAD3),
        )
    }
    val accent = lerp(accentIn, Color.White, 0.45f)
    val bg0 = if (amoled) Color.Black else M28Tokens.DarkBackground
    fun mix(t: Float) = lerp(bg0, accent, t)
    val pc = mix(0.26f)
    val onAccent = lerp(accentIn, Color.Black, 0.75f)
    return darkColorScheme(
        primary = accent, onPrimary = onAccent,
        primaryContainer = pc, onPrimaryContainer = lerp(accent, Color.White, 0.6f),
        secondary = accent, onSecondary = onAccent,
        secondaryContainer = mix(0.22f), onSecondaryContainer = lerp(accent, Color.White, 0.6f),
        tertiary = accent, onTertiary = onAccent,
        tertiaryContainer = mix(0.22f), onTertiaryContainer = lerp(accent, Color.White, 0.6f),
        background = if (amoled) Color.Black else mix(0.03f), onBackground = M28Tokens.DarkOn,
        surface = if (amoled) Color(0xFF050506) else mix(0.03f), onSurface = M28Tokens.DarkOn,
        surfaceVariant = mix(0.09f), onSurfaceVariant = M28Tokens.DarkOnVariant,
        surfaceTint = Color.Transparent,
        surfaceContainerLowest = bg0, surfaceContainerLow = mix(0.06f),
        surfaceContainer = mix(0.08f), surfaceContainerHigh = mix(0.11f), surfaceContainerHighest = mix(0.14f),
        outline = M28Tokens.DarkOutline, outlineVariant = M28Tokens.DarkOutlineVariant,
        error = Color(0xFFEFA594), onError = Color(0xFF3B0D05), errorContainer = Color(0xFF6B2015),
    )
}
