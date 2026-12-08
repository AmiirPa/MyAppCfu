package com.example.justplanner.data

import com.example.justplanner.util.PersianUtils

data class GradeStageSpec(
    val stageNumber: Int,
    val totalStages: Int,
    val shortGradeLabel: String,
    val bookTitle: String,
    val startCumulativePage: Int,
    val endCumulativePage: Int,
    val unifiedStudyNote: String,
    val videoStudyNote: String,
    val unlockHint: String
)

data class SubjectSequenceChain(
    val subjectId: String,
    val subjectTitle: String,
    val isStrictlySequential: Boolean,
    val chainBadge: String,
    val explanation: String,
    val stages: List<GradeStageSpec>
)

data class ActiveStageResolution(
    val stage: GradeStageSpec,
    val isStrictlySequential: Boolean,
    val bookStartPage: Int,
    val bookEndPage: Int,
    val lockedNextBookName: String?
)

/**
 * Dual-Track Grade Progression Engine (ترکیب هوشمند ترتیبی + موازی هم‌زمان):
 * 1) STRICT SEQUENTIAL (دروس زنجیره‌ای وابسته به دهم):
 *    - ریاضی، عربی، علوم و فنون، منطق/فلسفه، جامعه‌شناسی (و زبان از پیش‌نیاز تا دوازدهم)
 *    -> تا پایه قبلی تمام نشود، پایه بعدی قفل (🔒) می‌ماند!
 * 2) PARALLEL FROM DAY 1 (دروس مستقل از دهم که همزمان دهم، یازدهم و دوازدهم جلو می‌روند):
 *    - فارسی ۳ دوازدهم و فارسی ۲ یازدهم (معنی شعر/نثر، لغت و املا کاملاً مستقل و بالاترین ضریب نهایی ۱۱.۰۹!)
 *    - دین و زندگی ۳ دوازدهم و دین و زندگی ۲ یازدهم (درس‌های مستقل و آسان‌ترین ۲۰ نهایی!)
 *    - تاریخ ۱ و ۲ و ۳ + جغرافیا ۱ و ۲ و ۳ (بخش‌ها و دوره‌های مستقل؛ جغرافیا ۳ با ضریب ۷.۷۱ از روز اول موازی پیش می‌رود!)
 *    - روان‌شناسی یازدهم، اقتصاد دهم، سلامت و بهداشت دوازدهم، هویت اجتماعی دوازدهم، دفترچه فرهنگیان
 */
object CurriculumSequenceEngine {

