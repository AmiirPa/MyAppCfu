package com.example.data.curriculum

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LessonStepDepth1406Test {

    @Test
    fun everyDepthBlockTargetsAnExistingStep() {
        // مسیر اصلی (پایهٔ ۱۰ تا ۱۲) و کتابخانهٔ اختیاری (دبستان و متوسطهٔ اول، پایهٔ ۱ تا ۹)؛ درس مسیر اصلی مقدم است.
        val byId = LinkedHashMap<String, ZeroLesson>().apply {
            com.example.data.catalog.OptionalLibrary1406.lessons.forEach { put(it.id, it) }
            FlashcardAndQuizBank.allLessons.forEach { put(it.id, it) }
        }
        var count = 0
        for ((lessonId, steps) in LessonStepDepth1406.depth) {
            val lesson = byId[lessonId] ?: error("depth for unknown lesson $lessonId")
            val titles = lesson.steps.map { LessonStepDepth1406.titleKey(it.title) }.toSet()
            for (title in steps.keys) {
                assertTrue("$lessonId has no step «$title» (has: $titles)", LessonStepDepth1406.titleKey(title) in titles)
                count++
            }
        }
        assertEquals(LessonStepDepth1406.DEPTH_STEP_COUNT, count)
    }

    @Test
    fun depthBlocksAreCompleteAndClean() {
        for ((lessonId, steps) in LessonStepDepth1406.depth) for ((title, text) in steps) {
            listOf("توضیح بیشتر", "راه حل", LessonStepDepth1406.MARKER, "تمرینی", "پاسخ نمونه (تألیفی، نه کلید رسمی)").forEach {
                assertTrue("$lessonId «$title» lacks «$it»", it in text)
            }
            assertFalse("$lessonId «$title» has a raw URL", "http" in text)
        }
    }

    @Test
    fun applyIsAdditiveAndIdempotent() {
        val lesson = FlashcardAndQuizBank.allLessons.first { it.id in LessonStepDepth1406.depth }
        val once = LessonStepDepth1406.apply(lesson)
        val twice = LessonStepDepth1406.apply(once)
        assertEquals(once, twice)
        assertEquals(lesson.steps.map { it.title }, once.steps.map { it.title })
        lesson.steps.zip(once.steps).forEach { (a, b) -> assertTrue(b.simpleExplanation.startsWith(a.simpleExplanation.trimEnd())) }
        assertTrue(once.steps.any { LessonStepDepth1406.MARKER in it.simpleExplanation })
    }
}
