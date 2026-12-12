package com.example.ui.wash

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.svgtext.Text
import kotlinx.coroutines.launch

/* ───────────── حلقهٔ فوکوس و بازخورد لمس (برای همهٔ clickableها) ───────────── */

/**
 * نشانگر «موج رنگ»: به‌جای موج لمسی Material، یک لایهٔ تیرهٔ کوتاه هنگام فشار و یک حلقهٔ فوکوس دورنگِ ضخیم
 * (۳dp جوهر + ۲dp روشن داخلی) هنگام انتخاب با D-pad/صفحه‌کلید. چون از LocalIndication خوانده می‌شود،
 * هر clickable/selectable/toggleable بدون نشانگر صریح (کارت‌ها، ردیف‌ها، کاشی‌ها، انتخابگرها…) آن را می‌گیرد.
 * ارزان: بدون انیمیشن و بدون سایه (مناسب Mali-T720).
 */
class WashIndication(private val ring: Color, private val ringInner: Color, private val press: Color) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        WashIndicationNode(interactionSource, ring, ringInner, press)

    override fun equals(other: Any?): Boolean =
        other is WashIndication && other.ring == ring && other.ringInner == ringInner && other.press == press

    override fun hashCode(): Int = (ring.hashCode() * 31 + ringInner.hashCode()) * 31 + press.hashCode()
}

