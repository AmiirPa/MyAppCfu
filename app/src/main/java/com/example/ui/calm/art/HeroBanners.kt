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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import com.example.ui.components.m28ext.m28Card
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/*
 * سرصفحه‌ها و کارت‌های قهرمانی گرافیکی، تمیز و مدرن:
 * گرادیان‌های چندلایه کش‌شده (drawWithCache)، بافت نقطه‌ای مهندسی، کمان‌های ظریف،
 * پشتیبانی کامل از تصویر پس‌زمینه و مدال هنری، با حفظ روانی کامل اسکرول و خوانایی عالی.
 */

@Composable
fun rememberHeroGradient(accent: Color): List<Color> {
    val c = MaterialTheme.colorScheme
    val isDark = c.background.red < 0.5f
    return remember(accent, c.surfaceContainerLow, c.surfaceContainerLowest, isDark) {
        val base = if (isDark) c.surfaceContainerLow else c.surfaceContainerLowest
        val tint1 = lerp(base, accent, if (isDark) 0.18f else 0.09f)
        val tint2 = lerp(base, Vivid.hueShift(accent, 28f), if (isDark) 0.12f else 0.06f)
        listOf(tint1, tint2, base)
    }
}

@Composable
fun Modifier.springIn(delayMs: Int = 0): Modifier = this

@Composable
fun HeroTexture(modifier: Modifier = Modifier, strong: Boolean = false) {
    val c = MaterialTheme.colorScheme
    val isDark = c.background.red < 0.5f
    val dotColor = c.onSurface.copy(alpha = if (strong) {
        if (isDark) 0.09f else 0.06f
    } else {
        if (isDark) 0.055f else 0.035f
    })
    val arcColor = c.primary.copy(alpha = if (strong) 0.14f else 0.08f)
    Box(
        modifier
            .fillMaxSize()
            .drawWithCache {
                val step = 22.dp.toPx()
                val r = 1.15.dp.toPx()
                val ringCenter = Offset(
                    if (layoutDirection == LayoutDirection.Rtl) size.width * 0.12f else size.width * 0.88f,
                    size.height * 0.18f
                )
                val ringR1 = size.minDimension * 0.62f
                val ringR2 = size.minDimension * 0.96f
                onDrawBehind {
                    var gx = step * 0.5f
                    while (gx < size.width) {
                        var gy = step * 0.5f
                        while (gy < size.height) {
                            drawCircle(dotColor, r, Offset(gx, gy))
                            gy += step
                        }
                        gx += step
                    }
                    drawCircle(arcColor, ringR1, ringCenter, style = Stroke(1.2.dp.toPx()))
                    drawCircle(arcColor.copy(alpha = arcColor.alpha * 0.65f), ringR2, ringCenter, style = Stroke(0.9.dp.toPx()))
                }
            }
    )
}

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
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    /** clean-ui: آیکون برداری به‌جای نقطهٔ رنگی کنار [eyebrow] (به‌جای نویسه‌هایی مثل ☁) */
    eyebrowIcon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    val c = MaterialTheme.colorScheme
    val isDark = c.background.red < 0.5f
    val readable = readableAccent(accent)
    val hasBackdrop = backdrop != null

    MinimalHeroSurface(
        modifier = modifier.focusUnit(),
        accent = readable,
        onClick = onClick,
        minHeight = minHeight,
        tag = tag,
        backdrop = backdrop,
        contentPadding = 18.dp
    ) {
        val textColor = if (hasBackdrop && isDark) c.onSurface else c.onSurface
        val subColor = if (hasBackdrop) c.onSurface.copy(alpha = 0.82f) else c.onSurfaceVariant

        if (onBack != null) {
            GlassIconButton(onClick = onBack, description = "بازگشت")
            Spacer(Modifier.height(10.dp))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (eyebrow != null) {
                    MinimalEyebrow(eyebrow, accent, icon = eyebrowIcon)
                    Spacer(Modifier.height(8.dp))
                }
                Text(
                    title,
                    style = if (titleLarge) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = textColor,
                    maxLines = titleMaxLines,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(5.dp))
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = subColor,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (art != null) {
                ArtMedallion(size = artSize.coerceIn(68.dp, 108.dp), accent = readable, modifier = artModifier, art = art)
            }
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
    backdrop: (@Composable (Modifier) -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val c = MaterialTheme.colorScheme
    val isDark = c.background.red < 0.5f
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
    if (!flat) {
        // «معلم ۲۸» (default look): the countdown-card surface — 18dp corners, accent wash, accent border, soft lift.
        val m28Shape = RoundedCornerShape(com.example.ui.components.m28ext.M28CardRadius)
        val m28Base = modifier
            .fillMaxWidth()
            .let { if (tag != null) it.testTag(tag) else it }
            .heightIn(min = minHeight)
        val interaction = remember { MutableInteractionSource() }
        Box(
            m28Base
                .then(if (onClick != null) Modifier.minimalPress(interaction) else Modifier)
                .m28Card(accent = accent, shape = m28Shape, bar = false)
                .then(
                    if (onClick != null) Modifier.clickable(interactionSource = interaction, indication = androidx.compose.foundation.LocalIndication.current, onClick = onClick)
                    else Modifier
                )
        ) {
            if (backdrop != null) {
                backdrop(Modifier.matchParentSize())
                val veil = c.surfaceContainerLow
                Box(
                    Modifier
                        .matchParentSize()
                        .background(Brush.verticalGradient(0f to veil.copy(alpha = 0.80f), 1f to veil.copy(alpha = 0.96f)))
                )
            }
            Column(Modifier.fillMaxWidth().padding(contentPadding), content = content)
        }
        return
    }
    val surfaceColor = if (flat) Color.Transparent else if (isDark) c.surfaceContainerLow else c.surfaceContainerLowest
    val borderColor = if (isDark) c.outlineVariant.copy(alpha = 0.50f) else c.outlineVariant.copy(alpha = 0.65f)
    Surface(
        modifier = clickableMod.heightIn(min = minHeight),
        shape = shape,
        color = surfaceColor,
        border = if (flat) null else BorderStroke(hairline(), borderColor),
        shadowElevation = 0.dp
    ) {
        Box(Modifier.fillMaxWidth()) {
            if (backdrop != null && !flat) {
                backdrop(Modifier.matchParentSize())
                Box(
                    Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                0f to surfaceColor.copy(alpha = 0.80f),
                                1f to surfaceColor.copy(alpha = 0.96f)
                            )
                        )
                )
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                content = content
            )
        }
    }
}

