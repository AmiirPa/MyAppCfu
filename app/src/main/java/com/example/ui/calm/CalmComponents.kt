package com.example.ui.calm

import com.example.ui.calm.art.layeredShadow

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.outlined.Inbox
import ir.konkur.planner.ui.theme.harmonized
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.calm.art.rememberLoop
import com.example.ui.theme.LocalAppThemeController
import com.example.ui.theme.rememberUiPrefs

/*
 * سیستم طراحی نسخهٔ ۵: آرام، کم‌شلوغ و استاندارد Material 3.
 * - کارت‌ها بدون کادر پررنگ؛ عمق با رنگ سطح (tonal) و سایهٔ بسیار نرم.
 * - یک رنگ تأکیدی؛ گرادیان فقط در دکمهٔ اصلی و نشانگرهای پیشرفت.
 * - افشای تدریجی با بخش‌های تاشو (ExpandableSection).
 */

/** فاصلهٔ افقی استاندارد همهٔ صفحه‌ها (حاشیهٔ جادار و یکدست نسخهٔ ۶). */
val ScreenPadding = 20.dp

/** ضریب تراکم فعلی (فشرده/راحت/جادار). */
@Composable
fun densityFactor(): Float = rememberUiPrefs().density.factor

/** آیا حرکت‌های گذار و ورود فعال‌اند؟ */
@Composable
fun transitionsEnabled(): Boolean =
    rememberUiPrefs().transitionMotion && !com.example.ui.calm.art.reduceMotion()

/** بازخورد لمسی سبک در صورت روشن بودن لرزش در تنظیمات. */
@Composable
fun rememberHaptic(): () -> Unit {
    val haptic = LocalHapticFeedback.current
    val prefs = rememberUiPrefs()
    return remember(haptic, prefs.hapticsEnabled) {
        { if (prefs.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
    }
}

@Composable
private fun PaddingValues.scaled(f: Float): PaddingValues {
    if (f == 1f) return this
    val ld = LocalLayoutDirection.current
    return PaddingValues(
        start = calculateStartPadding(ld) * f,
        end = calculateEndPadding(ld) * f,
        top = calculateTopPadding() * f,
        bottom = calculateBottomPadding() * f
    )
}

/** کوچک‌شدن فنری هنگام لمس (بازخورد فشار). */
fun Modifier.pressScale(interaction: MutableInteractionSource, amount: Float = 0.97f): Modifier = composed {
    val pressed by interaction.collectIsPressedAsState()
    val enabled = transitionsEnabled()
    val s by animateFloatAsState(
        targetValue = if (pressed && enabled) amount else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "pressScale"
    )
    // perf: مقدار فنری فقط در مرحلهٔ رسم (graphicsLayer) خوانده می‌شود، نه در ترکیب؛
    // پس لمس هر کارت هیچ recomposition اضافه‌ای نمی‌سازد.
    this.graphicsLayer {
        scaleX = s
        scaleY = s
    }
}

/** ورود پلکانی: هر آیتم با کمی تأخیر از پایین و با محوشدگی ظاهر می‌شود (فقط بار اول). */
fun Modifier.staggerIn(index: Int): Modifier = composed {
    val enabled = transitionsEnabled()
    val progress = remember { Animatable(if (enabled) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (progress.value < 1f) {
            progress.animateTo(
                1f,
                tween(durationMillis = 340, delayMillis = (index.coerceAtMost(8)) * 40, easing = com.example.ui.calm.ds.Motion.Emphasized)
            )
        }
    }
    this.graphicsLayer {
        val p = progress.value
        alpha = p
        translationY = (1f - p) * 18.dp.toPx()
    }
}

/** معادل item با ورود پلکانی. */
fun LazyListScope.staggerItem(
    key: Any? = null,
    index: Int,
    content: @Composable LazyItemScope.() -> Unit
) {
    item(key = key) {
        val scope = this
        // Column (نه Box): بخش‌هایی که عنوان + کارت دارند زیر هم چیده شوند، نه روی هم.
        Column(Modifier.fillMaxWidth().staggerIn(index)) { scope.content() }
    }
}

/** افکت درخشش اسکلتی (shimmer) برای حالت بارگذاری. */
fun Modifier.shimmer(): Modifier = composed {
    val t = rememberLoop(1300, still = 0.5f)
    val base = MaterialTheme.colorScheme.surfaceVariant
    val hi = MaterialTheme.colorScheme.surface
    this.drawWithContent {
        val x = -size.width + t.value * size.width * 3f
        drawRect(
            Brush.linearGradient(
                listOf(base, hi.copy(alpha = 0.9f), base),
                start = Offset(x, 0f),
                end = Offset(x + size.width, size.height)
            )
        )
    }
}

/** بلوک اسکلتی گرد. */
@Composable
fun SkeletonBlock(modifier: Modifier = Modifier, height: Dp = 16.dp) {
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(10.dp))
            .shimmer()
    )
}

/**
 * کارت Material 3 Expressive (سبک پیکسل): سطح تُنال surfaceContainer، گوشهٔ ۲۴، بدون کادر و سایه.
 * [tonal] = کارت تأکیدی (ظرف رنگ اصلی). لمس: کوچک‌شدن فنری و تغییر شکل گوشه (۲۴ ← ۱۶).
 * [accentBorder] فقط برای سازگاری؛ کادر رنگی دیگر کشیده نمی‌شود (تأکید با رنگ ظرف است).
 */
@Composable
fun CalmCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    tonal: Boolean = false,
    accentBorder: Color? = null,
    contentPadding: PaddingValues = PaddingValues(Gap.l),
    content: @Composable ColumnScope.() -> Unit
) {
    MinimalCard(modifier, onClick, tonal, accentBorder, contentPadding, content)
}

