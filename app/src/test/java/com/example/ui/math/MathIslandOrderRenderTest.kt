package com.example.ui.math

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.example.ui.calm.CalmTheme
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * ترتیب واقعی روی صفحه (نه فقط رشته): در پاراگراف راست‌به‌چپ اپ، نویسه‌های هر فرمول باید از چپ به راست چیده شوند.
 *
 * Measures the laid-out glyph positions of every formula island in the app's RTL text style and checks that the
 * written order is the visual left-to-right order (first operand leftmost, `′` right of its bracket, `=` between the
 * two sides). This is the objective check for «(A ∩ C) ∪ (A ∩ B)» / «(A∪B)′» / «A − (A − B) = A ∩ B» reports.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MathIslandOrderRenderTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val samples = listOf(
        "(A ∩ B) ∪ (A ∩ C)",
        "(A − (A − B)) ∪ (A − (A − C))",
        "(A∪B)′",
        "(A′∩B′)′",
        "[(B−A)−C]∪[(C−B)−A]",
        "A − (A − B) = A ∩ B",
        "چون A − (A − C) = A ∩ C و A − (A − B) = A ∩ B، گزینهٔ ۳ هم همان است.",
        "هاشور دو تکه است: تکه‌ای از B که نه در A است و نه در C، یعنی (B−A)−C، و تکه‌ای از C که نه در A است و نه در B، یعنی (C−B)−A.",
        "در اقتصاد TR = P × Q و سود = ۵۰۰ − ۳۵۰ = ۱۵۰ و تراکم ۱۲۰۰۰ / ۴۰ = ۳۰۰ است."
    )

    @Test @Config(qualifiers = "w360dp-h1600dp-xxhdpi")
    fun every_island_is_drawn_left_to_right_in_written_order() {
        val layouts = HashMap<Int, TextLayoutResult>()
        val texts = samples.map { MathEngine.formatProse(it, persianDigits = true) }
        rule.setContent {
            MyApplicationTheme {
                CalmTheme {
                    Surface(color = MaterialTheme.colorScheme.background) {
                        Column(Modifier.width(330.dp)) {
                            texts.forEachIndexed { i, t ->
                                Text(t, style = MaterialTheme.typography.bodyLarge, onTextLayout = { layouts[i] = it })
                            }
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        val bad = ArrayList<String>()
        texts.forEachIndexed { idx, t ->
            val l = layouts[idx] ?: error("no layout for $idx")
            var i = t.indexOf(MathEngine.LRI)
            while (i >= 0) {
                val end = t.indexOf(MathEngine.PDI, i)
                // visible, non-space characters of the island on one line, in written order
                val pos = (i + 1 until end).filter { t[it].isLetterOrDigit() || t[it] in "()[]∪∩−+=×/′" }
                    .filter { l.getLineForOffset(it) == l.getLineForOffset(i + 1) }
                val xs = pos.map { l.getBoundingBox(it).center.x }
                if (xs.zipWithNext().any { (a, b) -> b <= a }) bad.add("«${t.substring(i + 1, end).replace("\u2060", "")}» x=$xs")
                i = t.indexOf(MathEngine.LRI, end + 1)
            }
        }
        assertTrue("formula glyphs not left-to-right in written order:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
