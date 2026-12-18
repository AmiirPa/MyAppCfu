package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

/** v3 behaviour: tone, consolidation, تکلیف شب, daily تشریحی, day modes, rescue, سرباز معلم week, texts. */
object V3 {
    val d get() = TestData.sample
    val planner get() = Plans.planner
    val start = Plans.start
    val prof by lazy { UserProfile.sarbazDefaults(TestData.sampleUser(Preset.SOLDIER_TEACHER)) }
    val input by lazy { PlanInput(prof, PlanSettings(rampUp = false, weeklyAllocation = false, parallelGrades = false), start) }
    val plan by lazy { planner.plan(input) }
    val main4 by lazy { (0 until 120).map { start + it }.filter { day -> plan.day(day).isNotEmpty() } }
    fun allText(r: PlanResult): List<String> = r.blocks.flatMap { b -> listOf(b.title, b.shortTitle, b.shortDetail, b.fullDetail, b.note ?: "") +
        b.portions.flatMap { listOf(it.title, it.detail, it.shortTitle, it.shortDetail) } } + r.warnings + r.messages + r.tips
    val TEACHERS = listOf("استاد", "آقای", "خانم", "دبیر ", "کنکوری‌ها", "آلاء", "گاج", "قلم‌چی", "ماز", "خیلی سبز", "تخته‌سیاه", "رهپویان")
}

class V3Test {
    private val v = V3

    @Test fun noDiscouragingStrings() {
        val banned = v.d.v4.bannedPhrases
        // v9 checklist 6: the honest shortfall lines (pass-1 share, lessons that do not fit, hours/day needed) are never softened or hidden
        for (s in (v.allText(v.plan) + v.allText(Plans.medium)).filterNot { V9Honest.isHonest(it) }) assertNull("discouraging: $s", Tone.bannedIn(s, banned))
        val l = DayPlanner(v.planner, v.d).rescue(v.input, v.plan, emptyList(), v.start + 1, 18 * 60, 90)
        l.messages.forEach { assertNull(it, Tone.bannedIn(it, banned)) }
    }

    @Test fun noTeacherOrCourseNames() {
        for (s in v.allText(v.plan)) for (t in V3.TEACHERS) assertFalse("teacher/course name «$t» in: $s", Regex("(^|[^\\p{L}])" + Regex.escape(t)).containsMatchIn(s))
    }

    @Test fun shortTitlesFit() {
        for (b in v.plan.blocks.take(3000)) {
            // v7: the one-line rule is width-based (V7Titles budget; V7Test measures with the real font at 360dp)
            assertTrue("block shortTitle: ${b.shortTitle}", b.shortTitle.isNotBlank() && V7Titles.em(b.shortTitle) <= V7Titles.BUDGET_EM)
            assertTrue("block shortDetail: ${b.shortDetail}", b.shortDetail.length <= Presenter.DETAIL_MAX)
            assertFalse(b.shortTitle.contains('(') || b.shortDetail.contains('('))
            for (p in b.portions) assertTrue("portion shortTitle: ${p.shortTitle}", p.shortTitle.length <= Presenter.TITLE_MAX)
            val n = Presenter.notice(b)
            assertFalse(n.title.contains('(') || n.body.contains('(') || n.body.contains('\n'))
        }
    }

    @Test fun consolidationSessionsExist() {
        val ps = v.plan.blocks.filter { it.epochDay < v.start + 60 }.flatMap { it.portions }
        assertTrue("review_prev steps", ps.count { it.session == "review_prev" } >= 5)
        assertTrue("tests_prev steps", ps.count { it.session == "tests_prev" } >= 3)
    }

    @Test fun nightlyHomework() {
        val days = v.main4.filter { it < v.start + 60 }
        val withHw = days.count { day -> v.plan.day(day).any { it.kind == TaskKind.HOMEWORK } }
        println("homework days $withHw / ${days.size}")
        days.filter { day -> v.plan.day(day).none { it.kind == TaskKind.HOMEWORK } }.take(6).forEach { day -> println("no hw ${Fa.date(day)} ${v.planner.dayTypeFor(day, v.input)} " + v.plan.day(day).joinToString { "${Fa.clock(it.start)}-${Fa.clock(it.end)}:${it.kind}" }) }
        assertTrue("homework on most study days: $withHw/${days.size}", withHw >= days.size * 0.5)
        for (day in days) { val bs = v.plan.day(day).filter { !it.optional }; val hw = bs.indexOfFirst { it.kind == TaskKind.HOMEWORK }
            if (hw >= 0) assertTrue("homework is the last block ${Fa.date(day)}", bs.drop(hw + 1).none { it.kind != TaskKind.HOMEWORK && it.kind != TaskKind.DRILL && !it.kind.isReview }) }
    }

