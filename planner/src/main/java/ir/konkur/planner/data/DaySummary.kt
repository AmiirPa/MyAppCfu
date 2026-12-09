package ir.konkur.planner.data

/**
 * v13 (the user 2026-12-06 22:09: «کارهای امروز تمام شد — آفرین! استراحت کن» although he studied NOTHING): the day's state
 * comes from what was COMPLETED against what was PLANNED, never from «no session left» (sessions whose time passed, or that
 * were auto-marked «نخواندم», also leave nothing ahead). One pure model for the Today card, «پیام امروز», the widgets and
 * the notifications — unit-tested on the JVM (V13DaySummaryTest).
 */
object DaySummary {
    // the BlockStatus values (Db.kt), repeated so this file stays pure (JVM tests compile it without Room)
    private const val DONE = "DONE"; private const val PARTIAL = "PARTIAL"; private const val MISSED = "MISSED"; private const val PENDING = "PENDING"
    enum class State {
        /** nothing planned today */
        NO_PLAN,
        /** a session is running or still ahead */
        IN_PROGRESS,
        /** sessions whose time passed are not logged yet (the one-tap log card) */
        UNLOGGED,
        /** every planned session completed → praise */
        ALL_DONE,
        /** day over, some sessions done / partial → «X از Y جلسه انجام شد», neutral */
        DAY_OVER_SOME,
        /** day over, none done → no praise, a kind next action */
        DAY_OVER_NONE
    }

    /** one session of the day: [status] = BlockStatus.*, [optional] sessions (light extras) do not count as planned */
    data class Session(val start: Int, val end: Int, val status: String, val started: Boolean = false, val minutes: Int = end - start,
                       val donePct: Int = if (status == DONE) 100 else 0, val optional: Boolean = false)

    data class Counts(val planned: Int, val done: Int, val partial: Int, val missed: Int, val ahead: Int, val unlogged: Int,
                      val plannedMin: Int, val doneMin: Int)

    fun counts(sessions: List<Session>, nowMin: Int): Counts {
        val s = sessions.filter { !it.optional }
        return Counts(
            planned = s.size,
            done = s.count { it.status == DONE },
            partial = s.count { it.status == PARTIAL },
            missed = s.count { it.status == MISSED },
            ahead = s.count { it.status == PENDING && (it.started || it.end > nowMin) },
            unlogged = s.count { it.status == PENDING && !it.started && it.end <= nowMin },
            plannedMin = s.sumOf { it.minutes },
            doneMin = s.sumOf { it.minutes * it.donePct.coerceIn(0, 100) / 100 })
    }

    fun state(c: Counts): State = when {
        c.planned == 0 -> State.NO_PLAN
        c.ahead > 0 -> State.IN_PROGRESS
        c.unlogged > 0 -> State.UNLOGGED
        c.done == c.planned -> State.ALL_DONE
        c.done + c.partial > 0 -> State.DAY_OVER_SOME
        else -> State.DAY_OVER_NONE
    }

    fun state(sessions: List<Session>, nowMin: Int): State = state(counts(sessions, nowMin))

    /** whether a text for this state may praise («آفرین», «تمام شد», …) */
    fun mayPraise(st: State) = st == State.ALL_DONE

    data class Text(val title: String, val body: String, val praise: Boolean)

    private const val FSI = '\u2068'; private const val PDI = '\u2069'
    private fun d(n: Int) = ir.konkur.engine.Fa.digits(n)

    /**
     * «فردا ۰۶:۲۰ • لایتنر صبح» — the clock isolated (FSI…PDI) so it never swaps with the name; a bullet instead of a colon
     * (the «:» after the clock read as part of it). «•» rather than «·»: in Vazirmatn the middle dot looks like «۰».
     */
    fun tomorrowLine(clock: String, name: String) = "فردا $FSI$clock$PDI • $name"

    /**
     * the Today card / widget / notification wording of [st]; [tomorrowClock] / [tomorrowName] = tomorrow's first session,
     * [eveningLeft] = minutes until bedtime (the light extras offer when ≥ 30).
     */
    fun text(st: State, c: Counts, tomorrowClock: String? = null, tomorrowName: String? = null, eveningLeft: Int = 0): Text = when (st) {
        State.NO_PLAN -> Text("امروز برنامه‌ای نداری", "اگر وقت داری از «بیشتر» زمان اضافه کن.", false)
        State.IN_PROGRESS -> Text("${d(c.done)} از ${d(c.planned)} جلسه انجام شد", "جلسه‌ی بعدی را سر وقتش شروع کن.", false)
        State.UNLOGGED -> Text("${d(c.unlogged)} جلسه هنوز ثبت نشده", "بزن و ثبتش کن: خواندم، ناقص یا نخواندم.", false)
        State.ALL_DONE -> if (eveningLeft >= 30) Text("همه‌ی جلسه‌های امروز انجام شد", "آفرین! اگر حوصله داری یکی از این‌ها، وگرنه استراحت.", true)
            else Text("همه‌ی جلسه‌های امروز انجام شد", "آفرین! استراحت کن و برای فردا آماده شو.", true)
        State.DAY_OVER_SOME -> Text("${d(c.done)} از ${d(c.planned)} جلسه انجام شد" + (if (c.partial > 0) "، ${d(c.partial)} ناقص" else ""),
            if (tomorrowClock != null && tomorrowName != null) "فردا از $FSI$tomorrowClock$PDI با $tomorrowName شروع کن."
            else "مانده‌ها را ثبت کن یا به روزهای بعد بفرست.", false)
        State.DAY_OVER_NONE -> Text("امروز جلسه‌ای ثبت نشد",
            if (tomorrowClock != null && tomorrowName != null) "فردا از $FSI$tomorrowClock$PDI با $tomorrowName شروع کن."
            else "فردا با اولین جلسه دوباره شروع کن؛ یک جلسه‌ی کوتاه هم حساب است.", false)
    }

    /** «پیام امروز» guard: a praise line is allowed only on an ALL_DONE day, or a day still in progress with ≥ 75 % done */
    fun feedbackPool(st: State, ratio: Double): String = when (st) {
        State.NO_PLAN -> "none"
        State.DAY_OVER_NONE -> "kind"
        State.ALL_DONE -> "praise"
        else -> if (ratio >= 0.75) "praise" else if (ratio >= 0.4) "nudge" else "firm"
    }

    /** a kind next-action line for days with nothing done / nothing planned */
    fun kindLine(st: State, tomorrowClock: String? = null, tomorrowName: String? = null): String = when (st) {
        State.NO_PLAN -> "امروز برنامه‌ای نداری؛ اگر وقت داری یک جلسه‌ی کوتاه اضافه کن."
        else -> if (tomorrowClock != null && tomorrowName != null) "امروز جلسه‌ای ثبت نشد. فردا از $FSI$tomorrowClock$PDI با $tomorrowName شروع کن."
            else "امروز جلسه‌ای ثبت نشد. فردا با اولین جلسه دوباره شروع کن."
    }
}

/** v13 time-of-day greeting (the user: «عصر بخیر» at 22:09): 04:00 صبح · 12:00 ظهر · 15:00 عصر · 20:00 شب */
object Greeting {
    fun of(minuteOfDay: Int): String {
        val m = Math.floorMod(minuteOfDay, 24 * 60)
        return when {
            m < 4 * 60 -> "شب بخیر"
            m < 12 * 60 -> "صبح بخیر"
            m < 15 * 60 -> "ظهر بخیر"
            m < 20 * 60 -> "عصر بخیر"
            else -> "شب بخیر"
        }
    }
}
