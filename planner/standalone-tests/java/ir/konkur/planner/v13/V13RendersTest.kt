package ir.konkur.planner.v13

import ir.konkur.engine.PlanStats
import ir.konkur.planner.art.Harakat
import ir.konkur.planner.data.CapacitySummary
import ir.konkur.planner.notify.SessionText
import ir.konkur.planner.ui.WindowSizes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.awt.Color
import java.awt.Font
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.font.FontRenderContext
import java.awt.font.LineBreakMeasurer
import java.awt.font.TextAttribute
import java.awt.font.TextLayout
import java.awt.geom.AffineTransform
import java.awt.geom.RoundRectangle2D
import java.awt.image.BufferedImage
import java.io.File
import java.text.AttributedString
import javax.imageio.ImageIO

/**
 * v13 screen-size classes (unit) and the review renders — all Java2D SIMULATIONS with the bundled fonts, not device
 * screenshots: sizes/ (tabs + hub cards at 320/360/411/480 (+600/840) dp × font scale 1.0/1.3), harakat/ (the verse with
 * coloured marks), notif/ (the session-start card, app font, light / dark, buttons in the system font in the user's order),
 * capacity/ (the plan-capacity sheet). Renders only with -Dv13.shots=<dir>.
 */
class V13RendersTest {
    private val res: File = listOf(File("app/src/main/res"), File("src/main/res"), File("/workspace/work/kp4/app/app/src/main/res")).first { File(it, "font").exists() }
    private val frc = FontRenderContext(AffineTransform(), true, true)
    private fun font(f: String): Font = Font.createFont(Font.TRUETYPE_FONT, File(res, "font/$f"))
    private val reg by lazy { font("vazirmatn_regular.ttf") }
    private val bold by lazy { font("vazirmatn_bold.ttf") }
    private val amiri by lazy { font("amiriquran_regular.ttf") }
    private fun att(s: String, f: Font) = AttributedString(s).apply { addAttribute(TextAttribute.FONT, f); addAttribute(TextAttribute.RUN_DIRECTION, TextAttribute.RUN_DIRECTION_RTL) }
    private fun width(s: String, px: Float, f: Font) = if (s.isEmpty()) 0f else TextLayout(att(s, f.deriveFont(px)).iterator, frc).advance
    private fun Graphics2D.textR(t: String, px: Float, f: Font, right: Float, top: Float, c: Color) {
        if (t.isBlank()) return; val tl = TextLayout(att(t, f.deriveFont(px)).iterator, fontRenderContext); color = c; tl.draw(this, right - tl.advance, top + tl.ascent)
    }
    private fun Graphics2D.textC(t: String, px: Float, f: Font, cx: Float, top: Float, c: Color) {
        val tl = TextLayout(att(t, f.deriveFont(px)).iterator, fontRenderContext); color = c; tl.draw(this, cx - tl.advance / 2, top + tl.ascent)
    }
    /** wrapped RTL paragraph; returns the height used */
    private fun Graphics2D.para(t: String, px: Float, f: Font, right: Float, top: Float, w: Float, c: Color, lh: Float = 1.45f): Float {
        var y = top
        for (p in t.split('\n')) { if (p.isBlank()) continue
            val m = LineBreakMeasurer(att(p, f.deriveFont(px)).iterator, fontRenderContext)
            while (m.position < p.length) { val l = m.nextLayout(w); color = c; l.draw(this, right - l.advance, y + l.ascent); y += px * lh } }
        return y - top
    }
    private fun img(w: Int, h: Int, bg: Color): Pair<BufferedImage, Graphics2D> {
        val i = BufferedImage(w, h, BufferedImage.TYPE_INT_RGB); val g = i.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON)
        g.color = bg; g.fillRect(0, 0, w, h); return i to g
    }
    private fun caption(g: Graphics2D, s: String, x: Int, y: Int) { g.font = Font(Font.SANS_SERIF, Font.PLAIN, 22); g.color = Color(0x8A8F9C); g.drawString(s, x, y) }
    private val shots: File? get() = System.getProperty("v13.shots")?.let { File(it) }

    /* ------------------------------------------------------------------ window sizes (unit) */

    @Test fun windowSizeClasses() {
        assertEquals(WindowSizes.Width.COMPACT, WindowSizes.widthClass(411)); assertEquals(WindowSizes.Width.MEDIUM, WindowSizes.widthClass(600))
        assertEquals(WindowSizes.Width.EXPANDED, WindowSizes.widthClass(840))
        assertTrue("320dp → compact labels", WindowSizes.of(320, 1f).compactLabels)
        assertFalse("360dp at 100 % → full labels", WindowSizes.of(360, 1f).compactLabels)
        assertTrue("360dp at 130 % → compact labels", WindowSizes.of(360, 1.3f).compactLabels)
        assertFalse("480dp at 130 % → full", WindowSizes.of(480, 1.3f).compactLabels)
        assertEquals(1, WindowSizes.of(480, 1f).columns); assertEquals(2, WindowSizes.of(700, 1f).columns); assertEquals(2, WindowSizes.of(900, 1.3f).columns)
        assertEquals("a 600dp window at 130 % keeps one column", 1, WindowSizes.of(600, 1.3f).columns)
        assertTrue(WindowSizes.of(600, 1f).navRail); assertFalse(WindowSizes.of(599, 1f).navRail)
        assertEquals("درس", WindowSizes.tabLabel("lessons", "درس‌ها", true)); assertEquals("درس‌ها", WindowSizes.tabLabel("lessons", "درس‌ها", false))
    }

    @Test fun tabLabelsFitAtEverySizeAndScale() {
        val tabs = listOf("today" to "امروز", "lessons" to "درس‌ها", "tests" to "آزمون", "settings" to "تنظیمات")
        for (w in listOf(320, 360, 411, 480)) for (fs in listOf(1f, 1.3f)) {
            val ws = WindowSizes.of(w, fs)
            val item = w / 4f - 8f   // NavigationBarItem: a quarter of the width minus its padding (dp)
            tabs.forEach { (r, l) ->
                val t = WindowSizes.tabLabel(r, l, ws.compactLabels)
                assertTrue("tab «$t» at ${w}dp × $fs: ${width(t, 12f * fs, reg)} > $item", width(t, 12f * fs, reg) <= item)
            }
        }
    }

    @Test fun sessionBodyExactAndBidiSafe() {
        val b = SessionText.body("فارسی دوازدهم درس ۱۶", "۲۱:۳۵ تا ۲۱:۵۷")
        assertEquals("فارسی دوازدهم درس ۱۶ | از ۲۱:۳۵ تا ۲۱:۵۷", SessionText.clean(b))
        assertTrue("the clocks are isolated", b.contains("\u2068۲۱:۳۵\u2069") && b.contains("\u2068۲۱:۵۷\u2069"))
    }

    /* ------------------------------------------------------------------ renders */

    @Test fun renderSizes() {
        val out = shots?.let { File(it, "sizes").apply { mkdirs() } } ?: return
        val S = 2f
        val tabs = listOf("today" to "امروز", "lessons" to "درس‌ها", "tests" to "آزمون", "settings" to "تنظیمات")
        val cards = listOf("برنامه‌ی کلاس و مدرسه" to "ساعت مدرسه و کلاس‌ها", "یادآوری بیدار شدن و خواب" to "زنگ صبح و شب", "اعلان‌ها" to "نوع، صدا، زمان",
            "ظاهر برنامه" to "تم، فونت، رنگ", "پشتیبان‌گیری" to "ذخیره و بازگردانی", "ویجت‌ها" to "۱۰ ویجت، هر کدام با چند نوع")
        for (w in listOf(320, 360, 411, 480, 600, 840)) for (fs in listOf(1f, 1.3f)) {
            val ws = WindowSizes.of(w, fs)
            val W = (w * S).toInt(); val H = (640 * S).toInt()
            val (im, g) = img(W, H + 40, Color(0xF7F7FB))
            caption(g, "${w}dp × ${fs}  ${ws.width}  cols=${ws.columns}  compactLabels=${ws.compactLabels}  (simulation)", 10, H + 30)
            val railW = if (ws.navRail) 80f * S else 0f
            g.textR("تنظیمات", 28f * fs * S, bold, W - 16 * S, 40 * S, Color(0x1B1C22))
            var y = 100f * S
            val colW = (W - railW - 32 * S - (ws.columns - 1) * 8 * S) / ws.columns
            cards.chunked(ws.columns).forEach { row ->
                var rowH = 0f
                row.forEachIndexed { i, (t, sub) ->
                    val right = W - 16 * S - i * (colW + 8 * S)
                    val tw = colW - 14 * S * 2 - 40 * S - 14 * S - 24 * S
                    val ih = java.awt.image.BufferedImage(1, 1, 1).createGraphics()
                    val th = ih.para(t, 16f * fs * S, reg, 0f, 0f, tw, Color.BLACK) + ih.para(sub, 12f * fs * S, reg, 0f, 0f, tw, Color.BLACK)
                    val ch = maxOf(64f * S, th + 24 * S)
                    g.color = Color(0xECEDF3); g.fill(RoundRectangle2D.Float(right - colW, y, colW, ch, 40 * S, 40 * S))
                    g.color = Color(0x5B6CF0); g.fillOval((right - 14 * S - 40 * S).toInt(), (y + ch / 2 - 20 * S).toInt(), (40 * S).toInt(), (40 * S).toInt())
                    var ty = y + 12 * S
                    ty += g.para(t, 16f * fs * S, reg, right - 68 * S, ty, tw, Color(0x1B1C22))
                    g.para(sub, 12f * fs * S, reg, right - 68 * S, ty, tw, Color(0x62666F))
                    rowH = maxOf(rowH, ch)
                }
                y += rowH + 8 * S
            }
            if (ws.navRail) {
                g.color = Color(0xEEEFF5); g.fillRect(W - railW.toInt(), 0, railW.toInt(), H)   // RTL: the rail on the right
                tabs.forEachIndexed { i, (r, l) -> g.textC(WindowSizes.tabLabel(r, l, ws.compactLabels), 12f * fs * S, reg, W - railW / 2, H / 2f - 120 * S + i * 72 * S, Color(0x30323A)) }
            } else {
                g.color = Color(0xEEEFF5); g.fillRect(0, H - (80 * S).toInt(), W, (80 * S).toInt())
                val iw = W / 4f
                tabs.forEachIndexed { i, (r, l) ->
                    val cx = W - iw * i - iw / 2
                    g.color = if (i == 0) Color(0x5B6CF0) else Color(0x9CA0AC); g.fillOval((cx - 12 * S).toInt(), (H - 62 * S).toInt(), (24 * S).toInt(), (24 * S).toInt())
                    val t = WindowSizes.tabLabel(r, l, ws.compactLabels)
                    g.textC(t, 12f * fs * S, reg, cx, H - 32 * S, if (width(t, 12f * fs * S, reg) > iw - 16 * S) Color.RED else Color(0x30323A))
                }
            }
            g.dispose(); ImageIO.write(im, "png", File(out, "w${w}_fs${(fs * 100).toInt()}.png"))
        }
    }

    @Test fun renderHarakat() {
        val out = shots?.let { File(it, "harakat").apply { mkdirs() } } ?: return
        val verse = "الَّذِينَ إِذَا أَصَابَتْهُمْ مُصِيبَةٌ قَالُوا إِنَّا لِلَّهِ وَإِنَّا إِلَيْهِ رَاجِعُونَ"
        for ((name, dark) in listOf("light" to false, "dark" to true)) {
            val bg = if (dark) Color(0x1E1F24) else Color(0xF6F6FA); val fg = if (dark) Color(0xF1F2F6) else Color(0x1B1C22)
            val (im, g) = img(1100, 560, bg)
            var y = 40f
            for ((label, mode) in listOf("بدون رنگ اعراب" to 0, "اعراب رنگی (تأکید)" to 1, "فقط تنوین و تشدید رنگی" to 2)) {
                g.textR(label, 26f, bold, 1060f, y, if (dark) Color(0xB0B4C0) else Color(0x62666F)); y += 44f
                val a = AttributedString(verse).apply { addAttribute(TextAttribute.FONT, amiri.deriveFont(44f)); addAttribute(TextAttribute.RUN_DIRECTION, TextAttribute.RUN_DIRECTION_RTL)
                    addAttribute(TextAttribute.FOREGROUND, fg) }
                if (mode > 0) verse.forEachIndexed { i, c ->
                    val on = if (mode == 1) Harakat.isMark(c) else Harakat.isTanweenOrShadda(c)
                    if (on) a.addAttribute(TextAttribute.FOREGROUND, if (mode == 1) Color(0x5B6CF0) else Color(0xE0457B), i, i + 1)
                }
                val m = LineBreakMeasurer(a.iterator, g.fontRenderContext)
                while (m.position < verse.length) { val l = m.nextLayout(1040f); l.draw(g, 1060f - l.advance, y + l.ascent); y += 44f * 1.7f }
                y += 20f
            }
            caption(g, "harakat ($name) — Java2D simulation, Amiri Quran; per-mark colour as W4Text.Marks", 20, 545)
            g.dispose(); ImageIO.write(im, "png", File(out, "harakat_$name.png"))
        }
    }

    @Test fun renderNotification() {
        val out = shots?.let { File(it, "notif").apply { mkdirs() } } ?: return
        val body = SessionText.body("فارسی دوازدهم درس ۱۶", "۲۱:۳۵ تا ۲۱:۵۷")
        val sys = Font(Font.SANS_SERIF, Font.BOLD, 26)   // the action buttons stay in the system font
        for ((name, dark) in listOf("light" to false, "dark" to true)) {
            val bg = if (dark) Color(0x2A2C33) else Color(0xF4F5F8); val fg = if (dark) Color(0xF1F2F6) else Color(0x1A1C22)
            val (im, g) = img(1080, 420, if (dark) Color(0x121316) else Color(0xDADCE3))
            g.color = bg; g.fill(RoundRectangle2D.Float(20f, 20f, 1040f, 340f, 56f, 56f))
            g.color = Color(0x2EAD62); g.fillOval(990, 48, 36, 36)
            g.textR("برنامه‌ریز کنکور · الان", 24f, reg, 970f, 50f, Color(fg.red, fg.green, fg.blue, 140))
            g.textR(SessionText.TITLE, 38f, bold, 1020f, 100f, fg)       // title bitmap in the app font (StaticLayout on device)
            g.textR(body, 32f, reg, 1020f, 160f, Color(fg.red, fg.green, fg.blue, 200))
            // [شروع | ۵ دقیقه بعد | توقف] from right to left — system font, coloured labels as ActionOrder sets them
            val acts = listOf("▶ شروع" to Color(0x1E8E4A), "۵ دقیقه بعد" to fg, "توقف" to Color(0xD03A3F))
            acts.forEachIndexed { i, (l, c) ->
                val cx = 1020f - 150f - i * 300f
                g.font = sys; g.color = c
                val tl = TextLayout(att(l, sys).iterator, g.fontRenderContext); tl.draw(g, cx - tl.advance / 2, 300f)
            }
            caption(g, "session start, app font ($name) — simulation; body = «${SessionText.clean(body)}»", 20, 405)
            g.dispose(); ImageIO.write(im, "png", File(out, "notif_start_$name.png"))
        }
    }

    @Test fun renderCapacitySheet() {
        val out = shots?.let { File(it, "capacity").apply { mkdirs() } } ?: return
        val stats = PlanStats(300, 0, 0, 4, 1.0, 0, plannedPerDay = 244, onePassPerDay = 433, threePassPerDay = 628, pass1Share = 0.64,
            lessonsFull = 208, lessonsTotal = 340, passShares = listOf(0.64, 0.04, 0.0, 0.0))
        val lines = listOf("برای یک دور کامل با خواندن، فیلم، تست و تحلیل حدود ۷ ساعت و ۱۳ دقیقه در روز لازم است و برای سه دور کامل حدود ۱۰ ساعت و ۲۸ دقیقه در روز؛ برنامه‌ی الان ۴ ساعت و ۴ دقیقه در روز است؛ اول دور اول همه‌ی درس‌ها چیده می‌شود.",
            "۲۴۹ درس با خواندن سریع می‌آید، حدود ۲۸۸ ساعت و ۱۱ دقیقه کمتر از خواندن کامل: تاریخ ۲ درس ۹، تاریخ ۳ - ایران و جهان معاصر درس ۲، تاریخ ۲ درس ۵، تاریخ ۲ درس ۱۱، جغرافیا ۲ درس ۴ و ۲۳۷ درس دیگر. با بالا رفتن ساعت‌ها کامل می‌شوند.",
            "اولویت‌ها چیده شد؛ زبان و ادبیات فارسی، اقتصاد، روان‌شناسی اول با تست بیشتر.")
        val s = CapacitySummary.of(stats, lines)
        val (im, g) = img(1080, 1500, Color(0x8C8E96))
        g.color = Color(0xF7F7FB); g.fill(RoundRectangle2D.Float(0f, 80f, 1080f, 1420f, 64f, 64f))
        g.color = Color(0xC4C6CE); g.fill(RoundRectangle2D.Float(500f, 104f, 80f, 10f, 10f, 10f))
        var y = 150f
        y += g.para(s.headline, 40f, bold, 1030f, y, 980f, Color(0x1B1C22)) + 30f
        s.rows.forEach { r -> g.textR(r.label, 30f, reg, 1030f, y, Color(0x62666F)); g.textR(r.value, 30f, bold, 50f + width(r.value, 30f, bold), y, Color(0x1B1C22)); y += 64f }
        y += 10f
        g.color = Color(0x5B6CF0); g.fill(RoundRectangle2D.Float(50f, y, 980f, 96f, 48f, 48f)); g.textC("افزایش ساعت روزانه", 32f, bold, 540f, y + 26f, Color.WHITE); y += 120f
        g.color = Color(0xE3E4EA); g.fill(RoundRectangle2D.Float(50f, y, 980f, 96f, 48f, 48f)); g.textC("باشه", 32f, bold, 540f, y + 26f, Color(0x1B1C22)); y += 140f
        g.textR("جزئیات", 30f, bold, 1030f, y, Color(0x5B6CF0)); y += 56f
        s.priority?.let { y += g.para(it, 28f, reg, 1030f, y, 980f, Color(0x30323A)) + 16f }
        s.groups.forEach { gr -> g.textR("${gr.subject}: ${ir.konkur.engine.Fa.digits(gr.count)} درس با خواندن سریع", 28f, reg, 1030f, y, Color(0x30323A)); y += 50f }
        if (s.otherFast > 0) { g.textR("و ${ir.konkur.engine.Fa.digits(s.otherFast)} درس دیگر", 28f, reg, 1030f, y, Color(0x62666F)); y += 50f }
        s.passes.forEach { (a, b) -> g.textR(a, 28f, reg, 1030f, y, Color(0x30323A)); g.textR(b, 28f, bold, 50f + width(b, 28f, bold), y, Color(0x30323A)); y += 48f }
        caption(g, "plan-capacity sheet from CapacitySummary.of — Java2D simulation", 20, 1485)
        g.dispose(); ImageIO.write(im, "png", File(out, "capacity_sheet.png"))
    }
}
