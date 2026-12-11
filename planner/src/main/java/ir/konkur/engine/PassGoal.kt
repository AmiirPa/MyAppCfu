package ir.konkur.engine

import kotlin.math.min

/**
 * Integration (MyAppCfu): «۳ تا ۴ دور کامل همه‌ی کتاب‌ها» — passes 2..[Planner.passGoalOf] of every lesson are read in full
 * before the lesson's exam (its امتحان نهایی day when the book has one, else the Konkur), whenever the student's hours allow.
 *
 * The planner lays pass 1 first and later passes «only in the time left»; at 6–8 h/day that left most pass-2/3 reading
 * unplaced while optional extra practice (pass ≥ 9: extra booklet tests «px:/ct:», their analyses, تورق skims «sk:») filled the
 * days. This step gives those extra-practice minutes to the missing pass-k reading, pass 2 before pass 3 before pass 4:
 *  - only portions of pass ≥ 9 are taken, and a lesson's own late spaced reviews (≥ 35 days: re-reading the lesson in pass k is
 *    that review) for that lesson's pass-k reading (never pass-1 reading, spaced reviews «rv:», lesson tests «tt:» and their analyses,
 *    the daily timed practice «dp:», mock exams, the consolidation sessions «مرور/تست درس‌های قبل», the week-2 «آشنایی» «ft:», nor the last-14-days تورق);
 *  - a lesson's pass k goes only on a day after its pass k−1 is fully read, and before its deadline;
 *  - each taken portion keeps its block, start and minutes (no day changes length, nothing overlaps).
 * What still does not fit stays unscheduled and is reported by the plan's own pass shares and feasibility line — never hidden.
 */
object PassGoal {
    private val READ = setOf(TaskKind.READ_TEXTBOOK)

    private class Need(val item: ItemInfo, var left: Double, val bookId: String, val lessonN: Int, val pass: Int, val deadline: Long, val rank: Int)

    /** a late spaced review (≥ [LATE_REVIEW] days) of a lesson: its own pass-k reading IS that review, so it may take its minutes */
    const val LATE_REVIEW = 35
    fun lateReviewOf(p: Portion): String? {
        if (p.kind != TaskKind.REVIEW || !p.itemId.startsWith("rv:rd:") || (p.reviewInterval ?: 0) < LATE_REVIEW || p.itemId !in lastRv) return null
        val s = p.itemId.split(':'); return if (s.size >= 4) s[2] + ":" + s[3] else null
    }

    private var lastRv: Set<String> = emptySet()
    private val HEAVY = mapOf("math" to 9, "arabic" to 8, "literature" to 7, "philosophy_logic" to 6, "economy" to 5, "sociology" to 3, "psychology" to 3, "history" to 2, "geography" to 1)
    private fun heavy(sid: String?) = HEAVY[sid] ?: 4

    fun donor(p: Portion, day: Long, kd: Long): Boolean = lateReviewOf(p) != null || p.pass >= 9 && p.session != "tests_prev" && p.session != "review_prev" && !p.itemId.startsWith("ft:") && !p.itemId.startsWith("dp:") && !p.itemId.startsWith("an:dp:") &&
            p.kind != TaskKind.MOCK_EXAM && !(day >= kd - 14 && (p.itemId.startsWith("sk:") || p.kind == TaskKind.SKIM))

