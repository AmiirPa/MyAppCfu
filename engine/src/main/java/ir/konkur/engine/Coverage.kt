package ir.konkur.engine

import kotlinx.serialization.Serializable
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * v15.2 (the user: «پوشش‌دهی ضعیف شده … همه چیز رو روشن بگو») — what of the syllabus the plan really holds before the Konkur, in
 * three plain numbers plus the later passes, measured on the FINAL day-by-day blocks:
 *  1. first read: share of the pass-1 reading minutes of every Konkur lesson that is placed before the Konkur;
 *  2. short reviews: of the lessons whose first reading is placed, the share whose short reviews (+1, +3, +7, +21 days; only those
 *     due before Konkur − 2) are ALL placed;
 *  3. second / third / fourth read: the share of each pass's reading placed;
 *  plus the lessons whose first reading is NOT (fully) placed, with their pages — the student sees them by name, nothing is hidden.
 * Pure: computed from a [PlanResult]; read-only on the screen (no button, no hours push).
 */
@Serializable
data class CoverageReport(
    val firstRead: Double = 0.0,
    val shortReviews: Double = 0.0,
    /** passes 2, 3, 4 */
    val laterReads: List<Double> = emptyList(),
    /** the targets: first read, passes 2..4 (the user: 100 / 95 / 90 / 85) */
    val targets: List<Double> = listOf(1.0, 0.95, 0.90, 0.85),
    val lessons: Int = 0,
    val unplaced: List<UnplacedLesson> = emptyList(),
    /** minutes of Konkur reading the student dropped himself (lessons + sections), 0 when none */
    val droppedMinutes: Int = 0
) {
    val unplacedPages: Int get() = unplaced.sumOf { it.pages }
}

@Serializable
data class UnplacedLesson(val key: String, val subjectId: String, val subject: String, val title: String, val pages: Int, val placedShare: Double)

object Coverage {
    val SHORT = listOf(1, 3, 7, 21)
    private val READ = setOf(TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER, TaskKind.VIDEO, TaskKind.PREREQ)
    private fun lessonOf(id: String): String? = id.split(':').let { p -> if (p.size >= 3 && p[2].toIntOrNull() != null) p[1] + ":" + p[2] else null }

    fun of(r: PlanResult, input: PlanInput, data: StudyData): CoverageReport {
        val kd = r.konkurDay
        val got = HashMap<String, Double>(); val lastDay = HashMap<String, Long>()
        val rv = HashMap<String, MutableSet<Int>>()
        for (b in r.blocks) if (b.epochDay < kd && !b.optional) for (p in b.portions) {
            got[p.itemId] = (got[p.itemId] ?: 0.0) + p.minutes + 0.5
            lastDay[p.itemId] = maxOf(lastDay[p.itemId] ?: Long.MIN_VALUE, b.epochDay)
            if (p.itemId.startsWith("rv:")) {
                val rest = p.itemId.removePrefix("rv:"); val iv = rest.substringAfterLast(':').toIntOrNull() ?: continue
                val unit = rest.substringBeforeLast(':')
                if ((unit.split(':').lastOrNull()?.toIntOrNull() ?: 1) > 1) continue
                lessonOf(unit)?.let { rv.getOrPut(it) { HashSet() } += iv }
            }
        }
        // progress already logged counts as placed (the plan starts today)
        input.progress.forEach { (id, pr) -> if (pr.done > 0) r.catalog.firstOrNull { it.id == id }?.let { got[id] = (got[id] ?: 0.0) + it.minutes * pr.done } }
        val items = r.catalog.filter { !it.id.startsWith("dp:") && lessonOf(it.id) != null && it.kind in READ }
        val anyKind = r.catalog.filter { !it.id.startsWith("dp:") && lessonOf(it.id) != null }
        fun share(k: Int): Double {
            // passes 3+ are Konkur test slices in the catalog (no reading items): their share is over all their work
            val ck = items.filter { if (k == 1) it.pass <= 1 else it.pass == k }.ifEmpty { anyKind.filter { it.pass == k } }
            val need = ck.sumOf { it.minutes }
            return if (need <= 0) 0.0 else (ck.sumOf { min(it.minutes, got[it.id] ?: 0.0) } / need).coerceIn(0.0, 1.0)
        }
        val p1 = items.filter { it.pass <= 1 }.groupBy { lessonOf(it.id)!! }
        val full = p1.filter { (_, l) -> l.all { (got[it.id] ?: 0.0) >= it.minutes - 1.0 } }
        var need = 0; var ok = 0
        for ((l, its) in full) {
            val d = its.filter { it.kind == TaskKind.READ_TEXTBOOK }.mapNotNull { lastDay[it.id] }.maxOrNull() ?: continue
            val req = SHORT.filter { d + it < kd - 2 }
            if (req.isEmpty()) continue
            need++
            if (req.all { it in rv[l].orEmpty() }) ok++
        }
        val unplaced = (p1.keys - full.keys).sorted().map { l ->
            val its = p1.getValue(l); val sid = its.first().subjectId
            val pages = its.filter { it.kind == TaskKind.READ_TEXTBOOK }.sumOf { it.pages }
            val placed = its.sumOf { min(it.minutes, got[it.id] ?: 0.0) } / its.sumOf { it.minutes }.coerceAtLeast(1.0)
            UnplacedLesson(l, sid, Fa.text(data.subjectById[sid]?.title ?: sid), Fa.text(its.first().title), pages, placed)
        }
        val t = input.settings.capacityConfig.passTargets
        return CoverageReport(share(1), if (need == 0) 0.0 else ok.toDouble() / need, (2..4).map { share(it) },
            listOf(1.0, t.getOrElse(1) { 0.95 }, t.getOrElse(2) { 0.90 }, t.getOrElse(3) { 0.85 }), p1.size, unplaced)
    }