    @Test fun dailyTashrihi() {
        val days = v.main4.filter { it < v.start + 60 }
        val n = days.count { day -> v.plan.day(day).any { b -> b.portions.any { it.kind == TaskKind.TASHRIHI } } }
        println("tashrihi days $n / ${days.size}")
        assertTrue("تشریحی most days: $n/${days.size}", n >= days.size * 0.7)
    }

    @Test fun startFromNowAndAtTime() {
        val dp = DayPlanner(v.planner, v.d)
        val day = v.start + 3
        val now = 17 * 60 + 7
        val l = dp.layout(v.input, v.plan, emptyList(), DayRequest(day, DayStart.FROM_NOW, now))
        assertTrue(l.blocks.isNotEmpty())
        assertTrue("first block at now ${Fa.clock(l.startMinute)}", l.blocks.filter { it.id !in emptySet<String>() }.all { it.start >= now })
        // MyAppCfu 2026-12-11: sessions start on the 5-minute grid ([TimeGrid]) — 17:07 → 17:10, never before «now»
        assertTrue("first block on the grid after now", l.blocks.minOf { it.start } in now..TimeGrid.up(now))
        val at = 22 * 60 + 40
        val l2 = dp.layout(v.input, v.plan, emptyList(), DayRequest(day, DayStart.AT_TIME, now, startAt = at, endAt = 23 * 60 + 50))
        // v13.1 (the user 2026-12-06: «نه، همین الان بچین» — nothing forced except study): a window the student CHOSE by hand
        // (here 22:40–23:50) is kept even past bedtime; it stays inside the chosen window (was: v6 clipped it at bedtime)
        assertTrue(l2.blocks.all { it.start >= at && it.end <= 23 * 60 + 50 })
        val l3 = dp.layout(v.input, v.plan, emptyList(), DayRequest(day, DayStart.FROM_DAY_START, now))
        assertTrue(l3.blocks.minOf { it.start } < now)
    }

    @Test fun rescueTheDay() {
        val dp = DayPlanner(v.planner, v.d)
        val day = v.start + 3
        val l = dp.rescue(v.input, v.plan, emptyList(), day, 16 * 60, 60)
        assertTrue(l.blocks.all { it.start >= 17 * 60 })
        assertTrue("rescue keeps ≥ floor", l.plannedMinutes >= v.d.v4.minimumViableDay)
        assertTrue(l.messages.isNotEmpty() && l.messages.all { !it.contains('(') })
        // nothing lost: pushed work comes back on later days
        val next = v.planner.plan(l.nextInput)
        assertTrue(next.blocks.isNotEmpty())
    }

    @Test fun sarbazWeeklyCycle() {
        // find a normal week (no holiday) starting Saturday
        var sat = v.start; while (Routines.weekIndex(sat) != 1) sat++
        while ((0..6).any { v.planner.isHoliday(sat + it) != null }) sat += 7
        val types = (0..6).map { v.planner.dayTypeFor(sat + it, v.input) }
        assertEquals(listOf(DayType.TRAVEL_TO_SCHOOL, DayType.SCHOOL, DayType.SCHOOL, DayType.SCHOOL, DayType.SCHOOL_THEN_HOME, DayType.HOME, DayType.HOME_REVIEW), types)
        val wed = sat + 4
        for (b in v.plan.day(wed).filter { !it.optional }) assertTrue("Wednesday study after noon ${Fa.clock(b.start)}", b.start >= 12 * 60)
        val wedR = v.planner.routine(wed, v.input)
        assertTrue(wedR.items.any { it.kind == "teaching" && it.end == 12 * 60 })
        val satR = v.planner.routine(sat, v.input)
        assertTrue("Saturday ride wait = dead time", satR.deadWindows.isNotEmpty())
        assertTrue(v.plan.day(sat).any { it.optional && it.kind == TaskKind.MICRO && it.start < 7 * 60 })
        for (d in listOf(sat + 1, sat + 2, sat + 3)) for (b in v.plan.day(d).filter { !it.optional }) assertTrue("school day study after duty", b.start >= 14 * 60)
        val thu = v.plan.day(sat + 5).filter { !it.optional }.sumOf { it.minutes }
        val fri = v.plan.day(sat + 6).filter { !it.optional }.sumOf { it.minutes }
        val sch = v.plan.day(sat + 2).filter { !it.optional }.sumOf { it.minutes }
        println("sat=${v.plan.day(sat).filter{!it.optional}.sumOf{it.minutes}} sch=$sch thu=$thu fri=$fri")
        assertTrue("Thursday full day: $thu", thu >= 360 && thu > sch)
        assertTrue("Friday full day: $fri", fri >= 300 && fri > sch)
        assertTrue(v.plan.day(sat + 6).any { it.kind == TaskKind.WEEKLY_REVIEW })
    }

