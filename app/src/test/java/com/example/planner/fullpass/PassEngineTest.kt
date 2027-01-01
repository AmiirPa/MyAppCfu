package com.example.planner.fullpass

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * v78.5 full-pass scheduler: coverage (every included lesson exactly once, test after it, before its deadline),
 * exact feasibility and the «needed hours» number, exclusions, parallel final-exam deadlines with فرجه, zero-hour days,
 * frozen today / day change / skips / moves, compression, reviews, determinism, Jalali weekdays.
 */
class PassEngineTest {
    private val today = LocalDate.of(2027, 1, 1).toEpochDay() // 1405/10/11, a Friday
    private val exam = today + 180

    private fun subjects() = listOf(
        PassSubject("lit", "ادبیات", 8, hasFinal = true, records12 = 8.68),
        PassSubject("ar", "عربی", 5, hasFinal = true, records11 = 4.23, records12 = 4.3),
        PassSubject("eco", "اقتصاد", 2),
        PassSubject("soc", "هویت اجتماعی", 0, hasFinal = true, optional = true),
    )

    private fun lessons(perSubject: Int = 12, minutes: Int = 45): List<PassLesson> = subjects().flatMap { s ->
        (0 until perSubject).map { i -> PassLesson("${s.id}$i", s.id, "${s.title} $i", i, if (i < perSubject / 2) 11 else 12, minutes + (i % 3) * 15, if (i % 2 == 0) 12 else 0) }
    }

    private fun gen(cfg: PassConfig, st: PassState = PassState(), ls: List<PassLesson> = lessons(), ext: Map<String, Long> = emptyMap(), day: Long = today) =
        PassEngine.generate(PassEngine.Input(ls, subjects(), PassData(cfg.copy(setupDone = true), st), ext, day))

    private fun cfg(hours: Int = 3, examDay: Long = exam) = PassConfig(examDay = examDay, weekdayMinutes = List(7) { hours * 60 })

    private fun all(p: PassPlan) = p.days.flatMap { it.sessions }

    /** The central guarantee, checked on any plan that reports itself feasible. */
    private fun assertFullPass(p: PassPlan, ls: List<PassLesson>, cfg: PassConfig, st: PassState = PassState(), ext: Map<String, Long> = emptyMap()) {
        val included = ls.filter { PassEngine.isIncluded(it, subjects().first { s -> s.id == it.subjectId }, cfg) }
            .filter { it.id !in st.known && it.id !in ext }
        val sessions = all(p)
        for (l in included) {
            val study = sessions.filter { it.lessonId == l.id && (it.kind == SKind.STUDY || it.kind == SKind.SUMMARY) }
            val need = PassEngine.studyMinutes(l, cfg, st.durations[l.id]).let { if (study.any { it.kind == SKind.SUMMARY }) PassEngine.summaryMinutes(it) else it }
            // minutes ticked on earlier days are not in the plan any more (today's ticks are shown in today's list)
            val ticked = st.done.values.filter { it.lessonId == l.id && !it.skipped && it.day < p.today && (it.kind == SKind.STUDY || it.kind == SKind.SUMMARY) }.sumOf { it.minutes }
            assertEquals("study minutes of ${l.id}", need - ticked, study.sumOf { it.minutes })
            assertEquals("one finishing part for ${l.id}", 1, study.count { it.finishesLesson })
            val tests = sessions.filter { it.key == "T:${l.id}" }
            assertEquals("one test for ${l.id}", 1, tests.size)
            val lastStudyDay = study.maxOf { it.day }
            assertTrue("test after lesson ${l.id}", tests[0].day >= lastStudyDay)
            if (tests[0].day == lastStudyDay) {
                val dayList = p.days.first { it.day == lastStudyDay }.sessions
                assertTrue("test after last part on the same day ${l.id}", dayList.indexOfFirst { it.key == "T:${l.id}" } > dayList.indexOfLast { it.lessonId == l.id && it.kind == SKind.STUDY })
            }
            val fin = p.finishOf[l.id]
            assertNotNull("finish of ${l.id}", fin)
        }
        // nothing excluded / known is planned
        val allowed = included.map { it.id }.toSet()
        sessions.filter { it.kind == SKind.STUDY || it.kind == SKind.SUMMARY || it.kind == SKind.TEST }.forEach { assertTrue("unexpected ${it.key}", it.lessonId in allowed || st.done.containsKey(it.key)) }
        // capacity is respected on every day without moved lessons
        p.days.filter { d -> d.sessions.none { it.pinned } && !d.frozen }.forEach { d ->
            assertTrue("capacity ${d.day}: ${d.planned} > ${d.capacity}", d.planned <= d.capacity)
        }
        // keys are unique
        assertEquals(sessions.groupBy { it.key }.filterValues { it.size > 1 }.keys.take(5).toString(), sessions.size, sessions.map { it.key }.distinct().size)
        // no crumbs: every study session is at least 15 minutes unless the whole lesson is shorter
        sessions.filter { it.kind == SKind.STUDY && !it.pinned }.forEach { assertTrue("crumb ${it.key} ${it.minutes}", it.minutes >= 15) }
    }

