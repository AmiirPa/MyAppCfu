package com.example.ui.m28look

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardElevation
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.m28.isDark
import com.example.ui.m28.pressable

/*
 * Batch-3 helpers for the «معلم ۲۸» look (feature screens, exam, labs, widgets' in-app parts).
 * They only USE the shared design layer in ui/m28 and add the pieces those screens need that ui/m28 does not
 * offer in an "inside an already padded column" form:
 *  - [M28Panel]: the FancyCard look (18dp, surfaceContainerLow, accent wash + side bar, soft accent shadow) without
 *    FancyCard's own outer 16dp padding, for screens that already pad their content.
 *  - [M28Card]: a drop-in for material3 Card (same parameter names), imported as `Card` by the batch-3 screens so
 *    every plain card becomes an m28 card; a card with its own container colour keeps that colour as its accent.
 *  - [M28Tag], [M28SectionLabel], [M28Button]: pill, section label (dash + bold label), pill buttons.
 *  - [M28Hue]: the Moalem28 identity hues as plain constants (usable outside composition, e.g. in data lists).
 */

/** Moalem28 identity hues (deep bands; white text on them is ≥4.5:1). Plain values, usable anywhere. */
object M28Hue {
    val Blue = Color(0xFF1565C0)
    val Green = Color(0xFF2E7D32)
    val Red = Color(0xFFC62828)
    val Purple = Color(0xFF6A1B9A)
    val Teal = Color(0xFF00695C)
    val Orange = Color(0xFFBF360C)
    val Magenta = Color(0xFFAD1457)
    val Indigo = Color(0xFF283593)
    val Brown = Color(0xFF8B4513)
    val Cyan = Color(0xFF00727F)
    /** Amber / «warning» (kahroba palette). */
    val Amber = Color(0xFF8F5F00)
    /** Moalem28 «success» / «danger» of the light theme. */
    val Success = Color(0xFF1E8E3E)
    val Danger = Color(0xFFD32F2F)
    /** The default accent (firooze). */
    val Turquoise = Color(0xFF00796B)

    val all = listOf(Blue, Green, Red, Purple, Teal, Orange, Magenta, Indigo, Brown, Cyan)
    fun of(i: Int): Color = all[((i % all.size) + all.size) % all.size]
}

/** Readable version of a hue as text/strokes on the current card surface (≥4.5:1, light twin in the dark theme). */
@Composable
fun Color.m28Readable(): Color {
    val cs = MaterialTheme.colorScheme
    val base = if (cs.isDark) com.example.ui.m28.mixSrgb(this, Color.White, 0.45f) else this
    return com.example.ui.m28.fixContrast(base, cs.surfaceContainerLow, 4.5f)
}

/** The m28 "lift": a soft accent-tinted shadow in the light theme only. */
@Composable
private fun Modifier.m28Lift(shape: Shape, accent: Color): Modifier =
    if (MaterialTheme.colorScheme.isDark) this
    else this.shadow(3.dp, shape, ambientColor = accent.copy(alpha = 0.30f), spotColor = accent.copy(alpha = 0.30f))

/** Accent wash (top-start → bottom-end) + a 5dp accent bar on the start edge, as Moalem28's FancyCard. */
private fun Modifier.m28Wash(accent: Color, bar: Boolean, washAlpha: Float = 0.13f): Modifier = this.drawWithCache {
    val wash = Brush.linearGradient(
        listOf(accent.copy(alpha = washAlpha), accent.copy(alpha = washAlpha * 0.25f), Color.Transparent),
        start = Offset(size.width, 0f), end = Offset(0f, size.height),
    )
    val w = 5.dp.toPx()
    val x = if (layoutDirection == LayoutDirection.Rtl) size.width - w else 0f
    val barBrush = Brush.verticalGradient(listOf(accent, accent.copy(alpha = 0.35f)))
    val barSize = Size(w, size.height)
    onDrawBehind {
        drawRect(wash)
        if (bar) drawRect(barBrush, topLeft = Offset(x, 0f), size = barSize)
    }
}

/**
 * Moalem28 card (FancyCard look) for content that is already inside a padded column.
 * [accent] tints the wash, side bar, border and shadow; [bar] = false drops the side bar (tinted cards).
 */
