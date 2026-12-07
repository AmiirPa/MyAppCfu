package com.example.ui.calm.reading

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.unit.dp
import com.example.ui.calm.KEY_POINT_UNDERLINE_TAG
import com.example.ui.calm.ds.Space
import com.example.ui.theme.LocalAppThemeController
import kotlin.math.PI
import kotlin.math.sin

/*
 * سبک‌های معنایی نشانه‌های متن درس (AnnotationStyles) روی متن: رنگ متن خوانا (≥ ۴٫۵)، زمینهٔ کپسولی یا
 * ماژیکی، و زیرخط با شش شکل (ساده، دوخطی، خط‌چین، نقطه‌چین، موج‌دار، ماژیک) که دقیقاً زیر همان گلیف‌ها
 * (از TextLayoutResult) و در هر سطر جدا کشیده می‌شود، پس با شکستن سطرهای راست‌به‌چپ همراه است.
 * در اولین نمایش زیرخط‌ها به ترتیب خواندن رسم می‌شوند (کاهش حرکت ← ایستا).
 */

/** برچسب بازه‌های سبک‌دار در AnnotatedString (مقدار = نام AnnotationCategory). */
const val ANNOTATION_STYLE_TAG = "kp_style"

@Immutable
data class MarkPalette(
    val dark: Boolean,
    /** رنگ متن هر دسته (خوانا روی زمینهٔ خودش و روی سطح). */
    val text: Map<AnnotationCategory, Color>,
    /** رنگ زمینهٔ هر دسته (با شفافیت)، فقط وقتی هایلایت روشن است. */
    val background: Map<AnnotationCategory, Color>,
    /** رنگ خط زیر هر دسته (کنتراست ≥ ۳ با سطح). */
    val underline: Map<AnnotationCategory, Color>,
    val highlightOn: Boolean,
    val underlineOn: Boolean
) {
    fun textFor(kind: MarkKind, spanText: String = "", line: String = ""): Color =
        AnnotationStyles.categorize(kind, spanText, line)?.let { text[it] } ?: Color.Unspecified
}

@Composable
fun rememberMarkPalette(@Suppress("UNUSED_PARAMETER") accent: Color): MarkPalette {
    val controller = LocalAppThemeController.current
    val surface = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val dark = surface.red + surface.green + surface.blue < 1.2f
    val hl = controller.isHighlighterEnabled
    val ul = controller.isUnderlineKeyPointsEnabled
    return remember(surface, onSurface, hl, ul) { buildMarkPalette(surface, onSurface, dark, hl, ul) }
}

fun buildMarkPalette(surface: Color, onSurface: Color, dark: Boolean, highlightOn: Boolean, underlineOn: Boolean): MarkPalette {
    val s = surface.toArgb()
    val text = HashMap<AnnotationCategory, Color>()
    val bg = HashMap<AnnotationCategory, Color>()
    val under = HashMap<AnnotationCategory, Color>()
    for (cat in AnnotationCategory.entries) {
        val st = AnnotationStyles.styleFor(cat)
        text[cat] = Color(AnnotationStyles.textArgb(cat, s, onSurface.toArgb(), dark, highlightOn))
        if (highlightOn && st.bgAlpha(dark) > 0f) bg[cat] = Color(st.baseArgb(dark)).copy(alpha = st.bgAlpha(dark))
        under[cat] = Color(AnnotationStyles.readable(st.baseArgb(dark), s, 3.0))
    }
    return MarkPalette(dark, text, bg, under, highlightOn, underlineOn)
}

/** اعمال بازه‌ها روی سازندهٔ متن (متن تمیز باید قبلاً اضافه شده باشد). */
fun AnnotatedString.Builder.applyMarks(
    spans: List<MarkSpan>,
    palette: MarkPalette,
    text: String = "",
    safe: (Int, Int) -> Pair<Int, Int> = { s, e -> s to e }
) {
    for (sp in spans) {
        val (s, e) = safe(sp.start, sp.end)
        if (s >= e) continue
        val spanText = if (text.length >= e) text.substring(s, e) else ""
        val cat = AnnotationStyles.categorize(sp.kind, spanText, text)
        val weight = when (sp.kind) {
            MarkKind.NUMBER_DATE, MarkKind.TERM -> FontWeight.SemiBold
            else -> FontWeight.Bold
        }
        if (cat == null) {
            addStyle(SpanStyle(fontWeight = weight), s, e)
            continue
        }
        addStyle(SpanStyle(color = palette.text[cat] ?: Color.Unspecified, fontWeight = weight), s, e)
        addStringAnnotation(ANNOTATION_STYLE_TAG, cat.name, s, e)
    }
}

