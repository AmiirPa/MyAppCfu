package com.example.data.curriculum

import org.junit.Assert.assertTrue
import org.junit.Test

class KonkoorQuestionLessonMapTest {

    private val allQuestions = KonkoorQuestionLessonMap1406.realPapers.flatMap { it.questions }

    @Test
    fun atLeast90PercentOfRealQuestionsAreMapped() {
        assertTrue(allQuestions.size >= 1400)
        val mapped = allQuestions.count { KonkoorQuestionLessonMap1406.lessonFor(it.id) != null }
        val ratio = mapped.toDouble() / allQuestions.size
        assertTrue("mapped=$mapped of ${allQuestions.size}", ratio >= 0.90)
    }

    @Test
    fun everyMappedLessonExistsInTheApp() {
        // پیوند به درس پیش‌نیازِ «کتابخانهٔ اختیاری» هم معتبر است (درس باز می‌شود و نشان اختیاری دارد).
        val lessonIds = FlashcardAndQuizBank.allLessons.mapTo(HashSet()) { it.id } + com.example.data.catalog.OptionalLibrary1406.byId.keys
        val missing = KonkoorQuestionLessonMap1406.links.values.map { it.lessonId }.toSet() - lessonIds
        assertTrue("missing lessons: ${missing.take(10)}", missing.isEmpty())
    }

    @Test
    fun everyLinkPointsToARealQuestion() {
        val ids = allQuestions.mapTo(HashSet()) { it.id }
        val orphan = KonkoorQuestionLessonMap1406.links.keys - ids
        assertTrue("orphan links: ${orphan.take(10)}", orphan.isEmpty())
    }

    @Test
    fun everyRawLineIsWellFormed() {
        val bad = KonkoorQuestionLessonMap1406.malformedLines()
        assertTrue("malformed: ${bad.take(5)}", bad.isEmpty())
    }

    @Test
    fun questionsForLessonReturnsLinkedQuestions() {
        val anyLesson = KonkoorQuestionLessonMap1406.links.values.first().lessonId
        assertTrue(KonkoorQuestionLessonMap1406.questionsForLesson(anyLesson).isNotEmpty())
    }
}
