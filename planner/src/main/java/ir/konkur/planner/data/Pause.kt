package ir.konkur.planner.data

import android.content.Context
import ir.konkur.engine.Fa
import ir.konkur.engine.PauseState
import ir.konkur.planner.KonkurApp

/**
 * «توقف برنامه»: pauses the plan for N minutes through engine v5 DayFlow.pausePlan / resumePlan. The block in progress is
 * cut at "now" (it stays loggable); the rest of today shifts by the pause, and what no longer fits moves to later today or to
 * the catch-up day — nothing is deleted. The full re-plan from tomorrow runs in the background. State lives in
 * SharedPreferences so widgets / notifications can show the remaining pause; the engine PauseState is kept for resume.
 */
object PlanPause {
    data class State(val untilMs: Long, val minutes: Int, val startedMs: Long) {
        val active: Boolean get() = untilMs > System.currentTimeMillis()
        val leftMin: Int get() = ((untilMs - System.currentTimeMillis()) / 60_000L).toInt().coerceAtLeast(0)
    }
    val CHOICES = listOf(15 to "۱۵ دقیقه", 30 to "نیم ساعت", 60 to "۱ ساعت", 120 to "۲ ساعت")

    private fun sp(ctx: Context) = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp("pause"), Context.MODE_PRIVATE)

    fun state(ctx: Context): State? {
        val p = sp(ctx); val u = p.getLong("until", 0L)
        if (u <= System.currentTimeMillis()) return null
        return State(u, p.getInt("min", 0), p.getLong("from", 0L))
    }

    private fun engineState(ctx: Context): PauseState? {
        val p = sp(ctx); if (!p.contains("e_day")) return null
        return PauseState(p.getLong("e_day", 0L), p.getInt("e_from", 0), p.getInt("e_min", 0), p.getInt("e_count", 1))
    }

    /** returns short Persian lines: what moved to later today / next days */
    suspend fun pause(ctx: Context, minutes: Int): List<String> {
        val m = minutes.coerceIn(5, 12 * 60)
        val repo = KonkurApp.repo
        val now = System.currentTimeMillis()
        val prev = engineState(ctx)?.takeIf { it.day == repo.today() }
        val running = repo.db.blocks().range(repo.today(), repo.today()).firstOrNull { it.status == BlockStatus.PENDING && it.actualStart != null && it.actualEnd == null }
        val r = repo.pausePlanV5(m, prev)
        val e = sp(ctx).edit().putLong("until", now + m * 60_000L).putInt("min", m).putLong("from", now)
        r.pause?.let { e.putLong("e_day", it.day).putInt("e_from", it.from).putInt("e_min", it.plannedMinutes).putInt("e_count", it.count) }
        e.apply()
        repo.event(Ev.PAUSE, running?.id, m)
        return lines(r.messages, "برنامه ${Fa.duration(m)} متوقف شد")
    }

    suspend fun resume(ctx: Context): List<String> {
        val repo = KonkurApp.repo
        val left = state(ctx)?.leftMin
        val p = engineState(ctx)
        sp(ctx).edit().clear().apply()
        repo.event(Ev.RESUME, null, left)
        val r = repo.resumePlanV5(p)
        return listOf("برنامه از همین حالا ادامه دارد") + lines(r.messages, null).filter { it.isNotBlank() }.take(2)
    }

    /** called by the alarm at the end of the pause */
    fun clearIfOver(ctx: Context) { if (state(ctx) == null) sp(ctx).edit().clear().apply() }

    private fun lines(engine: List<String>, lead: String?): List<String> {
        val out = engine.map { Titles.unparen(it) }.filter { it.isNotBlank() }
        return Positive.filter(if (out.isEmpty() && lead != null) listOf(lead, "همه‌ی کارهای امروز کمی دیرتر انجام می‌شوند") else out)
    }
}
