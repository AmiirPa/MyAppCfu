package com.example.data.memorization

import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/*
 * ═══════════════════════════════════════════════════════════════════════════
 *  API پایدار شکل‌های «حفظ‌کردنی‌ها» (MemoFigure) — برای همهٔ کارگرهای محتوا
 * ═══════════════════════════════════════════════════════════════════════════
 *
 *  هر مورد حفظی ([MemoEntry]) می‌تواند یک شکل داشته باشد: `figure = MemoFig.xxx(...)`.
 *  دو نوع پایه:
 *   • [MemoTable]      جدول بومی Compose (راست‌به‌چپ، قابل اسکرول افقی، متن عربی با قلم نسخ).
 *                      برای صرف فعل، اعراب، ضمایر، اعداد، زمان‌های انگلیسی، مقایسه‌ها.
 *   • [MemoSvgFigure]  SVG برداری که با همان رندرگر MiniSvg داخل برنامه رسم می‌شود
 *                      (روشن/تیره با نشانه‌های رنگ accent/ink/muted/soft/good/bad/warn/info).
 *  همهٔ شکل‌ها در برنامه با ضربه بزرگ و با دو انگشت زوم می‌شوند.
 *
 *  سازنده‌ها (همه pure Kotlin، خروجی همیشه در تست با MiniSvg.parse تجزیه می‌شود):
 *   MemoFig.table(title, headers, rows, caption, arabic, firstColumnIsHeader)
 *   MemoFig.timeline(title, events: List<TimePoint>, caption)            خط زمان (راست = قدیمی‌تر)
 *   MemoFig.eras(title, spans: List<TimeSpan>, axisFrom, axisTo, caption) نوار سلسله‌ها/دوره‌ها
 *   MemoFig.numberLine(title, min, max, step, marks, intervals, caption)  محور اعداد و بازه‌ها
 *   MemoFig.graph(title, xMin, xMax, yMin, yMax, curves, points, caption) نمودار تابع / عرضه‌وتقاضا
 *   MemoFig.bars(title, labels, values, caption, unit)                    نمودار میله‌ای
 *   MemoFig.pie(title, labels, values, caption)                          نمودار دایره‌ای (درصد خودکار)
 *   MemoFig.venn2(title, a, b, onlyA, both, onlyB, caption)              نمودار ون دو مجموعه (نسب اربع)
 *   MemoFig.square(title, a, e, i, o, caption)                           مربع تقابل منطق
 *   MemoFig.meter(title, parts: List<Syllable>, feet, caption)           جدول تقطیع هجایی عروض
 *   MemoFig.flow(title, steps, caption)                                  زنجیرهٔ مراحل (راست‌به‌چپ)
 *   MemoFig.cycle(title, steps, caption)                                 چرخه
 *   MemoFig.tree(title, root, children: List<TreeNode>, caption)         طبقه‌بندی درختی (دو سطح)
 *   MemoFig.bands(title, bands: List<Band>, caption)                     نوارهای افقی (اقلیم، لایه‌ها، طیف)
 *   MemoFig.mapSketch(title, regions: List<MapRegion>, caption)          نقشهٔ شماتیک ایران با نقاط/برچسب‌ها
 *
 *  قرارداد: متن‌ها کوتاه (برچسب ≤ ۱۸ نویسه)، اعداد با ارقام فارسی (MemoFig.fa)، شناسه‌ها پایدار.
 *  این امضاها فقط «افزوده» می‌شوند؛ پارامترِ موجود حذف یا جابه‌جا نمی‌شود.
 */

sealed interface MemoFigure {
    val title: String
    val caption: String
}

data class MemoTable(
    override val title: String,
    val headers: List<String>,
    val rows: List<List<String>>,
    override val caption: String = "",
    /** متن خانه‌ها عربی است (قلم نسخ با حرکات). */
    val arabic: Boolean = false,
    /** ستون اول سربرگ ردیف است (پررنگ). */
    val firstColumnIsHeader: Boolean = true,
    /** متن چپ‌به‌راست (جدول‌های انگلیسی). */
    val ltr: Boolean = false
) : MemoFigure

data class MemoSvgFigure(
    override val title: String,
    val svg: String,
    override val caption: String = ""
) : MemoFigure

data class TimePoint(val label: String, val year: Double, val yearLabel: String = "")
data class TimeSpan(val label: String, val from: Double, val to: Double, val tone: String = "accent")
data class Mark(val value: Double, val label: String = "")
data class Interval(val from: Double, val to: Double, val closedFrom: Boolean = true, val closedTo: Boolean = true, val tone: String = "accent")
data class Curve(val label: String, val points: List<Pair<Double, Double>>, val tone: String = "accent", val dashed: Boolean = false) {
    companion object {
        fun of(label: String, xMin: Double, xMax: Double, tone: String = "accent", samples: Int = 48, f: (Double) -> Double): Curve =
            Curve(label, (0..samples).map { i -> val x = xMin + (xMax - xMin) * i / samples; x to f(x) }, tone)
    }
}
data class PlotPoint(val x: Double, val y: Double, val label: String = "", val tone: String = "bad")
/** یک هجا: [text] بخش واژه، [long] = بلند (–)، کوتاه (U). */
data class Syllable(val text: String, val long: Boolean)
data class TreeNode(val label: String, val children: List<String> = emptyList())
data class Band(val label: String, val note: String = "", val tone: String = "accent")
/** [x],[y] در قاب ۰..۱ نقشهٔ شماتیک ایران (۰,۰ = شمال‌غرب). */
data class MapRegion(val label: String, val x: Double, val y: Double, val tone: String = "accent")

