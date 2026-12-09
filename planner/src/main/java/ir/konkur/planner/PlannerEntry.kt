package ir.konkur.planner

import android.content.Context
import android.content.Intent

/**
 * integration (MyAppCfu): how the planner's notifications, widgets, QS tile, alarm screens and focus service open the
 * planner — the host app's single planner screen, through [ir.konkur.planner.bridge.PlannerHost.plannerIntent].
 * Every such intent carries the install token, so the host can tell our own deep links (any route) from another app's
 * intent (read-only routes only, see [ir.konkur.planner.ui.PlannerRoutes]).
 */
object PlannerEntry {
    const val EXTRA_ROUTE = "route"
    const val EXTRA_TOKEN = "ir.konkur.planner.TOKEN"

    fun intent(ctx: Context): Intent {
        val i = runCatching { ir.konkur.planner.bridge.PlannerSync.host(ctx)?.plannerIntent(ctx) }.getOrNull()
            ?: ctx.packageManager.getLaunchIntentForPackage(ctx.packageName)?.apply { `package` = ctx.packageName }
            ?: Intent().setPackage(ctx.packageName)
        return i.putExtra(EXTRA_TOKEN, token(ctx))
    }

    /** a random per-install secret (never leaves the app) */
    fun token(ctx: Context): String {
        val sp = ctx.getSharedPreferences(PlannerNs.sp("entry"), Context.MODE_PRIVATE)
        sp.getString("token", null)?.let { return it }
        val t = java.util.UUID.randomUUID().toString()
        sp.edit().putString("token", t).apply()
        return t
    }

    /** true when [i] came from one of the planner's own PendingIntents */
    fun isTrusted(ctx: Context, i: Intent?): Boolean = i?.getStringExtra(EXTRA_TOKEN)?.let { it == token(ctx) } == true

    /** the route of a planner deep link, or null */
    fun routeOf(i: Intent?): String? = i?.getStringExtra(EXTRA_ROUTE)
}
