package com.example.ui.calm.art

import com.example.ui.calm.focusUnit
import com.example.ui.calm.flatDivider
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import com.example.ui.calm.ds.Motion
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.calm.CalmCard
import com.example.ui.calm.StatusPill
import com.example.ui.calm.ds.Minimal
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.minimalPress
import com.example.ui.calm.readableAccent
import com.example.ui.calm.reading.ArabicAwareText as Text

/*
 * سرصفحه‌ها و کارت‌های قهرمانی مینیمال و تمیز:
 * بدون گرادیان سنگین، بدون بافت گره‌چینی، بدون ستاره و مدال، با خوانایی کامل روی سطوح روشن و تیره.
 */

@Composable
fun rememberHeroGradient(accent: Color): List<Color> {
    val surface = MaterialTheme.colorScheme.surfaceContainerLow
    return remember(surface) { listOf(surface, surface) }
}

@Composable
fun Modifier.springIn(delayMs: Int = 0): Modifier = this

@Composable
fun HeroTexture(modifier: Modifier = Modifier, strong: Boolean = false) = Unit

@Composable
fun IllustratedHero(
    title: String,
    accent: Color,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    eyebrow: String? = null,
    onBack: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    artSize: Dp = 116.dp,
    minHeight: Dp = 0.dp,
    titleLarge: Boolean = true,
    tag: String? = null,
    titleMaxLines: Int = 4,
    artModifier: Modifier = Modifier,
    motifSubjectId: String? = null,
    art: (@Composable (Modifier) -> Unit)? = null,
    backdrop: (@Composable (Modifier) -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null
) {
    val c = MaterialTheme.colorScheme
    MinimalHeroSurface(
        // «تمرکز»: سرصفحهٔ درس هم یک تکه است (بیرون از خوانندهٔ درس بی‌اثر)
        modifier = modifier.focusUnit(),
        accent = readableAccent(accent),
        onClick = onClick,
        minHeight = minHeight,
        tag = tag
    ) {
        if (onBack != null) {
            GlassIconButton(onClick = onBack, description = "بازگشت")
            Spacer(Modifier.height(10.dp))
        }
        if (eyebrow != null) {
            MinimalEyebrow(eyebrow, accent)
            Spacer(Modifier.height(6.dp))
        }
        Text(
            title,
            style = if (titleLarge) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = c.onSurface,
            maxLines = titleMaxLines,
            overflow = TextOverflow.Ellipsis
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = c.onSurfaceVariant,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (footer != null) {
            Spacer(Modifier.height(14.dp))
            footer()
        }
    }
}

@Composable
fun MinimalHeroSurface(
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary,
    onClick: (() -> Unit)? = null,
    minHeight: Dp = 0.dp,
    tag: String? = null,
    contentPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val c = MaterialTheme.colorScheme
    val isDark = c.background.red < 0.5f
    // «ظاهر و چیدمان» › «فقط متن»: بی زمینه و بی قاب، فقط خط نازک زیرش
    val flat = com.example.ui.calm.flatLook()
    val heroSkin = com.example.ui.calm.LocalLookSkin.current
    val shape = when {
        flat -> RoundedCornerShape(4.dp)
        heroSkin?.kind == com.example.ui.calm.SkinKind.TILES -> RoundedCornerShape(28.dp)
        heroSkin != null -> RoundedCornerShape(6.dp)
        else -> RoundedCornerShape(Minimal.hero)
    }
    val divider = c.outlineVariant.copy(alpha = if (isDark) 0.7f else 0.85f)
    val base = modifier
        .fillMaxWidth()
        .let { if (tag != null) it.testTag(tag) else it }
        .let { if (flat) it.flatDivider(divider) else it }
    val clickableMod = if (onClick != null) {
        val interaction = remember { MutableInteractionSource() }
        base
            .minimalPress(interaction)
            .clip(shape)
            .clickable(interactionSource = interaction, indication = androidx.compose.foundation.LocalIndication.current, onClick = onClick)
    } else {
        base.clip(shape)
    }
    if (heroSkin != null && !flat) {
        com.example.ui.calm.SkinHeroSurface(clickableMod.heightIn(min = minHeight), contentPadding, content)
        return
    }
    val borderTint = remember(c.outlineVariant, accent, isDark) {
        lerp(c.outlineVariant, accent, 0.16f).copy(alpha = if (isDark) 0.72f else 0.82f)
    }
    val glowAlpha = if (isDark) 0.14f else 0.08f
    Surface(
        modifier = clickableMod.heightIn(min = minHeight),
        shape = shape,
        color = if (flat) Color.Transparent else if (isDark) c.surfaceContainerLow else c.surfaceContainerLowest,
        border = if (flat) null else BorderStroke(hairline(), borderTint),
        shadowElevation = 0.dp
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .then(
                    if (flat) Modifier
                    else Modifier.drawWithCache {
                        val r = (size.maxDimension * 0.78f).coerceAtLeast(120f)
                        val cx = if (layoutDirection == LayoutDirection.Rtl) size.width * 0.12f else size.width * 0.88f
                        val center = Offset(cx, size.height * 0.08f)
                        val brush = Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = glowAlpha), Color.Transparent),
                            center = center,
                            radius = r
                        )
                        onDrawBehind {
                            drawCircle(brush = brush, radius = r, center = center)
                        }
                    }
                )
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun MinimalEyebrow(text: String, accent: Color, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val dot = readableAccent(accent)
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(dot))
        Spacer(Modifier.width(8.dp))
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            color = c.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ArtMedallion(size: Dp, modifier: Modifier = Modifier, art: @Composable (Modifier) -> Unit) = Unit

@Composable
fun GlassIconButton(onClick: () -> Unit, description: String, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = c.surfaceContainerHigh,
        border = BorderStroke(hairline(), c.outlineVariant.copy(alpha = 0.7f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(40.dp)
            .semantics { contentDescription = description }
            .testTag("hero_back")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = c.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun HeroRing(fraction: Float, size: Dp = 64.dp, stroke: Dp = 5.dp, label: String? = null, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val reduce = reduceMotion()
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = if (reduce) tween(0) else tween(480, easing = Motion.Emphasized),
        label = "heroRing"
    )
    val tip = remember(c.primary, c.tertiary) { lerp(c.primary, c.tertiary, 0.34f) }
    val ringBrush = remember(c.primary, tip) { Brush.linearGradient(listOf(c.primary, tip)) }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = stroke.toPx()
            val d = this.size.minDimension - w
            val tl = Offset(w / 2, w / 2)
            drawArc(c.surfaceContainerHigh, 0f, 360f, false, tl, Size(d, d), style = Stroke(w))
            if (animated > 0.005f) {
                drawArc(ringBrush, -90f, 360f * animated, false, tl, Size(d, d), style = Stroke(w, cap = StrokeCap.Round))
            }
        }
        if (label != null) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = c.onSurface
            )
        }
    }
}

