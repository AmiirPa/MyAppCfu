package com.example.ui.components

import com.example.ui.calm.atLeast14
import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.figures.LessonFigure
import com.example.data.figures.MiniSvg
import com.example.data.figures.SvgMotion
import com.example.ui.theme.LocalAppThemeController

/** رنگ‌های نشانه‌ای شکل‌ها (accent/ink/muted/...) تا شکل در حالت روشن و تیره درست دیده شود. */
data class FigurePalette(
    val accent: Color,
    val ink: Color,
    val muted: Color,
    val soft: Color,
    val surface: Color,
    val onAccent: Color,
    val good: Color,
    val bad: Color,
    val warn: Color,
    val info: Color
)

@Composable
fun rememberFigurePalette(): FigurePalette {
    val cs = MaterialTheme.colorScheme
    return remember(cs) {
        val dark = cs.surface.luminanceApprox() < 0.5f
        FigurePalette(
            accent = cs.primary,
            ink = cs.onSurface,
            muted = cs.onSurfaceVariant,
            soft = cs.primary.copy(alpha = 0.14f),
            surface = cs.surfaceVariant,
            onAccent = cs.onPrimary,
            good = if (dark) Color(0xFF6EE7B7) else Color(0xFF047857),
            bad = if (dark) Color(0xFFFCA5A5) else Color(0xFFB91C1C),
            warn = if (dark) Color(0xFFFCD34D) else Color(0xFFB45309),
            info = if (dark) Color(0xFF93C5FD) else Color(0xFF1D4ED8)
        )
    }
}

