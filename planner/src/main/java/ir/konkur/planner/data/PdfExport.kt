package ir.konkur.planner.data

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.text.TextUtils
import ir.konkur.engine.Fa
import ir.konkur.engine.Jalali
import ir.konkur.engine.JalaliDate
import ir.konkur.planner.art.Fonts
import ir.konkur.planner.ui.theme.subjectArgb
import java.io.File
import java.time.LocalDate

/** Today / week / month plan as one PDF each: app font, RTL tables, Persian digits. */
object PdfExport {
    private const val A4W = 595; private const val A4H = 842

    private class Pen(val ctx: Context, val family: String) {
        fun tp(size: Float, color: Int, weight: Int) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = size; this.color = color; typeface = Fonts.get(ctx, family, weight); textLocale = Fonts.FA }
        /** RTL text box; returns height */
        fun text(c: Canvas, s: String, x: Float, y: Float, w: Float, size: Float, color: Int = 0xFF15171F.toInt(), weight: Int = 0,
                 align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL, maxLines: Int = 1): Float {
            if (w <= 2 || s.isBlank()) return size * 1.3f
            val p = tp(size, color, weight)
            val l = StaticLayout.Builder.obtain(s, 0, s.length, p, w.toInt()).setAlignment(align).setTextDirection(TextDirectionHeuristics.RTL)
                .setMaxLines(maxLines).setEllipsize(TextUtils.TruncateAt.END).setIncludePad(false).build()
            c.save(); c.translate(x, y); l.draw(c); c.restore()
            return l.height.toFloat()
        }
        fun rect(c: Canvas, x: Float, y: Float, w: Float, h: Float, color: Int, r: Float = 0f) {
            c.drawRoundRect(RectF(x, y, x + w, y + h), r, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
        }
    }

    private val ACCENT = 0xFF4F5BD5.toInt()
    private val SOFT = 0xFFF1F2F8.toInt()
    private val GRID = 0xFFE1E3EC.toInt()
    private val GRAY = 0xFF6B7080.toInt()

    private fun clean(s: String) = s.replace("\u2066", "").replace("\u2069", "")

    suspend fun export(ctx: Context, repo: Repository, kind: String, anyDay: Long): File {
        val a = repo.prefs.appNow()
        Fonts.customPath = a.customFontPath
        val pen = Pen(ctx, if (a.customFontPath != null) "custom" else a.appFont)
        val doc = PdfDocument()
        when (kind) {
            "week" -> week(doc, pen, repo, anyDay - Fa.WEEK.indexOf(LocalDate.ofEpochDay(anyDay).dayOfWeek))
            "month" -> month(doc, pen, repo, anyDay)
            else -> day(doc, pen, repo, anyDay)
        }
        val dir = File(ir.konkur.planner.PlannerNs.cache(ctx), "pdf").apply { mkdirs() }
        val f = File(dir, "konkur-$kind-${JalaliDate.ofEpochDay(anyDay).toIso().replace('/', '-')}.pdf")
        f.outputStream().use { doc.writeTo(it) }
        doc.close()
        return f
    }

    private fun header(c: Canvas, pen: Pen, w: Float, title: String, sub: String) {
        pen.rect(c, 0f, 0f, w, 74f, ACCENT)
        pen.text(c, title, 28f, 16f, w - 56f, 20f, Color.WHITE, 2)
        pen.text(c, sub, 28f, 46f, w - 56f, 11f, 0xDDFFFFFF.toInt(), 0)
    }

