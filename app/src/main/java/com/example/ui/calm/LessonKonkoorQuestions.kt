package com.example.ui.calm

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.KonkoorQuestionLessonMap1406

/**
 * ورودی کوچک «سؤالات کنکور این درس» در صفحهٔ درس. عمداً مستقل و کم‌حجم است
 * تا با بازطراحی رابط کاربری تداخل نداشته باشد: فقط یک QuietBox تاشو.
 */
@Composable
fun LessonKonkoorQuestionsEntry(lessonId: String) {
    val items by androidx.compose.runtime.produceState(emptyList<KonkoorQuestionLessonMap1406.LinkedQuestion>(), lessonId) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            runCatching { KonkoorQuestionLessonMap1406.questionsForLesson(lessonId) }.getOrDefault(emptyList())
        }
    }
    if (items.isEmpty()) return
    var open by rememberSaveable(lessonId) { mutableStateOf(false) }
    Spacer(Modifier.height(22.dp))
    QuietBox(title = "سؤالات کنکور این درس") {
        Column(Modifier.fillMaxWidth()) {
            Text(
                "${faDigits(items.size)} سؤال واقعی کنکور سراسری با کلید رسمی",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = { open = !open }) { Text(if (open) "بستن" else "نمایش سؤال‌ها") }
            if (open) items.forEachIndexed { i, lq ->
                if (i > 0) HorizontalDivider(Modifier.padding(vertical = 8.dp))
                KonkoorQuestionRow(lq)
            }
        }
    }
}

@Composable
private fun KonkoorQuestionRow(lq: KonkoorQuestionLessonMap1406.LinkedQuestion) {
    var reveal by remember(lq.question.id) { mutableStateOf(false) }
    val q = lq.question
    Column(Modifier.fillMaxWidth()) {
        Text(
            lq.paper.badge.ifBlank { faDigits(lq.paper.year) },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        val stem = remember(q.id, q.questionText) { com.example.data.exam.QuestionDisplayText.forQuestion(q.id, q.questionText) }
        ReadingText(stem.text)
        com.example.ui.answers.QuestionFigure(q.id, stem.figureDescription)
        q.options.forEachIndexed { idx, opt ->
            com.example.ui.answers.ReviewOptionRow(
                number = idx + 1,
                text = opt,
                isCorrect = reveal && idx == q.correctOptionIndex,
                isMine = false,
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }
        Text(
            if (reveal) "پنهان کردن پاسخ" else "نمایش پاسخ",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable { reveal = !reveal }
                .padding(top = 6.dp)
        )
        if (reveal) {
            Spacer(Modifier.height(8.dp))
            com.example.ui.answers.AnswerSheetBlock(q.zeroLevelSolution, q.shortcutTechnique, q.correctOptionIndex)
        }
    }
}
