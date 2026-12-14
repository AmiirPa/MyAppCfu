package com.example.data.curriculum

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** لایهٔ «خیلی ساده» صفحه‌های تکمیلی پایهٔ ۱۰ تا ۱۲: فقط روی درس‌های زندهٔ همین پایه‌ها و جدا از لایه‌های دیگر. */
class SimpleLayerSupp1406Test {
    @Test
    fun suppLayersOnlyOnGrade10to12Lessons() {
        val byId = FlashcardAndQuizBank.allLessons.associateBy { it.id }
        val other = (SimpleLayer1406.allIds - SimpleLayerSupp1406.ids.toSet()).toSet()
        for (id in SimpleLayerSupp1406.ids) {
            val l = byId[id]
            assertNotNull("supp layer $id has no lesson", l)
            assertTrue("$id grade ${l!!.grade}", l.grade.number in 10..12)
            assertTrue("$id also in another layer", id !in other)
        }
    }

    @Test
    fun methodLayersAreStudyMethodPages() {
        SimpleLayerData1406_SuppMethod.ids.forEach { assertTrue(it, it.startsWith("site-sub")) }
    }
}
