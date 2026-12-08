package ir.konkur.planner.v13

import ir.konkur.planner.art.CountdownCaption
import ir.konkur.planner.art.FontNorm
import ir.konkur.planner.art.HeaderFit
import ir.konkur.planner.art.TextFit
import ir.konkur.planner.art.WidgetFamilies
import ir.konkur.planner.art.WidgetLayoutFitter
import ir.konkur.planner.art.WidgetLayoutFitter.Role
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Font
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.font.FontRenderContext
import java.awt.font.LineBreakMeasurer
import java.awt.font.TextAttribute
import java.awt.font.TextLayout
import java.awt.geom.AffineTransform
import java.awt.geom.Arc2D
import java.awt.geom.Path2D
import java.awt.geom.RoundRectangle2D
import java.awt.image.BufferedImage
import java.io.File
import java.text.AttributedString
import javax.imageio.ImageIO

/**
 * v13 widget-picker previews (the user's One UI screenshots: empty «تست‌های امروز», clipped «کتاب در دست», a timeline of bare
 * bars, «روان‌شنا…» / «کل کتا…» / «تا امتحا…» headers, a refresh icon like a broken «C», «روز · ۳۰ مرداد»).
 *
 * Every picker family is laid out with the SAME pure code the home-screen widget uses — [WidgetLayoutFitter] (what fits
 * whole), [HeaderFit] (title > sub > refresh), [TextFit] (complete sentences or «…»), [CountdownCaption] (isolated date),
 * [FontNorm] (real font metrics of the bundled TTFs) — at the widget's DEFAULT size with realistic sample data, then drawn
 * with Java2D. android:previewLayout cannot run code and AppWidgetManager.setWidgetPreview needs the API 35 SDK (not
 * available offline here), so these PNGs ARE the preview: res/drawable-nodpi/w4prev_<host>.png, referenced by both
 * android:previewLayout (an ImageView, API 31+) and android:previewImage (older launchers).
 *
 * Checks (always): every family's preview keeps its header, the header title is whole, nothing passes the content bottom,
 * at least one content item besides the header, every button label fits its button.
 * With -Dv13.picker=<res dir> the PNGs are written into the app resources; with -Dv13.shots=<dir> also to <dir>/picker.
 * These are SIMULATIONS (Java2D from the fitter's numbers), not screenshots of RemoteViews.
 */
class V13PickerPreviewTest {
    private val res: File = listOf(File("app/src/main/res"), File("src/main/res"), File("/workspace/work/kp4/app/app/src/main/res")).first { File(it, "font").exists() }

    private val frc = FontRenderContext(AffineTransform(), true, true)
    private fun font(f: String): Font = Font.createFont(Font.TRUETYPE_FONT, File(res, "font/$f"))
    private val reg by lazy { font("vazirmatn_regular.ttf") }
    private val bold by lazy { font("vazirmatn_bold.ttf") }
    private val verseFont by lazy { font("amiriquran_regular.ttf") }

    private fun metrics(f: Font): FontNorm.Metrics {
        val p = f.deriveFont(FontNorm.PROBE_PX)
        fun ink(s: String): Float = TextLayout(s, p, frc).bounds.height.toFloat()
        val lm = p.getLineMetrics("سلام", frc)
        return FontNorm.Metrics(ink(FontNorm.REF_WORD), ink(FontNorm.REF_LETTER), lm.ascent, lm.descent)
    }
    private val mR by lazy { metrics(reg) }
    private val mB by lazy { metrics(bold) }
    private fun att(s: String, f: Font) = AttributedString(s).apply { addAttribute(TextAttribute.FONT, f); addAttribute(TextAttribute.RUN_DIRECTION, TextAttribute.RUN_DIRECTION_RTL) }
    private fun width(s: String, px: Float, f: Font): Float = if (s.isEmpty()) 0f else TextLayout(att(s, f.deriveFont(px)).iterator, frc).advance
    private fun lines(s: String, px: Float, w: Float, f: Font): List<TextLayout> {
        val out = ArrayList<TextLayout>()
        for (para in s.split('\n')) { if (para.isBlank()) continue
            val m = LineBreakMeasurer(att(para, f.deriveFont(px)).iterator, frc); while (m.position < para.length) out += m.nextLayout(w) }
        return out
    }

    /* ------------------------------------------------------------------ palette (light, like One UI's picker) */
    private val BG = Color(0xF4F4F8); private val FG = Color(0x1B1C22); private val FG2 = Color(0x62666F); private val ACC = Color(0x5B6CF0)
    private val MATH = Color(0x1E88E5); private val ADAB = Color(0xE0457B); private val ARAB = Color(0x26A69A); private val DIN = Color(0xF2A33A); private val ENG = Color(0x7E57C2)
    private val DONE = Color(0x2EAD62); private val PART = Color(0xF2A33A); private val MISS = Color(0xE5484D)

    /* ------------------------------------------------------------------ model: W4.B with the same numbers */
    private val D = 3f   // px per dp of the PNGs
    private fun dp(v: Float) = v * D

