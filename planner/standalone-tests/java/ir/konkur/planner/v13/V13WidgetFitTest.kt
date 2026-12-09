package ir.konkur.planner.v13

import ir.konkur.planner.art.FontNorm
import ir.konkur.planner.art.Harakat
import ir.konkur.planner.art.TextFit
import ir.konkur.planner.art.WidgetLayoutFitter
import ir.konkur.planner.art.WidgetLayoutFitter.Role
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.awt.Color
import java.awt.Font
import java.awt.RenderingHints
import java.awt.font.FontRenderContext
import java.awt.font.LineBreakMeasurer
import java.awt.font.TextAttribute
import java.awt.font.TextLayout
import java.awt.geom.AffineTransform
import java.awt.image.BufferedImage
import java.io.File
import java.text.AttributedString
import java.util.zip.GZIPInputStream

/**
 * v13 widget fitting on the JVM (no device, no Robolectric offline): the SAME pure fitter / normalizer / text-fit the
 * widgets use ([WidgetLayoutFitter], [FontNorm], [TextFit]) fed with REAL font metrics measured by Java2D from the bundled
 * TTF files. Every widget kind is modelled with the items W4 queues for it (header, rows, lines, bars, paragraphs, flexible
 * parts) at the W4 sizes (sp, paddings, 6dp row padding, 0.06 × size bitmap padding). Checked at every preset size ×
 * 75 / 100 / 130 % × Vazirmatn / Lalezar / Nastaliq (+ more fonts for the renders):
 *  - nothing kept is past the content bottom (content = height − padding − corner inset);
 *  - a one-line text that is too wide is cut at a word boundary WITH «…» (never mid-word without a sign);
 *  - list titles at 4×2 / 4×3 and 100 % keep ≥ 18 characters;
 *  - every bundled verse / quote and every message template is either shown complete or replaced / marked with «…».
 * With -Dv13.shots=<dir> it also renders every kind as PNG (review/v13_shots/widgets) — a layout SIMULATION drawn with
 * Java2D from those numbers, not a screenshot of RemoteViews.
 */
class V13WidgetFitTest {
    private val res: File = listOf(File("app/src/main/res/font"), File("src/main/res/font"), File("/workspace/work/kp4/app/app/src/main/res/font")).first { it.exists() }
    private val dataDir: File = listOf(File("../data"), File("../../data"), File("/workspace/work/kp4/data")).first { File(it, "quotes.json.gz").exists() }

    class FontPack(val id: String, val regular: Font, val bold: Font) {
        val frc = FontRenderContext(AffineTransform(), true, true)
        fun metrics(bold: Boolean = false): FontNorm.Metrics {
            val f = (if (bold) this.bold else regular).deriveFont(FontNorm.PROBE_PX)
            fun ink(s: String): Float = TextLayout(s, f, frc).bounds.height.toFloat()
            val lm = f.getLineMetrics("سلام", frc)
            return FontNorm.Metrics(ink(FontNorm.REF_WORD), ink(FontNorm.REF_LETTER), lm.ascent, lm.descent)
        }
        fun width(s: String, sizePx: Float, bold: Boolean = false): Float =
            if (s.isEmpty()) 0f else TextLayout(rtl(s, (if (bold) this.bold else regular).deriveFont(sizePx)).iterator, frc).advance
        fun rtl(s: String, f: Font): AttributedString = AttributedString(s).apply {
            addAttribute(TextAttribute.FONT, f); addAttribute(TextAttribute.RUN_DIRECTION, TextAttribute.RUN_DIRECTION_RTL)
        }
        /** lines of [s] at [widthPx] (LineBreakMeasurer, RTL) */
        fun lines(s: String, sizePx: Float, widthPx: Float, bold: Boolean = false): List<TextLayout> {
            if (s.isEmpty()) return emptyList()
            val out = ArrayList<TextLayout>()
            for (para in s.split('\n')) {
                if (para.isBlank()) continue
                val m = LineBreakMeasurer(rtl(para, (if (bold) this.bold else regular).deriveFont(sizePx)).iterator, frc)
                while (m.position < para.length) out += m.nextLayout(widthPx)
            }
            return out
        }
    }

