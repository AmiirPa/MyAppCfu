package com.example.data.curriculum

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.SubjectArabicColor
import com.example.ui.theme.SubjectAroozColor
import com.example.ui.theme.SubjectEnglishColor
import com.example.ui.theme.SubjectFarhangianColor
import com.example.ui.theme.SubjectFonoonColor
import com.example.ui.theme.SubjectMathColor
import com.example.ui.theme.SubjectPhilosophyColor

data class SubjectMeta(
    val id: String,
    val shortTitle: String,
    val title: String,
    val subtitle: String,
    val konkoorCoefficient: String,
    val targetForZeroStudent: String,
    val color: Color,
    val zeroReassurance: String
)

data class ZeroStep(
    val stepNumber: Int,
    val title: String,
    val simpleExplanation: String,
    val visualDiagramText: String = "",
    val memoryTrick: String = ""
) {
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

/** پایه‌ی تحصیلی. SUB_ZERO یعنی «زیر صفر» (پیش‌نیاز/مبانی). (گام ۱ fix-plan) */
enum class Grade(val label: String) {
    SUB_ZERO("زیر صفر"),
    G1("اول"), G2("دوم"), G3("سوم"), G4("چهارم"), G5("پنجم"), G6("ششم"),
    G7("هفتم"), G8("هشتم"), G9("نهم"),
    G10("دهم"), G11("یازدهم"), G12("دوازدهم");

    val number: Int get() = ordinal
}

data class GradeEditionSpec(
    val printYear: String,
    val academicYear: String
)

/**
 * سال چاپ و سال تحصیلی رسمی کتاب درسی متناظر برای داوطلب کنکور ۱۴۰۶ در هر پایه (اول تا دوازدهم):
 * دوازدهم ۱۴۰۵، یازدهم ۱۴۰۴، دهم ۱۴۰۳، نهم ۱۴۰۲، هشتم ۱۴۰۱، هفتم ۱۴۰۰، ... اول ۱۳۹۴.
 */
fun Grade.konkoor1406EditionSpec(): GradeEditionSpec = when (this) {
    Grade.G1 -> GradeEditionSpec("۱۳۹۴", "۱۳۹۴–۱۳۹۵")
    Grade.G2 -> GradeEditionSpec("۱۳۹۵", "۱۳۹۵–۱۳۹۶")
    Grade.G3 -> GradeEditionSpec("۱۳۹۶", "۱۳۹۶–۱۳۹۷")
    Grade.G4 -> GradeEditionSpec("۱۳۹۷", "۱۳۹۷–۱۳۹۸")
    Grade.G5 -> GradeEditionSpec("۱۳۹۸", "۱۳۹۸–۱۳۹۹")
    Grade.G6 -> GradeEditionSpec("۱۳۹۹", "۱۳۹۹–۱۴۰۰")
    Grade.G7 -> GradeEditionSpec("۱۴۰۰", "۱۴۰۰–۱۴۰۱")
    Grade.G8 -> GradeEditionSpec("۱۴۰۱", "۱۴۰۱–۱۴۰۲")
    Grade.G9 -> GradeEditionSpec("۱۴۰۲", "۱۴۰۲–۱۴۰۳")
    Grade.G10 -> GradeEditionSpec("۱۴۰۳", "۱۴۰۳–۱۴۰۴")
    Grade.G11 -> GradeEditionSpec("۱۴۰۴", "۱۴۰۴–۱۴۰۵")
    Grade.G12 -> GradeEditionSpec("۱۴۰۵", "۱۴۰۵–۱۴۰۶")
    Grade.SUB_ZERO -> GradeEditionSpec("۱۳۹۴–۱۴۰۲", "اول تا نهم")
}

/** نوع محتوا داخل یک فصل. (گام ۱ fix-plan) */
enum class SectionType(val label: String) {
    LESSON("درس‌نامه"),
    NOTES("نکته و جمع‌بندی"),
    TEST("تست"),
    REVIEW("مرور"),
    METHOD("روش مطالعه")
}

data class GlossaryItem(val term: String, val meaning: String)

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
    val miniCheck: MiniCheckQuestion,
    // ── ساختار سلسله‌مراتبی (گام ۱ fix-plan؛ در خط لولهٔ FlashcardAndQuizBank پر می‌شود) ──
    val grade: Grade = Grade.SUB_ZERO,
    val bookTitle: String = "",
    val chapterNumber: Int = 0,
    val chapterTitle: String = "",
    val sectionNumber: Int = 0,
    val sectionType: SectionType = SectionType.LESSON,
    val keyPoints: List<String> = emptyList(),
    val examTraps: List<String> = emptyList(),
    val glossary: List<GlossaryItem> = emptyList()
) {
    @Transient internal var cachedNormalizedSubjectId: String? = null
    @Transient internal var cachedSubcategoryFolder: Pair<Int, String>? = null
    @Transient internal var cachedPrerequisiteStepOrder: Int = Int.MIN_VALUE

    /**
     * کلید مرتب‌سازی از ساختار: پایه → فصل → بخش → نوع محتوا.
     * ضریب‌ها با بیشینه‌ی واقعی (۱۰۲ درس در یک فصل) سازگارند: sectionNumber تا
     * ۱۰۲ می‌رسد و chapterNumber تا ۲۰؛ پس هیچ هم‌پوشانی‌ای نیست.
     */
    val sortKey: Int
        get() = grade.number * 100_000_000 +
                chapterNumber * 1_000_000 +
                sectionNumber * 10 +
                sectionType.ordinal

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
        // ── دروس تخصصی کنکور انسانی + امتحان نهایی (به ترتیب ضریب رسمی کنکور ۱۴۰۶) ──
        SubjectMeta(
            id = "fonoon",
            shortTitle = "علوم و فنون ادبی",
            title = "علوم و فنون ادبی ۱، ۲ و ۳",
            subtitle = "تاریخ ادبیات، سبک‌شناسی، آرایه‌های ادبی و عروض و قافیه (دهم تا دوازدهم)",
            konkoorCoefficient = "ضریب ۸ کنکور انسانی ۱۴۰۶ + امتحان نهایی ۱۱ و ۱۲",
            targetForZeroStudent = "هدف قطعی: نمره کامل نهایی و درصد بالای ۸۰ کنکور",
            color = SubjectFonoonColor,
            zeroReassurance = "تاریخ ادبیات، سبک‌شناسی، عروض و آرایه‌ها را با الگوهای چشمی و مفهومی یاد می‌گیری."
        ),
        SubjectMeta(
            id = "math",
            shortTitle = "ریاضی و آمار",
            title = "ریاضی و آمار ۱، ۲ و ۳",
            subtitle = "ریاضی و آمار ۱، ۲ و ۳ انسانی: معادله، تابع، آمار، احتمال و دنباله‌ها",
            konkoorCoefficient = "ضریب ۶ کنکور انسانی ۱۴۰۶ + امتحان نهایی ۱۱ و ۱۲",
            targetForZeroStudent = "هدف قطعی: تسلط کامل از پایه تا سوالات تستی و تشریحی",
            color = SubjectMathColor,
            zeroReassurance = "از مفاهیم پایه اول ابتدایی و بدون فرمول‌های سخت، تمام تیپ‌های سوال را یاد می‌گیری!"
        ),
        SubjectMeta(
            id = "arabic",
            shortTitle = "عربی",
            title = "عربی ۱، ۲ و ۳ (انسانی)",
            subtitle = "عربی ۱، ۲ و ۳ انسانی: ترجمه و تعریب، ثلاثی مزید، مشتقات، اعراب، حال، تمییز و استثناء",
            konkoorCoefficient = "ضریب ۵ کنکور انسانی ۱۴۰۶ + امتحان نهایی ۱۱ و ۱۲",
            targetForZeroStudent = "هدف قطعی: تسلط کامل از پایه هفتم تا کنکور و نهایی",
            color = SubjectArabicColor,
            zeroReassurance = "با تمرکز بر نشانه‌های کلیدی از پایه، در کوتاه‌ترین زمان به سوالات عربی پاسخ بده."
        ),
        SubjectMeta(
            id = "philosophy",
            shortTitle = "فلسفه و منطق",
            title = "فلسفه و منطق (منطق دهم + فلسفه ۱ و ۲)",
            subtitle = "منطق دهم (مفهوم، قضیه، استدلال و مغالطه) + چیستی فلسفه، معرفت‌شناسی، اصالت وجود، علیت و مکاتب فلسفی",
            konkoorCoefficient = "ضریب ۵ کنکور انسانی ۱۴۰۶ + امتحان نهایی ۱۱ و ۱۲",
            targetForZeroStudent = "هدف قطعی: تسلط بر منطق و درک عمیق مسائل هستی‌شناسی و نمره ۲۰ نهایی",
            color = SubjectPhilosophyColor,
            zeroReassurance = "سیر اندیشه فیلسوفان را با مقایسه‌های روشن و دسته‌بندی‌شده فرا بگیر."
        ),
        SubjectMeta(
            id = "sociology",
            shortTitle = "جامعه‌شناسی",
            title = "جامعه‌شناسی ۱، ۲ و ۳",
            subtitle = "کنش اجتماعی، جهان‌های فرهنگی، هویت و نظام نوین جهانی",
            konkoorCoefficient = "ضریب ۵ کنکور انسانی ۱۴۰۶ + امتحان نهایی ۱۱ و ۱۲",
            targetForZeroStudent = "هدف قطعی: درک مفهومی متن کتاب و نمره ۲۰ نهایی",
            color = Color(0xFF0D9488),
            zeroReassurance = "تمام اصطلاحات جامعه‌شناسی را با مثال‌های ملموس جامعه و زندگی یاد می‌گیری."
        ),
        SubjectMeta(
            id = "history",
            shortTitle = "تاریخ",
            title = "تاریخ ۱، ۲ و ۳",
            subtitle = "ایران و جهان باستان، تاریخ اسلام و ایران، و تاریخ معاصر",
            konkoorCoefficient = "ضریب ۵ کنکور انسانی ۱۴۰۶ (مشترک با جغرافیا) + امتحان نهایی ۱۱ و ۱۲",
            targetForZeroStudent = "هدف قطعی: تسلط بر خط زمانی رویدادها، سلسله‌ها و پیمان‌ها",
            color = Color(0xFFD97706),
            zeroReassurance = "رویدادها را بر محور زمان پیوسته و با جداول منظم به خاطر بسپار."
        ),
        SubjectMeta(
            id = "geography",
            shortTitle = "جغرافیا",
            title = "جغرافیای ۱، ۲ و ۳",
            subtitle = "جغرافیای ایران، جغرافیای ناحیه‌ای و جغرافیای کاربردی",
            konkoorCoefficient = "ضریب ۵ کنکور انسانی ۱۴۰۶ (مشترک با تاریخ) + امتحان نهایی ۱۱ و ۱۲",
            targetForZeroStudent = "هدف قطعی: یادگیری کامل نقشه‌ها، نمودارها و مسائل مقیاس",
            color = Color(0xFFEA580C),
            zeroReassurance = "مفاهیم محیطی، زیست‌بوم‌ها و عوارض زمین را با نقشه‌های واضح مرور کن."
        ),
        SubjectMeta(
            id = "psychology",
            shortTitle = "روان‌شناسی",
            title = "روان‌شناسی پایه یازدهم",
            subtitle = "رشد، احساس و ادراک، حافظه، تفکر، تصمیم‌گیری، انگیزش و سلامت روان",
            konkoorCoefficient = "ضریب ۲ کنکور انسانی ۱۴۰۶ + امتحان نهایی یازدهم",
            targetForZeroStudent = "هدف قطعی: تسلط ۱۰۰٪ بر ۸ درس کتاب درسی",
            color = Color(0xFF0891B2),
            zeroReassurance = "شیرین‌ترین درس کنکور را با کاربردهای روزمره و سناریوهای واقعی بیاموز."
        ),
        SubjectMeta(
            id = "economics",
            shortTitle = "اقتصاد",
            title = "اقتصاد پایه دهم",
            subtitle = "مفاهیم بازار، عرضه و تقاضا، پول و بانک، تورم و مالیات و حل مسائل",
            konkoorCoefficient = "ضریب ۲ کنکور انسانی ۱۴۰۶",
            targetForZeroStudent = "هدف قطعی: حل سریع مسائل محاسباتی و تست‌های مفهومی",
            color = Color(0xFF059669),
            zeroReassurance = "روش‌های گام‌به‌گام برای مسائل مالیات، دهک‌ها و ارزش افزوده بدون سردرگمی."
        ),

        // ── دروس عمومی امتحان نهایی (۶۰٪ سوابق تحصیلی پایه‌های ۱۱ و ۱۲) ──
        SubjectMeta(
            id = "farsi",
            shortTitle = "فارسی",
            title = "فارسی ۱، ۲ و ۳",
            subtitle = "فارسی دهم (چاپ ۱۴۰۳)، یازدهم (چاپ ۱۴۰۴) و دوازدهم (چاپ ۱۴۰۵): دستور، واژه، املا و سه قلمرو",
            konkoorCoefficient = "بیشترین ضریب در امتحانات نهایی (۶۰٪ سوابق تحصیلی)",
            targetForZeroStudent = "هدف: نمرهٔ ۲۰ امتحان نهایی فارسی ۳ و درصد بالای کنکور",
            color = Color(0xFFBE185D),
            zeroReassurance = "نقش‌های دستوری، ساختمان واژه، املا و سه قلمرو هر درس، به ترتیب کتاب."
        ),
        SubjectMeta(
            id = "dini",
            shortTitle = "دین و زندگی",
            title = "دین و زندگی ۱، ۲ و ۳ جامع (دهم ۱۴۰۳، یازدهم ۱۴۰۴، دوازدهم ۱۴۰۵)",
            subtitle = "آموزش خط‌به‌خط تمام دروس دینی ۱۰، ۱۱ و ۱۲ انسانی + بانک پیام آیات، توحید ذاتی/صفاتی/افعالی/عملی، قضا و قدر و معاد",
            konkoorCoefficient = "دومین ضریب بزرگ نهایی (۶۰٪ سوابق) + دفترچه اختصاصی فرهنگیان",
            targetForZeroStudent = "هدف قطعی: نمره ۲۰ نهایی دینی و ۱۰۰٪ تست‌های دینی فرهنگیان ۱۴۰۶",
            color = Color(0xFF15803D),
            zeroReassurance = "تک‌تک آیات عربی کتاب دینی دهم، یازدهم و دوازدهم را با ۱ کلیدواژهٔ رنگی به مفهوم فارسی‌اش قفل کرده‌ایم!"
        ),
        SubjectMeta(
            id = "english",
            shortTitle = "زبان انگلیسی",
            title = "زبان انگلیسی ۱، ۲ و ۳ (Vision)",
            subtitle = "Vision 1، 2 و 3 (دهم تا دوازدهم): گرامر، واژگان، کلوزتست و درک مطلب",
            konkoorCoefficient = "تأثیر مستقیم و بالا در سوابق تحصیلی امتحانات نهایی ۱۱ و ۱۲",
            targetForZeroStudent = "هدف: نمرهٔ ۲۰ امتحان نهایی و درصد بالای کنکور",
            color = SubjectEnglishColor,
            zeroReassurance = "گرامر و واژگان هر درس Vision با مثال‌های روشن."
        ),

        // ── درس عمومی فقط امتحان نهایی دوازدهم انسانی (سوابق تحصیلی) ──
        SubjectMeta(
            id = "general_humanities",
            shortTitle = "سلامت و بهداشت ۱۲",
            title = "سلامت و بهداشت دوازدهم (چاپ ۱۴۰۵ ویژه امتحان نهایی)",
            subtitle = "صفحه ۰ تا آخر سلامت و بهداشت ۱۲: ابعاد سلامت، تغذیه و فرمول BMI، بیماری‌های واگیر و غیرواگیر، بهداشت روان، اعتیاد و کمک‌های اولیه",
            konkoorCoefficient = "امتحان نهایی دوازدهم (تأثیر مستقیم در ۶۰٪ سوابق تحصیلی)",
            targetForZeroStudent = "هدف قطعی: نمره ۲۰ کامل در امتحان نهایی سلامت و بهداشت دوازدهم",
            color = Color(0xFF0284C7),
            zeroReassurance = "از فرمول نمایه توده بدنی (BMI) تا جدول بیماری‌ها و سوالات قطعی امتحان نهایی سلامت و بهداشت را در کمترین زمان جمع‌بندی کن."
        ),

        // ── منابع اختصاصی کنکور دانشگاه فرهنگیان ۱۴۰۶ ──
        SubjectMeta(
            id = "farhangian",
            shortTitle = "منابع فرهنگیان",
            title = "منابع اختصاصی دانشگاه فرهنگیان ۱۴۰۶ (قرائتی، هوش و مصاحبه)",
            subtitle = "صفحه ۰ تا آخر مهارت‌های معلمی استاد قرائتی + سند تحول بنیادین + هوش و استعداد معلمی + سناریوهای کانون ارزیابی و مصاحبه",
            konkoorCoefficient = "دفترچه اختصاصی کنکور فرهنگیان ۱۴۰۶ + مصاحبه گزینش",
            targetForZeroStudent = "هدف قطعی: قبولی قطعی در دانشگاه فرهنگیان ۱۴۰۶ از رشته انسانی",
            color = SubjectFarhangianColor,
            zeroReassurance = "همه منابع دفترچه اختصاصی فرهنگیان (قرائتی، هوش معلمی، دینی) و سوالات واقعی کانون ارزیابی و مصاحبه حضوری آماده است."
        )
    )

    /** دروس رسمی کنکور انسانی ۱۴۰۶، امتحان نهایی دوازدهم انسانی و فرهنگیان (فقط پایه‌های ۱۰ تا ۱۲). */
    val officialExamSubjectIds: Set<String> = setOf(
        "fonoon", "math", "arabic", "philosophy", "sociology",
        "history", "geography", "psychology", "economics",
        "farsi", "dini", "english",
        "general_humanities",
        "farhangian"
    )

    /** فهرست کامل دروس مجاز برنامه (v7: فقط کنکور انسانی، نهایی و فرهنگیان؛ دروس دبستان و متوسطهٔ اول حذف شدند). */
    val allowedCatalogSubjectIds: Set<String> = subjects.map { it.id }.toSet()

    /**
     * Explicit fallback for ids with no catalog entry (e.g. "all", typos
     * in stored data). It is deliberately NOT a real subject: it must never be
     * rendered as a subject's lessons (previously every unknown id silently
     * rendered as Math, the first entry). Callers display its title/color as-is;
     * none of them can produce a valid lesson list for it, which is the honest
     * outcome for an unknown id.
     */
    val unknownSubject = SubjectMeta(
        id = "unknown",
        shortTitle = "رشته ناشناخته",
        title = "رشته ناشناخته (شناسه نامعتبر)",
        subtitle = "شناسه این رشته در فهرست دروس برنامه وجود ندارد.",
        konkoorCoefficient = "—",
        targetForZeroStudent = "—",
        color = Color(0xFF64748B),
        zeroReassurance = "این رشته در برنامه تعریف نشده است؛ لطفاً از فهرست دروس یک رشته معتبر انتخاب کنید."
    )

    private val subjectsById: Map<String, SubjectMeta> = subjects.associateBy { it.id }

    fun getSubjectById(id: String): SubjectMeta {
        val mappedId = when (id) {
            "history_geo" -> "history"
            "social_psych_econ" -> "sociology"
            "arooz" -> "fonoon"
            "logic" -> "philosophy"
            else -> id
        }
        return subjectsById[mappedId] ?: unknownSubject
    }
}

