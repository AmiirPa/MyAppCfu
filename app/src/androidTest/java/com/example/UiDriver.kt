package com.example

import android.app.Activity
import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.test.platform.app.InstrumentationRegistry

/**
 * A small driver for the sweeps that does NOT use compose-ui-test's rule. That rule installs its own Recomposer
 * (TestMonotonicFrameClock + unconfined test dispatcher) for every window, and that Recomposer ran recomposition and
 * applied changes on Dispatchers.Default worker threads whenever a produceState/withContext(Dispatchers.Default) in the
 * reader resumed (CalledFromWrongThreadException, "The current thread must have a looper", then a corrupt SlotTable on
 * dispose) — failures of the harness only. Here the app runs on its real window Recomposer and the main-thread
 * Choreographer clock, exactly as on a phone; the driver reads the semantics tree and performs semantics actions on the
 * main thread.
 */
class UiDriver(private val activity: () -> Activity?) {
    private val inst = InstrumentationRegistry.getInstrumentation()

    fun <T> onMain(block: () -> T): T {
        var out: Result<T>? = null
        inst.runOnMainSync { out = runCatching(block) }
        return out!!.getOrThrow()
    }

    /** main queue idle twice, with one frame between (Compose posts its frames to the Choreographer). */
    fun idle() {
        repeat(2) { inst.waitForIdleSync(); SystemClock.sleep(20) }
        inst.waitForIdleSync()
    }

    private fun roots(v: View, out: MutableList<ViewRootForTest>) {
        if (v is ViewRootForTest) out += v
        if (v is ViewGroup) for (i in 0 until v.childCount) roots(v.getChildAt(i), out)
    }

    /** every semantics node of the activity's compose views (unmerged). */
    fun nodes(): List<SemanticsNode> = onMain {
        val a = activity() ?: return@onMain emptyList()
        val rs = ArrayList<ViewRootForTest>()
        roots(a.window.decorView, rs)
        rs.flatMap { it.semanticsOwner.getAllSemanticsNodes(mergingEnabled = false) }
    }

    private fun SemanticsNode.tag(): String? =
        if (SemanticsProperties.TestTag in config) config[SemanticsProperties.TestTag] else null

    private fun SemanticsNode.texts(): List<String> =
        (if (SemanticsProperties.Text in config) config[SemanticsProperties.Text].map { it.text } else emptyList()) +
            (if (SemanticsProperties.ContentDescription in config) config[SemanticsProperties.ContentDescription] else emptyList())

    fun byTag(tag: String) = nodes().filter { it.tag() == tag }
    fun byTagPrefix(prefix: String) = nodes().filter { it.tag()?.startsWith(prefix) == true }
    fun byText(text: String) = nodes().filter { text in it.texts() }
    fun has(tag: String) = byTag(tag).isNotEmpty()
    fun hasText(text: String) = byText(text).isNotEmpty()
    fun tagOf(n: SemanticsNode) = n.tag()

    /** clicks the node, or its nearest clickable ancestor. */
    fun click(n: SemanticsNode): Boolean {
        var cur: SemanticsNode? = n
        while (cur != null && SemanticsActions.OnClick !in cur.config) cur = cur.parent
        val target = cur ?: return false
        val ok = onMain { target.config[SemanticsActions.OnClick].action?.invoke() ?: false }
        idle()
        return ok
    }

    /** the lazy lists on screen. */
    fun lists() = nodes().filter { SemanticsActions.ScrollToIndex in it.config }

    /** scrolls list [n] (looked up again by position in [lists]) to [index]; false past its end. */
    fun scrollTo(listPos: Int, index: Int): Boolean {
        val l = lists().getOrNull(listPos) ?: return false
        val ok = try {
            onMain { l.config[SemanticsActions.ScrollToIndex].action?.invoke(index) ?: false }
        } catch (e: IllegalArgumentException) { false }
        if (ok) idle()
        return ok
    }

    /** walks up to [maxLists] lazy lists item by item to their end. */
    fun walkLists(maxLists: Int = 3, maxItems: Int = 300) {
        val count = lists().size
        for (l in 0 until minOf(count, maxLists)) {
            var i = 0
            while (i < maxItems && scrollTo(l, i)) i++
        }
    }

    fun waitUntil(timeoutMs: Long, cond: () -> Boolean) {
        val end = SystemClock.uptimeMillis() + timeoutMs
        while (!cond()) {
            if (SystemClock.uptimeMillis() > end) throw AssertionError("condition not met in $timeoutMs ms")
            SystemClock.sleep(50); inst.waitForIdleSync()
        }
    }
}