    @Test fun fullPass_everyLessonOnceBeforeTarget_andDeterministic() {
        val c = cfg(3)
        val p = gen(c)
        assertTrue(p.feasibility.feasible)
        assertTrue(p.onTrack)
        assertFullPass(p, lessons(), c)
        // optional final-only subject is out by default
        assertTrue(all(p).none { it.subjectId == "soc" })
        assertEquals(36, p.lessonsTotal)
        assertTrue("finishes by target", p.finishOf.values.all { it <= p.targetDay })
        assertEquals(p.projectedFinish, p.finishOf.values.maxOrNull())
        assertTrue(p.reserveDays in 1..14)
        // same input, same plan
        assertEquals(p.days, gen(c).days)
        // after the pass: second-pass reviews fill the days up to the konkur
        assertTrue(all(p).any { it.kind == SKind.SECOND })
        assertTrue(p.days.all { it.day < exam })
    }

    @Test fun feasibilityNumbers_areExact_andNeededHoursFit() {
        val ls = lessons(30, 60)
        val tight = cfg(1, today + 60)
        val p = gen(tight, ls = ls)
        assertFalse(p.feasibility.feasible)
        assertTrue(p.warnings.any { it.severity == Severity.ERROR })
        assertTrue(p.unplaced > 0)
        val need = p.feasibility.neededWeeklyMinutes
        assertTrue(need > p.feasibility.currentWeeklyMinutes)
        // required minutes = study + test of every included lesson
        val req = ls.filter { it.subjectId != "soc" }.sumOf { PassEngine.studyMinutes(it, tight, null) + PassEngine.testMinutes(it, false) }
        assertEquals(req, p.feasibility.requiredMinutes)
        // the suggested weekly hours (same weekday shape) really fit, a clearly smaller amount does not
        val perDay = kotlin.math.ceil(need / 7.0 / 15.0).toInt() * 15
        val fixed = gen(cfg(1, today + 60).copy(weekdayMinutes = List(7) { perDay }), ls = ls)
        assertTrue(fixed.feasibility.feasible)
        assertFullPass(fixed, ls, tight)
        val less = gen(cfg(1, today + 60).copy(weekdayMinutes = List(7) { (need * 0.85 / 7).toInt() }), ls = ls)
        assertFalse(less.feasibility.feasible)
        // no review share when it does not fit: every minute goes to the pass
        assertEquals(0.0, p.reviewShare, 0.0)
        // the projection runs past the konkur
        assertTrue(p.projectedFinish == null || p.projectedFinish!! >= exam - 120)
    }

    @Test fun exclusions_subjectAndLesson_areReversible() {
        val c = cfg(3).copy(excludedSubjects = setOf("eco"), excludedLessons = setOf("lit3"))
        val p = gen(c)
        assertTrue(all(p).none { it.subjectId == "eco" || it.lessonId == "lit3" })
        assertEquals(36 - 12 - 1, p.lessonsTotal)
        assertFullPass(p, lessons(), c)
        val back = gen(c.copy(excludedSubjects = emptySet(), excludedLessons = emptySet()))
        assertTrue(all(back).any { it.lessonId == "lit3" } && all(back).any { it.subjectId == "eco" })
        // an optional subject comes in when added or when its final is marked
        val soc = gen(cfg(3).copy(includedSubjects = setOf("soc")))
        assertEquals(48, soc.lessonsTotal)
        val socFinal = gen(cfg(3).copy(finals = mapOf("soc@12" to FinalCfg(today + 150, 12, 2))))
        assertEquals(48, socFinal.lessonsTotal)
    }

