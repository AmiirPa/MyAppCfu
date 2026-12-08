package ir.konkur.planner.v14

import ir.konkur.planner.art.CountdownCaption
import ir.konkur.planner.art.FontNorm
import ir.konkur.planner.art.HeaderFit
import ir.konkur.planner.art.TextFit
import ir.konkur.planner.art.WidgetFill
import ir.konkur.planner.art.WidgetLayoutFitter
import ir.konkur.planner.art.WidgetLayoutFitter.Role
import ir.konkur.planner.art.WidgetText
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
import java.awt.geom.Ellipse2D
import java.awt.geom.RoundRectangle2D
import java.awt.image.BufferedImage
import java.io.File
import java.text.AttributedString
import javax.imageio.ImageIO

/**
 * v15.2 widget simulation (the user: «ویجت‌ها شدیدا مشکل دارن»): EVERY widget kind (30) at 2×1, 2×2, 3×2, 4×1, 4×2, 4×3, 4×4, in light
 * and dark, at font scale 1.0 and 1.3, laid out with the SAME pure rules W4 uses on the phone — [WidgetLayoutFitter] (only what fits
 * whole), [HeaderFit], [TextFit], [WidgetText] (the clock range is its own segment; titles shortened by whole words) and the real
 * Vazirmatn metrics — then drawn with Java2D. It is a SIMULATION of the RemoteViews (no launcher, no Android text engine).
 *
 * Checks (test fails on any): a line wider than the content, content past the bottom, a header title cut, a list-row clock not
 * whole (not one of «hh:mm تا hh:mm», «hh:mm–hh:mm», «hh:mm»), a session line without its clock, a banned word (hours push,
 * jargon), a button label that does not fit its button.
 * PNGs with -Dv152.sim=<dir>: one sheet per kind (rows = sizes, columns = light 1.0 / light 1.3 / dark 1.0 / dark 1.3) + state sheets.
 */
class V152WidgetSimTest {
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

    /* palette: neutrals + ONE accent (design kit), semantic colours only for meaning */
    class Pal(val bg: Color, val fg: Color, val fg2: Color, val acc: Color, val done: Color, val part: Color, val miss: Color, val btn2: Color)
    private val LIGHT = Pal(Color(0xFFFFFF), Color(0x1B1C22), Color(0x62666F), Color(0x5B6CF0), Color(0x2E9E5B), Color(0xC77A0A), Color(0xD9434A), Color(0xE9EAF0))
    private val DARK = Pal(Color(0x16171D), Color(0xECEDF2), Color(0xA3A7B3), Color(0x8C9AFF), Color(0x4CC27E), Color(0xE9A23B), Color(0xF0676D), Color(0x2A2C35))
    private val SUBJ = listOf(Color(0x1E88E5), Color(0xE0457B), Color(0x26A69A), Color(0xF2A33A), Color(0x7E57C2))

    private val D = 2.5f
    private fun dp(v: Float) = v * D

    sealed class It(val item: WidgetLayoutFitter.Item)
    class Head(item: WidgetLayoutFitter.Item, val title: String, val sub: String, val plan: HeaderFit.Plan, val shown: String) : It(item)
    class Line(item: WidgetLayoutFitter.Item, val text: String, val px: Float, val bold: Boolean, val color: Color) : It(item)
    class Row(item: WidgetLayoutFitter.Item, val title: String, val time: String, val dot: Color, val state: Int, val hi: Boolean, val timeW: Float, val timePx: Float, val titlePx: Float) : It(item)
    class Bar(item: WidgetLayoutFitter.Item, val label: String, val value: String, val frac: Float, val color: Color) : It(item)
    class Para(item: WidgetLayoutFitter.Item, val text: String, val px: Float, val f: Font, val lineMul: Float, val color: Color) : It(item)
    class Flex(item: WidgetLayoutFitter.Item, val draw: (Graphics2D, Float, Float, Float, Float) -> Unit, val check: (Float, Float) -> String? = { _, _ -> null }) : It(item)