object MemoFig {

    private const val W = 340

    // ── ابزار ──
    private val faDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    /** ارقام لاتین → فارسی (نقطهٔ اعشار → «٫»). */
    fun fa(s: String): String = buildString(s.length) {
        for (c in s) when (c) {
            in '0'..'9' -> append(faDigits[c - '0'])
            '.' -> append('٫')
            else -> append(c)
        }
    }

    fun fa(n: Number): String {
        val d = n.toDouble()
        val s = if (abs(d - d.roundToInt()) < 1e-9) d.roundToInt().toString() else String.format(Locale.US, "%.2f", d).trimEnd('0').trimEnd('.')
        return fa(s).replace("-", "−")
    }

    private fun esc(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
    private fun n(v: Double) = String.format(Locale.US, "%.1f", v)
    private fun n(v: Int) = v.toString()

    private fun text(x: Double, y: Double, s: String, size: Int = 11, anchor: String = "middle", fill: String = "ink", bold: Boolean = false) =
        "<text x=\"${n(x)}\" y=\"${n(y)}\" font-size=\"$size\" text-anchor=\"$anchor\" fill=\"$fill\"${if (bold) " font-weight=\"bold\"" else ""}>${esc(s)}</text>"

    private fun svg(h: Int, body: String) = "<svg viewBox=\"0 0 $W $h\">$body</svg>"

    /** کوتاه‌کردن برچسب تا [max] نویسه. */
    private fun clip(s: String, max: Int) = if (s.length <= max) s else s.take(max - 1) + "…"

    // ── جدول ──
    fun table(
        title: String,
        headers: List<String>,
        rows: List<List<String>>,
        caption: String = "",
        arabic: Boolean = false,
        firstColumnIsHeader: Boolean = true,
        ltr: Boolean = false
    ): MemoTable = MemoTable(title, headers, rows, caption, arabic, firstColumnIsHeader, ltr)

    // ── خط زمان (راست‌به‌چپ: قدیمی‌ترین سمت راست) ──
    fun timeline(title: String, events: List<TimePoint>, caption: String = ""): MemoSvgFigure {
        require(events.isNotEmpty())
        val sorted = events.sortedBy { it.year }
        val minY = sorted.first().year
        val maxY = sorted.last().year
        val left = 22.0
        val right = W - 22.0
        val axisY = 70.0
        fun xOf(y: Double) = if (maxY == minY) (left + right) / 2 else right - (y - minY) / (maxY - minY) * (right - left)
        val h = 140
        val sb = StringBuilder()
        sb.append("<line x1=\"${n(left - 8)}\" y1=\"${n(axisY)}\" x2=\"${n(right + 8)}\" y2=\"${n(axisY)}\" stroke=\"muted\" stroke-width=\"2\" stroke-linecap=\"round\"/>")
        sb.append("<line x1=\"${n(right)}\" y1=\"${n(axisY)}\" x2=\"${n(left)}\" y2=\"${n(axisY)}\" stroke=\"accent\" stroke-width=\"3\" stroke-linecap=\"round\" stroke-dasharray=\"320\" stroke-dashoffset=\"0\"><animate attributeName=\"stroke-dashoffset\" values=\"320;0\" dur=\"1.4s\" fill=\"freeze\"/></line>")
        sb.append("<polygon points=\"${n(left - 12)},${n(axisY)} ${n(left - 4)},${n(axisY - 5)} ${n(left - 4)},${n(axisY + 5)}\" fill=\"accent\"/>")
        sorted.forEachIndexed { i, e ->
            val x = xOf(e.year)
            val up = i % 2 == 0
            val ly = if (up) axisY - 30 else axisY + 40
            val yy = if (up) axisY - 14 else axisY + 22
            sb.append("<line x1=\"${n(x)}\" y1=\"${n(axisY)}\" x2=\"${n(x)}\" y2=\"${n(if (up) axisY - 22 else axisY + 28)}\" stroke=\"muted\" stroke-width=\"1\" stroke-dasharray=\"2 2\"/>")
            sb.append("<circle cx=\"${n(x)}\" cy=\"${n(axisY)}\" r=\"5\" fill=\"surface\" stroke=\"accent\" stroke-width=\"2.5\"/>")
            sb.append(text(x, yy, e.yearLabel.ifBlank { fa(e.year) }, 9, fill = "accent", bold = true))
            sb.append(text(x, ly, clip(e.label, 16), 10))
        }
        return MemoSvgFigure(title, svg(h, sb.toString()), caption)
    }