    private suspend fun day(doc: PdfDocument, pen: Pen, repo: Repository, day: Long) {
        val blocks = repo.db.blocks().range(day, day)
        var page = doc.startPage(PdfDocument.PageInfo.Builder(A4W, A4H, 1).create())
        var c = page.canvas
        val total = blocks.sumOf { it.minutes }
        header(c, pen, A4W.toFloat(), "برنامه‌ی ${Fa.dateWithWeekday(day)}", "${Fa.digits(blocks.size)} جلسه · ${Fa.duration(total)} · ${clean(ShortText.clean(repo.engine.phaseTitle(day, repo.prefs.settingsNow())))}")
        val x0 = 28f; val w = A4W - 56f
        val cols = listOf("ساعت" to 0.20f, "درس" to 0.20f, "کار جلسه" to 0.46f, "وضعیت" to 0.14f)
        var y = 92f
        fun tableHead() {
            pen.rect(c, x0, y, w, 24f, SOFT, 6f)
            var xr = x0 + w
            cols.forEach { (t, f) -> val cw = w * f; pen.text(c, t, xr - cw + 6, y + 6, cw - 12, 10f, GRAY, 2); xr -= cw }
            y += 28f
        }
        tableHead()
        var pageN = 1
        for (b in blocks) {
            val ps = repo.portions(b)
            val tasks = ps.joinToString("\n") { "· " + ShortText.portion(it) }
            val h = (ps.size.coerceIn(1, 6) * 14f + 14f).coerceAtLeast(30f)
            if (y + h > A4H - 40) {
                doc.finishPage(page); pageN++
                page = doc.startPage(PdfDocument.PageInfo.Builder(A4W, A4H, pageN).create()); c = page.canvas; y = 40f; tableHead()
            }
            var xr = x0 + w
            val cw0 = w * cols[0].second
            pen.rect(c, xr - 4f, y + 4, 3f, h - 8, subjectArgb(b.subjectId), 2f)
            pen.text(c, clean(Fa.range(b.start, b.end)), xr - cw0 + 6, y + 6, cw0 - 14, 10.5f, weight = 2)
            pen.text(c, Fa.duration(b.minutes), xr - cw0 + 6, y + 20, cw0 - 14, 9f, GRAY)
            xr -= cw0
            val cw1 = w * cols[1].second
            pen.text(c, if (b.subjectId != null) repo.subjectTitle(b.subjectId) else ShortText.clean(b.title), xr - cw1 + 6, y + 6, cw1 - 12, 11f, weight = 2)
            xr -= cw1
            val cw2 = w * cols[2].second
            pen.text(c, tasks, xr - cw2 + 6, y + 6, cw2 - 12, 9.5f, maxLines = 6)
            xr -= cw2
            val cw3 = w * cols[3].second
            val (st, col) = when (b.status) { BlockStatus.DONE -> "کامل" to 0xFF2BB673.toInt(); BlockStatus.PARTIAL -> "ناقص" to 0xFFF2A93B.toInt(); BlockStatus.MISSED -> "نخواندم" to 0xFFE5484D.toInt(); else -> "☐" to GRAY }
            pen.text(c, st, xr - cw3 + 6, y + 6, cw3 - 12, 10f, col, 2, Layout.Alignment.ALIGN_CENTER)
            y += h
            c.drawLine(x0, y, x0 + w, y, Paint().apply { color = GRID; strokeWidth = 0.6f })
            if (b.breakAfter > 0) { pen.text(c, "استراحت ${Fa.duration(b.breakAfter)}", x0, y + 3, w, 8.5f, GRAY, 0, Layout.Alignment.ALIGN_CENTER); y += 15f }
        }
        if (blocks.isEmpty()) pen.text(c, "برای این روز جلسه‌ای نیست.", x0, y + 10, w, 12f, GRAY)
        footer(c, pen)
        doc.finishPage(page)
    }

    private fun footer(c: Canvas, pen: Pen, w: Float = A4W.toFloat(), h: Float = A4H.toFloat()) {
        pen.text(c, "برنامه‌ریز کنکور انسانی و فرهنگیان", 28f, h - 26f, w - 56f, 8.5f, GRAY, 0, Layout.Alignment.ALIGN_CENTER)
    }

