package com.example.ui.calm.reading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import com.example.ui.svgtext.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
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

/*
 * سبک‌های معنایی نشانه‌های متن درس (AnnotationStyles) روی متن: رنگ متن خوانا (≥ ۴٫۵) و زمینهٔ ملایم
 * گرد (کپسولی یا ماژیکی نرم) دقیقاً پشت همان گلیف‌ها (از TextLayoutResult) و در هر سطر جدا، پس با
 * شکستن سطرهای راست‌به‌چپ همراه است. مطالب «خیلی مهم» به‌جای زمینه یک خط صاف زیرشان می‌گیرند
 * (ImportantUnderline) — کادر یا خط، هرگز هر دو (درخواست کاربر).
 */

/** برچسب بازه‌های سبک‌دار در AnnotatedString (مقدار = نام AnnotationCategory). */
const val ANNOTATION_STYLE_TAG = "kp_style"

@Immutable
data class MarkPalette(
    val dark: Boolean,
    /** رنگ متن هر دسته (خوانا روی زمینهٔ خودش و روی سطح). */
    val text: Map<AnnotationCategory, Color>,
    /** رنگ پایهٔ زمینهٔ هر دسته (بدون شفافیت؛ شفافیت از سبک و گونه می‌آید)، فقط وقتی هایلایت روشن است. */
    val background: Map<AnnotationCategory, Color>,
    val highlightOn: Boolean,
    /** «خط زیر نکته‌های مهم» (تنظیمات): مطالب خیلی مهم و «نکته‌های من» خط صاف می‌گیرند، بدون زمینه. */
    val underlineOn: Boolean,
    /** رنگ خط صاف هر دسته (کنتراست ≥ ۳ روی سطح). */
    val line: Map<AnnotationCategory, Color> = emptyMap()
) {
    /** آیا این دسته در این پالت خط صاف می‌گیرد (و در نتیجه بدون زمینه است)؟ */
    fun underlines(cat: AnnotationCategory): Boolean = AnnotationStyles.underlined(cat, underlineOn)

    fun lineFor(cat: AnnotationCategory): Color = line[cat] ?: text[cat] ?: Color.Gray

    fun textFor(kind: MarkKind, spanText: String = "", line: String = ""): Color =
        AnnotationStyles.categorize(kind, spanText, line)?.let { text[it] } ?: Color.Unspecified
}

@Composable
fun rememberMarkPalette(@Suppress("UNUSED_PARAMETER") accent: Color): MarkPalette =
    if (com.example.ui.theme.isWarmTextColors()) rememberMarkPaletteWarm() else rememberMarkPaletteClassic(accent)

/**
 * «رنگ‌بندی متن‌ها › هماهنگ با مینیمال»: همان دسته‌های معنایی و همان شکل هایلایت‌ها، اما رنگ پایهٔ هر دسته
 * از نقش‌های رنگ تم فعلی (مینیمال گرم) ساخته می‌شود و با همان آزمون کنتراست (≥ ۴٫۵) خوانا می‌ماند.
 */
@Composable
private fun rememberMarkPaletteWarm(): MarkPalette {
    val controller = LocalAppThemeController.current
    val cs = MaterialTheme.colorScheme
    val surface = cs.surface
    val onSurface = cs.onSurface
    val dark = surface.red + surface.green + surface.blue < 1.2f
    val hl = controller.isHighlighterEnabled
    val ul = controller.isUnderlineKeyPointsEnabled
    return remember(cs, hl, ul) {
        val l = { a: Color, b: Color, t: Float -> androidx.compose.ui.graphics.lerp(a, b, t) }
        val base: Map<AnnotationCategory, Color> = mapOf(
            AnnotationCategory.KEY_POINT to cs.primary,
            AnnotationCategory.KEY_TERM to l(cs.primary, cs.secondary, 0.45f),
            AnnotationCategory.DEFINITION to cs.secondary,
            AnnotationCategory.RULE to l(cs.tertiary, cs.primary, 0.3f),
            AnnotationCategory.TRAP to l(cs.error, cs.tertiary, 0.25f),
            AnnotationCategory.EXAMPLE to cs.tertiary,
            AnnotationCategory.DATE_NAME to l(cs.tertiary, onSurface, 0.35f),
            AnnotationCategory.KONKOOR to l(cs.error, cs.primary, 0.45f),
            AnnotationCategory.ARABIC_WORD to l(cs.primary, onSurface, 0.2f),
            AnnotationCategory.VERSE to l(cs.secondary, cs.primary, 0.35f),
            AnnotationCategory.EMPHASIS to l(cs.primary, onSurface, 0.35f)
        )
        buildWarmMarkPalette(surface, onSurface, dark, hl, ul, base)
    }
}

