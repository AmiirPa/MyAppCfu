package com.example.data.curriculum

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * عمق گام‌های ریاضی دبستان (پایهٔ اول تا ششم؛ tools/step_depth/elem_m1…elem_m6.py): هر بلوک باید به گامی واقعی از درسِ
 * نمایش‌داده‌شده برسد و پس از کل خط لولهٔ نمایش (getEnrichedLesson) در متن همان گام دیده شود.
 */
class ElementaryMathDepthTest {

    private fun key(s: String) = LessonStepDepth1406.titleKey(s).filterNot { it.isWhitespace() || it == '\u200c' }

    private val elemMath = LessonStepDepth1406.depth.filterKeys { Regex("^elem[1-6]-math-").containsMatchIn(it) }

    @Test
    fun everyElementaryMathLessonStepHasDepth() {
        assertEquals("ریاضی دبستان: ۴۸ درس", 48, elemMath.size)
        assertEquals("ریاضی دبستان: ۱۹۲ گام", 192, elemMath.values.sumOf { it.size })
        // مسیر اصلی (پایهٔ ۱۰ تا ۱۲) و کتابخانهٔ اختیاری (دبستان و متوسطهٔ اول، پایهٔ ۱ تا ۹)؛ درس مسیر اصلی مقدم است.
        val byId = LinkedHashMap<String, ZeroLesson>().apply {
            com.example.data.catalog.OptionalLibrary1406.lessons.forEach { put(it.id, it) }
            FlashcardAndQuizBank.allLessons.forEach { put(it.id, it) }
        }
        for ((lessonId, steps) in elemMath) {
            val lesson = byId[lessonId] ?: error("depth for unknown lesson $lessonId")
            assertEquals("$lessonId: every step covered", lesson.steps.size, steps.size)
        }
    }

    @Test
    fun elementaryMathDepthReachesDisplayedSteps() {
        // مسیر اصلی (پایهٔ ۱۰ تا ۱۲) و کتابخانهٔ اختیاری (دبستان و متوسطهٔ اول، پایهٔ ۱ تا ۹)؛ درس مسیر اصلی مقدم است.
        val byId = LinkedHashMap<String, ZeroLesson>().apply {
            com.example.data.catalog.OptionalLibrary1406.lessons.forEach { put(it.id, it) }
            FlashcardAndQuizBank.allLessons.forEach { put(it.id, it) }
        }
        for ((lessonId, steps) in elemMath) {
            val shown = FlashcardAndQuizBank.getEnrichedLesson(byId.getValue(lessonId))
            val shownByKey = shown.steps.associateBy { key(it.title) }
            for (title in steps.keys) {
                val step = shownByKey[key(title)] ?: error("$lessonId: displayed lesson has no step «$title»")
                assertTrue("$lessonId «$title»: depth not shown", LessonStepDepth1406.MARKER in step.simpleExplanation)
                assertTrue("$lessonId «$title»: practice not shown", "پاسخ نمونه (تألیفی، نه کلید رسمی)" in step.simpleExplanation)
            }
        }
    }
}
