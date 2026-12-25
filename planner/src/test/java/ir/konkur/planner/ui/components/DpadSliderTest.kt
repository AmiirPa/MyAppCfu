package ir.konkur.planner.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** M8: one D-pad press moves a planner slider by one tick (stepped) or 5 % (continuous), clamped, RTL-aware. */
class DpadSliderTest {
    @Test fun steppedSlider_movesOneTick() {
        // 0.85..1.3 with 8 steps -> 9 intervals of 0.05
        assertEquals(0.90f, DpadSlider.step(0.85f, 0.85f..1.3f, 8, towardsEnd = true), 1e-4f)
        assertEquals(1.25f, DpadSlider.step(1.3f, 0.85f..1.3f, 8, towardsEnd = false), 1e-4f)
    }

    @Test fun continuousSlider_movesFivePercent() {
        assertEquals(55f, DpadSlider.step(50f, 0f..100f, 0, towardsEnd = true), 1e-4f)
        assertEquals(0.45f, DpadSlider.step(0.5f, 0f..1f, 0, towardsEnd = false), 1e-4f)
    }

    @Test fun clampedAtTheEnds() {
        assertEquals(100f, DpadSlider.step(99f, 0f..100f, 0, towardsEnd = true), 1e-4f)
        assertEquals(0f, DpadSlider.step(1f, 0f..100f, 0, towardsEnd = false), 1e-4f)
    }

    @Test fun rtl_flipsDirection() {
        assertTrue(DpadSlider.towardsEnd(isRightKey = true, rtl = false))
        assertFalse(DpadSlider.towardsEnd(isRightKey = true, rtl = true))
        assertTrue(DpadSlider.towardsEnd(isRightKey = false, rtl = true))
    }
}
