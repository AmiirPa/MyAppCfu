package com.example.data.zeroacademy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ZeroPlanAndConceptsIntegrityTest {

    @Test
    fun fivePillarPlan_coversEightWeeksFivePillarsAndValidLinks() {
        val steps = ZeroFivePillarPlanData.allSteps
        assertEquals(40, steps.size)
        assertEquals(steps.size, steps.map { it.id }.toSet().size)
        assertEquals(8, ZeroFivePillarPlanData.weeks.size)

        for (week in 1..8) {
            val weekSteps = ZeroFivePillarPlanData.stepsForWeek(week)
            assertEquals("week $week should have 5 pillars", 5, weekSteps.size)
            assertEquals(ZeroPillar.entries.toSet(), weekSteps.map { it.pillar }.toSet())
        }

        steps.forEach { step ->
            assertTrue("${step.id}: blank title", step.title.isNotBlank())
            assertTrue("${step.id}: blank goal", step.goal.isNotBlank())
            assertTrue("${step.id}: invalid minutes", step.estimatedMinutes in 10..60)
            assertTrue("${step.id}: needs actionItems", step.actionItems.size >= 2)
            assertNotNull("${step.id}: moduleId not found: ${step.moduleId}", ZeroAcademyCatalog.moduleById(step.moduleId))
            assertTrue("${step.id}: needs starterDrills", step.starterDrills.isNotEmpty())
            step.starterDrills.forEachIndexed { idx, q ->
                assertTrue("${step.id}#$idx: blank question", q.question.isNotBlank())
                assertEquals("${step.id}#$idx: must have 4 options", 4, q.options.size)
                assertEquals("${step.id}#$idx: options must be distinct", 4, q.options.toSet().size)
                assertTrue("${step.id}#$idx: invalid correctIndex", q.correctIndex in q.options.indices)
                assertTrue("${step.id}#$idx: blank explanation", q.explanation.isNotBlank())
            }
        }
    }

    @Test
    fun conceptBasics_coversThreeSubjectsWithValidVisualsAndPractices() {
        val lessons = ZeroConceptBasicsData.allLessons
        assertEquals(18, lessons.size)
        assertEquals(lessons.size, lessons.map { it.id }.toSet().size)

        ConceptSubject.entries.forEach { subj ->
            assertEquals("${subj.id} should have 6 lessons", 6, ZeroConceptBasicsData.lessonsFor(subj).size)
        }

        lessons.forEach { lesson ->
            assertTrue("${lesson.id}: blank title", lesson.title.isNotBlank())
            assertTrue("${lesson.id}: blank bigIdea", lesson.bigIdea.isNotBlank())
            assertTrue("${lesson.id}: blank plainStory", lesson.plainStory.isNotBlank())
            assertTrue("${lesson.id}: needs visualBoard items", lesson.visualBoard.size >= 3)
            assertTrue("${lesson.id}: needs tinySteps", lesson.tinySteps.size >= 3)
            assertTrue("${lesson.id}: blank commonTrap", lesson.commonTrap.isNotBlank())
            assertNotNull("${lesson.id}: nextModuleId not found: ${lesson.nextModuleId}", ZeroAcademyCatalog.moduleById(lesson.nextModuleId))
            assertTrue("${lesson.id}: needs 3 practice items", lesson.practice.size >= 3)
            lesson.practice.forEachIndexed { idx, q ->
                assertTrue("${lesson.id}#$idx: blank question", q.question.isNotBlank())
                assertEquals("${lesson.id}#$idx: must have 4 options", 4, q.options.size)
                assertEquals("${lesson.id}#$idx: options must be distinct", 4, q.options.toSet().size)
                assertTrue("${lesson.id}#$idx: invalid correctIndex", q.correctIndex in q.options.indices)
                assertTrue("${lesson.id}#$idx: blank explanation", q.explanation.isNotBlank())
            }
        }
    }
}
