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
    /**
     * قدم‌های مسیر با شناسه‌های نهایی: شناسهٔ درسی که بخش‌های محتوا کنار گذاشته‌اند (LessonIdAliases) به درس کتاب‌محور v7
     * نگاشت و تکرار حذف می‌شود؛ پس مسیر هیچ‌وقت به درس حذف‌شده یا اختیاری اشاره نمی‌کند.
     */
    val steps: List<LearningPathStep> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        rawSteps.map { step ->
            step.copy(
                lessonIds = step.lessonIds.map { com.example.data.LessonIdAliases.resolve(it) }.distinct(),
                checkLessonId = if (step.checkLessonId.isBlank()) step.checkLessonId else com.example.data.LessonIdAliases.resolve(step.checkLessonId)
            )
        }
    }

    private val rawSteps: List<LearningPathStep> = listOf(
        LearningPathStep(
            stepNumber = 1,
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
            stepNumber = 2,
            title = "عروض و قافیه دهم از زیرِ صفر",
            subtitle = "دست‌زدن، هجا، خط عروضی، تقطیع (U و –) و قواعد قافیه از صفرِ صفر",
            lessonIds = listOf(
                "arooz_00_clapping_zero",
                "arooz_01_syllables_zero",
                "arooz_02_cutting_u_dash",
                "fon1-08-vazn-sher-farsi",
                "fon1-11-ghafieh",
                "arooz_04_ghafieh_rules"
            ),
            checkLessonId = "arooz_00_clapping_zero",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 3,
            title = "عربی دهم",
            subtitle = "عربی، زبان قرآن ۱ به ترتیب کتاب: مرور صیغه‌ها، عدد، ثلاثی مزید، جملهٔ اسمیه و فعلیه، اعراب، مجهول، جارّ و مجرور (درس ۱ تا ۸)",
            lessonIds = listOf(
                "ar1406-01-word-types-sigha",
                "ar1406-02-past-present-tenses",
                "ar1406-03-mujarrad-mazeed-1",
                "ar1406-04-mazeed-2",
                "ar1406-05-lesson5-nominal-sentence",
                "ar10-06-lesson6-majhool-naeb-fael",
                "ar10-07-lesson7-moshtaghat",
                "gap-ar-01"
            ),
            checkLessonId = "ar1406-01-word-types-sigha",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 4,
            title = "ریاضی و آمار دهم",
            subtitle = "معادله درجه دوم، توان و ریشه، تابع و دامنه، آمار، صدک‌ها و نمایش داده‌ها",
            lessonIds = listOf(
                "math1-z01-shomaresh-arzesh-makani",
                "math1-z02-jam-tafrigh",
                "math1-z03-zarb-taghsim",
                "math1-z04-manfi-alamat",
                "math1-z05-tartib-amaliat",
                "math1-r1-adad-kasr-darsad",
                "math1-z07-ashar",
                "math1-z08-darsad-nesbat",
                "math1-r2-alamat-tavan-radikal",
                "math1-r3-jabr-ettehad-tajzie",
                "math1-r4-moadele1-mokhtasat-majmooe",
                "math1-z12-mokhtasat-majmooe",
                "math1-f1-d1-moadele-masael-tosifi",
                "math1-f1-d2-hal-moadele-daraje2",
                "math1-f1-d3-moadele-gooya",
                "math1-f2-d1-mafhoom-tabe",
                "math1-f2-d2-zabete-jabri",
                "math1-f2-d3-nemoodar-khatti",
                "math1-f2-d4-nemoodar-daraje2",
                "math1-f3-d1-gerdavari-dadeha",
                "math1-f3-d2-gerayesh-be-markaz",
                "math1-f3-d3-paraakandegi",
                "math1-f4-d1-nemoodar-yek-motaghayyere",
                "math1-f4-d2-nemoodar-chand-motaghayyere"
            ),
            checkLessonId = "math1-f1-d2-hal-moadele-daraje2",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 5,
            title = "دینی دهم بخش یک",
            subtitle = "هدف زندگی، پر پرواز، خود حقیقی، پنجره‌ای به روشنایی و آیندهٔ روشن — درس یک تا پنج",
            lessonIds = listOf(
                "dini1-01",
                "dini1-02",
                "dini1-03",
                "dini1-04",
                "dini1-05"
            ),
            checkLessonId = "dini1-01",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 6,
            title = "دینی دهم بخش دو",
            subtitle = "منزلگاه بعد، واقعهٔ بزرگ، فرجام کار و آهنگ سفر — درس شش تا نه",
            lessonIds = listOf(
                "dini1-06",
                "dini1-07",
                "dini1-08",
                "dini1-09"
            ),
            checkLessonId = "dini1-06",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 7,
            title = "دینی دهم بخش سه",
            subtitle = "اعتماد بر او، دوستی با خدا، یاری از نماز و روزه، فضیلت آراستگی و زیبایی پوشیدگی — درس ده تا چهارده",
            lessonIds = listOf(
                "dini1-10",
                "dini1-11",
                "dini1-12",
                "dini1-13",
                "dini1-14"
            ),
            checkLessonId = "dini1-10",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 8,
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
            stepNumber = 9,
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
            stepNumber = 10,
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
            stepNumber = 11,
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
                "fon1-12-jenas-anvae"
            ),
            checkLessonId = "fon1-12-jenas-anvae",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 12,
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
            stepNumber = 13,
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
            stepNumber = 14,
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
            stepNumber = 15,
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
            stepNumber = 16,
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
            stepNumber = 17,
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
            stepNumber = 18,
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
            stepNumber = 19,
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
                "eco-new-14-pasandaz-sarmayegozari"
            ),
            checkLessonId = "eco-new-01-kasbokar-karafarini",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 20,
            title = "منطق دهم",
            subtitle = "مفهوم و مصداق و تعریف، درس یک تا پنج منطق",
            lessonIds = listOf(
                "logic10-01-manatigh-meaning",
                "logic10-03-mafhoom-mesdagh",
                "logic10-04-tarif"
            ),
            checkLessonId = "logic10-01-manatigh-meaning",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 21,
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
                "fon2-12-kenayeh"
            ),
            checkLessonId = "fon2-01-tarikh-qarn-7-8-9",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 22,
            title = "عروض یازدهم: اوزان سماعی و بحرها",
            subtitle = "تسلط کامل بر هزج، رجز، رمل، مضارع، مجتث، متقارب و اوزان همسان و ناهمسان",
            lessonIds = listOf(
                "arooz_03_samaei_rhythms",
                "arooz_11_ch2_nahamsan_meters"
            ),
            checkLessonId = "arooz_03_samaei_rhythms",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 23,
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
            stepNumber = 24,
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
            stepNumber = 25,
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
            stepNumber = 26,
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
            stepNumber = 27,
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
            stepNumber = 28,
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
            stepNumber = 29,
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
            stepNumber = 30,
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
            stepNumber = 31,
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
            stepNumber = 32,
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
            stepNumber = 33,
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
            stepNumber = 34,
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
            stepNumber = 35,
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
            stepNumber = 36,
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
            stepNumber = 37,
            title = "منطق دهم — بخش تکمیلی",
            subtitle = "قضیه، مربع تقابل، قیاس، استقرا، تمثیل و مغالطه",
            lessonIds = listOf(
                "logic10-07-taghabol-aks",
                "logic10-08-ghiyas-eghterani",
                "logic10-10-sanjeshgari",
                "logic10-05-estedlal-esteghrayi"
            ),
            checkLessonId = "logic10-07-taghabol-aks",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 38,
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
            stepNumber = 39,
            title = "انگلیسی یازدهم (ویژن ۲)",
            subtitle = "تمام ۳ درس رسمی انگلیسی یازدهم (ویژن ۲): واژگان، گرامر کمیت‌ها، مصدر و شرطی نوع اول",
            lessonIds = listOf(
                "english_11_vision2_lesson1_healthy_lifestyle",
                "eng11-vision2-lesson1-quantifiers",
                "english_11_vision2_lesson2_gerund_infinitive",
                "english_11_vision2_lesson3_culture_and_art",
                "eng11-vision2-lesson3-conditionals1"
            ),
            checkLessonId = "english_11_vision2_lesson1_healthy_lifestyle",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 40,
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
            stepNumber = 41,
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
            stepNumber = 42,
            title = "عروض دوازدهم: اختیارات شاعری و ۱۶ وزن کنکور",
            subtitle = "اوزان دوری، کامل و منسرح، اختیارات زبانی و وزنی، عیوب قافیه و جمع‌بندی ۱۶ وزن کنکور",
            lessonIds = listOf(
                "arooz_03b_poetic_licenses",
                "arooz_05_all_16_konkoor_meters"
            ),
            checkLessonId = "arooz_03b_poetic_licenses",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 43,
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
            stepNumber = 44,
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
            stepNumber = 45,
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
            stepNumber = 46,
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
            stepNumber = 47,
            title = "تاریخ دوازدهم بخش یک",
            subtitle = "تاریخ‌نگاری، افشار و زند، قاجار، مشروطه و جنگ جهانی اول؛ درس ۱ تا ۶",
            lessonIds = listOf(
                "hist3-01",
                "hist3-02",
                "hist3-03",
                "hist3-04",
                "hist3-05",
                "hist3-06"
            ),
            checkLessonId = "hist3-01",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 48,
            title = "تاریخ دوازدهم بخش دو",
            subtitle = "رضاشاه، جنگ جهانی دوم، ملی شدن نفت، انقلاب اسلامی و دفاع مقدس؛ درس ۷ تا ۱۲",
            lessonIds = listOf(
                "hist3-07",
                "hist3-08",
                "hist3-09",
                "hist3-10",
                "hist3-11",
                "hist3-12"
            ),
            checkLessonId = "hist3-07",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 49,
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
            stepNumber = 50,
            title = "جغرافیا دوازدهم",
            subtitle = "۶ درس جغرافیا ۳ کاربردی (چاپ ۱۴۰۵): سکونتگاه‌ها، حمل‌ونقل، مخاطرات طبیعی + فنون GIS، UTC و GPS، سنجش از دور",
            lessonIds = listOf(
                "geo3-01",
                "geo3-02",
                "geo3-03",
                "geo3-04",
                "geo3-05",
                "geo3-06"
            ),
            checkLessonId = "geo3-01",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 51,
            title = "جامعه شناسی دوازدهم بخش یک",
            subtitle = "سه رویکرد به علوم اجتماعی، درس یک تا چهار",
            lessonIds = listOf(
                "soc3-01",
                "soc3-02",
                "soc3-03",
                "soc3-04"
            ),
            checkLessonId = "soc3-01",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 52,
            title = "جامعه شناسی دوازدهم بخش دو",
            subtitle = "نظم اجتماعی و خانواده و سیاست، درس پنج تا هفت",
            lessonIds = listOf(
                "soc3-05",
                "soc3-06",
                "soc3-07"
            ),
            checkLessonId = "soc3-05",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 53,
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
            stepNumber = 54,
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
            stepNumber = 55,
            title = "فلسفه دوازدهم بخش دو",
            subtitle = "عقل در دوره جدید، مراحل رشد عقل، آغاز فلسفه و دوره‌های حکمت اسلامی و معاصر",
            lessonIds = listOf(
                "phil2-07-aghl-1",
                "phil2-08-aghl-2",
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
            stepNumber = 56,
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
                "fonoon_04_grade12_lafo_nashr_esloob_hasan",
                "arooz12-01-dowri",
                "arooz12-04-ghafieh-advanced"
            ),
            checkLessonId = "fon3-01-tarikh-12-13-bazgasht-bidari",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 57,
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
            stepNumber = 58,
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
                "gen_01_salamat_grade12_1405"
            ),
            checkLessonId = "eng1406-01-vision3-appreciation",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 59,
            title = "اقتصاد دهم — بخش تکمیلی",
            subtitle = "تولید ناخالص، تورم، تعادل بازار، مالیات و روش‌های چشمی مسائل",
            lessonIds = listOf(
                "eco-new-09-tavarom",
                "eco-new-05-bazar",
                "eco-new-06-naghsh-dolat",
                "eco-new-11-roshd-pishraft",
                "eco-new-08-rokud-bikari-faqr"
            ),
            checkLessonId = "eco-new-09-tavarom",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 60,
            title = "جمع بندی دوازدهم",
            subtitle = "مرور کامل کتاب های دوازدهم در یک نگاه",
            lessonIds = listOf(
                "soc3-01",
                "dini_03_grade12_1405_complete",
                "geo3-01"
            ),
            checkLessonId = "soc3-01",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 61,
            title = "نقشه راه فرهنگیان",
            subtitle = "مسیر شش‌گامی پذیرش، وزن‌ها و شرط‌ها (دفترچهٔ ۱۴۰۵) و سند تحول",
            lessonIds = listOf(
                "farh7-zero-intro",
                "farh-src-01-roadmap-exam-1405",
                "farh7-admission-rules",
                "farh1406-01-sanad-tahavol"
            ),
            checkLessonId = "farh-src-01-roadmap-exam-1405",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 62,
            title = "مهارت معلمی قرائتی",
            subtitle = "فصل ۱ ارزش کار معلمی، فصل ۲ صفات معلم، فصل ۳ وظایف معلم",
            lessonIds = listOf(
                "farh7-zero-talim",
                "farh-src-02-qaraati-ch1-value",
                "farh-src-03-qaraati-ch2-attributes",
                "farh-src-04-qaraati-ch3-duties"
            ),
            checkLessonId = "farh-src-02-qaraati-ch1-value",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 63,
            title = "تعلیم و تربیت اسلامی: دین و زندگی ۱",
            subtitle = "درس ۹ تا ۱۴ دین و زندگی ۱ (عزم، توکل، دوستی با خدا، نماز و روزه، آراستگی، پوشیدگی)",
            lessonIds = listOf(
                "farh-src-05-dini-correct-range",
                "farh7-talim-rev-d1"
            ),
            checkLessonId = "farh-src-05-dini-correct-range",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 64,
            title = "تعلیم و تربیت اسلامی: دین و زندگی ۲",
            subtitle = "درس ۱۶ تا ۱۸ دین و زندگی ۲ (عزت نفس، زمینه‌های پیوند، پیوند مقدس)",
            lessonIds = listOf(
                "farh7-dini2-16-18",
                "farh7-talim-rev-d2"
            ),
            checkLessonId = "farh7-dini2-16-18",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 65,
            title = "مرور دین هر سه پایه",
            subtitle = "بانک پیام آیات و روایات دین و زندگی ۱ تا ۳",
            lessonIds = listOf(
                "far_08_dini_complete_10_11_12_1406"
            ),
            checkLessonId = "far_08_dini_complete_10_11_12_1406",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 66,
            title = "هوش و استعداد معلمی بخش یک",
            subtitle = "درک مفهوم متن و استدلال بر پایهٔ گزاره‌های منطقی",
            lessonIds = listOf(
                "farh7-zero-housh",
                "farh7-iq-01-text",
                "farh7-iq-02-logic"
            ),
            checkLessonId = "farh7-iq-01-text",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 67,
            title = "هوش و استعداد معلمی بخش دو",
            subtitle = "طبقه‌بندی و متغیرها، مقایسهٔ کمّی، مسائل عددی و هوش تصویری",
            lessonIds = listOf(
                "farh-src-07-housh-classification",
                "farh-src-06-housh-quantitative",
                "farh7-iq-05-numeric",
                "farh-auth-visual-iq",
                "farh7-iq-06-set-a",
                "farh7-iq-07-set-b",
                "farh7-iq-08-set-c"
            ),
            checkLessonId = "farh-src-07-housh-classification",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 68,
            title = "ارزیابی شایستگی معلمی",
            subtitle = "هفت ایستگاه روز ارزیابی، پرسش‌های رایج، بیان نوشتاری، موقعیت‌ها و مصاحبه",
            lessonIds = listOf(
                "farh7-asmt-01-stations",
                "farh7-asmt-02-questions",
                "farh-src-08-kanoon-writing",
                "farh-src-10-classroom-situational-judgment",
                "farh-src-11-interview-quran-ahkam-panel"
            ),
            checkLessonId = "farh7-asmt-01-stations",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 69,
            title = "جدول‌ها و مرور کنکور انسانی",
            subtitle = "جدول‌های جمع‌بندی انسانی و دستور فارسی هر سه پایه",
            lessonIds = listOf(
                "far_07_konkoor_full_package_humanities_tables",
                "far_09_farsi_grammar_1_to_12_1406"
            ),
            checkLessonId = "far_07_konkoor_full_package_humanities_tables",
            status = LearningPathStatus.READY,
            gapNote = ""
        ),
        LearningPathStep(
            stepNumber = 70,
            title = "برنامه و آزمون فرهنگیان سال‌های پیش",
            subtitle = "برنامهٔ مطالعهٔ ۱۴۰۶ + ورود به آزمون‌های واقعی تربیت معلم",
            lessonIds = listOf(
                "farh7-plan-01",
                "farh7-quick-review",
                "farh-src-01-roadmap-exam-1405"
            ),
            checkLessonId = "farh7-plan-01",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 71,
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
            stepNumber = 72,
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
            stepNumber = 73,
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
            stepNumber = 74,
            title = "جمع‌بندی و کنکور تاریخ و جغرافیا",
            subtitle = "جداول عهدنامه‌ها و پادشاهان، اقلیم و رودها و تجربه رتبه‌های برتر",
            lessonIds = listOf(
                "hist3-03",
                "hist3-09",
                "geo_04_iran_climate_rivers_gis",
                "site-sub-06"
            ),
            checkLessonId = "hist3-03",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 75,
            title = "جمع‌بندی و کنکور جامعه و اقتصاد",
            subtitle = "دایرةالمعارف جامعه‌شناسی ۱۰ تا ۱۲ + شگردهای سریع مسائل اقتصاد",
            lessonIds = listOf(
                "soc_master_10_11_12_full_encyclopedia",
                "soc-tip-01",
                "soc-tip-02",
                "eco-new-11-roshd-pishraft"
            ),
            checkLessonId = "soc_master_10_11_12_full_encyclopedia",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 76,
            title = "جمع‌بندی و کنکور فلسفه، منطق و روان‌شناسی",
            subtitle = "جداول ۱۰۰٪ فلسفه ۱۱ و ۱۲، تسلط منطق و نکات پرتکرار روان‌شناسی",
            lessonIds = listOf(
                "phil_08_konkoor_100_master_tables",
                "phil_09_khodemoni_philosophy_11_12_complete",
                "phil2-07-aghl-1",
                "logic10-07-taghabol-aks",
                "psych_02_sensation_memory_forgetting"
            ),
            checkLessonId = "phil_08_konkoor_100_master_tables",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 77,
            title = "جمع‌بندی و کنکور ریاضی و آمار",
            subtitle = "میانبرهای ۸۰٪ کنکور ریاضی انسانی، معادلات نمایی و واریانس کاربردی",
            lessonIds = listOf(
                "math_12_konkoor_80_percent_shortcuts",
                "math-gap-12-exponential-radical-equations",
                "math1-f3-d3-paraakandegi"
            ),
            checkLessonId = "math_12_konkoor_80_percent_shortcuts",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 78,
            title = "آمادگی کنکور سراسری واقعی ۱۴۰۳",
            subtitle = "نکات طلایی ادبیات و بارکد سریع بحرها + ورود به دفترچه‌های واقعی ۱۴۰۳",
            lessonIds = listOf(
                "persian_internet_konkoor_gems",
                "arooz_00_bahr_barcode"
            ),
            checkLessonId = "persian_internet_konkoor_gems",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 79,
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
            stepNumber = 80,
            title = "آمادگی کنکور سراسری واقعی ۱۴۰۵",
            subtitle = "مرور رمزگردانی فلسفه و جمع‌بندی نهایی انگلیسی + دفترچه ۱۴۰۵",
            lessonIds = listOf(
                "english_full_nahaee_konkoor"
            ),
            checkLessonId = "english_full_nahaee_konkoor",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 81,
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
            stepNumber = 82,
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
            stepNumber = 83,
            title = "نهایی سال‌های پیش و دروس عمومی دوازدهم",
            subtitle = "بانک سوالات پرتکرار نهایی هویت، سلامت و فارسی + ورود به آرشیو نهایی",
            lessonIds = listOf(
                "salamat_master_grade12_final20",
                "farsi_12_ch2_final_exam_vocab_spelling_authors"
            ),
            checkLessonId = "salamat_master_grade12_final20",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        ),
        LearningPathStep(
            stepNumber = 84,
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
            stepNumber = 85,
            title = "شبیه‌ساز کامل کنکور انسانی و فرهنگیان ۱۴۰۶",
            subtitle = "استراتژی مدیریت زمان سه دفترچه + آزمون جامع ۲۵سؤالهٔ شبیه‌ساز کنکور انسانی و فرهنگیان ۱۴۰۶ با کلید و پاسخ تشریحی",
            lessonIds = listOf(
                "konkoor1406-sim-01-booklet1-strategy",
                "farh7-plan-01"
            ),
            checkLessonId = "konkoor1406-sim-01-booklet1-strategy",
            status = LearningPathStatus.READY,
            gapNote = "",
            opensExamArchive = true
        )
    ).map { step -> // v7: درس‌های عربی قدیمی در درس‌های کتاب ادغام شده‌اند؛ شناسه‌ها به درس کتاب‌محور می‌رسند
        val al = ArabicBookIndex1406.aliases
        if (step.lessonIds.none { it in al } && step.checkLessonId !in al) step
        else step.copy(lessonIds = step.lessonIds.map { al[it] ?: it }.distinct(), checkLessonId = al[step.checkLessonId] ?: step.checkLessonId)
    }
}