/** پالت گرم: همان منطق [buildMarkPalette] با رنگ‌های پایهٔ برگرفته از تم. */
fun buildWarmMarkPalette(
    surface: Color, onSurface: Color, dark: Boolean, highlightOn: Boolean, underlineOn: Boolean,
    base: Map<AnnotationCategory, Color>
): MarkPalette {
    val s = surface.toArgb()
    val text = HashMap<AnnotationCategory, Color>()
    val bg = HashMap<AnnotationCategory, Color>()
    val line = HashMap<AnnotationCategory, Color>()
    for (cat in AnnotationCategory.entries) {
        val b = (base[cat] ?: onSurface).toArgb()
        val bgs = ArrayList<Int>(3)
        bgs.add(s)
        if (highlightOn) for (v in 0..1) {
            val sv = AnnotationStyles.styleFor(cat, v)
            if (sv.bgAlpha(dark) > 0f) bgs.add(0, AnnotationStyles.blend(s, b, sv.bgAlpha(dark)))
        }
        val ink = if (cat == AnnotationCategory.DATE_NAME) onSurface.toArgb() else b
        text[cat] = Color(AnnotationStyles.readableOn(ink, bgs, 4.5))
        if (highlightOn) bg[cat] = Color(b)
        line[cat] = Color(AnnotationStyles.readable(b, s, 3.0))
    }
    return MarkPalette(dark, text, bg, highlightOn, underlineOn, line)
}

@Composable
private fun rememberMarkPaletteClassic(@Suppress("UNUSED_PARAMETER") accent: Color): MarkPalette {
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
    val line = HashMap<AnnotationCategory, Color>()
    for (cat in AnnotationCategory.entries) {
        val st = AnnotationStyles.styleFor(cat)
        text[cat] = Color(AnnotationStyles.textArgb(cat, s, onSurface.toArgb(), dark, highlightOn))
        if (highlightOn) bg[cat] = Color(st.baseArgb(dark))
        line[cat] = Color(AnnotationStyles.readable(st.baseArgb(dark), s, 3.0))
    }
    return MarkPalette(dark, text, bg, highlightOn, underlineOn, line)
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
        // خیلی مهم: خط صاف زیرش (و markerTints زمینه‌ای پشتش نمی‌کشد)
        if (palette.underlines(cat)) addStringAnnotation(IMPORTANT_LINE_TAG, ImportantUnderline.encode(palette.lineFor(cat)), s, e)
    }
}

/** بازه‌هایی که خط صاف «خیلی مهم» دارند (برای کنار گذاشتن زمینه پشت آن‌ها). */
fun importantLineRanges(text: AnnotatedString): List<IntRange> =
    text.getStringAnnotations(IMPORTANT_LINE_TAG, 0, text.length).map { it.start until it.end }

/** بازه‌های سبک‌دار یک متن، به ترتیب، با گونهٔ ضدتکرار. */
fun styledSpansOf(text: AnnotatedString): List<StyledSpan> {
    val list = text.getStringAnnotations(ANNOTATION_STYLE_TAG, 0, text.length).mapNotNull { a ->
        val cat = StyledSpan.parseTag(a.item)?.first ?: return@mapNotNull null
        StyledSpan(a.start, a.end, cat)
    }
    return AnnotationStyles.assignVariants(list)
}

/**
 * زمینه‌های ملایم گرد (کپسولی/ماژیکی نرم) پشت بازه‌های سبک‌دار. «نکتهٔ من» (لمس طولانی،
 * [KEY_POINT_UNDERLINE_TAG]) هم زمینهٔ ملایم «تأکید» می‌گیرد. هیچ زیرخطی کشیده نمی‌شود.
 */
