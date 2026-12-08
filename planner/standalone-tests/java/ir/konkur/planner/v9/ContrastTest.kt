package ir.konkur.planner.v9

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import ir.konkur.planner.art.Col
import ir.konkur.planner.data.AppPrefs
import ir.konkur.planner.ui.theme.Accents
import ir.konkur.planner.ui.theme.SubjectHues
import ir.konkur.planner.ui.theme.SubjectPalette
import ir.konkur.planner.ui.theme.fill
import ir.konkur.planner.ui.theme.inkOn
import ir.konkur.planner.ui.theme.subjectColor
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * v9: every text / background pair that sits on a subject, accent, status or level colour reads ≥ 4.5:1, light and dark.
 * Pairs = the formulas the UI uses: white on a fill (buttons, chips, cards, widget/notification-preview buttons),
 * a colour as text on the surface, and a colour as text on its own 12–14 % tint over the surface (pills, chips).
 */
class ContrastTest {
    private val white = 0xFFFFFFFF.toInt()
    private val surfaces = mapOf("light" to 0xFFFFFFFF.toInt(), "dark" to 0xFF161925.toInt(), "amoled" to 0xFF0A0A0C.toInt())
    private val subjects = listOf("literature", "arabic", "math", "economy", "history", "geography", "sociology", "philosophy_logic",
        "psychology", "farsi", "negaresh", "dini", "english", "hoosh_moallemi", "talim_tarbiat", "all", "salamat12")
    private val levels = listOf(0xFFB0413E, 0xFFE0457B, 0xFFF2994A, 0xFFE0B21E, 0xFF2BB673, 0xFF1E88E5).map { it.toInt() }

    private fun all(): Map<String, Int> =
        subjects.associate { "subject:$it" to subjectColor(it).toArgb() } +
        Accents.flatMap { listOf("accent:${it.id}.c1" to it.c1.toArgb(), "accent:${it.id}.c2" to it.c2.toArgb()) } +
        AppPrefs.DEFAULT_STATUS.map { "status:${it.key}" to it.value } +
        levels.mapIndexed { i, c -> "level:$i" to c }

    @Test fun beforeV9TheRawColoursFailed() {
        // documents the bug: white on the raw subject hues / status colours (what v8 drew) — must be < 4.5 somewhere
        val worst = (SubjectHues.map { it.toArgb() } + AppPrefs.DEFAULT_STATUS.values).minOf { Col.contrast(white, it or (0xFF shl 24)) }
        assertTrue("raw minimum $worst", worst < 4.5)
    }

    @Test fun whiteOnEveryFill() {
        val bad = all().mapNotNull { (k, c) ->
            val f = Color(c).fill().toArgb(); val r = Col.contrast(Col.onFill(f), f)
            if (r < 4.5 || Col.onFill(f) != white) "$k ${"%.2f".format(r)}" else null
        }
        assertTrue("white text on fills below 4.5: $bad", bad.isEmpty())
        val pal = SubjectPalette.map { Col.contrast(white, it.toArgb()) }
        assertTrue("SubjectPalette min ${pal.min()}", pal.min() >= 4.5)
    }

    @Test fun colourAsTextOnSurfaceAndOnItsTint() {
        val bad = mutableListOf<String>()
        for ((mode, s) in surfaces) for ((k, c) in all()) {
            val t = Color(c).inkOn(Color(s)).toArgb()
            Col.contrast(t, s).let { if (it < 4.5) bad += "$k on $mode ${"%.2f".format(it)}" }
            for (a in listOf(0.12f, 0.14f)) {
                val bg = Col.over(c, a, s); val t2 = Color(c).inkOn(Color(bg)).toArgb()
                Col.contrast(t2, bg).let { if (it < 4.5) bad += "$k on own tint $a $mode ${"%.2f".format(it)}" }
            }
        }
        assertTrue("pairs below 4.5: $bad", bad.isEmpty())
    }

    @Test fun widgetAndPreviewButtons() {
        // W4.btn and NotifArt.drawMock: fill = fillForWhite(colour), text = onFill(fill), drawn opaque
        val bad = (AppPrefs.DEFAULT_STATUS.values + listOf(0xFF6B7280.toInt()) + Accents.map { it.c1.toArgb() }).mapNotNull { c ->
            val f = Col.fillForWhite(c); Col.contrast(Col.onFill(f), f).takeIf { it < 4.5 }?.let { Integer.toHexString(c) + " " + it }
        }
        assertTrue("button pairs: $bad", bad.isEmpty())
    }

    @Test fun seeThroughWidgetsGetLightText() {
        val sp = ir.konkur.planner.art.WidgetSpec.resolve(ir.konkur.planner.art.ArtStyle(bgOpacity = 40, theme = "light"), "vazirmatn", false, 0xFF5B6CF0.toInt(), 34)
        assertTrue("40 % light widget fg ${Integer.toHexString(sp.fg)}", Col.relLum(sp.fg) > 0.8)
    }

    /** v9 row 57: the white glyph on every colored icon badge hue (and on its lighter gradient end) is ≥ 4.5:1 */
    @Test fun iconHuesReadable() {
        for (h in ir.konkur.planner.ui.components.IconHues.ALL) {
            val top = h.toArgb(); val deep = ir.konkur.planner.ui.components.IconHues.deep(top)
            val r = minOf(Col.contrast(0xFFFFFFFF.toInt(), top), Col.contrast(0xFFFFFFFF.toInt(), deep))
            assertTrue("icon hue ${Integer.toHexString(top)} white glyph $r", r >= 4.5)
        }
    }
}
