package com.example.ui.answers

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.exam.AnswerSheetContent
import com.example.data.exam.AnswerSheetParser
import com.example.data.exam.VennFigures1406
import com.example.ui.components.BidiFormatter

/**
 * پاسخ‌نامهٔ تمیز و یکسان برای مرور آزمون، کارنامه، آزمونک تمرینی، سؤال‌های کنکور درس و نهایی.
 * ترتیب: تراشهٔ سبز «پاسخ درست: گزینهٔ N» → «راه حل» با گام‌های شماره‌دار → یک جعبهٔ «نکته» → خط منبع کم‌رنگ.
 * فاصله‌ها ۸dp، متن حداقل ۱۵sp، بدون کارت تودرتو و بدون هیچ زیرخط.
 */

private val MIN_BODY = 15.sp

@Composable
private fun answerGreen(): Color =
    if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) Color(0xFF6FBF94) else Color(0xFF2F8F63)

@Composable
private fun answerRed(): Color =
    if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) Color(0xFFE08A63) else Color(0xFFB04A3D)

/** فقط پوشش نازکی روی موتور ریاضی اپ (MathAwareText)؛ رندر فرمول و BiDi مال همان موتور است، نه این فایل. */
@Composable
fun AnswerText(text: String, style: TextStyle, color: Color, modifier: Modifier = Modifier, fontWeight: FontWeight? = null) {
    val persian = BidiFormatter.usePersianDigits
    com.example.ui.math.MathAwareText(
        text,
        modifier = modifier,
        style = style,
        color = color,
        fontWeight = fontWeight,
        persianDigits = persian,
        formatProse = { p -> runCatching { BidiFormatter.formatMixedPersianText(p, persian) }.getOrDefault(p) }
    )
}

@Composable
fun AnswerSheetBlock(
    solution: String,
    shortcut: String,
    correctOptionIndex: Int,
    modifier: Modifier = Modifier,
    showChip: Boolean = true
) {
    val sheet = remember(solution, shortcut, correctOptionIndex) {
        AnswerSheetParser.parse(solution, shortcut, correctOptionIndex)
    }
    AnswerSheetBlock(sheet, modifier, showChip)
}

@Composable
fun AnswerSheetBlock(sheet: AnswerSheetContent, modifier: Modifier = Modifier, showChip: Boolean = true) {
    if (com.example.ui.theme.isMinimalUi()) AnswerSheetBlockMinimal(sheet = sheet, modifier = modifier, showChip = showChip) else AnswerSheetBlockClassic(sheet = sheet, modifier = modifier, showChip = showChip)
}

@Composable
private fun AnswerSheetBlockClassic(sheet: AnswerSheetContent, modifier: Modifier = Modifier, showChip: Boolean = true) {
    val c = MaterialTheme.colorScheme
    val green = answerGreen()
    val body = MaterialTheme.typography.bodyLarge.let { if (it.fontSize < MIN_BODY) it.copy(fontSize = MIN_BODY) else it }
    val ink = c.onSurface
    val soft = c.onSurfaceVariant
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (showChip) {
            Row(
                Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(green.copy(alpha = 0.14f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = green, modifier = Modifier.size(16.dp))
                Text(
                    "پاسخ درست: گزینهٔ ${AnswerSheetParser.fa(sheet.correctNumber)}",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = MIN_BODY),
                    fontWeight = FontWeight.Bold,
                    color = green
                )
            }
        }
        if (sheet.steps.isNotEmpty()) {
            Text("راه حل", style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp), fontWeight = FontWeight.Bold, color = ink)
            sheet.steps.forEachIndexed { i, step ->
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        Modifier
                            .padding(top = 3.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(c.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(AnswerSheetParser.fa(i + 1), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = c.primary)
                    }
                    AnswerText(step, style = body, color = ink, modifier = Modifier.weight(1f))
                }
            }
        }
        sheet.note?.let { n ->
            AnswerText(n, style = body.copy(fontSize = MIN_BODY), color = soft)
        }
        sheet.tip?.let { tip ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.primary.copy(alpha = 0.07f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("نکته", style = MaterialTheme.typography.labelLarge.copy(fontSize = MIN_BODY), fontWeight = FontWeight.Bold, color = c.primary)
                AnswerText(tip, style = body, color = ink)
            }
        }
        sheet.source?.let { src ->
            AnswerText(src, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = soft.copy(alpha = 0.8f))
        }
    }
}

/**
 * مینیمال: فقط پوستهٔ پاسخ‌نامه تخت می‌شود (تراشهٔ خطی، شمارهٔ گام در دایرهٔ خطی، جعبهٔ نکته با خط مویی)؛
 * متن پاسخ، فرمول‌ها و ترتیب محتوا دقیقاً همان است.
 */
@Composable
private fun AnswerSheetBlockMinimal(sheet: AnswerSheetContent, modifier: Modifier = Modifier, showChip: Boolean = true) {
    val c = MaterialTheme.colorScheme
    val green = answerGreen()
    val body = MaterialTheme.typography.bodyLarge.let { if (it.fontSize < MIN_BODY) it.copy(fontSize = MIN_BODY) else it }
    val ink = c.onSurface
    val soft = c.onSurfaceVariant
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (showChip) {
            Row(
                Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .border(1.dp, green.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = green, modifier = Modifier.size(16.dp))
                Text(
                    "پاسخ درست: گزینهٔ ${AnswerSheetParser.fa(sheet.correctNumber)}",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = MIN_BODY),
                    fontWeight = FontWeight.SemiBold,
                    color = green
                )
            }
        }
        if (sheet.steps.isNotEmpty()) {
            Text("راه حل", style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp), fontWeight = FontWeight.SemiBold, color = ink)
            sheet.steps.forEachIndexed { i, step ->
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        Modifier
                            .padding(top = 3.dp)
                            .size(22.dp)
                            .border(1.dp, c.outlineVariant, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(AnswerSheetParser.fa(i + 1), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = c.primary)
                    }
                    AnswerText(step, style = body, color = ink, modifier = Modifier.weight(1f))
                }
            }
        }
        sheet.note?.let { n ->
            AnswerText(n, style = body.copy(fontSize = MIN_BODY), color = soft)
        }
        sheet.tip?.let { tip ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("نکته", style = MaterialTheme.typography.labelLarge.copy(fontSize = MIN_BODY), fontWeight = FontWeight.SemiBold, color = c.primary)
                AnswerText(tip, style = body, color = ink)
            }
        }
        sheet.source?.let { src ->
            AnswerText(src, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = soft.copy(alpha = 0.8f))
        }
    }
}

