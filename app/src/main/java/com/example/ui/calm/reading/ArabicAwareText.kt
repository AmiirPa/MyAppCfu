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
text = styled, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle, fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing, textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight, overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines, onTextLayout = onTextLayout ?: {}, style = style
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
        // متنی که خودش قبلاً فونت گرفته (مثل متن درس) دست نمی‌خورد
        if (!ArabicFastPath.mayHaveArabic(text.text) || text.spanStyles.any { it.item.fontFamily != null }) text
        else arabicStyled(text, spec, true)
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
internal object ArabicFastPath {
    private const val ARABIC_ONLY = "\u0629\u064A\u0643\u0649\u0625\u0671"

    fun mayHaveArabic(text: CharSequence): Boolean {
        for (i in 0 until text.length) {
            val c = text[i]
            if (c < '\u0621') continue
            if (ArabicScript.isHarakat(c) || ARABIC_ONLY.indexOf(c) >= 0) return true
        }
        return false
    }
}
