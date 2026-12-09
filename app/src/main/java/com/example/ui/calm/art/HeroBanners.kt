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
    if (com.example.ui.calm.ds.minimalModern()) {
        MinimalHeroSurface(
            modifier = modifier,
            onClick = onClick,
            tag = tag
        ) {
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
                color = Color.White,
                maxLines = titleMaxLines,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (footer != null) {
                Spacer(Modifier.height(16.dp))
                footer()
            }
        }
        return
    }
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

/**
 * سطح قاب بالای صفحه در ظاهر «مینیمال مدرن»: رنگ زغالیِ وارونه و تخت (روز) یا یک پله
 * روشن‌تر از زمینه با خط مویی (شب)؛ گوشهٔ ۲۰، بدون گرادیان، بافت، درخشش، ستاره یا سایه.
 * متن روی آن همیشه سفید است، پس اجزای پایین قاب (حلقه، نوار، تراشه) در هر دو تم خوانا می‌مانند.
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
    val dark = c.background.red < 0.5f
    val amoled = dark && c.background == Color.Black
    val ink = when {
        !dark -> com.example.ui.calm.ds.Minimal.heroInkLight
        amoled -> com.example.ui.calm.ds.Minimal.heroInkAmoled
        else -> com.example.ui.calm.ds.Minimal.heroInkDark
    }
    val shape = RoundedCornerShape(com.example.ui.calm.ds.Minimal.hero)
    val line = com.example.ui.calm.ds.hairline()
    var m = modifier
        .fillMaxWidth()
        .clip(shape)
        .background(ink)
        .then(
            if (dark) Modifier.border(line, Color.White.copy(alpha = 0.08f), shape) else Modifier
        )
        .let { if (tag != null) it.testTag(tag) else it }
    if (onClick != null) {
        val interaction = remember { MutableInteractionSource() }
        m = m.clickable(interactionSource = interaction, indication = androidx.compose.foundation.LocalIndication.current, onClick = onClick)
    }
    Column(m.heightIn(min = minHeight).padding(contentPadding), content = content)
}

/** برچسب کوچک بالای عنوان با یک نقطهٔ رنگی کوچک (تنها لکهٔ رنگ قاب). */
@Composable
fun MinimalEyebrow(text: String, accent: Color, modifier: Modifier = Modifier) {
    val dot = remember(accent) { lerp(accent, Color.White, 0.35f) }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(dot))
        Spacer(Modifier.width(8.dp))
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = 0.72f),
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

/** دکمهٔ گرد شیشه‌ای (بازگشت) روی قاب‌های رنگی. پیکان در RTL خودبه‌خود آینه می‌شود. */
@Composable
fun GlassIconButton(onClick: () -> Unit, description: String, modifier: Modifier = Modifier) {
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

/** حلقهٔ پیشرفت درخشان برای روی قاب‌های رنگی (سفید روی گرادیان). */
@Composable
fun HeroRing(fraction: Float, size: Dp = 64.dp, stroke: Dp = 6.dp, label: String? = null, modifier: Modifier = Modifier) {
    val reduce = com.example.ui.calm.art.reduceMotion()
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = if (reduce) tween(0) else tween(1200, easing = FastOutSlowInEasing),
        label = "heroRing"
    )
    val minimal = com.example.ui.calm.ds.minimalModern()
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = stroke.toPx()
            val d = this.size.minDimension - w
            val tl = Offset(w / 2, w / 2)
            drawArc(Color.White.copy(alpha = if (minimal) 0.14f else 0.22f), 0f, 360f, false, tl, Size(d, d), style = Stroke(w))
            if (minimal) {
                // مینیمال: قوس سفید تخت، بدون هاله و نقطهٔ درخشان
                if (animated > 0f) drawArc(Color.White, -90f, 360f * animated, false, tl, Size(d, d), style = Stroke(w, cap = StrokeCap.Round))
            } else if (animated > 0f) {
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
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = if (minimal) FontWeight.SemiBold else FontWeight.ExtraBold, color = Color.White)
        }
    }
}

