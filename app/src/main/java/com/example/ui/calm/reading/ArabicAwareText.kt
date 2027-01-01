package com.example.ui.calm.reading

import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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

/*
 * «Text» همهٔ صفحه‌ها: همان Text معمولی، فقط تکه‌های عربیِ بی‌شک (حرکت‌دار، ة/أ/إ/ؤ/ئ/ٱ/ى، آیه)
 * با «فونت عبارات عربی» کاربر نوشته می‌شوند. فایل‌ها با
 *   import com.example.ui.calm.reading.ArabicAwareText as Text
 * از آن استفاده می‌کنند، پس هیچ جدول، شکل یا کارتی جا نمی‌ماند.
 * متن بدون عربی مستقیم به Text معمولی می‌رود (بدون هزینهٔ اضافه).
 */

@Composable
fun ArabicAwareText(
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
    // v78.5: lone / doubled vowel marks get a base (tatweel) / are collapsed before shaping
    @Suppress("NAME_SHADOWING") val text = remember(text) { ArabicMarkFix.fix(text) }
    if (text.isEmpty()) {
        M3Text(
            text = text, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle,
            fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing,
            textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight,
            overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines,
            onTextLayout = onTextLayout, style = style
        )
        return
    }
    val spec = currentArabicFont()
    // lesson-perf: نتیجه با کش سراسری؛ هر ردیف فهرست که دوباره دیده می‌شود (Lazy) یا هر صفحه که دوباره باز می‌شود،
    // تشخیص عربی (ArabicScript.fontRuns، تا سه بار برای هر متن) را از نو روی ترد UI اجرا نمی‌کند.
    // perf-jank: متنی که نه حرکت دارد نه حرف مخصوص عربی (تقریباً همهٔ برچسب‌های فارسی) بی‌کش و بی‌تخصیص رد می‌شود.
    val styled = remember(text, spec) { if (!ArabicFastPath.mayHaveArabic(text)) null else ArabicStyledCache.styledOrNull(text, spec) }
    if (styled == null) {
        M3Text(
            text = text, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle, fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing, textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight, overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines, onTextLayout = onTextLayout, style = style
        )
    } else {
        M3Text(
            text = styled, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle, fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing, textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight, overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines, onTextLayout = onTextLayout ?: EmptyTextLayout, style = style
        )
    }
}

@Composable
fun ArabicAwareText(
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
    val spec = currentArabicFont()
    val styled = remember(text, spec) {
        // v78.5: plain annotated text (no spans) gets the same vowel-mark repair as a String
        val t = if (text.spanStyles.isEmpty() && text.paragraphStyles.isEmpty() && ArabicMarkFix.needsFix(text.text)) AnnotatedString(ArabicMarkFix.fix(text.text)) else text
        // متنی که خودش قبلاً فونت گرفته (مثل متن درس) دست نمی‌خورد
        if (!ArabicFastPath.mayHaveArabic(t.text) || t.spanStyles.any { it.item.fontFamily != null }) t
        else arabicStyled(t, spec, true)
    }
    M3Text(
text = styled, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle, fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing, textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight, overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines, inlineContent = inlineContent, onTextLayout = onTextLayout, style = style
    )
}

/** حافظهٔ کم (onTrimMemory). */
internal fun trimArabicStyledCache() = ArabicStyledCache.clear()

/** کش «متن ← متن با فونت عربی (یا بدون تکهٔ عربی)» برای [ArabicAwareText]؛ قواعد تشخیص همان ArabicScript است. */
private object ArabicStyledCache {
    private const val MAX_ENTRIES = 4096
    private const val MAX_TEXT_LENGTH = 4000
    /** نشانهٔ «تکهٔ عربی ندارد» (نمونهٔ یکتا؛ arabicStyled هرگز همین نمونه را برنمی‌گرداند). */
    private val NONE = AnnotatedString("")
    private val map = object : LinkedHashMap<Pair<String, ArabicFontSpec>, AnnotatedString>(256, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Pair<String, ArabicFontSpec>, AnnotatedString>?): Boolean =
            size > MAX_ENTRIES
    }

    fun clear() { synchronized(map) { map.clear() } }

    fun styledOrNull(text: String, spec: ArabicFontSpec): AnnotatedString? {
        if (text.length > MAX_TEXT_LENGTH) return compute(text, spec)
        val key = text to spec
        synchronized(map) { map[key] }?.let { return if (it === NONE) null else it }
        val result = compute(text, spec)
        synchronized(map) { map[key] = result ?: NONE }
        return result
    }

    private fun compute(text: String, spec: ArabicFontSpec): AnnotatedString? =
        if (ArabicScript.fontRuns(text, true).isEmpty()) null else arabicStyled(text, spec, true)
}

/**
 * perf-jank: پیش‌بررسی یک‌گذره و بی‌تخصیص پیش از [ArabicScript.fontRuns] (خودِ قواعد تشخیص دست نمی‌خورد).
 * [ArabicScript.runs] کلمه‌ای را عربی می‌داند که دست‌کم دو حرکت یا یک حرف مخصوص عربی (ة ي ك ى إ ٱ) داشته باشد و
 * کلمهٔ «پل» فقط بین دو کلمهٔ عربی است؛ پس متنی که هیچ‌کدام را ندارد قطعاً تکهٔ عربی ندارد.
 * false یعنی «قطعاً بی‌عربی»؛ true فقط یعنی «باید با ArabicScript بررسی شود».
 */
private val EmptyTextLayout: (TextLayoutResult) -> Unit = {}

internal object ArabicFastPath {
    fun mayHaveArabic(text: CharSequence): Boolean {
        val len = text.length
        for (i in 0 until len) {
            val c = text[i]
            if (c < '\u0621') continue
            if (c == '\u0629' || c == '\u064A' || c == '\u0643' || c == '\u0649' || c == '\u0625' || c == '\u0671' ||
                ArabicScript.isHarakat(c)
            ) return true
        }
        return false
    }
}
