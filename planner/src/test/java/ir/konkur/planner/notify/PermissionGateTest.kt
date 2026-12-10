package ir.konkur.planner.notify

import ir.konkur.planner.notify.PermissionGate.Need
import ir.konkur.planner.notify.PermissionGate.NotifyStep
import ir.konkur.planner.notify.PermissionGate.State
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PermissionGateTest {
    private fun s(sdk: Int = 35, perm: Boolean = true, on: Boolean = true, exact: Boolean = true, battery: Boolean = true) = State(sdk, perm, on, exact, battery)

    @Test fun allGranted_nothingMissing() = assertTrue(PermissionGate.missing(s()).isEmpty())

    @Test fun samsungFreshInstall_everythingMissing_notificationsFirst() =
        assertEquals(listOf(Need.NOTIFY, Need.EXACT, Need.BATTERY), PermissionGate.missing(s(perm = false, on = false, exact = false, battery = false)))

    @Test fun belowAndroid13_noRuntimePermission_butSwitchedOffCounts() {
        assertTrue(PermissionGate.missing(s(sdk = 30, perm = false)).isEmpty())
        assertEquals(listOf(Need.NOTIFY), PermissionGate.missing(s(sdk = 30, on = false)))
    }

    @Test fun exactAlarmOnlyFromAndroid12() {
        assertTrue(PermissionGate.missing(s(sdk = 30, exact = false)).isEmpty())
        assertEquals(listOf(Need.EXACT), PermissionGate.missing(s(sdk = 31, exact = false)))
    }

    @Test fun notifyStep_dialogUntilAndroidStopsAsking_thenSettings() {
        val st = s(perm = false)
        assertEquals(NotifyStep.REQUEST, PermissionGate.notifyStep(st, askedBefore = false, canAskAgain = false))
        assertEquals(NotifyStep.REQUEST, PermissionGate.notifyStep(st, askedBefore = true, canAskAgain = true))
        assertEquals(NotifyStep.SETTINGS, PermissionGate.notifyStep(st, askedBefore = true, canAskAgain = false))
        // permission granted but the app's notifications switched off → only settings can fix it
        assertEquals(NotifyStep.SETTINGS, PermissionGate.notifyStep(s(on = false), askedBefore = false, canAskAgain = true))
    }

    @Test fun lineNamesEachMissingItem() {
        val l = PermissionGate.line(listOf(Need.NOTIFY, Need.BATTERY))
        assertTrue(l.contains("اعلان") && l.contains("پس‌زمینه"))
    }
}
