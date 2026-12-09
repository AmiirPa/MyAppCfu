package ir.konkur.planner.v14

import ir.konkur.engine.CoverageReport
import ir.konkur.engine.ItemInfo
import ir.konkur.engine.TaskKind
import ir.konkur.engine.UnplacedLesson
import ir.konkur.planner.art.WidgetText
import ir.konkur.planner.data.CoverageText
import ir.konkur.planner.data.ReplanDebounce
import org.junit.Assert.*
import org.junit.Test

/** v15.2 widget words ([WidgetText]), the coverage block ([CoverageText]) and the re-plan debounce — pure JVM tests */
class V152TextTest {
    private val R = "۱۷:۰۶ تا ۱۷:۴۰"
    private val FULL = "۱۷:۰۶\u00A0تا\u00A0۱۷:۴۰"
    /** a width rule: every char counts 1 (enough to drive the fallbacks) */
    private fun w(n: Int): (String) -> Boolean = { it.length <= n }

    @Test fun rangeFormsAreWholeAndUnbreakable() {
        assertEquals(listOf(FULL, "۱۷:۰۶–۱۷:۴۰", "۱۷:۰۶"), WidgetText.rangeForms(R))
        assertEquals(listOf("۰۸:۰۰"), WidgetText.rangeForms("۰۸:۰۰"))
        assertEquals(FULL, WidgetText.rangeForms("\u2066۱۷:۰۶\u00A0تا\u00A0۱۷:۴۰\u2069").first())
        assertEquals("start clock when nothing fits", "۱۷:۰۶", WidgetText.rangeFit(R, w(2)))
    }

    @Test fun sessionLineNeverLosesTheClock() {
        val title = "ریاضی و آمار دهم · درس ۱ · ص ۱۰–۱۳"
        for (n in 3..80) {
            val s = WidgetText.sessionLine(R, title, "بعدی:", w(n))
            assertTrue("width $n: «$s» has a whole clock", s.contains(FULL) || s.contains("۱۷:۰۶–۱۷:۴۰") || s.contains("۱۷:۰۶"))
            assertFalse("width $n: never a cut clock «$s»", Regex("۱۷:۰…|۱۷:…|۱۷…").containsMatchIn(s))
        }
        assertEquals("بعدی: $FULL، $title", WidgetText.sessionLine(R, title, "بعدی:", w(200)))
        // the title is shortened by WHOLE words with «…» before the clock gives way
        val mid = WidgetText.sessionLine(R, title, "بعدی:", w(FULL.length + 14))
        assertTrue(mid, mid.startsWith(FULL) && mid.endsWith("…"))
        assertTrue("whole words: $mid", title.startsWith(mid.removePrefix("$FULL، ").removeSuffix("…").trim()))
    }

    @Test fun rangeLineDropsPrefixAndLengthBeforeTheClock() {
        assertEquals("الان: $FULL، ۳۴ دقیقه", WidgetText.rangeLine(R, "الان:", "۳۴ دقیقه", w(100)))
        assertEquals(FULL, WidgetText.rangeLine(R, "الان:", "۳۴ دقیقه", w(FULL.length)))
        assertEquals("۱۷:۰۶–۱۷:۴۰", WidgetText.rangeLine(R, "الان:", "۳۴ دقیقه", w(11)))
        assertEquals("۱۷:۰۶", WidgetText.rangeLine(R, null, null, w(1)))
    }

    @Test fun titlesAreShortenedByWholeWords() {
        val t = "دین و زندگی دوازدهم درس سیزدهم مسئولیت بزرگ ما"
        val s = WidgetText.titleFit(t, w(20))
        assertTrue(s.endsWith("…") && s.length <= 20)
        val kept = s.removeSuffix("…")
        assertTrue("whole words only: $s", t.startsWith(kept) && (kept.length == t.length || t[kept.length] == ' '))
        assertEquals(t, WidgetText.titleFit(t, w(100)))
    }

    @Test fun statesAreCalmAndPlain() {
        assertEquals(WidgetText.State.NO_PLAN, WidgetText.state(false, false, false, 0, 0, false, false))
        assertEquals(WidgetText.State.RUNNING, WidgetText.state(true, true, true, 5, 0, false, true))
        assertEquals(WidgetText.State.SLEEP, WidgetText.state(true, true, false, 5, 0, false, true))
        assertEquals(WidgetText.State.NEXT, WidgetText.state(true, true, false, 5, 0, false, false))
        assertEquals(WidgetText.State.NOTHING_TODAY, WidgetText.state(true, false, false, 0, 0, false, false))
        assertEquals(WidgetText.State.DAY_OPEN_UNLOGGED, WidgetText.state(true, false, false, 5, 2, false, false))
        assertEquals(WidgetText.State.DAY_DONE_ALL, WidgetText.state(true, false, false, 5, 0, true, false))
        assertEquals(WidgetText.State.DAY_DONE_SOME, WidgetText.state(true, false, false, 5, 0, false, false))
        for (s in WidgetText.State.entries) {
            val l = WidgetText.stateLine(s, 2, "۰۶:۲۰")
            assertTrue("$s: no push / jargon «$l»", WidgetText.NoPush.ok(l))
            assertFalse("$s: no hours numbers «$l»", l.contains("ساعت") && s != WidgetText.State.SLEEP)
        }
        assertEquals("۲ جلسه ثبت نشده؛ بزن و ثبت کن", WidgetText.stateLine(WidgetText.State.DAY_OPEN_UNLOGGED, 2))
    }

