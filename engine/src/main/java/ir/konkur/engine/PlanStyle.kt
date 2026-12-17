package ir.konkur.engine

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Selectable plan styles (MyAppCfu, the user 2026-12-11: «مدل‌های برنامه‌ریزی: پومودورو، بلوکی، عمیق، مرور و آزمون، سبک»).
 *
 * [AUTO] is the planner as it was (block and break lengths by level and subject); every other style re-lays each study
 * window of a day in its own rhythm after the layout and the 5-minute [TimeGrid]:
 *  - a reading / video / review session longer than [session] becomes back-to-back sessions of exactly [session] minutes
 *    (a remainder under 10 minutes joins the last one, so a session is at most [session] + 9), each with its share of the
 *    pages, tests and steps («بخش ۱ از ۳»);
 *  - between sessions a break of exactly [brk] minutes ([longBreak] after every [longEvery] sessions; after a shorter
 *    session, e.g. a 20-minute review, the same share of it, never under 5), a little longer only to reach the next whole
 *    5 minutes; a test and its analysis stay back to back (no break, never split; «مرور و آزمون» also brings an analysis
 *    up to its test);
 *  - timed tests, analyses, mock / institute exams and blocks outside the study windows are never split; exams and
 *    blocks outside the windows stay exactly where they are;
 *  - same order (a spaced review or drill may move up to use the end of a window), same minutes (Σ portion minutes =
 *    block minutes), never before the day's first session (so never before «now» on a re-plan of today), inside the study
 *    windows (a session that no longer fits a window goes to the next one), no overlap.
 * When the day is too full for the style's breaks, the optional gap fillers go first, then (from the end of the day) the
 * extras the planner itself cuts first from a full day (skim, drill, mini test, error notebook); a day that still cannot
 * be laid out is left as the layout made it (about 1 day in 15 for «عمیق», fewer for the others, in PlanStyleTest). [LIGHT] also plans about 70% of the day's minutes.
 * The day's budget leaves room for the style's breaks (see [focus]). Pure Kotlin, unit-tested in PlanStyleTest.
 */
enum class PlanStyle(val id: String, val fa: String, val session: Int, val brk: Int, val longBreak: Int = 0, val longEvery: Int = 0,
                     val load: Double = 1.0, private val margin: Double = 0.85) {
    AUTO("auto", "خودکار", 0, 0),
    POMODORO("pomodoro", "پومودورو", 25, 5, longBreak = 20, longEvery = 4),
    BLOCK("block", "بلوکی", 50, 10),
    DEEP("deep", "عمیق", 90, 20),
    // a test and its analysis are one sitting (up to ~100 minutes), so a window's end keeps more room
    TEST_REVIEW("test_review", "مرور و آزمون", 45, 10, margin = 0.78),
    LIGHT("light", "سبک", 40, 15, load = 0.7);

    /** one short line for the settings row, digits by the app's setting */
    val line: String get() = when (this) {
        AUTO -> "طول جلسه و استراحت را برنامه‌ریز بر اساس سطح و درس می‌چیند"
        POMODORO -> "${Fa.digits(25)} دقیقه مطالعه، ${Fa.digits(5)} دقیقه استراحت؛ بعد از هر ${Fa.digits(4)} جلسه ${Fa.digits(20)} دقیقه"
        BLOCK -> "${Fa.digits(50)} دقیقه مطالعه، ${Fa.digits(10)} دقیقه استراحت"
        DEEP -> "${Fa.digits(90)} دقیقه مطالعه، ${Fa.digits(20)} دقیقه استراحت"
        TEST_REVIEW -> "هر آزمون و تحلیلش پشت سر هم؛ جلسه‌ها ${Fa.digits(45)} دقیقه با ${Fa.digits(10)} دقیقه استراحت"
        LIGHT -> "حدود ${Fa.digits(70)}٪ بار معمول؛ ${Fa.digits(40)} دقیقه مطالعه، ${Fa.digits(15)} دقیقه استراحت"
    }

    /** the share of a window's wall time that may be study, so the style's breaks fit (null = the planner's own); a little
     *  under session / (session + break) for the shorter last session of a block and the rest at a window's end */
    val focus: Double? get() = if (session <= 0) null else session.toDouble() / (session + brk) * margin

    /** the block length the layout uses in this style (null = by level and subject): whole sessions, at least 40 minutes */
    val engineBlock: Int? get() = if (session <= 0) null else if (session < 40) session * 2 else session

    /** the break after [minutes] of study: the style's break after a whole session (≥ ¾ of it), after a shorter one (a
     *  review, the rest of a block) the same share of it on whole 5 minutes, never under 5 */
    fun breakAfter(minutes: Int): Int = if (session <= 0 || minutes * 4 >= session * 3) brk
        else max(TimeGrid.STEP, TimeGrid.up((brk * minutes + session - 1) / session)).coerceAtMost(brk)

    companion object {
        fun of(id: String?): PlanStyle = entries.firstOrNull { it.id == id } ?: AUTO
    }
}

