package com.example.data.curriculum

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * «پایه از صفر مطلق — عربی» (arabic0-00-paye-01 … 12، tools/step_depth/arabic0.py و یک گام از ar10.py):
 * هر گام این درس‌ها عمق دارد و هر عمق به گام واقعیِ درسی می‌رسد که کاربر در کاتالوگ می‌بیند.
 */
class ZeroTrackDepthArabicTest {
    private val ids = (1..12).map { n ->
        listOf(
            "horoof-harakat", "khandan-ravan", "risheh-vazn", "esm-feal-harf", "mofrad-mosanna-jam", "zamir",
            "mazi", "mozare", "amr-nahy", "marefe-nakare-jar", "adad", "jomle-tarjome",
        )[n - 1].let { "arabic0-00-paye-%02d-%s".format(n, it) }
    }

    @Test
    fun everyZeroArabicStepHasDepthOnARealStep() {
        assertEquals(63, ZeroTrackDepthAssert.check(ids))
    }
}
