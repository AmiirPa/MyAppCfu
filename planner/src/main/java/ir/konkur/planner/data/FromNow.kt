package ir.konkur.planner.data

/**
 * v13.1 (the user 23:06–23:11: «چیدن برنامه از الآن» did nothing at 23:06; «هیچ روز استراحتی ندارم — فقط پیشنهاد بده، چیزی جز درس را
 * به من تحمیل نکن»). Pure decision model of the button, unit-tested (V131FromNowTest):
 *  • sleep time (from 30′ before bedtime until waking): a gentle suggestion with TWO equal choices — «چیدن برای فردا» and
 *    «نه، همین الان بچین» (no dialog, nothing blocked);
 *  • any other time: build from now and always say what happened in one line;
 *  • «نه، همین الان بچین»: a window from now that may run past bedtime (his choice), until 23:59.
 * There is no «روز استراحت»: an empty today is either «sleep time» or «nothing placed yet», never a rest day.
 */
object FromNow {
    enum class Kind { SLEEP_SUGGEST, BUILD }
    const val PRE_SLEEP = 30
    private const val FSI = '\u2068'; private const val PDI = '\u2069'

    fun inSleep(now: Int, bed: Int, wake: Int): Boolean = now >= bed - PRE_SLEEP || now < wake

    fun decide(now: Int, bed: Int, wake: Int): Kind = if (inSleep(now, bed, wake)) Kind.SLEEP_SUGGEST else Kind.BUILD

    fun clock(m: Int): String = ir.konkur.engine.Fa.digits("%02d:%02d".format((m / 60) % 24, m % 60))

    /** «الان وقت خوابه 🌙 — فردا از ۰۶:۲۰ برنامه آماده‌ست» */
    fun suggestion(tomorrowFirst: Int?): String =
        "الان وقت خوابه 🌙 — " + (tomorrowFirst?.let { "فردا از $FSI${clock(it)}$PDI برنامه آماده‌ست" } ?: "فردا صبح برنامه آماده‌ست")

    /** the window «نه، همین الان بچین» opens: from now, up to 90′, never past 23:59 */
    fun lateWindow(now: Int): Pair<Int, Int> = now to minOf(now + 90, 24 * 60 - 1)

    /** the one-line result after a build — never silent */
    fun result(placedToday: Int, tomorrowFirst: Int?): String = when {
        placedToday > 0 -> "بقیه‌ی امروز از همین الان چیده شد: ${ir.konkur.engine.Fa.digits(placedToday)} جلسه."
        tomorrowFirst != null -> "امروز دیگر وقتی برای یک جلسه نماند؛ برنامه از فردا $FSI${clock(tomorrowFirst)}$PDI آماده است."
        else -> "برنامه دوباره چیده شد."
    }

    /** the Home card when today has no session (replaces «امروز روز استراحت است») */
    fun emptyTodayTitle(now: Int, bed: Int, wake: Int): String = if (inSleep(now, bed, wake)) "الان وقت خوابه 🌙" else "برای امروز هنوز جلسه‌ای چیده نشده"
}
