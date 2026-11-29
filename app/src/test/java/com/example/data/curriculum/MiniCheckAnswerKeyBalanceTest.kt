package com.example.data.curriculum

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the answer-key rebalancing done by tools/rebalance_minicheck_keys.py.
 *
 * 1. The correct option of every in-lesson MiniCheck must still be the same TEXT as before the
 *    rebalancing (only positions were swapped). The "before" keys live in
 *    src/test/resources/minicheck_answer_snapshot.tsv as Java String.hashCode pairs
 *    (question -> correct option), generated from the original sources.
 * 2. Across all 4-option MiniChecks shown in the app, each answer position is ~25%.
 */
class MiniCheckAnswerKeyBalanceTest {

    private fun loadSnapshot(): Map<Int, Int> {
        val stream = javaClass.classLoader!!.getResourceAsStream("minicheck_answer_snapshot.tsv")
            ?: error("minicheck_answer_snapshot.tsv missing from test resources")
        return stream.bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.filter { it.isNotBlank() && !it.startsWith("#") }
                .map { it.split('\t') }
                .associate { it[0].trim().toInt() to it[1].trim().toInt() }
        }
    }

    @Test
    fun everyMiniCheck_keepsItsOriginalCorrectAnswerText() {
        val snapshot = loadSnapshot()
        var checked = 0
        val mismatches = mutableListOf<String>()
        for (lesson in FlashcardAndQuizBank.allLessons + com.example.data.catalog.OptionalLibrary1406.lessons) {
            val mc = lesson.miniCheck
            val expected = snapshot[mc.question.hashCode()] ?: continue
            checked++
            val actual = mc.options.getOrNull(mc.correctIndex)?.hashCode()
            if (actual != expected) mismatches += "${lesson.id}: «${mc.question.take(60)}»"
        }
        assertTrue("snapshot matched too few lessons ($checked) — test would be vacuous", checked >= 1500)
        assertEquals("correct answer text changed:\n" + mismatches.joinToString("\n"), 0, mismatches.size)
    }

    @Test
    fun miniCheckAnswerPositions_areBalanced() {
        val fourOption = (FlashcardAndQuizBank.allLessons + com.example.data.catalog.OptionalLibrary1406.lessons).map { it.miniCheck }
            .filter { it.options.size == 4 && it.correctIndex in 0..3 }
        assertTrue(fourOption.size > 1000)
        val counts = IntArray(4)
        fourOption.forEach { counts[it.correctIndex]++ }
        counts.forEachIndexed { pos, c ->
            val share = c.toDouble() / fourOption.size
            assertTrue(
                "option ${pos + 1} is correct in ${"%.1f".format(share * 100)}% of MiniChecks (want 20–30%): ${counts.toList()}",
                share in 0.20..0.30
            )
        }
    }
}