    // ── نوار دوره‌ها/سلسله‌ها ──
    fun eras(title: String, spans: List<TimeSpan>, axisFrom: Double? = null, axisTo: Double? = null, caption: String = "", tickLabels: List<Mark> = emptyList()): MemoSvgFigure {
        require(spans.isNotEmpty())
        val a = axisFrom ?: spans.minOf { it.from }
        val b = axisTo ?: spans.maxOf { it.to }
        val left = 16.0
        val right = W - 16.0
        fun xOf(y: Double) = right - (y - a) / (b - a).coerceAtLeast(1e-9) * (right - left)
        val rowH = 26.0
        val top = 12.0
        val h = (top + spans.size * rowH + 34).toInt()
        val sb = StringBuilder()
        spans.forEachIndexed { i, s ->
            val y = top + i * rowH
            val x1 = xOf(s.to)
            val x2 = xOf(s.from)
            val w = max(x2 - x1, 3.0)
            sb.append("<rect x=\"${n(x1)}\" y=\"${n(y)}\" width=\"${n(w)}\" height=\"${n(rowH - 7)}\" rx=\"5\" fill=\"${s.tone}\" fill-opacity=\"0.85\"><animate attributeName=\"width\" values=\"0;${n(w)}\" dur=\"0.9s\" fill=\"freeze\"/></rect>")
            val label = clip(s.label, 22)
            if (w > label.length * 5.6 + 8) sb.append(text(x1 + w / 2, y + 13.5, label, 10, fill = "on-accent", bold = true))
            else if (x1 > W / 2) sb.append(text(x1 - 4, y + 13.5, label, 10, anchor = "end"))
            else sb.append(text(x2 + 4, y + 13.5, label, 10, anchor = "start"))
        }
        val axisY = top + spans.size * rowH + 4
        sb.append("<line x1=\"${n(left)}\" y1=\"${n(axisY)}\" x2=\"${n(right)}\" y2=\"${n(axisY)}\" stroke=\"muted\" stroke-width=\"1.5\"/>")
        val ticks = tickLabels.ifEmpty { listOf(Mark(a), Mark((a + b) / 2), Mark(b)) }
        ticks.forEach { t ->
            val x = xOf(t.value)
            sb.append("<line x1=\"${n(x)}\" y1=\"${n(axisY - 3)}\" x2=\"${n(x)}\" y2=\"${n(axisY + 3)}\" stroke=\"muted\" stroke-width=\"1.5\"/>")
            sb.append(text(x, axisY + 16, t.label.ifBlank { fa(t.value) }, 9, fill = "muted"))
        }
        return MemoSvgFigure(title, svg(h, sb.toString()), caption)
    }

    // ── محور اعداد (ریاضی چپ‌به‌راست است؛ کوچک‌تر سمت چپ) ──
    fun numberLine(
        title: String,
        min: Double,
        max: Double,
        step: Double = 1.0,
        marks: List<Mark> = emptyList(),
        intervals: List<Interval> = emptyList(),
        caption: String = ""
    ): MemoSvgFigure {
        val left = 20.0
        val right = W - 20.0
        val y = 52.0
        fun xOf(v: Double) = left + (v - min) / (max - min) * (right - left)
        val sb = StringBuilder()
        sb.append("<line x1=\"${n(left - 10)}\" y1=\"${n(y)}\" x2=\"${n(right + 10)}\" y2=\"${n(y)}\" stroke=\"ink\" stroke-width=\"1.6\"/>")
        sb.append("<polygon points=\"${n(right + 14)},${n(y)} ${n(right + 6)},${n(y - 4)} ${n(right + 6)},${n(y + 4)}\" fill=\"ink\"/>")
        var v = min
        var guard = 0
        while (v <= max + 1e-9 && guard++ < 60) {
            val x = xOf(v)
            sb.append("<line x1=\"${n(x)}\" y1=\"${n(y - 4)}\" x2=\"${n(x)}\" y2=\"${n(y + 4)}\" stroke=\"ink\" stroke-width=\"1\"/>")
            sb.append(text(x, y + 18, fa(v), 9, fill = "muted"))
            v += step
        }
        intervals.forEachIndexed { i, iv ->
            val yy = y - 14 - i * 10
            val x1 = xOf(iv.from.coerceIn(min, max))
            val x2 = xOf(iv.to.coerceIn(min, max))
            sb.append("<line x1=\"${n(x1)}\" y1=\"${n(yy)}\" x2=\"${n(x2)}\" y2=\"${n(yy)}\" stroke=\"${iv.tone}\" stroke-width=\"4\" stroke-linecap=\"round\"/>")
            // سری که به لبهٔ محور رسیده یعنی «ادامه دارد» (مثل x > −۳): فلش، نه دایره (فقط نمایش؛ دادهٔ بازه همان است)
            if (iv.from > min) sb.append("<circle cx=\"${n(x1)}\" cy=\"${n(yy)}\" r=\"4.5\" fill=\"${if (iv.closedFrom) iv.tone else "surface"}\" stroke=\"${iv.tone}\" stroke-width=\"2\"/>")
            else sb.append("<polygon points=\"${n(x1 - 8)},${n(yy)} ${n(x1)},${n(yy - 5)} ${n(x1)},${n(yy + 5)}\" fill=\"${iv.tone}\"/>")
            if (iv.to < max) sb.append("<circle cx=\"${n(x2)}\" cy=\"${n(yy)}\" r=\"4.5\" fill=\"${if (iv.closedTo) iv.tone else "surface"}\" stroke=\"${iv.tone}\" stroke-width=\"2\"/>")
            else sb.append("<polygon points=\"${n(x2 + 8)},${n(yy)} ${n(x2)},${n(yy - 5)} ${n(x2)},${n(yy + 5)}\" fill=\"${iv.tone}\"/>")
        }
        marks.forEach { m ->
            val x = xOf(m.value)
            sb.append("<circle cx=\"${n(x)}\" cy=\"${n(y)}\" r=\"4\" fill=\"bad\"/>")
            if (m.label.isNotBlank()) sb.append(text(x, y + 32, clip(m.label, 14), 10, fill = "bad", bold = true))
        }
        return MemoSvgFigure(title, svg(96, sb.toString()), caption)
    }

