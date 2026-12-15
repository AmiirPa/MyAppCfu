package com.example

import android.app.Activity
import android.os.SystemClock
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
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.calm.CalmNavigator
import com.example.ui.calm.CalmTheme
import com.example.ui.calm.LessonReaderScreen
import com.example.ui.theme.MyApplicationTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Opens EVERY lesson (grades 10–12, «پایه از صفر», grades 7–9 library, supplementary pages; with and without
 * a «خیلی ساده» layer) in the real lesson reader on a device/emulator, one after another, the way a user
 * entering lessons does. Fails on any exception (the process crashes; the log names the lesson being opened), on a
 * reader that never appears, and on a lesson whose opening keeps the main thread busy for more than 5 s (an ANR).
 * Runs on the app's real window Recomposer (see [UiDriver]); no compose-ui-test rule.
 */
@RunWith(AndroidJUnit4::class)
class LessonOpenSweepTest {
    private var scenario: ActivityScenario<ComponentActivity>? = null
    private var activity: Activity? = null
    private val d = UiDriver { activity }

    private fun setContent(content: @Composable () -> Unit) {
        val sc = ActivityScenario.launch(ComponentActivity::class.java)
        scenario = sc
        sc.onActivity { activity = it; it.setContent(content = content) }
        d.idle()
    }

    @After
    fun closeActivity() { scenario?.close(); activity = null }

    private fun allIds(): List<String> =
        (FlashcardAndQuizBank.allLessons.map { it.id } + com.example.data.catalog.OptionalLibrary1406.byId.keys).distinct()

    private fun state() = KonkoorUiState(
        allLessons = FlashcardAndQuizBank.allLessons,
        allFlashcards = FlashcardAndQuizBank.flashcards,
        allQuizQuestions = FlashcardAndQuizBank.quizQuestions
    )

    /** main-thread watchdog: worst wait of a no-op posted to the UI thread every 20 ms (ANR at ~5 s on a phone). */
    private class Watchdog {
        val maxBlock = java.util.concurrent.atomic.AtomicLong(0)
        private val running = java.util.concurrent.atomic.AtomicBoolean(true)
        private val main = android.os.Handler(android.os.Looper.getMainLooper())
        private val t = Thread {
            while (running.get()) {
                val posted = SystemClock.uptimeMillis()
                val latch = java.util.concurrent.CountDownLatch(1)
                main.post { latch.countDown() }
                while (!latch.await(20, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                    maxBlock.accumulateAndGet(SystemClock.uptimeMillis() - posted) { a, b -> maxOf(a, b) }
                    if (!running.get()) break
                }
                maxBlock.accumulateAndGet(SystemClock.uptimeMillis() - posted) { a, b -> maxOf(a, b) }
                Thread.sleep(20)
            }
        }.apply { isDaemon = true; start() }
        fun stop() = running.set(false)
    }

    private fun openAndWait(label: String, open: () -> Unit) {
        Log.i("LessonSweep", "opening $label")
        try {
            d.onMain { open() }
            d.idle()
            d.waitUntil(30_000) { d.has("lesson_hero") || d.hasText("این درس پیدا نشد.") }
            d.idle()
        } catch (t: Throwable) {
            Log.e("LessonSweep", "FAIL lesson $label", t)
            throw AssertionError("lesson $label failed while opening: $t", t)
        }
    }

