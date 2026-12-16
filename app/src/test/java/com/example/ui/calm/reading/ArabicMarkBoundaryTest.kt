package com.example.ui.calm.reading

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.isSpecified
import com.example.ui.calm.ReadingDecor
import com.example.ui.calm.applyArabicDecor
import com.example.ui.theme.DiacriticsColorPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * v58.3 (b564): حرکات جدا از حرف و حروف ناپیوسته («کَتَبَ» مثل «کـتـبَ»). حرف و نشانه‌های ترکیبی‌اش
 * باید در یک تکهٔ شکل‌دهی بمانند: هیچ مرز قلم/اندازه/وزن، و با قلم برنامه/گوشی هیچ مرز رنگی،
 * درست پیش از یک نشانهٔ ترکیبی نیفتد.
 */
class ArabicMarkBoundaryTest {

    private val samples = listOf(
        "كَتَبَ",
        "رُسُلُ",
        "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ",
        "خَلَقَ الْإِنْسانَ مِنْ عَلَقٍ",
        "نیمی از اشتباه‌ها: «عَلِمَ» (دانست) و «عُلِمَ» (دانسته شد) و «عَلَّمَ» (یاد داد).",
        "آیه: ﴿ اقْرَأْ بِاسْمِ رَبِّكَ الَّذِي خَلَقَ ﴾ را بخوان",
        // همزهٔ بالا (U+0654)، مد (U+0653) و نشانهٔ قرآنی (U+06E1) پس از حرف عربی
        "السَّماءُ وَالْماءٓ وَقُلْ\u06E1 هُوَ",
        "كَلِمَةٌ\u0654 جَدِيدَةٌ",
        "واژهٔ «كُتُبٌ» جمعِ «كِتابٌ» است؛ خانهٔ ما"
    )

    private fun metricBoundariesOk(s: AnnotatedString) {
        val t = s.text
        for (r in s.spanStyles) {
            val st = r.item
            val metric = st.fontFamily != null || st.fontSize.isSpecified || st.fontWeight != null
            if (!metric) continue
            if (r.end < t.length) assertFalse("span ends before a mark in «$t» at ${r.end}", ArabicScript.isCombiningMark(t[r.end]))
            if (r.start in 1 until t.length) assertFalse("span starts on a mark in «$t» at ${r.start}", ArabicScript.isCombiningMark(t[r.start]))
        }
    }

    @Test
    fun runs_never_split_a_letter_from_its_marks() {
        for (s in samples) {
            for (run in ArabicScript.runs(s) + ArabicScript.fontRuns(s)) {
                if (run.end < s.length) assertFalse("«$s» run ends before mark", ArabicScript.isCombiningMark(s[run.end]))
                if (run.start > 0) {
                    val prev = s[run.start - 1]
                    assertFalse("«$s» run starts inside a word", ArabicScript.isArabicScriptLetter(prev) || ArabicScript.isCombiningMark(prev))
                }
            }
        }
    }

    @Test
    fun diacritized_words_are_one_run_each() {
        assertEquals(listOf("كَتَبَ"), ArabicScript.runs("كَتَبَ").map { "كَتَبَ".substring(it.start, it.end) })
        val s = "السَّماءُ وَالْماءٓ"
        assertEquals(listOf(s), ArabicScript.runs(s).map { s.substring(it.start, it.end) })
        val q = "وَقُلْ\u06E1 هُوَ"
        assertEquals(listOf(q), ArabicScript.runs(q).map { q.substring(it.start, it.end) })
    }

    @Test
    fun persian_hamza_above_on_heh_stays_persian() {
        assertTrue(ArabicScript.runs("خانهٔ ما و مدرسهٔ ما").isEmpty())
        assertTrue(ArabicScript.fontRuns("واژهٔ کلیدی").isEmpty())
    }

    @Test
    fun expand_over_marks_covers_trailing_marks_and_pulls_in_the_base() {
        val t = "كَتَبَ"
        assertEquals(0 to 6, ArabicScript.expandOverMarks(t, 0, 5))
        assertEquals(0 to 2, ArabicScript.expandOverMarks(t, 1, 2))
        assertEquals(2 to 4, ArabicScript.expandOverMarks(t, 2, 3))
        assertEquals(0 to 0, ArabicScript.expandOverMarks("", 0, 3))
    }

    @Test
    fun arabic_font_spans_never_end_before_a_mark() {
        val spec = ArabicFontSpec(FontFamily.Serif, FontFamily.Monospace, 1.1f)
        for (s in samples) metricBoundariesOk(arabicStyled(s, spec, strict = true))
    }

    private fun decor(safe: Boolean) = ReadingDecor(
        coloredHarakat = true,
        palette = DiacriticsColorPalette.entries.first(),
        isDark = true,
        arabicScale = 1f,
        underlineColor = null,
        markBackground = Color.Transparent,
        arabicFamily = FontFamily.Serif,
        verseFamily = FontFamily.Monospace,
        marksColorSafe = safe
    )

    @Test
    fun reader_decor_with_app_or_phone_font_adds_no_per_mark_spans() {
        for (s in samples) {
            val built = buildAnnotatedString { append(s); applyArabicDecor(s, decor(safe = false)) }
            metricBoundariesOk(built)
            // هیچ رنگ جدایی روی حرکت نیست (رنگ جدا حرف و حرکت را دو تکه می‌کشد)
            assertTrue(built.spanStyles.none { it.item.color != Color.Unspecified })
        }
    }

    @Test
    fun reader_decor_with_dedicated_arabic_font_colors_marks_only_inside_arabic_runs() {
        for (s in samples) {
            val built = buildAnnotatedString { append(s); applyArabicDecor(s, decor(safe = true)) }
            metricBoundariesOk(built)
            val runs = ArabicScript.runs(s)
            for (r in built.spanStyles.filter { it.item.color != Color.Unspecified }) {
                assertTrue(ArabicScript.isHarakat(s[r.start]))
                assertTrue(runs.any { r.start >= it.start && r.end <= it.end })
            }
        }
        val s = "كَتَبَ"
        val built = buildAnnotatedString { append(s); applyArabicDecor(s, decor(safe = true)) }
        assertEquals(3, built.spanStyles.count { it.item.color != Color.Unspecified })
    }
}
