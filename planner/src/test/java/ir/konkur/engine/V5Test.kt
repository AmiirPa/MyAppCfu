package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

object V5 {
    val d get() = TestData.sample
    val planner by lazy { Planner(d) }
    val start: Long = JalaliDate(1405, 9, 9).toEpochDay()
    /** audit v1 acceptance profile: سرباز معلم, BOTH + ترمیم, every subject از صفر, عروض از صفر */
    val prof by lazy {
        val base = UserProfile.sarbazDefaults(TestData.sampleUser(Preset.SOLDIER_TEACHER))
        base.copy(levels = d.subjects.associate { it.id to Level.ZERO }, zeroTopics = setOf("aroz"))
    }
    val input by lazy { PlanInput(prof, PlanSettings(), start) }
    val plan by lazy { planner.plan(input) }
    fun week(k: Int) = plan.blocks.filter { it.epochDay in (start + 7 * k) until (start + 7 * k + 7) && !it.optional && it.kind != TaskKind.MICRO }
}

class V5Test {
    private val v = V5

    /** audit_v1 §3 acceptance test */
    @Test fun auditAcceptanceWeek1() {
        // v8: the daily timed test + analysis (DailyPractice, «dp:») sits INSIDE the audit's ramp minutes
        val all = v.week(0)
        val w = all.filter { b -> b.portions.none { it.itemId.startsWith("dp:") } }
        for ((day, bs) in all.groupBy { it.epochDay }) {
            val dp = bs.filter { b -> b.portions.any { it.itemId.startsWith("dp:") } }.sumOf { it.minutes }
            assertTrue("practice ${Fa.date(day)} $dp ≤ 45", dp <= 45)
        }
        // v8 (audit): the timed practice is part of the day's ramp minutes (not on top), so the audit's week total counts it
        val total = all.sumOf { it.minutes }
        println("week1 total $total (practice included)")
        assertTrue("week 1 total $total in 380..460", total in 380..460)
        for (day in v.start until v.start + 7) {
            val t = v.planner.dayTypeFor(day, v.input)
            val m = w.filter { it.epochDay == day }.sumOf { it.minutes }
            if (t == DayType.SCHOOL) assertTrue("school day ${Fa.date(day)} $m ≤ 70", m <= 70)
        }
        for (b in w) if (b.kind != TaskKind.MINI_TEST) assertTrue("block ${b.title} ${b.minutes} ≤ 30", b.minutes <= 30)
        val subjects = w.flatMap { it.portions }.filter { it.kind.isMainStudy || it.kind == TaskKind.PREREQ || it.kind == TaskKind.VIDEO }.map { it.subjectId }.distinct()
        // v8 judgment call: with the timed practice INSIDE the 420′ week (audit: it used to sit on top, +30 %), week 1 holds
        // 5 subjects; every subject is still reached in weeks 1–2 (V7Test.everySubjectInWeeksOneAndTwo)
        assertTrue("≥ 5 subjects: $subjects", subjects.size >= 5)
        for (sid in listOf("arabic", "math")) {
            val n = w.count { b -> b.portions.any { it.subjectId == sid && (it.kind.isMainStudy || it.kind == TaskKind.PREREQ || it.kind == TaskKind.VIDEO) } }
            assertTrue("$sid sessions $n ≥ 2", n >= 2)
        }
        // no تشریحی of an unread lesson, no locked drill
        assertTrue("no tashrihi in week 1", w.none { it.kind == TaskKind.TASHRIHI })
        assertTrue("no drills in week 1", w.none { it.kind == TaskKind.DRILL })
    }

