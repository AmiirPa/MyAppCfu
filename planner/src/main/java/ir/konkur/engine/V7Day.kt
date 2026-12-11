package ir.konkur.engine

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/* =====================================================================================================================
 * v7 day polish (the user, 1 Dec):
 *  - precise breaks from the research v5 break table: 5–10′ between blocks, 15′ after two blocks, a 20–30′ long break
 *    after ≈ 90–120′ of work, 5′ between a timed test and its analysis, 10′ after each video segment; never under 5′;
 *  - short leftovers inside a study window (10–50′ after the day's last block) get a real light block
 *    (مرور / کارت‌های حفظی / تست کوتاه), so the study span has no unlabelled minute;
 *  - one-line titles «منطق دهم · درس ۱ · ۲ صفحه», «عروض پایه · فیلم ۰–۱۵′» (full text stays on the detail screen);
 *  - a labelled whole-day timeline (meals, prayer, commute, breaks with exact start–end and a concrete suggestion,
 *    30′ wind-down, free time) and a reflow for an overrun block.
 * ===================================================================================================================== */
object V7Day {
    const val MIN_BREAK = 5
    const val FILL_MIN = 15
    const val FILL_MAX = 30

    private fun isDpTest(b: PlannedBlock) = b.portions.any { it.itemId.startsWith("dp:t:") }
    private fun isAnalysis(b: PlannedBlock) = b.kind == TaskKind.ANALYSIS || b.portions.all { it.kind == TaskKind.ANALYSIS }
    private fun isVideo(b: PlannedBlock) = b.portions.any { it.kind == TaskKind.VIDEO } || b.activity == "video"
    private fun isLight(b: PlannedBlock) = b.kind.isShortKind || b.kind.isReview || b.minutes <= 15
    private fun fixed(b: PlannedBlock) = b.kind == TaskKind.MOCK_EXAM || b.kind == TaskKind.INSTITUTE_EXAM || b.optional

    /** the break-table minutes after [b] given what follows and the work since the last long break */
    fun breakAfter(b: PlannedBlock, next: PlannedBlock?, workSinceLong: Int, blocksSince15: Int, ramp: RampWeek? = null): Int {
        if (next == null) return 0
        val heavy = b.activity == "heavy_analytic" || isVideo(b)
        // v9 checklist 10: during the ramp (rampup.json: block 25 / break 10, long break after longAfter) the ramp row
        // is the floor of the table — a normal break is never shorter than the ramp's break, the long break comes after
        // the ramp's longAfter minutes and is at least its longBreak
        if (ramp != null && !(isDpTest(b) && isAnalysis(next))) {
            val longAfter = if (ramp.longAfter > 0) ramp.longAfter else 90
            if (workSinceLong >= longAfter) return max(if (heavy) 25 else 20, ramp.longBreak).coerceAtLeast(MIN_BREAK)
            return max(breakAfter(b, next, 0, blocksSince15, null), ramp.brk).coerceAtLeast(MIN_BREAK)
        }
        return when {
            isDpTest(b) && isAnalysis(next) -> 5                         // test → analysis
            workSinceLong >= 90 -> if (heavy) 25 else 20                 // long break after ≈ 90–120′
            isVideo(b) -> 10                                             // per video segment
            blocksSince15 >= 2 -> 15                                     // after two blocks
            isLight(b) -> 5
            else -> 10
        }.coerceAtLeast(MIN_BREAK)
    }

    /** varied, concrete break suggestion (one line, no parentheses) */
    fun breakTip(minutes: Int, activity: String?, seed: Int): String {
        val m = Fa.digits(minutes)
        val pool = when {
            minutes >= 20 -> listOf("$m دقیقه استراحت بلند · چند دقیقه قدم بزن و یه میوه بخور", "$m دقیقه استراحت بلند · برو بیرون هوا بخور، گوشی بمونه",
                "$m دقیقه استراحت بلند · یه لیوان آب، کشش کمر، بعد چشم‌ها رو ببند", "$m دقیقه استراحت بلند · چای یا آب، دو دقیقه نرمش گردن و شونه")
            activity == "video" -> listOf("$m دقیقه بی‌صفحه · به دوردست نگاه کن و پلک بزن", "$m دقیقه بی‌صفحه · سه نکته‌ی فیلم رو از حفظ بگو",
                "$m دقیقه بی‌صفحه · بلند شو، شونه‌ها رو بچرخون، آب بخور")
            minutes <= 5 -> listOf("$m دقیقه · نفس عمیق و یه لیوان آب", "$m دقیقه · بلند شو و چند قدم راه برو", "$m دقیقه · مچ و گردن رو بکش",
                "$m دقیقه · پنجره رو باز کن و هوا بخور")
            minutes >= 15 -> listOf("$m دقیقه · قدم بزن و یه خوراکی سبک بخور", "$m دقیقه · نرمش سبک و آب، گوشی نه", "$m دقیقه · صورتت رو آب بزن و چند قدم راه برو")
            else -> listOf("$m دقیقه · آب بخور و به دوردست نگاه کن", "$m دقیقه · بلند شو، کشش کمر و شونه", "$m دقیقه · چند قدم راه برو، فضای مجازی نه",
                "$m دقیقه · میز رو برای جلسه‌ی بعد آماده کن")
        }
        return pool[Math.floorMod(seed, pool.size)]
    }

    /** the shortest a light block may become when a full window needs room; null = not shortened */
    fun shrinkFloor(b: PlannedBlock): Int? = when (b.kind) {
        TaskKind.REVIEW -> 15; TaskKind.HOMEWORK, TaskKind.DRILL, TaskKind.MICRO -> 10; TaskKind.SKIM -> 15
        else -> null
    }
    /** [b] shortened to [minutes] (portions scaled, the last one takes the rest), or null when that is below its floor */
    fun shrink(b: PlannedBlock, minutes: Int): PlannedBlock? {
        val floor = shrinkFloor(b) ?: return null
        if (minutes < floor || minutes >= b.minutes || b.portions.isEmpty()) return null
        val k = minutes.toDouble() / b.minutes
        val ps = b.portions.map { it.copy(minutes = max(1, (it.minutes * k).toInt())) }.toMutableList()
        val diff = minutes - ps.sumOf { it.minutes }
        ps[ps.lastIndex] = ps.last().let { it.copy(minutes = max(1, it.minutes + diff)) }
        return b.copy(end = b.start + minutes, portions = ps)
    }

