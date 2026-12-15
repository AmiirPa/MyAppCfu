package com.example.ui.calm.pagestyles

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.calm.LocalCalmPrefs
import com.example.ui.calm.ReadingStyle
import com.example.ui.calm.faDigits
import com.example.ui.theme.LocalAppThemeController

/**
 * رنگ‌های هر سبک صفحه (از روی طرح‌های تأییدشده). «حالت هانوفر» (صفحهٔ کوچک ۲۴۰×۳۲۰): متن کم‌رنگ پررنگ‌تر و خط‌های دفتر تیره‌تر.
 */
@Immutable
data class PagePalette(
    val bg: Color,
    val card: Color,
    val ink: Color,
    val mute: Color,
    val accent: Color,
    val trap: Color,
    val button: Color,
    val onButton: Color,
    val outline: Color,
    val dark: Boolean,
    val prefix: Color,
    val ending: Color,
    /** رنگ ماژیک پایان‌ها به ترتیب راهنما (دفتر ماژیک) یا رنگ نوشتهٔ پایان‌ها (بقیه). */
    val marks: List<Color>,
    val rule: Color,
    val margin: Color,
    val tipBg: Color,
    val track: Color
)

fun pagePalette(style: ReadingStyle, hanofer: Boolean): PagePalette = when (style) {
    ReadingStyle.PAGE_IDEA_CARD -> PagePalette(
        bg = Color(0xFFF2EEE8), card = Color.White, ink = Color(0xFF22252B), mute = if (hanofer) Color(0xFF4A4E55) else Color(0xFF62666D),
        accent = Color(0xFF1E7A6E), trap = Color(0xFFC4532A), button = Color(0xFF22252B), onButton = Color.White,
        outline = Color(0xFFD9D3CA), dark = false, prefix = Color(0xFF1E7A6E), ending = Color(0xFFC4532A),
        marks = listOf(Color(0xFFC4532A)), rule = Color(0xFFD9D3CA), margin = Color(0xFFD9D3CA), tipBg = Color(0xFFFFF6E6),
        track = Color(0xFFD8D2C8)
    )
    ReadingStyle.PAGE_CONJ_TABLE -> PagePalette(
        bg = Color(0xFFF5F7FA), card = Color.White, ink = Color(0xFF1F2430), mute = if (hanofer) Color(0xFF3F4652) else Color(0xFF59616E),
        accent = Color(0xFF1F6FB2), trap = Color(0xFFC4532A), button = Color(0xFF1F6FB2), onButton = Color.White,
        outline = if (hanofer) Color(0xFFB9C3CF) else Color(0xFFDDE3EA), dark = false, prefix = Color(0xFF1F6FB2), ending = Color(0xFFC4532A),
        marks = listOf(Color(0xFFC4532A)), rule = Color(0xFFDDE3EA), margin = Color(0xFFDDE3EA), tipBg = Color(0xFFFFF1EA),
        track = Color(0xFFDDE3EA)
    )
    ReadingStyle.PAGE_DARK_FOCUS -> PagePalette(
        // متن کم‌رنگ با تضاد بالا (≈۷:۱ روی زمینه)؛ در هانوفر روشن‌تر
        bg = Color(0xFF15161A), card = Color(0xFF1E2025), ink = Color(0xFFF1ECE3), mute = if (hanofer) Color(0xFFCBC4B8) else Color(0xFFADA698),
        accent = Color(0xFFE9B764), trap = Color(0xFFE9B764), button = Color(0xFFE9B764), onButton = Color(0xFF1B1406),
        outline = Color(0xFF3A3C43), dark = true, prefix = Color(0xFFE9B764), ending = Color(0xFFE9B764),
        marks = listOf(Color(0xFFE9B764)), rule = Color(0xFF3A3C43), margin = Color(0xFF3A3C43), tipBg = Color(0xFF26231C),
        track = Color(0xFF3A3C43)
    )
    ReadingStyle.PAGE_NOTEBOOK -> PagePalette(
        bg = Color(0xFFFBF5EA), card = Color(0xFFFBF5EA), ink = Color(0xFF22252B), mute = if (hanofer) Color(0xFF45413A) else Color(0xFF5B574F),
        accent = Color(0xFF22252B), trap = Color(0xFF8A5A00), button = Color(0xFF252B3A), onButton = Color.White,
        outline = Color(0xFFDCCFB8), dark = false, prefix = Color(0xFF22252B), ending = Color(0xFF22252B),
        marks = listOf(Color(0xFFFFE36E), Color(0xFFF9B8D0), Color(0xFFA8E6BF), Color(0xFFB5D8FA), Color(0xFFFFC98A), Color(0xFFD5C2F5)),
        rule = if (hanofer) Color(0xFF8FA6CC) else Color(0xFFB7C8E3), margin = if (hanofer) Color(0xFFC25B5B) else Color(0xFFD98A8A),
        tipBg = Color(0xFFFFE89A), track = Color(0xFFE6DCC8)
    )
    else -> PagePalette( // کتاب سفید
        bg = Color(0xFFFBF9F4), card = Color(0xFFFFFFFF), ink = Color(0xFF22201C), mute = if (hanofer) Color(0xFF48433B) else Color(0xFF615B52),
        accent = Color(0xFF1E6B66), trap = Color(0xFFA9471F), button = Color(0xFF1E6B66), onButton = Color.White,
        outline = Color(0xFFD9D1C3), dark = false, prefix = Color(0xFF1E6B66), ending = Color(0xFFA9471F),
        marks = listOf(Color(0xFFA9471F)), rule = Color(0xFFE9E3D8), margin = Color(0xFFE9E3D8), tipBg = Color(0xFFF6EFE6),
        track = Color(0xFFE9E3D8)
    )
}

