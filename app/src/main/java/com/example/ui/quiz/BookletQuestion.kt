package com.example.ui.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp

/**
 * v78.2 — نمای یکسانِ «دفترچهٔ کنکور» برای صورت سؤال و گزینه‌ها در همهٔ صفحه‌ها
 * (آزمون/دفترچه، تمرین، آزمونک درس، مرور پاسخ‌ها، سؤال‌های کنکور درس، لایهٔ صفحه‌کلیدی).
 * تجزیه در [QuestionLayout] است؛ این فایل فقط می‌کشد. متن هر تکه با همان موتور متن هر صفحه نوشته می‌شود
 * ([paragraph])، پس فرمول، عربی حرکت‌دار، رقم فارسی و رنگ‌های «معلم ۲۸» همان قبلی می‌مانند.
 */

/** نوشتن متن عادی با موتور ریاضی/دوجهتهٔ برنامه (همان AnswerText پاسخ‌نامه). */
@Composable
fun BookletPlainText(text: String, style: TextStyle, color: Color, modifier: Modifier = Modifier, fontWeight: FontWeight? = null) {
    com.example.ui.answers.AnswerText(text, style = style, color = color, modifier = modifier, fontWeight = fontWeight)
}

/**
 * صورت سؤال به شکل دفترچه. [paragraph] تکه‌های نثر را می‌نویسد (پیش‌فرض: موتور ریاضی برنامه)؛
 * اگر تجزیه مطمئن نباشد کل متن یک‌جا به [paragraph] می‌رود (همان نمای قبلی).
 */
@Composable
fun BookletQuestionText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight? = null,
    labelColor: Color = MaterialTheme.colorScheme.primary,
    compact: Boolean = false,
    paragraph: @Composable (String, Modifier) -> Unit = { s, m -> BookletPlainText(s, style, color, m, fontWeight) },
) {
    val parsed = remember(text) { QuestionLayout.parseCached(text) }
    if (!parsed.structured) {
        paragraph(text, modifier.fillMaxWidth())
        return
    }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 6.dp)) {
        parsed.blocks.forEach { b -> BookletBlock(b, style, color, fontWeight, labelColor, compact, paragraph) }
    }
}

@Composable
private fun BookletBlock(
    b: QuestionLayout.Block,
    style: TextStyle,
    color: Color,
    fontWeight: FontWeight?,
    labelColor: Color,
    compact: Boolean,
    paragraph: @Composable (String, Modifier) -> Unit,
) {
    when (b) {
        is QuestionLayout.Text -> paragraph(b.text, Modifier.fillMaxWidth())
        is QuestionLayout.Verse -> VerseLines(b.hemistichs, style, color, fontWeight = fontWeight, compact = compact)
        is QuestionLayout.Note -> BookletPlainText(
            b.text,
            (if (style.fontSize.isSpecified) style.copy(fontSize = style.fontSize * 0.88f) else style).copy(textAlign = TextAlign.Center),
            if (color.isSpecified) color.copy(alpha = 0.78f) else color, Modifier.fillMaxWidth(),
        )
        is QuestionLayout.Item -> Row(Modifier.fillMaxWidth().padding(start = if (compact) 0.dp else 4.dp), verticalAlignment = Alignment.Top) {
            // برچسب «الف)» پررنگ به رنگ درس، ستون ثابت‌عرض تا متن موردها زیر هم شروع شوند
            // برچسب با Text ساده (نه AnswerText): قالب‌بندی دوزبانهٔ نثر پرانتزِ پس از کشیدهٔ «هـ» را می‌انداخت
            Text(
                "\u200F" + b.label,
                modifier = Modifier.widthIn(min = if (compact) 22.dp else 30.dp).semantics { contentDescription = "مورد ${b.label.trimEnd(')')}" },
                style = style.copy(textDirection = TextDirection.Rtl),
                color = labelColor,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.width(if (compact) 3.dp else 6.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 4.dp)) {
                b.body.forEach { inner -> BookletBlock(inner, style, color, fontWeight, labelColor, compact, paragraph) }
            }
        }
    }
}

/**
 * بیت‌ها: دو مصراع کنار هم در دو ستون برابر (راست: مصراع اول)، اگر هر مصراع در نیم‌ستون یک‌خطی جا شود؛
 * وگرنه (گوشی باریک، صفحه‌کلیدی ۲۴۰×۳۲۰) زیر هم و پلکانی: مصراع اول از راست، مصراع دوم با تورفتگی از چپ.
 * تعداد فرد مصراع (شعر نو) = سطرها زیر هم.
 */
