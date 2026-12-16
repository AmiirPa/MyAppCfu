package com.example.ui.calm.pagestyles

import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.ui.calm.ReadingStyle
import com.example.ui.calm.splitDetailedPart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** خوانش ساختار گام (بی متن تازه) و رنگ‌بندی صیغه‌ها؛ هیچ سطری گم نمی‌شود. */
class PageStylesModelTest {

    private fun step(lessonId: String, i: Int): Pair<String, String> {
        val lesson = FlashcardAndQuizBank.lessonsById.getValue(lessonId)
        val st = lesson.steps.filter { it.title.isNotBlank() || it.simpleExplanation.isNotBlank() }[i]
        return st.title to splitDetailedPart(st.simpleExplanation).first
    }

    @Test fun mozare_step3_is_a_conjugation_table() {
        val (title, main) = step("arabic0-00-paye-08-mozare", 2)
        val p = StepModel.parse(title, main)
        assertEquals("جدول کامل مضارع", p.titleMain)
        assertEquals("۱۴ صیغه", p.titleNote)
        val t = p.conjugation
        assertNotNull(t)
        // ۱۲ سطر متن؛ سطر «هُما» دو صیغه دارد (مذکر/مؤنث) ← ۱۳ ردیف
        assertEquals(13, t!!.rows.size)
        assertTrue(t.rows.all { it.person != null && it.number != null })
        assertEquals(listOf("ونَ", "ینَ", "انِ", "ْنَ"), p.endings)
        assertFalse(pageStyleFallsBack(ReadingStyle.PAGE_CONJ_TABLE, p))
    }

    @Test fun no_line_is_lost() {
        for ((id, i) in listOf("arabic0-00-paye-08-mozare" to 2, "soc_00_elementary_to_9th_zero" to 1)) {
            val (title, main) = step(id, i)
            val p = StepModel.parse(title, main)
            val shown = (p.blocks.map { it.raw } + p.sections.map { it.raw }).joinToString("\n")
            main.lines().map { it.trim() }.filter { it.isNotEmpty() }.forEach { line ->
                assertTrue("line lost in $id: $line", shown.contains(line))
            }
        }
    }

    @Test fun ending_ranges_keep_root_haraka_ink() {
        val endings = listOf("ونَ", "ینَ", "انِ", "ْنَ")
        val f1 = "تَذْهَبْنَ"
        val r = formRanges(f1, endings)!!
        // پایان «نَ» بی سکونِ «بْ»؛ سکون همراه حرف ریشه می‌ماند
        assertEquals("نَ", f1.substring(r.ending!!.first))
        assertEquals(3, r.legendIndex)
        assertEquals("تَ", f1.substring(r.prefix!!.first, r.prefix!!.last + 1))
        val f2 = "تَذْهَبینَ"
        val r2 = formRanges(f2, endings)!!
        assertEquals("ینَ", f2.substring(r2.ending!!.first))
        assertEquals(1, r2.legendIndex)
        // بی پایان راهنما (فقط حرکت): پایانی رنگ نمی‌شود
        assertNull(formRanges("یَذْهَبُ", endings)!!.ending)
    }

    @Test fun non_table_step_falls_back_to_white_book() {
        val (title, main) = step("soc_00_elementary_to_9th_zero", 0)
        val p = StepModel.parse(title, main)
        assertNull(p.conjugation)
        assertTrue(pageStyleFallsBack(ReadingStyle.PAGE_CONJ_TABLE, p))
        assertFalse(pageStyleFallsBack(ReadingStyle.PAGE_WHITE_BOOK, p))
    }

    @Test fun dark_and_cream_variants() {
        assertFalse(pagePalette(ReadingStyle.PAGE_WHITE_BOOK, false).dark)
        assertTrue(pagePaletteFor(ReadingStyle.PAGE_WHITE_BOOK, false, com.example.ui.calm.ReadingPaper.AUTO, true).dark)
        assertFalse(pagePaletteFor(ReadingStyle.PAGE_WHITE_BOOK, false, com.example.ui.calm.ReadingPaper.LIGHT, true).dark)
        assertTrue(pagePaletteFor(ReadingStyle.PAGE_DARK_FOCUS, false, com.example.ui.calm.ReadingPaper.LIGHT, false).dark)
        assertFalse(pagePaletteFor(ReadingStyle.PAGE_NOTEBOOK, false, com.example.ui.calm.ReadingPaper.CREAM, true).dark)
    }

    @Test fun every_page_style_is_in_the_chooser() {
        assertEquals(5, NEW_PAGE_STYLES.size)
        assertEquals(9, OLD_READING_STYLES.size)
    }
}