    /** the plan's blocks with exact breaks, gap fillers and one-line titles */
    fun polish(planner: Planner, input: PlanInput, r: PlanResult): PlanResult {
        if (r.blocks.isEmpty()) return r
        V7Titles.subjectName = { sid -> planner.studyData.subjectById[sid]?.title?.let { Fa.text(it) } }
        val out = mutableListOf<PlannedBlock>()
        // diagnostics only (tests): -Dkonkur.skip=touch,cov,pass,prereq,gap skips those post-steps
        val skip = (System.getProperty("konkur.skip") ?: "").split(',').toSet()
        val withTouch0 = if ("touch" in skip) r.blocks else runCatching { FirstTouch.apply(planner, input, r.blocks) }.getOrDefault(r.blocks)
        val withTouch2 = if ("cov" in skip) withTouch0 else runCatching { CoverageGuard.apply(planner, input, withTouch0) }.getOrDefault(withTouch0)
        val withTouch1 = if ("topup" in skip) withTouch2 else runCatching { PassFirst.topUp(r.catalog, withTouch2, input.progress, planner.konkurDay(input.settings)) { d ->
            runCatching { planner.dayInfo(d, input).budget + planner.inClassWindows(d, input).sumOf { it.end - it.start } }.getOrDefault(Int.MAX_VALUE) } }.getOrDefault(withTouch2)
        // v9: pass 1 in full is the floor (own hours / passFirst)
        var pf: PassFirst.Report? = null
        val withPass = if ("pass" !in skip && PassFirst.active(input.settings)) runCatching { PassPull.best(planner, input, r.catalog, withTouch1).also { pf = it.second }.first }.getOrDefault(withTouch1) else withTouch1
        // v9: prerequisite order of the first reading is a hard constraint — runs last on every plan
        var po: PrereqOrder.Report? = null
        val withTouch = if (System.getProperty("konkur.noPrereqOrder") != null || "prereq" in skip) withPass else runCatching { PrereqOrder.apply(planner, input, r.catalog, withPass).also { po = it.second }.first }.getOrDefault(withPass)
        // v9 checklist 9: lesson test 1–3 days after its reading (never moves a first reading)
        var tg: TestGap.Report? = null
        // the planner's lesson-test rule once more on the FINAL readings (PassFirst / PrereqOrder re-sequence them).
        // v9 engine 2026-12-03: TestFlow (re-laying a subject's readings) is NOT run — it broke the prerequisite order.
        val withGap = if ("gap" in skip) withTouch.also { tg = TestGap.measure(it) } else runCatching { LessonTests.apply(planner, input, withTouch, r.catalog).also { tg = it.second }.first }
            .onFailure { if (System.getProperty("konkur.tgdebug") != null) it.printStackTrace() }.getOrDefault(withTouch)
        // v9 (V8BudgetTest: a 28-day horizon plan came back with 74 days — PrereqOrder's tail placed first readings after the
        // horizon): a plan cut to [PlanInput.horizonDays] keeps that cut after the post-steps too (same rule as the planner's own)
        val inHorizon = input.horizonDays?.let { h -> withGap.filter { it.epochDay < input.startDay + h } } ?: withGap
        val withRv0 = Fixups.budget(planner, input, runCatching { Fixups.nextDayReviews(planner, input, r.catalog, Fixups.lateTests(planner, input, Fixups.apply(input, inHorizon))) }
            .getOrElse { Fixups.lateTests(planner, input, Fixups.apply(input, inHorizon)) })
        // v9 C (PlannerV2Test.everySubjectEveryWeek): a week without a study block of a subject that still has reading ahead takes
        // one standard block of that reading moved earlier (safe moves only, see [WeekTouch])
        val withRv = if ("week" in skip) withRv0 else runCatching { WeekTouch.apply(planner, input, r.catalog, withRv0) }.getOrDefault(withRv0)
        val ckBudget: (Long) -> Int = { d -> runCatching { planner.dayInfo(d, input).budget + planner.inClassWindows(d, input).sumOf { it.end - it.start } }.getOrDefault(0) }
        // integration (hard invariant): each base's «چک فوری» right after its reading, before any dependent starts ([CheckOrder])
        // integration: passes 2..goal («۳ تا ۴ دور») take the optional extra-practice minutes before each lesson's exam ([PassGoal])
        val withGoal = if ("goal" in skip) withRv else runCatching { PassGoal.apply(planner, input, r.catalog, withRv) }.getOrDefault(withRv)
        val withCk = if ("ck" in skip) withGoal else runCatching { CheckOrder.apply(planner.studyData, r.catalog, withGoal, input.progress, ckBudget) }.getOrDefault(withGoal)
        System.getProperty("konkur.traceDay")?.toLongOrNull()?.let { d -> fun m(l: List<PlannedBlock>) = l.filter { it.epochDay == d && !it.optional }.sumOf { it.minutes }
            println("TRACEDAY $d planner ${m(r.blocks)} touch ${m(withTouch0)} cov ${m(withTouch2)} topup ${m(withTouch1)} pass ${m(withPass)} prereq ${m(withTouch)} gap ${m(withGap)} fix ${m(withRv)}") }
        // diagnostics only (-Dkonkur.trace=<item id>): the item's planned minutes after each post-step
        System.getProperty("konkur.trace")?.let { id -> fun m(l: List<PlannedBlock>) = l.sumOf { b -> b.portions.filter { it.itemId == id }.sumOf { it.minutes } }
            println("TRACE $id planner ${m(r.blocks)} touch ${m(withTouch0)} cov ${m(withTouch2)} topup ${m(withTouch1)} pass ${m(withPass)} prereq ${m(withTouch)} gap ${m(withGap)} fix ${m(withRv)}") }
        val counter = Split.Counter()
        val data = planner.studyData
        // v9 engine2: portions the post-steps made (PassFirst, PrereqOrder, FirstTouch, CoverageGuard, LessonTests) get the
        // same presentation as the planner's own (short title with grade + lesson, importance 1..3, steps)
        val decorated = withCk.map { b -> if (b.portions.none { it.shortTitle.isBlank() } && !b.title.contains('(')) b else
            b.copy(title = Tone.unparen(b.title), portions = b.portions.map { p -> if (p.shortTitle.isBlank()) Presenter.decoratePortion(p, data) else p }) }
        val withVideo = VideoBounds.apply(r.catalog, decorated)
        for ((day, list) in withVideo.groupBy { it.epochDay }.toSortedMap()) {
            val windows = runCatching { planner.dayInfo(day, input).windows }.getOrDefault(emptyList())
            val week = runCatching { Load.weekNo(data, input, day) }.getOrDefault(1)
            val ramp = runCatching { Load.row(data, input, day) }.getOrNull()
            out += polishDay(planner, day, list, windows, input.settings, ramp).map { b ->
                val sid = b.subjectId ?: return@map b
                val subj = data.subjectById[sid] ?: return@map b
                val owned = input.settings.ownedTypes[sid]
                val rp = b.portions.firstOrNull { it.kind == TaskKind.READ_TEXTBOOK && it.bookId != null }
                val lesson = rp?.let { p -> data.bookById[p.bookId]?.lessons?.firstOrNull { it.n == p.lessonN } }
                val st = Split.of(b, week, planner.isFinalOnly(subj, input.profile.target), owned?.contains("helper") != false, owned?.contains("test_book") != false, counter,
                    lessonStart = lesson?.startPage, lessonEnd = lesson?.endPage, sections = rp?.let { input.settings.sectionMaps["${it.bookId}:${it.lessonN}"] })
                if (st.isEmpty()) b else b.copy(split = st)
            }
        }
        var st = pf?.let { r.stats.copy(pass1LeftMinutes = it.leftMinutes, pass1LessonsLeft = it.lessonsLeft) } ?: r.stats
        po?.let { o -> st = st.copy(prereqViolations = o.violations, prereqBridged = o.bridged)
            if (pf != null) st = st.copy(pass1LeftMinutes = o.leftMinutes, pass1LessonsLeft = o.lessonsLeft) }
        val sorted0 = Tidy.apply(out.sortedWith(compareBy({ it.epochDay }, { it.start })))
        // the same invariant once more on the final, laid-out blocks (polish / Tidy can shift a portion's minutes)
        val sorted = if ("ck" in skip) sorted0 else runCatching { CheckOrder.apply(data, r.catalog, sorted0, input.progress, ckBudget) }.getOrDefault(sorted0)
        System.getProperty("konkur.trace")?.let { id -> val o = out.filter { !it.optional }.sortedWith(compareBy({ it.epochDay }, { it.start }))
            o.zipWithNext().filter { (a, b) -> a.epochDay == b.epochDay && a.end > b.start && a.portions.any { it.itemId == id } }.forEach { (a, b) ->
                val before = withVideo.filter { it.epochDay == a.epochDay && !it.optional }.sortedBy { it.start }.joinToString(" | ") { "${it.start}-${it.end} ${it.kind} ${it.portions.map { p -> p.itemId + ":" + p.minutes }}" }
                println("TRACE overlap d${a.epochDay} ${a.start}-${a.end} ${a.kind} / ${b.start}-${b.end} ${b.kind} ${b.portions.map { it.itemId }}; windows ${runCatching { planner.dayInfo(a.epochDay, input).windows }.getOrNull()}; before polish: $before") } }
        System.getProperty("konkur.trace")?.let { id -> println("TRACE $id polished ${out.sumOf { b -> b.portions.filter { it.itemId == id }.sumOf { it.minutes } }} tidy ${sorted.sumOf { b -> b.portions.filter { it.itemId == id }.sumOf { it.minutes } }}") }
        // v9 checklist 6 (never hidden): pass-1 share and lessons fully read, measured on the final plan
        val cover = PassCover.of(r.catalog, sorted, input.progress, r.konkurDay)
        st = st.copy(pass1Share = cover.share, lessonsFull = cover.full, lessonsTotal = cover.total)
        // integration: PassGoal fills pass 1 after PassFirst / PrereqOrder reported — the «left» numbers come from the final plan
        if (pf != null) {
            val got = HashMap<String, Int>()
            for (b in sorted) if (!b.optional && b.epochDay < r.konkurDay) for (p in b.portions) if (PrereqOrder.isFirstRead(p)) got[p.itemId] = (got[p.itemId] ?: 0) + p.minutes
            val open = r.catalog.filter { PrereqOrder.isFirstRead(it) }.mapNotNull { i ->
                val need = i.minutes * (1.0 - (input.progress[i.id]?.done ?: 0.0)).coerceIn(0.0, 1.0)
                val l = need - (got[i.id] ?: 0); if (l >= 1.0) i to l else null }
            st = st.copy(pass1LeftMinutes = open.sumOf { it.second }.roundToInt(),
                pass1LessonsLeft = open.mapNotNull { (i, _) -> PrereqOrder.key(data, i.id)?.takeIf { !it.startsWith("pre:") } }.toSet().size)
        }
        // v9 row 51: every pass's share and the passes that fit (Home «وقت تا کنکور» shows them for the student's hours)
        val shares = (1..5).map { k -> PassCover.passShare(r.catalog, sorted, input.progress, k, r.konkurDay) }.takeWhile { !it.isNaN() }
        // v10 (fix 6): ONE report — passesPlanned / passesFit are the passes really scheduled in full (≥ 98 % of the reading,
        // measured on this final plan) and coverage is the one pass-1 coverage number (= pass1Share)
        val fullN = PassCover.fullCount(shares)
        st = st.copy(passGoal = planner.passGoalOf(input.settings), passShares = shares, passesFullPlanned = fullN,
            passesPlanned = fullN, passesFit = fullN, coverage = cover.share)
        tg?.let { g -> st = st.copy(lessonTests = g.tests, lessonTestsInGap = g.inWindow, lessonTestsSameDay = g.sameDayOrBefore) }
        val line = PassCover.line(cover) + PassCover.passesLine(st)
        // v9 engine2: no parentheses in any user-facing text (Tone.unparen keeps the words: «x (y)» → «x، y»)
        val u = Tone::unparen
        val clean = sorted.map { b -> b.copy(title = u(b.title), shortTitle = u(b.shortTitle), shortDetail = u(b.shortDetail), fullDetail = u(b.fullDetail),
            note = b.note?.let(u), breakTip = b.breakTip?.let(u), steps = b.steps.map { it.copy(title = u(it.title)) },
            portions = b.portions.map { p -> p.copy(title = u(p.title), detail = u(p.detail), shortTitle = u(p.shortTitle), shortDetail = u(p.shortDetail),
                fullDetail = u(p.fullDetail), steps = p.steps.map { it.copy(title = u(it.title)) }) }) }
        return r.copy(blocks = clean, stats = st, warnings = (listOf(line) + r.warnings).map(u), messages = (listOf(line) + r.messages).map(u),
            tips = r.tips.map(u), breakdown = r.breakdown?.let { it.copy(lines = it.lines.map(u)) })
    }

    fun polishDay(planner: Planner?, day: Long, list: List<PlannedBlock>, windows: List<TimeRange>, settings: PlanSettings = PlanSettings(), ramp: RampWeek? = null): List<PlannedBlock> {
        val optional = list.filter { it.optional }
        val main = list.filter { !it.optional }.sortedBy { it.start }
        val res = mutableListOf<PlannedBlock>()
        val taken = mutableListOf<PlannedBlock>()
        for (w in windows) {
            // a block the planner put right at the window's end (the night homework) belongs to this window too, so the
            // break before it is laid like every other one (was a 0′ gap: drill → homework)
            val nextStarts = windows.any { it !== w && it.start == w.end }
            val inW = main.filter { it.start >= w.start && (it.start < w.end || (it.start == w.end && !nextStarts)) }
            if (inW.isEmpty()) continue
            taken += inW
            val wEnd = max(w.end, inW.maxOf { it.end })
            // table breaks; when a lengthened break would push a block past the window end, the window keeps its
            // original times (never drops or overlaps a block) and only the labels / tips are set
            // mode 0 = break table, 1 = minimal breaks (5′; test → analysis 5′ too, V7Test) with light blocks shortened / a light
            // last block dropped to fit, 2 = the planner's own gaps (last resort)
            fun lay(mode: Int): MutableList<PlannedBlock>? {
                val table = mode != 2
                var t = inW.first().start
                var sinceLong = 0; var since15 = 0
                val placed = mutableListOf<PlannedBlock>()
                for ((i, b00) in inW.withIndex()) {
                    val start = if (!table || fixed(b00)) max(b00.start, t) else t
                    var b0 = b00
                    if (start + b0.minutes > wEnd) {
                        if (mode != 1) return null
                        val fit = wEnd - start
                        val sh = shrink(b0, fit)
                        if (sh != null) b0 = sh
                        // v9 (V7SmartTest.coverageAudit): a «آشنایی» / تورق (sk:) may be a lesson's only session — it is never dropped
                        // here; the planner's own gaps (mode 2) keep it instead
                        else if (i == inW.lastIndex && shrinkFloor(b0) != null && b0.portions.none { it.itemId.startsWith("sk:") }) break
                        else return null
                    }
                    var b = b0.copy(start = start, end = start + b0.minutes, id = "$day-$start")
                    sinceLong += b.minutes; since15++
                    val next = inW.getOrNull(i + 1)
                    val brk = if (mode == 2) (if (next == null) 0 else max(0, next.start - b00.end))
                        else if (mode == 1) (if (next == null) 0 else if ((isDpTest(b) || b.kind.isTest) && isAnalysis(next)) MIN_BREAK else max(MIN_BREAK, ramp?.brk ?: 0))
                        else breakAfter(b, next, sinceLong, since15, ramp)
                    if (brk >= 20) { sinceLong = 0; since15 = 0 } else if (brk >= 15) since15 = 0
                    b = b.copy(breakAfter = brk, longBreak = brk >= 20, breakTip = if (brk > 0) breakTip(brk, b.activity ?: Breaks.activityOf(b), (day % 97).toInt() * 7 + i) else null)
                    placed += b
                    t = b.end + brk
                }
                return placed
            }
            val placed = lay(0) ?: lay(1) ?: lay(2) ?: inW.toMutableList()
            // a short tail of the window gets a real light block (never past the window end)
            val last = placed.last()
            val tail = w.end - last.end
            val testOpen = last.portions.any { it.kind.isTest } || last.kind.isTest
            if (!testOpen && tail >= FILL_MIN + MIN_BREAK && tail <= 50) {
                val len = (min(FILL_MAX, tail - MIN_BREAK) / 5) * 5
                if (len >= FILL_MIN) {
                    placed[placed.lastIndex] = last.copy(breakAfter = MIN_BREAK, breakTip = breakTip(MIN_BREAK, null, day.toInt() + placed.size))
                    placed += filler(day, last.end + MIN_BREAK, len, placed, settings, planner?.studyData)
                }
            }
            res += placed
        }
        // blocks outside every window (overrides, manual) stay as they were
        val untouched = main.filter { b -> taken.none { it === b } }
        return (res + untouched + optional).sortedBy { it.start }.map { it.copy(shortTitle = V7Titles.title(it), shortDetail = V7Titles.detail(it)) }

    }