@Composable
fun MinimalEyebrow(text: String, accent: Color, modifier: Modifier = Modifier, icon: androidx.compose.ui.graphics.vector.ImageVector? = null) {
    val dot = readableAccent(accent)
    // clean-ui: آیکون برداری اختیاری کنار متن (به‌جای نویسه‌هایی مثل ☁)
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
            androidx.compose.material3.Icon(icon, contentDescription = null, tint = dot, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        } else if (com.example.ui.calm.LocalLookSkin.current == null) {
            // «معلم ۲۸» section dash (accent → secondary)
            val sec = MaterialTheme.colorScheme.secondary
            Box(Modifier.size(width = 14.dp, height = 6.dp).clip(CircleShape).background(Brush.horizontalGradient(listOf(dot, sec))))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = dot,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ArtMedallion(
    size: Dp,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary,
    art: @Composable (Modifier) -> Unit
) {
    val c = MaterialTheme.colorScheme
    val accent2 = remember(accent) { Vivid.hueShift(accent, 30f) }
    val ringBrush = remember(accent, accent2) {
        Brush.linearGradient(listOf(accent.copy(alpha = 0.48f), accent2.copy(alpha = 0.28f)))
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(
                Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.18f), c.surfaceContainer.copy(alpha = 0.55f))
                )
            )
            .border(1.dp, ringBrush, RoundedCornerShape(size * 0.28f))
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        art(Modifier.fillMaxSize())
    }
}

