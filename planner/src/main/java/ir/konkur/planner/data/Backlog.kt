package ir.konkur.planner.data

import android.content.Context
import ir.konkur.engine.*

/**
 * «عقب‌افتادگی» through engine v5 BacklogMonitor: adherence (day / 3 days / week), lessons left, pauses and overrun decide the
 * level; its auto-actions (catch-up minutes, a lighter week, one capacity level down) are applied once per day and then the plan
 * is re-planned in the background, so every alert names the fix already in place. App-side only: the late-start alert from
 * snoozes (no engine API for it).
 */
object Backlog {
    /** level: 1 gentle, 2 attention, 3 important */
    data class Alert(val key: String, val level: Int, val title: String, val text: String, val action: String? = null, val actionLabel: String? = null)

    suspend fun check(repo: Repository): List<Alert> {
        val today = repo.today()
        val out = ArrayList<Alert>()
        val all = repo.db.blocks().all()
        if (all.none { it.epochDay < today }) return out
        val input = repo.todayInput(all)
        val plan = all.filter { it.epochDay >= today - 14 }.map { repo.plannedOf(it) }
        val logs = repo.studyLogs(all.filter { it.epochDay >= today - 14 })
        val pauses = repo.db.events().range(today - 7, today).filter { it.type == Ev.PAUSE }.map { PauseLog(it.epochDay, it.value ?: 0) }
        val rep = runCatching { BacklogMonitor.check(repo.engine.planner, input, plan, logs, today, pauses) }.getOrNull()
        if (rep != null && rep.level != AlertLevel.NONE) {
            applyOncePerDay(repo, rep, input, today)
            val lv = when (rep.level) { AlertLevel.CRITICAL -> 3; AlertLevel.SERIOUS -> 2; else -> 1 }
            rep.alerts.forEachIndexed { i, a ->
                out += Alert("bm$i", lv, rep.level.fa, Titles.unparen(a), if (i == 0) "plan" else "report_week", if (i == 0) "دیدن برنامه" else "گزارش هفته")
            }
        }
        val late = repo.db.events().range(today - 7, today - 1).count { it.type == Ev.SNOOZE || (it.type == Ev.NOTIF_ACTION && it.extra == "snooze") }
        if (late >= 5) out += Alert("late", 1, "شروع جلسه‌ها چند بار عقب افتاد",
            "برای جلسه‌ی بعد، پنج دقیقه زودتر کتاب و دفتر را آماده کن تا با زنگ شروع شود", "notifications", "تنظیم یادآوری")
        return out.filter { !Positive.isBad(it.text) && !Positive.isBad(it.title) }
    }

    /** the monitor's actions are applied at most once a day (alerts say «گذاشتم», so the fix must exist) */
    private suspend fun applyOncePerDay(repo: Repository, rep: BacklogReport, input: PlanInput, today: Long) {
        val sp = KonkurAppCtx.ctx().getSharedPreferences(ir.konkur.planner.PlannerNs.sp("engine_v5"), Context.MODE_PRIVATE)
        if (sp.getLong("backlogApplied", Long.MIN_VALUE) == today || rep.actions.isEmpty()) return
        sp.edit().putLong("backlogApplied", today).apply()
        for (a in rep.actions) when (a) {
            is AutoAction.AddCatchUp -> {
                val cur = repo.db.overrides().get(a.day) ?: OverrideEntity(a.day, 0, false)
                repo.db.overrides().upsert(cur.copy(deltaMinutes = cur.deltaMinutes + a.minutes))
            }
            is AutoAction.StepLevelDown -> repo.prefs.setProfile(repo.prefs.profileNow().copy(studyLevel = a.to))
            is AutoAction.ShrinkLoad -> repo.markLowWeek(((today - (input.planStartDay ?: today)) / 7).toInt().coerceAtLeast(0))
            AutoAction.DropOptional -> {}
        }
        repo.event(Ev.REPLAN, null, rep.level.ordinal, extra = "backlog")
        repo.replanInBackground(false)
    }
}

/** application context for objects without a Context parameter */
internal object KonkurAppCtx { fun ctx(): Context = ir.konkur.planner.KonkurApp.instance }
