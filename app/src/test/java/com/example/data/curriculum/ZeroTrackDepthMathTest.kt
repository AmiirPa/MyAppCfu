package com.example.data.curriculum

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * «پایه از صفر مطلق» ریاضی و آمار (math1-z01 … math1-z12، tools/step_depth/math0.py):
 * هر گام این درس‌ها عمق دارد و هر عمق به گام واقعیِ درسی می‌رسد که کاربر در کاتالوگ می‌بیند.
 */
class ZeroTrackDepthMathTest {
    private val ids = listOf(
        "math1-z01-shomaresh-arzesh-makani", "math1-z02-jam-tafrigh", "math1-z03-zarb-taghsim",
        "math1-z04-manfi-alamat", "math1-z05-tartib-amaliat", "math1-r1-adad-kasr-darsad",
        "math1-z07-ashar", "math1-z08-darsad-nesbat", "math1-r2-alamat-tavan-radikal",
        "math1-r3-jabr-ettehad-tajzie", "math1-r4-moadele1-mokhtasat-majmooe", "math1-z12-mokhtasat-majmooe",
    )

    @Test
    fun everyZeroMathStepHasDepthOnARealStep() {
        assertEquals(47, ZeroTrackDepthAssert.check(ids))
    }
}
