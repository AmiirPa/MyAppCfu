package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

/** v6 (1 Dec): daily test + analysis, protected sleep, the sleep warning, and a week walk-through for the user. */
class V6SleepTest {
    private val v = V5

    private fun studyDays() = v.week(0).groupBy { it.epochDay }.filterValues { d -> d.any { b -> b.portions.any { it.kind == TaskKind.READ_TEXTBOOK || it.kind == TaskKind.VIDEO || it.kind == TaskKind.PREREQ } } }

    @Test fun everyStudyDayHasTestAndAnalysis() {
        val days = studyDays()
        assertTrue("study days in week 1", days.isNotEmpty())
        var withPair = 0
        for ((day, bs) in days) {
            val tests = bs.flatMap { it.portions }.filter { it.kind.isTest || it.kind == TaskKind.TASHRIHI }
            val an = bs.flatMap { it.portions }.filter { it.kind == TaskKind.ANALYSIS }
            if (tests.isNotEmpty() && an.isNotEmpty()) {
                withPair++
                // analysis ≈ the test time or a little more
                val t = tests.sumOf { it.minutes }; val a = an.sumOf { it.minutes }
                assertTrue("${Fa.date(day)} analysis $a vs test $t", a >= t * 0.8)
                // the test comes after the day's first reading
                val firstRead = bs.filter { b -> b.portions.any { it.kind == TaskKind.READ_TEXTBOOK || it.kind == TaskKind.VIDEO || it.kind == TaskKind.PREREQ } }.minOf { it.start }
                val firstTest = bs.filter { b -> b.portions.any { it.kind.isTest || it.kind == TaskKind.TASHRIHI } }.minOf { it.start }
                assertTrue("${Fa.date(day)} test after reading", firstTest > firstRead)
            }
        }
        // a day can be too short to fit the pair after its reading; nearly all must have it
        assertTrue("days with test+analysis $withPair of ${days.size}", withPair >= days.size - 1)
    }

    @Test fun noBlockInSleepWindow() {
        val p = v.input.profile
        val limit = SleepRules.bedLimit(p)
        for (b in v.plan.blocks.filter { it.epochDay < v.start + 28 && !it.optional }) {
            assertTrue("${b.title} ${Fa.date(b.epochDay)} ends ${b.end} > $limit", b.end <= limit)
            assertTrue("${b.title} starts ${b.start} before wake ${p.wakeMinute}", b.start >= p.wakeMinute)
        }
        assertTrue("at least 7 h sleep", p.wakeMinute + 24 * 60 - SleepRules.bedtime(p) >= SleepRules.MIN_SLEEP)
    }

    @Test fun lateFromNowStaysOutOfSleep() {
        // «از الان» pressed at 01:49 (the night of the bug): nothing may be laid before waking
        val inp = v.input.copy(startDay = v.start + 1, startMinute = 109)
        val r = v.planner.plan(inp)
        r.blocks.filter { it.epochDay == v.start + 1 && !it.optional }.forEach {
            assertTrue("${it.title} at ${it.start}", it.start >= inp.profile.wakeMinute)
        }
    }

    @Test fun sleepWarningTriggers() {
        val p = v.input.profile
        val day = v.plan.blocks.filter { it.epochDay == v.start + 2 }
        assertNull(SleepRules.warning(p, day))
        val late = PlannedBlock(v.start + 2, SleepRules.bedLimit(p) - 10, SleepRules.bedLimit(p) + 20, "history", "تاریخ", emptyList(), 0, "p", 1)
        val w = SleepRules.warning(p, day + late)
        assertNotNull(w)
        assertFalse("no parentheses", w!!.contains("(") || w.contains(")"))
        assertTrue(SleepRules.intruders(p, day + late).contains(late))
    }

    @Test fun practiceMinutesScale() {
        assertEquals(10, DailyPractice.testMinutes(20))
        assertEquals(10, DailyPractice.testMinutes(60))
        assertEquals(20, DailyPractice.testMinutes(100))
        assertEquals(20, DailyPractice.testMinutes(200))
        assertEquals(10, DailyPractice.analysisMinutes(10))
        assertEquals(25, DailyPractice.analysisMinutes(20))
    }

    /** QA walk-through: no future day is empty while it has study time; prints the week for the report */
    @Test fun weekWalkThrough() {
        val sb = StringBuilder()
        for (day in v.start until v.start + 7) {
            val t = v.planner.dayTypeFor(day, v.input)
            val info = v.planner.dayInfo(day, v.input)
            val bs = v.plan.blocks.filter { it.epochDay == day && !it.optional }.sortedBy { it.start }
            if (info.budget >= 20 && info.windows.sumOf { it.minutes } >= 30) assertTrue("${Fa.date(day)} $t has time but no block", bs.isNotEmpty())
            sb.append("${Fa.dateWithWeekday(day)} $t budget=${info.budget} windows=${info.windows.joinToString { "${it.start / 60}:${"%02d".format(it.start % 60)}-${it.end / 60}:${"%02d".format(it.end % 60)}" }}\n")
            bs.forEach { b -> sb.append("  ${b.start / 60}:${"%02d".format(b.start % 60)}-${b.end / 60}:${"%02d".format(b.end % 60)} ${b.kind} ${b.title} | ${b.portions.joinToString(" + ") { it.kind.name + " " + it.minutes }}\n") }
            // no label in a plan block is cut with «…»
            bs.forEach { b -> assertFalse("«…» in ${b.title}", b.title.contains('…')); b.portions.forEach { assertFalse("«…» in ${it.detail}", it.detail.contains('…') || it.title.contains('…')) } }
        }
        java.io.File(System.getProperty("java.io.tmpdir"), "konkur_week_walk.txt").writeText(sb.toString())
        println(sb)
    }
}
