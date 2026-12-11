package ir.konkur.engine

/**
 * Integration (MyAppCfu), hard invariant «هیچ درسی پیش از پیش‌نیازش» ([PrereqOrder.violations] with tests = 0).
 *
 * A data-hard base counts as done only when it is read AND its same-day «چک فوری» (ck:book:n) is done. The post-steps
 * (PrereqOrder refill, LessonTests, Fixups, WeekTouch) keep the readings in order but could leave a base's «چک فوری» at the
 * end of its block — after a dependent's reading that the refill put in the same block — or in a later block (V9PrereqTest,
 * V9InvariantsTest.i5: «riazi10:7 ← check riazi10:6»). This step runs last on the blocks and puts each such check right
 * after the portion that completes its lesson's first reading:
 *  - same block: the portions are reordered (times unchanged);
 *  - another block: the check moves into the block where the reading completes, which grows by the check's minutes only
 *    when the time after it is free; the block it left shrinks by the same minutes. Nothing overlaps; no reading moves.
 * When neither fits, the dependent's reading and the check change places inside their block, if they share one.
 */
object CheckOrder {
    private data class Pos(val b: Int, val p: Int)

    private fun ordOf(blocks: List<PlannedBlock>, pos: Pos): Long = (blocks[pos.b].epochDay * 2000 + blocks[pos.b].start) * 64 + pos.p

