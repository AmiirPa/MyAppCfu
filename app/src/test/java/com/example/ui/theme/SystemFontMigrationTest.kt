package com.example.ui.theme

import com.example.ui.calm.reading.ArabicFontChoice
import com.example.ui.calm.reading.ArabicFontConfig
import com.example.ui.calm.reading.CustomArabicFont
import com.example.widget.WidgetFontChoice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** v58.3: the phone font is the default everywhere; the one-time switch keeps a chosen imported font. */
class SystemFontMigrationTest {

    @Test
    fun defaults_are_the_phone_font() {
        assertEquals(BuiltInFontPreset.SYSTEM, BuiltInFontPreset.DEFAULT)
        assertTrue(BuiltInFontPreset.SYSTEM.isSystem)
        assertEquals(ArabicFontPreset.SYSTEM, ArabicFontPreset.DEFAULT)
        assertEquals(ArabicFontChoice.FOLLOW_APP, ArabicFontChoice.DEFAULT)
        assertTrue(ArabicFontChoice.FOLLOW_APP in ArabicFontChoice.builtIns)
        assertEquals(WidgetFontChoice.FOLLOW_APP, WidgetFontChoice.DEFAULT)
        assertFalse(ArabicFontConfig().quranFontForVerses)
        // nothing removed: every former option is still there
        listOf("VAZIRMATN", "ESTEDAD", "SHABNAM", "NOON").forEach { n -> assertTrue(n, BuiltInFontPreset.entries.any { it.name == n }) }
        listOf("SCHEHERAZADE_NEW", "AMIRI", "NOTO_NASKH", "LATEEF", "HARMATTAN", "MARKAZI", "AMIRI_QURAN", "SYSTEM", "CUSTOM")
            .forEach { n -> assertTrue(n, ArabicFontChoice.entries.any { it.name == n }) }
        listOf("IRANSANSX", "VAZIRMATN", "IRANYEKANX", "ESTEDAD", "SHABNAM").forEach { n -> assertTrue(n, WidgetFontChoice.entries.any { it.name == n }) }
        assertTrue(ArabicFontPreset.entries.any { it.name == "SCHEHERAZADE" })
    }

    @Test
    fun builtIn_arabic_choice_and_verse_switch_are_reset() {
        val before = ArabicFontConfig(ArabicFontChoice.SCHEHERAZADE_NEW, emptyList(), null, 1.3f, true)
        val after = SystemFontMigration.migratedArabic(before) { true }
        assertEquals(ArabicFontChoice.FOLLOW_APP, after.choice)
        assertFalse(after.quranFontForVerses)
        assertEquals("the Arabic size is not a font choice and stays", 1.3f, after.textScale, 0.0001f)
    }

    @Test
    fun selected_imported_font_is_kept_and_no_import_is_dropped() {
        val f = CustomArabicFont("a1", "MyNaskh", "/data/fonts/arabic_custom_a1.ttf")
        val g = CustomArabicFont("b2", "Kufi", "/data/fonts/arabic_custom_b2.ttf")
        val chosen = ArabicFontConfig(ArabicFontChoice.CUSTOM, listOf(f, g), "a1", 1.12f, true)
        val kept = SystemFontMigration.migratedArabic(chosen) { true }
        assertEquals(ArabicFontChoice.CUSTOM, kept.choice)
        assertEquals("a1", kept.selectedCustomId)
        assertEquals(2, kept.customFonts.size)
        assertFalse(kept.quranFontForVerses)

        // the chosen file is gone: back to the app font, the list itself stays
        val missing = SystemFontMigration.migratedArabic(chosen) { false }
        assertEquals(ArabicFontChoice.FOLLOW_APP, missing.choice)
        assertEquals(2, missing.customFonts.size)

        // a built-in was chosen but fonts were imported: they stay in the list
        val other = SystemFontMigration.migratedArabic(chosen.selectBuiltIn(ArabicFontChoice.AMIRI)) { true }
        assertEquals(ArabicFontChoice.FOLLOW_APP, other.choice)
        assertEquals(2, other.customFonts.size)
    }
}
