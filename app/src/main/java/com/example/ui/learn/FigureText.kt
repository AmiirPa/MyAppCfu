package com.example.ui.learn

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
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