/** رنگ‌های برنامه پیش از سبک صفحه (برگهٔ «سبک خواندن» با رنگ‌های خود برنامه باز می‌شود). */
val LocalOuterColorScheme = staticCompositionLocalOf<ColorScheme?> { null }

/** سبک صفحهٔ فعال (null: سبک‌های قبلی). */
val LocalPagePalette = staticCompositionLocalOf<PagePalette?> { null }

/**
 * قلم سبک‌های صفحه: همان قلم برنامه (فونت گوشی، یا هر قلمی که کاربر در تنظیمات گذاشته)؛ قلم جدایی تحمیل نمی‌شود.
 */
@Composable
fun pagePersianFont(): FontFamily? = MaterialTheme.typography.bodyLarge.fontFamily

/** ضریب اندازه از تنظیم «اندازهٔ متن» و «اندازهٔ متن درس» (پیش‌فرض ۱). */
@Composable
fun pageScale(): Float {
    val c = LocalAppThemeController.current
    val reading = LocalCalmPrefs.current.readingScale
    return (c.fontScale / 0.94f) * reading
}

/** ضریب فاصلهٔ سطرها از «حالت خواندن». */
@Composable
fun pageSpacing(): Float = com.example.ui.calm.rememberReadingModes().lineSpacing

/** اندازهٔ متن با ضریب کاربر؛ هرگز زیر ۱۴sp. */
fun pageSp(v: Float, scale: Float): TextUnit = (v * scale).coerceAtLeast(14f).sp

/**
 * رنگ و قلم سبک صفحه روی کل خوانندهٔ درس (سربرگ، بخش‌ها، دکمه‌ها). برای سبک‌های قبلی: بی‌تغییر.
 */
@Composable
fun PageStyleTheme(style: ReadingStyle, content: @Composable () -> Unit) {
    if (!style.isPageStyle) {
        content()
        return
    }
    val hanofer = com.example.ui.keypad.keypadModeActive()
    val paper = com.example.ui.calm.rememberReadingModes().paper
    val dark = com.example.ui.calm.readerIsDark()
    val p = remember(style, hanofer, paper, dark) { pagePaletteFor(style, hanofer, paper, dark) }
    val outer = MaterialTheme.colorScheme
    val scheme = remember(outer, p) {
        outer.copy(
            primary = p.button, onPrimary = p.onButton,
            primaryContainer = p.accent.copy(alpha = 0.16f).compositeOn(p.bg), onPrimaryContainer = p.ink,
            secondary = p.accent, onSecondary = p.onButton,
            secondaryContainer = if (p.dark) Color(0xFF2A2C32) else p.ink.copy(alpha = 0.07f).compositeOn(p.bg), onSecondaryContainer = p.ink,
            tertiary = p.trap,
            background = p.bg, onBackground = p.ink,
            surface = p.bg, onSurface = p.ink, onSurfaceVariant = p.mute,
            surfaceVariant = p.track,
            surfaceContainerLowest = p.card, surfaceContainerLow = if (p.dark) Color(0xFF1C1E23) else p.card,
            surfaceContainer = if (p.dark) Color(0xFF212329) else p.ink.copy(alpha = 0.04f).compositeOn(p.bg),
            surfaceContainerHigh = if (p.dark) Color(0xFF26282E) else p.ink.copy(alpha = 0.06f).compositeOn(p.bg),
            surfaceContainerHighest = if (p.dark) Color(0xFF2C2E35) else p.ink.copy(alpha = 0.08f).compositeOn(p.bg),
            outline = p.outline, outlineVariant = p.outline
        )
    }
    CompositionLocalProvider(
        LocalOuterColorScheme provides outer,
        LocalPagePalette provides p,
        com.example.ui.calm.LocalReaderDark provides p.dark
    ) {
        // قلم و اندازه همان تنظیم کاربر (typography دست نمی‌خورد)
        MaterialTheme(colorScheme = scheme, typography = MaterialTheme.typography, shapes = MaterialTheme.shapes) {
            Surface(color = p.bg, contentColor = p.ink, modifier = Modifier.testTag("page_style_${style.name.lowercase()}")) { content() }
        }
    }
}

