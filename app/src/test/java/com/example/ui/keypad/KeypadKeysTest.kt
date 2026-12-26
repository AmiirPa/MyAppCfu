package com.example.ui.keypad

import android.view.KeyEvent
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** «حالت هانوفر»: کلیدهای عددی فقط وقتی حالت روشن است و کاربر تایپ نمی‌کند گرفته می‌شوند؛ ↑/↓ داخل درس متن را می‌برند. */
@RunWith(RobolectricTestRunner::class)
class KeypadKeysTest {
    @After fun reset() { KeypadKeys.root = null; KeypadKeys.reader = null; KeypadKeys.typing = { false } }

    private fun down(code: Int) = KeyEvent(KeyEvent.ACTION_DOWN, code)
    private fun up(code: Int) = KeyEvent(KeyEvent.ACTION_UP, code)

    @Test
    fun offModeLeavesEveryKeyAlone() {
        KeypadKeys.root = null
        assertFalse(KeypadKeys.dispatch(down(KeyEvent.KEYCODE_1)))
        assertFalse(KeypadKeys.enabled)
        assertFalse(KeypadKeys.dispatchFallback(down(KeyEvent.KEYCODE_DPAD_DOWN)))
    }

    @Test
    fun digitsReachTheRootAndAreNotTakenWhileTyping() {
        val got = mutableListOf<KeypadKey>()
        KeypadKeys.root = { got += it; true }
        assertTrue(KeypadKeys.dispatch(down(KeyEvent.KEYCODE_9)))
        assertTrue(KeypadKeys.dispatch(up(KeyEvent.KEYCODE_9)))
        assertEquals(listOf(KeypadKey.D9), got)
        KeypadKeys.typing = { true }
        assertFalse(KeypadKeys.dispatch(down(KeyEvent.KEYCODE_2)))
        assertEquals(listOf(KeypadKey.D9), got)
    }

    @Test
    fun softLeftIsMenuAndDpadUpDownScrollTheLesson() {
        val got = mutableListOf<KeypadKey>()
        KeypadKeys.root = { got += it; true }
        assertTrue(KeypadKeys.dispatch(down(KeyEvent.KEYCODE_SOFT_LEFT)))
        assertEquals(KeypadKey.MENU, got.last())
        val reader = mutableListOf<ReaderKey>()
        KeypadKeys.reader = { reader += it; true }
        assertTrue(KeypadKeys.dispatchFallback(down(KeyEvent.KEYCODE_DPAD_DOWN)))
        assertTrue(KeypadKeys.dispatchFallback(down(KeyEvent.KEYCODE_DPAD_UP)))
        assertEquals(listOf(ReaderKey.SCROLL_DOWN, ReaderKey.SCROLL_UP), reader)
        // OK / center is left to Compose focus (clicks the focused button)
        assertFalse(KeypadKeys.dispatch(down(KeyEvent.KEYCODE_DPAD_CENTER)))
    }
}
