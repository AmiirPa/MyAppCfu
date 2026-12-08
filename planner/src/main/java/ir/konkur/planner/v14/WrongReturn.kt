package ir.konkur.planner.v14

/**
 * v14 دفتر غلط‌ها: a wrong question comes back 1, 3, 7 and 21 days after it was saved (gaps counted from the day it was
 * saved: day+1, +3, +7, +21; a late review never schedules the next return before tomorrow). «بلد بودم» moves it to the next return; «باز هم غلط» starts it again from +1 day.
 * After the 21-day return was answered right it is offered as «مسلط شدم» (the student marks it; never automatic).
 * Pure Kotlin; WrongReturnTest checks the schedule.
 */
object WrongReturn {
    val OFFSETS = intArrayOf(1, 3, 7, 21)
    const val REASON_CONCEPT = "concept"; const val REASON_CARELESS = "careless"; const val REASON_TIME = "time"; const val REASON_UNKNOWN = "unknown"
    val REASONS = listOf(REASON_CONCEPT to "مفهومی", REASON_CARELESS to "بی‌دقتی", REASON_TIME to "کمبود وقت", REASON_UNKNOWN to "نمی‌دانم")
    fun reasonFa(k: String?) = REASONS.firstOrNull { it.first == k }?.second ?: "نمی‌دانم"

    /** stage = how many returns were answered right (0..4); nextDue = the epoch day it shows again (null = all 4 done) */
    data class State(val baseDay: Long, val stage: Int, val nextDue: Long?)

    fun create(day: Long) = State(day, 0, day + OFFSETS[0])

    /** a review on [day]; [right] = «بلد بودم» */
    fun review(s: State, day: Long, right: Boolean): State =
        if (!right) State(day, 0, day + OFFSETS[0])
        else {
            val st = s.stage + 1
            if (st >= OFFSETS.size) State(s.baseDay, OFFSETS.size, null) else State(s.baseDay, st, maxOf(s.baseDay + OFFSETS[st], day + 1))
        }

    fun isDue(s: State, today: Long, mastered: Boolean) = !mastered && s.nextDue != null && s.nextDue <= today
    /** all four returns answered right → the app suggests «مسلط شدم» */
    fun readyToMaster(s: State) = s.stage >= OFFSETS.size

    /** the planned return days of a fresh item (for the info line «برمی‌گردد: …») */
    fun plan(day: Long): List<Long> = OFFSETS.map { day + it }
}
