package ir.konkur.engine

import kotlinx.serialization.json.*
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/* =====================================================================================================================
 * v5: BacklogMonitor (alerts + auto-actions), FeedbackPicker (non-repeating), Daily/Weekly reports, check-ins.
 * ===================================================================================================================*/

enum class AlertLevel(val fa: String) { NONE("روی ریل"), MILD("کمی فاصله"), SERIOUS("نیاز به جبران"), CRITICAL("بازچینی لازم") }

sealed class AutoAction {
    /** lower next week's load by one ramp step (LoadCurve history: mark the week low) */
    data class ShrinkLoad(val percent: Int) : AutoAction()
    /** a catch-up block on [day] of [minutes] (store as DayOverride.deltaMinutes, still under the day cap) */
    data class AddCatchUp(val day: Long, val minutes: Int) : AutoAction()
    /** one capacity level down (UserProfile.studyLevel) */
    data class StepLevelDown(val to: StudyLevel) : AutoAction()
    /** move optional work out of the next days */
    object DropOptional : AutoAction()
}

data class BacklogReport(
    val backlogMinutes: Int,
    val backlogLessons: Int,
    val adherenceDay: Double?,
    val adherence3Day: Double?,
    val adherenceWeek: Double?,
    val pauses: Int,
    val pauseMinutes: Int,
    /** average extra minutes per logged block in the last 7 days (+ = runs long) */
    val overrunTrend: Double,
    val level: AlertLevel,
    /** ≤ 2 short Persian alerts: firm, constructive, each with the fix already applied */
    val alerts: List<String>,
    val actions: List<AutoAction>
)

object BacklogMonitor {
    /** thresholds (adherence over the last 7 days, backlog in lessons) */
    data class Thresholds(val mildAdh: Double = 0.8, val seriousAdh: Double = 0.6, val criticalAdh: Double = 0.4,
                          val mildLessons: Int = 1, val seriousLessons: Int = 3, val criticalLessons: Int = 6,
                          val pausesSerious: Int = 5, val overrunMild: Double = 8.0)

    private fun doneMin(l: StudyLog) = if (l.actualMinutes > 0) l.actualMinutes else l.plannedMinutes * l.donePercent / 100

    private fun adh(blocks: List<PlannedBlock>, logs: List<StudyLog>, from: Long, to: Long): Double? {
        val p = blocks.filter { it.epochDay in from..to && !it.optional && it.kind != TaskKind.MICRO }.sumOf { it.minutes }
        if (p <= 0) return null
        return (logs.filter { it.epochDay in from..to && it.kind != TaskKind.MICRO }.sumOf { doneMin(it) }.toDouble() / p).coerceIn(0.0, 1.5)
    }

