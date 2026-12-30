package com.example.ui.ai

import com.example.ui.components.m28ext.m28Card

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ai.AiQuizQuestion
import com.example.data.ai.AiTutorRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private data class ChatLine(val fromUser: Boolean, val text: String)

/**
 * «معلم هوشمند (بدون کلید)» — the AI tutor chat and the four-question AI practice quiz from the old Planner app,
 * folded into the app's one counseling page (no separate AI screen, no separate app). Plain Persian, honest errors.
 */
@Composable
fun AiTutorCard(modifier: Modifier = Modifier) {
    val repo = remember { AiTutorRepository() }
    val scope = rememberCoroutineScope()
    var open by rememberSaveable { mutableStateOf(false) }
    val lines = remember { mutableStateListOf<ChatLine>() }
    var input by rememberSaveable { mutableStateOf("") }
    var streaming by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    var subject by rememberSaveable { mutableStateOf("") }
    var topic by rememberSaveable { mutableStateOf("") }
    var quizBusy by remember { mutableStateOf(false) }
    var quiz by remember { mutableStateOf<List<AiQuizQuestion>>(emptyList()) }
    val picked = remember { mutableStateMapOf<String, Int>() }

    val c = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(com.example.ui.components.m28ext.M28CardRadius)
    val aiHue = com.example.ui.components.m28ext.M28Hues.Purple
    // «معلم ۲۸» FancyCard (accent wash + start bar + accent border)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .m28Card(accent = c.primary, shape = shape)
            .padding(start = 19.dp, end = 16.dp, top = 16.dp, bottom = 16.dp)
            .testTag("ai_tutor_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().clickable { open = !open },
            verticalAlignment = Alignment.CenterVertically
        ) {
            com.example.ui.m28.ColorEmblem(com.example.ui.m28.AppIcons.Ai, aiHue, 40.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("معلم هوشمند", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                Text(
                    "بپرس تا ساده توضیح بدهد، یا چهار تست تمرینی بگیر. بدون کلید؛ ممکن است فیلترشکن لازم باشد.",
                    style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant
                )
            }
            com.example.ui.m28.Pill(if (open) "بستن" else "باز کن", c.primary)
        }
        if (!open) return@Column

        lines.forEach { l -> Bubble(l.fromUser, l.text) }
        streaming?.let { Bubble(false, it) }
        if (busy && streaming == null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text("در حال نوشتن…", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            }
        }
        error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = c.error) }
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("ai_tutor_input"),
            placeholder = { Text("مثلاً: صیغه‌های ماضی عربی را ساده توضیح بده") },
            shape = RoundedCornerShape(14.dp)
        )
        FilledTonalButton(
            onClick = {
                val q = input.trim()
                if (q.isEmpty() || busy) return@FilledTonalButton
                lines += ChatLine(true, q); input = ""; busy = true; error = null
                scope.launch {
                    var last = ""
                    try {
                        repo.streamTutorResponse(q).collect { last = it; streaming = it }
                        if (last.isNotBlank()) lines += ChatLine(false, last)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        error = e.message ?: "پاسخی نیامد. دوباره امتحان کن."
                    } finally {
                        streaming = null; busy = false
                    }
                }
            },
            enabled = !busy,
            shape = RoundedCornerShape(percent = 50),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) { Text("بفرست") }

        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(width = 14.dp, height = 6.dp).clip(RoundedCornerShape(percent = 50)).background(c.primary))
            Spacer(Modifier.width(8.dp))
            Text("چهار تست تمرینی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(subject, { subject = it }, Modifier.weight(1f), label = { Text("درس") }, singleLine = true, shape = RoundedCornerShape(14.dp))
            OutlinedTextField(topic, { topic = it }, Modifier.weight(1f), label = { Text("مبحث") }, singleLine = true, shape = RoundedCornerShape(14.dp))
        }
        FilledTonalButton(
            onClick = {
                if (quizBusy || subject.isBlank()) return@FilledTonalButton
                quizBusy = true; error = null
                scope.launch {
                    repo.generateCustomQuiz("ai", subject.trim(), topic.trim().ifBlank { subject.trim() })
                        .onSuccess { quiz = it; picked.clear() }
                        .onFailure { error = it.message ?: "تست ساخته نشد. دوباره امتحان کن." }
                    quizBusy = false
                }
            },
            enabled = !quizBusy && subject.isNotBlank(),
            shape = RoundedCornerShape(percent = 50),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            if (quizBusy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("بساز")
        }
        if (quiz.isNotEmpty()) {
            Text("ساخته‌ی هوش مصنوعی — بررسی‌نشده", style = MaterialTheme.typography.labelMedium, color = c.tertiary)
            quiz.forEachIndexed { qi, q ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${qi + 1}. ${q.prompt}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    val sel = picked[q.id]
                    q.options.forEachIndexed { oi, o ->
                        val isRight = sel != null && oi == q.correctIndex
                        val isWrong = sel == oi && oi != q.correctIndex
                        TextButton(
                            onClick = { if (sel == null) picked[q.id] = oi },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                (if (isRight) "✓ " else if (isWrong) "✗ " else "") + o,
                                color = when { isRight -> c.primary; isWrong -> c.error; else -> c.onSurface },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    if (sel != null) Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun Bubble(fromUser: Boolean, text: String) {
    val c = MaterialTheme.colorScheme
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = if (fromUser) c.onPrimaryContainer else c.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (fromUser) c.primaryContainer else c.surfaceContainerHigh)
            .padding(12.dp)
    )
}
