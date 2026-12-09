package ir.konkur.engine

import kotlinx.serialization.Serializable
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/* =====================================================================================================================
 * v7 «تنظیم خودکار»: every decision the engine can take is automatic by default, each with its own switch and a
 * master switch. When a switch is off the engine only returns a one-line warning and the fix (never applies it).
 * ===================================================================================================================== */
@Serializable
data class AutoSettings(
    val all: Boolean = true,
    val balance: Boolean = true,
    val breaks: Boolean = true,
    val reflow: Boolean = true,
    val missed: Boolean = true,
    val avoidance: Boolean = true,
    val review: Boolean = true,
    val sleep: Boolean = true,
    val strictness: Boolean = true,
    val notifTiming: Boolean = true,
    val todayLayout: Boolean = true,
    val videoChoice: Boolean = true
) {
    fun on(key: String): Boolean = all && when (key) {
        "balance" -> balance; "breaks" -> breaks; "reflow" -> reflow; "missed" -> missed; "avoidance" -> avoidance; "review" -> review
        "sleep" -> sleep; "strictness" -> strictness; "notifTiming" -> notifTiming; "todayLayout" -> todayLayout; "videoChoice" -> videoChoice
        else -> false
    }
    companion object {
        val KEYS = listOf("balance" to "تعادل درس‌های سخت و سبک", "breaks" to "استراحت‌ها", "reflow" to "جابه‌جایی بعد از طول کشیدن جلسه",
            "missed" to "جبران جلسه‌های جاافتاده", "avoidance" to "درس‌هایی که عقب می‌افتن", "review" to "فاصله‌ی مرورها", "sleep" to "محافظت از خواب",
            "strictness" to "بالا رفتن سخت‌گیری", "notifTiming" to "زمان اعلان‌ها", "todayLayout" to "چیدن امروز", "videoChoice" to "فیلم یا خواندن وقتی معلوم نیست")
    }
}

/** one automatic change: logged, shown once as a quiet line, undoable, listed in «تغییرات خودکار امروز» */
@Serializable
data class AutoChange(val time: Long, val day: Long, val key: String, val line: String, val undoToken: String? = null)

/* ===================================================================== difficulty & balance */
object Balance {
    private val HARD = mapOf("math" to 3, "arabic" to 3, "philosophy_logic" to 3, "economy" to 2, "english" to 2, "literature" to 2, "hoosh_moallemi" to 2)

    /** 1 (light) … 6 (hardest): subject hardness + the student's weakness + block type */
    fun difficulty(b: PlannedBlock, levelOf: (String) -> Level): Int {
        val sid = b.subjectId ?: return 1
        var d = HARD[sid] ?: 1
        val lv = levelOf(sid)
        if (lv == Level.ZERO || lv == Level.VERY_WEAK) d += 1
        if (sid == "literature" && b.portions.any { it.itemId.contains("aroz") || it.title.contains("عروض") }) d += 1
        d += when {
            b.optional || b.kind.isShortKind || b.kind.isReview -> -1
            b.kind == TaskKind.ANALYSIS -> 0
            b.kind == TaskKind.VIDEO || b.kind == TaskKind.READ_TEXTBOOK || b.kind.isTest || b.kind == TaskKind.PREREQ -> 1
            else -> 0
        }
        return d.coerceIn(1, 6)
    }
    fun hard(b: PlannedBlock, levelOf: (String) -> Level) = difficulty(b, levelOf) >= 4

    data class Issue(val rule: String, val line: String, val blockIds: List<String>)

    const val MAX_HEAVY_RUN = 90

    /** no two hard back-to-back, ≤ 90 heavy minutes without a light block, no hard block in the last hour before the wind-down */
    fun check(day: List<PlannedBlock>, bedLimit: Int, levelOf: (String) -> Level): List<Issue> {
        val bs = day.filter { !it.optional }.sortedBy { it.start }
        val out = mutableListOf<Issue>()
        for ((a, b) in bs.zipWithNext()) if (hard(a, levelOf) && hard(b, levelOf) && b.start - a.end <= 30 &&
            !(a.portions.any { it.itemId.startsWith("dp:t:") } && b.kind == TaskKind.ANALYSIS))
            out += Issue("hard_pair", "تعادل نیست: این درس سخته و درس بعدی هم سخته", listOf(a.id, b.id))
        var run = 0; var runIds = mutableListOf<String>()
        for ((i, b) in bs.withIndex()) {
            val gap = if (i == 0) 999 else b.start - bs[i - 1].end
            if (gap > 30) { run = 0; runIds = mutableListOf() }
            if (difficulty(b, levelOf) >= 3) { run += b.minutes; runIds += b.id } else { run = 0; runIds = mutableListOf() }
            if (run > MAX_HEAVY_RUN) { out += Issue("heavy_run", "تعادل نیست: بیش از ${Fa.digits(MAX_HEAVY_RUN)} دقیقه درس سنگین پشت هم", runIds.toList()); run = 0; runIds = mutableListOf() }
        }
        for (b in bs) if (hard(b, levelOf) && b.end > bedLimit - 60 && b.start >= bedLimit - 120)
            out += Issue("late_hard", "تعادل نیست: درس سخت نزدیک خواب", listOf(b.id))
        return out
    }
}

/* ===================================================================== move / swap with auto-rearrange */
object Moves {
    data class Result(val blocks: List<PlannedBlock>, val movedOut: List<PlannedBlock>, val changed: Int, val notice: String?,
                      val warning: String?, val undo: List<PlannedBlock>, val error: String? = null, val nearest: Int? = null)

    /** nearest valid start for a block of [minutes] in [windows] (null = none today) */
    fun nearestStart(target: Int, minutes: Int, windows: List<TimeRange>): Int? =
        windows.filter { it.minutes >= minutes }.map { w -> target.coerceIn(w.start, w.end - minutes) }.minByOrNull { abs(it - target) }