    fun apply(data: StudyData, catalog: List<ItemInfo>, blocks: List<PlannedBlock>, progress: Map<String, ItemProgress>,
              budget: (Long) -> Int = { Int.MAX_VALUE }): List<PlannedBlock> {
        val out = blocks.sortedWith(compareBy({ it.epochDay }, { it.start })).toMutableList()
        val hard = PrereqOrder.hardLessonEdges(data)
        if (hard.isEmpty()) return out
        val dependents = HashMap<String, MutableList<String>>()
        hard.forEach { (k, rs) -> rs.forEach { dependents.getOrPut(it) { mutableListOf() } += k } }
        repeat(4) {
            val fin = finishPos(data, catalog, out, progress)
            val first = firstPos(data, out, progress)
            var changed = false
            // every «چک فوری» of a base with dependents
            val checks = ArrayList<Pair<String, Pos>>()
            for ((bi, b) in out.withIndex()) for ((pi, p) in b.portions.withIndex()) if (p.itemId.startsWith("ck:")) {
                val s = p.itemId.split(':'); if (s.size < 3) continue
                checks += (s[1] + ":" + s[2]) to Pos(bi, pi)
            }
            for ((k, cpos0) in checks) {
                val deps = dependents[k] ?: continue
                val f = fin[k] ?: continue
                if (f.b < 0) continue // read before the plan (progress)
                // re-find the check (an earlier move in this round may have shifted indices)
                val cpos = locate(out, "ck:$k", cpos0) ?: continue
                val cOrd = ordOf(out, cpos)
                val early = deps.mapNotNull { first[it] }.filter { ordOf(out, it) < cOrd }
                if (early.isEmpty()) continue
                val ck = out[cpos.b].portions[cpos.p]
                if (cpos.b == f.b) {
                    val ps = out[f.b].portions.toMutableList()
                    ps.removeAt(cpos.p)
                    val at = (if (cpos.p < f.p) f.p else f.p + 1).coerceAtMost(ps.size)
                    ps.add(at, ck)
                    out[f.b] = out[f.b].copy(portions = ps, split = emptyList())
                    changed = true
                    continue
                }
                // the block where the reading completes first; else any block between it and the first dependent reading
                val firstDep = early.minWithOrNull(compareBy({ it.b }, { it.p }))!!
                var moved = false
                for (tb in listOf(f.b) + ((f.b + 1)..firstDep.b).toList()) {
                    if (tb == cpos.b) continue
                    val fb = out[tb]
                    if (fb.optional || fb.note == IN_CLASS_NOTE) continue
                    // the block the check leaves keeps the standard ≥ 40′ length of a study block
                    val cbRest = out[cpos.b].portions.filterIndexed { i, _ -> i != cpos.p }
                    // (when it would fall below, it keeps its length: its last piece takes the check's minutes back)
                    val keepCb = cbRest.isNotEmpty() && out[cpos.b].minutes >= 40 && out[cpos.b].minutes - ck.minutes < 40 && cbRest.any { it.kind.isMainStudy }
                    // a review block stays a short review (15–30′)
                    if (fb.kind == TaskKind.REVIEW && fb.minutes + ck.minutes > 30) continue
                    val at = if (tb == f.b) f.p + 1 else 0
                    val nextStart = out.withIndex().filter { (i, o) -> i != tb && !o.optional && o.epochDay == fb.epochDay && o.start >= fb.end }.minOfOrNull { it.value.start }
                    val room = (nextStart ?: (24 * 60)) - fb.end - 5
                    val prevEnd = out.withIndex().filter { (i, o) -> i != tb && !o.optional && o.epochDay == fb.epochDay && o.end <= fb.start }.maxOfOrNull { it.value.end + it.value.breakAfter.coerceAtLeast(5) }
                    val roomBefore = fb.start - (prevEnd ?: 6 * 60)
                    // trailing extra work (not a first reading, not a lesson test) after the insert point may give its minutes
                    val tailIdx = fb.portions.indices.lastOrNull { it >= at && !PrereqOrder.isFirstRead(fb.portions[it]) && !fb.portions[it].kind.isTest && fb.portions[it].minutes >= ck.minutes + 5 }
                    // a block may grow only within the day's study budget (V9InvariantsTest.i1); a move inside one day is free
                    val sameDay = out[cpos.b].epochDay == fb.epochDay && !keepCb
                    val placed = out.filter { !it.optional && it.epochDay == fb.epochDay }.sumOf { it.minutes }
                    val canGrow = sameDay || placed + ck.minutes <= budget(fb.epochDay)
                    if ((!canGrow || (ck.minutes > room && ck.minutes > roomBefore)) && (tailIdx == null || keepCb)) continue
                    val ps = fb.portions.toMutableList()
                    var start = fb.start; var end = fb.end
                    when {
                        canGrow && ck.minutes <= room -> end += ck.minutes
                        canGrow && ck.minutes <= roomBefore -> start -= ck.minutes
                        else -> ps[tailIdx!!] = ps[tailIdx].copy(minutes = ps[tailIdx].minutes - ck.minutes)
                    }
                    ps.add(at.coerceAtMost(ps.size), ck)
                    out[tb] = fb.copy(portions = ps, start = start, end = end, split = emptyList())
                    val cb = out[cpos.b]
                    val rest = cb.portions.filterIndexed { i, _ -> i != cpos.p }
                    out[cpos.b] = if (rest.isEmpty()) cb.copy(portions = emptyList(), end = cb.start)
                    else if (keepCb) cb.copy(portions = rest.dropLast(1) + rest.last().let { it.copy(minutes = it.minutes + ck.minutes) },
                        kind = if (cpos.p == 0) rest.maxBy { it.minutes }.kind else cb.kind, subjectId = rest.first().subjectId, split = emptyList())
                    else cb.copy(portions = rest, end = cb.end - ck.minutes, kind = if (cpos.p == 0) rest.maxBy { it.minutes }.kind else cb.kind, subjectId = rest.first().subjectId, split = emptyList())
                    moved = true
                    break
                }
                if (moved) { changed = true; continue }
                // last resort (no free time): the check and an equal piece of the dependent's first reading change places —
                // the check goes right before the dependent's reading, that many reading minutes go where the check was.
                // Every block keeps its length and every day its minutes; kept only when the order gets better.
                val e = firstDep
                val tb = out[e.b]
                val dp = tb.portions[e.p]
                if (dp.minutes >= ck.minutes && !(e.b == cpos.b)) {
                    val before = PrereqOrder.violations(data, catalog, out, progress).size
                    val save = out.toList()
                    val ps = tb.portions.toMutableList()
                    if (dp.minutes - ck.minutes >= 1) ps[e.p] = dp.copy(minutes = dp.minutes - ck.minutes, fraction = dp.fraction * (dp.minutes - ck.minutes) / dp.minutes) else ps.removeAt(e.p)
                    ps.add(e.p, ck)
                    out[e.b] = tb.copy(portions = ps, split = emptyList())
                    val cb = out[cpos.b]
                    val cps = cb.portions.toMutableList()
                    cps[cpos.p] = dp.copy(minutes = ck.minutes, fraction = dp.fraction * ck.minutes / dp.minutes, detail = PrereqOrder.ORDER_LABEL)
                    out[cpos.b] = cb.copy(portions = cps, split = emptyList())
                    if (PrereqOrder.violations(data, catalog, out, progress).size < before) changed = true
                    else { out.clear(); out.addAll(save) }
                } else if (dp.minutes < ck.minutes && e.b != cpos.b && tb.note != IN_CLASS_NOTE) {
                    // a reading piece shorter than the check: the two swap whole; the dependent's block grows by the difference
                    // only into free time and within the day's budget, the check's old block shrinks by it
                    val diff = ck.minutes - dp.minutes
                    val nextStart = out.withIndex().filter { (i, o) -> i != e.b && !o.optional && o.epochDay == tb.epochDay && o.start >= tb.end }.minOfOrNull { it.value.start }
                    val placed = out.filter { !it.optional && it.epochDay == tb.epochDay }.sumOf { it.minutes }
                    val same = out[cpos.b].epochDay == tb.epochDay
                    if ((nextStart ?: (24 * 60)) - tb.end - 5 >= diff) {
                        val before = PrereqOrder.violations(data, catalog, out, progress).size
                        val save = out.toList()
                        if (!same && placed + diff > budget(tb.epochDay) && !takeFromDay(out, tb.epochDay, diff, setOf(e.b, cpos.b))) continue
                        val ps = tb.portions.toMutableList(); ps[e.p] = ck
                        out[e.b] = tb.copy(portions = ps, end = tb.end + diff, split = emptyList())
                        val cb = out[cpos.b]
                        val cps = cb.portions.toMutableList(); cps[cpos.p] = dp
                        out[cpos.b] = cb.copy(portions = cps, end = cb.end - diff, split = emptyList())
                        if (PrereqOrder.violations(data, catalog, out, progress).size < before) changed = true
                        else { out.clear(); out.addAll(save) }
                    }
                } else if (e.b == cpos.b && e.p < cpos.p) {
                    val ps = out[e.b].portions.toMutableList()
                    val d = ps.removeAt(e.p)
                    ps.add(cpos.p, d) // the check is now at cpos.p - 1, the reading right after it
                    out[e.b] = out[e.b].copy(portions = ps, split = emptyList()); changed = true
                }
            }
            out.removeAll { it.portions.isEmpty() }
            if (!changed) return out
        }
        return out
    }

