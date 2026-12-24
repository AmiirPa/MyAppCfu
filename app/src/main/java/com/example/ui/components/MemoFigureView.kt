package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ZoomOutMap
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.figures.MiniSvg
import com.example.data.memorization.MemoFigure
import com.example.data.memorization.MemoSvgFigure
import com.example.data.memorization.MemoTable

/*
 * نمایش شکل‌های «حفظ‌کردنی‌ها» (API داده: data/memorization/MemoFigures.kt).
 *  • MemoTable      ← جدول بومی، سربرگ رنگی، ردیف‌های راه‌راه، اسکرول افقی وقتی ستون‌ها زیادند.
 *  • MemoSvgFigure  ← MiniSvgImage (همان رندرگر برداری شکل‌های درس؛ روشن/تیره).
 * لمس هر شکل ← نمای تمام‌صفحه با زوم دو انگشتی (۱ تا ۵ برابر) و جابه‌جایی؛ دوبار لمس = بازگشت به اندازهٔ اول.
 */

@Composable
fun MemoFigureView(figure: MemoFigure, modifier: Modifier = Modifier, zoomable: Boolean = true) {
    // «فونت شکل‌ها و نمودارها» (تنظیمات)
    com.example.ui.calm.reading.ProvideFigureFont { MemoFigureViewFigureBody(figure = figure, modifier = modifier, zoomable = zoomable) }
}

@Composable
private fun MemoFigureViewFigureBody(figure: MemoFigure, modifier: Modifier = Modifier, zoomable: Boolean = true) {
    var full by remember { mutableStateOf(false) }
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(cs.primary.copy(alpha = 0.05f))
            .border(1.dp, cs.primary.copy(alpha = 0.18f), shape)
            .then(if (zoomable) Modifier.clickable { full = true } else Modifier)
            .padding(10.dp)
            .testTag("memo_figure"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (figure.title.isNotBlank()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    figure.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = cs.primary,
                    modifier = Modifier.weight(1f)
                )
                if (zoomable) Icon(Icons.Filled.ZoomOutMap, contentDescription = "بزرگ‌نمایی", tint = cs.onSurfaceVariant, modifier = Modifier.size(16.dp))
            }
        }
        MemoFigureBody(figure)
        if (figure.caption.isNotBlank()) {
            Text(figure.caption, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        }
    }
    if (full) MemoFigureZoomDialog(figure) { full = false }
}