fun ZeroLesson.normalizedSubjectId(): String {
    cachedNormalizedSubjectId?.let { return it }
    val resolved = com.example.data.catalog.SubjectAssignmentFixes.overrides[id] ?: computeNormalizedSubjectId()
    cachedNormalizedSubjectId = resolved
    return resolved
}

private fun ZeroLesson.computeNormalizedSubjectId(): String = when (id) {
    // Logic lessons — now part of "philosophy" (فلسفه و منطق, one exam subject)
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

    // History lessons separated into "history"
    "hist_01_grade10_1403",
    "hist_02_grade11_1404",
    "hist_03_grade12_1405",
    "hist_04_treaties_kings_konkoor_tables" -> "history"

    // Geography lessons separated into "geography"
    "geo_01_grade10_1403",
    "geo_10_ch1_location_topography_climate_rivers",
    "geo_10_ch3_economy_transport_borders",
    "geo_02_grade11_1404",
    "geo_11_ch1_regions_biomes_culture",
    "geo_11_ch3_case_studies_sw_asia_europe",
    "geo_03_grade12_1405",
    "geo_12_ch1_applied_geography_hazards" -> "geography"

    // Sociology lessons separated into "sociology"
    "soc_01_grade10_1403_complete",
    "soc_01b_grade10_identity_mobility_control",
    "soc_10_ch1_human_social_action",
    "soc_10_ch2_culture_layers_values",
    "soc_02_grade11_1404_complete",
    "soc_02b_grade11_west_islam_modernity",
    "soc_11_ch1_cultural_world_globalization",
    "soc_03_grade12_1405_complete",
    "soc_12_ch1_three_approaches_social_sciences" -> "sociology"

    // Psychology lessons separated into "psychology"
    "psych_01_grade11_1404_complete",
    "psych_02_sensation_memory_forgetting" -> "psychology"

    // Economics lessons separated into "economics"
    "econ_01_grade10_1403_complete",
    "econ_02_math_problems_shortcuts_100",
    "econ_03_gdp_inflation_unemployment_budget" -> "economics"

    // Din o Zendegi 1, 2, 3 separated into "dini"
    "dini_01_grade10_1403_complete",
    "dini_10_ch1_purpose_creation_theology",
    "dini_10_ch3_friendship_ethics_society",
    "dini_02_grade11_1404_complete",
    "dini_11_ch1_divine_guidance_quran_prophet",
    "dini_11_ch3_imams_life_ghaybat_velayat",
    "dini_03_grade12_1405_complete",
    "far_05_dini_farhangian_ensani",
    "far_08_dini_complete_10_11_12_1406" -> "dini"

    // Farsi 1, 2, 3 separated into "farsi"
    "far_09_farsi_grammar_1_to_12_1406",
    "farsi_02_vocab_spelling_3_realms",
    "farsi_10_ch2_literary_intellectual_realms",
    "farsi_12_ch1_syntax_noun_phrase_realms",
    "farsi_12_ch2_final_exam_vocab_spelling_authors" -> "farsi"

    // Negaresh 1, 2, 3 separated into "negaresh"

    // Social Identity 12 separated into "social_identity"

    // Health & Hygiene 12 in "general_humanities"
    "gen_01_salamat_grade12_1405",
    "salamat_01_health_dimensions_nutrition_bmi",
    "salamat_master_grade12_final20" -> "general_humanities"

    // Media Literacy 10, Environment 11, Family Management 12 in "media_environment"
    "far_10_remaining_humanities_books_10_11_12" -> "farhangian"

    // Modern Learning Methods & Konkoor Strategies in "study_methods"

    else -> when {
        id.startsWith("math_") -> "math"
        id.startsWith("fonoon_") -> "fonoon"
        id.startsWith("arooz") -> "fonoon"
        id.startsWith("arozero") -> "fonoon"
        id.startsWith("soc_") -> "sociology"
        id.startsWith("psych_") -> "psychology"
        id.startsWith("econ_") -> "economics"
        id.startsWith("phil_") || id.startsWith("philo_") -> "philosophy"
        id.startsWith("logic") -> "philosophy"
        id.startsWith("found1406-logic") -> "philosophy"
        id.startsWith("phil-logic") -> "philosophy"
        id.startsWith("hist_") -> "history"
        id.startsWith("geo_") -> "geography"
        id.startsWith("arabic_") -> "arabic"
        id.startsWith("eng_") -> "english"
        id.startsWith("dini_") -> "dini"
        id.startsWith("farsi_") -> "farsi"
        id.startsWith("negaresh_") -> "negaresh"
        id.startsWith("salamat_") -> "general_humanities"
        id.startsWith("resaneh_") || id.startsWith("mohit_") || id.startsWith("family_") -> "media_environment"
        id.startsWith("study_") -> "study_methods"
        id.startsWith("far_") -> "farhangian"
        else -> when (subjectId) {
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

/** Whether this lesson is a منطق lesson (by id). Logic now lives under the philosophy subject (فلسفه و منطق), so the subject id alone no longer identifies it. */
fun ZeroLesson.isLogicLesson(): Boolean {
    if (id.startsWith("logic") || id.startsWith("found1406-logic")) return true
    if (id.startsWith("phil-logic-practice-07") || id.startsWith("phil-logic-practice-08") || id.startsWith("phil-logic-practice-09")) return true
    return id in setOf(
        "phil_00_khodemoni_logic_10_complete",
        "phil_01_logic_concepts_five_universals",
        "phil_02_logic_propositions_square",
        "phil_03_logic_syllogisms_fallacies",
        "philo_01_logic_concepts_definitions",
        "philo_02_logic_propositions_square",
        "philo_03_logic_syllogism_conditional"
    )
}

/** Whether this lesson is an عروض lesson (by id). Arooz now lives under the fonoon subject (علوم و فنون ادبی), so the subject id alone no longer identifies it. */
fun ZeroLesson.isAroozLesson(): Boolean =
    id.startsWith("arooz") || id.startsWith("arozero")

/**
 * Organizes every lesson into its official Textbook / Level Subcategory Folder
 * with verified textbook edition years for the Konkoor 1406 cohort:
 * - Grade 10: چاپ ۱۴۰۳ (سال تحصیلی ۱۴۰۳-۱۴۰۴)
 * - Grade 11: چاپ ۱۴۰۴ (سال تحصیلی ۱۴۰۴-۱۴۰۵)
 * - Grade 12: چاپ ۱۴۰۵ (سال تحصیلی ۱۴۰۵-۱۴۰۶)
 */
fun ZeroLesson.subcategoryFolder(): Pair<Int, String> {
    cachedSubcategoryFolder?.let { return it }
    FarhangianBookIndex1406.folder(id)?.let { cachedSubcategoryFolder = it; return it }
    val resolved = PhiloMathBookIndex1406.folder(id) ?: computeSubcategoryFolder()
    cachedSubcategoryFolder = resolved
    return resolved
}

private fun ZeroLesson.computeSubcategoryFolder(): Pair<Int, String> = when (id) {
    // 1. Math & Statistics (ریاضی و آمار ۱، ۲ و ۳ انسانی + پایه اول تا نهم)
    "math0-01-counting-place-value",
    "math0-02-multiplication-table",
    "math0-03-order-of-operations" -> 1 to "📘 پایه اول ابتدایی تا نهم — مبانی محاسبات، مجموعه اعداد و کسرها"

    "math_02_equations",
    "math_03_radicals_powers",
    "math_04_functions_domain",
    "math_06_statistics_dispersion",
    "math_09_statistics_percentiles",
    "math_10_ch4_data_display",
    "math_03_functions" -> 2 to "📗 پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — کتاب ریاضی و آمار ۱"
    "math0-04-inverse-function" -> 2 to "📗 پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — کتاب ریاضی و آمار ۱"

    "math_08_logic_propositions",
    "math_11_grade11_functions_exponential",
    "math_07_grade12_regression_time_series",
    "math_05_logic_stats_prob",
    "math_05c_grade11_functions_indices" -> 3 to "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — کتاب ریاضی و آمار ۲"

    "math_07_combinatorics_probability",
    "math_10_conditional_probability",
    "math_05_sequences_arithmetic",
    "math_05d_sequences_arithmetic_deep",
    "math_05e_sequences_geometric_deep",
    "math_12_konkoor_80_percent_shortcuts",
    "math_04_sequences",
    "math_05b_counting_permutations_combinations",
    "math_06_grade12_normal_conditional_probability",
    "math_ultra_fast_techniques",
    "math-gap-12-exponential-radical-equations",
    "math-gap-12-variance-applied",
    "site-sub-01" -> 4 to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — کتاب ریاضی و آمار ۳"
    "math0-05-probability-rules" -> 4 to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — کتاب ریاضی و آمار ۳"

    // 2. Arabic (عربی، زبان قرآن ۱، ۲ و ۳ اختصاصی انسانی + پایه هفتم تا نهم)
    "arabic_01_word_types_pronouns",
    "arabic_00_seventh_grade_sigha",
    "ar-zero-07",
    "ar-zero-08",
    "ar-zero-09",
    "arabic_01b_numbers_time_nouns" -> 1 to "📘 پایه هفتم تا نهم (از زیرِ صفر به زبان خودمونی) — حرکات، اسم و فعل، ضمایر و ۱۴ صیغه"
    "ar0-01",
    "ar0-02",
    "ar0-03",
    "ar0-04",
    "ar0-05" -> 1 to "📘 پایه هفتم تا نهم (از زیرِ صفر به زبان خودمونی) — حرکات، اسم و فعل، ضمایر و ۱۴ صیغه"

    "arabic_01_sigha_fingerprint",
    "arabic_step06_all_8_abwab_master_table",
    "arabic_02_verbs_abwab",
    "arabic_02_feal_bab_majhool",
    "ar1406-01-word-types-sigha",
    "ar1406-02-past-present-tenses",
    "ar1406-03-mujarrad-mazeed-1",
    "ar1406-04-mazeed-2",
    "ar1406-05-lesson5-nominal-sentence",
    "ar1406-06-lesson5-verbal-sentence",
    "ar-gap-majhul-madi",
    "ar-gap-majhul-mudare",
    "ar-gap-naeb-fael",
    "ar10-06-lesson6-majhool-naeb-fael",
    "ar10-07-lesson7-moshtaghat",
    "gap-ar-01" -> 2 to "📗 پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — کتاب عربی، زبان قرآن ۱"

    "arabic_02b_derived_nouns_qaleb",
    "arabic_11_ch1_tafzeel_makan_zaman",
    "arabic_11_ch2_shart_and_naqeseh",
    "arabic_11_ch3_moqarabeh_vasfiyeh_huruf",
    "gap3-ar-esm-fael",
    "gap3-ar-esm-makan",
    "gap3-ar-esm-tafdil",
    "gap3-ar-afal-naqesa",
    "arabic_03b_grade11_shart_naqeseh_vasf" -> 3 to "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — کتاب عربی، زبان قرآن ۲"

    "arabic_03_grade12_rules",
    "arabic_03_mansoobat_grade12",
    "arabic_04_grade12_istisna_hasr_hal",
    "arabic_step11_mansoobat_estisna_monada_table",
    "arabic_05_konkoor_translation_keys",
    "arabic_06_konkoor_100_tables_and_traps",
    "arabic_04_mnemonics_final20",
    "arabic_ultra_fast_techniques",
    "arabic_visual_persian_mastery",
    "ar12-01-lesson1-la-nafy-jins",
    "ar12-02-lesson2-hal",
    "ar12-03-lesson3-istithna-tamyiz",
    "ar-tip-01",
    "ar-tip-02",
    "ar-tip-03",
    "ar-tip-04",
    "ar-tip-05",
    "ar-tip-06",
    "ar12-04-lesson4-5-monada-mafoul-ialal",
    "ar12-05-lesson5-monada",
    "ar12-06-lesson6-ialal-tahlil-sarfi",
    "gap2-ar-tamyiz",
    "gap2-ar-la-nafy-jins",
    "site-sub-02" -> 4 to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — کتاب عربی، زبان قرآن ۳ و جمع‌بندی ۱۰۰٪"

    // 3. English (Prospect 1-3 & Vision 1, 2, 3)
    "english_01_sentence_zero",
    "english_00_seventh_grade_abc" -> 1 to "📘 پایه هفتم تا نهم (از زیرِ صفر) — معنی کلمات گرامری (Verb، Subject...) و جمله‌سازی پایه"
    "en0-present-continuous",
    "en0-present-perfect",
    "en0-articles",
    "en0-modals",
    "en0-irregular-verbs" -> 1 to "📘 پایه هفتم تا نهم (از زیرِ صفر) — معنی کلمات گرامری (Verb، Subject...) و جمله‌سازی پایه"

    "english_01_tenses_modals",
    "english_01b_nouns_comparatives_adjectives",
    "english_10_vision1_lesson1_saving_nature",
    "english_10_vision1_lesson2_wonders_creation",
    "english_10_vision1_lesson3_value_knowledge",
    "eng1406-04-vision1-traveling" -> 2 to "📗 پایه دهم (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — کتاب Vision 1 کامل"

    "english_01c_gerund_infinitive_conjunctions",
    "english_11_vision2_lesson1_healthy_lifestyle",
    "english_11_vision2_lesson2_gerund_infinitive",
    "english_11_vision2_lesson3_culture_and_art" -> 3 to "📙 پایه یازدهم (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — کتاب Vision 2 کامل"

    "english_02_grade12_grammar",
    "english_04_tag_questions_condition_passive",
    "english_step11_passive_conditionals_relative_tags",
    "english_03_grade12_reading_cloze_vocab",
    "english_05_konkoor_100_master_tables",
    "english_06_full_vocab_7_to_12_konkoor",
    "english_full_nahaee_konkoor",
    "english_full_persian_mastery",
    "eng1406-01-vision3-appreciation",
    "eng1406-02-vision3-look-it-up",
    "eng1406-03-vision3-renewable-energy" -> 4 to "📕 پایه دوازدهم (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — کتاب Vision 3 + بانک کامل لغات هفتم تا دوازدهم"

// 4. Arooz & Prosody (موسیقی شعر و قافیه — علوم و فنون ۱، ۲ و ۳)
    "arooz_00_clapping_zero",
    "arooz_01_syllables_zero",
    "arooz_02_cutting_u_dash" -> 1 to "📘 پیش‌نیاز از منفی صفر — آموزش پله‌به‌پله تمام ۲۴ آرایه ادبی و مبانی عروض"

    "arooz_04_ghafieh_rules",
    "arooz_02_ghafieh_radif",
    "arooz0-khafif",
    "arooz0-radif",
    "arooz0-ghafieh-letters" -> 1 to "📘 پیش‌نیاز از منفی صفر — آموزش پله‌به‌پله تمام ۲۴ آرایه ادبی و مبانی عروض"

    "arooz_10_ch1_syllables_and_script",
    "arooz_10_ch2_ghafieh_tabsareha" -> 2 to "📗 پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — علوم و فنون ادبی ۱ کامل (درس ۱ تا ۱۲)"

    "arooz_00_bahr_barcode",
    "arooz_03_samaei_rhythms",
    "arooz_03_meters_samaei",
    "arooz_11_lesson3_vocal_bases",
    "arooz_11_lesson6_hamsan_meters",
    "arooz_11_ch2_nahamsan_meters",
    "arooz_04_mnemonics_mastery" -> 3 to "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — علوم و فنون ادبی ۲ کامل (درس ۱ تا ۱۲)"

    "arooz_03b_poetic_licenses",
    "arooz_05_all_16_konkoor_meters",
    "arooz_06_konkoor_100_speed_scansion",
    "arooz_fonoon_ultra_fast_techniques",
    "arooz_master_complete_100",
    "arooz12-01-dowri",
    "arooz12-02-meters12",
    "arooz12-03-licenses",
    "arooz12-04-ghafieh-advanced",
    "arooz-quick-01",
    "arooz-quick-02",
    "arooz-quick-03",
    "arooz-quick-04",
    "arooz-quick-05",
    "arooz-quick-06" -> 4 to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — علوم و فنون ۳ + کل تاریخ ادبیات و سبک‌شناسی دهم تا دوازدهم"

    // 5. Fonoon (زیبایی‌شناسی، تاریخ ادبیات و سبک‌شناسی — علوم و فنون ۱، ۲ و ۳)

    "fonoon_10_ch1_history_khorasani",
    "fonoon_10_ch2_badi_tarsee_movazeneh",
    "fonoon_10_ch3_tashbih_majaz_10",
    "fonoon_10_lesson10_sade5_6",
    "fonoon_01b_verbal_figures_saj" -> 2 to "📗 پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — علوم و فنون ادبی ۱ کامل (درس ۱ تا ۱۲)"
    "fon0-jinas" -> 2 to "📗 پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — علوم و فنون ادبی ۱ کامل (درس ۱ تا ۱۲)"

    // علوم و فنون ادبی ۱ درس‌به‌درس با شمارهٔ رسمی کتاب (Fonoon1Ketab1406)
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
    "fon1-12-jenas-anvae" -> 2 to "📗 پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — علوم و فنون ادبی ۱ کامل (درس ۱ تا ۱۲)"

    "fonoon_11_ch1_history_eraqi",
    "fonoon_11_ch2_tashbih_types",
    "fonoon_11_ch3_estearah_majaz_kenayeh",
    "fonoon_01_four_pillars",
    "fonoon_01_bayani_figures",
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
    "fon2-12-kenayeh" -> 3 to "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — علوم و فنون ادبی ۲ کامل (درس ۱ تا ۱۲)"
    "fon0-tashkhis" -> 3 to "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — علوم و فنون ادبی ۲ کامل (درس ۱ تا ۱۲)"

    "fonoon_12_ch1_history_hindi_bazgasht",
    "fonoon_02_iham_paradox_badie",
    "fonoon_02_badi_figures",
    "fonoon_02b_spiritual_figures_talmih",
    "fonoon_04_grade12_lafo_nashr_esloob_hasan",
    "fonoon_06_advanced_konkoor_arrayeh_traps",
    "fonoon_03_styles_history",
    "fonoon_05_styles_history_comprehensive",
    "fonoon_07_complete_literary_history_10_11_12",
    "fonoon_04_mnemonics_final20",
    "fonoon_master_arrayeh_micro_notes",
    "fon12-01-laf-nashr",
    "fon12-02-oslub-moadele-hosn-talil",
    "fon12-03-iham-tanasob",
    "fon12-04-eghragh-talmih",
    "fon3-01-tarikh-12-13-bazgasht-bidari",
    "fon3-04-sabkshenasi-12-13",
    "fon3-07-tarikh-14-moaser-enghelab",
    "fon3-10-sabkshenasi-moaser-enghelab",
    "fon3-02-music-bases",
    "fon3-05-licenses-verbal",
    "fon3-08-licenses-metric",
    "fon3-11-nimai-meter",
    "fon3-03-moraat-tazmin",
    "fon3-06-tazad-motanaghez",
    "fon3-09-eghraq-iham",
    "fon3-12-hesamizi" -> 4 to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — علوم و فنون ۳ + کل تاریخ ادبیات و سبک‌شناسی دهم تا دوازدهم"
    "fon0-tamsil" -> 4 to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — علوم و فنون ۳ + کل تاریخ ادبیات و سبک‌شناسی دهم تا دوازدهم"

    // 6. Logic (منطق دهم چاپ ۱۴۰۳)
    "logic1406-01-definitions-deep",
    "logic1406-02-propositions-square-conversion",
    "logic1406-03-syllogism-reasoning",
    "logic1406-04-fallacies-deep",
    "logicm1406-01-philosophy-compare",
    "phil_00_khodemoni_logic_10_complete",
    "logic_10_lesson1_2_concepts_terms",
    "logic_10_lesson3_4_relations_five_universals",
    "logic_10_lesson5_definitions",
    "phil_01_logic_concepts_five_universals",
    "phil_02_logic_propositions_square",
    "phil_03_logic_syllogisms_fallacies",
    "philo_01_logic_concepts_definitions",
    "philo_02_logic_propositions_square",
    "philo_03_logic_syllogism_conditional",
    "logic_phil_complete_mastery",
    "logic-tip-01",
    "logic1406-05-esteghra-tamsil" -> 2 to "📗 پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — کتاب منطق کامل به زبان خودمونی (درس ۱ تا ۱۰)"

    // 7. Philosophy 1 & 2 (فلسفه ۱ یازدهم ۱۴۰۴ و فلسفه ۲ دوازدهم ۱۴۰۵)
    "phil_11_ch1_what_is_philosophy_greeks",
    "phil_11_ch2_epistemology_knowledge",
    "phil_04_grade11_history_epistemology",
    "philo_04_grade11_history_epistemology",
    "phil1-01-ashnayi-ba-falsafeh",
    "phil1-02-rishehaye-falsafeh",
    "phil1-02-rishe-va-shakheha",
    "phil1-08-tarikhche-marefat",
    "phil1-03-falsafe-va-zendegi",
    "phil1-04-abzarhaye-shenakht",
    "phil1-05-zendegi-bar-asas-andishe",
    "phil1-06-jahan-va-saraghaz",
    "phil1-07-zibayi-va-honar",
    "phil1-08-javedanegi-rooh",
    "phil1-09-chisti-ensan-1",
    "phil1-10-chisti-ensan-2",
    "phil1-11-ensan-mowjud-akhlaqgara",
    "phil1-12-azadi-ekhtiyar-saadat" -> 3 to "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — کتاب فلسفه ۱ کامل (۱۱ درس رسمی + مطالعهٔ تکمیلی)"

    "phil_11_ch3_islamic_philosophy_ethics",
    "phil_05_grade12_existence_quiddity",
    "phil_06_grade12_causality_motion_schools",
    "phil_07_grade12_mulla_sadra_and_theology",
    "phil_08_konkoor_100_master_tables",
    "phil_09_khodemoni_philosophy_11_12_complete",
    "philo_05_grade12_existence_causality",
    "philo_06_grade12_theology_islamic_schools",
    "philo_07_mnemonics_final20",
    "phil2-02-jahan-momkenat",
    "phil2-04-kodam-tasvir",
    "phil2-07-aghl-1",
    "phil2-08-aghl-2",
    "phil2-09-aghaz-falsafeh",
    "phil2-10-dowreh-miyani",
    "phil2-11-dowran-motakhkher",
    "phil2-12-hekmat-moaser",
    "phil2-01-hasti-va-chisti",
    "phil2-03-jahan-elli-malooli",
    "phil2-05-khoda-dar-falsafe-1",
    "phil2-06-khoda-dar-falsafe-2",
    "phil2-07-details-aghl-dore-jadid",
    "phil-tip-01",
    "phil2-08-stages-roshd-aghl",
    "site-sub-03" -> 4 to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — کتاب فلسفه ۲ کامل به زبان خودمونی (درس ۱ تا ۱۲)"

    // 8. History 1, 2, 3 (تاریخ ۱، ۲ و ۳)
    "hist_10_ch1_ancient_world_mesopotamia_egypt",
    "hist_10_ch2_ancient_iran_medes_achaemenids_parthians_sasanians",
    "hist_01_grade10_1403",
    "hist1-01",
    "hist1-02",
    "hist1-03",
    "hist1-04",
    "hist1-05",
    "hist1-06",
    "hist1-07",
    "hist1-08",
    "hist1-09",
    "hist1-10",
    "hist1-11",
    "hist1-12",
    "hist1-13",
    "hist1-14",
    "hist1-15",
    "hist1-16" -> 2 to "📗 پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — صفحه ۰ تا آخر کتاب تاریخ ۱ (ایران و جهان باستان)"
    "hist_11_ch1_islam_prophet_caliphates",
    "hist_11_ch2_iran_islamic_dynasties_tahirid_to_timurid",
    "hist_02_grade11_1404",
    "hist2-01",
    "hist2-02",
    "hist2-03",
    "hist2-04",
    "hist2-05",
    "hist2-06",
    "hist2-07",
    "hist2-08",
    "hist2-09",
    "hist2-10",
    "hist2-11",
    "hist2-12",
    "hist2-13",
    "hist2-14",
    "hist2-15",
    "hist2-16" -> 3 to "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — صفحه ۰ تا آخر کتاب تاریخ ۲ (اسلام و ایران تا صفویه)"
    "hist_12_ch1_afshar_zand_qajar_constitution",
    "hist_12_ch2_pahlavi_oil_nationalization_revolution",
    "hist_03_grade12_1405",
    "hist_05_safavid_constitutional_oil",
    "hist_04_treaties_kings_konkoor_tables",
    "hist3-01",
    "hist3-02",
    "hist3-03",
    "hist3-04",
    "hist3-05",
    "hist3-06",
    "hist3-07",
    "hist3-08",
    "hist3-09",
    "hist3-10",
    "hist3-11",
    "hist3-12",
    "site-sub-06" -> 4 to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — کتاب تاریخ ۳ معاصر + جداول عهدنامه‌ها و سلسله‌ها"
    "histgeo0-06",
    "histgeo0-07" -> 4 to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — کتاب تاریخ ۳ معاصر + جداول عهدنامه‌ها و سلسله‌ها"

    // 9. Geography 1, 2, 3 (جغرافیا ۱، ۲ و ۳)
    "geo_01_grade10_1403",
    "geo_10_ch1_location_topography_climate_rivers",
    "geo_10_ch2_iran_population_settlements_economy",
    "geo_10_ch3_economy_transport_borders",
    "geo1-01-joghrafia-elmi-baraye-zendegi-behtar",
    "geo1-02-ravesh-motalee-va-pazhuhesh",
    "geo1-03-mogheiyat-joghrafiayi-iran",
    "geo1-04-nahamvarihaye-iran",
    "geo1-05-ab-va-havaye-iran",
    "geo1-06-manabe-ab-iran",
    "geo1-07-vizhegihaye-jamiyat-iran",
    "geo1-08-taqsimat-keshvari-iran",
    "geo1-09-sokonatgahhaye-iran",
    "geo1-10-tavanhaye-eqtesadi-iran" -> 2 to "📗 پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — صفحه ۰ تا آخر کتاب جغرافیای ایران (دهم)"
    "geo_02_grade11_1404",
    "geo_11_ch1_regions_biomes_culture",
    "geo_11_ch2_economic_political_regions_seas",
    "geo_11_ch3_case_studies_sw_asia_europe",
    "geo2-01-mana-va-mafhum-nahiye",
    "geo2-02-ensan-va-nahiye",
    "geo2-03-navahi-ab-va-havayi",
    "geo2-04-nahamvariha-va-ashkal-zamin",
    "geo2-05-navahi-zisti",
    "geo2-06-navahi-farhangi",
    "geo2-07-navahi-eqtesadi-keshavarzi-va-sanati",
    "geo2-08-navahi-eqtesadi-tejarat-va-eqtesad-jahani",
    "geo2-09-mana-va-mafhum-nahiye-siyasi",
    "geo2-10-keshvar-yek-nahiye-siyasi",
    "geo2-11-geopolitik",
    "geo2-case2-islamic-world" -> 3 to "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — صفحه ۰ تا آخر کتاب جغرافیا ۲ (ناحیه‌ای جهان)"
    "geo_03_grade12_1405",
    "geo_04_iran_climate_rivers_gis",
    "geo_12_ch1_applied_geography_hazards",
    "geo_12_ch2_climate_spatial_planning_gis",
    "geo3-01-joghrafia-karbordi",
    "geo3-02-makanyabi-shahri-roostayi",
    "geo3-03-modiriyat-ab-khak-gardeshgari",
    "geo3-04-transport-management",
    "geo3-05-shenakht-mokhaterat-tabiyi",
    "geo3-06-crisis-management",
    "geo3-skills-geo-techniques",
    "geo1406-01-settlements",
    "geo1406-02-city-rural-management",
    "geo1406-03-transport",
    "geo1406-04-natural-hazards",
    "site-sub-10" -> 4 to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — صفحه ۰ تا آخر کتاب جغرافیا ۳ (کاربردی)"

    // 10. Sociology 1, 2, 3 (جامعه‌شناسی ۱، ۲ و ۳)
    "soc-tip-03" -> 1 to "📘 از زیرِ صفر به زبان کوچه و بازار — ترجمه تمام کلمات قلمبه‌سلمبه جامعه‌شناسی ۱، ۲ و ۳"
    "soc_10_ch1_human_social_action",
    "soc_10_ch2_culture_layers_values",
    "soc_01_grade10_1403_complete",
    "soc_01b_grade10_identity_mobility_control",
    "soc1-01",
    "soc1-02",
    "soc1-03",
    "soc1-04",
    "soc1-05",
    "soc1-06",
    "soc1-07",
    "soc1-08",
    "soc1-09",
    "soc1-10",
    "soc1-11",
    "soc1-12",
    "soc1-13",
    "soc1-14",
    "soc1-15",
    "soc1-16",
    "soc-gap-soc1-06-weber-iron-cage",
    "soc-gap-soc1-11-cultural-transformation-chain",
    "soc-gap-soc1-15-aristotle-six-systems",
    "soc-gap-soc1-thinkers-chapter-openings" -> 2 to "📗 پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — صفحه ۰ تا آخر کتاب جامعه‌شناسی ۱ (درس ۱ تا ۱۶)"
    "soc_11_ch1_cultural_world_globalization",
    "soc_02_grade11_1404_complete",
    "soc_02b_grade11_west_islam_modernity",
    "soc2-01",
    "soc2-02",
    "soc2-03",
    "soc2-04",
    "soc2-05",
    "soc2-06",
    "soc2-07",
    "soc2-08",
    "soc2-09",
    "soc2-10",
    "soc2-11",
    "soc2-12",
    "soc2-13",
    "soc2-14",
    "soc2-15",
    "soc-gap-soc2-06-jean-calvin",
    "soc-gap-soc2-10-cuban-crisis-iran-famine",
    "soc-gap-soc2-14-social-revolution-jihad-treatises",
    "soc-gap-soc2-15-cultural-geography-palestine" -> 3 to "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — صفحه ۰ تا آخر کتاب جامعه‌شناسی ۲ (درس ۱ تا ۱۵)"
    "soc_12_ch1_three_approaches_social_sciences",
    "soc_03_grade12_1405_complete",
    "soc_12_ch2_social_order_family_policy",
    "soc_master_10_11_12_full_encyclopedia",
    "soc3-01",
    "soc3-02",
    "soc3-03",
    "soc3-04",
    "soc3-05",
    "soc3-06",
    "soc3-07",
    "soc3-08",
    "soc3-09",
    "soc3-10",
    "soc-tip-01",
    "soc-tip-02",
    "soc-gap-soc3-06-personality-persuasive-power",
    "site-sub-05" -> 4 to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — صفحه ۰ تا آخر کتاب جامعه‌شناسی ۳ و ۳ رویکرد کنکور"

    // 11. Psychology 11 (روان‌شناسی یازدهم چاپ ۱۴۰۴)
    "psych_11_ch1_schools_and_development",
    "psych_01_grade11_1404_complete",
    "psych_02_sensation_memory_forgetting",
    "psych_03_perception_attention_gestalt",
    "psych_04_memory_forgetting_strategies",
    "psych_11_ch3_thinking_problem_solving",
    "psych_11_ch4_stress_mental_health",
    "psych1406-erikson-stages",
    "psych1406-07-negaresh",
    "psych-tip-01",
    "psych1406-08-sabk-zendegi-salem",
    "psy1406-01-learning",
    "psy1406-02-emotion-needs",
    "psy1406-03-personality",
    "psy1406-04-mental-health",
    "psych11-ch01-definition-methods",
    "psych11-ch02-developmental",
    "psych11-ch05-thinking-problem-solving",
    "psych11-ch06-decision-cognitive-biases",
    "psych1406-edu-bloom-taxonomy",
    "psych1406-edu-vygotsky-zpd",
    "site-sub-09" -> 3 to "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — صفحه ۰ تا آخر کتاب روان‌شناسی یازدهم (درس ۱ تا ۸ کامل)"

    // 12. Economics 10 (اقتصاد دهم چاپ ۱۴۰۳)
    "econ_02_math_problems_shortcuts_100",
    "econ_full_math_mastery",
    "economics_speed_shortcuts_master",
    "econ_05_tax_gini_distribution",
    "eco-quick-01",
    "eco-quick-02",
    "eco-quick-03",
    "eco-quick-04",
    "eco-quick-05",
    "eco-quick-06",
    "econ_01_grade10_1403_complete",
    "econ_04_market_equilibrium_curves",
    "econ_10_ch2_market_supply_demand",
    "econ_03_gdp_inflation_unemployment_budget",
    "econ_10_ch4_trade_exchange_resilience",
    "gdp1406-01-what-is-gdp",
    "gdp1406-02-gdp-calculation-nominal-real",
    "eco1406-01-what-is-economics",
    "eco1406-02-opportunity-cost-ppf-deciles",
    "eco1406-03-money-functions-types",
    "eco1406-04-banking-inflation-unemployment",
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
    "eco0-01-keshesh-taghaza-arze",
    "eco0-02-pul-bank-markazi",
    "eco0-03-shakhes-tosee-ensani-hdi",
    "eco0-04-narkh-arz-taraz-pardakht",
    "eco0-05-budje-dolat-kasri-budje",
    "site-sub-07" -> 2 to "📗 پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — صفحه ۰ تا آخر کتاب اقتصاد دهم (۴ فصل و ۱۴ درس — کد 110221)"

    // 13. Din o Zendegi 1, 2, 3 (دین و زندگی ۱، ۲ و ۳)
    "dini_10_ch1_purpose_creation_theology",
    "dini_10_ch2_death_barzakh_hereafter",
    "dini_10_ch3_friendship_ethics_society",
    "dini_01_grade10_1403_complete",
    "dini1-01-hadaf-zendegi",
    "dini1-02-qodrat-parvaz",
    "dini1-03-be-sooye-javedanegi",
    "dini1-04-ayandeye-rowshan",
    "dini1-05-manzelgahe-baad",
    "dini1-06-vagheye-bozorg",
    "dini1-07-farjam-kar",
    "dini1-08-ahang-safar",
    "dini1-09-etemad-bar-oo",
    "dini1-10-yari-az-do-yar-aziz",
    "dini1-11-fazilat-arastegi",
    "dini1-12-payam-pooshidegi",
    "dini_01_tawheed_degrees" -> 2 to "📗 پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — صفحه ۰ تا آخر دین و زندگی ۱ (درس ۱ تا ۱۲)"
    "dini2-01-hedayat-elahi",
    "dini2-02-tadavom-hedayat",
    "dini2-03-akharin-payambar",
    "dini2-04-mojeze-javidan",
    "dini2-05-masouliyat-payambar",
    "dini2-06-pishvaye-osve",
    "dini2-07-emamat-tadavom-resalat",
    "dini2-08-jan-va-janeshin-payambar",
    "dini2-09-vaziyat-mosalamanan-pas-az-rehlat",
    "dini2-10-ehyaye-arzeshhaye-rastin",
    "dini2-11-jahad-dar-rastaye-velayat-zaheri",
    "dini2-12-asr-gheybat-emam-zaman",
    "dini2-13-dar-entezar-zohour",
    "dini2-14-marjaeyat-va-velayat-faqih",
    "dini2-15-rahbari-va-mardom",
    "dini2-16-ezzat-nafs",
    "dini2-17-zaminehaye-peyvand",
    "dini2-18-peyvand-moqaddas",
    "dini_11_ch1_divine_guidance_quran_prophet",
    "dini_11_ch2_imamate_ghadir_velayat",
    "dini_11_ch3_imams_life_ghaybat_velayat",
    "dini_02_grade11_1404_complete" -> 3 to "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — صفحه ۰ تا آخر دین و زندگی ۲ انسانی (درس ۱ تا ۱۸)"
    "dini3-01-hasti-bakhsh",
    "dini3-02-yegane-bi-hamta",
    "dini3-03-towhid-va-sabk-zendegi",
    "dini3-04-faghat-baraye-to",
    "dini3-05-qodrat-parvaz",
    "dini3-06-sonnathaye-khodavand-dar-zendegi",
    "dini3-07-dar-gero-kar-khish",
    "dini3-08-bazgasht",
    "dini3-09-zendegi-dar-donyaye-emruz-va-amal-be-ahkam-elahi",
    "dini3-10-payehaye-ostovar",
    "dini3-11-asr-shokoufai",
    "dini3-12-negahi-be-tamadon-jadid",
    "dini3-13-masouliyat-bozorg-ma",
    "dini_03_grade12_1405_complete",
    "dini_04_divine_laws_sunan_barzakh",
    "site-sub-08",
    "far_05_dini_farhangian_ensani",
    "far_08_dini_complete_10_11_12_1406" -> 4 to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — صفحه ۰ تا آخر دین و زندگی ۳ (درس ۱ تا ۱۳)"
    // 14. Farsi 1, 2, 3 (فارسی ۱، ۲ و ۳)
    "far0-01",
    "far0-02",
    "far0-03",
    "far0-04",
    "far0-05",
    "far0-06",
    "far0-07",
    "far0-08",
    "far0-09",
    "far0-10",
    "far0-11",
    "far0-12",
    "far0-13",
    "far0-14",
    "far0-15",
    "far0-16",
    "far0-17",
    "far0-18" -> 1 to "📘 پیش‌نیاز از زیرِ صفر (پایه اول تا نهم) — الفبا، املا، نقش‌های پایه و مبانی فارسی"

    "farsi_10_ch1_grammar_vocab_realms",
    "farsi_10_ch2_literary_intellectual_realms",
    "far1-01-cheshmeh",
    "far1-02-az-amookhtan-nang-madar",
    "far1-03-pasdari-haghighat",
    "far1-04-dars-azad-1",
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
    "far1-15-dars-azad-2",
    "far1-16-khosrow",
    "far1-17-sepideh-dam",
    "far1-18-azamat-negah" -> 2 to "📗 پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — فارسی ۱ (قلمرو زبانی، ادبی و فکری)"
    "farsi_02_word_morphology",
    "farsi_11_ch1_grammar_vocab_realms",
    "far2-01-niki",
    "far2-02-ghazi-bast",
    "far2-03-dar-amvaj-sand",
    "far2-04-dars-azad-1",
    "far2-05-aghazgari-tanha",
    "far2-06-parvardeh-eshgh",
    "far2-07-baran-mohabbat",
    "far2-08-dar-kooy-asheghan",
    "far2-09-zowq-latif",
    "far2-10-bang-jaras",
    "far2-11-yaran-ashegh",
    "far2-12-kaveh-dadkhah",
    "far2-13-dars-azad-2",
    "far2-14-hamleh-heydari",
    "far2-15-kabootar-towqdar",
    "far2-16-ghesseh-eynakam",
    "far2-17-khamooshi-darya",
    "far2-18-khan-adl" -> 3 to "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — فارسی ۲ (ساختمان واژه، نقش‌های تبعی، املا و قلمروها)"
    "farsi_01_syntax_roles_groups",
    "farsi_02_vocab_spelling_3_realms",
    "far_09_farsi_grammar_1_to_12_1406",
    "farsi_12_ch1_syntax_noun_phrase_realms",
    "farsi_12_ch2_final_exam_vocab_spelling_authors",
    "farsi_04_advanced_syntax_pronoun_shift",
    "far1406-01-shokr-nemat",
    "far1406-02-mast-hoshiyar",
    "far1406-03-azadi",
    "far3-04-dars-azad-1",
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
    "far3-15-dars-azad-2",
    "far3-16-kabab-ghaz",
    "far3-17-khande-to",
    "far3-18-eshgh-javdani",
    "site-sub-04" -> 4 to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور و نهایی) — فارسی ۳ و فنون زبانی پیشرفته"

    // 15. Negaresh 1, 2, 3 (نگارش ۱، ۲ و ۳)
    "gap3-neg-sadeh" -> 4 to "📕 پایه دوازدهم (چاپ ۱۴۰۵ ویژه امتحان نهایی) — نگارش ۳ و قالب آماده نمره ۲۰ نهایی"

    // 16. Farhangian Exclusive Resources (منابع اختصاصی فرهنگیان ۱۴۰۶)
    "farh-1406-01",
    "farh-1406-02",
    "farh-1406-03",
    "farh-1406-04",
    "farh-1406-05",
    "farh-1406-06",
    "farh-1406-07",
    "farh-1406-08",
    "farh-og-05" -> 2 to "📙 راهنمای کنکور فرهنگیان ۱۴۰۶ — ضرایب، سوابق، ترمیم و کتاب‌ها"
    "far_01_roadmap_1406",
    "far_08_qaraati_teacher_methods_complete",
    "far_02_gharaati_talim",
    "farh1406-01-sanad-tahavol",
    "farh1406-02-talim-tarbiyat-eslami",
    "farh-src-01-roadmap-exam-1405",
    "farh-src-02-qaraati-ch1-value",
    "farh-src-03-qaraati-ch2-attributes",
    "farh-src-04-qaraati-ch3-duties",
    "farh-src-05-dini-correct-range" -> 3 to "📙 دفترچه اختصاصی فرهنگیان ۱۴۰۶ — مهارت‌های معلمی استاد قرائتی (فصل ۱ تا ۳) و سند تحول بنیادین"
    "far_03a_verbal_logical_math_intelligence_full",
    "far_03_teacher_intelligence",
    "far_09_teacher_aptitude_reasoning",
    "far_04_interview_humanities",
    "far_06_comprehensive_interview_scenarios",
    "far_07_konkoor_full_package_humanities_tables",
    "far_10_remaining_humanities_books_10_11_12",
    "farhangian_04_mnemonics_final20",
    "persian_internet_konkoor_gems",
    "farh-src-06-housh-quantitative",
    "farh-src-07-housh-classification",
    "farh-src-08-kanoon-writing" -> 4 to "📕 هوش و استعداد معلمی + سوالات کانون ارزیابی و مصاحبه حضوری فرهنگیان ۱۴۰۶"

    // 17. Social Identity 12 (هویت اجتماعی دوازدهم چاپ ۱۴۰۵)

    // 18. Health & Hygiene 12 (سلامت و بهداشت دوازدهم چاپ ۱۴۰۵)
    "salamat_master_grade12_final20" -> 5 to "📙 جداول طلایی، تغذیه، بیماری‌ها و سوالات قطعی امتحان نهایی سلامت و بهداشت دوازدهم"
    "salamat_01_health_dimensions_nutrition_bmi",
    "gen_01_salamat_grade12_1405",
    "salamat_02_diseases_communicable_non",
    "salamat_03_mental_health_first_aid",
    "sal1406-01-addiction" -> 4 to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه نهایی) — صفحه ۰ تا آخر کتاب سلامت و بهداشت دوازدهم"


    // 20. Scientific Learning Methods & Speed Reading (روش‌های نوین یادگیری و تست‌زنی)

    // 21. Elementary Grade 1 & 2 new subjects (علوم، هدیه‌های آسمانی، قرآن)



    // تمرین‌های کتاب درسی — arabic (خودکفایی، پوش دوم)
    "ar-practice-01-arabi1-lesson8-jar-majroor",
    "ar-practice-02-arabi2-lesson2-ism-zaman-talmih",
    "ar-practice-03-arabi2-lesson4-marefeh-nakereh",
    "ar-practice-04-arabi2-lesson5-6-madi-huruf" -> 20 to "📝 تمرین‌های کتاب درسی (خودکفایی)"

    // تمرین‌های کتاب درسی — dini (خودکفایی، پوش دوم)
    "dini-practice-01-hadaf-zendegi",
    "dini-practice-02-be-sooye-javedanegi",
    "dini-practice-03-ahang-safar",
    "dini-practice-04-payehaye-ostovar",
    "dini-practice-05-masouliyat-bozorg-ma" -> 20 to "📝 تمرین‌های کتاب درسی (خودکفایی)"

    // تمرین‌های کتاب درسی — economics (خودکفایی، پوش دوم)
    "psych-econ-practice-01-eco03-tahlil" -> 20 to "📝 تمرین‌های کتاب درسی (خودکفایی)"

    // تمرین‌های کتاب درسی — english (خودکفایی، پوش دوم)
    "gen-practice-01-vision1-workbook",
    "gen-practice-02-vision2-understanding-people",
    "gen-practice-03-vision2-healthy-art",
    "gen-practice-04-prospect3-festivals-services",
    "gen-practice-05-prospect3-health-injuries" -> 20 to "📝 تمرین‌های کتاب درسی (خودکفایی)"

    // تمرین‌های کتاب درسی — farsi (خودکفایی، پوش دوم)
    "far-practice-01-fasl1-taleemi",
    "far-practice-02-fasl2-paydari",
    "far-practice-03-fasl3-ghanaei",
    "far-practice-04-fasl4-safar-zendegi",
    "far-practice-05-fasl5-enghelab",
    "far-practice-06-fasl6-hamasi",
    "far-practice-07-fasl7-dastani",
    "far-practice-08-fasl8-jahan",
    "far-practice-09-fasl1-cheshmeh",
    "far-practice-10-fasl2-haghighat",
    "far-practice-11-fasl3-mehr",
    "far-practice-12-fasl4-basreh",
    "far-practice-13-fasl5-daryadelan",
    "far-practice-14-fasl6-rostam",
    "far-practice-15-fasl7-tooti",
    "far-practice-16-fasl8-sepideh",
    "far-practice-17-fasl1-niki",
    "far-practice-18-fasl2-sand",
    "far-practice-19-fasl3-eshgh",
    "far-practice-20-fasl4-kooy",
    "far-practice-21-fasl5-jaras",
    "far-practice-22-fasl6-kaveh",
    "far-practice-23-fasl7-kabootar",
    "far-practice-24-fasl8-darya" -> 20 to "📝 تمرین‌های کتاب درسی (خودکفایی)"

    // تمرین‌های کتاب درسی — fonoon (خودکفایی، پوش دوم)
    "fon-practice-01-fon1-f1",
    "fon-practice-02-fon1-f2",
    "fon-practice-03-fon1-f3",
    "fon-practice-04-fon1-f4",
    "fon-practice-05-fon2-f1",
    "fon-practice-06-fon2-f2",
    "fon-practice-07-fon2-f3",
    "fon-practice-08-fon2-f4",
    "fon-practice-09-fon3-f1",
    "fon-practice-10-fon3-f2",
    "fon-practice-11-fon3-f3",
    "fon-practice-12-fon3-f4" -> 20 to "📝 تمرین‌های کتاب درسی (خودکفایی)"

    // تمرین‌های کتاب درسی — general_humanities (خودکفایی، پوش دوم)
    "sal-practice-01-nutrition",
    "sal-practice-02-adolescent-mental-health",
    "sal-practice-03-drugs-prevention" -> 20 to "📝 تمرین‌های کتاب درسی (خودکفایی)"

    // تمرین‌های کتاب درسی — geography (خودکفایی، پوش دوم)
    "geo-practice-01-geo1-lesson3",
    "geo-practice-02-geo1-lesson6",
    "geo-practice-03-geo1-lesson7",
    "geo-practice-04-geo1-lesson9",
    "geo-practice-05-geo1-lesson10",
    "geo-practice-06-geo3-lesson1",
    "geo-practice-07-geo3-lesson2",
    "geo-practice-08-geo3-lesson3",
    "geo-practice-09-geo3-lesson4" -> 20 to "📝 تمرین‌های کتاب درسی (خودکفایی)"

    // تمرین‌های کتاب درسی — history (خودکفایی، پوش دوم)
    "hist-practice-01-history3-lesson8-world-war2",
    "hist-practice-02-history1-lesson1-history-science",
    "hist-practice-03-history1-lesson2-time-place",
    "hist-practice-04-history1-lesson3-archaeology",
    "hist-practice-05-history1-lesson6-greece-rome",
    "hist-practice-06-history1-lesson8-dawn-iranian-civilization",
    "hist-practice-07-history1-lesson11-statecraft",
    "hist-practice-08-history2-lesson1-sources",
    "hist-practice-09-history2-lesson4-medina",
    "hist-practice-10-history2-lesson5-first-caliphs",
    "hist-practice-11-history2-lesson7-abbasid",
    "hist-practice-12-history2-lesson8-islam-in-iran",
    "hist-practice-13-history2-lesson10-ghaznavid-seljuk-khwarazmshahi",
    "hist-practice-14-history2-lesson11-mongol-timurid",
    "hist-practice-15-history2-lesson12-culture-mongol-timurid",
    "hist-practice-16-history2-lesson13-safavid" -> 20 to "📝 تمرین‌های کتاب درسی (خودکفایی)"

    // تمرین‌های کتاب درسی — logic (خودکفایی، پوش دوم)
    "phil-logic-practice-07-logic-dars1-tarazoo-andishe",
    "phil-logic-practice-08-logic-dars2-lafz-mana",
    "phil-logic-practice-09-logic-dars3-mafhum-mesdagh" -> 20 to "📝 تمرین‌های کتاب درسی (خودکفایی)"

    // تمرین‌های کتاب درسی — media_environment (خودکفایی، پوش دوم)

    // تمرین‌های کتاب درسی — negaresh (خودکفایی، پوش دوم)

    // تمرین‌های کتاب درسی — philosophy (خودکفایی، پوش دوم)
    "phil-logic-practice-01-phil1-dars1-chisti-falsafe",
    "phil-logic-practice-02-phil1-dars2-rishe-shakhe",
    "phil-logic-practice-03-phil1-dars4-aghaz-tarikhi",
    "phil-logic-practice-04-phil1-dars6-emkan-shenakht",
    "phil-logic-practice-05-phil1-dars7-abzar-shenakht",
    "phil-logic-practice-06-phil1-dars8-tarikhche-marefat",
    // تمرین‌های کتاب درسی — تکمیل ۱۰۰٪ پوشه ۲۰ (متوسطه دوم، پایه سوم و قرآن متوسطه اول)
    "soc-practice-01-soc1",
    "soc-practice-02-soc2",
    "soc-practice-03-soc3",
    "psych-practice-01-ch1-4",
    "psych-practice-02-ch5-8",
    "math-practice-01-math10",
    "math-practice-02-math11",
    "math-practice-03-math12",
    "ar-practice-05-arabi3-l1-2",
    "ar-practice-06-arabi3-l3-4",
    "gen-practice-06-vision3-l1-2",
    "gen-practice-07-vision3-l3",
    "dini-practice-06-dini2-l1-9",
    "dini-practice-07-dini2-l10-18",
    "geo-practice-10-geo2-l1-6",
    "geo-practice-11-geo2-l7-11",
    "phil-logic-practice-10-phil2-l1-6",
    "phil-logic-practice-11-phil2-l7-12",
    "econ-practice-02-ch1-2",
    "econ-practice-03-ch3-4" -> 20 to "📝 تمرین‌های کتاب درسی (خودکفایی)"
    // تمرین‌های کتاب درسی — پایه اول دبستان (خودکفایی فاز ۲)

    // تمرین‌های کتاب درسی — پایه دوم دبستان (خودکفایی فاز ۲)

    // تمرین‌های کتاب درسی — پایه سوم دبستان (خودکفایی فاز ۲)

    // تمرین‌های کتاب درسی — پایه چهارم دبستان (خودکفایی فاز ۲)

    // تمرین‌های کتاب درسی — پایه پنجم دبستان (خودکفایی فاز ۲)

    // تمرین‌های کتاب درسی — پایه ششم دبستان (خودکفایی فاز ۲)

    // تمرین‌های کتاب درسی — پایه هفتم متوسطه اول (خودکفایی فاز ۲)

    // تمرین‌های کتاب درسی — پایه هشتم متوسطه اول (خودکفایی فاز ۲)

    // تمرین‌های کتاب درسی — پایه نهم متوسطه اول (خودکفایی فاز ۲)
    "elem1-practice-42-amali-farsi-science",
    "elem2-practice-25-amali-oloom-negaresh",
    "elem3-practice-44-hedyeh-social-amali",
    "elem3-practice-45-negaresh-quran-amali",
    "elem4-practice-109-amali-pazhohesh",
    "elem5-practice-105-amali-azmayesh",
    "elem6-practice-42-tafakkor-amali-kargah",
    "mid7-practice-25-honar-karfan-amali",
    "mid7-practice-26-tafakkor-quran-amali",
    "mid8-practice-25-honar-karfan-amali",
    "mid8-practice-26-tafakkor-negaresh-amali",
    "mid8-practice-27-quran-amali",
    "mid9-practice-32-quran-amali",
    "mid9-practice-33-honar-karfan-amali" -> 20 to "📝 تمرین‌های کتاب درسی (خودکفایی)"

    else -> computeSubcategoryFolderExtended(id)
}

private fun computeSubcategoryFolderExtended(id: String): Pair<Int, String> = when (id) {
    // فرهنگیان — درس‌های تألیفی هوش تصویری و مهارت تدریس (FarhangianAuthoredLessons1406)
    "farh-auth-visual-iq",
    "farh-auth-teach-01-classroom",
    "farh-auth-teach-02-design",
    "farh-auth-teach-03-assessment" -> 4 to "📕 هوش تصویری و مهارت‌های تدریس فرهنگیان ۱۴۰۶ (تألیفی)"

    // روان‌شناسی یازدهم — ۸ درس کتاب رسمی ۱۱۱۲۲۴ (PsychologyBook111224Lessons1406)
    "psych11-book-01",
    "psych11-book-02",
    "psych11-book-03",
    "psych11-book-04",
    "psych11-book-05",
    "psych11-book-06",
    "psych11-book-07",
    "psych11-book-08" -> 3 to "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — روان‌شناسی یازدهم: ۸ درس کتاب رسمی (کد ۱۱۱۲۲۴)"

    // تکمیل کتاب‌های دبیرستان، قرآن متوسطه اول و قدم‌های ۹۹ و ۱۰۰ کنکور ۱۴۰۶

    "arabi2-01-tafzil-makan",
    "arabi2-02-adad-madood",
    "arabi2-03-osloob-shart",
    "arabi2-04-afaal-naqeseh",
    "arabi2-05-mozare-mansoob-majzoom",
    "arabi2-06-moqarebeh-vasfiyeh",
    "arabi2-07-jomleh-vasfiyeh" -> 3 to "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — کتاب عربی، زبان قرآن ۲"

    "math1-10-ch1-quadratic-master" -> 2 to "📗 پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — کتاب ریاضی و آمار ۱"
    "math2-11-ch1-logic-propositions",
    "math2-11-ch2-step-abs-functions",
    "math2-11-ch3-indices-interpolation" -> 3 to "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — کتاب ریاضی و آمار ۲"
    "math3-12-ch1-independent-events" -> 4 to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — کتاب ریاضی و آمار ۳"

    "eng10-vision1-lesson4-travel" -> 2 to "📗 پایه دهم (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — کتاب Vision 1 کامل"
    "eng11-vision2-lesson1-quantifiers",
    "eng11-vision2-lesson3-conditionals1" -> 3 to "📙 پایه یازدهم (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — کتاب Vision 2 کامل"
    "eng12-vision3-lesson1-2-3-final" -> 4 to "📕 پایه دوازدهم (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — کتاب Vision 3 + بانک کامل لغات هفتم تا دوازدهم"

    "phil1-11-ch1-socrates-plato-aristotle",
    "phil1-11-ch2-farabi-ibnsina-suhrawardi" -> 3 to "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — کتاب فلسفه ۱ کامل (۱۱ درس رسمی + مطالعهٔ تکمیلی)"

    "mohit11-ch01-water",
    "mohit11-ch02-soil",
    "mohit11-ch03-air",
    "mohit11-ch04-biodiversity",
    "mohit11-ch05-energy",
    "mohit11-ch06-waste",
    "mohit11-ch07-tourism" -> 3 to "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴) — انسان و محیط زیست یازدهم (فصل ۱ تا ۷ کامل)"




    "salamat12-ch01-lifestyle-dimensions",
    "salamat12-ch02-nutrition-bmi-pyramid",
    "salamat12-ch03-personal-hygiene-sleep",
    "salamat12-ch04-noncommunicable-diseases",
    "salamat12-ch05-communicable-diseases",
    "salamat12-ch06-mental-health-stress",
    "salamat12-ch07-accidents-first-aid",
    "salamat12-ch08-ergonomics-environment" -> 4 to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه نهایی) — صفحه ۰ تا آخر کتاب سلامت و بهداشت دوازدهم"


    "final1405-01-arabic-dini-nahaee" -> 4 to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — صفحه ۰ تا آخر دین و زندگی ۳ (درس ۱ تا ۱۳)"
    "final1405-02-math-fonoon-english-nahaee" -> 4 to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — علوم و فنون ۳ + کل تاریخ ادبیات و سبک‌شناسی دهم تا دوازدهم"
    "final1405-03-phil-soc-hist-geo-nahaee" -> 4 to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — کتاب فلسفه ۲ کامل به زبان خودمونی (درس ۱ تا ۱۲)"

    "konkoor1406-sim-01-booklet1-strategy",
    "konkoor1406-sim-02-booklet2-farhangian",
    "farh-src-09-spatial-abstract-iq",
    "farh-src-10-classroom-situational-judgment",
    "farh-src-11-interview-quran-ahkam-panel" -> 4 to "📕 هوش و استعداد معلمی + سوالات کانون ارزیابی و مصاحبه حضوری فرهنگیان ۱۴۰۶"

    // تکمیل پوشش ۱۰۰٪: کار و فناوری ششم (۶ پودمان، چاپ ۱۳۹۹)

    // تکمیل پوشش ۱۰۰٪: نگارش پایه اول دبستان (۶ بخش، چاپ ۱۳۹۴)

    // تکمیل پوشش ۱۰۰٪: درس‌های مجزای منطق دهم انسانی (چاپ ۱۴۰۳)
    "logic10-01-manatigh-meaning",
    "logic10-02-lafz-delalat",
    "logic10-03-mafhoom-mesdagh",
    "logic10-06-ghaziyeh-hamli",
    "logic10-07-taghabol-aks",
    "logic10-08-ghiyas-eghterani",
    "logic10-09-ghiyas-estesnayi" -> 2 to "📗 پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — کتاب منطق کامل به زبان خودمونی (درس ۱ تا ۱۰)"

    // تکمیل پوشش ۱۰۰٪: زیرفصل‌های مجزای ریاضی و آمار ۱، ۲ و ۳ انسانی
    "math10-ch2-quadratic-function" -> 2 to "📗 پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶) — کتاب ریاضی و آمار ۱"
    "math11-ch2-function-operations",
    "math11-ch3-interpolation" -> 3 to "📙 پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶) — کتاب ریاضی و آمار ۲"
    "math12-ch2-linear-regression",
    "math12-ch3-nth-root-rational-power" -> 4 to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — کتاب ریاضی و آمار ۳"

    // تکمیل پوشش ۱۰۰٪: درس ۴ مجزای عربی ۳ دوازدهم انسانی (چاپ ۱۴۰۵)
    "ar12-04-lesson4-standalone-mansoobat" -> 4 to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — کتاب عربی، زبان قرآن ۳ و جمع‌بندی ۱۰۰٪"
    // حروف مشبهة بالفعل و لای نفی جنس: درس ۱ عربی ۳ (دوازدهم)، نه عربی ۲
    "arabi2-08-horoof-moshabaha" -> 4 to "📕 پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶) — کتاب عربی، زبان قرآن ۳ و جمع‌بندی ۱۰۰٪"

    else -> 4 to "📕 مباحث تکمیلی کتاب درسی و جمع‌بندی کنکور ۱۴۰۶"
}