    val chains: List<SubjectSequenceChain> = listOf(
        // ==================== 1. STRICT SEQUENTIAL SUBJECTS ====================
        SubjectSequenceChain(
            subjectId = "math_zero",
            subjectTitle = "ریاضی و آمار انسانی (وابسته به پایه — ترتیبی اکید)",
            isStrictlySequential = true,
            chainBadge = "🔒 ترتیبی اکید: پیش‌نیاز ◀ دهم ◀ یازدهم ◀ دوازدهم",
            explanation = "وابسته به پایه: تا علامت‌ها و معادله دهم را یاد نگیری، تابع یازدهم و الگوهای دوازدهم قفل می‌مانند.",
            stages = listOf(
                GradeStageSpec(
                    stageNumber = 1, totalStages = 4, shortGradeLabel = "پله ۰ (پیش‌نیاز ۷ تا ۹)",
                    bookTitle = "پیش‌نیاز ریاضی انسانی (علامت‌ها، کسر و معادله یک‌مجهولی)",
                    startCumulativePage = 0, endCumulativePage = 24,
                    unifiedStudyNote = "قفل دهم و دوازدهم تا پایان این پله بسته است! فقط جمع علامت‌ها، کسر ساده و حل ۳ معادله یک‌مجهولی روی کاغذ + ۴ تست خیلی ساده بدون زمان.",
                    videoStudyNote = "۱۵ دقیقه فیلم خیلی ساده پیش‌نیاز ریاضی + ۱۰ دقیقه استراحت چشم + حل ۳ تمرین ساده روی کاغذ و ۴ تست بدون زمان.",
                    unlockHint = "با رسیدن به صفحه ۲۴، ریاضی ۱ (دهم) خودکار باز می‌شود."
                ),
                GradeStageSpec(
                    stageNumber = 2, totalStages = 4, shortGradeLabel = "پله ۱ (دهم)",
                    bookTitle = "ریاضی و آمار ۱ (پایه دهم)",
                    startCumulativePage = 24, endCumulativePage = 118,
                    unifiedStudyNote = "مسیر واحد کنکور + نهایی (فقط ریاضی ۱ دهم): مطالعه آرام ۳ صفحه (معادله درجه ۲، تابع و آمار پایه) + حل مثال کتاب + تست آموزشی بدون زمان.",
                    videoStudyNote = "۲۰ دقیقه فیلم آموزشی ریاضی ۱ دهم + ۱۰ دقیقه استراحت چشم + حل ۲ تمرین کتاب و تست آموزشی.",
                    unlockHint = "تا اتمام ریاضی ۱ دهم، ریاضی ۲ یازدهم قفل می‌ماند."
                ),
                GradeStageSpec(
                    stageNumber = 3, totalStages = 4, shortGradeLabel = "پله ۲ (یازدهم)",
                    bookTitle = "ریاضی و آمار ۲ (پایه یازدهم)",
                    startCumulativePage = 118, endCumulativePage = 242,
                    unifiedStudyNote = "مسیر واحد (فقط ریاضی ۲ یازدهم): منطق ریاضی، تابع و آمار یازدهم — حل تمرین کتاب + تست آموزشی از دقیقاً همین صفحات.",
                    videoStudyNote = "۲۰ دقیقه آموزش ریاضی ۲ یازدهم + ۱۰ دقیقه استراحت چشم + حل تمرین کتاب و تست آموزشی.",
                    unlockHint = "با اتمام ریاضی ۲ یازدهم، ریاضی ۳ دوازدهم (نهایی) باز می‌شود."
                ),
                GradeStageSpec(
                    stageNumber = 4, totalStages = 4, shortGradeLabel = "پله ۳ (دوازدهم نهایی)",
                    bookTitle = "ریاضی و آمار ۳ (پایه دوازدهم — نهایی + کنکور)",
                    startCumulativePage = 242, endCumulativePage = 378,
                    unifiedStudyNote = "مسیر واحد (فقط ریاضی ۳ دوازدهم): حل «کار در کلاس» و «تمرین» کتاب (۸۰٪ نمره نهایی!) + تست آموزشی از همان فصل.",
                    videoStudyNote = "۲۰ دقیقه آموزش ریاضی ۳ دوازدهم + ۱۰ دقیقه استراحت چشم + حل تمرین‌های نهایی کتاب و تست.",
                    unlockHint = "آخرین پله ریاضی! آماده مرور و ۲۰ نهایی خرداد."
                )
            )
        ),
        SubjectSequenceChain(
            subjectId = "arabic_zero",
            subjectTitle = "عربی تخصصی انسانی (وابسته به پایه — ترتیبی اکید)",
            isStrictlySequential = true,
            chainBadge = "🔒 ترتیبی اکید: پیش‌نیاز ◀ دهم ◀ یازدهم ◀ دوازدهم",
            explanation = "وابسته به پایه: قواعد عربی یازدهم و دوازدهم کاملاً روی ۱۴ صیغه و باب‌های دهم سوار است؛ پس پله‌به‌پله باز می‌شود.",
            stages = listOf(
                GradeStageSpec(
                    stageNumber = 1, totalStages = 4, shortGradeLabel = "پله ۰ (پیش‌نیاز ۷ تا ۹)",
                    bookTitle = "پیش‌نیاز عربی از صفر (تشخیص ماضی/مضارع و ۶ ضمیر)",
                    startCumulativePage = 0, endCumulativePage = 20,
                    unifiedStudyNote = "قفل عربی یازدهم و دوازدهم بسته است! فقط تشخیص فعل ماضی/مضارع، ۶ ضمیر پرکاربرد و حفظ ۵ لغت ساده + ۵ تست ترجمه آسان.",
                    videoStudyNote = "۱۵ دقیقه فیلم خیلی ساده فعل ماضی و مضارع + ۱۰ دقیقه استراحت چشم + ۵ لغت و ۵ تست ترجمه.",
                    unlockHint = "با اتمام این پله، عربی ۱ دهم خودکار باز می‌شود."
                ),
                GradeStageSpec(
                    stageNumber = 2, totalStages = 4, shortGradeLabel = "پله ۱ (دهم)",
                    bookTitle = "عربی ۱ (پایه دهم — ۱۴ صیغه، باب‌ها و المعجم)",
                    startCumulativePage = 20, endCumulativePage = 90,
                    unifiedStudyNote = "مسیر واحد (فقط عربی ۱ دهم): ۱۰ دقیقه حفظ لغات المعجم + مرور ۱۴ صیغه و ترجمه خط‌به‌خط متن درس + تست ترجمه رد گزینه.",
                    videoStudyNote = "۲۰ دقیقه فیلم قواعد عربی ۱ دهم + ۱۰ دقیقه استراحت چشم + لغت المعجم و تست ترجمه.",
                    unlockHint = "با اتمام عربی ۱ دهم، عربی ۲ یازدهم (نهایی) باز می‌شود."
                ),
                GradeStageSpec(
                    stageNumber = 3, totalStages = 4, shortGradeLabel = "پله ۲ (یازدهم نهایی)",
                    bookTitle = "عربی ۲ (پایه یازدهم — نهایی نظام قدیم + کنکور)",
                    startCumulativePage = 90, endCumulativePage = 180,
                    unifiedStudyNote = "مسیر واحد (فقط عربی ۲ یازدهم): لغات المعجم + ترجمه متن و حوار (برای ۲۰ نهایی یازدهم) + تست قواعد عدد/شرط/تفضیل.",
                    videoStudyNote = "۲۰ دقیقه فیلم قواعد عربی ۲ یازدهم + ۱۰ دقیقه استراحت چشم + تمرین ترجمه و تست.",
                    unlockHint = "با اتمام عربی ۲، عربی ۳ دوازدهم (نهایی) باز می‌شود."
                ),
                GradeStageSpec(
                    stageNumber = 4, totalStages = 4, shortGradeLabel = "پله ۳ (دوازدهم نهایی)",
                    bookTitle = "عربی ۳ (پایه دوازدهم — نهایی نظام قدیم + کنکور)",
                    startCumulativePage = 180, endCumulativePage = 270,
                    unifiedStudyNote = "مسیر واحد (فقط عربی ۳ دوازدهم): ترجمه متن + قواعد حال، تمییز، استثنا و مفعول مطلق (پاسخ تمارین کتاب برای ۲۰ نهایی) + تست آموزشی.",
                    videoStudyNote = "۲۰ دقیقه فیلم قواعد عربی ۳ + ۱۰ دقیقه استراحت چشم + حل تمارین کتاب و تست.",
                    unlockHint = "آخرین پله عربی! آماده ۲۰ نهایی و درصد عالی کنکور."
                )
            )
        ),
        SubjectSequenceChain(
            subjectId = "fonoon_zero",
            subjectTitle = "علوم و فنون ادبی (وابسته به پایه — ترتیبی اکید)",
            isStrictlySequential = true,
            chainBadge = "🔒 ترتیبی اکید: پیش‌نیاز ◀ دهم ◀ یازدهم ◀ دوازدهم",
            explanation = "وابسته به پایه: تا هجای کوتاه/بلند و قافیه دهم را نبندی، تقطیع عروضی یازدهم و اختیارات شاعری دوازدهم قفل می‌ماند.",
            stages = listOf(
                GradeStageSpec(
                    stageNumber = 1, totalStages = 4, shortGradeLabel = "پله ۰ (پیش‌نیاز)",
                    bookTitle = "پیش‌نیاز فنون از صفر (هجای کوتاه و بلند + تشبیه ساده)",
                    startCumulativePage = 0, endCumulativePage = 20,
                    unifiedStudyNote = "فقط یادگیری شمارش هجای کوتاه (U) و بلند (–) روی کلمات روزمره + آرایه تشبیه ساده و ۵ تست خیلی آسان بدون زمان.",
                    videoStudyNote = "۱۵ دقیقه فیلم خیلی ساده هجای کوتاه و بلند + ۱۰ دقیقه استراحت چشم + تقطیع ۲ بیت ساده.",
                    unlockHint = "با اتمام این پله، فنون ۱ دهم باز می‌شود."
                ),
                GradeStageSpec(
                    stageNumber = 2, totalStages = 4, shortGradeLabel = "پله ۱ (دهم)",
                    bookTitle = "علوم و فنون ۱ (پایه دهم — قافیه، ردیف و سبک خراسانی)",
                    startCumulativePage = 20, endCumulativePage = 108,
                    unifiedStudyNote = "مسیر واحد (فقط فنون ۱ دهم): مطالعه آرام سبک‌شناسی و تاریخ ادبیات + تمرین قافیه روی ۳ بیت + تست آموزشی همان درس.",
                    videoStudyNote = "۲۰ دقیقه فیلم قافیه و سبک‌شناسی دهم + ۱۰ دقیقه استراحت چشم + تمرین بیت و تست.",
                    unlockHint = "با اتمام فنون ۱ دهم، فنون ۲ یازدهم باز می‌شود."
                ),
                GradeStageSpec(
                    stageNumber = 3, totalStages = 4, shortGradeLabel = "پله ۲ (یازدهم)",
                    bookTitle = "علوم و فنون ۲ (پایه یازدهم — تقطیع عروضی و سبک عراقی)",
                    startCumulativePage = 108, endCumulativePage = 226,
                    unifiedStudyNote = "مسیر واحد (فقط فنون ۲ یازدهم): تقطیع سماعی ۳ بیت اوزان همسان + تاریخ ادبیات قرن ۷ تا ۱۱ + تست آموزشی.",
                    videoStudyNote = "۲۰ دقیقه فیلم تقطیع سماعی فنون ۲ + ۱۰ دقیقه استراحت چشم + تمرین ۳ بیت و تست.",
                    unlockHint = "با اتمام فنون ۲ یازدهم، فنون ۳ دوازدهم (ضریب ۸.۶۸ نهایی) باز می‌شود."
                ),
                GradeStageSpec(
                    stageNumber = 4, totalStages = 4, shortGradeLabel = "پله ۳ (دوازدهم نهایی)",
                    bookTitle = "علوم و فنون ۳ (پایه دوازدهم — نهایی + کنکور)",
                    startCumulativePage = 226, endCumulativePage = 360,
                    unifiedStudyNote = "مسیر واحد (فقط فنون ۳ دوازدهم): سبک بازگشت، بیداری و معاصر + آرایه ترکیبی و اختیارات شاعری + حل تمرین کتاب (برای ۲۰ نهایی) + تست.",
                    videoStudyNote = "۲۰ دقیقه فیلم سبک‌شناسی و عروض دوازدهم + ۱۰ دقیقه استراحت چشم + حل کارگاه تحلیل فصل و تست.",
                    unlockHint = "آخرین پله فنون! بالاترین ضریب کنکور و نهایی بسته شد."
                )
            )
        ),
        SubjectSequenceChain(
            subjectId = "philosophy_logic",
            subjectTitle = "منطق و فلسفه ۱ و ۲ (وابسته به پایه — ترتیبی اکید)",
            isStrictlySequential = true,
            chainBadge = "🔒 ترتیبی اکید: منطق دهم ◀ فلسفه ۱ یازدهم ◀ فلسفه ۲ دوازدهم",
            explanation = "وابسته به پایه: تا منطق دهم را نفهمی، فلسفه ۱ یازدهم و فلسفه ۲ دوازدهم قفل می‌مانند.",
            stages = listOf(
                GradeStageSpec(
                    stageNumber = 1, totalStages = 3, shortGradeLabel = "پله ۱ (منطق دهم)",
                    bookTitle = "منطق (پایه دهم — مفهوم، مصداق، قضایا و مغالطه)",
                    startCumulativePage = 0, endCumulativePage = 125,
                    unifiedStudyNote = "فلسفه ۱ و ۲ تا پایان منطق قفل هستند! ۳ صفحه منطق دهم را مثل پازل بخوان، برای خودت توضیح بده + تست آموزشی ساده.",
                    videoStudyNote = "۱۵ دقیقه آموزش مفهومی منطق دهم + ۱۰ دقیقه استراحت چشم + خلاصه به زبان خودت و تست.",
                    unlockHint = "با اتمام منطق دهم، فلسفه ۱ یازدهم باز می‌شود."
                ),
                GradeStageSpec(
                    stageNumber = 2, totalStages = 3, shortGradeLabel = "پله ۲ (فلسفه ۱ یازدهم)",
                    bookTitle = "فلسفه ۱ (پایه یازدهم — چیستی فلسفه و معرفت‌شناسی)",
                    startCumulativePage = 125, endCumulativePage = 237,
                    unifiedStudyNote = "مسیر واحد (فقط فلسفه ۱ یازدهم): خواندن مفهومی + پاسخ خودآزمایی کتاب + یادداشت دیدگاه فیلسوفان + تست آموزشی.",
                    videoStudyNote = "۲۰ دقیقه آموزش مفهومی فلسفه ۱ + ۱۰ دقیقه استراحت چشم + خودآزمایی و تست.",
                    unlockHint = "با اتمام فلسفه ۱، فلسفه ۲ دوازدهم (نهایی) باز می‌شود."
                ),
                GradeStageSpec(
                    stageNumber = 3, totalStages = 3, shortGradeLabel = "پله ۳ (فلسفه ۲ دوازدهم نهایی)",
                    bookTitle = "فلسفه ۲ (پایه دوازدهم — نهایی نظام قدیم + کنکور)",
                    startCumulativePage = 237, endCumulativePage = 372,
                    unifiedStudyNote = "مسیر واحد (فقط فلسفه ۲ دوازدهم): وجود و ماهیت، علیت و فلسفه اخلاق — پاسخ دقیق خودآزمایی‌ها (برای ۲۰ نهایی) + تست مفهومی.",
                    videoStudyNote = "۲۰ دقیقه آموزش فلسفه ۲ دوازدهم + ۱۰ دقیقه استراحت چشم + حل خودآزمایی نهایی و تست.",
                    unlockHint = "آخرین پله فلسفه و منطق!"
                )
            )
        ),
        SubjectSequenceChain(
            subjectId = "sociology",
            subjectTitle = "جامعه‌شناسی ۱، ۲ و ۳ (مفاهیم زنجیره‌ای — ترتیبی)",
            isStrictlySequential = true,
            chainBadge = "🔒 ترتیبی مفهومی: جامعه‌شناسی ۱ دهم ◀ ۲ یازدهم ◀ ۳ دوازدهم",
            explanation = "مفاهیم جهان اجتماعی و فرهنگ در دهم پایه‌ریزی می‌شود؛ با بستن سریع دهم (فقط ۹۸ صفحه!)، یازدهم و دوازدهم خیلی شیرین و ۲۰ قطعی می‌شوند.",
            stages = listOf(
                GradeStageSpec(
                    stageNumber = 1, totalStages = 3, shortGradeLabel = "پله ۱ (دهم)",
                    bookTitle = "جامعه‌شناسی ۱ (پایه دهم — جهان اجتماعی، فرهنگ و هویت)",
                    startCumulativePage = 0, endCumulativePage = 98,
                    unifiedStudyNote = "مسیر واحد (فقط جامعه‌شناسی ۱ دهم): خط‌کشی مفاهیم فرهنگ واقعی/آرمانی و هویت + تست آموزشی ساده از همان صفحات.",
                    videoStudyNote = "مطالعه آرام متن کتاب دهم با خط‌کشی کلیدواژه‌ها + تست آموزشی.",
                    unlockHint = "با اتمام دهم، جامعه‌شناسی ۲ یازدهم (نهایی قطعی) باز می‌شود."
                ),
                GradeStageSpec(
                    stageNumber = 2, totalStages = 3, shortGradeLabel = "پله ۲ (یازدهم نهایی)",
                    bookTitle = "جامعه‌شناسی ۲ (پایه یازدهم — نهایی نظام قدیم + کنکور)",
                    startCumulativePage = 98, endCumulativePage = 208,
                    unifiedStudyNote = "مسیر واحد (فقط جامعه‌شناسی ۲ یازدهم): جداول مقایسه فرهنگ غرب و اسلام (۲۰ آسان نهایی یازدهم!) + تست خط‌به‌خط.",
                    videoStudyNote = "مطالعه متن کتاب یازدهم و جداول مقایسه + حل نمونه نهایی و تست.",
                    unlockHint = "با اتمام یازدهم، جامعه‌شناسی ۳ دوازدهم (نهایی) باز می‌شود."
                ),
                GradeStageSpec(
                    stageNumber = 3, totalStages = 3, shortGradeLabel = "پله ۳ (دوازدهم نهایی)",
                    bookTitle = "جامعه‌شناسی ۳ (پایه دوازدهم — نهایی نظام قدیم + کنکور)",
                    startCumulativePage = 208, endCumulativePage = 333,
                    unifiedStudyNote = "مسیر واحد (فقط جامعه‌شناسی ۳ دوازدهم): سه رویکرد تبیینی/تفسیری/انتقادی و تحولات جهانی — خط‌کشی دقیق برای نمره ۲۰ نهایی + تست.",
                    videoStudyNote = "مطالعه خط‌به‌خط دوازدهم + حل سوالات نهایی و تست آموزشی.",
                    unlockHint = "آخرین پله جامعه‌شناسی!"
                )
            )
        ),

        // ==================== 2. PARALLEL MULTI-GRADE SUBJECTS (NO GRADE 10 LOCK!) ====================
        SubjectSequenceChain(
            subjectId = "nahayi_general",
            subjectTitle = "فارسی، دینی، سلامت و هویت (موازی از روز اول!) + زبان (ترتیبی)",
            isStrictlySequential = false,
            chainBadge = "⚡ موازی هم‌زمان از روز اول: دوازدهم و یازدهم با هم جلو می‌روند!",
            explanation = "فارسی ۳ و ۲، دینی ۳ و ۲، سلامت و هویت نیازی به اتمام دهم ندارند! از همان هفته اول همزمان با دهم خوانده می‌شوند تا ۵ دور کامل برای ۲۰ نهایی دوره شوند (فقط زبان انگلیسی از پیش‌نیاز شروع می‌شود).",
            stages = listOf(
                GradeStageSpec(
                    stageNumber = 1, totalStages = 3, shortGradeLabel = "موازی: فارسی ۳ و ۲",
                    bookTitle = "فارسی ۳ دوازدهم (ضریب ۱۱.۰۹) + فارسی ۲ یازدهم (ضریب ۵.۹۵)",
                    startCumulativePage = 0, endCumulativePage = 315,
                    unifiedStudyNote = "موازی از روز اول (منتظر دهم نمی‌مانیم!): در هر پارت فقط ۱ کتاب (فارسی ۳ یا فارسی ۲) باز است — معنی شعر/نثر، لغت و آرایه + حل ۲ سوال امتحان نهایی با کلید.",
                    videoStudyNote = "۱۵ دقیقه آموزش تشریحی فارسی نهایی + ۱۰ دقیقه استراحت چشم + حل نمونه سوال امتحان نهایی با کلید.",
                    unlockHint = "از روز اول باز و فعال در برنامه هفتگی!"
                ),
                GradeStageSpec(
                    stageNumber = 2, totalStages = 3, shortGradeLabel = "موازی: دینی ۳ و ۲ + سلامت/هویت",
                    bookTitle = "دین و زندگی ۳ و ۲ + سلامت و بهداشت + هویت اجتماعی",
                    startCumulativePage = 315, endCumulativePage = 520,
                    unifiedStudyNote = "موازی از روز اول: درس‌های مستقل و بسیار نمره‌آور برای ۲۰ قطعی نهایی خرداد + پوشش همزمان منبع دینی فرهنگیان!",
                    videoStudyNote = "حفظ پیام آیات و کلیدواژه‌ها + حل ۴ سوال تشریحی امتحان نهایی با کلید تصحیح.",
                    unlockHint = "از روز اول باز و فعال در برنامه هفتگی!"
                ),
                GradeStageSpec(
                    stageNumber = 3, totalStages = 3, shortGradeLabel = "زبان: پیش‌نیاز ◀ ۲ ◀ ۳",
                    bookTitle = "زبان انگلیسی (پیش‌نیاز پایه ◀ Vision 2 یازدهم ◀ Vision 3 دوازدهم)",
                    startCumulativePage = 520, endCumulativePage = 690,
                    unifiedStudyNote = "فقط درس زبان انگلیسی ترتیبی است: اول ضمایر و لغات پایه، بعد زبان ۲ یازدهم و زبان ۳ دوازدهم (فقط تشریحی نهایی — تست کنکور ندارد).",
                    videoStudyNote = "۱۵ دقیقه فیلم گرامر پایه زبان + ۱۰ دقیقه استراحت چشم + حفظ ۵ لغت و نمونه سوال نهایی.",
                    unlockHint = "پله‌به‌پله برای ساختن نمره ۱۸ تا ۲۰ نهایی زبان!"
                )
            )
        ),
        SubjectSequenceChain(
            subjectId = "history_geo",
            subjectTitle = "تاریخ و جغرافیا (موازی هم‌زمان: دوازدهم نهایی + یازدهم نهایی + دهم)",
            isStrictlySequential = false,
            chainBadge = "⚡ موازی هم‌زمان از روز اول: دهم + یازدهم + دوازدهم با هم!",
            explanation = "جغرافیا ۳ دوازدهم (ضریب طلایی ۷.۷۱ نهایی درباره مخاطرات و شهر) و تاریخ ۳ دوازدهم (ایران معاصر) هیچ نیازی به اتمام تاریخ باستان دهم ندارند! از همان هفته اول موازی با دهم و یازدهم پیش می‌روند.",
            stages = listOf(
                GradeStageSpec(
                    stageNumber = 1, totalStages = 3, shortGradeLabel = "موازی: دوازدهم نهایی",
                    bookTitle = "جغرافیا ۳ دوازدهم (ضریب ۷.۷۱!) و تاریخ ۳ دوازدهم (ضریب ۵.۳۸)",
                    startCumulativePage = 0, endCumulativePage = 245,
                    unifiedStudyNote = "موازی از روز اول (بدون انتظار برای دهم!): مطالعه دقیق ۴ صفحه کتاب دوازدهم + حل ۳ سوال تشریحی امتحان نهایی برای نمره ۲۰ + تست آموزشی.",
                    videoStudyNote = "مطالعه ۴ صفحه کتاب دوازدهم + حل ۳ سوال تشریحی امتحان نهایی با کلید + تست.",
                    unlockHint = "از روز اول باز و فعال در برنامه هفتگی!"
                ),
                GradeStageSpec(
                    stageNumber = 2, totalStages = 3, shortGradeLabel = "موازی: یازدهم نهایی",
                    bookTitle = "تاریخ ۲ یازدهم (ضریب ۵.۲۴ نهایی قطعی!) و جغرافیا ۲ یازدهم",
                    startCumulativePage = 245, endCumulativePage = 440,
                    unifiedStudyNote = "موازی از روز اول: تاریخ ۲ جزو ۶ درس قطعی نهایی یازدهم نظام قدیم است! مطالعه لقمه ۴ صفحه‌ای + ۲ سوال نهایی + تست.",
                    videoStudyNote = "مطالعه ۴ صفحه یازدهم + خط زمانی + حل سوال تشریحی نهایی و تست.",
                    unlockHint = "از روز اول باز و فعال در برنامه هفتگی!"
                ),
                GradeStageSpec(
                    stageNumber = 3, totalStages = 3, shortGradeLabel = "موازی: پایه دهم",
                    bookTitle = "تاریخ ۱ دهم (ایران و جهان باستان) و جغرافیا ۱ دهم (جغرافیای ایران)",
                    startCumulativePage = 440, endCumulativePage = 620,
                    unifiedStudyNote = "موازی برای کنکور انسانی: مطالعه ۴ صفحه کنار نقشه ایران و خط زمانی + تست آموزشی بدون زمان.",
                    videoStudyNote = "مطالعه ۴ صفحه پایه دهم همراه با نقشه + تست آموزشی.",
                    unlockHint = "از روز اول باز و فعال در برنامه هفتگی!"
                )
            )
        ),
        SubjectSequenceChain(
            subjectId = "psychology",
            subjectTitle = "روان‌شناسی (پایه یازدهم — موازی از روز اول)",
            isStrictlySequential = false,
            chainBadge = "⚡ مستقل تک‌جلدی (یازدهم) • از روز اول همزمان با دهم!",
            explanation = "هیچ پیش‌نیازی در دهم ندارد؛ از روز اول باز است تا با درصد ۸۵٪+ روحیه و ترازت را بسازد.",
            stages = listOf(
                GradeStageSpec(
                    stageNumber = 1, totalStages = 1, shortGradeLabel = "یازدهم (از روز اول)",
                    bookTitle = "روان‌شناسی (پایه یازدهم — تک‌جلدی مستقل)",
                    startCumulativePage = 0, endCumulativePage = 155,
                    unifiedStudyNote = "موازی از روز اول (نقطه قوت تو!): مطالعه دقیق متن کتاب یازدهم + تست کنکور سال‌های اخیر.",
                    videoStudyNote = "مطالعه سریع متن کتاب یازدهم + تست کنکور با تحلیل گزینه‌ها.",
                    unlockHint = "از روز اول باز — آماده ۵ دور مرور!"
                )
            )
        ),
        SubjectSequenceChain(
            subjectId = "economics",
            subjectTitle = "اقتصاد (پایه دهم — موازی از روز اول)",
            isStrictlySequential = false,
            chainBadge = "⚡ مستقل تک‌جلدی (دهم) • از روز اول باز است!",
            explanation = "تک‌کتاب ۱۶۲ صفحه‌ای مستقل با ضریب ۲ که خیلی سریع به درصد بالای ۸۵٪ می‌رسد.",
            stages = listOf(
                GradeStageSpec(
                    stageNumber = 1, totalStages = 1, shortGradeLabel = "دهم (از روز اول)",
                    bookTitle = "اقتصاد (پایه دهم — تک‌جلدی مستقل)",
                    startCumulativePage = 0, endCumulativePage = 162,
                    unifiedStudyNote = "تک‌کتابه سریع‌النتیجه: مطالعه ۴ صفحه متن + حل ۲ مسئله سود و مالیات روی کاغذ + تست آموزشی.",
                    videoStudyNote = "۱۵ دقیقه فیلم حل مسائل اقتصاد + استراحت چشم + حل ۲ مسئله عددی و تست.",
                    unlockHint = "از روز اول باز — آماده ۵ دور مرور!"
                )
            )
        ),
        SubjectSequenceChain(
            subjectId = "farhangian_hoosh",
            subjectTitle = "دفترچه ویژه فرهنگیان (موازی از روز اول)",
            isStrictlySequential = false,
            chainBadge = "⚡ مستقل مهارتی • از روز اول باز است!",
            explanation = "وابسته به پایه دهم نیست و از همان هفته اول هر هفته کار می‌شود.",
            stages = listOf(
                GradeStageSpec(
                    stageNumber = 1, totalStages = 1, shortGradeLabel = "فرهنگیان (از روز اول)",
                    bookTitle = "هوش معلمی (ضریب ۳) + مهارت معلمی استاد قرائتی (ضریب ۲)",
                    startCumulativePage = 0, endCumulativePage = 190,
                    unifiedStudyNote = "برگ برنده تو! حل ۶ تا ۱۰ تست هوش معلمی و موقعیت کلاسی + مطالعه ۳ صفحه مهارت معلمی استاد قرائتی.",
                    videoStudyNote = "حل ۶ تا ۱۰ تست هوش معلمی + مطالعه ۳ صفحه مهارت معلمی + تحلیل.",
                    unlockHint = "از روز اول باز و فعال!"
                )
            )
        )
    )