@Composable
fun GlassIconButton(onClick: () -> Unit, description: String, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val m28 = com.example.ui.calm.LocalLookSkin.current == null
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (m28) c.primary.copy(alpha = 0.10f) else c.surfaceContainerHigh.copy(alpha = 0.92f),
        border = if (m28) null else BorderStroke(1.dp, c.outlineVariant.copy(alpha = 0.72f)),
        shadowElevation = if (m28) 0.dp else 1.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(40.dp)
            .semantics { contentDescription = description }
            .testTag("hero_back")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                if (m28) Icons.AutoMirrored.Rounded.ArrowBack else Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = c.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun HeroRing(fraction: Float, size: Dp = 64.dp, stroke: Dp = 5.5.dp, label: String? = null, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val reduce = reduceMotion()
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = if (reduce) tween(0) else tween(540, easing = Motion.Emphasized),
        label = "heroRing"
    )
    // «معلم ۲۸» ring: 14 % primary track, primary → secondary sweep, black-weight label.
    val trackColor = c.primary.copy(alpha = 0.14f)
    val fillColor = c.primary
    val sweep = remember(c.primary, c.secondary) { Brush.sweepGradient(listOf(c.primary, c.secondary, c.primary)) }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = stroke.toPx()
            val inset = w * 0.5f
            val d = this.size.minDimension - inset * 2f
            val tl = Offset(inset, inset)
            drawArc(trackColor, 0f, 360f, false, tl, Size(d, d), style = Stroke(w))
            if (animated > 0.005f) {
                rotate(-90f) {
                    drawArc(sweep, 0f, 360f * animated, false, tl, Size(d, d), style = Stroke(w, cap = StrokeCap.Round))
                }
            }
        }
        if (label != null) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Black,
                color = fillColor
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
        animationSpec = if (reduce) tween(0) else tween(320, easing = Motion.Emphasized),
        label = "heroBar"
    )
    val fillColor = c.primary
    val fillEnd = remember(fillColor) { lerp(fillColor, Color.White, 0.35f) }
    Box(
        modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(CircleShape)
            .background(fillColor.copy(alpha = 0.16f))
            .drawBehind {
                if (animated > 0.005f) {
                    val wpx = (size.width * animated).coerceAtLeast(size.height)
                    val rtl = layoutDirection == LayoutDirection.Rtl
                    val left = if (rtl) size.width - wpx else 0f
                    drawRoundRect(
                        brush = Brush.horizontalGradient(if (rtl) listOf(fillEnd, fillColor) else listOf(fillColor, fillEnd), startX = left, endX = left + wpx),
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
        fontWeight = FontWeight.SemiBold,
        color = if (strong) c.onPrimaryContainer else c.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .clip(CircleShape)
            .background(if (strong) c.primaryContainer.copy(alpha = 0.85f) else c.surfaceContainerHigh.copy(alpha = 0.9f))
            .border(hairline(), if (strong) c.primary.copy(alpha = 0.35f) else c.outlineVariant.copy(alpha = 0.55f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 5.dp)
    )
}

@Composable
fun HeroStats(stats: List<Pair<String, String>>, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val isDark = c.background.red < 0.5f
    // «معلم ۲۸»: stat colours from the 8-slot harmony of the accent (like the home stat chips)
    val accents = remember(c.primary, c.secondary, c.tertiary, c.surfaceContainer) {
        listOf(c.primary, c.tertiary, c.secondary, com.example.ui.m28.harmonyOf(c.primary, 3, isDark, c.surfaceContainer))
    }
    androidx.compose.foundation.layout.BoxWithConstraints(modifier.fillMaxWidth()) {
        val perItem = (maxWidth - 8.dp * (stats.size - 1).coerceAtLeast(0)) / stats.size.coerceAtLeast(1)
        val columns = if (stats.size > 2 && perItem < 76.dp) 2 else stats.size.coerceAtLeast(1)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            stats.chunked(columns).forEachIndexed { rowIdx, rowStats ->
                Row(
                    Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowStats.forEachIndexed { colIdx, (value, label) ->
                        val chipAccent = readableAccent(accents[(rowIdx * columns + colIdx) % accents.size])
                        val shape = RoundedCornerShape(14.dp)
                        Column(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(shape)
                                // «معلم ۲۸» StatChip: accent-tinted container + 1dp accent border
                                .background(lerp(c.surfaceContainerLow, chipAccent, if (isDark) 0.16f else 0.08f))
                                .border(1.dp, chipAccent.copy(alpha = 0.30f), shape)
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Text(
                                value,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = chipAccent,
                                maxLines = 3
                            )
                            Text(
                                label,
                                style = MaterialTheme.typography.labelMedium,
                                color = c.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    repeat(columns - rowStats.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
fun NightAmbience(modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val isDark = c.background.red < 0.5f
    if (!isDark) return
    val glow = c.primary.copy(alpha = 0.08f)
    Box(
        modifier
            .fillMaxSize()
            .drawWithCache {
                val starColor = Color.White.copy(alpha = 0.16f)
                val positions = listOf(
                    Offset(size.width * 0.14f, size.height * 0.18f),
                    Offset(size.width * 0.32f, size.height * 0.12f),
                    Offset(size.width * 0.72f, size.height * 0.22f),
                    Offset(size.width * 0.88f, size.height * 0.14f),
                    Offset(size.width * 0.56f, size.height * 0.09f)
                )
                val orb = Brush.radialGradient(
                    colors = listOf(glow, Color.Transparent),
                    center = Offset(size.width * 0.82f, size.height * 0.15f),
                    radius = size.minDimension * 0.7f
                )
                onDrawBehind {
                    drawRect(orb)
                    positions.forEachIndexed { idx, p ->
                        drawCircle(starColor, if (idx % 2 == 0) 1.6.dp.toPx() else 1.1.dp.toPx(), p)
                    }
                }
            }
    )
}

@Composable
fun SteppingPathArt(done: Int, total: Int, accent: Color, modifier: Modifier = Modifier, onDark: Boolean = false) {
    val safeTotal = total.coerceIn(1, 10)
    val safeDone = done.coerceIn(0, safeTotal)
    val tint = readableAccent(accent)
    val tint2 = remember(tint) { Vivid.hueShift(tint, 28f) }
    val trackColor = if (onDark) Color.White.copy(alpha = 0.28f) else tint.copy(alpha = 0.20f)
    Canvas(
        modifier
            .fillMaxWidth()
            .height(26.dp)
    ) {
        val pad = 10.dp.toPx()
        val cy = size.height / 2f
        val usableW = (size.width - pad * 2f).coerceAtLeast(1f)
        val stepX = if (safeTotal <= 1) 0f else usableW / (safeTotal - 1)
        val rtl = layoutDirection == LayoutDirection.Rtl
        fun nodeX(i: Int): Float = if (rtl) size.width - pad - i * stepX else pad + i * stepX

        // مسیر زمینه
        drawLine(trackColor, Offset(nodeX(0), cy), Offset(nodeX(safeTotal - 1), cy), 3.dp.toPx(), StrokeCap.Round)
        // مسیر طی‌شده با گرادیان
        if (safeDone > 0) {
            val endIdx = (safeDone - 1).coerceAtMost(safeTotal - 1)
            val grad = Brush.horizontalGradient(listOf(tint, tint2))
            drawLine(grad, Offset(nodeX(0), cy), Offset(nodeX(endIdx), cy), 3.5.dp.toPx(), StrokeCap.Round)
        }
        for (i in 0 until safeTotal) {
            val x = nodeX(i)
            val isCompleted = i < safeDone
            val isCurrent = i == safeDone && safeDone < safeTotal
            when {
                isCompleted -> {
                    drawCircle(tint.copy(alpha = 0.22f), 8.dp.toPx(), Offset(x, cy))
                    drawCircle(tint, 5.dp.toPx(), Offset(x, cy))
                    drawCircle(Color.White.copy(alpha = 0.9f), 2.dp.toPx(), Offset(x, cy))
                }
                isCurrent -> {
                    drawCircle(tint2.copy(alpha = 0.24f), 9.dp.toPx(), Offset(x, cy))
                    drawCircle(tint2, 5.5.dp.toPx(), Offset(x, cy), style = Stroke(2.dp.toPx()))
                    drawCircle(tint2, 2.2.dp.toPx(), Offset(x, cy))
                }
                else -> {
                    drawCircle(trackColor, 3.8.dp.toPx(), Offset(x, cy))
                }
            }
        }
    }
}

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
    val tint2 = remember(tint) { Vivid.hueShift(tint, 26f) }
    CalmCard(
        modifier = modifier
            .heightIn(min = 128.dp)
            .let { if (tag != null) it.testTag(tag) else it },
        accentBorder = tint.copy(alpha = 0.28f),
        onClick = onClick,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Brush.linearGradient(listOf(tint.copy(alpha = 0.22f), tint2.copy(alpha = 0.10f))))
                    .border(hairline(), tint.copy(alpha = 0.35f), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(tint, tint2)))
                )
            }
            Spacer(Modifier.weight(1f))
            if (badge != null) {
                StatusPill(badge, color = tint, containerColor = tint.copy(alpha = 0.12f))
            }
        }
        Spacer(Modifier.height(12.dp))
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
