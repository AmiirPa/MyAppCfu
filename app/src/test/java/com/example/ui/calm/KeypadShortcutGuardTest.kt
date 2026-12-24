package com.example.ui.calm

import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.ui.keypad.BlockKeypadShortcuts
import com.example.ui.keypad.KeypadKey
import com.example.ui.keypad.KeypadKeys
import com.example.ui.keypad.KeypadShortcutGuard
import com.example.ui.keypad.ReaderKey
import com.example.ui.keypad.RegisterReaderKeys
import com.example.ui.keypad.RegisterRootKeys
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Hanofer mode: the global number shortcuts (1-5 tabs, 6 memorize, 7 saved, 8 settings, 9 planner, 0/menu nav bar, * / # tabs)
 * work on the tab roots and list screens, but not inside a full-screen lesson, quiz or flashcards, or while a dialog is open.
 * The host below wires the same pieces CalmApp uses (RegisterRootKeys + rootKeyAction + KeypadRouteShortcutGuard), the lesson
 * registers reader keys like LessonReader, and the dialog locks like the app's dialogs/sheets.
 */
@RunWith(RobolectricTestRunner::class)
class KeypadShortcutGuardTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @After
    fun reset() {
        KeypadKeys.root = null
        KeypadKeys.reader = null
        KeypadKeys.typing = { false }
        KeypadShortcutGuard.reset()
    }

    private val globalKeys = listOf(
        KeyEvent.KEYCODE_1, KeyEvent.KEYCODE_2, KeyEvent.KEYCODE_3, KeyEvent.KEYCODE_4, KeyEvent.KEYCODE_5,
        KeyEvent.KEYCODE_6, KeyEvent.KEYCODE_7, KeyEvent.KEYCODE_8, KeyEvent.KEYCODE_9, KeyEvent.KEYCODE_0,
        KeyEvent.KEYCODE_STAR, KeyEvent.KEYCODE_POUND
    )

    private fun press(code: Int): Boolean {
        val handled = KeypadKeys.dispatch(KeyEvent(KeyEvent.ACTION_DOWN, code))
        KeypadKeys.dispatch(KeyEvent(KeyEvent.ACTION_UP, code))
        return handled
    }

    private var route by mutableStateOf<Route?>(null)
    private var dialog by mutableStateOf(false)
    private val got = mutableListOf<KeypadKey>()
    private val reader = mutableListOf<ReaderKey>()

    @Composable
    private fun Host() {
        KeypadRouteShortcutGuard(route)
        RegisterRootKeys(enabled = true, rtl = true, typing = { false }) { k ->
            if (rootKeyAction(k, CalmTab.SUBJECTS) == null) false else { got += k; true }
        }
        if (route is Route.Lesson) RegisterReaderKeys { reader += it; true }
        if (dialog) {
            BlockKeypadShortcuts()
            AlertDialog(onDismissRequest = { dialog = false }, confirmButton = { Text("باشد") }, text = { Text("پنجره") })
        }
    }

    private fun start() {
        rule.setContent { Host() }
        rule.waitForIdle()
    }

    @Test
    fun routeRuleBlocksOnlyFullScreenRoutes() {
        assertTrue(keypadShortcutsBlockedOn(Route.Lesson("l1")))
        assertTrue(keypadShortcutsBlockedOn(Route.Quiz(null)))
        assertTrue(keypadShortcutsBlockedOn(Route.Quiz("math")))
        assertTrue(keypadShortcutsBlockedOn(Route.Flashcards(null)))
        assertFalse(keypadShortcutsBlockedOn(null))
        assertFalse(keypadShortcutsBlockedOn(Route.Saved))
        assertFalse(keypadShortcutsBlockedOn(Route.Memorize(null)))
        assertFalse(keypadShortcutsBlockedOn(Route.Tool(ToolId.ADVANCED_SETTINGS)))
        assertFalse(keypadShortcutsBlockedOn(Route.Practice))
    }

    @Test
    fun shortcutsWorkOnTabRoots() {
        start()
        globalKeys.forEach { assertTrue("key $it on tab root", press(it)) }
        assertEquals(12, got.size)
        assertTrue(KeypadShortcutGuard.allowed)
        // a list screen under a tab is not full screen either
        route = Route.Saved
        rule.waitForIdle()
        assertTrue(press(KeyEvent.KEYCODE_1))
    }

    @Test
    fun shortcutsDoNotFireInsideALesson() {
        start()
        route = Route.Lesson("l1")
        rule.waitForIdle()
        assertFalse(KeypadShortcutGuard.allowed)
        listOf(KeyEvent.KEYCODE_1, KeyEvent.KEYCODE_3, KeyEvent.KEYCODE_7, KeyEvent.KEYCODE_9, KeyEvent.KEYCODE_0, KeyEvent.KEYCODE_SOFT_LEFT)
            .forEach { assertFalse("key $it in lesson", press(it)) }
        assertTrue(got.isEmpty())
        // the lesson's own keys still work
        assertTrue(press(KeyEvent.KEYCODE_2))
        assertTrue(press(KeyEvent.KEYCODE_8))
        assertTrue(press(KeyEvent.KEYCODE_4))
        assertTrue(press(KeyEvent.KEYCODE_6))
        assertTrue(press(KeyEvent.KEYCODE_5))
        assertEquals(listOf(ReaderKey.SCROLL_UP, ReaderKey.SCROLL_DOWN, ReaderKey.PREV, ReaderKey.NEXT, ReaderKey.CONFIRM), reader)
        assertTrue(got.isEmpty())
        // back to the tab root: shortcuts are back
        route = null
        rule.waitForIdle()
        assertTrue(KeypadShortcutGuard.allowed)
        assertTrue(press(KeyEvent.KEYCODE_1))
        assertEquals(listOf(KeypadKey.D1), got)
    }

    @Test
    fun shortcutsDoNotFireInsideAQuizOrFlashcards() {
        start()
        route = Route.Quiz(null)
        rule.waitForIdle()
        globalKeys.forEach { assertFalse("key $it in quiz", press(it)) }
        route = Route.Flashcards("math")
        rule.waitForIdle()
        globalKeys.forEach { assertFalse("key $it in flashcards", press(it)) }
        assertTrue(got.isEmpty())
    }

    @Test
    fun shortcutsDoNotFireWhileADialogIsOpen() {
        start()
        dialog = true
        rule.waitForIdle()
        assertFalse(KeypadShortcutGuard.allowed)
        globalKeys.forEach { assertFalse("key $it with dialog", press(it)) }
        assertTrue(got.isEmpty())
        dialog = false
        rule.waitForIdle()
        assertTrue(KeypadShortcutGuard.allowed)
        assertTrue(press(KeyEvent.KEYCODE_8))
        assertEquals(listOf(KeypadKey.D8), got)
    }
}
