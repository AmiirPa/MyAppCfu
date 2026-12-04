package com.example.ui.calm.reading

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.ui.calm.KEY_POINT_UNDERLINE_TAG
import com.example.ui.components.mindmap.MindContrast
import com.example.ui.theme.LocalAppThemeController

/*
 * رنگ‌های معنایی نشانه‌ها + زیرخط «ماژیکی» دست‌کش زیر دقیقِ همان گلیف‌ها (از TextLayoutResult)،
 * با رسم تدریجی در اولین نمایش (کاهش حرکت ← ایستا). رنگ متن هر نوع با کنتراست ≥ ۴٫۵ روی سطح
 * و روی زمینهٔ کم‌رنگ خودش انتخاب می‌شود، در روشن و تیره و مشکی.
 */

@Immutable
data class MarkPalette(
    val text: Map<MarkKind, Color>,
    val background: Map<MarkKind, Color>,
    val underline: Map<MarkKind, Color>,
    val highlightOn: Boolean,
    val underlineOn: Boolean
)

private fun Color.argb(): Long = toArgb().toLong() and 0xFFFFFFFFL

/** پایهٔ رنگ هر نوع (ثابت در کل برنامه تا معنا یاد بماند). */
private fun baseColor(kind: MarkKind, accent: Color): Color = when (kind) {
    MarkKind.DEFINITION -> accent
    MarkKind.TERM -> Color(0xFF0E9F8E)
    MarkKind.NUMBER_DATE -> Color(0xFFD48A00)
    MarkKind.TRAP -> Color(0xFFE0365A)
    MarkKind.RULE -> Color(0xFF2E9D57)
    MarkKind.EMPHASIS -> accent
    MarkKind.BOLD_ONLY -> accent
}

@Composable
fun rememberMarkPalette(accent: Color): MarkPalette {
    val controller = LocalAppThemeController.current
    val surface = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val dark = surface.red + surface.green + surface.blue < 1.2f
    val hl = controller.isHighlighterEnabled
    val ul = controller.isUnderlineKeyPointsEnabled
    return remember(accent, surface, onSurface, hl, ul) {
        val text = HashMap<MarkKind, Color>()
        val bg = HashMap<MarkKind, Color>()
        val under = HashMap<MarkKind, Color>()
        for (k in MarkKind.entries) {
            val base = baseColor(k, accent)
            val bgAlpha = when (k) {
                MarkKind.NUMBER_DATE -> if (dark) 0.26f else 0.20f
                MarkKind.TERM, MarkKind.DEFINITION, MarkKind.TRAP, MarkKind.RULE -> if (dark) 0.20f else 0.11f
                else -> 0f
            }
            val fill = if (hl && bgAlpha > 0f) MindContrast.blend(surface.argb(), base.argb(), bgAlpha) else surface.argb()
            if (hl && bgAlpha > 0f) bg[k] = base.copy(alpha = bgAlpha)
            // عدد/تاریخ: متن به رنگ متن عادی (روی زمینهٔ کهربایی)، بقیه رنگی ولی خوانا
            val ink = if (k == MarkKind.NUMBER_DATE) onSurface.argb() else base.argb()
            text[k] = Color(MindContrast.readable(MindContrast.readable(ink, fill, 4.5), surface.argb(), 4.5))
            under[k] = Color(MindContrast.readable(base.argb(), surface.argb(), 3.0)).copy(alpha = 0.85f)
        }
        MarkPalette(text, bg, under, hl, ul)
    }
}

/** اعمال بازه‌ها روی سازندهٔ متن (متن تمیز باید قبلاً اضافه شده باشد). */
fun AnnotatedString.Builder.applyMarks(spans: List<MarkSpan>, palette: MarkPalette, safe: (Int, Int) -> Pair<Int, Int> = { s, e -> s to e }) {
    for (sp in spans) {
        val (s, e) = safe(sp.start, sp.end)
        if (s >= e) continue
        val weight = when (sp.kind) {
            MarkKind.NUMBER_DATE -> FontWeight.SemiBold
            MarkKind.TERM -> FontWeight.SemiBold
            else -> FontWeight.Bold
        }
        addStyle(
            SpanStyle(
                color = palette.text[sp.kind] ?: Color.Unspecified,
                fontWeight = weight,
                background = palette.background[sp.kind] ?: Color.Unspecified
            ),
            s, e
        )
        if (palette.underlineOn && sp.kind.underline) addStringAnnotation(KEY_POINT_UNDERLINE_TAG, sp.kind.name, s, e)
    }
}

