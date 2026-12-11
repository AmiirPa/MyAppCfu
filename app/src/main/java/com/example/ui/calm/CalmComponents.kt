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
    if (com.example.ui.calm.ds.minimalModern()) {
        MinimalCard(modifier, onClick, tonal, accentBorder, contentPadding, content)
        return
    }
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

/**
 * کارت «مینیمال مدرن» (سبک پیکسل): سطح تُنال (surfaceContainer)، گوشهٔ ۲۴، بدون کادر و سایه.
 * لمس: کوچک‌شدن فنری کشسان (۰٫۹۸) فقط در مرحلهٔ رسم.
 */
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
    val shape = RoundedCornerShape(com.example.ui.calm.ds.Minimal.card)
    val dark = colors.background.red < 0.5f
    // فقط کارت‌های «تأکیدی» یک خط رنگی نرم می‌گیرند؛ بقیه فقط با پلهٔ تُنال جدا می‌شوند.
    val border = remember(accentBorder) { accentBorder?.let { BorderStroke(1.dp, it.copy(alpha = 0.40f)) } }
    val base = modifier.fillMaxWidth()
    val m = if (onClick != null) {
        val haptic = rememberHaptic()
        val interaction = remember { MutableInteractionSource() }
        base
            .minimalPress(interaction)
            .clip(shape)
            .clickable(interactionSource = interaction, indication = androidx.compose.foundation.LocalIndication.current) {
                haptic()
                onClick()
            }
    } else base.clip(shape)
    Surface(
        modifier = m,
        shape = shape,
        color = when {
            tonal -> colors.primaryContainer
            dark -> colors.surfaceContainerHigh
            else -> colors.surfaceContainer
        },
        shadowElevation = 0.dp,
        border = border
    ) {
        Column(modifier = Modifier.padding(contentPadding.scaled(densityFactor())), content = content)
    }
}

/**
 * سایهٔ بسیار نرم و پخش (فقط حالت روز): کارت‌ها به‌جای کادر تیره با یک هالهٔ ملایم از زمینه جدا می‌شوند.
 * در حالت شب/مشکی سایه دیده نمی‌شود و جدایی با رنگ سطح انجام می‌شود.
 */
@Composable
fun Modifier.softShadow(isDark: Boolean, tonal: Boolean = false): Modifier {
    // v7 واقع‌گرا (کاربر ۱۴۰۵/۰۹/۱۳): سایهٔ دولایهٔ نرم (محیطی + تماسی) فقط در حالت روز.
    if (isDark || tonal || com.example.ui.calm.ds.minimalModern()) return this
    val shape = MaterialTheme.shapes.large
    return this.layeredShadow(shape, Color(0xFF1E293B).copy(alpha = 0.45f), elevation = 6.dp)
}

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
    val c = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = if (action != null) 8.dp else ScreenPadding, top = 26.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Graphics Pro: نشانهٔ کوچک عمودی گرادیانی کنار هر سرتیتر بخش (ریتم بصری یکدست؛ زیرخط نیست)
        val minimal = com.example.ui.calm.ds.minimalModern()
        if (!minimal) {
            SectionAccentTick()
            Spacer(Modifier.width(10.dp))
        }
        Text(
            text = title,
            style = if (minimal) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
            fontWeight = if (minimal) FontWeight.SemiBold else FontWeight.Bold,
            color = if (minimal) c.primary else c.onBackground,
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
    val c = MaterialTheme.colorScheme
    Box(
        modifier
            .width(4.dp)
            .height(18.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Brush.verticalGradient(listOf(c.primary, androidx.compose.ui.graphics.lerp(c.primary, c.tertiary, 0.7f))))
    )
}

/** کارت گروهی: چند ردیف هم‌خانواده زیر هم با جداکنندهٔ ظریف (الگوی تنظیمات iOS/Material). */
@Composable
fun GroupCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    if (com.example.ui.calm.ds.minimalModern()) {
        // سبک پیکسل: ردیف‌ها سطح‌های جدا با گوشهٔ داخلی ۴ و فاصلهٔ ۲؛ گوشه‌های بیرونی ۲۴ از همین برش.
        Column(
            modifier
                .padding(horizontal = ScreenPadding)
                .fillMaxWidth()
                .clip(RoundedCornerShape(com.example.ui.calm.ds.Minimal.card)),
            verticalArrangement = Arrangement.spacedBy(com.example.ui.calm.ds.Minimal.groupGap)
        ) {
            androidx.compose.runtime.CompositionLocalProvider(LocalInGroupCard provides true) { content() }
        }
        return
    }
    CalmCard(
        modifier = modifier.padding(horizontal = ScreenPadding),
        contentPadding = PaddingValues(vertical = 4.dp),
        content = content
    )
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
    val segColor = if (c.background.red < 0.5f) c.surfaceContainerHigh else c.surfaceContainer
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

