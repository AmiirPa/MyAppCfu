@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.example.ui.exam

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.exam.NahaeeBlueprint1406
import com.example.data.exam.NahaeePaper
import com.example.data.exam.NahaeeRealPapers1406
import com.example.ui.design.appTokens

@Composable
fun NahaeeHubScreen(onBack: () -> Unit, onOpenPaper: (String) -> Unit) {
    val t = appTokens
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 40.dp)) {
        item {
            ExamTopBar("امتحان نهایی دوازدهم", "تشریحی · ۲۰ نمره · خودارزیابی با پاسخ نمونه", onBack)
            SectionTitle("برگه‌ها", fa(NahaeeRealPapers1406.papers.size))
        }
        items(NahaeeRealPapers1406.papers, key = { it.id }) { p ->
            PaperCard(Modifier.padding(bottom = 10.dp).clickable { onOpenPaper(p.id) }) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(p.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = t.ink, modifier = Modifier.weight(1f))
                        Pill(p.label, if (p.isReal) t.positive else t.warning)
                    }
                    Text(p.session, style = MaterialTheme.typography.bodySmall, color = t.inkSoft)
                    Gap(6)
                    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Pill("${fa(p.questions.size)} سؤال", t.inkSoft)
                        Pill("${fa1(p.total)} نمره", t.inkSoft)
                        Pill("${fa(p.minutes)} دقیقه", t.inkSoft)
                    }
                }
            }
        }
        item {
            SectionTitle("بارم‌بندی رسمی (نوبت دوم، شهریور، دی)")
            Text(
                "از «راهنمای عمل ارزشیابی پایهٔ دوازدهم نظری»، دفتر تألیف، سال تحصیلی ۱۴۰۵-۱۴۰۴.",
                style = MaterialTheme.typography.bodySmall, color = t.inkFaint
            )
            Gap(8)
        }
        items(NahaeeBlueprint1406.subjects, key = { it.key }) { b ->
            val expanded = open == b.key
            PaperCard(Modifier.padding(bottom = 10.dp).clickable { open = if (expanded) null else b.key }) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(b.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = t.ink, modifier = Modifier.weight(1f))
                        if (b.isVerified) Pill("جمع ${fa1(b.total)}", t.positive) else Pill("تأیید نشده", t.warning)
                    }
                    if (expanded) {
                        Gap(8)
                        TableRow(listOf("بخش", "بارم"), header = true, weights = listOf(3f, 1f))
                        b.items.forEach { TableRow(listOf(it.part, fa1(it.score)), weights = listOf(3f, 1f)) }
                        Gap(6)
                        Text("صفحهٔ راهنما: ${b.pdfPages}", style = MaterialTheme.typography.labelSmall, color = t.inkFaint)
                        b.verifyNote?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = t.warning) }
                    }
                }
            }
        }
    }
}

/**
 * برگهٔ نهایی: صورت هر سؤال، دکمهٔ «پاسخ نمونه»، و خودارزیابی هر بند (۰ / نیمه / کامل).
 */
