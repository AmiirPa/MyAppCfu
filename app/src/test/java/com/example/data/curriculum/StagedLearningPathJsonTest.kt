package com.example.data.curriculum

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * crash-jank-fix: فایل JSON «مسیر مرحله‌ای» (assets) باید بی‌خطا و کامل خوانده شود و کلیدهای
 * LazyColumn صفحهٔ آن (StagedPathScreen: phase_<subject>_<n> و st_<subject>_<id>) یکتا باشند؛
 * کلید تکراری در LazyColumn خرابی (IllegalArgumentException) است. Robolectric برای org.json.
 */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class StagedLearningPathJsonTest {

    private fun assetText(): String {
        val name = StagedLearningPathRepository.JSON_ASSET_FILE_NAME
        val candidates = listOf(File("src/main/assets/$name"), File("app/src/main/assets/$name"))
        val f = candidates.firstOrNull { it.exists() } ?: error("asset $name not found from ${File(".").absolutePath}")
        return f.readText(Charsets.UTF_8)
    }

    @Test
    fun json_asset_parses_completely() {
        val raw = org.json.JSONObject(assetText())
        val subjects = raw.getJSONArray("subjects")
        val parsed = StagedLearningPathRepository.parseJsonCurriculum(assetText())
        assertEquals("every subject in the JSON must parse (no silent fallback)", subjects.length(), parsed.size)
        for (i in 0 until subjects.length()) {
            val so = subjects.getJSONObject(i)
            val p = parsed[i]
            assertEquals(so.getString("subjectId"), p.subjectId)
            val phases = so.getJSONArray("phases")
            assertEquals(phases.length(), p.phases.size)
            for (j in 0 until phases.length()) {
                assertEquals(phases.getJSONObject(j).getJSONArray("stations").length(), p.phases[j].stations.size)
            }
            assertTrue("${p.subjectId} has stations", p.phases.sumOf { it.stations.size } > 0)
        }
    }

    @Test
    fun staged_screen_lazy_keys_are_unique() {
        val parsed = StagedLearningPathRepository.parseJsonCurriculum(assetText())
        assertTrue(parsed.isNotEmpty())
        assertEquals("subject chips", parsed.size, parsed.map { it.subjectId }.toSet().size)
        for (p in parsed) {
            val keys = ArrayList<String>()
            keys += "chips"
            keys += "summary_${p.subjectId}"
            for (ph in p.phases) {
                keys += "phase_${p.subjectId}_${ph.phaseNumber}"
                for (st in ph.stations) keys += "st_${p.subjectId}_${st.id}"
            }
            val dup = keys.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
            assertTrue("duplicate LazyColumn keys in ${p.subjectId}: $dup", dup.isEmpty())
        }
    }

    @Test
    fun malformed_json_never_throws() {
        assertTrue(StagedLearningPathRepository.parseJsonCurriculum("{ not json").isEmpty())
        assertTrue(StagedLearningPathRepository.parseJsonCurriculum("{\"subjects\": [{\"subjectId\": 1}]}").isEmpty())
    }
}
