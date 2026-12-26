package com.example.data.memorization

import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/*
 * شکل‌های هندسی و ریاضی دورهٔ ابتدایی و متوسطهٔ اول برای «حفظ‌کردنی‌ها» (cfu-memo-paye).
 * همه خروجی [MemoSvgFigure] با زیرمجموعهٔ MiniSvg و نشانه‌های رنگ (accent/ink/muted/soft/good/bad/warn/info)
 * تا در حالت روشن و تیره درست دیده شوند. اندازه‌ها روی شکل برچسب دارند و فرمول زیر شکل نوشته می‌شود.
 */
internal object PayeShapes {

    private const val W = 340

    private fun n(v: Double) = String.format(Locale.US, "%.1f", v)
    private fun esc(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    private fun t(x: Double, y: Double, s: String, size: Int = 12, fill: String = "ink", anchor: String = "middle", bold: Boolean = false) =
        "<text x=\"${n(x)}\" y=\"${n(y)}\" font-size=\"$size\" text-anchor=\"$anchor\" fill=\"$fill\"${if (bold) " font-weight=\"bold\"" else ""}>${esc(s)}</text>"

    private fun line(x1: Double, y1: Double, x2: Double, y2: Double, stroke: String = "ink", w: Double = 2.0, dash: Boolean = false) =
        "<line x1=\"${n(x1)}\" y1=\"${n(y1)}\" x2=\"${n(x2)}\" y2=\"${n(y2)}\" stroke=\"$stroke\" stroke-width=\"${n(w)}\"${if (dash) " stroke-dasharray=\"5 4\"" else ""}/>"

    private fun poly(pts: List<Pair<Double, Double>>, fill: String = "accent", stroke: String = "accent", op: Double = 0.18) =
        "<polygon points=\"${pts.joinToString(" ") { n(it.first) + "," + n(it.second) }}\" fill=\"$fill\" fill-opacity=\"${n(op)}\" stroke=\"$stroke\" stroke-width=\"2\" stroke-linejoin=\"round\"/>"

    private fun rightMark(x: Double, y: Double, dx: Double, dy: Double) =
        "<polyline points=\"${n(x + dx)},${n(y)} ${n(x + dx)},${n(y + dy)} ${n(x)},${n(y + dy)}\" fill=\"none\" stroke=\"muted\" stroke-width=\"1.4\"/>"

    /** نوار فرمول پایین شکل. */
    private fun formulaBar(y: Double, formula: String) =
        "<rect x=\"20\" y=\"${n(y)}\" width=\"300\" height=\"30\" rx=\"10\" fill=\"accent\" fill-opacity=\"0.12\" stroke=\"accent\" stroke-width=\"1.2\"/>" +
            t(170.0, y + 20, formula, 13, "accent", bold = true)

    private fun fig(title: String, h: Int, body: String, caption: String) =
        MemoSvgFigure(title, "<svg viewBox=\"0 0 $W $h\">$body</svg>", caption)

    // ── شکل‌های دوبعدی ──

    fun rectangle(title: String, length: String, width: String, formula: String, caption: String = "", square: Boolean = false): MemoSvgFigure {
        val x = 95.0; val y = 22.0; val w = if (square) 120.0 else 160.0; val h = 120.0
        val body = "<rect x=\"${n(x)}\" y=\"${n(y)}\" width=\"${n(w)}\" height=\"${n(h)}\" fill=\"accent\" fill-opacity=\"0.16\" stroke=\"accent\" stroke-width=\"2\"/>" +
            rightMark(x, y, 12.0, 12.0) +
            t(x + w / 2, y + h + 18, length, 13, "info", bold = true) +
            t(x - 10, y + h / 2 + 4, width, 13, "good", anchor = "end", bold = true) +
            formulaBar(178.0, formula)
        return fig(title, 216, body, caption)
    }

    fun triangle(title: String, base: String, height: String, formula: String, caption: String = ""): MemoSvgFigure {
        val a = 70.0 to 150.0; val b = 270.0 to 150.0; val c = 200.0 to 30.0
        val body = poly(listOf(a, b, c)) +
            line(c.first, c.second, c.first, a.second, "warn", 1.8, dash = true) +
            rightMark(c.first, a.second - 12, 12.0, 12.0) +
            t(170.0, 170.0, base, 13, "info", bold = true) +
            t(c.first + 8, 100.0, height, 13, "warn", anchor = "start", bold = true) +
            formulaBar(186.0, formula)
        return fig(title, 224, body, caption)
    }

    fun parallelogram(title: String, base: String, height: String, formula: String, caption: String = ""): MemoSvgFigure {
        val body = poly(listOf(60.0 to 140.0, 230.0 to 140.0, 280.0 to 40.0, 110.0 to 40.0)) +
            line(110.0, 40.0, 110.0, 140.0, "warn", 1.8, dash = true) + rightMark(110.0, 128.0, 12.0, 12.0) +
            t(145.0, 160.0, base, 13, "info", bold = true) +
            t(116.0, 95.0, height, 13, "warn", anchor = "start", bold = true) +
            formulaBar(176.0, formula)
        return fig(title, 214, body, caption)
    }

    fun trapezoid(title: String, small: String, big: String, height: String, formula: String, caption: String = ""): MemoSvgFigure {
        val body = poly(listOf(50.0 to 140.0, 290.0 to 140.0, 230.0 to 40.0, 120.0 to 40.0)) +
            line(120.0, 40.0, 120.0, 140.0, "warn", 1.8, dash = true) + rightMark(120.0, 128.0, 12.0, 12.0) +
            t(175.0, 32.0, small, 13, "good", bold = true) +
            t(170.0, 160.0, big, 13, "info", bold = true) +
            t(126.0, 95.0, height, 13, "warn", anchor = "start", bold = true) +
            formulaBar(176.0, formula)
        return fig(title, 214, body, caption)
    }

    fun rhombus(title: String, d1: String, d2: String, formula: String, caption: String = ""): MemoSvgFigure {
        val body = poly(listOf(170.0 to 20.0, 270.0 to 90.0, 170.0 to 160.0, 70.0 to 90.0)) +
            line(70.0, 90.0, 270.0, 90.0, "info", 1.8, dash = true) +
            line(170.0, 20.0, 170.0, 160.0, "good", 1.8, dash = true) +
            rightMark(170.0, 78.0, 12.0, 12.0) +
            t(230.0, 84.0, d1, 12, "info", bold = true) +
            t(178.0, 135.0, d2, 12, "good", anchor = "start", bold = true) +
            formulaBar(176.0, formula)
        return fig(title, 214, body, caption)
    }

    fun circle(title: String, radius: String, formula: String, caption: String = "", diameter: Boolean = false): MemoSvgFigure {
        val cx = 170.0; val cy = 88.0; val r = 66.0
        val body = "<circle cx=\"${n(cx)}\" cy=\"${n(cy)}\" r=\"${n(r)}\" fill=\"accent\" fill-opacity=\"0.16\" stroke=\"accent\" stroke-width=\"2\"/>" +
            "<circle cx=\"${n(cx)}\" cy=\"${n(cy)}\" r=\"3\" fill=\"ink\"/>" +
            (if (diameter) line(cx - r, cy, cx + r, cy, "info", 2.0) + t(cx, cy - 8, radius, 13, "info", bold = true)
            else line(cx, cy, cx + r, cy, "info", 2.0) + t(cx + r / 2, cy - 8, radius, 13, "info", bold = true)) +
            formulaBar(170.0, formula)
        return fig(title, 208, body, caption)
    }

    fun rightTriangle(title: String, a: String, b: String, c: String, formula: String, caption: String = ""): MemoSvgFigure {
        val p = 90.0 to 150.0; val q = 260.0 to 150.0; val r = 90.0 to 40.0
        val body = poly(listOf(p, q, r)) + rightMark(90.0, 138.0, 12.0, 12.0) +
            t(175.0, 170.0, a, 13, "info", bold = true) +
            t(80.0, 100.0, b, 13, "good", anchor = "end", bold = true) +
            t(185.0, 88.0, c, 13, "bad", anchor = "start", bold = true) +
            formulaBar(184.0, formula)
        return fig(title, 222, body, caption)
    }

    /** n ضلعی منتظم با قطرهای رسم‌شده از یک رأس (برای مجموع زاویه‌ها). */
    fun polygonDiagonals(title: String, sides: Int, formula: String, caption: String = ""): MemoSvgFigure {
        val cx = 170.0; val cy = 88.0; val r = 70.0
        val pts = (0 until sides).map { i ->
            val a = -PI / 2 + 2 * PI * i / sides
            cx + r * cos(a) to cy + r * sin(a)
        }
        val sb = StringBuilder(poly(pts))
        for (i in 2 until sides - 1) sb.append(line(pts[0].first, pts[0].second, pts[i].first, pts[i].second, "warn", 1.4, dash = true))
        sb.append(t(cx, cy + 4, "${MemoFig.fa(sides - 2)} مثلث", 12, "warn", bold = true))
        sb.append(formulaBar(172.0, formula))
        return fig(title, 210, sb.toString(), caption)
    }

    // ── زاویه‌ها ──

    fun angleTypes(title: String, caption: String = ""): MemoSvgFigure {
        val sb = StringBuilder()
        val labels = listOf("تند (کمتر از ۹۰°)", "قائمه (۹۰°)", "باز (بین ۹۰° و ۱۸۰°)", "نیم‌صفحه (۱۸۰°)")
        val degs = listOf(45.0, 90.0, 130.0, 180.0)
        for (i in 0 until 4) {
            val ox = 290.0 - i * 82.0 + (if (i == 3) 10.0 else 0.0); val oy = 90.0
            val a = degs[i] * PI / 180
            sb.append(line(ox, oy, ox - 56, oy, "ink", 2.0))
            sb.append(line(ox, oy, ox - 56 * cos(a), oy - 56 * sin(a), "accent", 2.2))
            if (degs[i] == 90.0) sb.append(rightMark(ox - 12, oy - 12, 12.0, 12.0))
            sb.append(t(ox - 28, 120.0, labels[i], 10, "ink"))
        }
        return fig(title, 136, sb.toString(), caption)
    }

    fun triangleAngleSum(title: String, caption: String = ""): MemoSvgFigure {
        val body = poly(listOf(60.0 to 140.0, 280.0 to 140.0, 190.0 to 30.0)) +
            t(88.0, 132.0, "الف", 12, "info", bold = true) + t(252.0, 132.0, "ب", 12, "good", bold = true) + t(190.0, 54.0, "ج", 12, "bad", bold = true) +
            formulaBar(158.0, "الف + ب + ج = ۱۸۰°")
        return fig(title, 196, body, caption)
    }

    fun parallelLines(title: String, caption: String = ""): MemoSvgFigure {
        val body = line(30.0, 50.0, 310.0, 50.0, "ink", 2.0) + line(30.0, 130.0, 310.0, 130.0, "ink", 2.0) +
            line(110.0, 165.0, 230.0, 15.0, "accent", 2.2) +
            t(312.0, 46.0, "d₁", 11, "muted", anchor = "end") + t(312.0, 126.0, "d₂", 11, "muted", anchor = "end") +
            t(214.0, 44.0, "۱", 13, "info", bold = true) + t(164.0, 66.0, "۲", 13, "good", bold = true) +
            t(150.0, 124.0, "۳", 13, "info", bold = true) + t(102.0, 146.0, "۴", 13, "good", bold = true) +
            t(170.0, 182.0, "۱ و ۳ متناظر؛ ۲ و ۳ متبادل داخلی؛ ۱ و ۲ مکمل (۱۸۰°)", 11, "accent", bold = true)
        return fig(title, 192, body, caption)
    }

    // ── احجام (نمای سه‌بعدی ساده) ──

    fun cuboid(title: String, a: String, b: String, c: String, formula: String, caption: String = "", cube: Boolean = false): MemoSvgFigure {
        val x = 90.0; val y = 60.0; val w = if (cube) 110.0 else 150.0; val h = if (cube) 110.0 else 90.0; val d = 40.0
        val body = "<rect x=\"${n(x)}\" y=\"${n(y)}\" width=\"${n(w)}\" height=\"${n(h)}\" fill=\"accent\" fill-opacity=\"0.16\" stroke=\"accent\" stroke-width=\"2\"/>" +
            poly(listOf(x to y, x + d to y - d * 0.75, x + w + d to y - d * 0.75, x + w to y), "accent", "accent", 0.08) +
            poly(listOf(x + w to y, x + w + d to y - d * 0.75, x + w + d to y + h - d * 0.75, x + w to y + h), "accent", "accent", 0.26) +
            line(x, y + h, x + d, y + h - d * 0.75, "muted", 1.2, dash = true) +
            line(x + d, y - d * 0.75, x + d, y + h - d * 0.75, "muted", 1.2, dash = true) +
            line(x + d, y + h - d * 0.75, x + w + d, y + h - d * 0.75, "muted", 1.2, dash = true) +
            t(x + w / 2, y + h + 18, a, 12, "info", bold = true) +
            t(x - 8, y + h / 2 + 4, c, 12, "warn", anchor = "end", bold = true) +
            t(x + w + d / 2 + 8, y + h - d * 0.2 + 4, b, 12, "good", anchor = "start", bold = true) +
            formulaBar(184.0, formula)
        return fig(title, 222, body, caption)
    }

    fun cylinder(title: String, r: String, h: String, formula: String, caption: String = ""): MemoSvgFigure {
        val cx = 170.0; val top = 40.0; val bot = 140.0; val rx = 70.0; val ry = 18.0
        val body = "<rect x=\"${n(cx - rx)}\" y=\"${n(top)}\" width=\"${n(2 * rx)}\" height=\"${n(bot - top)}\" fill=\"accent\" fill-opacity=\"0.14\" stroke=\"none\"/>" +
            line(cx - rx, top, cx - rx, bot, "accent") + line(cx + rx, top, cx + rx, bot, "accent") +
            "<ellipse cx=\"${n(cx)}\" cy=\"${n(bot)}\" rx=\"${n(rx)}\" ry=\"${n(ry)}\" fill=\"accent\" fill-opacity=\"0.14\" stroke=\"accent\" stroke-width=\"2\"/>" +
            "<ellipse cx=\"${n(cx)}\" cy=\"${n(top)}\" rx=\"${n(rx)}\" ry=\"${n(ry)}\" fill=\"accent\" fill-opacity=\"0.24\" stroke=\"accent\" stroke-width=\"2\"/>" +
            line(cx, top, cx + rx, top, "info", 2.0) + t(cx + rx / 2, top - 6, r, 12, "info", bold = true) +
            t(cx + rx + 8, (top + bot) / 2 + 4, h, 12, "warn", anchor = "start", bold = true) +
            formulaBar(176.0, formula)
        return fig(title, 214, body, caption)
    }

    fun cone(title: String, r: String, h: String, formula: String, caption: String = ""): MemoSvgFigure {
        val cx = 170.0; val apex = 20.0; val bot = 140.0; val rx = 70.0; val ry = 18.0
        val body = poly(listOf(cx to apex, cx + rx to bot, cx - rx to bot), "accent", "accent", 0.14) +
            "<ellipse cx=\"${n(cx)}\" cy=\"${n(bot)}\" rx=\"${n(rx)}\" ry=\"${n(ry)}\" fill=\"accent\" fill-opacity=\"0.2\" stroke=\"accent\" stroke-width=\"2\"/>" +
            line(cx, apex, cx, bot, "warn", 1.8, dash = true) + rightMark(cx, bot - 12, 12.0, 12.0) +
            line(cx, bot, cx + rx, bot, "info", 2.0) +
            t(cx + rx / 2, bot + 30, r, 12, "info", bold = true) +
            t(cx - 8, 90.0, h, 12, "warn", anchor = "end", bold = true) +
            formulaBar(176.0, formula)
        return fig(title, 214, body, caption)
    }

    fun pyramid(title: String, base: String, h: String, formula: String, caption: String = ""): MemoSvgFigure {
        val a = 80.0 to 140.0; val b = 230.0 to 140.0; val c = 270.0 to 110.0; val d = 120.0 to 110.0; val top = 175.0 to 22.0
        val body = poly(listOf(a, b, c, d), "accent", "accent", 0.1) +
            poly(listOf(a, b, top), "accent", "accent", 0.18) + poly(listOf(b, c, top), "accent", "accent", 0.28) +
            line(top.first, top.second, 175.0, 125.0, "warn", 1.8, dash = true) +
            t(155.0, 160.0, base, 12, "info", bold = true) +
            t(181.0, 80.0, h, 12, "warn", anchor = "start", bold = true) +
            formulaBar(176.0, formula)
        return fig(title, 214, body, caption)
    }

    fun sphere(title: String, r: String, formula: String, caption: String = ""): MemoSvgFigure {
        val cx = 170.0; val cy = 88.0; val rr = 66.0
        val body = "<circle cx=\"${n(cx)}\" cy=\"${n(cy)}\" r=\"${n(rr)}\" fill=\"accent\" fill-opacity=\"0.16\" stroke=\"accent\" stroke-width=\"2\"/>" +
            "<ellipse cx=\"${n(cx)}\" cy=\"${n(cy)}\" rx=\"${n(rr)}\" ry=\"16\" fill=\"none\" stroke=\"accent\" stroke-width=\"1.2\" stroke-dasharray=\"5 4\"/>" +
            line(cx, cy, cx + rr, cy, "info", 2.0) + t(cx + rr / 2, cy - 8, r, 12, "info", bold = true) +
            formulaBar(170.0, formula)
        return fig(title, 208, body, caption)
    }

    // ── کسر و عدد ──

    /** نوارهای کسری برابر: هر ردیف یک کسر (صورت از مخرج) با خانه‌های رنگی. */
    fun fractionBars(title: String, fractions: List<Pair<Int, Int>>, caption: String = "", footer: String = ""): MemoSvgFigure {
        val sb = StringBuilder()
        val left = 80.0; val width = 240.0
        fractions.forEachIndexed { row, (num, den) ->
            val y = 14.0 + row * 34
            val cw = width / den
            for (k in 0 until den) {
                val x = left + width - (k + 1) * cw // راست‌به‌چپ
                val filled = k < num
                sb.append("<rect x=\"${n(x)}\" y=\"${n(y)}\" width=\"${n(cw)}\" height=\"24\" fill=\"${if (filled) "accent" else "surface"}\" fill-opacity=\"${if (filled) "0.55" else "1"}\" stroke=\"ink\" stroke-width=\"1\"/>")
            }
            sb.append(t(40.0, y + 17, "${MemoFig.fa(num)}/${MemoFig.fa(den)}", 13, "accent", bold = true))
        }
        var h = 14 + fractions.size * 34
        if (footer.isNotBlank()) { sb.append(formulaBar(h + 4.0, footer)); h += 40 }
        return fig(title, h + 6, sb.toString(), caption)
    }

    /** نمایش کسر روی دایره (برش‌های مساوی). */
    fun fractionPie(title: String, num: Int, den: Int, caption: String = ""): MemoSvgFigure {
        val cx = 110.0; val cy = 80.0; val r = 62.0
        val sb = StringBuilder()
        for (k in 0 until den) {
            val a1 = -PI / 2 + 2 * PI * k / den; val a2 = -PI / 2 + 2 * PI * (k + 1) / den
            val x1 = cx + r * cos(a1); val y1 = cy + r * sin(a1); val x2 = cx + r * cos(a2); val y2 = cy + r * sin(a2)
            val large = if (a2 - a1 > PI) 1 else 0
            sb.append("<path d=\"M${n(cx)} ${n(cy)} L${n(x1)} ${n(y1)} A${n(r)} ${n(r)} 0 $large 1 ${n(x2)} ${n(y2)} Z\" fill=\"${if (k < num) "accent" else "surface"}\" fill-opacity=\"${if (k < num) "0.55" else "1"}\" stroke=\"ink\" stroke-width=\"1.2\"/>")
        }
        sb.append(t(250.0, 62.0, MemoFig.fa(num), 24, "accent", bold = true))
        sb.append(line(225.0, 72.0, 275.0, 72.0, "ink", 2.0))
        sb.append(t(250.0, 98.0, MemoFig.fa(den), 24, "ink", bold = true))
        sb.append(t(300.0, 58.0, "صورت", 10, "muted", anchor = "start"))
        sb.append(t(300.0, 96.0, "مخرج", 10, "muted", anchor = "start"))
        return fig(title, 160, sb.toString(), caption)
    }

    /** جعبهٔ چند خطی فرمول/قاعده (برای اتحادها و قانون‌ها). */
    fun formulaBoard(title: String, lines: List<String>, caption: String = ""): MemoSvgFigure {
        val sb = StringBuilder()
        lines.forEachIndexed { i, s ->
            val y = 10.0 + i * 36
            sb.append("<rect x=\"14\" y=\"${n(y)}\" width=\"312\" height=\"30\" rx=\"9\" fill=\"${if (i % 2 == 0) "accent" else "info"}\" fill-opacity=\"0.10\" stroke=\"${if (i % 2 == 0) "accent" else "info"}\" stroke-width=\"1.2\"/>")
            sb.append(t(170.0, y + 20, s, 13, "ink", bold = true))
        }
        return fig(title, 16 + lines.size * 36, sb.toString(), caption)
    }

    /** مربع مساحتی اتحاد (a+b)² = a² + 2ab + b². */
    fun squareIdentity(title: String, caption: String = ""): MemoSvgFigure {
        val x = 90.0; val y = 14.0; val a = 100.0; val b = 50.0
        val body = "<rect x=\"${n(x)}\" y=\"${n(y)}\" width=\"${n(a)}\" height=\"${n(a)}\" fill=\"accent\" fill-opacity=\"0.35\" stroke=\"ink\"/>" +
            "<rect x=\"${n(x + a)}\" y=\"${n(y)}\" width=\"${n(b)}\" height=\"${n(a)}\" fill=\"info\" fill-opacity=\"0.25\" stroke=\"ink\"/>" +
            "<rect x=\"${n(x)}\" y=\"${n(y + a)}\" width=\"${n(a)}\" height=\"${n(b)}\" fill=\"info\" fill-opacity=\"0.25\" stroke=\"ink\"/>" +
            "<rect x=\"${n(x + a)}\" y=\"${n(y + a)}\" width=\"${n(b)}\" height=\"${n(b)}\" fill=\"good\" fill-opacity=\"0.35\" stroke=\"ink\"/>" +
            t(x + a / 2, y + a / 2 + 5, "a²", 15, bold = true) + t(x + a + b / 2, y + a / 2 + 5, "ab", 13) +
            t(x + a / 2, y + a + b / 2 + 5, "ab", 13) + t(x + a + b / 2, y + a + b / 2 + 5, "b²", 13, bold = true) +
            t(x - 8, y + a / 2 + 4, "a", 13, "accent", anchor = "end", bold = true) + t(x - 8, y + a + b / 2 + 4, "b", 13, "good", anchor = "end", bold = true) +
            formulaBar(176.0, "(a + b)² = a² + 2ab + b²")
        return fig(title, 214, body, caption)
    }
    // ── دایره: زاویهٔ مرکزی و محاطی ──

    fun circleAngles(title: String, caption: String = ""): MemoSvgFigure {
        val cx = 170.0; val cy = 92.0; val r = 70.0
        fun pt(deg: Double) = cx + r * cos(deg * PI / 180) to cy - r * sin(deg * PI / 180)
        val a = pt(200.0); val b = pt(340.0); val c = pt(95.0)
        val body = "<circle cx=\"${n(cx)}\" cy=\"${n(cy)}\" r=\"${n(r)}\" fill=\"accent\" fill-opacity=\"0.08\" stroke=\"accent\" stroke-width=\"2\"/>" +
            "<circle cx=\"${n(cx)}\" cy=\"${n(cy)}\" r=\"3\" fill=\"ink\"/>" +
            line(cx, cy, a.first, a.second, "info", 2.0) + line(cx, cy, b.first, b.second, "info", 2.0) +
            line(c.first, c.second, a.first, a.second, "good", 2.0) + line(c.first, c.second, b.first, b.second, "good", 2.0) +
            "<path d=\"M${n(a.first)} ${n(a.second)} A${n(r)} ${n(r)} 0 0 0 ${n(b.first)} ${n(b.second)}\" fill=\"none\" stroke=\"bad\" stroke-width=\"4\"/>" +
            t(cx, cy + 22, "مرکزی", 11, "info", bold = true) + t(c.first, c.second - 8, "محاطی", 11, "good", bold = true) +
            t(cx, cy + r + 16, "کمان روبه‌رو", 11, "bad", bold = true) +
            formulaBar(186.0, "مرکزی = کمان ؛ محاطی = نصف کمان")
        return fig(title, 224, body, caption)
    }

    fun tangent(title: String, caption: String = ""): MemoSvgFigure {
        val cx = 150.0; val cy = 80.0; val r = 55.0
        val body = "<circle cx=\"${n(cx)}\" cy=\"${n(cy)}\" r=\"${n(r)}\" fill=\"accent\" fill-opacity=\"0.10\" stroke=\"accent\" stroke-width=\"2\"/>" +
            "<circle cx=\"${n(cx)}\" cy=\"${n(cy)}\" r=\"3\" fill=\"ink\"/>" +
            line(cx, cy, cx, cy + r, "info", 2.0) + line(40.0, cy + r, 300.0, cy + r, "bad", 2.2) +
            rightMark(cx, cy + r - 12, 12.0, 12.0) +
            t(cx + 8, cy + 30, "r", 13, "info", anchor = "start", bold = true) + t(290.0, cy + r - 8, "مماس", 12, "bad", bold = true) +
            formulaBar(160.0, "شعاعِ نقطهٔ تماس ⊥ خط مماس")
        return fig(title, 198, body, caption)
    }

    fun verticalAngles(title: String, caption: String = ""): MemoSvgFigure {
        val body = line(40.0, 40.0, 300.0, 140.0, "ink", 2.0) + line(40.0, 140.0, 300.0, 40.0, "ink", 2.0) +
            t(170.0, 68.0, "۱", 14, "info", bold = true) + t(170.0, 122.0, "۱", 14, "info", bold = true) +
            t(124.0, 95.0, "۲", 14, "good", bold = true) + t(216.0, 95.0, "۲", 14, "good", bold = true) +
            formulaBar(156.0, "متقابل به رأس برابرند (۱=۱، ۲=۲)؛ مجاور روی خط صاف: ۱ + ۲ = ۱۸۰°")
        return fig(title, 194, body, caption)
    }

    fun similar(title: String, caption: String = ""): MemoSvgFigure {
        val body = poly(listOf(40.0 to 130.0, 120.0 to 130.0, 60.0 to 80.0)) +
            poly(listOf(160.0 to 150.0, 320.0 to 150.0, 200.0 to 50.0), "info", "info", 0.15) +
            t(80.0, 146.0, "a", 12, "accent", bold = true) + t(240.0, 168.0, "ka", 12, "info", bold = true) +
            formulaBar(184.0, "نسبت تشابه k ← محیط ×k ، مساحت ×k²")
        return fig(title, 222, body, caption)
    }

    fun prism(title: String, formula: String, caption: String = ""): MemoSvgFigure {
        val a = 70.0 to 150.0; val b = 170.0 to 150.0; val c = 110.0 to 90.0; val d = 70.0
        val body = poly(listOf(a, b, c), "accent", "accent", 0.3) +
            poly(listOf(a.first + 2 * d to a.second - 40, b.first + 2 * d to b.second - 40, c.first + 2 * d to c.second - 40), "accent", "accent", 0.1) +
            line(a.first, a.second, a.first + 2 * d, a.second - 40, "accent") + line(b.first, b.second, b.first + 2 * d, b.second - 40, "accent") +
            line(c.first, c.second, c.first + 2 * d, c.second - 40, "accent") +
            t(118.0, 136.0, "قاعده", 11, "ink", bold = true) + t(250.0, 140.0, "h", 13, "warn", bold = true) +
            formulaBar(170.0, formula)
        return fig(title, 208, body, caption)
    }
}

