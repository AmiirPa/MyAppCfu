package ir.konkur.engine

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * v5: progressive daily load («شروع کم، رشد آرام»).
 *
 * Source of the numbers, in order: data/rampup.json (audit v1 table: minutes per DayType for each ramp week of each
 * capacity level), then data/levels.json / built-in [LevelRules] (start minutes × growth^step).
 * Rules (rampup.json increase_rule / step_down_rule): the next table week only after a green week (≥ 80 % completion
 * on ≥ 5 of 7 days); 60–80 % holds the week; < 60 % steps one week down (never below week 1). After the last table week
 * +5 % per two green weeks up to the level caps (school ≤ 180′ for the weakest levels). The day type's own budget
 * (strategy_v4/v5 routine target) is never exceeded. Weeks are counted from the plan start day (7-day chunks);
 * future weeks are projected as green weeks.
 */
@Serializable
data class WeekLoad(
    /** done ÷ planned minutes of the week (MICRO not counted) */
    val completion: Double,
    /** days of the week with completion ≥ 80 % */
    val greenDays: Int = if (completion >= 0.8) 7 else 0,
    /** days with study logged */
    val days: Int = 7
) {
    val green: Boolean get() = completion >= 0.8 && greenDays >= 5
    val low: Boolean get() = completion < 0.6
}

data class LoadState(
    /** 0-based week since the plan start */
    val week: Int,
    val level: StudyLevel,
    /** ramp step (0 = week-1 numbers of the level) */
    val step: Int,
    /** extra growth after the last table week (1.0 inside the table) */
    val factor: Double,
    /** short blocks (first weeks of the level) */
    val shortBlocks: Boolean,
    val moves: List<Pair<Int, StudyLevel>> = emptyList(),
    /** one short positive Persian line about this week's load */
    val line: String = "",
    /** rampup.json week row in use (null = levels rule) */
    val ramp: RampWeek? = null
)

data class DayBudget(val epochDay: Long, val kind: DayKind?, val minutes: Int, val capMinutes: Int, val dayType: DayType)

/** the current week's budget (what the app shows: «این هفته ۷ ساعت») */
data class WeekBudget(val state: LoadState, val weekStart: Long, val days: List<DayBudget>) {
    val totalMinutes: Int get() = days.sumOf { it.minutes }
    val capTotal: Int get() = days.sumOf { it.capMinutes }
    val line: String get() = "این هفته ${Fa.duration(totalMinutes)} · ${state.level.fa}"
}

/** one row of rampup.json */
data class RampWeek(
    val week: Int, val minutes: Map<String, Int>, val block: Int, val brk: Int, val longAfter: Int, val longBreak: Int,
    val maxSubjects: Int, val maxSameSubject: Int, val videoMax: Int, val floor: Int, val consolidation: Boolean
) { val total: Int get() = minutes.values.sum() }

class RampTables(val levels: Map<String, List<RampWeek>> = emptyMap(), val caps: Map<String, Map<String, Int>> = emptyMap(),
                 val maxWeeklyIncrease: Double = 0.2, val loaded: Boolean = false) {
    companion object {
        /** StudyLevel → rampup.json capacity level (judgment call: شدیداً ضعیف = «از صفر، ظرفیت ۱ ساعت») */
        fun keyOf(l: StudyLevel): String = when (l) {
            StudyLevel.BELOW_ZERO, StudyLevel.VERY_WEAK -> "ZERO_LOW_STAMINA"
            StudyLevel.WEAK -> "VERY_WEAK"
            StudyLevel.MEDIUM -> "WEAK"
            StudyLevel.GOOD -> "MEDIUM"
            StudyLevel.EXCELLENT -> "GOOD"
        }

        private fun JsonElement?.int(): Int? = (this as? JsonPrimitive)?.let { it.intOrNull ?: it.doubleOrNull?.roundToInt() }

        fun parse(text: String?): RampTables {
            if (text.isNullOrBlank()) return RampTables()
            val o = runCatching { Json.parseToJsonElement(text) as? JsonObject }.getOrNull() ?: return RampTables()
            val lv = o["levels"] as? JsonObject ?: return RampTables()
            val out = LinkedHashMap<String, List<RampWeek>>()
            for ((k, v) in lv) {
                val ws = ((v as? JsonObject)?.get("weeks") as? JsonArray) ?: continue
                out[k] = ws.mapNotNull { e -> val w = e as? JsonObject ?: return@mapNotNull null
                    val m = (w["minutes"] as? JsonObject)?.entries?.mapNotNull { (dk, dv) -> dv.int()?.let { dk to it } }?.toMap() ?: return@mapNotNull null
                    RampWeek(w["week"].int() ?: 0, m, w["block_minutes"].int() ?: 25, w["break_minutes"].int() ?: 10,
                        w["long_break_after_blocks"].int() ?: 3, w["long_break_minutes"].int() ?: 20, w["max_subjects_per_day"].int() ?: 3,
                        w["max_blocks_same_subject_per_day"].int() ?: 2, w["video_footage_per_block_max"].int() ?: 20,
                        w["floor_minutes"].int() ?: 20, (w["consolidation_week"] as? JsonPrimitive)?.booleanOrNull ?: false)
                }.sortedBy { it.week }
            }
            val caps = ((o["after_last_week"] as? JsonObject)?.get("caps_by_level") as? JsonObject)?.entries?.associate { (k, v) ->
                k to ((v as? JsonObject)?.entries?.mapNotNull { (a, b) -> b.int()?.let { a to it } }?.toMap() ?: emptyMap()) } ?: emptyMap()
            val inc = ((o["increase_rule"] as? JsonObject)?.get("max_weekly_increase_pct")).int()?.let { it / 100.0 } ?: 0.2
            return RampTables(out, caps, inc, out.isNotEmpty())
        }
    }

    fun weeks(l: StudyLevel): List<RampWeek>? = levels[keyOf(l)]?.takeIf { it.isNotEmpty() }
}

