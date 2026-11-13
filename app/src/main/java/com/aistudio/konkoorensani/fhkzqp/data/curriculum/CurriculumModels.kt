package com.aistudio.konkoorensani.fhkzqp.data.curriculum

import androidx.compose.ui.graphics.Color
import com.aistudio.konkoorensani.fhkzqp.ui.theme.SubjectArabicColor
import com.aistudio.konkoorensani.fhkzqp.ui.theme.SubjectAroozColor
import com.aistudio.konkoorensani.fhkzqp.ui.theme.SubjectEnglishColor
import com.aistudio.konkoorensani.fhkzqp.ui.theme.SubjectFarhangianColor
import com.aistudio.konkoorensani.fhkzqp.ui.theme.SubjectFonoonColor
import com.aistudio.konkoorensani.fhkzqp.ui.theme.SubjectMathColor
import com.aistudio.konkoorensani.fhkzqp.ui.theme.SubjectPhilosophyColor

data class SubjectMeta(
    val id: String,
    val shortTitle: String,
    val title: String,
    val subtitle: String,
    val konkoorCoefficient: String,
    val targetForZeroStudent: String,
    val color: Color,
    val zeroReassurance: String
) {
    val weightTag: String get() = konkoorCoefficient
}

data class ZeroStep(
    val stepNumber: Int,
    val title: String,
    val simpleExplanation: String,
    val visualDiagramText: String = "",
    val memoryTrick: String = ""
) {
    val cleanExplanation: String
        get() = cleanLessonExplanation(simpleExplanation)

    constructor(
        stepNumber: Int,
        title: String,
        explanation: String
    ) : this(
        stepNumber = stepNumber,
        title = title,
        simpleExplanation = explanation
    )
}

fun cleanLessonExplanation(rawText: String): String {
    if (rawText.isBlank()) return rawText
    var text = rawText
    // Remove all boilerplate headers and repetitive copy-paste intro lines
    text = text.replace(Regex("""👨‍🏫\s*توضیح و یاد دادن به زبان خودمانی[^\n]*\n?"""), "")
    text = text.replace(Regex("""•\s*بیاید این مبحث[^\n]*\n?"""), "")
    text = text.replace(Regex("""•\s*به زبان خیلی ساده، وقتی توی مبحث[^\n]*\n?"""), "")
    text = text.replace(Regex("""•\s*چطور توی ذهنمون قفلش کنیم؟[^\n]*\n?"""), "")
    text = text.replace(Regex("""📖\s*آموزش کامل و پله‌به‌پله مفاهیم این گام:\s*\n?"""), "")
    text = text.replace(Regex("""👨‍🏫\s*آموزش عملی حل سوال[^\n]*\n?"""), "")
    text = text.replace(Regex("""•\s*خیلی وقت‌ها درس رو بلدی، اما سر جلسه نمی‌دونی[^\n]*\n?"""), "")
    text = text.replace(Regex("""•\s*تا اینجا در گام اول با[^\n]*؟»\n?"""), "")
    text = text.replace(Regex("""•\s*رازِ یادگیری عمیق اینه که[^\n]*\n?"""), "")
    text = text.replace(Regex("""•\s*با این دسته‌بندی ذهنی، هم جواب تشریحی[^\n]*\n?"""), "")
    text = text.replace(Regex("""•\s*تشریح خط‌به‌خط مطابق کتاب درسی[^\n]*\n?"""), "")
    text = text.replace(Regex("""\s*۳\)\s*در سوالات تشریحی امتحان نهایی، نوشتن تعریف دقیق[^\n]*\n?"""), "")
    text = text.replace(Regex("""\s*۱\)\s*در این گام ابتدا کلیدواژهٔ اصلی مبحث[^\n]*\n?"""), "")
    text = text.replace(Regex("""\s*۲\)\s*قاعدهٔ محوری این بخش:[^\n]*\n?"""), "")
    text = text.replace(Regex("""نتیجه‌گیری برای امتحان نهایی و تست:[^\n]*\n?"""), "")
    text = text.replace(Regex("""همیشه قبل از انتخاب گزینه، کلیدواژهٔ صورت سوال را چک کنید[^\n]*\n?"""), "")
    return text.trim()
}



data class WorkedExample(
    val question: String,
    val stepByStepSolution: String,
    val commonTrapAlert: String
) {
    constructor(
        question: String,
        stepByStepSolution: String,
        finalAnswer: String,
        isChapterExample: Boolean = true
    ) : this(
        question = question,
        stepByStepSolution = stepByStepSolution,
        commonTrapAlert = "پاسخ نهایی و نکته کلیدی: $finalAnswer"
    )
}

data class MiniCheckQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class ZeroLesson(
    val id: String,
    val subjectId: String,
    val orderIndex: Int,
    val levelBadge: String, // "سطح منفی صفر (-۰)", "سطح صفر (۰)", "سطح پایه (۱)", "سطح کنکور (۲)"
    val title: String,
    val subtitle: String,
    val estimatedMinutes: Int,
    val whyStudentsStruggle: String,
    val steps: List<ZeroStep>,
    val goldenFormulas: List<String>,
    val workedExamples: List<WorkedExample>,
    val miniCheck: MiniCheckQuestion
) {
    constructor(
        id: String,
        subjectId: String,
        orderIndex: Int,
        levelTitle: String,
        title: String,
        zeroHook: String,
        steps: List<ZeroStep>,
        goldenFormulas: List<String>,
        workedExamples: List<WorkedExample>,
        miniCheck: MiniCheckQuestion
    ) : this(
        id = id,
        subjectId = subjectId,
        orderIndex = orderIndex,
        levelBadge = levelTitle,
        title = title,
        subtitle = zeroHook,
        estimatedMinutes = 20,
        whyStudentsStruggle = zeroHook,
        steps = steps,
        goldenFormulas = goldenFormulas,
        workedExamples = workedExamples,
        miniCheck = miniCheck
    )
}

data class FlashcardItem(
    val id: String,
    val subjectId: String,
    val categoryTag: String,
    val frontQuestion: String,
    val backAnswer: String,
    val memoryHook: String
)

data class QuizQuestionItem(
    val id: String,
    val subjectId: String,
    val difficultyTag: String,
    val questionText: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val zeroLevelSolution: String,
    val shortcutTechnique: String
)

object SubjectCatalog {
    val subjects = listOf(
        SubjectMeta(
            id = "math",
            shortTitle = "ریاضی و آمار",
            title = "ریاضی و آمار ۱، ۲ و ۳",
            subtitle = "آموزش گام‌به‌گام از پایه: معادله، تابع، آمار، احتمال و دنباله‌ها",
            konkoorCoefficient = "ضریب ۲ کنکور انسانی + امتحان نهایی",
            targetForZeroStudent = "هدف قطعی: تسلط کامل بر سوالات تستی و تشریحی",
            color = SubjectMathColor,
            zeroReassurance = "از مفاهیم اولیه و بدون فرمول‌های سخت، تمام تیپ‌های سوال را یاد می‌گیری!"
        ),
        SubjectMeta(
            id = "fonoon",
            shortTitle = "علوم و فنون و عروض",
            title = "علوم و فنون ادبی ۱، ۲ و ۳ جامع (آرایه‌ها، سبک‌شناسی، تاریخ ادبیات و عروض و قافیه)",
            subtitle = "ادغام کامل ۲۴ آرایه ادبی، تاریخ ادبیات، سبک‌شناسی، تقطیع هجایی، ۱۶ وزن عروضی، اختیارات شاعری و قافیه در یک پوشه یکپارچه",
            konkoorCoefficient = "ضریب ۳ کنکور انسانی (رتبه‌سازترین درس دفترچه ۱) + امتحان نهایی",
            targetForZeroStudent = "هدف قطعی: نمره ۲۰ نهایی و درصد بالای ۸۰ علوم و فنون و عروض در کنکور",
            color = SubjectFonoonColor,
            zeroReassurance = "هم آرایه‌ها و تاریخ ادبیات و هم تقطیع و وزن‌شناسی عروض را بدون پراکنده شدن ذهن، یک‌جا و به زبان خودمانی یاد می‌گیری!"
        ),
        SubjectMeta(
            id = "sociology",
            shortTitle = "جامعه‌شناسی",
            title = "جامعه‌شناسی ۱، ۲ و ۳",
            subtitle = "کنش اجتماعی، جهان‌های فرهنگی، هویت و نظام نوین جهانی",
            konkoorCoefficient = "ضریب ۲ کنکور انسانی + امتحان نهایی",
            targetForZeroStudent = "هدف قطعی: درک مفهومی متن کتاب و نمره ۲۰ نهایی",
            color = Color(0xFF266369),
            zeroReassurance = "تمام اصطلاحات جامعه‌شناسی را با مثال‌های ملموس جامعه و زندگی یاد می‌گیری."
        ),
        SubjectMeta(
            id = "psychology",
            shortTitle = "روان‌شناسی",
            title = "روان‌شناسی پایه یازدهم",
            subtitle = "رشد، احساس و ادراک، حافظه، تفکر، تصمیم‌گیری، انگیزش و سلامت روان",
            konkoorCoefficient = "ضریب ۲ کنکور انسانی (۲۰ سوال)",
            targetForZeroStudent = "هدف قطعی: تسلط ۱۰۰٪ بر ۸ درس کتاب درسی",
            color = Color(0xFF5D4687),
            zeroReassurance = "شیرین‌ترین درس کنکور را با کاربردهای روزمره و سناریوهای واقعی بیاموز."
        ),
        SubjectMeta(
            id = "economics",
            shortTitle = "اقتصاد",
            title = "اقتصاد پایه دهم",
            subtitle = "مفاهیم بازار، عرضه و تقاضا، پول و بانک، تورم و مالیات و حل مسائل",
            konkoorCoefficient = "ضریب ۱ کنکور انسانی (۱۵ سوال)",
            targetForZeroStudent = "هدف قطعی: حل سریع مسائل محاسباتی و تست‌های مفهومی",
            color = Color(0xFF245D7A),
            zeroReassurance = "روش‌های گام‌به‌گام برای مسائل مالیات، دهک‌ها و ارزش افزوده بدون سردرگمی."
        ),
        SubjectMeta(
            id = "philosophy",
            shortTitle = "فلسفه و منطق",
            title = "فلسفه و منطق جامع (منطق دهم + فلسفه ۱ یازدهم و فلسفه ۲ دوازدهم)",
            subtitle = "ادغام کامل منطق پایه دهم (تصور، تصدیق، قضایا، قیاس و مغالطات) و فلسفه ۱ و ۲ (معرفت‌شناسی، اصالت وجود، علیت و ملاصدرا)",
            konkoorCoefficient = "ضریب ۳ کنکور انسانی + امتحان نهایی فلسفه ۲",
            targetForZeroStudent = "هدف قطعی: تسلط کامل بر تست‌های منطق و فلسفه کنکور و نمره ۲۰ نهایی",
            color = SubjectPhilosophyColor,
            zeroReassurance = "منطق دهم و فلسفه یازدهم و دوازدهم دقیقاً مثل دفترچه کنکور در یک پوشه منظم و به زبان کاملاً خودمانی چیده شده‌اند."
        ),
        SubjectMeta(
            id = "history",
            shortTitle = "تاریخ",
            title = "تاریخ ۱، ۲ و ۳",
            subtitle = "ایران و جهان باستان، تاریخ اسلام و ایران، و تاریخ معاصر",
            konkoorCoefficient = "ضریب ۱ کنکور انسانی + امتحان نهایی تاریخ ۳",
            targetForZeroStudent = "هدف قطعی: تسلط بر خط زمانی رویدادها، سلسله‌ها و پیمان‌ها",
            color = Color(0xFF8C4A27),
            zeroReassurance = "رویدادها را بر محور زمان پیوسته و با جداول منظم به خاطر بسپار."
        ),
        SubjectMeta(
            id = "geography",
            shortTitle = "جغرافیا",
            title = "جغرافیای ۱، ۲ و ۳",
            subtitle = "جغرافیای ایران، جغرافیای ناحیه‌ای و جغرافیای کاربردی",
            konkoorCoefficient = "ضریب ۱ کنکور انسانی + امتحان نهایی جغرافیا ۳",
            targetForZeroStudent = "هدف قطعی: یادگیری کامل نقشه‌ها، نمودارها و مسائل مقیاس",
            color = Color(0xFF7A5429),
            zeroReassurance = "مفاهیم محیطی، زیست‌بوم‌ها و عوارض زمین را با نقشه‌های واضح مرور کن."
        ),
        SubjectMeta(
            id = "arabic",
            shortTitle = "عربی",
            title = "عربی، زبان قرآن ۱، ۲ و ۳",
            subtitle = "ترجمه و تعریب، قواعد ثلاثی مزید، مشتقات، اعراب، حال، تمییز و استثناء",
            konkoorCoefficient = "ضریب ۲ کنکور انسانی + امتحان نهایی عربی ۳",
            targetForZeroStudent = "هدف قطعی: تسلط کامل بر ترجمه و قواعد در خدمت فهم متن",
            color = SubjectArabicColor,
            zeroReassurance = "با تمرکز بر نشانه‌های کلیدی، در کوتاه‌ترین زمان به سوالات عربی پاسخ بده."
        ),
        SubjectMeta(
            id = "dini",
            shortTitle = "دین و زندگی",
            title = "دین و زندگی ۱، ۲ و ۳ جامع (دهم، یازدهم و دوازدهم)",
            subtitle = "آموزش خط‌به‌خط تمام دروس دینی ۱۰، ۱۱ و ۱۲ انسانی + بانک پیام آیات، توحید ذاتی/صفاتی/افعالی/عملی، قضا و قدر و معاد",
            konkoorCoefficient = "ضریب بالا در سوابق تحصیلی نهایی (۶۰٪) + دفترچه اختصاصی فرهنگیان",
            targetForZeroStudent = "هدف قطعی: نمره ۲۰ نهایی دینی و ۱۰۰٪ تست‌های دینی فرهنگیان ۱۴۰۶",
            color = Color(0xFF2C6644),
            zeroReassurance = "تک‌تک آیات عربی کتاب دینی دهم، یازدهم و دوازدهم را با ۱ کلیدواژهٔ رنگی به مفهوم فارسی‌اش قفل کرده‌ایم!"
        ),
        SubjectMeta(
            id = "farsi",
            shortTitle = "فارسی و نگارش نهایی",
            title = "فارسی ۱، ۲ و ۳ + نگارش ۳ (ویژه امتحان نهایی)",
            subtitle = "پوشش کامل فارسی دهم، یازدهم و دوازدهم (دستور، لغت، املا و سه قلمرو) + نگارش ۳ نهایی دوازدهم",
            konkoorCoefficient = "بالاترین ضریب در ۶۰٪ سوابق تحصیلی امتحانات نهایی (فارسی ۳ + نگارش ۳)",
            targetForZeroStudent = "هدف قطعی: نمره ۲۰ قطعی در امتحانات نهایی فارسی و نگارش ۳",
            color = Color(0xFF7D3250),
            zeroReassurance = "تمام مباحث دستور، املا، قلمروهای فارسی و قالب‌های نمره ۲۰ نگارش ۳ نهایی یک‌جا در همین پوشه ادغام شده‌اند!"
        ),
        SubjectMeta(
            id = "english",
            shortTitle = "زبان انگلیسی",
            title = "زبان انگلیسی ۱، ۲ و ۳ (ویژه امتحان نهایی)",
            subtitle = "گرامر، واژگان کلیدی، کلوزتست و درک مطلب Vision 1, 2, 3 به زبان فارسی",
            konkoorCoefficient = "تأثیر مستقیم در ۶۰٪ سوابق تحصیلی امتحانات نهایی",
            targetForZeroStudent = "هدف قطعی: نمره کامل ۲۰ در امتحان نهایی زبان انگلیسی",
            color = SubjectEnglishColor,
            zeroReassurance = "با ساختار گرامری شفاف و الگوهای تکرارشونده، زبان را از پایه بیاموز."
        ),
        SubjectMeta(
            id = "farhangian",
            shortTitle = "منابع فرهنگیان",
            title = "منابع اختصاصی کنکور دانشگاه فرهنگیان ۱۴۰۶ (مهارت معلمی قرائتی + هوش)",
            subtitle = "مهارت‌های معلمی استاد قرائتی + تعلیم و تربیت اسلامی + هوش و استعداد معلمی + مصاحبه گزینش",
            konkoorCoefficient = "دفترچه اختصاصی کنکور فرهنگیان ۱۴۰۶ + مصاحبه گزینش",
            targetForZeroStudent = "هدف قطعی: قبولی قطعی در دانشگاه فرهنگیان ۱۴۰۶ از رشته انسانی",
            color = SubjectFarhangianColor,
            zeroReassurance = "همه منابع رسمی دفترچه اختصاصی فرهنگیان و سوالات مصاحبه به تفکیک کتاب در این پوشه جمع شده‌اند."
        ),
        SubjectMeta(
            id = "general_humanities",
            shortTitle = "سلامت و هویت نهایی",
            title = "سلامت و بهداشت ۱۲ و هویت اجتماعی ۱۲ (امتحان نهایی دوازدهم)",
            subtitle = "پوشش دقیق دو کتاب عمومی دارای امتحان نهایی رسمی پایه دوازدهم: سلامت و بهداشت ۱۲ و هویت اجتماعی ۱۲",
            konkoorCoefficient = "تأثیر مستقیم در ۶۰٪ سوابق تحصیلی امتحانات نهایی دوازدهم",
            targetForZeroStudent = "هدف قطعی: نمره ۲۰ کامل در امتحانات نهایی سلامت و بهداشت و هویت اجتماعی دوازدهم",
            color = Color(0xFF385E78),
            zeroReassurance = "دروس غیرنهایی و غیرکنکوری حذف شده‌اند و فقط سلامت و بهداشت ۱۲ و هویت اجتماعی ۱۲ به تفکیک کتاب قرار دارند."
        )
    )

