package ir.konkur.planner.notify

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * v12 «every text element of every notification and widget in the selected font»: proves on the JVM (no device) that
 *  (1) every notification type maps onto the shared model (title / one name line / unbroken clock range / details),
 *  (2) the notification custom layouts contain NO TextView-like view — every line is an ImageView fed a bitmap,
 *  (3) the renderer never sets text on a view and the builder routes every card through it when a font is chosen,
 *  (4) every widget text element goes through the bitmap path: each W4 text(...) view id has a bitmap twin (W4Text.SPEC),
 *      the only setTextViewText is the draw-failure fallback, and the clock and the timer have bitmap branches.
 * Runs with plain JUnit (kotlinc + JUnitCore) — Robolectric is not available offline here.
 */
class V12FontPathTest {
    private val root: File = listOf(File("app/src/main"), File("src/main"), File("/workspace/work/kp4/app/app/src/main")).first { it.exists() }
    private fun src(rel: String) = File(root, "java/ir/konkur/planner/$rel").readText()
    private fun layout(name: String) = File(root, "res/layout/$name.xml").readText()
    private val LRI = '\u2066'; private val PDI = '\u2069'
    private fun iso(c: String) = "$LRI$c$PDI"

    /** one representative card of every notification type the app posts */
    private fun allCards(): Map<String, NotifCard> = mapOf(
        "start" to NotifTexts.start("تست ریاضی و آمار دهم — درس ۱", "۱۰", iso("۲۰:۴۲"), null, "math", iso("۲۰:۳۲"), "۶ تست ریاضی و آمار دهم درس ۱ از کتاب تست"),
        "running" to NotifTexts.running("ریاضی", "", null, "math", 0.3f, System.currentTimeMillis() + 600_000, iso("۲۰:۳۲"), iso("۲۰:۴۲"), "ریاضی و آمار دهم درس ۱"),
        "end" to NotifTexts.end("ریاضی", "بعدی: عربی ۳ · ۱۸:۱۰", "math", false, iso("۱۷:۰۶"), iso("۱۷:۴۰"), "مرور لایتنر ریاضی و آمار دهم درس ۱ از صفحه‌ی ۱۰ تا ۱۳"),
        "day_end" to NotifTexts.end("ریاضی", null, "math", true, iso("۲۱:۰۰"), iso("۲۱:۳۰"), "عربی یازدهم درس ۳"),
        "before" to NotifTexts.before("عربی", iso("۱۸:۱۰"), "arabic", System.currentTimeMillis() + 300_000, iso("۱۸:۴۰"), "عربی یازدهم درس ۳"),
        "review" to NotifTexts.reviewStart(listOf("عربی یازدهم درس ۳"), 15, iso("۱۷:۱۵"), null, "arabic", iso("۱۷:۰۰")),
        "idle_next" to NotifCard(NotifCard.Kind.IDLE, NotifTexts.BEFORE_TITLE, "بعدی: جامعه‌شناسی دوازدهم درس ۲ · ${iso("۱۹:۰۰")} تا ${iso("۱۹:۳۰")}", "امروز ۲ ساعت مانده"),
        "break" to NotifCard(NotifCard.Kind.INFO, "آفرین · ثبت شد", NotifTexts.breakLine(iso("۱۶:۳۰"), iso("۱۶:۴۰")), "بعدی: تاریخ · ۱۶:۴۰", "break"),
        "partial" to NotifTexts.afterPartial("بعدی: تاریخ · ۱۶:۴۰"),
        "wake" to NotifCard(NotifCard.Kind.WAKE, "صبح بخیر", NotifTexts.firstSession("اولین جلسه", "ریاضی", iso("۰۷:۳۰"), iso("۰۸:۰۰"))),
        "bed" to NotifCard(NotifCard.Kind.BED, "وقت خواب", "فردا اولین جلسه ۰۷:۳۰"),
        "focus" to NotifCard(NotifCard.Kind.FOCUS, "در حال مطالعه", "تا ساعت ۱۸:۰۰"),
        "reminder" to NotifCard(NotifCard.Kind.INFO, "۲ جلسه‌ی امروز ثبت نشده", "با یک ضربه ثبتش کن")
    )

