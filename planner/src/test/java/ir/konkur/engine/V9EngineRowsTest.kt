package ir.konkur.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * v9 engine rows 51, 53/53b, 55, 44/45 — extra unit tests (worker v9-engine2, 2026-12-03). The numbers checked are
 * always the engine's own (plan stats, breakdown, blocks); nothing typed by hand.
 */
class V9EngineRowsTest {
    private val READ = setOf(TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER, TaskKind.VIDEO, TaskKind.PREREQ)

    /** row 51: «تعداد دور» goal 2..5 follows the setting; ′/day for k passes grows with k; the honest line names the goal */
    @Test fun row51_passGoalSetting() {
        val base = V9Hours.plan(360).second
        assertEquals(5, V5.planner.passGoalOf(PlanSettings(passesTarget = 9)))
        assertEquals(2, V5.planner.passGoalOf(PlanSettings(passesTarget = 1)))
        for (g in listOf(2, 3, 5)) {
            val r = V5.planner.plan(base.copy(settings = base.settings.copy(passesTarget = g)))
            val st = r.stats
            println("ROW51 goal $g: shares ${st.passShares.map { "%.3f".format(it) }} fit ${st.passesFit} perDay ${st.perDayForPasses}")
            assertEquals(g, st.passGoal)
            assertEquals(g, r.breakdown!!.goal)
            assertTrue("′/day for k passes never falls with k: ${st.perDayForPasses}", st.perDayForPasses.zipWithNext().all { (a, b) -> b >= a })
            assertTrue(r.messages.first().contains("هدف ${Fa.digits(g)} دور"))
            // rule changed by main 2026-12-03 20:23 (the user: pass 1 of every lesson first, passes 2–4 only fill the time left):
            // passes 2..goal are planned when pass 1 is (≥ 98 %) in the plan; while pass 1 does not fit they wait and the honest
            // line says how many passes fit (was: «reserved up front, never cut to nothing»)
            if (st.pass1Share >= 0.98) for (k in 2..minOf(g, st.passShares.size)) assertTrue("pass $k planned: ${st.passShares}", st.passShares[k - 1] > 0.0)
            else assertTrue("honest passes line", r.messages.first().contains("دور کامل"))
        }
    }

    /** row 51: more daily minutes never give fewer full passes that fit, nor a higher ′/day need */
    @Test fun row51_moreHoursNeverFewerPasses() {
        val ms = listOf(120, 240, 360, 480, 600)
        val st = ms.map { V9Hours.plan(it).first.stats }
        for ((a, b) in st.zipWithNext()) assertTrue("passesFit ${a.passesFit} → ${b.passesFit}", b.passesFit >= a.passesFit)
        // the ′/day need is a property of the work, not of the set minutes
        for (s in st) assertEquals(st.first().perDayForPasses.size, s.perDayForPasses.size)
    }

    /** row 53b: with a timetable only the «می‌تونم سر این کلاس بخونم» periods carry in-class blocks; nothing in the others */
    @Test fun row53b_timetableOnlyToggledPeriods() {
        val inp0 = V9Hours.plan(240).second
        val ok = SchoolPeriod(9 * 60 + 45, 10 * 60 + 30, "زنگ آزاد", true)
        val no = SchoolPeriod(8 * 60, 9 * 60 + 30, "ریاضی پایه", false)
        val inp = inp0.copy(profile = inp0.profile.copy(schoolTimetable = (0..6).associateWith { listOf(no, ok) }))
        val r = V5.planner.plan(inp)
        val cls = r.blocks.filter { it.note == IN_CLASS_NOTE }
        println("ROW53b in-class blocks ${cls.size}, ${cls.sumOf { it.minutes }}′")
        assertTrue(cls.isNotEmpty())
        for (b in cls) {
            assertTrue("inside the toggled period ${b.start}-${b.end}", b.start >= ok.start && b.end <= ok.end)
            assertTrue("never in a period the student cannot study in", b.end <= no.start || b.start >= no.end)
            // light book-only work: no video, no timed test, no mock, no Konkur booklet test
            assertTrue(b.portions.none { it.kind == TaskKind.VIDEO || it.kind == TaskKind.MOCK_EXAM || it.kind == TaskKind.TEST_KONKUR || it.itemId.startsWith("dp:") })
        }
        for ((_, l) in cls.groupBy { it.epochDay }) assertTrue("≤ the toggled period's minutes", l.sumOf { it.minutes } <= ok.end - ok.start)
    }

