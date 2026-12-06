package com.example.ui.calm

import com.example.data.curriculum.ArabicBookIndex1406
import com.example.data.curriculum.BookIndex1406
import com.example.data.curriculum.DiniEnglishBookIndex1406
import com.example.data.curriculum.FarhangianBookIndex1406
import com.example.data.curriculum.Grade
import com.example.data.curriculum.PhiloMathBookIndex1406
import com.example.data.curriculum.SocialBookIndex1406
import com.example.data.curriculum.ZeroLesson

/*
 * «چه بخوانم، چه نخوانم» — فقط لایهٔ نمایش. هیچ درسی حذف یا جابه‌جا در داده نمی‌شود؛ شناسه‌ها و پیشرفت دست نمی‌خورند.
 *  • نشان هر کتاب (درس × پایه) از روی اطلاعیه‌های رسمی کنکور ۱۴۰۶ گروه علوم انسانی؛ یک کتاب ممکن است دو نشان داشته باشد:
 *      - «در کنکور ۱۴۰۶»: کتاب منبع آزمون اختصاصی (سنجش، ۱ مهر و ۲۰ مهر ۱۴۰۵).
 *      - «سوابق تحصیلی: اثر قطعی»: شش درس یازدهم (شورای عالی آموزش‌وپرورش، ۱۰ آذر ۱۴۰۵) + نهایی‌های دوازدهم.
 *      - «فقط امتحان نهایی»: امتحان نهایی دارد ولی نه در آزمون اختصاصی است نه در سوابق.
 *      - «آزمون فرهنگیان»: منابع ویژهٔ دانشگاه فرهنگیان (گروه خودش، نه «اختیاری»).
 *      - «اختیاری»: هیچ‌کدام (پایه از صفر، دروس پایه، کتاب‌های عمومی دهم، …).
 *  • در هر کتاب، درس‌هایی که نمایه‌های کتاب‌محور ۱۴۰۶ برایشان شمارهٔ رسمی درس کتاب دارند «مسیر اصلی»اند؛
 *    بقیه (تکمیلی، درس‌نامهٔ قدیمی‌تر، تکراری) در بخش تاشوی «آرشیو / مطالب اضافه» همان کتاب می‌آیند.
 */

/** نشان «لازم برای چه؟» هر کتاب یا درس. ترتیب enum = ترتیب نمایش. */
enum class StudyBadge(val label: String) {
    KONKOOR("در کنکور ۱۴۰۶"),
    RECORDS("سوابق تحصیلی: اثر قطعی"),
    FINAL_ONLY("فقط امتحان نهایی"),
    FARHANGIAN("آزمون فرهنگیان"),
    OPTIONAL("اختیاری")
}

/**
 * کتاب‌های منبع آزمون اختصاصی کنکور ۱۴۰۶ گروه علوم انسانی (فهرست منابع سنجش، ۲۰ مهر ۱۴۰۵):
 * ریاضی و آمار ۱–۳، اقتصاد (دهم)، علوم و فنون ادبی ۱–۳، عربی ۱–۳، تاریخ ۱–۳، جغرافیا ۱–۳،
 * جامعه‌شناسی ۱–۳، منطق (دهم) + فلسفه ۱ (یازدهم) + فلسفه ۲ (دوازدهم)، روان‌شناسی (یازدهم).
 * دروس عمومی (فارسی، دینی، زبان) از ۱۴۰۲ سؤال تستی ندارند.
 */
private val konkoorExamBooks: Map<String, Set<Grade>> = mapOf(
    "math" to setOf(Grade.G10, Grade.G11, Grade.G12),
    "economics" to setOf(Grade.G10),
    "fonoon" to setOf(Grade.G10, Grade.G11, Grade.G12),
    "arabic" to setOf(Grade.G10, Grade.G11, Grade.G12),
    "history" to setOf(Grade.G10, Grade.G11, Grade.G12),
    "geography" to setOf(Grade.G10, Grade.G11, Grade.G12),
    "sociology" to setOf(Grade.G10, Grade.G11, Grade.G12),
    "philosophy" to setOf(Grade.G10, Grade.G11, Grade.G12),
    "psychology" to setOf(Grade.G11)
)

/**
 * سوابق تحصیلی با تأثیر قطعی، دیپلم ادبیات و علوم انسانی:
 *  • یازدهم (دقیقاً شش درس): دین و زندگی ۲، فارسی ۲، عربی ۲ (تخصصی)، زبان انگلیسی ۲، تاریخ ۲، جامعه‌شناسی ۲.
 *  • دوازدهم (همهٔ نهایی‌ها): فارسی ۳، دین و زندگی ۳، زبان ۳، سلامت و بهداشت، ریاضی و آمار ۳، علوم و فنون ادبی ۳،
 *    عربی ۳، تاریخ ۳، جغرافیا ۳، جامعه‌شناسی ۳، فلسفه ۲.
 *  هویت اجتماعی (علوم اجتماعی) فقط برای ریاضی/تجربی است؛ انسانی به‌جایش جامعه‌شناسی ۳ دارد.
 */
private val recordsGrade11 = setOf("dini", "farsi", "arabic", "english", "history", "sociology")
private val recordsGrade12 = setOf(
    "farsi", "dini", "english", "general_humanities",
    "math", "fonoon", "arabic", "history", "geography", "sociology", "philosophy"
)

/**
 * کتاب‌هایی که امتحان نهایی دارند ولی برای انسانیِ ۱۴۰۶ نه در آزمون اختصاصی‌اند نه در سوابق.
 * فعلاً خالی است: همهٔ کتاب‌های نهایی رشته در یکی از دو فهرست بالا هستند. (جای افزودن، اگر اطلاعیهٔ تازه‌ای آمد.)
 */
