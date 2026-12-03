package com.example.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class StudyWidgetLogicTest {

    @Test
    fun jalaliHeaderDate_formatsWithPersianDigitsAndValidMonth() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tehran"))
        cal.set(2026, Calendar.DECEMBER, 3, 15, 18, 0)
        val formatted = WidgetTextRenderer.formatJalaliHeaderDate(cal)
        assertTrue("Expected Jalali month آذر in '$formatted'", formatted.contains("آذر"))
        assertTrue("Expected Persian day ۱۲ in '$formatted'", formatted.contains("۱۲"))
        assertTrue("Expected Persian time ۱۵:۱۸ in '$formatted'", formatted.contains("۱۵:۱۸"))
    }

    @Test
    fun widgetFontChoices_pointToValidNonZeroFontResources() {
        assertTrue(WidgetFontChoice.entries.size >= 4)
        WidgetFontChoice.entries.forEach { choice ->
            assertTrue(choice.persianTitle.isNotBlank())
            assertTrue(choice.regularRes != 0)
            assertTrue(choice.mediumRes != 0)
            assertTrue(choice.boldRes != 0)
        }
    }

    @Test
    fun widgetThemesAndScales_haveDistinctPresets() {
        assertEquals(4, WidgetThemeStyle.entries.size)
        assertEquals(3, WidgetTextScale.entries.size)
        assertEquals(3, WidgetDisplayMode.entries.size)
    }
}
