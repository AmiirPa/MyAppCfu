package com.example.data.curriculum

import com.example.data.catalog.OptionalLibrary1406

/**
 * v7: درس‌هایی که در مسیر کتاب ۱۰ تا ۱۲ نیستند (دبستان، متوسطهٔ اول، نسخه‌های قبلی و…) حذف نشده‌اند بلکه به
 * «کتابخانهٔ اختیاری» رفته‌اند. آزمون‌هایی که از main آمده‌اند و «هیچ محتوایی گم نشود» را می‌سنجند
 * (تعداد درس، بانک سؤال، هر درس/پایه درس دارد) باید مسیر اصلی + کتابخانهٔ اختیاری را بشمارند، نه فقط مسیر اصلی.
 */
object WrittenContent {
    /** مسیر اصلی + کتابخانهٔ اختیاری (شناسه‌ها یکتا: شناسهٔ برخوردکنندهٔ اختیاری پیشوند opt- دارد). */
    val allWrittenLessons: List<ZeroLesson> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        FlashcardAndQuizBank.allLessons + OptionalLibrary1406.lessons
    }

    /** سؤال تک‌گزینه‌ای «بررسی کوتاه» هر درس کتابخانهٔ اختیاری، به همان شکلی که درس مسیر اصلی به بانک می‌رود. */
    private val optionalLessonQuestions: List<QuizQuestionItem> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        OptionalLibrary1406.lessons.mapNotNull { l ->
            val mc = l.miniCheck
            if (mc.question.isBlank() || mc.options.size < 2 || mc.correctIndex !in mc.options.indices) null
            else QuizQuestionItem(
                id = "q_lesson_${l.id}",
                subjectId = l.subjectId,
                difficultyTag = l.grade.label,
                questionText = mc.question,
                options = mc.options,
                correctOptionIndex = mc.correctIndex,
                zeroLevelSolution = mc.explanation,
                shortcutTechnique = ""
            )
        }
    }

    /** بانک سؤال مسیر اصلی + سؤال‌های درس‌های اختیاری، بدون تکرار (همان کلید هویت بانک). */
    val allWrittenQuestions: List<QuizQuestionItem> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        (FlashcardAndQuizBank.quizQuestions + optionalLessonQuestions)
            .distinctBy { it.id }
            .distinctBy { FlashcardAndQuizBank.quizIdentityKey(it) }
    }
}
