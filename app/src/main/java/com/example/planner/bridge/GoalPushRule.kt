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
}