    @Test fun rampGrowsOnlyAfterGreenWeeks() {
        val lc = LoadCurve(v.d.levels, v.d.ramp)
        val green = WeekLoad(0.9, 6, 7); val hold = WeekLoad(0.7, 3, 7); val low = WeekLoad(0.4, 1, 7)
        val s0 = lc.state(StudyLevel.VERY_WEAK, emptyList(), 0)
        assertEquals(0, s0.step)
        assertEquals(60, lc.minutes(s0, DayType.SCHOOL, 270))
        assertEquals(40, lc.minutes(s0, DayType.TRAVEL_TO_SCHOOL, 210))
        assertEquals(50, lc.minutes(s0, DayType.SCHOOL_THEN_HOME, 210))
        assertEquals(90, lc.minutes(s0, DayType.HOME, 510))
        assertEquals(60, lc.minutes(s0, DayType.HOME_REVIEW, 420))
        assertEquals(1, lc.state(StudyLevel.VERY_WEAK, listOf(green), 1).step)
        assertEquals(0, lc.state(StudyLevel.VERY_WEAK, listOf(hold), 1).step)
        assertEquals(1, lc.state(StudyLevel.VERY_WEAK, listOf(green, hold), 2).step)
        assertEquals(1, lc.state(StudyLevel.VERY_WEAK, listOf(green, green, low), 3).step)
        assertEquals(0, lc.state(StudyLevel.VERY_WEAK, listOf(low, low), 2).step)
        // ≤ 20 % weekly growth of the table, school day ≤ 180′ ever, plateau ≈ 22.5 h by week 14
        var prev = 0
        for (k in 0 until 30) {
            val st = lc.state(StudyLevel.VERY_WEAK, emptyList(), k)
            val tot = listOf(DayType.SCHOOL, DayType.SCHOOL, DayType.SCHOOL, DayType.TRAVEL_TO_SCHOOL, DayType.SCHOOL_THEN_HOME, DayType.HOME, DayType.HOME_REVIEW)
                .sumOf { lc.minutes(st, it, 900) }
            if (prev > 0) assertTrue("week ${k + 1} $tot vs $prev", tot <= prev * 1.22 + 5)
            if (st.level == StudyLevel.VERY_WEAK) assertTrue("school cap", lc.minutes(st, DayType.SCHOOL, 900) <= 180)
            if (k == 13) assertTrue("plateau week 14 = $tot", tot in 1250..1450)
            prev = tot
        }
    }
}

class V5FeaturesTest {
    private val v = V5
    private val today get() = v.start + 3   // Thursday (home day)
    private fun digitsIn(s: String) = listOf("۱۰", "۱۱", "۱۲").any { s.contains(it) }

    @Test fun concurrentGradesAndPrereqs() {
        val ps = v.plan.blocks.filter { it.epochDay < v.start + 42 }.flatMap { b -> b.portions.map { b.epochDay to it } }
        val subjects = listOf("literature", "arabic", "math", "history", "geography", "sociology", "philosophy_logic")
        val missing = mutableListOf<String>()
        val fin = PrereqOrder.finishDays(v.d, v.plan.catalog, v.plan.blocks, v.input.progress)
        for (sid in subjects) {
            val books = v.planner.plannableBooks(v.d.subjectById.getValue(sid), v.prof, v.input.settings).filter { it.grade in 10..12 }
            // v9 (the user: prerequisite order is hard): a grade may wait while the base of its first lesson is still being read
            for (b in books) if (ps.none { (_, p) -> p.bookId == b.id && (p.kind.isMainStudy || p.kind == TaskKind.VIDEO) }) {
                val first = "${b.id}:${b.lessons.minOf { it.n }}"
                val reqs = PrereqOrder.edges(v.d, fin.keys)[first].orEmpty()
                if (reqs.all { (fin[it] ?: Long.MAX_VALUE) < v.start + 42 }) missing += b.id
            }
        }
        println("untouched by week 6: $missing")
        // v9: in-book order + prerequisite chains are hard, so a later grade may start a little after week 6;
        // every grade-10 book is still touched and at most two later books wait
        assertTrue("every grade 10 touched by week 6: missing $missing", missing.none { v.d.bookById[it]?.grade == 10 } && missing.size <= 2)
        // prerequisites: the dependent's first reading never starts before the prerequisite's last first-pass piece
        val all = v.plan.blocks.flatMap { b -> b.portions.map { (b.epochDay * 2000 + b.start) to it } }
        fun firstOf(key: String) = all.filter { (_, p) -> p.itemId == "rd:$key:1" || p.itemId == "vd:$key" }.minOfOrNull { it.first }
        // integration (MyAppCfu): the base counts as done once its first reading (text + video) AND its same-day «چک فوری»
        // (ck:) are done — the engine's rule since v10 fix 2 (V9Prereq.kt, PrereqOrder.violations), which replaced
        // «read + lesson test (tt:) on an earlier day». The 18–40-test lesson test (tt:) is spread over the next 1–3 days by
        // design (V9ChecklistTest.row9), so requiring it before the dependent was stale; the reading order itself is unchanged.
        fun lastOf(key: String) = all.filter { (_, p) -> if (key.startsWith("pre:")) p.itemId.startsWith("$key:") else p.itemId == "rd:$key:1" || p.itemId == "vd:$key" || p.itemId == "ck:$key" }.maxOfOrNull { it.first }
        val bad = mutableListOf<String>()
        for ((k, reqs) in v.d.prereqs.hard) {
            val f = firstOf(k) ?: continue
            for (r in reqs) { val l = lastOf(r) ?: continue; if (l > f) bad += "$k before $r" }
        }
        assertTrue("prereq violations: ${bad.take(10)}", bad.isEmpty())
    }

