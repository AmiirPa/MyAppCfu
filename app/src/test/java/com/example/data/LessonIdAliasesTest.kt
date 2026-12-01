package com.example.data

import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.firebase.CloudLessonProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LessonIdAliasesTest {

    @Test
    fun everyAliasTargetExistsAndNoAliasShadowsALiveLesson() {
        val byId = FlashcardAndQuizBank.lessonsById
        val missingTargets = LessonIdAliases.all.keys
            .map { it to LessonIdAliases.resolve(it) }
            .filter { (_, target) -> target !in byId }
        assertTrue("Alias targets missing from the catalog: $missingTargets", missingTargets.isEmpty())
        val shadowing = LessonIdAliases.all.keys.filter { it in byId }
        assertTrue("Alias keys that are still live lessons (remove the alias): $shadowing", shadowing.isEmpty())
    }

    @Test
    fun resolveFollowsChainsAndStopsOnUnknownIds() {
        assertEquals("not-an-alias", LessonIdAliases.resolve("not-an-alias"))
        val (old, target) = LessonIdAliases.all.entries.sortedBy { it.key }.first().toPair()
        assertEquals(LessonIdAliases.resolve(target), LessonIdAliases.resolve(old))
    }

    @Test
    fun remapProgressMergesOldAndNewRecords() {
        val (old, _) = LessonIdAliases.all.entries.sortedBy { it.key }.first().toPair()
        val target = LessonIdAliases.resolve(old)
        val merged = LessonIdAliases.remapProgress(
            listOf(
                CloudLessonProgress(id = "u_$old", lessonId = old, isCompleted = true, masteryPercent = 80, userNote = "یادداشت قدیمی"),
                CloudLessonProgress(id = "u_$target", lessonId = target, isBookmarked = true, masteryPercent = 40)
            )
        )
        assertEquals(1, merged.size)
        val p = merged.getValue(target)
        assertEquals(target, p.lessonId)
        assertTrue(p.isCompleted)
        assertTrue(p.isBookmarked)
        assertEquals(80, p.masteryPercent)
        assertTrue(p.userNote.contains("یادداشت قدیمی"))
    }
}