/**
 * رنگ سبک با «کاغذ»: «تمرکز تیره» همیشه تیره؛ بقیه با کاغذ تیره (یا خودکار در برنامهٔ تیره) نسخهٔ تیرهٔ خودشان،
 * با «کاغذی کرم» نسخهٔ کرم، و با روشن همان رنگ طرح.
 */
fun pagePaletteFor(style: ReadingStyle, hanofer: Boolean, paper: com.example.ui.calm.ReadingPaper, appDark: Boolean): PagePalette {
    val base = pagePalette(style, hanofer)
    if (style == ReadingStyle.PAGE_DARK_FOCUS) return base
    return when (paper) {
        com.example.ui.calm.ReadingPaper.DARK -> darkVariant(base, hanofer)
        com.example.ui.calm.ReadingPaper.CREAM -> creamVariant(base)
        com.example.ui.calm.ReadingPaper.LIGHT -> base
        com.example.ui.calm.ReadingPaper.AUTO -> if (appDark) darkVariant(base, hanofer) else base
    }
}

/** روشن‌تر کردن رنگ تأکید برای زمینهٔ تیره (تضاد کافی). */
private fun Color.lift(t: Float = 0.42f): Color = Color(red + (1f - red) * t, green + (1f - green) * t, blue + (1f - blue) * t, 1f)

fun darkVariant(p: PagePalette, hanofer: Boolean): PagePalette {
    val bg = Color(0xFF16171B)
    val card = Color(0xFF1F2126)
    val acc = if (p.accent.luminanceApprox() < 0.2f) p.accent.lift(0.55f) else p.accent.lift()
    return p.copy(
        bg = bg, card = card, ink = Color(0xFFF1ECE3), mute = if (hanofer) Color(0xFFCBC4B8) else Color(0xFFB3AC9F),
        accent = acc, trap = p.trap.lift(), button = acc, onButton = Color(0xFF14161A),
        outline = Color(0xFF3A3C43), dark = true, prefix = p.prefix.lift(0.55f), ending = p.ending.lift(),
        marks = p.marks.map { it.copy(alpha = 0.42f).compositeOn(card) },
        rule = Color(0xFF2E3138), margin = Color(0xFF6B3A3A), tipBg = Color(0xFF2A2720), track = Color(0xFF3A3C43)
    )
}

fun creamVariant(p: PagePalette): PagePalette = p.copy(
    bg = Color(0xFFF6EEDC), card = Color(0xFFFBF5E8), ink = Color(0xFF2B2418), mute = Color(0xFF5E5444),
    outline = Color(0xFFDCCDB0), rule = if (p.rule == p.outline) Color(0xFFDCCDB0) else p.rule, track = Color(0xFFE6DAC0),
    dark = false
)

private fun Color.luminanceApprox(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue

private fun Color.compositeOn(bg: Color): Color {
    val a = alpha
    return Color(red * a + bg.red * (1 - a), green * a + bg.green * (1 - a), blue * a + bg.blue * (1 - a), 1f)
}

private fun Typography.withFamily(ff: FontFamily): Typography {
    fun TextStyle.f() = copy(fontFamily = ff)
    return copy(
        displayLarge = displayLarge.f(), displayMedium = displayMedium.f(), displaySmall = displaySmall.f(),
        headlineLarge = headlineLarge.f(), headlineMedium = headlineMedium.f(), headlineSmall = headlineSmall.f(),
        titleLarge = titleLarge.f(), titleMedium = titleMedium.f(), titleSmall = titleSmall.f(),
        bodyLarge = bodyLarge.f(), bodyMedium = bodyMedium.f(), bodySmall = bodySmall.f(),
        labelLarge = labelLarge.f(), labelMedium = labelMedium.f(), labelSmall = labelSmall.f()
    )
}

/** نوار نازک پیشرفت سبک‌های صفحه (به‌جای نشانگر قطعه‌قطعه)؛ لمس = فهرست بخش‌ها. بی‌حرکت. */
@Composable
fun PageProgressBar(current: Int, count: Int, finished: Boolean, modifier: Modifier = Modifier, height: Dp = 5.dp, onClick: (() -> Unit)? = null) {
    val p = LocalPagePalette.current ?: return
    val frac = if (count <= 0) 0f else if (finished) 1f else ((current + 1).toFloat() / count).coerceIn(0f, 1f)
    Box(
        modifier
            .fillMaxWidth()
            .heightIn(min = 24.dp)
            .then(if (onClick != null) Modifier.clickable(onClickLabel = "فهرست بخش‌ها") { onClick() } else Modifier)
            .semantics { contentDescription = "بخش ${faDigits(current + 1)} از ${faDigits(count)}" }
            .testTag("page_progress"),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(height)).background(p.track)) {
            // راست‌به‌چپ: پر شدن از راست (شروع)
            Box(Modifier.fillMaxWidth(frac).fillMaxHeight().align(Alignment.CenterStart).clip(RoundedCornerShape(height)).background(if (p.dark) p.accent else p.accent))
        }
    }
}
