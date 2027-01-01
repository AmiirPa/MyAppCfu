package com.example.ui.calm.reading

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/** v78.5: display-time repair of lone / doubled vowel marks; normal Arabic and Persian text is returned untouched. */
class ArabicMarkFixTest {
    @Test fun normalText_isUntouched_sameInstance() {
        listOf(
            "إِنَّ اللّٰهَ غَفورٌ رَحیمٌ", "﴿يَا أَيُّهَا الَّذِينَ آمَنُوا﴾", "مثلاً کاملاً", "خانهٔ ما", "یَـ ... کَـ", "x̄ و ۵ِ", "",
            "الْكُبْریٰ", "هٰذا",
        ).forEach { s -> assertSame(s, ArabicMarkFix.fix(s)); assertFalse(s, ArabicMarkFix.needsFix(s)) }
    }

    @Test fun loneMark_getsATatweelBase() {
        assertEquals("آخرش «ـِ» دارد", ArabicMarkFix.fix("آخرش «ِ» دارد"))
        assertEquals("ساکن (ـْ)", ArabicMarkFix.fix("ساکن (ْ)"))
        assertEquals("ـَ روی حرف", ArabicMarkFix.fix("َ روی حرف"))
        assertEquals("خط\nـِ زیر", ArabicMarkFix.fix("خط\nِ زیر"))
        assertEquals("«ـً»", ArabicMarkFix.fix("«ً»"))
        assertTrue(ArabicMarkFix.needsFix("«ِ»"))
    }

    @Test fun doubledMark_isCollapsed_differentMarksStay() {
        assertEquals("الْعَصْرِ الْجاهِلِیِّ", ArabicMarkFix.fix("الْعَصْرِِ الْجاهِلِیِّ"))
        assertEquals("کانَ", ArabicMarkFix.fix("کانََ"))
        // shadda + vowel (either order) is two different marks: kept
        assertSame("رَبُّ", ArabicMarkFix.fix("رَبُّ"))
        assertSame("رَبٌّ", ArabicMarkFix.fix("رَبٌّ"))
    }

    @Test fun joinerBeforeMark_isRemoved() {
        assertEquals("کِتاب", ArabicMarkFix.fix("ک\u200Cِتاب"))
        assertEquals("کِتاب", ArabicMarkFix.fix("ک\u200Dِتاب"))
        // a ZWNJ between Persian letters stays
        assertSame("می\u200Cروم", ArabicMarkFix.fix("می\u200Cروم"))
    }

    @Test fun processorKeepsSuperscriptAlefAfterYeh() {
        val out = com.example.ui.components.ArabicTextProcessor.processArabicText("عَلىٰ مُوسىٰ")
        assertTrue(out, out.contains('\u0670'))
        assertEquals(2, out.count { it == '\u0670' })
    }
}
