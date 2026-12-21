package com.example.data.curriculum

import org.junit.Test
import java.io.File

/**
 * گزارش فقط‌خواندنی بانک سؤال برای ممیزی «متن یکسان، گزینه‌های متفاوت».
 * هیچ داده‌ای را تغییر نمی‌دهد؛ در app/build/reports/lesson-gaps/quiz-bank.jsonl می‌نویسد (artifact «lesson-gaps-dump»).
 */
class QuizBankDumpTest {

    private fun esc(s: String): String {
        val sb = StringBuilder(s.length + 8)
        for (c in s) {
            when (c) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> if (c < ' ') sb.append(String.format("\\u%04x", c.code)) else sb.append(c)
            }
        }
        return sb.toString()
    }

    private fun q(s: String) = "\"" + esc(s) + "\""

    @Test
    fun dumpQuizBank() {
        val dir = File("build/reports/lesson-gaps")
        dir.mkdirs()
        val live = FlashcardAndQuizBank.quizQuestions.mapTo(HashSet()) { it.id }
        File(dir, "quiz-bank.jsonl").bufferedWriter().use { w ->
            FlashcardAndQuizBank.rawQuizQuestions.forEach { x ->
                w.write("{\"id\":${q(x.id)},\"subject\":${q(SubjectCatalog.getSubjectById(x.subjectId).id)},")
                w.write("\"live\":${x.id in live},\"q\":${q(x.questionText)},")
                w.write("\"o\":${x.options.joinToString(",", "[", "]") { q(it) }},\"c\":${x.correctOptionIndex}}\n")
            }
        }
    }
}
