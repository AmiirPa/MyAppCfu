package ir.konkur.engine

import kotlin.math.max
import kotlin.math.min

/**
 * v9 C «هر درس، هر هفته» (v2 user feedback: every subject every week; PlannerV2Test.everySubjectEveryWeek, سرباز 25/34 after the
 * A+B merge: زبان انگلیسی یازدهم درس ۲ was read on d233 and d259 with nothing of English in between).
 *
 * A calendar week in which a subject with first-pass reading still ahead has no study block gets one standard block
 * ([ReadingConstants.MAIN_BLOCK_MIN]) of that subject's reading moved EARLIER from a later piece of a lesson already started
 * before that week. Only safe moves are made:
 *  - the moved minutes belong to an item that already has a piece before the week (its start, and so its prerequisite order, is unchanged);
 *  - the lesson's last reading day stays the same ([TestGap.readEnd]), so its 1–3-day lesson test window is untouched;
 *  - the later piece keeps at least the standard block (or the whole portion moves when the lesson keeps a later reading day);
 *  - the new block sits in a free gap of the day's study windows (10′ breaks around it), on a day under its available minutes
 *    (budget + in-class periods, as [Fixups.budget]), with the book at hand and not on a نهایی exam day.
 * Spaced reviews, lesson tests, analyses and every other block stay exactly where they are.
 */
object WeekTouch {
    private const val BREAK = 10
    private const val MIN_GAP = 5
    /** later blocks of the subject tried per week (own, unsourced: a search bound only) */
    private const val MAX_TRIES = 8

    private fun weekStart(d: Long) = d - Fa.WEEK.indexOf(java.time.LocalDate.ofEpochDay(d).dayOfWeek)

    fun apply(planner: Planner, input: PlanInput, catalog: List<ItemInfo>, blocks: List<PlannedBlock>): List<PlannedBlock> {
        if (blocks.isEmpty()) return blocks
        val kd = planner.konkurDay(input.settings)
        val std = ReadingConstants.MAIN_BLOCK_MIN
        val out = blocks.toMutableList()
        fun isMain(b: PlannedBlock, sid: String) = b.portions.any { it.subjectId == sid && (it.kind.isMainStudy || it.kind == TaskKind.TEST_KONKUR) }
        val placeCache = HashMap<Long, Place>()
        val capCache = HashMap<Long, Pair<Int, List<TimeRange>>?>()
        fun capOf(d: Long) = capCache.getOrPut(d) { runCatching { val i = planner.dayInfo(d, input)
            (i.budget + planner.inClassWindows(d, input).sumOf { it.end - it.start }) to i.windows }.getOrNull() }
        val first = weekStart(input.startDay) + 7
        var w = first
        while (w + 6 < kd - 15) {
            val wk = out.filter { !it.optional && it.epochDay in w..(w + 6) }
            val touched = wk.flatMap { b -> b.portions.filter { it.kind.isMainStudy || it.kind == TaskKind.TEST_KONKUR }.map { it.subjectId } }.toSet()
            val later = out.withIndex().filter { (_, b) -> !b.optional && b.epochDay > w + 6 && b.epochDay < kd }
            val subjects = later.flatMap { (_, b) -> b.portions.filter { PrereqOrder.isFirstRead(it) }.map { it.subjectId } }.toSet() - touched
            for (sid in subjects.sorted()) {
                if (out.any { !it.optional && it.epochDay in w..(w + 6) && isMain(it, sid) }) continue
                val ok = tryMove(planner, input, catalog, out, sid, w, std, placeCache, ::capOf)
                if (System.getProperty("konkur.wtdebug") != null) println("WT w${(w - first) / 7} $sid moved=$ok")
            }
            w += 7
        }
        return out
    }

