package com.example.ui.calm

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
    val items = remember(lessonId) { KonkoorQuestionLessonMap1406.questionsForLesson(lessonId) }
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
        ReadingText(q.questionText)
        q.options.forEachIndexed { idx, opt ->
            val correct = reveal && idx == q.correctOptionIndex
            com.example.ui.math.MathAwareText(
                "${faDigits(idx + 1)}) $opt",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (correct) FontWeight.Bold else FontWeight.Normal,
                color = if (correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }
        Text(
            if (reveal) "پاسخ: گزینهٔ ${faDigits(q.correctOptionIndex + 1)}" else "نمایش پاسخ",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 6.dp).clickable { reveal = !reveal }
        )
        if (reveal && q.zeroLevelSolution.isNotBlank()) ReadingText(q.zeroLevelSolution)
    }
}
