package com.example.ui.calm

import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.normalizedSubjectId
import org.junit.Assert.assertNotNull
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
 * The route-level guard (subject pages open on the warmed model, no main-thread build) lives in SubjectOpenCrashTest:
 * opening real subject routes here, early in the shared CI JVM, left the main looper busy for the compose-rule tests
 * that run after it (HorizontalScrollGestureTest, KeypadShortcutGuardTest: AppNotIdleException).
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
}
