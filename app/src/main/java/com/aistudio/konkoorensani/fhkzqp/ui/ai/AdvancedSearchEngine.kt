package com.aistudio.konkoorensani.fhkzqp.ui.ai

import com.aistudio.konkoorensani.fhkzqp.data.curriculum.ZeroLesson
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.officialTextbookReference
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.prerequisiteGradeAndCourseInfo
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.subcategoryFolder

object AdvancedSearchEngine {

    /**
     * Normalizes text by mapping Persian/Arabic digit variants to standard digits
     * and unifying Persian/Arabic characters (ی/ي, ک/ك, etc.).
     */
    fun normalizeText(raw: String): String {
        if (raw.isBlank()) return ""
        return raw.trim()
            .replace('ي', 'ی')
            .replace('ك', 'ک')
            .replace('ۀ', 'ه')
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace("١", "1").replace("٢", "2").replace("٣", "3").replace("٤", "4").replace("٥", "5")
            .replace("٦", "6").replace("٧", "7").replace("٨", "8").replace("٩", "9").replace("٠", "0")
            .replace("۱", "1").replace("۲", "2").replace("۳", "3").replace("۴", "4").replace("۵", "5")
            .replace("۶", "6").replace("۷", "7").replace("۸", "8").replace("۹", "9").replace("۰", "0")
            .lowercase()
    }

    /**
     * Deep multi-field fuzzy search across titles, subtitles, steps, formulas,
     * memory tricks, worked examples, and prerequisites.
     */
    fun searchLessons(
        query: String,
        lessons: List<ZeroLesson>,
        selectedGradeFilter: Int = 0
    ): List<ZeroLesson> {
        val qNorm = normalizeText(query)
        if (qNorm.isBlank()) return lessons

        val tokens = qNorm.split("\\s+".toRegex()).filter { it.isNotBlank() }
        if (tokens.isEmpty()) return lessons

        return lessons.filter { lesson ->
            if (selectedGradeFilter > 0 && lesson.subcategoryFolder().first != selectedGradeFilter) {
                return@filter false
            }

            val titleNorm = normalizeText(lesson.title)
            val subNorm = normalizeText(lesson.subtitle)
            val prereqNorm = normalizeText(lesson.prerequisiteGradeAndCourseInfo())
            val stepsNorm = normalizeText(lesson.steps.joinToString(" ") { "${it.title} ${it.simpleExplanation} ${it.memoryTrick}" })
            val formulasNorm = normalizeText(lesson.goldenFormulas.joinToString(" "))
            val examplesNorm = normalizeText(lesson.workedExamples.joinToString(" ") { "${it.question} ${it.stepByStepSolution} ${it.commonTrapAlert}" })
            val textRefNorm = normalizeText(lesson.officialTextbookReference())

            tokens.all { token ->
                titleNorm.contains(token) ||
                subNorm.contains(token) ||
                prereqNorm.contains(token) ||
                stepsNorm.contains(token) ||
                formulasNorm.contains(token) ||
                examplesNorm.contains(token) ||
                textRefNorm.contains(token)
            }
        }
    }
}
