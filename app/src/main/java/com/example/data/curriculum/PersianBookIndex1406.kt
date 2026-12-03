package com.example.data.curriculum

/**
 * v7 «کتاب دقیق ۱۴۰۶» — فارسی و علوم و فنون ادبی.
 * درس‌های تکراری/نادرستی که در درس کتاب‌محور ادغام شده‌اند: شناسهٔ قدیمی → شناسهٔ جدید.
 * این درس‌ها از فهرست درس‌ها کنار گذاشته می‌شوند و [com.example.data.LessonIdAliases] نشانک و پیشرفت را به درس جدید می‌برد.
 * نسخه‌های هم‌شناسهٔ قدیمی (FarsiCompletion1406، Farsi3Part1–3Completion1406 با شناسه‌های far1406-0N و far3-NN) چون درس کتاب‌محور
 * پیش از آن‌ها ثبت شده، خودکار به «کتابخانهٔ اختیاری ← نسخه‌های قبلی» می‌روند (پیشوند opt-) و نیازی به نگاشت ندارند.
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
        // فارسی ۳ (دوازدهم، چاپ ۱۴۰۵) — جمع‌بندی‌های چنددرسی قدیمی؛ درس‌های کتاب‌محور far1406-*/far3-* جایشان را گرفته‌اند
        "farsi_12_ch1_syntax_noun_phrase_realms" to "far1406-01-shokr-nemat",
        "farsi_12_ch2_final_exam_vocab_spelling_authors" to "far1406-01-shokr-nemat",
        // «تمرین کارگاه فارسی ۳» (far-practice-01..08): کارگاه‌ها حالا در خود درس و بانک تمرین LessonPracticeBank1406Farsi3 است
        "far-practice-01-fasl1-taleemi" to "far1406-01-shokr-nemat",
        "far-practice-02-fasl2-paydari" to "far1406-03-azadi",
        "far-practice-03-fasl3-ghanaei" to "far1406-06-naynameh",
        "far-practice-04-fasl4-safar-zendegi" to "far3-08-az-pariz-ta-paris",
        "far-practice-05-fasl5-enghelab" to "far3-10-fasl-shokufayi",
        "far-practice-06-fasl6-hamasi" to "far3-12-gozar-siyavash-az-atash",
        "far-practice-07-fasl7-dastani" to "far3-14-si-morgh-va-simorgh",
        "far-practice-08-fasl8-jahan" to "far3-17-khande-to",
        // فارسی ۱ (دهم، چاپ ۱۴۰۳) — جمع‌بندی چنددرسی قدیمی قلمرو ادبی/فکری؛ درس‌های کتاب‌محور Farsi1Ketab1406 جایش را گرفته‌اند
        "farsi_10_ch2_literary_intellectual_realms" to "far1-01-cheshmeh",
        // «تمرین کارگاه فارسی ۱ و ۲» (far-practice-09..24): کارگاه‌ها حالا در خود درس و بانک تمرین LessonPracticeBank1406Farsi1/Farsi2 است
        "far-practice-09-fasl1-cheshmeh" to "far1-01-cheshmeh",
        "far-practice-10-fasl2-haghighat" to "far1-03-pasdari-haghighat",
        "far-practice-11-fasl3-mehr" to "far1-06-mehr-vafa",
        "far-practice-12-fasl4-basreh" to "far1-08-safar-basreh",
        "far-practice-13-fasl5-daryadelan" to "far1-10-daryadelan-safshekan",
        "far-practice-14-fasl6-rostam" to "far1-12-rostam-ashkbous",
        "far-practice-15-fasl7-tooti" to "far1-14-tooti-baghal",
        "far-practice-16-fasl8-sepideh" to "far1-17-sepideh-dam",
        "far-practice-17-fasl1-niki" to "far2-01-niki",
        "far-practice-18-fasl2-sand" to "far2-03-dar-amvaj-sand",
        "far-practice-19-fasl3-eshgh" to "far2-06-parvardeh-eshgh",
        "far-practice-20-fasl4-kooy" to "far2-08-dar-kooy-asheghan",
        "far-practice-21-fasl5-jaras" to "far2-10-bang-jaras",
        "far-practice-22-fasl6-kaveh" to "far2-12-kaveh-dadkhah",
        "far-practice-23-fasl7-kabootar" to "far2-15-kabootar-towqdar",
        "far-practice-24-fasl8-darya" to "far2-17-khamooshi-darya",
    )

    fun isRetired(id: String): Boolean = id in aliases
}
