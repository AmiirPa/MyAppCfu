package ir.konkur.planner.bridge

import ir.konkur.engine.Level

/** pure rules of moving the host's old planner settings into this planner (PlannerWeekTest) */
object LegacyMove {
    /** the old planner's weak subject ids (host ids: «fonoon», «philosophy», «economics», «farhangian», …) → planner ids */
    fun plannerSubjectsOfOldWeak(oldHostWeakIds: Set<String>): Set<String> =
        oldHostWeakIds.mapNotNull { PlannerLinkRules.plannerSubjectOfHost(it) }.toCollection(LinkedHashSet())

    /** adds «ضعیف» for [subjects] the student has no level for; an existing level (any) is kept as it is */
    fun levelsWithOldWeak(levels: Map<String, Level>, subjects: Set<String>): Map<String, Level> {
        val add = subjects.filter { it !in levels }
        if (add.isEmpty()) return levels
        return LinkedHashMap(levels).apply { add.forEach { put(it, Level.WEAK) } }
    }
}