// ── سلسله‌مراتب گام ۱ fix-plan: پایه/کتاب/فصل از روی folder ──────────────────

/** درس‌هایی که folderشان مستقیم یعنی پایه (grade N → folder N). */
private val DIRECT_FOLDER_SUBJECTS = setOf(
    "science", "quran", "hedyeh", "social_studies", "payam",
    "karfan", "tafakkor", "honar", "defa"
)

private val ZERO_TRACK_ID_RE = Regex("^(far0|math0-0[123]|ar0|ar-zero|arooz0|arozero|aroozm1406|en0|eng-zero|english_step0[13]|english_00|psych0|psych_00|soc_000|soc_00_|hist_00_|geo_00_|fonoon_00|arabic_step0[13]|arabic_00|math_00|math_01_signs|math_01b_|math_02b_|study_|methods1406|sm-tip|site-(res|goz|kan|tst|top)-)")

/**
 * درس‌های ریاضی و آمار پایه‌ی ۱۰ تا ۱۲ که شناسه‌شان با math_0 یا math0 شروع می‌شود؛
 * پیش‌تر الگوی «math_0» و «math0» همه را به مسیر صفر می‌برد. پایه از متن فصل کتاب گرفته شده.
 */
private val MATH_BOOK_GRADES = mapOf(
    "math0-04-inverse-function" to Grade.G10,
    "math0-05-probability-rules" to Grade.G12,
    "math_02_equations" to Grade.G10,
    "math_03_functions" to Grade.G10,
    "math_03_radicals_powers" to Grade.G10,
    "math_04_functions_domain" to Grade.G10,
    "math_06_statistics_dispersion" to Grade.G10,
    "math_09_statistics_percentiles" to Grade.G10,
    "math_05c_grade11_functions_indices" to Grade.G11,
    "math_07_grade12_regression_time_series" to Grade.G11, // فصل ۳ یازدهم (شاخص‌ها و سری زمانی)
    "math_08_logic_propositions" to Grade.G11,
    "math_05_sequences_arithmetic" to Grade.G12,
    "math_05d_sequences_arithmetic_deep" to Grade.G12,
    "math_05e_sequences_geometric_deep" to Grade.G12,
    "math_07_combinatorics_probability" to Grade.G12,
)

