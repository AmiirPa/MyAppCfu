package com.example.ui.calm.art

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import com.example.ui.svgtext.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.coerceIn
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
import androidx.compose.foundation.border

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
fun Modifier.springIn(delayMs: Int = 0): Modifier = if (com.example.ui.theme.isMinimalUi()) this.springInMinimal(delayMs = delayMs) else this.springInClassic(delayMs = delayMs)

@Composable
private fun Modifier.springInClassic(delayMs: Int = 0): Modifier {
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

@Suppress("UNUSED_PARAMETER")
@Composable
private fun Modifier.springInMinimal(delayMs: Int = 0): Modifier = this

/** بافت عمق: هالهٔ نور، دو موج نرم و گره‌چینی بسیار کم‌رنگ، همه سفید و شفاف. */
@Composable
fun HeroTexture(modifier: Modifier = Modifier, strong: Boolean = false) {
    if (com.example.ui.theme.isMinimalUi()) HeroTextureMinimal(modifier = modifier, strong = strong) else HeroTextureClassic(modifier = modifier, strong = strong)
}

@Composable
private fun HeroTextureClassic(modifier: Modifier = Modifier, strong: Boolean = false) {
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
    Canvas(modifier.graphicsLayer()) {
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

@Suppress("UNUSED_PARAMETER")
@Composable
private fun HeroTextureMinimal(modifier: Modifier = Modifier, strong: Boolean = false) = Unit

/**
 * قاب قهرمانی مصوّر.
 * @param art تصویر برداری داخل مدال (اندازه را از Modifier می‌گیرد).
 * @param onBack اگر داده شود، دکمهٔ بازگشت گرد شیشه‌ای بالای قاب نشان داده می‌شود.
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
    if (com.example.ui.theme.isMinimalUi()) IllustratedHeroMinimal(title = title, accent = accent, modifier = modifier, subtitle = subtitle, eyebrow = eyebrow, onBack = onBack, onClick = onClick, artSize = artSize, minHeight = minHeight, titleLarge = titleLarge, tag = tag, titleMaxLines = titleMaxLines, artModifier = artModifier, motifSubjectId = motifSubjectId, art = art, backdrop = backdrop, footer = footer) else IllustratedHeroClassic(title = title, accent = accent, modifier = modifier, subtitle = subtitle, eyebrow = eyebrow, onBack = onBack, onClick = onClick, artSize = artSize, minHeight = minHeight, titleLarge = titleLarge, tag = tag, titleMaxLines = titleMaxLines, artModifier = artModifier, motifSubjectId = motifSubjectId, art = art, backdrop = backdrop, footer = footer)
}

@Composable
private fun IllustratedHeroClassic(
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
    val gradient = rememberHeroGradient(accent)
    val dark = MaterialTheme.colorScheme.background.red < 0.5f
    val shape = RoundedCornerShape(28.dp)
    val base = modifier
        .fillMaxWidth()
        // v7 فوق‌گرافیکی ۲: در تیره/AMOLED سایه دیده نمی‌شود؛ به‌جایش هالهٔ رنگی دور قاب.
        .darkGlow(lerp(accent, Color.White, 0.25f), dark, radius = 28.dp, spread = 12.dp)
        // v7 واقع‌گرا: سایهٔ دولایه (محیطی + تماسی) به‌جای یک سایهٔ تخت
        .layeredShadow(shape, gradient[0], elevation = 16.dp, enabled = !dark)
        .clip(shape)
        .background(Brush.linearGradient(gradient))
        .specular(28.dp, if (dark) 0.6f else 1f)
        .grain(if (dark) 0.45f else 0.6f)
        .let { m -> if (tag != null) m.testTag(tag) else m }
    val clickable = if (onClick != null) {
        val interaction = remember { MutableInteractionSource() }
        base.clickable(interactionSource = interaction, indication = androidx.compose.foundation.LocalIndication.current, onClick = onClick)
    } else base
    Box(clickable.heightIn(min = minHeight)) {
        if (backdrop != null) {
            // v8: هنر اختصاصی (مثلاً تصویر یکتای هر درس) جای بافت عمومی را می‌گیرد
            backdrop(Modifier.matchParentSize())
        } else {
            HeroTexture(Modifier.matchParentSize(), strong = dark)
            // v7 فوق‌گرافیکی ۶: نقش‌مایهٔ شناور مخصوص هر درس پشت متن
            if (motifSubjectId != null) SubjectMotifLayer(motifSubjectId, Modifier.matchParentSize())
        }
        // پردهٔ خوانایی سمت متن برای بافت/نقش‌مایهٔ عمومی (هنر اختصاصی درس پردهٔ تطبیقی خودش را دارد).
        if (backdrop == null || !illustrationsOn()) HeroTextScrim(gradient[0], Modifier.matchParentSize())
        TwinkleStars(Modifier.matchParentSize(), color = Color.White, count = if (dark) 10 else 6)
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            if (onBack != null) {
                GlassIconButton(onClick = onBack, description = "بازگشت")
                Spacer(Modifier.height(10.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    if (eyebrow != null) {
                        Text(
                            eyebrow,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.82f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                    }
                    Text(
                        title,
                        style = if (titleLarge) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = titleMaxLines,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.86f),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (art != null) {
                    Spacer(Modifier.width(12.dp))
                    ArtMedallion(size = artSize, modifier = artModifier, art = art)
                }
            }
            if (footer != null) {
                Spacer(Modifier.height(14.dp))
                footer()
            }
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
private fun IllustratedHeroMinimal(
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
    // ui-clarity: صفحهٔ داخلی (onBack) ← همان نوار بالای یکسان همهٔ صفحه‌ها (فلش بازگشت + عنوان)؛
    // عنوان یک‌بار در نوار بالا می‌آید و داخل کارت تکرار نمی‌شود. برچسب‌های تست روی همان قاب بیرونی می‌مانند.
    if (onBack != null) {
        var outer = modifier.fillMaxWidth()
        if (tag != null) outer = outer.testTag(tag)
        val hasBody = eyebrow != null || !subtitle.isNullOrBlank() || footer != null || (art != null && com.example.ui.calm.warmArtOn())
        Column(outer) {
            Box(Modifier.padding(horizontal = 0.dp)) {
                com.example.ui.calm.BackHeader(title = title, onBack = onBack)
            }
            if (hasBody) {
                IllustratedHeroMinimalBody(
                    accent = accent, subtitle = subtitle, eyebrow = eyebrow, onClick = onClick,
                    artSize = artSize, artModifier = artModifier, art = art, footer = footer
                )
            }
        }
        return
    }
    var base = modifier.fillMaxWidth()
    if (tag != null) base = base.testTag(tag)
    val showArt = art != null && com.example.ui.calm.warmArtOn()
    val carded = onClick != null || showArt
    if (carded) {
        // مینیمال گرم: قاب = کارت گرد با زمینهٔ رنگی بسیار ملایم (بدون گرادیان، شیشه یا سایهٔ بزرگ).
        base = base
            .clip(RoundedCornerShape(20.dp))
            .background(c.surface)
            .background(com.example.ui.calm.warmTint(accent, 0.55f))
        if (onClick != null) base = base.clickable(onClick = onClick)
    }
    Column(base.padding(if (carded) 20.dp else 4.dp)) {
        if (onBack != null) {
            GlassIconButton(onClick = onBack, description = "بازگشت")
            Spacer(Modifier.height(8.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                if (eyebrow != null) {
                    Text(
                        eyebrow,
                        style = MaterialTheme.typography.labelLarge,
                        color = com.example.ui.calm.warmAccent(accent),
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
            }
            if (showArt) {
                Spacer(Modifier.width(12.dp))
                // تصویر کوچک داخل کاشی گرد نرم (جای مدال شیشه‌ای کلاسیک)
                com.example.ui.calm.WarmArtTile(
                    size = (artSize * 0.66f).coerceIn(56.dp, 84.dp),
                    accent = accent,
                    corner = 20.dp,
                    modifier = artModifier
                ) { m -> art?.invoke(m) }
            }
        }
        if (footer != null) {
            Spacer(Modifier.height(16.dp))
            footer()
        }
    }
}


/** ui-clarity: بدنهٔ سرصفحهٔ مصوّر بدون عنوان (عنوان در نوار بالا آمده است). */
@Composable
private fun IllustratedHeroMinimalBody(
    accent: Color,
    subtitle: String?,
    eyebrow: String?,
    onClick: (() -> Unit)?,
    artSize: Dp,
    artModifier: Modifier,
    art: (@Composable (Modifier) -> Unit)?,
    footer: (@Composable ColumnScope.() -> Unit)?
) {
    val c = MaterialTheme.colorScheme
    val showArt = art != null && com.example.ui.calm.warmArtOn()
    var base: Modifier = Modifier
        .fillMaxWidth()
        .padding(top = 4.dp)
        .clip(RoundedCornerShape(20.dp))
        .background(c.surface)
        .background(com.example.ui.calm.warmTint(accent, 0.55f))
    if (onClick != null) base = base.clickable(onClick = onClick)
    Column(base.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                if (eyebrow != null) {
                    Text(
                        eyebrow,
                        style = MaterialTheme.typography.labelLarge,
                        color = com.example.ui.calm.warmAccent(accent),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!subtitle.isNullOrBlank()) {
                    if (eyebrow != null) Spacer(Modifier.height(4.dp))
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (showArt) {
                Spacer(Modifier.width(12.dp))
                com.example.ui.calm.WarmArtTile(
                    size = (artSize * 0.6f).coerceIn(52.dp, 72.dp),
                    accent = accent,
                    corner = 18.dp,
                    modifier = artModifier
                ) { m -> art?.invoke(m) }
            }
        }
        if (footer != null) {
            Spacer(Modifier.height(12.dp))
            footer()
        }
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
    if (com.example.ui.theme.isMinimalUi()) ArtMedallionMinimal(size = size, modifier = modifier, art = art) else ArtMedallionClassic(size = size, modifier = modifier, art = art)
}

@Composable
private fun ArtMedallionClassic(size: Dp, modifier: Modifier = Modifier, art: @Composable (Modifier) -> Unit) {
    val c = MaterialTheme.colorScheme
    val spin = rememberLoop(24000, still = 0.1f)
    Box(modifier.size(size).springIn(80), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().graphicsLayer()) {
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

@Composable
private fun ArtMedallionMinimal(size: Dp, modifier: Modifier = Modifier, art: @Composable (Modifier) -> Unit) {
    // مینیمال گرم: همان تصویر، کوچک و ایستا داخل کاشی گرد نرم (بدون حلقهٔ نور، شناوری و درخشش).
    if (!com.example.ui.calm.warmArtOn()) return
    com.example.ui.calm.WarmArtTile(
        size = (size * 0.72f).coerceIn(48.dp, 84.dp),
        accent = MaterialTheme.colorScheme.primary,
        corner = 18.dp,
        modifier = modifier
    ) { m -> art(m) }
}

/** دکمهٔ گرد شیشه‌ای (بازگشت) روی قاب‌های رنگی. پیکان در RTL خودبه‌خود آینه می‌شود. */
@Composable
fun GlassIconButton(onClick: () -> Unit, description: String, modifier: Modifier = Modifier) {
    if (com.example.ui.theme.isMinimalUi()) GlassIconButtonMinimal(onClick = onClick, description = description, modifier = modifier) else GlassIconButtonClassic(onClick = onClick, description = description, modifier = modifier)
}

@Composable
private fun GlassIconButtonClassic(onClick: () -> Unit, description: String, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.18f),
        modifier = modifier.size(40.dp).semantics { contentDescription = description }.testTag("hero_back")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun GlassIconButtonMinimal(onClick: () -> Unit, description: String, modifier: Modifier = Modifier) {
    androidx.compose.material3.IconButton(
        onClick = onClick,
        modifier = modifier.size(40.dp).semantics { contentDescription = description }.testTag("hero_back")
    ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(22.dp))
    }
}

/** حلقهٔ پیشرفت درخشان برای روی قاب‌های رنگی (سفید روی گرادیان). */
@Composable
fun HeroRing(fraction: Float, size: Dp = 64.dp, stroke: Dp = 6.dp, label: String? = null, modifier: Modifier = Modifier) {
    if (com.example.ui.theme.isMinimalUi()) HeroRingMinimal(fraction = fraction, size = size, stroke = stroke, label = label, modifier = modifier) else HeroRingClassic(fraction = fraction, size = size, stroke = stroke, label = label, modifier = modifier)
}

@Composable
private fun HeroRingClassic(fraction: Float, size: Dp = 64.dp, stroke: Dp = 6.dp, label: String? = null, modifier: Modifier = Modifier) {
    val reduce = com.example.ui.calm.art.reduceMotion()
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = if (reduce) tween(0) else tween(1200, easing = FastOutSlowInEasing),
        label = "heroRing"
    )
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = stroke.toPx()
            val d = this.size.minDimension - w
            val tl = Offset(w / 2, w / 2)
            drawArc(Color.White.copy(alpha = 0.22f), 0f, 360f, false, tl, Size(d, d), style = Stroke(w))
            if (animated > 0f) {
                // هالهٔ نرم زیر قوس
                drawArc(Color.White.copy(alpha = 0.18f), -90f, 360f * animated, false, tl, Size(d, d), style = Stroke(w * 2.2f, cap = StrokeCap.Round))
                drawArc(
                    Brush.sweepGradient(listOf(Color(0xFFFFE6A8), Color.White, Color(0xFFFFE6A8)), center),
                    -90f, 360f * animated, false, tl, Size(d, d), style = Stroke(w, cap = StrokeCap.Round)
                )
                val ang = Math.toRadians((-90f + 360f * animated).toDouble())
                val r = d / 2f
                drawCircle(Color.White, w * 0.75f, Offset(center.x + r * cos(ang).toFloat(), center.y + r * sin(ang).toFloat()))
            }
        }
        if (label != null) {
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }
    }
}

@Composable
private fun HeroRingMinimal(fraction: Float, size: Dp = 64.dp, stroke: Dp = 6.dp, label: String? = null, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val f = fraction.coerceIn(0f, 1f)
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = (stroke.toPx() * 0.8f).coerceAtLeast(3f)
            val d = this.size.minDimension - w
            val tl = Offset(w / 2, w / 2)
            drawArc(c.primary.copy(alpha = 0.14f), 0f, 360f, false, tl, Size(d, d), style = Stroke(w))
            if (f > 0f) drawArc(c.primary, -90f, 360f * f, false, tl, Size(d, d), style = Stroke(w, cap = StrokeCap.Round))
        }
        if (label != null) {
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = c.onSurface)
        }
    }
}

