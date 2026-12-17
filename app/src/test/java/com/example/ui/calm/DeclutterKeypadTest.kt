package com.example.ui.calm

import com.example.ui.keypad.KeypadKey
import com.example.ui.keypad.keypadShortcutHelp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** «حالت هانوفر» shortcuts follow the 5-tab bar order (clean-ui): ۱ امروز، ۲ برنامه‌ریز، ۳ درس‌ها، ۴ تمرین، ۵ من. */
class DeclutterKeypadTest {

    @Test
    fun digitsGoToTheFiveTabsInBarOrder() {
        for (from in CalmTab.entries) {
            assertEquals(RootKeyAction.Tab(CalmTab.TODAY), rootKeyAction(KeypadKey.D1, from))
            assertEquals(RootKeyAction.Tab(CalmTab.PLANNER), rootKeyAction(KeypadKey.D2, from))
            assertEquals(RootKeyAction.Tab(CalmTab.SUBJECTS), rootKeyAction(KeypadKey.D3, from))
            assertEquals(RootKeyAction.Tab(CalmTab.PRACTICE), rootKeyAction(KeypadKey.D4, from))
            assertEquals(RootKeyAction.Tab(CalmTab.ME), rootKeyAction(KeypadKey.D5, from))
            assertEquals(RootKeyAction.FocusNavBar, rootKeyAction(KeypadKey.D0, from))
            assertEquals(RootKeyAction.FocusNavBar, rootKeyAction(KeypadKey.MENU, from))
        }
    }

    @Test
    fun starAndPoundStepThroughTabs() {
        assertEquals(RootKeyAction.Consumed, rootKeyAction(KeypadKey.STAR, CalmTab.TODAY))
        assertEquals(RootKeyAction.Tab(CalmTab.TODAY), rootKeyAction(KeypadKey.STAR, CalmTab.PLANNER))
        assertEquals(RootKeyAction.Tab(CalmTab.PLANNER), rootKeyAction(KeypadKey.STAR, CalmTab.SUBJECTS))
        assertEquals(RootKeyAction.Tab(CalmTab.PLANNER), rootKeyAction(KeypadKey.POUND, CalmTab.TODAY))
        assertEquals(RootKeyAction.Tab(CalmTab.PRACTICE), rootKeyAction(KeypadKey.POUND, CalmTab.SUBJECTS))
        assertEquals(RootKeyAction.Tab(CalmTab.ME), rootKeyAction(KeypadKey.POUND, CalmTab.PRACTICE))
        assertEquals(RootKeyAction.Consumed, rootKeyAction(KeypadKey.POUND, CalmTab.ME))
    }

    @Test
    fun keys6to9OpenTheSameScreensAsTouch() {
        CalmTab.entries.forEach { from ->
            assertEquals(RootKeyAction.Open(CalmTab.PRACTICE, Route.Memorize(null)), rootKeyAction(KeypadKey.D6, from))
            assertEquals(RootKeyAction.Open(CalmTab.ME, Route.Saved), rootKeyAction(KeypadKey.D7, from))
            assertEquals(RootKeyAction.Open(CalmTab.ME, Route.Tool(ToolId.ADVANCED_SETTINGS)), rootKeyAction(KeypadKey.D8, from))
            assertEquals(RootKeyAction.StudySession, rootKeyAction(KeypadKey.D9, from))
        }
    }

    @Test
    fun arrowsAreLeftToFocus() {
        listOf(KeypadKey.LEFT, KeypadKey.RIGHT).forEach {
            assertNull(it.name, rootKeyAction(it, CalmTab.TODAY))
        }
    }

    @Test
    fun helpListNamesTheNewTabs() {
        val help = keypadShortcutHelp.toMap()
        assertEquals("امروز", help["۱"])
        assertEquals("برنامه‌ریز", help["۲"])
        assertEquals("درس‌ها", help["۳"])
        assertEquals("تمرین", help["۴"])
        assertEquals("من", help["۵"])
        assertTrue(keypadShortcutHelp.none { (_, v) -> v == "ابزارها" || v == "برنامه‌ی امروز" || v == "دروس" })
    }
}
