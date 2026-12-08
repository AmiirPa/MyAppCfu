package com.example.ui.calm.art

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalAppThemeController
import kotlin.math.cos
import kotlin.math.sin

/*
 * ─────────────────────────────────────────────────────────────────────────────
 *  قاب‌های قهرمانی مصوّر (v7 «فوق‌گرافیکی»)
 * ─────────────────────────────────────────────────────────────────────────────
 *  یک زبان تصویری مشترک برای سرصفحهٔ همهٔ بخش‌های اصلی:
 *   • گرادیان عمیق از رنگ همان بخش + هالهٔ نور + الگوی گره‌چینی بسیار کم‌رنگ (عمق و بافت)
 *   • مدال تصویر برداری متحرک (هر درس/بخش تصویر خودش) با ورود فنری
 *   • ستاره‌های چشمک‌زن ظریف (در حالت شب پررنگ‌تر)
 *  مقدار حلقه‌های انیمیشن فقط در مرحلهٔ رسم خوانده می‌شود (بدون بازترکیب در هر فریم).
 *  با «کاهش حرکت» همه‌چیز در یک حالت زیبای ایستا می‌ماند.
 */

/** دو رنگ گرادیان قاب از رنگ پایهٔ بخش؛ همیشه آن‌قدر تیره که متن سفید خوانا بماند. */
@Composable
fun rememberHeroGradient(accent: Color): List<Color> {
    val dark = MaterialTheme.colorScheme.background.red < 0.5f
    return remember(accent, dark) {
        val lum = accent.luminance()
        val k = (0.18f + (lum - 0.30f).coerceAtLeast(0f) * 0.9f + if (dark) 0.18f else 0f).coerceAtMost(0.62f)
        val start = lerp(accent, Color.Black, k)
        val end = lerp(lerp(accent, Color(0xFF241B4D), 0.45f), Color.Black, (k + 0.08f).coerceAtMost(0.7f))
        listOf(start, end)
    }
}

/** minimal-ui: ورود فنری حذف شد؛ عناصر بی‌حرکت ظاهر می‌شوند. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun Modifier.springIn(delayMs: Int = 0): Modifier = this

/** minimal-ui: بافت تزئینی قاب‌ها حذف شد (هیچ چیزی رسم نمی‌شود). */
@Suppress("UNUSED_PARAMETER")
@Composable
fun HeroTexture(modifier: Modifier = Modifier, strong: Boolean = false) = Unit

/**
 * سرصفحهٔ ساده (minimal-ui): بدون گرادیان، تصویر، بافت یا سایه.
 * متن روی خود زمینهٔ صفحه با رنگ‌های تم؛ اگر [onClick] داده شود، یک کارت تخت با خط مویی است.
 * پارامترهای تصویری ([art]، [backdrop]، [motifSubjectId]، [accent]) برای سازگاری پذیرفته می‌شوند و نادیده می‌مانند.
 */
@Suppress("UNUSED_PARAMETER")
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
    minHeight: Dp = 168.dp,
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
    val shape = MaterialTheme.shapes.medium
    var base = modifier.fillMaxWidth()
    if (tag != null) base = base.testTag(tag)
    if (onClick != null) {
        base = base
            .clip(shape)
            .background(c.surface)
            .border(androidx.compose.foundation.BorderStroke(1.dp, c.outlineVariant), shape)
            .clickable(onClick = onClick)
    }
    Column(base.padding(if (onClick != null) 20.dp else 4.dp)) {
        if (onBack != null) {
            GlassIconButton(onClick = onBack, description = "بازگشت")
            Spacer(Modifier.height(8.dp))
        }
        if (eyebrow != null) {
            Text(
                eyebrow,
                style = MaterialTheme.typography.labelLarge,
                color = c.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
        }
        Text(
            title,
            style = if (titleLarge) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = c.onBackground,
            maxLines = titleMaxLines,
            overflow = TextOverflow.Ellipsis
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = c.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (footer != null) {
            Spacer(Modifier.height(16.dp))
            footer()
        }
    }
}

/** minimal-ui: مدال تصویر حذف شد؛ چیزی رسم نمی‌شود. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun ArtMedallion(size: Dp, modifier: Modifier = Modifier, art: @Composable (Modifier) -> Unit) = Unit

/** دکمهٔ بازگشت ساده (پیکان خطی). پیکان در RTL خودبه‌خود آینه می‌شود. */
@Composable
fun GlassIconButton(onClick: () -> Unit, description: String, modifier: Modifier = Modifier) {
    androidx.compose.material3.IconButton(
        onClick = onClick,
        modifier = modifier.size(40.dp).semantics { contentDescription = description }.testTag("hero_back")
    ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(22.dp))
    }
}

