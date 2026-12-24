@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.example.ui.exam

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.exam.ExamCatalog1406
import com.example.ui.design.appTokens
import kotlinx.coroutines.delay

/**
 * جلسهٔ آزمون: صفحهٔ دفترچه (کاغذی)، زمان‌سنج هر دفترچه، پاسخنامهٔ حبابی، علامت «برمی‌گردم».
 * با پایان وقت دفترچه خودکار جمع می‌شود و دفترچهٔ بعد می‌آید (مثل جلسهٔ واقعی).
 */
@Composable
fun ExamSessionScreen(
    set: ExamCatalog1406.ExamSet,
    onExit: () -> Unit,
    onFinished: () -> Unit
) {
    // «حالت هانوفر»: شبیه‌ساز آزمون تمام‌صفحه است؛ میان‌برهای سراسری (تب‌ها، ۰ تا ۹، * / #) کار نمی‌کنند
    com.example.ui.keypad.BlockKeypadShortcuts()
    val t = appTokens
    val store = ExamSessionStore
    val run = set.booklets.getOrNull(store.bookletIndex)
    if (run == null || store.finished) {
        LaunchedEffect(Unit) { onFinished() }
        return
    }
    var showSheet by remember { mutableStateOf(false) }
    var confirmSubmit by remember { mutableStateOf(false) }
    var confirmExit by remember { mutableStateOf(false) }
    var timeUpNotice by remember { mutableStateOf(false) }

    BackHandler { if (showSheet) showSheet = false else confirmExit = true }

    // زمان‌سنج دفترچه
    LaunchedEffect(store.bookletIndex, set.id) {
        while (store.remainingSeconds > 0 && !store.finished) {
            delay(1000)
            store.remainingSeconds = store.remainingSeconds - 1
        }
        if (!store.finished && store.remainingSeconds <= 0) timeUpNotice = true
    }

    fun advanceBooklet() {
        showSheet = false
        if (!store.nextBooklet(set)) onFinished()
    }

    val qs = run.questions
    val qi = store.questionIndex.coerceIn(0, (qs.size - 1).coerceAtLeast(0))
    val q = qs.getOrNull(qi)
    val answeredInBooklet = qs.count { store.answers.containsKey(it.number) }
    val lowTime = store.remainingSeconds in 1..300

    Column(Modifier.fillMaxSize()) {
        // نوار بالای جلسه
        Row(
            Modifier.fillMaxWidth().background(t.surface).padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("${run.booklet.title} · ${set.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = t.ink, maxLines = 1)
                Text(
                    "پاسخ داده: ${fa(answeredInBooklet)} از ${fa(qs.size)}",
                    style = MaterialTheme.typography.labelMedium, color = t.inkSoft
                )
            }
            Box(
                Modifier.clip(RoundedCornerShape(12.dp))
                    .background(if (lowTime) t.warning.copy(alpha = 0.14f) else t.surfaceAlt)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(clock(store.remainingSeconds), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (lowTime) t.warning else t.ink)
            }
        }
        val total = run.minutes * 60
        LinearProgressIndicator(
            progress = { if (total == 0) 0f else store.remainingSeconds.toFloat() / total },
            modifier = Modifier.fillMaxWidth().height(3.dp),
            color = if (lowTime) t.warning else t.accent,
            trackColor = t.hairline
        )

        if (showSheet) {
            AnswerSheet(
                run = run,
                currentNumber = q?.number,
                onJump = { idx -> store.questionIndex = idx; showSheet = false },
                modifier = Modifier.weight(1f)
            )
        } else if (q != null) {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)
            ) {
                Text(q.section.title, style = MaterialTheme.typography.labelLarge, color = t.accent, fontWeight = FontWeight.Bold)
                Gap(8)
                PaperCard {
                    Column {
                        Row(verticalAlignment = Alignment.Top) {
                            Text("${fa(q.number)}ـ", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = t.ink)
                            Spacer(Modifier.width(6.dp))
                            com.example.ui.answers.QuestionStem(q.item.id, q.item.questionText, style = MaterialTheme.typography.bodyLarge, color = t.ink, modifier = Modifier.weight(1f))
                        }
                        ExamQuestionFigure(q.item.id)
                        Gap(14)
                        q.item.options.forEachIndexed { i, opt ->
                            val chosen = store.answers[q.number] == i
                            Row(
                                Modifier.fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (chosen) t.accentSoft else Color.Transparent)
                                    .clickable { store.toggleAnswer(q.number, i) }
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Bubble(OPTION_DIGITS[i], filled = chosen, size = 26)
                                Spacer(Modifier.width(10.dp))
                                com.example.ui.answers.AnswerText(com.example.data.exam.SourceText.strip(opt), style = MaterialTheme.typography.bodyLarge, color = t.ink, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
                Gap(10)
                val isMarked = store.marked[q.number] == true
                androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Pill(if (isMarked) "علامت خورده — برمی‌گردم" else "علامت «برمی‌گردم»", if (isMarked) t.warning else t.inkSoft,
                        Modifier.clickable { store.toggleMark(q.number) })
                    if (store.answers.containsKey(q.number)) Pill("پاک کردن پاسخ", t.inkSoft, Modifier.clickable { store.answers.remove(q.number); Unit })
                }
            }
        }

        // نوار پایین
        Row(
            Modifier.fillMaxWidth().background(t.surface).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SoftButton("قبلی", Modifier.weight(1f), enabled = !showSheet && qi > 0) { store.questionIndex = qi - 1 }
            SoftButton(if (showSheet) "دفترچه" else "پاسخنامه", Modifier.weight(1.2f)) { showSheet = !showSheet }
            if (qi < qs.lastIndex && !showSheet) {
                SoftButton("بعدی", Modifier.weight(1f), primary = true) { store.questionIndex = qi + 1 }
            } else {
                SoftButton("تحویل دفترچه", Modifier.weight(1.3f), primary = true) { confirmSubmit = true }
            }
        }
    }

    if (confirmSubmit) {
        val blank = qs.count { !store.answers.containsKey(it.number) }
        val marks = qs.count { store.marked[it.number] == true }
        AlertDialog(
            onDismissRequest = { confirmSubmit = false },
            title = { Text("تحویل ${run.booklet.title}؟") },
            text = {
                Text(
                    "بی‌پاسخ: ${fa(blank)} · علامت‌خورده: ${fa(marks)} · وقت باقی: ${clock(store.remainingSeconds)}\n" +
                        "بعد از تحویل به این دفترچه برنمی‌گردید."
                )
            },
            confirmButton = { TextButton(onClick = { confirmSubmit = false; advanceBooklet() }) { Text("تحویل") } },
            dismissButton = { TextButton(onClick = { confirmSubmit = false }) { Text("ادامه می‌دهم") } }
        )
    }
    if (timeUpNotice) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("وقت ${run.booklet.title} تمام شد") },
            text = { Text("دفترچه و پاسخنامه جمع شد. ${if (store.bookletIndex + 1 < set.booklets.size) "دفترچهٔ بعد آماده است." else "کارنامه آماده است."}") },
            confirmButton = { TextButton(onClick = { timeUpNotice = false; advanceBooklet() }) { Text("ادامه") } }
        )
    }
    if (confirmExit) {
        AlertDialog(
            onDismissRequest = { confirmExit = false },
            title = { Text("خروج از جلسه؟") },
            text = { Text("پاسخ‌ها نگه داشته می‌شوند و بعداً می‌توانید ادامه دهید، ولی زمان‌سنج متوقف می‌شود.") },
            confirmButton = { TextButton(onClick = { confirmExit = false; onExit() }) { Text("خروج") } },
            dismissButton = { TextButton(onClick = { confirmExit = false }) { Text("می‌مانم") } }
        )
    }
}