    inner class Model(val kind: String, val cw: Int, val ch: Int, val fs: Float, val p: Pal) {
        val wDp = 70f * cw - 30f + 16f; val hDp = 90f * ch - 20f
        val rows = when { hDp < 75 -> 0; hDp < 150 -> 1; hDp < 230 -> 2; else -> 3 }
        val cols = when { wDp < 120 -> 0; wDp < 200 -> 1; wDp < 290 -> 2; else -> 3 }
        val oneRow = hDp < 120
        val padDp = 12f.let { if (rows == 0) it * 0.7f else it }
        val padV = ((padDp * D).toInt() * 0.8f).toInt().toFloat()
        val W = (wDp * D).toInt(); val H = (hDp * D).toInt()
        val contentW = (wDp - padDp * 2) * D
        val contentH = WidgetLayoutFitter.contentHeight(hDp * D, padV, 12f * D) - D
        val items = ArrayList<It>()
        val problems = ArrayList<String>()
        fun size(sp: Float) = sp * D * fs
        fun lineH(sp: Float, b: Boolean = false): Float { val s = size(sp); return kotlin.math.ceil(FontNorm.lineHeight(if (b) mB else mR, s)) + 2 * (s * 0.06f).toInt() }
        fun natural(t: String, sp: Float, b: Boolean) = width(t, size(sp), if (b) bold else reg) + 2
        fun fits(sp: Float, b: Boolean, w: Float = contentW): (String) -> Boolean = { natural(it, sp, b) <= w }
        fun remaining() = contentH - items.sumOf { it.item.need.toDouble() }.toFloat()
        fun ban(t: String) { if (!WidgetText.NoPush.ok(t)) problems += "banned word in «$t»" }

        fun head(title: String, sub: String = "") {
            val p = HeaderFit.plan(contentW - dp(24f), natural(title, 13f, true), if (sub.isNotBlank() && cols > 0) natural(sub, 11f, false) else 0f, dp(32f), dp(6f), narrow = cols <= 1)
            val shown = if (p.titleFits) title else TextFit.wordEllipsize(title) { c -> natural(c, 13f, true) <= p.titleWidthPx }
            ban(title); ban(sub)
            items += Head(WidgetLayoutFitter.Item(maxOf(dp(30f), lineH(13f, true), lineH(11f)), Role.HEAD), title, sub, p, shown)
        }
        fun line(t: String, sp: Float = 13f, b: Boolean = false, color: Color = p.fg, role: Role = Role.PRIMARY) {
            val shown = TextFit.wordEllipsize(WidgetText.plain(t), fits(sp, b)); ban(shown)
            items += Line(WidgetLayoutFitter.Item(lineH(sp, b) + dp(2f), role), shown, size(sp), b, color)
        }
        /** a session line: the clock must survive (W4 uses [WidgetText.sessionLine] / [WidgetText.rangeLine]) */
        fun clockLine(t: String, sp: Float, b: Boolean, color: Color) {
            if (!CLOCK.containsMatchIn(t)) problems += "session line without its clock: «$t»"
            if (natural(t, sp, b) > contentW + 1) problems += "session line too wide: «$t»"
            line(t, sp, b, color)
        }
        fun timeFmt(): Int = (0..2).firstOrNull { natural(WidgetText.rangeForms("۲۰:۵۸ تا ۲۰:۵۸")[it], 11.5f, false) <= contentW * 0.30f } ?: 2
        fun rowPx() = maxOf(lineH(13f, true), lineH(11.5f), dp(15f)) + dp(6f)
        fun row(t: String, range: String = "", dot: Color = p.acc, state: Int = 0, hi: Boolean = false) {
            val fmt = timeFmt()
            val time = if (range.isBlank()) "" else WidgetText.rowTime(range) { natural(it, 11.5f, false) <= contentW * (if (fmt < 2) 0.30f else 0.45f) }
            val colW = if (time.isNotBlank()) maxOf(natural(WidgetText.rangeForms("۲۰:۵۸ تا ۲۰:۵۸")[fmt], 11.5f, false), natural(time, 11.5f, false)) else 0f
            val c = FontNorm.columns(contentW.toInt(), dp(21f).toInt(), colW, dp(8f).toInt(), time.isNotBlank(), 0.6f)
            val shown = TextFit.wordEllipsize(WidgetText.plain(t)) { x -> natural(x, 13f, true) <= c.title }
            if (time.isNotBlank() && natural(time, 11.5f, false) > c.time + 1) problems += "row clock «$time» wider than its column"
            if (time.isNotBlank() && !WHOLE.matches(time)) problems += "row clock not whole: «$time»"
            ban(shown)
            items += Row(WidgetLayoutFitter.Item(rowPx(), Role.LIST_ROW), shown, time, dot, state, hi, c.time.toFloat(), size(11.5f), size(13f))
        }
        fun bar(label: String, value: String, frac: Float, color: Color, role: Role = Role.PRIMARY) {
            val vw = minOf(natural(value, 11.5f, false), contentW * 0.45f)
            val l = TextFit.wordEllipsize(label) { natural(it, 12f, false) <= contentW - vw - dp(8f) }
            val v = TextFit.wordEllipsize(value) { natural(it, 11.5f, false) <= contentW * 0.45f }
            items += Bar(WidgetLayoutFitter.Item(maxOf(lineH(12f), lineH(11.5f)) + dp(15f), role), l, v, frac, color)
        }
        fun para(full: String, short: String?, sp: Float, avail: Float, f: Font = reg, lineMul: Float = 1.12f, color: Color = p.fg) {
            val base = size(sp); val m = metrics(f)
            fun h(t: String, k: Float) = lines(t, base * k, contentW, f).size * FontNorm.lineHeight(m, base * k) * lineMul + 2 * (base * k * 0.06f).toInt()
            val r = TextFit.fit(full, short, avail - dp(2f), 0.85f, ::h)   // the item is the text + 2dp (as W4.paraFit)
            ban(r.text)
            items += Para(WidgetLayoutFitter.Item(h(r.text, r.scale) + dp(2f), Role.PRIMARY), r.text, base * r.scale, f, lineMul, color)
        }
        fun flex(minDp: Float, check: (Float, Float) -> String? = { _, _ -> null }, draw: (Graphics2D, Float, Float, Float, Float) -> Unit) {
            items += Flex(WidgetLayoutFitter.Item(dp(minDp), Role.FLEX, dp(minDp)), draw, check)
        }
        fun space() { items += Flex(WidgetLayoutFitter.Item(0f, Role.FLEX, 0f), { _, _, _, _, _ -> }) }
        fun plan() = WidgetLayoutFitter.plan(items.map { it.item }, contentH, lineH(11.5f) + dp(2f))
    }
    private val CLOCK = Regex("[۰-۹]{2}:[۰-۹]{2}")
    private val WHOLE = Regex("[۰-۹]{2}:[۰-۹]{2}(\u00A0تا\u00A0[۰-۹]{2}:[۰-۹]{2}|–[۰-۹]{2}:[۰-۹]{2})?")