private val BOOK_SUBJECTS_RE = Regex("""(فارسی|عربی|ریاضی و آمار|دین و زندگی|دینی|تاریخ|جغرافیا|جامعه‌شناسی|انگلیسی|نگارش|فلسفه|علوم و فنون|منطق|روان‌شناسی|اقتصاد)\s*([۱۲۳])(?![۱۲۳۴۵۶۷۸۹0-9])""")

private val TITLE_SPLIT_RE = Regex("""[\s،؛:()\[\]«»."“”!؟]+""")
private val ELEM_MID_ID_RE = Regex("""^(elem|mid)(\d)""")
private val FARSI_GRADE_ID_RE = Regex("""^(far|farsi)([123])[-_]""")
private val DINI_GRADE_ID_RE = Regex("""^dini([123])[-_]""")
private val DINI_ZERO_PAD_ID_RE = Regex("""^dini_0([123])_""")
private val HIST_GRADE_ID_RE = Regex("""^hist([123])[-_]""")
private val HIST_ZERO_PAD_ID_RE = Regex("""^hist_0([123])_""")
private val SOC_GRADE_ID_RE = Regex("""^soc([123])[-_]""")
private val GEO_GRADE_ID_RE = Regex("""^geo([123])[-_]""")
private val GEO_ZERO_PAD_ID_RE = Regex("""^geo_0([123])_""")
private val NEG_GRADE_ID_RE = Regex("""^neg([123])b?[-_]""")
private val NEG_PRAC_ID_RE = Regex("""^neg-practice-\d+-neg([123])""")
private val FON_GRADE_ID_RE = Regex("""^fon([123])[-_]""")
private val FON_PRAC_ID_RE = Regex("""^fon-practice-\d+-fon([123])""")
private val PHIL_GRADE_ID_RE = Regex("""^phil([12])[-_]""")
private val NON_GRADE_ORDINALS_RE = Regex("""(امام|روز)\s*(دهم|یازدهم|دوازدهم|نهم|هشتم|هفتم)""")
private val GRADE_78_TO_9_RE = Regex("""پایه\s*(هفتم|هشتم)\s*تا\s*نهم""")
private val GRADE_WORD_RE = Regex("""پایه\s*(اول|دوم|سوم|چهارم|پنجم|ششم|هفتم|هشتم|نهم)""")
private val GRADE_DIGIT_RE = Regex("""پایه\s*([۱۲۳۴۵۶۷۸۹])(?![۱۲۳۴۵۶۷۸۹0-9])""")
private val MID_SUBJECT_GRADE_RE = Regex("""(فارسی|ریاضی|علوم|عربی|دینی|مطالعات|پیام|هدیه|قرآن|هنر|تفکر|کارآفرینی|انگلیسی|زبان)\s+(هفتم|هشتم|نهم)\b""")
private val MULTI_GRADE_LIST_RE = Regex("""[۱۲۳]\s*،\s*[۱۲۳]\s*و\s*[۱۲۳]""")
private val VISION_GRADE_RE = Regex("""Vision\s*([123])""", RegexOption.IGNORE_CASE)
private val PRAC_ARABI_RE = Regex("arabi([123])")
private val PRAC_ELEM_RE = Regex("elem(\\d)")
private val PRAC_MID_RE = Regex("mid(\\d)")
private val PRAC_HIGH_ID_RE = Regex("(?:farsi|math|dini|geo|his|soc|eng|neg|fonoon|arooz|psy|phil|logic|fon)0?([123])")
private val PRAC_PERSIAN_BOOK_RE = Regex("(?:فارسی|عربی|ریاضی|دینی|تاریخ|جغرافیا|جامعه‌شناسی|جامعه|انگلیسی|نگارش|فلسفه|علوم و فنون(?: ادبی)?|علوم|قرآن|هدیه|پیام|هنر|تفکر|کارآفرینی)\\s*([۱۲۳])")
private val PRAC_PAYEH_DIGIT_RE = Regex("پایه\\s*([۰-۹\\d])")

