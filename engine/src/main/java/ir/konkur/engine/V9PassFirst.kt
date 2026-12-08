package ir.konkur.engine

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * v9 «دور اول کامل، کف برنامه» (the user, 2026-12-02): with the student's own daily hours ([PlanSettings.dailyMinutes]) or
 * [PlanSettings.passFirst], the first reading (textbook, helper, video, foundation) of EVERY lesson is the floor.
 *
 * After the planner and the coverage guard, every first-pass reading minute that is still unscheduled is placed, in
 * catalog (= lesson) order per subject, before its deadline (the Konkur; a نهایی-only book: its own exam day):
 *  1. into the slots of flexible work — «آشنایی سریع» (sk:), extra booklet practice (pass ≥ 9), drills, mini tests,
 *     weekly / monthly reviews, error notebook, the daily timed practice (dp:), second-pass تشریحی / reviews —
 *     earliest first, so the reading runs early;
 *  2. into the day's unused budget (after the day's last block, inside its study windows).
 * What still does not fit is reported in [Report.leftMinutes] (shown on «چقدر جا می‌شود؟»), never hidden.
 * More hours = more slots and more free budget, so the first pass can only grow with the hours.
 */
object PassFirst {
    data class Report(val neededMinutes: Int, val placedMinutes: Int, val leftMinutes: Int, val lessonsLeft: Int)

    private val READ = setOf(TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER, TaskKind.VIDEO, TaskKind.PREREQ)
    private val LIGHT = setOf(TaskKind.MINI_TEST, TaskKind.WEEKLY_REVIEW, TaskKind.MONTHLY_REVIEW, TaskKind.DRILL, TaskKind.ERROR_NOTEBOOK, TaskKind.SKIM)

    fun active(s: PlanSettings): Boolean = s.dailyMinutes != null || s.passFirst

    /** a block whose minutes may go to first-pass reading */
    fun flexible(b: PlannedBlock): Boolean = !b.optional && b.portions.isNotEmpty() && b.portions.all { p ->
        p.kind in LIGHT || p.itemId.startsWith("dp:") || p.itemId.startsWith("sk:") || p.pass >= 9 ||
            (p.pass >= 2 && (p.kind == TaskKind.TASHRIHI || p.kind == TaskKind.REVIEW || p.kind.isTest || p.kind == TaskKind.ANALYSIS))
    }

    private val EXTRA = setOf(TaskKind.MINI_TEST, TaskKind.DRILL, TaskKind.ERROR_NOTEBOOK)
    /** v9 row 51: the only work pass-1 reading may replace — extra practice (mini tests, drills, the error notebook,
     *  extra booklet practice), never a spaced / weekly review, the daily timed practice, a lesson test or pass ≥ 2 */
    // v9 engine3 (main 20:23, pass 1 first): while pass-1 reading is missing, the daily timed practice («dp:», with its analysis)
    // is extra practice too and gives its minutes to pass 1; spaced / weekly reviews and lesson tests are never taken
    // v9 engine4 (main 21:08, the user decided: pass 1 must fit the whole syllabus): while pass-1 reading is short it may also take
    // the weekly / monthly review, «آزمونک» mini tests, drills and the «آشنایی» / تورق skims (sk:). Still protected: spaced
    // reviews (rv:), the per-lesson tests (tt:, 1–3 days after the reading) and their analyses, passes ≥ 2. Two skims stay
    // (rules of earlier user decisions, see [protectedSkim]): the final تورق of the last 14 days and the week-2 «آشنایی» (ft:).
    private val TAKE = setOf(TaskKind.WEEKLY_REVIEW, TaskKind.MONTHLY_REVIEW, TaskKind.SKIM)
    fun fillable(b: PlannedBlock, konkurDay: Long = Long.MAX_VALUE): Boolean = !b.optional && b.portions.isNotEmpty() && !protectedSkim(b, konkurDay) &&
        b.portions.all { p -> p.kind in EXTRA || p.pass >= 9 || p.itemId.startsWith("dp:") || p.itemId.startsWith("an:dp:") ||
            ((p.kind in TAKE || p.itemId.startsWith("sk:")) && !p.itemId.startsWith("rv:") && !p.itemId.startsWith("tt:") && !p.itemId.startsWith("an:tt:")) }
    /** the last 14 days' تورق (PlannerV2Test.passesAndPhases, plan phase «تورق» before the Konkur) and the week-2 «آشنایی» of a
     *  subject the first two weeks would otherwise not touch (v7 rule, V7Test.everySubjectInWeeksOneAndTwo) are not taken */
    fun protectedSkim(b: PlannedBlock, konkurDay: Long): Boolean = b.portions.any { it.itemId.startsWith("ft:") } ||
        (b.epochDay >= konkurDay - 14 && b.portions.any { it.itemId.startsWith("sk:") || it.kind == TaskKind.SKIM })

