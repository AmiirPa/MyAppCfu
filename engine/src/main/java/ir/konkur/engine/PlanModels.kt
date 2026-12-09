package ir.konkur.engine

import kotlinx.serialization.Serializable

@Serializable
enum class TaskKind(val fa: String) {
    READ_TEXTBOOK("مطالعه کتاب درسی"),
    READ_HELPER("مطالعه کمک‌درسی"),
    TEST_TALIFI("تست تألیفی"),
    TEST_KONKUR("تست کنکور"),
    TASHRIHI("تمرین تشریحی"),
    REVIEW("مرور"),
    VIDEO("فیلم آموزشی"),
    FINAL_PREP("آمادگی امتحان نهایی"),
    MOCK_EXAM("آزمون جامع"),
    PREREQ("پایه و پیش‌نیاز"),
    ANALYSIS("تحلیل تست‌ها"),
    SKIM("تورق سریع"),
    /* v2 */
    DRILL("تمرین روزانه"),
    WEEKLY_REVIEW("مرور هفتگی"),
    MONTHLY_REVIEW("مرور ماهانه"),
    MINI_TEST("آزمونک هفتگی"),
    ERROR_NOTEBOOK("دفتر خطا"),
    /** a آزمون of the student's institute (قلم‌چی، گاج، …) on its official date */
    INSTITUTE_EXAM("آزمون آزمایشی"),
    /* v3 */
    /** «تکلیف شب»: short reinforcement of the day's lessons, last block before sleep */
    HOMEWORK("تکلیف شب"),
    /** optional dead-time micro tasks (ride wait, morning): never counted as missed */
    MICRO("کار سبک");

    val isTest: Boolean get() = this == TEST_TALIFI || this == TEST_KONKUR || this == MOCK_EXAM || this == MINI_TEST || this == INSTITUTE_EXAM
    /** counts as test/practice time for the «سهم تست» target */
    val isPractice: Boolean get() = isTest || this == ANALYSIS || this == TASHRIHI
    /** short kinds: may live in 10–30 minute blocks (everything else is ≥ 40 minutes) */
    val isShortKind: Boolean get() = this == REVIEW || this == ANALYSIS || this == DRILL || this == ERROR_NOTEBOOK || this == HOMEWORK || this == MICRO
    val isReview: Boolean get() = this == REVIEW || this == WEEKLY_REVIEW || this == MONTHLY_REVIEW
    /** counts as "studying the subject" for weekly coverage */
    val isMainStudy: Boolean get() = this == READ_TEXTBOOK || this == READ_HELPER || this == VIDEO || this == PREREQ ||
            this == TEST_TALIFI || this == TEST_KONKUR || this == TASHRIHI || this == FINAL_PREP
}

