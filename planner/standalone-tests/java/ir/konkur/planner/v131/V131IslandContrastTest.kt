package ir.konkur.planner.v131

import ir.konkur.planner.island.Island
import org.junit.Assert.*
import org.junit.Test

/** v13.1 (the user: «۱۴:۳۴» dark grey on black): every island text colour ≥ 4.5:1 — 16 palette colours + the grey «کار» × styles × themes × phases */
class V131IslandContrastTest {
    private val colors = listOf(0xFF00A07A, 0xFF0A87CC, 0xFF0E9A9A, 0xFF0FA052, 0xFF2F6BFF, 0xFF4E9A12, 0xFF5257E8, 0xFF7A5AF0, 0xFF8E44EC, 0xFFB58E00,
        0xFFB8641A, 0xFFC4512F, 0xFFCF33A8, 0xFFD07C00, 0xFFE0245E, 0xFFF0452A, 0xFF5E6B7E, 0xFF303030, 0xFFF5F5F5).map { it.toInt() }

    @Test fun everySubjectColourEveryStyleReadable() {
        val bad = ArrayList<String>()
        for (style in Island.Settings.STYLES) for (dark in listOf(true, false)) for (mode in Island.Settings.COLORS) for (ph in Island.Phase.values()) for (c in colors) {
            val bg = Island.background(style, dark)
            val fg = Island.textColor(ph, mode, c, 0xFF5257E8.toInt(), bg)
            val k = Island.contrast(fg, bg)
            if (k < 4.5) bad += "%s %s %s %s #%08X → %.2f".format(style, if (dark) "dark" else "light", mode, ph, c, k)
        }
        assertTrue(bad.take(10).joinToString("\n"), bad.isEmpty())
    }

    @Test fun colorisedNotificationKeepsWhiteTextReadable() {
        for (c in colors) assertTrue("#%08X".format(c), Island.contrast(0xFFFFFFFF.toInt(), Island.onWhite(c)) >= 4.5)
    }

    @Test fun hiddenWhenIdleOrPausedOrDismissed() {
        val on = Island.Settings(island = true)
        val ses = Island.Session(1, "کار", "کار", "", 0xFF5E6B7E.toInt(), 0L, 20 * 60_000L)
        val run = Island.reduce(Island.Model(), Island.Ev.Start(ses))
        assertFalse("idle", Island.visible(Island.Model(), on, true, false, false))
        assertFalse("paused", Island.visible(Island.reduce(run, Island.Ev.Pause(1000L)), on, true, false, false))
        val hidden = Island.reduce(run, Island.Ev.Hide)
        assertFalse("dismissed for the session", Island.visible(hidden, on, true, false, false))
        assertTrue("back next session", Island.visible(Island.reduce(hidden, Island.Ev.Start(ses.copy(blockId = 2))), on, true, false, false))
        assertFalse("switched off → never", Island.visible(run, on.copy(island = false), true, false, false))
    }

    @Test fun gestureStateMachine() {
        val slop = 8f
        assertEquals("single tap → expand", Island.Gesture.TAP, Island.gesture(2f, 3f, slop, false, false))
        assertEquals("tap during the morph (already expanding) is still a tap", Island.Gesture.TAP, Island.gesture(0f, 0f, slop, true, false))
        assertEquals("long-press → drag, never expand", Island.Gesture.DRAG_END, Island.gesture(1f, 1f, slop, false, true))
        assertEquals(Island.Gesture.SWIPE_UP, Island.gesture(3f, -40f, slop, false, false))
        assertEquals(Island.Gesture.SWIPE_SIDE, Island.gesture(90f, 10f, slop, false, false))
        assertEquals(Island.Gesture.NONE, Island.gesture(30f, 30f, slop, false, false))
        assertTrue("≥ 48dp target", 36f + 2 * 6f + Island.hitBelowDp(36f, 6f) >= 48f + 12f - 0.01f)
    }
}
