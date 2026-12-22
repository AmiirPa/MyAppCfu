package com.example.ui.calm

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.calm.reading.ArabicAwareText as Text
import com.example.ui.keypad.keypadFocusRing

/*
 * visual-redesign: سه ظاهر تازه در «ظاهر و چیدمان» (صفحهٔ کتاب، کاشی نرم، پررنگ و خوانا).
 * فقط شیوهٔ کشیدن عوض می‌شود: رنگ‌ها، گوشه‌ها، قاب‌ها، سرتیتر گام، نوار پیشرفت و هویت هر نوع بخش
 * (متن کتاب، راه حل، تمرینی، نمودار، «خیلی ساده»، «بیشتر»). هیچ متن، در، تنظیم یا عددی حذف یا عوض نمی‌شود؛
 * «آرام» و بقیهٔ ظاهرهای قبلی دست‌نخورده‌اند (LocalLookSkin برایشان null است).
 * متن همه‌جا ≥ ۱۴sp، آیکون‌ها برداری، بی‌حرکت حلقه‌ای؛ باز/بسته شدن با «کاهش حرکت» بی‌انیمیشن.
 */

enum class SkinKind { PAGE, TILES, BOLD }

/*
 * looks-10: ده ظاهر «مطالعه‌محور» روی همین سیستم پوسته. هر پوسته از چند انتخاب ساخته می‌شود (رنگ، سرتیتر گام، قاب بلوک،
 * نوار پیشرفت) به‌علاوهٔ چند کمک خواندن: ستون باریک، تمرکز، متن عادی کم‌رنگ‌تر برای مرور، کلمه‌های کلیدی به رنگ پوسته،
 * بلوک‌های برجسته (راه حل برای مرور، تمرینی برای تست‌زنی)، بی‌آیکون/بی‌کارت. سه پوستهٔ قبلی دقیقاً همان مقدارهای قبلی را دارند.
 */
enum class SkinPalette { PAGE, TILES, BOLD, PRINT, SEPIA, NIGHT, LARGE, NARROW, FOCUS, REVIEW, QUIZ, MONO, AAA }

/** سرتیتر گام: دایرهٔ عدد، کپسول، مربع پُر، ساده (برچسب کوچک + عنوان + خط)، کتابی (وسط‌چین). */
enum class SkinHeader { CIRCLE, PILL, SQUARE, PLAIN, BOOK }

/** قاب بلوک‌ها: نوار کنار، کاشی گرد، نوار سربرگ پُر، فقط خط بالای بلوک، قاب نازک بی‌زمینه. */
enum class SkinFrame { EDGE_BAR, TILE, BAND, RULE, OUTLINE }

/** نوار پیشرفت درس: خط، نقطه‌ها، قطعه‌ها، خط مویی، شمارهٔ «۳ / ۱۰» با خط مویی. */
enum class SkinBar { LINE, DOTS, SEGMENTS, HAIRLINE, COUNT }

@Immutable
data class LookSkin(
    val kind: SkinKind,
    /** گوشهٔ کارت‌های عمومی (امروز، درس‌ها، گروه‌ها). */
    val cardRadius: Dp,
    /** ضخامت قاب کارت عمومی؛ ۰ = بی‌قاب. */
    val cardBorder: Dp,
    /** سایهٔ نرم کارت عمومی. */
    val cardShadow: Dp,
    /** گوشهٔ دکمه‌ها. */
    val buttonRadius: Dp,
    /** اندازه و فاصلهٔ سطر متن درس (sp در مقیاس ۱). */
    val bodySize: Float,
    val bodyLine: Float,
    /** اندازهٔ عنوان گام. */
    val titleSize: Float,
    val palette: SkinPalette = when (kind) { SkinKind.PAGE -> SkinPalette.PAGE; SkinKind.TILES -> SkinPalette.TILES; SkinKind.BOLD -> SkinPalette.BOLD },
    val header: SkinHeader = when (kind) { SkinKind.PAGE -> SkinHeader.CIRCLE; SkinKind.TILES -> SkinHeader.PILL; SkinKind.BOLD -> SkinHeader.SQUARE },
    val frame: SkinFrame = when (kind) { SkinKind.PAGE -> SkinFrame.EDGE_BAR; SkinKind.TILES -> SkinFrame.TILE; SkinKind.BOLD -> SkinFrame.BAND },
    val bar: SkinBar = when (kind) { SkinKind.PAGE -> SkinBar.LINE; SkinKind.TILES -> SkinBar.DOTS; SkinKind.BOLD -> SkinBar.SEGMENTS },
    /** آیکون برداری در سربرگ بلوک‌ها و نوار پایین («بی‌حواس‌پرتی»: false). */
    val icons: Boolean = true,
    /** کارت‌های عمومی بی‌زمینه و بی‌قاب، فقط خط نازک (مثل «فقط متن»). */
    val flat: Boolean = false,
    /** بیشینهٔ طول سطر متن درس به حرف (۰ = تمام پهنا)؛ ستون در وسط. */
    val columnChars: Int = 0,
    /** «تمرکز» همیشه روشن (یک تکه پررنگ، بقیه کم‌رنگ). */
    val focus: Boolean = false,
    /** متن عادی درس با رنگ فرعی تا عنوان‌ها، کلمه‌های کلیدی و راه حل بیشتر دیده شوند. */
    val mutedBody: Boolean = false,
    /** کلمه‌های کلیدی به رنگ سوم پوسته (نه رنگ درس). */
    val keyTerms: Boolean = false,
    /** این نوع بلوک‌ها با قاب پررنگ (نوار سربرگ پُر) کشیده می‌شوند. */
    val emphasize: Set<SkinBlock> = emptySet(),
    /** همیشه تیره (حتی وقتی گوشی روشن است). */
    val alwaysDark: Boolean = false,
    /** پهنای نوار کنار بلوک در قاب EDGE_BAR. */
    val edgeBar: Dp = 3.dp
) {
    val cardShape: Shape = RoundedCornerShape(cardRadius)
    val buttonShape: Shape = if (kind == SkinKind.TILES) RoundedCornerShape(percent = 50) else RoundedCornerShape(buttonRadius)
}

private val PageSkin = LookSkin(SkinKind.PAGE, cardRadius = 6.dp, cardBorder = 1.dp, cardShadow = 0.dp, buttonRadius = 10.dp, bodySize = 19f, bodyLine = 36f, titleSize = 24f)
private val TilesSkin = LookSkin(SkinKind.TILES, cardRadius = 26.dp, cardBorder = 0.dp, cardShadow = 3.dp, buttonRadius = 28.dp, bodySize = 18f, bodyLine = 33f, titleSize = 23f)
private val BoldSkin = LookSkin(SkinKind.BOLD, cardRadius = 6.dp, cardBorder = 2.dp, cardShadow = 0.dp, buttonRadius = 6.dp, bodySize = 18.5f, bodyLine = 33f, titleSize = 22f)

// looks-10: ده ظاهر مطالعه‌محور
private val PrintSkin = LookSkin(SkinKind.PAGE, cardRadius = 2.dp, cardBorder = 1.dp, cardShadow = 0.dp, buttonRadius = 4.dp, bodySize = 18.5f, bodyLine = 35f, titleSize = 23f,
    palette = SkinPalette.PRINT, header = SkinHeader.BOOK, frame = SkinFrame.OUTLINE, bar = SkinBar.COUNT, keyTerms = true)
private val SepiaSkin = LookSkin(SkinKind.PAGE, cardRadius = 8.dp, cardBorder = 1.dp, cardShadow = 0.dp, buttonRadius = 10.dp, bodySize = 19.5f, bodyLine = 38f, titleSize = 23f,
    palette = SkinPalette.SEPIA, header = SkinHeader.CIRCLE, frame = SkinFrame.EDGE_BAR, bar = SkinBar.LINE)
private val NightSkin = LookSkin(SkinKind.PAGE, cardRadius = 8.dp, cardBorder = 1.dp, cardShadow = 0.dp, buttonRadius = 10.dp, bodySize = 18.5f, bodyLine = 35f, titleSize = 22f,
    palette = SkinPalette.NIGHT, header = SkinHeader.PLAIN, frame = SkinFrame.EDGE_BAR, bar = SkinBar.LINE, alwaysDark = true)
private val LargeReadSkin = LookSkin(SkinKind.TILES, cardRadius = 18.dp, cardBorder = 0.dp, cardShadow = 2.dp, buttonRadius = 24.dp, bodySize = 21.5f, bodyLine = 41f, titleSize = 25f,
    palette = SkinPalette.LARGE, header = SkinHeader.SQUARE, frame = SkinFrame.TILE, bar = SkinBar.COUNT)
private val NarrowSkin = LookSkin(SkinKind.PAGE, cardRadius = 6.dp, cardBorder = 1.dp, cardShadow = 0.dp, buttonRadius = 10.dp, bodySize = 16.5f, bodyLine = 31f, titleSize = 21f,
    palette = SkinPalette.NARROW, header = SkinHeader.CIRCLE, frame = SkinFrame.EDGE_BAR, bar = SkinBar.DOTS, columnChars = 60)
private val FocusSkin = LookSkin(SkinKind.PAGE, cardRadius = 8.dp, cardBorder = 1.dp, cardShadow = 0.dp, buttonRadius = 10.dp, bodySize = 18.5f, bodyLine = 35f, titleSize = 22f,
    palette = SkinPalette.FOCUS, header = SkinHeader.PILL, frame = SkinFrame.EDGE_BAR, bar = SkinBar.SEGMENTS, focus = true)
private val ReviewSkin = LookSkin(SkinKind.BOLD, cardRadius = 6.dp, cardBorder = 1.dp, cardShadow = 0.dp, buttonRadius = 6.dp, bodySize = 17.5f, bodyLine = 32f, titleSize = 23f,
    palette = SkinPalette.REVIEW, header = SkinHeader.SQUARE, frame = SkinFrame.EDGE_BAR, bar = SkinBar.SEGMENTS, mutedBody = true, keyTerms = true,
    emphasize = setOf(SkinBlock.BOOK_EXAMPLE, SkinBlock.SUMMARY, SkinBlock.TRAP), edgeBar = 5.dp)
private val QuizSkin = LookSkin(SkinKind.TILES, cardRadius = 16.dp, cardBorder = 0.dp, cardShadow = 2.dp, buttonRadius = 24.dp, bodySize = 16f, bodyLine = 28f, titleSize = 20f,
    palette = SkinPalette.QUIZ, header = SkinHeader.PILL, frame = SkinFrame.TILE, bar = SkinBar.DOTS, emphasize = setOf(SkinBlock.PRACTICE, SkinBlock.CHECK))
