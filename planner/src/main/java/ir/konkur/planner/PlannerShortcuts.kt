package ir.konkur.planner

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import android.os.Build

/**
 * merge: the standalone planner's launcher shortcuts (res/xml/shortcuts.xml: start the next session, add a doubt, add a
 * wrong answer, card review), published as DYNAMIC shortcuts of the host's single launcher icon. Static shortcuts cannot
 * carry the planner's install token, and without it the acting routes would be refused as coming from outside.
 * Published once the planner is in use (KonkurApp.start); removed never — the student can hide them from the launcher.
 */
object PlannerShortcuts {
    private data class Sc(val id: String, val route: String, val short: Int, val long: Int, val icon: Int)

    private val ALL = listOf(
        Sc("kp_start_next", "start_next", R.string.sc_start_next, R.string.sc_start_next_long, R.drawable.ic_sc_play),
        Sc("kp_doubt_add", "doubt_add", R.string.sc_doubt, R.string.sc_doubt_long, R.drawable.ic_sc_doubt),
        Sc("kp_wrong_add", "wrong_add", R.string.sc_wrong, R.string.sc_wrong_long, R.drawable.ic_sc_wrong),
        Sc("kp_flash_review", "flash_review", R.string.sc_flash, R.string.sc_flash_long, R.drawable.ic_sc_cards)
    )

    fun publish(ctx: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        runCatching {
            val sm = ctx.getSystemService(ShortcutManager::class.java) ?: return
            val list = ALL.map { s ->
                val i = PlannerEntry.intent(ctx).setAction(Intent.ACTION_VIEW).putExtra(PlannerEntry.EXTRA_ROUTE, s.route)
                ShortcutInfo.Builder(ctx, s.id)
                    .setShortLabel(ctx.getString(s.short)).setLongLabel(ctx.getString(s.long))
                    .setIcon(Icon.createWithResource(ctx, s.icon)).setIntent(i).build()
            }
            sm.dynamicShortcuts = list.take(sm.maxShortcutCountPerActivity.coerceAtLeast(1))
        }
    }
}
