package ir.konkur.engine

import kotlinx.serialization.Serializable
import kotlin.math.roundToInt

/** What the student marks on a planned task. */
@Serializable
enum class TaskStatus(val fa: String) {
    DONE("کامل خواندم"),
    PARTIAL("ناقص خواندم"),
    NOT_DONE("نخواندم"),
    TESTED("تست زدم"),
    NOT_TESTED("تست نزدم");

    /** statuses offered for a portion kind (reading-like vs test-like) */
    companion object {
        fun choicesFor(kind: TaskKind): List<TaskStatus> =
            if (kind.isTest) listOf(TESTED, PARTIAL, NOT_TESTED) else listOf(DONE, PARTIAL, NOT_DONE)
    }
}

/** One logged entry (the app stores these; analytics reads them). */
@Serializable
data class StudyLog(
    val epochDay: Long,
    val itemId: String,
    val subjectId: String,
    val kind: TaskKind,
    val status: TaskStatus,
    val plannedMinutes: Int,
    /** minutes really spent (timer, or planned × done share) */
    val actualMinutes: Int,
    /** 0..100 */
    val donePercent: Int,
    val pagesPlanned: Int = 0,
    val pagesDone: Int = 0,
    val testsPlanned: Int = 0,
    val testsDone: Int = 0,
    val correct: Int = 0,
    val wrong: Int = 0,
    val blank: Int = 0,
    /** id of the block this portion belonged to, and the minute the block really started (for drift analytics) */
    val blockId: String? = null,
    val actualStart: Int? = null
)

data class StatusUpdate(
    val progress: Map<String, ItemProgress>,
    val testResults: Map<String, TestResult>,
    val log: StudyLog
)

/**
 * Turns the student's marks into new progress for the planner, and builds the input for the re-plan.
 * Re-plan after every mark, late start, early stop or skipped block: the rest of the day moves to the next
 * free slot and the following days compensate (see ENGINE_API.md).
 */
object Replanner {

    /**
     * @param percent for PARTIAL: share of the portion done (0..100)
     * @param pagesRead for PARTIAL on reading: pages read from the start of the portion (overrides percent)
     * @param testsDone for TESTED/PARTIAL on tests: how many tests were solved (default: all)
     * @param result optional correct / wrong / blank counts (resizes the analysis block)
     * @param actualMinutes minutes really spent (timer); default = planned × done share
     */
    fun apply(
        progress: Map<String, ItemProgress>, testResults: Map<String, TestResult>, portion: Portion, status: TaskStatus, day: Long,
        percent: Int? = null, pagesRead: Int? = null, testsDone: Int? = null, result: TestResult? = null, actualMinutes: Int? = null,
        blockId: String? = null, actualStart: Int? = null
    ): StatusUpdate {
        val share: Double = when (status) {
            TaskStatus.DONE -> 1.0
            TaskStatus.NOT_DONE, TaskStatus.NOT_TESTED -> 0.0
            TaskStatus.TESTED -> {
                val planned = portion.tests ?: 0
                val n = testsDone ?: result?.total?.takeIf { it > 0 } ?: planned
                if (planned <= 0) 1.0 else (n.toDouble() / planned).coerceIn(0.0, 1.0)
            }
            TaskStatus.PARTIAL -> when {
                pagesRead != null && portion.pages.isNotEmpty() -> (pagesRead.toDouble() / portion.pages.size).coerceIn(0.0, 1.0)
                testsDone != null && (portion.tests ?: 0) > 0 -> (testsDone.toDouble() / portion.tests!!).coerceIn(0.0, 1.0)
                else -> ((percent ?: 50) / 100.0).coerceIn(0.0, 1.0)
            }
        }
        val p = HashMap(progress)
        val tr = HashMap(testResults)
        if (share > 0) {
            val cur = p[portion.itemId]?.done ?: 0.0
            val nd = (cur + portion.fraction * share).coerceIn(0.0, 1.0)
            val complete = nd > 0.995
            p[portion.itemId] = ItemProgress(if (complete) 1.0 else nd, if (complete) day else p[portion.itemId]?.completedDay)
        }
        if (result != null && result.total > 0) {
            val old = tr[portion.itemId]
            tr[portion.itemId] = if (old == null) result else TestResult(old.correct + result.correct, old.wrong + result.wrong, old.blank + result.blank)
        }
        val tests = portion.tests ?: 0
        val log = StudyLog(
            epochDay = day, itemId = portion.itemId, subjectId = portion.subjectId, kind = portion.kind, status = status,
            plannedMinutes = portion.minutes, actualMinutes = actualMinutes ?: (portion.minutes * share).roundToInt(),
            donePercent = (share * 100).roundToInt(),
            pagesPlanned = portion.pages.size, pagesDone = (portion.pages.size * share).roundToInt(),
            testsPlanned = tests, testsDone = if (portion.kind.isTest) (testsDone ?: result?.total?.takeIf { it > 0 } ?: (tests * share).roundToInt()) else 0,
            correct = result?.correct ?: 0, wrong = result?.wrong ?: 0, blank = result?.blank ?: 0,
            blockId = blockId, actualStart = actualStart
        )
        return StatusUpdate(p, tr, log)
    }

    /** Same status for every portion of a block (quick mode: one tap). */
    fun applyBlock(progress: Map<String, ItemProgress>, testResults: Map<String, TestResult>, block: PlannedBlock, status: TaskStatus, day: Long,
                   percent: Int? = null, actualMinutes: Int? = null, actualStart: Int? = null): Pair<StatusUpdate, List<StudyLog>> {
        var p = progress; var t = testResults
        val logs = mutableListOf<StudyLog>()
        val total = block.portions.sumOf { it.minutes }.coerceAtLeast(1)
        var last: StatusUpdate? = null
        for (po in block.portions) {
            val st = if (po.kind.isTest) when (status) { TaskStatus.DONE -> TaskStatus.TESTED; TaskStatus.NOT_DONE -> TaskStatus.NOT_TESTED; else -> status }
                else when (status) { TaskStatus.TESTED -> TaskStatus.DONE; TaskStatus.NOT_TESTED -> TaskStatus.NOT_DONE; else -> status }
            val am = actualMinutes?.let { (it * po.minutes.toDouble() / total).roundToInt() }
            val u = apply(p, t, po, st, day, percent = percent, actualMinutes = am, blockId = block.id, actualStart = actualStart)
            p = u.progress; t = u.testResults; logs += u.log; last = u
        }
        return (last ?: StatusUpdate(progress, testResults, StudyLog(day, block.id, block.subjectId ?: "all", block.kind, status, 0, 0, 0))) to logs
    }

    /** Minutes already studied today (from the logs), for [PlanInput.usedToday]. */
    fun minutesToday(logs: List<StudyLog>, day: Long): Int = logs.filter { it.epochDay == day }.sumOf { it.actualMinutes }

    /**
     * Input for re-planning "from now": keeps progress, test results and overrides; today's remaining budget is the
     * day's budget minus what was studied; blocks start no earlier than [nowMinute]; [previous] marks «جبرانی» portions.
     */
    fun replanInput(base: PlanInput, today: Long, nowMinute: Int, logs: List<StudyLog>, previous: List<PlannedBlock>,
                    progress: Map<String, ItemProgress> = base.progress, testResults: Map<String, TestResult> = base.testResults): PlanInput =
        base.copy(startDay = today, startMinute = nowMinute, usedToday = minutesToday(logs, today), progress = progress,
            testResults = testResults, previous = previous, planStartDay = base.planStartDay ?: base.startDay)
}
