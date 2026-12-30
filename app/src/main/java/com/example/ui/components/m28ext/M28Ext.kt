package com.example.ui.components.m28ext

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.m28.SubjectEmblem
import com.example.ui.m28.fixContrast
import com.example.ui.m28.isDark
import com.example.ui.m28.lerpColor
import com.example.ui.m28.tonesOf

/*
 * Batch-2 helpers on top of ui/m28 (the «معلم ۲۸» look) for the shared components / art / design layers.
 * Only uses public ui/m28 APIs; nothing here changes behaviour, only how a surface is drawn.
 */

/** Card radius of Moalem28 (FancyCard). */
val M28CardRadius: Dp = 18.dp

/**
 * The Moalem28 FancyCard surface as a modifier (for components that keep their own Column/Row/Surface layout):
 * a soft accent-tinted lift (light theme only), surfaceContainerLow fill, a diagonal accent wash, an optional
 * start-side accent bar and a 1dp accent border. Apply before padding.
 */
@Composable
fun Modifier.m28Card(
    accent: Color = MaterialTheme.colorScheme.primary,
    shape: Shape = RoundedCornerShape(M28CardRadius),
    bar: Boolean = true,
    lift: Boolean = true,
): Modifier {
    val cs = MaterialTheme.colorScheme
    val dark = cs.isDark
    val fill = cs.surfaceContainerLow
    return this
        .then(if (!dark && lift) Modifier.shadow(3.dp, shape, ambientColor = accent.copy(alpha = 0.30f), spotColor = accent.copy(alpha = 0.30f)) else Modifier)
        .clip(shape)
        .background(fill)
        .drawWithCache {
            val wash = Brush.linearGradient(
                listOf(accent.copy(alpha = 0.13f), accent.copy(alpha = 0.03f), Color.Transparent),
                start = Offset(size.width, 0f), end = Offset(0f, size.height),
            )
            val w = 5.dp.toPx()
            val x = if (layoutDirection == LayoutDirection.Rtl) size.width - w else 0f
            val barBrush = Brush.verticalGradient(listOf(accent, accent.copy(alpha = 0.35f)))
            onDrawBehind {
                drawRect(wash)
                if (bar) drawRect(barBrush, topLeft = Offset(x, 0f), size = Size(w, size.height))
            }
        }
        .border(1.dp, accent.copy(alpha = 0.22f), shape)
}

/** A tinted soft surface (Moalem28 chip / stat look): accent-tinted container + accent border. */
@Composable
fun Modifier.m28Soft(accent: Color, shape: Shape = RoundedCornerShape(14.dp), strength: Float = 1f): Modifier {
    val cs = MaterialTheme.colorScheme
    val bg = lerpColor(cs.surfaceContainerLow, accent, (if (cs.isDark) 0.16f else 0.08f) * strength)
    return this.clip(shape).background(bg).border(1.dp, accent.copy(alpha = 0.30f), shape)
}

/** Readable accent text on the current surface (≥4.5:1). */
@Composable
fun m28Readable(accent: Color): Color = fixContrast(accent, MaterialTheme.colorScheme.surfaceContainerLow, 4.5f)

/**
 * Moalem28 lesson callout header (gradient icon emblem + heading in the callout colour + small tag), drawn as a
 * standalone rounded band. [boxed] = a body box follows (only the top corners are rounded).
 */
@Composable
fun M28CalloutHeader(
    title: String,
    icon: ImageVector,
    base: Color,
    modifier: Modifier = Modifier,
    tag: String? = null,
    boxed: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    val cs = MaterialTheme.colorScheme
    val t = tonesOf(base)
    val r = M28CardRadius
    val shape = if (boxed) RoundedCornerShape(topStart = r, topEnd = r) else RoundedCornerShape(r)
    val headBg = lerpColor(cs.background, t.text, if (cs.isDark) 0.20f else 0.12f)
    val headFg = fixContrast(t.text, headBg, 4.5f)
    Row(
        modifier.fillMaxWidth().clip(shape).background(headBg).padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SubjectEmblem(icon, t, 36.dp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = headFg, maxLines = 3, overflow = TextOverflow.Ellipsis)
            if (!tag.isNullOrBlank()) Text(tag, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = cs.onSurfaceVariant, maxLines = 1)
        }
        if (trailing != null) { Spacer(Modifier.width(8.dp)); trailing() }
    }
}

/**
 * A whole Moalem28 callout box (non-lazy): [M28CalloutHeader] on top, then a lightly tinted body with a solid
 * stripe on the start side and rounded bottom corners.
 */
@Composable
fun M28Callout(
    title: String,
    icon: ImageVector,
    base: Color,
    modifier: Modifier = Modifier,
    tag: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val t = tonesOf(base)
    val r = M28CardRadius
    val bodyShape = RoundedCornerShape(bottomStart = r, bottomEnd = r)
    val tint = t.text.copy(alpha = if (cs.isDark) 0.10f else 0.06f)
    val stripe = t.text
    Column(modifier.fillMaxWidth()) {
        M28CalloutHeader(title, icon, base, tag = tag, boxed = true, trailing = trailing)
        Column(
            Modifier.fillMaxWidth().clip(bodyShape).background(tint)
                .drawWithCache {
                    val w = 4.dp.toPx()
                    val x = if (layoutDirection == LayoutDirection.Rtl) size.width - w else 0f
                    onDrawBehind { drawRect(stripe, topLeft = Offset(x, 0f), size = Size(w, size.height)) }
                }
                .padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 12.dp),
            content = content,
        )
    }
}

/** Moalem28 callout hues (same bases as ui/m28 LessonCallout), for components that pick their own kind. */
object M28Hues {
    val Blue = Color(0xFF1565C0)
    val Amber = Color(0xFFB45F00)
    val Red = Color(0xFFC62828)
    val Green = Color(0xFF2E7D32)
    val Purple = Color(0xFF6A1B9A)
    val Teal = Color(0xFF00796B)
    val Gold = Color(0xFF8D6E00)
}

/**
 * Moalem28 «RichCodeCard» frame: a gradient header band in the accent (white translucent icon disc + white title,
 * optional kind label), then the body on surfaceContainerLow; 22dp corners, 1.5dp accent border.
 */
@Composable
fun M28CodeCard(
    title: String,
    accent: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector = com.example.ui.m28.AppIcons.TabCodes,
    kind: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val t = tonesOf(accent)
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier.fillMaxWidth().clip(shape).background(cs.surfaceContainerLow).border(1.5.dp, t.text.copy(alpha = 0.45f), shape),
    ) {
        Row(
            Modifier.fillMaxWidth()
                .background(Brush.linearGradient(listOf(t.band, t.band2)))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            androidx.compose.foundation.layout.Box(
                Modifier.size(38.dp).clip(androidx.compose.foundation.shape.CircleShape)
                    .background(Color.White.copy(alpha = 0.28f))
                    .border(2.dp, Color.White.copy(alpha = 0.55f), androidx.compose.foundation.shape.CircleShape),
                contentAlignment = Alignment.Center,
            ) { androidx.compose.material3.Icon(icon, null, tint = t.onBand, modifier = Modifier.size(22.dp)) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = t.onBand, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                if (!kind.isNullOrBlank()) {
                    Text(
                        kind, color = t.onBand, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp).clip(androidx.compose.foundation.shape.CircleShape)
                            .background(t.onBand.copy(alpha = 0.16f)).padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
        }
        Column(Modifier.fillMaxWidth().padding(14.dp), content = content)
    }
}

