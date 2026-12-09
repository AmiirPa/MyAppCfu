package ir.konkur.planner.v14

import ir.konkur.engine.PlanSettings
import ir.konkur.planner.data.QuoteCycle
import ir.konkur.planner.data.V14Migration
import org.junit.Assert.*
import org.junit.Test

/** v14 one-time upgrade: the «اعمال: روزی X بیشتر» minutes go back to 0, his own hours stay */
class V14ExtraResetTest {
    @Test fun resetsOnlyTheButtonMinutes() {
        val own = listOf(245, 245, 245, 245, 245, 245, 245)
        val s = PlanSettings(dailyMinutes = own, extraDailyMinutes = 200)
        assertTrue(V14Migration.needsExtraReset(s))
        val r = V14Migration.resetExtra(s)
        assertEquals(0, r.extraDailyMinutes)
        assertEquals(own, r.dailyMinutes)
        assertEquals(s.copy(extraDailyMinutes = 0), r)          // nothing else changed
        assertFalse(V14Migration.needsExtraReset(r))
        assertSame(r, V14Migration.resetExtra(r))                // idempotent: a second run changes nothing
    }
}

