package preview

import ir.konkur.planner.art.*
import java.awt.*
import java.awt.font.*
import java.awt.geom.*
import java.awt.image.BufferedImage
import java.io.File
import java.text.AttributedString

object J2Fonts {
    val dir = "/workspace/konkur/app/app/src/main/res/font"
    private val cache = HashMap<String, Font>()
    fun get(family: String, weight: Int): Font {
        val file = when (family) {
            "shabnam" -> if (weight >= 2) "shabnam_bold" else "shabnam_regular"
            "sahel" -> when { weight >= 3 -> "sahel_black"; weight >= 2 -> "sahel_bold"; else -> "sahel_regular" }
            "samim" -> if (weight >= 2) "samim_bold" else "samim_regular"
            else -> when (weight) { 3 -> "vazirmatn_black"; 2 -> "vazirmatn_bold"; 1 -> "vazirmatn_medium"; else -> "vazirmatn_regular" }
        }
        return cache.getOrPut(file) { Font.createFont(Font.TRUETYPE_FONT, File("$dir/$file.ttf")) }
    }
}

class Java2DGfx(val img: BufferedImage, var family: String = "vazirmatn") : Gfx {
    val g: Graphics2D = img.createGraphics().apply {
        setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON)
        setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE)
    }
    override val w = img.width.toFloat()
    override val h = img.height.toFloat()
    private fun col(c: Int) = Color(c, true)
    override fun roundRect(x: Float, y: Float, ww: Float, hh: Float, r: Float, color: Int) {
        if (ww <= 0 || hh <= 0) return
        g.paint = col(color); g.fill(RoundRectangle2D.Float(x, y, ww, hh, 2 * r, 2 * r))
    }
    override fun roundRectGrad(x: Float, y: Float, ww: Float, hh: Float, r: Float, c1: Int, c2: Int, diagonal: Boolean) {
        if (ww <= 0 || hh <= 0) return
        g.paint = if (diagonal) GradientPaint(x + ww, y, col(c1), x, y + hh, col(c2)) else GradientPaint(x, y + hh, col(c1), x, y, col(c2))
        g.fill(RoundRectangle2D.Float(x, y, ww, hh, 2 * r, 2 * r))
    }
    override fun roundRectStroke(x: Float, y: Float, ww: Float, hh: Float, r: Float, stroke: Float, color: Int) {
        g.paint = col(color); g.stroke = BasicStroke(stroke); g.draw(RoundRectangle2D.Float(x, y, ww, hh, 2 * r, 2 * r))
    }
    override fun circle(cx: Float, cy: Float, r: Float, color: Int) { g.paint = col(color); g.fill(Ellipse2D.Float(cx - r, cy - r, 2 * r, 2 * r)) }
    override fun arc(cx: Float, cy: Float, r: Float, stroke: Float, startDeg: Float, sweepDeg: Float, color: Int, c2: Int?) {
        g.stroke = BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
        if (c2 == null || sweepDeg >= 359.9f) {
            g.paint = col(color); g.draw(Arc2D.Float(cx - r, cy - r, 2 * r, 2 * r, -startDeg, -sweepDeg, Arc2D.OPEN)); return
        }
        val n = 48
        for (i in 0 until n) {
            val t = i / (n - 1f)
            g.paint = col(ir.konkur.planner.art.Col.mix(color, c2, t))
            g.draw(Arc2D.Float(cx - r, cy - r, 2 * r, 2 * r, -(startDeg + sweepDeg * i / n), -(sweepDeg / n) * 1.05f, Arc2D.OPEN))
        }
    }
    override fun line(x1: Float, y1: Float, x2: Float, y2: Float, stroke: Float, color: Int) {
        g.paint = col(color); g.stroke = BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND); g.draw(Line2D.Float(x1, y1, x2, y2))
    }
    override fun path(xs: FloatArray, ys: FloatArray, stroke: Float, color: Int, fillTo: Float?, fillColor: Int) {
        val p = Path2D.Float(); p.moveTo(xs[0], ys[0]); for (i in 1 until xs.size) p.lineTo(xs[i], ys[i])
        if (fillTo != null) { val f = Path2D.Float(p); f.lineTo(xs.last(), fillTo); f.lineTo(xs[0], fillTo); f.closePath(); g.paint = col(fillColor); g.fill(f) }
        g.paint = col(color); g.stroke = BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND); g.draw(p)
    }
    private fun font(size: Float, weight: Int) = J2Fonts.get(family, weight).deriveFont(size)
    private fun layout(s: String, size: Float, weight: Int): TextLayout {
        val a = AttributedString(s)
        a.addAttribute(TextAttribute.FONT, font(size, weight))
        a.addAttribute(TextAttribute.RUN_DIRECTION, TextAttribute.RUN_DIRECTION_RTL)
        return TextLayout(a.iterator, g.fontRenderContext)
    }
    override fun measure(s: String, size: Float, weight: Weight): Float = if (s.isEmpty()) 0f else layout(s, size, weight).advance
    override fun text(s: String, x: Float, top: Float, width: Float, size: Float, color: Int, weight: Weight, align: Align, minScale: Float): Float {
        if (s.isEmpty() || width <= 2) return size
        var sz = size
        var tl = layout(s, sz, weight)
        if (tl.advance > width) { sz = (size * width / tl.advance).coerceAtLeast(size * minScale); tl = layout(s, sz, weight) }
        var str = s
        while (tl.advance > width && str.length > 1) { str = str.dropLast(1); tl = layout(str.trimEnd() + "…", sz, weight) }
        val adv = tl.advance
        val px = when (align) { Align.RIGHT -> x + width - adv; Align.LEFT -> x; Align.CENTER -> x + (width - adv) / 2 }
        val lh = tl.ascent + tl.descent
        val base = top + (size * 1.25f - lh) / 2 + tl.ascent
        g.paint = col(color); tl.draw(g, px, base)
        return sz
    }
    override fun paragraph(s: String, x: Float, top: Float, width: Float, size: Float, color: Int, weight: Weight, align: Align, maxLines: Int, lineHeight: Float): Float {
        if (s.isEmpty()) return 0f
        val words = s.split(' ')
        val lines = mutableListOf<String>()
        var cur = ""
        for (wd in words) {
            val t = if (cur.isEmpty()) wd else "$cur $wd"
            if (measure(t, size, weight) <= width || cur.isEmpty()) cur = t else { lines += cur; cur = wd }
        }
        if (cur.isNotEmpty()) lines += cur
        val shown = lines.take(maxLines).toMutableList()
        if (lines.size > maxLines) shown[maxLines - 1] = shown[maxLines - 1] + "…"
        var y = top
        for (l in shown) { text(l, x, y, width, size, color, weight, align, 0.8f); y += size * lineHeight }
        return y - top
    }
}
