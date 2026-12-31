package com.example.ui.calm

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * v78 smoothness: UI-thread cost of the first «خانه» composition (default look) and how many extra frames the
 * composition keeps asking for afterwards. Before v78 two themes wrote the colour harmony in turn for ever under every
 * skin look (CI AppNotIdle): [settledFrames] stayed at its cap. Prints «TIMING …» lines (JVM numbers, relative).
 */
@RunWith(RobolectricTestRunner::class)
class HomeOpenTimingTest {
    private fun ms(t0: Long) = (System.nanoTime() - t0) / 1_000_000.0

    private fun open(look: AppLook, label: String): Int {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        AppLookState.updateLook(ctx, look)
        val all = FlashcardAndQuizBank.allLessons
        val state = KonkoorUiState(allLessons = all, allFlashcards = FlashcardAndQuizBank.flashcards, allQuizQuestions = FlashcardAndQuizBank.quizQuestions)
        val vm = KonkoorViewModel(null, null)
        val nav = CalmNavigator()
        val controller = org.robolectric.Robolectric.buildActivity(ComponentActivity::class.java).setup()
        val looper = org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
        val t = System.nanoTime()
        controller.get().setContent {
            MyApplicationTheme { CalmTheme { Surface(color = MaterialTheme.colorScheme.background) { Box(Modifier.fillMaxSize()) { CalmTabPage(CalmTab.TODAY, vm, state, nav, null) } } } }
        }
        looper.idle()
        val first = ms(t)
        // frames until the composition stops invalidating itself (cap 300 × 16 ms)
        var frames = 0
        var still = 0
        fun changes() = androidx.compose.runtime.Recomposer.runningRecomposers.value.sumOf { it.changeCount }
        var last = changes()
        while (frames < 300 && still < 5) {
            androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
            looper.idleFor(java.time.Duration.ofMillis(16))
            frames++
            val now = changes()
            if (now == last) still++ else { still = 0; last = now }
        }
        println("TIMING home_first_composition_ui_ms=${"%.0f".format(first)} look=$label settled_after_frames=$frames")
        runCatching { controller.pause().stop().destroy() }
        AppLookState.updateLook(ctx, AppLook.CALM)
        return frames
    }

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun home_open_timing_and_no_endless_recomposition() {
        open(AppLook.CALM, "calm")          // warms classes / fonts / catalog
        val calm = open(AppLook.CALM, "calm_warm")
        val page = open(AppLook.PAGE, "page")
        assertTrue("default look settles (frames=$calm)", calm < 300)
        assertTrue("skin look settles, no endless recomposition (frames=$page)", page < 300)
    }
}
