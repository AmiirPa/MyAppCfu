package com.example.ui.calm

import androidx.activity.OnBackPressedDispatcher
import androidx.activity.OnBackPressedDispatcherOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * v78.4 smoothness: one motion language for the whole app (Material 3 emphasized easing).
 *
 * The rule that makes the motion smooth on a real phone: an enter animation starts only after the new page's first
 * (heavy) frame has been composed, measured and drawn ([awaitFrames]). Before, the clock started in the same frame that
 * built the page, so a 150 ms fade lost most of its frames to that one long frame and looked like a jump.
 */
internal object SmoothMotion {
    /** Material 3 «emphasized decelerate»: pages and content coming in. */
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    /** Material 3 «emphasized accelerate»: pages leaving. */
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
    /** Material 3 «emphasized» (standard curve for things that change size in place). */
    val Emphasized = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    const val PAGE_ENTER_MS = 280
    const val PAGE_EXIT_MS = 200
    const val TAB_ENTER_MS = 220
    const val EXPAND_MS = 260
    const val COLLAPSE_MS = 200
    /** How far a page slides while it fades (a slight slide, not a full-width push). */
    const val PAGE_SLIDE_DP = 28
    const val TAB_RISE_DP = 8

    /** Waits until [frames] frames have been drawn (the new content's first frame is then already on screen). */
    suspend fun awaitFrames(frames: Int = 2) { repeat(frames) { withFrameNanos { } } }
}

/**
 * A composed-but-hidden layer: it is not measured, placed or drawn, takes no space and is left out of the semantics
 * tree (screen readers, tests). Its composition (and the lazy lists' item compositions and scroll positions) stays, so
 * showing it again only re-lays it out instead of re-composing the whole page.
 */
internal fun Modifier.hiddenLayer(): Modifier = this
    .clearAndSetSemantics { }
    .layout { _, _ -> layout(0, 0) {} }

/**
 * Back callbacks ([androidx.activity.compose.BackHandler]) of a hidden layer go to an inert dispatcher, so a screen that
 * is kept alive under the top one never steals the back gesture. When the layer becomes the top again the real
 * dispatcher comes back, its callbacks re-register and (being the newest) have priority again.
 */
@Composable
internal fun BackScope(active: Boolean, content: @Composable () -> Unit) {
    val real = LocalOnBackPressedDispatcherOwner.current
    if (real == null) { content(); return }
    val inert = remember(real) {
        object : OnBackPressedDispatcherOwner {
            override val onBackPressedDispatcher = OnBackPressedDispatcher()
            override val lifecycle get() = real.lifecycle
        }
    }
    CompositionLocalProvider(LocalOnBackPressedDispatcherOwner provides (if (active) real else inert), content = content)
}

/** Whether screens may be kept composed under the top one (not on the keypad phone / low-RAM devices). */
@Composable
internal fun navKeepAliveAllowed(): Boolean {
    if (com.example.ui.keypad.LocalKeypadActive.current || com.example.ui.calm.ds.CompactUi.on) return false
    val ctx = LocalContext.current
    return remember(ctx) {
        runCatching {
            val am = ctx.getSystemService(android.content.Context.ACTIVITY_SERVICE) as android.app.ActivityManager
            val roomy = !am.isLowRamDevice && am.memoryClass >= 128
            roomy
        }.getOrDefault(false)
    }
}

internal class NavLayerEntry<T>(val key: String, item: T, shown: Boolean) {
    var item by mutableStateOf(item)
    /** 0 = off screen, 1 = fully shown. Read only in the draw phase (graphicsLayer). */
    val progress = Animatable(if (shown) 1f else 0f)
    var exiting by mutableStateOf(false)
}

/** Bookkeeping of [SmoothNavHost] (plain state, unit-tested without Compose UI in SmoothNavHostTest). */
internal class NavHostState<T> {
    val entries = LinkedHashMap<String, NavLayerEntry<T>>()
    var lastKeys: List<String> = emptyList()
    /** Whether the layer animating out leaves above the new top (a pop) or below it (a replace). */
    var exitOnTop = true
    var version by mutableIntStateOf(0)

    /** Brings [entries] in line with [targets] (bottom → top, unique keys). */
    fun sync(targets: List<Pair<String, T>>, animate: Boolean) {
        val keys = targets.map { it.first }
        if (keys == lastKeys) return
        val topKey = keys.last()
        val first = lastKeys.isEmpty()
        val prevTop = lastKeys.lastOrNull()
        val pop = keys.size < lastKeys.size
        // layers that left the stack: the previous top animates out, anything else is dropped at once
        entries.keys.filter { it !in keys }.forEach { k ->
            val e = entries.getValue(k)
            if (animate && !first && k == prevTop) {
                e.exiting = true
                exitOnTop = pop // a pop / clear leaves over the revealed page; a replace leaves under the new one
            } else if (!e.exiting) entries.remove(k)
        }
        targets.forEach { (k, item) ->
            val existing = entries[k]
            if (existing == null) {
                // a new top page enters (unless it is the first screen / motion is off / it is revealed by a pop)
                val enters = animate && !first && k == topKey && !pop
                entries[k] = NavLayerEntry(k, item, shown = !enters)
            } else {
                if (existing.item != item) existing.item = item
                if (existing.exiting) existing.exiting = false // came back before its exit finished: animates back in
            }
        }
        if (!animate) entries.keys.filter { it !in keys }.forEach { entries.remove(it) }
        lastKeys = keys
    }

