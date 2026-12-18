package ir.konkur.planner.bridge

import android.content.Context
import ir.konkur.engine.Fa
import ir.konkur.engine.JalaliDate
import ir.konkur.engine.PlanSettings
import ir.konkur.planner.PlannerNs
import ir.konkur.planner.data.EngineBridge

/**
 * The ONE Konkur date and نهایی start date of the app and the planner: the date the student chose in the planner's settings
 * (default [EngineBridge.DEFAULT_KONKUR] = ۱۱ تیر ۱۴۰۶, unofficial). The planner plans to it; the app's Today countdown and its
 * roadmap read it from here. A small SharedPreferences mirror of [PlanSettings] keeps this a fast synchronous read that also
 * works before the planner was ever opened (then the defaults apply, the same ones the planner itself would use).
 */
object HostExamDates {
    private const val PREFS = "exam_dates_mirror"
    private const val K_KONKUR = "konkur_jalali"
    private const val K_NAHAEI = "nahaei_start_jalali"
    /** retake_rules.json «khordad_1406_grade12_start» and strategy_v4's estimate: the planner's own default */
    const val DEFAULT_NAHAEI = "1406/03/02"

    private fun sp(ctx: Context) = ctx.applicationContext.getSharedPreferences(PlannerNs.sp(PREFS), Context.MODE_PRIVATE)

    /** called whenever the planner's settings are saved (and once at warm-up), so the app always reads the current dates */
    fun mirror(ctx: Context, s: PlanSettings) {
        runCatching {
            sp(ctx).edit()
                .putString(K_KONKUR, s.konkurDateOverrideJalali ?: "")
                .putString(K_NAHAEI, s.nahaeiStartJalali ?: "")
                .apply()
        }
    }

    fun konkurJalali(ctx: Context): JalaliDate =
        runCatching { JalaliDate.parseOrNull(sp(ctx).getString(K_KONKUR, null)) }.getOrNull()
            ?: JalaliDate.parseOrNull(EngineBridge.DEFAULT_KONKUR)!!

    fun nahaeiJalali(ctx: Context): JalaliDate =
        runCatching { JalaliDate.parseOrNull(sp(ctx).getString(K_NAHAEI, null)) }.getOrNull()
            ?: JalaliDate.parseOrNull(DEFAULT_NAHAEI)!!

    fun konkurEpochDay(ctx: Context): Long = konkurJalali(ctx).toEpochDay()
    fun nahaeiEpochDay(ctx: Context): Long = nahaeiJalali(ctx).toEpochDay()

    /** true when the student picked a date other than the unofficial default */
    fun konkurChosenByStudent(ctx: Context): Boolean = konkurJalali(ctx) != JalaliDate.parseOrNull(EngineBridge.DEFAULT_KONKUR)

    /** e.g. «۱۱ تیر ۱۴۰۶» */
    fun konkurLabel(ctx: Context): String = Fa.date(konkurJalali(ctx), true)
}
