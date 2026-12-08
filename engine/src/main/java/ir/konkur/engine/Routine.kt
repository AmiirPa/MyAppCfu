package ir.konkur.engine

import kotlinx.serialization.Serializable
import java.time.LocalDate
import kotlin.math.max
import kotlin.math.min

/** v3: auto-detected kind of a day (سرباز معلم cycle; other roles use BUSY / OFF / HOLIDAY_FULL). */
@Serializable
enum class DayType(val fa: String, val kindId: String?) {
    TRAVEL_TO_SCHOOL("روز رفتن به مدرسه", "sat_commute_day"),
    SCHOOL("روز مدرسه", "school_stay_day"),
    SCHOOL_THEN_HOME("روز برگشت به خانه", "wed_half_day"),
    HOME("روز خانه", "thu_full_home"),
    HOME_REVIEW("جمعهٔ مرور", "fri_home_review"),
    HOLIDAY_FULL("روز تعطیل کامل", "holiday_full"),
    /* v4 (research v5 extra day types; chosen by check-in or by the student) */
    HEAVY_WORK("روز پرکار مدرسه", "heavy_work_day"),
    STUCK("ماندن در راه", "stuck_in_transit"),
    SICK("روز بیماری", "sick_day"),
    SUMMER_FULL("روز کامل تابستان", "summer_home_full"),
    BUSY("روز کاری", null),
    OFF("روز آزاد", null);

    val isHome: Boolean get() = this == HOME || this == HOME_REVIEW || this == HOLIDAY_FULL || this == OFF || this == SUMMER_FULL || this == SICK
    val isSchool: Boolean get() = this == TRAVEL_TO_SCHOOL || this == SCHOOL || this == SCHOOL_THEN_HOME || this == HEAVY_WORK
}

/** floor = a successful day, target = default, ceiling = the most the day can hold */
@Serializable
enum class BudgetLevel(val fa: String) { FLOOR("کم"), TARGET("معمول"), CEILING("زیاد") }

/** One item of the day's timeline (study windows, teaching, cooking, nap, ride, sleep …). */
data class RoutineItem(val start: Int, val end: Int, val kind: String, val label: String, val deadTime: Boolean = false, val weight: String? = null) {
    val minutes: Int get() = if (end >= start) end - start else end + 24 * 60 - start
}

data class DayRoutine(
    val epochDay: Long,
    val type: DayType,
    /** whole-day timeline, sorted (sleep last) */
    val items: List<RoutineItem>,
    val studyWindows: List<TimeRange>,
    /** dead time (ride wait, morning micro slots): optional micro tasks only */
    val deadWindows: List<RoutineItem>,
    val floor: Int, val target: Int, val ceiling: Int,
    val holiday: String?,
    /** Friday catch-up window (بلوک جبرانی), if any */
    val buffer: TimeRange? = null,
    /** v15.1: a school day held online («مدرسه غیرحضوری»): classes are busy, the freed school hours are normal study windows */
    val online: Boolean = false
)

internal object Routines {
    private val WEEK_KEYS = listOf("sat", "sun", "mon", "tue", "wed", "thu", "fri")

    fun weekIndex(day: Long): Int = Fa.WEEK.indexOf(LocalDate.ofEpochDay(day).dayOfWeek) + 1

    fun isSchoolDay(planner: Planner, day: Long, input: PlanInput): Boolean {
        val p = input.profile
        val ov = input.overrides[day]
        ov?.school?.let { return it }
        if (ov?.dayType != null) return ov.dayType.isSchool
        if (ov?.dayOff == true) return false
        val wd = weekIndex(day)
        if (p.sarbazActive && wd !in p.sarbaz.schoolDays) return false
        if (p.sarbazActive && inSummer(planner, day, p)) return false
        if (!p.sarbazActive && p.dayOf(LocalDate.ofEpochDay(day).dayOfWeek).let { it.isOff || it.busy.isEmpty() }) return false
        if (planner.isHoliday(day) != null) return false
        if (planner.schoolBreakDay(day, input.settings)) return false
        return true
    }

    /** research v5: summer 1406 (تیر–مرداد) a سرباز معلم is off duty by default */
    fun inSummer(planner: Planner, day: Long, p: UserProfile): Boolean {
        val v5 = planner.dataV5
        val mode = p.sarbaz.summerMode ?: v5.summerMode
        if (mode != "off_duty") return false
        val a = JalaliDate.parseOrNull(v5.summerFrom)?.toEpochDay() ?: return false
        val b = JalaliDate.parseOrNull(v5.summerTo)?.toEpochDay() ?: return false
        return day in a..b
    }