    @Test
    fun everyLessonOpens() {
        val ids = allIds()
        val vm = KonkoorViewModel(null, null)
        val state = state()
        var current by mutableStateOf(ids.first())
        setContent {
            MyApplicationTheme { CalmTheme { Surface(color = MaterialTheme.colorScheme.background) {
                Box(Modifier.fillMaxSize()) { key(current) { LessonReaderScreen(current, vm, state, CalmNavigator()) } }
            } } }
        }
        val dog = Watchdog()
        val slow = ArrayList<String>()
        val missing = ArrayList<String>()
        var worst = 0L; var worstId = ""
        var withLayer = 0; var withGlossary = 0
        ids.forEachIndexed { i, id ->
            val t0 = SystemClock.uptimeMillis()
            dog.maxBlock.set(0L)
            openAndWait("#$i $id") { current = id }
            val ms = SystemClock.uptimeMillis() - t0
            val block = dog.maxBlock.get()
            if (block > worst) { worst = block; worstId = id }
            if (block > 5_000) slow += "$id=${block}ms"
            val ns = d.nodes()
            val tags = ns.mapNotNull { d.tagOf(it) }.toSet()
            if ("lesson_hero" !in tags) missing += id
            if ("simple_layer_card" in tags) withLayer++
            if ("simple_glossary" in tags) withGlossary++
            Log.i("LessonSweep", "open #$i $id open=${ms}ms uiBlock=${block}ms")
        }
        dog.stop()
        Log.i("LessonSweep", "opened=${ids.size} withSimpleLayer=$withLayer withGlossary=$withGlossary worstUiBlock=$worstId ${worst}ms slow=$slow missing=${missing.size} ${missing.take(10)}")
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
        val state = state()
        var current by mutableStateOf(sample.first())
        setContent {
            MyApplicationTheme { CalmTheme { Surface(color = MaterialTheme.colorScheme.background) {
                Box(Modifier.fillMaxSize()) { key(current) { LessonReaderScreen(current, vm, state, CalmNavigator()) } }
            } } }
        }
        var opened = 0; var expanded = 0
        for (keypad in keypads) {
            d.onMain { com.example.ui.keypad.KeypadModeState.update(ctx, keypad) }
            for (style in styles) {
                d.onMain { com.example.ui.calm.ReadingStyleState.update(ctx, style) }
                sample.forEachIndexed { i, id ->
                    openAndWait("$id style=$style keypad=$keypad") { current = id }
                    if (i % 3 == 0) {
                        val more = d.byTag("simple_glossary_more")
                        if (more.isNotEmpty()) {
                            try { d.click(more[0]); expanded++ } catch (t: Throwable) {
                                Log.e("LessonSweep", "FAIL lesson $id style=$style keypad=$keypad (glossary «همهٔ n کلمه»)", t); throw t
                            }
                        }
                    }
                    opened++
                }
                Log.i("LessonSweep", "style=$style keypad=$keypad ok (${sample.size} lessons)")
            }
        }
        d.onMain {
            com.example.ui.calm.ReadingStyleState.update(ctx, com.example.ui.calm.ReadingStyle.VERTICAL)
            com.example.ui.keypad.KeypadModeState.update(ctx, com.example.ui.keypad.KeypadMode.AUTO)
        }
        Log.i("LessonSweep", "styles: opened=$opened lessons=${sample.size} styles=${styles.size} keypad=${keypads.size} glossaryExpanded=$expanded")
        assertTrue("nothing opened", opened == sample.size * styles.size * keypads.size)
    }

    /**
     * b696 «پایه‌ها و شروع از صفر» screen: every filter tab walked, every «پایه از صفر» track expanded and entered
     * (tap → the real reader, then back), the way a user enters a lesson from there.
     */
    @Test
    fun foundationsScreenTabsAndLessonEntries() {
        val vm = KonkoorViewModel(null, null)
        val state = state()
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
        var entered = 0; var expanded = 0
        for (tab in listOf("همه", "پایه از صفر", "دبستان تا نهم", "پیش‌نیاز دهم")) {
            try {
                Log.i("LessonSweep", "foundations tab=$tab")
                d.scrollTo(0, 1) // the filter chips are list item 1; after walking a tab the list sits at its end
                d.byText(tab).firstOrNull()?.let { d.click(it) } ?: throw AssertionError("tab $tab not found")
                var count = 0
                while (count < 400 && d.scrollTo(0, count)) count++
                if (tab == "پایه از صفر") {
                    val seen = HashSet<String>()
                    for (idx in 0 until count) {
                        d.scrollTo(0, idx)
                        val tags = d.byTagPrefix("zero_track_").mapNotNull { d.tagOf(it) }.distinct().filter { it !in seen }
                        for (t in tags) {
                            seen += t
                            d.scrollTo(0, idx)
                            d.byText("نمایش همهٔ درس‌های از صفر").firstOrNull()?.let { d.click(it); expanded++ }
                            val card = d.byTag(t).firstOrNull() ?: continue
                            Log.i("LessonSweep", "foundations: entering via $t")
                            d.click(card)
                            d.waitUntil(30_000) { d.has("lesson_hero") }
                            d.idle(); entered++
                            d.onMain { nav.pop() }
                            d.idle()
                            // back on the screen (its tab state starts at «همه» again): the zero tracks are listed there too
                        }
                    }
                    Log.i("LessonSweep", "foundations: zero tracks entered=${seen.size}")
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
