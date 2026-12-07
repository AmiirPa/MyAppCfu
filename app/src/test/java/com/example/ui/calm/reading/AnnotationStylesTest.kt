package com.example.ui.calm.reading

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** نگاشت معنا ← سبک زیرخط/هایلایت، ضدتکرار پشت‌سرهم‌ها، و کنتراست WCAG در روشن و تیره. */
class AnnotationStylesTest {

    @Test
    fun every_category_has_a_style_and_no_two_share_shape_and_color() {
        val styles = AnnotationCategory.entries.map { AnnotationStyles.styleFor(it) }
        assertEquals(AnnotationCategory.entries.size, styles.size)
        val keys = styles.map { Triple(it.underline, it.highlight, it.lightArgb) }
        assertEquals("duplicate visual identity", keys.size, keys.toSet().size)
        // تنوع واقعی: دست‌کم ۵ شکل زیرخط و هر دو نوع زمینه به کار رفته‌اند
        assertTrue(styles.map { it.underline }.filter { it != UnderlineShape.NONE }.toSet().size >= 5)
        assertTrue(styles.any { it.highlight == HighlightShape.PILL } && styles.any { it.highlight == HighlightShape.MARKER })
    }

    @Test
    fun mark_kinds_map_to_meaningful_categories() {
        assertEquals(AnnotationCategory.TRAP, AnnotationStyles.categorize(MarkKind.TRAP, "دام", ""))
        assertEquals(AnnotationCategory.RULE, AnnotationStyles.categorize(MarkKind.RULE, "قاعده", ""))
        assertEquals(AnnotationCategory.DATE_NAME, AnnotationStyles.categorize(MarkKind.NUMBER_DATE, "۱۲۸۵", ""))
        assertEquals(AnnotationCategory.DEFINITION, AnnotationStyles.categorize(MarkKind.DEFINITION, "تشبیه", ""))
        assertEquals(AnnotationCategory.EXAMPLE, AnnotationStyles.categorize(MarkKind.DEFINITION, "مثال ۲", ""))
        assertEquals(AnnotationCategory.KONKOOR, AnnotationStyles.categorize(MarkKind.EMPHASIS, "پرتکرار کنکور", ""))
        assertEquals(AnnotationCategory.KEY_TERM, AnnotationStyles.categorize(MarkKind.TERM, "مجلس شورای ملی", ""))
        assertEquals(AnnotationCategory.ARABIC_WORD, AnnotationStyles.categorize(MarkKind.TERM, "عَلِمَ", ""))
        assertEquals(AnnotationCategory.VERSE, AnnotationStyles.categorize(MarkKind.TERM, "إِنَّ مَعَ الْعُسْرِ يُسْرًا", "﴿إِنَّ مَعَ الْعُسْرِ يُسْرًا﴾"))
        assertNull(AnnotationStyles.categorize(MarkKind.BOLD_ONLY, "x", ""))
    }

    @Test
    fun consecutive_same_category_terms_alternate_variants_and_look_different() {
        val spans = listOf(
            StyledSpan(0, 4, AnnotationCategory.KEY_TERM),
            StyledSpan(6, 10, AnnotationCategory.KEY_TERM),
            StyledSpan(12, 16, AnnotationCategory.KEY_TERM),
            StyledSpan(18, 22, AnnotationCategory.TRAP),
            StyledSpan(24, 28, AnnotationCategory.KEY_TERM)
        )
        val v = AnnotationStyles.assignVariants(spans).map { it.variant }
        assertEquals(listOf(0, 1, 0, 0, 0), v)
        for (cat in AnnotationCategory.entries) {
            assertNotEquals(cat.name, AnnotationStyles.styleFor(cat, 0).underline, AnnotationStyles.styleFor(cat, 1).underline)
        }
    }

    @Test
    fun tag_round_trip() {
        val s = StyledSpan(1, 3, AnnotationCategory.VERSE, 1)
        assertEquals(AnnotationCategory.VERSE to 1, StyledSpan.parseTag(s.tag()))
        assertEquals(AnnotationCategory.RULE to 0, StyledSpan.parseTag("RULE"))
        assertNull(StyledSpan.parseTag("NOPE#1"))
    }

    @Test
    fun text_on_highlight_meets_wcag_aa_in_light_and_dark() {
        val surfaces = listOf(
            Triple(0xFFFFFFFF.toInt(), 0xFF1B1B1F.toInt(), false),
            Triple(0xFFF7F3EC.toInt(), 0xFF1F1B16.toInt(), false),
            Triple(0xFF121417.toInt(), 0xFFE3E3E6.toInt(), true),
            Triple(0xFF000000.toInt(), 0xFFFFFFFF.toInt(), true),
            Triple(0xFF1A2420.toInt(), 0xFFDDE5E0.toInt(), true)
        )
        for ((surface, on, dark) in surfaces) for (cat in AnnotationCategory.entries) {
            val st = AnnotationStyles.styleFor(cat)
            val text = AnnotationStyles.textArgb(cat, surface, on, dark, highlightOn = true)
            val bg = if (st.bgAlpha(dark) > 0f) AnnotationStyles.blend(surface, st.baseArgb(dark), st.bgAlpha(dark)) else surface
            val c1 = AnnotationStyles.contrast(text, bg)
            val c2 = AnnotationStyles.contrast(text, surface)
            assertTrue("$cat on ${Integer.toHexString(surface)}: $c1", c1 >= 4.5)
            assertTrue("$cat on surface ${Integer.toHexString(surface)}: $c2", c2 >= 4.5)
        }
    }
}