class LoadCurve(private val rules: LevelRules, private val ramp: RampTables = RampTables()) {

    fun rule(l: StudyLevel) = rules.of(l)

    companion object {
        /** Saturday on/before [day] (Iranian week) */
        fun weekStartOf(day: Long): Long {
            val dow = java.time.LocalDate.ofEpochDay(day).dayOfWeek.value // Mon=1 … Sun=7, Sat=6
            val back = (dow - 6 + 7) % 7
            return day - back
        }

        fun kindOf(t: DayType): DayKind? = when (t) {
            DayType.SICK -> null
            DayType.HOLIDAY_FULL, DayType.SUMMER_FULL -> DayKind.HOLIDAY
            DayType.HOME, DayType.HOME_REVIEW, DayType.OFF -> DayKind.HOME
            else -> DayKind.SCHOOL
        }

        fun levelOf(profile: UserProfile): StudyLevel = profile.studyLevel
            ?: StudyLevel.fromSubjects(profile.levels.filterKeys { it in setOf("math", "arabic", "literature", "history", "geography", "sociology", "philosophy_logic", "economy", "psychology") }.values)

        /** rampup.json level_selection: capacity level from the median real minutes of the last 3–7 days */
        fun levelFromMedianMinutes(median: Int): StudyLevel = when {
            median <= 75 -> StudyLevel.VERY_WEAK
            median <= 120 -> StudyLevel.WEAK
            median <= 180 -> StudyLevel.MEDIUM
            median <= 240 -> StudyLevel.GOOD
            else -> StudyLevel.EXCELLENT
        }

        private fun doneMinutes(l: StudyLog) = if (l.actualMinutes > 0) l.actualMinutes else l.plannedMinutes * l.donePercent / 100

        /** one week of logs → [WeekLoad] */
        fun weekLoad(blocks: List<PlannedBlock>, logs: List<StudyLog>, from: Long, toIncl: Long): WeekLoad? {
            val pl = blocks.filter { it.epochDay in from..toIncl && !it.optional && it.kind != TaskKind.MICRO }
            if (pl.isEmpty()) return null
            val byDay = pl.groupBy { it.epochDay }
            val done = logs.filter { it.epochDay in from..toIncl && it.kind != TaskKind.MICRO }.groupBy { it.epochDay }
            var green = 0; var p = 0; var d = 0
            for ((day, bs) in byDay) {
                val pm = bs.sumOf { it.minutes }; val dm = done[day].orEmpty().sumOf { doneMinutes(it) }
                p += pm; d += dm
                if (pm > 0 && dm >= pm * 0.8) green++
            }
            return WeekLoad((d.toDouble() / p.coerceAtLeast(1)).coerceIn(0.0, 1.5), green, byDay.size)
        }

        /** weekly history from the plan start up to (not incl.) the current week */
        fun history(blocks: List<PlannedBlock>, logs: List<StudyLog>, planStart: Long, today: Long): List<WeekLoad> {
            val out = mutableListOf<WeekLoad>()
            var w = planStart
            while (w + 7 <= today) { out += weekLoad(blocks, logs, w, w + 6) ?: WeekLoad(0.0, 0, 0); w += 7 }
            return out
        }
    }