    /** lays [order] into the windows from the first start, the pinned block at its time; breaks from the table */
    private fun lay(order: List<PlannedBlock>, windows: List<TimeRange>, pinned: PlannedBlock?, pinStart: Int?): Pair<List<PlannedBlock>, List<PlannedBlock>> {
        val out = mutableListOf<PlannedBlock>(); val over = mutableListOf<PlannedBlock>()
        val ws = windows.sortedBy { it.start }
        if (ws.isEmpty()) return emptyList<PlannedBlock>() to order
        val pinEnd = if (pinned != null && pinStart != null) pinStart + pinned.minutes else null
        var wi = 0; var t = ws[0].start
        var sinceLong = 0; var since15 = 0
        var prev: PlannedBlock? = null
        for (b in order) {
            if (b === pinned && pinStart != null) {
                val p = b.copy(start = pinStart, end = pinStart + b.minutes, id = "${b.epochDay}-$pinStart")
                if (prev != null) out[out.lastIndex] = prev.copy(breakAfter = max(0, pinStart - prev.end))
                out += p; prev = p; t = p.end + V7Day.MIN_BREAK
                wi = ws.indexOfFirst { pinStart >= it.start && pinStart < it.end }.coerceAtLeast(0)
                continue
            }
            var placed = false
            while (wi < ws.size && !placed) {
                val w = ws[wi]
                var s = max(t, w.start)
                // never on top of the pinned block
                if (pinStart != null && pinEnd != null && s < pinEnd + V7Day.MIN_BREAK && s + b.minutes > pinStart - V7Day.MIN_BREAK && pinned !in out.map { it }) {
                    // the pinned block comes later in [order]; leave room before it only if this one fits before
                    if (s + b.minutes + V7Day.MIN_BREAK > pinStart) s = pinEnd + V7Day.MIN_BREAK
                }
                if (s + b.minutes <= w.end) {
                    val nb = b.copy(start = s, end = s + b.minutes, id = "${b.epochDay}-$s")
                    if (prev != null && prev.end <= s) {
                        val gap = s - prev.end
                        out[out.lastIndex] = prev.copy(breakAfter = if (gap <= 30) gap else 0, breakTip = if (gap in 1..30) V7Day.breakTip(gap, prev.activity, out.size) else null)
                    }
                    sinceLong += nb.minutes; since15++
                    val brk = V7Day.breakAfter(nb, b, sinceLong, since15)
                    if (brk >= 20) { sinceLong = 0; since15 = 0 } else if (brk >= 15) since15 = 0
                    out += nb; prev = nb; t = nb.end + brk; placed = true
                } else { wi++; if (wi < ws.size) t = ws[wi].start; sinceLong = 0; since15 = 0 }
            }
            if (!placed) over += b
        }
        if (prev != null) out[out.lastIndex] = prev.copy(breakAfter = 0)
        return out.sortedBy { it.start } to over
    }

    /** greedy order: alternate hard and light, keep the original order otherwise (deterministic) */
    fun balancedOrder(list: List<PlannedBlock>, levelOf: (String) -> Level, fixedFirst: PlannedBlock? = null): List<PlannedBlock> {
        val left = list.toMutableList(); val out = mutableListOf<PlannedBlock>()
        var last = fixedFirst
        while (left.isNotEmpty()) {
            val lastHard = last?.let { Balance.hard(it, levelOf) } == true
            // a test is always followed by its own analysis
            val pair = if (last != null && last.portions.any { it.itemId.startsWith("dp:t:") }) left.firstOrNull { it.kind == TaskKind.ANALYSIS } else null
            val pick = pair ?: if (lastHard) left.firstOrNull { !Balance.hard(it, levelOf) && it.kind != TaskKind.ANALYSIS } ?: left.first()
                else left.firstOrNull { it.kind != TaskKind.ANALYSIS || last?.portions?.any { p -> p.itemId.startsWith("dp:t:") } == true } ?: left.first()
            out += pick; left.remove(pick); last = pick
        }
        return out
    }

    private fun sig(bs: List<PlannedBlock>) = bs.sortedBy { it.start }.map { it.portions.map { p -> p.itemId } }

    /**
     * «ببر به…»: [id] moves to [target] (minute). The other blocks of the day are re-laid around it; with
     * [auto.balance] the order is rebalanced automatically (one-line notice + undo), else only a warning is returned.
     */
    fun move(day: List<PlannedBlock>, id: String, target: Int, windows: List<TimeRange>, bedLimit: Int, levelOf: (String) -> Level,
             auto: AutoSettings = AutoSettings()): Result {
        val bs = day.filter { !it.optional }.sortedBy { it.start }
        val opt = day.filter { it.optional }
        val m = bs.firstOrNull { it.id == id } ?: return Result(day, emptyList(), 0, null, null, day, "این جلسه پیدا نشد")
        val inside = windows.any { target >= it.start && target + m.minutes <= it.end }
        if (!inside) {
            val n = nearestStart(target, m.minutes, windows)
            return Result(day, emptyList(), 0, null, null, day, if (n == null) "امروز جای خالی برای این جلسه نیست" else "این ساعت وقت مطالعه نیست · نزدیک‌ترین: ${Fa.clockIso(n)}", n)
        }
        val others = bs.filter { it.id != id }
        val before = others.filter { it.start < target }
        val after = others.filter { it.start >= target }
        val userOrder = before + m + after
        val autoOn = auto.on("balance")
        val order0 = if (autoOn) {
            // candidates: keep the sides, rebalance each; or move the hard blocks before the pinned one to after it
            val c1 = balancedOrder(before, levelOf) + m + balancedOrder(after, levelOf, m)
            val lightBefore = before.filter { !Balance.hard(it, levelOf) }
            val c2 = balancedOrder(lightBefore, levelOf) + m + balancedOrder(before.filter { Balance.hard(it, levelOf) } + after, levelOf, m)
            listOf(c1, c2).minByOrNull { o -> val (l, ov) = lay(o, windows, m, target); Balance.check(l, bedLimit, levelOf).size * 100 + ov.size * 1000 }!!
        } else userOrder
        var (laid, over) = lay(order0, windows, m, target)
        var issues = Balance.check(laid, bedLimit, levelOf)
        var notice: String? = null
        if (autoOn) {
            val (laidU, _) = lay(userOrder, windows, m, target)
            val userIssues = Balance.check(laidU, bedLimit, levelOf)
            if (userIssues.isNotEmpty() && issues.size < userIssues.size) notice = "مرتبش کردم: ${userIssues.first().line.removePrefix("تعادل نیست: ")} نبود · برگردون"
            else if (issues.size >= userIssues.size) { laid = laidU; over = lay(userOrder, windows, m, target).second; issues = userIssues }
        }
        val changed = laid.count { nb -> bs.none { it.start == nb.start && it.portions == nb.portions } }
        check(sig(laid + over).flatten().sorted() == sig(bs).flatten().sorted()) { "coverage changed" }
        val warning = if (issues.isNotEmpty() && notice == null) issues.first().line else null
        return Result((laid + opt).sortedBy { it.start }, over, changed, notice ?: "${Fa.digits(changed)} جلسه جابه‌جا می‌شن · چیزی جا نمی‌مونه", warning, day)
    }

