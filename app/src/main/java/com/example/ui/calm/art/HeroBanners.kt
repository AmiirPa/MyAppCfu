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
import com.example.ui.calm.ds.expressivePress
import com.example.ui.calm.reading.ArabicAwareText as Text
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
import com.example.ui.calm.ds.minimalHeroColor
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

/** ورود فنری (مقیاس ۰٫۸۸ → ۱) برای مدال‌ها و تصاویر؛ با کاهش حرکت بی‌اثر است. */
@Composable
fun Modifier.springIn(delayMs: Int = 0): Modifier {
    val enabled = artMotionEnabled()
    val anim = remember { Animatable(if (enabled) 0f else 1f) }
    LaunchedEffect(enabled) {
        if (enabled) {
            if (delayMs > 0) kotlinx.coroutines.delay(delayMs.toLong())
            anim.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow))
        } else anim.snapTo(1f)
    }
    return this.graphicsLayer {
        val v = anim.value
        val s = 0.88f + 0.12f * v
        scaleX = s
        scaleY = s
        alpha = v.coerceIn(0f, 1f)
    }
}

/** بافت عمق: هالهٔ نور، دو موج نرم و گره‌چینی بسیار کم‌رنگ، همه سفید و شفاف. */
@Composable
fun HeroTexture(modifier: Modifier = Modifier, strong: Boolean = false) {
    val t = rememberLoop(22000, reverse = true, still = 0.5f)
    val dark = MaterialTheme.colorScheme.background.red < 0.5f
    val star = remember {
        Path().apply {
            for (k in 0 until 16) {
                val r = if (k % 2 == 0) 1f else 0.56f
                val a = k * TAU / 16f
                if (k == 0) moveTo(r * cos(a), r * sin(a)) else lineTo(r * cos(a), r * sin(a))
            }
            close()
        }
    }
    Canvas(modifier) {
        val p = t.value
        val w = size.width
        val h = size.height
        // هالهٔ نور بالای سمت پایان (سمت هنر)، نه پشت متن؛ در RTL پایان = چپ
        val gx = w * (0.85f - 0.15f * p)
        val glowC = Offset(if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl) w - gx else gx, h * 0.05f)
        drawCircle(
            Brush.radialGradient(listOf(Color.White.copy(alpha = if (strong) 0.30f else 0.22f), Color.Transparent), glowC, size.maxDimension * 0.6f),
            size.maxDimension * 0.6f, glowC
        )
        // درخشش رنگی پایین
        val low = Offset(w * (0.15f + 0.1f * p), h * 1.05f)
        drawCircle(
            Brush.radialGradient(listOf(Color(0xFFFFD27A).copy(alpha = if (dark) 0.16f else 0.20f), Color.Transparent), low, h * 0.9f),
            h * 0.9f, low
        )
        // گره‌چینی
        val cell = 64.dp.toPx()
        val line = Color.White.copy(alpha = if (strong) 0.10f else 0.07f)
        val stroke = Stroke(1.dp.toPx())
        val cols = (w / cell).toInt() + 2
        val rows = (h / (cell * 0.87f)).toInt() + 2
        for (row in 0 until rows) for (col in 0 until cols) {
            val ox = col * cell + if (row % 2 == 0) 0f else cell / 2f
            val oy = row * cell * 0.87f
            translate(ox, oy) {
                scale(cell * 0.34f, cell * 0.34f, pivot = Offset.Zero) {
                    drawPath(star, line, style = Stroke(stroke.width / (cell * 0.34f)))
                }
            }
        }
        // دو موج نرم
        for (i in 0 until 2) {
            val path = Path()
            val baseY = h * (0.78f + i * 0.1f)
            val amp = h * 0.05f
            var x = 0f
            path.moveTo(0f, baseY)
            while (x <= w + 12f) {
                path.lineTo(x, baseY + amp * sin((x / w * 1.6f + p * (1f + i * 0.6f) + i * 0.3f) * TAU))
                x += 14f
            }
            path.lineTo(w, h); path.lineTo(0f, h); path.close()
            drawPath(path, Color.White.copy(alpha = 0.05f + i * 0.02f))
        }
    }
}