    @Test fun zeroHourDays_andDayOverrides_getNothing() {
        val c = cfg(3).copy(weekdayMinutes = listOf(180, 180, 180, 180, 180, 0, 0)) // Thursday, Friday off
        val off = today + 3
        val p = gen(c, PassState(dayMinutes = mapOf(off to 0, today + 4 to 600)))
        p.days.filter { PassEngine.weekday(it.day) >= 5 && it.day != today + 4 }.forEach { assertTrue(it.sessions.isEmpty()) }
        assertTrue(p.days.first { it.day == off }.sessions.isEmpty())
        assertTrue(p.days.first { it.day == today + 4 }.planned > 180)
        assertFullPass(p, lessons(), c)
        // today is a Friday (0 minutes): nothing today
        assertEquals(5, PassEngine.weekday(today + 6))
        assertTrue(p.todayPlan!!.sessions.isEmpty())
    }

    @Test fun finals_deadlinesPerSubject_farjeBlocks_andExamDayFree() {
        val f1 = today + 50
        val f2 = today + 53
        val c = cfg(4).copy(finals = mapOf("ar@12" to FinalCfg(f1, 12, 3), "lit@12" to FinalCfg(f2, 12, null)))
        val p = gen(c)
        assertTrue(p.feasibility.feasible)
        assertFullPass(p, lessons(), c)
        val ar12 = lessons().filter { it.subjectId == "ar" && it.grade == 12 }
        ar12.forEach { assertTrue("${it.id} before فرجه", p.finishOf[it.id]!! <= f1 - 3 - 1) }
        // lit: automatic فرجه = gap since previous exam − 1 = 2 days
        lessons().filter { it.subjectId == "lit" && it.grade == 12 }.forEach { assertTrue(p.finishOf[it.id]!! <= f2 - 2 - 1) }
        // grade-11 lessons of a grade-12 final subject only need the konkur target
        assertTrue(lessons().filter { it.subjectId == "ar" && it.grade == 11 }.all { p.finishOf[it.id]!! <= p.targetDay })
        // فرجه blocks on the days before each exam, nothing on exam days
        for (d in f1 - 3 until f1) assertTrue(p.days.first { it.day == d }.sessions.any { it.key == "F:ar:$d" })
        assertTrue(p.days.first { it.day == f1 }.sessions.isEmpty())
        assertEquals(listOf("ar"), p.days.first { it.day == f1 }.finalsToday)
        assertTrue(p.days.first { it.day == f2 }.sessions.isEmpty())
        // final subjects are pulled forward: all of them end well before konkur lessons
        val ecoLast = lessons().filter { it.subjectId == "eco" }.maxOf { p.finishOf[it.id]!! }
        assertTrue(ar12.maxOf { p.finishOf[it.id]!! } < ecoLast)
    }

    @Test fun finals_gradeElevenAndTwelve_twoDeadlinesForOneSubject() {
        val c = cfg(4).copy(finals = mapOf("ar@11" to FinalCfg(today + 30, 11, 1), "ar@12" to FinalCfg(today + 60, 12, 2)))
        val p = gen(c)
        assertTrue(p.feasibility.feasible)
        assertFullPass(p, lessons(), c)
        lessons().filter { it.subjectId == "ar" && it.grade == 11 }.forEach { assertTrue(p.finishOf[it.id]!! <= today + 30 - 1 - 1) }
        lessons().filter { it.subjectId == "ar" && it.grade == 12 }.forEach { assertTrue(p.finishOf[it.id]!! <= today + 60 - 2 - 1) }
    }

    @Test fun finals_tooTight_isReported_butKonkurPassStillCovered() {
        val ls = lessons(20, 90)
        val c = cfg(2).copy(finals = mapOf("lit@12" to FinalCfg(today + 8, 12, 1)))
        val p = gen(c, ls = ls)
        assertTrue(p.warnings.any { it.text.contains("ادبیات") && it.severity == Severity.ERROR })
        // past/after-konkur finals: no deadline, informative warning for the later one
        val after = gen(cfg(3).copy(finals = mapOf("lit@12" to FinalCfg(exam + 5, 12, 2), "ar@12" to FinalCfg(today - 3, 12, 2))))
        assertTrue(after.feasibility.feasible)
        assertTrue(after.warnings.any { it.text.contains("بعد از کنکور") })
        assertNull(PassEngine.finalDeadline(PassEngine.FinalWin("ar", 12, today - 3, 2), today))
        // the فرجه has already begun: the deadline becomes the day before the exam
        assertEquals(today + 1, PassEngine.finalDeadline(PassEngine.FinalWin("ar", 12, today + 2, 4), today))
    }