    /** «جابه‌جا کن با…»: the two blocks exchange places (lengths may differ: the day is re-laid) */
    fun swap(day: List<PlannedBlock>, a: String, b: String, windows: List<TimeRange>, bedLimit: Int, levelOf: (String) -> Level): Result {
        val bs = day.filter { !it.optional }.sortedBy { it.start }.toMutableList()
        val ia = bs.indexOfFirst { it.id == a }; val ib = bs.indexOfFirst { it.id == b }
        if (ia < 0 || ib < 0) return Result(day, emptyList(), 0, null, null, day, "این جلسه پیدا نشد")
        val x = bs[ia]; bs[ia] = bs[ib]; bs[ib] = x
        val (laid, over) = lay(bs, windows, null, null)
        val issues = Balance.check(laid, bedLimit, levelOf)
        val changed = laid.count { nb -> day.none { it.start == nb.start && it.portions == nb.portions } }
        return Result((laid + day.filter { it.optional }).sortedBy { it.start }, over, changed, "${Fa.digits(changed)} جلسه جابه‌جا می‌شن · چیزی جا نمی‌مونه",
            issues.firstOrNull()?.line, day)
    }
}

/* ===================================================================== avoidance */
@Serializable
enum class LessonEventType { POSTPONE, SKIP, PARTIAL, DONE, STARTED_LATE }

@Serializable
data class LessonEvent(val day: Long, val minute: Int, val lessonKey: String, val subjectId: String, val type: LessonEventType,
                       val plannedMin: Int = 0, val actualMin: Int = 0, val delayMin: Int = 0)

data class AvoidedLesson(val lessonKey: String, val subjectId: String, val count: Int, val streakDays: Int, val trend: String)

object Avoidance {
    const val THRESHOLD = 2

    /** a lesson avoided ≥ 2 times (postpone / skip / partial) since its last full «خواندم» */
    fun detect(events: List<LessonEvent>): List<AvoidedLesson> {
        val out = mutableListOf<AvoidedLesson>()
        for ((key, evs) in events.groupBy { it.lessonKey }) {
            val sorted = evs.sortedWith(compareBy({ it.day }, { it.minute }))
            val lastDone = sorted.indexOfLast { it.type == LessonEventType.DONE }
            val since = sorted.drop(lastDone + 1).filter { it.type == LessonEventType.POSTPONE || it.type == LessonEventType.SKIP || it.type == LessonEventType.PARTIAL }
            if (since.size >= THRESHOLD) {
                val days = since.map { it.day }.distinct().sorted()
                val recent = since.count { it.day >= (days.last() - 2) }
                val older = since.size - recent
                out += AvoidedLesson(key, since.first().subjectId, since.size, (days.last() - days.first() + 1).toInt(),
                    if (recent > older) "بیشتر شده" else if (recent < older) "کمتر شده" else "ثابت")
            }
        }
        return out.sortedByDescending { it.count }
    }

    /** the student's best hour (most «خواندم» minutes per planned minute), from the logs */
    fun bestHour(events: List<LessonEvent>): Int? = events.filter { it.plannedMin > 0 }.groupBy { it.minute / 60 }
        .mapValues { (_, v) -> v.sumOf { it.actualMin }.toDouble() / v.sumOf { it.plannedMin }.coerceAtLeast(1) }
        .filter { it.value > 0 }.maxByOrNull { it.value }?.key

    /**
     * The next block of an avoided lesson is split into 10–15′ pieces with 5′ breaks, the first piece an easy entry
     * (the lesson's video when the student watches videos, else a 5-line summary), and it moves to the best hour when
     * that hour is free; an easy subject follows it. Nothing is dropped: the same portions stay in the plan.
     */
    fun respond(day: List<PlannedBlock>, avoided: AvoidedLesson, windows: List<TimeRange>, bedLimit: Int, bestHour: Int?, levelOf: (String) -> Level,
                watchesVideo: Boolean): Moves.Result? {
        val target = day.firstOrNull { b -> b.portions.any { lessonKeyOf(it) == avoided.lessonKey } && !b.optional } ?: return null
        val pieces = split(target, watchesVideo)
        val rest = day.filter { it.id != target.id }
        var t = target.start
        val laid = pieces.map { p -> val nb = p.copy(start = t, end = t + p.minutes, id = "${p.epochDay}-$t", breakAfter = V7Day.MIN_BREAK); t = nb.end + V7Day.MIN_BREAK; nb }
        val merged = (rest + laid).sortedBy { it.start }
        // re-lay the day with the first piece at the best hour if possible
        val firstId = laid.first().id
        val targetMinute = bestHour?.let { h -> Moves.nearestStart(h * 60, laid.sumOf { it.minutes } + 5 * (laid.size - 1), windows) } ?: laid.first().start
        val res = Moves.move(merged, firstId, targetMinute, windows, bedLimit, levelOf)
        return if (res.error != null) Moves.Result(merged, emptyList(), laid.size, "${Fa.digits(laid.size)} تیکه‌ی کوتاه شد", null, day) else res
    }

    fun lessonKeyOf(p: Portion): String = p.bookId?.let { b -> "$b:${p.lessonN ?: 0}" } ?: p.itemId.split(':').take(3).joinToString(":")

    fun split(b: PlannedBlock, watchesVideo: Boolean): List<PlannedBlock> {
        val total = b.minutes
        val n = ((total + 14) / 15).coerceIn(2, 4)
        val each = (total / n).coerceIn(10, 15)
        val out = mutableListOf<PlannedBlock>()
        var used = 0
        for (i in 0 until n) {
            val m = if (i == n - 1) (total - used).coerceAtLeast(10) else each
            used += m
            val entry = i == 0
            val ps = if (entry) listOf(Portion("av:${b.id}:entry", if (watchesVideo) TaskKind.VIDEO else TaskKind.REVIEW, b.subjectId ?: "", if (watchesVideo) "فیلم کوتاه" else "خلاصه‌ی ۵ خطی",
                if (watchesVideo) "ورود آسون: فیلم آموزشی همین درس" else "ورود آسون: ۵ خط خلاصه از تیترهای درس", m, 0.0))
                else b.portions.map { p -> p.copy(minutes = max(1, p.minutes * m / total.coerceAtLeast(1))) }
            out += b.copy(portions = ps, start = b.start, end = b.start + m, note = "تیکه‌ی ${Fa.digits(i + 1)} از ${Fa.digits(n)}")
        }
        return out
    }
}

/* ===================================================================== plan validator */
object PlanValidator {
    data class Violation(val rule: String, val day: Long, val blockId: String?, val line: String)

