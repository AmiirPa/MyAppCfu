package com.example.data.catalog

import com.example.data.LessonIdAliases
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.LearningPath1406
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OptionalLibrary1406Test {

    @Test
    fun everyPrunedLessonIsRestoredInTheOptionalLibrary() {
        val restoredSources = OptionalLibrary1406.lessons.mapNotNullTo(HashSet()) { OptionalLibrary1406.sourceIdOf(it.id) }
        val coreIds = FlashcardAndQuizBank.allLessons.mapTo(HashSet()) { it.id }
        val missing = OptionalLibraryIds1406.PRUNED_09970EC.filter { it !in restoredSources && it !in coreIds }
        assertTrue("pruned lessons not restored: ${missing.take(20)} (${missing.size})", missing.isEmpty())
        // ۱۴۰۵/۰۹/۱۰: درس‌های هرس‌شده دوباره در مسیر اصلی‌اند؛ کتابخانهٔ اختیاری فقط نسخه‌های قبلی را نگه می‌دارد.
        assertTrue(OptionalLibraryIds1406.PRUNED_09970EC.none { OptionalLibrary1406.isPrunedFromCore(it) })
    }

    @Test
    fun optionalLessonsCarryTheBadgeAndNeverCollideWithCoreOrAliasIds() {
        val coreIds = FlashcardAndQuizBank.allLessons.mapTo(HashSet()) { it.id }
        val aliasKeys = LessonIdAliases.all.keys
        val ids = OptionalLibrary1406.lessons.map { it.id }
        assertEquals("duplicate optional ids", ids.size, ids.toSet().size)
        OptionalLibrary1406.lessons.forEach { l ->
            assertEquals(l.id, OptionalLibrary1406.BADGE, l.levelBadge)
            assertTrue("${l.id} collides with a core lesson", l.id !in coreIds)
            assertTrue("${l.id} is an alias key (progress would be remapped)", l.id !in aliasKeys)
            assertTrue("${l.id} has no steps", l.steps.isNotEmpty())
        }
    }

    @Test
    fun optionalLessonsStayOutOfTheCoreBookPath() {
        val pathIds = LearningPath1406.steps.flatMap { it.lessonIds + it.checkLessonId }.toSet()
        val leaked = pathIds.filter { OptionalLibrary1406.isOptional(it) }
        assertTrue("optional lessons in the core path: $leaked", leaked.isEmpty())
        val coreLeak = FlashcardAndQuizBank.allLessons.filter { OptionalLibraryIds1406.PRUNED_09970EC.contains(it.id) && OptionalLibrary1406.isPrunedFromCore(it.id) }
        assertTrue("pruned lessons back in allLessons: ${coreLeak.map { it.id }.take(10)}", coreLeak.isEmpty())
    }

    @Test
    fun sectionsAreNonEmptyAndLookupsWork() {
        assertTrue(OptionalLibrary1406.sections.isNotEmpty())
        OptionalLibrary1406.sections.forEach { s ->
            assertTrue("empty section ${s.id}", s.lessons.isNotEmpty())
            assertTrue(s.title.isNotBlank())
        }
        val first = OptionalLibrary1406.lessons.first()
        assertTrue(OptionalLibrary1406.isOptional(first.id))
        assertTrue(OptionalLibrary1406.siblingsOf(first.id).any { it.id == first.id })
    }
}
