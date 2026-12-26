package com.example.data.curriculum

import com.example.data.LessonIdAliases

// perf (fast-startup): Regex‌هایی که پیش‌تر در هر فراخوانی از نو کامپایل می‌شدند.
private val HOISTED_RE_1_PrerequisiteGraphResolver = Regex("""[\s،,:؛\-—()«»؟?!.۰-۹\d]+""")

/**
 * موتور دقیق تشخیص پیش‌نیازهای مفهومی و آموزشی دروس.
 *
 * اصول قطعی:
 * ۱) هرگز صرفاً «درس قبلی در فهرست» را به‌عنوان پیش‌نیاز معرفی نمی‌کند؛ اگر درسی مستقل باشد
 *    (مثل شعر، حکایت یا درس مستقل هدیه‌ها/دینی/جغرافیا)، لیست خالی برمی‌گرداند.
 * ۲) پیش‌نیاز هرگز از پایهٔ بالاتر یا از درس‌های بعدی همان پایه نیست.
 * ۳) بسته‌های جمع‌بندی کنکوری «زیر صفر» هرگز برای پایه‌های اول تا نهم نمایش داده نمی‌شوند.
 * ۴) فقط زمانی پیش‌نیاز نمایش داده می‌شود که ارتباط مفهومی واقعی، ادامهٔ بخش ۱ به ۲، یا ارتباط
 *    تمرین/آزمون با درس‌نامهٔ همان فصل برقرار باشد.
 */
object PrerequisiteGraphResolver {

    private data class ExplicitRule(
        val prereqId: String,
        val note: String
    )

    private data class ConceptRule(
        val targetKeywords: List<String>,
        val prereqKeywords: List<String>,
        val note: String,
        val excludeTargetKeywords: List<String> = emptyList(),
        val minGrade: Grade = Grade.G1,
        val maxGradeSpanBack: Int = 2,
        val crossSubjectIds: List<String> = emptyList()
    )

    private val TEACHING_ORDER: Comparator<ZeroLesson> = compareBy(
        { it.grade.number },
        { it.chapterNumber },
        { it.sectionNumber },
        { it.sectionType.ordinal },
        { it.orderIndex }
    )

    /** شناسهٔ پیش‌نیازهای صریح هر درس برای اعمال در مرتب‌سازی توپولوژیک کاتالوگ. */
    internal fun explicitPrerequisiteIdsFor(lessonId: String): List<String> {
        val book = BookIndex1406.prerequisites[lessonId]
            ?: PhiloMathBookIndex1406.prerequisites[lessonId]
            ?: SocialBookIndex1406.prerequisites[lessonId]
            ?: ArabicBookIndex1406.prerequisites[lessonId]
            ?: DiniEnglishBookIndex1406.prerequisites[lessonId]
        if (book != null) {
            return if (book.isEmpty()) emptyList() else book.map { LessonIdAliases.resolve(it.first) }
        }
        val explicit = EXPLICIT_PREREQUISITES[lessonId]
        val persian = PersianZeroPrereqs1406.map[lessonId]
        if (explicit == null && persian == null) return emptyList()
        val out = ArrayList<String>((explicit?.size ?: 0) + (persian?.size ?: 0))
        if (explicit != null) for (r in explicit) out.add(LessonIdAliases.resolve(r.prereqId))
        if (persian != null) for (p in persian) out.add(LessonIdAliases.resolve(p.first))
        return out
    }