@Composable
private fun MinimalCard(
    modifier: Modifier,
    onClick: (() -> Unit)?,
    tonal: Boolean,
    accentBorder: Color?,
    contentPadding: PaddingValues,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val base = modifier.fillMaxWidth()
    val container = when {
        tonal -> colors.primaryContainer
        accentBorder != null -> colors.surfaceContainerHigh
        else -> colors.surfaceContainer
    }
    val contentColor = if (tonal) colors.onPrimaryContainer else colors.onSurface
    if (onClick != null) {
        val haptic = rememberHaptic()
        val interaction = remember { MutableInteractionSource() }
        val shape = com.example.ui.calm.ds.rememberMorphShape(interaction, com.example.ui.calm.ds.Minimal.card, 16.dp)
        Surface(
            onClick = { haptic(); onClick() },
            modifier = base.minimalPress(interaction),
            shape = shape,
            color = container,
            contentColor = contentColor,
            interactionSource = interaction
        ) {
            androidx.compose.runtime.CompositionLocalProvider(
                com.example.ui.calm.ds.LocalHeroInk provides if (tonal) colors.onPrimaryContainer else androidx.compose.ui.graphics.Color.Unspecified
            ) {
                Column(modifier = Modifier.padding(contentPadding.scaled(densityFactor())), content = content)
            }
        }
    } else {
        Surface(
            modifier = base,
            shape = RoundedCornerShape(com.example.ui.calm.ds.Minimal.card),
            color = container,
            contentColor = contentColor
        ) {
            androidx.compose.runtime.CompositionLocalProvider(
                com.example.ui.calm.ds.LocalHeroInk provides if (tonal) colors.onPrimaryContainer else androidx.compose.ui.graphics.Color.Unspecified
            ) {
                Column(modifier = Modifier.padding(contentPadding.scaled(densityFactor())), content = content)
            }
        }
    }
}

/** سایه‌ها حذف شده‌اند (Expressive تخت و تُنال است)؛ برای سازگاری نگه داشته شده. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun Modifier.softShadow(isDark: Boolean, tonal: Boolean = false): Modifier = this

/** فاصله‌گذاری یکدست نسخهٔ ۶ (همهٔ صفحه‌ها از همین مقادیر استفاده می‌کنند). */
object Gap {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
    /** فاصلهٔ عمودی بین کارت‌های پشت‌سرهم. */
    val between = 12.dp
}