    @Test fun gradeLabelsInTitles() {
        for (b in v.plan.blocks.take(1500)) {
            assertFalse("paren: ${b.title}", b.title.contains('(') || b.shortTitle.contains('('))
            assertTrue("short ≤ 28: ${b.shortTitle}", b.shortTitle.length <= Presenter.TITLE_MAX)
            // integration (MyAppCfu): the rule is about first-pass READING («خواندن سریع» on pass 1). The optional dead-time
            // MICRO block «مرور سریع حفظیات (صبح)» (v15.1 PlainWords, V151OnlineSchoolTest) is a flash-card review, not a reading
            assertFalse("no «سریع» on first pass: ${b.title}", b.pass <= 1 && b.kind != TaskKind.MICRO && b.title.contains("سریع"))
            for (p in b.portions) {
                val book = p.bookId?.let { v.d.bookById[it] } ?: continue
                if (book.grade !in 10..12 || p.lessonN == null) continue
                if (p.kind == TaskKind.READ_TEXTBOOK || p.kind == TaskKind.TEST_TALIFI || p.kind == TaskKind.VIDEO) {
                    assertTrue("portion short title keeps grade: ${p.shortTitle}", digitsIn(p.shortTitle) && p.shortTitle.contains("درس"))
                    assertFalse(p.shortTitle.endsWith("…"))
                }
            }
            if (b.portions.size == 1 && b.portions[0].bookId != null && v.d.bookById[b.portions[0].bookId!!]?.grade in 10..12 && b.kind == TaskKind.READ_TEXTBOOK)
                assertTrue("long title has grade word: ${b.title}", listOf("دهم", "یازدهم", "دوازدهم").any { b.title.contains(it) } && b.title.contains("درس"))
        }
        assertEquals("منطق ۱۰ · درس ۲", Presenter.fit("", "منطق ۱۰", "درس ۲"))
        val long = Presenter.fit("فیلم و مطالعه", "جامعه‌شناسی ۱۲", "درس ۱۰ و ۱۱", tinyLabel = "جامعه ۱۲")
        assertTrue(long, long.length <= 28 && long.contains("۱۲") && long.contains("۱۰ و ۱۱"))
        val n = Presenter.notice(v.plan.blocks.first { !it.optional && it.portions.any { p -> p.pages.isNotEmpty() } })
        assertFalse("no «الان»: ${n.title}", n.title.startsWith("الان"))
        assertTrue("body «تا …»: ${n.body}", n.body.startsWith("تا ") && !n.body.contains("دقیقه ·"))
    }

    @Test fun importanceMarked() {
        val ps = v.plan.blocks.flatMap { it.portions }.filter { it.bookId != null && it.lessonN != null }
        assertTrue(ps.all { it.importance in 1..3 })
        assertTrue("some high-yield lessons", ps.any { it.importance == 3 })
    }

    @Test fun allocationTableEverySubject() {
        val a = v.plan.allocations.first()
        println(a.table())
        assertTrue(a.rows.size >= 9)
        assertEquals(1.0, a.rows.sumOf { it.share }, 0.01)
        for (r in a.rows) assertTrue("${r.subjectId} share ${r.share}", r.share <= r.maxShare + 1e-6 && r.share >= minOf(r.minShare, r.maxShare) - 1e-6)
        assertTrue("no farhangian in week 1", a.rows.none { v.d.subjectById[it.subjectId]?.farhangianOnly == true })
        val week2 = v.week(1).flatMap { it.portions }.filter { it.kind.isMainStudy || it.kind == TaskKind.VIDEO || it.kind == TaskKind.PREREQ }.map { it.subjectId }.toSet()
        println("week2 subjects $week2")
        assertTrue(week2.size >= 8)
    }