    /** نقشهٔ دقیق پیش‌نیازهای مفهومی برای درس‌های مشخص متوسطه دوم و کنکور. */
    private val EXPLICIT_PREREQUISITES: Map<String, List<ExplicitRule>> = mapOf(
        "math2-11-ch2-step-abs-functions" to listOf(
            ExplicitRule("math_03_functions", "توابع خطی، قدرمطلق و پله‌ای یازدهم ادامهٔ مستقیم مفهوم تابع دهم هستند.")
        ),
        "math2-11-ch3-indices-interpolation" to listOf(
            ExplicitRule("math_06_statistics_dispersion", "شاخص‌های آماری و درون‌یابی بر پایهٔ آمار توصیفی دهم هستند.")
        ),
        "math_03_functions" to listOf(
            ExplicitRule("math_02_equations", "برای پیدا کردن مقدار و ضابطهٔ تابع به حل معادله نیاز است.")
        ),
        "math_04_functions_domain" to listOf(
            ExplicitRule("math_03_functions", "قبل از تعیین دامنه، مفهوم اصلی تابع و ضابطه را بلد باش."),
            ExplicitRule("math_02_equations", "یافتن ریشه‌های مخرج و نامعادله برای دامنه به حل معادله نیاز دارد.")
        ),
        "math_11_grade11_functions_exponential" to listOf(
            ExplicitRule("math_03_functions", "توابع نمایی و لگاریتمی ادامهٔ مستقیم مبحث تابع دهم هستند.")
        ),
        "math_05c_grade11_functions_indices" to listOf(
            ExplicitRule("math_03_functions", "شاخص‌های اقتصادی و ریاضی یازدهم بر پایهٔ تابع و نمودارند.")
        ),
        "math_09_statistics_percentiles" to listOf(
            ExplicitRule("math_06_statistics_dispersion", "برای صدک و چارک باید شاخص‌های مرکزی و پراکندگی را بشناسی.")
        ),
        "math_07_grade12_regression_time_series" to listOf(
            ExplicitRule("math_06_statistics_dispersion", "رگرسیون و تحلیل داده‌ها بر پایهٔ آمار توصیفی و میانگین است."),
            ExplicitRule("math_03_functions", "خط رگرسیون یک تابع خطی است.")
        ),
        "math_10_conditional_probability" to listOf(
            ExplicitRule("math_07_combinatorics_probability", "احتمال شرطی مستقیماً بر پایهٔ شمارش و احتمال پایه است.")
        ),
        "math_05_sequences_arithmetic" to listOf(
            ExplicitRule("math_02_equations", "پیدا کردن جملهٔ عمومی و قدر نسبت دنباله به حل معادله نیاز دارد.")
        ),
        "math_12_konkoor_80_percent_shortcuts" to listOf(
            ExplicitRule("math_02_equations", "تکنیک‌های تستی ریاضی بر پایهٔ معادلات هستند."),
            ExplicitRule("math_03_functions", "تسلط بر تابع برای تست‌های سریع ریاضی انسانی ضروری است.")
        ),

        // ── عربی ──
        "ar1406-02-past-present-tenses" to listOf(
            ExplicitRule("ar1406-01-word-types-sigha", "برای صرف ماضی و مضارع باید انواع کلمه و ۱۴ صیغه را بشناسی.")
        ),
        "ar1406-03-mujarrad-mazeed-1" to listOf(
            ExplicitRule("ar1406-02-past-present-tenses", "شناخت باب‌های ثلاثی مزید بر پایهٔ تسلط بر ماضی و مضارع ثلاثی مجرد است.")
        ),
        "ar1406-04-mazeed-2" to listOf(
            ExplicitRule("ar1406-03-mujarrad-mazeed-1", "این درس ادامهٔ مستقیم باب‌های ثلاثی مزید است.")
        ),
        "ar1406-06-lesson5-verbal-sentence" to listOf(
            ExplicitRule("ar1406-05-lesson5-nominal-sentence", "مقایسهٔ جملهٔ فعلیه با اسمیه پس از شناخت ارکان جملهٔ اسمیه کامل می‌شود.")
        ),
        "arabic_02b_derived_nouns_qaleb" to listOf(
            ExplicitRule("arabic_02_verbs_abwab", "اسم فاعل و مفعول از ریشه و باب‌های فعل ساخته می‌شوند.")
        ),
        "arabic_11_ch1_tafzeel_makan_zaman" to listOf(
            ExplicitRule("arabic_02_verbs_abwab", "شناخت وزن‌های مشتقات بر پایهٔ ریشه و باب‌های ثلاثی است.")
        ),
        "arabic_11_ch3_moqarabeh_vasfiyeh_huruf" to listOf(
            ExplicitRule("arabic_01_word_types_pronouns", "جملهٔ وصفیه و حروف مشبهة بر پایهٔ شناخت اسم، نکره و معرفه است.")
        ),
        "arabic_03_grade12_rules" to listOf(
            ExplicitRule("arabic_01_word_types_pronouns", "قواعد دوازدهم بر پایهٔ نقش‌های اصلی اسم و جمله است."),
            ExplicitRule("arabic_03b_grade11_shart_naqeseh_vasf", "ساختارهای جمله‌ای دوازدهم ادامهٔ قواعد پایه یازدهم است.")
        ),
        "arabic_04_grade12_istisna_hasr_hal" to listOf(
            ExplicitRule("arabic_01_word_types_pronouns", "تشخیص حال، استثنا و مفعول‌فیه نیازمند شناخت معرفه/نکره و نقش‌های جمله است.")
        ),
        "arabic_step11_mansoobat_estisna_monada_table" to listOf(
            ExplicitRule("arabic_01_word_types_pronouns", "منصوبات دوازدهم بر پایهٔ تشخیص ارکان اصلی جمله هستند.")
        ),
        "arooz_02_cutting_u_dash" to listOf(
            ExplicitRule("arooz_01_syllables_zero", "تبدیل شعر به علامت‌های U و - نیازمند شناخت هجای کوتاه، بلند و کشیده است.")
        ),
        "arooz_10_ch1_syllables_and_script" to listOf(
            ExplicitRule("arooz_01_syllables_zero", "خط عروضی بر پایهٔ تقطیع دقیق هجاهاست.")
        ),
        "arooz_03_samaei_rhythms" to listOf(
            ExplicitRule("arooz_02_cutting_u_dash", "تشخیص وزن سماعی بر پایهٔ تقطیع هجایی U و - است.")
        ),
        "arooz_11_ch2_nahamsan_meters" to listOf(
            ExplicitRule("arooz_02_cutting_u_dash", "برای تشخیص اوزان ناهمسان باید تقطیع هجایی را مسلط باشی.")
        ),
        "arooz_03b_poetic_licenses" to listOf(
            ExplicitRule("arooz_02_cutting_u_dash", "اختیارات شاعری تغییرات مجاز روی تقطیع هجایی هستند.")
        ),
        "arooz_05_all_16_konkoor_meters" to listOf(
            ExplicitRule("arooz_02_cutting_u_dash", "یافتن بحور عروضی بر پایهٔ تقطیع U و - است."),
            ExplicitRule("arooz_03b_poetic_licenses", "بدون شناخت اختیارات شاعری، تشخیص بحر در بیت‌های کنکور خطا می‌دهد.")
        ),
        "arooz_06_konkoor_100_speed_scansion" to listOf(
            ExplicitRule("arooz_02_cutting_u_dash", "تقطیع سریع کنکوری بر پایهٔ مهارت در تقطیع هجایی است.")
        ),
        "fonoon_11_ch1_history_eraqi" to listOf(
            ExplicitRule("fon1-07-sabk-khorasani", "سبک عراقی در مقایسه با ویژگی‌های سبک خراسانی شناخته می‌شود.")
        ),
        "fon3-01-tarikh-12-13-bazgasht-bidari" to listOf(
            ExplicitRule("fon2-04-sabkshenasi-eraqi", "سبک هندی و دورهٔ بازگشت در ادامه و واکنش به سبک عراقی شکل گرفتند.")
        ),
        "fonoon_02_iham_paradox_badie" to listOf(
            ExplicitRule("fon2-09-estearah-mosarrahah-makniyeh", "تشخیص آرایه‌های معنوی پیشرفته به شناخت دقیق مجاز، استعاره و کنایه وابسته است.")
        ),
        "fonoon_04_grade12_lafo_nashr_esloob_hasan" to listOf(
            ExplicitRule("fon2-09-estearah-mosarrahah-makniyeh", "اسلوب معادله و حسن تعلیل اغلب در کنار تشبیه و استعاره می‌آیند.")
        ),
        "fonoon_06_advanced_konkoor_arrayeh_traps" to listOf(
            ExplicitRule("fon2-09-estearah-mosarrahah-makniyeh", "دام‌های آرایه در کنکور عمدتاً در مرز تشبیه، استعاره، مجاز و کنایه است.")
        ),

        // ── منطق و فلسفه ──
        "logic_10_lesson3_4_relations_five_universals" to listOf(
            ExplicitRule("logic_10_lesson1_2_concepts_terms", "نسبت‌های چهارگانه و کلیات خمس بر پایهٔ مفهوم جزئی و کلی تعریف می‌شوند.")
        ),
        "logic_10_lesson5_definitions" to listOf(
            ExplicitRule("logic_10_lesson3_4_relations_five_universals", "تعریف به حد و رسم مستقیماً از جنس، فصل و عرض (کلیات خمس) ساخته می‌شود.")
        ),
        "phil_02_logic_propositions_square" to listOf(
            ExplicitRule("logic_10_lesson1_2_concepts_terms", "قضیه از ترکیب دو مفهوم (موضوع و محمول) ساخته می‌شود.")
        ),
        "phil_03_logic_syllogisms_fallacies" to listOf(
            ExplicitRule("phil_02_logic_propositions_square", "قیاس منطقی از ترکیب قضایا و قواعد تقابل و عکس ساخته می‌شود.")
        ),
        "philo_03_logic_syllogism_conditional" to listOf(
            ExplicitRule("phil_02_logic_propositions_square", "قیاس شرطی و استثنایی بر پایهٔ شناخت قضایای شرطی است.")
        ),
        "phil_05_grade12_existence_quiddity" to listOf(
            ExplicitRule("phil1-06-emkan-shenakht", "مباحث وجود و ماهیت فلسفه دوازدهم ادامهٔ مبانی فلسفه یازدهم است.")
        ),
        "phil_06_grade12_causality_motion_schools" to listOf(
            ExplicitRule("phil_05_grade12_existence_quiddity", "بحث علیت و حرکت جوهری بر پایهٔ اصالت وجود در درس اول دوازدهم بنا شده است.")
        ),
        "phil_07_grade12_mulla_sadra_and_theology" to listOf(
            ExplicitRule("phil_05_grade12_existence_quiddity", "حکمت متعالیهٔ ملاصدرا بر اصالت و تشکیک وجود استوار است."),
            ExplicitRule("phil_06_grade12_causality_motion_schools", "برهان حرکت و علیت پایهٔ مباحث الهیات این درس است.")
        ),

        // ── جامعه‌شناسی ──
        "soc_10_ch2_culture_layers_values" to listOf(
            ExplicitRule("soc_10_ch1_human_social_action", "فرهنگ و ارزش‌ها بر پایهٔ مفهوم کنش اجتماعی شکل می‌گیرند.")
        ),
        "soc_01b_grade10_identity_mobility_control" to listOf(
            ExplicitRule("soc_10_ch2_culture_layers_values", "هویت و کنترل اجتماعی بر پایهٔ هنجارها و ارزش‌های فرهنگی تعریف می‌شوند.")
        ),
        "soc_11_ch1_cultural_world_globalization" to listOf(
            ExplicitRule("soc_10_ch2_culture_layers_values", "جهان اجتماعی در جامعه‌شناسی یازدهم بر پایهٔ فرهنگ و ارزش‌های دهم است.")
        ),
        "soc_02_grade11_1404_complete" to listOf(
            ExplicitRule("soc_10_ch2_culture_layers_values", "جامعه‌شناسی ۲ ادامهٔ مفاهیم فرهنگ، هویت و جهان اجتماعی دهم است.")
        ),
        "soc_02b_grade11_west_islam_modernity" to listOf(
            ExplicitRule("soc_11_ch1_cultural_world_globalization", "مقایسهٔ جهان اسلام و غرب بر پایهٔ مفهوم جهان اجتماعی است.")
        ),

        // ── روان‌شناسی ──
        "psych_03_perception_attention_gestalt" to listOf(
            ExplicitRule("psych_02_sensation_memory_forgetting", "ادراک به معنای تفسیر داده‌هایی است که در مرحلهٔ احساس دریافت می‌شوند.")
        ),
        "psych_04_memory_forgetting_strategies" to listOf(
            ExplicitRule("psych_03_perception_attention_gestalt", "اطلاعات پس از توجه و ادراک وارد حافظه می‌شوند.")
        ),
        "psych_11_ch3_thinking_problem_solving" to listOf(
            ExplicitRule("psych_04_memory_forgetting_strategies", "تفکر و حل مسئله از اطلاعات ذخیره‌شده در حافظه استفاده می‌کنند.")
        ),

        // ── اقتصاد ──
        "econ_04_market_equilibrium_curves" to listOf(
            ExplicitRule("econ_10_ch2_market_supply_demand", "تعادل بازار نقطهٔ تلاقی منحنی‌های عرضه و تقاضاست.")
        ),
        "econ_05_tax_gini_distribution" to listOf(
            ExplicitRule("econ_02_math_problems_shortcuts_100", "محاسبهٔ مالیات پلکانی و ضریب جینی به مهارت درصد و نسبت نیاز دارد.")
        ),
        "econ_03_gdp_inflation_unemployment_budget" to listOf(
            ExplicitRule("econ_02_math_problems_shortcuts_100", "مسائل تورم، بیکاری و تولید ناخالص داخلی با درصد و شاخص محاسبه می‌شوند.")
        ),

        // ── تاریخ ──
        "hist_11_ch2_iran_islamic_dynasties_tahirid_to_timurid" to listOf(
            ExplicitRule("hist_11_ch1_islam_prophet_caliphates", "حکومت‌های ایرانی دورهٔ اسلامی در بستر تاریخ صدر اسلام و خلافت‌ها شکل گرفتند.")
        ),

        // ── فارسی (فقط دستور زبان) ──
        "farsi_12_ch1_syntax_noun_phrase_realms" to listOf(
            ExplicitRule("farsi_01_syntax_roles_groups", "تشخیص وابسته‌های گروه اسمی نیازمند تسلط بر نقش‌های اصلی جمله است.")
        ),
        "farsi_04_advanced_syntax_pronoun_shift" to listOf(
            ExplicitRule("farsi_01_syntax_roles_groups", "جهش ضمیر و دستور پیشرفته بر پایهٔ شناخت نهاد، مفعول، متمم و مضاف‌الیه است.")
        )
    )