/**
 * زیرخط ماژیکی زیر بازه‌های برچسب‌خورده. در RTL از راست به چپ رسم می‌شود،
 * بین سطرها درست می‌شکند و در اولین نمایش با حرکت رسم می‌شود.
 */
fun Modifier.markerUnderlines(text: AnnotatedString, layout: () -> TextLayoutResult?, palette: MarkPalette): Modifier {
    if (!palette.underlineOn) return this
    val ranges = text.getStringAnnotations(KEY_POINT_UNDERLINE_TAG, 0, text.length)
    if (ranges.isEmpty()) return this
    return composed {
        val reduce = LocalAppThemeController.current.reduceMotionEnabled
        val progress = remember(text) { Animatable(if (reduce) 1f else 0f) }
        LaunchedEffect(text, reduce) {
            if (reduce) progress.snapTo(1f) else progress.animateTo(1f, tween(700, delayMillis = 150, easing = FastOutSlowInEasing))
        }
        drawBehind {
            val l = layout() ?: return@drawBehind
            val spans = ranges.mapNotNull { a ->
                val k = runCatching { MarkKind.valueOf(a.item) }.getOrNull() ?: MarkKind.EMPHASIS
                MarkSpan(a.start, a.end, k)
            }
            val starts = IntArray(l.lineCount + 1) { i -> if (i == l.lineCount) l.layoutInput.text.length else l.getLineStart(i) }
            val segs = UnderlineSegments.split(spans, starts)
            val p = progress.value
            segs.forEachIndexed { i, seg ->
                // هر تکه پشت تکهٔ قبلی رسم می‌شود (ترتیب خواندن)
                val local = ((p * (segs.size + 1)) - i).coerceIn(0f, 1f)
                if (local > 0f) drawMarkerSegment(l, seg, palette.underline[seg.kind] ?: Color.Gray, local)
            }
        }
    }
}

private fun DrawScope.drawMarkerSegment(l: TextLayoutResult, seg: UnderlineSegment, color: Color, fraction: Float) {
    var minX = Float.MAX_VALUE
    var maxX = -Float.MAX_VALUE
    for (o in seg.start until seg.end) {
        val b = l.getBoundingBox(o)
        if (b.width <= 0f) continue
        if (b.left < minX) minX = b.left
        if (b.right > maxX) maxX = b.right
    }
    if (minX >= maxX) return
    val rtl = l.getParagraphDirection(seg.start) == ResolvedTextDirection.Rtl
    val y = l.getLineBottom(seg.line) - 3.2f * density
    val step = 12f * density
    val seed = seg.start * 31 + seg.line * 7
    val path = Path()
    val n = ((maxX - minX) / step).toInt().coerceAtLeast(1)
    for (k in 0..n) {
        val t = k / n.toFloat()
        val x = if (rtl) maxX - (maxX - minX) * t else minX + (maxX - minX) * t
        val jitter = (((seed + k * 17) % 7) - 3) * 0.28f * density
        val lift = if (k == 0 || k == n) -0.8f * density else 0f
        if (k == 0) path.moveTo(x, y + jitter + lift) else path.lineTo(x, y + jitter + lift)
    }
    val pm = PathMeasure()
    pm.setPath(path, false)
    val part = Path()
    pm.getSegment(0f, pm.length * fraction, part, true)
    drawPath(part, color.copy(alpha = color.alpha * 0.35f), style = Stroke(4.6f * density, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(part, color, style = Stroke(2.0f * density, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** راهنمای کوچک معنای رنگ‌ها (بالای درس، یک بار). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HighlightLegend(palette: MarkPalette, modifier: Modifier = Modifier) {
    val kinds = listOf(MarkKind.DEFINITION, MarkKind.TERM, MarkKind.NUMBER_DATE, MarkKind.RULE, MarkKind.TRAP)
    FlowRow(
        modifier.semantics { contentDescription = "راهنمای رنگ‌ها: " + kinds.joinToString("، ") { it.label } },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        kinds.forEach { k ->
            Box(
                Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.background[k] ?: MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    .markerLegend(palette, k)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text(
                    AnnotatedString.Builder().apply {
                        withStyle(SpanStyle(color = palette.text[k] ?: Color.Unspecified, fontWeight = FontWeight.Bold)) { append(k.label) }
                    }.toAnnotatedString(),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

private fun Modifier.markerLegend(palette: MarkPalette, k: MarkKind): Modifier =
    if (!palette.underlineOn || !k.underline) this else drawBehind {
        val y = size.height - 3f * density
        drawLine(palette.underline[k] ?: Color.Gray, Offset(6f * density, y), Offset(size.width - 6f * density, y), 2f * density, StrokeCap.Round)
    }
