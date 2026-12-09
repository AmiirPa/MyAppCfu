package com.example.ui.math

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.BidiFormatter
import com.example.ui.math.MathNode.AtomKind
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * رندر بومی (Compose، کاملاً آفلاین) فرمول LaTeX: کسر واقعی، توان و اندیس، رادیکال، پرانتزهای کشسان،
 * ماتریس، تابع چندضابطه‌ای و عملگرهای بزرگ. ظرف فرمول همیشه چپ‌به‌راست است و فقط خود فرمول
 * (نه کل صفحه) در صورت بلندی افقی پیمایش می‌شود. رنگ‌ها از تم (روشن/تاریک) خوانده می‌شوند.
 *
 * Native, offline Compose renderer for one formula. The container is always LTR (never inherits RTL), only the
 * formula area scrolls horizontally when it is wider than the screen (no unreadable shrinking), colours follow
 * the Material theme (light/dark), and TalkBack reads a Persian description instead of the glyphs.
 * When the formula fails validation, the engine's humanized fallback text is shown (never raw LaTeX).
 */
@Composable
fun MathFormula(
    source: String,
    modifier: Modifier = Modifier,
    display: Boolean = true,
    fontSize: TextUnit = 19.sp,
    color: Color = Color.Unspecified,
    persianDigits: Boolean = BidiFormatter.usePersianDigits,
    fontFamily: FontFamily? = null
) {
    val result = remember(source) { MathEngine.parse(source) }
    val ink = if (color == Color.Unspecified) MaterialTheme.colorScheme.onSurface else color
    val spoken = remember(source) { MathEngine.speak(source) }
    // the app's font: the caller's text style first (MathAwareText passes its prose style), then the surrounding
    // text style, then the theme's body font — never the platform default typeface
    val family = fontFamily ?: LocalTextStyle.current.fontFamily ?: MaterialTheme.typography.bodyLarge.fontFamily
    // every glyph box is cut to its ink (see Glyph), so the formula itself gets a little air above and below: its
    // ink can then never touch, or be clipped by, a card/option shape around it, at any font scale
    val air = with(LocalDensity.current) { (fontSize.toPx() * if (display) 0.3f else 0.12f).toDp() }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = spoken }) {
            val scroll = rememberScrollState()
            Box(
                Modifier
                    .horizontalScroll(scroll)
                    .widthIn(min = maxWidth)
                    .padding(vertical = air),
                contentAlignment = if (display) Alignment.Center else Alignment.CenterStart
            ) {
                when (result) {
                    is MathEngine.ParseResult.Success ->
                        MathNodeView(result.node, MathStyle(fontSize, ink, persianDigits, 0, family))
                    is MathEngine.ParseResult.Failure -> Text(
                        text = MathEngine.linearize(source, persianDigits),
                        style = TextStyle(fontSize = fontSize, color = ink, fontFamily = family, textDirection = TextDirection.Ltr),
                        softWrap = false
                    )
                }
            }
        }
    }
}

/** Typographic state passed down the tree. */
internal data class MathStyle(
    val fontSize: TextUnit,
    val color: Color,
    val persianDigits: Boolean,
    val level: Int,
    val fontFamily: FontFamily?
) {
    fun script(): MathStyle = copy(fontSize = (fontSize.value * if (level == 0) 0.72f else 0.85f).coerceAtLeast(9f).sp, level = level + 1)
    fun fractionPart(): MathStyle = copy(fontSize = (fontSize.value * if (level == 0) 0.9f else 0.85f).coerceAtLeast(9f).sp, level = level + 1)
    fun scaled(f: Float): MathStyle = copy(fontSize = (fontSize.value * f).sp)
}

