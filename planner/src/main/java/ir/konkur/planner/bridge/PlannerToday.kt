package ir.konkur.planner.bridge

import android.content.Context
import android.os.Build
import ir.konkur.planner.KonkurApp
import ir.konkur.planner.PlannerNs
import ir.konkur.planner.data.BlockStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Merge «یک امروز»: today's Konkur-planner sessions for the host app's own Today screen, so the app shows ONE daily plan.
 * Empty until the student has set the planner up (then the host keeps showing its older daily card).
 */
object PlannerToday {
    /** one planner session of today: minutes of day, plain status, and the host lesson it links to (if any) */
    data class Session(val id: Long, val start: Int, val end: Int, val title: String, val status: String, val donePct: Int, val hostLessonId: String?)

    fun isActive(ctx: Context): Boolean = Build.VERSION.SDK_INT >= 26 && PlannerNs.isActivated(ctx)

    /**
     * true once the student finished the planner's onboarding (it has a plan). [isActive] alone turns true as soon as the
     * planner tab was composed once — the host's tab pager builds it next to «امروز» on the first start — so the host's
     * Today screen swapped its own daily card for an always-empty planner card for students who never set the planner up.
     */
    suspend fun isSetUp(ctx: Context): Boolean = withContext(Dispatchers.Default) {
        if (!isActive(ctx)) return@withContext false
        runCatching {
            KonkurApp.attach(ctx.applicationContext)
            KonkurApp.repo.prefs.profileNow().onboardingDone
        }.getOrDefault(false)
    }

    /**
     * today's sessions, re-emitted whenever the planner's sessions of today change (a log, a re-plan, a sync), so the
     * host's Today card never shows a stale list after the student acts in the planner, a notification or a widget
     */
    fun sessionsFlow(ctx: Context): kotlinx.coroutines.flow.Flow<List<Session>> = kotlinx.coroutines.flow.flow<List<Session>> {
        val app = ctx.applicationContext
        if (!isSetUp(app)) { emit(emptyList()); return@flow }
        val repo = KonkurApp.repo
        emitAll(repo.db.blocks().observeDay(repo.today()).map { list ->
            list.sortedBy { it.start }.map { b ->
                val link = runCatching { PlannerSync.linkForBlock(app, repo.portions(b)) }.getOrNull()
                val st = when (b.status) { BlockStatus.DONE -> "done"; BlockStatus.PARTIAL -> "partial"; BlockStatus.MISSED -> "missed"; else -> "pending" }
                Session(b.id, b.start, b.end, b.title, st, b.donePct, link?.id)
            }
        })
    }.catch { emit(emptyList()) }.flowOn(Dispatchers.Default)

    suspend fun sessions(ctx: Context): List<Session> = withContext(Dispatchers.Default) {
        if (!isActive(ctx)) return@withContext emptyList()
        runCatching {
            val app = ctx.applicationContext
            KonkurApp.attach(app)
            val repo = KonkurApp.repo
            if (!repo.prefs.profileNow().onboardingDone) return@runCatching emptyList()
            val day = repo.today()
            repo.db.blocks().range(day, day).sortedBy { it.start }.map { b ->
                val link = runCatching { PlannerSync.linkForBlock(app, repo.portions(b)) }.getOrNull()
                val st = when (b.status) { BlockStatus.DONE -> "done"; BlockStatus.PARTIAL -> "partial"; BlockStatus.MISSED -> "missed"; else -> "pending" }
                Session(b.id, b.start, b.end, b.title, st, b.donePct, link?.id)
            }
        }.getOrDefault(emptyList())
    }
}
