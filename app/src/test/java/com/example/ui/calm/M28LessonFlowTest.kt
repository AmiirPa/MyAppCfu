package com.example.ui.calm

import com.example.data.curriculum.FlashcardAndQuizBank
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** v71: every lesson's «معلم ۲۸» block list builds (no exception) and has a start block for every section. */
@RunWith(RobolectricTestRunner::class)
class M28LessonFlowTest {
    @Test
    fun every_lesson_builds_its_block_list() {
        val all = FlashcardAndQuizBank.allLessons
        var failures = 0
        var tables = 0
        var maxBlocks = 0
        val t0 = System.nanoTime()
        all.forEachIndexed { i, raw ->
            val r = runCatching {
                val l = FlashcardAndQuizBank.getEnrichedLesson(raw)
                val secs = buildSections(l)
                val doc = buildM28LessonDoc(l, secs, true, null, true)
                assertTrue(doc.sectionStart.size == secs.size)
                assertTrue(doc.blocks.last() is LBlock.Done)
                tables += doc.blocks.count { it is LBlock.TRow || it is LBlock.Table }
                maxBlocks = maxOf(maxBlocks, doc.blocks.size)
            }
            r.exceptionOrNull()?.let { e -> failures++; if (failures <= 5) { println("FLOW-FAIL ${raw.id}: $e"); e.printStackTrace(System.out) } }
            if (i == 0) println("FLOW first lesson ok=${r.isSuccess}")
        }
        println("FLOW lessons=${all.size} failures=$failures tableRows=$tables maxBlocks=$maxBlocks ms=${(System.nanoTime() - t0) / 1_000_000}")
        assertTrue("$failures lessons failed", failures == 0)
    }
}
