package com.example.ui.calm.reading

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.em

/*
 * «یک جای مشترک» برای فونت عبارت‌های عربی در همهٔ صفحه‌ها:
 *  • CalmTheme مقدار [LocalArabicFont] را از تنظیمات › «فونت عبارات عربی» فراهم می‌کند؛
 *  • متن درس، جدول‌ها، کارت‌ها، گزینه‌های تست، پاسخ تشریحی، دفترچهٔ حفظی و شکل‌ها همه از همین می‌خوانند.
 * فقط تکه‌های عربی (ArabicScript) قلم و اندازهٔ جدا می‌گیرند؛ قلم فارسی برنامه دست نمی‌خورد.
 */

@Immutable
data class ArabicFontSpec(
    /** فونت تکه‌های عربی عادی. */
    val family: FontFamily,
    /** فونت آیه‌های داخل ﴿ ﴾. */
    val verseFamily: FontFamily,
    /** ضریب اندازهٔ متن عربی نسبت به متن فارسی کنارش. */
    val scale: Float,
    /**
     * آیا «حرکات رنگی» با این قلم بی‌خطر است؟ فقط قلم عربیِ مخصوص؛ با قلم برنامه/گوشی رنگ جدای حرکت
     * پیوستگی حروف را می‌شکند و حرکات هم‌رنگ متن می‌مانند.
     */
    val marksColorSafe: Boolean = false
) {
    companion object {
        val Default: ArabicFontSpec by lazy(LazyThreadSafetyMode.PUBLICATION) {
            ArabicFontSpec(
                family = ArabicFontStore.builtInFamily(ArabicFontChoice.DEFAULT),
                verseFamily = ArabicFontStore.builtInFamily(ArabicFontChoice.DEFAULT),
                scale = ArabicFontConfig.DEFAULT_SCALE
            )
        }
    }
}

/** null یعنی بیرون از CalmTheme (مثلاً پیش‌نمایش)؛ آنجا مستقیم از انبار تنظیمات خوانده می‌شود. */
val LocalArabicFont = compositionLocalOf<ArabicFontSpec?> { null }

/** فونت عربیِ فعلی (تنظیم کاربر). */
@Composable
fun currentArabicFont(): ArabicFontSpec {
    LocalArabicFont.current?.let { return it }
    val store = rememberArabicFontStore()
    val cfg = store.config
    return remember(cfg) { store.spec(cfg) }
}

/**
 * قلم و اندازهٔ عربی را روی تکه‌های عربی [text] می‌گذارد.
 * @param strict true: فقط تکه‌هایی که بی‌شک عربی‌اند (حرکت، ة/أ/إ/ؤ/ئ/ٱ/ى، آیه) — برای متن‌های عمومی برنامه
 *   تا کلمهٔ فارسیِ تایپ‌شده با «ي/ك» عربی، قلم فارسی‌اش را از دست ندهد.
 */
fun AnnotatedString.Builder.applyArabicFont(text: String, spec: ArabicFontSpec, strict: Boolean = true, extraScale: Float = 1f) {
    for (r in ArabicScript.fontRuns(text, strict)) {
        addStyle(
            SpanStyle(
                fontFamily = if (r.isVerse && !ArabicScript.verseNeedsRegularFont(text, r)) spec.verseFamily else spec.family,
                fontSize = (spec.scale * extraScale).em
            ),
            r.start,
            r.end
        )
    }
}

/** همان متن با فونت عربی روی تکه‌های عربی؛ اگر عربی ندارد، خودِ متن (بدون هزینه). */
fun arabicStyled(text: AnnotatedString, spec: ArabicFontSpec, strict: Boolean = true): AnnotatedString {
    if (ArabicScript.fontRuns(text.text, strict).isEmpty()) return text
    return buildAnnotatedString {
        append(text)
        applyArabicFont(text.text, spec, strict)
    }
}

fun arabicStyled(text: String, spec: ArabicFontSpec, strict: Boolean = true): AnnotatedString =
    arabicStyled(AnnotatedString(text), spec, strict)

/** برای Text(...) معمولی: متن را با فونت عربی کاربر برمی‌گرداند. */
@Composable
fun rememberArabicStyled(text: String, strict: Boolean = true): AnnotatedString {
    val spec = currentArabicFont()
    return remember(text, spec, strict) { arabicStyled(text, spec, strict) }
}