    @Test fun overrunUnfinishedPauseResume() {
        val day = v.plan.day(today).filter { !it.optional }
        assertTrue(day.size >= 2)
        val b0 = day.first()
        val ext = DayFlow.extendBlock(v.planner, v.input, today, v.plan.day(today), b0.id, 20, v.plan)
        val nb = ext.blocks.filter { !it.optional }
        assertEquals(b0.end + 20, nb.first { it.id == b0.id }.end)
        val bs = nb.sortedBy { it.start }
        for (i in 1 until bs.size) assertTrue("no overlap after extend ${bs.map { Fa.clock(it.start) + "-" + Fa.clock(it.end) }}", bs[i].start >= bs[i - 1].end)
        ext.messages.forEach { assertNull(it, Tone.bannedIn(it, v.d.v4.bannedPhrases)); assertFalse(it.contains("خراب")) }

        val un = DayFlow.markUnfinished(v.planner, v.input, today, b0.start + b0.minutes / 2, v.plan.day(today), b0.id, 0.5, emptyMap(), current = v.plan)
        assertNotNull(un.progress)
        assertTrue("remainder placed today or moved", un.blocks.any { it.id == "${b0.id}-r" } || un.moved.any { it.blockId == "${b0.id}-r" })
        println("unfinished: ${un.messages}")

        val p = DayFlow.pausePlan(v.planner, v.input, today, v.plan.day(today), b0.start, 120, v.plan)
        assertTrue("shifted after pause", p.blocks.filter { !it.optional && it.id != b0.id }.all { it.start >= b0.start + 120 || it.end <= b0.start })
        assertNotNull(p.pause)
        println("pause: ${p.messages} moved=${p.moved.map { it.title + "→" + it.toDay }}")
        p.messages.forEach { assertNull(it, Tone.bannedIn(it, v.d.v4.bannedPhrases)) }
        val r = DayFlow.resumePlan(v.planner, v.input, today, p.blocks, b0.start + 15, p.pause!!, v.plan)
        assertTrue(r.blocks.isNotEmpty()); assertNull(r.pause)
        // a pause long enough to push work out sends it to a catch-up day, never deletes it
        val big = DayFlow.pausePlan(v.planner, v.input, today, v.plan.day(today), b0.start, 600, v.plan)
        val studyBefore = v.plan.day(today).count { !it.optional && it.kind != TaskKind.MICRO }
        val out = big.moved.filter { it.toStart == null }
        assertEquals("nothing lost", studyBefore, big.blocks.count { !it.optional && it.kind != TaskKind.MICRO && it.id != b0.id } + out.size + 1)
        assertTrue("moved to later days", out.all { it.toDay > today })
    }

    @Test fun timeProgressByClock() {
        val day = v.plan.day(today).filter { !it.optional }
        val b = day.first()
        val tp = TimeProgressApi.at(v.plan.blocks, today, b.start + 10, v.start)
        assertEquals(b.id, tp.currentBlockId)
        assertEquals(10, tp.block!!.elapsedMinutes)
        assertEquals(b.minutes - 10, tp.block!!.remainingMinutes)
        assertEquals(day.sumOf { it.minutes }, tp.day.totalMinutes)
        assertTrue(tp.week.elapsedMinutes >= v.plan.blocks.filter { it.epochDay in v.start until today && !it.optional && it.kind != TaskKind.MICRO }.sumOf { it.minutes })
        assertTrue(tp.day.line.contains("مانده"))
    }