@Composable
private fun MathNodeView(node: MathNode, st: MathStyle, unaryContext: Boolean = false) {
    when (node) {
        is MathNode.Row -> MathRow(node.children, st)
        is MathNode.Atom -> AtomView(node, st, unaryContext)
        is MathNode.Text -> Glyph(node.text, st, italic = false, rtl = node.text.any { LatexParser.isRtlLetter(it) })
        is MathNode.Space -> SpaceView(node.em, st)
        is MathNode.Fraction -> FractionView(node, st)
        is MathNode.Scripts -> {
            val supNode = node.sup
            val subNode = node.sub
            ScriptsView(
                base = { MathNodeView(node.base, st) },
                sup = if (supNode != null) ({ MathNodeView(supNode, st.script()) }) else null,
                sub = if (subNode != null) ({ MathNodeView(subNode, st.script()) }) else null,
                st = st
            )
        }
        is MathNode.Root -> RootView(node, st)
        is MathNode.Fenced -> FencedBox(node.open, node.close, st) { MathNodeView(node.body, st) }
        is MathNode.BigOperator -> BigOperatorView(node, st)
        is MathNode.Matrix -> if (node.open.isEmpty() && node.close.isEmpty()) GridView(node.rows, st, leftAlign = false)
            else FencedBox(node.open, node.close, st) { GridView(node.rows, st, leftAlign = false) }
        is MathNode.Cases -> FencedBox("{", "", st) {
            GridView(node.rows.map { (v, c) -> listOfNotNull(v, c) }, st, leftAlign = true)
        }
        is MathNode.Accent -> AccentView(node, st)
    }
}

private fun isUnaryBefore(prev: MathNode?): Boolean =
    prev == null || (prev is MathNode.Atom && prev.kind in setOf(AtomKind.OPERATOR, AtomKind.RELATION, AtomKind.OPEN, AtomKind.PUNCT)) ||
        prev is MathNode.BigOperator

@Composable
private fun AtomView(a: MathNode.Atom, st: MathStyle, unary: Boolean) {
    val text = MathNumerals.localize(a.text, st.persianDigits)
    val padEm = when (a.kind) {
        AtomKind.OPERATOR -> if (unary) 0f else if (st.level == 0) 0.22f else 0.1f
        AtomKind.RELATION -> if (st.level == 0) 0.28f else 0.12f
        AtomKind.PUNCT -> if (a.text == ",") 0.12f else 0f
        AtomKind.FUNCTION -> 0.08f
        else -> 0f
    }
    val padDp = with(LocalDensity.current) { (st.fontSize.toPx() * padEm).toDp() }
    val italic = a.kind == AtomKind.VARIABLE && a.text.length == 1 && a.text[0] in 'a'..'z' || a.kind == AtomKind.VARIABLE && a.text.length == 1 && a.text[0] in 'A'..'Z'
    Box(Modifier.padding(start = if (a.kind == AtomKind.PUNCT) 0.dp else padDp, end = padDp)) {
        Glyph(text, st, italic = italic, rtl = false)
    }
}

/**
 * One run of text inside a formula, measured by its INK, not by the font's line box.
 *
 * The app font (Vazirmatn) has a very tall line box (ascent 1.03 em + descent 0.54 em, made for Persian dots and
 * descenders) while digits and Latin letters only use 0…0.72 em. Built from those boxes, a fraction put ~0.6 em of
 * empty space between its numerator and the bar and ~0.5 em under it, so on the phone a fraction looked torn in
 * two halves (one high above the line, one far below), radicals and brackets were far too tall, and scripts and
 * limits drifted. Every glyph box is now its real ink bounds (from the resolved app typeface) plus a hairline, so
 * the layout is the same for any font; the text itself is drawn unchanged at its own baseline.
 */
