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
}
