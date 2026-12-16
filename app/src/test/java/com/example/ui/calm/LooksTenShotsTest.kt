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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.theme.MyApplicationTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * looks-10: ده ظاهر مطالعه‌محور روی گام ۱ «مفهوم تابع» (ریاضی و آمار ۱ دهم) و «امروز»؛ ۴۱۱dp روشن، کل گام، و ۳۲۰dp.
 * تصویرها: app/build/math-shots/lt_<look>_<screen>_<suffix>.png (آرتیفکت math-shots).
 * هر ظاهر کار خودش را واقعاً انجام می‌دهد (تمرکز روشن، ستون باریک، «دیدن پاسخ» برجسته).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LooksTenShotsTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
    private val looks = listOf(
        AppLook.PRINT, AppLook.SEPIA, AppLook.NIGHT_DIM, AppLook.LARGE_READ, AppLook.NARROW,
        AppLook.FOCUS, AppLook.REVIEW, AppLook.QUIZ, AppLook.PLAIN, AppLook.HIGH_CONTRAST
    )
    private val found = "found1406-math-01-add-subtract"
    private val math10 = "math1-f2-d1-mafhoom-tabe"

    @After
    fun reset() {
        AppLookState.updateLook(ctx, AppLook.CALM)
        AppLookState.updateNavMode(ctx, AppNavMode.TABS)
    }

    private fun state() = KonkoorUiState(
        allLessons = FlashcardAndQuizBank.allLessons,
        allFlashcards = FlashcardAndQuizBank.flashcards,
        allQuizQuestions = FlashcardAndQuizBank.quizQuestions
    )

    private fun setUp(content: @Composable (KonkoorViewModel, KonkoorUiState, CalmNavigator) -> Unit) {
        ctx.getSharedPreferences("calm_ui_prefs", Context.MODE_PRIVATE).edit().putString("start_level_v7", "FROM_ZERO").commit()
        val vm = KonkoorViewModel(null, null)
        val st = state()
        val nav = CalmNavigator()
        rule.setContent {
            MyApplicationTheme {
                CalmTheme {
                    com.example.ui.keypad.KeypadModeScope {
                        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content(vm, st, nav) }
                    }
                }
            }
        }
    }

    private fun waitTag(tag: String) {
        runCatching {
            rule.waitUntil(60_000) { rule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        }
    }

    private fun hasTag(tag: String) = rule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun capture(name: String) {
        rule.mainClock.advanceTimeBy(1500)
        rule.waitForIdle()
        val bmp = rule.runOnUiThread {
            val root = rule.activity.window.decorView
            Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { root.draw(Canvas(it)) }
        }
        System.getProperty("user.dir")?.let { File(it, "build/math-shots") }?.let { dir ->
            dir.mkdirs()
            File(dir, "lt_$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    private fun setLook(look: AppLook) {
        rule.runOnUiThread { AppLookState.updateLook(ctx, look) }
        rule.waitForIdle()
    }

    @Composable
    private fun TabApp(vm: KonkoorViewModel, st: KonkoorUiState, nav: CalmNavigator, tab: CalmTab) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                CalmTabPage(tab, vm, st, nav, null, TodaySegment.MINE) {}
            }
            CalmBottomBar(selected = tab) {}
        }
    }

    /** درس را باز می‌کند، یک بار «متوجه شدم» (= گام ۱)، بعد همان صفحه را با هر ظاهر می‌گیرد. */
    private fun lessonStep1(lessonId: String, screen: String, suffix: String, ls: List<AppLook> = looks) {
        setUp { vm, st, nav -> LessonReaderScreen(lessonId, vm, st, nav) }
        val next = { rule.onAllNodesWithText("متوجه شدم", substring = false, useUnmergedTree = true) }
        rule.waitUntil(60_000) { next().fetchSemanticsNodes().isNotEmpty() }
        rule.mainClock.advanceTimeBy(1500)
        next()[0].performClick()
        rule.mainClock.advanceTimeBy(800)
        rule.waitForIdle()
        ls.forEach { look ->
            setLook(look)
            if (look.skin != null) {
                waitTag("skin_step_header")
                assertTrue("$look draws its own step header", hasTag("skin_step_header"))
                assertTrue("$look keeps the step track", hasTag("lesson_step_track"))
                if (look == AppLook.FOCUS) assertTrue("focus look turns focus on", hasTag("focus_section_on"))
                if (look == AppLook.NARROW) assertTrue("narrow look draws the column", hasTag("skin_narrow_column"))
            }
            capture("${look.name.lowercase()}_${screen}_$suffix")
        }
    }

    private fun tab(tab: CalmTab, waitFor: String, screen: String, suffix: String) {
        setUp { vm, st, nav -> TabApp(vm, st, nav, tab) }
        looks.forEach { look ->
            setLook(look)
            waitTag(waitFor)
            capture("${look.name.lowercase()}_${screen}_$suffix")
        }
    }

    // ── ۴۱۱dp روشن ──
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi") fun math10_light_411() = lessonStep1(math10, "math10_step1", "light_411")
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi") fun today_light_411() = tab(CalmTab.TODAY, "today_next_lesson_card", "today", "light_411")

    // ── کل گام (بلند): راه حل، تمرینی با «دیدن پاسخ»، «بیشتر» ──
    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi") fun math10_full_411() = lessonStep1(math10, "math10_step1", "full_411")

    // ── یک تیره ──
    @Test @Config(qualifiers = "w411dp-h891dp-night-xhdpi") fun math10_dark_411() = lessonStep1(math10, "math10_step1", "dark_411")

    // ── هانوفر ۳۲۰dp ──
    @Test @Config(qualifiers = "w320dp-h427dp-mdpi") fun math10_light_320() = lessonStep1(math10, "math10_step1", "light_320")
    @Test @Config(qualifiers = "w320dp-h427dp-mdpi") fun today_light_320() = tab(CalmTab.TODAY, "today_next_lesson_card", "today", "light_320")
}