object PlanStyles {
    const val STEP = TimeGrid.STEP
    /** a remainder shorter than this joins the previous session instead of becoming its own */
    const val MIN_PIECE = 10
    private val PINNED = setOf(TaskKind.MOCK_EXAM, TaskKind.INSTITUTE_EXAM)

    fun splittable(b: PlannedBlock): Boolean = !b.kind.isTest && b.kind != TaskKind.ANALYSIS && b.kind !in PINNED &&
        b.portions.none { it.kind.isTest || it.kind == TaskKind.ANALYSIS }

    /** [a] is the analysis of (a test in) [t] */
    fun analyses(a: PlannedBlock, t: PlannedBlock): Boolean = a.portions.any { p -> p.analysisOf != null && t.portions.any { it.itemId == p.analysisOf } }

    /** the session lengths a block of [minutes] becomes in [style] */
    fun pieces(minutes: Int, style: PlanStyle): List<Int> {
        val s = style.session
        if (s <= 0 || minutes <= s) return listOf(minutes)
        val n = minutes / s; val r = minutes % s
        return when {
            r == 0 -> List(n) { s }
            r >= MIN_PIECE -> List(n) { s } + r
            else -> List(n - 1) { s } + (s + r)
        }
    }

    /** every day of [r] in [style] ([windowsOf] = the day's study windows); [r] itself for [PlanStyle.AUTO] */
    fun apply(r: PlanResult, style: PlanStyle, windowsOf: (Long) -> List<TimeRange>): PlanResult {
        if (style == PlanStyle.AUTO || r.blocks.isEmpty()) return r
        var changed = false
        val out = ArrayList<PlannedBlock>(r.blocks.size + r.blocks.size / 2)
        for ((day, l) in r.blocks.groupBy { it.epochDay }) {
            val s = runCatching { layoutDay(l, windowsOf(day), style) }.getOrDefault(l)
            if (s !== l) changed = true
            out += s
        }
        if (!changed) return r
        return r.copy(blocks = out.sortedWith(compareBy<PlannedBlock> { it.epochDay }.thenBy { it.start }))
    }

    private class Piece(val src: PlannedBlock, val k: Int, val n: Int, val from: Int, val minutes: Int, val chained: Boolean)

    /** one day's blocks in [style] inside [windows]; the same list when the day cannot be laid out this way */
    fun layoutDay(blocks: List<PlannedBlock>, windows: List<TimeRange>, style: PlanStyle): List<PlannedBlock> {
        if (style == PlanStyle.AUTO || blocks.isEmpty()) return blocks
        layout(blocks, windows, style)?.let { return it }
        // the optional light blocks the layout put in its short gaps (never counted as planned or missed) give way to the
        // style's breaks when the day cannot hold both
        var rest = blocks.filter { !it.optional || it.kind == TaskKind.MICRO }
        if (rest.size < blocks.size) layout(rest, windows, style)?.let { return it }
        // then, from the end of the day, the extras the planner itself cuts first from a day over its minutes (V7Day budget:
        // skim, drill, mini test, error notebook) — never a first reading or a lesson test
        for (b in rest.filter { it.kind in CUT_FIRST && it.portions.none { p -> p.itemId.startsWith("ft:") || p.itemId.startsWith("sk:") } }.sortedByDescending { it.start }) {
            rest = rest - b
            layout(rest, windows, style)?.let { return it }
        }
        return blocks
    }
    /** stand-alone light sessions that may move up to fill the end of a window (their order in the day does not matter) */
    private val FILLERS = setOf(TaskKind.REVIEW, TaskKind.DRILL, TaskKind.ERROR_NOTEBOOK, TaskKind.WEEKLY_REVIEW, TaskKind.MONTHLY_REVIEW)
    private val CUT_FIRST = setOf(TaskKind.SKIM, TaskKind.DRILL, TaskKind.MINI_TEST, TaskKind.ERROR_NOTEBOOK)