    // ── نمودار تابع / عرضه و تقاضا ──
    fun graph(
        title: String,
        xMin: Double, xMax: Double, yMin: Double, yMax: Double,
        curves: List<Curve>,
        points: List<PlotPoint> = emptyList(),
        caption: String = "",
        xLabel: String = "x",
        yLabel: String = "y",
        grid: Boolean = true
    ): MemoSvgFigure {
        val h = 240
        val l = 34.0; val r = W - 14.0; val t = 14.0; val b = h - 30.0
        fun px(x: Double) = l + (x - xMin) / (xMax - xMin) * (r - l)
        fun py(y: Double) = b - (y - yMin) / (yMax - yMin) * (b - t)
        val sb = StringBuilder()
        if (grid) {
            val sx = niceStep(xMax - xMin); val sy = niceStep(yMax - yMin)
            var gx = kotlin.math.ceil(xMin / sx) * sx
            while (gx <= xMax + 1e-9) {
                sb.append("<line x1=\"${n(px(gx))}\" y1=\"${n(t)}\" x2=\"${n(px(gx))}\" y2=\"${n(b)}\" stroke=\"muted\" stroke-opacity=\"0.25\" stroke-width=\"0.8\"/>")
                sb.append(text(px(gx), b + 13, fa(gx), 8, fill = "muted"))
                gx += sx
            }
            var gy = kotlin.math.ceil(yMin / sy) * sy
            while (gy <= yMax + 1e-9) {
                sb.append("<line x1=\"${n(l)}\" y1=\"${n(py(gy))}\" x2=\"${n(r)}\" y2=\"${n(py(gy))}\" stroke=\"muted\" stroke-opacity=\"0.25\" stroke-width=\"0.8\"/>")
                sb.append(text(l - 4, py(gy) + 3, fa(gy), 8, anchor = "end", fill = "muted"))
                gy += sy
            }
        }
        val ax0 = if (0.0 in yMin..yMax) py(0.0) else b
        val ay0 = if (0.0 in xMin..xMax) px(0.0) else l
        sb.append("<line x1=\"${n(l)}\" y1=\"${n(ax0)}\" x2=\"${n(r)}\" y2=\"${n(ax0)}\" stroke=\"ink\" stroke-width=\"1.4\"/>")
        sb.append("<line x1=\"${n(ay0)}\" y1=\"${n(b)}\" x2=\"${n(ay0)}\" y2=\"${n(t)}\" stroke=\"ink\" stroke-width=\"1.4\"/>")
        sb.append(text(r - 2, ax0 - 5, xLabel, 10, anchor = "end", fill = "muted", bold = true))
        sb.append(text(ay0 + 5, t + 9, yLabel, 10, anchor = "start", fill = "muted", bold = true))
        curves.forEachIndexed { ci, c ->
            val pts = c.points.filter { it.second.isFinite() && it.second in (yMin - (yMax - yMin))..(yMax + (yMax - yMin)) }
            if (pts.size >= 2) {
                val d = StringBuilder()
                pts.forEachIndexed { i, (x, y) ->
                    d.append(if (i == 0) "M" else " L").append(n(px(x))).append(' ').append(n(py(y.coerceIn(yMin - 1, yMax + 1).let { min(max(it, yMin - (yMax - yMin) * 0.05), yMax + (yMax - yMin) * 0.05) })))
                }
                sb.append("<path d=\"$d\" fill=\"none\" stroke=\"${c.tone}\" stroke-width=\"2.4\" stroke-linecap=\"round\" stroke-linejoin=\"round\"${if (c.dashed) " stroke-dasharray=\"6 4\"" else ""}/>")
                if (c.label.isNotBlank()) {
                    val last = pts.last { it.second in yMin..yMax }
                    sb.append(text(min(px(last.first), r - 4), max(py(last.second) - 6 - ci * 2, t + 10), clip(c.label, 16), 10, anchor = "end", fill = c.tone, bold = true))
                }
            }
        }
        points.forEach { p ->
            sb.append("<circle cx=\"${n(px(p.x))}\" cy=\"${n(py(p.y))}\" r=\"4\" fill=\"${p.tone}\"/>")
            if (p.label.isNotBlank()) sb.append(text(px(p.x) + 6, py(p.y) - 6, clip(p.label, 16), 9, anchor = "start", fill = p.tone, bold = true))
        }
        return MemoSvgFigure(title, svg(h, sb.toString()), caption)
    }

    private fun niceStep(range: Double): Double {
        val raw = range / 6
        val p = Math.pow(10.0, kotlin.math.floor(kotlin.math.log10(raw)))
        val f = raw / p
        return p * when { f < 1.5 -> 1.0; f < 3.5 -> 2.0; f < 7.5 -> 5.0; else -> 10.0 }
    }