    @Test fun holidayTenHours() {
        val hol = (v.start until v.start + 200).firstOrNull { v.planner.isHoliday(it) != null && Routines.weekIndex(it) in 1..5 &&
            v.planner.dayTypeFor(it, v.input) == DayType.HOLIDAY_FULL }
        assertNotNull("a weekday holiday in the plan", hol)
        val r = v.planner.routine(hol!!, v.input)
        assertTrue("holiday target ≥ 600: ${r.target}", r.target >= 600)
        val m = v.plan.day(hol).filter { !it.optional }.sumOf { it.minutes }
        println("holiday ${Fa.date(hol)} planned $m")
        assertTrue("holiday planned ≥ 9 h: $m", m >= 540)
    }

    @Test fun tomorrowSummary() {
        val s = DaySummary.tomorrow(v.planner, v.plan, v.input, v.start, v.d)
        val lines = s.split('\n')
        assertTrue(lines.size in 1..2)
        lines.forEach { assertTrue(it, it.length <= 46 && !it.contains('(')) }
        assertTrue(s.startsWith("فردا"))
    }

    @Test fun checkIns() {
        var sun = v.start; while (Routines.weekIndex(sun) != 2 || v.planner.isHoliday(sun) != null) sun++
        val qs = CheckIn.questionsFor(v.planner, sun, v.input)
        assertTrue(qs.any { it.id == "school" } && qs.any { it.id == "hours" })
        val ovs = CheckIn.apply(v.planner, sun, v.input, mapOf("school" to 1))
        val in2 = v.input.copy(overrides = ovs)
        assertTrue(v.planner.dayTypeFor(sun, in2).isHome)
        val more = v.planner.dayInfo(sun, in2).budget
        val less = v.planner.dayInfo(sun, v.input).budget
        assertTrue("no school → more time $more > $less", more > less)
        val floor = CheckIn.apply(v.planner, sun, v.input, mapOf("hours" to 0))
        assertTrue(v.planner.dayInfo(sun, v.input.copy(overrides = floor)).budget < less)
    }

    @Test fun flexibleAndManual() {
        val dp = DayPlanner(v.planner, v.d)
        val day = v.start + 3
        val today = v.plan.day(day).filter { !it.optional }
        val f = dp.layout(v.input, v.plan, emptyList(), DayRequest(day, DayStart.AT_TIME, 0, startAt = today.first().start + 60, mode = LayoutMode.FLEXIBLE))
        assertNull(f.result)
        assertTrue(f.blocks.all { it.start >= today.first().start + 60 })
        assertEquals("nothing lost", today.size, f.blocks.size + f.pushed.size)
        f.blocks.sortedBy { it.start }.zipWithNext().forEach { (a, b) -> assertTrue(a.end <= b.start) }
        val items = today.reversed().take(2).map { ManualItem(blockId = it.id, minutes = 50) } + ManualItem(subjectId = "economy", minutes = 30)
        val m = dp.layout(v.input, v.plan, emptyList(), DayRequest(day, DayStart.AT_TIME, 0, startAt = 16 * 60, mode = LayoutMode.MANUAL, manual = items))
        assertEquals(3, m.blocks.size)
        assertEquals(16 * 60, m.blocks.first().start)
        assertEquals(50, m.blocks.first().minutes)
        assertEquals(today.last().subjectId, m.blocks.first().subjectId)
        assertEquals(today.size - 2, m.pushed.size)
    }
}
