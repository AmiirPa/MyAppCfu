package com.example.data.curriculum

/**
 * نمایهٔ کتاب رسمی (۱۴۰۵/۰۹/۱۱) برای درس‌هایی که نمایهٔ v7 ندارند.
 *
 * هر درس این‌جا یک «جایگاه» دارد: پوشهٔ پایه (۲ = دهم، ۳ = یازدهم، ۴ = دوازدهم) با عنوان رسمی کتاب،
 * شمارهٔ رسمی درس در کتاب، و اگر درس‌نامهٔ تکمیلی است، شمارهٔ درسی که تکمیلش می‌کند.
 * - ترتیب نهایی: پایه ← پوشه ← درس رسمی ← تکمیلی‌های همان درس (کلید مرتب‌سازی = درس×۱۰۰ + ردیف تکمیلی).
 * - عنوان نمایشی: «درس N: …» برای درس کتاب و «تکمیلی درس N — …» برای درس‌نامهٔ کمکی؛
 *   شمارهٔ نادرست قبلی (مثل «نگارش دهم، درس ۲» روی درسی که در کتاب نیست) از ابتدای عنوان برداشته می‌شود.
 * - درس‌های تکراری (دین ۳ قدیمی، رمزهای فلسفه) از مسیر اصلی کنار می‌روند و با [aliases] به درس کتاب می‌رسند؛
 *   متنشان پاک نمی‌شود و در کتابخانهٔ اختیاری («نسخه‌های قبلی») می‌ماند.
 * منبع شماره‌ها: فهرست کتاب‌های چاپ ۱۴۰۳ تا ۱۴۰۵ (chap.sch.ir، کدهای ۱۱۰۲۰۲، ۱۱۱۲۰۲، ۱۱۲۲۰۲، ۱۱۱۲۱۲، ۱۱۲۲۱۲، ۱۱۱۲۲۴، ۱۱۱۲۲۶، ۱۱۰۲۱۸، ۱۱۲۲۱۸).
 */
object BookIndex1406 {

    /** [lesson] = شمارهٔ رسمی درس در کتاب (۹۹ = جمع‌بندی پایان کتاب)، [sub] = ۰ برای درس کتاب و ۱، ۲، … برای تکمیلی‌ها. */
    class Slot(val folderNum: Int, val folderTitle: String, val lesson: Int, val sub: Int = 0, val title: String? = null) {
        val sortKey: Int get() = lesson * 100 + sub
        val isBookLesson: Boolean get() = sub == 0 && lesson in 1..98
    }

    const val END = 99

    // ── عنوان رسمی پوشه‌ها ──
    const val NEG1 = "📗 پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — نگارش ۱ (کد ۱۱۰۲۰۲، ۸ درس)"
    const val NEG2 = "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — نگارش ۲ (کد ۱۱۱۲۰۲، ۶ درس)"
    const val NEG3 = "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — نگارش ۳ (کد ۱۱۲۲۰۲، ۶ درس)"
    const val MATH2 = "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — ریاضی و آمار ۲ (کد ۱۱۱۲۱۲، ۳ فصل و ۷ درس)"
    const val MATH3 = "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — ریاضی و آمار ۳ (کد ۱۱۲۲۱۲، ۳ فصل و ۸ درس)"
    const val PSY = "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — روان‌شناسی (کد ۱۱۱۲۲۴، ۸ درس)"
    const val PHIL1 = "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — فلسفه ۱ (کد ۱۱۱۲۲۶، ۱۱ درس)"
    const val GEO1 = "📗 پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — جغرافیای ایران (کد ۱۱۰۲۱۸)"
    const val GEO3 = "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — جغرافیا ۳ کاربردی (کد ۱۱۲۲۱۸، ۶ درس)"

