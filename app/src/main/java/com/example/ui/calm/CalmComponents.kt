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
import com.example.ui.svgtext.Text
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
fun Modifier.pressScale(interaction: MutableInteractionSource, amount: Float = 0.97f): Modifier = if (com.example.ui.theme.UiStyleState.minimal) this.pressScaleMinimal(interaction = interaction, amount = amount) else this.pressScaleClassic(interaction = interaction, amount = amount)

private fun Modifier.pressScaleClassic(interaction: MutableInteractionSource, amount: Float = 0.97f): Modifier = composed {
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

@Suppress("UNUSED_PARAMETER")
private fun Modifier.pressScaleMinimal(interaction: MutableInteractionSource, amount: Float = 0.97f): Modifier = this // minimal-ui: بدون جهش فنری

/** ورود پلکانی: هر آیتم با کمی تأخیر از پایین و با محوشدگی ظاهر می‌شود (فقط بار اول). */
fun Modifier.staggerIn(index: Int): Modifier = if (com.example.ui.theme.UiStyleState.minimal) this.staggerInMinimal(index = index) else this.staggerInClassic(index = index)

private fun Modifier.staggerInClassic(index: Int): Modifier = composed {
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

@Suppress("UNUSED_PARAMETER")
private fun Modifier.staggerInMinimal(index: Int): Modifier = this // minimal-ui: محتوا بی‌حرکت ظاهر می‌شود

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
fun Modifier.shimmer(): Modifier = if (com.example.ui.theme.UiStyleState.minimal) this.shimmerMinimal() else this.shimmerClassic()

private fun Modifier.shimmerClassic(): Modifier = composed {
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

private fun Modifier.shimmerMinimal(): Modifier = composed {
    // minimal-ui: بلوک اسکلتی تخت و بی‌حرکت.
    this.background(MaterialTheme.colorScheme.surfaceVariant)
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

/** کارت مینیمال نسخهٔ ۶: سطح تخت، کادر بسیار ظریف، بدون سایهٔ سنگین؛ بازخورد لمسی نرم. */
@Composable
fun CalmCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    tonal: Boolean = false,
    accentBorder: Color? = null,
    contentPadding: PaddingValues = PaddingValues(Gap.l),
    content: @Composable ColumnScope.() -> Unit
) {
    if (com.example.ui.theme.isWashUi()) com.example.ui.wash.CalmCardWash(modifier = modifier, onClick = onClick, tonal = tonal, accentBorder = accentBorder, contentPadding = contentPadding, content = content) else if (com.example.ui.theme.isMinimalUi()) CalmCardMinimal(modifier = modifier, onClick = onClick, tonal = tonal, accentBorder = accentBorder, contentPadding = contentPadding, content = content) else CalmCardClassic(modifier = modifier, onClick = onClick, tonal = tonal, accentBorder = accentBorder, contentPadding = contentPadding, content = content)
}

@Composable
private fun CalmCardClassic(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    tonal: Boolean = false,
    accentBorder: Color? = null,
    contentPadding: PaddingValues = PaddingValues(Gap.l),
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.red < 0.5f
    val haptic = rememberHaptic()
    val interactiveModifier = if (onClick != null) {
        val interaction = remember { MutableInteractionSource() }
        val indication = androidx.compose.foundation.LocalIndication.current
        modifier
            .fillMaxWidth()
            .pressScale(interaction, 0.985f)
            .softShadow(isDark, tonal)
            .clip(MaterialTheme.shapes.large)
            .clickable(interactionSource = interaction, indication = indication) {
                haptic()
                onClick()
            }
    } else {
        modifier
            .fillMaxWidth()
            .softShadow(isDark, tonal)
            .clip(MaterialTheme.shapes.large)
    }
    // v7-ui: سطح تُنال آرام؛ بدون سایه و بدون کادر رنگی. جدایی از زمینه فقط با یک پلهٔ رنگ و خط مویی.
    // ui-beauty: در شب لبهٔ بالایی کارت یک «نور لبه» بسیار ظریف می‌گیرد (گرادیان سفید شفاف ← هیچ)
    // تا کارت‌ها مثل لایه‌های شیشه‌ای روی زمینه بنشینند؛ در روز خط مویی ملایم می‌ماند.
    val border = remember(isDark, tonal, colors.outlineVariant, accentBorder) {
        when {
            accentBorder != null -> BorderStroke(0.9.dp, accentBorder.copy(alpha = if (isDark) 0.38f else 0.32f))
            isDark -> BorderStroke(
                0.8.dp,
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = if (tonal) 0.10f else 0.085f), Color.White.copy(alpha = 0.015f))
                )
            )
            tonal -> null
            else -> BorderStroke(0.6.dp, colors.outlineVariant.copy(alpha = 0.5f))
        }
    }
    Surface(
        modifier = interactiveModifier,
        shape = MaterialTheme.shapes.large,
        color = when {
            tonal -> colors.primaryContainer.copy(alpha = if (isDark) 0.55f else 0.7f)
            isDark -> colors.surfaceContainerHigh
            else -> colors.surfaceContainerLowest
        },
        shadowElevation = 0.dp,
        border = border
    ) {
        Column(modifier = Modifier.padding(contentPadding.scaled(densityFactor())), content = content)
    }
}

