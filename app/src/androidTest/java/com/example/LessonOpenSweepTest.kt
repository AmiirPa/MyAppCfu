package com.example

import android.os.SystemClock
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.test.core.app.ActivityScenario
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.calm.CalmNavigator
import com.example.ui.calm.CalmTheme
import com.example.ui.calm.LessonReaderScreen
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Opens EVERY lesson (grades 10–12, «پایه از صفر», grades 7–9 library, supplementary pages; with and without
 * a «خیلی ساده» layer) in the real lesson reader on a device/emulator, one after another, the way a user
 * entering lessons does. Fails on any exception, on a reader that never appears, and on a lesson whose
 * opening keeps the main thread busy for more than 5 s (an ANR on a phone).
 */
@RunWith(AndroidJUnit4::class)
class LessonOpenSweepTest {
    // The activity sets its own content (as the app does), so the reader runs on the real window Recomposer and the
    // main-thread frame clock. With rule.setContent the test Recomposer's unconfined test dispatcher resumed a
    // composition coroutine (produceState + withContext(Dispatchers.Default)) inline on the worker thread, which made
    // Compose apply changes off the main thread (CalledFromWrongThreadException, then a corrupt SlotTable on dispose):
    // a test-harness-only failure that a phone never runs into.
    @get:Rule
    val rule = createEmptyComposeRule()

    private var scenario: ActivityScenario<ComponentActivity>? = null

    private fun setContent(content: @Composable () -> Unit) {
        val sc = ActivityScenario.launch(ComponentActivity::class.java)
        scenario = sc
        sc.onActivity { it.setContent(content = content) }
    }

    @org.junit.After
    fun closeActivity() { scenario?.close() }

    private fun allIds(): List<String> =
        (FlashcardAndQuizBank.allLessons.map { it.id } + com.example.data.catalog.OptionalLibrary1406.byId.keys).distinct()

