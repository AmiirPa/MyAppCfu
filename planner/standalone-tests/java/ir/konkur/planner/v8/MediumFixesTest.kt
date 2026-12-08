package ir.konkur.planner.v8

import ir.konkur.engine.UserProfile
import ir.konkur.planner.data.SoldierSettings
import ir.konkur.planner.ui.screens.logHeaderLine
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** v8b regressions for medium audit items (app side) */
class MediumFixesTest {
    /** audit high 1 (Soldier.kt:61-74): the user's سرباز settings reach profile.sarbaz, which the engine reads */
    @Test fun soldierSettingsReachTheEngine() {
        val s = SoldierSettings(classStart = 8 * 60, classEnd = 12 * 60 + 45, lastDayEnd = 11 * 60, schoolDays = setOf(3, 1, 2), wakeSchool = 6 * 60 + 15,
            leaveHome = 6 * 60, waitMinutes = 40, staysAtSchool = false)
        val p = ir.konkur.planner.data.Soldier.apply(UserProfile(), s)
        assertEquals(8 * 60, p.sarbaz.teachStart)
        assertEquals(12 * 60 + 45, p.sarbaz.teachEnd)
        assertEquals(11 * 60, p.sarbaz.wedTeachEnd)
        assertEquals(listOf(1, 2, 3), p.sarbaz.schoolDays)
        assertEquals(6 * 60 + 15, p.sarbaz.wakeSchool)
        assertEquals(5 * 60 + 30, p.sarbaz.wakeCommute)
        assertEquals(40, p.sarbaz.rideWaitMax)
        assertFalse(p.sarbaz.stayAtSchool)
    }

    /** audit LogScreen.kt:56: operator precedence hid the test count whenever pages were shown */
    @Test fun logHeaderShowsPagesAndTests() {
        assertEquals("h · ۱۲ صفحه · ۲۰ تست", logHeaderLine("h", 12, 20))
        assertEquals("h · ۲۰ تست", logHeaderLine("h", 0, 20))
        assertEquals("h · ۱۲ صفحه", logHeaderLine("h", 12, 0))
    }

    /** audit: AutoMirrored arrows were flipped twice in RTL (back pointed left; onboarding قبلی/بعدی swapped) */
    @Test fun autoMirroredArrowsNotFlippedTwice() {
        val comp = File("src/main/java/ir/konkur/planner/ui/components/Components.kt").readText()
        assertFalse(comp.contains("KeyboardArrowLeft, \"بازگشت\", Modifier.scale(scaleX = -1f"))
        val onb = File("src/main/java/ir/konkur/planner/ui/screens/OnboardingScreen.kt").readText()
        assertTrue(onb.contains("Icons.AutoMirrored.Filled.ArrowBack, null); Spacer(Modifier.width(6.dp)); AutoText(\"قبلی\")"))
        assertTrue(onb.contains("GradientButton(\"بعدی\", Modifier.weight(1f), Icons.AutoMirrored.Filled.ArrowForward)"))
    }
}
