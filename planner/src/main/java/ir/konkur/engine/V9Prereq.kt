package ir.konkur.engine

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * v9 «ترتیب پیش‌نیاز» (the user, 2026-12-02, hard requirement): the FIRST full reading (pass 1: textbook, helper, video,
 * foundation unit) of a lesson never comes before the first full reading of each of its prerequisites.
 *
 * Constraint edges ([edges]):
 *  - every hard edge of data/prereqs*.json (lesson ← lesson, lesson ← foundation unit «pre:…»);
 *  - inside every book, lesson n−1 before lesson n;
 *  - for the sequential subjects (ریاضی، اقتصاد، عربی، فنون ادبی/عروض، منطق/فلسفه) the cross-grade edges of the data
 *    that are marked soft are hard too (grade 10 base → grade 11 → grade 12).
 *
 * [apply] runs last on the plan (after the coverage guard and PassFirst, so neither the window-cap fix, the hours, the
 * «کتاب‌ها پیشم نیست» mode nor a replan can break it): the time slots of first-pass reading keep their day, start and
 * length, and their content is refilled in time order — a lesson starts only when all its prerequisites are fully read
 * (finished items of [PlanInput.progress] count as read). A base gets the earliest deadline of the lessons that need it
 * (a نهایی-only book's exam day), so the base is read first. If a lesson's deadline comes and a base is still unread,
 * a 15′ «مرور کوتاه پیش‌نیاز» of that base goes in first ([BRIDGE]) — reported in [Report.bridged], never hidden.
 */
object PrereqOrder {
    const val BRIDGE = "مرور کوتاه پیش‌نیاز"
    /** label of a first-reading piece moved to keep the order (prerequisites, and a lesson's reading before its own test) */
    const val ORDER_LABEL = "دور اول · به ترتیب پیش‌نیاز"
    val SEQUENTIAL = setOf("math", "economy", "arabic", "literature", "philosophy_logic")
    private val READ = setOf(TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER, TaskKind.VIDEO, TaskKind.PREREQ)
    // v9 engine5 (V6Test.booksOnlyWhereTheyAre: LessonTests re-placed a lesson test on a day its book was at school): the
    // planner's own gate needs the paper book for every kind but video / reviews — lesson tests and تشریحی too
    private val NEEDS_BOOK = setOf(TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER, TaskKind.TEST_TALIFI, TaskKind.TASHRIHI, TaskKind.FINAL_PREP)

    /** v9: a paper-book reading (textbook / helper) only on a day the book is with the student («کتاب‌ها پیشم نیست», book bag) */
    fun bookOk(planner: Planner, input: PlanInput, day: Long, kind: TaskKind, bookId: String?, cache: HashMap<Long, Place>): Boolean {
        if (kind !in NEEDS_BOOK || bookId == null) return true
        if (bookId in input.profile.pdfBooks) return true
        val away = input.overrides[day]?.booksAway.orEmpty()
        if ("*" in away || bookId in away) return false
        if (!input.profile.booksTracked) return true
        return Whereabouts.bookAvailable(input.profile, bookId, cache.getOrPut(day) { Whereabouts.placeOf(planner, input, day) })
    }

    data class Report(val violations: Int, val bridged: Int, val leftMinutes: Int, val lessonsLeft: Int)

    fun isFirstRead(p: Portion): Boolean = p.pass <= 1 && p.kind in READ && !p.itemId.startsWith("dp:")
    fun isFirstRead(i: ItemInfo): Boolean = i.pass <= 1 && i.kind in READ && !i.id.startsWith("dp:")

    /** «book:n» of a lesson item, «pre:subject:n» of a foundation unit, else null */
    fun key(data: StudyData, itemId: String): String? {
        val p = itemId.split(':')
        if (p.size >= 3 && p[0] == "pre") return "pre:${p[1]}:${p[2]}"
        if (p.size >= 3 && data.bookById.containsKey(p[1]) && p[2].toIntOrNull() != null) return "${p[1]}:${p[2]}"
        return null
    }

    /** key → keys that must be fully read first (only keys that exist in [keys]) */
    fun edges(data: StudyData, keys: Set<String>): Map<String, Set<String>> {
        val out = HashMap<String, MutableSet<String>>()
        fun add(k: String, r: String) { if (k in keys && r in keys && k != r) out.getOrPut(k) { HashSet() } += r }
        for ((k, rs) in data.prereqs.hard) rs.forEach { add(k, it) }
        for ((k, rs) in data.prereqs.soft) {
            val b = data.bookById[k.substringBefore(':')] ?: continue
            if (b.subjectId !in SEQUENTIAL) continue
            for (r in rs) { val rb = data.bookById[r.substringBefore(':')] ?: continue
                if (rb.subjectId == b.subjectId && rb.id != b.id) add(k, r) }
        }
        for (b in data.books) { val ns = b.lessons.map { it.n }.sorted()
            for ((a, c) in ns.zipWithNext()) add("${b.id}:$c", "${b.id}:$a") }
        // drop edges that would close a cycle (data safety): keep an edge only when it does not reach back
        return out
    }

    /** first day on which every first-pass reading minute of each key is planned (progress counts as day −∞) */
    fun finishDays(data: StudyData, catalog: List<ItemInfo>, blocks: List<PlannedBlock>, progress: Map<String, ItemProgress>): Map<String, Long?> {
        val items = catalog.filter { isFirstRead(it) }.mapNotNull { i -> key(data, i.id)?.let { it to i } }
        val need = HashMap<String, Double>()
        items.forEach { (_, i) -> need[i.id] = i.minutes * (1.0 - (progress[i.id]?.done ?: 0.0)).coerceIn(0.0, 1.0) }
        val doneDay = HashMap<String, Long>()
        need.filterValues { it < 1.0 }.keys.forEach { doneDay[it] = Long.MIN_VALUE }
        val got = HashMap<String, Double>()
        for (b in blocks.sortedWith(compareBy({ it.epochDay }, { it.start }))) for (p in b.portions) {
            if (!isFirstRead(p) || doneDay.containsKey(p.itemId)) continue
            val n = need[p.itemId] ?: continue
            val g = (got[p.itemId] ?: 0.0) + p.minutes; got[p.itemId] = g
            if (g >= n - 1.0) doneDay[p.itemId] = b.epochDay
        }
        return items.groupBy({ it.first }, { it.second }).mapValues { (_, l) ->
            if (l.all { doneDay.containsKey(it.id) }) l.maxOf { doneDay.getValue(it.id) } else null }
    }

    /** time order of a portion: (day, block start, portion index) */
    private fun ord(b: PlannedBlock, pi: Int): Long = (b.epochDay * 2000 + b.start) * 8 + min(pi, 7)

    /** per key: the time of the portion that completes its first-pass reading (progress = −∞), null = not complete */
    fun finishOrds(data: StudyData, catalog: List<ItemInfo>, blocks: List<PlannedBlock>, progress: Map<String, ItemProgress>): Map<String, Long?> {
        val items = catalog.filter { isFirstRead(it) }.mapNotNull { i -> key(data, i.id)?.let { it to i } }
        val need = HashMap<String, Double>()
        items.forEach { (_, i) -> need[i.id] = i.minutes * (1.0 - (progress[i.id]?.done ?: 0.0)).coerceIn(0.0, 1.0) }
        val done = HashMap<String, Long>()
        need.filterValues { it < 1.0 }.keys.forEach { done[it] = Long.MIN_VALUE }
        val got = HashMap<String, Double>()
        for (b in blocks.sortedWith(compareBy({ it.epochDay }, { it.start }))) for ((pi, p) in b.portions.withIndex()) {
            if (!isFirstRead(p) || done.containsKey(p.itemId)) continue
            val n = need[p.itemId] ?: continue
            val g = (got[p.itemId] ?: 0.0) + p.minutes; got[p.itemId] = g
            if (g >= n - 1.0) done[p.itemId] = ord(b, pi)
        }
        return items.groupBy({ it.first }, { it.second }).mapValues { (_, l) -> if (l.all { done.containsKey(it.id) }) l.maxOf { done.getValue(it.id) } else null }
    }

    /** per key: the time its first-pass reading starts in the plan (keys already started in [PlanInput.progress] are left out) */
    fun firstOrds(data: StudyData, blocks: List<PlannedBlock>, progress: Map<String, ItemProgress>): Map<String, Long> {
        val out = HashMap<String, Long>()
        val started = progress.filterValues { it.done > 0.0 }.keys.mapNotNull { key(data, it) }.toSet()
        for (b in blocks) for ((pi, p) in b.portions.withIndex()) if (isFirstRead(p)) { val k = key(data, p.itemId) ?: continue
            if (k in started) continue
            val o = ord(b, pi); if ((out[k] ?: Long.MAX_VALUE) > o) out[k] = o }
        return out
    }

    /** the time the last pass-1 lesson test portion (tt:key:1) of each lesson is planned */
    fun testOrds(blocks: List<PlannedBlock>): Map<String, Long> {
        val out = HashMap<String, Long>()
        for (b in blocks) for ((pi, p) in b.portions.withIndex()) if (p.itemId.startsWith("tt:") && p.pass <= 1 && p.kind == TaskKind.TEST_TALIFI) {
            val s = p.itemId.split(':'); if (s.size < 3) continue
            val k = s[1] + ":" + s[2]; val o = ord(b, pi); if ((out[k] ?: Long.MIN_VALUE) < o) out[k] = o }
        return out
    }

    /** v10 (fix 2): the time of the same-day «چک فوری» (ck:book:n) of each lesson */
    fun checkOrds(blocks: List<PlannedBlock>): Map<String, Long> {
        val out = HashMap<String, Long>()
        for (b in blocks) for ((pi, p) in b.portions.withIndex()) if (p.itemId.startsWith("ck:")) {
            val s = p.itemId.split(':'); if (s.size < 3) continue
            val k = s[1] + ":" + s[2]; val o = ord(b, pi); if ((out[k] ?: Long.MAX_VALUE) > o) out[k] = o }
        return out
    }

    /** the data's own hard lesson ← lesson edges (a lesson there needs its base read AND its lesson test done) */
    fun hardLessonEdges(data: StudyData): Map<String, List<String>> = data.prereqs.hard.mapValues { (_, l) -> l.filter { !it.startsWith("pre:") } }.filterValues { it.isNotEmpty() }

    /**
     * violations (start-based, the real order): a lesson's first reading STARTS before every first-pass reading minute
     * of a prerequisite is done (unless a [BRIDGE] review of that prerequisite comes on or before that day); with
     * [withTests], also before the pass-1 lesson test of a data-hard lesson prerequisite (read + tested, as the planner
     * itself requires).
     */
    fun violations(data: StudyData, catalog: List<ItemInfo>, blocks: List<PlannedBlock>, progress: Map<String, ItemProgress>, withTests: Boolean = true): List<String> {
        val fin = finishOrds(data, catalog, blocks, progress)
        val first = firstOrds(data, blocks, progress)
        // v10 (fix 2): a data-hard base needs its same-day «چک فوری» before the dependent starts (was: its lesson test)
        val tests = if (withTests) checkOrds(blocks) else emptyMap()
        val hard = if (withTests) hardLessonEdges(data) else emptyMap()
        val bridges = blocks.flatMap { b -> b.portions.filter { it.detail.startsWith(BRIDGE) }.mapNotNull { p -> key(data, p.itemId)?.let { it to b.epochDay } } }
            .groupBy({ it.first }, { it.second }).mapValues { it.value.min() }
        val out = mutableListOf<String>()
        fun day(o: Long?) = o?.let { if (it == Long.MIN_VALUE) "−" else (it / 8 / 2000).toString() } ?: "∅"
        for ((k, rs) in edges(data, fin.keys)) {
            val fk = first[k] ?: continue
            val kDay = fk / 8 / 2000
            for (r in rs) {
                val fr = fin[r]
                if ((fr == null || fr > fk) && (bridges[r] ?: Long.MAX_VALUE) > kDay) out += "$k ← $r (${day(fk)} vs ${day(fr)})"
                else if (r in hard[k].orEmpty()) tests[r]?.let { t -> if (t > fk) out += "$k ← check $r (${day(fk)} vs ${day(t)})" }
            }
        }
        return out
    }

    private class It(val item: ItemInfo, val key: String, var left: Double, val bookId: String?, val lessonN: Int?, var deadline: Long, var rank: Int = 0)

    fun apply(planner: Planner, input: PlanInput, catalog: List<ItemInfo>, blocks: List<PlannedBlock>): Pair<List<PlannedBlock>, Report> {
        val data = planner.studyData
        val kd = planner.konkurDay(input.settings)
        val exam = input.settings.finalExamDates.mapNotNull { (k, v) -> JalaliDate.parseOrNull(v)?.let { k to it.toEpochDay() } }.toMap()
        val its = catalog.filter { isFirstRead(it) }.mapNotNull { i ->
            val k = key(data, i.id) ?: return@mapNotNull null
            val left = i.minutes * (1.0 - (input.progress[i.id]?.done ?: 0.0)).coerceIn(0.0, 1.0)
            val parts = i.id.split(':')
            val bookId = parts.getOrNull(1)?.takeIf { data.bookById.containsKey(it) }
            val finalOnly = data.subjectById[i.subjectId]?.let { planner.isFinalOnly(it, input.profile.target) } == true
            It(i, k, left, bookId, parts.getOrNull(2)?.toIntOrNull(), if (finalOnly && bookId != null) (exam[bookId] ?: kd) else kd)
        }
        if (its.isEmpty()) return blocks to Report(0, 0, 0, 0)
        // only the subjects that break the order are refilled; a plan that already keeps it is returned unchanged
        val before = violations(data, catalog, blocks, input.progress, withTests = false)
        fun subj(k: String) = if (k.startsWith("pre:")) k.split(':')[1] else data.bookById[k.substringBefore(':')]?.subjectId
        val touch = before.flatMap { v -> v.substringBefore(" (").split(" ← ").mapNotNull { subj(it.trim()) } }.toSet()
        if (touch.isEmpty()) {
            val left = its.map { it.item.id to it }.toMap()
            for (b in blocks) for (p in b.portions) if (isFirstRead(p)) left[p.itemId]?.let { it.left -= p.minutes }
            val l = its.filter { it.left >= 1.0 }
            return blocks to Report(0, 0, l.sumOf { it.left }.roundToInt(), l.mapNotNull { it.bookId?.let { b -> "$b:${it.lessonN}" } }.toSet().size)
        }
        val byKey = its.groupBy { it.key }
        val itById = its.associateBy { it.item.id }
        val imp = blocks.flatMap { it.portions }.filter { it.importance > 0 }.associate { it.itemId to it.importance }
        val edges = edges(data, byKey.keys)
        val dependents = HashMap<String, MutableList<String>>()
        edges.forEach { (k, rs) -> rs.forEach { dependents.getOrPut(it) { mutableListOf() } += k } }
        // a base takes the earliest deadline of everything that (transitively) needs it
        val dl = byKey.mapValues { (_, l) -> l.minOf { it.deadline } }.toMutableMap()
        repeat(12) { for ((k, rs) in edges) { val d = dl[k] ?: continue; for (r in rs) if ((dl[r] ?: Long.MAX_VALUE) > d) dl[r] = d } }
        byKey.forEach { (k, l) -> l.forEach { it.deadline = dl.getValue(k) } }
        // the planner's own order (first planned time) is the tie-break: the result stays close to the plan
        val firstAt = HashMap<String, Long>()
        val sorted = blocks.sortedWith(compareBy({ it.epochDay }, { it.start }))
        for (b in sorted) for (p in b.portions) if (isFirstRead(p)) key(data, p.itemId)?.let { k -> firstAt.putIfAbsent(k, b.epochDay * 2000 + b.start) }
        val catIdx = catalog.withIndex().associate { it.value.id to it.index }
        its.forEach { it.rank = catIdx[it.item.id] ?: 0 }
        // key → day its first-pass reading was completed (progress: −∞)
        val keyDone = HashMap<String, Long>()
        fun keyFull(k: String) = keyDone.containsKey(k) || byKey[k]?.all { it.left < 1.0 } == true
        byKey.keys.filter { keyFull(it) }.forEach { keyDone[it] = Long.MIN_VALUE }
        val hard = hardLessonEdges(data)
        // a data-hard lesson base also needs its lesson test first (the planner's rule: read + tested): the dependent
        // starts on a later day than the base's last reading, so the base's test fits in between
        // v9 B (I5 / V9PrereqTest at 600′: the refill put ریاضی ۱۰ درس ۲ on d74, before the lesson test of درس ۱ on d85): a data-hard
        // base must also be TESTED on an earlier day ([violations] with tests); the lesson tests stay where they are
        // v10 (fix 2): «read + same-day check» replaces «read + tested on an earlier day»: a data-hard base read on the same day
        // (earlier slot) is enough; the planner places its «چک فوری» right after the reading
        fun ready(k: String, day: Long) = edges[k].orEmpty().all { keyFull(it) } && hard[k].orEmpty().all { r -> (keyDone[r] ?: Long.MIN_VALUE) <= day }
        val placeCache = HashMap<Long, Place>()
        fun bookOk(day: Long, it: It): Boolean = bookOk(planner, input, day, it.item.kind, it.bookId, placeCache)
        val bridgedKeys = HashSet<String>()
        var bridged = 0
        // v9 B (row 53b): an in-class slot («داخل کلاس») takes light book work only — the next TEXTBOOK reading, never a video
        fun pick(day: Long, sid: String?, textbookOnly: Boolean = false): It? {
            val cands = its.filter { it.left >= 1.0 && it.deadline > day && bookOk(day, it) && ready(it.key, day) && (!textbookOnly || it.item.kind == TaskKind.READ_TEXTBOOK) }
            val pool = cands.filter { it.item.subjectId in touch && (sid == null || it.item.subjectId == sid) }.ifEmpty { if (sid == null) emptyList() else return null }
            return pool.minWithOrNull(compareBy<It>({ if (it.left < it.item.minutes - 1.0) 0 else 1 }, { it.deadline }, { firstAt[it.key] ?: Long.MAX_VALUE }, { it.rank }))
        }
        val out = sorted.toMutableList()
        for (i in out.indices) {
            val b = out[i]
            val reads = b.portions.filter { isFirstRead(it) && key(data, it.itemId) != null }
            if (reads.isEmpty()) continue
            if (b.subjectId !in touch && reads.none { it.subjectId in touch }) {
                // untouched subject: its reading stays where the plan put it (counted for cross-subject readiness)
                for (p in reads) itById[p.itemId]?.let { n -> n.left -= p.minutes; if (byKey.getValue(n.key).all { it.left < 1.0 }) keyDone.putIfAbsent(n.key, b.epochDay) }
                continue
            }
            // v9 B (I5 s45 360′: a math slot that also held 12′ of منطق ۱۰ درس ۷ was refilled with math only, so منطق ۷ ended 11′
            // short and منطق ۸ — untouched, left where the plan put it — started before its base was read): the reading of a subject
            // that keeps its order stays in the slot as it is; only the touched subjects' reading minutes are refilled
            val inClass = b.note == IN_CLASS_NOTE
            val keep = reads.filter { it.subjectId !in touch }
            for (p in keep) itById[p.itemId]?.let { n -> n.left -= p.minutes; if (byKey.getValue(n.key).all { it.left < 1.0 }) keyDone.putIfAbsent(n.key, b.epochDay) }
            var room = reads.filter { it.subjectId in touch }.sumOf { it.minutes }.toDouble()
            val newPs = keep.toMutableList()
            // the slot keeps its subject; when that subject has nothing ready, any subject with ready work may use it
            var sid: String? = b.subjectId
            // v9 (PlannerV2Test.blockLengthsAreStandard: a 44′ slot refilled with 10′ + 2′ + 25′ stopped at 3 pieces = a 37′ block):
            // (merge A+B: pieces counted beyond the kept own content, as in fix-B) past 3 pieces the refill goes on while the block is still under the standard length after the ramp weeks
            val floorB = if (Load.active(input) && Load.weekNo(data, input, b.epochDay) <= 5) 0 else ReadingConstants.MAIN_BLOCK_MIN
            val otherMin = b.portions.filter { it !in reads }.sumOf { it.minutes }
            while (room >= 5 && (newPs.size - keep.size < 3 || (newPs.size - keep.size < 6 && newPs.sumOf { it.minutes } + otherMin < floorB))) {
                // the plan's own content stays wherever it already keeps the order (reviews, tests and lengths stay exact)
                // v9 B (I5/V9Prereq: a 60′ own portion was appended after a 39′ base had already used the slot, so the block grew past
                // its slot, overlapped the next one and Tidy cut the reading → its dependent started before it was read): own content
                // is kept only when it still fits the slot's room; otherwise [pick] takes the same item for the room that is left
                val own = reads.firstOrNull { p -> p.subjectId in touch && (!inClass || p.kind == TaskKind.READ_TEXTBOOK) && p.minutes <= room + 0.5 && newPs.none { it.itemId == p.itemId } && itById[p.itemId]?.let { n -> n.left >= p.minutes - 0.5 && n.deadline > b.epochDay && ready(n.key, b.epochDay) && bookOk(b.epochDay, n) } == true }
                if (own != null) {
                    newPs += own; val n = itById.getValue(own.itemId); n.left -= own.minutes; room -= own.minutes
                    if (byKey.getValue(n.key).all { it.left < 1.0 }) keyDone.putIfAbsent(n.key, b.epochDay)
                    continue
                }
                val n = pick(b.epochDay, sid, inClass) ?: if (sid != null) { sid = null; continue } else break
                // a base still unread with the lesson's deadline close: a short bridge review of it first
                val m = min(room, n.left)
                val orig = reads.firstOrNull { o -> o.itemId == n.item.id && o.minutes.toDouble() <= m + 0.5 && newPs.none { it === o } }
                newPs += orig ?: Portion(n.item.id, n.item.kind, n.item.subjectId, Fa.text(n.item.title), "دور اول · به ترتیب پیش‌نیاز",
                    (if (room - m < 5) room.roundToInt() else m.roundToInt()).coerceAtLeast(1), (m / n.item.minutes).coerceIn(0.0, 1.0), 1, bookId = n.bookId, lessonN = n.lessonN, importance = imp[n.item.id] ?: 2)
                val used = newPs.last().minutes.toDouble()
                n.left -= used; room -= used
                if (byKey.getValue(n.key).all { it.left < 1.0 }) keyDone.putIfAbsent(n.key, b.epochDay)
            }
            // bridge: lessons whose deadline is within 7 days and whose base is still unread
            if (newPs.size == keep.size) {
                val urgent = its.firstOrNull { it.left >= 1.0 && it.deadline in (b.epochDay + 1)..(b.epochDay + 7) && !ready(it.key, b.epochDay) && (sid == null || it.item.subjectId == b.subjectId) }
                val base = urgent?.let { u -> edges[u.key].orEmpty().firstOrNull { !keyFull(it) && it !in bridgedKeys } }
                if (base != null) {
                    val bi = byKey.getValue(base).first()
                    newPs += Portion(bi.item.id, TaskKind.REVIEW, bi.item.subjectId, Fa.text(bi.item.title), "$BRIDGE — پیش از ${Fa.text(urgent.item.title)}",
                        min(15, room.toInt()).coerceAtLeast(5), 0.0, 1, bookId = bi.bookId, lessonN = bi.lessonN, importance = imp[bi.item.id] ?: 2)
                    bridgedKeys += base; keyDone.putIfAbsent(base, b.epochDay); bridged++
                }
            }
            val others = b.portions.filter { it !in reads }
            // v9 C (PlannerV2Test.blockLengthsAreStandard: a 60′ slot whose subject had only 15′ ready left a 15′ reading block after
            // the A+B merge): a refill that would leave a block of at least the standard length shorter than it after the ramp gives
            // the slot up instead — its picked minutes go back to the queue (the tail puts them into free gaps in prerequisite order)
            val fresh = newPs.drop(keep.size)
            if (floorB > 0 && keep.isEmpty() && fresh.isNotEmpty() && fresh.none { it.detail.startsWith(BRIDGE) } && b.minutes >= floorB && (newPs + others).sumOf { it.minutes } < floorB &&
                    others.none { it.kind.isTest || it.kind == TaskKind.ANALYSIS }) {
                for (p in fresh) itById[p.itemId]?.let { n -> n.left += p.minutes; if (keyDone[n.key] == b.epochDay && byKey.getValue(n.key).any { it.left >= 1.0 }) keyDone.remove(n.key) }
                val ps0 = keep + others
                if (ps0.isEmpty()) { out[i] = b.copy(portions = emptyList(), end = b.start); continue }
                out[i] = b.copy(portions = ps0, subjectId = ps0.first().subjectId, title = ps0.first().title, kind = ps0.first().kind, end = b.start + ps0.sumOf { it.minutes }); continue
            }
            val ps = newPs + others
            if (ps.isEmpty()) { out[i] = b.copy(portions = emptyList(), end = b.start); continue }
            val m = ps.sumOf { it.minutes }
            val first = ps.first()
            out[i] = b.copy(portions = ps, subjectId = first.subjectId, title = first.title, kind = first.kind, end = b.start + m)
        }
        var res = out.filter { it.portions.isNotEmpty() }
        // tail: reading the refill could not put back (its slot's subject had nothing ready then) goes into the free
        // gaps of the first days after all its prerequisites are read, before its deadline (v9: more hours never
        // fewer lessons fully read). Kept only when it adds no violation.
        if (its.any { it.left >= 1.0 }) {
            val v0 = violations(data, catalog, res, input.progress, withTests = false).size
            val tail = tailPlace(planner, input, catalog, res, its.filter { it.left >= 1.0 }, edges, imp, placeCache)
            if (tail.isNotEmpty()) {
                val cand = (res + tail.map { it.first }.distinct()).sortedWith(compareBy({ it.epochDay }, { it.start }))
                if (violations(data, catalog, cand, input.progress, withTests = false).size <= v0) { res = cand; tail.forEach { (_, p) -> p.first.left -= p.second } }
            }
        }
        val left = its.filter { it.left >= 1.0 }
        val v = violations(data, catalog, res, input.progress, withTests = false).size
        return res to Report(v, bridged, left.sumOf { it.left }.roundToInt(), left.mapNotNull { it.bookId?.let { b -> "$b:${it.lessonN}" } }.toSet().size)
    }

    /** blocks for the reading still left, each in a free gap (windows minus every block and its break) on a day after
     *  its prerequisites are fully read; returns (block, (item, minutes placed)) */
    private fun tailPlace(planner: Planner, input: PlanInput, catalog: List<ItemInfo>, blocks: List<PlannedBlock>, left: List<It>, edges: Map<String, Set<String>>,
                          imp: Map<String, Int>, placeCache: HashMap<Long, Place>): List<Pair<PlannedBlock, Pair<It, Double>>> {
        val data = planner.studyData
        val kd = planner.konkurDay(input.settings)
        val fin = finishDays(data, catalog, blocks, input.progress)
        val out = mutableListOf<Pair<PlannedBlock, Pair<It, Double>>>()
        val byDay = blocks.groupBy { it.epochDay }.mapValues { it.value.toMutableList() }.toMutableMap()
        val hard = hardLessonEdges(data)
        val need = HashMap<It, Double>(); left.forEach { need[it] = it.left }
        val readyDay = left.associateWith { n ->
            val hardR = hard[n.key].orEmpty()
            edges[n.key].orEmpty().maxOfOrNull { r -> (fin[r] ?: Long.MAX_VALUE).let { f -> if (r in hardR && f != Long.MAX_VALUE && f != Long.MIN_VALUE) f + 1 else f } } ?: Long.MIN_VALUE }
        val order = left.filter { readyDay.getValue(it) != Long.MAX_VALUE }.sortedWith(compareBy({ it.deadline }, { it.rank }))
        if (order.isEmpty()) return out
        // v9 engine5 (PlannerV2Test.blockLengthsAreStandard: the tail made 8′–35′ reading blocks): one block per free gap, filled with
        // the ready readings in deadline order (several lessons may share it), and kept only when it reaches the block floor —
        // 40′ after the ramp weeks (15′ inside them); what still does not fit stays reported as pass-1 minutes left
        val first = max(input.startDay, order.minOf { readyDay.getValue(it) }.coerceAtLeast(input.startDay))
        for (day in first until kd - 2) {
            if (order.none { (need[it] ?: 0.0) >= 1.0 }) break
            if (planner.isFinalExamDay(day, input.settings)) continue
            val info = runCatching { planner.dayInfo(day, input) }.getOrNull()
            if (info == null || info.budget <= 0) continue
            val ramp = Load.active(input) && Load.weekNo(data, input, day) <= 5
            val floor = if (ramp) 15 else 40
            val list = byDay[day].orEmpty()
            var free = info.budget - list.filter { !it.optional }.sumOf { it.minutes }
            var gaps = info.windows
            for (o in list) gaps = planner.subtract(gaps, TimeRange(o.start - 10, o.end + max(10, o.breakAfter)))
            for (g in gaps) {
                val room0 = minOf(free, 60, g.minutes)
                if (room0 < floor) continue
                var room = room0.toDouble()
                val ps = mutableListOf<Pair<It, Int>>()
                for (n in order) {
                    if (room < 1.0 || ps.size >= 3) break
                    val nd = need[n] ?: 0.0
                    if (nd < 1.0 || readyDay.getValue(n) > day || n.deadline <= day || !bookOk(planner, input, day, n.item.kind, n.bookId, placeCache)) continue
                    val m = kotlin.math.floor(min(room, kotlin.math.ceil(nd - 1e-9)) + 1e-9).toInt()
                    if (m < 1) continue
                    ps += n to m; room -= m
                }
                val tot = ps.sumOf { it.second }
                if (tot < floor) continue
                val portions = ps.map { (n, m) -> Portion(n.item.id, n.item.kind, n.item.subjectId, Fa.text(n.item.title), "دور اول · ادامه‌ی خواندن همین درس", m,
                    (m / n.item.minutes).coerceIn(0.0, 1.0), 1, bookId = n.bookId, lessonN = n.lessonN, importance = imp[n.item.id] ?: 2) }
                val f = ps.first().first
                val b = PlannedBlock(day, g.start, g.start + tot, f.item.subjectId, portions.first().title, portions, 10, planner.phaseOf(day, input.settings).id, 1, kind = f.item.kind, note = "دور اول")
                for ((n, m) in ps) { out += b to (n to m.toDouble()); need[n] = (need[n] ?: 0.0) - m }
                byDay.getOrPut(day) { mutableListOf() } += b
                free -= tot
            }
        }
        return out
    }
}
