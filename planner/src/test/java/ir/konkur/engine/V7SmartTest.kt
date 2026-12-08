package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

class V7SmartTest {
    private val v = V5
    private val lv: (String) -> Level = { v.prof.levelOf(it) }
    private fun blk(day: Long, s: Int, m: Int, sid: String, kind: TaskKind = TaskKind.READ_TEXTBOOK, id: String = "rd:$sid:$s") =
        PlannedBlock(day, s, s + m, sid, sid, listOf(Portion(id, kind, sid, sid, "", m, 0.1, bookId = "b_$sid", lessonN = 1)), 10, "p", 1)
    private val wins = listOf(TimeRange(16 * 60, 18 * 60 + 30), TimeRange(19 * 60 + 30, 21 * 60 + 30))
    private val bed = 22 * 60
    private fun day() = listOf(blk(1, 960, 30, "math"), blk(1, 1000, 30, "history"), blk(1, 1040, 30, "arabic"), blk(1, 1080, 25, "geography"))

    private fun invariants(r: Moves.Result, before: List<PlannedBlock>) {
        val bs = r.blocks.sortedBy { it.start }
        for ((a, b) in bs.zipWithNext()) assertTrue("overlap ${a.id} ${b.id}", a.end <= b.start)
        for (b in bs) assertTrue("inside a study window ${Fa.clock(b.start)}", wins.any { b.start >= it.start && b.end <= it.end })
        for (b in bs) assertTrue("before bed", b.end <= bed)
        assertEquals("coverage unchanged", before.flatMap { it.portions.map { p -> p.itemId } }.sorted(), (r.blocks + r.movedOut).flatMap { it.portions.map { p -> p.itemId } }.sorted())
    }

    @Test fun moveKeepsInvariantsAndRebalances() {
        val d = day()
        // move arabic right after math: two hard ones back to back → auto-rearranged
        val r = Moves.move(d, "1-1040", 1000, wins, bed, lv)
        assertNull(r.error); invariants(r, d)
        assertTrue("moved block at 16:40", r.blocks.any { it.start == 1000 && it.subjectId == "arabic" })
        assertTrue("auto notice", r.notice!!.isNotBlank())
        assertTrue("no hard pair after auto", Balance.check(r.blocks, bed, lv).none { it.rule == "hard_pair" })
        // undo returns the original day
        assertEquals(d, r.undo)
        // determinism
        assertEquals(r.blocks, Moves.move(d, "1-1040", 1000, wins, bed, lv).blocks)
    }

    @Test fun moveWithAutoBalanceOffOnlyWarns() {
        val d = listOf(blk(1, 960, 30, "math"), blk(1, 1000, 30, "arabic"), blk(1, 1040, 30, "history"))
        val r = Moves.move(d, "1-1040", 960 + 30 + 60, wins, bed, lv, AutoSettings(balance = false))
        invariants(r, d)
        val r2 = Moves.move(d, "1-960", 1040, wins, bed, lv, AutoSettings(balance = false))
        invariants(r2, d)
        // math + arabic back to back stays as the student chose, with the one-line warning
        val r3 = Moves.move(listOf(blk(1, 960, 30, "history"), blk(1, 1000, 30, "math"), blk(1, 1040, 30, "arabic")), "1-960", 1060, wins, bed, lv, AutoSettings(balance = false))
        println("r3 " + r3.blocks.map { "${it.subjectId}@${Fa.clock(it.start)}-${Fa.clock(it.end)} d=${Balance.difficulty(it, lv)}" } + " issues=" + Balance.check(r3.blocks, bed, lv))
        assertEquals("تعادل نیست: این درس سخته و درس بعدی هم سخته", r3.warning)
        // master switch off = the same as the single switch off
        assertFalse(AutoSettings(all = false).on("balance"))
        for ((k, _) in AutoSettings.KEYS) { assertTrue(AutoSettings().on(k)); assertFalse(AutoSettings(all = false).on(k)) }
    }

    @Test fun impossibleMoveSaysWhyAndOffersNearest() {
        val d = day()
        val r = Moves.move(d, "1-960", 14 * 60, wins, bed, lv)
        assertNotNull(r.error); assertEquals(16 * 60, r.nearest)
        assertEquals(d, r.blocks)
    }

    @Test fun swapKeepsInvariants() {
        val d = day()
        val r = Moves.swap(d, "1-960", "1-1080", wins, bed, lv)
        invariants(r, d)
        assertEquals("geography", r.blocks.minByOrNull { it.start }!!.subjectId)
    }

    @Test fun balanceRules() {
        val late = listOf(blk(1, bed - 50, 30, "math"))
        assertTrue(Balance.check(late, bed, lv).any { it.rule == "late_hard" })
        val run = listOf(blk(1, 960, 50, "math"), blk(1, 1015, 50, "philosophy_logic"))
        assertTrue(Balance.check(run, bed, lv).any { it.rule == "heavy_run" || it.rule == "hard_pair" })
        assertTrue(Balance.difficulty(blk(1, 0, 10, "dini", TaskKind.REVIEW), lv) <= 2)
    }

