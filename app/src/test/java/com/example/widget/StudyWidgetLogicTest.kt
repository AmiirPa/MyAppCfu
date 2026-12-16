package com.example.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
        assertTrue(WidgetFontChoice.entries.size >= 5)
        // v58.3: «همان فونت برنامه» (default) and «فونت گوشی» use no bundled file; every bundled choice still has one
        assertEquals(WidgetFontChoice.FOLLOW_APP, WidgetFontChoice.DEFAULT)
        assertTrue(WidgetFontChoice.entries.count { it.isBundled } >= 5)
        WidgetFontChoice.entries.filter { it.isBundled }.forEach { choice ->
            assertTrue(choice.persianTitle.isNotBlank())
            assertTrue(choice.regularRes != 0)
            assertTrue(choice.mediumRes != 0)
            assertTrue(choice.boldRes != 0)
        }
    }

    @Test
    fun widgetThemesAndScales_haveDistinctPresets() {
        assertEquals(6, WidgetThemeStyle.entries.size)
        assertEquals(3, WidgetTextScale.entries.size)
        assertEquals(3, WidgetDisplayMode.entries.size)
    }

    @Test
    fun autoSystemTheme_adaptsToDarkAmoledAndLightModes() {
        val darkAmoled = WidgetThemeStyle.AUTO_SYSTEM.resolve(isDarkMode = true, preferAmoled = true)
        assertEquals(WidgetThemeStyle.AMOLED_BLACK, darkAmoled.style)
        assertFalse(darkAmoled.isLightSurface)

        val darkSlate = WidgetThemeStyle.AUTO_SYSTEM.resolve(isDarkMode = true, preferAmoled = false)
        assertEquals(WidgetThemeStyle.MIDNIGHT_SLATE, darkSlate.style)
        assertFalse(darkSlate.isLightSurface)

        val light = WidgetThemeStyle.AUTO_SYSTEM.resolve(isDarkMode = false, preferAmoled = true)
        assertEquals(WidgetThemeStyle.MINIMAL_LIGHT, light.style)
        assertTrue(light.isLightSurface)
    }

    @Test
    fun allResolvedThemes_maintainHighContrastInLightAndDarkModes() {
        val modes = listOf(
            true to true,
            true to false,
            false to false
        )
        WidgetThemeStyle.entries.forEach { style ->
            modes.forEach { (isDark, amoled) ->
                val resolved = style.resolve(isDarkMode = isDark, preferAmoled = amoled)
                val titleContrast = WidgetTextRenderer.contrastRatio(
                    resolved.primaryTextColor,
                    resolved.innerSurfaceColor
                )
                val subtitleContrast = WidgetTextRenderer.contrastRatio(
                    resolved.secondaryTextColor,
                    resolved.innerSurfaceColor
                )
                val ctaContrast = WidgetTextRenderer.contrastRatio(
                    resolved.accentTextColor,
                    resolved.accentColor
                )
                assertTrue(
                    "${resolved.style} primary contrast too low: $titleContrast",
                    titleContrast >= 7.0
                )
                assertTrue(
                    "${resolved.style} secondary contrast too low: $subtitleContrast",
                    subtitleContrast >= 4.5
                )
                assertTrue(
                    "${resolved.style} CTA button contrast too low: $ctaContrast",
                    ctaContrast >= 4.5
                )
            }
        }
    }
}
