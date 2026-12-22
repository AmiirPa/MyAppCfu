package ir.konkur.planner.notify

import android.content.Context
import ir.konkur.engine.Fa
import ir.konkur.planner.KonkurApp
import ir.konkur.planner.data.BlockStatus
import ir.konkur.planner.data.FocusState
import ir.konkur.planner.data.Titles

/**
 * v14 (v13.1 leftover, the user): ONE evening notification instead of «گزارش امروز» + «برنامه‌ی فردا»: today's summary
 * «X از Y جلسه، Z دقیقه، بدهی N» and tomorrow's first REAL lesson, with «دیدن برنامه فردا» deep-linking to tomorrow's plan.
 * Nothing is posted when the text is the same as the last evening notification (nothing new). Type key «evening» (switchable).
 */
object Evening {
    const val TYPE = "evening"
    suspend fun post(ctx: Context, day: Long) {
        val a = FocusState.app(ctx)
        if (!Notifications.typeEnabled(a, TYPE)) return
        val repo = KonkurApp.repo
        val bs = repo.db.blocks().range(day, day).filter { !it.optional }
        val done = bs.count { it.status == BlockStatus.DONE }
        val minutes = bs.sumOf { (it.actualMinutes ?: (it.minutes * it.donePct / 100)).coerceAtMost(it.minutes) }   // v13.1 rule: used minutes capped at the session length
        val debt = bs.count { it.status == BlockStatus.MISSED || it.status == BlockStatus.PARTIAL || (it.status == BlockStatus.PENDING && it.end <= 24 * 60) }
        val t1 = FirstReal.day(day + 1)
        val tx = EveningLine.build(bs.size, done, minutes, debt, t1?.let { Fa.clock(it.start) }, t1?.let { Titles.block(repo, it) }) { Fa.digits(it) } ?: return
        val sp = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp("v14_evening"), Context.MODE_PRIVATE)
        if (!EveningLine.isNew(tx, sp.getString("last", null))) return
        val route = ir.konkur.planner.ui.DeepLink.planDay(day + 1)
        val buttons = mutableListOf(Notifications.Btn("دیدن برنامه فردا", a.status("running"), Notifications.openAppIntent(ctx, route)))
        if (a.checkins) CheckIn.question(a, day + 1)?.let { q ->
            q.options.take(2).forEach { (label, value) -> buttons += Notifications.Btn(label, 0xFF6B7280.toInt(), BlockNotifs.actionPi(ctx, "checkin:${q.key}:$value", day + 1)) }
        }
        Notifications.cancel(ctx, NotifIds.NIGHT); Notifications.cancel(ctx, NotifIds.REPORT_DAY)
        // v15.1 (H widened): no «امروز: n جلسه، …» stats line — the title says what it is about, the line says tomorrow's start
        // MyAppCfu 2026-12-22: «برنامه‌ی فردا» + «اولی ۰۷:۰۰–۰۷:۳۰: ریاضی دهم — درس ۲» (what + when), the subject's icon
        Notifications.post(ctx, NotifIds.NIGHT, "report", Notifications.CH_INFO, "برنامه‌ی فردا", t1?.let {
            "اولی ${SessionCard.range(it.start, it.end)}: ${BlockNotifs.whatOf(it)}" } ?: tx.body, route, buttons, subject = t1?.subjectId)
        sp.edit().putString("last", EveningLine.key(tx)).apply()
    }
}