    fun weekIndex(day: Long, planStart: Long): Int = ((day - planStart) / 7).toInt().coerceAtLeast(0)

    /** state at [week]; weeks without history are projected as green */
    fun state(start: StudyLevel, history: List<WeekLoad>, week: Int): LoadState {
        var level = start
        var step = 0
        var extra = 0
        var greenRun = 0
        val moves = mutableListOf<Pair<Int, StudyLevel>>()
        for (w in 0 until week) {
            val h = history.getOrNull(w) ?: WeekLoad(0.9, 7, 7)
            val table = ramp.weeks(level)
            val last = (table?.size ?: 12) - 1
            when {
                h.green -> {
                    greenRun++
                    if (step < last) step++ else if (greenRun % 2 == 0) extra++
                    // promotion: at the top of the table after two green weeks → next level at the same weekly load
                    val nx = level.next()
                    if (step >= last && greenRun >= 2 && nx != null && ramp.weeks(nx) != null) {
                        val cur = curTotal(level, step, extra)
                        val nt = ramp.weeks(nx)!!
                        val ns = nt.indexOfFirst { it.total >= cur }.takeIf { it >= 0 } ?: 0
                        if (nt[ns].total <= cur * 1.2) { level = nx; step = ns; extra = 0; greenRun = 0; moves += w + 1 to nx }
                    }
                }
                h.low -> { greenRun = 0; if (extra > 0) extra-- else if (step > 0) step-- }
                else -> greenRun = 0 // hold
            }
        }
        val table = ramp.weeks(level)
        val row = table?.get(step.coerceIn(0, table.size - 1))
        val factor = 1.05.pow(extra)
        val short = row?.let { it.block <= 35 } ?: (week < rule(start).shortWeeks && level.ordinal <= start.ordinal)
        val prev = history.getOrNull(week - 1)
        val line = when {
            week == 0 -> "هفتهٔ اول: کم و پیوسته؛ همین شروع یعنی موفقیت"
            moves.lastOrNull()?.first == week -> "سطح بالاتر رفت: ${level.fa}؛ با همین آرامش ادامه بده"
            prev?.green == true -> "هفتهٔ قبل عالی بود؛ این هفته کمی بیشتر"
            prev?.low == true -> "این هفته ریتم را محکم می‌کنیم؛ بقیه خودکار سر جایش است"
            else -> "این هفته همان مقدار آشنا؛ پیوستگی مهم‌تر از زیاد بودن است"
        }
        return LoadState(week, level, step, factor, short, moves, line, row)
    }

    private fun curTotal(l: StudyLevel, step: Int, extra: Int): Int {
        val t = ramp.weeks(l) ?: return 0
        return (t[step.coerceIn(0, t.size - 1)].total * 1.05.pow(extra)).roundToInt()
    }

    private fun rampKey(t: DayType): String? = when (t) {
        DayType.SICK -> null
        DayType.SUMMER_FULL -> "HOLIDAY_FULL"
        DayType.HEAVY_WORK -> "SCHOOL"
        DayType.STUCK -> "TRAVEL_TO_SCHOOL"
        // v13.1 (the user: «هیچ روز استراحتی ندارم»): the ramp table's OFF column is 0 (a weekly rest day); a free day is a home
        // study day — rest exists only as breaks and sleep inside the day
        DayType.OFF -> "HOME"
        else -> t.name
    }

    /** minutes for one day, never above the day type's own budget [cap] */
    fun minutes(state: LoadState, type: DayType, cap: Int): Int {
        val kind = kindOf(type) ?: return cap
        val row = state.ramp
        val base: Double = if (row != null) {
            val k = rampKey(type)
            (row.minutes[k] ?: row.minutes[if (kind == DayKind.SCHOOL) "SCHOOL" else if (kind == DayKind.HOLIDAY) "HOLIDAY_FULL" else "HOME"] ?: return cap).toDouble()
        } else rule(state.level).start(kind) * (1 + rule(state.level).growth).pow(state.step)
        var m = base * state.factor
        // level caps after the table (rampup.json after_last_week.caps_by_level)
        ramp.caps[RampTables.keyOf(state.level)]?.let { c ->
            val capK = if (kind == DayKind.SCHOOL) c["SCHOOL"] else c["HOME"]
            if (capK != null) m = min(m, capK.toDouble())
        }
        // audit 2: even at the plateau Saturday ≤ 90′ and Wednesday ≤ 120′ for a سرباز معلم
        if (row != null) when (type) { DayType.TRAVEL_TO_SCHOOL, DayType.STUCK -> m = min(m, 90.0); DayType.SCHOOL_THEN_HOME -> m = min(m, 120.0); else -> {} }
        return min(cap, ((m / 5).roundToInt() * 5)).coerceAtLeast(0)
    }
}