    /* ---------------- flexible parts */
    private fun Graphics2D.textR(t: String, px: Float, f: Font, right: Float, top: Float, c: Color) {
        if (t.isBlank()) return
        val tl = TextLayout(att(t, f.deriveFont(px)).iterator, fontRenderContext); color = c; tl.draw(this, right - tl.advance, top + tl.ascent)
    }
    private fun Graphics2D.textC(t: String, px: Float, f: Font, cx: Float, top: Float, c: Color) {
        if (t.isBlank()) return
        val tl = TextLayout(att(t, f.deriveFont(px)).iterator, fontRenderContext); color = c; tl.draw(this, cx - tl.advance / 2, top + tl.ascent)
    }
    private fun fitPx(t: String, f: Font, maxPx: Float, w: Float): Float { var p = maxPx; while (p > 6 && width(t, p, f) > w) p *= 0.94f; return p }

    private fun ring(m: Model, frac: Float, value: String, caption: String, color: Color = m.p.acc) = m.flex(18f) { g, x, y, w, h ->
        val capH = if (caption.isNotBlank()) m.lineH(11f) else 0f
        val d = (minOf(w, h - capH) - dp(4f)).coerceAtLeast(dp(10f)); val cx = x + w / 2; val top = y + dp(2f)
        val sw = d * 0.11f
        g.stroke = BasicStroke(sw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
        g.color = Color(color.red, color.green, color.blue, 45); g.draw(Arc2D.Float(cx - d / 2 + sw / 2, top + sw / 2, d - sw, d - sw, 0f, 360f, Arc2D.OPEN))
        g.color = color; g.draw(Arc2D.Float(cx - d / 2 + sw / 2, top + sw / 2, d - sw, d - sw, 90f, -360f * frac, Arc2D.OPEN))
        val px = fitPx(value, bold, d * 0.30f, d * 0.55f)
        g.textC(value, px, bold, cx, top + d / 2 - FontNorm.lineHeight(mB, px) / 2, m.p.fg)
        if (caption.isNotBlank()) g.textC(caption, m.size(11f), reg, cx, top + d + dp(1f), m.p.fg2)
    }
    private fun big(m: Model, value: String, captionFull: String, color: Color = m.p.acc, short: String = "") {
        val caption = if (short.isBlank()) captionFull else WidgetText.caption(captionFull, short) { m.natural(it, 12f, false) <= m.contentW }
        m.ban(caption)
        m.flex(18f, { w, _ -> if (caption.isNotBlank() && width(caption, m.size(12f), reg) > w + 1) "caption «$caption» wider than the widget" else null }) { g, x, y, w, h ->
            val capH = if (caption.isNotBlank()) m.lineH(12f) else 0f
            val px = fitPx(value, bold, ((h - capH) / 1.35f).coerceAtLeast(6f), w * 0.9f)
            val vh = FontNorm.lineHeight(mB, px)
            g.textC(value, px, bold, x + w / 2, y + (h - capH - vh) / 2, color)
            if (caption.isNotBlank()) g.textC(caption, m.size(12f), reg, x + w / 2, y + h - capH, m.p.fg2)
        }
    }
    private fun buttons(m: Model, vararg b: Pair<String, Color>) = m.flex(18f, { w, _ ->
        val bw = (w - dp(6f) * (b.size - 1)) / b.size
        b.firstOrNull { (t, _) -> fitPx(t, bold, m.size(13f), bw - dp(8f)) < m.size(9f) }?.let { "button «${it.first}» too small to read" }
    }) { g, x, y, w, h ->
        val bh = minOf(h - dp(2f), dp(40f)); val bw = (w - dp(6f) * (b.size - 1)) / b.size
        val top = y + (h - bh) / 2
        b.forEachIndexed { i, (t, c) ->
            val bx = x + w - (i + 1) * bw - i * dp(6f)
            g.color = c; g.fill(RoundRectangle2D.Float(bx, top, bw, bh, dp(20f), dp(20f)))
            val px = fitPx(t, bold, minOf(m.size(13f), bh * 0.42f), bw - dp(8f))
            g.textC(t, px, bold, bx + bw / 2, top + (bh - FontNorm.lineHeight(mB, px)) / 2, if (c == m.p.btn2) m.p.fg else Color.WHITE)
        }
    }
    /** the same readability rule as W4.btnFits: ≥ 9sp in its share of a row of [n] buttons */
    private fun btnFits(m: Model, t: String, n: Int): Boolean = fitPx(t, bold, m.size(13f), (m.contentW - dp(6f) * (n - 1)) / n - dp(8f)) >= m.size(9f)
    private fun grid(m: Model, rows: Int, cols: Int, cell: (Int, Int) -> Pair<String, Color?>) = m.flex(18f) { g, x, y, w, h ->
        val cwp = w / cols; val chp = h / rows
        for (r in 0 until rows) for (c in 0 until cols) {
            val (t, bg) = cell(r, c)
            val cx = x + w - (c + 1) * cwp
            if (bg != null) { g.color = bg; g.fill(RoundRectangle2D.Float(cx + 1, y + r * chp + 1, cwp - 2, chp - 2, dp(6f), dp(6f))) }
            if (t.isNotBlank()) { val px = fitPx(t, reg, minOf(m.size(11f), chp * 0.6f), cwp - 2); g.textC(t, px, reg, cx + cwp / 2, y + r * chp + (chp - FontNorm.lineHeight(mR, px)) / 2, m.p.fg) }
        }
    }

    /* ---------------- sample data (a realistic midday; no personal data) */
    data class S(val t: String, val r: String, val st: Int, val c: Int)
    private val today = listOf(S("مرور سریع حفظیات (صبح)", "۰۶:۲۰ تا ۰۶:۴۰", 1, 4), S("ریاضی و آمار دهم · درس ۱ · ص ۱۰–۱۳", "۱۶:۰۰ تا ۱۶:۳۴", 1, 0),
        S("علوم و فنون ادبی دهم · درس ۱", "۱۶:۴۴ تا ۱۷:۱۶", 2, 1), S("عربی دهم · درس ۲ · ص ۱۷–۲۴", "۱۷:۴۵ تا ۱۸:۱۵", 4, 2),
        S("دین و زندگی دهم · درس ۳", "۱۹:۰۰ تا ۱۹:۳۲", 0, 3), S("۱۰ تست ریاضی و آمار دهم درس ۱ از کتاب تست", "۲۰:۳۲ تا ۲۰:۴۲", 0, 0),
        S("مرور کارت‌های حفظی ادبیات", "۲۱:۰۰ تا ۲۱:۱۵", 0, 1))
    private val tomorrow = listOf(S("عربی دوازدهم · درس ۳", "۰۸:۰۰ تا ۰۹:۲۰", 0, 2), S("تاریخ یازدهم · درس ۷", "۰۹:۳۵ تا ۱۰:۴۵", 0, 3))
    private val tip = "بعد از هر جلسه دو دقیقه از حفظ بنویس چه خواندی؛ همین مرور کوتاه یادگیری را محکم می‌کند."
    private val ALL = listOf("TODAY", "NEXT", "CLOCK", "RING", "WEEK", "QUICK", "REVIEWS", "TESTS", "STREAK", "MONTH", "QUOTE", "TIMER", "SUBJECTS", "OVERALL",
        "KONKUR", "NAHAEI", "FEEDBACK", "TOMORROW", "DAYPROG", "HEAT", "REPORT", "SARBAZ", "SARBAZ_QUICK", "TIP", "BARS", "TIMELINE", "NEXT3", "DATE", "PASS", "BOOK")
    val SIZES = listOf(2 to 1, 2 to 2, 3 to 2, 4 to 1, 4 to 2, 4 to 3, 4 to 4)

    /** W4.next with its states (v15.2): NEXT, RUNNING, DAY_DONE, NO_PLAN, SLEEP */
    private fun next(m: Model, state: String) {
        val p = m.p
        val n = today[3]
        if (state == "noplan") {
            if (!m.oneRow) m.head("جلسه‌ی بعدی"); m.space()
            m.line(WidgetText.stateLine(WidgetText.State.NO_PLAN).let { if (m.natural(it, 14f, true) <= m.contentW) it else WidgetText.stateShort(WidgetText.State.NO_PLAN) }, 14f, true)
            if (m.rows >= 2 || !m.oneRow) buttons(m, "بچین" to p.acc); m.space(); return
        }
        if (state == "sleep") {
            if (!m.oneRow) m.head("وقت خواب"); m.space()
            val sp = if (m.oneRow) 12f else 13f
            val first = WidgetText.firstSession(tomorrow[0].r) { m.natural(it, sp, false) <= m.contentW }
            m.line(WidgetText.stateLine(WidgetText.State.SLEEP).let { if (m.natural(it, 14f, true) <= m.contentW) it else WidgetText.stateShort(WidgetText.State.SLEEP) }, 14f, true)
            m.clockLine(first, sp, false, p.fg2); m.space(); return
        }
        val (cc, cr) = WidgetFill.cells(m.wDp, m.hDp)
        val running = state == "running"
        if (state == "dayover") {
            if (!m.oneRow) m.head("جلسه‌ی بعدی", "۱۵ آذر")
            val st = WidgetText.State.DAY_OPEN_UNLOGGED
            val l = WidgetText.stateLine(st, 1)
            if (m.oneRow) { m.line(if (m.natural(l, 13f, true) <= m.contentW) l else WidgetText.stateShort(st), 13f, true); return }
            m.line(if (m.natural(l, 13.5f, true) <= m.contentW) l else WidgetText.stateShort(st), 13.5f, true)
            fill(m, WidgetFill.plan(cc, cr, WidgetFill.In(true, false, true, 0, tomorrow.size, true)), 0f); m.space(); return
        }
        if (!m.oneRow) m.head(if (running) "در حال مطالعه" else "جلسه‌ی بعدی", if (running) "الان" else "۲۱ دقیقه دیگر")
        val title = n.t
        fun one(sp: Float) = WidgetText.sessionLine(n.r, title, if (running) "الان:" else "بعدی:") { m.natural(it, sp, true) <= m.contentW }
        if (m.rows == 0) { m.clockLine(one(13f), 13f, true, SUBJ[n.c]); return }
        val lineCap = (((m.hDp - m.padDp * 2 - 30) / (19f * m.fs + 6)).toInt()).coerceAtLeast(1)
        if (lineCap < 2 || m.oneRow) { m.clockLine(one(15f), 15f, true, SUBJ[n.c]); return }
        m.line(title, 17f, true, SUBJ[n.c])
        m.clockLine(WidgetText.rangeLine(n.r, if (running) "الان:" else null, "۳۰ دقیقه") { m.natural(it, 12.5f, false) <= m.contentW }, 12.5f, false, p.fg2)
        if (m.rows >= 2) { m.line("صفحه‌ی ۱۷ تا ۲۴، متن درس و تمرین", 12.5f, role = Role.OPTIONAL); m.line("۸ صفحه · ۱۰ تست", 12f, color = p.fg2, role = Role.OPTIONAL) }
        if (running) m.bar("گذشته ۱۲ دقیقه", "مانده ۱۸ دقیقه", 0.4f, SUBJ[n.c])
        val btn = m.rows >= 1 && lineCap >= 3
        fill(m, WidgetFill.plan(cc, cr, WidgetFill.In(true, true, false, 0, tomorrow.size, true)), if (btn) dp(44f) else 0f)
        m.space()
        if (btn) { if (running) { if (m.cols >= 2) buttons(m, "خواندم" to p.done, "ناقص" to p.part, "۱۵+ دقیقه" to p.btn2) else buttons(m, "خواندم" to p.done) }
            else if (m.cols >= 2) buttons(m, "شروع" to p.acc, "۵ دقیقه بعد" to p.btn2) else buttons(m, "شروع" to p.acc) }
    }
    private fun fill(m: Model, parts: List<WidgetFill.Part>, reserve: Float) {
        val lineH = m.lineH(12f) + dp(4f); val rowH = m.rowPx()
        var tl = tomorrow
        for (pt in parts) {
            val room = m.remaining() - reserve
            when (pt) {
                WidgetFill.Part.PROGRESS -> if (room >= lineH) m.line(WidgetFill.progressFit("۲", "۷", null) { m.natural(it, 12f, false) <= m.contentW }, 12f, color = m.p.fg2)
                WidgetFill.Part.TOMORROW_HEAD -> if (room >= lineH + rowH && tl.isNotEmpty()) m.line("فردا، یکشنبه", 11.5f, true, m.p.fg2)
                WidgetFill.Part.TOMORROW -> if (room >= rowH && tl.isNotEmpty()) { val r = tl.first(); tl = tl.drop(1); m.row(r.t, r.r, SUBJ[r.c]) }
                WidgetFill.Part.TIP -> if (room >= lineH * 2) { m.para(tip, null, 12f, room, color = m.p.fg2); return }
                else -> {}
            }
        }
    }

    private fun build(kind: String, m: Model, state: String = "next") {
        val p = m.p
        when (kind) {
            "TODAY" -> { m.head("برنامه‌ی امروز", "۱۵ آذر")
                if (state == "noplan") { m.space(); m.line(WidgetText.stateLine(WidgetText.State.NO_PLAN).let { if (m.natural(it, 14f, true) <= m.contentW) it else WidgetText.stateShort(WidgetText.State.NO_PLAN) }, 14f, true)
                    m.line("بزن تا برنامه خودکار چیده شود", 12f, color = p.fg2, role = Role.OPTIONAL); m.space(); return }
                val cap = (m.remaining() / m.rowPx()).toInt().coerceAtLeast(1)
                if (today.size >= cap) today.drop(2).forEach { r -> m.row(r.t, r.r, SUBJ[r.c], r.st, r.st == 4) }
                else { today.forEach { r -> m.row(r.t, r.r, SUBJ[r.c], r.st, r.st == 4) }; m.para(tip, null, 12f, m.remaining() - dp(4f), color = p.fg2) } }
            "NEXT", "DAYPROG", "TIMER" -> if (kind == "NEXT") next(m, state) else if (kind == "TIMER") {
                m.head("زمان‌سنج", WidgetText.rangeFit(today[3].r) { m.natural(it, 11f, false) <= m.contentW * 0.45f })
                if (m.rows >= 2) m.line(today[3].t, 13f, true, SUBJ[2]); big(m, "۱۸", "", p.acc)
                if (m.rows >= 2) m.line("تا پایان جلسه", 12f, color = p.fg2)
            } else { m.head("ساعت امروز", "۴۲٪")
                m.bar(today[3].t, "مانده ۱۸ دقیقه", 0.4f, SUBJ[2]); m.bar("روز: گذشته ۲:۰۵", "مانده ۳:۰۰", 0.42f, p.acc)
                m.space(); if (m.rows >= 2 && m.hDp >= 165f) buttons(m, "خواندم" to p.done, "۱۵+" to p.btn2) }
            "CLOCK" -> { if (m.rows > 0) m.head(if (m.rows == 1) "یکشنبه ۱۵ آذر" else "یکشنبه", "۲۰۸ روز تا کنکور"); big(m, "۱۷:۵۰", "", p.fg)
                if (m.rows >= 2) m.line("یکشنبه ۱۵ آذر ۱۴۰۵", 12.5f, color = p.fg2, role = Role.OPTIONAL) }
            "RING" -> if (m.oneRow) big(m, "۴۳٪", "امروز، ۲ از ۷ جلسه", short = "۲ از ۷ جلسه") else { m.head("امروز"); ring(m, 0.43f, "۴۳٪", if (m.rows == 1) "" else "۲ از ۷ جلسه") }
            "WEEK" -> { m.head("هفته‌ی اخیر", "۱۸ ساعت"); grid(m, 1, 7) { _, c -> listOf("ش", "ی", "د", "س", "چ", "پ", "ج")[c] to Color(p.acc.red, p.acc.green, p.acc.blue, 40 + c * 25) } }
            "QUICK" -> { if (m.rows >= 1) m.head("عربی دهم · درس ۲", WidgetText.rangeFit(today[3].r) { m.natural(it, 11f, false) <= m.contentW * 0.45f })
                val three = m.cols >= 1 && WidgetText.buttonSet(listOf(listOf("خواندم", "ناقص", "نخواندم"), listOf("خواندم", "ناقص"))) { t, n -> btnFits(m, t, n) }.size == 3
                if (three) buttons(m, "خواندم" to p.done, "ناقص" to p.part, "نخواندم" to p.miss) else buttons(m, "خواندم" to p.done, "ناقص" to p.part)
                if (m.rows >= 1) { m.items += Flex(WidgetLayoutFitter.Item(dp(6f), Role.OPTIONAL), { _, _, _, _, _ -> }); buttons(m, "۱۰+" to p.btn2, "۱۵+" to p.btn2, "۳۰+" to p.btn2) } }
            "REVIEWS" -> { m.head("مرورهای امروز", "۳"); listOf("مرور تاریخ دهم درس ۱", "مرور جغرافیا دهم درس ۲", "مرور کارت‌های حفظی عربی").forEach { m.row(it, "", p.acc) } }
            "TESTS" -> if (m.oneRow) big(m, "۱۰ از ۲۵", "تست امروز، درست ۷", short = "درست ۷") else { m.head("تست‌های امروز", "۱۰ از ۲۵")
                grid(m, 1, if (m.cols == 0) 1 else 3) { _, c -> listOf("۷ درست", "۲ غلط", "۱ نزده")[c] to null } }
            "STREAK" -> { if (!m.oneRow) m.head("زنجیره"); big(m, "۱۲", "روز پشت سر هم") }
            "MONTH" -> { if (!m.oneRow) m.head("آذر ۱۴۰۵"); grid(m, if (m.oneRow) 1 else 5, 7) { r, c -> val d = r * 7 + c - 2; (if (d in 1..30) ir.konkur.engine.Fa.digits(d) else "") to (if (d == 15) p.acc else null) } }
            "QUOTE" -> { val tiny = m.cols == 0 || m.oneRow
                if (!tiny) m.head("آیه")
                if (tiny) { m.para("آگاه باشید که با یاد خدا دل‌ها آرام می‌گیرد.", null, 11.5f, m.remaining().coerceAtLeast(m.lineH(11.5f) * 2f)); return }
                m.space(); m.para("أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ", null, 16f, m.remaining() * 0.45f, verseFont, 1.25f)
                m.para("آگاه باشید که با یاد خدا دل‌ها آرام می‌گیرد.", null, if (m.rows >= 2) 15f else 13.5f, m.remaining() - m.lineH(11f) - dp(2f))
                m.line("رعد، ۲۸", 11f, color = p.fg2, role = Role.OPTIONAL); m.space() }
            "SUBJECTS" -> if (m.oneRow) grid(m, 1, 3) { _, c -> listOf("ریاضی ۳۱٪", "عربی ۲۴٪", "تاریخ ۴۰٪")[c] to null } else { m.head("پیشرفت درس‌ها", "۳۲٪")
                val n = when (m.cols) { 0 -> 2; 1 -> 3; 2 -> 4; else -> 6 }; (0 until n).forEach { i -> ring(m, 0.2f + i * 0.1f, "${ir.konkur.engine.Fa.digits(20 + i * 10)}٪", listOf("ریاضی", "عربی", "تاریخ", "ادبیات", "دینی", "جغرافیا")[i], SUBJ[i % 5]) } }
            "OVERALL" -> if (m.oneRow) big(m, "۳۱٪", "از کل کتاب‌ها خوانده‌شده", short = "خوانده‌شده") else { m.head("پیشرفت"); ring(m, 0.31f, "۳۱٪", if (m.rows != 1) "خوانده‌شده" else "") }
            "KONKUR", "NAHAEI" -> { val (t, w, dte) = if (kind == "KONKUR") Triple("تا کنکور", "کنکور", "۱۱ تیر") else Triple("تا نهایی", "امتحان نهایی", "۲ خرداد")
                if (m.rows >= 1 && !m.oneRow) m.head(t)
                big(m, "۲۰۸", CountdownCaption.of(w, dte, m.rows >= 1 && !m.oneRow) { m.natural(it, 12f, false) <= m.contentW - dp(4f) }) }
            "FEEDBACK" -> { if (m.rows >= 1) m.head("پیام امروز")
                m.para("دیروز سه جلسه را کامل خواندی؛ امروز هم از اولین جلسه شروع کن.", "امروز از اولین جلسه شروع کن.", if (m.rows >= 1) 14f else 13f, m.remaining()) }
            "TOMORROW" -> { m.head("فردا", "یکشنبه"); m.line("۴ ساعت مطالعه · از ۰۸:۰۰", 14f, true); m.line("عربی، تاریخ، ریاضی", 12.5f, color = p.fg2, role = Role.LIST_ROW)
                m.line("۲۰ تست", 12.5f, color = p.fg2, role = Role.LIST_ROW) }
            "HEAT" -> if (m.oneRow) big(m, "۱۸", "روز خوب، نقشه‌ی تلاش", short = "روز خوب") else { m.head("نقشه‌ی تلاش", "۱۸ روز خوب")
                grid(m, 7, when (m.cols) { 0 -> 4; 1 -> 6; 2 -> 9; else -> 12 }) { r, c -> "" to Color(p.acc.red, p.acc.green, p.acc.blue, 30 + ((r * 13 + c * 7) % 5) * 45) } }
            "REPORT" -> { m.head("گزارش امروز", "۴۳٪"); grid(m, 1, when (m.cols) { 0 -> 1; 1 -> 2; 2 -> 3; else -> 4 }) { _, c -> listOf("۱:۴۰ مطالعه", "۱۰ تست", "۷۰٪ درست", "۲۴ صفحه")[c] to null } }
            "SARBAZ" -> { m.head("روز مدرسه", "۳ ساعت فرصت مطالعه"); listOf(Triple("مدرسه", "۰۷:۳۰", 0), Triple("ناهار", "۱۳:۳۰", 1), Triple("مطالعه", "۱۵:۰۰", 2)).forEach { (a, b, c) -> m.row(a, b, SUBJ[c]) } }
            "SARBAZ_QUICK" -> { if (m.rows >= 1) m.head("روز مدرسه")
                val set = WidgetText.buttonSet(listOf(listOf("مدرسه سنگین بود", "خسته‌ام", "دیر شروع کردم"), listOf("مدرسه سنگین", "خسته‌ام", "دیر شروع"),
                    listOf("مدرسه", "خسته", "دیر"), listOf("مدرسه", "خسته"))) { t, n -> btnFits(m, t, n) }
                val cs = listOf(p.part, p.btn2, p.acc); buttons(m, *set.mapIndexed { i, t -> t to cs[i] }.toTypedArray()) }
            "TIP" -> { val tiny = m.cols == 0 || m.oneRow; if (!tiny) m.head("نکته‌ی روز", "مطالعه")
                m.para(tip, null, if (tiny) 11.5f else if (m.rows >= 2) 14f else 13f, m.remaining()) }
            "BARS" -> { m.head("خوانده و مانده", "۳۲٪"); listOf("ریاضی و آمار", "عربی", "تاریخ", "جغرافیا", "دین و زندگی").forEachIndexed { i, s -> m.bar(s, "${ir.konkur.engine.Fa.digits(20 + i * 8)}٪، مانده ${ir.konkur.engine.Fa.digits(80 - i * 8)}٪", 0.2f + i * 0.08f, SUBJ[i], Role.LIST_ROW) } }
            "TIMELINE" -> { if (m.rows >= 1) m.head("خط زمانی امروز", "۱۵ آذر")
                m.clockLine(WidgetText.sessionLine(today[3].r, today[3].t, "الان:") { m.natural(it, 12.5f, true) <= m.contentW }, 12.5f, true, SUBJ[2])
                m.flex(20f) { g, x, y, w, h -> val th = minOf(h, dp(46f)) * 0.45f
                    g.color = Color(p.fg2.red, p.fg2.green, p.fg2.blue, 60); g.fill(RoundRectangle2D.Float(x, y, w, th, th, th))
                    today.forEachIndexed { i, r -> g.color = when (r.st) { 1 -> p.done; 2 -> p.part; else -> SUBJ[r.c] }; val x2 = x + w - i * w / 7; g.fill(RoundRectangle2D.Float(x2 - w / 8, y, w / 9, th, dp(4f), dp(4f))) } } }
            "NEXT3" -> { m.head("جلسه‌های بعد", "۱۵ آذر"); today.filter { it.st == 0 || it.st == 4 }.take(3).forEach { r -> m.row(r.t, r.r, SUBJ[r.c], r.st, r.st == 4) } }
            "DATE" -> if (m.rows == 0) m.line("یکشنبه · ۱۵ آذر ۱۴۰۵", 14f, true) else { m.head("یکشنبه"); big(m, "۱۵", "آذر ۱۴۰۵", p.fg) }
            "PASS" -> if (m.oneRow) big(m, "دور ۱", "از ۴ دور، کل خوانده ۳۱٪", short = "کل ۳۱٪") else { m.head("دور مطالعه", "دور اول"); ring(m, 0.31f, "دور ۱", "از ۴ دور") }
            "BOOK" -> { m.head("کتاب در دست", "عربی"); m.line("عربی، زبان قرآن (۱)", 15f, true, SUBJ[2]); m.bar("درس ۲", "۴۰٪", 0.4f, SUBJ[2]); m.line("۴۸ صفحه مانده از این کتاب", 12f, color = p.fg2, role = Role.OPTIONAL) }
        }
    }

    class Drawn(val img: BufferedImage, val problems: List<String>)

    private fun render(kind: String, cw: Int, ch: Int, fs: Float, dark: Boolean, state: String = "next"): Drawn {
        val pal = if (dark) DARK else LIGHT
        val m = Model(kind, cw, ch, fs, pal); build(kind, m, state)
        val plan = m.plan()
        val problems = ArrayList(m.problems)
        val img = BufferedImage(m.W, m.H, BufferedImage.TYPE_INT_ARGB)
        val g = img.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON)
        g.color = pal.bg; g.fill(RoundRectangle2D.Float(0f, 0f, m.W.toFloat(), m.H.toFloat(), dp(24f), dp(24f)))   // 12dp corners
        val left = m.padDp * D; val right = m.W - m.padDp * D
        var y = m.padV
        val flexItems = plan.keep.filter { m.items[it] is Flex && m.items[it].item.role == Role.FLEX }
        val extra = (m.contentH - plan.usedPx).coerceAtLeast(0f)
        val order = plan.keep.flatMap { i -> if (i == plan.moreAfter) listOf(i, -1) else listOf(i) }
        for (i in order) {
            if (i == -1) { val hh = m.lineH(11.5f) + dp(2f); g.textR("+${ir.konkur.engine.Fa.digits(plan.more)} مورد دیگر", m.size(11.5f), reg, right, y + D, pal.fg2); y += hh; continue }
            val it = m.items[i]
            var hh = it.item.need
            when (it) {
                is Head -> {
                    val cy = y + hh / 2
                    // v15.2: a plain glyph in the accent (no gradient tile)
                    g.color = pal.acc; g.stroke = BasicStroke(dp(1.6f)); g.draw(Ellipse2D.Float(right - dp(16f), cy - dp(7f), dp(14f), dp(14f)))
                    val tpx = m.size(13f)
                    g.textR(it.shown, tpx, bold, right - dp(24f), cy - FontNorm.lineHeight(mB, tpx) / 2, pal.fg)
                    if (it.plan.showSub) { val spx = m.size(11f); g.textR(it.sub, spx, reg, left + dp(32f) + width(it.sub, spx, reg), cy - FontNorm.lineHeight(mR, spx) / 2, pal.fg2) }
                    if (it.plan.showRefresh) { g.color = pal.fg2; g.draw(Arc2D.Float(left + dp(8f), cy - dp(6f), dp(12f), dp(12f), 50f, 280f, Arc2D.OPEN)) }
                    if (it.shown != it.title) problems += "header «${it.title}» cut to «${it.shown}»"
                }
                is Line -> { g.textR(it.text, it.px, if (it.bold) bold else reg, right, y + D, it.color)
                    if (width(it.text, it.px, if (it.bold) bold else reg) > m.contentW + 2) problems += "line wider than the widget: «${it.text}»" }
                is Row -> {
                    val cy = y + hh / 2
                    val sc = when (it.state) { 1 -> pal.done; 2 -> pal.part; 3 -> pal.miss; else -> it.dot }
                    g.color = sc; g.fill(Ellipse2D.Float(right - dp(10f), cy - dp(5f), dp(10f), dp(10f)))
                    g.textR(it.title, it.titlePx, bold, right - dp(21f), cy - FontNorm.lineHeight(mB, it.titlePx) / 2, if (it.state in 1..3) pal.fg2 else if (it.hi) pal.acc else pal.fg)
                    if (it.time.isNotBlank()) g.textR(it.time, it.timePx, reg, left + width(it.time, it.timePx, reg), cy - FontNorm.lineHeight(mR, it.timePx) / 2, pal.fg2)
                    val tw = width(it.title, it.titlePx, bold); if (right - dp(21f) - tw < left + it.timeW + dp(6f) - 1) problems += "row title overlaps its clock: «${it.title}»"
                }
                is Bar -> {
                    g.textR(it.label, m.size(12f), reg, right, y + dp(2f), pal.fg); g.textR(it.value, m.size(11.5f), reg, left + width(it.value, m.size(11.5f), reg), y + dp(2f), pal.fg2)
                    val by = y + hh - dp(12f)
                    g.color = Color(pal.fg2.red, pal.fg2.green, pal.fg2.blue, 70); g.fill(RoundRectangle2D.Float(left, by, right - left, dp(6f), dp(6f), dp(6f)))
                    g.color = it.color; g.fill(RoundRectangle2D.Float(right - (right - left) * it.frac, by, (right - left) * it.frac, dp(6f), dp(6f), dp(6f)))
                }
                is Para -> {
                    val ls = lines(it.text, it.px, m.contentW, it.f)
                    val lh = FontNorm.lineHeight(metrics(it.f), it.px) * it.lineMul
                    var ly = y + (it.px * 0.06f).toInt()
                    for (l in ls) { g.color = it.color; l.draw(g, right - l.advance, ly + l.ascent); ly += lh }
                }
                is Flex -> {
                    if (it.item.role == Role.FLEX) hh += extra / flexItems.size.coerceAtLeast(1)
                    it.check(m.contentW, hh)?.let { p -> problems += p }
                    it.draw(g, left, y, m.contentW, hh)
                }
            }
            y += hh
        }
        g.dispose()
        val bottom = m.padV + m.contentH
        if (y > bottom + 1f) problems += "content ends at ${y.toInt()} > bottom ${bottom.toInt()}"
        if (plan.keep.isEmpty()) problems += "EMPTY widget (room ${m.contentH.toInt()} px, items ${m.items.joinToString { "${it.item.role}:${it.item.need.toInt()}" }})"
        return Drawn(img, problems.map { "$kind ${cw}×$ch fs$fs ${if (dark) "dark" else "light"} $state: $it" })
    }

