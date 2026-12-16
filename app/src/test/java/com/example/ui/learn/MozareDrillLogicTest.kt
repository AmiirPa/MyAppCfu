package com.example.ui.learn

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** منطق خالص «تمرین تسلط» شگرد مضارع: کدها = «کدینگ جدولی» متن تأییدشده؛ غلط تا دو بار درست تکرار می‌شود؛ مرور ۱/۳/۷/۳۰. */
class MozareDrillLogicTest {

    private val items = MozareDrillData.items

    @Test
    fun codes_match_the_approved_table() {
        // متن تأییدشده: غائب مرد: یـُ · یـانِ · یـونَ | غائب زن: تـُ · تـانِ · یـْنَ | مخاطب مرد: تـُ · تـانِ · تـونَ |
        // مخاطب زن: تـینَ · تـانِ · تـْنَ | متکلم: أـُ · نـُ
        val expected = listOf("یـُ", "یـانِ", "یـونَ", "تـُ", "تـانِ", "یـْنَ", "تـُ", "تـانِ", "تـونَ", "تـینَ", "تـانِ", "تـْنَ", "أـُ", "نـُ")
        assertEquals(14, items.size)
        assertEquals(expected, items.map { it.code })
        assertTrue(items.all { it.prefix in MozareDrillData.prefixes && it.ending in MozareDrillData.endings })
        // ستون وسط (دو نفر) همیشه «انِ»
        assertTrue(items.filter { it.count == 2 }.all { it.ending == "ـانِ" })
    }

    @Test
    fun all_correct_finishes_in_14_answers() {
        var s = DrillSession.start(items.indices.toList())
        var n = 0
        while (!s.done) {
            val it = items[s.current!!]
            val (next, ok) = s.answer(it.prefix, it.ending)
            assertTrue(ok); s = next; n++
        }
        assertEquals(14, n)
        assertEquals(14, s.mastered)
        assertNull(s.current)
    }

    @Test
    fun a_miss_comes_back_until_correct_twice() {
        var s = DrillSession.start(items.indices.toList())
        val first = s.current!!
        val wrongPrefix = MozareDrillData.prefixes.first { it != items[first].prefix }
        val (afterMiss, ok) = s.answer(wrongPrefix, items[first].ending)
        assertFalse(ok)
        s = afterMiss
        assertEquals(2, s.need[first])
        assertTrue(first in s.queue)
        assertEquals(DrillSession.REINSERT_GAP, s.queue.indexOf(first))
        // همه را درست جواب بده و بشمار صیغهٔ غلط چند بار دیگر آمد
        var seen = 0
        while (!s.done) {
            val i = s.current!!
            if (i == first) seen++
            s = s.answer(items[i].prefix, items[i].ending).first
        }
        assertEquals(2, seen)
    }

    @Test
    fun wrong_ending_alone_is_a_miss() {
        val s = DrillSession.start(listOf(9) + (items.indices - 9))
        // أَنْتِ = تـینَ؛ «تـُ» غلط است
        assertFalse(s.answer("ت", "ـُ").second)
        assertTrue(s.answer("ت", "ـینَ").second)
    }

    @Test
    fun encode_decode_roundtrip_and_garbage() {
        var s = DrillSession.start(items.indices.reversed().toList())
        s = s.answer("أ", "ـُ").first
        val back = DrillSession.decode(s.encode())
        assertNotNull(back)
        assertEquals(s, back)
        assertNull(DrillSession.decode(""))
        assertNull(DrillSession.decode("x|y"))
        assertNull(DrillSession.decode("99|1,1"))
        // صف خالی و همه تمام
        val done = DrillSession(emptyList(), List(14) { 0 })
        assertEquals(done, DrillSession.decode(done.encode()))
        assertTrue(done.done)
    }

    @Test
    fun review_days_1_3_7_30() {
        val m = 1000L
        assertFalse(MozareReviewSchedule.isDue(-1, 0, m + 5))
        assertFalse(MozareReviewSchedule.isDue(m, 0, m))
        assertTrue(MozareReviewSchedule.isDue(m, 0, m + 1))
        assertEquals(m + 1, MozareReviewSchedule.nextDue(m, 0))
        assertEquals(m + 3, MozareReviewSchedule.nextDue(m, 1))
        assertEquals(m + 7, MozareReviewSchedule.nextDue(m, 2))
        assertEquals(m + 30, MozareReviewSchedule.nextDue(m, 3))
        assertNull(MozareReviewSchedule.nextDue(m, 4))
        assertFalse(MozareReviewSchedule.isDue(m, 4, m + 400))
        // مرور روز ۱ ← مرحلهٔ ۱
        assertEquals(1, MozareReviewSchedule.stageAfterReview(m, 0, m + 1))
        // عقب‌افتاده: روز ۱۰ همهٔ مرورهای ۱، ۳ و ۷ را می‌پوشاند
        assertEquals(3, MozareReviewSchedule.stageAfterReview(m, 0, m + 10))
        assertEquals(4, MozareReviewSchedule.stageAfterReview(m, 3, m + 30))
    }

    @Test
    fun next_review_text() {
        assertEquals("مرور بعدی: فردا", nextReviewText(100, 0, 100))
        assertEquals("مرور بعدی: ۳ روز دیگر", nextReviewText(100, 1, 100))
        assertEquals("مرور امروز", nextReviewText(100, 0, 101))
        assertEquals("همهٔ مرورها انجام شد.", nextReviewText(100, 4, 200))
    }
}
