package com.example.ui.calm.art

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.calm.LocalLookSkin
import com.example.ui.calm.StatusPill
import com.example.ui.calm.SubjectSvgBadge
import com.example.ui.calm.faDigits
import com.example.ui.calm.flatLook
import com.example.ui.calm.ds.Minimal
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.pressScale
import com.example.ui.calm.readableAccent
import com.example.ui.calm.reading.ArabicAwareText as Text

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope: ProvidableCompositionLocal<SharedTransitionScope?> = staticCompositionLocalOf { null }
val LocalNavAnimatedScope: ProvidableCompositionLocal<AnimatedVisibilityScope?> = staticCompositionLocalOf { null }

fun subjectArtKey(subjectId: String): String = "subject_art_$subjectId"
fun lessonArtKey(lessonId: String): String = "lesson_art_$lessonId"

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedArt(key: String): Modifier = this

fun Modifier.darkGlow(color: Color, enabled: Boolean, radius: Dp = 24.dp, spread: Dp = 10.dp): Modifier = this

@Composable
fun IllustratedSubjectCard(
    subjectId: String,
    title: String,
    caption: String,
    fraction: Float,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null
) {
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val tint = readableAccent(accent)
    val shape = RoundedCornerShape(Minimal.card)
    val skin = LocalLookSkin.current
    val flat = flatLook()
    val interaction = remember { MutableInteractionSource() }
    val borderTint = remember(c.outlineVariant, tint, dark) {
        lerp(c.outlineVariant, tint, 0.14f).copy(alpha = if (dark) 0.65f else 0.78f)
    }

    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = com.example.ui.calm.skinCardShape(shape),
        color = com.example.ui.calm.skinCardColor(if (dark) c.surfaceContainerLow else c.surfaceContainerLowest),
        border = com.example.ui.calm.skinCardBorder(BorderStroke(hairline(), borderTint)),
        shadowElevation = com.example.ui.calm.skinCardShadow(),
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interaction, 0.978f)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 84.dp)
                .then(
                    if (skin == null && !flat) Modifier.drawWithCache {
                        val cx = if (layoutDirection == LayoutDirection.Rtl) size.width * 0.92f else size.width * 0.08f
                        val r = (size.height * 1.45f).coerceAtLeast(1f)
                        val center = Offset(cx, size.height * 0.5f)
                        val brush = Brush.radialGradient(
                            colors = listOf(tint.copy(alpha = if (dark) 0.11f else 0.055f), Color.Transparent),
                            center = center,
                            radius = r
                        )
                        onDrawBehind {
                            drawCircle(brush = brush, radius = r, center = center)
                        }
                    } else Modifier
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (skin == null) {
                // «معلم ۲۸»: subject emblem (gradient tile + duotone subject icon)
                Box(Modifier.testTag("subject_cover_$subjectId")) { com.example.ui.m28.SubjectEmblem(subjectId, size = 46.dp) }
            } else SubjectSvgBadge(
                subjectId = subjectId,
                size = 46.dp,
                iconSize = 23.dp,
                modifier = Modifier.testTag("subject_cover_$subjectId")
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                if (!badge.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        badge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            MiniProgressRing(fraction = fraction, color = tint, modifier = Modifier.size(44.dp))
        }
    }
}

@Composable
fun MiniProgressRing(fraction: Float, color: Color, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    // «معلم ۲۸» ring: track = the colour at 14 %, arc = colour → secondary sweep, bold percentage in the colour.
    val track = color.copy(alpha = 0.14f)
    val f = fraction.coerceIn(0f, 1f)
    val endColor = remember(color, c.secondary) { lerp(color, c.secondary, 0.55f) }
    val colors = remember(color, endColor) { listOf(color, endColor) }
    Box(modifier, contentAlignment = Alignment.Center) {
        GradientProgressRing(fraction = f, colors = colors, track = track, stroke = 4.dp, modifier = Modifier.fillMaxSize())
        Text(
            "${faDigits((f * 100).toInt())}٪",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Black,
            color = color
        )
    }
}
