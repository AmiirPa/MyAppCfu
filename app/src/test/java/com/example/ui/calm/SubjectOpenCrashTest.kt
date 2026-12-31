package com.example.ui.calm

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.Grade
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.theme.MyApplicationTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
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

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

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

    private fun openSubjectsThroughRoute(look: AppLook, subjectIds: List<String>) {
        AppLookState.updateLook(appCtx, look)
        val vm = KonkoorViewModel(null, null)
        val state = KonkoorUiState(allLessons = all, allFlashcards = FlashcardAndQuizBank.flashcards, allQuizQuestions = FlashcardAndQuizBank.quizQuestions)
        // under Robolectric produceState results may not land: build the page data first, like the phone's warm cache
        subjectIds.forEach { id -> SubjectDetailCache.build(id, all, SubjectCatalog.getSubjectById(id).shortTitle) }
        val nav = CalmNavigator()
        var route by mutableStateOf<Route>(Route.Subject(subjectIds.first()))
        rule.setContent {
            MyApplicationTheme { CalmTheme { Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                androidx.compose.runtime.key(route) { RouteContent(route, vm, state, nav, null, null, {}, {}) }
            } } }
        }
        for (id in subjectIds) {
            route = Route.Subject(id)
            rule.waitForIdle()
            rule.waitUntil(30_000) { rule.onAllNodesWithTag("subject_detail_screen_$id", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
            // the page body (books / سرفصل list) must be composed too: that is where the duplicate key threw
            rule.waitUntil(30_000) { rule.onAllNodesWithText(bodyText(look), substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
            rule.waitForIdle()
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
}
