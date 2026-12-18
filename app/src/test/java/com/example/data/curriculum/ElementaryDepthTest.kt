package com.example.data.curriculum

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * عمق گام‌های درس‌های غیرریاضی پایهٔ اول تا نهم (tools/step_depth/elem_s*.py و کتاب‌های بعدی cfu-elem):
 * هر عمق باید به گامی واقعی از درسِ نمایش‌داده‌شده برسد و پس از کل خط لولهٔ نمایش (getEnrichedLesson) در متن همان گام دیده شود.
 * ریاضی دبستان آزمون خودش را دارد (ElementaryMathDepthTest).
 */
class ElementaryDepthTest {

    private fun key(s: String) = LessonStepDepth1406.titleKey(s).filterNot { it.isWhitespace() || it == '\u200c' }

    /** گروه‌های پوشش‌داده‌شده: الگوی شناسهٔ درس → (تعداد درس، تعداد گام). */
    private val groups = mapOf(
        "^elem1-(science-|practice-(2\\d|3[0-3])-science)" to (28 to 112),
        "^elem1-(farsi-|practice-0[1-8]-farsi|negaresh-)" to (39 to 150),
        "^(elem1-(quran-|practice-(3[4-9]|4[01])-quran)|elem2-(quran-|practice-2[2-4]-quran))" to (34 to 136),
        "^(elem2-(science-|practice-1[4-7]-science)|elem3-science-)" to (32 to 128),
        "^elem2-(farsi-|practice-0[1-5]-farsi|negaresh-0[1-8]-)" to (30 to 120),
    )

    private val elemNonMath = LessonStepDepth1406.depth.filterKeys { id -> groups.keys.any { Regex(it).containsMatchIn(id) } }

    private fun byId() = LinkedHashMap<String, ZeroLesson>().apply {
        com.example.data.catalog.OptionalLibrary1406.lessons.forEach { put(it.id, it) }
        FlashcardAndQuizBank.allLessons.forEach { put(it.id, it) }
    }

    @Test
    fun elementaryNonMathLessonsHaveDepthOnEveryStep() {
        for ((pattern, expected) in groups) {
            val g = LessonStepDepth1406.depth.filterKeys { Regex(pattern).containsMatchIn(it) }
            assertEquals("$pattern: lessons", expected.first, g.size)
            assertEquals("$pattern: steps", expected.second, g.values.sumOf { it.size })
        }
        val lessons = byId()
        for ((lessonId, steps) in elemNonMath) {
            val lesson = lessons[lessonId] ?: error("depth for unknown lesson $lessonId")
            assertEquals("$lessonId: every step covered", lesson.steps.size, steps.size)
        }
    }

    @Test
    fun elementaryDepthReachesDisplayedSteps() {
        val lessons = byId()
        for ((lessonId, steps) in elemNonMath) {
            val shown = FlashcardAndQuizBank.getEnrichedLesson(lessons.getValue(lessonId))
            val shownByKey = shown.steps.associateBy { key(it.title) }
            for (title in steps.keys) {
                val step = shownByKey[key(title)] ?: error("$lessonId: displayed lesson has no step «$title»")
                assertTrue("$lessonId «$title»: depth not shown", LessonStepDepth1406.MARKER in step.simpleExplanation)
                assertTrue("$lessonId «$title»: practice not shown", "پاسخ نمونه (تألیفی، نه کلید رسمی)" in step.simpleExplanation)
            }
        }
    }
}