private val SUBJECT_SHORT_TITLES_BY_ID: Map<String, String> by lazy {
    SubjectCatalog.subjects.associate { it.id to it.shortTitle }
}

private fun titleWords(title: String): List<String> =
    title.split(TITLE_SPLIT_RE).filter { it.isNotEmpty() }

/**
 * پایه‌ی هر درس — اول از الگوی شناسه و عنوان، folder فقط سیگنال ضعیف.
 * folder در داده قابل اتکا نیست (فارسی ۱ در folder ۱، نگارش ۳ در folder ۲،
 * دین ۳ در folder ۳)؛ پس پایه از شناسه و عنوان گرفته می‌شود.
 *
 * ترتیب اولویت (راستی‌آزمایی‌شده با پایتون روی هر ۲٬۵۹۵ درس؛ ۲٬۲۲۰ از شناسه،
 * ۱۹۶ از عنوان، ۱۷۹ از folder، ۰ پیش‌فرض):
 *  ۱) شناسه‌های مسیر صفر/مبانی (far0، math0، ar0، …) و found1406 → زیر صفر.
 *     «بنیادین N» و «پایه N» در تیتر found1406 شماره‌ی ترتیب‌اند، نه پایه
 *     (مثلاً «ریاضی پایه ۱۰ (دبستان)» درس دهم مسیر است، نه پایه‌ی دهم).
 *  ۲) elem/mid + عدد → همان پایه (اول تا نهم).
 *  ۳) شناسه‌ی کتاب انسانی + عدد (far1، dini3، neg2، …) → دهم تا دوازدهم؛
 *     فلسفه استثناست: کتاب ۱ یازدهم و کتاب ۲ دوازدهم است (فلسفه‌ی دهم نداریم).
 *  ۴) درس‌های تک‌پایه‌ای (اقتصاد دهم، روان‌شناسی یازدهم، منطق دهم، …).
 *  ۵) عنوان: واژه‌ی پایه به‌تنهایی («دهم» نه «بدهم»/«می‌دهم»، نه «امام دهم»/«روز دهم»)،
 *     «پایه N»، «فارسی ۱» و فهرست چندکتابه («فارسی ۱، ۲ و ۳» → دوازدهم).
 *  ۶) folder (ضعیف)؛ اگر هیچ‌کدام نخورد، زیر صفر.
 * پرچم: ۱۵۹ درس‌اند که پایه‌ی شناسه/عنوان با folder نمی‌خواند (بیشترین‌ها:
 * نگارش ۲۳، فارسی ۲۰، روش مطالعه ۲۰، اقتصاد ۱۷، ریاضی ۱۶، دینی ۱۶).
 */