    fun getSubjectById(id: String): SubjectMeta {
        val mappedId = when (id) {
            "arooz" -> "fonoon"
            "logic" -> "philosophy"
            "negaresh", "persian" -> "farsi"
            "social_identity", "media_environment", "salamat" -> "general_humanities"
            "study_methods", "general" -> "farhangian"
            "history_geo" -> "history"
            "social_psych_econ" -> "sociology"
            else -> id
        }
        return subjects.find { it.id == mappedId } ?: subjects.first()
    }
}

fun ZeroLesson.normalizedSubjectId(): String = when (id) {
    // Logic & Philosophy unified into "philosophy"
    "phil_00_khodemoni_logic_10_complete",
    "phil_01_logic_concepts_five_universals",
    "phil_02_logic_propositions_square",
    "phil_03_logic_syllogisms_fallacies",
    "philo_01_logic_concepts_definitions",
    "philo_02_logic_propositions_square",
    "philo_03_logic_syllogism_conditional",
    "logic_10_lesson1_2_concepts_terms",
    "logic_10_lesson3_4_relations_five_universals",
    "logic_10_lesson5_definitions",
    "logic_phil_complete_mastery" -> "philosophy"

    // History lessons in "history"
    "hist_00_elementary_to_9th_zero",
    "hist_01_grade10_1403",
    "hist_02_grade11_1404",
    "hist_03_grade12_1405",
    "hist_04_treaties_kings_konkoor_tables" -> "history"

    // Geography lessons in "geography"
    "geo_00_zero_maps_coordinates",
    "geo_01_grade10_1403",
    "geo_10_ch1_location_topography_climate_rivers",
    "geo_10_ch3_economy_transport_borders",
    "geo_02_grade11_1404",
    "geo_11_ch1_regions_biomes_culture",
    "geo_11_ch3_case_studies_sw_asia_europe",
    "geo_03_grade12_1405",
    "geo_12_ch1_applied_geography_hazards" -> "geography"

    // Sociology lessons in "sociology"
    "soc_000_khodemoni_zero_to_100",
    "soc_00_elementary_to_9th_zero",
    "soc_01_grade10_1403_complete",
    "soc_01b_grade10_identity_mobility_control",
    "soc_10_ch1_human_social_action",
    "soc_10_ch2_culture_layers_values",
    "soc_02_grade11_1404_complete",
    "soc_02b_grade11_west_islam_modernity",
    "soc_11_ch1_cultural_world_globalization",
    "soc_03_grade12_1405_complete",
    "soc_12_ch1_three_approaches_social_sciences" -> "sociology"

    // Psychology lessons in "psychology"
    "psych_00_zero_khodemoni",
    "psych_01_grade11_1404_complete",
    "psych_02_sensation_memory_forgetting" -> "psychology"

    // Economics lessons in "economics"
    "econ_01_grade10_1403_complete",
    "econ_02_math_problems_shortcuts_100",
    "econ_03_gdp_inflation_unemployment_budget" -> "economics"

    // Din o Zendegi 1, 2, 3 in "dini"
    "dini_01_grade10_1403_complete",
    "dini_10_ch1_purpose_creation_theology",
    "dini_10_ch3_friendship_ethics_society",
    "dini_02_grade11_1404_complete",
    "dini_11_ch1_divine_guidance_quran_prophet",
    "dini_11_ch3_imams_life_ghaybat_velayat",
    "dini_03_grade12_1405_complete",
    "far_05_dini_farhangian_ensani",
    "far_08_dini_complete_10_11_12_1406" -> "dini"

    // Farsi & Negaresh 1, 2, 3 unified into "farsi"
    "far_09_farsi_grammar_1_to_12_1406",
    "farsi_02_vocab_spelling_3_realms",
    "farsi_10_ch2_literary_intellectual_realms",
    "farsi_12_ch1_syntax_noun_phrase_realms",
    "farsi_12_ch2_final_exam_vocab_spelling_authors",
    "farsi_03_negaresh_final_exam_20",
    "negaresh_10_ch2_proverb_parable_writing",
    "negaresh_master_10_11_12_complete" -> "farsi"

    // Social Identity 12, Health & Hygiene 12, Media 10, Environment 11, Family 12 unified into "general_humanities"
    "gen_02_hoviyat_family_grade12_1405",
    "hoviyat_04_iranian_islamic_identity_globalization",
    "hoviyat_master_grade12_final20",
    "gen_01_salamat_grade12_1405",
    "salamat_01_health_dimensions_nutrition_bmi",
    "salamat_master_grade12_final20",
    "gen_03_mohit_zist_grade11_1404",
    "gen_04_savad_resaneh_karafarini_grade10_1403",
    "resaneh_10_ch2_media_diet_ethics_entrepreneurship",
    "mohit_11_ch2_biodiversity_energy_pollution",
    "family_12_management_lifestyle_complete",
    "far_10_remaining_humanities_books_10_11_12" -> "general_humanities"

    // Modern Learning Methods & Farhangian unified into "farhangian"
    "study_01_feynman_active_recall_leitner",
    "study_02_cornell_mindmap_speed_reading",
    "study_03_konkoor_test_strategy_final20",
    "study_04_feynman_technique_deep_mastery",
    "persian_internet_konkoor_gems" -> "farhangian"

    else -> when {
        id.startsWith("math_") -> "math"
        id.startsWith("fonoon_") || id.startsWith("arooz_") -> "fonoon"
        id.startsWith("soc_") -> "sociology"
        id.startsWith("psych_") -> "psychology"
        id.startsWith("econ_") -> "economics"
        id.startsWith("phil_") || id.startsWith("philo_") || id.startsWith("logic_") -> "philosophy"
        id.startsWith("hist_") -> "history"
        id.startsWith("geo_") -> "geography"
        id.startsWith("arabic_") || id.startsWith("arab_") -> "arabic"
        id.startsWith("eng_") || id.startsWith("english_") -> "english"
        id.startsWith("dini_") -> "dini"
        id.startsWith("farsi_") || id.startsWith("persian_") || id.startsWith("negaresh_") -> "farsi"
        id.startsWith("salamat_") || id.startsWith("hoviyat_") || id.startsWith("social_") ||
            id.startsWith("resaneh_") || id.startsWith("mohit_") || id.startsWith("family_") ||
            id.startsWith("media_") || id.startsWith("env_") -> "general_humanities"
        id.startsWith("study_") || id.startsWith("far_") || id.startsWith("farhangian_") -> "farhangian"
        else -> when (subjectId) {
            "arooz" -> "fonoon"
            "logic" -> "philosophy"
            "negaresh", "persian" -> "farsi"
            "social_identity", "media_environment", "salamat" -> "general_humanities"
            "study_methods", "general" -> "farhangian"
            "history_geo" -> if (id.startsWith("geo_")) "geography" else "history"
            "social_psych_econ" -> when {
                id.startsWith("econ_") -> "economics"
                id.startsWith("psych_") -> "psychology"
                else -> "sociology"
            }
            else -> subjectId
        }
    }
}

/**
 * Organizes every lesson into its official Textbook / Level Subcategory Folder
 * with verified textbook edition years for the Konkoor 1406 cohort.
 * Guaranteed unique folder title per (normalizedSubjectId, folderOrder).
 */
fun ZeroLesson.subcategoryFolder(): Pair<Int, String> = when (id) {
    // 1. Math & Statistics
    "math_000_bismillah_mastery",
    "math_00_elementary_school",
    "math_01_signs_fractions",
    "math_01b_powers_radicals_identities",
    "math_02b_sets_venn_intervals" -> 1 to "📘 پیش‌نیاز ریاضی"

    "math_02_equations",
    "math_03_radicals_powers",
    "math_04_functions_domain",
    "math_06_statistics_dispersion",
    "math_09_statistics_percentiles",
    "math_10_ch4_data_display",
    "math_03_functions" -> 2 to "📗 ریاضی و آمار ۱ (دهم)"

    "math_08_logic_propositions",
    "math_11_grade11_functions_exponential",
    "math_07_grade12_regression_time_series",
    "math_05_logic_stats_prob",
    "math_05c_grade11_functions_indices" -> 3 to "📙 ریاضی و آمار ۲ (یازدهم)"

    "math_07_combinatorics_probability",
    "math_10_conditional_probability",
    "math_05_sequences_arithmetic",
    "math_04_sequences",
    "math_05b_counting_permutations_combinations",
    "math_06_grade12_normal_conditional_probability" -> 4 to "📕 ریاضی و آمار ۳ (دوازدهم)"

    "math_12_konkoor_80_percent_shortcuts",
    "math_ultra_fast_techniques" -> 5 to "💎 نکات کنکوری ریاضی"

    // 2. Arabic
    "arabic_step01_alphabet_diacritics_nouns",
    "arabic_0000_absolute_zero_7th_to_12th_khodemoni",
    "arabic_01_word_types_pronouns",
    "arabic_step03_complete_14_sigha_tables",
    "arabic_00_sigha_hand_code",
    "arabic_00_seventh_grade_sigha",
    "arabic_000_bismillah_mastery" -> 1 to "📘 پیش‌نیاز عربی"

    "arabic_01b_numbers_time_nouns",
    "arabic_01_sigha_fingerprint",
    "arabic_step06_all_8_abwab_master_table",
    "arabic_02_verbs_abwab",
    "arabic_02_feal_bab_majhool" -> 2 to "📗 عربی ۱ (دهم انسانی)"

    "arabic_02b_derived_nouns_qaleb",
    "arabic_11_ch1_tafzeel_makan_zaman",
    "arabic_11_ch2_shart_and_naqeseh",
    "arabic_11_ch3_moqarabeh_vasfiyeh_huruf",
    "arabic_03b_grade11_shart_naqeseh_vasf" -> 3 to "📙 عربی ۲ (یازدهم انسانی)"

    "arabic_03_grade12_rules",
    "arabic_03_mansoobat_grade12",
    "arabic_04_grade12_istisna_hasr_hal",
    "arabic_step11_mansoobat_estisna_monada_table" -> 4 to "📕 عربی ۳ (دوازدهم انسانی)"

    "arabic_05_konkoor_translation_keys",
    "arabic_06_konkoor_100_tables_and_traps",
    "arabic_04_mnemonics_final20",
    "arabic_ultra_fast_techniques",
    "arabic_visual_persian_mastery" -> 5 to "💎 نکات کنکوری عربی"

    // 3. English
    "english_000_zero_dictionary_grammar_words",
    "english_step01_pronouns_tobe_sentence_table",
    "english_01_sentence_zero",
    "english_step03_all_tenses_step_by_step_table",
    "english_00_seventh_grade_train",
    "english_00_seventh_grade_abc",
    "english_000_bismillah_mastery" -> 1 to "📘 پیش‌نیاز زبان انگلیسی"

    "english_01_tenses_modals",
    "english_01b_nouns_comparatives_adjectives",
    "english_10_vision1_lesson1_saving_nature",
    "english_10_vision1_lesson2_wonders_creation",
    "english_10_vision1_lesson3_value_knowledge" -> 2 to "📗 زبان انگلیسی ۱ (دهم)"

    "english_01c_gerund_infinitive_conjunctions",
    "english_11_vision2_lesson1_healthy_lifestyle",
    "english_11_vision2_lesson2_gerund_infinitive",
    "english_11_vision2_lesson3_culture_and_art" -> 3 to "📙 زبان انگلیسی ۲ (یازدهم)"

    "english_02_grade12_grammar",
    "english_04_tag_questions_condition_passive",
    "english_step11_passive_conditionals_relative_tags",
    "english_03_grade12_reading_cloze_vocab" -> 4 to "📕 زبان انگلیسی ۳ (دوازدهم)"

    "english_05_konkoor_100_master_tables",
    "english_06_full_vocab_7_to_12_konkoor",
    "english_full_nahaee_konkoor",
    "english_full_persian_mastery" -> 5 to "💎 نکات و لغات زبان"

    // 4 & 5 Unified: Fonoon & Arooz
    "arooz_00_clapping_zero",
    "arooz_01_syllables_zero",
    "arooz_02_cutting_u_dash",
    "fonoon_00_zero_to_100_all_24_arrayeh_step_by_step" -> 1 to "📘 پیش‌نیاز فنون و عروض"

    "arooz_04_ghafieh_rules",
    "arooz_02_ghafieh_radif",
    "arooz_10_ch1_syllables_and_script",
    "arooz_10_ch2_ghafieh_tabsareha",
    "fonoon_10_ch1_history_khorasani",
    "fonoon_10_ch2_badi_tarsee_movazeneh",
    "fonoon_10_ch3_tashbih_majaz_10",
    "fonoon_01b_verbal_figures_saj" -> 2 to "📗 علوم و فنون ۱ (دهم)"

    "arooz_00_bahr_barcode",
    "arooz_03_samaei_rhythms",
    "arooz_03_meters_samaei",
    "arooz_11_ch2_nahamsan_meters",
    "arooz_04_mnemonics_mastery",
    "fonoon_11_ch1_history_eraqi",
    "fonoon_11_ch2_tashbih_types",
    "fonoon_11_ch3_estearah_majaz_kenayeh",
    "fonoon_01_four_pillars",
    "fonoon_01_bayani_figures" -> 3 to "📙 علوم و فنون ۲ (یازدهم)"

    "arooz_03b_poetic_licenses",
    "fonoon_12_ch1_history_hindi_bazgasht",
    "fonoon_02_iham_paradox_badie",
    "fonoon_02_badi_figures",
    "fonoon_02b_spiritual_figures_talmih",
    "fonoon_04_grade12_lafo_nashr_esloob_hasan" -> 4 to "📕 علوم و فنون ۳ (دوازدهم)"

    "arooz_05_all_16_konkoor_meters",
    "arooz_06_konkoor_100_speed_scansion",
    "arooz_fonoon_ultra_fast_techniques",
    "arooz_master_complete_100",
    "fonoon_06_advanced_konkoor_arrayeh_traps",
    "fonoon_03_styles_history",
    "fonoon_05_styles_history_comprehensive",
    "fonoon_07_complete_literary_history_10_11_12",
    "fonoon_04_mnemonics_final20",
    "fonoon_master_arrayeh_micro_notes" -> 5 to "💎 نکات کنکوری علوم و فنون"

    // 6 & 7 Unified: Philosophy & Logic
    "phil_00_khodemoni_logic_10_complete",
    "logic_10_lesson1_2_concepts_terms",
    "logic_10_lesson3_4_relations_five_universals",
    "logic_10_lesson5_definitions",
    "phil_01_logic_concepts_five_universals",
    "phil_02_logic_propositions_square",
    "phil_03_logic_syllogisms_fallacies",
    "philo_01_logic_concepts_definitions",
    "philo_02_logic_propositions_square",
    "philo_03_logic_syllogism_conditional" -> 2 to "📗 منطق (دهم)"

    "phil_11_ch1_what_is_philosophy_greeks",
    "phil_11_ch2_epistemology_knowledge",
    "phil_11_ch3_islamic_philosophy_ethics",
    "phil_04_grade11_history_epistemology",
    "philo_04_grade11_history_epistemology" -> 3 to "📙 فلسفه ۱ (یازدهم)"

    "phil_05_grade12_existence_quiddity",
    "phil_06_grade12_causality_motion_schools",
    "phil_07_grade12_mulla_sadra_and_theology",
    "philo_05_grade12_existence_causality",
    "philo_06_grade12_theology_islamic_schools" -> 4 to "📕 فلسفه ۲ (دوازدهم)"

    "logic_phil_complete_mastery",
    "phil_08_konkoor_100_master_tables",
    "phil_09_khodemoni_philosophy_11_12_complete",
    "philo_07_mnemonics_final20" -> 5 to "💎 نکات کنکوری فلسفه و منطق"

    // 8. History 1, 2, 3
    "hist_00_elementary_to_9th_zero" -> 1 to "📘 پیش‌نیاز تاریخ"
    "hist_10_ch1_ancient_world_mesopotamia_egypt",
    "hist_10_ch2_ancient_iran_medes_achaemenids_parthians_sasanians",
    "hist_01_grade10_1403" -> 2 to "📗 تاریخ ۱ (دهم)"
    "hist_11_ch1_islam_prophet_caliphates",
    "hist_11_ch2_iran_islamic_dynasties_tahirid_to_timurid",
    "hist_02_grade11_1404" -> 3 to "📙 تاریخ ۲ (یازدهم)"
    "hist_12_ch1_afshar_zand_qajar_constitution",
    "hist_12_ch2_pahlavi_oil_nationalization_revolution",
    "hist_03_grade12_1405" -> 4 to "📕 تاریخ ۳ (دوازدهم)"
    "hist_05_safavid_constitutional_oil",
    "hist_04_treaties_kings_konkoor_tables" -> 5 to "💎 نکات کنکوری تاریخ"

    // 9. Geography 1, 2, 3
    "geo_00_zero_maps_coordinates" -> 1 to "📘 پیش‌نیاز جغرافیا"
    "geo_01_grade10_1403",
    "geo_10_ch1_location_topography_climate_rivers",
    "geo_10_ch2_iran_population_settlements_economy",
    "geo_10_ch3_economy_transport_borders" -> 2 to "📗 جغرافیای ایران (دهم)"
    "geo_02_grade11_1404",
    "geo_11_ch1_regions_biomes_culture",
    "geo_11_ch2_economic_political_regions_seas",
    "geo_11_ch3_case_studies_sw_asia_europe" -> 3 to "📙 جغرافیا ۲ (یازدهم)"
    "geo_03_grade12_1405",
    "geo_12_ch1_applied_geography_hazards",
    "geo_12_ch2_climate_spatial_planning_gis" -> 4 to "📕 جغرافیا ۳ (دوازدهم)"
    "geo_04_iran_climate_rivers_gis" -> 5 to "💎 نکات کنکوری جغرافیا"

    // 10. Sociology 1, 2, 3
    "soc_000_khodemoni_zero_to_100",
    "soc_00_elementary_to_9th_zero" -> 1 to "📘 پیش‌نیاز جامعه‌شناسی"
    "soc_10_ch1_human_social_action",
    "soc_10_ch2_culture_layers_values",
    "soc_01_grade10_1403_complete",
    "soc_01b_grade10_identity_mobility_control" -> 2 to "📗 جامعه‌شناسی ۱ (دهم)"
    "soc_11_ch1_cultural_world_globalization",
    "soc_02_grade11_1404_complete",
    "soc_02b_grade11_west_islam_modernity" -> 3 to "📙 جامعه‌شناسی ۲ (یازدهم)"
    "soc_12_ch1_three_approaches_social_sciences",
    "soc_03_grade12_1405_complete",
    "soc_12_ch2_social_order_family_policy" -> 4 to "📕 جامعه‌شناسی ۳ (دوازدهم)"
    "soc_master_10_11_12_full_encyclopedia" -> 5 to "💎 نکات کنکوری جامعه‌شناسی"

    // 11. Psychology 11
    "psych_00_zero_khodemoni" -> 1 to "📘 پیش‌نیاز روان‌شناسی"
    "psych_11_ch1_schools_and_development",
    "psych_02_sensation_memory_forgetting",
    "psych_03_perception_attention_gestalt",
    "psych_04_memory_forgetting_strategies",
    "psych_11_ch3_thinking_problem_solving",
    "psych_11_ch4_stress_mental_health" -> 3 to "📙 روان‌شناسی (یازدهم)"
    "psych_01_grade11_1404_complete" -> 5 to "💎 نکات کنکوری روان‌شناسی"

    // 12. Economics 10
    "econ_02_math_problems_shortcuts_100",
    "econ_full_math_mastery" -> 1 to "📘 پیش‌نیاز مسائل اقتصاد"
    "econ_01_grade10_1403_complete",
    "econ_04_market_equilibrium_curves",
    "econ_10_ch2_market_supply_demand",
    "econ_05_tax_gini_distribution",
    "econ_03_gdp_inflation_unemployment_budget",
    "econ_10_ch4_trade_exchange_resilience" -> 2 to "📗 اقتصاد (دهم)"
    "economics_speed_shortcuts_master" -> 5 to "💎 نکات کنکوری اقتصاد"

    // 13. Din o Zendegi 1, 2, 3
    "dini_10_ch1_purpose_creation_theology",
    "dini_10_ch2_death_barzakh_hereafter",
    "dini_10_ch3_friendship_ethics_society",
    "dini_01_grade10_1403_complete" -> 2 to "📗 دین و زندگی ۱ (دهم)"
    "dini_11_ch1_divine_guidance_quran_prophet",
    "dini_11_ch2_imamate_ghadir_velayat",
    "dini_11_ch3_imams_life_ghaybat_velayat",
    "dini_02_grade11_1404_complete" -> 3 to "📙 دین و زندگی ۲ (یازدهم)"
    "dini_01_tawheed_degrees",
    "dini_03_grade12_1405_complete",
    "dini_04_divine_laws_sunan_barzakh" -> 4 to "📕 دین و زندگی ۳ (دوازدهم)"
    "far_05_dini_farhangian_ensani",
    "far_08_dini_complete_10_11_12_1406" -> 5 to "💎 نکات و آیات دین و زندگی"

    // 14 & 15 Unified: Farsi 1, 2, 3 & Negaresh 3 Final Exam
    "far_09_farsi_grammar_1_to_12_1406" -> 1 to "📘 پیش‌نیاز دستور فارسی"
    "farsi_01_syntax_roles_groups",
    "farsi_10_ch1_grammar_vocab_realms",
    "farsi_10_ch2_literary_intellectual_realms" -> 2 to "📗 فارسی ۱ (دهم)"
    "farsi_02_word_morphology",
    "farsi_11_ch1_grammar_vocab_realms" -> 3 to "📙 فارسی ۲ (یازدهم)"
    "farsi_12_ch1_syntax_noun_phrase_realms",
    "farsi_12_ch2_final_exam_vocab_spelling_authors",
    "farsi_04_advanced_syntax_pronoun_shift" -> 4 to "📕 فارسی ۳ (دوازدهم)"
    "negaresh_02_grade12_final_20_templates",
    "farsi_03_negaresh_final_exam_20" -> 4 to "📕 نگارش ۳ (دوازدهم)"
    "farsi_02_vocab_spelling_3_realms",
    "negaresh_master_10_11_12_complete" -> 5 to "💎 نکات نهایی فارسی و نگارش"

    // 16 & 20 Unified: Farhangian Exclusive Resources
    "far_01_roadmap_1406",
    "far_08_qaraati_teacher_methods_complete",
    "far_02_gharaati_talim" -> 2 to "📗 مهارت معلمی قرائتی و تعلیم و تربیت"
    "far_03a_verbal_logical_math_intelligence_full",
    "far_03_teacher_intelligence",
    "far_09_teacher_aptitude_reasoning" -> 3 to "📙 هوش و استعداد معلمی"
    "far_04_interview_humanities",
    "far_06_comprehensive_interview_scenarios" -> 4 to "📕 مصاحبه و گزینش فرهنگیان"
    "far_07_konkoor_full_package_humanities_tables",
    "farhangian_04_mnemonics_final20",
    "persian_internet_konkoor_gems",
    "study_03_konkoor_test_strategy_final20" -> 5 to "💎 نکات طلایی فرهنگیان"

    // 17 & 18 Unified: Official Grade 12 Final Exam General Books ONLY
    "salamat_master_grade12_final20",
    "salamat_01_health_dimensions_nutrition_bmi",
    "gen_01_salamat_grade12_1405",
    "salamat_02_diseases_communicable_non",
    "salamat_03_mental_health_first_aid" -> 4 to "📕 سلامت و بهداشت (دوازدهم)"
    "hoviyat_master_grade12_final20",
    "hoviyat_01_action_phenomena",
    "hoviyat_02_society_culture",
    "hoviyat_03_reproduction_changes",
    "hoviyat_04_iranian_islamic_identity_globalization",
    "gen_02_hoviyat_family_grade12_1405" -> 4 to "📕 هویت اجتماعی (دوازدهم)"
    "far_10_remaining_humanities_books_10_11_12" -> 5 to "💎 نکات نهایی سلامت و هویت"

    else -> 5 to "💎 نکات و جمع‌بندی"
}

