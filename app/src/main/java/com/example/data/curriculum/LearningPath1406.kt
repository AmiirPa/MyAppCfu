package com.example.data.curriculum

// مسیر خطی یک تا صد: از صفر مطلق تا آمادگی کنکور انسانی و فرهنگیان ۱۴۰۶.
// هر قدم چند درس موجود را با شناسه واقعی به هم وصل می کند و مینی چک آن
// همان مینی چک اولین درس قدم است. قدم هایی که هنوز درس واقعی ندارند
// وضعیت GAP دارند و lessonIds و checkLessonId آن ها خالی است.
// هیچ وقت بر اساس شمارش قدم ها کامل ادعا نمی شود: کامل بودن یعنی
// تطبیق متن هر درس با کتاب رسمی، نه تعداد درس.

enum class LearningPathStatus {
    READY,
    GAP
}

data class LearningPathStep(
    val stepNumber: Int,
    val title: String,
    val subtitle: String,
    val lessonIds: List<String>,
    val checkLessonId: String,
    val status: LearningPathStatus,
    val gapNote: String,
    val opensExamArchive: Boolean = false
)

object LearningPath1406 {
    val steps: List<LearningPathStep> = listOf(
        LearningPathStep(
            stepNumber = 1,
            title = "روش مطالعه از صفر",
            subtitle = "اول یاد بگیر چطور بخوانی، بعد برو سراغ درس ها",
            lessonIds = listOf(
                // قدم‌به‌قدم، از درس ۱: همهٔ ۱۶ درس پوشهٔ ۱ روش‌های مطالعه،
                // دقیقاً به همان ترتیبی که برنامه شماره‌گذاری می‌کند (درس ۱ تا ۱۶)، بدون پرش.
                "study_01_feynman_active_recall_leitner",
                "study_04_feynman_technique_deep_mastery",
                "methods1406-01-sq3r",
                "study_05_daily_weekly_planning",
                "methods1406-02-memory-palace",
                "study_06_sleep_focus_phone",
                "methods1406-03-interleaving",
                "methods1406-04-arabic-study",
                "methods1406-05-active-study",
                "sm-tip-02",
                "sm-tip-03",
                "sm-tip-04",
                "methods1406-08-pomodoro",
                "sm-tip-05",
                "methods1406-09-summary-mindmap",
                "methods1406-10-sleep-energy"
            ),
            checkLessonId = "study_01_feynman_active_recall_leitner",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 2,
            title = "حساب پایه: جمع و تفریق و ضرب",
            subtitle = "چهار عمل اصلی از اول، آرام و قدم به قدم",
            lessonIds = listOf(
                "found1406-math-01-add-subtract",
                "found1406-math-02-multiplication-fractions"
            ),
            checkLessonId = "found1406-math-01-add-subtract",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 3,
            title = "تقسیم و عددهای منفی",
            subtitle = "تقسیم با باقی مانده و منفی ها روی خط عددها",
            lessonIds = listOf(
                "found1406-math-03-division",
                "found1406-math-04-negative-numbers"
            ),
            checkLessonId = "found1406-math-03-division",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 4,
            title = "کسر و اعشار",
            subtitle = "کسر یعنی تکه ای از یک چیز کامل؛ اعشار همان کسر با شکل دیگر است",
            lessonIds = listOf(
                "found1406-math-05-fractions-1",
                "found1406-math-06-fractions-2",
                "found1406-math-07-fractions-3",
                "found1406-math-08-decimals-1",
                "found1406-math-09-decimals-2"
            ),
            checkLessonId = "found1406-math-05-fractions-1",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 5,
            title = "نسبت و درصد",
            subtitle = "نسبت یعنی مقایسه دو چیز؛ درصد یعنی از هر صد تا چند تا",
            lessonIds = listOf(
                "found1406-math-10-ratio-proportion",
                "found1406-math-11-percent-1",
                "found1406-math-12-percent-2"
            ),
            checkLessonId = "found1406-math-10-ratio-proportion",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 6,
            title = "توان و جبر",
            subtitle = "توان یعنی ضرب تکراری؛ جبر یعنی حرف به جای عدد",
            lessonIds = listOf(
                "found1406-math-13-powers-roots",
                "found1406-math-14-algebra-1",
                "found1406-math-15-equations-1"
            ),
            checkLessonId = "found1406-math-13-powers-roots",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 7,
            title = "هندسه پایه",
            subtitle = "زاویه و شکل و محیط و مساحت و حجم با چشم و دست",
            lessonIds = listOf(
                "found1406-math-16-geometry-1",
                "found1406-math-17-geometry-2",
                "found1406-math-18-geometry-3",
                "found1406-math-19-coordinates"
            ),
            checkLessonId = "found1406-math-16-geometry-1",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 8,
            title = "آمار و احتمال پایه",
            subtitle = "جدول و نمودار خواندن، میانگین گرفتن و شانس حساب کردن",
            lessonIds = listOf(
                "found1406-math-21-statistics-1",
                "found1406-math-22-statistics-2",
                "found1406-math-23-probability-1",
                "found1406-math-24-sets"
            ),
            checkLessonId = "found1406-math-21-statistics-1",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 9,
            title = "خواندن فارسی",
            subtitle = "روان خواندن، نشانه ها و پیام اصلی متن",
            lessonIds = listOf(
                "found1406-farsi-01-alphabet-reading",
                "found1406-farsi-03-reading-signs",
                "found1406-farsi-09-comprehension-1"
            ),
            checkLessonId = "found1406-farsi-01-alphabet-reading",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 10,
            title = "املا و دستور فارسی",
            subtitle = "حروف هم صدا، تشدید و تنوین، اسم و فعل و صفت",
            lessonIds = listOf(
                "found1406-farsi-04-spelling-1",
                "found1406-farsi-05-spelling-2",
                "found1406-farsi-02-sentence-grammar",
                "found1406-farsi-06-adjective-ezafe"
            ),
            checkLessonId = "found1406-farsi-04-spelling-1",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 11,
            title = "جمله و درک مطلب فارسی",
            subtitle = "جمله ساده و مرکب، خلاصه کردن متن و نوشتن توصیفی کوتاه",
            lessonIds = listOf(
                "found1406-farsi-07-pronoun-adverb",
                "found1406-farsi-08-sentence-types",
                "found1406-farsi-10-comprehension-2",
                "found1406-farsi-11-descriptive-essay"
            ),
            checkLessonId = "found1406-farsi-07-pronoun-adverb",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 12,
            title = "الفبای عربی و صیغه چیست",
            subtitle = "حروف و حرکات عربی؛ صیغه یعنی شکل فعل برای هر شخص",
            lessonIds = listOf(
                "found1406-ar-01-alphabet-reading",
                "found1406-ar-02-sigha-what-is",
                "found1406-ar-03-pronouns"
            ),
            checkLessonId = "found1406-ar-01-alphabet-reading",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 13,
            title = "فعل های عربی",
            subtitle = "ماضی و مضارع، اشاره و عدد و جنس اسم",
            lessonIds = listOf(
                "found1406-ar-04-demonstratives",
                "found1406-ar-05-gender-number",
                "found1406-ar-06-numbers",
                "found1406-ar-07-past-tense",
                "found1406-ar-08-present-tense"
            ),
            checkLessonId = "found1406-ar-04-demonstratives",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 14,
            title = "جمله و ترجمه عربی",
            subtitle = "جمله اسمیه و فعلیه و ترجمه متن کوتاه کلمه به کلمه",
            lessonIds = listOf(
                "found1406-ar-09-imperative",
                "found1406-ar-10-nominal-sentence",
                "found1406-ar-11-verbal-sentence",
                "found1406-ar-12-translation",
                "found1406-ar-13-reading-text"
            ),
            checkLessonId = "found1406-ar-09-imperative",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 15,
            title = "انگلیسی از صفر",
            subtitle = "الفبا و صداها، اولین واژه ها و فعل بودن",
            lessonIds = listOf(
                "found1406-en-01-alphabet-sounds",
                "found1406-en-02-first-words",
                "found1406-en-03-vocab-1",
                "found1406-en-04-vocab-2",
                "found1406-en-05-tobe",
                "found1406-en-06-have"
            ),
            checkLessonId = "found1406-en-01-alphabet-sounds",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 16,
            title = "فارسی دهم",
            subtitle = "دستور، واژه، قلمرو ادبی و فکری و تمام درس‌های رسمی فارسی دهم به ترتیب کتاب",
            lessonIds = listOf(
                "farsi_10_ch1_grammar_vocab_realms",
                "farsi_10_ch2_literary_intellectual_realms",
                "far1-01-cheshmeh",
                "far1-02-az-amookhtan-nang-madar",
                "far1-03-pasdari-haghighat",
                "far1-05-bidad-zaleman",
                "far1-06-mehr-vafa",
                "far1-07-jamal-kamal",
                "far1-08-safar-basreh",
                "far1-09-kelas-naghashi",
                "far1-10-daryadelan-safshekan",
                "far1-11-khak-azadegan",
                "far1-12-rostam-ashkbous",
                "far1-13-gordafarid",
                "far1-14-tooti-baghal",
                "far1-16-khosrow",
                "far1-17-sepideh-dam",
                "far1-18-azamat-negah"
            ),
            checkLessonId = "farsi_10_ch1_grammar_vocab_realms",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 17,
            title = "نگارش دهم",
            subtitle = "تمام ۶ درس رسمی نگارش ۱ دهم: توصیف، مثل‌نویسی، فهرست‌نویسی، سنجش، حکایت و خاطره‌نویسی",
            lessonIds = listOf(
                "neg1-01-tosif-moshahdeh",
                "neg1-02-masal-nevisi",
                "neg1-03-fehrest-nevisi",
                "neg1-04-sanjesh-moghayeseh",
                "neg1-05-hekayat-negari",
                "neg1-06-khatereh-bazgardani",
                "negaresh_01_grade10_objective_subjective",
                "negaresh_10_ch2_proverb_parable_writing"
            ),
            checkLessonId = "neg1-01-tosif-moshahdeh",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 18,
            title = "عربی دهم",
            subtitle = "انواع کلمه و صیغه، ماضی و مضارع، باب‌ها، جمله اسمیه و فعلیه و فعل مجهول (درس ۱ تا ۸)",
            lessonIds = listOf(
                "ar1406-01-word-types-sigha",
                "ar1406-02-past-present-tenses",
                "ar1406-03-mujarrad-mazeed-1",
                "ar1406-04-mazeed-2",
                "ar1406-05-lesson5-nominal-sentence",
                "ar1406-06-lesson5-verbal-sentence",
                "arabic_02_feal_bab_majhool"
            ),
            checkLessonId = "ar1406-01-word-types-sigha",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 19,
            title = "ریاضی و آمار دهم",
            subtitle = "معادله درجه دوم، توان و ریشه، تابع و دامنه، آمار، صدک‌ها و نمایش داده‌ها",
            lessonIds = listOf(
                "math1-10-ch1-quadratic-master",
                "math_02_equations",
                "math_03_radicals_powers",
                "math_03_functions",
                "math_04_functions_domain",
                "math_06_statistics_dispersion",
                "math_09_statistics_percentiles",
                "math_10_ch4_data_display"
            ),
            checkLessonId = "math1-10-ch1-quadratic-master",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 20,
            title = "دینی دهم بخش یک",
            subtitle = "هدف زندگی و قدرت پرواز و به‌سوی جاودانگی و آینده روشن، درس یک تا چهار",
            lessonIds = listOf(
                "dini1-01-hadaf-zendegi",
                "dini1-02-qodrat-parvaz",
                "dini1-03-be-sooye-javedanegi",
                "dini1-04-ayandeye-rowshan"
            ),
            checkLessonId = "dini1-01-hadaf-zendegi",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 21,
            title = "دینی دهم بخش دو",
            subtitle = "منزلگاه بعد و واقعه بزرگ و فرجام کار و آهنگ سفر",
            lessonIds = listOf(
                "dini1-05-manzelgahe-baad",
                "dini1-06-vagheye-bozorg",
                "dini1-07-farjam-kar",
                "dini1-08-ahang-safar"
            ),
            checkLessonId = "dini1-05-manzelgahe-baad",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 22,
            title = "دینی دهم بخش سه",
            subtitle = "اعتماد بر او و یاری از دو یار عزیز و فضیلت آراستگی و پیام پوشیدگی، درس نه تا دوازده",
            lessonIds = listOf(
                "dini1-09-etemad-bar-oo",
                "dini1-10-yari-az-do-yar-aziz",
                "dini1-11-fazilat-arastegi",
                "dini1-12-payam-pooshidegi"
            ),
            checkLessonId = "dini1-09-etemad-bar-oo",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 23,
            title = "تاریخ دهم بخش یک",
            subtitle = "تاریخ چیست و دنیای باستان، درس یک تا پنج",
            lessonIds = listOf(
                "hist1-01",
                "hist1-02",
                "hist1-03",
                "hist1-04",
                "hist1-05",
                "hist_10_ch1_ancient_world_mesopotamia_egypt"
            ),
            checkLessonId = "hist1-01",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 24,
            title = "تاریخ دهم بخش دو",
            subtitle = "ایران باستان از ماد تا ساسانی، درس شش تا ده",
            lessonIds = listOf(
                "hist1-06",
                "hist1-07",
                "hist1-08",
                "hist1-09",
                "hist1-10",
                "hist_10_ch2_ancient_iran_medes_achaemenids_parthians_sasanians"
            ),
            checkLessonId = "hist1-06",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 25,
            title = "تاریخ دهم بخش سه",
            subtitle = "پایان ایران باستان و جمع بندی، درس یازده تا شانزده",
            lessonIds = listOf(
                "hist1-11",
                "hist1-12",
                "hist1-13",
                "hist1-14",
                "hist1-15",
                "hist1-16"
            ),
            checkLessonId = "hist1-11",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 26,
            title = "فنون دهم",
            subtitle = "۱۲ درس علوم و فنون ادبی ۱ به ترتیب کتاب، بعد درسنامه‌های ترکیبی قدیمی",
            lessonIds = listOf(
                "fon1-01-mabani-tahlil-matn",
                "fon1-02-sazeha-avamel-sher",
                "fon1-03-vajarayi-vazhearayi",
                "fon1-04-tarikh-adabiat-pish-az-eslam",
                "fon1-05-hamahangi-pareha-kalam",
                "fon1-06-saj-anvae",
                "fon1-07-sabk-khorasani",
                "fon1-08-vazn-sher-farsi",
                "fon1-09-movazene-tarsi",
                "fon1-10-sadehaye-5-6",
                "fon1-11-ghafieh",
                "fon1-12-jenas-anvae",
                "fonoon_10_ch1_history_khorasani",
                "fonoon_10_ch2_badi_tarsee_movazeneh",
                "fonoon_10_ch3_tashbih_majaz_10",
                "fonoon_10_lesson10_sade5_6"
            ),
            checkLessonId = "fon1-12-jenas-anvae",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 27,
            title = "جغرافیا دهم بخش یک",
            subtitle = "جغرافیا برای زندگی بهتر و موقعیت ایران، درس یک تا چهار",
            lessonIds = listOf(
                "geo1-01-joghrafia-elmi-baraye-zendegi-behtar",
                "geo1-02-ravesh-motalee-va-pazhuhesh",
                "geo1-03-mogheiyat-joghrafiayi-iran",
                "geo1-04-nahamvarihaye-iran",
                "geo_10_ch1_location_topography_climate_rivers"
            ),
            checkLessonId = "geo1-01-joghrafia-elmi-baraye-zendegi-behtar",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 28,
            title = "جغرافیا دهم بخش دو",
            subtitle = "آب و هوای ایران و منابع آب و جمعیت، درس پنج تا هشت",
            lessonIds = listOf(
                "geo1-05-ab-va-havaye-iran",
                "geo1-06-manabe-ab-iran",
                "geo1-07-vizhegihaye-jamiyat-iran",
                "geo1-08-taqsimat-keshvari-iran",
                "geo_10_ch2_iran_population_settlements_economy"
            ),
            checkLessonId = "geo1-05-ab-va-havaye-iran",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 29,
            title = "جغرافیا دهم بخش سه",
            subtitle = "سکونتگاه ها و توان های اقتصادی و حمل و نقل، درس نه و ده",
            lessonIds = listOf(
                "geo1-09-sokonatgahhaye-iran",
                "geo1-10-tavanhaye-eqtesadi-iran",
                "geo_10_ch3_economy_transport_borders"
            ),
            checkLessonId = "geo1-09-sokonatgahhaye-iran",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 30,
            title = "جامعه شناسی دهم بخش یک",
            subtitle = "کنش انسانی و فرهنگ، درس یک تا پنج",
            lessonIds = listOf(
                "soc1-01",
                "soc1-02",
                "soc1-03",
                "soc1-04",
                "soc1-05",
                "soc_10_ch1_human_social_action"
            ),
            checkLessonId = "soc1-01",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 31,
            title = "جامعه شناسی دهم بخش دو",
            subtitle = "لایه های فرهنگ و ارزش ها، درس شش تا ده",
            lessonIds = listOf(
                "soc1-06",
                "soc1-07",
                "soc1-08",
                "soc1-09",
                "soc1-10",
                "soc_10_ch2_culture_layers_values"
            ),
            checkLessonId = "soc1-06",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 32,
            title = "جامعه شناسی دهم بخش سه",
            subtitle = "پایان کتاب دهم و جمع بندی، درس یازده تا شانزده",
            lessonIds = listOf(
                "soc1-11",
                "soc1-12",
                "soc1-13",
                "soc1-14",
                "soc1-15",
                "soc1-16"
            ),
            checkLessonId = "soc1-11",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 33,
            title = "انگلیسی دهم",
            subtitle = "طبیعت، آفرینش، ارزش دانش و سفر به دور دنیا — تمام ۴ درس رسمی ویژن یک",
            lessonIds = listOf(
                "english_10_vision1_lesson1_saving_nature",
                "english_10_vision1_lesson2_wonders_creation",
                "english_10_vision1_lesson3_value_knowledge",
                "eng10-vision1-lesson4-travel"
            ),
            checkLessonId = "english_10_vision1_lesson1_saving_nature",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 34,
            title = "اقتصاد دهم",
            subtitle = "تمام ۱۴ درس رسمی کتاب اقتصاد دهم + روش‌های چشمی حل مسائل",
            lessonIds = listOf(
                "eco-new-01-kasbokar-karafarini",
                "eco-new-02-entekhab-noe-kasbokar",
                "eco-new-03-osul-entekhab-dorost",
                "eco-new-04-marz-emkanat-tolid",
                "eco-new-05-bazar",
                "eco-new-06-naghsh-dolat",
                "eco-new-07-tejarat-beynolmelal",
                "eco-new-08-rokud-bikari-faqr",
                "eco-new-09-tavarom",
                "eco-new-10-moqavemsazi",
                "eco-new-11-roshd-pishraft",
                "eco-new-12-budjebandi",
                "eco-new-13-tasmimgiri-makharej",
                "eco-new-14-pasandaz-sarmayegozari",
                "econ_01_grade10_1403_complete",
                "econ_10_ch2_market_supply_demand",
                "econ_10_ch4_trade_exchange_resilience",
                "eco-quick-01",
                "eco-quick-02"
            ),
            checkLessonId = "eco-new-01-kasbokar-karafarini",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 35,
            title = "منطق دهم",
            subtitle = "مفهوم و مصداق و تعریف، درس یک تا پنج منطق",
            lessonIds = listOf(
                "logic_10_lesson1_2_concepts_terms",
                "logic_10_lesson3_4_relations_five_universals",
                "logic_10_lesson5_definitions",
                "logic1406-01-definitions-deep"
            ),
            checkLessonId = "logic_10_lesson1_2_concepts_terms",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 36,
            title = "فارسی و فنون یازدهم",
            subtitle = "تمام درس‌های رسمی فارسی ۲ و تمام ۱۲ درس رسمی علوم و فنون ادبی ۲ (عراقی، هندی، عروض و بیان)",
            lessonIds = listOf(
                "farsi_11_ch1_grammar_vocab_realms",
                "farsi_02_word_morphology",
                "far2-01-niki",
                "far2-02-ghazi-bast",
                "far2-03-dar-amvaj-sand",
                "far2-05-aghazgari-tanha",
                "far2-06-parvardeh-eshgh",
                "far2-07-baran-mohabbat",
                "far2-08-dar-kooy-asheghan",
                "far2-09-zowq-latif",
                "far2-10-bang-jaras",
                "far2-11-yaran-ashegh",
                "far2-12-kaveh-dadkhah",
                "far2-14-hamleh-heydari",
                "far2-15-kabootar-towqdar",
                "far2-16-ghesseh-eynakam",
                "far2-17-khamooshi-darya",
                "far2-18-khan-adl",
                "fon2-01-tarikh-qarn-7-8-9",
                "fon2-02-payehaye-avayi",
                "fon2-03-tashbih-anvae",
                "fon2-04-sabkshenasi-eraqi",
                "fon2-05-payehaye-hamsan-1",
                "fon2-06-majaz-alaghe",
                "fon2-07-tarikh-qarn-10-11",
                "fon2-08-payehaye-hamsan-2",
                "fon2-09-estearah-mosarrahah-makniyeh",
                "fon2-10-sabkshenasi-hendi",
                "fon2-11-payehaye-dolakhti",
                "fon2-12-kenayeh",
                "fonoon_11_ch1_history_eraqi",
                "fonoon_11_ch2_tashbih_types",
                "fonoon_11_ch3_estearah_majaz_kenayeh"
            ),
            checkLessonId = "fon2-01-tarikh-qarn-7-8-9",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 37,
            title = "نگارش یازدهم",
            subtitle = "گزارش و حکایت و مثل و داستان و جانشین و خلاصه",
            lessonIds = listOf(
                "negaresh_03_grade11_report_dialogue_recreate",
                "neg2-01-hekayat",
                "neg2-02-masal",
                "neg2-03-gozaresh",
                "neg2-04-dastan",
                "neg2-05-janeshin",
                "neg2-06-sanjesh",
                "neg2-07-nasazi",
                "neg2-08-kholaseh"
            ),
            checkLessonId = "negaresh_03_grade11_report_dialogue_recreate",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 38,
            title = "عربی یازدهم",
            subtitle = "تمام ۸ درس رسمی عربی ۲ انسانی: تفضیل، عدد و معدود، شرط، ناقصه، مضارع منصوب/مجزوم، مقاربه، وصفیه و حروف مشبهه",
            lessonIds = listOf(
                "arabi2-01-tafzil-makan",
                "arabi2-02-adad-madood",
                "arabi2-03-osloob-shart",
                "arabi2-04-afaal-naqeseh",
                "arabi2-05-mozare-mansoob-majzoom",
                "arabi2-06-moqarebeh-vasfiyeh",
                "arabi2-07-jomleh-vasfiyeh",
                "arabi2-08-horoof-moshabaha",
                "arabic_11_ch1_tafzeel_makan_zaman",
                "arabic_11_ch2_shart_and_naqeseh",
                "arabic_11_ch3_moqarabeh_vasfiyeh_huruf",
                "arabic_03b_grade11_shart_naqeseh_vasf"
            ),
            checkLessonId = "arabi2-01-tafzil-makan",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 39,
            title = "دینی یازدهم بخش یک",
            subtitle = "هدایت الهی و پیامبر و معجزه جاویدان، درس یک تا پنج",
            lessonIds = listOf(
                "dini2-01-hedayat-elahi",
                "dini2-02-tadavom-hedayat",
                "dini2-03-akharin-payambar",
                "dini2-04-mojeze-javidan",
                "dini2-05-masouliyat-payambar"
            ),
            checkLessonId = "dini2-01-hedayat-elahi",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 40,
            title = "دینی یازدهم بخش دو",
            subtitle = "امامت و جانشینی پیامبر، درس شش تا ده",
            lessonIds = listOf(
                "dini2-06-pishvaye-osve",
                "dini2-07-emamat-tadavom-resalat",
                "dini2-08-jan-va-janeshin-payambar",
                "dini2-09-vaziyat-mosalamanan-pas-az-rehlat",
                "dini2-10-ehyaye-arzeshhaye-rastin"
            ),
            checkLessonId = "dini2-06-pishvaye-osve",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 41,
            title = "دینی یازدهم بخش سه",
            subtitle = "عصر غیبت، مرجعیت، رهبری، عزت نفس و پیوند مقدس — درس ۱۱ تا ۱۸ کامل",
            lessonIds = listOf(
                "dini2-11-jahad-dar-rastaye-velayat-zaheri",
                "dini2-12-asr-gheybat-emam-zaman",
                "dini2-13-dar-entezar-zohour",
                "dini2-14-marjaeyat-va-velayat-faqih",
                "dini2-15-rahbari-va-mardom",
                "dini2-16-ezzat-nafs",
                "dini2-17-zaminehaye-peyvand",
                "dini2-18-peyvand-moqaddas"
            ),
            checkLessonId = "dini2-11-jahad-dar-rastaye-velayat-zaheri",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 42,
            title = "تاریخ یازدهم بخش یک",
            subtitle = "اسلام و پیامبر و خلافت ها، درس یک تا پنج",
            lessonIds = listOf(
                "hist2-01",
                "hist2-02",
                "hist2-03",
                "hist2-04",
                "hist2-05",
                "hist_11_ch1_islam_prophet_caliphates"
            ),
            checkLessonId = "hist2-01",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 43,
            title = "تاریخ یازدهم بخش دو",
            subtitle = "سلسله های ایرانی از طاهری تا تیموری، درس شش تا ده",
            lessonIds = listOf(
                "hist2-06",
                "hist2-07",
                "hist2-08",
                "hist2-09",
                "hist2-10",
                "hist_11_ch2_iran_islamic_dynasties_tahirid_to_timurid"
            ),
            checkLessonId = "hist2-06",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 44,
            title = "تاریخ یازدهم بخش سه",
            subtitle = "پایان کتاب یازدهم و جمع بندی، درس یازده تا شانزده",
            lessonIds = listOf(
                "hist2-11",
                "hist2-12",
                "hist2-13",
                "hist2-14",
                "hist2-15",
                "hist2-16"
            ),
            checkLessonId = "hist2-11",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 45,
            title = "جغرافیا یازدهم بخش یک",
            subtitle = "ناحیه یعنی چه و انسان و ناحیه، درس یک تا چهار",
            lessonIds = listOf(
                "geo2-01-mana-va-mafhum-nahiye",
                "geo2-02-ensan-va-nahiye",
                "geo2-03-navahi-ab-va-havayi",
                "geo2-04-nahamvariha-va-ashkal-zamin",
                "geo_11_ch1_regions_biomes_culture"
            ),
            checkLessonId = "geo2-01-mana-va-mafhum-nahiye",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 46,
            title = "جغرافیا یازدهم بخش دو",
            subtitle = "ناحیه های زیستی و فرهنگی و اقتصادی، درس پنج تا هشت",
            lessonIds = listOf(
                "geo2-05-navahi-zisti",
                "geo2-06-navahi-farhangi",
                "geo2-07-navahi-eqtesadi-keshavarzi-va-sanati",
                "geo2-08-navahi-eqtesadi-tejarat-va-eqtesad-jahani",
                "geo_11_ch2_economic_political_regions_seas"
            ),
            checkLessonId = "geo2-05-navahi-zisti",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 47,
            title = "جغرافیا یازدهم بخش سه",
            subtitle = "ناحیه سیاسی و ژئوپلیتیک و مطالعه موردی، درس نه تا یازده",
            lessonIds = listOf(
                "geo2-09-mana-va-mafhum-nahiye-siyasi",
                "geo2-10-keshvar-yek-nahiye-siyasi",
                "geo2-11-geopolitik",
                "geo_11_ch3_case_studies_sw_asia_europe"
            ),
            checkLessonId = "geo2-09-mana-va-mafhum-nahiye-siyasi",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 48,
            title = "جامعه شناسی یازدهم بخش یک",
            subtitle = "جهان فرهنگی و جهانی شدن، درس یک تا پنج",
            lessonIds = listOf(
                "soc2-01",
                "soc2-02",
                "soc2-03",
                "soc2-04",
                "soc2-05",
                "soc_11_ch1_cultural_world_globalization"
            ),
            checkLessonId = "soc2-01",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 49,
            title = "جامعه شناسی یازدهم بخش دو",
            subtitle = "ادامه کتاب یازدهم، درس شش تا ده",
            lessonIds = listOf(
                "soc2-06",
                "soc2-07",
                "soc2-08",
                "soc2-09",
                "soc2-10"
            ),
            checkLessonId = "soc2-06",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 50,
            title = "جامعه شناسی یازدهم بخش سه",
            subtitle = "پایان کتاب یازدهم و جمع بندی، درس یازده تا پانزده",
            lessonIds = listOf(
                "soc2-11",
                "soc2-12",
                "soc2-13",
                "soc2-14",
                "soc2-15"
            ),
            checkLessonId = "soc2-11",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 51,
            title = "فلسفه یازدهم",
            subtitle = "تمام ۱۲ درس رسمی فلسفه ۱ یازدهم (از آشنایی با فلسفه تا آزادی و سعادت) + جمع‌بندی فلاسفه یونان و اسلام",
            lessonIds = listOf(
                "phil1-01-ashnayi-ba-falsafeh",
                "phil1-02-rishehaye-falsafeh",
                "phil1-03-falsafe-va-zendegi",
                "phil1-04-abzarhaye-shenakht",
                "phil1-05-zendegi-bar-asas-andishe",
                "phil1-06-jahan-va-saraghaz",
                "phil1-07-zibayi-va-honar",
                "phil1-08-javedanegi-rooh",
                "phil1-09-chisti-ensan-1",
                "phil1-10-chisti-ensan-2",
                "phil1-11-ensan-mowjud-akhlaqgara",
                "phil1-12-azadi-ekhtiyar-saadat",
                "phil1-11-ch1-socrates-plato-aristotle",
                "phil1-11-ch2-farabi-ibnsina-suhrawardi"
            ),
            checkLessonId = "phil1-01-ashnayi-ba-falsafeh",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 52,
            title = "منطق دهم — بخش تکمیلی",
            subtitle = "قضیه، مربع تقابل، قیاس، استقرا، تمثیل و مغالطه",
            lessonIds = listOf(
                "logic1406-02-propositions-square-conversion",
                "logic1406-03-syllogism-reasoning",
                "logic1406-04-fallacies-deep",
                "logic1406-05-esteghra-tamsil"
            ),
            checkLessonId = "logic1406-02-propositions-square-conversion",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 53,
            title = "روان شناسی یازدهم",
            subtitle = "مکتب‌ها، رشد (اریکسون)، تفکر، انگیزه و نگرش، استرس و سبک زندگی سالم (۸ درس کامل)",
            lessonIds = listOf(
                "psych_01_grade11_1404_complete",
                "psych_11_ch1_schools_and_development",
                "psych1406-erikson-stages",
                "psych_11_ch3_thinking_problem_solving",
                "psy1406-02-emotion-needs",
                "psych1406-07-negaresh",
                "psych_11_ch4_stress_mental_health",
                "psy1406-04-mental-health",
                "psych1406-08-sabk-zendegi-salem"
            ),
            checkLessonId = "psych_01_grade11_1404_complete",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 54,
            title = "انگلیسی یازدهم و انسان و محیط زیست",
            subtitle = "تمام ۳ درس ویژن ۲ + تمام ۷ فصل رسمی انسان و محیط زیست یازدهم",
            lessonIds = listOf(
                "english_11_vision2_lesson1_healthy_lifestyle",
                "eng11-vision2-lesson1-quantifiers",
                "english_11_vision2_lesson2_gerund_infinitive",
                "english_11_vision2_lesson3_culture_and_art",
                "eng11-vision2-lesson3-conditionals1",
                "mohit11-ch01-water",
                "mohit11-ch02-soil",
                "mohit11-ch03-air",
                "mohit11-ch04-biodiversity",
                "mohit11-ch05-energy",
                "mohit11-ch06-waste",
                "mohit11-ch07-tourism",
                "mohit11-01-water-soil-air",
                "mohit11-02-biodiversity-waste-tourism"
            ),
            checkLessonId = "english_11_vision2_lesson1_healthy_lifestyle",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 55,
            title = "ریاضی و آمار یازدهم",
            subtitle = "گزاره‌ها و منطق، توابع خطی/قدرمطلق/پله‌ای/نمایی، شاخص‌های آماری، درون‌یابی و سری زمانی",
            lessonIds = listOf(
                "math2-11-ch1-logic-propositions",
                "math2-11-ch2-step-abs-functions",
                "math2-11-ch3-indices-interpolation",
                "math_05c_grade11_functions_indices",
                "math_08_logic_propositions",
                "math_11_grade11_functions_exponential",
                "math_07_grade12_regression_time_series"
            ),
            checkLessonId = "math2-11-ch1-logic-propositions",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 56,
            title = "فارسی دوازدهم",
            subtitle = "نحو، نقش‌های دستوری، واژه و املا + تمام درس‌های رسمی فارسی ۳ دوازدهم",
            lessonIds = listOf(
                "farsi_12_ch1_syntax_noun_phrase_realms",
                "farsi_12_ch2_final_exam_vocab_spelling_authors",
                "farsi_04_advanced_syntax_pronoun_shift",
                "farsi_01_syntax_roles_groups",
                "farsi_02_vocab_spelling_3_realms",
                "far1406-01-shokr-nemat",
                "far1406-02-mast-hoshiyar",
                "far1406-03-azadi",
                "far1406-05-damavandiyeh",
                "far1406-06-naynameh",
                "far1406-07-haghighate-eshgh",
                "far3-08-az-pariz-ta-paris",
                "far3-09-kavir",
                "far3-10-fasl-shokufayi",
                "far3-11-an-shab-aziz",
                "far3-12-gozar-siyavash-az-atash",
                "far3-13-khan-hashtom",
                "far3-14-si-morgh-va-simorgh",
                "far3-16-kabab-ghaz",
                "far3-17-khande-to",
                "far3-18-eshgh-javdani"
            ),
            checkLessonId = "farsi_12_ch1_syntax_noun_phrase_realms",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 57,
            title = "نگارش دوازدهم",
            subtitle = "شش درس نگارش سه، خاطره و سفرنامه و توصیف و قالب‌های نمره بیست نهایی",
            lessonIds = listOf(
                "neg3-01",
                "neg3-02",
                "neg3-03",
                "neg3-04",
                "neg3-05",
                "neg3-06",
                "negaresh_02_grade12_final_20_templates",
                "farsi_03_negaresh_final_exam_20",
                "neg1406-01-khatereh",
                "neg1406-02-safarnameh",
                "neg1406-03-tosif",
                "neg1406-04-zendeginameh"
            ),
            checkLessonId = "neg3-01",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 58,
            title = "عربی دوازدهم",
            subtitle = "لای نفی جنس و حال و استثنا و تمییز و منادا و مفعول مطلق",
            lessonIds = listOf(
                "ar12-01-lesson1-la-nafy-jins",
                "ar12-02-lesson2-hal",
                "ar12-03-lesson3-istithna-tamyiz",
                "ar12-04-lesson4-5-monada-mafoul-ialal",
                "arabic_03_grade12_rules"
            ),
            checkLessonId = "ar12-01-lesson1-la-nafy-jins",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 59,
            title = "دینی دوازدهم بخش یک",
            subtitle = "هستی‌بخش، یگانه بی‌همتا، توحید و سبک زندگی، فقط برای تو و قدرت پرواز، درس یک تا پنج",
            lessonIds = listOf(
                "dini3-01-hasti-bakhsh",
                "dini3-02-yegane-bi-hamta",
                "dini3-03-towhid-va-sabk-zendegi",
                "dini3-04-faghat-baraye-to",
                "dini3-05-qodrat-parvaz"
            ),
            checkLessonId = "dini3-01-hasti-bakhsh",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 60,
            title = "دینی دوازدهم بخش دو",
            subtitle = "سنت های خدا در زندگی و بازگشت و پایه های استوار، درس شش تا ده",
            lessonIds = listOf(
                "dini3-06-sonnathaye-khodavand-dar-zendegi",
                "dini3-07-dar-gero-kar-khish",
                "dini3-08-bazgasht",
                "dini3-09-zendegi-dar-donyaye-emruz-va-amal-be-ahkam-elahi",
                "dini3-10-payehaye-ostovar"
            ),
            checkLessonId = "dini3-06-sonnathaye-khodavand-dar-zendegi",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 61,
            title = "دینی دوازدهم بخش سه",
            subtitle = "عصر شکوفایی و تمدن جدید و مسئولیت بزرگ ما، درس یازده تا سیزده",
            lessonIds = listOf(
                "dini3-11-asr-shokoufai",
                "dini3-12-negahi-be-tamadon-jadid",
                "dini3-13-masouliyat-bozorg-ma"
            ),
            checkLessonId = "dini3-11-asr-shokoufai",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 62,
            title = "تاریخ دوازدهم بخش یک",
            subtitle = "افشار و زند و قاجار و مشروطه، درس یک تا چهار",
            lessonIds = listOf(
                "hist3-01",
                "hist3-02",
                "hist3-03",
                "hist3-04",
                "hist_12_ch1_afshar_zand_qajar_constitution"
            ),
            checkLessonId = "hist3-01",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 63,
            title = "تاریخ دوازدهم بخش دو",
            subtitle = "پهلوی و نفت و ملی شدن و انقلاب، درس پنج تا هشت",
            lessonIds = listOf(
                "hist3-05",
                "hist3-06",
                "hist3-07",
                "hist3-08",
                "hist_12_ch2_pahlavi_oil_nationalization_revolution"
            ),
            checkLessonId = "hist3-05",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 64,
            title = "تاریخ دوازدهم بخش سه",
            subtitle = "پایان کتاب دوازدهم و جمع بندی، درس نه تا دوازده",
            lessonIds = listOf(
                "hist3-09",
                "hist3-10",
                "hist3-11",
                "hist3-12"
            ),
            checkLessonId = "hist3-09",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 65,
            title = "جغرافیا دوازدهم",
            subtitle = "تمام ۶ درس رسمی جغرافیا ۳ کاربردی: مکان‌یابی، آب و خاک، حمل‌ونقل، مخاطرات و مدیریت بحران + فنون GIS",
            lessonIds = listOf(
                "geo3-01-joghrafia-karbordi",
                "geo3-02-makanyabi-shahri-roostayi",
                "geo3-03-modiriyat-ab-khak-gardeshgari",
                "geo3-04-transport-management",
                "geo3-05-shenakht-mokhaterat-tabiyi",
                "geo3-06-crisis-management",
                "geo_12_ch1_applied_geography_hazards",
                "geo_12_ch2_climate_spatial_planning_gis",
                "geo3-skills-geo-techniques"
            ),
            checkLessonId = "geo3-01-joghrafia-karbordi",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 66,
            title = "جامعه شناسی دوازدهم بخش یک",
            subtitle = "سه رویکرد به علوم اجتماعی، درس یک تا چهار",
            lessonIds = listOf(
                "soc3-01",
                "soc3-02",
                "soc3-03",
                "soc3-04",
                "soc_12_ch1_three_approaches_social_sciences"
            ),
            checkLessonId = "soc3-01",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 67,
            title = "جامعه شناسی دوازدهم بخش دو",
            subtitle = "نظم اجتماعی و خانواده و سیاست، درس پنج تا هفت",
            lessonIds = listOf(
                "soc3-05",
                "soc3-06",
                "soc3-07",
                "soc_12_ch2_social_order_family_policy"
            ),
            checkLessonId = "soc3-05",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 68,
            title = "جامعه شناسی دوازدهم بخش سه",
            subtitle = "پایان کتاب دوازدهم و جمع بندی، درس هشت تا ده",
            lessonIds = listOf(
                "soc3-08",
                "soc3-09",
                "soc3-10"
            ),
            checkLessonId = "soc3-08",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 69,
            title = "فلسفه دوازدهم بخش یک",
            subtitle = "هستی و چیستی و جهان ممکنات و علت و معلول و خدا",
            lessonIds = listOf(
                "phil2-01-hasti-va-chisti",
                "phil2-02-jahan-momkenat",
                "phil2-03-jahan-elli-malooli",
                "phil2-04-kodam-tasvir",
                "phil2-05-khoda-dar-falsafe-1",
                "phil2-06-khoda-dar-falsafe-2"
            ),
            checkLessonId = "phil2-01-hasti-va-chisti",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 70,
            title = "فلسفه دوازدهم بخش دو",
            subtitle = "عقل در دوره جدید، مراحل رشد عقل، آغاز فلسفه و دوره‌های حکمت اسلامی و معاصر",
            lessonIds = listOf(
                "phil2-07-aghl-1",
                "phil2-07-details-aghl-dore-jadid",
                "phil2-08-aghl-2",
                "phil2-08-stages-roshd-aghl",
                "phil2-09-aghaz-falsafeh",
                "phil2-10-dowreh-miyani",
                "phil2-11-dowran-motakhkher",
                "phil2-12-hekmat-moaser"
            ),
            checkLessonId = "phil2-07-aghl-1",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 71,
            title = "فنون و عروض دوازدهم",
            subtitle = "تمام ۱۲ درس رسمی علوم و فنون ۳ (تاریخ ادبیات، سبک‌شناسی، عروض ناهمسان، اختیارات، ایهام و حس‌آمیزی)",
            lessonIds = listOf(
                "fon3-01-tarikh-12-13-bazgasht-bidari",
                "fon3-02-music-bases",
                "fon3-03-moraat-tazmin",
                "fon3-04-sabkshenasi-12-13",
                "fon3-05-licenses-verbal",
                "fon3-06-tazad-motanaghez",
                "fon3-07-tarikh-14-moaser-enghelab",
                "fon3-08-licenses-metric",
                "fon3-09-eghraq-iham",
                "fon3-10-sabkshenasi-moaser-enghelab",
                "fon3-11-nimai-meter",
                "fon3-12-hesamizi",
                "fonoon_12_ch1_history_hindi_bazgasht",
                "fonoon_04_grade12_lafo_nashr_esloob_hasan",
                "arooz12-01-dowri",
                "arooz12-02-meters12",
                "arooz12-03-licenses",
                "arooz12-04-ghafieh-advanced"
            ),
            checkLessonId = "fon3-01-tarikh-12-13-bazgasht-bidari",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 72,
            title = "ریاضی و آمار دوازدهم",
            subtitle = "دنباله‌های حسابی و هندسی، شمارش، پیشامدهای مستقل، احتمال شرطی و معادلات نمایی",
            lessonIds = listOf(
                "math_05_sequences_arithmetic",
                "math_05d_sequences_arithmetic_deep",
                "math_05e_sequences_geometric_deep",
                "math_07_combinatorics_probability",
                "math3-12-ch1-independent-events",
                "math_10_conditional_probability",
                "math-gap-12-exponential-radical-equations"
            ),
            checkLessonId = "math_05_sequences_arithmetic",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 73,
            title = "انگلیسی دوازدهم، سلامت و بهداشت و هویت اجتماعی",
            subtitle = "تمام ۳ درس ویژن ۳ + تمام ۸ فصل سلامت و بهداشت ۱۲ + تمام ۱۰ درس هویت اجتماعی ۱۲ ویژه نمره ۲۰ نهایی",
            lessonIds = listOf(
                "eng1406-01-vision3-appreciation",
                "eng1406-02-vision3-look-it-up",
                "eng1406-03-vision3-renewable-energy",
                "eng12-vision3-lesson1-2-3-final",
                "salamat12-ch01-lifestyle-dimensions",
                "salamat12-ch02-nutrition-bmi-pyramid",
                "salamat12-ch03-personal-hygiene-sleep",
                "salamat12-ch04-noncommunicable-diseases",
                "salamat12-ch05-communicable-diseases",
                "salamat12-ch06-mental-health-stress",
                "salamat12-ch07-accidents-first-aid",
                "salamat12-ch08-ergonomics-environment",
                "gen_01_salamat_grade12_1405",
                "hoviyat12-l01-what-is-identity",
                "hoviyat12-l02-ascribed-achieved-dimensions",
                "hoviyat12-l03-social-mobility",
                "hoviyat12-l04-identity-reproduction",
                "hoviyat12-l05-iranian-identity-layers",
                "hoviyat12-l06-islamic-iranian-synthesis",
                "hoviyat12-l07-colonialism-identity-crisis",
                "hoviyat12-l08-islamic-awakening-revolution",
                "hoviyat12-l09-globalization-vs-globalism",
                "hoviyat12-l10-media-and-protecting-identity",
                "hoviyat12-final20-comparative-bank",
                "gen_02_hoviyat_family_grade12_1405"
            ),
            checkLessonId = "eng1406-01-vision3-appreciation",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 74,
            title = "اقتصاد دهم — بخش تکمیلی",
            subtitle = "تولید ناخالص، تورم، تعادل بازار، مالیات و روش‌های چشمی مسائل",
            lessonIds = listOf(
                "econ_03_gdp_inflation_unemployment_budget",
                "econ_04_market_equilibrium_curves",
                "econ_05_tax_gini_distribution",
                "econ_full_math_mastery",
                "eco-quick-03",
                "eco-quick-04",
                "eco-quick-05",
                "eco-quick-06"
            ),
            checkLessonId = "econ_03_gdp_inflation_unemployment_budget",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 75,
            title = "جمع بندی دوازدهم",
            subtitle = "مرور کامل کتاب های دوازدهم در یک نگاه",
            lessonIds = listOf(
                "soc_03_grade12_1405_complete",
                "dini_03_grade12_1405_complete",
                "geo_03_grade12_1405",
                "hist_03_grade12_1405"
            ),
            checkLessonId = "soc_03_grade12_1405_complete",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 76,
            title = "نقشه راه فرهنگیان",
            subtitle = "آزمون فرهنگیان چیست و سند تحول چه می گوید",
            lessonIds = listOf(
                "farh-src-01-roadmap-exam-1405",
                "far_01_roadmap_1406",
                "farh1406-01-sanad-tahavol"
            ),
            checkLessonId = "farh-src-01-roadmap-exam-1405",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 77,
            title = "مهارت معلمی قرائتی بخش یک",
            subtitle = "ارزش و ویژگی ها و وظیفه های معلم، فصل یک تا سه",
            lessonIds = listOf(
                "farh-src-02-qaraati-ch1-value",
                "farh-src-03-qaraati-ch2-attributes",
                "farh-src-04-qaraati-ch3-duties"
            ),
            checkLessonId = "farh-src-02-qaraati-ch1-value",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 78,
            title = "مهارت معلمی قرائتی بخش دو",
            subtitle = "روش های معلمی قرائتی به زبان ساده و کامل",
            lessonIds = listOf(
                "far_02_gharaati_talim",
                "far_08_qaraati_teacher_methods_complete"
            ),
            checkLessonId = "far_02_gharaati_talim",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 79,
            title = "تعلیم و تربیت اسلامی",
            subtitle = "تربیت اسلامی و دین و زندگی ویژه فرهنگیان",
            lessonIds = listOf(
                "farh1406-02-talim-tarbiyat-eslami",
                "far_05_dini_farhangian_ensani"
            ),
            checkLessonId = "farh1406-02-talim-tarbiyat-eslami",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 80,
            title = "دین و زندگی ویژه فرهنگیان",
            subtitle = "محدوده درست دین دو و جمع بندی دین هر سه پایه",
            lessonIds = listOf(
                "farh-src-05-dini-correct-range",
                "far_08_dini_complete_10_11_12_1406"
            ),
            checkLessonId = "farh-src-05-dini-correct-range",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 81,
            title = "هوش و استعداد معلمی بخش یک",
            subtitle = "هوش معلمی یعنی چه و سوال های کمی و طبقه بندی",
            lessonIds = listOf(
                "far_03_teacher_intelligence",
                "farh-src-06-housh-quantitative",
                "farh-src-07-housh-classification"
            ),
            checkLessonId = "far_03_teacher_intelligence",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 82,
            title = "هوش و استعداد معلمی بخش دو",
            subtitle = "هوش کلامی و منطقی و ریاضی و استدلال معلمی",
            lessonIds = listOf(
                "far_03a_verbal_logical_math_intelligence_full",
                "far_09_teacher_aptitude_reasoning"
            ),
            checkLessonId = "far_03a_verbal_logical_math_intelligence_full",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 83,
            title = "مصاحبه فرهنگیان",
            subtitle = "سناریوهای مصاحبه انسانی و نوشتن کانون",
            lessonIds = listOf(
                "far_04_interview_humanities",
                "far_06_comprehensive_interview_scenarios",
                "farh-src-08-kanoon-writing"
            ),
            checkLessonId = "far_04_interview_humanities",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 84,
            title = "جدول ها و مرور فرهنگیان",
            subtitle = "جدول های جمع بندی انسانی و دستور فارسی هر سه پایه",
            lessonIds = listOf(
                "far_07_konkoor_full_package_humanities_tables",
                "far_09_farsi_grammar_1_to_12_1406",
                "far_10_remaining_humanities_books_10_11_12",
                "farhangian_04_mnemonics_final20"
            ),
            checkLessonId = "far_07_konkoor_full_package_humanities_tables",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 85,
            title = "جمع‌بندی و آزمون فرهنگیان سال‌های پیش",
            subtitle = "مرور ضرایب و تله‌های فرهنگیان + ورود به آزمون‌های واقعی ۱۴۰۳ تا ۱۴۰۵",
            lessonIds = listOf(
                "farh-1406-01",
                "farh-1406-02",
                "farh-src-01-roadmap-exam-1405",
                "farhangian_04_mnemonics_final20"
            ),
            checkLessonId = "farh-1406-01",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 86,
            title = "جمع‌بندی و کنکور عربی",
            subtitle = "کلیدهای طلایی ترجمه، جدول‌های ۱۰۰٪ و تکنیک‌های سریع تست عربی",
            lessonIds = listOf(
                "arabic_05_konkoor_translation_keys",
                "arabic_06_konkoor_100_tables_and_traps",
                "arabic_ultra_fast_techniques",
                "ar-tip-01",
                "ar-tip-02"
            ),
            checkLessonId = "arabic_05_konkoor_translation_keys",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 87,
            title = "جمع‌بندی و کنکور فارسی و فنون",
            subtitle = "دام‌های آرایه‌های ادبی، کل تاریخ ادبیات ۱۰ تا ۱۲ و تقطیع سریع عروض",
            lessonIds = listOf(
                "fonoon_06_advanced_konkoor_arrayeh_traps",
                "fonoon_07_complete_literary_history_10_11_12",
                "arooz_06_konkoor_100_speed_scansion",
                "arooz_fonoon_ultra_fast_techniques"
            ),
            checkLessonId = "fonoon_06_advanced_konkoor_arrayeh_traps",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 88,
            title = "جمع‌بندی و کنکور دینی",
            subtitle = "سنت‌های الهی و برزخ + جمع‌بندی کامل دین و زندگی ۱۰، ۱۱ و ۱۲",
            lessonIds = listOf(
                "dini_04_divine_laws_sunan_barzakh",
                "far_08_dini_complete_10_11_12_1406",
                "site-sub-08"
            ),
            checkLessonId = "dini_04_divine_laws_sunan_barzakh",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 89,
            title = "جمع‌بندی و کنکور تاریخ و جغرافیا",
            subtitle = "جداول عهدنامه‌ها و پادشاهان، اقلیم و رودها و تجربه رتبه‌های برتر",
            lessonIds = listOf(
                "hist_04_treaties_kings_konkoor_tables",
                "hist_05_safavid_constitutional_oil",
                "geo_04_iran_climate_rivers_gis",
                "site-sub-06",
                "site-sub-10"
            ),
            checkLessonId = "hist_04_treaties_kings_konkoor_tables",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 90,
            title = "جمع‌بندی و کنکور جامعه و اقتصاد",
            subtitle = "دایرةالمعارف جامعه‌شناسی ۱۰ تا ۱۲ + شگردهای سریع مسائل اقتصاد",
            lessonIds = listOf(
                "soc_master_10_11_12_full_encyclopedia",
                "soc-tip-01",
                "soc-tip-02",
                "econ_02_math_problems_shortcuts_100",
                "economics_speed_shortcuts_master"
            ),
            checkLessonId = "soc_master_10_11_12_full_encyclopedia",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 91,
            title = "جمع‌بندی و کنکور فلسفه، منطق و روان‌شناسی",
            subtitle = "جداول ۱۰۰٪ فلسفه ۱۱ و ۱۲، تسلط منطق و نکات پرتکرار روان‌شناسی",
            lessonIds = listOf(
                "phil_08_konkoor_100_master_tables",
                "phil_09_khodemoni_philosophy_11_12_complete",
                "phil-tip-01",
                "logic_phil_complete_mastery",
                "psych-tip-01"
            ),
            checkLessonId = "phil_08_konkoor_100_master_tables",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 92,
            title = "جمع‌بندی و کنکور ریاضی و آمار",
            subtitle = "میانبرهای ۸۰٪ کنکور ریاضی انسانی، معادلات نمایی و واریانس کاربردی",
            lessonIds = listOf(
                "math_12_konkoor_80_percent_shortcuts",
                "math-gap-12-exponential-radical-equations",
                "math-gap-12-variance-applied"
            ),
            checkLessonId = "math_12_konkoor_80_percent_shortcuts",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 93,
            title = "آمادگی کنکور سراسری واقعی ۱۴۰۳",
            subtitle = "تکنیک‌های مدیریت جلسه کنکور + ورود به دفترچه‌های واقعی ۱۴۰۳",
            lessonIds = listOf(
                "study_03_konkoor_test_strategy_final20",
                "persian_internet_konkoor_gems"
            ),
            checkLessonId = "study_03_konkoor_test_strategy_final20",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 94,
            title = "آمادگی کنکور سراسری واقعی ۱۴۰۴",
            subtitle = "بسته جداول کل انسانی و مرور رمزگردانی‌ها + ورود به دفترچه‌های واقعی ۱۴۰۴",
            lessonIds = listOf(
                "far_07_konkoor_full_package_humanities_tables",
                "arabic_04_mnemonics_final20",
                "fonoon_04_mnemonics_final20"
            ),
            checkLessonId = "far_07_konkoor_full_package_humanities_tables",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 95,
            title = "آمادگی کنکور سراسری واقعی ۱۴۰۵",
            subtitle = "مرور رمزگردانی فلسفه، انگلیسی نهایی و کتاب‌های مهارتی + دفترچه ۱۴۰۵",
            lessonIds = listOf(
                "philo_07_mnemonics_final20",
                "english_full_nahaee_konkoor",
                "far_10_remaining_humanities_books_10_11_12"
            ),
            checkLessonId = "philo_07_mnemonics_final20",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 96,
            title = "نهایی فارسی دوازدهم — بخش یک",
            subtitle = "مرور درس‌های ۱ تا ۷ فارسی ۳ برای امتحان نهایی + بانک سوالات نهایی ۱۴۰۵",
            lessonIds = listOf(
                "far1406-01-shokr-nemat",
                "far1406-02-mast-hoshiyar",
                "far1406-03-azadi",
                "far1406-05-damavandiyeh",
                "far1406-06-naynameh",
                "far1406-07-haghighate-eshgh"
            ),
            checkLessonId = "far1406-01-shokr-nemat",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 97,
            title = "نهایی فارسی دوازدهم — بخش دو",
            subtitle = "مرور درس‌های ۸ تا ۱۳ فارسی ۳ + واژگان و املای قطعی نهایی",
            lessonIds = listOf(
                "far3-08-az-pariz-ta-paris",
                "far3-09-kavir",
                "far3-10-fasl-shokufayi",
                "far3-11-an-shab-aziz",
                "far3-12-gozar-siyavash-az-atash",
                "far3-13-khan-hashtom"
            ),
            checkLessonId = "far3-08-az-pariz-ta-paris",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 98,
            title = "نهایی سال‌های پیش و دروس عمومی دوازدهم",
            subtitle = "بانک سوالات پرتکرار نهایی هویت، سلامت، فارسی و نگارش + ورود به آرشیو نهایی",
            lessonIds = listOf(
                "hoviyat_master_grade12_final20",
                "salamat_master_grade12_final20",
                "farsi_12_ch2_final_exam_vocab_spelling_authors",
                "negaresh_02_grade12_final_20_templates"
            ),
            checkLessonId = "hoviyat_master_grade12_final20",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 99,
            title = "جمع‌بندی نهایی خرداد ۱۴۰۵ برای همهٔ دروس غیرفارسی",
            subtitle = "بارم‌بندی، خط‌قرمزهای تصحیح و آزمون ۲۰سؤالهٔ شبیه‌ساز نهایی عربی، دینی، ریاضی، فنون، انگلیسی، فلسفه، جامعه، تاریخ و جغرافیا",
            lessonIds = listOf(
                "final1405-01-arabic-dini-nahaee",
                "final1405-02-math-fonoon-english-nahaee",
                "final1405-03-phil-soc-hist-geo-nahaee"
            ),
            checkLessonId = "final1405-01-arabic-dini-nahaee",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 100,
            title = "شبیه‌ساز کامل کنکور انسانی و فرهنگیان ۱۴۰۶",
            subtitle = "استراتژی مدیریت زمان سه دفترچه + آزمون جامع ۲۵سؤالهٔ شبیه‌ساز کنکور انسانی و فرهنگیان ۱۴۰۶ با کلید و پاسخ تشریحی",
            lessonIds = listOf(
                "konkoor1406-sim-01-booklet1-strategy",
                "konkoor1406-sim-02-booklet2-farhangian"
            ),
            checkLessonId = "konkoor1406-sim-01-booklet1-strategy",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        )
    )
}
