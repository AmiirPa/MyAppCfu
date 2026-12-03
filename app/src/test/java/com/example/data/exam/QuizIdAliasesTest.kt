package com.example.data.exam

import com.example.data.curriculum.KonkoorPastExamsArchive
import com.example.data.curriculum.KonkoorQuestionLessonMap1406
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizIdAliasesTest {

    private val liveIds: Set<String> by lazy {
        (KonkoorQuestionLessonMap1406.realPapers + KonkoorPastExamsArchive.getAllExamPapers())
            .flatMap { it.questions }.map { it.id }.toSet()
    }

    @Test
    fun everyAliasTargetIsALiveQuestion() {
        val dead = QuizIdAliases1406.map.values.filter { it !in liveIds }
        assertTrue("dead targets: $dead", dead.isEmpty())
    }

    @Test
    fun noAliasKeyIsStillLive() {
        val live = QuizIdAliases1406.map.keys.filter { it in liveIds }
        assertTrue("still live: $live", live.isEmpty())
    }

    @Test
    fun resolveMapsOldTir1404LogicIds() {
        assertEquals("q_real_1404_tir_logic_127", QuizIdAliases1406.resolve("q_real_1404_logic_01"))
        assertEquals("q_real_1404_tir_logic_200x", QuizIdAliases1406.resolve("q_real_1404_tir_logic_200x"))
    }

    @Test
    fun tir1404SessionHasLogic127to132Once() {
        val set = ExamCatalog1406.byId("k1404_tir")!!
        val nums = set.booklets.flatMap { it.questions }.map { it.number }
        for (n in 127..132) assertEquals("#$n", 1, nums.count { it == n })
    }
}