    private suspend fun week(doc: PdfDocument, pen: Pen, repo: Repository, sat: Long) {
        val W = A4H; val H = A4W   // landscape
        val page = doc.startPage(PdfDocument.PageInfo.Builder(W, H, 1).create())
        val c = page.canvas
        val bs = repo.db.blocks().range(sat, sat + 6).groupBy { it.epochDay }
        header(c, pen, W.toFloat(), "برنامه‌ی هفته", "${Fa.date(sat, false)} تا ${Fa.date(sat + 6)} · ${Fa.duration(bs.values.flatten().sumOf { it.minutes })}")
        val x0 = 20f; val w = W - 40f; val top = 86f
        val cw = w / 7
        val hol = repo.engine.holidays()
        for (i in 0..6) {
            val d = sat + i
            val x = x0 + w - (i + 1) * cw
            pen.rect(c, x + 2, top, cw - 4, 34f, if (hol.containsKey(d) || i == 6) 0xFFFDECEC.toInt() else SOFT, 8f)
            pen.text(c, Fa.weekday(Fa.WEEK[i]), x + 6, top + 4, cw - 12, 10.5f, weight = 2, align = Layout.Alignment.ALIGN_CENTER)
            pen.text(c, Fa.date(d, false) + " · " + Fa.durationShort(bs[d].orEmpty().sumOf { it.minutes }), x + 6, top + 19, cw - 12, 8.5f, GRAY, align = Layout.Alignment.ALIGN_CENTER)
            var y = top + 40f
            for (b in bs[d].orEmpty()) {
                if (y > H - 50) { pen.text(c, "…", x + 6, y, cw - 12, 10f, GRAY); break }
                val bh = 44f
                pen.rect(c, x + 3, y, cw - 6, bh - 4, (subjectArgb(b.subjectId) and 0x00FFFFFF) or 0x22000000, 6f)
                pen.rect(c, x + cw - 7, y + 4, 3f, bh - 12, subjectArgb(b.subjectId), 1.5f)
                pen.text(c, clean(Fa.range(b.start, b.end)), x + 6, y + 3, cw - 16, 8.5f, GRAY, 1)
                pen.text(c, if (b.subjectId != null) repo.subjectTitle(b.subjectId) else ShortText.clean(b.title), x + 6, y + 14, cw - 16, 9.5f, weight = 2)
                pen.text(c, ShortText.block(repo.portions(b), 1), x + 6, y + 27, cw - 16, 7.5f, GRAY)
                y += bh
            }
        }
        footer(c, pen, W.toFloat(), H.toFloat())
        doc.finishPage(page)
    }

    private suspend fun month(doc: PdfDocument, pen: Pen, repo: Repository, anyDay: Long) {
        val W = A4H; val H = A4W
        val j = JalaliDate.ofEpochDay(anyDay)
        val first = JalaliDate(j.year, j.month, 1).toEpochDay()
        val len = Jalali.monthLength(j.year, j.month)
        val bs = repo.db.blocks().range(first, first + len - 1).groupBy { it.epochDay }
        val page = doc.startPage(PdfDocument.PageInfo.Builder(W, H, 1).create())
        val c = page.canvas
        header(c, pen, W.toFloat(), "برنامه‌ی ${Fa.monthYear(j.year, j.month)}", "${Fa.digits(len)} روز · ${Fa.duration(bs.values.flatten().sumOf { it.minutes })} مطالعه")
        val x0 = 20f; val w = W - 40f; var top = 84f
        val cw = w / 7
        for (i in 0..6) pen.text(c, Fa.weekday(Fa.WEEK[i]), x0 + w - (i + 1) * cw, top, cw, 9.5f, GRAY, 2, Layout.Alignment.ALIGN_CENTER)
        top += 16f
        val offset = Fa.WEEK.indexOf(LocalDate.ofEpochDay(first).dayOfWeek)
        val rows = (offset + len + 6) / 7
        val ch = (H - 40f - top) / rows
        val hol = repo.engine.holidays()
        for (dd in 0 until len) {
            val cell = offset + dd; val col = cell % 7; val row = cell / 7
            val x = x0 + w - (col + 1) * cw; val y = top + row * ch
            val d = first + dd
            val red = hol.containsKey(d) || col == 6
            pen.rect(c, x + 2, y + 2, cw - 4, ch - 4, if (red) 0xFFFDF0F0.toInt() else SOFT, 6f)
            pen.text(c, Fa.digits(dd + 1), x + 6, y + 5, cw - 12, 10.5f, if (red) 0xFFD23C46.toInt() else 0xFF15171F.toInt(), 2)
            val list = bs[d].orEmpty()
            if (list.isNotEmpty()) pen.text(c, Fa.durationShort(list.sumOf { it.minutes }), x + 6, y + 6, cw - 12, 8f, ACCENT, 1, Layout.Alignment.ALIGN_OPPOSITE)
            val subj = list.mapNotNull { it.subjectId }.distinct().joinToString("، ") { repo.subjectTitle(it) }
            pen.text(c, subj.ifBlank { hol[d]?.let { ShortText.clean(it) } ?: "" }, x + 6, y + 20, cw - 12, 7.5f, GRAY, 0, maxLines = ((ch - 24) / 10).toInt().coerceAtLeast(1))
        }
        footer(c, pen, W.toFloat(), H.toFloat())
        doc.finishPage(page)
    }
}