    fun check(planner: Planner, input: PlanInput, plan: List<PlannedBlock>, logs: List<StudyLog>, today: Long,
              pauses: List<PauseLog> = emptyList(), current: PlanResult? = null, t: Thresholds = Thresholds()): BacklogReport {
        val past = plan.filter { it.epochDay < today && !it.optional && it.kind != TaskKind.MICRO }
        val doneIds = logs.filter { it.status == TaskStatus.DONE || it.status == TaskStatus.TESTED || it.donePercent >= 90 }.map { it.itemId }.toSet()
        val partial = logs.groupBy { it.itemId }.mapValues { e -> e.value.maxOf { it.donePercent } }
        val missed = past.flatMap { it.portions }.filter { it.kind.isMainStudy && it.itemId !in doneIds && (partial[it.itemId] ?: 0) < 50 }
        val shortfall = past.flatMap { it.portions }.filter { it.kind.isMainStudy && it.itemId !in doneIds && (partial[it.itemId] ?: 0) >= 50 }
            .sumOf { p -> (p.minutes * (1 - (partial[p.itemId] ?: 0) / 100.0)).roundToInt() }
        val backlogMin = shortfall + missed.sumOf { p -> (p.minutes * (1 - (partial[p.itemId] ?: 0) / 100.0)).roundToInt() }
        val lessons = missed.filter { it.kind == TaskKind.READ_TEXTBOOK || it.kind == TaskKind.VIDEO }.mapNotNull { p -> p.bookId?.let { "$it:${p.lessonN}" } }.distinct().size
        val aD = adh(plan, logs, today - 1, today - 1)
        val a3 = adh(plan, logs, today - 3, today - 1)
        val aW = adh(plan, logs, today - 7, today - 1)
        val recent = logs.filter { it.epochDay in (today - 7) until today && it.actualMinutes > 0 && it.plannedMinutes > 0 }
        val over = if (recent.isEmpty()) 0.0 else recent.map { (it.actualMinutes - it.plannedMinutes).toDouble() }.average()
        val pz = pauses.filter { it.day in (today - 7)..today }
        val pausesN = pz.size; val pauseMin = pz.sumOf { it.minutes }

        val w = aW ?: 1.0
        val level = when {
            w < t.criticalAdh || lessons >= t.criticalLessons -> AlertLevel.CRITICAL
            w < t.seriousAdh || lessons >= t.seriousLessons || pausesN >= t.pausesSerious -> AlertLevel.SERIOUS
            w < t.mildAdh || lessons >= t.mildLessons || over >= t.overrunMild -> AlertLevel.MILD
            else -> AlertLevel.NONE
        }
        val actions = mutableListOf<AutoAction>()
        val alerts = mutableListOf<String>()
        val catch = DayFlow.catchUpDay(planner, input, today, current)
        val catchName = if (catch == today + 1) "فردا" else Fa.weekday(java.time.LocalDate.ofEpochDay(catch).dayOfWeek)
        val catchMin = min(90, max(25, (backlogMin * 0.5).roundToInt() / 5 * 5))
        when (level) {
            AlertLevel.NONE -> {}
            AlertLevel.MILD -> {
                if (lessons > 0) { actions += AutoAction.AddCatchUp(catch, min(catchMin, 45)); alerts += "${Fa.digits(lessons)} درس مانده؛ $catchName ${Fa.digits(min(catchMin, 45))} دقیقه جبرانی گذاشتم" }
                else if (over >= t.overrunMild) alerts += "جلسه‌ها کمی طول می‌کشد؛ زمان صفحه‌ها را با سرعت خودت تنظیم کردم"
                else alerts += "این هفته ${Fa.percent(w)} انجام شد؛ فردا اولین جلسه را سر وقت شروع کن"
            }
            AlertLevel.SERIOUS -> {
                actions += AutoAction.AddCatchUp(catch, catchMin); actions += AutoAction.DropOptional
                alerts += "${Fa.digits(max(lessons, 1))} درس مانده؛ $catchName ${Fa.digits(catchMin)} دقیقه جبرانی گذاشتم"
                alerts += if (pausesN >= t.pausesSerious) "این هفته ${Fa.digits(pausesN)} بار مکث شد؛ جلسه‌ها را کوتاه‌تر چیدم" else "کارهای اختیاری کنار رفت تا درس‌های اصلی جا شود"
            }
            AlertLevel.CRITICAL -> {
                actions += AutoAction.ShrinkLoad(15); actions += AutoAction.DropOptional
                val lv = LoadCurve.levelOf(input.profile)
                lv.prev()?.let { actions += AutoAction.StepLevelDown(it) }
                actions += AutoAction.AddCatchUp(catch, min(catchMin, 60))
                alerts += "این هفته ${Fa.percent(w)} انجام شد؛ بار هفتهٔ بعد را یک پله سبک کردم"
                alerts += "$catchName ${Fa.digits(min(catchMin, 60))} دقیقه جبرانی؛ از درس‌های پرامتیاز شروع کن"
            }
        }
        return BacklogReport(backlogMin, lessons, aD, a3, aW, pausesN, pauseMin, over, level,
            alerts.map { Tone.shorten(it, 60) }.filter { Tone.isEncouraging(it) }.take(2), actions)
    }