    @Test fun everyNotificationTypeHasTitleAndOneLine() {
        allCards().forEach { (k, c) ->
            val l = NotifLines.of(c)
            assertTrue("$k: title", l.title.isNotBlank())
            assertTrue("$k: line 1", l.name.isNotBlank())
            assertFalse("$k: line 1 is one line", l.name.contains('\n'))
            l.range?.let { r -> assertFalse("$k: the clock range never breaks", r.contains(' ') || r.contains('\n')) }
        }
    }

    @Test fun sessionCardsCarryTheirRealRange() {
        val s = NotifLines.of(allCards().getValue("start"))
        assertEquals("شروع جلسه", s.title)
        assertEquals("۲۰:۳۲ تا ۲۰:۴۲", s.range!!.filter { it.code !in 0x2066..0x2069 }.replace(NotifStd.NBSP, ' '))
        assertEquals("۶ تست ریاضی و آمار دهم درس ۱", s.name)
        assertEquals(listOf("از کتاب تست"), s.details)
        val e = NotifLines.of(allCards().getValue("end"))
        assertEquals(NotifTexts.END_TITLE, e.title)
        assertEquals("۱۷:۰۶ تا ۱۷:۴۰", e.range!!.filter { it.code !in 0x2066..0x2069 }.replace(NotifStd.NBSP, ' '))
    }

    @Test fun notificationLayoutsAreBitmapOnly() {
        for (n in listOf("nf_small", "nf_big")) {
            val x = layout(n)
            listOf("<TextView", "<Chronometer", "<Button", "<TextClock").forEach { assertFalse("$n has $it", x.contains(it)) }
            assertTrue("$n has the title bitmap", x.contains("@+id/nf_title"))
            assertTrue("$n has the line bitmap", x.contains("@+id/nf_line"))
        }
        val face = src("notify/NotifFace.kt")
        assertFalse("NotifFace never sets text on a view", Regex("setTextView|setCharSequence|setTextColor").containsMatchIn(face))
        val b = src("notify/Notifications.kt")
        assertTrue("every card goes through NotifFace when a font is chosen", b.contains("NotifFace.views(ctx"))
        assertTrue(b.contains("DecoratedCustomViewStyle()") && b.contains("setCustomContentView(small)") && b.contains("b.addAction("))
        assertFalse("no custom RemoteViews with in-view buttons anymore", b.contains("NotifRender.views(ctx"))
    }

    @Test fun everyWidgetTextGoesThroughTheBitmapPath() {
        val w4 = src("widget/W4.kt"); val spec = src("widget/W4Text.kt")
        val used = Regex("text\\(\\w+, R\\.id\\.(\\w+)").findAll(w4).map { it.groupValues[1] }.toSet()
        assertTrue("found the widget text ids", used.size >= 15)
        used.forEach { id -> assertTrue("widget text $id has a bitmap twin in W4Text.SPEC", spec.contains("R.id.$id to Spec(")) }
        // v13: two fallbacks — text()'s draw-failure path and paraFit's «bitmap could not be drawn» (h == 0) path; nothing else
        assertEquals("setTextViewText in W4 only in the two draw-failure fallbacks", 2, Regex("setTextViewText\\(").findAll(w4).count())
        assertTrue("paraFit's TextView path runs only when no bitmap was drawn", w4.contains("if (h == 0) {   // TextView path"))
        assertTrue("the clock has a bitmap branch", w4.contains("fun textClock") && w4.contains("if (l.bitmap) {"))
        val timer = w4.substring(w4.indexOf("fun timer("), w4.indexOf("W4Res.TIMER[f]"))
        assertTrue("the timer has a bitmap branch before its Chronometer fallback", timer.contains("if (l.bitmap)") && timer.contains("setImageViewBitmap"))
        assertTrue("widgets follow «فونت اعلان و ویجت»", w4.contains("FontPick.family(a)"))
    }
}
