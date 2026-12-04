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
 *  • نشان هر درس/کتاب: «در کنکور ۱۴۰۶»، «فقط امتحان نهایی» یا «اختیاری» (از نگاشت موجود گروه‌های درس).
 *  • در هر کتاب، درس‌هایی که نمایه‌های کتاب‌محور ۱۴۰۶ برایشان شمارهٔ رسمی درس کتاب دارند «مسیر اصلی»اند؛
 *    بقیه (تکمیلی، درس‌نامهٔ قدیمی‌تر، تکراری) در بخش تاشوی «آرشیو / مطالب اضافه» همان کتاب می‌آیند.
 */

/** نشان «لازم برای چه؟» هر درس یا کتاب. */
enum class StudyBadge(val label: String) {
    KONKOOR("در کنکور ۱۴۰۶"),
    FINAL_ONLY("فقط امتحان نهایی"),
    OPTIONAL("اختیاری")
}

/** نشان یک درس (subject) از روی گروه‌بندی موجود: تخصصی/عمومی ← کنکور؛ ویژهٔ نهایی ← فقط نهایی؛ بقیه ← اختیاری. */
fun subjectStudyBadge(subjectId: String): StudyBadge = when (subjectGroupOf(subjectId)) {
    SubjectGroup.SPECIALIZED, SubjectGroup.GENERAL -> StudyBadge.KONKOOR
    SubjectGroup.FINAL_EXAM -> if (isFinalExamSubject(subjectId)) StudyBadge.FINAL_ONLY else StudyBadge.OPTIONAL
    SubjectGroup.FARHANGIAN, SubjectGroup.FOUNDATION -> StudyBadge.OPTIONAL
}

/** نشان یک کتاب: «پایه از صفر» همیشه اختیاری (پیش‌نیاز)، بقیه همان نشان درس. */
fun bookStudyBadge(subjectId: String, grade: Grade): StudyBadge =
    if (grade == Grade.SUB_ZERO) StudyBadge.OPTIONAL else subjectStudyBadge(subjectId)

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
