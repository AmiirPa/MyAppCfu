package com.example.ui.calm.reading

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import java.io.File

/*
 * قلم عربی خود اندروید (Noto Naskh Arabic سیستم) برای تکه‌های عربیِ حرکت‌دار، وقتی قلم برنامه «فونت گوشی» است.
 *
 * چرا: FontFamily.Default روی بعضی گوشی‌ها یک قلم فارسیِ رابط کاربری است (یا حروف را از یک قلم و حرکات را
 * از قلم جایگزین دیگری می‌گیرد)؛ آن‌وقت حرکات جدا از حرف کشیده می‌شوند و پیوستگی حروف می‌شکند
 * («کَتَبَ» مثل «کـتـبَ»). حروف و حرکاتِ یک کلمه باید با یک قلم شکل بگیرند؛ قلم نسخ خود اندروید
 * هر دو را دارد و جای حرکات را درست می‌گذارد. شهرزاد پیش‌فرض نمی‌شود.
 * اگر فایل قلم سیستم پیدا یا خوانده نشد، همان FontFamily.Default می‌ماند.
 */
object SystemArabicFont {

    /** نام فایل‌های قلم نسخ اندروید، به ترتیب ترجیح (نسخهٔ غیر UI جای بیشتری برای حرکات دارد). */
    internal val REGULAR_CANDIDATES = listOf(
        "NotoNaskhArabic-Regular.ttf",
        "NotoNaskhArabicUI-Regular.ttf",
        "DroidNaskh-Regular.ttf"
    )

    private const val FONTS_DIR = "/system/fonts"

    /** قلم نسخ سیستم، یا FontFamily.Default اگر در دسترس نبود. */
    val family: FontFamily by lazy(LazyThreadSafetyMode.PUBLICATION) { load() ?: FontFamily.Default }

    private fun load(): FontFamily? = runCatching {
        val file = REGULAR_CANDIDATES.asSequence()
            .map { File(FONTS_DIR, it) }
            .firstOrNull { it.isFile && it.canRead() && it.length() > 0 }
            ?: return null
        val tf = android.graphics.Typeface.createFromFile(file) ?: return null
        FontFamily(androidx.compose.ui.text.font.Typeface(tf))
    }.getOrNull()

    /**
     * متن برچسب شکل‌ها: با «فونت گوشی» (FontFamily.Default) کلمه‌های حرکت‌دار قلم نسخ اندروید را می‌گیرند
     * تا حرکت روی حرف بماند؛ با هر قلم انتخابی دیگر متن دست نمی‌خورد.
     */
    fun shapeMarkedWords(text: String, family: FontFamily?): AnnotatedString {
        if (family != null && family != FontFamily.Default) return AnnotatedString(text)
        val ranges = ArabicScript.markedWordRanges(text)
        if (ranges.isEmpty()) return AnnotatedString(text)
        val naskh = this.family
        return buildAnnotatedString {
            append(text)
            for (r in ranges) addStyle(SpanStyle(fontFamily = naskh), r.first, r.last + 1)
        }
    }
}
