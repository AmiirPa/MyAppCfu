package com.example.data.curriculum

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * عمق گام‌ها در مسیر نمایش واقعی (getEnrichedLesson) دیده می‌شود: هر درسِ دارای عمق در فهرست درس‌ها هست
 * و گامِ هدف پس از غنی‌سازی بلوک کامل «توضیح بیشتر / راه حل / نکته کنکوری / تمرینی / پاسخ نمونه» را دارد.
 */
class LessonStepDepthEnrichedTest {

    private val labels = listOf("توضیح بیشتر", "راه حل", LessonStepDepth1406.MARKER, "تمرینی", "پاسخ نمونه (تألیفی، نه کلید رسمی)")

    @Test
    fun everyDepthStepIsVisibleInTheEnrichedLesson() {
        // مسیر اصلی (پایهٔ ۱۰ تا ۱۲) و کتابخانهٔ اختیاری (دبستان و متوسطهٔ اول، پایهٔ ۱ تا ۹)؛ درس مسیر اصلی مقدم است.
        val byId = LinkedHashMap<String, ZeroLesson>().apply {
            com.example.data.catalog.OptionalLibrary1406.lessons.forEach { put(it.id, it) }
            FlashcardAndQuizBank.allLessons.forEach { put(it.id, it) }
        }
        var seen = 0
        for ((lessonId, steps) in LessonStepDepth1406.depth) {
            val lesson = byId[lessonId]
            assertNotNull("depth lesson $lessonId is not in the lesson catalog", lesson)
            val enriched = FlashcardAndQuizBank.getEnrichedLesson(lesson!!)
            // عنوان و شمارهٔ گام‌ها ممکن است در غنی‌سازی عوض شود (پردازش متن عربی، حذف گام‌های ساختگی قدیمی)،
            // پس شمار گام‌هایی که بلوک کامل عمق را نشان می‌دهند با شمار گام‌های عمق این درس سنجیده می‌شود.
            val shown = enriched.steps.count { step -> labels.all { it in step.simpleExplanation } }
            assertTrue("$lessonId shows $shown depth blocks after enrichment, expected ${steps.size}", shown >= steps.size)
            seen += steps.size
        }
        assertEquals(LessonStepDepth1406.DEPTH_STEP_COUNT, seen)
    }
}
