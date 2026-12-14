package com.example.ui.keypad

import android.view.KeyEvent
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** «حالت گوشی دکمه‌ای (هانوفر)»: پخش کلیدهای سخت‌افزاری (۰ تا ۹، * #، منو، D-pad داخل درس). */
@RunWith(RobolectricTestRunner::class)
class KeypadKeysTest {

    @After
    fun tearDown() {
        KeypadKeys.root = null
        KeypadKeys.reader = null
        KeypadKeys.typing = { false }
    }

    private fun down(code: Int) = KeyEvent(KeyEvent.ACTION_DOWN, code)
    private fun up(code: Int) = KeyEvent(KeyEvent.ACTION_UP, code)

    @Test
    fun modeOff_noKeysConsumed() {
        KeypadKeys.root = null
        assertFalse(KeypadKeys.dispatch(down(KeyEvent.KEYCODE_1)))
        assertFalse(KeypadKeys.enabled)
    }

    @Test
    fun digits1to9_reachRoot() {
        val got = mutableListOf<KeypadKey>()
        KeypadKeys.root = { got += it; true }
        val codes = listOf(
            KeyEvent.KEYCODE_1, KeyEvent.KEYCODE_2, KeyEvent.KEYCODE_3, KeyEvent.KEYCODE_4, KeyEvent.KEYCODE_5,
            KeyEvent.KEYCODE_6, KeyEvent.KEYCODE_7, KeyEvent.KEYCODE_8, KeyEvent.KEYCODE_9,
            KeyEvent.KEYCODE_0, KeyEvent.KEYCODE_STAR, KeyEvent.KEYCODE_POUND, KeyEvent.KEYCODE_SOFT_LEFT
        )
        codes.forEach { c ->
            assertTrue(KeypadKeys.dispatch(down(c)))
            KeypadKeys.dispatch(up(c))
        }
        assertEquals(
            listOf(
                KeypadKey.D1, KeypadKey.D2, KeypadKey.D3, KeypadKey.D4, KeypadKey.D5,
                KeypadKey.D6, KeypadKey.D7, KeypadKey.D8, KeypadKey.D9,
                KeypadKey.D0, KeypadKey.STAR, KeypadKey.POUND, KeypadKey.MENU
            ),
            got
        )
    }

    @Test
    fun whileTyping_keysPassThrough() {
        KeypadKeys.root = { true }
        KeypadKeys.typing = { true }
        assertFalse(KeypadKeys.dispatch(down(KeyEvent.KEYCODE_5)))
    }

    @Test
    fun insideLesson_readerGetsSectionKeys_rtl() {
        val got = mutableListOf<ReaderKey>()
        KeypadKeys.root = { false }
        KeypadKeys.rtl = true
        KeypadKeys.reader = { got += it; true }
        listOf(KeyEvent.KEYCODE_6, KeyEvent.KEYCODE_4, KeyEvent.KEYCODE_5, KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT).forEach {
            assertTrue(KeypadKeys.dispatch(down(it))); KeypadKeys.dispatch(up(it))
        }
        // RTL: ← = بخش بعدی، → = بخش قبلی
        assertEquals(listOf(ReaderKey.NEXT, ReaderKey.PREV, ReaderKey.CONFIRM, ReaderKey.NEXT, ReaderKey.PREV), got)
    }

    @Test
    fun dpadUpDown_scrollLessonOnlyAsFallback() {
        val got = mutableListOf<ReaderKey>()
        KeypadKeys.root = { false }
        // D-pad ↑/↓ خودش به فوکوس می‌رود (dispatch آن را نمی‌گیرد)…
        assertFalse(KeypadKeys.dispatch(down(KeyEvent.KEYCODE_DPAD_DOWN)))
        // …و فقط اگر فوکوس جایی نرفت، داخل درس متن پیمایش می‌شود
        assertFalse(KeypadKeys.dispatchFallback(down(KeyEvent.KEYCODE_DPAD_DOWN)))
        KeypadKeys.reader = { got += it; true }
        assertTrue(KeypadKeys.dispatchFallback(down(KeyEvent.KEYCODE_DPAD_DOWN)))
        assertTrue(KeypadKeys.dispatchFallback(down(KeyEvent.KEYCODE_DPAD_UP)))
        assertFalse(KeypadKeys.dispatchFallback(up(KeyEvent.KEYCODE_DPAD_UP)))
        assertEquals(listOf(ReaderKey.SCROLL_DOWN, ReaderKey.SCROLL_UP), got)
    }
}