private class WashIndicationNode(
    private val source: InteractionSource,
    private val ring: Color,
    private val ringInner: Color,
    private val press: Color
) : Modifier.Node(), DrawModifierNode, CompositionLocalConsumerModifierNode {
    private var pressed = false
    private var focused = false

    override fun onAttach() {
        coroutineScope.launch {
            var p = 0
            var f = 0
            source.interactions.collect { i ->
                when (i) {
                    is PressInteraction.Press -> p++
                    is PressInteraction.Release -> p = (p - 1).coerceAtLeast(0)
                    is PressInteraction.Cancel -> p = (p - 1).coerceAtLeast(0)
                    is FocusInteraction.Focus -> f++
                    is FocusInteraction.Unfocus -> f = (f - 1).coerceAtLeast(0)
                }
                val np = p > 0
                val nf = f > 0
                if (np != pressed || nf != focused) {
                    pressed = np; focused = nf
                    invalidateDraw()
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        val r = (size.minDimension / 2f).coerceAtMost(16.dp.toPx())
        if (pressed) drawRoundRect(press, cornerRadius = CornerRadius(r, r))
        // حلقه فقط وقتی کاربر با کلیدها/D-pad کار می‌کند؛ با لمس صفحه (حالت لمسی) پنهان است.
        val keyMode = currentValueOf(LocalInputModeManager).inputMode == InputMode.Keyboard
        if (focused && keyMode) {
            val outer = WashFocus.ringWidth.toPx()
            val inner = WashFocus.ringGap.toPx()
            drawRoundRect(
                color = ring,
                topLeft = Offset(outer / 2f, outer / 2f),
                size = Size(size.width - outer, size.height - outer),
                cornerRadius = CornerRadius(r, r),
                style = Stroke(outer)
            )
            drawRoundRect(
                color = ringInner,
                topLeft = Offset(outer + inner / 2f, outer + inner / 2f),
                size = Size(size.width - 2 * outer - inner, size.height - 2 * outer - inner),
                cornerRadius = CornerRadius((r - outer).coerceAtLeast(0f), (r - outer).coerceAtLeast(0f)),
                style = Stroke(inner)
            )
        }
    }
}

/**
 * حلقهٔ فوکوس برای اجزایی که نشانگر خودشان را دارند (دکمه‌های Material، فیلدها، صفحه‌گردان‌ها).
 * فقط رسم است؛ اندازه و چیدمان را عوض نمی‌کند.
 */
fun Modifier.washFocusRing(shape: Shape = WashShapes.m, ring: Color = Color(0xFF14161A), inner: Color = Color.White): Modifier =
    this.composed {
        var focused by remember { mutableStateOf(false) }
        val inputMode = LocalInputModeManager.current
        Modifier
            .onFocusChanged { focused = it.isFocused || it.hasFocus }
            .drawWithContent {
                drawContent()
                if (focused && inputMode.inputMode == InputMode.Keyboard) {
                    val outer = WashFocus.ringWidth.toPx()
                    val gap = WashFocus.ringGap.toPx()
                    val outline = shape.createOutline(size, layoutDirection, this)
                    drawOutline(outline, ring, style = Stroke(outer * 2f))
                    val r = 14.dp.toPx()
                    drawRoundRect(
                        color = inner,
                        topLeft = Offset(outer + gap / 2f, outer + gap / 2f),
                        size = Size(size.width - 2 * outer - gap, size.height - 2 * outer - gap),
                        cornerRadius = CornerRadius(r, r),
                        style = Stroke(gap)
                    )
                }
            }
    }

/* ───────────── اجزای پایهٔ «موج رنگ» ───────────── */

private val Ink: Color @Composable get() = MaterialTheme.colorScheme.onBackground

/** دکمهٔ اصلی کپسولی پررنگ (رنگ درس). حداقل ۵۲dp ارتفاع برای لمس و صفحه‌کلید. */
@Composable
fun WashButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    container: Color = MaterialTheme.colorScheme.primary,
    content: Color = MaterialTheme.colorScheme.onPrimary,
    compact: Boolean = false
) {
    val haptic = com.example.ui.calm.rememberHaptic()
    val alpha = if (enabled) 1f else 0.45f
    Row(
        modifier = modifier
            .heightIn(min = if (compact) 48.dp else 52.dp)
            .clip(WashShapes.pill)
            .background(container.copy(alpha = container.alpha * alpha))
            .clickable(enabled = enabled, role = Role.Button) { haptic(); onClick() }
            .padding(horizontal = if (compact) 16.dp else 24.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = content.copy(alpha = alpha), modifier = Modifier.size(if (compact) 18.dp else 22.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text,
            style = if (compact) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = content.copy(alpha = alpha),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/** دکمهٔ ثانوی: کپسول کاغذی با لبهٔ ۲dp رنگ درس (بدون خط مویی). */
@Composable
fun WashGhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    compact: Boolean = false
) {
    val c = MaterialTheme.colorScheme
    val haptic = com.example.ui.calm.rememberHaptic()
    val alpha = if (enabled) 1f else 0.45f
    Row(
        modifier = modifier
            .heightIn(min = if (compact) 48.dp else 52.dp)
            .clip(WashShapes.pill)
            .background(c.surface.copy(alpha = alpha))
            .border(2.dp, c.outline.copy(alpha = alpha), WashShapes.pill)
            .clickable(enabled = enabled, role = Role.Button) { haptic(); onClick() }
            .padding(horizontal = if (compact) 14.dp else 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = c.onSurface.copy(alpha = alpha), modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = c.onSurface.copy(alpha = alpha),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/** دکمهٔ آیکونی گرد ۴۸dp (هدف لمس کامل) با پس‌زمینهٔ کاغذی و حلقهٔ فوکوس. */
@Composable
fun WashIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    filled: Boolean = true
) {
    val c = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .then(if (filled) Modifier.background(c.surface.copy(alpha = 0.92f)) else Modifier)
            .clickable(role = Role.Button, onClickLabel = contentDescription) { onClick() }
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
    }
}

/** کارت «موج رنگ»: کاغذ روشن، گوشهٔ ۲۴dp، لبهٔ ۲dp به رنگ درس (نه خط مویی)، بدون سایهٔ سنگین. */
@Composable
fun WashCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    container: Color = MaterialTheme.colorScheme.surface,
    border: Color? = MaterialTheme.colorScheme.outlineVariant,
    shape: Shape = WashShapes.l,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val haptic = com.example.ui.calm.rememberHaptic()
    val base = modifier
        .fillMaxWidth()
        .clip(shape)
        .background(container)
        .then(if (border != null) Modifier.border(2.dp, border, shape) else Modifier)
        .then(if (onClick != null) Modifier.clickable { haptic(); onClick() } else Modifier)
    Column(base.padding(contentPadding), content = content)
}

/** سرتیتر بخش «موج رنگ»: درشت، سیاه‌وزن، با نقطهٔ رنگی کوچک. */
@Composable
fun WashSectionTitle(title: String, modifier: Modifier = Modifier, action: String? = null, onAction: (() -> Unit)? = null) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().padding(start = 20.dp, end = if (action != null) 8.dp else 20.dp, top = 26.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(c.primary))
        Spacer(Modifier.width(10.dp))
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            color = c.onBackground,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (action != null && onAction != null) {
            Row(
                Modifier
                    .clip(WashShapes.pill)
                    .clickable(role = Role.Button) { onAction() }
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(action, style = MaterialTheme.typography.labelLarge, color = c.primary, fontWeight = FontWeight.Bold)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = c.primary, modifier = Modifier.size(18.dp))
            }
        }
    }
}

/** نوار پیشرفت ضخیم (۸dp) با شیار پررنگ (نه خاکستری کم‌رنگ)؛ در RTL از راست پر می‌شود. */
@Composable
fun WashProgressBar(fraction: Float, modifier: Modifier = Modifier, height: Dp = 8.dp, color: Color = MaterialTheme.colorScheme.primary) {
    val track = color.copy(alpha = 0.22f)
    val f = fraction.coerceIn(0f, 1f)
    Canvas(modifier.fillMaxWidth().height(height)) {
        val r = size.height / 2f
        drawRoundRect(track, cornerRadius = CornerRadius(r, r))
        if (f > 0f) {
            val w = (size.width * f).coerceAtLeast(size.height)
            val left = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl) size.width - w else 0f
            drawRoundRect(color, topLeft = Offset(left, 0f), size = Size(w, size.height), cornerRadius = CornerRadius(r, r))
        }
    }
}

/** تراشهٔ انتخاب کپسولی ۴۰dp. */
@Composable
fun WashChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier
            .heightIn(min = 48.dp)
            .clip(WashShapes.pill)
            .background(if (selected) c.primary else c.surface)
            .border(2.dp, if (selected) c.primary else c.outline, WashShapes.pill)
            .clickable(role = Role.RadioButton) { onClick() }
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = if (selected) c.onPrimary else c.onSurface, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) c.onPrimary else c.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** سربرگ صفحه‌های داخلی «موج رنگ»: دکمهٔ بازگشت گرد، عنوان سیاه‌وزن و تصویر برداری همان بخش در انتها. */
@Composable
fun WashHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)?,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    artKey: String? = null
) {
    val c = MaterialTheme.colorScheme
    val wc = LocalWashColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 12.dp, top = 8.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            WashIconButton(Icons.AutoMirrored.Filled.ArrowBack, "بازگشت", onClick = onBack)
            Spacer(Modifier.width(6.dp))
        } else Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                color = c.onBackground,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) trailing()
        val key = artKey ?: wc?.key
        if (key != null && wc != null && com.example.ui.calm.warmArtOn()) {
            Spacer(Modifier.width(6.dp))
            WashIllustration(key, wc, Modifier.size(64.dp), idle = false)
        }
    }
}

