package ir.konkur.planner.notify

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** MyAppCfu 2026-12-22: «تنظیمات اعلان» — persistence round trip, defaults, presets and the custom layout */
class NotifPrefsTest {
    @Test fun defaultIsTheFourPartLayout() {
        val p = NotifPrefs()
        assertEquals(NotifPrefs.Layout.FOUR_PART, p.layout)
        val parts = p.parts()
        assertEquals(listOf(NotifPrefs.Part.NAME, NotifPrefs.Part.START, NotifPrefs.Part.LENGTH, NotifPrefs.Part.LEFT), parts.map { it.part })
        assertEquals(0, parts[0].row); assertEquals(NotifPrefs.Align.RIGHT, parts[0].align)
        // bottom row: start right, length center, remaining left
        assertEquals(listOf(NotifPrefs.Align.RIGHT, NotifPrefs.Align.CENTER, NotifPrefs.Align.LEFT), parts.drop(1).map { it.align })
        assertTrue(parts.drop(1).all { it.row == 1 })
    }

    @Test fun roundTripKeepsEverything() {
        val p = NotifPrefs(layout = NotifPrefs.Layout.CUSTOM,
            custom = listOf(NotifPrefs.PartSpec(NotifPrefs.Part.LEFT, true, 0, NotifPrefs.Align.CENTER, big = true),
                NotifPrefs.PartSpec(NotifPrefs.Part.NAME, true, 0, NotifPrefs.Align.RIGHT),
                NotifPrefs.PartSpec(NotifPrefs.Part.START, false, 1, NotifPrefs.Align.LEFT),
                NotifPrefs.PartSpec(NotifPrefs.Part.LENGTH, true, 1, NotifPrefs.Align.RIGHT)),
            font = "vazirmatn", size = 2, icon = "app", color = "app", lockScreen = "hide", headsUp = false, buttons = "primary",
            countdown = false, alert = mapOf("study" to "vibrate", "other" to "silent"), lengthAsRange = true)
        assertEquals(p, NotifPrefs.decode(p.encode()))
    }

    @Test fun garbageAndMissingFallBackToDefaults() {
        assertEquals(NotifPrefs(), NotifPrefs.decode(null))
        assertEquals(NotifPrefs(), NotifPrefs.decode("nonsense"))
        val p = NotifPrefs.decode("v=1;layout=NOPE;size=9;icon=x;alert=study:loud,break:silent")
        assertEquals(NotifPrefs.Layout.FOUR_PART, p.layout)
        assertEquals(2, p.size)
        assertEquals("subject", p.icon)
        assertEquals(mapOf("break" to "silent"), p.alert)
        assertEquals("sound", p.alertMode("study"))
    }

    @Test fun smallScreenGetsSmallTextButStaysChangeable() {
        assertEquals(0, NotifPrefs.defaults(true).size)
        assertEquals(1, NotifPrefs.defaults(false).size)
        // a stored choice wins over the small-screen default
        assertEquals(2, NotifPrefs.decode(NotifPrefs(size = 2).encode(), smallScreen = true).size)
        assertEquals(0, NotifPrefs.decode(null, smallScreen = true).size)
    }

    @Test fun customLayoutHasEveryPartOnceAndHidesWhatIsOff() {
        val n = NotifPrefs.normalized(listOf(NotifPrefs.PartSpec(NotifPrefs.Part.NAME, true, 5, NotifPrefs.Align.LEFT),
            NotifPrefs.PartSpec(NotifPrefs.Part.NAME, false, 0, NotifPrefs.Align.RIGHT)))
        assertEquals(4, n.size); assertEquals(NotifPrefs.Part.entries.toSet(), n.map { it.part }.toSet())
        assertEquals(1, n[0].row)   // rows are 0 / 1 only
        val p = NotifPrefs(layout = NotifPrefs.Layout.CUSTOM, custom = n)
        assertEquals(listOf(NotifPrefs.Part.NAME), p.parts().map { it.part })
    }

    @Test fun presetsAreDistinct() {
        val compact = NotifPrefs(layout = NotifPrefs.Layout.COMPACT).parts()
        assertTrue(compact.all { it.row == 1 })
        assertEquals(setOf(NotifPrefs.Part.NAME, NotifPrefs.Part.LEFT), compact.map { it.part }.toSet())
        val big = NotifPrefs(layout = NotifPrefs.Layout.BIG_COUNTDOWN).parts()
        assertTrue(big.first { it.part == NotifPrefs.Part.LEFT }.big)
        assertFalse(NotifPrefs(layout = NotifPrefs.Layout.MINIMAL).parts().any { it.part == NotifPrefs.Part.START })
        assertEquals(0.88f, NotifPrefs(size = 0).scale(), 0.001f)
    }
}