    private fun layout(blocks: List<PlannedBlock>, windows: List<TimeRange>, style: PlanStyle): List<PlannedBlock>? {
        val sorted = blocks.sortedBy { it.start }
        val ws = windows.filter { it.end > it.start }.sortedBy { it.start }
        fun windowOf(b: PlannedBlock) = ws.indexOfFirst { b.start >= it.start && b.end <= it.end }
        val movable = sorted.map { b -> b.kind != TaskKind.MICRO && b.kind !in PINNED && windowOf(b) >= 0 }
        val mine = sorted.indices.filter { movable[it] }
        if (mine.isEmpty()) return null
        val fixed = sorted.filterIndexed { i, _ -> !movable[i] }
        // the sessions in order, in groups placed together: a block that ran straight on from the previous one (a test and
        // its analysis) stays straight on; every other session is its own group
        val groups = ArrayList<MutableList<Piece>>()
        for ((j, i) in mine.withIndex()) {
            val b = sorted[i]
            val prev = if (j > 0) sorted[mine[j - 1]] else null
            // only an analysis right after its test (or anything right after a mock) runs straight on; «مرور و آزمون» also
            // brings an analysis up to the test it analyses
            val chained = prev != null && (b.kind == TaskKind.ANALYSIS || prev.kind == TaskKind.MOCK_EXAM) &&
                ((mine[j - 1] == i - 1 && prev.end == b.start) || (style == PlanStyle.TEST_REVIEW && b.kind == TaskKind.ANALYSIS && analyses(b, prev)))
            val lens = if (splittable(b)) pieces(b.minutes, style) else listOf(b.minutes)
            var off = 0
            for ((k, m) in lens.withIndex()) {
                val p = Piece(b, k, lens.size, off, m, chained && k == 0); off += m
                if (p.chained && groups.isNotEmpty()) groups.last() += p else groups += mutableListOf(p)
            }
        }
        // never earlier than the first session was (so never before «now» on a re-plan of today); window by window after it
        var wi = windowOf(sorted[mine.first()])
        var cursor = TimeGrid.up(max(ws[wi].start, sorted[mine.first()].start))
        var lastEnd = Int.MIN_VALUE
        var lastLen = 0
        var sinceLong = 0
        val placed = ArrayList<PlannedBlock>(sorted.size * 2)
        placed += fixed
        fun clash(s: Int, e: Int) = fixed.firstOrNull { f -> !(e <= f.start - STEP || s >= f.end + STEP) }
        // where the group would start now, or null when the rest of the window cannot hold it
        fun startFor(len: Int): Int? {
            val long = style.longEvery > 0 && sinceLong >= style.longEvery
            var start = if (lastEnd == Int.MIN_VALUE) cursor else TimeGrid.up(lastEnd + if (long) style.longBreak else style.breakAfter(lastLen))
            // step over a block that stays put, with at least the style's break after it
            while (true) { val f = clash(start, start + len) ?: break; start = TimeGrid.up(f.end + style.brk) }
            return if (start + len <= ws[wi].end) start else null
        }
        fun put(g: List<Piece>, start: Int) {
            if (lastEnd != Int.MIN_VALUE && style.longEvery > 0 && sinceLong >= style.longEvery) sinceLong = 0
            var t = start
            for (p in g) { placed += cut(p, t); t += p.minutes; sinceLong++ }
            lastEnd = t; lastLen = g.sumOf { it.minutes }
        }
        val queue = ArrayList<List<Piece>>(groups)
        while (queue.isNotEmpty()) {
            val g = queue.first()
            val s0 = startFor(g.sumOf { it.minutes })
            if (s0 != null) { put(g, s0); queue.removeAt(0); continue }
            // the rest of this window cannot hold it: a later light, stand-alone session that fits (a spaced review, a drill)
            // may use that time first; then the next study window of the day
            val k = (1 until queue.size).firstOrNull { j -> queue[j].all { it.src.kind in FILLERS } && startFor(queue[j].sumOf { it.minutes }) != null }
            if (k != null) { val f = queue.removeAt(k); put(f, startFor(f.sumOf { it.minutes })!!); continue }
            if (++wi >= ws.size) return null
            cursor = TimeGrid.up(ws[wi].start); lastEnd = Int.MIN_VALUE; sinceLong = 0
        }
        val out = placed.sortedBy { it.start }
        // never an overlap or a «break» of 1–4 minutes
        for ((a, b) in out.zipWithNext()) { val g = b.start - a.end; if (g < 0 || g in 1 until STEP) return null }
        // breaks = the real gap to the next block of the same window (as PlanBuilder.finish writes them)
        return out.mapIndexed { i, b ->
            val n = out.getOrNull(i + 1)
            val same = n != null && ws.any { b.start >= it.start && n.end <= it.end }
            val gap = if (n != null) n.start - b.end else -1
            if (same && gap in 0..30) {
                val long = gap >= 20
                if (gap == b.breakAfter && long == b.longBreak) b
                else b.copy(breakAfter = gap, longBreak = long, breakTip = Breaks.tip(b.activity, gap, long))
            } else b
        }
    }