    /**
     * Pass 1 is the floor (100 % of the lessons): first-pass reading the planner could not finish (a chain read late, the
     * day's room taken) takes, on a day after its prerequisites and its own earlier pieces are read and before the Konkur,
     * the minutes of extra practice, late reviews or a later pass (2..8) — later passes give way to pass 1. Nothing moves
     * that a dependent lesson already relies on: an unfinished lesson has no dependent reading in the plan
     * ([PrereqOrder.violations] counts one as a violation), so its remainder may go anywhere after its own prerequisites.
     */
    private fun fillPass1(planner: Planner, input: PlanInput, catalog: List<ItemInfo>, out: MutableList<PlannedBlock>, kd: Long, exclude: Set<String> = emptySet()) {
        val data = planner.studyData
        val got = HashMap<String, Double>(); val lastDay = HashMap<String, Long>()
        for (b in out) if (!b.optional) for (p in b.portions) if (PrereqOrder.isFirstRead(p)) {
            got[p.itemId] = (got[p.itemId] ?: 0.0) + p.minutes; lastDay[p.itemId] = maxOf(lastDay[p.itemId] ?: Long.MIN_VALUE, b.epochDay) }
        val left = catalog.filter { PrereqOrder.isFirstRead(it) && PrereqOrder.key(data, it.id) != null }.mapNotNull { i ->
            val total = i.minutes * (1.0 - (input.progress[i.id]?.done ?: 0.0)).coerceIn(0.0, 1.0)
            val l = total - (got[i.id] ?: 0.0); if (l >= 1.0 && PrereqOrder.key(data, i.id) !in exclude) i to l else null }.toMap(LinkedHashMap())
        if (left.isEmpty()) return
        val fin = PrereqOrder.finishDays(data, catalog, out, input.progress)
        val edges = PrereqOrder.edges(data, fin.keys)
        val catIdx = catalog.withIndex().associate { it.value.id to it.index }
        val readyAt = left.keys.associateWith { i ->
            val k = PrereqOrder.key(data, i.id)!!
            val pre = edges[k].orEmpty().maxOfOrNull { r -> fin[r] ?: Long.MAX_VALUE } ?: Long.MIN_VALUE
            // a prerequisite still unfinished itself: wait for it (it is in [left] too and is placed first, in catalog order)
            maxOf(if (pre == Long.MAX_VALUE) Long.MAX_VALUE else pre + 1, lastDay[i.id] ?: Long.MIN_VALUE)
        }.toMutableMap()
        val doneNow = HashMap<String, Long>()
        // a remainder never goes on or after the first reading day of a lesson that needs it
        val firstDay = HashMap<String, Long>()
        for (b in out) for (p in b.portions) if (PrereqOrder.isFirstRead(p)) PrereqOrder.key(data, p.itemId)?.let { k -> if ((firstDay[k] ?: Long.MAX_VALUE) > b.epochDay) firstDay[k] = b.epochDay }
        val dependents = HashMap<String, MutableList<String>>()
        edges.forEach { (k, rs) -> rs.forEach { dependents.getOrPut(it) { mutableListOf() } += k } }
        val before = left.keys.associateWith { i -> dependents[PrereqOrder.key(data, i.id)!!].orEmpty().mapNotNull { firstDay[it] }.minOrNull() ?: Long.MAX_VALUE }
        fun donor1(p: Portion, day: Long) = donor(p, day, kd) || (p.pass in 2..8 && !p.itemId.startsWith("ft:"))
        for (i in out.indices) {
            if (left.values.none { it >= 1.0 }) break
            val b = out[i]
            if (b.optional || b.epochDay >= kd || b.note == IN_CLASS_NOTE || b.portions.none { donor1(it, b.epochDay) }) continue
            // prerequisites completed by this step count from the day they complete
            for ((it0, _) in left) if (readyAt[it0] == Long.MAX_VALUE) {
                val k = PrereqOrder.key(data, it0.id)!!
                val pre = edges[k].orEmpty().map { r -> doneNow[r] ?: fin[r] ?: Long.MAX_VALUE }
                if (pre.all { it != Long.MAX_VALUE }) readyAt[it0] = maxOf((pre.maxOrNull() ?: Long.MIN_VALUE) + 1, lastDay[it0.id] ?: Long.MIN_VALUE)
            }
            val newPs = ArrayList<Portion>(); var changed = false
            for (p in b.portions) {
                if (!donor1(p, b.epochDay)) { newPs += p; continue }
                var room = p.minutes.toDouble()
                val fills = ArrayList<Portion>()
                for ((it0, l) in left.entries.sortedBy { catIdx[it.key.id] ?: 0 }) {
                    if (room < 1.0 || fills.size >= 3) break
                    if (l < 1.0 || (readyAt[it0] ?: Long.MAX_VALUE) > b.epochDay || b.epochDay >= before.getValue(it0)) continue
                    // +2′ margin: the later lay-out (breaks, Tidy) may round a piece down by a minute or two
                    val m = kotlin.math.ceil(min(room, l + 2.0) - 1e-9).toInt().coerceAtLeast(1)
                    val s = it0.id.split(':')
                    fills += Portion(it0.id, it0.kind, it0.subjectId, Fa.text(it0.title), PrereqOrder.ORDER_LABEL, m, (m / it0.minutes).coerceIn(0.0, 1.0), 1,
                        bookId = s.getOrNull(1)?.takeIf { data.bookById.containsKey(it) }, lessonN = s.getOrNull(2)?.toIntOrNull())
                    left[it0] = l - m; room -= m
                    if (left.getValue(it0) < 1.0) { val k = PrereqOrder.key(data, it0.id)!!
                        if (catalog.filter { PrereqOrder.isFirstRead(it) && PrereqOrder.key(data, it.id) == k }.all { (left[it] ?: 0.0) < 1.0 }) doneNow[k] = b.epochDay }
                }
                if (fills.isEmpty()) { newPs += p; continue }
                val used = fills.sumOf { it.minutes }
                if (used < p.minutes) newPs += p.copy(minutes = p.minutes - used, fraction = p.fraction * (p.minutes - used) / p.minutes)
                newPs.addAll(0.coerceAtLeast(newPs.size - (if (used < p.minutes) 1 else 0)), fills)
                changed = true
            }
            if (changed) { val f = newPs.first(); out[i] = if (f === b.portions.first()) b.copy(portions = newPs, split = emptyList())
                else b.copy(portions = newPs, subjectId = f.subjectId, title = f.title, kind = f.kind, split = emptyList()) }
        }
    }