    /**
     * light block for a short gap: flashcards, a short review, or short tests — v9 row 41: always of a NAMED lesson
     * (the last lesson of today's plan before the gap: subject + book + lesson + its pages from books.json), and the
     * test count follows the subject's seconds-per-question standard (≈ 75 % solving, the rest checking answers).
     * Never «درس امروز»; with no lesson known it is a review of the subject, never tests.
     */
    fun filler(day: Long, start: Int, minutes: Int, sameDay: List<PlannedBlock>, settings: PlanSettings = PlanSettings(), data: StudyData? = null): PlannedBlock {
        val real = sameDay.filter { !it.optional && it.subjectId != null }.sortedBy { it.start }
        val sid = real.lastOrNull { it.start < start }?.subjectId ?: real.lastOrNull()?.subjectId ?: "general"
        val refs = real.filter { it.start < start }.ifEmpty { real }.flatMap { it.portions }
        val ref = refs.lastOrNull { it.subjectId == sid && it.bookId != null && it.lessonN != null } ?: refs.lastOrNull { it.bookId != null && it.lessonN != null }
        val book = ref?.bookId?.let { data?.bookById?.get(it) }
        val lesson = book?.lessons?.firstOrNull { it.n == ref.lessonN }
        val lsid = ref?.subjectId ?: sid
        val subjName = data?.subjectById?.get(lsid)?.title?.let { Tone.unparen(Fa.text(it)) }
        val name = if (book != null && lesson != null) "${Texts.bookShort(book)} درس ${Fa.digits(lesson.n)}" else null
        val pages = lesson?.let { "صفحه‌ی ${Fa.digits(it.startPage)} تا ${Fa.digits(it.endPage)}" }
        val kindIdx = Math.floorMod((day + start).toInt(), 3)
        val pace = data?.standards?.pacingMinutes(lsid) ?: 1.0
        val nTests = ((minutes * 0.75) / pace).toInt().coerceAtLeast(3)
        // v9 engine2 («کتاب‌ها پیشم نیست»): the book is here only when today's plan itself uses it for book work
        val noBook = setOf(TaskKind.VIDEO, TaskKind.REVIEW, TaskKind.WEEKLY_REVIEW, TaskKind.MONTHLY_REVIEW, TaskKind.MICRO)
        val bookHere = book != null && real.flatMap { it.portions }.any { it.bookId == book.id && it.kind !in noBook }
        val (kind, title, detail) = when {
            name != null && !bookHere -> Triple(TaskKind.REVIEW, "مرور سبک $name", "نکته‌های اصلی $name را بدون کتاب از حفظ بنویس؛ هر جا مطمئن نبودی علامت بزن تا بعداً با کتاب چک کنی")
            name == null -> Triple(TaskKind.REVIEW, "مرور سبک${subjName?.let { " $it" } ?: ""}",
                "نکته‌های آخرین مبحثی که خواندی را از حفظ بنویس و با کتاب چک کن")
            kindIdx == 0 && settings.ownedTypes[lsid]?.contains("flashcards") != false -> Triple(TaskKind.REVIEW, "مرور کارت‌های حفظی $name", "کارت‌های حفظی $name را مرور کن")
            kindIdx == 1 -> Triple(TaskKind.REVIEW, "مرور سبک $name", "خلاصه‌ی $name، $pages را از حفظ بنویس و با کتاب چک کن")
            else -> Triple(TaskKind.DRILL, "تست $name", "${Fa.digits(nTests)} تست از $name، $pages؛ هر تست حدود ${Texts.minutes(pace)} دقیقه، بعد جواب‌ها را چک کن")
        }
        val p = Portion("gf:$lsid:$day:$start", kind, lsid, title, detail, minutes, 0.0, tests = if (kind == TaskKind.DRILL) nTests else null,
            perTest = if (kind == TaskKind.DRILL) pace else null, bookId = book?.id, lessonN = lesson?.n,
            pageFrom = lesson?.startPage, pageTo = lesson?.endPage, source = book?.title, importance = 1)
        return PlannedBlock(day, start, start + minutes, lsid, title, listOf(p), 0, "", 1, kind = kind, optional = true,
            shortTitle = title, shortDetail = detail, fullDetail = detail, activity = "light_review_vocab", weight = "light")
    }

    /* ------------------------------------------------------------------ timeline */

    enum class Kind(val fa: String) { STUDY("مطالعه"), BREAK("استراحت"), MEAL("غذا"), PRAYER("نماز"), COMMUTE("رفت‌وآمد"), TEACHING("مدرسه"),
        NAP("چرت"), WINDDOWN("آماده‌شدن برای خواب"), SLEEP("خواب"), FREE("وقت آزاد"), OTHER("کار روزانه") }
    data class Item(val start: Int, val end: Int, val kind: Kind, val label: String, val blockId: String? = null) { val minutes get() = end - start }

    private fun routineKind(k: String): Kind = when {
        k.contains("lunch") || k.contains("dinner") || k == "wake" -> Kind.MEAL
        k == "commute" || k == "micro" -> Kind.COMMUTE
        k == "teaching" || k == "prep" || k == "teach_prep" || k == OnlineSchool.KIND -> Kind.TEACHING
        k == "nap" -> Kind.NAP
        k == "sleep" -> Kind.SLEEP
        k == "prayer" -> Kind.PRAYER
        k == "free" -> Kind.FREE
        else -> Kind.OTHER
    }

    /**
     * The whole day from waking to bedtime, every minute labelled: routine items, prayer (optional), study blocks,
     * breaks with exact start–end and a suggestion, the 30′ wind-down, and free time for the rest of a study window.
     */
    fun timeline(routine: DayRoutine?, blocks: List<PlannedBlock>, wake: Int, bedtime: Int, prayer: Boolean, day: Long): List<Item> {
        val items = mutableListOf<Item>()
        val bs = blocks.sortedBy { it.start }
        for (b in bs) items += Item(b.start, b.end, Kind.STUDY, b.shortTitle.ifBlank { b.title }, b.id)
        for ((i, b) in bs.withIndex()) {
            val nx = bs.getOrNull(i + 1) ?: continue
            val gap = nx.start - b.end
            if (gap in 1..30) items += Item(b.end, nx.start, Kind.BREAK, b.breakTip ?: breakTip(gap, b.activity, i))
        }
        if (prayer) for (p in PrayerTimes.slots(day, wake)) items += Item(p.start, p.end, Kind.PRAYER, p.label)
        val windDown = bedtime - SleepRules.WIND_DOWN
        items += Item(windDown, bedtime, Kind.WINDDOWN, "آماده‌شدن برای خواب · بی‌صفحه")
        routine?.items?.filter { it.kind != "sleep" && it.kind != "study" && it.end > it.start }?.forEach { items += Item(it.start, it.end, routineKind(it.kind), it.label) }
        // what is left between wake and the wind-down: free time (labelled)
        val sorted = items.filter { it.end > wake && it.start < bedtime }.sortedBy { it.start }
        val out = mutableListOf<Item>()
        var t = wake
        for (it in sorted) {
            if (it.start > t && it.start - t >= 1) out += Item(t, it.start, Kind.FREE, "وقت آزاد · استراحت، ورزش یا خانواده")
            if (it.end > t) { out += it.copy(start = max(it.start, t)); t = it.end }
        }
        if (t < windDown) out += Item(t, windDown, Kind.FREE, "وقت آزاد · استراحت، ورزش یا خانواده")
        return out.filter { it.end > it.start }.sortedBy { it.start }
    }

    /** minutes inside [wake, bedtime) not covered by any labelled item (should always be 0) */
    fun unlabelledMinutes(items: List<Item>, wake: Int, bedtime: Int): Int {
        val covered = BooleanArray(24 * 60)
        for (i in items) for (m in max(0, i.start) until min(24 * 60, i.end)) covered[m] = true
        return (wake until bedtime).count { !covered[it] }
    }

    /** longest gap ≥ 1′ between two consecutive blocks inside one window that has no break label */
    fun unlabelledGaps(blocks: List<PlannedBlock>, windows: List<TimeRange>): List<Pair<Int, Int>> {
        val out = mutableListOf<Pair<Int, Int>>()
        for (w in windows) {
            val bs = blocks.filter { it.start >= w.start && it.start < w.end }.sortedBy { it.start }
            for (i in 0 until bs.size - 1) {
                val g = bs[i + 1].start - bs[i].end
                if (g > bs[i].breakAfter + 0 && g - bs[i].breakAfter >= 10) out += bs[i].end to bs[i + 1].start
            }
        }
        return out
    }

    /* ------------------------------------------------------------------ reflow */

    data class Reflow(val blocks: List<PlannedBlock>, val movedOut: List<PlannedBlock>)

