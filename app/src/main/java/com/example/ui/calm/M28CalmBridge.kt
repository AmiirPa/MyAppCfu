package com.example.ui.calm

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.calm.reading.ArabicAwareText as Text
import com.example.ui.m28.isDark

/*
 * m28 bridge (restyle «عین معلم ۲۸», batch 1): the shared calm components (CalmCard, GroupCard, SectionHeader,
 * BackHeader, ScreenTitle, SvgIconBox, SubjectSvgBadge, ThinProgress, ProgressRing …) draw themselves in the
 * «معلم ۲۸» look whenever [m28Look] is on — the default «آرام» look (no LookSkin), not «فقط متن» and not the small
 * keypad screen (CompactUi). Every LookSkin, «فقط متن» and the keypad mode keep their own drawing unchanged.
 * Signatures, test tags and texts of the calm components are untouched; only the drawing changes.
 */

/** True when the default look is drawn like «معلم ۲۸». */
@Composable
@ReadOnlyComposable
fun m28Look(): Boolean =
    LocalLookSkin.current == null && LocalAppLook.current != AppLook.TEXT_ONLY && !com.example.ui.calm.ds.CompactUi.on

/** «معلم ۲۸» FancyCard drawing for [CalmCard]: accent wash, side bar, tinted border and a soft hue shadow. */
@Composable
internal fun M28CalmCard(
    modifier: Modifier,
    onClick: (() -> Unit)?,
    tonal: Boolean,
    accent: Color?,
    contentPadding: PaddingValues,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val a = accent ?: cs.primary
    val shape = RoundedCornerShape(18.dp)
    val haptic = rememberHaptic()
    val dark = cs.isDark
    val washTop = if (tonal) 0.20f else 0.13f
    val source = remember { MutableInteractionSource() }
    val interaction = if (onClick != null) source else null
    Column(
        modifier
            .fillMaxWidth()
            .then(if (interaction != null) Modifier.minimalPress(interaction) else Modifier)
            .then(if (dark) Modifier else Modifier.shadow(3.dp, shape, ambientColor = a.copy(alpha = 0.30f), spotColor = a.copy(alpha = 0.30f)))
            .clip(shape)
            .background(cs.surfaceContainerLow)
            .drawWithCache {
                val wash = Brush.linearGradient(
                    listOf(a.copy(alpha = washTop), a.copy(alpha = 0.03f), Color.Transparent),
                    start = Offset(size.width, 0f), end = Offset(0f, size.height),
                )
                val w = 5.dp.toPx()
                val x = if (layoutDirection == LayoutDirection.Rtl) size.width - w else 0f
                val bar = Brush.verticalGradient(listOf(a, a.copy(alpha = 0.35f)))
                val barSize = Size(w, size.height)
                onDrawBehind {
                    drawRect(wash)
                    drawRect(bar, topLeft = Offset(x, 0f), size = barSize)
                }
            }
            .border(1.dp, a.copy(alpha = if (dark) 0.32f else 0.22f), shape)
            .then(
                if (interaction != null && onClick != null) Modifier.clickable(interactionSource = interaction, indication = LocalIndication.current) { haptic(); onClick() }
                else Modifier
            )
            .padding(contentPadding),
        content = content,
    )
}

/** «معلم ۲۸» SectionTitle drawing for [SectionHeader] / [SectionLabel]: a short gradient pill + bold label. */
@Composable
internal fun M28SectionHeader(title: String, modifier: Modifier, action: String?, onAction: (() -> Unit)?) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().padding(start = 20.dp, end = if (action != null) 8.dp else 20.dp, top = 16.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(width = 14.dp, height = 6.dp).clip(CircleShape).background(Brush.horizontalGradient(listOf(cs.primary, cs.secondary))))
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = cs.onSurfaceVariant,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (action != null && onAction != null) {
            TextButton(onClick = onAction, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp), modifier = Modifier.heightIn(min = 36.dp)) {
                Text(action, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}

/** «معلم ۲۸» IconBadge drawing for [SvgIconBox] / [IconBubble]: tinted container, thin tinted border, readable icon. */
@Composable
internal fun M28IconBox(icon: ImageVector, tint: Color, size: Dp, iconSize: Dp, circular: Boolean, modifier: Modifier = Modifier) {
    val bg = com.example.ui.m28.containerOf(tint)
    val fg = com.example.ui.m28.onContainerOf(tint)
    val shape = if (circular) CircleShape else RoundedCornerShape(size * 0.32f)
    Box(
        modifier.size(size).clip(shape).background(bg).border(1.dp, tint.copy(alpha = 0.28f), shape),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(iconSize)) }
}