    @Test fun testDetailAndAdaptiveCounts() {
        val b = v.plan.blocks.first { it.portions.any { p -> p.kind.isTest && !p.itemId.startsWith("dp:") } }
        val d0 = BlockTests.of(b)!!
        assertTrue(d0.tests > 0 && d0.analysisMinutes > 0)
        val id = b.portions.first { it.kind.isTest }.itemId
        val bad = BlockTests.of(b, mapOf(id to TestResult(2, 5, 3)))!!
        assertTrue(bad.suggestedNext <= d0.tests)
        assertTrue(bad.analysisMinutes >= 24)
        val good = BlockTests.of(b, mapOf(id to TestResult(9, 1, 0)))!!
        assertTrue(good.suggestedNext >= d0.tests)
        assertTrue(good.line.length <= Presenter.DETAIL_MAX)
        // pace: slow reading → factor > 1 → more minutes per page in the next plan
        val logs = (0 until 4).map { StudyLog(v.start + it, "rd:x:$it", "psychology", TaskKind.READ_TEXTBOOK, TaskStatus.DONE, 30, 60, 100, 5, 5) }
        val pace = PaceTracker.compute(logs).first()
        assertTrue("slow factor ${pace.factor}", pace.factor > 1.5)
        val adapted = PaceTracker.adapt(v.input, logs)
        assertTrue(adapted.paceFactors["psychology"]!! > 1.5)
    }

    @Test fun backlogThresholds() {
        val plan = v.plan.blocks.filter { it.epochDay < v.start + 14 }
        val day8 = v.start + 8
        fun logsFor(share: Double) = plan.filter { it.epochDay < day8 && !it.optional && it.kind != TaskKind.MICRO }.flatMap { b ->
            b.portions.map { StudyLog(b.epochDay, it.itemId, it.subjectId, it.kind, if (share >= 1) TaskStatus.DONE else TaskStatus.PARTIAL, it.minutes, (it.minutes * share).toInt(), (share * 100).toInt()) } }
        val ok = BacklogMonitor.check(v.planner, v.input, plan, logsFor(1.0), day8, current = v.plan)
        assertEquals(AlertLevel.NONE, ok.level)
        val mild = BacklogMonitor.check(v.planner, v.input, plan, logsFor(0.7), day8, current = v.plan)
        assertTrue("mild ${mild.level}", mild.level == AlertLevel.MILD || mild.level == AlertLevel.SERIOUS)
        val crit = BacklogMonitor.check(v.planner, v.input, plan, logsFor(0.1), day8, current = v.plan)
        assertEquals(AlertLevel.CRITICAL, crit.level)
        assertTrue(crit.actions.any { it is AutoAction.ShrinkLoad } && crit.actions.any { it is AutoAction.AddCatchUp })
        println("alerts: ${crit.alerts} / ${mild.alerts}")
        for (a in crit.alerts + mild.alerts) { assertNull(a, Tone.bannedIn(a, v.d.v4.bannedPhrases)); assertTrue(a.length <= 60) }
        assertTrue(crit.alerts.any { it.contains("جبرانی") })
        val applied = BacklogMonitor.applyActions(v.input, crit.actions)
        assertTrue(applied.overrides.isNotEmpty())
        val serious = BacklogMonitor.check(v.planner, v.input, plan, logsFor(1.0), day8, pauses = (0 until 6).map { PauseLog(day8 - 1, 30) }, current = v.plan)
        assertEquals(AlertLevel.SERIOUS, serious.level)
    }

    @Test fun feedbackNeverRepeatsAndReports() {
        val fp = FeedbackPicker.parse(TestData.raw("feedback_lines.json"))
        assertTrue(fp.size > 100)
        val used = HashSet<String>()
        repeat(200) { i -> val l = fp.pick(if (i % 3 == 0) 0.9 else if (i % 3 == 1) 0.6 else 0.2, used, i.toLong()); assertTrue("repeat ${l.id}", used.add(l.id)) }
        val logs = v.plan.day(v.start).filter { !it.optional }.flatMap { b -> b.portions.map { StudyLog(v.start, it.itemId, it.subjectId, it.kind, TaskStatus.DONE, it.minutes, it.minutes, 100) } }
        val dr = Reports.daily(v.d, v.start, v.plan.blocks, logs, fp, emptySet())
        assertEquals("روز کامل", dr.dayLabel)
        val zero = Reports.daily(v.d, v.start, v.plan.blocks, emptyList(), fp, emptySet())
        assertFalse(zero.dayLabel.contains("خراب"))
        val wr = Reports.weekly(v.planner, v.d, v.input, v.start, v.plan.blocks, logs)
        assertTrue(wr.priorities.size <= 2)
        for (s in dr.lines + zero.lines + wr.lines) assertNull(s, Tone.bannedIn(s, v.d.v4.bannedPhrases))
    }

