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

    @Test
    fun default_is_vertical() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        ctx.getSharedPreferences("reading_style_prefs_v1", 0).edit().clear().commit()
        ReadingStyleState.update(ctx, ReadingStyle.VERTICAL)
        assertEquals(ReadingStyle.VERTICAL, ReadingStyleState.style)
        ReadingStyleState.update(ctx, ReadingStyle.SWIPE)
        assertEquals("SWIPE", ctx.getSharedPreferences("reading_style_prefs_v1", 0).getString("reading_style", null))
        ReadingStyleState.update(ctx, ReadingStyle.VERTICAL)
        assertTrue(ReadingStyle.entries.size == 4)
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