/** کاشی کوچک تصویردار (منو، میان‌برها). */
@Composable
fun WashArtTile(
    title: String,
    artKey: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    badge: String? = null
) {
    val dark = MaterialTheme.colorScheme.background.luminanceIsDark()
    val tc = remember(artKey, dark) { WashPalette.colors(artKey, dark) }
    Column(
        modifier
            .clip(WashShapes.l)
            .background(tc.bgDeep)
            .clickable(role = Role.Button) { onClick() }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            WashIllustration(artKey, tc, Modifier.size(58.dp), idle = false)
            if (badge != null) {
                Text(
                    badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = tc.onPrimary,
                    maxLines = 1,
                    modifier = Modifier
                        .clip(WashShapes.pill)
                        .background(tc.primary)
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = tc.ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = tc.inkSoft,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

internal fun Color.luminanceIsDark(): Boolean = (0.2126f * red + 0.7152f * green + 0.0722f * blue) < 0.5f

/** کادر نکته/واژه‌نامه در «موج رنگ»: زمینهٔ کم‌رنگ با لبهٔ ۲dp. */
@Composable
fun WashBox(title: String?, modifier: Modifier = Modifier, tone: Color = MaterialTheme.colorScheme.primary, content: @Composable ColumnScope.() -> Unit) {
    val c = MaterialTheme.colorScheme
    Surface(
        shape = WashShapes.m,
        color = androidx.compose.ui.graphics.lerp(c.surface, tone, 0.10f),
        border = BorderStroke(2.dp, tone.copy(alpha = 0.55f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            if (title != null) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = c.onSurface)
                Spacer(Modifier.height(6.dp))
            }
            content()
        }
    }
}