/** A piece of one work item placed inside a block. */
@Serializable
data class Portion(
    val itemId: String,
    val kind: TaskKind,
    val subjectId: String,
    /** short Persian title, e.g. «عربی (۳) — درس ۱» */
    val title: String,
    /** full Persian instruction, e.g. «صفحهٔ ۱ تا ۸ (PDF ۱۳ تا ۲۰) — متن درس، خودارزیابی» */
    val detail: String,
    val minutes: Int,
    /** share of the item's *total* amount this portion represents (0..1) */
    val fraction: Double,
    val pass: Int = 1,
    /** printed page range (first/last page of this portion; see [pages] for the exact list) */
    val pageFrom: Int? = null,
    val pageTo: Int? = null,
    val tests: Int? = null,
    val source: String? = null,
    val url: String? = null,
    val lessonPages: Int? = null,
    val itemMinutes: Int? = null,
    /** absolute question numbers inside the Konkur booklet (Konkur tests) */
    val qFrom: Int? = null,
    val qTo: Int? = null,
    /** solving minutes per test used for this portion */
    val perTest: Double? = null,
    /** for ANALYSIS portions: the test item analysed */
    val analysisOf: String? = null,
    /** video minute range (minutes of the video itself, not wall-clock) */
    val videoFrom: Int? = null,
    val videoTo: Int? = null,
    /* ---- v2 ---- */
    val bookId: String? = null,
    val lessonN: Int? = null,
    /** exact printed pages of this portion, in order (may skip excluded pages) */
    val pages: List<Int> = emptyList(),
    val pdfFrom: Int? = null,
    val pdfTo: Int? = null,
    val scope: Scope = Scope.KONKUR,
    /** this portion was planned earlier and not done: it is being compensated (جبرانی) */
    val compensation: Boolean = false,
    /** for REVIEW portions: interval in days (0 = same night) and the day the review was due */
    val reviewInterval: Int? = null,
    val dueDay: Long? = null,
    /** booklet id of Konkur tests / mocks */
    val bookletId: String? = null,
    /** analysis minutes were resized from the logged result */
    val resized: Boolean = false,
    /* ---- v3 ---- */
    /** ≤ 28 chars, no parentheses */
    val shortTitle: String = "",
    /** ≤ 40 chars, no parentheses */
    val shortDetail: String = "",
    /** full instruction without parentheses */
    val fullDetail: String = "",
    /** consolidation step: "review_prev" | "tests_prev" | "new" | null */
    val session: String? = null,
    /** lessons this portion covers (consolidation: the previous lessons) */
    val lessons: List<Int> = emptyList(),
    /* ---- v4 ---- */
    /** named sub-parts with minutes and quantities (sum = [minutes]) */
    val steps: List<Step> = emptyList(),
    /* ---- v5 ---- */
    /** Konkur/نهایی yield of the lesson: 3 high, 2 normal, 1 low, 0 unknown (no lesson) */
    val importance: Int = 0
)

@Serializable
data class PlannedBlock(
    val epochDay: Long,
    val start: Int,
    val end: Int,
    val subjectId: String?,
    val title: String,
    val portions: List<Portion>,
    /** minutes of break after this block (0 = continues directly, e.g. a test block followed by its analysis) */
    val breakAfter: Int,
    val phaseId: String,
    val pass: Int,
    /* ---- v2 ---- */
    val kind: TaskKind = portions.firstOrNull()?.kind ?: TaskKind.READ_TEXTBOOK,
    /** "{day}-{start}" — stable within one plan */
    val id: String = "$epochDay-$start",
    /** true when the break after this block is a long break */
    val longBreak: Boolean = false,
    /** Persian note shown under the block (e.g. «با زمان واقعی کنکور، ساعت ۸») */
    val note: String? = null,
    val compensation: Boolean = portions.any { it.compensation },
    /* ---- v3 ---- */
    /** optional (dead-time micro tasks): never counted as planned/missed in analytics */
    val optional: Boolean = false,
    /** ≤ 28 chars, no parentheses — list rows, widgets, notification titles */
    val shortTitle: String = "",
    /** ≤ 40 chars, no parentheses — subtitle / notification body */
    val shortDetail: String = "",
    /** full instruction (all portions), no parentheses */
    val fullDetail: String = "",
    /** "heavy" | "medium" | "light" (time-of-day placement) */
    val weight: String? = null,
    /* ---- v4 ---- */
    /** all steps of the block in order (portion steps, plus a soft-start gate on the first block after teaching) */
    val steps: List<Step> = emptyList(),
    /** what to do in the break after this block (eye rest after video, stretch, water), one short line */
    val breakTip: String? = null,
    /** "heavy_analytic" | "memory_conceptual" | "light_review_vocab" | "video" | "timed_test" (break table row used) */
    val activity: String? = null,
    /* ---- v5 ---- */
    /** highest [Portion.importance] of the block (1–3, 0 = none) */
    val importance: Int = 0,
    /* ---- v7 ---- */
    /** textbook · درسنامه · تست · یادداشت sub-steps of the reading part, in order, minutes summing exactly */
    val split: List<SubStep> = emptyList()
) {
    val minutes: Int get() = end - start
}

@Serializable
data class ItemProgress(val done: Double, val completedDay: Long? = null)

/** Result the student logged for a test item. */
@Serializable
data class TestResult(val correct: Int, val wrong: Int, val blank: Int) {
    val total get() = correct + wrong + blank
    val accuracy: Double get() = if (total == 0) 0.0 else correct.toDouble() / total
}

