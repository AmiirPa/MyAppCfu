package ir.konkur.planner.data

/**
 * v13.1 hotfix — ROOT CAUSE of «امروز برنامه‌ای ندارد / هیچ اعلانی نمی‌آید» (the user 2026-12-07, widget: one 06:20–06:40 row
 * marked done, nothing else today). A block's real minutes were `actualEnd − actualStart` with no cap: «شروع» at 06:20 and
 * «خواندم» tapped hours later (from the widget or the notification) counted the whole gap — e.g. 580 minutes — as studied.
 * The re-plan subtracts today's studied minutes from today's budget, so today's budget went ≤ 0 and every re-plan of the
 * day (log, «از الان», midnight, safety worker) placed NO session today → no session alarms → no notifications.
 * Now a logged block counts at most its planned length for today's budget (the claimed share when no clock), and at most
 * twice its length for the pace estimate.
 */
object UsedMinutes {
    fun of(actualMinutes: Int?, plannedMinutes: Int, donePct: Int): Int {
        val claimed = plannedMinutes * donePct.coerceIn(0, 100) / 100
        val a = actualMinutes ?: return claimed
        return a.coerceIn(0, plannedMinutes.coerceAtLeast(0))
    }
    fun pace(actualMinutes: Int?, plannedMinutes: Int): Int = (actualMinutes ?: 0).coerceIn(0, plannedMinutes.coerceAtLeast(1) * 2)
}