    @Test
    fun everyLessonOpens() {
        val ids = allIds()
        val vm = KonkoorViewModel(null, null)
        val state = KonkoorUiState(
            allLessons = FlashcardAndQuizBank.allLessons,
            allFlashcards = FlashcardAndQuizBank.flashcards,
            allQuizQuestions = FlashcardAndQuizBank.quizQuestions
        )
        var current by mutableStateOf(ids.first())
        setContent {
            MyApplicationTheme { CalmTheme { Surface(color = MaterialTheme.colorScheme.background) {
                Box(Modifier.fillMaxSize()) { key(current) { LessonReaderScreen(current, vm, state, CalmNavigator()) } }
            } } }
        }
        rule.waitForIdle()
        // main-thread watchdog: a background thread posts a no-op to the UI thread every 20 ms and records how long
        // it waited; the worst wait while a lesson opens is how long the UI thread was blocked (ANR at ~5 s on a phone).
        val main = android.os.Handler(android.os.Looper.getMainLooper())
        val maxBlockA = java.util.concurrent.atomic.AtomicLong(0)
        val runningA = java.util.concurrent.atomic.AtomicBoolean(true)
        val dog = Thread {
            while (runningA.get()) {
                val posted = SystemClock.uptimeMillis()
                val latch = java.util.concurrent.CountDownLatch(1)
                main.post { latch.countDown() }
                while (!latch.await(20, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                    val w = SystemClock.uptimeMillis() - posted
                    maxBlockA.accumulateAndGet(w) { a, b -> maxOf(a, b) }
                    if (!runningA.get()) break
                }
                val w = SystemClock.uptimeMillis() - posted
                maxBlockA.accumulateAndGet(w) { a, b -> maxOf(a, b) }
                Thread.sleep(20)
            }
        }.apply { isDaemon = true; start() }
        val slow = ArrayList<String>()
        val missing = ArrayList<String>()
        var worst = 0L; var worstId = ""
        var withLayer = 0; var withGlossary = 0
        ids.forEachIndexed { i, id ->
            val t0 = SystemClock.uptimeMillis()
            maxBlockA.set(0L)
            try {
                rule.runOnUiThread { current = id }
                rule.waitForIdle()
                rule.waitUntil(30_000) {
                    rule.onAllNodesWithTag("lesson_hero").fetchSemanticsNodes().isNotEmpty() ||
                        rule.onAllNodesWithText("این درس پیدا نشد.").fetchSemanticsNodes().isNotEmpty()
                }
                rule.waitForIdle()
            } catch (t: Throwable) {
                runningA.set(false)
                Log.e("LessonSweep", "FAIL lesson #$i $id", t)
                throw AssertionError("lesson #$i $id failed while opening: $t", t)
            }
            val ms = SystemClock.uptimeMillis() - t0
            val block = maxBlockA.get()
            if (block > worst) { worst = block; worstId = id }
            if (block > 5_000) slow += "$id=${block}ms"
            if (rule.onAllNodesWithTag("lesson_hero").fetchSemanticsNodes().isEmpty()) missing += id
            if (rule.onAllNodesWithTag("simple_layer_card").fetchSemanticsNodes().isNotEmpty()) withLayer++
            if (rule.onAllNodesWithTag("simple_glossary").fetchSemanticsNodes().isNotEmpty()) withGlossary++
            Log.i("LessonSweep", "open #$i $id open=${ms}ms uiBlock=${block}ms")
        }
        runningA.set(false)
        Log.i("LessonSweep", "opened=${ids.size} withSimpleLayer=$withLayer withGlossary=$withGlossary worstUiBlock=$worstId ${worst}ms slow=$slow missing=${missing.size}")
        assertTrue("no lessons found", ids.size > 1000)
        assertTrue("lessons whose reader did not appear: ${missing.take(20)} (${missing.size})", missing.isEmpty())
        assertTrue("lessons that blocked the main thread > 5 s: $slow", slow.isEmpty())
    }

    /**
     * Same reader, every «سبک خواندن» (9 styles) × «حالت هانوفر» on/off. Instrumentation arguments (CI shards):
     * `styles` = comma list of ReadingStyle names (default: all 9), `keypad` = comma list of OFF/ON (default both),
     * `lessons` = `all` (every lesson) or `sample` (default: every 4th lesson with a «خیلی ساده» layer + first of each
     * id prefix). Where the card has more new words than shown, «همهٔ n کلمه» is opened too on every 3rd lesson.
     */
    @Test
    fun lessonsOpenInEveryReadingStyleAndKeypadMode() {
        val ctx = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        val layerIds = com.example.data.curriculum.SimpleLayer1406.allIds.toSet()
        val all = allIds()
        val args = androidx.test.platform.app.InstrumentationRegistry.getArguments()
        val sample = if (args.getString("lessons") == "all") all else
            (all.filter { it in layerIds }.filterIndexed { i, _ -> i % 4 == 0 } +
                all.groupBy { it.substringBefore('-').substringBefore('_') }.values.map { it.first() }).distinct()
        val styles = args.getString("styles")?.split(',')?.filter { it.isNotBlank() }
            ?.map { com.example.ui.calm.ReadingStyle.valueOf(it.trim()) } ?: com.example.ui.calm.ReadingStyle.entries
        val keypads = args.getString("keypad")?.split(',')?.filter { it.isNotBlank() }
            ?.map { com.example.ui.keypad.KeypadMode.valueOf(it.trim()) }
            ?: listOf(com.example.ui.keypad.KeypadMode.OFF, com.example.ui.keypad.KeypadMode.ON)
        Log.i("LessonSweep", "styles test: lessons=${sample.size} styles=$styles keypad=$keypads")
        val vm = KonkoorViewModel(null, null)
        val state = KonkoorUiState(
            allLessons = FlashcardAndQuizBank.allLessons,
            allFlashcards = FlashcardAndQuizBank.flashcards,
            allQuizQuestions = FlashcardAndQuizBank.quizQuestions
        )
        var current by mutableStateOf(sample.first())
        setContent {
            MyApplicationTheme { CalmTheme { Surface(color = MaterialTheme.colorScheme.background) {
                Box(Modifier.fillMaxSize()) { key(current) { LessonReaderScreen(current, vm, state, CalmNavigator()) } }
            } } }
        }
        rule.waitForIdle()
        var opened = 0; var expanded = 0
        for (keypad in keypads) {
            rule.runOnUiThread { com.example.ui.keypad.KeypadModeState.update(ctx, keypad) }
            for (style in styles) {
                rule.runOnUiThread { com.example.ui.calm.ReadingStyleState.update(ctx, style) }
                sample.forEachIndexed { i, id ->
                    try {
                        rule.runOnUiThread { current = id }
                        rule.waitForIdle()
                        rule.waitUntil(30_000) { rule.onAllNodesWithTag("lesson_hero").fetchSemanticsNodes().isNotEmpty() }
                        rule.waitForIdle()
                        val more = rule.onAllNodesWithTag("simple_glossary_more").fetchSemanticsNodes()
                        if (more.isNotEmpty() && i % 3 == 0) {
                            rule.onAllNodesWithTag("simple_glossary_more")[0].performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
                            rule.waitForIdle(); expanded++
                        }
                    } catch (t: Throwable) {
                        Log.e("LessonSweep", "FAIL lesson $id style=$style keypad=$keypad", t)
                        throw AssertionError("lesson $id (style=$style keypad=$keypad) failed: $t", t)
                    }
                    opened++
                }
                Log.i("LessonSweep", "style=$style keypad=$keypad ok (${sample.size} lessons)")
            }
        }
        rule.runOnUiThread {
            com.example.ui.calm.ReadingStyleState.update(ctx, com.example.ui.calm.ReadingStyle.VERTICAL)
            com.example.ui.keypad.KeypadModeState.update(ctx, com.example.ui.keypad.KeypadMode.AUTO)
        }
        Log.i("LessonSweep", "styles: opened=$opened lessons=${sample.size} styles=${styles.size} keypad=${keypads.size} glossaryExpanded=$expanded")
        assertTrue("nothing opened", opened == sample.size * styles.size * keypads.size)
    }

    /**
     * b696 «پایه‌ها و شروع از صفر» screen: every filter tab, every «پایه از صفر» track expanded, and each track's
     * lesson entry (tap → the real reader, then back), the way a user enters a lesson from there.
     */
    @Test
    fun foundationsScreenTabsAndLessonEntries() {
        val vm = KonkoorViewModel(null, null)
        val state = KonkoorUiState(
            allLessons = FlashcardAndQuizBank.allLessons,
            allFlashcards = FlashcardAndQuizBank.flashcards,
            allQuizQuestions = FlashcardAndQuizBank.quizQuestions
        )
        val nav = CalmNavigator()
        setContent {
            MyApplicationTheme { CalmTheme { Surface(color = MaterialTheme.colorScheme.background) {
                Box(Modifier.fillMaxSize()) {
                    when (val top = nav.stack.lastOrNull()) {
                        is com.example.ui.calm.Route.Lesson -> key(top.lessonId) { LessonReaderScreen(top.lessonId, vm, state, nav) }
                        else -> com.example.ui.calm.FoundationsScreen(state, nav)
                    }
                }
            } } }
        }
        rule.waitForIdle()
        var entered = 0; var expanded = 0
        val zeroTrack = androidx.compose.ui.test.SemanticsMatcher("testTag starts with zero_track_") {
            (if (androidx.compose.ui.semantics.SemanticsProperties.TestTag in it.config) it.config[androidx.compose.ui.semantics.SemanticsProperties.TestTag] else null)?.startsWith("zero_track_") == true
        }
        for (tab in listOf("همه", "پایه از صفر", "دبستان تا نهم", "پیش‌نیاز دهم")) {
            try {
                rule.onAllNodesWithText(tab)[0].performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
                rule.waitForIdle()
                val list = rule.onAllNodes(androidx.compose.ui.test.hasScrollToIndexAction())[0]
                // walk the list item by item until the index is past its end (LazyColumn refuses an out-of-range index)
                var count = 0
                while (count < 400 && runCatching { list.performScrollToIndex(count) }.isSuccess) { rule.waitForIdle(); count++ }
                if (tab == "پایه از صفر") {
                    val tracks = HashSet<String>()
                    for (idx in 0 until count) {
                        list.performScrollToIndex(idx); rule.waitForIdle()
                        val tags = rule.onAllNodes(zeroTrack).fetchSemanticsNodes()
                            .map { it.config[androidx.compose.ui.semantics.SemanticsProperties.TestTag] }.distinct()
                            .filter { it !in tracks }
                        for (t in tags) {
                            tracks += t
                            list.performScrollToIndex(idx); rule.waitForIdle()
                            val more = rule.onAllNodesWithContentDescription("نمایش همهٔ درس‌های از صفر")
                            if (more.fetchSemanticsNodes().isNotEmpty()) {
                                more[0].performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick); rule.waitForIdle(); expanded++
                            }
                            rule.onAllNodesWithTag(t)[0].performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
                            rule.waitForIdle()
                            rule.waitUntil(30_000) { rule.onAllNodesWithTag("lesson_hero").fetchSemanticsNodes().isNotEmpty() }
                            rule.waitForIdle(); entered++
                            rule.runOnUiThread { nav.pop() }
                            rule.waitForIdle()
                        }
                    }
                    Log.i("LessonSweep", "foundations: zero tracks seen=${tracks.size}")
                }
                Log.i("LessonSweep", "foundations tab=$tab ok (items=$count)")
            } catch (t: Throwable) {
                Log.e("LessonSweep", "FAIL foundations tab=$tab entered=$entered", t)
                throw AssertionError("foundations tab $tab failed: $t", t)
            }
        }
        Log.i("LessonSweep", "foundations: entered=$entered expanded=$expanded")
        assertTrue("no lesson entered from the zero tracks", entered > 0)
    }
}
