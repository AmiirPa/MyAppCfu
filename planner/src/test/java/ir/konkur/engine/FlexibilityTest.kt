package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

class FlexibilityTest {
    private val planner = Plans.planner
    private val start = Plans.start
    private val prof = TestData.profile(Level.MEDIUM)
    private val settings = PlanSettings(rampUp = false, weeklyAllocation = false, parallelGrades = false)

    @Test fun oneHourDayStillGetsAPlan() {
        val day = start + 3
        val r = planner.plan(PlanInput(prof, settings, start, overrides = mapOf(day to DayOverride(totalMinutes = 60)), horizonDays = 10))
        val bs = r.day(day)
        assertTrue(bs.isNotEmpty())
        assertTrue("total ${bs.sumOf { it.minutes }}", bs.sumOf { it.minutes } <= 60)
        val main = bs.filter { b -> b.portions.any { it.kind.isMainStudy } }
        bs.forEach { println("1h day ${Fa.clock(it.start)}-${Fa.clock(it.end)} ${it.kind} ${it.portions.map { p -> p.itemId + ":" + p.kind }}") }
        assertEquals(1, main.size)
        assertTrue(main.first().minutes >= 40)
    }

    @Test fun customWindowsAndCancelledDay() {
        val d1 = start + 2; val d2 = start + 4
        val r = planner.plan(PlanInput(prof, settings, start, horizonDays = 10, overrides = mapOf(
            d1 to DayOverride(windows = listOf(TimeRange(18 * 60, 20 * 60)), totalMinutes = 100),
            d2 to DayOverride(cancelled = true))))
        assertTrue(r.day(d1).all { it.start >= 18 * 60 && it.end <= 20 * 60 })
        assertTrue(r.day(d1).isNotEmpty())
        assertTrue(r.day(d2).isEmpty())
    }

    @Test fun lateStartReplansRestOfDayAndCompensates() {
        val base = PlanInput(prof, settings, start, horizonDays = 30)
        val r0 = planner.plan(base)
        val today = r0.day(start).sortedBy { it.start }
        val first = today.first { b -> b.portions.any { it.kind.isMainStudy } }
        // the student skipped the first block entirely and opens the app 30 minutes after it should have ended
        val now = first.end + 30
        val r1 = planner.plan(Replanner.replanInput(base, start, now, emptyList(), r0.blocks))
        val rest = r1.day(start)
        assertTrue(rest.all { it.start >= now })
        // the skipped work is still planned (today or later) and marked «جبرانی»
        val skipped = first.portions.first { it.kind.isMainStudy }.itemId
        val again = r1.blocks.flatMap { it.portions }.firstOrNull { it.itemId == skipped }
        assertNotNull(again); assertTrue(again!!.compensation)
        // today's study time does not exceed the budget left
        val budget = planner.dayInfo(start, base).budget
        assertTrue(rest.sumOf { it.minutes } <= budget)
    }

    @Test fun partialReadingContinuesAtTheRightPage() {
        val base = PlanInput(prof, settings, start, horizonDays = 20)
        val r0 = planner.plan(base)
        val blk = r0.blocks.first { b -> b.portions.any { it.kind == TaskKind.READ_TEXTBOOK && it.pages.size >= 4 } }
        val po = blk.portions.first { it.kind == TaskKind.READ_TEXTBOOK && it.pages.size >= 4 }
        val half = po.pages.size / 2
        val up = Replanner.apply(emptyMap(), emptyMap(), po, TaskStatus.PARTIAL, blk.epochDay, pagesRead = half, actualMinutes = 20)
        assertEquals(half, up.log.pagesDone)
        val r1 = planner.plan(base.copy(startDay = blk.epochDay, startMinute = blk.end, progress = up.progress, previous = r0.blocks))
        val next = r1.blocks.flatMap { it.portions }.first { it.itemId == po.itemId }
        assertEquals(po.pages[half], next.pages.first())
        assertTrue(next.compensation)
    }