@Composable
private fun CalmCardMinimal(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    tonal: Boolean = false,
    accentBorder: Color? = null,
    contentPadding: PaddingValues = PaddingValues(Gap.l),
    content: @Composable ColumnScope.() -> Unit
) {
    // مینیمال گرم: سطح سفید با خط مویی گرم و سایهٔ بسیار نرم (فقط روشن)؛ کارت تُنال = زمینهٔ رنگی ملایم.
    val colors = MaterialTheme.colorScheme
    val haptic = rememberHaptic()
    val shape = MaterialTheme.shapes.large
    // ui-clarity: کارت داخل کارت ← تخت (بدون قاب، سایه و زمینه)؛ محتوا و لمس همان است.
    val depth = LocalMinimalCardDepth.current
    if (depth > 0) {
        val flat = modifier.fillMaxWidth().clip(shape).let { m ->
            if (onClick != null) m.clickable { haptic(); onClick() } else m
        }
        Column(modifier = flat.padding(contentPadding.scaled(densityFactor()))) {
            androidx.compose.runtime.CompositionLocalProvider(LocalMinimalCardDepth provides depth + 1) { content() }
        }
        return
    }
    val dark = colors.background.red < 0.5f
    val lifted = modifier.fillMaxWidth().then(
        if (!dark && !tonal) Modifier.shadow(
            com.example.ui.calm.ds.MinimalTokens.cardElevation, shape, clip = false,
            ambientColor = colors.primary.copy(alpha = 0.22f), spotColor = colors.primary.copy(alpha = 0.22f)
        ) else Modifier
    )
    val base = lifted.clip(shape)
    val interactiveModifier = if (onClick != null) {
        base.clickable { haptic(); onClick() }
    } else base
    val border = when {
        accentBorder != null -> BorderStroke(1.dp, accentBorder.copy(alpha = 0.45f))
        tonal -> null
        else -> BorderStroke(1.dp, colors.outlineVariant)
    }
    Surface(
        modifier = interactiveModifier,
        shape = shape,
        color = if (tonal) colors.surfaceContainerHigh else colors.surface,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = border
    ) {
        Column(modifier = Modifier.padding(contentPadding.scaled(densityFactor()))) {
            androidx.compose.runtime.CompositionLocalProvider(LocalMinimalCardDepth provides depth + 1) { content() }
        }
    }
}

/**
 * سایهٔ بسیار نرم و پخش (فقط حالت روز): کارت‌ها به‌جای کادر تیره با یک هالهٔ ملایم از زمینه جدا می‌شوند.
 * در حالت شب/مشکی سایه دیده نمی‌شود و جدایی با رنگ سطح انجام می‌شود.
 */
@Composable
fun Modifier.softShadow(isDark: Boolean, tonal: Boolean = false): Modifier = if (com.example.ui.theme.isMinimalUi()) this.softShadowMinimal(isDark = isDark, tonal = tonal) else this.softShadowClassic(isDark = isDark, tonal = tonal)

@Composable
private fun Modifier.softShadowClassic(isDark: Boolean, tonal: Boolean = false): Modifier {
    // v7 واقع‌گرا (کاربر ۱۴۰۵/۰۹/۱۳): سایهٔ دولایهٔ نرم (محیطی + تماسی) فقط در حالت روز.
    if (isDark || tonal) return this
    val shape = MaterialTheme.shapes.large
    return this.layeredShadow(shape, Color(0xFF1E293B).copy(alpha = 0.45f), elevation = 6.dp)
}

@Suppress("UNUSED_PARAMETER")
@Composable
private fun Modifier.softShadowMinimal(isDark: Boolean, tonal: Boolean = false): Modifier = this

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

/** عنوان بخش با دکمهٔ متنی اختیاری در انتها («همه»، «ویرایش»…). */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: (() -> Unit)? = null
) {
    if (com.example.ui.theme.isWashUi()) com.example.ui.wash.SectionHeaderWash(title, modifier, action, onAction) else if (com.example.ui.theme.isMinimalUi()) SectionHeaderMinimal(title = title, modifier = modifier, action = action, onAction = onAction) else SectionHeaderClassic(title = title, modifier = modifier, action = action, onAction = onAction)
}