/** v5 planner helpers (budget cap, current week budget, block shape) */
/** v9: weeks the gentle start takes to reach the student's own daily hours */
const val USER_RAMP_WEEKS = 4

object Load {
    fun planStart(input: PlanInput): Long = input.planStartDay ?: input.startDay

    fun active(input: PlanInput): Boolean = input.settings.rampUp

    fun curve(data: StudyData) = LoadCurve(data.levels, data.ramp)

    fun state(data: StudyData, input: PlanInput, day: Long): LoadState {
        val lc = curve(data)
        return lc.state(LoadCurve.levelOf(input.profile), input.loadHistory, lc.weekIndex(day, planStart(input)))
    }

    /** the ramp cap for [day] given the day type's own budget */
    fun cap(data: StudyData, input: PlanInput, day: Long, type: DayType, budget: Int): Int {
        if (!active(input)) return budget
        val ov = input.overrides[day]
        // an explicit «امروز X دقیقه دارم» from the student wins
        if (ov?.totalMinutes != null) return budget
        val st = state(data, input, day)
        var m = curve(data).minutes(st, type, budget)
        // v9: the student's own hours — the ramp still starts gently, then rises linearly to those hours by week
        // USER_RAMP_WEEKS (never below the ramp table's own minutes, never above the hours)
        if (input.settings.dailyMinutes != null) {
            val f = ((st.week + 1).toDouble() / USER_RAMP_WEEKS).coerceAtMost(1.0)
            m = max(m, (budget * f).roundToInt())
        }
        // a «زیاد» check-in / energy 3: up to 1.5 × the ramp day (rampup.json ceiling_rule), still under the day cap
        val boost = if (ov?.budgetLevel == BudgetLevel.CEILING || ov?.energy == 3) 1.5 else 1.0
        return min(budget, (m * boost * input.settings.loadScale.coerceIn(0.5, 2.0)).roundToInt())
    }

    /** a successful minimum day in the ramp (rampup floor_minutes, 20′ for the weakest level) */
    fun floor(data: StudyData, input: PlanInput, day: Long): Int? =
        if (!active(input)) null else state(data, input, day).ramp?.floor ?: 20

    /** the current week's budget: one row per day with the curve minutes and the day type cap */
    fun week(planner: Planner, data: StudyData, input: PlanInput, anyDay: Long = input.startDay): WeekBudget {
        val ps = planStart(input)
        val ws = ps + ((anyDay - ps).coerceAtLeast(0) / 7) * 7
        val st = state(data, input, anyDay)
        val noRamp = input.copy(settings = input.settings.copy(rampUp = false))
        val days = (0 until 7).map { i ->
            val d = ws + i
            val t = planner.dayTypeFor(d, input)
            val capB = planner.dayInfo(d, noRamp.copy(startDay = minOf(d, input.startDay), startMinute = 0, usedToday = 0)).budget
            DayBudget(d, LoadCurve.kindOf(t), curve(data).minutes(st, t, capB), capB, t)
        }
        return WeekBudget(st, ws, days)
    }

    /** block length bounds for [day]: the ramp week's block (±5), else the level rule; null = standard table */
    fun blockBounds(data: StudyData, input: PlanInput, day: Long): IntRange? {
        if (!active(input)) return null
        val st = state(data, input, day)
        st.ramp?.let { return (it.block - 10).coerceAtLeast(15)..it.block + 5 }
        val r = data.levels.of(st.level)
        return if (st.shortBlocks) r.shortBlockMin..r.shortBlockMax else r.blockMin..r.blockMax
    }

    /** ramp row of the day (subjects per day, same-subject blocks, video footage …) */
    fun row(data: StudyData, input: PlanInput, day: Long): RampWeek? = if (!active(input)) null else state(data, input, day).ramp

    /** lesson tests: full size from the level's testsFromWeek, else a small set */
    fun testsScale(data: StudyData, input: PlanInput, day: Long): Double {
        if (!active(input)) return 1.0
        val st = state(data, input, day)
        val r = data.levels.of(st.level)
        return if (st.week + 1 < r.testsFromWeek) 0.4 else 1.0
    }

    /** 1-based ramp week (for «from week N» rules) */
    fun weekNo(data: StudyData, input: PlanInput, day: Long): Int = curve(data).weekIndex(day, planStart(input)) + 1
}
