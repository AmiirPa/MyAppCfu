package com.example.ui.math

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import com.example.ui.components.BidiFormatter

/**
 * جایگزین «Text» برای هر متن آموزشی که ممکن است فرمول داشته باشد (سؤال، گزینه، پاسخ تشریحی، کارت، دیالوگ، جدول، جست‌وجو).
 *
 * THE composable of the central math engine. Every string goes through the engine, with or without LaTeX:
 *  - LaTeX display formulas are drawn by the native [MathFormula] renderer;
 *  - inline LaTeX and undelimited math in Persian prose (`یعنی A ∩ (B ∪ C)، که …`) become isolated LTR islands, so
 *    the RTL paragraph can never swap operands or push them to line ends (the bug in the past-exam review);
 *  - a line that is only one formula (a multiple-choice option) stays on one line and scrolls horizontally inside its
 *    own box when it is wider than the screen;
 *  - raw LaTeX is never shown: a formula that fails to parse is shown through the engine's readable fallback.
 * [formatProse] is the prose pipeline for the non-LaTeX parts; its default is the app's own ([MathEngine.formatProse]).
 * Pass `{ MathEngine.isolateInline(it, persianDigits) }` for text whose other characters must stay exactly as written.
 */
@Composable
fun MathAwareText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    persianDigits: Boolean = BidiFormatter.usePersianDigits,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    formatProse: (String) -> String = { MathEngine.formatProse(it, persianDigits) }
) {
    val ink = color.takeOrElse { style.color.takeOrElse { LocalContentColor.current } }
    val hasLatex = remember(text) { MathSegmenter.mayContainMath(text) && MathEngine.containsMath(text) }
    if (!hasLatex) {
        val shown = remember(text, persianDigits) { ltrLinesIsolated(runCatching { formatProse(text) }.getOrDefault(text)) }
        ProseLine(shown, modifier, style, ink, fontWeight, maxLines, overflow)
        return
    }
    val blocks = remember(text) { MathEngine.blocks(text) }
    // same colour resolution as Text (explicit colour → style colour → LocalContentColor), so a display formula
    // always matches the prose around it (also inside tinted cards whose content colour is not onSurface)
    val formulaSize = if (style.fontSize.isSpecified) style.fontSize else 18.sp
    Column(modifier) {
        blocks.forEach { b ->
            when (b) {
                is MathEngine.MathBlock.Prose -> {
                    val shown = remember(b.text, persianDigits) {
                        ltrLinesIsolated(
                            runCatching { MathEngine.formatPlain(b.text, persianDigits, formatProse) }
                                .getOrElse { MathEngine.isolateInline(b.text, persianDigits) }
                        )
                    }
                    ProseLine(shown, Modifier, style, ink, fontWeight, maxLines, overflow)
                }
                is MathEngine.MathBlock.Display -> MathFormula(
                    source = b.source,
                    fontSize = formulaSize,
                    color = ink,
                    persianDigits = persianDigits,
                    fontFamily = style.fontFamily
                )
            }
        }
    }
}

/** Whatever prose pipeline a caller passes, a line with no RTL letter is one LTR isolate in this RTL app. */
private fun ltrLinesIsolated(s: String): String =
    if (s.indexOf('\n') < 0) MathEngine.isolateLtrLine(s) else s.split('\n').joinToString("\n") { MathEngine.isolateLtrLine(it) }

/** Prose, or a lone formula kept on one line with its own horizontal scroll (never the whole screen). */
@Composable
private fun ProseLine(
    shown: String,
    modifier: Modifier,
    style: TextStyle,
    ink: Color,
    fontWeight: FontWeight?,
    maxLines: Int,
    overflow: TextOverflow
) {
    val standalone = remember(shown) { MathEngine.isStandaloneFormulaLine(shown) }
    if (standalone && maxLines == Int.MAX_VALUE) {
        Box(modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            Text(shown, style = style, color = ink, fontWeight = fontWeight, softWrap = false)
        }
    } else {
        // فونت عبارات عربی (تنظیمات): فقط تکه‌های عربیِ نثر؛ فرمول‌ها و قلم فارسی دست نمی‌خورند.
        val prose = com.example.ui.calm.reading.rememberArabicStyled(shown)
        Text(prose, modifier = modifier, style = style, color = ink, fontWeight = fontWeight, maxLines = maxLines, overflow = overflow)
    }
}
