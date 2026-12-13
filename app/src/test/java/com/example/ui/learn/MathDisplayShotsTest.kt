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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.figures.ArabicFigures1406
import com.example.ui.calm.CalmTheme
import com.example.ui.calm.OptionCard
import com.example.ui.calm.OptionState
import com.example.ui.components.LessonFigureCard
import com.example.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * تصویرهای اصلاح نمایش (CI، artifact math-shots): محور اعداد، گزینه‌های فقط‌عددی، درس فرمول‌دار با رقم فارسی،
 * و کارت‌های ۱۴ صیغه (پیوستگی حروف سر شناسهٔ رنگی). app/build/math-shots/fix_*.png
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MathDisplayShotsTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun shoot(name: String, content: @Composable () -> Unit) {
        rule.setContent {
            MyApplicationTheme { CalmTheme { Surface(color = MaterialTheme.colorScheme.background) { Box(Modifier.fillMaxSize().testTag("shot_root")) { content() } } } }
        }
        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(2000)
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

    private fun lesson(id: String) = FlashcardAndQuizBank.getEnrichedLesson(FlashcardAndQuizBank.allLessons.first { it.id == id })

    @Test @Config(qualifiers = "w411dp-h420dp-xhdpi")
    fun number_line_light_411() = shoot("fix_number_line_light_411") {
        Column(Modifier.padding(16.dp)) { LessonMathVisual(MathKind.NUMBER_LINE) }
    }

    @Test @Config(qualifiers = "w411dp-h420dp-night-xhdpi")
    fun number_line_dark_411() = shoot("fix_number_line_dark_411") {
        Column(Modifier.padding(16.dp)) { LessonMathVisual(MathKind.NUMBER_LINE) }
    }

    @Test @Config(qualifiers = "w320dp-h360dp-xhdpi")
    fun number_line_light_320() = shoot("fix_number_line_light_320") {
        Column(Modifier.padding(12.dp)) { LessonMathVisual(MathKind.NUMBER_LINE) }
    }

    @Test @Config(qualifiers = "w411dp-h900dp-night-xhdpi")
    fun quiz_digit_options_dark_411() {
        val q = lesson("found1406-math-04-negative-numbers").miniCheck
        shoot("fix_quiz_digit_options_dark_411") {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(q.question, style = MaterialTheme.typography.titleLarge)
                q.options.forEachIndexed { i, o -> OptionCard(text = o, state = OptionState.IDLE, optionNumber = i + 1, onClick = {}) }
            }
        }
    }

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun formula_lesson_simple_card_light_411() {
        org.junit.Assume.assumeTrue(com.example.data.curriculum.SimpleLayer1406.forLesson("math1-f1-d2-hal-moadele-daraje2") != null)
        val l = lesson("math1-f1-d2-hal-moadele-daraje2")
        shoot("fix_formula_lesson_light_411") {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp)) {
                SimpleLayerCard(l)
                LessonMathVisual(MathKind.EQUATION)
            }
        }
    }

    @Test @Config(qualifiers = "w411dp-h3000dp-night-xhdpi")
    fun sigha_cards_dark_411() {
        val fig = ArabicFigures1406.figures.first { it.id == "arabic0-00-paye-07-mazi-fig1" }
        shoot("fix_sigha_cards_dark_411") { Box(Modifier.padding(16.dp)) { LessonFigureCard(fig) } }
    }
}
