package com.example.ui.learn

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.data.figures.MathModelRegistry
import com.example.ui.calm.CalmTheme
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * «مدل‌های شکل آموزشی»: همهٔ شکل‌ها و همهٔ مدل‌هایشان در ۴۱۱ و ۳۲۰ (هانوفر) بدون خطا رسم می‌شوند و دکمه‌های
 * انتخاب مدل کار می‌کنند؛ عکس ۴ درس روشن/تیره ۴۱۱/۳۲۰ در app/build/math-shots/figmodels_*.png (artifact math-shots).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MathModelShotsTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun set(content: @Composable () -> Unit) {
        rule.setContent {
            MyApplicationTheme { CalmTheme { Surface(color = MaterialTheme.colorScheme.background) { Box(Modifier.fillMaxSize()) { content() } } } }
        }
        rule.waitForIdle()
    }

    private fun renderEveryModel(pad: Int) {
        val all = MathModelRegistry.all
        val idx = mutableIntStateOf(0)
        set { Column(Modifier.padding(pad.dp)) { MathModelCard(all[idx.intValue]) } }
        var drawn = 0
        all.forEachIndexed { i, f ->
            rule.runOnIdle { idx.intValue = i }
            rule.waitForIdle()
            rule.onNodeWithTag("mm_card_${f.id}").assertExists()
            rule.onNodeWithTag("mm_canvas_${f.id}", useUnmergedTree = true).assertExists()
            drawn++
            if (f.models.size > 1) {
                for (m in f.models.indices.reversed()) {
                    rule.onNodeWithTag("mm_chip_${f.id}_$m", useUnmergedTree = true).performClick()
                    rule.waitForIdle()
                    rule.onNodeWithTag("mm_chip_${f.id}_$m", useUnmergedTree = true).assertIsSelected()
                    drawn++
                }
            }
        }
        assertTrue(drawn >= all.size)
    }

    @Test @Config(qualifiers = "w411dp-h2400dp-xhdpi")
    fun every_model_renders_411() = renderEveryModel(16)

    @Test @Config(qualifiers = "w320dp-h2400dp-night-mdpi")
    fun every_model_renders_320_dark() = renderEveryModel(8)

    private fun lessonShot(name: String, lessonId: String, pad: Int, modelIndex: Int = 0) {
        val figs = MathModelRegistry.forLesson(lessonId)
        assertTrue("no figures for $lessonId", figs.isNotEmpty())
        set {
            Column(
                Modifier.fillMaxWidth().padding(pad.dp).testTag("mm_shot_col"),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                figs.forEach { f -> MathModelCard(f, initialIndex = modelIndex) }
            }
        }
        rule.mainClock.advanceTimeBy(500)
        rule.waitForIdle()
        val bounds = rule.onNodeWithTag("mm_shot_col").fetchSemanticsNode().boundsInRoot
        val bmp = rule.runOnUiThread {
            val root = rule.activity.window.decorView
            Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { root.draw(Canvas(it)) }
        }
        val bottom = (bounds.bottom.toInt() + 24).coerceAtMost(bmp.height)
        val cropped = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bottom.coerceAtLeast(1))
        System.getProperty("user.dir")?.let { File(it, "build/math-shots") }?.let { dir ->
            dir.mkdirs()
            File(dir, "$name.png").outputStream().use { cropped.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    private val m01 = "found1406-math-01-add-subtract"
    private val m02 = "found1406-math-02-multiplication-fractions"
    private val m05 = "found1406-math-05-fractions-1"
    private val e204 = "elem2-math-04-adad-se-raghami"

    @Test @Config(qualifiers = "w411dp-h6000dp-xhdpi")
    fun m01_light_411() = lessonShot("figmodels_m01_light_411", m01, 16)
    @Test @Config(qualifiers = "w411dp-h6000dp-night-xhdpi")
    fun m01_dark_411() = lessonShot("figmodels_m01_dark_411", m01, 16)
    @Test @Config(qualifiers = "w320dp-h6000dp-xhdpi")
    fun m01_light_320() = lessonShot("figmodels_m01_light_320", m01, 8)
    @Test @Config(qualifiers = "w320dp-h6000dp-night-xhdpi")
    fun m01_dark_320_alt() = lessonShot("figmodels_m01_dark_320_model2", m01, 8, modelIndex = 1)

    @Test @Config(qualifiers = "w411dp-h6000dp-xhdpi")
    fun m02_light_411() = lessonShot("figmodels_m02_light_411", m02, 16)
    @Test @Config(qualifiers = "w411dp-h6000dp-night-xhdpi")
    fun m02_dark_411_alt() = lessonShot("figmodels_m02_dark_411_model2", m02, 16, modelIndex = 1)
    @Test @Config(qualifiers = "w320dp-h6000dp-xhdpi")
    fun m02_light_320_alt() = lessonShot("figmodels_m02_light_320_model2", m02, 8, modelIndex = 1)
    @Test @Config(qualifiers = "w320dp-h6000dp-night-xhdpi")
    fun m02_dark_320() = lessonShot("figmodels_m02_dark_320", m02, 8)

    @Test @Config(qualifiers = "w411dp-h6000dp-xhdpi")
    fun m05_light_411() = lessonShot("figmodels_m05_light_411", m05, 16)
    @Test @Config(qualifiers = "w411dp-h6000dp-night-xhdpi")
    fun m05_dark_411_alt() = lessonShot("figmodels_m05_dark_411_model2", m05, 16, modelIndex = 1)
    @Test @Config(qualifiers = "w320dp-h6000dp-xhdpi")
    fun m05_light_320_alt() = lessonShot("figmodels_m05_light_320_model3", m05, 8, modelIndex = 2)
    @Test @Config(qualifiers = "w320dp-h6000dp-night-xhdpi")
    fun m05_dark_320() = lessonShot("figmodels_m05_dark_320", m05, 8)

    @Test @Config(qualifiers = "w411dp-h4000dp-xhdpi")
    fun e204_light_411() = lessonShot("figmodels_e2m04_light_411", e204, 16)
    @Test @Config(qualifiers = "w411dp-h4000dp-night-xhdpi")
    fun e204_dark_411_alt() = lessonShot("figmodels_e2m04_dark_411_model2", e204, 16, modelIndex = 1)
    @Test @Config(qualifiers = "w320dp-h4000dp-xhdpi")
    fun e204_light_320() = lessonShot("figmodels_e2m04_light_320", e204, 8)
    @Test @Config(qualifiers = "w320dp-h4000dp-night-xhdpi")
    fun e204_dark_320() = lessonShot("figmodels_e2m04_dark_320", e204, 8)
}