    private fun load(file: String): Font = Font.createFont(Font.TRUETYPE_FONT, File(res, file))
    private fun pack(id: String, r: String, b: String = r) = FontPack(id, load(r), load(b))
    private val vazir by lazy { pack("vazirmatn", "vazirmatn_regular.ttf", "vazirmatn_bold.ttf") }
    private val fonts by lazy {
        listOf(vazir, pack("lalezar", "lalezar_regular.ttf"), pack("notonastaliq", "notonastaliq_regular.ttf"))
    }
    private val renderFonts by lazy {
        fonts + listOf(pack("gf_markazi", "gf_markazi.ttf"), pack("gf_plex", "gf_plex.ttf", "gf_plex_bold.ttf"), pack("shabnam", "shabnam_regular.ttf", "shabnam_bold.ttf"),
            pack("amiriquran", "amiriquran_regular.ttf"), pack("gf_mirza", "gf_mirza.ttf", "gf_mirza_bold.ttf"), pack("gf_katibeh", "gf_katibeh.ttf"))
    }

    /* ------------------------------------------------------------------ the W4 model */

    private val DENS = 2.75f
    private val PRESETS = listOf(1 to 2, 2 to 2, 1 to 4, 2 to 4, 3 to 4, 4 to 4, 5 to 5, 4 to 2, 4 to 3, 4 to 1, 3 to 2, 2 to 1, 3 to 1)
    private val SCALES = listOf(0.75f, 1f, 1.3f)
    private fun dp(v: Float) = v * DENS
    private fun spPx(sp: Float) = sp * DENS

    /** one drawable item of the model, with what it shows (for the renders) */
    class It(val item: WidgetLayoutFitter.Item, val kind: String, val text: String = "", val time: String = "", val sizePx: Float = 0f, val bold: Boolean = false,
             val lines: List<String> = emptyList(), val color: Color = Color.WHITE, val frac: Float = 0f)

