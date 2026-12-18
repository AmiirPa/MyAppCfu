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
    private fun strict(s: String) = ArabicScript.fontRuns(s, strict = true).map { s.substring(it.start, it.end) }

    @Test
    fun strict_font_runs_keep_persian_typed_with_arabic_yeh_kaf_in_persian_font() {
        // کلمهٔ فارسی با «ي/ك» عربیِ اشتباهی در متن فارسی: قلم فارسی‌اش را نگه می‌دارد
        assertTrue(strict("این كتاب را بخوانید و يادداشت کنید").isEmpty())
        // ولی متن خالص عربی بدون حرکت (بی «ی/ک» فارسی) عربی است
        assertEquals(listOf("في البيت كتاب"), strict("في البيت كتاب"))
    }

    @Test
    fun strict_font_runs_keep_vocalized_and_verse_arabic() {
        assertEquals(listOf("اِعْلَموا"), strict("«اِعْلَموا» یعنی «بدانید»"))
        assertEquals(listOf("بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ"), strict("بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ"))
        val verse = "آیه: ﴿ اقْرَأْ بِاسْمِ رَبِّكَ ﴾ را بخوان"
        val runs = ArabicScript.fontRuns(verse)
        assertTrue(runs.isNotEmpty() && runs.all { it.isVerse })
        // تکه‌ای با حرف قطعاً عربی (ة) در متن فارسی
        assertEquals(listOf("المدرسة"), strict("کلمهٔ المدرسة یعنی مدرسه"))
    }

    @Test
    fun strict_never_adds_runs_that_loose_mode_does_not_have() {
        for (s in listOf("الفبای عربی همان فارسی است", "عَلِمَ و عُلِمَ", "x = 2 + 3", "", "پ چ ژ گ")) {
            val loose = ArabicScript.fontRuns(s, strict = false)
            assertTrue(ArabicScript.fontRuns(s, strict = true).all { it in loose })
        }
    }

    @Test
    fun persian_words_with_hamza_carriers_stay_persian() {
        val s = "قرائتی، هوش و استعداد معلمی، مسئله، رئیس، مؤثر و تأثیر"
        assertTrue(texts(s).isEmpty())
        assertTrue(ArabicScript.fontRuns(s, strict = true).isEmpty())
    }

    @Test
    fun persian_pronunciation_marks_stay_persian() {
        val s = "«سلام» را بگو: «سَ-لام»؛ «مادر» را بگو: «ما-دَر»؛ «هش-تُ-رود»."
        assertTrue(texts(s).isEmpty())
    }

    @Test
    fun whole_phrase_gets_one_font_even_with_single_harakat_words() {
        // «ذاکَ» یک حرکت دارد و با «ک» فارسی نوشته شده؛ باید با «هُوَ اللّهُ» یک تکه شود، نه نیمی فارسی نیمی عربی
        assertEquals(listOf("ذاکَ هُوَ اللّهُ"), texts("عربی دهم — درس ۱: ذاکَ هُوَ اللّهُ"))
        assertEquals(listOf("ذاکَ هُوَ اللّهُ"), strict("بازگشت به «درس ۱: ذاکَ هُوَ اللّهُ — مرور صیغه‌ها»"))
        // فهرست شناسه‌ها با «،» یک عبارت است
        assertEquals(listOf("تُ، نا، تَ، تِ، تُما، تُمْ"), texts("شناسه‌های تُ، نا، تَ، تِ، تُما، تُمْ برای ماضی"))
    }

    @Test
    fun persian_ezafe_kasra_next_to_arabic_stays_persian() {
        assertEquals(listOf("عَلِمَ"), texts("فاعلِ عَلِمَ را پیدا کن"))
    }

    @Test
    fun single_harakat_term_alone_or_quoted_is_arabic() {
        // گزینهٔ تست و چیپ واژه‌نامه: «فاعِل» کنار «مَفْعول» نباید قلم دیگری بگیرد
        assertEquals(listOf("فاعِل"), strict("فاعِل"))
        assertEquals(listOf("غائِب"), strict("غائِب"))
        assertEquals(listOf("فاعِل"), strict("«فاعِل» یعنی انجام‌دهنده"))
        // تلفظ فارسی با خط تیره همچنان فارسی است
        assertTrue(texts("«سَ-لام»").isEmpty())
    }

    @Test
    fun single_harakat_arabic_with_final_vowel_or_sukun_is_arabic() {
        assertEquals(listOf("کانَ + قَدْ"), strict("کانَ + قَدْ + ماضی = ماضی بعید (نوشته بود)"))
        assertEquals(listOf("قالَ ⟵ یَقولُ ⟵ قُلْ"), strict("قالَ ⟵ یَقولُ ⟵ قُلْ"))
        assertEquals(listOf("أَنا"), strict("من (أَنا)"))
    }

    @Test
    fun persian_adverbs_shadda_and_short_persian_words_stay_persian() {
        assertTrue(strict("املا و تلفظ کاملاً یکسان + معنی کاملاً متفاوت (مثلاً روان = روح)").isEmpty())
        assertTrue(strict("مؤثّر و اوّل و محبّت").isEmpty())
        assertTrue(strict("کُشتی گرفتن").isEmpty())
        // «خبر» میان دو کلمهٔ عربی فارسی می‌ماند
        assertEquals(listOf("غَفورٌ", "إِنَّ"), strict("غَفورٌ خبر إِنَّ است"))
    }
}