private fun Color.luminanceApprox(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue

/**
 * کارت کامل یک شکل درس: عنوان، شکل، توضیح و منبع.
 * v7 گرافیکی: قاب گرد با حاشیهٔ گرادیانی رنگ تأکید، سربرگ با نشان «شکل»، بوم داخلی با شبکهٔ نقطه‌ای ملایم
 * و ورود نرم (محو + بزرگ شدن) هنگام ظاهر شدن؛ با «کاهش حرکت» بی‌حرکت.
 */
@Composable
fun LessonFigureCard(figure: LessonFigure, modifier: Modifier = Modifier) {
    // «فونت شکل‌ها و نمودارها» (تنظیمات)
    com.example.ui.calm.reading.ProvideFigureFont { LessonFigureCardFigureBody(figure = figure, modifier = modifier) }
}

@Composable
private fun LessonFigureCardFigureBody(figure: LessonFigure, modifier: Modifier = Modifier) {
    val doc = remember(figure.svg) { runCatching { MiniSvg.parse(figure.svg) }.getOrNull() }
    val cs = MaterialTheme.colorScheme
    val dark = cs.surface.luminanceApprox() < 0.5f
    val accent = cs.primary
    val accent2 = cs.tertiary
    val reduce = com.example.ui.calm.art.reduceMotion()
    val enter = remember(figure.svg) { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(figure.svg, reduce) {
        if (reduce) enter.snapTo(1f) else enter.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
    }
    val outer = RoundedCornerShape(22.dp)
    val inner = RoundedCornerShape(16.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                val v = enter.value
                alpha = v
                val sc = 0.94f + 0.06f * v
                scaleX = sc; scaleY = sc
                translationY = (1f - v) * 12.dp.toPx()
            }
            .border(
                1.dp,
                cs.outlineVariant.copy(alpha = if (dark) 0.7f else 0.85f),
                outer
            ),
        shape = outer,
        color = if (dark) cs.surfaceContainerHigh else cs.surfaceContainerLowest
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (figure.title.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FigureBadge(accent, accent2)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        figure.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(inner)
                    .background(if (dark) cs.surfaceContainer else cs.surfaceContainerLow)
                    .drawBehind {
                        // شبکهٔ نقطه‌ای کاغذ شطرنجی
                        val step = 16.dp.toPx()
                        val r = 0.9.dp.toPx()
                        val dot = accent.copy(alpha = if (dark) 0.16f else 0.12f)
                        var y = step / 2f
                        while (y < size.height) {
                            var x = step / 2f
                            while (x < size.width) {
                                drawCircle(dot, r, Offset(x, y))
                                x += step
                            }
                            y += step
                        }
                    }
                    .border(1.dp, accent.copy(alpha = if (dark) 0.25f else 0.16f), inner)
                    .padding(10.dp)
            ) {
                if (doc != null) {
                    LessonFigureContent(figure, doc)
                } else {
                    Text("این شکل قابل نمایش نیست.", style = MaterialTheme.typography.bodySmall, color = cs.error)
                }
            }
            if (figure.caption.isNotBlank()) {
                Text(figure.caption, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
            }
            if (figure.source.isNotBlank()) {
                Text("منبع: ${figure.source}", style = MaterialTheme.typography.bodyMedium.atLeast14(), color = cs.onSurfaceVariant.copy(alpha = 0.8f))
            }
        }
    }
}

/**
 * محتوای شکل: جدول‌های SVG («جدول …») به جدول بومی خوانا تبدیل می‌شوند (شکل اصلی یک لمس دورتر)،
 * جدول ۱۴ صیغه با «نمای نموداری» آدمک‌دار (پیش‌فرض) و «جدول»؛ بقیه با [ReadableMiniSvg].
 */
@Composable
private fun LessonFigureContent(figure: LessonFigure, doc: MiniSvg.Doc) {
    val table = remember(doc, figure.title) { com.example.data.figures.SvgTables.extractFor(figure.title, doc) }
    val sigha = remember(table) { table?.let { com.example.ui.learn.SighaPictures.from(it) } }
    when {
        sigha != null && table != null -> com.example.ui.learn.SighaFigureSwitcher(sigha, table) { ReadableMiniSvg(doc, Modifier.fillMaxWidth()) }
        table != null -> com.example.ui.learn.FigureTableSwitcher(table) { ReadableMiniSvg(doc, Modifier.fillMaxWidth()) }
        else -> ReadableMiniSvg(doc, Modifier.fillMaxWidth())
    }
}

/** نشان کوچک «شکل»: کاشی تخت با مثلث، دایره و مربع. */
@Composable
private fun FigureBadge(a: Color, b: Color) {
    Canvas(
        Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(a)
    ) {
        val w = size.width
        val white = Color.White.copy(alpha = 0.95f)
        drawCircle(white, w * 0.15f, Offset(w * 0.68f, w * 0.32f))
        val tri = Path().apply {
            moveTo(w * 0.22f, w * 0.78f); lineTo(w * 0.42f, w * 0.40f); lineTo(w * 0.62f, w * 0.78f); close()
        }
        drawPath(tri, white)
        drawRect(white.copy(alpha = 0.75f), topLeft = Offset(w * 0.56f, w * 0.56f), size = androidx.compose.ui.geometry.Size(w * 0.24f, w * 0.24f))
    }
}

/**
 * نمایشگر مستقیم یک SVG متحرک (MiniSvg) داخل کارت‌های تعاملی و راهنماهای تصویری درس.
 */
@Composable
fun InlineAnimatedSvgDiagram(
    svg: String,
    modifier: Modifier = Modifier
) {
    // «فونت شکل‌ها و نمودارها» (تنظیمات)
    com.example.ui.calm.reading.ProvideFigureFont { InlineAnimatedSvgDiagramFigureBody(svg = svg, modifier = modifier) }
}

@Composable
private fun InlineAnimatedSvgDiagramFigureBody(
    svg: String,
    modifier: Modifier = Modifier
) {
    val doc = remember(svg) { runCatching { MiniSvg.parse(svg) }.getOrNull() }
    val cs = MaterialTheme.colorScheme
    if (doc != null) {
        ReadableMiniSvg(doc = doc, modifier = modifier.fillMaxWidth())
    } else {
        Text(
            text = "نمودار قابل نمایش نیست.",
            style = MaterialTheme.typography.bodySmall,
            color = cs.error,
            modifier = modifier
        )
    }
}

/**
 * کارت زیبای SVG متحرک با قاب گرادیانی، بوم شطرنجی نقطه‌ای و برچسب بخش برای استفاده درون‌خطی در تب‌ها و جدول‌ها.
 */
@Composable
fun InlineAnimatedSvgDiagramCard(
    title: String,
    subtitle: String = "",
    svg: String,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    // «فونت شکل‌ها و نمودارها» (تنظیمات)
    com.example.ui.calm.reading.ProvideFigureFont { InlineAnimatedSvgDiagramCardFigureBody(title = title, subtitle = subtitle, svg = svg, accentColor = accentColor, modifier = modifier) }
}

@Composable
private fun InlineAnimatedSvgDiagramCardFigureBody(
    title: String,
    subtitle: String = "",
    svg: String,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val dark = cs.surface.luminanceApprox() < 0.5f
    val doc = remember(svg) { runCatching { MiniSvg.parse(svg) }.getOrNull() }
    val outer = RoundedCornerShape(16.dp)
    val inner = RoundedCornerShape(12.dp)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(
                1.dp,
                cs.outlineVariant.copy(alpha = if (dark) 0.7f else 0.85f),
                outer
            ),
        shape = outer,
        color = if (dark) cs.surfaceContainerHigh else cs.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (title.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FigureBadge(accentColor, cs.tertiary)
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor
                        )
                        if (subtitle.isNotBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(inner)
                    .background(if (dark) cs.surfaceContainer else cs.surfaceContainerLow)
                    .drawBehind {
                        val step = 16.dp.toPx()
                        val r = 0.85.dp.toPx()
                        val dot = accentColor.copy(alpha = if (dark) 0.16f else 0.11f)
                        var y = step / 2f
                        while (y < size.height) {
                            var x = step / 2f
                            while (x < size.width) {
                                drawCircle(dot, r, Offset(x, y))
                                x += step
                            }
                            y += step
                        }
                    }
                    .border(0.9.dp, accentColor.copy(alpha = if (dark) 0.28f else 0.18f), inner)
                    .padding(8.dp)
            ) {
                if (doc != null) {
                    ReadableMiniSvg(doc = doc, modifier = Modifier.fillMaxWidth())
                } else {
                    Text(
                        text = "نمودار قابل نمایش نیست.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.error
                    )
                }
            }
        }
    }
}

