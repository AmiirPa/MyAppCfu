package com.example.ui.calm

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.test.core.app.ApplicationProvider
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * «سبک خواندن»: هر چهار حالت روی خوانندهٔ درس (۴۱۱dp، روشن) + فلش‌کارت کشویی.
 * تصویرها در app/build/math-shots/reading_*.png (آرتیفکت math-shots در CI).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ReadingStyleShotsTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val lessonId = "ar12-01-lesson1-la-nafy-jins"

    private fun uiState() = KonkoorUiState(
        allLessons = FlashcardAndQuizBank.allLessons,
        allFlashcards = FlashcardAndQuizBank.flashcards,
        allQuizQuestions = FlashcardAndQuizBank.quizQuestions
    )

    private fun shoot(name: String, style: ReadingStyle, readyTag: String, styleTag: String?, content: @Composable (KonkoorViewModel, KonkoorUiState, CalmNavigator) -> Unit) {
        ReadingStyleState.update(ApplicationProvider.getApplicationContext(), style)
        val vm = KonkoorViewModel(null, null)
        val state = uiState()
        val nav = CalmNavigator()
        rule.setContent {
            MyApplicationTheme {
                CalmTheme {
                    Surface(color = MaterialTheme.colorScheme.background) {
                        Box(Modifier.fillMaxSize()) { content(vm, state, nav) }
                    }
                }
            }
        }
        rule.waitUntil(60_000) { rule.onAllNodesWithTag(readyTag).fetchSemanticsNodes().isNotEmpty() }
        if (styleTag != null) {
            rule.waitUntil(10_000) { rule.onAllNodesWithTag(styleTag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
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
        ReadingStyleState.update(ApplicationProvider.getApplicationContext(), ReadingStyle.VERTICAL)
    }

    /** مثل [shoot] ولی پیش از عکس، با کلید «بعدی» هانوفر به گام اول درس می‌رود (سبک‌های افزوده روی گام‌ها دیده می‌شوند). */
    private fun shootStep(name: String, style: ReadingStyle, styleTag: String, steps: Int = 1, after: (() -> Unit)? = null) {
        ReadingStyleState.update(ApplicationProvider.getApplicationContext(), style)
        val vm = KonkoorViewModel(null, null)
        val state = uiState()
        val nav = CalmNavigator()
        rule.setContent {
            MyApplicationTheme { CalmTheme { Surface(color = MaterialTheme.colorScheme.background) { Box(Modifier.fillMaxSize()) { LessonReaderScreen(lessonId, vm, state, nav) } } } }
        }
        rule.waitUntil(60_000) { rule.onAllNodesWithTag("lesson_outline_btn").fetchSemanticsNodes().isNotEmpty() }
        repeat(steps) {
            rule.runOnUiThread { com.example.ui.keypad.KeypadKeys.reader?.invoke(com.example.ui.keypad.ReaderKey.NEXT) }
            rule.mainClock.advanceTimeBy(800); rule.waitForIdle()
        }
        rule.waitUntil(20_000) { rule.onAllNodesWithTag(styleTag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        after?.invoke()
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
        ReadingStyleState.update(ApplicationProvider.getApplicationContext(), ReadingStyle.VERTICAL)
    }

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun lesson_focus_light_411() = shootStep("reading_lesson_focus_light_411", ReadingStyle.FOCUS, "reading_focus_card")

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun lesson_qa_light_411() = shootStep("reading_lesson_qa_light_411", ReadingStyle.QA, "reading_qa_card")

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun lesson_keypoints_light_411() = shootStep("reading_lesson_keypoints_light_411", ReadingStyle.KEYPOINTS, "reading_keypoints")

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun lesson_vpager_light_411() = shootStep("reading_lesson_vpager_light_411", ReadingStyle.VPAGER, "reading_vertical_pager")

    @Test @Config(qualifiers = "w840dp-h1200dp-xhdpi")
    fun lesson_book_light_840() = shootStep("reading_lesson_book_light_840", ReadingStyle.BOOK, "reading_book_spread")

    @Test
    fun default_is_vertical() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        ctx.getSharedPreferences("reading_style_prefs_v1", 0).edit().clear().commit()
        ReadingStyleState.update(ctx, ReadingStyle.VERTICAL)
        assertEquals(ReadingStyle.VERTICAL, ReadingStyleState.style)
        ReadingStyleState.update(ctx, ReadingStyle.SWIPE)
        assertEquals("SWIPE", ctx.getSharedPreferences("reading_style_prefs_v1", 0).getString("reading_style", null))
        ReadingStyleState.update(ctx, ReadingStyle.VERTICAL)
        // چهار سبک قبلی + پنج سبک افزوده + پنج سبک صفحهٔ تازه؛ ترتیب و نام سبک‌های قبلی دست‌نخورده
        assertEquals(14, ReadingStyle.entries.size)
        assertEquals(listOf("VERTICAL", "SWIPE", "PAGED", "COMPACT"), ReadingStyle.entries.take(4).map { it.name })
        assertEquals(
            listOf("VERTICAL", "SWIPE", "PAGED", "COMPACT", "FOCUS", "QA", "KEYPOINTS", "VPAGER", "BOOK"),
            ReadingStyle.entries.take(9).map { it.name }
        )
        assertEquals(
            listOf("PAGE_WHITE_BOOK", "PAGE_IDEA_CARD", "PAGE_CONJ_TABLE", "PAGE_DARK_FOCUS", "PAGE_NOTEBOOK"),
            ReadingStyle.entries.drop(9).map { it.name }
        )
        assertTrue(ReadingStyle.entries.drop(9).all { it.isPageStyle })
        assertTrue(ReadingStyle.entries.take(9).none { it.isPageStyle })
        // پیش‌فرض بی‌تنظیم: عمودی
        ctx.getSharedPreferences("reading_style_prefs_v1", 0).edit().clear().commit()
    }

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun lesson_vertical_light_411() = shoot("reading_lesson_vertical_light_411", ReadingStyle.VERTICAL, "lesson_outline_btn", null) { vm, s, nav -> LessonReaderScreen(lessonId, vm, s, nav) }

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun lesson_swipe_light_411() = shoot("reading_lesson_swipe_light_411", ReadingStyle.SWIPE, "lesson_outline_btn", "reading_swipe_pager") { vm, s, nav -> LessonReaderScreen(lessonId, vm, s, nav) }

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun lesson_paged_light_411() = shoot("reading_lesson_paged_light_411", ReadingStyle.PAGED, "lesson_outline_btn", "reading_paged_bar") { vm, s, nav -> LessonReaderScreen(lessonId, vm, s, nav) }

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun lesson_compact_light_411() = shoot("reading_lesson_compact_light_411", ReadingStyle.COMPACT, "lesson_outline_btn", "reading_compact_list") { vm, s, nav -> LessonReaderScreen(lessonId, vm, s, nav) }

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun flashcard_swipe_light_411() = shoot("reading_flashcard_swipe_light_411", ReadingStyle.SWIPE, "flashcard_face", "reading_swipe_pager") { vm, s, nav -> FlashcardScreen("arabic", vm, s, nav) }
}