    sealed class It(val item: WidgetLayoutFitter.Item)
    class Head(item: WidgetLayoutFitter.Item, val title: String, val sub: String, val plan: HeaderFit.Plan, val shown: String, val icon: Color) : It(item)
    class Line(item: WidgetLayoutFitter.Item, val text: String, val px: Float, val bold: Boolean, val color: Color) : It(item)
    class Row(item: WidgetLayoutFitter.Item, val title: String, val time: String, val dot: Color, val state: Int, val hi: Boolean, val timeW: Float) : It(item)
    class Bar(item: WidgetLayoutFitter.Item, val label: String, val value: String, val frac: Float, val color: Color) : It(item)
    class Para(item: WidgetLayoutFitter.Item, val text: String, val px: Float, val f: Font, val lineMul: Float, val complete: Boolean) : It(item)
    class Flex(item: WidgetLayoutFitter.Item, val draw: (Graphics2D, Float, Float, Float, Float) -> Unit, val check: (Float, Float) -> String? = { _, _ -> null }) : It(item)
    class More(item: WidgetLayoutFitter.Item, val text: String) : It(item)

    inner class Model(val kind: String, cw: Int, ch: Int) {
        val wDp = 70f * cw - 30f + 16f; val hDp = 90f * ch - 20f      // = W4.defaultW / defaultH
        val rows = when { hDp < 75 -> 0; hDp < 150 -> 1; hDp < 230 -> 2; else -> 3 }
        val cols = when { wDp < 120 -> 0; wDp < 200 -> 1; wDp < 290 -> 2; else -> 3 }
        val oneRow = hDp < 120
        val padDp = 12f.let { if (rows == 0) it * 0.7f else it }
        val padV = ((padDp * D).toInt() * 0.8f).toInt().toFloat()
        val W = (wDp * D).toInt(); val H = (hDp * D).toInt()
        val contentW = (wDp - padDp * 2) * D
        val contentH = WidgetLayoutFitter.contentHeight(hDp * D, padV, 24f * D) - D
        val items = ArrayList<It>()
        fun size(sp: Float) = sp * D
        fun lineH(sp: Float, b: Boolean = false): Float { val s = size(sp); return kotlin.math.ceil(FontNorm.lineHeight(if (b) mB else mR, s)) + 2 * (s * 0.06f).toInt() }
        fun natural(t: String, sp: Float, b: Boolean) = width(t, size(sp), if (b) bold else reg) + 2
        fun remaining() = contentH - items.sumOf { it.item.need.toDouble() }.toFloat()

        fun head(title: String, sub: String = "", icon: Color = ACC) {
            val p = HeaderFit.plan(contentW - dp(24f), natural(title, 13f, true), if (sub.isNotBlank() && cols > 0) natural(sub, 11f, false) else 0f, dp(32f), dp(6f), narrow = cols <= 1)
            val shown = if (p.titleFits) title else TextFit.wordEllipsize(title) { c -> natural(c, 13f, true) <= p.titleWidthPx }
            items += Head(WidgetLayoutFitter.Item(maxOf(dp(30f), lineH(13f, true), lineH(11f)), Role.HEAD), title, sub, p, shown, icon)
        }
        fun line(t: String, sp: Float = 13f, b: Boolean = false, color: Color = FG, role: Role = Role.PRIMARY) {
            val shown = TextFit.wordEllipsize(t) { c -> natural(c, sp, b) <= contentW }
            items += Line(WidgetLayoutFitter.Item(lineH(sp, b) + dp(2f), role), shown, size(sp), b, color)
        }
        fun probe(fmt: Int) = when (fmt) { 0 -> "۲۰:۵۸\u00A0تا\u00A0۲۰:۵۸"; 1 -> "۲۰:۵۸–۲۰:۵۸"; else -> "۲۰:۵۸" }
        fun timeFmt() = (0..2).firstOrNull { natural(probe(it), 11.5f, false) <= contentW * 0.30f } ?: 2
        fun rowPx() = maxOf(lineH(13f, true), lineH(11.5f), dp(15f)) + dp(6f)
        fun row(t: String, a: String = "", b: String = "", dot: Color = ACC, state: Int = 0, hi: Boolean = false) {
            val fmt = timeFmt()
            val time = if (a.isBlank()) "" else when (fmt) { 0 -> "$a\u00A0تا\u00A0$b"; 1 -> "$a–$b"; else -> a }
            val colW = if (time.isNotBlank()) natural(probe(fmt), 11.5f, false) else 0f
            val cols = FontNorm.columns(contentW.toInt(), dp(21f).toInt(), colW, dp(8f).toInt(), time.isNotBlank(), 0.30f)
            val shown = TextFit.wordEllipsize(t) { c -> natural(c, 13f, true) <= cols.title }
            items += Row(WidgetLayoutFitter.Item(rowPx(), Role.LIST_ROW), shown, time, dot, state, hi, cols.time.toFloat())
        }
        fun bar(label: String, value: String, frac: Float, color: Color, role: Role = Role.PRIMARY) {
            items += Bar(WidgetLayoutFitter.Item(maxOf(lineH(12f), lineH(11.5f)) + dp(15f), role), label, value, frac, color)
        }
        fun para(full: String, short: String?, sp: Float, avail: Float, f: Font = reg, lineMul: Float = 1.12f, role: Role = Role.PRIMARY): Boolean {
            val base = size(sp); val m = metrics(f)
            fun h(t: String, k: Float) = lines(t, base * k, contentW, f).size * FontNorm.lineHeight(m, base * k) * lineMul + 2 * (base * k * 0.06f).toInt()
            val r = TextFit.fit(full, short, avail, 0.85f, ::h)
            items += Para(WidgetLayoutFitter.Item(h(r.text, r.scale) + dp(2f), role), r.text, base * r.scale, f, lineMul, r.complete)
            return r.complete
        }
        fun flex(minDp: Float, check: (Float, Float) -> String? = { _, _ -> null }, draw: (Graphics2D, Float, Float, Float, Float) -> Unit) {
            items += Flex(WidgetLayoutFitter.Item(dp(minDp), Role.FLEX, dp(minDp)), draw, check)
        }
        fun plan() = WidgetLayoutFitter.plan(items.map { it.item }, contentH, lineH(11.5f) + dp(2f))
    }

