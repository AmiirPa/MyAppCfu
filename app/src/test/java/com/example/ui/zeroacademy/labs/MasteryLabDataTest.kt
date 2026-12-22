package com.example.ui.zeroacademy.labs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MasteryLabDataTest {
    @Test
    fun allSevenTabsHaveUniqueIdsAndRoundTrip() {
        val tabs = MasteryLabTab.entries
        assertEquals(7, tabs.size)
        assertEquals(tabs.size, tabs.map { it.id }.distinct().size)
        tabs.forEach { tab ->
            assertEquals(tab, MasteryLabTab.fromId(tab.id))
        }
    }

    @Test
    fun arabicSighasAndGrammarDataAreComplete() {
        assertEquals((1..14).toList(), ArabicSighaLabData.cells.map { it.number })
        assertEquals(4, ArabicSighaLabData.taRadarRules.size)
        assertEquals(8, ArabicGrammarLabData.babs.size)
        assertEquals(4, ArabicGrammarLabData.nawaasekh.size)
        assertEquals(5, ArabicGrammarLabData.xrayRules.size)
    }

    @Test
    fun englishGrammarCoversTwelveStructures() {
        assertEquals(12, EnglishGrammarLabData.topics.size)
        EnglishGrammarLabData.topics.forEach { topic ->
            assertTrue(topic.formulaBlocks.isNotEmpty())
            assertTrue(topic.exampleEn.isNotBlank())
            assertTrue(topic.exampleFa.isNotBlank())
        }
    }

    @Test
    fun aroozMetersMatchSyllableAndPatternLengthsAndQafiehHasNineRules() {
        assertEquals(6, AroozQafiehLabData.meters.size)
        AroozQafiehLabData.meters.forEach { meter ->
            assertEquals("${meter.id} length mismatch", meter.syllables.size, meter.pattern.size)
            assertTrue(meter.verseText.isNotBlank())
        }
        assertEquals((1..9).toList(), AroozQafiehLabData.qafiehRules.map { it.number })
    }

    @Test
    fun samaeeDrillsHaveValidOptionIndices() {
        assertEquals(6, SamaeeEyeLabData.eyeMatrix.size)
        assertEquals(6, SamaeeEyeLabData.drills.size)
        SamaeeEyeLabData.drills.forEach { drill ->
            assertTrue(drill.options.size >= 3)
            assertTrue(drill.correctIndex in drill.options.indices)
        }
    }

    @Test
    fun economicsMathShortcutsProduceExactResults() {
        val (rev, cost, prof) = FastEconMath.profit(pricePerUnit = 50, units = 100, fixedCost = 1200, variableCostPerUnit = 20)
        assertEquals(5000, rev)
        assertEquals(3200, cost)
        assertEquals(1800, prof)

        assertEquals(25f, FastEconMath.inflationRatePercent(100f, 125f), 0.01f)
        assertEquals(20f, FastEconMath.purchasingPowerLossPercent(25f), 0.01f)
        assertEquals(20f, FastEconMath.unemploymentRatePercent(employed = 24, unemployed = 6), 0.01f)
        assertEquals(7, FastEconMath.mentalTricks.size)
    }

    @Test
    fun philosophyAndLogicLabDataIsComplete() {
        assertEquals(4, VennRelation.entries.size)
        assertEquals(4, PhilosophyVisualMode.entries.size)
        assertEquals(3, PhilosophyLabData.syllogisms.size)
        assertEquals(5, PhilosophyLabData.fallacies.size)
    }
}
