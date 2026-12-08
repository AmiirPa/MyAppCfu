package ir.konkur.planner.v131

import ir.konkur.planner.notify.SessionLines
import ir.konkur.planner.notify.SessionLines.Slot
import org.junit.Assert.*
import org.junit.Test

/**
 * v13.1 QA sweep of the session lines (the user 23:15: «بعدی … از ۱۶:۰۰» although the next session is tomorrow 06:20; «در حال
 * مطالعه13:50»; left-aligned lines on an English phone). The real formatter, a real-shaped day, five clock times.
 */
class V131SessionLinesTest {
    private val today = 20793L   // 1405/09/15
    // today: 16:00 math (passed by evening), 22:55 light review; tomorrow: 06:20 light review, 16:00 math
    private val slots = listOf(Slot(1, today, 16 * 60, 16 * 60 + 40), Slot(2, today, 22 * 60 + 55, 23 * 60 + 15),
        Slot(3, today + 1, 6 * 60 + 20, 6 * 60 + 40), Slot(4, today + 1, 16 * 60, 16 * 60 + 40))
    private val math = "ریاضی و آمار دهم درس ۱ از صفحه‌ی ۱۰ تا ۱۳"
    private fun clean(s: String) = s.replace(Regex("[\u200F\u2066\u2068\u2069]"), "")

    private fun check(s: String) {
        assertTrue("RLM first: $s", s.startsWith("\u200F"))
        assertFalse("Latin digits: $s", s.any { it in '0'..'9' })
        assertFalse("double space: $s", s.contains("  "))
        assertFalse("page and time ranges mixed with «از»: $s", Regex("صفحه.*از .*[۰-۹]{2}:[۰-۹]{2}").containsMatchIn(clean(s)))
        assertFalse("awkward wording: $s", s.contains("کار سبک ورق"))
    }

    @Test fun nextAt2315IsTomorrow0620() {
        val n = SessionLines.pickNext(slots, today, 23 * 60 + 15, excludeId = 2, afterMin = 23 * 60 + 15)!!
        assertEquals(3L, n.id)
        val line = SessionLines.rtl(SessionLines.next(today, n, "کار سبک ورق زدن درس فردا"))
        check(line)
        assertEquals("بعدی · فردا ساعت ۰۶:۲۰ — مرور سبک درس فردا", clean(line))
    }

    @Test fun qaSweepAtFiveTimes() {
        val expect = mapOf(6 * 60 to 3L /* 06:00 → today's? none left before tomorrow? */, 16 * 60 + 30 to 2L, 22 * 60 + 59 to 3L, 23 * 60 + 15 to 3L)
        // 06:00 of TODAY: the 16:00 session is next
        assertEquals(1L, SessionLines.pickNext(slots, today, 6 * 60)!!.id)
        assertEquals(2L, SessionLines.pickNext(slots, today, 16 * 60 + 30)!!.id)
        assertEquals("during 22:55–23:15 the next is tomorrow", 3L, SessionLines.pickNext(slots, today, 22 * 60 + 59, excludeId = 2)!!.id)
        assertEquals(3L, SessionLines.pickNext(slots, today, 23 * 60 + 15, excludeId = 2)!!.id)
        // 00:30 is already tomorrow's date: the 06:20 session is «today»
        val n = SessionLines.pickNext(slots, today + 1, 30)!!
        assertEquals(3L, n.id); assertEquals("", SessionLines.dayLabel(today + 1, n.day))
        for (now in expect.keys + 30) {
            val day = if (now == 30) today + 1 else today
            val nx = SessionLines.pickNext(slots, day, now, excludeId = 2) ?: continue
            check(SessionLines.rtl(SessionLines.next(day, nx, math)))
        }
        val nx = SessionLines.next(today, slots[3], math)
        assertEquals("بعدی · فردا ساعت ۱۶:۰۰ — ریاضی و آمار دهم · درس ۱ · ص ۱۰–۱۳", clean(nx))
        assertEquals("a weekday two days on", "سه‌شنبه", SessionLines.dayLabel(today, today + 2))
    }

    @Test fun runningTitleTomorrowAndCompact() {
        val t = SessionLines.rtl(SessionLines.runningTitle(13 * 60_000L + 50_000L))
        check(t); assertEquals("در حال مطالعه · ۱۴ دقیقه مانده", clean(t))
        val tb = SessionLines.rtl(SessionLines.tomorrow("کار سبک ورق زدن درس فردا", 6 * 60 + 20, 6 * 60 + 40))
        check(tb); assertEquals("مرور سبک درس فردا | از ۰۶:۲۰ تا ۰۶:۴۰", clean(tb))
        val sh = SessionLines.tomorrowShort("عربی، زبان قرآن دوازدهم درس ۳ از صفحه‌ی ۴۰ تا ۴۸", 16 * 60, 20)
        assertFalse("no mid-word cut", clean(sh).substringBefore("…").endsWith("زب"))
        assertEquals("ریاضی و آمار دهم · درس ۱ · ص ۱۰–۱۳", SessionLines.compact(math))
        assertEquals("ساعت \u2066۰۶:۲۰\u2069 تا \u2066۰۶:۴۰\u2069", SessionLines.timeLine(380, 400))
        assertTrue(SessionLines.rtl("a\nb").split('\n').all { it.startsWith("\u200F") })
    }
}