    /** applies the auto-actions to the inputs the app stores (overrides + level) */
    fun applyActions(input: PlanInput, actions: List<AutoAction>): PlanInput {
        var ov = input.overrides
        var prof = input.profile
        var hist = input.loadHistory
        for (a in actions) when (a) {
            is AutoAction.AddCatchUp -> ov = ov + (a.day to (ov[a.day] ?: DayOverride()).let { it.copy(deltaMinutes = it.deltaMinutes + a.minutes) })
            is AutoAction.StepLevelDown -> prof = prof.copy(studyLevel = a.to)
            is AutoAction.ShrinkLoad -> hist = hist + WeekLoad(0.5, 0, 7)
            AutoAction.DropOptional -> {}
        }
        return input.copy(overrides = ov, profile = prof, loadHistory = hist)
    }
}

/* ------------------------------------------------- feedback lines ------------------------------------------------- */

data class FeedbackLine(val id: String, val tier: String, val text: String)

class FeedbackPicker(private val lines: Map<String, List<FeedbackLine>>) {
    companion object {
        fun parse(text: String?): FeedbackPicker {
            val o = text?.let { runCatching { Json.parseToJsonElement(it) as? JsonObject }.getOrNull() }
            val m = listOf("praise", "nudge", "firm").associateWith { tier ->
                (o?.get(tier) as? JsonArray)?.mapNotNull { e -> (e as? JsonObject)?.let { x ->
                    val id = (x["id"] as? JsonPrimitive)?.contentOrNull ?: return@let null
                    val t = (x["text"] as? JsonPrimitive)?.contentOrNull ?: return@let null
                    FeedbackLine(id, tier, t) } }.orEmpty().filter { Tone.isEncouraging(it.text) && !it.text.contains("کافی نیست") }
            }
            return FeedbackPicker(m.mapValues { (k, v) -> v.ifEmpty { DEFAULT.getValue(k) } })
        }
        private val DEFAULT = mapOf(
            "praise" to listOf(FeedbackLine("dp1", "praise", "امروز کارت پیوسته و تمیز بود. فردا همین ریتم را ادامه بده.")),
            "nudge" to listOf(FeedbackLine("dn1", "nudge", "بخشی از کار امروز رفت روزهای بعد. فردا فقط اولین جلسه را سر وقت شروع کن.")),
            "firm" to listOf(FeedbackLine("df1", "firm", "امروز کم پیش رفت. فردا اولین جلسه‌ی ۲۵ دقیقه‌ای را حتماً شروع کن؛ همان شروع کافی است.")))
    }

    fun tierFor(completion: Double): String = when { completion >= 0.8 -> "praise"; completion >= 0.5 -> "nudge"; else -> "firm" }

    /** a line of the tier for [completion] whose id is not in [used]; deterministic by [seed]; cycles only when all were used */
    fun pick(completion: Double, used: Set<String>, seed: Long = 0): FeedbackLine {
        val tier = tierFor(completion)
        val all = lines[tier].orEmpty()
        val fresh = all.filter { it.id !in used }.ifEmpty { all }
        return fresh[Math.floorMod(seed, fresh.size.toLong()).toInt()]
    }

    val size: Int get() = lines.values.sumOf { it.size }
}

/* ------------------------------------------------- reports ------------------------------------------------- */

data class SubjectLine(val subjectId: String, val title: String, val plannedMinutes: Int, val doneMinutes: Int, val tests: Int, val accuracy: Double?)

data class DailyReport(
    val day: Long, val plannedMinutes: Int, val doneMinutes: Int, val completion: Double,
    /** «روز کامل» ≥ 100 %, «روز خوب» ≥ 60 %, «روز حداقل» ≥ floor, else «روز شروع دوباره» (never «خراب») */
    val dayLabel: String,
    val bySubject: List<SubjectLine>, val testsDone: Int, val accuracy: Double?,
    val feedback: FeedbackLine, val lines: List<String>
)