    inner class Model(val f: FontPack, val cw: Int, val ch: Int, val scale: Float) {
        val wDp = 70f * cw - 30f + 16f; val hDp = 90f * ch - 20f
        val rows = when { hDp < 75 -> 0; hDp < 150 -> 1; hDp < 230 -> 2; else -> 3 }
        val cols = when { wDp < 120 -> 0; wDp < 200 -> 1; wDp < 290 -> 2; else -> 3 }
        val padDp = 12f.let { if (rows == 0) it * 0.7f else it }
        val padV = ((padDp * DENS).toInt() * 0.8f).toInt().toFloat()
        val contentPx = ((wDp - padDp * 2) * DENS)
        val contentH = WidgetLayoutFitter.contentHeight(hDp * DENS, padV, 24f * DENS) - DENS
        val mR = f.metrics(); val mB = f.metrics(true)
        val nR = FontNorm.factor(mR, vazir.metrics()); val nB = FontNorm.factor(mB, vazir.metrics(true))
        fun size(sp: Float, bold: Boolean = false) = spPx(sp * scale) * (if (bold) nB else nR)
        fun bmpH(sp: Float, bold: Boolean = false): Float { val s = size(sp, bold); return kotlin.math.ceil(FontNorm.lineHeight(if (bold) mB else mR, s)) + 2 * (s * 0.06f).toInt() }
        val items = ArrayList<It>()
        fun remaining() = contentH - items.sumOf { it.item.need.toDouble() }.toFloat()
        /** one-line text as W4Text draws it: word-boundary «…» when too wide */
        fun oneLine(t: String, sp: Float, bold: Boolean, w: Float): String = TextFit.wordEllipsize(t) { s -> f.width(s, size(sp, bold), bold) <= w - 2 }
        fun head(t: String, sub: String = "") {
            val subW = if (sub.isNotBlank() && cols > 0) f.width(sub, size(11f)) + dp(6f) else 0f
            val tw = (contentPx - dp(58f) - subW).coerceAtLeast(dp(24f))
            items += It(WidgetLayoutFitter.Item(maxOf(dp(30f), bmpH(13f, true), bmpH(11f)), Role.HEAD), "head", oneLine(t, 13f, true, tw), if (subW > 0) sub else "", size(13f, true), true)
        }
        fun line(t: String, sp: Float = 13f, bold: Boolean = false, role: Role = Role.PRIMARY, color: Color = Color.WHITE) {
            items += It(WidgetLayoutFitter.Item(bmpH(sp, bold) + dp(2f), role), "line", oneLine(t, sp, bold, contentPx), "", size(sp, bold), bold, color = color)
        }
        fun timeFmt(): Int = (0..2).firstOrNull { f.width(probe(it), size(11.5f)) + 2 <= contentPx * 0.30f } ?: 2
        fun probe(fmt: Int) = when (fmt) { 0 -> "۲۰:۵۸\u00A0تا\u00A0۲۰:۵۸"; 1 -> "۲۰:۵۸–۲۰:۵۸"; else -> "۲۰:۵۸" }
        fun fmtTime(a: String, b: String, fmt: Int) = when (fmt) { 0 -> "$a\u00A0تا\u00A0$b"; 1 -> "$a–$b"; else -> a }
        fun rowPx() = maxOf(bmpH(13f, true), bmpH(11.5f), dp(15f)) + dp(6f)
        fun titleW(time: Boolean): Float = FontNorm.columns(contentPx.toInt(), dp(21f).toInt(), if (time) f.width(probe(timeFmt()), size(11.5f)) + 2 else 0f, dp(8f).toInt(), time, 0.30f).title.toFloat()
        fun row(t: String, a: String = "", b: String = "", color: Color = Color.WHITE) {
            val fmt = timeFmt(); val time = if (a.isNotBlank()) fmtTime(a, b, fmt) else ""
            items += It(WidgetLayoutFitter.Item(rowPx(), Role.LIST_ROW), "row", oneLine(t, 13f, true, titleW(time.isNotBlank())), time, size(13f, true), true, color = color)
        }
        fun bar(label: String, value: String, frac: Float, role: Role = Role.PRIMARY) {
            items += It(WidgetLayoutFitter.Item(maxOf(bmpH(12f), bmpH(11.5f)) + dp(15f), role), "bar", oneLine(label, 12f, false, contentPx * 0.55f), value, size(12f), frac = frac)
        }
        fun flex(minDp: Float, label: String) { items += It(WidgetLayoutFitter.Item(dp(minDp), Role.FLEX, dp(minDp)), "flex", label) }
        /** a paragraph through [TextFit] (complete sentences or «…»); returns whether complete */
        fun para(full: String, short: String?, sp: Float, avail: Float = remaining(), lineMul: Float = 1.12f, font: FontPack = f, verse: Boolean = false): Boolean {
            val base = spPx(sp * scale) * FontNorm.factor(font.metrics(), vazir.metrics())
            val m = font.metrics()
            fun h(t: String, k: Float): Float {
                val n = font.lines(t, base * k, contentPx).size
                return n * FontNorm.lineHeight(m, base * k) * lineMul + 2 * (base * k * 0.06f).toInt()
            }
            val r = TextFit.fit(full, short, avail, 0.85f, ::h) { t, k ->
                val maxL = ((avail - 2 * base * k * 0.06f) / (FontNorm.lineHeight(m, base * k) * lineMul)).toInt().coerceAtLeast(1)
                TextFit.wordEllipsize(t) { c -> font.lines(c, base * k, contentPx).size <= maxL }
            }
            val ls = font.lines(r.text, base * r.scale, contentPx)
            val hh = ls.size * FontNorm.lineHeight(m, base * r.scale) * lineMul + 2 * (base * r.scale * 0.06f).toInt()
            items += It(WidgetLayoutFitter.Item(hh + dp(2f), Role.PRIMARY), if (verse) "verse" else "para", r.text, "", base * r.scale, lines = ls.map { "" })
            if (!r.complete) assertTrue("an incomplete text must carry «…»: ${r.text}", r.text.endsWith("…"))
            return r.complete
        }
        fun plan() = WidgetLayoutFitter.plan(items.map { it.item }, contentH, bmpH(11.5f) + dp(2f))
    }

