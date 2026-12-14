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
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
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
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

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
        rule.setContent {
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
}