    // ── نمودار میله‌ای ──
    fun bars(title: String, labels: List<String>, values: List<Double>, caption: String = "", unit: String = ""): MemoSvgFigure {
        require(labels.size == values.size && labels.isNotEmpty())
        val h = 200
        val l = 16.0; val r = W - 16.0; val t = 22.0; val b = h - 34.0
        val vmax = values.maxOf { it }.coerceAtLeast(1e-9)
        val slot = (r - l) / labels.size
        val bw = min(slot * 0.62, 46.0)
        val sb = StringBuilder()
        sb.append("<line x1=\"${n(l)}\" y1=\"${n(b)}\" x2=\"${n(r)}\" y2=\"${n(b)}\" stroke=\"ink\" stroke-width=\"1.4\"/>")
        labels.forEachIndexed { i, lab ->
            // راست‌به‌چپ: اولین برچسب سمت راست
            val cx = r - slot * (i + 0.5)
            val hh = values[i] / vmax * (b - t)
            sb.append("<rect x=\"${n(cx - bw / 2)}\" y=\"${n(b - hh)}\" width=\"${n(bw)}\" height=\"${n(hh)}\" rx=\"4\" fill=\"${if (i % 2 == 0) "accent" else "info"}\"><animate attributeName=\"height\" values=\"0;${n(hh)}\" dur=\"0.8s\" fill=\"freeze\"/><animate attributeName=\"y\" values=\"${n(b)};${n(b - hh)}\" dur=\"0.8s\" fill=\"freeze\"/></rect>")
            sb.append(text(cx, b - hh - 5, fa(values[i]) + unit, 9, bold = true))
            sb.append(text(cx, b + 14, clip(lab, max(4, (slot / 5.5).toInt())), 9, fill = "muted"))
        }
        return MemoSvgFigure(title, svg(h, sb.toString()), caption)
    }

    // ── نمودار دایره‌ای ──
    fun pie(title: String, labels: List<String>, values: List<Double>, caption: String = ""): MemoSvgFigure {
        require(labels.size == values.size && labels.isNotEmpty())
        val total = values.sum().coerceAtLeast(1e-9)
        val tones = listOf("accent", "info", "good", "warn", "bad", "muted")
        val cx = 250.0; val cy = 92.0; val rr = 72.0
        val sb = StringBuilder()
        var a0 = -PI / 2
        values.forEachIndexed { i, v ->
            val sweep = v / total * 2 * PI
            val a1 = a0 + sweep
            val tone = tones[i % tones.size]
            if (sweep >= 2 * PI - 1e-6) {
                sb.append("<circle cx=\"${n(cx)}\" cy=\"${n(cy)}\" r=\"${n(rr)}\" fill=\"$tone\"/>")
            } else {
                val large = if (sweep > PI) 1 else 0
                sb.append("<path d=\"M${n(cx)} ${n(cy)} L${n(cx + rr * cos(a0))} ${n(cy + rr * sin(a0))} A${n(rr)} ${n(rr)} 0 $large 1 ${n(cx + rr * cos(a1))} ${n(cy + rr * sin(a1))} Z\" fill=\"$tone\" stroke=\"surface\" stroke-width=\"1.5\"/>")
            }
            val ly = 26.0 + i * 22
            sb.append("<rect x=\"140\" y=\"${n(ly - 9)}\" width=\"11\" height=\"11\" rx=\"2\" fill=\"$tone\"/>")
            sb.append(text(134.0, ly, "${clip(labels[i], 14)} ${fa((v / total * 1000).roundToInt() / 10.0)}٪", 10, anchor = "end"))
            a0 = a1
        }
        val h = max(184, 26 + values.size * 22)
        return MemoSvgFigure(title, svg(h, sb.toString()), caption)
    }

    // ── ون دو مجموعه ──
    fun venn2(title: String, a: String, b: String, onlyA: String = "", both: String = "", onlyB: String = "", caption: String = "", relation: String = "overlap"): MemoSvgFigure {
        val sb = StringBuilder()
        when (relation) {
            "equal" -> {
                sb.append("<circle cx=\"170\" cy=\"80\" r=\"60\" fill=\"accent\" fill-opacity=\"0.25\" stroke=\"accent\" stroke-width=\"2\"/>")
                sb.append(text(170.0, 76.0, "$a = $b", 12, bold = true))
            }
            "subset" -> { // b زیرمجموعهٔ a
                sb.append("<circle cx=\"170\" cy=\"80\" r=\"66\" fill=\"accent\" fill-opacity=\"0.18\" stroke=\"accent\" stroke-width=\"2\"/>")
                sb.append("<circle cx=\"182\" cy=\"92\" r=\"34\" fill=\"info\" fill-opacity=\"0.30\" stroke=\"info\" stroke-width=\"2\"/>")
                sb.append(text(150.0, 40.0, a, 12, bold = true, fill = "accent"))
                sb.append(text(182.0, 96.0, b, 11, bold = true, fill = "info"))
            }
            "disjoint" -> {
                sb.append("<circle cx=\"105\" cy=\"80\" r=\"52\" fill=\"accent\" fill-opacity=\"0.22\" stroke=\"accent\" stroke-width=\"2\"/>")
                sb.append("<circle cx=\"235\" cy=\"80\" r=\"52\" fill=\"info\" fill-opacity=\"0.22\" stroke=\"info\" stroke-width=\"2\"/>")
                sb.append(text(235.0, 84.0, a, 12, bold = true, fill = "accent"))
                sb.append(text(105.0, 84.0, b, 12, bold = true, fill = "info"))
            }
            else -> {
                // راست = a ، چپ = b
                sb.append("<circle cx=\"205\" cy=\"80\" r=\"62\" fill=\"accent\" fill-opacity=\"0.22\" stroke=\"accent\" stroke-width=\"2\"/>")
                sb.append("<circle cx=\"135\" cy=\"80\" r=\"62\" fill=\"info\" fill-opacity=\"0.22\" stroke=\"info\" stroke-width=\"2\"/>")
                sb.append(text(232.0, 30.0, a, 12, bold = true, fill = "accent"))
                sb.append(text(108.0, 30.0, b, 12, bold = true, fill = "info"))
                if (onlyA.isNotBlank()) sb.append(text(235.0, 84.0, clip(onlyA, 9), 10))
                if (both.isNotBlank()) sb.append(text(170.0, 84.0, clip(both, 7), 10, bold = true))
                if (onlyB.isNotBlank()) sb.append(text(105.0, 84.0, clip(onlyB, 9), 10))
            }
        }
        return MemoSvgFigure(title, svg(160, sb.toString()), caption)
    }

