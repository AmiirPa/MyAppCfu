package ir.konkur.planner.data

import ir.konkur.engine.PlanSettings

/**
 * v14 one-time upgrade (the user 2026-12-07, «بله»): the minutes he once added with the removed «اعمال: روزی X بیشتر» button
 * ([PlanSettings.extraDailyMinutes], written ONLY by that button) go back to 0. His own base hours ([PlanSettings.dailyMinutes],
 * the template, the routine) are untouched. KonkurApp runs it once, then re-plans from now and re-arms every alarm.
 * Pure (V14ExtraResetTest).
 */
object V14Migration {
    const val PREFS = "v14_migration"
    const val KEY_EXTRA = "extraReset"

    /** true when the migration must change something */
    fun needsExtraReset(s: PlanSettings): Boolean = s.extraDailyMinutes != 0

    fun resetExtra(s: PlanSettings): PlanSettings = if (s.extraDailyMinutes == 0) s else s.copy(extraDailyMinutes = 0)
}
