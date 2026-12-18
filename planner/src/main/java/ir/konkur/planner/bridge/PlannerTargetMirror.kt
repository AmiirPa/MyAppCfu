package ir.konkur.planner.bridge

import android.content.Context
import ir.konkur.engine.Target
import ir.konkur.engine.UserProfile
import ir.konkur.planner.PlannerNs

/**
 * The planner profile's exam target (کنکور / فرهنگیان / هر دو) as a small synchronous mirror, written on every profile save.
 * The host reads it so a target changed inside the planner («پروفایل من») also changes the host's own goal: the exam goal is
 * one value in both directions ([PlannerSync.applyHostTarget] is the other direction).
 */
object PlannerTargetMirror {
    private const val PREFS = "target_mirror"
    private const val K_TARGET = "target"

    private fun sp(ctx: Context) = ctx.applicationContext.getSharedPreferences(PlannerNs.sp(PREFS), Context.MODE_PRIVATE)

    fun mirror(ctx: Context, p: UserProfile) {
        runCatching { sp(ctx).edit().putString(K_TARGET, p.target.name).apply() }
    }

    /** null while the planner has never saved a profile on this phone */
    fun target(ctx: Context): Target? =
        runCatching { sp(ctx).getString(K_TARGET, null)?.let { Target.valueOf(it) } }.getOrNull()
}