    /** hard rules; returns every violation (empty = valid) */
    fun validate(planner: Planner, input: PlanInput, blocks: List<PlannedBlock>, days: LongRange, excludedLessons: Set<String> = emptySet()): List<Violation> {
        val out = mutableListOf<Violation>()
        val p = input.profile
        val bed = SleepRules.bedLimit(p)
        val exclLessons = excludedLessons
        for (d in days) {
            val bs = blocks.filter { it.epochDay == d }.sortedBy { it.start }
            if (bs.isEmpty()) continue
            val routine = runCatching { planner.routine(d, input) }.getOrNull()
            val teaching = routine?.items?.filter { it.kind == "teaching" || it.kind == OnlineSchool.KIND }.orEmpty()
            for (b in bs) {
                if (b.minutes <= 0 || b.minutes > 240) out += Violation("duration", d, b.id, "مدت ${b.minutes}")
                if (!b.optional && (b.start < p.wakeMinute || b.end > bed)) out += Violation("sleep", d, b.id, "${Fa.clock(b.start)} در وقت خواب")
                if (!b.optional && teaching.any { b.start < it.end && it.start < b.end }) out += Violation("school", d, b.id, "${Fa.clock(b.start)} در ساعت مدرسه")
                for (pt in b.portions) {
                    val key = pt.bookId?.let { "$it:${pt.lessonN}" }
                    if (key != null && key in exclLessons) out += Violation("excluded", d, b.id, "درس حذف‌شده $key")
                }
            }
            for ((a, b) in bs.zipWithNext()) {
                if (a.end > b.start) out += Violation("overlap", d, b.id, "${a.id} / ${b.id}")
                else if (!a.optional && !b.optional && b.start - a.end in 1..4) out += Violation("break", d, b.id, "استراحت ${b.start - a.end}′")
            }
        }
        // prerequisite order: lesson n of a book is not first-read before lesson n−1 (same pass, Konkur reading)
        val firstRead = HashMap<String, Long>()
        for (b in blocks.sortedWith(compareBy({ it.epochDay }, { it.start }))) for (pt in b.portions)
            if (pt.kind == TaskKind.READ_TEXTBOOK && pt.pass <= 1 && pt.bookId != null && pt.lessonN != null && pt.itemId.startsWith("rd:"))
                firstRead.putIfAbsent("${pt.bookId}:${pt.lessonN}", b.epochDay)
        // the real lesson prerequisite map (prereqs.json + prereqs_audit.json «hard» edges), not the lesson numbers:
        // the engine interleaves grades and topics on purpose
        val pr = planner.studyData.prereqs
        for ((k, day) in firstRead) for (req in pr.of(k)) {
            val rd = firstRead[req] ?: continue
            if (rd > day) out += Violation("prereq", day, null, "$k قبل از پیش‌نیازش $req")
        }
        // review spacing: a review never before its due day
        for (b in blocks) for (pt in b.portions) if (pt.kind == TaskKind.REVIEW && pt.dueDay != null && b.epochDay < pt.dueDay)
            out += Violation("review", b.epochDay, b.id, "مرور قبل از موعد")
        return out
    }
}

/* ===================================================================== coverage audit */
object CoverageAudit {
    data class LessonRow(val subjectId: String, val bookId: String, val grade: Int, val lessonN: Int, val title: String, val startPage: Int, val endPage: Int,
                         val pages: Int, val sessions: Int, val study: Int, val review: Int, val test: Int, val plannedPages: Int, val firstDay: Long?,
                         /** only a quick «آشنایی» (no full reading fits before the Konkur at the current pace) */
                         val skimOnly: Boolean = false)
    data class Report(val rows: List<LessonRow>, val total: Int, val scheduled: Int) {
        val fullyRead: Int get() = rows.count { it.sessions > 0 && !it.skimOnly }
        val skimOnly: Int get() = rows.count { it.skimOnly }
        val missing: List<LessonRow> get() = rows.filter { it.sessions == 0 }
        val full: Boolean get() = missing.isEmpty()
        val pct: Double get() = if (total == 0) 1.0 else scheduled.toDouble() / total
    }

    fun of(planner: Planner, input: PlanInput, blocks: List<PlannedBlock>, until: Long, excludedLessons: Set<String> = emptySet()): Report {
        val data = planner.studyData
        val rows = mutableListOf<LessonRow>()
        val ps = blocks.filter { it.epochDay <= until }.flatMap { b -> b.portions.map { b.epochDay to it } }
        val byLesson = ps.filter { it.second.bookId != null && it.second.lessonN != null }.groupBy { "${it.second.bookId}:${it.second.lessonN}" }
        val reviewByItem = ps.filter { it.second.kind.isReview }.groupBy { it.second.itemId.removePrefix("rv:").split(':').let { s -> if (s.size >= 3) "${s[1]}:${s[2]}" else "" } }
        for (s in planner.activeSubjects(input.profile, input.excludedSubjects, input.settings)) {
            for (book in planner.plannableBooks(s, input.profile, input.settings)) for (l in book.lessons) {
                val key = "${book.id}:${l.n}"
                if (key in excludedLessons) continue
                val own = byLesson[key].orEmpty()
                val study = own.count { it.second.kind == TaskKind.READ_TEXTBOOK || it.second.kind == TaskKind.READ_HELPER || it.second.kind == TaskKind.VIDEO || it.second.kind == TaskKind.SKIM }
                val test = own.count { it.second.kind.isTest || it.second.kind == TaskKind.TASHRIHI }
                val review = own.count { it.second.kind.isReview } + reviewByItem[key].orEmpty().size
                val pages = own.filter { (it.second.kind == TaskKind.READ_TEXTBOOK) && it.second.pass <= 1 && it.second.itemId.startsWith("rd:") }
                    .sumOf { po -> if (po.second.pages.isNotEmpty()) po.second.pages.size else (po.second.pageTo ?: po.second.pageFrom ?: 0) - (po.second.pageFrom ?: 0) + if (po.second.pageFrom != null) 1 else 0 }
                val fullRead = own.any { it.second.kind == TaskKind.READ_TEXTBOOK || it.second.kind == TaskKind.READ_HELPER || it.second.kind == TaskKind.VIDEO || it.second.kind == TaskKind.TASHRIHI }
                rows += LessonRow(s.id, book.id, book.grade, l.n, l.title, l.startPage, l.endPage, l.pages, study + test + review, study, review, test, pages, own.minOfOrNull { it.first },
                    skimOnly = !fullRead && own.any { it.second.kind == TaskKind.SKIM })
            }
        }
        return Report(rows, rows.size, rows.count { it.sessions > 0 })
    }
}