    private fun tryMove(planner: Planner, input: PlanInput, catalog: List<ItemInfo>, out: MutableList<PlannedBlock>, sid: String, w: Long, std: Int,
                        placeCache: HashMap<Long, Place>, capOf: (Long) -> Pair<Int, List<TimeRange>>?): Boolean {
        val kd = planner.konkurDay(input.settings)
        val startedBefore = HashSet<String>()
        for (b in out) if (!b.optional && b.epochDay < w) for (p in b.portions) if (PrereqOrder.isFirstRead(p) && p.subjectId == sid) startedBefore += p.itemId
        val cands = out.indices.filter { i -> val b = out[i]; !b.optional && b.epochDay > w + 6 && b.epochDay < kd &&
            b.portions.any { PrereqOrder.isFirstRead(it) && it.subjectId == sid } }.sortedWith(compareBy({ out[it].epochDay }, { out[it].start })).take(MAX_TRIES)
        val v0 = PrereqOrder.violations(planner.studyData, catalog, out, input.progress).size
        val g0 = TestGap.measure(out)
        if (System.getProperty("konkur.wtdebug") != null) println("WT  $sid started=${startedBefore.size} cands=${cands.map { out[it].epochDay - w to out[it].minutes }}")
        for (i in cands) {
            val b = out[i]
            for ((pi, p) in b.portions.withIndex()) {
                if (!PrereqOrder.isFirstRead(p) || p.subjectId != sid) continue
                // how much moves: a whole single-portion block (≤ 90′), else 40′ off a portion whose block keeps ≥ the standard length
                val whole = b.portions.size == 1 && p.minutes in std..90
                val m = when { whole -> p.minutes; p.minutes - std >= 1 && b.minutes - std >= std -> std; else -> continue }
                // the source week keeps its own study block of the subject (no week is uncovered to cover another)
                if (whole) { val sw = weekStart(b.epochDay)
                    if (sw + 6 < kd - 15 && out.withIndex().none { (j, o) -> j != i && !o.optional && o.epochDay in sw..(sw + 6) &&
                            o.portions.any { it.subjectId == sid && (it.kind.isMainStudy || it.kind == TaskKind.TEST_KONKUR) } }) continue }
                if (m < std) continue
                // a textbook item with spaced reviews keeps its last reading day (they are due from it): its only piece on that day stays
                if (p.kind == TaskKind.READ_TEXTBOOK && whole) {
                    val l = out.filter { o -> !o.optional && o.portions.any { it.itemId == p.itemId && it.kind == TaskKind.READ_TEXTBOOK } }
                    val f = l.maxOf { it.epochDay }
                    if (b.epochDay == f && l.none { it !== b && it.epochDay == f } && out.any { o -> o.portions.any { it.itemId.startsWith("rv:${p.itemId}:") } }) continue
                }
                for (d in (w..(w + 6)).sortedBy { d -> out.filter { it.epochDay == d && !it.optional }.sumOf { it.minutes } }) {
                    if (d < input.startDay || planner.isFinalExamDay(d, input.settings)) continue
                    if (!PrereqOrder.bookOk(planner, input, d, p.kind, p.bookId, placeCache)) continue
                    val (cap, windows) = capOf(d) ?: continue
                    val day = out.filter { it.epochDay == d }
                    // a) an extra-practice slot of that day ([PassFirst.fillable]: skims, weekly review, mini tests, drills — never a spaced
                    //    review, lesson test, the daily timed practice or pass ≥ 2) at least as long gives its time to the reading
                    val ex = day.firstOrNull { o -> PassFirst.fillable(o, kd) && o.minutes >= m && o.minutes <= 90 && o.note != IN_CLASS_NOTE &&
                        o.portions.none { it.itemId.startsWith("dp:") || it.itemId.startsWith("an:dp:") || it.itemId.startsWith("sk:") || it.itemId.startsWith("ft:") } }
                    if (ex == null && day.filter { !it.optional }.sumOf { it.minutes } + m > cap) continue
                    // [V7Day.polishDay] lays a window's blocks again in time order with the break table, so the block goes into a window
                    // whose blocks, the new one and a 15′ break after each still fit its length; it starts in the window's widest gap
                    val main = day.filter { !it.optional }
                    var at: Int? = ex?.start
                    if (at == null) for (wn in windows) {
                        val inW = main.filter { it.start >= wn.start && it.start < wn.end }.sortedBy { it.start }
                        if (inW.any { it.kind == TaskKind.MOCK_EXAM || it.kind == TaskKind.INSTITUTE_EXAM }) continue
                        if (inW.sumOf { it.minutes } + m + 15 * inW.size > wn.end - wn.start) continue
                        val edges = listOf(wn.start) + inW.map { it.end + max(MIN_GAP, it.breakAfter) }
                        val ends = inW.map { it.start } + listOf(wn.end)
                        val best = edges.indices.maxByOrNull { ends[it] - edges[it] } ?: continue
                        at = min(edges[best], wn.end - m); break
                    }
                    if (System.getProperty("konkur.wtdebug") != null) println("WT   d${d - w} m=$m used=${main.sumOf { it.minutes }} cap=$cap at=$at win=${windows.map { it.end - it.start }}")
                    val g = TimeRange(at ?: continue, (at ?: 0) + m)
                    // the night homework stays the day's last block
                    if (ex == null && day.any { it.kind == TaskKind.HOMEWORK && !it.optional && it.start < g.end + 5 }) continue
                    val np = p.copy(minutes = m, fraction = p.fraction * m / max(1, p.minutes), steps = emptyList(), videoFrom = null, videoTo = null)
                    val nb = b.copy(epochDay = d, start = g.start, end = g.start + m, id = "$d-${g.start}", subjectId = sid, title = p.title, shortTitle = p.shortTitle,
                        portions = listOf(np), kind = p.kind, breakAfter = BREAK, note = if (b.note == IN_CLASS_NOTE) null else b.note, split = emptyList(), optional = false)
                    val snapshot = out.toList()
                    if (ex != null) out.remove(ex)
                    if (whole) out.remove(b) else {
                        val ps = b.portions.toMutableList(); val left = p.minutes - m
                        ps[pi] = p.copy(minutes = left, fraction = p.fraction * left / max(1, p.minutes), videoFrom = null, videoTo = null)
                        // the later block keeps its start; the cut minutes come off its end
                        out[out.indexOf(b)] = b.copy(portions = ps, end = b.start + ps.sumOf { it.minutes }, split = emptyList())
                    }
                    out += nb
                    // kept only when the prerequisite order and the lesson-test windows are not worse (else the plan is restored)
                    val g1 = TestGap.measure(out)
                    if (System.getProperty("konkur.wtdebug") != null) println("WT   try ${p.itemId} ${b.epochDay - w}->${d - w} m=$m viol ${PrereqOrder.violations(planner.studyData, catalog, out, input.progress).size}/$v0 gap ${g1.inWindow}/${g0.inWindow} same ${g1.sameDayOrBefore}/${g0.sameDayOrBefore}")
                    if (PrereqOrder.violations(planner.studyData, catalog, out, input.progress).size > v0 || g1.inWindow < g0.inWindow || g1.sameDayOrBefore > g0.sameDayOrBefore) {
                        out.clear(); out.addAll(snapshot); break }
                    return true
                }
            }
        }
        return false
    }
}