private val finalExamOnlyBooks: Map<String, Set<Grade>> = emptyMap()

/** نشان(های) یک کتاب (درس × پایه)، به ترتیب نمایش. همیشه دست‌کم یک نشان. */
fun bookStudyBadges(subjectId: String, grade: Grade): List<StudyBadge> {
    if (grade == Grade.SUB_ZERO || grade.number < Grade.G10.number) return listOf(StudyBadge.OPTIONAL)
    if (subjectGroupOf(subjectId) == SubjectGroup.FARHANGIAN) return listOf(StudyBadge.FARHANGIAN)
    val out = ArrayList<StudyBadge>(2)
    if (grade in konkoorExamBooks[subjectId].orEmpty()) out += StudyBadge.KONKOOR
    val counts = (grade == Grade.G11 && subjectId in recordsGrade11) || (grade == Grade.G12 && subjectId in recordsGrade12)
    if (counts) out += StudyBadge.RECORDS
    if (out.isEmpty() && grade in finalExamOnlyBooks[subjectId].orEmpty()) out += StudyBadge.FINAL_ONLY
    if (out.isEmpty()) out += StudyBadge.OPTIONAL
    return out
}

/** نشان اصلی یک کتاب (اولین نشان). */
fun bookStudyBadge(subjectId: String, grade: Grade): StudyBadge = bookStudyBadges(subjectId, grade).first()

/**
 * نشان(های) یک درس = اجتماع نشان کتاب‌های دهم تا دوازدهمش. اگر یکی از کتاب‌ها اثر دارد
 * (کنکور یا سوابق)، «اختیاری/فقط نهایی» کتاب‌های دیگرش در سطح درس نمایش داده نمی‌شود.
 */
fun subjectStudyBadges(subjectId: String): List<StudyBadge> {
    val all = listOf(Grade.G10, Grade.G11, Grade.G12).flatMap { bookStudyBadges(subjectId, it) }.toSet()
    val counting = all.filter { it == StudyBadge.KONKOOR || it == StudyBadge.RECORDS || it == StudyBadge.FARHANGIAN }
    val shown = if (counting.isNotEmpty()) counting else all
    return shown.sortedBy { it.ordinal }
}

/** نشان اصلی یک درس (اولین نشان). */
fun subjectStudyBadge(subjectId: String): StudyBadge = subjectStudyBadges(subjectId).first()

/** آیا این درس در نتیجهٔ کنکور ۱۴۰۶ اثر دارد (آزمون اختصاصی یا سوابق قطعی)؟ */
fun countsInKonkoor1406(subjectId: String): Boolean =
    subjectStudyBadges(subjectId).any { it == StudyBadge.KONKOOR || it == StudyBadge.RECORDS }

/** متن نشان‌ها برای جاهایی که فقط متن جا می‌شود: «در کنکور ۱۴۰۶ · سوابق تحصیلی: اثر قطعی». */
fun studyBadgesText(badges: List<StudyBadge>): String = badges.joinToString(" · ") { it.label }

/** راهنمای نشان‌ها (صفحهٔ خانه). */
const val STUDY_BADGE_LEGEND =
    "«در کنکور ۱۴۰۶» یعنی سؤال آزمون اختصاصی از این کتاب است؛ «سوابق تحصیلی: اثر قطعی» یعنی نمرهٔ امتحان نهایی‌اش " +
        "قطعی حساب می‌شود (شش درس یازدهم و همهٔ نهایی‌های دوازدهم). بقیه «فقط امتحان نهایی»، «آزمون فرهنگیان» یا «اختیاری»اند."

/** شمارهٔ رسمی درس در کتاب ۱۴۰۶ (اگر یکی از نمایه‌های کتاب‌محور آن را بشناسد). */
fun officialBookLessonNumber(id: String): Int? =
    runCatching {
        PhiloMathBookIndex1406.bookLessonNum(id)
            ?: ArabicBookIndex1406.bookLessonNum(id)
            ?: SocialBookIndex1406.bookLessonNum(id)
            ?: DiniEnglishBookIndex1406.bookLessonNum(id)
            ?: FarhangianBookIndex1406.bookLessonNum(id)
            ?: BookIndex1406.slot(id)?.takeIf { it.sub == 0 }?.lesson
    }.getOrNull()

/** آیا این درس، درس رسمی کتاب ۱۴۰۶ است؟ (شمارهٔ درس مثبت؛ صفر/منفی = پیش‌نیاز صفر). */
fun isOfficialBookLesson(l: ZeroLesson): Boolean = (officialBookLessonNumber(l.id) ?: 0) > 0

/**
 * درس‌های یک کتاب ← (مسیر اصلی، آرشیو/مطالب اضافه). اگر کتاب هیچ درس نمایه‌شده‌ای نداشته باشد
 * (هنوز بازنویسی کتاب‌محور نشده)، همه در مسیر اصلی می‌مانند تا چیزی پنهان نشود.
 */
fun splitMainAndExtra(lessons: List<ZeroLesson>): Pair<List<ZeroLesson>, List<ZeroLesson>> {
    val official = lessons.filter { isOfficialBookLesson(it) }
    if (official.isEmpty()) return lessons to emptyList()
    val extra = lessons.filter { !isOfficialBookLesson(it) }
    return official to extra
}

const val ARCHIVE_SECTION_TITLE = "آرشیو / مطالب اضافه"
const val ARCHIVE_SECTION_SUBTITLE = "برای کنکور ۱۴۰۶ لازم نیست؛ درس‌نامه‌های تکمیلی و نسخه‌های قدیمی‌تر"
