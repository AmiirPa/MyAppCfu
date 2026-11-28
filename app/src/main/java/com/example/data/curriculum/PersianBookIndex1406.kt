package com.example.data.curriculum

/**
 * v7 «کتاب دقیق ۱۴۰۶» — فارسی و علوم و فنون ادبی.
 * درس‌های تکراری/نادرستی که در درس کتاب‌محور ادغام شده‌اند: شناسهٔ قدیمی → شناسهٔ جدید.
 * این درس‌ها از فهرست درس‌ها کنار گذاشته می‌شوند و [com.example.data.LessonIdAliases] نشانک و پیشرفت را به درس جدید می‌برد.
 * منبع: tools/persian_ketab1406/ و docs/textbook-sources-1406.md
 */
object PersianBookIndex1406 {
    val aliases: Map<String, String> = mapOf(
        // علوم و فنون ادبی ۱ (دهم، چاپ ۱۴۰۳)
        "fonoon_10_ch1_history_khorasani" to "fon1-07-sabk-khorasani",
        "fonoon_10_ch2_badi_tarsee_movazeneh" to "fon1-09-movazene-tarsi",
        "fonoon_10_lesson10_sade5_6" to "fon1-10-sadehaye-5-6",
        "fonoon_01b_verbal_figures_saj" to "fon1-06-saj-anvae",
        "arooz_10_ch1_syllables_and_script" to "fon1-08-vazn-sher-farsi",
        "arooz_10_ch2_ghafieh_tabsareha" to "fon1-11-ghafieh",
        // برچسب «فنون ۱» داشت ولی محتوایش تشبیه و مجازِ فنون ۲ است
        "fonoon_10_ch3_tashbih_majaz_10" to "fon2-03-tashbih-anvae",
    )

    fun isRetired(id: String): Boolean = id in aliases
}