    /**
     * The planner rounds each reading portion to whole minutes, so a lesson it «finished» can be 1–3′ short of the
     * catalog minutes. Such a rounding remainder (≤ 3′ and ≤ 4 % of the item) joins the item's LAST planned portion
     * (that block grows by it) instead of becoming a separate piece days later — which used to push the lesson's
     * reading end (and its 1–3 day test window) and every lesson that needs it.
     */
    fun topUp(catalog: List<ItemInfo>, blocks: List<PlannedBlock>, progress: Map<String, ItemProgress>, konkurDay: Long, capOf: (Long) -> Int = { Int.MAX_VALUE }): List<PlannedBlock> {
        val got = HashMap<String, Double>()
        val last = HashMap<String, Pair<Int, Int>>()
        val sorted = blocks.sortedWith(compareBy({ it.epochDay }, { it.start }))
        for ((bi, b) in sorted.withIndex()) if (b.epochDay < konkurDay) for ((pi, p) in b.portions.withIndex()) if (p.pass <= 1 && p.kind in READ && !p.itemId.startsWith("dp:")) {
            got[p.itemId] = (got[p.itemId] ?: 0.0) + p.minutes; last[p.itemId] = bi to pi }
        val out = sorted.toMutableList()
        for (i in catalog) {
            if (i.pass > 1 || i.kind !in READ || i.id.startsWith("dp:")) continue
            val g = got[i.id] ?: continue
            val left = i.minutes * (1.0 - (progress[i.id]?.done ?: 0.0)).coerceIn(0.0, 1.0) - g
            // v9 engine4 (row 9: a 2′ tail of a 44′ lesson was placed 2 days after its lesson test): ≤ 3′, or ≤ 5′ and ≤ 8 %
            if (left < 0.5 || (left > 3.0 && (left > 5.0 || left > 0.08 * i.minutes))) continue
            val (bi, pi) = last.getValue(i.id)
            val add = kotlin.math.ceil(left).toInt()
            val b = out[bi]
            // v9 B (I1 s0 120′ d148: a 2′ top-up put a full 120′ day at 122′): the day keeps its available minutes — with no room
            // the remainder is left to PassFirst, which places it inside a free slot like any other pass-1 minute
            if (out.filter { it.epochDay == b.epochDay && !it.optional }.sumOf { it.minutes } + add > capOf(b.epochDay)) continue
            val ps = b.portions.toMutableList(); ps[pi] = ps[pi].let { it.copy(minutes = it.minutes + add, fraction = (it.fraction + add / i.minutes).coerceAtMost(1.0)) }
            // v9 engine2 (row 53b): an in-class block keeps its class period — it grows backwards into the break before it
            if (b.note == IN_CLASS_NOTE) {
                val ns = b.start - add
                val clash = out.any { o -> o !== b && o.epochDay == b.epochDay && !o.optional && o.end > ns - 5 && o.start < b.start }
                // only after an earlier in-class block of the same period (never before the period's start)
                val inside = out.any { o -> o !== b && o.epochDay == b.epochDay && o.note == IN_CLASS_NOTE && o.end <= ns - 5 && o.end >= b.start - 60 }
                if (clash || !inside) continue
                out[bi] = b.copy(portions = ps, start = ns)
            } else out[bi] = b.copy(portions = ps, end = b.end + add)
        }
        return out
    }

    private class Need(val item: ItemInfo, var left: Double, val bookId: String?, val lessonN: Int?, val deadline: Long)