/* ===================================================================== detailed report */
@Serializable
data class ReportLog(val day: Long, val minute: Int, val subjectId: String, val lessonKey: String, val plannedMin: Int, val actualMin: Int,
                     val pages: Int = 0, val tests: Int = 0, val correct: Int = 0, val status: String = "done", val postpones: Int = 0)

data class ReportSubject(val subjectId: String, val plannedMin: Int, val actualMin: Int, val pages: Int, val tests: Int, val correct: Int)
data class Detailed(val from: Long, val to: Long, val plannedMin: Int, val actualMin: Int, val pages: Int, val tests: Int, val correct: Int,
                    val postpones: Int, val adherence: Double, val subjects: List<ReportSubject>, val bestHour: Int?, val worstHour: Int?,
                    val avoided: List<AvoidedLesson>, val autoChanges: List<AutoChange>, val sleepAvgMin: Int?, val screenMin: Int?, val studyScreenMin: Int?,
                    val narrative: String)

object DetailedReport {
    fun build(logs: List<ReportLog>, from: Long, to: Long, events: List<LessonEvent> = emptyList(), autoChanges: List<AutoChange> = emptyList(),
              sleepMinutes: List<Int> = emptyList(), screenMin: Int? = null, studyScreenMin: Int? = null, subjectName: (String) -> String = { it }): Detailed {
        val ls = logs.filter { it.day in from..to }
        val planned = ls.sumOf { it.plannedMin }; val actual = ls.sumOf { it.actualMin }
        val subj = ls.groupBy { it.subjectId }.map { (s, v) -> ReportSubject(s, v.sumOf { it.plannedMin }, v.sumOf { it.actualMin }, v.sumOf { it.pages }, v.sumOf { it.tests }, v.sumOf { it.correct }) }
            .sortedByDescending { it.actualMin }
        val byHour = ls.filter { it.plannedMin > 0 }.groupBy { it.minute / 60 }.mapValues { (_, v) -> v.sumOf { it.actualMin }.toDouble() / v.sumOf { it.plannedMin } }
        val best = byHour.maxByOrNull { it.value }?.key; val worst = byHour.minByOrNull { it.value }?.key
        val avoided = Avoidance.detect(events.filter { it.day in from..to })
        val adherence = if (planned == 0) 0.0 else (actual.toDouble() / planned).coerceAtMost(1.0)
        val tests = ls.sumOf { it.tests }; val correct = ls.sumOf { it.correct }
        val postp = ls.sumOf { it.postpones }
        val changes = autoChanges.filter { it.day in from..to }
        val n = StringBuilder()
        n.append("در این بازه ${Fa.digits(actual)} دقیقه از ${Fa.digits(planned)} دقیقه‌ی برنامه انجام شد، یعنی ${Fa.percent(adherence)}. ")
        if (subj.isNotEmpty()) n.append("بیشترین وقت به ${subjectName(subj.first().subjectId)} رسید. ")
        if (tests > 0) n.append("${Fa.digits(tests)} تست زدی و ${Fa.digits(correct)} تاش درست بود. ")
        if (postp > 0) n.append("${Fa.digits(postp)} بار جلسه‌ای عقب افتاد. ")
        if (avoided.isNotEmpty()) n.append("درس ${avoided.first().lessonKey} چند بار عقب افتاد؛ برنامه اون رو تیکه‌تیکه و به ساعت بهترت برد. ")
        if (changes.isNotEmpty()) n.append("${Fa.digits(changes.size)} تغییر خودکار در برنامه انجام شد. ")
        best?.let { n.append("بهترین ساعتت حدود ${Fa.clock(it * 60)} بود. ") }
        return Detailed(from, to, planned, actual, ls.sumOf { it.pages }, tests, correct, postp, adherence, subj, best, worst, avoided, changes,
            sleepMinutes.takeIf { it.isNotEmpty() }?.average()?.roundToInt(), screenMin, studyScreenMin, Tone.clean(n.toString().trim()))
    }
}

/* ===================================================================== textbook · درسنامه · تست split */
@Serializable
enum class SubKind(val fa: String, val explain: String) {
    SKIM("یه نگاه سریع به کل فصل", "فقط تیترها و شکل‌ها رو ببین تا بدونی فصل درباره‌ی چیه"),
    TEXTBOOK("کتاب درسی", "همین صفحه‌های کتاب درسی رو با دقت بخون"),
    DARSNAME("درسنامه‌ی کمک‌درسی", "همین قسمت رو تو کتاب کمک‌درسی‌ات بخون؛ فقط همین قسمت، نه کل کتاب"),
    TEST("تست آموزشی", "تست آسون همین قسمت، بدون عجله؛ بعد هر تست جوابش رو ببین. غلط زدن اولش عادیه"),
    EXERCISE("تمرین کتاب درسی", "تمرین‌های آخر همین صفحه‌ها رو حل کن"),
    TASHRIHI("سؤال نهایی", "سؤال امتحان نهایی همین قسمت رو بنویس"),
    NOTES("حاشیه‌نویسی", "نکته‌ی تازه رو با مداد کنار صفحه‌ی کتاب درسی بنویس"),
    REREAD("مرور با حاشیه‌ها", "کل فصل رو یه بار دیگه با نوشته‌های کنار صفحه مرور کن"),
    SUMMARY("خلاصه کوتاه", "چند خط خلاصه‌ی فصل رو از حفظ بنویس")
}

/**
 * One heading of the student's own helper book mapped to the textbook pages it covers, its درسنامه pages and its
 * تست آموزشی numbers. Typed in «کتاب‌های من»; never taken from a publisher's table of contents. Until the student
 * confirms, the app suggests an equal split of the lesson, marked «تقریبی».
 */
@Serializable
data class HelperSection(val heading: String, val tbFrom: Int, val tbTo: Int, val dnFrom: Int? = null, val dnTo: Int? = null,
                         val testFrom: Int? = null, val testTo: Int? = null, val confirmed: Boolean = false)

@Serializable
data class SubStep(val kind: SubKind, val minutes: Int, val start: Int, val pageFrom: Int? = null, val pageTo: Int? = null,
                   val testFrom: Int? = null, val testTo: Int? = null, val note: String? = null, val section: String? = null, val approx: Boolean = false) {
    /** «کتاب درسی ۲۰′ · ص ۱۲ تا ۱۵» — one line, every number labelled */
    val line: String get() = buildString {
        append(kind.fa); append(" "); append(Fa.digits(minutes)); append(" دقیقه")
        if (pageFrom != null) { append(" · ص "); append(Fa.digits(pageFrom)); if (pageTo != null && pageTo != pageFrom) { append(" تا "); append(Fa.digits(pageTo)) } }
        if (testFrom != null && testTo != null) { append(" · "); append(Fa.digits(testTo - testFrom + 1)); append(" تست، "); append(Fa.digits(testFrom)); append(" تا "); append(Fa.digits(testTo)) }
        if (approx && (kind == SubKind.DARSNAME || kind == SubKind.TEST)) append(" · تقریبی")
    }
}

