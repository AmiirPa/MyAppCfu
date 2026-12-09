package ir.konkur.engine

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * v6 (the user, 1 Dec): sleep is protected and every study day has its own timed test + analysis.
 *
 * Sleep: bedtime and wake time come from the profile (onboarding / settings / سرباز معلم settings). The engine
 * guarantees at least [MIN_SLEEP] minutes of sleep (an earlier bedtime when the wake time is early) and a
 * [WIND_DOWN]-minute wind-down before bed: no study block may start before waking or end after
 * [bedLimit]. [warning] tells the app when a manual change / overrun / reflow broke that rule.
 */
object SleepRules {
    const val MIN_SLEEP = 7 * 60
    const val WIND_DOWN = 30
    const val WARNING = "این تغییر خواب امشب رو کم می‌کنه. یه بخش بره فردا؟"

    /** bedtime used by the engine: the profile's, never later than wake + 24h − 7h */
    fun bedtime(p: UserProfile): Int {
        val bed = if (p.sleepMinute > p.wakeMinute) p.sleepMinute else 24 * 60 - 1
        val latest = p.wakeMinute + 24 * 60 - MIN_SLEEP
        return min(bed, min(latest, 24 * 60 - 1))
    }
    /** the last minute a study block may end (bedtime − wind-down) */
    fun bedLimit(p: UserProfile): Int = bedtime(p) - WIND_DOWN

    /** windows clipped into [wake, bedLimit] */
    fun clip(p: UserProfile, windows: List<TimeRange>): List<TimeRange> {
        val lo = p.wakeMinute; val hi = bedLimit(p)
        return windows.mapNotNull { w -> val s = max(w.start, lo); val e = min(w.end, hi); if (e - s >= 10) TimeRange(s, e) else null }
    }

    /** blocks of one day that sit in the protected sleep / wind-down time */
    fun intruders(p: UserProfile, day: List<PlannedBlock>): List<PlannedBlock> =
        day.filter { !it.optional && (it.end > bedLimit(p) || it.start < p.wakeMinute) }

    /** the calm warning (null = sleep is fine) */
    fun warning(p: UserProfile, day: List<PlannedBlock>): String? = if (intruders(p, day).isNotEmpty()) WARNING else null
}

/**
 * Every study day gets, after its reading, a timed test of the lesson read that day and its analysis right
 * after it (analysis ≈ the test time or a little more: 10′ → 10′, 15′ → 20′, 20′ → 25′). Minutes scale with
 * that day's reading, so a light ramp day gets a short pair and a long day a longer one. Days that already have
 * tests of that subject are left as they are. The pair is placed inside the day's windows and never in sleep.
 */
object DailyPractice {
    private val READING = setOf(TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER, TaskKind.VIDEO, TaskKind.PREREQ)

    /** v8: smallest day budget that gets a timed test + analysis (10′ + 10′ beside ≥ 25′ of reading) */
    const val MIN_DAY = 45
    /** v8: minutes the planner keeps free for the test + analysis of a day with [budget] minutes */
    fun reserveFor(budget: Int): Int = if (budget >= MIN_DAY) 20 else 0  // 10′ test + 10′ analysis; leftover room makes it longer

    fun testMinutes(readingMinutes: Int): Int = (((readingMinutes * 0.2) / 5.0).roundToInt() * 5).coerceIn(10, 20)
    fun analysisMinutes(testMinutes: Int): Int = (testMinutes + if (testMinutes >= 15) 5 else 0).coerceAtMost(30)

