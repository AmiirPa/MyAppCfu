package com.example.ui.learn

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.drawText
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.em
import com.example.ui.calm.reading.ArabicFontSpec
import com.example.ui.calm.reading.ArabicScript
import com.example.ui.calm.reading.LocalFigureFontFamily
import com.example.ui.calm.reading.SystemArabicFont
import com.example.ui.calm.reading.currentArabicFont

/*
 * متن داخل نمودارهای درس: قلم «فونت شکل‌ها و نمودارها» (از ProvideFigureFont در تایپوگرافی) و
 * تکه‌های عربی با «فونت عبارات عربی». هر کلمهٔ حرکت‌دار یک‌جا با یک قلم شکل می‌گیرد تا حرکت روی حرفش
 * بماند (هیچ مرز سبکی بین حرف و نشانه‌اش نمی‌افتد؛ رنگ جدای حرکت‌ها ساخته نمی‌شود).
 */

/** متن شکل با قلم عربی روی تکه‌های عربی. [arabic]=true یعنی کل متن عربی است (کلمهٔ کلیدی، صیغه، گزینه). */
internal fun figureAnnotated(text: String, spec: ArabicFontSpec, figureFamily: FontFamily?, arabic: Boolean = false): AnnotatedString {
    if (text.isEmpty()) return AnnotatedString(text)
    val hasArabicLetters = text.any { ArabicScript.isArabicScriptLetter(it) }
    if (arabic && hasArabicLetters) {
        return buildAnnotatedString {
            append(text)
            addStyle(SpanStyle(fontFamily = spec.family, fontSize = spec.scale.em), 0, text.length)
        }
    }
    val runs = ArabicScript.fontRuns(text, strict = false)
    val marked = ArabicScript.markedWordRanges(text)
    if (runs.isEmpty() && marked.isEmpty()) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text)
        for (r in runs) {
            addStyle(SpanStyle(fontFamily = if (r.isVerse) spec.verseFamily else spec.family, fontSize = spec.scale.em), r.start, r.end)
        }
        // کلمهٔ کوتاه حرکت‌دار بیرون از تکهٔ عربی (مثل «بَ»): با فونت گوشی، حرف و حرکت با قلم نسخ اندروید
        val phoneFont = figureFamily == null || figureFamily == FontFamily.Default
        if (phoneFont) {
            for (m in marked) {
                if (runs.none { m.first >= it.start && m.last < it.end }) {
                    addStyle(SpanStyle(fontFamily = SystemArabicFont.family), m.first, m.last + 1)
                }
            }
        }
    }
}

/**
 * رنگ یک بخش از کلمهٔ عربی (مثل شناسهٔ صیغه) فقط با رنگ (بدون تغییر قلم/وزن تا پیوستگی حروف نشکند)،
 * و مرزها همیشه پس از نشانه‌های ترکیبی حرف.
 */
internal fun AnnotatedString.Builder.colorRange(text: String, start: Int, end: Int, color: Color) {
    if (start >= end) return
    val (s, e) = ArabicScript.expandOverMarks(text, start, end)
    if (s < e) addStyle(SpanStyle(color = color), s, e)
}

@Composable
internal fun rememberFigureText(text: String, arabic: Boolean = false): AnnotatedString {
    val spec = currentArabicFont()
    val fig = LocalFigureFontFamily.current
    return remember(text, spec, fig, arabic) {
        // ریاضی داخل متن (رقم فارسی، «−»، جزیرهٔ چپ‌به‌راست)؛ متن عربی دست نمی‌خورد
        figureAnnotated(if (arabic) text else com.example.ui.components.MathDisplay.forDisplay(text), spec, fig, arabic)
    }
}

@Composable
internal fun FigText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = LocalContentColor.current,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    arabic: Boolean = false
) {
    Text(
        rememberFigureText(text, arabic),
        modifier = modifier,
        style = style,
        color = color,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = if (maxLines == Int.MAX_VALUE) TextOverflow.Clip else TextOverflow.Ellipsis
    )
}

@Composable
internal fun FigText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = LocalContentColor.current,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE
) {
    Text(
        text,
        modifier = modifier,
        style = style,
        color = color,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = if (maxLines == Int.MAX_VALUE) TextOverflow.Clip else TextOverflow.Ellipsis
    )
}

