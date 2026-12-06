package com.example.data.memorization

import com.example.data.curriculum.SubjectCatalog
import com.example.data.figures.MiniSvg
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class MemoBankTest {

    @Test
    fun idsAreUnique() {
        val dup = MemoBank.all.groupBy { it.id }.filterValues { it.size > 1 }.keys
        assertTrue("duplicate memo ids: $dup", dup.isEmpty())
    }

    @Test
    fun entriesAreComplete() {
        for (e in MemoBank.all) {
            assertTrue("blank title ${e.id}", e.title.isNotBlank())
            assertTrue("blank body ${e.id}", e.body.isNotBlank())
            assertTrue("bad book code ${e.id}", e.book.code.matches(Regex("[0-9]{4,6}[a-z]?")))
            assertTrue("bad grade ${e.id}", e.book.grade in 0..12)
            assertEquals("unknown subject ${e.book.subjectId} in ${e.id}", e.book.subjectId, SubjectCatalog.getSubjectById(e.book.subjectId).id)
        }
    }

    @Test
    fun oneTitlePerBookCode() {
        val bad = MemoBank.all.groupBy { it.book.code }.filterValues { list -> list.map { it.book }.distinct().size > 1 }.keys
        assertTrue("book code with different metadata: $bad", bad.isEmpty())
    }

    @Test
    fun everyFigureRenders() {
        for (e in MemoBank.all) {
            when (val f = e.figure) {
                null -> Unit
                is MemoSvgFigure -> try {
                    MiniSvg.parse(f.svg)
                } catch (t: Throwable) {
                    fail("svg of ${e.id} does not parse: ${t.message}")
                }
                is MemoTable -> {
                    assertTrue("empty table ${e.id}", f.headers.isNotEmpty() && f.rows.isNotEmpty())
                    f.rows.forEachIndexed { i, r -> assertEquals("table ${e.id} row $i columns", f.headers.size, r.size) }
                }
            }
        }
    }

    @Test
    fun builderOutputsParse() {
        val figs = listOf(
            MemoFig.timeline("t", listOf(TimePoint("a", 1.0), TimePoint("b", 5.0), TimePoint("c", 9.0))),
            MemoFig.eras("e", listOf(TimeSpan("الف", 0.0, 10.0), TimeSpan("ب", 5.0, 20.0, "info"))),
            MemoFig.numberLine("n", -3.0, 3.0, 1.0, listOf(Mark(1.0, "یک")), listOf(Interval(-1.0, 2.0, false, true))),
            MemoFig.graph("g", -3.0, 3.0, -2.0, 9.0, listOf(Curve.of("x²", -3.0, 3.0) { it * it }), listOf(PlotPoint(0.0, 0.0, "رأس"))),
            MemoFig.bars("b", listOf("الف", "ب"), listOf(3.0, 5.0)),
            MemoFig.pie("p", listOf("الف", "ب", "ج"), listOf(1.0, 2.0, 3.0)),
            MemoFig.venn2("v", "انسان", "حیوان", relation = "subset"),
            MemoFig.venn2("v2", "الف", "ب", "۱", "۲", "۳"),
            MemoFig.square("s", "هر الف ب است", "هیچ الف ب نیست", "بعضی الف ب است", "بعضی الف ب نیست"),
            MemoFig.meter("m", listOf(Syllable("تَ", false), Syllable("وا", true), Syllable("نا", true)), listOf("فعولن"), feetSizes = listOf(3)),
            MemoFig.flow("f", listOf("یک", "دو", "سه", "چهار")),
            MemoFig.cycle("c", listOf("یک", "دو", "سه")),
            MemoFig.tree("tr", "ریشه", listOf(TreeNode("الف", listOf("۱", "۲")), TreeNode("ب"))),
            MemoFig.bands("bd", listOf(Band("یک", "x"), Band("دو", tone = "info"))),
            MemoFig.mapSketch("map", listOf(MapRegion("تهران", 0.45, 0.3)))
        )
        figs.forEach { MiniSvg.parse(it.svg) }
    }
}