/**
 * رسم یک سند MiniSvg با Compose Canvas.
 * هیچ حلقهٔ بی‌پایانی خودبه‌خود پخش نمی‌شود (SvgMotion): انیمیشن یک‌باره فقط یک بار هنگام باز شدن
 * (در «کاهش حرکت» حالت پایانی)؛ نشانگرِ جابه‌جاشونده فقط با لمس کاربر یک قدم جلو می‌رود.
 * [interactive]=false (مثلاً وقتی لمس کارت، نمای تمام‌صفحه را باز می‌کند): بدون قدم لمسی.
 */
@Composable
fun MiniSvgImage(doc: MiniSvg.Doc, modifier: Modifier = Modifier, interactive: Boolean = true) {
    val palette = rememberFigurePalette()
    val measurer = rememberTextMeasurer()
    // برچسب‌های SVG با قلم کارت (تنظیمات › «فونت شکل‌ها و نمودارها»؛ پیش‌فرض همان قلم برنامه)
    val textFamily = MaterialTheme.typography.bodyMedium.fontFamily
    val density = LocalDensity.current
    val reduceMotion = com.example.ui.calm.art.reduceMotion()
    val finiteEnd = remember(doc) { SvgMotion.finiteEndSec(doc.root) }
    val steppable = remember(doc) { SvgMotion.countPositionalLoops(doc.root) > 0 }
    var timeSec by remember(doc) { mutableFloatStateOf(0f) }
    var step by remember(doc) { androidx.compose.runtime.mutableIntStateOf(-1) }
    // perf: شکل متحرک فقط وقتی صفحه‌اش دیده می‌شود جلو می‌رود (تب کناری صفحه‌گردان متوقف است).
    val motionActive = com.example.ui.calm.art.LocalArtMotionActive.current
    if (finiteEnd > 0f && !reduceMotion && motionActive) {
        LaunchedEffect(doc) {
            // فقط یک بار: تا پایان آخرین انیمیشن یک‌باره، سپس ساعت می‌ایستد
            val start = withFrameNanos { it }
            while (timeSec <= finiteEnd) {
                withFrameNanos { now -> timeSec = (now - start) / 1_000_000_000f }
            }
            timeSec = Float.POSITIVE_INFINITY
        }
    }
    val pathCache = remember(doc) { HashMap<String, Path>() }
    val tapMod = if (interactive && steppable) {
        Modifier
            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClickLabel = "قدم بعد نشانگر") { step += 1 }
            .semantics { stateDescription = "قدم نشانگر: ${if (step < 0) 0 else step + 1}" }
    } else Modifier
    Column(modifier) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(doc.width / doc.height).then(tapMod)) {
            val t = if (finiteEnd <= 0f || reduceMotion || !motionActive) Float.POSITIVE_INFINITY else timeSec
            val s = size.width / doc.width
            withTransform({
                scale(s, s, pivot = Offset.Zero)
                translate(-doc.minX, -doc.minY)
            }) {
                val ctx = RenderCtx(palette, measurer, density, Clk(t, if (interactive) step else -1), pathCache, textFamily)
                drawChildren(doc.root, ctx, Inherited())
            }
        }
        if (interactive && steppable) {
            Text(
                if (step < 0) "روی شکل بزن تا نشانگر قدم‌به‌قدم جلو برود." else "برای قدم بعد دوباره روی شکل بزن.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

/**
 * شکل SVG با نوشته‌های خوانا: وقتی در عرض کارت بیشتر نوشته‌ها از ۱۴sp ریزترند، شکل به اندازه‌ای بزرگ کشیده
 * می‌شود که خوانا باشد (حداکثر ۲٫۲ برابر) و افقی پیمایش می‌شود؛ «کل شکل» همان نمای جا در صفحه است.
 */
@Composable
fun ReadableMiniSvg(doc: MiniSvg.Doc, modifier: Modifier = Modifier, interactive: Boolean = true) {
    val reading = remember(doc) { SvgMotion.readingFontSize(doc.root) }
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    androidx.compose.foundation.layout.BoxWithConstraints(modifier.fillMaxWidth()) {
        val avail = maxWidth
        val need = if (reading == null || reading <= 0f) avail else (14f * fontScale * doc.width / reading).dp
        val zoomable = need > avail + 4.dp
        var fit by remember(doc) { androidx.compose.runtime.mutableStateOf(false) }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (zoomable) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    FigureModeChip("نوشته‌های خوانا", selected = !fit) { fit = false }
                    FigureModeChip("کل شکل", selected = fit) { fit = true }
                }
            }
            if (zoomable && !fit) {
                val w = if (need < avail * 2.2f) need else avail * 2.2f
                Box(Modifier.fillMaxWidth().horizontalScroll(androidx.compose.foundation.rememberScrollState())) {
                    MiniSvgImage(doc, Modifier.width(w), interactive)
                }
                Text(
                    "شکل بزرگ‌تر شده تا نوشته‌ها خوانا باشند؛ برای دیدن بقیه، آن را به چپ و راست بکش.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                MiniSvgImage(doc, Modifier.fillMaxWidth(), interactive)
            }
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
internal fun FigureModeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    androidx.compose.material3.FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp)) },
        modifier = Modifier.heightIn(min = 44.dp)
    )
}

