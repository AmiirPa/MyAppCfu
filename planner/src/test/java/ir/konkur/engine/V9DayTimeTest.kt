package ir.konkur.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** v9 rows 42–45, 53, 55 (engine APIs for the app) */
class V9DayTimeTest {
    private val m = 60_000L

    /** row 43: 2-hour block marked from the start notification 2′ after its start → suspicious, not counted */
    @Test fun row43_reportCheck() {
        val start = 1_000_000_000L
        val sus = ReportCheck.evaluate(120, start, start + 2 * m, notifPostMs = start)
        assertTrue(sus is ReportCheck.Verdict.Suspicious); assertEquals(0.0, sus.credit, 0.0)
        assertTrue((sus as ReportCheck.Verdict.Suspicious).question.contains("چند دقیقه"))
        // ≥ 70 % elapsed → full
        assertTrue(ReportCheck.evaluate(120, start, start + 84 * m) is ReportCheck.Verdict.Full)
        // 50 % → partial 60′, credit 0.5
        val p = ReportCheck.evaluate(120, start, start + 60 * m)
        assertTrue(p is ReportCheck.Verdict.Partial); assertEquals(60, (p as ReportCheck.Verdict.Partial).minutes); assertEquals(0.5, p.credit, 1e-9)
        // the focus timer wins over the wall clock
        assertTrue(ReportCheck.evaluate(120, start, start + 110 * m, focusElapsedMinutes = 20) is ReportCheck.Verdict.Suspicious)
        assertTrue(ReportCheck.evaluate(60, start, start + 5 * m, focusElapsedMinutes = 50) is ReportCheck.Verdict.Full)
        // an earlier start notification counts (student started early)
        assertTrue(ReportCheck.evaluate(60, start, start + 30 * m, notifPostMs = start - 20 * m) is ReportCheck.Verdict.Full)
        // marked before the block started → suspicious
        assertTrue(ReportCheck.evaluate(45, start, start - 10 * m) is ReportCheck.Verdict.Suspicious)
        // the sheet's answer: never more than elapsed
        assertEquals(0.25, ReportCheck.answer(120, 30, 90).credit, 1e-9)
        assertTrue(ReportCheck.answer(120, 100, 90) is ReportCheck.Verdict.Full)
        // day pattern
        val day = ReportCheck.dayPattern(listOf(sus, sus, p, ReportCheck.evaluate(120, start, start + 120 * m)))
        assertEquals(2, day.suspicious); assertEquals(1, day.partial); assertEquals(1, day.full)
        assertTrue(day.line!!.startsWith("ثبت مشکوک امروز: ۲ جلسه"))
        assertEquals(null, ReportCheck.dayPattern(listOf(p)).line)
    }

    /** row 44: until bedtime minus fixed commitments (dinner) */
    @Test fun row44_remainingToday() {
        val r = DayTime.remainingToday(18 * 60, 23 * 60, null)
        assertEquals(300, r.untilBed); assertEquals(300, r.freeMinutes)
        val routine = DayRoutine(0, DayType.HOME, listOf(RoutineItem(20 * 60, 21 * 60, "dinner", "شام"), RoutineItem(19 * 60, 22 * 60, "study", "مطالعه"),
            RoutineItem(23 * 60, 6 * 60, "sleep", "خواب")), emptyList(), emptyList(), 20, 60, 120, null)
        val r2 = DayTime.remainingToday(18 * 60, 23 * 60, routine)
        assertEquals(60, r2.fixedMinutes); assertEquals(240, r2.freeMinutes)
        assertTrue(r2.line.contains("۴ ساعت"))
        // bed after midnight
        assertEquals(150, DayTime.remainingToday(23 * 60, 90, null).untilBed)
        assertEquals(0, DayTime.remainingToday(23 * 60 + 30, 23 * 60, null).untilBed)
        // with the planner: the real routine of a plan day
        val (r0, inp) = V9Hours.plan(240)
        val d = r0.blocks.first { !it.optional }.epochDay
        val rr = DayTime.remainingToday(V5.planner, inp, d, 16 * 60)
        assertTrue(rr.freeMinutes in 0..rr.untilBed)
    }