@Composable
private fun SectionHeaderClassic(
    title: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: (() -> Unit)? = null
) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = if (action != null) 8.dp else ScreenPadding, top = 26.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Graphics Pro: نشانهٔ کوچک عمودی گرادیانی کنار هر سرتیتر بخش (ریتم بصری یکدست؛ زیرخط نیست)
        SectionAccentTick()
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = c.onBackground,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (action != null && onAction != null) {
            androidx.compose.material3.TextButton(
                onClick = onAction,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text(action, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun SectionHeaderMinimal(
    title: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: (() -> Unit)? = null
) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = if (action != null) 8.dp else ScreenPadding, top = 32.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = minimalSectionTitleStyle(),
            color = minimalSectionTitleColor(),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (action != null && onAction != null) {
            androidx.compose.material3.TextButton(
                onClick = onAction,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text(action, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}

/** نشانهٔ عمودی گرادیانی (اصلی ← سوم) کنار سرتیتر بخش. */
@Composable
fun SectionAccentTick(modifier: Modifier = Modifier) {
    if (com.example.ui.theme.isMinimalUi()) SectionAccentTickMinimal(modifier = modifier) else SectionAccentTickClassic(modifier = modifier)
}

@Composable
private fun SectionAccentTickClassic(modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Box(
        modifier
            .width(4.dp)
            .height(18.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Brush.verticalGradient(listOf(c.primary, androidx.compose.ui.graphics.lerp(c.primary, c.tertiary, 0.7f))))
    )
}

@Composable
@Suppress("UNUSED_PARAMETER")
private fun SectionAccentTickMinimal(modifier: Modifier = Modifier) = Unit // minimal-ui: نشانهٔ رنگی کنار سرتیتر حذف شد

/** کارت گروهی: چند ردیف هم‌خانواده زیر هم با جداکنندهٔ ظریف (الگوی تنظیمات iOS/Material). */
@Composable
fun GroupCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    CalmCard(
        modifier = modifier.padding(horizontal = ScreenPadding),
        contentPadding = PaddingValues(vertical = 4.dp),
        content = content
    )
}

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
    if (com.example.ui.theme.isWashUi()) com.example.ui.wash.GroupRowWash(title, modifier, subtitle, icon, tint, trailingText, showChevron, leading, onClick) else if (com.example.ui.theme.isMinimalUi()) GroupRowMinimal(title = title, modifier = modifier, subtitle = subtitle, icon = icon, tint = tint, trailingText = trailingText, showChevron = showChevron, leading = leading, onClick = onClick) else GroupRowClassic(title = title, modifier = modifier, subtitle = subtitle, icon = icon, tint = tint, trailingText = trailingText, showChevron = showChevron, leading = leading, onClick = onClick)
}

@Composable
private fun GroupRowClassic(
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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable { haptic(); onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when {
            leading != null -> { leading(); Spacer(Modifier.width(Gap.m)) }
            icon != null -> {
                GemTile(accent = tint, size = 38.dp, shape = RoundedCornerShape(12.dp)) {
                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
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

@Composable
private fun GroupRowMinimal(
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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable { haptic(); onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when {
            leading != null -> { leading(); Spacer(Modifier.width(Gap.m)) }
            icon != null -> {
                Box(
                    Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(warmTint(tint)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = warmAccent(tint), modifier = Modifier.size(20.dp))
                }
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

/** جداکنندهٔ داخل GroupCard که از زیر آیکون ردیف شروع می‌شود. */
@Composable
fun GroupDivider(inset: Dp = 62.dp) {
    if (com.example.ui.theme.isWashUi()) com.example.ui.wash.DividerWash() else if (com.example.ui.theme.isMinimalUi()) GroupDividerMinimal(inset = inset) else GroupDividerClassic(inset = inset)
}

@Composable
private fun GroupDividerClassic(inset: Dp = 62.dp) {
    androidx.compose.material3.HorizontalDivider(
        modifier = Modifier.padding(start = inset, end = 14.dp),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    )
}

@Composable
private fun GroupDividerMinimal(inset: Dp = 52.dp) {
    androidx.compose.material3.HorizontalDivider(
        modifier = Modifier.padding(start = inset, end = 14.dp),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant
    )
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
    if (com.example.ui.theme.isMinimalUi()) ShortcutTileMinimal(title = title, subtitle = subtitle, icon = icon, modifier = modifier, tint = tint, onClick = onClick) else ShortcutTileClassic(title = title, subtitle = subtitle, icon = icon, modifier = modifier, tint = tint, onClick = onClick)
}

@Composable
private fun ShortcutTileClassic(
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
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(tint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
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

@Composable
private fun ShortcutTileMinimal(
    title: String,
    subtitle: String?,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    CalmCard(modifier = modifier, onClick = onClick, contentPadding = PaddingValues(16.dp)) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(warmTint(tint)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = warmAccent(tint), modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(Gap.m))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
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

/** نشانک کپسولی کوچک با پس‌زمینهٔ رنگی ملایم. */
@Composable
fun StatusPill(
    text: String,
    color: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = color.copy(alpha = 0.12f),
    modifier: Modifier = Modifier
) {
    if (com.example.ui.theme.isWashUi()) com.example.ui.wash.StatusPillWash(text, color, modifier) else if (com.example.ui.theme.isMinimalUi()) StatusPillMinimal(text = text, color = color, containerColor = containerColor, modifier = modifier) else StatusPillClassic(text = text, color = color, containerColor = containerColor, modifier = modifier)
}

@Composable
private fun StatusPillClassic(
    text: String,
    color: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = color.copy(alpha = 0.12f),
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = containerColor,
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = color,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun StatusPillMinimal(
    text: String,
    color: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = color.copy(alpha = 0.12f),
    modifier: Modifier = Modifier
) {
    // مینیمال گرم: کپسول رنگی ملایم (زمینهٔ کم‌رنگ همان رنگ) بدون کادر.
    val solid = containerColor.alpha >= 0.3f
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (solid) containerColor else warmTint(color),
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (solid) MaterialTheme.colorScheme.onSurface else warmAccent(color),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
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
    if (com.example.ui.theme.isMinimalUi()) ModernSearchFieldMinimal(value = value, onValueChange = onValueChange, placeholder = placeholder, modifier = modifier) else ModernSearchFieldClassic(value = value, onValueChange = onValueChange, placeholder = placeholder, modifier = modifier)
}

@Composable
private fun ModernSearchFieldClassic(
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
        shape = RoundedCornerShape(999.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = colors.surfaceContainerHigh,
            unfocusedContainerColor = colors.surfaceContainerHigh,
            focusedBorderColor = colors.primary.copy(alpha = 0.6f),
            unfocusedBorderColor = Color.Transparent
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun ModernSearchFieldMinimal(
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
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = colors.surface,
            unfocusedContainerColor = colors.surface,
            focusedBorderColor = colors.primary,
            unfocusedBorderColor = colors.outlineVariant
        ),
        modifier = modifier.fillMaxWidth()
    )
}

/** خط جداکنندهٔ ظریف برای ردیف‌های درون کارت. */
@Composable
fun MinimalDivider(modifier: Modifier = Modifier) {
    if (com.example.ui.theme.isWashUi()) com.example.ui.wash.DividerWash(modifier) else if (com.example.ui.theme.isMinimalUi()) MinimalDividerMinimal(modifier = modifier) else MinimalDividerClassic(modifier = modifier)
}

@Composable
private fun MinimalDividerClassic(modifier: Modifier = Modifier) {
    androidx.compose.material3.HorizontalDivider(
        modifier = modifier.padding(horizontal = ScreenPadding),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    )
}

@Composable
private fun MinimalDividerMinimal(modifier: Modifier = Modifier) {
    androidx.compose.material3.HorizontalDivider(
        modifier = modifier.padding(horizontal = ScreenPadding),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant
    )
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
 * سربرگ صفحه با عنوان بزرگ (Large Title) و تصویر برداری اختیاری در کنار آن.
 * [art] اگر داده شود و نمایش تصاویر در تنظیمات روشن باشد، در یک قاب نرم نشان داده می‌شود.
 */
@Composable
fun ScreenTitle(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    art: (@Composable (Modifier) -> Unit)? = null
) {
    if (com.example.ui.theme.isWashUi()) com.example.ui.wash.ScreenTitleWash(title, subtitle, trailing) else if (com.example.ui.theme.isMinimalUi()) ScreenTitleMinimal(title = title, subtitle = subtitle, trailing = trailing, art = art) else ScreenTitleClassic(title = title, subtitle = subtitle, trailing = trailing, art = art)
}

@Composable
private fun ScreenTitleClassic(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    art: (@Composable (Modifier) -> Unit)? = null
) {
    val showArt = art != null && rememberUiPrefs().showIllustrations
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = ScreenPadding, top = 20.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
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
        if (showArt) {
            Spacer(Modifier.width(12.dp))
            art?.invoke(Modifier.size(56.dp))
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing.invoke()
        }
    }
}

@Composable
private fun ScreenTitleMinimal(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    art: (@Composable (Modifier) -> Unit)? = null
) {
    val showArt = art != null && warmArtOn()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = ScreenPadding, top = 28.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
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
        if (showArt) {
            Spacer(Modifier.width(12.dp))
            WarmArtTile(size = 56.dp, accent = MaterialTheme.colorScheme.primary) { m -> art?.invoke(m) }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing.invoke()
        }
    }
}

/** سربرگ صفحه‌های داخلی با دکمهٔ بازگشت تُنال (فلش در RTL خودکار برعکس می‌شود). */
@Composable
fun BackHeader(title: String, subtitle: String? = null, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    if (com.example.ui.theme.isWashUi()) com.example.ui.wash.BackHeaderWash(title, subtitle, onBack, trailing) else if (com.example.ui.theme.isMinimalUi()) BackHeaderMinimal(title = title, subtitle = subtitle, onBack = onBack, trailing = trailing) else BackHeaderClassic(title = title, subtitle = subtitle, onBack = onBack, trailing = trailing)
}

@Composable
private fun BackHeaderClassic(title: String, subtitle: String? = null, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    val colors = MaterialTheme.colorScheme
    val haptic = rememberHaptic()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 12.dp, top = 10.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { haptic(); onBack() }) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceContainerHigh)
                    .border(0.6.dp, colors.outlineVariant.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "بازگشت",
                    tint = colors.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f).padding(horizontal = 6.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
private fun BackHeaderMinimal(title: String, subtitle: String? = null, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    val colors = MaterialTheme.colorScheme
    val haptic = rememberHaptic()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 12.dp, top = 10.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { haptic(); onBack() }) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "بازگشت",
                tint = colors.onSurface,
                modifier = Modifier.size(22.dp)
            )
        }
        Column(modifier = Modifier.weight(1f).padding(horizontal = 6.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        trailing?.invoke()
    }
}

/** عنوان بخش: درشت‌تر و خواناتر، بدون رنگ رقیب. */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    if (com.example.ui.theme.isWashUi()) com.example.ui.wash.SectionHeaderWash(text, modifier, null, null) else if (com.example.ui.theme.isMinimalUi()) SectionLabelMinimal(text = text, modifier = modifier) else SectionLabelClassic(text = text, modifier = modifier)
}

@Composable
private fun SectionLabelClassic(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 26.dp, bottom = 10.dp),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
    )
}

@Composable
private fun SectionLabelMinimal(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 32.dp, bottom = 10.dp),
        style = minimalSectionTitleStyle(),
        color = minimalSectionTitleColor()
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

/** نوار پیشرفت گرد و نرم با گرادیان ملایم. */
@Composable
fun ThinProgress(
    fraction: Float,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp,
    barColor: Color = MaterialTheme.colorScheme.primary
) {
    if (com.example.ui.theme.isWashUi()) com.example.ui.wash.ThinProgressWash(fraction, modifier, height, barColor) else if (com.example.ui.theme.isMinimalUi()) ThinProgressMinimal(fraction = fraction, modifier = modifier, height = height, barColor = barColor) else ThinProgressClassic(fraction = fraction, modifier = modifier, height = height, barColor = barColor)
}

@Composable
private fun ThinProgressClassic(
    fraction: Float,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp,
    barColor: Color = MaterialTheme.colorScheme.primary
) {
    val reduceMotion = !transitionsEnabled()
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = if (reduceMotion) tween(0) else tween(800, easing = FastOutSlowInEasing),
        label = "thinProgress"
    )
    val track = MaterialTheme.colorScheme.surfaceVariant
    val gradient = true // ui-beauty: گرادیان بسیار ملایم (رنگ اصلی ← کمی به‌سوی رنگ سوم) برای عمق
    val end = MaterialTheme.colorScheme.tertiary
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val r = size.height / 2f
        val radius = androidx.compose.ui.geometry.CornerRadius(r, r)
        drawRoundRect(color = track, cornerRadius = radius)
        if (animated > 0f) {
            val w = (size.width * animated).coerceAtLeast(size.height).coerceAtMost(size.width)
            val fillSize = Size(width = w, height = size.height)
            // در RTL پیشرفت از راست شروع می‌شود.
            val left = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl) size.width - w else 0f
            if (gradient) {
                drawRoundRect(
                    // در RTL رنگ پررنگ‌تر در سرِ نوار (سمت چپ) می‌نشیند.
                    brush = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl)
                        Brush.horizontalGradient(listOf(barColor.softMix(end), barColor), left, left + w)
                    else Brush.horizontalGradient(listOf(barColor, barColor.softMix(end)), left, left + w),
                    topLeft = Offset(left, 0f), size = fillSize, cornerRadius = radius
                )
            } else {
                drawRoundRect(color = barColor, topLeft = Offset(left, 0f), size = fillSize, cornerRadius = radius)
            }
        }
    }
}

@Composable
private fun ThinProgressMinimal(
    fraction: Float,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp,
    barColor: Color = MaterialTheme.colorScheme.primary
) {
    val reduceMotion = !transitionsEnabled()
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = if (reduceMotion) tween(0) else tween(800, easing = FastOutSlowInEasing),
        label = "thinProgress"
    )
    val track = barColor.copy(alpha = if (MaterialTheme.colorScheme.background.red < 0.5f) 0.18f else 0.12f)
    val gradient = false // minimal-ui: نوار تک‌رنگ و تخت
    val end = MaterialTheme.colorScheme.tertiary
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val r = size.height / 2f
        val radius = androidx.compose.ui.geometry.CornerRadius(r, r)
        drawRoundRect(color = track, cornerRadius = radius)
        if (animated > 0f) {
            val w = (size.width * animated).coerceAtLeast(size.height).coerceAtMost(size.width)
            val fillSize = Size(width = w, height = size.height)
            // در RTL پیشرفت از راست شروع می‌شود.
            val left = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl) size.width - w else 0f
            if (gradient) {
                drawRoundRect(
                    // در RTL رنگ پررنگ‌تر در سرِ نوار (سمت چپ) می‌نشیند.
                    brush = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl)
                        Brush.horizontalGradient(listOf(barColor.softMix(end), barColor), left, left + w)
                    else Brush.horizontalGradient(listOf(barColor, barColor.softMix(end)), left, left + w),
                    topLeft = Offset(left, 0f), size = fillSize, cornerRadius = radius
                )
            } else {
                drawRoundRect(color = barColor, topLeft = Offset(left, 0f), size = fillSize, cornerRadius = radius)
            }
        }
    }
}

private fun Color.compositeMix(other: Color): Color = androidx.compose.ui.graphics.lerp(this, other, 0.35f)
private fun Color.softMix(other: Color): Color = androidx.compose.ui.graphics.lerp(this, other, 0.22f)

/** حلقهٔ پیشرفت مدرن با گرادیان دوار و نقطهٔ نورانی سر قوس. */
@Composable
fun ProgressRing(
    fraction: Float,
    size: Dp = 56.dp,
    stroke: Dp = 6.dp,
    label: String? = null,
    barColor: Color = MaterialTheme.colorScheme.primary
) {
    if (com.example.ui.theme.isMinimalUi()) ProgressRingMinimal(fraction = fraction, size = size, stroke = stroke, label = label, barColor = barColor) else ProgressRingClassic(fraction = fraction, size = size, stroke = stroke, label = label, barColor = barColor)
}

@Composable
private fun ProgressRingClassic(
    fraction: Float,
    size: Dp = 56.dp,
    stroke: Dp = 6.dp,
    label: String? = null,
    barColor: Color = MaterialTheme.colorScheme.primary
) {
    // v7 گرافیکی: حلقهٔ گرادیانی (رنگ اصلی ← سوم) که با فنر پر می‌شود و سر درخشان دارد
    val track = MaterialTheme.colorScheme.surfaceVariant
    val end = MaterialTheme.colorScheme.tertiary
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size)) {
        com.example.ui.calm.art.GradientProgressRing(
            fraction = fraction,
            colors = listOf(barColor, end),
            track = track,
            stroke = stroke,
            modifier = Modifier.size(size)
        )
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ProgressRingMinimal(
    fraction: Float,
    size: Dp = 56.dp,
    stroke: Dp = 6.dp,
    label: String? = null,
    barColor: Color = MaterialTheme.colorScheme.primary
) {
    // v7 گرافیکی: حلقهٔ گرادیانی (رنگ اصلی ← سوم) که با فنر پر می‌شود و سر درخشان دارد
    val track = barColor.copy(alpha = if (MaterialTheme.colorScheme.background.red < 0.5f) 0.18f else 0.12f)
    val end = MaterialTheme.colorScheme.tertiary
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size)) {
        com.example.ui.calm.art.GradientProgressRing(
            fraction = fraction,
            colors = listOf(barColor, barColor),
            track = track,
            stroke = stroke,
            modifier = Modifier.size(size)
        )
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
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
fun IconBubble(icon: ImageVector, size: Dp = 42.dp, tint: Color = MaterialTheme.colorScheme.primary) {
    if (com.example.ui.theme.isWashUi()) com.example.ui.wash.IconBubbleWash(icon, size, tint) else if (com.example.ui.theme.isMinimalUi()) IconBubbleMinimal(icon = icon, size = size, tint = tint) else IconBubbleClassic(icon = icon, size = size, tint = tint)
}

@Composable
private fun IconBubbleClassic(icon: ImageVector, size: Dp = 42.dp, tint: Color = MaterialTheme.colorScheme.primary) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.32f))
            .background(tint.copy(alpha = 0.11f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}

@Composable
private fun IconBubbleMinimal(icon: ImageVector, size: Dp = 42.dp, tint: Color = MaterialTheme.colorScheme.primary) {
    // مینیمال گرم: کاشی گرد نرم با زمینهٔ کم‌رنگ و آیکون رنگی.
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.32f))
            .background(warmTint(tint)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = warmAccent(tint), modifier = Modifier.size(size * 0.5f))
    }
}