    /* ------------------------------------------------------------------ flexible parts (drawn into the room they get) */
    private fun Graphics2D.textR(t: String, px: Float, f: Font, right: Float, top: Float, c: Color) {
        if (t.isBlank()) return
        val tl = TextLayout(att(t, f.deriveFont(px)).iterator, fontRenderContext); color = c; tl.draw(this, right - tl.advance, top + tl.ascent)
    }
    private fun Graphics2D.textC(t: String, px: Float, f: Font, cx: Float, top: Float, c: Color) {
        val tl = TextLayout(att(t, f.deriveFont(px)).iterator, fontRenderContext); color = c; tl.draw(this, cx - tl.advance / 2, top + tl.ascent)
    }
    /** largest px ≤ [maxPx] at which [t] is ≤ [w] wide */
    private fun fitPx(t: String, f: Font, maxPx: Float, w: Float): Float { var p = maxPx; while (p > 6 && width(t, p, f) > w) p *= 0.94f; return p }

    private fun ring(m: Model, frac: Float, value: String, caption: String) = m.flex(18f) { g, x, y, w, h ->
        val capH = if (caption.isNotBlank()) m.lineH(11f) else 0f
        val d = minOf(w, h - capH) - dp(4f); val cx = x + w / 2; val top = y + dp(2f)
        val sw = d * 0.11f
        g.stroke = BasicStroke(sw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
        g.color = Color(ACC.red, ACC.green, ACC.blue, 45); g.draw(Arc2D.Float(cx - d / 2 + sw / 2, top + sw / 2, d - sw, d - sw, 0f, 360f, Arc2D.OPEN))
        g.color = ACC; g.draw(Arc2D.Float(cx - d / 2 + sw / 2, top + sw / 2, d - sw, d - sw, 90f, -360f * frac, Arc2D.OPEN))
        val px = fitPx(value, bold, d * 0.30f, d * 0.55f)
        g.textC(value, px, bold, cx, top + d / 2 - FontNorm.lineHeight(mB, px) / 2, FG)
        if (caption.isNotBlank()) g.textC(caption, m.size(11f), reg, cx, top + d + dp(1f), FG2)
    }
    private fun big(m: Model, value: String, caption: String, color: Color = ACC) = m.flex(18f, { w, _ -> if (caption.isNotBlank() && width(caption, m.size(12f), reg) > w) "caption «$caption» wider than ${w}px" else null }) { g, x, y, w, h ->
        val capH = if (caption.isNotBlank()) m.lineH(12f) else 0f
        val px = fitPx(value, bold, (h - capH) / 1.35f, w * 0.9f)
        val vh = FontNorm.lineHeight(mB, px)
        val top = y + (h - capH - vh) / 2
        g.textC(value, px, bold, x + w / 2, top, color)
        if (caption.isNotBlank()) g.textC(caption, m.size(12f), reg, x + w / 2, y + h - capH, FG2)
    }
    private fun buttons(m: Model, vararg b: Pair<String, Color>) = m.flex(18f, { w, _ ->
        val bw = (w - dp(6f) * (b.size - 1)) / b.size
        b.firstOrNull { (t, _) -> width(t, fitPx(t, bold, m.size(13f), bw - dp(8f)), bold) > bw - dp(6f) || fitPx(t, bold, m.size(13f), bw - dp(8f)) < m.size(8f) }?.let { "button «${it.first}» clipped" }
    }) { g, x, y, w, h ->
        val bh = minOf(h - dp(2f), dp(40f)); val bw = (w - dp(6f) * (b.size - 1)) / b.size
        val top = y + (h - bh) / 2
        b.forEachIndexed { i, (t, c) ->
            val bx = x + w - (i + 1) * bw - i * dp(6f)   // RTL: first button on the right
            g.color = c; g.fill(RoundRectangle2D.Float(bx, top, bw, bh, dp(12f), dp(12f)))
            val px = fitPx(t, bold, minOf(m.size(13f), bh * 0.42f), bw - dp(8f))
            g.textC(t, px, bold, bx + bw / 2, top + (bh - FontNorm.lineHeight(mB, px)) / 2, if (c == Color(0xE3E4EA)) FG else Color.WHITE)
        }
    }

    /* ------------------------------------------------------------------ the families at their default size */
    private val today = listOf(
        Triple("کار سبک ورق زدن درس فردا", "۰۶:۲۰" to "۰۶:۴۰", ENG) to 1, Triple("ریاضی و آمار دهم، درس ۱، ص ۱۰–۱۳", "۱۶:۰۰" to "۱۶:۳۴", MATH) to 1,
        Triple("علوم و فنون ادبی، درس ۱", "۱۶:۴۴" to "۱۷:۱۶", ADAB) to 2, Triple("عربی دهم، درس ۲", "۱۷:۴۵" to "۱۸:۱۵", ARAB) to 0,
        Triple("دین و زندگی دهم، درس ۳", "۱۹:۰۰" to "۱۹:۳۲", DIN) to 0, Triple("۶ تست ریاضی و آمار دهم", "۲۰:۳۲" to "۲۰:۴۲", MATH) to 0,
        Triple("مرور کارت‌های حفظی ادبیات", "۲۱:۰۰" to "۲۱:۱۵", ADAB) to 0)

    private fun build(kind: String, m: Model) {
        when (kind) {
            "TODAY" -> { m.head("برنامه‌ی امروز", "۱۵ آذر"); today.forEachIndexed { i, (r, st) -> m.row(r.first, r.second.first, r.second.second, r.third, st, hi = i == 3) } }
            "NEXT" -> { m.head("جلسه‌ی بعدی", "۲۱ دقیقه")
                m.line("ریاضی و آمار دهم، درس ۱", 17f, true, MATH); m.line("۱۷:۰۶ تا ۱۷:۴۰", 12.5f, color = FG2)
                m.line("از صفحه‌ی ۱۰ تا ۱۳", 12.5f, role = Role.OPTIONAL); m.line("۸ پرسش، ۴ صفحه", 12f, color = FG2, role = Role.OPTIONAL)
                buttons(m, "شروع" to ACC, "۵ دقیقه بعد" to Color(0x8A8E99)) }
            "QUICK" -> { m.head("ریاضی و آمار دهم", "۱۷:۰۶ تا ۱۷:۴۰")
                buttons(m, "شروع" to ACC, "خواندم" to DONE, "ناقص" to Color(0xC77A0A), "نخواندم" to MISS)
                m.items += Flex(WidgetLayoutFitter.Item(dp(6f), Role.OPTIONAL), { _, _, _, _, _ -> })
                if (m.cols >= 3) buttons(m, "هنوز تموم نکردم" to Color(0x7B5BD6), "۱۰+" to ENG, "۱۵+" to ENG, "۳۰+" to ENG) else buttons(m, "۱۰+" to ENG, "۱۵+" to ENG, "۳۰+" to ENG)
                m.items += Flex(WidgetLayoutFitter.Item(dp(6f), Role.OPTIONAL), { _, _, _, _, _ -> })
                buttons(m, "توقف ۱۵" to Color(0x8A8E99), "۳۰ دقیقه" to Color(0x8A8E99), "۱ ساعت" to Color(0x8A8E99), "۲ ساعت" to Color(0x8A8E99)) }
            "OVERALL" -> { m.head("پیشرفت"); ring(m, 0.31f, "۳۱٪", "خوانده‌شده") }
            "STREAK" -> { m.head("زنجیره")
                val full = "روز پشت سر هم، بهترین ۲۰"
                big(m, "۱۲", if (m.natural(full, 12f, false) <= m.contentW - dp(4f)) full else "روز پشت سر هم") }
            "KONKUR" -> { m.head("تا کنکور")
                big(m, "۲۴۵", CountdownCaption.of("کنکور", "۱۷ مرداد", true) { m.natural(it, 12f, false) <= m.contentW - dp(4f) }) }
            "QUOTE" -> { m.head("آیه")
                // QuoteFit order: verse + translation at a shared scale (100 → 85 %), else the verse alone
                val src = m.lineH(11f) + dp(2f); val room = m.remaining() - src
                val ar = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ"; val tr = "آگاه باشید که با یاد خدا دل‌ها آرام می‌گیرد."
                val tSp = if (m.rows >= 2) 15f else 13.5f
                fun h(t: String, sp: Float, f: Font, lm: Float, k: Float) = lines(t, m.size(sp) * k, m.contentW, f).size * FontNorm.lineHeight(metrics(f), m.size(sp) * k) * lm + 2 * (m.size(sp) * k * 0.06f).toInt() + dp(2f)
                val k = listOf(1f, 0.95f, 0.9f, 0.85f).firstOrNull { k -> h(ar, 16f, verseFont, 1.25f, k) + h(tr, tSp, reg, 1.12f, k) <= room }
                if (k != null) { m.para(ar, null, 16f * k, h(ar, 16f, verseFont, 1.25f, k), verseFont, 1.25f); m.para(tr, null, tSp * k, m.remaining() - src) }
                else m.para(ar, null, 16f, room, verseFont, 1.25f)
                m.line("رعد، ۲۸", 11f, color = FG2, role = Role.OPTIONAL) }
            "FEEDBACK" -> { if (m.rows >= 1) m.head("پیام امروز")
                val msg = "دیروز ۳ ساعت و ۱۰ دقیقه خواندی؛ امروز همان را با یک جلسه‌ی تست کامل کن."
                m.para(msg, "امروز یک جلسه‌ی تست کامل کن.", if (m.rows >= 1) 14f else 13f, m.remaining()) }
            "TIMELINE" -> { if (m.rows >= 1) m.head("خط زمانی امروز", "۱۵ آذر")
                m.line("بعدی: عربی دهم، درس ۲، ۱۷:۴۵ تا ۱۸:۱۵", 12.5f, true, ARAB)
                m.flex(24f, { _, h -> if (h < dp(24f)) "timeline only ${h}px tall" else null }) { g, x, y, w, h -> timeline(g, m, x, y, w, minOf(h, dp(46f))) } }
            "CLOCK" -> { if (m.rows > 0) m.head("یکشنبه", "۲۴۵ روز تا کنکور")
                big(m, "۲۱:۴۶", "", FG)
                if (m.rows >= 2) m.line("یکشنبه ۱۵ آذر ۱۴۰۵", 12.5f, color = FG2, role = Role.OPTIONAL) }
        }
    }

    /** Timeline.draw (W4.kt) in Java2D: bars with the subject name where it fits, hours under the track, the now line */
    private fun timeline(g: Graphics2D, m: Model, x0: Float, y0: Float, w: Float, h: Float) {
        val rows = today.map { it.first }
        fun min(s: String): Int { val d = s.map { c -> if (c in '۰'..'۹') '0' + (c - '۰') else c }.joinToString(""); return d.substring(0, 2).toInt() * 60 + d.substring(3, 5).toInt() }
        val from = rows.minOf { min(it.second.first) }; val to = rows.maxOf { min(it.second.second) }; val now = 17 * 60 + 50
        val inset = dp(14f); val ww = w - 2 * inset
        fun x(mm: Int) = x0 + inset + ww - (mm - from).toFloat() / (to - from) * ww
        val trackH = h * 0.45f
        g.color = Color(FG2.red, FG2.green, FG2.blue, 60); g.fill(RoundRectangle2D.Float(x0 + inset, y0, ww, trackH, trackH, trackH))
        rows.forEachIndexed { i, r ->
            val st = today[i].second
            val c = when (st) { 1 -> DONE; 2 -> PART; else -> r.third }
            val x1 = x(min(r.second.second)); val x2 = x(min(r.second.first))
            g.color = c; g.fill(RoundRectangle2D.Float(x1 + 1.5f * D, y0, x2 - x1 - 3 * D, trackH, 4 * D, 4 * D))
            val name = r.first.substringBefore('·').substringBefore('،').trim()
            val px = trackH * 0.52f
            if (width(name, px, reg) <= (x2 - x1) - 6 * D) g.textC(name, px, reg, (x1 + x2) / 2, y0 + (trackH - FontNorm.lineHeight(mR, px)) / 2, Color.WHITE)
        }
        g.color = FG; g.fill(RoundRectangle2D.Float(x(now) - 1.2f * D, y0 - 0f, 2.4f * D, trackH + 2 * D, D, D))
        val px = (h - trackH) * 0.72f
        val taken = ArrayList<ClosedFloatingPointRange<Float>>()
        fun put(mm: Int) {
            val t = String.format("%02d:%02d", mm / 60, mm % 60).map { c -> if (c in '0'..'9') '۰' + (c - '0') else c }.joinToString("")
            val tw = width(t, px, reg); val cx = x(mm).coerceIn(x0 + tw / 2, x0 + w - tw / 2)
            val rr = (cx - tw / 2 - 4 * D)..(cx + tw / 2 + 4 * D)
            if (taken.any { it.start < rr.endInclusive && rr.start < it.endInclusive }) return
            taken += rr; g.textC(t, px, reg, cx, y0 + h - FontNorm.lineHeight(mR, px), FG2)
        }
        put(from); put(to); var hr = (from / 60 + 1) * 60; while (hr < to) { put(hr); hr += 60 }
    }

    /* ------------------------------------------------------------------ drawing */
    class Drawn(val img: BufferedImage, val problems: List<String>, val model: Model, val plan: WidgetLayoutFitter.Plan)

    private fun render(kind: String, cw: Int, ch: Int): Drawn {
        val m = Model(kind, cw, ch); build(kind, m)
        val plan = m.plan()
        val problems = ArrayList<String>()
        val img = BufferedImage(m.W, m.H, BufferedImage.TYPE_INT_ARGB)
        val g = img.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON)
        g.color = BG; g.fill(RoundRectangle2D.Float(0f, 0f, m.W.toFloat(), m.H.toFloat(), dp(48f), dp(48f)))
        val left = m.padDp * D; val right = m.W - m.padDp * D
        var y = m.padV
        val flexItems = plan.keep.filter { m.items[it] is Flex && m.items[it].item.role == Role.FLEX }
        val fixedUsed = plan.usedPx - flexItems.sumOf { m.items[it].item.need.toDouble() }.toFloat()
        val extra = (m.contentH - plan.usedPx).coerceAtLeast(0f)
        val order = plan.keep.flatMap { i -> if (i == plan.moreAfter) listOf(i, -1) else listOf(i) }
        for (i in order) {
            if (i == -1) { val hh = m.lineH(11.5f) + dp(2f); g.textR("+${ir.konkur.engine.Fa.digits(plan.more)} جلسه‌ی دیگر", m.size(11.5f), reg, right, y + D, FG2); y += hh; continue }
            val it = m.items[i]
            var hh = it.item.need
            when (it) {
                is Head -> {
                    val cy = y + hh / 2
                    g.paint = java.awt.GradientPaint(right - dp(20f), cy - dp(10f), it.icon, right, cy + dp(10f), it.icon.darker())
                    g.fill(RoundRectangle2D.Float(right - dp(20f), cy - dp(10f), dp(20f), dp(20f), dp(7f), dp(7f)))
                    g.color = Color.WHITE; g.fill(java.awt.geom.Ellipse2D.Float(right - dp(13f), cy - dp(3f), dp(6f), dp(6f)))
                    val tpx = m.size(13f)
                    g.textR(it.shown, tpx, bold, right - dp(26f), cy - FontNorm.lineHeight(mB, tpx) / 2, FG)
                    var lx = left
                    if (it.plan.showRefresh) { refreshIcon(g, lx + dp(16f), cy, dp(9f)); lx += dp(32f) }
                    if (it.plan.showSub) { val spx = m.size(11f); g.textR(it.sub, spx, reg, lx + width(it.sub, spx, reg), cy - FontNorm.lineHeight(mR, spx) / 2, FG2) }
                    if (!it.plan.titleFits || it.shown != it.title) problems += "header «${it.title}» cut to «${it.shown}»"
                }
                is Line -> g.textR(it.text, it.px, if (it.bold) bold else reg, right, y + D, it.color)
                is Row -> {
                    val cy = y + hh / 2
                    val sc = when (it.state) { 1 -> DONE; 2 -> PART; 3 -> MISS; else -> it.dot }
                    g.color = sc; g.fill(java.awt.geom.Ellipse2D.Float(right - dp(10f), cy - dp(5f), dp(10f), dp(10f)))
                    if (it.state == 1) { g.color = Color.WHITE; g.stroke = BasicStroke(dp(1.4f)); g.draw(Path2D.Float().apply { moveTo(right - dp(7.5f), cy); lineTo(right - dp(5.5f), cy + dp(2f)); lineTo(right - dp(2.5f), cy - dp(2f)) }) }
                    val tpx = m.size(13f)
                    g.textR(it.title, tpx, bold, right - dp(21f), cy - FontNorm.lineHeight(mB, tpx) / 2, if (it.state in 1..3) FG2 else if (it.hi) ACC else FG)
                    if (it.time.isNotBlank()) { val px = m.size(11.5f); g.textR(it.time, px, reg, left + width(it.time, px, reg), cy - FontNorm.lineHeight(mR, px) / 2, FG2) }
                }
                is Bar -> {
                    g.textR(it.label, m.size(12f), reg, right, y + dp(2f), FG); g.textR(it.value, m.size(11.5f), reg, left + width(it.value, m.size(11.5f), reg), y + dp(2f), FG2)
                    val by = y + hh - dp(12f)
                    g.color = Color(FG2.red, FG2.green, FG2.blue, 80); g.fill(RoundRectangle2D.Float(left, by, right - left, dp(7f), dp(7f), dp(7f)))
                    g.color = it.color; g.fill(RoundRectangle2D.Float(right - (right - left) * it.frac, by, (right - left) * it.frac, dp(7f), dp(7f), dp(7f)))
                }
                is Para -> {
                    val ls = lines(it.text, it.px, m.contentW, it.f)
                    val lh = FontNorm.lineHeight(metrics(it.f), it.px) * it.lineMul
                    var ly = y + (it.px * 0.06f).toInt()
                    for (l in ls) { g.color = FG; l.draw(g, right - l.advance, ly + l.ascent); ly += lh }
                    if (!it.complete) problems += "paragraph not complete in the preview: ${it.text}"
                }
                is Flex -> {
                    if (it.item.role == Role.FLEX) hh += extra / flexItems.size.coerceAtLeast(1)
                    it.check(m.contentW, hh)?.let { p -> problems += p }
                    it.draw(g, left, y, m.contentW, hh)
                }
                is More -> {}
            }
            y += hh
        }
        g.dispose()
        val bottom = m.padV + m.contentH
        if (y > bottom + 1f) problems += "content ends at $y > bottom $bottom"
        if (plan.keep.none { m.items[it] is Head } && m.rows >= 1 && kind !in setOf("FEEDBACK", "TIMELINE")) problems += "header dropped"
        if (plan.keep.count { m.items[it] !is Head } < 1) problems += "EMPTY preview"
        return Drawn(img, problems, m, plan)
    }

