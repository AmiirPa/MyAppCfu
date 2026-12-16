package com.example.ui.calm.art

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Stairs
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * نشانه‌های بخش‌های درس و تمرین: آیکون‌های برداری استاندارد و واضح در قاب تُنال نرم،
 * بدون رسم Canvas سنگین یا حلقهٔ انیمیشن.
 */

enum class GlyphKind { INTRO, STEP, EXAMPLE, SUMMARY, CHECK, TRAP, MEMORY, GLOSSARY, QUIZ, FLASHCARD, ARCHIVE, DIAGNOSTIC, LAB }

private fun glyphIcon(kind: GlyphKind): ImageVector = when (kind) {
    GlyphKind.INTRO -> Icons.Outlined.Explore
    GlyphKind.STEP -> Icons.Outlined.Stairs
    GlyphKind.EXAMPLE -> Icons.Outlined.Lightbulb
    GlyphKind.SUMMARY -> Icons.Outlined.AutoAwesome
    GlyphKind.CHECK -> Icons.Outlined.CheckCircle
    GlyphKind.TRAP -> Icons.Outlined.WarningAmber
    GlyphKind.MEMORY -> Icons.Outlined.Psychology
    GlyphKind.GLOSSARY -> Icons.AutoMirrored.Outlined.MenuBook
    GlyphKind.QUIZ -> Icons.Outlined.Quiz
    GlyphKind.FLASHCARD -> Icons.Outlined.Style
    GlyphKind.ARCHIVE -> Icons.Outlined.CollectionsBookmark
    GlyphKind.DIAGNOSTIC -> Icons.Outlined.Radar
    GlyphKind.LAB -> Icons.Outlined.Science
}

@Composable
fun AnimatedGlyph(kind: GlyphKind, color: Color, modifier: Modifier = Modifier, color2: Color = MaterialTheme.colorScheme.tertiary) {
    Icon(
        imageVector = glyphIcon(kind),
        contentDescription = null,
        tint = color,
        modifier = modifier
    )
}

@Composable
fun GlyphBadge(kind: GlyphKind, color: Color, size: Dp = 26.dp, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = glyphIcon(kind),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(size * 0.56f)
        )
    }
}

@Composable
fun GlyphTile(kind: GlyphKind, color: Color, size: Dp = 48.dp, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.30f))
            .background(color.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = glyphIcon(kind),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(size * 0.52f)
        )
    }
}

fun DrawScope.drawGlyph(kind: GlyphKind, t: Float, c: Color, c2: Color) = Unit

internal fun DrawScope.drawStar(c: Offset, r: Float, color: Color) = Unit
