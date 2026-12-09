package ir.konkur.planner.data

import ir.konkur.engine.*

/** Turns the سرباز معلم weekly cycle into the engine's weekly template (busy hours + study windows per weekday). */
object Soldier {
    data class DayPlan(val kind: String, val wake: Int, val sleep: Int, val busy: List<TimeRange>, val windows: List<TimeRange>,
                       val meals: List<Pair<String, TimeRange>>, val studyCap: Int, val note: String)

    private fun r(a: Int, b: Int) = TimeRange(a.coerceIn(0, 1439), b.coerceIn(0, 1439))

    fun day(s: SoldierSettings, idx: Int): DayPlan {
        val school = idx in s.schoolDays
        val first = school && (idx - 1 !in s.schoolDays || idx == s.schoolDays.minOrNull())
        val last = school && idx == s.schoolDays.maxOrNull()
        if (!school) {
            val wake = s.wakeHome; val sleep = s.sleepHome
            val wins = listOf(r(wake + 60, 12 * 60 + 30), r(14 * 60 + 30, 19 * 60 + 30), r(20 * 60 + 30, sleep - 15))
            return DayPlan("home", wake, sleep, emptyList(), wins,
                listOf("صبحانه" to r(wake + 15, wake + 45), "ناهار و استراحت" to r(12 * 60 + 30, 14 * 60 + 30), "شام" to r(19 * 60 + 30, 20 * 60 + 30)),
                s.homeDayStudy, "خانه — روز کامل مطالعه")
        }
        val travelIn = first || !s.staysAtSchool
        val wake = if (travelIn) s.leaveHome - 30 else s.wakeSchool
        val sleep = if (last || !s.staysAtSchool) s.sleepHome else s.sleepSchool
        val classEnd = if (last) s.lastDayEnd else s.classEnd
        val busy = mutableListOf<TimeRange>()
        val meals = mutableListOf<Pair<String, TimeRange>>()
        val wins = mutableListOf<TimeRange>()
        if (travelIn) busy += r(s.leaveHome, s.classStart)                         // ride waiting + commute
        else if (s.morningReview > 0) {
            val st = wake + s.breakfastMinutes + 10
            if (st + s.morningReview <= s.classStart - 10) wins += r(st, st + s.morningReview)
            meals += "صبحانه" to r(wake + 5, wake + 5 + s.breakfastMinutes)
        }
        busy += r(s.classStart, classEnd)
        var t = classEnd
        if (last || !s.staysAtSchool) {
            // back home: waiting + commute, then lunch and rest at home
            busy += r(t, t + s.waitMinutes + s.commuteMinutes); t += s.waitMinutes + s.commuteMinutes
            meals += "ناهار در خانه" to r(t, t + 40); t += 40
        } else {
            meals += "پختن و خوردن ناهار" to r(t, t + s.lunchCookMinutes + s.lunchEatMinutes); t += s.lunchCookMinutes + s.lunchEatMinutes
        }
        if (s.napMinutes > 0) { meals += "چرت کوتاه" to r(t, t + s.napMinutes); t += s.napMinutes }
        t += 15
        val dinnerLen = (if (s.staysAtSchool && !last) s.dinnerCookMinutes else 0) + 30
        if (t < s.dinnerStart - 40) wins += r(t, s.dinnerStart)
        meals += (if (s.staysAtSchool && !last) "پختن و خوردن شام" else "شام") to r(s.dinnerStart, s.dinnerStart + dinnerLen)
        val after = s.dinnerStart + dinnerLen + 10
        if (after < sleep - 40) wins += r(after, sleep - 15)
        val note = when {
            last -> "چهارشنبه: مدرسه تا ${Fa.clockIso(s.lastDayEnd)}، بعد برگشت به خانه"
            travelIn -> "رفتن به مدرسه (حرکت ${Fa.clockIso(s.leaveHome)})"
            else -> "روز مدرسه — آشپزی با خودت"
        }
        return DayPlan(if (last) "last" else if (travelIn) "travel" else "school", wake, sleep, busy, wins, meals, s.schoolDayStudy, note)
    }

    /** Applies the cycle to the profile (keeps everything else the user set). */
    fun apply(p: UserProfile, s: SoldierSettings): UserProfile {
        if (!s.enabled) return p
        val week = (1..7).map { i ->
            val d = day(s, i)
            val cap = d.windows.sumOf { it.minutes }.let { (it * 0.85).toInt() }.coerceAtMost(d.studyCap).coerceAtLeast(45)
            DaySchedule(i, d.busy, isOff = d.kind == "home", studyMinutes = cap, windows = d.windows)
        }
        val classEnd = s.classEnd
        return p.copy(role = Role.SOLDIER_TEACHER, preset = Preset.SOLDIER_TEACHER, week = week,
            wakeMinute = s.wakeSchool, sleepMinute = s.sleepSchool,
            lunch = TimeRange(classEnd, classEnd + s.lunchCookMinutes + s.lunchEatMinutes),
            dinner = TimeRange(s.dinnerStart, s.dinnerStart + s.dinnerCookMinutes + 30),
            holidayStudyMinutes = s.homeDayStudy,
            // v8b (audit high 1): the engine reads profile.sarbaz — carry the user's own settings into it (was always the defaults)
            sarbaz = p.sarbaz.copy(enabled = s.enabled, teachStart = s.classStart, teachEnd = s.classEnd, wedTeachEnd = s.lastDayEnd,
                schoolDays = s.schoolDays.sorted(), wakeSchool = s.wakeSchool, wakeHome = s.wakeHome,
                wakeCommute = (s.leaveHome - 30).coerceAtLeast(0), rideWaitMax = s.waitMinutes, stayAtSchool = s.staysAtSchool,
                lunchMinutes = s.lunchCookMinutes + s.lunchEatMinutes, napMinutes = s.napMinutes))
    }

    /** Morning reminder time for a day: 15 min after waking (travel days are earlier automatically). */
    fun morningMinute(s: SoldierSettings, idx: Int): Int = day(s, idx).wake + 15
}
