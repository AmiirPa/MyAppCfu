package com.example.ui.calm

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.activity.compose.setContent
import androidx.compose.ui.semantics.getOrNull
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.Grade
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.theme.MyApplicationTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * v78.1 regression: tapping «عربی» in the «درسنامه» tab crashed the app (a test phone, v78.0-b909).
 * Cause: the Arabic «پایه از صفر» lessons (arabic0-00-paye-*) carry grade G10, so the subject page's zero book was built by
 * buildBooks(...).firstOrNull() with key "G10" — the same key as «عربی، زبان قرآن ۱». M28SubjectScreen lists both under
 * «منابع این درس» with LazyColumn key "src_G10" twice → IllegalArgumentException "Key … was already used" → app closed.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h3000dp-xhdpi")
class SubjectOpenCrashTest {

    private val appCtx: android.content.Context get() = androidx.test.core.app.ApplicationProvider.getApplicationContext()
    private val all by lazy { FlashcardAndQuizBank.allLessons }

    @After
    fun resetLook() = AppLookState.updateLook(appCtx, AppLook.CALM)

    /** Every subject page's lazy keys are unique, and every book card opens a book that BookScreen can resolve. */
    @Test
    fun everySubjectPage_hasUniqueKeys_andResolvableBooks() {
        val problems = mutableListOf<String>()
        for (meta in SubjectCatalog.subjects) {
            val d = runCatching { SubjectDetailCache.build(meta.id, all, meta.shortTitle) }
                .getOrElse { problems += "${meta.id}: build threw $it"; continue }
            val books = m28SubjectBooks(d)
            books.groupBy { it.key }.filterValues { it.size > 1 }.keys.forEach { problems += "${meta.id}: duplicate book key $it" }
            m28SubjectTopics(d).groupBy { it.key }.filterValues { it.size > 1 }.keys.forEach { problems += "${meta.id}: duplicate topic key $it" }
            d.zeroBook?.let { z ->
                if (z.key != Grade.SUB_ZERO.name) problems += "${meta.id}: zero book key ${z.key} (BookScreen opens SUB_ZERO only)"
            }
            val ordered = subjectLessonsInOrder(meta.id, all)
            val realKeys = buildBooks(meta.id, ordered, cacheable = false).map { it.key }.toSet() + Grade.SUB_ZERO.name
            (books + m28OtherBooks(d)).forEach { b -> if (b.key !in realKeys) problems += "${meta.id}: book key ${b.key} does not open" }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    /** The first lesson of every subject prepares without throwing (data path of the lesson reader). */
    @Test
    fun firstLessonOfEverySubject_prepares() {
        val problems = mutableListOf<String>()
        for (meta in SubjectCatalog.subjects) {
            val first = subjectLessonsInOrder(meta.id, all).firstOrNull() ?: continue
            runCatching {
                kotlinx.coroutines.runBlocking { LessonReaderPrepCache.load(first, all, emptyMap(), appCtx, null) }
            }.onFailure { problems += "${meta.id}/${first.id}: $it" }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    /** A text of the subject page's lazy body in [look] (Moalem28 port: «سرفصل‌ها و درس‌ها»; skinned looks: the tools group). */
    private fun bodyText(look: AppLook): String = if (look.skin == null && look != AppLook.TEXT_ONLY) "سرفصل‌ها و درس‌ها" else "کتاب"

    /** Texts and test tags of everything composed under [root] (public semantics API; no Espresso idling). */
    private fun collect(node: androidx.compose.ui.semantics.SemanticsNode, out: MutableList<String>) {
        node.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.TestTag)?.let { out += it }
        node.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Text)?.forEach { out += it.text }
        node.children.forEach { collect(it, out) }
    }

    private fun findComposeRoot(v: android.view.View): androidx.compose.ui.node.RootForTest? {
        if (v is androidx.compose.ui.node.RootForTest) return v
        if (v is android.view.ViewGroup) for (i in 0 until v.childCount) findComposeRoot(v.getChildAt(i))?.let { return it }
        return null
    }

    /**
     * Opens each subject page through [RouteContent] (the «درسنامه» tab pushes Route.Subject) in a Robolectric activity and
     * pumps frames by hand (like ScreenHarness / LessonOpenTimingTest; a compose test rule hit AppNotIdleException in CI).
     * A duplicate lazy key throws out of the frame → the test fails. Checks the page body was composed too.
     */
    private fun openSubjectsThroughRoute(look: AppLook, subjectIds: List<String>) {
        AppLookState.updateLook(appCtx, look)
        val vm = KonkoorViewModel(null, null)
        val state = KonkoorUiState(allLessons = all, allFlashcards = FlashcardAndQuizBank.flashcards, allQuizQuestions = FlashcardAndQuizBank.quizQuestions)
        // under Robolectric produceState results may not land: build the page data first, like the phone's warm cache
        subjectIds.forEach { id -> SubjectDetailCache.build(id, all, SubjectCatalog.getSubjectById(id).shortTitle) }
        val nav = CalmNavigator()
        val looper = org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
        // one activity per subject: under Robolectric a composition may not recompose after an effect suspends (ScreenHarness)
        for (id in subjectIds) {
            val controller = org.robolectric.Robolectric.buildActivity(ComponentActivity::class.java).setup()
            try {
                controller.get().setContent {
                    MyApplicationTheme { CalmTheme { Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                        RouteContent(Route.Subject(id), vm, state, nav, null, null, {}, {})
                    } } }
                }
                val want = bodyText(look)
                var seen: List<String> = emptyList()
                val deadline = System.currentTimeMillis() + 30_000
                while (System.currentTimeMillis() < deadline) {
                    androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
                    looper.idleFor(java.time.Duration.ofMillis(32))
                    seen = mutableListOf<String>().also { out ->
                        findComposeRoot(controller.get().window.decorView)?.let { collect(it.semanticsOwner.unmergedRootSemanticsNode, out) }
                    }
                    if ("subject_detail_screen_$id" in seen && seen.any { it.contains(want) }) break
                    Thread.sleep(10)
                }
                assertTrue("subject $id ($look) page did not compose its body; saw ${seen.take(12)}",
                    "subject_detail_screen_$id" in seen && seen.any { it.contains(want) })
                repeat(5) { looper.idleFor(java.time.Duration.ofMillis(16)) }
            } finally {
                runCatching { controller.pause().stop().destroy() }
            }
        }
    }

    /** «درسنامه» tab → «عربی» in the default (Moalem28) look: the exact crash of v78.0. */
    @Test
    fun arabicSubjectPage_defaultLook_opens() = openSubjectsThroughRoute(AppLook.CALM, listOf("arabic"))

    @Test
    fun arabicSubjectPage_pageLook_opens() = openSubjectsThroughRoute(AppLook.PAGE, listOf("arabic"))

    @Test
    fun everySubjectPage_defaultLook_opens() =
        openSubjectsThroughRoute(AppLook.CALM, SubjectCatalog.subjects.map { it.id }.filter { id -> all.any { it.normalizedSubjectId() == id } })

    // v78.2 (moved from EntrySmoothnessTest)
    /** StrictMode-like: subject pages opened through the real route after the warm-up show content in the first frames and never build on main. */
    @Test
    fun subjectPagesOpenOnWarmedModel_noMainThreadBuild() {
        val all = FlashcardAndQuizBank.allLessons
        warmUiCaches(all)
        val before = SubjectDetailCache.mainThreadBuilds
        val vm = KonkoorViewModel(null, null)
        val state = KonkoorUiState(allLessons = all, allFlashcards = emptyList(), allQuizQuestions = emptyList())
        val looper = org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
        for (id in listOf("farsi", "arabic", "history")) {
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
                println("ENTRY_TIMING subjectRoute=$id firstContentAfterFrames=$frames composeMs=${"%.0f".format(((System.nanoTime() - t0) / 1_000_000.0))}")
                assertTrue("subject $id page not composed: ${seen.take(10)}", "subject_detail_screen_$id" in seen)
            } finally {
                runCatching { controller.pause().stop().destroy() }
            }
        }
        assertEquals("subject page model built on the main thread", before, SubjectDetailCache.mainThreadBuilds)
    }
}