data class WeeklyReport(
    val weekStart: Long, val plannedMinutes: Int, val doneMinutes: Int, val completion: Double, val greenDays: Int,
    val bySubject: List<SubjectLine>, val load: LoadState, val nextWeekMinutes: Int,
    /** ≤ 2 new priorities for next week */
    val priorities: List<String>, val lines: List<String>
)

object Reports {
    private fun doneMin(l: StudyLog) = if (l.actualMinutes > 0) l.actualMinutes else l.plannedMinutes * l.donePercent / 100

    private fun subjects(data: StudyData, bs: List<PlannedBlock>, ls: List<StudyLog>): List<SubjectLine> {
        val ids = (bs.flatMap { b -> b.portions.map { it.subjectId } } + ls.map { it.subjectId }).filter { it != "all" }.distinct()
        return ids.map { sid ->
            val pm = bs.flatMap { it.portions }.filter { it.subjectId == sid }.sumOf { it.minutes }
            val l = ls.filter { it.subjectId == sid }
            val tot = l.sumOf { it.correct + it.wrong + it.blank }
            SubjectLine(sid, Presenter.subjectShort(sid, data), pm, l.sumOf { doneMin(it) }, l.sumOf { it.testsDone }, if (tot > 0) l.sumOf { it.correct }.toDouble() / tot else null)
        }.sortedByDescending { it.plannedMinutes }
    }

    fun daily(data: StudyData, day: Long, blocks: List<PlannedBlock>, logs: List<StudyLog>, picker: FeedbackPicker, usedFeedback: Set<String>, floor: Int = 20): DailyReport {
        val bs = blocks.filter { it.epochDay == day && !it.optional && it.kind != TaskKind.MICRO }
        val ls = logs.filter { it.epochDay == day && it.kind != TaskKind.MICRO }
        val p = bs.sumOf { it.minutes }; val d = ls.sumOf { doneMin(it) }
        val c = if (p > 0) d.toDouble() / p else if (d > 0) 1.0 else 0.0
        val label = when { c >= 0.999 -> "روز کامل"; c >= 0.6 -> "روز خوب"; d >= floor -> "روز حداقل، موفق"; else -> "روز شروع دوباره" }
        val tot = ls.sumOf { it.correct + it.wrong + it.blank }
        val acc = if (tot > 0) ls.sumOf { it.correct }.toDouble() / tot else null
        val fb = picker.pick(c, usedFeedback, day)
        val lines = listOfNotNull(
            "$label · ${Fa.duration(d)} از ${Fa.duration(p)}",
            ls.sumOf { it.testsDone }.takeIf { it > 0 }?.let { "${Fa.digits(it)} تست" + (acc?.let { a -> " · درست ${Fa.percent(a)}" } ?: "") },
            fb.text)
        return DailyReport(day, p, d, c.coerceAtMost(1.5), label, subjects(data, bs, ls), ls.sumOf { it.testsDone }, acc, fb, lines.map { Fa.digits(it) })
    }