    @Test fun testResultResizesAnalysis() {
        val base = PlanInput(prof, settings, start, horizonDays = 30)
        val r0 = planner.plan(base)
        val bi = r0.blocks.indexOfFirst { b -> b.portions.any { it.kind == TaskKind.TEST_TALIFI && it.itemId.startsWith("tt:") } }
        val blk = r0.blocks[bi]
        val tp = blk.portions.first { it.kind == TaskKind.TEST_TALIFI && it.itemId.startsWith("tt:") }
        val n = tp.tests!!
        // student solved the tests, analysis not done yet: 2 wrong, 1 blank -> short analysis
        val up = Replanner.apply(emptyMap(), emptyMap(), tp, TaskStatus.TESTED, blk.epochDay, testsDone = n, result = TestResult(n - 3, 2, 1))
        val r1 = planner.plan(base.copy(startDay = blk.epochDay, startMinute = blk.end, progress = up.progress, testResults = up.testResults))
        val an = r1.blocks.flatMap { it.portions }.first { it.itemId == "an:${tp.itemId}" }
        assertTrue(an.resized)
        val pace = TestData.sample.standards.pacingMinutes(tp.subjectId)
        assertEquals(maxOf(10.0, 3 * 3.0 * pace + (n - 3) * 0.4), an.minutes.toDouble(), 2.0)
        // a bad result makes it longer
        val bad = Replanner.apply(emptyMap(), emptyMap(), tp, TaskStatus.TESTED, blk.epochDay, testsDone = n, result = TestResult(1, n - 3, 2))
        val r2 = planner.plan(base.copy(startDay = blk.epochDay, startMinute = blk.end, progress = bad.progress, testResults = bad.testResults))
        val an2 = r2.blocks.flatMap { it.portions }.filter { it.itemId == "an:${tp.itemId}" }.sumOf { it.minutes }
        assertTrue(an2 > an.minutes)
    }

    @Test fun statusesFeedProgress() {
        val po = Portion("rd:x:1", TaskKind.READ_TEXTBOOK, "history", "t", "d", 40, 0.5, pages = listOf(1, 2, 3, 4))
        assertEquals(0.5, Replanner.apply(emptyMap(), emptyMap(), po, TaskStatus.DONE, 1).progress["rd:x:1"]!!.done, 1e-9)
        assertEquals(0.25, Replanner.apply(emptyMap(), emptyMap(), po, TaskStatus.PARTIAL, 1, percent = 50).progress["rd:x:1"]!!.done, 1e-9)
        assertNull(Replanner.apply(emptyMap(), emptyMap(), po, TaskStatus.NOT_DONE, 1).progress["rd:x:1"])
        val t = Portion("tt:x:1", TaskKind.TEST_TALIFI, "history", "t", "d", 20, 1.0, tests = 10)
        val u = Replanner.apply(emptyMap(), emptyMap(), t, TaskStatus.TESTED, 5, testsDone = 10, result = TestResult(7, 2, 1))
        assertEquals(1.0, u.progress["tt:x:1"]!!.done, 1e-9); assertEquals(5L, u.progress["tt:x:1"]!!.completedDay)
        assertEquals(TestResult(7, 2, 1), u.testResults["tt:x:1"])
        assertNull(Replanner.apply(emptyMap(), emptyMap(), t, TaskStatus.NOT_TESTED, 5).progress["tt:x:1"])
        // the review cycle starts from the real completion day
        val r0 = planner.plan(PlanInput(prof, settings, start, horizonDays = 20))
        val read = r0.blocks.flatMap { it.portions }.first { it.kind == TaskKind.READ_TEXTBOOK && it.fraction > 0.99 }
        val done = Replanner.apply(emptyMap(), emptyMap(), read, TaskStatus.DONE, start).progress
        val r1 = planner.plan(PlanInput(prof, settings, start + 1, progress = done, horizonDays = 10))
        val rv = r1.blocks.flatMap { it.portions }.first { it.itemId == "rv:${read.itemId}:1" }
        assertEquals(start + 1, rv.dueDay)
        assertEquals(start + 1, r1.blocks.first { b -> b.portions.any { it === rv } }.epochDay)
    }

    @Test fun holidaysAreOffDays() {
        val student = TestData.sampleUser(Preset.STUDENT)
        val hol = TestData.sample.holidays.keys.filter { it > start + 1 }.minOf { it }
        val info = planner.dayInfo(hol, PlanInput(student, settings, start))
        assertTrue(info.off)
        assertTrue(info.budget >= student.holidayStudyMinutes * 0.8)
        assertNotNull(info.holiday)
    }
}
