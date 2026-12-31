package com.example.ui.m28

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.ui.KonkoorUiState
import androidx.activity.compose.setContent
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
        while (!until() && System.currentTimeMillis() < end) { Thread.sleep(40); looper.idleFor(java.time.Duration.ofMillis(80)) }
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
        pump(20_000) { seenJobs != null }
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
            com.example.ui.calm.CalmTheme { com.example.ui.m28.planner.M28PlannerTab(com.example.ui.KonkoorViewModel(null, null), state, com.example.ui.calm.CalmNavigator()) }
        }
        val pvm = androidx.lifecycle.ViewModelProvider(act)[com.example.ui.m28.planner.PlannerViewModel::class.java]
        pump(30_000) { com.example.ui.m28.planner.PlanContentCache.peek(null) != null && pvm.data.value != null }
        println("COMPOSE planner content=${com.example.ui.m28.planner.PlanContentCache.peek(null) != null} data=${pvm.data.value != null}")
        assertNotNull(com.example.ui.m28.planner.PlanContentCache.peek(null))
        assertNotNull(pvm.data.value)
        controller.pause().stop().destroy()
    }
}
