package ir.konkur.planner.v14

import ir.konkur.planner.art.*
import org.junit.Assert.*
import org.junit.Test
import java.awt.*
import java.awt.font.LineBreakMeasurer
import java.awt.font.TextAttribute
import java.awt.font.TextLayout
import java.awt.image.BufferedImage
import java.io.File
import java.text.AttributedString
import javax.imageio.ImageIO

/**
 * v14 offline renders (Java2D + HarfBuzz shaping in the JDK) of the widget / notification text with the chosen Persian and
 * Arabic fonts and colours. The font FILE of every id comes from [TypoResolve.fileOf] (the same mapping the app's Fonts.get
 * uses), the Arabic runs of mixed text from [ArabicRuns.find] and the colours from [TypoResolve]. Not the Android renderer:
 * a simulation of the bitmap-text path with the same files and rules. PNGs go to -Dv14.shots (review/v14_shots/).
 * Also checks that two different Persian (and Arabic) fonts really draw different pixels.
 */
class V14FontRendersTest {
    private val res = listOf(File("src/main/res/font"), File("/workspace/work/kp4/app/app/src/main/res/font")).first { it.isDirectory }
    private val out = System.getProperty("v14.shots")?.let { File(it).apply { mkdirs() } }
    private val imported = File("/workspace/work/gf/raw/Harmattan-Regular.ttf")

    private fun font(id: String, size: Float): Font {
        val path = FontIds.pathOf(id) ?: File(res, TypoResolve.fileOf(id)).path
        return Font.createFont(Font.TRUETYPE_FONT, File(path)).deriveFont(size)
    }

    /** one RTL paragraph: Persian runs in [fa]/[faCol], Arabic runs ([ArabicRuns]) in [ar]/[arCol] (whole text Arabic when [verse]) */
    private fun para(g: Graphics2D, text: String, fa: Font, ar: Font, faCol: Color, arCol: Color, x: Int, y: Int, w: Int, verse: Boolean = false): Int {
        val t = ArabicRuns.strip(text)
        val s = AttributedString(t)
        s.addAttribute(TextAttribute.RUN_DIRECTION, TextAttribute.RUN_DIRECTION_RTL)
        s.addAttribute(TextAttribute.FONT, if (verse) ar else fa); s.addAttribute(TextAttribute.FOREGROUND, if (verse) arCol else faCol)
        if (!verse) for (r in ArabicRuns.find(t)) { s.addAttribute(TextAttribute.FONT, ar, r.start, r.end); s.addAttribute(TextAttribute.FOREGROUND, arCol, r.start, r.end) }
        // Android falls back per glyph to the system fonts (Minikin); Java2D does not → a glyph the chosen font lacks (Shabnam has
        // no «—») is drawn with Vazirmatn here instead of a box, as the phone would draw it with its fallback font
        val base = if (verse) ar else fa
        val fb = font("vazirmatn", base.size2D).deriveFont(base.style)
        t.forEachIndexed { i, c -> val cur = if (!verse && ArabicRuns.find(t).any { i >= it.start && i < it.end }) ar else base
            if (!cur.canDisplay(c) && fb.canDisplay(c)) s.addAttribute(TextAttribute.FONT, fb, i, i + 1) }
        val m = LineBreakMeasurer(s.iterator, g.fontRenderContext)
        var yy = y.toFloat()
        while (m.position < t.length) {
            val l: TextLayout = m.nextLayout(w.toFloat())
            yy += l.ascent
            l.draw(g, x + w - l.advance, yy)            // right aligned (RTL)
            yy += l.descent + l.leading + 4
        }
        return yy.toInt()
    }

    private data class Case(val name: String, val typo: Typo, val caption: String)

    private fun card(g: Graphics2D, t: Typo, dark: Boolean, x: Int, y: Int, w: Int, h: Int, notif: Boolean) {
        val bg = if (dark) Color(0x16171D) else Color.WHITE
        val auto = if (dark) Color(0xF2F3F8) else Color(0x15171F)
        g.color = bg; g.fillRoundRect(x, y, w, h, 24, 24)
        g.color = if (dark) Color(255, 255, 255, 26) else Color(0, 0, 0, 20); g.drawRoundRect(x, y, w, h, 24, 24)
        val faId = (if (notif) TypoResolve.notifFa(t, "vazirmatn") else TypoResolve.widgetFa(t, null, null, null, null, "vazirmatn")) ?: "vazirmatn"
        val arId = if (notif) TypoResolve.notifAr(t, null) else TypoResolve.widgetAr(t, null, null, null, null)
        val faC = (if (notif) TypoResolve.notifFaColor(t) else TypoResolve.widgetFaColor(t, null))?.let { Color(it, true) } ?: auto
        val arC = (if (notif) TypoResolve.notifArColor(t) else TypoResolve.widgetArColor(t, null))?.let { Color(it, true) } ?: faC
        var yy = y + 14
        yy = para(g, if (notif) "وقت عربی ۱۲ — درس ۳" else "جلسه‌ی بعد", font(faId, 26f).deriveFont(Font.BOLD), font(arId, 26f), faC, arC, x + 18, yy, w - 36)
        yy = para(g, "۱۷:۰۶ تا ۱۷:۴۰، ۱۲ صفحه و ۲۰ تست", font(faId, 21f), font(arId, 21f), faC, arC, x + 18, yy, w - 36)
        if (!notif) yy = para(g, "إِنَّ مَعَ الْعُسْرِ يُسْرًا", font(faId, 28f), font(arId, 30f), faC, arC, x + 18, yy + 6, w - 36, verse = true)
        para(g, if (notif) "یادت باشه: وَ قُل رَبِّ زِدنِي عِلمًا" else "ترجمه: همانا با سختی آسانی است", font(faId, 20f), font(arId, 22f), faC, arC, x + 18, yy + 4, w - 36)
    }