    /**
     * [blockId] ran [overrun] minutes longer: the following blocks of the day move later; their breaks shrink to
     * [MIN_BREAK] first (a long break stays ≥ 15′); a block that would end after [dayEnd] moves out of today.
     */
    fun reflow(dayBlocks: List<PlannedBlock>, blockId: String, overrun: Int, dayEnd: Int): Reflow {
        val bs = dayBlocks.sortedBy { it.start }
        val idx = bs.indexOfFirst { it.id == blockId }
        if (idx < 0 || overrun <= 0) return Reflow(bs, emptyList())
        val out = bs.take(idx).toMutableList()
        val cur = bs[idx]
        var t = cur.end + overrun
        out += cur.copy(end = t)
        var debt = overrun
        val moved = mutableListOf<PlannedBlock>()
        for (i in idx until bs.size - 1) {
            val b = bs[i]; val nx = bs[i + 1]
            val brk = b.breakAfter
            val minB = if (b.longBreak) 15 else MIN_BREAK
            val absorb = min(debt, max(0, brk - minB))
            debt -= absorb
            val newBrk = brk - absorb
            val last = out.last()
            out[out.lastIndex] = last.copy(breakAfter = newBrk, breakTip = breakTip(newBrk, last.activity, i))
            val s = max(nx.start + debt, last.end + newBrk)
            val e = s + nx.minutes
            if (e > dayEnd) { moved += bs.subList(i + 1, bs.size); break }
            out += nx.copy(start = s, end = e, id = "${nx.epochDay}-$s")
            t = e
        }
        return Reflow(out, moved)
    }
}

/* ===================================================================== one-line titles */
object V7Titles {
    private val GRADE = mapOf("۷" to "هفتم", "۸" to "هشتم", "۹" to "نهم", "۱۰" to "دهم", "۱۱" to "یازدهم", "۱۲" to "دوازدهم")
    /** width budget in «em» of the row title at 360dp (time column, icon and duration chip take the rest) */
    const val BUDGET_EM = 12.8

    /** rough advance width of Persian text in em (calibrated against Vazirmatn Medium; the test checks with the real font) */
    fun em(s: String): Double = s.sumOf { c ->
        when {
            c == ' ' -> 0.26
            c == '·' -> 0.3
            c in "اآدذرزژوةی" || c == 'ٔ' -> 0.38
            c in "۰۱۲۳۴۵۶۷۸۹′–" -> 0.62
            c == '\u200c' -> 0.0
            else -> 0.6
        }
    }

    fun gradeWord(s: String): String = Regex("(\\S+) (۷|۸|۹|۱۰|۱۱|۱۲)(?=$|\\s|·)").replace(s) { m -> "${m.groupValues[1]} ${GRADE[m.groupValues[2]] ?: m.groupValues[2]}" }

    /** drops trailing « · part» segments, then trailing words, until it fits — never «…», never cut inside a word */
    fun fit(s: String, budget: Double = BUDGET_EM, measure: (String) -> Double = ::em,
            // v9 engine2: a block title is also ≤ Presenter.TITLE_MAX characters (V5FeaturesTest, the app's 28-char chips)
            maxChars: Int = if (budget == BUDGET_EM) Presenter.TITLE_MAX else Int.MAX_VALUE): String {
        var t = s.trim()
        while ((measure(t) > budget || t.length > maxChars) && t.contains(" · ")) t = t.substringBeforeLast(" · ").trim()
        var words = t.split(' ')
        while ((measure(words.joinToString(" ")) > budget || words.joinToString(" ").length > maxChars) && words.size > 1) words = words.dropLast(1)
        return words.joinToString(" ").trimEnd('·', ' ', '—', '،')
    }

    private fun bookName(p: Portion): String {
        val raw = Fa.text(p.title).replace(Regex("\\s*[(（]\\s*([۰-۹0-9]{1,2})\\s*[)）]")) { " " + Fa.digits(it.groupValues[1]) }
            .replace(Regex("\\s*[(\\[][^)\\]]*[)\\]]"), "")
        var first = raw.split(" — ", " · ", ":").map { it.trim() }.firstOrNull { it.isNotBlank() && it != "پیش‌نیاز" } ?: raw
        first = first.removePrefix("پیش‌نیاز").removePrefix("فیلم آموزشی").removePrefix("فیلم پایهٔ").removePrefix("فیلم").removePrefix("خواندن").trim()
        first = first.replace(Regex("\\s*درس\\s*[۰-۹0-9]+.*$"), "").trim()
        // v9 (V7Test.everyNumberIsLabelled: «دین و زندگی ۲ · درس ۱۶»): a book numbered ۱–۳ within its series is named by its grade
        // (the book id carries it: dini11 → یازدهم), like every other book title
        val g = p.bookId?.let { Regex("(10|11|12)$").find(it)?.value }
        if (g != null) first = first.replace(Regex(" [۱۲۳]$"), " ${Fa.digits(g.toInt())}")
        return gradeWord(first)
    }

    private fun main(b: PlannedBlock): Portion? = b.portions.firstOrNull { it.kind.isMainStudy && it.kind != TaskKind.REVIEW }
        ?: b.portions.firstOrNull { it.kind.isReview } ?: b.portions.firstOrNull()

    private fun pages(p: Portion): Int? {
        if (p.pages.isNotEmpty()) return p.pages.size
        val a = p.pageFrom ?: return null
        return (p.pageTo ?: a) - a + 1
    }

    /** one line, «·» separators, Persian digits, ′ for minutes — fits [BUDGET_EM] */
    fun title(b: PlannedBlock): String {
        if (b.optional && b.kind == TaskKind.MICRO) return fit(Fa.text(b.shortTitle.ifBlank { b.title }))
        val p = main(b) ?: return fit(Fa.text(b.shortTitle.ifBlank { b.title }))
        val book = bookName(p)
        val lesson = p.lessonN?.let { "درس ${Fa.digits(it)}" }
        // v9 row 41: a gap filler keeps its «درس n» even when the book name must go
        if (p.itemId.startsWith("gf:")) {
            val w = if (p.kind == TaskKind.DRILL) "تست" else if (p.title.startsWith("مرور کارت‌های حفظی") || p.title.startsWith("لایتنر")) "کارت‌های حفظی" else "مرور"
            return if (lesson == null) fit(p.title) else firstFit(listOf(listOf(w, book, lesson), listOfNotNull(w, subj(b), lesson), listOf(w, lesson)))
        }
        val s = when (p.kind) {
            TaskKind.VIDEO, TaskKind.PREREQ -> {
                // standing rule: «فیلم آموزشی درس X — دقیقه ۰ تا ۵۰» (the one place «—» is kept)
                val range = if (p.videoFrom != null && p.videoTo != null) " — دقیقه ${Fa.digits(p.videoFrom)} تا ${Fa.digits(p.videoTo)}" else ""
                if (p.kind == TaskKind.PREREQ && p.videoFrom == null) return firstFit(listOf(listOf("تمرین پایه", book), listOf("تمرین پایه")))
                val name = if (p.kind == TaskKind.PREREQ && !book.contains("پایه")) "$book پایه" else book
                val cands = listOfNotNull(
                    lesson?.let { "فیلم آموزشی $name $it$range" }, "فیلم آموزشی $name$range",
                    lesson?.let { "فیلم آموزشی $it$range" }, "فیلم آموزشی$range")
                return cands.firstOrNull { em(it) <= BUDGET_EM } ?: fit(cands.last())
            }
            TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER -> {
                val pr = pageRange(p)
                return firstFit(listOf(listOfNotNull(book, lesson, pr), listOfNotNull(book, lesson, pageRangeShort(p)), listOfNotNull(book, pr), listOfNotNull(book, lesson), listOfNotNull(subj(b), lesson, pageRangeShort(p)), listOfNotNull(subj(b), lesson)))
            }
            TaskKind.DRILL -> if (p.itemId.startsWith("gf:")) listOfNotNull(p.title, p.tests?.let { "${Fa.digits(it)} تست" }) else listOfNotNull("تمرین", book, lesson)
            TaskKind.TEST_TALIFI, TaskKind.TEST_KONKUR, TaskKind.MINI_TEST -> if (p.itemId.startsWith("dp:")) return firstFit(listOfNotNull(
                    lesson?.let { listOfNotNull("تست زمان‌دار", book.ifBlank { subj(b) }, it, p.tests?.let { n -> "${Fa.digits(n)} تست" }) }, lesson?.let { listOfNotNull("تست", book.ifBlank { subj(b) }, it) },
                    lesson?.let { listOfNotNull("تست", subj(b), it) }, listOfNotNull("تست", subj(b), p.tests?.let { "${Fa.digits(it)} تست" }), listOfNotNull("تست زمان‌دار", subj(b))))
                else listOfNotNull(book, lesson, p.tests?.let { "${Fa.digits(it)} تست" })
            TaskKind.ANALYSIS -> listOfNotNull("تحلیل تست", subj(b))
            TaskKind.SKIM -> return firstFit(listOf(listOfNotNull("آشنایی", book, lesson, pageRange(p)), listOfNotNull("آشنایی", book, lesson), listOfNotNull(book, lesson)))
            TaskKind.TASHRIHI -> listOfNotNull("تشریحی", book, lesson)
            TaskKind.REVIEW, TaskKind.WEEKLY_REVIEW, TaskKind.MONTHLY_REVIEW -> {
                // v9: a mixed review block still names what it reviews («مرور · تاریخ · درس ۳ · +۱»), never a bare «مرور»
                listOfNotNull("مرور", book.ifBlank { subj(b) ?: subjectShort(p.subjectId) ?: "" }, lesson)
            }
            else -> listOfNotNull(p.kind.fa, book)
        }
        return fit(s.filter { it.isNotBlank() }.distinct().joinToString(" · "))
    }

    /** subject title lookup (set by [V7Day.polish] from the data) */
    @Volatile var subjectName: (String) -> String? = { null }
    private val SUBJ_SHORT = mapOf("literature" to "فنون ادبی", "philosophy_logic" to "فلسفه و منطق", "hoosh_moallemi" to "هوش معلمی",
        "talim_tarbiat" to "تعلیم و تربیت", "economy" to "اقتصاد", "math" to "ریاضی", "arabic" to "عربی", "english" to "زبان",
        "history" to "تاریخ", "geography" to "جغرافیا", "sociology" to "جامعه‌شناسی", "psychology" to "روان‌شناسی", "farsi" to "فارسی",
        "dini" to "دینی", "salamat" to "سلامت")
    fun subjectShort(sid: String?): String? = sid?.let { SUBJ_SHORT[it] ?: subjectName(it)?.split(" ")?.take(2)?.joinToString(" ") }
    private fun subj(b: PlannedBlock): String? = subjectShort(b.subjectId ?: b.portions.firstOrNull()?.subjectId)

