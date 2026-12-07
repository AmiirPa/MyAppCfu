package ir.konkur.planner.data

import ir.konkur.engine.Fa

/**
 * v15.1 (the user's phone, 2026-12-08 00:42): the «برنامه‌ی امروز» timeline as rows — sessions, the day's routine blocks
 * (مدرسه / تدریس، کلاس شاد، رفت‌وآمد، ناهار، چرت …) as their own non-study rows, and the gaps that are really left, named
 * honestly («شام» only in the evening). Pure Kotlin (no Android), unit-tested: V151TodayRowsTest.
 */
object TodayRows {
    /** one session of the day ([key] = block id) */
    data class Sess(val key: Long, val start: Int, val end: Int, val breakAfter: Int = 0)
    /** one routine item of the day (planner.routine(day).items) */
    data class Busy(val start: Int, val end: Int, val kind: String, val label: String)

    sealed class Row {
        data class Session(val key: Long) : Row()
        data class Routine(val start: Int, val end: Int, val kind: String, val label: String) : Row()
        data class Gap(val start: Int, val end: Int, val label: String) : Row()
    }

    /** = ir.konkur.engine.OnlineSchool.KIND (kept literal so this file compiles against older engine jars in the JVM tests) */
    const val ONLINE = "online_class"
    /** routine kinds shown as rows (study windows, free time, micro slots, waking and sleep are not) */
    val SHOWN = setOf("teaching", "busy", ONLINE, "commute", "cook_lunch", "lunch", "nap",
        "cook_dinner", "dinner", "prep", "teach_prep")

    /** the row's words: the school block reads «مدرسه / تدریس»; everything else keeps the routine's own label */
    fun label(kind: String, label: String): String = when {
        kind == "teaching" && (label.isBlank() || label == "تدریس") -> "مدرسه / تدریس"
        label.isBlank() -> when (kind) { "busy" -> "مدرسه"; ONLINE -> "کلاس شاد"; "commute" -> "رفت‌وآمد"; "nap" -> "چرت"; else -> "کار روزانه" }
        else -> label
    }

    private const val EVENING_FROM = 18 * 60
    private const val EVENING_TO = 21 * 60 + 30

    /**
     * Sessions + the routine items inside the day's span (from the first session's start to the last one's end), sorted by
     * start; between two rows the time left uncovered is a gap: short → «استراحت ۱۰ دقیقه»; long → «۱۸:۳۰ تا ۲۰:۰۰ · …»
     * with «شام» only when the gap lies in the evening and the routine shows no dinner of its own.
     */
    fun build(sessions: List<Sess>, routine: List<Busy>): List<Row> {
        if (sessions.isEmpty()) return emptyList()
        val s = sessions.sortedBy { it.start }
        val from = s.first().start; val to = s.maxOf { it.end }
        val rs = routine.filter { it.kind in SHOWN && it.end > it.start && it.start < to && it.end > from }
        val hasDinner = rs.any { it.kind.contains("dinner") }
        data class E(val start: Int, val end: Int, val row: Row, val brk: Int)
        val es = (s.map { E(it.start, it.end, Row.Session(it.key), it.breakAfter) } +
            rs.map { E(it.start, it.end, Row.Routine(it.start, it.end, it.kind, label(it.kind, it.label)), 0) })
            .sortedWith(compareBy({ it.start }, { if (it.row is Row.Routine) 0 else 1 }))
        val out = mutableListOf<Row>()
        var cursor: Int? = null; var lastBreak = 0
        for (e in es) {
            val c = cursor
            if (c != null && e.start > c) {
                val gap = e.start - c
                out += Row.Gap(c, e.start, when {
                    gap <= maxOf(lastBreak, 15) -> "استراحت ${Fa.duration(gap)}"
                    !hasDinner && c < EVENING_TO && e.start > EVENING_FROM -> "${Fa.clock(c)} تا ${Fa.clock(e.start)} · شام، استراحت یا کارهای روزانه"
                    else -> "${Fa.clock(c)} تا ${Fa.clock(e.start)} · استراحت یا کارهای روزانه"
                })
            }
            out += e.row
            if (c == null || e.end >= c) { cursor = maxOf(c ?: e.end, e.end); lastBreak = e.brk }
        }
        return out
    }

    /** one stored session for [duplicates] */
    data class Stored(val id: Long, val start: Int, val end: Int, val title: String, val started: Boolean, val pending: Boolean)

    /**
     * v15.1 bug (A): a session started EARLY (e.g. the morning «لایتنر صبح» of 06:20 started at 00:38) is kept by the re-plan
     * at its planned slot while the engine places the same morning task at 06:20 again → two rows, one «در حال مطالعه». The
     * ids of the not-started pending copies that sit on a started session's slot with the same title are hidden.
     */
    fun duplicates(list: List<Stored>): Set<Long> {
        val started = list.filter { it.started }
        return list.filter { b -> !b.started && b.pending && started.any { o -> o.id != b.id && o.start < b.end && b.start < o.end && o.title == b.title } }
            .map { it.id }.toSet()
    }

    /** one block for [dropFresh]: its slot and its work (portion item ids) */
    data class Slot(val start: Int, val end: Int, val items: Set<String>)

    /**
     * the re-plan side of (A): indices of freshly generated blocks of TODAY to drop because a kept (started / running) block
     * already holds that slot ([kept] = its planned slot and, when started, its real slot) or already does exactly that work.
     */
    fun dropFresh(kept: List<Slot>, fresh: List<Slot>): Set<Int> = fresh.indices.filter { i ->
        val f = fresh[i]
        kept.any { k -> (f.start < k.end && k.start < f.end) || (k.items.isNotEmpty() && k.items == f.items) }
    }.toSet()
}