    /** row 42: ending / overrun / day line */
    @Test fun row42_timeWarnings() {
        fun b(s: Int, e: Int, id: String) = PlannedBlock(0, s, e, "history", "تاریخ", emptyList(), 10, "p", 1, id = id, shortTitle = "تاریخ دهم · درس ۱")
        val bs = listOf(b(16 * 60, 17 * 60, "a"), b(17 * 60 + 10, 18 * 60, "b"), b(18 * 60 + 10, 19 * 60, "c"))
        val w = DayTime.timeWarnings(bs, setOf(), 17 * 60 + 56, 19 * 60)
        assertTrue(w.any { it.kind == DayTime.WarnKind.ENDING && it.blockId == "b" && it.text.startsWith("۴ دقیقه") })
        assertTrue(w.any { it.kind == DayTime.WarnKind.OVERRUN && it.blockId == "a" })
        val day = w.single { it.kind == DayTime.WarnKind.DAY }
        // left: 4′ of b + 50′ of c = 54′ > 64′? no: time left to bed 64′
        assertTrue(day.text.contains("۵۴ دقیقه"))
        val tight = DayTime.timeWarnings(bs, setOf("a"), 17 * 60 + 56, 18 * 60 + 30)
        assertTrue(tight.none { it.kind == DayTime.WarnKind.OVERRUN }); assertTrue(tight.single { it.kind == DayTime.WarnKind.DAY }.text.contains("ولی"))
    }

    /** row 45: «از الان شروع کردم» re-plans from exactly now until bed; done blocks stay; pushed work is reported */
    @Test fun row45_replanFrom() {
        val (r0, inp) = V9Hours.plan(360)
        val day = r0.blocks.filter { !it.optional }.groupBy { it.epochDay }.entries.first { (_, l) -> l.size >= 4 && l.minOf { it.start } < 17 * 60 }.key
        val today = r0.day(day).filter { !it.optional }.sortedBy { it.start }
        val done = setOf(today.first().id)
        val now = today[1].start + 47
        val bed = 22 * 60
        val rp = DayTime.replanFrom(V5.planner, inp.copy(startDay = day), r0, emptyList(), day, now, done, bed)
        println("ROW45 day ${Fa.date(day)} now ${Fa.clock(now)} before ${rp.plannedBefore} after ${rp.plannedAfter} short ${rp.shortfallMinutes} ${rp.lines}")
        assertTrue("done block kept", rp.blocks.any { it.id == today.first().id && it.start == today.first().start })
        val fresh = rp.blocks.filter { it.id !in done && !it.optional }
        assertTrue("nothing before now", fresh.all { it.start >= now })
        assertTrue("nothing after bed", fresh.all { it.end <= bed })
        assertTrue(fresh.isNotEmpty())
        assertTrue(rp.lines.first().startsWith("از ساعت"))
        if (rp.shortfallMinutes > 0) assertTrue(rp.lines.any { it.contains("جا نشد") })
        assertTrue(rp.lines.all { V9LatinTest.bad(it).isEmpty() })
    }
}

/** v9 row 53 / 53b: in-class study on school days — light book work only, counts toward the passes */
class V9InClassTest {
    private fun withClass(prof: UserProfile, minutes: Int) = prof.copy(inClassMinutes = (0..6).associateWith { InClassSlot(minutes, 10 * 60, 12 * 60) })

