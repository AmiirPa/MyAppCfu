package com.example.ui.calm

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** هر تنظیم متن (ضخامت، اندازه، فاصلهٔ خطوط) باید سبک نهایی را واقعاً عوض کند. */
@RunWith(RobolectricTestRunner::class)
class CalmTypographySettingsTest {

    private fun t(scale: Float = 1f, line: Float = 1f, weight: Int = 0) =
        calmTypography(FontFamily.Default, scale, line, weight)

    @Test
    fun weight_setting_changes_body_weight() {
        assertEquals(FontWeight.Normal, t(weight = 0).bodyLarge.fontWeight)
        assertEquals(FontWeight.Medium, t(weight = 1).bodyLarge.fontWeight)
        assertEquals(FontWeight.Bold, t(weight = 2).bodyLarge.fontWeight)
    }

    @Test
    fun size_setting_changes_body_size() {
        assertTrue(t(scale = 1.15f).bodyLarge.fontSize.value > t(scale = 0.9f).bodyLarge.fontSize.value)
    }

    @Test
    fun line_spacing_setting_changes_line_height() {
        assertNotEquals(t(line = 0.9f).bodyLarge.lineHeight, t(line = 1.15f).bodyLarge.lineHeight)
    }
}
