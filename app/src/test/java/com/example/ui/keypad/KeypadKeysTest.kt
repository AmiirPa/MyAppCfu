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
    @After fun reset() { KeypadKeys.root = null; KeypadKeys.reader = null; KeypadKeys.typing = { false }; KeypadShortcutGuard.reset() }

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

    @Test
    fun aFullScreenLockStopsGlobalShortcutsButReaderKeysStillWork() {
        val got = mutableListOf<KeypadKey>()
        KeypadKeys.root = { got += it; true }
        val lock = Any()
        KeypadShortcutGuard.block(lock)
        assertFalse(KeypadShortcutGuard.allowed)
        // 1-9, 0, *, #, soft-left: not taken, so the screen itself gets them
        listOf(
            KeyEvent.KEYCODE_1, KeyEvent.KEYCODE_2, KeyEvent.KEYCODE_5, KeyEvent.KEYCODE_6, KeyEvent.KEYCODE_7,
            KeyEvent.KEYCODE_8, KeyEvent.KEYCODE_9, KeyEvent.KEYCODE_0, KeyEvent.KEYCODE_STAR, KeyEvent.KEYCODE_POUND,
            KeyEvent.KEYCODE_SOFT_LEFT
        ).forEach { code ->
            assertFalse("key $code", KeypadKeys.dispatch(down(code)))
            // holding it is not taken either
            assertFalse("repeat $code", KeypadKeys.dispatch(KeyEvent(0L, 0L, KeyEvent.ACTION_DOWN, code, 1)))
            KeypadKeys.dispatch(up(code))
        }
        assertTrue(got.isEmpty())
        // the lesson reader keeps its own keys: 2/8 scroll, 4/6 sections, 5 got-it
        val reader = mutableListOf<ReaderKey>()
        KeypadKeys.reader = { reader += it; true }
        assertTrue(KeypadKeys.dispatch(down(KeyEvent.KEYCODE_2)))
        assertTrue(KeypadKeys.dispatch(down(KeyEvent.KEYCODE_8)))
        assertTrue(KeypadKeys.dispatch(down(KeyEvent.KEYCODE_4)))
        assertTrue(KeypadKeys.dispatch(down(KeyEvent.KEYCODE_6)))
        assertTrue(KeypadKeys.dispatch(down(KeyEvent.KEYCODE_5)))
        assertEquals(
            listOf(ReaderKey.SCROLL_UP, ReaderKey.SCROLL_DOWN, ReaderKey.PREV, ReaderKey.NEXT, ReaderKey.CONFIRM),
            reader
        )
        // but not the global ones
        assertFalse(KeypadKeys.dispatch(down(KeyEvent.KEYCODE_9)))
        assertTrue(got.isEmpty())
        KeypadKeys.reader = null
        // lock released: shortcuts are back
        KeypadShortcutGuard.release(lock)
        assertTrue(KeypadShortcutGuard.allowed)
        assertTrue(KeypadKeys.dispatch(down(KeyEvent.KEYCODE_9)))
        assertEquals(listOf(KeypadKey.D9), got)
    }

    @Test
    fun guardIsAllowedOnlyWithNoLocks() {
        assertTrue(keypadShortcutsAllowed(0))
        assertFalse(keypadShortcutsAllowed(1))
        assertFalse(keypadShortcutsAllowed(3))
        val a = Any(); val b = Any()
        KeypadShortcutGuard.block(a); KeypadShortcutGuard.block(b)
        assertEquals(2, KeypadShortcutGuard.blockerCount)
        KeypadShortcutGuard.release(a)
        assertFalse(KeypadShortcutGuard.allowed)
        KeypadShortcutGuard.release(b)
        assertTrue(KeypadShortcutGuard.allowed)
    }
}