/** نوار پیشرفت روی قاب رنگی. */
@Composable
fun HeroBar(fraction: Float, modifier: Modifier = Modifier) {
    if (com.example.ui.theme.isMinimalUi()) HeroBarMinimal(fraction = fraction, modifier = modifier) else HeroBarClassic(fraction = fraction, modifier = modifier)
}

@Composable
private fun HeroBarClassic(fraction: Float, modifier: Modifier = Modifier) {
    val reduce = com.example.ui.calm.art.reduceMotion()
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = if (reduce) tween(0) else tween(1000, easing = FastOutSlowInEasing),
        label = "heroBar"
    )
    Box(
        modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color.White.copy(alpha = 0.22f))
            .drawBehind {
                if (animated > 0f) {
                    val wpx = size.width * animated
                    // RTL: پیشرفت از راست پر می‌شود
                    val left = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl) size.width - wpx else 0f
                    drawRoundRect(
                        Brush.horizontalGradient(listOf(Color(0xFFFFE6A8), Color.White), startX = left, endX = left + wpx),
                        topLeft = Offset(left, 0f),
                        size = Size(wpx, size.height),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2, size.height / 2)
                    )
                }
            }
    )
}

@Composable
private fun HeroBarMinimal(fraction: Float, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val f = fraction.coerceIn(0f, 1f)
    Box(
        modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(c.primary.copy(alpha = 0.14f))
            .drawBehind {
                if (f > 0f) {
                    val wpx = size.width * f
                    val left = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl) size.width - wpx else 0f
                    drawRoundRect(c.primary, topLeft = Offset(left, 0f), size = Size(wpx, size.height), cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2, size.height / 2))
                }
            }
    )
}

