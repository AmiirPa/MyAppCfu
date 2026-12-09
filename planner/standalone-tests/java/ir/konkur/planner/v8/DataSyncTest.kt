package ir.konkur.planner.v8

import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

/** v8b regression (audit «bundled data is stale»): app/app/data is a byte copy of the research data/ the engine is tested on */
class DataSyncTest {
    private val files = listOf("books.json", "exam.json", "holidays.json", "methodology.json", "standards.json", "exclusions.json", "strategy.json",
        "quotes.json.gz", "tips.json.gz", "methods.json", "feedback_lines.json", "retake_rules.json", "levels.json", "strategy_v4.json", "strategy_v5.json",
        "prereqs.json", "rampup.json", "prereqs_audit.json")

    @Test fun bundledDataMatchesResearchData() {
        val research = File("../../data")
        assumeTrue("research data/ not next to this checkout", research.isDirectory)
        for (f in files) {
            val a = File("data/$f"); val b = File(research, f)
            assertTrue("bundled $f missing", a.isFile)
            assertTrue("$f differs from data/$f", a.readBytes().contentEquals(b.readBytes()))
        }
    }

    @Test fun bundledDataHasNoPersonalStrings() {
        for (f in File("data").listFiles()!!.filter { it.name.endsWith(".json") }) {
            val s = f.readText()
            for (w in listOf("امیر", "هشترود", "شیخ‌بیگلو", "تیکمه")) assertFalse("${f.name} has $w", s.contains(w))
        }
    }
}
