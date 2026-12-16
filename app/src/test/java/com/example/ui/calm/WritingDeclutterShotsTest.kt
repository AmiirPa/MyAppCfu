package com.example.ui.calm

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * writing-declutter: تصویر قبل/بعد در یک اجرا (LessonDeclutter1406.enabled خاموش = قبل، روشن = بعد).
 * تصویر: app/build/math-shots/declutter_<before|after>_*.png (آرتیفکت math-shots).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WritingDeclutterShotsTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun shoot(name: String, lessonId: String, advance: Int, after: Boolean) {
        com.example.data.curriculum.LessonDeclutter1406.enabled = after
        try {
            val vm = KonkoorViewModel(null, null)
            val state = KonkoorUiState(
                allLessons = FlashcardAndQuizBank.allLessons,
                allFlashcards = FlashcardAndQuizBank.flashcards,
                allQuizQuestions = FlashcardAndQuizBank.quizQuestions
            )
            rule.setContent {
                MyApplicationTheme {
                    CalmTheme {
                        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                            LessonReaderScreen(lessonId, vm, state, CalmNavigator())
                        }
                    }
                }
            }
            val next = { rule.onAllNodesWithText("متوجه شدم", substring = false, useUnmergedTree = true) }
            rule.waitUntil(60_000) { next().fetchSemanticsNodes().isNotEmpty() }
            rule.mainClock.advanceTimeBy(1500)
            repeat(advance) {
                rule.waitUntil(30_000) { next().fetchSemanticsNodes().isNotEmpty() }
                next()[0].performClick()
                rule.mainClock.advanceTimeBy(800)
            }
            rule.waitForIdle()
            val bmp = rule.runOnUiThread {
                val root = rule.activity.window.decorView
                Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { root.draw(Canvas(it)) }
            }
            System.getProperty("user.dir")?.let { File(it, "build/math-shots") }?.let { dir ->
                dir.mkdirs()
                File(dir, "declutter_${if (after) "after" else "before"}_$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
        } finally {
            com.example.data.curriculum.LessonDeclutter1406.enabled = true
        }
    }

    private val found = "found1406-math-01-add-subtract"
    private val math10 = "math1-f2-d1-mafhoom-tabe"

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi") fun f_intro_b() = shoot("found_math01_intro_light_411", found, 0, false)
    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi") fun f_intro_a() = shoot("found_math01_intro_light_411", found, 0, true)
    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi") fun f_step1_b() = shoot("found_math01_step1_light_411", found, 1, false)
    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi") fun f_step1_a() = shoot("found_math01_step1_light_411", found, 1, true)
    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi") fun m_intro_b() = shoot("math10_tabe_intro_light_411", math10, 0, false)
    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi") fun m_intro_a() = shoot("math10_tabe_intro_light_411", math10, 0, true)
    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi") fun m_step1_b() = shoot("math10_tabe_step1_light_411", math10, 1, false)
    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi") fun m_step1_a() = shoot("math10_tabe_step1_light_411", math10, 1, true)
}
