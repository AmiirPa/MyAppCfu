package com.example.data.rootschool

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RootSchoolDataTest {
    @Test
    fun rootSchoolLessonsCoverAllFiveSubjectsWithValidData() {
        val lessons = RootSchoolData.lessons
        assertEquals(42, lessons.size)
        assertEquals(42, lessons.map { it.id }.distinct().size)
        assertEquals(11, lessons.count { it.subject == RootSubject.MATH })
        assertEquals(8, lessons.count { it.subject == RootSubject.FARSI })
        assertEquals(8, lessons.count { it.subject == RootSubject.ARABIC })
        assertEquals(8, lessons.count { it.subject == RootSubject.ENGLISH })
        assertEquals(7, lessons.count { it.subject == RootSubject.STUDY_SKILLS })

        lessons.forEach { lesson ->
            assertTrue(lesson.title.isNotBlank())
            assertTrue(lesson.babyExplain.isNotBlank())
            assertTrue(lesson.analogy.isNotBlank())
            assertTrue(lesson.goldenCheat.isNotBlank())
            assertTrue(lesson.examples.size >= 2)
            assertEquals(4, lesson.quickCheckOptions.size)
            assertTrue(lesson.quickCheckCorrect in lesson.quickCheckOptions.indices)
        }
    }

    @Test
    fun soundDecodersAreComplete() {
        assertEquals(6, RootSchoolData.arabicHarakat.size)
        assertEquals(6, RootSchoolData.englishCombos.size)
    }
}
