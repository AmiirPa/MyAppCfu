package ir.konkur.planner.v13

import ir.konkur.planner.data.DaySummary
import ir.konkur.planner.data.DaySummary.Session
import ir.konkur.planner.data.DaySummary.State
import ir.konkur.planner.data.Greeting
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** v13 (the user 22:09: «کارهای امروز تمام شد — آفرین!» on a day with nothing studied): every Today state + greeting boundaries */
class V13DaySummaryTest {
    private val praise = listOf("آفرین", "عالی", "دمت گرم", "تمام شد", "تموم شد", "تبریک", "ایول")
    private fun s(start: Int, end: Int, st: String, started: Boolean = false) = Session(start * 60, end * 60, st, started)
    private fun noPraise(t: DaySummary.Text) { assertFalse(t.praise); praise.forEach { w -> assertFalse("«$w» in ${t.title} / ${t.body}", (t.title + t.body).contains(w)) } }

    @Test fun zeroDone_dayOver_auto_missed_isNotDone() {
        // the user's day: every session's time passed and the app auto-marked them «نخواندم» → nothing ahead, nothing done
        val day = listOf(s(6, 7, "MISSED"), s(16, 17, "MISSED"), s(19, 20, "MISSED"))
        val c = DaySummary.counts(day, 22 * 60 + 9)
        assertEquals(State.DAY_OVER_NONE, DaySummary.state(c))
        val t = DaySummary.text(State.DAY_OVER_NONE, c, "۰۶:۲۰", "مرور سریع حفظیات (صبح)")
        noPraise(t)
        assertEquals("امروز جلسه‌ای ثبت نشد", t.title)
        assertTrue(t.body.contains("۰۶:۲۰") && t.body.contains("مرور سریع حفظیات (صبح)"))
        assertEquals("امروز جلسه‌ای ثبت نشد. فردا از \u2068۰۶:۲۰\u2069 با مرور سریع حفظیات (صبح) شروع کن.", DaySummary.kindLine(State.DAY_OVER_NONE, "۰۶:۲۰", "مرور سریع حفظیات (صبح)"))
    }

    @Test fun zeroDone_pendingButPassed_isUnlogged() {
        val c = DaySummary.counts(listOf(s(16, 17, "PENDING"), s(19, 20, "PENDING")), 22 * 60)
        assertEquals(State.UNLOGGED, DaySummary.state(c)); noPraise(DaySummary.text(State.UNLOGGED, c))
    }

    @Test fun allDone_praises() {
        val c = DaySummary.counts(listOf(s(16, 17, "DONE"), s(19, 20, "DONE")), 21 * 60)
        assertEquals(State.ALL_DONE, DaySummary.state(c))
        val t = DaySummary.text(State.ALL_DONE, c); assertTrue(t.praise); assertTrue(t.body.contains("آفرین"))
        assertTrue(DaySummary.mayPraise(State.ALL_DONE))
    }

    @Test fun someDone_neutral_XofY() {
        val c = DaySummary.counts(listOf(s(16, 17, "DONE"), s(17, 18, "PARTIAL"), s(19, 20, "MISSED"), s(20, 21, "MISSED")), 22 * 60)
        assertEquals(State.DAY_OVER_SOME, DaySummary.state(c))
        val t = DaySummary.text(State.DAY_OVER_SOME, c)
        assertEquals("۱ از ۴ جلسه انجام شد، ۱ ناقص", t.title); noPraise(t)
        assertEquals(60, c.doneMin); assertEquals(240, c.plannedMin)
    }

    @Test fun noPlan_ownMessage_andNoPraiseInFeedback() {
        val c = DaySummary.counts(emptyList(), 12 * 60)
        assertEquals(State.NO_PLAN, DaySummary.state(c)); noPraise(DaySummary.text(State.NO_PLAN, c))
        assertEquals("none", DaySummary.feedbackPool(State.NO_PLAN, 0.0))
        assertEquals("kind", DaySummary.feedbackPool(State.DAY_OVER_NONE, 0.0))
        assertEquals("firm", DaySummary.feedbackPool(State.DAY_OVER_SOME, 0.2))
        assertEquals("praise", DaySummary.feedbackPool(State.ALL_DONE, 1.0))
    }

    @Test fun inProgress_andOptionalSessionsDoNotCount() {
        assertEquals(State.IN_PROGRESS, DaySummary.state(listOf(s(16, 17, "DONE"), s(21, 22, "PENDING")), 20 * 60))
        assertEquals(State.IN_PROGRESS, DaySummary.state(listOf(s(16, 17, "PENDING", started = true)), 20 * 60))
        // an optional extra left undone does not block «همه انجام شد»
        val day = listOf(s(16, 17, "DONE"), Session(20 * 60, 20 * 60 + 15, "MISSED", optional = true))
        assertEquals(State.ALL_DONE, DaySummary.state(day, 23 * 60))
    }

    @Test fun tomorrowLineIsolatedNoColon() {
        val t = DaySummary.tomorrowLine("۰۶:۲۰", "مرور سریع حفظیات (صبح)")
        assertEquals("فردا \u2068۰۶:۲۰\u2069 • مرور سریع حفظیات (صبح)", t)
        assertFalse("no colon after the clock", t.contains("۲۰:") || t.contains(": "))
    }

    @Test fun greetingBoundaries() {
        assertEquals("شب بخیر", Greeting.of(3 * 60 + 59)); assertEquals("صبح بخیر", Greeting.of(4 * 60)); assertEquals("صبح بخیر", Greeting.of(11 * 60 + 59))
        assertEquals("ظهر بخیر", Greeting.of(12 * 60)); assertEquals("ظهر بخیر", Greeting.of(14 * 60 + 59)); assertEquals("عصر بخیر", Greeting.of(15 * 60))
        assertEquals("عصر بخیر", Greeting.of(19 * 60 + 59)); assertEquals("شب بخیر", Greeting.of(20 * 60)); assertEquals("شب بخیر", Greeting.of(22 * 60 + 9))
        assertEquals("شب بخیر", Greeting.of(23 * 60 + 59)); assertEquals("شب بخیر", Greeting.of(0))
    }
}
