@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.example.ui.exam

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.KonkoorQuestionLessonMap1406
import com.example.data.exam.ExamCatalog1406
import com.example.data.exam.ExamScoring1406
import com.example.ui.design.appTokens

private fun pctText(p: Double): String = fa1(p) + "٪"

@Composable
fun ExamResultScreen(
    set: ExamCatalog1406.ExamSet,
    answers: Map<Int, Int>,
    onBack: () -> Unit,
    onReview: () -> Unit,
    onOpenLesson: (String) -> Unit
) {
    val t = appTokens
    val scores = remember(set.id, answers) { ExamScoring1406.score(set, answers) }
    val estimate = remember(scores) { ExamScoring1406.estimate(scores) }
    val wrong = remember(set.id, answers) {
        set.booklets.flatMap { it.questions }.filter { q ->
            val a = answers[q.number]
            a != null && a != q.item.correctOptionIndex
        }
    }
    val totalC = scores.sumOf { it.correct }
    val totalW = scores.sumOf { it.wrong }
    val totalB = scores.sumOf { it.blank }
    val totalN = scores.sumOf { it.total }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 40.dp)) {
        item {
            ExamTopBar("کارنامهٔ جلسه", set.title, onBack)
            PaperCard(wash = t.accent, strip = true) {
                Column {
                    Text("درصد کل (با نمرهٔ منفی)", style = MaterialTheme.typography.labelLarge, color = t.inkSoft)
                    Gap(8)
                    // سبک کارنامهٔ «معلم ۲۸»: حلقهٔ درصد + جام + درست/غلط/نزده
                    val totalPct = ExamScoring1406.percentOf(totalC, totalW, totalN)
                    val ringCol = when {
                        totalPct >= 70 -> t.positive
                        totalPct >= 40 -> MaterialTheme.colorScheme.primary
                        else -> t.warning
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        com.example.ui.m28.ProgressRing(
                            progress = (totalPct.coerceAtLeast(0.0) / 100.0).toFloat(),
                            modifier = Modifier.size(104.dp),
                            color = ringCol,
                        ) {
                            Text(pctText(totalPct), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = ringCol)
                        }
                        Spacer(Modifier.width(12.dp))
                        com.example.ui.m28.TrophyArt(72.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("درست: ${fa(totalC)}", color = t.positive, fontWeight = FontWeight.Bold)
                            Text("غلط: ${fa(totalW)}", color = t.warning, fontWeight = FontWeight.Bold)
                            Text("نزده: ${fa(totalB)}", color = t.inkSoft)
                        }
                    }
                    Gap(10)
                    // Graphics Pro (2): سهم درست / غلط / نزده در یک نوار ترکیبی
                    com.example.ui.calm.CompositionBar(listOf(totalC to t.positive, totalW to t.warning, totalB to t.inkFaint))
                    Gap(8)
                    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Pill("درست ${fa(totalC)}", t.positive)
                        Pill("غلط ${fa(totalW)}", t.warning)
                        Pill("نزده ${fa(totalB)}", t.inkSoft)
                    }
                    val used = ExamSessionStore.usedSeconds.values.sum()
                    if (used > 0) {
                        Gap(6)
                        Text("زمان مصرف‌شده: ${clock(used)}", style = MaterialTheme.typography.bodySmall, color = t.inkSoft)
                    }
                }
            }
            SectionTitle("درصد هر درس")
            PaperCard {
                Column {
                    TableRow(listOf("درس", "درست", "غلط", "نزده", "درصد"), header = true, weights = listOf(2f, 0.8f, 0.8f, 0.8f, 1.1f))
                    scores.forEach { s ->
                        TableRow(
                            listOf(s.title, fa(s.correct), fa(s.wrong), fa(s.blank), pctText(s.percent)),
                            weights = listOf(2f, 0.8f, 0.8f, 0.8f, 1.1f),
                            colors = listOf(null, null, null, null, if (s.percent >= 50) t.positive else if (s.percent < 0) t.warning else null)
                        )
                    }
                    Gap(6)
                    Text("درصد = (۳ × درست − غلط) ÷ (۳ × تعداد سؤال)", style = MaterialTheme.typography.labelSmall, color = t.inkFaint)
                }
            }
            if (set.kind == ExamCatalog1406.Kind.KONKOOR) {
                SectionTitle("تراز و رتبه")
                PaperCard {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("تراز آزمون", style = MaterialTheme.typography.titleSmall, color = t.ink, modifier = Modifier.weight(1f))
                            EstimateBadge()
                        }
                        Text(fa(estimate.konkoorTaraz), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = t.ink)
                        Gap(8)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("رتبهٔ کشوری", style = MaterialTheme.typography.titleSmall, color = t.ink, modifier = Modifier.weight(1f))
                            EstimateBadge()
                        }
                        Text("${fa(estimate.rankLow)} تا ${fa(estimate.rankHigh)}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = t.ink)
                        Gap(8)
                        Text(
                            "این عددها «تخمینی» است: میانگین وزنی درصدها با ضرایب ماشین‌حساب تراز اپ (${pctText(estimate.weightedPercent)}) " +
                                "به یک مقیاس تقریبی برده شده است. تراز واقعی به میانگین و انحراف معیار همهٔ داوطلبان همان سال بستگی دارد، " +
                                "سنجش جدول درصد به رتبه منتشر نمی‌کند، و ۶۰٪ نتیجهٔ نهایی هم از سوابق تحصیلی (نهایی) است که اینجا حساب نشده.",
                            style = MaterialTheme.typography.bodySmall, color = t.inkSoft
                        )
                    }
                }
            }
            SectionTitle("پاسخ‌های غلط و درس مرتبط", fa(wrong.size))
            if (wrong.isEmpty()) Text("پاسخ غلطی ندارید.", style = MaterialTheme.typography.bodyMedium, color = t.inkSoft)
        }
        items(wrong, key = { it.number }) { q ->
            val link = KonkoorQuestionLessonMap1406.lessonFor(q.item.id)
            PaperCard(Modifier.padding(bottom = 8.dp), wash = t.warning) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("سؤال ${fa(q.number)} · ${q.section.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = t.ink, modifier = Modifier.weight(1f))
                        Text(
                            "شما ${OPTION_DIGITS[answers[q.number] ?: 0]} · درست ${OPTION_DIGITS[q.item.correctOptionIndex]}",
                            style = MaterialTheme.typography.labelMedium, color = t.warning
                        )
                    }
                    Gap(4)
                    Text(remember(q.item.questionText) { com.example.ui.math.MathEngine.formatProse(com.example.data.exam.QuestionDisplayText.forQuestion(q.item.id, q.item.questionText).text) }, style = MaterialTheme.typography.bodySmall, color = t.inkSoft, maxLines = 2)
                    Gap(6)
                    if (link != null) {
                        Text(
                            "خواندن درس مرتبط ←",
                            style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = t.accent,
                            modifier = Modifier.clickable { onOpenLesson(link.lessonId) }.padding(vertical = 4.dp)
                        )
                    } else {
                        Text("هنوز به درسی وصل نشده است.", style = MaterialTheme.typography.labelMedium, color = t.inkFaint)
                    }
                }
            }
        }
        item {
            Gap(12)
            SoftButton("مرور همهٔ سؤال‌ها با پاسخ تشریحی", Modifier.fillMaxWidth(), primary = true, onClick = onReview)
        }
    }
}