    /** قوانین مفهومی دقیق برای دروس انباشتی در همهٔ پایه‌ها (اول تا دوازدهم). */
    private val CONCEPT_RULES_BY_SUBJECT: Map<String, List<ConceptRule>> = mapOf(
        "math" to listOf(
            ConceptRule(
                targetKeywords = listOf("تقسیم"),
                excludeTargetKeywords = listOf("تقسیم کسر", "تقسیم اعشار"),
                prereqKeywords = listOf("ضرب"),
                note = "برای یادگیری تقسیم، ابتدا باید مفهوم و جدول ضرب را بلد باشی.",
                minGrade = Grade.G3,
                maxGradeSpanBack = 1
            ),
            ConceptRule(
                targetKeywords = listOf("کسر", "عدد مخلوط", "مخلوط"),
                excludeTargetKeywords = listOf("آمار", "احتمال"),
                prereqKeywords = listOf("کسر", "تقسیم"),
                note = "برای عملیات و مقایسهٔ کسرها باید مفهوم پایهٔ کسر و تقسیم را بلد باشی.",
                minGrade = Grade.G4,
                maxGradeSpanBack = 1
            ),
            ConceptRule(
                targetKeywords = listOf("اعشار", "اعشاری"),
                prereqKeywords = listOf("کسر"),
                note = "عدد اعشاری شکل دیگری از کسر با مخرج ۱۰، ۱۰۰ و ۱۰۰۰ است؛ اول کسرها را بلد باش.",
                minGrade = Grade.G4,
                maxGradeSpanBack = 1
            ),
            ConceptRule(
                targetKeywords = listOf("درصد", "تناسب", "نسبت"),
                prereqKeywords = listOf("کسر", "اعشار"),
                note = "نسبت، تناسب و درصد مستقیماً بر پایهٔ کسر و اعشار محاسبه می‌شوند.",
                minGrade = Grade.G5,
                maxGradeSpanBack = 1
            ),
            ConceptRule(
                targetKeywords = listOf("مساحت", "حجم"),
                prereqKeywords = listOf("ضرب", "محیط", "اندازه‌گیری", "هندسه"),
                note = "محاسبهٔ مساحت و حجم نیازمند ضرب و شناخت شکل‌های هندسی پایه است.",
                minGrade = Grade.G4,
                maxGradeSpanBack = 1
            ),
            ConceptRule(
                targetKeywords = listOf("عبارت جبری", "جبر", "معادله"),
                excludeTargetKeywords = listOf("دستگاه معادلات", "معادله خط"),
                prereqKeywords = listOf("عددهای صحیح", "اعداد صحیح", "علامت‌دار", "الگو"),
                note = "برای ساده‌سازی عبارت‌های جبری و حل معادله، تسلط بر اعداد صحیح (علامت‌دار) لازم است.",
                minGrade = Grade.G7,
                maxGradeSpanBack = 1
            ),
            ConceptRule(
                targetKeywords = listOf("توان", "جذر", "رادیکال"),
                prereqKeywords = listOf("اعداد صحیح", "عددهای صحیح", "ضرب", "علامت‌دار"),
                note = "توان ضرب تکراری یک عدد در خودش است؛ شناخت ضرب و اعداد علامت‌دار پیش‌نیاز آن است.",
                minGrade = Grade.G7,
                maxGradeSpanBack = 1
            ),
            ConceptRule(
                targetKeywords = listOf("اتحاد", "تجزیه"),
                prereqKeywords = listOf("جبر", "عبارت جبری", "توان"),
                note = "اتحادها و تجزیه ادامهٔ مستقیم ضرب و ساده‌سازی عبارت‌های جبری هستند.",
                minGrade = Grade.G8,
                maxGradeSpanBack = 1
            ),
            ConceptRule(
                targetKeywords = listOf("دستگاه معادلات", "معادله خط", "خط و شیب"),
                prereqKeywords = listOf("معادله", "مختصات", "جبر"),
                note = "برای حل دستگاه معادلات و معادلهٔ خط باید حل معادلهٔ درجه اول و مختصات را بلد باشی.",
                minGrade = Grade.G8,
                maxGradeSpanBack = 1
            ),
            ConceptRule(
                targetKeywords = listOf("احتمال شرطی"),
                prereqKeywords = listOf("احتمال", "شمارش", "ترکیبیات"),
                note = "احتمال شرطی بر پایهٔ قواعد شمارش و احتمال پایه است.",
                minGrade = Grade.G11,
                maxGradeSpanBack = 2
            ),
            ConceptRule(
                targetKeywords = listOf("احتمال", "آمار و احتمال"),
                excludeTargetKeywords = listOf("احتمال شرطی"),
                prereqKeywords = listOf("کسر", "درصد"),
                note = "مقدار احتمال همیشه به‌صورت کسر یا درصد بیان می‌شود.",
                minGrade = Grade.G6,
                maxGradeSpanBack = 1
            ),
            ConceptRule(
                targetKeywords = listOf("تابع"),
                prereqKeywords = listOf("مجموعه", "معادله"),
                note = "مفهوم تابع بر پایهٔ مجموعه‌ها و حل معادله بنا شده است.",
                minGrade = Grade.G10,
                maxGradeSpanBack = 1
            ),
            ConceptRule(
                targetKeywords = listOf("رگرسیون", "پراکندگی", "واریانس", "صدک", "چارک"),
                prereqKeywords = listOf("آمار", "میانگین", "پراکندگی"),
                note = "این مبحث بر پایهٔ آمار توصیفی و شاخص‌های مرکزی است.",
                minGrade = Grade.G10,
                maxGradeSpanBack = 2
            )
        ),
        "arabic" to listOf(
            ConceptRule(
                targetKeywords = listOf("مضارع", "امر", "نهی", "مستقبل"),
                prereqKeywords = listOf("ماضی", "صیغه", "ضمایر"),
                note = "برای صرف فعل مضارع، امر و نهی باید ضمایر و صرف فعل ماضی را بلد باشی.",
                minGrade = Grade.G7,
                maxGradeSpanBack = 1
            ),
            ConceptRule(
                targetKeywords = listOf("مجهول", "باب", "مزید", "معتل"),
                prereqKeywords = listOf("مضارع", "صیغه", "ماضی"),
                note = "شناخت فعل مجهول و باب‌های مزید نیازمند تسلط بر صرف فعل ماضی و مضارع است.",
                minGrade = Grade.G9,
                maxGradeSpanBack = 2
            ),
            ConceptRule(
                targetKeywords = listOf("اسم فاعل", "اسم مفعول", "تفضیل", "مبالغه", "اسم مکان", "مشتق"),
                prereqKeywords = listOf("باب", "مضارع", "فعل"),
                note = "اسم‌های مشتق از ریشه و باب فعل ساخته می‌شوند.",
                minGrade = Grade.G10,
                maxGradeSpanBack = 2
            ),
            ConceptRule(
                targetKeywords = listOf("شرط", "ناقصه", "مقاربه", "وصفیه", "استثنا", "حصر", "حال", "تمییز", "منادی", "منصوبات"),
                prereqKeywords = listOf("ضمایر", "انواع کلمه", "مضارع", "صیغه", "فاعل"),
                note = "برای تحلیل این ساختارهای نحوی، شناخت انواع کلمه، نقش‌ها و صرف فعل ضروری است.",
                minGrade = Grade.G10,
                maxGradeSpanBack = 2
            )
        ),
        "english" to listOf(
            ConceptRule(
                targetKeywords = listOf("گذشته", "آینده", "استمراری", "کامل", "tense", "زمان"),
                prereqKeywords = listOf("ضمایر", "to be", "حال ساده", "ساختار جمله"),
                note = "برای یادگیری زمان‌های انگلیسی، اول ضمایر و ساختار پایهٔ جمله را بلد باش.",
                minGrade = Grade.G7,
                maxGradeSpanBack = 2
            ),
            ConceptRule(
                targetKeywords = listOf("مجهول", "passive", "شرطی", "conditional", "موصولی", "relative", "پرسش کوتاه", "tag"),
                prereqKeywords = listOf("زمان", "tense", "گذشته"),
                note = "این ساختارها مستقیماً بر پایهٔ تسلط بر زمان‌های انگلیسی ساخته می‌شوند.",
                minGrade = Grade.G10,
                maxGradeSpanBack = 2
            )
        ),
        "fonoon" to listOf(
            ConceptRule(
                targetKeywords = listOf("اختیارات", "بحر", "بحور", "ناهمسان", "همسان", "سماعی", "وزن عروضی", "تقطیع", "تندخوانی", "بارکد"),
                excludeTargetKeywords = listOf("هجا و خط", "پایه تقطیع", "هجا با دست"),
                prereqKeywords = listOf("تقطیع", "هجا", "U و", "وزن شعر"),
                note = "برای یادگیری اوزان، اختیارات و بحور، اول تقطیع هجایی را مسلط شو.",
                minGrade = Grade.SUB_ZERO,
                maxGradeSpanBack = 12
            ),
            ConceptRule(
                targetKeywords = listOf("استعاره", "مجاز", "کنایه"),
                prereqKeywords = listOf("تشبیه"),
                note = "شناخت دقیق تشبیه و ارکان آن پایهٔ تشخیص استعاره و سایر آرایه‌های بیانی است.",
                minGrade = Grade.G10,
                maxGradeSpanBack = 1
            ),
            ConceptRule(
                targetKeywords = listOf("سبک عراقی"),
                prereqKeywords = listOf("سبک خراسانی"),
                note = "تحولات سبک عراقی در مقایسه با ویژگی‌های سبک خراسانی درک می‌شود.",
                minGrade = Grade.G10,
                maxGradeSpanBack = 1
            ),
            ConceptRule(
                targetKeywords = listOf("سبک هندی", "بازگشت", "مشروطه"),
                prereqKeywords = listOf("سبک عراقی", "سبک خراسانی"),
                note = "شناخت سبک هندی و دورهٔ بازگشت نیازمند آشنایی با سبک‌های پیشین است.",
                minGrade = Grade.G11,
                maxGradeSpanBack = 2
            )
        ),
        "farsi" to listOf(
            // فقط دروس صریح دستور زبان؛ داستان‌ها و شعرها هیچ پیش‌نیاز مصنوعی نمی‌گیرند
            ConceptRule(
                targetKeywords = listOf("گروه اسمی", "وابسته", "جهش ضمیر", "جمله مرکب", "نقش‌های تبعی", "ساختمان واژه"),
                prereqKeywords = listOf("نقش‌های دستوری", "نهاد", "گزاره", "اجزای جمله"),
                note = "برای تحلیل گروه اسمی و دستور پیشرفته، شناخت نقش‌های اصلی جمله ضروری است.",
                minGrade = Grade.G9,
                maxGradeSpanBack = 2
            )
        ),
        "geography" to listOf(
            ConceptRule(
                targetKeywords = listOf("GIS", "سامانه اطلاعات جغرافیایی", "اقلیم", "مخاطرات", "آمایش"),
                prereqKeywords = listOf("مختصات", "نقشه", "موقعیت"),
                note = "تحلیل اقلیم، مخاطرات و GIS بر پایهٔ شناخت نقشه و مختصات جغرافیایی است.",
                minGrade = Grade.G10,
                maxGradeSpanBack = 2
            )
        ),
        "science" to listOf(
            ConceptRule(
                targetKeywords = listOf("نیرو", "حرکت", "فشار", "کار و انرژی", "ماشین", "اهرم"),
                prereqKeywords = listOf("نیرو", "حرکت", "انرژی", "اندازه‌گیری", "جرم"),
                note = "برای درک مبحث نیرو و حرکت، شناخت پایهٔ انرژی و نیرو ضروری است.",
                minGrade = Grade.G4,
                maxGradeSpanBack = 3
            ),
            ConceptRule(
                targetKeywords = listOf("الکتریسیته", "مغناطیس", "مدار", "آهنربا"),
                prereqKeywords = listOf("الکتریسیته", "برق", "آهنربا", "مغناطیس", "انرژی"),
                note = "مفاهیم مدار الکتریکی و مغناطیس بر پایهٔ شناخت اولیهٔ برق و آهنربا بنا می‌شود.",
                minGrade = Grade.G5,
                maxGradeSpanBack = 3
            ),
            ConceptRule(
                targetKeywords = listOf("اتم", "مولکول", "عنصر", "ترکیب", "واکنش شیمیایی", "تغییرات شیمیایی"),
                prereqKeywords = listOf("ماده", "تغییرات", "مخلوط", "حالت‌های ماده", "اتم"),
                note = "شناخت ساختار اتم و تغییرات شیمیایی بر پایهٔ شناخت حالات و مخلوط‌های ماده است.",
                minGrade = Grade.G5,
                maxGradeSpanBack = 3
            ),
            ConceptRule(
                targetKeywords = listOf("سلول", "یاخته", "دستگاه گوارش", "گردش خون", "تنفس", "عصبی"),
                prereqKeywords = listOf("بدن", "سلول", "یاخته", "جانداران", "گوارش"),
                note = "فهم دستگاه‌های بدن انسان بر شناخت یاخته و ساختار پایهٔ بدن استوار است.",
                minGrade = Grade.G5,
                maxGradeSpanBack = 3
            ),
            ConceptRule(
                targetKeywords = listOf("نور", "بازتاب", "شکست", "عدسی", "آینه"),
                prereqKeywords = listOf("نور", "سایه", "آینه", "بینایی"),
                note = "قوانین آینه‌ها و عدسی‌ها ادامهٔ مباحث پایهٔ نور و بازتاب است.",
                minGrade = Grade.G5,
                maxGradeSpanBack = 3
            )
        )
    )

