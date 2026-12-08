package ir.konkur.planner.v131

import ir.konkur.planner.data.FromNow
import org.junit.Assert.*
import org.junit.Test

/** v13.1 «چیدن برنامه از الآن» (the user 23:06 «هیچ اتفاقی نمی‌افتد»; «روز استراحت ندارم؛ فقط پیشنهاد بده») */
class V131FromNowTest {
    private val bed = 23 * 60; private val wake = 6 * 60

    @Test fun lateNightIsOnlyASuggestionWithTwoChoices() {
        assertEquals(FromNow.Kind.SLEEP_SUGGEST, FromNow.decide(23 * 60 + 15, bed, wake))
        assertEquals(FromNow.Kind.SLEEP_SUGGEST, FromNow.decide(22 * 60 + 35, bed, wake))   // the 30′ before bed
        assertEquals(FromNow.Kind.SLEEP_SUGGEST, FromNow.decide(30, bed, wake))             // 00:30
        assertEquals("الان وقت خوابه 🌙 — فردا از \u2068۰۶:۲۰\u2069 برنامه آماده‌ست", FromNow.suggestion(6 * 60 + 20))
    }

    @Test fun normalEveningBuilds() {
        assertEquals(FromNow.Kind.BUILD, FromNow.decide(16 * 60 + 30, bed, wake))
        assertEquals(FromNow.Kind.BUILD, FromNow.decide(6 * 60, bed, wake))
        assertEquals(FromNow.Kind.BUILD, FromNow.decide(22 * 60 + 29, bed, wake))
    }

    @Test fun buildNowAnywayRunsPastBedtime() {
        assertEquals(23 * 60 + 15 to 23 * 60 + 59, FromNow.lateWindow(23 * 60 + 15))
        assertEquals(20 * 60 to 21 * 60 + 30, FromNow.lateWindow(20 * 60))
    }

    @Test fun alwaysAVisibleResultNeverARestDay() {
        assertTrue(FromNow.result(3, null).contains("۳ جلسه"))
        assertTrue(FromNow.result(0, 380).contains("فردا"))
        assertTrue(FromNow.result(0, null).isNotBlank())
        for (m in listOf(6 * 60, 16 * 60 + 30, 22 * 60 + 59, 23 * 60 + 15, 30)) assertFalse(FromNow.emptyTodayTitle(m, bed, wake).contains("استراحت"))
    }

    @Test fun noRestDayTextAnywhereInTheApp() {
        val root = java.io.File("/workspace/work/kp4/app/app/src/main")
        val hits = root.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "xml") }.flatMap { f ->
            f.readLines().withIndex().filter { (_, l) -> !l.trim().startsWith("//") && !l.trim().startsWith("*") && !l.trim().startsWith("/**") &&
                (l.contains("\"امروز روز استراحت") || l.contains("\"فردا روز استراحت") || l.contains("روز استراحت است")) }.map { "${f.name}:${it.index + 1}" } }.toList()
        assertTrue("rest-day strings: $hits", hits.isEmpty())
    }
}
