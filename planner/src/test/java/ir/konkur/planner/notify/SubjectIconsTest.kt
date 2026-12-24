package ir.konkur.planner.notify

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class SubjectIconsTest {
    /** every subject of the planner's books.json (konkur_subject and the book-id prefixes) has its own glyph */
    @Test fun everySubjectHasItsOwnGlyph() {
        val subjects = listOf("arabic", "economy", "geography", "history", "literature", "math", "philosophy_logic", "psychology", "sociology",
            "dini", "english", "farsi", "negaresh", "salamat", "talim_tarbiat", "hoosh_moallemi")
        subjects.forEach { assertNotEquals(it, "book", SubjectIcons.key(it)) }
        val books = listOf("dini10", "english11", "farsi12", "negaresh11", "salamat12", "arabi10", "eqtesad10", "joghrafi11", "tarikh12", "fonoon10",
            "riazi11", "falsafe12", "mantegh10", "ravan11", "jameeh12")
        books.forEach { assertNotEquals(it, "book", SubjectIcons.key(it)) }
        assertEquals("coins", SubjectIcons.key("economy"))
        assertEquals("coins", SubjectIcons.key("eqtesad10"))
        assertEquals("book", SubjectIcons.key("something_new"))
        assertEquals("book", SubjectIcons.key(null))
    }

    /** the subject wins over the kind of work: an economy analysis is the coin, a mock exam without a subject the stopwatch */
    @Test fun subjectBeforeActivity() {
        assertEquals("coins", SubjectIcons.forCard("economy", "test"))
        assertEquals("exam", SubjectIcons.forCard(null, "exam"))
        assertEquals("exam", SubjectIcons.forCard("all", "exam"))
        assertEquals("cup", SubjectIcons.forCard("break", null))
    }

    /** the app's own subject ids (CalmSvgIcons / SubjectCatalog) each have a real glyph, and every glyph exists as a vector */
    @Test fun appSubjectsAndActivitiesHaveVectorGlyphs() {
        val app = listOf("math", "economics", "fonoon", "arooz", "arabic", "history", "history_geo", "geography", "social_studies", "sociology",
            "social_psych_econ", "philosophy", "logic", "psychology", "tafakkor", "farsi", "dini", "payam", "hedyeh", "quran", "english", "negaresh",
            "honar", "social_identity", "defa", "general_humanities", "media_environment", "karfan", "farhangian", "study_methods", "science",
            "physics", "chemistry", "biology", "geometry")
        app.forEach { assertNotEquals(it, "book", SubjectIcons.key(it)) }
        assertEquals("puzzle", SubjectIcons.key("hoosh_moallemi"))
        listOf("test", "review", "break", "bed", "wake", "lights_out", "plan", "backlog", "pause").forEach { assertNotEquals(it, null, SubjectIcons.activity(it)) }
        SubjectIcons.GLYPHS.forEach { org.junit.Assert.assertTrue(it, it in GlyphRes.KEYS) }
    }

    /** every kind of work (engine TaskKind) has a vector glyph; kinds that are different work never share one */
    @Test fun everyTaskKindHasItsOwnGlyph() {
        val g = ir.konkur.engine.TaskKind.values().associateWith { SubjectIcons.activity(it.name.lowercase()) }
        g.forEach { (k, v) -> org.junit.Assert.assertNotNull(k.name, v); org.junit.Assert.assertTrue(k.name, v!! in GlyphRes.KEYS) }
        // only the same work under two names shares a glyph (تست تألیفی/تست = test, آزمون جامع = exam)
        val shared = g.values.groupingBy { it }.eachCount().filter { it.value > 1 }.keys
        org.junit.Assert.assertTrue("shared: $shared", shared.isEmpty())
        listOf("commute", "rest", "mock").forEach { assertNotEquals(it, null, SubjectIcons.activity(it)) }
    }
}
