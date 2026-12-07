package com.example.ui.calm.art

import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.Grade
import com.example.data.curriculum.SubjectCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** هویت بصری کتاب‌ها و درس‌ها: قطعی، یکتا برای هر کتاب، و متنوع برای درس‌ها. */
class BookArtSpecTest {

    private val grades = listOf(Grade.G10, Grade.G11, Grade.G12)

    @Test
    fun every_book_has_its_own_palette() {
        val specs = SubjectCatalog.subjects.flatMap { s -> grades.map { g -> bookArtSpec(s.id, g) } }
        val palettes = specs.map { Triple(it.c0, it.c1, it.c2) }.toSet()
        assertEquals("each subject × grade cover must have a distinct palette", specs.size, palettes.size)
    }

    @Test
    fun grades_change_composition_and_logic_has_its_own_motif() {
        assertEquals(BookMotif.LOGIC, bookArtSpec("philosophy", Grade.G10).motif)
        assertEquals(BookMotif.COSMOS, bookArtSpec("philosophy", Grade.G12).motif)
        assertEquals(listOf(0, 1, 2), grades.map { bookArtSpec("math", it).variant })
        assertEquals(BookMotif.GIRIH, bookArtSpec("farsi", Grade.G11).motif)
        assertEquals(BookMotif.ARABESQUE, bookArtSpec("arabic", Grade.G12).motif)
    }

    @Test
    fun lesson_art_is_deterministic_and_varied() {
        val lessons = FlashcardAndQuizBank.allLessons.take(600)
        assertTrue(lessons.isNotEmpty())
        val specs = lessons.map { lessonArtSpec(it) }
        specs.forEach { assertTrue(it.composition in 0..3) }
        // همان درس همیشه همان تصویر را می‌گیرد (حتی بدون کش)
        val again = lessons.map { lessonArtSpec(it) }
        assertEquals(specs, again)
        val distinct = specs.map { it.seed }.toSet().size
        assertTrue("lesson seeds should be nearly unique ($distinct of ${specs.size})", distinct >= specs.size * 0.95)
    }

    /**
     * crash-jank-fix: کتابخانهٔ اختیاری و فهرست PDF پایه‌های اول تا نهم (و «زیر صفر») را هم نشان می‌دهند؛
     * هیچ جست‌وجوی نقش‌مایه/پالتی برای هیچ درس × پایه‌ای نباید خطا بدهد یا رنگ نامعتبر بسازد.
     */
    @Test
    fun every_subject_and_every_grade_has_a_valid_spec() {
        val ids = SubjectCatalog.subjects.map { it.id } + listOf(
            "science", "quran", "honar", "karfan", "tafakkor", "payam", "hedyeh", "negaresh", "defa",
            "media_environment", "social_identity", "study_methods", "social_studies", "history_geo",
            "social_psych_econ", "general_humanities", "farhangian", "", "unknown_subject_xyz"
        )
        for (id in ids.distinct()) {
            val perGrade = Grade.entries.map { g ->
                val spec = bookArtSpec(id, g)
                assertTrue("variant for $id/$g", spec.variant in 0..2)
                for (c in listOf(spec.c0, spec.c1, spec.c2, spec.ink)) {
                    for (v in listOf(c.red, c.green, c.blue, c.alpha)) {
                        assertTrue("color channel for $id/$g = $v", !v.isNaN() && v in 0f..1f)
                    }
                }
                assertEquals("cache returns the same spec", spec, bookArtSpec(id, g))
                spec
            }
            assertEquals(Grade.entries.size, perGrade.size)
        }
    }
}