/**
 * فیلتر دروس رسمی کنکور و امتحان نهایی:
 * دروسی که نه در کنکور سراسری/فرهنگیان هستند و نه امتحان نهایی رسمی کشوری دارند
 * (مانند تفکر و سواد رسانه‌ای دهم، کارآفرینی دهم، انسان و محیط زیست یازدهم، مدیریت خانواده دوازدهم، و نگارش ۱ و ۲)
 * به طور کامل از برنامه حذف می‌شوند.
 */
private val NON_KONKOOR_NON_NAHAEE_LESSON_IDS = setOf(
    "gen_04_savad_resaneh_karafarini_grade10_1403",
    "resaneh_01_persuasion_techniques",
    "resaneh_10_ch2_media_diet_ethics_entrepreneurship",
    "gen_03_mohit_zist_grade11_1404",
    "mohit_11_ch2_biodiversity_energy_pollution",
    "family_12_management_lifestyle_complete",
    "negaresh_01_grade10_objective_subjective",
    "negaresh_10_ch2_proverb_parable_writing",
    "negaresh_03_grade11_report_dialogue_recreate",
    "study_01_feynman_active_recall_leitner",
    "study_02_cornell_mindmap_speed_reading",
    "study_04_feynman_technique_deep_mastery"
)

fun ZeroLesson.isInKonkoorOrNahaee(): Boolean = id !in NON_KONKOOR_NON_NAHAEE_LESSON_IDS

/**
 * شناسنامه دقیق تعداد صفحات و فصول تمامی کتب رسمی کنکور انسانی، فرهنگیان و امتحانات نهایی
 * جهت استفاده در موتور هوش مصنوعی برنامه‌ریزی روزانه و بودجه‌بندی صفحه‌به‌صفحه
 */
object SubjectCognitiveCategory {
    const val ANALYTICAL = "ANALYTICAL"
    const val CONCEPTUAL = "CONCEPTUAL"
    const val MEMORIZATION = "MEMORIZATION"
}

data class OfficialTextbookPageSpec(
    val bookId: String,
    val subjectId: String,
    val gradeLevel: Int, // 2=دهم, 3=یازدهم, 4=دوازدهم/نهایی
    val bookTitle: String,
    val shortTitle: String,
    val ministryCode: String,
    val totalPages: Int,
    val totalLessonsOrChapters: Int,
    val examWeight: Int, // 1..5 اهمیت در کنکور و نهایی
    val cognitiveCategory: String, // "ANALYTICAL", "CONCEPTUAL", "MEMORIZATION"
    val pagesPerStudyHourBase: Int // میانگین صفحه در هر ساعت مطالعه استاندارد
) {
    val chaptersCount: Int get() = totalLessonsOrChapters
    val standardPagesPerHour: Int get() = pagesPerStudyHourBase
    val examWeightCoefficient: Int get() = examWeight
    val isInKonkoor: Boolean get() = subjectId !in listOf("farsi", "english", "general_humanities")
    val isInNahaee: Boolean get() = gradeLevel == 4 || subjectId != "farhangian"
}

object OfficialTextbookPageRegistry {
    val books: List<OfficialTextbookPageSpec> = listOf(
        // ۱. ریاضی و آمار ۱، ۲ و ۳ (ضریب ۲ کنکور + نهایی)
        OfficialTextbookPageSpec("bk_math_10", "math", 2, "ریاضی و آمار ۱ (دهم انسانی)", "ریاضی ۱ دهم", "۱۱۰۲۱۵", 112, 4, 4, "ANALYTICAL", 6),
        OfficialTextbookPageSpec("bk_math_11", "math", 3, "ریاضی و آمار ۲ (یازدهم انسانی)", "ریاضی ۲ یازدهم", "۱۱۱۲۱۵", 104, 3, 4, "ANALYTICAL", 6),
        OfficialTextbookPageSpec("bk_math_12", "math", 4, "ریاضی و آمار ۳ (دوازدهم انسانی)", "ریاضی ۳ دوازدهم", "۱۱۲۲۱۵", 96, 3, 5, "ANALYTICAL", 6),

        // ۲. علوم و فنون ادبی ۱، ۲ و ۳ (ضریب ۳ کنکور + نهایی)
        OfficialTextbookPageSpec("bk_fonoon_10", "fonoon", 2, "علوم و فنون ادبی ۱ (دهم انسانی)", "فنون ۱ دهم", "۱۱۰۲۱۸", 128, 12, 5, "ANALYTICAL", 8),
        OfficialTextbookPageSpec("bk_fonoon_11", "fonoon", 3, "علوم و فنون ادبی ۲ (یازدهم انسانی)", "فنون ۲ یازدهم", "۱۱۱۲۱۸", 120, 12, 5, "ANALYTICAL", 8),
        OfficialTextbookPageSpec("bk_fonoon_12", "fonoon", 4, "علوم و فنون ادبی ۳ (دوازدهم انسانی)", "فنون ۳ دوازدهم", "۱۱۲۲۱۸", 136, 12, 5, "ANALYTICAL", 8),

        // ۳. عربی، زبان قرآن ۱، ۲ و ۳ (ضریب ۲ کنکور + نهایی)
        OfficialTextbookPageSpec("bk_arabic_10", "arabic", 2, "عربی، زبان قرآن ۱ (دهم انسانی)", "عربی ۱ دهم", "۱۱۰۲۱۱", 120, 8, 4, "ANALYTICAL", 8),
        OfficialTextbookPageSpec("bk_arabic_11", "arabic", 3, "عربی، زبان قرآن ۲ (یازدهم انسانی)", "عربی ۲ یازدهم", "۱۱۱۲۱۱", 116, 7, 4, "ANALYTICAL", 8),
        OfficialTextbookPageSpec("bk_arabic_12", "arabic", 4, "عربی، زبان قرآن ۳ (دوازدهم انسانی)", "عربی ۳ دوازدهم", "۱۱۲۲۱۱", 112, 4, 5, "ANALYTICAL", 8),

        // ۴. فلسفه و منطق (ضریب ۳ کنکور + نهایی فلسفه ۲)
        OfficialTextbookPageSpec("bk_logic_10", "philosophy", 2, "منطق پایه دهم انسانی", "منطق دهم", "۱۱۰۲۲۰", 120, 10, 5, "ANALYTICAL", 7),
        OfficialTextbookPageSpec("bk_phil_11", "philosophy", 3, "فلسفه ۱ (یازدهم انسانی)", "فلسفه ۱ یازدهم", "۱۱۱۲۱۹", 112, 12, 5, "CONCEPTUAL", 7),
        OfficialTextbookPageSpec("bk_phil_12", "philosophy", 4, "فلسفه ۲ (دوازدهم انسانی)", "فلسفه ۲ دوازدهم", "۱۱۲۲۱۹", 104, 11, 5, "CONCEPTUAL", 7),

        // ۵. جامعه‌شناسی ۱، ۲ و ۳ (ضریب ۲ کنکور + نهایی)
        OfficialTextbookPageSpec("bk_soc_10", "sociology", 2, "جامعه‌شناسی ۱ (دهم انسانی)", "جامعه‌شناسی ۱", "۱۱۰۲۲۲", 120, 14, 4, "CONCEPTUAL", 10),
        OfficialTextbookPageSpec("bk_soc_11", "sociology", 3, "جامعه‌شناسی ۲ (یازدهم انسانی)", "جامعه‌شناسی ۲", "۱۱۱۲۲۲", 128, 14, 4, "CONCEPTUAL", 10),
        OfficialTextbookPageSpec("bk_soc_12", "sociology", 4, "جامعه‌شناسی ۳ (دوازدهم انسانی)", "جامعه‌شناسی ۳", "۱۱۲۲۲۲", 116, 10, 5, "CONCEPTUAL", 10),

        // ۶. روان‌شناسی یازدهم (ضریب ۲ کنکور)
        OfficialTextbookPageSpec("bk_psych_11", "psychology", 3, "روان‌شناسی پایه یازدهم انسانی", "روان‌شناسی ۱۱", "۱۱۱۲۲۱", 144, 8, 4, "CONCEPTUAL", 11),

        // ۷. اقتصاد دهم (ضریب ۱ کنکور)
        OfficialTextbookPageSpec("bk_econ_10", "economics", 2, "اقتصاد پایه دهم انسانی", "اقتصاد دهم", "۱۱۰۲۲۱", 144, 5, 3, "CONCEPTUAL", 10),

        // ۸. تاریخ ۱، ۲ و ۳ (ضریب ۱ کنکور + نهایی)
        OfficialTextbookPageSpec("bk_hist_10", "history", 2, "تاریخ ۱ (ایران و جهان باستان — دهم)", "تاریخ ۱ دهم", "۱۱۰۲۱۷", 152, 16, 3, "MEMORIZATION", 11),
        OfficialTextbookPageSpec("bk_hist_11", "history", 3, "تاریخ ۲ (اسلام و ایران — یازدهم)", "تاریخ ۲ یازدهم", "۱۱۱۲۲۰", 144, 16, 3, "MEMORIZATION", 11),
        OfficialTextbookPageSpec("bk_hist_12", "history", 4, "تاریخ ۳ (ایران و جهان معاصر — دوازدهم)", "تاریخ ۳ دوازدهم", "۱۱۲۲۲۰", 168, 12, 4, "MEMORIZATION", 11),

        // ۹. جغرافیا ۱، ۲ و ۳ (ضریب ۱ کنکور + نهایی)
        OfficialTextbookPageSpec("bk_geo_10", "geography", 2, "جغرافیای ایران ۱ (دهم)", "جغرافیا ۱ دهم", "۱۱۰۲۰۹", 136, 10, 3, "MEMORIZATION", 12),
        OfficialTextbookPageSpec("bk_geo_11", "geography", 3, "جغرافیا ۲ ناحیه‌ای (یازدهم انسانی)", "جغرافیا ۲ یازدهم", "۱۱۱۲۱۷", 128, 12, 3, "MEMORIZATION", 12),
        OfficialTextbookPageSpec("bk_geo_12", "geography", 4, "جغرافیا ۳ کاربردی (دوازدهم انسانی)", "جغرافیا ۳ دوازدهم", "۱۱۲۲۱۷", 120, 6, 4, "MEMORIZATION", 12),

        // ۱۰. دین و زندگی ۱، ۲ و ۳ (ضریب بالا در نهایی ۶۰٪ + فرهنگیان)
        OfficialTextbookPageSpec("bk_dini_10", "dini", 2, "دین و زندگی ۱ (دهم انسانی)", "دینی ۱ دهم", "۱۱۰۲۰۱", 144, 12, 4, "MEMORIZATION", 11),
        OfficialTextbookPageSpec("bk_dini_11", "dini", 3, "دین و زندگی ۲ (یازدهم انسانی)", "دینی ۲ یازدهم", "۱۱۱۲۱۴", 152, 14, 4, "MEMORIZATION", 11),
        OfficialTextbookPageSpec("bk_dini_12", "dini", 4, "دین و زندگی ۳ (دوازدهم انسانی — نهایی)", "دینی ۳ دوازدهم", "۱۱۲۲۱۴", 136, 10, 5, "MEMORIZATION", 11),

        // ۱۱. فارسی ۱، ۲، ۳ و نگارش ۳ (بالاترین ضریب در امتحان نهایی ۶۰٪)
        OfficialTextbookPageSpec("bk_farsi_10", "farsi", 2, "فارسی ۱ (پایه دهم)", "فارسی ۱ دهم", "۱۱۰۲۰۳", 152, 18, 3, "MEMORIZATION", 11),
        OfficialTextbookPageSpec("bk_farsi_11", "farsi", 3, "فارسی ۲ (پایه یازدهم — نهایی)", "فارسی ۲ یازدهم", "۱۱۱۲۰۳", 144, 18, 4, "MEMORIZATION", 11),
        OfficialTextbookPageSpec("bk_farsi_12", "farsi", 4, "فارسی ۳ (پایه دوازدهم — نهایی)", "فارسی ۳ دوازدهم", "۱۱۲۲۰۳", 160, 18, 5, "MEMORIZATION", 10),
        OfficialTextbookPageSpec("bk_negaresh_12", "farsi", 4, "نگارش ۳ (پایه دوازدهم — نهایی)", "نگارش ۳ نهایی", "۱۱۲۲۰۴", 112, 8, 4, "CONCEPTUAL", 12),

        // ۱۲. زبان انگلیسی ۱، ۲ و ۳ (امتحان نهایی)
        OfficialTextbookPageSpec("bk_eng_10", "english", 2, "زبان انگلیسی ۱ (Vision 1 — دهم)", "زبان ۱ دهم", "۱۱۰۲۱۲", 112, 4, 3, "CONCEPTUAL", 9),
        OfficialTextbookPageSpec("bk_eng_11", "english", 3, "زبان انگلیسی ۲ (Vision 2 — یازدهم)", "زبان ۲ یازدهم", "۱۱۱۲۱۲", 104, 3, 4, "CONCEPTUAL", 9),
        OfficialTextbookPageSpec("bk_eng_12", "english", 4, "زبان انگلیسی ۳ (Vision 3 — دوازدهم نهایی)", "زبان ۳ دوازدهم", "۱۱۲۲۱۲", 96, 3, 5, "CONCEPTUAL", 9),

        // ۱۳. منابع اختصاصی کنکور فرهنگیان
        OfficialTextbookPageSpec("bk_far_qaraati", "farhangian", 3, "مهارت‌های معلمی استاد قرائتی + تعلیم و تربیت", "مهارت معلمی قرائتی", "FAR-1406", 110, 6, 5, "CONCEPTUAL", 11),
        OfficialTextbookPageSpec("bk_far_intel", "farhangian", 4, "هوش و استعداد معلمی (دفترچه فرهنگیان)", "هوش و استعداد معلمی", "FAR-INT", 180, 8, 5, "ANALYTICAL", 8),

        // ۱۴. سلامت و بهداشت ۱۲ و هویت اجتماعی ۱۲ (امتحان نهایی دوازدهم)
        OfficialTextbookPageSpec("bk_salamat_12", "general_humanities", 4, "سلامت و بهداشت (دوازدهم — نهایی)", "سلامت و بهداشت ۱۲", "۱۱۲۲۰۸", 128, 12, 4, "MEMORIZATION", 14),
        OfficialTextbookPageSpec("bk_hoviyat_12", "general_humanities", 4, "هویت اجتماعی (دوازدهم — نهایی)", "هویت اجتماعی ۱۲", "۱۱۲۲۲۵", 112, 10, 4, "CONCEPTUAL", 14)
    )