/** جداکنندهٔ داخل GroupCard که از زیر آیکون ردیف شروع می‌شود. */
@Composable
fun GroupDivider(inset: Dp = 62.dp) {
    // سبک پیکسل: فاصلهٔ ۲dp بین ردیف‌ها خودش جداکننده است.
    if (LocalInGroupCard.current) return
    val minimal = com.example.ui.calm.ds.minimalModern()
    androidx.compose.material3.HorizontalDivider(
        modifier = Modifier.padding(start = inset, end = 14.dp),
        thickness = if (minimal) com.example.ui.calm.ds.hairline() else 0.5.dp,
        color = if (minimal) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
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

/** نشانک کپسولی کوچک با پس‌زمینهٔ رنگی ملایم. */
@Composable
fun StatusPill(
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

/** خط جداکنندهٔ ظریف برای ردیف‌های درون کارت. */
@Composable
fun MinimalDivider(modifier: Modifier = Modifier) {
    androidx.compose.material3.HorizontalDivider(
        modifier = modifier.padding(horizontal = ScreenPadding),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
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
    val showArt = art != null && com.example.ui.calm.art.illustrationsOn()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = ScreenPadding, top = 20.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            val minimalTitle = com.example.ui.calm.ds.minimalModern()
            Text(
                text = title,
                style = if (minimalTitle) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineLarge,
                fontWeight = if (minimalTitle) FontWeight.Medium else FontWeight.ExtraBold,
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

/** سربرگ صفحه‌های داخلی با دکمهٔ بازگشت تُنال (فلش در RTL خودکار برعکس می‌شود). */
@Composable
fun BackHeader(title: String, subtitle: String? = null, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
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

/** عنوان بخش: درشت‌تر و خواناتر، بدون رنگ رقیب. */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 26.dp, bottom = 10.dp),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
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
    val reduceMotion = !transitionsEnabled()
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = if (reduceMotion) tween(0) else tween(800, easing = FastOutSlowInEasing),
        label = "thinProgress"
    )
    val track = MaterialTheme.colorScheme.surfaceVariant
    val gradient = !com.example.ui.calm.ds.minimalModern() // ui-beauty: گرادیان بسیار ملایم (رنگ اصلی ← کمی به‌سوی رنگ سوم) برای عمق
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
    // v7 گرافیکی: حلقهٔ گرادیانی (رنگ اصلی ← سوم) که با فنر پر می‌شود و سر درخشان دارد
    val track = MaterialTheme.colorScheme.surfaceVariant
    // مینیمال مدرن: قوس تک‌رنگ (بدون گرادیان)
    val end = if (com.example.ui.calm.ds.minimalModern()) barColor else MaterialTheme.colorScheme.tertiary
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
    val minimal = com.example.ui.calm.ds.minimalModern()
    Box(
        modifier = Modifier
            .size(size)
            .clip(if (minimal) CircleShape else RoundedCornerShape(size * 0.32f))
            .background(if (minimal) MaterialTheme.colorScheme.primaryContainer else tint.copy(alpha = 0.11f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = if (minimal) MaterialTheme.colorScheme.onPrimaryContainer else tint, modifier = Modifier.size(size * 0.5f))
    }
}

/** پیام مرتب برای حالت خالی یا در حال آماده‌سازی. */
@Composable
fun QuietNote(text: String, modifier: Modifier = Modifier) {
    val minimal = com.example.ui.calm.ds.minimalModern()
    Surface(
        shape = MaterialTheme.shapes.large,
        color = if (minimal) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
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

/** حالت خالی با تصویر برداری متحرک و پیام. */
@Composable
fun EmptyStateView(
    message: String,
    modifier: Modifier = Modifier,
    art: @Composable (Modifier) -> Unit = { m -> com.example.ui.calm.art.EmptyBoxArt(m) }
) {
    val showArt = rememberUiPrefs().showIllustrations && !com.example.ui.calm.ds.minimalModern()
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
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val minimal = com.example.ui.calm.ds.minimalModern()
    val showArt = art != null && rememberUiPrefs().showIllustrations && !minimal
    val brush = remember(c.primaryContainer, c.surface, dark, minimal) {
        androidx.compose.ui.graphics.SolidColor(
            if (minimal) Color.Transparent else c.primaryContainer.copy(alpha = if (dark) 0.45f else 0.6f)
        )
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

/** دکمهٔ اصلی بزرگ با گرادیان ملایم. */
@Composable
fun PrimaryAction(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    if (com.example.ui.calm.ds.minimalModern()) {
        MinimalPrimaryAction(text, modifier, enabled, icon, onClick)
        return
    }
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
        ButtonLabel(text, MaterialTheme.typography.titleMedium, FontWeight.Bold)
    }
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
        shape = com.example.ui.calm.ds.Minimal.pill,
        colors = ButtonDefaults.buttonColors(
            containerColor = c.primary,
            contentColor = c.onPrimary,
            disabledContainerColor = c.primary.copy(alpha = 0.40f),
            disabledContentColor = c.onPrimary.copy(alpha = 0.85f)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
        contentPadding = PaddingValues(horizontal = 24.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        ButtonLabel(text, MaterialTheme.typography.titleMedium, FontWeight.SemiBold)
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

/** دکمهٔ ثانویه: تُنال و بدون کادر، برای کاهش شلوغی. */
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
    if (com.example.ui.calm.ds.minimalModern()) {
        // مینیمال مدرن (سبک پیکسل): کپسول تُنال (ظرف رنگ دوم)، بدون کادر.
        androidx.compose.material3.FilledTonalButton(
            onClick = { haptic(); onClick() },
            enabled = enabled,
            interactionSource = interaction,
            modifier = modifier.heightIn(min = com.example.ui.calm.ds.Minimal.buttonHeight).minimalPress(interaction),
            shape = com.example.ui.calm.ds.Minimal.pill,
            contentPadding = PaddingValues(horizontal = 12.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
            }
            ButtonLabel(text, MaterialTheme.typography.titleMedium, FontWeight.SemiBold)
        }
        return
    }
    androidx.compose.material3.FilledTonalButton(
        onClick = { haptic(); onClick() },
        enabled = enabled,
        interactionSource = interaction,
        modifier = modifier.height(52.dp).pressScale(interaction),
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(horizontal = 12.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        ButtonLabel(text, MaterialTheme.typography.titleMedium, FontWeight.SemiBold)
    }
}

/** رنگ درس در حالت تیره کمی روشن می‌شود تا روی سطح تیره خوانا بماند (یکدستی روشن/تیره/AMOLED). */
@Composable
fun readableAccent(color: Color): Color {
    val dark = MaterialTheme.colorScheme.background.red < 0.5f
    // v7-ui: رنگ‌های درس کمی کم‌اشباع می‌شوند تا کنار پالت آرام فریاد نزنند.
    return if (dark) androidx.compose.ui.graphics.lerp(color, Color.White, 0.42f)
    else androidx.compose.ui.graphics.lerp(color, Color(0xFF4F5853), 0.22f)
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


/**
 * برچسب دکمه که هیچ‌وقت وسط کلمه نمی‌شکند («۳ ساع ت» در دکمه‌های باریکِ کنار هم، مثل «امروز چند ساعت وقت داری؟» و «توقف برنامه»
 * در برنامه‌ریز): اول در یک خط و تا ۷۵٪ کوچک می‌شود؛ اگر باز جا نشد، دو خط فقط سر فاصله‌ها، آن‌قدر کوچک که بلندترین کلمه کامل جا شود.
 */
@Composable
fun ButtonLabel(text: String, style: androidx.compose.ui.text.TextStyle, fontWeight: FontWeight? = null) {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 8)
    val base = if (fontWeight != null) style.copy(fontWeight = fontWeight) else style
    androidx.compose.foundation.layout.BoxWithConstraints(contentAlignment = Alignment.Center) {
        val maxW = constraints.maxWidth
        val bounded = constraints.hasBoundedWidth && maxW > 0
        val fit = remember(text, maxW, base) {
            if (!bounded || !base.fontSize.isSp) ButtonLabelFit(1f, 3)
            else {
                fun w(t: String, k: Float) = measurer.measure(t, base.copy(fontSize = base.fontSize * k), softWrap = false, maxLines = 1).size.width
                ButtonLabelFit.choose(text, maxW, ::w)
            }
        }
        Text(
            text = text,
            style = base.copy(fontSize = if (base.fontSize.isSp) base.fontSize * fit.scale else base.fontSize,
                lineHeight = if (base.lineHeight.isSp && base.fontSize.isSp) base.lineHeight * fit.scale else base.lineHeight),
            maxLines = fit.lines,
            softWrap = fit.lines > 1,
            overflow = TextOverflow.Clip,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

/** انتخاب اندازه و تعداد خط برچسب دکمه (منطق خالص، آزمون روی JVM). */
data class ButtonLabelFit(val scale: Float, val lines: Int) {
    companion object {
        fun choose(text: String, maxW: Int, width: (String, Float) -> Int): ButtonLabelFit {
            var k = 1f
            while (k > 0.75f && width(text, k) > maxW) k *= 0.93f
            if (width(text, k) <= maxW) return ButtonLabelFit(k, 1)
            val longest = text.split(' ', '\u00A0').filter { it.isNotEmpty() }.maxByOrNull { width(it, 1f) } ?: text
            k = 1f
            while (k > 0.5f && width(longest, k) > maxW) k *= 0.93f
            return ButtonLabelFit(k, 2)
        }
    }
}
