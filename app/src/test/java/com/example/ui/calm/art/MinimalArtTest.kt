package com.example.ui.calm.art

import com.example.data.curriculum.Grade
import com.example.data.curriculum.SubjectCatalog
import com.example.ui.theme.ArtStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** سبک مینیمال: تعداد نشانه‌ها در بازهٔ خواسته‌شده، نگاشت سازگار و پیش‌فرض «با جزییات». */
class MinimalArtTest {

    @Test
    fun glyph_count_is_between_10_and_20() {
        val n = MinimalGlyph.entries.size
        assertTrue("minimal glyph count $n", n in 10..20)
    }

    @Test
    fun subject_and_cover_glyphs_agree() {
        // جلد (از روی نقش‌مایه) و تصویر درس (از روی شناسه) برای هر درس یک نشانه دارند
        SubjectCatalog.subjects.forEach { s ->
            val byCover = minimalGlyphForMotif(bookArtSpec(s.id, Grade.G11).motif)
            val bySubject = minimalGlyphForSubject(s.id)
            assertEquals("subject ${s.id}", bySubject, byCover)
        }
    }

    @Test
    fun core_families_have_their_own_glyph() {
        assertEquals(MinimalGlyph.LITERATURE, minimalGlyphForSubject("farsi"))
        assertEquals(MinimalGlyph.ARABIC, minimalGlyphForSubject("arabic"))
        assertEquals(MinimalGlyph.RELIGION, minimalGlyphForSubject("dini"))
        assertEquals(MinimalGlyph.ENGLISH, minimalGlyphForSubject("english"))
        assertEquals(MinimalGlyph.MATH, minimalGlyphForSubject("math"))
        assertEquals(MinimalGlyph.PHILOSOPHY, minimalGlyphForSubject("logic"))
        assertEquals(MinimalGlyph.BIOLOGY, minimalGlyphForScienceTitle("سلول و بافت"))
        assertEquals(MinimalGlyph.CHEMISTRY, minimalGlyphForScienceTitle("مولکول‌ها و واکنش"))
        assertEquals(MinimalGlyph.GEOLOGY, minimalGlyphForScienceTitle("سنگ‌ها و کانی‌ها"))
        assertEquals(MinimalGlyph.PHYSICS, minimalGlyphForScienceTitle("نیرو و حرکت"))
    }

    @Test
    fun detailed_is_first_and_default() {
        assertEquals(ArtStyle.DETAILED, ArtStyle.entries.first())
        assertEquals("گرافیکی با جزییات", ArtStyle.DETAILED.label)
        assertEquals("مینیمال", ArtStyle.MINIMAL.label)
    }
}
