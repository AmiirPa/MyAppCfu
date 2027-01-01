package com.example.ui.fullpass

import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.planner.fullpass.KonkurTable
import com.example.planner.fullpass.PassConfig
import com.example.planner.fullpass.PassData
import com.example.planner.fullpass.PassEngine
import com.example.planner.fullpass.PassState
import com.example.planner.fullpass.SKind
import com.example.ui.KonkoorUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * v78.5: the planner on the app's real syllabus (every konkur subject and book) and the bundled dates table: the full
 * pass covers every included lesson exactly once before the target when the hours allow it, finals from the table get
 * their deadlines, and the old hourly planner's data migrates. Also measures generation time (it runs on a background
 * thread in the app; the keypad phone is several times slower than this JVM).
 */
class PassRealContentTest {
    private val table: KonkurTable by lazy {
        val f = listOf("src/main/assets/planner/konkur1406.json", "app/src/main/assets/planner/konkur1406.json").map { java.io.File(it) }.first { it.isFile }
        KonkurTable.parse(f.readText())
    }
    private val content: PassContent by lazy {
        PassContent.build(KonkoorUiState(allLessons = FlashcardAndQuizBank.allLessons, allFlashcards = FlashcardAndQuizBank.flashcards, allQuizQuestions = FlashcardAndQuizBank.quizQuestions), table)
    }
    private val today = LocalDate.of(2027, 1, 1).toEpochDay()
    private val exam get() = parseJalali(table.konkur.jalali)!!

    @Test fun realSyllabus_fullPass_withFinals() {
        val c = content
        println("PASS-REAL subjects=${c.subjects.map { "${it.id}:${it.coefficient}" }} lessons=${c.lessons.size} zero=${c.lessons.count { it.zero }} withQuestions=${c.lessons.count { it.questions > 0 }}")
        assertTrue(c.subjects.any { it.id == "fonoon" && it.coefficient == 8 })
        assertTrue(c.subjects.any { it.id == "farsi" && it.coefficient == 0 })
        val finals = finalsFromTable(table, "khordad", setOf(11, 12), c.subjects.map { it.id })
        assertTrue(finals.size >= 15)
        for (hours in listOf(4, 6, 8)) {
            val cfg = PassConfig(setupDone = true, examDay = exam, weekdayMinutes = List(7) { hours * 60 }, finals = finals)
            val t0 = System.nanoTime()
            val p = PassEngine.generate(PassEngine.Input(c.lessons, c.subjects, PassData(cfg, PassState()), emptyMap(), today))
            val ms = (System.nanoTime() - t0) / 1_000_000
            println("PASS-REAL hours=$hours ms=$ms total=${p.lessonsTotal} feasible=${p.feasibility.feasible} req=${p.feasibility.requiredMinutes} avail=${p.feasibility.availableToExam} needWeekly=${p.feasibility.neededWeeklyMinutes} finish=${p.projectedFinish?.let { jalaliText(it) }} target=${jalaliText(p.targetDay)} share=${p.reviewShare} strict=${p.strictFallback} unplaced=${p.unplaced}")
            p.warnings.forEach { println("  WARN ${it.severity} ${it.text}") }
            if (p.feasibility.feasible) {
                val included = c.lessons.filter { PassEngine.isIncluded(it, c.subjectById[it.subjectId], cfg) }
                val sessions = p.days.flatMap { it.sessions }
                included.forEach { l ->
                    assertEquals(l.id, 1, sessions.count { it.lessonId == l.id && it.finishesLesson })
                    assertEquals(l.id, 1, sessions.count { it.key == "T:${l.id}" })
                    assertTrue(l.id, p.finishOf[l.id]!! <= p.targetDay)
                }
                // each final subject's lessons end before its فرجه
                PassEngine.finalWindows(cfg).forEach { w ->
                    val dl = PassEngine.finalDeadline(w, today) ?: return@forEach
                    included.filter { it.subjectId == w.subjectId && PassEngine.lessonInFinal(it, w.grade) }.forEach { l -> assertTrue("${l.id} ${w.subjectId}", p.finishOf[l.id]!! <= dl) }
                }
                assertTrue(p.days.filter { d -> d.sessions.none { it.pinned } }.all { it.planned <= it.capacity })
            } else {
                assertTrue(p.feasibility.neededWeeklyMinutes > hours * 60 * 7 || p.feasibility.neededWeeklyMinutes < 0)
            }
        }
    }

    @Test fun oldPlannerData_migrates() {
        val c = content
        val lid = c.lessons.first { !it.zero }.id
        val lid2 = c.lessons.filter { !it.zero }[1].id
        val old = ir.konkur.planner.m28.PlannerData(
            config = ir.konkur.planner.m28.PlannerConfig(setupDone = true, examDate = "1406/04/20", levels = mapOf(c.subjects.first().id to -1, "unknown" to 1)),
            log = mapOf(
                "les:$lid:1of1" to ir.konkur.planner.m28.LogEntry("les:$lid:1of1", today - 2, 40, 40, ir.konkur.planner.m28.LogStatus.DONE),
                "les:$lid2:1of2" to ir.konkur.planner.m28.LogEntry("les:$lid2:1of2", today - 1, 30, 30, ir.konkur.planner.m28.LogStatus.DONE),
                "lt:$lid" to ir.konkur.planner.m28.LogEntry("lt:$lid", today - 2, 15, 15, ir.konkur.planner.m28.LogStatus.DONE),
                "les:nope:1of1" to ir.konkur.planner.m28.LogEntry("les:nope:1of1", today - 2, 40, 40, ir.konkur.planner.m28.LogStatus.DONE),
            ),
        )
        val d = PassMigration.fromOld(old, c, exam)
        assertEquals(parseJalali("1406/04/20"), d.config.examDay)
        assertTrue(!d.config.examFromTable)
        assertTrue(d.config.weekdayMinutes.sum() > 0)
        assertEquals(mapOf(c.subjects.first().id to -1), d.config.levels)
        assertEquals(today - 2, d.state.known[lid])
        assertEquals(30, d.state.done.values.single { it.lessonId == lid2 }.minutes)
        assertTrue(d.state.done.containsKey("T:$lid"))
        assertTrue(d.state.done.values.none { it.lessonId == "nope" })
        // and it generates without crashing
        val p = PassEngine.generate(PassEngine.Input(c.lessons, c.subjects, d.copy(config = d.config.copy(setupDone = true)), emptyMap(), today))
        assertTrue(p.lessonsDone >= 1)
        assertTrue(p.days.flatMap { it.sessions }.none { it.lessonId == lid && it.kind == SKind.STUDY })
    }
}
