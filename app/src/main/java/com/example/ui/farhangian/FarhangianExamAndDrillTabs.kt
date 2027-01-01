package com.example.ui.farhangian

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.farhangian.ExamSection
import com.example.data.farhangian.FarhangianMath
import com.example.data.farhangian.FarhangianPowerData
import com.example.data.farhangian.FarhangianPowerSnapshot
import com.example.ui.calm.CalmCard
import com.example.ui.calm.CalmSuccess
import com.example.ui.calm.StatusPill
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.faDigits
import com.example.ui.calm.reading.ArabicAwareText as Text
import kotlinx.coroutines.delay

@Composable
internal fun FarhangianMockExamTab(
    snapshot: FarhangianPowerSnapshot,
    onFinishExam: (Float) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val questions = FarhangianPowerData.examQuestions
    var started by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var currentIdx by remember { mutableIntStateOf(0) }
    var secondsLeft by remember { mutableIntStateOf(30 * 60) }
    val answers = remember { mutableStateMapOf<Int, Int>() }

    LaunchedEffect(started, finished) {
        if (!started || finished) return@LaunchedEffect
        while (started && !finished && secondsLeft > 0) {
            delay(1_000L)
            secondsLeft -= 1
        }
        if (secondsLeft == 0 && !finished) {
            finished = true
            val correct = questions.indices.count { answers[it] == questions[it].correctIndex }
            val wrong = questions.indices.count { answers.containsKey(it) && answers[it] != questions[it].correctIndex }
            onFinishExam(FarhangianMath.netPercent(correct, wrong, questions.size))
        }
    }

    fun finishNow() {
        finished = true
        val correct = questions.indices.count { answers[it] == questions[it].correctIndex }
        val wrong = questions.indices.count { answers.containsKey(it) && answers[it] != questions[it].correctIndex }
        onFinishExam(FarhangianMath.netPercent(correct, wrong, questions.size))
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!started) {
            CalmCard(
                tonal = true,
                accentBorder = colors.primary.copy(alpha = 0.45f),
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier.testTag("farhangian_mock_intro")
            ) {
                Text("آزمون جامع شبیه‌ساز دفترچه فرهنگیان", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = colors.onSurface)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "۳۰ سؤال کاملاً واقعی با نمره منفی کنکور ((۳×درست − غلط) ÷ ۳×کل):\n• ۱۰ سؤال هوش و استعداد معلمی\n• ۱۰ سؤال تعلیم و تربیت اسلامی (قرائتی)\n• ۱۰ سؤال دین و زندگی اختصاصی\nزمان استاندارد: ۳۰ دقیقه!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(text = "تعداد دفعات آزمون: ${faDigits(snapshot.mockAttemptsCount)}", color = colors.secondary)
                    snapshot.bestMockPercent?.let { best ->
                        StatusPill(text = "بهترین رکورد: ${faDigits("%.1f".format(best))}٪", color = CalmSuccess)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        answers.clear()
                        currentIdx = 0
                        secondsLeft = 30 * 60
                        finished = false
                        started = true
                    },
                    shape = androidx.compose.foundation.shape.CircleShape,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("farhangian_start_mock")
                ) {
                    Text("شروع آزمون زمان‌دار (۵۰ امتیاز XP)", fontWeight = FontWeight.Bold)
                }
            }
            return@Column
        }

        if (finished) {
            val totalCorrect = questions.indices.count { answers[it] == questions[it].correctIndex }
            val totalWrong = questions.indices.count { answers.containsKey(it) && answers[it] != questions[it].correctIndex }
            val blank = questions.size - totalCorrect - totalWrong
            val totalNet = FarhangianMath.netPercent(totalCorrect, totalWrong, questions.size)

            CalmCard(
                tonal = true,
                accentBorder = (if (totalNet >= 60f) CalmSuccess else colors.primary).copy(alpha = 0.5f),
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.testTag("farhangian_mock_report")
            ) {
                Text("کارنامهٔ تحلیلی آزمون فرهنگیان", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = colors.onSurface)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    StatusPill(text = "درصد کل: ${faDigits("%.1f".format(totalNet))}٪", color = if (totalNet >= 60f) CalmSuccess else colors.primary)
                    StatusPill(text = "✓ ${faDigits(totalCorrect)}  ✗ ${faDigits(totalWrong)}  ○ ${faDigits(blank)}", color = colors.tertiary)
                }
                Spacer(Modifier.height(12.dp))
                ExamSection.entries.forEach { sec ->
                    val indices = questions.indices.filter { questions[it].section == sec }
                    val c = indices.count { answers[it] == questions[it].correctIndex }
                    val w = indices.count { answers.containsKey(it) && answers[it] != questions[it].correctIndex }
                    val pct = FarhangianMath.netPercent(c, w, indices.size)
                    val animFrac by animateFloatAsState(
                        targetValue = (pct / 100f).coerceIn(0f, 1f),
                        animationSpec = spring(stiffness = Spring.StiffnessLow),
                        label = "sec_bar"
                    )
                    Column(Modifier.padding(vertical = 4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(sec.label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text("${faDigits("%.0f".format(pct))}٪ (${faDigits(c)}✓ ${faDigits(w)}✗)", style = MaterialTheme.typography.labelMedium, color = colors.primary)
                        }
                        Spacer(Modifier.height(4.dp))
                        val barColor = if (pct >= 65f) CalmSuccess else if (pct >= 40f) colors.primary else colors.error
                        Canvas(Modifier.fillMaxWidth().height(12.dp)) {
                            drawRoundRect(colors.surfaceContainerHighest, Offset.Zero, Size(size.width, size.height), CornerRadius(6f, 6f))
                            drawRoundRect(barColor, Offset.Zero, Size(size.width * animFrac, size.height), CornerRadius(6f, 6f))
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        answers.clear()
                        currentIdx = 0
                        secondsLeft = 30 * 60
                        finished = false
                        started = true
                    },
                    shape = androidx.compose.foundation.shape.CircleShape,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text("آزمون دوباره")
                }
            }

            Text("مرور کامل پاسخ‌ها و شگردها", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            questions.forEachIndexed { idx, q ->
                val userPick = answers[idx]
                val ok = userPick == q.correctIndex
                CalmCard(contentPadding = PaddingValues(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusPill(text = "${faDigits(idx + 1)} · ${q.section.label}", color = if (ok) CalmSuccess else if (userPick == null) colors.secondary else colors.error)
                        Text(if (ok) "درست" else if (userPick == null) "نزده" else "غلط", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (ok) CalmSuccess else colors.error)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(q.prompt, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text("پاسخ درست: ${q.options[q.correctIndex]}", style = MaterialTheme.typography.bodySmall, color = CalmSuccess, fontWeight = FontWeight.Bold)
                    Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    Text("شگرد سرعت: ${q.speedTrick}", style = MaterialTheme.typography.labelMedium, color = colors.primary)
                }
            }
            return@Column
        }

        // Active Timed Exam View
        val mins = secondsLeft / 60
        val secs = secondsLeft % 60
        val timeText = "${faDigits("%02d".format(mins))}:${faDigits("%02d".format(secs))}"
        val q = questions[currentIdx]

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Surface(
                color = if (secondsLeft <= 180) colors.errorContainer else colors.primaryContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Outlined.Timer, contentDescription = "زمان باقیمانده", modifier = Modifier.size(18.dp))
                    Text(timeText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
            StatusPill(text = "${faDigits(answers.size)} از ${faDigits(questions.size)} پاسخ داده", color = colors.secondary)
            OutlinedButton(
                onClick = { finishNow() },
                shape = androidx.compose.foundation.shape.CircleShape,
                modifier = Modifier.heightIn(min = 48.dp).testTag("farhangian_finish_mock")
            ) {
                Text("اتمام")
            }
        }

        // Quick question index strip
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            questions.indices.forEach { idx ->
                val isCur = idx == currentIdx
                val hasAns = answers.containsKey(idx)
                FilterChip(
                    selected = isCur,
                    onClick = { currentIdx = idx },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.heightIn(min = 48.dp),
                    label = { Text(faDigits(idx + 1), fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = if (hasAns) CalmSuccess.copy(alpha = 0.2f) else colors.surfaceContainerLow,
                        selectedContainerColor = colors.primary,
                        selectedLabelColor = colors.onPrimary
                    )
                )
            }
        }

        CalmCard(accentBorder = colors.primary.copy(alpha = 0.35f), contentPadding = PaddingValues(16.dp)) {
            StatusPill(text = "${faDigits(currentIdx + 1)}) ${q.section.label}", color = colors.tertiary)
            Spacer(Modifier.height(10.dp))
            // v78.2: چیدمان دفترچهٔ کنکور
            com.example.ui.quiz.BookletQuestionText(q.prompt, MaterialTheme.typography.titleMedium, colors.onSurface, fontWeight = FontWeight.Bold) { s, m ->
                Text(s, m, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
            }
            Spacer(Modifier.height(12.dp))
            com.example.ui.quiz.BookletOptions(q.options, style = MaterialTheme.typography.bodyMedium, overhead = 52.dp, compactOverhead = 40.dp, gap = 8.dp) { optIdx, cell, _ ->
                    val text = q.options[optIdx]
                    val picked = answers[currentIdx] == optIdx
                    Surface(
                        onClick = {
                            if (picked) answers.remove(currentIdx) else answers[currentIdx] = optIdx
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (picked) colors.primaryContainer else colors.surfaceContainerLow,
                        border = BorderStroke(if (picked) 2.dp else hairline(), if (picked) colors.primary else colors.outlineVariant.copy(alpha = 0.6f)),
                        modifier = cell.heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = "${faDigits(optIdx + 1)}) $text",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (picked) FontWeight.Bold else FontWeight.Normal,
                            color = colors.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
            }
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { if (currentIdx > 0) currentIdx -= 1 },
                    enabled = currentIdx > 0,
                    shape = androidx.compose.foundation.shape.CircleShape,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text("قبلی")
                }
                Button(
                    onClick = { if (currentIdx < questions.lastIndex) currentIdx += 1 else finishNow() },
                    shape = androidx.compose.foundation.shape.CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text(if (currentIdx < questions.lastIndex) "بعدی" else "ثبت و دیدن کارنامه")
                }
            }
        }
    }
}

@Composable
internal fun FarhangianIqGymTab(
    snapshot: FarhangianPowerSnapshot,
    onPuzzleSolved: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val picks = remember { mutableStateMapOf<String, Int>() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CalmCard(tonal = true, accentBorder = colors.tertiary.copy(alpha = 0.4f), contentPadding = PaddingValues(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("باشگاه هوش و سرعت تست‌زنی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                StatusPill(text = "${faDigits(snapshot.solvedIqIds.size)} از ${faDigits(FarhangianPowerData.iqPuzzles.size)} حل‌شده", color = CalmSuccess)
            }
            Spacer(Modifier.height(4.dp))
            Text("هر معمایی را درست بزنی +۱۵ امتیاز XP می‌گیری و شگرد حل در ۱۰ ثانیه‌اش باز می‌شود!", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }

        FarhangianPowerData.iqPuzzles.forEachIndexed { idx, p ->
            val picked = picks[p.id]
            val solvedBefore = snapshot.solvedIqIds.contains(p.id)
            CalmCard(contentPadding = PaddingValues(14.dp), modifier = Modifier.testTag("iq_puzzle_${p.id}")) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(text = "${faDigits(idx + 1)} · ${p.category}", color = colors.primary)
                    if (solvedBefore) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = "حل شده", tint = CalmSuccess, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(p.question, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.onSurface)
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    p.options.forEachIndexed { oIdx, label ->
                        val isCorrect = oIdx == p.correctIndex
                        val isPicked = picked == oIdx
                        val bg = when {
                            picked == null -> colors.surfaceContainerLow
                            isCorrect -> CalmSuccess.copy(alpha = 0.22f)
                            isPicked -> colors.errorContainer
                            else -> colors.surfaceContainerLow
                        }
                        Surface(
                            onClick = {
                                picks[p.id] = oIdx
                                if (isCorrect) onPuzzleSolved(p.id)
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = bg,
                            border = BorderStroke(hairline(), if (picked != null && isCorrect) CalmSuccess else colors.outlineVariant.copy(alpha = 0.5f)),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                maxLines = 2
                            )
                        }
                    }
                }
                AnimatedVisibility(visible = picked != null || solvedBefore) {
                    Surface(
                        color = colors.tertiaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) {
                        Text(
                            text = "شگرد ۱۰ ثانیه‌ای: ${p.tenSecondTrick}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onTertiaryContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}