/** بازه‌های سبک‌دار یک متن، به ترتیب، با گونهٔ ضدتکرار. */
fun styledSpansOf(text: AnnotatedString): List<StyledSpan> {
    val list = text.getStringAnnotations(ANNOTATION_STYLE_TAG, 0, text.length).mapNotNull { a ->
        val cat = StyledSpan.parseTag(a.item)?.first ?: return@mapNotNull null
        StyledSpan(a.start, a.end, cat)
    }
    return AnnotationStyles.assignVariants(list)
}

/**
 * زمینه‌های کپسولی/ماژیکی و زیرخط‌های شکل‌دار زیر بازه‌های سبک‌دار.
 * «نکتهٔ من» (لمس طولانی، [KEY_POINT_UNDERLINE_TAG]) هم زیرخط ماژیکی ساده می‌گیرد.
 */
fun Modifier.markerUnderlines(text: AnnotatedString, layout: () -> TextLayoutResult?, palette: MarkPalette): Modifier {
    val styled = styledSpansOf(text)
    val marked = if (palette.underlineOn) text.getStringAnnotations(KEY_POINT_UNDERLINE_TAG, 0, text.length)
        .map { StyledSpan(it.start, it.end, AnnotationCategory.EMPHASIS) } else emptyList()
    if (styled.isEmpty() && marked.isEmpty()) return this
    if (!palette.underlineOn && !palette.highlightOn) return this
    return composed {
        val reduce = com.example.ui.calm.art.reduceMotion()
        val progress = remember(text) { Animatable(if (reduce) 1f else 0f) }
        LaunchedEffect(text, reduce) {
            if (reduce) progress.snapTo(1f) else progress.animateTo(1f, tween(700, delayMillis = 150, easing = FastOutSlowInEasing))
        }
        drawBehind {
            val l = layout() ?: return@drawBehind
            val len = l.layoutInput.text.length
            val segs = segmentsFor(styled, l, len)
            // ۱) زمینه‌ها (بی‌حرکت، زیر همه)
            if (palette.highlightOn) segs.forEach { (seg, box) ->
                val bg = palette.background[seg.category] ?: return@forEach
                drawHighlight(AnnotationStyles.styleFor(seg.category).highlight, bg, box)
            }
            // ۲) زیرخط‌ها، به ترتیب خواندن
            if (palette.underlineOn) {
                val all = segs.map { it.first to it.second } + segmentsFor(marked, l, len).map { (s, b) -> s.copy(variant = 0) to b }
                val p = progress.value
                all.forEachIndexed { i, (seg, box) ->
                    val st = AnnotationStyles.styleFor(seg.category, seg.variant)
                    if (st.underline == UnderlineShape.NONE) return@forEachIndexed
                    val local = ((p * (all.size + 1)) - i).coerceIn(0f, 1f)
                    if (local > 0f) {
                        val y = l.getLineBottom(box.line) - 3.2f * density
                        drawUnderline(st.underline, palette.underline[seg.category] ?: Color.Gray, box.left, box.right, y, box.rtl, local)
                    }
                }
            }
        }
    }
}

private data class SegBox(val line: Int, val left: Float, val right: Float, val top: Float, val bottom: Float, val rtl: Boolean)

private fun segmentsFor(spans: List<StyledSpan>, l: TextLayoutResult, len: Int): List<Pair<StyledSpan, SegBox>> {
    if (spans.isEmpty()) return emptyList()
    val out = ArrayList<Pair<StyledSpan, SegBox>>()
    for (sp in spans) {
        val s0 = sp.start.coerceIn(0, len)
        val e0 = sp.end.coerceIn(0, len)
        if (s0 >= e0) continue
        val first = l.getLineForOffset(s0)
        val last = l.getLineForOffset(e0 - 1)
        for (line in first..last) {
            val s = maxOf(s0, l.getLineStart(line))
            val e = minOf(e0, l.getLineEnd(line, visibleEnd = true))
            if (s >= e) continue
            var minX = Float.MAX_VALUE
            var maxX = -Float.MAX_VALUE
            var top = Float.MAX_VALUE
            var bottom = -Float.MAX_VALUE
            for (o in s until e) {
                val b = l.getBoundingBox(o)
                if (b.width <= 0f) continue
                if (b.left < minX) minX = b.left
                if (b.right > maxX) maxX = b.right
                if (b.top < top) top = b.top
                if (b.bottom > bottom) bottom = b.bottom
            }
            if (minX >= maxX) continue
            val rtl = l.getParagraphDirection(s) == ResolvedTextDirection.Rtl
            out.add(sp to SegBox(line, minX, maxX, top, bottom, rtl))
        }
    }
    return out
}

private fun DrawScope.drawHighlight(shape: HighlightShape, color: Color, b: SegBox) {
    val h = b.bottom - b.top
    val padX = 3f * density
    when (shape) {
        HighlightShape.PILL -> drawRoundRect(
            color,
            topLeft = Offset(b.left - padX, b.top + h * 0.12f),
            size = Size(b.right - b.left + padX * 2, h * 0.76f),
            cornerRadius = CornerRadius(h * 0.38f)
        )
        HighlightShape.MARKER -> drawRoundRect(
            color,
            topLeft = Offset(b.left - padX, b.top + h * 0.46f),
            size = Size(b.right - b.left + padX * 2, h * 0.40f),
            cornerRadius = CornerRadius(3f * density)
        )
        HighlightShape.NONE -> Unit
    }
}