/** پیام مرتب برای حالت خالی یا در حال آماده‌سازی. */
@Composable
fun QuietNote(text: String, modifier: Modifier = Modifier) {
    if (com.example.ui.theme.isMinimalUi()) QuietNoteMinimal(text = text, modifier = modifier) else QuietNoteClassic(text = text, modifier = modifier)
}

@Composable
private fun QuietNoteClassic(text: String, modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 10.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun QuietNoteMinimal(text: String, modifier: Modifier = Modifier) {
    // ui-clarity: یادداشت راهنما دیگر جعبهٔ پررنگ نیست؛ متن کوتاه کامل، متن بلند یک خط + «i» (متن کامل با یک لمس).
    MinimalHint(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 10.dp)
    )
}

/** حالت خالی با تصویر برداری متحرک و پیام. */
@Composable
fun EmptyStateView(
    message: String,
    modifier: Modifier = Modifier,
    art: @Composable (Modifier) -> Unit = { m -> com.example.ui.calm.art.EmptyBoxArt(m) }
) {
    if (com.example.ui.theme.isWashUi()) com.example.ui.wash.EmptyStateViewWash(message, modifier) else if (com.example.ui.theme.isMinimalUi()) EmptyStateViewMinimal(message = message, modifier = modifier, art = art) else EmptyStateViewClassic(message = message, modifier = modifier, art = art)
}