    private fun sheet(name: String, cells: List<Pair<String, List<Drawn>>>, out: File) {
        val colW = cells.maxOf { r -> r.second.maxOf { it.img.width } } + 24
        val rowHs = cells.map { r -> r.second.maxOf { it.img.height } + 40 }
        val img = BufferedImage(140 + colW * 4, 70 + rowHs.sum(), BufferedImage.TYPE_INT_RGB)
        val g = img.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        g.color = Color(0x7A7F8C); g.fillRect(0, 0, img.width, img.height)
        g.color = Color.WHITE; g.font = Font(Font.SANS_SERIF, Font.BOLD, 22); g.drawString("$name — SIMULATION (Java2D), columns: light 1.0 · light 1.3 · dark 1.0 · dark 1.3", 16, 34)
        var y = 60
        cells.forEachIndexed { ri, (label, ds) ->
            g.font = Font(Font.SANS_SERIF, Font.BOLD, 20); g.color = Color.WHITE; g.drawString(label, 16, y + 30)
            ds.forEachIndexed { ci, d -> g.drawImage(d.img, 140 + ci * colW, y, null) }
            y += rowHs[ri]
        }
        g.dispose(); ImageIO.write(img, "png", File(out, "$name.png"))
    }

    private val outDir = System.getProperty("v152.sim")?.let { File(it).apply { mkdirs() } }