@Serializable
data class DayOverride(
    /** + extra minutes / - lost minutes */
    val deltaMinutes: Int = 0,
    val cancelled: Boolean = false,
    /** "today I have exactly X minutes" (null = use weekly setting + delta) */
    val totalMinutes: Int? = null,
    /** v2: custom available hours for this day (replaces the weekly windows) */
    val windows: List<TimeRange>? = null,
    /** v2: treat as a day off (no school/work) */
    val dayOff: Boolean? = null,
    /* ---- v3 ---- */
    /** explicit day type (check-in answer or user choice); null = auto-detected */
    val dayType: DayType? = null,
    /** check-in «فردا مدرسه داری؟»: false = no school that day (becomes a home/holiday day) */
    val school: Boolean? = null,
    /** check-in «چقدر وقت داری؟»: floor / target / ceiling of the day kind */
    val budgetLevel: BudgetLevel? = null,
    /** last minute of study for this day (e.g. 23:30 when starting late at night) */
    val endAt: Int? = null,
    /* ---- v4 ---- */
    /** energy check-in: 1 low «خسته‌ام», 2 normal (default), 3 high */
    val energy: Int? = null,
    /** a nap the student took/takes today (removed from the study windows) */
    val nap: TimeRange? = null,
    /* ---- v6 ---- */
    /** «کجا هستی؟» check-in: where the student is tonight (books available there); null = usual schedule */
    val place: Place? = null,
    /** v9 «کتاب‌ها پیشم نیست»: book ids not with the student on this day ("*" = all); PDF books on the phone stay usable */
    val booksAway: Set<String>? = null,
    /* ---- merge (MyAppCfu) ---- */
    /** sessions the student added by hand («جلسه‌ی دستی») on this day: their time is cut out of the study windows and their
     *  minutes out of the day's budget, so generated sessions are planned around them and never overlap them */
    val fixed: List<TimeRange>? = null
)

data class PlanInput(
    val profile: UserProfile,
    val settings: PlanSettings,
    val startDay: Long,
    /** blocks on [startDay] will not start before this minute of day */
    val startMinute: Int = 0,
    val progress: Map<String, ItemProgress> = emptyMap(),
    val overrides: Map<Long, DayOverride> = emptyMap(),
    val excludedSubjects: Set<String> = emptySet(),
    /** test item id -> logged result (analysis time adapts to wrong + blank) */
    val testResults: Map<String, TestResult> = emptyMap(),
    /** minutes already studied on [startDay] (subtracted from today's budget) */
    val usedToday: Int = 0,
    /* ---- v2 ---- */
    /** the plan before this re-plan (portions of it that were due before now and are not done become «جبرانی») */
    val previous: List<PlannedBlock> = emptyList(),
    /** day the student started using the plan (for behind-schedule maths); null = [startDay] */
    val planStartDay: Long? = null,
    /** plan only this many days ahead (null = until the Konkur). The catalog/stats still cover the whole horizon. */
    val horizonDays: Int? = null,
    /* ---- v5 ---- */
    /** adherence (0..1) of each finished week since [planStartDay] (index 0 = week 1); see [LoadCurve.history] */
    val loadHistory: List<WeekLoad> = emptyList(),
    /** subjectId → actual ÷ planned minutes per page (PaceTracker); 1.0 = as planned */
    val paceFactors: Map<String, Double> = emptyMap(),
    /* ---- v6 ---- */
    /** «شروع از اول از همین لحظه» / first run: the minute the plan started on [planStartDay] (that day's ramp minutes are pro-rated
     *  to the wall time left after it; with no routine window left a window opens until 22:30). null = a normal day */
    val freshStartMinute: Int? = null
)

@Serializable
data class ItemInfo(
    val id: String,
    val kind: TaskKind,
    val subjectId: String,
    val pass: Int,
    val minutes: Double,
    val title: String,
    val pages: Int = 0,
    val tests: Int = 0,
    /** v9 engine2: a video's footage minutes (0 = not a video) — post-steps set «دقیقه a تا b» from it */
    val footage: Int = 0
)

