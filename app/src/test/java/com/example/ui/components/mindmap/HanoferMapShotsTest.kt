package com.example.ui.components.mindmap

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.test.core.app.ApplicationProvider
import com.example.data.curriculum.ConceptMap
import com.example.data.curriculum.ConceptMindMap1406
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.ZeroLesson
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.calm.CalmNavigator
import com.example.ui.calm.CalmTheme
import com.example.ui.calm.LessonReaderScreen
import com.example.ui.keypad.KeypadMode
import com.example.ui.keypad.KeypadModeScope
import com.example.ui.keypad.KeypadModeState
import com.example.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Hanofer 5300 (240×320 px) renders of the concept map (ConceptMindMapView / GraphicalMindMapTree) and of one English
 * lesson step, fa locale, RTL. Two ways to reach 240 px: 320dp at ldpi (the real phone) and 240dp at mdpi.
 * «_first» = the screen as it opens (branches closed on a phone); «_open» = every branch open, tall image.
 * PNGs: app/build/math-shots/mapshot_*.png (artifact math-shots). A render that fails is written to
 * mapshot_errors.txt; these tests never fail the build.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HanoferMapShotsTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val outDir: File? get() = System.getProperty("user.dir")?.let { File(it, "build/math-shots") }?.also { it.mkdirs() }

    private fun lessons(): Map<String, ZeroLesson> = LinkedHashMap<String, ZeroLesson>().apply {
        runCatching { com.example.data.catalog.OptionalLibrary1406.lessons.forEach { put(it.id, it) } }
        FlashcardAndQuizBank.allLessons.forEach { put(it.id, it) }
    }

    private fun map(id: String): ConceptMap {
        val lesson = lessons()[id] ?: error("lesson $id not found")
        return ConceptMindMap1406.build(lesson)
    }

    private fun capture(name: String, readyTag: String, content: @Composable () -> Unit) {
        try {
            val ctx = ApplicationProvider.getApplicationContext<Context>()
            ctx.getSharedPreferences("calm_ui_prefs", Context.MODE_PRIVATE).edit().putString("start_level_v7", "FROM_ZERO").commit()
            KeypadModeState.update(ctx, KeypadMode.ON)
            rule.setContent {
                MyApplicationTheme { CalmTheme { KeypadModeScope { content() } } }
            }
            runCatching {
                rule.waitUntil(60_000) { rule.onAllNodesWithTag(readyTag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
            }
            rule.mainClock.advanceTimeBy(1500)
            rule.waitForIdle()
            val bmp = rule.runOnUiThread {
                val root = rule.activity.window.decorView
                Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { root.draw(Canvas(it)) }
            }
            outDir?.let { File(it, "mapshot_$name.png").outputStream().use { o -> bmp.compress(Bitmap.CompressFormat.PNG, 100, o) } }
        } catch (t: Throwable) {
            outDir?.let { File(it, "mapshot_errors.txt").appendText("$name: ${t::class.java.simpleName}: ${t.message}\n") }
        }
    }

    /** the concept map as the lesson shows it (phone: branches closed) */
    private fun first(name: String, id: String) {
        val m = runCatching { map(id) }.getOrElse { t ->
            outDir?.let { File(it, "mapshot_errors.txt").appendText("$name: ${t.message}\n") }; return
        }
        capture(name, "concept_mind_map_tree") {
            Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                Column(Modifier.padding(8.dp)) { ConceptMindMapView(m, 0xFF3F51B5L, Color(0xFF3F51B5)) }
            }
        }
    }

    /** every branch open (what the student sees after tapping each branch) */
    private fun open(name: String, id: String) {
        val m = runCatching { map(id) }.getOrElse { t ->
            outDir?.let { File(it, "mapshot_errors.txt").appendText("$name: ${t.message}\n") }; return
        }
        capture(name, "concept_mind_map_tree") {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(8.dp)) {
                GraphicalMindMapTree(
                    root = m.toMindNode(0xFF3F51B5L),
                    accent = Color(0xFF3F51B5),
                    tag = "concept_mind_map_tree",
                    startExpanded = true,
                    showControls = false,
                    fontFloorSp = READABLE_SP
                )
            }
        }
    }

    /** an English lesson step with English questions («Did you play football?»), opened with the Hanofer «next» key */
    private fun lesson(name: String, id: String, steps: Int) {
        try {
            val vm = KonkoorViewModel(null, null)
            val state = KonkoorUiState(
                allLessons = FlashcardAndQuizBank.allLessons,
                allFlashcards = FlashcardAndQuizBank.flashcards,
                allQuizQuestions = FlashcardAndQuizBank.quizQuestions
            )
            val nav = CalmNavigator()
            val ctx = ApplicationProvider.getApplicationContext<Context>()
            KeypadModeState.update(ctx, KeypadMode.ON)
            rule.setContent {
                MyApplicationTheme { CalmTheme { KeypadModeScope { Surface(color = MaterialTheme.colorScheme.background) { Box(Modifier.fillMaxSize()) { LessonReaderScreen(id, vm, state, nav) } } } } }
            }
            rule.waitUntil(60_000) { rule.onAllNodesWithTag("lesson_outline_btn").fetchSemanticsNodes().isNotEmpty() }
            repeat(steps) {
                rule.runOnUiThread { com.example.ui.keypad.KeypadKeys.reader?.invoke(com.example.ui.keypad.ReaderKey.NEXT) }
                rule.mainClock.advanceTimeBy(800); rule.waitForIdle()
            }
            rule.mainClock.advanceTimeBy(1500)
            rule.waitForIdle()
            val bmp = rule.runOnUiThread {
                val root = rule.activity.window.decorView
                Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { root.draw(Canvas(it)) }
            }
            outDir?.let { File(it, "mapshot_$name.png").outputStream().use { o -> bmp.compress(Bitmap.CompressFormat.PNG, 100, o) } }
        } catch (t: Throwable) {
            outDir?.let { File(it, "mapshot_errors.txt").appendText("$name: ${t::class.java.simpleName}: ${t.message}\n") }
        }
    }

    private companion object {
        const val EN_B2 = "found1406-en-02-first-words"   // english_b2: «What day is it today? یعنی…»
        const val EN_B3 = "found1406-en-12-vocab-7"       // english_b3: English-first leaves («festival جشن است…»)
        const val AROOZ = "arooz_00_bahr_barcode"         // «U U - U -»
        const val LESSON = "found1406-en-13-past-simple"  // step 3: «Did you play football?»
    }

    // ── 320dp at ldpi = 240×320 px (the real Hanofer 5300) ──
    @Test @Config(qualifiers = "fa-ldrtl-w320dp-h427dp-ldpi") fun enB2_first_ldpi() = first("en_b2_first_ldpi", EN_B2)
    @Test @Config(qualifiers = "fa-ldrtl-w320dp-h2400dp-ldpi") fun enB2_open_ldpi() = open("en_b2_open_ldpi", EN_B2)
    @Test @Config(qualifiers = "fa-ldrtl-w320dp-h427dp-ldpi") fun enB3_first_ldpi() = first("en_b3_first_ldpi", EN_B3)
    @Test @Config(qualifiers = "fa-ldrtl-w320dp-h2400dp-ldpi") fun enB3_open_ldpi() = open("en_b3_open_ldpi", EN_B3)
    @Test @Config(qualifiers = "fa-ldrtl-w320dp-h427dp-ldpi") fun arooz_first_ldpi() = first("arooz_first_ldpi", AROOZ)
    @Test @Config(qualifiers = "fa-ldrtl-w320dp-h2400dp-ldpi") fun arooz_open_ldpi() = open("arooz_open_ldpi", AROOZ)
    @Test @Config(qualifiers = "fa-ldrtl-w320dp-h427dp-ldpi") fun lesson_ldpi() = lesson("lesson_en_q_ldpi", LESSON, 3)
    @Test @Config(qualifiers = "fa-ldrtl-w320dp-h1600dp-ldpi") fun lesson_tall_ldpi() = lesson("lesson_en_q_tall_ldpi", LESSON, 3)

    // ── 240dp at mdpi = 240 px wide ──
    @Test @Config(qualifiers = "fa-ldrtl-w240dp-h2400dp-mdpi") fun enB2_open_mdpi() = open("en_b2_open_mdpi240", EN_B2)
    @Test @Config(qualifiers = "fa-ldrtl-w240dp-h2400dp-mdpi") fun enB3_open_mdpi() = open("en_b3_open_mdpi240", EN_B3)
    @Test @Config(qualifiers = "fa-ldrtl-w240dp-h2400dp-mdpi") fun arooz_open_mdpi() = open("arooz_open_mdpi240", AROOZ)
    @Test @Config(qualifiers = "fa-ldrtl-w240dp-h1600dp-mdpi") fun lesson_tall_mdpi() = lesson("lesson_en_q_tall_mdpi240", LESSON, 3)
}
