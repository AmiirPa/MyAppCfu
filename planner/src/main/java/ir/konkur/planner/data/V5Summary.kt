package ir.konkur.planner.data

import kotlinx.serialization.Serializable

/** v5 engine outputs kept after each full re-plan (weights table, نهایی screen, passes); file plan_v5.json */
@Serializable
data class V5Summary(
    val generatedAt: Long = 0,
    val weekStart: Long = 0,
    val weekBudget: Int = 0,
    /** WeeklyAllocation rows of the current plan-week */
    val allocation: List<V5Alloc> = emptyList(),
    /** TashrihiSchedule: per نهایی book */
    val finals: List<V5Final> = emptyList(),
    /** PassReport: per subject */
    val passes: List<V5Pass> = emptyList(),
    /** RetakeRules coefficients per book */
    val weights: Map<String, Double> = emptyMap(),
    val loadLine: String? = null,
    val formula: String? = null,
    /** v8b: Feasibility report — one pass of content vs. the plan's capacity */
    val feasibility: V5Feas? = null,
    /** v9 row 55: the engine's PlanBreakdown (PlanResult.breakdown = Planner.breakdown) of this plan, copied 1:1 */
    val calc: V9CalcSum? = null
)

/** v9 row 55: serialisable copy of [ir.konkur.engine.PlanBreakdown]; no app arithmetic, fields copied as they are */
@Serializable
data class V9CalcSubject(val subjectId: String, val title: String, val pages: Int, val minPerPage: Double, val readingMinutes: Int, val videoMinutes: Int,
                         val foundationMinutes: Int, val tests: Int, val testMinutes: Int, val analysisMinutes: Int, val tashrihiMinutes: Int,
                         val otherMinutes: Int, val total: Int)

@Serializable
data class V9CalcSum(val days: Int, val weeks: Int, val homeMinutes: Int, val inClassMinutes: Int, val passCapacity: Int, val reviewReserve: Int,
                     val pass1: List<V9CalcSubject>, val passNeed: List<Int>, val nahaeiNeed: Int, val reviewNeed: Int, val goal: Int,
                     val reservedLaterPasses: Int, val pass1TimeShare: Double, val passesFit: Int, val passesFitByFinals: Int,
                     val perDayForPasses: List<Int>, val lines: List<String>) {
    companion object {
        fun of(b: ir.konkur.engine.PlanBreakdown) = V9CalcSum(b.days.size, b.weeks.size, b.homeMinutes, b.inClassMinutes, b.passCapacity, b.reviewReserve,
            b.pass1.map { V9CalcSubject(it.subjectId, Titles.unparen(it.title), it.pages, it.minPerPage, it.readingMinutes, it.videoMinutes, it.foundationMinutes,
                it.tests, it.testMinutes, it.analysisMinutes, it.tashrihiMinutes, it.otherMinutes, it.total) },
            b.passNeed, b.nahaeiNeed, b.reviewNeed, b.goal, b.reservedLaterPasses, b.pass1TimeShare, b.passesFit, b.passesFitByFinals,
            b.perDayForPasses, b.lines.map { Titles.unparen(it) })
    }
}

@Serializable
data class V5Feas(val contentMinutes: Int, val capacityMinutes: Int, val daysLeft: Int, val passesFit: Double, val realisticPasses: Int,
                  val perDayForOnePass: Int, val perDayNow: Int, val fullLessons: Int, val skimLessons: Int, val lines: List<String>)

@Serializable
data class V5Alloc(val subjectId: String, val title: String, val coefficient: Double, val gap: Double, val pages: Int, val difficulty: Double,
                   val importance: Double, val share: Double, val minutes: Int, val weight: String)

@Serializable
data class V5Final(val bookId: String, val title: String, val examDay: Long?, val weight: Double, val minutes: Int, val sessions: Int, val mocks: Int,
                   val hoursLine: String, val items: List<V5FinalItem> = emptyList())

@Serializable
data class V5FinalItem(val day: Long, val start: Int, val minutes: Int, val lessons: List<Int>, val title: String, val mock: Boolean)

@Serializable
data class V5Pass(val subjectId: String, val title: String, val byFinals: Double, val byKonkur: Double, val pass1ByFinals: Double, val weight: Double, val line: String)
