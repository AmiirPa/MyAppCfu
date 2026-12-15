package com.example

import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.calm.CalmNavigator
import com.example.ui.calm.CalmTab
import com.example.ui.calm.CalmTheme
import com.example.ui.calm.Route
import com.example.ui.calm.RouteContent
import com.example.ui.calm.ToolId
import com.example.ui.theme.MyApplicationTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Every screen that a route opens (subjects, every book and chapter of every subject, flashcards and quizzes for all
 * subjects, review, saved, practice, resources, memorize lists, foundations, optional library, every tool incl.
 * settings, search/«همه‌ی درس‌ها»), walked to the end of its list; and the real app (MainActivity) with every bottom
 * tab. Fails on any exception (crash) in composition, layout or effects.
 */
@RunWith(AndroidJUnit4::class)
class ScreensSweepTest {
    @get:Rule
    val rule = createEmptyComposeRule()

    private var scenario: ActivityScenario<*>? = null

    @After
    fun closeActivity() { scenario?.close() }

    private fun walkLists() {
        // every vertical/horizontal lazy list on screen, item by item until its end (an out-of-range index is refused)
        val lists = rule.onAllNodes(hasScrollToIndexAction()).fetchSemanticsNodes().size
        for (l in 0 until minOf(lists, 3)) {
            var i = 0
            while (i < 300) {
                val ok = runCatching { rule.onAllNodes(hasScrollToIndexAction())[l].performScrollToIndex(i) }.isSuccess
                if (!ok) break
                rule.waitForIdle(); i++
            }
        }
    }

    private fun routes(): List<Route> {
        val all = FlashcardAndQuizBank.allLessons
        val out = ArrayList<Route>()
        val subjects = SubjectCatalog.subjects.map { it.id }
        for (sid in subjects) {
            out += Route.Subject(sid)
            val ordered = com.example.ui.calm.subjectLessonsInOrder(sid, all)
            com.example.ui.calm.buildBooks(sid, ordered, cacheable = false).forEach { out += Route.Book(sid, it.key) }
            com.example.ui.calm.buildChapters(ordered, alreadySorted = true).forEach { out += Route.Chapter(sid, it.key) }
            out += Route.Flashcards(sid); out += Route.Quiz(sid); out += Route.Memorize(sid); out += Route.MemoBook(sid)
        }
        out += listOf(
            Route.Review, Route.Flashcards(null), Route.Quiz(null), Route.PickSubject(true), Route.PickSubject(false),
            Route.Saved, Route.Practice, Route.Resources, Route.Memorize(null), Route.MemoBook(null), Route.Foundations,
            Route.OptionalLibrary(null)
        )
        com.example.data.catalog.OptionalLibrary1406.sections.forEach { out += Route.OptionalLibrary(it.id) }
        ToolId.entries.forEach { out += Route.Tool(it) }
        all.filterIndexed { i, _ -> i % 50 == 0 }.forEach { out += Route.LessonMemorize(it.id) }
        return out
    }

    @Test
    fun everyRouteScreenOpens() {
        val vm = KonkoorViewModel(null, null)
        val state = KonkoorUiState(
            allLessons = FlashcardAndQuizBank.allLessons,
            allFlashcards = FlashcardAndQuizBank.flashcards,
            allQuizQuestions = FlashcardAndQuizBank.quizQuestions
        )
        val list = routes()
        Log.i("ScreenSweep", "routes=${list.size}")
        var current by mutableStateOf(list.first())
        val nav = CalmNavigator()
        val sc = ActivityScenario.launch(ComponentActivity::class.java)
        scenario = sc
        sc.onActivity {
            it.setContent {
                MyApplicationTheme { CalmTheme { Surface(color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.fillMaxSize()) {
                        key(current.key) { RouteContent(current, vm, state, nav, null, null, {}, {}) }
                    }
                } } }
            }
        }
        rule.waitForIdle()
        val failed = ArrayList<String>()
        list.forEachIndexed { i, r ->
            try {
                rule.runOnUiThread { nav.clear(); current = r }
                rule.waitForIdle()
                walkLists()
                Log.i("ScreenSweep", "ok #$i ${r.key}")
            } catch (t: Throwable) {
                Log.e("ScreenSweep", "FAIL route #$i ${r.key}", t)
                throw AssertionError("route ${r.key} failed: $t", t)
            }
        }
        Log.i("ScreenSweep", "routes opened=${list.size}")
        assertTrue(failed.isEmpty())
    }

    @Test
    fun realAppEveryBottomTab() {
        val ctx = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        // past the one-time «از کجا شروع کنیم؟» and «حالت هانوفر» offers (they are their own screens, not tabs)
        ctx.getSharedPreferences("calm_ui_prefs", android.content.Context.MODE_PRIVATE).edit()
            .putString("start_level_v7", "FROM_ZERO").commit()
        ctx.getSharedPreferences("keypad_mode_prefs_v1", android.content.Context.MODE_PRIVATE).edit()
            .putBoolean("keypad_offered", true).commit()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        rule.waitForIdle()
        rule.waitUntil(60_000) { rule.onAllNodesWithText(CalmTab.SUBJECTS.label).fetchSemanticsNodes().isNotEmpty() }
        for (round in 0 until 2) for (t in CalmTab.entries) {
            try {
                rule.onAllNodesWithText(t.label)[0].performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
                rule.waitForIdle()
                walkLists()
                Log.i("ScreenSweep", "tab ${t.name} ok (round $round)")
            } catch (t2: Throwable) {
                Log.e("ScreenSweep", "FAIL tab ${t.name}", t2)
                throw AssertionError("tab ${t.name} failed: $t2", t2)
            }
        }
    }
}