    fun apply(planner: Planner, input: PlanInput, catalog: List<ItemInfo>, blocks: List<PlannedBlock>): Pair<List<PlannedBlock>, Report> {
        val kd = planner.konkurDay(input.settings)
        val data = planner.studyData
        val got = HashMap<String, Double>()
        for (b in blocks) if (b.epochDay < kd) for (p in b.portions) got[p.itemId] = (got[p.itemId] ?: 0.0) + p.minutes
        input.progress.forEach { (id, pr) -> catalog.firstOrNull { it.id == id }?.let { got[id] = (got[id] ?: 0.0) + it.minutes * pr.done } }
        val exam = input.settings.finalExamDates.mapNotNull { (k, v) -> JalaliDate.parseOrNull(v)?.let { k to it.toEpochDay() } }.toMap()
        // v9 engine2: the lesson's video is part of its first reading (PrereqOrder counts it), so it is placed too —
        // otherwise a lesson «finished» here without its video lets the next lesson start before its base is fully read
        val needs = catalog.filter { it.pass <= 1 && it.kind in READ && !it.id.startsWith("dp:") }.mapNotNull { it0 ->
            val left = it0.minutes - (got[it0.id] ?: 0.0)
            if (left < 1.0) return@mapNotNull null
            val parts = it0.id.split(':')
            val bookId = parts.getOrNull(1)?.takeIf { data.bookById.containsKey(it) }
            val lessonN = parts.getOrNull(2)?.toIntOrNull()
            val finalOnly = data.subjectById[it0.subjectId]?.let { planner.isFinalOnly(it, input.profile.target) } == true
            val dl = if (finalOnly && bookId != null) (exam[bookId] ?: kd) else kd
            Need(it0, left, bookId, lessonN, dl)
        }
        val needed = needs.sumOf { it.left }.roundToInt()
        if (needs.isEmpty()) return blocks to Report(0, 0, 0, 0)
        val imp = blocks.flatMap { it.portions }.filter { it.importance > 0 }.associate { it.itemId to it.importance }
        val queues = needs.groupBy { it.item.subjectId }.mapValues { ArrayDeque(it.value) }.toMutableMap()
        fun coef(sid: String) = data.subjectById[sid]?.coefficient ?: 1.0
        // v9: «کتاب‌ها پیشم نیست» / book bag — a reading that needs the paper book only where the book is
        val placeCache = HashMap<Long, Place>()
        fun bookOk(day: Long, n: Need): Boolean = PrereqOrder.bookOk(planner, input, day, n.item.kind, n.bookId, placeCache)
        // v9 (hard, start-based): a reading goes into a slot only when every prerequisite is fully read BEFORE that slot
        // (a data-hard lesson base: on an earlier day, so its lesson test fits in between), and after the item's own
        // pieces already planned — so PrereqOrder has nothing to re-sequence and the planner's readings (and the lesson
        // tests it placed 1–3 days after them) stay where they are
        val keyOf = HashMap<String, String?>()
        fun kOf(id: String) = keyOf.getOrPut(id) { PrereqOrder.key(data, id) }
        // v9 engine5: only lessons that have a first reading in this plan constrain (as in [PrereqOrder.violations] and the planner's
        // prereqDone); a lesson outside the plan (e.g. not in the نهایی scope) used to block its whole book chain for ever (PFDIAG
        // «base never read»: فارسی ۱۱ درس ۵ ← درس ۴ …)
        val allKeys = catalog.filter { PrereqOrder.isFirstRead(it) }.mapNotNull { kOf(it.id) }.toSet()
        val edges = PrereqOrder.edges(data, allKeys)
        val hard = PrereqOrder.hardLessonEdges(data)
        val keyFinish = HashMap<String, Long>()
        PrereqOrder.finishOrds(data, catalog, blocks, input.progress).forEach { (k, v) -> if (v != null) keyFinish[k] = v }
        val openByKey = needs.groupBy { kOf(it.item.id) }.filterKeys { it != null }.mapValues { it.value.toMutableList() }
        openByKey.keys.forEach { keyFinish.remove(it) }
        // v10 (fix 2): the same-day «چک فوری» replaces «the base's lesson test first»
        val baseChecks = HashMap(PrereqOrder.checkOrds(blocks))
        val baseTests = PrereqOrder.testOrds(blocks)
        val hardBaseKeys = hard.values.flatten().toSet()
        // row 9: a lesson's first-pass reading never continues on/after the day of its own (earliest) lesson test
        val firstTestDay = HashMap<String, Long>()
        for (b in blocks) for (p in b.portions) if (p.itemId.startsWith("tt:") && p.pass <= 1 && p.kind == TaskKind.TEST_TALIFI) {
            val q = p.itemId.split(':'); if (q.size >= 3) { val k = q[1] + ":" + q[2]; if ((firstTestDay[k] ?: Long.MAX_VALUE) > b.epochDay) firstTestDay[k] = b.epochDay } }
        val lastAt = HashMap<String, Long>()
        for (b in blocks) for ((pi, p) in b.portions.withIndex()) if (p.pass <= 1 && p.kind in READ) {
            val o = (b.epochDay * 2000 + b.start) * 8 + min(pi, 7); if ((lastAt[p.itemId] ?: Long.MIN_VALUE) < o) lastAt[p.itemId] = o }
        fun readyAt(n: Need, day: Long, o: Long): Boolean {
            if ((lastAt[n.item.id] ?: Long.MIN_VALUE) >= o) return false
            if (n.bookId != null && n.lessonN != null && (firstTestDay["${n.bookId}:${n.lessonN}"] ?: Long.MAX_VALUE) <= day) return false
            val k = kOf(n.item.id) ?: return true
            for (r in edges[k].orEmpty()) { val f = keyFinish[r] ?: return false
                if (f >= o) return false
                // v10 (fix 2): a data-hard base read today is enough once its «چک فوری» is placed before this slot; else an earlier day
                if (r in hard[k].orEmpty() && f != Long.MIN_VALUE && f / 8 / 2000 >= day && (baseChecks[r] ?: Long.MAX_VALUE) >= o) return false }
            return true
        }
        fun take(day: Long, prefer: String?, minutes: Int, start: Int = 0, textbookOnly: Boolean = false): List<Portion> {
            val out = mutableListOf<Portion>()
            var room = minutes.toDouble()
            val base = (day * 2000 + start) * 8
            while (room >= 5) {
                val o = base + out.size
                // in class (row 53, light book work): only the next textbook reading of a subject
                fun head(q: ArrayDeque<Need>) = q.firstOrNull { it.deadline > day && bookOk(day, it) && readyAt(it, day, o) }?.takeIf { !textbookOnly || it.item.kind == TaskKind.READ_TEXTBOOK }
                val sid = (prefer?.takeIf { s -> queues[s]?.let { head(it) } != null })
                    ?: queues.filter { (_, q) -> head(q) != null }.maxByOrNull { (s, q) -> q.sumOf { it.left } * coef(s) / max(1.0, (q.first().deadline - day).toDouble()) }?.key
                    ?: break
                val q = queues[sid]!!
                val n = head(q) ?: break
                // v9 engine4 (I1, I5): whole minutes, never more than the slot's room, and the need counts exactly what is placed
                // (a rounded-down piece used to mark a lesson «finished» 1′ short, so the next lesson could start before it)
                val m = min(kotlin.math.floor(room + 1e-9), kotlin.math.ceil(n.left - 1e-9)).toInt()
                if (m < 1) break
                out += Portion(n.item.id, n.item.kind, sid, Fa.text(n.item.title), "دور اول · ادامه‌ی خواندن همین درس", m,
                    (m / n.item.minutes).coerceIn(0.0, 1.0), 1, bookId = n.bookId, lessonN = n.lessonN, importance = imp[n.item.id] ?: 2)
                n.left -= m; room -= m
                lastAt[n.item.id] = o
                if (n.left < 0.5) { q.remove(n)
                    val k = kOf(n.item.id)
                    if (k != null) { val l = openByKey[k]; l?.remove(n); if (l.isNullOrEmpty()) { keyFinish[k] = o
                        // v10 (fix 2): a finished hard base gets its «چک فوری» in the same slot when it fits
                        if (k in hardBaseKeys && baseChecks[k] == null && room >= 6) {
                            val cm = min(9, room.toInt())
                            out += Portion("ck:$k", TaskKind.TEST_TALIFI, sid, Fa.text(n.item.title) + " — چک فوری", "چک فوری همان روز: ۶ سؤال کوتاه از همین درس، بدون کتاب", cm,
                                1.0, 1, tests = 6, bookId = n.bookId, lessonN = n.lessonN)
                            baseChecks[k] = base + out.size - 1; room -= cm
                        } } } }
                if (q.isEmpty()) queues.remove(sid)
                // v10 (fix 2): up to 3 pieces per slot (was 2)
                if (out.size >= 3) break
            }
            return out
        }
        var placed = 0.0
        val out = blocks.sortedWith(compareBy({ it.epochDay }, { it.start })).toMutableList()
        // v9 engine4 (main 22:05: pass 1 stalled behind its own prerequisite chains): ONE chronological pass over the days. The
        // old order (1: every flexible slot of the whole plan, then 2: every day's free budget, then 3: in-class) placed lesson k of
        // a chain in a slot months later, so the free time of the weeks before could no longer take lesson k+1 (a lesson starts
        // only after its base is read): 15 450′ of the 17 504′ pass-1 minutes left at 360′ were such chain waits (PFDIAG).
        // Each day, in time order: 1) its flexible slots, 2) its unused budget in the free gaps of its windows, 3) its in-class gaps.
        val added = mutableListOf<PlannedBlock>()
        val idxByDay = out.indices.groupBy { out[it].epochDay }
        for (day in input.startDay until kd - 2) {
            if (queues.isEmpty()) break
            // 1) flexible slots of the day
            for (i in idxByDay[day].orEmpty()) {
                if (queues.isEmpty()) break
                val b = out[i]
                if (!fillable(b, kd) || b.minutes < 15) continue
                val ps = take(b.epochDay, b.subjectId, b.minutes, b.start)
                if (ps.isEmpty()) continue
                val m = ps.sumOf { it.minutes }
                placed += m
                out[i] = b.copy(subjectId = ps.first().subjectId, title = ps.first().title, portions = ps, kind = ps.first().kind, end = b.start + m,
                    note = "دور اول", pass = 1)
            }
            if (queues.isEmpty() || planner.isFinalExamDay(day, input.settings)) continue
            // 2) the day's unused budget, in the free gaps of its windows (every block keeps its break and 10′ before it)
            val info = runCatching { planner.dayInfo(day, input) }.getOrNull() ?: continue
            val dayOut = idxByDay[day].orEmpty().map { out[it] }
            var free = info.budget - dayOut.filter { !it.optional }.sumOf { it.minutes }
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
                placed += m; free -= m
                if (w.end - (st + m + 10) >= 25) gl.add(0, TimeRange(st + m + 10, w.end))
            }
            // 3) v9 engine4 (main 21:09, the user: free school periods — زنگ ورزش، هنر … — are study time): the unused minutes of the
            // in-class windows (Planner.inClassWindows: timetable free periods / «وقت خواندن داخل کلاس») take pass-1 textbook reading
            val ws = runCatching { planner.inClassWindows(day, input) }.getOrDefault(emptyList())
            for (w in ws) {
                var cg = listOf(w)
                for (o in idxByDay[day].orEmpty().map { out[it] }.filter { !it.optional } + added.filter { it.epochDay == day }) cg = planner.subtract(cg, TimeRange(o.start, o.end))
                for (g in cg.filter { it.minutes >= 15 }) {
                    if (queues.isEmpty()) break
                    val ps = take(day, null, g.minutes, g.start, textbookOnly = true)
                    if (ps.isEmpty() || ps.sumOf { it.minutes } > g.minutes) continue
                    val m = ps.sumOf { it.minutes }
                    added += PlannedBlock(day, g.start, g.start + m, ps.first().subjectId, ps.first().title, ps, 0, planner.phaseOf(day, input.settings).id, 1,
                        kind = ps.first().kind, note = IN_CLASS_NOTE)
                    placed += m
                }
            }
        }
        out += added
        // diagnostics only (-Dkonkur.pfdiag): why the pass-1 minutes still left were not placed
        if (System.getProperty("konkur.pfdiag") != null) {
            val why = HashMap<String, Double>(); val ex = HashMap<String, String>()
            val endO = ((kd - 3) * 2000 + 1439) * 8L
            val leftKeys = queues.values.flatten().mapNotNull { kOf(it.item.id) }.toSet()
            for (n in queues.values.flatten()) {
                val k = kOf(n.item.id)
                val r = when {
                    n.deadline <= input.startDay + 1 -> "deadline"
                    n.bookId != null && n.lessonN != null && firstTestDay["${n.bookId}:${n.lessonN}"] != null -> "own lesson test already placed (row 9)"
                    k != null && edges[k].orEmpty().any { it in leftKeys } -> "prereq: base itself not fully read"
                    k != null && edges[k].orEmpty().any { keyFinish[it] == null } -> "prereq: base never read (not in pass-1 needs)"
                    !readyAt(n, kd - 3, endO) -> "prereq: base read but not tested / same day"
                    (input.startDay until kd - 2).none { bookOk(it, n) } -> "book never at the student's place"
                    else -> "ready, no free slot ≥ 25′ / fillable block after it became ready"
                }
                why.merge(r + " [" + n.item.kind + (if (n.deadline < kd) ", نهایی-only" else "") + "]", n.left, Double::plus); ex.putIfAbsent(r, n.item.id)
            }
            val heads = queues.values.flatten().filter { n -> val k = kOf(n.item.id); k == null || edges[k].orEmpty().none { it in leftKeys } }
            println("PFDIAG heads ${heads.size} ${heads.sumOf { it.left }.roundToInt()}′: " + heads.sortedByDescending { it.left }.take(12).joinToString("; ") { n ->
                val k = kOf(n.item.id)
                "${n.item.id} left ${n.left.roundToInt()}/${n.item.minutes.roundToInt()} dl d${n.deadline - input.startDay} bases " + edges[k].orEmpty().joinToString(",") { r ->
                    "$r fin d${keyFinish[r]?.let { it / 8 / 2000 - input.startDay }} test d${baseTests[r]?.let { it / 8 / 2000 - input.startDay }}${if (r in hard[k].orEmpty()) " HARD" else ""}" } +
                    " lastAt d${lastAt[n.item.id]?.let { it / 8 / 2000 - input.startDay }} firstTest d${n.bookId?.let { firstTestDay["$it:${n.lessonN}"] }?.let { it - input.startDay }}" })
            println("PFDIAG left ${why.values.sum().roundToInt()}′: " + why.entries.sortedByDescending { it.value }.joinToString("; ") { "${it.key} ${it.value.roundToInt()}′" } + " e.g. $ex")
            val byDay = out.groupBy { it.epochDay }
            var unused = 0; var frag = 0; var late = 0; var exam = 0
            for (day in input.startDay until kd) { val info = runCatching { planner.dayInfo(day, input) }.getOrNull() ?: continue
                val f = info.budget - byDay[day].orEmpty().filter { !it.optional }.sumOf { it.minutes }; if (f <= 0) continue
                unused += f
                if (day >= kd - 2) { late += f; continue }
                if (planner.isFinalExamDay(day, input.settings)) { exam += f; continue }
                var gaps = info.windows
                for (o in byDay[day].orEmpty()) gaps = planner.subtract(gaps, TimeRange(o.start - 10, o.end + max(10, o.breakAfter)))
                if (gaps.none { it.minutes >= 25 }) frag += f }
            println("PFDIAG unused budget ${unused}′: last 2 days $late′, نهایی exam days $exam′, no gap ≥ 25′ (fragmented) $frag′, rest ${unused - late - exam - frag}′")
        }
        val left = queues.values.sumOf { q -> q.sumOf { it.left } }.roundToInt()
        val lessonsLeft = queues.values.flatten().mapNotNull { n -> n.bookId?.let { "$it:${n.lessonN}" } }.toSet().size
        return out.sortedWith(compareBy({ it.epochDay }, { it.start })) to Report(needed, placed.roundToInt(), left, lessonsLeft)
    }
}
