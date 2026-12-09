package ir.konkur.planner.v14

import ir.konkur.planner.art.WidgetFill
import org.junit.Assert.*
import org.junit.Test
import java.awt.*
import java.awt.font.TextAttribute
import java.awt.font.TextLayout
import java.awt.image.BufferedImage
import java.io.File
import java.text.AttributedString
import javax.imageio.ImageIO

/**
 * v14 offline renders of the «جلسه‌ی بعدی» widget with the ONE fill rule ([WidgetFill]) at 2×1, 2×2, 4×1, 4×2, 4×3, 5×5
 * (launcher cells → dp by the launcher formula 70·n − 14 × 90·n − 20). A Java2D SIMULATION of W4.next / W4.fillRest with the
 * app's Vazirmatn files: the same parts in the same order, the same «whole row or nothing» room checks, the same
 * fit-to-width wording ([WidgetFill.sessionRowFit], [WidgetFill.progressFit]). Not the Android RemoteViews renderer.
 * Fails when any text is wider than the widget's content width or the content runs past the bottom.
 * PNGs: -Dv14.shots → widgets_<scenario>.png
 */
class V14WidgetRendersTest {
    private val res = listOf(File("src/main/res/font"), File("/workspace/work/kp4/app/app/src/main/res/font")).first { it.isDirectory }
    private val out = System.getProperty("v14.shots")?.let { File(it).apply { mkdirs() } }
    private val S = 3f                                          // px per dp (xxhdpi-ish)
    private val reg = Font.createFont(Font.TRUETYPE_FONT, File(res, "vazirmatn_regular.ttf"))
    private val bold = Font.createFont(Font.TRUETYPE_FONT, File(res, "vazirmatn_bold.ttf").takeIf { it.exists() } ?: File(res, "vazirmatn_regular.ttf"))
    private val frc = BufferedImage(1, 1, 1).createGraphics().apply { setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON) }.fontRenderContext

    private fun f(sp: Float, b: Boolean) = (if (b) bold else reg).deriveFont(sp * S)
    private fun layout(t: String, sp: Float, b: Boolean) = TextLayout(AttributedString(t).apply {
        addAttribute(TextAttribute.FONT, f(sp, b)); addAttribute(TextAttribute.RUN_DIRECTION, TextAttribute.RUN_DIRECTION_RTL) }.iterator, frc)
    private fun width(t: String, sp: Float, b: Boolean = false) = if (t.isEmpty()) 0f else layout(t, sp, b).advance + 2
    private fun lineBmp(sp: Float, b: Boolean = false) = layout("سلام ۱۲", sp, b).let { (it.ascent + it.descent) * 1.12f }

    private class Next(val title: String, val range: String, val detail: String, val running: Boolean)
    private class Row(val title: String, val range: String, val color: Int)
    private class Scn(val name: String, val caption: String, val hasPlan: Boolean, val next: Next?, val todayRows: Int, val done: Int, val debt: Int,
                      val tomorrow: List<Row>, val tip: String, val minutes: String?)

    private val tomorrow = listOf(Row("عربی ۱۲ — درس ۳", "۰۸:۰۰\u00A0تا\u00A0۰۹:۲۰", 0x0E9F6E), Row("ریاضی ۱۰ — فصل ۲", "۰۹:۳۵\u00A0تا\u00A0۱۰:۴۵", 0x2563EB),
        Row("تاریخ ۱۱ — درس ۷", "۱۱:۰۰\u00A0تا\u00A0۱۲:۰۰", 0xB45309), Row("فلسفه ۱۱ — درس ۲", "۱۶:۰۰\u00A0تا\u00A0۱۷:۱۰", 0x7C3AED))
    private val tip = "بعد از هر جلسه دو دقیقه از حفظ بنویس چه خواندی؛ همین مرور کوتاه یادگیری را محکم می‌کند."
    private val scns = listOf(
        Scn("next", "جلسه‌ی بعدی + پیشرفت، بدهی، فردا، نکته", true, Next("ادبیات ۱۲ — درس ۵", "۱۷:۰۶\u00A0تا\u00A0۱۷:۴۰", "۱۲ صفحه و ۲۰ تست", false), 7, 3, 1, tomorrow, tip, "۱:۲۰ از ۴:۰۵"),
        Scn("running", "در حال مطالعه", true, Next("عربی ۱۲ — درس ۳", "۱۸:۰۰\u00A0تا\u00A0۱۹:۲۰", "قواعد + ۲۵ تست", true), 7, 4, 0, tomorrow, tip, "۲:۱۰ از ۴:۰۵"),
        Scn("dayover", "امروز تمام شد: پیشرفت، بدهی، فردا", true, null, 7, 5, 2, tomorrow, tip, "۳:۰۵ از ۴:۰۵"),
        Scn("noplan", "برنامه‌ای نیست → «بچین»", false, null, 0, 0, 0, emptyList(), tip, null))
    private val sizes = listOf(2 to 1, 2 to 2, 4 to 1, 4 to 2, 4 to 3, 5 to 5)

    /** draws one widget; returns the problems (text too wide, content past the bottom) */
    private fun widget(g: Graphics2D?, x0: Float, y0: Float, cols: Int, rows: Int, s: Scn): List<String> {
        val wDp = 70f * cols - 14f; val hDp = 90f * rows - 20f
        val W = wDp * S; val H = hDp * S
        val sizeClass = when { hDp < 75 -> 0; hDp < 150 -> 1; hDp < 230 -> 2; else -> 3 }
        val oneRow = hDp < 120
        val pad = (if (sizeClass == 0) 12f * 0.7f else 12f) * S
        val cw = W - 2 * pad
        val bad = ArrayList<String>()
        g?.color = Color(0xF4F5F9); g?.fill(java.awt.geom.RoundRectangle2D.Float(x0, y0, W, H, 22 * S, 22 * S))
        g?.color = Color(0, 0, 0, 30); g?.draw(java.awt.geom.RoundRectangle2D.Float(x0, y0, W, H, 22 * S, 22 * S))
        var y = y0 + pad
        val bottom = y0 + H - pad
        fun text(t: String, sp: Float, b: Boolean, c: Int) {
            val w = width(t, sp, b); val h = lineBmp(sp, b) + 2 * S
            if (w > cw + 1) bad += "${cols}×$rows ${s.name}: «$t» ${w.toInt()}px > ${cw.toInt()}px"
            if (y + h > bottom + 1) bad += "${cols}×$rows ${s.name}: «$t» past the bottom"
            g?.let { gg -> val l = layout(t, sp, b); gg.color = Color(c); l.draw(gg, x0 + pad + cw - l.advance, y + l.ascent) }
            y += h
        }
        fun head(t: String) { text(t, 13f, true, 0x30323A); y += (30f * S - (lineBmp(13f, true) + 2 * S)).coerceAtLeast(0f) }
        val lineH = lineBmp(12f) + 4 * S
        val rowH = maxOf(lineBmp(13f, true), lineBmp(11.5f), 15f * S) + 6 * S
        fun row(r: Row) {
            val tw = width(r.range, 11.5f)
            val titleRoom = cw - tw - 14 * S
            var t = r.title
            if (width(t, 13f, true) > titleRoom) t = t.substringBefore(" — ")      // RowTitle.short (lesson dropped)
            if (width(t, 13f, true) > titleRoom) bad += "${cols}×$rows ${s.name}: row «$t» too wide"
            if (y + rowH > bottom + 1) bad += "${cols}×$rows ${s.name}: row past the bottom"
            g?.let { gg ->
                gg.color = Color(r.color); gg.fillOval((x0 + pad + cw - 8 * S).toInt(), (y + rowH / 2 - 4 * S).toInt(), (8 * S).toInt(), (8 * S).toInt())
                val l = layout(t, 13f, true); gg.color = Color(0x1B1C22); l.draw(gg, x0 + pad + cw - 14 * S - l.advance, y + 3 * S + l.ascent)
                val lr = layout(r.range, 11.5f, false); gg.color = Color(0x6B7280); lr.draw(gg, x0 + pad, y + 4 * S + lr.ascent)
            }
            y += rowH
        }
        fun button(labels: List<String>) {
            if (y + 36 * S > bottom + 1) bad += "${cols}×$rows ${s.name}: buttons past the bottom"
            var x = x0 + pad + cw
            labels.forEach { lb ->
                val w = width(lb, 12f, true) + 20 * S
                if (x - w < x0 + pad - 1) { bad += "${cols}×$rows ${s.name}: button «$lb» does not fit"; return@forEach }
                g?.let { gg -> gg.color = Color(0x5B6CF0); gg.fill(java.awt.geom.RoundRectangle2D.Float(x - w, y + 4 * S, w, 30 * S, 10 * S, 10 * S))
                    val l = layout(lb, 12f, true); gg.color = Color.WHITE; l.draw(gg, x - w + 10 * S, y + 4 * S + 15 * S + l.ascent / 2) }
                x -= w + 6 * S
            }
            y += 36 * S
        }
        val (cc, cr) = WidgetFill.cells(wDp, hDp)
        assertEquals("cells of ${cols}×$rows", cols to rows, cc to cr)
        val parts = WidgetFill.plan(cc, cr, WidgetFill.In(s.hasPlan, s.next != null, s.next == null && s.todayRows > 0, s.debt, s.tomorrow.size, s.tip.isNotBlank()))
        fun fill(reserve: Float): Boolean {
            var added = false; var tl = s.tomorrow
            for (p in parts) {
                val room = bottom - y - reserve
                when (p) {
                    WidgetFill.Part.PROGRESS -> if (room >= lineH && s.todayRows > 0) { text(WidgetFill.progressFit("${digits(s.done)}", digits(s.todayRows), s.minutes) { width(it, 12f) <= cw }, 12f, false, 0x6B7280); added = true }
                    WidgetFill.Part.DEBT -> if (room >= lineH && s.debt > 0) { text("بدهی امروز: ${digits(s.debt)} جلسه".let { if (width(it, 12f) <= cw) it else "بدهی: ${digits(s.debt)}" }, 12f, false, 0xB45309); added = true }
                    WidgetFill.Part.TOMORROW_HEAD -> if (room >= lineH + rowH && tl.isNotEmpty()) { text("فردا، ۱۸ آذر", 11.5f, true, 0x6B7280); added = true }
                    WidgetFill.Part.TOMORROW -> if (room >= rowH && tl.isNotEmpty()) { row(tl.first()); tl = tl.drop(1); added = true }
                    WidgetFill.Part.TIP -> if (room >= lineH * 2) {
                        // paraFit: as many whole lines as the room holds, word-cut with «…» on the last one
                        val words = s.tip.split(' '); var line = ""; val lines = ArrayList<String>()
                        for (w in words) { val c = if (line.isEmpty()) w else "$line $w"; if (width(c, 12f) <= cw) line = c else { lines += line; line = w } }
                        if (line.isNotEmpty()) lines += line
                        val fit = ((room) / (lineBmp(12f) * 1.12f / 1.12f + 2 * S)).toInt().coerceAtMost(lines.size)
                        lines.take(fit).forEachIndexed { i, l0 -> text(if (i == fit - 1 && fit < lines.size) l0.substringBeforeLast(' ') + "…" else l0, 12f, false, 0x6B7280) }
                        added = true; return added }
                    else -> {}
                }
            }
            return added
        }
        if (WidgetFill.Part.MAKE_PLAN in parts) {
            if (!oneRow) head("جلسه‌ی بعدی")
            text("برنامه‌ای چیده نشده".let { if (width(it, 14f, true) <= cw) it else "برنامه‌ای نیست" }, 14f, true, 0x1B1C22)
            val lineCap = (((hDp - 2 * pad / S - (if (sizeClass > 0) 30 else 0)) / 25f).toInt()).coerceAtLeast(1)
            if (lineCap >= 3 || !oneRow) button(listOf("بچین"))
            return bad
        }
        val n = s.next
        if (n == null) { if (!oneRow) head("جلسه‌ی بعدی"); if (!fill(0f)) text("آفرین، امروز تمام شد", 13f, false, 0x6B7280); return bad }
        if (!oneRow) head(if (n.running) "در حال مطالعه" else "جلسه‌ی بعدی")
        val lineCap = (((hDp - 2 * pad / S - (if (sizeClass > 0) 30 else 0)) / 25f).toInt()).coerceAtLeast(1)
        if (sizeClass == 0) { text(WidgetFill.sessionRowFit(n.range, n.title, n.running, !n.running) { width(it, 13f, true) <= cw }, 13f, true, 0x1B1C22); return bad }
        if (lineCap < 2 || oneRow) { text(WidgetFill.sessionRowFit(n.range, n.title, n.running, !n.running) { width(it, 15f, true) <= cw }, 15f, true, 0x2563EB); return bad }
        text(n.title.let { if (width(it, 17f, true) <= cw) it else it.substringBefore(" — ") }, 17f, true, 0x2563EB)
        text((if (n.running) "الان: " else "") + n.range, 12.5f, false, 0x6B7280)
        if (sizeClass >= 2 && bottom - y - 44 * S >= lineBmp(12.5f) + 2 * S) text(n.detail, 12.5f, false, 0x1B1C22)
        val buttons = lineCap >= 3
        fill(if (buttons) 44 * S else 0f)
        if (buttons) { y = maxOf(y, bottom - 36 * S); button(if (n.running) listOf("خواندم") + (if (wDp >= 200) listOf("ناقص", "۱۵+ دقیقه") else emptyList())
            else listOf("شروع") + (if (wDp >= 200) listOf("۵ دقیقه بعد") else emptyList())) }
        return bad
    }

    private fun digits(n: Int) = n.toString().map { "۰۱۲۳۴۵۶۷۸۹"[it - '0'] }.joinToString("")

    @Test fun fillRuleRendersFitAtEverySize() {
        val all = ArrayList<String>()
        for (s in scns) {
            val im = BufferedImage((860 * S).toInt(), (690 * S).toInt(), BufferedImage.TYPE_INT_RGB)
            val g = im.createGraphics()
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
            g.color = Color(0xD9DCE6); g.fillRect(0, 0, im.width, im.height)
            layout("ویجت «جلسه‌ی بعدی» — ${s.caption} (شبیه‌سازی، نه رندر اندروید)", 12f, true).let { l -> g.color = Color(0x30323A); l.draw(g, im.width - 16 * S - l.advance, 8 * S + l.ascent) }
            // RTL sheet, laid out from the right: row 1 = 2×1, 4×1, 2×2, 4×2; row 2 = 4×3, 5×5
            for ((rowY, group) in listOf(44f to listOf(2 to 1, 4 to 1, 2 to 2, 4 to 2), 236f to listOf(4 to 3, 5 to 5))) {
                var right = 860f - 16f
                for ((c, r) in group) {
                    val w = 70f * c - 14f
                    val x = (right - w) * S
                    g.font = Font(Font.SANS_SERIF, Font.PLAIN, (10 * S).toInt()); g.color = Color(0x6B7280); g.drawString("${c}×$r", x, (rowY - 4) * S)
                    all += widget(g, x, rowY * S, c, r, s)
                    right -= w + 14f
                }
            }
            g.dispose()
            out?.let { ImageIO.write(im, "png", File(it, "widgets_${s.name}.png")) }
        }
        println("WIDGET RENDERS problems: ${all.size}"); all.forEach { println("  $it") }
        assertTrue(all.joinToString("\n"), all.isEmpty())
    }

    @Test fun sessionWordingFitsNarrowWidths() {
        val r = "۱۷:۰۶\u00A0تا\u00A0۱۷:۴۰"
        assertEquals("بعدی: $r، ادبیات ۱۲ — درس ۵", WidgetFill.sessionRowFit(r, "ادبیات ۱۲ — درس ۵", false, true) { true })
        assertEquals("ادبیات ۱۲", WidgetFill.sessionRowFit(r, "ادبیات ۱۲ — درس ۵", false, true) { it.length <= 9 })
        assertEquals("۱۷:۰۶، ادبیات ۱۲", WidgetFill.sessionRowFit(r, "ادبیات ۱۲ — درس ۵", false, true) { it.length <= 16 })
        assertEquals("۳ از ۷ جلسه", WidgetFill.progressFit("۳", "۷", "۱:۲۰ از ۴:۰۵") { it.length <= 12 })
    }
}
