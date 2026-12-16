package com.example.ui.calm.reading

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** «فونت شکل‌ها و نمودارها»: پیش‌فرض «همان فونت برنامه»، ذخیره/بازخوانی، فونت دلخواه بی‌فایل. */
class FigureFontConfigTest {

    @Test
    fun default_follows_app_font() {
        val c = FigureFontConfig.load(MapKeyValueStore())
        assertEquals(FigureFontChoice.FOLLOW_APP, c.choice)
        assertEquals(FigureFontChoice.FOLLOW_APP, FigureFontChoice.fromId("unknown"))
    }

    @Test
    fun choice_and_custom_round_trip() {
        val kv = MapKeyValueStore()
        FigureFontConfig.save(kv, FigureFontConfig().select(FigureFontChoice.AMIRI))
        assertEquals(FigureFontChoice.AMIRI, FigureFontConfig.load(kv).choice)
        FigureFontConfig.save(kv, FigureFontConfig().withCustom("/data/fonts/figure_custom_x.ttf", "MyFont"))
        val back = FigureFontConfig.load(kv)
        assertEquals(FigureFontChoice.CUSTOM, back.choice)
        assertEquals("MyFont", back.customName)
        val removed = back.withoutCustom()
        assertEquals(FigureFontChoice.FOLLOW_APP, removed.choice)
        assertNull(removed.customPath)
    }

    @Test
    fun custom_without_file_falls_back_and_cannot_be_selected_empty() {
        val c = FigureFontConfig().withCustom("/missing.ttf", "x")
        assertEquals(FigureFontChoice.FOLLOW_APP, c.effectiveChoice(customFileExists = false))
        assertEquals(FigureFontChoice.FOLLOW_APP, FigureFontConfig().select(FigureFontChoice.CUSTOM).choice)
    }

    @Test
    fun lists_phone_font_and_every_bundled_persian_and_arabic_font() {
        val ids = FigureFontChoice.builtIns.map { it.id }
        assertTrue(ids.first() == "follow_app" && "system" in ids)
        for (id in listOf("vazirmatn", "estedad", "shabnam", "noon")) assertTrue(id in ids)
        for (a in ArabicFontChoice.builtIns.filter { it != ArabicFontChoice.FOLLOW_APP && it != ArabicFontChoice.SYSTEM }) {
            assertTrue(a.id, FigureFontChoice.builtIns.any { it.arabicChoice == a })
        }
    }

    @Test
    fun marked_words_cover_whole_words() {
        val t = "فتحه = بَ · سکون = بْ (بی‌صدا)"
        val r = ArabicScript.markedWordRanges(t).map { t.substring(it.first, it.last + 1) }
        assertEquals(listOf("بَ", "بْ"), r)
        assertTrue(ArabicScript.markedWordRanges("شکل بدون حرکت").isEmpty())
    }
}
