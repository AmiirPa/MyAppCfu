package ir.konkur.planner.art

import org.junit.Assert.*
import org.junit.Test

/**
 * v6: settings → widget builder inputs. Every widget setting must change what the RemoteViews builder consumes
 * (a setting that changes nothing is a dead control). The RemoteViews themselves need a device: not tested here.
 */
class WidgetSpecTest {
    private fun r(st: ArtStyle, dark: Boolean = false, sdk: Int = 35) = WidgetSpec.resolve(st, "vazirmatn", dark, 0xFF5B6CF0.toInt(), sdk)
    private val base = r(ArtStyle())

    @Test fun everySettingChangesTheBuilderInput() {
        val cases = mapOf(
            "font" to ArtStyle(font = "sahel"),
            "font (bitmap-only family)" to ArtStyle(font = "lalezar"),
            "fontScale" to ArtStyle(fontScale = 1.3f),
            "align" to ArtStyle(align = "center"),
            "textColor" to ArtStyle(textColor = 0xFFE5484D.toInt()),
            "bgColor" to ArtStyle(bgColor = 0xFF1E2233.toInt()),
            "bgOpacity" to ArtStyle(bgOpacity = 40),
            "corner" to ArtStyle(corner = 8),
            "theme" to ArtStyle(theme = "dark"),
            "showArabic" to ArtStyle(showArabic = false),
            "hidden" to ArtStyle(hidden = setOf("title")),
            "accent" to ArtStyle(accent = 0xFF2BB673.toInt()),
            "density" to ArtStyle(density = "compact"),
            "weight" to ArtStyle(weight = 2),
            "bitmapText" to ArtStyle(bitmapText = false)
        )
        for ((name, st) in cases) assertNotEquals("setting «$name» has no effect", base, r(st))
        // every ArtStyle field is covered (15 cases for 14 fields: font twice)
        assertEquals(14, ArtStyle::class.java.declaredFields.count { !java.lang.reflect.Modifier.isStatic(it.modifiers) })
    }

    @Test fun instanceOverridesKindOverridesAll() {
        val all = ArtStyle(theme = "dark", fontScale = 1.2f)
        val kind = ArtStyle(theme = "light").over(all)
        val inst = ArtStyle(font = "estedad").over(kind)
        val s = r(inst)
        assertEquals("estedad", s.family); assertFalse(s.dark); assertEquals(1.2f, s.scale, 0.001f)
    }

    @Test fun layoutVariantAndBitmapMode() {
        assertEquals(2, r(ArtStyle(font = "sahel")).layoutFont)
        assertEquals(0, r(ArtStyle(font = "lalezar")).layoutFont)
        assertTrue(r(ArtStyle()).bitmap)
        assertFalse("Android < 12 keeps TextViews", r(ArtStyle(), sdk = 30).bitmap)
        assertEquals("app font follows the app", "vazirmatn", r(ArtStyle(font = "app")).family)
    }
}