    @Test fun inClassLightWorkOnly() {
        val base = PlanInput(V5.prof, PlanSettings(dailyMinutes = List(7) { 240 }), V5.start)
        val r0 = V9Hours.plan(240).first
        val inp = base.copy(profile = withClass(V5.prof, 60))
        val r = V5.planner.plan(inp)
        val schoolDays = (inp.startDay until r.konkurDay).filter { V5.planner.inClassWindows(it, inp).isNotEmpty() }
        val cls = r.blocks.filter { it.note == IN_CLASS_NOTE }
        println("INCLASS school days ${schoolDays.size}, in-class blocks ${cls.size} ${cls.sumOf { it.minutes }}′, kinds ${cls.flatMap { it.portions }.groupingBy { it.kind }.eachCount()}")
        assertTrue(schoolDays.isNotEmpty() && cls.isNotEmpty())
        for (b in cls) {
            val ws = V5.planner.inClassWindows(b.epochDay, inp)
            assertTrue("inside the in-class window ${b.start}-${b.end} $ws", ws.any { b.start >= it.start && b.end <= it.end })
            assertTrue("light book work only: ${b.portions.map { it.kind }}", b.portions.all { it.kind == TaskKind.READ_TEXTBOOK || it.kind == TaskKind.REVIEW || (it.kind == TaskKind.TEST_TALIFI && it.itemId.startsWith("tt:")) })
        }
        for ((d, l) in cls.groupBy { it.epochDay }) assertTrue("≤ 60′ a day", l.sumOf { it.minutes } <= 60)
        // timetable (53b) beats the fallback minutes: exact canStudy periods
        val tt = inp.copy(profile = V5.prof.copy(schoolTimetable = (0..6).associateWith { listOf(SchoolPeriod(8 * 60, 9 * 60 + 30, "ریاضی پایه", false), SchoolPeriod(9 * 60 + 45, 10 * 60 + 30, "زنگ آزاد", true)) },
            inClassMinutes = (0..6).associateWith { InClassSlot(120, 10 * 60, 12 * 60) }))
        val d0 = schoolDays.first()
        assertEquals(listOf(TimeRange(9 * 60 + 45, 10 * 60 + 30)), V5.planner.inClassWindows(d0, tt))
        // more in-class time → never less pass-1 reading
        val s0 = PassBudget.passShare(r0, 1, r0.konkurDay); val s1 = PassBudget.passShare(r, 1, r.konkurDay)
        println("INCLASS pass-1 share 240′: $s0 → +60′ in class: $s1; breakdown in-class ${r.breakdown?.inClassMinutes}")
        assertTrue(s1 >= s0 - 0.005)
        assertTrue((r.breakdown?.inClassMinutes ?: 0) > 0)
        // no window on a non-school day
        val home = (inp.startDay until inp.startDay + 14).firstOrNull { !V5.planner.routine(it, inp).type.isSchool }
        if (home != null) assertTrue(V5.planner.inClassWindows(home, inp).isEmpty())
    }
}

/**
 * v9 engine4 (main 2026-12-03 21:09, the user: «free school periods — زنگ ورزش، هنر and the like — must count as study time» and
 * may take pass-1 reading of light subjects, not only light work): the same timetable with two free periods (named ورزش / هنر,
 * not marked) vs the same two periods as lessons — the school day with the free periods gets more pass-1 reading.
 */
class V9FreePeriodTest {
    private val READ = setOf(TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER, TaskKind.VIDEO, TaskKind.PREREQ)
    private fun tt(a: String, b: String) = V5.prof.copy(schoolTimetable = (0..6).associateWith {
        listOf(SchoolPeriod(8 * 60, 8 * 60 + 45, a, false), SchoolPeriod(9 * 60 + 45, 10 * 60 + 30, b, false)) })
    private fun pass1(r: PlanResult, d: Long) = r.blocks.filter { it.epochDay == d && !it.optional }.flatMap { it.portions }
        .filter { it.pass <= 1 && it.kind in READ && !it.itemId.startsWith("ft:") && !it.itemId.startsWith("dp:") }.sumOf { it.minutes }

