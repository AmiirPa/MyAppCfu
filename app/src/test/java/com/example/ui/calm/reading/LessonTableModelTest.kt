package com.example.ui.calm.reading

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LessonTableModelTest {

    @Test
    fun empty_cells_stay_in_place_and_rows_are_padded() {
        val m = LessonTableModel.parse(
            """
            | واژه | معنی | نکته |
            |---|---|---|
            | عَلِمَ | دانست | |
            | كَتَبَ | | ماضی |
            | ذَهَبَ |
            """.trimIndent()
        )!!
        assertEquals(3, m.columns)
        assertEquals(listOf("واژه", "معنی", "نکته"), m.header)
        assertEquals(listOf("عَلِمَ", "دانست", ""), m.rows[0])
        assertEquals(listOf("كَتَبَ", "", "ماضی"), m.rows[1])
        assertEquals(listOf("ذَهَبَ", "", ""), m.rows[2])
        assertTrue(m.rows.all { it.size == 3 })
    }

    @Test
    fun separator_rows_and_box_bars_are_dropped() {
        val m = LessonTableModel.parse("│ الف │ ب │\n| :--- | ---: |\n│ ۱ │ ۲ │")!!
        assertEquals(listOf("الف", "ب"), m.header)
        assertEquals(listOf(listOf("۱", "۲")), m.rows)
    }

    @Test
    fun single_column_is_not_a_table() {
        assertNull(LessonTableModel.parse("| فقط یک خانه |\n| دوم |"))
    }

    @Test
    fun conjugation_tables_are_detected_with_number_icons() {
        val m = LessonTableModel.parse(
            """
            | شمار | مذکر | مؤنث |
            | مفرد | ذَهَبَ | ذَهَبَتْ |
            | مثنی | ذَهَبا | ذَهَبَتا |
            | جمع | ذَهَبوا | ذَهَبْنَ |
            """.trimIndent()
        )!!
        assertTrue(m.isConjugation)
        assertEquals(GrammaticalNumber.SINGULAR, LessonTableModel.numberOf("مفرد مذکر غائب"))
        assertEquals(GrammaticalNumber.DUAL, LessonTableModel.numberOf("مثنی"))
        assertEquals(GrammaticalNumber.PLURAL, LessonTableModel.numberOf("جمع مؤنث"))
        assertNull(LessonTableModel.numberOf("جمع‌بندی درس"))
        assertNull(LessonTableModel.numberOf("مفردات"))
        assertFalse(LessonTableModel.parse("| سال | رویداد |\n| ۱۲۸۵ | مشروطه |")!!.isConjugation)
    }
}
