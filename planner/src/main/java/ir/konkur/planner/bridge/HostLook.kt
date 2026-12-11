package ir.konkur.planner.bridge

/**
 * integration (MyAppCfu): the pure part of [PlannerSync.applyHostLook] — how the host app's settings become the planner's
 * conventions (no Android, unit-tested in HostLookTest).
 */
object HostLook {
    /** the host's «شروع هفته» and «اعداد فارسی» become the planner's week order and digit style; null = left as they are */
    fun apply(look: HostAppearance?) {
        if (look == null) return
        ir.konkur.planner.data.WeekStart.setting = look.weekStart.coerceIn(0, 2)
        ir.konkur.engine.Fa.englishDigits = !look.persianDigits
    }

    /**
     * planner subject id → the host's colour of the same subject, for each of [plannerSubjects] the host has a subject for
     * ([PlannerLinkRules.hostSubjectOfPlannerSubject]); [hostColor] answers by host subject id (null = no colour)
     */
    fun subjectColors(plannerSubjects: Collection<String>, hostColor: (String) -> Int?): Map<String, Int> {
        val out = LinkedHashMap<String, Int>()
        for (pid in plannerSubjects) {
            val hid = PlannerLinkRules.hostSubjectOfPlannerSubject(pid) ?: continue
            runCatching { hostColor(hid) }.getOrNull()?.let { out[pid] = it }
        }
        return out
    }
}