    @Test fun dayChange_missedSessions_areRescheduled_andPassStillFits() {
        val c = cfg(3)
        val first = gen(c)
        // yesterday frozen, nothing done → today's regeneration ignores yesterday's freeze and covers everything again
        val y = today - 1
        val frozenY = FrozenDay(y, first.todayPlan!!.sessions.map { it.copy(day = y) })
        val p = gen(c, PassState(frozen = frozenY))
        assertFullPass(p, lessons(), c)
        // a week later with only a third done: still covered, remaining before target
        val later = today + 7
        val known = lessons().take(5).associate { it.id to today + 2 }
        val q = gen(c, PassState(known = known), day = later)
        assertTrue(q.feasibility.feasible)
        assertFullPass(q, lessons(), c, PassState(known = known))
        assertEquals(5, q.lessonsDone)
        assertTrue(q.days.first().day == later)
    }

    @Test fun frozenToday_keepsTodayStable_whenTicking() {
        val c = cfg(3).copy(weekdayMinutes = List(7) { 180 })
        val p0 = gen(c)
        val todays = p0.todayPlan!!.sessions
        assertTrue(todays.isNotEmpty())
        val frozen = FrozenDay(today, todays)
        val first = todays.first()
        val st = PassState(frozen = frozen, done = mapOf(first.key to DoneRec(today, first.lessonId, first.kind, first.minutes, false, first.finishesLesson)))
        val p1 = gen(c, st)
        assertEquals(todays.map { it.key }, p1.todayPlan!!.sessions.map { it.key })
        assertTrue(p1.todayPlan!!.frozen)
        assertFullPass(p1, lessons(), c, st)
        // skipping a study session today: the lesson moves to tomorrow or later, never lost
        val study = todays.first { it.kind == SKind.STUDY }
        val st2 = PassState(frozen = frozen, done = mapOf(study.key to DoneRec(today, study.lessonId, study.kind, 0, skipped = true)), notBefore = mapOf(study.lessonId to today + 1))
        val p2 = gen(c, st2)
        val later = all(p2).filter { it.lessonId == study.lessonId && it.kind == SKind.STUDY && it.day > today }
        assertTrue(later.isNotEmpty())
        assertEquals(PassEngine.studyMinutes(lessons().first { it.id == study.lessonId }, c, null), later.sumOf { it.minutes })
    }

    @Test fun move_lock_duration_areHonoured() {
        val c = cfg(3)
        val target = today + 5
        val st = PassState(pins = mapOf("eco7" to target), locks = setOf("eco7"), durations = mapOf("lit1" to 120))
        val p = gen(c, st)
        val eco7 = all(p).filter { it.lessonId == "eco7" && (it.kind == SKind.STUDY || it.kind == SKind.TEST) }
        assertTrue(eco7.isNotEmpty() && eco7.all { it.day == target && it.pinned && it.locked })
        assertEquals(120, all(p).filter { it.lessonId == "lit1" && it.kind == SKind.STUDY }.sumOf { it.minutes })
        assertFullPass(p, lessons(), c, st)
        // a pin in the past is ignored
        val old = gen(c, PassState(pins = mapOf("eco7" to today - 2)))
        assertFullPass(old, lessons(), c)
    }

    @Test fun compression_turnsLowWeightIntoSummaries_andHelpsFeasibility() {
        val ls = lessons(25, 75)
        val base = cfg(2, today + 75)
        val off = gen(base, ls = ls)
        val on = gen(base.copy(compress = Compress.ON), ls = ls)
        assertTrue(all(on).filter { it.subjectId == "eco" && it.lessonId.isNotEmpty() && it.kind != SKind.TEST && it.kind != SKind.REVIEW }.all { it.kind == SKind.SUMMARY })
        assertTrue(on.feasibility.requiredMinutes < off.feasibility.requiredMinutes)
        assertEquals(on.feasibility.requiredMinutes, off.feasibility.compressedRequired)
        if (on.feasibility.feasible) assertFullPass(on, ls, base.copy(compress = Compress.ON))
    }