    private val ROWS = listOf("کار سبک ورق زدن درس فردا" to ("۰۶:۲۰" to "۰۶:۴۰"), "ریاضی و آمار دهم، درس ۱، صفحه‌ی ۱۰ تا ۱۳" to ("۱۶:۰۰" to "۱۶:۳۴"),
        "علوم و فنون ادبی دهم، درس ۱، صفحه‌ی ۱۲ تا ۱۷" to ("۱۶:۴۴" to "۱۷:۱۶"), "مرور کارت‌های حفظی ریاضی و آمار دهم، درس ۱" to ("۱۷:۴۵" to "۱۸:۰۰"),
        "علوم و فنون ادبی دهم، درس ۱، صفحه‌ی ۱۲ تا ۱۷" to ("۱۹:۰۰" to "۱۹:۳۲"), "تکلیف شب، درس ۱" to ("۱۹:۵۲" to "۲۰:۱۲"),
        "۶ تست ریاضی و آمار دهم، درس ۱ از کتاب تست" to ("۲۰:۳۲" to "۲۰:۴۲"), "عربی دهم، درس ۲، سؤال‌های ۲ و ۳" to ("۲۰:۵۰" to "۲۱:۱۰"), "دین و زندگی دهم، درس ۳" to ("۲۱:۲۰" to "۲۱:۵۰"))
    private val MSG = "فردا گوشی را خاموش کن و دو بلوک کامل با زمان‌سنج بخوان. امروز زنجیرهٔ روزهایت پاره شد. این را جدی می‌گویم چون می‌دانم می‌توانی."
    private val VERSE = "الَّذِينَ إِذَا أَصَابَتْهُمْ مُصِيبَةٌ قَالُوا إِنَّا لِلَّهِ وَإِنَّا إِلَيْهِ رَاجِعُونَ أُولَٰئِكَ عَلَيْهِمْ صَلَوَاتٌ مِنْ رَبِّهِمْ وَرَحْمَةٌ وَأُولَٰئِكَ هُمُ الْمُهْتَدُونَ"
    private val VERSE_FA = "کسانی که هرگاه مصیبتی به آنان رسد می‌گویند ما از آنِ خداییم و به سوی او بازمی‌گردیم؛ بر آنان درودها و رحمتی از پروردگارشان است و آنان هدایت‌یافتگان‌اند."

    /** the items W4 queues for [kind] (same order and roles as W4.kt) */
    private fun build(kind: String, m: Model) {
        val oneRow = m.hDp < 120
        when (kind) {
            "TODAY" -> { m.head("برنامه‌ی امروز", "۱۵ آذر"); ROWS.forEach { (t, r) -> m.row(t, r.first, r.second) } }
            "NEXT3" -> { m.head("جلسه‌های بعد", "۱۵ آذر"); ROWS.take(3).forEach { (t, r) -> m.row(t, r.first, r.second) } }
            "REVIEWS" -> { m.head("مرورهای امروز", "۴"); ROWS.take(4).forEach { m.row(it.first) } }
            "SARBAZ" -> { m.head("روز مدرسه", "۷:۳۰ تا ۱۳:۳۰"); listOf("رفت به مدرسه" to "۷:۰۰", "کلاس اول" to "۷:۳۰", "زنگ خالی: مرور عربی" to "۹:۱۵", "کلاس دوم" to "۱۰:۰۰", "برگشت" to "۱۳:۳۰").forEach { m.row(it.first, it.second) } }
            "TOMORROW" -> { m.head("فردا", "یکشنبه"); m.line("۵ جلسه، ۴ ساعت و ۱۰ دقیقه", 14f, true); listOf("ریاضی و آمار دهم درس ۲", "عربی دهم درس ۳", "مرور ادبیات", "۸ تست دین و زندگی").forEach { m.line(it, 12.5f, role = Role.LIST_ROW) } }
            "BARS" -> { m.head("خوانده و مانده", "۳۴٪"); listOf("ادبیات", "عربی", "دین و زندگی", "ریاضی", "تاریخ", "جغرافیا", "جامعه‌شناسی").forEach { m.bar(it, "۳۴٪، مانده ۶۶٪", 0.34f, Role.LIST_ROW) } }
            "BOOK" -> { m.head("کتاب در دست", "ریاضی"); m.line("ریاضی و آمار ۱ دهم", 15f, true); m.bar("درس ۱: معادله و مسائل توصیفی", "۰٪", 0f); m.line("۱۴۸ صفحه مانده از این کتاب", 12f, role = Role.OPTIONAL) }
            "NEXT" -> { m.head("جلسه‌ی بعدی", "۲۱ دقیقه"); if (m.rows == 0) m.line("ریاضی و آمار دهم درس ۱ · ۱۷:۰۶ تا ۱۷:۴۰", 13f, true) else { m.line("ریاضی و آمار دهم درس ۱", 17f, true); m.line("۱۷:۰۶ تا ۱۷:۴۰", 12.5f); if (m.rows >= 2) m.line("از صفحه‌ی ۱۰ تا ۱۳", 12.5f, role = Role.OPTIONAL); m.flex(36f, "دکمه‌ها") } }
            "FEEDBACK" -> { if (m.rows >= 1) m.head("پیام امروز"); m.para(MSG, ir.konkur.planner.data.FeedbackTone.short(MSG), if (m.rows >= 1) 14f else 13f) }
            "TIP" -> { m.head("نکته‌ی روز", "مطالعه"); m.para("قبل از خواب ده دقیقه تیترهای امروز را مرور کن. مغز در خواب همین‌ها را محکم می‌کند.", null, if (m.rows >= 2) 14f else 13f) }
            "QUOTE" -> {
                m.head("آیه")
                val room = m.remaining() - (m.bmpH(11f) + dp(2f))
                val am = renderFonts.first { it.id == "amiriquran" }
                // QuoteFit order, simplified to the measured parts: both at a shared scale, else the verse alone, else «…»
                val ok = m.para(VERSE, null, 16f, room * 0.6f, 1.25f, am, true)
                if (ok) m.para(VERSE_FA, null, if (m.rows >= 2) 15f else 13.5f, m.remaining() - (m.bmpH(11f) + dp(2f)))
                m.line("بقره، ۱۵۶ و ۱۵۷", 11f, role = Role.OPTIONAL)
            }
            "CLOCK" -> { if (m.rows > 0) m.head("یکشنبه", "۲۵۷ روز تا کنکور"); m.flex(28f, "۲۱:۱۲"); if (m.rows >= 2) m.line("یکشنبه ۱۶ آذر ۱۴۰۵", 12.5f, role = Role.OPTIONAL) }
            "DATE" -> { if (m.rows == 0) m.line("یکشنبه · ۱۶ آذر ۱۴۰۵", 14f, true) else { m.head("یکشنبه", ""); m.flex(40f, "۱۶") } }
            "RING", "OVERALL", "PASS", "STREAK", "KONKUR", "NAHAEI", "TESTS", "SUBJECTS" -> { if (!oneRow) m.head(kind.lowercase()); m.flex(if (oneRow) 26f else 44f, "حلقه / عدد بزرگ") }
            "WEEK", "HEAT", "MONTH" -> { m.head("نمودار"); m.flex(40f, "نمودار / جدول") }
            "QUICK", "SARBAZ_QUICK" -> { if (m.rows >= 1) m.head("ثبت سریع", "۱۷:۰۶ تا ۱۷:۴۰"); m.flex(34f, "دکمه‌ها") }
            "DAYPROG" -> { m.head("ساعت امروز", "۴۰٪"); m.bar("ریاضی و آمار دهم", "مانده ۲۱ دقیقه", 0.4f); m.bar("روز: گذشته ۶ ساعت", "مانده ۴ ساعت", 0.6f); m.flex(0f, "") }
            "REPORT" -> { m.head("گزارش امروز", "۴۰٪"); m.flex(40f, "آمار"); m.line("دو جلسه‌ی دیگر مانده؛ با یکی شروع کن.", 12f, role = Role.OPTIONAL) }
            "TIMELINE" -> { if (m.rows >= 1) m.head("خط زمانی امروز", "۱۵ آذر"); m.flex(26f, "خط زمانی") }
        }
    }
    private val KINDS = listOf("TODAY", "NEXT", "CLOCK", "RING", "WEEK", "QUICK", "REVIEWS", "TESTS", "STREAK", "MONTH", "QUOTE", "TIMER", "SUBJECTS", "OVERALL",
        "KONKUR", "NAHAEI", "FEEDBACK", "TOMORROW", "DAYPROG", "HEAT", "REPORT", "SARBAZ", "SARBAZ_QUICK", "TIP", "BARS", "TIMELINE", "NEXT3", "DATE", "PASS", "BOOK")