    private fun isAllowedPrerequisiteGrade(targetGrade: Grade, candidateGrade: Grade): Boolean {
        if (candidateGrade.number > targetGrade.number) return false
        return when {
            targetGrade == Grade.SUB_ZERO -> candidateGrade == Grade.SUB_ZERO
            targetGrade.number in Grade.G1.number..Grade.G9.number ->
                candidateGrade.number in Grade.G1.number..targetGrade.number
            else -> true
        }
    }

    private fun isStrictlyBefore(candidate: ZeroLesson, target: ZeroLesson, sameSubject: Boolean): Boolean {
        if (candidate.id == target.id) return false
        if (!isAllowedPrerequisiteGrade(target.grade, candidate.grade)) return false
        if (candidate.grade.number < target.grade.number) return true
        return !sameSubject || TEACHING_ORDER.compare(candidate, target) < 0
    }

    private fun gradeTagOf(grade: Grade): String =
        if (grade == Grade.SUB_ZERO) "پیش‌نیاز پایه" else "پایه ${grade.label}"

    private val CLEAN_PREFIX_RE = Regex(
        """^(?:درس|فصل|گام|پله|تمرین|خودارزیابی|آزمون|مرور)\s*(?:[۰-۹\d]+\s*)?(?:[:—\-–]\s*)?"""
    )