/** حلقهٔ پیشرفت ساده و تک‌رنگ. */
@Composable
fun HeroRing(fraction: Float, size: Dp = 64.dp, stroke: Dp = 6.dp, label: String? = null, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val f = fraction.coerceIn(0f, 1f)
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = (stroke.toPx() * 0.6f).coerceAtLeast(2f)
            val d = this.size.minDimension - w
            val tl = Offset(w / 2, w / 2)
            drawArc(c.outlineVariant, 0f, 360f, false, tl, Size(d, d), style = Stroke(w))
            if (f > 0f) drawArc(c.primary, -90f, 360f * f, false, tl, Size(d, d), style = Stroke(w, cap = StrokeCap.Round))
        }
        if (label != null) {
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = c.onSurface)
        }
    }
}

/** نوار پیشرفت تخت و تک‌رنگ. */
@Composable
fun HeroBar(fraction: Float, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val f = fraction.coerceIn(0f, 1f)
    Box(
        modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(c.surfaceVariant)
            .drawBehind {
                if (f > 0f) {
                    val wpx = size.width * f
                    val left = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl) size.width - wpx else 0f
                    drawRect(c.primary, topLeft = Offset(left, 0f), size = Size(wpx, size.height))
                }
            }
    )
}

/** برچسب کوچک خطی (بدون شیشه و رنگ). */
@Suppress("UNUSED_PARAMETER")
@Composable
fun GlassChip(text: String, modifier: Modifier = Modifier, strong: Boolean = false) {
    val c = MaterialTheme.colorScheme
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Medium,
        color = c.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .border(androidx.compose.foundation.BorderStroke(1.dp, c.outlineVariant), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

/** ردیف آمار ساده (عدد + برچسب). */
@Composable
fun HeroStats(stats: List<Pair<String, String>>, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        stats.forEach { (value, label) ->
            Column(Modifier.weight(1f)) {
                Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = c.onSurface, maxLines = 3)
                Text(label, style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** minimal-ui: لایهٔ محیطی شب حذف شد. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun NightAmbience(modifier: Modifier = Modifier) = Unit

/** پیشرفت گام‌ها به‌صورت یک نوار ساده (minimal-ui؛ مسیر سنگ‌چین تزئینی حذف شد). */
@Suppress("UNUSED_PARAMETER")
@Composable
fun SteppingPathArt(done: Int, total: Int, accent: Color, modifier: Modifier = Modifier, onDark: Boolean = false) {
    Box(modifier, contentAlignment = Alignment.Center) {
        HeroBar(if (total <= 0) 0f else done.toFloat() / total)
    }
}

/** کاشی ورودی ساده: سطح تخت با خط مویی، عنوان و توضیح (بدون تصویر و گرادیان). */
@Suppress("UNUSED_PARAMETER")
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
    val shape = MaterialTheme.shapes.medium
    Surface(
        onClick = onClick,
        shape = shape,
        color = c.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, c.outlineVariant),
        modifier = modifier.let { if (tag != null) it.testTag(tag) else it }
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            if (badge != null) {
                GlassChip(badge)
                Spacer(Modifier.height(10.dp))
            }
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = c.onSurface, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant, maxLines = 4, overflow = TextOverflow.Ellipsis)
        }
    }
}
