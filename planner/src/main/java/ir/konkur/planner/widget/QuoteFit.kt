package ir.konkur.planner.widget

import ir.konkur.planner.art.Harakat
import ir.konkur.planner.data.AppPrefs
import ir.konkur.planner.data.Quotes

/** v13 row time formats (the user: the time column took 45 % and left «کار سبک ور…»): full → compact → start only */
object RowTime {
    private val ISO = Regex("[\u2066-\u2069\u200E\u200F]")
    fun parts(range: String): Pair<String, String?> {
        val r = range.replace(ISO, "").replace('\u00A0', ' ').trim()
        val i = r.indexOf("تا")
        if (i < 0) return r to null
        return r.substring(0, i).trim() to r.substring(i + 2).trim().ifBlank { null }
    }
    fun format(range: String, fmt: Int): String {
        val (a, b) = parts(range)
        if (b == null) return a
        // never «a–b» (the user 2026-12-22: a time range is always «a تا b»); 1 = the same with narrow no-break spaces
        return when (fmt) { 0 -> "\u2068$a\u2069\u00A0تا\u00A0\u2068$b\u2069"; 1 -> "\u2068$a\u2069\u202Fتا\u202F\u2068$b\u2069"; else -> a }
    }
    fun probe(fmt: Int): String = format("۲۰:۵۸ تا ۲۰:۵۸", fmt)
}

/** v13: verse widget choice — the whole verse (+ translation) or another one that fits; never a silent cut */
object QuoteFit {
    class Pick(val q: W4Snap.Q, val showAr: Boolean, val showTrans: Boolean, val arRoom: Float, val complete: Boolean, val k: Float = 1f)

    /** «رنگ اعراب»: null = off; colours kept ≥ 3:1 on the widget background */
    fun marks(a: AppPrefs, l: WLook): W4Text.Marks? {
        val mode = a.v7.harakatColor
        if (mode == "off" || mode.isBlank()) return null
        fun parse(v: String): Int? = if (v == "auto") l.accent else runCatching { java.lang.Long.parseLong(v.removePrefix("#"), 16).toInt() }.getOrNull()
        val m = parse(mode) ?: return null
        val t = a.v7.tanweenColor.takeIf { it != "off" && it.isNotBlank() }?.let { parse(it) }
        val bg = l.bg
        return W4Text.Marks(l.arColor ?: l.fg, Harakat.readableMark(m, bg), t?.let { Harakat.readableMark(it, bg) })
    }

    /** v13.1 auto-fit (the user: «۴۰٪ خالی»): the LARGEST common scale of verse + translation + source that fills the height,
     *  from 1.9× down to 0.85× (the first that fits wins = the largest), so a big widget is filled, a small one shrinks */
    val SCALES = (0..21).map { 1.9f - it * 0.05f }

    fun choose(b: W4.B, q: W4Snap.Q, room: Float, verseFam: String, verseSp: Float, transSp: Float, arOn: Boolean): Pick {
        val w = b.contentPx
        val tfV = W4Text.typeface(b.ctx, verseFam, b.l.weight, false)
        val tfT = W4Text.typeface(b.ctx, b.l.family, b.l.weight, false)
        val gap = b.dp(2f)
        fun hAr(t: String, k: Float) = W4Text.measureH(t, b.sizePx(verseSp, verseFam) * k, tfV, w, 1.25f, true) + gap
        fun hTr(t: String, k: Float) = W4Text.measureH(ir.konkur.engine.Fa.text(t), b.sizePx(transSp) * k, tfT, w, 1.12f) + gap
        fun fits(x: W4Snap.Q): Pick? {
            val ar = arOn && x.ar.isNotBlank()
            for (k in SCALES) {
                val ha = if (ar) hAr(x.ar, k) else 0f
                if (ha + hTr(x.text, k) <= room) return Pick(x, ar, true, ha, true, k)
            }
            return null
        }
        fits(q)?.let { return it }
        // 3: another entry of the same pool whose whole text fits this size (length pre-filter = the per-entry length metadata)
        runCatching {
            val a = ir.konkur.planner.data.FocusState.app(b.ctx)
            val maxChars = (room / b.dp(1f) * w / b.dp(1f) / 55f).toInt().coerceAtLeast(20)
            val pool = Quotes.pool(b.ctx, a.quoteFilter, false).filter { it.fa.length + (it.ar?.length ?: 0) <= maxChars }
            if (pool.isNotEmpty()) {
                // v14: the walk starts from the CURRENT entry (was: the day) — a tap on «بعدی» must change the substitute too
                val start = Math.floorMod(q.text.hashCode(), pool.size)
                for (i in 0 until minOf(80, pool.size)) {
                    val it2 = pool[(start + i) % pool.size]
                    fits(W4Snap.Q(it2.display, it2.ar.orEmpty(), Quotes.sourceLine(it2), it2.typeFa))?.let { return it }
                }
            }
        }
        // 4: the verse alone (translation hidden; a tap opens the full text)
        if (arOn && q.ar.isNotBlank()) for (k in SCALES) if (hAr(q.ar, k) <= room) return Pick(q, true, false, room, true, k)
        // last: shown with a visible «…» (paraFit cuts at a word boundary) and a tap to the full text
        return Pick(q, arOn && q.ar.isNotBlank(), !(arOn && q.ar.isNotBlank()), room, false)
    }

    /** v13.1 tiny cells: the current entry when short, else a short entry keyed on it (≤ 60 characters) of the pool, stable for the day; else the current one */
    fun shortest(ctx: android.content.Context, q: W4Snap.Q): String = (if (q.text.length <= 60) q.text else null) ?: runCatching {
        val a = ir.konkur.planner.data.FocusState.app(ctx)
        val pool = Quotes.pool(ctx, a.quoteFilter, false).filter { it.display.length <= 60 }
        // v14: keyed on the current entry (was: stable for the day, so a tap never changed a tiny verse widget)
        if (pool.isEmpty()) null else pool[Math.floorMod(q.text.hashCode(), pool.size)].display
    }.getOrNull() ?: if (q.text.length <= 80) q.text else q.text.take(80).substringBeforeLast(' ') + "…"
}