    fun apply(planner: Planner, data: StudyData, input: PlanInput, r: PlanResult): PlanResult {
        if (r.blocks.isEmpty()) return r
        val p = input.profile
        val limit = SleepRules.bedLimit(p)
        val out = mutableListOf<PlannedBlock>()
        for ((day, list0) in r.blocks.groupBy { it.epochDay }.toSortedMap()) {
            val list = list0.sortedBy { it.start }.toMutableList()
            val reading = list.filter { !it.optional }.flatMap { it.portions }.filter { it.kind in READING }
            val hasTest = list.flatMap { it.portions }.any { it.kind.isTest || it.kind == TaskKind.ANALYSIS || it.kind == TaskKind.TASHRIHI }
            if (reading.isEmpty() || hasTest) { out += list; continue }
            val bySubject = reading.groupBy { it.subjectId }.mapValues { (_, v) -> v.sumOf { it.minutes } }
            val top = bySubject.maxByOrNull { it.value }
            if (top == null) { out += list; continue }
            val sid = top.key; val readMin = top.value
            val lastRead = reading.last { it.subjectId == sid }
            val info = runCatching { planner.dayInfo(day, input) }.getOrNull()
            val windows = info?.windows ?: emptyList()
            var t = testMinutes(readMin)
            // v8 (audit): the timed test + analysis lives INSIDE the day's budget (60′ stayed 60′, not 78–80′). When the reading
            // already fills the budget, the last reading block gives the minutes back (its portions keep only the share they
            // still cover, so progress stays exact and the rest is planned again at the next re-plan).
            val budget = info?.budget ?: Int.MAX_VALUE
            if (planner.isFinalExamDay(day, input.settings)) { out += list; continue }
            run {
                val used = list.filter { !it.optional }.sumOf { it.minutes }
                val need = t + analysisMinutes(t)
                var over = used + need - budget
                if (over <= 0) return@run
                // a smaller test first (10′ + 10′), then trim the last reading block (it keeps ≥ 25′)
                while (over > 0 && t > 10) { t -= 5; over = used + t + analysisMinutes(t) - budget }
                if (over <= 0) return@run
                val idx = list.indexOfLast { b -> !b.optional && b.portions.isNotEmpty() && b.portions.all { it.kind in READING } }
                // a day the student limited keeps its one long main block (v7: ≥ 40′); the practice waits for another day
                if (idx < 0 || list[idx].minutes - over < 25 || input.overrides[day]?.totalMinutes != null) { t = 0; return@run }
                val b = list[idx]; val keep = b.minutes - over
                val share = keep.toDouble() / b.minutes
                list[idx] = b.copy(end = b.end - over, split = emptyList(), portions = b.portions.map { PortionSplit.split(it, share).first })
                for (j in idx + 1 until list.size) list[j] = list[j].copy(start = list[j].start - over, end = list[j].end - over)
            }
            if (t < 10) { out += list; continue }
            // v8: room the planner kept free (reserve) but could not fill with a whole block goes to a longer test
            val room = budget - list.filter { !it.optional }.sumOf { it.minutes }
            if (budget != Int.MAX_VALUE && room > t + analysisMinutes(t)) t = max(t, min(20, (room / 2) / 5 * 5))
            fun aFor(tt: Int) = if (budget == Int.MAX_VALUE) analysisMinutes(tt) else min(analysisMinutes(tt), max(10, room - tt))
            var placed: List<PlannedBlock>? = null
            while (placed == null && t >= 10) {
                val a = aFor(t)
                val last = list.last()
                val gap = max(last.breakAfter, 10)
                val s = last.end + gap
                val testEnd = s + t
                val aStart = testEnd + 5
                val aEnd = aStart + a
                // v7: a day the student limited («فقط ۱ ساعت») never grows past that limit
                val cap = input.overrides[day]?.totalMinutes
                val fits = aEnd <= limit && windows.any { it.start <= s && aEnd <= it.end } &&
                    (cap == null || list.filter { !it.optional }.sumOf { it.minutes } + t + a <= cap) &&
                    list.filter { !it.optional }.sumOf { it.minutes } + t + a <= budget
                if (fits) {
                    // v9 row 41: name book + «درس n» + pages; count from the subject's seconds-per-question standard
                    val rBook = lastRead.bookId?.let { data.bookById[it] }
                    val rLesson = rBook?.lessons?.firstOrNull { it.n == lastRead.lessonN }
                    val lname = if (rBook != null && rLesson != null) "${Texts.bookShort(rBook)} درس ${Fa.digits(rLesson.n)}" else null
                    val lpages = rLesson?.let { "، صفحه‌ی ${Fa.digits(it.startPage)} تا ${Fa.digits(it.endPage)}" } ?: ""
                    val lesson = lname ?: Tone.clean(lastRead.title)
                    val per = data.standards.pacingMinutes(sid)
                    val n = max(4, (t / per).toInt())
                    val tid = "dp:t:$sid:$day"
                    // نهایی-only subjects (فارسی، دین و زندگی، زبان، سلامت): a timed written quiz instead of multiple-choice tests
                    val finalOnly = data.subjectById[sid]?.let { planner.isFinalOnly(it, p.target) } == true
                    val q = max(3, t / 4)
                    val test = if (finalOnly) Portion(tid, TaskKind.TASHRIHI, sid, lastRead.title,
                        "${Fa.digits(q)} سؤال امتحانی از $lesson$lpages را روی کاغذ بنویس، با زمان‌سنج", t, 0.0, source = "کتاب کار یا سؤالات امتحانی", lessonN = lastRead.lessonN)
                    else Portion(tid, TaskKind.TEST_TALIFI, sid, lastRead.title,
                        "${Fa.digits(n)} تست از $lesson$lpages با زمان‌سنج، هر تست حدود ${Texts.minutes(per)} دقیقه", t, 0.0, tests = n, perTest = per,
                        source = "کتاب کمک‌درسی تست", lessonN = lastRead.lessonN, pageFrom = rLesson?.startPage, pageTo = rLesson?.endPage)
                    val an = if (finalOnly) Portion("dp:a:$sid:$day", TaskKind.ANALYSIS, sid, lastRead.title,
                        "با پاسخ‌نامه یا متن کتاب تصحیح کن؛ هر جای ناقص را یک بار درست بنویس", a, 0.0, analysisOf = tid, lessonN = lastRead.lessonN)
                    else Portion("dp:a:$sid:$day", TaskKind.ANALYSIS, sid, lastRead.title,
                        "پاسخ همه را بخوان؛ علت هر غلط و نزده را در دفتر خطا بنویس", a, 0.0, tests = n, analysisOf = tid, lessonN = lastRead.lessonN)
                    list[list.lastIndex] = last.copy(breakAfter = gap)
                    placed = listOf(
                        PlannedBlock(day, s, testEnd, sid, (if (finalOnly) "سؤال تشریحی زمان‌دار — " else "تست زمان‌دار — ") + lesson, listOf(test), 5, last.phaseId, last.pass),
                        PlannedBlock(day, aStart, aEnd, sid, (if (finalOnly) "تصحیح پاسخ‌ها — " else "تحلیل تست — ") + lesson, listOf(an), 0, last.phaseId, last.pass))
                } else t -= 5
            }
            out += list
            placed?.let { out += it }
        }
        return r.copy(blocks = out)
    }
}