    val totalCurriculumPages: Int = books.sumOf { it.totalPages }

    fun getBooksForSubject(subjectId: String): List<OfficialTextbookPageSpec> =
        books.filter { it.subjectId == subjectId }

    fun getTotalPagesForSubject(subjectId: String): Int =
        getBooksForSubject(subjectId).sumOf { it.totalPages }
}

/**
 * Returns the exact official Ministry of Education textbook reference (کتاب، پایه، سال چاپ و فصل/درس)
 * verified for the Konkoor 1406 cohort (دهم چاپ ۱۴۰۳، یازدهم چاپ ۱۴۰۴، دوازدهم چاپ ۱۴۰۵).
 */
fun ZeroLesson.officialTextbookReference(): String = when (id) {
    "fonoon_master_arrayeh_micro_notes" -> "📚 دایرةالمعارف جامع زیبایی‌شناسی و آرایه‌های ادبی علوم و فنون ۱، ۲ و ۳ (با ریزترین نکات کنکوری)"
    "arooz_master_complete_100" -> "📚 دایرةالمعارف جامع عروض و قافیه علوم و فنون ۱، ۲ و ۳ (خط عروضی، ۱۶ وزن، اختیارات شاعری و قافیه)"
    "economics_speed_shortcuts_master" -> "📚 کارگاه راه‌حل‌های ساده‌کننده و ۵ ثانیه‌ای تمام مسائل محاسباتی اقتصاد دهم (کد ۱۱۰۲۲۱)"
    "english_full_persian_mastery" -> "📚 دایرةالمعارف کامل زبان انگلیسی هفتم تا دوازدهم (Vision 1-3) با توضیح ۱۰۰٪ فارسی"
    "arabic_visual_persian_mastery" -> "📚 دایرةالمعارف تصویری عربی هفتم تا دوازدهم انسانی با شکل و فلوچارت به زبان فارسی"
    "persian_internet_konkoor_gems" -> "📚 بانک طلایی نکات، جداول مقایسه‌ای و کلیدواژه‌های کل دروس کنکور انسانی و فرهنگیان"
    // Math & Statistics
    "math_000_bismillah_mastery" -> "📚 مطابق ریاضی اول دبستان تا نهم (مجموعه اعداد N, W, Z, Q, R و قدرمطلق)"
    "math_00_elementary_school" -> "📚 مطابق ریاضی سوم تا ششم دبستان (جدول ضرب، کسرها و ترتیب عملیات)"
    "math_01_signs_fractions" -> "📚 مطابق ریاضی هفتم و هشتم (اعداد صحیح علامت‌دار و عملیات کسرها)"
    "math_02_equations" -> "📚 مطابق فصل ۱ ریاضی و آمار ۱ — پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶)"
    "math_03_radicals_powers" -> "📚 مطابق فصل ۱ ریاضی دهم (چاپ ۱۴۰۳) و فصل ۳ ریاضی دوازدهم انسانی (چاپ ۱۴۰۵)"
    "math_04_functions_domain" -> "📚 مطابق فصل ۲ ریاضی و آمار ۱ — پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶)"
    "math_06_statistics_dispersion" -> "📚 مطابق فصل ۳ ریاضی و آمار ۱ — پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶)"
    "math_09_statistics_percentiles" -> "📚 مطابق فصل ۳ ریاضی و آمار ۱ — پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶)"
    "math_08_logic_propositions" -> "📚 مطابق فصل ۱ ریاضی و آمار ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶)"
    "math_11_grade11_functions_exponential" -> "📚 مطابق فصل ۲ ریاضی و آمار ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶)"
    "math_07_grade12_regression_time_series" -> "📚 مطابق فصل ۳ ریاضی و آمار ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶)"
    "math_07_combinatorics_probability" -> "📚 مطابق فصل ۱ ریاضی و آمار ۳ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "math_10_conditional_probability" -> "📚 مطابق فصل ۱ ریاضی و آمار ۳ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "math_05_sequences_arithmetic" -> "📚 مطابق فصل ۲ و ۳ ریاضی و آمار ۳ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "math_12_konkoor_80_percent_shortcuts" -> "📚 جمع‌بندی ۱۰۰٪ ریاضی و آمار ۱ (چاپ ۱۴۰۳)، ۲ (چاپ ۱۴۰۴) و ۳ (چاپ ۱۴۰۵) ویژه کنکور ۱۴۰۶"

    // Arabic
    "arabic_0000_absolute_zero_7th_to_12th_khodemoni" -> "📚 آموزش از زیرِ صفرِ کلاس هفتم تا دوازدهم به زبان کاملاً خودمونی (حرکات، اسم، فعل، فاعل، مفعول و صیغه‌ها)"
    "arabic_000_bismillah_mastery" -> "📚 مطابق عربی پایه هفتم تا نهم به زبان ساده (ماضی، مضارع، امر و نهی)"
    "arabic_00_sigha_hand_code" -> "📚 مطابق عربی پایه هفتم و هشتم (صرف ۱۴ صیغه با کد ۵ انگشت دست)"
    "arabic_01_word_types_pronouns" -> "📚 مطابق عربی پایه هشتم و نهم (تشخیص اسم، فعل، حرف، ضمایر و اعراب)"
    "arabic_01b_numbers_time_nouns" -> "📚 مطابق درس ۱ و ۲ عربی، زبان قرآن ۱ — پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶)"
    "arabic_02_verbs_abwab" -> "📚 مطابق درس ۳ تا ۸ عربی، زبان قرآن ۱ — پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶)"
    "arabic_02b_derived_nouns_qaleb" -> "📚 مطابق درس ۱ و ۲ عربی، زبان قرآن ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶)"
    "arabic_03b_grade11_shart_naqeseh_vasf" -> "📚 مطابق درس ۳ تا ۷ عربی، زبان قرآن ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶)"
    "arabic_03_grade12_rules" -> "📚 مطابق درس ۱ تا ۳ عربی، زبان قرآن ۳ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "arabic_04_grade12_istisna_hasr_hal" -> "📚 مطابق درس ۴ و ۵ عربی، زبان قرآن ۳ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "arabic_05_konkoor_translation_keys" -> "📚 مطابق کل مباحث ترجمه و تعریب عربی ۱ (چاپ ۱۴۰۳)، ۲ (چاپ ۱۴۰۴) و ۳ (چاپ ۱۴۰۵)"
    "arabic_06_konkoor_100_tables_and_traps" -> "📚 جداول جامع ۱۰۰٪ عربی ۱، ۲ و ۳ اختصاصی انسانی ویژه کنکور ۱۴۰۶"
    "arabic_04_mnemonics_final20" -> "📚 مطابق بارم‌بندی نهایی عربی ۳ دوازدهم انسانی (چاپ ۱۴۰۵) و رمزهای کنکور ۱۴۰۶"

    // English
    "english_000_zero_dictionary_grammar_words" -> "📚 لغت‌نامه گرامری از زیرِ صفر: معنی تک‌تک کلمات Verb (فعل)، Subject (فاعل)، Object (مفعول) و... به زبان کاملاً خودمونی"
    "english_000_bismillah_mastery" -> "📚 مطابق زبان انگلیسی پایه هفتم تا نهم — کتب Prospect 1, 2, 3 به زبان ساده"
    "english_00_seventh_grade_train" -> "📚 مطابق زبان پایه هفتم تا یازدهم (جدول کامل زمان‌های انگلیسی با ساختار و نشانه‌ها)"
    "english_01_sentence_zero" -> "📚 مطابق مبانی جمله‌سازی Prospect و Vision 1 (فاعل Subject، فعل Verb، مفعول Object و ضمایر)"
    "english_01b_nouns_comparatives_adjectives" -> "📚 مطابق درس ۱، ۲ و ۳ کتاب Vision 1 — پایه دهم (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶)"
    "english_01c_gerund_infinitive_conjunctions" -> "📚 مطابق درس ۱، ۲ و ۳ کتاب Vision 2 — پایه یازدهم (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶)"
    "english_02_grade12_grammar" -> "📚 مطابق درس ۱، ۲ و ۳ کتاب Vision 3 — پایه دوازدهم (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "english_04_tag_questions_condition_passive" -> "📚 مطابق سوالات قطعی گرامر امتحان نهایی Vision 3 — پایه دوازدهم (چاپ ۱۴۰۵)"
    "english_03_grade12_reading_cloze_vocab" -> "📚 مطابق واژگان، Reading و Cloze Test کتاب Vision 3 — پایه دوازدهم (چاپ ۱۴۰۵)"
    "english_05_konkoor_100_master_tables" -> "📚 جداول جامع ۱۰۰٪ زبان انگلیسی هفتم تا دوازدهم (با معنی فارسی تمام اصطلاحات گرامری)"
    "english_06_full_vocab_7_to_12_konkoor" -> "📚 بانک جامع لغات خط‌به‌خط هفتم تا دوازدهم (Prospect 1-3 + Vision 1 چاپ ۱۴۰۳، Vision 2 چاپ ۱۴۰۴، Vision 3 چاپ ۱۴۰۵)"

    // Arooz & Ghafieh
    "arooz_00_clapping_zero" -> "📚 مطابق درس ۱ و ۳ علوم و فنون ادبی ۱ — پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶)"
    "arooz_01_syllables_zero" -> "📚 مطابق درس ۳ و ۶ علوم و فنون ادبی ۱ — پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶)"
    "arooz_02_cutting_u_dash" -> "📚 مطابق درس ۶ علوم و فنون ادبی ۱ — پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶)"
    "arooz_04_ghafieh_rules" -> "📚 مطابق درس ۹ و ۱۲ علوم و فنون ادبی ۱ — پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶)"
    "arooz_03_samaei_rhythms" -> "📚 مطابق درس ۳، ۶، ۹ و ۱۲ علوم و فنون ادبی ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶)"
    "arooz_04_mnemonics_mastery" -> "📚 مطابق علوم و فنون ۲ (چاپ ۱۴۰۴) و ۳ (چاپ ۱۴۰۵) — کدهای ۴ رقمی بحرها"
    "arooz_05_all_16_konkoor_meters" -> "📚 مطابق علوم و فنون ۲ (چاپ ۱۴۰۴) و ۳ (چاپ ۱۴۰۵) — جدول کامل ۱۶ وزن کتاب درسی"
    "arooz_03b_poetic_licenses" -> "📚 مطابق درس ۳ و ۶ علوم و فنون ادبی ۳ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "arooz_06_konkoor_100_speed_scansion" -> "📚 جمع‌بندی پیشرفته ۱۰۰٪ عروض و قافیه علوم و فنون ۱ (۱۴۰۳)، ۲ (۱۴۰۴) و ۳ (۱۴۰۵)"

    // Fonoon
    "fonoon_01b_verbal_figures_saj" -> "📚 مطابق درس ۲، ۵، ۸ و ۱۱ علوم و فنون ادبی ۱ — پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶)"
    "fonoon_01_four_pillars" -> "📚 مطابق درس ۲، ۵، ۸ و ۱۱ علوم و فنون ادبی ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶)"
    "fonoon_02_iham_paradox_badie" -> "📚 مطابق درس ۲، ۵ و ۸ علوم و فنون ادبی ۳ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "fonoon_02b_spiritual_figures_talmih" -> "📚 مطابق علوم و فنون ۱ (چاپ ۱۴۰۳) و ۳ (چاپ ۱۴۰۵) — مراعات نظیر، تلمیح، تضمین، اغراق و تضاد"
    "fonoon_04_grade12_lafo_nashr_esloob_hasan" -> "📚 مطابق درس ۵، ۸ و ۱۱ علوم و فنون ادبی ۳ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "fonoon_06_advanced_konkoor_arrayeh_traps" -> "📚 جمع‌بندی فوق‌پیشرفته ۱۰۰٪ آرایه‌های ادبی علوم و فنون ۱، ۲ و ۳ ویژه کنکور ۱۴۰۶"
    "fonoon_03_styles_history" -> "📚 مطابق بخش تاریخ ادبیات و سبک‌شناسی علوم و فنون ۱ (۱۴۰۳)، ۲ (۱۴۰۴) و ۳ (۱۴۰۵)"
    "fonoon_05_styles_history_comprehensive" -> "📚 مطابق درس ۱، ۴، ۷ و ۱۰ علوم و فنون ۱ (۱۴۰۳)، ۲ (۱۴۰۴) و ۳ (۱۴۰۵)"
    "fonoon_07_complete_literary_history_10_11_12" -> "📚 دایرةالمعارف کامل تاریخ ادبیات، قرن‌ها، شاعران، نویسندگان و آثار فنون دهم (۱۴۰۳)، یازدهم (۱۴۰۴) و دوازدهم (۱۴۰۵)"
    "fonoon_04_mnemonics_final20" -> "📚 مطابق بارم‌بندی نهایی علوم و فنون ۳ دوازدهم (چاپ ۱۴۰۵) و رمزهای تاریخ ادبیات"

    // Logic & Philosophy
    "phil_00_khodemoni_logic_10_complete" -> "📚 آموزش کاملاً خودمونی و داستانی کل کتاب منطق — پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶)"
    "phil_01_logic_concepts_five_universals" -> "📚 مطابق درس ۱ تا ۵ کتاب منطق — پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶)"
    "phil_02_logic_propositions_square" -> "📚 مطابق درس ۶ و ۷ کتاب منطق — پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶)"
    "phil_03_logic_syllogisms_fallacies" -> "📚 مطابق درس ۸، ۹ و ۱۰ کتاب منطق — پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶)"
    "phil_04_grade11_history_epistemology" -> "📚 مطابق درس ۱ تا ۱۲ کتاب فلسفه ۱ — پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶)"
    "phil_05_grade12_existence_quiddity" -> "📚 مطابق درس ۱، ۲ و ۳ کتاب فلسفه ۲ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "phil_06_grade12_causality_motion_schools" -> "📚 مطابق درس ۴، ۵ و ۶ کتاب فلسفه ۲ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "phil_07_grade12_mulla_sadra_and_theology" -> "📚 مطابق درس ۷ تا ۱۱ کتاب فلسفه ۲ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "phil_08_konkoor_100_master_tables" -> "📚 جداول جامع ۱۰۰٪ منطق دهم (۱۴۰۳)، فلسفه ۱ یازدهم (۱۴۰۴) و فلسفه ۲ دوازدهم (۱۴۰۵)"
    "phil_09_khodemoni_philosophy_11_12_complete" -> "📚 آموزش کاملاً خودمونی و بدون کلمات پیچیده کل فلسفه یازدهم (چاپ ۱۴۰۴) و دوازدهم (چاپ ۱۴۰۵)"
    "philo_07_mnemonics_final20" -> "📚 مطابق کلیدواژه‌های تستی منطق دهم (۱۴۰۳)، فلسفه ۱ یازدهم (۱۴۰۴) و فلسفه ۲ دوازدهم (۱۴۰۵)"

    // History & Geography
    "hist_00_elementary_to_9th_zero" -> "📚 مطابق مطالعات اجتماعی اول ابتدایی تا نهم (تبدیل سال به قرن، گاه‌شماری و سلسله‌ها)"
    "hist_01_grade10_1403" -> "📚 صفحه ۰ تا آخر کتاب تاریخ ۱ (ایران و جهان باستان) — پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶)"
    "hist_02_grade11_1404" -> "📚 صفحه ۰ تا آخر کتاب تاریخ ۲ (تاریخ اسلام و ایران تا پایان صفویه) — پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶)"
    "hist_03_grade12_1405" -> "📚 صفحه ۰ تا آخر کتاب تاریخ ۳ (ایران و جهان معاصر) — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "hist_04_treaties_kings_konkoor_tables" -> "📚 جداول جامع عهدنامه‌ها، شاهان و مناصب دیوانی تاریخ ۱ (۱۴۰۳)، ۲ (۱۴۰۴) و ۳ (۱۴۰۵) ویژه کنکور ۱۴۰۶"
    "geo_00_zero_maps_coordinates" -> "📚 آموزش تصویری و بدون فرمول مسائل ساعت، نصف‌النهار و مقیاس نقشه در جغرافیای کنکور"
    "geo_01_grade10_1403" -> "📚 صفحه ۰ تا آخر کتاب جغرافیای ایران (فصل ۱ تا ۶ کامل) — پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶)"
    "geo_02_grade11_1404" -> "📚 صفحه ۰ تا آخر کتاب جغرافیا ۲ (ناحیه‌ای جهان) — پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶)"
    "geo_03_grade12_1405" -> "📚 صفحه ۰ تا آخر کتاب جغرافیا ۳ (کاربردی) — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"

    // Sociology, Psychology & Economics
    "soc_000_khodemoni_zero_to_100" -> "📚 فرهنگ‌نامه کاملاً خودمونی جامعه‌شناسی ۱ (چاپ ۱۴۰۳)، ۲ (چاپ ۱۴۰۴) و ۳ (چاپ ۱۴۰۵) — ویژه پایه ضعیف و ۱۰۰ زدن بدون حفظ کردن"
    "soc_00_elementary_to_9th_zero" -> "📚 مطابق مطالعات اجتماعی پایه اول تا نهم (نیاز و خواسته، گروه، نقش و کنش اجتماعی)"
    "soc_01_grade10_1403_complete" -> "📚 صفحه ۰ تا آخر کتاب جامعه‌شناسی ۱ (بخش اول: کنش، فرهنگ، ارزش و هنجار) — پایه دهم انسانی (چاپ ۱۴۰۳)"
    "soc_01b_grade10_identity_mobility_control" -> "📚 صفحه ۰ تا آخر کتاب جامعه‌شناسی ۱ (بخش دوم: هویت، جامعه‌پذیری، تحرک و کج‌روی) — پایه دهم انسانی (چاپ ۱۴۰۳)"
    "soc_02_grade11_1404_complete" -> "📚 صفحه ۰ تا آخر کتاب جامعه‌شناسی ۲ (بخش اول: فرهنگ جهانی و استعمار) — پایه یازدهم انسانی (چاپ ۱۴۰۴)"
    "soc_02b_grade11_west_islam_modernity" -> "📚 صفحه ۰ تا آخر کتاب جامعه‌شناسی ۲ (بخش دوم: رنسانس، روشنگری، اومانیسم، سکولاریسم و بیداری اسلامی) — پایه یازدهم (چاپ ۱۴۰۴)"
    "soc_03_grade12_1405_complete" -> "📚 صفحه ۰ تا آخر کتاب جامعه‌شناسی ۳ (درس ۱ تا ۱۰: رویکرد تبیینی، تفسیری و انتقادی) — پایه دوازدهم انسانی (چاپ ۱۴۰۵)"
    "psych_00_zero_khodemoni" -> "📚 ترجمه کاملاً خودمونی تمام اصطلاحات روان‌شناسی یازدهم (مکاتب، شرطی‌سازی کلاسیک و کنشی، استرس) به زبان کوچه و بازار"
    "psych_01_grade11_1404_complete" -> "📚 صفحه ۰ تا آخر کتاب روان‌شناسی یازدهم (فصل ۱ تا ۸ کامل) — پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶)"
    "psych_02_sensation_memory_forgetting" -> "📚 مطابق فصل ۳ و ۴ روان‌شناسی یازدهم (چاپ ۱۴۰۴) — احساس، توجه، ادراک، حافظه و تداخل پیش‌گستر و پس‌گستر"
    "econ_01_grade10_1403_complete" -> "📚 صفحه ۰ تا آخر کتاب اقتصاد (بخش اول: کسب‌وکار، هزینه فرصت، عرضه و تقاضا) — پایه دهم انسانی (چاپ ۱۴۰۳)"
    "econ_02_math_problems_shortcuts_100" -> "📚 شگردهای ۵ ثانیه‌ای و بدون فرمول برای حل تمام ۱۰ تیپ مسائل ریاضی اقتصاد دهم (چاپ ۱۴۰۳ ویژه ۱۰۰ زدن کنکور ۱۴۰۶)"
    "econ_03_gdp_inflation_unemployment_budget" -> "📚 مطابق فصل ۳ تا ۵ کتاب اقتصاد دهم (چاپ ۱۴۰۳) — پول، بانکداری اسلامی (مضاربه، جعاله...)، تورم، بیکاری و مالیات"

    // Din o Zendegi, Farsi, Farhangian & Remaining Humanities Textbooks
    "dini_01_grade10_1403_complete" -> "📚 صفحه ۰ تا آخر کتاب دین و زندگی ۱ (درس ۱ تا ۱۲ کامل + پیام آیات) — پایه دهم انسانی (چاپ ۱۴۰۳)"
    "dini_02_grade11_1404_complete" -> "📚 صفحه ۰ تا آخر کتاب دین و زندگی ۲ اختصاصی انسانی (درس ۱ تا ۱۴ کامل) — پایه یازدهم انسانی (چاپ ۱۴۰۴)"
    "dini_03_grade12_1405_complete" -> "📚 صفحه ۰ تا آخر کتاب دین و زندگی ۳ اختصاصی انسانی (درس ۱ تا ۱۰: توحید ذاتی/صفاتی/افعالی/عملی و قضا و قدر) — دوازدهم (چاپ ۱۴۰۵)"
    "far_05_dini_farhangian_ensani" -> "📚 مطابق منتخبی از دین و زندگی دهم (چاپ ۱۴۰۳)، یازدهم (چاپ ۱۴۰۴) و دوازدهم انسانی (چاپ ۱۴۰۵)"
    "far_08_dini_complete_10_11_12_1406" -> "📚 بانک جامع پیام آیات و روایات دین و زندگی ۱ (۱۴۰۳)، ۲ (۱۴۰۴) و ۳ (۱۴۰۵) ویژه کنکور و نهایی"
    "far_09_farsi_grammar_1_to_12_1406" -> "📚 صفحه ۰ تا آخر دستور زبان فارسی از اول ابتدایی تا فارسی ۳ دوازدهم (چاپ ۱۴۰۵)"
    "farsi_02_vocab_spelling_3_realms" -> "📚 مطابق فارسی ۱ (۱۴۰۳)، ۲ (۱۴۰۴) و ۳ (۱۴۰۵) — کلیدهای ۱۰۰٪ املا (حروف هم‌آوا)، ساختمان واژه و قلمروها"
    "farsi_03_negaresh_final_exam_20" -> "📚 مطابق کتاب نگارش ۱، ۲ و ۳ (ویژه امتحان نهایی دوازدهم چاپ ۱۴۰۵) — فرمول ۲۰ گرفتن در نگارش"
    "gen_01_salamat_grade12_1405" -> "📚 صفحه ۰ تا آخر کتاب سلامت و بهداشت — پایه دوازدهم (چاپ ۱۴۰۵ ویژه امتحان نهایی)"
    "gen_02_hoviyat_family_grade12_1405" -> "📚 صفحه ۰ تا آخر کتب هویت اجتماعی ۱۲ و مدیریت خانواده و سبک زندگی ۱۲ — پایه دوازدهم (چاپ ۱۴۰۵ ویژه امتحان نهایی)"
    "gen_03_mohit_zist_grade11_1404" -> "📚 صفحه ۰ تا آخر کتاب انسان و محیط زیست — پایه یازدهم (چاپ ۱۴۰۴)"
    "gen_04_savad_resaneh_karafarini_grade10_1403" -> "📚 صفحه ۰ تا آخر کتب تفکر و سواد رسانه‌ای ۱۰ و کارگاه کارآفرینی و تولید ۱۰ — پایه دهم (چاپ ۱۴۰۳)"
    "far_10_remaining_humanities_books_10_11_12" -> "📚 جمع‌بندی سلامت و بهداشت دوازدهم (۱۴۰۵)، مدیریت خانواده و هویت اجتماعی ۱۲، محیط زیست ۱۱، سواد رسانه‌ای و کارآفرینی ۱۰"
    "far_01_roadmap_1406" -> "📚 مطابق دفترچه اختصاصی فرهنگیان ۱۴۰۶ و سند تحول بنیادین آموزش و پرورش (۶ ساحت تربیتی)"
    "far_02_gharaati_talim" -> "📚 صفحه ۰ تا آخر کتاب «مهارت‌های معلمی» استاد محسن قرائتی (فصل ۱، ۲ و ۳) ویژه کنکور ۱۴۰۶"
    "far_03_teacher_intelligence" -> "📚 مطابق سرفصل هوش و استعداد معلمی دفترچه اختصاصی کنکور فرهنگیان ۱۴۰۶"
    "far_06_comprehensive_interview_scenarios" -> "📚 مطابق کانون ارزیابی فرهنگیان ۱۴۰۶ + سناریوهای مصاحبه تخصصی"
    "far_04_interview_humanities" -> "📚 مطابق گزینش عقیدتی-سیاسی و احکام و تاریخ اسلام کنکور فرهنگیان ۱۴۰۶"
    "far_07_konkoor_full_package_humanities_tables" -> "📚 جداول جامع فول‌پکیج کنکور انسانی و فرهنگیان ۱۴۰۶"
    "farhangian_04_mnemonics_final20" -> "📚 مطابق رمزهای طلایی دفترچه فرهنگیان ۱۴۰۶ و ۲۰ امتحان نهایی دروس انسانی"
    "arabic_step01_alphabet_diacritics_nouns" -> "📚 پله ۱ عربی از منفی صفر: جدول کامل حرکات، تنوین، تشخیص اسم و فعل و حرف، مثنی و جمع با اعراب رنگی"
    "arabic_step03_complete_14_sigha_tables" -> "📚 پله ۳ عربی: جدول کامل ۱۴ صیغه ماضی، مضارع، امر و نهی و ضمایر متصل و منفصل با اعراب دقیق"
    "arabic_step06_all_8_abwab_master_table" -> "📚 پله ۶ عربی (پایه دهم): جدول فوق‌منظم ۸ باب ثلاثی مزید و فعل مجهول با اعراب کامل"
    "arabic_step11_mansoobat_estisna_monada_table" -> "📚 پله ۱۱ عربی (پایه دوازدهم): جدول جامع مفعول مطلق، حال، تمییز، استثناء، منادا و لای نفی جنس"
    "english_step01_pronouns_tobe_sentence_table" -> "📚 پله ۱ زبان انگلیسی از منفی صفر: جدول کامل ضمایر، am/is/are/was/were و فرمول جمله‌سازی به فارسی"
    "english_step03_all_tenses_step_by_step_table" -> "📚 پله ۳ زبان انگلیسی: جدول کامل و مقایسه‌ای تمام ۸ زمان انگلیسی از حال ساده تا ماضی بعید"
    "english_step11_passive_conditionals_relative_tags" -> "📚 پله ۱۱ زبان انگلیسی (Vision 3): جدول جامع جملات مجهول، Tag Question، ضمایر موصولی و شرطی نوع ۱ و ۲"
    "soc_master_10_11_12_full_encyclopedia" -> "📚 دایرةالمعارف جامع جامعه‌شناسی ۱، ۲ و ۳ با جدول مقایسه‌ای ۳ رویکرد تبیینی، تفسیری و انتقادی"
    "fonoon_00_zero_to_100_all_24_arrayeh_step_by_step" -> "📚 پله ۱ علوم و فنون از منفی صفر: آموزش پله‌به‌پله تمام ۲۴ آرایه ادبی از ساده‌ترین تا پیشرفته‌ترین"
    "far_03a_verbal_logical_math_intelligence_full" -> "📚 دایرةالمعارف جامع هوش و استعداد معلمی فرهنگیان (کلامی، منطقی، تحلیلی، ریاضی و فضایی)"

    // 46 Newly Added Official Ministry of Education (chap.sch.ir) Complete Chapter Lessons
    "math_01b_powers_radicals_identities" -> "📚 مطابق ریاضی پایه هشتم و نهم و فصل ۱ ریاضی دهم انسانی (توان، رادیکال، اتحادها و تجزیه)"
    "math_02b_sets_venn_intervals" -> "📚 مطابق فصل ۱ ریاضی نهم و پیش‌نیاز ریاضی دهم انسانی (مجموعه‌ها، نمودار ون و بازه‌ها)"
    "math_03_functions" -> "📚 مطابق فصل ۲ ریاضی و آمار ۱ — پایه دهم انسانی (چاپ ۱۴۰۳، کد ۱۱۰۲۱۵: مفهوم تابع، دامنه و برد)"
    "math_05c_grade11_functions_indices" -> "📚 مطابق فصل ۲ و ۳ ریاضی و آمار ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۱۵: توابع پلکانی، نمایی و شاخص‌های آماری)"
    "arabic_02_feal_bab_majhool" -> "📚 مطابق درس ۳ تا ۸ عربی، زبان قرآن ۱ — پایه دهم انسانی (چاپ ۱۴۰۳، کد ۱۱۰۲۱۱: ۸ باب مزید و فعل مجهول)"
    "arabic_11_ch1_tafzeel_makan_zaman" -> "📚 مطابق درس ۱ و ۲ عربی، زبان قرآن ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۱۱: اسم تفضیل، مکان، زمان و خطاهای ترجمه)"
    "arabic_11_ch2_shart_and_naqeseh" -> "📚 مطابق درس ۳ و ۴ عربی، زبان قرآن ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۱۱: اسلوب شرط و افعال ناقصه)"
    "arabic_11_ch3_moqarabeh_vasfiyeh_huruf" -> "📚 مطابق درس ۵، ۶ و ۷ عربی، زبان قرآن ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۱۱: افعال مقاربه، جمله وصفیه و معانی حروف)"
    "english_10_vision1_lesson1_saving_nature" -> "📚 مطابق درس ۱ و ۲ کتاب Vision 1 — پایه دهم (چاپ ۱۴۰۳، کد ۱۱۰۲۱۲: Saving Nature, Future Will / Be going to)"
    "english_10_vision1_lesson2_wonders_creation" -> "📚 مطابق درس ۲ و ۳ کتاب Vision 1 — پایه دهم (چاپ ۱۴۰۳، کد ۱۱۰۲۱۲: Wonders of Creation, Comparatives & Superlatives)"
    "english_10_vision1_lesson3_value_knowledge" -> "📚 مطابق درس ۳ و ۴ کتاب Vision 1 — پایه دهم (چاپ ۱۴۰۳، کد ۱۱۰۲۱۲: Value of Knowledge, Past Progressive, Reflexive & Modals)"
    "english_11_vision2_lesson1_healthy_lifestyle" -> "📚 مطابق درس ۱ کتاب Vision 2 — پایه یازدهم (چاپ ۱۴۰۴، کد ۱۱۱۲۱۲: Gifts of Youth & Healthy Lifestyle, Countable/Uncountable & Present Perfect)"
    "english_11_vision2_lesson2_gerund_infinitive" -> "📚 مطابق درس ۲ کتاب Vision 2 — پایه یازدهم (چاپ ۱۴۰۴، کد ۱۱۱۲۱۲: Gerunds, Infinitives & Present Perfect For/Since)"
    "english_11_vision2_lesson3_culture_and_art" -> "📚 مطابق درس ۳ کتاب Vision 2 — پایه یازدهم (چاپ ۱۴۰۴، کد ۱۱۱۲۱۲: Art & Culture, Conditional Type 1 & Phrasal Verbs)"
    "arooz_00_bahr_barcode" -> "📚 مطابق علوم و فنون ادبی ۲ و ۳ (چاپ ۱۴۰۴ و ۱۴۰۵) — جدول بارکد ۴ رقمی بحرها و تشخیص فوری اوزان"
    "arooz_10_ch2_ghafieh_tabsareha" -> "📚 مطابق درس ۹ و ۱۲ علوم و فنون ادبی ۱ — پایه دهم انسانی (چاپ ۱۴۰۳، کد ۱۱۰۲۱۸: قواعد، حروف و تبصره‌های قافیه)"
    "arooz_11_ch2_nahamsan_meters" -> "📚 مطابق درس ۶، ۹ و ۱۲ علوم و فنون ادبی ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۱۸: اوزان ناهمسان و دولختی)"
    "fonoon_01_bayani_figures" -> "📚 مطابق درس ۲، ۵، ۸ و ۱۱ علوم و فنون ادبی ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۱۸: تشبیه، استعاره، مجاز و کنایه)"
    "philo_03_logic_syllogism_conditional" -> "📚 مطابق درس ۸، ۹ و ۱۰ منطق — پایه دهم انسانی (چاپ ۱۴۰۳، کد ۱۱۰۲۲۰: قیاس اقترانی، قیاس استثنایی و مغالطات)"
    "logic_10_lesson1_2_concepts_terms" -> "📚 مطابق درس ۱ و ۲ منطق — پایه دهم انسانی (چاپ ۱۴۰۳، کد ۱۱۰۲۲۰: تفکر، تصور و تصدیق، دلالت و اقسام الفاظ)"
    "logic_10_lesson3_4_relations_five_universals" -> "📚 مطابق درس ۳ و ۴ منطق — پایه دهم انسانی (چاپ ۱۴۰۳، کد ۱۱۰۲۲۰: مفاهیم جزئی و کلی، نسب اربع و کلیات خمس)"
    "logic_10_lesson5_definitions" -> "📚 مطابق درس ۵ منطق — پایه دهم انسانی (چاپ ۱۴۰۳، کد ۱۱۰۲۲۰: تعریف، حد و رسم، شروط تعریف و تقسیم منطقی)"
    "philo_04_grade11_history_epistemology" -> "📚 مطابق درس ۱ تا ۱۲ فلسفه ۱ — پایه یازدهم انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۱۹: تاریخ فلسفه یونان و اسلامی و معرفت‌شناسی)"
    "soc_10_ch1_human_social_action" -> "📚 مطابق درس ۱ تا ۴ جامعه‌شناسی ۱ — پایه دهم انسانی (چاپ ۱۴۰۳، کد ۱۱۰۲۲۲: کنش انسانی، کنش اجتماعی و پیامدهای آن)"
    "soc_10_ch2_culture_layers_values" -> "📚 مطابق درس ۵ تا ۹ جامعه‌شناسی ۱ — پایه دهم انسانی (چاپ ۱۴۰۳، کد ۱۱۰۲۲۲: جامعه، فرهنگ، لایه‌های فرهنگ، ارزش و هنجار)"
    "soc_11_ch1_cultural_world_globalization" -> "📚 مطابق درس ۱ تا ۷ جامعه‌شناسی ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۲۲: جهان فرهنگی، هویت جمعی و تحولات فرهنگی)"
    "soc_12_ch1_three_approaches_social_sciences" -> "📚 مطابق درس ۱ تا ۵ جامعه‌شناسی ۳ — پایه دوازدهم انسانی (چاپ ۱۴۰۵، کد ۱۱۲۲۲۲: رویکردهای تبیینی، تفسیری و انتقادی)"
    "geo_10_ch1_location_topography_climate_rivers" -> "📚 مطابق درس ۱ تا ۵ جغرافیای ایران — پایه دهم (چاپ ۱۴۰۳، کد ۱۱۰۲۰۹: موقعیت، ناهمواری‌ها، آب‌وهوا و منابع آب ایران)"
    "geo_10_ch3_economy_transport_borders" -> "📚 مطابق درس ۸ تا ۱۰ جغرافیای ایران — پایه دهم (چاپ ۱۴۰۳، کد ۱۱۰۲۰۹: اقتصاد، حمل‌ونقل، استان‌ها و مرزهای سیاسی ایران)"
    "geo_11_ch1_regions_biomes_culture" -> "📚 مطابق درس ۱ تا ۵ جغرافیا ۲ (ناحیه‌ای) — پایه یازدهم انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۱۷: مفهوم ناحیه، زیست‌بوم‌ها و نواحی فرهنگی)"
    "geo_11_ch3_case_studies_sw_asia_europe" -> "📚 مطابق درس ۸ تا ۱۰ جغرافیا ۲ (ناحیه‌ای) — پایه یازدهم انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۱۷: جنوب غربی آسیا، اروپا و ژئوپلیتیک)"
    "geo_12_ch1_applied_geography_hazards" -> "📚 مطابق درس ۱ تا ۴ جغرافیا ۳ (کاربردی) — پایه دوازدهم انسانی (چاپ ۱۴۰۵، کد ۱۱۲۲۱۷: شهر و روستا، مخاطرات طبیعی و مدیریت بحران)"
    "dini_10_ch1_purpose_creation_theology" -> "📚 مطابق درس ۱ تا ۴ دین و زندگی ۱ — پایه دهم انسانی (چاپ ۱۴۰۳، کد ۱۱۰۲۰۱: هدف زندگی، سرمایه‌های انسان و توحید)"
    "dini_10_ch3_friendship_ethics_society" -> "📚 مطابق درس ۷ تا ۱۲ دین و زندگی ۱ — پایه دهم انسانی (چاپ ۱۴۰۳، کد ۱۱۰۲۰۱: واقعه بزرگ قیامت، فرشتگان، دوستی و عفاف)"
    "dini_11_ch1_divine_guidance_quran_prophet" -> "📚 مطابق درس ۱ تا ۵ دین و زندگی ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۱۴: هدایت الهی، اعجاز قرآن و ختم نبوت)"
    "dini_11_ch3_imams_life_ghaybat_velayat" -> "📚 مطابق درس ۹ تا ۱۴ دین و زندگی ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۱۴: سیره ائمه ع، عصر غیبت، ولایت فقیه و انتظار)"
    "farsi_10_ch2_literary_intellectual_realms" -> "📚 مطابق درس ۱ تا ۱۸ فارسی ۱ — پایه دهم (چاپ ۱۴۰۳، کد ۱۱۰۲۰۳: قلمرو ادبی، فکری، املا و تاریخ ادبیات)"
    "farsi_12_ch1_syntax_noun_phrase_realms" -> "📚 مطابق درس ۱ تا ۱۸ فارسی ۳ — پایه دوازدهم (چاپ ۱۴۰۵، کد ۱۱۲۲۰۳: قلمرو زبانی، گروه اسمی، وابسته‌ها و شمارش واژه)"
    "farsi_12_ch2_final_exam_vocab_spelling_authors" -> "📚 مطابق درس ۱ تا ۱۸ فارسی ۳ — پایه دوازدهم (چاپ ۱۴۰۵، کد ۱۱۲۲۰۳: قلمرو ادبی و فکری، هم‌آواها و تاریخ ادبیات نهایی)"
    "negaresh_10_ch2_proverb_parable_writing" -> "📚 مطابق درس ۳ تا ۶ نگارش ۱ — پایه دهم (چاپ ۱۴۰۳، کد ۱۱۰۲۰۴: مثل‌نویسی، نوشتن با فهرست، سنجش و مقایسه و حکایت‌نگاری)"
    "hoviyat_04_iranian_islamic_identity_globalization" -> "📚 مطابق فصل ۵ و ۶ هویت اجتماعی — پایه دوازدهم (چاپ ۱۴۰۵، کد ۱۱۲۲۲۵: هویت ایرانی-اسلامی، انقلاب اسلامی و جهانی شدن)"
    "salamat_01_health_dimensions_nutrition_bmi" -> "📚 مطابق فصل ۱ تا ۳ سلامت و بهداشت — پایه دوازدهم (چاپ ۱۴۰۵، کد ۱۱۲۲۰۸: ابعاد سلامت، تغذیه سالم، BMI و سطوح پیشگیری)"
    "resaneh_10_ch2_media_diet_ethics_entrepreneurship" -> "📚 مطابق تفکر و سواد رسانه‌ای دهم (کد ۱۱۰۲۱۶) و کارگاه کارآفرینی و تولید دهم (چاپ ۱۴۰۳: رژیم مصرف رسانه‌ای و بوم کسب‌وکار)"
    "mohit_11_ch2_biodiversity_energy_pollution" -> "📚 مطابق فصل ۴ تا ۷ انسان و محیط زیست — پایه یازدهم (چاپ ۱۴۰۴، کد ۱۱۱۲۱۶: پسماند، تنوع زیستی، انرژی پاک و گردشگری پایدار)"
    "family_12_management_lifestyle_complete" -> "📚 مطابق فصل ۱ تا ۶ مدیریت خانواده و سبک زندگی — پایه دوازدهم (چاپ ۱۴۰۵، کد ۱۱۲۲۰۹: انتخاب همسر، ارتباط همسران و اقتصاد خانواده)"

    else -> "📚 مطابق سرفصل رسمی کتب درسی رشته علوم انسانی (دهم ۱۴۰۳، یازدهم ۱۴۰۴، دوازدهم ۱۴۰۵) ویژه کنکور ۱۴۰۶"
}

