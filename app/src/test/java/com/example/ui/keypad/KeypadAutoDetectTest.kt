package com.example.ui.keypad

import android.content.ComponentCallbacks2
import android.content.res.Configuration
import com.example.util.MemoryTrim
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * «حالت گوشی دکمه‌ای (هانوفر)»: منطق «خودکار» (بدون Android؛ فقط ثابت‌های Configuration که در زمان کامپایل جای‌گذاری می‌شوند).
 * خودکار روشن ⇐ کوچک‌ترین عرض < ۳۶۰dp یا KEYBOARD_12KEY یا NAVIGATION_DPAD.
 */
class KeypadAutoDetectTest {

    private val noKeys = Configuration.KEYBOARD_NOKEYS
    private val qwerty = Configuration.KEYBOARD_QWERTY
    private val noNav = Configuration.NAVIGATION_NONAV

    @Test
    fun hanofer5300_ldpi_240x320px_isAuto() {
        // ۲۴۰×۳۲۰ پیکسل در ldpi = ۳۲۰dp × ۴۲۶dp؛ کلید ۱۲تایی و D-pad
        assertTrue(autoKeypadWanted(320, 320, Configuration.KEYBOARD_12KEY, Configuration.NAVIGATION_DPAD))
    }

    @Test
    fun hanofer5300_mdpi_240dp_isAuto_evenWithoutKeysReported() {
        assertTrue(autoKeypadWanted(240, 240, noKeys, noNav))
    }

    @Test
    fun keypadOnly_onWidePhone_isAuto() {
        assertTrue(autoKeypadWanted(411, 411, Configuration.KEYBOARD_12KEY, noNav))
        assertTrue(autoKeypadWanted(411, 411, noKeys, Configuration.NAVIGATION_DPAD))
    }

    @Test
    fun normalPhone_isNotAuto() {
        assertFalse(autoKeypadWanted(360, 360, noKeys, noNav))
        assertFalse(autoKeypadWanted(411, 411, noKeys, noNav))
        assertFalse(autoKeypadWanted(411, 891, qwerty, noNav))
        // صفحهٔ لمسی بزرگ با trackball/wheel: نه
        assertFalse(autoKeypadWanted(411, 411, noKeys, Configuration.NAVIGATION_TRACKBALL))
    }

    @Test
    fun smallestWidth_winsOverCurrentWidth() {
        // گوشی ۳۲۰dp در حالت افقی (عرض فعلی ۴۲۶) باز هم «کوچک» است
        assertTrue(autoKeypadWanted(320, 426, noKeys, noNav))
        // تبلت در حالت چندپنجره‌ای باریک: کوچک‌ترین عرض ملاک است
        assertFalse(autoKeypadWanted(600, 300, noKeys, noNav))
        // smallestWidth نامعلوم (۰): عرض فعلی
        assertTrue(autoKeypadWanted(0, 300, noKeys, noNav))
        assertFalse(autoKeypadWanted(0, 0, noKeys, noNav))
    }

    @Test
    fun boundary_360_isNotAuto_359_is() {
        assertFalse(autoKeypadWanted(KEYPAD_AUTO_MAX_WIDTH_DP, KEYPAD_AUTO_MAX_WIDTH_DP, noKeys, noNav))
        assertTrue(autoKeypadWanted(KEYPAD_AUTO_MAX_WIDTH_DP - 1, KEYPAD_AUTO_MAX_WIDTH_DP - 1, noKeys, noNav))
    }

    @Test
    fun explicitOnOff_overrideAuto() {
        assertTrue(keypadActiveFor(KeypadMode.ON, 411, 411, noKeys, noNav))
        assertFalse(keypadActiveFor(KeypadMode.OFF, 240, 240, Configuration.KEYBOARD_12KEY, Configuration.NAVIGATION_DPAD))
        assertTrue(keypadActiveFor(KeypadMode.AUTO, 240, 240, noKeys, noNav))
        assertFalse(keypadActiveFor(KeypadMode.AUTO, 411, 411, noKeys, noNav))
    }

    @Test
    fun settingLabels_arePersian() {
        assertTrue(KeypadMode.AUTO.label == "خودکار" && KeypadMode.ON.label == "روشن" && KeypadMode.OFF.label == "خاموش")
    }

    @Suppress("DEPRECATION")
    @Test
    fun memoryTrim_levels() {
        // گوشی ۲ گیگ / حالت هانوفر: از RUNNING_MODERATE و UI_HIDDEN کش‌ها خالی می‌شوند
        assertTrue(MemoryTrim.shouldTrim(ComponentCallbacks2.TRIM_MEMORY_RUNNING_MODERATE, lowRamOrKeypad = true))
        assertTrue(MemoryTrim.shouldTrim(ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN, lowRamOrKeypad = true))
        // گوشی معمولی: فقط وقتی واقعاً کم است یا برنامه در پس‌زمینه است
        assertFalse(MemoryTrim.shouldTrim(ComponentCallbacks2.TRIM_MEMORY_RUNNING_MODERATE, lowRamOrKeypad = false))
        assertFalse(MemoryTrim.shouldTrim(ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN, lowRamOrKeypad = false))
        assertTrue(MemoryTrim.shouldTrim(ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW, lowRamOrKeypad = false))
        assertTrue(MemoryTrim.shouldTrim(ComponentCallbacks2.TRIM_MEMORY_BACKGROUND, lowRamOrKeypad = false))
        assertTrue(MemoryTrim.shouldTrim(ComponentCallbacks2.TRIM_MEMORY_COMPLETE, lowRamOrKeypad = false))
    }
}
