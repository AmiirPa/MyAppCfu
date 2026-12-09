package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

/** v58.1: test results per topic → weak lessons (fed into the existing weak-lesson share) */
class TopicScoresTest {
    private fun test(id: String, book: String?, n: Int?, tests: Int, title: String = id) =
        Portion(id, TaskKind.TEST_TALIFI, "arabic", title, "", 20, 1.0, tests = tests, bookId = book, lessonN = n)

    @Test fun portionsGroupIntoLessonTopics() {
        val ps = listOf(
            test("tt:arabi11:3:1", "arabi11", 3, 10),
            test("tt:arabi11:3:2", "arabi11", 3, 5),
            test("tt:arabi11:4:1", "arabi11", 4, 8),
            test("tk:booklet:1", null, null, 12),
            Portion("rd:arabi11:5:1", TaskKind.READ_TEXTBOOK, "arabic", "read", "", 30, 1.0, bookId = "arabi11", lessonN = 5)
        )
        val t = TopicScores.topicsOf(ps)
        assertEquals(listOf("arabi11:3", "arabi11:4", "item:tk:booklet:1"), t.map { it.key })
        assertEquals(15, t[0].tests)
        assertEquals("arabi11:3", t[0].weakKey)
        assertNull(t[2].weakKey)
    }

    @Test fun weakOnlyWithEnoughAnswersAndLowShare() {
        val rows = listOf(
            TopicScores.Row("a:1", 10, 2, 5, 3),   // 20 % → weak
            TopicScores.Row("a:2", 10, 1, 1, 0),   // too few answers
            TopicScores.Row("a:3", 10, 8, 2, 0),   // 80 % → fine
            TopicScores.Row(null, 10, 0, 10, 0)    // no single lesson → never a weak key
        )
        assertEquals(setOf("a:1"), TopicScores.weakKeys(rows))
    }

    @Test fun improvedLessonLeavesTheWeakSet() {
        val old = (1..3).map { TopicScores.Row("a:1", it.toLong(), 1, 6, 3) }
        assertTrue("a:1" in TopicScores.weakKeys(old))
        val better = old + (4..6).map { TopicScores.Row("a:1", it.toLong(), 9, 1, 0) }
        assertFalse("latest results count", "a:1" in TopicScores.weakKeys(better))
    }

    @Test fun weakestFirstAndCapped() {
        val rows = (1..20).map { TopicScores.Row("b:$it", 1, it % 5, 10, 0) }
        val w = TopicScores.weakKeys(rows, max = 4)
        assertEquals(4, w.size)
        assertEquals("b:5", w.first())   // 0 right of 10
    }
}