    fun dayTypeFor(planner: Planner, day: Long, input: PlanInput): DayType {
        val p = input.profile
        val ov = input.overrides[day]
        ov?.dayType?.let { return it }
        val wd = weekIndex(day)
        val hol = planner.isHoliday(day) != null || planner.schoolBreakDay(day, input.settings)
        if (!p.sarbazActive) {
            val ds = p.dayOf(LocalDate.ofEpochDay(day).dayOfWeek)
            return when {
                ov?.dayOff == true || ov?.school == false -> if (hol || ds.isOff) DayType.HOLIDAY_FULL else DayType.OFF
                hol && wd != 7 -> DayType.HOLIDAY_FULL
                ds.isOff -> DayType.OFF
                else -> DayType.BUSY
            }
        }
        val school = isSchoolDay(planner, day, input)
        if (!school) {
            return when {
                wd == 7 -> DayType.HOME_REVIEW
                inSummer(planner, day, p) && wd != 6 -> DayType.SUMMER_FULL
                hol || ov?.school == false || ov?.dayOff == true -> DayType.HOLIDAY_FULL
                wd == 6 -> DayType.HOME
                else -> DayType.HOLIDAY_FULL
            }
        }
        val prevSchool = isSchoolDay(planner, day - 1, input)
        val nextSchool = isSchoolDay(planner, day + 1, input)
        return when {
            !nextSchool -> DayType.SCHOOL_THEN_HOME
            !prevSchool -> DayType.TRAVEL_TO_SCHOOL
            else -> DayType.SCHOOL
        }
    }

    private fun shiftSlot(s: RoutineSlot, d: Int) = s.copy(start = s.start + d, end = s.end + d)