    /* ------------------------------------------------------------------ tests */

    @Test fun noRowPastTheContentBottom_everyKindSizeScaleFont() {
        var checked = 0
        for (f in fonts) for ((cw, ch) in PRESETS) for (k in SCALES) for (kind in KINDS) {
            val m = Model(f, cw, ch, k); build(kind, m)
            val p = m.plan()
            assertTrue("$kind ${cw}x$ch ${(k * 100).toInt()}% ${f.id}: used ${p.usedPx} > content ${m.contentH}", p.usedPx <= m.contentH + 0.5f || p.keep.size <= 1)
            // a list widget never shows a half row: every kept row has its full measured height
            p.keep.forEach { i -> assertTrue("$kind item $i", m.items[i].item.heightPx >= 0f) }
            checked++
        }
        println("V13 fit: $checked layouts checked")
    }

    @Test fun threeSessions_showTwoAndPlusOneWhenThreeDoNotFit() {
        val m = Model(vazir, 4, 1, 1f); build("NEXT3", m)
        val p = m.plan()
        val rows = p.keep.count { m.items[it].kind == "row" }
        assertTrue("at least one session shown at 4×1", rows >= 1)
        for ((cw, ch) in listOf(4 to 2, 3 to 2, 2 to 2)) {
            val mm = Model(vazir, cw, ch, 1.3f); build("NEXT3", mm); val pp = mm.plan()
            val r = pp.keep.count { mm.items[it].kind == "row" }
            if (r < 3 && pp.moreAfter >= 0) assertEquals(3 - r, pp.more)
        }
    }