/**
 * Enforces strict prerequisite step-by-step ordering within every subject so that
 * a student starting at "below zero" (-0) learns Lesson 1 before Lesson 2, Lesson 2 before Lesson 3, etc.
 */
fun ZeroLesson.prerequisiteStepOrder(): Int = when (id) {
    // 1. ARABIC: Strict step-by-step order from alphabet/diacritics -> pronouns -> 14 sighas -> Grade 10 -> Grade 11 -> Grade 12 -> Konkoor Mastery
    "arabic_step01_alphabet_diacritics_nouns" -> 1
    "arabic_0000_absolute_zero_7th_to_12th_khodemoni" -> 2
    "arabic_01_word_types_pronouns" -> 3
    "arabic_step03_complete_14_sigha_tables" -> 4
    "arabic_00_sigha_hand_code" -> 5
    "arabic_000_bismillah_mastery" -> 6
    "arabic_01b_numbers_time_nouns" -> 7
    "arabic_step06_all_8_abwab_master_table" -> 8
    "arabic_02_verbs_abwab" -> 9
    "arabic_02_feal_bab_majhool" -> 10
    "arabic_02b_derived_nouns_qaleb" -> 11
    "arabic_11_ch1_tafzeel_makan_zaman" -> 12
    "arabic_11_ch2_shart_and_naqeseh" -> 13
    "arabic_11_ch3_moqarabeh_vasfiyeh_huruf" -> 14
    "arabic_03b_grade11_shart_naqeseh_vasf" -> 15
    "arabic_03_grade12_rules" -> 16
    "arabic_04_grade12_istisna_hasr_hal" -> 17
    "arabic_step11_mansoobat_estisna_monada_table" -> 18
    "arabic_visual_persian_mastery" -> 19
    "arabic_05_konkoor_translation_keys" -> 20
    "arabic_06_konkoor_100_tables_and_traps" -> 21
    "arabic_04_mnemonics_final20" -> 22

    // 2. ENGLISH: Strict step-by-step order from dictionary of terms -> pronouns & To Be -> sentence structure -> all tenses -> Grade 10 -> Grade 11 -> Grade 12 -> Vocabulary
    "english_000_zero_dictionary_grammar_words" -> 1
    "english_step01_pronouns_tobe_sentence_table" -> 2
    "english_01_sentence_zero" -> 3
    "english_step03_all_tenses_step_by_step_table" -> 4
    "english_00_seventh_grade_train" -> 5
    "english_000_bismillah_mastery" -> 6
    "english_01b_nouns_comparatives_adjectives" -> 7
    "english_10_vision1_lesson1_saving_nature" -> 8
    "english_10_vision1_lesson2_wonders_creation" -> 9
    "english_10_vision1_lesson3_value_knowledge" -> 10
    "english_01c_gerund_infinitive_conjunctions" -> 11
    "english_11_vision2_lesson1_healthy_lifestyle" -> 12
    "english_11_vision2_lesson2_gerund_infinitive" -> 13
    "english_11_vision2_lesson3_culture_and_art" -> 14
    "english_02_grade12_grammar" -> 15
    "english_04_tag_questions_condition_passive" -> 16
    "english_step11_passive_conditionals_relative_tags" -> 17
    "english_full_persian_mastery" -> 18
    "english_03_grade12_reading_cloze_vocab" -> 19
    "english_05_konkoor_100_master_tables" -> 20
    "english_06_full_vocab_7_to_12_konkoor" -> 21
    "english_full_nahaee_konkoor" -> 22

    // 3. MATH: Strict sequential pedagogical order from 1 to 17 matching official textbooks
    "math_00_elementary_school" -> 1
    "math_01_signs_fractions" -> 2
    "math_000_bismillah_mastery" -> 3
    "math_01b_powers_radicals_identities" -> 4
    "math_02b_sets_venn_intervals" -> 5
    "math_02_equations" -> 6
    "math_03_radicals_powers" -> 7
    "math_03_functions" -> 8
    "math_04_functions_domain" -> 9
    "math_06_statistics_dispersion" -> 10
    "math_09_statistics_percentiles" -> 11
    "math_10_ch4_data_display" -> 12
    "math_08_logic_propositions" -> 13
    "math_11_grade11_functions_exponential" -> 14
    "math_05c_grade11_functions_indices" -> 15
    "math_07_grade12_regression_time_series" -> 16
    "math_07_combinatorics_probability" -> 17
    "math_10_conditional_probability" -> 18
    "math_05_sequences_arithmetic" -> 19
    "math_12_konkoor_80_percent_shortcuts" -> 20

    // 4. FONOON: Step-by-step from 24 literary devices zero-to-100 -> Grade 10 -> Grade 11 -> Grade 12 -> Micro-notes encyclopedia
    "fonoon_00_zero_to_100_all_24_arrayeh_step_by_step" -> 1
    "fonoon_10_ch1_history_khorasani" -> 2
    "fonoon_10_ch2_badi_tarsee_movazeneh" -> 3
    "fonoon_10_ch3_tashbih_majaz_10" -> 4
    "fonoon_01b_verbal_figures_saj" -> 5
    "fonoon_11_ch1_history_eraqi" -> 6
    "fonoon_11_ch2_tashbih_types" -> 7
    "fonoon_11_ch3_estearah_majaz_kenayeh" -> 8
    "fonoon_01_four_pillars" -> 9
    "fonoon_01_bayani_figures" -> 10
    "fonoon_12_ch1_history_hindi_bazgasht" -> 11
    "fonoon_02_iham_paradox_badie" -> 12
    "fonoon_02b_spiritual_figures_talmih" -> 13
    "fonoon_04_grade12_lafo_nashr_esloob_hasan" -> 14
    "fonoon_03_styles_history" -> 15
    "fonoon_05_styles_history_comprehensive" -> 16
    "fonoon_07_complete_literary_history_10_11_12" -> 17
    "fonoon_06_advanced_konkoor_arrayeh_traps" -> 18
    "fonoon_04_mnemonics_final20" -> 19
    "fonoon_master_arrayeh_micro_notes" -> 20

    // 5. AROOZ: Step-by-step from clapping syllables -> U and - -> Ghafieh -> Grade 11 -> Grade 12 -> Complete Encyclopedia
    "arooz_00_clapping_zero" -> 1
    "arooz_01_syllables_zero" -> 2
    "arooz_02_cutting_u_dash" -> 3
    "arooz_10_ch1_syllables_and_script" -> 4
    "arooz_04_ghafieh_rules" -> 5
    "arooz_10_ch2_ghafieh_tabsareha" -> 6
    "arooz_00_bahr_barcode" -> 7
    "arooz_03_samaei_rhythms" -> 8
    "arooz_11_ch2_nahamsan_meters" -> 9
    "arooz_04_mnemonics_mastery" -> 10
    "arooz_03b_poetic_licenses" -> 11
    "arooz_05_all_16_konkoor_meters" -> 12
    "arooz_06_konkoor_100_speed_scansion" -> 13
    "arooz_master_complete_100" -> 14

    // 6. LOGIC (منطق دهم): Lesson 1..10 in textbook order
    "phil_00_khodemoni_logic_10_complete" -> 1
    "logic_10_lesson1_2_concepts_terms" -> 2
    "logic_10_lesson3_4_relations_five_universals" -> 3
    "logic_10_lesson5_definitions" -> 4
    "phil_01_logic_concepts_five_universals" -> 5
    "phil_02_logic_propositions_square" -> 6
    "phil_03_logic_syllogisms_fallacies" -> 7
    "philo_03_logic_syllogism_conditional" -> 8
    "logic_phil_complete_mastery" -> 9

    // 7. PHILOSOPHY (فلسفه ۱ یازدهم و فلسفه ۲ دوازدهم): Lesson 1..12 Grade 11 -> Lesson 1..11 Grade 12 -> Master Tables
    "phil_11_ch1_what_is_philosophy_greeks" -> 10
    "phil_11_ch2_epistemology_knowledge" -> 11
    "phil_11_ch3_islamic_philosophy_ethics" -> 12
    "phil_04_grade11_history_epistemology" -> 13
    "philo_04_grade11_history_epistemology" -> 14
    "phil_09_khodemoni_philosophy_11_12_complete" -> 15
    "phil_05_grade12_existence_quiddity" -> 16
    "phil_06_grade12_causality_motion_schools" -> 17
    "phil_07_grade12_mulla_sadra_and_theology" -> 18
    "phil_08_konkoor_100_master_tables" -> 19
    "philo_07_mnemonics_final20" -> 20

    // 8. SOCIOLOGY: Step-by-step from zero dictionary -> elementary -> Grade 10 -> Grade 11 -> Grade 12 -> Full Encyclopedia
    "soc_000_khodemoni_zero_to_100" -> 1
    "soc_00_elementary_to_9th_zero" -> 2
    "soc_10_ch1_human_social_action" -> 3
    "soc_10_ch2_culture_layers_values" -> 4
    "soc_01_grade10_1403_complete" -> 5
    "soc_01b_grade10_identity_mobility_control" -> 6
    "soc_11_ch1_cultural_world_globalization" -> 7
    "soc_02_grade11_1404_complete" -> 8
    "soc_02b_grade11_west_islam_modernity" -> 9
    "soc_12_ch1_three_approaches_social_sciences" -> 10
    "soc_03_grade12_1405_complete" -> 11
    "soc_12_ch2_social_order_family_policy" -> 12
    "soc_master_10_11_12_full_encyclopedia" -> 13

    // 9. PSYCHOLOGY (روان‌شناسی یازدهم): Zero -> Ch 1&2 -> Ch 3&4 -> Ch 5&6 -> Ch 7&8 -> Complete
    "psych_00_zero_khodemoni" -> 1
    "psych_11_ch1_schools_and_development" -> 2
    "psych_02_sensation_memory_forgetting" -> 3
    "psych_03_perception_attention_gestalt" -> 4
    "psych_04_memory_forgetting_strategies" -> 5
    "psych_11_ch3_thinking_problem_solving" -> 6
    "psych_11_ch4_stress_mental_health" -> 7
    "psych_01_grade11_1404_complete" -> 8

    // 10. ECONOMICS: Step-by-step
    "econ_02_math_problems_shortcuts_100" -> 1
    "econ_full_math_mastery" -> 2
    "economics_speed_shortcuts_master" -> 3
    "econ_01_grade10_1403_complete" -> 4
    "econ_04_market_equilibrium_curves" -> 5
    "econ_10_ch2_market_supply_demand" -> 6
    "econ_05_tax_gini_distribution" -> 7
    "econ_03_gdp_inflation_unemployment_budget" -> 8
    "econ_10_ch4_trade_exchange_resilience" -> 9

    // 11. HISTORY: Elementary -> Grade 10 -> Grade 11 -> Grade 12 -> Treaties & Tables
    "hist_00_elementary_to_9th_zero" -> 1
    "hist_10_ch1_ancient_world_mesopotamia_egypt" -> 2
    "hist_10_ch2_ancient_iran_medes_achaemenids_parthians_sasanians" -> 3
    "hist_01_grade10_1403" -> 4
    "hist_11_ch1_islam_prophet_caliphates" -> 5
    "hist_11_ch2_iran_islamic_dynasties_tahirid_to_timurid" -> 6
    "hist_02_grade11_1404" -> 7
    "hist_12_ch1_afshar_zand_qajar_constitution" -> 8
    "hist_12_ch2_pahlavi_oil_nationalization_revolution" -> 9
    "hist_03_grade12_1405" -> 10
    "hist_05_safavid_constitutional_oil" -> 11
    "hist_04_treaties_kings_konkoor_tables" -> 12

    // 12. GEOGRAPHY: Zero Maps/Time -> Grade 10 -> Grade 11 -> Grade 12
    "geo_00_zero_maps_coordinates" -> 1
    "geo_10_ch1_location_topography_climate_rivers" -> 2
    "geo_10_ch2_iran_population_settlements_economy" -> 3
    "geo_10_ch3_economy_transport_borders" -> 4
    "geo_01_grade10_1403" -> 5
    "geo_11_ch1_regions_biomes_culture" -> 6
    "geo_11_ch2_economic_political_regions_seas" -> 7
    "geo_11_ch3_case_studies_sw_asia_europe" -> 8
    "geo_02_grade11_1404" -> 9
    "geo_12_ch1_applied_geography_hazards" -> 10
    "geo_12_ch2_climate_spatial_planning_gis" -> 11
    "geo_03_grade12_1405" -> 12
    "geo_04_iran_climate_rivers_gis" -> 13

    // 13. DIN O ZENDEGI: Grade 10 -> Grade 11 -> Grade 12 -> Ayat Bank & Farhangian
    "dini_10_ch1_purpose_creation_theology" -> 1
    "dini_10_ch2_death_barzakh_hereafter" -> 2
    "dini_10_ch3_friendship_ethics_society" -> 3
    "dini_01_grade10_1403_complete" -> 4
    "dini_11_ch1_divine_guidance_quran_prophet" -> 5
    "dini_11_ch2_imamate_ghadir_velayat" -> 6
    "dini_11_ch3_imams_life_ghaybat_velayat" -> 7
    "dini_02_grade11_1404_complete" -> 8
    "dini_01_tawheed_degrees" -> 9
    "dini_03_grade12_1405_complete" -> 10
    "dini_04_divine_laws_sunan_barzakh" -> 11
    "far_05_dini_farhangian_ensani" -> 12
    "far_08_dini_complete_10_11_12_1406" -> 13

    // 14. FARSI: Grammar 1..12 -> Grade 10 -> Grade 11 -> Grade 12 -> Comprehensive Vocab/Spelling/Realms
    "far_09_farsi_grammar_1_to_12_1406" -> 1
    "farsi_01_syntax_roles_groups" -> 2
    "farsi_10_ch1_grammar_vocab_realms" -> 3
    "farsi_10_ch2_literary_intellectual_realms" -> 4
    "farsi_02_word_morphology" -> 5
    "farsi_11_ch1_grammar_vocab_realms" -> 6
    "farsi_02_vocab_spelling_3_realms" -> 7
    "farsi_12_ch1_syntax_noun_phrase_realms" -> 8
    "farsi_12_ch2_final_exam_vocab_spelling_authors" -> 9
    "farsi_04_advanced_syntax_pronoun_shift" -> 10

    // 15. NEGARESH: Grade 10 & 11 -> Grade 12 Final Exam 20
    "negaresh_01_grade10_objective_subjective" -> 1
    "negaresh_10_ch2_proverb_parable_writing" -> 2
    "negaresh_master_10_11_12_complete" -> 3
    "negaresh_03_grade11_report_dialogue_recreate" -> 4
    "negaresh_02_grade12_final_20_templates" -> 5
    "farsi_03_negaresh_final_exam_20" -> 6

    // 16. FARHANGIAN: Step-by-step
    "far_01_roadmap_1406" -> 1
    "far_02_gharaati_talim" -> 2
    "far_08_qaraati_teacher_methods_complete" -> 3
    "far_03a_verbal_logical_math_intelligence_full" -> 4
    "far_03_teacher_intelligence" -> 5
    "far_09_teacher_aptitude_reasoning" -> 6
    "far_04_interview_humanities" -> 7
    "far_06_comprehensive_interview_scenarios" -> 8
    "far_07_konkoor_full_package_humanities_tables" -> 9
    "farhangian_04_mnemonics_final20" -> 10
    "persian_internet_konkoor_gems" -> 11

    // 17. SOCIAL IDENTITY 12:
    "hoviyat_01_action_phenomena" -> 1
    "hoviyat_02_society_culture" -> 2
    "hoviyat_03_reproduction_changes" -> 3
    "hoviyat_04_iranian_islamic_identity_globalization" -> 4
    "gen_02_hoviyat_family_grade12_1405" -> 5
    "hoviyat_master_grade12_final20" -> 6

    // 18. HEALTH & HYGIENE 12:
    "salamat_01_health_dimensions_nutrition_bmi" -> 1
    "gen_01_salamat_grade12_1405" -> 2
    "salamat_02_diseases_communicable_non" -> 3
    "salamat_03_mental_health_first_aid" -> 4
    "salamat_master_grade12_final20" -> 5

    // 19. MEDIA LITERACY 10, ENVIRONMENT 11, FAMILY 12:
    "resaneh_01_persuasion_techniques" -> 1
    "resaneh_10_ch2_media_diet_ethics_entrepreneurship" -> 2
    "gen_04_savad_resaneh_karafarini_grade10_1403" -> 3
    "gen_03_mohit_zist_grade11_1404" -> 4
    "mohit_11_ch2_biodiversity_energy_pollution" -> 5
    "family_12_management_lifestyle_complete" -> 6
    "far_10_remaining_humanities_books_10_11_12" -> 7

    // 20. STUDY METHODS:
    "study_01_feynman_active_recall_leitner" -> 1
    "study_04_feynman_technique_deep_mastery" -> 2
    "study_02_cornell_mindmap_speed_reading" -> 3
    "study_03_konkoor_test_strategy_final20" -> 4

    else -> 50 + orderIndex
}

