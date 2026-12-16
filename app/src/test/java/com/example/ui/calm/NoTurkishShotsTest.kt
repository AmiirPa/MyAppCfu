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
 * حذف ترکی (کاربر ۱۴۰۵/۰۹/۲۵): تصویر گام ۱ «found1406-math-01-add-subtract» در خوانندهٔ درس، ۴۱۱dp روشن.
 * همان تست روی main قبل از برش و روی شاخهٔ no-turkish بعد از برش اجرا می‌شود (قبل/بعد).
 * تصویر: app/build/math-shots/noturk_*.png (آرتیفکت math-shots).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NoTurkishShotsTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun shoot(name: String, lessonId: String, advance: Int) {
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
            File(dir, "noturk_$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun found_math01_intro_light_411() = shoot("found_math01_intro_light_411", "found1406-math-01-add-subtract", 0)

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun found_math01_step1_light_411() = shoot("found_math01_step1_light_411", "found1406-math-01-add-subtract", 1)
}