    /** the full target is reached: first read 100 %, short reviews ≥ 95 %, passes 2..4 ≥ their targets (½ point tolerance) */
    fun meets(c: CoverageReport): Boolean = c.firstRead >= 0.995 && c.unplaced.isEmpty() && c.shortReviews >= 0.95 &&
        c.laterReads.indices.all { i -> c.laterReads[i] >= (c.targets.getOrElse(i + 1) { 0.0 }) - 0.005 }

    /** v15.2: the daily time the full target needs (read-only fact). [basis] "plan" = the day-by-day plan already meets it (0);
     *  "model" = the whole-year time model ([CapacityPlan]: the same lessons, 4 passes at 100/95/90/85 %, the short reviews
     *  +1/+3/+7/+21, tests, mocks, نهایی) found the minimum extra minutes per study day by binary search, verified (X fits, X − 1 not).
     *  The model counts minutes, not clock windows: on a day whose free windows are full the day plan cannot hold more ([note]). */
    @Serializable
    data class Needed(val extraPerDay: Int?, val basis: String, val verified: Boolean, val studyDays: Int = 0)

    /** the whole-year model at the user's targets: passes 1..4 = 100 / 95 / 90 / 85 %, short reviews +1/+3/+7/+21 of [CapacityFirst.SHORT_REVIEW_MIN]′ */
    fun targetConfig(c: CapacityConfig): CapacityConfig {
        val t = c.passTargets.take(4).let { if (it.size < 4) listOf(1.0, 0.95, 0.90, 0.85) else it }
        return c.copy(passTargets = t, passReadShare = c.passReadShare.take(4), testsPerLesson = c.testsPerLesson.take(4),
            finalOnlyPracticeMinutes = c.finalOnlyPracticeMinutes.take(4), passGapPreferred = c.passGapPreferred.take(3), passGapMin = c.passGapMin.take(3),
            reviewOffsets = listOf(CapacityFirst.CHAIN_SHORT) + List(3) { emptyList<Int>() }, reviewMinutes = CapacityFirst.SHORT_REVIEW_MIN)
    }

    fun needed(planner: Planner, input: PlanInput, data: StudyData, current: CoverageReport? = null): Needed {
        val cur = current ?: of(planner.plan(input), input, data)
        if (meets(cur)) return Needed(0, "plan", true)
        val rep = planner.capacityPlan(input, targetConfig(input.settings.capacityConfig))
        return if (rep.feasible) Needed(0, "model", true, rep.studyDays)
            else Needed(if (rep.extraVerified) rep.minExtraPerDay else null, "model", rep.extraVerified, rep.studyDays)
    }

    /** minutes per study day on top of the student's own time for the full target: 0 = fits now; null = not even +10 h */
    fun neededExtraMinutes(planner: Planner, input: PlanInput, data: StudyData, hiExtra: Int = 480, maxRuns: Int = 7, current: CoverageReport? = null): Int? =
        needed(planner, input, data, current).extraPerDay

