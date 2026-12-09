package ir.konkur.planner.v10

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import ir.konkur.planner.art.Col
import ir.konkur.planner.ui.screens.HeatInk
import ir.konkur.planner.ui.theme.Accents
import ir.konkur.planner.ui.theme.subjectColor
import ir.konkur.planner.ui.theme.vividScheme
import org.junit.Assert.assertTrue
import org.junit.Test

/** v10: the colourful themes and the new graphics keep every text pair ≥ 4.5:1 (all 20 accents) */
class V10ContrastTest {
    private fun c(x: Color) = x.toArgb() or (0xFF shl 24)
    private fun r(a: Color, b: Color) = Col.contrast(c(a), c(b))

    @Test fun colourfulThemesTextPairs() {
        val bad = mutableListOf<String>(); var min = 99.0
        for (a in Accents) for (dark in listOf(false, true)) {
            val s = vividScheme(a, dark)
            val g1 = Color(Col.fillForWhite(a.c1.toArgb())); val g2 = Color(Col.fillForWhite(a.c2.toArgb()))
            // the screen backdrop: background under the accent wash (strongest at the top)
            val wash = Color(Col.over(c(g1), if (dark) 0.30f else 0.22f, c(s.background)))
            val card = Color(Col.over(c(g1), 0.16f, c(if (dark) s.surfaceContainer else s.surfaceContainerLowest)))
            val pairs = listOf("onSurface/surface" to (s.onSurface to s.surface), "onBackground/background" to (s.onBackground to s.background),
                "onBackground/wash" to (s.onBackground to wash), "onSurface/card" to (s.onSurface to card),
                "onSurfaceVariant/surface" to (s.onSurfaceVariant to s.surface), "onSurfaceVariant/card" to (s.onSurfaceVariant to card),
                "onSurfaceVariant/surfaceContainerHigh" to (s.onSurfaceVariant to s.surfaceContainerHigh),
                "onSurface/surfaceContainerHighest" to (s.onSurface to s.surfaceContainerHighest),
                "primary/surface" to (s.primary to s.surface), "primary/card" to (s.primary to card),
                "onPrimary/primary" to (s.onPrimary to s.primary), "onPrimaryContainer/primaryContainer" to (s.onPrimaryContainer to s.primaryContainer),
                "onSecondaryContainer/secondaryContainer" to (s.onSecondaryContainer to s.secondaryContainer),
                "white/grad1" to (Color.White to g1), "white/grad2" to (Color.White to g2))
            for ((n, p) in pairs) { val v = r(p.first, p.second); min = minOf(min, v); if (v < 4.5) bad += "${a.id} ${if (dark) "aurora" else "vivid"} $n ${"%.2f".format(v)}" }
        }
        println("CONTRAST colourful themes min ${"%.2f".format(min)}")
        assertTrue("pairs below 4.5: $bad", bad.isEmpty())
    }

    @Test fun heatCellsAndSubjectTiles() {
        var min = 99.0
        for (a in Accents) {
            val hot = Color(Col.fillForWhite(a.c1.toArgb()))
            for (i in 1..20) { val bg = HeatInk.cell(hot, i / 20f); min = minOf(min, r(HeatInk.on(bg), bg)) }
        }
        val subj = listOf("literature", "arabic", "math", "economy", "history", "geography", "sociology", "philosophy_logic", "psychology",
            "farsi", "negaresh", "dini", "english", "hoosh_moallemi", "talim_tarbiat", "salamat", "x_unknown", null)
        // timeline / week tiles and badges: white on the subject colour (lightest end of their gradient)
        val sMin = subj.minOf { r(Color.White, subjectColor(it)) }
        println("CONTRAST heat cells min ${"%.2f".format(min)}, subject tiles min ${"%.2f".format(sMin)}")
        assertTrue("heat cell text $min", min >= 4.5)
        assertTrue("subject tile text $sMin", sMin >= 4.5)
    }
}
