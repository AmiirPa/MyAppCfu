package ir.konkur.planner.art

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** one Arabic font everywhere: widgets / notifications read the app setting «فونت عبارات عربی» */
class HostArabicFontTest {
    @Test fun defaultIsScheherazadeNew() {
        assertEquals("res:scheherazade_new", HostArabicFont.idFor(null, null, null))
        assertEquals("scheherazade_new", HostArabicFont.resName("res:scheherazade_new", 0))
    }

    @Test fun builtInsMapToTheAppFontFiles() {
        assertEquals("res:amiri", HostArabicFont.idFor("amiri", null, null))
        assertEquals("amiri_bold", HostArabicFont.resName("res:amiri", 2))
        assertEquals("droid_naskh", HostArabicFont.resName(HostArabicFont.idFor("noto_naskh", null, null), 0))
        assertEquals("markazi_text", HostArabicFont.resName(HostArabicFont.idFor("markazi", null, null), 0))
        assertEquals("system", HostArabicFont.idFor("system", null, null))
        assertNull(HostArabicFont.resName("vazirmatn", 0))
    }

    @Test fun customFontIsItsFile() {
        val list = "a\u001FMy\u001F/data/f/a.ttf\u001Eb\u001FOther\u001F/data/f/b.ttf"
        assertEquals("file:/data/f/b.ttf", HostArabicFont.idFor("custom", list, "b"))
        assertEquals("missing file → default", "res:scheherazade_new", HostArabicFont.idFor("custom", list, "b") { false })
    }

    @Test fun oldPlannerPickCarriesOver() {
        assertNull("never touched", HostArabicFont.mapOldPick(null, "amiri"))
        assertNull(HostArabicFont.mapOldPick(null, ""))
        assertEquals("amiri_quran" to null, HostArabicFont.mapOldPick(null, "amiriquran"))
        assertEquals("scheherazade_new" to null, HostArabicFont.mapOldPick(null, "gf_schnew"))
        assertEquals("v14 all-widgets pick wins", "lateef" to null, HostArabicFont.mapOldPick("gf_lateef", "amiriquran"))
        assertEquals("custom" to "/x/f.ttf", HostArabicFont.mapOldPick("file:/x/f.ttf", null))
        assertNull("Persian UI font has no Arabic equivalent", HostArabicFont.mapOldPick(null, "vazirmatn"))
    }
}
