package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

/**
 * v8: one regression test per audit finding (notes/audit_final_list_40.txt + notes/audit_user_pasted_2026-12-02.txt).
 * Each test reproduces the reported situation on the real data and asserts the corrected behaviour.
 */
class V8AuditTest {
    private val v = V5
    private val rr by lazy { RetakeRules.parse(TestData.raw("retake_rules.json")) }
    private val nahaeiSettings by lazy { rr.applyTo(v.input.settings) }
    private val nahaeiPlan by lazy { v.planner.plan(v.input.copy(settings = nahaeiSettings)) }
    private fun examDays(s: PlanSettings) = s.finalExamDates.mapNotNull { (k, d) -> JalaliDate.parseOrNull(d)?.let { k to it.toEpochDay() } }.toMap()

    /** audit critical 1: a سرباز معلم day set to OFF / BUSY recursed Routine.forDay ↔ Planner.dayInfo until StackOverflowError */
    @Test fun sarbazOffOrBusyDayDoesNotRecurse() {
        for (t in listOf(DayType.OFF, DayType.BUSY)) {
            val inp = v.input.copy(horizonDays = 3, overrides = mapOf(v.start to DayOverride(dayType = t)))
            val info = v.planner.dayInfo(v.start, inp)
            val r = v.planner.plan(inp)
            println("sarbaz $t: budget ${info.budget}, windows ${info.windows.size}, blocks ${r.day(v.start).size}")
            assertTrue("$t day still plans something (floor never zero)", info.budget > 0)
        }
    }

    /** audit serious: تاریخ and جغرافیا share ONE Konkur coefficient (5); the sum must equal exam.json coefficients_total (38) */
    @Test fun historyGeographyShareOneCoefficient() {
        val sum = v.d.subjects.filter { it.konkurQuestions > 0 && !it.farhangianOnly }.sumOf { it.coefficient }
        val h = v.d.subjects.first { it.id == "history" }.coefficient
        val g = v.d.subjects.first { it.id == "geography" }.coefficient
        println("konkur coefficient sum $sum (history $h + geography $g)")
        assertEquals(38.0, sum, 0.01)
        assertEquals(5.0, h + g, 0.01)
    }

    /** audit serious: no نهایی work (تشریحی, شب امتحان, نهایی reading, −14/−3 review, mock final) for a book after its own exam */
    @Test fun nahaeiNeverAfterItsOwnExam() {
        val exam = examDays(nahaeiSettings)
        assertTrue("exam dates known for ${exam.size} books", exam.size >= 17)
        val bad = mutableListOf<String>()
        for (b in nahaeiPlan.blocks) for (p in b.portions) {
            val bid = p.bookId ?: p.itemId.substringAfter(':', "").takeIf { it in exam } ?: continue
            val ed = exam[bid] ?: continue
            val nahaeiWork = p.scope == Scope.NAHAEI || p.kind == TaskKind.TASHRIHI || p.kind == TaskKind.FINAL_PREP ||
                p.itemId.startsWith("dt:") || p.itemId.startsWith("fx:") || p.itemId.startsWith("rv")
            if (nahaeiWork && b.epochDay >= ed) bad += "${Fa.date(b.epochDay)} ${p.itemId} (exam ${Fa.date(ed)})"
        }
        println("nahaei after exam: ${bad.size} ${bad.take(8)}")
        assertTrue("نهایی work on/after its exam: ${bad.take(5)}", bad.isEmpty())
    }

    /** audit serious: an exam day was planned like a normal day (177–440′, a block at 07:30). Now: nothing before 11:00, ≤ 120′ */
    @Test fun examDayIsLight() {
        val exam = examDays(nahaeiSettings).values.toSet()
        val viol = mutableListOf<String>()
        for (d in exam) {
            val bs = nahaeiPlan.day(d).filter { !it.optional }
            val mins = bs.sumOf { it.minutes }
            val early = bs.filter { it.start < EXAM_DAY_FIRST_MINUTE }
            if (mins > EXAM_DAY_MAX_MINUTES || early.isNotEmpty()) viol += "${Fa.date(d)} $mins′ first ${bs.minOfOrNull { it.start }?.let { Fa.clock(it) }}"
        }
        println("exam days ${exam.size}, violations ${viol.size}: ${viol.take(6)}")
        assertTrue("exam days too heavy: $viol", viol.isEmpty())
    }

    /** audit critical 2: «ناقص» kept the whole fraction / pages on the remainder → progress counted twice, pages skipped */
    @Test fun partialRemainderIsNotCountedTwice() {
        val inp = v.input.copy(horizonDays = 21)
        val plan = v.planner.plan(inp)
        val b = plan.blocks.first { bl -> bl.portions.any { it.kind == TaskKind.READ_TEXTBOOK && it.pages.size >= 4 && it.itemId.startsWith("rd:") } }
        val p0 = b.portions.first { it.kind == TaskKind.READ_TEXTBOOK && it.pages.size >= 4 && it.itemId.startsWith("rd:") }
        val r = DayFlow.markUnfinished(v.planner, inp, b.epochDay, b.start + b.minutes / 2, plan.blocks, b.id, 0.5, emptyMap())
        val afterHalf = r.progress?.get(p0.itemId)?.done ?: 0.0
        val rem = (r.blocks + r.moved.mapNotNull { null }).flatMap { it.portions }.firstOrNull { it.itemId == p0.itemId && it !== p0 && (it.fraction < p0.fraction - 1e-9) }
            ?: r.blocks.filter { it.id.endsWith("-r") }.flatMap { it.portions }.firstOrNull { it.itemId == p0.itemId }
        println("portion ${p0.itemId} fraction ${p0.fraction} pages ${p0.pages}; after 50% done=$afterHalf; remainder=${rem?.fraction} pages ${rem?.pages}")
        assertNotNull("remainder exists", rem)
        assertEquals("half done", p0.fraction * 0.5, afterHalf, 1e-6)
        assertEquals("remainder carries only the other half", p0.fraction * 0.5, rem!!.fraction, 1e-6)
        assertEquals("remainder starts where the reading stopped", p0.pages.drop(p0.pages.size / 2), rem.pages)
        val from = Fa.digits("${rem.pages.first()} تا ${p0.pages.last()}")
        println("remainder text: ${rem.detail}")
        assertTrue("remainder text names the unread pages ($from): ${rem.detail}", rem.detail.contains(from))
        // finishing the remainder completes the item exactly once
        val after = Replanner.apply(r.progress!!, emptyMap(), rem, TaskStatus.DONE, b.epochDay).progress[p0.itemId]!!.done
        assertEquals(p0.fraction, after, 1e-6)
    }

