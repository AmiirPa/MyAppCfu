package ir.konkur.planner.art

/** Text lines and buttons of the custom notifications, drawn with the app font (sizes in dp). */
object NotifArt {
    const val TITLE = 15.5f
    const val BODY = 13.5f
    const val BTN = 13.5f
    fun lineHeight(size: Float) = size * 1.5f
    const val BTN_H = 38f

    fun drawLine(g: Gfx, text: String, size: Float, weight: Int, color: Int, align: Align) {
        g.text(text, 0f, (g.h - size * 1.25f) / 2, g.w, size, color, weight, align, 0.6f)
    }

    /** filled pill with a label; [bg] alpha decides tonal vs solid */
    fun drawPill(g: Gfx, label: String, bg: Int, fg: Int, size: Float, dp: Float) {
        g.roundRect(1f, 1f, g.w - 2, g.h - 2, (g.h - 2) / 2, bg)
        g.text(label, 6 * dp, (g.h - size * 1.25f) / 2, g.w - 12 * dp, size, fg, 2, Align.CENTER, 0.6f)
    }

    /** Mock of the shade card (settings live preview + preview tool): header, title, body lines, buttons. */
    fun drawMock(g: Gfx, dp: Float, dark: Boolean, k: Look, textColor: Int?, title: String, body: String,
                 buttons: List<Pair<String, Int>>, timer: String?, accent: Int) {
        val W = g.w; val H = g.h
        val bg = if (dark) 0xFF2A2C33.toInt() else 0xFFF4F5F8.toInt()
        val fg = textColor ?: if (dark) 0xFFF1F2F6.toInt() else 0xFF1A1C22.toInt()
        val fg2 = Col.a(fg, 0.68f)
        g.roundRect(0f, 0f, W, H, 24 * dp, bg)
        g.circle(W - 28 * dp, 24 * dp, 10 * dp, accent)
        g.text("برنامه‌ریز کنکور · الان", 18 * dp, 16 * dp, W - 64 * dp, 11 * dp, Col.a(fg, 0.55f), 1, Align.RIGHT)
        val x = 18 * dp; val cw = W - 36 * dp
        var y = 42 * dp
        val s = k.scale
        g.text(title, x + (if (timer != null) 66 * dp else 0f), y, cw - (if (timer != null) 66 * dp else 0f), TITLE * dp * s, fg, 2, k.align)
        if (timer != null) g.text(timer, x, y, 62 * dp, TITLE * dp, accent, 2, Align.LEFT)
        y += lineHeight(TITLE) * dp * s
        for (l in body.split('\n').take(3)) { g.text(l, x, y, cw, BODY * dp * s, fg2, 0, k.align); y += lineHeight(BODY) * dp * s }
        if (buttons.isNotEmpty()) {
            y += 6 * dp
            val gap = 8 * dp; val bw = (cw - gap * (buttons.size - 1)) / buttons.size
            buttons.forEachIndexed { i, (l, c) ->
                val bx = W - x - (i + 1) * bw - i * gap
                // v9: the fill is darkened until white reads ≥ 4.6:1 (was white on #E5484D 3.9:1, on #F2A93B 2.0:1)
                val fill = Col.fillForWhite(c)
                g.roundRect(bx, y, bw, BTN_H * dp, BTN_H * dp / 2, fill)
                g.text(l, bx + 4 * dp, y + (BTN_H * dp - BTN * dp * 1.25f) / 2, bw - 8 * dp, BTN * dp, Col.onFill(fill), 2, Align.CENTER)
            }
        }
    }

    fun mockHeight(body: String, buttons: Boolean, scale: Float = 1f): Float =
        42f + lineHeight(TITLE) * scale + lineHeight(BODY) * scale * body.split('\n').take(3).size + (if (buttons) 6f + BTN_H else 0f) + 16f
}