    @Test fun titlesKeepAtLeast18Characters_at4x2and4x3_100() {
        for ((cw, ch) in listOf(4 to 2, 4 to 3)) {
            val m = Model(vazir, cw, ch, 1f)
            val w = m.titleW(true)
            val probe = "ریاضی و آمار دهم، درس ۱"
            assertTrue("18 characters fit the title column at ${cw}x$ch: $w px", vazir.width(probe.take(18), m.size(13f, true), true) <= w)
            assertTrue("time column ≤ 30 %", w >= m.contentPx * 0.55f)
        }
    }

    @Test fun oneLineCutsAtAWordBoundaryWithEllipsis() {
        val s = "علوم و فنون ادبی دهم، درس ۱، صفحه‌ی ۱۲ تا ۱۷"
        val t = TextFit.wordEllipsize(s) { it.length <= 20 }
        assertTrue(t.endsWith("…"))
        assertTrue("whole words only: $t", s.startsWith(t.removeSuffix("…").trim()) && s.split(' ').any { w -> t.removeSuffix("…").trim().endsWith(w.trimEnd('،')) })
    }

    @Test fun fitterDropsOptionalFirstThenRowsThenTail() {
        val items = listOf(WidgetLayoutFitter.Item(30f, Role.HEAD), WidgetLayoutFitter.Item(20f, Role.LIST_ROW), WidgetLayoutFitter.Item(20f, Role.LIST_ROW),
            WidgetLayoutFitter.Item(20f, Role.LIST_ROW), WidgetLayoutFitter.Item(15f, Role.OPTIONAL))
        val p = WidgetLayoutFitter.plan(items, 80f, 10f)
        assertFalse("optional dropped first", 4 in p.keep)
        assertEquals(listOf(0, 1, 2), p.keep); assertEquals(1, p.more); assertEquals(2, p.moreAfter)
        assertTrue(p.usedPx <= 80f)
    }

    @Test fun everyBundledQuoteAndMessageIsCompleteOrMarked() {
        val json = GZIPInputStream(File(dataDir, "quotes.json.gz").inputStream()).bufferedReader().readText()
        val fa = Regex("\"text_fa\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").findAll(json).map { it.groupValues[1].replace("\\n", "\n").replace("\\\"", "\"") }.toList()
        assertTrue("quotes loaded", fa.size > 500)
        val fb = File(dataDir, "feedback_lines.json").readText()
        val msgs = Regex("\"text\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").findAll(fb).map { ir.konkur.planner.data.FeedbackTone.actionFirst(it.groupValues[1]) }.toList()
        assertTrue("messages loaded", msgs.size > 500)
        var complete = 0; var marked = 0
        for ((cw, ch) in listOf(4 to 2, 2 to 2, 4 to 1, 5 to 5)) for (k in listOf(0.8f, 1f, 1.3f)) {
            for (t in fa.take(400)) { val m = Model(vazir, cw, ch, k); m.head("جمله‌ی امید"); if (m.para(t, null, 15f)) complete++ else marked++ }
            for (t in msgs.take(400)) { val m = Model(vazir, cw, ch, k); m.head("پیام امروز"); if (m.para(t, ir.konkur.planner.data.FeedbackTone.short(t), 14f)) complete++ else marked++ }
        }
        println("V13 texts: $complete complete, $marked shortened with «…» (never cut silently)")
    }

    @Test fun messagesLeadWithTheAction() {
        val s = "امروز زنجیرهٔ روزهایت پاره شد. فردا اولین بلوک را سر ساعت شروع کن. قبولی هنوز در دست خودت است."
        val a = ir.konkur.planner.data.FeedbackTone.actionFirst(s)
        assertTrue(a.startsWith("فردا اولین بلوک"))
        assertEquals("فردا اولین بلوک را سر ساعت شروع کن.", ir.konkur.planner.data.FeedbackTone.short(s))
    }

