package com.example.data.figures

import kotlin.math.abs

/**
 * جدولِ کشیده‌شده در یک شکل SVG (ردیف‌هایی از نوشته‌ها در ستون‌های ثابت) — برای نمایش بومی و خوانا
 * همان متن‌ها (هیچ متنی ساخته یا حذف نمی‌شود؛ نوشته‌های بیرون از جدول در [notes] می‌مانند).
 * pure Kotlin؛ در تست واحد هم اجرا می‌شود.
 */
data class SvgTable(
    val title: String?,
    val header: List<String>,
    val rows: List<List<String>>,
    /** رنگ نشانه‌ای ستون اول هر ردیف (info/good/warn/bad/accent) یا null */
    val rowTone: List<String?>,
    val notes: List<String>
) {
    val columnCount: Int get() = header.size
}

object SvgTables {
    private class T(val x: Float, val y: Float, val text: String, val fill: String?)

    private val tones = setOf("info", "good", "warn", "bad", "accent", "blue", "green", "orange", "red")

    /** فقط شکل‌هایی که عنوانشان «جدول» است به جدول بومی تبدیل می‌شوند (نمودارهای دیگر همان شکل می‌مانند). */
    fun extractFor(title: String, doc: MiniSvg.Doc): SvgTable? =
        if (title.contains("جدول")) runCatching { extract(doc) }.getOrNull() else null

    private fun collect(n: MiniSvg.Node, fill: String?, out: MutableList<T>): Boolean {
        val f = n.attr("fill") ?: fill
        if (n.attr("transform") != null && containsText(n)) return false
        if (n.tag == "text") {
            if (n.text.isNotBlank()) out.add(T(n.num("x"), n.num("y"), n.text.trim(), f))
            return true
        }
        for (c in n.children) if (!collect(c, f, out)) return false
        return true
    }

    private fun containsText(n: MiniSvg.Node): Boolean = n.tag == "text" || n.children.any { containsText(it) }

    fun extract(doc: MiniSvg.Doc): SvgTable? {
        val ts = ArrayList<T>()
        if (!collect(doc.root, null, ts)) return null
        if (ts.size < 15) return null
        // ردیف‌ها: نوشته‌های هم‌ارتفاع (±۴)
        val sorted = ts.sortedBy { it.y }
        val groups = ArrayList<MutableList<T>>()
        for (t in sorted) {
            val g = groups.lastOrNull()
            if (g != null && t.y - g.first().y <= 4f) g.add(t) else groups.add(mutableListOf(t))
        }
        val candidates = groups.filter { it.size >= 3 }
        if (candidates.size < 5) return null
        // ستون‌ها: خوشه‌بندی x (فاصلهٔ بیش از ۱۴ = ستون تازه)
        val xs = candidates.flatMap { g -> g.map { it.x } }.sorted()
        val clusters = ArrayList<MutableList<Float>>()
        for (x in xs) {
            val c = clusters.lastOrNull()
            if (c != null && x - c.last() <= 14f) c.add(x) else clusters.add(mutableListOf(x))
        }
        val centers = clusters.map { it.average().toFloat() to it.size }
        val maxCount = centers.maxOf { it.second }
        val cols = centers.filter { it.second >= maxCount * 0.6f }.map { it.first }.sortedDescending() // راست به چپ
        if (cols.size < 3) return null

        val used = HashSet<T>()
        val tableRows = ArrayList<Pair<Float, Array<MutableList<T>>>>()
        for (g in groups) {
            val cells = Array(cols.size) { mutableListOf<T>() }
            var assigned = 0
            for (t in g) {
                val k = cols.indices.minBy { abs(cols[it] - t.x) }
                if (abs(cols[k] - t.x) <= 18f) { cells[k].add(t); assigned++ }
            }
            val filled = cells.count { it.isNotEmpty() }
            if (filled >= 3 && filled >= cols.size - 1) {
                tableRows.add(g.first().y to cells)
                cells.forEach { used.addAll(it) }
            }
        }
        if (tableRows.size < 5) return null
        val firstY = tableRows.first().first
        fun cellText(c: List<T>) = c.sortedByDescending { it.x }.joinToString(" ") { it.text }
        val header = tableRows.first().second.map { cellText(it) }
        val body = tableRows.drop(1)
        val rows = body.map { (_, cells) -> cells.map { cellText(it) } }
        val tone = body.map { (_, cells) -> cells[0].firstOrNull()?.fill?.lowercase()?.takeIf { it in tones } }
        val rest = ts.filter { it !in used }.sortedWith(compareBy({ it.y }, { -it.x }))
        val above = rest.filter { it.y < firstY }
        val title = above.firstOrNull()?.text
        val notes = (above.drop(1) + rest.filter { it.y >= firstY }).map { it.text }
        return SvgTable(title, header, rows, tone, notes)
    }
}