    /** frees [x] minutes on [day] by shortening the last extra-work portion (not a first reading, not a test) of another
     *  block that day; the block's end moves back, so nothing overlaps. False when no such portion has the room. */
    private fun takeFromDay(out: MutableList<PlannedBlock>, day: Long, x: Int, exclude: Set<Int>): Boolean {
        for ((i, b) in out.withIndex()) {
            if (i in exclude || b.optional || b.epochDay != day) continue
            val j = b.portions.indices.lastOrNull { !PrereqOrder.isFirstRead(b.portions[it]) && !b.portions[it].kind.isTest && !b.portions[it].itemId.startsWith("ck:") && b.portions[it].minutes >= x + 5 } ?: continue
            if (j != b.portions.lastIndex) continue
            val ps = b.portions.toMutableList(); ps[j] = ps[j].copy(minutes = ps[j].minutes - x)
            out[i] = b.copy(portions = ps, end = b.end - x, split = emptyList())
            return true
        }
        return false
    }

    private fun locate(blocks: List<PlannedBlock>, id: String, hint: Pos): Pos? {
        if (hint.b < blocks.size && blocks[hint.b].portions.getOrNull(hint.p)?.itemId == id) return hint
        for ((bi, b) in blocks.withIndex()) { val pi = b.portions.indexOfFirst { it.itemId == id }; if (pi >= 0) return Pos(bi, pi) }
        return null
    }

    /** per key: the portion that completes its first-pass reading; Pos(-1,-1) = done before the plan; absent = never complete */
    private fun finishPos(data: StudyData, catalog: List<ItemInfo>, blocks: List<PlannedBlock>, progress: Map<String, ItemProgress>): Map<String, Pos> {
        val items = catalog.filter { PrereqOrder.isFirstRead(it) }.mapNotNull { i -> PrereqOrder.key(data, i.id)?.let { it to i } }
        val need = HashMap<String, Double>()
        items.forEach { (_, i) -> need[i.id] = i.minutes * (1.0 - (progress[i.id]?.done ?: 0.0)).coerceIn(0.0, 1.0) }
        val done = HashMap<String, Pos>()
        need.filterValues { it < 1.0 }.keys.forEach { done[it] = Pos(-1, -1) }
        val got = HashMap<String, Double>()
        for ((bi, b) in blocks.withIndex()) for ((pi, p) in b.portions.withIndex()) {
            if (!PrereqOrder.isFirstRead(p) || done.containsKey(p.itemId)) continue
            val n = need[p.itemId] ?: continue
            val g = (got[p.itemId] ?: 0.0) + p.minutes; got[p.itemId] = g
            if (g >= n - 1.0) done[p.itemId] = Pos(bi, pi)
        }
        val out = HashMap<String, Pos>()
        for ((k, l) in items.groupBy({ it.first }, { it.second })) {
            if (!l.all { done.containsKey(it.id) }) continue
            out[k] = l.map { done.getValue(it.id) }.maxWithOrNull(compareBy({ it.b }, { it.p }))!!
        }
        return out
    }

    private fun firstPos(data: StudyData, blocks: List<PlannedBlock>, progress: Map<String, ItemProgress>): Map<String, Pos> {
        val started = progress.filterValues { it.done > 0.0 }.keys.mapNotNull { PrereqOrder.key(data, it) }.toSet()
        val out = HashMap<String, Pos>()
        for ((bi, b) in blocks.withIndex()) for ((pi, p) in b.portions.withIndex()) if (PrereqOrder.isFirstRead(p)) {
            val k = PrereqOrder.key(data, p.itemId) ?: continue
            if (k in started || out.containsKey(k)) continue
            out[k] = Pos(bi, pi)
        }
        return out
    }
}