    fun weekly(planner: Planner, data: StudyData, input: PlanInput, weekStart: Long, blocks: List<PlannedBlock>, logs: List<StudyLog>,
               prevPriorities: List<String> = emptyList()): WeeklyReport {
        val bs = blocks.filter { it.epochDay in weekStart until weekStart + 7 && !it.optional && it.kind != TaskKind.MICRO }
        val ls = logs.filter { it.epochDay in weekStart until weekStart + 7 && it.kind != TaskKind.MICRO }
        val wl = LoadCurve.weekLoad(blocks, logs, weekStart, weekStart + 6) ?: WeekLoad(0.0, 0, 0)
        val subj = subjects(data, bs, ls)
        val nextIn = input.copy(loadHistory = input.loadHistory + wl)
        val next = Load.week(planner, data, nextIn, weekStart + 7)
        // ≤ 2 new priorities: the two subjects with the largest planned-but-not-done minutes, not already a priority
        val maxNew = data.v5.maxNewPrioritiesPerWeek.coerceIn(1, 2)
        val pri = subj.filter { it.plannedMinutes > 0 }.sortedByDescending { it.plannedMinutes - it.doneMinutes }
            .map { it.subjectId }.filter { it !in prevPriorities }.take(maxNew)
        val lines = listOf(
            "این هفته ${Fa.duration(wl.completion.let { (it * bs.sumOf { b -> b.minutes }).roundToInt() })} · ${Fa.digits(wl.greenDays)} روز سبز",
            next.state.line,
            if (pri.isNotEmpty()) "اولویت هفتهٔ بعد: ${pri.joinToString(" و ") { Presenter.subjectShort(it, data) }}" else "هفتهٔ بعد همان ترتیب آشنا")
        return WeeklyReport(weekStart, bs.sumOf { it.minutes }, ls.sumOf { doneMin(it) }, wl.completion, wl.greenDays, subj, next.state,
            next.totalMinutes, pri, lines.map { Fa.digits(it) })
    }
}

/* ------------------------------------------------- check-ins ------------------------------------------------- */

enum class CheckInKind(val fa: String) {
    HEAVY_SCHOOL("مدرسه سنگین بود"), TIRED("خسته‌ام"), LATE_START("دیر شروع کردم"), SICK("مریضم"), STUCK("گیر کردم")
}

data class CheckInResult(val override: DayOverride, val message: String, val tip: String? = null)

object CheckIns {
    /**
     * One tap, no questions: returns the DayOverride for [day] to store and one positive line.
     * STUCK = «گیر کردم» (a hard lesson): shorter blocks + method tip; the plan keeps the lesson.
     */
    fun apply(planner: Planner, input: PlanInput, day: Long, kind: CheckInKind, nowMinute: Int = 0): CheckInResult {
        val base = input.overrides[day] ?: DayOverride()
        // v8b (audit TIRED double subtract): the override total is a WHOLE-day total; the planner subtracts today's done minutes
        // from it again, so compute it from the day budget before usedToday is taken off
        val info = planner.dayInfo(day, input.copy(usedToday = 0))
        return when (kind) {
            CheckInKind.HEAVY_SCHOOL -> CheckInResult(base.copy(dayType = DayType.HEAVY_WORK, energy = 1),
                "امروز سبک‌تر چیدم؛ درس‌های اصلی سر جایش است", "اول یک مرور ۱۵ دقیقه‌ای، بعد درس اصلی")
            CheckInKind.TIRED -> CheckInResult(base.copy(energy = 1, totalMinutes = max(20, (info.budget * 0.55).roundToInt() / 5 * 5)),
                "امروز نصف کار کافی است؛ همان را با دقت بزن", "۱۰ دقیقه راه رفتن یا چرت کوتاه، بعد جلسه‌ی اول")
            CheckInKind.LATE_START -> CheckInResult(base.copy(endAt = base.endAt), "از الان شروع می‌کنیم؛ برنامهٔ امروز از همین ساعت چیده شد",
                "جلسه‌ی اول را بی‌معطلی شروع کن")
            CheckInKind.SICK -> CheckInResult(base.copy(dayType = DayType.SICK, totalMinutes = 20),
                "استراحت کن؛ امروز فقط ۲۰ دقیقه مرور سبک، اگر حالش بود", "آب و خواب مهم‌تر از درس امروز است")
            CheckInKind.STUCK -> CheckInResult(base.copy(energy = 2), "این درس را کوچک‌تر کردم؛ قدم‌به‌قدم جلو می‌رویم",
                "اول مثال‌های حل‌شدهٔ کتاب، بعد ۳ تست ساده با پاسخ‌نامه")
        }.let { it.copy(message = Fa.digits(it.message), tip = it.tip?.let { t -> Fa.digits(t) }) }
    }
}
