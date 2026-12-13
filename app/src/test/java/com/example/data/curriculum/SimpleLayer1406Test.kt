package com.example.data.curriculum

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** لایهٔ «خیلی ساده»: هر شناسه یک درس زنده است، گام‌ها درست‌اند، بی‌ایموجی، و متن درس دست نمی‌خورد. */
class SimpleLayer1406Test {
    private fun emoji(s: String) = s.codePoints().anyMatch { it in 0x1F000..0x1FAFF || it in 0x2600..0x27BF || it == 0xFE0F || it == 0x200D }

    @Test
    fun everyLayerMatchesALiveLesson() {
        val byId = FlashcardAndQuizBank.allLessons.associateBy { it.id }
        val ids = SimpleLayer1406.allIds
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(ids.isNotEmpty())
        for (id in ids) {
            val raw = byId[id]
            assertNotNull("no lesson $id", raw)
            val l = FlashcardAndQuizBank.getEnrichedLesson(raw!!)
            val s = SimpleLayer1406.forLesson(id)!!
            val nSteps = l.steps.count { it.title.isNotBlank() || it.simpleExplanation.isNotBlank() }
            s.ideas.forEach { assertTrue("$id step ${it.stepIndex}", it.stepIndex in -1 until nSteps) }
            assertTrue(id, s.remember.size in 2..4)
            assertTrue(id, s.recall.size >= 3)
            assertTrue(id, s.diagram.size in 3..6)
            val all = s.intro + s.ideas.flatMap { listOf(it.text, it.example) } + s.worked + s.remember + s.mistake +
                s.diagram.flatMap { listOf(it.label, it.text) } + s.recall.flatMap { listOf(it.question, it.stem, it.answer) + it.options }
            all.forEach { assertTrue("$id emoji: $it", !emoji(it)) }
        }
    }

    @Test
    fun lessonWithoutLayerHasNone() {
        val other = FlashcardAndQuizBank.allLessons.first { SimpleLayer1406.forLesson(it.id) == null }
        assertEquals(null, SimpleLayer1406.forLesson(other.id))
    }
}
