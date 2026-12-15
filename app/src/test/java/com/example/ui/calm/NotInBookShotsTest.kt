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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * برچسب «در کتاب نیست» در خوانندهٔ درس: درس تألیفی کامل (econ-z02، برچسب درس) و حقهٔ حفظ برچسب‌دار
 * (نمودار متنی logic-z02 گام ۱)، روشن/تاریک، ۴۱۱dp و ۳۲۰dp. تصویرها: app/build/math-shots/notinbook_*.png (آرتیفکت math-shots).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NotInBookShotsTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun shoot(name: String, lessonId: String, advance: Int, tag: String) {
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
        // خواننده درس را بیرون از ترد UI آماده می‌کند؛ تا دکمهٔ «متوجه شدم» پیدا شود صبر کن
        // فقط خود دکمه (متن دقیق)، نه جملهٔ راهنمای «هر بخش را که فهمیدی، «متوجه شدم» را بزن.»
        val next = { rule.onAllNodesWithText("متوجه شدم", substring = false, useUnmergedTree = true) }
        rule.waitUntil(60_000) { next().fetchSemanticsNodes().isNotEmpty() }
        rule.mainClock.advanceTimeBy(1500)
        repeat(advance) {
            rule.waitUntil(30_000) { next().fetchSemanticsNodes().isNotEmpty() }
            next()[0].performClick()
            rule.mainClock.advanceTimeBy(800)
        }
        runCatching { rule.waitUntil(20_000) { rule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() } }
        rule.waitForIdle()
        // مثل SimpleLayerShotsTest: captureToImage در Robolectric بی‌فریم می‌ماند؛ خود پنجره کشیده می‌شود
        val bmp = rule.runOnUiThread {
            val root = rule.activity.window.decorView
            Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { root.draw(Canvas(it)) }
        }
        System.getProperty("user.dir")?.let { File(it, "build/math-shots") }?.let { dir ->
            dir.mkdirs()
            File(dir, "notinbook_$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        assertTrue("no «در کتاب نیست» tag ($tag) on $name", rule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
    }

    // درس تألیفی کامل: برچسب درس بالای گام ۱
    @Test @Config(qualifiers = "w411dp-h1600dp-xhdpi")
    fun lesson_light_411() = shoot("lesson_econ_z02_light_411", "econ-z02-darsad-sood-maliyat", 1, "not_in_book_lesson")

    @Test @Config(qualifiers = "w411dp-h1600dp-night-xhdpi")
    fun lesson_dark_411() = shoot("lesson_econ_z02_dark_411", "econ-z02-darsad-sood-maliyat", 1, "not_in_book_lesson")

    @Test @Config(qualifiers = "w320dp-h1600dp-xhdpi")
    fun lesson_light_320() = shoot("lesson_econ_z02_light_320", "econ-z02-darsad-sood-maliyat", 1, "not_in_book_lesson")

    @Test @Config(qualifiers = "w320dp-h1600dp-night-xhdpi")
    fun lesson_dark_320() = shoot("lesson_econ_z02_dark_320", "econ-z02-darsad-sood-maliyat", 1, "not_in_book_lesson")

    // متن برچسب‌دار در درس قدیمی: نمودار متنی گام ۱ «پایه از صفر منطق ۲» (حقه‌های حفظ بیشترشان را MnemonicPurge1406 از قبل نشان نمی‌دهد)
    @Test @Config(qualifiers = "w411dp-h1800dp-xhdpi")
    fun trick_light_411() = shoot("diagram_logic_z02_light_411", "logic-z02-tarif-chist", 1, "not_in_book_tag")

    @Test @Config(qualifiers = "w411dp-h1800dp-night-xhdpi")
    fun trick_dark_411() = shoot("diagram_logic_z02_dark_411", "logic-z02-tarif-chist", 1, "not_in_book_tag")

    @Test @Config(qualifiers = "w320dp-h2000dp-xhdpi")
    fun trick_light_320() = shoot("diagram_logic_z02_light_320", "logic-z02-tarif-chist", 1, "not_in_book_tag")

    @Test @Config(qualifiers = "w320dp-h2000dp-night-xhdpi")
    fun trick_dark_320() = shoot("diagram_logic_z02_dark_320", "logic-z02-tarif-chist", 1, "not_in_book_tag")
}
