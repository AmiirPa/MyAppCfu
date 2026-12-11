package com.example.ui.calm

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/** نمودار جریانی گام‌ها: «A → B؛ C → D» دو زنجیرهٔ جداست؛ توضیح بلند بعد از «؛» همان گره می‌ماند. */
class FlowDiagramParseTest {
    private val syllables = """مصوت‌ها و هجاها
۶ مصوت داریم → ۳ مصوت کوتاه (اَ، اِ، اُ) و ۳ مصوت بلند (آ، او، ای)
هجا یعنی یک تکه از کلمه → هر هجا دقیقاً یک مصوت دارد
«مادر» دو هجا دارد → «ما» و «در»
«کتاب» دو هجا دارد → «کِ» و «تاب»؛ «مدرسه» سه هجا دارد → «مَدْ» و «رَ» و «سِه»
مثال: کلمه «دبستان» را بخش کن → «دَ» و «بِس» و «تان»
نتیجه: خواندن یعنی هجا به هجا خواندن؛ هر هجا را جدا بخوان و به هم بچسبان"""

    @Test fun parallelChainsAreSplit() {
        val d = assertNotNullAndGet(parseFlowDiagram(syllables))
        assertEquals("مصوت‌ها و هجاها", d.title)
        val chains = d.lines.map { it.nodes }
        assertEquals(listOf("«کتاب» دو هجا دارد", "«کِ» و «تاب»"), chains[3])
        assertEquals(listOf("«مدرسه» سه هجا دارد", "«مَدْ» و «رَ» و «سِه»"), chains[4])
        assertEquals("مثال", d.lines[5].label)
        // a result line with «؛» but no arrows stays one node
        assertEquals("نتیجه", d.lines[6].label)
        assertEquals(1, d.lines[6].nodes.size)
        // no node ever holds «X؛ Y» glued from two chains
        assertEquals(0, d.lines.flatMap { it.nodes }.count { it.contains("تاب»؛") })
    }

    @Test fun longElaborationAfterSemicolonStaysInItsNode() {
        val t = "چرا این دو را جدا می‌کنند؟ → چون قیمت‌ها هر سال بالا می‌روند؛ اگر فقط قیمت امسال را ببینی، فکر می‌کنی تولید خیلی زیاد شده → تولید واقعی"
        assertEquals(1, splitParallelChains(t).size)
        assertEquals(3, splitParallelChains(t).single().size)
    }

    @Test fun shortParallelPairs() {
        assertEquals(listOf(listOf("هجای کوتاه", "صدای کوتاه"), listOf("هجای بلند", "صدای کشیده")),
            splitParallelChains("هجای کوتاه → صدای کوتاه؛ هجای بلند → صدای کشیده"))
        assertEquals(listOf(listOf("A")), splitParallelChains("A →"))
    }

    private fun <T> assertNotNullAndGet(v: T?): T { assertNotNull(v); return v!! }
}
