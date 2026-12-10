package com.example.ui.calm.ds

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.calm.reading.ArabicAwareText as Text

/**
 * Pixel / Material 3 Expressive collapsing large top bar.
 *
 * The big [LargeTitleBar] title scrolls with its list; once it has scrolled under the top edge, a compact pinned bar
 * (tonal back button + one-line title on surfaceContainer) slides in over the screen, like LargeTopAppBar's collapsed
 * state. It needs no change in the screens: [CollapsingTitleHost] wraps a pushed route once, and every LargeTitleBar
 * inside reports whether its title is still visible.
 */
@Stable
class CollapsedBarState {
    var title by mutableStateOf<String?>(null)
    var onBack by mutableStateOf<(() -> Unit)?>(null)
    var owner by mutableStateOf<Any?>(null)
    var hostTop by mutableFloatStateOf(0f)
    var hostLeft by mutableFloatStateOf(0f)
    var hostWidth by mutableFloatStateOf(0f)
    fun clear(by: Any) { if (owner === by) { title = null; onBack = null; owner = null } }
}

val LocalCollapsedBar = staticCompositionLocalOf<CollapsedBarState?> { null }

/** wraps one pushed screen; [key] = the route, so a new screen starts with no pinned bar */
@Composable
fun CollapsingTitleHost(key: Any, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val st = remember(key) { CollapsedBarState() }
    Box(modifier.fillMaxSize().onGloballyPositioned {
        val p = it.positionInRoot(); st.hostTop = p.y; st.hostLeft = p.x; st.hostWidth = it.size.width.toFloat()
    }) {
        CompositionLocalProvider(LocalCollapsedBar provides st) { content() }
        val last = remember(key) { arrayOf("") }
        st.title?.let { last[0] = it }
        val shown = last[0]
        AnimatedVisibility(
            visible = st.title != null,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 },
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            val c = MaterialTheme.colorScheme
            Surface(color = c.surfaceContainer, modifier = Modifier.fillMaxWidth().testTag("collapsed_top_bar")) {
                Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    val back = st.onBack
                    if (back != null) {
                        IconButton(
                            onClick = back,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = c.surfaceContainerHigh, contentColor = c.onSurface),
                            modifier = Modifier.size(48.dp)
                        ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت") }
                        Spacer(Modifier.width(8.dp))
                    } else Spacer(Modifier.width(16.dp))
                    Text(
                        shown,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = c.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * Called by [LargeTitleBar] on its title: reports «collapsed» while the title's bottom is above the pinned bar's
 * bottom edge (64dp under the host top) and the title sits in the host horizontally (pager pages beside it are ignored).
 */
@Composable
internal fun Modifier.reportCollapse(title: String, onBack: (() -> Unit)?): Modifier {
    val st = LocalCollapsedBar.current ?: return this
    val me = remember { Any() }
    val barPx = with(LocalDensity.current) { 64.dp.toPx() }
    var collapsed by remember { mutableStateOf(false) }
    LaunchedEffect(collapsed, title, onBack) {
        if (collapsed) { st.title = title; st.onBack = onBack; st.owner = me } else st.clear(me)
    }
    // leaving the screen clears it through the host key; a lazy list disposing the scrolled-away title keeps the bar
    DisposableEffect(st) { onDispose { if (!collapsed) st.clear(me) } }
    return this.onGloballyPositioned {
        val p = it.positionInRoot()
        val inside = st.hostWidth <= 0f || kotlin.math.abs(p.x - st.hostLeft) < st.hostWidth / 2f
        collapsed = inside && p.y + it.size.height < st.hostTop + barPx
    }
}
