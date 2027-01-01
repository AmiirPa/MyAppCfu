package com.example.ui.calm

import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * v78.4 smoothness: the navigation host keeps the pages under the top one composed (hidden), so «back» shows the
 * previous page without building it again; hidden pages are out of the semantics tree and never get the back gesture.
 * Per-test Robolectric activity with frames pumped by hand (a compose test rule hit AppNotIdleException in CI).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h900dp-xhdpi")
class SmoothNavHostTest {

    private fun collect(node: SemanticsNode, out: MutableList<String>) {
        node.config.getOrNull(SemanticsProperties.Text)?.forEach { out += it.text }
        node.children.forEach { collect(it, out) }
    }

    private fun findComposeRoot(v: android.view.View): androidx.compose.ui.node.RootForTest? {
        if (v is androidx.compose.ui.node.RootForTest) return v
        if (v is android.view.ViewGroup) for (i in 0 until v.childCount) findComposeRoot(v.getChildAt(i))?.let { return it }
        return null
    }

    /** Composes a host whose stack is already [stack] (only the first composition: under Robolectric a composition
     *  may not recompose reliably, see ScreenHarness), then runs [body]. */
    private fun withHost(stack: List<String>, keepAlive: Int, body: (texts: () -> List<String>, backs: List<String>, created: Map<String, Int>, activity: ComponentActivity) -> Unit) {
        val looper = org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
        val controller = org.robolectric.Robolectric.buildActivity(ComponentActivity::class.java).setup()
        val created = HashMap<String, Int>()
        val backs = ArrayList<String>()
        try {
            controller.get().setContent {
                val targets = buildList { add("root" to "root"); stack.forEach { add(it to it) } }
                SmoothNavHost(targets = targets, keepAliveBelow = keepAlive, animate = true, layerBackground = Color.White) { item, isTop, _ ->
                    remember(item) { created[item] = (created[item] ?: 0) + 1; Unit }
                    BackHandler(enabled = true) { backs += item }
                    Text("page:$item" + if (isTop) ":top" else "")
                }
            }
            repeat(10) {
                androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
                looper.idleFor(java.time.Duration.ofMillis(16))
            }
            val texts: () -> List<String> = {
                mutableListOf<String>().also { out ->
                    findComposeRoot(controller.get().window.decorView)?.let { collect(it.semanticsOwner.rootSemanticsNode, out) }
                }
            }
            body(texts, backs, created, controller.get())
        } finally {
            runCatching { controller.pause().stop().destroy() }
        }
    }

    @Test
    fun keptPagesAreComposedButHidden_onlyTopIsInSemantics() = withHost(listOf("subject", "lesson"), keepAlive = 3) { texts, _, created, _ ->
        assertEquals("only the top page is in the (merged) semantics tree that accessibility and tests read", listOf("page:lesson:top"), texts())
        assertEquals("the pages under the top stay composed (kept alive)", setOf("root", "subject", "lesson"), created.keys)
    }

    @Test
    fun keepAliveLimit_disposesOlderPages() = withHost(listOf("a", "b", "c"), keepAlive = 1) { texts, _, created, _ ->
        assertEquals(listOf("page:c:top"), texts())
        assertEquals(setOf("b", "c"), created.keys)
    }

    @Test
    fun backGesture_goesToTopPageOnly() = withHost(listOf("subject", "lesson"), keepAlive = 3) { _, backs, _, activity ->
        activity.onBackPressedDispatcher.onBackPressed()
        assertEquals("hidden pages never get «back»", listOf("lesson"), backs)
    }

    private fun state(vararg keys: String, animate: Boolean = true, s: NavHostState<String> = NavHostState()): NavHostState<String> {
        s.sync(listOf("root" to "root") + keys.map { it to it }, animate)
        return s
    }

    @Test
    fun push_newTopEnters_pageBelowKept() {
        val s = state()
        val root = s.entries.getValue("root")
        assertEquals("the first screen is shown at once", 1f, root.progress.value)
        state("subject", s = s)
        assertEquals("a pushed page starts hidden and fades in", 0f, s.entries.getValue("subject").progress.value)
        assertTrue("the page below is the same entry (not rebuilt)", s.entries["root"] === root)
        assertEquals(setOf("root", "subject"), s.composedKeys(keepAliveBelow = 0, topEntering = true))
        assertEquals(setOf("subject"), s.composedKeys(keepAliveBelow = 0, topEntering = false))
    }

    @Test
    fun pop_oldTopExitsOnTop_revealedPageKeptAndShown() {
        val s = state("subject", "lesson")
        val subject = s.entries.getValue("subject")
        subject.item // touch
        state("subject", s = s)
        assertTrue("the popped page animates out", s.entries.getValue("lesson").exiting)
        assertTrue("…above the revealed page", s.exitOnTop)
        assertTrue("the revealed page is the kept entry", s.entries["subject"] === subject)
        assertEquals("it is shown at once (no enter animation)", 1f, subject.progress.value)
        assertTrue(s.composedKeys(3, topEntering = false).containsAll(listOf("subject", "lesson")))
    }

    @Test
    fun replace_oldTopExitsBelowNewTop() {
        val s = state("a")
        state("b", s = s)
        assertTrue(s.entries.getValue("a").exiting)
        assertTrue("a replaced page leaves under the new one", !s.exitOnTop)
        assertEquals(0f, s.entries.getValue("b").progress.value)
    }

    @Test
    fun comingBackBeforeExitFinished_cancelsExit() {
        val s = state("a")
        state(s = s)
        assertTrue(s.entries.getValue("a").exiting)
        state("a", s = s)
        assertTrue(!s.entries.getValue("a").exiting)
    }

    @Test
    fun noAnimation_switchesInstantly_andDropsLeftPages() {
        val s = state("a", animate = false)
        assertEquals(1f, s.entries.getValue("a").progress.value)
        state(animate = false, s = s)
        assertTrue("nothing lingers when motion is off", "a" !in s.entries)
    }
}