@Composable
fun M28Panel(
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary,
    onClick: (() -> Unit)? = null,
    bar: Boolean = true,
    container: Color? = null,
    contentPadding: Dp = 16.dp,
    shape: Shape = RoundedCornerShape(18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier
            .fillMaxWidth()
            .pressable(onClick)
            .m28Lift(shape, accent)
            .clip(shape)
            .background(container ?: cs.surfaceContainerLow)
            .m28Wash(accent, bar)
            .border(1.dp, accent.copy(alpha = 0.22f), shape)
            .padding(start = if (bar) contentPadding + 2.dp else contentPadding, end = contentPadding, top = contentPadding, bottom = contentPadding),
        content = content,
    )
}

private fun Color.isNeutralCardColor(cs: androidx.compose.material3.ColorScheme): Boolean =
    this == Color.Unspecified || alpha == 0f || this == cs.surface || this == cs.surfaceContainerLowest ||
        this == cs.surfaceContainerLow || this == cs.surfaceContainer || this == cs.surfaceContainerHigh ||
        this == cs.surfaceContainerHighest || this == cs.surfaceVariant || this == cs.background || this == Color.White

/**
 * Drop-in for material3 `Card` (same parameter names; batch-3 screens import it `as Card`).
 *  - No colours / a neutral surface colour → the Moalem28 card: surfaceContainerLow, primary wash, side bar, 18dp.
 *  - A tinted container colour → kept (composited over the card surface) and used as the accent of border/shadow.
 *  The given [shape] is kept, [border] only on tinted cards (neutral cards get the m28 accent border); [elevation] is
 *  replaced by the m28 lift.
 */
@Composable
fun M28Card(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    colors: CardColors? = null,
    elevation: CardElevation? = null,
    border: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit,
) = M28CardImpl(null, true, modifier, shape, colors, border, null, content)

/** Clickable overload of [M28Card] (material3 `Card(onClick = …)`). */
@Composable
fun M28Card(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape? = null,
    colors: CardColors? = null,
    elevation: CardElevation? = null,
    border: BorderStroke? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable ColumnScope.() -> Unit,
) = M28CardImpl(onClick, enabled, modifier, shape, colors, border, interactionSource, content)

@Composable
private fun M28CardImpl(
    onClick: (() -> Unit)?,
    enabled: Boolean,
    modifier: Modifier,
    shape: Shape?,
    colors: CardColors?,
    border: BorderStroke?,
    interactionSource: MutableInteractionSource?,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val s = shape ?: RoundedCornerShape(18.dp)
    val given = colors?.containerColor ?: Color.Unspecified
    val neutral = given.isNeutralCardColor(cs)
    val base = cs.surfaceContainerLow
    val accent = if (neutral) cs.primary else given.copy(alpha = 1f)
    val bg = if (neutral) base else if (given.alpha < 1f) given.compositeOver(base) else given
    val fg = colors?.contentColor?.takeIf { it != Color.Unspecified } ?: if (neutral) cs.onSurface else LocalContentColor.current
    val src = interactionSource ?: if (onClick != null) androidx.compose.runtime.remember { MutableInteractionSource() } else null
    CompositionLocalProvider(LocalContentColor provides fg) {
        Column(
            modifier
                .m28Lift(s, accent)
                .clip(s)
                .background(bg)
                .then(if (neutral) Modifier.m28Wash(accent, bar = true) else Modifier)
                .then(if (border != null && !neutral) Modifier.border(border, s) else Modifier.border(1.dp, accent.copy(alpha = if (neutral) 0.22f else 0.30f), s))
                .then(
                    if (onClick != null && src != null) Modifier.clickable(interactionSource = src, indication = androidx.compose.material3.ripple(), enabled = enabled, onClick = onClick)
                    else Modifier,
                )
                .then(if (neutral) Modifier.padding(start = 5.dp) else Modifier),
            content = content,
        )
    }
}

