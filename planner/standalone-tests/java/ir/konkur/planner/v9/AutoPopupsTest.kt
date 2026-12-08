package ir.konkur.planner.v9

import ir.konkur.planner.data.AppPrefs
import ir.konkur.planner.data.AutoPopups
import org.junit.Assert.*
import org.junit.Test

/** v10 «پنجره‌های بازشو»: default on; off stops every auto-opening dialog / sheet; persisted in AppPrefs.flags; the suspect sheet falls back to a Home card */
class AutoPopupsTest {
    @Test fun switchStopsAutoPopupsOnly() {
        val a = AppPrefs()
        assertTrue("default on", AutoPopups.enabled(a))
        AutoPopups.ALL.forEach { assertTrue(it, AutoPopups.mayOpen(a, it)) }
        val off = AutoPopups.set(a, false)
        assertFalse(AutoPopups.enabled(off)); assertTrue(AutoPopups.FLAG in off.flags)
        AutoPopups.ALL.forEach { assertFalse(it, AutoPopups.mayOpen(off, it)) }
        assertTrue("tap-opened popups are not gated", AutoPopups.mayOpen(off, "tap"))
        assertTrue(AutoPopups.enabled(AutoPopups.set(off, true)))
        val root = listOf("src/main/java", "app/src/main/java").first { java.io.File(it).exists() }
        val vm = java.io.File(root, "ir/konkur/planner/ui/MainViewModel.kt").readText()
        val home = java.io.File(root, "ir/konkur/planner/ui/screens/HomeScreen.kt").readText()
        assertTrue(vm.contains("suspectPending = id") && home.contains("vm.suspectPending?.let"))
    }
}
