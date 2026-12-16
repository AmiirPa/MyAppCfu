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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.test.core.app.ApplicationProvider
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.calm.ds.CalmPalette
import com.example.ui.theme.MyApplicationTheme
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * «ظاهر و چیدمان»: هر مدل (آرام، فشرده، کارت بزرگ، فقط متن) روی «امروز» (با نوار پایین) و یک درس، روشن/تیره،
 * گوشی ۴۱۱dp و ۳۲۰dp (هانوفر ۵۳۰۰؛ «حالت هانوفر» خودش روشن می‌شود، مثل برنامهٔ واقعی)؛ به‌علاوهٔ «یک فهرست خانه»،
 * رنگ‌های تازه و خود صفحهٔ انتخاب. تصویرها: app/build/math-shots/layout_*.png (آرتیفکت math-shots).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LayoutModelsShotsTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
    private val lessonId = "ar12-01-lesson1-la-nafy-jins"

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

    private var generation by mutableIntStateOf(0)

    private fun setUp(content: @Composable (KonkoorViewModel, KonkoorUiState, CalmNavigator) -> Unit) {
        ctx.getSharedPreferences("calm_ui_prefs", Context.MODE_PRIVATE).edit().putString("start_level_v7", "FROM_ZERO").commit()
        val vm = KonkoorViewModel(null, null)
        val st = state()
        val nav = CalmNavigator()
        rule.setContent {
            // تعویض رنگ: CalmTheme رنگ را یک بار از پرونده می‌خواند؛ با کلید تازه دوباره ساخته می‌شود
            key(generation) {
                MyApplicationTheme {
                    CalmTheme {
                        com.example.ui.keypad.KeypadModeScope {
                            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content(vm, st, nav) }
                        }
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

    private fun capture(name: String, waitFor: String) {
        waitTag(waitFor)
        rule.mainClock.advanceTimeBy(1500)
        rule.waitForIdle()
        val bmp = rule.runOnUiThread {
            val root = rule.activity.window.decorView
            Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { root.draw(Canvas(it)) }
        }
        System.getProperty("user.dir")?.let { File(it, "build/math-shots") }?.let { dir ->
            dir.mkdirs()
            File(dir, "layout_$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    private fun setLook(look: AppLook) {
        rule.runOnUiThread { AppLookState.updateLook(ctx, look) }
        rule.waitForIdle()
    }

    /** «امروز» مثل برنامه: صفحهٔ تب + نوار پایین (یا قاب «خانه» در «یک فهرست خانه»). */
    @Composable
    private fun TodayApp(vm: KonkoorViewModel, st: KonkoorUiState, nav: CalmNavigator, tab: CalmTab = CalmTab.TODAY) {
        val homeList = AppLookState.navMode == AppNavMode.HOME_LIST
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                CompositionLocalProvider(LocalHomeSections provides (if (homeList) { _: CalmTab -> } else null)) {
                    HomeListFrame(tab, enabled = homeList, onHome = {}) {
                        CalmTabPage(tab, vm, st, nav, null, TodaySegment.MINE) {}
                    }
                }
            }
            if (!homeList) CalmBottomBar(selected = tab) {}
        }
    }

    private fun everyLook(screen: String, suffix: String, waitFor: String) {
        AppLook.entries.forEach { look ->
            setLook(look)
            capture("${look.name.lowercase()}_${screen}_$suffix", waitFor)
        }
    }

    private fun todayEveryLook(suffix: String) {
        setUp { vm, st, nav -> TodayApp(vm, st, nav) }
        everyLook("today", suffix, "today_next_lesson_card")
    }

    private fun lessonEveryLook(suffix: String) {
        setUp { vm, st, nav -> LessonReaderScreen(lessonId, vm, st, nav) }
        everyLook("lesson", suffix, "lesson_outline_btn")
    }

    // ── امروز: هر چهار مدل ──
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi") fun today_light_411() = todayEveryLook("light_411")
    @Test @Config(qualifiers = "w411dp-h891dp-night-xhdpi") fun today_dark_411() = todayEveryLook("dark_411")
    @Test @Config(qualifiers = "w320dp-h427dp-mdpi") fun today_light_320() = todayEveryLook("light_320")
    @Test @Config(qualifiers = "w320dp-h427dp-night-mdpi") fun today_dark_320() = todayEveryLook("dark_320")

    // ── یک درس: هر چهار مدل ──
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi") fun lesson_light_411() = lessonEveryLook("light_411")
    @Test @Config(qualifiers = "w411dp-h891dp-night-xhdpi") fun lesson_dark_411() = lessonEveryLook("dark_411")
    @Test @Config(qualifiers = "w320dp-h427dp-mdpi") fun lesson_light_320() = lessonEveryLook("light_320")
    @Test @Config(qualifiers = "w320dp-h427dp-night-mdpi") fun lesson_dark_320() = lessonEveryLook("dark_320")

    // ── «یک فهرست خانه»: امروز با فهرست بخش‌ها، و یک بخش با دکمهٔ «خانه» ──
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun homeList_light_411() {
        AppLookState.updateNavMode(ctx, AppNavMode.HOME_LIST)
        setUp { vm, st, nav -> TodayApp(vm, st, nav) }
        capture("homelist_today_light_411", "home_sections")
    }

    @Test @Config(qualifiers = "w320dp-h427dp-night-mdpi")
    fun homeList_dark_320() {
        AppLookState.updateNavMode(ctx, AppNavMode.HOME_LIST)
        setUp { vm, st, nav -> TodayApp(vm, st, nav) }
        capture("homelist_today_dark_320", "home_sections")
    }

    @Test @Config(qualifiers = "w320dp-h427dp-mdpi")
    fun homeList_subjects_light_320() {
        AppLookState.updateNavMode(ctx, AppNavMode.HOME_LIST)
        setUp { vm, st, nav -> TodayApp(vm, st, nav, CalmTab.SUBJECTS) }
        capture("homelist_subjects_light_320", "home_back_subjects")
    }

    // ── رنگ‌های تازه روی «امروز» (روشن، ۴۱۱dp و ۳۲۰dp) ──
    private fun palettes(suffix: String) {
        setUp { vm, st, nav -> TodayApp(vm, st, nav) }
        listOf(CalmPalette.CREAM, CalmPalette.WHITE, CalmPalette.MINT, CalmPalette.SKY).forEach { p ->
            ctx.getSharedPreferences("calm_ui_prefs", Context.MODE_PRIVATE).edit().putString("calm_palette_v7", p.name).commit()
            rule.runOnUiThread { generation++ }
            rule.waitForIdle()
            capture("palette_${p.name.lowercase()}_today_$suffix", "today_next_lesson_card")
        }
        ctx.getSharedPreferences("calm_ui_prefs", Context.MODE_PRIVATE).edit().remove("calm_palette_v7").commit()
    }

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi") fun palettes_light_411() = palettes("light_411")
    @Test @Config(qualifiers = "w320dp-h427dp-mdpi") fun palettes_light_320() = palettes("light_320")

    // ── خود انتخاب‌گر در من › تنظیمات (بلند، تا همهٔ گزینه‌ها دیده شوند) ──
    @Test @Config(qualifiers = "w411dp-h2400dp-xhdpi")
    fun chooser_light_411() {
        setUp { _, _, nav -> CalmSettingsScreen(nav) }
        capture("chooser_calm_light_411", "look_preview")
        setLook(AppLook.LARGE)
        capture("chooser_large_light_411", "look_preview")
    }

    @Test @Config(qualifiers = "w320dp-h2000dp-night-mdpi")
    fun chooser_dark_320() {
        setUp { _, _, nav -> CalmSettingsScreen(nav) }
        capture("chooser_calm_dark_320", "look_preview")
        setLook(AppLook.TEXT_ONLY)
        capture("chooser_textonly_dark_320", "look_preview")
    }
}
