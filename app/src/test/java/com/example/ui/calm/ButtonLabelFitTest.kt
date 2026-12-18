package com.example.ui.calm

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** «۳ ساعت» در دکمهٔ باریک: یک خطِ کوچک‌شده، یا دو خط فقط سر فاصله — هیچ‌وقت «ساع / ت». */
class ButtonLabelFitTest {
    // 10 px per char at scale 1
    private fun w(t: String, k: Float) = (t.length * 10 * k).toInt()

    @Test fun fitsAsIs() = assertEquals(ButtonLabelFit(1f, 1), ButtonLabelFit.choose("۳ ساعت", 80, ::w))

    @Test fun shrinksOnOneLine() {
        val f = ButtonLabelFit.choose("۳ ساعت", 50, ::w)
        assertEquals(1, f.lines)
        assertTrue(w("۳ ساعت", f.scale) <= 50)
    }

    @Test fun twoLinesOnlyAtSpacesAndLongestWordWhole() {
        val f = ButtonLabelFit.choose("زمان دلخواه", 40, ::w)
        assertEquals(2, f.lines)
        assertTrue("the longest word fits whole", w("دلخواه", f.scale) <= 40)
    }
}
