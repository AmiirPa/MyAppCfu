package ir.konkur.engine

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * v9 B «زنجیره‌ها جلو بیفتند» (the user 2026-12-04 17:01: pass 1 must reach 100 %; engine4/5 PFDIAG: 15 420′ at 360′/day were
 * prerequisite-chain waits — a lesson's base was itself still unread). [PassFirst.apply] only placed first-pass minutes the
 * planner had NOT placed, so a chain whose lessons the planner had spread over the whole year (paced share: تاریخ ۱۰ was read
 * on 38 days of 261, its last lesson on d258) could never move forward: the next unplaced lesson waited for the planner's late
 * pieces of the one before it.
 *
 * [apply] is the same chronological pass (each day: its slots in time order, then its free gaps, then its in-class gaps), with
 * every first-pass reading of the plan treated as MOVABLE:
 *  - every first reading (textbook, helper, video, foundation) is in its subject's queue in catalog (= lesson) order with its
 *    whole minutes; the planner's own pieces are «planned ahead» and are consumed in place when the pass reaches them;
 *  - a free slot (the same slots as before: extra practice, weekly / monthly review, mini tests, drills, skims, the daily timed
 *    practice, free gaps, free school periods) takes the next READY lesson of a subject now, and the same number of minutes is
 *    taken off that lesson's LATEST planned pieces (their slots keep their time and are refilled the same way when reached), so
 *    consecutive lessons of a subject follow each other on the same day as soon as the one before is read;
 *  - ready = every prerequisite (data edges + the lesson before it in the book + the sequential cross-grade chains,
 *    [PrereqOrder.edges]) fully read earlier; a data-hard lesson base also tested — by the planner's own test before this time,
 *    or, for a base whose reading moved earlier, read more than [TEST_GAP_MAX] days ago, so [LessonTests] can lay its test inside
 *    its whole 1–3-day window before the dependent starts (the user's 1–3-day lesson-test rule is not touched).
 * Protected as before: spaced reviews (rv:), lesson tests (tt:) and their analyses, passes ≥ 2, homework, mocks, تشریحی.
 * -Dkonkur.noPull restores [PassFirst.apply] (A/B diagnostics only).
 */
object PassPull {
    private val READ = setOf(TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER, TaskKind.VIDEO, TaskKind.PREREQ)
    /** block length maximum after the ramp (v2 user feedback «standard block lengths», notes/v9_constants.md: ≥ 40′, ≤ 90′) */
    private const val BLOCK_MAX = 90

    private class Need(val item: ItemInfo, val total: Double, val bookId: String?, val lessonN: Int?, val deadline: Long) {
        var cover = 0.0; var ahead = 0.0
        val open get() = total - cover
        val refs = ArrayDeque<IntArray>()   // (block index, portion index) of the planner's pieces not reached yet, time order
    }

    /** v9 B: the plan that leaves fewer first-pass minutes unread — the movable pass or the fill-only pass ([PassFirst.apply]);
     *  at low hours capacity, not the chains, is the limit and the fill-only pass can read a little more (more hours never less) */
    fun best(planner: Planner, input: PlanInput, catalog: List<ItemInfo>, blocks: List<PlannedBlock>): Pair<List<PlannedBlock>, PassFirst.Report> {
        // v9 B: OFF by default (2026-12-04 18:50): with it on, pass 1 at 600′ rises 90.2 → 98.6 % but «more hours never less pass 1»
        // (V9HoursTest.hoursTableIsMonotonic, V9InvariantsTest I6) breaks at 600→720′ and one start date shows a lesson-test order
        // violation — see notes/v9_status.md [fix-B]. -Dkonkur.pull turns it on for measurement.
        if (System.getProperty("konkur.pull") == null || System.getProperty("konkur.noPull") != null) return PassFirst.apply(planner, input, catalog, blocks)
        // three orders of the free slots (by urgency with the chain's test days, by urgency alone, by Konkur weight × urgency) and
        // the fill-only pass: the plan whose first pass is the most complete is kept (fewest pass-1 minutes left; ties: the first)
        val a = apply(planner, input, catalog, blocks, 0)
        if (System.getProperty("konkur.pullOnly") != null) return a
        val cands = listOf(a, apply(planner, input, catalog, blocks, 1), apply(planner, input, catalog, blocks, 2),
            PassFirst.apply(planner, input, catalog, blocks))
        return cands.minByOrNull { it.second.leftMinutes }!!
    }

    fun apply(planner: Planner, input: PlanInput, catalog: List<ItemInfo>, blocks: List<PlannedBlock>, order: Int = 0, relayTests: Boolean = true): Pair<List<PlannedBlock>, PassFirst.Report> {
        val kd = planner.konkurDay(input.settings)
        val data = planner.studyData
        val exam = input.settings.finalExamDates.mapNotNull { (k, v) -> JalaliDate.parseOrNull(v)?.let { k to it.toEpochDay() } }.toMap()
        val out = blocks.sortedWith(compareBy({ it.epochDay }, { it.start })).toMutableList()
        val cur = Array(out.size) { i -> IntArray(out[i].portions.size) { out[i].portions[it].minutes } }
        val refill = HashMap<Int, MutableList<Portion>>()
        val replaced = HashMap<Int, PlannedBlock>()
        val needs = LinkedHashMap<String, Need>()
        var unplaced0 = 0.0
        for (it0 in catalog) {
            if (it0.pass > 1 || it0.kind !in READ || it0.id.startsWith("dp:")) continue
            val total = it0.minutes * (1.0 - (input.progress[it0.id]?.done ?: 0.0)).coerceIn(0.0, 1.0)
            if (total < 1.0) continue
            val parts = it0.id.split(':')
            val bookId = parts.getOrNull(1)?.takeIf { data.bookById.containsKey(it) }
            val finalOnly = data.subjectById[it0.subjectId]?.let { planner.isFinalOnly(it, input.profile.target) } == true
            needs[it0.id] = Need(it0, total, bookId, parts.getOrNull(2)?.toIntOrNull(), if (finalOnly && bookId != null) (exam[bookId] ?: kd) else kd)
        }
        if (needs.isEmpty()) return blocks to PassFirst.Report(0, 0, 0, 0)
        for ((bi, b) in out.withIndex()) if (!b.optional && b.epochDay >= input.startDay && b.epochDay < kd) for ((pi, p) in b.portions.withIndex()) {
            if (p.pass > 1 || p.kind !in READ || p.itemId.startsWith("dp:")) continue
            val n = needs[p.itemId] ?: continue
            n.refs.addLast(intArrayOf(bi, pi)); n.ahead += p.minutes
        }
        needs.values.forEach { unplaced0 += max(0.0, it.total - it.ahead) }
        val imp = blocks.flatMap { it.portions }.filter { it.importance > 0 }.associate { it.itemId to it.importance }
        val queues = needs.values.groupBy { it.item.subjectId }.mapValues { ArrayDeque(it.value) }.toMutableMap()
        fun coef(sid: String) = data.subjectById[sid]?.coefficient ?: 1.0
        val placeCache = HashMap<Long, Place>()
        fun bookOk(day: Long, n: Need): Boolean = PrereqOrder.bookOk(planner, input, day, n.item.kind, n.bookId, placeCache)
        val keyOf = HashMap<String, String?>()
        fun kOf(id: String) = keyOf.getOrPut(id) { PrereqOrder.key(data, id) }
        val allKeys = catalog.filter { PrereqOrder.isFirstRead(it) }.mapNotNull { kOf(it.id) }.toSet()
        val edges = PrereqOrder.edges(data, allKeys)
        val hard = PrereqOrder.hardLessonEdges(data)
        // key → time its whole first reading is covered (progress: −∞); a key with no open item at the start is read already
        val keyFinish = HashMap<String, Long>()
        val openByKey = needs.values.groupBy { kOf(it.item.id) }.filterKeys { it != null }.mapValues { it.value.toMutableList() }
        allKeys.filter { it !in openByKey }.forEach { keyFinish[it] = Long.MIN_VALUE }
        val baseTests = HashMap(PrereqOrder.testOrds(blocks))
        val firstTestDay = HashMap<String, Long>()
        for (b in blocks) for (p in b.portions) if (p.itemId.startsWith("tt:") && p.pass <= 1 && p.kind == TaskKind.TEST_TALIFI) {
            val q = p.itemId.split(':'); if (q.size >= 3) { val k = q[1] + ":" + q[2]; if ((firstTestDay[k] ?: Long.MAX_VALUE) > b.epochDay) firstTestDay[k] = b.epochDay } }
        val lastAt = HashMap<String, Long>()
        // the pass-1 lesson-test package (tt:key:1 + its analysis, in blocks of their own) of every data-hard base: when the base's
        // reading moves earlier, its test is laid again inside its 1–3-day window here, so the dependent need not wait for the
        // planner's old test date (the window rule itself is unchanged; a package mixed into other blocks is not moved)
        fun testKey(p: Portion): String? { if (p.pass > 1 || !(p.kind == TaskKind.TEST_TALIFI || p.kind == TaskKind.ANALYSIS)) return null
            val id = p.itemId.removePrefix("an:"); if (!id.startsWith("tt:")) return null; val q = id.split(':'); return if (q.size >= 3) q[1] + ":" + q[2] else null }
        val hardBases = hard.values.flatten().toSet()
        val pkg = HashMap<String, MutableList<Int>>(); val mixed = HashSet<String>()
        for ((i, b) in out.withIndex()) { if (b.optional) continue
            val ks = b.portions.map { testKey(it) }
            if (ks.all { it == null }) continue
            val set = ks.filterNotNull().toSet()
            if (ks.any { it == null } || set.size > 1) mixed += set else pkg.getOrPut(set.first()) { mutableListOf() } += i }
        val removedPkg = HashSet<Int>()
        val pendingRelay = HashMap<String, Long>()
        fun finished(n: Need, o: Long) {
            if (n.open >= 0.5) return
            queues[n.item.subjectId]?.let { q -> q.remove(n); if (q.isEmpty()) queues.remove(n.item.subjectId) }
            val k = kOf(n.item.id) ?: return
            val l = openByKey[k]; l?.remove(n); if (l.isNullOrEmpty() && !keyFinish.containsKey(k)) { keyFinish[k] = o
                val fDay = o / 8 / 2000
                val t = baseTests[k]
                if (System.getProperty("konkur.relaydiag") != null && k in hardBases) println("RELAYQ $k f${fDay - input.startDay} t${t?.let { it / 8 / 2000 - input.startDay }} mixed ${k in mixed} pkg ${pkg[k]?.size}")
                if (k in hardBases && k !in mixed && pkg[k] != null && t != null && t / 8 / 2000 > fDay + TEST_GAP_MAX) pendingRelay[k] = fDay }
        }
        fun readyAt(n: Need, day: Long, o: Long): Boolean {
            if ((lastAt[n.item.id] ?: Long.MIN_VALUE) >= o) return false
            // row 9: a reading never continues on/after the day of its own lesson test (the planner's tests stay where they are)
            if (n.bookId != null && n.lessonN != null && (firstTestDay["${n.bookId}:${n.lessonN}"] ?: Long.MAX_VALUE) <= day) return false
            val k = kOf(n.item.id) ?: return true
            for (r in edges[k].orEmpty()) { val f = keyFinish[r] ?: return false
                if (f >= o) return false
                if (r in hard[k].orEmpty() && f != Long.MIN_VALUE) {
                    if (f / 8 / 2000 >= day) return false
                    // the base's lesson test is before this time; when the base's reading moved earlier, that test now lies outside
                    // its 1–3-day window and [LessonTests] re-lays it inside [fDay+1, fDay+3] — so the dependent also waits past that window
                    val t = baseTests[r] ?: Long.MIN_VALUE
                    if (t >= o) return false
                    val fDay = f / 8 / 2000
                    if (t != Long.MIN_VALUE && t / 8 / 2000 !in (fDay + TEST_GAP_MIN)..(fDay + TEST_GAP_MAX) && day <= fDay + TEST_GAP_MAX) return false
                }
            }
            return true
        }
        /** the planner's later pieces of [n] give up what is now covered earlier (latest first) */
        fun shrinkAhead(n: Need) {
            var excess = n.cover + n.ahead - n.total
            while (excess > 0.5 && n.refs.isNotEmpty()) {
                val r = n.refs.last(); val m = cur[r[0]][r[1]]
                val cut = min(m, kotlin.math.ceil(excess - 1e-9).toInt())
                cur[r[0]][r[1]] = m - cut; n.ahead -= cut; excess -= cut
                if (cur[r[0]][r[1]] <= 0) n.refs.removeLast()
            }
        }
        // critical path of a subject's chain: each data-hard lesson edge still ahead costs at least the base's whole 1–3-day test
        // window plus the day after it ([TEST_GAP_MAX] + 1 days) — a subject with many of them is behind sooner than its minutes say
        fun chainDays(q: ArrayDeque<Need>): Long = q.mapNotNull { kOf(it.item.id) }.distinct().sumOf { k -> hard[k].orEmpty().count { it in allKeys && !keyFinish.containsKey(it) } }.toLong() * (TEST_GAP_MAX + 1)
        var placed = 0.0
        var lostVac = 0
        var relayed = 0
        var relayedRead = 0
        var grown = 0
        fun take(day: Long, prefer: String?, minutes: Int, start: Int, textbookOnly: Boolean = false): List<Portion> {
            val res = mutableListOf<Portion>()
            var room = minutes.toDouble()
            val base = (day * 2000 + start) * 8
            while (room >= 5) {
                val o = base + res.size
                fun head(q: ArrayDeque<Need>) = q.firstOrNull { it.open >= 0.5 && it.deadline > day && bookOk(day, it) && readyAt(it, day, o) }
                    ?.takeIf { !textbookOnly || it.item.kind == TaskKind.READ_TEXTBOOK }
                val sid = (prefer?.takeIf { s -> queues[s]?.let { head(it) } != null })
                    ?: queues.filter { (_, q) -> head(q) != null }.maxByOrNull { (s, q) -> q.sumOf { it.open } * (if (order == 2) coef(s) else 1.0) / max(1.0, (q.first().deadline - day - (if (order == 0) chainDays(q) else 0L)).toDouble()) }?.key
                    ?: break
                val n = head(queues.getValue(sid)) ?: break
                val m = min(kotlin.math.floor(room + 1e-9), kotlin.math.ceil(n.open - 1e-9)).toInt()
                if (m < 1) break
                res += Portion(n.item.id, n.item.kind, sid, Fa.text(n.item.title), "دور اول · ادامه‌ی خواندن همین درس", m,
                    (m / n.item.minutes).coerceIn(0.0, 1.0), 1, bookId = n.bookId, lessonN = n.lessonN, importance = imp[n.item.id] ?: 2)
                n.cover += m; room -= m; placed += m
                lastAt[n.item.id] = o
                shrinkAhead(n)
                finished(n, o)
                if (res.size >= 3) break
            }
            return res
        }
        val added = mutableListOf<PlannedBlock>()
        val idxByDay = out.indices.groupBy { out[it].epochDay }
        fun curMinutes(i: Int) = cur[i].sum() + (refill[i]?.sumOf { it.minutes } ?: 0)
        fun dayOut0(day: Long) = idxByDay[day].orEmpty().filter { !out[it].optional && it !in removedPkg }.map { i -> replaced[i] ?: out[i].let { b -> b.copy(end = b.start + curMinutes(i)) } } +
            added.filter { it.epochDay == day }
        fun relay(day: Long) {
            if (!relayTests || pendingRelay.isEmpty() || planner.isFinalExamDay(day, input.settings)) return
            val info = runCatching { planner.dayInfo(day, input) }.getOrNull() ?: return
            for ((k, fDay) in pendingRelay.entries.toList()) {
                if (day > fDay + TEST_GAP_MAX) { pendingRelay.remove(k); continue }
                if (day < fDay + TEST_GAP_MIN) continue
                if (!PrereqOrder.bookOk(planner, input, day, TaskKind.TEST_TALIFI, k.substringBefore(':'), placeCache)) continue
                val idx = pkg.getValue(k).sortedWith(compareBy({ out[it].epochDay }, { out[it].start }))
                val subj = out[idx.first()].portions.first().subjectId
                // the package's pieces (test, then its analysis) keep their order and are laid on this day, each into
                //  a) an extra-practice slot that holds it, b) free time of the day's windows within its budget, or
                //  c) a run of neighbouring slots of one window that are extra practice or ANOTHER subject's first reading (no spaced
                //     review, lesson test or other protected block between them) — that reading goes back to the queue and is pulled into
                //     the next free slots like any other first-pass minute. All pieces or none.
                val dayIdx = idxByDay[day].orEmpty().filter { !out[it].optional && it !in removedPkg }.sortedBy { out[it].start }
                val taken = HashSet<Int>()
                val tent = mutableListOf<TimeRange>()
                fun takeable(i: Int): Boolean { val b = out[i]
                    if (i in taken || replaced[i] != null || b.note == IN_CLASS_NOTE || b.portions.isEmpty()) return false
                    if (PassFirst.fillable(b, kd)) return true
                    // a reading whose own lesson test is already placed is not taken (it could not be read again after that test, row 9)
                    return b.portions.withIndex().all { (pi, p) -> val n = needs[p.itemId]; n != null && n.item.subjectId != subj && n.refs.any { it[0] == i && it[1] == pi } &&
                        (n.bookId == null || n.lessonN == null || firstTestDay["${n.bookId}:${n.lessonN}"] == null) } }
                var used = dayOut0(day).filter { it.note != IN_CLASS_NOTE }.sumOf { it.end - it.start }
                var t0 = 0
                data class Pl(val piece: PlannedBlock, val start: Int, val fill: Int?, val run: List<Int>)
                val plan = mutableListOf<Pl>()
                for (pi0 in idx) {
                    val piece = out[pi0]; val pm = piece.minutes
                    var got: Pl? = null
                    dayIdx.firstOrNull { i -> i !in taken && replaced[i] == null && out[i].start >= t0 && PassFirst.fillable(out[i], kd) && out[i].minutes >= pm }?.let { i ->
                        got = Pl(piece, out[i].start, i, emptyList()); used += pm - curMinutes(i); taken += i }
                    if (got == null && used + pm <= info.budget) {
                        var gaps = info.windows
                        for (o in dayOut0(day) + tent.map { PlannedBlock(day, it.start, it.end, null, "", emptyList(), 0, "", 1) })
                            gaps = planner.subtract(gaps, TimeRange(o.start - 10, o.end + max(10, o.breakAfter)))
                        gaps.map { TimeRange(max(it.start, t0), it.end) }.firstOrNull { it.end - it.start >= pm }?.let { g -> got = Pl(piece, g.start, null, emptyList()); used += pm }
                    }
                    if (got == null) {
                        var best: List<Int>? = null
                        for ((a, i0) in dayIdx.withIndex()) {
                            if (out[i0].start < t0 || !takeable(i0)) continue
                            val w = info.windows.firstOrNull { out[i0].start >= it.start && out[i0].start < it.end } ?: continue
                            if (out[i0].start + pm > w.end) continue
                            val run = mutableListOf<Int>()
                            for (j in dayIdx.drop(a)) { if (!takeable(j) || out[j].start >= w.end) break; run += j
                                if (out[j].end - out[i0].start >= pm && used - run.sumOf { curMinutes(it) } + pm <= info.budget) break }
                            if (out[run.last()].end - out[i0].start >= pm && used - run.sumOf { curMinutes(it) } + pm <= info.budget && (best == null || run.size < best!!.size)) best = run.toList()
                        }
                        best?.let { r -> got = Pl(piece, out[r.first()].start, null, r); used += pm - r.sumOf { curMinutes(it) }; taken += r }
                    }
                    val g = got ?: break
                    plan += g; tent += TimeRange(g.start, g.start + pm); t0 = g.start + pm
                }
                if (System.getProperty("konkur.relaydiag") != null) println("RELAY $k d${day - input.startDay} f${fDay - input.startDay} pieces ${idx.map { out[it].minutes }} placed ${plan.size}")
                if (plan.size < idx.size) continue
                for (pl in plan) {
                    val nb = pl.piece.copy(epochDay = day, start = pl.start, end = pl.start + pl.piece.minutes, id = "$day-${pl.start}", note = null, split = emptyList())
                    when {
                        pl.fill != null -> replaced[pl.fill] = nb
                        else -> { for (ri in pl.run) { val b = out[ri]
                                for ((pi, p) in b.portions.withIndex()) { val n = needs[p.itemId] ?: continue
                                    if (n.refs.removeAll { it[0] == ri && it[1] == pi }) { n.ahead -= cur[ri][pi]; cur[ri][pi] = 0 } }
                                removedPkg += ri }
                            if (pl.run.isNotEmpty()) relayedRead++
                            added += nb }
                    }
                }
                removedPkg += idx; pendingRelay.remove(k); relayed++
                baseTests[k] = (day * 2000 + plan.last().start) * 8 + 7
                firstTestDay[k] = minOf(firstTestDay[k] ?: Long.MAX_VALUE, day)
            }
        }
        for (day in input.startDay until kd - 2) {
            relay(day)
            val dayInfo0 = runCatching { planner.dayInfo(day, input) }.getOrNull()
            // 1) the day's blocks in time order: the planner's first-reading pieces are consumed in place (what moved earlier leaves
            //    room that the next ready reading takes); a flexible block is refilled with first-pass reading
            for (i in idxByDay[day].orEmpty()) {
                val b = out[i]
                if (b.optional || i in removedPkg || replaced[i] != null) continue
                var had = 0; var kept = 0
                for ((pi, p) in b.portions.withIndex()) {
                    val n = needs[p.itemId]
                    if (n == null || n.refs.isEmpty() || n.refs.first().let { it[0] != i || it[1] != pi }) continue
                    n.refs.removeFirst()
                    had += p.minutes; val m = cur[i][pi]; kept += m
                    n.cover += m; n.ahead -= m
                    val o = (b.epochDay * 2000 + b.start) * 8 + min(pi, 7)
                    if ((lastAt[n.item.id] ?: Long.MIN_VALUE) < o) lastAt[n.item.id] = o
                    finished(n, o)
                }
                if (had > kept) {
                    val ps = if (queues.isEmpty()) emptyList() else take(day, b.subjectId, had - kept, b.start + curMinutes(i), textbookOnly = b.note == IN_CLASS_NOTE)
                    if (ps.isNotEmpty()) refill.getOrPut(i) { mutableListOf() } += ps
                    lostVac += had - kept - ps.sumOf { it.minutes }
                }
                // a reading slot grows into the free minutes right after it (consecutive lessons of the subject the same day, the
                // fragments the planner left between blocks): never past the next block and its break, the window, the day's budget
                // or the 90′ block maximum (PlannerV2 block lengths)
                if (had > 0 && queues.isNotEmpty() && b.note != IN_CLASS_NOTE && dayInfo0 != null) {
                    val len = curMinutes(i); val end = b.start + len
                    val w = dayInfo0.windows.firstOrNull { b.start >= it.start && b.start < it.end }
                    val next = (dayOut0(day).filter { it.start >= b.start + 1 && it !== b }.minOfOrNull { it.start } ?: Int.MAX_VALUE)
                    val limit = minOf(next - max(10, b.breakAfter), w?.end ?: end)
                    val freeDay = dayInfo0.budget - dayOut0(day).filter { it.note != IN_CLASS_NOTE }.sumOf { it.end - it.start }
                    val ext = minOf(BLOCK_MAX - len, limit - end, freeDay)
                    if (ext >= 5) {
                        val ps = take(day, b.subjectId, ext, end)
                        if (ps.isNotEmpty()) { refill.getOrPut(i) { mutableListOf() } += ps; grown += ps.sumOf { it.minutes } }
                    }
                }
                if (had > 0) continue
                if (had > 0 || queues.isEmpty() || !PassFirst.fillable(b, kd) || b.minutes < 15) continue
                val ps = take(b.epochDay, b.subjectId, b.minutes, b.start)
                if (ps.isEmpty()) continue
                val m = ps.sumOf { it.minutes }
                replaced[i] = b.copy(subjectId = ps.first().subjectId, title = ps.first().title, portions = ps, kind = ps.first().kind, end = b.start + m,
                    note = "دور اول", pass = 1)
            }
            if (queues.isEmpty() || planner.isFinalExamDay(day, input.settings)) continue
            // 2) the day's unused budget, in the free gaps of its windows (every block keeps its break and 10′ before it)
            val info = runCatching { planner.dayInfo(day, input) }.getOrNull() ?: continue
            val dayOut = idxByDay[day].orEmpty().filter { !out[it].optional && it !in removedPkg }.map { i -> val b = replaced[i] ?: out[i]
                if (replaced[i] != null) b else b.copy(end = b.start + curMinutes(i)) }
            var free = info.budget - dayOut.sumOf { it.end - it.start } - added.filter { it.epochDay == day && it.note != IN_CLASS_NOTE }.sumOf { it.minutes }
            var gaps = info.windows
            for (o in dayOut + added.filter { it.epochDay == day }) gaps = planner.subtract(gaps, TimeRange(o.start - 10, o.end + max(10, o.breakAfter)))
            val gl = gaps.filter { it.minutes >= 25 }.toMutableList()
            while (free >= 25 && queues.isNotEmpty() && gl.isNotEmpty()) {
                val w = gl.removeAt(0)
                val st = w.start
                val len = minOf(50, free, w.end - st)
                val ps = take(day, null, len, st)
                if (ps.isEmpty()) continue
                val m = ps.sumOf { it.minutes }
                added += PlannedBlock(day, st, st + m, ps.first().subjectId, ps.first().title, ps, 10, planner.phaseOf(day, input.settings).id, 1,
                    kind = ps.first().kind, note = "دور اول")
                free -= m
                if (w.end - (st + m + 10) >= 25) gl.add(0, TimeRange(st + m + 10, w.end))
            }
            // 3) free school periods (Planner.inClassWindows) take pass-1 TEXTBOOK reading (light book work, row 53)
            val ws = runCatching { planner.inClassWindows(day, input) }.getOrDefault(emptyList())
            for (w in ws) {
                var cg = listOf(w)
                for (o in dayOut + added.filter { it.epochDay == day }) cg = planner.subtract(cg, TimeRange(o.start, o.end))
                for (g in cg.filter { it.minutes >= 15 }) {
                    if (queues.isEmpty()) break
                    val ps = take(day, null, g.minutes, g.start, textbookOnly = true)
                    if (ps.isEmpty() || ps.sumOf { it.minutes } > g.minutes) continue
                    val m = ps.sumOf { it.minutes }
                    added += PlannedBlock(day, g.start, g.start + m, ps.first().subjectId, ps.first().title, ps, 0, planner.phaseOf(day, input.settings).id, 1,
                        kind = ps.first().kind, note = IN_CLASS_NOTE)
                }
            }
        }
        // the planner's pieces on the days the pass does not reach (last two days) stay as they are
        for (n in needs.values) { n.cover += n.ahead; n.ahead = 0.0 }
        val res = mutableListOf<PlannedBlock>()
        for ((i, b) in out.withIndex()) {
            if (i in removedPkg) continue
            val rp = replaced[i]
            if (rp != null) { res += rp; continue }
            val changed = b.portions.indices.any { cur[i][it] != b.portions[it].minutes } || refill.containsKey(i)
            if (!changed) { res += b; continue }
            val ps = b.portions.withIndex().filter { (pi, _) -> cur[i][pi] > 0 }.map { (pi, p) ->
                if (cur[i][pi] == p.minutes) p else p.copy(minutes = cur[i][pi], fraction = p.fraction * cur[i][pi] / p.minutes.coerceAtLeast(1)) } + refill[i].orEmpty()
            if (ps.isEmpty()) continue
            val f = ps.first()
            res += b.copy(portions = ps, end = b.start + ps.sumOf { it.minutes }, split = emptyList(),
                subjectId = if (b.portions.first().minutes == cur[i][0]) b.subjectId else f.subjectId, title = if (b.portions.first().minutes == cur[i][0]) b.title else f.title,
                kind = if (b.portions.first().minutes == cur[i][0]) b.kind else f.kind)
        }
        res += added
        val left = needs.values.sumOf { max(0.0, it.open) }
        val lessonsLeft = needs.values.filter { it.open >= 1.0 }.mapNotNull { n -> n.bookId?.let { "$it:${n.lessonN}" } }.toSet().size
        if (System.getProperty("konkur.pfdiag") != null) {
            val why = HashMap<String, Double>()
            val leftKeys = needs.values.filter { it.open >= 1.0 }.mapNotNull { kOf(it.item.id) }.toSet()
            for (n in needs.values.filter { it.open >= 1.0 }) {
                val k = kOf(n.item.id)
                val r = when {
                    k != null && edges[k].orEmpty().any { it in leftKeys } -> "prereq: base itself not fully read"
                    n.bookId != null && n.lessonN != null && firstTestDay["${n.bookId}:${n.lessonN}"] != null -> "own lesson test already placed (row 9)"
                    else -> "ready, no slot"
                }
                why.merge("$r [${n.item.subjectId}]", n.open, Double::plus)
            }
            val s0 = input.startDay
            System.getProperty("konkur.pfsubj")?.let { sj -> println("PULLDIAG chain $sj " + allKeys.filter { data.bookById[it.substringBefore(':')]?.subjectId == sj }.sortedBy { catalog.indexOfFirst { c -> kOf(c.id) == it } }
                .joinToString(" ") { k -> "$k:f${keyFinish[k]?.let { if (it == Long.MIN_VALUE) "-" else (it / 8 / 2000 - s0).toString() }}/t${baseTests[k]?.let { it / 8 / 2000 - s0 }}${if (k in mixed) "M" else ""}${if (k in hardBases) "H" else ""}" }) }
            println("PULLDIAG items " + needs.values.filter { it.open >= 1.0 }.joinToString("; ") { n -> val k = kOf(n.item.id)
                "${n.item.id} ${n.open.roundToInt()}/${n.total.roundToInt()} dl d${n.deadline - s0} last d${lastAt[n.item.id]?.let { it / 8 / 2000 - s0 }} bases " +
                    edges[k].orEmpty().joinToString(",") { r -> "$r@d${keyFinish[r]?.let { if (it == Long.MIN_VALUE) "-" else (it / 8 / 2000 - s0).toString() }}${if (r in hard[k].orEmpty()) "H(t d" + (baseTests[r]?.let { it / 8 / 2000 - s0 }) + ")" else ""}" } })
            println("PULLDIAG grown $grown′ relayed tests $relayed (into reading slots $relayedRead) vacated-unfilled ${lostVac}′ placed ${placed.roundToInt()}′ unplaced0 ${unplaced0.roundToInt()}′ left ${left.roundToInt()}′: " + why.entries.sortedByDescending { it.value }.joinToString("; ") { "${it.key} ${it.value.roundToInt()}′" })
        }
        return res.sortedWith(compareBy({ it.epochDay }, { it.start })) to PassFirst.Report(unplaced0.roundToInt(), placed.roundToInt(), left.roundToInt(), lessonsLeft)
    }
}
