package com.example.planner.bridge

import ir.konkur.planner.bridge.HostUndo
import org.junit.Assert.*
import org.junit.Test

/** v58.1: unticking «تمام شد» takes back exactly what the host sync added to the planner, and nothing the student did */
class HostUndoTest {
    private val snap = HostUndo.Snap(beforeDone = 0.3, beforeDay = null, afterDone = 1.0, afterDay = 100L)

    @Test fun untickedLessonOfThisAccountIsUndone() {
        var l = HostUndo.Ledger()
        l = HostUndo.record(l, "acc", "arabi11:3", mapOf("rd:arabi11:3:1" to snap), listOf(HostUndo.BlockMark(7, 555)))
        l = HostUndo.record(l, "acc", "arabi11:4", mapOf("rd:arabi11:4:1" to snap), emptyList())
        l = HostUndo.record(l, "other", "dini11:1", mapOf("rd:dini11:1:1" to snap), emptyList())
        // lesson 3 unticked; lesson 4 still complete; the other account's lesson is never touched
        assertEquals(setOf("arabi11:3"), HostUndo.toUndo(l, "acc", setOf("arabi11:4")))
        val back = HostUndo.decode(HostUndo.encode(HostUndo.drop(l, setOf("arabi11:3"))))
        assertEquals(setOf("arabi11:4", "dini11:1"), back.entries.keys)
    }

    @Test fun progressGoesBackOnlyWhenTheStudentDidNotChangeIt() {
        assertEquals(0.3 to null, HostUndo.restoreTo(snap, 1.0, 100L))
        // the student logged something on it since → stays (no progress of theirs is lost)
        assertNull(HostUndo.restoreTo(snap, 0.8, 100L))
        assertNull(HostUndo.restoreTo(snap, 1.0, 101L))
    }

    @Test fun sessionReopensOnlyWithTheSyncsOwnLog() {
        val m = HostUndo.BlockMark(7, 555)
        assertTrue(HostUndo.mayReopen(m, "host_sync", 555, "host_sync"))
        assertFalse("student logged it again", HostUndo.mayReopen(m, "quick", 900, "host_sync"))
        assertFalse(HostUndo.mayReopen(m, "host_sync", 900, "host_sync"))
    }

    @Test fun secondRunKeepsTheFirstBefore() {
        var l = HostUndo.record(HostUndo.Ledger(), "a", "k:1", mapOf("x" to HostUndo.Snap(0.2, null, 0.6, null)), emptyList())
        l = HostUndo.record(l, "a", "k:1", mapOf("x" to HostUndo.Snap(0.6, null, 1.0, 5L)), listOf(HostUndo.BlockMark(1, 2)))
        val s = l.entries.getValue("k:1").items.getValue("x")
        assertEquals(0.2, s.beforeDone, 0.0)
        assertEquals(1.0, s.afterDone, 0.0)
        assertEquals(1, l.entries.getValue("k:1").blocks.size)
    }
}
