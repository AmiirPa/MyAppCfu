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
    private var scenario: ActivityScenario<*>? = null
    private var activity: android.app.Activity? = null
    private val d = UiDriver { activity }

    @After
    fun closeActivity() { scenario?.close(); activity = null }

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
            Route.OptionalLibrary(null), Route.Progress, Route.Paths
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
            activity = it
            it.setContent {
                MyApplicationTheme { CalmTheme { Surface(color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.fillMaxSize()) {
                        key(current.key) { RouteContent(current, vm, state, nav, null, null, {}, {}) }
                    }
                } } }
            }
        }
        d.idle()
        val failed = ArrayList<String>()
        list.forEachIndexed { i, r ->
            try {
                Log.i("ScreenSweep", "opening #$i ${r.key}")
                d.onMain { nav.clear(); current = r }
                d.idle()
                d.walkLists()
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
        val sc = ActivityScenario.launch(MainActivity::class.java)
        scenario = sc
        sc.onActivity { activity = it }
        d.idle()
        d.waitUntil(60_000) { d.hasText(CalmTab.SUBJECTS.label) }
        for (round in 0 until 2) for (t in CalmTab.entries) {
            try {
                Log.i("ScreenSweep", "opening tab ${t.name} (round $round)")
                // the bottom bar / rail item by its tag («nav_tab_*»). walkLists also walks the tabs pager
                // (it is a lazy list too) and leaves it on the last tab, so the tab is selected again before
                // its «بیشتر» fold is opened.
                fun openTab() {
                    val n = d.byTag("nav_tab_${t.name.lowercase()}").firstOrNull() ?: d.byText(t.label).last()
                    d.click(n)
                    d.waitUntil(10_000) { d.has("main_tabs_pager") }
                }
                openTab()
                d.walkLists()
                // clean-ui: «برنامه‌ریز» is its own tab (walked like the others); the «بیشتر» folds of امروز / تمرین / من
                // are opened too, so the folded cards are drawn and walked as well
                val fold = when (t) {
                    CalmTab.TODAY -> "today_more_fold"
                    CalmTab.PRACTICE -> "practice_more_fold"
                    CalmTab.ME -> "profile_more_fold"
                    else -> null
                }
                if (fold != null) {
                    openTab()
                    // (a fold row below the first screen of a small emulator is left to walkLists above)
                    if (runCatching { d.waitUntil(10_000) { d.has(fold) } }.isSuccess) {
                        d.click(d.byTag(fold).first())
                        d.walkLists()
                    }
                }
                Log.i("ScreenSweep", "tab ${t.name} ok (round $round)")
            } catch (t2: Throwable) {
                Log.e("ScreenSweep", "FAIL tab ${t.name}", t2)
                throw AssertionError("tab ${t.name} failed: $t2", t2)
            }
        }
    }
}
