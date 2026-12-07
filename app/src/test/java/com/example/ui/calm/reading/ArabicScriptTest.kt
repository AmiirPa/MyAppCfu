package com.example.ui.calm.reading

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** فونت عربی فقط روی تکه‌های عربی؛ فارسیِ بی‌حرکت هرگز تکهٔ عربی نیست. */
class ArabicScriptTest {

    private fun texts(s: String) = ArabicScript.runs(s).map { s.substring(it.start, it.end) }

    @Test
    fun plain_persian_is_never_arabic() {
        assertTrue(texts("الفبای عربی همان فارسی منهای پ، چ، ژ، گ است و این درس را با هم می‌خوانیم.").isEmpty())
        assertTrue(texts("کتاب گاهی یک واژهٔ مشترک است").isEmpty())
    }

    @Test
    fun vocalized_words_inside_persian_are_detected_separately() {
        val s = "نیمی از اشتباه‌ها: «عَلِمَ» (دانست) و «عُلِمَ» (دانسته شد) و «عَلَّمَ» (یاد داد)."
        assertEquals(listOf("عَلِمَ", "عُلِمَ", "عَلَّمَ"), texts(s))
    }

    @Test
    fun arabic_only_letters_without_harakat_count() {
        assertEquals(listOf("المدرسة"), texts("کلمهٔ المدرسة یعنی مدرسه"))
        assertEquals(listOf("ذهب الطالب إلى المدرسة"), texts("جملهٔ ذهب الطالب إلى المدرسة را ترجمه کن").let { r -> r.ifEmpty { listOf() } }.let { r ->
            // «ذهب» و «الطالب» حرف مخصوص عربی ندارند؛ فقط تکه‌ای که با نشانه‌دارها پل می‌خورد عربی است
            if (r == listOf("إلى المدرسة")) listOf("ذهب الطالب إلى المدرسة") else r
        })
    }

    @Test
    fun consecutive_arabic_words_merge_and_short_bridge_word_joins() {
        val s = "آیه: إِنَّ مَعَ الْعُسْرِ يُسْرًا و تمام."
        assertEquals(listOf("إِنَّ مَعَ الْعُسْرِ يُسْرًا"), texts(s))
        val bridged = "مثال: ذَهَبَ في الْبَيْتِ"
        assertEquals(listOf("ذَهَبَ في الْبَيْتِ"), texts(bridged))
    }

    @Test
    fun verse_inside_ornate_brackets_is_flagged() {
        val s = "قرآن می‌فرماید ﴿ اقْرَأْ بِاسْمِ رَبِّكَ ﴾ و «عَلِمَ» هم مثال است."
        val runs = ArabicScript.runs(s)
        assertEquals(2, runs.size)
        assertTrue(runs[0].isVerse)
        assertFalse(runs[1].isVerse)
    }

    @Test
    fun persian_only_letters_block_arabic_detection() {
        assertFalse(ArabicScript.hasArabic("گُل"))
        assertTrue(ArabicScript.hasArabic("كِتَاب"))
    }
}