@Composable
private fun Glyph(text: String, st: MathStyle, italic: Boolean, rtl: Boolean, weight: FontWeight? = null) {
    val resolver = LocalFontFamilyResolver.current
    val px = with(LocalDensity.current) { st.fontSize.toPx() }
    val ink = remember(text, st.fontFamily, weight, italic, px, resolver) {
        MathInk.bounds(resolver, st.fontFamily, weight, italic, text, px)
    }
    Layout(content = {
        Text(
            text = text,
            style = TextStyle(
                fontSize = st.fontSize,
                color = st.color,
                fontFamily = st.fontFamily,
                fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
                fontWeight = weight,
                textDirection = if (rtl) TextDirection.Rtl else TextDirection.Ltr,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            ),
            softWrap = false,
            maxLines = 1
        )
    }) { ms, _ ->
        val p = ms[0].measure(Constraints())
        val base = p.baselineOr()
        if (ink == null) return@Layout layout(p.width, p.height, mapOf(FirstBaseline to base, LastBaseline to base)) { p.placeRelative(0, 0) }
        val hair = max(1, (px * 0.04f).roundToInt())
        val asc = ink.ascent + hair
        val desc = ink.descent + hair
        layout(p.width, asc + desc, mapOf(FirstBaseline to asc, LastBaseline to asc)) { p.placeRelative(0, asc - base) }
    }
}

/** Ink extent of a text run above/below its baseline, in px, read from the same typeface Compose draws with. */
internal object MathInk {
    data class Ink(val ascent: Int, val descent: Int)

    fun bounds(
        resolver: androidx.compose.ui.text.font.FontFamily.Resolver,
        family: FontFamily?,
        weight: FontWeight?,
        italic: Boolean,
        text: String,
        px: Float
    ): Ink? = try {
        val tf = resolver.resolve(family, weight ?: FontWeight.Normal, if (italic) FontStyle.Italic else FontStyle.Normal).value
            as? android.graphics.Typeface
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        if (tf != null) paint.typeface = tf
        paint.textSize = px
        val r = android.graphics.Rect()
        paint.getTextBounds(text, 0, text.length, r)
        if (r.isEmpty) Ink(0, 0) else Ink(max(0, -r.top), max(0, r.bottom))
    } catch (_: Throwable) {
        null
    }

    /** Height of the centre of «−» above the baseline (the math axis), or null when the font cannot be read. */
    fun axis(resolver: androidx.compose.ui.text.font.FontFamily.Resolver, family: FontFamily?, px: Float): Int? = try {
        val tf = resolver.resolve(family, FontWeight.Normal, FontStyle.Normal).value as? android.graphics.Typeface
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        if (tf != null) paint.typeface = tf
        paint.textSize = px
        val r = android.graphics.Rect()
        paint.getTextBounds("\u2212", 0, 1, r)
        val a = -(r.top + r.bottom) / 2
        if (r.isEmpty || a <= 0 || a > px * 0.5f) null else a
    } catch (_: Throwable) {
        null
    }
}

/** Math axis (centre of the minus sign) above the baseline, in px, for the given style's font. */
@Composable
private fun rememberAxis(st: MathStyle): Int {
    val resolver = LocalFontFamilyResolver.current
    val px = with(LocalDensity.current) { st.fontSize.toPx() }
    return remember(st.fontFamily, px, resolver) { MathInk.axis(resolver, st.fontFamily, px) ?: (px * 0.26f).roundToInt() }
}

@Composable
private fun SpaceView(em: Float, st: MathStyle) {
    val w = with(LocalDensity.current) { (st.fontSize.toPx() * em).toDp() }
    Box(Modifier.padding(start = w))
}

private fun Placeable.baselineOr(defaultRatio: Float = 0.78f): Int {
    val b = this[FirstBaseline]
    return if (b == AlignmentLine.Unspecified) (height * defaultRatio).roundToInt() else b
}