@Composable
private fun MemoFigureBody(figure: MemoFigure) {
    when (figure) {
        is MemoSvgFigure -> {
            val doc = remember(figure.svg) { runCatching { MiniSvg.parse(figure.svg) }.getOrNull() }
            if (doc != null) MiniSvgImage(doc, Modifier.fillMaxWidth(), interactive = false)
            else Text("این شکل قابل نمایش نیست.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        is MemoTable -> MemoTableView(figure)
    }
}

@Composable
fun MemoTableView(t: MemoTable, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val cols = t.headers.size
    val wide = cols > 3
    val colWidth: Dp = when {
        cols >= 6 -> 100.dp
        cols >= 4 -> 116.dp
        else -> 0.dp
    }
    // جدول عربی: فونت عبارات عربی از تنظیمات کاربر (۱۷sp در اندازهٔ پیش‌فرض)
    val arabicFont = com.example.ui.calm.reading.currentArabicFont()
    val cellFont = if (t.arabic) arabicFont.family else null
    val cellSize = if (t.arabic) (15.2f * arabicFont.scale).sp else 14.sp
    val dir = if (t.ltr) LayoutDirection.Ltr else LayoutDirection.Rtl
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        CompositionLocalProvider(LocalLayoutDirection provides dir) {
            val shape = RoundedCornerShape(10.dp)
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .border(1.dp, cs.outlineVariant, shape)
                    .then(if (wide) Modifier.horizontalScroll(rememberScrollState()) else Modifier)
            ) {
                Column {
                    MemoTableRow(t, t.headers, true, 0, wide, colWidth, cellFont, cellSize)
                    t.rows.forEachIndexed { i, r ->
                        Box(
                            Modifier
                                .then(if (wide) Modifier.width(colWidth * cols) else Modifier.fillMaxWidth())
                                .height(1.dp)
                                .background(cs.outlineVariant.copy(alpha = 0.45f))
                        )
                        MemoTableRow(t, r, false, i, wide, colWidth, cellFont, cellSize)
                    }
                }
            }
        }
        if (wide) {
            Text(
                text = "برای دیدن همهٔ ستون‌ها جدول را افقی بکشید",
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun MemoTableRow(
    t: MemoTable,
    cells: List<String>,
    header: Boolean,
    index: Int,
    wide: Boolean,
    colWidth: Dp,
    cellFont: androidx.compose.ui.text.font.FontFamily?,
    cellSize: androidx.compose.ui.unit.TextUnit
) {
    val cs = MaterialTheme.colorScheme
    val cols = t.headers.size
    Row(
        Modifier
            .then(if (wide) Modifier.width(colWidth * cols) else Modifier.fillMaxWidth())
            .height(IntrinsicSize.Min)
            .background(
                when {
                    header -> cs.primary
                    index % 2 == 1 -> cs.surfaceVariant.copy(alpha = 0.55f)
                    else -> cs.surface
                }
            )
    ) {
        cells.forEachIndexed { ci, cell ->
            val isRowHead = !header && ci == 0 && t.firstColumnIsHeader
            Box(
                Modifier
                    .then(if (wide) Modifier.width(colWidth) else Modifier.weight(1f))
                    .fillMaxHeight()
                    .background(if (isRowHead) cs.primary.copy(alpha = 0.10f) else androidx.compose.ui.graphics.Color.Transparent)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = cell,
                    color = if (header) cs.onPrimary else cs.onSurface,
                    fontWeight = if (header || isRowHead) FontWeight.Bold else FontWeight.Normal,
                    fontFamily = if (!header) cellFont else null,
                    fontSize = if (header) 14.sp else cellSize,
                    lineHeight = if (t.arabic && !header) 26.sp else 20.sp,
                    textAlign = TextAlign.Center
                )
            }
            if (ci < cells.lastIndex) {
                Box(
                    Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(if (header) cs.onPrimary.copy(alpha = 0.25f) else cs.outlineVariant.copy(alpha = 0.6f))
                )
            }
        }
    }
}

@Composable
private fun MemoFigureZoomDialog(figure: MemoFigure, onClose: () -> Unit) {
    com.example.ui.keypad.BlockKeypadShortcuts() // «حالت هانوفر»: میان‌برهای سراسری تا پنجره / برگه باز است کار نمی‌کنند
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        var scale by remember { mutableFloatStateOf(1f) }
        var offset by remember { mutableStateOf(Offset.Zero) }
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        figure.title.ifBlank { "شکل" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                    )
                    IconButton(onClick = onClose, modifier = Modifier.testTag("memo_figure_close")) {
                        Icon(Icons.Filled.Close, contentDescription = "بستن")
                    }
                }
                Box(
                    Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                scale = (scale * zoom).coerceIn(1f, 5f)
                                offset = if (scale == 1f) Offset.Zero else offset + pan
                            }
                        }
                        .pointerInput(Unit) {
                            detectTapGestures(onDoubleTap = { scale = if (scale > 1f) 1f else 2.5f; if (scale == 1f) offset = Offset.Zero })
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = scale; scaleY = scale
                                translationX = offset.x; translationY = offset.y
                            }
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MemoFigureBody(figure)
                        if (figure.caption.isNotBlank()) {
                            Text(figure.caption, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("دو انگشت: بزرگ/کوچک • دوبار لمس: اندازهٔ اول", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