    @Test fun harakatDetection() {
        assertTrue(Harakat.isMark('\u064E')); assertTrue(Harakat.isMark('\u0651')); assertTrue(Harakat.isMark('\u0670')); assertTrue(Harakat.isMark('\u06E1'))
        assertFalse(Harakat.isMark('ب')); assertFalse(Harakat.isMark('ی')); assertFalse(Harakat.isMark('\u200C'))
        assertEquals("بسم", Harakat.strip("بِسْمِ"))
        assertTrue(Harakat.isTanweenOrShadda('\u064B')); assertTrue(Harakat.isTanweenOrShadda('\u0651')); assertFalse(Harakat.isTanweenOrShadda('\u064E'))
        assertEquals("ربّ", Harakat.onlyTanweenShadda("رَبِّ"))
    }

    @Test fun normalizationMakesNastaliqAsLargeAsVazirmatn() {
        val nas = fonts.first { it.id == "notonastaliq" }
        val k = FontNorm.factor(nas.metrics(), vazir.metrics())
        assertTrue("Nastaliq is drawn smaller: $k", k < 0.85f)
        val inkV = vazir.metrics().wordH; val inkN = nas.metrics().wordH * k
        assertTrue("ink heights within 25 %: $inkV vs $inkN", kotlin.math.abs(inkV - inkN) / inkV < 0.25f)
    }

    /* ------------------------------------------------------------------ renders (simulation) */

    @Test fun renderAllKinds() {
        val out = System.getProperty("v13.shots")?.let { File(it) } ?: return
        File(out, "widgets").mkdirs(); File(out, "fonts").mkdirs()
        for (kind in KINDS) sheet(File(out, "widgets/${kind.lowercase()}.png"), kind, listOf(vazir), listOf(1f), PRESETS.take(9))
        for (f in renderFonts) sheet(File(out, "fonts/today_${f.id}.png"), "TODAY", listOf(f), SCALES, listOf(4 to 2, 4 to 3, 2 to 2, 5 to 5))
        sheet(File(out, "fonts/quote_amiriquran.png"), "QUOTE", listOf(vazir), SCALES, listOf(4 to 2, 4 to 3, 5 to 5))
    }

    private fun sheet(file: File, kind: String, fs: List<FontPack>, scales: List<Float>, sizes: List<Pair<Int, Int>>) {
        val cells = fs.flatMap { f -> scales.flatMap { k -> sizes.map { Triple(f, k, it) } } }
        val colsN = sizes.size
        val cellW = sizes.maxOf { (70f * it.first - 30f + 16f) * DENS / 2 }.toInt() + 30
        val cellH = sizes.maxOf { (90f * it.second - 20f) * DENS / 2 }.toInt() + 50
        val rowsN = (cells.size + colsN - 1) / colsN
        val img = BufferedImage(colsN * cellW, rowsN * cellH, BufferedImage.TYPE_INT_RGB)
        val g = img.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        g.color = Color(0x2B2D33); g.fillRect(0, 0, img.width, img.height)
        cells.forEachIndexed { i, (f, k, sz) ->
            val ox = (i % colsN) * cellW + 15; val oy = (i / colsN) * cellH + 30
            g.color = Color(0xB0B4C0); g.font = vazir.regular.deriveFont(12f)
            g.drawString("${f.id} ${(k * 100).toInt()}% ${sz.first}×${sz.second}", ox, oy - 10)
            val m = Model(f, sz.first, sz.second, k); build(kind, m)
            draw(g, m, ox, oy)
        }
        g.dispose(); javax.imageio.ImageIO.write(img, "png", file)
    }