fun ZeroLesson.hierarchyGrade(): Grade =
    hierarchyGrade(normalizedSubjectId(), subcategoryFolder())

fun ZeroLesson.hierarchyGrade(resolvedSubjectId: String, resolvedFolder: Pair<Int, String>): Grade {
    PhiloMathBookIndex1406.grade(id)?.let { return it }
    if (ZERO_TRACK_ID_RE.containsMatchIn(id)) return Grade.SUB_ZERO
    if (id.startsWith("found1406")) return Grade.SUB_ZERO
    bookGradeFromId(id)?.let { return it }
    gradeFromTitle(title)?.let { return it }
    return folderGradeFallback(resolvedSubjectId, resolvedFolder)
}

private fun bookGradeFromId(id: String): Grade? {
    if (id.startsWith("elem") && id.length >= 5 && id[4] in '1'..'9') {
        return grade1to9(id[4] - '0')
    }
    if (id.startsWith("mid") && id.length >= 4 && id[3] in '1'..'9') {
        return grade1to9(id[3] - '0')
    }
    MATH_BOOK_GRADES[id]?.let { return it }
    ELEM_MID_ID_RE.find(id)?.let { return grade1to9(it.groupValues[2].toInt()) }
    FARSI_GRADE_ID_RE.find(id)?.let { return grade10plus(it.groupValues[2].toInt()) }
    DINI_GRADE_ID_RE.find(id)?.let { return grade10plus(it.groupValues[1].toInt()) }
    DINI_ZERO_PAD_ID_RE.find(id)?.let { return grade10plus(it.groupValues[1].toInt()) }
    HIST_GRADE_ID_RE.find(id)?.let { return grade10plus(it.groupValues[1].toInt()) }
    HIST_ZERO_PAD_ID_RE.find(id)?.let { return grade10plus(it.groupValues[1].toInt()) }
    SOC_GRADE_ID_RE.find(id)?.let { return grade10plus(it.groupValues[1].toInt()) }
    GEO_GRADE_ID_RE.find(id)?.let { return grade10plus(it.groupValues[1].toInt()) }
    GEO_ZERO_PAD_ID_RE.find(id)?.let { return grade10plus(it.groupValues[1].toInt()) }
    NEG_GRADE_ID_RE.find(id)?.let { return grade10plus(it.groupValues[1].toInt()) }
    NEG_PRAC_ID_RE.find(id)?.let { return grade10plus(it.groupValues[1].toInt()) }
    FON_GRADE_ID_RE.find(id)?.let { return grade10plus(it.groupValues[1].toInt()) }
    FON_PRAC_ID_RE.find(id)?.let { return grade10plus(it.groupValues[1].toInt()) }
    if (id.startsWith("ar10-")) return Grade.G10
    if (id.startsWith("ar12") || id.startsWith("ar-tip-")) return Grade.G12
    // فلسفه: کتاب ۱ یازدهم و کتاب ۲ دوازدهم است (فلسفه‌ی دهم نداریم؛ منطق دهم است).
    PHIL_GRADE_ID_RE.find(id)?.let {
        return when (it.groupValues[1].toInt()) { 1 -> Grade.G11; else -> Grade.G12 }
    }
    if (id.startsWith("arooz12") || id.startsWith("fon12")) return Grade.G12
    if (id.startsWith("defa10")) return Grade.G10
    if (id.startsWith("psych-econ-practice-")) return Grade.G10
    if (id.startsWith("soc-practice-01")) return Grade.G10
    if (id.startsWith("soc-practice-02")) return Grade.G11
    if (id.startsWith("soc-practice-03")) return Grade.G12
    if (id.startsWith("math-practice-01") || id.startsWith("math10-")) return Grade.G10
    if (id.startsWith("math-practice-02") || id.startsWith("math11-")) return Grade.G11
    if (id.startsWith("math-practice-03") || id.startsWith("math12-")) return Grade.G12
    if (id.startsWith("ar-practice-05") || id.startsWith("ar-practice-06")) return Grade.G12
    if (id.startsWith("gen-practice-06") || id.startsWith("gen-practice-07")) return Grade.G12
    if (id.startsWith("dini-practice-06") || id.startsWith("dini-practice-07")) return Grade.G11
    if (id.startsWith("geo-practice-10") || id.startsWith("geo-practice-11")) return Grade.G11
    if (id.startsWith("phil-logic-practice-10") || id.startsWith("phil-logic-practice-11")) return Grade.G12
    if (id.startsWith("media-practice-04") || id.startsWith("media-practice-05")) return Grade.G10
    if (id.startsWith("media-practice-06")) return Grade.G12
    if (id.startsWith("eco") || id.startsWith("econ") || id.startsWith("economics") || id.startsWith("gdp1406")) return Grade.G10
    if (id.startsWith("psych") || id.startsWith("psy1406")) return Grade.G11
    if (id.startsWith("logic")) return Grade.G10
    if (id.startsWith("salamat") || id.startsWith("sal1406") || id.startsWith("sal-practice")) return Grade.G12
    if (id.startsWith("moh") || id.startsWith("moh1406") || id.startsWith("mohit")) return Grade.G11
    if (id.startsWith("resaneh") || id.startsWith("res1406")) return Grade.G10
    if (id.startsWith("family")) return Grade.G12
    if (id.startsWith("hoviyat")) return Grade.G12
    if (id.startsWith("farh") || id.startsWith("farhangian") || id.startsWith("far_")) return Grade.G12
    if (id.startsWith("final1405-") || id.startsWith("konkoor1406-")) return Grade.G12
    if (id.startsWith("persian")) return Grade.G12
    return null
}

private fun gradeFromTitle(title: String): Grade? {
    if (title.isBlank()) return null
    // «امام دهم» (امام دهم) و «روز دهم» (روز عاشورا) پایه نیستند.
    val clean = if (title.contains("امام") || title.contains("روز")) {
        NON_GRADE_ORDINALS_RE.replace(title, "")
    } else {
        title
    }
    val words = titleWords(clean)
    if ("دوازدهم" in words) return Grade.G12
    if ("یازدهم" in words) return Grade.G11
    if ("دهم" in words) return Grade.G10
    GRADE_78_TO_9_RE.find(clean)?.let { return Grade.G9 }
    GRADE_WORD_RE.find(clean)?.let {
        return grade1to9(
            when (it.groupValues[1]) {
                "اول" -> 1; "دوم" -> 2; "سوم" -> 3; "چهارم" -> 4; "پنجم" -> 5
                "ششم" -> 6; "هفتم" -> 7; "هشتم" -> 8; else -> 9
            }
        )
    }
    GRADE_DIGIT_RE.find(clean)?.let {
        return grade1to9(persianDigitToInt(it.groupValues[1].first()) ?: 9)
    }
    MID_SUBJECT_GRADE_RE.find(clean)?.let {
        return when (it.groupValues[2]) { "هفتم" -> Grade.G7; "هشتم" -> Grade.G8; else -> Grade.G9 }
    }
    if (MULTI_GRADE_LIST_RE.containsMatchIn(clean)) return Grade.G12
    BOOK_SUBJECTS_RE.find(clean)?.let {
        val digit = persianDigitToInt(it.groupValues[2].first()) ?: 3
        if (it.groupValues[1] == "فلسفه") {
            return if (digit == 1) Grade.G11 else Grade.G12
        }
        return grade10plus(digit)
    }
    VISION_GRADE_RE.find(clean)?.let {
        return grade10plus(it.groupValues[1].toInt())
    }
    return null
}

/** سیگنال ضعیف folder؛ فقط وقتی شناسه و عنوان هیچ پایه‌ای ندادند. */
private fun ZeroLesson.folderGradeFallback(
    resolvedSubjectId: String = normalizedSubjectId(),
    resolvedFolder: Pair<Int, String> = subcategoryFolder()
): Grade {
    val (folderNum, folderTitle) = resolvedFolder
    if ("مباحث تکمیلی" in folderTitle) return Grade.G12
    if (folderNum == 20) return guessPracticeGrade()
    if (resolvedSubjectId in DIRECT_FOLDER_SUBJECTS) {
        return when (folderNum) {
            1 -> Grade.G1
            2 -> Grade.G2
            3 -> Grade.G3
            4 -> Grade.G4
            5 -> Grade.G5
            6 -> Grade.G6
            7 -> Grade.G7
            8 -> Grade.G8
            9 -> Grade.G9
            10 -> Grade.G10
            11 -> Grade.G11
            12 -> Grade.G12
            else -> Grade.SUB_ZERO
        }
    }
    return when (folderNum) {
        1 -> Grade.SUB_ZERO
        2 -> Grade.G10
        3 -> Grade.G11
        4 -> Grade.G12
        5 -> Grade.G1
        6 -> Grade.G2
        7 -> Grade.G3
        8 -> Grade.G4
        9 -> Grade.G5
        10 -> Grade.G6
        11 -> Grade.G7
        12 -> Grade.G8
        13 -> Grade.G9
        else -> Grade.SUB_ZERO
    }
}

private fun grade1to9(n: Int): Grade = when (n) {
    1 -> Grade.G1
    2 -> Grade.G2
    3 -> Grade.G3
    4 -> Grade.G4
    5 -> Grade.G5
    6 -> Grade.G6
    7 -> Grade.G7
    8 -> Grade.G8
    else -> Grade.G9
}

private fun grade10plus(n: Int): Grade = when (n) {
    1 -> Grade.G10
    2 -> Grade.G11
    else -> Grade.G12
}

private fun persianDigitToInt(c: Char): Int? = when (c) {
    in '۰'..'۹' -> c - '۰'
    in '0'..'9' -> c - '0'
    else -> null
}

/**
 * حدس پایه برای تمرین‌های folder ۲۰ از روی id و عنوان.
 * همه‌ی ۵۳۴ تمرین فعلی با این قاعده‌ها پوشش داده می‌شوند (فهرست کامل در
 * ~/workspace/myapp-work/folder20-grade-guesses.json)؛ اگر هیچ قاعده‌ای
 * نخورد، G12 برمی‌گردد تا تمرین به انتهای پایه‌ی دوازدهم برود، نه اول.
 * قاعده‌ها به ترتیب اولویت‌اند؛ «اقتصاد» فقط پایه‌ی دهم دارد، «انسان و محیط
 * زیست» فقط یازدهم و «سلامت و بهداشت» فقط دوازدهم.
 */
private val PRAC_GRADE_WORDS = listOf(
    "دوازدهم" to Grade.G12, "یازدهم" to Grade.G11, "دهم" to Grade.G10,
    "نهم" to Grade.G9, "هشتم" to Grade.G8, "هفتم" to Grade.G7
)

fun ZeroLesson.guessPracticeGrade(): Grade {
    val haystack = "$id $title"
    PRAC_ARABI_RE.find(haystack)?.let {
        return grade10plus(it.groupValues[1].toInt())
    }
    PRAC_ELEM_RE.find(haystack)?.let {
        return grade1to9(it.groupValues[1].toInt())
    }
    PRAC_MID_RE.find(haystack)?.let {
        return grade1to9(it.groupValues[1].toInt())
    }
    PRAC_HIGH_ID_RE.find(haystack)?.let { return grade10plus(it.groupValues[1].toInt()) }
    if ("اقتصاد" in haystack) return Grade.G10
    PRAC_PERSIAN_BOOK_RE.find(haystack)?.let {
        return grade10plus(persianDigitToInt(it.groupValues[1].first()) ?: 3)
    }
    if ("انسان و محیط زیست" in haystack) return Grade.G11
    if ("سلامت و بهداشت" in haystack) return Grade.G12
    for ((word, grade) in PRAC_GRADE_WORDS) {
        if (word in haystack) return grade
    }
    PRAC_PAYEH_DIGIT_RE.find(haystack)?.let {
        val n = persianDigitToInt(it.groupValues[1].first()) ?: return@let
        if (n in 1..9) return grade1to9(n)
    }
    return Grade.G12
}

/** نوع محتوای هر درس از روی folder و عنوان (فقط فراداده؛ در sort بی‌اثر است چون sectionNumber یکتاست). */
fun ZeroLesson.hierarchySectionType(folderNum: Int): SectionType {
    if (folderNum == 20) return SectionType.TEST
    return when {
        "روش مطالعه" in title -> SectionType.METHOD
        "تست" in title -> SectionType.TEST
        title.startsWith("مرور") || "مرور و جمع‌بندی" in title -> SectionType.REVIEW
        "جمع‌بندی" in title || "جمع بندی" in title || title.startsWith("نکته") -> SectionType.NOTES
        else -> SectionType.LESSON
    }
}

/**
 * نام کتاب هر درس: اول «— کتاب X» را از تیتر folder می‌گیرد؛ اگر نبود،
 * «موضوع + پایه» می‌سازد؛ درس مبانی (پایه‌ی زیر صفر) کتاب ندارد.
 * توجه: folder ۱ همیشه مبانی نیست (فارسی ۱ در folder ۱ است)؛ پس شرط «مبانی»
 * روی پایه‌ی اشتقاق‌شده (شناسه/عنوان) است، نه روی شماره‌ی folder.
 */
fun ZeroLesson.hierarchyBookTitle(): String {
    val folder = subcategoryFolder()
    val normSubject = normalizedSubjectId()
    val grade = hierarchyGrade(normSubject, folder)
    return hierarchyBookTitle(normSubject, folder.second, grade)
}

