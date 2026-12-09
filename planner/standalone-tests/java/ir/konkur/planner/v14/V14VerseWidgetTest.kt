package ir.konkur.planner.v14

import ir.konkur.planner.data.QuoteCycle
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test
import java.awt.*
import java.awt.font.LineBreakMeasurer
import java.awt.font.TextAttribute
import java.awt.image.BufferedImage
import java.io.File
import java.text.AttributedString
import java.util.zip.GZIPInputStream
import javax.imageio.ImageIO

/**
 * v14 verse (آیه) widget «بعدی» bug. Before: the top button was the plain «refresh» (re-render, same verse), the text tap
 * sent ONE shared «quote_next.0» PendingIntent that advanced a global slot, and small sizes showed a day-stable substitute.
 * Now: per-appWidgetId walk ([QuoteCycle], stored by Quotes.nextFor under «w<id>»). This test replays taps on two widget ids
 * over the real bundled pool (short آیه entries of app/data/quotes.json.gz) and renders the widgets before / after a tap on
 * widget 7 at 2×1, 2×2, 4×2, 4×3 (Java2D simulation, not the Android renderer) → -Dv14.shots/verse_before_after.png
 */
class V14VerseWidgetTest {
    private data class Q(val id: String, val fa: String, val ar: String, val src: String)
    private val pool: List<Q> by lazy {
        val f = listOf(File("data/quotes.json.gz"), File("/workspace/work/kp4/app/app/data/quotes.json.gz")).first { it.exists() }
        val root = Json.parseToJsonElement(GZIPInputStream(f.inputStream()).bufferedReader().readText()).jsonObject
        root["items"]!!.jsonArray.map { it.jsonObject }.filter { it["type"]?.jsonPrimitive?.content == "ayah" && it["short"]?.jsonPrimitive?.booleanOrNull == true }
            .map { Q(it["id"]!!.jsonPrimitive.content, it["text_fa"]!!.jsonPrimitive.content, it["text_ar"]?.jsonPrimitive?.contentOrNull.orEmpty(), it["source"]?.jsonPrimitive?.contentOrNull.orEmpty()) }
    }

    /** the per-widget store of Quotes.nextFor: state + the entry on screen (null = the shared one) */
    private class Store { val st = HashMap<Int, QuoteCycle.State>(); val cur = HashMap<Int, Int>() }
    private var seed = 1234L
    private fun tap(s: Store, wid: Int, shared: Int): Int {
        val (i, ns) = QuoteCycle.next(pool.size, s.st[wid], s.cur[wid] ?: shared) { seed = seed * 6364136223846793005L + 1442695040888963407L; seed xor wid.toLong() }
        s.st[wid] = ns; s.cur[wid] = i; return i
    }

    @Test fun everyTapChangesThatWidgetOnly() {
        assertTrue("pool loaded (${pool.size})", pool.size >= 20)
        val s = Store(); val shared = 0
        val shown7 = ArrayList<Int>()
        repeat(pool.size - 1) { shown7 += tap(s, 7, shared) }
        assertEquals("widget 7: ${pool.size - 1} taps, no repeat", shown7.size, shown7.toSet().size)
        assertFalse("first tap left the shared verse", shown7.first() == shared)
        assertNull("widget 9 untouched", s.cur[9])
        val a = tap(s, 9, shared); val b = tap(s, 9, shared)
        assertNotEquals(a, b)
        // the next round keeps going without showing the same verse twice in a row
        var prev = shown7.last()
        repeat(pool.size * 2) { val i = tap(s, 7, shared); assertNotEquals(prev, i); prev = i }
    }