    /** a filled circular arrow — the same glyph as res/drawable/w4_ic_refresh.xml (not a «C») */
    private fun refreshIcon(g: Graphics2D, cx: Float, cy: Float, r: Float) {
        g.color = FG2; g.stroke = BasicStroke(r * 0.28f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER)
        g.draw(Arc2D.Float(cx - r * 0.8f, cy - r * 0.8f, r * 1.6f, r * 1.6f, 50f, 280f, Arc2D.OPEN))
        val ax = cx + r * 0.8f * Math.cos(Math.toRadians(50.0)).toFloat(); val ay = cy - r * 0.8f * Math.sin(Math.toRadians(50.0)).toFloat()
        g.fill(Path2D.Float().apply { moveTo(ax + r * 0.45f, ay - r * 0.55f); lineTo(ax + r * 0.45f, ay + r * 0.35f); lineTo(ax - r * 0.45f, ay - r * 0.1f); closePath() })
    }

    /* ------------------------------------------------------------------ the default sizes (W4Kind cellsW × cellsH) */
    private val DEFAULT = mapOf("TODAY" to (4 to 3), "NEXT" to (4 to 2), "QUICK" to (4 to 2), "OVERALL" to (2 to 2), "STREAK" to (2 to 2), "KONKUR" to (2 to 2),
        "QUOTE" to (4 to 2), "FEEDBACK" to (4 to 1), "TIMELINE" to (4 to 1), "CLOCK" to (4 to 2))

