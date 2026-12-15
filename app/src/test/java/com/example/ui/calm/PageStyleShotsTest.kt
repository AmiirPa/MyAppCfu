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
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** ضریب «اندازهٔ متن درس» برای یک عکس (پس از عکس به ۱ برمی‌گردد). */
object LocalPrefsHook { var scale: Float? = null }

/**
 * پنج سبک صفحهٔ تازه × روشن/تیره × ۴۱۱/۳۲۰ روی «پایه از صفر ۸ — مضارع» گام ۳ و یک درس غیرعربی (جامعه‌شناسی پایه، گام ۲)
 * + «حالت خواندن» (تمرکز، صفحه‌به‌صفحه، خط‌کش، کاغذ کرم/تیره/روشن، فاصلهٔ سطر و اندازهٔ متن) + برگهٔ سبک.
 * تصویرها: app/build/math-shots/pagestyle_*.png و readmode_*.png (آرتیفکت math-shots).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PageStyleShotsTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()

    @Before fun reset() { ReadingModeState.resetForTest(ctx); ReadingStyleState.update(ctx, ReadingStyle.VERTICAL) }
    @After fun cleanup() { ReadingModeState.resetForTest(ctx); ReadingStyleState.update(ctx, ReadingStyle.VERTICAL); LocalPrefsHook.scale = null }

    private fun uiState() = KonkoorUiState(
        allLessons = FlashcardAndQuizBank.allLessons,
        allFlashcards = FlashcardAndQuizBank.flashcards,
        allQuizQuestions = FlashcardAndQuizBank.quizQuestions
    )

    private fun shot(name: String, style: ReadingStyle, lessonId: String, nexts: Int, modes: (Context) -> Unit = {}) {
        if (name.contains("big_text")) LocalPrefsHook.scale = 1.3f
        // ناوبری با سبک عمودی (کلید «بعدی» در سبک‌های تمرکزی اول تکه را جلو می‌برد)، بعد سبک موردنظر
        ReadingStyleState.update(ctx, ReadingStyle.VERTICAL)
        val vm = KonkoorViewModel(null, null)
        val state = uiState()
        val nav = CalmNavigator()
        rule.setContent {
            MyApplicationTheme {
                CalmTheme {
                    val calm = LocalCalmPrefs.current
                    LocalPrefsHook.scale?.let { s -> androidx.compose.runtime.LaunchedEffect(s) { calm.updateReadingScale(s) } }
                    Surface(color = MaterialTheme.colorScheme.background) { Box(Modifier.fillMaxSize()) { LessonReaderScreen(lessonId, vm, state, nav) } }
                }
            }
        }
        rule.waitUntil(60_000) { rule.onAllNodesWithTag("lesson_outline_btn").fetchSemanticsNodes().isNotEmpty() }
        repeat(nexts) {
            rule.runOnUiThread { com.example.ui.keypad.KeypadKeys.reader?.invoke(com.example.ui.keypad.ReaderKey.NEXT) }
            rule.mainClock.advanceTimeBy(800); rule.waitForIdle()
        }
        rule.runOnUiThread { ReadingStyleState.update(ctx, style) }
        rule.mainClock.advanceTimeBy(800); rule.waitForIdle()
        rule.runOnUiThread { modes(ctx) }
        rule.mainClock.advanceTimeBy(1500)
        rule.waitForIdle()
        save(name)
        if (LocalPrefsHook.scale != null) rule.runOnUiThread { com.example.ui.calm.CalmPrefs(ctx).updateReadingScale(1f) }
    }

    private fun save(name: String) {
        val bmp = rule.runOnUiThread {
            val root = rule.activity.window.decorView
            Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { root.draw(Canvas(it)) }
        }
        System.getProperty("user.dir")?.let { File(it, "build/math-shots") }?.let { dir ->
            dir.mkdirs()
            File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    /** برگهٔ سبک (محتوای همان برگه، در پنجرهٔ اصلی تا در عکس بیاید) با پیش‌نمایش واقعی گام ۳ مضارع. */
    private fun sheet(name: String, current: ReadingStyle) {
        val lesson = FlashcardAndQuizBank.lessonsById.getValue(MOZARE)
        val st = lesson.steps.filter { it.title.isNotBlank() || it.simpleExplanation.isNotBlank() }[2]
        val src = com.example.ui.calm.pagestyles.StylePreviewSource(
            com.example.ui.calm.pagestyles.StepModel.parse(st.title, splitDetailedPart(st.simpleExplanation).first), 2, 5
        )
        rule.setContent {
            MyApplicationTheme {
                CalmTheme {
                    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                        Box(Modifier.fillMaxSize()) {
                            com.example.ui.calm.pagestyles.ReadingStyleChooserContent(current, {}, {}, src, true, {})
                        }
                    }
                }
            }
        }
        rule.waitUntil(20_000) { rule.onAllNodesWithTag("reading_style_tile_page_notebook").fetchSemanticsNodes().isNotEmpty() }
        rule.mainClock.advanceTimeBy(2000); rule.waitForIdle()
        save(name)
    }

    @Test @Config(qualifiers = "w411dp-h1400dp-xhdpi")
    fun chooser_sheet_light_411() = sheet("readmode_chooser_sheet_light_411", ReadingStyle.PAGE_CONJ_TABLE)

    @Test @Config(qualifiers = "w320dp-h1200dp-night-xhdpi")
    fun chooser_sheet_dark_320() = sheet("readmode_chooser_sheet_dark_320", ReadingStyle.VERTICAL)

    /** باز شدن برگهٔ واقعی از سربرگ درس. */
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun chooser_opens_from_reader() {
        shot("readmode_reader_before_sheet", ReadingStyle.PAGE_WHITE_BOOK, MOZARE, 3)
        rule.onNodeWithTag("reading_style_switch").performClick()
        rule.waitUntil(20_000) { rule.onAllNodesWithTag("reading_style_tile_page_idea_card").fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithTag("reading_style_tile_page_idea_card").performClick()
        rule.mainClock.advanceTimeBy(1500); rule.waitForIdle()
        org.junit.Assert.assertEquals(ReadingStyle.PAGE_IDEA_CARD, ReadingStyleState.style)
        save("readmode_reader_after_pick_idea")
    }

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun white_mozare_light_411() = shot("pagestyle_white_mozare_light_411", ReadingStyle.PAGE_WHITE_BOOK, MOZARE, 3)
    @Test @Config(qualifiers = "w411dp-h891dp-night-xhdpi")
    fun white_mozare_dark_411() = shot("pagestyle_white_mozare_dark_411", ReadingStyle.PAGE_WHITE_BOOK, MOZARE, 3)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun white_mozare_light_320() = shot("pagestyle_white_mozare_light_320", ReadingStyle.PAGE_WHITE_BOOK, MOZARE, 3)
    @Test @Config(qualifiers = "w320dp-h640dp-night-xhdpi")
    fun white_mozare_dark_320() = shot("pagestyle_white_mozare_dark_320", ReadingStyle.PAGE_WHITE_BOOK, MOZARE, 3)
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun white_soc_light_411() = shot("pagestyle_white_soc_light_411", ReadingStyle.PAGE_WHITE_BOOK, SOC, 2)
    @Test @Config(qualifiers = "w411dp-h891dp-night-xhdpi")
    fun white_soc_dark_411() = shot("pagestyle_white_soc_dark_411", ReadingStyle.PAGE_WHITE_BOOK, SOC, 2)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun white_soc_light_320() = shot("pagestyle_white_soc_light_320", ReadingStyle.PAGE_WHITE_BOOK, SOC, 2)
    @Test @Config(qualifiers = "w320dp-h640dp-night-xhdpi")
    fun white_soc_dark_320() = shot("pagestyle_white_soc_dark_320", ReadingStyle.PAGE_WHITE_BOOK, SOC, 2)
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun idea_mozare_light_411() = shot("pagestyle_idea_mozare_light_411", ReadingStyle.PAGE_IDEA_CARD, MOZARE, 3)
    @Test @Config(qualifiers = "w411dp-h891dp-night-xhdpi")
    fun idea_mozare_dark_411() = shot("pagestyle_idea_mozare_dark_411", ReadingStyle.PAGE_IDEA_CARD, MOZARE, 3)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun idea_mozare_light_320() = shot("pagestyle_idea_mozare_light_320", ReadingStyle.PAGE_IDEA_CARD, MOZARE, 3)
    @Test @Config(qualifiers = "w320dp-h640dp-night-xhdpi")
    fun idea_mozare_dark_320() = shot("pagestyle_idea_mozare_dark_320", ReadingStyle.PAGE_IDEA_CARD, MOZARE, 3)
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun idea_soc_light_411() = shot("pagestyle_idea_soc_light_411", ReadingStyle.PAGE_IDEA_CARD, SOC, 2)
    @Test @Config(qualifiers = "w411dp-h891dp-night-xhdpi")
    fun idea_soc_dark_411() = shot("pagestyle_idea_soc_dark_411", ReadingStyle.PAGE_IDEA_CARD, SOC, 2)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun idea_soc_light_320() = shot("pagestyle_idea_soc_light_320", ReadingStyle.PAGE_IDEA_CARD, SOC, 2)
    @Test @Config(qualifiers = "w320dp-h640dp-night-xhdpi")
    fun idea_soc_dark_320() = shot("pagestyle_idea_soc_dark_320", ReadingStyle.PAGE_IDEA_CARD, SOC, 2)
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun conj_mozare_light_411() = shot("pagestyle_conj_mozare_light_411", ReadingStyle.PAGE_CONJ_TABLE, MOZARE, 3)
    @Test @Config(qualifiers = "w411dp-h891dp-night-xhdpi")
    fun conj_mozare_dark_411() = shot("pagestyle_conj_mozare_dark_411", ReadingStyle.PAGE_CONJ_TABLE, MOZARE, 3)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun conj_mozare_light_320() = shot("pagestyle_conj_mozare_light_320", ReadingStyle.PAGE_CONJ_TABLE, MOZARE, 3)
    @Test @Config(qualifiers = "w320dp-h640dp-night-xhdpi")
    fun conj_mozare_dark_320() = shot("pagestyle_conj_mozare_dark_320", ReadingStyle.PAGE_CONJ_TABLE, MOZARE, 3)
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun conj_soc_light_411() = shot("pagestyle_conj_soc_light_411", ReadingStyle.PAGE_CONJ_TABLE, SOC, 2)
    @Test @Config(qualifiers = "w411dp-h891dp-night-xhdpi")
    fun conj_soc_dark_411() = shot("pagestyle_conj_soc_dark_411", ReadingStyle.PAGE_CONJ_TABLE, SOC, 2)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun conj_soc_light_320() = shot("pagestyle_conj_soc_light_320", ReadingStyle.PAGE_CONJ_TABLE, SOC, 2)
    @Test @Config(qualifiers = "w320dp-h640dp-night-xhdpi")
    fun conj_soc_dark_320() = shot("pagestyle_conj_soc_dark_320", ReadingStyle.PAGE_CONJ_TABLE, SOC, 2)
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun darkfocus_mozare_light_411() = shot("pagestyle_darkfocus_mozare_light_411", ReadingStyle.PAGE_DARK_FOCUS, MOZARE, 3)
    @Test @Config(qualifiers = "w411dp-h891dp-night-xhdpi")
    fun darkfocus_mozare_dark_411() = shot("pagestyle_darkfocus_mozare_dark_411", ReadingStyle.PAGE_DARK_FOCUS, MOZARE, 3)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun darkfocus_mozare_light_320() = shot("pagestyle_darkfocus_mozare_light_320", ReadingStyle.PAGE_DARK_FOCUS, MOZARE, 3)
    @Test @Config(qualifiers = "w320dp-h640dp-night-xhdpi")
    fun darkfocus_mozare_dark_320() = shot("pagestyle_darkfocus_mozare_dark_320", ReadingStyle.PAGE_DARK_FOCUS, MOZARE, 3)
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun darkfocus_soc_light_411() = shot("pagestyle_darkfocus_soc_light_411", ReadingStyle.PAGE_DARK_FOCUS, SOC, 2)
    @Test @Config(qualifiers = "w411dp-h891dp-night-xhdpi")
    fun darkfocus_soc_dark_411() = shot("pagestyle_darkfocus_soc_dark_411", ReadingStyle.PAGE_DARK_FOCUS, SOC, 2)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun darkfocus_soc_light_320() = shot("pagestyle_darkfocus_soc_light_320", ReadingStyle.PAGE_DARK_FOCUS, SOC, 2)
    @Test @Config(qualifiers = "w320dp-h640dp-night-xhdpi")
    fun darkfocus_soc_dark_320() = shot("pagestyle_darkfocus_soc_dark_320", ReadingStyle.PAGE_DARK_FOCUS, SOC, 2)
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun notebook_mozare_light_411() = shot("pagestyle_notebook_mozare_light_411", ReadingStyle.PAGE_NOTEBOOK, MOZARE, 3)
    @Test @Config(qualifiers = "w411dp-h891dp-night-xhdpi")
    fun notebook_mozare_dark_411() = shot("pagestyle_notebook_mozare_dark_411", ReadingStyle.PAGE_NOTEBOOK, MOZARE, 3)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun notebook_mozare_light_320() = shot("pagestyle_notebook_mozare_light_320", ReadingStyle.PAGE_NOTEBOOK, MOZARE, 3)
    @Test @Config(qualifiers = "w320dp-h640dp-night-xhdpi")
    fun notebook_mozare_dark_320() = shot("pagestyle_notebook_mozare_dark_320", ReadingStyle.PAGE_NOTEBOOK, MOZARE, 3)
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun notebook_soc_light_411() = shot("pagestyle_notebook_soc_light_411", ReadingStyle.PAGE_NOTEBOOK, SOC, 2)
    @Test @Config(qualifiers = "w411dp-h891dp-night-xhdpi")
    fun notebook_soc_dark_411() = shot("pagestyle_notebook_soc_dark_411", ReadingStyle.PAGE_NOTEBOOK, SOC, 2)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun notebook_soc_light_320() = shot("pagestyle_notebook_soc_light_320", ReadingStyle.PAGE_NOTEBOOK, SOC, 2)
    @Test @Config(qualifiers = "w320dp-h640dp-night-xhdpi")
    fun notebook_soc_dark_320() = shot("pagestyle_notebook_soc_dark_320", ReadingStyle.PAGE_NOTEBOOK, SOC, 2)

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun mode_focus_vertical_mozare_light_411() = shot("readmode_focus_vertical_mozare_light_411", ReadingStyle.VERTICAL, MOZARE, 3) { ctx -> ReadingModeState.updateFocus(ctx, true) }
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun mode_focus_white_mozare_light_411() = shot("readmode_focus_white_mozare_light_411", ReadingStyle.PAGE_WHITE_BOOK, MOZARE, 3) { ctx -> ReadingModeState.updateFocus(ctx, true) }
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun mode_focus_idea_mozare_light_411() = shot("readmode_focus_idea_mozare_light_411", ReadingStyle.PAGE_IDEA_CARD, MOZARE, 3) { ctx -> ReadingModeState.updateFocus(ctx, true) }
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun mode_focus_conj_mozare_light_411() = shot("readmode_focus_conj_mozare_light_411", ReadingStyle.PAGE_CONJ_TABLE, MOZARE, 3) { ctx -> ReadingModeState.updateFocus(ctx, true) }
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun mode_focus_notebook_mozare_light_411() = shot("readmode_focus_notebook_mozare_light_411", ReadingStyle.PAGE_NOTEBOOK, MOZARE, 3) { ctx -> ReadingModeState.updateFocus(ctx, true) }
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun mode_focus_swipe_mozare_light_411() = shot("readmode_focus_swipe_mozare_light_411", ReadingStyle.SWIPE, MOZARE, 3) { ctx -> ReadingModeState.updateFocus(ctx, true) }
    @Test @Config(qualifiers = "w320dp-h640dp-night-xhdpi")
    fun mode_focus_vertical_soc_dark_320() = shot("readmode_focus_vertical_soc_dark_320", ReadingStyle.VERTICAL, SOC, 2) { ctx -> ReadingModeState.updateFocus(ctx, true) }
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun mode_focus_white_intro_light_411() = shot("readmode_focus_white_intro_light_411", ReadingStyle.PAGE_WHITE_BOOK, MOZARE, 0) { ctx -> ReadingModeState.updateFocus(ctx, true) }
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun mode_paged_vertical_mozare_light_411() = shot("readmode_paged_vertical_mozare_light_411", ReadingStyle.VERTICAL, MOZARE, 3) { ctx -> ReadingModeState.updateFlow(ctx, ReadingFlow.PAGED) }
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun mode_paged_notebook_mozare_light_320() = shot("readmode_paged_notebook_mozare_light_320", ReadingStyle.PAGE_NOTEBOOK, MOZARE, 3) { ctx -> ReadingModeState.updateFlow(ctx, ReadingFlow.PAGED) }
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun mode_ruler_vertical_soc_light_411() = shot("readmode_ruler_vertical_soc_light_411", ReadingStyle.VERTICAL, SOC, 2) { ctx -> ReadingModeState.updateRuler(ctx, true) }
    @Test @Config(qualifiers = "w411dp-h891dp-night-xhdpi")
    fun mode_ruler_white_mozare_dark_411() = shot("readmode_ruler_white_mozare_dark_411", ReadingStyle.PAGE_WHITE_BOOK, MOZARE, 3) { ctx -> ReadingModeState.updateRuler(ctx, true) }
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun mode_cream_vertical_soc_light_411() = shot("readmode_cream_vertical_soc_light_411", ReadingStyle.VERTICAL, SOC, 2) { ctx -> ReadingModeState.updatePaper(ctx, ReadingPaper.CREAM) }
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun mode_cream_white_mozare_light_411() = shot("readmode_cream_white_mozare_light_411", ReadingStyle.PAGE_WHITE_BOOK, MOZARE, 3) { ctx -> ReadingModeState.updatePaper(ctx, ReadingPaper.CREAM) }
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun mode_cream_notebook_mozare_light_320() = shot("readmode_cream_notebook_mozare_light_320", ReadingStyle.PAGE_NOTEBOOK, MOZARE, 3) { ctx -> ReadingModeState.updatePaper(ctx, ReadingPaper.CREAM) }
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun mode_darkpaper_vertical_soc_light_411() = shot("readmode_darkpaper_vertical_soc_light_411", ReadingStyle.VERTICAL, SOC, 2) { ctx -> ReadingModeState.updatePaper(ctx, ReadingPaper.DARK) }
    @Test @Config(qualifiers = "w411dp-h891dp-night-xhdpi")
    fun mode_lightpaper_conj_mozare_dark_411() = shot("readmode_lightpaper_conj_mozare_dark_411", ReadingStyle.PAGE_CONJ_TABLE, MOZARE, 3) { ctx -> ReadingModeState.updatePaper(ctx, ReadingPaper.LIGHT) }
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun mode_spacing_big_text_vertical_soc_light_320() = shot("readmode_spacing_big_text_vertical_soc_light_320", ReadingStyle.VERTICAL, SOC, 2) { ctx -> ReadingModeState.updateLineSpacing(ctx, 1.6f) }
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun mode_spacing_white_mozare_light_411() = shot("readmode_spacing_white_mozare_light_411", ReadingStyle.PAGE_WHITE_BOOK, MOZARE, 3) { ctx -> ReadingModeState.updateLineSpacing(ctx, 1.6f) }

    companion object {
        const val MOZARE = "arabic0-00-paye-08-mozare"
        const val SOC = "soc_00_elementary_to_9th_zero"
    }
}
