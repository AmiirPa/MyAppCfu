package com.example.ui.calm

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * ردیف افقی استاندارد برنامه (تراشه‌ها، کارت‌های کوچک، کاروسل‌ها).
 * LazyRow با پرتاب «چسبنده» به ابتدای آیتم؛ در RTL ابتدای ردیف سمت راست است و کشیدن انگشت به راست
 * آیتم‌های بعدی را نشان می‌دهد. چون LazyRow از nested scroll پیروی می‌کند، داخل HorizontalPager
 * اصلی و فهرست‌های عمودی، حرکت افقی اول به همین ردیف می‌رسد و فقط وقتی به لبه رسید به صفحه‌گردان
 * تب‌ها منتقل می‌شود.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HScrollRow(
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp),
    spacing: Dp = 8.dp,
    snap: Boolean = true,
    tag: String? = null,
    content: LazyListScope.() -> Unit
) {
    val fling = if (snap) rememberSnapFlingBehavior(state, SnapPosition.Start) else androidx.compose.foundation.gestures.ScrollableDefaults.flingBehavior()
    LazyRow(
        modifier = modifier.fillMaxWidth().let { if (tag != null) it.testTag(tag) else it },
        state = state,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically,
        flingBehavior = fling,
        content = content
    )
}