    fun apply(planner: Planner, input: PlanInput, catalog: List<ItemInfo>, blocks: List<PlannedBlock>): List<PlannedBlock> {
        val goal = planner.passGoalOf(input.settings)
        if (goal < 2) return blocks
        val data = planner.studyData
        val kd = planner.konkurDay(input.settings)
        val exam = input.settings.finalExamDates.mapNotNull { (k, v) -> JalaliDate.parseOrNull(v)?.let { k to it.toEpochDay() } }.toMap()
        val out = blocks.sortedWith(compareBy({ it.epochDay }, { it.start })).toMutableList()
        // only the LAST spaced review of a lesson's chain may give way (the chain before it keeps its exact due days)
        lastRv = out.flatMap { it.portions }.filter { it.itemId.startsWith("rv:rd:") && it.reviewInterval != null }
            .groupBy { it.itemId.substringBeforeLast(':') }.values.mapNotNull { l -> l.maxByOrNull { it.reviewInterval!! }?.itemId }.toSet()
        val changedIdx = HashSet<Int>()
        val catIdx = catalog.withIndex().associate { it.value.id to it.index }
        // placed minutes per item (before its deadline) and the day each item's reading completes
        fun scan(): Pair<Map<String, Double>, Map<String, Long>> {
            val got = HashMap<String, Double>(); val doneDay = HashMap<String, Long>()
            val need = catalog.associate { it.id to it.minutes * (1.0 - (input.progress[it.id]?.done ?: 0.0)).coerceIn(0.0, 1.0) }
            need.filterValues { it < 1.0 }.keys.forEach { doneDay[it] = Long.MIN_VALUE }
            for (b in out) if (!b.optional) for (p in b.portions) {
                if (doneDay.containsKey(p.itemId)) continue
                val n = need[p.itemId] ?: continue
                val g = (got[p.itemId] ?: 0.0) + p.minutes; got[p.itemId] = g
                if (g >= n - 1.0) doneDay[p.itemId] = b.epochDay
            }
            return got to doneDay
        }
        // kept only when it adds no prerequisite-order problem of its own (compared pair by pair, not by count)
        fun pairs() = PrereqOrder.violations(data, catalog, out, input.progress).map { it.substringBefore(" (") }.toSet()
        val v0 = pairs()
        val snap = out.toList()
        // a lesson whose remainder would add a problem is left out and the fill runs again (at most 4 rounds)
        val exclude = HashSet<String>()
        for (round in 0 until 4) {
            fillPass1(planner, input, catalog, out, kd, exclude)
            val bad = pairs() - v0
            if (bad.isEmpty()) break
            out.clear(); out.addAll(snap)
            bad.forEach { v -> v.removePrefix("").split(" ← ").forEach { exclude += it.removePrefix("check ").trim() } }
            if (round == 3) break
        }
        for (k in 2..goal) {
            val (got, doneDay) = scan()
            val needs = catalog.filter { it.pass == k && it.kind in READ && it.id.startsWith("rd:") }.mapNotNull { it0 ->
                val s = it0.id.split(':'); if (s.size < 4) return@mapNotNull null
                val bookId = s[1]; val n = s[2].toIntOrNull() ?: return@mapNotNull null
                if (!data.bookById.containsKey(bookId)) return@mapNotNull null
                val total = it0.minutes * (1.0 - (input.progress[it0.id]?.done ?: 0.0)).coerceIn(0.0, 1.0)
                val left = total - (got[it0.id] ?: 0.0)
                if (left < 1.0) return@mapNotNull null
                Need(it0, left, bookId, n, k, min(exam[bookId] ?: kd, kd), catIdx[it0.id] ?: 0)
            }.toMutableList()
            if (needs.isEmpty()) continue
            // a lesson's pass k may start the day after its pass k−1 reading is complete
            fun readyDay(n: Need): Long {
                val prev = if (k == 2) catalog.filter { it.pass <= 1 && it.kind in setOf(TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER, TaskKind.VIDEO) && PrereqOrder.key(data, it.id) == "${n.bookId}:${n.lessonN}" }.map { it.id }
                    else listOf("rd:${n.bookId}:${n.lessonN}:${k - 1}")
                if (prev.isEmpty()) return Long.MIN_VALUE
                return prev.maxOf { doneDay[it] ?: Long.MAX_VALUE }.let { if (it == Long.MAX_VALUE || it == Long.MIN_VALUE) it else it + 1 }
            }
            val ready = needs.associateWith { readyDay(it) }
            val queue = needs.filter { ready.getValue(it) != Long.MAX_VALUE }.sortedWith(compareBy({ it.deadline }, { it.rank }))
            if (queue.isEmpty()) continue
            for (i in out.indices) {
                val b = out[i]
                if (b.optional || b.epochDay >= kd || b.minutes < 40 || b.note == IN_CLASS_NOTE) continue
                if (b.portions.none { donor(it, b.epochDay, kd) }) continue
                // the day keeps «heavy subjects first»: a later slot takes no subject heavier than the day's first study block
                val dayFirst = out.filter { o -> o.epochDay == b.epochDay && !o.optional && o.subjectId != null && o.portions.any { it.kind.isMainStudy } }.minByOrNull { it.start }
                val laterMain = out.any { o -> o.epochDay == b.epochDay && !o.optional && o.start > b.start && o.portions.any { it.kind.isMainStudy } }
                val cap = if (dayFirst == null || dayFirst.start >= b.start || laterMain) Int.MAX_VALUE else heavy(dayFirst.subjectId)
                val newPs = ArrayList<Portion>()
                var changed = false
                for (p in b.portions) {
                    if (!donor(p, b.epochDay, kd)) { newPs += p; continue }
                    var room = p.minutes.toDouble()
                    val fills = ArrayList<Portion>()
                    val own = lateReviewOf(p)
                    // the donor's own subject first (every subject keeps its weekly presence and the day keeps its heavy/light order)
                    val ordered = queue.filter { it.item.subjectId == p.subjectId } + queue.filter { it.item.subjectId != p.subjectId }
                    for (n in ordered) {
                        if (room < 5 || fills.size >= 3) break
                        if (own != null && own != "${n.bookId}:${n.lessonN}") continue
                        if (heavy(n.item.subjectId) > cap) continue
                        if (n.left < 1.0 || ready.getValue(n) > b.epochDay || n.deadline <= b.epochDay) continue
                        val m = min(room, n.left).toInt().coerceAtLeast(1)
                        fills += Portion(n.item.id, n.item.kind, n.item.subjectId, Fa.text(n.item.title), (when (k) { 2 -> "دور دوم"; 3 -> "دور سوم"; 4 -> "دور چهارم"; else -> "دور پنجم" }) + " · خواندن کامل درس پیش از امتحان", m,
                            (m / n.item.minutes).coerceIn(0.0, 1.0), k, bookId = n.bookId, lessonN = n.lessonN)
                        n.left -= m; room -= m
                    }
                    if (fills.isEmpty()) { newPs += p; continue }
                    // the portion's leftover minutes (< 5′ or no ready reading) stay with the last reading piece: the block keeps its length
                    val used = fills.sumOf { it.minutes }
                    if (used < p.minutes) { val l = fills.last(); fills[fills.lastIndex] = l.copy(minutes = l.minutes + (p.minutes - used)) }
                    newPs += fills; changed = true
                }
                if (changed) {
                    val f = newPs.first()
                    out[i] = if (f === b.portions.first()) b.copy(portions = newPs, split = emptyList())
                        else b.copy(portions = newPs, subjectId = f.subjectId, title = f.title, kind = f.kind, split = emptyList())
                }
                if (changed) changedIdx += i
            }
        }
        // a block that became reading keeps a ≥ 5′ break before it (0′ joins are only test → its analysis)
        for (i in changedIdx.sorted()) {
            val b = out[i]
            if (b.kind == TaskKind.ANALYSIS) continue
            val prev = out.withIndex().filter { (j, o) -> j != i && !o.optional && o.epochDay == b.epochDay && o.end <= b.start }.maxByOrNull { it.value.end }?.value ?: continue
            val gap = b.start - prev.end
            if (gap >= 5 || prev.kind == TaskKind.MOCK_EXAM || b.minutes < 45) continue
            val cut = 5 - gap
            val last = b.portions.last()
            // only a later-pass piece this step placed gives the minutes (never a first reading, a review or a test)
            if (last.minutes <= cut + 1 || last.pass < 2 || last.pass >= 9 || last.kind != TaskKind.READ_TEXTBOOK) continue
            out[i] = b.copy(start = b.start + cut, portions = b.portions.dropLast(1) + last.copy(minutes = last.minutes - cut), split = emptyList())
        }
        return out
    }
}
