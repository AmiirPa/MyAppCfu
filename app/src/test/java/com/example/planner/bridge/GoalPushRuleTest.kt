package com.example.planner.bridge

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GoalPushRuleTest {
    @Test fun defaultGoalNeverOverwritesThePlanner() {
        val d = GoalPushRule.decide(savedGoal = null, lastPushed = null)
        assertFalse(d.push)
    }

    @Test fun firstRunAfterFix_recordsWithoutPushing() {
        val d = GoalPushRule.decide("FARHANGIAN_TOP", null)
        assertFalse("the planner's own target stays", d.push)
        assertEquals("FARHANGIAN_TOP", d.marker)
    }

    @Test fun sameGoalOnEveryOpen_noPushNoReplan() {
        repeat(5) { assertFalse(GoalPushRule.decide("HUMANITIES_TOP_RANK", "HUMANITIES_TOP_RANK").push) }
    }

    @Test fun studentChangesGoalInHost_pushedOnce() {
        val d = GoalPushRule.decide("HUMANITIES_TOP_RANK", "FARHANGIAN_TOP")
        assertTrue(d.push)
        assertEquals("HUMANITIES_TOP_RANK", d.marker)
        assertFalse(GoalPushRule.decide("HUMANITIES_TOP_RANK", d.marker).push)
    }

    @Test fun targetChangedInPlanner_hostTakesItOver() {
        assertEquals("HUMANITIES_TOP_RANK", GoalPushRule.adopt("KONKUR", "FARHANGIAN_TOP", "FARHANGIAN_TOP"))
        assertEquals("FARHANGIAN_TOP", GoalPushRule.adopt("FARHANGIAN", "ZERO_TO_SAFE", null))
        assertEquals("ZERO_TO_SAFE", GoalPushRule.adopt("BOTH", "HUMANITIES_TOP_RANK", "HUMANITIES_TOP_RANK"))
    }

    @Test fun goalsAlreadyAgree_nothingAdopted() {
        assertEquals(null, GoalPushRule.adopt("BOTH", "NAHAEE_TWENTY", "NAHAEE_TWENTY"))
        assertEquals(null, GoalPushRule.adopt(null, "FARHANGIAN_TOP", null))
    }

    @Test fun hostChangedAfterLastPush_hostWinsAndIsPushed() {
        // the planner still holds what the host pushed last; the host's newer choice goes out through decide()
        assertEquals(null, GoalPushRule.adopt("FARHANGIAN", "HUMANITIES_TOP_RANK", "FARHANGIAN_TOP"))
        assertTrue(GoalPushRule.decide("HUMANITIES_TOP_RANK", "FARHANGIAN_TOP").push)
    }
}