/** A row of nodes aligned on their baselines (exposes its own FirstBaseline). */
@Composable
private fun MathRow(children: List<MathNode>, st: MathStyle) {
    Layout(content = {
        var prev: MathNode? = null
        children.forEach { c ->
            MathNodeView(c, st, unaryContext = isUnaryBefore(prev))
            if (c !is MathNode.Space) prev = c
        }
    }) { measurables, _ ->
        val ps = measurables.map { it.measure(Constraints()) }
        var asc = 0
        var desc = 0
        ps.forEach { p -> val b = p.baselineOr(); asc = max(asc, b); desc = max(desc, p.height - b) }
        val w = ps.sumOf { it.width }
        layout(w, asc + desc, mapOf(FirstBaseline to asc, LastBaseline to asc)) {
            var x = 0
            ps.forEach { p -> p.placeRelative(x, asc - p.baselineOr()); x += p.width }
        }
    }
}

@Composable
private fun FractionView(f: MathNode.Fraction, st: MathStyle) {
    val part = st.fractionPart()
    val density = LocalDensity.current
    val em = with(density) { st.fontSize.toPx() }
    val axis = rememberAxis(st)
    Layout(content = {
        MathNodeView(f.numerator, part)
        MathNodeView(f.denominator, part)
        Box(Modifier.background(st.color))
    }) { ms, _ ->
        val num = ms[0].measure(Constraints())
        val den = ms[1].measure(Constraints())
        val pad = (em * 0.12f).roundToInt()
        val gap = (em * 0.18f).roundToInt()
        val thick = max(1, (em * 0.06f).roundToInt())
        val w = max(num.width, den.width) + 2 * pad
        val bar = ms[2].measure(Constraints.fixed(w, thick))
        val barY = num.height + gap
        val h = barY + thick + gap + den.height
        // the bar sits on the math axis (centre of − and =), wherever the font puts it
        val baseline = barY + thick / 2 + axis
        layout(w, h, mapOf(FirstBaseline to baseline, LastBaseline to baseline)) {
            num.placeRelative((w - num.width) / 2, 0)
            bar.placeRelative(0, barY)
            den.placeRelative((w - den.width) / 2, barY + thick + gap)
        }
    }
}

@Composable
private fun ScriptsView(
    base: @Composable () -> Unit,
    sup: (@Composable () -> Unit)?,
    sub: (@Composable () -> Unit)?,
    st: MathStyle
) {
    val em = with(LocalDensity.current) { st.fontSize.toPx() }
    Layout(content = {
        base()
        sup?.invoke()
        sub?.invoke()
    }) { ms, _ ->
        val b = ms[0].measure(Constraints())
        var idx = 1
        val supP = if (sup != null) ms[idx++].measure(Constraints()) else null
        val subP = if (sub != null) ms[idx].measure(Constraints()) else null
        val bBase = b.baselineOr()
        // a base taller than a bracket (fraction, matrix, big operator) takes its scripts at its corners
        val tall = b.height > em * 1.3f
        val supBaseline = supP?.let { if (tall) (it.baselineOr() * 0.55f).roundToInt() else bBase - (em * 0.42f).roundToInt() }
        val subBaseline = subP?.let { if (tall) b.height - (it.height - it.baselineOr()) + (em * 0.1f).roundToInt() else bBase + (em * 0.24f).roundToInt() }
        val supTop = if (supP != null && supBaseline != null) supBaseline - supP.baselineOr() else 0
        val subBottom = if (subP != null && subBaseline != null) subBaseline + (subP.height - subP.baselineOr()) else 0
        val top = minOf(0, supTop)
        val bottom = maxOf(b.height, subBottom)
        val gap = (em * 0.04f).roundToInt()
        val w = b.width + gap + maxOf(supP?.width ?: 0, subP?.width ?: 0)
        val shift = -top
        layout(w, bottom - top, mapOf(FirstBaseline to bBase + shift, LastBaseline to bBase + shift)) {
            b.placeRelative(0, shift)
            if (supP != null && supBaseline != null) supP.placeRelative(b.width + gap, supBaseline - supP.baselineOr() + shift)
            if (subP != null && subBaseline != null) subP.placeRelative(b.width + gap, subBaseline - subP.baselineOr() + shift)
        }
    }
}

