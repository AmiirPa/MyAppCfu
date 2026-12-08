package ir.konkur.engine

import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * v9 checklist 9 «فاصله‌ی ۱ تا ۳ روزه بین درس و تست آن» — the planner's own lesson-test rule
 * ([Planner.placeDueLessonTests]: a reserved slot [TEST_GAP_MIN]..[TEST_GAP_MAX] days after the reading), applied once
 * more AFTER PassFirst and PrereqOrder, on the final first readings (those two steps re-sequence readings, so a test the
 * planner placed 1–3 days after the reading it knew may now sit a week later, or before its reading).
 *
 * Every pass-1 lesson-test package (tt:…:1 and its analysis an:tt:…:1, in pure test / analysis blocks) that is outside
 * its window, on/before its reading, on a نهایی exam day, or after the start of a lesson that needs it (data-hard
 * edge: a base is read AND tested before its dependent starts) is taken out; its time becomes a free slot. Then, in
 * reading order (earliest reading first), each package goes to the first day of its window that has
 *  1. a freed test slot (any subject; the time is the student's, the content follows the reading), else
 *  2. free time inside the day's study windows (windows minus every block and its break) within the day's budget, else
 *  3. a flexible block (mixed review tests, pass ≥ 2 work, booklet practice — never a first reading, a spaced review,
 *     homework, a mock, the daily timed practice or another lesson test) that trades places with a freed slot later on.
 * The analysis always follows its test directly (0′ break), the test block keeps ≥ 40′ after the ramp weeks, the
 * book must be where the student is that day, and the day's breaks are laid again afterwards by [V7Day.polishDay].
 * A package with no room in its window goes to the nearest later day (≤ 7 days) — never on or before its reading.
 */
object LessonTests {
    private class Slot(val day: Long, var start: Int, val end: Int, val owner: String? = null) { val len get() = end - start }
    private class Pkg(val key: String, val tests: List<Portion>, val analyses: List<Portion>, val day: Long, val breakAfter: Int) {
        val tMin = tests.sumOf { it.minutes }; val aMin = analyses.sumOf { it.minutes }; val need = tMin + aMin
    }

    private fun keyOf(p: Portion): String? {
        if (p.pass > 1) return null
        val id = p.itemId.removePrefix("an:")
        if (!id.startsWith("tt:")) return null
        if (!(p.kind == TaskKind.TEST_TALIFI || p.kind == TaskKind.ANALYSIS)) return null
        val s = id.split(':'); return if (s.size >= 3) s[1] + ":" + s[2] else null
    }

    /** v9 C (row 9 at 360′/600′: a 1′ / 8′ rounding remainder of a lesson's reading was put into a class period AFTER that lesson's
     *  own test — the test was then «on/before its reading» and its dependent, starting the next day, left it no window): a piece
     *  of a lesson's first reading that comes after the start of the lesson's pass-1 test joins that item's latest piece before
     *  the test, when that day keeps its available minutes (budget + class periods; a same-day move changes nothing), the
     *  block stays ≤ 90′ and still ends ≥ 5′ before the next block of its day. Nothing else moves. */
    private fun pullBack(planner: Planner, input: PlanInput, out: MutableList<PlannedBlock>) {
        val placeCache = HashMap<Long, Place>()
        fun ord(b: PlannedBlock) = b.epochDay * 2000 + b.start
        val testAt = HashMap<String, Long>()
        for (b in out) for (q in b.portions) if (q.kind == TaskKind.TEST_TALIFI) keyOf(q)?.let { k -> if ((testAt[k] ?: Long.MAX_VALUE) > ord(b)) testAt[k] = ord(b) }
        if (testAt.isEmpty()) return
        val capCache = HashMap<Long, Int>()
        fun cap(d: Long) = capCache.getOrPut(d) { runCatching { planner.dayInfo(d, input).budget + planner.inClassWindows(d, input).sumOf { it.end - it.start } }.getOrDefault(0) }
        for (i in out.indices) {
            val b = out[i]
            // a «مطالعه + تست» sitting (reading then its test in one block) is the planner's own order inside the block: it stays
            if (b.optional || b.portions.any { it.kind.isTest || it.kind == TaskKind.ANALYSIS }) continue
            for (q in b.portions.toList()) {
                if (!PrereqOrder.isFirstRead(q) || q.bookId == null || q.lessonN == null) continue
                val t = testAt["${q.bookId}:${q.lessonN}"] ?: continue
                if (ord(b) < t) continue
                // its reading then ends earlier, so its spaced reviews come a little later than their offsets (never before them) —
                // the same rule as a reading remainder PrereqOrder moves for the prerequisite order; it carries that label
                val sameDayOnly = false
                val tDay = t / 2000
                val firstOrd = out.filter { o -> !o.optional && o.portions.any { it.itemId == q.itemId } }.minOf { ord(it) }
                fun fits(o: PlannedBlock): Boolean {
                    if (o.minutes + q.minutes > 90 || o.note == IN_CLASS_NOTE) return false
                    // only a pure first-reading block grows (never a review / bridge / test block)
                    if (o.portions.any { !PrereqOrder.isFirstRead(it) || it.detail.startsWith(PrereqOrder.BRIDGE) || it.kind.isReview }) return false
                    if (sameDayOnly && o.epochDay != b.epochDay) return false
                    if (o.epochDay != b.epochDay && !PrereqOrder.bookOk(planner, input, o.epochDay, q.kind, q.bookId, placeCache)) return false
                    // the grown block still ends before the next block of its day (a block grown over its neighbour is cut by [Tidy])
                    val nextStart = out.filter { it.epochDay == o.epochDay && !it.optional && it.start > o.start && it !== b }.minOfOrNull { it.start } ?: Int.MAX_VALUE
                    if (o.end + q.minutes + 5 > nextStart) return false
                    return o.epochDay == b.epochDay || out.filter { it.epochDay == o.epochDay && !it.optional }.sumOf { it.minutes } + q.minutes <= cap(o.epochDay)
                }
                // the item's own latest earlier piece first, else another first-reading block between the item's start and the test day
                val j = out.indices.filter { j -> val o = out[j]; j != i && !o.optional && ord(o) < t && o.portions.any { it.itemId == q.itemId && PrereqOrder.isFirstRead(it) && !it.detail.startsWith(PrereqOrder.BRIDGE) } && fits(o) }.maxByOrNull { ord(out[it]) }
                    ?: out.indices.filter { j -> val o = out[j]; j != i && !o.optional && ord(o) > firstOrd && o.epochDay < tDay && o.portions.isNotEmpty() &&
                        o.portions.all { PrereqOrder.isFirstRead(it) && !it.itemId.startsWith("sk:") && !it.itemId.startsWith("ft:") } && fits(o) }.maxByOrNull { ord(out[it]) }
                    ?: continue
                // the block it leaves is gone or keeps the standard length (never a new short block)
                run { val cur0 = out[i]; val rest0 = cur0.portions.filter { it !== q }
                    if (rest0.isNotEmpty() && rest0.sumOf { it.minutes } < ReadingConstants.MAIN_BLOCK_MIN && cur0.minutes >= ReadingConstants.MAIN_BLOCK_MIN) return@run null else Unit } ?: continue
                val o = out[j]
                val k = o.portions.indexOfFirst { it.itemId == q.itemId && PrereqOrder.isFirstRead(it) && !it.detail.startsWith(PrereqOrder.BRIDGE) }
                val moved = o.epochDay != b.epochDay
                fun lbl(p: Portion) = if (moved && p.kind == TaskKind.READ_TEXTBOOK && !p.detail.startsWith(PrereqOrder.ORDER_LABEL)) p.copy(detail = PrereqOrder.ORDER_LABEL + " · " + p.detail) else p
                val grown = o.portions.toMutableList().also { l -> if (k >= 0) l[k] = lbl(l[k].copy(minutes = l[k].minutes + q.minutes, fraction = l[k].fraction + q.fraction,
                    videoFrom = null, videoTo = null)) else l += lbl(q.copy(videoFrom = null, videoTo = null)) }
                out[j] = o.copy(portions = grown, end = o.start + grown.sumOf { it.minutes }, split = emptyList())
                val cur = out[i]; val rest = cur.portions.filter { it !== q }
                out[i] = if (rest.isEmpty()) cur.copy(portions = emptyList(), end = cur.start) else cur.copy(portions = rest, end = cur.start + rest.sumOf { it.minutes },
                    subjectId = rest.first().subjectId, title = rest.first().title, kind = rest.first().kind, split = emptyList())
            }
        }
        out.removeAll { it.portions.isEmpty() && !it.optional }
    }

    fun apply(planner: Planner, input: PlanInput, blocks: List<PlannedBlock>, catalog: List<ItemInfo>? = null): Pair<List<PlannedBlock>, TestGap.Report> {
        val data = planner.studyData
        val kd = planner.konkurDay(input.settings)
        val out = blocks.sortedWith(compareBy({ it.epochDay }, { it.start })).toMutableList()
        if (System.getProperty("konkur.noPullBack") == null) pullBack(planner, input, out)
        val re = HashMap(TestGap.readEnd(out))
        val placeCache = HashMap<Long, Place>()
        // the start of each lesson that needs [key] read and tested (data-hard lesson edges)
        val first = PrereqOrder.firstOrds(data, out, input.progress)
        val depStart = HashMap<String, Long>()
        val hardE = PrereqOrder.hardLessonEdges(data)
        for ((k, rs) in hardE) { val f = first[k] ?: continue
            for (r in rs) if ((depStart[r] ?: Long.MAX_VALUE) > f) depStart[r] = f }
        fun limitOk(key: String, day: Long, start: Int): Boolean = (day * 2000 + start) * 8 < (depStart[key] ?: Long.MAX_VALUE)
        fun dayOk(key: String, d: Long): Boolean = d >= input.startDay && d < kd - 2 && !planner.isFinalExamDay(d, input.settings) &&
            PrereqOrder.bookOk(planner, input, d, TaskKind.TEST_TALIFI, key.substringBefore(':'), placeCache)

        // packages: pure test / analysis blocks of one lesson
        val byKey = LinkedHashMap<String, MutableList<Int>>()
        val fixed = HashSet<String>()
        for ((i, b) in out.withIndex()) {
            val ks = b.portions.map { keyOf(it) }
            if (ks.isEmpty() || ks.any { it == null }) { ks.filterNotNull().forEach { fixed += it }; continue }
            val set = ks.filterNotNull().toSet()
            if (set.size > 1 || b.optional) { fixed += set; continue }
            byKey.getOrPut(set.first()) { mutableListOf() } += i
        }
        val bad = byKey.filter { (k, idx) ->
            if (k in fixed) return@filter false
            if (idx.none { i -> out[i].portions.any { it.kind == TaskKind.TEST_TALIFI } }) return@filter false
            val e = re[k] ?: return@filter false
            idx.any { i -> val b = out[i]; b.epochDay !in (e + TEST_GAP_MIN)..(e + TEST_GAP_MAX) || !dayOk(k, b.epochDay) || !limitOk(k, b.epochDay, b.end) }
        }
        if (bad.isEmpty()) return out to TestGap.measure(out)
        val pool = mutableListOf<Slot>()
        val pkgs = mutableListOf<Pkg>()
        val removed = HashSet<Int>()
        val origOf = HashMap<String, List<PlannedBlock>>()
        for ((k, idx) in bad) {
            val bs = idx.map { out[it] }.sortedWith(compareBy({ it.epochDay }, { it.start }))
            val ps = bs.flatMap { it.portions }
            pkgs += Pkg(k, ps.filter { it.kind == TaskKind.TEST_TALIFI }, ps.filter { it.kind == TaskKind.ANALYSIS }, bs.first().epochDay, bs.last().breakAfter)
            for (b in bs) pool += Slot(b.epochDay, b.start, b.end, k)
            origOf[k] = bs
            removed += idx
        }
        // v9 engine 2026-12-03: a package is NEVER dropped. Its own freed slot stays reserved for it until it is placed
        // elsewhere; a package that finds no place keeps its original blocks.
        val placedKeys = HashSet<String>()
        fun usable(s: Slot, key: String) = s.owner == null || s.owner == key || s.owner in placedKeys
        val kept = out.filterIndexed { i, _ -> i !in removed }.toMutableList()
        // adjacent freed slots (test → analysis, 0′ apart) are one slot
        pool.sortWith(compareBy({ it.day }, { it.start }))
        val merged = mutableListOf<Slot>()
        for (s in pool) { val l = merged.lastOrNull(); if (l != null && l.day == s.day && l.owner == s.owner && s.start - l.end in 0..0) merged[merged.lastIndex] = Slot(l.day, l.start, s.end, l.owner) else merged += s }
        pool.clear(); pool += merged

        val rampEnd = if (Load.active(input)) input.startDay + 35 else input.startDay
        fun minTest(p: Pkg, day: Long) = min(p.tMin, if (day < rampEnd) 15 else 40)
        /** the package as blocks from [start] on [day] in [len] minutes (scaled down when shorter than it needs) */
        fun build(p: Pkg, day: Long, start: Int, len: Int): List<PlannedBlock>? {
            val L = min(len, p.need)
            val k = L.toDouble() / p.need
            var t = if (L == p.need) p.tMin else (p.tMin * k).roundToInt()
            if (t < minTest(p, day)) t = minTest(p, day)
            val a = if (p.aMin == 0) 0 else L - t
            if (t > L || (p.aMin > 0 && a < 5)) return null
            fun scale(ps: List<Portion>, total: Int, of: Int): List<Portion> {
                if (total == of) return ps
                val f = total.toDouble() / of
                val res = ps.map { q -> val nm = max(1, (q.minutes * f).roundToInt())
                    val nt = q.tests?.let { tt -> if (q.perTest != null && q.perTest > 0) max(1, (nm / q.perTest).toInt()) else max(1, (tt * f).roundToInt()) }
                    q.copy(minutes = nm, tests = nt, fraction = q.fraction * f,
                        detail = if (nt != null && q.tests != null && nt != q.tests) q.detail.replaceFirst(Fa.digits(q.tests), Fa.digits(nt)).replaceFirst(Fa.digits(q.minutes) + " دقیقه", Fa.digits(nm) + " دقیقه") else q.detail) }.toMutableList()
                val diff = total - res.sumOf { it.minutes }
                if (res.isNotEmpty()) res[res.lastIndex] = res.last().let { it.copy(minutes = max(1, it.minutes + diff)) }
                return res
            }
            val tp = scale(p.tests, t, p.tMin)
            val first = tp.first()
            val tb = PlannedBlock(day, start, start + t, first.subjectId, first.title, tp, if (a > 0) 0 else max(10, p.breakAfter), planner.phaseOf(day, input.settings).id, 1, kind = TaskKind.TEST_TALIFI)
            if (a == 0) return listOf(tb)
            val ap = scale(p.analyses, a, p.aMin)
            val ab = PlannedBlock(day, start + t, start + t + a, first.subjectId, ap.first().title, ap, max(10, p.breakAfter), planner.phaseOf(day, input.settings).id, 1, kind = TaskKind.ANALYSIS)
            return listOf(tb, ab)
        }
        fun minLen(p: Pkg, day: Long) = minTest(p, day) + (if (p.aMin > 0) min(p.aMin, 10) else 0)

        fun fromPool(p: Pkg, d: Long): List<PlannedBlock>? {
            val ok = pool.filter { usable(it, p.key) && it.day == d && it.len >= minLen(p, d) && limitOk(p.key, d, it.start + min(it.len, p.need)) }
            val s = ok.filter { it.len >= p.need }.minByOrNull { it.len } ?: ok.maxByOrNull { it.len } ?: return null
            val bs = build(p, d, s.start, s.len) ?: return null
            s.start += bs.sumOf { it.minutes }
            pool.removeAll { it.len < 15 }
            return bs
        }
        fun fromFree(p: Pkg, d: Long): List<PlannedBlock>? {
            val info = runCatching { planner.dayInfo(d, input) }.getOrNull() ?: return null
            val list = kept.filter { it.epochDay == d }
            val free = info.budget - list.filter { !it.optional }.sumOf { it.minutes }
            val L = min(p.need, free)
            if (L < minLen(p, d)) return null
            var gaps = info.windows
            for (o in list) gaps = planner.subtract(gaps, TimeRange(o.start - 10, o.end + max(10, o.breakAfter)))
            for (s in pool.filter { it.day == d }) gaps = planner.subtract(gaps, TimeRange(s.start - 10, s.end + 10))
            val g = gaps.filter { it.minutes >= minLen(p, d) && limitOk(p.key, d, it.start + min(L, it.minutes)) }.let { l -> l.firstOrNull { it.minutes >= L } ?: l.maxByOrNull { it.minutes } } ?: return null
            return build(p, d, g.start, min(L, g.minutes))
        }
        fun fromSwap(p: Pkg, d: Long): List<PlannedBlock>? {
            // (an in-class block stays in its class period: V9InClassTest — engine4, a moved in-class review sat past the period's end)
            val cands = kept.withIndex().filter { (_, b) -> b.epochDay == d && TestGap.partnerOk(b) && b.note != IN_CLASS_NOTE && b.portions.none { it.itemId.startsWith("dp:") || it.itemId.startsWith("an:dp:") } &&
                b.kind != TaskKind.ANALYSIS && b.minutes >= minLen(p, d) && limitOk(p.key, d, b.start + min(b.minutes, p.need)) }
            for ((j, b) in cands.sortedBy { (_, b) -> kotlin.math.abs(b.minutes - p.need) }) {
                // the flexible block moves to a freed slot on its own day or later, after the readings it refers to
                val floor = V7Day.shrinkFloor(b) ?: b.minutes
                val s = pool.filter { s -> usable(s, p.key) && s.day >= d && s.day < kd - 2 && s.len >= min(b.minutes, max(15, floor)) &&
                    b.portions.all { q -> q.bookId == null || q.lessonN == null || (re["${q.bookId}:${q.lessonN}"] ?: Long.MIN_VALUE) < s.day } }
                    .minByOrNull { it.day * 2000 + it.start } ?: continue
                val bs = build(p, d, b.start, b.minutes) ?: continue
                val m = min(b.minutes, s.len)
                val moved = if (m == b.minutes) b.copy(epochDay = s.day, start = s.start, end = s.start + m, id = "${s.day}-${s.start}", split = emptyList())
                    else (V7Day.shrink(b, m) ?: continue).let { it.copy(epochDay = s.day, start = s.start, end = s.start + m, id = "${s.day}-${s.start}", split = emptyList()) }
                s.start += m
                pool.removeAll { it.len < 15 }
                kept[j] = moved
                return bs
            }
            return null
        }

        /** v9 (PlannerV2Test.blockLengthsAreStandard: a whole 20-test lesson test at 1.67′/test is a 33′ sitting): after the ramp
         *  a lesson-test sitting shorter than the standard block gets whole questions added until it fills the standard length
         *  (the standard is not changed; the analysis grows with the questions at the package's own analysis-per-test) */
        fun snap(p: Pkg, day: Long): Pkg {
            val std = ReadingConstants.MAIN_BLOCK_MIN
            if (day < rampEnd || p.tMin >= std || p.tests.size != 1) return p
            val q = p.tests[0]; val n = q.tests ?: return p; val per = q.perTest ?: return p
            if (per <= 0 || n <= 0) return p
            val n2 = ceil(std / per).toInt()
            val t2 = max(std, (n2 * per).roundToInt())
            if (n2 <= n || t2 > 90) return p
            val f = n2.toDouble() / n
            val tq = q.copy(minutes = t2, tests = n2, fraction = q.fraction * f,
                detail = q.detail.replaceFirst(Fa.digits(n), Fa.digits(n2)).replaceFirst(Fa.digits(q.minutes) + " دقیقه", Fa.digits(t2) + " دقیقه"))
            val an = if (p.aMin == 0) p.analyses else {
                val a2 = (p.aMin * f).roundToInt()
                val res = p.analyses.map { a -> a.copy(minutes = max(1, (a.minutes * f).roundToInt()), fraction = a.fraction * f) }.toMutableList()
                val diff = a2 - res.sumOf { it.minutes }
                res[res.lastIndex] = res.last().let { it.copy(minutes = max(1, it.minutes + diff)) }
                res
            }
            return Pkg(p.key, listOf(tq), an, p.day, p.breakAfter)
        }
        /** v9 C «جای تست درس رزرو است» (row 9 at 120′: the 1–3 days after a reading were full of other first readings, so a 40′ +
         *  20′ lesson test went 4–14 days late): a run of neighbouring first-reading blocks of OTHER lessons on a window day (no
         *  review, homework, test or class period between them) gives its time to the lesson test, and those readings move —
         *  unchanged, as one block — to a freed test slot or a free gap on a later day (≤ 14 days). Kept only when it is safe:
         *  the prerequisite order is not worse ([PrereqOrder.violations] with tests), no moved reading lands on/after its own
         *  lesson's test, a lesson whose test is already placed keeps that test inside its 1–3-day window, the book is at hand
         *  and both days stay inside their available minutes. A lesson whose reading end moved later is tested from its new end. */
        var vNow = if (catalog != null) PrereqOrder.violations(data, catalog, kept, input.progress).size else 0
        fun movable(b: PlannedBlock, own: String) = !b.optional && b.note != IN_CLASS_NOTE && b.portions.isNotEmpty() && b.kind != TaskKind.MOCK_EXAM &&
            b.portions.all { q -> PrereqOrder.isFirstRead(q) && !q.itemId.startsWith("sk:") && !q.itemId.startsWith("ft:") && !q.detail.startsWith(PrereqOrder.BRIDGE) &&
                (q.bookId == null || q.lessonN == null || "${q.bookId}:${q.lessonN}" != own) }
        fun testDayOf(k: String): Long? = kept.filter { b -> b.portions.any { it.kind == TaskKind.TEST_TALIFI && it.pass <= 1 && keyOf(it) == k } }.minOfOrNull { it.epochDay }
        fun fromRead(p: Pkg, d: Long): List<PlannedBlock>? {
            val cat = catalog ?: return null
            if (System.getProperty("konkur.noFromRead") != null) return null
            if (d < rampEnd) return null
            val info = runCatching { planner.dayInfo(d, input) }.getOrNull() ?: return null
            val dayIdx = kept.indices.filter { kept[it].epochDay == d && !kept[it].optional }.sortedBy { kept[it].start }
            val usedD = dayIdx.sumOf { kept[it].minutes }
            // the day's available minutes as [Fixups.budget] counts them: budget + its class periods (in-class blocks are in usedD)
            val capD = info.budget + runCatching { planner.inClassWindows(d, input).sumOf { it.end - it.start } }.getOrDefault(0)
            val inClassUsed = dayIdx.filter { kept[it].note == IN_CLASS_NOTE }.sumOf { kept[it].minutes }
            data class Run(val idx: List<Int>, val start: Int, val span: Int, val m: Int)
            val runs = mutableListOf<Run>()
            for (w in info.windows) {
                val inW = dayIdx.filter { kept[it].start >= w.start && kept[it].start < w.end }
                for (a in inW.indices) {
                    if (!movable(kept[inW[a]], p.key)) continue
                    val r = mutableListOf<Int>()
                    for ((jj, j) in inW.withIndex().drop(a)) { if (!movable(kept[j], p.key)) break; r += j
                        // the run's time reaches the next block (less a 5′ break, [V7Day.polishDay] lays the breaks again) or the window end
                        val nextStart = inW.getOrNull(jj + 1)?.let { kept[it].start - 5 } ?: w.end
                        val span = max(kept[j].end, min(w.end, nextStart)) - kept[inW[a]].start
                        val m = r.sumOf { kept[it].minutes }
                        // the test takes the run's time up to what the day still allows (fewer whole questions when shorter, as [build])
                        val L = minOf(span, p.need, info.budget - (usedD - inClassUsed) + m, capD - usedD + m)
                        if (L >= minLen(p, d) && m <= 90) {
                            runs += Run(r.toList(), kept[inW[a]].start, L, m); if (L >= p.need) break }
                    }
                }
            }
            if (System.getProperty("konkur.tgdebug") != null) println("LTRUNS ${p.key} d$d need ${p.need} runs ${runs.map { "${it.m}/${it.span}" }} used $usedD/${info.budget}")
            if (runs.isEmpty()) return null
            for (run in runs.sortedWith(compareBy({ if (it.span >= p.need) 0 else 1 }, { it.idx.size }, { -it.span }))) {
                if (!limitOk(p.key, d, run.start + run.span)) continue
                val ps = run.idx.flatMap { kept[it].portions }
                // the readings' destinations: a freed slot after this day, else a free gap of a later day
                val dests = mutableListOf<Triple<Long, Int, Slot?>>()
                pool.filter { usable(it, p.key) && it.day != d && it.day >= input.startDay && it.day < kd - 2 && it.len >= run.m }.sortedBy { it.day * 2000 + it.start }.forEach { dests += Triple(it.day, it.start, it) }
                for (d2 in ((d + 1)..min(kd - 3, d + 14)) + (max(input.startDay, d - 7) until d)) {
                    if (planner.isFinalExamDay(d2, input.settings)) continue
                    val i2 = runCatching { planner.dayInfo(d2, input) }.getOrNull() ?: continue
                    val l2 = kept.filter { it.epochDay == d2 }
                    if (i2.budget - l2.filter { !it.optional }.sumOf { it.minutes } < run.m) continue
                    var gaps = i2.windows
                    for (o in l2) gaps = planner.subtract(gaps, TimeRange(o.start - 10, o.end + max(10, o.breakAfter)))
                    for (sl in pool.filter { it.day == d2 }) gaps = planner.subtract(gaps, TimeRange(sl.start - 10, sl.end + 10))
                    gaps.firstOrNull { it.minutes >= run.m }?.let { dests += Triple(d2, it.start, null) }
                }
                if (System.getProperty("konkur.tgdebug") != null) println("LTDEST ${p.key} d$d run ${run.m} dests ${dests.map { it.first - d }} lim ${limitOk(p.key, d, run.start + run.span)}")
                // later days first (the readings keep their order best), then a freed slot before this day
                for ((d2, st, slot) in dests.sortedWith(compareBy({ if (it.first > d) 0 else 1 }, { kotlin.math.abs(it.first - d) * 2000 + it.second })).take(6)) {
                    if (ps.any { q -> !PrereqOrder.bookOk(planner, input, d2, q.kind, q.bookId, placeCache) }) continue
                    // the moved lessons' reading ends and tests
                    val keys = ps.mapNotNull { q -> if (q.bookId != null && q.lessonN != null) "${q.bookId}:${q.lessonN}" else null }.toSet()
                    if (keys.any { k -> testDayOf(k)?.let { it <= d2 } == true }) continue
                    // a textbook item never finishes later than before (its spaced reviews are due from its last reading day): a piece
                    // never moves past that day, and a piece on it moves later only when another piece of the item stays on it
                    if (ps.any { q -> q.kind == TaskKind.READ_TEXTBOOK && q.pass <= 1 && kept.filter { b -> b.portions.any { it.itemId == q.itemId && it.kind == TaskKind.READ_TEXTBOOK } }.let { l ->
                            val f = l.maxOf { it.epochDay }
                            d2 > f || (d2 > d && d == f && l.none { b -> b.epochDay == f && b !in run.idx.map { kept[it] } }) } }) continue
                    // never after the night homework, never inside a class period
                    if (kept.any { it.epochDay == d2 && it.kind == TaskKind.HOMEWORK && !it.optional && it.start < st + run.m + 5 }) continue
                    if (runCatching { planner.inClassWindows(d2, input) }.getOrDefault(emptyList()).any { TimeRange(st, st + run.m).overlaps(it) }) continue
                    // readings moved EARLIER: every data-hard base of theirs is already tested where it stays (a base whose test is
                    // still to be laid here could otherwise end up after its dependent's new start)
                    if (d2 < d && keys.any { k -> hardE[k].orEmpty().any { r -> pkgs.any { it.key == r } && r !in placedKeys } }) continue
                    val bs = build(p, d, run.start, run.span) ?: continue
                    val moved = kept[run.idx.first()].let { b0 -> b0.copy(epochDay = d2, start = st, end = st + run.m, id = "$d2-$st", portions = ps.map { q -> q.copy(videoFrom = null, videoTo = null,
                        // moved earlier: its reviews come a little later than their offsets, as a PrereqOrder remainder (same label)
                        detail = if (d2 < d && q.kind == TaskKind.READ_TEXTBOOK && !q.detail.startsWith(PrereqOrder.ORDER_LABEL)) PrereqOrder.ORDER_LABEL + " · " + q.detail else q.detail) }, split = emptyList(),
                        title = ps.first().title, subjectId = ps.first().subjectId, kind = ps.first().kind, breakAfter = max(10, b0.breakAfter)) }
                    val snapshot = kept.toList()
                    run.idx.sortedDescending().forEach { kept.removeAt(it) }
                    kept += moved; kept += bs
                    val re2 = TestGap.readEnd(kept)
                    // a lesson whose reading end moves later keeps a placed test inside its new window; a lesson whose test is still to
                    // be placed here is tested from its new reading end
                    val bad = keys.any { k -> val t = testDayOf(k); val e2 = re2[k]
                        t != null && e2 != null && e2 != re[k] && (t - e2 !in TEST_GAP_MIN..TEST_GAP_MAX) }
                    val v1 = if (bad) Int.MAX_VALUE else PrereqOrder.violations(data, cat, kept, input.progress).size
                    if (System.getProperty("konkur.tgdebug") != null) println("LTREAD ${p.key} d$d run ${run.m}/${run.span} -> d$d2 bad=$bad viol $v1/$vNow")
                    if (v1 > vNow) { kept.clear(); kept.addAll(snapshot); continue }
                    vNow = v1
                    kept.removeAll(bs)   // [placeOne] adds the package itself
                    for (k in keys) re2[k]?.let { if (k !in placedKeys) re[k] = it }
                    slot?.let { it.start += run.m; pool.removeAll { s2 -> s2.len < 15 } }
                    return bs
                }
            }
            return null
        }
        var placedN = 0; var late = 0
        fun placeOne(p0: Pkg): Boolean {
            val p = p0
            val e = re.getValue(p.key)
            val win = (e + TEST_GAP_MIN..e + TEST_GAP_MAX).filter { dayOk(p.key, it) }
            var bs: List<PlannedBlock>? = null
            for (d in win) { bs = fromPool(snap(p0, d), d) ?: fromFree(snap(p0, d), d); if (bs != null) break }
            if (bs == null) for (d in win) { bs = fromSwap(snap(p0, d), d); if (bs != null) break }
            if (bs == null && catalog != null) for (d in win) { bs = fromRead(snap(p0, d), d); if (bs != null) break }
            if (bs == null) { for (d in (e + TEST_GAP_MAX + 1..e + 7).filter { dayOk(p.key, it) }) { val q = snap(p0, d); bs = fromPool(q, d) ?: fromFree(q, d) ?: fromSwap(q, d); if (bs != null) break }; if (bs != null) late++ }
            // still nothing: any later day before the Konkur (a late test beats a test before its reading)
            if (bs == null) { for (d in (e + 8 until kd - 2).filter { dayOk(p.key, it) }) { val q = snap(p0, d); bs = fromPool(q, d) ?: fromFree(q, d) ?: fromSwap(q, d); if (bs != null) break }; if (bs != null) late++ }
            if (bs == null) {
                // last resort: the freed slot nearest after the reading (never on/before it)
                val d = pool.filter { it.day > e && dayOk(p.key, it.day) }.minByOrNull { it.day * 2000 + it.start }?.day
                if (d != null) { bs = fromPool(snap(p0, d), d); if (bs != null) late++ }
            }
            if (bs != null) { kept += bs; placedN++; placedKeys += p.key; return true }
            if (System.getProperty("konkur.tgdebug") != null) println("LTDBG ${p.key} e=$e unplaced need=${p.need} t=${p.tMin} a=${p.aMin} win=$win dep=${depStart[p.key]?.let { it / 8 / 2000 }} " +
                win.joinToString { d -> val info = runCatching { planner.dayInfo(d, input) }.getOrNull()
                    "$d: pool=${pool.filter { it.day == d }.map { it.len }} budget=${info?.budget} used=${kept.filter { it.epochDay == d && !it.optional }.sumOf { it.minutes }} win=${info?.windows?.map { "${it.start}-${it.end}" }} flex=${kept.count { it.epochDay == d && TestGap.partnerOk(it) }}" })
            return false
        }
        val order = pkgs.sortedWith(compareBy({ re[it.key] ?: Long.MAX_VALUE }, { it.day }))
        val left = order.filter { !placeOne(it) }
        // second chance: slots freed by packages placed after them; then the original blocks
        var restored = 0
        for (p in left) if (!placeOne(p)) {
            kept += origOf.getValue(p.key); restored++
            pool.removeAll { it.owner == p.key }
        }
        if (System.getProperty("konkur.tgdebug") != null) println("LT placed $placedN late $late kept-original $restored of ${pkgs.size}")
        if (System.getProperty("konkur.tgdebug") != null) { val re3 = TestGap.readEnd(kept)
            for (b in kept) for (q in b.portions) if (q.kind == TaskKind.TEST_TALIFI) { val k = keyOf(q) ?: continue; val e3 = re3[k] ?: continue
                if (b.epochDay - e3 !in TEST_GAP_MIN..TEST_GAP_MAX) println("LTOUT $k test ${b.epochDay - input.startDay} e ${e3 - input.startDay} e0 ${TestGap.readEnd(out)[k]?.let { it - input.startDay }} fixed=${k in fixed} bad=${k in bad.keys} placed=${k in placedKeys}")
                if (b.epochDay <= e3) println("LTSAME $k test ${b.epochDay} e ${e3} e0 ${TestGap.readEnd(out)[k]} fixed=${k in fixed} bad=${k in bad.keys} placed=${k in placedKeys} dep=${depStart[k]?.let { it / 8 / 2000 }}") } }
        val res = kept.map { b -> if (b.portions.any { keyOf(it) != null } && b.shortTitle.isBlank()) runCatching { Presenter.decorate(b, data) }.getOrDefault(b) else b }
            .sortedWith(compareBy({ it.epochDay }, { it.start }))
        return res to TestGap.measure(res).copy(moved = placedN)
    }
}

/**
 * v9 checklist 9 + 4 together, per subject: once PassFirst and PrereqOrder have fixed WHEN a subject reads (its first-
 * reading slots) and the planner fixed when it tests (its pass-1 lesson-test slots), the subject's content is laid
 * into those slots once more in time order, the way the planner itself works day by day: a lesson test as soon as it
 * is due (the day after its reading ended, up to 3 days), otherwise the next ready reading (every prerequisite fully
 * read before the slot; a data-hard lesson base read on an earlier day AND tested first). Only subjects that have a
 * lesson test outside its 1–3 day window are laid again; the minutes of every item and every test stay the same.
 */
object TestFlow {
    private fun tKey(p: Portion): String? {
        if (p.pass > 1 || !(p.kind == TaskKind.TEST_TALIFI || p.kind == TaskKind.ANALYSIS)) return null
        val id = p.itemId.removePrefix("an:"); if (!id.startsWith("tt:")) return null
        val s = id.split(':'); return if (s.size >= 3) s[1] + ":" + s[2] else null
    }
    private class Pk(val key: String, val tests: MutableList<Portion> = mutableListOf(), val an: MutableList<Portion> = mutableListOf()) {
        val tMin get() = tests.sumOf { it.minutes }; val aMin get() = an.sumOf { it.minutes }; val need get() = tMin + aMin
    }
    private class It(val id: String, val key: String, val tpl: Portion, val rank: Int, val deadline: Long, var flowLeft: Double, var got: Double, val need: Double, val firstAt: Long)

    fun badSubjects(blocks: List<PlannedBlock>): Set<String> {
        val re = TestGap.readEnd(blocks)
        val out = HashSet<String>()
        for (b in blocks) for (p in b.portions) if (p.kind == TaskKind.TEST_TALIFI) { val k = tKey(p) ?: continue; val e = re[k] ?: continue
            if (b.epochDay - e !in TEST_GAP_MIN..TEST_GAP_MAX) out += p.subjectId }
        return out
    }

    fun apply(planner: Planner, input: PlanInput, catalog: List<ItemInfo>, blocks: List<PlannedBlock>): List<PlannedBlock> {
        var out = blocks.sortedWith(compareBy({ it.epochDay }, { it.start }))
        for (sid in badSubjects(out).sorted()) out = runCatching { flow(planner, input, catalog, out, sid) }
            .onFailure { if (System.getProperty("konkur.tgdebug") != null) it.printStackTrace() }.getOrDefault(out)
        return out
    }

    private fun flow(planner: Planner, input: PlanInput, catalog: List<ItemInfo>, blocks: List<PlannedBlock>, sid: String): List<PlannedBlock> {
        val data = planner.studyData
        val kd = planner.konkurDay(input.settings)
        val placeCache = HashMap<Long, Place>()
        val exam = input.settings.finalExamDates.mapNotNull { (k, v) -> JalaliDate.parseOrNull(v)?.let { k to it.toEpochDay() } }.toMap()
        val finalOnly = data.subjectById[sid]?.let { planner.isFinalOnly(it, input.profile.target) } == true
        fun isRead(p: Portion) = PrereqOrder.isFirstRead(p) && p.subjectId == sid && PrereqOrder.key(data, p.itemId) != null && !p.detail.startsWith(PrereqOrder.BRIDGE)
        fun flowRead(b: PlannedBlock) = !b.optional && b.portions.isNotEmpty() && b.portions.all { isRead(it) }
        fun flowTest(b: PlannedBlock) = !b.optional && b.portions.isNotEmpty() && b.portions.all { tKey(it) != null && it.subjectId == sid }
        fun inRange(b: PlannedBlock) = b.epochDay >= input.startDay && b.epochDay < kd - 2
        val slotIdx = blocks.indices.filter { inRange(blocks[it]) && (flowRead(blocks[it]) || flowTest(blocks[it])) }.toSet()
        if (slotIdx.isEmpty()) return blocks
        // content of the flow slots
        val catIdx = catalog.withIndex().associate { it.value.id to it.index }
        val catById = catalog.associateBy { it.id }
        val items = LinkedHashMap<String, It>()
        val pks = LinkedHashMap<String, Pk>()
        for (i in blocks.indices) { val b = blocks[i]
            for (p in b.portions) {
                if (isRead(p)) { val key = PrereqOrder.key(data, p.itemId)!!
                    val it0 = items.getOrPut(p.itemId) { val ci = catById[p.itemId]
                        val bk = p.bookId
                        It(p.itemId, key, p, catIdx[p.itemId] ?: 0, if (finalOnly && bk != null) (exam[bk] ?: kd) else kd, 0.0, 0.0,
                            (ci?.minutes ?: 0.0) * (1.0 - (input.progress[p.itemId]?.done ?: 0.0)).coerceIn(0.0, 1.0), b.epochDay * 2000L + b.start) }
                    if (i in slotIdx) it0.flowLeft += p.minutes
                }
                if (i in slotIdx && tKey(p) != null) { val pk = pks.getOrPut(tKey(p)!!) { Pk(tKey(p)!!) }; if (p.kind == TaskKind.TEST_TALIFI) pk.tests += p else pk.an += p }
            }
        }
        pks.values.removeAll { it.tests.isEmpty() }
        // completion of every key (all subjects: cross-subject bases count) walks with time
        val needBy = HashMap<String, Double>(); val gotBy = HashMap<String, Double>()
        val keyItems = HashMap<String, MutableSet<String>>()
        for (c in catalog) if (PrereqOrder.isFirstRead(c)) { val k = PrereqOrder.key(data, c.id) ?: continue
            needBy[c.id] = c.minutes * (1.0 - (input.progress[c.id]?.done ?: 0.0)).coerceIn(0.0, 1.0); keyItems.getOrPut(k) { HashSet() } += c.id }
        val keyDone = HashMap<String, Long>()   // key → ord its reading completed
        val keyDay = HashMap<String, Long>()
        fun itemDone(id: String) = (gotBy[id] ?: 0.0) >= (needBy[id] ?: 0.0) - 1.0
        for ((k, ids) in keyItems) if (ids.all { (needBy[it] ?: 0.0) < 1.0 }) { keyDone[k] = Long.MIN_VALUE; keyDay[k] = Long.MIN_VALUE }
        val tested = HashMap<String, Long>()     // key → ord of its pass-1 lesson test
        val edges = PrereqOrder.edges(data, keyItems.keys)
        val hard = PrereqOrder.hardLessonEdges(data)
        val hasTest = pks.keys.toMutableSet()
        for (b in blocks) for (p in b.portions) if (p.kind == TaskKind.TEST_TALIFI) tKey(p)?.let { hasTest += it }
        // bridges count as read at their day
        fun ready(k: String, day: Long, o: Long): Boolean = edges[k].orEmpty().all { r -> (keyDone[r] ?: Long.MAX_VALUE) < o } &&
            hard[k].orEmpty().all { r -> (keyDay[r] ?: Long.MAX_VALUE) < day && (r !in hasTest || (tested[r] ?: Long.MAX_VALUE) < o) }
        fun consume(id: String, m: Double, day: Long, o: Long) {
            gotBy[id] = (gotBy[id] ?: 0.0) + m
            val k = PrereqOrder.key(data, id) ?: return
            if (!keyDone.containsKey(k) && keyItems[k].orEmpty().all { itemDone(it) }) { keyDone[k] = o; keyDay[k] = day }
        }
        val rampEnd = if (Load.active(input)) input.startDay + 35 else input.startDay
        fun minTest(p: Pk, day: Long) = min(p.tMin, if (day < rampEnd) 15 else 40)
        fun minLen(p: Pk, day: Long) = minTest(p, day) + (if (p.aMin > 0) min(p.aMin, 10) else 0)
        fun dayOk(k: String, d: Long) = !planner.isFinalExamDay(d, input.settings) && PrereqOrder.bookOk(planner, input, d, TaskKind.TEST_TALIFI, k.substringBefore(':'), placeCache)
        fun scale(ps: List<Portion>, total: Int, of: Int): List<Portion> {
            if (total == of || ps.isEmpty()) return ps
            val f = total.toDouble() / of
            val res = ps.map { q -> val nm = max(1, (q.minutes * f).roundToInt())
                val nt = q.tests?.let { tt -> if (q.perTest != null && q.perTest > 0) max(1, (nm / q.perTest).toInt()) else max(1, (tt * f).roundToInt()) }
                q.copy(minutes = nm, tests = nt, fraction = q.fraction * f,
                    detail = if (nt != null && q.tests != null && nt != q.tests) q.detail.replaceFirst(Fa.digits(q.tests), Fa.digits(nt)).replaceFirst(Fa.digits(q.minutes) + " دقیقه", Fa.digits(nm) + " دقیقه") else q.detail) }.toMutableList()
            val diff = total - res.sumOf { it.minutes }
            res[res.lastIndex] = res.last().let { it.copy(minutes = max(1, it.minutes + diff)) }
            return res
        }
        val readEndDay = HashMap<String, Long>()
        // the last textbook piece of each key outside the flow slots (its test waits for it)
        val fixedLastTb = HashMap<String, Long>()
        for ((i, b) in blocks.withIndex()) if (i !in slotIdx) for ((pi, p) in b.portions.withIndex()) if (p.kind == TaskKind.READ_TEXTBOOK && p.pass <= 1 && p.subjectId == sid) {
            val k = PrereqOrder.key(data, p.itemId) ?: continue; val o = (b.epochDay * 2000 + b.start) * 8 + pi; if ((fixedLastTb[k] ?: Long.MIN_VALUE) < o) fixedLastTb[k] = o }
        val tbItems = items.values.filter { it.tpl.kind == TaskKind.READ_TEXTBOOK }.groupBy { it.key }
        fun readDone(k: String, o: Long) = tbItems[k].orEmpty().all { it.flowLeft < 1.0 } && (fixedLastTb[k] ?: Long.MIN_VALUE) < o && readEndDay.containsKey(k)
        val pending = LinkedHashMap<String, Pk>(pks)
        val res = mutableListOf<PlannedBlock>()
        for ((i, b) in blocks.withIndex()) {
            val base = (b.epochDay * 2000 + b.start) * 8
            if (i !in slotIdx) {
                for ((pi, p) in b.portions.withIndex()) {
                    if (PrereqOrder.isFirstRead(p)) consume(p.itemId, p.minutes.toDouble(), b.epochDay, base + pi)
                    if (p.kind == TaskKind.READ_TEXTBOOK && p.pass <= 1 && p.subjectId == sid) PrereqOrder.key(data, p.itemId)?.let { readEndDay[it] = max(readEndDay[it] ?: Long.MIN_VALUE, b.epochDay) }
                    if (p.detail.startsWith(PrereqOrder.BRIDGE)) PrereqOrder.key(data, p.itemId)?.let { k -> keyDone.putIfAbsent(k, base + pi); keyDay.putIfAbsent(k, b.epochDay) }
                    if (p.kind == TaskKind.TEST_TALIFI) tKey(p)?.let { tested.putIfAbsent(it, base + pi) }
                }
                res += b; continue
            }
            val d = b.epochDay
            var t = b.start
            var left = b.minutes
            var n = 0
            while (left >= 10) {
                val o = (d * 2000 + t) * 8 + n
                // 1) a lesson test that is due (its reading ended on an earlier day): first
                val due = pending.values.filter { p -> readDone(p.key, o) && readEndDay.getValue(p.key) < d && dayOk(p.key, d) && left >= minLen(p, d) }
                    .minByOrNull { readEndDay.getValue(it.key) }
                if (due != null) {
                    val L = min(left, due.need)
                    var tm = if (L == due.need) due.tMin else (due.tMin * L.toDouble() / due.need).roundToInt()
                    if (tm < minTest(due, d)) tm = minTest(due, d)
                    val am = if (due.aMin == 0) 0 else max(5, L - tm)
                    val tp = scale(due.tests, tm, due.tMin)
                    res += b.copy(start = t, end = t + tm, portions = tp, subjectId = sid, title = tp.first().title, kind = TaskKind.TEST_TALIFI, breakAfter = if (am > 0) 0 else 10,
                        id = "$d-$t", note = null, pass = 1, split = emptyList(), shortTitle = "", shortDetail = "", fullDetail = "")
                    t += tm; left -= tm
                    if (am > 0) { val ap = scale(due.an, am, due.aMin)
                        res += b.copy(start = t, end = t + am, portions = ap, subjectId = sid, title = ap.first().title, kind = TaskKind.ANALYSIS, breakAfter = 10,
                            id = "$d-$t", note = null, pass = 1, split = emptyList(), shortTitle = "", shortDetail = "", fullDetail = "")
                        t += am; left -= am }
                    tested.putIfAbsent(due.key, o); pending.remove(due.key); n++
                    continue
                }
                // 2) the next ready reading (partly read first, then the earliest deadline, the plan's own order, lesson order)
                val ps = mutableListOf<Portion>()
                var room = left.toDouble()
                while (room >= 5 && ps.size < 3) {
                    val oo = o + ps.size
                    val c = items.values.filter { it.flowLeft >= 1.0 && it.deadline > d && PrereqOrder.bookOk(planner, input, d, it.tpl.kind, it.tpl.bookId, placeCache) && ready(it.key, d, oo) }
                        .minWithOrNull(compareBy<It>({ if (it.got > 0.5) 0 else 1 }, { it.deadline }, { it.firstAt }, { it.rank })) ?: break
                    val m = min(room, c.flowLeft).roundToInt().coerceAtLeast(1)
                    val orig = b.portions.firstOrNull { q -> q.itemId == c.id && q.minutes == m }
                    ps += orig ?: Portion(c.id, c.tpl.kind, sid, c.tpl.title, "دور اول · به ترتیب پیش‌نیاز", m, (m / max(1.0, catById[c.id]?.minutes ?: m.toDouble())).coerceIn(0.0, 1.0), 1,
                        bookId = c.tpl.bookId, lessonN = c.tpl.lessonN, importance = c.tpl.importance)
                    c.flowLeft -= m; c.got += m; room -= m
                    consume(c.id, m.toDouble(), d, oo)
                    if (c.tpl.kind == TaskKind.READ_TEXTBOOK) readEndDay[c.key] = max(readEndDay[c.key] ?: Long.MIN_VALUE, d)
                }
                if (ps.isEmpty()) break
                val m = ps.sumOf { it.minutes }
                res += b.copy(start = t, end = t + m, portions = ps, subjectId = sid, title = ps.first().title, kind = ps.first().kind, breakAfter = 10, id = "$d-$t",
                    pass = 1, split = emptyList(), shortTitle = "", shortDetail = "", fullDetail = "")
                t += m; left -= m; n += ps.size
            }
        }
        // a READ_TEXTBOOK key whose reading ended before any test was due keeps its readEndDay; tests never placed
        // (no slot after the reading) go back where they were (still after the reading or dropped)
        val re = TestGap.readEnd(res)
        for (p in pending.values) {
            val e = re[p.key] ?: continue
            val orig = blocks.filter { b -> b.portions.any { tKey(it) == p.key } && blocks.indexOf(b) in slotIdx }
            if (orig.isNotEmpty() && orig.all { it.epochDay > e }) res += orig
        }
        if (System.getProperty("konkur.tgdebug") != null) println("FLOW $sid slots ${slotIdx.size} unplaced reading ${items.values.sumOf { it.flowLeft }.roundToInt()}′ tests left ${pending.size}")
        return res.sortedWith(compareBy({ it.epochDay }, { it.start }))
    }
}
