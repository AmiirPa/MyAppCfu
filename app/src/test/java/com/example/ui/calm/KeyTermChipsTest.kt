package com.example.ui.calm

import org.junit.Assert.assertEquals
import org.junit.Test

/** تراشه‌های اصطلاح: بدون «تألیفی» و بدون «تنوین» تکراری (نسخهٔ حرکت‌دار می‌ماند). */
class KeyTermChipsTest {
    private fun e(t: String) = GlossaryEntry(t, "معنی", "l", "درس")

    @Test
    fun dedupes_harakat_variants_and_filters_meta_tags() {
        val out = dedupeKeyTerms(listOf(e("حَرَكَة"), e("تَنْوين"), e("تألیفی"), e("تنوین"), e("سُكون"), e("پایه")))
        assertEquals(listOf("حَرَكَة", "تَنْوين", "سُكون"), out.map { it.term })
    }

    @Test
    fun prefers_vocalized_variant_when_plain_comes_first() {
        val out = dedupeKeyTerms(listOf(e("تنوین"), e("تَنْوين")))
        assertEquals(listOf("تَنْوين"), out.map { it.term })
    }
}
