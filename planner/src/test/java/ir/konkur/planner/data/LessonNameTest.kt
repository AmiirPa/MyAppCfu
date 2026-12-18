package ir.konkur.planner.data

import ir.konkur.engine.Portion
import ir.konkur.engine.TaskKind
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LessonNameTest {
    private fun p(title: String, n: Int? = 1) = Portion("rd:eqtesad10:1:1", TaskKind.READ_TEXTBOOK, "economy", title, "", 30, 1.0, lessonN = n)

    @After fun reset() { LessonName.hostTitle = null }

    @Test fun textbookTitleFromThePortion() {
        assertEquals("کسب و کار و کارآفرینی", LessonName.fromTitle("اقتصاد — درس ۱: کسب و کار و کارآفرینی — مطالعه"))
        assertEquals(" درس ۱: کسب و کار و کارآفرینی", LessonName.label(p("اقتصاد — درس ۱: کسب و کار و کارآفرینی — مطالعه")))
        assertEquals(" درس ۱", LessonName.label(p("اقتصاد — درس ۱")))
        assertEquals("", LessonName.label(p("آزمون جامع", null)))
        assertNull(LessonName.fromTitle("آزمون جامع"))
    }

    @Test fun hostNameWinsAndIsCleaned() {
        LessonName.hostTitle = { "درس ۱ دین ۱ (دهم): هدف زندگی" }
        assertEquals("هدف زندگی", LessonName.of(p("دین و زندگی — درس ۱: هدف زندگی")))
        LessonName.hostTitle = { null }
        assertEquals("کسب و کار و کارآفرینی", LessonName.of(p("اقتصاد — درس ۱: کسب و کار و کارآفرینی")))
    }
}
