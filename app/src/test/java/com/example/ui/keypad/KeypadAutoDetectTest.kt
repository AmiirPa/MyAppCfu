package com.example.ui.keypad

import android.content.res.Configuration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** «حالت هانوفر»: تشخیص خودکار فقط برای اولین اجرا؛ بعد از آن انتخاب ذخیره‌شده حاکم است. */
class KeypadAutoDetectTest {
    private val noKeys = Configuration.KEYBOARD_NOKEYS
    private val noNav = Configuration.NAVIGATION_NONAV

    @Test
    fun hanofer5300IsDetectedAtAnyDensity() {
        // 240x320 px at mdpi (240dp) and at ldpi (320dp): the short side in pixels catches both
        assertTrue(autoKeypadWanted(240, 240, 240, noKeys, noNav))
        assertTrue(autoKeypadWanted(320, 320, 240, noKeys, noNav))
        // its keypad alone is enough too
        assertTrue(autoKeypadWanted(320, 320, 0, Configuration.KEYBOARD_12KEY, noNav))
        assertTrue(autoKeypadWanted(320, 320, 0, noKeys, Configuration.NAVIGATION_DPAD))
    }

    @Test
    fun ordinaryPhonesStayOff() {
        assertFalse(autoKeypadWanted(360, 360, 720, noKeys, noNav))
        assertFalse(autoKeypadWanted(411, 411, 1080, Configuration.KEYBOARD_QWERTY, noNav))
        // a 320dp phone with a normal-resolution screen is not a keypad phone
        assertFalse(autoKeypadWanted(320, 320, 480, noKeys, noNav))
        // a hidden D-pad (e.g. a slide-out keyboard closed) does not count
        assertFalse(autoKeypadWanted(360, 360, 720, noKeys, Configuration.NAVIGATION_DPAD, Configuration.NAVIGATIONHIDDEN_YES))
        // unknown sizes do not turn it on
        assertFalse(autoKeypadWanted(0, 0, 0, noKeys, noNav))
    }

    @Test
    fun theWidthLimitIs280dp() {
        assertTrue(autoKeypadWanted(280, 280, 0, noKeys, noNav))
        assertFalse(autoKeypadWanted(281, 281, 0, noKeys, noNav))
        assertTrue(autoKeypadWanted(0, 260, 0, noKeys, noNav))
    }

    @Test
    fun theUsersChoiceAlwaysWins() {
        assertTrue(keypadActiveFor(KeypadMode.ON, autoWanted = false))
        assertFalse(keypadActiveFor(KeypadMode.OFF, autoWanted = true))
        assertEquals(true, keypadActiveFor(KeypadMode.AUTO, autoWanted = true))
        assertEquals(false, keypadActiveFor(KeypadMode.AUTO, autoWanted = false))
    }
}