    private fun normalizeForMatch(text: String): String =
        text.replace('ي', 'ی')
            .replace('ك', 'ک')
            .replace('\u200C', ' ')
            .lowercase()

    /**
     * اگر درس صراحتاً ادامهٔ بخش قبلی باشد (مثل «چه خبر؟ (۲) ← چه خبر؟ (۱)»، «بدن ما بخش دوم ← بخش یکم»،
     * «عقل ۲ ← عقل ۱»)، همان بخش قبلی در همین پایه و درس را برمی‌گرداند.
     */
    private fun findPartContinuationPrerequisite(
        lesson: ZeroLesson,
        sameGradeEarlier: List<ZeroLesson>
    ): ZeroLesson? {
        if (sameGradeEarlier.isEmpty()) return null
        val t = lesson.title
        val pairs = listOf(
            "(۲)" to "(۱)",
            "(2)" to "(1)",
            "(۳)" to "(۲)",
            "(3)" to "(2)",
            "بخش دوم" to "بخش یکم",
            "بخش دوم" to "بخش اول",
            "بخش ۲" to "بخش ۱",
            "بخش سوم" to "بخش دوم",
            "قسمت دوم" to "قسمت اول",
            "قسمت ۲" to "قسمت ۱",
            "عقل ۲" to "عقل ۱"
        )
        for ((currMarker, prevMarker) in pairs) {
            if (currMarker in t) {
                val stem = extractTopicStem(t.replace(currMarker, ""))
                if (stem.length >= 4) {
                    val match = sameGradeEarlier.lastOrNull { cand ->
                        prevMarker in cand.title &&
                            shareMeaningfulTopic(stem, extractTopicStem(cand.title.replace(prevMarker, "")))
                    }
                    if (match != null) return match
                }
            }
        }
        return null
    }