@Serializable
data class PlanStats(
    val days: Int,
    val capacityMinutes: Int,
    val requiredMinutes: Int,
    val passesPlanned: Int,
    val passFactorScale: Double,
    val unscheduledMinutes: Int,
    /* v2 */
    val plannedMinutes: Int = 0,
    val pass1EndDay: Long? = null,
    val mainEndDay: Long? = null,
    /** v3: neutral internal coverage metric (planned share of the full multi-pass work) — analytics only, never shown as a verdict */
    val coverage: Double = 1.0,
    /** v3: نهایی passes planned before the exams (ترمیم معدل) */
    val nahaeiPasses: Int = 0,
    /** v9 PassFirst: first-pass reading minutes still unscheduled before their deadlines (0 = pass 1 complete) */
    val pass1LeftMinutes: Int = 0,
    /** v9: lessons whose first reading does not fit (0 = every lesson read in full) */
    val pass1LessonsLeft: Int = 0,
    /** v9 PrereqOrder: first readings before a prerequisite's (0 expected) and short bridge reviews placed */
    val prereqViolations: Int = 0,
    val prereqBridged: Int = 0,
    /** v9 (never hidden): minutes per day needed for one full pass / three full passes, the planned average, lessons
     *  read fast (deferred) and the minutes that saves */
    val onePassPerDay: Int = 0,
    val threePassPerDay: Int = 0,
    val plannedPerDay: Int = 0,
    val deferredLessons: Int = 0,
    val deferredSavedMinutes: Int = 0,
    /** v9 checklist 6: share of the first-pass reading minutes planned before their deadlines (0..1) and lessons whose
     *  first reading is planned in full / all lessons (the same numbers as notes/v9_hours_table.md) */
    val pass1Share: Double = 0.0,
    val lessonsFull: Int = 0,
    val lessonsTotal: Int = 0,
    /** v9 checklist 9: first-pass lesson tests, those 1–3 days after their reading, those on / before the reading day */
    val lessonTests: Int = 0,
    val lessonTestsInGap: Int = 0,
    val lessonTestsSameDay: Int = 0,
    /** v9 row 51: the goal «تعداد دور» (PlanSettings.passesTarget), the share of each pass's reading planned before the
     *  Konkur (index 0 = pass 1 … ), how many full passes the study time holds (the catalog need of passes 1..k against
     *  the planner's capacity) by the end of the main passes and by the start of the نهایی,
     *  and the last day pass-1 reading may take (its reserved share; null = no reservation) */
    val passGoal: Int = 0,
    val passShares: List<Double> = emptyList(),
    val passesFit: Int = 0,
    val passesFitByFinals: Int = 0,
    val pass1DeadlineDay: Long? = null,
    /** passes whose reading is planned in full (≥ 98 %, from [passShares]) */
    val passesFullPlanned: Int = 0,
    /** minutes per study day the work of passes 1..k needs (index 0 = one pass, … index 4 = five passes) */
    val perDayForPasses: List<Int> = emptyList(),
    /** v13.1 FitAll: on, the duration scale used, lessons fully scheduled per pass (index 0 = pass 1), average minutes per lesson per
     *  pass (reading + tests), the minutes of passes 1..4 still unscheduled at the floors and the extra minutes per study day that
     *  would schedule them (0 = everything fits), plan runs used */
    val fitAll: Boolean = false,
    val fitScale: Double = 1.0,
    val passLessonsFull: List<Int> = emptyList(),
    val passMinutesPerLesson: List<Int> = emptyList(),
    val fitUnplacedMinutes: Int = 0,
    val fitExtraPerDay: Int = 0,
    val fitStudyDays: Int = 0,
    val fitRuns: Int = 0,
    /** v13.2 capacity-first ([CapacityFirst]): on, the share of each day kept for reviews / mocks / homework / drills, the pass minutes
     *  the latest-finish schedule could not hold on paper (0 = feasible), the soft rules relaxed (count by kind: prereq | testgap |
     *  gap | cap) and the first of them («date kind unit»), whether [fitExtraPerDay] was verified by a plan run that places every
     *  lesson of every pass, the plan runs of that binary search, and whether every lesson of every pass 1..4 is placed in full */
    val fitCapacityFirst: Boolean = false,
    val fitSigma: Double = 0.0,
    val fitAlapShortMinutes: Int = 0,
    val fitRelaxations: Map<String, Int> = emptyMap(),
    val fitRelaxSample: List<String> = emptyList(),
    val fitExtraVerified: Boolean = false,
    val fitSearchRuns: Int = 0,
    val fitComplete: Boolean = false,
    /** v13.2 [CapacityPlan] (FitAll plans): passes 1..5 achieved % at the student's minutes, the exact minimum extra minutes per
     *  study day for every pass target + tests + reviews + mocks + نهایی (verified), and the time split (study/test/review/nahaei/idle) */
    val capacityPassPct: List<Double> = emptyList(),
    val capacityExtraPerDay: Int = 0,
    val capacityExtraVerified: Boolean = false,
    val capacitySplit: Map<String, Int> = emptyMap(),
    /** v15.2: first read / short reviews / passes 2..4 / lessons that do not fit — plain, read-only ([Coverage]) */
    val syllabus: CoverageReport? = null
)