    /** audit: pausing in the middle of a block must split the portions too (both halves done = done once) */
    @Test fun pauseSplitIsNotCountedTwice() {
        val inp = v.input.copy(horizonDays = 7)
        val plan = v.planner.plan(inp)
        val b = plan.blocks.first { bl -> bl.minutes >= 20 && bl.portions.any { it.kind == TaskKind.READ_TEXTBOOK } }
        val r = DayFlow.pausePlan(v.planner, inp, b.epochDay, plan.blocks, b.start + b.minutes / 2, 30)
        var prog = emptyMap<String, ItemProgress>()
        val parts = r.blocks.filter { it.id == b.id || it.id.startsWith(b.id + "-") } + r.moved.mapNotNull { null }
        for (bl in parts) for (p in bl.portions) prog = Replanner.apply(prog, emptyMap(), p, TaskStatus.DONE, b.epochDay).progress
        for (p in b.portions) println("pause ${p.itemId}: whole ${p.fraction} → both halves done ${prog[p.itemId]?.done}")
        for (p in b.portions) assertEquals("${p.itemId}", p.fraction, prog[p.itemId]?.done ?: 0.0, 1e-6)
    }

    /** audit serious: PaceTracker replaced the factor with actual ÷ planned of an already-scaled plan → √1.5 ≈ 1.22 */
    @Test fun paceFactorConvergesToTheRealPace() {
        val base = 4.0 // planned minutes per page without a pace factor
        val logs = mutableListOf<StudyLog>()
        var factor = 1.0
        for (k in 0 until 30) {
            val pages = 5
            val planned = (base * factor * pages).toInt()
            val actual = (base * 1.5 * pages).toInt() // the student really needs 1.5 × the planned time
            logs += StudyLog(v.start + k, "rd:x$k", "history", TaskKind.READ_TEXTBOOK, TaskStatus.DONE, planned, actual, 100, pages, pages)
            factor = PaceTracker.paceFactors(PaceTracker.compute(logs))["history"] ?: 1.0
        }
        println("pace factor after 30 logs: $factor")
        assertEquals(1.5, factor, 0.06)
    }

    /** audit serious: PassReport ignored finished work (18 % → 0 % after ticking lessons off) */
    @Test fun passReportCountsFinishedWork() {
        val r0 = nahaeiPlan
        val rows0 = PassReport.of(r0, v.d)
        val sid = rows0.first { it.passesByFinals > 0.0 || it.passesByKonkur > 0.0 }.subjectId
        // mark the first pass of that subject done
        val done = r0.catalog.filter { it.subjectId == sid && it.kind == TaskKind.READ_TEXTBOOK && it.id.startsWith("rd:") && it.pass == 1 }
            .associate { it.id to ItemProgress(1.0, v.start) }
        val r1 = v.planner.plan(v.input.copy(settings = nahaeiSettings, progress = done))
        val before = rows0.first { it.subjectId == sid }
        val after = PassReport.of(r1, v.d, progress = done).first { it.subjectId == sid }
        println("pass report $sid before ${before.passesByKonkur} after ticking pass 1 done ${after.passesByKonkur}")
        assertTrue("finished pass counts: ${after.passesByKonkur} ≥ 1", after.passesByKonkur >= 1.0 - 1e-6)
    }

    /** audit serious (Assessment): unanswered questions counted as wrong — 2 of 2 right gave 10 % and «از صفر» */
    @Test fun unansweredQuestionsAreNotWrong() {
        val spec = Assessment.spec(v.d)
        val s = spec.subjects.first { it.questions.size >= 3 }
        val two = s.questions.take(2).associate { it.id to it.answerIndex as Int? }
        val res = Assessment.evaluate(v.d, AssessmentAnswers(diagnostic = two), spec)
        val sc = res.scores.first { it.key == s.key }
        println("assessment ${s.key}: 2/2 answered right → diag ${sc.diagPercent} level ${sc.level}")
        assertEquals(100.0, sc.diagPercent ?: 0.0, 0.01)
        assertNotEquals(Level.ZERO, sc.level)
        assertTrue("2 answers alone never claim more than «متوسط»: ${sc.level}", sc.level.ordinal <= Level.MEDIUM.ordinal)
        // nothing answered and no self report → the subject keeps the self-declared level (no score row)
        val none = Assessment.evaluate(v.d, AssessmentAnswers(), spec)
        assertTrue("no invented score for unanswered subject", none.scores.none { it.key == s.key && it.diagPercent == null && it.selfPercent == null })
    }

    companion object {
        const val EXAM_DAY_FIRST_MINUTE = 11 * 60
        const val EXAM_DAY_MAX_MINUTES = 120
    }
}
