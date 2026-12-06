package com.example.data.curriculum

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * ممیزی بانک سؤال (۱۴۰۵/۰۹/۱۱): اندیس پاسخ، ۴ گزینهٔ متمایز، توضیح، تکراری‌ها و پیوند به درس موجود.
 * هر سؤال تازه‌ای که به بانک اضافه شود باید از همین قواعد پیروی کند.
 */
class QuizBankIntegrityTest {
    private val quizzes = FlashcardAndQuizBank.quizQuestions
    private val lessonIds = FlashcardAndQuizBank.allLessons.mapTo(HashSet()) { it.id }

    @Test
    fun bankKeepsItsSize() {
        // v7: سؤال‌های درس‌های بیرون از مسیر کتاب در کتابخانهٔ اختیاری‌اند؛ «کوچک نشدن بانک» همهٔ محتوای نوشته‌شده را می‌شمارد.
        val written = WrittenContent.allWrittenQuestions.size
        println("QUIZ_BANK main=${quizzes.size} mainPlusOptional=$written")
        assertTrue("bank shrank to $written (main path ${quizzes.size})", written >= 4100)
    }

    @Test
    fun everyQuestion_hasFourDistinctOptions_validAnswerIndex_andExplanation() {
        val bad = quizzes.mapNotNull { q ->
            when {
                q.questionText.isBlank() -> "${q.id}: blank question"
                q.options.size != 4 -> "${q.id}: ${q.options.size} options"
                q.options.any { it.isBlank() } -> "${q.id}: blank option"
                q.options.map { it.trim() }.toSet().size != 4 -> "${q.id}: duplicate options"
                q.correctOptionIndex !in 0..3 -> "${q.id}: answer index ${q.correctOptionIndex}"
                q.zeroLevelSolution.isBlank() -> "${q.id}: no explanation"
                else -> null
            }
        }
        assertEquals("malformed questions:\n" + bad.take(30).joinToString("\n"), 0, bad.size)
    }

    @Test
    fun noQuestionIsRepeatedWithTheSameOptions() {
        val dups = quizzes.groupBy { FlashcardAndQuizBank.quizIdentityKey(it) }.filter { it.value.size > 1 }
        assertEquals("repeated questions: " + dups.values.take(10).map { l -> l.map { it.id } }, 0, dups.size)
        assertEquals("duplicate ids", quizzes.size, quizzes.map { it.id }.toSet().size)
    }

    @Test
    fun lessonQuestions_pointToExistingLessons() {
        val brokenLesson = quizzes.filter { it.id.startsWith("q_lesson_") }
            .map { it.id.removePrefix("q_lesson_") }.filter { it !in lessonIds }
        assertTrue("q_lesson_* without lesson: $brokenLesson", brokenLesson.isEmpty())
        val brokenPractice = LessonPracticeBank1406.entries.map { it.lessonId }.filter { it !in lessonIds }.toSet()
        assertTrue("practice questions without lesson: $brokenPractice", brokenPractice.isEmpty())
    }

    @Test
    fun everyQuestion_belongsToAVisibleSubject() {
        val bad = quizzes.filter { SubjectCatalog.getSubjectById(it.subjectId).id !in SubjectCatalog.allowedCatalogSubjectIds }
        assertTrue("questions in hidden subjects: ${bad.take(10).map { it.id }}", bad.isEmpty())
    }
}
