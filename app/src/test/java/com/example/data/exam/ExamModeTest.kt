package com.example.data.exam

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExamModeTest {

    @Test
    fun officialBookletStructure_matchesSanjeshCover() {
        val b1 = KonkoorExamBlueprint1406.BOOKLET_1
        val b2 = KonkoorExamBlueprint1406.BOOKLET_2
        assertEquals(80, b1.questionCount)
        assertEquals(80, b2.questionCount)
        assertEquals(85, b1.minutes)
        assertEquals(75, b2.minutes)
        assertEquals(1, b1.firstNumber)
        assertEquals(160, b2.lastNumber)
        assertEquals(40, KonkoorExamBlueprint1406.BOOKLET_FARHANGIAN.questionCount)
        assertEquals(60, KonkoorExamBlueprint1406.BOOKLET_FARHANGIAN.minutes)
    }

    @Test
    fun negativeMarking_threeWrongCancelOneRight() {
        assertEquals(0.0, ExamScoring1406.percentOf(1, 3, 10), 1e-9)
        assertEquals(100.0, ExamScoring1406.percentOf(10, 0, 10), 1e-9)
        assertEquals(-100.0 / 3, ExamScoring1406.percentOf(0, 10, 10), 1e-9)
    }

    @Test
    fun everyExamSet_hasQuestionsInsideItsBookletRanges() {
        assertTrue(ExamCatalog1406.sets.isNotEmpty())
        for (set in ExamCatalog1406.sets) {
            for (run in set.booklets) {
                for (q in run.questions) {
                    assertTrue("${set.id} #${q.number}", q.number in run.booklet.firstNumber..run.booklet.lastNumber)
                    assertTrue("${set.id} #${q.number} options", q.item.options.size == 4)
                    assertTrue("${set.id} #${q.number} key", q.item.correctOptionIndex in 0..3)
                }
                assertEquals("${set.id} duplicate numbers", run.questions.size, run.questions.map { it.number }.toSet().size)
            }
        }
    }

    @Test
    fun perfectAnswers_giveHundredPercentEverywhere() {
        val set = ExamCatalog1406.sets.first()
        val answers = set.booklets.flatMap { it.questions }.associate { it.number to it.item.correctOptionIndex }
        val scores = ExamScoring1406.score(set, answers)
        scores.forEach { assertEquals(it.title, 100.0, it.percent, 1e-9) }
        val est = ExamScoring1406.estimate(scores)
        assertTrue(est.rankLow <= est.rankHigh)
    }

    @Test
    fun nahaeePapers_sumToTwentyAndCiteSource() {
        for (p in NahaeeRealPapers1406.papers) {
            assertEquals(p.id, 20.0, p.total, 1e-9)
            assertTrue(p.sourceUrl.startsWith("https://"))
            p.questions.forEach { q -> q.parts.forEach { assertTrue(it.modelAnswer.isNotBlank()) } }
        }
    }

    @Test
    fun verifiedBlueprints_sumToTwenty() {
        NahaeeBlueprint1406.subjects.filter { it.verifyNote == null }.forEach {
            assertEquals(it.key, 20.0, it.total, 1e-9)
        }
    }
}