    /** «ص ۱۲ تا ۱۳» — the actual printed pages, never a bare count next to «درس» */
    fun pageRange(p: Portion): String? {
        val a = p.pages.minOrNull() ?: p.pageFrom ?: return null
        val z = p.pages.maxOrNull() ?: p.pageTo ?: a
        return if (a == z) "ص ${Fa.digits(a)}" else "ص ${Fa.digits(a)} تا ${Fa.digits(z)}"
    }
    fun pageRangeShort(p: Portion): String? {
        val a = p.pages.minOrNull() ?: p.pageFrom ?: return null
        val z = p.pages.maxOrNull() ?: p.pageTo ?: a
        return if (a == z) "ص ${Fa.digits(a)}" else "ص ${Fa.digits(a)}–${Fa.digits(z)}"
    }
    private fun firstFit(cands: List<List<String>>): String {
        // v9: the width budget AND the ≤ 28-character rule of every short title (Presenter.TITLE_MAX)
        for (c in cands) { val t = c.filter { it.isNotBlank() }.distinct().joinToString(" · "); if (em(t) <= BUDGET_EM && t.length <= Presenter.TITLE_MAX) return t }
        return fit(cands.last().joinToString(" · "))
    }

    /** the detail line repeats nothing of the title: only steps that are not already named there */
    fun detail(b: PlannedBlock): String {
        val t = title(b)
        // v9 row 41: a gap block says how many tests and which pages of its lesson
        b.portions.singleOrNull()?.takeIf { it.itemId.startsWith("gf:") }?.let { g ->
            return fit(listOfNotNull(g.tests?.let { "${Fa.digits(it)} تست" }, pageRange(g)).joinToString(" · ").ifBlank { Fa.duration(g.minutes) }) }
        val v = b.portions.firstOrNull { it.kind == TaskKind.VIDEO || it.kind == TaskKind.PREREQ }
        val bookFirst = v?.let { bookName(it) }?.takeIf { it.isNotBlank() && !t.contains(it) }
        val extra = b.portions.drop(1).map { p -> when {
            p.kind == TaskKind.REVIEW -> "مرور ${Fa.digits(p.minutes)} دقیقه"
            p.kind == TaskKind.ANALYSIS -> "تحلیل ${Fa.digits(p.minutes)} دقیقه"
            p.kind.isTest -> p.tests?.let { "${Fa.digits(it)} تست" } ?: "تست"
            p.kind == TaskKind.READ_TEXTBOOK || p.kind == TaskKind.READ_HELPER -> listOfNotNull(p.lessonN?.let { "درس ${Fa.digits(it)}" }, pageRange(p)).joinToString(" ").ifBlank { null }
            else -> null
        } }.filterNotNull().filter { !t.contains(it) }.distinct()
        return fit((listOfNotNull(bookFirst) + extra).joinToString(" · "))
    }
}

/* ===================================================================== stale night plan (v6 screenshot 1 Dec) */
/**
 * The v5/v6 «از الان» tapped after midnight left a plan in the small hours (01:49, 02:34, «۰۳:۰۳ تا ۰۶:۲۰») that
 * stayed in today's list beside the fresh plan of the afternoon. Rules: a never-started, unlogged block of today that
 * lies in sleep time (before waking or after the bed limit) is discarded, and so is an auto-missed copy of a block
 * whose work is planned again later today. Today's list and the now-card read the same rows afterwards.
 */
object StalePlan {
    data class Row(val id: Long, val day: Long, val start: Int, val end: Int, val pending: Boolean, val started: Boolean,
                   val userLogged: Boolean, val optional: Boolean, val items: Set<String>)

    fun discard(rows: List<Row>, today: Long, now: Int, wake: Int, bedLimit: Int): Set<Long> {
        val t = rows.filter { it.day == today }
        val night = t.filter { !it.started && !it.userLogged && !it.optional && (it.start < wake || it.end > bedLimit + 30) }.map { it.id }
        val futureItems = t.filter { it.pending && it.start >= now }.flatMap { it.items }.toSet()
        val movedCopies = t.filter { !it.pending && !it.started && !it.userLogged && it.end <= now && it.items.isNotEmpty() && it.items.all { i -> i in futureItems } }.map { it.id }
        return (night + movedCopies).toSet()
    }

    /** an «از الان» override is stale when it was set in the night or on another day */
    fun overrideStale(startMinute: Int?, wake: Int, bedtime: Int): Boolean = startMinute != null && (startMinute < wake || startMinute >= bedtime)
}


/* ===================================================================== every subject in weeks 1–2 */
/**
 * v7: a subject that the ramp, a late نهایی window or the Farhangian start week keeps out of the first two weeks
 * still gets one short «آشنایی» reading of its first lesson in week 2 (real pages of lesson 1, ≤ 15′), placed after
 * the day's last block inside a study window. Nothing is hidden; the ramp stays (week 1 untouched).
 */
object FirstTouch {
    const val MINUTES = 15
    private val FT_LIGHT = setOf(TaskKind.DRILL, TaskKind.MINI_TEST, TaskKind.ERROR_NOTEBOOK, TaskKind.WEEKLY_REVIEW, TaskKind.MONTHLY_REVIEW, TaskKind.SKIM, TaskKind.MICRO)

    fun apply(planner: Planner, input: PlanInput, blocks: List<PlannedBlock>): List<PlannedBlock> {
        val ps = input.planStartDay ?: input.startDay
        val w2 = (ps + 7) until (ps + 14)
        if (blocks.none { it.epochDay in w2 }) return blocks
        val active = planner.activeSubjects(input.profile, emptySet(), input.settings)
        val seen = blocks.filter { it.epochDay in ps until ps + 14 && !it.optional }.flatMap { it.portions }.map { it.subjectId }.toSet()
        val missing = active.filter { it.id !in seen }
        if (missing.isEmpty()) return blocks
        val out = blocks.toMutableList()
        val usedDays = HashMap<Long, Int>()
        for (s in missing) {
            val book = planner.plannableBooks(s, input.profile, input.settings).sortedBy { it.grade }.firstOrNull() ?: continue
            val l = book.lessons.minByOrNull { it.n } ?: continue
            // v9 engine2: a replan (raised hours, «از الان») keeps done work — the subject was already seen when its
            // «آشنایی» or any of its book's items is in the progress
            if (input.progress.any { (id, pr) -> pr.done > 0.0 && (id == "ft:${book.id}:${l.n}" || id.split(':').getOrNull(1) == book.id) }) continue
            val pages = min(l.pages.coerceAtLeast(1), 3)
            val from = l.startPage; val to = l.startPage + pages - 1
            val title = "${Texts.bookShort(book)} — درس ${Fa.digits(l.n)}: ${Fa.text(l.title)}"
            // own id «ft:»: a preview read; the lesson's real reading stays in the plan (honest coverage)
            val p = Portion("ft:${book.id}:${l.n}", TaskKind.READ_TEXTBOOK, s.id, title, "آشنایی: صفحه‌ی ${Fa.digits(from)} تا ${Fa.digits(to)}", MINUTES,
                pages.toDouble() / l.pages.coerceAtLeast(1), pageFrom = from, pageTo = to, bookId = book.id, lessonN = l.n,
                // v9: the lesson's own importance (Konkur weight 1..3), like every other lesson portion
                importance = 2).let { it.copy(importance = Importance.of(it, planner.studyData).coerceIn(1, 3)) }
            var placed = false
            // v9 engine4 (V7Test.everySubjectInWeeksOneAndTwo: the per-day budget cap removed a week-2 «آشنایی» placed on top of a
            // full day): days that still have 15′ of budget come first
            fun roomOf(d: Long) = (runCatching { planner.dayInfo(d, input).budget }.getOrDefault(0) - out.filter { it.epochDay == d && !it.optional }.sumOf { it.minutes })
            for (d in w2.filter { it >= input.startDay }.sortedWith(compareBy({ if (roomOf(it) >= MINUTES) 0 else 1 }, { usedDays[it] ?: 0 }))) {
                if (placed) break
                if (!Whereabouts.bookAvailable(input.profile, book.id, Whereabouts.placeOf(planner, input, d))) continue
                val info = runCatching { planner.dayInfo(d, input) }.getOrNull() ?: continue
                val windows = info.windows
                // v8 (audit): the «آشنایی» stays inside the day's budget — when the day is full, the day's longest reading
                // block gives 15′ (its portions keep only the share they still cover; the rest is planned again)
                val used = out.filter { it.epochDay == d && !it.optional }.sumOf { it.minutes }
                val backup = ArrayList(out)
                if (used + MINUTES > info.budget) {
                    val idx = out.indices.filter { i -> out[i].epochDay == d && !out[i].optional && out[i].portions.isNotEmpty() &&
                        out[i].portions.all { it.kind == TaskKind.READ_TEXTBOOK || it.kind == TaskKind.READ_HELPER } && out[i].minutes >= 25 + MINUTES }
                        .maxByOrNull { out[it].minutes }
                        // v9 engine4: else a light block (drill, mini test, error notebook, weekly / monthly review, skim) gives the 15′
                        ?: out.indices.filter { i -> out[i].epochDay == d && !out[i].optional && out[i].portions.isNotEmpty() && out[i].minutes >= 15 + MINUTES &&
                            out[i].portions.all { it.kind in FT_LIGHT && !it.itemId.startsWith("rv:") } }.maxByOrNull { out[it].minutes }
                    // a day too small to give 15′ still gets the one «آشنایی» on top (v7 rule: every subject seen in weeks 1–2)
                    val b = idx?.let { out[it] }; val over = used + MINUTES - info.budget
                    val cut = if (b == null) 0 else min(over, b.minutes - (if (b.portions.all { it.kind in FT_LIGHT }) 15 else 25))
                    if (b != null && cut >= over) {
                    val share = (b.minutes - cut).toDouble() / b.minutes
                    out[idx!!] = b.copy(end = b.end - cut, split = emptyList(), portions = b.portions.map { PortionSplit.split(it, share).first })
                    // later blocks of the day move up so no unlabelled gap opens
                    for (j in out.indices) if (out[j].epochDay == d && out[j].start >= b.end) out[j] = out[j].copy(start = out[j].start - cut, end = out[j].end - cut)
                    }
                    // v9 engine4 (V9InvariantsTest I1, placed ≤ the student's own minutes): with own daily hours the «آشنایی» is never
                    // put on top of a full day — the next week-2 day is tried, and with none it is not placed (measured by the audit)
                    else if (PassFirst.active(input.settings)) continue
                }
                val dayBlocks = out.filter { it.epochDay == d && !it.optional }
                for (w in windows) {
                    val lastEnd = dayBlocks.filter { it.start >= w.start && it.start < w.end }.maxOfOrNull { it.end }
                    val st = if (lastEnd == null) w.start else lastEnd + 10
                    if (st + MINUTES <= w.end && out.none { it.epochDay == d && it.start < st + MINUTES && st < it.end }) {
                        out += PlannedBlock(d, st, st + MINUTES, s.id, title, listOf(p), 0, "", 1, kind = TaskKind.READ_TEXTBOOK, activity = "memory_conceptual",
                            fullDetail = p.detail, note = "آشنایی با کتاب")
                        usedDays[d] = (usedDays[d] ?: 0) + 1
                        placed = true; break
                    }
                }
                if (!placed) { out.clear(); out.addAll(backup) }
            }
        }
        if (input.settings.parallelGrades) touchBooks(planner, input, out)
        return out
    }

