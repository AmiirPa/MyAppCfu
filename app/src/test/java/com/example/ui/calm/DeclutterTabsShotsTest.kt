package com.example.ui.calm

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.test.core.app.ApplicationProvider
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
 * declutter: the first screen of each of the 4 tabs (with the bottom bar), light/dark, 411dp phone and 320dp
 * (Hanofer 5300: 240x320 px ≈ 320x427 dp; «حالت هانوفر» switches itself on there, as in the real app).
 * Images: app/build/math-shots/declutter_*.png (artifact math-shots).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DeclutterTabsShotsTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun shoot(name: String, tab: CalmTab, segment: Int = TodaySegment.MINE, waitFor: String) {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.getSharedPreferences("calm_ui_prefs", Context.MODE_PRIVATE).edit().putString("start_level_v7", "FROM_ZERO").commit()
        val vm = KonkoorViewModel(null, null)
        val state = KonkoorUiState(
            allLessons = FlashcardAndQuizBank.allLessons,
            allFlashcards = FlashcardAndQuizBank.flashcards,
            allQuizQuestions = FlashcardAndQuizBank.quizQuestions
        )
        val nav = CalmNavigator()
        rule.setContent {
            MyApplicationTheme {
                CalmTheme {
                    com.example.ui.keypad.KeypadModeScope {
                        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                            Box(Modifier.weight(1f).fillMaxWidth()) {
                                CalmTabPage(tab, vm, state, nav, null, segment) {}
                            }
                            CalmBottomBar(selected = tab) {}
                        }
                    }
                }
            }
        }
        runCatching {
            rule.waitUntil(60_000) { rule.onAllNodesWithTag(waitFor, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        }
        rule.mainClock.advanceTimeBy(1500)
        rule.waitForIdle()
        val bmp = rule.runOnUiThread {
            val root = rule.activity.window.decorView
            Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { root.draw(Canvas(it)) }
        }
        System.getProperty("user.dir")?.let { File(it, "build/math-shots") }?.let { dir ->
            dir.mkdirs()
            File(dir, "declutter_$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    // ── 411dp phone ──
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi") fun today_light_411() = shoot("today_light_411", CalmTab.TODAY, waitFor = "today_next_lesson_card")
    @Test @Config(qualifiers = "w411dp-h891dp-night-xhdpi") fun today_dark_411() = shoot("today_dark_411", CalmTab.TODAY, waitFor = "today_next_lesson_card")
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi") fun subjects_light_411() = shoot("subjects_light_411", CalmTab.SUBJECTS, waitFor = "subjects_quick_links")
    @Test @Config(qualifiers = "w411dp-h891dp-night-xhdpi") fun subjects_dark_411() = shoot("subjects_dark_411", CalmTab.SUBJECTS, waitFor = "subjects_quick_links")
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi") fun practice_light_411() = shoot("practice_light_411", CalmTab.PRACTICE, waitFor = "practice_hero")
    @Test @Config(qualifiers = "w411dp-h891dp-night-xhdpi") fun practice_dark_411() = shoot("practice_dark_411", CalmTab.PRACTICE, waitFor = "practice_hero")
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi") fun me_light_411() = shoot("me_light_411", CalmTab.ME, waitFor = "calm_profile_screen")
    @Test @Config(qualifiers = "w411dp-h891dp-night-xhdpi") fun me_dark_411() = shoot("me_dark_411", CalmTab.ME, waitFor = "calm_profile_screen")

    // ── 320dp (Hanofer 5300) ──
    @Test @Config(qualifiers = "w320dp-h427dp-mdpi") fun today_light_320() = shoot("today_light_320", CalmTab.TODAY, waitFor = "today_next_lesson_card")
    @Test @Config(qualifiers = "w320dp-h427dp-night-mdpi") fun today_dark_320() = shoot("today_dark_320", CalmTab.TODAY, waitFor = "today_next_lesson_card")
    @Test @Config(qualifiers = "w320dp-h427dp-mdpi") fun subjects_light_320() = shoot("subjects_light_320", CalmTab.SUBJECTS, waitFor = "subjects_quick_links")
    @Test @Config(qualifiers = "w320dp-h427dp-night-mdpi") fun subjects_dark_320() = shoot("subjects_dark_320", CalmTab.SUBJECTS, waitFor = "subjects_quick_links")
    @Test @Config(qualifiers = "w320dp-h427dp-mdpi") fun practice_light_320() = shoot("practice_light_320", CalmTab.PRACTICE, waitFor = "practice_hero")
    @Test @Config(qualifiers = "w320dp-h427dp-night-mdpi") fun practice_dark_320() = shoot("practice_dark_320", CalmTab.PRACTICE, waitFor = "practice_hero")
    @Test @Config(qualifiers = "w320dp-h427dp-mdpi") fun me_light_320() = shoot("me_light_320", CalmTab.ME, waitFor = "calm_profile_screen")
    @Test @Config(qualifiers = "w320dp-h427dp-night-mdpi") fun me_dark_320() = shoot("me_dark_320", CalmTab.ME, waitFor = "calm_profile_screen")

    // ── امروز › «برنامه» (old tab «برنامه‌ی امروز») ──
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi") fun plan_light_411() = shoot("plan_light_411", CalmTab.TODAY, TodaySegment.PLAN, waitFor = "smart_planner_roadmap_screen")
    @Test @Config(qualifiers = "w320dp-h427dp-night-mdpi") fun plan_dark_320() = shoot("plan_dark_320", CalmTab.TODAY, TodaySegment.PLAN, waitFor = "smart_planner_roadmap_screen")

    // ── 320dp, a long first screen: Today scrolled area as a tall image too (to read every card) ──
    @Test @Config(qualifiers = "w320dp-h1400dp-mdpi") fun today_full_320() = shoot("today_full_320", CalmTab.TODAY, waitFor = "today_more_links")
    @Test @Config(qualifiers = "w411dp-h1600dp-xhdpi") fun practice_full_411() = shoot("practice_full_411", CalmTab.PRACTICE, waitFor = "today_memorizables_card")
}
