package ir.konkur.engine

import kotlin.math.max
import kotlin.math.min

/**
 * Sessions on a 5-minute grid (MyAppCfu, the user 2026-12-11: a session «۱۶:۱۱ تا ۱۶:۴۵» — «ساعت‌ها رعایت نمی‌شود، نظم ندارد»).
 *
 * The layout places each block right after the previous one plus its break, so every block inherited the odd minute of
 * the first one (a re-plan that started at 16:11, a 37-minute reading …) and the whole day read 08:29, 09:26, 10:27 ….
 * This pass moves each generated block of a study window to the next whole 5 minutes, keeping:
 *  - its length (minutes = end − start, the portions and sub-steps are untouched);
 *  - the study windows (never before a window's start, never past its end — so never before «now» on a re-plan of today,
 *    never in sleep / prayer / class / hand-added time);
 *  - the order of the blocks and their breaks (a break may grow to reach the grid; a break never shrinks by more than 4
 *    minutes and never below 5 (or below what it was, when shorter); a test and its analysis that run back to back may get a gap of at most 4 minutes);
 *  - blocks outside the study windows (dead-time micro tasks, in-class blocks) exactly where they are.
 * When a day cannot be snapped without breaking one of these rules it is left exactly as the layout made it.
 * Pure Kotlin, unit-tested in TimeGridTest.
 */
object TimeGrid {
    const val STEP = 5

    fun up(m: Int): Int = ((m + STEP - 1) / STEP) * STEP

    /** the smallest break the grid may leave where the layout planned [orig] minutes */
    fun minGap(orig: Int, slack: Int = STEP - 1): Int = if (orig <= 0) 0 else max(min(orig, STEP), orig - slack)

    /**
     * one day's blocks snapped to the grid inside [windows]; the same list when nothing needs or can be moved. A full day
     * (no room for the extra minutes the grid takes) is tried again with breaks that may shrink by up to 9 minutes (never
     * below 5), before it is left as it was.
     */
    fun snapDay(blocks: List<PlannedBlock>, windows: List<TimeRange>): List<PlannedBlock> {
        val a = snapDay(blocks, windows, STEP - 1)
        return if (a !== blocks) a else snapDay(blocks, windows, 2 * STEP - 1)
    }

    private fun snapDay(blocks: List<PlannedBlock>, windows: List<TimeRange>, slack: Int): List<PlannedBlock> {
        if (blocks.isEmpty()) return blocks
        val sorted = blocks.sortedBy { it.start }
        fun windowOf(b: PlannedBlock) = windows.firstOrNull { b.start >= it.start && b.end <= it.end }
        val movable = sorted.map { b -> b.kind != TaskKind.MICRO && windowOf(b) != null }
        if (sorted.indices.none { movable[it] && sorted[it].start % STEP != 0 }) return blocks
        val out = ArrayList<PlannedBlock>(sorted.size)
        var required = Int.MIN_VALUE
        var chained = false
        for ((i, b) in sorted.withIndex()) {
            val m = b.end - b.start
            val next = sorted.getOrNull(i + 1)
            val origGap = if (next != null) next.start - b.end else 0
            val start = if (!movable[i]) {
                if (b.start < required) return blocks
                b.start
            } else {
                val w = windowOf(b)!!
                // the next block that stays where it is (and so bounds this one)
                val fixedNext = sorted.withIndex().firstOrNull { (j, x) -> j > i && !movable[j] }?.value?.start ?: Int.MAX_VALUE
                val limit = min(w.end, fixedNext)
                val lower = maxOf(required, b.start - (STEP - 1), w.start)
                // a block that ran straight on from the previous one (a test and its analysis) stays straight on: a gap of
                // 1–4 minutes would be a «break» too short to be one
                val snapped = if (chained) lower else up(lower)
                when {
                    snapped + m <= limit -> snapped
                    lower + m <= limit -> lower
                    else -> return blocks
                }
            }
            val nb = if (start == b.start) b else b.copy(start = start, end = start + m, id = if (b.id == "${b.epochDay}-${b.start}") "${b.epochDay}-$start" else b.id)
            out += nb
            required = nb.end + minGap(origGap, slack)
            chained = next != null && origGap == 0
        }
        // never a «break» of 1–4 minutes that the layout did not have (e.g. squeezed against a block that stays put)
        for (i in 1 until out.size) {
            val g = out[i].start - out[i - 1].end
            val g0 = sorted[i].start - sorted[i - 1].end
            if (g < 0 || (g in 1 until STEP && g0 !in 1 until STEP)) return blocks
            // a break the layout kept within 30 minutes stays a break (≤ 30), so breakAfter can always carry it
            if (g > 30 && g0 in 0..30 && windows.any { out[i - 1].start >= it.start && out[i].end <= it.end }) return blocks
        }
        // breaks = the real gap to the next block of the same window (as PlanBuilder.finish writes them)
        return out.mapIndexed { i, b ->
            val n = out.getOrNull(i + 1) ?: return@mapIndexed b
            val w = windows.firstOrNull { b.start >= it.start && n.end <= it.end }
            val gap = n.start - b.end
            // a break that was the real gap before the snap stays the real gap after it (also across touching windows)
            val tracked = sorted[i].breakAfter == sorted[i + 1].start - sorted[i].end
            if ((w != null || tracked) && gap in 0..30 && gap != b.breakAfter) b.copy(breakAfter = gap, longBreak = gap in 20..30) else b
        }
    }

    /** every day of [r] snapped ([windowsOf] = the day's study windows) */
    fun snap(r: PlanResult, windowsOf: (Long) -> List<TimeRange>): PlanResult {
        var changed = false
        val days = r.blocks.groupBy { it.epochDay }
        val out = ArrayList<PlannedBlock>(r.blocks.size)
        for ((day, l) in days) {
            val needs = l.any { it.kind != TaskKind.MICRO && it.start % STEP != 0 }
            val s = if (needs) runCatching { snapDay(l, windowsOf(day)) }.getOrDefault(l) else l
            if (s !== l) changed = true
            out += s
        }
        if (!changed) return r
        return r.copy(blocks = out.sortedWith(compareBy<PlannedBlock> { it.epochDay }.thenBy { it.start }))
    }
}