/**
 * قاب بالای صفحه / کارت قهرمان (Material 3 Expressive): ظرف رنگ اصلی تُنال با گوشهٔ ۳۲، عنوان درشت و پررنگ،
 * بدون تصویر، گرادیان، بافت یا سایه. [accent] فقط یک نقطهٔ کوچک هماهنگ کنار برچسب بالایی است.
 * محتوای [footer] رنگ [com.example.ui.calm.ds.heroInk] را می‌گیرد.
 */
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
    val ink = com.example.ui.calm.ds.heroInk()
    MinimalHeroSurface(
        modifier = modifier,
        onClick = onClick,
        tag = tag
    ) {
        val heroInk = com.example.ui.calm.ds.heroInk()
        if (onBack != null) {
            GlassIconButton(onClick = onBack, description = "بازگشت")
            Spacer(Modifier.height(12.dp))
        }
        if (eyebrow != null) {
            MinimalEyebrow(eyebrow, accent)
            Spacer(Modifier.height(6.dp))
        }
        Text(
            title,
            style = if (titleLarge) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = heroInk,
            maxLines = titleMaxLines,
            overflow = TextOverflow.Ellipsis
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = heroInk.copy(alpha = 0.78f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (footer != null) {
            Spacer(Modifier.height(16.dp))
            footer()
        }
    }
    @Suppress("UNUSED_VARIABLE") val unused = listOf(ink, artSize, minHeight, artModifier, motifSubjectId, art, backdrop)
}

/**
 * سطح قاب بالای صفحه (Expressive): ظرف رنگ اصلی تُنال، گوشهٔ ۳۲؛ رنگ محتوا onPrimaryContainer
 * (از راه LocalContentColor و [com.example.ui.calm.ds.LocalHeroInk]). لمس: تغییر شکل گوشه و کوچک‌شدن فنری.
 */
@Composable
fun MinimalHeroSurface(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    minHeight: Dp = 0.dp,
    tag: String? = null,
    contentPadding: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val c = MaterialTheme.colorScheme
    val ink = c.onPrimaryContainer
    val base = modifier.fillMaxWidth().let { if (tag != null) it.testTag(tag) else it }
    val body: @Composable () -> Unit = {
        androidx.compose.runtime.CompositionLocalProvider(com.example.ui.calm.ds.LocalHeroInk provides ink) {
            Column(Modifier.heightIn(min = minHeight).padding(contentPadding), content = content)
        }
    }
    if (onClick != null) {
        val interaction = remember { MutableInteractionSource() }
        Surface(
            onClick = onClick,
            modifier = base.then(Modifier.expressivePressWrap(interaction)),
            shape = com.example.ui.calm.ds.rememberMorphShape(interaction, 32.dp, 20.dp),
            color = c.primaryContainer,
            contentColor = ink,
            interactionSource = interaction
        ) { body() }
    } else {
        Surface(modifier = base, shape = RoundedCornerShape(32.dp), color = c.primaryContainer, contentColor = ink) { body() }
    }
}

@Composable
private fun Modifier.expressivePressWrap(interaction: MutableInteractionSource): Modifier =
    this.expressivePress(interaction, 0.98f)

/** برچسب کوچک بالای عنوان با یک نقطهٔ رنگی کوچک هماهنگ‌شده. */
@Composable
fun MinimalEyebrow(text: String, accent: Color, modifier: Modifier = Modifier) {
    val ink = com.example.ui.calm.ds.heroInk()
    val dot = com.example.ui.calm.readableAccent(accent)
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(dot))
        Spacer(Modifier.width(8.dp))
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = ink.copy(alpha = 0.8f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * پردهٔ ایستای خوانایی: گرادیان تیره از لبهٔ شروع (سمت متن) تا ۷۰٪ پهنا.
 * drawWithCache ← قلم فقط با تغییر اندازه/جهت ساخته می‌شود؛ هیچ بازترکیب یا تخصیصی در هر فریم.
 */
@Composable
private fun HeroTextScrim(base: Color, modifier: Modifier) {
    val ink = remember(base) { lerp(base, Color.Black, 0.55f) }
    Box(
        modifier.drawWithCache {
            val rtl = layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl
            val w = size.width
            val brush = Brush.horizontalGradient(
                0f to ink.copy(alpha = 0.42f),
                0.45f to ink.copy(alpha = 0.30f),
                0.75f to Color.Transparent,
                startX = if (rtl) w else 0f,
                endX = if (rtl) 0f else w
            )
            onDrawBehind { drawRect(brush) }
        }
    )
}

/** نور کره‌ای مدال: برق بالای چپ، سایهٔ درونی پایین و لبهٔ نور (rim). */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.medallionLighting() {
    val r = size.minDimension / 2f
    val hl = Offset(center.x - r * 0.38f, center.y - r * 0.42f)
    drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.55f), Color.Transparent), hl, r * 0.55f), r * 0.55f, hl)
    drawCircle(
        Brush.radialGradient(listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.16f)), Offset(center.x - r * 0.2f, center.y - r * 0.25f), r * 1.25f),
        r, center
    )
    drawCircle(
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.7f), Color.Transparent, Color.White.copy(alpha = 0.25f))),
        r - 0.75f * density, center, style = Stroke(1.5f * density)
    )
}