/** ردیف گزینه در مرور: درست سبز با تیک، انتخاب غلط کاربر قرمز با ضربدر؛ بدون زیرخط. */
@Composable
fun ReviewOptionRow(number: Int, text: String, isCorrect: Boolean, isMine: Boolean, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val green = answerGreen()
    val red = answerRed()
    val tone = when {
        isCorrect -> green
        isMine -> red
        else -> null
    }
    val body = MaterialTheme.typography.bodyLarge.let { if (it.fontSize < MIN_BODY) it.copy(fontSize = MIN_BODY) else it }
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(tone?.copy(alpha = 0.10f) ?: Color.Transparent)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(tone ?: c.surfaceVariant)
                .let { if (tone == null) it.border(1.dp, c.outlineVariant, CircleShape) else it },
            contentAlignment = Alignment.Center
        ) {
            when {
                isCorrect -> Icon(Icons.Filled.Check, contentDescription = "پاسخ درست", tint = Color.White, modifier = Modifier.size(16.dp))
                isMine -> Icon(Icons.Filled.Close, contentDescription = "پاسخ شما", tint = Color.White, modifier = Modifier.size(16.dp))
                else -> Text(AnswerSheetParser.fa(number), style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
            }
        }
        AnswerText(
            com.example.data.exam.SourceText.strip(text),
            style = body,
            color = tone ?: c.onSurface,
            fontWeight = if (isCorrect) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
    }
}

/** صورت سؤال بدون پیوند خام؛ اگر شکل واقعی داشته باشد، شکل زیرش رسم می‌شود و توصیف متنی فقط برای TalkBack است. */
@Composable
fun QuestionStem(questionId: String, text: String, style: TextStyle, color: Color, modifier: Modifier = Modifier) {
    val split = remember(questionId, text) { com.example.data.exam.QuestionDisplayText.forQuestion(questionId, text) }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AnswerText(split.text, style = style, color = color)
        QuestionFigure(questionId, split.figureDescription)
    }
}

/** شکل ون سؤال (اگر ثبت شده باشد). */
@Composable
fun QuestionFigure(questionId: String, description: String? = null, modifier: Modifier = Modifier) {
    val spec = remember(questionId) { VennFigures1406.forQuestion(questionId) } ?: return
    VennFigure(spec, description ?: spec.description, modifier)
}

@Composable
fun VennFigure(spec: VennFigures1406.Spec, description: String, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val dark = c.surface.luminance() < 0.5f
    val line = if (dark) Color(0xFFDCE4EE) else Color(0xFF26303C)
    val hatch = c.primary
    val measurer = rememberTextMeasurer()
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceVariant.copy(alpha = if (dark) 0.35f else 0.5f))
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .aspectRatio(VennFigures1406.WIDTH / VennFigures1406.HEIGHT)
                .semantics { contentDescription = "شکل سؤال: $description" }
        ) {
            val k = size.width / VennFigures1406.WIDTH
            fun circlePath(ci: VennFigures1406.Circle) = Path().apply {
                addOval(Rect(Offset(ci.cx * k, ci.cy * k), ci.r * k))
            }
            val inset = 8f * k
            val universe = Path().apply { addRect(Rect(inset, inset, size.width - inset, size.height - inset)) }
            val circles = spec.circles.map { circlePath(it) }
            // ناحیهٔ هر ماسک = اشتراک دایره‌های داخل ماسک − دایره‌های بیرون آن (داخل مستطیل مرجع)
            spec.shaded.forEach { mask ->
                var region = Path().apply { addPath(universe) }
                circles.forEachIndexed { i, p ->
                    val next = Path()
                    next.op(region, p, if (mask and (1 shl i) != 0) PathOperation.Intersect else PathOperation.Difference)
                    region = next
                }
                drawPath(region, hatch.copy(alpha = 0.16f))
                clipPath(region) {
                    val step = 9f * k
                    var x = -size.height
                    while (x < size.width + size.height) {
                        drawLine(hatch.copy(alpha = 0.85f), Offset(x, size.height), Offset(x + size.height, 0f), strokeWidth = 1.6f * k)
                        x += step
                    }
                }
            }
            val stroke = Stroke(width = 2f * k)
            if (spec.drawUniverse) drawPath(universe, line.copy(alpha = 0.7f), style = Stroke(width = 1.5f * k))
            circles.forEach { drawPath(it, line, style = stroke) }
            val labelStyle = TextStyle(fontSize = (15f * k / density).sp, fontWeight = FontWeight.Bold, color = line)
            spec.circles.forEach { ci ->
                val m = measurer.measure(ci.label, labelStyle)
                drawText(m, topLeft = Offset(ci.labelX * k - m.size.width / 2f, ci.labelY * k - m.size.height / 2f))
            }
            spec.universe?.let { u ->
                val m = measurer.measure(u, labelStyle)
                drawText(m, topLeft = Offset(inset + 6f * k, inset + 4f * k))
            }
        }
    }
}
