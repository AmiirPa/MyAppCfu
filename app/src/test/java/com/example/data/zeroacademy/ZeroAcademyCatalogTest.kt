package com.example.data.zeroacademy

import com.example.ui.calm.Route
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ZeroAcademyCatalogTest {

    @Test
    fun allFiveRequestedSubjectsExistWithSixOrderedModulesEach() {
        val expectedIds = listOf("math", "fonoon", "arooz", "arabic", "english")
        assertEquals(expectedIds, ZeroTrack.entries.map { it.id })

        ZeroTrack.entries.forEach { track ->
            val mods = ZeroAcademyCatalog.modulesFor(track)
            assertEquals("${track.id} must have 6 modules", 6, mods.size)
            assertEquals(listOf(1, 2, 3, 4, 5, 6), mods.map { it.order })
        }
        assertEquals(30, ZeroAcademyCatalog.modules.size)
    }

    @Test
    fun everyModuleHasAbundantExamplesConceptStepsAndValidChecks() {
        val seenModuleIds = HashSet<String>()
        val seenExampleIds = HashSet<String>()

        ZeroAcademyCatalog.modules.forEach { mod ->
            assertTrue("Duplicate module id: ${mod.id}", seenModuleIds.add(mod.id))
            assertTrue("Blank title in ${mod.id}", mod.title.isNotBlank())
            assertTrue("Blank promise in ${mod.id}", mod.oneLinePromise.isNotBlank())
            assertTrue("Blank analogy in ${mod.id}", mod.everydayAnalogy.isNotBlank())
            assertTrue("Blank goldenRule in ${mod.id}", mod.goldenRule.isNotBlank())
            assertTrue("Blank commonMistake in ${mod.id}", mod.commonMistake.isNotBlank())

            assertTrue("${mod.id} needs >= 4 concept steps", mod.conceptSteps.size >= 4)
            mod.conceptSteps.forEach { step ->
                assertTrue("Step title blank in ${mod.id}", step.title.isNotBlank())
                assertTrue("Step explanation blank in ${mod.id}", step.explanation.isNotBlank())
            }

            assertTrue("${mod.id} needs >= 5 worked examples", mod.examples.size >= 5)
            mod.examples.forEach { ex ->
                assertTrue("Duplicate example id: ${ex.id}", seenExampleIds.add(ex.id))
                assertTrue("Blank levelTag in ${ex.id}", ex.levelTag.isNotBlank())
                assertTrue("Blank prompt in ${ex.id}", ex.prompt.isNotBlank())
                assertTrue("Blank takeaway in ${ex.id}", ex.takeaway.isNotBlank())
                assertTrue("${ex.id} needs >= 2 steps", ex.steps.size >= 2)
                ex.steps.forEach { s -> assertTrue("Blank step in ${ex.id}", s.isNotBlank()) }
            }

            assertTrue("${mod.id} needs >= 2 quick checks", mod.checks.size >= 2)
            mod.checks.forEach { chk ->
                assertTrue("Blank question in ${mod.id}", chk.question.isNotBlank())
                assertTrue("Blank explanation in ${mod.id}", chk.explanation.isNotBlank())
                assertTrue("Check needs >= 3 options in ${mod.id}", chk.options.size >= 3)
                assertTrue("Invalid correctIndex in ${mod.id}", chk.correctIndex in chk.options.indices)
            }
        }
    }

    @Test
    fun nextModuleAfterAndTrackLookupBehaveCorrectly() {
        ZeroTrack.entries.forEach { track ->
            assertEquals(track, ZeroTrack.fromId(track.id.uppercase()))
            val mods = ZeroAcademyCatalog.modulesFor(track)
            for (i in 0 until mods.lastIndex) {
                assertEquals(mods[i + 1], ZeroAcademyCatalog.nextModuleAfter(mods[i].id))
            }
            assertNull(ZeroAcademyCatalog.nextModuleAfter(mods.last().id))
            assertNotNull(ZeroAcademyCatalog.moduleById(mods.first().id))
        }
        assertEquals(ZeroTrack.MATH, ZeroTrack.fromId("unknown"))
        assertEquals(ZeroTrack.MATH, ZeroTrack.fromId(null))
    }

    @Test
    fun zeroAcademyRouteSurvivesEncodeDecodeRoundTrip() {
        val routes = buildList {
            add(Route.ZeroAcademy(null))
            ZeroTrack.entries.forEach { add(Route.ZeroAcademy(it.id)) }
        }
        routes.forEach { route ->
            assertEquals(route, Route.decode(Route.encode(route)))
        }
    }
}