    // ── مربع تقابل ──
    fun square(title: String, a: String, e: String, i: String, o: String, caption: String = ""): MemoSvgFigure {
        // چیدمان کتاب منطق: موجبه کلیه (بالا راست)، سالبه کلیه (بالا چپ)، موجبه جزئیه (پایین راست)، سالبه جزئیه (پایین چپ)
        val xr = 268.0; val xl = 72.0; val yt = 40.0; val yb = 176.0
        val sb = StringBuilder()
        sb.append("<line x1=\"${n(xr)}\" y1=\"${n(yt)}\" x2=\"${n(xl)}\" y2=\"${n(yb)}\" stroke=\"bad\" stroke-width=\"2\"/>")
        sb.append("<line x1=\"${n(xl)}\" y1=\"${n(yt)}\" x2=\"${n(xr)}\" y2=\"${n(yb)}\" stroke=\"bad\" stroke-width=\"2\"/>")
        sb.append("<line x1=\"${n(xr)}\" y1=\"${n(yt)}\" x2=\"${n(xl)}\" y2=\"${n(yt)}\" stroke=\"warn\" stroke-width=\"2\"/>")
        sb.append("<line x1=\"${n(xr)}\" y1=\"${n(yb)}\" x2=\"${n(xl)}\" y2=\"${n(yb)}\" stroke=\"info\" stroke-width=\"2\" stroke-dasharray=\"5 4\"/>")
        sb.append("<line x1=\"${n(xr)}\" y1=\"${n(yt)}\" x2=\"${n(xr)}\" y2=\"${n(yb)}\" stroke=\"good\" stroke-width=\"2\"/>")
        sb.append("<line x1=\"${n(xl)}\" y1=\"${n(yt)}\" x2=\"${n(xl)}\" y2=\"${n(yb)}\" stroke=\"good\" stroke-width=\"2\"/>")
        sb.append(text(170.0, yt - 6, "تضاد", 10, fill = "warn", bold = true))
        sb.append(text(170.0, yb + 16, "دخول تحت تضاد", 10, fill = "info", bold = true))
        sb.append(text(170.0, 104.0, "تناقض", 11, fill = "bad", bold = true))
        sb.append(text(xr + 8, 112.0, "تداخل", 10, anchor = "start", fill = "good", bold = true))
        sb.append(text(xl - 8, 112.0, "تداخل", 10, anchor = "end", fill = "good", bold = true))
        listOf(Triple(xr, yt, a), Triple(xl, yt, e), Triple(xr, yb, i), Triple(xl, yb, o)).forEach { (x, y, s) ->
            sb.append("<circle cx=\"${n(x)}\" cy=\"${n(y)}\" r=\"6\" fill=\"accent\"/>")
        }
        sb.append(text(xr, yt - 20, clip(a, 22), 10, bold = true))
        sb.append(text(xl, yt - 20, clip(e, 22), 10, bold = true))
        sb.append(text(xr, yb + 34, clip(i, 22), 10, bold = true))
        sb.append(text(xl, yb + 34, clip(o, 22), 10, bold = true))
        return MemoSvgFigure(title, svg(220, sb.toString()), caption)
    }

    // ── جدول تقطیع عروضی ──
    fun meter(title: String, parts: List<Syllable>, feet: List<String> = emptyList(), caption: String = "", feetSizes: List<Int> = emptyList()): MemoSvgFigure {
        require(parts.isNotEmpty())
        val perRow = min(parts.size, 15)
        val rows = (parts.size + perRow - 1) / perRow
        val cell = (W - 16.0) / perRow
        val sb = StringBuilder()
        val rowH = 74.0
        var idx = 0
        for (rIdx in 0 until rows) {
            val y0 = 8 + rIdx * rowH
            for (c in 0 until perRow) {
                if (idx >= parts.size) break
                val p = parts[idx]
                val x = W - 8 - (c + 1) * cell // راست‌به‌چپ
                sb.append("<rect x=\"${n(x + 1)}\" y=\"${n(y0)}\" width=\"${n(cell - 2)}\" height=\"26\" rx=\"4\" fill=\"${if (p.long) "soft" else "surface"}\" stroke=\"muted\" stroke-opacity=\"0.4\"/>")
                sb.append(text(x + cell / 2, y0 + 17, p.text, if (cell < 22) 9 else 11))
                sb.append(text(x + cell / 2, y0 + 46, if (p.long) "–" else "U", 13, fill = if (p.long) "accent" else "warn", bold = true))
                idx++
            }
        }
        // پایه‌ها (افاعیل): اندازهٔ پیش‌فرض ۴ هجا
        if (feet.isNotEmpty() && rows == 1) {
            val sizes = feetSizes.ifEmpty { List(feet.size) { 4 } }
            var start = 0
            feet.forEachIndexed { i, f ->
                val sz = sizes.getOrElse(i) { 4 }
                val xr = W - 8 - start * cell
                val xl = W - 8 - min(start + sz, parts.size) * cell
                sb.append("<line x1=\"${n(xr - 2)}\" y1=\"62\" x2=\"${n(xl + 2)}\" y2=\"62\" stroke=\"accent\" stroke-width=\"2\" stroke-linecap=\"round\"/>")
                sb.append(text((xr + xl) / 2, 78.0, f, 10, fill = "accent", bold = true))
                start += sz
            }
        }
        val h = if (feet.isNotEmpty() && rows == 1) 88 else (rows * rowH).toInt()
        return MemoSvgFigure(title, svg(h, sb.toString()), caption)
    }