    fun forDay(planner: Planner, data: StudyData, day: Long, input: PlanInput): DayRoutine {
        val p = input.profile
        val sb = p.sarbaz
        val v4 = data.v4
        val type0 = dayTypeFor(planner, day, input)
        // v8 (audit critical 1): a سرباز معلم day set to OFF / BUSY has no day kind; genericRoutine → Planner.dayInfo →
        // sarbazDayInfo → forDay recursed until StackOverflowError. OFF = a full free day, BUSY = a heavy work day.
        val type = if (p.sarbazActive && type0.kindId == null) (if (type0 == DayType.OFF) DayType.HOLIDAY_FULL else DayType.HEAVY_WORK) else type0
        val hol = planner.isHoliday(day)?.title
        val ov = input.overrides[day]
        if (!p.sarbazActive || type.kindId == null) return genericRoutine(planner, day, input, type, hol)
        val extra = data.v5.extraDayTypes[type.kindId]
        if (extra != null) return extraRoutine(planner, data, day, input, type, extra, hol)
        val tpl = v4.dayKinds[type.kindId] ?: StrategyV4.DEFAULT_DAY_KINDS.getValue(type.kindId)
        val wd = weekIndex(day)
        var slots = tpl.slots
        // teaching hours (editable): move the teaching slot and everything after it
        val teach = slots.firstOrNull { it.kind == "teaching" }
        if (teach != null) {
            val wantEnd = if (type == DayType.SCHOOL_THEN_HOME && wd == 5) sb.wedTeachEnd
                else if (type == DayType.SCHOOL_THEN_HOME) sb.teachEnd else sb.teachEnd
            val d = wantEnd - teach.end
            val d0 = sb.teachStart - teach.start
            val wake = when (type) { DayType.TRAVEL_TO_SCHOOL -> sb.wakeCommute; else -> sb.wakeSchool }
            val tplWake = slots.firstOrNull { it.kind.startsWith("wake") }?.start ?: wake
            val dw = wake - tplWake
            slots = slots.map { s ->
                when {
                    s === teach -> s.copy(start = teach.start + d0, end = wantEnd)
                    s.kind == "sleep" -> s
                    s.start >= teach.end -> shiftSlot(s, d)
                    s.end <= teach.start -> shiftSlot(s, if (s.kind == "commute") 0 else dw)
                    else -> s
                }
            }
            // a school day that ends with travel home but is not Wednesday: teaching till teachEnd, then the ride
            if (type == DayType.SCHOOL_THEN_HOME && wd != 5) Unit
            if (!sb.stayAtSchool) slots = slots.map { if (it.kind == "cook_lunch") it.copy(label = "ناهار") else if (it.kind == "cook_dinner") it.copy(label = "شام") else it }
        } else if (type == DayType.HOME || type == DayType.HOME_REVIEW || type == DayType.HOLIDAY_FULL) {
            val tplWake = slots.firstOrNull { it.kind.startsWith("wake") }?.start
            if (tplWake != null && type != DayType.HOLIDAY_FULL) {
                val dw = (sb.wakeHome - tplWake).coerceIn(-90, 90)
                if (dw != 0) slots = slots.map { if (it.kind == "wake") shiftSlot(it, dw) else it }
            }
        }
        // ride wait is elastic: show the longest wait the student set
        slots = slots.map { s -> if (s.kind == "commute" && s.elastic) s.copy(end = min(s.end, s.start + max(30, sb.rideWaitMax + 30))) else s }
        var items = slots.map { RoutineItem(it.start, it.end, it.kind, it.label, it.deadTime || it.kind == "micro", it.weight) }
            .sortedBy { if (it.kind == "sleep") 48 * 60 else it.start }
        val online = type.isSchool && p.onlineSchool.activeOn(day)
        if (online) items = OnlineSchool.apply(items, p.onlineSchool.classesOn(day))
        items = withTeachingPrep(planner, day, input, items)
        val sleepAt = items.firstOrNull { it.kind == "sleep" }?.start?.takeIf { it > 12 * 60 } ?: (24 * 60)
        var study = items.filter { it.kind == "study" && it.end > it.start }.map { TimeRange(it.start, min(it.end, sleepAt - 15)) }.filter { it.minutes >= 30 }
        val dead = items.filter { (it.deadTime || (it.kind == "study" && it.minutes < 30)) && sb.deadTimeTasks && input.settings.deadTimeTasks }
            .map { if (it.kind == "study") it.copy(kind = "micro", deadTime = true) else it }
        val (floor0, target0, ceil0) = Triple(tpl.floor, tpl.target, tpl.ceiling)
        val target = when (type) {
            DayType.HOLIDAY_FULL -> sb.targetMinutes[type.kindId] ?: sb.holidayTargetMinutes
            else -> sb.targetMinutes[type.kindId] ?: target0
        }
        val ceiling = when (type) {
            DayType.HOLIDAY_FULL -> max(sb.holidayCeilingMinutes, target)
            DayType.HOME, DayType.HOME_REVIEW -> max(max(ceil0, sb.homeCeilingMinutes), target)
            else -> max(ceil0, target)
        }
        // a ceiling day at home uses the long holiday windows (10 h+ with long breaks, meals and a nap)
        if (ov?.budgetLevel == BudgetLevel.CEILING && (type == DayType.HOME || type == DayType.HOME_REVIEW)) {
            val h = v4.dayKinds["holiday_full"] ?: StrategyV4.DEFAULT_DAY_KINDS.getValue("holiday_full")
            study = h.slots.filter { it.kind == "study" }.map { TimeRange(it.start, it.end) }
        }
        val buffer = if (type == DayType.HOME_REVIEW && sb.fridayBuffer) slots.firstOrNull { it.buffer }?.let { TimeRange(it.start, min(it.end, it.start + v4.fridayBufferMinutes)) } else null
        return DayRoutine(day, type, items, study, dead, floor0, target, ceiling, hol, buffer, online = online)
    }

    /** v4: «آماده‌کردن درس فردا» at the start of the last evening study slot when tomorrow is a school day */
    private fun withTeachingPrep(planner: Planner, day: Long, input: PlanInput, items: List<RoutineItem>): List<RoutineItem> {
        val prep = input.profile.sarbaz.teachingPrepMinutes
        if (prep <= 0 || !isSchoolDay(planner, day + 1, input)) return items
        val last = items.filter { it.kind == "study" && it.minutes >= prep + 40 }.maxByOrNull { it.start } ?: return items
        return (items - last + RoutineItem(last.start, last.start + prep, "teach_prep", "آماده‌کردن درس فردا") +
            last.copy(start = last.start + prep)).sortedBy { if (it.kind == "sleep") 48 * 60 else it.start }
    }