    /** «تا کنکور: خواندن اول ۹۸٪، مرورهای کوتاه ۹۵٪، خواندن دوم ۴٪» */
    fun line(c: CoverageReport): String {
        val ord = listOf("دوم", "سوم", "چهارم")
        val later = c.laterReads.mapIndexedNotNull { i, v -> if (i == 0 || v >= 0.005) "خواندن ${ord[i]} ${Fa.percent(v)}" else null }
        return "تا کنکور: " + (listOf("خواندن اول ${Fa.percent(c.firstRead)}", "مرورهای کوتاه ${Fa.percent(c.shortReviews)}") + later).joinToString("، ")
    }

    /** the plain change after the student removed / restored content: «X آزاد شد؛ خواندن اول از ۸۶٪ به ۸۹٪» */
    fun changeLine(before: CoverageReport?, after: CoverageReport?, freedMinutes: Int, restored: Boolean): String {
        val head = if (restored) "به برنامه برگشت" + (if (freedMinutes < 0) "؛ حدود ${Fa.duration(-freedMinutes)} به کار برنامه اضافه شد" else "")
            else "حدود ${Fa.duration(freedMinutes.coerceAtLeast(0))} آزاد شد"
        if (before == null || after == null) return head
        val parts = ArrayList<String>()
        fun cmp(name: String, a: Double, b: Double) { if (kotlin.math.abs(b - a) >= 0.005) parts += "$name از ${Fa.percent(a)} به ${Fa.percent(b)}" }
        cmp("خواندن اول", before.firstRead, after.firstRead)
        cmp("مرورهای کوتاه", before.shortReviews, after.shortReviews)
        val ord = listOf("دوم", "سوم", "چهارم")
        for (i in 0 until min(before.laterReads.size, after.laterReads.size)) cmp("خواندن ${ord[i]}", before.laterReads[i], after.laterReads[i])
        val fits = before.unplaced.size - after.unplaced.size
        if (fits > 0) parts += "${Fa.digits(fits)} درس دیگر جا شد"
        return head + if (parts.isEmpty()) "؛ درصدها تقریباً همان ماند" else "؛ " + parts.joinToString("، ")
    }
}

/** v15.2: the student's dropped sections taken out of the Konkur pages of the data (the نهایی pages stay) — pure, reversible */
object SectionDrops {
    fun key(bookId: String, lessonN: Int, sectionIndex: Int) = "$bookId:$lessonN:$sectionIndex"
    fun apply(data: StudyData, keys: Set<String>): StudyData {
        if (keys.isEmpty()) return data
        val byLesson = keys.mapNotNull { k -> val p = k.split(':'); if (p.size == 3) Triple(p[0], p[1].toIntOrNull() ?: return@mapNotNull null, p[2].toIntOrNull() ?: return@mapNotNull null) else null }
            .groupBy({ it.first + ":" + it.second }, { it.third })
        if (byLesson.isEmpty()) return data
        val books = data.books.map { b ->
            if (byLesson.keys.none { it.startsWith(b.id + ":") }) b
            else b.copy(lessons = b.lessons.map { l ->
                val idx = byLesson["${b.id}:${l.n}"] ?: return@map l
                val out = idx.mapNotNull { l.sections.getOrNull(it) }.flatMap { s -> (s.startPage..maxOf(s.startPage, s.endPage)).toList() }.toSet()
                // pages another (kept) section also covers stay
                val keep = l.sections.filterIndexed { i, _ -> i !in idx }.flatMap { s -> (s.startPage..maxOf(s.startPage, s.endPage)).toList() }.toSet()
                val drop = out - keep
                l.copy(konkurPages = l.konkurPages.filter { it !in drop })
            })
        }
        return data.copy(books = books)
    }
    /** minutes of Konkur pass-1 reading the drops take out, from the catalog of a plan without them ([ItemInfo.pages] scaled) */
    fun freedPages(data: StudyData, keys: Set<String>): Int {
        val after = apply(data, keys)
        return data.books.sumOf { b -> b.lessons.sumOf { it.konkurPages.size } } - after.books.sumOf { b -> b.lessons.sumOf { it.konkurPages.size } }
    }
}