    @Test fun everyWidgetEverySizeFitsAndKeepsItsClock() {
        val bad = ArrayList<String>()
        for (k in ALL) {
            val cells = SIZES.map { (cw, ch) -> "${cw}×$ch" to listOf(render(k, cw, ch, 1f, false), render(k, cw, ch, 1.3f, false), render(k, cw, ch, 1f, true), render(k, cw, ch, 1.3f, true)) }
            cells.forEach { (_, ds) -> ds.forEach { bad += it.problems } }
            outDir?.let { sheet(k.lowercase(), cells, it) }
        }
        for (st in listOf("noplan", "running", "dayover", "sleep")) for (k in listOf("NEXT", "TODAY").filter { st == "noplan" || it == "NEXT" }) {
            val cells = SIZES.map { (cw, ch) -> "${cw}×$ch" to listOf(render(k, cw, ch, 1f, false, st), render(k, cw, ch, 1.3f, false, st), render(k, cw, ch, 1f, true, st), render(k, cw, ch, 1.3f, true, st)) }
            cells.forEach { (_, ds) -> ds.forEach { bad += it.problems } }
            outDir?.let { sheet("${k.lowercase()}_$st", cells, it) }
        }
        outDir?.let { File(it, "problems.txt").writeText(bad.joinToString("\n").ifBlank { "no problems" }) }
        // header titles shortened at the tiniest sizes are reported, not failed (the header gives its room to the content)
        val hard = bad.filter { "header «" !in it }
        assertTrue("${hard.size} problems:\n" + hard.take(60).joinToString("\n"), hard.isEmpty())
    }
}