    @Test fun everyPickerPreviewRendersFully() {
        assertEquals("one preview per family", WidgetFamilies.HOSTS, DEFAULT.keys)
        val bad = ArrayList<String>()
        for ((k, sz) in DEFAULT) {
            val d = render(k, sz.first, sz.second)
            assertTrue("$k: used ${d.plan.usedPx} > content ${d.model.contentH}", d.plan.usedPx <= d.model.contentH + 0.5f)
            d.problems.forEach { bad += "$k ${sz.first}×${sz.second}: $it" }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test fun headersAtTwoByTwoFitWithoutEllipsis() {
        // the 2×2 families and the old long titles that were cut in the picker
        for (t in listOf("پیشرفت", "زنجیره", "تا کنکور", "تا نهایی", "امروز")) {
            val m = Model("X", 2, 2); m.head(t)
            val h = m.items[0] as Head
            assertTrue("«$t» whole at 2×2", h.plan.titleFits && h.shown == t)
        }
        val m = Model("X", 2, 2); m.head("روزهای مانده تا امتحان نهایی")
        val h = m.items[0] as Head
        assertTrue("a too-long title drops the refresh button first", !h.plan.showRefresh)
        if (h.shown != h.title) assertTrue("cut only at a word boundary, with «…»: ${h.shown}", h.shown.endsWith("…") && h.title.startsWith(h.shown.removeSuffix("…").trim()))
    }

    @Test fun headerPriority_titleThenSubThenRefresh() {
        assertEquals(HeaderFit.Plan(true, true, true, 40f), HeaderFit.plan(100f, 30f, 20f, 30f, 10f).let { it.copy(titleWidthPx = 40f) })
        val p = HeaderFit.plan(70f, 30f, 20f, 30f, 10f)
        assertTrue(p.showSub && !p.showRefresh && p.titleFits)
        val q = HeaderFit.plan(50f, 30f, 20f, 30f, 10f)
        assertTrue(!q.showSub && !q.showRefresh && q.titleFits)
        val r = HeaderFit.plan(20f, 30f, 0f, 30f, 10f)
        assertFalse(r.titleFits)
    }

    @Test fun countdownCaptionIsolatesTheDate() {
        val c = CountdownCaption.of("نهایی", "۳۰ مرداد", true) { true }
        assertEquals("روز تا \u2068۳۰ مرداد\u2069", c)
        assertFalse("no «·» between «روز» and the date", c.contains('·'))
        assertEquals("روز", CountdownCaption.of("نهایی", "۳۰ مرداد", true) { it.length < 5 })
    }

    @Test fun familiesKeepEveryKindExactlyOnce() {
        val all = listOf("TODAY", "NEXT", "CLOCK", "RING", "WEEK", "QUICK", "REVIEWS", "TESTS", "STREAK", "MONTH", "QUOTE", "TIMER", "SUBJECTS", "OVERALL",
            "KONKUR", "NAHAEI", "FEEDBACK", "TOMORROW", "DAYPROG", "HEAT", "REPORT", "SARBAZ", "SARBAZ_QUICK", "TIP", "BARS", "TIMELINE", "NEXT3", "DATE", "PASS", "BOOK")
        val members = WidgetFamilies.FAMILIES.values.flatten()
        all.forEach { k -> assertEquals("$k in exactly one family (nothing removed)", 1, members.count { it == k }) }
        assertEquals(all.toSet(), members.toSet())
        WidgetFamilies.FAMILIES.forEach { (h, v) -> assertEquals("host $h is its own default variant", h, v.first()) }
        all.forEach { k -> assertTrue("$k has a Persian variant name", !WidgetFamilies.VARIANT_FA[k].isNullOrBlank()) }
        // a placed widget of a hidden (legacy) provider keeps its own kind; a host resolves its stored variant
        assertEquals("TIP", WidgetFamilies.resolve("TIP", null)); assertEquals("TIP", WidgetFamilies.resolve("QUOTE", "TIP"))
        assertEquals("QUOTE", WidgetFamilies.resolve("QUOTE", "BARS"))   // a variant of another family is ignored
        assertTrue("10 families", WidgetFamilies.HOSTS.size == 10)
    }

    @Test fun manifestShowsOnlyTheFamilyHostsInThePicker() {
        val xml = File(res, "xml")
        for (k in listOf("TODAY", "NEXT", "CLOCK", "RING", "WEEK", "QUICK", "REVIEWS", "TESTS", "STREAK", "MONTH", "QUOTE", "TIMER", "SUBJECTS", "OVERALL",
            "KONKUR", "NAHAEI", "FEEDBACK", "TOMORROW", "DAYPROG", "HEAT", "REPORT", "SARBAZ", "SARBAZ_QUICK", "TIP", "BARS", "TIMELINE", "NEXT3", "DATE", "PASS", "BOOK")) {
            val s = File(xml, "w4_${k.lowercase()}.xml").readText()
            val hidden = s.contains("hide_from_picker")
            assertEquals("$k hidden from the picker = not a family host", !WidgetFamilies.isHost(k), hidden)
            assertTrue("$k keeps a preview", s.contains("android:previewImage=\"@drawable/w4prev_${k.lowercase()}\""))
        }
        val manifest = File(res.parentFile, "AndroidManifest.xml").readText()
        assertEquals("all 30 providers still registered (placed widgets keep working)", 30, Regex("android:resource=\"@xml/w4_").findAll(manifest).count())
    }

    @Test fun widgetLabelsAndDescriptionsExistInEnglishAndPersian() {
        fun keys(dir: String): Map<String, String> = File(res, dir).listFiles()!!.filter { it.name.endsWith(".xml") }.flatMap { f ->
            Regex("<string name=\"([a-zA-Z0-9_]+)\"[^>]*>(.*?)</string>", RegexOption.DOT_MATCHES_ALL).findAll(f.readText()).map { it.groupValues[1] to it.groupValues[2] }.toList() }.toMap()
        val en = keys("values"); val fa = keys("values-fa")
        val used = HashSet<String>()
        File(res, "xml").listFiles()!!.filter { it.name.startsWith("w4_") }.forEach { f -> Regex("@string/([a-zA-Z0-9_]+)").findAll(f.readText()).forEach { used += it.groupValues[1] } }
        Regex("android:label=\"@string/(w4[a-zA-Z0-9_]*)\"").findAll(File(res.parentFile, "AndroidManifest.xml").readText()).forEach { used += it.groupValues[1] }
        assertEquals("30 labels + 30 descriptions", 60, used.size)
        val persian = Regex("[\\u0600-\\u06FF]")
        for (k in used) {
            assertTrue("$k in values/ (English, the default)", en.containsKey(k))
            assertTrue("$k in values-fa/ (Persian)", fa.containsKey(k))
            assertFalse("$k: values/ is English: ${en[k]}", persian.containsMatchIn(en[k]!!))
            assertTrue("$k: values-fa/ is Persian: ${fa[k]}", persian.containsMatchIn(fa[k]!!))
        }
        WidgetFamilies.HOSTS.forEach { h -> assertEquals("in-app name of $h = its picker label", fa["w4_${h.lowercase()}"], WidgetFamilies.FAMILY_FA[h]) }
        // values-fa-rIR must not shadow them with something else
        File(res, "values-fa-rIR").listFiles()?.forEach { f -> used.forEach { k -> assertFalse("$k shadowed in ${f.name}", f.readText().contains("name=\"$k\"")) } }
    }

    /* ------------------------------------------------------------------ writes the PNGs */
    @Test fun writePreviews() {
        val resOut = System.getProperty("v13.picker")?.let { File(it) }
        val shots = System.getProperty("v13.shots")?.let { File(it, "picker") }
        if (resOut == null && shots == null) return
        shots?.mkdirs()
        val drawn = DEFAULT.map { (k, sz) -> k to render(k, sz.first, sz.second) }
        for ((k, d) in drawn) {
            resOut?.let { ImageIO.write(d.img, "png", File(it, "drawable-nodpi/w4prev_${k.lowercase()}.png")) }
            shots?.let { ImageIO.write(d.img, "png", File(it, "${k.lowercase()}_${d.model.wDp.toInt()}x${d.model.hDp.toInt()}dp.png")) }
        }
        if (shots != null) {
            // a One UI–like picker sheet (dark sheet, previews at half scale, label under each) — SIMULATION
            val s = 0.5f; val colW = (266 * D * s).toInt() + 60
            val cells = drawn.map { (k, d) -> Triple(k, d, (d.img.height * s).toInt() + 90) }
            val sheetW = colW * 2 + 40
            val col = IntArray(2) { 70 }
            val pos = cells.map { c -> val ci = if (col[0] <= col[1]) 0 else 1; val y = col[ci]; col[ci] += c.third; Triple(c, ci, y) }
            val img = BufferedImage(sheetW, col.max() + 30, BufferedImage.TYPE_INT_RGB)
            val g = img.createGraphics()
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
            g.color = Color(0x2A2A2E); g.fillRect(0, 0, img.width, img.height)
            g.color = Color.WHITE; g.font = bold.deriveFont(30f); g.drawString("Konkur Planner — 10 widgets (simulation; phone in Persian)", 30, 45)
            for ((c, ci, y) in pos) {
                val (k, d, _) = c
                val w = (d.img.width * s).toInt(); val h = (d.img.height * s).toInt()
                val x = 20 + ci * colW + (colW - w) / 2
                g.drawImage(d.img, x, y, w, h, null)
                val fa = mapOf("TODAY" to "برنامه‌ی امروز", "NEXT" to "جلسه‌ی بعدی", "QUICK" to "دکمه‌های سریع", "OVERALL" to "پیشرفت", "STREAK" to "زنجیره", "KONKUR" to "شمارش معکوس",
                    "QUOTE" to "آیه", "FEEDBACK" to "پیام امروز", "TIMELINE" to "خط زمانی", "CLOCK" to "ساعت و تاریخ")[k]!!
                val sz = DEFAULT[k]!!
                g.textC(fa, 26f, bold, x + w / 2f, y + h + 8f, Color.WHITE)
                g.font = Font(Font.SANS_SERIF, Font.PLAIN, 22); g.color = Color(0xB0B4C0); val lbl = "${sz.first} x ${sz.second}"; g.drawString(lbl, x + w / 2f - g.fontMetrics.stringWidth(lbl) / 2f, y + h + 66f)
            }
            g.dispose(); ImageIO.write(img, "png", File(shots, "picker_sheet.png"))
        }
    }
}