    @Test fun renderBeforeAfter() {
        val out = System.getProperty("v14.shots")?.let { File(it).apply { mkdirs() } } ?: return
        val res = listOf(File("src/main/res/font"), File("/workspace/work/kp4/app/app/src/main/res/font")).first { it.isDirectory }
        val amiri = Font.createFont(Font.TRUETYPE_FONT, File(res, "amiriquran_regular.ttf"))
        val vaz = Font.createFont(Font.TRUETYPE_FONT, File(res, "vazirmatn_regular.ttf"))
        val S = 2.5f
        val s = Store(); val shared = 0
        val before = mapOf(7 to shared, 9 to shared)
        tap(s, 7, shared)
        val after = mapOf(7 to s.cur[7]!!, 9 to (s.cur[9] ?: shared))
        assertNotEquals(before[7], after[7]); assertEquals(before[9], after[9])
        val sizes = listOf(2 to 1, 2 to 2, 4 to 2, 4 to 3)
        val im = BufferedImage((1300 * S).toInt(), (720 * S).toInt(), BufferedImage.TYPE_INT_RGB)
        val g = im.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.color = Color(0xD9DCE6); g.fillRect(0, 0, im.width, im.height)
        fun para(t: String, f: Font, px: Float, c: Color, x: Float, y: Float, w: Float, maxY: Float): Float {
            if (t.isBlank()) return y
            val a = AttributedString(t).apply { addAttribute(TextAttribute.FONT, f.deriveFont(px)); addAttribute(TextAttribute.RUN_DIRECTION, TextAttribute.RUN_DIRECTION_RTL); addAttribute(TextAttribute.FOREGROUND, c) }
            val m = LineBreakMeasurer(a.iterator, g.fontRenderContext); var yy = y
            while (m.position < t.length) { val l = m.nextLayout(w); if (yy + l.ascent + l.descent > maxY) break; yy += l.ascent; l.draw(g, x + w - l.advance, yy); yy += l.descent + l.leading + 2 * S }
            return yy
        }
        para("ویجت آیه — بالا: قبل از زدن «بعدی» روی ویجت ۷؛ پایین: بعد از آن. ویجت ۹ دست نخورده می‌ماند. (شبیه‌سازی)", vaz, 13f * S, Color(0x30323A), 16 * S, 8 * S, 1268 * S, 60 * S)
        for ((rowI, state) in listOf(before, after).withIndex()) {
            var x = im.width - 16 * S
            val y0 = (60 + rowI * 330) * S
            for (wid in listOf(7, 9)) for ((c, r) in sizes) {
                val w = (70f * c - 14f) * S * 0.62f; val h = (90f * r - 20f) * S * 0.62f
                x -= w + 10 * S
                g.color = Color.WHITE; g.fill(java.awt.geom.RoundRectangle2D.Float(x, y0 + 18 * S, w, h, 18 * S, 18 * S))
                g.font = Font(Font.SANS_SERIF, Font.PLAIN, (9 * S).toInt()); g.color = Color(0x6B7280); g.drawString("id $wid  ${c}×$r", x, y0 + 14 * S)
                val q = pool[state.getValue(wid)]
                val tiny = r == 1
                var yy = y0 + 18 * S + 6 * S
                val maxY = y0 + 18 * S + h - 6 * S
                if (!tiny) { yy = para("آیه  ⟳", vaz, 8f * S, Color(0x6B7280), x + 6 * S, yy, w - 12 * S, maxY) }
                if (!tiny && q.ar.isNotBlank()) yy = para(q.ar, amiri, 10f * S, Color(0x0E7A55), x + 6 * S, yy, w - 12 * S, maxY)
                yy = para(if (tiny && q.fa.length > 60) q.fa.take(60).substringBeforeLast(' ') + "…" else q.fa, vaz, 8.5f * S, Color(0x1B1C22), x + 6 * S, yy, w - 12 * S, maxY)
                para(q.src, vaz, 7f * S, Color(0x6B7280), x + 6 * S, yy, w - 12 * S, maxY)
            }
        }
        g.dispose(); ImageIO.write(im, "png", File(out, "verse_before_after.png"))
    }
}
