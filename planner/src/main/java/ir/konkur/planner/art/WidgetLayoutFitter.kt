package ir.konkur.planner.art

/**
 * v13 — ONE layout rule for every widget and for its preview (the user 2026-12-06, «سه جلسه‌ی بعد» / «کتاب در دست» / «برنامه‌ی
 * امروز»: a half row at the bottom, «+۵ جلسه‌ی دیگر» cut by the corner).
 *
 *  content height = widget height − vertical padding − the bottom corner inset ([contentHeight]);
 *  every item says how tall it really is (measured with the real font at its normalized size, see [FontNorm]);
 *  items are kept only when they fit WHOLE: optional items (subtitle, footer, source) go first, then list rows from the
 *  end — those are replaced by ONE «+N …» line — then trailing primary items; the header goes last.
 *  Flexible items (rings, big numbers, paragraphs that were already fitted to their room) count with their minimum.
 *
 * Pure Kotlin: used by W4 (Android) and by the JVM tests / preview renderer (Java2D) with the same numbers.
 */
object WidgetLayoutFitter {
    enum class Role { HEAD, PRIMARY, LIST_ROW, OPTIONAL, FLEX }

    data class Item(val heightPx: Float, val role: Role, val minPx: Float = heightPx) {
        val need: Float get() = if (role == Role.FLEX) minPx else heightPx
    }

    /** [keep] indices of items kept (in order); [moreAfter] = index after which the «+N» line goes (or -1); [more] = N */
    data class Plan(val keep: List<Int>, val more: Int, val moreAfter: Int, val usedPx: Float)

    /** room for the items: height − 2 × vertical padding − the bottom corner inset (the round corner eats ≈ 0.29 r) */
    fun contentHeight(heightPx: Float, padVPx: Float, cornerRadiusPx: Float): Float =
        heightPx - padVPx * 2 - cornerInset(cornerRadiusPx)

    fun cornerInset(r: Float): Float = (r * 0.29f).coerceAtLeast(0f)

    fun plan(items: List<Item>, contentPx: Float, moreRowPx: Float): Plan {
        val keep = items.indices.toMutableList()
        var dropped = 0
        fun used(): Float = keep.sumOf { items[it].need.toDouble() }.toFloat() + (if (dropped > 0) moreRowPx else 0f)
        while (keep.isNotEmpty() && used() > contentPx + 0.5f) {
            // v15.2: what is left fits and only the «+N» line does not → keep it, omit the line (a one-row «فردا» showed nothing)
            if (dropped > 0 && keep.sumOf { items[it].need.toDouble() }.toFloat() <= contentPx + 0.5f) break
            val opt = keep.lastOrNull { items[it].role == Role.OPTIONAL }
            if (opt != null) { keep.remove(opt); continue }
            val rows = keep.filter { items[it].role == Role.LIST_ROW }
            if (rows.isNotEmpty()) {
                // the last row out; when only one row would be left with the «+N» line and even that does not fit, try the
                // single row without the line before dropping it too
                if (rows.size == 1) {
                    val withoutMore = keep.sumOf { items[it].need.toDouble() }.toFloat()
                    if (dropped > 0 && withoutMore <= contentPx + 0.5f) break   // shown: 1 row, «+N» line omitted (no room)
                    // a tiny widget: the header goes before the last row (the row IS the content)
                    val head = keep.firstOrNull { items[it].role == Role.HEAD }
                    if (head != null) { keep.remove(head); continue }
                }
                keep.remove(rows.last()); dropped++; continue
            }
            val tail = keep.lastOrNull { items[it].role == Role.PRIMARY || items[it].role == Role.FLEX }
            if (tail != null) {
                // v15.2: the last piece of content goes after the header (a one-row cell showed nothing: «فردا», «پیام امروز»)
                val head = keep.firstOrNull { items[it].role == Role.HEAD }
                if (head != null && keep.count { items[it].role != Role.HEAD } == 1) { keep.remove(head); continue }
                keep.remove(tail); continue
            }
            keep.removeAt(keep.size - 1)
        }
        val rowsTotal = items.count { it.role == Role.LIST_ROW }
        val rowsKept = keep.count { items[it].role == Role.LIST_ROW }
        val more = rowsTotal - rowsKept
        val roomForMore = keep.sumOf { items[it].need.toDouble() }.toFloat() + moreRowPx <= contentPx + 0.5f
        val moreAfter = if (more > 0 && roomForMore) (keep.lastOrNull { items[it].role == Role.LIST_ROW } ?: keep.lastOrNull { items[it].role == Role.HEAD } ?: -1) else -1
        val usedPx = keep.sumOf { items[it].need.toDouble() }.toFloat() + if (moreAfter >= 0 || (more > 0 && roomForMore)) moreRowPx else 0f
        return Plan(keep, if (moreAfter >= 0) more else 0, moreAfter, usedPx)
    }
}

/**
 * v13 complete-text rule (the user: the verse / «پیام امروز» were cut mid-sentence with no sign): a text block is laid out
 * at its size, then shrunk step-wise to [minScale] (85 %), then shortened by WHOLE sentences, then the short variant is
 * used; only if nothing fits is it cut at a word boundary with «…» (a visible sign). [height] measures a candidate at a
 * scale (lines × the font's real line height); the result says which text, which scale, and whether it is complete.
 */
object TextFit {
    data class Result(val text: String, val scale: Float, val complete: Boolean)

    private val SENT_END = Regex("(?<=[.!؟?…])\\s+")

    fun sentences(s: String): List<String> = s.trim().split(SENT_END).map { it.trim() }.filter { it.isNotEmpty() }

    fun fit(full: String, short: String?, availPx: Float, minScale: Float = 0.85f, height: (String, Float) -> Float,
            wordCut: ((String, Float) -> String)? = null): Result {
        val scales = generateSequence(1f) { (it - 0.05f) }.takeWhile { it >= minScale - 0.001f }.toList()
        fun tryText(t: String): Result? { for (k in scales) if (height(t, k) <= availPx) return Result(t, k, true); return null }
        tryText(full)?.let { return it }
        val ss = sentences(full)
        for (n in ss.size - 1 downTo 1) tryText(ss.take(n).joinToString(" "))?.let { return it }
        if (!short.isNullOrBlank()) tryText(short)?.let { return it }
        val base = short?.takeIf { it.isNotBlank() } ?: ss.firstOrNull() ?: full
        // cut with the SAME measure that decided it does not fit (so the result always fits and always carries «…»)
        val cut = wordCut?.invoke(base, minScale)?.takeIf { it.endsWith("…") && height(it, minScale) <= availPx }
            ?: wordEllipsize(base) { c -> c != base && height(c, minScale) <= availPx }
        return Result(if (cut.endsWith("…")) cut else "$cut…", minScale, false)
    }

    /** cut [s] at a word boundary so that it plus «…» fits [fits]; never mid-word unless a single word is too wide */
    fun wordEllipsize(s: String, fits: (String) -> Boolean): String {
        if (fits(s)) return s
        if (s.isEmpty()) return "…"
        val words = s.split(' ').filter { it.isNotEmpty() }
        for (n in words.size - 1 downTo 1) {
            val t = words.take(n).joinToString(" ").trimEnd('،', ',', '؛', '—', '-', ':', '·') + "…"
            if (fits(t)) return t
        }
        var t = s
        while (t.length > 1 && !fits("$t…")) t = t.dropLast(1)
        return "$t…"
    }
}