/**
 * بازه‌های رنگیِ یک صیغه (پیشوند و شناسه) در خودِ متن ذخیره‌شده: هر چه پیش از ریشه و هر چه پس از ریشه.
 * حرکتِ آخرین حرف ریشه همراه همان حرف می‌ماند (مرز همیشه پس از حرکات حرف پیشین است)، پس حرف ریشه
 * در همهٔ ۱۴ صیغه یک رنگ است و فقط حروف شناسه/پیشوند رنگی می‌شوند.
 */
internal fun sighaColorRanges(word: String, stem: String): List<IntRange> {
    if (word.isBlank() || stem.isBlank()) return emptyList()
    val i = word.indexOf(stem)
    if (i < 0) return emptyList()
    // پیشوند: تا اولین حرف ریشه (حرکات پیشوند جزو پیشوند)
    var s1 = i
    while (s1 in 1 until word.length && ArabicScript.isCombiningMark(word[s1])) s1++
    // پایان ریشه: بعد از حرکات آخرین حرف ریشه
    var s2 = i + stem.length
    while (s2 < word.length && ArabicScript.isCombiningMark(word[s2])) s2++
    val out = ArrayList<IntRange>(2)
    if (s1 > 0) out += 0 until s1
    if (s2 < word.length) out += s2 until word.length
    return out
}

/**
 * کلمهٔ عربی با بخش‌های رنگی، بدون شکستن پیوستگی حروف:
 * کل کلمه فقط یک بار و یک‌جا شکل می‌گیرد (یک متن، یک قلم، بی ZWJ و بی مرز سبک داخل کلمه)، بعد همان چیدمان
 * یک بار به رنگ [ink] بیرون از بازه‌های [colored] و یک بار به رنگ [accent] فقط داخل آن بازه‌ها کشیده می‌شود
 * (برش عمودی سر مرز حرف‌ها). پس حرف‌ها همان شکل وسط/آخرشان را دارند و حرکات روی حرف خودشان می‌مانند.
 */
@Composable
internal fun SplitColorArabicWord(
    word: String,
    colored: List<IntRange>,
    ink: Color,
    accent: Color,
    style: TextStyle,
    modifier: Modifier = Modifier,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE
) {
    val text = rememberFigureText(word, arabic = true)
    var layout by remember(text) { androidx.compose.runtime.mutableStateOf<androidx.compose.ui.text.TextLayoutResult?>(null) }
    Text(
        text,
        modifier = modifier.drawWithContent {
            val l = layout
            if (l == null || colored.isEmpty() || l.layoutInput.text.text != word) { drawContent(); return@drawWithContent }
            val clip = colorClipPath(l, colored, size.height)
            clipPath(clip, ClipOp.Difference) { this@drawWithContent.drawContent() }
            clipPath(clip) { drawText(l, color = accent) }
        },
        style = style,
        color = ink,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = if (maxLines == Int.MAX_VALUE) TextOverflow.Clip else TextOverflow.Ellipsis,
        onTextLayout = { layout = it }
    )
}

/** مستطیل‌های عمودی هر بازه، سطر به سطر؛ از بالای سطر تا پایینش (سطر اول از بالای کادر، سطر آخر تا پایین کادر تا حرکات بریده نشوند). */
internal fun colorClipPath(l: androidx.compose.ui.text.TextLayoutResult, ranges: List<IntRange>, height: Float): Path {
    val p = Path()
    val n = l.layoutInput.text.length
    for (r in ranges) {
        val start = r.first.coerceIn(0, n)
        val end = (r.last + 1).coerceIn(start, n)
        if (start >= end) continue
        val lines = HashMap<Int, FloatArray>()
        for (k in start until end) {
            val b = l.getBoundingBox(k)
            if (b.width <= 0f) continue
            val line = l.getLineForOffset(k)
            val acc = lines.getOrPut(line) { floatArrayOf(Float.MAX_VALUE, -Float.MAX_VALUE) }
            acc[0] = minOf(acc[0], b.left); acc[1] = maxOf(acc[1], b.right)
        }
        for ((line, x) in lines) {
            val top = if (line == 0) 0f else l.getLineTop(line)
            val bottom = if (line == l.lineCount - 1) height else l.getLineBottom(line)
            p.addRect(Rect(x[0], top, x[1], bottom))
        }
    }
    return p
}
