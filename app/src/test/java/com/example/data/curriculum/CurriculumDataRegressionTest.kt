package com.example.data.curriculum

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Regression tests for fix/curriculum-data-bugs. */
class CurriculumDataRegressionTest {

    private fun lesson(id: String): ZeroLesson =
        FlashcardAndQuizBank.allLessons.first { it.id == id }

    @Test
    fun realMathBookLessons_areNotFiledUnderZeroTrack() {
        val expected = mapOf(
            "math_02_equations" to Grade.G10,
            "math_05d_sequences_arithmetic_deep" to Grade.G12,
            "math_05e_sequences_geometric_deep" to Grade.G12,
            "math_07_combinatorics_probability" to Grade.G12,
            "math_07_grade12_regression_time_series" to Grade.G11,
            "math_08_logic_propositions" to Grade.G11,
        )
        expected.forEach { (id, grade) ->
            assertEquals(id, grade, lesson(id).hierarchyGrade())
        }
    }

    @Test
    fun genuineMathZeroTrackLessons_stayInZeroTrack() {
        listOf(
            "math_000_bismillah_mastery",
            "math_00_elementary_school",
            "math_01_signs_fractions",
            "math_01b_powers_radicals_identities",
            "math_02b_sets_venn_intervals",
        ).forEach { id -> assertEquals(id, Grade.SUB_ZERO, lesson(id).hierarchyGrade()) }
    }

    @Test
    fun yearlyAllSubjectsView_usesOnlyRealQuestions() {
        val yearly = KonkoorPastExamsArchive.standaloneYearlyAllSubjectsPapers
        assertTrue(yearly.isNotEmpty())
        yearly.forEach { paper ->
            assertFalse(paper.id, paper.questions.any { it.id.contains("lesson_mc_") })
            assertFalse(paper.id, paper.questions.any { it.difficultyTag.contains("تمرین تکمیلی") })
            assertFalse(paper.id, paper.questions.any { it.difficultyTag.contains("شبیه‌ساز") })
        }
        val y1405 = yearly.first { it.year == 1405 }
        // دفترچه اول (۷۸) + دفترچه دوم (۸۰) مرداد ۱۴۰۵
        assertEquals(158, y1405.questions.size)
    }

    @Test
    fun paddedQuestions_areNotRelabeledAsThatYearsKonkoor() {
        val mock = KonkoorPastExamsArchive.getAllExamPapers().first { it.id == "exam_1404_tirmaah" }
        val padded = mock.questions.filter { it.difficultyTag.startsWith("تمرین تکمیلی") }
        assertTrue(padded.isNotEmpty())
        padded.forEach { assertFalse(it.difficultyTag, it.difficultyTag.startsWith("کنکور ۱۴۰۴")) }
    }

    @Test
    fun allGrades1To12_haveStrictKonkoor1406PrintAndAcademicYears() {
        val expected = listOf(
            Grade.G1 to ("۱۳۹۴" to "۱۳۹۴–۱۳۹۵"),
            Grade.G2 to ("۱۳۹۵" to "۱۳۹۵–۱۳۹۶"),
            Grade.G3 to ("۱۳۹۶" to "۱۳۹۶–۱۳۹۷"),
            Grade.G4 to ("۱۳۹۷" to "۱۳۹۷–۱۳۹۸"),
            Grade.G5 to ("۱۳۹۸" to "۱۳۹۸–۱۳۹۹"),
            Grade.G6 to ("۱۳۹۹" to "۱۳۹۹–۱۴۰۰"),
            Grade.G7 to ("۱۴۰۰" to "۱۴۰۰–۱۴۰۱"),
            Grade.G8 to ("۱۴۰۱" to "۱۴۰۱–۱۴۰۲"),
            Grade.G9 to ("۱۴۰۲" to "۱۴۰۲–۱۴۰۳"),
            Grade.G10 to ("۱۴۰۳" to "۱۴۰۳–۱۴۰۴"),
            Grade.G11 to ("۱۴۰۴" to "۱۴۰۴–۱۴۰۵"),
            Grade.G12 to ("۱۴۰۵" to "۱۴۰۵–۱۴۰۶")
        )
        expected.forEach { (grade, pair) ->
            val spec = grade.konkoor1406EditionSpec()
            assertEquals("printYear for $grade", pair.first, spec.printYear)
            assertEquals("academicYear for $grade", pair.second, spec.academicYear)

            val sampleLesson = FlashcardAndQuizBank.allLessons.first {
                it.hierarchyGrade() == grade && it.normalizedSubjectId() != "farhangian"
            }
            val guideMeta = MinusZeroLearningEngine.buildGuideForLesson(sampleLesson).sourceMetadata
            assertTrue(
                "Expected ${spec.printYear} in ${guideMeta.publicationYear} for ${sampleLesson.id}",
                spec.printYear in guideMeta.publicationYear
            )
            val ref = sampleLesson.officialTextbookReference()
            assertTrue(
                "Expected ${spec.printYear} in officialTextbookReference ($ref) for ${sampleLesson.id}",
                spec.printYear in ref
            )
        }
    }

    @Test
    fun allLessons_doNotUseVagueEditionLabels() {
        val vagueTerms = listOf("چاپ جاری", "چاپ کنونی", "چاپ تازه")
        FlashcardAndQuizBank.allLessons.forEach { lesson ->
            val ref = lesson.officialTextbookReference()
            vagueTerms.forEach { term ->
                assertFalse("${lesson.id} officialTextbookReference contains $term", term in ref)
                assertFalse("${lesson.id} title contains $term", term in lesson.title)
                assertFalse("${lesson.id} subtitle contains $term", term in lesson.subtitle)
                lesson.steps.forEach { step ->
                    assertFalse("${lesson.id} step ${step.stepNumber} contains $term", term in step.simpleExplanation)
                    assertFalse("${lesson.id} step ${step.stepNumber} diagram contains $term", term in step.visualDiagramText)
                }
            }
        }
    }
}

