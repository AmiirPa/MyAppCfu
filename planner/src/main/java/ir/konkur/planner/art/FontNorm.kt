package ir.konkur.planner.art

import kotlin.math.floor
import kotlin.math.sqrt

/**
 * v13 (the user 2026-12-06 «سایز هماهنگ نیست با متن», Nastaliq widget preview): fonts with the same sp look very different
 * (Noto Nastaliq ink ≈ 1.45× Vazirmatn, its ascent ≈ 1.9×). Every bitmap / text renderer (widgets, notifications, the
 * verse, font chips) now
 *  1. measures the font's REAL metrics once — ink height of «سلام» and of «ب», ascent and descent ([Metrics], at 100 px);
 *  2. scales the requested size by [factor] so the visible Persian glyph size equals Vazirmatn's at the chosen percentage;
 *  3. derives every line / row height from the font's own ascent + descent at that normalized size ([lineHeight]),
 *     never from a fixed dp;
 *  4. shows only rows that fit whole ([fitRows]); the rest become «+N جلسه‌ی دیگر»;
 *  5. reserves the time column by measuring its widest string, the title gets what is left ([columns]).
 * Pure Kotlin: measured by android.graphics.Paint in the app ([Fonts.metrics]) and by Java2D in the JVM preview tool,
 * both feed the same arithmetic.
 */
object FontNorm {
    const val REF_WORD = "سلام"
    const val REF_LETTER = "ب"
    /** the size the metrics are measured at */
    const val PROBE_PX = 100f

    /** all values in px at [PROBE_PX]; ascent and descent both positive */
    data class Metrics(val wordH: Float, val letterH: Float, val ascent: Float, val descent: Float) {
        val line: Float get() = ascent + descent
    }

    /** Vazirmatn Regular, measured (fontTools/HarfBuzz at 100 px: «سلام» 99, «ب» 57, hhea 102/54) — fallback reference */
    val VAZIRMATN = Metrics(99f, 57f, 102.5f, 54f)

    private const val MIN = 0.55f
    private const val MAX = 1.25f

    /**
     * size multiplier that makes [m]'s visible glyphs as large as [ref]'s: geometric mean of the «سلام» (ascender +
     * descender ink) and «ب» (body + dot) ratios, so neither a tall alef nor a deep Nastaliq tail decides alone.
     */
    fun factor(m: Metrics?, ref: Metrics = VAZIRMATN): Float {
        if (m == null || m.wordH <= 0f || m.letterH <= 0f) return 1f
        val f = sqrt((ref.wordH / m.wordH) * (ref.letterH / m.letterH))
        return if (f.isNaN()) 1f else f.coerceIn(MIN, MAX)
    }

    /** normalized px size for a requested [sizePx] (sp × user percentage × density) */
    fun size(sizePx: Float, m: Metrics?, ref: Metrics = VAZIRMATN): Float = sizePx * factor(m, ref)

    /** one line's height (ascent + descent) at a ALREADY normalized [sizePx] */
    fun lineHeight(m: Metrics?, sizePx: Float): Float = ((m ?: VAZIRMATN).line / PROBE_PX) * sizePx

    data class Fit(val shown: Int, val more: Int)

    /**
     * rows that fit WHOLE in [availPx]: floor(avail / row). When not all [n] rows fit, one row slot is given to the
     * «+N …» line ([moreRowPx]) so nothing is ever drawn half. At least one row when even one barely fits.
     */
    fun fitRows(n: Int, availPx: Float, rowPx: Float, moreRowPx: Float): Fit {
        if (n <= 0 || rowPx <= 0f) return Fit(0, n.coerceAtLeast(0))
        val all = floor(availPx / rowPx).toInt()
        if (all >= n) return Fit(n, 0)
        val k = floor((availPx - moreRowPx) / rowPx).toInt().coerceAtLeast(if (availPx >= rowPx) 1 else 0).coerceAtMost(n)
        return Fit(k, n - k)
    }

    /** title / time column widths in one row: the time column is the widest time string (+gap); title takes the rest */
    data class Cols(val title: Int, val time: Int)
    fun columns(contentPx: Int, leadPx: Int, widestTimePx: Float, gapPx: Int, hasTime: Boolean, maxTimeShare: Float = 0.5f): Cols {
        if (!hasTime) return Cols((contentPx - leadPx).coerceAtLeast(1), 0)
        val time = kotlin.math.ceil(widestTimePx).toInt().coerceAtMost((contentPx * maxTimeShare).toInt()).coerceAtLeast(1)
        return Cols((contentPx - leadPx - time - gapPx).coerceAtLeast(1), time)
    }

    /**
     * chip box for a label in its own font: width = text + 2·padH, height ≥ max(minPx, ascent + descent + 2·padV).
     * Returns (width, height) in px.
     */
    fun chip(textWidthPx: Float, m: Metrics?, sizePx: Float, padH: Float, padV: Float, minPx: Float): Pair<Float, Float> =
        (textWidthPx + padH * 2) to maxOf(minPx, lineHeight(m, sizePx) + padV * 2)

    /**
     * shrink factor (≤ 1) that makes a stack of lines fit a fixed height (collapsed notification ≤ 48dp):
     * [linesPx] are the normalized line heights, [budgetPx] the room.
     */
    fun fitStack(linesPx: List<Float>, budgetPx: Float): Float {
        val total = linesPx.sum()
        return if (total <= budgetPx || total <= 0f) 1f else (budgetPx / total).coerceIn(0.5f, 1f)
    }
}