    fun chainFor(subjectId: String): SubjectSequenceChain? = chains.firstOrNull { it.subjectId == subjectId }

    /**
     * Resolves the active stage for any study block:
     * - If the subject is STRICTLY SEQUENTIAL (Math, Arabic, Fonoon, Logic->Philosophy, Sociology, or English),
     *   it strictly enforces prerequisite/Grade-10 completion before unlocking Grade 11 or 12!
     * - If the subject is PARALLEL / INDEPENDENT OF GRADE 10 (Farsi 3 & 2, Dini 3 & 2, Geo 3, History 3 & 2,
     *   Psychology 11, Salamat 12, Hoviat 12, Economics 10, Farhangian), it runs Grade 11 and Grade 12
     *   SIMULTANEOUSLY alongside Grade 10 from Week 1!
     */
    fun resolveActiveStage(
        subjectId: String,
        pagesRead: Int,
        sliceSize: Int = 5,
        overrideSubName: String? = null
    ): ActiveStageResolution? {
        val chain = chainFor(subjectId) ?: return null
        val safePages = pagesRead.coerceAtLeast(0)

        // 1. Handle PARALLEL multi-grade tracks (nahayi_general & history_geo) where Grade 11 & 12 run alongside Grade 10 from Day 1!
        if (subjectId == "nahayi_general" && !overrideSubName.isNullOrBlank()) {
            // Only English inside nahayi_general needs sequential prerequisite -> 11 -> 12
            if (overrideSubName.contains("زبان")) {
                val isPre = safePages < 35
                val isG11 = safePages in 35..140
                val localStart = ((safePages % 105) + 1).coerceAtMost(100)
                val localEnd = (localStart + sliceSize - 1).coerceAtMost(105)
                val st = GradeStageSpec(
                    stageNumber = if (isPre) 1 else if (isG11) 2 else 3,
                    totalStages = 3,
                    shortGradeLabel = when {
                        isPre -> "پله ۰ از ۳ (پیش‌نیاز زبان از صفر)"
                        isG11 -> "پله ۱ از ۳ (زبان ۲ یازدهم نهایی)"
                        else -> "پله ۲ از ۳ (زبان ۳ دوازدهم نهایی)"
                    },
                    bookTitle = when {
                        isPre -> "پیش‌نیاز زبان از صفر (ضمایر، افعال پایه و ۵ لغت)"
                        isG11 -> "زبان انگلیسی ۲ (Vision 2 • یازدهم نهایی)"
                        else -> "زبان انگلیسی ۳ (Vision 3 • دوازدهم نهایی)"
                    },
                    startCumulativePage = 0,
                    endCumulativePage = 225,
                    unifiedStudyNote = when {
                        isPre -> "قفل زبان ۲ و ۳ تا تسلط بر ضمایر و لغات پایه بسته است! فقط ۵ لغت ساده + ۱ قاعده خیلی آسان (تست کنکور ندارد)."
                        isG11 -> "پله ۱ (یازدهم): حفظ ۶ لغت Vision 2 + گرامر ساده + حل ۲ سوال امتحان نهایی یازدهم."
                        else -> "پله ۲ (دوازدهم): حفظ ۶ لغت Vision 3 + گرامر نهایی دوازدهم + رایتینگ قالب‌دار."
                    },
                    videoStudyNote = "۱۵ دقیقه فیلم گرامر زبان + ۱۰ دقیقه استراحت چشم + حفظ ۵ لغت و حل نمونه سوال نهایی.",
                    unlockHint = "زبان به صورت پله‌به‌پله باز می‌شود."
                )
                return ActiveStageResolution(
                    stage = st,
                    isStrictlySequential = true,
                    bookStartPage = localStart,
                    bookEndPage = localEnd,
                    lockedNextBookName = if (isPre) "زبان ۲ یازدهم" else if (isG11) "زبان ۳ دوازدهم" else null
                )
            }

            // Farsi, Dini, Salamat, Hoviat -> PARALLEL FROM DAY 1 (Grade 12 and Grade 11 both unlocked!)
            val localStart = ((safePages % 120) + 1).coerceAtMost(115)
            val localEnd = (localStart + sliceSize - 1).coerceAtMost(125)
            val parallelStage = when {
                overrideSubName.contains("فارسی ۲") -> GradeStageSpec(
                    1, 1, "موازی یازدهم (از روز اول باز!)",
                    "فارسی ۲ (پایه یازدهم • ۶ درس قطعی نهایی — ضریب ۵.۹۵)",
                    0, 155,
                    "پیشروی موازی با دهم (نیاز به پیش‌نیاز دهم ندارد!): فقط تشریحی — معنی شعر و نثر، لغت، املا و حل ۲ سوال نهایی یازدهم.",
                    "۱۵ دقیقه آموزش تشریحی فارسی ۲ + استراحت چشم + حل ۲ سوال نهایی با کلید.",
                    "موازی با فارسی ۳ دوازدهم پیش می‌رود!"
                )
                overrideSubName.contains("فارسی") -> GradeStageSpec(
                    1, 1, "موازی دوازدهم (از روز اول باز!)",
                    "فارسی ۳ (پایه دوازدهم • بالاترین ضریب نهایی ۱۱.۰۹!)",
                    0, 160,
                    "پیشروی موازی از روز اول (منتظر اتمام دهم نمی‌مانیم!): فقط تشریحی برای ۲۰ نهایی — معنی ابیات، لغت، آرایه و حل ۲ سوال نهایی با کلید.",
                    "۱۵ دقیقه آموزش تشریحی فارسی ۳ دوازدهم + استراحت چشم + حل نمونه سوال نهایی با کلید.",
                    "از روز اول باز است تا ۵ دور کامل تا خرداد دوره شود!"
                )
                overrideSubName.contains("دین و زندگی ۲") || overrideSubName.contains("دینی ۲") -> GradeStageSpec(
                    1, 1, "موازی یازدهم + فرهنگیان (از روز اول!)",
                    "دین و زندگی ۲ (پایه یازدهم • نهایی ضریب ۴.۷۸ + منبع فرهنگیان)",
                    0, 130,
                    "پیشروی موازی از روز اول (مستقل از دهم!): تیرِ دونشان — هم ۲۰ نهایی یازدهم و هم تست تعلیم و تربیت فرهنگیان!",
                    "حفظ پیام آیات دینی ۲ + حل ۳ سوال تشریحی نهایی یازدهم.",
                    "موازی با دینی ۳ دوازدهم پیش می‌رود!"
                )
                overrideSubName.contains("دین") -> GradeStageSpec(
                    1, 1, "موازی دوازدهم (از روز اول باز!)",
                    "دین و زندگی ۳ (پایه دوازدهم • ضریب ۸.۴۷ نهایی — آسان‌ترین ۲۰!)",
                    0, 135,
                    "پیشروی موازی از روز اول (هیچ نیازی به دهم ندارد!): حفظ ارتباط آیه با پیام + حل ۴ سوال تشریحی امتحان نهایی با کلید.",
                    "حفظ ارتباط آیه با پیام در دینی ۳ + حل ۴ سوال تشریحی نهایی دوازدهم.",
                    "از روز اول باز است تا ۵ دور کامل دوره شود!"
                )
                overrideSubName.contains("سلامت") -> GradeStageSpec(
                    1, 1, "موازی دوازدهم (از روز اول باز!)",
                    "سلامت و بهداشت (پایه دوازدهم • فقط نهایی — نمره ۲۰ آسان)",
                    0, 85,
                    "پیشروی موازی (تک‌کتاب مستقل دوازدهم): خط‌کشی نکات سبک زندگی سالم + حل ۳ سوال امتحان نهایی.",
                    "مطالعه متن کتاب سلامت دوازدهم + حل ۳ سوال نهایی با کلید.",
                    "مستقل از پایه دهم و یازدهم!"
                )
                else -> GradeStageSpec(
                    1, 1, "موازی دوازدهم (از روز اول باز!)",
                    "هویت اجتماعی (پایه دوازدهم • فقط نهایی — ۶۰ صفحه)",
                    0, 60,
                    "پیشروی موازی (تک‌کتاب ۶۰ صفحه‌ای مستقل دوازدهم): مرور تعاریف کلیدی + حل ۳ سوال تشریحی نهایی برای نمره ۲۰.",
                    "مرور تعاریف هویت دوازدهم + حل ۳ سوال تشریحی نهایی.",
                    "مستقل از پایه دهم و یازدهم!"
                )
            }
            return ActiveStageResolution(
                stage = parallelStage,
                isStrictlySequential = false,
                bookStartPage = localStart,
                bookEndPage = localEnd,
                lockedNextBookName = null
            )
        }

        if (subjectId == "history_geo" && !overrideSubName.isNullOrBlank()) {
            // History & Geography grades 10, 11, 12 run IN PARALLEL across different days of the week!
            val localStart = ((safePages % 110) + 1).coerceAtMost(104)
            val localEnd = (localStart + sliceSize - 1).coerceAtMost(115)
            val parallelHistGeoStage = when {
                overrideSubName.contains("جغرافیا ۳") -> GradeStageSpec(
                    1, 1, "موازی دوازدهم (از روز اول باز!)",
                    "جغرافیا ۳ (پایه دوازدهم • ضریب طلایی ۷.۷۱ نهایی + کنکور)",
                    0, 105,
                    "پیشروی موازی از روز اول (مدیریت مخاطرات و شهر؛ هیچ نیازی به جغرافیای دهم ندارد!): مطالعه ۴ صفحه + حل ۳ سوال نهایی برای ۲۰ + تست.",
                    "مطالعه ۴ صفحه جغرافیا ۳ دوازدهم + حل ۳ سوال امتحان نهایی با کلید + تست.",
                    "از روز اول باز برای ساختن نمره ۲۰ ضریب ۷.۷۱!"
                )
                overrideSubName.contains("تاریخ ۳") -> GradeStageSpec(
                    1, 1, "موازی دوازدهم (از روز اول باز!)",
                    "تاریخ ۳ (پایه دوازدهم • ایران معاصر — ضریب ۵.۳۸ نهایی + کنکور)",
                    0, 140,
                    "پیشروی موازی از روز اول (تاریخ معاصر مستقل از تاریخ باستان دهم است!): مطالعه داستانی ۴ صفحه + خط زمانی + حل ۳ سوال نهایی و تست.",
                    "مطالعه ۴ صفحه تاریخ ۳ دوازدهم + خط زمانی + ۳ سوال نهایی و تست.",
                    "موازی با پایه یازدهم و دهم پیش می‌رود!"
                )
                overrideSubName.contains("تاریخ ۲") -> GradeStageSpec(
                    1, 1, "موازی یازدهم نهایی (از روز اول باز!)",
                    "تاریخ ۲ (پایه یازدهم • ۶ درس قطعی نهایی ضریب ۵.۲۴ + کنکور)",
                    0, 130,
                    "پیشروی موازی از روز اول: مطالعه ۴ صفحه تاریخ ۲ یازدهم + ۵ کلیدواژه + حل ۲ سوال تشریحی نهایی یازدهم و تست.",
                    "مطالعه ۴ صفحه تاریخ ۲ یازدهم + حل ۲ سوال نهایی و تست.",
                    "موازی با دوازدهم و دهم پیش می‌رود!"
                )
                else -> GradeStageSpec(
                    1, 1, "موازی پایه (دهم و یازدهم)",
                    "جغرافیا ۱ و ۲ و تاریخ ۱ (پایه دهم و یازدهم • کنکور انسانی)",
                    0, 200,
                    "پیشروی موازی پایه در کنار دوازدهم: مطالعه ۴ صفحه کنار نقشه ایران + علامت‌گذاری نکات + تست آموزشی.",
                    "مطالعه ۴ صفحه همراه با نقشه ایران + تست آموزشی.",
                    "موازی با تاریخ ۳ و جغرافیا ۳ دوازدهم!"
                )
            }
            return ActiveStageResolution(
                stage = parallelHistGeoStage,
                isStrictlySequential = false,
                bookStartPage = localStart,
                bookEndPage = localEnd,
                lockedNextBookName = null
            )
        }

        // 2. STRICTLY SEQUENTIAL subjects (Math, Arabic, Fonoon, Logic->Philosophy, Sociology) & single-book subjects
        val stage = chain.stages.firstOrNull { safePages < it.endCumulativePage } ?: chain.stages.last()
        val stageIdx = chain.stages.indexOf(stage)
        val nextLocked = if (chain.isStrictlySequential) chain.stages.getOrNull(stageIdx + 1)?.shortGradeLabel else null

        val localStart = (safePages - stage.startCumulativePage).coerceAtLeast(0) + 1
        val localMax = (stage.endCumulativePage - stage.startCumulativePage).coerceAtLeast(10)
        val clampedStart = localStart.coerceAtMost(localMax)
        val clampedEnd = (clampedStart + sliceSize - 1).coerceAtMost(localMax)

        return ActiveStageResolution(
            stage = stage,
            isStrictlySequential = chain.isStrictlySequential,
            bookStartPage = clampedStart,
            bookEndPage = clampedEnd,
            lockedNextBookName = nextLocked
        )
    }

    fun formatStageTitle(res: ActiveStageResolution): String {
        val pageText = "صفحه ${PersianUtils.toPersianDigits(res.bookStartPage)} تا ${PersianUtils.toPersianDigits(res.bookEndPage)}"
        return "${res.stage.bookTitle} • $pageText"
    }
}