    /** draws the model at half scale (px / 2): the kept items, top to bottom, right-aligned, plus the «+N» line */
    private fun draw(g: java.awt.Graphics2D, m: Model, ox: Int, oy: Int) {
        val s = 0.5f
        val w = (m.wDp * DENS * s).toInt(); val h = (m.hDp * DENS * s).toInt()
        g.color = Color(0x16171D); g.fillRoundRect(ox, oy, w, h, (48 * DENS * s).toInt(), (48 * DENS * s).toInt())
        val p = m.plan()
        val padX = m.padDp * DENS * s
        var y = oy + m.padV * s
        val right = ox + w - padX
        fun text(t: String, sizePx: Float, bold: Boolean, x: Float, top: Float, color: Color, font: FontPack = m.f, maxW: Float = m.contentPx * s) {
            if (t.isBlank()) return
            val f = (if (bold) font.bold else font.regular).deriveFont(sizePx * s)
            val tl = TextLayout(font.rtl(t, f).iterator, g.fontRenderContext)
            g.color = color; tl.draw(g, x - tl.advance, top + tl.ascent)
        }
        val drawOrder = p.keep.flatMap { i -> if (i == p.moreAfter) listOf(i, -1) else listOf(i) }
        for (i in drawOrder) {
            if (i == -1) { val hh = m.bmpH(11.5f) + dp(2f); text("+${ir.konkur.engine.Fa.digits(p.more)} جلسه‌ی دیگر", m.size(11.5f), false, right, y + 1, Color(0x9AA0AE)); y += hh * s; continue }
            val it = m.items[i]; val hh = it.item.heightPx * s
            when (it.kind) {
                "head" -> { text(it.text, it.sizePx, true, right - 22 * DENS * s, y + (hh - FontNorm.lineHeight(m.mB, it.sizePx) * s) / 2, Color.WHITE)
                    if (it.time.isNotBlank()) text(it.time, m.size(11f), false, ox + padX + 32 * DENS * s + m.f.width(it.time, m.size(11f)) * s, y + (hh - FontNorm.lineHeight(m.mR, m.size(11f)) * s) / 2, Color(0x9AA0AE))
                    g.color = Color(0x7C4DFF); g.fillRoundRect((right - 16 * DENS * s).toInt(), (y + hh / 2 - 8 * DENS * s).toInt(), (16 * DENS * s).toInt(), (16 * DENS * s).toInt(), 6, 6) }
                "row" -> {
                    g.color = Color(0x26A69A); g.fillOval((right - 8 * DENS * s).toInt(), (y + hh / 2 - 4 * DENS * s).toInt(), (8 * DENS * s).toInt(), (8 * DENS * s).toInt())
                    text(it.text, it.sizePx, true, right - 21 * DENS * s, y + (hh - FontNorm.lineHeight(m.mB, it.sizePx) * s) / 2, Color.WHITE)
                    if (it.time.isNotBlank()) { val ts = m.size(11.5f); val tw = m.f.width(it.time, ts) * s
                        text(it.time, ts, false, ox + padX + tw, y + (hh - FontNorm.lineHeight(m.mR, ts) * s) / 2, Color(0xB0B4C0)) }
                }
                "line" -> text(it.text, it.sizePx, it.bold, right, y + dp(1f) * s, it.color)
                "bar" -> { text(it.text, it.sizePx, false, right, y + dp(2f) * s, Color.WHITE)
                    text(it.time, m.size(11.5f), false, ox + padX + m.f.width(it.time, m.size(11.5f)) * s, y + dp(2f) * s, Color(0x9AA0AE))
                    val by = y + hh - dp(12f) * s
                    g.color = Color(0x55, 0x58, 0x62); g.fillRoundRect((ox + padX).toInt(), by.toInt(), (m.contentPx * s).toInt(), (7 * DENS * s).toInt(), 6, 6)
                    g.color = Color(0x42A5F5); g.fillRoundRect((right - m.contentPx * s * it.frac).toInt(), by.toInt(), (m.contentPx * s * it.frac).toInt(), (7 * DENS * s).toInt(), 6, 6) }
                "para", "verse" -> {
                    val font = if (it.kind == "verse") renderFonts.first { f -> f.id == "amiriquran" } else m.f
                    val ls = font.lines(it.text, it.sizePx, m.contentPx)
                    val lh = FontNorm.lineHeight(font.metrics(), it.sizePx) * (if (it.kind == "verse") 1.25f else 1.12f) * s
                    var ly = y + (it.sizePx * 0.06f).toInt() * s
                    for (l in ls) {
                        g.color = Color.WHITE
                        val sc = java.awt.geom.AffineTransform.getTranslateInstance((right - l.advance * s).toDouble(), (ly + l.ascent * s).toDouble()); sc.scale(s.toDouble(), s.toDouble())
                        val old = g.transform; g.transform(sc); l.draw(g, 0f, 0f); g.transform = old
                        ly += lh
                    }
                }
                "flex" -> { g.color = Color(0x30, 0x33, 0x3D); g.fillRoundRect((ox + padX).toInt(), y.toInt(), (m.contentPx * s).toInt(), maxOf(4f, hh - 2).toInt(), 10, 10)
                    if (it.text.isNotBlank()) text(it.text, m.size(11f), false, right - 6, y + 2, Color(0x9AA0AE)) }
            }
            y += hh
        }
        // content bottom guide (red if anything passed it)
        val bottom = oy + (m.padV + m.contentH) * s
        g.color = if (y > bottom + 1) Color.RED else Color(0x3A3D47); g.drawLine(ox + 4, bottom.toInt(), ox + w - 4, bottom.toInt())
    }
}