data class LessonPrerequisiteLink(
    val prerequisiteLessonId: String,
    val prerequisiteTitle: String,
    val prerequisiteBadge: String,
    val note: String
)

/**
 * مشخص می‌کند هر مبحث پیش‌نیاز (یا هر درسنامه) دقیقاً مربوط به کدام پایه تحصیلی و کدام درس/کتاب درسی است
 * و پیش‌نیازِ کدام مباحث در دهم، یازدهم و دوازدهم محسوب می‌شود.
 */
fun ZeroLesson.prerequisiteGradeAndCourseInfo(): String = when (id) {
    // 1. ریاضی و آمار
    "math_000_bismillah_mastery" -> "پیش‌نیاز پایه ریاضی (دبستان تا نهم)"
    "math_00_elementary_school" -> "پیش‌نیاز پایه ریاضی (جدول ضرب و کسرها)"
    "math_01_signs_fractions" -> "پیش‌نیاز پایه ریاضی (علامت‌ها و کسرها)"
    "math_01b_powers_radicals_identities" -> "پیش‌نیاز پایه ریاضی (توان، رادیکال و اتحاد)"
    "math_02b_sets_venn_intervals" -> "پیش‌نیاز پایه ریاضی (مجموعه‌ها و نمودار ون)"

    // 2. عربی، زبان قرآن
    "arabic_step01_alphabet_diacritics_nouns" -> "پیش‌نیاز پایه عربی (اسم، فعل و حرکات)"
    "arabic_0000_absolute_zero_7th_to_12th_khodemoni" -> "پیش‌نیاز پایه عربی (قواعد و ترجمه)"
    "arabic_01_word_types_pronouns" -> "پیش‌نیاز پایه عربی (ضمایر و اعراب)"
    "arabic_step03_complete_14_sigha_tables" -> "پیش‌نیاز پایه عربی (صرف ۱۴ صیغه)"
    "arabic_00_sigha_hand_code" -> "پیش‌نیاز پایه عربی (تشخیص صیغه)"
    "arabic_00_seventh_grade_sigha" -> "پیش‌نیاز پایه عربی (فعل ماضی و مضارع)"
    "arabic_000_bismillah_mastery" -> "پیش‌نیاز پایه عربی (متوسطه اول)"

    // 3. زبان انگلیسی
    "english_000_zero_dictionary_grammar_words" -> "پیش‌نیاز پایه زبان (اصطلاحات گرامری)"
    "english_step01_pronouns_tobe_sentence_table" -> "پیش‌نیاز پایه زبان (ضمایر و To Be)"
    "english_01_sentence_zero" -> "پیش‌نیاز پایه زبان (اصول جمله‌سازی)"
    "english_step03_all_tenses_step_by_step_table" -> "پیش‌نیاز پایه زبان (۸ زمان اصلی)"
    "english_00_seventh_grade_train" -> "پیش‌نیاز پایه زبان (Prospect 1-3)"
    "english_00_seventh_grade_abc" -> "پیش‌نیاز پایه زبان (حروف و کلمات)"
    "english_000_bismillah_mastery" -> "پیش‌نیاز پایه زبان (متوسطه اول)"

    // 4. علوم و فنون ادبی و عروض
    "arooz_00_clapping_zero" -> "پیش‌نیاز عروض (تقطیع هجایی)"
    "arooz_01_syllables_zero" -> "پیش‌نیاز عروض (انواع هجا)"
    "arooz_02_cutting_u_dash" -> "پیش‌نیاز عروض (خط عروضی)"
    "fonoon_00_zero_to_100_all_24_arrayeh_step_by_step" -> "پیش‌نیاز ادبیات (۲۴ آرایه اصلی)"

    // 5. منطق و فلسفه
    "phil_00_khodemoni_logic_10_complete" -> "پیش‌نیاز منطق و فلسفه"

    // 6. تاریخ
    "hist_00_elementary_to_9th_zero" -> "پیش‌نیاز تاریخ (مطالعات اجتماعی)"

    // 7. جغرافیا
    "geo_00_zero_maps_coordinates" -> "پیش‌نیاز جغرافیا (نقشه و مقیاس)"

    // 8. جامعه‌شناسی
    "soc_000_khodemoni_zero_to_100" -> "پیش‌نیاز جامعه‌شناسی"
    "soc_00_elementary_to_9th_zero" -> "پیش‌نیاز پایه جامعه‌شناسی"

    // 9. روان‌شناسی
    "psych_00_zero_khodemoni" -> "پیش‌نیاز روان‌شناسی"

    // 10. اقتصاد
    "econ_02_math_problems_shortcuts_100",
    "econ_full_math_mastery",
    "economics_speed_shortcuts_master" -> "پیش‌نیاز محاسبات اقتصاد"

    // 11. فارسی و نگارش
    "far_09_farsi_grammar_1_to_12_1406" -> "پیش‌نیاز دستور زبان فارسی"

    // 12. فرهنگیان و روش مطالعه
    "study_01_feynman_active_recall_leitner",
    "study_04_feynman_technique_deep_mastery",
    "study_02_cornell_mindmap_speed_reading" -> "پیش‌نیاز روش مطالعه و مرور"

    else -> {
        val (gradeNum, _) = subcategoryFolder()
        val subjTitle = SubjectCatalog.getSubjectById(normalizedSubjectId()).shortTitle
        val gradeLabel = when (gradeNum) {
            1 -> "پیش‌نیاز"
            2 -> "پایه دهم"
            3 -> "پایه یازدهم"
            4 -> "پایه دوازدهم"
            else -> "نکات کنکور"
        }
        "$subjTitle • $gradeLabel"
    }
}

