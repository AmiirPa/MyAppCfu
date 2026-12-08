package ir.konkur.planner.notify

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * v7: wake alarm + bedtime notifications — pure scheduling rules (no Android), unit-tested in WakePlanTest.
 * Wake and sleep minutes come from the plan's sleep window of each day (سرباز معلم cycle or the default 07:00 / 23:00).
 */
object WakePlan {
    const val CALM = "calm"
    const val STRONG = "strong"

    data class Settings(
        val wakeOn: Boolean = true,
        val wakeMode: String = CALM,
        val bedOn: Boolean = true,
        val bedMode: String = CALM,
        /** minutes before sleep for «آماده شدن برای خواب» */
        val bedOffset: Int = 30,
        val snoozeMinutes: Int = 5,
    ) {
        /** آرام: up to 2 snoozes; شدید: one snooze at most */
        val maxSnooze get() = if (wakeMode == STRONG) 1 else 2
        /** شدید: the wake alarm rings again every minute until «بیدار شدم» */
        val repeatsUntilDismissed get() = wakeMode == STRONG
        /** seconds the «بیدار شدم» button must be held (شدید) */
        val holdSeconds get() = if (wakeMode == STRONG) 3 else 0
        /** start volume (0..1) and seconds to reach full volume */
        val startVolume get() = if (wakeMode == STRONG) 1f else 0.15f
        val rampSeconds get() = if (wakeMode == STRONG) 0 else 60
        val vibration: LongArray get() = if (wakeMode == STRONG) longArrayOf(0, 900, 300, 900, 300) else longArrayOf(0, 250, 1200)
    }

    enum class Kind { WAKE, BED_PREP, LIGHTS_OUT }
    data class Fire(val kind: Kind, val at: LocalDateTime)

    /**
     * Next fire times after [now]: the next wake alarm, the next bedtime prep (sleep − offset) and, in شدید bedtime mode,
     * the lights-out reminder at sleep time. A sleep minute after midnight (e.g. 00:30) belongs to the night of that date.
     */
    fun next(now: LocalDateTime, s: Settings, wakeOf: (LocalDate) -> Int, sleepOf: (LocalDate) -> Int): List<Fire> {
        val out = mutableListOf<Fire>()
        fun at(d: LocalDate, minute: Int): LocalDateTime =
            if (minute >= 24 * 60) d.plusDays(1).atTime(LocalTime.of((minute - 1440) / 60, minute % 60)) else d.atTime(LocalTime.of(minute / 60, minute % 60))
        if (s.wakeOn) {
            val d = (0L..2L).map { now.toLocalDate().plusDays(it) }.map { at(it, wakeOf(it).coerceIn(0, 1439)) }.first { it.isAfter(now) }
            out += Fire(Kind.WAKE, d)
        }
        if (s.bedOn) {
            // sleep minutes before 04:00 are written as the next day's early hours of the same night
            fun sleepAt(d: LocalDate): LocalDateTime { val m = sleepOf(d); return at(d, if (m < 4 * 60) m + 1440 else m) }
            val days = (-1L..2L).map { now.toLocalDate().plusDays(it) }
            days.map { sleepAt(it).minusMinutes(s.bedOffset.toLong()) }.firstOrNull { it.isAfter(now) }?.let { out += Fire(Kind.BED_PREP, it) }
            if (s.bedMode == STRONG) days.map { sleepAt(it) }.firstOrNull { it.isAfter(now) }?.let { out += Fire(Kind.LIGHTS_OUT, it) }
        }
        return out.sortedBy { it.at }
    }

    /** snooze allowed after [used] snoozes? */
    fun canSnooze(s: Settings, used: Int) = used < s.maxSnooze

    // ---- short kind lines, no parentheses; picked without repeating until the pool is used up ----
    val wakeLines = listOf(
        "صبح بخیر؛ امروز یه قدم دیگه جلو می‌ری",
        "صبح بخیر؛ یه لیوان آب و آماده‌ی شروع",
        "روز تازه، فرصت تازه",
        "صبح بخیر؛ اولین جلسه کوتاهه، راحت شروع کن",
        "بلند شو، امروز مال توئه",
        "صبح بخیر؛ پنجره رو باز کن و نفس عمیق بکش",
        "یه روز خوب منتظرته",
        "صبح بخیر؛ همین که بیدار شدی یعنی شروع کردی",
        "آروم بیدار شو؛ برنامه‌ی امروز آماده است",
        "صبح بخیر؛ قدم به قدم، مثل همیشه")
    val bedPrepLines = listOf(
        "کم‌کم صفحه رو خاموش کن",
        "وقت جمع کردن کتاب‌هاست",
        "کتاب‌ها رو برای فردا آماده بذار",
        "یه مرور کوتاه ذهنی و آماده‌ی خواب",
        "خواب خوب یعنی فردای بهتر",
        "گوشی رو کنار بذار؛ فردا روز خوبیه")
    val lightsOutLines = listOf(
        "وقت خوابه؛ چراغ رو خاموش کن",
        "الان بخوابی، صبح سرحال بیدار می‌شی",
        "خواب کافی بخشی از درس خوندنه",
        "شب بخیر؛ فردا با انرژی شروع می‌کنی")

    /** index of the next line given the already used indexes (no repeat until all were used) */
    fun pick(poolSize: Int, used: Set<Int>, rnd: (Int) -> Int): Pair<Int, Set<Int>> {
        val u = if (used.size >= poolSize) emptySet() else used
        val free = (0 until poolSize).filter { it !in u }
        val i = free[rnd(free.size)]
        return i to (u + i)
    }
}
