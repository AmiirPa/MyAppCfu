package ir.konkur.planner.data

import java.time.DayOfWeek
import java.time.LocalDate

/**
 * integration (MyAppCfu): the first day of the week in every planner grid (week table, month calendars, date picker, weekly
 * stats, the calendar widget) is the host app's «شروع هفته» setting, not a fixed شنبه. Display only: the planner's stored
 * data (study days 1..7 of the schedule, soldier days, alarms) keeps its own Saturday-based numbering ([ir.konkur.engine.Fa.WEEK]).
 *
 * [setting] uses the host's values: 0 = شنبه (default), 1 = یکشنبه, 2 = دوشنبه.
 */
object WeekStart {
    @Volatile @JvmStatic var setting: Int = 0

    fun first(setting: Int = this.setting): DayOfWeek = when (setting) {
        1 -> DayOfWeek.SUNDAY
        2 -> DayOfWeek.MONDAY
        else -> DayOfWeek.SATURDAY
    }

    /** the seven weekdays in display order, the first one first */
    fun order(setting: Int = this.setting): List<DayOfWeek> {
        val f = first(setting)
        return (0L..6L).map { f.plus(it) }
    }

    /** 0..6: the column of [day] in a week that starts on [first] */
    fun indexOf(day: DayOfWeek, setting: Int = this.setting): Int = Math.floorMod(day.value - first(setting).value, 7)

    /** the epoch day of the first day of the week [epochDay] belongs to */
    fun startOf(epochDay: Long, setting: Int = this.setting): Long =
        epochDay - indexOf(LocalDate.ofEpochDay(epochDay).dayOfWeek, setting)

    /** the epoch day of a first-day-of-the-week (epoch day 2 = Saturday 1970-01-03, 3 = Sunday, 4 = Monday) */
    fun anchor(setting: Int = this.setting): Long = Math.floorMod(startOf(9L, setting), 7L)

    /** blank cells before day 1 of a month grid whose first day is [firstOfMonth] */
    fun monthOffset(firstOfMonth: Long, setting: Int = this.setting): Int = indexOf(LocalDate.ofEpochDay(firstOfMonth).dayOfWeek, setting)
}