private class RenderCtx(
    val palette: FigurePalette,
    val measurer: TextMeasurer,
    val density: Density,
    val clk: Clk,
    val pathCache: HashMap<String, Path>,
    val fontFamily: androidx.compose.ui.text.font.FontFamily? = null
)

private data class Inherited(
    val fill: String = "ink",
    val stroke: String = "none",
    val strokeWidth: Float = 1f,
    val opacity: Float = 1f,
    val fillOpacity: Float = 1f,
    val strokeOpacity: Float = 1f,
    val fontSize: Float = 16f,
    val fontWeight: String = "normal",
    val textAnchor: String = "start",
    val dash: String? = null,
    val linecap: String = "butt",
    val linejoin: String = "miter"
)

private fun DrawScope.drawChildren(n: MiniSvg.Node, ctx: RenderCtx, inh: Inherited) {
    for (c in n.children) drawNode(c, ctx, inh)
}

/** مقدار لحظه‌ای یک ویژگی با درنظرگرفتن <animate>های فرزند. */
private fun animatedValue(n: MiniSvg.Node, name: String, base: Float, clk: Clk): Float {
    var v = base
    for (a in n.children) {
        if (a.tag != "animate" || a.attr("attributeName") != name) continue
        val values = a.attr("values")?.split(';')?.mapNotNull { MiniSvg.parseLength(it) }
            ?: listOfNotNull(a.attr("from")?.let { MiniSvg.parseLength(it) }, a.attr("to")?.let { MiniSvg.parseLength(it) })
        if (values.isEmpty()) continue
        // حلقه‌ها هرگز خودبه‌خود نمی‌چرخند: جابه‌جایی فقط با لمس، بقیه روی کامل‌ترین حالت (SvgMotion)
        v = if (SvgMotion.isLoop(a)) SvgMotion.loopValue(name, values, clk.step) else sample(values, a, clk.t, base)
    }
    return v
}