/** تراشهٔ شیشه‌ای کوچک روی قاب رنگی. */
@Composable
fun GlassChip(text: String, modifier: Modifier = Modifier, strong: Boolean = false) {
    if (com.example.ui.theme.isMinimalUi()) GlassChipMinimal(text = text, modifier = modifier, strong = strong) else GlassChipClassic(text = text, modifier = modifier, strong = strong)
}

@Composable
private fun GlassChipClassic(text: String, modifier: Modifier = Modifier, strong: Boolean = false) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            // پایهٔ تیرهٔ نیمه‌مات زیر شیشه: متن سفید روی هر هنر/گرادیان روشنی خوانا می‌ماند
            .background(Color.Black.copy(alpha = if (strong) 0.30f else 0.34f))
            .frosted(12.dp, if (strong) 0.16f else 0.08f)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

@Suppress("UNUSED_PARAMETER")
@Composable
private fun GlassChipMinimal(text: String, modifier: Modifier = Modifier, strong: Boolean = false) {
    // مینیمال گرم: تراشهٔ رنگی ملایم (زمینهٔ کم‌رنگ رنگ تأکیدی).
    val c = MaterialTheme.colorScheme
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (strong) FontWeight.SemiBold else FontWeight.Medium,
        color = if (strong) c.onPrimaryContainer else c.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (strong) c.primaryContainer else com.example.ui.calm.warmTint(c.primary, 0.6f))
            .padding(horizontal = 12.dp, vertical = 5.dp)
    )
}

