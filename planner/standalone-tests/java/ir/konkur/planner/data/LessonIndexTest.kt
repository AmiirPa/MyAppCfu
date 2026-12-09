package ir.konkur.planner.data

import ir.konkur.engine.Portion
import ir.konkur.engine.TaskKind
import org.junit.Assert.*
import org.junit.Test

/** v7 «همه‌ی درس‌ها»: read state and the NEXT review day of each lesson; «مرورهای امروز» */
class LessonIndexTest {
    private fun read(u: String) = Portion(u, TaskKind.READ_TEXTBOOK, "arabic", "عربی یازدهم درس ۳", "", 40, 1.0)
    private fun rv(u: String, iv: Int) = Portion("rv:$u:$iv", TaskKind.REVIEW, "arabic", "مرور — عربی یازدهم درس ۳", "", 10, 1.0, reviewInterval = iv)

    @Test fun nextReviewAndToday() {
        val t = 100L
        val bs = listOf(
            LessonIndex.B(t - 2, BlockStatus.DONE, listOf(read("rd:ar11:3"))),
            LessonIndex.B(t - 1, BlockStatus.DONE, listOf(rv("rd:ar11:3", 1))),
            LessonIndex.B(t, BlockStatus.PENDING, listOf(rv("rd:ar11:3", 2))),
            LessonIndex.B(t + 2, BlockStatus.PENDING, listOf(rv("rd:ar11:3", 4))),
            LessonIndex.B(t + 3, BlockStatus.PENDING, listOf(read("rd:ar11:4"))))
        val rows = LessonIndex.build(bs, t)
        val l3 = rows.first { it.unitId == "rd:ar11:3" }
        assertTrue(l3.read); assertEquals(t, l3.nextReview); assertEquals(2, l3.nextOffset); assertEquals(1, l3.reviewsDone); assertEquals(2, l3.reviewsLeft)
        val l4 = rows.first { it.unitId == "rd:ar11:4" }
        assertFalse(l4.read); assertNull(l4.nextReview)
        assertEquals(listOf("rd:ar11:3"), LessonIndex.today(rows, t).map { it.unitId })
        assertEquals("rd:ar11:3", LessonIndex.unitOfReview("rv:rd:ar11:3:12"))
    }

    /** v12: an unread lesson never shows a review date, even when the plan already holds its future reviews */
    @Test fun unreadLessonHasNoReviewDate() {
        val t = 100L
        val bs = listOf(
            LessonIndex.B(t + 1, BlockStatus.PENDING, listOf(read("rd:ar10:1"))),
            LessonIndex.B(t + 2, BlockStatus.PENDING, listOf(rv("rd:ar10:1", 1))),
            LessonIndex.B(t + 8, BlockStatus.PENDING, listOf(rv("rd:ar10:1", 7))),
            LessonIndex.B(t - 1, BlockStatus.PARTIAL, listOf(read("rd:ar10:2"))),
            LessonIndex.B(t + 3, BlockStatus.PENDING, listOf(read("rd:ar10:2"), rv("rd:ar10:2", 1))))
        val rows = LessonIndex.build(bs, t)
        val u1 = rows.first { it.unitId == "rd:ar10:1" }
        assertEquals(LessonIndex.State.NOT_READ, u1.state); assertNull(u1.nextReview); assertEquals(t + 1, u1.nextRead)
        val u2 = rows.first { it.unitId == "rd:ar10:2" }
        assertEquals(LessonIndex.State.PARTIAL, u2.state); assertNull(u2.nextReview); assertEquals(t + 3, u2.nextRead)
        rows.filter { it.state != LessonIndex.State.READ }.forEach { assertNull("unread ${it.unitId} shows a review", it.nextReview) }
    }

    /** v12: «مرورهای امروز» equals the review portions of today's plan (Leitner and weekly reviews included) */
    @Test fun todayReviewsEqualPlanReviewBlocks() {
        val t = 100L
        val leitner = Portion("lt:riazi10:1", TaskKind.REVIEW, "math", "مرور لایتنر ریاضی و آمار دهم درس ۱", "", 15, 1.0)
        val weekly = Portion("wk:all", TaskKind.WEEKLY_REVIEW, "math", "مرور هفتگی", "", 30, 1.0)
        val bs = listOf(
            LessonIndex.B(t, BlockStatus.PENDING, listOf(read("rd:ar10:1"))),
            LessonIndex.B(t, BlockStatus.PENDING, listOf(leitner)),
            LessonIndex.B(t, BlockStatus.PENDING, listOf(weekly)),
            LessonIndex.B(t + 1, BlockStatus.PENDING, listOf(rv("rd:ar10:1", 1))))
        val plan = bs.filter { it.day == t }.flatMap { b -> b.portions.filter { it.kind.isReview }.map { it.title } }
        assertEquals(plan, LessonIndex.todayReviews(bs, t))
        assertEquals(listOf("مرور لایتنر ریاضی و آمار دهم درس ۱", "مرور هفتگی"), LessonIndex.todayReviews(bs, t))
    }
}
