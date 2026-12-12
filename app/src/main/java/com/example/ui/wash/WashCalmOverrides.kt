package com.example.ui.wash

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.calm.LocalMinimalCardDepth
import com.example.ui.svgtext.Text

/*
 * نسخه‌های «موج رنگ» اجزای مشترک (CalmCard، سرتیترها، سربرگ‌ها، دکمه‌ها، نوار پیشرفت، حالت خالی، …).
 * از توزیع‌کننده‌های CalmComponents با isWashUi() صدا زده می‌شوند، پس همهٔ صفحه‌های عمیق (برنامه‌ریز،
 * حفظی‌ها، آزمون‌ها، تمرین، پیشرفت، تنظیمات، منابع، …) ظاهر تازه را بدون تغییر منطقشان می‌گیرند.
 * مسیرهای کلاسیک و مینیمال صدا زده نمی‌شوند.
 */

@Composable
internal fun CalmCardWash(
    modifier: Modifier,
    onClick: (() -> Unit)?,
    tonal: Boolean,
    accentBorder: Color?,
    contentPadding: PaddingValues,
    content: @Composable ColumnScope.() -> Unit
) {
    val c = MaterialTheme.colorScheme
    val haptic = com.example.ui.calm.rememberHaptic()
    val depth = LocalMinimalCardDepth.current
    val shape = MaterialTheme.shapes.large
    if (depth > 0) {
        // کارت داخل کارت: تخت، همان لمس
        val flat = modifier.fillMaxWidth().clip(shape).let { m -> if (onClick != null) m.clickable { haptic(); onClick() } else m }
        Column(flat.padding(contentPadding)) {
            CompositionLocalProvider(LocalMinimalCardDepth provides depth + 1) { content() }
        }
        return
    }
    val bg = if (tonal) c.primaryContainer else c.surface
    val border = accentBorder ?: if (tonal) null else c.outlineVariant
    val m = modifier
        .fillMaxWidth()
        .clip(shape)
        .background(bg)
        .then(if (border != null) Modifier.border(2.dp, border, shape) else Modifier)
        .then(if (onClick != null) Modifier.clickable { haptic(); onClick() } else Modifier)
    Column(m.padding(contentPadding)) {
        CompositionLocalProvider(LocalMinimalCardDepth provides depth + 1) { content() }
    }
}

@Composable
internal fun BackHeaderWash(title: String, subtitle: String?, onBack: () -> Unit, trailing: (@Composable () -> Unit)?) {
    if (trailing != null) WashHeader(title = title, subtitle = subtitle, onBack = onBack, trailing = { trailing() })
    else WashHeader(title = title, subtitle = subtitle, onBack = onBack, trailing = null)
}