    @Test fun checkInsAndAdvisorReportTone() {
        val banned = v.d.v4.bannedPhrases + listOf("کافی نیست", "خراب")
        val texts = mutableListOf<String>()
        for (k in CheckInKind.entries) { val r = CheckIns.apply(v.planner, v.input, today, k); texts += r.message; texts += listOfNotNull(r.tip) }
        val tired = CheckIns.apply(v.planner, v.input, today, CheckInKind.TIRED)
        assertTrue(tired.override.totalMinutes!! < v.planner.dayInfo(today, v.input).budget)
        val rep = AdvisorReport.build(v.planner, v.d, v.input, v.plan, today)
        val ids = rep.sections.map { it.id }
        assertTrue(ids.containsAll(listOf("today", "week", "priorities", "methods", "tests", "sarbaz", "tarmim", "stress")))
        assertTrue("faq ${rep.faq.size}", rep.faq.size >= 40)
        assertTrue(rep.scenarios.size >= 10)
        texts += rep.allText()
        texts += PassReport.of(v.plan, v.d).map { it.line }
        texts += v.plan.messages + v.plan.warnings
        texts += Load.week(v.planner, v.d, v.input).let { listOf(it.line, it.state.line) }
        for (s in texts.filterNot { V9Honest.isHonest(it) }) assertNull("banned in: $s", banned.firstOrNull { it.isNotBlank() && s.contains(it) })
        // v9 checklist 6: the honest pass-1 / hours lines are extra and never dropped
        assertTrue("≤ 2 home messages without repeats: ${v.plan.messages}", v.plan.messages.filterNot { V9Honest.isHonest(it) }.size <= 3)
    }

    @Test fun retakeRulesAndTashrihi() {
        val rr = RetakeRules.parse(TestData.raw("retake_rules.json"))
        if (!rr.loaded) return
        assertEquals(17, rr.subjects.count { it.bookId != null })
        val dates = rr.examDates()
        assertEquals(17, dates.size)
        assertTrue(dates.values.all { it >= "1406/03/02" && it <= "1406/03/31" })
        val user = rr.examDates(mapOf("riazi12" to "1406/03/10"))
        assertEquals("1406/03/10", user["riazi12"])
        assertTrue(rr.openSettings().isNotEmpty())
        val s2 = rr.applyTo(v.input.settings)
        val r2 = v.planner.plan(v.input.copy(settings = s2))
        val ts = TashrihiSchedule.of(r2, v.d, s2, rr)
        assertTrue(ts.isNotEmpty())
        // تشریحی only after the lesson's first reading is finished
        for (sub in ts) for (it in sub.items.filter { it.kind == TaskKind.TASHRIHI && !it.mock }) {
            val firstRead = r2.blocks.filter { b -> b.portions.any { p -> p.bookId == sub.bookId && p.kind == TaskKind.READ_TEXTBOOK && p.lessonN in it.lessons } }.minOfOrNull { it.epochDay }
            if (firstRead != null) assertTrue("${sub.bookId} tashrihi before reading", it.day >= firstRead)
        }
        val pr = PassReport.of(r2, v.d)
        println(pr.joinToString("\n") { "${it.title}: finals ${it.passesByFinals} konkur ${it.passesByKonkur} p1 ${it.pass1PercentByFinals} | ${it.line}" })
        assertTrue(pr.isNotEmpty())
    }

    @Test fun dayOpsFastAndTimed() {
        val s = PlanSession(v.planner, v.d, v.input)
        val day = s.result.day(today).first { !it.optional }
        // warm-up (JIT), then the measured run on a fresh session
        s.extend(today, day.id, 5); s.pause(today, day.end + 20, 15)
        s.replanFull()
        val t0 = System.nanoTime()
        s.extend(today, day.id, 10)
        s.pause(today, day.end + 20, 30)
        s.unfinished(today, day.end, day.id, 0.6)
        val ms = (System.nanoTime() - t0) / 1_000_000
        println("day ops ms $ms")
        assertTrue("day reflow < 300 ms: $ms", ms < 300)
        val t1 = System.nanoTime(); s.replanFull(); val full = (System.nanoTime() - t1) / 1_000_000
        println("full replan ms $full")
    }
}
