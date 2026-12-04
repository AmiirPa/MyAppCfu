package com.example.ui.calm.art

import com.example.data.curriculum.BismillahAndMnemonicsCurriculum
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** کاشی‌های کدینگ: جفت «حرف ← معنا» درست جدا می‌شود و هیچ متنی گم نمی‌شود. */
class CodeLetterParserTest {

    @Test
    fun parses_letter_meaning_lines_with_bullets() {
        val p = CodeLetterParser.parse("پ = پرانتز (اول از همه)\nت = توان و رادیکال (دوم)\n• ج = جمع و تفریق در آخر!")
        assertTrue(p.isCode)
        assertEquals(listOf("پ", "ت", "ج"), p.letters.map { it.letter })
        assertEquals("پرانتز (اول از همه)", p.letters[0].meaning)
        assertTrue(p.rest.isEmpty())
    }

    @Test
    fun keeps_non_pair_lines_and_rejects_digits_and_long_keys() {
        val p = CodeLetterParser.parse("هر فعلی که در اولش یکی از ۴ حرف اضافه شده باشد مضارع است:\n• أ = من (أذهَبُ)\n• نـ = ما (نَذهَبُ)\n۲ = دو\nمیانگین جدید = k × میانگین قدیم")
        assertEquals(listOf("أ", "نـ"), p.letters.map { it.letter })
        assertEquals(3, p.rest.size)
    }

    @Test
    fun single_pair_is_not_a_code() {
        assertFalse(CodeLetterParser.parse("الف = یک").isCode)
    }

    @Test
    fun no_text_is_lost_for_any_golden_code() {
        BismillahAndMnemonicsCurriculum.allMnemonicCodes.forEach { item ->
            val src = item.decodedMeaning.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val p = CodeLetterParser.parse(item.decodedMeaning)
            assertEquals("${item.id}: line count", src.size, p.letters.size + p.rest.size)
            p.letters.forEach { l ->
                assertTrue("${item.id}: «${l.letter}» meaning missing", src.any { it.contains(l.meaning) && it.contains(l.letter) })
            }
        }
    }

    @Test
    fun header_letters_from_acronym_title() {
        assertEquals(listOf("پـ", "تـ", "ضـ", "ج"), CodeLetterParser.headerLetters("رمز «پـ تـ ضـ ج»"))
        assertTrue(CodeLetterParser.headerLetters("رمز «جمع بی‌اثر در پراکندگی»").isEmpty())
        assertTrue(CodeLetterParser.headerLetters("بدون گیومه").isEmpty())
    }
}