fun ZeroLesson.getPrerequisiteLinks(allLessons: List<ZeroLesson>): List<LessonPrerequisiteLink> {
    val results = mutableListOf<LessonPrerequisiteLink>()
    val currentSubjId = this.normalizedSubjectId()
    val sameSubjectLessons = allLessons
        .filter { it.normalizedSubjectId() == currentSubjId }
        .sortedBy { it.prerequisiteStepOrder() }

    val currentStepOrder = this.prerequisiteStepOrder()
    val directPrior = sameSubjectLessons.lastOrNull { it.prerequisiteStepOrder() < currentStepOrder && it.id != this.id }
    if (directPrior != null) {
        results.add(
            LessonPrerequisiteLink(
                prerequisiteLessonId = directPrior.id,
                prerequisiteTitle = directPrior.title,
                prerequisiteBadge = directPrior.levelBadge,
                note = directPrior.prerequisiteGradeAndCourseInfo()
            )
        )
    }

    if (currentSubjId == "philosophy") {
        val logicFoundation = allLessons.find {
            it.id == "phil_00_khodemoni_logic_10_complete" || it.id == "logic_10_lesson1_2_concepts_terms"
        }
        if (logicFoundation != null && logicFoundation.id != this.id && !results.any { it.prerequisiteLessonId == logicFoundation.id }) {
            results.add(
                LessonPrerequisiteLink(
                    prerequisiteLessonId = logicFoundation.id,
                    prerequisiteTitle = logicFoundation.title,
                    prerequisiteBadge = "درس منطق — پایه دهم انسانی",
                    note = logicFoundation.prerequisiteGradeAndCourseInfo()
                )
            )
        }
    }
    if (currentSubjId in listOf("fonoon", "arooz")) {
        val baseArooz = allLessons.find {
            it.id == "arooz_00_clapping_zero" || it.id == "fonoon_00_zero_to_100_all_24_arrayeh_step_by_step"
        }
        if (baseArooz != null && baseArooz.id != this.id && !results.any { it.prerequisiteLessonId == baseArooz.id }) {
            results.add(
                LessonPrerequisiteLink(
                    prerequisiteLessonId = baseArooz.id,
                    prerequisiteTitle = baseArooz.title,
                    prerequisiteBadge = "پیش‌نیاز علوم و فنون ۱ — پایه دهم انسانی",
                    note = baseArooz.prerequisiteGradeAndCourseInfo()
                )
            )
        }
    }
    if (currentSubjId == "math") {
        val mathZero = allLessons.find { it.normalizedSubjectId() == "math" && it.orderIndex == 0 }
        if (mathZero != null && mathZero.id != this.id && !results.any { it.prerequisiteLessonId == mathZero.id } && currentStepOrder > 2) {
            results.add(
                LessonPrerequisiteLink(
                    prerequisiteLessonId = mathZero.id,
                    prerequisiteTitle = mathZero.title,
                    prerequisiteBadge = "درس ریاضی — پایه اول تا نهم",
                    note = mathZero.prerequisiteGradeAndCourseInfo()
                )
            )
        }
    }
    return results
}

