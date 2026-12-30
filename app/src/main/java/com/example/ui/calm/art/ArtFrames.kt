package com.example.ui.calm.art

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.calm.ds.Minimal
import com.example.ui.components.m28ext.m28Card
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.readableAccent
import com.example.ui.calm.reading.ArabicAwareText as Text

/*
 * قاب‌های تمیز و یکدست برای بخش‌های بازشونده و نمایشی (بدون گرادیان، بدون بافت و بدون هاله).
 */

@Composable
fun ArtHeaderStrip(
    title: String,
    subtitle: String?,
    accent: Color,
    glyph: GlyphKind,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlyphBadge(glyph, readableAccent(accent), size = 32.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = c.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun ArtSectionFrame(
    title: String,
    subtitle: String?,
    accent: Color,
    glyph: GlyphKind,
    modifier: Modifier = Modifier,
    tag: String? = null,
    content: @Composable () -> Unit
) {
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val shape = RoundedCornerShape(Minimal.card)
    val m28 = com.example.ui.calm.LocalLookSkin.current == null && !com.example.ui.calm.flatLook()
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .let { if (tag != null) it.testTag(tag) else it }
            // «معلم ۲۸» FancyCard surface (accent wash + start bar + accent border)
            .let { if (m28) it.m28Card(accent = readableAccent(accent), shape = shape) else it },
        shape = shape,
        color = if (m28) Color.Transparent else if (dark) c.surfaceContainerLow else c.surfaceContainerLowest,
        border = if (m28) null else BorderStroke(hairline(), c.outlineVariant.copy(alpha = if (dark) 0.65f else 0.75f)),
        shadowElevation = 0.dp
    ) {
        Column(Modifier.fillMaxWidth()) {
            ArtHeaderStrip(title, subtitle, accent, glyph)
            Box(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 12.dp)) { content() }
        }
    }
}

@Composable
fun ExpandableArtEntry(
    title: String,
    subtitle: String?,
    accent: Color,
    glyph: GlyphKind,
    modifier: Modifier = Modifier,
    key: String = title,
    tag: String? = null,
    content: @Composable () -> Unit
) {
    // visual-redesign: در ظاهرهای تازه همان سطر باریک تاشو (محتوا فقط پس از لمس ساخته می‌شود)
    if (com.example.ui.calm.LocalLookSkin.current != null) {
        com.example.ui.calm.SkinFoldRow(com.example.ui.calm.SkinBlock.DIAGRAM, title, modifier, subtitle = subtitle, key = key, tag = tag) { content() }
        return
    }
    var open by rememberSaveable(key) { mutableStateOf(false) }
    val reduce = reduceMotion()
    val turn by animateFloatAsState(if (open) 180f else 0f, if (reduce) tween(0) else tween(200), label = "artEntryChevron")
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val shape = RoundedCornerShape(Minimal.card)
    val m28 = com.example.ui.calm.LocalLookSkin.current == null && !com.example.ui.calm.flatLook()
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .let { if (tag != null) it.testTag(tag) else it }
            // «معلم ۲۸» FancyCard surface (accent wash + start bar + accent border)
            .let { if (m28) it.m28Card(accent = readableAccent(accent), shape = shape) else it },
        shape = shape,
        color = if (m28) Color.Transparent else if (dark) c.surfaceContainerLow else c.surfaceContainerLowest,
        border = if (m28) null else BorderStroke(hairline(), c.outlineVariant.copy(alpha = if (dark) 0.65f else 0.75f)),
        shadowElevation = 0.dp
    ) {
        Column(Modifier.fillMaxWidth()) {
            ArtHeaderStrip(
                title = title,
                subtitle = subtitle,
                accent = accent,
                glyph = glyph,
                modifier = Modifier
                    .clickable(role = Role.Button) { open = !open }
                    .semantics { stateDescription = if (open) "باز" else "بسته" },
                trailing = {
                    Box(
                        Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(c.surfaceContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.KeyboardArrowDown,
                            contentDescription = null,
                            tint = c.onSurfaceVariant,
                            modifier = Modifier.rotate(turn)
                        )
                    }
                }
            )
            AnimatedVisibility(
                visible = open,
                enter = if (reduce) fadeIn(tween(0)) else fadeIn(tween(200)) + expandVertically(tween(220)),
                exit = if (reduce) fadeOut(tween(0)) else fadeOut(tween(150)) + shrinkVertically(tween(180))
            ) {
                Box(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 12.dp)) { content() }
            }
        }
    }
}
