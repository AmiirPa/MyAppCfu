package com.example.ui.keypad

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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.calm.CalmBottomBar
import com.example.ui.calm.CalmNavigator
import com.example.ui.calm.CalmSettingsScreen
import com.example.ui.calm.CalmTab
import com.example.ui.calm.CalmTabPage
import com.example.ui.calm.CalmTheme
import com.example.ui.calm.TodaySegment
import com.example.ui.calm.ds.CompactUi
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * «حالت هانوفر» on the Hanofer 5300 screen (240x320 px at mdpi = 240dp wide): the first screen of each of the 4 tabs and
 * Settings, with the mode switched on as the user would. Images: app/build/math-shots/hanofer_*.png (artifact math-shots).
 * Every text node is checked against the screen width (no horizontal overflow outside a horizontally scrolling row);
 * the result is also written to app/build/math-shots/hanofer_text_report.txt.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HanoferModeShotsTest {

    @get:org.junit.Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun shoot(name: String, waitFor: String, body: @Composable (KonkoorViewModel, KonkoorUiState, CalmNavigator) -> Unit) {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.getSharedPreferences("calm_ui_prefs", Context.MODE_PRIVATE).edit().putString("start_level_v7", "FROM_ZERO").commit()
        KeypadModeState.update(ctx, KeypadMode.ON)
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
                    KeypadModeScope { body(vm, state, nav) }
                }
            }
        }
        runCatching {
            rule.waitUntil(60_000) { rule.onAllNodesWithTag(waitFor, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        }
        rule.mainClock.advanceTimeBy(1500)
        rule.waitForIdle()
        assertTrue("compact spacing on", CompactUi.on)
        val bmp = rule.runOnUiThread {
            val root = rule.activity.window.decorView
            Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { root.draw(Canvas(it)) }
        }
        val dir = System.getProperty("user.dir")?.let { File(it, "build/math-shots") }?.also { it.mkdirs() }
        dir?.let { File(it, "hanofer_$name.png").outputStream().use { o -> bmp.compress(Bitmap.CompressFormat.PNG, 100, o) } }

        // ── text check ──
        val root = rule.onRoot(useUnmergedTree = true).fetchSemanticsNode()
        val width = root.boundsInRoot.width
        val overflow = mutableListOf<String>()
        fun inHorizontalScroll(n: SemanticsNode): Boolean {
            var p: SemanticsNode? = n.parent
            while (p != null) {
                if (p.config.getOrNull(SemanticsProperties.HorizontalScrollAxisRange) != null) return true
                p = p.parent
            }
            return false
        }
        fun walk(n: SemanticsNode) {
            val text = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }
            if (!text.isNullOrBlank()) {
                val b = n.boundsInRoot
                if (b.width > 0f && (b.left < -2f || b.right > width + 2f) && !inHorizontalScroll(n)) {
                    overflow += "«$text» ${b.left.toInt()}..${b.right.toInt()} of ${width.toInt()}"
                }
            }
            n.children.forEach { walk(it) }
        }
        walk(root)
        dir?.let {
            File(it, "hanofer_text_report.txt").appendText(
                "== $name (width ${width.toInt()}px)\n" +
                    overflow.joinToString("") { s -> "OVERFLOW $s\n" }
            )
        }
        assertTrue("text outside the 240dp screen in $name:\n" + overflow.joinToString("\n"), overflow.isEmpty())
    }

    @Composable
    private fun TabWithBar(tab: CalmTab, vm: KonkoorViewModel, state: KonkoorUiState, nav: CalmNavigator) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Box(Modifier.weight(1f).fillMaxWidth()) { CalmTabPage(tab, vm, state, nav, null, TodaySegment.MINE) {} }
            CalmBottomBar(selected = tab) {}
        }
    }

    @Test @Config(qualifiers = "w240dp-h320dp-mdpi") fun today_240() = shoot("today_240", "today_next_lesson_card") { vm, s, n -> TabWithBar(CalmTab.TODAY, vm, s, n) }
    @Test @Config(qualifiers = "w240dp-h320dp-night-mdpi") fun today_dark_240() = shoot("today_dark_240", "today_next_lesson_card") { vm, s, n -> TabWithBar(CalmTab.TODAY, vm, s, n) }
    @Test @Config(qualifiers = "w240dp-h320dp-mdpi") fun subjects_240() = shoot("subjects_240", "subjects_quick_links") { vm, s, n -> TabWithBar(CalmTab.SUBJECTS, vm, s, n) }
    @Test @Config(qualifiers = "w240dp-h320dp-mdpi") fun practice_240() = shoot("practice_240", "practice_hero") { vm, s, n -> TabWithBar(CalmTab.PRACTICE, vm, s, n) }
    @Test @Config(qualifiers = "w240dp-h320dp-mdpi") fun me_240() = shoot("me_240", "calm_profile_screen") { vm, s, n -> TabWithBar(CalmTab.ME, vm, s, n) }
    @Test @Config(qualifiers = "w240dp-h320dp-mdpi") fun settings_240() = shoot("settings_240", "settings_keypad_mode") { _, _, n -> CalmSettingsScreen(n) }

    // tall versions: the whole first screen of each tab, to review every card at 240dp
    @Test @Config(qualifiers = "w240dp-h1600dp-mdpi") fun today_full_240() = shoot("today_full_240", "today_next_lesson_card") { vm, s, n -> TabWithBar(CalmTab.TODAY, vm, s, n) }
    @Test @Config(qualifiers = "w240dp-h1600dp-mdpi") fun practice_full_240() = shoot("practice_full_240", "practice_hero") { vm, s, n -> TabWithBar(CalmTab.PRACTICE, vm, s, n) }
    @Test @Config(qualifiers = "w240dp-h1600dp-mdpi") fun me_full_240() = shoot("me_full_240", "calm_profile_screen") { vm, s, n -> TabWithBar(CalmTab.ME, vm, s, n) }
    @Test @Config(qualifiers = "w240dp-h1600dp-mdpi") fun settings_full_240() = shoot("settings_full_240", "settings_keypad_mode") { _, _, n -> CalmSettingsScreen(n) }

    // the lesson reader (an Arabic lesson: one system font + Noto Naskh for marked words), its start and its first step
    @Test @Config(qualifiers = "w240dp-h320dp-mdpi") fun lesson_240() = shoot("lesson_240", "lesson_outline_btn") { vm, s, n ->
        com.example.ui.calm.LessonReaderScreen("ar12-01-lesson1-la-nafy-jins", vm, s, n)
    }
    @Test @Config(qualifiers = "w240dp-h1200dp-mdpi") fun lesson_full_240() = shoot("lesson_full_240", "lesson_outline_btn") { vm, s, n ->
        com.example.ui.calm.LessonReaderScreen("ar12-01-lesson1-la-nafy-jins", vm, s, n)
    }

    /** turning the mode off restores the normal spacing at once, in the same composition (no restart) */
    @Test @Config(qualifiers = "w240dp-h320dp-mdpi")
    fun switchingOffRestoresNormalSpacingWithoutRestart() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        KeypadModeState.update(ctx, KeypadMode.ON)
        var seen = false
        rule.setContent {
            MyApplicationTheme { CalmTheme { KeypadModeScope { seen = LocalKeypadActive.current } } }
        }
        rule.waitForIdle()
        assertTrue(seen && CompactUi.on)
        rule.runOnUiThread { KeypadModeState.update(ctx, KeypadMode.OFF) }
        rule.waitForIdle()
        assertTrue(!seen && !CompactUi.on)
    }
}
