package com.example.justplanner.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.justplanner.data.AppPreferencesState
import com.example.justplanner.data.ColorPalettePreset
import com.example.justplanner.data.ThemeMode
import com.example.justplanner.util.FontRegistry

val LocalAppPreferences = staticCompositionLocalOf { AppPreferencesState() }
val LocalIsDark = staticCompositionLocalOf { false }

// design kit corner rule: normal pieces 8–12dp; only hero/sheet surfaces go to 16dp.
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp)
)
private fun buildTypography(fontFamily: FontFamily): Typography {
    val displayLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 46.sp)
    val displayMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 40.sp)
    val displaySmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 36.sp)
    val headlineLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 34.sp)
    val headlineMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp)
    val headlineSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 30.sp)
    val titleLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 27.sp)
    val titleMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp)
    val titleSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 21.sp)
    val bodyLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 25.sp)
    val bodyMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 13.5.sp, lineHeight = 22.sp)
    val bodySmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 19.sp)
    val labelLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 19.sp)
    val labelMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = 11.5.sp, lineHeight = 16.sp)
    val labelSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = 10.5.sp, lineHeight = 15.sp)

    return Typography(
        displayLarge = displayLarge,
        displayMedium = displayMedium,
        displaySmall = displaySmall,
        headlineLarge = headlineLarge,
        headlineMedium = headlineMedium,
        headlineSmall = headlineSmall,
        titleLarge = titleLarge,
        titleMedium = titleMedium,
        titleSmall = titleSmall,
        bodyLarge = bodyLarge,
        bodyMedium = bodyMedium,
        bodySmall = bodySmall,
        labelLarge = labelLarge,
        labelMedium = labelMedium,
        labelSmall = labelSmall
    )
}

private fun paletteToLightScheme(preset: ColorPalettePreset) = run {
    val primary = Color(preset.primaryHex)
    val secondary = Color(preset.secondaryHex)
    val tertiary = Color(preset.tertiaryHex)
    val tintBase = Color(preset.surfaceTintHex)

    lightColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = lerp(primary, Color.White, 0.86f),
        onPrimaryContainer = lerp(primary, Color(0xFF091017), 0.74f),
        secondary = secondary,
        onSecondary = Color.White,
        secondaryContainer = lerp(secondary, Color.White, 0.86f),
        onSecondaryContainer = lerp(secondary, Color(0xFF091017), 0.76f),
        tertiary = tertiary,
        onTertiary = Color.White,
        tertiaryContainer = lerp(tertiary, Color.White, 0.86f),
        onTertiaryContainer = lerp(tertiary, Color(0xFF091017), 0.76f),
        error = Color(0xFFDC2626),
        onError = Color.White,
        errorContainer = Color(0xFFFEE2E2),
        onErrorContainer = Color(0xFF7F1D1D),
        background = tintBase,
        onBackground = Color(0xFF0F172A),
        surface = lerp(tintBase, Color.White, 0.75f),
        onSurface = Color(0xFF0F172A),
        surfaceVariant = lerp(primary, Color(0xFFF1F5F9), 0.90f),
        onSurfaceVariant = Color(0xFF334155),
        surfaceBright = Color.White,
        surfaceDim = lerp(primary, Color(0xFFE2E8F0), 0.88f),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = lerp(primary, Color(0xFFF8FAFC), 0.95f),
        surfaceContainer = lerp(primary, Color(0xFFF1F5F9), 0.92f),
        surfaceContainerHigh = lerp(primary, Color(0xFFE9EFF5), 0.88f),
        surfaceContainerHighest = lerp(primary, Color(0xFFE2E8F0), 0.84f),
        outline = Color(0xFFCBD5E1),
        outlineVariant = Color(0xFFE2E8F0)
    )
}

private fun paletteToDarkScheme(preset: ColorPalettePreset) = run {
    val primaryBase = Color(preset.primaryHex)
    val secondaryBase = Color(preset.secondaryHex)
    val tertiaryBase = Color(preset.tertiaryHex)

    darkColorScheme(
        primary = lerp(primaryBase, Color.White, 0.45f),
        onPrimary = Color(0xFF071513),
        primaryContainer = lerp(primaryBase, Color(0xFF161B22), 0.65f),
        onPrimaryContainer = Color(0xFFE6FFFA),
        secondary = lerp(secondaryBase, Color.White, 0.40f),
        onSecondary = Color(0xFF1A1203),
        secondaryContainer = lerp(secondaryBase, Color(0xFF161B22), 0.68f),
        onSecondaryContainer = Color(0xFFFEF3C7),
        tertiary = lerp(tertiaryBase, Color.White, 0.42f),
        onTertiary = Color(0xFF04201E),
        tertiaryContainer = lerp(tertiaryBase, Color(0xFF161B22), 0.68f),
        onTertiaryContainer = Color(0xFFE0F2FE),
        error = Color(0xFFF87171),
        onError = Color(0xFF450A0A),
        errorContainer = Color(0xFF991B1B),
        onErrorContainer = Color(0xFFFEE2E2),
        background = Color(0xFF0D1117),
        onBackground = Color(0xFFF0F6FC),
        surface = Color(0xFF161B22),
        onSurface = Color(0xFFF0F6FC),
        surfaceVariant = Color(0xFF21262D),
        onSurfaceVariant = Color(0xFFC9D1D9),
        surfaceDim = Color(0xFF090D12),
        surfaceBright = Color(0xFF2D333B),
        surfaceContainerLowest = Color(0xFF06090E),
        surfaceContainerLow = Color(0xFF11161D),
        surfaceContainer = Color(0xFF161B22),
        surfaceContainerHigh = Color(0xFF1F242C),
        surfaceContainerHighest = Color(0xFF2D333B),
        outline = Color(0xFF30363D),
        outlineVariant = Color(0xFF21262D)
    )
}
@Composable
fun YarFarhangianTheme(
    prefs: AppPreferencesState = AppPreferencesState(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val useDark = when (prefs.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = remember(useDark, prefs.dynamicColorEnabled, prefs.palette) {
        if (prefs.dynamicColorEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            if (useDark) paletteToDarkScheme(prefs.palette) else paletteToLightScheme(prefs.palette)
        }
    }

    val fontFamily = remember(prefs.appFont, prefs.customFontPath) {
        FontRegistry.getComposeFontFamily(context, prefs.appFont, prefs.customFontPath)
    }
    val customTypography = remember(fontFamily) { buildTypography(fontFamily) }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalAppPreferences provides prefs,
        LocalIsDark provides useDark
    ) {
        // Stable MaterialTheme only as the token carrier (no Expressive alpha); motion comes from JpSprings.
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = AppShapes,
            typography = customTypography,
            content = content
        )
    }
}
