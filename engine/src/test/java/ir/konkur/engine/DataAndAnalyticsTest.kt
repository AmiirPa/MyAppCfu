package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

class DataAndAnalyticsTest {
    private val d = TestData.sample

    @Test fun dataLoads() {
        assertTrue(d.problems.toString(), d.problems.isEmpty())
        assertEquals(JalaliDate(1406, 5, 30), d.konkurDate)
        assertEquals(8.0, d.subjectById.getValue("literature").coefficient, 0.0)
        assertTrue(d.books.size >= 34)
        assertTrue(d.holidays.size > 20)
    }

    @Test fun standardsParsedFromRealFile() {
        val s = d.standards
        assertTrue(Level.entries.all { s.block(it).block in 40..90 })
        assertTrue(Level.entries.all { s.block(it).brk in 10..15 && s.block(it).longBreak in 20..30 })
        assertEquals(1.5, s.pacingMinutes("math"), 1e-9)
        assertEquals(0.8, s.pacingMinutes("history"), 1e-9)
        assertEquals(13.0, s.mpp("math", "riazi10", Level.MEDIUM), 1e-9)
        // user rule main 2026-12-03 21:14 (researched rates, standards.json «reading_rates_v9»): philosophy + logic 9.5′/page at
        // «از صفر», and no level reads slower than «از صفر» — the old medium logic value 11′ becomes 9.5′ (math medium stays 13 ≤ 14)
        assertEquals(9.5, s.mpp("philosophy_logic", "mantegh10", Level.MEDIUM), 1e-9)
        assertEquals(14.0, s.mpp("math", "riazi10", Level.ZERO), 1e-9)
        assertEquals(listOf(0, 1, 3, 7, 14, 30, 60), s.reviewIntervals)
        assertTrue(s.sources.size > 10)
    }

    @Test fun strategyParsed() {
        val st = d.strategy
        assertEquals(39, st.weeks.size)
        assertTrue(st.institutes.getValue("kanoon").size >= 20)
        assertTrue(st.lessonWeek.containsKey("riazi12:1"))
        val a = Assessment.spec(d)
        assertTrue(a.fromStrategy)
        assertEquals(6, a.subjects.size)
        assertTrue(a.subjects.all { it.questions.size == 10 })
        assertEquals(5, a.perSubjectItems.size)
    }

    @Test fun assessmentFromZero() {
        val spec = Assessment.spec(d)
        // everything wrong / «نمی‌دانم» in math, arabic, aruz; good answers in literature
        val diag = HashMap<String, Int?>()
        for (s in spec.subjects) for (q in s.questions) diag[q.id] = if (s.key == "literature") q.answerIndex else -1
        val self = spec.subjects.associate { s -> s.key to mapOf("sr_coverage" to "0", "sr_confidence" to "0", "sr_foundation" to "0") } +
                mapOf("history" to mapOf("sr_coverage" to "1", "sr_confidence" to "1"))
        val r = Assessment.evaluate(d, AssessmentAnswers(global = mapOf("g_hours_school" to "۴", "g_hours_free" to "8"), selfReport = self, diagnostic = diag))
        assertEquals(Level.ZERO, r.levels["math"])
        assertEquals(Level.ZERO, r.levels["arabic"])
        assertEquals(Level.ZERO, r.levels["english"])
        assertTrue("aroz" in r.zeroTopics)
        assertEquals(Level.WEAK, r.levels["history"])
        assertEquals(240, r.schoolDayMinutes)
        assertTrue(r.weakLessons.isNotEmpty())
        val p = Assessment.apply(UserProfile(), r)
        assertEquals(Level.ZERO, p.levelOf("math"))
        assertTrue(p.week.filter { !it.isOff }.all { it.studyMinutes == 240 })
        r.summary.forEach { assertFalse(it, Regex("[0-9]").containsMatchIn(it)) }
    }

    @Test fun analyticsAndWarnings() {
        val r = Plans.medium
        val day0 = Plans.start
        val logs = mutableListOf<StudyLog>()
        var progress = emptyMap<String, ItemProgress>(); var results = emptyMap<String, TestResult>()
        for (b in r.blocks.filter { it.epochDay in day0..(day0 + 6) }) for (po in b.portions) {
            val u = when {
                po.kind.isTest -> Replanner.apply(progress, results, po, TaskStatus.TESTED, b.epochDay, testsDone = po.tests, result = TestResult(((po.tests ?: 0) * 0.3).toInt(), ((po.tests ?: 0) * 0.5).toInt(), (po.tests ?: 0) - ((po.tests ?: 0) * 0.3).toInt() - ((po.tests ?: 0) * 0.5).toInt()), blockId = b.id, actualStart = b.start + 10)
                b.epochDay % 2 == 0L -> Replanner.apply(progress, results, po, TaskStatus.DONE, b.epochDay, blockId = b.id, actualStart = b.start)
                else -> Replanner.apply(progress, results, po, TaskStatus.NOT_DONE, b.epochDay)
            }
            progress = u.progress; results = u.testResults; logs += u.log
        }
        val w = Analytics.week(day0 + 3, r.blocks, logs, day0 + 6)
        assertTrue(w.plannedMinutes > 0 && w.doneMinutes > 0 && w.doneMinutes < w.plannedMinutes)
        assertEquals(7, w.daily.size)
        assertTrue(w.testsDone > 0 && w.accuracy!! < 0.4)
        assertTrue(w.lateStarts > 0)
        val m = Analytics.month(1405, 9, r.blocks, logs, day0 + 6)
        assertTrue(m.plannedMinutes >= w.plannedMinutes - Analytics.period(JalaliDate(1405, 10, 1).toEpochDay(), day0 + 6, r.blocks, logs).plannedMinutes)
        val warns = Analytics.warnings(r.blocks, logs, day0 + 6, r.subjectStatus)
        assertTrue(warns.isNotEmpty())
        assertTrue(warns.any { it.message.contains("دقت تست") })
        warns.forEach { assertFalse(it.message, Regex("[0-9]").containsMatchIn(it.message)) }
        assertTrue(Analytics.streak(r.blocks, logs, day0 + 6) >= 0)
        val ds = Analytics.day(day0, r.blocks, logs)
        assertTrue(ds.bySubject.isNotEmpty())
    }

    @Test fun faFormatting() {
        assertEquals("۰۷:۳۰", Fa.clock(450))
        assertEquals("۱ ساعت و ۲۰ دقیقه", Fa.duration(80))
        assertEquals("Lesson 1: Sense of Appreciation", Fa.text("Lesson 1: Sense of Appreciation"))
        assertEquals("عربی (۳)", Fa.text("عربی (3)"))
    }
}