private val PlainSkin = LookSkin(SkinKind.PAGE, cardRadius = 0.dp, cardBorder = 0.dp, cardShadow = 0.dp, buttonRadius = 8.dp, bodySize = 18f, bodyLine = 34f, titleSize = 22f,
    palette = SkinPalette.MONO, header = SkinHeader.PLAIN, frame = SkinFrame.RULE, bar = SkinBar.HAIRLINE, icons = false, flat = true)
private val HighContrastSkin = LookSkin(SkinKind.BOLD, cardRadius = 4.dp, cardBorder = 2.dp, cardShadow = 0.dp, buttonRadius = 4.dp, bodySize = 19f, bodyLine = 35f, titleSize = 23f,
    palette = SkinPalette.AAA, header = SkinHeader.SQUARE, frame = SkinFrame.BAND, bar = SkinBar.SEGMENTS)

/** پوستهٔ هر ظاهر؛ ظاهرهای قبلی (آرام، فشرده، کارت بزرگ، فقط متن) پوسته ندارند و همان کشیدن قبلی را دارند. */
val AppLook.skin: LookSkin?
    get() = when (this) {
        AppLook.PAGE -> PageSkin
        AppLook.TILES -> TilesSkin
        AppLook.BOLD -> BoldSkin
        AppLook.PRINT -> PrintSkin
        AppLook.SEPIA -> SepiaSkin
        AppLook.NIGHT_DIM -> NightSkin
        AppLook.LARGE_READ -> LargeReadSkin
        AppLook.NARROW -> NarrowSkin
        AppLook.FOCUS -> FocusSkin
        AppLook.REVIEW -> ReviewSkin
        AppLook.QUIZ -> QuizSkin
        AppLook.PLAIN -> PlainSkin
        AppLook.HIGH_CONTRAST -> HighContrastSkin
        else -> null
    }

/** پوستهٔ فعلی (CalmTheme فراهمش می‌کند). */
val LocalLookSkin = staticCompositionLocalOf<LookSkin?> { null }

/** نمودار داخل یک بلوک پوسته‌دار: قاب و سرتیتر «نمودار» خودش را نمی‌کشد (بی‌قاب‌در‌قاب). */
val LocalBareDiagram = staticCompositionLocalOf { false }

@Composable
@ReadOnlyComposable
fun lookSkin(): LookSkin? = LocalLookSkin.current

/* ───────────── رنگ‌ها (AA در AppLookTest.skinColoursMeetAA) ───────────── */