    // ── زنجیرهٔ مراحل (راست‌به‌چپ، در صورت نیاز چندسطری) ──
    fun flow(title: String, steps: List<String>, caption: String = ""): MemoSvgFigure {
        require(steps.isNotEmpty())
        val perRow = min(steps.size, 3)
        val rows = (steps.size + perRow - 1) / perRow
        val boxW = (W - 16.0 - (perRow - 1) * 22.0) / perRow
        val boxH = 44.0
        val sb = StringBuilder()
        steps.forEachIndexed { i, s ->
            val r = i / perRow
            val c = i % perRow
            val x = W - 8 - (c + 1) * boxW - c * 22.0
            val y = 10 + r * (boxH + 24)
            sb.append("<rect x=\"${n(x)}\" y=\"${n(y)}\" width=\"${n(boxW)}\" height=\"${n(boxH)}\" rx=\"10\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1.5\"/>")
            sb.append(text(x + boxW - 10, y + 15, fa(i + 1), 9, anchor = "end", fill = "accent", bold = true))
            wrap(s, (boxW / 6.2).toInt().coerceAtLeast(6), 2).forEachIndexed { li, line ->
                sb.append(text(x + boxW / 2, y + 22 + li * 13 + if (wrap(s, (boxW / 6.2).toInt().coerceAtLeast(6), 2).size == 1) 4 else 0, line, 10, bold = li == 0))
            }
            if (i < steps.size - 1) {
                if (c < perRow - 1) {
                    val ax = x - 4
                    sb.append("<line x1=\"${n(ax)}\" y1=\"${n(y + boxH / 2)}\" x2=\"${n(ax - 13)}\" y2=\"${n(y + boxH / 2)}\" stroke=\"accent\" stroke-width=\"2\"/>")
                    sb.append("<polygon points=\"${n(ax - 18)},${n(y + boxH / 2)} ${n(ax - 11)},${n(y + boxH / 2 - 4)} ${n(ax - 11)},${n(y + boxH / 2 + 4)}\" fill=\"accent\"/>")
                } else {
                    val ax = x + boxW / 2
                    sb.append("<path d=\"M${n(ax)} ${n(y + boxH + 2)} L${n(ax)} ${n(y + boxH + 10)} L${n(W - 8 - boxW / 2)} ${n(y + boxH + 10)} L${n(W - 8 - boxW / 2)} ${n(y + boxH + 20)}\" fill=\"none\" stroke=\"accent\" stroke-width=\"1.6\"/>")
                }
            }
        }
        val h = (10 + rows * (boxH + 24)).toInt()
        return MemoSvgFigure(title, svg(h, sb.toString()), caption)
    }

    private fun wrap(s: String, maxChars: Int, maxLines: Int): List<String> {
        val words = s.split(' ').filter { it.isNotEmpty() }
        val lines = ArrayList<String>()
        var cur = StringBuilder()
        for (w in words) {
            if (cur.isNotEmpty() && cur.length + 1 + w.length > maxChars) { lines += cur.toString(); cur = StringBuilder() }
            if (cur.isNotEmpty()) cur.append(' ')
            cur.append(w)
        }
        if (cur.isNotEmpty()) lines += cur.toString()
        if (lines.size > maxLines) {
            val kept = lines.take(maxLines).toMutableList()
            kept[maxLines - 1] = clip(kept[maxLines - 1] + " …", maxChars + 1)
            return kept
        }
        return lines.map { clip(it, maxChars + 2) }
    }

    // ── چرخه ──
    fun cycle(title: String, steps: List<String>, caption: String = ""): MemoSvgFigure {
        require(steps.size >= 2)
        val cx = 170.0; val cy = 110.0; val rr = 78.0
        val sb = StringBuilder()
        sb.append("<circle cx=\"${n(cx)}\" cy=\"${n(cy)}\" r=\"${n(rr)}\" fill=\"none\" stroke=\"accent\" stroke-opacity=\"0.45\" stroke-width=\"2\" stroke-dasharray=\"6 5\"><animateTransform attributeName=\"transform\" type=\"rotate\" values=\"0 170 110;360 170 110\" dur=\"24s\" repeatCount=\"indefinite\"/></circle>")
        steps.forEachIndexed { i, s ->
            // ساعتگرد از بالا
            val a = -PI / 2 + 2 * PI * i / steps.size
            val x = cx + rr * cos(a); val y = cy + rr * sin(a)
            sb.append("<rect x=\"${n(x - 48)}\" y=\"${n(y - 15)}\" width=\"96\" height=\"30\" rx=\"15\" fill=\"accent\"/>")
            sb.append(text(x, y + 4, clip(s, 15), 10, fill = "on-accent", bold = true))
        }
        return MemoSvgFigure(title, svg(222, sb.toString()), caption)
    }

