package ir.konkur.planner

import org.junit.Assert.assertEquals
import org.junit.Test

/** I2: a reboot re-arms the planner's alarms without the planner tab having been opened. */
class BootActivationTest {
    @Test fun activated_rearms() =
        assertEquals(PlannerNs.BootAction.REARM, PlannerNs.bootAction(supported = true, activated = true, hasData = false))

    @Test fun notActivated_butHasData_activatesThenRearms() =
        assertEquals(PlannerNs.BootAction.ACTIVATE_THEN_REARM, PlannerNs.bootAction(supported = true, activated = false, hasData = true))

    @Test fun notActivated_noData_skips() =
        assertEquals(PlannerNs.BootAction.SKIP, PlannerNs.bootAction(supported = true, activated = false, hasData = false))

    @Test fun belowApi26_alwaysSkips() {
        assertEquals(PlannerNs.BootAction.SKIP, PlannerNs.bootAction(supported = false, activated = true, hasData = true))
        assertEquals(PlannerNs.BootAction.SKIP, PlannerNs.bootAction(supported = false, activated = false, hasData = true))
    }
}