@Composable
private fun EmptyStateViewMinimal(
    message: String,
    modifier: Modifier = Modifier,
    art: @Composable (Modifier) -> Unit = { m -> com.example.ui.calm.art.EmptyBoxArt(m) }
) {
    // مینیمال گرم: همان تصویر حالت خالی، کوچک و ایستا داخل یک کاشی گرد نرم.
    val showArt = warmArtOn()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (showArt) WarmArtTile(size = 112.dp, accent = MaterialTheme.colorScheme.primary, corner = 32.dp, artScale = 0.72f) { m -> art(m) }
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
private fun EmptyStateViewClassic(
    message: String,
    modifier: Modifier = Modifier,
    art: @Composable (Modifier) -> Unit = { m -> com.example.ui.calm.art.EmptyBoxArt(m) }
) {
    val showArt = rememberUiPrefs().showIllustrations
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // v7 فوق‌گرافیکی ۲: صحنهٔ متحرک (هاله، مدار نقطه‌ای، شناوری) دور تصویر خالی
        if (showArt) com.example.ui.calm.art.ArtStage(Modifier.size(168.dp)) { m -> art(m) }
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

/** کارت قهرمانی با گرادیان ملایم و تصویر برداری. */
@Composable
fun HeroBanner(
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    art: (@Composable (Modifier) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null
) {
    if (com.example.ui.theme.isWashUi()) com.example.ui.wash.HeroBannerWash(title, subtitle, modifier, onClick, footer) else if (com.example.ui.theme.isMinimalUi()) HeroBannerMinimal(title = title, subtitle = subtitle, modifier = modifier, art = art, onClick = onClick, footer = footer) else HeroBannerClassic(title = title, subtitle = subtitle, modifier = modifier, art = art, onClick = onClick, footer = footer)
}

@Composable
private fun HeroBannerClassic(
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    art: (@Composable (Modifier) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null
) {
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val showArt = art != null && rememberUiPrefs().showIllustrations
    val brush = remember(c.primaryContainer, dark) {
        androidx.compose.ui.graphics.SolidColor(c.primaryContainer.copy(alpha = if (dark) 0.45f else 0.6f))
    }
    CalmCard(modifier = modifier, onClick = onClick, contentPadding = PaddingValues(0.dp)) {
        Box(Modifier.fillMaxWidth().background(brush)) {
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = c.onSurface)
                        if (!subtitle.isNullOrBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                        }
                    }
                    if (showArt) {
                        Spacer(Modifier.width(12.dp))
                        art?.invoke(Modifier.size(88.dp))
                    }
                }
                if (footer != null) {
                    Spacer(Modifier.height(14.dp))
                    footer()
                }
            }
        }
    }
}

