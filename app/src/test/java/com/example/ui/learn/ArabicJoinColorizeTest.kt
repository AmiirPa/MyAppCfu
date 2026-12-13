package com.example.ui.learn

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.example.ui.calm.reading.ArabicFontSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** رنگ شناسهٔ صیغه: متن کلمه (بی ZWJ) همان متن ذخیره‌شده است و سر مرزِ چسبیده ZWJ دو طرف دارد. */
class ArabicJoinColorizeTest {
    private val spec = ArabicFontSpec(FontFamily.Default, FontFamily.Default, 1f)
    private val zwj = '\u200D'

    private fun shown(word: String, stem: String) = colorize(word, stem, Color.Red, Color.Black, spec)

    @Test
    fun textUnchangedExceptZwj() {
        val stem = "ذَهَب"
        for (w in listOf("ذَهَبَ", "ذَهَبا", "ذَهَبُوا", "ذَهَبَتْ", "ذَهَبَتا", "ذَهَبْنَ", "ذَهَبْتُمْ", "ذَهَبْنا")) {
            val a = shown(w, stem)
            assertEquals(w, a.text.replace(zwj.toString(), ""))
            // مرز «ه|ب» (ه به بعدی می‌چسبد) ← دو ZWJ
            assertEquals("$w: two ZWJ at the joining boundary", 2, a.text.count { it == zwj })
            val z = a.text.indexOf(zwj)
            // ZWJ پس از حرکات حرف پیشین و پیش از حرف بعدی (حرکت هرگز از حرفش جدا نمی‌شود)
            assertTrue("$w: ZWJ before a base letter", !com.example.ui.calm.reading.ArabicScript.isCombiningMark(a.text[z + 2]))
            assertTrue("$w: boundary at ب or right after it", z == 4 || z == 5)
            // دو ZWJ: اولی رنگ ریشه، دومی رنگ شناسه
            val inkAtFirst = a.spanStyles.filter { it.start <= z && z < it.end }.map { it.item.color }
            val inkAtSecond = a.spanStyles.filter { it.start <= z + 1 && z + 1 < it.end }.map { it.item.color }
            assertTrue(Color.Red !in inkAtFirst)
            assertTrue(Color.Red in inkAtSecond)
        }
    }

    @Test
    fun mozareBothSidesAndNonJoiningLetters() {
        // مضارع: پیشوند و پسوند هر دو رنگی
        val a = shown("يَذْهَبُونَ", "ذْهَب")
        assertEquals("يَذْهَبُونَ", a.text.replace(zwj.toString(), ""))
        assertEquals(4, a.text.count { it == zwj }) // «يَ|ذ» و «ب|ُو»
        // «ذ» به بعدی نمی‌چسبد: مرز پس از ذ بی ZWJ
        assertTrue(!ArabicJoin.joinsAcross("دَرَسوا", 6)) // «و|ا»: و به بعدی نمی‌چسبد
        assertTrue(!ArabicJoin.joinsAcross("دَرَسوا", 4)) // «رَ|س»: ر به بعدی نمی‌چسبد
        assertTrue(ArabicJoin.joinsAcross("دَرَسوا", 5)) // «س|و»: می‌چسبند

        val b = shown("كَتَبُوا", "كَتَب")
        assertEquals(2, b.text.count { it == zwj })
        val c = shown("قَرَأْنَ", "قَرَأ") // أ به بعدی نمی‌چسبد
        assertEquals(0, c.text.count { it == zwj })
        assertEquals("قَرَأْنَ", c.text)
    }
}