@Composable
internal fun ScreenTitleWash(title: String, subtitle: String?, trailing: (@Composable () -> Unit)?) {
    val c = MaterialTheme.colorScheme
    val back = LocalWashBack.current
    val wc = LocalWashColors.current
    Row(
        Modifier.fillMaxWidth().padding(start = if (back != null) 8.dp else 20.dp, end = 14.dp, top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (back != null) {
            WashIconButton(Icons.AutoMirrored.Filled.ArrowBack, "بازگشت", onClick = back)
            Spacer(Modifier.width(6.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.displaySmall, color = c.onBackground, maxLines = 3, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant, maxLines = 4, overflow = TextOverflow.Ellipsis)
            }
        }
        if (trailing != null) { Spacer(Modifier.width(8.dp)); trailing() }
        if (wc != null && com.example.ui.calm.warmArtOn()) {
            Spacer(Modifier.width(6.dp))
            WashIllustration(wc.key, wc, Modifier.size(if (isSmallScreen()) 52.dp else 76.dp))
        }
    }
}

@Composable
internal fun SectionHeaderWash(title: String, modifier: Modifier, action: String?, onAction: (() -> Unit)?) {
    WashSectionTitle(title, modifier, action, onAction)
}

@Composable
internal fun GroupRowWash(
    title: String,
    modifier: Modifier,
    subtitle: String?,
    icon: ImageVector?,
    tint: Color,
    trailingText: String?,
    showChevron: Boolean,
    leading: (@Composable () -> Unit)?,
    onClick: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    val haptic = com.example.ui.calm.rememberHaptic()
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable { haptic(); onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when {
            leading != null -> { leading(); Spacer(Modifier.width(12.dp)) }
            icon != null -> {
                Box(
                    Modifier.size(40.dp).clip(WashShapes.s).background(lerp(c.surface, tint, 0.22f)),
                    contentAlignment = Alignment.Center
                ) { Icon(icon, contentDescription = null, tint = lerp(tint, Color.Black, 0.35f).let { if (c.background.luminanceIsDark()) lerp(tint, Color.White, 0.4f) else it }, modifier = Modifier.size(22.dp)) }
                Spacer(Modifier.width(12.dp))
            }
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = c.onSurface, maxLines = 4, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant, maxLines = 4, overflow = TextOverflow.Ellipsis)
            }
        }
        if (!trailingText.isNullOrBlank()) {
            Spacer(Modifier.width(8.dp))
            Text(
                trailingText,
                style = MaterialTheme.typography.labelMedium,
                color = c.onPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 140.dp).clip(WashShapes.pill).background(c.primary).padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
        if (showChevron) {
            Spacer(Modifier.width(4.dp))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = c.onSurface, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
internal fun DividerWash(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier = modifier.padding(horizontal = 14.dp), thickness = 2.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
}

@Composable
internal fun ThinProgressWash(fraction: Float, modifier: Modifier, height: Dp, barColor: Color) {
    WashProgressBar(fraction, modifier, height = if (height < 6.dp) 6.dp else height, color = barColor)
}

@Composable
internal fun StatusPillWash(text: String, color: Color, modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = c.onSurface,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .clip(WashShapes.pill)
            .background(lerp(c.surface, color, 0.18f))
            .border(2.dp, color.copy(alpha = 0.7f), WashShapes.pill)
            .padding(horizontal = 10.dp, vertical = 3.dp)
    )
}

@Composable
internal fun IconBubbleWash(icon: ImageVector, size: Dp, tint: Color) {
    val c = MaterialTheme.colorScheme
    Box(
        Modifier.size(size).clip(CircleShape).background(lerp(c.surface, tint, 0.22f)),
        contentAlignment = Alignment.Center
    ) { Icon(icon, contentDescription = null, tint = c.onSurface, modifier = Modifier.size(size * 0.5f)) }
}

@Composable
internal fun EmptyStateViewWash(message: String, modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    val wc = LocalWashColors.current ?: WashPalette.colors("empty", c.background.luminanceIsDark())
    Column(
        modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        WashIllustration("empty", wc, Modifier.size(if (isSmallScreen()) 96.dp else 132.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = c.onSurface, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun HeroBannerWash(
    title: String,
    subtitle: String?,
    modifier: Modifier,
    onClick: (() -> Unit)?,
    footer: (@Composable ColumnScope.() -> Unit)?
) {
    val c = MaterialTheme.colorScheme
    val wc = LocalWashColors.current
    WashCard(modifier = modifier, onClick = onClick, container = c.primaryContainer, border = null) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = c.onPrimaryContainer)
                if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = c.onPrimaryContainer)
            }
            if (wc != null && com.example.ui.calm.warmArtOn()) WashIllustration(wc.key, wc, Modifier.size(72.dp))
        }
        if (footer != null) {
            Spacer(Modifier.height(12.dp))
            footer()
        }
    }
}

@Composable
internal fun SubjectBadgeWash(subjectId: String, size: Dp, modifier: Modifier) {
    val dark = MaterialTheme.colorScheme.background.luminanceIsDark()
    val wc = remember(subjectId, dark) { WashPalette.colors(subjectId, dark) }
    Box(
        modifier.size(size).clip(RoundedCornerShape(size * 0.3f)).background(wc.bgDeep),
        contentAlignment = Alignment.Center
    ) {
        WashIllustration(subjectId, wc, Modifier.size(size * 1.0f), idle = false)
    }
}
