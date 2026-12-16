package com.example.ui.learn

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import com.example.ui.calm.GlossaryLookup
import com.example.ui.calm.withGlossaryTerms
import com.example.ui.calm.reading.ArabicScript
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** رنگ پیشوند/شناسهٔ صیغه با برش (بی ZWJ): بازه‌ها روی متن ذخیره‌شده، حرف آخر ریشه با حرکتش همیشه رنگ متن. */
class SighaColorRangesTest {
    private val stem = "ذْهَب"

    private fun parts(w: String): Triple<String, String, String> {
        val r = sighaColorRanges(w, stem)
        val pre = r.firstOrNull { it.first == 0 }?.let { w.substring(it.first, it.last + 1) } ?: ""
        val suf = r.firstOrNull { it.first > 0 }?.let { w.substring(it.first, it.last + 1) } ?: ""
        return Triple(pre, w.substring(pre.length, w.length - suf.length), suf)
    }

    @Test
    fun mozareEndingsStartAfterTheLastStemLetterAndItsMark() {
        assertEquals(Triple("تَ", "ذْهَبونَ".dropLast(3), "ونَ"), parts("تَذْهَبونَ"))
        assertEquals(Triple("تَ", "ذْهَبْ", "نَ"), parts("تَذْهَبْنَ"))
        assertEquals(Triple("تَ", "ذْهَب", "ينَ"), parts("تَذْهَبينَ"))
        assertEquals(Triple("تَ", "ذْهَب", "انِ"), parts("تَذْهَبانِ"))
        assertEquals(Triple("يَ", "ذْهَبُ", ""), parts("يَذْهَبُ"))
        for (w in listOf("تَذْهَبونَ", "تَذْهَبْنَ", "تَذْهَبينَ", "تَذْهَبانِ", "يَذْهَبُ", "أَذْهَبُ", "نَذْهَبُ")) {
            for (r in sighaColorRanges(w, stem)) {
                // هیچ بازه‌ای با حرکت شروع نمی‌شود و هیچ حرکتی از حرفش جدا نمی‌افتد
                assertTrue(w, !ArabicScript.isCombiningMark(w[r.first]))
                assertTrue(w, r.last + 1 >= w.length || !ArabicScript.isCombiningMark(w[r.last + 1]))
            }
        }
    }

    @Test
    fun noStemNoColour() {
        assertTrue(sighaColorRanges("—", stem).isEmpty())
        assertTrue(sighaColorRanges("كَتَبَ", stem).isEmpty())
    }

    @Test
    fun glossaryTermIsNotMarkedAfterZwnjInsideAWord() {
        val lookup = GlossaryLookup(emptyMap(), listOf("روی", "ضمیر"), {})
        val a = AnnotatedString("أَنْتَ: تَذْهَبُ = می\u200Cروی (تو)، ضمیر").withGlossaryTerms(lookup, Color.Red)
        val hits = a.spanStyles.map { a.text.substring(it.start, it.end) }
        assertTrue(hits.toString(), "روی" !in hits)
        assertTrue(hits.toString(), "ضمیر" in hits)
        val b = AnnotatedString("روی میز").withGlossaryTerms(lookup, Color.Red)
        assertTrue("روی" in b.spanStyles.map { b.text.substring(it.start, it.end) })
    }
}