/** رنگ‌های خود هر ظاهر تازه؛ انتخاب «رنگ» برای ظاهرهای قبلی می‌ماند. */
fun LookSkin.scheme(dark: Boolean): ColorScheme = when (palette) {
    SkinPalette.PAGE -> if (!dark) lightColorScheme(
        primary = Color(0xFF1E4D6B), onPrimary = Color.White,
        primaryContainer = Color(0xFFD9E6EE), onPrimaryContainer = Color(0xFF0F2E42),
        secondary = Color(0xFF6E5326), onSecondary = Color.White,
        secondaryContainer = Color(0xFFF0E3C8), onSecondaryContainer = Color(0xFF3D2C0F),
        tertiary = Color(0xFF9C3F24), onTertiary = Color.White,
        tertiaryContainer = Color(0xFFF7DDD3), onTertiaryContainer = Color(0xFF4A1A0C),
        background = Color(0xFFF6F1E7), onBackground = Color(0xFF22201B),
        surface = Color(0xFFFBF8F1), onSurface = Color(0xFF22201B),
        surfaceVariant = Color(0xFFECE5D6), onSurfaceVariant = Color(0xFF575043),
        surfaceContainerLowest = Color(0xFFFFFCF6), surfaceContainerLow = Color(0xFFF9F4EA),
        surfaceContainer = Color(0xFFF2ECDF), surfaceContainerHigh = Color(0xFFECE5D6),
        surfaceContainerHighest = Color(0xFFE5DDCC),
        outline = Color(0xFF8C8270), outlineVariant = Color(0xFFD9D0BE),
        surfaceTint = Color.Transparent
    ) else darkColorScheme(
        primary = Color(0xFF9CC3DE), onPrimary = Color(0xFF0A2638),
        primaryContainer = Color(0xFF23465E), onPrimaryContainer = Color(0xFFD4E6F3),
        secondary = Color(0xFFD9BF8C), onSecondary = Color(0xFF2E220B),
        secondaryContainer = Color(0xFF4A3B1F), onSecondaryContainer = Color(0xFFF2E3C4),
        tertiary = Color(0xFFF0A487), onTertiary = Color(0xFF4A1A0C),
        tertiaryContainer = Color(0xFF5C2A1A), onTertiaryContainer = Color(0xFFFBDCD0),
        background = Color(0xFF15130F), onBackground = Color(0xFFEDE6D8),
        surface = Color(0xFF1B1915), onSurface = Color(0xFFEDE6D8),
        surfaceVariant = Color(0xFF2C2822), onSurfaceVariant = Color(0xFFC2B8A6),
        surfaceContainerLowest = Color(0xFF110F0C), surfaceContainerLow = Color(0xFF1E1B17),
        surfaceContainer = Color(0xFF24211C), surfaceContainerHigh = Color(0xFF2C2822),
        surfaceContainerHighest = Color(0xFF35302A),
        outline = Color(0xFF8D8473), outlineVariant = Color(0xFF3E3830),
        surfaceTint = Color.Transparent
    )
    SkinPalette.TILES -> if (!dark) lightColorScheme(
        primary = Color(0xFF3F4CC0), onPrimary = Color.White,
        primaryContainer = Color(0xFFE0E4FF), onPrimaryContainer = Color(0xFF1B2378),
        secondary = Color(0xFF0B6E61), onSecondary = Color.White,
        secondaryContainer = Color(0xFFD6F3EC), onSecondaryContainer = Color(0xFF003D34),
        tertiary = Color(0xFF7A43C4), onTertiary = Color.White,
        tertiaryContainer = Color(0xFFEEE3FC), onTertiaryContainer = Color(0xFF3A1670),
        background = Color(0xFFEEF1F7), onBackground = Color(0xFF1A1D29),
        surface = Color(0xFFFFFFFF), onSurface = Color(0xFF1A1D29),
        surfaceVariant = Color(0xFFE6EAF3), onSurfaceVariant = Color(0xFF4A5166),
        surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF7F8FC),
        surfaceContainer = Color(0xFFEFF2F8), surfaceContainerHigh = Color(0xFFE6EAF3),
        surfaceContainerHighest = Color(0xFFDDE2EE),
        outline = Color(0xFF7C8296), outlineVariant = Color(0xFFD5DAE6),
        surfaceTint = Color.Transparent
    ) else darkColorScheme(
        primary = Color(0xFFA9B3FF), onPrimary = Color(0xFF1B2378),
        primaryContainer = Color(0xFF2F3A9E), onPrimaryContainer = Color(0xFFE0E4FF),
        secondary = Color(0xFF6FD8C4), onSecondary = Color(0xFF003D34),
        secondaryContainer = Color(0xFF0F4A41), onSecondaryContainer = Color(0xFFCFF5EC),
        tertiary = Color(0xFFCDB0F5), onTertiary = Color(0xFF3A1670),
        tertiaryContainer = Color(0xFF4A2A7A), onTertiaryContainer = Color(0xFFEEE3FC),
        background = Color(0xFF11131B), onBackground = Color(0xFFE6E8F2),
        surface = Color(0xFF1A1D28), onSurface = Color(0xFFE6E8F2),
        surfaceVariant = Color(0xFF262A3A), onSurfaceVariant = Color(0xFFB4BACB),
        surfaceContainerLowest = Color(0xFF0D0F15), surfaceContainerLow = Color(0xFF1A1D28),
        surfaceContainer = Color(0xFF1E2230), surfaceContainerHigh = Color(0xFF262A3A),
        surfaceContainerHighest = Color(0xFF2F3445),
        outline = Color(0xFF7E8499), outlineVariant = Color(0xFF343A4C),
        surfaceTint = Color.Transparent
    )
    SkinPalette.BOLD -> if (!dark) lightColorScheme(
        primary = Color(0xFF0B57A4), onPrimary = Color.White,
        primaryContainer = Color(0xFFDCEBFA), onPrimaryContainer = Color(0xFF062B52),
        secondary = Color(0xFF9A4F00), onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFE7B8), onSecondaryContainer = Color(0xFF3D2300),
        tertiary = Color(0xFF00695C), onTertiary = Color.White,
        tertiaryContainer = Color(0xFFCDEFEA), onTertiaryContainer = Color(0xFF00332D),
        background = Color(0xFFFFFFFF), onBackground = Color(0xFF0B1220),
        surface = Color(0xFFFFFFFF), onSurface = Color(0xFF0B1220),
        surfaceVariant = Color(0xFFE5E8EC), onSurfaceVariant = Color(0xFF353E4D),
        surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF6F7F9),
        surfaceContainer = Color(0xFFEEF0F3), surfaceContainerHigh = Color(0xFFE5E8EC),
        surfaceContainerHighest = Color(0xFFDADEE4),
        outline = Color(0xFF4A5363), outlineVariant = Color(0xFFC3C9D2),
        surfaceTint = Color.Transparent
    ) else darkColorScheme(
        primary = Color(0xFF7DB8FF), onPrimary = Color(0xFF00213F),
        primaryContainer = Color(0xFF0F3A66), onPrimaryContainer = Color(0xFFDCEBFA),
        secondary = Color(0xFFFFC233), onSecondary = Color(0xFF2A1A00),
        secondaryContainer = Color(0xFF4A3500), onSecondaryContainer = Color(0xFFFFE7B8),
        tertiary = Color(0xFF4DD0C0), onTertiary = Color(0xFF00332D),
        tertiaryContainer = Color(0xFF00413A), onTertiaryContainer = Color(0xFFCDEFEA),
        background = Color(0xFF0B0D10), onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF0B0D10), onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF232831), onSurfaceVariant = Color(0xFFC9D1DC),
        surfaceContainerLowest = Color(0xFF000000), surfaceContainerLow = Color(0xFF14171C),
        surfaceContainer = Color(0xFF1B1F26), surfaceContainerHigh = Color(0xFF232831),
        surfaceContainerHighest = Color(0xFF2C323D),
        outline = Color(0xFF9AA4B2), outlineVariant = Color(0xFF3A414C),
        surfaceTint = Color.Transparent
    )
    SkinPalette.PRINT -> if (!dark) lightColorScheme(primary = Color(0xFF1A1A1A), onPrimary = Color(0xFFFFFFFF), primaryContainer = Color(0xFFECECEC), onPrimaryContainer = Color(0xFF111111), secondary = Color(0xFF3D3D3D), onSecondary = Color(0xFFFFFFFF), secondaryContainer = Color(0xFFEEEEEE), onSecondaryContainer = Color(0xFF1A1A1A), tertiary = Color(0xFF1B4F9C), onTertiary = Color(0xFFFFFFFF), tertiaryContainer = Color(0xFFE3ECF8), onTertiaryContainer = Color(0xFF0D2A55), background = Color(0xFFFFFFFF), onBackground = Color(0xFF111111), surface = Color(0xFFFFFFFF), onSurface = Color(0xFF111111), surfaceVariant = Color(0xFFEEEEEE), onSurfaceVariant = Color(0xFF474747), surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFFAFAFA), surfaceContainer = Color(0xFFF4F4F4), surfaceContainerHigh = Color(0xFFEEEEEE), surfaceContainerHighest = Color(0xFFE6E6E6), outline = Color(0xFF5E5E5E), outlineVariant = Color(0xFFD0D0D0), error = Color(0xFFA8261E), onError = Color(0xFFFFFFFF), surfaceTint = Color.Transparent)
        else darkColorScheme(primary = Color(0xFFE8E8E8), onPrimary = Color(0xFF111111), primaryContainer = Color(0xFF2E2E2E), onPrimaryContainer = Color(0xFFEDEDED), secondary = Color(0xFFCFCFCF), onSecondary = Color(0xFF111111), secondaryContainer = Color(0xFF333333), onSecondaryContainer = Color(0xFFEDEDED), tertiary = Color(0xFF9CC0F5), onTertiary = Color(0xFF0D2A55), tertiaryContainer = Color(0xFF1E3556), onTertiaryContainer = Color(0xFFDCE8FA), background = Color(0xFF121212), onBackground = Color(0xFFEDEDED), surface = Color(0xFF161616), onSurface = Color(0xFFEDEDED), surfaceVariant = Color(0xFF282828), onSurfaceVariant = Color(0xFFBDBDBD), surfaceContainerLowest = Color(0xFF0E0E0E), surfaceContainerLow = Color(0xFF1A1A1A), surfaceContainer = Color(0xFF202020), surfaceContainerHigh = Color(0xFF282828), surfaceContainerHighest = Color(0xFF303030), outline = Color(0xFF9A9A9A), outlineVariant = Color(0xFF3A3A3A), error = Color(0xFFF2B8B5), onError = Color(0xFF601410), surfaceTint = Color.Transparent)
    SkinPalette.SEPIA -> if (!dark) lightColorScheme(primary = Color(0xFF74451A), onPrimary = Color(0xFFFFFFFF), primaryContainer = Color(0xFFEADBC0), onPrimaryContainer = Color(0xFF3A2410), secondary = Color(0xFF5F5027), onSecondary = Color(0xFFFFFFFF), secondaryContainer = Color(0xFFE8DFC2), onSecondaryContainer = Color(0xFF33290F), tertiary = Color(0xFF84382A), onTertiary = Color(0xFFFFFFFF), tertiaryContainer = Color(0xFFF0D9CC), onTertiaryContainer = Color(0xFF45180F), background = Color(0xFFF4ECD8), onBackground = Color(0xFF3A2E20), surface = Color(0xFFF7F0DF), onSurface = Color(0xFF3A2E20), surfaceVariant = Color(0xFFE9DEC4), onSurfaceVariant = Color(0xFF5A4934), surfaceContainerLowest = Color(0xFFFAF4E6), surfaceContainerLow = Color(0xFFF5EDDA), surfaceContainer = Color(0xFFEFE5CE), surfaceContainerHigh = Color(0xFFE9DEC4), surfaceContainerHighest = Color(0xFFE2D6BA), outline = Color(0xFF857356), outlineVariant = Color(0xFFD6C8A9), error = Color(0xFF9A2A1E), onError = Color(0xFFFFFFFF), surfaceTint = Color.Transparent)
        else darkColorScheme(primary = Color(0xFFE0B47E), onPrimary = Color(0xFF3A2410), primaryContainer = Color(0xFF4A3620), onPrimaryContainer = Color(0xFFF3E1C6), secondary = Color(0xFFCDBD8C), onSecondary = Color(0xFF2E2608), secondaryContainer = Color(0xFF3E3520), onSecondaryContainer = Color(0xFFEDE3C4), tertiary = Color(0xFFEBA08A), onTertiary = Color(0xFF45180F), tertiaryContainer = Color(0xFF52281C), onTertiaryContainer = Color(0xFFF7DCD2), background = Color(0xFF1E1912), onBackground = Color(0xFFE8DCC4), surface = Color(0xFF231D15), onSurface = Color(0xFFE8DCC4), surfaceVariant = Color(0xFF322A20), onSurfaceVariant = Color(0xFFC4B597), surfaceContainerLowest = Color(0xFF19150F), surfaceContainerLow = Color(0xFF241E16), surfaceContainer = Color(0xFF2A241B), surfaceContainerHigh = Color(0xFF322A20), surfaceContainerHighest = Color(0xFF3A3126), outline = Color(0xFF9C8C70), outlineVariant = Color(0xFF4A3F30), error = Color(0xFFF2B8A8), onError = Color(0xFF5A1A10), surfaceTint = Color.Transparent)
    SkinPalette.NIGHT -> if (!dark) lightColorScheme(primary = Color(0xFF9DB8D9), onPrimary = Color(0xFF14263B), primaryContainer = Color(0xFF31435A), onPrimaryContainer = Color(0xFFDCE6F2), secondary = Color(0xFFC9B78F), onSecondary = Color(0xFF2B2410), secondaryContainer = Color(0xFF3D3626), onSecondaryContainer = Color(0xFFEEE3C8), tertiary = Color(0xFFD9A6A0), onTertiary = Color(0xFF3E1A16), tertiaryContainer = Color(0xFF4A2C29), onTertiaryContainer = Color(0xFFF5DAD6), background = Color(0xFF232427), onBackground = Color(0xFFE4E1DA), surface = Color(0xFF26282B), onSurface = Color(0xFFE4E1DA), surfaceVariant = Color(0xFF35373B), onSurfaceVariant = Color(0xFFB9B5AC), surfaceContainerLowest = Color(0xFF1F2023), surfaceContainerLow = Color(0xFF2A2C30), surfaceContainer = Color(0xFF2E3034), surfaceContainerHigh = Color(0xFF35373B), surfaceContainerHighest = Color(0xFF3C3F44), outline = Color(0xFF8D8A84), outlineVariant = Color(0xFF44464B), error = Color(0xFFE6A8A0), onError = Color(0xFF3E1A16), surfaceTint = Color.Transparent)
        else darkColorScheme(primary = Color(0xFF95AFCF), onPrimary = Color(0xFF14263B), primaryContainer = Color(0xFF2C3D52), onPrimaryContainer = Color(0xFFD6E0EC), secondary = Color(0xFFC0AF88), onSecondary = Color(0xFF2B2410), secondaryContainer = Color(0xFF38321F), onSecondaryContainer = Color(0xFFE8DDC2), tertiary = Color(0xFFD19E98), onTertiary = Color(0xFF3E1A16), tertiaryContainer = Color(0xFF43282A), onTertiaryContainer = Color(0xFFF0D4D0), background = Color(0xFF1A1B1D), onBackground = Color(0xFFDCD8D0), surface = Color(0xFF1D1E21), onSurface = Color(0xFFDCD8D0), surfaceVariant = Color(0xFF2C2E31), onSurfaceVariant = Color(0xFFAEAAA1), surfaceContainerLowest = Color(0xFF161719), surfaceContainerLow = Color(0xFF202124), surfaceContainer = Color(0xFF25262A), surfaceContainerHigh = Color(0xFF2C2E31), surfaceContainerHighest = Color(0xFF34363A), outline = Color(0xFF86837D), outlineVariant = Color(0xFF3E4045), error = Color(0xFFDDA098), onError = Color(0xFF3E1A16), surfaceTint = Color.Transparent)
    SkinPalette.LARGE -> if (!dark) lightColorScheme(primary = Color(0xFF2B5684), onPrimary = Color(0xFFFFFFFF), primaryContainer = Color(0xFFDCE7F3), onPrimaryContainer = Color(0xFF0F2B47), secondary = Color(0xFF72501A), onSecondary = Color(0xFFFFFFFF), secondaryContainer = Color(0xFFF3E5C8), onSecondaryContainer = Color(0xFF38270A), tertiary = Color(0xFF2D6449), onTertiary = Color(0xFFFFFFFF), tertiaryContainer = Color(0xFFD5EBDE), onTertiaryContainer = Color(0xFF0E3322), background = Color(0xFFFBFAF7), onBackground = Color(0xFF1C1B19), surface = Color(0xFFFFFFFF), onSurface = Color(0xFF1C1B19), surfaceVariant = Color(0xFFECE8DF), onSurfaceVariant = Color(0xFF4A4741), surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF8F6F1), surfaceContainer = Color(0xFFF2EFE8), surfaceContainerHigh = Color(0xFFECE8DF), surfaceContainerHighest = Color(0xFFE5E0D5), outline = Color(0xFF7A766D), outlineVariant = Color(0xFFD8D3C8), error = Color(0xFFA8261E), onError = Color(0xFFFFFFFF), surfaceTint = Color.Transparent)
        else darkColorScheme(primary = Color(0xFF9EC2EA), onPrimary = Color(0xFF0F2B47), primaryContainer = Color(0xFF24405F), onPrimaryContainer = Color(0xFFDCE7F3), secondary = Color(0xFFDDBE85), onSecondary = Color(0xFF38270A), secondaryContainer = Color(0xFF4A3A1C), onSecondaryContainer = Color(0xFFF3E5C8), tertiary = Color(0xFF8ACDAA), onTertiary = Color(0xFF0E3322), tertiaryContainer = Color(0xFF1F4A35), onTertiaryContainer = Color(0xFFD5EBDE), background = Color(0xFF161614), onBackground = Color(0xFFEEEBE4), surface = Color(0xFF1B1B19), onSurface = Color(0xFFEEEBE4), surfaceVariant = Color(0xFF2D2C29), onSurfaceVariant = Color(0xFFC6C1B6), surfaceContainerLowest = Color(0xFF121210), surfaceContainerLow = Color(0xFF1F1F1C), surfaceContainer = Color(0xFF252522), surfaceContainerHigh = Color(0xFF2D2C29), surfaceContainerHighest = Color(0xFF353431), outline = Color(0xFF8F8B82), outlineVariant = Color(0xFF3D3B37), error = Color(0xFFF2B8B5), onError = Color(0xFF601410), surfaceTint = Color.Transparent)
    SkinPalette.NARROW -> if (!dark) lightColorScheme(primary = Color(0xFF32598A), onPrimary = Color(0xFFFFFFFF), primaryContainer = Color(0xFFDDE6F2), onPrimaryContainer = Color(0xFF10284A), secondary = Color(0xFF5B5320), onSecondary = Color(0xFFFFFFFF), secondaryContainer = Color(0xFFEDE8C8), onSecondaryContainer = Color(0xFF2C270A), tertiary = Color(0xFF7A3F2C), onTertiary = Color(0xFFFFFFFF), tertiaryContainer = Color(0xFFF3DED6), onTertiaryContainer = Color(0xFF3A160B), background = Color(0xFFF7F8FA), onBackground = Color(0xFF1B1E23), surface = Color(0xFFFFFFFF), onSurface = Color(0xFF1B1E23), surfaceVariant = Color(0xFFEAEDF1), onSurfaceVariant = Color(0xFF4A505A), surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF9FAFC), surfaceContainer = Color(0xFFF1F3F6), surfaceContainerHigh = Color(0xFFEAEDF1), surfaceContainerHighest = Color(0xFFE2E6EB), outline = Color(0xFF767D88), outlineVariant = Color(0xFFD4D9E0), error = Color(0xFFA8261E), onError = Color(0xFFFFFFFF), surfaceTint = Color.Transparent)
        else darkColorScheme(primary = Color(0xFFA3BFE6), onPrimary = Color(0xFF10284A), primaryContainer = Color(0xFF27405F), onPrimaryContainer = Color(0xFFDDE6F2), secondary = Color(0xFFD6CB8C), onSecondary = Color(0xFF2C270A), secondaryContainer = Color(0xFF45401E), onSecondaryContainer = Color(0xFFEDE8C8), tertiary = Color(0xFFEBAA94), onTertiary = Color(0xFF3A160B), tertiaryContainer = Color(0xFF55291C), onTertiaryContainer = Color(0xFFF7DCD2), background = Color(0xFF141619), onBackground = Color(0xFFE8EBF0), surface = Color(0xFF191B1F), onSurface = Color(0xFFE8EBF0), surfaceVariant = Color(0xFF2A2D33), onSurfaceVariant = Color(0xFFBAC0CA), surfaceContainerLowest = Color(0xFF101215), surfaceContainerLow = Color(0xFF1C1F23), surfaceContainer = Color(0xFF22252A), surfaceContainerHigh = Color(0xFF2A2D33), surfaceContainerHighest = Color(0xFF32363C), outline = Color(0xFF8A919C), outlineVariant = Color(0xFF393D44), error = Color(0xFFF2B8B5), onError = Color(0xFF601410), surfaceTint = Color.Transparent)
    SkinPalette.FOCUS -> if (!dark) lightColorScheme(primary = Color(0xFF385A75), onPrimary = Color(0xFFFFFFFF), primaryContainer = Color(0xFFDAE6EF), onPrimaryContainer = Color(0xFF14293A), secondary = Color(0xFF6A5220), onSecondary = Color(0xFFFFFFFF), secondaryContainer = Color(0xFFEEE4C8), onSecondaryContainer = Color(0xFF30240A), tertiary = Color(0xFF2F6455), onTertiary = Color(0xFFFFFFFF), tertiaryContainer = Color(0xFFD6EBE3), onTertiaryContainer = Color(0xFF0F3328), background = Color(0xFFF5F5F2), onBackground = Color(0xFF202020), surface = Color(0xFFFBFBF9), onSurface = Color(0xFF202020), surfaceVariant = Color(0xFFE8E8E3), onSurfaceVariant = Color(0xFF4C4C4A), surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF7F7F4), surfaceContainer = Color(0xFFEFEFEB), surfaceContainerHigh = Color(0xFFE8E8E3), surfaceContainerHighest = Color(0xFFE0E0DA), outline = Color(0xFF777772), outlineVariant = Color(0xFFD3D3CC), error = Color(0xFFA8261E), onError = Color(0xFFFFFFFF), surfaceTint = Color.Transparent)
        else darkColorScheme(primary = Color(0xFFA0C2DB), onPrimary = Color(0xFF14293A), primaryContainer = Color(0xFF2A4256), onPrimaryContainer = Color(0xFFDAE6EF), secondary = Color(0xFFD9C08C), onSecondary = Color(0xFF30240A), secondaryContainer = Color(0xFF45391C), onSecondaryContainer = Color(0xFFEEE4C8), tertiary = Color(0xFF8FCDB9), onTertiary = Color(0xFF0F3328), tertiaryContainer = Color(0xFF1F4A3E), onTertiaryContainer = Color(0xFFD6EBE3), background = Color(0xFF171818), onBackground = Color(0xFFECECE8), surface = Color(0xFF1B1C1C), onSurface = Color(0xFFECECE8), surfaceVariant = Color(0xFF2D2E2E), onSurfaceVariant = Color(0xFFBEBEB8), surfaceContainerLowest = Color(0xFF131414), surfaceContainerLow = Color(0xFF1F2020), surfaceContainer = Color(0xFF252626), surfaceContainerHigh = Color(0xFF2D2E2E), surfaceContainerHighest = Color(0xFF353636), outline = Color(0xFF8C8C86), outlineVariant = Color(0xFF3B3C3C), error = Color(0xFFF2B8B5), onError = Color(0xFF601410), surfaceTint = Color.Transparent)
    SkinPalette.REVIEW -> if (!dark) lightColorScheme(primary = Color(0xFF1F4E8C), onPrimary = Color(0xFFFFFFFF), primaryContainer = Color(0xFFDCE6F5), onPrimaryContainer = Color(0xFF0D2347), secondary = Color(0xFF7E4C00), onSecondary = Color(0xFFFFFFFF), secondaryContainer = Color(0xFFFBE3B8), onSecondaryContainer = Color(0xFF3A2300), tertiary = Color(0xFF8E1F5C), onTertiary = Color(0xFFFFFFFF), tertiaryContainer = Color(0xFFF7DCEA), onTertiaryContainer = Color(0xFF4A0D2E), background = Color(0xFFFFFDF6), onBackground = Color(0xFF22201C), surface = Color(0xFFFFFFFF), onSurface = Color(0xFF22201C), surfaceVariant = Color(0xFFEFEBE0), onSurfaceVariant = Color(0xFF5B564D), surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFFBF9F1), surfaceContainer = Color(0xFFF5F2E8), surfaceContainerHigh = Color(0xFFEFEBE0), surfaceContainerHighest = Color(0xFFE8E3D6), outline = Color(0xFF7C776D), outlineVariant = Color(0xFFDAD5C8), error = Color(0xFFA8261E), onError = Color(0xFFFFFFFF), surfaceTint = Color.Transparent)
        else darkColorScheme(primary = Color(0xFFA9C6F2), onPrimary = Color(0xFF0D2347), primaryContainer = Color(0xFF27416A), onPrimaryContainer = Color(0xFFDCE6F5), secondary = Color(0xFFF2C27A), onSecondary = Color(0xFF3A2300), secondaryContainer = Color(0xFF4C3A14), onSecondaryContainer = Color(0xFFFBE3B8), tertiary = Color(0xFFF2A7CC), onTertiary = Color(0xFF4A0D2E), tertiaryContainer = Color(0xFF5A1F3D), onTertiaryContainer = Color(0xFFF7DCEA), background = Color(0xFF18171A), onBackground = Color(0xFFECEAE4), surface = Color(0xFF1C1B1E), onSurface = Color(0xFFECEAE4), surfaceVariant = Color(0xFF2E2D30), onSurfaceVariant = Color(0xFFC2BEB5), surfaceContainerLowest = Color(0xFF141316), surfaceContainerLow = Color(0xFF201F22), surfaceContainer = Color(0xFF262528), surfaceContainerHigh = Color(0xFF2E2D30), surfaceContainerHighest = Color(0xFF363538), outline = Color(0xFF8E8A82), outlineVariant = Color(0xFF3E3D40), error = Color(0xFFF2B8B5), onError = Color(0xFF601410), surfaceTint = Color.Transparent)
    SkinPalette.QUIZ -> if (!dark) lightColorScheme(primary = Color(0xFF2F55B8), onPrimary = Color(0xFFFFFFFF), primaryContainer = Color(0xFFDEE6FA), onPrimaryContainer = Color(0xFF0F2260), secondary = Color(0xFF0B6B5C), onSecondary = Color(0xFFFFFFFF), secondaryContainer = Color(0xFFD3F0E9), onSecondaryContainer = Color(0xFF003A31), tertiary = Color(0xFF6E39B5), onTertiary = Color(0xFFFFFFFF), tertiaryContainer = Color(0xFFECE2FA), onTertiaryContainer = Color(0xFF32136A), background = Color(0xFFF3F5F9), onBackground = Color(0xFF1A1D24), surface = Color(0xFFFFFFFF), onSurface = Color(0xFF1A1D24), surfaceVariant = Color(0xFFE7EBF2), onSurfaceVariant = Color(0xFF4A505C), surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF8F9FC), surfaceContainer = Color(0xFFEEF1F6), surfaceContainerHigh = Color(0xFFE7EBF2), surfaceContainerHighest = Color(0xFFDFE4EC), outline = Color(0xFF7A8090), outlineVariant = Color(0xFFD3D9E4), error = Color(0xFFA8261E), onError = Color(0xFFFFFFFF), surfaceTint = Color.Transparent)
        else darkColorScheme(primary = Color(0xFFAFC2FF), onPrimary = Color(0xFF0F2260), primaryContainer = Color(0xFF263D86), onPrimaryContainer = Color(0xFFDEE6FA), secondary = Color(0xFF72D6C2), onSecondary = Color(0xFF003A31), secondaryContainer = Color(0xFF0F4A41), onSecondaryContainer = Color(0xFFD3F0E9), tertiary = Color(0xFFCDB2F4), onTertiary = Color(0xFF32136A), tertiaryContainer = Color(0xFF43276E), onTertiaryContainer = Color(0xFFECE2FA), background = Color(0xFF12141A), onBackground = Color(0xFFE6E9F0), surface = Color(0xFF181B22), onSurface = Color(0xFFE6E9F0), surfaceVariant = Color(0xFF292D37), onSurfaceVariant = Color(0xFFB6BCC9), surfaceContainerLowest = Color(0xFF0E1015), surfaceContainerLow = Color(0xFF1C1F27), surfaceContainer = Color(0xFF21252E), surfaceContainerHigh = Color(0xFF292D37), surfaceContainerHighest = Color(0xFF313641), outline = Color(0xFF858B9A), outlineVariant = Color(0xFF363B46), error = Color(0xFFF2B8B5), onError = Color(0xFF601410), surfaceTint = Color.Transparent)
    SkinPalette.MONO -> if (!dark) lightColorScheme(primary = Color(0xFF2B2B2B), onPrimary = Color(0xFFFFFFFF), primaryContainer = Color(0xFFE8E8E6), onPrimaryContainer = Color(0xFF1E1E1E), secondary = Color(0xFF404040), onSecondary = Color(0xFFFFFFFF), secondaryContainer = Color(0xFFE6E6E4), onSecondaryContainer = Color(0xFF1E1E1E), tertiary = Color(0xFF333333), onTertiary = Color(0xFFFFFFFF), tertiaryContainer = Color(0xFFE4E4E2), onTertiaryContainer = Color(0xFF1E1E1E), background = Color(0xFFFAFAF8), onBackground = Color(0xFF1E1E1E), surface = Color(0xFFFAFAF8), onSurface = Color(0xFF1E1E1E), surfaceVariant = Color(0xFFEAEAE7), onSurfaceVariant = Color(0xFF525252), surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF6F6F4), surfaceContainer = Color(0xFFF0F0EE), surfaceContainerHigh = Color(0xFFEAEAE7), surfaceContainerHighest = Color(0xFFE3E3E0), outline = Color(0xFF707070), outlineVariant = Color(0xFFD9D9D6), error = Color(0xFF3A3A3A), onError = Color(0xFFFFFFFF), surfaceTint = Color.Transparent)
        else darkColorScheme(primary = Color(0xFFDADADA), onPrimary = Color(0xFF151515), primaryContainer = Color(0xFF333333), onPrimaryContainer = Color(0xFFE6E6E6), secondary = Color(0xFFCCCCCC), onSecondary = Color(0xFF151515), secondaryContainer = Color(0xFF363636), onSecondaryContainer = Color(0xFFE6E6E6), tertiary = Color(0xFFD2D2D2), onTertiary = Color(0xFF151515), tertiaryContainer = Color(0xFF383838), onTertiaryContainer = Color(0xFFE6E6E6), background = Color(0xFF151515), onBackground = Color(0xFFE6E6E6), surface = Color(0xFF151515), onSurface = Color(0xFFE6E6E6), surfaceVariant = Color(0xFF272727), onSurfaceVariant = Color(0xFFB8B8B8), surfaceContainerLowest = Color(0xFF101010), surfaceContainerLow = Color(0xFF1A1A1A), surfaceContainer = Color(0xFF202020), surfaceContainerHigh = Color(0xFF272727), surfaceContainerHighest = Color(0xFF2F2F2F), outline = Color(0xFF8C8C8C), outlineVariant = Color(0xFF3A3A3A), error = Color(0xFFD6D6D6), onError = Color(0xFF151515), surfaceTint = Color.Transparent)
    SkinPalette.AAA -> if (!dark) lightColorScheme(primary = Color(0xFF00336E), onPrimary = Color(0xFFFFFFFF), primaryContainer = Color(0xFFD6E6FA), onPrimaryContainer = Color(0xFF001A3D), secondary = Color(0xFF5A2C00), onSecondary = Color(0xFFFFFFFF), secondaryContainer = Color(0xFFFFE6B3), onSecondaryContainer = Color(0xFF2B1500), tertiary = Color(0xFF004A3E), onTertiary = Color(0xFFFFFFFF), tertiaryContainer = Color(0xFFC9EDE6), onTertiaryContainer = Color(0xFF00251F), background = Color(0xFFFFFFFF), onBackground = Color(0xFF000000), surface = Color(0xFFFFFFFF), onSurface = Color(0xFF000000), surfaceVariant = Color(0xFFEBEBEB), onSurfaceVariant = Color(0xFF262626), surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF7F7F7), surfaceContainer = Color(0xFFF0F0F0), surfaceContainerHigh = Color(0xFFEBEBEB), surfaceContainerHighest = Color(0xFFE3E3E3), outline = Color(0xFF000000), outlineVariant = Color(0xFF8C8C8C), error = Color(0xFF8C0000), onError = Color(0xFFFFFFFF), surfaceTint = Color.Transparent)
        else darkColorScheme(primary = Color(0xFFA8D4FF), onPrimary = Color(0xFF000000), primaryContainer = Color(0xFF0A2A52), onPrimaryContainer = Color(0xFFE1EEFF), secondary = Color(0xFFFFD24D), onSecondary = Color(0xFF000000), secondaryContainer = Color(0xFF3D2E00), onSecondaryContainer = Color(0xFFFFEBB3), tertiary = Color(0xFF7DEBDB), onTertiary = Color(0xFF000000), tertiaryContainer = Color(0xFF003A33), onTertiaryContainer = Color(0xFFD2F7F1), background = Color(0xFF000000), onBackground = Color(0xFFFFFFFF), surface = Color(0xFF000000), onSurface = Color(0xFFFFFFFF), surfaceVariant = Color(0xFF1C1C1C), onSurfaceVariant = Color(0xFFE6E6E6), surfaceContainerLowest = Color(0xFF000000), surfaceContainerLow = Color(0xFF0D0D0D), surfaceContainer = Color(0xFF141414), surfaceContainerHigh = Color(0xFF1C1C1C), surfaceContainerHighest = Color(0xFF262626), outline = Color(0xFFFFFFFF), outlineVariant = Color(0xFF6E6E6E), error = Color(0xFFFFB4AB), onError = Color(0xFF000000), surfaceTint = Color.Transparent)
}

