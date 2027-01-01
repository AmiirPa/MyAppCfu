package com.example.ui.calm

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.getOrNull
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * v78.2 «ورود روان به درس و صفحهٔ درس» (a test phone: subject / lesson open stuttered).
 * JVM timings (printed as ENTRY_TIMING …) of what an entry used to wait for after its first frame — the subject page model
 * build and the lesson prepare — against the v78.2 path, where the model is warmed after the catalog loads / on press and
 * the page opens on it in the first frame. A StrictMode-like guard: opening subject pages through the real route never
 * builds the subject model on the main thread (SubjectDetailCache.mainThreadBuilds stays 0).
 * Per-test Robolectric activity with frames pumped by hand (no compose test rule: AppNotIdle in CI).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h2000dp-xhdpi")
class EntrySmoothnessTest {

    private val ctx: android.content.Context get() = androidx.test.core.app.ApplicationProvider.getApplicationContext()
    private val all by lazy { FlashcardAndQuizBank.allLessons }
    private val sample = listOf("farsi", "arabic", "history")

    private fun ms(t0: Long) = (System.nanoTime() - t0) / 1_000_000.0

    @Test
    fun subjectModel_coldVsWarmed_andLessonPrepare_coldVsPrefetched() {
        val out = StringBuilder()
        // before (v78.1): the subject page built its model on the IO pool after its first frame (skeleton → content swap
        // mid-fade). Cold build = that wait.
        for (id in sample) {
            val meta = SubjectCatalog.getSubjectById(id)
            var t = System.nanoTime(); SubjectDetailCache.build(id, all, meta.shortTitle); val cold = ms(t)
            t = System.nanoTime(); val d = SubjectDetailCache.ifReady(id, all); val hit = ms(t)
            assertNotNull(d)
            assertNotNull("Moalem28 page model built with the data", M28SubjectModelCache.get(d))
            out.appendLine("ENTRY_TIMING subject=$id modelBuildCold=${"%.1f".format(cold)}ms entryLookupAfterWarm=${"%.3f".format(hit)}ms")
        }
        // v78.2: warmUiCaches builds every subject page model on the warm-up thread
        var t = System.nanoTime(); warmUiCaches(all); val warmAll = ms(t)
        out.appendLine("ENTRY_TIMING warmUiCaches(all subjects)=${"%.0f".format(warmAll)}ms (warm-up thread, off UI)")
        SubjectCatalog.subjects.filter { s -> all.any { it.normalizedSubjectId() == s.id } }
            .forEach { assertNotNull("subject ${it.id} not warmed", SubjectDetailCache.ifReady(it.id, all)) }

        // lesson prepare: cold (what the reader waited for after its first frame) vs pressed-row prefetch (load awaits the
        // same in-flight job) vs cached
        for (id in sample) {
            val lessons = subjectLessonsInOrder(id, all)
            val a = lessons.getOrNull(1) ?: continue
            val b = lessons.getOrNull(2) ?: continue
            t = System.nanoTime()
            kotlinx.coroutines.runBlocking { LessonReaderPrepCache.load(a, all, emptyMap(), ctx, null) }
            val cold = ms(t)
            t = System.nanoTime(); LessonReaderPrepCache.ifReady(a.id, all); val cached = ms(t)
            LessonReaderPrepCache.prefetchOnPress(b, all, emptyMap(), ctx, null)
            Thread.sleep(100) // finger down → click ≈ 100 ms
            t = System.nanoTime()
            kotlinx.coroutines.runBlocking { LessonReaderPrepCache.load(b, all, emptyMap(), ctx, null) }
            val afterPress = ms(t)
            out.appendLine("ENTRY_TIMING lesson=${a.id} prepareCold=${"%.1f".format(cold)}ms cachedLookup=${"%.3f".format(cached)}ms | lesson=${b.id} waitAfterPressPrefetch=${"%.1f".format(afterPress)}ms")
        }
        println(out)
        runCatching { java.io.File(System.getProperty("user.dir"), "build/entry-timing.txt").writeText(out.toString()) }
    }

    private fun findComposeRoot(v: android.view.View): androidx.compose.ui.node.RootForTest? {
        if (v is androidx.compose.ui.node.RootForTest) return v
        if (v is android.view.ViewGroup) for (i in 0 until v.childCount) findComposeRoot(v.getChildAt(i))?.let { return it }
        return null
    }

    private fun collect(node: androidx.compose.ui.semantics.SemanticsNode, out: MutableList<String>) {
        node.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.TestTag)?.let { out += it }
        node.children.forEach { collect(it, out) }
    }

    /** StrictMode-like: subject pages opened through the real route after the warm-up show content in the first frames and never build on main. */
    @Test
    fun subjectPagesOpenOnWarmedModel_noMainThreadBuild() {
        warmUiCaches(all)
        val before = SubjectDetailCache.mainThreadBuilds
        val vm = KonkoorViewModel(null, null)
        val state = KonkoorUiState(allLessons = all, allFlashcards = emptyList(), allQuizQuestions = emptyList())
        val looper = org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
        for (id in sample) {
            assertNotNull("warmed model must be ready before the first frame ($id)", SubjectDetailCache.ifReady(id, all))
            val controller = org.robolectric.Robolectric.buildActivity(ComponentActivity::class.java).setup()
            try {
                val t0 = System.nanoTime()
                controller.get().setContent {
                    MyApplicationTheme { CalmTheme { Box(Modifier.fillMaxSize()) { RouteContent(Route.Subject(id), vm, state, CalmNavigator(), null, null, {}, {}) } } }
                }
                var seen: List<String> = emptyList()
                var frames = 0
                while (frames < 40) {
                    androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
                    looper.idleFor(java.time.Duration.ofMillis(16)); frames++
                    seen = mutableListOf<String>().also { o -> findComposeRoot(controller.get().window.decorView)?.let { collect(it.semanticsOwner.unmergedRootSemanticsNode, o) } }
                    if ("subject_detail_screen_$id" in seen) break
                }
                println("ENTRY_TIMING subjectRoute=$id firstContentAfterFrames=$frames composeMs=${"%.0f".format(ms(t0))}")
                assertTrue("subject $id page not composed: ${seen.take(10)}", "subject_detail_screen_$id" in seen)
            } finally {
                runCatching { controller.pause().stop().destroy() }
            }
        }
        assertEquals("subject page model built on the main thread", before, SubjectDetailCache.mainThreadBuilds)
    }
}