    /** the session [p] of its block placed at [start]: its share of the portions, steps and sub-steps */
    private fun cut(p: Piece, start: Int): PlannedBlock {
        val b = p.src
        val a = p.from; val e = p.from + p.minutes
        val id = when {
            b.id == "${b.epochDay}-${b.start}" -> "${b.epochDay}-$start"
            p.k == 0 -> b.id
            else -> "${b.id}~${p.k + 1}"
        }
        if (p.n == 1) return b.copy(start = start, end = start + p.minutes, id = id,
            split = b.split.map { it.copy(start = it.start - b.start + start) })
        var o = 0
        val ps = b.portions.mapNotNull { q ->
            val qa = o; val qe = o + q.minutes; o = qe
            val s0 = max(a, qa); val s1 = min(e, qe)
            if (s1 <= s0) null else slice(q, s0 - qa, s1 - qa)
        }
        val note = listOfNotNull(b.note, "بخش ${Fa.digits(p.k + 1)} از ${Fa.digits(p.n)}").joinToString(" · ")
        return b.copy(start = start, end = start + p.minutes, id = id, portions = ps, note = note,
            steps = sliceSteps(b.steps, b.minutes, a, e), split = sliceSub(b.split, a, e, start))
    }

    /** the part [a, e) (minutes from the portion's own start) of [q] */
    private fun slice(q: Portion, a: Int, e: Int): Portion {
        if (a == 0 && e == q.minutes) return q
        val m = e - a
        val share = if (q.minutes <= 0) 0.0 else m.toDouble() / q.minutes
        fun part(n: Int?): Int? = n?.let { (it * e.toDouble() / q.minutes).roundToInt() - (it * a.toDouble() / q.minutes).roundToInt() }
        fun range(from: Int?, to: Int?): Pair<Int?, Int?> {
            if (from == null || to == null || to < from) return from to to
            val len = to - from + 1
            val f = from + (len * a.toDouble() / q.minutes).roundToInt()
            val t = from + (len * e.toDouble() / q.minutes).roundToInt() - 1
            return f to max(f, min(t, to))
        }
        val pages = if (q.pages.isEmpty()) q.pages else {
            val n = q.pages.size
            q.pages.subList((n * a.toDouble() / q.minutes).roundToInt().coerceIn(0, n), (n * e.toDouble() / q.minutes).roundToInt().coerceIn(0, n))
        }
        val (pf, pt) = if (pages.isNotEmpty()) pages.first() to pages.last() else range(q.pageFrom, q.pageTo)
        val (vf, vt) = if (q.videoFrom != null && q.videoTo != null) {
            val len = q.videoTo - q.videoFrom
            (q.videoFrom + (len * a.toDouble() / q.minutes).roundToInt()) to (q.videoFrom + (len * e.toDouble() / q.minutes).roundToInt())
        } else q.videoFrom to q.videoTo
        return q.copy(minutes = m, fraction = q.fraction * share, pages = pages, pageFrom = pf, pageTo = pt, tests = part(q.tests),
            videoFrom = vf, videoTo = vt, steps = sliceSteps(q.steps, q.minutes, a, e))
    }

    /** steps laid end to end over [total] minutes, the part [a, e) of them (minutes summing to e − a when they summed to [total]) */
    private fun sliceSteps(steps: List<Step>, total: Int, a: Int, e: Int): List<Step> {
        if (steps.isEmpty() || (a == 0 && e == total)) return steps
        var o = 0
        return steps.mapNotNull { s ->
            val sa = o; val se = o + s.minutes; o = se
            val x = max(a, sa); val y = min(e, se)
            if (y <= x) null else if (x == sa && y == se) s
            else s.copy(minutes = y - x, quantity = s.quantity?.let { q -> if (s.minutes <= 0) q else max(1, (q * (y - x).toDouble() / s.minutes).roundToInt()) })
        }
    }

    private fun sliceSub(subs: List<SubStep>, a: Int, e: Int, newStart: Int): List<SubStep> {
        if (subs.isEmpty()) return subs
        var o = 0
        return subs.mapNotNull { s ->
            val sa = o; val se = o + s.minutes; o = se
            val x = max(a, sa); val y = min(e, se)
            if (y <= x) null else s.copy(minutes = y - x, start = newStart + (x - a))
        }
    }
}
