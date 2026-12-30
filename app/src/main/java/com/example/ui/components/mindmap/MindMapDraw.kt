package com.example.ui.components.mindmap

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import kotlin.math.cos
import kotlin.math.sin

/*
 * رسم گره‌ها و اتصال‌های نمودار درختی: گره‌های گرادیانی/شیشه‌ای با سایهٔ نرم یا هالهٔ رنگی (تیره)،
 * نشانهٔ هر گره، و منحنی‌های اتصال که رسم می‌شوند و یک نقطهٔ نور رویشان جریان دارد.
 * ترتیب رسم: اول همهٔ اتصال‌ها، بعد گره‌ها و متن‌ها (برچسب همیشه روی خط است).
 */

internal fun Color.argbLong(): Long = toArgb().toLong() and 0xFFFFFFFFL

/** رنگ‌های نهایی یک گره (همه از قبل با کنتراست ≥ ۴٫۵ بررسی شده‌اند). */
data class NodeStyle(
    val fillTop: Color,
    val fillBottom: Color,
    val rim: Color,
    val title: Color,
    val detail: Color,
    val iconBg: Color,
    val iconFg: Color,
    val glow: Color,
    val solid: Boolean
)

object MindStyles {
    /**
     * @param surface رنگ سطح کدر زیر بوم
     * @param onSurface رنگ متن عادی تم
     */
    fun styleFor(kind: MindNodeKind, color: Long, surface: Long, onSurface: Long, dark: Boolean): NodeStyle = when (kind) {
        MindNodeKind.ROOT, MindNodeKind.BRANCH -> {
            // پر و پررنگ با متن سفید: رنگ آن‌قدر تیره می‌شود که سفید رویش ≥ ۷ باشد (حاشیهٔ امن برای برق بالایی)
            val base = MindContrast.darkFillForWhiteText(color, 7.0)
            val deeper = MindContrast.blend(base, 0xFF000000L, if (kind == MindNodeKind.ROOT) 0.30f else 0.18f)
            NodeStyle(
                fillTop = Color(base), fillBottom = Color(deeper),
                rim = Color.White.copy(alpha = 0.35f),
                title = Color.White, detail = Color.White.copy(alpha = 0.92f),
                iconBg = Color.White.copy(alpha = 0.95f), iconFg = Color(base),
                glow = Color(color).copy(alpha = if (dark) 0.45f else 0.30f), solid = true
            )
        }
        MindNodeKind.LEAF -> {
            val fill = MindContrast.blend(surface, color, if (dark) 0.20f else 0.09f)
            val fill2 = MindContrast.blend(surface, color, if (dark) 0.12f else 0.04f)
            val title = MindContrast.readable(color, fill, 4.5)
            val detail = MindContrast.readable(onSurface, fill, 7.0)
            NodeStyle(
                fillTop = Color(fill), fillBottom = Color(fill2),
                rim = Color(color).copy(alpha = if (dark) 0.55f else 0.40f),
                title = Color(title), detail = Color(detail),
                iconBg = Color(MindContrast.darkFillForWhiteText(color, 4.5)), iconFg = Color.White,
                glow = Color(color).copy(alpha = if (dark) 0.30f else 0.16f), solid = false
            )
        }
    }
}

/** سایهٔ نرم زیر گره بدون قاب‌های تو در تو */
internal fun DrawScope.nodeShadow(left: Float, top: Float, w: Float, h: Float, r: Float, style: NodeStyle, dark: Boolean, a: Float) {
    if (dark) {
        val e = 4f * density
        drawRoundRect(
            style.glow.copy(alpha = style.glow.alpha * 0.28f * a),
            Offset(left - e, top - e * 0.5f),
            Size(w + 2 * e, h + 2 * e),
            CornerRadius(r + e)
        )
    } else {
        drawRoundRect(
            Color.Black.copy(alpha = 0.06f * a),
            Offset(left, top + 3f * density),
            Size(w, h),
            CornerRadius(r)
        )
        drawRoundRect(
            Color.Black.copy(alpha = 0.03f * a),
            Offset(left - 1.5f * density, top + 5.5f * density),
            Size(w + 3f * density, h + 1f * density),
            CornerRadius(r + 2f * density)
        )
    }
}

