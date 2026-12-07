package com.example.ui.calm.reading

/*
 * مدل خالص جدول‌های درس (قابل آزمون روی JVM).
 * کاربر: «جدول‌ها باید با خط‌های شبکه مرتب باشند و هر متن دقیقاً روبه‌روی جفتش».
 * پس: خانه‌های خالی سر جای خودشان می‌مانند (حذف نمی‌شوند)، ردیف‌های کوتاه با خانهٔ خالی پر می‌شوند،
 * ردیف‌های جداکننده (---|---) دور ریخته می‌شوند، و جدول صرف فعل (مفرد/مثنی/جمع) شناخته می‌شود.
 */

/** شمار دستوری یک خانه برای نشانهٔ تصویری کنارش. */
enum class GrammaticalNumber(val label: String, val people: Int) {
    SINGULAR("مفرد", 1),
    DUAL("مثنی", 2),
    PLURAL("جمع", 3)
}

data class LessonTableModel(
    val header: List<String>?,
    val rows: List<List<String>>,
    val columns: Int,
    /** جدول صرف/ضمیر: دست‌کم دو خانه از مفرد/مثنی/جمع دارد. */
    val isConjugation: Boolean
) {
    companion object {
        private val SEPARATOR = Regex("^[\\s:\\-–—_=+|]+$")

        /** یک سطر خام «a | b | c» را به خانه‌ها می‌شکند و خانه‌های خالی میانی را نگه می‌دارد. */
        fun splitRow(line: String): List<String> {
            var t = line.trim().replace('│', '|')
            if (t.startsWith("|")) t = t.substring(1)
            if (t.endsWith("|")) t = t.substring(0, t.length - 1)
            return t.split("|").map { it.trim() }
        }

        fun isSeparatorRow(cells: List<String>): Boolean =
            cells.isNotEmpty() && cells.all { it.isEmpty() || SEPARATOR.matches(it) } && cells.any { it.isNotEmpty() }

        /** از ردیف‌های خانه‌بندی‌شده مدل می‌سازد؛ ردیف اول سربرگ است اگر دست‌کم دو ردیف باشد. */
        fun from(rawRows: List<List<String>>): LessonTableModel? {
            val clean = rawRows
                .map { r -> r.map { it.trim() } }
                .filter { r -> r.any { it.isNotEmpty() } && !isSeparatorRow(r) }
            if (clean.isEmpty()) return null
            val cols = clean.maxOf { it.size }
            if (cols < 2) return null
            val padded = clean.map { r -> if (r.size < cols) r + List(cols - r.size) { "" } else r }
            val header = if (padded.size >= 2) padded.first() else null
            val body = if (header != null) padded.drop(1) else padded
            val numbers = padded.flatten().count { numberOf(it) != null }
            return LessonTableModel(header, body, cols, numbers >= 2)
        }

        fun parse(text: String): LessonTableModel? =
            from(text.lines().filter { it.contains('|') || it.contains('│') }.map { splitRow(it) })

        /** «مفرد مذکر غائب» ← مفرد؛ «مثنی» ← مثنی؛ «جمع مؤنث» ← جمع. فقط وقتی خانه با این واژه آغاز شود یا فقط همین باشد. */
        fun numberOf(cell: String): GrammaticalNumber? {
            val t = cell.trim().trimStart('(', '«', '[').trim()
            return GrammaticalNumber.entries.firstOrNull { n ->
                t == n.label || t.startsWith(n.label + " ") || t.startsWith(n.label + "،") || t.startsWith(n.label + ":")
            }
        }
    }
}
