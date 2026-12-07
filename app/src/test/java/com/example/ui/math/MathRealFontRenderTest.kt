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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.example.ui.calm.CalmTheme
import com.example.ui.calm.OptionCard
import com.example.ui.calm.OptionState
import com.example.ui.calm.ReadingText
import com.example.ui.components.BidiFormatter
import com.example.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Formulas on the REAL app stack (MyApplicationTheme → CalmTheme → ReadingText / OptionCard, app font Vazirmatn),
 * as on the phone: a long wrapping Persian paragraph with inline formulas, display formulas in the lesson card,
 * and an MCQ option, at 360dp light/dark and at system font scale 1.3.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MathRealFontRenderTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val paragraph =
        "در اقتصاد، نرخ رشد از رابطهٔ \\(r=\\frac{Y_{2}-Y_{1}}{Y_{1}}\\times 100\\) به دست می‌آید و اگر تولید از ۲۴۰ به ۲۶۴ برسد، " +
            "رشد برابر \\(\\frac{264-240}{240}\\times 100=10\\) درصد است. در آمار، میانگین \\(\\bar{x}=\\frac{\\sum x_{i}}{n}\\) " +
            "و واریانس \\(\\sigma^{2}=\\frac{\\sum (x_{i}-\\bar{x})^{2}}{n}\\) را داریم؛ همچنین معادلهٔ x² + 2x − 3 = 0 دو ریشه دارد " +
            "و برای تابع y = a|x − h| + k نقطهٔ شکست (h, k) است و \\(x_{4}\\leq \\sqrt{a^{4}+b^{4}}\\approx \\pi\\) نیز برقرار است."

    private val lesson = paragraph +
        "\n\nتراکم جمعیت از این رابطه به دست می‌آید:\n\\[D=\\frac{P}{A}=\\frac{12000}{40}=300\\]" +
        "\n\n\\[x=\\frac{-b\\pm\\sqrt{b^{2}-4ac}}{2a}\\]" +
        "\n\n\\[\\sum_{i=1}^{n} x_{i}+\\int_{0}^{1} x^{2}\\,dx\\leq \\lim_{x\\to 0}\\frac{\\sin x}{x}\\]" +
        "\n\n\\[\\text{شاخص}=\\frac{\\text{قیمت سال جاری}}{\\text{قیمت سال پایه}}\\times 100\\]" +
        "\n\n\\[\\begin{bmatrix} 1 & 2 \\\\ 3 & 4 \\end{bmatrix}\\cdot \\left(\\frac{a}{b}\\right)^{2}\\]"

    private fun render(name: String) {
        var layout: TextLayoutResult? = null
        rule.setContent {
            MyApplicationTheme {
                CalmTheme {
                    Surface(color = MaterialTheme.colorScheme.background) {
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
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        val bmp = rule.runOnUiThread {
            val root = rule.activity.window.decorView
            Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { root.draw(Canvas(it)) }
        }
        System.getProperty("user.dir")?.let { File(it, "build/math-shots") }?.let { dir ->
            dir.mkdirs()
            File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        // report where each inline formula island landed (line of its first and last character)
        val l = layout
        val text = l?.layoutInput?.text?.text
        if (l != null && text != null) {
            var i = text.indexOf('\u2066')
            while (i >= 0) {
                val end = text.indexOf('\u2069', i)
                println("island ${text.substring(i, end + 1)} lines ${l.getLineForOffset(i)}..${l.getLineForOffset(end)}")
                i = text.indexOf('\u2066', end + 1)
            }
        }
    }

    @Test @Config(qualifiers = "w360dp-h1800dp-xhdpi")
    fun real_light_360() = render("real_light_360")

    @Test @Config(qualifiers = "w360dp-h1800dp-night-xhdpi")
    fun real_dark_360() = render("real_dark_360")

    @Test @Config(qualifiers = "w360dp-h2200dp-xhdpi")
    fun real_light_360_fontscale_130() {
        RuntimeEnvironment.setFontScale(1.3f)
        render("real_light_360_fs130")
    }
}
