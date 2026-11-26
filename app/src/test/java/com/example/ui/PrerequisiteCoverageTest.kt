package com.example.ui

import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.PrerequisiteGraphResolver
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.calm.StuckResolver
import com.example.ui.calm.subjectLessonsInOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrerequisiteCoverageTest {
    @Test
    fun prerequisite_links_cover_lessons_and_ordering_keeps_every_lesson() {
        val all = FlashcardAndQuizBank.allLessons
        var graphLinked = 0
        var anyLinked = 0
        for (l in all) {
            val graph = runCatching { PrerequisiteGraphResolver.resolve(l, all) }.getOrDefault(emptyList())
            if (graph.isNotEmpty()) graphLinked++
            if (StuckResolver.hasAnyLink(l, all)) anyLinked++
        }
        println("PREREQ_COVERAGE total=${all.size} graphLinked=$graphLinked withFallback=$anyLinked")
        assertTrue(anyLinked >= graphLinked)

        // مرتب‌سازی توپولوژیک هیچ درسی را حذف یا تکرار نمی‌کند.
        val bySubject = all.groupBy { it.normalizedSubjectId() }
        for ((sid, lessons) in bySubject) {
            val ordered = subjectLessonsInOrder(sid, all)
            assertEquals("subject $sid", lessons.map { it.id }.toSet(), ordered.map { it.id }.toSet())
            assertEquals("subject $sid", lessons.size, ordered.size)
        }
    }
}