/** ردیف آمار شیشه‌ای (عدد بزرگ + برچسب) برای پایین قاب‌ها. */
@Composable
fun HeroStats(stats: List<Pair<String, String>>, modifier: Modifier = Modifier) {
    if (com.example.ui.theme.isMinimalUi()) HeroStatsMinimal(stats = stats, modifier = modifier) else HeroStatsClassic(stats = stats, modifier = modifier)
}

@Composable
private fun HeroStatsClassic(stats: List<Pair<String, String>>, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        stats.forEach { (value, label) ->
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .frosted(16.dp, 0.11f)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 3)
                Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun HeroStatsMinimal(stats: List<Pair<String, String>>, modifier: Modifier = Modifier) {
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

/**
 * لایهٔ محیطی شب: هالهٔ رنگی بالای صفحه + ذرات نور بسیار ظریف. فقط در حالت تیره/مشکی رسم می‌شود.
 * ارزان: یک گرادیان شعاعی و ۱۸ دایرهٔ کوچک در هر فریم.
 */
@Composable
fun NightAmbience(modifier: Modifier = Modifier) {
    if (com.example.ui.theme.isMinimalUi()) NightAmbienceMinimal(modifier = modifier) else NightAmbienceClassic(modifier = modifier)
}

@Composable
private fun NightAmbienceClassic(modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    if (c.background.red >= 0.5f) return
    // perf: زمانِ با نرخ محدود (۲۴ فریم) و توقف خودکار در پس‌زمینه/صرفه‌جویی باتری،
    // به‌جای بازرسم تمام‌صفحه در هر vsync (۶۰/۱۲۰Hz) پشت همهٔ صفحه‌ها.
    val time = com.example.ui.calm.art.backgrounds.rememberBgTime(fps = 24)
    val seeds = remember {
        val rnd = java.util.Random(1406)
        List(18) { floatArrayOf(rnd.nextFloat(), rnd.nextFloat(), 0.3f + rnd.nextFloat() * 0.7f, rnd.nextFloat()) }
    }
    val glow = c.primary
    val glow2 = c.tertiary
    Canvas(modifier.graphicsLayer()) {
        val p = (time.value / 26f) % 1f
        val top = Offset(size.width * (0.7f - 0.2f * sin(p * TAU)), -size.height * 0.04f)
        drawCircle(Brush.radialGradient(listOf(glow.copy(alpha = 0.16f), Color.Transparent), top, size.maxDimension * 0.55f), size.maxDimension * 0.55f, top)
        val bottom = Offset(size.width * (0.2f + 0.1f * cos(p * TAU)), size.height * 1.02f)
        drawCircle(Brush.radialGradient(listOf(glow2.copy(alpha = 0.10f), Color.Transparent), bottom, size.maxDimension * 0.45f), size.maxDimension * 0.45f, bottom)
        seeds.forEach { s ->
            val prog = (p * s[2] * 2f + s[1]) % 1f
            val x = size.width * (s[0] + 0.02f * sin((prog + s[3]) * TAU * 2))
            val y = size.height * (1.02f - prog * 1.04f)
            val tw = 0.5f + 0.5f * sin((p * 9f + s[3]) * TAU)
            val r = (1.2f + 2.2f * s[3]) * density
            drawCircle(Color.White.copy(alpha = 0.10f + 0.22f * tw * s[2]), r, Offset(x, y))
            drawCircle(glow.copy(alpha = 0.06f * tw), r * 4f, Offset(x, y))
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
private fun NightAmbienceMinimal(modifier: Modifier = Modifier) = Unit

/**
 * مسیر سنگ‌چین «از صفر»: یک راه پیچان با گره‌های گام؛ گام‌های طی‌شده پر و درخشان،
 * گام بعدی با تپش نرم. حداکثر ۷ گره کشیده می‌شود (نسبتی از کل).
 */
@Composable
fun SteppingPathArt(done: Int, total: Int, accent: Color, modifier: Modifier = Modifier, onDark: Boolean = false) {
    if (com.example.ui.theme.isMinimalUi()) SteppingPathArtMinimal(done = done, total = total, accent = accent, modifier = modifier, onDark = onDark) else SteppingPathArtClassic(done = done, total = total, accent = accent, modifier = modifier, onDark = onDark)
}

@Composable
private fun SteppingPathArtClassic(done: Int, total: Int, accent: Color, modifier: Modifier = Modifier, onDark: Boolean = false) {
    val pulse = rememberBreath(1800, still = 0.6f)
    val track = if (onDark) Color.White.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant
    val fill = if (onDark) Color.White else accent
    val glow = if (onDark) Color(0xFFFFE6A8) else MaterialTheme.colorScheme.tertiary
    Canvas(modifier.graphicsLayer()) {
        val n = 7
        val doneNodes = if (total <= 0) 0 else ((done.toFloat() / total) * n).toInt().coerceIn(0, n)
        val pts = List(n) { i ->
            val fx = 1f - i / (n - 1f) // RTL: از راست شروع
            val fy = 0.5f + 0.32f * sin(i * 1.15f)
            Offset(size.width * (0.08f + 0.84f * fx), size.height * fy)
        }
        val path = Path().apply {
            moveTo(pts[0].x, pts[0].y)
            for (i in 1 until n) {
                val a = pts[i - 1]; val b = pts[i]
                val mx = (a.x + b.x) / 2f
                cubicTo(mx, a.y, mx, b.y, b.x, b.y)
            }
        }
        drawPath(
            path, track,
            style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(8f, 10f)))
        )
        if (doneNodes > 0) {
            val frac = (doneNodes - 1).coerceAtLeast(0) / (n - 1f)
            drawTrimmed(path, frac, fill.copy(alpha = 0.9f), 3.5.dp.toPx())
        }
        pts.forEachIndexed { i, p ->
            val r = 6.dp.toPx()
            when {
                i < doneNodes -> {
                    drawCircle(glow.copy(alpha = 0.35f), r * 1.9f, p)
                    drawCircle(fill, r, p)
                }
                i == doneNodes -> {
                    val k = pulse.value
                    drawCircle(fill.copy(alpha = 0.25f * k), r * (1.6f + 0.8f * k), p)
                    drawCircle(fill, r, p, style = Stroke(2.5.dp.toPx()))
                }
                else -> drawCircle(track, r * 0.7f, p)
            }
        }
        // پرچم مقصد
        val end = pts.last()
        val pole = 16.dp.toPx()
        drawLine(fill, Offset(end.x, end.y), Offset(end.x, end.y - pole), 2.dp.toPx(), cap = StrokeCap.Round)
        val flag = Path().apply {
            moveTo(end.x, end.y - pole)
            lineTo(end.x - 11.dp.toPx(), end.y - pole + 4.dp.toPx())
            lineTo(end.x, end.y - pole + 8.dp.toPx())
            close()
        }
        drawPath(flag, glow)
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
private fun SteppingPathArtMinimal(done: Int, total: Int, accent: Color, modifier: Modifier = Modifier, onDark: Boolean = false) {
    Box(modifier, contentAlignment = Alignment.Center) {
        HeroBar(if (total <= 0) 0f else done.toFloat() / total)
    }
}

/** کاشی مصوّر گرادیانی (برای ورودی‌های اصلی کنار هم). */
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
    if (com.example.ui.theme.isMinimalUi()) ArtTileMinimal(title = title, subtitle = subtitle, accent = accent, onClick = onClick, modifier = modifier, badge = badge, tag = tag, art = art) else ArtTileClassic(title = title, subtitle = subtitle, accent = accent, onClick = onClick, modifier = modifier, badge = badge, tag = tag, art = art)
}

@Composable
private fun ArtTileClassic(
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
    tag: String? = null,
    art: @Composable (Modifier) -> Unit
) {
    val gradient = rememberHeroGradient(accent)
    val dark = MaterialTheme.colorScheme.background.red < 0.5f
    val shape = RoundedCornerShape(26.dp)
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        shape = shape,
        color = Color.Transparent,
        interactionSource = interaction,
        modifier = modifier
            .pressDepth(interaction)
            .layeredShadow(shape, gradient[0], elevation = 10.dp, enabled = !dark)
            .darkGlow(lerp(accent, Color.White, 0.25f), dark, radius = 26.dp, spread = 8.dp)
            .let { if (tag != null) it.testTag(tag) else it }
    ) {
        Box(Modifier.background(Brush.linearGradient(gradient)).specular(26.dp).grain(0.5f).heightIn(min = 196.dp)) {
            HeroTexture(Modifier.matchParentSize())
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    ArtMedallion(size = 84.dp, art = art)
                    Spacer(Modifier.weight(1f))
                    if (badge != null) GlassChip(badge, strong = true)
                }
                Spacer(Modifier.height(12.dp))
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 3, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f), maxLines = 4, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun ArtTileMinimal(
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
    tag: String? = null,
    art: @Composable (Modifier) -> Unit
) {
    // مینیمال گرم: کارت سفید با زمینهٔ رنگی بسیار ملایم + تصویر کوچک در کاشی گرد (بدون گرادیان و سایهٔ بزرگ).
    val c = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.large
    val showArt = com.example.ui.calm.warmArtOn()
    Surface(
        onClick = onClick,
        shape = shape,
        color = c.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, c.outlineVariant),
        modifier = modifier.let { if (tag != null) it.testTag(tag) else it }
    ) {
        Column(Modifier.background(com.example.ui.calm.warmTint(accent, 0.45f)).fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                if (showArt) com.example.ui.calm.WarmArtTile(size = 56.dp, accent = accent, corner = 16.dp) { m -> art(m) }
                Spacer(Modifier.weight(1f))
                if (badge != null) GlassChip(badge)
            }
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = c.onSurface, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant, maxLines = 4, overflow = TextOverflow.Ellipsis)
        }
    }
}
