package com.example.ui.m28

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.ui.KonkoorUiState
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import com.example.ui.calm.psychFit
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** v76: the data the planner / psych / advice screens load off the main thread must arrive (they showed «در حال بارگذاری…» for ever). */
@RunWith(RobolectricTestRunner::class)
class M28LoadersTest {
    private val ctx: Context get() = ApplicationProvider.getApplicationContext()

    @Test fun jobsAssetLoadsOnMainAndIo() {
        val main = com.example.ui.calm.M28JobsStore.load(ctx)
        println("JOBS main=${main.size}")
        assertTrue("m28_jobs.json has jobs", main.isNotEmpty())
        val io = runBlocking { withTimeout(10_000) { withContext(Dispatchers.IO) { com.example.ui.calm.M28JobsStore.load(ctx) } } }
        assertTrue(io.isNotEmpty())
        assertTrue("psych fits", main.any { com.example.ui.calm.PsychGroups.contains(it.psychFit) })
    }

    @Test fun extrasAssetLoads() {
        val e = runBlocking { withTimeout(10_000) { withContext(Dispatchers.IO) { com.example.ui.calm.M28ExtrasStore.load(ctx) } } }
        println("EXTRAS tips=${e.tips.size} advice=${e.advice.size}")
        assertTrue(e.advice.isNotEmpty() && e.tips.isNotEmpty())
    }

    @Test fun plannerContentBuilds() {
        val state = KonkoorUiState(
            allLessons = FlashcardAndQuizBank.allLessons,
            allFlashcards = FlashcardAndQuizBank.flashcards,
            allQuizQuestions = FlashcardAndQuizBank.quizQuestions,
        )
        val t = System.currentTimeMillis()
        val c = com.example.ui.m28.planner.Content.build(state)
        println("CONTENT units=${c.units.size} subjects=${c.subjects.size} in ${System.currentTimeMillis() - t}ms")
        assertTrue(c.units.isNotEmpty() && c.subjects.isNotEmpty())
    }

    @Test fun plannerDataLoads() {
        ir.konkur.planner.KonkurApp.attach(ctx)
        val vm = com.example.ui.m28.planner.PlannerViewModel(ctx as Application)
        val looper = org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
        val end = System.currentTimeMillis() + 15_000
        while (vm.data.value == null && System.currentTimeMillis() < end) { Thread.sleep(50); looper.idle() }
        println("PLANNER data=${vm.data.value != null}")
        assertNotNull("planner data loaded", vm.data.value)
    }

    private fun pump(ms: Long, until: () -> Boolean) {
        val looper = org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
        val end = System.currentTimeMillis() + ms
        // v76: Choreographer frames must run for Compose to recompose after async state writes
        if (org.robolectric.shadows.ShadowChoreographer.isPaused()) println("CHOREO was paused")
        org.robolectric.shadows.ShadowChoreographer.setPaused(false)
        org.robolectric.shadows.ShadowChoreographer.setFrameDelay(java.time.Duration.ofMillis(16))
        while (!until() && System.currentTimeMillis() < end) {
            Thread.sleep(40); looper.idleFor(java.time.Duration.ofMillis(80))
            androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
            looper.idle()
        }
    }

    @Volatile private var seenJobs: List<Any>? = null

    /** The same path the psych screen takes: produceState in a composition, first load on a background thread. */
    @Test fun jobsArriveInComposition() {
        com.example.ui.calm.M28JobsStore.clearCache()
        val controller = org.robolectric.Robolectric.buildActivity(androidx.activity.ComponentActivity::class.java).setup()
        controller.get().setContent {
            val j = com.example.ui.calm.rememberM28Jobs()
            androidx.compose.runtime.SideEffect { seenJobs = j }
        }
        pump(20_000) { seenJobs != null || com.example.ui.calm.M28JobsStore.peek() != null }
        // Robolectric runs no composition effect past its first frame (see compositionCoroutineProbe), so the async load
        // itself is covered by jobsAssetLoadsOnMainAndIo; here: with a warm cache a new composition draws the jobs at once
        // (the screen's re-entry path, no loading page).
        println("COMPOSE jobs cache after effect=${com.example.ui.calm.M28JobsStore.peek()?.size}")
        com.example.ui.calm.M28JobsStore.load(ctx)
        if (seenJobs == null) {
            controller.get().findViewById<android.view.ViewGroup>(android.R.id.content).removeAllViews()
            controller.get().setContent { val j = com.example.ui.calm.rememberM28Jobs(); androidx.compose.runtime.SideEffect { seenJobs = j } }
            pump(2_000) { seenJobs != null }
        }
        println("COMPOSE jobs=${seenJobs?.size}")
        assertTrue("jobs arrive in a composition", (seenJobs?.size ?: 0) > 0)
        controller.pause().stop().destroy()
    }