/** عنوان بخش (سبک پیکسل): برچسب کوچک پررنگ به رنگ اصلی، با دکمهٔ متنی اختیاری در انتها. */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: (() -> Unit)? = null
) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding + 4.dp, end = if (action != null) 8.dp else ScreenPadding, top = 24.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = c.primary,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (action != null && onAction != null) {
            androidx.compose.material3.TextButton(
                onClick = onAction,
                shape = com.example.ui.calm.ds.Minimal.pill,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.heightIn(min = 40.dp)
            ) {
                Text(action, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

/** نشانهٔ کنار سرتیتر — در Expressive کشیده نمی‌شود (برای سازگاری). */
@Suppress("UNUSED_PARAMETER")
@Composable
fun SectionAccentTick(modifier: Modifier = Modifier) {}

/**
 * گروه ردیف‌ها (سبک تنظیمات پیکسل / Expressive): ردیف‌ها سطح‌های جدا با گوشهٔ داخلی ۴ و فاصلهٔ ۲،
 * گوشه‌های بیرونی گروه ۲۴.
 */
@Composable
fun GroupCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier
            .padding(horizontal = ScreenPadding)
            .fillMaxWidth()
            .clip(RoundedCornerShape(com.example.ui.calm.ds.Minimal.card)),
        verticalArrangement = Arrangement.spacedBy(com.example.ui.calm.ds.Minimal.groupGap)
    ) {
        androidx.compose.runtime.CompositionLocalProvider(LocalInGroupCard provides true) { content() }
    }
}

/** آیا داخل GroupCard مینیمال هستیم؟ (ردیف‌ها سطح خودشان را می‌کشند.) */
internal val LocalInGroupCard = androidx.compose.runtime.staticCompositionLocalOf { false }

/** ردیف استاندارد داخل GroupCard: آیکون، عنوان، توضیح، مقدار و فلش. */
@Composable
fun GroupRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    tint: Color = MaterialTheme.colorScheme.primary,
    trailingText: String? = null,
    showChevron: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    val haptic = rememberHaptic()
    val segment = LocalInGroupCard.current
    val segColor = c.surfaceContainer
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (segment) Modifier
                    .clip(RoundedCornerShape(com.example.ui.calm.ds.Minimal.groupInner))
                    .background(segColor)
                else Modifier
            )
            .heightIn(min = if (segment) 64.dp else 60.dp)
            .clickable { haptic(); onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when {
            leading != null -> { leading(); Spacer(Modifier.width(Gap.m)) }
            icon != null -> {
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(c.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) { Icon(icon, contentDescription = null, tint = c.onSecondaryContainer, modifier = Modifier.size(22.dp)) }
                Spacer(Modifier.width(Gap.m))
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = c.onSurface,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (!trailingText.isNullOrBlank()) {
            Spacer(Modifier.width(Gap.s))
            Text(
                text = trailingText,
                style = MaterialTheme.typography.labelMedium,
                color = c.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 140.dp)
            )
        }
        if (showChevron) {
            Spacer(Modifier.width(Gap.xs))
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = c.onSurfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/** جداکنندهٔ داخل گروه: در Expressive فاصلهٔ ۲dp بین ردیف‌ها خودش جداکننده است. */
@Composable
fun GroupDivider(inset: Dp = 62.dp) {
    if (LocalInGroupCard.current) return
    Spacer(Modifier.height(com.example.ui.calm.ds.Minimal.groupGap).padding(start = inset))
}

/** کاشی میان‌بر کوچک (دو یا سه در یک ردیف). */
@Composable
fun ShortcutTile(
    title: String,
    subtitle: String?,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    CalmCard(modifier = modifier, onClick = onClick, contentPadding = PaddingValues(14.dp)) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(Gap.m))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 4,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * نشانک کپسولی کوچک (Expressive): ظرف تُنال surfaceContainerHighest، متن onSurfaceVariant، و اگر رنگی داده شود
 * فقط یک نقطهٔ کوچک هماهنگ‌شده با طرح. [containerColor] صریح هنوز پذیرفته می‌شود.
 */
@Composable
fun StatusPill(
    text: String,
    color: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = Color.Unspecified,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    val explicit = containerColor != Color.Unspecified
    Surface(
        shape = com.example.ui.calm.ds.Minimal.pill,
        color = if (explicit) containerColor else c.surfaceContainerHighest,
        modifier = modifier
    ) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (!explicit && color != c.primary && color != c.onSurfaceVariant) {
                val dot = color.harmonized()
                Box(Modifier.size(6.dp).clip(CircleShape).background(dot))
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (explicit) color else if (color == c.primary) c.primary else c.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** کادر جستجوی مدرن و نرم (پرشده، بدون کادر تا فوکوس). */
@Composable
fun ModernSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(imageVector = Icons.Filled.Search, contentDescription = null, tint = colors.onSurfaceVariant)
        },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(imageVector = Icons.Filled.Close, contentDescription = "پاک کردن جستجو", tint = colors.onSurfaceVariant)
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = colors.surfaceContainerHigh,
            unfocusedContainerColor = colors.surfaceContainerHigh,
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
            cursorColor = colors.primary
        ),
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp)
    )
}

