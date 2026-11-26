package com.example.data.adaptive

import com.example.data.curriculum.QuizQuestionItem
import com.example.ui.screens.buildQuizExamAttempt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Konkoor1406TarazCalculatorTest {

    @Test
    fun officialNahaeeCoefficients_sumToExactExpectedTotal() {
        val total = Konkoor1406TarazCalculator.NAHAEE_SPECS.sumOf { it.coefficient }
        assertEquals(95.10, total, 0.01)
    }

    @Test
    fun higherNahaeeAndKonkoorScores_increaseEstimatedTotalTarazMonotonically() {
        val low = Konkoor1406TarazCalculator.estimate(
            nahaeeScores = Konkoor1406TarazCalculator.NAHAEE_SPECS.associate { it.id to 12.0 },
            konkoorPercents = Konkoor1406TarazCalculator.KONKOOR_SPECS.associate { it.id to 25.0 },
            farhangianSpecialPercent = 40.0
        )
        val high = Konkoor1406TarazCalculator.estimate(
            nahaeeScores = Konkoor1406TarazCalculator.NAHAEE_SPECS.associate { it.id to 19.5 },
            konkoorPercents = Konkoor1406TarazCalculator.KONKOOR_SPECS.associate { it.id to 80.0 },
            farhangianSpecialPercent = 85.0
        )

        assertTrue(high.weightedNahaeeGpa > low.weightedNahaeeGpa)
        assertTrue(high.estimatedNahaeeTaraz > low.estimatedNahaeeTaraz)
        assertTrue(high.estimatedKonkoorTaraz > low.estimatedKonkoorTaraz)
        assertTrue(high.estimatedTotalTaraz > low.estimatedTotalTaraz)
    }

    @Test
    fun leverageRecommendation_prefersFarsiWhenAllNahaeeScoresAreEqual() {
        val res = Konkoor1406TarazCalculator.estimate(
            nahaeeScores = Konkoor1406TarazCalculator.NAHAEE_SPECS.associate { it.id to 16.0 },
            konkoorPercents = Konkoor1406TarazCalculator.KONKOOR_SPECS.associate { it.id to 50.0 },
            farhangianSpecialPercent = 60.0
        )

        assertEquals("فارسی ۳ نهایی", res.topNahaeeLeverageSubject)
        assertEquals("علوم و فنون ادبی", res.topKonkoorLeverageSubject)
        assertTrue(res.topNahaeeLeverageGain > 0)
        assertTrue(res.topKonkoorLeverageGain > 0)
    }

    @Test
    fun buildQuizExamAttempt_preservesRealPerQuestionTiming() {
        val q1 = QuizQuestionItem(
            id = "q1",
            subjectId = "fonoon",
            difficultyTag = "تستی",
            questionText = "سؤال ۱",
            options = listOf("الف", "ب", "ج", "د"),
            correctOptionIndex = 1,
            zeroLevelSolution = "توضیح",
            shortcutTechnique = "نکته"
        )
        val q2 = q1.copy(id = "q2", correctOptionIndex = 2)

        val attempt = buildQuizExamAttempt(
            questions = listOf(q1, q2),
            answeredOptions = mapOf("q1" to 1, "q2" to 0),
            subjectId = "fonoon",
            title = "آزمون آزمایشی",
            questionTimesSeconds = mapOf("q1" to 18, "q2" to 34)
        )

        assertEquals(52, attempt.totalSeconds)
        assertEquals(18, attempt.questions[0].timeSpentSeconds)
        assertEquals(34, attempt.questions[1].timeSpentSeconds)
        assertTrue(attempt.questions[0].isCorrect)
        assertTrue(!attempt.questions[1].isCorrect)
    }
}
