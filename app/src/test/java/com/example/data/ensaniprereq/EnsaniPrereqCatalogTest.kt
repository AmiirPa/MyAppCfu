package com.example.data.ensaniprereq

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EnsaniPrereqCatalogTest {

    @Test
    fun stagesAreStrictlyOrderedAndCoverAllThreePhases() {
        val stages = EnsaniPrereqCatalog.stages
        assertEquals(11, stages.size)
        assertEquals((1..11).toList(), stages.map { it.order })
        assertEquals(stages.size, stages.map { it.id }.toSet().size)

        PrereqPhase.entries.forEach { phase ->
            assertTrue("Phase ${phase.id} must have at least one stage", stages.any { it.phase == phase })
        }
    }

    @Test
    fun everyTopicHasCleanContentAndValidSelfCheck() {
        val allTopics = EnsaniPrereqCatalog.stages.flatMap { it.topics }
        assertTrue("Expected at least 35 thorough micro-topics", allTopics.size >= 35)
        assertEquals(allTopics.size, allTopics.map { it.id }.toSet().size)

        allTopics.forEach { t ->
            assertTrue("Blank title in ${t.id}", t.title.isNotBlank())
            assertTrue("Blank explanation in ${t.id}", t.simpleExplanation.isNotBlank())
            assertTrue("Blank formula in ${t.id}", t.goldenFormula.isNotBlank())
            assertTrue("Need worked example steps in ${t.id}", t.workedExampleSteps.isNotEmpty())
            assertTrue("Check must have 4 options in ${t.id}", t.checkOptions.size == 4)
            assertTrue("Invalid correct index in ${t.id}", t.checkCorrectIndex in t.checkOptions.indices)
            assertTrue("Raw markdown found in ${t.id}", !t.simpleExplanation.contains("**") && !t.commonTrap.contains("**"))
        }
    }

    @Test
    fun startPlan14DaysAndNavigationLookupsAreConsistent() {
        val plan = EnsaniPrereqCatalog.startPlan14Days
        assertEquals(14, plan.size)
        assertEquals((1..14).toList(), plan.map { it.day })

        plan.forEach { day ->
            assertTrue("Day ${day.day} must reference at least one stage", day.stageOrders.isNotEmpty())
            day.stageOrders.forEach { order ->
                assertNotNull("Missing stage order $order referenced by day ${day.day}", EnsaniPrereqCatalog.stageByOrder(order))
            }
        }

        val first = EnsaniPrereqCatalog.stages.first()
        val second = EnsaniPrereqCatalog.nextStageAfter(first.id)
        assertNotNull(second)
        assertEquals(2, second!!.order)
    }
}
