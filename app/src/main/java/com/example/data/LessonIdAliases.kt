package com.example.data

import com.example.data.curriculum.PhiloMathBookIndex1406
import com.example.data.curriculum.PersianBookIndex1406
import com.example.data.curriculum.SocialBookIndex1406
import com.example.data.curriculum.DiniEnglishBookIndex1406
import com.example.data.firebase.CloudLessonProgress
import com.example.data.curriculum.FarhangianBookIndex1406
import com.example.data.curriculum.ArabicBookIndex1406
import com.example.data.curriculum.BookIndex1406

/**
 * شناسهٔ قدیمی درس → شناسهٔ درس کتاب‌محور v7.
 * وقتی درسی تکراری یا نادرست حذف و در درس کتاب‌محور ادغام می‌شود، شناسهٔ قدیمی‌اش این‌جا ثبت می‌شود
 * تا نشانک‌ها، پیشرفت ذخیره‌شده و پیوندهای قدیمی به درس جدید برسند.
 *
 * - هر بخش محتوا نقشهٔ خودش را در یک خط به [sources] اضافه می‌کند (برای ادغام بی‌تداخل شاخه‌ها)،
 *   یا خط‌هایش را به [STRUCTURE] می‌افزاید: `"شناسه-قدیمی" to "شناسه-تازه",`
 * - مقصد باید یک ZeroLesson.id موجود باشد و کلید نباید درس زنده باشد (LessonIdAliasesTest).
 * - پیشرفت هنگام بارگذاری با [remapProgress] منتقل می‌شود (KonkoorViewModel)، و Route.Lesson با [resolve] باز می‌شود.
 * - فهرست کامل درس‌های هرس‌شده در docs/v7-optional.md است.
 */
object LessonIdAliases {

    /** v7 structure: درس‌های «از صفر/زیر صفر» که به درس معادل کتاب دهم تا دوازدهم منتقل شدند. */
    val STRUCTURE: Map<String, String> = mapOf(
        "arabic_0000_absolute_zero_7th_to_12th_khodemoni" to "arabic0-00-paye-01-horoof-harakat",
        "arabic_step03_complete_14_sigha_tables" to "arabic0-00-paye-07-mazi",
        "arabic_00_sigha_hand_code" to "arabic0-00-paye-07-mazi",
        "found1406-ar-03-pronouns" to "arabic0-00-paye-06-zamir",
        "english_00_seventh_grade_train" to "english_10_vision1_lesson1_saving_nature",
        "math_00_elementary_school" to "math1-10-ch1-quadratic-master",
        "hist_00_elementary_to_9th_zero" to "hist_10_ch1_ancient_world_mesopotamia_egypt",
        "aroozm1406-01-rhythm-clap" to "arooz_03_samaei_rhythms",
        "aroozm1406-02-taghtee" to "arooz_02_cutting_u_dash",
        "arozero-01-heja-clap" to "arooz_01_syllables_zero",
        "arozero-02-taghtee" to "arooz_02_cutting_u_dash",
        "math_01b_powers_radicals_identities" to "math12-ch3-nth-root-rational-power",
    )

