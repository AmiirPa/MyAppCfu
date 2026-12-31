package com.example.ui.calm

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.activity.compose.setContent
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * v70 smoothness: timing of opening the BIGGEST lesson (JVM/Robolectric numbers — relative, not device ms).
 * Prints «TIMING …» lines: catalog build, enrich + sections, cold block-split of all its texts, and the UI-thread
 * time of the first composition of LessonReaderScreen until the reader is on screen.
 */
@RunWith(RobolectricTestRunner::class)
class LessonOpenTimingTest {

    private fun ms(t0: Long) = (System.nanoTime() - t0) / 1_000_000.0

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun biggest_lesson_open_timing() {
        var t = System.nanoTime()
        val all = FlashcardAndQuizBank.allLessons
        println("TIMING catalog_build_ms=${"%.0f".format(ms(t))} lessons=${all.size}")

        fun texts(l: com.example.data.curriculum.ZeroLesson): List<String> =
            listOf(l.subtitle) + l.steps.map { it.simpleExplanation } + l.workedExamples.map { it.question + "\n" + it.stepByStepSolution }
        val biggest = all.maxBy { l -> texts(l).sumOf { it.length } }
        val chars = texts(biggest).sumOf { it.length }

        t = System.nanoTime()
        val enriched = FlashcardAndQuizBank.getEnrichedLesson(biggest)
        val sections = buildSections(enriched)
        println("TIMING biggest=${biggest.id} chars=$chars enrich_sections_ms=${"%.1f".format(ms(t))} sections=${sections.size}")

        val parts = texts(enriched).filter { it.isNotBlank() }
        t = System.nanoTime()
        var blocks = 0
        parts.forEach { blocks += readingBlockCountUncachedForTest(it) }
        println("TIMING parse_all_texts_cold_ms=${"%.1f".format(ms(t))} blocks=$blocks")
        val first = parts.take(2)
        t = System.nanoTime()
        first.forEach { readingBlockCountUncachedForTest(it) }
        println("TIMING parse_first_two_sections_ms=${"%.1f".format(ms(t))} (v69: on the UI thread in the first reader frame; v70: in LessonReaderPrepCache.load on Dispatchers.Default)")

        val bigSubject = all.groupBy { it.normalizedSubjectId() }.maxBy { it.value.size }.key
        t = System.nanoTime()
        SubjectDetailCache.build(bigSubject, all, bigSubject)
        println("TIMING subject_detail_build_cold_ms=${"%.1f".format(ms(t))} subject=$bigSubject (v69: on the UI thread in the subject page's first frame; v70: Dispatchers.Default)")
        val vm = KonkoorViewModel(null, null)
        val state = KonkoorUiState(allLessons = all)
        val nav = CalmNavigator()
        val controller = org.robolectric.Robolectric.buildActivity(ComponentActivity::class.java).setup()
        val activity = controller.get()
        val looper = org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
        t = System.nanoTime()
        activity.setContent {
            MyApplicationTheme { CalmTheme { Surface(color = MaterialTheme.colorScheme.background) { Box(Modifier.fillMaxSize()) { LessonReaderScreen(biggest.id, vm, state, nav) } } } }
        }
        looper.idle()
        val firstFrame = ms(t)
        // until the reader (not the skeleton) is composed: prep runs on Dispatchers.Default
        var ready = -1.0
        val deadline = System.currentTimeMillis() + 60_000
        while (System.currentTimeMillis() < deadline) {
            Thread.sleep(20); looper.idle()
            if (LessonReaderPrepCache.ifReady(biggest.id, all) != null) { val t1 = System.nanoTime(); looper.idle(); repeat(3) { looper.idleFor(java.time.Duration.ofMillis(16)) }; ready = ms(t); println("TIMING reader_compose_after_prep_ui_ms=${"%.0f".format((System.nanoTime() - t1) / 1e6)}"); break }
        }
        println("TIMING reader_first_composition_ui_ms=${"%.0f".format(firstFrame)} reader_ready_total_ms=${"%.0f".format(ready)}")
        runCatching { controller.pause().stop().destroy() }
        // warm: a second big lesson in the same JVM (Compose/fonts/classes already loaded) = the cost a phone pays per open
        val second = all.filter { it.id != biggest.id }.maxBy { l -> texts(l).sumOf { it.length } }
        val c2 = org.robolectric.Robolectric.buildActivity(ComponentActivity::class.java).setup()
        t = System.nanoTime()
        c2.get().setContent {
            MyApplicationTheme { CalmTheme { Surface(color = MaterialTheme.colorScheme.background) { Box(Modifier.fillMaxSize()) { LessonReaderScreen(second.id, vm, state, nav) } } } }
        }
        looper.idle()
        val warmFirst = ms(t)
        var warmReady = -1.0
        val d2 = System.currentTimeMillis() + 60_000
        while (System.currentTimeMillis() < d2) {
            Thread.sleep(20); looper.idle()
            if (LessonReaderPrepCache.ifReady(second.id, all) != null) { val t1 = System.nanoTime(); looper.idle(); repeat(3) { looper.idleFor(java.time.Duration.ofMillis(16)) }; warmReady = ms(t); println("TIMING warm_reader_compose_after_prep_ui_ms=${"%.0f".format((System.nanoTime() - t1) / 1e6)}"); break }
        }
        println("TIMING warm_reader_first_composition_ui_ms=${"%.0f".format(warmFirst)} warm_reader_ready_total_ms=${"%.0f".format(warmReady)} lesson=${second.id}")
        runCatching { c2.pause().stop().destroy() }
        assertTrue(ready > 0)
    }
}