    private fun neg1(l: Int, s: Int = 0, title: String? = null) = Slot(2, NEG1, l, s, title)
    private fun neg2(l: Int, s: Int = 0, title: String? = null) = Slot(3, NEG2, l, s, title)
    private fun neg3(l: Int, s: Int = 0, title: String? = null) = Slot(4, NEG3, l, s, title)
    private fun m2(l: Int, s: Int = 0, title: String? = null) = Slot(3, MATH2, l, s, title)
    private fun m3(l: Int, s: Int = 0, title: String? = null) = Slot(4, MATH3, l, s, title)
    private fun psy(l: Int, s: Int = 0, title: String? = null) = Slot(3, PSY, l, s, title)
    private fun ph1(l: Int, s: Int = 0, title: String? = null) = Slot(3, PHIL1, l, s, title)
    private fun geo1(l: Int, s: Int = 0, title: String? = null) = Slot(2, GEO1, l, s, title)
    private fun geo3(l: Int, s: Int = 0, title: String? = null) = Slot(4, GEO3, l, s, title)

    /**
     * ادغام main ← v7 (۱۴۰۵/۰۹/۱۲): هر درس فقط یک صاحب نمایه دارد. درسی که یکی از نمایه‌های کتاب‌محور v7
     * (فلسفه/منطق/ریاضی/روان‌شناسی، عربی، علوم اجتماعی، فارسی، دین و انگلیسی، فرهنگیان) صاحبش است یا آن را
     * بازنشسته کرده، شماره، پوشه و عنوانش را از همان نمایه می‌گیرد؛ این نمایه فقط جای خالی‌ها را پر می‌کند.
     */
    val slots: Map<String, Slot> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        val out = HashMap<String, Slot>()
        for ((id, slot) in rawSlots) {
            if (ownedByV7Index(id) || id in aliases) continue
            if (subjectOfFolder[slot.folderTitle] + "#" + slot.folderNum in v7Folders) continue // کتاب را نمایهٔ v7 دارد
            out[id] = slot
        }
        out
    }

    /** درس#شمارهٔ پوشه‌هایی که یک نمایهٔ کتاب‌محور v7 دارد: کتاب همان‌جا شماره و عنوان می‌گیرد، نه این‌جا (بدون پوشهٔ تکراری). */
    private val v7Folders: Set<String> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        val out = HashSet<String>()
        for (l in PhiloMathBookIndex1406.lessons) PhiloMathBookIndex1406.folder(l.id)?.let { out += l.normalizedSubjectId() + "#" + it.first }
        for (l in ArabicBookIndex1406.lessons) ArabicBookIndex1406.folder(l.id)?.let { out += l.normalizedSubjectId() + "#" + it.first }
        for (l in SocialBookIndex1406.lessons) SocialBookIndex1406.folder(l.id)?.let { out += l.normalizedSubjectId() + "#" + it.first }
        for (l in FarhangianBookIndex1406.lessons) FarhangianBookIndex1406.folder(l.id)?.let { out += l.normalizedSubjectId() + "#" + it.first }
        out
    }

    private val subjectOfFolder: Map<String, String> = mapOf(
        NEG1 to "negaresh", NEG2 to "negaresh", NEG3 to "negaresh",
        MATH2 to "math", MATH3 to "math", PSY to "psychology", PHIL1 to "philosophy",
        GEO1 to "geography", GEO3 to "geography"
    )

    fun ownedByV7Index(id: String): Boolean =
        PhiloMathBookIndex1406.owns(id) || PhiloMathBookIndex1406.isRetired(id) ||
            ArabicBookIndex1406.owns(id) || ArabicBookIndex1406.isRetired(id) ||
            SocialBookIndex1406.owns(id) || SocialBookIndex1406.isRetired(id) ||
            FarhangianBookIndex1406.owns(id) || FarhangianBookIndex1406.isRetired(id) ||
            DiniEnglishBookIndex1406.owns(id) || DiniEnglishBookIndex1406.isRetired(id) ||
            PersianBookIndex1406.isRetired(id) ||
            com.example.data.catalog.OptionalLibrary1406.isPrunedFromCore(id) ||
            com.example.data.LessonIdAliases.STRUCTURE.containsKey(id) ||
            com.example.data.LessonIdAliases.DEDUPE.containsKey(id)

    private val rawSlots: Map<String, Slot> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        hashMapOf(
            // ── نگارش ۱ (دهم): درس‌های کتاب ۱۴۰۳ که برچسب یازدهم خورده بودند ──
            "neg2b-01" to neg1(1), // پرورش موضوع
            "neg2b-02" to neg1(2), // عینک نوشتن
            "neg2b-03" to neg1(3), // نوشته‌های عینی
            "negaresh_01_grade10_objective_subjective" to neg1(3, 1),
            "neg1-01-tosif-moshahdeh" to neg1(3, 2),
            "neg2-03-gozaresh" to neg1(4), // نوشته‌های گزارش‌گونه
            "neg1-07-gozaresh-va-nameh" to neg1(4, 1),
            "neg2-05-janeshin" to neg1(5), // نوشتهٔ ذهنی (۱): جانشین‌سازی
            "neg2-06-sanjesh" to neg1(6), // نوشتهٔ ذهنی (۲): سنجش و مقایسه
            "neg1-04-sanjesh-moghayeseh" to neg1(6, 1),
            "neg2-07-nasazi" to neg1(7), // نوشتهٔ ذهنی (۳): ناسازی معنایی
            "neg2-04-dastan" to neg1(8), // نوشته‌های داستان‌گونه
            "negaresh_10_ch2_proverb_parable_writing" to neg1(END, 1),
            "neg1-02-masal-nevisi" to neg1(END, 2),
            "neg2-02-masal" to neg1(END, 3),
            "neg1-03-fehrest-nevisi" to neg1(END, 4),
            "neg1-05-hekayat-negari" to neg1(END, 5),
            "neg2-01-hekayat" to neg1(END, 6),
            "neg1-06-khatereh-bazgardani" to neg1(END, 7),
            "neg1-08-vireshe-va-monazereh" to neg1(END, 8),
            // ── نگارش ۲ (یازدهم) ──
            "neg2b-04" to neg2(1), // اجزای نوشته: ساختار و محتوا
            "neg2b-05" to neg2(2), // گسترش محتوا (۱): زمان و مکان
            "neg2b-06" to neg2(3), // گسترش محتوا (۲): شخصیت
            "neg2b-07" to neg2(4), // گسترش محتوا (۳): گفت‌وگو
            "negaresh_03_grade11_report_dialogue_recreate" to neg2(4, 1),
            "neg1406-02-safarnameh" to neg2(5), // سفرنامه — پیش‌تر زیر دوازدهم رفته بود
            "neg2-08-kholaseh" to neg2(6), // کاهش محتوا: خلاصه‌نویسی
            "neg2b-08" to neg2(END, 1),
            // ── نگارش ۳ (دوازدهم) ──
            "neg3-01" to neg3(1), // خاطره‌نگاری
            "neg1406-01-khatereh" to neg3(1, 1),
            "neg3-02" to neg3(2), // نگارش ادبی (۱): نثر ادبی
            "neg3-03" to neg3(3), // نگارش ادبی (۲): قطعهٔ ادبی
            "neg3-04" to neg3(4), // نامه‌نگاری
            "neg3-05" to neg3(5), // مقاله‌نویسی (۱)
            "neg3-06" to neg3(6), // مقاله‌نویسی (۲)
            "neg1406-03-tosif" to neg3(END, 1),
            "neg1406-04-zendeginameh" to neg3(END, 2),
            "negaresh_02_grade12_final_20_templates" to neg3(END, 3),
            "farsi_03_negaresh_final_exam_20" to neg3(END, 4),
            "negaresh_master_10_11_12_complete" to neg3(END, 5),

            // ── ریاضی و آمار ۲ (یازدهم): فصل ۱ درس ۱–۲ = ۱–۲، فصل ۲ درس ۱–۳ = ۳–۵، فصل ۳ درس ۱–۲ = ۶–۷ ──
            "math2-11-ch1-logic-propositions" to m2(1, title = "فصل ۱ — درس ۱: گزاره‌ها و ترکیب گزاره‌ها"),
            "math_08_logic_propositions" to m2(1, 1),
            "math2-f1-d2-estedlal-riazi" to m2(2, title = "فصل ۱ — درس ۲: استدلال ریاضی"),
            "math2-f2-d1-tavabe-sabet-chandzabete-hamani" to m2(3, title = "فصل ۲ — درس ۱: توابع ثابت، چندضابطه‌ای و همانی"),
            "math_11_grade11_functions_exponential" to m2(3, 1),
            "math2-11-ch2-step-abs-functions" to m2(4, title = "فصل ۲ — درس ۲: توابع پلکانی و قدرمطلقی"),
            "math_05c_grade11_functions_indices" to m2(4, 1),
            "math11-ch2-function-operations" to m2(5, title = "فصل ۲ — درس ۳: اعمال روی توابع"),
            "math2-f3-d1-shakhes-amari" to m2(6, title = "فصل ۳ — درس ۱: شاخص‌های آماری"),
            "math2-11-ch3-indices-interpolation" to m2(6, 1),
            "math_07_grade12_regression_time_series" to m2(6, 2),
            "math11-ch3-interpolation" to m2(7, title = "فصل ۳ — درس ۲: سری‌های زمانی (درون‌یابی و برون‌یابی)"),

            // ── ریاضی و آمار ۳ (دوازدهم): فصل ۱ = ۱–۳، فصل ۲ = ۴–۵، فصل ۳ = ۶–۸ ──
            "math_07_combinatorics_probability" to m3(1, title = "فصل ۱ — درس ۱: شمارش"),
            "math3-12-ch1-independent-events" to m3(2, title = "فصل ۱ — درس ۲: احتمال"),
            "math_10_conditional_probability" to m3(2, 1),
            "math3-f1-d3-charkhe-amar" to m3(3, title = "فصل ۱ — درس ۳: چرخهٔ آمار در حل مسائل"),
            "math12-ch2-linear-regression" to m3(3, 1),
            "math3-f2-d1-modelsazi-donbale" to m3(4, title = "فصل ۲ — درس ۱: مدل‌سازی و دنباله"),
            "math_05d_sequences_arithmetic_deep" to m3(5, title = "فصل ۲ — درس ۲: دنباله‌های حسابی"),
            "math_05_sequences_arithmetic" to m3(5, 1),
            "math_05e_sequences_geometric_deep" to m3(6, title = "فصل ۳ — درس ۱: دنبالهٔ هندسی"),
            "math12-ch3-nth-root-rational-power" to m3(7, title = "فصل ۳ — درس ۲: ریشهٔ nام و توان گویا"),
            "math3-f3-d3-tabe-nemayi" to m3(8, title = "فصل ۳ — درس ۳: تابع نمایی"),
            "math-gap-12-exponential-radical-equations" to m3(8, 1),
            "math_12_konkoor_80_percent_shortcuts" to m3(END, 1),
            "math_ultra_fast_techniques" to m3(END, 2),
            "site-sub-01" to m3(END, 3),

            // ── روان‌شناسی (یازدهم) ──
            "psych11-book-01" to psy(1), "psych11-ch01-definition-methods" to psy(1, 1),
            "psych11-book-02" to psy(2), "psych1406-erikson-stages" to psy(2, 1),
            "psych_11_ch1_schools_and_development" to psy(2, 2), "psych11-ch02-developmental" to psy(2, 3),
            "psych11-book-03" to psy(3), "psych_03_perception_attention_gestalt" to psy(3, 3),
            "psych11-book-04" to psy(4), "psych_04_memory_forgetting_strategies" to psy(4, 1),
            "psych_02_sensation_memory_forgetting" to psy(3, 2),
            "psych11-book-05" to psy(5), "psych11-ch05-thinking-problem-solving" to psy(5, 1),
            "psych11-book-06" to psy(6), "psych11-ch06-decision-cognitive-biases" to psy(6, 1),
            "psych_11_ch3_thinking_problem_solving" to psy(6, 2),
            "psych11-book-07" to psy(7), "psy1406-02-emotion-needs" to psy(7, 1), "psych1406-07-negaresh" to psy(7, 2),
            "psych11-book-08" to psy(8), "psy1406-04-mental-health" to psy(8, 1), "psych1406-08-sabk-zendegi-salem" to psy(8, 2),
            "psych_11_ch4_stress_mental_health" to psy(8, 3),
            "psych_01_grade11_1404_complete" to psy(END, 1), "psych-tip-01" to psy(END, 2),
            "psy1406-01-learning" to psy(END, 3), "psy1406-03-personality" to psy(END, 4),
            "psych1406-edu-bloom-taxonomy" to psy(END, 5), "psych1406-edu-vygotsky-zpd" to psy(END, 6),
            "site-sub-09" to psy(END, 7),

            // ── فلسفه ۱ (یازدهم): شمارهٔ رسمی؛ شناسه‌های قدیمی شمارهٔ کتاب را نشان نمی‌دهند ──
            "phil1-01-ashnayi-ba-falsafeh" to ph1(1),
            "phil1-02-rishe-va-shakheha" to ph1(2),
            "phil1-03-falsafe-va-zendegi" to ph1(3),
            "phil1-02-rishehaye-falsafeh" to ph1(3, 1),
            "phil1-04-aghaz-tarikhi-falsafeh" to ph1(4),
            "phil1-11-ch1-socrates-plato-aristotle" to ph1(4, 1),
            "phil1-05-zendegi-bar-asas-andishe" to ph1(5),
            "phil1-06-jahan-va-saraghaz" to ph1(6),
            "phil1-04-abzarhaye-shenakht" to ph1(7),
            "phil1-08-tarikhche-marefat" to ph1(8),
            "phil1-09-chisti-ensan-1" to ph1(9),
            "phil1-10-chisti-ensan-2" to ph1(10),
            "phil1-08-javedanegi-rooh" to ph1(10, 1),
            "phil1-11-ensan-mowjud-akhlaqgara" to ph1(11),
            "phil1-12-azadi-ekhtiyar-saadat" to ph1(11, 1),
            "phil1-07-zibayi-va-honar" to ph1(END, 1),
            "phil1-11-ch2-farabi-ibnsina-suhrawardi" to ph1(END, 2),
            "phil_11_ch1_what_is_philosophy_greeks" to ph1(END, 3),
            "phil_11_ch2_epistemology_knowledge" to ph1(END, 4),
            "phil_04_grade11_history_epistemology" to ph1(END, 5),
            "philo_04_grade11_history_epistemology" to ph1(END, 6),

            // ── جغرافیای ایران (دهم): «روش مطالعه و پژوهش» درس ۲ کتاب است، نه آخر ──
            "geo1-01-joghrafia-elmi-baraye-zendegi-behtar" to geo1(1),
            "geo1-02-ravesh-motalee-va-pazhuhesh" to geo1(2),
            "geo1-03-mogheiyat-joghrafiayi-iran" to geo1(3),
            "geo1-04-nahamvarihaye-iran" to geo1(4),
            "geo1-05-ab-va-havaye-iran" to geo1(5),
            "geo1-06-manabe-ab-iran" to geo1(6),
            "geo1-07-vizhegihaye-jamiyat-iran" to geo1(7),
            "geo1-08-taqsimat-keshvari-iran" to geo1(8),
            "geo1-09-sokonatgahhaye-iran" to geo1(9),
            "geo1-10-tavanhaye-eqtesadi-iran" to geo1(10),
            "geo_10_ch1_location_topography_climate_rivers" to geo1(END, 1),
            "geo_10_ch2_iran_population_settlements_economy" to geo1(END, 2),
            "geo_10_ch3_economy_transport_borders" to geo1(END, 3),
            "geo_01_grade10_1403" to geo1(END, 4),

            // ── جغرافیا ۳ (دوازدهم) ──
            "geo1406-01-settlements" to geo3(1, title = "شهرها و روستاها"),
            "geo1406-02-city-rural-management" to geo3(2, title = "مدیریت شهر و روستا"),
            "geo1406-03-transport" to geo3(3, title = "ویژگی‌ها و انواع شیوه‌های حمل‌ونقل (همراه با مرور درس ۴)"),
            "geo3-04-transport-management" to geo3(4),
            "geo3-05-shenakht-mokhaterat-tabiyi" to geo3(5),
            "geo3-06-crisis-management" to geo3(6),
            "geo1406-04-natural-hazards" to geo3(6, 1),
            "geo3-skills-geo-techniques" to geo3(END, 1),
            "geo3-01-joghrafia-karbordi" to geo3(END, 2),
            "geo3-02-makanyabi-shahri-roostayi" to geo3(END, 3),
            "geo3-03-modiriyat-ab-khak-gardeshgari" to geo3(END, 4),
            "geo_12_ch1_applied_geography_hazards" to geo3(END, 5),
            "geo_12_ch2_climate_spatial_planning_gis" to geo3(END, 6),
            "geo_03_grade12_1405" to geo3(END, 7),
            "geo_04_iran_climate_rivers_gis" to geo3(END, 8),
            "site-sub-10" to geo3(END, 9)
        )
    }

    /**
     * عنوان رسمی پوشه‌هایی که با برچسب نادرست یا مبهم («صفحه ۰ تا آخر…») ثبت شده بودند: subject#folderNum → عنوان.
     * فقط عنوان عوض می‌شود؛ شمارهٔ پوشه و جای درس‌ها همان است.
     */
    private val canonicalFolderTitles: Map<String, String> = mapOf(
        "dini#3" to "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — دین و زندگی ۲ (کد ۱۱۱۲۰۵، ۱۸ درس)",
        "dini#4" to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — دین و زندگی ۳ (کد ۱۱۲۲۰۵)",
        "fonoon#2" to "📗 پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — علوم و فنون ادبی ۱ (کد ۱۱۰۲۰۳، ۱۲ درس)",
        "fonoon#3" to "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — علوم و فنون ادبی ۲ و عروض (کد ۱۱۱۲۰۳، ۱۲ درس)",
        "fonoon#4" to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — علوم و فنون ادبی ۳ و عروض (کد ۱۱۲۲۰۳)",
        "sociology#2" to "📗 پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — جامعه‌شناسی ۱ (کد ۱۱۰۲۲۰)",
        "sociology#3" to "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — جامعه‌شناسی ۲ (کد ۱۱۱۲۲۲)",
        "sociology#4" to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — جامعه‌شناسی ۳ (کد ۱۱۲۲۲۲، ۱۰ درس)",
        "geography#3" to "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — جغرافیا ۲ ناحیه‌ای (کد ۱۱۱۲۱۸)",
        "psychology#3" to PSY,
        "philosophy#3" to PHIL1,
        "math#3" to MATH2,
        "math#4" to MATH3,
        "geography#2" to GEO1,
        "geography#4" to GEO3,
        "negaresh#2" to NEG1,
        "negaresh#3" to NEG2,
        "negaresh#4" to NEG3
    )

    /**
     * فرهنگیان: پوشه‌های قدیمی هم‌شمارهٔ پوشه‌های v7 در پوشهٔ هم‌موضوع v7 ادغام می‌شوند
     * (راهنمای کنکور ← ۱. پذیرش، دفترچهٔ قرائتی ← ۲. تعلیم و تربیت اسلامی، هوش + کانون ← ۴. هوش و استعداد).
     */
    private val farhangianLegacyFolder: Map<Int, Int> = mapOf(2 to 1, 3 to 2, 4 to 4)
    private val farhangianAnchor: Map<Int, String> = mapOf(
        1 to "farh-src-01-roadmap-exam-1405",
        2 to "farh-src-02-qaraati-ch1-value",
        4 to "farh7-iq-01-text"
    )

    /** دین ۳: چهار درس قدیمی تکراری ← درس کتاب‌محور هم‌موضوع؛ فلسفه: رمزهای قدیمی ← تاریخچهٔ فلسفه. */
    val aliases: Map<String, String> = mapOf(
        "dini3-01-qaza-qadar" to "dini3-05-qodrat-parvaz",
        "dini3-02-sonnat-elahi" to "dini3-06-sonnathaye-khodavand-dar-zendegi",
        "dini3-03-towbe" to "dini3-08-bazgasht",
        "dini3-04-donyaye-emruz" to "dini3-09-zendegi-dar-donyaye-emruz-va-amal-be-ahkam-elahi",
        "philo_07_mnemonics_final20" to "phil2-09-aghaz-falsafeh"
    ) + BookGapLessons1406.retiredInto // قاعدهٔ «بدون تداخل»: درس جامانده‌ای که v7 همان درس کتاب را دارد

    fun isRetired(id: String): Boolean = id in aliases
    fun slot(id: String): Slot? = slots[id]
    fun bookLessonNum(id: String): Int? = slots[id]?.sortKey
    fun grade(id: String): Grade? = when (slots[id]?.folderNum) {
        2 -> Grade.G10
        3 -> Grade.G11
        4 -> Grade.G12
        else -> null
    }

    /** پوشهٔ نهایی؛ null یعنی پوشهٔ محاسبه‌شده درست است. */
    fun folder(lesson: ZeroLesson, computed: Pair<Int, String>): Pair<Int, String>? {
        slots[lesson.id]?.let { return it.folderNum to it.folderTitle }
        val subject = lesson.normalizedSubjectId()
        if (subject == "farhangian" && !FarhangianBookIndex1406.owns(lesson.id)) {
            val target = farhangianLegacyFolder[computed.first]
            if (target != null) {
                val anchor = farhangianAnchor[target]?.let { FarhangianBookIndex1406.folder(it) }
                if (anchor != null) return anchor
            }
        }
        if ("$subject#${computed.first}" in v7Folders) return null // عنوان پوشه از نمایهٔ v7 (v7CanonicalFolderTitles)
        canonicalFolderTitles["$subject#${computed.first}"]?.let { t ->
            if (t != computed.second) return computed.first to t
        }
        return null
    }

    private val LEADING_LESSON_RE = Regex("""^(?:[^:：]{0,40}،\s*)?درس\s*[۰-۹0-9]+\s*[:：—\-]\s*""")
    private val LEADING_BOOK_LESSON_RE = Regex("""^درس\s*[۰-۹0-9]+\s+(?=(?:فلسفه|روان|منطق|ریاضی|نگارش|جغرافیا))""")

    /** عنوان نمایشی درس نمایه‌شده. */
    fun displayTitle(rawTitle: String, slot: Slot): String {
        var t = rawTitle.trim()
        repeat(2) { t = LEADING_BOOK_LESSON_RE.replace(LEADING_LESSON_RE.replace(t, "").trim(), "").trim() }
        val body = slot.title ?: t
        return when {
            slot.isBookLesson && body.startsWith("فصل") -> body
            slot.isBookLesson -> "درس ${intToPersianDigits(slot.lesson)}: $body"
            slot.lesson == END -> "تکمیلی — $body"
            else -> "تکمیلی درس ${intToPersianDigits(slot.lesson)} — $body"
        }
    }

    /** پیش‌نیازهای صریح درس‌های تازهٔ این نمایه. */
    val prerequisites: Map<String, List<Pair<String, String>>> = mapOf(
        "phil1-04-aghaz-tarikhi-falsafeh" to listOf(
            "phil1-03-falsafe-va-zendegi" to "درس ۳ فلسفه ۱: فایدهٔ تفکر فلسفی را دیدی؛ حالا می‌بینیم این تفکر از کجا و با چه کسانی شروع شد."
        ),
        "math2-f1-d2-estedlal-riazi" to listOf(
            "math2-11-ch1-logic-propositions" to "استدلال ریاضی روی گزاره، نقیض و ترکیب شرطی درس ۱ بنا شده است."
        ),
        "math2-f2-d1-tavabe-sabet-chandzabete-hamani" to listOf(
            "math1-f2-d1-mafhoom-tabe" to "مفهوم تابع، دامنه و برد (ریاضی و آمار ۱، فصل ۲ درس ۱).",
            "math1-f2-d3-nemoodar-khatti" to "رسم نمودار تابع خطی (ریاضی و آمار ۱، فصل ۲ درس ۳)."
        ),
        "math2-f3-d1-shakhes-amari" to listOf(
            "math1-f3-d2-gerayesh-be-markaz" to "میانگین و درصد (ریاضی و آمار ۱، فصل ۳ درس ۲) پایهٔ ساختن شاخص است."
        ),
        "math3-f1-d3-charkhe-amar" to listOf(
            "math1-f3-d1-gerdavari-dadeha" to "گردآوری داده، جامعه و نمونه (ریاضی و آمار ۱، فصل ۳ درس ۱).",
            "math1-f3-d3-paraakandegi" to "معیارهای پراکندگی (ریاضی و آمار ۱، فصل ۳ درس ۳)."
        ),
        "math3-f2-d1-modelsazi-donbale" to listOf(
            "math1-f2-d3-nemoodar-khatti" to "الگوی خطی همان تابع خطی است (ریاضی و آمار ۱، فصل ۲ درس ۳)."
        ),
        "math3-f3-d3-tabe-nemayi" to listOf(
            "math12-ch3-nth-root-rational-power" to "توان گویا و ریشهٔ nام (فصل ۳ درس ۲) برای محاسبهٔ مقدار تابع نمایی لازم است.",
            "math_05e_sequences_geometric_deep" to "دنبالهٔ هندسی (فصل ۳ درس ۱) نسخهٔ گسستهٔ رشد نمایی است."
        )
    )
}
