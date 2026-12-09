package ir.konkur.planner.v13

import ir.konkur.planner.notify.ActionOrder
import ir.konkur.planner.notify.NotifCard
import ir.konkur.planner.notify.NotifTexts
import ir.konkur.planner.notify.SessionText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** v13 (One UI shot 1796580319831): «شروع» on the right, «توقف» on the left in red, whatever the system direction */
class ActionOrderTest {
    private val acts = NotifTexts.ACTS_START

    @Test fun primaryOnTheRightOnAnLtrAndAnRtlSystem() {
        // LTR system (English phone): the shade draws the first action on the LEFT → add [stop, neutral, primary]
        assertEquals(listOf("pause_custom", "snooze", "start"), ActionOrder.addOrder(acts, systemRtl = false).map { it.what })
        // RTL system (Persian phone): the first action is on the RIGHT → add [primary, neutral, stop]
        assertEquals(listOf("start", "snooze", "pause_custom"), ActionOrder.addOrder(acts, systemRtl = true).map { it.what })
        // the same scheme for the running / log cards
        assertEquals("done", ActionOrder.visual(NotifTexts.ACTS_RUNNING).first().what)
    }

    @Test fun spanColours() {
        assertEquals(ActionOrder.GREEN, ActionOrder.color(acts.first { it.what == "start" }))
        assertEquals(ActionOrder.RED, ActionOrder.color(acts.first { it.what == "pause_custom" }))
        assertNull(ActionOrder.color(acts.first { it.what == "snooze" }))
        assertEquals("▶ شروع", ActionOrder.label(acts.first { it.what == "start" }))
        // red / green readable on the light shade (≥ 3:1 for bold button text)
        assertTrue(ir.konkur.planner.art.Col.contrast(ActionOrder.RED, 0xFFFFFFFF.toInt()) >= 3.0)
        assertTrue(ir.konkur.planner.art.Col.contrast(ActionOrder.GREEN, 0xFFFFFFFF.toInt()) >= 4.5)
        val src = listOf(File("src/main/java/ir/konkur/planner/notify/Notifications.kt"), File("/workspace/work/kp4/app/app/src/main/java/ir/konkur/planner/notify/Notifications.kt")).first { it.exists() }.readText()
        assertTrue(src.contains("ActionOrder.addOrder(") && src.contains("ForegroundColorSpan(c)"))
    }

    @Test fun amirsBodyFormatBidiSafe() {
        val b = SessionText.body("فارسی دوازدهم درس ۱۶ از صفحه‌ی ۱۰ تا ۱۳، سؤال‌های ۲ و ۳", "\u2066۲۱:۳۵\u2069 تا \u2066۲۱:۵۷\u2069")
        assertEquals("\u200Fفارسی دوازدهم درس ۱۶ \u200F| \u200Fاز \u2068۲۱:۳۵\u2069 تا \u2068۲۱:۵۷\u2069", b)
        assertEquals("فارسی دوازدهم درس ۱۶ | از ۲۱:۳۵ تا ۲۱:۵۷", SessionText.clean(b))
        assertEquals("ص ۱۰–۱۳ · سؤال‌های ۲ و ۳", SessionText.clean(SessionText.detail("فارسی دوازدهم درس ۱۶ از صفحه‌ی ۱۰ تا ۱۳، سؤال‌های ۲ و ۳")!!))
        // narrow phone / large font: no «از», grade as a number
        assertEquals("فارسی ۱۲ درس ۱۶ | ۲۱:۳۵ تا ۲۱:۵۷", SessionText.clean(SessionText.body("فارسی دوازدهم درس ۱۶", "۲۱:۳۵ تا ۲۱:۵۷", narrow = true)))
        assertTrue(SessionText.narrow(320, 1f) && SessionText.narrow(411, 1.3f) && !SessionText.narrow(411, 1f))
    }

    @Test fun noDoubleSpacesInGeneratedStrings() {
        val samples = listOf(SessionText.body("فارسی دوازدهم  درس ۱۶  ", "۲۱:۳۵  تا ۲۱:۵۷"), SessionText.detail("فارسی درس ۱  از صفحه‌ی ۱۰ تا ۱۳") ?: "",
            ir.konkur.planner.notify.TaskCard.questions(2, 4)!!, ir.konkur.planner.data.FeedbackTone.actionFirst("امروز زنجیره پاره شد. فردا شروع کن."))
        samples.forEach { assertTrue("double space in «$it»", !SessionText.clean(it).contains("  ") && !it.replace(Regex("[\u2066-\u2069\u200F]"), "").contains("  ")) }
    }
}
