package com.example.data.zeroacademy

import com.example.ui.calm.Route
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ZeroAcademyCatalogTest {

    @Test
    fun allSixteenTracksExistWithExpectedOrderedModules() {
        val expectedCounts = linkedMapOf(
            "math" to 10,
            "fonoon" to 10,
            "arooz" to 10,
            "arabic" to 10,
            "english" to 10,
            "philosophy" to 8,
            "sociology" to 8,
            "history" to 8,
            "geography" to 8,
            "psychology" to 8,
            "economics" to 8,
            "farsi" to 8,
            "dini" to 8,
            "farhangian" to 8,
            "social_identity" to 5,
            "general_humanities" to 5
        )
        assertEquals(expectedCounts.keys.toList(), ZeroTrack.entries.map { it.id })

        ZeroTrack.entries.forEach { track ->
            val expectedCount = expectedCounts.getValue(track.id)
            val mods = ZeroAcademyCatalog.modulesFor(track)
            assertEquals("${track.id} must have $expectedCount modules", expectedCount, mods.size)
            assertEquals((1..expectedCount).toList(), mods.map { it.order })
        }
        assertEquals(132, ZeroAcademyCatalog.modules.size)
        assertTrue(ZeroAcademyCatalog.totalExamplesCount >= 510)
    }

    @Test
    fun trackGroupsPartitionAllSixteenTracksWithoutOverlap() {
        val grouped = ZeroTrackGroup.entries.flatMap { ZeroAcademyCatalog.tracksIn(it) }
        assertEquals(ZeroTrack.entries.size, grouped.size)
        assertEquals(ZeroTrack.entries.toSet(), grouped.toSet())
    }

    @Test
    fun everyModuleHasAbundantExamplesConceptStepsAndValidChecks() {
        val seenModuleIds = HashSet<String>()
        val seenExampleIds = HashSet<String>()
        val coreTracks = setOf(
            ZeroTrack.MATH,
            ZeroTrack.FONOON,
            ZeroTrack.AROOZ,
            ZeroTrack.ARABIC,
            ZeroTrack.ENGLISH
        )

        ZeroAcademyCatalog.modules.forEach { mod ->
            assertTrue("Duplicate module id: ${mod.id}", seenModuleIds.add(mod.id))
            assertTrue("Blank title in ${mod.id}", mod.title.isNotBlank())
            assertTrue("Blank promise in ${mod.id}", mod.oneLinePromise.isNotBlank())
            assertTrue("Blank analogy in ${mod.id}", mod.everydayAnalogy.isNotBlank())
            assertTrue("Blank goldenRule in ${mod.id}", mod.goldenRule.isNotBlank())
            assertTrue("Blank commonMistake in ${mod.id}", mod.commonMistake.isNotBlank())
            assertTrue("estimatedMinutes must be > 0 in ${mod.id}", mod.estimatedMinutes > 0)

            val isNewModule = mod.track !in coreTracks || mod.order >= 7
            if (isNewModule) {
                assertTrue("New module ${mod.id} needs non-blank minusZeroStart", mod.minusZeroStart.isNotBlank())
                assertTrue("New module ${mod.id} needs non-empty cheatSheet", mod.cheatSheet.isNotEmpty())
                mod.cheatSheet.forEach { (trigger, action) ->
                    assertTrue("Blank cheatSheet trigger in ${mod.id}", trigger.isNotBlank())
                    assertTrue("Blank cheatSheet action in ${mod.id}", action.isNotBlank())
                }
            }

            // compact «منفی صفر» extension modules (ids ending in _zero) are short by design
            val compact = mod.id.endsWith("_zero")
            val minSteps = if (compact) 2 else 4
            val minExamples = if (compact) 1 else 5
            val minChecks = if (compact) 1 else 2
            assertTrue("${mod.id} needs >= $minSteps concept steps", mod.conceptSteps.size >= minSteps)
            mod.conceptSteps.forEach { step ->
                assertTrue("Step title blank in ${mod.id}", step.title.isNotBlank())
                assertTrue("Step explanation blank in ${mod.id}", step.explanation.isNotBlank())
            }

            assertTrue("${mod.id} needs >= $minExamples worked examples", mod.examples.size >= minExamples)
            mod.examples.forEach { ex ->
                assertTrue("Duplicate example id: ${ex.id}", seenExampleIds.add(ex.id))
                assertTrue("Blank levelTag in ${ex.id}", ex.levelTag.isNotBlank())
                assertTrue("Blank prompt in ${ex.id}", ex.prompt.isNotBlank())
                assertTrue("Blank takeaway in ${ex.id}", ex.takeaway.isNotBlank())
                assertTrue("${ex.id} needs >= 2 steps", ex.steps.size >= 2)
                ex.steps.forEach { s -> assertTrue("Blank step in ${ex.id}", s.isNotBlank()) }
            }

            assertTrue("${mod.id} needs >= $minChecks quick checks", mod.checks.size >= minChecks)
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

