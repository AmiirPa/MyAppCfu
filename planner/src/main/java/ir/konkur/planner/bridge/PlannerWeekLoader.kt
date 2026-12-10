package ir.konkur.planner.bridge

import android.content.Context
import ir.konkur.planner.KonkurApp
import ir.konkur.planner.data.SubjectFa
import ir.konkur.planner.data.Titles
import ir.konkur.planner.v14.KonkurSubjects
import ir.konkur.planner.v14.V14Repo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalTime

/**
 * Reads [PlannerWeek] from the planner's database for the host's «هفتگی و ضرایب» section, and moves the host's old
 * planner settings that the planner can use (see [LegacyMove]). Null / no-op until the student has set the planner up.
 */
object PlannerWeekLoader {
    suspend fun load(ctx: Context): PlannerWeek.Snapshot? = withContext(Dispatchers.Default) {
        if (!PlannerToday.isActive(ctx)) return@withContext null
        runCatching {
            val app = ctx.applicationContext
            KonkurApp.attach(app)
            val repo = KonkurApp.repo
            if (!repo.prefs.profileNow().onboardingDone) return@runCatching null
            val today = repo.today()
            val ws = PlannerWeek.weekStart(today)
            val sessions = repo.db.blocks().range(ws, ws + 6).map { b ->
                val link = runCatching { PlannerSync.linkForBlock(app, repo.portions(b)) }.getOrNull()
                PlannerWeek.Session(
                    id = b.id, day = b.epochDay, start = b.start, end = b.end, subjectId = b.subjectId,
                    title = SubjectFa.sep(Titles.block(repo, b)), status = b.status, donePct = b.donePct,
                    started = b.actualStart != null, optional = b.optional, hostLessonId = link?.id
                )
            }
            val coef = runCatching { V14Repo.coefficients(app) }.getOrDefault(KonkurSubjects.DEFAULT_COEF)
            val konkurDay = runCatching { repo.meta().konkurDay }.getOrDefault(0L).takeIf { it > 0 }
            val now = LocalTime.now().let { it.hour * 60 + it.minute }
            PlannerWeek.build(
                today = today,
                nowMinute = now,
                sessions = sessions,
                nameOf = { id -> PlannerSync.hostSubjectName(app, id) ?: SubjectFa.name(id) },
                coefficientOf = { id -> KonkurSubjects.ofAppSubject(id)?.let { coef[it] } },
                konkurDay = konkurDay
            )
        }.getOrNull()
    }

    private const val PREFS = "kp_host_bridge"
    private const val KEY_OLD_WEAK_MOVED = "old_planner_weak_moved_v1"

    /**
     * The host's old planner («برنامه‌ریز هوشمند») let the student pick weak subjects. Once, after the planner is set up,
     * each of them whose level the student never set here becomes «ضعیف» in the planner (its share grows inside the
     * student's own time); a level the student chose is never changed. The host keeps its own copy. Returns how many moved.
     */
    suspend fun moveOldWeakSubjects(ctx: Context, oldHostWeakIds: Set<String>): Int = withContext(Dispatchers.Default) {
        if (!PlannerToday.isActive(ctx)) return@withContext 0
        val app = ctx.applicationContext
        val sp = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (sp.getBoolean(KEY_OLD_WEAK_MOVED, false)) return@withContext 0
        runCatching {
            KonkurApp.attach(app)
            val repo = KonkurApp.repo
            val p = repo.prefs.profileNow()
            if (!p.onboardingDone) return@runCatching 0   // wait: onboarding sets the levels first
            val subjects = LegacyMove.plannerSubjectsOfOldWeak(oldHostWeakIds)
            val next = LegacyMove.levelsWithOldWeak(p.levels, subjects)
            val moved = next.size - p.levels.size
            if (moved > 0) {
                repo.prefs.setProfile(p.copy(levels = next))
                runCatching { repo.event("host_old_weak_moved", null, moved, source = "host") }
                repo.replanInBackground(false)
            }
            sp.edit().putBoolean(KEY_OLD_WEAK_MOVED, true).commit()
            moved
        }.getOrDefault(0)
    }
}