/**
 * Normalizes the leading lesson number in `rawTitle` so that every lesson in a subject
 * is sequentially titled "درس ۱", "درس ۲", ..., "درس N" matching its exact row badge `stepNum`
 * without deleting a single word of the topic or textbook chapter description.
 */
fun normalizeSequentialLessonTitle(rawTitle: String, stepNum: Int): String {
    val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    val persianStep = stepNum.toString().map { ch ->
        if (ch in '0'..'9') persianDigits[ch - '0'] else ch
    }.joinToString("")

    var t = rawTitle.trim()

    // 1. Strip stray old catalog index numbers like "۴. ", "۹. ", "۱۰. "
    t = t.replace(Regex("^[۰-۹\\d]+\\.\\s*"), "")

    // 2. If it starts with a textbook chapter/lesson range like "درس ۱ تا ۶ فلسفه ۱..." or "درس ۱، ۴ و ۷ فنون ۱..."
    // preserve the textbook lesson range and prepend "درس X — "
    if (Regex("^درس\\s+[۰-۹\\d]+\\s*(تا|و|،)").containsMatchIn(t)) {
        return "درس $persianStep — $t"
    }

    // 3. If it starts with "درس زیر صفر" or "درس زیرِ صفر"
    val zeroMatch = Regex("^درس\\s+زیرِ?\\s*صفر\\s*(.*)$").find(t)
    if (zeroMatch != null) {
        val rest = zeroMatch.groupValues[1].trim()
        return if (rest.startsWith(":")) {
            "درس $persianStep (زیر صفر)$rest"
        } else {
            "درس $persianStep (زیر صفر): $rest"
        }
    }

    // 4. If it starts with "درس X", "پله X", or "گام X" (single number)
    val singleStepMatch = Regex("^(?:درس|پله|گام)\\s+[۰-۹\\d]+\\s*(.*)$").find(t)
    if (singleStepMatch != null) {
        val rest = singleStepMatch.groupValues[1].trim()
        return when {
            rest.startsWith(":") || rest.startsWith("—") || rest.startsWith("-") ->
                "درس $persianStep$rest"
            rest.startsWith("(") ->
                "درس $persianStep $rest"
            else ->
                "درس $persianStep: $rest"
        }
    }

    // 5. Otherwise prepend "درس X: " while keeping 100% of the title text
    return "درس $persianStep: $t"
}

/**
 * مدل خوشه‌بندی درسنامه‌ها (ادغام دروس موازی و تکمیلی به عنوان «زیرمجموعه» درس اصلی بدون حذف هیچ کلمه‌ای)
 */
data class LessonCluster(
    val primaryLesson: ZeroLesson,
    val subLessons: List<ZeroLesson> = emptyList()
) {
    val totalStepsCount: Int
        get() = primaryLesson.steps.size + subLessons.sumOf { it.steps.size }

    val totalExamplesCount: Int
        get() = primaryLesson.workedExamples.size + subLessons.sumOf { it.workedExamples.size }
}

/**
 * مشخص می‌کند هر درسنامه تکمیلی، جدول رمزی یا موازی، زیرمجموعهٔ کدام «درس اصلی فصل کتاب درسی» است
 * تا هیچ نکته‌ای حذف نشود ولی تکراری‌ها در فهرست و صفحه درس با هم ادغام و زیرمجموعه شوند.
 */
fun ZeroLesson.parentLessonIdOrSelf(): String = when (id) {
    // 1. Math & Statistics (ادغام دروس موازی در فصل اصلی کتاب درسی)
    "math_00_elementary_school", "math_01_signs_fractions" -> "math_000_bismillah_mastery"
    "math_03_radicals_powers" -> "math_01b_powers_radicals_identities"
    "math_03_functions" -> "math_04_functions_domain"
    "math_09_statistics_percentiles" -> "math_06_statistics_dispersion"
    "math_05_logic_stats_prob" -> "math_08_logic_propositions"
    "math_05c_grade11_functions_indices" -> "math_11_grade11_functions_exponential"
    "math_05b_counting_permutations_combinations" -> "math_07_combinatorics_probability"
    "math_06_grade12_normal_conditional_probability" -> "math_10_conditional_probability"
    "math_04_sequences" -> "math_05_sequences_arithmetic"
    "math_ultra_fast_techniques" -> "math_12_konkoor_80_percent_shortcuts"

    // 2. Arabic (ادغام جداول و دروس موازی عربی در درس اصلی هر پایه)
    "arabic_0000_absolute_zero_7th_to_12th_khodemoni", "arabic_000_bismillah_mastery", "arabic_01_word_types_pronouns" -> "arabic_step01_alphabet_diacritics_nouns"
    "arabic_00_sigha_hand_code", "arabic_00_seventh_grade_sigha" -> "arabic_step03_complete_14_sigha_tables"
    "arabic_01_sigha_fingerprint" -> "arabic_01b_numbers_time_nouns"
    "arabic_02_verbs_abwab", "arabic_02_feal_bab_majhool" -> "arabic_step06_all_8_abwab_master_table"
    "arabic_02b_derived_nouns_qaleb" -> "arabic_11_ch1_tafzeel_makan_zaman"
    "arabic_03b_grade11_shart_naqeseh_vasf" -> "arabic_11_ch2_shart_and_naqeseh"
    "arabic_03_grade12_rules", "arabic_03_mansoobat_grade12" -> "arabic_step11_mansoobat_estisna_monada_table"
    "arabic_06_konkoor_100_tables_and_traps", "arabic_04_mnemonics_final20", "arabic_ultra_fast_techniques", "arabic_visual_persian_mastery" -> "arabic_05_konkoor_translation_keys"

    // 3. English (ادغام گرامرها و جداول موازی زبان در درس اصلی)
    "english_00_seventh_grade_abc", "english_000_bismillah_mastery" -> "english_000_zero_dictionary_grammar_words"
    "english_01_sentence_zero", "english_00_seventh_grade_train" -> "english_step01_pronouns_tobe_sentence_table"
    "english_01_tenses_modals" -> "english_10_vision1_lesson1_saving_nature"
    "english_01b_nouns_comparatives_adjectives" -> "english_10_vision1_lesson2_wonders_creation"
    "english_01c_gerund_infinitive_conjunctions" -> "english_11_vision2_lesson2_gerund_infinitive"
    "english_02_grade12_grammar", "english_04_tag_questions_condition_passive", "english_full_nahaee_konkoor" -> "english_step11_passive_conditionals_relative_tags"
    "english_05_konkoor_100_master_tables", "english_full_persian_mastery" -> "english_06_full_vocab_7_to_12_konkoor"

    // 4. Arooz & Prosody (ادغام دروس موازی عروض و قافیه)
    "arooz_01_syllables_zero", "arooz_02_cutting_u_dash" -> "arooz_00_clapping_zero"
    "arooz_04_ghafieh_rules", "arooz_02_ghafieh_radif" -> "arooz_10_ch2_ghafieh_tabsareha"
    "arooz_03_samaei_rhythms", "arooz_03_meters_samaei", "arooz_04_mnemonics_mastery" -> "arooz_00_bahr_barcode"
    "arooz_06_konkoor_100_speed_scansion", "arooz_fonoon_ultra_fast_techniques", "arooz_master_complete_100" -> "arooz_05_all_16_konkoor_meters"

    // 5. Fonoon (ادغام دروس موازی تاریخ ادبیات و آرایه‌های فنون)
    "fonoon_01b_verbal_figures_saj" -> "fonoon_10_ch2_badi_tarsee_movazeneh"
    "fonoon_01_four_pillars", "fonoon_01_bayani_figures" -> "fonoon_11_ch3_estearah_majaz_kenayeh"
    "fonoon_02_iham_paradox_badie", "fonoon_02_badi_figures", "fonoon_02b_spiritual_figures_talmih" -> "fonoon_04_grade12_lafo_nashr_esloob_hasan"
    "fonoon_03_styles_history", "fonoon_05_styles_history_comprehensive" -> "fonoon_12_ch1_history_hindi_bazgasht"
    "fonoon_04_mnemonics_final20", "fonoon_master_arrayeh_micro_notes" -> "fonoon_07_complete_literary_history_10_11_12"

    // 6. Logic (ادغام دروس موازی منطق دهم در فصول اصلی کتاب)
    "phil_00_khodemoni_logic_10_complete" -> "logic_10_lesson1_2_concepts_terms"
    "phil_01_logic_concepts_five_universals" -> "logic_10_lesson3_4_relations_five_universals"
    "philo_01_logic_concepts_definitions" -> "logic_10_lesson5_definitions"
    "philo_02_logic_propositions_square" -> "phil_02_logic_propositions_square"
    "philo_03_logic_syllogism_conditional", "logic_phil_complete_mastery" -> "phil_03_logic_syllogisms_fallacies"

    // 7. Philosophy 1 & 2 (ادغام دروس موازی فلسفه یازدهم و دوازدهم)
    "phil_04_grade11_history_epistemology", "philo_04_grade11_history_epistemology" -> "phil_11_ch2_epistemology_knowledge"
    "philo_05_grade12_existence_causality" -> "phil_05_grade12_existence_quiddity"
    "philo_06_grade12_theology_islamic_schools" -> "phil_07_grade12_mulla_sadra_and_theology"
    "phil_09_khodemoni_philosophy_11_12_complete", "philo_07_mnemonics_final20" -> "phil_08_konkoor_100_master_tables"

    // 8. History 1, 2, 3 (ادغام دروس خلاصه در فصول اصلی تاریخ)
    "hist_01_grade10_1403" -> "hist_10_ch2_ancient_iran_medes_achaemenids_parthians_sasanians"
    "hist_02_grade11_1404" -> "hist_11_ch2_iran_islamic_dynasties_tahirid_to_timurid"
    "hist_03_grade12_1405", "hist_05_safavid_constitutional_oil" -> "hist_12_ch1_afshar_zand_qajar_constitution"

    // 9. Geography 1, 2, 3 (ادغام دروس خلاصه در فصول اصلی جغرافیا)
    "geo_01_grade10_1403" -> "geo_10_ch1_location_topography_climate_rivers"
    "geo_02_grade11_1404" -> "geo_11_ch1_regions_biomes_culture"
    "geo_03_grade12_1405", "geo_04_iran_climate_rivers_gis" -> "geo_12_ch2_climate_spatial_planning_gis"

    // 10. Sociology 1, 2, 3 (ادغام دروس خلاصه در فصول اصلی جامعه‌شناسی)
    "soc_00_elementary_to_9th_zero" -> "soc_000_khodemoni_zero_to_100"
    "soc_01_grade10_1403_complete" -> "soc_10_ch1_human_social_action"
    "soc_01b_grade10_identity_mobility_control" -> "soc_10_ch2_culture_layers_values"
    "soc_02_grade11_1404_complete", "soc_02b_grade11_west_islam_modernity" -> "soc_11_ch1_cultural_world_globalization"
    "soc_03_grade12_1405_complete" -> "soc_12_ch1_three_approaches_social_sciences"
    "soc_master_10_11_12_full_encyclopedia" -> "soc_12_ch2_social_order_family_policy"

    // 11. Psychology 11 (ادغام دروس موازی روان‌شناسی یازدهم)
    "psych_01_grade11_1404_complete" -> "psych_11_ch1_schools_and_development"
    "psych_04_memory_forgetting_strategies" -> "psych_02_sensation_memory_forgetting"

    // 12. Economics 10 (ادغام دروس موازی اقتصاد دهم)
    "econ_full_math_mastery", "economics_speed_shortcuts_master" -> "econ_02_math_problems_shortcuts_100"
    "econ_04_market_equilibrium_curves" -> "econ_10_ch2_market_supply_demand"

    // 13. Din o Zendegi 1, 2, 3 (ادغام دروس جامع دینی در فصول اصلی)
    "dini_01_grade10_1403_complete" -> "dini_10_ch1_purpose_creation_theology"
    "dini_02_grade11_1404_complete" -> "dini_11_ch2_imamate_ghadir_velayat"
    "dini_03_grade12_1405_complete" -> "dini_01_tawheed_degrees"
    "far_05_dini_farhangian_ensani" -> "far_08_dini_complete_10_11_12_1406"

    // 14. Farsi 1, 2, 3 (ادغام دروس موازی فارسی)
    "farsi_01_syntax_roles_groups" -> "farsi_10_ch1_grammar_vocab_realms"
    "farsi_02_word_morphology", "farsi_02_vocab_spelling_3_realms" -> "farsi_11_ch1_grammar_vocab_realms"
    "farsi_04_advanced_syntax_pronoun_shift" -> "farsi_12_ch1_syntax_noun_phrase_realms"

    // 15. Negaresh 1, 2, 3 (ادغام دروس موازی نگارش)
    "negaresh_master_10_11_12_complete" -> "negaresh_10_ch2_proverb_parable_writing"
    "farsi_03_negaresh_final_exam_20" -> "negaresh_02_grade12_final_20_templates"

    // 16. Farhangian & Intelligence & Interview (ادغام دروس موازی فرهنگیان، هوش و گزینش)
    "far_02_gharaati_talim" -> "far_08_qaraati_teacher_methods_complete"
    "far_03_teacher_intelligence", "far_09_teacher_aptitude_reasoning" -> "far_03a_verbal_logical_math_intelligence_full"
    "far_04_interview_humanities" -> "far_06_comprehensive_interview_scenarios"
    "farhangian_04_mnemonics_final20", "persian_internet_konkoor_gems" -> "far_07_konkoor_full_package_humanities_tables"

    // 17. Hoviyat 12 (ادغام درس جامع در فصل اصلی هویت اجتماعی)
    "gen_02_hoviyat_family_grade12_1405" -> "hoviyat_04_iranian_islamic_identity_globalization"

    // 18. Salamat 12 (ادغام درس جامع در فصل اصلی سلامت و بهداشت)
    "gen_01_salamat_grade12_1405" -> "salamat_01_health_dimensions_nutrition_bmi"

    // 19. Media Literacy, Environment & Family (ادغام دروس موازی)
    "gen_04_savad_resaneh_karafarini_grade10_1403" -> "resaneh_10_ch2_media_diet_ethics_entrepreneurship"
    "far_10_remaining_humanities_books_10_11_12" -> "family_12_management_lifestyle_complete"

    // 20. Study Methods (ادغام دو درس تکنیک فاینمن)
    "study_04_feynman_technique_deep_mastery" -> "study_01_feynman_active_recall_leitner"

    else -> id
}

/**
 * لیست دروس یک سرفصل یا پایه را بدون حذف هیچ درسی، به خوشه‌های (درس اصلی + زیرمجموعه‌های ادغام‌شده) تبدیل می‌کند.
 */
fun groupLessonsIntoParentAndSubLessons(lessons: List<ZeroLesson>): List<LessonCluster> {
    if (lessons.isEmpty()) return emptyList()
    val lessonById = lessons.associateBy { it.id }
    val primaryLessons = mutableListOf<ZeroLesson>()
    val subLessonsMap = mutableMapOf<String, MutableList<ZeroLesson>>()

    for (lesson in lessons) {
        val parentId = lesson.parentLessonIdOrSelf()
        if (parentId != lesson.id && lessonById.containsKey(parentId)) {
            subLessonsMap.getOrPut(parentId) { mutableListOf() }.add(lesson)
        } else {
            primaryLessons.add(lesson)
        }
    }

    return primaryLessons.map { primary ->
        LessonCluster(
            primaryLesson = primary,
            subLessons = subLessonsMap[primary.id].orEmpty()
        )
    }
}

/**
 * برای هر درس (چه درس اصلی باشد چه زیرمجموعه)، خوشهٔ کامل (درس اصلی + تمام زیرمجموعه‌هایش) را برمی‌گرداند.
 */
fun getClusterForLesson(targetLesson: ZeroLesson, allLessons: List<ZeroLesson>): LessonCluster {
    val subjectLessons = allLessons.filter {
        it.normalizedSubjectId() == targetLesson.normalizedSubjectId()
    }.sortedBy { it.orderIndex }
    val clusters = groupLessonsIntoParentAndSubLessons(subjectLessons)
    return clusters.find { cluster ->
        cluster.primaryLesson.id == targetLesson.id ||
            cluster.subLessons.any { it.id == targetLesson.id }
    } ?: LessonCluster(primaryLesson = targetLesson, subLessons = emptyList())
}




