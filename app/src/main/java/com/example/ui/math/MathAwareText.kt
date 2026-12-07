package com.example.ui.math

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import com.example.ui.components.BidiFormatter

/**
 * جایگزین «Text» برای هر متن آموزشی که ممکن است فرمول داشته باشد (سؤال، گزینه، پاسخ تشریحی، کارت، دیالوگ).
 *
 * Drop-in replacement for `Text` on any educational string that may contain LaTeX. Text without formulas is drawn
 * exactly as before (same `Text` call, zero overhead); prose keeps its own direction, inline formulas become
 * isolated LTR islands, and display formulas are drawn by the native [MathFormula] renderer.
 * [formatProse] lets a screen keep its own prose pipeline (for example BidiFormatter) for the non-math parts.
 */
@Composable
fun MathAwareText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    persianDigits: Boolean = BidiFormatter.usePersianDigits,
    formatProse: (String) -> String = { it }
) {
    val hasMath = remember(text) { MathSegmenter.mayContainMath(text) && MathEngine.containsMath(text) }
    if (!hasMath) {
        Text(text, modifier = modifier, style = style, color = color, fontWeight = fontWeight)
        return
    }
    val blocks = remember(text) { MathEngine.blocks(text) }
    // same colour resolution as Text (explicit colour → style colour → LocalContentColor), so a display formula
    // always matches the prose around it (also inside tinted cards whose content colour is not onSurface)
    val ink = color.takeOrElse { style.color.takeOrElse { LocalContentColor.current } }
    val formulaSize = if (style.fontSize.isSpecified) style.fontSize else 18.sp
    Column(modifier) {
        blocks.forEach { b ->
            when (b) {
                is MathEngine.MathBlock.Prose -> {
                    val shown = remember(b.text, persianDigits) { MathEngine.formatPlain(b.text, persianDigits, formatProse) }
                    Text(shown, style = style, color = ink, fontWeight = fontWeight)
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