/* ───────────── هویت هر نوع بخش ───────────── */

/** نوع بلوک در صفحهٔ درس؛ هر کدام رنگ و آیکون برداری خودش را دارد. */
enum class SkinBlock { BOOK_EXAMPLE, PRACTICE, DIAGRAM, SIMPLE, TRAP, MEMORY, NOTE, SOLUTION, SUMMARY, CHECK, GLOSSARY, FORMULA, INTRO }

fun skinBlockFor(part: LessonPart): SkinBlock = when (part) {
    LessonPart.EXAMPLE -> SkinBlock.BOOK_EXAMPLE
    LessonPart.SOLUTION -> SkinBlock.SOLUTION
    LessonPart.DIAGRAM -> SkinBlock.DIAGRAM
    LessonPart.TRAP -> SkinBlock.TRAP
    LessonPart.MEMORY -> SkinBlock.MEMORY
    LessonPart.NOTE -> SkinBlock.NOTE
    LessonPart.SUMMARY -> SkinBlock.SUMMARY
    LessonPart.CHECK -> SkinBlock.CHECK
    LessonPart.GLOSSARY -> SkinBlock.GLOSSARY
    LessonPart.FORMULA -> SkinBlock.FORMULA
    LessonPart.INTRO, LessonPart.STEP -> SkinBlock.INTRO
}