/**
 * Researched section cycle (9 steps): per chapter one quick skim of the whole chapter; the chapter split by the HEADINGS
 * of the student's helper book; per section textbook pages → درسنامه pages of that heading → its تست آموزشی (untimed,
 * check each answer) → margin notes; after the last section a re-read with the notes and a short summary; timed /
 * mixed chapter tests come ≥ 24 h later from the planner's own test blocks. Ratios ramp with the weeks for a weak
 * student (week 1 mostly textbook). نهایی-only subjects: textbook, then exercises / نهایی-style questions, never Konkur
 * tests. No helper book → its share goes to textbook exercises. Integer minutes, sum exact; test numbers continue.
 */
object Split {
    data class Ratio(val textbook: Int, val darsname: Int, val test: Int, val notes: Int)

    fun ratio(week: Int, finalOnly: Boolean): Ratio = when {
        finalOnly -> Ratio(70, 0, 25, 5)
        week <= 1 -> Ratio(70, 10, 15, 5)
        week <= 3 -> Ratio(60, 15, 20, 5)
        week <= 6 -> Ratio(50, 20, 25, 5)
        else -> Ratio(40, 20, 35, 5)
    }

    /** integer split of [total] by weights, remainder carried to the largest share (sums exactly) */
    fun apportion(total: Int, weights: List<Int>): List<Int> {
        val w = weights.sum().coerceAtLeast(1)
        val raw = weights.map { total * it / w }
        val rem = total - raw.sum()
        val out = raw.toMutableList()
        if (rem != 0 && out.isNotEmpty()) { val i = weights.indices.maxByOrNull { weights[it] }!!; out[i] += rem }
        return out
    }

    /** test counter per lesson (resume where it stopped) */
    class Counter(val next: HashMap<String, Int> = HashMap())

    /** equal split of a lesson into 2–3 page sections, «تقریبی» until the student types the real headings */
    fun defaultSections(startPage: Int, endPage: Int): List<HelperSection> {
        val pages = (endPage - startPage + 1).coerceAtLeast(1)
        val n = ((pages + 2) / 3).coerceAtLeast(1)
        val each = pages / n; val extra = pages % n
        var p = startPage
        return (0 until n).map { i -> val len = each + if (i < extra) 1 else 0
            HelperSection("بخش ${Fa.digits(i + 1)}", p, p + len - 1).also { p += len } }
    }

    fun of(b: PlannedBlock, week: Int, finalOnly: Boolean, ownsHelper: Boolean, ownsTests: Boolean, counter: Counter, perTestMin: Double = 1.5,
           lessonStart: Int? = null, lessonEnd: Int? = null, sections: List<HelperSection>? = null): List<SubStep> {
        val read = b.portions.firstOrNull { (it.kind == TaskKind.READ_TEXTBOOK) && !it.itemId.startsWith("ft:") } ?: return emptyList()
        val readMin = b.portions.filter { it.kind == TaskKind.READ_TEXTBOOK }.sumOf { it.minutes }
        val t0 = b.start + b.portions.takeWhile { it.kind != TaskKind.READ_TEXTBOOK }.sumOf { it.minutes }
        val pf = read.pageFrom; val pt = read.pageTo ?: pf
        if (readMin < 10 || pf == null || pt == null) return listOf(SubStep(SubKind.TEXTBOOK, readMin, t0, pf, pt))
        val r = ratio(week, finalOnly)
        val useDars = ownsHelper && !finalOnly
        val testKind = if (finalOnly) SubKind.TASHRIHI else if (ownsTests) SubKind.TEST else SubKind.EXERCISE
        val secs0 = sections?.takeIf { it.isNotEmpty() } ?: defaultSections(lessonStart ?: pf, lessonEnd ?: pt)
        val secs = secs0.mapNotNull { s -> val a = maxOf(s.tbFrom, pf); val z = minOf(s.tbTo, pt); if (a <= z) Triple(s, a, z) else null }
            .ifEmpty { listOf(Triple(HelperSection("بخش", pf, pt), pf, pt)) }
        data class W(val kind: SubKind, val w: Int, val pf: Int?, val pt: Int?, val sec: HelperSection?)
        val ws = mutableListOf<W>()
        val chapterStart = lessonStart != null && pf == lessonStart
        val chapterEnd = lessonEnd != null && pt == lessonEnd
        if (chapterStart) ws += W(SubKind.SKIM, 4 * (pt - pf + 1), lessonStart, lessonEnd, null)
        for ((s, a, z) in secs) {
            val pages = z - a + 1
            ws += W(SubKind.TEXTBOOK, r.textbook * pages, a, z, s)
            if (useDars) ws += W(SubKind.DARSNAME, r.darsname * pages, s.dnFrom, s.dnTo, s)
            else if (!finalOnly) ws += W(SubKind.EXERCISE, r.darsname * pages, a, z, s)
            ws += W(testKind, r.test * pages, null, null, s)
            ws += W(SubKind.NOTES, r.notes * pages, null, null, s)
        }
        if (chapterEnd) { ws += W(SubKind.REREAD, 6 * (pt - pf + 1), lessonStart, lessonEnd, null); ws += W(SubKind.SUMMARY, 4 * (pt - pf + 1), null, null, null) }
        // steps under 1′ are merged away: keep at most what the minutes allow (≥ 1′ each)
        var list = ws.toList()
        while (list.size > readMin) list = list.filter { it.kind != SubKind.NOTES }.let { if (it.size == list.size) it.dropLast(1) else it }
        val mins = apportion(readMin, list.map { it.w.coerceAtLeast(1) })
        val key = read.bookId?.let { "$it:${read.lessonN}" } ?: read.itemId
        var t = t0
        val out = mutableListOf<SubStep>()
        for ((i, w) in list.withIndex()) {
            val m = mins[i]
            if (m <= 0) continue
            val approx = w.sec?.confirmed != true && sections == null
            val st = when (w.kind) {
                SubKind.TEST -> {
                    val n = (m / perTestMin).toInt().coerceAtLeast(1)
                    val (from, to) = if (w.sec?.testFrom != null && w.sec.testTo != null) w.sec.testFrom to minOf(w.sec.testTo, w.sec.testFrom + n - 1)
                        else (counter.next[key] ?: 1).let { f -> f to f + n - 1 }
                    counter.next[key] = to + 1
                    SubStep(w.kind, m, t, testFrom = from, testTo = to, note = "بدون زمان، جواب هر تست رو همون لحظه چک کن", section = w.sec?.heading, approx = approx)
                }
                SubKind.DARSNAME -> SubStep(w.kind, m, t, w.pf, w.pt, note = "درسنامه‌ی همین بخش در کتاب کمک‌درسی خودت", section = w.sec?.heading, approx = approx)
                SubKind.TASHRIHI -> SubStep(w.kind, m, t, note = "سؤال‌های نهایی همین صفحه‌ها یا تمرین آخر درس", section = w.sec?.heading)
                SubKind.EXERCISE -> SubStep(w.kind, m, t, w.pf, w.pt, note = "تمرین‌ها و خودارزیابی همین صفحه‌ها", section = w.sec?.heading)
                SubKind.NOTES -> SubStep(w.kind, m, t, note = "نکته‌های تازه رو کنار صفحه‌ی کتاب درسی بنویس", section = w.sec?.heading)
                else -> SubStep(w.kind, m, t, w.pf, w.pt, section = w.sec?.heading)
            }
            out += st; t += m
        }
        return out
    }