    /**
     * v9 engine5 (v5 rule: the grade books of a subject run in parallel; V5FeaturesTest.concurrentGradesAndPrereqs): a grade
     * book of a Konkur subject that the plan does not reach in weeks 1–6 (ramp time spread over 15 subjects) gets one short
     * «آشنایی با کتاب» (≤ 15′, first pages of its first lesson) in weeks 3–6 — only on a day its first lesson's prerequisites
     * are already read, the book is with the student and the day still has 15′ of its own budget (never on top of a full day).
     */
    private fun touchBooks(planner: Planner, input: PlanInput, out: MutableList<PlannedBlock>) {
        val ps = input.planStartDay ?: input.startDay
        val win = (ps + 14) until (ps + 42)
        if (out.none { it.epochDay in win }) return
        val data = planner.studyData
        val touched = out.filter { it.epochDay < ps + 42 && !it.optional }.flatMap { it.portions }.mapNotNull { it.bookId }.toSet()
        val keys = data.books.flatMap { b -> b.lessons.map { "${b.id}:${it.n}" } }.toSet()
        val edges = PrereqOrder.edges(data, keys)
        fun lastRead(k: String): Long? = out.filter { b -> b.portions.any { PrereqOrder.isFirstRead(it) && !it.itemId.startsWith("ft:") && !it.itemId.startsWith("fb:") && PrereqOrder.key(data, it.itemId) == k } }.maxOfOrNull { it.epochDay }
        for (s in planner.activeSubjects(input.profile, emptySet(), input.settings)) {
            if (planner.isFinalOnly(s, input.profile.target) || s.farhangianOnly) continue
            for (book in planner.plannableBooks(s, input.profile, input.settings).filter { it.grade in 10..12 && it.id !in touched }) {
                val l = book.lessons.minByOrNull { it.n } ?: continue
                if (input.progress.any { (id, pr) -> pr.done > 0.0 && id.split(':').getOrNull(1) == book.id }) continue
                val reqs = edges["${book.id}:${l.n}"].orEmpty()
                val ready = reqs.map { lastRead(it) }.let { r -> if (r.any { it == null }) Long.MAX_VALUE else (r.filterNotNull().maxOrNull() ?: Long.MIN_VALUE) + 1 }
                val pages = min(l.pages.coerceAtLeast(1), 3)
                val from = l.startPage; val to = l.startPage + pages - 1
                val title = "${Texts.bookShort(book)} — درس ${Fa.digits(l.n)}: ${Fa.text(l.title)}"
                // own id «fb:» (the week-2 «ft:» preview keeps its own rules); inside the day's budget, never on top
                val p = Portion("fb:${book.id}:${l.n}", TaskKind.READ_TEXTBOOK, s.id, title, "آشنایی: صفحه‌ی ${Fa.digits(from)} تا ${Fa.digits(to)}", MINUTES,
                    pages.toDouble() / l.pages.coerceAtLeast(1), pageFrom = from, pageTo = to, bookId = book.id, lessonN = l.n, importance = 2)
                    .let { it.copy(importance = Importance.of(it, data).coerceIn(1, 3)) }
                for (d in win.filter { it >= input.startDay && it >= ready }) {
                    if (!Whereabouts.bookAvailable(input.profile, book.id, Whereabouts.placeOf(planner, input, d))) continue
                    if (planner.isFinalExamDay(d, input.settings)) continue
                    val info = runCatching { planner.dayInfo(d, input) }.getOrNull() ?: continue
                    val dayBlocks = out.filter { it.epochDay == d && !it.optional }
                    if (dayBlocks.sumOf { it.minutes } + MINUTES > info.budget) continue
                    var gaps = info.windows
                    for (o in dayBlocks) gaps = planner.subtract(gaps, TimeRange(o.start - 10, o.end + max(10, o.breakAfter)))
                    val g = gaps.firstOrNull { it.minutes >= MINUTES } ?: continue
                    out += PlannedBlock(d, g.start, g.start + MINUTES, s.id, title, listOf(p), 10, "", 1, kind = TaskKind.READ_TEXTBOOK, activity = "memory_conceptual",
                        fullDetail = p.detail, note = "آشنایی با کتاب")
                    break
                }
            }
        }
    }
}


/**
 * v9 engine3: two invariants the post-steps (PassFirst, PrereqOrder, LessonTests) can break when they move a reading:
 *  - a spaced review («rv:<item>:<interval>») of an item never on/before the last day that item is still read
 *    (V7ReviewTest.noReviewBeforeTheReadingIsFinished) — such a review is dropped, the block shrinks / goes;
 *  - work of the previous plan that was due before now and is not done stays marked «جبرانی» (compensation) wherever it
 *    lands now (FlexibilityTest.lateStartReplansRestOfDayAndCompensates; the planner marks it, the post-steps rebuilt it).
 */
/**
 * v9 engine3 (minute-exact days, PlannerV2Test.breaksAreNeverTiny, V9InvariantsTest I7): the last word on a day's clock.
 * A block that runs into the next one (a post-step grew it by a rounding remainder) ends where the next starts — its last
 * portion gives the minutes back; and a short gap (≤ 30′) inside a day is written as that block's break, so the break
 * shown is the real one.
 */
object Tidy {
    fun apply(sorted: List<PlannedBlock>): List<PlannedBlock> {
        val out = sorted.toMutableList()
        for ((_, idx) in out.indices.filter { !out[it].optional }.groupBy { out[it].epochDay }) {
            for ((ia, ib) in idx.zipWithNext()) {
                var a = out[ia]; val b = out[ib]
                val over = a.end - b.start
                // v9 engine4 (I5: Tidy cut 18′ of a first reading, so the next lesson started before its base was read): when the
                // earlier block ends in a first-pass reading and the later one is extra work (not a reading, not a lesson test),
                // the later block starts later and gives the minutes from its front instead
                val firstRead = { p: Portion -> p.pass <= 1 && (p.kind == TaskKind.READ_TEXTBOOK || p.kind == TaskKind.READ_HELPER || p.kind == TaskKind.VIDEO || p.kind == TaskKind.PREREQ) }
                if (over > 0 && a.portions.lastOrNull()?.let(firstRead) == true && b.portions.isNotEmpty() && b.portions.none { firstRead(it) || it.itemId.startsWith("tt:") || it.itemId.startsWith("an:tt:") } &&
                    b.portions.first().minutes > over && b.minutes - over >= 10) {
                    val p0 = b.portions.first()
                    out[ib] = b.copy(start = b.start + over, portions = listOf(p0.copy(minutes = p0.minutes - over)) + b.portions.drop(1), split = emptyList())
                    out[ia] = a.copy(breakAfter = 0)
                    continue
                }
                if (over > 0) {
                    val last = a.portions.lastOrNull()
                    if (last != null && last.minutes > over) {
                        val ps = a.portions.dropLast(1) + last.copy(minutes = last.minutes - over)
                        a = a.copy(end = b.start, portions = ps, split = emptyList())
                    }
                }
                val gap = b.start - a.end
                if (gap in 0..30 && a.breakAfter != gap) a = a.copy(breakAfter = gap)
                out[ia] = a
                // a whole lesson test shorter than 40′ and its analysis right after it are one sitting (one block): «تست + تحلیل»
                val tests = a.portions.filter { it.kind.isTest }.map { it.itemId }.toSet()
                if (a.kind == TaskKind.TEST_TALIFI && a.minutes < 40 && gap == 0 && tests.isNotEmpty() && b.portions.isNotEmpty() &&
                    b.portions.all { it.kind == TaskKind.ANALYSIS && it.itemId.removePrefix("an:") in tests }) {
                    out[ia] = a.copy(end = b.end, portions = a.portions + b.portions, breakAfter = b.breakAfter, split = emptyList())
                    out[ib] = b.copy(portions = emptyList())
                }
            }
        }
        return out.filter { it.portions.isNotEmpty() || it.optional }
    }
}