/** فاصلهٔ جداکننده (Expressive خط مویی ندارد؛ فاصله جدا می‌کند). */
@Composable
fun MinimalDivider(modifier: Modifier = Modifier) {
    Spacer(modifier.fillMaxWidth().height(4.dp))
}

/** ردیف خوانا با هدف لمس استاندارد. */
@Composable
fun MinimalListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailingText: String? = null,
    showChevron: Boolean = true,
    progress: Float? = null,
    leading: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    val haptic = rememberHaptic()
    val f = densityFactor()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { haptic(); onClick() }
            .padding(horizontal = ScreenPadding, vertical = 14.dp * f),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(14.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (progress != null) {
                Spacer(Modifier.height(8.dp))
                ThinProgress(progress, height = 4.dp)
            }
        }
        if (!trailingText.isNullOrBlank()) {
            Spacer(Modifier.width(10.dp))
            Text(
                text = trailingText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 160.dp)
            )
        }
        if (showChevron) {
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}


/**
 * سربرگ صفحهٔ اصلی (سبک پیکسل / Expressive): عنوان درشت و پررنگ، زیرعنوان آرام، کنش اختیاری در انتها.
 * [art] دیگر کشیده نمی‌شود (بدون تصویر سنگین).
 */
@Composable
fun ScreenTitle(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    @Suppress("UNUSED_PARAMETER") art: (@Composable (Modifier) -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 16.dp, top = 28.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing.invoke()
        }
    }
}

/** سربرگ صفحه‌های داخلی: نوار بالای بزرگ پیکسلی (دکمهٔ بازگشت تُنال + عنوان درشت Expressive). */
@Composable
fun BackHeader(title: String, subtitle: String? = null, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    com.example.ui.calm.ds.LargeTitleBar(title = title, subtitle = subtitle, onBack = onBack, actions = trailing)
}

/** عنوان بخش (همان سبک [SectionHeader]). */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.padding(start = ScreenPadding + 4.dp, end = ScreenPadding, top = 24.dp, bottom = 8.dp),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
}

/**
 * بخش تاشو برای افشای تدریجی: عنوان و خلاصه همیشه دیده می‌شوند و محتوا با لمس باز می‌شود.
 * هیچ محتوایی حذف نمی‌شود؛ فقط پشت یک لمس قرار می‌گیرد.
 */
@Composable
fun ExpandableSection(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    initiallyExpanded: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    horizontalPadding: Dp = ScreenPadding,
    content: @Composable ColumnScope.() -> Unit
) {
    var expanded by rememberSaveable(title) { mutableStateOf(initiallyExpanded) }
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, tween(250), label = "expandArrow")
    CalmCard(modifier = modifier.padding(horizontal = horizontalPadding, vertical = 6.dp), contentPadding = PaddingValues(0.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leading != null) { leading(); Spacer(Modifier.width(12.dp)) }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                if (!subtitle.isNullOrBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 4, overflow = TextOverflow.Ellipsis)
                }
            }
            Icon(
                Icons.Filled.KeyboardArrowDown,
                contentDescription = if (expanded) "بستن" else "باز کردن",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.graphicsLayer { rotationZ = rotation }
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(260)) + fadeIn(tween(260)),
            exit = shrinkVertically(tween(200)) + fadeOut(tween(160))
        ) {
            Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp), content = content)
        }
    }
}