@Composable
fun HeroBar(fraction: Float, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val reduce = reduceMotion()
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = if (reduce) tween(0) else tween(460, easing = Motion.Emphasized),
        label = "heroBar"
    )
    val tip = remember(c.primary, c.tertiary) { lerp(c.primary, c.tertiary, 0.30f) }
    val barBrush = remember(c.primary, tip) { Brush.horizontalGradient(listOf(c.primary, tip)) }
    Box(
        modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(c.surfaceContainerHigh)
            .drawBehind {
                if (animated > 0f) {
                    val wpx = size.width * animated
                    val left = if (layoutDirection == LayoutDirection.Rtl) size.width - wpx else 0f
                    drawRoundRect(
                        brush = barBrush,
                        topLeft = Offset(left, 0f),
                        size = Size(wpx, size.height),
                        cornerRadius = CornerRadius(size.height / 2, size.height / 2)
                    )
                }
            }
    )
}

@Composable
fun GlassChip(text: String, modifier: Modifier = Modifier, strong: Boolean = false) {
    val c = MaterialTheme.colorScheme
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Medium,
        color = if (strong) c.onPrimaryContainer else c.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .clip(CircleShape)
            .background(if (strong) c.primaryContainer.copy(alpha = 0.7f) else c.surfaceContainerHigh)
            .padding(horizontal = 12.dp, vertical = 5.dp)
    )
}

@Composable
fun HeroStats(stats: List<Pair<String, String>>, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    // declutter: برچسب‌ها ۱۴sp و دوخطی (نه بریده با «…»)؛ روی صفحهٔ باریک (مثل ۳۲۰dp) دو ستون در دو ردیف
    androidx.compose.foundation.layout.BoxWithConstraints(modifier.fillMaxWidth()) {
        val perItem = (maxWidth - 8.dp * (stats.size - 1).coerceAtLeast(0)) / stats.size.coerceAtLeast(1)
        val columns = if (stats.size > 2 && perItem < 76.dp) 2 else stats.size.coerceAtLeast(1)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            stats.chunked(columns).forEach { rowStats ->
                Row(Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowStats.forEach { (value, label) ->
                        Column(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(14.dp))
                                .background(c.surfaceContainer)
                                .border(hairline(), c.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.onSurface, maxLines = 3)
                            Text(label, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    repeat(columns - rowStats.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
fun NightAmbience(modifier: Modifier = Modifier) = Unit

@Composable
fun SteppingPathArt(done: Int, total: Int, accent: Color, modifier: Modifier = Modifier, onDark: Boolean = false) = Unit

@Composable
fun ArtTile(
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
    tag: String? = null,
    art: @Composable (Modifier) -> Unit
) {
    val c = MaterialTheme.colorScheme
    val tint = readableAccent(accent)
    CalmCard(
        modifier = modifier
            .heightIn(min = 120.dp)
            .let { if (tag != null) it.testTag(tag) else it },
        onClick = onClick,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(tint)
            )
            Spacer(Modifier.weight(1f))
            if (badge != null) {
                StatusPill(badge, color = tint, containerColor = tint.copy(alpha = 0.11f))
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = c.onSurface,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = c.onSurfaceVariant,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )
    }
}
