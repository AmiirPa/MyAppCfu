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
        val slow = ArrayList<String>()
        val missing = ArrayList<String>()
        var worst = 0L; var worstId = ""
        var withLayer = 0
        ids.forEachIndexed { i, id ->
            val t0 = SystemClock.uptimeMillis()
            try {
                rule.runOnUiThread { current = id }
                rule.waitForIdle()
            } catch (t: Throwable) {
                throw AssertionError("lesson #$i $id crashed while opening: $t", t)
            }
            val ms = SystemClock.uptimeMillis() - t0
            if (ms > worst) { worst = ms; worstId = id }
            if (ms > 5_000) slow += "$id=${ms}ms"
            if (rule.onAllNodesWithTag("lesson_hero").fetchSemanticsNodes().isEmpty()) missing += id
            if (rule.onAllNodesWithTag("simple_layer_card").fetchSemanticsNodes().isNotEmpty()) withLayer++
            Log.i("LessonSweep", "open #$i $id ${ms}ms")
        }
        Log.i("LessonSweep", "opened=${ids.size} withSimpleLayer=$withLayer worst=$worstId ${worst}ms slow=$slow missing=${missing.size}")
        assertTrue("no lessons found", ids.size > 1000)
        assertTrue("lessons whose reader did not appear: ${missing.take(20)} (${missing.size})", missing.isEmpty())
        assertTrue("lessons that blocked the main thread > 5 s: $slow", slow.isEmpty())
    }
}
