package ir.konkur.planner.v9

import ir.konkur.planner.data.BlockClock
import ir.konkur.planner.data.DayTime
import ir.konkur.planner.data.ReportGate
import ir.konkur.planner.data.SuspectStore
import org.junit.Assert.*
import org.junit.Test

/** v9 rows 42–44 (pure app logic; the engine seams are wired in V9Day.kt) */
class V9DayTest {
    // ---- row 43 anti-cheat ----
    @Test fun row43_twoHourLessonMarkedAtTheStartIsSuspicious() {
        val v = ReportGate.evaluate(plannedMin = 120, elapsedMin = 3, claimed = 1.0)
        assertTrue(v.suspicious); assertEquals("not counted as read", 0.0, v.credit, 0.0)
    }
    @Test fun row43_seventyPercentElapsedIsFullCredit() {
        assertFalse(ReportGate.evaluate(120, 84, 1.0).suspicious)
        assertEquals(1.0, ReportGate.evaluate(120, 84, 1.0).credit, 0.0)
        val mid = ReportGate.evaluate(120, 60, 1.0)
        assertFalse("between 25 % and 70 %: proportional, not suspicious (engine ReportCheck)", mid.suspicious)
        assertEquals(0.5, mid.credit, 1e-9)
        assertTrue("under 25 % of the planned time", ReportGate.evaluate(120, 29, 1.0).suspicious)
    }
    @Test fun row43_partialClaimsAreCheckedProportionally() {
        assertEquals("half claimed after an hour of two → half", 0.5, ReportGate.evaluate(120, 60, 0.5).credit, 1e-9)
        assertEquals("never more than claimed", 0.25, ReportGate.evaluate(120, 100, 0.25).credit, 1e-9)
        assertTrue("half read after ten minutes", ReportGate.evaluate(120, 10, 0.5).suspicious)
        assertFalse("«نخواندم» is never suspicious", ReportGate.evaluate(120, 0, 0.0).suspicious)
        assertFalse("a log after the block ended is fine", ReportGate.evaluate(45, 300, 1.0).suspicious)
    }
    @Test fun row43_realMinutesGiveProportionalCreditNeverMoreThanElapsed() {
        assertEquals(1.0, ReportGate.shareForMinutes(90, 120, 100), 1e-9)          // ≥ 70 %
        assertEquals(0.5, ReportGate.shareForMinutes(60, 120, 100), 1e-9)          // proportional
        assertEquals("capped by the elapsed time", 10.0 / 120, ReportGate.shareForMinutes(100, 120, 10), 1e-9)
        assertEquals(0.0, ReportGate.shareForMinutes(0, 120, 30), 0.0)
    }
    @Test fun row43_realStartIsTheEarliestKnownOne() {
        val plan = 1_000_000L
        assertEquals("focus", BlockClock.start(plan - 600_000L, plan, plan).source)
        assertEquals("notif", BlockClock.start(null, plan - 60_000L, plan).source)
        assertEquals("plan", BlockClock.start(null, null, plan).source)
        assertEquals(10, BlockClock.elapsedMin(plan, plan + 10 * 60_000L + 30_000L))
    }
    @Test fun row43_marksRoundTripAndDaySummary() {
        val m = SuspectStore.Mark(7, 20425, 120, 3, 123L, "notif/plan", 1.0)
        assertEquals(m, SuspectStore.Mark.decode(m.encode()))
        val line = SuspectStore.summaryLine(listOf(m, m.copy(blockId = 8, resolved = true)))!!
        assertTrue(line, line.startsWith("ثبت مشکوک امروز: ۲ جلسه") && line.contains("حساب نشد"))
        assertNull(SuspectStore.summaryLine(emptyList()))
        noBannedText(line); noBannedText(SuspectStore.why(m))
    }

    // ---- rows 42 / 44 ----
    private val items = listOf(
        DayTime.Item(16 * 60, 17 * 60, false, true, "عربی یازدهم درس ۳"),
        DayTime.Item(17 * 60 + 10, 18 * 60, true, false, "تاریخ دهم درس ۲"),
        DayTime.Item(18 * 60 + 10, 19 * 60 + 40, true, false, "فارسی دوازدهم درس ۴"))

    @Test fun row44_untilBedtime() {
        assertEquals(330, DayTime.untilBed(18 * 60, 23 * 60 + 30))
        assertEquals("امروز ۵ ساعت و ۳۰ دقیقه تا وقت خواب", DayTime.bedLine(18 * 60, 23 * 60 + 30))
        assertEquals("bed after midnight", 90, DayTime.untilBed(23 * 60, 30))
        assertEquals(0, DayTime.untilBed(23 * 60 + 40, 23 * 60 + 30))
    }
    @Test fun row42_plannedLeftAndWarnings() {
        assertEquals("rest of the running block + the next one", 5 + 90, DayTime.plannedLeft(items, 17 * 60 + 55))
        val w = DayTime.warnings(items, 17 * 60 + 56, 23 * 60)
        assertTrue(w.toString(), w.any { it.kind == "ending" && it.text == "۴ دقیقه تا پایان وقت این جلسه" && it.title == "تاریخ دهم درس ۲" })
        val late = DayTime.warnings(items, 18 * 60 + 20, 23 * 60)
        assertTrue(late.toString(), late.any { it.kind == "passed" && it.title == "تاریخ دهم درس ۲" && it.text.contains("۲۰ دقیقه پیش") })
        val short = DayTime.warnings(items, 19 * 60, 19 * 60 + 20)
        assertTrue("planned 40′ but only 20′ to bed", short.any { it.kind == "day" })
        assertEquals("برنامه‌ی باقی‌مانده ۴۰ دقیقه، ولی تا خواب فقط ۲۰ دقیقه وقت داری", DayTime.dayLine(items, 19 * 60, 19 * 60 + 20))
        assertNull(DayTime.dayLine(items, 20 * 60, 23 * 60))
        (w + late + short).forEach { noBannedText(it.text) }
    }

    private fun noBannedText(t: String) {
        assertFalse("no parentheses: $t", t.contains('(') || t.contains(')'))
        assertFalse("Persian digits only: $t", t.any { it in '0'..'9' })
        assertFalse("no English: $t", t.any { it in 'a'..'z' || it in 'A'..'Z' })
    }
}
