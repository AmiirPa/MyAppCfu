package com.example.ui.calm.reading

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** خط صاف «خیلی مهم»: کدام دسته‌ها، کجای سطر (زیر نقطه‌ها)، و هرگز همراه زمینه. */
class ImportantUnderlineTest {

    @Test
    fun very_important_heads_are_detected() {
        assertTrue(ImportantUnderline.isVeryImportantHead("رابطهٔ کلیدی (حرف‌های مدّ)"))
        assertTrue(ImportantUnderline.isVeryImportantHead("نکتهٔ مهم"))
        assertTrue(ImportantUnderline.isVeryImportantHead("قاعدهٔ طلایی"))
        assertFalse(ImportantUnderline.isVeryImportantHead("تشبیه"))
        assertEquals(
            AnnotationCategory.KEY_POINT,
            AnnotationStyles.categorize(MarkKind.DEFINITION, "رابطهٔ کلیدی (حرف‌های مدّ)", "")
        )
        assertEquals(AnnotationCategory.DEFINITION, AnnotationStyles.categorize(MarkKind.DEFINITION, "تشبیه", ""))
    }

    @Test
    fun only_very_important_categories_are_underlined_and_only_when_on() {
        val lined = AnnotationCategory.entries.filter { AnnotationStyles.underlined(it, true) }.toSet()
        assertEquals(
            setOf(AnnotationCategory.KEY_POINT, AnnotationCategory.RULE, AnnotationCategory.TRAP, AnnotationCategory.KONKOOR, AnnotationCategory.EMPHASIS),
            lined
        )
        assertTrue(AnnotationCategory.entries.none { AnnotationStyles.underlined(it, false) })
    }

    @Test
    fun line_sits_below_persian_dots_and_inside_the_line_box() {
        val font = 48f
        val stroke = 5f
        val gap = 4f
        val baseline = 100f
        // سطر جادار (lineHeight بزرگ): زیر نقطه‌ها + فاصله
        val y = ImportantUnderline.lineY(baseline, 160f, font, stroke, gap)
        assertTrue("below dots: $y", y - stroke / 2f >= baseline + font * ImportantUnderline.DESCENT_EM)
        assertTrue("inside line: $y", y + stroke / 2f <= 160f)
        // سطر فشرده: باز هم نقطه‌ها را نمی‌بُرد
        val tight = ImportantUnderline.lineY(baseline, 110f, font, stroke, gap)
        assertTrue("tight still below dots: $tight", tight - stroke / 2f >= baseline + font * ImportantUnderline.DESCENT_EM - 0.001f)
    }

    @Test
    fun color_round_trips_through_annotation() {
        val c = Color(0xFF4527A0.toInt())
        assertEquals(c, ImportantUnderline.decode(ImportantUnderline.encode(c)))
    }
}
