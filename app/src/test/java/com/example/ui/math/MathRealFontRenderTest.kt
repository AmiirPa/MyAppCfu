package com.example.ui.math

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.ui.calm.CalmTheme
import com.example.ui.calm.OptionCard
import com.example.ui.calm.OptionState
import com.example.ui.calm.ReadingText
import com.example.ui.components.BidiFormatter
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.VazirmatnFontFamily
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.abs

/**
 * Formulas on the REAL app stack (MyApplicationTheme → CalmTheme → ReadingText / OptionCard, app font Vazirmatn)
 * as on the phone (bug report from a Samsung SM-A566B: "formulas look broken — half on top, half on bottom; the
 * font is not applied to them"):
 *  - a long wrapping Persian paragraph with inline formulas: every formula stays on ONE line;
 *  - display formulas in the lesson card: their box contains all of their ink (nothing can be clipped by the card)
 *    and a fraction is compact (numerator and denominator hug the bar, not torn apart by the font's tall line box);
 *  - formulas are drawn with the app font (the surrounding text style's family), not the platform default;
 *  - all of it also at system font scale 1.3. Screenshots go to app/build/math-shots for review.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MathRealFontRenderTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    /**
     * v58.3: the app's default font is now the phone font (FontFamily.Default), which would make "app font" and
     * "platform font" identical. This test checks that formulas follow the APP font, so it picks Vazirmatn as the app
     * font first (as a student can in Settings) and keeps its Vazirmatn-vs-platform comparison meaningful.
     */
    @org.junit.Before
    fun pickVazirmatnAsAppFont() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        ctx.getSharedPreferences(com.example.ui.theme.SystemFontMigration.PREFS, android.content.Context.MODE_PRIVATE).edit()
            .putBoolean(com.example.ui.theme.SystemFontMigration.KEY_DONE, true).commit()
        ctx.getSharedPreferences("konkoor_expressive_theme_prefs", android.content.Context.MODE_PRIVATE).edit()
            .putString("font_preset_v35", com.example.ui.theme.BuiltInFontPreset.VAZIRMATN.name).commit()
    }

    private val paragraph =
        "در اقتصاد، نرخ رشد از رابطهٔ \\(r=\\frac{Y_{2}-Y_{1}}{Y_{1}}\\times 100\\) به دست می‌آید و اگر تولید از ۲۴۰ به ۲۶۴ برسد، " +
            "رشد برابر \\(\\frac{264-240}{240}\\times 100=10\\) درصد است. در آمار، میانگین \\(\\bar{x}=\\frac{\\sum x_{i}}{n}\\) " +
            "و واریانس \\(\\sigma^{2}=\\frac{\\sum (x_{i}-\\bar{x})^{2}}{n}\\) را داریم؛ همچنین معادلهٔ x² + 2x − 3 = 0 دو ریشه دارد " +
            "و برای تابع y = a|x − h| + k نقطهٔ شکست (h, k) است و \\(x_{4}\\leq \\sqrt{a^{4}+b^{4}}\\approx \\pi\\) نیز برقرار است."

    private val lesson = paragraph +
        "\n\nتراکم جمعیت از این رابطه به دست می‌آید:\n\\[D=\\frac{P}{A}=\\frac{12000}{40}=300\\]" +
        "\n\n\\[x=\\frac{-b\\pm\\sqrt{b^{2}-4ac}}{2a}\\]"

    /** Display formulas checked one by one inside a lesson-like card. */
    private val display = listOf(
        "D=\\frac{P}{A}=\\frac{12000}{40}=300",
        "x=\\frac{-b\\pm\\sqrt{b^{2}-4ac}}{2a}",
        "\\sum_{i=1}^{n} x_{i}+\\int_{0}^{1} x^{2}\\,dx\\leq \\lim_{x\\to 0}\\frac{\\sin x}{x}",
        "\\text{شاخص}=\\frac{\\text{قیمت سال جاری}}{\\text{قیمت سال پایه}}\\times 100",
        "\\begin{bmatrix} 1 & 2 \\\\ 3 & 4 \\end{bmatrix}\\cdot \\left(\\frac{a}{b}\\right)^{2}+\\vec{v}+\\bar{x}",
        "f(x)=\\begin{cases} x^{2} & x\\geq 0 \\\\ -x & x<0 \\end{cases}"
    )

    private fun render(name: String, fontScale: Float) {
        var layout: TextLayoutResult? = null
        var density: Density? = null
        var bodyPx = 0f
        rule.setContent {
            // system font scale (Settings → Display → Font size), as CalmTheme reads it from the platform density
            val platform = androidx.compose.ui.platform.LocalDensity.current
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalDensity provides Density(platform.density, fontScale)
            ) {
            MyApplicationTheme {
                CalmTheme {
                    Surface(color = MaterialTheme.colorScheme.background) {
                        val d = androidx.compose.ui.platform.LocalDensity.current
                        density = d
                        bodyPx = with(d) { MaterialTheme.typography.bodyLarge.fontSize.toPx() }
                        Column(
                            Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp).testTag("screen"),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ReadingText(lesson)
                            OptionCard(text = "\\(\\frac{3}{4}+x^{2}\\)", state = OptionState.IDLE, optionNumber = 2, onClick = {})
                            OptionCard(text = "مقدار \\(\\sqrt{x_{1}^{2}+x_{2}^{2}}\\) برابر ۵ است", state = OptionState.IDLE, optionNumber = 3, onClick = {})
                            val formatted = remember { BidiFormatter.formatMixedPersianText(paragraph, true) }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Box(Modifier.fillMaxWidth().padding(10.dp)) {
                                    Text(formatted, style = MaterialTheme.typography.bodyLarge, onTextLayout = { layout = it })
                                }
                            }
                            // lesson-card formulas (as ReadingBlock.MathDisplay draws them)
                            display.forEachIndexed { i, f ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    MathFormula(
                                        source = f,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp).testTag("disp$i"),
                                        fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                                        persianDigits = true
                                    )
                                }
                            }
                            // font identity: default (theme/app font) vs explicit Vazirmatn vs platform default
                            MathFormula("x+12=\\frac{a}{b}", Modifier.testTag("fontApp"), display = false, persianDigits = true)
                            MathFormula("x+12=\\frac{a}{b}", Modifier.testTag("fontVazir"), display = false, persianDigits = true, fontFamily = VazirmatnFontFamily)
                            MathFormula("x+12=\\frac{a}{b}", Modifier.testTag("fontPlatform"), display = false, persianDigits = true, fontFamily = FontFamily.Default)
                        }
                    }
                }
            }
            }
        }
        rule.waitForIdle()
        // draw the Compose view itself, so bitmap pixels and getBoundsInRoot() share one origin
        val bmp = rule.runOnUiThread {
            val root = rule.activity.findViewById<android.view.ViewGroup>(android.R.id.content).getChildAt(0)
            Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { root.draw(Canvas(it)) }
        }
        System.getProperty("user.dir")?.let { File(it, "build/math-shots") }?.let { dir ->
            dir.mkdirs()
            File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        assertEquals("system font scale applied", fontScale, density!!.fontScale, 0.01f)

        // 1) every inline formula of the wrapping paragraph stays on one line (never half on one line, half on the next)
        val l = layout!!
        val text = l.layoutInput.text.text
        var i = text.indexOf('\u2066')
        var islands = 0
        while (i >= 0) {
            val end = text.indexOf('\u2069', i)
            val first = l.getLineForOffset(i)
            val last = l.getLineForOffset(end)
            assertEquals("inline formula split over lines $first..$last: ${MathEngine.unglue(text.substring(i, end + 1))}", first, last)
            islands++
            i = text.indexOf('\u2066', end + 1)
        }
        assertTrue("paragraph must wrap over several lines (${l.lineCount}) and hold the formulas ($islands)", l.lineCount >= 4 && islands >= 6)

        // 2) display formulas: all ink inside the formula's own box, and fractions compact
        display.indices.forEach { k ->
            val r = rule.onNodeWithTag("disp$k").getBoundsInRoot()
            val box = with(density!!) { Rect(r.left.toPx(), r.top.toPx(), r.right.toPx(), r.bottom.toPx()) }
            assertInkInside(bmp, box, "display formula $k «${display[k]}» ($name)")
            if (k == 0) {
                // D = P/A = 12000/40 = 300: two short lines and a bar. With the font's line boxes it was > 3.2 em tall.
                assertTrue("fraction torn apart: height ${box.height} px for em $bodyPx px ($name)", box.height < bodyPx * 3.0f)
                assertTrue("fraction squashed: height ${box.height} px for em $bodyPx px ($name)", box.height > bodyPx * 1.5f)
            }
        }

        // 3) the formula is drawn in the app font: same pixels as an explicit Vazirmatn formula, not as the platform font
        val app = crop(bmp, "fontApp", density!!)
        val vaz = crop(bmp, "fontVazir", density!!)
        val plat = crop(bmp, "fontPlatform", density!!)
        assertTrue("formula does not use the app font", same(app, vaz))
        assertTrue("app font and platform font render identically?", !same(app, plat))
    }

    private fun crop(bmp: Bitmap, tag: String, d: Density): Bitmap {
        val r = rule.onNodeWithTag(tag).getBoundsInRoot()
        val x = with(d) { r.left.toPx() }.toInt().coerceAtLeast(0)
        val y = with(d) { r.top.toPx() }.toInt().coerceAtLeast(0)
        val w = with(d) { (r.right - r.left).toPx() }.toInt().coerceAtMost(bmp.width - x)
        val h = with(d) { (r.bottom - r.top).toPx() }.toInt().coerceAtMost(bmp.height - y)
        return Bitmap.createBitmap(bmp, x, y, w, h)
    }

    private fun same(a: Bitmap, b: Bitmap): Boolean {
        if (a.width != b.width || a.height != b.height) return false
        for (y in 0 until a.height) for (x in 0 until a.width) if (a.getPixel(x, y) != b.getPixel(x, y)) return false
        return true
    }

    /** No ink pixel of the formula's columns lies in the band just above or below its box (inside its card). */
    private fun assertInkInside(bmp: Bitmap, box: Rect, what: String) {
        val left = box.left.toInt().coerceAtLeast(0)
        val right = box.right.toInt().coerceAtMost(bmp.width - 1)
        val top = box.top.toInt()
        val bottom = box.bottom.toInt()
        // card background = the most common colour inside the box
        val counts = HashMap<Int, Int>()
        for (y in top until bottom step 2) for (x in left until right step 2) counts.merge(bmp.getPixel(x, y), 1, Int::plus)
        val bg = counts.maxByOrNull { it.value }!!.key
        fun isInk(p: Int): Boolean {
            val dr = abs((p shr 16 and 0xFF) - (bg shr 16 and 0xFF))
            val dg = abs((p shr 8 and 0xFF) - (bg shr 8 and 0xFF))
            val db = abs((p and 0xFF) - (bg and 0xFF))
            return dr + dg + db > 120
        }
        var inside = 0
        for (y in top until bottom) for (x in left..right) if (isInk(bmp.getPixel(x, y))) inside++
        assertTrue("$what draws nothing", inside > 50)
        // the card's own padding band (8dp above/below the formula, minus the border) must be empty
        val band = 6
        for (y in (top - band).coerceAtLeast(0) until top) for (x in left + 4..right - 4)
            assertTrue("$what: ink above its box at y=$y (would be clipped)", !isInk(bmp.getPixel(x, y)))
        for (y in bottom until (bottom + band).coerceAtMost(bmp.height)) for (x in left + 4..right - 4)
            assertTrue("$what: ink below its box at y=$y (would be clipped)", !isInk(bmp.getPixel(x, y)))
    }

    @Test @Config(qualifiers = "w360dp-h2400dp-xhdpi")
    fun real_light_360() = render("real_light_360", 1f)

    @Test @Config(qualifiers = "w360dp-h2400dp-night-xhdpi")
    fun real_dark_360() = render("real_dark_360", 1f)

    @Test @Config(qualifiers = "w360dp-h3000dp-xhdpi")
    fun real_light_360_fontscale_130() = render("real_light_360_fs130", 1.3f)
}