    /**
     * پاک‌سازی تکراری‌ها (hark/dedupe-clutter، ۱۴۰۵/۰۹): درس‌هایی که همان موضوع یا همان درس کتاب را دوباره درس می‌دادند.
     * - هر کلید از مسیر اصلی کنار می‌رود (فیلتر `all` در FlashcardAndQuizBank.allLessons) و متنش دست‌نخورده در
     *   «کتابخانهٔ اختیاری ← نسخه‌های قبلی» می‌ماند؛ نشانک و پیشرفت با [remapProgress] به درس نگه‌داشته می‌رسد.
     * - مقصد همیشه نسخهٔ کتاب‌محور v7 / نمایه‌شدهٔ ۱۴۰۶ است، یا اگر هیچ‌کدام v7 نیستند، نسخهٔ غنی‌تر.
     * - برگشت‌پذیر: حذف یک خط، درس را به مسیر اصلی برمی‌گرداند. هیچ شناسهٔ `found1406-` این‌جا نمی‌آید.
     * قاعده‌ها: R1 = جمع‌بندی چنددرسی/کل کتاب وقتی درس‌به‌درس همان کتاب هست؛ R2 = همان درس کتاب دوباره (یا در پایهٔ اشتباه)؛
     * R3 = تکرار در مسیر صفر (قدیمی ← «پایه از صفر» v7)؛ R4 = دو جمع‌بندی هم‌موضوع در یک پوشه (غنی‌تر می‌ماند).
     */
    val DEDUPE: Map<String, String> = mapOf(
        // ── علوم و فنون ادبی و عروض (fonoon) ──
        "fon12-01-laf-nashr" to "fon3-06-tazad-motanaghez", // R2 same book lesson (فنون ۳ درس ۶ لف و نشر) as v7 book lesson
        "fon12-02-oslub-moadele-hosn-talil" to "fon3-12-hesamizi", // R2 فنون ۳ درس ۱۲ اسلوب معادله/حسن تعلیل
        "fon12-03-iham-tanasob" to "fon3-09-eghraq-iham", // R2 فنون ۳ درس ۹ ایهام تناسب
        "fon12-04-eghragh-talmih" to "fon3-09-eghraq-iham", // R2 فنون ۳ درس ۳ و ۹ اغراق/تلمیح
        "fonoon_04_grade12_lafo_nashr_esloob_hasan" to "fon3-06-tazad-motanaghez", // R2 لف و نشر/اسلوب معادله/حسن تعلیل/ایهام تناسب = فنون ۳ درس ۶، ۹، ۱۲
        "fonoon_02_iham_paradox_badie" to "fon3-09-eghraq-iham", // R2 ایهام/حس‌آمیزی/متناقض‌نما = فنون ۳ درس ۶، ۹، ۱۲
        "fonoon_02b_spiritual_figures_talmih" to "fon3-03-moraat-tazmin", // R2 مراعات نظیر/تلمیح/اغراق = فنون ۳ درس ۳ و ۹
        "arooz_03b_poetic_licenses" to "fon3-05-licenses-verbal", // R2 اختیارات شاعری = فنون ۳ درس ۵ و ۸
        "arooz_11_ch2_nahamsan_meters" to "fon3-02-music-bases", // R2 اوزان ناهمسان = فنون ۳ درس ۲ (was misfiled under grade 11)
        "arooz12-04-ghafieh-advanced" to "fon1-11-ghafieh", // R2 قافیه = فنون ۱ درس ۱۱ (was misfiled under grade 12)
        "fonoon_01_four_pillars" to "fon2-03-tashbih-anvae", // R1 تشبیه/استعاره/مجاز/کنایه = فنون ۲ درس ۳، ۶، ۹، ۱۲
        "arooz_00_bahr_barcode" to "fon2-02-payehaye-avayi", // R1 فنون ۲ پایه‌های آوایی/همسان/دولختی summary = فنون ۲ درس ۲، ۵، ۸، ۱۱
        "fonoon_03_styles_history" to "fonoon_07_complete_literary_history_10_11_12", // R4 3 overlapping style/literary-history summaries; keep the richest
        "fonoon_05_styles_history_comprehensive" to "fonoon_07_complete_literary_history_10_11_12", // R4 3 overlapping style/literary-history summaries; keep the richest
        "arooz_05_all_16_konkoor_meters" to "arooz_master_complete_100", // R4 «۱۶ وزن» table also in the 0-100 arooz encyclopedia
        "arooz_04_ghafieh_rules" to "arozero-14-ghafieh", // R3 zero-track duplicate: «قافیه از صفر» taught twice in the same zero folder
        // ── جامعه‌شناسی (sociology) ──
        "soc_01_grade10_1403_complete" to "soc1-01", // R1 whole-book summary of جامعه‌شناسی ۱; per-lesson soc1-01..16 exist
        "soc_10_ch1_human_social_action" to "soc1-01", // R1 درس ۱ تا ۴ summary
        "soc_10_ch2_culture_layers_values" to "soc1-05", // R1 درس ۵ تا ۷ summary
        "soc_01b_grade10_identity_mobility_control" to "soc1-08", // R1 درس ۸ تا ۱۴ summary
        "soc_00_elementary_to_9th_zero" to "soc0-01", // R3 old zero lesson = v7 «پایه از صفر» soc0-01..04 (کنش، هنجار، نهاد)
        // ── جغرافیا (geography) ──
        "geo_01_grade10_1403" to "geo1-01-joghrafia-elmi-baraye-zendegi-behtar", // R1 whole-book summary جغرافیای ایران
        "geo_10_ch1_location_topography_climate_rivers" to "geo1-03-mogheiyat-joghrafiayi-iran", // R1 درس ۳ تا ۶ summary
        "geo_10_ch2_iran_population_settlements_economy" to "geo1-07-vizhegihaye-jamiyat-iran", // R1 درس ۷ تا ۱۰ summary
        "geo_10_ch3_economy_transport_borders" to "geo1-08-taqsimat-keshvari-iran", // R1 درس ۸ و ۱۰ summary
        "geo_02_grade11_1404" to "geo2-01-mana-va-mafhum-nahiye", // R1 whole-book summary جغرافیا ۲
        "geo_11_ch1_regions_biomes_culture" to "geo2-01-mana-va-mafhum-nahiye", // R1 فصل ۱-۳ summary
        "geo_11_ch2_economic_political_regions_seas" to "geo2-07-navahi-eqtesadi-keshavarzi-va-sanati", // R1 درس ۷ تا ۱۱ summary
        "geo_04_iran_climate_rivers_gis" to "geo1-05-ab-va-havaye-iran", // R2 grade-10 Iran climate/rivers content misfiled under grade 12
        "geo_00_zero_maps_coordinates" to "geo0-03", // R3 old zero lesson = v7 geo0-02/03 (نقشه، طول و عرض، اختلاف ساعت)
        // ── انگلیسی (مسیر صفر) (english) ──
        "eng-zero-01" to "en1406-00-paye-01-alphabet", // R3 zero duplicate: الفبا و صداها
        "eng-zero-02" to "en1406-00-paye-09-basic-vocab", // R3 zero duplicate: واژگان پایه
        "english_step01_pronouns_tobe_sentence_table" to "en1406-00-paye-04-pronouns-be", // R3 zero duplicate: ضمایر و to be
        // ── هویت اجتماعی (social_identity) ──
        "gen_02_hoviyat_family_grade12_1405" to "hoviyat12-l01-what-is-identity", // R1 whole-book summary هویت اجتماعی (+خانواده)
        "hoviyat_01_action_phenomena" to "hoviyat12-l01-what-is-identity", // R1 chapter summary; per-lesson hoviyat12-l01..l10 exist
        "hoviyat_02_society_culture" to "hoviyat12-l01-what-is-identity", // R1 chapter summary (هویت فردی و اجتماعی)
        "hoviyat_03_reproduction_changes" to "hoviyat12-l04-identity-reproduction", // R1 chapter summary (تحولات/بازتولید هویت)
        "hoviyat12-final20-comparative-bank" to "hoviyat_master_grade12_final20", // R4 two «final-20 comparative bank» lessons; keep the richer one (its 1-lesson folder #5 is merged into #4)
        // ── سلامت و بهداشت (general_humanities) ──
        "gen_01_salamat_grade12_1405" to "salamat12-ch01-lifestyle-dimensions", // R1 whole-book summary (درس ۱ تا ۱۱)
        "salamat_03_mental_health_first_aid" to "salamat12-ch06-mental-health-stress", // R1 = فصل ۶ و ۷
        // ── رسانه و محیط زیست (media_environment) ──
        "gen_04_savad_resaneh_karafarini_grade10_1403" to "gap-res-01", // R1 whole-book summary سواد رسانه‌ای + کارآفرینی
        "resaneh_01_persuasion_techniques" to "gap-res-06", // R2 فنون اقناع = gap-res-06/07
        "resaneh_10_ch2_media_diet_ethics_entrepreneurship" to "gap-res-19", // R1 رژیم مصرف/اخلاق رسانه = gap-res-19..21
        // ── نگارش (negaresh) ──
        "neg1-02-masal-nevisi" to "neg2-02-masal", // R2 مثل‌نویسی taught twice in نگارش ۱ folder
        "neg1-05-hekayat-negari" to "neg2-01-hekayat", // R2 حکایت‌نگاری taught twice
        "neg1-04-sanjesh-moghayeseh" to "neg2-06-sanjesh", // R2 سنجش و مقایسه = book lesson 6
        "neg1-03-fehrest-nevisi" to "neg2b-01", // R2 پرورش موضوع/فهرست = book lesson 1
        "negaresh_10_ch2_proverb_parable_writing" to "neg2-02-masal", // R1 multi-topic summary (مثل، حکایت، فهرست، سنجش)
        "neg1406-01-khatereh" to "neg3-01", // R2 خاطره‌نگاری = نگارش ۳ درس ۱
        "farsi_03_negaresh_final_exam_20" to "negaresh_02_grade12_final_20_templates", // R4 two «نمره ۲۰ نهایی نگارش» lessons
        // ── فرهنگیان (farhangian) ──
        "far_08_dini_complete_10_11_12_1406" to "farh-src-05-dini-correct-range", // R2 دین summary misfiled in the IQ folder; farhangian dini range lessons exist
        // ── روش مطالعه (study_methods) ──
        "study_04_feynman_technique_deep_mastery" to "study_01_feynman_active_recall_leitner", // R4 Feynman/active recall taught twice
        // ── فارسی (farsi) ──
        "farsi_02_word_morphology" to "farsi_11_ch1_grammar_vocab_realms", // R4 ساختمان واژه taught twice in فارسی ۲ folder
    )