    @Test fun reviews_oneThreeSevenDaysAfterALesson() {
        val c = cfg(5)
        val p = gen(c)
        val l = lessons().first { it.id == "lit0" }
        val end = all(p).filter { it.lessonId == l.id && it.finishesLesson }.single().day
        val r = all(p).filter { it.lessonId == l.id && it.kind == SKind.REVIEW }.associateBy { it.part }
        assertTrue(r.isNotEmpty())
        r[1]?.let { assertTrue(it.day >= end + 1) }
        r[2]?.let { assertTrue(it.day >= end + 3) }
        r[3]?.let { assertTrue(it.day >= end + 7) }
        val noRev = gen(c.copy(reviews = false))
        assertTrue(all(noRev).none { it.kind == SKind.REVIEW })
    }

    @Test fun edgeCases_pastExam_noLessons_noHours() {
        val past = gen(cfg(3, today))
        assertTrue(past.days.isEmpty())
        assertTrue(past.warnings.any { it.severity == Severity.ERROR })
        val none = gen(cfg(3).copy(excludedSubjects = setOf("lit", "ar", "eco")))
        assertEquals(0, none.lessonsTotal)
        assertEquals(100, none.percent)
        val zero = gen(cfg(0))
        assertFalse(zero.feasibility.feasible)
        assertTrue(zero.warnings.any { it.text.contains("هیچ روزی") })
        // exam tomorrow: no reserve, today is the only day
        val tomorrow = gen(cfg(3, today + 1))
        assertEquals(0, tomorrow.reserveDays)
        assertTrue(tomorrow.days.all { it.day == today })
        // everything already studied
        val allKnown = gen(cfg(3), PassState(known = lessons().associate { it.id to today - 1 }))
        assertEquals(allKnown.lessonsTotal, allKnown.lessonsDone)
        assertEquals(100, allKnown.percent)
        assertTrue(all(allKnown).none { it.kind == SKind.STUDY })
    }

    @Test fun tickingTheLastPart_studiesTheLesson_andTheTestIsStillOwed() {
        val c = cfg(3)
        val l = lessons().first()
        val need = PassEngine.studyMinutes(l, c, null)
        val st = PassState(done = mapOf("S:${l.id}:$today:1" to DoneRec(today, l.id, SKind.STUDY, need, finishes = true)))
        val p = gen(c, st)
        assertEquals(1, p.lessonsDone)
        assertTrue(all(p).none { it.lessonId == l.id && it.kind == SKind.STUDY && it.key != "S:${l.id}:$today:1" })
        assertEquals(1, all(p).count { it.key == "T:${l.id}" })
    }

    @Test fun minuteRules_areExact() {
        val c = PassConfig(pacePercent = 130, levels = mapOf("ar" to -1, "lit" to 1))
        val l = PassLesson("x", "ar", "x", 0, 12, 40, 7)
        assertEquals(65, PassEngine.studyMinutes(l, c, null)) // 40 × 1.3 × 1.25 = 65
        assertEquals(30, PassEngine.studyMinutes(l.copy(subjectId = "lit"), c.copy(pacePercent = 100), null).let { PassEngine.round5(40 * 0.8) }.also { assertEquals(it, PassEngine.studyMinutes(l.copy(subjectId = "lit"), c.copy(pacePercent = 100), null)) })
        assertEquals(15, PassEngine.testMinutes(l, false)) // 7 × 1.5 + 5 = 15.5 → 15
        assertEquals(20, PassEngine.testMinutes(l.copy(questions = 40), false)) // 10 questions
        assertEquals(10, PassEngine.testMinutes(l, true))
        assertEquals(15, PassEngine.testMinutes(l.copy(questions = 0), false)) // 8 subject questions → 17 → 15
        assertEquals(150, PassEngine.studyMinutes(l, c, 150))
        assertEquals(10, PassEngine.studyMinutes(l, c, 3))
        assertEquals(0, PassEngine.reserveDays(today, today + 20))
        assertEquals(14, PassEngine.reserveDays(today, today + 365))
    }