/**
 * نوار پیشرفت Expressive: پرشدگی گرد با فاصله از ریل و نقطهٔ پایان؛ نوارهای ضخیم‌تر (≥ ۸dp) موجی‌اند.
 */
@Composable
fun ThinProgress(
    fraction: Float,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp,
    barColor: Color = MaterialTheme.colorScheme.primary
) {
    val wavy = height >= 8.dp
    com.example.ui.calm.ds.WavyProgress(
        fraction = fraction,
        modifier = modifier,
        color = barColor,
        trackColor = MaterialTheme.colorScheme.secondaryContainer,
        thickness = if (wavy) 4.dp else height.coerceAtMost(6.dp),
        wavy = wavy,
        height = if (wavy) height.coerceAtLeast(10.dp) else height
    )
}

private fun Color.compositeMix(other: Color): Color = androidx.compose.ui.graphics.lerp(this, other, 0.35f)
private fun Color.softMix(other: Color): Color = androidx.compose.ui.graphics.lerp(this, other, 0.22f)

/** حلقهٔ پیشرفت Expressive (قوس موجی با فاصله از ریل). */
@Composable
fun ProgressRing(
    fraction: Float,
    size: Dp = 56.dp,
    stroke: Dp = 6.dp,
    label: String? = null,
    barColor: Color = MaterialTheme.colorScheme.primary
) {
    com.example.ui.calm.ds.WavyRing(
        fraction = fraction, size = size, stroke = stroke.coerceAtMost(6.dp), color = barColor,
        trackColor = MaterialTheme.colorScheme.secondaryContainer, label = label,
        labelColor = MaterialTheme.colorScheme.onSurface
    )
}

