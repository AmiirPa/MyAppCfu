package com.example.ui.calm.art

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.example.data.curriculum.Grade
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * خوانایی قاب‌های پهن کتاب/درس: برای هر کتاب، هر پایه، هر جابه‌جایی فام درس و هر دو تم،
 * پردهٔ سمت متن باید روشن‌ترین زمینهٔ ممکن زیر متن سفید را به زیر حد کنتراست برساند،
 * و ناحیهٔ هنر هرگز از فاصلهٔ متن قاب‌ها پهن‌تر نشود.
 */
class HeroLegibilityTest {
    private val subjects = listOf(
        "farsi", "negaresh", "fonoon", "arooz", "arabic", "dini", "quran", "hedyeh", "payam", "english", "math",
        "science", "philosophy", "logic", "sociology", "social_psych_econ", "history", "history_geo", "geography",
        "psychology", "economics", "social_identity", "general_humanities", "farhangian", "social_studies",
        "tafakkor", "media_environment", "karfan", "defa", "honar", "study_methods", "unknown_subject"
    )
    private val deep = Color(0xFF070A12)

    private fun contrastWithWhite(l: Float) = 1.05f / (l + 0.05f)

    @Test
    fun scrimKeepsWhiteTextReadableOnEveryBookAndLessonArt() {
        val failures = mutableListOf<String>()
        for (s in subjects) for (g in Grade.entries) for (hue in listOf(-12f, 0f, 12f)) for (dark in listOf(false, true)) {
            val spec = bookArtSpec(s, g)
            var c0 = spec.c0.shift(hue * 0.6f, 1f, 1f)
            var c1 = spec.c1.shift(hue, 1f, 1f)
            var c2 = spec.c2.shift(-hue, 1f, 1f)
            if (dark) { c0 = lerp(c0, deep, 0.28f); c1 = lerp(c1, deep, 0.2f); c2 = lerp(c2, deep, 0.12f) }
            val a = heroScrimAlpha(c0, c1, c2)
            val under = lerp(heroWorstBackground(c0, c1, c2), heroScrimColor(c0, c1, c2), a).luminance()
            // متن اصلی ≥ ۴٫۵:۱ (عنوان‌ها درشت‌اند و ۳:۱ کافی است؛ این حد برای متن ریز هم امن است)
            if (contrastWithWhite(under) < 4.5f) failures += "$s/$g hue=$hue dark=$dark L=$under a=$a"
        }
        assertTrue("کنتراست ناکافی: ${failures.take(10)}", failures.isEmpty())
    }

    @Test
    fun artZoneNeverWiderThanReservedTextGap() {
        for (density in listOf(1f, 2f, 2.625f, 3f, 4f)) for (wDp in listOf(280f, 320f, 360f, 411f, 600f, 840f)) {
            val zone = heroArtZoneWidthPx(wDp * density, density) / density
            assertTrue("zone=$zone dp > ${HERO_ART_ZONE_DP}dp", zone <= HERO_ART_ZONE_DP + 0.01f)
            assertTrue("zone too wide for ${wDp}dp", zone <= wDp * 0.4f + 0.01f)
        }
    }
}
