package com.example.ui.calm.reading

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** ذخیرهٔ تنظیم فونت عربی + بررسی فایل فونت دلخواه (سرآیند و حروف عربی). */
class ArabicFontConfigTest {

    @Test
    fun defaults_when_nothing_saved() {
        val c = ArabicFontConfig.load(MapKeyValueStore())
        assertEquals(ArabicFontChoice.SCHEHERAZADE_NEW, c.choice)
        assertEquals(ArabicFontConfig.DEFAULT_SCALE, c.textScale, 0.0001f)
        assertTrue(c.quranFontForVerses)
    }

    @Test
    fun save_and_load_round_trip() {
        val kv = MapKeyValueStore()
        val c = ArabicFontConfig(ArabicFontChoice.CUSTOM, "/data/fonts/a.ttf", "MyNaskh.ttf", 1.4f, false)
        ArabicFontConfig.save(kv, c)
        assertEquals(c, ArabicFontConfig.load(kv))
        ArabicFontConfig.save(kv, c.copy(choice = ArabicFontChoice.AMIRI, customPath = null, customName = null))
        val back = ArabicFontConfig.load(kv)
        assertEquals(ArabicFontChoice.AMIRI, back.choice)
        assertEquals(null, back.customPath)
    }

    @Test
    fun scale_is_clamped_and_unknown_choice_falls_back() {
        val kv = MapKeyValueStore(hashMapOf(ArabicFontConfig.K_SCALE to 9f, ArabicFontConfig.K_CHOICE to "gone_font"))
        val c = ArabicFontConfig.load(kv)
        assertEquals(ArabicFontConfig.MAX_SCALE, c.textScale, 0.0001f)
        assertEquals(ArabicFontChoice.DEFAULT, c.choice)
    }

    @Test
    fun custom_without_file_falls_back_safely() {
        val c = ArabicFontConfig(ArabicFontChoice.CUSTOM, "/missing.ttf", "x")
        assertEquals(ArabicFontChoice.DEFAULT, c.effectiveChoice(customFileExists = false))
        assertEquals(ArabicFontChoice.CUSTOM, c.effectiveChoice(customFileExists = true))
        assertEquals(ArabicFontChoice.DEFAULT, ArabicFontConfig(ArabicFontChoice.CUSTOM, null).effectiveChoice(true))
    }

    private fun font(name: String): File {
        val candidates = listOf(File("src/main/res/font/$name"), File("app/src/main/res/font/$name"))
        return candidates.first { it.exists() }
    }

    @Test
    fun bundled_arabic_fonts_pass_inspection_with_harakat() {
        for (f in listOf("scheherazade_new.ttf", "amiri.ttf", "amiri_quran.ttf", "droid_naskh.ttf", "lateef.ttf", "harmattan.ttf", "markazi_text.ttf")) {
            val r = FontFileInspector.inspect(font(f).readBytes())
            assertTrue("$f: $r", r.isFont && r.hasArabic && r.hasHarakat)
        }
    }

    @Test
    fun latin_only_font_and_garbage_are_rejected() {
        val r = FontFileInspector.inspect("<html>not a font</html>".toByteArray())
        assertFalse(r.usable)
        assertFalse(FontFileInspector.inspect(ByteArray(3)).usable)
        val corrupt = font("amiri.ttf").readBytes().copyOf(64)
        assertFalse(FontFileInspector.inspect(corrupt).usable)
    }
}
