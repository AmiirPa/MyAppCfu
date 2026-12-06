package com.example.ui.calm

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * ردیف‌های افقی داخل صفحه‌گردان تب‌ها (HorizontalPager) و فهرست عمودی، در RTL:
 * کشیدن افقی باید خود ردیف را پیمایش کند (نه تب را عوض کند)، و کشیدن عمودی روی ردیف باید فهرست را ببرد.
 */
@RunWith(RobolectricTestRunner::class)
class HorizontalScrollGestureTest {

    @get:Rule
    val rule = createComposeRule()

    private lateinit var pager: PagerState
    private lateinit var column: LazyListState

    private fun setUp(row: @androidx.compose.runtime.Composable () -> Unit) {
        rule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                pager = rememberPagerState { 3 }
                HorizontalPager(pager, Modifier.fillMaxSize().testTag("pager")) { page ->
                    val col = rememberLazyListState()
                    if (page == 0) column = col
                    LazyColumn(state = col, modifier = Modifier.fillMaxSize()) {
                        item { if (page == 0) row() }
                        items(40) { Box(Modifier.fillMaxWidth().height(64.dp)) }
                    }
                }
            }
        }
    }

    @Test
    fun hscrollrow_scrolls_horizontally_inside_pager_in_rtl() {
        val state = LazyListState()
        setUp {
            HScrollRow(state = state, tag = "row") {
                items(40) { Box(Modifier.size(96.dp, 40.dp)) }
            }
        }
        // RTL: ابتدای ردیف سمت راست است؛ کشیدن به راست آیتم‌های بعدی را می‌آورد
        rule.onNodeWithTag("row").performTouchInput { swipeRight() }
        rule.waitForIdle()
        assertTrue("row did not scroll", state.firstVisibleItemIndex > 0 || state.firstVisibleItemScrollOffset > 0)
        assertEquals("pager must stay on the same tab", 0, pager.currentPage)
    }

    @Test
    fun plain_horizontal_scroll_row_scrolls_inside_pager_in_rtl() {
        val scroll = ScrollState(0)
        setUp {
            Row(Modifier.fillMaxWidth().horizontalScroll(scroll).testTag("plain_row")) {
                repeat(40) { Box(Modifier.size(96.dp, 40.dp)) }
            }
        }
        rule.onNodeWithTag("plain_row").performTouchInput { swipeRight() }
        rule.waitForIdle()
        assertTrue("plain row did not scroll", scroll.value > 0)
        assertEquals(0, pager.currentPage)
    }

    @Test
    fun vertical_drag_on_row_scrolls_the_list_not_blocked() {
        val state = LazyListState()
        setUp {
            HScrollRow(state = state, tag = "row") {
                items(40) { Box(Modifier.size(96.dp, 40.dp)) }
            }
        }
        rule.onNodeWithTag("pager").performTouchInput { swipeUp() }
        rule.waitForIdle()
        assertTrue("list did not scroll", column.firstVisibleItemIndex > 0 || column.firstVisibleItemScrollOffset > 0)
    }
}