/** v9: minutes per day needed for one full pass / three passes, and the planned average */
data class Shortfall(val onePassPerDay: Int, val threePassPerDay: Int, val plannedPerDay: Int)

/** How a subject stands against its schedule. */
data class SubjectStatus(
    val subjectId: String,
    val title: String,
    val level: Level,
    val priority: Double,
    val totalMinutes: Int,
    val doneMinutes: Int,
    /** minutes that should be done by today if the student had followed the curve since [PlanInput.planStartDay] */
    val expectedMinutes: Int,
    val behindMinutes: Int,
    val percent: Double,
    val currentPass: Int,
    val passes: Int,
    /** last day of its planned work (null = something is unscheduled) */
    val projectedFinishDay: Long?,
    val unscheduledMinutes: Int
)

data class PlanResult(
    val blocks: List<PlannedBlock>,
    val catalog: List<ItemInfo>,
    val unscheduled: List<ItemInfo>,
    val warnings: List<String>,
    val stats: PlanStats,
    val konkurDay: Long,
    val activeSubjects: List<String>,
    /* v2 */
    val subjectStatus: List<SubjectStatus> = emptyList(),
    /** Persian tips for the current phase (last weeks, sleep alignment …) */
    val tips: List<String> = emptyList(),
    /** subjectId -> priority score used for ordering (coef × share × difficulty × volume × weakness) */
    val priorities: Map<String, Double> = emptyMap(),
    /* v3 */
    /** score-per-hour priority plan (easy-score subjects first) */
    val priorityPlan: List<SubjectPriority> = emptyList(),
    /** positive one-line Persian messages (same content as [warnings], which are positive too in v3) */
    val messages: List<String> = emptyList(),
    /* v5 */
    /** weekly minutes per subject for the first weeks (coefficient × weakness × volume, min/max share) */
    val allocations: List<WeekAllocation> = emptyList(),
    /** v9 row 55: the calculation behind the fitting (null for an empty plan) */
    val breakdown: PlanBreakdown? = null
) {
    fun day(epochDay: Long): List<PlannedBlock> = blocks.filter { it.epochDay == epochDay }
}


/** v3: one row of the priority plan (score per hour first). */
data class SubjectPriority(
    val subjectId: String,
    val title: String,
    /** expected Konkur score points per study hour (coefficient × questions × target% ÷ hours of pass 1) */
    val scorePerHour: Double,
    /** realistic target percent (0..1) */
    val targetPercent: Double,
    val rank: Int,
    /** "high" (first, near full marks), "mid", "fast" (compressed fast pass) */
    val tier: String,
    /** short positive Persian line, no parentheses */
    val line: String
)

/** v11 «مباحث حذفی من»: effect of dropping lessons ([Planner.dropEffect]); pass shares 0..1, index 0 = pass 1 */
data class DropEffect(val freedMinutes: Int, val passSharesBefore: List<Double>, val passSharesAfter: List<Double>, val line: String)
