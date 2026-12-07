package com.example.ui.math

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * آزمون تصویری رندر بومی فرمول‌ها (روشن/تاریک، صفحهٔ کوچک/بزرگ) داخل صفحهٔ راست‌به‌چپ.
 * Visual regression smoke test for the native formula renderer inside an RTL screen: every formula draws
 * (ink pixels present), colours follow light/dark, a long formula never widens the screen (only its own
 * area scrolls), and TalkBack gets the Persian description. Images go to app/build/math-shots for review.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MathFormulaRenderTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val formulas = listOf(
        "x=\\frac{-b\\pm\\sqrt{b^{2}-4ac}}{2a}",
        "12-5+3=10",
        "7-(-4)=11",
        "\\sqrt[3]{8}=2",
        "\\frac{\\frac{1}{2}}{3}+x^{2}_{1}",
        "\\begin{bmatrix} 1 & 2 \\\\ 3 & 4 \\end{bmatrix}",
        "f(x)=\\begin{cases} x & x\\geq 0 \\\\ -x & x<0 \\end{cases}",
        "\\sum_{i=1}^{n} x_{i}",
        "\\lim_{x\\to 0}\\frac{\\sin x}{x}=1",
        "\\int_{0}^{1} x^{2}\\,dx=\\frac{1}{3}",
        "r=\\frac{Y_{2}-Y_{1}}{Y_{1}}\\times 100",
        "\\text{تراکم جمعیت}=\\frac{12000}{40}=300",
        "\\left|x-3\\right|\\leq 2",
        "\\vec{v}+\\hat{a}+\\bar{x}\\approx \\sqrt{\\overline{AB}}",
        "\\text{شاخص}=\\frac{\\text{قیمت سال جاری}}{\\text{قیمت سال پایه}}\\times ۱۰۰",
        "۲۴۰٬۰۰۰\\div ۴۰٬۰۰۰=۶,\\quad ۱۸٪-۲۵٪=-۷٪",
        "\\overline{x}=\\frac{x_{1}+x_{2}+x_{3}+x_{4}+x_{5}+x_{6}+x_{7}+x_{8}+x_{9}+x_{10}+x_{11}+x_{12}}{12}"
    )

    private fun render(dark: Boolean, name: String) {
        rule.setContent {
            MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
                // like every real screen, content sits on a Surface (sets LocalContentColor for light/dark)
                Surface(color = MaterialTheme.colorScheme.background) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Column(
                        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(8.dp).testTag("screen"),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        formulas.forEachIndexed { i, f ->
                            androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().testTag("f$i")) {
                                MathFormula(f, Modifier.fillMaxWidth(), fontSize = 18.sp, persianDigits = true)
                            }
                        }
                        MathAwareText(
                            "جمعیت یک منطقه ۱۲۰۰۰ نفر و مساحت آن ۴۰ کیلومتر مربع است. تراکم جمعیت:\n\\[D=\\frac{P}{A}=\\frac{12000}{40}=300\\]",
                            persianDigits = true
                        )
                    }
                }
                }
            }
        }
        rule.waitForIdle()
        // Draw the window's view tree straight into a bitmap (software canvas, Robolectric NATIVE graphics).
        // captureToImage() is not used: in compose-ui-test 1.7 (BOM 2024.09) it first calls forceRedraw(), which
        // waits for a FrameCommitCallback/OnDrawListener that Robolectric never fires (no RenderThread/VSYNC), so it
        // always times out after 2 s whatever is on screen. Newer ui-test skips forceRedraw on Robolectric for this
        // reason. waitForIdle() above passing proves the formulas themselves settle (no recomposition loop).
        val bmp = rule.runOnUiThread {
            val root = rule.activity.window.decorView
            Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { root.draw(Canvas(it)) }
        }
        System.getProperty("user.dir")?.let { File(it, "build/math-shots") }?.let { dir ->
            dir.mkdirs()
            File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        val bg = (if (dark) darkColorScheme() else lightColorScheme()).background.toArgb()
        var ink = 0
        var inkLum = 0.0
        for (y in 0 until bmp.height step 2) for (x in 0 until bmp.width step 2) {
            val p = bmp.getPixel(x, y)
            if (p != bg) {
                ink++
                inkLum += ((p shr 16 and 0xFF) * 0.299 + (p shr 8 and 0xFF) * 0.587 + (p and 0xFF) * 0.114)
            }
        }
        assertTrue("formulas must draw ink ($name): $ink", ink > 2000)
        val meanInk = inkLum / ink
        if (dark) assertTrue("dark theme ink must be lighter than the background ($meanInk)", meanInk > 60) else assertTrue("light theme ink must be darker than the background ($meanInk)", meanInk < 200)

        // the long formula scrolls inside its own area: it never makes the screen wider
        val screen = rule.onNodeWithTag("screen").getBoundsInRoot()
        val longOne = rule.onNodeWithTag("f${formulas.lastIndex}").getBoundsInRoot()
        assertTrue("formula wider than screen: $longOne vs $screen", longOne.right <= screen.right + 1.dp && longOne.left >= screen.left - 1.dp)
        // TalkBack reads a Persian description, never the raw LaTeX
        assertTrue(rule.onAllNodesWithContentDescription("کسر", substring = true).fetchSemanticsNodes().isNotEmpty())
        assertTrue(rule.onAllNodesWithContentDescription("\\frac", substring = true).fetchSemanticsNodes().isEmpty())
    }

    @Test @Config(qualifiers = "w360dp-h1600dp-xhdpi")
    fun light_small_screen() = render(dark = false, name = "math_light_360")

    @Test @Config(qualifiers = "w360dp-h1600dp-night-xhdpi")
    fun dark_small_screen() = render(dark = true, name = "math_dark_360")

    @Test @Config(qualifiers = "w840dp-h1400dp-xhdpi")
    fun light_large_screen() = render(dark = false, name = "math_light_840")
}