@Composable
private fun RootView(r: MathNode.Root, st: MathStyle) {
    val em = with(LocalDensity.current) { st.fontSize.toPx() }
    val geometry = remember { FloatArray(2) } // [x where the radical sign starts, top gap]
    val color = st.color
    Layout(
        content = {
            MathNodeView(r.radicand, st)
            r.index?.let { MathNodeView(it, st.script().script()) }
        },
        modifier = Modifier.drawBehind { drawRadical(geometry[0], em, color) }
    ) { ms, _ ->
        val rad = ms[0].measure(Constraints())
        val idx = if (ms.size > 1) ms[1].measure(Constraints()) else null
        val lead = (em * 0.62f).roundToInt()
        val topGap = (em * 0.14f).roundToInt()
        val idxShift = idx?.let { max(0, it.width - (lead * 0.45f).roundToInt()) } ?: 0
        val w = idxShift + lead + rad.width + (em * 0.08f).roundToInt()
        // strut: √x and √b get the same bar height (digit height), and the hook reaches just below the baseline
        val radAsc = max(rad.baselineOr(), (em * 0.76f).roundToInt())
        val radDesc = max(rad.height - rad.baselineOr(), (em * 0.08f).roundToInt())
        val h = topGap + radAsc + radDesc
        geometry[0] = idxShift.toFloat()
        val baseline = topGap + radAsc
        layout(w, h, mapOf(FirstBaseline to baseline, LastBaseline to baseline)) {
            rad.placeRelative(idxShift + lead, baseline - rad.baselineOr())
            idx?.placeRelative(0, (h * 0.5f).roundToInt() - idx.height)
        }
    }
}