    /** validator rule: a درسنامه / test step only for a section whose textbook step came first */
    fun orderOk(steps: List<SubStep>): Boolean {
        val seen = HashSet<String?>()
        for (s in steps) {
            if (s.kind == SubKind.TEXTBOOK) seen += s.section
            if ((s.kind == SubKind.DARSNAME || s.kind == SubKind.TEST || s.kind == SubKind.EXERCISE) && s.section !in seen) return false
        }
        return true
    }

/** the sub-step running at [minute] (Today screen, notification, widget) */
    fun current(steps: List<SubStep>, minute: Int): SubStep? = steps.lastOrNull { it.start <= minute }?.takeIf { minute < it.start + it.minutes } ?: steps.firstOrNull { it.start > minute }
}


/* ===================================================================== coverage guard */
/**
 * v7: no lesson may stay with zero sessions before the Konkur. At a «از صفر» pace the full first pass does not fit, and
 * the planner spent the late weeks on extra Konkur-booklet practice («p9») of lessons already read while other lessons
 * were never touched. Those practice slots now go, in order, to a quick «آشنایی» (تورق: headings, key points, the
 * lesson's own questions) of every lesson that would otherwise get nothing. Honest numbers: the audit reports how many
 * lessons get a full reading and how many only this آشنایی.
 */