/** مدال گرد شیشه‌ای با حلقهٔ نور و تصویر داخلش. */
@Composable
fun ArtMedallion(size: Dp, modifier: Modifier = Modifier, art: @Composable (Modifier) -> Unit) {
    val c = MaterialTheme.colorScheme
    val spin = rememberLoop(24000, still = 0.1f)
    Box(modifier.size(size).springIn(80), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.34f), Color.Transparent), center, r), r, center)
            val ringR = r * 0.94f
            drawArc(
                Brush.sweepGradient(listOf(Color.White.copy(alpha = 0.0f), Color.White.copy(alpha = 0.75f), Color.White.copy(alpha = 0.0f)), center),
                startAngle = spin.value * 360f, sweepAngle = 220f, useCenter = false,
                topLeft = Offset(center.x - ringR, center.y - ringR), size = Size(ringR * 2, ringR * 2),
                style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Box(
            Modifier
                .size(size * 0.80f)
                .floatBob(3.dp)
                .clip(CircleShape)
                .background(c.surface.copy(alpha = 0.94f))
                .drawWithContent {
                    drawContent()
                    medallionLighting()
                },
            contentAlignment = Alignment.Center
        ) {
            art(Modifier.size(size * 0.70f))
        }
    }
}

/** دکمهٔ بازگشت تُنال روی قاب. پیکان در RTL خودبه‌خود آینه می‌شود. */
@Composable
fun GlassIconButton(onClick: () -> Unit, description: String, modifier: Modifier = Modifier) {
    val ink = com.example.ui.calm.ds.heroInk()
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = ink.copy(alpha = 0.10f),
        modifier = modifier.size(48.dp).semantics { contentDescription = description }.testTag("hero_back")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = ink, modifier = Modifier.size(22.dp))
        }
    }
}

/** حلقهٔ پیشرفت موجی Expressive روی قاب (رنگ محتوای قاب). */
@Composable
fun HeroRing(fraction: Float, size: Dp = 64.dp, stroke: Dp = 6.dp, label: String? = null, modifier: Modifier = Modifier) {
    val ink = com.example.ui.calm.ds.heroInk()
    com.example.ui.calm.ds.WavyRing(
        fraction = fraction, size = size, stroke = stroke.coerceAtMost(6.dp), color = ink,
        trackColor = ink.copy(alpha = 0.16f), label = label, labelColor = ink, modifier = modifier
    )
}

/** نوار پیشرفت موجی Expressive روی قاب. */
@Composable
fun HeroBar(fraction: Float, modifier: Modifier = Modifier) {
    val ink = com.example.ui.calm.ds.heroInk()
    com.example.ui.calm.ds.WavyProgress(
        fraction = fraction, modifier = modifier, color = ink, trackColor = ink.copy(alpha = 0.16f),
        thickness = 4.dp, wavy = true, height = 10.dp
    )
}

/** تراشهٔ کوچک تُنال روی قاب. */
@Composable
fun GlassChip(text: String, modifier: Modifier = Modifier, strong: Boolean = false) {
    val ink = com.example.ui.calm.ds.heroInk()
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = ink,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .clip(CircleShape)
            .background(ink.copy(alpha = if (strong) 0.14f else 0.10f))
            .padding(horizontal = 14.dp, vertical = 6.dp)
    )
}

/** ردیف آمار (عدد درشت + برچسب) روی قاب: کاشی‌های تُنال. */
@Composable
fun HeroStats(stats: List<Pair<String, String>>, modifier: Modifier = Modifier) {
    val ink = com.example.ui.calm.ds.heroInk()
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        stats.forEach { (value, label) ->
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ink.copy(alpha = 0.08f))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ink, maxLines = 3)
                Text(label, style = MaterialTheme.typography.labelSmall, color = ink.copy(alpha = 0.78f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** لایهٔ محیطی شب — در Expressive کشیده نمی‌شود. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun NightAmbience(modifier: Modifier = Modifier) {}

/** تصویر مسیر گام‌ها — در Expressive کشیده نمی‌شود. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun SteppingPathArt(done: Int, total: Int, accent: Color, modifier: Modifier = Modifier, onDark: Boolean = false) {}

/** کاشی ورودی (Expressive): کارت تُنال با نشان آیکون/نقطه، عنوان و توضیح؛ بدون تصویر و گرادیان. */
@Composable
fun ArtTile(
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
    tag: String? = null,
    @Suppress("UNUSED_PARAMETER") art: @Composable (Modifier) -> Unit
) {
    val c = MaterialTheme.colorScheme
    com.example.ui.calm.CalmCard(
        modifier = modifier
            .heightIn(min = 120.dp)
            .let { if (tag != null) it.testTag(tag) else it },
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(com.example.ui.calm.readableAccent(accent)))
            Spacer(Modifier.weight(1f))
            if (badge != null) com.example.ui.calm.StatusPill(badge, color = c.onSurfaceVariant)
        }
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.onSurface, maxLines = 3, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant, maxLines = 4, overflow = TextOverflow.Ellipsis)
    }
}