fun SkinBlock.icon(): ImageVector = when (this) {
    SkinBlock.BOOK_EXAMPLE -> Icons.Outlined.Lightbulb
    SkinBlock.PRACTICE -> Icons.Outlined.EditNote
    SkinBlock.DIAGRAM -> Icons.Outlined.AccountTree
    SkinBlock.SIMPLE -> Icons.AutoMirrored.Outlined.MenuBook
    SkinBlock.TRAP -> Icons.Outlined.WarningAmber
    SkinBlock.MEMORY -> Icons.Outlined.Psychology
    SkinBlock.NOTE -> Icons.Outlined.Info
    SkinBlock.SOLUTION -> Icons.Outlined.CheckCircle
    SkinBlock.SUMMARY -> Icons.Outlined.Checklist
    SkinBlock.CHECK -> Icons.Outlined.Quiz
    SkinBlock.GLOSSARY -> Icons.Outlined.Translate
    SkinBlock.FORMULA -> Icons.Outlined.Functions
    SkinBlock.INTRO -> Icons.Outlined.Flag
}

/** رنگ تأکیدی یک نوع بلوک در پوستهٔ فعلی (از رنگ‌های خود پوسته؛ متن روی زمینه AA). */
@Composable
fun skinBlockColor(block: SkinBlock): Color {
    val c = MaterialTheme.colorScheme
    val kind = LocalLookSkin.current?.kind ?: SkinKind.PAGE
    return when (block) {
        SkinBlock.BOOK_EXAMPLE, SkinBlock.SOLUTION -> if (kind == SkinKind.TILES) c.secondary else c.tertiary
        SkinBlock.PRACTICE, SkinBlock.CHECK -> if (kind == SkinKind.TILES) c.tertiary else c.secondary
        SkinBlock.TRAP -> c.error
        SkinBlock.MEMORY, SkinBlock.GLOSSARY -> if (kind == SkinKind.TILES) c.tertiary else c.secondary
        SkinBlock.NOTE -> c.onSurfaceVariant
        else -> c.primary
    }
}

@Composable
private fun skinBlockOnColor(block: SkinBlock): Color {
    val c = MaterialTheme.colorScheme
    val col = skinBlockColor(block)
    return when (col) {
        c.primary -> c.onPrimary
        c.secondary -> c.onSecondary
        c.tertiary -> c.onTertiary
        c.error -> c.onError
        else -> c.surface
    }
}

private fun mix(fg: Color, bg: Color, a: Float): Color = Color(
    red = fg.red * a + bg.red * (1 - a),
    green = fg.green * a + bg.green * (1 - a),
    blue = fg.blue * a + bg.blue * (1 - a),
    alpha = 1f
)

@Composable
private fun isDarkBg(): Boolean {
    val b = MaterialTheme.colorScheme.background
    return b.red + b.green + b.blue < 1.5f
}