    private fun extractTopicStem(rawTitle: String): String {
        val afterColon = rawTitle.substringAfterLast(':', rawTitle)
        val beforeDash = afterColon.substringBefore('—').substringBefore('–').substringBefore(" - ")
        return normalizeForMatch(CLEAN_PREFIX_RE.replace(beforeDash.trim(), "")).trim()
    }

    private val STOP_WORDS = setOf(
        "درس", "فصل", "بخش", "قسمت", "تمرین", "آزمون", "مرور", "پایه", "کتاب",
        "اول", "دوم", "سوم", "چهارم", "پنجم", "ششم", "هفتم", "هشتم", "نهم",
        "دهم", "یازدهم", "دوازدهم", "از", "در", "به", "با", "برای", "و", "یا",
        "صفر", "ریاضی", "علوم", "فارسی", "عربی", "زبان", "انگلیسی", "تاریخ",
        "جغرافیا", "دینی", "هدیه", "هدیه‌ها", "قرآن", "مطالعات", "اجتماعی", "پیام"
    )

    private fun topicTokens(stem: String): Set<String> =
        stem.split(HOISTED_RE_1_PrerequisiteGraphResolver)
            .map { it.trim() }
            .filter { it.length >= 3 && it !in STOP_WORDS }
            .toSet()

    private fun shareMeaningfulTopic(stemA: String, stemB: String): Boolean {
        if (stemA.isBlank() || stemB.isBlank()) return false
        if (stemA == stemB) return true
        val tokA = topicTokens(stemA)
        val tokB = topicTokens(stemB)
        if (tokA.isEmpty() || tokB.isEmpty()) return false
        val overlap = tokA.intersect(tokB)
        return overlap.size >= 2 || (tokA.size == 1 && overlap.size == 1)
    }