    @Test fun sleepWindowOverMidnight() {
        assertTrue(WidgetText.inSleep(23 * 60 + 30, 23 * 60, 6 * 60))
        assertTrue(WidgetText.inSleep(2 * 60, 23 * 60, 6 * 60))
        assertFalse(WidgetText.inSleep(6 * 60, 23 * 60, 6 * 60))
        assertFalse(WidgetText.inSleep(12 * 60, 23 * 60, 6 * 60))
        assertTrue(WidgetText.inSleep(60, 30, 7 * 60))
        assertFalse(WidgetText.inSleep(60, 0, 0))
    }

    @Test fun plainWordsReachNoWidget() {
        assertEquals("مرور سریع حفظیات (صبح)", WidgetText.plain("لایتنر صبح"))
        assertFalse(WidgetText.plain("بلوک بعدی").contains("بلوک"))
        assertFalse(WidgetText.plain("اسلات خالی").contains("اسلات"))
        assertTrue(WidgetText.NoPush.ok(WidgetText.plain("مرور لایتنر عربی")))
        assertFalse(WidgetText.NoPush.ok("بدهی امروز: ۲ جلسه"))
    }

    /* ---------------- coverage block */
    private val cov = CoverageReport(0.864, 0.951, listOf(0.0, 0.0, 0.0), listOf(1.0, 0.95, 0.90, 0.85), 340,
        listOf(UnplacedLesson("dini11:14", "dini", "دین و زندگی", "دین و زندگی یازدهم — درس ۱۴: مرجعیت و ولایت فقیه", 9, 0.0),
            UnplacedLesson("dini11:15", "dini", "دین و زندگی", "دین و زندگی یازدهم — درس ۱۵: رهبری و مردم", 8, 0.0),
            UnplacedLesson("eqtesad10:12", "economy", "اقتصاد", "اقتصاد دهم — درس ۱۲: بودجه‌بندی", 6, 0.3)))

    @Test fun coverageRowsShowTargetAndNowInOrder() {
        val rows = CoverageText.rows(cov)
        assertEquals(5, rows.size)
        assertTrue(rows[0].label.startsWith("خواندن اول")); assertTrue(rows[1].label.startsWith("مرورهای کوتاه")); assertTrue(rows[2].label.startsWith("خواندن دوم"))
        assertEquals("۱۰۰٪", rows[0].target); assertEquals("۹۵٪", rows[2].target); assertEquals("۹۰٪", rows[3].target); assertEquals("۸۵٪", rows[4].target)
        assertFalse(rows[0].met); assertTrue(rows[1].met)
        assertEquals("تا کنکور: خواندن اول ۸۶٪، مرورهای کوتاه ۹۵٪، خواندن دوم ۰٪", ir.konkur.engine.Coverage.line(cov))
    }

    @Test fun unplacedLessonsByNameWithPages() {
        val l = CoverageText.unplacedLines(cov)
        assertEquals(listOf("دین و زندگی یازدهم: درس ۱۴ و ۱۵ (۱۷ صفحه)", "اقتصاد دهم: درس ۱۲ (۶ صفحه)"), l)
        assertTrue(CoverageText.unplacedHead(cov).startsWith("۳ درس (۲۳ صفحه)"))
        assertTrue(CoverageText.unplacedHead(cov.copy(unplaced = emptyList())).startsWith("همه‌ی درس‌ها"))
    }

    @Test fun neededTimeIsAFactNeverAPush() {
        assertTrue(CoverageText.neededLine(0, 245, false).contains("جا می‌شود"))
        val l = CoverageText.neededLine(85, 245, false)
        assertTrue(l, l.contains(ir.konkur.engine.Fa.duration(330)) && l.contains("فقط برای دانستن"))
        assertFalse("no «بیشتر بخوان» style advice", l.contains("بخوان") || l.contains("اضافه کن"))
        assertTrue(CoverageText.neededLine(null, 245, true).contains("حساب"))
    }

    @Test fun freedMinutesComeFromTheCurrentCatalog() {
        val cat = listOf(ItemInfo("rd:dini11:14:1", TaskKind.READ_TEXTBOOK, "dini", 1, 40.0, "x"), ItemInfo("tt:dini11:14:1", TaskKind.TEST_TALIFI, "dini", 1, 20.0, "x"),
            ItemInfo("rd:dini11:14:2", TaskKind.READ_TEXTBOOK, "dini", 2, 16.0, "x"), ItemInfo("rd:dini11:15:1", TaskKind.READ_TEXTBOOK, "dini", 1, 30.0, "x"))
        assertEquals(76, CoverageText.freedMinutes(cat, "dini11:14"))
        assertEquals(38, CoverageText.freedMinutes(cat, "dini11:14", 0.5))
        assertEquals(0, CoverageText.freedMinutes(cat, "dini11:99"))
    }

    @Test fun changeLineSaysWhatChangedPlainly() {
        val after = cov.copy(firstRead = 0.89, unplaced = cov.unplaced.take(1))
        val l = ir.konkur.engine.Coverage.changeLine(cov, after, 125, restored = false)
        assertTrue(l, l.startsWith("حدود ${ir.konkur.engine.Fa.duration(125)} آزاد شد"))
        assertTrue(l, l.contains("خواندن اول از ۸۶٪ به ۸۹٪") && l.contains("۲ درس دیگر جا شد"))
        assertTrue(ir.konkur.engine.Coverage.changeLine(cov, cov, 0, restored = true).startsWith("به برنامه برگشت"))
    }

    @Test fun replansAreMergedIntoOne() {
        val g = ReplanDebounce.Gate()
        g.request(0); g.request(200); g.request(650)
        assertFalse(g.tick(1000)); assertTrue(g.tick(650 + ReplanDebounce.WINDOW_MS)); assertFalse(g.tick(5000))
        assertEquals(1, g.fired)
    }
}
