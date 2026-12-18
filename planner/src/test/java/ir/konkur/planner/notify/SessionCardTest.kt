package ir.konkur.planner.notify

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** MyAppCfu 2026-12-11: the session card states, wording and order (the user's 16:37 / 16:42 / 16:56 shots) */
class SessionCardTest {
    private val min = 60_000L
    private val start = 1_000_000_000_000L
    private val end = start + 34 * min

    @Test fun stateFollowsTheClockAndTheConfirmedStart() {
        assertEquals(SessionCard.State.BEFORE, SessionCard.state(start - 5 * min, start, end, null))
        assertEquals(SessionCard.State.DUE, SessionCard.state(start + 30_000, start, end, null))
        assertEquals(SessionCard.State.LATE, SessionCard.state(start + 26 * min, start, end, null))
        // «در حال انجام» only after «شروع کردم» — never because the clock passed the start
        assertEquals(SessionCard.State.RUNNING, SessionCard.state(start + 26 * min, start, end, start + 20 * min))
        assertEquals(SessionCard.State.ENDED, SessionCard.state(end + 1, start, end, null))
        assertEquals(SessionCard.State.ENDED, SessionCard.state(end + 1, start, end, start))
    }

    @Test fun actionsMatchTheStateAndNeverOpenTheApp() {
        val opensApp = setOf("partial", "focus", "pause_custom", "suspect", "fromnow")
        for (s in SessionCard.State.entries) {
            val acts = SessionCard.actions(s)
            assertTrue(acts.size in 1..3)
            assertTrue("$s ${acts.map { it.what }}", acts.none { it.what in opensApp })
        }
        assertEquals(listOf("start", "snooze", "missed"), SessionCard.actions(SessionCard.State.LATE).map { it.what })
        assertEquals(listOf("done", "ext10", "stop"), SessionCard.actions(SessionCard.State.RUNNING).map { it.what })
        assertEquals(listOf("کامل انجام دادم", "نیمه‌کاره", "انجام ندادم"), SessionCard.actions(SessionCard.State.ENDED).map { it.label })
    }

    @Test fun statusNamesWhatTheCountdownCounts() {
        assertTrue(SessionCard.status(SessionCard.State.BEFORE, "۱۶:۱۵").endsWith(SessionCard.TO_START))
        assertTrue(SessionCard.status(SessionCard.State.RUNNING, "۱۶:۱۵").endsWith(SessionCard.TO_END))
        assertTrue(SessionCard.status(SessionCard.State.LATE, "۱۶:۱۵").contains("هنوز تأیید نکردی"))
        assertFalse(SessionCard.status(SessionCard.State.LATE, "۱۶:۱۵").contains("در حال"))
        assertEquals(start, SessionCard.countdownTo(SessionCard.State.BEFORE, start, end))
        assertEquals(end, SessionCard.countdownTo(SessionCard.State.DUE, start, end))
        assertNull(SessionCard.countdownTo(SessionCard.State.ENDED, start, end))
    }

    @Test fun cardIsWhatThenWhenThenStatus() {
        val c = SessionCard.card(SessionCard.State.ENDED, "اقتصاد · تحلیل ۵ تست غلط درس ۱", 16 * 60 + 45, 16 * 60 + 55, start, end, "economy", 7L,
            next = SessionCard.nextLine(16 * 60 + 55, "ریاضی ۱۰ درس ۲: معادله", 17 * 60 + 5, 0))
        assertEquals("پایان: اقتصاد · تحلیل ۵ تست غلط درس ۱", c.headline)
        val l = SessionCard.lines(c)
        assertEquals(c.headline, l.title)
        assertTrue(l.name, l.name.startsWith(c.whenRange!!))
        assertTrue(l.name.endsWith("چقدر انجام شد؟"))
        assertEquals(listOf("بعدی: استراحت ۱۰ دقیقه تا ۱۷:۰۵، بعد ریاضی ۱۰ درس ۲: معادله"), l.details)
        assertEquals(7L, c.blockId)
    }

    @Test fun whatAddsTheSubjectOnlyWhenMissing() {
        assertEquals("اقتصاد · تحلیل ۵ تست غلط درس ۱", SessionCard.what("اقتصاد", "تحلیل ۵ تست غلط درس ۱"))
        assertEquals("اقتصاد دهم درس ۱: کسب و کار", SessionCard.what("اقتصاد", "اقتصاد دهم درس ۱: کسب و کار"))
        assertEquals("مرور", SessionCard.what(null, "مرور"))
    }

    @Test fun nextLineSaysBreakTomorrowOrNothing() {
        assertEquals("بعدی: ساعت ۱۹:۰۰، ریاضی", SessionCard.nextLine(17 * 60, "ریاضی", 19 * 60, 0))
        assertEquals("بعدی: فردا ساعت ۰۷:۰۰، ریاضی", SessionCard.nextLine(22 * 60, "ریاضی", 7 * 60, 1))
        assertEquals("برای امروز جلسه‌ی دیگری نمانده", SessionCard.nextLine(22 * 60, null, null, 0))
    }

    @Test fun breakIsItsOwnCard() {
        val b = SessionCard.breakCard("ثبت شد: کامل", "ریاضی ۱۰ درس ۲", 17 * 60 + 5, 17 * 60 + 40, start, 0, "math", 9L, nowMin = 16 * 60 + 56)
        assertEquals("استراحت تا ۱۷:۰۵", b.headline)
        assertEquals("break", b.subject)
        assertEquals(start, b.countdownTo)
        assertEquals(listOf("start"), b.actions.map { it.what })
        assertTrue(b.next!!.startsWith("بعدی: ریاضی ۱۰ درس ۲"))
        val far = SessionCard.breakCard("ثبت شد: کامل", "ریاضی", 20 * 60, 20 * 60 + 30, start, 0, "math", 9L, nowMin = 16 * 60)
        assertEquals("جلسه‌ی بعدی ساعت ۲۰:۰۰", far.headline)
        val over = SessionCard.breakCard("ثبت شد: کامل", null, null, null, null, 0, null, null)
        assertEquals("برنامه‌ی امروز تمام شد", over.headline)
        assertNull(over.countdownTo)
    }

    @Test fun lateStartAlertIsDroppedNearTheEnd() {
        assertTrue(SessionCard.startAlertUseful(end - 10 * min, end))
        assertFalse(SessionCard.startAlertUseful(end - 2 * min, end))
    }
}