    private fun matchesKeyword(title: String, keyword: String): Boolean {
        val normTitle = normalizeForMatch(title)
        val normKw = normalizeForMatch(keyword)
        if (' ' in normKw) {
            return normKw in normTitle
        }
        val toks = topicTokens(title)
        return normKw in toks || normTitle == normKw
    }

    /**
     * برای درس‌های تمرین/خودارزیابی (مثل «تمرین فصل ۲ ریاضی ششم: کسر»)، فقط درس‌نامهٔ متناظر
     * همان فصل در همان پایه را پیدا می‌کند.
     */
    private fun findPracticeSourceLesson(
        lesson: ZeroLesson,
        sameGradeEarlier: List<ZeroLesson>
    ): ZeroLesson? {
        val isPractice = lesson.sectionType == SectionType.TEST ||
            lesson.sectionType == SectionType.REVIEW ||
            lesson.title.contains("تمرین ") ||
            lesson.title.contains("خودارزیابی")
        if (!isPractice) return null

        val lessonPool = sameGradeEarlier.filter { it.sectionType == SectionType.LESSON }
        if (lessonPool.isEmpty()) return null

        val cleanLessonTitle = lesson.title.replace(Regex("""^(?:درس|فصل|گام|پله|تمرین|خودارزیابی|آزمون|مرور)\s+[۰-۹\d]+\s*[:—\-–]\s*"""), "")
        val stem = extractTopicStem(cleanLessonTitle)
        val topicMatch = lessonPool.lastOrNull { cand ->
            shareMeaningfulTopic(stem, extractTopicStem(cand.title))
        }
        if (topicMatch != null) return topicMatch

        val chapterNumMatch = Regex("""(?:فصل|درس)\s+([۰-۹\d]+)""").find(cleanLessonTitle)?.groupValues?.get(1)
        if (chapterNumMatch != null) {
            val byChapter = lessonPool.lastOrNull { cand ->
                Regex("""(?:فصل|درس)\s+$chapterNumMatch(?![۰-۹\d])""").containsMatchIn(cand.title)
            }
            if (byChapter != null) return byChapter
        }
        return null
    }

