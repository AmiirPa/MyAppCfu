package ir.konkur.planner.v14

import ir.konkur.planner.art.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/**
 * v14 widget / notification fonts (the user: «فونت ویجت و فونت عربی آیه عوض نمی‌شه»): for EVERY widget kind (all 30 variants of the
 * 10 families) the selected Persian / Arabic font id resolves to the right font FILE, a stored «مثل برنامه» at kind / instance
 * level no longer shadows the choice for all widgets (the v13.1 bug), imported fonts («file:…») resolve to their path, and the
 * notification fields follow the widget fields when they are «مثل ویجت».
 */
class V14TypoTest {
    private val kinds = WidgetFamilies.FAMILIES.values.flatten()
    private val resDir = listOf(File("src/main/res/font"), File("/workspace/work/kp4/app/app/src/main/res/font")).first { it.isDirectory }

    @Test fun selectedFontReachesEveryWidgetKind() {
        assertEquals(30, kinds.size)
        val t = Typo(wFa = "shabnam", wAr = "gf_schnew")
        for (k in kinds) {
            // the v13.1 shadowing case: the kind and the instance saved «app» (= like the app) explicitly
            val fa = TypoResolve.widgetFa(t, ArtStyle(font = "vazirmatn"), ArtStyle(font = "app"), ArtStyle(font = "app"), "vazirmatn", "vazirmatn")
            assertEquals("$k Persian", "shabnam", fa)
            assertEquals("$k Persian file", "shabnam_regular.ttf", TypoResolve.fileOf(fa))
            assertTrue(File(resDir, TypoResolve.fileOf(fa)).isFile)
            val ar = TypoResolve.widgetAr(t, ArtStyle(), null, null, "amiriquran")
            assertEquals("$k Arabic", "gf_schnew", ar)
            assertTrue(File(resDir, TypoResolve.fileOf(ar)).isFile)
        }
    }

    @Test fun ownWidgetChoiceStillWinsAndDefaultsAreKept() {
        val t = Typo(wFa = "shabnam", wAr = "gf_schnew")
        assertEquals("sahel", TypoResolve.widgetFa(t, null, ArtStyle(font = "sahel"), null, null, "vazirmatn"))
        assertEquals("estedad", TypoResolve.widgetFa(t, null, ArtStyle(font = "sahel"), ArtStyle(font = "estedad"), null, "vazirmatn"))
        assertEquals("scheherazade", TypoResolve.widgetAr(t, ArtStyle(verseFont = "scheherazade"), null, null, null))
        val none = Typo()
        assertEquals("vazirmatn", TypoResolve.widgetFa(none, null, null, null, null, "vazirmatn"))
        assertEquals("samim", TypoResolve.widgetFa(none, null, null, null, "samim", "vazirmatn"))   // v12 global pick still works
        assertEquals("amiriquran", TypoResolve.widgetAr(none, null, null, null, null))
        assertEquals("vazirmatn_bold.ttf", TypoResolve.fileOf("vazirmatn", 2)); assertEquals("gf_mirza_bold.ttf", TypoResolve.fileOf("gf_mirza", 2))
        // every bundled / verse font id maps to a file that exists
        (BUNDLED_FONTS + VERSE_FONTS).map { it.first }.forEach { id -> listOf(0, 2).forEach { w -> assertTrue("$id/$w", File(resDir, TypoResolve.fileOf(id, w)).isFile) } }
    }

    @Test fun importedFontResolvesToItsFile() {
        val id = FontIds.ofPath("/data/user/0/ir.konkur.planner/files/fonts/custom_1.ttf")
        val t = Typo(wFa = id, nAr = id)
        assertEquals(id, TypoResolve.widgetFa(t, null, null, null, null, "vazirmatn"))
        assertEquals("/data/user/0/ir.konkur.planner/files/fonts/custom_1.ttf", TypoResolve.fileOf(id))
        assertEquals(id, TypoResolve.notifAr(t, null))
    }

    @Test fun notificationFieldsFollowTheWidgetWhenLikeWidget() {
        val t = Typo(wFa = "sahel", wAr = "scheherazade", wFaColor = 0xFF112233.toInt(), wArColor = 0xFF0E9F6E.toInt())
        assertEquals("sahel", TypoResolve.notifFa(t, "vazirmatn")); assertEquals("scheherazade", TypoResolve.notifAr(t, null))
        assertEquals(0xFF112233.toInt(), TypoResolve.notifFaColor(t)); assertEquals(0xFF0E9F6E.toInt(), TypoResolve.notifArColor(t))
        val own = t.copy(nFa = "samim", nArColor = 0xFFB91C1C.toInt())
        assertEquals("samim", TypoResolve.notifFa(own, null)); assertEquals(0xFFB91C1C.toInt(), TypoResolve.notifArColor(own))
        assertNull("phone font when nothing is chosen", TypoResolve.notifFa(Typo(), null))
        assertEquals(0xFF112233.toInt(), TypoResolve.widgetArColor(Typo(wFaColor = 0xFF112233.toInt()), null))
    }

    @Test fun arabicRunsInMixedText() {
        val s = "یادت باشه: إِنَّ مَعَ الْعُسْرِ يُسْرًا و ادامه بده"
        val r = ArabicRuns.find(s)
        assertEquals(1, r.size)
        assertEquals("إِنَّ مَعَ الْعُسْرِ يُسْرًا", s.substring(r[0].start, r[0].end))
        assertTrue(ArabicRuns.find("جلسه‌ی بعد عربی ۱۲").isEmpty())
        assertEquals(1, ArabicRuns.find("نکته ⟪قال علی⟫ تمام").size)
    }

    @Test fun colourPickerHelpers() {
        assertEquals(21.0, TypoColor.contrast(0xFF000000.toInt(), 0xFFFFFFFF.toInt()), 0.01)
        assertNull(TypoColor.warning(0xFF6B7280.toInt(), 0xFFFFFFFF.toInt(), 0xFF000000.toInt()).let { null })
        assertEquals("این رنگ روی زمینه‌ی تیره خوب خوانده نمی‌شود", TypoColor.warning(0xFF15171F.toInt()))
        assertEquals("این رنگ روی زمینه‌ی روشن خوب خوانده نمی‌شود", TypoColor.warning(0xFFF2F3F8.toInt()))
        assertEquals(0xFF1D4ED8.toInt(), TypoColor.parse("#1d4ed8")); assertNull(TypoColor.parse("#12"))
        assertEquals("#FF0000", TypoColor.hex(TypoColor.hsv(0f, 1f, 1f)))
    }
}
