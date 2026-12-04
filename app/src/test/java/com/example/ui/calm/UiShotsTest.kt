package com.example.ui.calm

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * تصویرهای صفحه برای بازبینی طراحی (خانه، درس، آزمون) در عرض‌ها و مقیاس فونت‌های مختلف.
 * فقط وقتی متغیر محیطی UI_SHOTS_DIR تنظیم شده باشد اجرا می‌شود (در CI رد می‌شود).
 *   UI_SHOTS_DIR=/path ./gradlew testDebugUnitTest --tests com.example.ui.calm.UiShotsTest
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class UiShotsTest {

    @get:Rule
    val rule = createComposeRule()

    private val outDir: File? = System.getenv("UI_SHOTS_DIR")?.let { File(it) }
    private val tag: String = System.getenv("UI_SHOTS_TAG") ?: "after"

    private fun uiState() = KonkoorUiState(
        allLessons = FlashcardAndQuizBank.allLessons,
        allFlashcards = FlashcardAndQuizBank.flashcards,
        allQuizQuestions = FlashcardAndQuizBank.quizQuestions
    )

    private fun shoot(name: String, fontScale: Float = 1f, advance: Int = 0, content: @Composable (KonkoorViewModel, KonkoorUiState, CalmNavigator) -> Unit) {
        assumeTrue("UI_SHOTS_DIR not set", outDir != null)
        if (fontScale != 1f) RuntimeEnvironment.setFontScale(fontScale)
        val vm = KonkoorViewModel(null, null)
        val state = uiState()
        val nav = CalmNavigator()
        rule.setContent {
            MyApplicationTheme {
                CalmTheme {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                        content(vm, state, nav)
                    }
                }
            }
        }
        rule.mainClock.advanceTimeBy(1500)
        repeat(advance) {
            rule.onAllNodesWithText("متوجه شدم")[0].performClick()
            rule.mainClock.advanceTimeBy(800)
        }
        rule.waitForIdle()
        val bmp = rule.onRoot().captureToImage().asAndroidBitmap()
        outDir!!.mkdirs()
        File(outDir, "${tag}_$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private val lessonId = "ar12-01-lesson1-la-nafy-jins"

    // ── درس: سرصفحه/مقدمه و گام اول ──
    @Test @Config(qualifiers = "w360dp-h1400dp-xhdpi")
    fun lesson_intro_360() = shoot("lesson_intro_360") { vm, s, nav -> LessonReaderScreen(lessonId, vm, s, nav) }

    @Test @Config(qualifiers = "w360dp-h1400dp-xhdpi")
    fun lesson_step_360() = shoot("lesson_step_360", advance = 1) { vm, s, nav -> LessonReaderScreen(lessonId, vm, s, nav) }

    @Test @Config(qualifiers = "w411dp-h1400dp-xhdpi")
    fun lesson_step_411() = shoot("lesson_step_411", advance = 1) { vm, s, nav -> LessonReaderScreen(lessonId, vm, s, nav) }

    @Test @Config(qualifiers = "w840dp-h1200dp-xhdpi")
    fun lesson_step_840() = shoot("lesson_step_840", advance = 1) { vm, s, nav -> LessonReaderScreen(lessonId, vm, s, nav) }

    @Test @Config(qualifiers = "w411dp-h1400dp-xhdpi")
    fun lesson_step_411_font150() = shoot("lesson_step_411_font150", fontScale = 1.5f, advance = 1) { vm, s, nav -> LessonReaderScreen(lessonId, vm, s, nav) }

    @Test @Config(qualifiers = "w411dp-h1400dp-night-xhdpi")
    fun lesson_step_411_dark() = shoot("lesson_step_411_dark", advance = 1) { vm, s, nav -> LessonReaderScreen(lessonId, vm, s, nav) }

    // ── خانه ──
    @Test @Config(qualifiers = "w360dp-h1600dp-xhdpi")
    fun home_360() = shoot("home_360") { vm, s, nav -> TodayScreen(vm, s, nav) }

    @Test @Config(qualifiers = "w411dp-h1600dp-xhdpi")
    fun home_411() = shoot("home_411") { vm, s, nav -> TodayScreen(vm, s, nav) }

    @Test @Config(qualifiers = "w840dp-h1200dp-xhdpi")
    fun home_840() = shoot("home_840") { vm, s, nav -> TodayScreen(vm, s, nav) }

    @Test @Config(qualifiers = "w411dp-h1600dp-xhdpi")
    fun home_411_font150() = shoot("home_411_font150", fontScale = 1.5f) { vm, s, nav -> TodayScreen(vm, s, nav) }

    // ── درس (فهرست کتاب‌ها و درس‌ها) ──
    @Test @Config(qualifiers = "w411dp-h1800dp-xhdpi")
    fun subject_math_411() = shoot("subject_math_411") { _, s, nav -> SubjectDetailScreen("math", s, nav) }

    @Test @Config(qualifiers = "w411dp-h2000dp-xhdpi")
    fun book_math10_411() = shoot("book_math10_411") { _, s, nav -> BookScreen("math", "G10", s, nav) }

    @Test @Config(qualifiers = "w411dp-h1800dp-xhdpi")
    fun subjects_411() = shoot("subjects_411") { _, s, nav -> SubjectsScreen(s, nav) }

    // ── آزمون ──
    @Test @Config(qualifiers = "w360dp-h1400dp-xhdpi")
    fun quiz_360() = shoot("quiz_360") { vm, s, nav -> QuizScreen("arabic", vm, s, nav) }

    @Test @Config(qualifiers = "w411dp-h1400dp-xhdpi")
    fun quiz_411() = shoot("quiz_411") { vm, s, nav -> QuizScreen("arabic", vm, s, nav) }

    @Test @Config(qualifiers = "w840dp-h1200dp-xhdpi")
    fun quiz_840() = shoot("quiz_840") { vm, s, nav -> QuizScreen("arabic", vm, s, nav) }

    @Test @Config(qualifiers = "w411dp-h1400dp-xhdpi")
    fun quiz_411_font150() = shoot("quiz_411_font150", fontScale = 1.5f) { vm, s, nav -> QuizScreen("arabic", vm, s, nav) }

    @Test @Config(qualifiers = "w411dp-h1400dp-xhdpi")
    fun practice_411() = shoot("practice_411") { vm, s, nav -> PracticeScreen(vm, s, nav) }
}
