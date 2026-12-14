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
        SimpleLayerData1406_SuppWMethod.ids.forEach { assertTrue(it, it.startsWith("site-sub")) }
    }

    /** لایهٔ نوشته‌شده (written) گروه جدای خودش را دارد و هیچ درسی هم برش‌خورده و هم نوشته‌شده نیست. */
    @Test
    fun writtenLayersAreSeparateFromCutLayers() {
        val written = SimpleLayerSupp1406.writtenIds
        val cut = SimpleLayerData1406_SuppMethod.ids + SimpleLayerData1406_SuppWorkshop.ids + SimpleLayerData1406_SuppExtra.ids
        assertTrue(written.size == written.toSet().size)
        written.forEach { assertTrue("$it is both written and cut", it !in cut) }
        written.forEach { assertNotNull(it, SimpleLayer1406.forLesson(it)) }
    }
}
