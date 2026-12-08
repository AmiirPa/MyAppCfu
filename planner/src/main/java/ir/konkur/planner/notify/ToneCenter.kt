package ir.konkur.planner.notify

import android.content.Context
import ir.konkur.engine.ToneEngine
import ir.konkur.engine.ToneFacts
import ir.konkur.engine.ToneMode
import ir.konkur.engine.ToneState
import ir.konkur.planner.KonkurApp
import ir.konkur.planner.data.BlockStatus
import ir.konkur.planner.data.FocusState
import kotlinx.serialization.encodeToString

/** v7: the tone line after «نخواندم» / a blocked-app attempt; state (escalation, no-repeat history) in SharedPreferences */
object ToneCenter {
    private fun sp(ctx: Context) = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp("tone"), Context.MODE_PRIVATE)
    private fun load(ctx: Context): ToneState = runCatching { KonkurApp.repo.json.decodeFromString(ToneState.serializer(), sp(ctx).getString("s", null)!!) }.getOrDefault(ToneState())
    private fun save(ctx: Context, s: ToneState) { sp(ctx).edit().putString("s", KonkurApp.repo.json.encodeToString(s)).apply() }

    fun mode(ctx: Context): ToneMode = runCatching { ToneMode.valueOf(FocusState.app(ctx).v7.tone) }.getOrDefault(ToneMode.CALM)

    private suspend fun facts(ctx: Context, blockId: Long): ToneFacts {
        val repo = KonkurApp.repo
        val today = repo.today()
        val b = repo.db.blocks().byId(blockId)
        val week = repo.db.blocks().range(today - 6, today).filter { it.status == BlockStatus.MISSED }.sumOf { it.minutes } + (b?.minutes ?: 0)
        val kd = repo.meta().konkurDay.takeIf { it > 0 } ?: ir.konkur.engine.JalaliDate(1406, 5, 30).toEpochDay()
        val a = FocusState.app(ctx)
        return ToneFacts(today, kd, week, b?.minutes ?: 30, b?.subjectId?.let { repo.subjectTitle(it) } ?: "درس", a.v7.myWhy, a.v7.myWho)
    }

    /** «نخواندم»: returns the line shown in the same notification */
    suspend fun onMissed(ctx: Context, blockId: Long): String {
        val (s, m) = ToneEngine.onMissed(load(ctx), mode(ctx), facts(ctx, blockId))
        save(ctx, s); return m.text
    }
    /** blocked app opened (does not count as a missed block) */
    suspend fun onBlockedApp(ctx: Context, blockId: Long): String {
        val (s, m) = ToneEngine.onMissed(load(ctx), mode(ctx), facts(ctx, blockId), countAsMiss = false)
        save(ctx, s); return m.text
    }
    fun onDone(ctx: Context) { val r = KonkurApp.repo; save(ctx, ToneEngine.onDone(load(ctx), r.today())) }
}
