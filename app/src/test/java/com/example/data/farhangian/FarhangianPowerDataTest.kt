package com.example.data.farhangian

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FarhangianPowerDataTest {
    @Test
    fun mockExamHasThirtyBalancedQuestionsWithValidAnswers() {
        val qs = FarhangianPowerData.examQuestions
        assertEquals(30, qs.size)
        assertEquals(30, qs.map { it.id }.distinct().size)
        assertEquals(10, qs.count { it.section == ExamSection.APTITUDE })
        assertEquals(10, qs.count { it.section == ExamSection.GHERAATI })
        assertEquals(10, qs.count { it.section == ExamSection.DINI })
        qs.forEach { q ->
            assertEquals(4, q.options.size)
            assertTrue(q.correctIndex in q.options.indices)
            assertTrue(q.explanation.isNotBlank())
            assertTrue(q.speedTrick.isNotBlank())
        }
    }

    @Test
    fun iqPuzzlesInterviewQuestionsAndHabitsAreComplete() {
        assertEquals(15, FarhangianPowerData.iqPuzzles.size)
        FarhangianPowerData.iqPuzzles.forEach { p ->
            assertEquals(4, p.options.size)
            assertTrue(p.correctIndex in p.options.indices)
            assertTrue(p.tenSecondTrick.isNotBlank())
        }
        assertEquals(20, FarhangianPowerData.interviewQuestions.size)
        InterviewCategory.entries.forEach { cat ->
            assertEquals(5, FarhangianPowerData.interviewQuestions.count { it.category == cat })
        }
        assertEquals(8, FarhangianPowerData.habits.size)
    }

    @Test
    fun mathCalculatorsProduceAccurateScores() {
        assertEquals(100f, FarhangianMath.netPercent(correct = 10, wrong = 0, total = 10), 0.01f)
        assertEquals(0f, FarhangianMath.netPercent(correct = 1, wrong = 3, total = 10), 0.01f)
        assertEquals(-33.3f, FarhangianMath.netPercent(correct = 0, wrong = 10, total = 10), 0.1f)

        val high = FarhangianMath.readinessScore(19f, 80f, 85f, 80f, 70f)
        val low = FarhangianMath.readinessScore(12f, 20f, 25f, 20f, 0f)
        assertTrue(high > low)
        assertTrue(high in 70..100)
        assertTrue(low in 0..40)

        val (weakest, _) = FarhangianMath.biggestLeverageAdvice(18f, 70f, 20f, 75f)
        assertTrue(weakest.contains("دفترچه"))
    }

    @Test
    fun xpRanksScaleMonotonically() {
        assertEquals("نوآموزِ پرانگیزه", FarhangianMath.rankForXp(0).first)
        assertEquals("داوطلبِ جدی", FarhangianMath.rankForXp(200).first)
        assertEquals("آمادهٔ دفترچه فرهنگیان", FarhangianMath.rankForXp(500).first)
        assertEquals("معلمِ آینده", FarhangianMath.rankForXp(1000).first)
        assertEquals("ستارهٔ قبولی فرهنگیان", FarhangianMath.rankForXp(1800).first)
    }
}
