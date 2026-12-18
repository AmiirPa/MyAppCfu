package com.example.ui.calm

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import com.example.ui.theme.DiacriticsColorPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** فونت عربیِ انتخابی روی کل عبارت می‌نشیند، با تغییر تنظیم عوض می‌شود، و حرکات رنگ جدا نمی‌گیرند. */
@RunWith(RobolectricTestRunner::class)
class ArabicDecorTest {

    private fun decor(fam: FontFamily) = ReadingDecor(
        coloredHarakat = true, // حتی اگر تنظیم قدیمی روشن مانده باشد
        palette = DiacriticsColorPalette.entries.first(),
        isDark = false,
        arabicScale = 1f,
        underlineColor = null,
        markBackground = Color.Transparent,
        arabicFamily = fam,
        verseFamily = fam,
        arabicTextScale = 1.1f
    )

    private val text = "تنوین رفع = «اُن»: کِتابٌ = کِتابُن"

    @Test
    fun chosen_font_covers_whole_words_and_no_colour_on_marks() {
        val fam = FontFamily.Serif
        val s = buildAnnotatedString { append(text); applyArabicDecor(text, decor(fam)) }
        assertTrue(s.spanStyles.none { it.item.color != Color.Unspecified })
        val fontSpans = s.spanStyles.filter { it.item.fontFamily == fam }
        assertTrue(fontSpans.isNotEmpty())
        fontSpans.forEach { sp ->
            assertTrue(sp.end == text.length || !com.example.ui.calm.reading.ArabicScript.isCombiningMark(text[sp.end]))
        }
    }

    @Test
    fun changing_the_setting_changes_the_font() {
        val a = buildAnnotatedString { append(text); applyArabicDecor(text, decor(FontFamily.Serif)) }
        val b = buildAnnotatedString { append(text); applyArabicDecor(text, decor(FontFamily.Monospace)) }
        assertEquals(setOf(FontFamily.Serif), a.spanStyles.mapNotNull { it.item.fontFamily }.toSet())
        assertEquals(setOf(FontFamily.Monospace), b.spanStyles.mapNotNull { it.item.fontFamily }.toSet())
    }
}