@Composable
fun VerseLines(hemistichs: List<String>, style: TextStyle, color: Color, modifier: Modifier = Modifier, fontWeight: FontWeight? = null, compact: Boolean = false) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    BoxWithConstraints(modifier.fillMaxWidth().padding(vertical = if (compact) 1.dp else 2.dp)) {
        val gap: Dp = if (compact) 10.dp else 18.dp
        val halfPx = with(density) { ((maxWidth - gap) / 2).toPx() }
        val widest = remember(hemistichs, style, fontWeight) {
            hemistichs.maxOf { h -> measurer.measure(h, style.copy(fontWeight = fontWeight ?: style.fontWeight), maxLines = 1, softWrap = false).size.width.toFloat() }
        }
        val pairs = hemistichs.size % 2 == 0
        val wideEnough = pairs && halfPx > with(density) { 110.dp.toPx() }
        // دو مصراع کنار هم اگر هر مصراع یک‌خطی در نیم‌ستون جا شود؛ تا ۱۰٪ کوچک‌تر کردن قلم بیت برای جا شدن مجاز است
        val shrink = if (wideEnough && widest > halfPx && widest * 0.9f <= halfPx && style.fontSize.isSpecified) 0.9f else 1f
        val sideBySide = wideEnough && widest * shrink <= halfPx
        val vStyle = if (shrink < 1f) style.copy(fontSize = style.fontSize * shrink, lineHeight = if (style.lineHeight.isSpecified) style.lineHeight * shrink else style.lineHeight) else style
        val fullPx = with(density) { maxWidth.toPx() }
        val rowGap = if (compact) 1.dp else 3.dp
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(rowGap)) {
            if (sideBySide) {
                hemistichs.chunked(2).forEach { (a, b) ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        Hemistich(a, vStyle, color, fontWeight, TextAlign.Center)
                        Spacer(Modifier.width(gap))
                        Hemistich(b, vStyle, color, fontWeight, TextAlign.Center)
                    }
                }
            } else if (pairs) {
                val indent = if (compact) 12.dp else 28.dp
                // پلکانی (مصراع دوم چپ‌چین) فقط وقتی هر مصراع یک‌خطی جا شود؛ وگرنه مصراع دوم راست‌چین با تورفتگی
                val stepped = widest <= fullPx - with(density) { indent.toPx() }
                hemistichs.chunked(2).forEach { (a, b) ->
                    BookletPlainText(a, style.copy(textAlign = TextAlign.Start), color, Modifier.fillMaxWidth().padding(end = if (stepped) indent else 0.dp), fontWeight)
                    BookletPlainText(b, style.copy(textAlign = if (stepped) TextAlign.End else TextAlign.Start), color, Modifier.fillMaxWidth().padding(start = indent), fontWeight)
                }
            } else {
                hemistichs.forEach { h -> BookletPlainText(h, style.copy(textAlign = TextAlign.Center), color, Modifier.fillMaxWidth(), fontWeight) }
            }
        }
    }
}

@Composable
private fun RowScope.Hemistich(text: String, style: TextStyle, color: Color, fontWeight: FontWeight?, align: TextAlign) {
    BookletPlainText(text, style.copy(textAlign = align), color, Modifier.weight(1f), fontWeight)
}

/**
 * گزینه‌ها مثل دفترچه: همه کوتاه → یک سطر، متوسط → دو‌در‌دو، بلند (یا بیت/فرمول چندسطری) → زیر هم.
 * هر خانه را خود صفحه با [option] می‌کشد (رنگ درست/غلط، انتخاب، کلیک همان قبلی)؛ [cell] اندازهٔ خانه است و
 * compact = true یعنی خانهٔ باریکِ چهارتایی (حاشیهٔ کمتر).
 * [overhead] پهنای شماره + فاصله + حاشیهٔ افقی یک ردیف گزینه در آن صفحه است.
 */
@Composable
fun BookletOptions(
    options: List<String>,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    overhead: Dp = 72.dp,
    compactOverhead: Dp = 56.dp,
    gap: Dp = 8.dp,
    rowGap: Dp = gap,
    option: @Composable (index: Int, cell: Modifier, compact: Boolean) -> Unit,
) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val widths = remember(options, style) {
            options.map { o ->
                QuestionLayout.measurableOption(com.example.data.exam.SourceText.strip(o))?.let { m ->
                    measurer.measure(m, style, maxLines = 1, softWrap = false).size.width.toFloat()
                }
            }
        }
        val arrangement = with(density) {
            QuestionLayout.arrange(widths, maxWidth.toPx(), gap.toPx(), overhead.toPx(), compactOverhead.toPx())
        }
        when (arrangement) {
            QuestionLayout.OptionArrangement.ROW -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                options.indices.forEach { i -> option(i, Modifier.weight(1f), true) }
            }
            QuestionLayout.OptionArrangement.GRID2 -> Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(rowGap)) {
                options.indices.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                        pair.forEach { i -> option(i, Modifier.weight(1f), false) }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            QuestionLayout.OptionArrangement.STACKED -> Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(rowGap)) {
                options.indices.forEach { i -> option(i, Modifier.fillMaxWidth(), false) }
            }
        }
    }
}

/**
 * متن یک گزینه: اگر گزینه بیت باشد («… / …») دو مصراع (کنار هم یا پلکانی)، وگرنه [plain] (نمای قبلی صفحه).
 */
@Composable
fun BookletOptionText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight? = null,
    plain: @Composable (String, Modifier) -> Unit = { s, m -> BookletPlainText(s, style, color, m, fontWeight) },
) {
    val verse = remember(text) { QuestionLayout.verseOf(com.example.data.exam.SourceText.strip(text)) }
    if (verse != null) VerseLines(verse, style, color, modifier, fontWeight, compact = true) else plain(text, modifier)
}

/** اندازهٔ قلم حداقل برای گزینهٔ خانهٔ باریک. */
internal val BookletCompactMin = 14.sp