/** نوار باریک در لبهٔ آغازین (در RTL سمت راست). */
private fun Modifier.startBar(color: Color, width: Dp): Modifier = drawBehind {
    val w = width.toPx()
    val x = if (layoutDirection == LayoutDirection.Rtl) size.width - w else 0f
    drawRect(color = color, topLeft = Offset(x, 0f), size = Size(w, size.height))
}

/* ───────────── اجزای صفحهٔ درس ───────────── */

/** سرتیتر گام: عدد گام + «گام n از m» + عنوان درشت. هر ظاهر سرتیتر خودش را دارد. */
@Composable
fun SkinStepHeader(index: Int, total: Int, title: String) {
    val skin = LocalLookSkin.current ?: return
    val c = MaterialTheme.colorScheme
    val label = "گام ${faDigits(index + 1)} از ${faDigits(total)}"
    // صفحهٔ باریک (هانوفر ۳۲۰dp): سرتیتر جمع‌وجورتر تا متن درس در همان صفحهٔ اول دیده شود
    val narrow = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 360
    val tSize = if (narrow) minOf(skin.titleSize, 19f) else skin.titleSize
    val gap = if (narrow) 0.5f else 1f
    val titleStyle = MaterialTheme.typography.headlineSmall.copy(
        fontSize = tSize.sp,
        lineHeight = (tSize * 1.45f).sp,
        textDirection = TextDirection.Rtl
    )
    val formatted = remember(title) { runCatching { com.example.ui.components.BidiFormatter.formatMixedPersianText(title) }.getOrDefault(title) }
    when (skin.header) {
        SkinHeader.CIRCLE -> Column(Modifier.fillMaxWidth().testTag("skin_step_header")) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(if (narrow) 34.dp else 44.dp).border(1.5.dp, c.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        faDigits(index + 1),
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, lineHeight = 26.sp),
                        fontWeight = FontWeight.Bold,
                        color = c.primary
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp), fontWeight = FontWeight.SemiBold, color = c.onSurfaceVariant)
                    Box(Modifier.padding(top = 4.dp).width(36.dp).height(3.dp).background(c.tertiary, RoundedCornerShape(2.dp)))
                }
            }
            if (title.isNotBlank()) {
                Spacer(Modifier.height(10.dp * gap))
                Text(formatted, style = titleStyle, fontWeight = FontWeight.Bold, color = c.onSurface, modifier = Modifier.fillMaxWidth().focusUnit())
            }
            Spacer(Modifier.height(14.dp * gap))
            Box(Modifier.fillMaxWidth().height(1.dp).background(c.outlineVariant))
            Spacer(Modifier.height(18.dp * gap))
        }
        SkinHeader.PILL -> Column(Modifier.fillMaxWidth().testTag("skin_step_header")) {
            Row(
                Modifier.clip(RoundedCornerShape(50)).background(c.primary).padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Flag, contentDescription = null, tint = c.onPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp), fontWeight = FontWeight.Bold, color = c.onPrimary)
            }
            if (title.isNotBlank()) {
                Spacer(Modifier.height(12.dp * gap))
                Text(formatted, style = titleStyle, fontWeight = FontWeight.Bold, color = c.onSurface, modifier = Modifier.fillMaxWidth().focusUnit())
            }
            Spacer(Modifier.height(16.dp * gap))
        }
        SkinHeader.SQUARE -> Column(Modifier.fillMaxWidth().testTag("skin_step_header")) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(if (narrow) 36.dp else 46.dp).background(c.primary, RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(faDigits(index + 1), style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp), fontWeight = FontWeight.Black, color = c.onPrimary)
                }
                Spacer(Modifier.width(12.dp))
                Text(label, style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp), fontWeight = FontWeight.Bold, color = c.primary)
            }
            if (title.isNotBlank()) {
                Spacer(Modifier.height(12.dp * gap))
                Text(formatted, style = titleStyle, fontWeight = FontWeight.ExtraBold, color = c.onSurface, modifier = Modifier.fillMaxWidth().focusUnit())
            }
            Spacer(Modifier.height(12.dp * gap))
            Box(Modifier.fillMaxWidth().height(if (skin.frame == SkinFrame.BAND) 3.dp else 2.dp).background(if (skin.frame == SkinFrame.BAND) c.onSurface else c.primary))
            Spacer(Modifier.height(18.dp * gap))
        }
        // looks-10: سرتیتر ساده — برچسب کوچک، عنوان، یک خط مویی؛ بی‌شکل و بی‌رنگ
        SkinHeader.PLAIN -> Column(Modifier.fillMaxWidth().testTag("skin_step_header")) {
            Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp), fontWeight = FontWeight.Medium, color = c.onSurfaceVariant)
            if (title.isNotBlank()) {
                Spacer(Modifier.height(6.dp * gap))
                Text(formatted, style = titleStyle, fontWeight = FontWeight.Bold, color = c.onSurface, modifier = Modifier.fillMaxWidth().focusUnit())
            }
            Spacer(Modifier.height(12.dp * gap))
            Box(Modifier.fillMaxWidth().height(1.dp).background(c.outlineVariant))
            Spacer(Modifier.height(16.dp * gap))
        }
        // looks-10: سرتیتر کتاب چاپی — وسط‌چین، خط کوتاه زیر برچسب
        SkinHeader.BOOK -> Column(Modifier.fillMaxWidth().testTag("skin_step_header"), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp), fontWeight = FontWeight.SemiBold, color = c.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Box(Modifier.width(32.dp).height(1.dp).background(c.onSurface))
            if (title.isNotBlank()) {
                Spacer(Modifier.height(10.dp * gap))
                Text(
                    formatted,
                    style = titleStyle.copy(textAlign = androidx.compose.ui.text.style.TextAlign.Center),
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface,
                    modifier = Modifier.fillMaxWidth().focusUnit()
                )
            }
            Spacer(Modifier.height(18.dp * gap))
        }
    }
}

/** برچسب کوچک بخش (مثال n، جمع‌بندی، آزمونک…) در ظاهرهای تازه. */
@Composable
fun SkinKicker(text: String) {
    val skin = LocalLookSkin.current ?: return
    val c = MaterialTheme.colorScheme
    val st = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp)
    when (skin.header) {
        SkinHeader.CIRCLE -> Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(24.dp).height(3.dp).background(c.tertiary, RoundedCornerShape(2.dp)))
            Spacer(Modifier.width(8.dp))
            Text(text, style = st, fontWeight = FontWeight.Bold, color = c.primary)
        }
        SkinHeader.PILL -> Text(
            text, style = st, fontWeight = FontWeight.Bold, color = c.onPrimary,
            modifier = Modifier.clip(RoundedCornerShape(50)).background(c.primary).padding(horizontal = 14.dp, vertical = 5.dp)
        )
        SkinHeader.SQUARE -> Text(
            text, style = st, fontWeight = FontWeight.ExtraBold, color = c.onPrimary,
            modifier = Modifier.background(c.primary, RoundedCornerShape(4.dp)).padding(horizontal = 12.dp, vertical = 4.dp)
        )
        SkinHeader.PLAIN, SkinHeader.BOOK -> Text(text, style = st, fontWeight = FontWeight.Bold, color = c.onSurfaceVariant)
    }
    Spacer(Modifier.height(12.dp))
}

/** متن کتاب گام: «صفحهٔ تمیز». در «کاشی نرم» برگهٔ سفید گرد روی زمینهٔ خاکستری-آبی؛ در بقیه همان صفحه. */
@Composable
fun SkinPage(content: @Composable ColumnScope.() -> Unit) {
    val skin = LocalLookSkin.current
    val c = MaterialTheme.colorScheme
    if (skin?.frame == SkinFrame.TILE) {
        Column(
            Modifier
                .fillMaxWidth()
                .then(if (com.example.ui.calm.ds.CompactUi.on) Modifier else Modifier.shadow(2.dp, RoundedCornerShape(24.dp), clip = false))
                .clip(RoundedCornerShape(24.dp))
                .background(c.surfaceContainerLowest)
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .testTag("skin_page"),
            content = content
        )
    } else {
        Column(Modifier.fillMaxWidth().testTag("skin_page"), content = content)
    }
}

/** سربرگ یک بلوک: آیکون برداری + عنوان. */
@Composable
private fun SkinBlockHeader(block: SkinBlock, title: String, subtitle: String?, onBand: Boolean, trailing: (@Composable () -> Unit)? = null, modifier: Modifier = Modifier) {
    val skin = LocalLookSkin.current ?: return
    val c = MaterialTheme.colorScheme
    val col = skinBlockColor(block)
    val fg = if (onBand) skinBlockOnColor(block) else col
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (skin.icons) when (skin.frame) {
            SkinFrame.TILE -> Box(
                Modifier.size(38.dp).clip(CircleShape).background(col.copy(alpha = if (isDarkBg()) 0.26f else 0.16f)),
                contentAlignment = Alignment.Center
            ) { Icon(block.icon(), contentDescription = null, tint = col, modifier = Modifier.size(20.dp)) }
            else -> Icon(block.icon(), contentDescription = null, tint = fg, modifier = Modifier.size(22.dp))
        }
        if (skin.icons) Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, textDirection = TextDirection.Rtl),
                fontWeight = if (onBand || skin.kind == SkinKind.BOLD) FontWeight.ExtraBold else FontWeight.Bold,
                color = if (!skin.icons && !onBand) c.onSurface else fg,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                    color = if (onBand) fg.copy(alpha = 0.9f) else c.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        trailing?.invoke()
    }
}

/**
 * یک بلوک با هویت نوع خودش (راه حل، تمرینی، نمودار، «خیلی ساده»…) — فقط یک قاب، بی‌قاب‌در‌قاب.
 *  • صفحهٔ کتاب: نوار رنگی کنار + زمینهٔ کاغذی کم‌رنگ، گوشهٔ ۴dp.
 *  • کاشی نرم: کاشی گرد رنگ ملایم با دایرهٔ آیکون.
 *  • پررنگ و خوانا: قاب ۲dp با نوار سربرگ پُر.
 */
