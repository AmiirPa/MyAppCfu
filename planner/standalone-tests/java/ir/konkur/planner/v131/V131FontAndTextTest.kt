package ir.konkur.planner.v131

import ir.konkur.planner.art.ArtStyle
import ir.konkur.planner.art.FontIds
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test
import java.awt.Color
import java.awt.Font
import java.awt.RenderingHints
import java.awt.font.TextAttribute
import java.awt.font.TextLayout
import java.awt.geom.RoundRectangle2D
import java.awt.image.BufferedImage
import java.io.File
import java.text.AttributedString

/**
 * v13.1 (the user: the first letter of «استراحت», «شیشه‌ی آرام», «ناقوس نرم»… cut in the sound cards; the verse widget's font could
 * not be changed). Root cause of the cut: `Modifier.tap` = clip(16dp rounded) + clickable around a Column whose right-aligned
 * title / subtitle touch the top-right / bottom-right corners. This test renders the strings in EVERY bundled font inside such a
 * box: with the old corner clip ink is lost (the bug), with the content unclipped (v13.1) none is.
 */
class V131FontAndTextTest {
    private val app = File("/workspace/work/kp4/app/app/src/main")
    private val words = listOf("استراحت", "شیشه‌ی آرام", "ناقوس نرم", "ماریمبای بالارونده", "دو نت کوتاه", "یادآوری‌ها", "پایان روز", "شروع جلسه")
    private val D = 2.625f

    private fun ink(img: BufferedImage): Int { var n = 0; for (y in 0 until img.height) for (x in 0 until img.width) if ((img.getRGB(x, y) ushr 24) > 40) n++; return n }

    /** a 2-line card cell: title (titleSmall 14sp) + subtitle (bodySmall 12sp), right-aligned, touching the cell edges */
    private fun cell(f: Font, title: String, sub: String, clip: Boolean): Int {
        val w = (200 * D).toInt(); val h = (44 * D).toInt()
        val img = BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB)
        val g = img.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        if (clip) g.clip = RoundRectangle2D.Float(0f, 0f, w.toFloat(), h.toFloat(), 32 * D, 32 * D)
        g.color = Color.WHITE
        var y = 0f
        for ((t, sp) in listOf(title to 14f, sub to 12f)) {
            val a = AttributedString(t).apply { addAttribute(TextAttribute.FONT, f.deriveFont(sp * D)); addAttribute(TextAttribute.RUN_DIRECTION, TextAttribute.RUN_DIRECTION_RTL) }
            val tl = TextLayout(a.iterator, g.fontRenderContext)
            tl.draw(g, w - tl.advance, y + tl.ascent); y += tl.ascent + tl.descent
        }
        g.dispose(); return ink(img)
    }

    @Test fun soundCardTitlesKeepTheirFirstLetterInEveryFont() {
        val fonts = File(app, "res/font").listFiles { f -> f.extension == "ttf" }!!.sorted()
        assertTrue(fonts.size >= 20)
        var oldLost = 0; val report = StringBuilder()
        for (ff in fonts) {
            val f = runCatching { Font.createFont(Font.TRUETYPE_FONT, ff) }.getOrNull() ?: continue
            for (i in words.indices step 2) {
                val full = cell(f, words[i], words[i + 1], false); val clipped = cell(f, words[i], words[i + 1], true)
                if (clipped < full) { oldLost++; report.append("${ff.nameWithoutExtension}: «${words[i]}» lost ${full - clipped}px with the v13 corner clip\n") }
            }
        }
        println(report.lines().take(6).joinToString("\n"))
        assertTrue("the v13 clip reproduces the bug in some font (sanity of this test)", oldLost > 0)
        // v13.1: tap() no longer clips the content — only its press highlight is shaped
        val comp = File(app, "java/ir/konkur/planner/ui/components/Components.kt").readText()
        val tap = comp.substring(comp.indexOf("fun Modifier.tap("), comp.indexOf("class ShapedPress"))
        assertFalse("tap() must not clip its content", tap.contains(".clip("))
    }

    @Test fun perWidgetVerseAndTranslationFontsPersistAndApply() {
        val path = "/data/user/0/ir.konkur.planner/files/fonts/custom_1.ttf"
        val st = ArtStyle(verseFont = FontIds.ofPath(path), transFont = "gf_lateef")
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = false }
        val back = json.decodeFromString(ArtStyle.serializer(), json.encodeToString(ArtStyle.serializer(), st))
        assertEquals("persisted", st, back)
        assertEquals(path, FontIds.pathOf(back.verseFont!!))
        val eff = ArtStyle(fontScale = 1.2f).over(ArtStyle(verseFont = "amiriquran", transFont = "gf_lateef"))
        assertEquals("inherited from the kind level", "amiriquran", eff.verseFont)
        assertEquals("the instance wins", FontIds.ofPath(path), st.over(ArtStyle(verseFont = "amiriquran")).verseFont)
        // the renderer path (Android classes — checked at source level; the JVM has no android.graphics.Typeface)
        val w4 = File(app, "java/ir/konkur/planner/widget/W4.kt").readText()
        assertTrue(w4.contains("val verseFam = l.verseFont ?: "))
        assertTrue(w4.contains("click = next, family = l.transFont"))
        assertTrue("a widget font is drawn as a bitmap even with the phone font globally", w4.contains("st.verseFont != null || st.transFont != null) && W4Text.supported()"))
        val gfx = File(app, "java/ir/konkur/planner/art/AndroidGfx.kt").readText()
        assertTrue("file fonts load with Typeface.createFromFile", gfx.contains("Typeface.createFromFile(p)") && gfx.contains("pathOf(family)?.let"))
        val ed = File(app, "java/ir/konkur/planner/ui/screens/StyleScreens.kt").readText()
        for (s in listOf("\"فونت آیه\"", "فونت ترجمه", "\"افزودن فونت\"", "OpenMultipleDocuments", "تغییر نام", "VERSE_FONTS")) assertTrue(s, ed.contains(s))
    }
}
