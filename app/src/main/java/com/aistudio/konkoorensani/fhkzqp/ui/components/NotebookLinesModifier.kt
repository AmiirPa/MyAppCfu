package com.aistudio.konkoorensani.fhkzqp.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Custom Modifier to draw subtle notebook guidelines underneath lesson text content.
 * Prevents readers from losing their line while studying long lessons.
 */
fun Modifier.notebookLines(
    enabled: Boolean = true,
    lineColor: Color = Color(0xFF38BDF8).copy(alpha = 0.24f),
    lineSpacing: Dp = 26.dp,
    topOffset: Dp = 22.dp
): Modifier = if (!enabled) this else this.drawWithContent {
    drawContent()
    val spacingPx = lineSpacing.toPx()
    val startY = topOffset.toPx()
    val pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
    var currentY = startY
    while (currentY < size.height) {
        drawLine(
            color = lineColor,
            start = Offset(0f, currentY),
            end = Offset(size.width, currentY),
            strokeWidth = 1.dp.toPx(),
            pathEffect = pathEffect
        )
        currentY += spacingPx
    }
}