@Composable
fun SkinBlockCard(
    block: SkinBlock,
    title: String?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    tag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val skin = LocalLookSkin.current ?: return
    val c = MaterialTheme.colorScheme
    val col = skinBlockColor(block)
    val dark = isDarkBg()
    val tagged = if (tag != null) Modifier.testTag(tag) else Modifier
    // looks-10: بلوک‌های «برجسته» این ظاهر (راه حل در «مرور سریع»، تمرینی در «تست‌زنی») با نوار سربرگ پُر
    val frame = if (block in skin.emphasize) SkinFrame.BAND else skin.frame
    when (frame) {
        SkinFrame.EDGE_BAR -> Column(
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .background(mix(col, c.surfaceContainerLowest, if (dark) 0.12f else 0.06f))
                .startBar(col, skin.edgeBar)
                .then(tagged)
                .padding(start = 18.dp, end = 16.dp, top = 14.dp, bottom = 16.dp)
        ) {
            if (title != null) {
                SkinBlockHeader(block, title, subtitle, onBand = false)
                Spacer(Modifier.height(10.dp))
            }
            content()
        }
        SkinFrame.TILE -> Column(
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(mix(col, c.surfaceContainerLowest, if (dark) 0.16f else 0.09f))
                .then(tagged)
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            if (title != null) {
                SkinBlockHeader(block, title, subtitle, onBand = false)
                Spacer(Modifier.height(12.dp))
            }
            content()
        }
        SkinFrame.BAND -> Column(
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(c.surface)
                .border(2.dp, col, RoundedCornerShape(6.dp))
                .then(tagged)
        ) {
            if (title != null) {
                SkinBlockHeader(
                    block, title, subtitle, onBand = true,
                    modifier = Modifier.background(col).padding(horizontal = 14.dp, vertical = 9.dp)
                )
            }
            Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), content = content)
        }
        // looks-10: فقط یک خط نازک بالای بلوک؛ بی‌زمینه، بی‌قاب
        SkinFrame.RULE -> Column(
            modifier
                .fillMaxWidth()
                .drawBehind { drawRect(c.outlineVariant, Offset.Zero, Size(size.width, 1.dp.toPx())) }
                .then(tagged)
                .padding(top = 14.dp, bottom = 8.dp)
        ) {
            if (title != null) {
                SkinBlockHeader(block, title, subtitle, onBand = false)
                Spacer(Modifier.height(8.dp))
            }
            content()
        }
        // looks-10: قاب نازک بی‌زمینه، گوشهٔ تیز (کتاب چاپی)
        SkinFrame.OUTLINE -> Column(
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(2.dp))
                .border(1.dp, c.outline, RoundedCornerShape(2.dp))
                .then(tagged)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            if (title != null) {
                SkinBlockHeader(block, title, subtitle, onBand = false)
                Spacer(Modifier.height(10.dp))
            }
            content()
        }
    }
}

/**
 * «بیشتر» و بخش‌های تاشو: یک سطر باریک جمع‌شده (آیکون + عنوان + فلش)؛ محتوا فقط بعد از لمس ساخته می‌شود.
 */
@Composable
fun SkinFoldRow(
    block: SkinBlock,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    key: String = title,
    initiallyExpanded: Boolean = false,
    tag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val skin = LocalLookSkin.current ?: return
    var open by rememberSaveable(key) { mutableStateOf(initiallyExpanded) }
    val reduce = com.example.ui.calm.art.reduceMotion()
    val turn by animateFloatAsState(if (open) 180f else 0f, if (reduce) tween(0) else tween(200), label = "skinFold")
    val c = MaterialTheme.colorScheme
    val col = skinBlockColor(block)
    val shape: Shape = when (skin.frame) {
        SkinFrame.EDGE_BAR, SkinFrame.RULE -> RoundedCornerShape(4.dp)
        SkinFrame.TILE -> RoundedCornerShape(22.dp)
        SkinFrame.BAND -> RoundedCornerShape(6.dp)
        SkinFrame.OUTLINE -> RoundedCornerShape(2.dp)
    }
    val frame = when (skin.frame) {
        SkinFrame.EDGE_BAR, SkinFrame.RULE -> Modifier.drawBehind {
            val y1 = 0f
            val y2 = size.height - 1.dp.toPx()
            drawRect(c.outlineVariant, Offset(0f, y1), Size(size.width, 1.dp.toPx()))
            drawRect(c.outlineVariant, Offset(0f, y2), Size(size.width, 1.dp.toPx()))
        }
        SkinFrame.TILE -> Modifier.clip(shape).background(c.surfaceContainerLowest)
        SkinFrame.BAND -> Modifier.clip(shape).border(2.dp, c.outline, shape)
        SkinFrame.OUTLINE -> Modifier.clip(shape).border(1.dp, c.outline, shape)
    }
    Column(
        modifier
            .fillMaxWidth()
            .then(frame)
            .let { if (tag != null) it.testTag(tag) else it }
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .keypadFocusRing(shape)
                .clickable(role = Role.Button) { open = !open }
                .semantics { stateDescription = if (open) "باز" else "بسته" }
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (skin.icons) {
                Icon(block.icon(), contentDescription = null, tint = col, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = c.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp), color = c.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            Icon(
                Icons.Filled.KeyboardArrowDown,
                contentDescription = if (open) "بستن" else "باز کردن",
                tint = c.onSurfaceVariant,
                modifier = Modifier.size(22.dp).rotate(turn)
            )
        }
        AnimatedVisibility(
            visible = open,
            enter = if (reduce) fadeIn(tween(0)) else fadeIn(tween(200)) + expandVertically(tween(240)),
            exit = if (reduce) fadeOut(tween(0)) else fadeOut(tween(140)) + shrinkVertically(tween(180))
        ) {
            Column(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 14.dp), content = content)
        }
    }
}

/** خط «پاسخ…» در متن تمرینی؛ از آن‌جا به بعد پشت «دیدن پاسخ» (همان کلمه‌ها، یک لمس). */
internal fun splitPracticeAnswer(raw: String): Pair<String, String> {
    val lines = raw.split('\n')
    val i = lines.indexOfFirst { it.trim().trimStart('•', '-', '*', ' ').startsWith("پاسخ") }
    if (i <= 0) return raw to ""
    return lines.take(i).joinToString("\n").trim() to lines.drop(i).joinToString("\n").trim()
}

