package com.example.ui.calm.reading

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** perf-jank: the fast path may only skip texts that [ArabicScript] itself finds no Arabic run in. */
class ArabicFastPathTest {

    @Test
    fun persianLabelsSkip() {
        for (t in listOf("امروز", "برنامه‌ی امروز", "تنظیمات", "درس ۳: کار و تلاش", "ریاضی و آمار ۱", "Vision 1", "")) {
            assertFalse(t, ArabicFastPath.mayHaveArabic(t))
            assertTrue(t, ArabicScript.fontRuns(t, true).isEmpty())
        }
    }

    @Test
    fun arabicIsChecked() {
        for (t in listOf("ذَهَبَ الطّالِبُ", "﴿ إِنَّ مَعَ الْعُسْرِ يُسْرًا ﴾", "مدرسة", "في البيت")) {
            assertTrue(t, ArabicFastPath.mayHaveArabic(t))
        }
    }

    /** Random Arabic-script text: whenever the fast path says «no Arabic», ArabicScript must agree. */
    @Test
    fun neverSkipsAnArabicRun() {
        val rnd = Random(1406)
        val pool = buildList {
            for (c in '\u0600'..'\u06FF') add(c)
            repeat(40) { add(' ') }
            add('\u200C'); add('﴿'); add('﴾'); add('،')
        }
        repeat(30_000) {
            val len = 1 + rnd.nextInt(24)
            val t = String(CharArray(len) { pool[rnd.nextInt(pool.size)] })
            if (!ArabicFastPath.mayHaveArabic(t)) {
                assertTrue("fast path skipped Arabic in «$t»", ArabicScript.runs(t).isEmpty())
            }
        }
    }
}