    private val sources: List<Map<String, String>> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        listOf(
            PhiloMathBookIndex1406.aliases, // منطق، فلسفه، روان‌شناسی، اقتصاد، ریاضی و آمار (tools/v7books/retired.py)
            PersianBookIndex1406.aliases, // فارسی و علوم و فنون ادبی (tools/persian_ketab1406)
            SocialBookIndex1406.aliases, // تاریخ، جغرافیا، جامعه‌شناسی (tools/social1406/retired.py)
            DiniEnglishBookIndex1406.aliases, // دین و زندگی ۱–۳ و انگلیسی Vision 1–3 (tools/v7dini)
            STRUCTURE, // هرس ساختاری v7 (docs/v7-optional.md)
            DEDUPE, // پاک‌سازی درس‌های تکراری (hark/dedupe-clutter)
            FarhangianBookIndex1406.aliases, // فرهنگیان (tools/farhangian_v7)
            ArabicBookIndex1406.aliases, // عربی زبان قرآن ۱ تا ۳ (tools/v7arabic/retired.py)
            BookIndex1406.aliases, // نمایهٔ کتاب رسمی: دین ۳ تکراری و رمزهای فلسفه (BookIndex1406.kt)
        )
    }

    /** همهٔ نگاشت‌ها در یک نقشه (اولین منبع برنده است). */
    val all: Map<String, String> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        val out = HashMap<String, String>()
        for (m in sources) for ((k, v) in m) out.putIfAbsent(k, v)
        out
    }

    /** شناسهٔ نهایی؛ زنجیرهٔ نگاشت را دنبال می‌کند (حداکثر ۵ گام، بدون حلقه). */
    fun resolve(id: String): String {
        var cur = id
        repeat(5) { cur = all[cur] ?: return cur }
        return cur
    }

    /**
     * پیشرفت ذخیره‌شده را با شناسه‌های تازه کلید می‌کند. اگر دو رکورد (قدیمی و تازه) به یک درس
     * برسند ادغام می‌شوند: تکمیل/نشان = یا، تسلط = بیشینه، یادداشت‌ها پشت سر هم.
     */
    fun remapProgress(records: List<CloudLessonProgress>): Map<String, CloudLessonProgress> {
        if (records.isEmpty()) return emptyMap()
        val out = LinkedHashMap<String, CloudLessonProgress>(records.size)
        for (r in records) {
            val target = resolve(r.lessonId)
            val moved = if (target == r.lessonId) r else r.copy(lessonId = target)
            val existing = out[target]
            out[target] = when {
                existing == null -> moved
                // رکوردی که از اول روی شناسهٔ تازه بوده پایه است تا سند ابری درست به‌روز شود.
                target == r.lessonId -> merge(moved, existing)
                else -> merge(existing, moved)
            }
        }
        return out
    }

    private fun merge(base: CloudLessonProgress, other: CloudLessonProgress): CloudLessonProgress {
        val note = listOf(base.userNote, other.userNote).filter { it.isNotBlank() }.distinct().joinToString("\n")
        return base.copy(
            isCompleted = base.isCompleted || other.isCompleted,
            isBookmarked = base.isBookmarked || other.isBookmarked,
            masteryPercent = maxOf(base.masteryPercent, other.masteryPercent),
            userNote = note
        )
    }
}
