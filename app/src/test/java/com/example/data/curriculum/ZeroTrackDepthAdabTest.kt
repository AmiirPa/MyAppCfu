package com.example.data.curriculum

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * «پایه از صفر» ادبیات تخصصی: فارسی از صفر far0-01 … far0-23 و «عروض و قافیه از صفر» arozero-03 … 15
 * (tools/step_depth/adab0.py همراه farsi0.py و arooz.py): هر گام عمق دارد و هر عمق به گام واقعیِ درس کاتالوگ می‌رسد.
 */
class ZeroTrackDepthAdabTest {
    private val far0 = (1..23).map { "far0-%02d".format(it) }
    private val arozero = listOf(
        "arozero-03-rokn-rhythm", "arozero-04-hazaj", "arozero-05-rajaz", "arozero-06-ramal", "arozero-07-mozare",
        "arozero-08-mojtass", "arozero-09-motaqareb", "arozero-10-kamel", "arozero-11-monsareh", "arozero-12-dowri",
        "arozero-13-licenses", "arozero-14-ghafieh", "arozero-15-ghafieh-defects",
    )

    @Test
    fun everyZeroLiteratureStepHasDepthOnARealStep() {
        assertEquals(78, ZeroTrackDepthAssert.check(far0))
        assertEquals(52, ZeroTrackDepthAssert.check(arozero))
    }
}