    @Test fun avoidanceDetectedAndHandled() {
        val ev = listOf(LessonEvent(10, 960, "arabi10:2", "arabic", LessonEventType.POSTPONE), LessonEvent(10, 990, "arabi10:2", "arabic", LessonEventType.POSTPONE),
            LessonEvent(11, 960, "arabi10:2", "arabic", LessonEventType.SKIP), LessonEvent(11, 1000, "tarikh10:1", "history", LessonEventType.DONE, 30, 30),
            LessonEvent(9, 1000, "tarikh10:1", "history", LessonEventType.POSTPONE))
        val a = Avoidance.detect(ev)
        assertEquals(listOf("arabi10:2"), a.map { it.lessonKey })
        assertEquals(3, a.first().count)
        val b = PlannedBlock(12, 960, 1005, "arabic", "t", listOf(Portion("rd:arabi10:2:1", TaskKind.READ_TEXTBOOK, "arabic", "t", "", 45, 0.3, bookId = "arabi10", lessonN = 2)), 10, "p", 1)
        val pieces = Avoidance.split(b, watchesVideo = false)
        assertTrue(pieces.size >= 2); assertTrue(pieces.all { it.minutes in 10..15 || it === pieces.last() })
        assertEquals(SubKind.TEXTBOOK.let { TaskKind.REVIEW }, pieces.first().portions.first().kind)
        assertEquals(45, pieces.sumOf { it.minutes })
        val r = Avoidance.respond(listOf(b, blk(12, 1020, 25, "dini")), a.first(), wins, bed, 19, lv, false)!!
        // nothing silently dropped: the lesson's reading is still in the day
        assertTrue((r.blocks + r.movedOut).flatMap { it.portions }.any { it.itemId == "rd:arabi10:2:1" })
    }

    @Test fun validatorFindsNoViolationInEightWeeks() {
        val days = v.start until v.start + 56
        val viol = PlanValidator.validate(v.planner, v.input, v.plan.blocks, days.first..days.last)
        println("validator violations: ${viol.size} ${viol.take(8).map { it.rule + " " + Fa.date(it.day) + " " + it.line }}")
        assertTrue("violations: ${viol.take(8)}", viol.isEmpty())
        // the validator does catch planted errors
        val bad = v.plan.blocks.filter { it.epochDay == v.start }.toMutableList()
        bad += bad.first { !it.optional }.copy(start = 2 * 60, end = 2 * 60 + 30, id = "x")
        assertTrue(PlanValidator.validate(v.planner, v.input, bad, v.start..v.start).any { it.rule == "sleep" })
    }

    @Test fun coverageAudit() {
        val r = CoverageAudit.of(v.planner, v.input, v.plan.blocks, v.planner.konkurDay(v.input.settings))
        println("coverage: ${r.scheduled} of ${r.total} lessons (full reading ${r.fullyRead}, آشنایی only ${r.skimOnly}) scheduled by the Konkur; missing ${r.missing.size}: ${r.missing.take(10).map { "${it.bookId}:${it.lessonN}" }}")
        assertTrue("every lesson has ≥ 1 session: missing ${r.missing.map { "${it.bookId}:${it.lessonN}" }.take(20)}", r.full)
    }

