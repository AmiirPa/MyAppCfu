package com.example.ui.learn

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.data.figures.ArabicFigures1406
import com.example.ui.calm.CalmTheme
import com.example.ui.components.LessonFigureCard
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
 * کارت «جدول کامل ۱۴ صیغه ماضی «ذَهَبَ»» روی پشتهٔ واقعی اپ: نمای نموداری پیش‌فرض، کلید «جدول» دیده می‌شود،
 * جدول بومی پس از یک لمس. تصویرها در app/build/math-shots/sigha_*.png (آرتیفکت math-shots در CI).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SighaFigureRenderTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val fig = ArabicFigures1406.figures.first { it.id == "arabic0-00-paye-07-mazi-fig1" }

    private fun render(name: String, table: Boolean = false) {
        rule.setContent {
            MyApplicationTheme {
                CalmTheme {
                    Surface(color = MaterialTheme.colorScheme.background) {
                        Box(Modifier.fillMaxSize().padding(16.dp)) { LessonFigureCard(fig) }
                    }
                }
            }
        }
        rule.waitForIdle()
        assertTrue("toggle visible", rule.onAllNodesWithTag("sigha_figure_toggle").fetchSemanticsNodes().isNotEmpty())
        if (table) {
            rule.onNodeWithTag("sigha_figure_view_table").performClick()
            rule.waitForIdle()
            assertTrue("native table shown", rule.onAllNodesWithTag("figure_native_table").fetchSemanticsNodes().isNotEmpty())
        } else {
            assertTrue("picture view is the default", rule.onAllNodesWithTag("sigha_picture_view").fetchSemanticsNodes().isNotEmpty())
        }
        rule.mainClock.advanceTimeBy(1000)
        rule.waitForIdle()
        val bmp = rule.runOnUiThread {
            val root = rule.activity.window.decorView
            Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { root.draw(Canvas(it)) }
        }
        System.getProperty("user.dir")?.let { File(it, "build/math-shots") }?.let { dir ->
            dir.mkdirs()
            File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test @Config(qualifiers = "w411dp-h3000dp-xhdpi")
    fun picture_light_411() = render("sigha_picture_light_411")

    @Test @Config(qualifiers = "w411dp-h3000dp-night-xhdpi")
    fun picture_dark_411() = render("sigha_picture_dark_411")

    @Test @Config(qualifiers = "w320dp-h4600dp-xhdpi")
    fun picture_light_320() = render("sigha_picture_light_320")

    @Test @Config(qualifiers = "w360dp-h3600dp-xhdpi")
    fun table_light_360() = render("sigha_table_light_360", table = true)

    @Test @Config(qualifiers = "w360dp-h3600dp-night-xhdpi")
    fun table_dark_360() = render("sigha_table_dark_360", table = true)
}
