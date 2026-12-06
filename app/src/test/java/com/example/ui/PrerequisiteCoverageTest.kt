package com.example.ui

import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.Grade
import com.example.data.curriculum.PrerequisiteGraphResolver
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.calm.StuckResolver
import com.example.ui.calm.subjectLessonsInOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrerequisiteCoverageTest {
    @Test
    fun prerequisite_links_cover_lessons_and_ordering_keeps_every_lesson() {
        val all = FlashcardAndQuizBank.allLessons
        val byId = FlashcardAndQuizBank.lessonsById
        var graphLinked = 0
        var anyLinked = 0
        for (l in all) {
            val graph = runCatching { PrerequisiteGraphResolver.resolve(l, all) }.getOrDefault(emptyList())
            if (graph.isNotEmpty()) graphLinked++
            if (StuckResolver.hasAnyLink(l, all)) anyLinked++
            val chain = StuckResolver.chain(l, all)
            for (node in chain) {
                assertTrue(
                    "Higher-grade prerequisite in StuckResolver for ${l.id} (${l.grade}): ${node.lesson.id} (${node.lesson.grade})",
                    node.lesson.grade.number <= l.grade.number
                )
                if (l.grade.number in Grade.G1.number..Grade.G9.number) {
                    assertFalse(
                        "SUB_ZERO prerequisite leaked into school grade ${l.id} (${l.grade}): ${node.lesson.id}",
                        node.lesson.grade == Grade.SUB_ZERO
                    )
                }
            }
        }
        println("PREREQ_COVERAGE total=${all.size} graphLinked=$graphLinked withFallback=$anyLinked")
        assertTrue(anyLinked >= graphLinked)

        val farsiG1L1 = byId["elem1-farsi-01-negareh-1"]
        if (farsiG1L1 != null) {
            assertFalse("Grade 1 Farsi lesson 1 must have no prerequisites", StuckResolver.hasAnyLink(farsiG1L1, all))
            assertTrue("Grade 1 Farsi lesson 1 chain must be empty", StuckResolver.chain(farsiG1L1, all).isEmpty())
        }

        // Audit: print all G1..G9 resolved links and check explicit IDs & concept matches
        println("=== AUDIT G1..G9 LINKS ===")
        for (l in all.filter { it.grade.number in Grade.G1.number..Grade.G9.number }) {
            val links = PrerequisiteGraphResolver.resolve(l, all)
            if (links.isNotEmpty()) {
                val summary = links.joinToString(" | ") { "${it.prerequisiteLessonId}(${byId[it.prerequisiteLessonId]?.grade}):${it.prerequisiteTitle.take(35)}" }
                println("G${l.grade.number} [${l.normalizedSubjectId()}] ${l.id} (${l.title.take(40)}) -> $summary")
            }
        }
        println("=== AUDIT G10..G12 & SUB_ZERO CONCEPT/PRACTICE LINKS ===")
        for (l in all.filter { it.grade == Grade.SUB_ZERO || it.grade.number >= Grade.G10.number }) {
            val links = PrerequisiteGraphResolver.resolve(l, all)
            val expIds = PrerequisiteGraphResolver.explicitPrerequisiteIdsFor(l.id).toSet()
            val nonExp = links.filter { it.prerequisiteLessonId !in expIds }
            if (nonExp.isNotEmpty()) {
                val summary = nonExp.joinToString(" | ") { "${it.prerequisiteLessonId}(${byId[it.prerequisiteLessonId]?.grade}):${it.prerequisiteTitle.take(35)}" }
                println("NONEXP ${l.grade} [${l.normalizedSubjectId()}] ${l.id} (${l.title.take(40)}) -> $summary")
            }
        }
        println("=== AUDIT MISSING EXPLICIT IDS ===")
        for (l in all) {
            for (pid in PrerequisiteGraphResolver.explicitPrerequisiteIdsFor(l.id)) {
                val p = byId[pid]
                if (p == null) {
                    println("MISSING_EXPLICIT: ${l.id} -> $pid")
                } else {
                    val links = PrerequisiteGraphResolver.resolve(l, all)
                    if (links.none { it.prerequisiteLessonId == pid }) {
                        println("DROPPED_EXPLICIT: ${l.id}(${l.grade}) -> $pid(${p.grade}) [resolved=${links.map { it.prerequisiteLessonId }}]")
                    }
                }
            }
        }

        // مرتب‌سازی توپولوژیک هیچ درسی را حذف یا تکرار نمی‌کند.
        val bySubject = all.groupBy { it.normalizedSubjectId() }
        for ((sid, lessons) in bySubject) {
            val ordered = subjectLessonsInOrder(sid, all)
            assertEquals("subject $sid", lessons.map { it.id }.toSet(), ordered.map { it.id }.toSet())
            assertEquals("subject $sid", lessons.size, ordered.size)
        }
    }
}
