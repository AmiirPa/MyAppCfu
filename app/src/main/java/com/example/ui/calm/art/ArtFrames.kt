package com.example.ui.calm.art

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalAppThemeController

/*
 * قاب‌های مصوّر برای ابزارهای سنگین (نقشهٔ ذهنی، کدینگ، نمودار متحرک، آزمایشگاه‌ها)
 * در همان زبان تصویری قاب‌های قهرمانی: گرادیان عمیق رنگ بخش + بافت گره‌چینی + مدال نشانه.
 * محتوای سنگین فقط بعد از باز شدن ساخته می‌شود (سبک برای خواننده و کامپایلر).
 */

/** سربرگ گرادیانی کوچک با نشانهٔ متحرک داخل مدال شیشه‌ای. متن همیشه سفید روی گرادیان تیره‌شده. */
@Composable
fun ArtHeaderStrip(
    title: String,
    subtitle: String?,
    accent: Color,
    glyph: GlyphKind,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    if (com.example.ui.calm.ds.minimalModern()) {
        // مینیمال مدرن: سربرگ روی همان سطح کارت، با نقطهٔ رنگی کوچک؛ بدون گرادیان، بافت و تصویر متحرک.
        val c = MaterialTheme.colorScheme
        Row(
            modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(com.example.ui.calm.readableAccent(accent)))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = c.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (!subtitle.isNullOrBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                trailing()
            }
        }
        return
    }
    val gradient = rememberHeroGradient(accent)
    Box(modifier.fillMaxWidth().background(Brush.linearGradient(gradient)).heightIn(min = 76.dp)) {
        HeroTexture(Modifier.matchParentSize())
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.92f)),
                contentAlignment = Alignment.Center
            ) {
                AnimatedGlyph(glyph, gradient[0], Modifier.size(32.dp), color2 = lerp(accent, Color(0xFFFFB300), 0.5f))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (!subtitle.isNullOrBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.86f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                trailing()
            }
        }
    }
}

/** قاب کامل: سربرگ مصوّر + بدنهٔ روی سطح، گوشه‌های ۲۸ و هالهٔ تیره. */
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
    val minimal = com.example.ui.calm.ds.minimalModern()
    val shape = RoundedCornerShape(if (minimal) com.example.ui.calm.ds.Minimal.card else 28.dp)
    val line = com.example.ui.calm.ds.hairline()
    Column(
        modifier
            .fillMaxWidth()
            .then(if (minimal) Modifier else Modifier.darkGlow(lerp(accent, Color.White, 0.25f), dark, radius = 28.dp, spread = 8.dp))
            .clip(shape)
            .background(if (minimal) c.surface else if (dark) c.surfaceContainerHigh else c.surfaceContainerLowest)
            .then(if (minimal) Modifier.border(line, c.outlineVariant, shape) else Modifier)
            .let { if (tag != null) it.testTag(tag) else it }
    ) {
        ArtHeaderStrip(title, subtitle, accent, glyph)
        Box(Modifier.fillMaxWidth().padding(12.dp)) { content() }
    }
}

/**
 * ورودی تاشو با سربرگ مصوّر؛ محتوا فقط وقتی باز شد ساخته می‌شود.
 * با «کاهش حرکت» باز/بسته شدن بدون انیمیشن است.
 */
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
    var open by rememberSaveable(key) { mutableStateOf(false) }
    val reduce = com.example.ui.calm.art.reduceMotion()
    val turn by animateFloatAsState(if (open) 180f else 0f, if (reduce) tween(0) else tween(220), label = "artEntryChevron")
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val minimal = com.example.ui.calm.ds.minimalModern()
    val shape = RoundedCornerShape(if (minimal) com.example.ui.calm.ds.Minimal.card else 26.dp)
    val line = com.example.ui.calm.ds.hairline()
    Column(
        modifier
            .fillMaxWidth()
            .then(if (minimal) Modifier else Modifier.darkGlow(lerp(accent, Color.White, 0.25f), dark, radius = 26.dp, spread = 8.dp))
            .clip(shape)
            .background(if (minimal) c.surface else if (dark) c.surfaceContainerHigh else c.surfaceContainerLowest)
            .then(if (minimal) Modifier.border(line, c.outlineVariant, shape) else Modifier)
            .let { if (tag != null) it.testTag(tag) else it }
    ) {
        ArtHeaderStrip(
            title = title,
            subtitle = subtitle,
            accent = accent,
            glyph = glyph,
            modifier = Modifier
                .clickable(role = Role.Button) { open = !open }
                .semantics { stateDescription = if (open) "باز" else "بسته" },
            trailing = {
                Box(Modifier.size(34.dp).clip(CircleShape).background(if (minimal) c.surfaceContainer else Color.White.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = if (minimal) c.onSurfaceVariant else Color.White, modifier = Modifier.rotate(turn))
                }
            }
        )
        AnimatedVisibility(
            visible = open,
            enter = if (reduce) fadeIn(tween(0)) else fadeIn(tween(220)) + expandVertically(tween(260)),
            exit = if (reduce) fadeOut(tween(0)) else fadeOut(tween(160)) + shrinkVertically(tween(200))
        ) {
            Box(Modifier.fillMaxWidth().padding(10.dp)) { content() }
        }
    }
}
