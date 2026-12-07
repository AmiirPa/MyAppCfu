package ir.konkur.planner.art

/*
 * Platform-neutral drawing surface. The same art code (widgets, notification text) draws on an Android Canvas
 * in the app and on Java2D in the preview tool, so the previews are exactly what the phone shows.
 * Pure Kotlin: no Android imports in this package except AndroidGfx.kt.
 */

enum class Align { RIGHT, CENTER, LEFT }

/** 0 = regular, 1 = medium, 2 = bold, 3 = black */
typealias Weight = Int

interface Gfx {
    val w: Float
    val h: Float
    fun roundRect(x: Float, y: Float, ww: Float, hh: Float, r: Float, color: Int)
    fun roundRectGrad(x: Float, y: Float, ww: Float, hh: Float, r: Float, c1: Int, c2: Int, diagonal: Boolean = true)
    fun roundRectStroke(x: Float, y: Float, ww: Float, hh: Float, r: Float, stroke: Float, color: Int)
    fun circle(cx: Float, cy: Float, r: Float, color: Int)
    /** stroked arc with round caps; degrees, 0 = 3 o'clock, clockwise; c2 != null → sweep gradient */
    fun arc(cx: Float, cy: Float, r: Float, stroke: Float, startDeg: Float, sweepDeg: Float, color: Int, c2: Int? = null)
    fun line(x1: Float, y1: Float, x2: Float, y2: Float, stroke: Float, color: Int)
    /** polyline / area for charts */
    fun path(xs: FloatArray, ys: FloatArray, stroke: Float, color: Int, fillTo: Float? = null, fillColor: Int = 0)
    /** advance width of a single-line text */
    fun measure(s: String, size: Float, weight: Weight): Float
    /**
     * Single line, baseline computed from [top]; never wraps. If wider than [width] it is first shrunk (down to
     * [minScale]) and only then ellipsized. Returns the font size actually used.
     */
    fun text(s: String, x: Float, top: Float, width: Float, size: Float, color: Int, weight: Weight = 0,
             align: Align = Align.RIGHT, minScale: Float = 0.62f): Float
    /** multi-line RTL paragraph (wraps at word boundaries), max [maxLines]; returns height used */
    fun paragraph(s: String, x: Float, top: Float, width: Float, size: Float, color: Int, weight: Weight = 0,
                  align: Align = Align.RIGHT, maxLines: Int = 3, lineHeight: Float = 1.45f): Float
}

object Col {
    fun a(c: Int, alpha: Float): Int = ((alpha.coerceIn(0f, 1f) * 255).toInt() shl 24) or (c and 0x00FFFFFF)
    fun mix(a: Int, b: Int, t: Float): Int {
        fun ch(c: Int, s: Int) = (c shr s) and 0xFF
        fun m(s: Int) = (ch(a, s) + (ch(b, s) - ch(a, s)) * t).toInt().coerceIn(0, 255)
        return (m(24) shl 24) or (m(16) shl 16) or (m(8) shl 8) or m(0)
    }
    fun lum(c: Int): Float = (0.2126f * ((c shr 16) and 0xFF) + 0.7152f * ((c shr 8) and 0xFF) + 0.0722f * (c and 0xFF)) / 255f
    const val WHITE = -1

    /* v6: WCAG contrast — a text colour must stay readable on the background it is really drawn on */
    private fun lin(v: Int): Double { val c = v / 255.0; return if (c <= 0.03928) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4) }
    fun relLum(c: Int): Double = 0.2126 * lin((c shr 16) and 0xFF) + 0.7152 * lin((c shr 8) and 0xFF) + 0.0722 * lin(c and 0xFF)
    fun contrast(a: Int, b: Int): Double { val la = relLum(a); val lb = relLum(b); return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05) }
    const val INK = 0xFF15171F.toInt()
    const val PAPER = 0xFFF3F4F8.toInt()
    /** [fg] if it reads on [bg] (≥ [min]:1), else the same hue darkened / lightened until it does, else ink / paper */
    fun readable(fg: Int, bg: Int, min: Double = 4.5): Int {
        val opaque = fg or (0xFF shl 24)
        if (contrast(opaque, bg) >= min) return fg
        val toward = if (relLum(bg) > 0.4) INK else PAPER
        var t = 0.15f
        while (t <= 1f) { val c = mix(opaque, toward, t); if (contrast(c, bg) >= min) return (fg and (0xFF shl 24)) or (c and 0xFFFFFF); t += 0.15f }
        return toward
    }
    /** v9: [c] darkened toward black until white text on it reaches [min]:1 (hue kept; alpha forced opaque) */
    fun fillForWhite(c: Int, min: Double = 4.6): Int {
        val o = c or (0xFF shl 24); var t = 0f; var r = o
        while (contrast(WHITE, r) < min && t < 1f) { t += 0.04f; r = mix(o, 0xFF000000.toInt(), t) }
        return r
    }
    /** v9: white or ink, whichever reads better on the opaque fill [bg] */
    fun onFill(bg: Int): Int { val b = bg or (0xFF shl 24); return if (contrast(WHITE, b) >= contrast(INK, b)) WHITE else INK }
    /** v9: [fg] drawn at alpha [a] over [under] (the colour really seen) */
    fun over(fg: Int, a: Float, under: Int): Int = mix(under or (0xFF shl 24), fg or (0xFF shl 24), a)
}
