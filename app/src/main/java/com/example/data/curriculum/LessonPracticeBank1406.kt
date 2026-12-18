package com.example.data.curriculum

/**
 * بانک تمرین تألیفی درس‌به‌درس (کنکور ۱۴۰۶، متوسطهٔ دوم انسانی).
 *
 * - این سؤال‌ها «تمرین تألیفی به سبک کنکور» هستند، نه سؤال واقعی کنکور؛ برچسب [AUTHORED_LABEL]
 *   روی هر سؤال در آزمون‌ها دیده می‌شود.
 * - هر سؤال با شناسهٔ یک درس موجود (ZeroLesson.id) کلید خورده است.
 * - فایل‌های LessonPracticeBank1406_<Subject>.kt با tools/practice_bank/gen.py ساخته می‌شوند
 *   و جای گزینهٔ درست در آن‌ها متوازن (≈۲۵٪ هر گزینه) است.
 * - اتصال به مدل تمرین/آزمون موجود فقط از راه [quizQuestions] است که در
 *   FlashcardAndQuizBank.quizQuestions اضافه می‌شود.
 */
data class LessonPracticeQuestion(
    val lessonId: String,
    val subjectId: String,
    val number: Int,
    val sourceTag: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

object LessonPracticeBank1406 {
    const val AUTHORED_LABEL = "تمرین تألیفی (سؤال واقعی کنکور نیست)"

    val entries: List<LessonPracticeQuestion> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        listOf(
            LessonPracticeBank1406Math.entries,
            LessonPracticeBank1406Economics.entries,
            LessonPracticeBank1406Arabic.entries,
            LessonPracticeBank1406Psychology.entries,
            LessonPracticeBank1406Logic.entries,
            LessonPracticeBank1406Philosophy.entries,
            LessonPracticeBank1406English.entries,
            LessonPracticeBank1406Fonoon1.entries,
            LessonPracticeBank1406Fonoon2.entries,
            LessonPracticeBank1406Fonoon3.entries,
            LessonPracticeBank1406Farsi3.entries,
            LessonPracticeBank1406Farsi2.entries,
            LessonPracticeBank1406Farsi1.entries,
            LessonPracticeBank1406Dini.entries,
            LessonPracticeBank1406History.entries,
            LessonPracticeBank1406Sociology.entries,
            LessonPracticeBank1406Geography.entries,
            LessonPracticeBank1406Health12.entries,
            LessonPracticeBank1406Identity12.entries,
            // ممیزی درس‌های ناقص (۱۴۰۵/۰۹/۲۲): آزمونک درس‌های کتاب ریاضی و آمار و دو درس آزاد فارسی ۳ که آزمونک نداشتند (فقط افزودنی)
            LessonPracticeBank1406MathGaps.entries,
            LessonPracticeBank1406Farsi3Gaps.entries,
            // آزمونک ۸ پرسشی ۳۹ درس «پایه از صفر» (ریاضی، منطق و فلسفه، روان‌شناسی، اقتصاد، دین، جامعه‌شناسی، تاریخ، جغرافیا) که آزمونک نداشتند (فقط افزودنی)
            LessonPracticeBank1406MathZero.entries,
            LessonPracticeBank1406LogicZero.entries,
            LessonPracticeBank1406PsychologyZero.entries,
            LessonPracticeBank1406EconomicsZero.entries,
            LessonPracticeBank1406DiniZero.entries,
            LessonPracticeBank1406SociologyZero.entries,
            LessonPracticeBank1406HistoryZero.entries,
            LessonPracticeBank1406GeographyZero.entries,
            // مهارت معلمی قرائتی، فصل ۱ تا ۳ (منبع آزمون اختصاصی تربیت معلم) — tools/practice_bank/farhangian.py
            LessonPracticeBank1406Farhangian.entries,
            // آزمونک درس جامانده فقط وقتی v7 همان درس را کتاب‌محور ننوشته (وگرنه آزمونک خود درس v7؛ بدون تداخل)
            BookGapLessons1406.practice.filterNot { PhiloMathBookIndex1406.owns(it.lessonId) }
        ).flatten()
    }

    val byLessonId: Map<String, List<LessonPracticeQuestion>> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        entries.groupBy { it.lessonId }
    }

    fun forLesson(lessonId: String): List<LessonPracticeQuestion> = byLessonId[lessonId].orEmpty()

    val quizQuestions: List<QuizQuestionItem> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        entries.map { e ->
            QuizQuestionItem(
                id = "pb1406_${e.lessonId}_${e.number}",
                subjectId = e.subjectId,
                difficultyTag = "$AUTHORED_LABEL · ${e.sourceTag}",
                questionText = e.question,
                options = e.options,
                correctOptionIndex = e.correctIndex,
                zeroLevelSolution = e.explanation,
                shortcutTechnique = ""
            )
        }
    }
}