object Fixups {
    /**
     * v10 (fix 3, research §4 R1 «اجباری»): every lesson reading (any pass) finished on day d in the FINAL plan gets its 15′
     * day-after review (rv:<item>:1) on d+1, else d+2 — in the day's free budget and a free gap of its study windows. The
     * planner registers this review itself; this catches readings the post-steps (PassFirst, PrereqOrder) placed or moved.
     * A reading whose review finds no room stays as it is (measured by the probe, never hidden).
     */
    fun nextDayReviews(planner: Planner, input: PlanInput, catalog: List<ItemInfo>, blocks: List<PlannedBlock>): List<PlannedBlock> {
        if (!input.settings.v10) return blocks
        val kd = planner.konkurDay(input.settings)
        val items = catalog.filter { it.kind == TaskKind.READ_TEXTBOOK && it.id.startsWith("rd:") }.associateBy { it.id }
        val out = blocks.sortedWith(compareBy({ it.epochDay }, { it.start })).toMutableList()
        val got = HashMap<String, Double>(); val fin = HashMap<String, Long>()
        input.progress.forEach { (id, pr) -> items[id]?.let { got[id] = it.minutes * pr.done } }
        for (b in out) for (p in b.portions) { val i = items[p.itemId] ?: continue
            if (fin.containsKey(i.id)) continue
            val g = (got[i.id] ?: 0.0) + p.minutes; got[i.id] = g
            if (g >= i.minutes - 1.0) fin[i.id] = b.epochDay }
        val infoCache = HashMap<Long, DayInfo?>()
        // v11 (goal 2): the +7 review (R3) is guaranteed the same way, on d+7..d+10 (the research window), 12′
        val offs = if (input.settings.engineV11) listOf(1, 7) else listOf(1)
        for (off in offs) {
        val hasR1 = HashMap<String, MutableList<Long>>()
        for (b in out) for (p in b.portions) if (p.kind == TaskKind.REVIEW && p.itemId.startsWith("rv:") && p.itemId.endsWith(":$off"))
            hasR1.getOrPut(p.itemId.removePrefix("rv:").removeSuffix(":$off")) { mutableListOf() } += b.epochDay
        val win = if (off == 1) 1..2 else 7..10
        val any7 = if (off == 1) 1..2 else 5..14
        val len = if (off == 1) 15 else 12
        for ((id, d) in fin.entries.sortedBy { it.value }) {
            if (d < input.startDay || hasR1[id]?.any { it in (d + any7.first)..(d + any7.last) } == true) continue
            val i = items.getValue(id)
            // v11 (goal 5): no review of a نهایی-only book on or after its own exam day
            val examOfBook = id.split(':').getOrNull(1)?.let { input.settings.finalExamDates[it] }?.let { JalaliDate.parseOrNull(it)?.toEpochDay() }
            val finalOnlyItem = planner.data0.subjectById[i.subjectId]?.let { planner.isFinalOnly(it, input.profile.target) } == true
            for (day in (d + win.first)..(d + win.last)) {
                if (day >= kd - 2 || planner.isFinalExamDay(day, input.settings)) continue
                if (input.settings.engineV11 && finalOnlyItem && examOfBook != null && day >= examOfBook) continue
                val info = infoCache.getOrPut(day) { runCatching { planner.dayInfo(day, input) }.getOrNull() } ?: continue
                val list = out.filter { it.epochDay == day && !it.optional }
                if (list.sumOf { it.minutes } + len > info.budget + 15) continue // R1 is mandatory: up to 15′ over, Fixups.budget then trims the day's extras (skim, drill, mini test)
                var placed = false
                for (w in info.windows) {
                    var gaps = listOf(w)
                    for (o in out.filter { it.epochDay == day }) gaps = planner.subtract(gaps, TimeRange(o.start - 5, o.end + 5))
                    val g = gaps.firstOrNull { it.minutes >= len } ?: continue
                    val p = if (off == 1) Portion("rv:$id:1", TaskKind.REVIEW, i.subjectId, "مرور — ${i.title}", "مرور روز بعد: بدون کتاب ۳ نکته بنویس، بعد ۸ تا ۱۰ تست یا پرسش", 15, 1.0, i.pass,
                        reviewInterval = 1, dueDay = day)
                        else Portion("rv:$id:7", TaskKind.REVIEW, i.subjectId, "مرور — ${i.title}", "مرور هفتهٔ بعد: بدون کتاب ۳ نکته بنویس، بعد ۱۰ تست کوتاه؛ غلط‌ها به دفتر خطا", len, 1.0, i.pass,
                        reviewInterval = 7, dueDay = day)
                    out += PlannedBlock(day, g.start, g.start + len, i.subjectId, if (off == 1) "مرور روز بعد" else "مرور هفتهٔ بعد", listOf(p), 5, planner.phaseOf(day, input.settings).id, i.pass, kind = TaskKind.REVIEW)
                    placed = true; break
                }
                if (placed) break
            }
        }
        }
        return out.sortedWith(compareBy({ it.epochDay }, { it.start }))
    }

    /**
     * row 9 last resort: a first-pass lesson test still on/before its reading's last day (a reading tail moved by a post-step)
     * goes, with its analysis right after it, to the end of a study window on day e+1..e+3 that still has room in its
     * budget; when no such day exists it stays (measured, never hidden).
     */
    fun lateTests(planner: Planner, input: PlanInput, blocks: List<PlannedBlock>): List<PlannedBlock> {
        val re = TestGap.readEnd(blocks)
        val kd = planner.konkurDay(input.settings)
        fun key(p: Portion): String? { val id = p.itemId.removePrefix("an:"); if (!id.startsWith("tt:") || p.pass > 1) return null
            val q = id.split(':'); return if (q.size >= 3) q[1] + ":" + q[2] else null }
        val out = blocks.sortedWith(compareBy({ it.epochDay }, { it.start })).toMutableList()
        val bad = out.filter { b -> !b.optional && TestGap.isTestBlock(b) && b.portions.any { p -> !p.itemId.startsWith("an:") && key(p)?.let { k -> re[k]?.let { b.epochDay <= it } } == true } }
        for (t in bad) {
            val k = t.portions.firstNotNullOf { key(it) }
            val e = re[k] ?: continue
            val an = out.firstOrNull { it.epochDay == t.epochDay && it.start >= t.end && it.start <= t.end + 15 && it.portions.all { p -> p.itemId.startsWith("an:tt:") && key(p) == k } }
            val pkg = t.minutes + (an?.minutes ?: 0)
            var moved = false
            for (d in (e + 1)..(e + 3)) {
                if (moved || d >= kd || planner.isFinalExamDay(d, input.settings)) continue
                val info = runCatching { planner.dayInfo(d, input) }.getOrNull() ?: continue
                val day = out.filter { it.epochDay == d && !it.optional }
                if (day.sumOf { it.minutes } + pkg > info.budget) continue
                for (w in info.windows) {
                    val last = day.filter { it.start >= w.start && it.start < w.end }.maxOfOrNull { it.end }
                    val st = if (last == null) w.start else last + 10
                    if (st + pkg > w.end || out.any { it.epochDay == d && it.start < st + pkg && st < it.end }) continue
                    out.remove(t); an?.let { out.remove(it) }
                    // v9 B (row 53b): a test moved out of a class period into a home study window is no longer «داخل کلاس»
                    fun home(n: String?) = if (n == IN_CLASS_NOTE) null else n
                    out += t.copy(epochDay = d, start = st, end = st + t.minutes, id = "$d-$st", breakAfter = 0, note = home(t.note))
                    an?.let { out += it.copy(epochDay = d, start = st + t.minutes, end = st + pkg, id = "$d-${st + t.minutes}", note = home(it.note)) }
                    moved = true; break
                }
            }
        }
        return out
    }

    /**
     * Placed ≤ available, every day (V9InvariantsTest I1): when the post-steps («آشنایی», top-ups, fillers) push a day past its
     * budget (+ in-class minutes), the most optional work goes first — «آشنایی» skims, drills, mini tests, error notebook,
     * extra «tests_prev» practice, then any block from the end of the day — and a last block may be shortened (≥ 10′ kept).
     */
    fun budget(planner: Planner, input: PlanInput, blocks: List<PlannedBlock>): List<PlannedBlock> {
        val out = blocks.toMutableList()
        val cutKinds = listOf(TaskKind.SKIM, TaskKind.MICRO, TaskKind.DRILL, TaskKind.MINI_TEST, TaskKind.ERROR_NOTEBOOK)
        // v9 engine5 (V7SmartTest.coverageAudit): a «آشنایی» (sk:) that is the ONLY session of its lesson is cut last — after every
        // other extra of the day — so the day keeps its budget and the lesson keeps its one session whenever anything else can go
        val sessions = HashMap<String, Int>()
        for (b in out) if (!b.optional) for (p in b.portions) if (p.bookId != null && p.lessonN != null) sessions.merge("${p.bookId}:${p.lessonN}", 1, Int::plus)
        fun onlySession(b: PlannedBlock) = b.portions.any { it.itemId.startsWith("sk:") } && b.portions.all { p -> p.bookId == null || p.lessonN == null || (sessions["${p.bookId}:${p.lessonN}"] ?: 0) <= 1 }
        for (d in out.filter { !it.optional }.map { it.epochDay }.distinct()) {
            val info = runCatching { planner.dayInfo(d, input) }.getOrNull() ?: continue
            val cap = info.budget + runCatching { planner.inClassWindows(d, input).sumOf { it.end - it.start } }.getOrDefault(0)
            fun used() = out.filter { it.epochDay == d && !it.optional }.sumOf { it.minutes }
            if (used() <= cap) continue
            val order = out.filter { it.epochDay == d && !it.optional }.sortedWith(compareBy<PlannedBlock>(
                // the last two weeks' «تورق» is the plan's final skim, not an extra
                // the week-2 «آشنایی» (v7: every subject seen in weeks 1–2) goes last, only when nothing else is left to cut
                { b -> val i = if (b.portions.any { it.itemId.startsWith("ft:") }) 99 else if (onlySession(b)) 98 else cutKinds.indexOf(b.kind); if (i >= 0) i else if (b.portions.all { it.pass >= 9 }) cutKinds.size else cutKinds.size + 1 }, { -it.start }))
            for (b in order) {
                // a first reading or a pass-1 lesson test is never cut here (prerequisite order and row 9 depend on them)
                // (a week-2 «آشنایی» ft: preview is not the lesson's reading); the last two weeks' «تورق» stays too
                if (b.portions.any { (PrereqOrder.isFirstRead(it) && !it.itemId.startsWith("ft:")) || (it.itemId.startsWith("tt:") && it.pass <= 1) ||
                        it.itemId.startsWith("an:tt:") || (it.itemId.startsWith("sk:") && d >= planner.konkurDay(input.settings) - 14) }) continue
                val over = used() - cap
                if (over <= 0) break
                // engine5 (PlannerV2Test.blockLengthsAreStandard: a 40′ فرهنگیان test was cut to 35′): a reading / test block keeps
                // the 40′ block floor — shortened only down to it, else it goes whole; light blocks keep the 10′ floor
                val light = setOf(TaskKind.REVIEW, TaskKind.ANALYSIS, TaskKind.DRILL, TaskKind.ERROR_NOTEBOOK, TaskKind.WEEKLY_REVIEW, TaskKind.MONTHLY_REVIEW,
                    TaskKind.SKIM, TaskKind.HOMEWORK, TaskKind.MICRO)
                val floor = if (b.portions.all { it.kind in light } || b.portions.any { it.itemId.startsWith("dp:") }) 10 else 40
                if (b.minutes - over >= floor && b.portions.size == 1) {
                    val i = out.indexOf(b); val p = b.portions[0]
                    out[i] = b.copy(end = b.end - over, portions = listOf(p.copy(minutes = p.minutes - over, fraction = p.fraction * (p.minutes - over) / p.minutes.coerceAtLeast(1))), split = emptyList())
                } else out.remove(b)
            }
            // v9 engine4 (I1: a re-placed 75′ lesson test + analysis put a 120′ day at 190′): still over → the day's pass-1 lesson
            // tests and their analyses get fewer questions (never < 20′ test / 5′ analysis); the readings stay whole
            if (used() > cap) for (i in out.indices.filter { k -> val it = out[k]; it.epochDay == d && !it.optional && it.portions.isNotEmpty() &&
                    it.portions.all { p -> p.itemId.startsWith("tt:") || p.itemId.startsWith("an:tt:") || p.itemId.startsWith("ct:") || p.itemId.startsWith("an:ct:") } }.sortedByDescending { out[it].minutes }) {
                val b = out[i]
                val over = used() - cap
                if (over <= 0) break
                val floor = if (b.kind == TaskKind.ANALYSIS) 5 else 20
                val cut = min(over, b.minutes - floor)
                if (cut <= 0) continue
                val f = (b.minutes - cut).toDouble() / b.minutes
                val ps = b.portions.map { p -> val nm = max(1, (p.minutes * f).toInt())
                    p.copy(minutes = nm, fraction = p.fraction * f, tests = p.tests?.let { t -> if (p.perTest != null && p.perTest > 0) max(1, (nm / p.perTest).toInt()) else max(1, (t * f).toInt()) }) }.toMutableList()
                val diff = (b.minutes - cut) - ps.sumOf { it.minutes }
                ps[ps.lastIndex] = ps.last().let { it.copy(minutes = max(1, it.minutes + diff)) }
                out[i] = b.copy(end = b.start + ps.sumOf { it.minutes }, portions = ps, split = emptyList())
                // an analysis right after its test follows it up (0′ break kept)
                val j = out.indices.firstOrNull { k -> k != i && out[k].epochDay == d && out[k].start == b.end && out[k].kind == TaskKind.ANALYSIS && !out[k].optional }
                if (j != null) { val a = out[j]; val sh = b.end - out[i].end; out[j] = a.copy(start = a.start - sh, end = a.end - sh) }
            }
            // v9 B (I1, the user's minute-exact rule: no day over its available minutes): the cap is enforced LAST, after every
            // other fixup — when only readings / lesson tests are left over, the day's latest block loses the extra minutes from its
            // end (the cut reading minutes stay reported as pass-1 minutes left, never hidden); its following analysis moves up
            while (used() > cap) {
                val over = used() - cap
                val i = out.indices.filter { out[it].epochDay == d && !out[it].optional && out[it].portions.isNotEmpty() }.maxByOrNull { out[it].start } ?: break
                val b = out[i]
                if (b.minutes <= over) { out.removeAt(i); continue }
                val ps = b.portions.toMutableList()
                var cut = over
                while (cut > 0 && ps.isNotEmpty()) { val l = ps.last()
                    if (l.minutes <= cut) { cut -= l.minutes; ps.removeAt(ps.lastIndex) }
                    else { ps[ps.lastIndex] = l.copy(minutes = l.minutes - cut, fraction = l.fraction * (l.minutes - cut) / l.minutes.coerceAtLeast(1),
                        tests = l.tests?.let { t -> max(1, t * (l.minutes - cut) / l.minutes.coerceAtLeast(1)) }); cut = 0 } }
                out[i] = b.copy(end = b.start + ps.sumOf { it.minutes }, portions = ps, split = emptyList())
            }
        }
        return out
    }