/** بلوک «تمرینی»: کارت جدا؛ صورت تمرین پیدا، پاسخ پشت دکمهٔ «دیدن پاسخ». */
@Composable
fun SkinPracticeBlock(raw: String, title: String, key: String, body: @Composable (String) -> Unit) {
    val (question, answer) = remember(raw) { splitPracticeAnswer(raw) }
    var show by rememberSaveable(key) { mutableStateOf(false) }
    val skin = LocalLookSkin.current ?: return
    val c = MaterialTheme.colorScheme
    val col = skinBlockColor(SkinBlock.PRACTICE)
    SkinBlockCard(SkinBlock.PRACTICE, title, tag = "skin_practice") {
        body(question)
        if (answer.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            val strong = SkinBlock.PRACTICE in skin.emphasize
            if (!show && strong) {
                // looks-10 «تست‌زنی»: «دیدن پاسخ» دکمهٔ پُر تمام‌پهنا
                val shape = skin.buttonShape
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .keypadFocusRing(shape)
                        .clip(shape)
                        .background(col)
                        .clickable(role = Role.Button) { show = true }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("skin_practice_reveal"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (skin.icons) {
                        Icon(Icons.Outlined.Visibility, contentDescription = null, tint = skinBlockOnColor(SkinBlock.PRACTICE), modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Text("دیدن پاسخ", style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp), fontWeight = FontWeight.Bold, color = skinBlockOnColor(SkinBlock.PRACTICE))
                }
            } else if (!show) {
                val shape = skin.buttonShape
                Row(
                    Modifier
                        .heightIn(min = 48.dp)
                        .keypadFocusRing(shape)
                        .clip(shape)
                        .border(if (skin.frame == SkinFrame.BAND) 2.dp else 1.dp, col, shape)
                        .clickable(role = Role.Button) { show = true }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("skin_practice_reveal"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (skin.icons) {
                        Icon(Icons.Outlined.Visibility, contentDescription = null, tint = col, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Text("دیدن پاسخ", style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp), fontWeight = FontWeight.Bold, color = col)
                }
            } else {
                Box(Modifier.fillMaxWidth().height(1.dp).background(col.copy(alpha = 0.4f)))
                Spacer(Modifier.height(10.dp))
                body(answer)
            }
        }
    }
    Spacer(Modifier.height(0.dp))
}

/**
 * نوار پیشرفت درس (همان کار: لمس = فهرست بخش‌ها؛ بی‌حرکت حلقه‌ای).
 *  • صفحهٔ کتاب: یک خط نازک پیوسته.  • کاشی نرم: نقطه‌ها (فعلی کپسول).  • پررنگ: قطعه‌های ضخیم چهارگوش.
 */
@Composable
fun SkinProgress(count: Int, current: Int, finished: Boolean, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val skin = LocalLookSkin.current ?: return
    val c = MaterialTheme.colorScheme
    val n = count.coerceAtLeast(1)
    val done = if (finished) n else current
    val h = when (skin.bar) {
        SkinBar.LINE, SkinBar.HAIRLINE, SkinBar.COUNT -> 14.dp
        SkinBar.DOTS, SkinBar.SEGMENTS -> 16.dp
    }
    val track = when (skin.bar) {
        SkinBar.DOTS -> c.surfaceContainerHighest
        else -> c.outlineVariant
    }
    val accentDone = if (skin.bar == SkinBar.SEGMENTS || skin.bar == SkinBar.HAIRLINE || skin.bar == SkinBar.COUNT) c.onSurface else c.primary
    val accentCur = when (skin.bar) {
        SkinBar.LINE -> c.tertiary
        SkinBar.DOTS -> c.primary
        SkinBar.SEGMENTS -> c.secondary
        SkinBar.HAIRLINE, SkinBar.COUNT -> c.onSurface
    }
    val click = if (onClick != null) Modifier.clickable(role = Role.Button, onClickLabel = "فهرست بخش‌ها") { onClick() } else Modifier
    if (skin.bar == SkinBar.COUNT) {
        // looks-10: «۳ / ۱۰» + خط مویی (مثل شمارهٔ صفحه)
        Row(modifier.fillMaxWidth().then(click).testTag("lesson_step_track"), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${faDigits(if (finished) n else (current + 1).coerceAtMost(n))} / ${faDigits(n)}",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                fontWeight = FontWeight.Bold,
                color = c.onSurfaceVariant
            )
            Spacer(Modifier.width(10.dp))
            Canvas(Modifier.weight(1f).height(h)) {
                val rtl = layoutDirection == LayoutDirection.Rtl
                val y = size.height / 2f
                drawRect(track, Offset(0f, y - 0.5.dp.toPx()), Size(size.width, 1.dp.toPx()))
                val w = size.width * ((done + if (finished) 0f else 1f) / n).coerceIn(0f, 1f)
                val t = 2.dp.toPx()
                drawRect(accentDone, Offset(if (rtl) size.width - w else 0f, y - t / 2f), Size(w, t))
            }
        }
        return
    }
    Canvas(
        modifier
            .fillMaxWidth()
            .height(h)
            .then(click)
            .testTag("lesson_step_track")
    ) {
        val rtl = layoutDirection == LayoutDirection.Rtl
        fun xOf(left: Float, w: Float) = if (rtl) size.width - left - w else left
        when (skin.bar) {
            SkinBar.COUNT -> Unit
            SkinBar.HAIRLINE -> {
                val y = size.height / 2f
                drawRect(track, Offset(0f, y - 0.5.dp.toPx()), Size(size.width, 1.dp.toPx()))
                val w = size.width * ((done + if (finished) 0f else 1f) / n).coerceIn(0f, 1f)
                val t = 2.dp.toPx()
                drawRect(accentDone, Offset(xOf(0f, w), y - t / 2f), Size(w, t))
            }
            SkinBar.LINE -> {
                val t = 3.dp.toPx()
                val y = (size.height - t) / 2f
                drawRect(track, Offset(0f, y), Size(size.width, t))
                val frac = ((done + if (finished) 0f else 0.5f) / n).coerceIn(0f, 1f)
                val w = size.width * frac
                drawRect(accentDone, Offset(xOf(0f, w), y), Size(w, t))
                if (!finished) {
                    val r = 5.dp.toPx()
                    val cx = if (rtl) size.width - w else w
                    drawCircle(accentCur, r, Offset(cx.coerceIn(r, size.width - r), size.height / 2f))
                }
            }
            SkinBar.DOTS -> {
                if (n <= 18) {
                    val d = 8.dp.toPx()
                    val gap = 6.dp.toPx()
                    val curW = 26.dp.toPx()
                    var x = 0f
                    for (i in 0 until n) {
                        val isCur = !finished && i == current
                        val w = if (isCur) curW else d
                        val col = when {
                            isCur -> accentCur
                            i < done -> accentDone.copy(alpha = 0.55f)
                            else -> track
                        }
                        drawRoundRect(col, Offset(xOf(x, w), (size.height - d) / 2f), Size(w, d), CornerRadius(d / 2f, d / 2f))
                        x += w + gap
                    }
                } else {
                    val t = 8.dp.toPx()
                    val y = (size.height - t) / 2f
                    drawRoundRect(track, Offset(0f, y), Size(size.width, t), CornerRadius(t / 2f, t / 2f))
                    val w = size.width * ((done + if (finished) 0f else 1f) / n).coerceIn(0f, 1f)
                    drawRoundRect(accentCur, Offset(xOf(0f, w), y), Size(w, t), CornerRadius(t / 2f, t / 2f))
                }
            }
            SkinBar.SEGMENTS -> {
                val t = 8.dp.toPx()
                val gap = if (n > 24) 2.dp.toPx() else 3.dp.toPx()
                val w = (size.width - gap * (n - 1)) / n
                val y = (size.height - t) / 2f
                for (i in 0 until n) {
                    val isCur = !finished && i == current
                    val col = when {
                        isCur -> accentCur
                        i < done -> accentDone
                        else -> track
                    }
                    val left = i * (w + gap)
                    drawRect(col, Offset(xOf(left, w), if (isCur) y - 2.dp.toPx() else y), Size(w, if (isCur) t + 4.dp.toPx() else t))
                }
            }
        }
    }
}


/* ───────────── امروز ───────────── */

/**
 * کارت بالای «امروز» (روزشمار کنکور و حلقهٔ پیشرفت) در ظاهرهای تازه:
 *  • کاشی نرم: کاشی گرد بنفش‌آبی ملایم با سایهٔ نرم.  • پررنگ: کارت زرد ملایم با قاب ۲dp.  • صفحهٔ کتاب: کاغذ با نوار رنگی بالا.
 */
@Composable
fun SkinHeroSurface(modifier: Modifier, contentPadding: Dp, content: @Composable ColumnScope.() -> Unit) {
    val skin = LocalLookSkin.current ?: return
    val c = MaterialTheme.colorScheme
    if (skin.flat) {
        // looks-10 «بی‌حواس‌پرتی»: بی زمینه و بی قاب، فقط خط نازک زیر
        Column(
            modifier
                .drawBehind { drawRect(c.outlineVariant, Offset(0f, size.height - 1.dp.toPx()), Size(size.width, 1.dp.toPx())) }
                .padding(vertical = contentPadding),
            content = content
        )
        return
    }
    when (skin.kind) {
        SkinKind.TILES -> Column(
            modifier
                .then(if (com.example.ui.calm.ds.CompactUi.on) Modifier else Modifier.shadow(3.dp, RoundedCornerShape(28.dp), clip = false))
                .clip(RoundedCornerShape(28.dp))
                .background(c.primaryContainer)
                .padding(contentPadding + 2.dp),
            content = content
        )
        SkinKind.BOLD -> Column(
            modifier
                .clip(RoundedCornerShape(6.dp))
                .background(c.secondaryContainer)
                .border(2.dp, c.onSurface, RoundedCornerShape(6.dp))
                .padding(contentPadding),
            content = content
        )
        SkinKind.PAGE -> Column(
            modifier
                .clip(RoundedCornerShape(6.dp))
                .background(c.surfaceContainerLowest)
                .border(1.dp, c.outlineVariant, RoundedCornerShape(6.dp))
                .drawBehind { drawRect(c.tertiary, Offset.Zero, Size(size.width, 4.dp.toPx())) }
                .padding(start = contentPadding, end = contentPadding, top = contentPadding + 4.dp, bottom = contentPadding),
            content = content
        )
    }
}

/** سوئیچ دو بخشی «امروز من / برنامه» در ظاهرهای تازه (همان کار، همان برچسب‌ها و برچسب‌های تست). */
@Composable
fun SkinSegmentSwitch(items: List<Triple<Int, String, String>>, selected: Int, onSelect: (Int) -> Unit) {
    val skin = LocalLookSkin.current ?: return
    val c = MaterialTheme.colorScheme
    val outerShape: Shape = when (skin.kind) {
        SkinKind.TILES -> RoundedCornerShape(50)
        SkinKind.BOLD -> RoundedCornerShape(6.dp)
        SkinKind.PAGE -> RoundedCornerShape(0.dp)
    }
    val innerShape: Shape = when (skin.kind) {
        SkinKind.TILES -> RoundedCornerShape(50)
        SkinKind.BOLD -> RoundedCornerShape(4.dp)
        SkinKind.PAGE -> RoundedCornerShape(0.dp)
    }
    val outer = when (skin.kind) {
        SkinKind.TILES -> Modifier.clip(outerShape).background(c.surfaceContainerHighest).padding(4.dp)
        SkinKind.BOLD -> Modifier.clip(outerShape).border(2.dp, c.onSurface, outerShape).padding(3.dp)
        SkinKind.PAGE -> Modifier.drawBehind {
            drawRect(c.outlineVariant, Offset(0f, size.height - 1.dp.toPx()), Size(size.width, 1.dp.toPx()))
        }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = ScreenPadding, top = 10.dp, bottom = 2.dp)
            .then(outer)
            .testTag("today_segment_switch"),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items.forEach { (idx, label, tag) ->
            val isSel = idx == selected
            val targetBg = when {
                !isSel || skin.kind == SkinKind.PAGE -> Color.Transparent
                skin.kind == SkinKind.TILES -> c.surfaceContainerLowest
                else -> c.primary
            }
            val targetFg = when {
                isSel && skin.kind == SkinKind.BOLD -> c.onPrimary
                isSel -> c.primary
                else -> c.onSurfaceVariant
            }
            val animSpec = if (transitionsEnabled()) tween<Color>(com.example.ui.calm.ds.Motion.SHORT) else tween(0)
            val bg by animateColorAsState(targetBg, animSpec, label = "skinSegBg")
            val fg by animateColorAsState(targetFg, animSpec, label = "skinSegFg")
            val interaction = remember { MutableInteractionSource() }
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .pressScale(interaction, 0.975f)
                    .keypadFocusRing(innerShape)
                    .clip(innerShape)
                    .background(bg)
                    .then(
                        if (isSel && skin.kind == SkinKind.PAGE) Modifier.drawBehind {
                            drawRect(c.tertiary, Offset(size.width * 0.2f, size.height - 3.dp.toPx()), Size(size.width * 0.6f, 3.dp.toPx()))
                        } else Modifier
                    )
                    .clickable(interactionSource = interaction, indication = LocalIndication.current, role = Role.Tab) {
                        if (!isSel) onSelect(idx)
                    }
                    .semantics { this.selected = isSel }
                    .testTag(tag)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/* ───────────── کارت‌های عمومی (درس‌ها، میان‌برها، کارت‌های درس) ───────────── */

/** شکل کارت در ظاهر فعلی ([default] برای ظاهرهای قبلی). */
@Composable
fun skinCardShape(default: Shape): Shape = LocalLookSkin.current?.cardShape ?: default

/** قاب کارت در ظاهر فعلی: صفحهٔ کتاب خط نازک کاغذی، کاشی نرم بی‌قاب، پررنگ قاب ۲dp. */
@Composable
fun skinCardBorder(default: androidx.compose.foundation.BorderStroke?): androidx.compose.foundation.BorderStroke? {
    val skin = LocalLookSkin.current ?: return default
    val c = MaterialTheme.colorScheme
    if (skin.flat) return null
    return when (skin.kind) {
        SkinKind.TILES -> null
        SkinKind.BOLD -> androidx.compose.foundation.BorderStroke(2.dp, c.outline)
        SkinKind.PAGE -> androidx.compose.foundation.BorderStroke(1.dp, c.outlineVariant)
    }
}

@Composable
fun skinCardColor(default: Color): Color = when {
    LocalLookSkin.current?.flat == true -> Color.Transparent
    LocalLookSkin.current != null -> MaterialTheme.colorScheme.surfaceContainerLowest
    else -> default
}

@Composable
fun skinCardShadow(): Dp = if (com.example.ui.calm.ds.CompactUi.on) 0.dp else LocalLookSkin.current?.cardShadow ?: 0.dp