/** Moalem28 pill: tinted container, readable on-container text, thin border. [filled] = solid band + white text. */
@Composable
fun M28Tag(text: String, color: Color = MaterialTheme.colorScheme.primary, modifier: Modifier = Modifier, filled: Boolean = false, icon: ImageVector? = null) {
    val bg = if (filled) com.example.ui.m28.fixContrast(color, Color.White, 4.5f) else com.example.ui.m28.containerOf(color)
    val fg = if (filled) Color.White else com.example.ui.m28.onContainerOf(color)
    Row(
        modifier.clip(CircleShape).background(bg).border(1.dp, color.copy(alpha = if (filled) 0f else 0.35f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) { Icon(icon, null, tint = fg, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(4.dp)) }
        Text(text, color = fg, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    }
}

/** Moalem28 section label (small gradient dash + bold label) without SectionTitle's own 20dp side padding. */
@Composable
fun M28SectionLabel(text: String, modifier: Modifier = Modifier, trailing: String? = null, color: Color = MaterialTheme.colorScheme.primary) {
    val cs = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 16.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(width = 14.dp, height = 6.dp).clip(CircleShape).background(Brush.horizontalGradient(listOf(color, cs.secondary))))
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = cs.onSurfaceVariant, modifier = Modifier.weight(1f))
        if (trailing != null) Text(trailing, style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant.copy(alpha = 0.8f))
    }
}

/**
 * Moalem28 button: [primary] = filled pill in the accent (Material `Button` look of Moalem28), otherwise the outlined
 * pill. Kept as a Box so it can take any modifier (fillMaxWidth, weight).
 */
@Composable
fun M28Button(
    text: String,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean = true,
    color: Color = MaterialTheme.colorScheme.primary,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val bg = when {
        !enabled -> cs.onSurface.copy(alpha = 0.10f)
        primary -> color
        else -> Color.Transparent
    }
    val fg = when {
        !enabled -> cs.onSurface.copy(alpha = 0.38f)
        primary -> com.example.ui.m28.readableOn(color)
        else -> color
    }
    Row(
        modifier
            .clip(CircleShape)
            .background(bg)
            .then(if (!primary && enabled) Modifier.border(1.dp, cs.outline, CircleShape) else Modifier)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) { Icon(icon, null, tint = fg, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)) }
        Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = fg, textAlign = TextAlign.Center)
    }
}

/**
 * Lets a full-width header (HeroHeader) escape the horizontal [horizontal] padding (and [top] padding) of the list it
 * sits in, so it spans edge to edge like Moalem28's headers.
 */
fun Modifier.bleed(horizontal: Dp = 16.dp, top: Dp = 0.dp): Modifier = this.layout { m, c ->
    val extra = (horizontal * 2).roundToPx()
    val t = top.roundToPx()
    val w = if (c.hasBoundedWidth) c.maxWidth + extra else c.maxWidth
    val p = m.measure(c.copy(minWidth = w.coerceAtLeast(0), maxWidth = w))
    val h = (p.height - t).coerceAtLeast(0)
    layout(if (c.hasBoundedWidth) c.maxWidth else p.width, h) { p.place(-(extra / 2), -t) }
}

/** A Moalem28 «stat» tile: big Black number over a small label, in a tinted rounded box. */
@Composable
fun M28Stat(value: String, label: String, color: Color = MaterialTheme.colorScheme.primary, modifier: Modifier = Modifier) {
    val bg = com.example.ui.m28.containerOf(color)
    val fg = com.example.ui.m28.onContainerOf(color)
    Column(
        modifier.clip(RoundedCornerShape(14.dp)).background(bg).border(1.dp, color.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = fg)
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

/** Maps this app's helper ids (root school «skills», …) onto a curriculum subject id for colour + icon. */
fun m28SubjectKey(id: String): String = when (id.lowercase().trim()) {
    "skills", "study", "study_skills" -> "study_methods"
    else -> id
}

/**
 * Moalem28 subject page header: HeroHeader in the subject's identity gradient (band → band2) with the subject icon
 * as a big faint watermark. Drop-in for `BackHeader(title, subtitle, onBack, trailing)` on subject screens.
 */
@Composable
fun M28SubjectHeader(
    title: String,
    subtitle: String?,
    subjectId: String,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val key = m28SubjectKey(subjectId)
    val tones = com.example.ui.m28.subjectTones(key)
    com.example.ui.m28.HeroHeader(
        title = title,
        subtitle = subtitle.orEmpty(),
        modifier = modifier,
        onBack = onBack,
        tint = tones.band,
        trailing = trailing,
        icon = com.example.ui.m28.AppIcons.subject(key),
        tint2 = tones.band2,
        content = content,
    )
}