object CoverageGuard {
    fun apply(planner: Planner, input: PlanInput, blocks: List<PlannedBlock>): List<PlannedBlock> {
        val kd = planner.konkurDay(input.settings)
        // v9 engine5: a plan cut to a horizon (PlanInput.horizonDays) has no lessons after it — «no session before the Konkur»
        // cannot be judged there, so the guard leaves such a plan alone (FlexibilityTest: the 1-hour day's only main block,
        // inside a 10-day horizon, was turned into «آشنایی» skims of lessons that are simply after the horizon)
        if (input.horizonDays != null) return blocks
        val audit = CoverageAudit.of(planner, input, blocks, kd)
        if (audit.full) return blocks
        val data = planner.studyData
        // missing lessons in book / lesson order, Konkur weight first
        val missing = audit.missing.sortedWith(compareByDescending<CoverageAudit.LessonRow> { data.subjectById[it.subjectId]?.coefficient ?: 0.0 }
            .thenBy { it.grade }.thenBy { it.lessonN }).toMutableList()
        val out = blocks.sortedWith(compareBy({ it.epochDay }, { it.start })).toMutableList()
        val inRange = out.withIndex().filter { (_, b) -> b.epochDay in input.startDay..kd && !b.optional && b.portions.isNotEmpty() }
        val p9 = inRange.filter { (_, b) -> b.portions.all { (it.pass >= 9 && (it.kind.isTest || it.kind == TaskKind.ANALYSIS)) } }.map { it.index }
        // then the extra weekly practice blocks (آزمونک، مرور هفتگی/ماهانه، دریل، دفتر خطا), latest first
        // v9 engine3: the weekly / monthly review stays (spaced review matters most to the user; V3 سرباز Friday weekly review)
        val cgv = (System.getProperty("konkur.cg") ?: "").split(',').toSet()
        val light = if ("weekly" in cgv) setOf(TaskKind.MINI_TEST, TaskKind.WEEKLY_REVIEW, TaskKind.MONTHLY_REVIEW, TaskKind.DRILL, TaskKind.ERROR_NOTEBOOK)
            else setOf(TaskKind.MINI_TEST, TaskKind.DRILL, TaskKind.ERROR_NOTEBOOK)
        val extra = inRange.filter { (_, b) -> b.minutes >= 20 && b.portions.all { it.kind in light } }.map { it.index }.reversed()
        val slots = p9 + extra
        val removed = HashSet<Int>()
        val placeCache = HashMap<Long, Place>()
        val weekOf = { d: Long -> (d - (input.planStartDay ?: input.startDay)).floorDiv(7) }
        for (i in slots) {
            if (missing.isEmpty()) break
            if (i in removed) continue
            var b = out[i]
            val isTest = b.portions.any { it.kind.isTest }
            // a test slot takes its own analysis with it (they sit back to back); a lone analysis slot is left alone
            if (!isTest && out.getOrNull(i - 1)?.let { it.epochDay == b.epochDay && it.end == b.start && it.portions.any { p -> p.kind.isTest } } == true) continue
            val nxt = out.getOrNull(i + 1)
            if (isTest && nxt != null && nxt.epochDay == b.epochDay && nxt.start == b.end && nxt.kind == TaskKind.ANALYSIS) { b = b.copy(end = nxt.end); removed += i + 1 }
            // same subject first; another subject only when the slot's subject is still studied elsewhere that week
            val sid = b.subjectId
            // «still studied» = another block of the subject that week (engine3 A/B 20:30: requiring a real study block — konkur.cg=newstill —
            // left 96 lessons without any session on the V5 profile and did not lift سرباز weekly coverage, so the v7 rule stays)
            val stillThisWeek = out.withIndex().any { (j, o) -> j != i && j !in removed && weekOf(o.epochDay) == weekOf(b.epochDay) && !o.optional &&
                o.portions.none { it.pass >= 9 } && ("newstill" !in cgv && o.subjectId == sid || o.portions.any { it.subjectId == sid && it.kind.isMainStudy }) }
            // v9 (PlannerV2Test.everySubjectEveryWeek, سرباز 16/34): a slot that is its subject's only study / Konkur-test block of the
            // week stays — turning it into «آشنایی» (a skim, not study) left the subject untouched that week (v2 rule: every subject
            // every week); the lesson then gets its «آشنایی» from another slot or from the free time below
            fun mainOf(o: PlannedBlock) = o.portions.any { it.subjectId == sid && (it.kind.isMainStudy || it.kind == TaskKind.TEST_KONKUR) }
            fun calWeek(d: Long) = d - Fa.WEEK.indexOf(java.time.LocalDate.ofEpochDay(d).dayOfWeek)
            if (mainOf(b) && out.withIndex().none { (j, o) -> j != i && j !in removed && calWeek(o.epochDay) == calWeek(b.epochDay) && o.epochDay in input.startDay..kd && mainOf(o) }) {
                if (i + 1 in removed && b.end != out[i].end) removed -= i + 1; continue }
            // v9 engine3: a quick «آشنایی» is ~12′ a lesson (titles, key points, end questions), so a slot covers up to 4 lessons
            val per = if ("oldper" in cgv) (if (b.minutes >= 50) 2 else 1) else (b.minutes / ReadingConstants.SKIM_MIN_PER_LESSON).coerceIn(1, 4)
            val take = mutableListOf<CoverageAudit.LessonRow>()
            // v9 engine2: a «آشنایی» uses the paper book — only on a day the book is with the student
            fun bookOk(r: CoverageAudit.LessonRow) = PrereqOrder.bookOk(planner, input, b.epochDay, TaskKind.READ_TEXTBOOK, r.bookId, placeCache)
            repeat(per) {
                val pick = missing.firstOrNull { it.subjectId == sid && bookOk(it) } ?: if (stillThisWeek) missing.firstOrNull { bookOk(it) } else null
                if (pick != null) { missing.remove(pick); take += pick }
            }
            if (take.isEmpty()) { if (i + 1 in removed && b.end != out[i].end) removed -= i + 1; continue }
            val each = b.minutes / take.size
            val ps = take.mapIndexed { j, r ->
                val book = data.bookById[r.bookId]
                val m = if (j == take.lastIndex) b.minutes - each * (take.size - 1) else each
                Portion("sk:${r.bookId}:${r.lessonN}", TaskKind.SKIM, r.subjectId, "${book?.let { Texts.bookShort(it) } ?: r.bookId} — درس ${Fa.digits(r.lessonN)}: ${Fa.text(r.title)}",
                    "آشنایی سریع: تیترها، نکته‌های اصلی و پرسش‌های آخر درس · صفحه‌ی ${Fa.digits(r.startPage)} تا ${Fa.digits(r.endPage)}", m, 0.0,
                    pageFrom = r.startPage, pageTo = r.endPage, bookId = r.bookId, lessonN = r.lessonN)
            }
            out[i] = b.copy(subjectId = take.first().subjectId, title = ps.first().title, portions = ps, kind = TaskKind.SKIM, activity = "memory_conceptual", note = "آشنایی با درس")
        }
        val res = out.filterIndexed { j, _ -> j !in removed }.toMutableList()
        if (missing.isEmpty()) return res
        // v9 engine5 (V7SmartTest.coverageAudit with the researched rates: the last lessons of فارسی/دینی/سلامت دوازدهم had no
        // session, the practice slots were used up): a lesson still without any session gets its «آشنایی» in the day's unused
        // budget — a free gap of its study windows (10′ kept before and after every block), before its deadline (a نهایی-only
        // book: its own exam day), on a day the book is with the student. Nothing planned is taken for it.
        val exam = input.settings.finalExamDates.mapNotNull { (k, v) -> JalaliDate.parseOrNull(v)?.let { k to it.toEpochDay() } }.toMap()
        fun deadline(r: CoverageAudit.LessonRow): Long = data.subjectById[r.subjectId]?.takeIf { planner.isFinalOnly(it, input.profile.target) }?.let { exam[r.bookId] } ?: (kd - 2)
        val byDay = res.groupBy { it.epochDay }.mapValues { it.value.toMutableList() }.toMutableMap()
        val unit = ReadingConstants.SKIM_MIN_PER_LESSON
        for (day in input.startDay until kd - 2) {
            if (missing.isEmpty()) break
            if (planner.isFinalExamDay(day, input.settings)) continue
            val info = runCatching { planner.dayInfo(day, input) }.getOrNull() ?: continue
            val list = byDay[day].orEmpty()
            var free = info.budget - list.filter { !it.optional }.sumOf { it.minutes }
            var gaps = info.windows
            for (o in list) gaps = planner.subtract(gaps, TimeRange(o.start - 10, o.end + max(10, o.breakAfter)))
            for (g in gaps) {
                if (missing.isEmpty() || free < unit) break
                var st = g.start
                while (missing.isEmpty().not() && g.end - st >= unit && free >= unit) {
                    val n = minOf(4, (g.end - st) / unit, free / unit)
                    if (n < 1) break
                    val take = mutableListOf<CoverageAudit.LessonRow>()
                    for (r in missing.toList()) { if (take.size >= n) break
                        if (deadline(r) > day && PrereqOrder.bookOk(planner, input, day, TaskKind.READ_TEXTBOOK, r.bookId, placeCache)) take += r }
                    if (take.isEmpty()) break
                    missing.removeAll(take.toSet())
                    val ps = take.map { r -> val book = data.bookById[r.bookId]
                        Portion("sk:${r.bookId}:${r.lessonN}", TaskKind.SKIM, r.subjectId, "${book?.let { Texts.bookShort(it) } ?: r.bookId} — درس ${Fa.digits(r.lessonN)}: ${Fa.text(r.title)}",
                            "آشنایی سریع: تیترها، نکته‌های اصلی و پرسش‌های آخر درس · صفحه‌ی ${Fa.digits(r.startPage)} تا ${Fa.digits(r.endPage)}", unit, 0.0,
                            pageFrom = r.startPage, pageTo = r.endPage, bookId = r.bookId, lessonN = r.lessonN) }
                    val m = unit * ps.size
                    val nb = PlannedBlock(day, st, st + m, take.first().subjectId, ps.first().title, ps, 10, planner.phaseOf(day, input.settings).id, 1,
                        kind = TaskKind.SKIM, activity = "memory_conceptual", note = "آشنایی با درس")
                    res += nb; byDay.getOrPut(day) { mutableListOf() } += nb
                    free -= m; st += m + 10
                }
            }
        }
        return res.sortedWith(compareBy({ it.epochDay }, { it.start }))
    }
}
