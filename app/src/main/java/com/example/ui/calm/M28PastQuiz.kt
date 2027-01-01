package com.example.ui.calm

import com.example.data.curriculum.QuizQuestionItem
import com.example.data.exam.ExamCatalog1406

/**
 * v77: past booklets in the Moalem28 quiz runner (Moalem28 quizRoute("past:<id>") / ("pastsec:<id>|<subject>") /
 * ("pastall:<job>", 30)). MyAppCfu sources:
 *   «pastall»                         → every keyed question of every real booklet set (آزمون ترکیبی ۳۰ سؤالی از ادوار)
 *   «past:<setId>»                    → the whole set in booklet order (شبیه‌ساز کل دفترچه)
 *   «pastsec:<setId>|<booklet>|<i>»   → one section of one booklet (تمرین درس‌به‌درس)
 * Pure (no Compose); call it off the main thread — the catalog is built lazily from every real paper.
 */
internal object M28PastQuiz {
    const val ALL = "pastall"
    /** v78.5: the real konkur questions linked to one lesson (planner «تست بعد از درس»): «plesson:<lessonId>». */
    const val LESSON = "plesson:"

    fun isPast(source: String?): Boolean = source != null && (source == ALL || source.startsWith("past:") || source.startsWith("pastsec:") || source.startsWith(LESSON))

    private fun usable(q: QuizQuestionItem) = q.options.size >= 2 && q.correctOptionIndex in q.options.indices

    fun pool(source: String): List<QuizQuestionItem> = runCatching {
        when {
            source == ALL -> ExamCatalog1406.sets.flatMap { s -> s.booklets.flatMap { b -> b.questions.map { it.item } } }
            source.startsWith("past:") -> ExamCatalog1406.byId(source.removePrefix("past:"))
                ?.booklets?.flatMap { b -> b.questions.map { it.item } }.orEmpty()
            source.startsWith("pastsec:") -> {
                val p = source.removePrefix("pastsec:").split("|")
                val set = ExamCatalog1406.byId(p.getOrNull(0).orEmpty())
                val run = set?.booklets?.firstOrNull { it.booklet.number == p.getOrNull(1)?.toIntOrNull() }
                val sec = run?.booklet?.sections?.getOrNull(p.getOrNull(2)?.toIntOrNull() ?: -1)
                if (run == null || sec == null) emptyList() else run.questions.filter { it.section == sec }.map { it.item }
            }
            source.startsWith(LESSON) -> com.example.data.curriculum.KonkoorQuestionLessonMap1406.questionsForLesson(source.removePrefix(LESSON)).map { it.question }
            else -> emptyList()
        }.filter(::usable).distinctBy { it.id }
    }.getOrDefault(emptyList())

    /** Header title of the run (Moalem28 c.poolTitle). */
    fun title(source: String): String = runCatching {
        when {
            source == ALL -> "آزمون ترکیبی ادوار"
            source.startsWith("past:") -> ExamCatalog1406.byId(source.removePrefix("past:"))?.title ?: "دفترچهٔ ادوار"
            source.startsWith("pastsec:") -> {
                val p = source.removePrefix("pastsec:").split("|")
                val set = ExamCatalog1406.byId(p.getOrNull(0).orEmpty())
                val sec = set?.booklets?.firstOrNull { it.booklet.number == p.getOrNull(1)?.toIntOrNull() }?.booklet?.sections?.getOrNull(p.getOrNull(2)?.toIntOrNull() ?: -1)
                listOfNotNull(sec?.title, set?.title).joinToString(" — ").ifBlank { "دفترچهٔ ادوار" }
            }
            source.startsWith(LESSON) -> "تست این درس (سؤال‌های کنکور)"
            else -> "ادوار"
        }
    }.getOrDefault("ادوار")

    /** Number of keyed questions over all sets (the mixed-quiz button shows only when > 0, as Moalem28 `keyed > 0`). */
    fun keyedCount(): Int = runCatching { ExamCatalog1406.sets.sumOf { s -> s.booklets.sumOf { b -> b.questions.count { usable(it.item) } } } }.getOrDefault(0)
}
