package ir.konkur.engine

import kotlin.math.roundToInt

/** Human friendly difference between the plan before and after re-planning. */
data class PlanDiff(
    val movedLater: List<Move>,
    val movedEarlier: List<Move>,
    val addedToday: List<String>,
    val removedToday: List<String>,
    val minutesBefore: Int,
    val minutesAfter: Int,
    val unscheduledMinutes: Int
) {
    data class Move(val title: String, val fromDay: Long, val toDay: Long?)

    val isEmpty: Boolean get() = movedLater.isEmpty() && movedEarlier.isEmpty() && addedToday.isEmpty() && removedToday.isEmpty()

    /** Persian summary lines shown to the student. */
    fun summaryFa(): List<String> {
        val out = mutableListOf<String>()
        if (isEmpty) { out += "برنامه تغییری نکرد."; return out }
        if (removedToday.isNotEmpty()) out += "${Fa.digits(removedToday.size)} کار به زمان بهتری رفت؛ هیچ کاری گم نمی‌شود."
        if (addedToday.isNotEmpty()) out += "${Fa.digits(addedToday.size)} کار به امروز اضافه شد."
        if (movedLater.isNotEmpty()) out += "${Fa.digits(movedLater.size)} کار به روزهای بعد منتقل شد."
        if (movedEarlier.isNotEmpty()) out += "${Fa.digits(movedEarlier.size)} کار جلو افتاد."
        out += "برنامه تازه شد؛ بقیهٔ روز آماده است."
        return out
    }
}

object PlanDiffer {
    /** Compare blocks from [fromDay] on. Uses the first day each item appears in each plan. */
    fun diff(old: List<PlannedBlock>, new: List<PlannedBlock>, today: Long, unscheduledMinutes: Int = 0): PlanDiff {
        fun firstDays(bs: List<PlannedBlock>): Map<String, Pair<Long, String>> {
            val m = LinkedHashMap<String, Pair<Long, String>>()
            for (b in bs.sortedWith(compareBy({ it.epochDay }, { it.start }))) for (p in b.portions) {
                if (p.itemId !in m) m[p.itemId] = b.epochDay to p.title
            }
            return m
        }
        val o = firstDays(old.filter { it.epochDay >= today })
        val n = firstDays(new.filter { it.epochDay >= today })
        val later = mutableListOf<PlanDiff.Move>()
        val earlier = mutableListOf<PlanDiff.Move>()
        for ((id, od) in o) {
            val nd = n[id]
            when {
                nd == null -> later += PlanDiff.Move(od.second, od.first, null)
                nd.first > od.first -> later += PlanDiff.Move(od.second, od.first, nd.first)
                nd.first < od.first -> earlier += PlanDiff.Move(od.second, od.first, nd.first)
            }
        }
        val oldToday = old.filter { it.epochDay == today }.flatMap { b -> b.portions.map { it.itemId to it.title } }.toMap()
        val newToday = new.filter { it.epochDay == today }.flatMap { b -> b.portions.map { it.itemId to it.title } }.toMap()
        return PlanDiff(
            movedLater = later.filter { it.toDay != null || it.fromDay >= today },
            movedEarlier = earlier,
            addedToday = newToday.filterKeys { it !in oldToday }.values.toList(),
            removedToday = oldToday.filterKeys { it !in newToday }.values.toList(),
            minutesBefore = old.filter { it.epochDay >= today }.sumOf { it.minutes },
            minutesAfter = new.filter { it.epochDay >= today }.sumOf { it.minutes },
            unscheduledMinutes = unscheduledMinutes
        )
    }
}

/** Progress maths shared by UI and advisor. */
object ProgressCalc {
    data class SubjectProgress(val subjectId: String, val percent: Double, val passesDone: Int, val currentPass: Int, val totalPasses: Int)

    fun applyPortion(progress: MutableMap<String, ItemProgress>, p: Portion, share: Double, day: Long) {
        val cur = progress[p.itemId]?.done ?: 0.0
        val nd = (cur + p.fraction * share).coerceIn(0.0, 1.0)
        progress[p.itemId] = ItemProgress(if (nd > 0.995) 1.0 else nd, if (nd > 0.995) day else progress[p.itemId]?.completedDay)
    }

    fun subjects(catalog: List<ItemInfo>, progress: Map<String, ItemProgress>): List<SubjectProgress> =
        catalog.filter { it.kind != TaskKind.REVIEW && it.kind != TaskKind.FINAL_PREP && it.kind != TaskKind.TASHRIHI }
            .groupBy { it.subjectId }.map { (sid, items) ->
                val total = items.sumOf { it.minutes }.coerceAtLeast(1.0)
                val done = items.sumOf { it.minutes * (progress[it.id]?.done ?: 0.0) }
                val byPass = items.groupBy { it.pass }
                val passes = byPass.keys.maxOrNull() ?: 1
                var passesDone = 0
                for (k in 1..passes) {
                    val ps = byPass[k] ?: continue
                    val pd = ps.sumOf { it.minutes * (progress[it.id]?.done ?: 0.0) } / ps.sumOf { it.minutes }.coerceAtLeast(1.0)
                    if (pd >= 0.98) passesDone = k else break
                }
                SubjectProgress(sid, done / total, passesDone, (passesDone + 1).coerceAtMost(passes), passes)
            }

    /** Consecutive days (ending today or yesterday) on which the student completed >= 60% of planned minutes. */
    fun streak(dayPlanned: Map<Long, Int>, dayDone: Map<Long, Int>, today: Long): Int {
        fun ok(d: Long) = (dayDone[d] ?: 0) >= (0.6 * (dayPlanned[d] ?: 0)).roundToInt() && (dayDone[d] ?: 0) > 0
        var n = if (ok(today)) 1 else 0
        var d = today - 1
        var steps = 0
        while (steps++ < 400) {
            // v11 (gz audit): a day with nothing studied is a gap and ends the streak
            if (ok(d)) { n++; d-- } else break
        }
        return n
    }
}
