package com.example.data.exam

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExamQuestionFiguresTest {
    @Test
    fun everyFigureBelongsToARealExamQuestion() {
        val ids = ExamCatalog1406.sets.flatMap { s -> s.booklets.flatMap { b -> b.questions.map { it.item.id } } }.toSet()
        ExamQuestionFigures1406.all.keys.forEach { assertTrue("figure for unknown question $it", it in ids) }
    }

    @Test
    fun farhangianPapersAreComplete_andFigureQuestionsSayWhereTheShapeIs() {
        listOf("f1405", "f1404").forEach { id ->
            val set = ExamCatalog1406.byId(id)!!
            assertEquals(id, 40, set.totalQuestions)
        }
        ExamCatalog1406.sets.flatMap { s -> s.booklets.flatMap { it.questions } }
            .filter { ExamQuestionFigures1406.drawableFor(it.item.id) != null }
            .forEach { assertTrue(it.item.id, it.item.questionText.contains("جلسهٔ آزمون")) }
    }

    @Test
    fun konkoor1405_isComplete() {
        assertEquals(160, ExamCatalog1406.byId("k1405_mordad")!!.totalQuestions)
    }
}