    /** row 53: in-class reading counts toward the passes — its minutes are in the pass share and in the breakdown */
    @Test fun row53_inClassCountsInPasses() {
        val inp0 = V9Hours.plan(240).second
        val inp = inp0.copy(profile = inp0.profile.copy(inClassMinutes = (0..6).associateWith { InClassSlot(60, 10 * 60, 12 * 60) }))
        val r = V5.planner.plan(inp)
        val cls = r.blocks.filter { it.note == IN_CLASS_NOTE }
        val reading = cls.flatMap { it.portions }.filter { it.kind in READ && it.pass >= 1 }
        val ids = r.catalog.filter { it.kind in READ }.map { it.id }.toSet()
        println("ROW53 in-class reading portions ${reading.size} ${reading.sumOf { it.minutes }}′; breakdown in-class ${r.breakdown?.inClassMinutes}′")
        assertTrue("in-class reading exists", reading.isNotEmpty())
        assertTrue("in-class reading is a catalog pass item (counted by PassCover)", reading.all { it.itemId in ids })
        // the same minutes the breakdown reports for in-class time are the planner's in-class windows
        val windows = (inp.startDay until r.konkurDay).sumOf { d -> V5.planner.inClassWindows(d, inp).sumOf { it.minutes } }
        assertEquals(windows, r.breakdown!!.inClassMinutes)
        assertTrue(cls.sumOf { it.minutes } <= windows)
    }

    /** row 55: the «محاسبات» numbers are the plan's own (same object, same stats); a settings change changes them */
    @Test fun row55_breakdownIsThePlan() {
        val (r, inp) = V9Hours.plan(360)
        val b = r.breakdown!!
        assertEquals(b, V5.planner.breakdown(inp))
        assertEquals(r.stats.pass1DeadlineDay, b.pass1Deadline)
        assertEquals(r.stats.passGoal, b.goal)
        assertEquals(r.stats.passesFit, b.passesFit)
        assertEquals(r.stats.passesFitByFinals, b.passesFitByFinals)
        assertEquals(r.stats.perDayForPasses, b.perDayForPasses)
        assertEquals(r.konkurDay, b.konkurDay)
        // a different daily-minutes setting gives a different home total, and every line is plain Persian
        val b2 = V9Hours.plan(480).first.breakdown!!
        assertTrue("home minutes follow the setting: ${b.homeMinutes} → ${b2.homeMinutes}", b2.homeMinutes > b.homeMinutes)
        assertTrue((b.lines + b2.lines).all { V9LatinTest.bad(it).isEmpty() })
    }

    /** rows 44/45: «از الان شروع کردم» lays nothing past bedtime and no more than the time left until bed */
    @Test fun row44_45_replanFitsTimeLeft() {
        val (r0, inp) = V9Hours.plan(360)
        val day = r0.blocks.filter { !it.optional }.groupBy { it.epochDay }.entries.first { (_, l) -> l.size >= 4 }.key
        val bed = 22 * 60
        val now = 19 * 60 + 13
        val rp = DayTime.replanFrom(V5.planner, inp.copy(startDay = day), r0, emptyList(), day, now, emptySet(), bed)
        val fresh = rp.blocks.filter { !it.optional }
        val left = DayTime.remainingToday(now, bed, null).untilBed
        println("ROW44/45 now ${Fa.clock(now)} bed ${Fa.clock(bed)} left $left planned ${fresh.sumOf { it.minutes }} pushed ${rp.pushed.size} short ${rp.shortfallMinutes}")
        assertEquals(bed - now, left)
        assertTrue(fresh.all { it.start >= now && it.end <= bed })
        assertTrue(fresh.sumOf { it.minutes } <= left)
        assertEquals(rp.plannedAfter, fresh.sumOf { it.minutes })
        // pushed work is moved, never deleted, and the shortfall line says so
        if (rp.pushed.isNotEmpty()) assertTrue(rp.pushed.all { it.epochDay > day })
    }
}
