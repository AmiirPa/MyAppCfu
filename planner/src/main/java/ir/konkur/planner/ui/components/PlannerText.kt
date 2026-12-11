package ir.konkur.planner.ui.components

import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.material3.Text as M3Text

/**
 * «فونت عبارات عربی» of the host app inside the planner's screens (one Arabic font everywhere).
 * The planner module cannot see the host's settings, so the host (MainActivity theme) installs [styler]: it returns the text
 * with the user's chosen Arabic font on the Arabic runs (the host's own detector, ArabicScript), or the same instance when the
 * text has no Arabic. null = not installed (planner opened without the host theme) → plain text, as before.
 */
object PlannerArabicFont {
    var styler: ((AnnotatedString) -> AnnotatedString)? by mutableStateOf(null)

    /** [text] with the Arabic font applied (pure; for measuring text the same way it is drawn, e.g. [AutoText]). */
    fun style(text: AnnotatedString): AnnotatedString {
        val s = styler ?: return text
        if (text.spanStyles.any { it.item.fontFamily != null }) return text
        return runCatching { s(text) }.getOrDefault(text)
    }

    /** cheap pre-check: Arabic harakat or Arabic-only letters — anything else never gets the Arabic font. */
    fun mayHaveArabic(text: CharSequence): Boolean =
        text.any { it in '\u064B'..'\u0652' || it == '\u0670' || it in "ةيكىإٱأؤئ" || it == '﴿' }
}

/**
 * The planner's `Text`: files import it as `import ir.konkur.planner.ui.components.PlannerText as Text`, so every row, chip,
 * card and dialog of the planner draws Arabic phrases (lesson titles like «ذاكَ هُوَ اللّٰهُ») in the user's Arabic font.
 */
@Composable
fun PlannerText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = LocalTextStyle.current
) {
    val styler = PlannerArabicFont.styler
    val styled = remember(text, styler) {
        if (styler == null || !PlannerArabicFont.mayHaveArabic(text)) null
        else PlannerArabicFont.style(AnnotatedString(text)).takeIf { it.spanStyles.isNotEmpty() }
    }
    if (styled == null) {
        M3Text(text = text, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle, fontWeight = fontWeight,
            fontFamily = fontFamily, letterSpacing = letterSpacing, textDecoration = textDecoration, textAlign = textAlign,
            lineHeight = lineHeight, overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines,
            onTextLayout = onTextLayout, style = style)
    } else {
        M3Text(text = styled, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle, fontWeight = fontWeight,
            fontFamily = fontFamily, letterSpacing = letterSpacing, textDecoration = textDecoration, textAlign = textAlign,
            lineHeight = lineHeight, overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines,
            onTextLayout = onTextLayout ?: {}, style = style)
    }
}

@Composable
fun PlannerText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    inlineContent: Map<String, InlineTextContent> = mapOf(),
    onTextLayout: (TextLayoutResult) -> Unit = {},
    style: TextStyle = LocalTextStyle.current
) {
    val styler = PlannerArabicFont.styler
    val styled = remember(text, styler) {
        if (styler == null || !PlannerArabicFont.mayHaveArabic(text.text)) text else PlannerArabicFont.style(text)
    }
    M3Text(text = styled, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle, fontWeight = fontWeight,
        fontFamily = fontFamily, letterSpacing = letterSpacing, textDecoration = textDecoration, textAlign = textAlign,
        lineHeight = lineHeight, overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines,
        inlineContent = inlineContent, onTextLayout = onTextLayout, style = style)
}
