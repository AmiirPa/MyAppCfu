package ir.konkur.engine

/**
 * v9 row 55: the full calculation behind «چند دور جا می‌شود» — the same numbers the planner fits with
 * ([PlanBuilder.makeBreakdown], filled inside [Planner.plan]; [Planner.breakdown] returns it).
 * Minutes everywhere; Persian lines in [lines] for the app (Home «بیشتر» / «حساب‌وکتاب برنامه»).
 */
data class BreakdownDay(val epochDay: Long, val dayType: String, val homeMinutes: Int, val inClassMinutes: Int)
data class BreakdownWeek(val weekStart: Long, val homeMinutes: Int, val inClassMinutes: Int)

/** pass-1 need of one subject: pages × minutes per page = reading; videos; foundation; tests + analysis; تشریحی */
data class SubjectPass1(
    val subjectId: String, val title: String, val exam: String,
    val lessons: Int, val pages: Int, val minPerPage: Double, val readingMinutes: Int,
    val videoMinutes: Int, val foundationMinutes: Int, val tests: Int, val testMinutes: Int, val analysisMinutes: Int,
    val tashrihiMinutes: Int, val otherMinutes: Int
) { val total: Int get() = readingMinutes + videoMinutes + foundationMinutes + testMinutes + analysisMinutes + tashrihiMinutes + otherMinutes }

data class PlanBreakdown(
    val startDay: Long, val konkurDay: Long, val mainEndDay: Long, val finalsStartDay: Long,
    val days: List<BreakdownDay>, val weeks: List<BreakdownWeek>,
    /** study minutes at home (day budgets) and in class (row 53) from the start until the Konkur */
    val homeMinutes: Int, val inClassMinutes: Int,
    /** the planner's capacity for passes until the end of the main passes (70 % of the budgets, test-share adjusted) */
    val passCapacity: Int,
    /** the other 30 %: spaced reviews, weekly reviews, drills, daily timed practice */
    val reviewReserve: Int,
    val pass1: List<SubjectPass1>,
    /** need of Konkur pass k (index 0 = pass 1 … 4 = pass 5), reading + video + tests + analysis */
    val passNeed: List<Int>,
    /** نهایی work that is not a Konkur pass (تشریحی ladder of نهایی-only books, نهایی-only pages) */
    val nahaeiNeed: Int,
    /** spaced reviews of every pass-1 lesson at the review offsets */
    val reviewNeed: Int,
    val goal: Int,
    /** minutes of passes 2..goal reserved from the start, and pass 1's share of the time */
    val reservedLaterPasses: Int, val pass1TimeShare: Double, val pass1Deadline: Long?,
    val passesFit: Int, val passesFitByFinals: Int, val perDayForPasses: List<Int>,
    val lines: List<String>,
    /** v9 engine6: the last pass's timed whole Konkur sections (mock-exam practice, not a reading pass): not inside [passNeed],
     *  added to the 5-pass total of [perDayForPasses] / [passesFit] */
    val timedSectionsNeed: Int = 0
)
