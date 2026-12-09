package ir.konkur.planner.ui.components

import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag

/**
 * v12: every left/right swipe of the app in one place (SwipeTest drives them with real touch events).
 *
 * What was wrong (v9–v11): the tab pager was an RTL pager with `reverseLayout = true` (its pages ran left→right while
 * the bottom bar runs right→left), and the day pager was wrapped in `LocalLayoutDirection = Ltr` (pages re-wrapped in
 * Rtl), with a «right» setting that made it an RTL pager again — so the day pager and the tab pager it sits in could
 * run in OPPOSITE directions and a swipe that ran off the first / last day handed over to a pager going the other way;
 * the day strip (an RTL LazyRow) also scrolled against the pager. The calendar card used its own
 * detectHorizontalDragGestures step detector that consumed the drag before the tab pager saw it (no fling, no snap).
 *
 * Now: plain [HorizontalPager]s in the app's RTL direction, no direction override, no reverseLayout by default, so
 * page 0 sits on the right and page n+1 is to its LEFT — the same order as the bottom bar, the day strip and the month
 * grid — and the content follows the finger (standard snapping fling). [natural] = false is the user's «برعکس» setting:
 * it flips EVERY pager together (tabs, days, months), so nested pagers never disagree.
 */
@Composable
fun DaysPager(state: PagerState, natural: Boolean, enabled: Boolean, modifier: Modifier = Modifier, page: @Composable (Int) -> Unit) {
    // one neighbour composed ahead: the next day is already laid out when the finger starts (no first-frame jank)
    HorizontalPager(state, modifier.testTag("days_pager"), beyondViewportPageCount = 1, userScrollEnabled = enabled, reverseLayout = !natural,
        key = { it }, verticalAlignment = Alignment.Top, flingBehavior = PagerDefaults.flingBehavior(state)) { p -> page(p) }
}

@Composable
fun TabsPager(state: PagerState, modifier: Modifier = Modifier, natural: Boolean = true, key: (Int) -> Any, page: @Composable (Int) -> Unit) {
    HorizontalPager(state, modifier.testTag("tabs_pager"), beyondViewportPageCount = 0, reverseLayout = !natural, key = key,
        verticalAlignment = Alignment.Top, flingBehavior = PagerDefaults.flingBehavior(state)) { p -> page(p) }
}

/**
 * v12: an open-ended step pager (months / weeks of the calendar) replacing the old custom swipe detector. [index] is the
 * absolute step (month number, week number); a settled swipe reports the new index, and an outside change of [index]
 * (the ‹ › buttons) animates the pager there. Same direction rules as [DaysPager].
 */
@Composable
fun StepPager(index: Int, onIndex: (Int) -> Unit, natural: Boolean, modifier: Modifier = Modifier, content: @Composable (Int) -> Unit) {
    val center = STEP_CENTER
    val base = remember { index }
    val state = rememberPagerState(initialPage = center) { center * 2 }
    val cur by rememberUpdatedState(index)
    val report by rememberUpdatedState(onIndex)
    LaunchedEffect(state.settledPage) { val i = base + state.settledPage - center; if (i != cur) report(i) }
    LaunchedEffect(index) {
        val p = (center + index - base).coerceIn(0, center * 2 - 1)
        if (p != state.settledPage && !state.isScrollInProgress) {
            if (kotlin.math.abs(p - state.currentPage) > 1) state.scrollToPage(p + if (p > state.currentPage) -1 else 1)
            state.animateScrollToPage(p)
        }
    }
    HorizontalPager(state, modifier, reverseLayout = !natural, key = { it }, verticalAlignment = Alignment.Top,
        flingBehavior = PagerDefaults.flingBehavior(state)) { p -> content(base + p - center) }
}

const val STEP_CENTER = 600
