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
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.calm.CalmNavigator
import com.example.ui.calm.CalmTheme
import com.example.ui.calm.LessonReaderScreen
import com.example.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * «خیلی ساده»: تصویر خوانندهٔ درس (بالای درس) و خود کارت (کامل) در ۴۱۱dp روشن.
 * تصویرها در app/build/math-shots/simple_*.png (آرتیفکت math-shots در CI).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SimpleLayerShotsTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun lesson(id: String) = FlashcardAndQuizBank.getEnrichedLesson(FlashcardAndQuizBank.allLessons.first { it.id == id })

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

    private fun reader(name: String, id: String) {
        org.junit.Assume.assumeTrue(com.example.data.curriculum.SimpleLayer1406.forLesson(id) != null)
        val vm = KonkoorViewModel(null, null)
        val state = KonkoorUiState(allLessons = FlashcardAndQuizBank.allLessons, allFlashcards = FlashcardAndQuizBank.flashcards, allQuizQuestions = FlashcardAndQuizBank.quizQuestions)
        shoot(name, "simple_layer_card") { LessonReaderScreen(id, vm, state, CalmNavigator()) }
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

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun math_reader_light_411() = reader("simple_math_reader_light_411", "math1-r1-adad-kasr-darsad")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun math_card_light_411() = card("simple_math_card_light_411", "math1-r1-adad-kasr-darsad")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun arabic_card_light_411() = card("simple_arabic_card_light_411", "arabic0-00-paye-07-mazi")

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun arabic_reader_light_411() = reader("simple_arabic_reader_light_411", "arabic0-00-paye-07-mazi")
}