/** ردیف کارتی مدرن: آیکون رنگی، عنوان، توضیح کوتاه، پیشرفت و فلش. */
@Composable
fun CalmRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    leading: (@Composable () -> Unit)? = null,
    trailingText: String? = null,
    showChevron: Boolean = true,
    progress: Float? = null,
    onClick: () -> Unit
) {
    val f = densityFactor()
    CalmCard(
        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp * f),
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            when {
                leading != null -> { leading(); Spacer(Modifier.width(14.dp)) }
                icon != null -> { IconBubble(icon); Spacer(Modifier.width(14.dp)) }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (progress != null) {
                    Spacer(Modifier.height(8.dp))
                    ThinProgress(progress, height = 5.dp)
                }
            }
            if (trailingText != null) {
                Spacer(Modifier.width(10.dp))
                Text(
                    text = trailingText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            if (showChevron) {
                Spacer(Modifier.width(4.dp))
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun IconBubble(icon: ImageVector, size: Dp = 42.dp, @Suppress("UNUSED_PARAMETER") tint: Color = MaterialTheme.colorScheme.primary) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(size * 0.52f))
    }
}

/** پیام آرام (حالت خالی یا آماده‌سازی): سطح تُنال گرد. */
@Composable
fun QuietNote(text: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(com.example.ui.calm.ds.Minimal.card),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 8.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** حالت خالی Expressive: نشان کوکی تُنال و پیام (بدون تصویر سنگین). */
@Composable
fun EmptyStateView(
    message: String,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") art: @Composable (Modifier) -> Unit = {}
) {
    val c = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        com.example.ui.calm.ds.CookieIcon(
            Icons.Outlined.Inbox, size = 80.dp,
            container = c.secondaryContainer, content = c.onSecondaryContainer
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = c.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

/** کارت قهرمانی Expressive: ظرف رنگ اصلی (تُنال)، عنوان پررنگ، بدون تصویر و گرادیان. */
@Composable
fun HeroBanner(
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") art: (@Composable (Modifier) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null
) {
    val c = MaterialTheme.colorScheme
    CalmCard(modifier = modifier, onClick = onClick, tonal = true, contentPadding = PaddingValues(20.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = c.onPrimaryContainer)
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = c.onPrimaryContainer.copy(alpha = 0.8f))
        }
        if (footer != null) {
            Spacer(Modifier.height(16.dp))
            footer()
        }
    }
}

/** دکمهٔ اصلی Expressive: کپسول پر رنگ اصلی، ارتفاع ۵۶، با تغییر شکل گوشه هنگام لمس. */
@Composable
fun PrimaryAction(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    MinimalPrimaryAction(text, modifier, enabled, icon, onClick)
}

/** دکمهٔ اصلی مینیمال مدرن (سبک پیکسل): کپسول پرِ رنگ اصلی، ارتفاع ۵۲، بدون سایه و برق. */
@Composable
private fun MinimalPrimaryAction(
    text: String,
    modifier: Modifier,
    enabled: Boolean,
    icon: ImageVector?,
    onClick: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    val haptic = rememberHaptic()
    val interaction = remember { MutableInteractionSource() }
    androidx.compose.material3.Button(
        onClick = { haptic(); onClick() },
        enabled = enabled,
        interactionSource = interaction,
        modifier = modifier
            .heightIn(min = com.example.ui.calm.ds.Minimal.buttonHeight)
            .minimalPress(interaction),
        shape = com.example.ui.calm.ds.rememberMorphShape(interaction, 28.dp, 12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = c.primary,
            contentColor = c.onPrimary,
            disabledContainerColor = c.onSurface.copy(alpha = 0.12f),
            disabledContentColor = c.onSurface.copy(alpha = 0.38f)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
        contentPadding = PaddingValues(horizontal = 24.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** بازخورد فشار مینیمال: مقیاس ۰٫۹۸ با فنر «لمس» جدول حرکت؛ فقط در مرحلهٔ رسم. */
fun Modifier.minimalPress(interaction: MutableInteractionSource): Modifier = composed {
    val pressed by interaction.collectIsPressedAsState()
    val enabled = transitionsEnabled()
    val s by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.98f else 1f,
        animationSpec = com.example.ui.calm.ds.Minimal.pressSpring(),
        label = "minimalPress"
    )
    this.graphicsLayer {
        scaleX = s
        scaleY = s
    }
}

/** دکمهٔ ثانویهٔ Expressive: کپسول تُنال (ظرف رنگ دوم)، با تغییر شکل گوشه هنگام لمس. */
@Composable
fun SecondaryAction(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    val haptic = rememberHaptic()
    val interaction = remember { MutableInteractionSource() }
    androidx.compose.material3.FilledTonalButton(
        onClick = { haptic(); onClick() },
        enabled = enabled,
        interactionSource = interaction,
        modifier = modifier.heightIn(min = com.example.ui.calm.ds.Minimal.buttonHeight).minimalPress(interaction),
        shape = com.example.ui.calm.ds.rememberMorphShape(interaction, 28.dp, 12.dp),
        contentPadding = PaddingValues(horizontal = 24.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * رنگ یک درس (یا هر رنگ تأکیدی دستی) هماهنگ با طرح فعلی: فام کمی به‌سوی رنگ اصلی و تُن مناسب نقطه/آیکون.
 * فقط برای نقطه‌ها، آیکون‌ها و نوارهای باریک؛ نه زمینهٔ کارت.
 */
@Composable
fun readableAccent(color: Color): Color = color.harmonized()

/**
 * رنگ‌های تأکیدی معنایی نسخهٔ ۶؛ همه از MaterialTheme.colorScheme خوانده می‌شوند تا
 * Material You (رنگ پویا از تصویر زمینه) و پالت‌های جایگزین در همه‌جا اعمال شوند.
 */
object Tone {
    val primary: Color @Composable get() = MaterialTheme.colorScheme.primary
    val secondary: Color @Composable get() = MaterialTheme.colorScheme.secondary
    val tertiary: Color @Composable get() = MaterialTheme.colorScheme.tertiary
    val error: Color @Composable get() = MaterialTheme.colorScheme.error
    val neutral: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
}