    // ── طبقه‌بندی درختی (ریشه بالا، شاخه‌ها راست‌به‌چپ) ──
    fun tree(title: String, root: String, children: List<TreeNode>, caption: String = ""): MemoSvgFigure {
        require(children.isNotEmpty())
        val slot = (W - 12.0) / children.size
        val maxLeaves = children.maxOf { it.children.size }
        val h = (110 + maxLeaves * 20).coerceAtLeast(110)
        val sb = StringBuilder()
        val rw = min(root.length * 7.5 + 24, W - 20.0)
        sb.append("<rect x=\"${n(170 - rw / 2)}\" y=\"6\" width=\"${n(rw)}\" height=\"28\" rx=\"14\" fill=\"accent\"/>")
        sb.append(text(170.0, 24.0, clip(root, 40), 11, fill = "on-accent", bold = true))
        children.forEachIndexed { i, c ->
            val cx = W - 6 - slot * (i + 0.5)
            sb.append("<path d=\"M170 34 L170 44 L${n(cx)} 44 L${n(cx)} 56\" fill=\"none\" stroke=\"accent\" stroke-width=\"1.5\"/>")
            val bw = slot - 6
            sb.append("<rect x=\"${n(cx - bw / 2)}\" y=\"56\" width=\"${n(bw)}\" height=\"26\" rx=\"8\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1.3\"/>")
            sb.append(text(cx, 73.0, clip(c.label, (bw / 6.4).toInt().coerceAtLeast(4)), 10, bold = true))
            c.children.forEachIndexed { j, leaf ->
                sb.append(text(cx, 100.0 + j * 20, "• " + clip(leaf, (bw / 5.8).toInt().coerceAtLeast(4)), 9, fill = "ink"))
            }
        }
        return MemoSvgFigure(title, svg(h, sb.toString()), caption)
    }

    // ── نوارهای افقی ──
    fun bands(title: String, bands: List<Band>, caption: String = ""): MemoSvgFigure {
        require(bands.isNotEmpty())
        val rowH = 34.0
        val sb = StringBuilder()
        bands.forEachIndexed { i, b ->
            val y = 6 + i * rowH
            sb.append("<rect x=\"8\" y=\"${n(y)}\" width=\"324\" height=\"${n(rowH - 4)}\" rx=\"8\" fill=\"${b.tone}\" fill-opacity=\"0.22\" stroke=\"${b.tone}\" stroke-width=\"1.2\"/>")
            sb.append("<rect x=\"318\" y=\"${n(y)}\" width=\"14\" height=\"${n(rowH - 4)}\" rx=\"4\" fill=\"${b.tone}\"/>")
            sb.append(text(310.0, y + 19, clip(b.label, 22), 11, anchor = "end", bold = true))
            if (b.note.isNotBlank()) sb.append(text(16.0, y + 19, clip(b.note, 28), 9, anchor = "start", fill = "muted"))
        }
        return MemoSvgFigure(title, svg((12 + bands.size * rowH).toInt(), sb.toString()), caption)
    }

    // ── نقشهٔ شماتیک ایران ──
    /** طرح ساده‌شدهٔ مرز ایران (نه دقیق؛ فقط برای جای‌یابی نسبی شمال/جنوب/شرق/غرب). */
    private const val IRAN_OUTLINE =
        "M40 22 L74 14 L96 30 L124 40 L150 34 L180 44 L214 30 L250 26 L282 40 L300 66 L296 100 L306 128 L298 160 L304 196 L280 214 L246 210 L220 222 L190 214 L160 196 L134 176 L112 170 L92 150 L78 128 L60 112 L48 86 L36 60 Z"

    fun mapSketch(title: String, regions: List<MapRegion>, caption: String = "", seas: Boolean = true): MemoSvgFigure {
        val ox = 12.0; val oy = 8.0; val mw = 300.0; val mh = 214.0
        val sb = StringBuilder()
        if (seas) {
            sb.append("<ellipse cx=\"${n(ox + 155)}\" cy=\"${n(oy + 14)}\" rx=\"46\" ry=\"12\" fill=\"info\" fill-opacity=\"0.35\"/>")
            sb.append(text(ox + 155, oy + 18, "دریای خزر", 8, fill = "info", bold = true))
            sb.append("<path d=\"M${n(ox + 82)} ${n(oy + 162)} L${n(ox + 116)} ${n(oy + 182)} L${n(ox + 142)} ${n(oy + 190)} L${n(ox + 168)} ${n(oy + 208)} L${n(ox + 196)} ${n(oy + 226)} L${n(ox + 232)} ${n(oy + 234)} L${n(ox + 256)} ${n(oy + 222)} L${n(ox + 296)} ${n(oy + 224)}\" fill=\"none\" stroke=\"info\" stroke-width=\"7\" stroke-opacity=\"0.35\" stroke-linecap=\"round\" stroke-linejoin=\"round\"/>")
            sb.append(text(ox + 132, oy + 214, "خلیج فارس", 8, fill = "info", bold = true))
            sb.append(text(ox + 262, oy + 228, "دریای عمان", 8, fill = "info", bold = true))
        }
        sb.append("<g transform=\"translate(${n(ox)} ${n(oy)})\"><path d=\"$IRAN_OUTLINE\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1.8\" stroke-linejoin=\"round\"/></g>")
        regions.forEach { r ->
            val x = ox + 30 + r.x * (mw - 40); val y = oy + 20 + r.y * (mh - 30)
            sb.append("<circle cx=\"${n(x)}\" cy=\"${n(y)}\" r=\"4\" fill=\"${r.tone}\"/>")
            sb.append(text(x, y - 7, clip(r.label, 14), 9, bold = true))
        }
        sb.append(text(330.0, 16.0, "شمال ↑", 8, anchor = "end", fill = "muted"))
        return MemoSvgFigure(title, svg(244, sb.toString()), caption)
    }
}
