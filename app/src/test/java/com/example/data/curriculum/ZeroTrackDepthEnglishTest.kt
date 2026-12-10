package com.example.data.curriculum

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * «پایه از صفر انگلیسی» (en1406-00-paye-01 … 09، tools/step_depth/english0.py):
 * هر گام این درس‌ها عمق دارد و هر عمق به گام واقعیِ درسی می‌رسد که کاربر در کاتالوگ می‌بیند.
 */
class ZeroTrackDepthEnglishTest {
    private val ids = listOf(
        "alphabet", "phonics", "grammar-terms", "pronouns-be", "have-articles-plural",
        "simple-present", "simple-past", "questions", "basic-vocab",
    ).mapIndexed { i, s -> "en1406-00-paye-%02d-%s".format(i + 1, s) }

    @Test
    fun everyZeroEnglishStepHasDepthOnARealStep() {
        assertEquals(38, ZeroTrackDepthAssert.check(ids))
    }
}
