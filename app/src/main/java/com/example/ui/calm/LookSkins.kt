package com.example.ui.calm

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
    val titleSize: Float
) {
    val cardShape: Shape get() = RoundedCornerShape(cardRadius)
    val buttonShape: Shape get() = if (kind == SkinKind.TILES) RoundedCornerShape(percent = 50) else RoundedCornerShape(buttonRadius)
}

private val PageSkin = LookSkin(SkinKind.PAGE, cardRadius = 6.dp, cardBorder = 1.dp, cardShadow = 0.dp, buttonRadius = 10.dp, bodySize = 19f, bodyLine = 36f, titleSize = 24f)
private val TilesSkin = LookSkin(SkinKind.TILES, cardRadius = 26.dp, cardBorder = 0.dp, cardShadow = 3.dp, buttonRadius = 28.dp, bodySize = 18f, bodyLine = 33f, titleSize = 23f)
private val BoldSkin = LookSkin(SkinKind.BOLD, cardRadius = 6.dp, cardBorder = 2.dp, cardShadow = 0.dp, buttonRadius = 6.dp, bodySize = 18.5f, bodyLine = 33f, titleSize = 22f)

/** پوستهٔ هر ظاهر؛ ظاهرهای قبلی (آرام، فشرده، کارت بزرگ، فقط متن) پوسته ندارند و همان کشیدن قبلی را دارند. */
val AppLook.skin: LookSkin?
    get() = when (this) {
        AppLook.PAGE -> PageSkin
        AppLook.TILES -> TilesSkin
        AppLook.BOLD -> BoldSkin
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
fun LookSkin.scheme(dark: Boolean): ColorScheme = when (kind) {
    SkinKind.PAGE -> if (!dark) lightColorScheme(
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
    SkinKind.TILES -> if (!dark) lightColorScheme(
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
    SkinKind.BOLD -> if (!dark) lightColorScheme(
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
    when (skin.kind) {
        SkinKind.PAGE -> Column(Modifier.fillMaxWidth().testTag("skin_step_header")) {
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
        SkinKind.TILES -> Column(Modifier.fillMaxWidth().testTag("skin_step_header")) {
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
        SkinKind.BOLD -> Column(Modifier.fillMaxWidth().testTag("skin_step_header")) {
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
            Box(Modifier.fillMaxWidth().height(3.dp).background(c.onSurface))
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
    when (skin.kind) {
        SkinKind.PAGE -> Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(24.dp).height(3.dp).background(c.tertiary, RoundedCornerShape(2.dp)))
            Spacer(Modifier.width(8.dp))
            Text(text, style = st, fontWeight = FontWeight.Bold, color = c.primary)
        }
        SkinKind.TILES -> Text(
            text, style = st, fontWeight = FontWeight.Bold, color = c.onPrimary,
            modifier = Modifier.clip(RoundedCornerShape(50)).background(c.primary).padding(horizontal = 14.dp, vertical = 5.dp)
        )
        SkinKind.BOLD -> Text(
            text, style = st, fontWeight = FontWeight.ExtraBold, color = c.onPrimary,
            modifier = Modifier.background(c.primary, RoundedCornerShape(4.dp)).padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
    Spacer(Modifier.height(12.dp))
}

/** متن کتاب گام: «صفحهٔ تمیز». در «کاشی نرم» برگهٔ سفید گرد روی زمینهٔ خاکستری-آبی؛ در بقیه همان صفحه. */
@Composable
fun SkinPage(content: @Composable ColumnScope.() -> Unit) {
    val skin = LocalLookSkin.current
    val c = MaterialTheme.colorScheme
    if (skin?.kind == SkinKind.TILES) {
        Column(
            Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(24.dp), clip = false)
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
        when (skin.kind) {
            SkinKind.TILES -> Box(
                Modifier.size(38.dp).clip(CircleShape).background(col.copy(alpha = if (isDarkBg()) 0.26f else 0.16f)),
                contentAlignment = Alignment.Center
            ) { Icon(block.icon(), contentDescription = null, tint = col, modifier = Modifier.size(20.dp)) }
            else -> Icon(block.icon(), contentDescription = null, tint = fg, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, textDirection = TextDirection.Rtl),
                fontWeight = if (skin.kind == SkinKind.BOLD) FontWeight.ExtraBold else FontWeight.Bold,
                color = fg,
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
    when (skin.kind) {
        SkinKind.PAGE -> Column(
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .background(mix(col, c.surfaceContainerLowest, if (dark) 0.12f else 0.06f))
                .startBar(col, 3.dp)
                .then(tagged)
                .padding(start = 18.dp, end = 16.dp, top = 14.dp, bottom = 16.dp)
        ) {
            if (title != null) {
                SkinBlockHeader(block, title, subtitle, onBand = false)
                Spacer(Modifier.height(10.dp))
            }
            content()
        }
        SkinKind.TILES -> Column(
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
        SkinKind.BOLD -> Column(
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
    val shape: Shape = when (skin.kind) {
        SkinKind.PAGE -> RoundedCornerShape(4.dp)
        SkinKind.TILES -> RoundedCornerShape(22.dp)
        SkinKind.BOLD -> RoundedCornerShape(6.dp)
    }
    val frame = when (skin.kind) {
        SkinKind.PAGE -> Modifier.drawBehind {
            val y1 = 0f
            val y2 = size.height - 1.dp.toPx()
            drawRect(c.outlineVariant, Offset(0f, y1), Size(size.width, 1.dp.toPx()))
            drawRect(c.outlineVariant, Offset(0f, y2), Size(size.width, 1.dp.toPx()))
        }
        SkinKind.TILES -> Modifier.clip(shape).background(c.surfaceContainerLowest)
        SkinKind.BOLD -> Modifier.clip(shape).border(2.dp, c.outline, shape)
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
            Icon(block.icon(), contentDescription = null, tint = col, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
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
            if (!show) {
                val shape = skin.buttonShape
                Row(
                    Modifier
                        .heightIn(min = 48.dp)
                        .keypadFocusRing(shape)
                        .clip(shape)
                        .border(if (skin.kind == SkinKind.BOLD) 2.dp else 1.dp, col, shape)
                        .clickable(role = Role.Button) { show = true }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("skin_practice_reveal"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Visibility, contentDescription = null, tint = col, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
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
    val h = when (skin.kind) {
        SkinKind.PAGE -> 14.dp
        SkinKind.TILES -> 16.dp
        SkinKind.BOLD -> 16.dp
    }
    val track = when (skin.kind) {
        SkinKind.PAGE -> c.outlineVariant
        SkinKind.TILES -> c.surfaceContainerHighest
        SkinKind.BOLD -> c.outlineVariant
    }
    val accentDone = if (skin.kind == SkinKind.BOLD) c.onSurface else c.primary
    val accentCur = when (skin.kind) {
        SkinKind.PAGE -> c.tertiary
        SkinKind.TILES -> c.primary
        SkinKind.BOLD -> c.secondary
    }
    Canvas(
        modifier
            .fillMaxWidth()
            .height(h)
            .let { if (onClick != null) it.clickable(role = Role.Button, onClickLabel = "فهرست بخش‌ها") { onClick() } else it }
            .testTag("lesson_step_track")
    ) {
        val rtl = layoutDirection == LayoutDirection.Rtl
        fun xOf(left: Float, w: Float) = if (rtl) size.width - left - w else left
        when (skin.kind) {
            SkinKind.PAGE -> {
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
            SkinKind.TILES -> {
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
            SkinKind.BOLD -> {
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
    when (skin.kind) {
        SkinKind.TILES -> Column(
            modifier
                .shadow(3.dp, RoundedCornerShape(28.dp), clip = false)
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
            val bg = when {
                !isSel || skin.kind == SkinKind.PAGE -> Color.Transparent
                skin.kind == SkinKind.TILES -> c.surfaceContainerLowest
                else -> c.primary
            }
            val fg = when {
                isSel && skin.kind == SkinKind.BOLD -> c.onPrimary
                isSel -> c.primary
                else -> c.onSurfaceVariant
            }
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .keypadFocusRing(innerShape)
                    .clip(innerShape)
                    .background(bg)
                    .then(
                        if (isSel && skin.kind == SkinKind.PAGE) Modifier.drawBehind {
                            drawRect(c.tertiary, Offset(size.width * 0.2f, size.height - 3.dp.toPx()), Size(size.width * 0.6f, 3.dp.toPx()))
                        } else Modifier
                    )
                    .clickable(role = Role.Tab) { if (!isSel) onSelect(idx) }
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
    return when (skin.kind) {
        SkinKind.TILES -> null
        SkinKind.BOLD -> androidx.compose.foundation.BorderStroke(2.dp, c.outline)
        SkinKind.PAGE -> androidx.compose.foundation.BorderStroke(1.dp, c.outlineVariant)
    }
}

@Composable
fun skinCardColor(default: Color): Color = if (LocalLookSkin.current != null) MaterialTheme.colorScheme.surfaceContainerLowest else default

@Composable
fun skinCardShadow(): Dp = LocalLookSkin.current?.cardShadow ?: 0.dp