/** ساعت رسم: زمان انیمیشن‌های یک‌باره و قدمِ لمسیِ حلقه‌ها (‎-1 = هنوز لمس نشده). */
private class Clk(val t: Float, val step: Int)

/** زمان‌بندی SMIL: begin، dur، repeatCount (indefinite یا عدد)، fill=freeze. */
private fun progress(a: MiniSvg.Node, t: Float): Float? {
    val begin = MiniSvg.parseDurationSec(a.attr("begin") ?: "0")
    val dur = MiniSvg.parseDurationSec(a.attr("dur")).coerceAtLeast(0.01f)
    val rc = a.attr("repeatCount")
    val repeats = if (rc == "indefinite") Float.POSITIVE_INFINITY else (rc?.toFloatOrNull() ?: 1f)
    val freeze = a.attr("fill") == "freeze"
    if (t.isInfinite()) return if (freeze || repeats.isInfinite()) 1f else null
    val local = t - begin
    if (local < 0f) return null
    val cycles = local / dur
    if (cycles >= repeats) return if (freeze) 1f else null
    return cycles - kotlin.math.floor(cycles)
}

private fun sample(values: List<Float>, a: MiniSvg.Node, t: Float, base: Float): Float {
    val p = progress(a, t) ?: return base
    if (values.size == 1) return values[0]
    val pos = p * (values.size - 1)
    val i = pos.toInt().coerceIn(0, values.size - 2)
    val f = pos - i
    return values[i] + (values[i + 1] - values[i]) * f
}

private fun parseColor(raw: String?, ctx: RenderCtx): Color? {
    val v = raw?.trim()?.lowercase() ?: return null
    val p = ctx.palette
    return when (v) {
        "none", "transparent" -> null
        "accent" -> p.accent
        "ink", "currentcolor", "black" -> p.ink
        "muted", "gray", "grey" -> p.muted
        "soft" -> p.soft
        "on-accent", "onaccent" -> p.onAccent
        "surface", "white" -> p.surface
        "good", "green" -> p.good
        "bad", "red" -> p.bad
        "warn", "orange", "yellow" -> p.warn
        "info", "blue" -> p.info
        else -> when {
            v.startsWith("#") -> hexColor(v.substring(1))
            v.startsWith("rgb") -> {
                val nums = v.substringAfter('(').substringBefore(')').split(',').mapNotNull { it.trim().toFloatOrNull() }
                if (nums.size >= 3) Color(nums[0] / 255f, nums[1] / 255f, nums[2] / 255f, nums.getOrElse(3) { 1f }) else p.ink
            }
            else -> p.ink
        }
    }
}