    @Test fun weekdays_andJalali_acrossYearsAndLeapYears() {
        // 2027-01-01 = 1405/10/11, Friday (6)
        assertEquals(6, PassEngine.weekday(today))
        for (d in today - 800..today + 800) assertEquals(ir.konkur.planner.m28.Jalali.weekIndex(LocalDate.ofEpochDay(d)), PassEngine.weekday(d))
        val j = ir.konkur.planner.m28.Jalali.of(LocalDate.ofEpochDay(today))
        assertEquals(listOf(1405, 10, 11), j.toList())
        // 1403 is a leap year (Esfand 30 exists), 1404 is not
        assertNotNull(ir.konkur.planner.m28.Jalali.parse("1403/12/30"))
        assertNull(ir.konkur.planner.m28.Jalali.parse("1404/12/30"))
        assertEquals(ir.konkur.planner.m28.Jalali.parse("1404/01/01")!!.toEpochDay(), ir.konkur.planner.m28.Jalali.parse("1403/12/30")!!.toEpochDay() + 1)
        // Persian digits are accepted
        assertEquals(ir.konkur.planner.m28.Jalali.parse("1406/04/11"), ir.konkur.planner.m28.Jalali.parse("۱۴۰۶/۰۴/۱۱"))
        // a plan crossing Nowruz keeps one day per date
        val p = gen(cfg(3, LocalDate.of(2027, 5, 1).toEpochDay()))
        assertEquals(p.days.size, p.days.map { it.day }.distinct().size)
        assertTrue(p.days.zipWithNext().all { (a, b) -> b.day == a.day + 1 })
    }

    @Test fun codec_roundTrip_andBrokenInput() {
        val d = PassData(
            cfg(3).copy(setupDone = true, levels = mapOf("ar" to -1), excludedLessons = setOf("lit3"), finals = mapOf("ar@12" to FinalCfg(today + 40, 12, 2), "lit@11" to FinalCfg(null, 11, null)), compress = Compress.ON, pacePercent = 130),
            PassState(
                done = mapOf("T:lit0" to DoneRec(today, "lit0", SKind.TEST, 15), "S:ar1:$today:1" to DoneRec(today, "ar1", SKind.STUDY, 30, finishes = true)),
                known = mapOf("eco1" to today), pins = mapOf("eco7" to today + 3), locks = setOf("eco7"), durations = mapOf("lit1" to 90),
                notBefore = mapOf("ar2" to today + 1), dayMinutes = mapOf(today + 2 to 0), ref = mapOf("lit0" to today + 1), missedLast = 2,
                frozen = FrozenDay(today, listOf(Session("S:lit0:$today:1", SKind.STUDY, today, 45, "lit0", "lit", 1, 2, false, true, false, 0))),
            ),
        )
        val back = PassCodec.decode(PassCodec.encode(d))
        assertEquals(d, back)
        // garbage never throws and falls back to defaults
        val broken = PassCodec.decode("v=1\nhours=1,2\npace=abc\ndone.x=zz\nfrozen.day=q\nfinal.ar=notaday,12,\n")
        assertEquals(PassConfig().weekdayMinutes, broken.config.weekdayMinutes)
        assertEquals(100, broken.config.pacePercent)
        assertTrue(broken.state.done.isEmpty())
        assertNull(broken.config.finals["ar"]?.day)
    }

    @Test fun table_parsesBundledAsset() {
        val f = listOf("src/main/assets/planner/konkur1406.json", "app/src/main/assets/planner/konkur1406.json").map { java.io.File(it) }.first { it.isFile }
        val t = KonkurTable.parse(f.readText())
        assertEquals(8, t.konkurCoefficients["fonoon"])
        assertEquals(2, t.konkurCoefficients["psychology"])
        assertEquals(Triple(17, 43, 40), t.recordsShare)
        assertNotNull(ir.konkur.planner.m28.Jalali.parse(t.konkur.jalali))
        assertFalse(KonkurTable.isConfirmed(t.konkur.status))
        val kh12 = t.finals.filter { it.session == "khordad" && it.grade == 12 && it.subjectId != null }
        assertTrue(kh12.size >= 9)
        assertTrue(kh12.all { ir.konkur.planner.m28.Jalali.parse(it.jalali) != null && !KonkurTable.isConfirmed(it.status) })
        assertTrue(t.finals.any { it.session == "dey" && KonkurTable.isConfirmed(it.status) })
    }
}