    /** research v5 extra day types: heavy work day, stuck on the road, sick, summer full day */
    private fun extraRoutine(planner: Planner, data: StudyData, day: Long, input: PlanInput, type: DayType, ex: ExtraDayType, hol: String?): DayRoutine {
        val v4 = data.v4
        val baseKind = when (type) { DayType.SUMMER_FULL -> "thu_full_home"; DayType.SICK -> "fri_home_review"; else -> "school_stay_day" }
        val tpl = v4.dayKinds[baseKind] ?: StrategyV4.DEFAULT_DAY_KINDS.getValue(baseKind)
        var items = tpl.slots.map { RoutineItem(it.start, it.end, it.kind, it.label, it.deadTime || it.kind == "micro", it.weight) }
        if (type == DayType.HEAVY_WORK) items = items.map { if (it.kind == "teaching") it.copy(label = "مدرسهٔ پرکار") else it }
        if (type == DayType.STUCK) items = items.map { if (it.kind == "study") it.copy(kind = "micro", deadTime = true, label = "کار سبک در راه") else it }
        if (type == DayType.SICK) items = items.map { if (it.kind == "study") it.copy(label = "استراحت و کار خیلی سبک", weight = "light") else it }
        items = items.sortedBy { if (it.kind == "sleep") 48 * 60 else it.start }
        val online = type.isSchool && input.profile.onlineSchool.activeOn(day)
        if (online) items = OnlineSchool.apply(items, input.profile.onlineSchool.classesOn(day))
        val sleepAt = items.firstOrNull { it.kind == "sleep" }?.start?.takeIf { it > 12 * 60 } ?: (24 * 60)
        var study = items.filter { it.kind == "study" }.map { TimeRange(it.start, min(it.end, sleepAt - 15)) }.filter { it.minutes >= 30 }
        if (type == DayType.STUCK) study = items.filter { it.kind == "micro" && it.minutes >= 30 }.map { TimeRange(it.start, it.end) }.takeLast(1)
        if (type == DayType.HEAVY_WORK || type == DayType.SICK) study = study.takeLast(1)
        val dead = items.filter { it.deadTime && input.profile.sarbaz.deadTimeTasks && input.settings.deadTimeTasks }
        return DayRoutine(day, type, items, study, dead, ex.floor, ex.target, max(ex.ceiling, ex.target), hol, online = online)
    }

    private fun genericRoutine(planner: Planner, day: Long, input: PlanInput, type: DayType, hol: String?): DayRoutine {
        val p = input.profile
        val ds = p.dayOf(LocalDate.ofEpochDay(day).dayOfWeek)
        val items = mutableListOf<RoutineItem>()
        items += RoutineItem(p.wakeMinute, p.wakeMinute + 30, "wake", "بیداری و صبحانه")
        val online = type == DayType.BUSY && p.onlineSchool.activeOn(day)
        if (online) p.onlineSchool.classesOn(day).forEach { items += RoutineItem(it.start, it.end, OnlineSchool.KIND, OnlineSchool.label(it)) }
        else if (type == DayType.BUSY) ds.busy.forEach { items += RoutineItem(it.start, it.end, "busy", if (p.role == Role.STUDENT) "مدرسه" else "کلاس یا کار") }
        p.lunch?.let { items += RoutineItem(it.start, it.end, "lunch", "ناهار و استراحت") }
        p.dinner?.let { items += RoutineItem(it.start, it.end, "dinner", "شام") }
        items += RoutineItem(p.sleepMinute, p.wakeMinute, "sleep", "خواب")
        val info = planner.dayInfo(day, input.copy(startMinute = 0, usedToday = 0))
        info.windows.forEach { items += RoutineItem(it.start, it.end, "study", "مطالعه") }
        val target = info.budget
        return DayRoutine(day, type, items.sortedBy { if (it.kind == "sleep") 48 * 60 else it.start }, info.windows, emptyList(),
            (target * 0.4).toInt(), target, (target * 1.3).toInt(), hol, online = online)
    }

    /** day budget for a level */
    fun budgetOf(r: DayRoutine, level: BudgetLevel?): Int = when (level) {
        BudgetLevel.FLOOR -> r.floor; BudgetLevel.CEILING -> r.ceiling; else -> r.target
    }

    @Suppress("unused")
    private fun key(wd: Int) = WEEK_KEYS[wd - 1]
}