    fun resolve(lesson: ZeroLesson, allLessons: List<ZeroLesson>): List<LessonPrerequisiteLink> {
        val results = mutableListOf<LessonPrerequisiteLink>()
        val addedIds = HashSet<String>()
        val currentSubjId = lesson.normalizedSubjectId()
        val useGlobalIndex = FlashcardAndQuizBank.isGlobalCatalog(allLessons)

        val byId = if (useGlobalIndex) FlashcardAndQuizBank.lessonsById else allLessons.associateBy { it.id }
        val sameSubjectPool = if (useGlobalIndex) {
            FlashcardAndQuizBank.lessonsBySubjectSorted[currentSubjId].orEmpty()
        } else {
            allLessons.filter { it.normalizedSubjectId() == currentSubjId }.sortedWith(TEACHING_ORDER)
        }

        val currentIndex = sameSubjectPool.indexOfFirst { it.id == lesson.id }
        val earlierSameSubject = if (currentIndex >= 0) {
            sameSubjectPool.subList(0, currentIndex)
        } else {
            sameSubjectPool.filter { TEACHING_ORDER.compare(it, lesson) < 0 }
        }.filter { isStrictlyBefore(it, lesson, sameSubject = true) }

        fun addIfValid(candidate: ZeroLesson?, note: String, badgeOverride: String? = null, maxResults: Int = 12) {
            if (candidate == null || results.size >= maxResults) return
            val sameSubj = candidate.normalizedSubjectId() == currentSubjId
            if (!isStrictlyBefore(candidate, lesson, sameSubject = sameSubj)) return
            if (!addedIds.add(candidate.id)) return
            results.add(
                LessonPrerequisiteLink(
                    prerequisiteLessonId = candidate.id,
                    prerequisiteTitle = candidate.title,
                    prerequisiteBadge = badgeOverride ?: gradeTagOf(candidate.grade),
                    note = note
                )
            )
        }

        // ۰-الف) فرهنگیان v7: فقط پیش‌نیازهای صریح مجموعهٔ مرتب
        if (FarhangianBookIndex1406.owns(lesson.id)) {
            FarhangianBookIndex1406.prerequisites[lesson.id]?.forEach { (pid, note) ->
                addIfValid(candidate = byId[LessonIdAliases.resolve(pid)], note = note)
            }
            return results
        }

        // ۰-ب) دین و انگلیسی v7: پیش‌نیازهای صریح (درس‌های «پایه از صفر» و زنجیرهٔ کتاب)
        DiniEnglishBookIndex1406.prerequisites[lesson.id]?.let { pre ->
            pre.forEach { (pid, note) -> addIfValid(candidate = byId[pid], note = note) }
            if (DiniEnglishBookIndex1406.owns(lesson.id)) return results
        }

        // ۰-ج) درس‌های تازهٔ نمایهٔ کتاب رسمی (BookIndex1406): پیش‌نیاز صریح + روال عادی
        BookIndex1406.prerequisites[lesson.id]?.forEach { (pid, note) ->
            addIfValid(candidate = byId[LessonIdAliases.resolve(pid)], note = note)
        }

        // ۰) درس‌های کتاب‌محور v7: فقط پیش‌نیازهای صریحی که از روی کتاب تعیین شده‌اند
        if (ArabicBookIndex1406.owns(lesson.id)) {
            ArabicBookIndex1406.prerequisites[lesson.id]?.forEach { (pid, note) ->
                addIfValid(candidate = byId[LessonIdAliases.resolve(pid)], note = note)
            }
            return results
        }
        if (PhiloMathBookIndex1406.owns(lesson.id)) {
            PhiloMathBookIndex1406.prerequisites[lesson.id]?.forEach { (pid, note) ->
                addIfValid(candidate = byId[LessonIdAliases.resolve(pid)], note = note)
            }
            return results
        }
        if (SocialBookIndex1406.owns(lesson.id) || SocialBookIndex1406.prerequisites.containsKey(lesson.id)) {
            SocialBookIndex1406.prerequisites[lesson.id]?.forEach { (pid, note) ->
                addIfValid(candidate = byId[LessonIdAliases.resolve(pid)], note = note)
            }
            return results
        }

        // ۰-ب) فارسی و فنون v7: «پایه از صفر» (far0-NN) بر پایهٔ اصطلاح‌های درس + پیش‌نیاز صریح کتاب
        PersianZeroPrereqs1406.map[lesson.id]?.let { zero ->
            zero.firstOrNull()?.let { (pid, note) -> addIfValid(candidate = byId[pid], note = note, badgeOverride = "پایه از صفر") }
            EXPLICIT_PREREQUISITES[lesson.id]?.forEach { rule -> addIfValid(candidate = byId[rule.prereqId], note = rule.note) }
            zero.drop(1).forEach { (pid, note) -> addIfValid(candidate = byId[pid], note = note, badgeOverride = "پایه از صفر") }
            return results
        }

        // ۱) ارتباط تمرین/خودارزیابی با درس‌نامهٔ اصلی همان فصل
        val sameGradeEarlier = earlierSameSubject.filter { it.grade == lesson.grade }
        findPracticeSourceLesson(lesson, sameGradeEarlier)?.let { sourceLesson ->
            addIfValid(
                candidate = sourceLesson,
                note = "برای حل دقیق این تمرین، ابتدا درس‌نامهٔ اصلی همین فصل را بخوان."
            )
            return results
        }

        // ۲) ادامهٔ مستقیم بخش ۲ از بخش ۱ (مثل «چه خبر؟ (۲) ← چه خبر؟ (۱)» یا «عقل ۲ ← عقل ۱»)
        findPartContinuationPrerequisite(lesson, sameGradeEarlier)?.let { partOne ->
            addIfValid(
                candidate = partOne,
                note = "این درس ادامهٔ مستقیم بخش قبلی همین مبحث است."
            )
        }

        // ۳) پیش‌نیازهای صریح و دقیق برای درس‌های مشخص متوسطه دوم و کنکور
        EXPLICIT_PREREQUISITES[lesson.id]?.forEach { rule ->
            val resolvedPrereqId = LessonIdAliases.resolve(rule.prereqId)
            addIfValid(candidate = byId[resolvedPrereqId], note = rule.note)
        }

        // ۴) پیش‌نیاز ریشه‌ای فلسفه یازدهم و دوازدهم ← منطق دهم / فلسفه یازدهم
        if (currentSubjId == "philosophy" && !lesson.isLogicLesson() && lesson.grade.number >= Grade.G11.number) {
            val philPool = if (useGlobalIndex) {
                FlashcardAndQuizBank.lessonsBySubjectSorted["philosophy"].orEmpty() +
                    FlashcardAndQuizBank.lessonsBySubjectSorted["logic"].orEmpty()
            } else {
                allLessons.filter { it.normalizedSubjectId() == "philosophy" || it.normalizedSubjectId() == "logic" }
            }
            if (lesson.grade == Grade.G12 && results.isEmpty()) {
                val phil11 = philPool.firstOrNull {
                    it.id == "phil1-08-tarikhche-marefat" || it.id == "phil1-06-emkan-shenakht" || it.id == "phil_11_ch2_epistemology_knowledge"
                } ?: philPool.firstOrNull { !it.isLogicLesson() && it.grade == Grade.G11 && it.sectionType == SectionType.LESSON }
                addIfValid(
                    candidate = phil11,
                    note = "مباحث فلسفه دوازدهم بر پایهٔ معرفت‌شناسی و تاریخ فلسفهٔ یازدهم بنا شده است."
                )
            }
            val logic10 = philPool.firstOrNull { it.id == "logic_10_lesson1_2_concepts_terms" }
                ?: philPool.firstOrNull { it.isLogicLesson() && it.grade == Grade.G10 && it.sectionType == SectionType.LESSON }
            addIfValid(
                candidate = logic10,
                note = "فلسفه بر پایهٔ استدلال منطقی است؛ در صورت ابهام در استدلال، منطق دهم را مرور کن.",
                badgeOverride = "منطق دهم"
            )
        }

        // ۵) پیش‌نیازهای مفهومی دقیق برای دروس انباشتی در همهٔ پایه‌ها (اول تا دوازدهم)
        val conceptRules = CONCEPT_RULES_BY_SUBJECT[currentSubjId].orEmpty()
        if (conceptRules.isNotEmpty() && results.size < 2) {
            for (rule in conceptRules) {
                if (results.size >= 2) break
                if (lesson.grade.number < rule.minGrade.number) continue
                val matchesTarget = rule.targetKeywords.any { matchesKeyword(lesson.title, it) }
                if (!matchesTarget) continue
                if (rule.excludeTargetKeywords.any { matchesKeyword(lesson.title, it) }) continue

                val candidatePool = buildList {
                    addAll(earlierSameSubject)
                    for (crossSubj in rule.crossSubjectIds) {
                        val crossPool = if (useGlobalIndex) {
                            FlashcardAndQuizBank.lessonsBySubjectSorted[crossSubj].orEmpty()
                        } else {
                            allLessons.filter { it.normalizedSubjectId() == crossSubj }.sortedWith(TEACHING_ORDER)
                        }
                        addAll(crossPool.filter { isStrictlyBefore(it, lesson, sameSubject = false) })
                    }
                }

                val minAllowedGradeNum = if (lesson.grade.number >= Grade.G10.number) {
                    Grade.SUB_ZERO.number
                } else {
                    (lesson.grade.number - rule.maxGradeSpanBack).coerceAtLeast(Grade.G1.number)
                }

                val matchedPrereq = candidatePool
                    .filter { cand ->
                        cand.sectionType == SectionType.LESSON &&
                            cand.grade.number >= minAllowedGradeNum &&
                            isAllowedPrerequisiteGrade(lesson.grade, cand.grade) &&
                            rule.prereqKeywords.any { kw -> matchesKeyword(cand.title, kw) }
                    }
                    // نزدیک‌ترین درسِ هم‌پایه یا پایهٔ بلافاصله قبل را انتخاب کن
                    .lastOrNull()

                addIfValid(candidate = matchedPrereq, note = rule.note, maxResults = 2)
            }
        }

        return results
    }
}

