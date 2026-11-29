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
        // علوم و فنون ادبی ۲ (یازدهم، چاپ ۱۴۰۴)
        "fonoon_11_ch1_history_eraqi" to "fon2-01-tarikh-qarn-7-8-9",
        "fonoon_11_ch2_tashbih_types" to "fon2-03-tashbih-anvae",
        "fonoon_11_ch3_estearah_majaz_kenayeh" to "fon2-09-estearah-mosarrahah-makniyeh",
        "arooz_11_lesson3_vocal_bases" to "fon2-02-payehaye-avayi",
        "arooz_11_lesson6_hamsan_meters" to "fon2-05-payehaye-hamsan-1",
        "fonoon_01_bayani_figures" to "fon2-03-tashbih-anvae",
        // علوم و فنون ادبی ۳ (دوازدهم، چاپ ۱۴۰۵)
        "fonoon_12_ch1_history_hindi_bazgasht" to "fon3-01-tarikh-12-13-bazgasht-bidari",
        "arooz12-02-meters12" to "fon3-02-music-bases",
        "arooz12-03-licenses" to "fon3-05-licenses-verbal",
    )

    fun isRetired(id: String): Boolean = id in aliases
}