    private fun sheet(c: Case): BufferedImage {
        val img = BufferedImage(1080, 760, BufferedImage.TYPE_INT_RGB)
        val g = img.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.color = Color(0xE9EAF0); g.fillRect(0, 0, 1080, 760)
        g.color = Color(0x3D4452); g.font = font("vazirmatn", 22f)
        para(g, c.caption, font("vazirmatn", 22f), font("vazirmatn", 22f), Color(0x3D4452), Color(0x3D4452), 20, 12, 1040)
        para(g, "ویجت (روشن / تیره)", font("vazirmatn", 18f), font("vazirmatn", 18f), Color(0x6B7280), Color(0x6B7280), 20, 70, 1040)
        card(g, c.typo, false, 560, 100, 500, 290, false); card(g, c.typo, true, 20, 100, 520, 290, false)
        para(g, "اعلان (روشن / تیره)", font("vazirmatn", 18f), font("vazirmatn", 18f), Color(0x6B7280), Color(0x6B7280), 20, 410, 1040)
        card(g, c.typo, false, 560, 440, 500, 300, true); card(g, c.typo, true, 20, 440, 520, 300, true)
        g.dispose(); return img
    }

    @Test fun rendersShowEveryChosenFontAndColour() {
        assertTrue("imported test font present", imported.isFile)
        val imp = FontIds.ofPath(imported.absolutePath)
        val cases = listOf(
            Case("fonts_fa_vazirmatn", Typo(wFa = "vazirmatn", wAr = "amiriquran"), "فارسی: وزیرمتن، عربی: امیری قرآن (پیش‌فرض)"),
            Case("fonts_fa_shabnam", Typo(wFa = "shabnam", wAr = "amiriquran"), "فارسی: شبنم، عربی: امیری قرآن"),
            Case("fonts_fa_sahel_ar_schnew", Typo(wFa = "sahel", wAr = "gf_schnew"), "فارسی: ساحل، عربی: شهرزاد نو"),
            Case("fonts_ar_scheherazade", Typo(wFa = "vazirmatn", wAr = "scheherazade"), "فارسی: وزیرمتن، عربی: شهرزاد"),
            Case("fonts_imported_harmattan", Typo(wFa = imp, wAr = imp), "فونت افزوده: Harmattan (فارسی و عربی)"),
            Case("fonts_colors_widget_vs_notif", Typo(wFa = "estedad", wAr = "amiriquran", wFaColor = 0xFF1D4ED8.toInt(), wArColor = 0xFF0E9F6E.toInt(),
                nFa = "gf_markazi", nAr = "gf_schnew", nFaColor = 0xFFB45309.toInt(), nArColor = 0xFF7C3AED.toInt()),
                "ویجت: استعداد آبی + امیری سبز؛ اعلان: مرکزی نارنجی + شهرزاد نو بنفش (متن مخلوط)"))
        val imgs = cases.associate { c -> c.name to sheet(c) }
        out?.let { d -> imgs.forEach { (n, i) -> ImageIO.write(i, "png", File(d, "$n.png")) } }
        fun diff(a: BufferedImage, b: BufferedImage): Int { var n = 0; for (y in 100 until 390) for (x in 20 until 1060) if (a.getRGB(x, y) != b.getRGB(x, y)) n++; return n }
        assertTrue("Persian font change is visible", diff(imgs.getValue("fonts_fa_vazirmatn"), imgs.getValue("fonts_fa_shabnam")) > 2000)
        assertTrue("Arabic font change is visible", diff(imgs.getValue("fonts_fa_vazirmatn"), imgs.getValue("fonts_ar_scheherazade")) > 1000)
        assertTrue("imported font is drawn", diff(imgs.getValue("fonts_fa_vazirmatn"), imgs.getValue("fonts_imported_harmattan")) > 2000)
        val f = Font.createFont(Font.TRUETYPE_FONT, imported)
        println("imported font glyphs: Persian=${f.canDisplay('پ') && f.canDisplay('گ')} Arabic marks=${f.canDisplay('\u064E')}")
    }
}
