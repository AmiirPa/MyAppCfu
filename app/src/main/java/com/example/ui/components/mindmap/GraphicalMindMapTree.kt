package com.example.ui.components.mindmap

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalAppThemeController
import com.example.ui.components.gestures.twoFingerZoom
import kotlin.math.floor

/*
 * ─────────────────────────────────────────────────────────────────────────────
 *  نمودار درختی/مایندمپ گرافیکی بدون بریدن متن
 * ─────────────────────────────────────────────────────────────────────────────
 *  • اندازهٔ هر گره از متنِ اندازه‌گیری‌شده با TextMeasurer (بدون maxLines/ellipsis)
 *  • گوشی: درخت عمودی تورفته (هرگز پهن‌تر از صفحه)، تبلت: درخت افقی سه‌ستونه
 *  • بزرگ‌نمایی با دو انگشت و دکمه‌های − / + ، پیمایش افقی وقتی بزرگ‌تر از صفحه است
 *  • لمس شاخه: باز/بسته شدن برگ‌ها با ظاهر شدن پلکانی؛ لمس ریشه: همه باز/بسته
 *  • منحنی‌های اتصال رسم‌شونده با نقطهٔ نور روان؛ با «کاهش حرکت» همه ایستا
 */

/** متن گره: سطر اول پررنگ (عنوان)، بقیه عادی. رسم و اندازه‌گیری هر دو از همین سازنده استفاده می‌کنند. */
internal fun buildNodeLabel(text: String, title: Color, detail: Color): AnnotatedString = buildAnnotatedString {
    val nl = text.indexOf('\n')
    val head = if (nl < 0) text else text.substring(0, nl)
    withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, color = title)) { append(head) }
    if (nl >= 0) withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = detail)) { append(text.substring(nl)) }
}

internal fun nodeTextStyle(base: TextStyle, sp: Float): TextStyle = base.merge(
    TextStyle(
        fontSize = sp.sp,
        lineHeight = (sp * 1.5f).sp,
        textDirection = TextDirection.ContentOrRtl,
        textAlign = TextAlign.Start
    )
)

internal fun measureNode(tm: TextMeasurer, base: TextStyle, text: String, sp: Float, maxWidthPx: Float, title: Color, detail: Color): TextLayoutResult =
    tm.measure(
        buildNodeLabel(text, title, detail),
        style = nodeTextStyle(base, sp),
        softWrap = true,
        constraints = Constraints(maxWidth = floor(maxWidthPx).toInt().coerceAtLeast(1))
    )