internal fun DrawScope.nodeBody(left: Float, top: Float, w: Float, h: Float, r: Float, style: NodeStyle, dark: Boolean, a: Float) {
    drawRoundRect(
        Brush.verticalGradient(listOf(style.fillTop, style.fillBottom), top, top + h),
        Offset(left, top),
        Size(w, h),
        CornerRadius(r),
        alpha = a
    )
    drawRoundRect(
        // «معلم ۲۸» mind map: leaves carry a clear 1.5dp border in the branch colour
        style.rim.copy(alpha = if (style.solid) 0.24f else if (dark) 0.85f else 0.80f),
        Offset(left, top),
        Size(w, h),
        CornerRadius(r),
        style = Stroke(if (style.solid) 1.4f * density else 1.6f * density),
        alpha = a
    )
}

/** اتصال منحنی تمیز با رسم تدریجی [progress] و نقطهٔ اتصال شفاف در انتها. */
internal fun DrawScope.connector(path: Path, color: Color, progress: Float, flow: Float, width: Float, animateFlow: Boolean) {
    if (progress <= 0f) return
    val pm = PathMeasure()
    pm.setPath(path, false)
    val len = pm.length
    val seg = Path()
    pm.getSegment(0f, len * progress.coerceIn(0f, 1f), seg, true)
    drawPath(seg, color.copy(alpha = 0.14f), style = Stroke(width * 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(seg, color.copy(alpha = 0.88f), style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
    if (len > 0f) {
        val endPt = pm.getPosition(len * progress.coerceIn(0f, 1f))
        drawCircle(color.copy(alpha = 0.92f), width * 1.15f, endPt)
    }
    if (animateFlow && progress >= 1f && len > 0f) {
        val p = pm.getPosition(len * flow)
        drawCircle(Color.White.copy(alpha = 0.9f), width * 0.8f, p)
        drawCircle(color.copy(alpha = 0.35f), width * 2.0f, p)
    }
}

/** نشانهٔ داخل دایرهٔ کوچک گره. */
internal fun DrawScope.nodeIcon(icon: MindNodeIcon, c: Offset, size: Float, bg: Color, fg: Color, a: Float) {
    val r = size / 2f
    drawCircle(bg.copy(alpha = bg.alpha * a), r, c)
    val s = r * 0.55f
    val w = r * 0.16f
    val col = fg.copy(alpha = fg.alpha * a)
    when (icon) {
        MindNodeIcon.TARGET -> {
            drawCircle(col, s, c, style = Stroke(w)); drawCircle(col, s * 0.45f, c)
        }
        MindNodeIcon.STEP -> {
            val p = Path().apply {
                moveTo(c.x - s, c.y + s * 0.8f); lineTo(c.x - s, c.y + s * 0.2f); lineTo(c.x - s * 0.3f, c.y + s * 0.2f)
                lineTo(c.x - s * 0.3f, c.y - s * 0.4f); lineTo(c.x + s * 0.4f, c.y - s * 0.4f); lineTo(c.x + s * 0.4f, c.y - s); lineTo(c.x + s, c.y - s)
            }
            drawPath(p, col, style = Stroke(w, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        MindNodeIcon.KEY -> {
            drawCircle(col, s * 0.42f, Offset(c.x - s * 0.45f, c.y), style = Stroke(w))
            drawLine(col, Offset(c.x - s * 0.05f, c.y), Offset(c.x + s, c.y), w, StrokeCap.Round)
            drawLine(col, Offset(c.x + s * 0.65f, c.y), Offset(c.x + s * 0.65f, c.y + s * 0.4f), w, StrokeCap.Round)
        }
        MindNodeIcon.RULE -> {
            drawLine(col, Offset(c.x, c.y - s), Offset(c.x, c.y + s), w, StrokeCap.Round)
            drawLine(col, Offset(c.x - s, c.y - s * 0.5f), Offset(c.x + s, c.y - s * 0.5f), w, StrokeCap.Round)
            drawLine(col, Offset(c.x - s * 0.5f, c.y + s), Offset(c.x + s * 0.5f, c.y + s), w, StrokeCap.Round)
        }
        MindNodeIcon.CODE -> {
            drawLine(col, Offset(c.x - s * 0.4f, c.y - s), Offset(c.x - s * 0.7f, c.y + s), w, StrokeCap.Round)
            drawLine(col, Offset(c.x + s * 0.6f, c.y - s), Offset(c.x + s * 0.3f, c.y + s), w, StrokeCap.Round)
            drawLine(col, Offset(c.x - s, c.y - s * 0.35f), Offset(c.x + s, c.y - s * 0.35f), w, StrokeCap.Round)
            drawLine(col, Offset(c.x - s, c.y + s * 0.35f), Offset(c.x + s, c.y + s * 0.35f), w, StrokeCap.Round)
        }
        MindNodeIcon.SHAPE -> rotate(45f, c) { drawRect(col, Offset(c.x - s * 0.7f, c.y - s * 0.7f), Size(s * 1.4f, s * 1.4f), style = Stroke(w)) }
        MindNodeIcon.WARN -> {
            val p = Path().apply { moveTo(c.x, c.y - s); lineTo(c.x + s, c.y + s * 0.8f); lineTo(c.x - s, c.y + s * 0.8f); close() }
            drawPath(p, col, style = Stroke(w, join = StrokeJoin.Round))
            drawLine(col, Offset(c.x, c.y - s * 0.3f), Offset(c.x, c.y + s * 0.25f), w, StrokeCap.Round)
        }
        MindNodeIcon.BOOK -> {
            drawRect(col, Offset(c.x - s, c.y - s * 0.7f), Size(s * 0.95f, s * 1.4f), style = Stroke(w))
            drawRect(col, Offset(c.x + s * 0.05f, c.y - s * 0.7f), Size(s * 0.95f, s * 1.4f), style = Stroke(w))
        }
        MindNodeIcon.STAR -> {
            val p = Path()
            for (k in 0 until 10) {
                val rr = if (k % 2 == 0) s else s * 0.45f
                val ang = -Math.PI / 2 + k * Math.PI / 5
                val x = c.x + (rr * cos(ang)).toFloat()
                val y = c.y + (rr * sin(ang)).toFloat()
                if (k == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            p.close()
            drawPath(p, col)
        }
        MindNodeIcon.LEAF -> {
            val p = Path().apply {
                moveTo(c.x - s, c.y + s); quadraticTo(c.x - s, c.y - s, c.x + s, c.y - s); quadraticTo(c.x + s, c.y + s, c.x - s, c.y + s); close()
            }
            drawPath(p, col)
        }
    }
}

/** گره کامل (سایه، بدنه، نشانه، متن). [left] مختصات رسم (پس از آینه شدن در RTL). */
internal fun DrawScope.drawPlacedNode(p: PlacedNode, left: Float, rtl: Boolean, text: TextLayoutResult, style: NodeStyle, dark: Boolean, a: Float) {
    if (a <= 0f) return
    val r = if (p.kind == MindNodeKind.LEAF) 14f * density else 18f * density
    val rise = (1f - a) * 10f * density
    val top = p.y + rise
    nodeShadow(left, top, p.w, p.h, r, style, dark, a)
    nodeBody(left, top, p.w, p.h, r, style, dark, a)
    val gap = 8f * density
    val iconCx = if (rtl) left + p.w - p.padH - p.iconSize / 2f else left + p.padH + p.iconSize / 2f
    val iconCy = top + p.padV + p.iconSize / 2f
    nodeIcon(p.node.icon, Offset(iconCx, iconCy), p.iconSize, style.iconBg, style.iconFg, a)
    val textLeft = if (rtl) left + p.w - p.padH - p.iconSize - gap - text.size.width else left + p.padH + p.iconSize + gap
    drawText(text, topLeft = Offset(textLeft, top + p.padV), alpha = a)
}
