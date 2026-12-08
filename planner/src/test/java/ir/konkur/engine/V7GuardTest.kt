package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

class V7GuardTest {
    private val H = 3600_000L
    private val own = "ir.konkur.planner"
    private val w = listOf(GuardRules.Window(10 * H, 11 * H, 1, "منطق"), GuardRules.Window(11 * H + 10 * 60_000, 12 * H, 2, "عربی"))
    private val s = GuardRules.State()
    private fun blocked(d: GuardRules.Decision) = d is GuardRules.Decision.Block

    @Test fun blockedAppDuringStudyOnly() {
        assertTrue(blocked(GuardRules.decide(10 * H + 5, "com.instagram.android", own, w, s)))
        assertFalse("break is free", blocked(GuardRules.decide(11 * H + 5 * 60_000, "com.instagram.android", own, w, s)))
        assertFalse("before the plan", blocked(GuardRules.decide(9 * H, "com.instagram.android", own, w, s)))
        assertTrue(blocked(GuardRules.decide(11 * H + 20 * 60_000, "com.openai.chatgpt", own, w, s)))
    }
    @Test fun prefilledList() {
        listOf("com.instagram.android", "com.twitter.android", "org.telegram.messenger", "org.thunderdog.challegram", "org.telegram.plus",
            "com.openai.chatgpt", "com.google.android.apps.bard").forEach { assertTrue(it, it in GuardRules.DEFAULT_APPS) }
    }
    @Test fun alwaysAllowed() {
        listOf("com.samsung.android.dialer", "com.samsung.android.messaging", "com.sec.android.app.clockpackage", own).forEach {
            assertFalse(it, blocked(GuardRules.decide(10 * H + 5, it, own, w, s.copy(apps = s.apps + it, hard = true))))
        }
    }
    @Test fun webVersions() {
        assertTrue(blocked(GuardRules.decide(10 * H + 5, "com.android.chrome", own, w, s, url = "https://www.instagram.com/explore")))
        assertTrue(blocked(GuardRules.decide(10 * H + 5, "com.sec.android.app.sbrowser", own, w, s, url = "web.telegram.org/k/")))
        assertTrue(blocked(GuardRules.decide(10 * H + 5, "com.android.chrome", own, w, s, url = "m.x.com")))
        assertTrue(blocked(GuardRules.decide(10 * H + 5, "com.android.chrome", own, w, s, url = "chatgpt.com")))
        assertFalse(blocked(GuardRules.decide(10 * H + 5, "com.android.chrome", own, w, s, url = "https://www.roshd.ir/book")))
        assertFalse("x.com must not match box.com", blocked(GuardRules.decide(10 * H + 5, "com.android.chrome", own, w, s, url = "box.com")))
        assertFalse("search text is not a URL", blocked(GuardRules.decide(10 * H + 5, "com.android.chrome", own, w, s, url = "instagram login help")))
    }
    @Test fun settingsGuardOnlyInHardMode() {
        val labels = listOf("برنامه‌ریز کنکور انسانی", "Konkur Planner")
        val k = GuardRules.classifySettings("com.android.settings", listOf("Konkur Planner", "Force stop", "Uninstall"), labels, "قفل تمرکز کنکور")
        assertEquals(GuardRules.SettingsKind.APP_INFO_SELF, k)
        assertFalse(blocked(GuardRules.decide(10 * H + 5, "com.android.settings", own, w, s, settings = k)))
        assertTrue(blocked(GuardRules.decide(10 * H + 5, "com.android.settings", own, w, s.copy(hard = true), settings = k)))
        assertFalse("break", blocked(GuardRules.decide(11 * H + 1, "com.android.settings", own, w, s.copy(hard = true), settings = k)))
        assertEquals(GuardRules.SettingsKind.DEVICE_ADMIN, GuardRules.classifySettings("com.android.settings", listOf("Device admin apps"), labels, "x"))
        assertEquals(GuardRules.SettingsKind.ACCESSIBILITY_SELF, GuardRules.classifySettings("com.android.settings", listOf("Installed apps", "Konkur Planner"), labels, "قفل تمرکز کنکور"))
        assertEquals(GuardRules.SettingsKind.WELLBEING, GuardRules.classifySettings("com.google.android.apps.wellbeing", listOf("x"), labels, "y"))
        assertEquals(GuardRules.SettingsKind.OTHER, GuardRules.classifySettings("com.android.settings", listOf("Wi-Fi", "Bluetooth"), labels, "قفل تمرکز کنکور"))
        assertTrue(blocked(GuardRules.decide(10 * H + 5, "com.android.settings", own, w, s.copy(hard = true),
            settings = GuardRules.SettingsKind.DEVICE_ADMIN)))
        assertFalse("other settings stay usable", blocked(GuardRules.decide(10 * H + 5, "com.android.settings", own, w, s.copy(hard = true), settings = GuardRules.SettingsKind.OTHER)))
    }
    @Test fun exitsAndFreePass() {
        val day = 100L
        val e = GuardRules.exits(s, day)
        assertTrue(e.freePass); assertEquals(2, e.freePassLeft); assertEquals(30, e.holdSeconds)
        var st = GuardRules.useFreePass(s, 10 * H, day)!!
        assertFalse("free pass lets the app through", blocked(GuardRules.decide(10 * H + 60_000, "com.instagram.android", own, w, st)))
        assertTrue("…for 5 minutes only", blocked(GuardRules.decide(10 * H + 6 * 60_000, "com.instagram.android", own, w, st)))
        st = GuardRules.useFreePass(st, 10 * H + 7 * 60_000, day)!!
        assertNull("limit per day", GuardRules.useFreePass(st, 10 * H + 20 * 60_000, day))
        assertNotNull("new day", GuardRules.useFreePass(st, 10 * H + 20 * 60_000, day + 1))
        val hard = GuardRules.exits(s.copy(hard = true), day)
        assertFalse(hard.freePass); assertFalse(hard.exitButton); assertEquals(0, hard.holdSeconds)
        assertNull(GuardRules.useFreePass(s.copy(hard = true), 10 * H, day))
        assertTrue("free pass ignored in hard mode", blocked(GuardRules.decide(10 * H + 60_000, "com.instagram.android", own, w, st.copy(hard = true))))
    }
    @Test fun hardModeCooldown() {
        val t0 = 9 * H
        var st = GuardRules.setHard(s, true, t0)
        assertTrue("turning on is immediate", st.hard)
        st = GuardRules.setHard(st, false, t0)
        assertTrue("off waits", st.hard); assertEquals(1, st.pending.size)
        assertTrue(GuardRules.applyDue(st, t0 + 23 * H, emptyList()).hard)
        val ws = listOf(GuardRules.Window(t0 + 24 * H, t0 + 25 * H, 9, "x"))
        assertTrue("never inside a block", GuardRules.applyDue(st, t0 + 24 * H + 60_000, ws).hard)
        assertFalse("after 24h, outside a block", GuardRules.applyDue(st, t0 + 25 * H + 1, ws).hard)
        // list edits
        st = GuardRules.setHard(s, true, t0)
        val e = GuardRules.editList(st, st.apps - "com.instagram.android" + "com.new.app", st.domains, t0)
        assertTrue("removal waits", "com.instagram.android" in e.apps)
        assertTrue("addition is immediate", "com.new.app" in e.apps)
        assertFalse(GuardRules.applyDue(e, t0 + 24 * H + 1, emptyList()).apps.contains("com.instagram.android"))
        val notHard = GuardRules.editList(s, s.apps - "com.instagram.android", s.domains, t0)
        assertFalse("not locked: immediate", "com.instagram.android" in notHard.apps)
        // the blocker switch itself cannot be turned off around the lock
        val hardOn = GuardRules.setHard(s, true, t0)
        val off = GuardRules.setEnabled(hardOn, false, t0)
        assertTrue("switching the blocker off waits too", off.enabled)
        assertTrue("still on inside a block after 24 h", GuardRules.applyDue(off, t0 + 24 * H + 60_000, ws).enabled)
        assertFalse("off after 24 h outside a block", GuardRules.applyDue(off, t0 + 25 * H + 1, ws).enabled)
        assertFalse("not locked: immediate", GuardRules.setEnabled(s, false, t0).enabled)
        // turning on again cancels a pending off
        assertTrue(GuardRules.setHard(GuardRules.setHard(st, false, t0), true, t0 + H).pending.none { it.kind == "hard_off" })
    }
    @Test fun statsNeverShame() {
        var d = GuardRules.DayStat()
        assertTrue(GuardRules.reportLine(d).isNotBlank())
        d = GuardRules.countReturn(GuardRules.countAttempt(GuardRules.countAttempt(d, "a"), "a"))
        assertEquals(2, d.attempts); assertEquals(5, d.minutesSaved)
        val l = GuardRules.reportLine(d)
        WarningLadder.BANNED.forEach { assertFalse(l.contains(it)) }
    }
}