private fun DrawScope.drawUnderline(shape: UnderlineShape, color: Color, left: Float, right: Float, y: Float, rtl: Boolean, fraction: Float) {
    // رسم تدریجی: در RTL از راست به چپ آشکار می‌شود
    val w = (right - left) * fraction
    val clipL = if (rtl) right - w else left
    val clipR = if (rtl) right else left + w
    clipRect(left = clipL - 4f * density, top = y - 10f * density, right = clipR + 4f * density, bottom = y + 10f * density) {
        val d = density
        when (shape) {
            UnderlineShape.SOLID -> drawLine(color, Offset(left, y), Offset(right, y), 1.8f * d, StrokeCap.Round)
            UnderlineShape.DOUBLE -> {
                drawLine(color, Offset(left, y - 1.6f * d), Offset(right, y - 1.6f * d), 1.2f * d, StrokeCap.Round)
                drawLine(color, Offset(left, y + 1.6f * d), Offset(right, y + 1.6f * d), 1.2f * d, StrokeCap.Round)
            }
            UnderlineShape.DASHED -> drawLine(
                color, Offset(left, y), Offset(right, y), 1.8f * d, StrokeCap.Butt,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f * d, 3.5f * d))
            )
            UnderlineShape.DOTTED -> drawLine(
                color, Offset(left, y), Offset(right, y), 2.4f * d, StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.01f, 4.2f * d))
            )
            UnderlineShape.WAVY -> {
                val path = Path()
                val wave = 7f * d
                val amp = 1.7f * d
                var x = left
                path.moveTo(x, y)
                while (x <= right) {
                    path.lineTo(x, y + amp * sin(((x - left) / wave) * 2f * PI.toFloat()))
                    x += 1.2f * d
                }
                drawPath(path, color, style = Stroke(1.5f * d, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            UnderlineShape.MARKER -> {
                drawLine(color.copy(alpha = color.alpha * 0.35f), Offset(left, y), Offset(right, y), 4.8f * d, StrokeCap.Round)
                drawLine(color, Offset(left, y), Offset(right, y), 2.0f * d, StrokeCap.Round)
            }
            UnderlineShape.NONE -> Unit
        }
    }
}

/**
 * راهنمای کامل رنگ‌ها و زیرخط‌ها: هر دسته یک نمونهٔ واقعیِ کشیده‌شده با همان سبک + معنایش.
 */
@Composable
fun HighlightLegend(palette: MarkPalette, modifier: Modifier = Modifier) {
    val cats = AnnotationCategory.entries
    Column(
        modifier
            .fillMaxWidth()
            .testTag("highlight_legend")
            .semantics { contentDescription = "راهنمای رنگ‌ها و زیرخط‌ها: " + cats.joinToString("، ") { it.label + " — " + AnnotationStyles.styleFor(it).underline.label } },
        verticalArrangement = Arrangement.spacedBy(Space.s)
    ) {
        cats.forEach { cat -> LegendRow(cat, palette) }
    }
}

@Composable
private fun LegendRow(cat: AnnotationCategory, palette: MarkPalette) {
    val sample = remember(cat, palette) {
        AnnotatedString.Builder().apply {
            append(cat.label)
            addStyle(SpanStyle(color = palette.text[cat] ?: Color.Unspecified, fontWeight = FontWeight.Bold), 0, cat.label.length)
            addStringAnnotation(ANNOTATION_STYLE_TAG, cat.name, 0, cat.label.length)
        }.toAnnotatedString()
    }
    val holder = remember { arrayOfNulls<TextLayoutResult>(1) }
    val forced = palette.copy(underlineOn = true, highlightOn = true,
        background = if (palette.background.isEmpty()) buildBgFallback(palette) else palette.background)
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(
            sample,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .widthIn(min = 112.dp)
                .padding(vertical = 2.dp)
                .markerUnderlines(sample, { holder[0] }, forced),
            onTextLayout = { holder[0] = it }
        )
        Spacer(Modifier.width(Space.s))
        Text(
            cat.meaning + " · " + AnnotationStyles.styleFor(cat).underline.label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
    }
}

private fun buildBgFallback(p: MarkPalette): Map<AnnotationCategory, Color> =
    AnnotationCategory.entries.mapNotNull { c ->
        val st = AnnotationStyles.styleFor(c)
        if (st.bgAlpha(p.dark) > 0f) c to Color(st.baseArgb(p.dark)).copy(alpha = st.bgAlpha(p.dark)) else null
    }.toMap()
