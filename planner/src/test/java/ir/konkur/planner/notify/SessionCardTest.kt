package ir.konkur.planner.notify

import ir.konkur.engine.Fa
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * MyAppCfu 2026-12-22 (the user's shot «جلسه تموم شد؛ خوندی؟ / تحلیل ۵ تست غلط تحلیل… · ۱۶:۴۵ تا ۱۶:۵۵»): every session card
 * answers WHAT (subject + full lesson), WHEN (separate start / length / remaining parts) and WHAT NEXT, with no fact twice.
 */
class SessionCardTest {
    private val min = 60_000L
    private val start = 1_000_000_000_000L
    private val end = start + 10 * min
    private val what = "اقتصاد دهم — تحلیل ۵ تست غلط درس ۱: کسب و کار"
    private fun bare(s: String?) = s?.filter { it != Fa.LRI && it != Fa.FSI && it != Fa.PDI && it != Fa.RLI }?.replace('\u00A0', ' ')

    @Test fun stateFollowsTheClockAndTheConfirmedStart() {
        assertEquals(SessionCard.State.BEFORE, SessionCard.state(start - 5 * min, start, end, null))
        assertEquals(SessionCard.State.DUE, SessionCard.state(start + 30_000, start, end, null))
        assertEquals(SessionCard.State.LATE, SessionCard.state(start + 5 * min, start, end, null))
        assertEquals(SessionCard.State.RUNNING, SessionCard.state(start + 5 * min, start, end, start + 2 * min))
        assertEquals(SessionCard.State.ENDED, SessionCard.state(end + 1, start, end, null))
        assertEquals(SessionCard.State.ENDED, SessionCard.state(end + 1, start, end, start))
    }

    @Test fun buttonsSayWhatTheyDoAndNeverOpenTheApp() {
        val opensApp = setOf("partial", "focus", "pause_custom", "suspect", "fromnow")
        for (s in SessionCard.State.entries) {
            val acts = SessionCard.actions(s)
            assertTrue(acts.size in 1..3)
            assertTrue("$s ${acts.map { it.what }}", acts.none { it.what in opensApp })
            assertEquals(1, acts.count { it.primary })
        }
        assertEquals(listOf("شروع", "۱۰ دقیقه بعد", "رد کن"), SessionCard.actions(SessionCard.State.DUE).map { it.label })
        assertEquals(listOf("start", "snooze", "missed"), SessionCard.actions(SessionCard.State.LATE).map { it.what })
        assertEquals(listOf("done", "ext10", "stop"), SessionCard.actions(SessionCard.State.RUNNING).map { it.what })
        assertEquals(listOf("کامل خوندم", "نصفه", "نخوندم"), SessionCard.actions(SessionCard.State.ENDED).map { it.label })
    }

    @Test fun whatIsTheBookOnceThenTheTask() {
        assertEquals(what, SessionCard.what("اقتصاد دهم", "تحلیل ۵ تست غلط اقتصاد دهم درس ۱: کسب و کار"))
        assertEquals("اقتصاد دهم — درس ۱ از صفحه‌ی ۱۰ تا ۱۳", SessionCard.what("اقتصاد دهم", "اقتصاد دهم درس ۱ از صفحه‌ی ۱۰ تا ۱۳"))
        // only the subject title known: the grade the phrase gives stays with it
        assertEquals("اقتصاد دهم — تحلیل ۵ تست غلط درس ۱", SessionCard.what("اقتصاد", "تحلیل ۵ تست غلط اقتصاد دهم درس ۱"))
        assertEquals("اقتصاد — تحلیل ۵ تست غلط درس ۱", SessionCard.what("اقتصاد", "تحلیل ۵ تست غلط درس ۱"))
        assertEquals("مرور", SessionCard.what(null, "مرور"))
        // the head is never repeated
        val w = SessionCard.what("عربی یازدهم", "مرور عربی یازدهم درس ۳")
        assertEquals(1, Regex("عربی یازدهم").findAll(w).count())
    }

    @Test fun cellsAreSeparateAndExact() {
        val c = SessionCard.card(SessionCard.State.RUNNING, what, 16 * 60 + 45, 16 * 60 + 55, start, end, "economy", 7L,
            next = SessionCard.nextLine(16 * 60 + 55, "ریاضی دهم — درس ۲", 17 * 60 + 5, 0))
        val k = c.cells!!
        assertEquals("شروع ۱۶:۴۵", bare(k.start))
        assertEquals("۱۰ دقیقه", k.length)
        assertEquals("۱۶:۴۵ تا ۱۶:۵۵", bare(k.range))
        assertFalse(k.range!!.contains('–') || k.range!!.contains('-'))
        assertEquals("مانده", k.leftLabel)
        assertEquals(end, k.leftTo)
        assertEquals("تا ۱۶:۵۵", bare(k.leftText))
        // clocks are bidi-isolated so «:» and the digits never reorder in RTL
        assertTrue(k.start!!.contains(Fa.FSI) && k.start!!.contains(Fa.PDI))
        // WHAT is the title alone; no state word glued to it, no clock in it
        assertEquals(what, c.headline); assertEquals(what, c.what)
        assertEquals("در حال خواندن", c.status)
        assertEquals("بعدی: استراحت ۱۰ دقیقه، بعد ریاضی دهم", bare(c.next))
        assertEquals("در حال مطالعه", c.badge)
        assertEquals(7L, c.blockId)
    }

    @Test fun noFactTwice() {
        for (s in SessionCard.State.entries) {
            val c = SessionCard.card(s, what, 16 * 60 + 45, 16 * 60 + 55, start, end, "economy", 1L, next = "بعدی: ساعت ۱۸:۰۰، ریاضی")
            val l = SessionCard.lines(c)
            val all = listOf(l.title, l.name) + l.details
            assertEquals("$s $all", all.size, all.toSet().size)
            assertFalse("$s title has a clock", Regex("[0-9۰-۹]{1,2}:[0-9۰-۹]{2}").containsMatchIn(l.title.substringAfter(":")))
            // the status never repeats the minutes / clocks of the cells
            assertFalse("$s ${c.status}", c.status!!.contains("دقیقه"))
        }
    }

    @Test fun beforeCountsToTheStartEndedShowsTheEnd() {
        val b = SessionCard.cells(SessionCard.State.BEFORE, 16 * 60 + 45, 16 * 60 + 55, start, end)
        assertEquals("تا شروع", b.leftLabel); assertEquals(start, b.leftTo)
        val e = SessionCard.cells(SessionCard.State.ENDED, 16 * 60 + 45, 16 * 60 + 55, start, end)
        assertNull(e.leftTo); assertEquals("تمام شد ۱۶:۵۵", bare(e.leftText))
        assertNull(SessionCard.countdownTo(SessionCard.State.ENDED, start, end))
        assertEquals(SessionCard.status(SessionCard.State.ENDED, 0), "وقتش تمام شد؛ چقدر خوندی؟")
    }

    @Test fun nextLineSaysBreakTomorrowOrNothing() {
        assertEquals("بعدی: ساعت ۱۹:۰۰، ریاضی", bare(SessionCard.nextLine(17 * 60, "ریاضی", 19 * 60, 0)))
        assertEquals("بعدی: فردا ساعت ۰۷:۰۰، ریاضی دهم", bare(SessionCard.nextLine(22 * 60, "ریاضی دهم — درس ۲: معادله", 7 * 60, 1)))
        assertEquals("برای امروز جلسه‌ی دیگری نمانده", SessionCard.nextLine(22 * 60, null, null, 0))
    }

    @Test fun breakIsItsOwnCardWithTheSameParts() {
        val b = SessionCard.breakCard("ثبت شد: کامل خوندی", "ریاضی دهم — درس ۲", 17 * 60 + 5, 17 * 60 + 40, start, 0, "math", 9L, nowMin = 16 * 60 + 56)
        assertEquals("بعدی: ریاضی دهم — درس ۲", b.headline)
        assertTrue(b.badge!!.startsWith("استراحت"))
        assertEquals("break", b.subject)   // the cup only on a real break
        assertEquals(listOf("start"), b.actions.map { it.what })
        assertEquals("شروع زودتر", b.actions.single().label)
        assertEquals("شروع ۱۷:۰۵", bare(b.cells!!.start)); assertEquals("۹ دقیقه", b.cells!!.length); assertEquals(start, b.cells!!.leftTo)
        val far = SessionCard.breakCard("ثبت شد: کامل خوندی", "ریاضی", 20 * 60, 20 * 60 + 30, start, 0, "math", 9L, nowMin = 16 * 60)
        assertEquals("جلسه‌ی بعدی: ریاضی", far.headline)
        assertEquals("math", far.subject)  // the next lesson's icon, not a cup
        assertEquals("۳۰ دقیقه", far.cells!!.length)
        val tomorrow = SessionCard.breakCard("ثبت شد: کامل خوندی", "ریاضی", 7 * 60, 7 * 60 + 30, start, 1, "math", 9L, nowMin = 22 * 60)
        assertEquals("برنامه‌ی امروز تمام شد", tomorrow.headline)
        assertEquals("فردا: ریاضی", tomorrow.next)
        assertNull(tomorrow.countdownTo)
        val over = SessionCard.breakCard("ثبت شد: کامل خوندی", null, null, null, null, 0, null, null)
        assertEquals("برنامه‌ی امروز تمام شد", over.headline)
        assertNotNull(over.cells); assertNull(over.subject)
    }

    @Test fun fallbackLineKeepsThePartsInOrder() {
        val c = SessionCard.card(SessionCard.State.ENDED, what, 16 * 60 + 45, 16 * 60 + 55, start, end, "economy", 1L)
        assertEquals("شروع ۱۶:۴۵ · ۱۰ دقیقه · تمام شد ۱۶:۵۵", bare(SessionCard.line(c)))
    }

    @Test fun lateStartAlertIsDroppedNearTheEnd() {
        assertTrue(SessionCard.startAlertUseful(end - 5 * min, end))
        assertFalse(SessionCard.startAlertUseful(end - 2 * min, end))
    }

    @Test fun titleSplitsIntoSubjectActivityAndLessonWithoutRepeating() {
        val (a, b) = SessionCard.splitTitle("اقتصاد دهم — تحلیل ۵ تست غلط درس ۱: کسب و کار و کارآفرینی")
        assertEquals("اقتصاد دهم — تحلیل ۵ تست غلط", a)
        assertEquals("درس ۱: کسب و کار و کارآفرینی", b)
        assertEquals("ریاضی دهم" to "درس ۲: معادله", SessionCard.splitTitle("ریاضی دهم — درس ۲: معادله"))
        assertEquals("مرور" to null, SessionCard.splitTitle("مرور"))
        assertEquals("درس ۱" to null, SessionCard.splitTitle("درس ۱"))
        assertEquals("ریاضی دهم", SessionCard.headOf("ریاضی دهم — درس ۲: معادله‌ی درجه دوم"))
    }

    @Test fun noTimeRangeUsesADash() {
        val r = SessionCard.range(21 * 60 + 30, 21 * 60 + 45)
        assertEquals("۲۱:۳۰ تا ۲۱:۴۵", bare(r))
        assertTrue(r.startsWith(Fa.RLI.toString()) && r.endsWith(Fa.PDI.toString()))
    }
}
