package com.example.data.memorization

import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.normalizedSubjectId
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * گزارش پوشش «قسمت‌های حفظی» و بازبینی دسته‌بندی دروس.
 * خروجی در app/build/reports/memo-coverage.txt نوشته و در CI به‌عنوان artifact بارگذاری می‌شود.
 */
class MemorizationCoverageReportTest {

    private val subjectKeywords = mapOf(
        "math" to listOf("ریاضی", "معادله", "کسر", "آمار", "احتمال", "دنباله", "هندسه", "جبر"),
        "arabic" to listOf("عربی", "صیغه", "ثلاثی", "مشتقات", "اعراب"),
        "english" to listOf("انگلیسی", "Vision", "Prospect", "grammar"),
        "history" to listOf("هخامنش", "ساسانی", "صفوی", "قاجار", "مشروطه"),
        "geography" to listOf("جغرافیا", "اقلیم"),
        "philosophy" to listOf("فلسفه", "منطق"),
        "economics" to listOf("اقتصاد"),
        "psychology" to listOf("روان‌شناسی"),
        "sociology" to listOf("جامعه‌شناسی")
    )
    private val tolerated = mapOf(
        // فنون: «تاریخ ادبیات» و «اسلوب معادله» آرایه/تاریخ ادبی‌اند نه تاریخ/ریاضی
        "fonoon" to setOf("history", "math", "arabic"),
        "farhangian" to subjectKeywords.keys,
        "general_humanities" to subjectKeywords.keys,
        "social_identity" to setOf("sociology", "history"),
        "sociology" to setOf("history", "economics", "psychology"),
        "history" to setOf("geography"),
        "geography" to setOf("history", "economics"),
        "philosophy" to setOf("psychology"),
        "psychology" to setOf("philosophy", "sociology"),
        "tafakkor" to setOf("philosophy", "psychology"),
        "social_studies" to setOf("history", "geography", "economics")
    )

    @Test
    fun writeCoverageAndCategorizationReport() {
        val lessons = FlashcardAndQuizBank.allLessons
        val counts = LessonMemo.subjectCounts(lessons)
        val sb = StringBuilder()
        sb.appendLine("subject\ttitle\tlessons\tlessons_with_items\tessentials\tgolden\tflashcards\tlesson_items\tTOTAL")
        counts.forEach { c ->
            val t = SubjectCatalog.getSubjectById(c.subjectId).shortTitle
            sb.appendLine("${c.subjectId}\t$t\t${c.lessons}\t${c.lessonsWithItems}\t${c.essentials}\t${c.golden}\t${c.flashcards}\t${c.lessonItems}\t${c.total}")
        }
        sb.appendLine("ALL\t\t${counts.sumOf { it.lessons }}\t${counts.sumOf { it.lessonsWithItems }}\t${counts.sumOf { it.essentials }}\t${counts.sumOf { it.golden }}\t${counts.sumOf { it.flashcards }}\t${counts.sumOf { it.lessonItems }}\t${counts.sumOf { it.total }}")
        sb.appendLine()
        sb.appendLine("# categorization audit (title/chapter keywords vs assigned subject)")
        var suspicious = 0
        lessons.forEach { l ->
            val sid = l.normalizedSubjectId()
            val text = l.title + " " + l.chapterTitle + " " + l.bookTitle
            val hits = subjectKeywords.filter { (_, ws) -> ws.any { text.contains(it) } }.keys
            val ok = tolerated[sid].orEmpty()
            val bad = hits.filter { it != sid && it !in ok }
            if (hits.isNotEmpty() && sid !in hits && bad.isNotEmpty()) {
                suspicious++
                sb.appendLine("SUSPECT\t${l.id}\tassigned=$sid\tkeywords=$bad\t${l.title.take(80)}\t|\t${l.chapterTitle.take(60)}")
            }
        }
        sb.appendLine("suspicious=$suspicious of ${lessons.size}")
        sb.appendLine()
        sb.appendLine("# supplementary library (reachable via دروس › منابع درسی › کتابخانهٔ تکمیلی)")
        com.example.data.catalog.SupplementaryLibrary.shelves.forEach { sh -> sb.appendLine("SHELF\t${sh.id}\t${sh.title}\t${sh.lessons.size}") }
        sb.appendLine("supplementary_total=${com.example.data.catalog.SupplementaryLibrary.totalCount}")
        sb.appendLine("overview_lessons_in_main=${lessons.count { com.example.ui.calm.isOverviewLesson(it) }}")
        val out = File("build/reports/memo-coverage.txt")
        out.parentFile?.mkdirs()
        out.writeText(sb.toString())
        println(sb.toString())

        val required = listOf("fonoon", "math", "arabic", "philosophy", "sociology", "history", "geography", "psychology", "economics", "farsi", "dini", "english")
        required.forEach { id -> assertTrue("no memorization items for $id", counts.first { it.subjectId == id }.total > 0) }
    }
}
