package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

class V7ToneTest {
    private val today = 20000L
    private fun f(why: String = "", who: String = "") = ToneFacts(today, today + 240, 300, 45, "عربی", why, who)

    @Test fun poolSizeAndSafety() {
        assertTrue(ToneEngine.harsh.size >= 60)
        (1..4).forEach { l -> assertTrue(ToneEngine.harsh.count { it.level == l } >= 12) }
        (ToneEngine.harsh + ToneEngine.own + ToneEngine.serious + ToneEngine.calm + ToneEngine.checkIns).forEach { m ->
            ToneEngine.FORBIDDEN.forEach { bad -> assertFalse("${m.text} has $bad", m.text.contains(bad)) }
            assertFalse(m.text.contains("(")); assertFalse(m.text.contains("استاد"))
        }
        assertEquals(ToneEngine.harsh.size, ToneEngine.harsh.map { it.text }.toSet().size)
    }
    @Test fun escalatesAndResets() {
        var s = ToneState()
        val levels = mutableListOf<Int>()
        repeat(5) { i -> val (n, m) = ToneEngine.onMissed(s, ToneMode.HARSH, f(), seed = i * 7L + 1); s = n; levels += m.level }
        assertEquals(listOf(1, 2, 3, 4, 4), levels)
        assertEquals(5 * 45, s.skippedMinToday)
        s = ToneEngine.onDone(s, today)
        assertEquals(1, ToneEngine.onMissed(s, ToneMode.HARSH, f(), seed = 3).second.level)
        // new day resets
        val (s2, m2) = ToneEngine.onMissed(s, ToneMode.HARSH, f().copy(today = today + 1), seed = 5)
        assertEquals(1, m2.level); assertEquals(45, s2.skippedMinToday)
    }
    @Test fun neverRepeatsInARow() {
        var s = ToneState(); var last = ""
        val seen = mutableListOf<String>()
        repeat(200) { i ->
            if (i % 3 == 0) s = ToneEngine.onDone(s, today)
            val (n, m) = ToneEngine.onMissed(s, ToneMode.HARSH, f("می‌خوام معلم بشم", "مادرم"), seed = (i * 31L) % 7)
            assertNotEquals("repeat at $i", last, m.id); last = m.id; s = n; seen += m.id
        }
        // per level, nothing repeats until the pool is used up
        var st = ToneState(); val first = mutableListOf<String>()
        val l1 = ToneEngine.harsh.count { it.level == 1 }
        repeat(l1) { i -> st = ToneEngine.onDone(st, today); val (n, m) = ToneEngine.onMissed(st, ToneMode.HARSH, f(), seed = i.toLong()); st = n; first += m.id }
        assertEquals(l1, first.toSet().size)
    }
    @Test fun ownWordsShownBack() {
        var s = ToneState(); var ownSeen = 0
        repeat(12) { i -> val (n, m) = ToneEngine.onMissed(s, ToneMode.HARSH, f("می‌خوام دبیر بشم", "پدرم"), seed = i.toLong()); s = n
            if (m.text.contains("می‌خوام دبیر بشم") || m.text.contains("پدرم")) ownSeen++
            ToneEngine.FORBIDDEN.forEach { assertFalse(m.text.contains(it)) }
            assertFalse(m.text.contains("{")) }
        assertTrue("own words used, got $ownSeen", ownSeen >= 3)
    }
    @Test fun twoBadDaysGiveOneCalmCheckIn() {
        var s = ToneState()
        repeat(3) { i -> s = ToneEngine.onMissed(s, ToneMode.HARSH, f().copy(today = today - 1), seed = i.toLong()).first }
        s = ToneEngine.onMissed(s, ToneMode.HARSH, f(), seed = 1).first
        val (s2, m) = ToneEngine.onMissed(s, ToneMode.HARSH, f(), seed = 2)
        assertTrue(m.checkIn)
        val (_, m3) = ToneEngine.onMissed(s2, ToneMode.HARSH, f(), seed = 3)
        assertFalse("only one check-in a day", m3.checkIn)
    }
    @Test fun calmStaysCalm() {
        var s = ToneState()
        repeat(6) { i -> val (n, m) = ToneEngine.onMissed(s, ToneMode.CALM, f("x", "y"), seed = i.toLong()); s = n
            assertTrue(m.id.startsWith("c")); assertFalse(m.text.contains("x")) }
    }
}
