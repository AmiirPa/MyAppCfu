package ir.konkur.planner.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb

/**
 * طرح رنگ کامل Material 3 از یک رنگ پایه ([Tonal]): همهٔ سطح‌ها از نقش‌های surfaceContainer*،
 * تأکیدها فقط از اصلی/دوم/سوم. [black] = شب مشکی خالص.
 */
fun tonalColorScheme(seed: Color, dark: Boolean, black: Boolean = false): ColorScheme {
    val r = Tonal.roles(seed.toArgb(), dark, black && dark)
    fun c(i: Int) = Color(i)
    return if (!dark) lightColorScheme(
        primary = c(r.primary), onPrimary = c(r.onPrimary), primaryContainer = c(r.primaryContainer),
        onPrimaryContainer = c(r.onPrimaryContainer), inversePrimary = c(r.inversePrimary),
        secondary = c(r.secondary), onSecondary = c(r.onSecondary), secondaryContainer = c(r.secondaryContainer),
        onSecondaryContainer = c(r.onSecondaryContainer),
        tertiary = c(r.tertiary), onTertiary = c(r.onTertiary), tertiaryContainer = c(r.tertiaryContainer),
        onTertiaryContainer = c(r.onTertiaryContainer),
        background = c(r.background), onBackground = c(r.onBackground), surface = c(r.surface), onSurface = c(r.onSurface),
        surfaceVariant = c(r.surfaceVariant), onSurfaceVariant = c(r.onSurfaceVariant), surfaceTint = c(r.primary),
        inverseSurface = c(r.inverseSurface), inverseOnSurface = c(r.inverseOnSurface),
        error = c(r.error), onError = c(r.onError), errorContainer = c(r.errorContainer), onErrorContainer = c(r.onErrorContainer),
        outline = c(r.outline), outlineVariant = c(r.outlineVariant), scrim = Color.Black,
        surfaceBright = c(r.surfaceBright), surfaceDim = c(r.surfaceDim),
        surfaceContainerLowest = c(r.surfaceContainerLowest), surfaceContainerLow = c(r.surfaceContainerLow),
        surfaceContainer = c(r.surfaceContainer), surfaceContainerHigh = c(r.surfaceContainerHigh),
        surfaceContainerHighest = c(r.surfaceContainerHighest)
    ) else darkColorScheme(
        primary = c(r.primary), onPrimary = c(r.onPrimary), primaryContainer = c(r.primaryContainer),
        onPrimaryContainer = c(r.onPrimaryContainer), inversePrimary = c(r.inversePrimary),
        secondary = c(r.secondary), onSecondary = c(r.onSecondary), secondaryContainer = c(r.secondaryContainer),
        onSecondaryContainer = c(r.onSecondaryContainer),
        tertiary = c(r.tertiary), onTertiary = c(r.onTertiary), tertiaryContainer = c(r.tertiaryContainer),
        onTertiaryContainer = c(r.onTertiaryContainer),
        background = c(r.background), onBackground = c(r.onBackground), surface = c(r.surface), onSurface = c(r.onSurface),
        surfaceVariant = c(r.surfaceVariant), onSurfaceVariant = c(r.onSurfaceVariant), surfaceTint = c(r.primary),
        inverseSurface = c(r.inverseSurface), inverseOnSurface = c(r.inverseOnSurface),
        error = c(r.error), onError = c(r.onError), errorContainer = c(r.errorContainer), onErrorContainer = c(r.onErrorContainer),
        outline = c(r.outline), outlineVariant = c(r.outlineVariant), scrim = Color.Black,
        surfaceBright = c(r.surfaceBright), surfaceDim = c(r.surfaceDim),
        surfaceContainerLowest = c(r.surfaceContainerLowest), surfaceContainerLow = c(r.surfaceContainerLow),
        surfaceContainer = c(r.surfaceContainer), surfaceContainerHigh = c(r.surfaceContainerHigh),
        surfaceContainerHighest = c(r.surfaceContainerHighest)
    )
}

/** رنگ پویا (Material You) در شب مشکی: فقط سطح‌ها مشکی‌تر می‌شوند. */
fun ColorScheme.blackSurfaces(): ColorScheme = copy(
    background = Color.Black, surface = Color.Black, surfaceDim = Color.Black, surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0E0E10), surfaceContainer = Color(0xFF141416),
    surfaceContainerHigh = Color(0xFF1C1C1F), surfaceContainerHighest = Color(0xFF242428)
)

/**
 * رنگ یک درس، هماهنگ با طرح فعلی: فام کمی به‌سوی رنگ اصلی می‌چرخد و تُن برای نقطه/آیکون کوچک روی
 * سطح تنظیم می‌شود (روز ۴۵، شب ۷۵). فقط برای نقطه‌ها، آیکون‌ها و نوارهای باریک؛ هیچ‌وقت زمینهٔ کارت.
 */
@Composable
@ReadOnlyComposable
fun Color.harmonized(): Color {
    val cs = MaterialTheme.colorScheme
    val dark = cs.surface.luminance() < 0.5f
    return harmonizedWith(cs.primary, dark)
}

private val harmonyCache = java.util.concurrent.ConcurrentHashMap<Long, Int>()

/** همان [harmonized] بیرون از Compose (ویجت‌ها، اعلان‌ها). */
fun Color.harmonizedWith(primary: Color, dark: Boolean): Color {
    val a = toArgb(); val p = primary.toArgb()
    val key = (a.toLong() shl 32) xor (p.toLong() and 0xFFFFFFFFL) xor (if (dark) 1L shl 63 else 0L)
    return Color(harmonyCache.getOrPut(key) { Tonal.harmonize(a, p, dark) })
}

/** کمک‌کار هماهنگ‌سازی برای جاهایی که با `with(HarmonyHelper)` صدا می‌زنند. */
object HarmonyHelper {
    fun Color.harmonizedFor(primary: Color, dark: Boolean): Color = harmonizedWith(primary, dark)
}
