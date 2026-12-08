package ir.konkur.engine

import kotlin.math.max
import kotlin.math.roundToInt

/**
 * v8 (audit items 1–4, 6): the honest time sum the app shows. One source only — the planner's own catalog, whose lesson
 * minutes come from books.json minutes_by_level (StudyData) scaled by the student's level and pace — and the planner's
 * own day budgets (ramp / load curve) from today to the Konkur. No claim of passes that do not fit.
 *
 *  content  = minutes of ONE full pass: every planned lesson's reading / video / foundation + its lesson tests and analysis
 *  capacity = Σ day budgets from [PlanInput.startDay] to the day before the Konkur (and to the end of the finals)
 *  passes   = capacity ÷ content (the planner then chooses how many passes it builds and which lessons get only «آشنایی»)
 */
data class FeasibilityReport(
    val contentMinutes: Int,
    val capacityMinutes: Int,
    val capacityToFinalsMinutes: Int,
    val daysLeft: Int,
    /** full passes that fit by the Konkur at the current load (0.66 = two thirds of pass 1) */
    val passesFit: Double,
    /** whole passes the plan can really promise (never more than fit) */
    val realisticPasses: Int,
    /** minutes per day one full pass needs by the Konkur */
    val perDayForOnePass: Int,
    /** current average minutes per day of the plan */
    val perDayNow: Int,
    /** lessons read in full vs. given only «آشنایی» in the plan */
    val fullLessons: Int,
    val skimLessons: Int,
    val lines: List<String>
)

object Feasibility {
    /** v8b: the first line the app shows; never says a whole pass fits when it does not */
    fun headline(realistic: Int, share: Double, part: String): String = when {
        realistic >= 2 -> "تا کنکور حدود ${Fa.digits(realistic)} دور کامل جا می‌شود"
        realistic == 1 -> "تا کنکور یک دور کامل جا می‌شود"
        else -> "تا کنکور یک دور کامل هم جا نمی‌شود؛ $part"
    }

    private val MAIN = setOf(TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER, TaskKind.VIDEO, TaskKind.PREREQ, TaskKind.TEST_TALIFI, TaskKind.ANALYSIS)

    /** minutes of one full pass, from the catalog the planner built (pass 1 of every subject) */
    fun contentMinutes(result: PlanResult): Int =
        result.catalog.filter { it.pass <= 1 && it.kind in MAIN && !it.id.startsWith("dp:") }.sumOf { it.minutes }.roundToInt()

    fun of(planner: Planner, input: PlanInput, result: PlanResult,
           finalsEnd: Long = JalaliDate(1406, 3, 31).toEpochDay()): FeasibilityReport {
        val kd = result.konkurDay
        val days = (input.startDay until kd)
        val budgets = days.associateWith { d -> runCatching { planner.dayInfo(d, input).budget }.getOrDefault(0) }
        val cap = budgets.values.sum()
        val capF = budgets.filterKeys { it <= finalsEnd }.values.sum()
        val content = contentMinutes(result).coerceAtLeast(1)
        val n = days.count().coerceAtLeast(1)
        // what the plan really gives pass 1 (reading, video, foundation, lesson tests + analysis) — done work counts too
        val p1Ids = result.catalog.filter { it.pass <= 1 && it.kind in MAIN }.associateBy { it.id }
        val planned = result.blocks.filter { !it.optional }.flatMap { it.portions }.filter { p1Ids.containsKey(it.itemId) }.sumOf { it.minutes }
        val done = input.progress.entries.sumOf { (id, pr) -> (p1Ids[id]?.minutes ?: 0.0) * pr.done }.roundToInt()
        val share0 = ((planned + done).toDouble() / content).coerceAtMost(9.99)
        // v10 (fix 6): the same numbers as PlanStats — whole passes really scheduled (≥ 98 %) and the pass-1 reading share;
        // passesFit = full passes + the share of the next pass (0.66 = two thirds of pass 1)
        val st = result.stats
        val share = if (st.passShares.isEmpty()) share0 else st.passesFullPlanned + (st.passShares.getOrNull(st.passesFullPlanned) ?: 0.0)
        // the same pace without the ramp growth: this week's minutes per day for every day left
        val firstWeek = (input.startDay until input.startDay + 7).sumOf { budgets[it] ?: 0 } / 7.0
        val flatShare = (firstWeek * n * (planned.toDouble() / cap.coerceAtLeast(1))) / content
        val perDayNow = cap / n
        // v10 (fix 6): one «minutes per day for one pass» — the planner's own number (PlanStats.perDayForPasses[0])
        val perDay1 = st.perDayForPasses.getOrNull(0)?.takeIf { it > 0 } ?: (content.toDouble() / n).roundToInt()
        val reads = result.catalog.filter { it.pass <= 1 && it.kind == TaskKind.READ_TEXTBOOK && it.id.startsWith("rd:") }
            .map { it.id.split(':').take(3).joinToString(":") }.toSet()
        val scheduled = result.blocks.flatMap { it.portions }.filter { it.kind == TaskKind.READ_TEXTBOOK && it.itemId.startsWith("rd:") && it.pass <= 1 }
            .map { it.itemId.split(':').take(3).joinToString(":") }.toSet() +
            input.progress.filter { it.key.startsWith("rd:") && it.value.done > 0 }.keys.map { it.split(':').take(3).joinToString(":") }
        val skims = result.blocks.flatMap { it.portions }.filter { it.kind == TaskKind.SKIM && it.itemId.startsWith("sk:") }.map { it.itemId }.toSet()
        val full = reads.count { it in scheduled }
        val hours = { m: Int -> Fa.digits((m / 60.0).roundToInt()) }
        val dec = { x: Double -> Fa.digits("%.1f".format(java.util.Locale.ROOT, x)).replace('.', '٫') }
        fun passText(x: Double) = if (x >= 1.0) "حدود ${dec(x)} دور" else "حدود ${Fa.percent(x)} دور اول"
        val lines = buildList {
            // first line = the honest headline: how many whole passes really fit
            add(headline(share.toInt(), share, passText(share)))
            add("یک دور کامل همه‌ی درس‌ها: حدود ${hours(content)} ساعت خواندن و تست")
            add("وقت تو تا کنکور با این برنامه: حدود ${hours(cap)} ساعت")
            add("از این وقت حدود ${hours(planned + done)} ساعت به خواندن اول و تست درس‌ها می‌رسد؛ بقیه مرور و آزمون است")
            add("${Fa.digits(full)} درس کامل خوانده می‌شود و ${Fa.digits(skims.size)} درس فقط آشنایی سریع")
            add("اگر ساعت‌ها در حد این هفته بماند: ${passText(flatShare)}")
            add("برای یک دور کامل تا کنکور روزی حدود ${dec(perDay1 / 60.0)} ساعت لازم است")
            if (share < 1.0) add("درس‌های پرامتیاز اول می‌آیند؛ هر ساعت بیشتر، درس کامل بیشتری اضافه می‌کند")
        }.map { Tone.clean(Fa.digits(it)) }
        return FeasibilityReport(content, cap, capF, n, (share * 100).roundToInt() / 100.0, share.toInt(), perDay1, perDayNow, full, skims.size, lines)
    }
}