/** نوار پیشرفت روی قاب رنگی. */
@Composable
fun HeroBar(fraction: Float, modifier: Modifier = Modifier) {
    val reduce = com.example.ui.calm.art.reduceMotion()
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = if (reduce) tween(0) else tween(1000, easing = FastOutSlowInEasing),
        label = "heroBar"
    )
    val minimal = com.example.ui.calm.ds.minimalModern()
    Box(
        modifier
            .fillMaxWidth()
            .height(if (minimal) 6.dp else 8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color.White.copy(alpha = if (minimal) 0.14f else 0.22f))
            .drawBehind {
                if (animated > 0f) {
                    val wpx = size.width * animated
                    // RTL: پیشرفت از راست پر می‌شود
                    val left = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl) size.width - wpx else 0f
                    if (minimal) {
                        drawRoundRect(
                            Color.White,
                            topLeft = Offset(left, 0f),
                            size = Size(wpx, size.height),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2, size.height / 2)
                        )
                        return@drawBehind
                    }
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

/** تراشهٔ شیشه‌ای کوچک روی قاب رنگی. */
@Composable
fun GlassChip(text: String, modifier: Modifier = Modifier, strong: Boolean = false) {
    if (com.example.ui.calm.ds.minimalModern()) {
        // مینیمال: کپسول تخت سفید شفاف، بدون شیشهٔ مات
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = modifier
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.12f))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        )
        return
    }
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

/** ردیف آمار شیشه‌ای (عدد بزرگ + برچسب) برای پایین قاب‌ها. */
@Composable
fun HeroStats(stats: List<Pair<String, String>>, modifier: Modifier = Modifier) {
    val minimal = com.example.ui.calm.ds.minimalModern()
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        stats.forEach { (value, label) ->
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(if (minimal) 12.dp else 16.dp))
                    .then(
                        if (minimal) Modifier.background(Color.White.copy(alpha = 0.07f))
                        else Modifier.frosted(16.dp, 0.11f)
                    )
                    .padding(horizontal = if (minimal) 12.dp else 10.dp, vertical = if (minimal) 10.dp else 8.dp)
            ) {
                Text(value, style = if (minimal) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium, fontWeight = if (minimal) FontWeight.SemiBold else FontWeight.ExtraBold, color = Color.White, maxLines = 3)
                Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f), maxLines = 1, overflow = TextOverflow.Ellipsis)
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
    val c = MaterialTheme.colorScheme
    if (c.background.red >= 0.5f) return
    // مینیمال مدرن: زمینهٔ تخت، بدون هاله و ذرات متحرک
    if (com.example.ui.calm.ds.minimalModern()) return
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

/**
 * مسیر سنگ‌چین «از صفر»: یک راه پیچان با گره‌های گام؛ گام‌های طی‌شده پر و درخشان،
 * گام بعدی با تپش نرم. حداکثر ۷ گره کشیده می‌شود (نسبتی از کل).
 */
@Composable
fun SteppingPathArt(done: Int, total: Int, accent: Color, modifier: Modifier = Modifier, onDark: Boolean = false) {
    val pulse = rememberBreath(1800, still = 0.6f)
    val track = if (onDark) Color.White.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant
    val fill = if (onDark) Color.White else accent
    val glow = if (onDark) Color(0xFFFFE6A8) else MaterialTheme.colorScheme.tertiary
    Canvas(modifier) {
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
    if (com.example.ui.calm.ds.minimalModern()) {
        // مینیمال: کارت تخت با خط مویی، یک نقطهٔ رنگی کوچک، عنوان و توضیح؛ بدون تصویر و گرادیان.
        val c = MaterialTheme.colorScheme
        com.example.ui.calm.CalmCard(
            modifier = modifier
                .heightIn(min = 120.dp)
                .let { if (tag != null) it.testTag(tag) else it },
            onClick = onClick
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(com.example.ui.calm.readableAccent(accent)))
                Spacer(Modifier.weight(1f))
                if (badge != null) com.example.ui.calm.StatusPill(badge, color = c.onSurfaceVariant, containerColor = c.surfaceContainer)
            }
            Spacer(Modifier.height(16.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = c.onSurface, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant, maxLines = 4, overflow = TextOverflow.Ellipsis)
        }
        return
    }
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
