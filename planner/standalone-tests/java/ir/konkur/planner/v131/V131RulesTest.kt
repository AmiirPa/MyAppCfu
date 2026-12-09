package ir.konkur.planner.v131

import ir.konkur.planner.data.UsedMinutes
import ir.konkur.planner.notify.FirstRealRule
import ir.konkur.planner.notify.NotifCard
import ir.konkur.planner.notify.NotifDedupe
import org.junit.Assert.*
import org.junit.Test

/** v13.1 hotfix (the user 2026-12-07: «هیچ اعلانی نمی‌آید، برنامه نمی‌سازد», «اعلان تکراری و بی‌فایده») — pure rules */
class V131RulesTest {
    /** ROOT CAUSE: «شروع» 06:20 + «خواندم» hours later counted the whole gap as studied → today's budget ≤ 0 → no session today */
    @Test fun usedMinutesNeverExceedThePlannedSlot() {
        assertEquals("06:20 start, «خواندم» 9 h later: 20 min, not 540", 20, UsedMinutes.of(540, 20, 100))
        assertEquals(15, UsedMinutes.of(15, 20, 100))
        assertEquals("no clock: the claimed share", 10, UsedMinutes.of(null, 20, 50))
        assertEquals("never negative", 0, UsedMinutes.of(-5, 20, 100))
        assertEquals("pace at most 2× the slot", 40, UsedMinutes.pace(540, 20))
    }

    @Test fun summariesAreDedupedPerDayButSessionAlertsNever() {
        val sum = NotifCard(NotifCard.Kind.INFO, "امروز ۱ جلسه ثبت شد", "فردا اولین جلسه ۱۵:۳۰")
        val seen = setOf(NotifDedupe.key(sum))
        assertFalse("the same summary twice a day", NotifDedupe.decide(sum, seen))
        assertTrue("a different summary", NotifDedupe.decide(sum.copy(meta = "فردا اولین جلسه ۱۶:۰۰"), seen))
        assertTrue("first time", NotifDedupe.decide(sum, emptySet()))
        for (k in NotifCard.Kind.entries.filter { it !in NotifDedupe.DEDUPED }) {
            val c = sum.copy(kind = k)
            assertTrue("$k is never deduped", NotifDedupe.decide(c, setOf(NotifDedupe.key(c))))
        }
        assertEquals(setOf(NotifCard.Kind.INFO, NotifCard.Kind.DAY_END), NotifDedupe.DEDUPED)
    }

    private data class B(val id: Int, val start: Int, val micro: Boolean, val optional: Boolean = false, val pending: Boolean = true)

    @Test fun tomorrowLineNamesTheFirstRealSessionNotTheLightTask() {
        val micro = B(1, 6 * 60 + 20, true); val math = B(2, 15 * 60 + 30, false); val opt = B(3, 15 * 60, false, optional = true)
        fun pick(l: List<B>) = FirstRealRule.of(l, { it.start }) { it.pending && !it.optional && !it.micro }
        assertEquals(2, pick(listOf(math, opt, micro))?.id)
        assertEquals("only light tasks → the first one", 1, pick(listOf(micro))?.id)
        assertNull(pick(emptyList()))
    }
}