/** «معلم ۲۸» SubjectEmblem for [SubjectSvgBadge]: the subject gradient tile with its white duotone icon. */
@Composable
internal fun M28SubjectBadge(subjectId: String, size: Dp, description: String, modifier: Modifier) {
    com.example.ui.m28.SubjectEmblem(
        id = subjectId,
        size = size,
        modifier = modifier.semantics { contentDescription = description },
    )
}

/** «معلم ۲۸» hero header for [BackHeader] / [ScreenTitle] (gradient, girih stars, accent rule). */
@Composable
internal fun M28Hero(title: String, subtitle: String?, onBack: (() -> Unit)?, trailing: (@Composable () -> Unit)?) {
    com.example.ui.m28.HeroHeader(
        title = title,
        subtitle = subtitle.orEmpty(),
        onBack = onBack,
        trailing = trailing,
    )
}

/** «معلم ۲۸» header action (subject page: «تست درس»، «فلش‌کارت» …): filled in [color] or outlined with a [color] icon. */
@Composable
internal fun M28HeaderButton(label: String, icon: ImageVector, color: Color, filled: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    if (filled) {
        androidx.compose.material3.Button(
            onClick = onClick,
            modifier = modifier,
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = color, contentColor = com.example.ui.m28.readableOn(color)),
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    } else {
        androidx.compose.material3.OutlinedButton(onClick = onClick, modifier = modifier) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, fontWeight = FontWeight.Bold, color = color, maxLines = 1)
        }
    }
}

/**
 * [com.example.ui.calm.art.IllustratedHero] with the same parameters; in the «معلم ۲۸» look it draws a full-width
 * [com.example.ui.m28.HeroHeader] instead (eyebrow + subtitle as the subtitle line, the footer inside the header,
 * the subject icon as a watermark when [motifSubjectId] is set). Other looks call the illustrated hero unchanged.
 */
@Composable
fun CalmIllustratedHero(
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
    eyebrowIcon: ImageVector? = null
) {
    if (!m28Look()) {
        com.example.ui.calm.art.IllustratedHero(
            title = title, accent = accent, modifier = modifier, subtitle = subtitle, eyebrow = eyebrow, onBack = onBack,
            onClick = onClick, artSize = artSize, minHeight = minHeight, titleLarge = titleLarge, tag = tag,
            titleMaxLines = titleMaxLines, artModifier = artModifier, motifSubjectId = motifSubjectId, art = art,
            backdrop = backdrop, footer = footer, eyebrowIcon = eyebrowIcon
        )
        return
    }
    val tint = if (motifSubjectId != null) com.example.ui.m28.subjectTones(motifSubjectId).text else readableAccent(accent)
    val line = listOfNotNull(eyebrow?.takeIf { it.isNotBlank() }, subtitle?.takeIf { it.isNotBlank() }).joinToString(" • ")
    com.example.ui.m28.HeroHeader(
        title = title,
        subtitle = line,
        modifier = Modifier
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        onBack = onBack,
        tint = tint,
        tint2 = if (motifSubjectId != null) com.example.ui.m28.subjectTones(motifSubjectId).band2 else null,
        icon = motifSubjectId?.let { com.example.ui.m28.AppIcons.subject(it) },
    ) {
        if (footer != null) {
            Spacer(Modifier.size(10.dp))
            footer()
            Spacer(Modifier.size(6.dp))
        }
    }
}