@Composable
private fun AnswerSheet(
    run: ExamCatalog1406.BookletRun,
    currentNumber: Int?,
    onJump: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val t = appTokens
    val store = ExamSessionStore
    LazyColumn(modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 24.dp)) {
        item {
            Text("پاسخنامهٔ ${run.booklet.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = t.ink)
            Text("روی شمارهٔ سؤال بزنید تا به آن بروید؛ روی حباب بزنید تا پاسخ ثبت یا پاک شود.", style = MaterialTheme.typography.bodySmall, color = t.inkSoft)
            Gap(10)
        }
        run.booklet.sections.forEach { sec ->
            val rows = run.questions.withIndex().filter { it.value.section == sec }
            if (rows.isEmpty()) return@forEach
            item(key = "h_${sec.from}") { SectionTitle(sec.title, "${fa(sec.from)} تا ${fa(sec.to)}") }
            items(rows, key = { it.value.number }) { (idx, eq) ->
                val n = eq.number
                val chosen = store.answers[n]
                val isMarked = store.marked[n] == true
                Row(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (n == currentNumber) t.accentSoft else t.surface)
                        .border(1.dp, t.hairline, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.width(52.dp).clickable { onJump(idx) }.padding(vertical = 4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(fa(n), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = t.ink)
                            if (isMarked) {
                                Spacer(Modifier.width(4.dp))
                                Box(Modifier.size(8.dp).clip(CircleShape).background(t.warning))
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    (0..3).forEach { i ->
                        Bubble(OPTION_DIGITS[i], filled = chosen == i, size = 30) { store.toggleAnswer(n, i) }
                        if (i < 3) Spacer(Modifier.width(10.dp))
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}