private fun hexColor(h: String): Color? = runCatching {
    when (h.length) {
        3 -> Color(h[0].digitToInt(16) * 17, h[1].digitToInt(16) * 17, h[2].digitToInt(16) * 17)
        6 -> Color(0xFF000000 or h.toLong(16))
        8 -> { // #rrggbbaa
            val rgb = h.substring(0, 6).toLong(16)
            val a = h.substring(6, 8).toLong(16)
            Color((a shl 24) or rgb)
        }
        else -> null
    }
}.getOrNull()

private fun inherit(n: MiniSvg.Node, inh: Inherited, t: Clk): Inherited = inh.copy(
    fill = n.attr("fill") ?: inh.fill,
    stroke = n.attr("stroke") ?: inh.stroke,
    strokeWidth = animatedValue(n, "stroke-width", n.attr("stroke-width")?.let { MiniSvg.parseLength(it) } ?: inh.strokeWidth, t),
    opacity = inh.opacity * animatedValue(n, "opacity", n.attr("opacity")?.toFloatOrNull() ?: 1f, t).coerceIn(0f, 1f),
    fillOpacity = animatedValue(n, "fill-opacity", n.attr("fill-opacity")?.toFloatOrNull() ?: inh.fillOpacity, t),
    strokeOpacity = animatedValue(n, "stroke-opacity", n.attr("stroke-opacity")?.toFloatOrNull() ?: inh.strokeOpacity, t),
    fontSize = n.attr("font-size")?.let { MiniSvg.parseLength(it) } ?: inh.fontSize,
    fontWeight = n.attr("font-weight") ?: inh.fontWeight,
    textAnchor = n.attr("text-anchor") ?: inh.textAnchor,
    dash = n.attr("stroke-dasharray") ?: inh.dash,
    linecap = n.attr("stroke-linecap") ?: inh.linecap,
    linejoin = n.attr("stroke-linejoin") ?: inh.linejoin
)

/** transform="translate(..) rotate(..) scale(..)" به‌علاوهٔ animateTransform. */
private fun DrawScope.withNodeTransform(n: MiniSvg.Node, clk: Clk, block: DrawScope.() -> Unit) {
    val ops = ArrayList<Pair<String, List<Float>>>()
    n.attr("transform")?.let { tr ->
        Regex("(translate|rotate|scale)\\s*\\(([^)]*)\\)").findAll(tr).forEach { m ->
            ops.add(m.groupValues[1] to MiniSvg.parseNumberList(m.groupValues[2]))
        }
    }
    for (a in n.children) {
        if (a.tag != "animateTransform") continue
        val type = a.attr("type") ?: "translate"
        val frames = a.attr("values")?.split(';')?.map { MiniSvg.parseNumberList(it) }
            ?: listOf(MiniSvg.parseNumberList(a.attr("from")), MiniSvg.parseNumberList(a.attr("to")))
        if (frames.isEmpty() || frames.any { it.isEmpty() }) continue
        if (SvgMotion.isLoop(a)) {
            // چرخش/جابه‌جایی حلقه‌ای: ایستا، با هر لمس یک قاب جلوتر
            ops.add(type to frames[clk.step.coerceAtLeast(0) % SvgMotion.cycleLength(frames)])
            continue
        }
        val p = progress(a, clk.t) ?: continue
        val vals = if (frames.size == 1) frames[0] else {
            val pos = p * (frames.size - 1)
            val i = pos.toInt().coerceIn(0, frames.size - 2)
            val f = pos - i
            val a0 = frames[i]; val a1 = frames[i + 1]
            List(maxOf(a0.size, a1.size)) { k ->
                val x0 = a0.getOrElse(k) { a0.last() }; val x1 = a1.getOrElse(k) { a1.last() }
                x0 + (x1 - x0) * f
            }
        }
        ops.add(type to vals)
    }
    if (ops.isEmpty()) { block(); return }
    applyOps(ops, 0, block)
}