    /** Keys that stay composed: the top, up to [keepAliveBelow] layers under it, leaving layers, and (while the top
     *  fades in) the layer right under it. */
    fun composedKeys(keepAliveBelow: Int, topEntering: Boolean): Set<String> = HashSet<String>().apply {
        lastKeys.takeLast(keepAliveBelow.coerceAtLeast(0) + 1).forEach { add(it) }
        entries.values.filter { it.exiting }.forEach { add(it.key) }
        if (topEntering && lastKeys.size >= 2) add(lastKeys[lastKeys.size - 2])
    }
}

/**
 * Stack navigation host with smooth, cheap transitions:
 * - push / replace: the new page fades in and slides [SmoothMotion.PAGE_SLIDE_DP] from the reading direction's end side,
 *   [SmoothMotion.PAGE_ENTER_MS] ms with emphasized-decelerate easing, started after its first frame;
 * - pop: the top page fades and slides back out ([SmoothMotion.PAGE_EXIT_MS] ms) over the page below, which is still
 *   composed (kept alive) and so is shown at once, with its scroll position, without being built again;
 * - up to [keepAliveBelow] pages under the top stay composed (hidden, not laid out), older ones are disposed (their saved
 *   state is restored by the caller's SaveableStateHolder when they come back);
 * - [animate] false (reduce motion, system animations off, keypad phone): pages switch instantly.
 *
 * [targets] is bottom → top with unique keys. [content] gets the item, whether it is the top layer and whether the
 * layer has settled (top, not animating, nothing leaving above it).
 */
@Composable
internal fun <T> SmoothNavHost(
    targets: List<Pair<String, T>>,
    keepAliveBelow: Int,
    animate: Boolean,
    layerBackground: Color,
    modifier: Modifier = Modifier,
    content: @Composable (item: T, isTop: Boolean, settled: Boolean) -> Unit,
) {
    val h = remember { NavHostState<T>() }
    @Suppress("UNUSED_VARIABLE") val v = h.version // re-read after an exiting layer is dropped
    h.sync(targets, animate)
    val keys = h.lastKeys
    val topKey = keys.last()

    val top = h.entries.getValue(topKey)
    val topEntering by remember(top) { derivedStateOf { top.progress.value < 1f && !top.exiting } }
    val exitingEntries = h.entries.values.filter { it.exiting }
    val composedKeys = h.composedKeys(keepAliveBelow, topEntering)
    // draw order: stack order, a popped page above the stack, a replaced page just under the new top
    val order = ArrayList<NavLayerEntry<T>>()
    keys.forEach { k -> if (k in composedKeys) h.entries[k]?.let { order += it } }
    exitingEntries.forEach { e -> if (h.exitOnTop) order += e else order.add((order.size - 1).coerceAtLeast(0), e) }

    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val slidePx = with(LocalDensity.current) { SmoothMotion.PAGE_SLIDE_DP.dp.toPx() }
    val below = if (keys.size >= 2) keys[keys.size - 2] else null
    Box(modifier.fillMaxSize()) {
        order.forEach { e ->
            key(e.key) {
                val isTop = e.key == topKey && !e.exiting
                val shown = isTop || e.exiting || (e.key == below && topEntering)
                LaunchedEffect(e, e.exiting, animate) {
                    if (e.exiting) {
                        SmoothMotion.awaitFrames(1)
                        e.progress.animateTo(0f, tween(SmoothMotion.PAGE_EXIT_MS, easing = SmoothMotion.EmphasizedAccelerate))
                        if (e.exiting) { h.entries.remove(e.key); h.version++ }
                    } else if (e.progress.value < 1f) {
                        if (!animate) { e.progress.snapTo(1f); return@LaunchedEffect }
                        SmoothMotion.awaitFrames(2)
                        e.progress.animateTo(1f, tween(SmoothMotion.PAGE_ENTER_MS, easing = SmoothMotion.EmphasizedDecelerate))
                    }
                }
                val settled = isTop && !topEntering && exitingEntries.isEmpty()
                Box(
                    Modifier
                        .fillMaxSize()
                        .then(if (shown) Modifier else Modifier.hiddenLayer())
                        .graphicsLayer {
                            val p = e.progress.value
                            if (p < 1f) {
                                alpha = p
                                translationX = (1f - p) * slidePx * (if (rtl) -1f else 1f)
                            } else {
                                alpha = 1f
                                translationX = 0f
                            }
                        }
                        .background(layerBackground)
                ) {
                    BackScope(active = isTop) { content(e.item, isTop, settled) }
                }
            }
        }
    }
}

/**
 * The bottom-bar tabs, each kept composed after its first visit (hidden when not selected), so switching back to a tab
 * is instant and keeps its scroll position. The selected tab fades in (alpha + a slight rise) after its first frame;
 * [fade] is driven by the caller. Tabs in [neverKeep] (the planner, with its own clocks) are composed only while shown.
 */
@Composable
internal fun KeepAliveTabs(
    current: CalmTab,
    fade: Animatable<Float, *>,
    neverKeep: Set<CalmTab>,
    modifier: Modifier = Modifier,
    content: @Composable (tab: CalmTab, visible: Boolean) -> Unit,
) {
    val visited = remember { LinkedHashSet<CalmTab>() }
    visited.add(current)
    visited.removeAll { it != current && it in neverKeep }
    val risePx = with(LocalDensity.current) { SmoothMotion.TAB_RISE_DP.dp.toPx() }
    Box(modifier.fillMaxSize()) {
        visited.toList().forEach { t ->
            key(t) {
                val vis = t == current
                Box(
                    Modifier
                        .fillMaxSize()
                        .then(
                            if (vis) Modifier.graphicsLayer {
                                val a = fade.value
                                alpha = a
                                translationY = (1f - a) * risePx
                            } else Modifier.hiddenLayer()
                        )
                ) {
                    BackScope(active = vis) { content(t, vis) }
                }
            }
        }
    }
}
