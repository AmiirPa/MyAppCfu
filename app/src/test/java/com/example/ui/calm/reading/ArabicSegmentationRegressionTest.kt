package com.example.ui.calm.reading

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * پسرفت #63: فونت عربی هرگز نباید وسط کلمه یا بین حرف و حرکتش عوض شود (حرکت جدا و جابه‌جا دیده می‌شد).
 */
class ArabicSegmentationRegressionTest {

    private fun runs(s: String) = ArabicScript.runs(s)
    private fun texts(s: String) = runs(s).map { s.substring(it.start, it.end) }

    /** هیچ مرز تکه‌ای کنار یک نشانهٔ ترکیبی یا وسط حروف یک کلمه نیست. */
    private fun assertBoundariesClean(s: String) {
        for (r in runs(s)) {
            for (b in listOf(r.start, r.end)) {
                if (b in 1 until s.length) {
                    assertFalse("boundary $b before a mark in «$s»", ArabicScript.isCombiningMark(s[b]))
                    val prevLetter = ArabicScript.isArabicScriptLetter(s[b - 1]) || ArabicScript.isCombiningMark(s[b - 1])
                    val nextLetter = ArabicScript.isArabicScriptLetter(s[b])
                    assertFalse("boundary $b splits a word in «$s»", prevLetter && nextLetter)
                }
            }
        }
    }

    @Test
    fun harakat_stay_attached_to_their_letters() {
        val samples = listOf(
            "تشدید «ـّ» یعنی آن حرف دو بار خوانده می‌شود: عَلَّمَ = عَلْ + لَ + مَ (یاد داد)",
            "رَبٌّ = رَبْ + بٌ (پروردگار)، مُعَلِّمٌ = مُ + عَلْ + لِمٌ (معلم)",
            "تنوین رفع = «اُن»: کِتابٌ = کِتابُن",
            "اسمی که «الـ» دارد هرگز تنوین نمی‌گیرد: اَلْکِتابُ (درست) ولی «اَلْکِتابٌ» غلط است.",
            "آیه: ﴿ إِنَّ مَعَ الْعُسْرِ يُسْرًا ﴾ و ترجمه"
        )
        for (s in samples) {
            assertBoundariesClean(s)
            // هر حرکتی که در متن هست، داخل یک تکهٔ عربی است (پس با همان قلمِ حرفش رسم می‌شود)
            s.indices.filter { ArabicScript.isHarakat(s[it]) }.forEach { i ->
                assertTrue("mark at $i outside a run in «$s»", runs(s).any { i in it.start until it.end })
            }
        }
    }

    @Test
    fun arabic_equation_is_one_phrase_with_one_font() {
        assertEquals(listOf("عَلَّمَ = عَلْ + لَ + مَ"), texts("عَلَّمَ = عَلْ + لَ + مَ (یاد داد)"))
    }

    @Test
    fun mixed_persian_arabic_sentence_keeps_persian_out() {
        val s = "کلمهٔ «کِتابٌ» یعنی یک کتاب و خانهٔ ما بزرگ است."
        assertEquals(listOf("کِتابٌ"), texts(s))
        // همزهٔ «ـهٔ» فارسی کلمه را عربی نمی‌کند
        assertTrue(texts("خانهٔ ما و مدرسهٔ ما").isEmpty())
    }

    @Test
    fun safe_range_never_ends_between_letter_and_mark() {
        val s = "کِتابٌ"
        // «کتاب» بدون تنوین → بازه تا بعد از تنوین جلو می‌رود
        assertEquals(0 to s.length, ArabicScript.safeRange(s, 0, s.length - 1))
        // شروع روی حرکت → به حرف پایه برمی‌گردد
        assertEquals(0 to s.length, ArabicScript.safeRange(s, 1, s.length))
    }

    @Test
    fun verse_with_persian_kaf_uses_regular_font() {
        val s = "﴿ لَکُمْ دِینُکُمْ ﴾"
        val r = runs(s).single()
        assertTrue(r.isVerse)
        assertTrue(ArabicScript.verseNeedsRegularFont(s, r))
        val pure = "﴿ إِنَّ مَعَ الْعُسْرِ يُسْرًا ﴾"
        assertFalse(ArabicScript.verseNeedsRegularFont(pure, runs(pure).single()))
    }

    @Test
    fun glossary_term_is_never_cut_before_a_mark() {
        val s = "کتابٌ یعنی یک کتاب"
        assertFalse(QuietReading.isWholeWord(s, 0, 4)) // «کتاب» داخل «کتابٌ»: بعدش تنوین است
        assertTrue(QuietReading.isWholeWord(s, s.length - 4, s.length))
    }
}