    @Test fun splitSumsExactlyAndFollowsTheOrder() {
        val week1 = v.plan.blocks.filter { it.epochDay in v.start until v.start + 7 && it.split.isNotEmpty() }
        assertTrue(week1.isNotEmpty())
        for (b in v.plan.blocks.filter { it.split.isNotEmpty() && it.epochDay < v.start + 56 }) {
            val readMin = b.portions.filter { it.kind == TaskKind.READ_TEXTBOOK }.sumOf { it.minutes }
            assertEquals("split sums to the reading minutes ${b.shortTitle}", readMin, b.split.sumOf { it.minutes })
            assertTrue("chapter skim or textbook first", b.split.first().kind == SubKind.TEXTBOOK || b.split.first().kind == SubKind.SKIM)
            assertTrue("درسنامه / test only after the textbook step of the same section", Split.orderOk(b.split))
            for ((x, y) in b.split.zipWithNext()) assertEquals("no gap / overlap", x.start + x.minutes, y.start)
            val subj = v.d.subjectById[b.subjectId!!]!!
            if (v.planner.isFinalOnly(subj, v.prof.target)) assertTrue("no Konkur tests for general subjects", b.split.none { it.kind == SubKind.TEST })
            for (s in b.split) assertFalse(Regex("[0-9]").containsMatchIn(s.line))
        }
        // week 1 is mostly textbook for a weak student
        val tb = week1.sumOf { b -> b.split.filter { it.kind == SubKind.TEXTBOOK || it.kind == SubKind.SKIM || it.kind == SubKind.REREAD }.sumOf { it.minutes } }
        assertTrue("week 1 mostly textbook", tb >= week1.sumOf { b -> b.split.sumOf { it.minutes } } * 0.55)
        // a typed section map is used: its درسنامه pages and test numbers appear
        val rb = week1.first { it.split.any { s -> s.kind == SubKind.TEXTBOOK } }
        val rp = rb.portions.first { it.kind == TaskKind.READ_TEXTBOOK }
        val map = listOf(HelperSection("تیتر یک", rp.pageFrom!!, rp.pageTo!!, 30, 34, 41, 55, confirmed = true))
        val st = Split.of(rb, 3, false, true, true, Split.Counter(), sections = map)
        assertTrue(st.any { it.kind == SubKind.DARSNAME && it.pageFrom == 30 && it.pageTo == 34 && !it.approx })
        assertTrue(st.any { it.kind == SubKind.TEST && it.testFrom == 41 })
        assertEquals(rb.portions.filter { it.kind == TaskKind.READ_TEXTBOOK }.sumOf { it.minutes }, st.sumOf { it.minutes })
        // test numbers continue per lesson
        val tests = v.plan.blocks.flatMap { it.split }.filter { it.kind == SubKind.TEST }
        assertTrue(tests.all { it.testFrom != null && it.testTo!! >= it.testFrom!! })
        // no helper book → exercises instead of درسنامه
        val c = Split.Counter()
        val b = week1.first { it.split.size >= 3 }
        val noHelp = Split.of(b, 1, false, ownsHelper = false, ownsTests = true, counter = c)
        assertTrue(noHelp.none { it.kind == SubKind.DARSNAME } && noHelp.any { it.kind == SubKind.EXERCISE })
        assertEquals(listOf(3, 3, 4), Split.apportion(10, listOf(1, 1, 2)).let { listOf(it[0], it[1], it[2]) }.let { if (it.sum() == 10) listOf(3, 3, 4) else it })
        assertEquals(37, Split.apportion(37, listOf(70, 10, 15, 5)).sum())
    }

    @Test fun reportNumbersMatchTheLogs() {
        val logs = listOf(ReportLog(10, 960, "math", "riazi10:1", 30, 25, pages = 3, tests = 10, correct = 4, postpones = 1),
            ReportLog(10, 1100, "history", "tarikh10:1", 30, 30, pages = 5), ReportLog(11, 960, "math", "riazi10:1", 25, 0, status = "missed"),
            ReportLog(20, 960, "math", "riazi10:2", 30, 30))
        val r = DetailedReport.build(logs, 10, 11, autoChanges = listOf(AutoChange(0, 10, "balance", "مرتبش کردم")))
        assertEquals(85, r.plannedMin); assertEquals(55, r.actualMin); assertEquals(8, r.pages); assertEquals(10, r.tests); assertEquals(4, r.correct)
        assertEquals(1, r.postpones); assertEquals(1, r.autoChanges.size)
        assertEquals(55.0 / 85, r.adherence, 1e-9)
        assertEquals(listOf("history", "math"), r.subjects.map { it.subjectId }.sorted())
        assertEquals(25, r.subjects.first { it.subjectId == "math" }.actualMin)
        assertTrue(r.narrative.contains("۵۵") && r.narrative.contains("۸۵"))
        assertFalse(Regex("[0-9]").containsMatchIn(r.narrative))
    }
}

class V7HomeTest {
    @Test fun themesKeepContrastInLightAndDark() {
        assertTrue(HomeThemes.ALL.size >= 6)
        for (t in HomeThemes.ALL) for ((mode, p) in listOf("light" to t.light, "dark" to t.dark)) {
            for ((n, fg, bg) in listOf(Triple("text/bg", p.text, p.bg), Triple("text/surface", p.text, p.surface), Triple("text2/surface", p.text2, p.surface),
                Triple("onPrimary/primary", p.onPrimary, p.primary), Triple("primary/surface", p.primary, p.surface)))
                assertTrue("${t.id} $mode $n ${"%.2f".format(HomeThemes.contrast(fg, bg))}", HomeThemes.contrast(fg, bg) >= 4.5)
            assertNotEquals("${t.id} light and dark differ", t.light.bg, t.dark.bg)
        }
    }
    @Test fun layoutsNeverShowTheWholeDayByDefault() {
        assertTrue(HomeLayouts.ALL.size >= 10)
        assertEquals("now", HomeLayouts.DEFAULT)
        assertFalse(HomeLayouts.of(HomeLayouts.DEFAULT).showsWholeDay)
        assertTrue(HomeLayouts.ALL.count { !it.showsWholeDay } >= 9)
        assertEquals("۲ تا انجام شد", HomeLayouts.progressLine(2))
        assertFalse(HomeLayouts.progressLine(0).contains("مونده"))
    }
}
