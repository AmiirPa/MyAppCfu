package com.example.data.curriculum

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Structural checks for the authored per-lesson practice bank (LessonPracticeBank1406_*.kt). */
class LessonPracticeBank1406Test {

    private val entries = LessonPracticeBank1406.entries

    @Test
    fun bankIsNotEmpty_andEveryLessonHas8to10Questions() {
        assertTrue(entries.size >= 80)
        LessonPracticeBank1406.byLessonId.forEach { (id, qs) ->
            assertTrue("$id has ${qs.size} questions", qs.size in 8..10)
            assertEquals("$id numbering", (1..qs.size).toList(), qs.map { it.number })
        }
    }

    @Test
    fun everyQuestion_isKeyedToAnExistingVisibleLesson() {
        val ids = FlashcardAndQuizBank.lessonsById.keys
        val missing = LessonPracticeBank1406.byLessonId.keys.filter { it !in ids }
        assertTrue("unknown lesson ids: $missing", missing.isEmpty())
    }

    @Test
    fun everyQuestion_isWellFormed() {
        entries.forEach { e ->
            val where = "${e.lessonId}#${e.number}"
            assertTrue(where, e.question.isNotBlank() && e.explanation.isNotBlank())
            assertEquals(where, 4, e.options.size)
            assertEquals("$where duplicate options", 4, e.options.map { it.trim() }.toSet().size)
            assertTrue(where, e.correctIndex in 0..3)
            assertTrue(where, e.options.none { it.isBlank() })
        }
        assertEquals("duplicate questions", entries.size, entries.map { it.question }.toSet().size)
    }

    @Test
    fun answerPositions_areBalancedPerSubject() {
        entries.groupBy { it.subjectId }.forEach { (subject, qs) ->
            val counts = IntArray(4)
            qs.forEach { counts[it.correctIndex]++ }
            counts.forEach { c ->
                val share = c.toDouble() / qs.size
                assertTrue("$subject key distribution ${counts.toList()}", share in 0.20..0.30)
            }
        }
    }

    @Test
    fun bankIsWiredIntoQuizPool_andLabelledAsAuthored() {
        val pool = FlashcardAndQuizBank.quizQuestions.filter { it.id.startsWith("pb1406_") }
        assertEquals(entries.size, pool.size)
        assertTrue(pool.all { it.difficultyTag.startsWith(LessonPracticeBank1406.AUTHORED_LABEL) })
        pool.forEach { q ->
            assertTrue(q.id, SubjectCatalog.getSubjectById(q.subjectId).id in SubjectCatalog.allowedCatalogSubjectIds)
        }
    }
}
