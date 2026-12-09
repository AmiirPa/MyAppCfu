package ir.konkur.planner.v13

import ir.konkur.engine.PlanStats
import ir.konkur.planner.data.CapacitySummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** v13 plan-capacity sheet: one model, no duplicate paragraphs, lessons grouped by subject (device shot 1796580070569) */
class CapacitySummaryTest {
    private val p1 = "برای یک دور کامل با خواندن، فیلم، تست و تحلیل حدود ۷ ساعت و ۱۳ دقیقه در روز لازم است و برای سه دور کامل حدود ۱۰ ساعت و ۲۸ دقیقه در روز؛ برنامه‌ی الان ۴ ساعت و ۴ دقیقه در روز است؛ اول دور اول همه‌ی درس‌ها چیده می‌شود."
    private val fast = "۲۴۹ درس با خواندن سریع می‌آید، حدود ۲۸۸ ساعت و ۱۱ دقیقه کمتر از خواندن کامل: تاریخ ۲ درس ۹، تاریخ ۳ - ایران و جهان معاصر درس ۲، تاریخ ۲ درس ۵، تاریخ ۲ درس ۱۱، جغرافیا ۲ درس ۴ و ۲۳۷ درس دیگر. با بالا رفتن ساعت‌ها کامل می‌شوند."
    private val pri = "اولویت‌ها چیده شد؛ زبان و ادبیات فارسی، اقتصاد، روان‌شناسی اول با تست بیشتر."
    private val stats = PlanStats(300, 0, 0, 4, 1.0, 0, plannedPerDay = 244, onePassPerDay = 433, threePassPerDay = 628, pass1Share = 0.64,
        lessonsFull = 208, lessonsTotal = 340, passShares = listOf(0.64, 0.04, 0.0, 0.0))

    @Test fun noDuplicateParagraphs() {
        val s = CapacitySummary.of(stats, listOf(p1, fast, pri, "درس‌های پربازده جلوتر چیده شد؛ هر ساعت اضافه خودکار به درس‌های بعدی می‌رسد.", p1))
        val ps = CapacitySummary.paragraphs(s)
        assertEquals("no paragraph twice", ps.size, ps.toSet().size)
        assertTrue(s.notes.isEmpty())
    }

    @Test fun oneModelThreeRowsAndGroups() {
        val s = CapacitySummary.of(stats, listOf(p1, fast, pri))
        assertEquals("با ۴ ساعت و ۴ دقیقه در روز، دور اول ۶۴٪ کامل می‌شود.", s.headline)
        // v14: no «لازم برای دور اول کامل» row (the user: never suggest more hours outside Settings)
        assertEquals(2, s.rows.size)
        assertEquals("۱۳۲ از ۳۴۰", s.rows[1].value)
        assertTrue(s.options.isEmpty())
        val tarikh = s.groups.first { it.subject == "تاریخ" }
        assertEquals(4, tarikh.count)    // «تاریخ ۲» ×3 and «تاریخ ۳ - …» ×1 → one subject
        assertEquals(237, s.otherFast)
        assertEquals("اول: زبان و ادبیات فارسی، اقتصاد، روان‌شناسی (با تست بیشتر)", s.priority)
        assertEquals(4, s.passes.size)
        CapacitySummary.paragraphs(s).forEach { assertFalse("bare 0%: $it", it.endsWith("، ۰٪")) }
    }
}