    fun apply(input: PlanInput, blocks: List<PlannedBlock>): List<PlannedBlock> {
        val comp = HashSet<String>()
        for (b in input.previous) {
            val past = b.epochDay < input.startDay || (b.epochDay == input.startDay && b.end <= input.startMinute)
            if (past) for (p in b.portions) if ((input.progress[p.itemId]?.done ?: 0.0) < 0.999) comp += p.itemId
        }
        val lastDay = HashMap<String, Long>()
        for (b in blocks) for (p in b.portions) if (!p.itemId.startsWith("rv:")) lastDay[p.itemId] = maxOf(lastDay[p.itemId] ?: Long.MIN_VALUE, b.epochDay)
        return blocks.mapNotNull { b ->
            val keep = b.portions.filter { p ->
                if (!p.itemId.startsWith("rv:")) true else {
                    val base = p.itemId.removePrefix("rv:").substringBeforeLast(':')
                    val e = lastDay[base]
                    e == null || b.epochDay > e || (b.epochDay == e && p.reviewInterval == 0)
                }
            }.map { p -> if (!p.compensation && p.itemId in comp) p.copy(compensation = true) else p }
            when {
                keep.isEmpty() -> null
                keep.size == b.portions.size -> b.copy(portions = keep)
                // the block keeps its time: the reviews still in it share the freed minutes (a review block stays 15–30′)
                else -> { val total = b.portions.sumOf { it.minutes }; val kept = keep.sumOf { it.minutes }.coerceAtLeast(1)
                    var given = 0
                    val grown = keep.mapIndexed { i, p -> val m = if (i == keep.lastIndex) total - given else (p.minutes.toDouble() * total / kept).roundToInt()
                        given += m; p.copy(minutes = m) }
                    b.copy(portions = grown, split = emptyList()) }
            }
        }
    }
}

/** v9 checklist 6: how much of the first pass the final plan really holds (reading minutes + lessons read in full) */
object PassCover {
    data class Cover(val share: Double, val full: Int, val total: Int)
    private val READ = setOf(TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER, TaskKind.VIDEO, TaskKind.PREREQ)
    fun of(catalog: List<ItemInfo>, blocks: List<PlannedBlock>, progress: Map<String, ItemProgress>, konkurDay: Long): Cover {
        val items = catalog.filter { it.pass <= 1 && it.kind in READ && !it.id.startsWith("dp:") }
        val got = HashMap<String, Double>()
        for (b in blocks) if (b.epochDay < konkurDay) for (p in b.portions) got[p.itemId] = (got[p.itemId] ?: 0.0) + p.minutes
        progress.forEach { (id, pr) -> items.firstOrNull { it.id == id }?.let { got[id] = (got[id] ?: 0.0) + it.minutes * pr.done } }
        val need = items.sumOf { it.minutes }.coerceAtLeast(1.0)
        val have = items.sumOf { min(it.minutes, got[it.id] ?: 0.0) }
        val lessons = items.filter { it.id.split(':').getOrNull(2)?.toIntOrNull() != null }.groupBy { it.id.split(':').let { p -> p[1] + ":" + p[2] } }
        val full = lessons.count { (_, l) -> l.all { (got[it.id] ?: 0.0) >= it.minutes - 1.0 } }
        return Cover((have / need).coerceIn(0.0, 1.0), full, lessons.size)
    }
    /** share of pass [k]'s reading (textbook, helper, video, foundation) planned before [until]; NaN when the plan has no pass k */
    fun passShare(catalog: List<ItemInfo>, blocks: List<PlannedBlock>, progress: Map<String, ItemProgress>, k: Int, until: Long): Double {
        val items = catalog.filter { (if (k == 1) it.pass <= 1 else it.pass == k) && it.kind in READ && !it.id.startsWith("dp:") }
        if (items.isEmpty()) return Double.NaN
        val got = HashMap<String, Double>()
        for (b in blocks) if (b.epochDay < until) for (p in b.portions) got[p.itemId] = (got[p.itemId] ?: 0.0) + p.minutes
        progress.forEach { (id, pr) -> if (pr.done > 0) items.firstOrNull { it.id == id }?.let { got[id] = (got[id] ?: 0.0) + it.minutes * pr.done } }
        val need = items.sumOf { it.minutes }.coerceAtLeast(1.0)
        return (items.sumOf { min(it.minutes, got[it.id] ?: 0.0) } / need).coerceIn(0.0, 1.0)
    }
    fun fullCount(shares: List<Double>): Int = shares.takeWhile { it >= 0.98 }.size
    private val ORD = listOf("اول", "دوم", "سوم", "چهارم", "پنجم")
    /** «؛ هدف ۴ دور: ۱ دور کامل جا می‌شود (دور دوم ۶۰٪، دور سوم ۲۰٪، دور چهارم ۰٪)» */
    fun passesLine(st: PlanStats): String {
        if (st.passGoal < 2 || st.passShares.size < 2) return ""
        val parts = st.passShares.withIndex().drop(1).take(st.passGoal - 1).joinToString("، ") { (i, v) -> "دور ${ORD.getOrElse(i) { Fa.digits(i + 1) }} ${Fa.percent(v)}" }
        val need = st.perDayForPasses.getOrNull(st.passGoal - 1)
        return " هدف ${Fa.digits(st.passGoal)} دور: با این ساعت‌ها ${Fa.digits(st.passesFit)} دور کامل تا کنکور جا می‌شود" +
            (if (need != null && st.passesFit < st.passGoal) "؛ برای ${Fa.digits(st.passGoal)} دور کامل حدود ${Fa.duration(need)} در روز لازم است" else "") +
            ". در برنامه: $parts."
    }
    fun line(c: Cover): String = "دور اول: ${Fa.percent(c.share)} خواندن تا کنکور در برنامه است؛ ${Fa.digits(c.full)} از ${Fa.digits(c.total)} درس کامل خوانده می‌شود" +
        if (c.full < c.total) "؛ ${Fa.digits(c.total - c.full)} درس کامل جا نمی‌شود." else "."
}


/**
 * v9 engine2: a video split over several blocks keeps continuous «دقیقه a تا b» bounds (PlannerV2Test). Post-steps
 * (PassFirst, PrereqOrder, LessonTests) make video portions without bounds; when any portion of a video lacks them,
 * the bounds of all its portions are laid again in time order from the item's footage, in proportion to the minutes.
 */
object VideoBounds {
    fun apply(catalog: List<ItemInfo>, blocks: List<PlannedBlock>): List<PlannedBlock> {
        val bad = blocks.flatMap { it.portions }.filter { it.kind == TaskKind.VIDEO && it.videoFrom == null }.map { it.itemId }.toSet()
        if (bad.isEmpty()) return blocks
        val info = catalog.filter { it.id in bad && it.footage > 0 }.associateBy { it.id }
        val sorted = blocks.sortedWith(compareBy({ it.epochDay }, { it.start }))
        val cum = HashMap<String, Double>()
        val prevTo = HashMap<String, Int>()
        fun r5(x: Double, foot: Int) = if (x >= foot - 0.5) foot else (x / 5).roundToInt() * 5
        return sorted.map { b ->
            if (b.portions.none { it.itemId in info }) b else b.copy(portions = b.portions.map { p ->
                val i = info[p.itemId]
                if (i == null || p.kind != TaskKind.VIDEO) p else {
                    val c0 = cum[p.itemId] ?: 0.0
                    val c1 = c0 + p.minutes; cum[p.itemId] = c1
                    val vf = prevTo[p.itemId] ?: r5(c0 / i.minutes * i.footage, i.footage)
                    val vt = max(vf + 1, r5(c1 / i.minutes * i.footage, i.footage)).coerceAtMost(max(vf + 1, i.footage))
                    prevTo[p.itemId] = vt
                    val nb = "\u00A0"
                    val range = "دقیقه$nb${Fa.digits(vf)}${nb}تا$nb${Fa.digits(vt)}"
                    val rx = Regex("دقیقه$nb[۰-۹0-9]+${nb}تا$nb[۰-۹0-9]+")
                    val d = if (rx.containsMatchIn(p.detail)) p.detail.replace(rx, range) else "${p.detail} — $range از ${Fa.digits(i.footage)}"
                    p.copy(videoFrom = vf, videoTo = vt, detail = d)
                }
            })
        }
    }
}
