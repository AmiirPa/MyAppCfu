package com.example.planner.bridge

/**
 * Planner repair (root cause of «برنامه اشتباه / شلوغ»): the host screen pushed its exam goal into the planner EVERY time it
 * opened, and the host's default goal is «فرهنگیان». So the target the student picked in the planner (onboarding or
 * «پروفایل من», default کنکور + فرهنگیان) was turned back to فرهنگیان on each open, and every switch re-planned in the
 * background. Now the host goal reaches the planner only when the student CHANGES it in the host (pure, GoalPushRuleTest).
 */
object GoalPushRule {
    data class Decision(val push: Boolean, val marker: String?)

    /**
     * [savedGoal] = the goal the student saved in the host (null = never set, only the default);
     * [lastPushed] = the goal last handed to the planner (null = never recorded, e.g. right after this fix shipped).
     */
    fun decide(savedGoal: String?, lastPushed: String?): Decision = when {
        savedGoal == null -> Decision(false, lastPushed)
        // first run after the fix: the old code already pushed this goal on every open; record it, keep the planner's own choice
        lastPushed == null -> Decision(false, savedGoal)
        savedGoal != lastPushed -> Decision(true, savedGoal)
        else -> Decision(false, lastPushed)
    }

    /** host goal (StudyGoalTrack name) → planner target (Target name); the same mapping as PlannerLaunch.applyGoal */
    fun targetOf(goalName: String?): String? = when (goalName) {
        null -> null
        "FARHANGIAN_TOP" -> "FARHANGIAN"
        "HUMANITIES_TOP_RANK" -> "KONKUR"
        else -> "BOTH"
    }

    /**
     * The other direction (one exam goal in both places): the planner's own target ([plannerTarget], null = the planner
     * never saved a profile) was changed inside the planner, so the host takes it over. Returns the host goal name to adopt,
     * or null when the two already agree, or when the planner still holds the goal the host pushed last ([lastPushed]) —
     * then the host changed since and [decide] pushes it instead.
     */
    fun adopt(plannerTarget: String?, currentGoal: String, lastPushed: String?): String? {
        if (plannerTarget == null) return null
        if (targetOf(currentGoal) == plannerTarget) return null
        if (lastPushed != null && targetOf(lastPushed) == plannerTarget) return null
        return when (plannerTarget) {
            "FARHANGIAN" -> "FARHANGIAN_TOP"
            "KONKUR" -> "HUMANITIES_TOP_RANK"
            "BOTH" -> "ZERO_TO_SAFE"
            else -> null
        }
    }
}