fun Modifier.markerTints(text: AnnotatedString, layout: () -> TextLayoutResult?, palette: MarkPalette): Modifier {
    // کادر یا خط، نه هر دو: هر بازه‌ای که خط صاف «خیلی مهم» دارد زمینه نمی‌گیرد
    val lined = importantLineRanges(text)
    fun hasLine(sp: StyledSpan) = lined.any { it.first < sp.end && sp.start <= it.last }
    val styled = if (palette.highlightOn) styledSpansOf(text).filterNot { hasLine(it) } else emptyList()
    // «نکتهٔ من» انتخاب خود کاربر است و همیشه نشان داده می‌شود (با خط اگر زیرخط روشن است، وگرنه زمینه)
    val marked = text.getStringAnnotations(KEY_POINT_UNDERLINE_TAG, 0, text.length)
        .map { StyledSpan(it.start, it.end, AnnotationCategory.EMPHASIS) }
        .filterNot { hasLine(it) }
    if (styled.isEmpty() && marked.isEmpty()) return this
    val dark = palette.dark
    return drawBehind {
        val l = layout() ?: return@drawBehind
        val len = l.layoutInput.text.length
        // نکته‌های من: یک زمینهٔ بسیار ملایم پشت کل بند
        segmentsFor(marked, l, len).forEach { (seg, box) ->
            val st = AnnotationStyles.styleFor(seg.category)
            drawTint(HighlightShape.SOFT, Color(st.baseArgb(dark)).copy(alpha = if (dark) 0.16f else 0.10f), box)
        }
        segmentsFor(styled, l, len).forEach { (seg, box) ->
            val st = AnnotationStyles.styleFor(seg.category, seg.variant)
            val a = st.bgAlpha(dark)
            if (a <= 0f) return@forEach
            val base = palette.background[seg.category] ?: return@forEach
            drawTint(st.highlight, base.copy(alpha = a), box)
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

private fun DrawScope.drawTint(shape: HighlightShape, color: Color, b: SegBox) {
    val h = b.bottom - b.top
    val padX = 3f * density
    when (shape) {
        HighlightShape.PILL -> drawRoundRect(
            color,
            topLeft = Offset(b.left - padX, b.top + h * 0.10f),
            size = Size(b.right - b.left + padX * 2, h * 0.80f),
            cornerRadius = CornerRadius(h * 0.40f)
        )
        HighlightShape.SOFT -> drawRoundRect(
            color,
            topLeft = Offset(b.left - padX, b.top + h * 0.14f),
            size = Size(b.right - b.left + padX * 2, h * 0.74f),
            cornerRadius = CornerRadius(6f * density)
        )
        HighlightShape.NONE -> Unit
    }
}

/**
 * راهنمای رنگ‌ها: هر دسته یک نمونهٔ واقعی با همان زمینهٔ ملایم (یا پررنگ و رنگی، یا خط صاف برای
 * «خیلی مهم» وقتی زیرخط روشن است) + معنایش.
 */
@Composable
fun HighlightLegend(palette: MarkPalette, modifier: Modifier = Modifier) {
    val cats = AnnotationCategory.entries
    Column(
        modifier
            .fillMaxWidth()
            .testTag("highlight_legend")
            .semantics { contentDescription = "راهنمای رنگ‌ها: " + cats.joinToString("، ") { it.label + " — " + if (legendUnderlined(it, palette)) "خط صاف زیرش" else AnnotationStyles.styleFor(it).highlight.label } },
        verticalArrangement = Arrangement.spacedBy(Space.s)
    ) {
        cats.forEach { cat -> LegendRow(cat, palette) }
    }
}

/** در راهنما: خیلی مهم‌ها و اصطلاح‌های واژه‌نامه (اصطلاح کلیدی) با خط صاف، وقتی زیرخط روشن است. */
private fun legendUnderlined(cat: AnnotationCategory, palette: MarkPalette): Boolean =
    palette.underlines(cat) || (cat == AnnotationCategory.KEY_TERM && palette.underlineOn)

@Composable
private fun LegendRow(cat: AnnotationCategory, palette: MarkPalette) {
    val sample = remember(cat, palette) {
        AnnotatedString.Builder().apply {
            append(cat.label)
            addStyle(SpanStyle(color = palette.text[cat] ?: Color.Unspecified, fontWeight = FontWeight.Bold), 0, cat.label.length)
            addStringAnnotation(ANNOTATION_STYLE_TAG, cat.name, 0, cat.label.length)
            if (legendUnderlined(cat, palette)) addStringAnnotation(IMPORTANT_LINE_TAG, ImportantUnderline.encode(palette.lineFor(cat)), 0, cat.label.length)
        }.toAnnotatedString()
    }
    val holder = remember { arrayOfNulls<TextLayoutResult>(1) }
    val forced = palette.copy(highlightOn = true,
        background = if (palette.background.isEmpty()) buildBgFallback(palette) else palette.background)
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(
            sample,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .widthIn(min = 112.dp)
                .padding(vertical = 2.dp)
                .markerTints(sample, { holder[0] }, forced)
                .importantUnderlines(sample, { holder[0] }),
            onTextLayout = { holder[0] = it }
        )
        Spacer(Modifier.width(Space.s))
        Text(
            cat.meaning,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
    }
}

private fun buildBgFallback(p: MarkPalette): Map<AnnotationCategory, Color> =
    AnnotationCategory.entries.associateWith { c -> Color(AnnotationStyles.styleFor(c).baseArgb(p.dark)) }