private fun DrawScope.applyOps(ops: List<Pair<String, List<Float>>>, k: Int, block: DrawScope.() -> Unit) {
    if (k >= ops.size) { block(); return }
    val (type, v) = ops[k]
    when (type) {
        "translate" -> translate(v.getOrElse(0) { 0f }, v.getOrElse(1) { 0f }) { applyOps(ops, k + 1, block) }
        "rotate" -> rotate(v.getOrElse(0) { 0f }, pivot = Offset(v.getOrElse(1) { 0f }, v.getOrElse(2) { 0f })) { applyOps(ops, k + 1, block) }
        "scale" -> {
            val sx = v.getOrElse(0) { 1f }; val sy = v.getOrElse(1) { sx }
            scale(sx, sy, pivot = Offset.Zero) { applyOps(ops, k + 1, block) }
        }
        else -> applyOps(ops, k + 1, block)
    }
}

private fun DrawScope.drawNode(n: MiniSvg.Node, ctx: RenderCtx, parent: Inherited) {
    when (n.tag) {
        "animate", "animateTransform", "title", "desc" -> return
    }
    if (n.attr("display") == "none" || n.attr("visibility") == "hidden") return
    // قاب نشانگری که فقط دور ردیف‌ها می‌چرخید تا اولین لمس کاربر پنهان است
    if (ctx.clk.step < 0 && SvgMotion.isOverlay(n)) return
    val inh = inherit(n, parent, ctx.clk)
    if (inh.opacity <= 0.001f) return
    withNodeTransform(n, ctx.clk) {
        when (n.tag) {
            "g", "svg" -> drawChildren(n, ctx, inh)
            "rect" -> {
                val x = animatedValue(n, "x", n.num("x"), ctx.clk)
                val y = animatedValue(n, "y", n.num("y"), ctx.clk)
                val w = animatedValue(n, "width", n.num("width"), ctx.clk)
                val h = animatedValue(n, "height", n.num("height"), ctx.clk)
                val rx = animatedValue(n, "rx", n.attr("rx")?.let { MiniSvg.parseLength(it) } ?: n.num("ry"), ctx.clk)
                if (w > 0f && h > 0f) {
                    val path = Path().apply {
                        if (rx > 0f) addRoundRect(androidx.compose.ui.geometry.RoundRect(x, y, x + w, y + h, rx, rx))
                        else addRect(androidx.compose.ui.geometry.Rect(x, y, x + w, y + h))
                    }
                    paint(path, inh, ctx)
                }
            }
            "circle" -> {
                val r = animatedValue(n, "r", n.num("r"), ctx.clk)
                val cx = animatedValue(n, "cx", n.num("cx"), ctx.clk)
                val cy = animatedValue(n, "cy", n.num("cy"), ctx.clk)
                if (r > 0f) paint(Path().apply { addOval(androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r)) }, inh, ctx)
            }
            "ellipse" -> {
                val rx = animatedValue(n, "rx", n.num("rx"), ctx.clk)
                val ry = animatedValue(n, "ry", n.num("ry"), ctx.clk)
                val cx = animatedValue(n, "cx", n.num("cx"), ctx.clk)
                val cy = animatedValue(n, "cy", n.num("cy"), ctx.clk)
                if (rx > 0f && ry > 0f) paint(Path().apply { addOval(androidx.compose.ui.geometry.Rect(cx - rx, cy - ry, cx + rx, cy + ry)) }, inh, ctx)
            }
            "line" -> {
                val p = Path().apply {
                    moveTo(animatedValue(n, "x1", n.num("x1"), ctx.clk), animatedValue(n, "y1", n.num("y1"), ctx.clk))
                    lineTo(animatedValue(n, "x2", n.num("x2"), ctx.clk), animatedValue(n, "y2", n.num("y2"), ctx.clk))
                }
                paint(p, inh.copy(fill = "none"), ctx, n)
            }
            "polyline", "polygon" -> {
                val pts = MiniSvg.parseNumberList(n.attr("points"))
                if (pts.size >= 4) {
                    val p = Path().apply {
                        moveTo(pts[0], pts[1])
                        var k = 2
                        while (k + 1 < pts.size) { lineTo(pts[k], pts[k + 1]); k += 2 }
                        if (n.tag == "polygon") close()
                    }
                    paint(p, if (n.tag == "polyline" && n.attr("fill") == null) inh.copy(fill = "none") else inh, ctx, n)
                }
            }
            "path" -> {
                val d = n.attr("d").orEmpty()
                val p = ctx.pathCache.getOrPut(d) {
                    runCatching { PathParser().parsePathString(d).toPath() }.getOrElse { Path() }
                }
                paint(p, inh, ctx, n)
            }
            "text" -> drawSvgText(n, inh, ctx)
        }
    }
}