@Composable
fun GraphicalMindMapTree(
    root: MindNode,
    accent: Color,
    modifier: Modifier = Modifier,
    tag: String = "graphical_mind_map",
    startExpanded: Boolean = true,
    /** لمس برگ (اگر داده شود): برای نمایش متن کامل برگ در نقشهٔ مفهومی. */
    onTapLeaf: ((MindNode) -> Unit)? = null,
    /** false: بدون نوار «درختی/شعاعی» و دکمه‌های بزرگ‌نمایی (نقشهٔ مفهومی جمع‌وجور). */
    showControls: Boolean = true,
    /** کمینهٔ اندازهٔ قلم گره‌ها (sp، پیش از مقیاس قلم سیستم)؛ ۰ = کمینهٔ پیش‌فرض. */
    fontFloorSp: Float = 0f
) {
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val surface = c.surface.argbLong()
    val onSurface = c.onSurface.argbLong()
    val tm = rememberTextMeasurer(cacheSize = 64)
    val base = MaterialTheme.typography.bodyMedium
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    var expanded by rememberSaveable(root.title, root.children.size) {
        mutableStateOf(if (startExpanded) root.children.indices.toList() else emptyList())
    }
    var zoom by remember { mutableFloatStateOf(1f) }
    // نمای «شعاعی» (مایندمپ دوطرفه با ریشه در مرکز) یا «درختی» (پیش‌فرض قبلی)
    var radialChoice by rememberSaveable(root.title) { mutableStateOf(false) }
    val density = LocalDensity.current
    BoxWithConstraints(modifier.fillMaxWidth().testTag(tag)) {
        val avail = with(density) { maxWidth.toPx() }
        // نمای شعاعی فقط روی صفحهٔ پهن (≥۶۰۰dp)؛ روی گوشی همیشه درخت عمودی خوانا
        val wide = maxWidth >= 600.dp
        val radial = radialChoice && wide && showControls
        val measurer = remember(tm, base) {
            LabelMeasurer { text, sp, maxW, _ ->
                val r = measureNode(tm, base, text, sp, maxW, Color.Black, Color.Black)
                LabelMetrics(r.size.width.toFloat(), r.size.height.toFloat(), r.lineCount)
            }
        }
        val layout = remember(root, avail, expanded, density.density, density.fontScale, measurer, radial, fontFloorSp) {
            if (radial) MindMapLayout.layoutBalanced(root, density.density, measurer, expanded.toSet(), fontFloorSp)
            else MindMapLayout.layout(root, avail, density.density, measurer, expanded.toSet(), fontFloorSp)
        }
        val minZoom = if (radial) 0.35f else 0.6f
        Column {
            if (showControls && wide) MindMapModeBar(radial = radial, accent = accent, onRadial = { r ->
                if (r != radial) {
                    radialChoice = r
                    // نمای شعاعی پهن است: در ابتدا کل نقشه در عرض صفحه جا می‌شود؛ با دو انگشت بزرگ کنید.
                    zoom = if (r) {
                        val w = MindMapLayout.layoutBalanced(root, density.density, measurer, expanded.toSet(), fontFloorSp).width
                        (avail / w).coerceIn(0.35f, 1f)
                    } else 1f
                }
            })
            if (showControls) MindMapZoomBar(zoom, onZoom = { zoom = it.coerceIn(minZoom, 2.2f) }, accent = accent)
            MindMapCanvas(
                layout = layout, tm = tm, base = base, rtl = rtl, dark = dark, surface = surface, onSurface = onSurface,
                accent = accent, zoom = if (showControls) zoom else 1f, availWidth = avail,
                onZoom = { if (showControls) zoom = (zoom * it).coerceIn(minZoom, 2.2f) },
                onTapLeaf = onTapLeaf,
                onTapBranch = { bi ->
                    expanded = if (bi < 0) {
                        if (expanded.size == root.children.size) emptyList() else root.children.indices.toList()
                    } else if (bi in expanded) expanded - bi else expanded + bi
                }
            )
        }
    }
}

/** انتخاب نما: «درختی» یا «شعاعی»؛ قرص انتخاب‌شده با گرادیان رنگ درس. */
@Composable
private fun MindMapModeBar(radial: Boolean, accent: Color, onRadial: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ModePill("نمای درختی", selected = !radial, accent = accent, tag = "mindmap_mode_tree") { onRadial(false) }
        ModePill("نمای شعاعی", selected = radial, accent = accent, tag = "mindmap_mode_radial") { onRadial(true) }
    }
}

@Composable
private fun ModePill(label: String, selected: Boolean, accent: Color, tag: String, onClick: () -> Unit) {
    val fill = Color(MindContrast.darkFillForWhiteText(accent.argbLong()))
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) fill else accent.copy(alpha = 0.10f),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = if (selected) 0f else 0.35f)),
        modifier = Modifier
            .testTag(tag)
            .semantics { this.selected = selected; contentDescription = label }
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun MindMapZoomBar(zoom: Float, onZoom: (Float) -> Unit, accent: Color) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "لمس شاخه = باز/بسته · دو انگشت = بزرگ‌نمایی",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        ZoomButton("−", "کوچک‌نمایی", accent) { onZoom(zoom - 0.2f) }
        ZoomButton("۱×", "اندازهٔ اصلی", accent) { onZoom(1f) }
        ZoomButton("+", "بزرگ‌نمایی", accent) { onZoom(zoom + 0.2f) }
    }
}

