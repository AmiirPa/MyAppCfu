package com.example.ui.calm

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.theme.MyApplicationTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * «تمرکز» حالت است نه سبک: با هر سبک (قبلی و صفحهٔ تازه) و روی هر نوع بخش (مقدمه، گام) روشن/خاموش کردنش
 * صفحه را واقعاً عوض می‌کند (تکه‌های غیرفعال کم‌رنگ + نوار تمرکز)، و با خاموش کردن به همان صفحهٔ قبل برمی‌گردد.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FocusModeTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()

    @Before fun reset() { ReadingModeState.resetForTest(ctx); ReadingStyleState.update(ctx, ReadingStyle.VERTICAL) }
    @After fun cleanup() { ReadingModeState.resetForTest(ctx); ReadingStyleState.update(ctx, ReadingStyle.VERTICAL) }

    private fun open(style: ReadingStyle, lessonId: String, nexts: Int) {
        ReadingStyleState.update(ctx, style)
        val vm = KonkoorViewModel(null, null)
        val state = KonkoorUiState(
            allLessons = FlashcardAndQuizBank.allLessons,
            allFlashcards = FlashcardAndQuizBank.flashcards,
            allQuizQuestions = FlashcardAndQuizBank.quizQuestions
        )
        val nav = CalmNavigator()
        rule.setContent {
            MyApplicationTheme { CalmTheme { Surface(color = MaterialTheme.colorScheme.background) { Box(Modifier.fillMaxSize()) { LessonReaderScreen(lessonId, vm, state, nav) } } } }
        }
        // v71+: the default VERTICAL reader is the Moalem28 lesson list, which has no outline row (its «بخش‌ها» chip is in the header)
        rule.waitUntil(60_000) {
            rule.onAllNodesWithTag("lesson_outline_btn").fetchSemanticsNodes().isNotEmpty() ||
                rule.onAllNodesWithTag("m28_chip_outline", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        repeat(nexts) {
            rule.runOnUiThread { com.example.ui.keypad.KeypadKeys.reader?.invoke(com.example.ui.keypad.ReaderKey.NEXT) }
            rule.mainClock.advanceTimeBy(800); rule.waitForIdle()
        }
        rule.mainClock.advanceTimeBy(1200); rule.waitForIdle()
    }

    private fun capture(): IntArray = rule.runOnUiThread {
        val root = rule.activity.window.decorView
        val b = Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888)
        root.draw(Canvas(b))
        IntArray(b.width * b.height).also { b.getPixels(it, 0, b.width, 0, 0, b.width, b.height) }
    }

    private fun diff(a: IntArray, b: IntArray): Int {
        if (a.size != b.size) return Int.MAX_VALUE
        var n = 0
        for (i in a.indices) if (a[i] != b[i]) n++
        return n
    }

    /** فقط ناحیهٔ متن (زیر سربرگ و بالای نوارهای پایین): کم‌رنگی تکه‌ها، نه خود نوار تمرکز. */
    private fun diffContent(a: IntArray, b: IntArray): Int {
        if (a.size != b.size) return Int.MAX_VALUE
        val w = rule.activity.window.decorView.width
        val h = a.size / w
        var n = 0
        for (y in (h * 18 / 100) until (h * 70 / 100)) for (x in 0 until w) { val i = y * w + x; if (a[i] != b[i]) n++ }
        return n
    }

    private fun setFocus(on: Boolean) {
        rule.runOnUiThread { ReadingModeState.updateFocus(ctx, on) }
        rule.mainClock.advanceTimeBy(1200); rule.waitForIdle()
    }

    private fun check(style: ReadingStyle, lessonId: String, nexts: Int, minShare: Int = 200) {
        open(style, lessonId, nexts)
        assertEquals("focus bar must be hidden when focus is off ($style)", 0, rule.onAllNodesWithTag("focus_bar").fetchSemanticsNodes().size)
        val off = capture()
        setFocus(true)
        rule.waitUntil(10_000) { rule.onAllNodesWithTag("focus_section_on", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        rule.waitUntil(10_000) { rule.onAllNodesWithTag("focus_bar").fetchSemanticsNodes().isNotEmpty() }
        var on = capture()
        var changed = diffContent(off, on)
        if (changed <= on.size / minShare) {
            // تکهٔ اول بزرگ است (مثل سرصفحهٔ درس در مقدمه): یک تکه جلو، تا تکهٔ اول هم کم‌رنگ شود
            rule.onNodeWithTag("focus_next_unit").performClick()
            rule.mainClock.advanceTimeBy(1200); rule.waitForIdle()
            on = capture()
            changed = diffContent(off, on)
        }
        // ناحیهٔ متن (نه نوار): تکه‌های غیرفعال کم‌رنگ شده‌اند
        assertTrue("focus on must dim text for $style (changed=$changed)", changed > on.size / minShare)
        // «تکهٔ بعدی» تکهٔ پررنگ را جابه‌جا می‌کند
        val before = capture()
        rule.onNodeWithTag("focus_next_unit").performClick()
        rule.mainClock.advanceTimeBy(1200); rule.waitForIdle()
        assertTrue("next unit must change the page for $style", diff(before, capture()) > 0)
        setFocus(false)
        assertEquals("focus bar must disappear when focus is turned off ($style)", 0, rule.onAllNodesWithTag("focus_bar").fetchSemanticsNodes().size)
    }

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun focus_vertical_step() = check(ReadingStyle.VERTICAL, MOZARE, 3)

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun focus_vertical_intro() = check(ReadingStyle.VERTICAL, MOZARE, 0, minShare = 1000)

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun focus_white_book_step() = check(ReadingStyle.PAGE_WHITE_BOOK, MOZARE, 3)

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun focus_idea_card_step() = check(ReadingStyle.PAGE_IDEA_CARD, MOZARE, 3)

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun focus_conj_table_step() = check(ReadingStyle.PAGE_CONJ_TABLE, MOZARE, 3)

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun focus_notebook_soc_step() = check(ReadingStyle.PAGE_NOTEBOOK, SOC, 2)

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun focus_swipe_step() = check(ReadingStyle.SWIPE, SOC, 2)

    /** «تمرکز تیره» همیشه با تمرکز است (بی‌نیاز به کلید حالت) و «ادامه» تکهٔ بعد را نشان می‌دهد. */
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun dark_focus_style_always_focuses() {
        // writing-declutter: مقدمه یک تکهٔ پیدا بیشتر دارد («نکتهٔ این درس»)؛ یک «بعدی» بیشتر تا همان گام قبلی
        open(ReadingStyle.PAGE_DARK_FOCUS, MOZARE, if (com.example.data.curriculum.LessonDeclutter1406.enabled) 4 else 3)
        rule.waitUntil(10_000) { rule.onAllNodesWithTag("focus_section_on", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        rule.waitUntil(10_000) { rule.onAllNodesWithTag("dark_focus_continue").fetchSemanticsNodes().isNotEmpty() }
        val a = capture()
        rule.onNodeWithTag("dark_focus_continue").performClick()
        rule.mainClock.advanceTimeBy(1200); rule.waitForIdle()
        assertTrue(diff(a, capture()) > 0)
    }

    @Test
    fun reading_modes_default_and_persist() {
        val prefs = ctx.getSharedPreferences("reading_mode_prefs_v1", 0)
        assertEquals(ReadingFlow.SCROLL, ReadingModeState.flow)
        assertEquals(false, ReadingModeState.focus)
        assertEquals(ReadingPaper.AUTO, ReadingModeState.paper)
        ReadingModeState.updateFlow(ctx, ReadingFlow.PAGED)
        ReadingModeState.updateFocus(ctx, true)
        ReadingModeState.updatePaper(ctx, ReadingPaper.CREAM)
        ReadingModeState.updateLineSpacing(ctx, 9f)
        assertEquals("PAGED", prefs.getString("flow", null))
        assertEquals(true, prefs.getBoolean("focus", false))
        assertEquals("CREAM", prefs.getString("paper", null))
        assertEquals(ReadingModeState.MAX_SPACING, ReadingModeState.lineSpacing, 0.001f)
        // تمرکز مستقل از سبک: عوض کردن سبک آن را خاموش نمی‌کند
        ReadingStyleState.update(ctx, ReadingStyle.PAGE_NOTEBOOK)
        assertEquals(true, ReadingModeState.focus)
        ReadingStyleState.update(ctx, ReadingStyle.SWIPE)
        assertEquals(true, ReadingModeState.focus)
    }

    companion object {
        const val MOZARE = "arabic0-00-paye-08-mozare"
        const val SOC = "soc_00_elementary_to_9th_zero"
    }
}
