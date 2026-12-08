package ir.konkur.planner.notify

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** v12: the standard-template split of the chain notification's meta line (device shots device-shot / device-shot) */
class NotifStdTest {
    private val LRI = '\u2066'; private val PDI = '\u2069'

    @Test fun endCardSplitsNameDetailAndRange() {
        val p = NotifStd.split("تموم‌شده: ریاضی و آمار دهم درس ۱ از صفحه‌ی ۱۰ تا ۱۳ · ${LRI}۱۷:۰۶$PDI تا ${LRI}۱۷:۴۰$PDI")
        assertEquals("ریاضی و آمار دهم درس ۱", p.name)
        assertEquals("از صفحه‌ی ۱۰ تا ۱۳", p.detail)
        val r = p.range!!
        assertFalse("the range never contains a breakable space", r.contains(' '))
        assertTrue(r.contains("${NotifStd.NBSP}تا${NotifStd.NBSP}"))
        assertEquals("۱۷:۰۶ تا ۱۷:۴۰", r.filter { it.code !in 0x2066..0x2069 }.replace(NotifStd.NBSP, ' '))
    }

    @Test fun longNameKeepsWholePhraseWithoutRange() {
        val p = NotifStd.split("تموم‌شده: مرور لایتنر ریاضی و آمار دهم درس ۱ · ۱۷:۴۵ تا ۱۸:۰۰")
        assertEquals("مرور لایتنر ریاضی و آمار دهم درس ۱", p.name)
        assertEquals("", p.detail)
        assertTrue(p.range!!.contains("۱۸:۰۰"))
    }

    @Test fun endOnlyAndNoClock() {
        assertEquals("فیلم ریاضی هفتم", NotifStd.split("هم‌اکنون: فیلم ریاضی هفتم از دقیقه‌ی ۰ تا ۱۵ · تا ۱۶:۳۰").name)
        val p = NotifStd.split("با یک ضربه ثبتش کن")
        assertEquals("با یک ضربه ثبتش کن", p.name); assertEquals(null, p.range)
    }
}