@Composable
private fun HeroBannerMinimal(
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    art: (@Composable (Modifier) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null
) {
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val showArt = art != null && warmArtOn()
    val brush = androidx.compose.ui.graphics.SolidColor(Color.Transparent) // minimal-ui: بدون رنگ زمینه
    CalmCard(modifier = modifier, onClick = onClick, contentPadding = PaddingValues(0.dp)) {
        Box(Modifier.fillMaxWidth().background(brush)) {
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = c.onSurface)
                        if (!subtitle.isNullOrBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                        }
                    }
                    if (showArt) {
                        Spacer(Modifier.width(12.dp))
                        WarmArtTile(size = 72.dp, accent = c.primary, corner = 18.dp) { m -> art?.invoke(m) }
                    }
                }
                if (footer != null) {
                    Spacer(Modifier.height(14.dp))
                    footer()
                }
            }
        }
    }
}

/** دکمهٔ اصلی بزرگ با گرادیان ملایم. */
@Composable
fun PrimaryAction(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    if (com.example.ui.theme.isWashUi()) com.example.ui.wash.WashButton(text = text, onClick = onClick, modifier = modifier, icon = icon, enabled = enabled) else if (com.example.ui.theme.isMinimalUi()) PrimaryActionMinimal(text = text, modifier = modifier, enabled = enabled, icon = icon, onClick = onClick) else PrimaryActionClassic(text = text, modifier = modifier, enabled = enabled, icon = icon, onClick = onClick)
}