fun ZeroLesson.hierarchyBookTitle(
    resolvedSubjectId: String,
    resolvedFolderTitle: String,
    resolvedGrade: Grade
): String {
    val afterKetab = resolvedFolderTitle.substringAfter("کتاب ", "").trim()
    if (afterKetab.isNotBlank()) return afterKetab
    if (resolvedGrade == Grade.SUB_ZERO) return "مبانی و پیش‌نیازها"
    val short = SUBJECT_SHORT_TITLES_BY_ID[resolvedSubjectId]?.ifBlank { null } ?: resolvedSubjectId
    return "$short ${resolvedGrade.label}"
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
    "fonoon_04_grade12_lafo_nashr_esloob_hasan" -> "📚 مطابق درس ۶، ۹ و ۱۲ علوم و فنون ادبی ۳ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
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
    "phil_05_grade12_existence_quiddity" -> "📚 مطابق درس ۱ کتاب فلسفه ۲ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "phil_06_grade12_causality_motion_schools" -> "📚 مطابق درس ۳، ۱۰ و ۱۱ کتاب فلسفه ۲ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "phil_07_grade12_mulla_sadra_and_theology" -> "📚 مطابق درس ۵ و ۶ کتاب فلسفه ۲ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "phil2-02-jahan-momkenat" -> "📚 مطابق درس ۲ کتاب فلسفه ۲ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "phil2-04-kodam-tasvir" -> "📚 مطابق درس ۴ کتاب فلسفه ۲ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "phil2-07-aghl-1" -> "📚 مطابق درس ۷ کتاب فلسفه ۲ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "phil2-08-aghl-2" -> "📚 مطابق درس ۸ کتاب فلسفه ۲ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "phil2-09-aghaz-falsafeh" -> "📚 مطابق درس ۹ کتاب فلسفه ۲ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "phil2-10-dowreh-miyani" -> "📚 مطابق درس ۱۰ کتاب فلسفه ۲ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "phil2-11-dowran-motakhkher" -> "📚 مطابق درس ۱۱ کتاب فلسفه ۲ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "phil2-12-hekmat-moaser" -> "📚 مطابق درس ۱۲ کتاب فلسفه ۲ — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "phil_08_konkoor_100_master_tables" -> "📚 جداول جامع ۱۰۰٪ منطق دهم (۱۴۰۳)، فلسفه ۱ یازدهم (۱۴۰۴) و فلسفه ۲ دوازدهم (۱۴۰۵)"
    "phil_09_khodemoni_philosophy_11_12_complete" -> "📚 آموزش کاملاً خودمونی و بدون کلمات پیچیده کل فلسفه یازدهم (چاپ ۱۴۰۴) و دوازدهم (چاپ ۱۴۰۵)"
    "philo_07_mnemonics_final20" -> "📚 مطابق کلیدواژه‌های تستی منطق دهم (۱۴۰۳)، فلسفه ۱ یازدهم (۱۴۰۴) و فلسفه ۲ دوازدهم (۱۴۰۵)"

    // History & Geography
    "hist_01_grade10_1403" -> "📚 صفحه ۰ تا آخر کتاب تاریخ ۱ (ایران و جهان باستان) — پایه دهم انسانی (چاپ ۱۴۰۳، کد ۱۱۰۲۱۹)"
    "hist_02_grade11_1404" -> "📚 صفحه ۰ تا آخر کتاب تاریخ ۲ (تاریخ اسلام و ایران تا پایان صفویه) — پایه یازدهم انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۱۹)"
    "hist_03_grade12_1405" -> "📚 صفحه ۰ تا آخر کتاب تاریخ ۳ (ایران و جهان معاصر) — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"
    "hist_04_treaties_kings_konkoor_tables" -> "📚 جداول جامع عهدنامه‌ها، شاهان و مناصب دیوانی تاریخ ۱ (۱۴۰۳)، ۲ (۱۴۰۴) و ۳ (۱۴۰۵) ویژه کنکور ۱۴۰۶"
    "geo_01_grade10_1403" -> "📚 صفحه ۰ تا آخر کتاب جغرافیای ایران (۳ فصل و ۱۰ درس کامل) — پایه دهم انسانی (چاپ ۱۴۰۳ ویژه کنکور ۱۴۰۶)"
    "geo_02_grade11_1404" -> "📚 صفحه ۰ تا آخر کتاب جغرافیا ۲ (ناحیه‌ای جهان) — پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶)"
    "geo_03_grade12_1405" -> "📚 صفحه ۰ تا آخر کتاب جغرافیا ۳ (کاربردی) — پایه دوازدهم انسانی (چاپ ۱۴۰۵ ویژه کنکور ۱۴۰۶)"

    // Sociology, Psychology & Economics
    "soc_01_grade10_1403_complete" -> "📚 صفحه ۰ تا آخر کتاب جامعه‌شناسی ۱ (بخش اول: کنش، فرهنگ، ارزش و هنجار) — پایه دهم انسانی (چاپ ۱۴۰۳)"
    "soc_01b_grade10_identity_mobility_control" -> "📚 صفحه ۰ تا آخر کتاب جامعه‌شناسی ۱ (بخش دوم: هویت، جامعه‌پذیری، تحرک و کج‌روی) — پایه دهم انسانی (چاپ ۱۴۰۳)"
    "soc_02_grade11_1404_complete" -> "📚 صفحه ۰ تا آخر کتاب جامعه‌شناسی ۲ (بخش اول: فرهنگ جهانی و استعمار) — پایه یازدهم انسانی (چاپ ۱۴۰۴)"
    "soc_02b_grade11_west_islam_modernity" -> "📚 صفحه ۰ تا آخر کتاب جامعه‌شناسی ۲ (بخش دوم: رنسانس، روشنگری، اومانیسم، سکولاریسم و بیداری اسلامی) — پایه یازدهم (چاپ ۱۴۰۴)"
    "soc_03_grade12_1405_complete" -> "📚 صفحه ۰ تا آخر کتاب جامعه‌شناسی ۳ (درس ۱ تا ۱۰: ذخیره دانشی تا افق علوم اجتماعی در جهان اسلام) — پایه دوازدهم انسانی (چاپ ۱۴۰۵، کد ۱۱۲۲۲۲)"
    "psych_01_grade11_1404_complete" -> "📚 صفحه ۰ تا آخر کتاب روان‌شناسی یازدهم (فصل ۱ تا ۸ کامل) — پایه یازدهم انسانی (چاپ ۱۴۰۴ ویژه کنکور ۱۴۰۶)"
    "psych_02_sensation_memory_forgetting" -> "📚 مطابق فصل ۳ و ۴ روان‌شناسی یازدهم (چاپ ۱۴۰۴) — احساس، توجه، ادراک، حافظه و تداخل پیش‌گستر و پس‌گستر"
    "econ_01_grade10_1403_complete" -> "📚 صفحه ۰ تا آخر کتاب اقتصاد (بخش اول: کسب‌وکار، هزینه فرصت، عرضه و تقاضا) — پایه دهم انسانی (چاپ ۱۴۰۳)"
    "econ_02_math_problems_shortcuts_100" -> "📚 شگردهای ۵ ثانیه‌ای و بدون فرمول برای حل تمام ۱۰ تیپ مسائل ریاضی اقتصاد دهم (چاپ ۱۴۰۳ ویژه ۱۰۰ زدن کنکور ۱۴۰۶)"
    "econ_03_gdp_inflation_unemployment_budget" -> "📚 مطابق فصل ۳ تا ۵ کتاب اقتصاد دهم (چاپ ۱۴۰۳) — پول، بانکداری اسلامی (مضاربه، جعاله...)، تورم، بیکاری و مالیات"

    // Din o Zendegi, Farsi, Farhangian & Remaining Humanities Textbooks
    "dini_01_grade10_1403_complete" -> "📚 صفحه ۰ تا آخر کتاب دین و زندگی ۱ (درس ۱ تا ۱۲ کامل + پیام آیات) — پایه دهم انسانی (چاپ ۱۴۰۳)"
    "dini_02_grade11_1404_complete" -> "📚 صفحه ۰ تا آخر کتاب دین و زندگی ۲ اختصاصی انسانی (درس ۱ تا ۱۸ کامل) — پایه یازدهم انسانی (چاپ ۱۴۰۴)"
    "dini_03_grade12_1405_complete" -> "📚 صفحه ۰ تا آخر کتاب دین و زندگی ۳ اختصاصی انسانی (درس ۱ تا ۱۰: توحید ذاتی/صفاتی/افعالی/عملی و قضا و قدر) — دوازدهم (چاپ ۱۴۰۵)"
    "far_05_dini_farhangian_ensani" -> "📚 مطابق منتخبی از دین و زندگی دهم (چاپ ۱۴۰۳)، یازدهم (چاپ ۱۴۰۴) و دوازدهم انسانی (چاپ ۱۴۰۵)"
    "far_08_dini_complete_10_11_12_1406" -> "📚 بانک جامع پیام آیات و روایات دین و زندگی ۱ (۱۴۰۳)، ۲ (۱۴۰۴) و ۳ (۱۴۰۵) ویژه کنکور و نهایی"
    "far_09_farsi_grammar_1_to_12_1406" -> "📚 صفحه ۰ تا آخر دستور زبان فارسی از اول ابتدایی تا فارسی ۳ دوازدهم (چاپ ۱۴۰۵)"
    "farsi_02_vocab_spelling_3_realms" -> "📚 مطابق فارسی ۱ (۱۴۰۳)، ۲ (۱۴۰۴) و ۳ (۱۴۰۵) — کلیدهای ۱۰۰٪ املا (حروف هم‌آوا)، ساختمان واژه و قلمروها"
    "gen_01_salamat_grade12_1405" -> "📚 صفحه ۰ تا آخر کتاب سلامت و بهداشت — پایه دوازدهم (چاپ ۱۴۰۵ ویژه امتحان نهایی)"
    "far_10_remaining_humanities_books_10_11_12" -> "📚 جمع‌بندی سلامت و بهداشت دوازدهم (۱۴۰۵)، مدیریت خانواده و هویت اجتماعی ۱۲، محیط زیست ۱۱، سواد رسانه‌ای و کارآفرینی ۱۰"
    "far_01_roadmap_1406" -> "📚 مطابق دفترچه اختصاصی فرهنگیان ۱۴۰۶ و سند تحول بنیادین آموزش و پرورش (۶ ساحت تربیتی)"
    "far_02_gharaati_talim" -> "📚 صفحه ۰ تا آخر کتاب «مهارت‌های معلمی» استاد محسن قرائتی (فصل ۱، ۲ و ۳) ویژه کنکور ۱۴۰۶"
    "far_03_teacher_intelligence" -> "📚 مطابق سرفصل هوش و استعداد معلمی دفترچه اختصاصی کنکور فرهنگیان ۱۴۰۶"
    "far_06_comprehensive_interview_scenarios" -> "📚 مطابق کانون ارزیابی فرهنگیان ۱۴۰۶ + سناریوهای مصاحبه تخصصی"
    "far_04_interview_humanities" -> "📚 مطابق گزینش عقیدتی-سیاسی و احکام و تاریخ اسلام کنکور فرهنگیان ۱۴۰۶"
    "far_07_konkoor_full_package_humanities_tables" -> "📚 جداول جامع فول‌پکیج کنکور انسانی و فرهنگیان ۱۴۰۶"
    "farhangian_04_mnemonics_final20" -> "📚 مطابق رمزهای طلایی دفترچه فرهنگیان ۱۴۰۶ و ۲۰ امتحان نهایی دروس انسانی"
    "arabic_step06_all_8_abwab_master_table" -> "📚 پله ۶ عربی (پایه دهم، چاپ ۱۴۰۳): جدول فوق‌منظم ۸ باب ثلاثی مزید و فعل مجهول با اعراب کامل"
    "arabic_step11_mansoobat_estisna_monada_table" -> "📚 پله ۱۱ عربی (پایه دوازدهم، چاپ ۱۴۰۵): جدول جامع مفعول مطلق، حال، تمییز، استثناء، منادا و لای نفی جنس"
    "english_step11_passive_conditionals_relative_tags" -> "📚 پله ۱۱ زبان انگلیسی (Vision 3 — پایه دوازدهم، چاپ ۱۴۰۵): جدول جامع جملات مجهول، Tag Question، ضمایر موصولی و شرطی نوع ۱ و ۲"
    "soc_master_10_11_12_full_encyclopedia" -> "📚 دایرةالمعارف جامع جامعه‌شناسی ۱، ۲ و ۳ با جدول مقایسه‌ای ۳ رویکرد تبیینی، تفسیری و انتقادی"
    "far_03a_verbal_logical_math_intelligence_full" -> "📚 دایرةالمعارف جامع هوش و استعداد معلمی فرهنگیان (کلامی، منطقی، تحلیلی، ریاضی و فضایی)"

    // 46 Newly Added Official Ministry of Education (chap.sch.ir) Complete Chapter Lessons
    "math_03_functions" -> "📚 مطابق فصل ۲ ریاضی و آمار ۱ — پایه دهم انسانی (چاپ ۱۴۰۳، کد ۱۱۰۲۱۵: مفهوم تابع، دامنه و برد)"
    "math_05c_grade11_functions_indices" -> "📚 مطابق فصل ۲ و ۳ ریاضی و آمار ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۱۵: توابع پلکانی، نمایی و شاخص‌های آماری)"
    "arabic_02_feal_bab_majhool" -> "📚 مطابق درس ۳ تا ۸ عربی، زبان قرآن ۱ — پایه دهم انسانی (چاپ ۱۴۰۳، کد ۱۱۰۲۱۱: ۸ باب مزید و فعل مجهول)"
    "arabic_11_ch1_tafzeel_makan_zaman" -> "📚 مطابق درس ۱ و ۲ عربی، زبان قرآن ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۱۱: اسم تفضیل، مکان، زمان و خطاهای ترجمه)"
    "arabic_11_ch2_shart_and_naqeseh" -> "📚 مطابق درس ۳ و ۴ عربی، زبان قرآن ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۱۱: اسلوب شرط و افعال ناقصه)"
    "arabic_11_ch3_moqarabeh_vasfiyeh_huruf" -> "📚 مطابق درس ۴، ۵ و ۶ عربی، زبان قرآن ۲ انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۱۱: مضارع منصوب، الجملة بعد النکرة، حروف جازمه) + پیش‌خوانی حروف مشبهه (عربی ۳ درس ۱) و افعال مقاربه (تکمیلی)"
    "english_10_vision1_lesson1_saving_nature" -> "📚 مطابق درس ۱ و ۲ کتاب Vision 1 — پایه دهم (چاپ ۱۴۰۳، کد ۱۱۰۲۱۲: Saving Nature, Future Will / Be going to)"
    "english_10_vision1_lesson2_wonders_creation" -> "📚 مطابق درس ۲ و ۳ کتاب Vision 1 — پایه دهم (چاپ ۱۴۰۳، کد ۱۱۰۲۱۲: Wonders of Creation, Comparatives & Superlatives)"
    "english_10_vision1_lesson3_value_knowledge" -> "📚 مطابق درس ۳ و ۴ کتاب Vision 1 — پایه دهم (چاپ ۱۴۰۳، کد ۱۱۰۲۱۲: Value of Knowledge, Past Progressive, Reflexive & Modals)"
    "english_11_vision2_lesson1_healthy_lifestyle" -> "📚 مطابق درس ۱ کتاب Vision 2 — پایه یازدهم (چاپ ۱۴۰۴، کد ۱۱۱۲۱۲: Gifts of Youth & Healthy Lifestyle, Countable/Uncountable & Present Perfect)"
    "english_11_vision2_lesson2_gerund_infinitive" -> "📚 مطابق درس ۲ کتاب Vision 2 — پایه یازدهم (چاپ ۱۴۰۴، کد ۱۱۱۲۱۲: Gerunds, Infinitives & Present Perfect For/Since)"
    "english_11_vision2_lesson3_culture_and_art" -> "📚 مطابق درس ۳ کتاب Vision 2 — پایه یازدهم (چاپ ۱۴۰۴، کد ۱۱۱۲۱۲: Art & Culture, Conditional Type 1 & Phrasal Verbs)"
    "arooz_00_bahr_barcode" -> "📚 مطابق علوم و فنون ادبی ۲ و ۳ (چاپ ۱۴۰۴ و ۱۴۰۵) — جدول بارکد ۴ رقمی بحرها و تشخیص فوری اوزان"
    "arooz_10_ch2_ghafieh_tabsareha" -> "📚 مطابق درس ۹ و ۱۲ علوم و فنون ادبی ۱ — پایه دهم انسانی (چاپ ۱۴۰۳، کد ۱۱۰۲۱۸: قواعد، حروف و تبصره‌های قافیه)"
    "arooz_11_ch2_nahamsan_meters" -> "📚 مطالعهٔ تکمیلی: اوزان ناهمسان در کتاب علوم و فنون ادبی ۳ (دوازدهم) آموزش داده می‌شود؛ اوزان همسان و دولختی فنون ۲ در درس‌های ۵، ۸ و ۱۱ (کد ۱۱۱۲۰۳) است"
    "fonoon_01_bayani_figures" -> "📚 مطابق درس ۲، ۵، ۸ و ۱۱ علوم و فنون ادبی ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۰۳: تشبیه، استعاره، مجاز و کنایه)"
    "philo_03_logic_syllogism_conditional" -> "📚 مطابق درس ۸، ۹ و ۱۰ منطق — پایه دهم انسانی (چاپ ۱۴۰۳، کد ۱۱۰۲۲۰: قیاس اقترانی، قیاس استثنایی و مغالطات)"
    "logic_10_lesson1_2_concepts_terms" -> "📚 مطابق درس ۱ و ۲ منطق — پایه دهم انسانی (چاپ ۱۴۰۳، کد ۱۱۰۲۲۰: تفکر، تصور و تصدیق، دلالت و اقسام الفاظ)"
    "logic_10_lesson3_4_relations_five_universals" -> "📚 مطابق درس ۳ و ۴ منطق — پایه دهم انسانی (چاپ ۱۴۰۳، کد ۱۱۰۲۲۰: مفاهیم جزئی و کلی، نسب اربع و کلیات خمس)"
    "logic_10_lesson5_definitions" -> "📚 مطابق درس ۵ منطق — پایه دهم انسانی (چاپ ۱۴۰۳، کد ۱۱۰۲۲۰: تعریف، حد و رسم، شروط تعریف و تقسیم منطقی)"
    "philo_04_grade11_history_epistemology" -> "📚 مطابق درس ۱ تا ۱۲ فلسفه ۱ — پایه یازدهم انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۲۶: تاریخ فلسفه یونان و اسلامی و معرفت‌شناسی)"
    "soc_10_ch1_human_social_action" -> "📚 مطابق درس ۱ تا ۴ جامعه‌شناسی ۱ — پایه دهم انسانی (چاپ ۱۴۰۳: کنش‌های ما، پدیده‌های اجتماعی، جهان اجتماعی، اجزا و لایه‌های جهان اجتماعی)"
    "soc_10_ch2_culture_layers_values" -> "📚 مطابق درس ۵ تا ۹ جامعه‌شناسی ۱ — پایه دهم انسانی (چاپ ۱۴۰۳: جهان‌های اجتماعی، پیامدها و ارزیابی، هویت، بازتولید هویت اجتماعی)"
    "soc_11_ch1_cultural_world_globalization" -> "📚 مطابق درس ۱ تا ۷ جامعه‌شناسی ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴: جهان فرهنگی، فرهنگ جهانی، نمونه‌های فرهنگ جهانی، باورها و ارزش‌های بنیادین فرهنگ غرب، تکوین فرهنگ معاصر غرب، جامعه جهانی)"
    "soc_12_ch1_three_approaches_social_sciences" -> "📚 مطابق درس ۱ تا ۵ جامعه‌شناسی ۳ — پایه دوازدهم انسانی (چاپ ۱۴۰۵، کد ۱۱۲۲۲۲: ذخیره دانشی، علوم اجتماعی، نظم اجتماعی، کنش اجتماعی، معنای زندگی)"
    "geo_10_ch1_location_topography_climate_rivers" -> "📚 مطابق درس ۳ تا ۶ جغرافیای ایران — پایه دهم (چاپ ۱۴۰۳، کد ۱۱۰۲۱۸: موقعیت، ناهمواری‌ها، آب‌وهوا و منابع آب ایران)"
    "geo_10_ch3_economy_transport_borders" -> "📚 مطابق درس ۸ و ۱۰ جغرافیای ایران — پایه دهم (چاپ ۱۴۰۳، کد ۱۱۰۲۱۸: تقسیمات کشوری و توان‌های اقتصادی ایران)"
    "geo_11_ch1_regions_biomes_culture" -> "📚 مطابق درس ۱ تا ۸ جغرافیا ۲ (ناحیه‌ای) — پایه یازدهم انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۱۸: مفهوم ناحیه، زیست‌بوم‌ها و نواحی فرهنگی)"
    "geo_11_ch3_case_studies_sw_asia_europe" -> "📚 مطابق مطالعه‌های موردی جغرافیا ۲ (ناحیه‌ای) — پایه یازدهم انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۱۸: نپال، ناحیه فرهنگی جهان اسلام، خلیج فارس و اتحادیه اروپا)"
    "geo_12_ch1_applied_geography_hazards" -> "📚 مطابق درس ۱ تا ۴ جغرافیا ۳ (کاربردی) — پایه دوازدهم انسانی (چاپ ۱۴۰۵، کد ۱۱۲۲۱۸: شهر و روستا، مخاطرات طبیعی و مدیریت بحران)"
    "dini_10_ch1_purpose_creation_theology" -> "📚 مطابق درس ۱ تا ۱۲ دین و زندگی ۱ — پایه دهم انسانی (چاپ ۱۴۰۳، کد ۱۱۰۲۰۵)"
    "dini_10_ch3_friendship_ethics_society" -> "📚 مطابق درس ۸ تا ۱۳ دین و زندگی ۱ — پایه دهم انسانی (چاپ ۱۴۰۵، کد ۱۱۰۲۰۵: فرجام کار، آهنگ سفر، اعتماد بر او، نماز و روزه، آراستگی و پوشیدگی)"
    "dini_11_ch1_divine_guidance_quran_prophet" -> "📚 مطابق درس ۱ تا ۵ دین و زندگی ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۱۴: هدایت الهی، اعجاز قرآن و ختم نبوت)"
    "dini_11_ch3_imams_life_ghaybat_velayat" -> "📚 مطابق درس ۹ تا ۱۴ دین و زندگی ۲ — پایه یازدهم انسانی (چاپ ۱۴۰۴، کد ۱۱۱۲۱۴: سیره ائمه ع، عصر غیبت، ولایت فقیه و انتظار)"
    "farsi_10_ch2_literary_intellectual_realms" -> "📚 مطابق درس ۱ تا ۱۸ فارسی ۱ — پایه دهم (چاپ ۱۴۰۳، کد ۱۱۰۲۰۱: قلمرو ادبی، فکری، املا و تاریخ ادبیات)"
    "farsi_12_ch1_syntax_noun_phrase_realms" -> "📚 مطابق درس ۱ تا ۱۸ فارسی ۳ — پایه دوازدهم (چاپ ۱۴۰۵، کد ۱۱۲۲۰۱: قلمرو زبانی، گروه اسمی، وابسته‌ها و شمارش واژه)"
    "farsi_12_ch2_final_exam_vocab_spelling_authors" -> "📚 مطابق درس ۱ تا ۱۸ فارسی ۳ — پایه دوازدهم (چاپ ۱۴۰۵، کد ۱۱۲۲۰۱: قلمرو ادبی و فکری، هم‌آواها و تاریخ ادبیات نهایی)"
    "salamat_01_health_dimensions_nutrition_bmi" -> "📚 مطابق فصل ۱ تا ۳ سلامت و بهداشت — پایه دوازدهم (چاپ ۱۴۰۵، کد ۱۱۲۲۰۸: ابعاد سلامت، تغذیه سالم، BMI و سطوح پیشگیری)"

    else -> {
        val folder = subcategoryFolder()
        val normSubject = normalizedSubjectId()
        val resolvedGrade = hierarchyGrade(normSubject, folder)
        val subjShort = SUBJECT_SHORT_TITLES_BY_ID[normSubject]?.ifBlank { null }
            ?: SubjectCatalog.getSubjectById(normSubject).shortTitle
        val spec = resolvedGrade.konkoor1406EditionSpec()
        when (resolvedGrade) {
            Grade.SUB_ZERO ->
                "📚 مطابق مبانی پیش‌نیاز $subjShort (${spec.academicYear} — چاپ ${spec.printYear} ویژه کنکور ۱۴۰۶)"
            Grade.G1, Grade.G2, Grade.G3, Grade.G4, Grade.G5, Grade.G6,
            Grade.G7, Grade.G8, Grade.G9 ->
                "📚 مطابق کتاب رسمی $subjShort — پایه ${resolvedGrade.label} (چاپ ${spec.printYear}، سال تحصیلی ${spec.academicYear})"
            Grade.G10, Grade.G11, Grade.G12 ->
                "📚 مطابق کتاب رسمی $subjShort — پایه ${resolvedGrade.label} (چاپ ${spec.printYear} ویژه کنکور ۱۴۰۶)"
        }
    }
}

