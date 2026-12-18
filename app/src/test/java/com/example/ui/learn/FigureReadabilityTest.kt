package com.example.ui.learn

import com.example.data.figures.LessonFigureRegistry
import com.example.data.figures.MiniSvg
import com.example.data.figures.SvgMotion
import com.example.data.figures.SvgTables
import com.example.data.figures.ArabicFigures1406
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** خوانایی شکل‌ها: جدول ۱۴ صیغه به نمای تصویری و جدول بومی تبدیل می‌شود، حلقه‌ها ایستا، شناسه بدون حرکتِ روی «ـ». */
class FigureReadabilityTest {
    @Test
    fun maziTable_becomesPictureAndNativeTable() {
        val fig = ArabicFigures1406.figures.first { it.id == "arabic0-00-paye-07-mazi-fig1" }
        val t = SvgTables.extractFor(fig.title, MiniSvg.parse(fig.svg))
        assertNotNull(t)
        assertEquals(14, t!!.rows.size)
        assertEquals(5, t.columnCount)
        val pic = SighaPictures.from(t)
        assertNotNull(pic)
        assertEquals("ماضی", pic!!.tense)
        assertEquals("ذَهَب", pic.stem)
        assertEquals(listOf(0, 0, 0, 1, 1, 1, 0, 0, 0, 1, 1, 1, 2, 2), pic.rows.map { it.gender })
        // هیچ متن جدول گم نمی‌شود: همهٔ ردیف‌ها شکل اصلی را دارند
        assertTrue(t.rows.all { r -> r.all { fig.svg.contains(it.split(' ').first()) } })
    }

    @Test
    fun tatweelMarks_areDroppedOnlyOnBareTatweel() {
        assertEquals("ـتْ", SvgMotion.cleanTatweelMarks("ـَتْ"))
        assertEquals("ـتَ", SvgMotion.cleanTatweelMarks("ـْتَ"))
        assertEquals("ـا", SvgMotion.cleanTatweelMarks("ـا"))
        assertEquals("بَـ", SvgMotion.cleanTatweelMarks("بَـ"))
        assertEquals("يَـ ... ـُ", SvgMotion.cleanTatweelMarks("يَـ ... ـُ"))
    }

    @Test
    fun loops_neverAutoPlay_andTablesReport() {
        assertEquals(52f, SvgMotion.loopValue("y", listOf(52f, 77f, 102f, 52f), -1))
        assertEquals(77f, SvgMotion.loopValue("y", listOf(52f, 77f, 102f, 52f), 1))
        assertEquals(52f, SvgMotion.loopValue("y", listOf(52f, 77f, 102f, 52f), 3))
        assertEquals(1f, SvgMotion.loopValue("opacity", listOf(1f, 0.15f, 1f), -1))
        assertEquals(0f, SvgMotion.loopValue("stroke-dashoffset", listOf(120f, 0f), -1))
        val all = LessonFigureRegistry.all
        var tables = 0; var loops = 0; var zoomed = 0
        val report = StringBuilder()
        for (f in all) {
            val doc = runCatching { MiniSvg.parse(f.svg) }.getOrNull() ?: continue
            if (SvgTables.extractFor(f.title, doc) != null) { tables++; report.appendLine("TABLE ${f.id} ${f.title}") }
            if (SvgMotion.countPositionalLoops(doc.root) > 0) loops++
            val rf = SvgMotion.readingFontSize(doc.root)
            if (rf != null && 14f * doc.width / rf > 330f) zoomed++
        }
        report.insert(0, "figures=${all.size} nativeTables=$tables tapStepFigures=$loops readableZoomFigures=$zoomed\n")
        println(report)
        runCatching { File("build/math-shots").apply { mkdirs() }.let { File(it, "figure-readability.txt").writeText(report.toString()) } }
        assertTrue(tables >= 8)
    }
}