private fun DrawScope.drawRadical(startX: Float, em: Float, color: Color) {
    val stroke = max(1f, em * 0.06f)
    val lead = em * 0.62f
    val h = size.height
    val top = stroke / 2
    val path = Path().apply {
        moveTo(startX, h * 0.58f)
        lineTo(startX + lead * 0.22f, h * 0.5f)
        lineTo(startX + lead * 0.55f, h - stroke)
        lineTo(startX + lead * 0.95f, top)
        lineTo(size.width, top)
    }
    drawPath(path, color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** Stretchy delimiters drawn as paths so they always span the full height of their content. */
@Composable
private fun FencedBox(open: String, close: String, st: MathStyle, content: @Composable () -> Unit) {
    val em = with(LocalDensity.current) { st.fontSize.toPx() }
    val color = st.color
    val dw = (em * 0.42f).roundToInt()
    val lw = if (open.isEmpty()) 0 else dw
    val rw = if (close.isEmpty()) 0 else dw
    Layout(
        content = content,
        modifier = Modifier.drawBehind {
            if (open.isNotEmpty()) drawDelimiter(open, 0f, lw.toFloat(), em, color, left = true)
            if (close.isNotEmpty()) drawDelimiter(close, size.width - rw, rw.toFloat(), em, color, left = false)
        }
    ) { ms, _ ->
        val body = ms[0].measure(Constraints())
        val vpad = (em * 0.06f).roundToInt()
        // strut: a bracket is never shorter than a text parenthesis of the font (~0.80 em up, ~0.22 em down)
        val asc = max(body.baselineOr(), (em * 0.80f).roundToInt())
        val desc = max(body.height - body.baselineOr(), (em * 0.22f).roundToInt())
        val h = asc + desc + 2 * vpad
        val baseline = asc + vpad
        layout(lw + body.width + rw, h, mapOf(FirstBaseline to baseline, LastBaseline to baseline)) {
            body.placeRelative(lw, baseline - body.baselineOr())
        }
    }
}

private fun DrawScope.drawDelimiter(d: String, x: Float, w: Float, em: Float, color: Color, left: Boolean) {
    val stroke = max(1f, em * 0.065f)
    val top = stroke
    val bottom = size.height - stroke
    val mid = size.height / 2
    val near = if (left) x + w * 0.3f else x + w * 0.7f
    val far = if (left) x + w * 0.8f else x + w * 0.2f
    val st = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val path = Path()
    when (d) {
        "(", ")" -> { path.moveTo(far, top); path.quadraticBezierTo(near - (far - near) * 0.6f, mid, far, bottom) }
        "[", "]" -> { path.moveTo(far, top); path.lineTo(near, top); path.lineTo(near, bottom); path.lineTo(far, bottom) }
        "⌊", "⌋" -> { path.moveTo(near, top); path.lineTo(near, bottom); path.lineTo(far, bottom) }
        "⌈", "⌉" -> { path.moveTo(far, top); path.lineTo(near, top); path.lineTo(near, bottom) }
        "{", "}" -> {
            val tip = if (left) x + w * 0.1f else x + w * 0.9f
            val c = (near + far) / 2
            path.moveTo(far, top)
            path.cubicTo(c, top, c, top, c, top + (mid - top) * 0.35f)
            path.lineTo(c, mid - (mid - top) * 0.25f)
            path.cubicTo(c, mid, c, mid, tip, mid)
            path.cubicTo(c, mid, c, mid, c, mid + (bottom - mid) * 0.25f)
            path.lineTo(c, bottom - (bottom - mid) * 0.35f)
            path.cubicTo(c, bottom, c, bottom, far, bottom)
        }
        "|" -> { val cx = x + w / 2; path.moveTo(cx, top); path.lineTo(cx, bottom) }
        "‖" -> { val a = x + w * 0.35f; val b = x + w * 0.65f; path.moveTo(a, top); path.lineTo(a, bottom); path.moveTo(b, top); path.lineTo(b, bottom) }
        "⟨", "⟩" -> { path.moveTo(far, top); path.lineTo(near, mid); path.lineTo(far, bottom) }
        "/" -> { path.moveTo(x + w * 0.8f, top); path.lineTo(x + w * 0.2f, bottom) }
        else -> {}
    }
    drawPath(path, color, style = st)
}

@Composable
private fun BigOperatorView(op: MathNode.BigOperator, st: MathStyle) {
    val isWord = op.symbol.any { it in 'a'..'z' }
    val symbolStyle = if (isWord) st else st.scaled(if (st.level == 0) 1.45f else 1.15f)
    if (!op.limitsUnderOver && (op.upper != null || op.lower != null) && op.symbol.any { it in "∫∬∭∮" }) {
        IntegralView(op, symbolStyle, st)
        return
    }
    if (!op.limitsUnderOver || st.level > 0) {
        val upper = op.upper
        val lower = op.lower
        ScriptsView(
            base = { Glyph(op.symbol, symbolStyle, italic = false, rtl = false) },
            sup = if (upper != null) ({ MathNodeView(upper, st.script()) }) else null,
            sub = if (lower != null) ({ MathNodeView(lower, st.script()) }) else null,
            st = st
        )
        return
    }
    val em = with(LocalDensity.current) { st.fontSize.toPx() }
    Layout(content = {
        Glyph(op.symbol, symbolStyle, italic = false, rtl = false)
        op.upper?.let { MathNodeView(it, st.script()) }
        op.lower?.let { MathNodeView(it, st.script()) }
    }, modifier = Modifier.padding(end = 2.dp)) { ms, _ ->
        val sym = ms[0].measure(Constraints())
        var i = 1
        val up = if (op.upper != null) ms[i++].measure(Constraints()) else null
        val low = if (op.lower != null) ms[i].measure(Constraints()) else null
        val gap = (em * 0.1f).roundToInt()
        // glyph boxes are ink-tight, so limits simply sit a small gap above/below the sign
        val pullUp = 0
        val pullLow = 0
        val w = maxOf(sym.width, up?.width ?: 0, low?.width ?: 0)
        val upH = up?.let { max(0, it.height + gap - pullUp) } ?: 0
        val lowTop = upH + sym.height + gap - (if (low != null) pullLow else 0)
        val h = max(upH + sym.height, low?.let { lowTop + it.height } ?: 0)
        val baseline = upH + sym.baselineOr()
        layout(w, h, mapOf(FirstBaseline to baseline, LastBaseline to baseline)) {
            up?.placeRelative((w - up.width) / 2, 0)
            sym.placeRelative((w - sym.width) / 2, upH)
            low?.placeRelative((w - low.width) / 2, lowTop)
        }
    }
}

/** ∫ with its limits at the top-right and bottom-right of the (slanted) sign, as in printed textbooks. */
@Composable
private fun IntegralView(op: MathNode.BigOperator, symbolStyle: MathStyle, st: MathStyle) {
    val em = with(LocalDensity.current) { st.fontSize.toPx() }
    Layout(content = {
        Glyph(op.symbol, symbolStyle, italic = false, rtl = false)
        op.upper?.let { MathNodeView(it, st.script()) }
        op.lower?.let { MathNodeView(it, st.script()) }
    }) { ms, _ ->
        val sym = ms[0].measure(Constraints())
        var i = 1
        val up = if (op.upper != null) ms[i++].measure(Constraints()) else null
        val low = if (op.lower != null) ms[i].measure(Constraints()) else null
        // the sign's ink overhangs its advance width (top hook to the right), so the upper limit starts past it;
        // the lower limit sits just below and right of the bottom hook (a Persian zero «۰» is a dot and must not
        // touch the stem, or it reads as punctuation)
        // (the sign's box is its ink: limits hang at its top-right and bottom-right corners)
        val upX = sym.width + (em * 0.06f).roundToInt()
        val lowX = sym.width + (em * 0.02f).roundToInt() // clear of the bottom hook: a Persian «۰» must not touch it
        val upY = -((up?.height ?: 0) * 0.35f).roundToInt()
        val lowY = sym.height - ((low?.height ?: 0) * 0.6f).roundToInt()
        val top = minOf(0, upY)
        val bottom = maxOf(sym.height, low?.let { lowY + it.height } ?: 0)
        val w = maxOf(sym.width, up?.let { upX + it.width } ?: 0, low?.let { lowX + it.width } ?: 0) + (em * 0.12f).roundToInt()
        val shift = -top
        val baseline = sym.baselineOr() + shift
        layout(w, bottom - top, mapOf(FirstBaseline to baseline, LastBaseline to baseline)) {
            sym.placeRelative(0, shift)
            up?.placeRelative(upX, upY + shift)
            low?.placeRelative(lowX, lowY + shift)
        }
    }
}

/** Matrix / cases grid: columns aligned, rows aligned on their baselines, centred on the math axis. */
@Composable
private fun GridView(rows: List<List<MathNode>>, st: MathStyle, leftAlign: Boolean) {
    val em = with(LocalDensity.current) { st.fontSize.toPx() }
    val axis = rememberAxis(st)
    val cols = rows.maxOfOrNull { it.size } ?: 0
    Layout(content = {
        rows.forEach { r -> for (c in 0 until cols) { val n = r.getOrNull(c); if (n != null) MathNodeView(n, st) else Box(Modifier) } }
    }) { ms, _ ->
        val ps = ms.map { it.measure(Constraints()) }
        val colGap = (em * if (leftAlign) 1.0f else 0.8f).roundToInt()
        val rowGap = (em * 0.42f).roundToInt()
        val colW = IntArray(cols)
        // strut per row (digit height / small depth) so rows of short cells are evenly spaced
        val rowAsc = IntArray(rows.size) { (em * 0.74f).roundToInt() }
        val rowDesc = IntArray(rows.size) { (em * 0.06f).roundToInt() }
        rows.indices.forEach { r ->
            for (c in 0 until cols) {
                val p = ps[r * cols + c]
                colW[c] = max(colW[c], p.width)
                val b = if (p.height == 0) 0 else p.baselineOr()
                rowAsc[r] = max(rowAsc[r], b)
                rowDesc[r] = max(rowDesc[r], p.height - b)
            }
        }
        val pad = (em * 0.15f).roundToInt()
        val w = colW.sum() + colGap * max(0, cols - 1) + 2 * pad
        val h = rows.indices.sumOf { rowAsc[it] + rowDesc[it] } + rowGap * max(0, rows.size - 1)
        val baseline = h / 2 + axis
        layout(w, h, mapOf(FirstBaseline to baseline, LastBaseline to baseline)) {
            var y = 0
            rows.indices.forEach { r ->
                var x = pad
                for (c in 0 until cols) {
                    val p = ps[r * cols + c]
                    val px = if (leftAlign) x else x + (colW[c] - p.width) / 2
                    val b = if (p.height == 0) 0 else p.baselineOr()
                    p.placeRelative(px, y + rowAsc[r] - b)
                    x += colW[c] + colGap
                }
                y += rowAsc[r] + rowDesc[r] + rowGap
            }
        }
    }
}

@Composable
private fun AccentView(a: MathNode.Accent, st: MathStyle) {
    val em = with(LocalDensity.current) { st.fontSize.toPx() }
    val color = st.color
    val markH = (em * 0.22f).roundToInt()
    val stroke = max(1f, em * 0.055f)
    // y (in this box) where the mark is drawn; written during layout, read during draw (no state, no recomposition)
    val markY = remember { FloatArray(1) }
    Layout(
        content = { MathNodeView(a.base, st) },
        modifier = Modifier.drawBehind {
            val y = markY[0]
            when (a.accent) {
                "→" -> {
                    drawLine(color, Offset(0f, y + stroke), Offset(size.width, y + stroke), stroke)
                    drawLine(color, Offset(size.width, y + stroke), Offset(size.width - em * 0.2f, y + stroke - em * 0.1f), stroke)
                    drawLine(color, Offset(size.width, y + stroke), Offset(size.width - em * 0.2f, y + stroke + em * 0.1f), stroke)
                }
                "^" -> {
                    val cx = size.width / 2
                    drawLine(color, Offset(cx - em * 0.2f, y + markH * 0.8f), Offset(cx, y), stroke)
                    drawLine(color, Offset(cx, y), Offset(cx + em * 0.2f, y + markH * 0.8f), stroke)
                }
                "˙", "¨" -> drawCircle(color, radius = stroke * 1.2f, center = Offset(size.width / 2, y + stroke))
                else -> drawLine(color, Offset(0f, y), Offset(size.width, y), stroke)
            }
        }
    ) { ms, _ ->
        val b = ms[0].measure(Constraints())
        if (a.under) {
            val h = b.height + markH
            markY[0] = h - stroke
            val baseline = b.baselineOr()
            return@Layout layout(b.width, h, mapOf(FirstBaseline to baseline, LastBaseline to baseline)) { b.placeRelative(0, 0) }
        }
        // glyph boxes are ink-tight, so the top of the base's box is the top of its ink (x̄ low, Ā high)
        val inkTop = 0f
        val extent = when (a.accent) { "^" -> markH * 0.8f; "→" -> em * 0.2f + stroke * 2; else -> stroke * 2 }
        val wantTop = inkTop - em * 0.08f - extent
        val pad = if (wantTop < 0f) kotlin.math.ceil(-wantTop).toInt() else 0
        markY[0] = wantTop + pad + when (a.accent) { "→" -> em * 0.1f; "^" -> 0f; else -> stroke }
        val baseline = b.baselineOr() + pad
        layout(b.width, b.height + pad, mapOf(FirstBaseline to baseline, LastBaseline to baseline)) {
            b.placeRelative(0, pad)
        }
    }
}