@Composable
private fun ZoomButton(label: String, description: String, accent: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.Transparent,
        modifier = Modifier.size(48.dp).semantics { contentDescription = description }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.14f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

/** پیشرفت ظاهر شدن (یک‌باره برای هر چیدمان) و حلقهٔ جریان نور؛ با کاهش حرکت ثابت. */
@Composable
private fun rememberMindMotion(key: Any): Pair<State<Float>, State<Float>> {
    val reduce = com.example.ui.calm.art.reduceMotion()
    val reveal = remember(key) { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(key, reduce) {
        if (reduce) reveal.snapTo(1f) else reveal.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
    }
    // جریان بی‌پایان روی خط‌ها حذف شد (حرکت بی‌معنا)؛ فقط آشکار شدن یک‌بارهٔ درخت هنگام باز شدن می‌ماند.
    val flow = remember { mutableFloatStateOf(0f) }
    return reveal.asState() to flow
}

@Composable
private fun MindMapCanvas(
    layout: MindLayout,
    tm: TextMeasurer,
    base: TextStyle,
    rtl: Boolean,
    dark: Boolean,
    surface: Long,
    onSurface: Long,
    accent: Color,
    zoom: Float,
    availWidth: Float,
    onZoom: (Float) -> Unit,
    onTapLeaf: ((MindNode) -> Unit)? = null,
    onTapBranch: (Int) -> Unit
) {
    val reduce = com.example.ui.calm.art.reduceMotion()
    val (reveal, flow) = rememberMindMotion(layout)
    val styles = remember(layout, dark, surface, onSurface) {
        layout.nodes.map { MindStyles.styleFor(it.kind, it.node.colorArgb, surface, onSurface, dark) }
    }
    val texts = remember(layout, styles, tm, base) {
        layout.nodes.mapIndexed { i, p ->
            measureNode(tm, base, MindMapLayout.labelText(p.node), p.fontSp, p.textMax, styles[i].title, styles[i].detail)
        }
    }
    val description = remember(layout) { layout.nodes.joinToString("؛ ") { MindMapLayout.labelText(it.node).replace('\n', ' ') } }
    val reusablePath = remember(layout) { Path() }
    val density = LocalDensity.current
    val wPx = layout.width * zoom
    val hPx = layout.height * zoom
    val wDp = with(density) { wPx.toDp() }
    val hDp = with(density) { hPx.toDp() }
    val scroll = rememberScrollState()
    Box(
        Modifier
            .fillMaxWidth()
            .clipToBounds()
            .horizontalScroll(scroll, enabled = wPx > availWidth + 1f)
            // فقط دو انگشت مصرف می‌شود؛ پیمایش تک‌انگشتی افقی (بوم) و عمودی (صفحه) آزاد می‌ماند.
            .twoFingerZoom(Unit) { onZoom(it) }
    ) {
        Canvas(
            Modifier
                .size(wDp, hDp)
                .semantics { contentDescription = "نمودار درختی: $description" }
                .pointerInput(layout, zoom, rtl, onTapLeaf) {
                    detectTapGestures { pos ->
                        val x = pos.x / zoom
                        val y = pos.y / zoom
                        val hit = layout.nodes.indexOfFirst { p ->
                            val left = if (rtl) layout.width - p.x - p.w else p.x
                            (p.kind != MindNodeKind.LEAF || onTapLeaf != null) && x in left..(left + p.w) && y in p.y..(p.y + p.h)
                        }
                        if (hit >= 0) {
                            val p = layout.nodes[hit]
                            if (p.kind == MindNodeKind.LEAF) onTapLeaf?.invoke(p.node) else onTapBranch(p.branchIndex)
                        }
                    }
                }
        ) {
            val dotCol = if (dark) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.055f)
            val step = 26.dp.toPx()
            val dr = 1.dp.toPx()
            var gx = step * 0.5f
            while (gx < size.width) {
                var gy = step * 0.5f
                while (gy < size.height) {
                    drawCircle(dotCol, dr, Offset(gx, gy))
                    gy += step
                }
                gx += step
            }
            scale(zoom, pivot = Offset.Zero) {
                drawMindLayout(layout, texts, styles, rtl, dark, reveal.value, flow.value, false, reusablePath)
            }
        }
    }
}

/** ترتیب: اتصال‌ها ← گره‌ها (برچسب‌ها همیشه روی خط‌ها). */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMindLayout(
    layout: MindLayout,
    texts: List<TextLayoutResult>,
    styles: List<NodeStyle>,
    rtl: Boolean,
    dark: Boolean,
    reveal: Float,
    flow: Float,
    animateFlow: Boolean,
    reusablePath: Path
) {
    val n = layout.nodes.size
    fun local(i: Int): Float = ((reveal * (n + 3)) - i).div(3f).coerceIn(0f, 1f)
    fun leftOf(p: PlacedNode) = if (rtl) layout.width - p.x - p.w else p.x
    layout.nodes.forEachIndexed { i, p ->
        if (p.parent < 0) return@forEachIndexed
        val parent = layout.nodes[p.parent]
        val path = if (layout.balanced) balancedConnector(parent, p, leftOf(parent), leftOf(p), reusablePath)
        else connectorPath(parent, p, leftOf(parent), leftOf(p), rtl, layout.horizontal, reusablePath)
        // شاخه‌های اصلی ضخیم‌تر از برگ‌ها (حس شاخهٔ درخت)
        val w = if (layout.balanced && p.kind == MindNodeKind.BRANCH) 3.8f else 2.6f
        connector(path, Color(p.node.colorArgb), local(i), (flow + i * 0.13f) % 1f, w * density, animateFlow)
    }
    layout.nodes.forEachIndexed { i, p ->
        drawPlacedNode(p, leftOf(p), rtl, texts[i], styles[i], dark, local(i))
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.connectorPath(
    parent: PlacedNode, child: PlacedNode, pl: Float, cl: Float, rtl: Boolean, horizontal: Boolean, out: Path
): Path = out.apply {
    reset()
    val cy = child.y + child.h / 2f
    if (horizontal) {
        val py = parent.y + parent.h / 2f
        val sx = if (rtl) pl else pl + parent.w
        val ex = if (rtl) cl + child.w else cl
        val mx = (sx + ex) / 2f
        moveTo(sx, py)
        cubicTo(mx, py, mx, cy, ex, cy)
    } else {
        val inset = 11f * density
        val rail = if (rtl) pl + parent.w - inset else pl + inset
        val ex = if (rtl) cl + child.w else cl
        val turn = 12f * density
        moveTo(rail, parent.y + parent.h)
        lineTo(rail, cy - turn)
        quadraticTo(rail, cy, ex, cy)
    }
}

/** اتصال بزیهٔ نرم در نمای شعاعی: از لبهٔ رو به فرزندِ والد تا لبهٔ رو به والدِ فرزند (در هر دو جهت). */
private fun balancedConnector(parent: PlacedNode, child: PlacedNode, pl: Float, cl: Float, out: Path): Path = out.apply {
    reset()
    val py = parent.y + parent.h / 2f
    val cy = child.y + child.h / 2f
    val childOnRight = cl + child.w / 2f > pl + parent.w / 2f
    val sx = if (childOnRight) pl + parent.w else pl
    val ex = if (childOnRight) cl else cl + child.w
    val mx = (sx + ex) / 2f
    moveTo(sx, py)
    cubicTo(mx, py, mx, cy, ex, cy)
}
