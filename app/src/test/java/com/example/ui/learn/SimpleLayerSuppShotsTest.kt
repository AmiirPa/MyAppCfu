package com.example.ui.learn

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.ui.calm.CalmTheme
import com.example.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * «خیلی ساده»، صفحه‌های تکمیلی پایهٔ ۱۰ تا ۱۲: یک تصویر کارت کامل برای هر نوع (روش مطالعه، کارگاه/تمرین، تکمیلی)
 * در ۴۱۱dp روشن. تصویرها در app/build/math-shots/simple_supp_*.png (آرتیفکت math-shots در CI).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SimpleLayerSuppShotsTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun lesson(id: String) = FlashcardAndQuizBank.getEnrichedLesson(
        FlashcardAndQuizBank.allLessons.firstOrNull { it.id == id } ?: com.example.data.catalog.OptionalLibrary1406.byId.getValue(id)
    )

    private fun shoot(name: String, readyTag: String, expandTag: String? = null, content: @Composable () -> Unit) {
        rule.setContent {
            MyApplicationTheme { CalmTheme { Surface(color = MaterialTheme.colorScheme.background) { Box(Modifier.fillMaxSize()) { content() } } } }
        }
        rule.waitUntil(60_000) { rule.onAllNodesWithTag(readyTag).fetchSemanticsNodes().isNotEmpty() }
        if (expandTag != null) {
            rule.onAllNodesWithTag(expandTag).fetchSemanticsNodes().firstOrNull()?.let {
                rule.onNodeWithTag(expandTag).performTouchInput { click(androidx.compose.ui.geometry.Offset(width / 2f, 40f)) }
            }
        }
        rule.mainClock.advanceTimeBy(1500)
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

    private fun card(name: String, id: String) {
        org.junit.Assume.assumeTrue(com.example.data.curriculum.SimpleLayer1406.forLesson(id) != null)
        val l = lesson(id)
        shoot(name, "simple_layer_card", expandTag = "lesson_diagram_card") {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp)) {
                SimpleLayerCard(l)
                LessonDiagramCard(l)
            }
        }
    }

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun supp_method_card_light_411() = card("simple_supp_method_card_light_411", "site-sub-01")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun supp_workshop_card_light_411() = card("simple_supp_workshop_card_light_411", "fon-practice-03-fon1-f3")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun supp_extra_card_light_411() = card("simple_supp_extra_card_light_411", "soc-gap-soc1-11-cultural-transformation-chain")

    // لایهٔ نوشته‌شده (written): یک صفحه از هر نوع
    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun suppw_method_card_light_411() = card("simple_suppw_method_card_light_411", "site-sub-05")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun suppw_workshop_card_light_411() = card("simple_suppw_workshop_card_light_411", "arooz-quick-05")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun suppw_extra_card_light_411() = card("simple_suppw_extra_card_light_411", "soc_master_10_11_12_full_encyclopedia")
}