@Composable
private fun PrimaryActionClassic(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    // ui-beauty: دکمهٔ اصلی تک‌رنگ می‌ماند اما با «نور بالایی» ملایم (گرادیان عمودی از رنگ کمی روشن‌تر)
    // و در روز یک هالهٔ رنگی نرم زیرش؛ حالت غیرفعال همان ظاهر استاندارد Material است.
    val gradient = enabled
    val dark = c.background.red < 0.5f
    val haptic = rememberHaptic()
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(18.dp)
    val sheen = remember(c.primary) {
        Brush.verticalGradient(
            listOf(androidx.compose.ui.graphics.lerp(c.primary, Color.White, 0.14f), c.primary)
        )
    }
    androidx.compose.material3.Button(
        onClick = { haptic(); onClick() },
        enabled = enabled,
        interactionSource = interaction,
        modifier = modifier
            .height(52.dp)
            .pressScale(interaction)
            .then(
                if (gradient) Modifier
                    .then(
                        if (!dark) Modifier.shadow(
                            com.example.ui.calm.ds.Elevation.button, shape, clip = false,
                            ambientColor = c.primary.copy(alpha = 0.35f), spotColor = c.primary.copy(alpha = 0.45f)
                        ) else Modifier
                    )
                    .background(sheen, shape)
                else Modifier
            ),
        shape = shape,
        colors = if (gradient) ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = c.onPrimary) else ButtonDefaults.buttonColors(),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
        contentPadding = PaddingValues(horizontal = 22.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PrimaryActionMinimal(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    val haptic = rememberHaptic()
    androidx.compose.material3.Button(
        onClick = { haptic(); onClick() },
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp, focusedElevation = 0.dp, hoveredElevation = 0.dp, disabledElevation = 0.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** دکمهٔ ثانویه: تُنال و بدون کادر، برای کاهش شلوغی. */
@Composable
fun SecondaryAction(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    if (com.example.ui.theme.isWashUi()) com.example.ui.wash.WashGhostButton(text = text, onClick = onClick, modifier = modifier, icon = icon, enabled = enabled) else if (com.example.ui.theme.isMinimalUi()) SecondaryActionMinimal(text = text, modifier = modifier, enabled = enabled, icon = icon, onClick = onClick) else SecondaryActionClassic(text = text, modifier = modifier, enabled = enabled, icon = icon, onClick = onClick)
}

@Composable
private fun SecondaryActionClassic(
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
        modifier = modifier.height(52.dp).pressScale(interaction),
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(horizontal = 18.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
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

@Composable
private fun SecondaryActionMinimal(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    val haptic = rememberHaptic()
    androidx.compose.material3.OutlinedButton(
        onClick = { haptic(); onClick() },
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** رنگ درس در حالت تیره کمی روشن می‌شود تا روی سطح تیره خوانا بماند (یکدستی روشن/تیره/AMOLED). */
@Composable
fun readableAccent(color: Color): Color = if (com.example.ui.theme.isMinimalUi()) readableAccentMinimal(color = color) else readableAccentClassic(color = color)

@Composable
private fun readableAccentClassic(color: Color): Color {
    val dark = MaterialTheme.colorScheme.background.red < 0.5f
    // v7-ui: رنگ‌های درس کمی کم‌اشباع می‌شوند تا کنار پالت آرام فریاد نزنند.
    return if (dark) androidx.compose.ui.graphics.lerp(color, Color.White, 0.42f)
    else androidx.compose.ui.graphics.lerp(color, Color(0xFF4F5853), 0.22f)
}

@Composable
private fun readableAccentMinimal(color: Color): Color {
    // مینیمال گرم: رنگ اختصاصی هر درس برمی‌گردد، کمی نرم‌تر تا کنار زمینهٔ کاغذی آرام بماند.
    return warmAccent(color)
}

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