private fun DrawScope.paint(path: Path, inh: Inherited, ctx: RenderCtx, node: MiniSvg.Node? = null) {
    parseColor(inh.fill, ctx)?.let { c ->
        drawPath(path, c.copy(alpha = (c.alpha * inh.fillOpacity * inh.opacity).coerceIn(0f, 1f)), style = Fill)
    }
    parseColor(inh.stroke, ctx)?.let { c ->
        val dashes = inh.dash?.let { MiniSvg.parseNumberList(it) }?.takeIf { it.isNotEmpty() && it.all { d -> d >= 0f } && it.sum() > 0f }
        val phase = node?.let { animatedValue(it, "stroke-dashoffset", it.attr("stroke-dashoffset")?.toFloatOrNull() ?: 0f, ctx.clk) } ?: 0f
        val effect = dashes?.let {
            val arr = if (it.size % 2 == 1) (it + it) else it
            PathEffect.dashPathEffect(arr.toFloatArray(), phase)
        }
        drawPath(
            path,
            c.copy(alpha = (c.alpha * inh.strokeOpacity * inh.opacity).coerceIn(0f, 1f)),
            style = Stroke(
                width = inh.strokeWidth,
                cap = when (inh.linecap) { "round" -> StrokeCap.Round; "square" -> StrokeCap.Square; else -> StrokeCap.Butt },
                join = when (inh.linejoin) { "round" -> StrokeJoin.Round; "bevel" -> StrokeJoin.Bevel; else -> StrokeJoin.Miter },
                pathEffect = effect
            )
        )
    }
}

private fun DrawScope.drawSvgText(n: MiniSvg.Node, inh: Inherited, ctx: RenderCtx) {
    // «ـَتْ» → «ـتْ»: حرکتِ روی «ـ» تنها (حرکت حرف پیشینی که دیده نمی‌شود) فقط در نمایش برداشته می‌شود
    val raw = SvgMotion.cleanTatweelMarks(n.text)
    if (raw.isBlank()) return
    // ریاضی: رقم فارسی، «−» سمت چپ رقم و جزیرهٔ چپ‌به‌راست (فقط نمایش؛ MathDisplay)
    val pureMath = MathDisplay.isPureMath(raw)
    val text = MathDisplay.forDisplay(raw)
    val color = parseColor(if (inh.fill == "none") "ink" else inh.fill, ctx) ?: return
    val x = animatedValue(n, "x", n.num("x"), ctx.clk)
    val y = animatedValue(n, "y", n.num("y"), ctx.clk)
    val fontSizeSp = with(ctx.density) { inh.fontSize.toSp() }
    val bold = inh.fontWeight == "bold" || (inh.fontWeight.toIntOrNull() ?: 400) >= 600
    val style = TextStyle(
        color = color.copy(alpha = (color.alpha * inh.fillOpacity * inh.opacity).coerceIn(0f, 1f)),
        fontSize = fontSizeSp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        fontFamily = ctx.fontFamily,
        textAlign = TextAlign.Start,
        textDirection = if (pureMath) androidx.compose.ui.text.style.TextDirection.Ltr else androidx.compose.ui.text.style.TextDirection.Content
    )
    // حرف و حرکتش با یک قلم (با فونت گوشی: قلم نسخ اندروید برای کلمه‌های حرکت‌دار)
    val layout = ctx.measurer.measure(com.example.ui.calm.reading.SystemArabicFont.shapeMarkedWords(text, ctx.fontFamily), style)
    val w = layout.size.width.toFloat()
    val left = when (inh.textAnchor) {
        "middle" -> x - w / 2f
        "end" -> x - w
        else -> x
    }
    drawText(layout, topLeft = Offset(left, y - layout.firstBaseline))
}