/**
 * Enforces strict prerequisite step-by-step ordering within every subject so that
 * a student starting at "below zero" (-0) learns Lesson 1 before Lesson 2, Lesson 2 before Lesson 3, etc.
 */
fun ZeroLesson.prerequisiteStepOrder(): Int {
    val cached = cachedPrerequisiteStepOrder
    if (cached != Int.MIN_VALUE) return cached
    val resolved = computePrerequisiteStepOrder()
    cachedPrerequisiteStepOrder = resolved
    return resolved
}

private fun ZeroLesson.computePrerequisiteStepOrder(): Int = when (id) {
    // 1. ARABIC: Strict step-by-step order from alphabet/diacritics -> pronouns -> 14 sighas -> Grade 10 -> Grade 11 -> Grade 12 -> Konkoor Mastery
    "arabic_01_word_types_pronouns" -> 3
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
    "english_01_sentence_zero" -> 3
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
    // فنون ۱ درس‌به‌درس: منفی تا ۱۲ درس رسمی، اول پوشهٔ دهم و به ترتیب کتاب بیایند.
    "fon1-01-mabani-tahlil-matn" -> -99
    "fon1-02-sazeha-avamel-sher" -> -98
    "fon1-03-vajarayi-vazhearayi" -> -97
    "fon1-04-tarikh-adabiat-pish-az-eslam" -> -96
    "fon1-05-hamahangi-pareha-kalam" -> -95
    "fon1-06-saj-anvae" -> -94
    "fon1-07-sabk-khorasani" -> -93
    "fon1-08-vazn-sher-farsi" -> -92
    "fon1-09-movazene-tarsi" -> -91
    "fon1-10-sadehaye-5-6" -> -90
    "fon1-11-ghafieh" -> -89
    "fon1-12-jenas-anvae" -> -88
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

    // 7. PHILOSOPHY (فلسفه ۱ یازدهم و فلسفه ۲ دوازدهم): Lesson 1..12 Grade 11 -> Lesson 1..12 Grade 12 -> Master Tables
    "phil_11_ch1_what_is_philosophy_greeks" -> 1
    "phil_11_ch2_epistemology_knowledge" -> 2
    "phil_11_ch3_islamic_philosophy_ethics" -> 3
    "phil_04_grade11_history_epistemology" -> 4
    "philo_04_grade11_history_epistemology" -> 5
    "phil_09_khodemoni_philosophy_11_12_complete" -> 6
    "phil_05_grade12_existence_quiddity" -> 7
    "phil2-02-jahan-momkenat" -> 8
    "phil_06_grade12_causality_motion_schools" -> 9
    "phil2-04-kodam-tasvir" -> 10
    "phil_07_grade12_mulla_sadra_and_theology" -> 11
    "phil2-07-aghl-1" -> 12
    "phil2-08-aghl-2" -> 13
    "phil2-09-aghaz-falsafeh" -> 14
    "phil2-10-dowreh-miyani" -> 15
    "phil2-11-dowran-motakhkher" -> 16
    "phil2-12-hekmat-moaser" -> 17
    "phil_08_konkoor_100_master_tables" -> 18
    "philo_07_mnemonics_final20" -> 19

    // 8. SOCIOLOGY: Step-by-step from zero dictionary -> elementary -> Grade 10 -> Grade 11 -> Grade 12 -> Full Encyclopedia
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

    // 18. HEALTH & HYGIENE 12:
    "salamat_01_health_dimensions_nutrition_bmi" -> 1
    "gen_01_salamat_grade12_1405" -> 2
    "salamat_02_diseases_communicable_non" -> 3
    "salamat_03_mental_health_first_aid" -> 4
    "salamat_master_grade12_final20" -> 5

    // 19. MEDIA LITERACY 10, ENVIRONMENT 11, FAMILY 12:
    "far_10_remaining_humanities_books_10_11_12" -> 7

    // 20. STUDY METHODS:

    else -> 50 + orderIndex
}

data class LessonPrerequisiteLink(
    val prerequisiteLessonId: String,
    val prerequisiteTitle: String,
    val prerequisiteBadge: String,
    val note: String
)

fun ZeroLesson.getPrerequisiteLinks(allLessons: List<ZeroLesson>): List<LessonPrerequisiteLink> =
    PrerequisiteGraphResolver.resolve(this, allLessons)

private val LEADING_INDEX_RE = Regex("^[۰-۹\\d]+\\.\\s*")
private val TEXTBOOK_RANGE_RE = Regex("^درس\\s+[۰-۹\\d]+\\s*(تا|و|،)")
private val ZERO_STEP_RE = Regex("^درس\\s+زیرِ?\\s*صفر\\s*(.*)$")
private val SINGLE_STEP_RE = Regex("^(?:درس|پله|گام)\\s+[۰-۹\\d]+\\s*(.*)$")

internal fun intToPersianDigits(value: Int): String {
    if (value in 0..9) return ('۰' + value).toString()
    val str = value.toString()
    val sb = StringBuilder(str.length)
    for (i in 0 until str.length) {
        val ch = str[i]
        sb.append(if (ch in '0'..'9') ('۰' + (ch - '0')) else ch)
    }
    return sb.toString()
}

/**
 * Normalizes the leading lesson number in `rawTitle` so that every lesson in a subject
 * is sequentially titled "درس ۱", "درس ۲", ..., "درس N" matching its exact row badge `stepNum`
 * without deleting a single word of the topic or textbook chapter description.
 */
fun normalizeSequentialLessonTitle(rawTitle: String, stepNum: Int): String {
    val persianStep = intToPersianDigits(stepNum)

    var t = rawTitle.trim()

    // 1. Strip stray old catalog index numbers like "۴. ", "۹. ", "۱۰. "
    if (t.isNotEmpty() && (t[0] in '0'..'9' || t[0] in '۰'..'۹')) {
        t = LEADING_INDEX_RE.replace(t, "")
    }

    // 2. If it starts with a textbook chapter/lesson range like "درس ۱ تا ۶ فلسفه ۱..." or "درس ۱، ۴ و ۷ فنون ۱..."
    // preserve the textbook lesson range and prepend "درس X — "
    if (t.startsWith("درس") && TEXTBOOK_RANGE_RE.containsMatchIn(t)) {
        return "درس $persianStep — $t"
    }

    // 3. If it starts with "درس زیر صفر" or "درس زیرِ صفر"
    if (t.startsWith("درس")) {
        val zeroMatch = ZERO_STEP_RE.find(t)
        if (zeroMatch != null) {
            val rest = zeroMatch.groupValues[1].trim()
            return if (rest.startsWith(":")) {
                "درس $persianStep (زیر صفر)$rest"
            } else {
                "درس $persianStep (زیر صفر): $rest"
            }
        }
    }

    // 4. If it starts with "درس X", "پله X", or "گام X" (single number)
    if (t.startsWith("درس") || t.startsWith("پله") || t.startsWith("گام")) {
        val singleStepMatch = SINGLE_STEP_RE.find(t)
        if (singleStepMatch != null) {
            val rest = singleStepMatch.groupValues[1].trim()
            return when {
                rest.startsWith(":") -> {
                    val after = rest.removePrefix(":").trimStart()
                    if (after.isEmpty()) "درس $persianStep" else "درس $persianStep: $after"
                }
                rest.startsWith("—") || rest.startsWith("-") -> {
                    val after = rest.drop(1).trimStart()
                    if (after.isEmpty()) "درس $persianStep" else "درس $persianStep: $after"
                }
                rest.startsWith("(") ->
                    "درس $persianStep $rest"
                else ->
                    "درس $persianStep: $rest"
            }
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
    "math_03_functions" -> "math_04_functions_domain"
    "math_09_statistics_percentiles" -> "math_06_statistics_dispersion"
    "math_05_logic_stats_prob" -> "math_08_logic_propositions"
    "math_05c_grade11_functions_indices" -> "math_11_grade11_functions_exponential"
    "math_05b_counting_permutations_combinations" -> "math_07_combinatorics_probability"
    "math_06_grade12_normal_conditional_probability" -> "math_10_conditional_probability"
    "math_04_sequences" -> "math_05_sequences_arithmetic"
    "math_ultra_fast_techniques" -> "math_12_konkoor_80_percent_shortcuts"

    // 2. Arabic (ادغام جداول و دروس موازی عربی در درس اصلی هر پایه)
    "arabic_01_sigha_fingerprint" -> "arabic_01b_numbers_time_nouns"
    "arabic_02_verbs_abwab", "arabic_02_feal_bab_majhool" -> "arabic_step06_all_8_abwab_master_table"
    "arabic_02b_derived_nouns_qaleb" -> "arabic_11_ch1_tafzeel_makan_zaman"
    "arabic_03b_grade11_shart_naqeseh_vasf" -> "arabic_11_ch2_shart_and_naqeseh"
    "arabic_03_grade12_rules", "arabic_03_mansoobat_grade12" -> "arabic_step11_mansoobat_estisna_monada_table"
    "arabic_06_konkoor_100_tables_and_traps", "arabic_04_mnemonics_final20", "arabic_ultra_fast_techniques", "arabic_visual_persian_mastery" -> "arabic_05_konkoor_translation_keys"

    // 3. English (ادغام گرامرها و جداول موازی زبان در درس اصلی)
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

    // 16. Farhangian & Intelligence & Interview (ادغام دروس موازی فرهنگیان، هوش و گزینش)
    "far_02_gharaati_talim" -> "far_08_qaraati_teacher_methods_complete"
    "far_03_teacher_intelligence", "far_09_teacher_aptitude_reasoning" -> "far_03a_verbal_logical_math_intelligence_full"
    "far_04_interview_humanities" -> "far_06_comprehensive_interview_scenarios"
    "farhangian_04_mnemonics_final20", "persian_internet_konkoor_gems" -> "far_07_konkoor_full_package_humanities_tables"

    // 17. Hoviyat 12 (ادغام درس جامع در فصل اصلی هویت اجتماعی)

    // 18. Salamat 12 (ادغام درس جامع در فصل اصلی سلامت و بهداشت)
    "gen_01_salamat_grade12_1405" -> "salamat_01_health_dimensions_nutrition_bmi"

    // 19. Media Literacy, Environment & Family (ادغام دروس موازی)

    // 20. Study Methods (ادغام دو درس تکنیک فاینمن)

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