@Composable
fun NahaeePaperScreen(paper: NahaeePaper, onBack: () -> Unit, onOpenLesson: (String) -> Unit) {
    val t = appTokens
    val reveal = remember(paper.id) { mutableStateMapOf<Int, Boolean>() }
    // کلید: "شمارهٔ سؤال/اندیس بند" → کسر نمره (۰، ۰٫۵، ۱)
    val grades = remember(paper.id) { mutableStateMapOf<String, Double>() }
    val earned = paper.questions.sumOf { q ->
        q.parts.withIndex().sumOf { (i, p) -> (grades["${q.number}/$i"] ?: 0.0) * p.score }
    }
    val graded = grades.size
    val totalParts = paper.questions.sumOf { it.parts.size }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 40.dp)) {
        item {
            ExamTopBar(paper.title, paper.session, onBack)
            PaperCard {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("نمرهٔ خودارزیابی", style = MaterialTheme.typography.titleSmall, color = t.ink, modifier = Modifier.weight(1f))
                        Pill(paper.label, if (paper.isReal) t.positive else t.warning)
                    }
                    Text("${fa1(earned)} از ${fa1(paper.total)}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = t.ink)
                    Text("بندهای نمره‌داده‌شده: ${fa(graded)} از ${fa(totalParts)} · کد درس ${paper.courseCode} · ${fa(paper.minutes)} دقیقه", style = MaterialTheme.typography.bodySmall, color = t.inkSoft)
                    Gap(4)
                    Text("منبع: ${com.example.data.exam.SourceText.strip(paper.sourceNote)}", style = MaterialTheme.typography.labelSmall, color = t.inkFaint)
                }
            }
            Gap(8)
            Text(
                "اول روی کاغذ جواب بنویسید، بعد «پاسخ نمونه» را باز کنید و هر بند را صادقانه نمره بدهید.",
                style = MaterialTheme.typography.bodySmall, color = t.inkSoft
            )
            Gap(8)
        }
        items(paper.questions, key = { it.number }) { q ->
            val shown = reveal[q.number] == true
            PaperCard(Modifier.padding(bottom = 10.dp)) {
                Column {
                    Row(verticalAlignment = Alignment.Top) {
                        com.example.ui.math.MathAwareText("${fa(q.number)}ـ ${q.instruction}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = t.ink, modifier = Modifier.weight(1f))
                        Pill(fa1(q.score), t.inkSoft)
                    }
                    q.passage?.let {
                        Gap(6)
                        com.example.ui.math.MathAwareText(it, style = MaterialTheme.typography.bodyMedium, color = t.inkSoft,
                            modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(t.surfaceAlt).padding(10.dp))
                    }
                    q.parts.forEachIndexed { i, p ->
                        Gap(8)
                        com.example.ui.math.MathAwareText(
                            (if (p.label.isNotBlank()) "${p.label}) " else "") + p.prompt,
                            style = MaterialTheme.typography.bodyLarge, color = t.ink
                        )
                        p.options.forEachIndexed { oi, o ->
                            com.example.ui.math.MathAwareText("${OPTION_DIGITS[oi]}) $o", style = MaterialTheme.typography.bodyMedium, color = t.inkSoft, modifier = Modifier.padding(start = 12.dp, top = 2.dp))
                        }
                        if (shown) {
                            Gap(4)
                            com.example.ui.math.MathAwareText("پاسخ نمونه: ${com.example.data.exam.SourceText.strip(p.modelAnswer)}", style = MaterialTheme.typography.bodyLarge, color = t.positive, fontWeight = FontWeight.SemiBold)
                            if (p.rubric.isNotBlank()) com.example.ui.math.MathAwareText("معیار: ${p.rubric}", style = MaterialTheme.typography.bodySmall, color = t.inkSoft)
                            Gap(4)
                            val key = "${q.number}/$i"
                            val g = grades[key]
                            androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("نمرهٔ من (${fa1(p.score)}):", style = MaterialTheme.typography.labelMedium, color = t.inkSoft)
                                listOf(0.0 to "۰", 0.5 to "نیمه", 1.0 to "کامل").forEach { (v, lbl) ->
                                    Pill(lbl, if (g == v) t.accent else t.inkSoft, Modifier.clickable { grades[key] = v }, filled = g == v)
                                }
                            }
                        }
                    }
                    Gap(10)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (shown) "پنهان کردن پاسخ" else "پاسخ نمونه و خودارزیابی",
                            style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = t.accent,
                            modifier = Modifier.clickable { reveal[q.number] = !shown }.padding(vertical = 4.dp)
                        )
                        Fill()
                        q.lessonIds.firstOrNull()?.let { id ->
                            if (com.example.ui.theme.isMinimalUi()) {
                                G7IconLabelOpt(icon = g7TrailIcon("درس ←"), tint = t.inkSoft, modifier = Modifier.clickable { onOpenLesson(id) }.padding(vertical = 4.dp), iconAfter = true) {
                                    Text(
                                        g7StripTrailingMark("درس ←"),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = t.inkSoft
                                    )
                                }
                            } else Text(
                                "درس ←", style = MaterialTheme.typography.labelLarge, color = t.inkSoft,
                                modifier = Modifier.clickable { onOpenLesson(id) }.padding(vertical = 4.dp)
                            )
                        }
                    }
                    if (q.bookPages.isNotBlank()) Text("صفحهٔ کتاب (طبق راهنمای تصحیح): ${q.bookPages}", style = MaterialTheme.typography.labelSmall, color = t.inkFaint)
                }
            }
        }
        item {
            Gap(8)
            SoftButton("پاک کردن نمره‌ها", Modifier.fillMaxWidth()) { grades.clear() }
        }
    }
}
