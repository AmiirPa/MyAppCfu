package com.example.ui.keypad

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.calm.CalmBottomBar
import com.example.ui.calm.CalmNavigator
import com.example.ui.calm.CalmSettingsScreen
import com.example.ui.calm.CalmTab
import com.example.ui.calm.CalmTheme
import com.example.ui.calm.LessonReaderScreen
import com.example.ui.calm.SmartPlannerAndRoadmapScreen
import com.example.ui.calm.TodayScreen
import com.example.ui.calm.ds.CompactUi
import com.example.ui.theme.MyApplicationTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeNoException
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * «حالت گوشی دکمه‌ای (هانوفر ۵۳۰۰)»: خانه، درس، برنامه‌ریز و تنظیمات در ۲۴۰×۳۲۰ (ldpi) و ۳۲۰×۴۸۰ (mdpi)، با حالت روشن.
 * تصویرها در app/build/math-shots/hanofer_*.png (آرتیفکت math-shots در CI). خط‌های «HANOFER_METRIC» در لاگ CI
 * حافظهٔ heap پس از هر صفحه را نشان می‌دهند (Robolectric روی JVM؛ فقط برای مقایسهٔ نسبی، نه عدد واقعی گوشی).
 *
 * سنجش‌های سخت (شکست = CI قرمز): نوار پایین در ۲۴۰dp کامل جا می‌شود؛ رنگ‌های برنامه در حالت هانوفر دقیقاً همان می‌مانند؛
 * تنظیم «حالت گوشی دکمه‌ای (هانوفر)» در تنظیمات هست و «خاموش» را ذخیره می‌کند؛ فاصله‌ها جمع‌وجور می‌شوند.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HanoferModeShotsTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val ctx get() = ApplicationProvider.getApplicationContext<android.content.Context>()
    private val lessonId = "ar12-01-lesson1-la-nafy-jins"

    @Before
    fun on() {
        KeypadModeState.update(ctx, KeypadMode.ON)
    }

    @After
    fun reset() {
        KeypadModeState.update(ctx, KeypadMode.AUTO)
        CompactUi.on = false
    }

    private fun uiState() = KonkoorUiState(
        allLessons = FlashcardAndQuizBank.allLessons,
        allFlashcards = FlashcardAndQuizBank.flashcards,
        allQuizQuestions = FlashcardAndQuizBank.quizQuestions
    )

    @Composable
    private fun Frame(withBar: CalmTab?, content: @Composable () -> Unit) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            MyApplicationTheme {
                CalmTheme {
                    KeypadModeScope {
                        Surface(color = MaterialTheme.colorScheme.background) {
                            Column(Modifier.fillMaxSize()) {
                                Box(Modifier.fillMaxWidth().weight(1f)) { content() }
                                if (withBar != null) CalmBottomBar(selected = withBar) { }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun save(name: String) {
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
        val rt = Runtime.getRuntime()
        System.gc()
        println("HANOFER_METRIC $name heap_used_kb=${(rt.totalMemory() - rt.freeMemory()) / 1024} shot=${bmp.width}x${bmp.height}")
    }

    private fun assertBottomBarFits() {
        val rootW = rule.onRoot().fetchSemanticsNode().size.width
        CalmTab.entries.forEach { t ->
            val n = rule.onNodeWithTag("nav_tab_${t.name.lowercase()}").fetchSemanticsNode()
            val b = n.boundsInRoot
            assertTrue("tab ${t.name} out of screen: $b (root $rootW)", b.left >= -0.5f && b.right <= rootW + 0.5f && b.width > 20f)
        }
    }

    private fun home(name: String) {
        val vm = KonkoorViewModel(null, null)
        val state = uiState()
        val nav = CalmNavigator()
        rule.setContent { Frame(CalmTab.TODAY) { TodayScreen(vm, state, nav) } }
        rule.waitUntil(60_000) { rule.onAllNodesWithTag("calm_today_screen").fetchSemanticsNodes().isNotEmpty() }
        assertTrue("compact spacing should be on in Hanofer mode", CompactUi.on)
        assertBottomBarFits()
        save(name)
    }

    private fun lesson(name: String, steps: Int) {
        val vm = KonkoorViewModel(null, null)
        val state = uiState()
        val nav = CalmNavigator()
        rule.setContent { Frame(null) { LessonReaderScreen(lessonId, vm, state, nav) } }
        rule.waitUntil(60_000) { rule.onAllNodesWithTag("lesson_outline_btn").fetchSemanticsNodes().isNotEmpty() }
        repeat(steps) {
            rule.runOnUiThread { KeypadKeys.reader?.invoke(ReaderKey.NEXT) }
            rule.mainClock.advanceTimeBy(600); rule.waitForIdle()
        }
        save(name)
    }

    private fun planner(name: String) {
        // برنامه‌ریز کنکور (ماژول :planner) پایگاه دادهٔ Room خودش را دارد؛ اگر روی JVM ساخته نشد، فقط این تصویر رد می‌شود.
        try {
            val vm = KonkoorViewModel(null, null)
            val state = uiState()
            val nav = CalmNavigator()
            rule.setContent { Frame(CalmTab.PLAN) { SmartPlannerAndRoadmapScreen(vm, state, nav, initialSection = 0) } }
            rule.mainClock.advanceTimeBy(3000)
            rule.waitForIdle()
        } catch (t: Throwable) {
            assumeNoException("planner could not render under Robolectric", t)
        }
        assertBottomBarFits()
        save(name)
    }

    private fun settings(name: String) {
        val nav = CalmNavigator()
        rule.setContent { Frame(CalmTab.ME) { CalmSettingsScreen(nav) } }
        rule.waitUntil(30_000) { rule.onAllNodesWithTag("calm_settings_screen").fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithTag("calm_settings_screen").performScrollToNode(hasTestTag("settings_keypad_mode"))
        assertTrue(rule.onAllNodesWithText("حالت گوشی دکمه‌ای (هانوفر)").fetchSemanticsNodes().isNotEmpty())
        save(name)
    }

    // ── ۲۴۰×۳۲۰ (هانوفر وقتی mdpi گزارش می‌دهد: باریک‌ترین چیدمان) ──
    @Test @Config(qualifiers = "w240dp-h320dp-ldpi")
    fun home_240x320() = home("hanofer_home_240x320")

    @Test @Config(qualifiers = "w240dp-h900dp-ldpi")
    fun home_240_tall() = home("hanofer_home_240_tall")

    @Test @Config(qualifiers = "w240dp-h320dp-ldpi")
    fun lesson_240x320() = lesson("hanofer_lesson_240x320", steps = 1)

    @Test @Config(qualifiers = "w240dp-h320dp-ldpi")
    fun planner_240x320() = planner("hanofer_planner_240x320")

    @Test @Config(qualifiers = "w240dp-h320dp-ldpi")
    fun settings_240x320() = settings("hanofer_settings_240x320")

    // ── ۳۲۰×۴۸۰ (هانوفر وقتی ldpi گزارش می‌دهد ≈ ۳۲۰dp) ──
    @Test @Config(qualifiers = "w320dp-h480dp-mdpi")
    fun home_320x480() = home("hanofer_home_320x480")

    @Test @Config(qualifiers = "w320dp-h480dp-mdpi")
    fun lesson_320x480() = lesson("hanofer_lesson_320x480", steps = 1)

    @Test @Config(qualifiers = "w320dp-h480dp-mdpi")
    fun planner_320x480() = planner("hanofer_planner_320x480")

    @Test @Config(qualifiers = "w320dp-h480dp-mdpi")
    fun settings_320x480() = settings("hanofer_settings_320x480")

    // ── رنگ‌ها همان می‌مانند (کاربر طراحی تازه نمی‌خواهد) ──
    @Test @Config(qualifiers = "w240dp-h320dp-ldpi")
    fun hanoferMode_keepsAppColorsExactly() {
        var outer: ColorScheme? = null
        var inner: ColorScheme? = null
        var innerActive = false
        rule.setContent {
            MyApplicationTheme {
                CalmTheme {
                    outer = MaterialTheme.colorScheme
                    KeypadModeScope {
                        inner = MaterialTheme.colorScheme
                        innerActive = LocalKeypadActive.current
                    }
                }
            }
        }
        rule.waitForIdle()
        assertTrue(innerActive)
        val o = outer!!
        val i = inner!!
        listOf(
            "primary" to (o.primary to i.primary),
            "onPrimary" to (o.onPrimary to i.onPrimary),
            "primaryContainer" to (o.primaryContainer to i.primaryContainer),
            "secondaryContainer" to (o.secondaryContainer to i.secondaryContainer),
            "tertiary" to (o.tertiary to i.tertiary),
            "background" to (o.background to i.background),
            "surface" to (o.surface to i.surface),
            "onSurface" to (o.onSurface to i.onSurface),
            "onSurfaceVariant" to (o.onSurfaceVariant to i.onSurfaceVariant),
            "outline" to (o.outline to i.outline),
            "outlineVariant" to (o.outlineVariant to i.outlineVariant),
            "surfaceContainerLow" to (o.surfaceContainerLow to i.surfaceContainerLow)
        ).forEach { (name, pair) -> assertEquals("color $name changed in Hanofer mode", pair.first, pair.second) }
    }

    // ── تنظیم: «خاموش» ذخیره و بلافاصله اعمال می‌شود ──
    @Test @Config(qualifiers = "w240dp-h320dp-ldpi")
    fun setting_turnsModeOff() {
        val nav = CalmNavigator()
        rule.setContent { Frame(null) { CalmSettingsScreen(nav) } }
        rule.waitUntil(30_000) { rule.onAllNodesWithTag("calm_settings_screen").fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithTag("calm_settings_screen").performScrollToNode(hasTestTag("keypad_mode_2"))
        rule.onNodeWithTag("keypad_mode_2").performClick()
        rule.waitForIdle()
        assertEquals(KeypadMode.OFF, KeypadModeState.mode)
        val saved = ctx.getSharedPreferences("keypad_mode_prefs_v1", android.content.Context.MODE_PRIVATE).getString("keypad_mode", null)
        assertEquals("OFF", saved)
        assertTrue("compact spacing off after turning the mode off", !CompactUi.on)
    }
}