    @Test fun freePeriodsAddPass1Reading() {
        val base = PlanInput(V5.prof, PlanSettings(dailyMinutes = List(7) { 240 }), V5.start)
        val free = base.copy(profile = tt("زنگ ورزش", "هنر")); val busy = base.copy(profile = tt("ریاضی", "عربی"))
        val schoolDays = (base.startDay until base.startDay + 60).filter { V5.planner.inClassWindows(it, free).isNotEmpty() }
        assertTrue("free periods give in-class windows", schoolDays.isNotEmpty())
        assertTrue("lesson periods give none", schoolDays.all { V5.planner.inClassWindows(it, busy).isEmpty() })
        assertEquals(90, V5.planner.inClassWindows(schoolDays.first(), free).sumOf { it.minutes })
        val rf = V5.planner.plan(free); val rb = V5.planner.plan(busy)
        // the first school day after the ramp's first week (the day both plans still have pass-1 reading to place)
        val d = schoolDays.first { it >= base.startDay + 7 }
        val (pf, pb) = pass1(rf, d) to pass1(rb, d)
        val inClass = rf.blocks.filter { it.epochDay == d && it.note == IN_CLASS_NOTE }
        println("FREEPERIOD ${Fa.date(d)} pass-1 reading with 2 free periods $pf′ (in class ${inClass.sumOf { it.minutes }}′ ${inClass.flatMap { it.portions }.map { it.kind }}) vs without $pb′; " +
            "school days ${schoolDays.size}: ${schoolDays.sumOf { pass1(rf, it) }}′ vs ${schoolDays.sumOf { pass1(rb, it) }}′")
        assertTrue("a day with 2 free periods: $pf′ > $pb′ pass-1 reading", pf > pb)
        assertTrue("in-class pass-1 reading on that day", inClass.any { b -> b.portions.any { it.kind == TaskKind.READ_TEXTBOOK && it.pass <= 1 } })
        assertTrue(schoolDays.sumOf { pass1(rf, it) } > schoolDays.sumOf { pass1(rb, it) })
        assertTrue(PassBudget.passShare(rf, 1, rf.konkurDay) >= PassBudget.passShare(rb, 1, rb.konkurDay) - 0.005)
    }
}

/** v9 row 55: one engine function with the whole calculation; its numbers are the planner's */
class V9BreakdownTest {
    @Test fun breakdownMatchesPlan() {
        val (r, inp) = V9Hours.plan(360)
        val b = V5.planner.breakdown(inp)
        println("BREAKDOWN home ${b.homeMinutes} class ${b.inClassMinutes} cap ${b.passCapacity} reserve ${b.reviewReserve} passNeed ${b.passNeed} nahaei ${b.nahaeiNeed} reviews ${b.reviewNeed} fit ${b.passesFit}/${b.passesFitByFinals} perDay ${b.perDayForPasses}")
        b.lines.forEach { println("BREAKDOWN $it") }
        assertEquals(r.stats.passesFit, b.passesFit)
        assertEquals(r.stats.perDayForPasses, b.perDayForPasses)
        assertEquals((inp.startDay until r.konkurDay).count(), b.days.size)
        assertEquals(b.days.sumOf { it.homeMinutes }, b.homeMinutes)
        assertEquals(b.homeMinutes, b.weeks.sumOf { it.homeMinutes })
        assertTrue(b.pass1.isNotEmpty() && b.pass1.all { it.total >= 0 })
        val math = b.pass1.first { it.subjectId == "math" }
        assertTrue("pages × min/page = reading", kotlin.math.abs(math.pages * math.minPerPage - math.readingMinutes) <= 1.0)
        assertTrue(b.passNeed.size == 5 && b.passNeed[0] > b.passNeed[1])
        assertTrue(b.reservedLaterPasses == b.passNeed.drop(1).take(b.goal - 1).sum())
        assertTrue(b.lines.size == 4 && b.lines.all { V9LatinTest.bad(it).isEmpty() })
        // more hours → never fewer passes that fit
        val b6 = V5.planner.breakdown(V9Hours.plan(600).second)
        assertTrue(b6.passCapacity >= b.passCapacity && b6.passesFit >= b.passesFit)
    }
}
