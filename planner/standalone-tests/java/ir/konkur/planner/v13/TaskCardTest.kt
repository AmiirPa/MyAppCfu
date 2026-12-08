package ir.konkur.planner.v13

import ir.konkur.engine.Portion
import ir.konkur.engine.TaskKind
import ir.konkur.planner.notify.NotifWork
import ir.konkur.planner.notify.TaskCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** v13 (the user «سوال ۲ و ۳ چیه؟»): explicit question numbers, subject, source and range — the same text everywhere */
class TaskCardTest {
    private fun src(rel: String) = listOf(File("src/main/java/ir/konkur/planner/$rel"), File("app/src/main/java/ir/konkur/planner/$rel"),
        File("/workspace/work/kp4/app/app/src/main/java/ir/konkur/planner/$rel")).first { it.exists() }.readText()

    @Test fun explicitQuestionNumbers() {
        assertEquals("سؤال ۲", TaskCard.questions(2, 2))
        assertEquals("سؤال‌های ۲ و ۳", TaskCard.questions(2, 3))
        assertEquals("سؤال‌های ۲، ۳ و ۴", TaskCard.questions(2, 4))
        assertEquals("سؤال ۴ تا ۲۰", TaskCard.questions(4, 20))
        assertEquals(null, TaskCard.questions(null, null))
    }

    @Test fun cardHasSubjectPagesQuestionsTimeSource() {
        val p = Portion("t:ar10:2", TaskKind.TEST_TALIFI, "arabic", "عربی دهم — درس ۲", "", 30, 1.0, tests = 8, qFrom = 2, qTo = 3, lessonN = 2, source = "کتاب تست خیلی سبز")
        val c = TaskCard.of(p)
        assertTrue(c.title, c.title.contains("عربی") && c.title.contains("درس ۲") && c.title.contains("سؤال‌های ۲ و ۳"))
        assertEquals("سؤال‌های ۲ و ۳", c.questions)
        assertTrue(c.source!!.contains("خیلی سبز"))
        val lines = TaskCard.lines(c).map { it.first }
        assertTrue(lines.containsAll(listOf("سؤال‌ها", "زمان", "منبع")))
        // the notification phrase IS the card title (one source of truth)
        assertEquals(NotifWork.phrase(p), c.title)
    }

    @Test fun sameDescriptionOnTodaySessionNotificationsAndWidgets() {
        assertTrue("session screen uses TaskCard", src("ui/screens/Shared.kt").contains("TaskCard.of(p"))
        assertTrue("notifications use TaskCard.questions", src("notify/NotifWork.kt").contains("TaskCard.questions(p.qFrom, p.qTo)"))
        assertTrue("widgets use TaskCard.questions", src("data/W4Data.kt").contains("TaskCard.questions(p.qFrom, p.qTo)"))
        assertTrue("no «سؤال x تا x» formatting left in the portion row", !src("ui/screens/Shared.kt").contains("add(\"سؤال \${Fa.digits(p.qFrom"))
    }
}
