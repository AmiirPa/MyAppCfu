package com.example.data.curriculum

import com.example.data.LessonIdAliases
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** پوشش و یکپارچگی نمایهٔ کتاب رسمی (BookIndex1406) و درس‌های جامانده (BookGapLessons1406). */
class BookIndexCoverageTest {
    private val lessons = FlashcardAndQuizBank.allLessons
    private val byId = lessons.associateBy { it.id }

    @Test
    fun everyIndexedLesson_isLive_andInItsOfficialFolder() {
        val missing = BookIndex1406.slots.keys.filter { it !in byId }
        assertTrue("indexed but not live: $missing", missing.isEmpty())
        BookIndex1406.slots.forEach { (id, slot) ->
            val l = byId.getValue(id)
            assertEquals("$id folder", slot.folderNum, l.chapterNumber)
            assertEquals("$id folder title", slot.folderTitle, l.chapterTitle)
        }
    }

    @Test
    fun bookLessons_areNumbered1toN_withoutGapsOrDuplicates_andInOrder() {
        BookIndex1406.slots.entries.filter { it.value.isBookLesson }
            .groupBy { byId.getValue(it.key).subjectId to it.value.folderTitle }
            .forEach { (key, entries) ->
                val nums = entries.map { it.value.lesson }.sorted()
                assertEquals("$key numbering", (1..nums.size).toList(), nums)
                val order = lessons.filter { it.id in entries.map { e -> e.key }.toSet() }
                    .map { BookIndex1406.slot(it.id)!!.lesson }
                assertEquals("$key order in path", order.sorted(), order)
            }
    }

    @Test
    fun indexedTitles_carryTheOfficialLessonNumber() {
        BookIndex1406.slots.forEach { (id, slot) ->
            val t = byId.getValue(id).title
            if (slot.isBookLesson) {
                assertTrue("$id: $t", t.startsWith("درس ${intToPersianDigits(slot.lesson)}:") || t.startsWith("فصل "))
            } else {
                assertTrue("$id: $t", t.startsWith("تکمیلی"))
            }
        }
    }

    @Test
    fun retiredDuplicates_mapToLiveLessons_andStayOutOfThePath() {
        BookIndex1406.aliases.forEach { (old, new) ->
            assertTrue("$old must not be live", old !in byId)
            assertTrue("$new must be live", LessonIdAliases.resolve(old) in byId)
        }
    }

    @Test
    fun gapLessons_haveTheFullLessonStructure() {
        assertEquals(7, BookGapLessons1406.lessons.size)
        BookGapLessons1406.lessons.forEach { raw ->
            val l = byId[raw.id]
            assertTrue("${raw.id} not wired", l != null)
            l!!
            val text = l.steps.joinToString("\n") { it.simpleExplanation }
            assertTrue("${l.id} explanation", l.steps.size >= 4)
            assertTrue("${l.id} نکته", "نکته:" in text)
            assertTrue("${l.id} قاعده", "قاعده:" in text)
            assertTrue("${l.id} پیش‌نیاز", "پیش‌نیاز" in l.steps.first().simpleExplanation)
            assertTrue("${l.id} worked examples", l.workedExamples.size >= 3)
            assertTrue("${l.id} traps", l.examTraps.size >= 3)
            assertEquals("${l.id} mini check", 4, l.miniCheck.options.size)
            assertEquals("${l.id} quiz", 8, LessonPracticeBank1406.forLesson(l.id).size)
            val prereqs = BookIndex1406.prerequisites[l.id].orEmpty()
            assertTrue("${l.id} prerequisite link", prereqs.isNotEmpty())
            prereqs.forEach { (pid, _) -> assertTrue("${l.id} → $pid missing", pid in byId) }
        }
    }
}