@Composable
fun ExamReviewScreen(
    set: ExamCatalog1406.ExamSet,
    answers: Map<Int, Int>,
    marked: Set<Int>,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit
) {
    val t = appTokens
    var filter by rememberSaveable { mutableStateOf(0) } // 0 همه، 1 غلط، 2 نزده، 3 علامت‌خورده
    val all = remember(set.id) { set.booklets.flatMap { it.questions } }
    val shown = all.filter { q ->
        val a = answers[q.number]
        when (filter) {
            1 -> a != null && a != q.item.correctOptionIndex
            2 -> a == null
            3 -> q.number in marked
            else -> true
        }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 40.dp)) {
        item {
            ExamTopBar("مرور پاسخ‌ها", set.title, onBack)
            androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("همه", "غلط", "نزده", "علامت‌خورده").forEachIndexed { i, label ->
                    com.example.ui.m28.AppChip(selected = filter == i, onClick = { filter = i }, label = { Text(label) })
                }
            }
            Gap(10)
        }
        items(shown, key = { it.number }) { q ->
            val a = answers[q.number]
            val link = KonkoorQuestionLessonMap1406.lessonFor(q.item.id)
            val reviewAccent = when {
                a == null -> t.inkFaint
                a == q.item.correctOptionIndex -> t.positive
                else -> t.warning
            }
            PaperCard(Modifier.padding(bottom = 10.dp), wash = reviewAccent) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${fa(q.number)}ـ ${q.section.title}", style = MaterialTheme.typography.labelLarge, color = t.accent, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        when {
                            a == null -> Pill("نزده", t.inkSoft)
                            a == q.item.correctOptionIndex -> Pill("درست", t.positive)
                            else -> Pill("غلط", t.warning)
                        }
                    }
                    Gap(8)
                    com.example.ui.answers.QuestionStem(q.item.id, q.item.questionText, style = MaterialTheme.typography.bodyLarge, color = t.ink)
                    ExamQuestionFigure(q.item.id)
                    Gap(8)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        q.item.options.forEachIndexed { i, opt ->
                            com.example.ui.answers.ReviewOptionRow(
                                number = i + 1,
                                text = opt,
                                isCorrect = i == q.item.correctOptionIndex,
                                isMine = i == a && a != q.item.correctOptionIndex
                            )
                        }
                    }
                    Gap(8)
                    HorizontalDivider(color = t.hairline)
                    Gap(8)
                    com.example.ui.answers.AnswerSheetBlock(q.item.zeroLevelSolution, q.item.shortcutTechnique, q.item.correctOptionIndex)
                    if (link != null) {
                        Gap(6)
                        Text(
                            "درس مرتبط ←",
                            style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = t.accent,
                            modifier = Modifier.clickable { onOpenLesson(link.lessonId) }.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
