package com.example.ui.calm

import com.example.data.curriculum.Grade
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.konkoor1406EditionSpec
import java.util.concurrent.ConcurrentHashMap

/*
 * سلسله‌مراتب دروس نسخهٔ ۶:  درس ← کتاب/پایه ← فصل ← درس
 * «کتاب» از پایهٔ هر درس ساخته می‌شود و برای متوسطهٔ دوم نام رسمی کتاب را می‌گیرد
 * (مثل «ریاضی و آمار ۱»، «عربی، زبان قرآن ۲»، «منطق»). هیچ متنی از درس‌ها تغییر نمی‌کند.
 */

/** مراحل تحصیلی برنامه: پایه از صفر، دبستان، متوسطهٔ اول و متوسطهٔ دوم. */
enum class SchoolStage(val title: String) {
    ZERO("پایه از صفر"),
    ELEMENTARY("دبستان (اول تا ششم)"),
    MIDDLE("متوسطهٔ اول (هفتم تا نهم)"),
    HIGH("متوسطهٔ دوم (دهم تا دوازدهم)")
}

fun Grade.stage(): SchoolStage = when (this) {
    Grade.SUB_ZERO -> SchoolStage.ZERO
    Grade.G1, Grade.G2, Grade.G3, Grade.G4, Grade.G5, Grade.G6 -> SchoolStage.ELEMENTARY
    Grade.G7, Grade.G8, Grade.G9 -> SchoolStage.MIDDLE
    Grade.G10, Grade.G11, Grade.G12 -> SchoolStage.HIGH
}

/** perf: نمونه‌ها پس از ساخت هرگز تغییر نمی‌کنند؛ Compose می‌تواند ترکیب را رد کند. */
@androidx.compose.runtime.Immutable
data class BookGroup(
    val key: String,
    val title: String,
    val caption: String,
    val grade: Grade,
    val chapters: List<ChapterGroup>,
    val lessons: List<ZeroLesson>
) {
    val stage: SchoolStage get() = grade.stage()
}

private val faNum = listOf("۱", "۲", "۳")

/** نام رسمی کتاب درسی متوسطهٔ دوم برای هر درس و پایه. */
fun officialBookTitle(subjectId: String, grade: Grade): String? {
    val idx = when (grade) {
        Grade.G10 -> 0
        Grade.G11 -> 1
        Grade.G12 -> 2
        else -> return null
    }
    val n = faNum[idx]
    return when (subjectId) {
        "math" -> "ریاضی و آمار $n"
        "arabic" -> "عربی، زبان قرآن $n"
        "fonoon" -> "علوم و فنون ادبی $n"
        "farsi" -> "فارسی $n و نگارش $n"
        "dini" -> "دین و زندگی $n"
        "english" -> "زبان انگلیسی $n (Vision $n)"
        "sociology" -> "جامعه‌شناسی $n"
        "history" -> "تاریخ $n"
        "geography" -> "جغرافیا $n"
        "philosophy" -> when (grade) {
            Grade.G10 -> "منطق (دهم)"
            Grade.G11 -> "فلسفه ۱ (یازدهم)"
            else -> "فلسفه ۲ (دوازدهم)"
        }
        "psychology" -> "روان‌شناسی (${grade.label})"
        "economics" -> "اقتصاد (${grade.label})"
        "social_identity" -> "هویت اجتماعی (${grade.label})"
        "general_humanities" -> "سلامت و بهداشت (${grade.label})"
        else -> null
    }
}

/**
 * پایه و چاپ کتابی که کنکور ۱۴۰۶ از آن سؤال می‌دهد. هر سه پایه برای کنکور ۱۴۰۶ با «چاپ ۱۴۰۵»
 * (کتاب‌های سال تحصیلی ۱۴۰۵–۱۴۰۶، chap.sch.ir/lbooks/1405-1406) سنجیده می‌شوند؛ فقط برچسب است.
 */
const val KONKOOR_BOOK_PRINT = "چاپ ۱۴۰۵"

fun bookEditionLabel(grade: Grade): String? = when (grade) {
    Grade.G1, Grade.G2, Grade.G3, Grade.G4, Grade.G5, Grade.G6,
    Grade.G7, Grade.G8, Grade.G9 -> "${grade.label} · چاپ ${grade.konkoor1406EditionSpec().printYear}"
    Grade.G10 -> "دهم · $KONKOOR_BOOK_PRINT"
    Grade.G11 -> "یازدهم · $KONKOOR_BOOK_PRINT"
    Grade.G12 -> "دوازدهم · $KONKOOR_BOOK_PRINT"
    Grade.SUB_ZERO -> null
}

fun bookTitleFor(subjectId: String, grade: Grade): String {
    officialBookTitle(subjectId, grade)?.let { return it }
    val subject = SubjectCatalog.getSubjectById(subjectId).shortTitle.substringBefore(" (")
    return if (grade == Grade.SUB_ZERO) "پایه از صفر" else "$subject پایهٔ ${grade.label}"
}

private val bookCache = ConcurrentHashMap<String, List<BookGroup>>()

/** کتاب‌های یک درس به ترتیب پایه (درس‌ها از قبل به ترتیب آموزشی مرتب‌اند). */
fun buildBooks(subjectId: String, orderedLessons: List<ZeroLesson>, cacheable: Boolean = true): List<BookGroup> {
    val build = {
        orderedLessons.groupBy { it.grade }
            .toSortedMap(compareBy { it.number })
            .map { (grade, lessons) ->
                val chapters = buildChapters(lessons, alreadySorted = true)
                BookGroup(
                    key = grade.name,
                    title = bookTitleFor(subjectId, grade),
                    caption = listOfNotNull(
                        bookEditionLabel(grade),
                        "${faDigits(chapters.size)} فصل • ${faDigits(lessons.size)} درس"
                    ).joinToString(" • "),
                    grade = grade,
                    chapters = chapters,
                    lessons = lessons
                )
            }
    }
    return if (cacheable) bookCache.getOrPut("$subjectId#${orderedLessons.size}") { build() } else build()
}

/** مسیر راهنما (breadcrumb) یک درس: درس › کتاب › فصل */
fun lessonBreadcrumb(lesson: ZeroLesson, subjectId: String): String {
    val subject = SubjectCatalog.getSubjectById(subjectId).shortTitle
    val book = bookTitleFor(subjectId, lesson.grade)
    val edition = bookEditionLabel(lesson.grade)
    return if (edition != null) "$subject › $book ($edition)" else "$subject › $book"
}