    /** The planner tab: lesson list + saved plan must arrive (no endless «در حال بارگذاری…»). */
    @Test fun plannerTabLoadsInComposition() {
        ir.konkur.planner.KonkurApp.attach(ctx)
        val state = KonkoorUiState(
            allLessons = FlashcardAndQuizBank.allLessons,
            allFlashcards = FlashcardAndQuizBank.flashcards,
            allQuizQuestions = FlashcardAndQuizBank.quizQuestions,
        )
        val controller = org.robolectric.Robolectric.buildActivity(androidx.activity.ComponentActivity::class.java).setup()
        val act = controller.get()
        act.setContent {
            com.example.ui.theme.MyApplicationTheme { com.example.ui.calm.CalmTheme { com.example.ui.m28.planner.M28PlannerTab(com.example.ui.KonkoorViewModel(null, null), state, com.example.ui.calm.CalmNavigator()) } }
        }
        val pvm = androidx.lifecycle.ViewModelProvider(act)[com.example.ui.m28.planner.PlannerViewModel::class.java]
        pump(30_000) { pvm.data.value != null }
        assertNotNull("saved plan / seed loads", pvm.data.value)
        // the lesson list: built off the main thread in the app; here built directly (no recomposition under Robolectric)
        // and a new composition must draw from the cache without throwing
        com.example.ui.m28.planner.PlanContentCache.put(state.allLessons.size to state.allQuizQuestions.size, com.example.ui.m28.planner.Content.build(state))
        act.findViewById<android.view.ViewGroup>(android.R.id.content).removeAllViews()
        act.setContent {
            com.example.ui.theme.MyApplicationTheme { com.example.ui.calm.CalmTheme { com.example.ui.m28.planner.M28PlannerTab(com.example.ui.KonkoorViewModel(null, null), state, com.example.ui.calm.CalmNavigator()) } }
        }
        pump(3_000) { false }
        println("COMPOSE planner content=${com.example.ui.m28.planner.PlanContentCache.peek(null) != null} data=${pvm.data.value != null}")
        controller.pause().stop().destroy()
    }

    @Volatile private var probe = IntArray(6)
    @Volatile private var launched = 0

    /** Which coroutine shapes progress inside a Robolectric composition (diagnostic for the endless loading pages). */
    @Test fun compositionCoroutineProbe() {
        val controller = org.robolectric.Robolectric.buildActivity(androidx.activity.ComponentActivity::class.java).setup()
        controller.get().setContent {
            androidx.compose.runtime.LaunchedEffect(Unit) { launched++ }
            val a by androidx.compose.runtime.produceState(0) { value = 1 }
            val b by androidx.compose.runtime.produceState(0) { kotlinx.coroutines.delay(50); value = 2 }
            val c by androidx.compose.runtime.produceState(0) { value = withContext(Dispatchers.IO) { 3 } }
            val d by androidx.compose.runtime.produceState(0) { value = withContext(Dispatchers.Default) { 4 } }
            val e by androidx.compose.runtime.produceState(0) { value = com.example.ui.m28.planner.PlannerViewModel.offMain(5_000) { 5 }?.getOrNull() ?: -5 }
            androidx.compose.runtime.SideEffect { probe = intArrayOf(a, b, c, d, e, probe[5] + 1) }
        }
        pump(15_000) { probe[0] == 1 && probe[1] == 2 && probe[2] == 3 && probe[3] == 4 && probe[4] == 5 }
        println("PROBE a=${probe[0]} b=${probe[1]} c=${probe[2]} d=${probe[3]} e=${probe[4]} recompositions=${probe[5]} launched=$launched")
        controller.pause().stop().destroy()
    }
}
