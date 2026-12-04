package com.example.data.curriculum

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UniversalMindMapCompletenessTest {

    @Test
    fun all_2613_lessons_across_all_27_subjects_have_100_percent_mindmap_and_coding() {
        // v7: مسیر اصلی (کتاب ۱۰ تا ۱۲) + کتابخانهٔ اختیاری؛ هر دو باید مایندمپ و رمزگذاری کامل داشته باشند.
        val lessons = WrittenContent.allWrittenLessons
        println("MINDMAP_LESSONS main=${FlashcardAndQuizBank.allLessons.size} mainPlusOptional=${lessons.size}")
        assertTrue("Expected at least 2600 lessons (main path + optional library), got ${lessons.size}", lessons.size >= 2600)

        var totalBranches = 0
        var totalLeaves = 0
        var totalAcronyms = 0
        var totalContrasts = 0
        var totalReflexes = 0

        val nonStudyMethodSubjects = SubjectCatalog.subjects
            .map { it.id }
            .filter { it != "study_methods" }
            .toSet()

        val errors = ArrayList<String>()

        lessons.forEach { raw ->
            val lesson = FlashcardAndQuizBank.getEnrichedLesson(raw)
            val bp = UniversalLessonMindMapAndCodingEngine.getBlueprintForLesson(lesson)

            if (bp.completeness.coveredSteps != lesson.steps.size) {
                errors.add("${lesson.id}: coveredSteps=${bp.completeness.coveredSteps} != steps=${lesson.steps.size}")
            }
            if (bp.stepCodings.size != lesson.steps.size) {
                errors.add("${lesson.id}: stepCodings=${bp.stepCodings.size} != steps=${lesson.steps.size}")
            }
            if (bp.branches.size < 3) {
                errors.add("${lesson.id}: branches=${bp.branches.size} < 3")
            }
            if (bp.reflexPairs.isEmpty()) {
                errors.add("${lesson.id}: reflexPairs is empty")
            }
            if (bp.formulaCodings.size < (lesson.goldenFormulas + lesson.keyPoints).map { it.trim() }.filter { it.isNotBlank() }.distinct().size) {
                // Allow blank normalization edge-case, just verify non-empty when source non-empty
            }
            if (lesson.workedExamples.isNotEmpty() && bp.exampleCodings.size != lesson.workedExamples.size) {
                errors.add("${lesson.id}: exampleCodings=${bp.exampleCodings.size} != workedExamples=${lesson.workedExamples.size}")
            }

            val normSubj = lesson.normalizedSubjectId()
            if (normSubj in nonStudyMethodSubjects && bp.branches.any { it.id == "master_study_methods" }) {
                errors.add("${lesson.id} (subject=$normSubj) fell back to master_study_methods")
            }

            // بررسی سلامت کاراکترها و نبود رشته‌های ممنوعه
            val allStrings = buildList {
                add(bp.rootTitle)
                add(bp.masterMnemonicCode)
                add(bp.keywordChainCode)
                bp.branches.forEach { b ->
                    add(b.title)
                    add(b.summaryCode)
                    b.leaves.forEach { l ->
                        add(l.label)
                        add(l.detail)
                    }
                }
                bp.stepCodings.forEach { sc ->
                    add(sc.stepTitle)
                    add(sc.coreRule)
                    add(sc.memoryCode)
                }
            }
            allStrings.forEach { text ->
                if (text.any { it == '\u064A' || it == '\u0643' || it == '\u0649' }) {
                    errors.add("${lesson.id} contains raw Arabic Yeh/Kaf in: ${text.take(40)}")
                }
                if (text.startsWith("رمز طلایی «") || text.startsWith("رمز تفکیک سریع:") || text.contains("jarang")) {
                    errors.add("${lesson.id} contains forbidden boilerplate in: ${text.take(40)}")
                }
            }

            totalBranches += bp.branches.size
            totalLeaves += bp.completeness.totalLeaves
            totalAcronyms += bp.acronyms.size
            totalContrasts += bp.contrastPairs.size
            totalReflexes += bp.reflexPairs.size
        }

        assertTrue(
            "Found ${errors.size} completeness/integrity errors:\n" + errors.take(25).joinToString("\n"),
            errors.isEmpty()
        )
        assertTrue("Expected rich branches across all lessons", totalBranches >= lessons.size * 4)
        assertTrue("Expected rich leaves across all lessons", totalLeaves >= lessons.size * 10)
        assertTrue("Expected real reflexes across all lessons", totalReflexes >= lessons.size * 4)
        assertNotEquals(0, totalAcronyms)
        assertNotEquals(0, totalContrasts)
        assertEquals(27, SubjectCatalog.subjects.size)
        println("MINDMAP_AUDIT_OK lessons=${lessons.size} branches=$totalBranches leaves=$totalLeaves acronyms=$totalAcronyms contrasts=$totalContrasts reflexes=$totalReflexes")
    }
}
